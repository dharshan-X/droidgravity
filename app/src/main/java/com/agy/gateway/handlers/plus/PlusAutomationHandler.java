package com.agy.gateway.handlers.plus;

import android.graphics.Bitmap;
import android.os.ParcelFileDescriptor;
import android.util.Base64;

import com.agy.shell.ShizukuPlusManager;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;

import af.shizuku.server.IAICorePlus;
import af.shizuku.server.IPrivilegedDataSource;

/**
 * Handles plus_ai commands backed by IAICorePlus and IPrivilegedDataSource screen/input/AppOps APIs.
 */
public final class PlusAutomationHandler {

    private final ShizukuPlusManager mgr;

    public PlusAutomationHandler(ShizukuPlusManager mgr) {
        this.mgr = mgr;
    }

    public JSONObject handle(JSONObject payload) {
        String action = PlusSupport.reqStr(payload, "action");
        try {
            IAICorePlus ai = mgr.getAICorePlus();
            IPrivilegedDataSource pds = mgr.getPrivilegedDataSource();

            switch (action) {
                case "hierarchy": {
                    if (ai == null) {
                        return fallbackHierarchy(action);
                    }
                    String xml = ai.getWindowHierarchy();
                    JSONObject r = PlusSupport.ok(action);
                    r.put("hierarchy", xml != null ? xml : "");
                    return r;
                }
                case "system_context": {
                    if (ai == null) return PlusSupport.unsupportedStock("AICorePlus.getSystemContext");
                    JSONObject r = PlusSupport.ok(action);
                    r.put("context", PlusSupport.bundleToJson(ai.getSystemContext()));
                    return r;
                }
                case "server_stats": {
                    if (ai == null) return PlusSupport.unsupportedStock("AICorePlus.getServerStats");
                    JSONObject r = PlusSupport.ok(action);
                    r.put("stats", PlusSupport.bundleToJson(ai.getServerStats()));
                    return r;
                }
                case "pixel": {
                    if (ai == null) return PlusSupport.unsupportedStock("AICorePlus.getPixelColor");
                    int x = payload.optInt("x", 0);
                    int y = payload.optInt("y", 0);
                    int argb = ai.getPixelColor(x, y);
                    JSONObject r = PlusSupport.ok(action);
                    r.put("x", x);
                    r.put("y", y);
                    r.put("argb", argb);
                    r.put("hex", String.format("#%08X", argb));
                    return r;
                }
                case "screenshot": {
                    String outPath = PlusSupport.reqStr(payload, "outPath");
                    if (pds != null) {
                        ParcelFileDescriptor pfd = pds.screenshotAsPfd();
                        if (pfd != null) {
                            return PlusSupport.pfdReadResult(action, pfd, outPath, true, PlusSupport.MAX_READ_BYTES);
                        }
                    }
                    if (!mgr.isEnhancedApiSupported()) {
                        return fallbackScreenshot(action, outPath);
                    }
                    return PlusSupport.serviceUnavailable("IPrivilegedDataSource.screenshotAsPfd");
                }
                case "capture_layer": {
                    if (ai == null) return PlusSupport.unsupportedStock("AICorePlus.captureLayer");
                    int layerId = payload.optInt("layerId", 0);
                    String outPath = PlusSupport.reqStr(payload, "outPath");
                    Bitmap bmp = ai.captureLayer(layerId);
                    if (bmp == null) {
                        return PlusSupport.err("CAPTURE_FAILED", "captureLayer returned null for layerId=" + layerId);
                    }
                    try {
                        return encodeBitmapResult(action, bmp, outPath);
                    } finally {
                        bmp.recycle();
                    }
                }
                case "tap": {
                    float x = (float) payload.optDouble("x", -1);
                    float y = (float) payload.optDouble("y", -1);
                    if (x < 0 || y < 0) return PlusSupport.err("BAD_REQUEST", "valid x and y required");
                    boolean ok;
                    if (pds != null) {
                        ok = pds.injectTap(Math.round(x), Math.round(y));
                    } else if (ai != null) {
                        ok = ai.simulateTouch(x, y);
                    } else if (!mgr.isEnhancedApiSupported()) {
                        return PlusSupport.shellFallback(mgr, action,
                                new String[]{"input", "tap", String.valueOf(Math.round(x)), String.valueOf(Math.round(y))}, 10000);
                    } else {
                        return PlusSupport.serviceUnavailable("IAICorePlus/IPrivilegedDataSource");
                    }
                    JSONObject r = PlusSupport.ok(action);
                    r.put("ok", ok);
                    return r;
                }
                case "swipe": {
                    float x1 = (float) payload.optDouble("x1", -1);
                    float y1 = (float) payload.optDouble("y1", -1);
                    float x2 = (float) payload.optDouble("x2", -1);
                    float y2 = (float) payload.optDouble("y2", -1);
                    int dur = Math.max(50, payload.optInt("durationMs", 300));
                    if (x1 < 0 || y1 < 0 || x2 < 0 || y2 < 0) {
                        return PlusSupport.err("BAD_REQUEST", "x1, y1, x2, y2 required");
                    }
                    boolean ok;
                    if (pds != null) {
                        ok = pds.injectSwipe(Math.round(x1), Math.round(y1), Math.round(x2), Math.round(y2), dur);
                    } else if (ai != null) {
                        ok = ai.simulateSwipe(x1, y1, x2, y2, dur);
                    } else if (!mgr.isEnhancedApiSupported()) {
                        return PlusSupport.shellFallback(mgr, action,
                                new String[]{"input", "swipe",
                                        String.valueOf(Math.round(x1)), String.valueOf(Math.round(y1)),
                                        String.valueOf(Math.round(x2)), String.valueOf(Math.round(y2)),
                                        String.valueOf(dur)}, 15000);
                    } else {
                        return PlusSupport.serviceUnavailable("IAICorePlus/IPrivilegedDataSource");
                    }
                    JSONObject r = PlusSupport.ok(action);
                    r.put("ok", ok);
                    return r;
                }
                case "text": {
                    String text = payload.optString("text", "");
                    boolean ok;
                    if (pds != null) {
                        ok = pds.injectText(text);
                    } else if (ai != null) {
                        ok = ai.simulateText(text);
                    } else if (!mgr.isEnhancedApiSupported()) {
                        return PlusSupport.shellFallback(mgr, action, new String[]{"input", "text", text}, 10000);
                    } else {
                        return PlusSupport.serviceUnavailable("IAICorePlus/IPrivilegedDataSource");
                    }
                    JSONObject r = PlusSupport.ok(action);
                    r.put("ok", ok);
                    return r;
                }
                case "keyevent": {
                    int keyCode = payload.optInt("keyCode", -1);
                    if (keyCode < 0) return PlusSupport.err("BAD_REQUEST", "keyCode required");
                    if (pds != null) {
                        JSONObject r = PlusSupport.ok(action);
                        r.put("ok", pds.injectKeyEvent(keyCode));
                        return r;
                    }
                    if (!mgr.isEnhancedApiSupported()) {
                        return PlusSupport.shellFallback(mgr, action,
                                new String[]{"input", "keyevent", String.valueOf(keyCode)}, 10000);
                    }
                    return PlusSupport.serviceUnavailable("IPrivilegedDataSource");
                }
                case "notifications": {
                    if (pds != null) {
                        JSONObject r = PlusSupport.ok(action);
                        r.put("notifications", pds.getNotifications());
                        return r;
                    }
                    if (!mgr.isEnhancedApiSupported()) {
                        return PlusSupport.shellFallback(mgr, action,
                                new String[]{"dumpsys", "notification", "--noredact"}, 15000);
                    }
                    return PlusSupport.serviceUnavailable("IPrivilegedDataSource");
                }
                case "appops_get": {
                    String pkg = PlusSupport.reqStr(payload, "packageName");
                    String op = PlusSupport.reqStr(payload, "op");
                    if (pds != null) {
                        JSONObject r = PlusSupport.ok(action);
                        r.put("packageName", pkg);
                        r.put("op", op);
                        r.put("mode", pds.getAppOpsMode(pkg, op));
                        return r;
                    }
                    if (!mgr.isEnhancedApiSupported()) {
                        return PlusSupport.shellFallback(mgr, action, new String[]{"cmd", "appops", "get", pkg, op}, 10000);
                    }
                    return PlusSupport.serviceUnavailable("IPrivilegedDataSource");
                }
                case "appops_set": {
                    String pkg = PlusSupport.reqStr(payload, "packageName");
                    String op = PlusSupport.reqStr(payload, "op");
                    String mode = PlusSupport.reqStr(payload, "mode");
                    if (pds != null) {
                        JSONObject r = PlusSupport.ok(action);
                        r.put("ok", pds.setAppOpsMode(pkg, op, mode));
                        return r;
                    }
                    if (!mgr.isEnhancedApiSupported()) {
                        return PlusSupport.shellFallback(mgr, action, new String[]{"cmd", "appops", "set", pkg, op, mode}, 10000);
                    }
                    return PlusSupport.serviceUnavailable("IPrivilegedDataSource");
                }
                case "dismiss_keyguard": {
                    if (pds != null) {
                        JSONObject r = PlusSupport.ok(action);
                        r.put("ok", pds.dismissKeyguard());
                        return r;
                    }
                    if (!mgr.isEnhancedApiSupported()) {
                        return PlusSupport.shellFallback(mgr, action, new String[]{"wm", "dismiss-keyguard"}, 10000);
                    }
                    return PlusSupport.serviceUnavailable("IPrivilegedDataSource");
                }
                case "clipboard_get": {
                    if (pds != null) {
                        JSONObject r = PlusSupport.ok(action);
                        r.put("text", pds.getClipboard());
                        return r;
                    }
                    return PlusSupport.serviceUnavailable("IPrivilegedDataSource.getClipboard");
                }
                case "clipboard_set": {
                    if (pds != null) {
                        JSONObject r = PlusSupport.ok(action);
                        r.put("ok", pds.setClipboard(payload.optString("text", "")));
                        return r;
                    }
                    return PlusSupport.serviceUnavailable("IPrivilegedDataSource.setClipboard");
                }
                default:
                    return PlusSupport.err("UNKNOWN_ACTION", "Unknown plus_ai action: " + action);
            }
        } catch (Throwable t) {
            return PlusSupport.fromThrowable(t);
        }
    }

