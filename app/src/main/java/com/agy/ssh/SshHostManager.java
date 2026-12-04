package com.agy.ssh;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.util.Log;

import com.agy.install.EnvPaths;
import com.agy.util.IoUtil;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Manages the device's native OpenSSH daemon (sshd) lifecycle via $PREFIX/bin/agy-ssh
 * and provides status/configuration helpers for CoreServerService, AndroidBridge, and Gateway.
 */
public final class SshHostManager {

    private static final String TAG = "SshHostManager";
    private static volatile SshHostManager instance;

    private final Context appContext;
    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "SshHostWorker");
        t.setDaemon(true);
        return t;
    });
    private final ExecutorService remoteExecutor = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "SshRemoteWorker");
        t.setDaemon(true);
        return t;
    });

    public interface RemoteCallback {
        void onComplete(JSONObject result);
    }

    private SshHostManager(Context context) {
        this.appContext = context.getApplicationContext();
    }

    public static SshHostManager getInstance(Context context) {
        if (instance == null) {
            synchronized (SshHostManager.class) {
                if (instance == null) {
                    instance = new SshHostManager(context);
                }
            }
        }
        return instance;
    }

    public void startIfEnabledAsync() {
        executor.execute(() -> {
            try {
                startIfEnabledSync();
            } catch (Throwable t) {
                Log.w(TAG, "async SSH auto-start error: " + t.getMessage());
            }
        });
    }

    public void ensureRunningIfEnabledAsync() {
        if (!SshPrefs.isEnabled(appContext)) {
            return;
        }
        if (isSshdPidAlive(readPidFile())) {
            return;
        }
        startIfEnabledAsync();
    }

    public void onEnvReadyAsync() {
        startIfEnabledAsync();
    }

    public void stopFastAsync() {
        sendTermSignalIfAlive();
        executor.execute(() -> {
            try {
                stop();
            } catch (Throwable t) {
                Log.w(TAG, "async SSH stop error: " + t.getMessage());
            }
        });
    }

    private void startIfEnabledSync() {
        if (!SshPrefs.isEnabled(appContext)) {
            Log.i(TAG, "SSH host disabled by preference; skipping start");
            return;
        }
        File prefix = EnvPaths.prefix(appContext);
        File sshd = new File(prefix, "bin/sshd");
        File agySsh = new File(prefix, "bin/agy-ssh");
        File python3 = new File(prefix, "bin/python3");
        if (!sshd.isFile() || !agySsh.isFile() || !python3.isFile()) {
            Log.i(TAG, "sshd or agy-ssh not yet installed; waiting for EnvInstallScheduler");
            return;
        }
        // Sync Java prefs into $HOME/etc/ssh/config.json before initial start if missing.
        if (!SshPrefs.getConfigFile(appContext).isFile()) {
            SshPrefs.saveConfig(appContext, SshPrefs.readConfig(appContext));
        }
        ExecResult res = runCli(15_000, null, "start");
        if (res.exitCode == 0) {
            Log.i(TAG, "SSH host ready: " + res.output.trim());
        } else {
            Log.w(TAG, "SSH host start failed (rc=" + res.exitCode + "): " + res.output.trim());
        }
    }

    public synchronized JSONObject getStatusJson(boolean includeSecret) {
        JSONObject status = null;
        File prefix = EnvPaths.prefix(appContext);
        File agySsh = new File(prefix, "bin/agy-ssh");
        File python3 = new File(prefix, "bin/python3");
        if (agySsh.isFile() && python3.isFile()) {
            ExecResult res = runCli(5_000, null, "status", "--json");
            if (res.exitCode == 0 && !res.output.trim().isEmpty()) {
                try {
                    status = new JSONObject(res.output);
                } catch (Throwable ignored) {
                }
            }
        }
        if (status == null) {
            status = buildFallbackStatus();
        }
        enrichLanNetworking(status, includeSecret);
        try {
            status.put("ok", true);
        } catch (Throwable ignored) {
        }
        return status;
    }

    public synchronized JSONObject setEnabled(boolean enabled) {
        SshPrefs.setEnabled(appContext, enabled);
        ExecResult res = runCli(15_000, null, enabled ? "enable" : "disable");
        JSONObject status = getStatusJson(true);
        try {
            if (res.exitCode != 0 && !enabled) {
                // Ensure stop attempt did not fail silently; disable stops if running.
                status.put("warning", res.output.trim());
            } else if (res.exitCode != 0) {
                status.put("ok", false);
                status.put("error", res.output.trim());
            }
        } catch (Throwable ignored) {
        }
        return status;
    }

    public synchronized JSONObject start() {
        ExecResult res = runCli(15_000, null, "start");
        return buildActionResponse(res);
    }

    public synchronized JSONObject stop() {
        ExecResult res = runCli(10_000, null, "stop");
        return buildActionResponse(res);
    }

    public synchronized JSONObject restart() {
        ExecResult res = runCli(15_000, null, "restart");
        return buildActionResponse(res);
    }

    public synchronized JSONObject configure(JSONObject payload) {
        if (payload == null) {
            return getStatusJson(true);
        }
        try {
            if (payload.has("port")) {
                int port = SshPrefs.validatePort(payload.getInt("port"));
                ExecResult res = runCli(15_000, null, "set-port", String.valueOf(port));
                if (res.exitCode != 0) {
                    return errorJson(res.output.trim());
                }
            }
            if (payload.has("bind")) {
                String bind = SshPrefs.normalizeBind(payload.getString("bind"));
                ExecResult res = runCli(15_000, null, "bind", bind);
                if (res.exitCode != 0) {
                    return errorJson(res.output.trim());
                }
            }
            if (payload.has("password_auth")) {
                boolean pwAuth = payload.getBoolean("password_auth");
                ExecResult res = runCli(15_000, null, pwAuth ? "enable-password" : "disable-password");
                if (res.exitCode != 0) {
                    return errorJson(res.output.trim());
                }
            }
            if (payload.has("pubkey_auth")) {
                JSONObject cfg = SshPrefs.readConfig(appContext);
                cfg.put("pubkey_auth", payload.getBoolean("pubkey_auth"));
                SshPrefs.saveConfig(appContext, cfg);
                if (getStatusJson(true).optBoolean("running", false)) {
                    runCli(15_000, null, "restart");
                }
            }
            if (payload.has("enabled")) {
                return setEnabled(payload.getBoolean("enabled"));
            }
            // Mirror disk config back into SharedPreferences.
            SshPrefs.saveConfig(appContext, SshPrefs.readConfig(appContext));
            return getStatusJson(true);
        } catch (Throwable e) {
            return errorJson(e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
        }
    }

    public synchronized JSONObject handleControl(String action) {
        String cmd = action == null ? "" : action.trim().toLowerCase();
        switch (cmd) {
            case "status":
                return getStatusJson(true);
            case "start":
                return start();
            case "stop":
                return stop();
            case "restart":
                return restart();
            case "enable":
                return setEnabled(true);
            case "disable":
                return setEnabled(false);
            default:
                return errorJson("Unsupported ssh_control action: " + action);
        }
    }

    public synchronized JSONObject addKey(String publicKey) {
        if (publicKey == null || publicKey.trim().isEmpty()) {
            return errorJson("Public key cannot be empty");
        }
        ExecResult res = runCli(10_000, publicKey.trim() + "\n", "add-key", "--stdin");
        if (res.exitCode != 0) {
            return errorJson(res.output.trim());
        }
        JSONObject st = getStatusJson(true);
        try {
            st.put("message", res.output.trim());
        } catch (Throwable ignored) {
        }
        return st;
    }

    public synchronized JSONObject setPassword(String password) {
        if (password == null || password.isEmpty() || password.contains("\n") || password.contains("\r")) {
            return errorJson("Password must be non-empty and single-line");
        }
        ExecResult res = runCli(15_000, password + "\n", "set-password", "--stdin");
        if (res.exitCode != 0) {
            return errorJson(res.output.trim());
        }
        SshPrefs.saveConfig(appContext, SshPrefs.readConfig(appContext));
        JSONObject st = getStatusJson(true);
        try {
            st.put("message", res.output.trim());
        } catch (Throwable ignored) {
        }
        return st;
    }

    private JSONObject buildActionResponse(ExecResult res) {
        SshPrefs.saveConfig(appContext, SshPrefs.readConfig(appContext));
        JSONObject st = getStatusJson(true);
        if (res.exitCode != 0) {
            try {
                st.put("ok", false);
                st.put("error", res.output.trim());
            } catch (Throwable ignored) {
            }
        }
        return st;
    }

    private JSONObject errorJson(String msg) {
        JSONObject obj = new JSONObject();
        try {
            obj.put("ok", false);
            obj.put("error", msg == null || msg.isEmpty() ? "SSH operation failed" : msg);
        } catch (Throwable ignored) {
        }
        return obj;
    }

    private JSONObject buildFallbackStatus() {
        JSONObject cfg = SshPrefs.readConfig(appContext);
        File prefix = EnvPaths.prefix(appContext);
        File sshd = new File(prefix, "bin/sshd");
        File sftp = new File(prefix, "libexec/sftp-server");
        File home = appContext.getFilesDir();
        String user = resolveUsername();
        int port = cfg.optInt("port", SshPrefs.DEFAULT_PORT);

        JSONObject st = new JSONObject();
        try {
            st.put("installed", sshd.isFile());
            st.put("sftp_installed", sftp.isFile());
            st.put("running", isSshdPidAlive(readPidFile()));
            st.put("enabled", cfg.optBoolean("enabled", true));
            st.put("port", port);
            st.put("bind", cfg.optString("bind", "all"));
            st.put("user", user);
            st.put("pubkey_auth", cfg.optBoolean("pubkey_auth", true));
            st.put("password_auth", cfg.optBoolean("password_auth", true));
            st.put("has_password", new File(home, ".termux_authinfo").isFile());
            st.put("adb_command", "adb forward tcp:" + port + " tcp:" + port + " && ssh -p " + port + " " + user + "@127.0.0.1");
            st.put("home", home.getAbsolutePath());
        } catch (Throwable ignored) {
        }
        return st;
    }

    private void enrichLanNetworking(JSONObject status, boolean includeSecret) {
        try {
            String bind = status.optString("bind", "all");
            int port = status.optInt("port", SshPrefs.DEFAULT_PORT);
            String user = status.optString("user", resolveUsername());

            Set<String> mergedIps = new LinkedHashSet<>();
            if ("all".equals(bind)) {
                JSONArray cliIps = status.optJSONArray("ips");
                if (cliIps != null) {
                    for (int i = 0; i < cliIps.length(); i++) {
                        String ip = cliIps.optString(i, "").trim();
                        if (!ip.isEmpty()) {
                            mergedIps.add(ip);
                        }
                    }
                }
                mergedIps.addAll(collectLanIpv4s(appContext));
            }

            JSONArray ipsArr = new JSONArray();
            JSONArray cmdsArr = new JSONArray();
            for (String ip : mergedIps) {
                ipsArr.put(ip);
                cmdsArr.put("ssh -p " + port + " " + user + "@" + ip);
            }
            status.put("ips", ipsArr);
            status.put("connect_commands", cmdsArr);
            if (!status.has("adb_command") || status.optString("adb_command", "").isEmpty()) {
                status.put("adb_command",
                        "adb forward tcp:" + port + " tcp:" + port + " && ssh -p " + port + " " + user + "@127.0.0.1");
            }

            if (!includeSecret) {
                status.remove("initial_password");
            }
        } catch (Throwable ignored) {
        }
    }

    public static List<String> collectLanIpv4s(Context context) {
        Set<String> ips = new LinkedHashSet<>();
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null) {
                Network active = cm.getActiveNetwork();
                if (active != null) {
                    LinkProperties lp = cm.getLinkProperties(active);
                    if (lp != null) {
                        for (LinkAddress la : lp.getLinkAddresses()) {
                            InetAddress addr = la.getAddress();
                            if (isUsefulLanIpv4(addr)) {
                                ips.add(addr.getHostAddress());
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        if (ips.isEmpty()) {
            try {
                Enumeration<NetworkInterface> nics = NetworkInterface.getNetworkInterfaces();
                if (nics != null) {
                    for (NetworkInterface nic : Collections.list(nics)) {
                        if (!nic.isUp() || nic.isLoopback()) {
                            continue;
                        }
                        for (InetAddress addr : Collections.list(nic.getInetAddresses())) {
                            if (isUsefulLanIpv4(addr)) {
                                ips.add(addr.getHostAddress());
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return new ArrayList<>(ips);
    }

    private static boolean isUsefulLanIpv4(InetAddress addr) {
        return addr instanceof Inet4Address
                && !addr.isLoopbackAddress()
                && !addr.isLinkLocalAddress()
                && !addr.isAnyLocalAddress();
    }

    private String resolveUsername() {
        try {
            String u = System.getenv("USER");
            if (u != null && !u.trim().isEmpty()) {
                return u.trim();
            }
        } catch (Throwable ignored) {
        }
        return "u0_a" + (android.os.Process.myUid() % 10000);
    }

    private int readPidFile() {
        File pidFile = new File(SshPrefs.getSshEtcDir(appContext), "sshd.pid");
        if (!pidFile.isFile()) {
            return -1;
        }
        try (FileInputStream in = new FileInputStream(pidFile)) {
            String raw = IoUtil.readAll(in, StandardCharsets.UTF_8.name());
            return Integer.parseInt(raw.trim());
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private boolean isSshdPidAlive(int pid) {
        if (pid <= 1) {
            return false;
        }
        File cmdline = new File("/proc/" + pid + "/cmdline");
        if (!cmdline.isFile()) {
            return false;
        }
        try (FileInputStream in = new FileInputStream(cmdline)) {
            byte[] buf = new byte[512];
            int n = in.read(buf);
            if (n <= 0) {
                return false;
            }
            String text = new String(buf, 0, n, StandardCharsets.UTF_8);
            String[] parts = text.split("\0");
            if (parts.length == 0 || !parts[0].endsWith("/sshd") && !"sshd".equals(parts[0])) {
                return false;
            }
            String expectedCfg = new File(SshPrefs.getSshEtcDir(appContext), "sshd_config").getAbsolutePath();
            for (String p : parts) {
                if (expectedCfg.equals(p)) {
                    return true;
                }
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void sendTermSignalIfAlive() {
        int pid = readPidFile();
        if (isSshdPidAlive(pid)) {
            try {
                android.os.Process.sendSignal(pid, 15);
            } catch (Throwable ignored) {
            }
        }
    }

    public void handleRemoteActionAsync(final JSONObject req, final RemoteCallback cb) {
        remoteExecutor.execute(() -> {
            JSONObject res;
            try {
                res = handleRemoteAction(req);
            } catch (Throwable t) {
                res = errorJson(t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage());
            }
            if (cb != null) {
                cb.onComplete(res);
            }
        });
    }

    private static String optNonNullString(JSONObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.isNull(key)) {
            return "";
        }
        return obj.optString(key, "").trim();
    }

    public JSONObject handleRemoteAction(JSONObject req) {
        if (req == null) {
            return errorJson("Empty SSH remote request");
        }
        String action = optNonNullString(req, "action").toLowerCase();
        String host = optNonNullString(req, "host");
        String configFile = optNonNullString(req, "configFile");
        String password = req.has("password") && !req.isNull("password") ? req.optString("password", "") : null;
        if (password != null && password.isEmpty()) {
            password = null;
        }
        boolean hasPassword = password != null;
        String stdinPayload = hasPassword ? (password + "\n") : null;

        List<String> args = new ArrayList<>();
        long timeoutMs = 30_000L;
        switch (action) {
            case "list_hosts":
                args.add("list-hosts");
                if (!configFile.isEmpty()) {
                    args.add("--config");
                    args.add(configFile);
                }
                args.add("--json");
                timeoutMs = 15_000L;
                break;
            case "probe":
                if (host.isEmpty()) {
                    return errorJson("Host is required");
                }
                args.add("probe");
                args.add(host);
                if (!configFile.isEmpty()) {
                    args.add("--config");
                    args.add(configFile);
                }
                if (hasPassword) {
                    args.add("--password-stdin");
                }
                args.add("--json");
                timeoutMs = 25_000L;
                break;
            case "ls":
                if (host.isEmpty()) {
                    return errorJson("Host is required");
                }
                args.add("ls");
                args.add(host);
                String path = optNonNullString(req, "path");
                if (!path.isEmpty()) {
                    args.add("--path");
                    args.add(path);
                }
                if (!configFile.isEmpty()) {
                    args.add("--config");
                    args.add(configFile);
                }
                if (hasPassword) {
                    args.add("--password-stdin");
                }
                args.add("--json");
                timeoutMs = 30_000L;
                break;
            case "sync_pull":
                if (host.isEmpty()) {
                    return errorJson("Host is required");
                }
                String remotePath = optNonNullString(req, "remotePath");
                if (remotePath.isEmpty()) {
                    return errorJson("remotePath is required");
                }
                args.add("sync-pull");
                args.add(host);
                args.add("--remote-path");
                args.add(remotePath);
                String localPath = optNonNullString(req, "localPath");
                if (!localPath.isEmpty()) {
                    args.add("--local-path");
                    args.add(localPath);
                }
                if (!configFile.isEmpty()) {
                    args.add("--config");
                    args.add(configFile);
                }
                if (hasPassword) {
                    args.add("--password-stdin");
                }
                args.add("--json");
                timeoutMs = 180_000L;
                break;
            case "sync_push":
                String pushLocal = optNonNullString(req, "localPath");
                if (pushLocal.isEmpty()) {
                    return errorJson("localPath is required");
                }
                args.add("sync-push");
                args.add(pushLocal);
                if (!host.isEmpty()) {
                    args.add("--host");
                    args.add(host);
                }
                String pushRemote = optNonNullString(req, "remotePath");
                if (!pushRemote.isEmpty()) {
                    args.add("--remote-path");
                    args.add(pushRemote);
                }
                if (!configFile.isEmpty()) {
                    args.add("--config");
                    args.add(configFile);
                }
                if (hasPassword) {
                    args.add("--password-stdin");
                }
                args.add("--json");
                timeoutMs = 180_000L;
                break;
            case "forget":
                if (host.isEmpty()) {
                    return errorJson("Host is required");
                }
                args.add("forget");
                args.add(host);
                if (!configFile.isEmpty()) {
                    args.add("--config");
                    args.add(configFile);
                }
                args.add("--json");
                timeoutMs = 10_000L;
                break;
            default:
                return errorJson("Unsupported SSH remote action: " + action);
        }

        ExecResult res = runScriptCli("agy-ssh-remote", timeoutMs, stdinPayload, args.toArray(new String[0]));
        JSONObject out = null;
        String trimmed = res.output.trim();
        if (!trimmed.isEmpty()) {
            try {
                out = new JSONObject(trimmed);
            } catch (Throwable ignored) {
                int brace = trimmed.indexOf('{');
                if (brace >= 0) {
                    try {
                        out = new JSONObject(trimmed.substring(brace));
                    } catch (Throwable ignored2) {
                    }
                }
            }
        }
        if (out == null) {
            out = errorJson(trimmed.isEmpty() ? ("agy-ssh-remote exited " + res.exitCode) : trimmed);
        }
        if ("list_hosts".equals(action)) {
            try {
                out.put("deviceSshHost", getStatusJson(true));
            } catch (Throwable ignored) {
            }
        }
        return out;
    }

    private ExecResult runCli(long timeoutMs, String stdinText, String... args) {
        return runScriptCli("agy-ssh", timeoutMs, stdinText, args);
    }

    private ExecResult runScriptCli(String scriptName, long timeoutMs, String stdinText, String... args) {
        File files = appContext.getFilesDir();
        File prefix = EnvPaths.prefix(appContext);
        File python3 = new File(prefix, "bin/python3");
        File script = new File(prefix, "bin/" + scriptName);
        if (!python3.isFile() || !script.isFile()) {
            return new ExecResult(127, scriptName + " or python3 not installed in " + prefix.getAbsolutePath());
        }

        List<String> cmd = new ArrayList<>();
        cmd.add(python3.getAbsolutePath());
        cmd.add(script.getAbsolutePath());
        Collections.addAll(cmd, args);

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.directory(files);
        pb.redirectErrorStream(true);
        java.util.Map<String, String> env = pb.environment();
        env.put("HOME", files.getAbsolutePath());
        env.put("PREFIX", prefix.getAbsolutePath());
        env.put("TERMUX__PREFIX", prefix.getAbsolutePath());
        env.put("TERMUX__ROOTFS", "/");
        env.put("TERMUX_APP__DATA_DIR", files.getAbsolutePath());
        env.put("PATH", prefix.getAbsolutePath() + "/bin:/system/bin");
        env.put("LD_LIBRARY_PATH", prefix.getAbsolutePath() + "/lib");
        env.put("TMPDIR", prefix.getAbsolutePath() + "/tmp");

        File sandboxSo = new File(prefix, "lib/libagy_sandbox.so");
        File termuxExecSo = new File(prefix, "lib/libtermux-exec.so");
        if (sandboxSo.isFile() && termuxExecSo.isFile()) {
            env.put("LD_PRELOAD", sandboxSo.getAbsolutePath() + ":" + termuxExecSo.getAbsolutePath());
        } else if (sandboxSo.isFile()) {
            env.put("LD_PRELOAD", sandboxSo.getAbsolutePath());
        }

        Process proc = null;
        try {
            proc = pb.start();
            if (stdinText != null) {
                try (OutputStream os = proc.getOutputStream()) {
                    os.write(stdinText.getBytes(StandardCharsets.UTF_8));
                    os.flush();
                }
            } else {
                proc.getOutputStream().close();
            }

            final ByteArrayOutputStream baos = new ByteArrayOutputStream();
            final InputStream is = proc.getInputStream();
            Thread reader = new Thread(() -> {
                try {
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = is.read(buf)) != -1) {
                        baos.write(buf, 0, n);
                    }
                } catch (Throwable ignored) {
                } finally {
                    try {
                        is.close();
                    } catch (Throwable ignored) {
                    }
                }
            }, "SshCliReader");
            reader.setDaemon(true);
            reader.start();

            boolean finished = proc.waitFor(timeoutMs, TimeUnit.MILLISECONDS);
            if (!finished) {
                proc.destroyForcibly();
                reader.join(500);
                return new ExecResult(124, "agy-ssh timed out");
            }
            reader.join(1000);
            return new ExecResult(proc.exitValue(), baos.toString(StandardCharsets.UTF_8.name()));
        } catch (Throwable e) {
            if (proc != null) {
                proc.destroyForcibly();
            }
            return new ExecResult(1, e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
        }
    }

    private static final class ExecResult {
        final int exitCode;
        final String output;

        ExecResult(int exitCode, String output) {
            this.exitCode = exitCode;
            this.output = output == null ? "" : output;
        }
    }
}
