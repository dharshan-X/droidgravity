package com.agy.gateway.handlers;

import android.content.Context;
import android.util.Log;

import com.agy.BuildConfig;
import com.agy.log.CommandHistory;
import com.agy.log.CommandRecord;
import com.agy.log.LogRingBuffer;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Handles command execution requests with detailed telemetry, outputs, and exit codes.
 */
public final class ExecHandler {

    private static final String TAG = "ExecHandler";
    private final Context context;
    private final CommandHistory history;
    private final LogRingBuffer logBuffer;

    public ExecHandler(Context context, CommandHistory history, LogRingBuffer logBuffer) {
        this.context = context.getApplicationContext();
        this.history = history;
        this.logBuffer = logBuffer;
    }

    public JSONObject handle(JSONObject payload) {
        return handle(payload, "");
    }

    public JSONObject handle(JSONObject payload, String authToken) {
        String cmd = payload.optString("cmd", "").trim();
        String source = payload.optString("source", "agent");
        long timeoutMs = payload.optLong("timeout_ms", 30000);
        boolean useRish = payload.optBoolean("rish", false);
        boolean detached = payload.optBoolean("detached", false);
        boolean unsandboxed = payload.optBoolean("unsandboxed", false);
        String cwdPath = payload.optString("cwd", context.getFilesDir().getAbsolutePath());

        String cmdId = "cmd_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 4);
        long startTime = System.currentTimeMillis();

        if (cmd.isEmpty()) {
            JSONObject err = new JSONObject();
            try {
                err.put("ok", false);
                err.put("error", "empty command");
            } catch (Exception ignored) {}
            return err;
        }

        if (useRish) {
            return handleElevatedShizuku(cmd, source, cmdId, startTime, timeoutMs, detached, payload, authToken);
        }

        if (BuildConfig.DEBUG) {
            String startMsg = String.format("[EXEC] START [%s] (source=%s): %s", cmdId, source, cmd);
            Log.d(TAG, startMsg);
            if (logBuffer != null) {
                logBuffer.append("exec", "DEBUG", startMsg);
            }
        }

        int exitCode = -1;
        StringBuilder stdoutBuf = new StringBuilder();
        StringBuilder stderrBuf = new StringBuilder();
        String status = "ERROR";
        boolean sandboxed = false;
        int sandboxTier = 0;

        try {
            String home = context.getFilesDir().getAbsolutePath();
            File agySandbox = new File(home, "usr/bin/agy-sandbox");
            File prefixPython = new File(home, "usr/bin/python3");
            File prefixBash = new File(home, "usr/bin/bash");
            String shellExe = (prefixBash.isFile() && prefixBash.canExecute())
                    ? prefixBash.getAbsolutePath() : "/system/bin/sh";

            ProcessBuilder pb;
            if (useRish) {
                pb = new ProcessBuilder(resolveRishPath(), "-c", cmd);
            } else if (!unsandboxed && agySandbox.isFile() && agySandbox.canExecute()) {
                sandboxed = true;
                sandboxTier = com.agy.ui.webview.SandboxPrefs.isStrictProot(context) ? 2 : 1;
                if (prefixPython.isFile() && prefixPython.canExecute()) {
                    pb = new ProcessBuilder(
                            prefixPython.getAbsolutePath(),
                            agySandbox.getAbsolutePath(),
                            "--tier", String.valueOf(sandboxTier),
                            "--source", "gateway:" + source,
                            "--workspace", cwdPath,
                            "--",
                            shellExe, "-c", cmd
                    );
                } else {
                    pb = new ProcessBuilder(
                            agySandbox.getAbsolutePath(),
                            "--tier", String.valueOf(sandboxTier),
                            "--source", "gateway:" + source,
                            "--workspace", cwdPath,
                            "--",
                            shellExe, "-c", cmd
                    );
                }
            } else {
                pb = new ProcessBuilder("/system/bin/sh", "-c", cmd);
            }

            File cwd = new File(cwdPath);
            if (cwd.isDirectory()) {
                pb.directory(cwd);
            }

            pb.environment().put("HOME", home);
            pb.environment().put("PREFIX", home + "/usr");
            pb.environment().put("TERMUX__PREFIX", home + "/usr");
            pb.environment().put("TERMUX_APP__DATA_DIR", home);
            pb.environment().put("PATH", home + "/usr/bin:" + home + "/runtime/bin:/system/bin:" + System.getenv("PATH"));
            pb.environment().put("RISH_APPLICATION_ID", context.getPackageName());
            com.agy.core.CoreEnvironment.applyTlsEnvironment(
                    context, pb.environment(), new File(home, "runtime/certs/ca-certificates.crt"));
            com.agy.core.CoreEnvironment.applyProxyEnvironment(
                    pb.environment(), com.agy.net.DnsCollector.collectSnapshot(context));
            String currentGoDebug = pb.environment().get("GODEBUG");
            if (currentGoDebug == null || currentGoDebug.isEmpty() || "netdns=go".equals(currentGoDebug)) {
                pb.environment().put("GODEBUG", "netdns=cgo");
            }
            if (useRish || !sandboxed) {
                pb.environment().remove("LD_LIBRARY_PATH");
            } else {
                pb.environment().put("LD_LIBRARY_PATH", home + "/usr/lib");
            }

            Process proc = pb.start();

            // Read stdout and stderr in background threads to avoid buffer deadlocks
            Thread outThread = new Thread(() -> drainStream(proc.getInputStream(), stdoutBuf), "StdoutDrain");
            Thread errThread = new Thread(() -> drainStream(proc.getErrorStream(), stderrBuf), "StderrDrain");
            outThread.start();
            errThread.start();

            boolean finished = proc.waitFor(timeoutMs, TimeUnit.MILLISECONDS);
            if (finished) {
                exitCode = proc.exitValue();
                outThread.join(500);
                errThread.join(500);
                status = (exitCode == 0) ? "SUCCESS" : "FAILED";
            } else {
                proc.destroy();
                status = "TIMEOUT";
                stderrBuf.append("\n[Process timed out after ").append(timeoutMs).append("ms]");
            }
        } catch (Exception e) {
            status = "ERROR";
            stderrBuf.append("\nExecution exception: ").append(e.getMessage());
            Log.w(TAG, "exec error: " + e.getMessage());
        }

        long durationMs = System.currentTimeMillis() - startTime;
        String stdoutStr = stdoutBuf.toString().trim();
        String stderrStr = stderrBuf.toString().trim();

        CommandRecord record = new CommandRecord(cmdId, startTime, cmd, exitCode, durationMs, stdoutStr, stderrStr, status, source);
        if (history != null) {
            history.record(record);
        }

        if (BuildConfig.DEBUG) {
            String endMsg = String.format("[EXEC] DONE [%s] (exit=%d, %dms, status=%s)", cmdId, exitCode, durationMs, status);
            Log.d(TAG, endMsg);
            if (logBuffer != null) {
                logBuffer.append("exec", (exitCode == 0 ? "INFO" : "WARN"), endMsg);
                if (!stderrStr.isEmpty()) {
                    logBuffer.append("exec", "WARN", "[stderr] " + stderrStr);
                }
            }
        }

        JSONObject resp = record.toJson();
        try {
            resp.put("ok", "SUCCESS".equals(status));
            resp.put("sandboxed", sandboxed);
            resp.put("sandbox_tier", sandboxTier);
        } catch (Exception ignored) {}
        return resp;
    }

