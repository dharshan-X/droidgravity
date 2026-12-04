package com.agy.ui.webview;

import android.content.Context;

import com.agy.util.AtomicFileWriter;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;

/** Persists sandbox preferences and syncs $HOME/.gemini/antigravity-app/sandbox.json. */
public final class SandboxPrefs {

    private static final String PREFS = "agy_prefs";
    private static final String KEY_STRICT_PROOT = "strict_proot_sandbox";

    private SandboxPrefs() {
    }

    public static boolean isStrictProot(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(KEY_STRICT_PROOT, false);
    }

    public static void setStrictProot(Context context, boolean enabled) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_STRICT_PROOT, enabled).apply();
        syncConfigFile(context, enabled);
    }

    public static File getConfigFile(Context context) {
        return new File(context.getFilesDir(), ".gemini/antigravity-app/sandbox.json");
    }

    public static void syncConfigFile(Context context, boolean strictProot) {
        try {
            File cfgFile = getConfigFile(context);
            File parent = cfgFile.getParentFile();
            if (parent != null && !parent.isDirectory()) {
                parent.mkdirs();
            }
            JSONObject obj = readConfigJson(cfgFile);
            obj.put("strict_proot", strictProot);
            if (!obj.has("allow_network")) {
                obj.put("allow_network", true);
            }
            AtomicFileWriter.writeText(cfgFile, obj.toString(2) + "\n");
        } catch (Throwable ignored) {
        }
    }

    public static JSONObject readConfigJson(File cfgFile) {
        if (cfgFile != null && cfgFile.isFile()) {
            try (FileInputStream in = new FileInputStream(cfgFile)) {
                String raw = com.agy.util.IoUtil.readAll(in, StandardCharsets.UTF_8.name());
                if (raw != null && !raw.trim().isEmpty()) {
                    return new JSONObject(raw);
                }
            } catch (Throwable ignored) {
            }
        }
        return new JSONObject();
    }
}
