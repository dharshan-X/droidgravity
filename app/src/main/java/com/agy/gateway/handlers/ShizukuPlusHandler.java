package com.agy.gateway.handlers;

import android.content.Context;

import com.agy.gateway.GatewayTokenManager;
import com.agy.gateway.handlers.plus.PlusAutomationHandler;
import com.agy.gateway.handlers.plus.PlusDeviceWindowHandler;
import com.agy.gateway.handlers.plus.PlusExperimentalHandler;
import com.agy.gateway.handlers.plus.PlusInspectorHandler;
import com.agy.gateway.handlers.plus.PlusPackageProcessHandler;
import com.agy.gateway.handlers.plus.PlusStorageHandler;
import com.agy.gateway.handlers.plus.PlusSupport;
import com.agy.shell.ShizukuPlusManager;
import com.agy.shell.ShizukuPlusPrefs;

import org.json.JSONObject;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Gatekeeper and unified router for all shizuku_* and plus_* Gateway / Hub actions.
 * Enforces:
 * 1) Gateway elevation token (blocked inside AGY_SANDBOX_ACTIVE=1) or trustedHost
 * 2) Per-group opt-in scope toggles in ShizukuPlusPrefs
 * 3) Active Shizuku grant for protected operations (with graceful fallback errors)
 */
public final class ShizukuPlusHandler {

    private static final Map<String, String> COMMAND_SCOPES;
    static {
        Map<String, String> m = new HashMap<>();
        m.put("shizuku_exec", ShizukuPlusPrefs.SCOPE_SHELL_EXEC);
        m.put("plus_pkg", ShizukuPlusPrefs.SCOPE_PACKAGE_PROCESS);
        m.put("plus_am", ShizukuPlusPrefs.SCOPE_PACKAGE_PROCESS);
        m.put("plus_backup", ShizukuPlusPrefs.SCOPE_PACKAGE_PROCESS);
        m.put("plus_storage", ShizukuPlusPrefs.SCOPE_STORAGE_PROXY);
        m.put("plus_inspect", ShizukuPlusPrefs.SCOPE_STORAGE_PROXY);
        m.put("plus_ai", ShizukuPlusPrefs.SCOPE_AI_AUTOMATION);
        m.put("plus_device", ShizukuPlusPrefs.SCOPE_DEVICE_WINDOW);
        m.put("plus_wm", ShizukuPlusPrefs.SCOPE_DEVICE_WINDOW);
        m.put("plus_display", ShizukuPlusPrefs.SCOPE_DEVICE_WINDOW);
        m.put("plus_statusbar", ShizukuPlusPrefs.SCOPE_DEVICE_WINDOW);
        m.put("plus_tasks", ShizukuPlusPrefs.SCOPE_DEVICE_WINDOW);
        m.put("plus_pii", ShizukuPlusPrefs.SCOPE_EXPERIMENTAL_PII);
        m.put("plus_patcher", ShizukuPlusPrefs.SCOPE_EXPERIMENTAL_PII);
        m.put("plus_overlay", ShizukuPlusPrefs.SCOPE_EXPERIMENTAL_PII);
        m.put("plus_continuity", ShizukuPlusPrefs.SCOPE_EXPERIMENTAL_PII);
        m.put("plus_dhizuku", ShizukuPlusPrefs.SCOPE_EXPERIMENTAL_PII);
        COMMAND_SCOPES = Collections.unmodifiableMap(m);
    }

    private final Context appContext;
    private final ShizukuPlusManager mgr;
    private final GatewayTokenManager tokenManager;

    private final PlusPackageProcessHandler pkgProcHandler;
    private final PlusStorageHandler storageHandler;
    private final PlusInspectorHandler inspectorHandler;
    private final PlusAutomationHandler automationHandler;
    private final PlusDeviceWindowHandler deviceWindowHandler;
    private final PlusExperimentalHandler experimentalHandler;

    public ShizukuPlusHandler(Context context, GatewayTokenManager tokenManager) {
        this.appContext = context.getApplicationContext();
        this.mgr = ShizukuPlusManager.getInstance(this.appContext);
        this.tokenManager = tokenManager;

        this.pkgProcHandler = new PlusPackageProcessHandler(mgr);
        this.storageHandler = new PlusStorageHandler(mgr);
        this.inspectorHandler = new PlusInspectorHandler(mgr);
        this.automationHandler = new PlusAutomationHandler(mgr);
        this.deviceWindowHandler = new PlusDeviceWindowHandler(mgr);
        this.experimentalHandler = new PlusExperimentalHandler(mgr);
    }

    public static boolean handles(String command) {
        return command != null && (command.startsWith("shizuku_") || command.startsWith("plus_"));
    }

