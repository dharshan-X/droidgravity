package com.agy.gateway.handlers.plus;

import android.os.ParcelFileDescriptor;
import android.util.Base64;

import com.agy.shell.ShizukuPlusManager;

import org.json.JSONObject;

import java.io.File;
import java.nio.charset.StandardCharsets;

import af.shizuku.server.IStorageProxy;

/**
 * Handles plus_storage commands backed by Shizuku+ IStorageProxy.
 */
public final class PlusStorageHandler {

    private final ShizukuPlusManager mgr;

    public PlusStorageHandler(ShizukuPlusManager mgr) {
        this.mgr = mgr;
    }

    public JSONObject handle(JSONObject payload) {
        String action = PlusSupport.reqStr(payload, "action");
        String path = PlusSupport.reqStr(payload, "path");
        try {
            IStorageProxy svc = mgr.getStorageProxy();
            if (svc == null) {
                if (mgr.isEnhancedApiSupported()) {
                    return PlusSupport.serviceUnavailable("IStorageProxy");
                }
                return PlusSupport.unsupportedStock("StorageProxy." + action);
            }
            JSONObject r = PlusSupport.ok(action);
            switch (action) {
                case "exists":
                    r.put("path", path);
                    r.put("exists", svc.exists(path));
                    return r;
                case "ls":
                case "list":
                    r.put("path", path);
                    r.put("entries", PlusSupport.toJsonArray(svc.listFiles(path)));
                    return r;
                case "stat":
                case "info":
                    r.put("path", path);
                    r.put("info", PlusSupport.bundleToJson(svc.getFileInfo(path)));
                    return r;
                case "mkdir":
                    r.put("ok", svc.mkdir(path));
                    return r;
                case "delete":
                case "rm":
                    r.put("ok", svc.delete(path));
                    return r;
                case "copy":
                case "cp": {
                    String src = PlusSupport.reqStr(payload, "srcPath");
                    String dst = PlusSupport.reqStr(payload, "destPath");
                    r.put("ok", svc.copyFile(src, dst));
                    return r;
                }
                case "read": {
                    boolean asB64 = payload.optBoolean("base64", false);
                    String outPath = PlusSupport.reqStr(payload, "outPath");
                    int maxBytes = payload.optInt("maxBytes", PlusSupport.MAX_READ_BYTES);
                    return PlusSupport.pfdReadResult(action,
                            svc.openFile(path, ParcelFileDescriptor.MODE_READ_ONLY),
                            outPath, asB64, maxBytes);
                }
                case "write": {
                    byte[] data;
                    String srcFile = PlusSupport.reqStr(payload, "srcPath");
                    if (!srcFile.isEmpty()) {
                        File f = new File(srcFile);
                        if (!f.isFile()) return PlusSupport.err("NOT_FOUND", "Local srcPath missing: " + srcFile);
                        try (ParcelFileDescriptor dstPfd = svc.openFile(path,
                                ParcelFileDescriptor.MODE_WRITE_ONLY
                                        | ParcelFileDescriptor.MODE_CREATE
                                        | ParcelFileDescriptor.MODE_TRUNCATE);
                             ParcelFileDescriptor srcPfd = ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY)) {
                            byte[] raw = PlusSupport.readPfdBytes(srcPfd, PlusSupport.MAX_READ_BYTES);
                            r.put("ok", PlusSupport.writeBytesToPfd(dstPfd, raw != null ? raw : new byte[0]));
                            r.put("size", raw != null ? raw.length : 0);
                            return r;
                        }
                    }
                    if (payload.has("base64")) {
                        data = Base64.decode(payload.optString("base64", ""), Base64.DEFAULT);
                    } else {
                        data = payload.optString("text", "").getBytes(StandardCharsets.UTF_8);
                    }
                    ParcelFileDescriptor pfd = svc.openFile(path,
                            ParcelFileDescriptor.MODE_WRITE_ONLY
                                    | ParcelFileDescriptor.MODE_CREATE
                                    | ParcelFileDescriptor.MODE_TRUNCATE);
                    if (pfd == null) {
                        return PlusSupport.err("OPEN_FAILED", "StorageProxy.openFile returned null for " + path);
                    }
                    r.put("ok", PlusSupport.writeBytesToPfd(pfd, data));
                    r.put("size", data.length);
                    return r;
                }
                case "content": {
                    String uri = PlusSupport.reqStr(payload, "uri");
                    return PlusSupport.pfdReadResult(action, svc.openContentUri(uri),
                            PlusSupport.reqStr(payload, "outPath"),
                            payload.optBoolean("base64", false),
                            payload.optInt("maxBytes", PlusSupport.MAX_READ_BYTES));
                }
                case "tar": {
                    String pkgCtx = PlusSupport.reqStr(payload, "packageName");
                    return PlusSupport.pfdReadResult(action,
                            svc.tarDirectory(path, pkgCtx.isEmpty() ? null : pkgCtx),
                            PlusSupport.reqStr(payload, "outPath"),
                            true, PlusSupport.MAX_READ_BYTES);
                }
                case "restore_tar": {
                    String pkgCtx = PlusSupport.reqStr(payload, "packageName");
                    String tarPath = PlusSupport.reqStr(payload, "tarPath");
                    String b64 = payload.optString("base64", "");
                    try (ParcelFileDescriptor pipe = !tarPath.isEmpty()
                            ? PlusSupport.pipeFromFile(new File(tarPath))
                            : PlusSupport.pipeFromBytes(Base64.decode(b64, Base64.DEFAULT))) {
                        r.put("ok", svc.restoreTarDirectory(path, pkgCtx.isEmpty() ? null : pkgCtx, pipe));
                    }
                    return r;
                }
                default:
                    return PlusSupport.err("UNKNOWN_ACTION", "Unknown plus_storage action: " + action);
            }
        } catch (Throwable t) {
            return PlusSupport.fromThrowable(t);
        }
    }
}
