package com.agy.gateway.handlers.plus;

import android.graphics.Bitmap;
import android.graphics.Rect;
import android.hardware.HardwareBuffer;
import android.os.Build;
import android.os.Bundle;
import android.util.Base64;

import com.agy.shell.ShizukuPlusManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;

import af.shizuku.server.IDeviceControlPlus;
import af.shizuku.server.IDisplayTunerPlus;
import af.shizuku.server.IStatusBarGovernorPlus;
import af.shizuku.server.IWindowManagerPlus;
import rikka.shizuku.ShizukuPlusAPI;

/**
 * Handles plus_device, plus_wm, plus_display, plus_statusbar, and plus_tasks commands.
 */
public final class PlusDeviceWindowHandler {

    private final ShizukuPlusManager mgr;

    public PlusDeviceWindowHandler(ShizukuPlusManager mgr) {
        this.mgr = mgr;
    }

    public JSONObject handleDevice(JSONObject payload) {
        String action = PlusSupport.reqStr(payload, "action");
        try {
            IDeviceControlPlus svc = mgr.getDeviceControlPlus();
            if (svc == null) {
                return handleDeviceFallback(action, payload);
            }
            JSONObject r = PlusSupport.ok(action);
            switch (action) {
                case "airplane":
                    r.put("ok", svc.setAirplaneModeEnabled(payload.optBoolean("enabled", false)));
                    return r;
                case "wifi":
                    r.put("ok", svc.setWifiEnabled(payload.optBoolean("enabled", true)));
                    return r;
                case "bt":
                case "bluetooth":
                    r.put("ok", svc.setBluetoothEnabled(payload.optBoolean("enabled", true)));
                    return r;
                case "data":
                case "mobile_data":
                    r.put("ok", svc.setMobileDataEnabled(payload.optBoolean("enabled", true)));
                    return r;
                case "nfc":
                    r.put("ok", svc.setNfcEnabled(payload.optBoolean("enabled", true)));
                    return r;
                case "usb":
                    r.put("ok", svc.setUsbFunction(PlusSupport.reqStr(payload, "function")));
                    return r;
                case "reboot":
                    r.put("ok", svc.reboot(nullableStr(payload, "reason")));
                    return r;
                case "shutdown":
                    r.put("ok", svc.shutdown());
                    return r;
                case "brightness":
                    r.put("ok", svc.setScreenBrightness(payload.optInt("level", 128)));
                    return r;
                case "auto_brightness":
                    r.put("ok", svc.setAutoBrightnessEnabled(payload.optBoolean("enabled", true)));
                    return r;
                case "timeout":
                    r.put("ok", svc.setScreenTimeout(payload.optInt("ms", 30000)));
                    return r;
                case "auto_rotate":
                    r.put("ok", svc.setAutoRotateEnabled(payload.optBoolean("enabled", true)));
                    return r;
                case "volume_get": {
                    int stream = payload.optInt("stream", 3);
                    r.put("stream", stream);
                    r.put("level", svc.getStreamVolume(stream));
                    return r;
                }
                case "volume_set": {
                    int stream = payload.optInt("stream", 3);
                    int level = payload.optInt("level", 5);
                    r.put("ok", svc.setStreamVolume(stream, level));
                    return r;
                }
                case "font_scale":
                    r.put("ok", svc.setFontScale((float) payload.optDouble("scale", 1.0)));
                    return r;
                case "animations":
                    r.put("ok", svc.setAnimationsEnabled(payload.optBoolean("enabled", true)));
                    return r;
                case "setting_get": {
                    String ns = PlusSupport.reqStr(payload, "namespace");
                    String key = PlusSupport.reqStr(payload, "key");
                    r.put("namespace", ns);
                    r.put("key", key);
                    r.put("value", svc.getSetting(ns, key));
                    return r;
                }
                case "setting_put": {
                    String ns = PlusSupport.reqStr(payload, "namespace");
                    String key = PlusSupport.reqStr(payload, "key");
                    String value = payload.optString("value", "");
                    r.put("ok", svc.putSetting(ns, key, value));
                    return r;
                }
                default:
                    return PlusSupport.err("UNKNOWN_ACTION", "Unknown plus_device action: " + action);
            }
        } catch (Throwable t) {
            return PlusSupport.fromThrowable(t);
        }
    }

