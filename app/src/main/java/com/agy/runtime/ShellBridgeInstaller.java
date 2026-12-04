package com.agy.runtime;

import android.util.Log;

import com.agy.install.EnvInstaller;
import com.agy.util.ShellQuote;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;

/**
 * Materializes the bionic bridges in getFilesDir()/runtime/bin. Must run after
 * EnvInstaller.install() (it provides $PREFIX/bin/bash). Idempotent; only tools
 * that actually exist at runtime get a bridge (missing tools are skipped).
 *
 * The external-URL openers (xdg-open/open_helper/sensible-browser) are NOT
 * bridged to the prefix: the core execs them to open the OAuth browser and the
 * native OpenUrlWatcher listens for the "AGY_OPEN_URL=" line they print. A
 * bionic bridge would swallow that line and no browser would open.
 */
public final class ShellBridgeInstaller {

    private static final String TAG = "ShellBridgeInstaller";

    private static final String[] OPEN_URL_SHIMS = {
            "xdg-open", "open", "open_helper", "sensible-browser",
            "x-www-browser", "gnome-open", "google-chrome", "chrome", "chromium"
    };

    /** Records which prefix the bulk bridges were generated for. Bump when the
     *  bridge script format changes so a warm launch regenerates them once. */
    private static final String BRIDGE_MARKER = ".agy-bridges";
    private static final int BRIDGE_FORMAT = 4;

    private ShellBridgeInstaller() {
    }

    public static synchronized void installFallbackBridges(File bin) {
        installFallbackBridges(bin, null);
    }

    public static synchronized void installFallbackBridges(File bin, android.content.Context context) {
        if (bin == null) return;
        if (!bin.isDirectory() && !bin.mkdirs() && !bin.isDirectory()) {
            Log.w(TAG, "cannot create " + bin + "; skipping fallback bridges");
            return;
        }
        // Always guarantee bash and sh exist immediately
        File bash = new File(bin, "bash");
        if (!bash.isFile()) {
            writeScript(bash, "#!/system/bin/sh\n# AGY fallback shell\nexec /system/bin/sh \"$@\"\n");
        }
        File sh = new File(bin, "sh");
        if (!sh.isFile()) {
            writeScript(sh, "#!/system/bin/sh\n# AGY fallback shell\nexec /system/bin/sh \"$@\"\n");
        }
        writeTorchShims(bin, context);
    }

    public static synchronized void writeTorchShims(File bin, android.content.Context context) {
        String pkg = (context != null) ? context.getPackageName() : "com.agy";
        String script = "#!/system/bin/sh\n"
                + "# AGY Torch / Flashlight shim\n"
                + "STATE=\"$1\"\n"
                + "[ -z \"$STATE\" ] && STATE=\"on\"\n"
                + "ENABLE=\"true\"\n"
                + "if [ \"$STATE\" = \"off\" ] || [ \"$STATE\" = \"0\" ] || [ \"$STATE\" = \"false\" ]; then\n"
                + "  ENABLE=\"false\"\n"
                + "fi\n"
                + "if [ -x /system/bin/cmd ]; then\n"
                + "  /system/bin/cmd camera set-torch-mode 0 \"$STATE\" >/dev/null 2>&1 || true\n"
                + "fi\n"
                + "if [ -x /system/bin/am ]; then\n"
                + "  /system/bin/am broadcast -a com.agy.ACTION_TORCH -p " + pkg + " --ez enabled \"$ENABLE\" --es state \"$STATE\" >/dev/null 2>&1 || true\n"
                + "fi\n"
                + "echo \"Flashlight set to $STATE\"\n"
                + "exit 0\n";
        writeScript(new File(bin, "torch"), script);
        writeScript(new File(bin, "termux-torch"), script);
        writeScript(new File(bin, "termux-camera-torch"), script);
    }

    public static synchronized void installOpenUrlShims(File bin) {
        installOpenUrlShims(bin, null);
    }

    public static synchronized void installOpenUrlShims(File bin, android.content.Context context) {
        if (bin == null) return;
        if (!bin.isDirectory() && !bin.mkdirs() && !bin.isDirectory()) {
            Log.w(TAG, "cannot create " + bin + "; skipping open-url shims");
            return;
        }
        for (String opener : OPEN_URL_SHIMS) {
            writeOpenUrlShim(new File(bin, opener), context);
        }
    }

    public static synchronized void install(RuntimeManager rm) {
        install(rm, false);
    }

