package com.agy.gateway.handlers.plus;

import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.util.Base64;

import com.agy.shell.ShizukuPlusManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import af.shizuku.server.IActivityManagerPlus;
import af.shizuku.server.IBackupRestorePlus;
import af.shizuku.server.IPackageGovernorPlus;

/**
 * Handles plus_pkg, plus_am, and plus_backup commands with clean Binder/shell fallback.
 */
public final class PlusPackageProcessHandler {

    private final ShizukuPlusManager mgr;

    public PlusPackageProcessHandler(ShizukuPlusManager mgr) {
        this.mgr = mgr;
    }

    public JSONObject handlePackage(JSONObject payload) {
        String action = PlusSupport.reqStr(payload, "action");
        String pkg = PlusSupport.reqStr(payload, "packageName");
        try {
            IPackageGovernorPlus svc = mgr.getPackageGovernor();
            if (svc == null) {
                return handlePackageFallback(action, pkg, payload);
            }
            JSONObject r = PlusSupport.ok(action);
            switch (action) {
                case "install": {
                    String apk = PlusSupport.reqStr(payload, "apkPath");
                    if (apk.isEmpty()) return PlusSupport.err("BAD_REQUEST", "apkPath required");
                    boolean ok = svc.installApk(apk);
                    if (!ok) {
                        ok = streamInstallSingleApk(new File(apk), pkg.isEmpty() ? "com.agy" : pkg);
                    }
                    r.put("ok", ok);
                    r.put("apkPath", apk);
                    return r;
                }
                case "uninstall_user":
                    r.put("ok", svc.uninstallForUser(pkg));
                    return r;
                case "restore_system":
                    r.put("ok", svc.restoreSystemApp(pkg));
                    return r;
                case "suspend":
                    r.put("ok", svc.suspendApp(pkg));
                    return r;
                case "unsuspend":
                    r.put("ok", svc.unsuspendApp(pkg));
                    return r;
                case "is_suspended":
                    r.put("suspended", svc.isAppSuspended(pkg));
                    return r;
                case "grant": {
                    String perm = PlusSupport.reqStr(payload, "permission");
                    r.put("ok", svc.grantPermission(pkg, perm));
                    return r;
                }
                case "revoke": {
                    String perm = PlusSupport.reqStr(payload, "permission");
                    r.put("ok", svc.revokePermission(pkg, perm));
                    return r;
                }
                case "granted":
                    r.put("permissions", PlusSupport.toJsonArray(svc.getGrantedPermissions(pkg)));
                    return r;
                case "info":
                    r.put("packageName", pkg);
                    r.put("debuggable", svc.isAppDebuggable(pkg));
                    r.put("backupAllowed", svc.isBackupAllowed(pkg));
                    r.put("suspended", svc.isAppSuspended(pkg));
                    r.put("dataDir", svc.getAppDataDir(pkg));
                    return r;
                default:
                    return PlusSupport.err("UNKNOWN_ACTION", "Unknown plus_pkg action: " + action);
            }
        } catch (Throwable t) {
            return PlusSupport.fromThrowable(t);
        }
    }

    private boolean streamInstallSingleApk(File apkFile, String packageName) {
        if (!apkFile.isFile()) return false;
        IBackupRestorePlus br = mgr.getBackupRestorePlus();
        if (br == null) return false;
        int sessionId = -1;
        try {
            sessionId = br.createInstallSession(packageName);
            if (sessionId < 0) return false;
            try (ParcelFileDescriptor pfd = PlusSupport.pipeFromFile(apkFile)) {
                if (!br.writeApkToSession(sessionId, "base.apk", pfd)) {
                    br.abandonInstallSession(sessionId);
                    return false;
                }
            }
            return br.commitInstallSession(sessionId);
        } catch (Throwable t) {
            if (sessionId >= 0) {
                try {
                    br.abandonInstallSession(sessionId);
                } catch (Throwable ignored) {
                }
            }
            return false;
        }
    }

