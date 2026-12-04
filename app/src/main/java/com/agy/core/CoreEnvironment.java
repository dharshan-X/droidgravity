package com.agy.core;

import android.util.Log;

import com.agy.runtime.RuntimeManager;

import java.io.File;
import java.util.Map;

/** Builds the environment for the glibc core child process. */
public final class CoreEnvironment {

    private static final String TAG = "CoreEnvironment";

    private CoreEnvironment() {
    }

    public static void apply(RuntimeManager rm, ProcessBuilder pb) {
        File files = rm.appContext().getFilesDir();
        File bin = rm.getBinDir();
        Map<String, String> env = pb.environment();
        // HOME is the app files dir and never a temp dir; it is stable across
        // builds so the core always finds $HOME/.gemini (token, config, chats).
        env.put("HOME", files.getAbsolutePath());
        env.put("TMPDIR", rm.appContext().getCacheDir().getAbsolutePath());
        Log.i(TAG, "core env: HOME=" + files.getAbsolutePath()
                + " appDataDir=" + rm.getAppDataDir().getAbsolutePath()
                + " projectsDir=" + rm.getProjectsDir().getAbsolutePath()
                + " TMPDIR=" + rm.appContext().getCacheDir().getAbsolutePath());
        File prefix = new File(files, com.agy.install.EnvPaths.PREFIX_DIR);
        applyTlsEnvironment(rm.appContext(), env, rm.getCertFile());
        String inheritedPath = env.get("PATH");
        env.put("PATH", bin.getAbsolutePath()
                + (inheritedPath == null || inheritedPath.isEmpty() ? "" : ":" + inheritedPath));
        // The core's PTY spawner uses $SHELL (or falls back to /bin/bash, which
        // does not exist on Android). Prefer runtime/bin/bash bridge so Bionic
        // tools inherit LD_PRELOAD (libtermux-exec + libagy_sandbox), PATH, and
        // sandbox routing, then fallback to prefix bash and Android's sh.
        env.put("PREFIX", prefix.getAbsolutePath());
        env.put("TERMUX__PREFIX", prefix.getAbsolutePath());
        env.put("TERMUX__ROOTFS", "/");
        env.put("TERMUX_APP__DATA_DIR", files.getAbsolutePath());
        applyProxyEnvironment(env, com.agy.net.DnsCollector.collectSnapshot(rm.appContext()));
        File prefixBash = new File(prefix, com.agy.install.EnvPaths.BASH_REL);
        File runtimeBash = new File(bin, "bash");
        if (runtimeBash.isFile() && runtimeBash.canExecute()) {
            env.put("SHELL", runtimeBash.getAbsolutePath());
        } else if (prefixBash.isFile() && prefixBash.canExecute()) {
            env.put("SHELL", prefixBash.getAbsolutePath());
        } else {
            env.put("SHELL", "/system/bin/sh");
        }
        // PTY children need a terminal type, and the bootstrap prefix ships the
        // terminfo database that resolves it.
        env.put("TERM", "xterm-256color");
        File terminfo = new File(prefix, "share/terminfo");
        if (terminfo.isDirectory()) {
            env.put("TERMINFO", terminfo.getAbsolutePath());
        }
        File inputrc = new File(prefix, "etc/inputrc");
        if (inputrc.isFile()) {
            env.put("INPUTRC", inputrc.getAbsolutePath());
        }
        env.put("LANG", "C.UTF-8");
        env.put("LC_ALL", "C.UTF-8");

        // Pure-Go resolver keeps DNS independent of Android's missing /etc.
        String godebug = env.get("GODEBUG");
        env.put("GODEBUG", godebug == null || godebug.isEmpty()
                ? "netdns=go" : godebug + ",netdns=go");
        // Emits "ANTIGRAVITY_OPEN_URL: <url>" directly to stdout from language_server
        // so OpenUrlWatcher captures the auth URL and opens the external browser reliably.
        env.put("ANTIGRAVITY_VSCODE_HOST", "1");
        // Configure browser and desktop environment so core OAuth/open tools find the browser
        File xdgOpen = new File(bin, "xdg-open");
        env.put("BROWSER", xdgOpen.getAbsolutePath());
        File chromeDevToolsMcp = new File(bin, "chrome-devtools-mcp.py");
        env.put("CHROME_DEVTOOLS_MCP_JS", chromeDevToolsMcp.getAbsolutePath());
        env.put("DISPLAY", ":0");
        env.put("WAYLAND_DISPLAY", "wayland-0");
        env.put("XDG_CURRENT_DESKTOP", "X-Generic");
        env.put("XDG_DATA_DIRS", rm.getRuntimeDir().getAbsolutePath());
        env.put("XDG_DATA_HOME", new File(files, ".local/share").getAbsolutePath());
        env.put("XDG_CONFIG_HOME", new File(files, ".config").getAbsolutePath());
        // The glibc loader resolves libraries via --library-path; keep bionic's out of the way.
        env.remove("LD_LIBRARY_PATH");
        // Do NOT export LD_PRELOAD into the process environment!
        // liblse_compat.so is a GLIBC library; exporting it in env causes Bionic's
        // dynamic linker to crash when executing /system/bin/sh (xdg-open, bridges, termux).
        // RuntimeManager.coreCommand() already preloads it into language_server via the
        // glibc loader's CLI argument: --preload <path>/liblse_compat.so.
        env.remove("LD_PRELOAD");
    }

