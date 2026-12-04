package com.agy.theme;

import android.content.Context;
import android.content.SharedPreferences;

/** Persists the user's theme mode. */
public final class ThemePrefs {

    private static final String PREFS = "agy_prefs";
    private static final String KEY_MODE = "theme_mode_v3";
    private static final String KEY_VARIANT = "theme_variant_v1";

    private ThemePrefs() {
    }

    public static int load(Context appContext) {
        return appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getInt(KEY_MODE, ThemeColors.MODE_SYSTEM);
    }

    public static void save(Context appContext, int mode) {
        appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putInt(KEY_MODE, mode).apply();
    }

    public static String loadVariant(Context appContext) {
        String v = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_VARIANT, "");
        return ThemeColors.THEME_HALLOWEEN.equalsIgnoreCase(v) ? ThemeColors.THEME_HALLOWEEN : "";
    }

    public static void saveVariant(Context appContext, String variant) {
        String norm = ThemeColors.THEME_HALLOWEEN.equalsIgnoreCase(variant) ? ThemeColors.THEME_HALLOWEEN : "";
        appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_VARIANT, norm).apply();
    }
}
