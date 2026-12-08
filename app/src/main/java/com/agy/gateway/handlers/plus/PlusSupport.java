package com.agy.gateway.handlers.plus;

import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.util.Base64;

import com.agy.shell.ShizukuPlusManager;
import com.agy.util.IoUtil;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Array;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * Shared JSON, Bundle, ParcelFileDescriptor, and fallback helpers for Shizuku+ handlers.
 */
public final class PlusSupport {

    public static final int MAX_READ_BYTES = 2 * 1024 * 1024;

    private PlusSupport() {
    }

    public static JSONObject ok(String action) {
        JSONObject o = new JSONObject();
        try {
            o.put("ok", true);
            if (action != null && !action.isEmpty()) {
                o.put("action", action);
            }
        } catch (Exception ignored) {
        }
        return o;
    }

    public static JSONObject err(String code, String message) {
        JSONObject o = new JSONObject();
        try {
            o.put("ok", false);
            o.put("code", code != null ? code : "ERROR");
            o.put("error", message != null ? message : "unknown error");
        } catch (Exception ignored) {
        }
        return o;
    }

    public static JSONObject fromThrowable(Throwable t) {
        if (t == null) {
            return err("ERROR", "unknown error");
        }
        String msg = t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName();
        String lower = msg.toLowerCase();
        if (t instanceof SecurityException) {
            if (lower.contains("developer options") || lower.contains("turned off") || lower.contains("disabled")) {
                return err("FEATURE_DISABLED_IN_SHIZUKU_PLUS", msg);
            }
            return err("SHIZUKU_PERMISSION_REQUIRED", msg);
        }
        if (t instanceof UnsupportedOperationException) {
            return err("UNSUPPORTED_ON_STOCK_SHIZUKU", msg);
        }
        return err("ERROR", msg);
    }

    public static JSONObject unsupportedStock(String feature) {
        return err("UNSUPPORTED_ON_STOCK_SHIZUKU",
                feature + " requires Shizuku+ (af.shizuku.plus.api) with Enhanced API enabled.");
    }

    public static JSONObject serviceUnavailable(String serviceName) {
        return err("FEATURE_DISABLED_IN_SHIZUKU_PLUS",
                serviceName + " is unavailable. Enable Plus APIs / Unrestricted access / Experimental features in Shizuku+ Settings.");
    }

    public static boolean hasInvalidChars(String val) {
        return val != null && val.indexOf('\0') >= 0;
    }

    public static String reqStr(JSONObject payload, String key) {
        if (payload == null) return "";
        String s = payload.optString(key, "");
        return hasInvalidChars(s) ? "" : s.trim();
    }

    public static JSONArray toJsonArray(List<String> list) {
        JSONArray arr = new JSONArray();
        if (list != null) {
            for (String item : list) {
                if (item != null) arr.put(item);
            }
        }
        return arr;
    }

    public static JSONArray bundleListToJson(List<Bundle> list) {
        JSONArray arr = new JSONArray();
        if (list != null) {
            for (Bundle b : list) {
                if (b != null) arr.put(bundleToJson(b));
            }
        }
        return arr;
    }

    public static JSONObject bundleToJson(Bundle b) {
        JSONObject obj = new JSONObject();
        if (b == null) return obj;
        try {
            Set<String> keys = b.keySet();
            for (String key : keys) {
                Object val = b.get(key);
                obj.put(key, convertValue(val));
            }
        } catch (Throwable ignored) {
        }
        return obj;
    }

    private static Object convertValue(Object val) {
        if (val == null) return JSONObject.NULL;
        if (val instanceof Boolean || val instanceof Integer || val instanceof Long
                || val instanceof Float || val instanceof Double || val instanceof String) {
            return val;
        }
        if (val instanceof Bundle) {
            return bundleToJson((Bundle) val);
        }
        if (val instanceof List<?>) {
            JSONArray arr = new JSONArray();
            for (Object item : (List<?>) val) {
                arr.put(convertValue(item));
            }
            return arr;
        }
        if (val.getClass().isArray()) {
            JSONArray arr = new JSONArray();
            int len = Array.getLength(val);
            for (int i = 0; i < len; i++) {
                arr.put(convertValue(Array.get(val, i)));
            }
            return arr;
        }
        return String.valueOf(val);
    }

    public static Bundle jsonToBundle(JSONObject obj) {
        Bundle b = new Bundle();
        if (obj == null) return b;
        Iterator<String> it = obj.keys();
        while (it.hasNext()) {
            String key = it.next();
            Object v = obj.opt(key);
            if (v == null || v == JSONObject.NULL) {
                b.putString(key, null);
            } else if (v instanceof Boolean) {
                b.putBoolean(key, (Boolean) v);
            } else if (v instanceof Integer) {
                b.putInt(key, (Integer) v);
            } else if (v instanceof Long) {
                b.putLong(key, (Long) v);
            } else if (v instanceof Double) {
                b.putDouble(key, (Double) v);
            } else if (v instanceof JSONObject) {
                b.putBundle(key, jsonToBundle((JSONObject) v));
            } else {
                b.putString(key, String.valueOf(v));
            }
        }
        return b;
    }