    public JSONObject handle(String command, JSONObject payload, String authToken, boolean trustedHost) {
        if (payload == null) {
            payload = new JSONObject();
        }
        if ("shizuku_status".equals(command)) {
            return mgr.getStatusJson(payload.optBoolean("probe", false));
        }

        if (!trustedHost && !isTokenAuthorized(payload, authToken)) {
            return PlusSupport.err("UNAUTHORIZED_SANDBOX",
                    "Elevated Shizuku+ operation requires valid X-Agy-Gateway-Token (~/.config/agy/gateway.token is blocked inside agy-sandbox; run with BypassSandbox=true).");
        }

        if ("shizuku_permission".equals(command)) {
            String action = PlusSupport.reqStr(payload, "action");
            if ("open_manager".equals(action)) {
                return mgr.openManagerApp();
            }
            return mgr.requestPermission();
        }

        if ("shizuku_config".equals(command)) {
            JSONObject scopes = payload.optJSONObject("scopes");
            if (scopes != null) {
                ShizukuPlusPrefs.updateFromJson(appContext, scopes);
            } else if (payload.has("scope")) {
                String scope = PlusSupport.reqStr(payload, "scope");
                if (!ShizukuPlusPrefs.isValidScope(scope)) {
                    return PlusSupport.err("BAD_REQUEST", "Invalid scope: " + scope);
                }
                ShizukuPlusPrefs.setScopeEnabled(appContext, scope, payload.optBoolean("enabled", false));
            }
            JSONObject resp = PlusSupport.ok("config");
            try {
                resp.put("scopes", ShizukuPlusPrefs.toJson(appContext));
            } catch (Exception ignored) {
            }
            return resp;
        }

        if ("shizuku_logs".equals(command)) {
            JSONObject resp = PlusSupport.ok("logs");
            try {
                resp.put("enhancedApi", mgr.isEnhancedApiSupported());
                resp.put("logs", PlusSupport.toJsonArray(mgr.getRecentServerLogs()));
                resp.put("logAccess", mgr.getPlusSetting("plus_log_access"));
            } catch (Exception ignored) {
            }
            return resp;
        }

        String requiredScope = COMMAND_SCOPES.get(command);
        if (requiredScope != null && !ShizukuPlusPrefs.isScopeEnabled(appContext, requiredScope)) {
            return PlusSupport.err("SCOPE_DISABLED",
                    "Capability scope '" + requiredScope + "' is disabled. Enable it in DroidGravity Settings -> Shizuku+ Hub.");
        }

        if ("shizuku_exec".equals(command)) {
            String cmd = payload.optString("cmd", "");
            long timeoutMs = payload.optLong("timeout_ms", 30000L);
            boolean detached = payload.optBoolean("detached", false);
            ShizukuPlusManager.ShellResult res = mgr.runShellCommand(cmd, timeoutMs, detached);
            JSONObject resp = new JSONObject();
            try {
                resp.put("ok", res.ok);
                resp.put("exitCode", res.exitCode);
                resp.put("stdout", res.stdout);
                resp.put("stderr", res.stderr);
                resp.put("transport", res.transport);
                resp.put("durationMs", res.durationMs);
                resp.put("timedOut", res.timedOut);
                resp.put("detached", res.detached);
                if (!res.ok && !res.stderr.isEmpty()) {
                    resp.put("error", res.stderr);
                }
            } catch (Exception ignored) {
            }
            return resp;
        }

        if (!mgr.isBinderAlive()) {
            return PlusSupport.err("BINDER_NOT_CONNECTED",
                    "Shizuku Binder is not connected. Start Shizuku+ / Shizuku and open DroidGravity to receive the Binder.");
        }
        if (!mgr.isPermissionGranted()) {
            return PlusSupport.err("SHIZUKU_PERMISSION_REQUIRED",
                    "Shizuku permission has not been granted to " + appContext.getPackageName() + ". Authorize in Shizuku+ Hub.");
        }

        switch (command) {
            case "plus_pkg":
                return pkgProcHandler.handlePackage(payload);
            case "plus_am":
                return pkgProcHandler.handleActivityManager(payload);
            case "plus_backup":
                return pkgProcHandler.handleBackup(payload);
            case "plus_storage":
                return storageHandler.handle(payload);
            case "plus_inspect":
                return inspectorHandler.handle(payload);
            case "plus_ai":
                return automationHandler.handle(payload);
            case "plus_device":
                return deviceWindowHandler.handleDevice(payload);
            case "plus_wm":
                return deviceWindowHandler.handleWindowManager(payload);
            case "plus_display":
                return deviceWindowHandler.handleDisplay(payload);
            case "plus_statusbar":
                return deviceWindowHandler.handleStatusBar(payload);
            case "plus_tasks":
                return deviceWindowHandler.handleTasks(payload);
            case "plus_pii":
                return experimentalHandler.handlePii(payload);
            case "plus_patcher":
                return experimentalHandler.handlePatcher(payload);
            case "plus_overlay":
                return experimentalHandler.handleOverlay(payload);
            case "plus_continuity":
                return experimentalHandler.handleContinuity(payload);
            case "plus_dhizuku":
                return experimentalHandler.handleDhizuku(payload);
            default:
                return PlusSupport.err("UNKNOWN_COMMAND", "Unknown command: " + command);
        }
    }

    public boolean isTokenAuthorized(JSONObject payload, String headerToken) {
        if (tokenManager == null) return false;
        if (tokenManager.isValid(headerToken)) return true;
        if (payload != null) {
            String bodyToken = payload.optString("auth_token", "");
            return tokenManager.isValid(bodyToken);
        }
        return false;
    }
}
