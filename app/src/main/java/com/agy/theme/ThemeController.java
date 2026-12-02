package com.agy.theme;

import android.app.Activity;
import android.content.Context;

import com.agy.util.MainThreadPost;

/** Owns the persisted theme mode and resolved current context. */
public final class ThemeController {

    private final Context appContext;
    private Context currentContext;
    private int mode;
    private String variant;

    public ThemeController(Context context) {
        this.appContext = context.getApplicationContext();
        this.currentContext = context;
        this.mode = ThemePrefs.load(this.appContext);
        this.variant = ThemePrefs.loadVariant(this.appContext);
    }

    public void updateContext(Context context) {
        if (context != null) {
            this.currentContext = context;
        }
    }

    public int mode() {
        return mode;
    }

    public String variant() {
        return isHalloween() ? ThemeColors.THEME_HALLOWEEN : "";
    }

    public boolean isHalloween() {
        return ThemeColors.THEME_HALLOWEEN.equals(variant) && isDark();
    }

    public void setMode(int newMode) {
        if (newMode < ThemeColors.MODE_SYSTEM || newMode > ThemeColors.MODE_LIGHT) {
            return;
        }
        this.mode = newMode;
        ThemePrefs.save(appContext, newMode);
    }

    public void setVariant(String newVariant) {
        String norm = ThemeColors.THEME_HALLOWEEN.equalsIgnoreCase(newVariant)
                ? ThemeColors.THEME_HALLOWEEN : "";
        if (norm.equals(this.variant)) {
            return;
        }
        this.variant = norm;
        ThemePrefs.saveVariant(appContext, norm);
        applyWindowColors();
    }

    private void applyWindowColors() {
        final boolean dark = isDark();
        LauncherIconSwitcher.scheduleSwitch(dark);
        final Activity activity = currentContext instanceof Activity
                ? (Activity) currentContext : null;
        if (activity != null) {
            final int bg = getBackgroundColor();
            MainThreadPost.post(new Runnable() {
                @Override
                public void run() {
                    ActivityPainter.apply(activity, dark, bg);
                }
            });
        }
    }

    /**
     * Persist and apply an explicit "light"/"dark"/"halloween" choice (from the Web UI).
     * Returns false for any other value. Also keeps the launcher in sync.
     */
    public boolean setTheme(String theme) {
        if (ThemeColors.THEME_HALLOWEEN.equalsIgnoreCase(theme)) {
            setMode(ThemeColors.MODE_DARK);
            this.variant = ThemeColors.THEME_HALLOWEEN;
            ThemePrefs.saveVariant(appContext, this.variant);
        } else if (ThemeColors.THEME_LIGHT.equalsIgnoreCase(theme)) {
            setMode(ThemeColors.MODE_LIGHT);
            this.variant = "";
            ThemePrefs.saveVariant(appContext, "");
        } else if (ThemeColors.THEME_DARK.equalsIgnoreCase(theme)) {
            setMode(ThemeColors.MODE_DARK);
        } else if ("system".equalsIgnoreCase(theme) || "default".equalsIgnoreCase(theme)) {
            setMode(ThemeColors.MODE_SYSTEM);
        } else {
            return false;
        }
        // The bridge calls this on a WebView thread; window/bars must change on
        // the main thread. Apply right away so status/nav bars and the window
        // background track the Web UI without waiting for a resume.
        applyWindowColors();
        return true;
    }

    /**
     * User explicitly selected a theme mode in Settings.
     * Updates theme and schedules the launcher icon update without abruptly closing the app.
     */
    public boolean setThemeByUser(String theme) {
        boolean changed = setTheme(theme);
        LauncherIconSwitcher.scheduleSwitch(isDark());
        return changed;
    }

    /** Called when the Web UI paints a visual theme, without altering user mode preference. */
    public void onVisualThemeChanged(final String visual) {
        if (ThemeColors.THEME_HALLOWEEN.equalsIgnoreCase(visual)) {
            setMode(ThemeColors.MODE_DARK);
            this.variant = ThemeColors.THEME_HALLOWEEN;
            ThemePrefs.saveVariant(appContext, this.variant);
            applyWindowColors();
            return;
        }
        final boolean dark = "dark".equalsIgnoreCase(visual);
        setMode(dark ? ThemeColors.MODE_DARK : ThemeColors.MODE_LIGHT);
        if (!dark && !this.variant.isEmpty()) {
            this.variant = "";
            ThemePrefs.saveVariant(appContext, "");
        }
        applyWindowColors();
    }

    /** Effective theme as a "light"/"dark" string (system mode is resolved). */
    public String getTheme() {
        return isDark() ? ThemeColors.THEME_DARK : ThemeColors.THEME_LIGHT;
    }

    public boolean isDark() {
        return isDark(currentContext != null ? currentContext : appContext);
    }

    public boolean isDark(Context context) {
        Context ctx = context != null ? context
                : (currentContext != null ? currentContext : appContext);
        return ThemeResolver.isDark(mode, ctx);
    }

    public int getBackgroundColor() {
        if (!isDark()) {
            return ThemeColors.COLOR_LIGHT;
        }
        return isHalloween() ? ThemeColors.COLOR_HALLOWEEN : ThemeColors.COLOR_DARK;
    }

    public String getBackgroundHex() {
        if (!isDark()) {
            return ThemeColors.BG_LIGHT_HEX;
        }
        return isHalloween() ? ThemeColors.BG_HALLOWEEN_HEX : ThemeColors.BG_DARK_HEX;
    }

    public String getForegroundHex() {
        if (!isDark()) {
            return ThemeColors.FG_LIGHT_HEX;
        }
        return isHalloween() ? ThemeColors.FG_HALLOWEEN_HEX : ThemeColors.FG_DARK_HEX;
    }

    public boolean isLauncherDark() {
        return isDark();
    }

    public void applyLauncherIcon() {
        LauncherIconSwitcher.apply(currentContext != null ? currentContext : appContext, isLauncherDark());
    }
}
