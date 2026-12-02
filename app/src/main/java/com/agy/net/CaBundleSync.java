package com.agy.net;

import android.content.Context;
import android.util.Base64;
import android.util.Log;

import com.agy.install.EnvPaths;
import com.agy.util.AtomicFileWriter;
import com.agy.util.IoUtil;
import com.agy.util.Sha256;

import java.io.File;
import java.io.FileInputStream;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

/**
 * Materializes a unified, sandbox-readable PEM CA bundle at {@code $HOME/etc/tls/cert.pem}
 * by combining the bundled Mozilla root store with any user-installed Android trust
 * anchors from {@code AndroidCAStore} ({@code user:*}) when present.
 */
public final class CaBundleSync {

    private static final String TAG = "CaBundleSync";
    private static final String BEGIN_CERT = "-----BEGIN CERTIFICATE-----\n";
    private static final String END_CERT = "\n-----END CERTIFICATE-----\n";

    public static final class SyncResult {
        public final File bundleFile;
        public final File userExtraFile;
        public final int userCaCount;

        SyncResult(File bundleFile, File userExtraFile, int userCaCount) {
            this.bundleFile = bundleFile;
            this.userExtraFile = userExtraFile;
            this.userCaCount = userCaCount;
        }
    }

    private CaBundleSync() {
    }

    public static File defaultBundleFile(Context context) {
        return new File(context.getFilesDir(), "etc/tls/cert.pem");
    }

    public static File userExtraFile(Context context) {
        return new File(context.getFilesDir(), "etc/tls/user-cas.pem");
    }

    /**
     * Resolves the best readable CA bundle path avoiding sandbox-restricted {@code runtime/}
     * whenever the synced or prefix bundle exists.
     */
    public static File resolveReadableCaFile(Context context, File fallbackRuntimeCert) {
        File homeBundle = defaultBundleFile(context);
        if (homeBundle.isFile() && homeBundle.length() > 0) {
            return homeBundle;
        }
        File prefixBundle = new File(EnvPaths.prefix(context), "etc/tls/cert.pem");
        if (prefixBundle.isFile() && prefixBundle.length() > 0) {
            return prefixBundle;
        }
        return fallbackRuntimeCert;
    }

    public static synchronized SyncResult sync(Context appContext) {
        File homeCert = defaultBundleFile(appContext);
        File userExtra = userExtraFile(appContext);
        File tlsDir = homeCert.getParentFile();
        if (tlsDir != null && !tlsDir.exists() && !tlsDir.mkdirs()) {
            Log.w(TAG, "cannot create " + tlsDir);
            return new SyncResult(null, null, 0);
        }

        String basePem = readBasePem(appContext);
        List<String> userPems = loadAndroidUserCAs();

        StringBuilder extraSb = new StringBuilder();
        for (String pem : userPems) {
            extraSb.append(pem);
        }
        String extraContent = extraSb.toString();

        if (userPems.isEmpty()) {
            if (userExtra.exists()) {
                IoUtil.deleteQuietly(userExtra);
            }
        } else {
            writeIfDifferent(userExtra, extraContent);
        }

        StringBuilder combined = new StringBuilder(basePem.length() + extraContent.length() + 128);
        if (!basePem.isEmpty()) {
            combined.append(basePem);
            if (!basePem.endsWith("\n")) {
                combined.append('\n');
            }
        }
        if (!extraContent.isEmpty()) {
            combined.append("\n# Android User Trusted Credentials\n").append(extraContent);
        }

        String combinedStr = combined.toString();
        if (!combinedStr.isEmpty()) {
            writeIfDifferent(homeCert, combinedStr);
        }
        return new SyncResult(
                homeCert.isFile() ? homeCert : null,
                userExtra.isFile() ? userExtra : null,
                userPems.size());
    }

    private static String readBasePem(Context context) {
        File[] candidates = new File[]{
                new File(EnvPaths.prefix(context), "etc/tls/cert.pem"),
                new File(context.getFilesDir(), "runtime/certs/ca-certificates.crt")
        };
        for (File candidate : candidates) {
            if (candidate.isFile() && candidate.length() > 0) {
                try (FileInputStream in = new FileInputStream(candidate)) {
                    String content = IoUtil.readAll(in, "UTF-8");
                    if (content != null && !content.isEmpty()) {
                        return content;
                    }
                } catch (Exception e) {
                    Log.w(TAG, "failed reading base CA bundle " + candidate + ": " + e.getMessage());
                }
            }
        }
        return "";
    }

    private static List<String> loadAndroidUserCAs() {
        List<String> pems = new ArrayList<>();
        try {
            KeyStore ks = KeyStore.getInstance("AndroidCAStore");
            ks.load(null, null);
            List<String> aliases = new ArrayList<>();
            Enumeration<String> en = ks.aliases();
            while (en.hasMoreElements()) {
                String alias = en.nextElement();
                if (alias != null && alias.startsWith("user:")) {
                    aliases.add(alias);
                }
            }
            Collections.sort(aliases);
            for (String alias : aliases) {
                Certificate cert = ks.getCertificate(alias);
                if (cert instanceof X509Certificate) {
                    String b64 = Base64.encodeToString(cert.getEncoded(), Base64.NO_WRAP);
                    StringBuilder pem = new StringBuilder(b64.length() + 96);
                    pem.append(BEGIN_CERT);
                    for (int i = 0; i < b64.length(); i += 64) {
                        if (i > 0) {
                            pem.append('\n');
                        }
                        pem.append(b64, i, Math.min(i + 64, b64.length()));
                    }
                    pem.append(END_CERT);
                    pems.add(pem.toString());
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "AndroidCAStore inspection skipped: " + t.getMessage());
        }
        return pems;
    }

    private static void writeIfDifferent(File target, String content) {
        if (target.isFile()) {
            try {
                byte[] desired = content.getBytes("UTF-8");
                if (target.length() == desired.length) {
                    String existingHash = Sha256.of(target);
                    String desiredHash = Sha256.of(new java.io.ByteArrayInputStream(desired));
                    if (existingHash != null && existingHash.equals(desiredHash)) {
                        ensureWorldReadable(target);
                        return;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        AtomicFileWriter.writeText(target, content);
        ensureWorldReadable(target);
    }

    private static void ensureWorldReadable(File f) {
        File parent = f.getParentFile();
        if (parent != null) {
            parent.setExecutable(true, false);
            parent.setReadable(true, false);
        }
        f.setReadable(true, false);
    }
}