    /** Applies unified TLS certificate bundle, OpenSSL config, and Node extra CAs to a process env. */
    public static void applyTlsEnvironment(
            android.content.Context ctx, Map<String, String> env, File fallbackCert) {
        if (ctx == null || env == null) {
            return;
        }
        File prefix = com.agy.install.EnvPaths.prefix(ctx);
        File caFile = com.agy.net.CaBundleSync.resolveReadableCaFile(ctx, fallbackCert);
        if (caFile != null && caFile.isFile()) {
            String caPath = caFile.getAbsolutePath();
            env.put("SSL_CERT_FILE", caPath);
            env.put("CURL_CA_BUNDLE", caPath);
            env.put("GIT_SSL_CAINFO", caPath);
            env.put("REQUESTS_CA_BUNDLE", caPath);
            env.put("PIP_CERT", caPath);
        }
        File opensslConf = new File(prefix, "etc/tls/openssl.cnf");
        if (opensslConf.isFile()) {
            env.put("OPENSSL_CONF", opensslConf.getAbsolutePath());
        }
        File certDir = new File(prefix, "etc/tls/certs");
        if (certDir.isDirectory()) {
            env.put("SSL_CERT_DIR", certDir.getAbsolutePath());
        }
        File userCas = com.agy.net.CaBundleSync.userExtraFile(ctx);
        if (userCas.isFile() && userCas.length() > 0) {
            env.put("NODE_EXTRA_CA_CERTS", userCas.getAbsolutePath());
        } else {
            env.remove("NODE_EXTRA_CA_CERTS");
        }
    }

    /** Applies active system HTTP proxy and NO_PROXY exclusions to a process environment map. */
    public static void applyProxyEnvironment(
            Map<String, String> env, com.agy.net.DnsCollector.NetworkSnapshot snap) {
        if (env == null || snap == null) {
            return;
        }
        String noProxy = snap.effectiveNoProxy();
        env.put("NO_PROXY", noProxy);
        env.put("no_proxy", noProxy);
        String proxyUrl = snap.httpProxyUrl();
        if (!proxyUrl.isEmpty()) {
            env.put("HTTP_PROXY", proxyUrl);
            env.put("HTTPS_PROXY", proxyUrl);
            env.put("ALL_PROXY", proxyUrl);
            env.put("http_proxy", proxyUrl);
            env.put("https_proxy", proxyUrl);
            env.put("all_proxy", proxyUrl);
        } else {
            env.remove("HTTP_PROXY");
            env.remove("HTTPS_PROXY");
            env.remove("ALL_PROXY");
            env.remove("http_proxy");
            env.remove("https_proxy");
            env.remove("all_proxy");
        }
    }
}