    private JSONObject handleElevatedShizuku(String cmd, String source, String cmdId, long startTime,
                                             long timeoutMs, boolean detached, JSONObject payload, String authToken) {
        com.agy.gateway.GatewayTokenManager tokMgr = com.agy.gateway.GatewayTokenManager.getInstance(context);
        String tokenCandidate = (authToken != null && !authToken.isEmpty())
                ? authToken : payload.optString("auth_token", "");
        if (!tokMgr.isValid(tokenCandidate)) {
            JSONObject err = new JSONObject();
            try {
                err.put("ok", false);
                err.put("code", "UNAUTHORIZED_SANDBOX");
                err.put("error", "Elevated rish/shizuku exec requires valid X-Agy-Gateway-Token (blocked inside agy-sandbox).");
            } catch (Exception ignored) {}
            return err;
        }
        if (!com.agy.shell.ShizukuPlusPrefs.isScopeEnabled(context, com.agy.shell.ShizukuPlusPrefs.SCOPE_SHELL_EXEC)) {
            JSONObject err = new JSONObject();
            try {
                err.put("ok", false);
                err.put("code", "SCOPE_DISABLED");
                err.put("error", "Scope 'shell_exec' is disabled in Shizuku+ Settings.");
            } catch (Exception ignored) {}
            return err;
        }
        com.agy.shell.ShizukuPlusManager mgr = com.agy.shell.ShizukuPlusManager.getInstance(context);
        com.agy.shell.ShizukuPlusManager.ShellResult res = mgr.runShellCommand(cmd, timeoutMs, detached);
        String status = res.timedOut ? "TIMEOUT" : (res.ok ? "SUCCESS" : "FAILED");
        long durationMs = res.durationMs;
        CommandRecord record = new CommandRecord(cmdId, startTime, cmd, res.exitCode, durationMs, res.stdout, res.stderr, status, source);
        if (history != null) {
            history.record(record);
        }
        JSONObject resp = record.toJson();
        try {
            resp.put("ok", res.ok);
            resp.put("sandboxed", false);
            resp.put("sandbox_tier", 0);
            resp.put("transport", res.transport);
            resp.put("detached", res.detached);
        } catch (Exception ignored) {}
        return resp;
    }

    private static void drainStream(InputStream in, StringBuilder out) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (out.length() > 0) {
                    out.append("\n");
                }
                out.append(line);
            }
        } catch (Exception ignored) {}
    }

    private String resolveRishPath() {
        File files = context.getFilesDir();
        File[] candidates = new File[]{
                new File(files, "usr/bin/rish"),
                new File(files, "runtime/bin/rish"),
                new File(files, "bin/rish")
        };
        for (File candidate : candidates) {
            if (candidate.exists() && candidate.canExecute()) {
                return candidate.getAbsolutePath();
            }
        }
        for (File candidate : candidates) {
            if (candidate.exists()) {
                return candidate.getAbsolutePath();
            }
        }
        return new File(files, "usr/bin/rish").getAbsolutePath();
    }
}
