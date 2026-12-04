package com.agy.ssh;

import android.content.Context;
import android.content.SharedPreferences;

import com.agy.util.AtomicFileWriter;
import com.agy.util.IoUtil;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Persists SSH host (sshd) configuration and keeps SharedPreferences in sync
 * with $HOME/etc/ssh/config.json so UI, Gateway RPCs, and agy-ssh CLI share state.
 */
public final class SshPrefs {

    private static final String PREFS = "agy_prefs";
    private static final String KEY_ENABLED = "ssh_host_enabled";
    private static final String KEY_PORT = "ssh_host_port";
    private static final String KEY_BIND = "ssh_host_bind";
    private static final String KEY_PASSWORD_AUTH = "ssh_password_auth";
    private static final String KEY_PUBKEY_AUTH = "ssh_pubkey_auth";

    public static final int DEFAULT_PORT = 8022;
    public static final int MIN_PORT = 1024;
    public static final int MAX_PORT = 65535;
    public static final int RESERVED_PORT_START = 45157;
    public static final int RESERVED_PORT_END = 45161;

    private SshPrefs() {
    }

    public static boolean isReservedPort(int port) {
        return port >= RESERVED_PORT_START && port <= RESERVED_PORT_END;
    }

    public static int validatePort(int port) {
        if (port < MIN_PORT || port > MAX_PORT) {
            throw new IllegalArgumentException(
                    "SSH port must be between " + MIN_PORT + " and " + MAX_PORT + " (got " + port + ")");
        }
        if (isReservedPort(port)) {
            throw new IllegalArgumentException(
                    "SSH port " + port + " is reserved for Antigravity core services");
        }
        return port;
    }

    public static String normalizeBind(String bind) {
        String val = bind == null ? "" : bind.trim().toLowerCase();
        if ("all".equals(val) || "any".equals(val) || "0.0.0.0".equals(val)) {
            return "all";
        }
        if ("local".equals(val) || "loopback".equals(val) || "127.0.0.1".equals(val)) {
            return "local";
        }
        throw new IllegalArgumentException("Invalid SSH bind scope '" + bind + "' (expected 'all' or 'local')");
    }

    public static File getSshEtcDir(Context context) {
        return new File(context.getFilesDir(), "etc/ssh");
    }

    public static File getConfigFile(Context context) {
        return new File(getSshEtcDir(context), "config.json");
    }

    public static JSONObject readConfig(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        boolean enabled = prefs.getBoolean(KEY_ENABLED, true);
        int port = prefs.getInt(KEY_PORT, DEFAULT_PORT);
        String bind = prefs.getString(KEY_BIND, "all");
        boolean passwordAuth = prefs.getBoolean(KEY_PASSWORD_AUTH, true);
        boolean pubkeyAuth = prefs.getBoolean(KEY_PUBKEY_AUTH, true);

        JSONObject disk = readConfigFileOnly(getConfigFile(context));
        if (disk != null) {
            if (disk.has("enabled")) {
                enabled = disk.optBoolean("enabled", enabled);
            }
            if (disk.has("port")) {
                int diskPort = disk.optInt("port", port);
                try {
                    port = validatePort(diskPort);
                } catch (IllegalArgumentException ignored) {
                }
            }
            if (disk.has("bind")) {
                String diskBind = disk.optString("bind", bind);
                try {
                    bind = normalizeBind(diskBind);
                } catch (IllegalArgumentException ignored) {
                }
            }
            if (disk.has("password_auth")) {
                passwordAuth = disk.optBoolean("password_auth", passwordAuth);
            }
            if (disk.has("pubkey_auth")) {
                pubkeyAuth = disk.optBoolean("pubkey_auth", pubkeyAuth);
            }
        }

        JSONObject out = new JSONObject();
        try {
            out.put("enabled", enabled);
            out.put("port", port);
            out.put("bind", bind);
            out.put("password_auth", passwordAuth);
            out.put("pubkey_auth", pubkeyAuth);
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static boolean isEnabled(Context context) {
        return readConfig(context).optBoolean("enabled", true);
    }

    public static int getPort(Context context) {
        return readConfig(context).optInt("port", DEFAULT_PORT);
    }

    public static String getBind(Context context) {
        return readConfig(context).optString("bind", "all");
    }

    public static void saveConfig(Context context, JSONObject cfg) {
        boolean enabled = cfg.optBoolean("enabled", true);
        int port = validatePort(cfg.optInt("port", DEFAULT_PORT));
        String bind = normalizeBind(cfg.optString("bind", "all"));
        boolean passwordAuth = cfg.optBoolean("password_auth", true);
        boolean pubkeyAuth = cfg.optBoolean("pubkey_auth", true);

        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_ENABLED, enabled)
                .putInt(KEY_PORT, port)
                .putString(KEY_BIND, bind)
                .putBoolean(KEY_PASSWORD_AUTH, passwordAuth)
                .putBoolean(KEY_PUBKEY_AUTH, pubkeyAuth)
                .apply();

        syncConfigFile(context, enabled, port, bind, passwordAuth, pubkeyAuth);
    }

    public static void setEnabled(Context context, boolean enabled) {
        JSONObject cfg = readConfig(context);
        try {
            cfg.put("enabled", enabled);
        } catch (Throwable ignored) {
        }
        saveConfig(context, cfg);
    }

    private static void syncConfigFile(Context context, boolean enabled, int port, String bind,
                                       boolean passwordAuth, boolean pubkeyAuth) {
        try {
            File cfgFile = getConfigFile(context);
            File parent = cfgFile.getParentFile();
            if (parent != null && !parent.isDirectory()) {
                parent.mkdirs();
            }
            JSONObject obj = new JSONObject();
            obj.put("enabled", enabled);
            obj.put("port", port);
            obj.put("bind", bind);
            obj.put("password_auth", passwordAuth);
            obj.put("pubkey_auth", pubkeyAuth);
            AtomicFileWriter.writeText(cfgFile, obj.toString(2) + "\n");
        } catch (Throwable ignored) {
        }
    }

    private static JSONObject readConfigFileOnly(File cfgFile) {
        if (cfgFile != null && cfgFile.isFile()) {
            try (FileInputStream in = new FileInputStream(cfgFile)) {
                String raw = IoUtil.readAll(in, StandardCharsets.UTF_8.name());
                if (raw != null && !raw.trim().isEmpty()) {
                    return new JSONObject(raw);
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }
}
