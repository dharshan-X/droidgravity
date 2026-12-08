package com.agy.shell;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;
import android.util.Log;

import com.agy.util.IoUtil;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import af.shizuku.server.IAICorePlus;
import af.shizuku.server.IActivityManagerPlus;
import af.shizuku.server.IApkPatcher;
import af.shizuku.server.IAppInspector;
import af.shizuku.server.IBackupRestorePlus;
import af.shizuku.server.IContinuityBridge;
import af.shizuku.server.IDeviceControlPlus;
import af.shizuku.server.IDisplayTunerPlus;
import af.shizuku.server.IOverlayManagerPlus;
import af.shizuku.server.IPackageGovernorPlus;
import af.shizuku.server.IPrivilegedDataSource;
import af.shizuku.server.IStatusBarGovernorPlus;
import af.shizuku.server.IStorageProxy;
import af.shizuku.server.ITaskManagerPlus;
import af.shizuku.server.IWindowManagerPlus;
import moe.shizuku.server.IShizukuService;
import rikka.shizuku.Shizuku;
import rikka.shizuku.ShizukuApiConstants;
import rikka.shizuku.ShizukuPlusAPI;
import rikka.shizuku.ShizukuRemoteProcess;
import rikka.sui.Sui;

/**
 * Central coordinator for Shizuku / Shizuku+ Binder lifecycle, capability
 * detection, permission requests, shell execution (Binder IPC + rish fallback),
 * and checked AIDL sub-service acquisition.
 */
public final class ShizukuPlusManager {

    private static final String TAG = "ShizukuPlusMgr";
    public static final String PKG_SHIZUKU_PLUS = "af.shizuku.plus.api";
    public static final String PKG_SHIZUKU_STOCK = "moe.shizuku.privileged.api";
    private static final int MAX_STREAM_CAPTURE_BYTES = 1024 * 1024;

    private static volatile ShizukuPlusManager instance;

    private final Context appContext;
    private final RishLocator rishLocator;
    private final AtomicInteger nextRequestCode = new AtomicInteger(7000);

    private volatile boolean binderEverReceived = false;
    private volatile long lastEventMs = 0L;
    private volatile int lastPermissionRequestCode = -1;
    private volatile int lastPermissionResult = Integer.MIN_VALUE;

    private ShizukuPlusManager(Context context) {
        this.appContext = context.getApplicationContext();
        this.rishLocator = new RishLocator(this.appContext);
        registerListeners();
    }

    public static synchronized ShizukuPlusManager getInstance(Context context) {
        if (instance == null) {
            instance = new ShizukuPlusManager(context);
        }
        return instance;
    }

    private void registerListeners() {
        Shizuku.addBinderReceivedListenerSticky(() -> {
            binderEverReceived = true;
            lastEventMs = System.currentTimeMillis();
            Log.i(TAG, "Binder received: flavor=" + getServerFlavor()
                    + ", granted=" + isPermissionGranted());
        });
        Shizuku.addBinderDeadListener(() -> {
            lastEventMs = System.currentTimeMillis();
            Log.w(TAG, "Shizuku binder died");
        });
        Shizuku.addRequestPermissionResultListener((requestCode, grantResult) -> {
            lastPermissionRequestCode = requestCode;
            lastPermissionResult = grantResult;
            lastEventMs = System.currentTimeMillis();
            Log.i(TAG, "Permission result req=" + requestCode + " grant=" + grantResult);
        });
    }

    public Context getAppContext() {
        return appContext;
    }

    public boolean isBinderAlive() {
        try {
            return Shizuku.pingBinder();
        } catch (Throwable t) {
            return false;
        }
    }

    public boolean isPermissionGranted() {
        if (!isBinderAlive()) {
            return false;
        }
        try {
            return Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable t) {
            return false;
        }
    }

    public boolean isEnhancedApiSupported() {
        if (!isPermissionGranted()) {
            return false;
        }
        try {
            return ShizukuPlusAPI.isEnhancedApiSupported();
        } catch (Throwable t) {
            return false;
        }
    }