    private JSONObject handlePackageFallback(String action, String pkg, JSONObject payload) {
        if (mgr.isEnhancedApiSupported()) {
            return PlusSupport.serviceUnavailable("IPackageGovernorPlus");
        }
        switch (action) {
            case "install": {
                String apk = PlusSupport.reqStr(payload, "apkPath");
                return PlusSupport.shellFallback(mgr, action, new String[]{"pm", "install", "-r", "-g", apk}, 60000);
            }
            case "uninstall_user":
                return PlusSupport.shellFallback(mgr, action, new String[]{"pm", "uninstall", "--user", "0", pkg}, 15000);
            case "restore_system":
                return PlusSupport.shellFallback(mgr, action, new String[]{"cmd", "package", "install-existing", pkg}, 15000);
            case "suspend":
                return PlusSupport.shellFallback(mgr, action, new String[]{"pm", "suspend", pkg}, 15000);
            case "unsuspend":
                return PlusSupport.shellFallback(mgr, action, new String[]{"pm", "unsuspend", pkg}, 15000);
            case "grant":
                return PlusSupport.shellFallback(mgr, action, new String[]{"pm", "grant", pkg, PlusSupport.reqStr(payload, "permission")}, 10000);
            case "revoke":
                return PlusSupport.shellFallback(mgr, action, new String[]{"pm", "revoke", pkg, PlusSupport.reqStr(payload, "permission")}, 10000);
            default:
                return PlusSupport.unsupportedStock("PackageGovernor." + action);
        }
    }

    public JSONObject handleActivityManager(JSONObject payload) {
        String action = PlusSupport.reqStr(payload, "action");
        String pkg = PlusSupport.reqStr(payload, "packageName");
        try {
            IActivityManagerPlus svc = mgr.getActivityManagerPlus();
            if (svc == null) {
                return handleAmFallback(action, pkg, payload);
            }
            JSONObject r = PlusSupport.ok(action);
            switch (action) {
                case "ps":
                    r.put("processes", PlusSupport.toJsonArray(svc.getRunningProcesses()));
                    return r;
                case "force_stop":
                    r.put("ok", svc.deepForceStop(pkg));
                    return r;
                case "freeze":
                    r.put("ok", svc.freezeApp(pkg));
                    return r;
                case "unfreeze":
                    r.put("ok", svc.unfreezeApp(pkg));
                    return r;
                case "is_frozen":
                    r.put("frozen", svc.isAppFrozen(pkg));
                    return r;
                case "standby_bucket":
                    r.put("ok", svc.setAppStandbyBucket(pkg, payload.optInt("bucket", 10)));
                    return r;
                case "kill_bg":
                    r.put("ok", svc.killAllBackgroundProcesses());
                    return r;
                case "process_limit":
                    svc.setAppProcessLimit(payload.optInt("limit", -1));
                    return r;
                case "clear_cache":
                    r.put("ok", svc.clearAppCache(pkg));
                    return r;
                case "clear_data":
                    r.put("ok", svc.clearAppData(pkg));
                    return r;
                default:
                    return PlusSupport.err("UNKNOWN_ACTION", "Unknown plus_am action: " + action);
            }
        } catch (Throwable t) {
            return PlusSupport.fromThrowable(t);
        }
    }

    private JSONObject handleAmFallback(String action, String pkg, JSONObject payload) {
        if (mgr.isEnhancedApiSupported()) {
            return PlusSupport.serviceUnavailable("IActivityManagerPlus");
        }
        switch (action) {
            case "force_stop":
                return PlusSupport.shellFallback(mgr, action, new String[]{"am", "force-stop", pkg}, 10000);
            case "freeze":
                return PlusSupport.shellFallback(mgr, action, new String[]{"pm", "disable-user", "--user", "0", pkg}, 10000);
            case "unfreeze":
                return PlusSupport.shellFallback(mgr, action, new String[]{"pm", "enable", pkg}, 10000);
            case "clear_data":
                return PlusSupport.shellFallback(mgr, action, new String[]{"pm", "clear", pkg}, 10000);
            case "standby_bucket":
                return PlusSupport.shellFallback(mgr, action,
                        new String[]{"am", "set-standby-bucket", pkg, String.valueOf(payload.optInt("bucket", 10))}, 10000);
            case "ps":
                return PlusSupport.shellFallback(mgr, action, new String[]{"ps", "-A"}, 10000);
            default:
                return PlusSupport.unsupportedStock("ActivityManagerPlus." + action);
        }
    }