    public static byte[] readPfdBytes(ParcelFileDescriptor pfd, int maxBytes) throws Exception {
        if (pfd == null) return null;
        int limit = maxBytes > 0 ? Math.min(maxBytes, MAX_READ_BYTES) : MAX_READ_BYTES;
        try (ParcelFileDescriptor autoClose = pfd;
             InputStream in = new ParcelFileDescriptor.AutoCloseInputStream(autoClose);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int total = 0;
            int n;
            while ((n = in.read(buf)) != -1) {
                int take = Math.min(n, limit - total);
                if (take > 0) {
                    baos.write(buf, 0, take);
                    total += take;
                }
                if (total >= limit) {
                    break;
                }
            }
            return baos.toByteArray();
        }
    }

    public static boolean savePfdToFile(ParcelFileDescriptor pfd, String outPath) throws Exception {
        if (pfd == null || outPath == null || outPath.isEmpty()) return false;
        File out = new File(outPath);
        File parent = out.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (ParcelFileDescriptor autoClose = pfd;
             InputStream in = new ParcelFileDescriptor.AutoCloseInputStream(autoClose);
             OutputStream fos = new FileOutputStream(out)) {
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) != -1) {
                fos.write(buf, 0, n);
            }
            fos.flush();
            return true;
        }
    }

    public static boolean writeBytesToPfd(ParcelFileDescriptor pfd, byte[] data) throws Exception {
        if (pfd == null || data == null) return false;
        try (ParcelFileDescriptor autoClose = pfd;
             OutputStream out = new ParcelFileDescriptor.AutoCloseOutputStream(autoClose)) {
            out.write(data);
            out.flush();
            return true;
        }
    }

    public static ParcelFileDescriptor pipeFromBytes(final byte[] data) throws Exception {
        final ParcelFileDescriptor[] pipe = ParcelFileDescriptor.createPipe();
        Thread t = new Thread(() -> {
            try (OutputStream out = new ParcelFileDescriptor.AutoCloseOutputStream(pipe[1])) {
                out.write(data);
                out.flush();
            } catch (Exception ignored) {
                IoUtil.closeQuietly(pipe[1]);
            }
        }, "PlusPipeWriter");
        t.setDaemon(true);
        t.start();
        return pipe[0];
    }

    public static ParcelFileDescriptor pipeFromFile(final File file) throws Exception {
        final ParcelFileDescriptor[] pipe = ParcelFileDescriptor.createPipe();
        Thread t = new Thread(() -> {
            try (InputStream in = new FileInputStream(file);
                 OutputStream out = new ParcelFileDescriptor.AutoCloseOutputStream(pipe[1])) {
                byte[] buf = new byte[16384];
                int n;
                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                }
                out.flush();
            } catch (Exception ignored) {
                IoUtil.closeQuietly(pipe[1]);
            }
        }, "PlusFilePipeWriter");
        t.setDaemon(true);
        t.start();
        return pipe[0];
    }

    public static JSONObject pfdReadResult(String action, ParcelFileDescriptor pfd, String outPath, boolean asBase64, int maxBytes) throws Exception {
        if (pfd == null) {
            return err("NOT_FOUND_OR_DENIED", "Stream returned null (missing file, blocked path, or disabled feature)");
        }
        if (outPath != null && !outPath.isEmpty()) {
            savePfdToFile(pfd, outPath);
            JSONObject r = ok(action);
            r.put("savedPath", outPath);
            r.put("size", new File(outPath).length());
            return r;
        }
        byte[] raw = readPfdBytes(pfd, maxBytes);
        JSONObject r = ok(action);
        r.put("size", raw != null ? raw.length : 0);
        if (asBase64) {
            r.put("base64", raw != null ? Base64.encodeToString(raw, Base64.NO_WRAP) : "");
        } else {
            r.put("text", raw != null ? new String(raw, StandardCharsets.UTF_8) : "");
        }
        return r;
    }

    public static JSONObject shellFallback(ShizukuPlusManager mgr, String action, String[] cmd, long timeoutMs) {
        ShizukuPlusManager.ShellResult res = mgr.runShellArgs(cmd, timeoutMs, false);
        JSONObject o = new JSONObject();
        try {
            o.put("ok", res.ok);
            o.put("action", action);
            o.put("fallback", true);
            o.put("transport", res.transport);
            o.put("exitCode", res.exitCode);
            o.put("output", res.stdout);
            if (!res.stderr.isEmpty()) o.put("error", res.stderr);
        } catch (Exception ignored) {
        }
        return o;
    }
}