    private JSONObject encodeBitmapResult(String action, Bitmap bmp, String outPath) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.PNG, 90, baos);
        byte[] bytes = baos.toByteArray();
        JSONObject r = PlusSupport.ok(action);
        r.put("width", bmp.getWidth());
        r.put("height", bmp.getHeight());
        r.put("size", bytes.length);
        if (outPath != null && !outPath.isEmpty()) {
            try (FileOutputStream fos = new FileOutputStream(outPath)) {
                fos.write(bytes);
            }
            r.put("savedPath", outPath);
        } else {
            r.put("base64", Base64.encodeToString(bytes, Base64.NO_WRAP));
        }
        return r;
    }

    private JSONObject fallbackHierarchy(String action) {
        if (mgr.isEnhancedApiSupported()) {
            return PlusSupport.serviceUnavailable("IAICorePlus");
        }
        ShizukuPlusManager.ShellResult res = mgr.runShellCommand(
                "uiautomator dump /data/local/tmp/agy_uidump.xml >/dev/null && cat /data/local/tmp/agy_uidump.xml && rm -f /data/local/tmp/agy_uidump.xml",
                15000, false);
        JSONObject r = new JSONObject();
        try {
            r.put("ok", res.ok);
            r.put("action", action);
            r.put("fallback", true);
            r.put("transport", res.transport);
            r.put("hierarchy", res.stdout);
            if (!res.stderr.isEmpty()) r.put("error", res.stderr);
        } catch (Exception ignored) {
        }
        return r;
    }

    private JSONObject fallbackScreenshot(String action, String outPath) {
        String cmd = "screencap -p /data/local/tmp/agy_screen.png && base64 -w0 /data/local/tmp/agy_screen.png && rm -f /data/local/tmp/agy_screen.png";
        ShizukuPlusManager.ShellResult res = mgr.runShellCommand(cmd, 15000, false);
        JSONObject r = new JSONObject();
        try {
            r.put("ok", res.ok);
            r.put("action", action);
            r.put("fallback", true);
            r.put("transport", res.transport);
            if (res.ok && outPath != null && !outPath.isEmpty()) {
                byte[] raw = Base64.decode(res.stdout, Base64.DEFAULT);
                try (FileOutputStream fos = new FileOutputStream(outPath)) {
                    fos.write(raw);
                }
                r.put("savedPath", outPath);
                r.put("size", raw.length);
            } else {
                r.put("base64", res.stdout);
            }
            if (!res.stderr.isEmpty()) r.put("error", res.stderr);
        } catch (Exception e) {
            return PlusSupport.fromThrowable(e);
        }
        return r;
    }
}
