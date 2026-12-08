package com.agy.gateway;

import android.content.Context;
import com.agy.gateway.handlers.*;
import com.agy.log.CrashRecorder;
import com.agy.log.LogRingBuffer;
import org.json.JSONObject;

/**
 * Dispatches incoming JSON commands from the environment layer to specialized handlers.
 */
public final class GatewayDispatcher {

    private final NotificationHandler notificationHandler;
    private final BrowserHandler browserHandler;
    private final PowerHandler powerHandler;
    private final ClipboardHandler clipboardHandler;
    private final DeviceHandler deviceHandler;
    private final LogRingBuffer logBuffer;
    private final com.agy.log.CommandHistory commandHistory;
    private final ExecHandler execHandler;
    private final ShizukuPlusHandler shizukuPlusHandler;

    private final com.agy.browser.AgentBrowserManager agentBrowserManager;
    private final Context appContext;

    public GatewayDispatcher(Context context, LogRingBuffer logBuffer) {
        this(context, logBuffer, GatewayTokenManager.getInstance(context));
    }

    public GatewayDispatcher(Context context, LogRingBuffer logBuffer, GatewayTokenManager tokenManager) {
        this.appContext = context.getApplicationContext();
        this.notificationHandler = new NotificationHandler(context);
        this.browserHandler = new BrowserHandler(context);
        this.powerHandler = new PowerHandler(context);
        this.clipboardHandler = new ClipboardHandler(context);
        this.deviceHandler = new DeviceHandler(context);
        this.logBuffer = logBuffer;
        this.commandHistory = new com.agy.log.CommandHistory();
        this.execHandler = new ExecHandler(context, this.commandHistory, logBuffer);
        this.shizukuPlusHandler = new ShizukuPlusHandler(context, tokenManager);
        this.agentBrowserManager = com.agy.browser.AgentBrowserManager.getInstance(context);
    }

    public JSONObject dispatch(String command, JSONObject payload) {
        return dispatch(command, payload, "");
    }

    public JSONObject dispatch(String command, JSONObject payload, String authToken) {
        if (payload == null) {
            payload = new JSONObject();
        }
        if (ShizukuPlusHandler.handles(command)) {
            return shizukuPlusHandler.handle(command, payload, authToken, false);
        }

        switch (command) {
            case "notify":
                return notificationHandler.handle(payload);
            case "open_url":
                return browserHandler.handle(payload);
            case "cdp_info":
                return agentBrowserManager.getStatusJson();
            case "cdp_tab":
                return agentBrowserManager.handleGatewayTabCommand(payload);
            case "wakelock":
                return powerHandler.handle(payload);
            case "clipboard":
            case "clipboard_set":
                return clipboardHandler.handle(payload);
            case "system_info":
                return deviceHandler.handleSystemInfo();
            case "network_status":
                return deviceHandler.handleNetworkStatus(payload.optBoolean("refresh", false));
            case "refresh_network":
                return deviceHandler.handleNetworkStatus(true);
            case "vibrate":
                return deviceHandler.handleVibrate(payload);
            case "toast":
                return deviceHandler.handleToast(payload);
            case "logs":
                JSONObject logsResp = new JSONObject();
                try {
                    int tail = payload.optInt("tail", 50);
                    logsResp.put("ok", true);
                    logsResp.put("logs", LogRingBuffer.toJsonArray(logBuffer.getRecent(tail)));
                } catch (Exception ignored) {}
                return logsResp;
            case "exec":
                return execHandler.handle(payload, authToken);
            case "commands":
                JSONObject cmdResp = new JSONObject();
                try {
                    int limit = payload.optInt("limit", 20);
                    cmdResp.put("ok", true);
                    cmdResp.put("commands", com.agy.log.CommandHistory.toJsonArray(commandHistory.getRecent(limit)));
                } catch (Exception ignored) {}
                return cmdResp;
            case "command_get":
                JSONObject singleResp = new JSONObject();
                try {
                    String id = payload.optString("id", "");
                    com.agy.log.CommandRecord rec = commandHistory.getById(id);
                    singleResp.put("ok", rec != null);
                    singleResp.put("command", rec != null ? rec.toJson() : JSONObject.NULL);
                } catch (Exception ignored) {}
                return singleResp;
            case "crash":
                JSONObject crashResp = new JSONObject();
                try {
                    JSONObject latest = CrashRecorder.getLatestCrash();
                    crashResp.put("ok", true);
                    crashResp.put("crash", latest != null ? latest : JSONObject.NULL);
                } catch (Exception ignored) {}
                return crashResp;
            case "sandbox_audit":
                return getSandboxAuditJson(payload.optInt("tail", 50));
            case "sandbox_config":
                return handleSandboxConfig(payload);
            case "ssh_status":
                return com.agy.ssh.SshHostManager.getInstance(appContext).getStatusJson(true);
            case "ssh_config":
                return com.agy.ssh.SshHostManager.getInstance(appContext).configure(payload);
            case "ssh_control":
                return com.agy.ssh.SshHostManager.getInstance(appContext)
                        .handleControl(optNonNullString(payload, "action", "status"));
            case "ssh_add_key":
                return com.agy.ssh.SshHostManager.getInstance(appContext)
                        .addKey(optNonNullString(payload, "key", ""));
            case "ssh_set_password":
                return com.agy.ssh.SshHostManager.getInstance(appContext)
                        .setPassword(optNonNullString(payload, "password", ""));
            case "ssh_remote_hosts":
                return dispatchSshRemote("list_hosts", payload);
            case "ssh_remote_probe":
                return dispatchSshRemote("probe", payload);
            case "ssh_remote_ls":
                return dispatchSshRemote("ls", payload);
            case "ssh_remote_sync":
                return dispatchSshRemote("sync_pull", payload);
            case "ssh_remote_push":
                return dispatchSshRemote("sync_push", payload);
            case "ssh_remote_forget":
                return dispatchSshRemote("forget", payload);
            default:
                JSONObject err = new JSONObject();
                try {
                    err.put("ok", false);
                    err.put("error", "unknown command: " + command);
                } catch (Exception ignored) {}
                return err;
        }
    }

