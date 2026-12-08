package com.agy.shell;

import android.content.Context;

import org.json.JSONObject;

/**
 * Rootless privileged shell access backed by ShizukuPlusManager (direct
 * Shizuku / Shizuku+ Binder IPC with bundled rish fallback).
 */
public final class ShizukuBridge {

    private final ShizukuPlusManager manager;

    public ShizukuBridge(Context context) {
        this.manager = ShizukuPlusManager.getInstance(context);
    }

    public ShizukuPlusManager getManager() {
        return manager;
    }

    public boolean isBinderConnected() {
        return manager.isBinderAlive();
    }

    public boolean isEnhancedApiSupported() {
        return manager.isEnhancedApiSupported();
    }

    public boolean isAvailable() {
        return (manager.isBinderAlive() && manager.isPermissionGranted()) || manager.isRishExecutable();
    }

    public JSONObject getStatusJson() {
        return manager.getStatusJson(false);
    }

    /** Runs `cmd` via Binder IPC (when attached & granted) or bundled rish fallback. */
    public String exec(String cmd) {
        ShizukuPlusManager.ShellResult res = manager.runShellCommand(cmd, 30000L, false);
        if (!res.ok) {
            if (!res.stderr.isEmpty()) {
                return res.stdout.isEmpty() ? ("error: " + res.stderr) : (res.stdout + "\n" + res.stderr);
            }
            return res.stdout.isEmpty() ? ("error: exited " + res.exitCode) : res.stdout;
        }
        return res.stdout;
    }
}