    /**
     * Materializes the bionic bridges. The bulk pass (one script per $PREFIX/bin
     * tool, ~400 files) only runs when the marker is missing/stale or {@code force}
     * is set (fresh env install); a warm launch just refreshes the cheap critical
     * shims.
     */
    public static synchronized void install(RuntimeManager rm, boolean force) {
        File bin = rm.getBinDir();
        if (!bin.isDirectory() && !bin.mkdirs() && !bin.isDirectory()) {
            Log.w(TAG, "cannot create " + bin + "; skipping shell bridges");
            return;
        }
        // Always ensure fallback shells and shims exist FIRST
        installFallbackBridges(bin, rm.appContext());
        installOpenUrlShims(bin, rm.appContext());

        File prefix = EnvInstaller.prefix(rm.appContext());
        File prefixBash = new File(prefix, "bin/bash");
        if (!prefixBash.isFile()) {
            Log.w(TAG, "prefix bash missing (" + prefixBash + "); keeping fallback shell bridges");
            return;
        }
        String appId = rm.appContext().getPackageName();
        writeBridge(new File(bin, "bash"), prefix, "bash", appId);
        writeBridge(new File(bin, "sh"), prefix, "bash", appId);
        File[] prefixTools = new File(prefix, "bin").listFiles();
        int toolCount = countFiles(prefixTools);
        File marker = new File(bin, BRIDGE_MARKER);
        if (!force && markerMatches(marker, prefix, toolCount)) {
            return;
        }
        if (prefixTools != null) {
            for (File toolFile : prefixTools) {
                if (toolFile.isFile()) {
                    String name = toolFile.getName();
                    if ("rish".equals(name) || isOpenUrlShim(name)) {
                        continue;
                    }
                    writeBridge(new File(bin, name), prefix, name, appId);
                }
            }
        }
        writeMarker(marker, prefix, toolCount);
    }

    private static int countFiles(File[] files) {
        int n = 0;
        if (files != null) {
            for (File f : files) {
                if (f.isFile()) {
                    n++;
                }
            }
        }
        return n;
    }

    private static boolean markerMatches(File marker, File prefix, int toolCount) {
        if (!marker.isFile()) {
            return false;
        }
        try (InputStream in = new FileInputStream(marker)) {
            byte[] buf = new byte[256];
            int n = in.read(buf);
            String content = n > 0 ? new String(buf, 0, n, Charset.forName("UTF-8")) : "";
            return content.equals(markerContent(prefix, toolCount));
        } catch (IOException e) {
            return false;
        }
    }

    private static void writeMarker(File marker, File prefix, int toolCount) {
        try (OutputStream out = new FileOutputStream(marker)) {
            out.write(markerContent(prefix, toolCount).getBytes(Charset.forName("UTF-8")));
        } catch (IOException e) {
            Log.w(TAG, "cannot write bridge marker " + marker + ": " + e.getMessage());
        }
    }

    /** Version + prefix + tool count: any of these changing forces a rebuild. */
    private static String markerContent(File prefix, int toolCount) {
        return BRIDGE_FORMAT + "\n" + prefix.getAbsolutePath() + "\n" + toolCount + "\n";
    }

