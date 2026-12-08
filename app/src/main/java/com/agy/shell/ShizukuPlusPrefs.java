package com.agy.shell;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Persists user opt-in capability scopes for Shizuku+ API groups.
 * High-impact/mutating scopes default to disabled until explicitly granted in Settings.
 */
public final class ShizukuPlusPrefs {

    private static final String PREFS_NAME = "agy_shizuku_prefs";
    private static final String PREFIX = "scope_";

    public static final String SCOPE_SHELL_EXEC = "shell_exec";
    public static final String SCOPE_PACKAGE_PROCESS = "package_process";
    public static final String SCOPE_STORAGE_PROXY = "storage_proxy";
    public static final String SCOPE_AI_AUTOMATION = "ai_automation";
    public static final String SCOPE_DEVICE_WINDOW = "device_window";
    public static final String SCOPE_EXPERIMENTAL_PII = "experimental_pii";

    public static final List<String> VALID_SCOPES = Collections.unmodifiableList(Arrays.asList(
            SCOPE_SHELL_EXEC,
            SCOPE_PACKAGE_PROCESS,
            SCOPE_STORAGE_PROXY,
            SCOPE_AI_AUTOMATION,
            SCOPE_DEVICE_WINDOW,
            SCOPE_EXPERIMENTAL_PII
    ));

    private static final Map<String, Boolean> DEFAULTS;
    static {
        Map<String, Boolean> m = new LinkedHashMap<>();
        m.put(SCOPE_SHELL_EXEC, Boolean.TRUE);
        m.put(SCOPE_PACKAGE_PROCESS, Boolean.FALSE);
        m.put(SCOPE_STORAGE_PROXY, Boolean.FALSE);
        m.put(SCOPE_AI_AUTOMATION, Boolean.FALSE);
        m.put(SCOPE_DEVICE_WINDOW, Boolean.FALSE);
        m.put(SCOPE_EXPERIMENTAL_PII, Boolean.FALSE);
        DEFAULTS = Collections.unmodifiableMap(m);
    }

    private ShizukuPlusPrefs() {
    }

    public static boolean isValidScope(String scope) {
        return scope != null && DEFAULTS.containsKey(scope);
    }

    public static boolean isScopeEnabled(Context context, String scope) {
        if (context == null || !isValidScope(scope)) {
            return false;
        }
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        Boolean def = DEFAULTS.get(scope);
        return prefs.getBoolean(PREFIX + scope, def != null && def);
    }

    public static boolean setScopeEnabled(Context context, String scope, boolean enabled) {
        if (context == null || !isValidScope(scope)) {
            return false;
        }
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(PREFIX + scope, enabled)
                .apply();
        return true;
    }

    public static JSONObject toJson(Context context) {
        JSONObject obj = new JSONObject();
        for (String scope : VALID_SCOPES) {
            try {
                obj.put(scope, isScopeEnabled(context, scope));
            } catch (Exception ignored) {
            }
        }
        return obj;
    }

    public static void updateFromJson(Context context, JSONObject scopesJson) {
        if (context == null || scopesJson == null) {
            return;
        }
        SharedPreferences.Editor ed = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit();
        for (String scope : VALID_SCOPES) {
            if (scopesJson.has(scope)) {
                ed.putBoolean(PREFIX + scope, scopesJson.optBoolean(scope, false));
            }
        }
        ed.apply();
    }
}