    public boolean isRishExecutable() {
        File rish = rishLocator.rishBinary();
        return rish != null && rish.isFile() && rish.canExecute();
    }

    public String getServerFlavor() {
        if (isBinderAlive()) {
            if (Sui.isSui()) {
                return "sui";
            }
            if (isEnhancedApiSupported()) {
                return "shizuku_plus";
            }
            return "shizuku";
        }
        if (isRishExecutable()) {
            return "rish_only";
        }
        return "unavailable";
    }

    public String getTransportLabel() {
        switch (getServerFlavor()) {
            case "shizuku_plus":
                return "binder_plus";
            case "sui":
                return "binder_sui";
            case "shizuku":
                return "binder_shizuku";
            case "rish_only":
                return "rish";
            default:
                return "none";
        }
    }

    public JSONArray getInstalledManagers() {
        JSONArray arr = new JSONArray();
        PackageManager pm = appContext.getPackageManager();
        for (String pkg : new String[]{PKG_SHIZUKU_PLUS, PKG_SHIZUKU_STOCK}) {
            if (isPackageInstalled(pm, pkg)) {
                arr.put(pkg);
            }
        }
        return arr;
    }

    public String getPrimaryInstalledManager() {
        PackageManager pm = appContext.getPackageManager();
        if (isPackageInstalled(pm, PKG_SHIZUKU_PLUS)) {
            return PKG_SHIZUKU_PLUS;
        }
        if (isPackageInstalled(pm, PKG_SHIZUKU_STOCK)) {
            return PKG_SHIZUKU_STOCK;
        }
        return "";
    }

