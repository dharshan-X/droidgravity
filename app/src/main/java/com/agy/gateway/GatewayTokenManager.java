package com.agy.gateway;

import android.content.Context;
import android.system.Os;
import android.util.Log;

import com.agy.util.AtomicFileWriter;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

/**
 * Generates and validates the per-launch Gateway elevation secret stored under
 * $HOME/.config/agy/gateway.token (0600). libagy_sandbox.so blocks reads inside
 * ~/.config when AGY_SANDBOX_ACTIVE=1, preventing sandboxed commands from
 * reading or forging elevated Shizuku+ API calls.
 */
public final class GatewayTokenManager {

    private static final String TAG = "GatewayToken";
    public static final String HEADER_TOKEN = "X-Agy-Gateway-Token";
    private static volatile GatewayTokenManager instance;

    private final File tokenFile;
    private final String token;

    private GatewayTokenManager(Context context) {
        File cfgDir = new File(context.getApplicationContext().getFilesDir(), ".config/agy");
        this.tokenFile = new File(cfgDir, "gateway.token");
        this.token = generateHexToken(32);
        persistToken();
    }

    public static synchronized GatewayTokenManager getInstance(Context context) {
        if (instance == null) {
            instance = new GatewayTokenManager(context);
        }
        return instance;
    }

    private static String generateHexToken(int numBytes) {
        byte[] raw = new byte[numBytes];
        new SecureRandom().nextBytes(raw);
        StringBuilder sb = new StringBuilder(numBytes * 2);
        for (byte b : raw) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }

    private void persistToken() {
        try {
            File parent = tokenFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            AtomicFileWriter.writeText(tokenFile, token + "\n");
            try {
                Os.chmod(tokenFile.getAbsolutePath(), 0600);
            } catch (Throwable ignored) {
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed to persist gateway token: " + t.getMessage());
        }
    }

    public String getTokenFilePath() {
        return tokenFile.getAbsolutePath();
    }

    /** Package-private/internal verification helper. */
    public boolean isValid(String candidate) {
        if (candidate == null || candidate.isEmpty() || token == null || token.isEmpty()) {
            return false;
        }
        byte[] expected = token.getBytes(StandardCharsets.UTF_8);
        byte[] actual = candidate.trim().getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expected, actual);
    }

    /** Helper for host-internal code reading persisted token when needed. */
    public static String readTokenFromDisk(Context context) {
        if (context == null) return "";
        File f = new File(context.getApplicationContext().getFilesDir(), ".config/agy/gateway.token");
        if (!f.isFile()) return "";
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line = br.readLine();
            return line != null ? line.trim() : "";
        } catch (Exception e) {
            return "";
        }
    }
}