    private JSONObject handleDeviceFallback(String action, JSONObject payload) {
        if (mgr.isEnhancedApiSupported()) {
            return PlusSupport.serviceUnavailable("IDeviceControlPlus");
        }
        switch (action) {
            case "setting_get":
                return PlusSupport.shellFallback(mgr, action, new String[]{
                        "settings", "get", PlusSupport.reqStr(payload, "namespace"), PlusSupport.reqStr(payload, "key")}, 10000);
            case "setting_put":
                return PlusSupport.shellFallback(mgr, action, new String[]{
                        "settings", "put", PlusSupport.reqStr(payload, "namespace"), PlusSupport.reqStr(payload, "key"), payload.optString("value", "")}, 10000);
            case "wifi":
                return PlusSupport.shellFallback(mgr, action, new String[]{
                        "svc", "wifi", payload.optBoolean("enabled", true) ? "enable" : "disable"}, 10000);
            case "bt":
            case "bluetooth":
                return PlusSupport.shellFallback(mgr, action, new String[]{
                        "svc", "bluetooth", payload.optBoolean("enabled", true) ? "enable" : "disable"}, 10000);
            case "data":
            case "mobile_data":
                return PlusSupport.shellFallback(mgr, action, new String[]{
                        "svc", "data", payload.optBoolean("enabled", true) ? "enable" : "disable"}, 10000);
            default:
                return PlusSupport.unsupportedStock("DeviceControl." + action);
        }
    }

    public JSONObject handleWindowManager(JSONObject payload) {
        String action = PlusSupport.reqStr(payload, "action");
        try {
            IWindowManagerPlus svc = mgr.getWindowManagerPlus();
            if (svc == null) {
                return mgr.isEnhancedApiSupported()
                        ? PlusSupport.serviceUnavailable("IWindowManagerPlus")
                        : PlusSupport.unsupportedStock("WindowManagerPlus." + action);
            }
            JSONObject r = PlusSupport.ok(action);
            switch (action) {
                case "windows":
                case "visible_windows":
                    r.put("windows", PlusSupport.bundleToJson(svc.getVisibleWindows()));
                    return r;
                case "resizable":
                    svc.forceResizable(PlusSupport.reqStr(payload, "packageName"), payload.optBoolean("enabled", true));
                    return r;
                case "pin_region": {
                    Rect rect = new Rect(
                            payload.optInt("left", 0),
                            payload.optInt("top", 0),
                            payload.optInt("right", 800),
                            payload.optInt("bottom", 800)
                    );
                    svc.pinToRegion(payload.optInt("taskId", -1), rect);
                    return r;
                }
                case "bubble":
                    svc.setAsBubble(payload.optInt("taskId", -1), payload.optBoolean("enabled", true));
                    return r;
                case "bubble_bar":
                    svc.configureBubbleBar(PlusSupport.jsonToBundle(payload.optJSONObject("settings")));
                    return r;
                case "always_on_top":
                    svc.setAlwaysOnTop(payload.optInt("taskId", -1), payload.optBoolean("enabled", true));
                    return r;
                case "immersive":
                    svc.setImmersiveMode(payload.optBoolean("enabled", true));
                    return r;
                case "dex_high_refresh":
                    svc.setDexHighRefreshRate(payload.optBoolean("enabled", true));
                    return r;
                default:
                    return PlusSupport.err("UNKNOWN_ACTION", "Unknown plus_wm action: " + action);
            }
        } catch (Throwable t) {
            return PlusSupport.fromThrowable(t);
        }
    }

