package com.agy.gateway.handlers.plus;

import com.agy.shell.ShizukuPlusManager;

import org.json.JSONObject;

import af.shizuku.server.IAppInspector;

/**
 * Handles plus_inspect commands backed by IAppInspector (with safe shell fallback).
 */
public final class PlusInspectorHandler {

    private final ShizukuPlusManager mgr;

    public PlusInspectorHandler(ShizukuPlusManager mgr) {
        this.mgr = mgr;
    }

    public JSONObject handle(JSONObject payload) {
        String action = PlusSupport.reqStr(payload, "action");
        String pkg = PlusSupport.reqStr(payload, "packageName");
        try {
            IAppInspector svc = mgr.getAppInspector();
            if (svc == null) {
                return handleFallback(action, pkg, payload);
            }
            JSONObject r = PlusSupport.ok(action);
            switch (action) {
                case "pids":
                    r.put("pids", PlusSupport.bundleToJson(svc.getRunningAppPids()));
                    return r;
                case "logcat": {
                    int maxLines = Math.max(1, Math.min(10000, payload.optInt("lines", 200)));
                    r.put("logcat", svc.readLogcat(pkg.isEmpty() ? null : pkg, maxLines));
                    return r;
                }
                case "dumpsys": {
                    String serviceName = PlusSupport.reqStr(payload, "service");
                    if (serviceName.isEmpty()) return PlusSupport.err("BAD_REQUEST", "service required");
                    r.put("service", serviceName);
                    r.put("output", svc.getDumpsys(serviceName));
                    return r;
                }
                case "open_files": {
                    int pid = payload.optInt("pid", -1);
                    if (pid <= 0) return PlusSupport.err("BAD_REQUEST", "valid pid required");
                    r.put("pid", pid);
                    r.put("files", PlusSupport.toJsonArray(svc.getOpenFiles(pid)));
                    return r;
                }
                case "proc": {
                    int pid = payload.optInt("pid", -1);
                    String filename = PlusSupport.reqStr(payload, "file");
                    if (pid <= 0 || filename.isEmpty()) {
                        return PlusSupport.err("BAD_REQUEST", "pid and file required");
                    }
                    r.put("pid", pid);
                    r.put("file", filename);
                    r.put("content", svc.readProcFile(pid, filename));
                    return r;
                }
                case "providers":
                    r.put("providers", PlusSupport.toJsonArray(svc.getExportedProviders(pkg)));
                    return r;
                case "query_provider": {
                    String uri = PlusSupport.reqStr(payload, "uri");
                    String proj = PlusSupport.reqStr(payload, "projection");
                    r.put("rows", PlusSupport.bundleListToJson(
                            svc.queryContentProvider(uri, proj.isEmpty() ? null : proj)));
                    return r;
                }
                case "call_provider": {
                    String uri = PlusSupport.reqStr(payload, "uri");
                    String method = PlusSupport.reqStr(payload, "method");
                    String arg = PlusSupport.reqStr(payload, "arg");
                    r.put("result", PlusSupport.bundleToJson(
                            svc.callContentProvider(uri, method, arg.isEmpty() ? null : arg)));
                    return r;
                }
                case "dump_heap": {
                    int pid = payload.optInt("pid", -1);
                    String dest = PlusSupport.reqStr(payload, "destPath");
                    if (pid <= 0 || dest.isEmpty()) return PlusSupport.err("BAD_REQUEST", "pid and destPath required");
                    r.put("ok", svc.dumpHeap(pid, dest));
                    return r;
                }
                case "bu_backup":
                    return PlusSupport.pfdReadResult(action, svc.backupViaSystemAgent(pkg),
                            PlusSupport.reqStr(payload, "outPath"), true, PlusSupport.MAX_READ_BYTES);
                default:
                    return PlusSupport.err("UNKNOWN_ACTION", "Unknown plus_inspect action: " + action);
            }
        } catch (Throwable t) {
            return PlusSupport.fromThrowable(t);
        }
    }

    private JSONObject handleFallback(String action, String pkg, JSONObject payload) {
        if (mgr.isEnhancedApiSupported()) {
            return PlusSupport.serviceUnavailable("IAppInspector");
        }
        switch (action) {
            case "logcat": {
                int lines = Math.max(1, Math.min(2000, payload.optInt("lines", 200)));
                return PlusSupport.shellFallback(mgr, action, new String[]{"logcat", "-d", "-t", String.valueOf(lines)}, 10000);
            }
            case "dumpsys":
                return PlusSupport.shellFallback(mgr, action, new String[]{"dumpsys", PlusSupport.reqStr(payload, "service")}, 15000);
            case "pids":
                return PlusSupport.shellFallback(mgr, action, new String[]{"ps", "-A", "-o", "PID,NAME"}, 10000);
            default:
                return PlusSupport.unsupportedStock("AppInspector." + action);
        }
    }
}
