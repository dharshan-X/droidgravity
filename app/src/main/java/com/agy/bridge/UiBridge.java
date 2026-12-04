package com.agy.bridge;

import android.util.Log;

import java.lang.ref.WeakReference;

import com.agy.ui.MainActivity;
import com.agy.util.SensitiveDataRedactor;

/**
 * Routes UI-ready/error callbacks from JS to the host activity. addJavascriptInterface
 * callbacks land on a WebView thread, so hop to the main thread first.
 */
public final class UiBridge {

    private static final String TAG = "AndroidBridge";

    private volatile WeakReference<MainActivity> activityRef;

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