    public JSONObject handleDisplay(JSONObject payload) {
        String action = PlusSupport.reqStr(payload, "action");
        try {
            IDisplayTunerPlus svc = mgr.getDisplayTunerPlus();
            if (svc == null) {
                if (mgr.isEnhancedApiSupported()) {
                    return PlusSupport.serviceUnavailable("IDisplayTunerPlus");
                }
                switch (action) {
                    case "info":
                        return PlusSupport.shellFallback(mgr, action, new String[]{"sh", "-c", "wm size; wm density"}, 10000);
                    case "size":
                        return PlusSupport.shellFallback(mgr, action, new String[]{
                                "wm", "size", payload.optInt("width", 0) + "x" + payload.optInt("height", 0)}, 10000);
                    case "reset_size":
                        return PlusSupport.shellFallback(mgr, action, new String[]{"wm", "size", "reset"}, 10000);
                    case "density":
                        return PlusSupport.shellFallback(mgr, action, new String[]{
                                "wm", "density", String.valueOf(payload.optInt("dpi", 0))}, 10000);
                    case "reset_density":
                        return PlusSupport.shellFallback(mgr, action, new String[]{"wm", "density", "reset"}, 10000);
                    default:
                        return PlusSupport.unsupportedStock("DisplayTuner." + action);
                }
            }
            JSONObject r = PlusSupport.ok(action);
            switch (action) {
                case "info":
                    r.put("size", PlusSupport.bundleToJson(svc.getDisplaySize()));
                    r.put("density", svc.getDisplayDensity());
                    r.put("physicalDensity", svc.getPhysicalDensity());
                    return r;
                case "size":
                    r.put("ok", svc.setDisplaySize(payload.optInt("width", 0), payload.optInt("height", 0)));
                    return r;
                case "reset_size":
                    r.put("ok", svc.resetDisplaySize());
                    return r;
                case "density":
                    r.put("ok", svc.setDisplayDensity(payload.optInt("dpi", 0)));
                    return r;
                case "reset_density":
                    r.put("ok", svc.resetDisplayDensity());
                    return r;
                default:
                    return PlusSupport.err("UNKNOWN_ACTION", "Unknown plus_display action: " + action);
            }
        } catch (Throwable t) {
            return PlusSupport.fromThrowable(t);
        }
    }

    public JSONObject handleStatusBar(JSONObject payload) {
        String action = PlusSupport.reqStr(payload, "action");
        try {
            IStatusBarGovernorPlus svc = mgr.getStatusBarGovernorPlus();
            if (svc == null) {
                if (mgr.isEnhancedApiSupported()) {
                    return PlusSupport.serviceUnavailable("IStatusBarGovernorPlus");
                }
                if ("collapse".equals(action)) {
                    return PlusSupport.shellFallback(mgr, action, new String[]{"cmd", "statusbar", "collapse"}, 10000);
                }
                if ("expand".equals(action)) {
                    return PlusSupport.shellFallback(mgr, action, new String[]{"cmd", "statusbar", "expand-settings"}, 10000);
                }
                return PlusSupport.unsupportedStock("StatusBarGovernor." + action);
            }
            JSONObject r = PlusSupport.ok(action);
            switch (action) {
                case "tiles":
                    r.put("tiles", svc.getCurrentTiles());
                    return r;
                case "set_tiles":
                    r.put("ok", svc.setTiles(PlusSupport.reqStr(payload, "tiles")));
                    return r;
                case "add":
                    r.put("ok", svc.addTile(PlusSupport.reqStr(payload, "tile")));
                    return r;
                case "remove":
                    r.put("ok", svc.removeTile(PlusSupport.reqStr(payload, "tile")));
                    return r;
                case "move":
                    r.put("ok", svc.moveTileToPosition(PlusSupport.reqStr(payload, "tile"), payload.optInt("position", 0)));
                    return r;
                case "click":
                    r.put("ok", svc.clickTile(PlusSupport.reqStr(payload, "component")));
                    return r;
                case "collapse":
                    r.put("ok", svc.collapse());
                    return r;
                case "expand":
                    r.put("ok", svc.expandSettings());
                    return r;
                case "disable_expansion":
                    r.put("ok", svc.disableExpansion());
                    return r;
                case "enable_expansion":
                    r.put("ok", svc.enableExpansion());
                    return r;
                default:
                    return PlusSupport.err("UNKNOWN_ACTION", "Unknown plus_statusbar action: " + action);
            }
        } catch (Throwable t) {
            return PlusSupport.fromThrowable(t);
        }
    }

