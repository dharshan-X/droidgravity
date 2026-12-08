package com.agy.gateway.handlers.plus;

import android.os.ParcelFileDescriptor;
import android.util.Base64;

import com.agy.shell.ShizukuPlusManager;

import org.json.JSONObject;

import java.io.File;

import af.shizuku.server.IApkPatcher;
import af.shizuku.server.IContinuityBridge;
import af.shizuku.server.IOverlayManagerPlus;
import af.shizuku.server.IPrivilegedDataSource;
import rikka.shizuku.ShizukuPlusAPI;

/**
 * Handles experimental and high-risk extensions:
 * plus_pii (PrivilegedDataSource PII), plus_patcher, plus_overlay, plus_continuity, plus_dhizuku.
 */
public final class PlusExperimentalHandler {

    private final ShizukuPlusManager mgr;

    public PlusExperimentalHandler(ShizukuPlusManager mgr) {
        this.mgr = mgr;
    }

    public JSONObject handlePii(JSONObject payload) {
        String action = PlusSupport.reqStr(payload, "action");
        try {
            IPrivilegedDataSource svc = mgr.getPrivilegedDataSource();
            if (svc == null) {
                return mgr.isEnhancedApiSupported()
                        ? PlusSupport.serviceUnavailable("IPrivilegedDataSource")
                        : PlusSupport.unsupportedStock("PrivilegedDataSource." + action);
            }
            JSONObject r = PlusSupport.ok(action);
            int max = Math.max(1, Math.min(500, payload.optInt("maxCount", 50)));
            switch (action) {
                case "sms":
                case "sms_list":
                    r.put("messages", PlusSupport.bundleListToJson(
                            svc.getSmsMessages(nullableStr(payload, "folder"), max)));
                    return r;
                case "send_sms":
                    r.put("ok", svc.sendSms(PlusSupport.reqStr(payload, "recipient"), payload.optString("body", "")));
                    return r;
                case "contacts":
                    r.put("contacts", PlusSupport.bundleListToJson(svc.getContacts(max)));
                    return r;
                case "call_log":
                    r.put("calls", PlusSupport.bundleListToJson(svc.getCallLog(max)));
                    return r;
                case "phone_info":
                    r.put("phone", PlusSupport.bundleToJson(svc.getPhoneInfo()));
                    return r;
                case "calendar":
                    r.put("events", PlusSupport.bundleListToJson(svc.getCalendarEvents(max)));
                    return r;
                case "accounts":
                    r.put("accounts", PlusSupport.bundleListToJson(svc.getAccounts()));
                    return r;
                case "location":
                    r.put("location", PlusSupport.bundleToJson(svc.getLastKnownLocation()));
                    return r;
                case "wifi_saved":
                    r.put("networks", PlusSupport.bundleListToJson(svc.getSavedWifiNetworks()));
                    return r;
                default:
                    return PlusSupport.err("UNKNOWN_ACTION", "Unknown plus_pii action: " + action);
            }
        } catch (Throwable t) {
            return PlusSupport.fromThrowable(t);
        }
    }

    public JSONObject handlePatcher(JSONObject payload) {
        String action = PlusSupport.reqStr(payload, "action");
        String pkg = PlusSupport.reqStr(payload, "packageName");
        try {
            IApkPatcher svc = mgr.getApkPatcher();
            if (svc == null) {
                return mgr.isEnhancedApiSupported()
                        ? PlusSupport.serviceUnavailable("IApkPatcher")
                        : PlusSupport.unsupportedStock("ApkPatcher." + action);
            }
            JSONObject r = PlusSupport.ok(action);
            switch (action) {
                case "prepare":
                    r.put("ok", svc.prepareTempDebug(pkg));
                    return r;
                case "stream_data":
                    return PlusSupport.pfdReadResult(action, svc.streamDataDir(pkg),
                            PlusSupport.reqStr(payload, "outPath"), true, PlusSupport.MAX_READ_BYTES);
                case "restore_data": {
                    String tarPath = PlusSupport.reqStr(payload, "tarPath");
                    String b64 = payload.optString("base64", "");
                    try (ParcelFileDescriptor pipe = !tarPath.isEmpty()
                            ? PlusSupport.pipeFromFile(new File(tarPath))
                            : PlusSupport.pipeFromBytes(Base64.decode(b64, Base64.DEFAULT))) {
                        r.put("ok", svc.restoreDataDir(pkg, pipe));
                    }
                    return r;
                }
                case "restore_original":
                    r.put("ok", svc.restoreOriginal(pkg));
                    return r;
                case "stream_original_apk":
                    return PlusSupport.pfdReadResult(action, svc.streamOriginalApk(pkg),
                            PlusSupport.reqStr(payload, "outPath"), true, PlusSupport.MAX_READ_BYTES);
                case "status":
                case "is_debugging":
                    r.put("tempDebugging", svc.isTempDebugging(pkg));
                    return r;
                case "cleanup":
                    svc.cleanupAllTempDebug();
                    return r;
                default:
                    return PlusSupport.err("UNKNOWN_ACTION", "Unknown plus_patcher action: " + action);
            }
        } catch (Throwable t) {
            return PlusSupport.fromThrowable(t);
        }
    }