    private static boolean isOpenUrlShim(String name) {
        for (String opener : OPEN_URL_SHIMS) {
            if (opener.equals(name)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Writes the AGY URL opener shim. It prints markers for the core stdout
     * reader and sends one signature-protected internal broadcast as a shell-side fallback.
     */
    private static void writeOpenUrlShim(File bridge, android.content.Context context) {
        String pkg = (context != null) ? context.getPackageName() : "com.agy";

        StringBuilder sb = new StringBuilder();
        sb.append("#!/system/bin/sh\n");
        sb.append("# AGY URL opener shim (xdg-open / open / sensible-browser).\n");
        sb.append("unset LD_PRELOAD\n");
        sb.append("unset LD_LIBRARY_PATH\n");
        sb.append("URL=\"$1\"\n");
        sb.append("[ -z \"$URL\" ] && URL=\"$2\"\n");
        sb.append("[ -z \"$URL\" ] && exit 0\n");
        sb.append("echo \"AGY_OPEN_URL=$URL\"\n");
        sb.append("echo \"ANTIGRAVITY_OPEN_URL: $URL\"\n");
        sb.append("if [ -x /system/bin/am ]; then\n");
        sb.append("  /system/bin/am broadcast -a com.agy.ACTION_OPEN_URL -p ").append(pkg).append(" --es url \"$URL\" >/dev/null 2>&1 || true\n");
        sb.append("fi\n");
        sb.append("exit 0\n");
        writeScript(bridge, sb.toString());
    }

    /**
     * Writes one 755 bridge script. It is run by Android's /system/bin/sh (a
     * POSIX shell, no bionic env needed), which then sets PREFIX/LD_LIBRARY_PATH/
     * LD_PRELOAD/PATH for the bionic child only and execs it.
     */
    private static void writeBridge(File bridge, File prefix, String target, String appId) {
        String p = ShellQuote.quote(prefix.getAbsolutePath());
        File filesDir = prefix.getParentFile();
        String filesQuoted = ShellQuote.quote(filesDir != null ? filesDir.getAbsolutePath() : "");
        StringBuilder sb = new StringBuilder();
        sb.append("#!/system/bin/sh\n");
        sb.append("# AGY bridge -> bionic $PREFIX/bin/").append(target).append('\n');
        sb.append("PREFIX=").append(p).append('\n');
        sb.append("AGY_APPLICATION_ID=").append(ShellQuote.quote(appId)).append('\n');
        sb.append("export PREFIX AGY_APPLICATION_ID\n");
        sb.append("export TERMUX__PREFIX=\"$PREFIX\"\n");
        sb.append("export TERMUX__ROOTFS=\"/\"\n");
        if (filesDir != null) {
            sb.append("export TERMUX_APP__DATA_DIR=").append(filesQuoted).append('\n');
        }
        sb.append("_AGY_PRELOAD=\"\"\n");
        sb.append("[ -f \"$PREFIX/lib/libagy_sandbox.so\" ] && _AGY_PRELOAD=\"$PREFIX/lib/libagy_sandbox.so\"\n");
        sb.append("[ -f \"$PREFIX/lib/libtermux-exec.so\" ] && _AGY_PRELOAD=\"${_AGY_PRELOAD:+$_AGY_PRELOAD:}$PREFIX/lib/libtermux-exec.so\"\n");
        sb.append("if [ -n \"$_AGY_PRELOAD\" ]; then\n");
        sb.append("  export LD_PRELOAD=\"$_AGY_PRELOAD\"\n");
        sb.append("else\n");
        sb.append("  unset LD_PRELOAD\n");
        sb.append("fi\n");
        sb.append("unset _AGY_PRELOAD\n");
        sb.append("export LD_LIBRARY_PATH=\"$PREFIX/lib\"\n");
        sb.append("export PATH=\"$PREFIX/bin:/system/bin\"\n");
        sb.append("export OPENSSL_CONF=\"$PREFIX/etc/tls/openssl.cnf\"\n");
        sb.append("_AGY_HOME=\"${HOME:-${TERMUX_APP__DATA_DIR:-}}\"\n");
        sb.append("_AGY_CA=\"$PREFIX/etc/tls/cert.pem\"\n");
        sb.append("[ -n \"$_AGY_HOME\" ] && [ -s \"$_AGY_HOME/etc/tls/cert.pem\" ] && _AGY_CA=\"$_AGY_HOME/etc/tls/cert.pem\"\n");
        sb.append("export SSL_CERT_FILE=\"$_AGY_CA\"\n");
        sb.append("export CURL_CA_BUNDLE=\"$_AGY_CA\"\n");
        sb.append("export GIT_SSL_CAINFO=\"$_AGY_CA\"\n");
        sb.append("export REQUESTS_CA_BUNDLE=\"$_AGY_CA\"\n");
        sb.append("export PIP_CERT=\"$_AGY_CA\"\n");
        sb.append("[ -d \"$PREFIX/etc/tls/certs\" ] && export SSL_CERT_DIR=\"$PREFIX/etc/tls/certs\"\n");
        sb.append("if [ -n \"$_AGY_HOME\" ] && [ -s \"$_AGY_HOME/etc/tls/user-cas.pem\" ]; then\n");
        sb.append("  export NODE_EXTRA_CA_CERTS=\"$_AGY_HOME/etc/tls/user-cas.pem\"\n");
        sb.append("fi\n");
        sb.append("if [ -n \"$_AGY_HOME\" ] && [ -r \"$_AGY_HOME/etc/proxy.env\" ]; then\n");
        sb.append("  . \"$_AGY_HOME/etc/proxy.env\"\n");
        sb.append("fi\n");
        sb.append("export NO_PROXY=\"${NO_PROXY:-127.0.0.1,localhost,::1,.local}\"\n");
        sb.append("export no_proxy=\"${no_proxy:-$NO_PROXY}\"\n");
        sb.append("if [ -n \"${AGY_GODEBUG:-}\" ]; then\n");
        sb.append("  export GODEBUG=\"$AGY_GODEBUG\"\n");
        sb.append("elif [ -z \"${GODEBUG:-}\" ] || [ \"${GODEBUG:-}\" = \"netdns=go\" ]; then\n");
        sb.append("  export GODEBUG=\"netdns=cgo\"\n");
        sb.append("fi\n");
        sb.append("unset _AGY_HOME _AGY_CA\n");
        sb.append("export GIT_CONFIG_NOSYSTEM=1\n");
        sb.append("export GIT_ATTR_NOSYSTEM=1\n");
        sb.append("export GIT_TEMPLATE_DIR=\"$PREFIX/share/git-core/templates\"\n");
        sb.append("export GIT_EXEC_PATH=\"$PREFIX/libexec/git-core\"\n");
        sb.append("export PAGER=\"less -R\"\n");
        sb.append("[ -d \"$PREFIX/share/terminfo\" ] && export TERMINFO=\"$PREFIX/share/terminfo\"\n");
        sb.append("[ -f \"$PREFIX/etc/inputrc\" ] && export INPUTRC=\"$PREFIX/etc/inputrc\"\n");
        if ("bash".equals(target) || "sh".equals(target)) {
            sb.append("_AGY_HAS_RC_ARG=0\n");
            sb.append("for _a in \"$@\"; do\n");
            sb.append("  case \"$_a\" in\n");
            sb.append("    -c|--rcfile|--norc|-l|--login) _AGY_HAS_RC_ARG=1; break ;;\n");
            sb.append("  esac\n");
            sb.append("done\n");
            sb.append("if { [ -n \"${EXEBOXESCAPE:-}\" ] || [ \"${AGY_SANDBOX_ACTIVE:-0}\" = \"1\" ]; } && [ \"${AGY_SANDBOX_BYPASS:-0}\" != \"1\" ] && [ \"${AGY_SANDBOX_IN_WRAPPER:-0}\" != \"1\" ] && [ -x \"$PREFIX/bin/agy-sandbox\" ]; then\n");
            sb.append("  export AGY_SANDBOX_IN_WRAPPER=1\n");
            sb.append("  if [ -x \"$PREFIX/bin/").append(target).append("\" ]; then\n");
            sb.append("    if [ \"$_AGY_HAS_RC_ARG\" -eq 0 ] && [ ! -f \"${HOME:-}/.bashrc\" ] && [ -f \"$PREFIX/etc/bash.bashrc\" ]; then\n");
            sb.append("      exec \"$PREFIX/bin/agy-sandbox\" -- \"$PREFIX/bin/").append(target).append("\" --rcfile \"$PREFIX/etc/bash.bashrc\" \"$@\"\n");
            sb.append("    fi\n");
            sb.append("    exec \"$PREFIX/bin/agy-sandbox\" -- \"$PREFIX/bin/").append(target).append("\" \"$@\"\n");
            sb.append("  fi\n");
            sb.append("  exec \"$PREFIX/bin/agy-sandbox\" -- /system/bin/sh \"$@\"\n");
            sb.append("fi\n");
            sb.append("if [ -x \"$PREFIX/bin/").append(target).append("\" ]; then\n");
            sb.append("  if [ \"$_AGY_HAS_RC_ARG\" -eq 0 ] && [ ! -f \"${HOME:-}/.bashrc\" ] && [ -f \"$PREFIX/etc/bash.bashrc\" ]; then\n");
            sb.append("    exec \"$PREFIX/bin/").append(target).append("\" --rcfile \"$PREFIX/etc/bash.bashrc\" \"$@\"\n");
            sb.append("  fi\n");
            sb.append("  exec \"$PREFIX/bin/").append(target).append("\" \"$@\"\n");
            sb.append("fi\n");
        }
        sb.append("if [ -x \"$PREFIX/bin/").append(target).append("\" ]; then\n");
        sb.append("  exec \"$PREFIX/bin/").append(target).append("\" \"$@\"\n");
        sb.append("else\n");
        sb.append("  exec /system/bin/sh \"$@\"\n");
        sb.append("fi\n");
        writeScript(bridge, sb.toString());
    }

    private static void writeScript(File bridge, String script) {
        try (OutputStream out = new FileOutputStream(bridge)) {
            out.write(script.getBytes(Charset.forName("UTF-8")));
        } catch (IOException e) {
            Log.w(TAG, "cannot write bridge " + bridge + ": " + e.getMessage());
            return;
        }
        bridge.setReadable(true, false);
        bridge.setExecutable(true, false);
        try {
            android.system.Os.chmod(bridge.getAbsolutePath(), 0755);
        } catch (Throwable ignored) {
        }
    }
}