    public JSONObject handleTasks(JSONObject payload) {
        String action = PlusSupport.reqStr(payload, "action");
        try {
            if (mgr.getTaskManagerPlus() == null) {
                return mgr.isEnhancedApiSupported()
                        ? PlusSupport.serviceUnavailable("ITaskManagerPlus")
                        : PlusSupport.unsupportedStock("Tasks." + action);
            }
            JSONObject r = PlusSupport.ok(action);
            switch (action) {
                case "list": {
                    int max = Math.max(1, Math.min(100, payload.optInt("maxNum", 20)));
                    Bundle b = ShizukuPlusAPI.Tasks.getRecentTasks(max, payload.optInt("flags", 0));
                    int[] ids = b.getIntArray(ShizukuPlusAPI.Tasks.KEY_TASK_IDS);
                    String[] comps = b.getStringArray(ShizukuPlusAPI.Tasks.KEY_COMPONENTS);
                    JSONArray arr = new JSONArray();
                    if (ids != null) {
                        for (int i = 0; i < ids.length; i++) {
                            JSONObject item = new JSONObject();
                            item.put("taskId", ids[i]);
                            item.put("component", (comps != null && i < comps.length) ? comps[i] : "");
                            arr.put(item);
                        }
                    }
                    r.put("tasks", arr);
                    return r;
                }
                case "start": {
                    int taskId = payload.optInt("taskId", -1);
                    r.put("ok", ShizukuPlusAPI.Tasks.startTaskFromRecents(taskId, null));
                    return r;
                }
                case "remove": {
                    int taskId = payload.optInt("taskId", -1);
                    r.put("ok", ShizukuPlusAPI.Tasks.removeTask(taskId));
                    return r;
                }
                case "thumb":
                case "thumbnail": {
                    int taskId = payload.optInt("taskId", -1);
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                        return PlusSupport.err("API_LEVEL_TOO_LOW", "HardwareBuffer thumbnails require Android 8.0+ (API 26+)");
                    }
                    return TaskThumbHelper.readThumbnail(taskId, PlusSupport.reqStr(payload, "outPath"));
                }
                default:
                    return PlusSupport.err("UNKNOWN_ACTION", "Unknown plus_tasks action: " + action);
            }
        } catch (Throwable t) {
            return PlusSupport.fromThrowable(t);
        }
    }

    private static String nullableStr(JSONObject payload, String key) {
        if (payload == null || !payload.has(key) || payload.isNull(key)) return null;
        String s = PlusSupport.reqStr(payload, key);
        return s.isEmpty() ? null : s;
    }

    /** Isolated API 26+/29+ HardwareBuffer wrapper so Dalvik on API 24-25 avoids VerifyError. */
    private static final class TaskThumbHelper {
        static JSONObject readThumbnail(int taskId, String outPath) throws Exception {
            HardwareBuffer hb = ShizukuPlusAPI.Tasks.getTaskThumbnail(taskId);
            if (hb == null) {
                return PlusSupport.err("NOT_FOUND", "No thumbnail available for taskId=" + taskId);
            }
            try {
                JSONObject r = PlusSupport.ok("thumb");
                r.put("taskId", taskId);
                r.put("width", hb.getWidth());
                r.put("height", hb.getHeight());
                r.put("format", hb.getFormat());
                if (Build.VERSION.SDK_INT >= 29) {
                    Bitmap bmp = Bitmap.wrapHardwareBuffer(hb, null);
                    if (bmp != null) {
                        try {
                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            bmp.compress(Bitmap.CompressFormat.PNG, 90, baos);
                            byte[] png = baos.toByteArray();
                            r.put("size", png.length);
                            if (outPath != null && !outPath.isEmpty()) {
                                try (FileOutputStream fos = new FileOutputStream(outPath)) {
                                    fos.write(png);
                                }
                                r.put("savedPath", outPath);
                            } else {
                                r.put("base64", Base64.encodeToString(png, Base64.NO_WRAP));
                            }
                        } finally {
                            bmp.recycle();
                        }
                    }
                }
                return r;
            } finally {
                hb.close();
            }
        }
    }
}