    private static boolean isPackageInstalled(PackageManager pm, String pkg) {
        try {
            pm.getPackageInfo(pkg, 0);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public JSONObject getStatusJson(boolean probeRishLive) {
        JSONObject o = new JSONObject();
        try {
            boolean binderAlive = isBinderAlive();
            boolean granted = binderAlive && isPermissionGranted();
            boolean enhanced = granted && isEnhancedApiSupported();
            String flavor = getServerFlavor();
            JSONArray managers = getInstalledManagers();

            o.put("ok", true);
            o.put("binderAlive", binderAlive);
            o.put("binderEverReceived", binderEverReceived);
            o.put("permissionGranted", granted);
            o.put("shouldShowRationale", binderAlive && !granted && safeShouldShowRationale());
            o.put("serverFlavor", flavor);
            o.put("enhancedApi", enhanced);
            o.put("transport", getTransportLabel());
            o.put("clientApiVersion", ShizukuApiConstants.SERVER_VERSION);
            o.put("clientPatchVersion", ShizukuApiConstants.SERVER_PATCH_VERSION);
            o.put("lastEventMs", lastEventMs);
            o.put("lastPermissionRequestCode", lastPermissionRequestCode);
            o.put("lastPermissionGrantedResult", lastPermissionResult == PackageManager.PERMISSION_GRANTED);
            o.put("installedManagers", managers);
            o.put("installedManager", getPrimaryInstalledManager());
            o.put("rishAvailable", isRishExecutable());
            o.put("scopes", ShizukuPlusPrefs.toJson(appContext));

            if (binderAlive && granted) {
                o.put("serverUid", safeGetUid());
                o.put("serverApiVersion", safeGetVersion());
                o.put("serverPatchVersion", safeGetPatchVersion());
                o.put("seLinuxContext", safeGetSeLinux());
                o.put("dhizukuAvailable", enhanced && safeIsDhizukuAvailable());
            } else {
                o.put("serverUid", -1);
                o.put("serverApiVersion", -1);
                o.put("serverPatchVersion", -1);
                o.put("seLinuxContext", "");
                o.put("dhizukuAvailable", false);
            }

            if (probeRishLive) {
                ShellResult r = execViaRish(new String[]{"id"}, 5000);
                o.put("rishLiveOk", r.ok);
                o.put("rishLiveOutput", r.ok ? r.stdout : r.stderr);
            }
        } catch (Exception e) {
            try {
                o.put("ok", false);
                o.put("error", e.getMessage());
            } catch (Exception ignored) {
            }
        }
        return o;
    }

    private boolean safeShouldShowRationale() {
        try {
            return Shizuku.shouldShowRequestPermissionRationale();
        } catch (Throwable t) {
            return false;
        }
    }

    private int safeGetUid() {
        try {
            return Shizuku.getUid();
        } catch (Throwable t) {
            return -1;
        }
    }

    private int safeGetVersion() {
        try {
            return Shizuku.getVersion();
        } catch (Throwable t) {
            return -1;
        }
    }

    private int safeGetPatchVersion() {
        try {
            return Shizuku.getServerPatchVersion();
        } catch (Throwable t) {
            return -1;
        }
    }

    private String safeGetSeLinux() {
        try {
            String s = Shizuku.getSELinuxContext();
            return s != null ? s : "";
        } catch (Throwable t) {
            return "";
        }
    }

    private boolean safeIsDhizukuAvailable() {
        try {
            return ShizukuPlusAPI.Dhizuku.isAvailable();
        } catch (Throwable t) {
            return false;
        }
    }

    public JSONObject requestPermission() {
        JSONObject resp = new JSONObject();
        try {
            if (!isBinderAlive()) {
                resp.put("ok", false);
                resp.put("code", "BINDER_NOT_CONNECTED");
                resp.put("error", "Shizuku service binder is not connected. Start Shizuku+ or stock Shizuku first.");
                resp.put("installedManager", getPrimaryInstalledManager());
                return resp;
            }
            if (isPermissionGranted()) {
                resp.put("ok", true);
                resp.put("alreadyGranted", true);
                resp.put("granted", true);
                resp.put("status", getStatusJson(false));
                return resp;
            }
            int reqCode = nextRequestCode.getAndIncrement();
            Shizuku.requestPermission(reqCode);
            resp.put("ok", true);
            resp.put("requested", true);
            resp.put("granted", false);
            resp.put("requestCode", reqCode);
            resp.put("message", "Permission dialog dispatched to Shizuku manager.");
        } catch (Throwable t) {
            try {
                resp.put("ok", false);
                resp.put("code", "REQUEST_PERMISSION_FAILED");
                resp.put("error", t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName());
            } catch (Exception ignored) {
            }
        }
        return resp;
    }

    public JSONObject openManagerApp() {
        JSONObject resp = new JSONObject();
        try {
            String pkg = getPrimaryInstalledManager();
            if (pkg.isEmpty()) {
                resp.put("ok", false);
                resp.put("code", "MANAGER_NOT_INSTALLED");
                resp.put("error", "Neither Shizuku+ (af.shizuku.plus.api) nor Shizuku (moe.shizuku.privileged.api) is installed.");
                return resp;
            }
            Intent launch = appContext.getPackageManager().getLaunchIntentForPackage(pkg);
            if (launch == null) {
                resp.put("ok", false);
                resp.put("code", "NO_LAUNCH_INTENT");
                resp.put("error", "Could not resolve launch intent for " + pkg);
                return resp;
            }
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            appContext.startActivity(launch);
            resp.put("ok", true);
            resp.put("packageName", pkg);
        } catch (Throwable t) {
            try {
                resp.put("ok", false);
                resp.put("error", t.getMessage());
            } catch (Exception ignored) {
            }
        }
        return resp;
    }

    // -------------------------------------------------------------------------
    // Direct IShizukuService & Plus Sub-Service Getters (checked descriptors)
    // -------------------------------------------------------------------------

    public IShizukuService getService() {
        if (!isPermissionGranted()) return null;
        try {
            IBinder binder = Shizuku.getBinder();
            if (binder == null || !binder.isBinderAlive()) return null;
            return IShizukuService.Stub.asInterface(binder);
        } catch (Throwable t) {
            Log.w(TAG, "getService failed: " + t.getMessage());
            return null;
        }
    }

    private <T extends IInterface> T checkInterface(T service, String descriptor) {
        if (service == null) return null;
        try {
            String actual = service.asBinder().getInterfaceDescriptor();
            if (actual == null || actual.isEmpty() || descriptor.equals(actual)) {
                return service;
            }
            Log.w(TAG, "Unexpected binder descriptor " + actual + " for " + descriptor);
        } catch (Throwable t) {
            Log.w(TAG, "checkInterface failed for " + descriptor + ": " + t.getMessage());
        }
        return null;
    }

    public IStorageProxy getStorageProxy() {
        if (!isEnhancedApiSupported()) return null;
        IShizukuService svc = getService();
        if (svc == null) return null;
        try {
            return checkInterface(svc.getStorageProxy(), "af.shizuku.server.IStorageProxy");
        } catch (RemoteException | RuntimeException e) {
            Log.w(TAG, "getStorageProxy: " + e.getMessage());
            return null;
        }
    }

    public IPackageGovernorPlus getPackageGovernor() {
        if (!isEnhancedApiSupported()) return null;
        IShizukuService svc = getService();
        if (svc == null) return null;
        try {
            return checkInterface(svc.getPackageGovernorPlus(), "af.shizuku.server.IPackageGovernorPlus");
        } catch (RemoteException | RuntimeException e) {
            return null;
        }
    }

    public IActivityManagerPlus getActivityManagerPlus() {
        if (!isEnhancedApiSupported()) return null;
        IShizukuService svc = getService();
        if (svc == null) return null;
        try {
            return checkInterface(svc.getActivityManagerPlus(), "af.shizuku.server.IActivityManagerPlus");
        } catch (RemoteException | RuntimeException e) {
            return null;
        }
    }

    public IBackupRestorePlus getBackupRestorePlus() {
        if (!isEnhancedApiSupported()) return null;
        IShizukuService svc = getService();
        if (svc == null) return null;
        try {
            return checkInterface(svc.getBackupRestorePlus(), "af.shizuku.server.IBackupRestorePlus");
        } catch (RemoteException | RuntimeException e) {
            return null;
        }
    }

    public IAppInspector getAppInspector() {
        if (!isEnhancedApiSupported()) return null;
        IShizukuService svc = getService();
        if (svc == null) return null;
        try {
            return checkInterface(svc.getAppInspector(), "af.shizuku.server.IAppInspector");
        } catch (RemoteException | RuntimeException e) {
            return null;
        }
    }

    public IAICorePlus getAICorePlus() {
        if (!isEnhancedApiSupported()) return null;
        IShizukuService svc = getService();
        if (svc == null) return null;
        try {
            return checkInterface(svc.getAICorePlus(), "af.shizuku.server.IAICorePlus");
        } catch (RemoteException | RuntimeException e) {
            return null;
        }
    }

    public IPrivilegedDataSource getPrivilegedDataSource() {
        if (!isEnhancedApiSupported()) return null;
        IShizukuService svc = getService();
        if (svc == null) return null;
        try {
            return checkInterface(svc.getPrivilegedDataSource(), "af.shizuku.server.IPrivilegedDataSource");
        } catch (RemoteException | RuntimeException e) {
            return null;
        }
    }

    public IDeviceControlPlus getDeviceControlPlus() {
        if (!isEnhancedApiSupported()) return null;
        IShizukuService svc = getService();
        if (svc == null) return null;
        try {
            return checkInterface(svc.getDeviceControlPlus(), "af.shizuku.server.IDeviceControlPlus");
        } catch (RemoteException | RuntimeException e) {
            return null;
        }
    }

    public IWindowManagerPlus getWindowManagerPlus() {
        if (!isEnhancedApiSupported()) return null;
        IShizukuService svc = getService();
        if (svc == null) return null;
        try {
            return checkInterface(svc.getWindowManagerPlus(), "af.shizuku.server.IWindowManagerPlus");
        } catch (RemoteException | RuntimeException e) {
            return null;
        }
    }

    public IDisplayTunerPlus getDisplayTunerPlus() {
        if (!isEnhancedApiSupported()) return null;
        IShizukuService svc = getService();
        if (svc == null) return null;
        try {
            return checkInterface(svc.getDisplayTunerPlus(), "af.shizuku.server.IDisplayTunerPlus");
        } catch (RemoteException | RuntimeException e) {
            return null;
        }
    }

    public IStatusBarGovernorPlus getStatusBarGovernorPlus() {
        if (!isEnhancedApiSupported()) return null;
        IShizukuService svc = getService();
        if (svc == null) return null;
        try {
            return checkInterface(svc.getStatusBarGovernorPlus(), "af.shizuku.server.IStatusBarGovernorPlus");
        } catch (RemoteException | RuntimeException e) {
            return null;
        }
    }

    public ITaskManagerPlus getTaskManagerPlus() {
        if (!isEnhancedApiSupported()) return null;
        IShizukuService svc = getService();
        if (svc == null) return null;
        try {
            return checkInterface(svc.getTaskManagerPlus(), "af.shizuku.server.ITaskManagerPlus");
        } catch (RemoteException | RuntimeException e) {
            return null;
        }
    }

    public IApkPatcher getApkPatcher() {
        if (!isEnhancedApiSupported()) return null;
        IShizukuService svc = getService();
        if (svc == null) return null;
        try {
            return checkInterface(svc.getApkPatcher(), "af.shizuku.server.IApkPatcher");
        } catch (RemoteException | RuntimeException e) {
            return null;
        }
    }

    public IOverlayManagerPlus getOverlayManagerPlus() {
        if (!isEnhancedApiSupported()) return null;
        IShizukuService svc = getService();
        if (svc == null) return null;
        try {
            return checkInterface(svc.getOverlayManagerPlus(), "af.shizuku.server.IOverlayManagerPlus");
        } catch (RemoteException | RuntimeException e) {
            return null;
        }
    }

    public IContinuityBridge getContinuityBridge() {
        if (!isEnhancedApiSupported()) return null;
        IShizukuService svc = getService();
        if (svc == null) return null;
        try {
            return checkInterface(svc.getContinuityBridge(), "af.shizuku.server.IContinuityBridge");
        } catch (RemoteException | RuntimeException e) {
            return null;
        }
    }

    public List<String> getRecentServerLogs() {
        IShizukuService svc = getService();
        if (svc == null) return Collections.emptyList();
        try {
            List<String> logs = svc.getRecentLogs();
            return logs != null ? logs : Collections.emptyList();
        } catch (Throwable t) {
            return Collections.emptyList();
        }
    }

    public boolean elevateApp(String packageName) {
        if (!isEnhancedApiSupported() || packageName == null || packageName.trim().isEmpty()) {
            return false;
        }
        IShizukuService svc = getService();
        if (svc == null) return false;
        try {
            svc.elevateApp(packageName.trim());
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "elevateApp failed: " + t.getMessage());
            return false;
        }
    }

    public boolean isPlusFeatureEnabled(String key) {
        if (!isEnhancedApiSupported() || key == null) return false;
        IShizukuService svc = getService();
        if (svc == null) return false;
        try {
            return svc.isPlusFeatureEnabled(key);
        } catch (Throwable t) {
            return false;
        }
    }

    public String getPlusSetting(String key) {
        if (!isEnhancedApiSupported() || key == null) return "";
        IShizukuService svc = getService();
        if (svc == null) return "";
        try {
            String v = svc.getPlusSetting(key);
            return v != null ? v : "";
        } catch (Throwable t) {
            return "";
        }
    }

    // -------------------------------------------------------------------------
    // Unified Privileged Shell Execution (Binder IPC + rish fallback)
    // -------------------------------------------------------------------------

    public static final class ShellResult {
        public final boolean ok;
        public final int exitCode;
        public final String stdout;
        public final String stderr;
        public final String transport;
        public final long durationMs;
        public final boolean timedOut;
        public final boolean detached;

        public ShellResult(boolean ok, int exitCode, String stdout, String stderr,
                           String transport, long durationMs, boolean timedOut, boolean detached) {
            this.ok = ok;
            this.exitCode = exitCode;
            this.stdout = stdout != null ? stdout : "";
            this.stderr = stderr != null ? stderr : "";
            this.transport = transport != null ? transport : "none";
            this.durationMs = durationMs;
            this.timedOut = timedOut;
            this.detached = detached;
        }
    }

    public ShellResult runShellCommand(String command, long timeoutMs, boolean detached) {
        if (command == null || command.trim().isEmpty()) {
            return new ShellResult(false, -1, "", "empty command", "none", 0, false, detached);
        }
        return runShellArgs(new String[]{"/system/bin/sh", "-c", command}, timeoutMs, detached);
    }

    public ShellResult runShellArgs(String[] cmd, long timeoutMs, boolean detached) {
        long start = System.currentTimeMillis();
        long effTimeout = timeoutMs > 0 ? timeoutMs : 30000L;

        if (isBinderAlive() && isPermissionGranted()) {
            return execViaBinder(cmd, effTimeout, detached, start);
        }
        if (detached) {
            return new ShellResult(false, -1, "",
                    "Detached background execution requires an active granted Shizuku/Shizuku+ Binder.",
                    getTransportLabel(), System.currentTimeMillis() - start, false, true);
        }
        if (isRishExecutable()) {
            return execViaRish(cmd, effTimeout);
        }
        return new ShellResult(false, -1, "",
                "Shizuku Binder is unavailable and bundled rish is missing/not executable.",
                "none", System.currentTimeMillis() - start, false, false);
    }

    private ShellResult execViaBinder(String[] cmd, long timeoutMs, boolean detached, long start) {
        String transport = getTransportLabel();
        ShizukuRemoteProcess proc = null;
        try {
            proc = detached
                    ? ShizukuPlusAPI.executeShellDetached(cmd, null, null)
                    : Shizuku.newProcess(cmd, null, null);
            if (proc == null) {
                return new ShellResult(false, -1, "", "Shizuku.newProcess returned null",
                        transport, System.currentTimeMillis() - start, false, detached);
            }
            if (detached) {
                IoUtil.closeQuietly(proc.getOutputStream());
                return new ShellResult(true, 0, "Spawned detached process via Shizuku Binder",
                        "", transport, System.currentTimeMillis() - start, false, true);
            }

            IoUtil.closeQuietly(proc.getOutputStream());
            final StringBuilder outBuf = new StringBuilder();
            final StringBuilder errBuf = new StringBuilder();
            final InputStream inStream = proc.getInputStream();
            final InputStream errStream = proc.getErrorStream();

            Thread outThread = new Thread(() -> readBounded(inStream, outBuf), "ShzBinderOut");
            Thread errThread = new Thread(() -> readBounded(errStream, errBuf), "ShzBinderErr");
            outThread.setDaemon(true);
            errThread.setDaemon(true);
            outThread.start();
            errThread.start();

            boolean finished;
            try {
                finished = proc.waitForTimeout(timeoutMs, TimeUnit.MILLISECONDS);
            } catch (Throwable waitTimeoutUnsupported) {
                final ShizukuRemoteProcess ref = proc;
                final int[] codeBox = new int[]{-1};
                final boolean[] doneBox = new boolean[]{false};
                Thread waiter = new Thread(() -> {
                    try {
                        codeBox[0] = ref.waitFor();
                        doneBox[0] = true;
                    } catch (Throwable ignored) {
                    }
                }, "ShzBinderWait");
                waiter.setDaemon(true);
                waiter.start();
                waiter.join(timeoutMs);
                finished = doneBox[0];
            }

            if (!finished) {
                proc.destroy();
                outThread.join(300);
                errThread.join(300);
                errBuf.append("\n[Timed out after ").append(timeoutMs).append("ms]");
                return new ShellResult(false, -1, outBuf.toString().trim(),
                        errBuf.toString().trim(), transport, System.currentTimeMillis() - start, true, false);
            }

            int code = proc.exitValue();
            outThread.join(500);
            errThread.join(500);
            return new ShellResult(code == 0, code, outBuf.toString().trim(),
                    errBuf.toString().trim(), transport, System.currentTimeMillis() - start, false, false);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            if (proc != null) proc.destroy();
            return new ShellResult(false, -1, "", "Interrupted",
                    transport, System.currentTimeMillis() - start, false, detached);
        } catch (Throwable t) {
            if (proc != null) proc.destroy();
            return new ShellResult(false, -1, "",
                    t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName(),
                    transport, System.currentTimeMillis() - start, false, detached);
        }
    }

    private ShellResult execViaRish(String[] cmd, long timeoutMs) {
        long start = System.currentTimeMillis();
        File rish = rishLocator.rishBinary();
        if (rish == null || !rish.isFile() || !rish.canExecute()) {
            return new ShellResult(false, -1, "", "rish unavailable", "rish", 0, false, false);
        }
        String joined = joinShellCmd(cmd);
        Process proc = null;
        try {
            ProcessBuilder pb = new ProcessBuilder(
                    rish.getAbsolutePath(),
                    "-c",
                    "env -u LD_LIBRARY_PATH " + joined
            );
            pb.environment().remove("LD_LIBRARY_PATH");
            pb.environment().remove("LD_PRELOAD");
            pb.environment().put("RISH_APPLICATION_ID", appContext.getPackageName());
            pb.directory(appContext.getFilesDir());
            proc = pb.start();
            IoUtil.closeQuietly(proc.getOutputStream());

            final StringBuilder outBuf = new StringBuilder();
            final StringBuilder errBuf = new StringBuilder();
            final InputStream inStream = proc.getInputStream();
            final InputStream errStream = proc.getErrorStream();
            Thread tOut = new Thread(() -> readBounded(inStream, outBuf), "RishOut");
            Thread tErr = new Thread(() -> readBounded(errStream, errBuf), "RishErr");
            tOut.setDaemon(true);
            tErr.setDaemon(true);
            tOut.start();
            tErr.start();

            boolean finished = proc.waitFor(timeoutMs, TimeUnit.MILLISECONDS);
            if (!finished) {
                proc.destroy();
                tOut.join(300);
                tErr.join(300);
                errBuf.append("\n[Timed out after ").append(timeoutMs).append("ms]");
                return new ShellResult(false, -1, outBuf.toString().trim(),
                        errBuf.toString().trim(), "rish_fallback", System.currentTimeMillis() - start, true, false);
            }
            int code = proc.exitValue();
            tOut.join(500);
            tErr.join(500);
            return new ShellResult(code == 0, code, outBuf.toString().trim(),
                    errBuf.toString().trim(), "rish_fallback", System.currentTimeMillis() - start, false, false);
        } catch (Exception e) {
            if (proc != null) proc.destroy();
            return new ShellResult(false, -1, "",
                    e.getMessage() != null ? e.getMessage() : "rish error",
                    "rish_fallback", System.currentTimeMillis() - start, false, false);
        }
    }

    private static void readBounded(InputStream in, StringBuilder out) {
        if (in == null) return;
        byte[] buf = new byte[8192];
        int total = 0;
        boolean truncated = false;
        try {
            int n;
            while ((n = in.read(buf)) != -1) {
                if (total < MAX_STREAM_CAPTURE_BYTES) {
                    int take = Math.min(n, MAX_STREAM_CAPTURE_BYTES - total);
                    out.append(new String(buf, 0, take, StandardCharsets.UTF_8));
                    total += take;
                    if (take < n) {
                        truncated = true;
                    }
                } else {
                    truncated = true;
                }
            }
            if (truncated) {
                out.append("\n...[truncated at ").append(MAX_STREAM_CAPTURE_BYTES).append(" bytes]");
            }
        } catch (Exception ignored) {
        } finally {
            IoUtil.closeQuietly(in);
        }
    }

    private static String joinShellCmd(String[] cmd) {
        if (cmd == null || cmd.length == 0) return "";
        if (cmd.length == 3 && ("sh".equals(cmd[0]) || "/system/bin/sh".equals(cmd[0])) && "-c".equals(cmd[1])) {
            return cmd[2];
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cmd.length; i++) {
            if (i > 0) sb.append(' ');
            sb.append(com.agy.util.ShellQuote.quote(cmd[i] == null ? "" : cmd[i]));
        }
        return sb.toString();
    }
}