    public JSONObject handleBackup(JSONObject payload) {
        String action = PlusSupport.reqStr(payload, "action");
        String pkg = PlusSupport.reqStr(payload, "packageName");
        try {
            IBackupRestorePlus svc = mgr.getBackupRestorePlus();
            if (svc == null) {
                if (mgr.isEnhancedApiSupported()) {
                    return PlusSupport.serviceUnavailable("IBackupRestorePlus");
                }
                return PlusSupport.unsupportedStock("BackupRestorePlus." + action);
            }
            JSONObject r = PlusSupport.ok(action);
            switch (action) {
                case "list_packages":
                    r.put("packages", PlusSupport.bundleListToJson(
                            svc.listInstalledPackages(payload.optBoolean("includeSystem", false))));
                    return r;
                case "metadata":
                    r.put("metadata", PlusSupport.bundleToJson(svc.getPackageMetadata(pkg)));
                    return r;
                case "apk_paths":
                    r.put("paths", PlusSupport.toJsonArray(svc.getApkPaths(pkg)));
                    return r;
                case "splits":
                    r.put("splits", PlusSupport.bundleListToJson(svc.listApkSplits(pkg)));
                    return r;
                case "stream_apk":
                    return PlusSupport.pfdReadResult(action, svc.streamApk(pkg),
                            PlusSupport.reqStr(payload, "outPath"), true, PlusSupport.MAX_READ_BYTES);
                case "stream_split":
                    return PlusSupport.pfdReadResult(action,
                            svc.streamApkSplit(pkg, PlusSupport.reqStr(payload, "splitName")),
                            PlusSupport.reqStr(payload, "outPath"), true, PlusSupport.MAX_READ_BYTES);
                case "data_size":
                    r.put("size", PlusSupport.bundleToJson(svc.getAppDataSize(pkg)));
                    return r;
                case "perm_state":
                    r.put("permissions", PlusSupport.bundleListToJson(svc.getPermissionState(pkg)));
                    return r;
                case "restore_perms": {
                    JSONArray arr = payload.optJSONArray("permissions");
                    List<Bundle> list = new ArrayList<>();
                    if (arr != null) {
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.optJSONObject(i);
                            if (o != null) list.add(PlusSupport.jsonToBundle(o));
                        }
                    }
                    r.put("restoredCount", svc.restorePermissions(pkg, list));
                    return r;
                }
                case "dump_settings": {
                    String ns = PlusSupport.reqStr(payload, "namespace");
                    r.put("namespace", ns);
                    r.put("settings", PlusSupport.bundleToJson(svc.dumpSettings(ns)));
                    return r;
                }
                case "restore_settings": {
                    String ns = PlusSupport.reqStr(payload, "namespace");
                    Bundle settings = PlusSupport.jsonToBundle(payload.optJSONObject("settings"));
                    r.put("restoredCount", svc.restoreSettings(ns, settings));
                    return r;
                }
                case "backup_ext":
                    return PlusSupport.pfdReadResult(action, svc.backupExternalData(pkg),
                            PlusSupport.reqStr(payload, "outPath"), true, PlusSupport.MAX_READ_BYTES);
                case "restore_ext": {
                    String tarPath = PlusSupport.reqStr(payload, "tarPath");
                    String b64 = payload.optString("base64", "");
                    try (ParcelFileDescriptor pfd = !tarPath.isEmpty()
                            ? PlusSupport.pipeFromFile(new File(tarPath))
                            : PlusSupport.pipeFromBytes(Base64.decode(b64, Base64.DEFAULT))) {
                        r.put("ok", svc.restoreExternalData(pkg, pfd));
                    }
                    return r;
                }
                case "backup_obb":
                    return PlusSupport.pfdReadResult(action, svc.backupObbData(pkg),
                            PlusSupport.reqStr(payload, "outPath"), true, PlusSupport.MAX_READ_BYTES);
                case "restore_obb": {
                    String tarPath = PlusSupport.reqStr(payload, "tarPath");
                    String b64 = payload.optString("base64", "");
                    try (ParcelFileDescriptor pfd = !tarPath.isEmpty()
                            ? PlusSupport.pipeFromFile(new File(tarPath))
                            : PlusSupport.pipeFromBytes(Base64.decode(b64, Base64.DEFAULT))) {
                        r.put("ok", svc.restoreObbData(pkg, pfd));
                    }
                    return r;
                }
                case "bmgr_status":
                    r.put("enabled", svc.isBackupEnabled());
                    r.put("transport", svc.getActiveBackupTransport());
                    r.put("sets", PlusSupport.bundleListToJson(svc.listBmgrBackupSets()));
                    return r;
                case "bmgr_backup":
                    r.put("ok", svc.requestBmgrBackup(pkg));
                    return r;
                default:
                    return PlusSupport.err("UNKNOWN_ACTION", "Unknown plus_backup action: " + action);
            }
        } catch (Throwable t) {
            return PlusSupport.fromThrowable(t);
        }
    }
}