    public com.agy.log.CommandHistory getCommandHistory() {
        return commandHistory;
    }

    public JSONObject getSandboxAuditJson(int tail) {
        JSONObject resp = new JSONObject();
        org.json.JSONArray arr = new org.json.JSONArray();
        try {
            java.io.File logFile = new java.io.File(appContext.getFilesDir(), "logs/sandbox.jsonl");
            if (logFile.isFile()) {
                java.util.List<String> lines = new java.util.ArrayList<>();
                try (java.io.BufferedReader br = new java.io.BufferedReader(
                        new java.io.InputStreamReader(new java.io.FileInputStream(logFile), java.nio.charset.StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        String trimmed = line.trim();
                        if (!trimmed.isEmpty()) {
                            lines.add(trimmed);
                        }
                    }
                }
                int start = Math.max(0, lines.size() - Math.max(1, tail));
                for (int i = start; i < lines.size(); i++) {
                    try {
                        arr.put(new JSONObject(lines.get(i)));
                    } catch (Exception ignored) {}
                }
            }
            java.io.File cfgFile = com.agy.ui.webview.SandboxPrefs.getConfigFile(appContext);
            resp.put("ok", true);
            resp.put("events", arr);
            resp.put("config", com.agy.ui.webview.SandboxPrefs.readConfigJson(cfgFile));
        } catch (Exception e) {
            try {
                resp.put("ok", false);
                resp.put("error", e.getMessage());
            } catch (Exception ignored) {}
        }
        return resp;
    }

    private JSONObject handleSandboxConfig(JSONObject payload) {
        JSONObject resp = new JSONObject();
        try {
            if (payload.has("strict_proot")) {
                com.agy.ui.webview.SandboxPrefs.setStrictProot(appContext, payload.optBoolean("strict_proot", false));
            }
            java.io.File cfgFile = com.agy.ui.webview.SandboxPrefs.getConfigFile(appContext);
            resp.put("ok", true);
            resp.put("config", com.agy.ui.webview.SandboxPrefs.readConfigJson(cfgFile));
        } catch (Exception e) {
            try {
                resp.put("ok", false);
                resp.put("error", e.getMessage());
            } catch (Exception ignored) {}
        }
        return resp;
    }

    private static String optNonNullString(JSONObject payload, String key, String fallback) {
        if (payload == null || !payload.has(key) || payload.isNull(key)) {
            return fallback;
        }
        return payload.optString(key, fallback);
    }

    private JSONObject dispatchSshRemote(String action, JSONObject payload) {
        try {
            JSONObject req = new JSONObject(payload != null ? payload.toString() : "{}");
            req.put("action", action);
            return com.agy.ssh.SshHostManager.getInstance(appContext).handleRemoteAction(req);
        } catch (Exception e) {
            JSONObject err = new JSONObject();
            try {
                err.put("ok", false);
                err.put("error", e.getMessage());
            } catch (Exception ignored) {}
            return err;
        }
    }

    public void releaseResources() {
        powerHandler.releaseAll();
    }
}