    public JSONObject handleOverlay(JSONObject payload) {
        String action = PlusSupport.reqStr(payload, "action");
        String pkg = PlusSupport.reqStr(payload, "packageName");
        try {
            IOverlayManagerPlus svc = mgr.getOverlayManagerPlus();
            if (svc == null) {
                if (mgr.isEnhancedApiSupported()) {
                    return PlusSupport.serviceUnavailable("IOverlayManagerPlus");
                }
                if ("enable".equals(action)) {
                    return PlusSupport.shellFallback(mgr, action, new String[]{"cmd", "overlay", "enable", "--user", "current", pkg}, 10000);
                }
                if ("disable".equals(action)) {
                    return PlusSupport.shellFallback(mgr, action, new String[]{"cmd", "overlay", "disable", "--user", "current", pkg}, 10000);
                }
                return PlusSupport.unsupportedStock("OverlayManagerPlus." + action);
            }
            JSONObject r = PlusSupport.ok(action);
            switch (action) {
                case "list":
                    r.put("overlays", PlusSupport.toJsonArray(svc.getAllOverlays()));
                    return r;
                case "enable":
                    r.put("ok", svc.setOverlayEnabled(pkg, true));
                    return r;
                case "disable":
                    r.put("ok", svc.setOverlayEnabled(pkg, false));
                    return r;
                case "priority":
                    r.put("ok", svc.setHighestPriority(pkg));
                    return r;
                case "inject":
                    r.put("ok", svc.injectResourceOverlay(
                            pkg,
                            PlusSupport.reqStr(payload, "resourceName"),
                            payload.optInt("type", 0),
                            payload.optString("value", "")));
                    return r;
                case "theme_pkg":
                    r.put("ok", svc.setActiveThemePackage(nullableStr(payload, "packageName")));
                    return r;
                default:
                    return PlusSupport.err("UNKNOWN_ACTION", "Unknown plus_overlay action: " + action);
            }
        } catch (Throwable t) {
            return PlusSupport.fromThrowable(t);
        }
    }

    public JSONObject handleContinuity(JSONObject payload) {
        String action = PlusSupport.reqStr(payload, "action");
        try {
            IContinuityBridge svc = mgr.getContinuityBridge();
            if (svc == null) {
                return mgr.isEnhancedApiSupported()
                        ? PlusSupport.serviceUnavailable("IContinuityBridge")
                        : PlusSupport.unsupportedStock("ContinuityBridge." + action);
            }
            JSONObject r = PlusSupport.ok(action);
            switch (action) {
                case "devices":
                    r.put("devices", PlusSupport.toJsonArray(svc.listEligibleDevices()));
                    return r;
                case "sync":
                    r.put("ok", svc.syncData(
                            PlusSupport.reqStr(payload, "targetDeviceId"),
                            PlusSupport.reqStr(payload, "key"),
                            PlusSupport.jsonToBundle(payload.optJSONObject("data"))));
                    return r;
                case "handoff":
                    r.put("ok", svc.requestHandoff(
                            PlusSupport.reqStr(payload, "targetDeviceId"),
                            PlusSupport.jsonToBundle(payload.optJSONObject("taskState"))));
                    return r;
                default:
                    return PlusSupport.err("UNKNOWN_ACTION", "Unknown plus_continuity action: " + action);
            }
        } catch (Throwable t) {
            return PlusSupport.fromThrowable(t);
        }
    }

    public JSONObject handleDhizuku(JSONObject payload) {
        String action = PlusSupport.reqStr(payload, "action");
        try {
            if (!mgr.isEnhancedApiSupported()) {
                return PlusSupport.unsupportedStock("Dhizuku." + action);
            }
            JSONObject r = PlusSupport.ok(action);
            switch (action) {
                case "status":
                    r.put("available", ShizukuPlusAPI.Dhizuku.isAvailable());
                    return r;
                case "elevate":
                    String pkg = PlusSupport.reqStr(payload, "packageName");
                    r.put("ok", mgr.elevateApp(pkg));
                    return r;
                default:
                    return PlusSupport.err("UNKNOWN_ACTION", "Unknown plus_dhizuku action: " + action);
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
}
