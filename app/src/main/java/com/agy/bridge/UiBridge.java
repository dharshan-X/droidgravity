package com.agy.bridge;

import android.util.Log;

import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.agy.ui.MainActivity;
import com.agy.util.SensitiveDataRedactor;

/**
 * Routes UI-ready/error callbacks from JS to the host activity. addJavascriptInterface
 * callbacks land on a WebView thread, so hop to the main thread first.
 */
public final class UiBridge {

    private static final String TAG = "AndroidBridge";

    private volatile WeakReference<MainActivity> activityRef;
    private final ExecutorService shizukuExecutor = Executors.newCachedThreadPool();

    public void setActivity(MainActivity activity) {
        this.activityRef = activity != null ? new WeakReference<MainActivity>(activity) : null;
    }

    public void onUiReady() {
        Log.i(TAG, "onUiReady() received from JavaScript; posting dismissSplash");
        final MainActivity host = this.activityRef != null ? this.activityRef.get() : null;
        if (host == null) {
            return;
        }
        host.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                host.dismissSplash();
            }
        });
    }

    public void onUiError(final String errorMessage) {
        final String safeError = SensitiveDataRedactor.redactLine(errorMessage);
        Log.e(TAG, "onUiError() received from JavaScript: " + safeError);
        final MainActivity host = this.activityRef != null ? this.activityRef.get() : null;
        if (host == null) {
            return;
        }
        host.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                host.showFatalError(safeError);
            }
        });
    }

    public boolean isDesktopMode() {
        final MainActivity host = this.activityRef != null ? this.activityRef.get() : null;
        return host != null ? host.isDesktopMode() : false;
    }

    public void setDesktopMode(final boolean enabled) {
        final MainActivity host = this.activityRef != null ? this.activityRef.get() : null;
        if (host == null) {
            return;
        }
        host.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                host.setDesktopMode(enabled);
            }
        });
    }

    public boolean isStrictSandbox(android.content.Context context) {
        return com.agy.ui.webview.SandboxPrefs.isStrictProot(context);
    }

    public void setStrictSandbox(android.content.Context context, boolean enabled) {
        com.agy.ui.webview.SandboxPrefs.setStrictProot(context, enabled);
    }

    public String getSandboxStatusJson(android.content.Context context) {
        org.json.JSONObject out = new org.json.JSONObject();
        try {
            java.io.File files = context.getFilesDir();
            java.io.File proot = new java.io.File(files, "usr/bin/proot");
            java.io.File sboxLib = new java.io.File(files, "usr/lib/libagy_sandbox.so");
            java.io.File logFile = new java.io.File(files, "logs/sandbox.jsonl");
            boolean strict = com.agy.ui.webview.SandboxPrefs.isStrictProot(context);
            int blockedCount = 0;
            if (logFile.isFile()) {
                try (java.io.BufferedReader br = new java.io.BufferedReader(
                        new java.io.InputStreamReader(new java.io.FileInputStream(logFile), java.nio.charset.StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        if (line.contains("\"blocked\"")) {
                            blockedCount++;
                        }
                    }
                } catch (Exception ignored) {
                }
            }
            out.put("tier", (strict && proot.isFile()) ? 2 : 1);
            out.put("strictProot", strict);
            out.put("prootInstalled", proot.isFile() && proot.canExecute());
            out.put("libInstalled", sboxLib.isFile());
            out.put("blockedCount", blockedCount);
        } catch (Exception ignored) {
        }
        return out.toString();
    }

    public boolean isSshHostEnabled(android.content.Context context) {
        return com.agy.ssh.SshPrefs.isEnabled(context);
    }

    public String setSshHostEnabled(android.content.Context context, boolean enabled) {
        return com.agy.ssh.SshHostManager.getInstance(context).setEnabled(enabled).toString();
    }

    public String getSshHostStatusJson(android.content.Context context, boolean includeSecret) {
        return com.agy.ssh.SshHostManager.getInstance(context).getStatusJson(includeSecret).toString();
    }

    public String getShizukuStatusJson(android.content.Context context) {
        return com.agy.shell.ShizukuPlusManager.getInstance(context).getStatusJson(false).toString();
    }

    public String requestShizukuPermissionJson(android.content.Context context) {
        return com.agy.shell.ShizukuPlusManager.getInstance(context).requestPermission().toString();
    }

    public String setShizukuScopeJson(android.content.Context context, String scope, boolean enabled) {
        org.json.JSONObject out = new org.json.JSONObject();
        try {
            boolean updated = com.agy.shell.ShizukuPlusPrefs.setScopeEnabled(context, scope, enabled);
            out.put("ok", updated);
            out.put("scopes", com.agy.shell.ShizukuPlusPrefs.toJson(context));
        } catch (Exception ignored) {
        }
        return out.toString();
    }

    public String openShizukuManagerJson(android.content.Context context) {
        return com.agy.shell.ShizukuPlusManager.getInstance(context).openManagerApp().toString();
    }

    public void shizukuHubCallAsync(final android.content.Context context, final String callId, final String requestJson) {
        final String qId = org.json.JSONObject.quote(callId == null ? "" : callId);
        shizukuExecutor.submit(new Runnable() {
            @Override
            public void run() {
                String payloadStr = "{\"ok\":false,\"error\":\"dispatch failed\"}";
                try {
                    org.json.JSONObject req = (requestJson != null && !requestJson.trim().isEmpty())
                            ? new org.json.JSONObject(requestJson)
                            : new org.json.JSONObject();
                    String cmd = req.optString("command", "shizuku_status");
                    org.json.JSONObject args = req.optJSONObject("payload");
                    if (args == null) {
                        args = req;
                    }
                    com.agy.gateway.handlers.ShizukuPlusHandler handler =
                            new com.agy.gateway.handlers.ShizukuPlusHandler(
                                    context,
                                    com.agy.gateway.GatewayTokenManager.getInstance(context));
                    org.json.JSONObject res = handler.handle(cmd, args, "", true);
                    if (res != null) {
                        payloadStr = res.toString();
                    }
                } catch (Throwable t) {
                    try {
                        org.json.JSONObject err = new org.json.JSONObject();
                        err.put("ok", false);
                        err.put("error", t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName());
                        payloadStr = err.toString();
                    } catch (Exception ignored) {
                    }
                }
                evaluateJs("window.__agShizukuResolve&&window.__agShizukuResolve(" + qId + "," + payloadStr + ");");
            }
        });
    }

    public void evaluateJs(final String script) {
        if (script == null) {
            return;
        }
        final MainActivity host = this.activityRef != null ? this.activityRef.get() : MainActivity.activeActivity;
        if (host != null) {
            host.evaluateJs(script);
        }
    }
}
