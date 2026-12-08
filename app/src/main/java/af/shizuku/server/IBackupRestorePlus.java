/*
 * This file is auto-generated.  DO NOT MODIFY.
 * Using: aidl --lang=java -p/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/framework_types.aidl -I/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl -o/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/aidl_out /data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl/af/shizuku/server/IBackupRestorePlus.aidl
 *
 * DO NOT CHECK THIS FILE INTO A CODE TREE (e.g. git, etc..).
 * ALWAYS GENERATE THIS FILE FROM UPDATED AIDL COMPILER
 * AS A BUILD INTERMEDIATE ONLY. THIS IS NOT SOURCE CODE.
 */
package af.shizuku.server;
/**
 * Backup and restore operations accessible from uid 2000 (ADB/shell).
 * 
 * This interface bridges the gap between root-dependent backup apps (Swift Backup,
 * Neo Backup, Titanium Backup) and Shizuku's shell-level privilege. It covers every
 * backup/restore primitive that uid 2000 can perform without root:
 * 
 *   - APK streaming (shell can read /data/app/)
 *   - ADB backup/restore via 'bu backup' / 'bu restore' (Android ≤ 11)
 *   - External storage data (/sdcard/Android/data/<pkg>/) — shell has full access
 *   - BackupManager control via 'bmgr' (shell can call it)
 *   - Settings dump/restore via 'settings list' / 'settings put'
 *   - Package inventory and permission state
 *   - Install APKs from a client-supplied stream (pm install-create/write/commit)
 */
public interface IBackupRestorePlus extends android.os.IInterface
{
  /** Default implementation for IBackupRestorePlus. */
  public static class Default implements af.shizuku.server.IBackupRestorePlus
  {
    // ── Package Inventory ─────────────────────────────────────────────────────
    /**
     * List installed packages with backup-relevant metadata.
     * Bundle keys per entry: packageName, versionName, versionCode, isSystem,
     * isDebuggable, allowBackup, dataDir, sourceDir, splitSourceDirs (String[]),
     * uid, targetSdk.
     * If includeSystem is false, only user-installed apps are returned.
     */
    @Override public java.util.List<android.os.Bundle> listInstalledPackages(boolean includeSystem) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Return all APK paths for a package: base APK + all split APKs.
     * Paths are in /data/app/ which shell can read on stock AOSP.
     * Returns an empty list if the package is not installed.
     */
    @Override public java.util.List<java.lang.String> getApkPaths(java.lang.String packageName) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Stream the base APK as a PFD. Equivalent to opening the sourceDir path
     * returned by getApkPaths(), but avoids an extra round-trip.
     */
    @Override public android.os.ParcelFileDescriptor streamApk(java.lang.String packageName) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Return the approximate data size for a package in bytes, sourced from
     * 'dumpsys diskstats'. Avoids needing direct /data/data/ access.
     * Bundle keys: codeBytes, dataBytes, cacheBytes.
     * Returns an empty Bundle if the package is not found in diskstats output.
     */
    @Override public android.os.Bundle getAppDataSize(java.lang.String packageName) throws android.os.RemoteException
    {
      return null;
    }
    // ── Pre-backup / Pre-restore Utilities ───────────────────────────────────
    /**
     * Force-stop an app before backup to ensure all open database transactions
     * are committed and files are flushed to disk.
     * Uses 'am force-stop'. Shell has FORCE_STOP_PACKAGES.
     */
    @Override public boolean forceStop(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Clear all app data (equivalent to Settings → App → Clear Data).
     * Uses 'pm clear'. Necessary before restoring app data to a clean state.
     * Returns false if the operation is denied or the package does not exist.
     */
    @Override public boolean clearAppData(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    // ── ADB Backup / Restore (Android ≤ 11) ──────────────────────────────────
    /**
     * Stream an ADB backup for the given package via 'bu backup'.
     * The output is a raw ADB backup stream: "ANDROID BACKUP" header + gzip'd tar.
     * Parse with the Android Backup Extractor (ABE) or abe.jar.
     * 
     * includeApk: pass true to include the APK in the backup stream.
     * includeShared: pass true to include shared storage data.
     * 
     * On Android ≤ 11: works for any app with allowBackup=true.
     * On Android 12+: returns null (permission gate was tightened for uid 2000).
     */
    @Override public android.os.ParcelFileDescriptor backupAppData(java.lang.String packageName, boolean includeApk, boolean includeShared) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Feed an ADB backup stream to 'bu restore' via stdin.
     * The PFD must contain a valid ADB backup stream previously produced by backupAppData()
     * or 'adb backup'. Uses 'bu restore' which bypasses normal BACKUP permission for uid 2000.
     * 
     * On Android ≤ 11: works without BACKUP permission.
     * On Android 12+: returns false.
     * Returns true if bu restore exits 0.
     */
    @Override public boolean restoreAppData(android.os.ParcelFileDescriptor backupStream) throws android.os.RemoteException
    {
      return false;
    }
    // ── External Storage Backup / Restore ─────────────────────────────────────
    /**
     * Stream a gzip-compressed tar archive of /sdcard/Android/data/<pkg>/.
     * Shell has unrestricted read access to external storage on all Android versions.
     * Returns null if the directory does not exist.
     */
    @Override public android.os.ParcelFileDescriptor backupExternalData(java.lang.String packageName) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Extract a gzip-compressed tar stream into /sdcard/Android/data/<pkg>/.
     * The directory is created if it doesn't exist.
     * The PFD must contain a tar.gz produced by backupExternalData() or equivalent.
     * Returns false if extraction fails.
     */
    @Override public boolean restoreExternalData(java.lang.String packageName, android.os.ParcelFileDescriptor tarStream) throws android.os.RemoteException
    {
      return false;
    }
    // ── Streaming APK Install ─────────────────────────────────────────────────
    /**
     * Create a PackageInstaller session for a streaming APK install.
     * Uses 'pm install-create -g --multi-package'.
     * Returns the numeric session ID, or -1 on failure.
     * Shell has INSTALL_PACKAGES (install-time grant).
     */
    @Override public int createInstallSession(java.lang.String packageName) throws android.os.RemoteException
    {
      return 0;
    }
    /**
     * Write APK bytes from a PFD into an open install session.
     * Uses 'pm install-write <session-id> base.apk -'.
     * splitName: "base" for the base APK, or the split name for split APKs.
     * Returns false if the write fails.
     */
    @Override public boolean writeApkToSession(int sessionId, java.lang.String splitName, android.os.ParcelFileDescriptor apkData) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Commit an install session, completing the installation.
     * Uses 'pm install-commit <session-id>'.
     * Returns true if pm exits 0 (installation succeeded).
     */
    @Override public boolean commitInstallSession(int sessionId) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Abandon (cancel) an install session.
     * Uses 'pm install-abandon <session-id>'.
     */
    @Override public void abandonInstallSession(int sessionId) throws android.os.RemoteException
    {
    }
    // ── Permission State ──────────────────────────────────────────────────────
    /**
     * Return the full permission state for a package.
     * Bundle keys per entry: name (String), granted (boolean).
     * Only runtime permissions are included (not install-time).
     * Useful for preserving permission state across reinstall.
     */
    @Override public java.util.List<android.os.Bundle> getPermissionState(java.lang.String packageName) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Re-grant a set of runtime permissions to a package after restore.
     * Only entries with granted=true are processed; others are skipped.
     * Uses 'pm grant' for each permission.
     * Returns the count of permissions successfully granted.
     */
    @Override public int restorePermissions(java.lang.String packageName, java.util.List<android.os.Bundle> permissions) throws android.os.RemoteException
    {
      return 0;
    }
    // ── BackupManager (bmgr) ──────────────────────────────────────────────────
    /**
     * Return true if the Android BackupManager is enabled.
     * Parses output of 'bmgr enabled'.
     */
    @Override public boolean isBackupEnabled() throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Request a BackupManager backup for the given package.
     * Uses 'bmgr backup <pkg>'. This schedules a backup via the active transport
     * (Google account backup, local transport, etc.).
     * Returns false if bmgr is not available or the request fails.
     */
    @Override public boolean requestBmgrBackup(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * List available backup sets from the active BackupManager transport.
     * Uses 'bmgr list sets'.
     * Bundle keys per entry: token (String), name (String).
     * Returns an empty list if no sets are available or bmgr is disabled.
     */
    @Override public java.util.List<android.os.Bundle> listBmgrBackupSets() throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Return the active BackupManager transport name.
     * Parses 'bmgr list transports'.
     */
    @Override public java.lang.String getActiveBackupTransport() throws android.os.RemoteException
    {
      return null;
    }
    // ── Settings Backup / Restore ─────────────────────────────────────────────
    /**
     * Dump all key=value pairs from a settings namespace.
     * namespace: "global", "secure", or "system".
     * Uses 'settings list <namespace>'. Shell has WRITE_SECURE_SETTINGS for restore.
     * Returns a Bundle where each key is a setting name and value is the setting value.
     */
    @Override public android.os.Bundle dumpSettings(java.lang.String namespace) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Restore a settings namespace from key=value pairs.
     * Uses 'settings put <namespace> <key> <value>' for each entry.
     * Shell has WRITE_SECURE_SETTINGS (install-time grant) for secure/global namespaces.
     * Returns the count of settings successfully restored.
     */
    @Override public int restoreSettings(java.lang.String namespace, android.os.Bundle settings) throws android.os.RemoteException
    {
      return 0;
    }
    // ── OBB Data Backup / Restore ─────────────────────────────────────────────
    /**
     * Stream a gzip-compressed tar of /sdcard/Android/obb/<pkg>/.
     * Required for games that store large expansion files in OBB directories.
     * Shell has unrestricted access to external storage.
     * Returns null if the OBB directory does not exist.
     */
    @Override public android.os.ParcelFileDescriptor backupObbData(java.lang.String packageName) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Extract a gzip-compressed tar into /sdcard/Android/obb/<pkg>/.
     * The directory is created if it doesn't exist.
     * Returns false if extraction fails.
     */
    @Override public boolean restoreObbData(java.lang.String packageName, android.os.ParcelFileDescriptor tarStream) throws android.os.RemoteException
    {
      return false;
    }
    // ── Detailed Package Metadata ─────────────────────────────────────────────
    /**
     * Return detailed metadata for a single package from 'pm dump <pkg>'.
     * Bundle keys: versionName (String), versionCode (long), targetSdk (int),
     * minSdk (int), uid (int), dataDir (String), nativeLibDir (String),
     * isSystem (boolean), isDebuggable (boolean), allowBackup (boolean),
     * firstInstallTime (String), lastUpdateTime (String).
     * Returns an empty Bundle if the package is not installed.
     */
    @Override public android.os.Bundle getPackageMetadata(java.lang.String packageName) throws android.os.RemoteException
    {
      return null;
    }
    // ── Split APK Streaming ───────────────────────────────────────────────────
    /**
     * List all APK files for a package: base APK + all config splits.
     * Bundle keys per entry: fileName (String), path (String), size (long).
     * Use fileName with streamApkSplit() to stream each APK individually.
     * This enables full split APK backup for cross-device restore.
     */
    @Override public java.util.List<android.os.Bundle> listApkSplits(java.lang.String packageName) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Stream a specific APK by file name (e.g. "base.apk",
     * "split_config.arm64_v8a.apk"). The fileName must be one of the names
     * returned by listApkSplits() for this package — arbitrary paths are rejected.
     * Returns null if the APK is not found or fileName is not valid for this package.
     */
    @Override public android.os.ParcelFileDescriptor streamApkSplit(java.lang.String packageName, java.lang.String fileName) throws android.os.RemoteException
    {
      return null;
    }
    // ── App Freeze / Unfreeze ─────────────────────────────────────────────────
    /**
     * Freeze an app by disabling it for the current user ('pm disable-user <pkg>').
     * Frozen apps do not run, do not receive broadcasts, and are hidden from the launcher.
     * Shell has CHANGE_COMPONENT_ENABLED_STATE. Does not delete any data.
     * Returns false if the package does not exist or the call fails.
     */
    @Override public boolean freezeApp(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Unfreeze (re-enable) a previously frozen app ('pm enable <pkg>').
     * Returns false if the package does not exist or the call fails.
     */
    @Override public boolean unfreezeApp(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Return true if the package is currently disabled/frozen for the current user.
     * Parses 'pm dump <pkg>' for the enabled state field.
     */
    @Override public boolean isAppFrozen(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    // ── SMS Restore ───────────────────────────────────────────────────────────
    /**
     * Insert SMS messages into the system Telephony database via the content provider.
     * Shell has WRITE_SMS (uid 2000 can write to content://sms directly).
     * 
     * Each Bundle in the list must contain:
     *   address (String)  — phone number
     *   body    (String)  — message text
     *   date    (long)    — timestamp in milliseconds since epoch
     *   type    (int)     — 1=inbox, 2=sent, 3=draft, 5=failed, 6=queued
     *   read    (int)     — 0=unread, 1=read
     * 
     * Returns the count of messages successfully inserted.
     */
    @Override public int insertSmsMessages(java.util.List<android.os.Bundle> messages) throws android.os.RemoteException
    {
      return 0;
    }
    // ── Permission Management ─────────────────────────────────────────────────
    /**
     * Revoke a single runtime permission from a package.
     * Uses 'pm revoke <pkg> <permission>'. Companion to restorePermissions().
     * Returns false if revoke fails (e.g. permission not granted or not revocable).
     */
    @Override public boolean revokeRuntimePermission(java.lang.String packageName, java.lang.String permission) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Grant a single runtime permission to a package.
     * Uses 'pm grant <pkg> <permission>'. Finer-grained than restorePermissions().
     * Returns false if grant fails.
     */
    @Override public boolean grantRuntimePermission(java.lang.String packageName, java.lang.String permission) throws android.os.RemoteException
    {
      return false;
    }
    @Override
    public android.os.IBinder asBinder() {
      return null;
    }
  }
  /** Local-side IPC implementation stub class. */
  public static abstract class Stub extends android.os.Binder implements af.shizuku.server.IBackupRestorePlus
  {
    /** Construct the stub and attach it to the interface. */
    @SuppressWarnings("this-escape")
    public Stub()
    {
      this.attachInterface(this, DESCRIPTOR);
    }
    /**
     * Cast an IBinder object into an af.shizuku.server.IBackupRestorePlus interface,
     * generating a proxy if needed.
     */
    public static af.shizuku.server.IBackupRestorePlus asInterface(android.os.IBinder obj)
    {
      if ((obj==null)) {
        return null;
      }
      android.os.IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
      if (((iin!=null)&&(iin instanceof af.shizuku.server.IBackupRestorePlus))) {
        return ((af.shizuku.server.IBackupRestorePlus)iin);
      }
      return new af.shizuku.server.IBackupRestorePlus.Stub.Proxy(obj);
    }
    @Override public android.os.IBinder asBinder()
    {
      return this;
    }
    @Override public boolean onTransact(int code, android.os.Parcel data, android.os.Parcel reply, int flags) throws android.os.RemoteException
    {
      java.lang.String descriptor = DESCRIPTOR;
      if (code >= android.os.IBinder.FIRST_CALL_TRANSACTION && code <= android.os.IBinder.LAST_CALL_TRANSACTION) {
        data.enforceInterface(descriptor);
      }
      if (code == INTERFACE_TRANSACTION) {
        reply.writeString(descriptor);
        return true;
      }
      switch (code)
      {
        case TRANSACTION_listInstalledPackages:
        {
          boolean _arg0;
          _arg0 = (0!=data.readInt());
          java.util.List<android.os.Bundle> _result = this.listInstalledPackages(_arg0);
          reply.writeNoException();
          _Parcel.writeTypedList(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_getApkPaths:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.util.List<java.lang.String> _result = this.getApkPaths(_arg0);
          reply.writeNoException();
          reply.writeStringList(_result);
          break;
        }
        case TRANSACTION_streamApk:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          android.os.ParcelFileDescriptor _result = this.streamApk(_arg0);
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_getAppDataSize:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          android.os.Bundle _result = this.getAppDataSize(_arg0);
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_forceStop:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.forceStop(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_clearAppData:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.clearAppData(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_backupAppData:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _arg1;
          _arg1 = (0!=data.readInt());
          boolean _arg2;
          _arg2 = (0!=data.readInt());
          android.os.ParcelFileDescriptor _result = this.backupAppData(_arg0, _arg1, _arg2);
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_restoreAppData:
        {
          android.os.ParcelFileDescriptor _arg0;
          _arg0 = _Parcel.readTypedObject(data, android.os.ParcelFileDescriptor.CREATOR);
          boolean _result = this.restoreAppData(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_backupExternalData:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          android.os.ParcelFileDescriptor _result = this.backupExternalData(_arg0);
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_restoreExternalData:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          android.os.ParcelFileDescriptor _arg1;
          _arg1 = _Parcel.readTypedObject(data, android.os.ParcelFileDescriptor.CREATOR);
          boolean _result = this.restoreExternalData(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_createInstallSession:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          int _result = this.createInstallSession(_arg0);
          reply.writeNoException();
          reply.writeInt(_result);
          break;
        }
        case TRANSACTION_writeApkToSession:
        {
          int _arg0;
          _arg0 = data.readInt();
          java.lang.String _arg1;
          _arg1 = data.readString();
          android.os.ParcelFileDescriptor _arg2;
          _arg2 = _Parcel.readTypedObject(data, android.os.ParcelFileDescriptor.CREATOR);
          boolean _result = this.writeApkToSession(_arg0, _arg1, _arg2);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_commitInstallSession:
        {
          int _arg0;
          _arg0 = data.readInt();
          boolean _result = this.commitInstallSession(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_abandonInstallSession:
        {
          int _arg0;
          _arg0 = data.readInt();
          this.abandonInstallSession(_arg0);
          reply.writeNoException();
          break;
        }
        case TRANSACTION_getPermissionState:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.util.List<android.os.Bundle> _result = this.getPermissionState(_arg0);
          reply.writeNoException();
          _Parcel.writeTypedList(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_restorePermissions:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.util.List<android.os.Bundle> _arg1;
          _arg1 = data.createTypedArrayList(android.os.Bundle.CREATOR);
          int _result = this.restorePermissions(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(_result);
          break;
        }
        case TRANSACTION_isBackupEnabled:
        {
          boolean _result = this.isBackupEnabled();
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_requestBmgrBackup:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.requestBmgrBackup(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_listBmgrBackupSets:
        {
          java.util.List<android.os.Bundle> _result = this.listBmgrBackupSets();
          reply.writeNoException();
          _Parcel.writeTypedList(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_getActiveBackupTransport:
        {
          java.lang.String _result = this.getActiveBackupTransport();
          reply.writeNoException();
          reply.writeString(_result);
          break;
        }
        case TRANSACTION_dumpSettings:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          android.os.Bundle _result = this.dumpSettings(_arg0);
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_restoreSettings:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          android.os.Bundle _arg1;
          _arg1 = _Parcel.readTypedObject(data, android.os.Bundle.CREATOR);
          int _result = this.restoreSettings(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(_result);
          break;
        }
        case TRANSACTION_backupObbData:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          android.os.ParcelFileDescriptor _result = this.backupObbData(_arg0);
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_restoreObbData:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          android.os.ParcelFileDescriptor _arg1;
          _arg1 = _Parcel.readTypedObject(data, android.os.ParcelFileDescriptor.CREATOR);
          boolean _result = this.restoreObbData(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_getPackageMetadata:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          android.os.Bundle _result = this.getPackageMetadata(_arg0);
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_listApkSplits:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.util.List<android.os.Bundle> _result = this.listApkSplits(_arg0);
          reply.writeNoException();
          _Parcel.writeTypedList(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_streamApkSplit:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _arg1;
          _arg1 = data.readString();
          android.os.ParcelFileDescriptor _result = this.streamApkSplit(_arg0, _arg1);
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_freezeApp:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.freezeApp(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_unfreezeApp:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.unfreezeApp(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_isAppFrozen:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.isAppFrozen(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_insertSmsMessages:
        {
          java.util.List<android.os.Bundle> _arg0;
          _arg0 = data.createTypedArrayList(android.os.Bundle.CREATOR);
          int _result = this.insertSmsMessages(_arg0);
          reply.writeNoException();
          reply.writeInt(_result);
          break;
        }
        case TRANSACTION_revokeRuntimePermission:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _arg1;
          _arg1 = data.readString();
          boolean _result = this.revokeRuntimePermission(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_grantRuntimePermission:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _arg1;
          _arg1 = data.readString();
          boolean _result = this.grantRuntimePermission(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        default:
        {
          return super.onTransact(code, data, reply, flags);
        }
      }
      return true;
    }
    private static class Proxy implements af.shizuku.server.IBackupRestorePlus
    {
      private android.os.IBinder mRemote;
      Proxy(android.os.IBinder remote)
      {
        mRemote = remote;
      }
      @Override public android.os.IBinder asBinder()
      {
        return mRemote;
      }
      public java.lang.String getInterfaceDescriptor()
      {
        return DESCRIPTOR;
      }
      // ── Package Inventory ─────────────────────────────────────────────────────
      /**
       * List installed packages with backup-relevant metadata.
       * Bundle keys per entry: packageName, versionName, versionCode, isSystem,
       * isDebuggable, allowBackup, dataDir, sourceDir, splitSourceDirs (String[]),
       * uid, targetSdk.
       * If includeSystem is false, only user-installed apps are returned.
       */
      @Override public java.util.List<android.os.Bundle> listInstalledPackages(boolean includeSystem) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.util.List<android.os.Bundle> _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(((includeSystem)?(1):(0)));
          boolean _status = mRemote.transact(Stub.TRANSACTION_listInstalledPackages, _data, _reply, 0);
          _reply.readException();
          _result = _reply.createTypedArrayList(android.os.Bundle.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Return all APK paths for a package: base APK + all split APKs.
       * Paths are in /data/app/ which shell can read on stock AOSP.
       * Returns an empty list if the package is not installed.
       */
      @Override public java.util.List<java.lang.String> getApkPaths(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.util.List<java.lang.String> _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getApkPaths, _data, _reply, 0);
          _reply.readException();
          _result = _reply.createStringArrayList();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Stream the base APK as a PFD. Equivalent to opening the sourceDir path
       * returned by getApkPaths(), but avoids an extra round-trip.
       */
      @Override public android.os.ParcelFileDescriptor streamApk(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.ParcelFileDescriptor _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_streamApk, _data, _reply, 0);
          _reply.readException();
          _result = _Parcel.readTypedObject(_reply, android.os.ParcelFileDescriptor.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Return the approximate data size for a package in bytes, sourced from
       * 'dumpsys diskstats'. Avoids needing direct /data/data/ access.
       * Bundle keys: codeBytes, dataBytes, cacheBytes.
       * Returns an empty Bundle if the package is not found in diskstats output.
       */
      @Override public android.os.Bundle getAppDataSize(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.Bundle _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getAppDataSize, _data, _reply, 0);
          _reply.readException();
          _result = _Parcel.readTypedObject(_reply, android.os.Bundle.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── Pre-backup / Pre-restore Utilities ───────────────────────────────────
      /**
       * Force-stop an app before backup to ensure all open database transactions
       * are committed and files are flushed to disk.
       * Uses 'am force-stop'. Shell has FORCE_STOP_PACKAGES.
       */
      @Override public boolean forceStop(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_forceStop, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Clear all app data (equivalent to Settings → App → Clear Data).
       * Uses 'pm clear'. Necessary before restoring app data to a clean state.
       * Returns false if the operation is denied or the package does not exist.
       */
      @Override public boolean clearAppData(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_clearAppData, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── ADB Backup / Restore (Android ≤ 11) ──────────────────────────────────
      /**
       * Stream an ADB backup for the given package via 'bu backup'.
       * The output is a raw ADB backup stream: "ANDROID BACKUP" header + gzip'd tar.
       * Parse with the Android Backup Extractor (ABE) or abe.jar.
       * 
       * includeApk: pass true to include the APK in the backup stream.
       * includeShared: pass true to include shared storage data.
       * 
       * On Android ≤ 11: works for any app with allowBackup=true.
       * On Android 12+: returns null (permission gate was tightened for uid 2000).
       */
      @Override public android.os.ParcelFileDescriptor backupAppData(java.lang.String packageName, boolean includeApk, boolean includeShared) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.ParcelFileDescriptor _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          _data.writeInt(((includeApk)?(1):(0)));
          _data.writeInt(((includeShared)?(1):(0)));
          boolean _status = mRemote.transact(Stub.TRANSACTION_backupAppData, _data, _reply, 0);
          _reply.readException();
          _result = _Parcel.readTypedObject(_reply, android.os.ParcelFileDescriptor.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Feed an ADB backup stream to 'bu restore' via stdin.
       * The PFD must contain a valid ADB backup stream previously produced by backupAppData()
       * or 'adb backup'. Uses 'bu restore' which bypasses normal BACKUP permission for uid 2000.
       * 
       * On Android ≤ 11: works without BACKUP permission.
       * On Android 12+: returns false.
       * Returns true if bu restore exits 0.
       */
      @Override public boolean restoreAppData(android.os.ParcelFileDescriptor backupStream) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _Parcel.writeTypedObject(_data, backupStream, 0);
          boolean _status = mRemote.transact(Stub.TRANSACTION_restoreAppData, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── External Storage Backup / Restore ─────────────────────────────────────
      /**
       * Stream a gzip-compressed tar archive of /sdcard/Android/data/<pkg>/.
       * Shell has unrestricted read access to external storage on all Android versions.
       * Returns null if the directory does not exist.
       */
      @Override public android.os.ParcelFileDescriptor backupExternalData(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.ParcelFileDescriptor _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_backupExternalData, _data, _reply, 0);
          _reply.readException();
          _result = _Parcel.readTypedObject(_reply, android.os.ParcelFileDescriptor.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Extract a gzip-compressed tar stream into /sdcard/Android/data/<pkg>/.
       * The directory is created if it doesn't exist.
       * The PFD must contain a tar.gz produced by backupExternalData() or equivalent.
       * Returns false if extraction fails.
       */
      @Override public boolean restoreExternalData(java.lang.String packageName, android.os.ParcelFileDescriptor tarStream) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          _Parcel.writeTypedObject(_data, tarStream, 0);
          boolean _status = mRemote.transact(Stub.TRANSACTION_restoreExternalData, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── Streaming APK Install ─────────────────────────────────────────────────
      /**
       * Create a PackageInstaller session for a streaming APK install.
       * Uses 'pm install-create -g --multi-package'.
       * Returns the numeric session ID, or -1 on failure.
       * Shell has INSTALL_PACKAGES (install-time grant).
       */
      @Override public int createInstallSession(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        int _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_createInstallSession, _data, _reply, 0);
          _reply.readException();
          _result = _reply.readInt();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Write APK bytes from a PFD into an open install session.
       * Uses 'pm install-write <session-id> base.apk -'.
       * splitName: "base" for the base APK, or the split name for split APKs.
       * Returns false if the write fails.
       */
      @Override public boolean writeApkToSession(int sessionId, java.lang.String splitName, android.os.ParcelFileDescriptor apkData) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(sessionId);
          _data.writeString(splitName);
          _Parcel.writeTypedObject(_data, apkData, 0);
          boolean _status = mRemote.transact(Stub.TRANSACTION_writeApkToSession, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Commit an install session, completing the installation.
       * Uses 'pm install-commit <session-id>'.
       * Returns true if pm exits 0 (installation succeeded).
       */
      @Override public boolean commitInstallSession(int sessionId) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(sessionId);
          boolean _status = mRemote.transact(Stub.TRANSACTION_commitInstallSession, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Abandon (cancel) an install session.
       * Uses 'pm install-abandon <session-id>'.
       */
      @Override public void abandonInstallSession(int sessionId) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(sessionId);
          boolean _status = mRemote.transact(Stub.TRANSACTION_abandonInstallSession, _data, _reply, 0);
          _reply.readException();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
      }
      // ── Permission State ──────────────────────────────────────────────────────
      /**
       * Return the full permission state for a package.
       * Bundle keys per entry: name (String), granted (boolean).
       * Only runtime permissions are included (not install-time).
       * Useful for preserving permission state across reinstall.
       */
      @Override public java.util.List<android.os.Bundle> getPermissionState(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.util.List<android.os.Bundle> _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getPermissionState, _data, _reply, 0);
          _reply.readException();
          _result = _reply.createTypedArrayList(android.os.Bundle.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Re-grant a set of runtime permissions to a package after restore.
       * Only entries with granted=true are processed; others are skipped.
       * Uses 'pm grant' for each permission.
       * Returns the count of permissions successfully granted.
       */
      @Override public int restorePermissions(java.lang.String packageName, java.util.List<android.os.Bundle> permissions) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        int _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          _Parcel.writeTypedList(_data, permissions, 0);
          boolean _status = mRemote.transact(Stub.TRANSACTION_restorePermissions, _data, _reply, 0);
          _reply.readException();
          _result = _reply.readInt();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── BackupManager (bmgr) ──────────────────────────────────────────────────
      /**
       * Return true if the Android BackupManager is enabled.
       * Parses output of 'bmgr enabled'.
       */
      @Override public boolean isBackupEnabled() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_isBackupEnabled, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Request a BackupManager backup for the given package.
       * Uses 'bmgr backup <pkg>'. This schedules a backup via the active transport
       * (Google account backup, local transport, etc.).
       * Returns false if bmgr is not available or the request fails.
       */
      @Override public boolean requestBmgrBackup(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_requestBmgrBackup, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * List available backup sets from the active BackupManager transport.
       * Uses 'bmgr list sets'.
       * Bundle keys per entry: token (String), name (String).
       * Returns an empty list if no sets are available or bmgr is disabled.
       */
      @Override public java.util.List<android.os.Bundle> listBmgrBackupSets() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.util.List<android.os.Bundle> _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_listBmgrBackupSets, _data, _reply, 0);
          _reply.readException();
          _result = _reply.createTypedArrayList(android.os.Bundle.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Return the active BackupManager transport name.
       * Parses 'bmgr list transports'.
       */
      @Override public java.lang.String getActiveBackupTransport() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.lang.String _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getActiveBackupTransport, _data, _reply, 0);
          _reply.readException();
          _result = _reply.readString();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── Settings Backup / Restore ─────────────────────────────────────────────
      /**
       * Dump all key=value pairs from a settings namespace.
       * namespace: "global", "secure", or "system".
       * Uses 'settings list <namespace>'. Shell has WRITE_SECURE_SETTINGS for restore.
       * Returns a Bundle where each key is a setting name and value is the setting value.
       */
      @Override public android.os.Bundle dumpSettings(java.lang.String namespace) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.Bundle _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(namespace);
          boolean _status = mRemote.transact(Stub.TRANSACTION_dumpSettings, _data, _reply, 0);
          _reply.readException();
          _result = _Parcel.readTypedObject(_reply, android.os.Bundle.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Restore a settings namespace from key=value pairs.
       * Uses 'settings put <namespace> <key> <value>' for each entry.
       * Shell has WRITE_SECURE_SETTINGS (install-time grant) for secure/global namespaces.
       * Returns the count of settings successfully restored.
       */
      @Override public int restoreSettings(java.lang.String namespace, android.os.Bundle settings) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        int _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(namespace);
          _Parcel.writeTypedObject(_data, settings, 0);
          boolean _status = mRemote.transact(Stub.TRANSACTION_restoreSettings, _data, _reply, 0);
          _reply.readException();
          _result = _reply.readInt();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── OBB Data Backup / Restore ─────────────────────────────────────────────
      /**
       * Stream a gzip-compressed tar of /sdcard/Android/obb/<pkg>/.
       * Required for games that store large expansion files in OBB directories.
       * Shell has unrestricted access to external storage.
       * Returns null if the OBB directory does not exist.
       */
      @Override public android.os.ParcelFileDescriptor backupObbData(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.ParcelFileDescriptor _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_backupObbData, _data, _reply, 0);
          _reply.readException();
          _result = _Parcel.readTypedObject(_reply, android.os.ParcelFileDescriptor.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Extract a gzip-compressed tar into /sdcard/Android/obb/<pkg>/.
       * The directory is created if it doesn't exist.
       * Returns false if extraction fails.
       */
      @Override public boolean restoreObbData(java.lang.String packageName, android.os.ParcelFileDescriptor tarStream) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          _Parcel.writeTypedObject(_data, tarStream, 0);
          boolean _status = mRemote.transact(Stub.TRANSACTION_restoreObbData, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── Detailed Package Metadata ─────────────────────────────────────────────
      /**
       * Return detailed metadata for a single package from 'pm dump <pkg>'.
       * Bundle keys: versionName (String), versionCode (long), targetSdk (int),
       * minSdk (int), uid (int), dataDir (String), nativeLibDir (String),
       * isSystem (boolean), isDebuggable (boolean), allowBackup (boolean),
       * firstInstallTime (String), lastUpdateTime (String).
       * Returns an empty Bundle if the package is not installed.
       */
      @Override public android.os.Bundle getPackageMetadata(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.Bundle _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getPackageMetadata, _data, _reply, 0);
          _reply.readException();
          _result = _Parcel.readTypedObject(_reply, android.os.Bundle.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── Split APK Streaming ───────────────────────────────────────────────────
      /**
       * List all APK files for a package: base APK + all config splits.
       * Bundle keys per entry: fileName (String), path (String), size (long).
       * Use fileName with streamApkSplit() to stream each APK individually.
       * This enables full split APK backup for cross-device restore.
       */
      @Override public java.util.List<android.os.Bundle> listApkSplits(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.util.List<android.os.Bundle> _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_listApkSplits, _data, _reply, 0);
          _reply.readException();
          _result = _reply.createTypedArrayList(android.os.Bundle.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Stream a specific APK by file name (e.g. "base.apk",
       * "split_config.arm64_v8a.apk"). The fileName must be one of the names
       * returned by listApkSplits() for this package — arbitrary paths are rejected.
       * Returns null if the APK is not found or fileName is not valid for this package.
       */
      @Override public android.os.ParcelFileDescriptor streamApkSplit(java.lang.String packageName, java.lang.String fileName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.ParcelFileDescriptor _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          _data.writeString(fileName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_streamApkSplit, _data, _reply, 0);
          _reply.readException();
          _result = _Parcel.readTypedObject(_reply, android.os.ParcelFileDescriptor.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── App Freeze / Unfreeze ─────────────────────────────────────────────────
      /**
       * Freeze an app by disabling it for the current user ('pm disable-user <pkg>').
       * Frozen apps do not run, do not receive broadcasts, and are hidden from the launcher.
       * Shell has CHANGE_COMPONENT_ENABLED_STATE. Does not delete any data.
       * Returns false if the package does not exist or the call fails.
       */
      @Override public boolean freezeApp(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_freezeApp, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Unfreeze (re-enable) a previously frozen app ('pm enable <pkg>').
       * Returns false if the package does not exist or the call fails.
       */
      @Override public boolean unfreezeApp(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_unfreezeApp, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Return true if the package is currently disabled/frozen for the current user.
       * Parses 'pm dump <pkg>' for the enabled state field.
       */
      @Override public boolean isAppFrozen(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_isAppFrozen, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── SMS Restore ───────────────────────────────────────────────────────────
      /**
       * Insert SMS messages into the system Telephony database via the content provider.
       * Shell has WRITE_SMS (uid 2000 can write to content://sms directly).
       * 
       * Each Bundle in the list must contain:
       *   address (String)  — phone number
       *   body    (String)  — message text
       *   date    (long)    — timestamp in milliseconds since epoch
       *   type    (int)     — 1=inbox, 2=sent, 3=draft, 5=failed, 6=queued
       *   read    (int)     — 0=unread, 1=read
       * 
       * Returns the count of messages successfully inserted.
       */
      @Override public int insertSmsMessages(java.util.List<android.os.Bundle> messages) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        int _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _Parcel.writeTypedList(_data, messages, 0);
          boolean _status = mRemote.transact(Stub.TRANSACTION_insertSmsMessages, _data, _reply, 0);
          _reply.readException();
          _result = _reply.readInt();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── Permission Management ─────────────────────────────────────────────────
      /**
       * Revoke a single runtime permission from a package.
       * Uses 'pm revoke <pkg> <permission>'. Companion to restorePermissions().
       * Returns false if revoke fails (e.g. permission not granted or not revocable).
       */
      @Override public boolean revokeRuntimePermission(java.lang.String packageName, java.lang.String permission) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          _data.writeString(permission);
          boolean _status = mRemote.transact(Stub.TRANSACTION_revokeRuntimePermission, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Grant a single runtime permission to a package.
       * Uses 'pm grant <pkg> <permission>'. Finer-grained than restorePermissions().
       * Returns false if grant fails.
       */
      @Override public boolean grantRuntimePermission(java.lang.String packageName, java.lang.String permission) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          _data.writeString(permission);
          boolean _status = mRemote.transact(Stub.TRANSACTION_grantRuntimePermission, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
    }
    static final int TRANSACTION_listInstalledPackages = (android.os.IBinder.FIRST_CALL_TRANSACTION + 0);
    static final int TRANSACTION_getApkPaths = (android.os.IBinder.FIRST_CALL_TRANSACTION + 1);
    static final int TRANSACTION_streamApk = (android.os.IBinder.FIRST_CALL_TRANSACTION + 2);
    static final int TRANSACTION_getAppDataSize = (android.os.IBinder.FIRST_CALL_TRANSACTION + 3);
    static final int TRANSACTION_forceStop = (android.os.IBinder.FIRST_CALL_TRANSACTION + 4);
    static final int TRANSACTION_clearAppData = (android.os.IBinder.FIRST_CALL_TRANSACTION + 5);
    static final int TRANSACTION_backupAppData = (android.os.IBinder.FIRST_CALL_TRANSACTION + 6);
    static final int TRANSACTION_restoreAppData = (android.os.IBinder.FIRST_CALL_TRANSACTION + 7);
    static final int TRANSACTION_backupExternalData = (android.os.IBinder.FIRST_CALL_TRANSACTION + 8);
    static final int TRANSACTION_restoreExternalData = (android.os.IBinder.FIRST_CALL_TRANSACTION + 9);
    static final int TRANSACTION_createInstallSession = (android.os.IBinder.FIRST_CALL_TRANSACTION + 10);
    static final int TRANSACTION_writeApkToSession = (android.os.IBinder.FIRST_CALL_TRANSACTION + 11);
    static final int TRANSACTION_commitInstallSession = (android.os.IBinder.FIRST_CALL_TRANSACTION + 12);
    static final int TRANSACTION_abandonInstallSession = (android.os.IBinder.FIRST_CALL_TRANSACTION + 13);
    static final int TRANSACTION_getPermissionState = (android.os.IBinder.FIRST_CALL_TRANSACTION + 14);
    static final int TRANSACTION_restorePermissions = (android.os.IBinder.FIRST_CALL_TRANSACTION + 15);
    static final int TRANSACTION_isBackupEnabled = (android.os.IBinder.FIRST_CALL_TRANSACTION + 16);
    static final int TRANSACTION_requestBmgrBackup = (android.os.IBinder.FIRST_CALL_TRANSACTION + 17);
    static final int TRANSACTION_listBmgrBackupSets = (android.os.IBinder.FIRST_CALL_TRANSACTION + 18);
    static final int TRANSACTION_getActiveBackupTransport = (android.os.IBinder.FIRST_CALL_TRANSACTION + 19);
    static final int TRANSACTION_dumpSettings = (android.os.IBinder.FIRST_CALL_TRANSACTION + 20);
    static final int TRANSACTION_restoreSettings = (android.os.IBinder.FIRST_CALL_TRANSACTION + 21);
    static final int TRANSACTION_backupObbData = (android.os.IBinder.FIRST_CALL_TRANSACTION + 22);
    static final int TRANSACTION_restoreObbData = (android.os.IBinder.FIRST_CALL_TRANSACTION + 23);
    static final int TRANSACTION_getPackageMetadata = (android.os.IBinder.FIRST_CALL_TRANSACTION + 24);
    static final int TRANSACTION_listApkSplits = (android.os.IBinder.FIRST_CALL_TRANSACTION + 25);
    static final int TRANSACTION_streamApkSplit = (android.os.IBinder.FIRST_CALL_TRANSACTION + 26);
    static final int TRANSACTION_freezeApp = (android.os.IBinder.FIRST_CALL_TRANSACTION + 27);
    static final int TRANSACTION_unfreezeApp = (android.os.IBinder.FIRST_CALL_TRANSACTION + 28);
    static final int TRANSACTION_isAppFrozen = (android.os.IBinder.FIRST_CALL_TRANSACTION + 29);
    static final int TRANSACTION_insertSmsMessages = (android.os.IBinder.FIRST_CALL_TRANSACTION + 30);
    static final int TRANSACTION_revokeRuntimePermission = (android.os.IBinder.FIRST_CALL_TRANSACTION + 31);
    static final int TRANSACTION_grantRuntimePermission = (android.os.IBinder.FIRST_CALL_TRANSACTION + 32);
  }
  /** @hide */
  public static final java.lang.String DESCRIPTOR = "af.shizuku.server.IBackupRestorePlus";
  // ── Package Inventory ─────────────────────────────────────────────────────
  /**
   * List installed packages with backup-relevant metadata.
   * Bundle keys per entry: packageName, versionName, versionCode, isSystem,
   * isDebuggable, allowBackup, dataDir, sourceDir, splitSourceDirs (String[]),
   * uid, targetSdk.
   * If includeSystem is false, only user-installed apps are returned.
   */
  public java.util.List<android.os.Bundle> listInstalledPackages(boolean includeSystem) throws android.os.RemoteException;
  /**
   * Return all APK paths for a package: base APK + all split APKs.
   * Paths are in /data/app/ which shell can read on stock AOSP.
   * Returns an empty list if the package is not installed.
   */
  public java.util.List<java.lang.String> getApkPaths(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Stream the base APK as a PFD. Equivalent to opening the sourceDir path
   * returned by getApkPaths(), but avoids an extra round-trip.
   */
  public android.os.ParcelFileDescriptor streamApk(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Return the approximate data size for a package in bytes, sourced from
   * 'dumpsys diskstats'. Avoids needing direct /data/data/ access.
   * Bundle keys: codeBytes, dataBytes, cacheBytes.
   * Returns an empty Bundle if the package is not found in diskstats output.
   */
  public android.os.Bundle getAppDataSize(java.lang.String packageName) throws android.os.RemoteException;
  // ── Pre-backup / Pre-restore Utilities ───────────────────────────────────
  /**
   * Force-stop an app before backup to ensure all open database transactions
   * are committed and files are flushed to disk.
   * Uses 'am force-stop'. Shell has FORCE_STOP_PACKAGES.
   */
  public boolean forceStop(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Clear all app data (equivalent to Settings → App → Clear Data).
   * Uses 'pm clear'. Necessary before restoring app data to a clean state.
   * Returns false if the operation is denied or the package does not exist.
   */
  public boolean clearAppData(java.lang.String packageName) throws android.os.RemoteException;
  // ── ADB Backup / Restore (Android ≤ 11) ──────────────────────────────────
  /**
   * Stream an ADB backup for the given package via 'bu backup'.
   * The output is a raw ADB backup stream: "ANDROID BACKUP" header + gzip'd tar.
   * Parse with the Android Backup Extractor (ABE) or abe.jar.
   * 
   * includeApk: pass true to include the APK in the backup stream.
   * includeShared: pass true to include shared storage data.
   * 
   * On Android ≤ 11: works for any app with allowBackup=true.
   * On Android 12+: returns null (permission gate was tightened for uid 2000).
   */
  public android.os.ParcelFileDescriptor backupAppData(java.lang.String packageName, boolean includeApk, boolean includeShared) throws android.os.RemoteException;
  /**
   * Feed an ADB backup stream to 'bu restore' via stdin.
   * The PFD must contain a valid ADB backup stream previously produced by backupAppData()
   * or 'adb backup'. Uses 'bu restore' which bypasses normal BACKUP permission for uid 2000.
   * 
   * On Android ≤ 11: works without BACKUP permission.
   * On Android 12+: returns false.
   * Returns true if bu restore exits 0.
   */
  public boolean restoreAppData(android.os.ParcelFileDescriptor backupStream) throws android.os.RemoteException;
  // ── External Storage Backup / Restore ─────────────────────────────────────
  /**
   * Stream a gzip-compressed tar archive of /sdcard/Android/data/<pkg>/.
   * Shell has unrestricted read access to external storage on all Android versions.
   * Returns null if the directory does not exist.
   */
  public android.os.ParcelFileDescriptor backupExternalData(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Extract a gzip-compressed tar stream into /sdcard/Android/data/<pkg>/.
   * The directory is created if it doesn't exist.
   * The PFD must contain a tar.gz produced by backupExternalData() or equivalent.
   * Returns false if extraction fails.
   */
  public boolean restoreExternalData(java.lang.String packageName, android.os.ParcelFileDescriptor tarStream) throws android.os.RemoteException;
  // ── Streaming APK Install ─────────────────────────────────────────────────
  /**
   * Create a PackageInstaller session for a streaming APK install.
   * Uses 'pm install-create -g --multi-package'.
   * Returns the numeric session ID, or -1 on failure.
   * Shell has INSTALL_PACKAGES (install-time grant).
   */
  public int createInstallSession(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Write APK bytes from a PFD into an open install session.
   * Uses 'pm install-write <session-id> base.apk -'.
   * splitName: "base" for the base APK, or the split name for split APKs.
   * Returns false if the write fails.
   */
  public boolean writeApkToSession(int sessionId, java.lang.String splitName, android.os.ParcelFileDescriptor apkData) throws android.os.RemoteException;
  /**
   * Commit an install session, completing the installation.
   * Uses 'pm install-commit <session-id>'.
   * Returns true if pm exits 0 (installation succeeded).
   */
  public boolean commitInstallSession(int sessionId) throws android.os.RemoteException;
  /**
   * Abandon (cancel) an install session.
   * Uses 'pm install-abandon <session-id>'.
   */
  public void abandonInstallSession(int sessionId) throws android.os.RemoteException;
  // ── Permission State ──────────────────────────────────────────────────────
  /**
   * Return the full permission state for a package.
   * Bundle keys per entry: name (String), granted (boolean).
   * Only runtime permissions are included (not install-time).
   * Useful for preserving permission state across reinstall.
   */
  public java.util.List<android.os.Bundle> getPermissionState(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Re-grant a set of runtime permissions to a package after restore.
   * Only entries with granted=true are processed; others are skipped.
   * Uses 'pm grant' for each permission.
   * Returns the count of permissions successfully granted.
   */
  public int restorePermissions(java.lang.String packageName, java.util.List<android.os.Bundle> permissions) throws android.os.RemoteException;
  // ── BackupManager (bmgr) ──────────────────────────────────────────────────
  /**
   * Return true if the Android BackupManager is enabled.
   * Parses output of 'bmgr enabled'.
   */
  public boolean isBackupEnabled() throws android.os.RemoteException;
  /**
   * Request a BackupManager backup for the given package.
   * Uses 'bmgr backup <pkg>'. This schedules a backup via the active transport
   * (Google account backup, local transport, etc.).
   * Returns false if bmgr is not available or the request fails.
   */
  public boolean requestBmgrBackup(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * List available backup sets from the active BackupManager transport.
   * Uses 'bmgr list sets'.
   * Bundle keys per entry: token (String), name (String).
   * Returns an empty list if no sets are available or bmgr is disabled.
   */
  public java.util.List<android.os.Bundle> listBmgrBackupSets() throws android.os.RemoteException;
  /**
   * Return the active BackupManager transport name.
   * Parses 'bmgr list transports'.
   */
  public java.lang.String getActiveBackupTransport() throws android.os.RemoteException;
  // ── Settings Backup / Restore ─────────────────────────────────────────────
  /**
   * Dump all key=value pairs from a settings namespace.
   * namespace: "global", "secure", or "system".
   * Uses 'settings list <namespace>'. Shell has WRITE_SECURE_SETTINGS for restore.
   * Returns a Bundle where each key is a setting name and value is the setting value.
   */
  public android.os.Bundle dumpSettings(java.lang.String namespace) throws android.os.RemoteException;
  /**
   * Restore a settings namespace from key=value pairs.
   * Uses 'settings put <namespace> <key> <value>' for each entry.
   * Shell has WRITE_SECURE_SETTINGS (install-time grant) for secure/global namespaces.
   * Returns the count of settings successfully restored.
   */
  public int restoreSettings(java.lang.String namespace, android.os.Bundle settings) throws android.os.RemoteException;
  // ── OBB Data Backup / Restore ─────────────────────────────────────────────
  /**
   * Stream a gzip-compressed tar of /sdcard/Android/obb/<pkg>/.
   * Required for games that store large expansion files in OBB directories.
   * Shell has unrestricted access to external storage.
   * Returns null if the OBB directory does not exist.
   */
  public android.os.ParcelFileDescriptor backupObbData(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Extract a gzip-compressed tar into /sdcard/Android/obb/<pkg>/.
   * The directory is created if it doesn't exist.
   * Returns false if extraction fails.
   */
  public boolean restoreObbData(java.lang.String packageName, android.os.ParcelFileDescriptor tarStream) throws android.os.RemoteException;
  // ── Detailed Package Metadata ─────────────────────────────────────────────
  /**
   * Return detailed metadata for a single package from 'pm dump <pkg>'.
   * Bundle keys: versionName (String), versionCode (long), targetSdk (int),
   * minSdk (int), uid (int), dataDir (String), nativeLibDir (String),
   * isSystem (boolean), isDebuggable (boolean), allowBackup (boolean),
   * firstInstallTime (String), lastUpdateTime (String).
   * Returns an empty Bundle if the package is not installed.
   */
  public android.os.Bundle getPackageMetadata(java.lang.String packageName) throws android.os.RemoteException;
  // ── Split APK Streaming ───────────────────────────────────────────────────
  /**
   * List all APK files for a package: base APK + all config splits.
   * Bundle keys per entry: fileName (String), path (String), size (long).
   * Use fileName with streamApkSplit() to stream each APK individually.
   * This enables full split APK backup for cross-device restore.
   */
  public java.util.List<android.os.Bundle> listApkSplits(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Stream a specific APK by file name (e.g. "base.apk",
   * "split_config.arm64_v8a.apk"). The fileName must be one of the names
   * returned by listApkSplits() for this package — arbitrary paths are rejected.
   * Returns null if the APK is not found or fileName is not valid for this package.
   */
  public android.os.ParcelFileDescriptor streamApkSplit(java.lang.String packageName, java.lang.String fileName) throws android.os.RemoteException;
  // ── App Freeze / Unfreeze ─────────────────────────────────────────────────
  /**
   * Freeze an app by disabling it for the current user ('pm disable-user <pkg>').
   * Frozen apps do not run, do not receive broadcasts, and are hidden from the launcher.
   * Shell has CHANGE_COMPONENT_ENABLED_STATE. Does not delete any data.
   * Returns false if the package does not exist or the call fails.
   */
  public boolean freezeApp(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Unfreeze (re-enable) a previously frozen app ('pm enable <pkg>').
   * Returns false if the package does not exist or the call fails.
   */
  public boolean unfreezeApp(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Return true if the package is currently disabled/frozen for the current user.
   * Parses 'pm dump <pkg>' for the enabled state field.
   */
  public boolean isAppFrozen(java.lang.String packageName) throws android.os.RemoteException;
  // ── SMS Restore ───────────────────────────────────────────────────────────
  /**
   * Insert SMS messages into the system Telephony database via the content provider.
   * Shell has WRITE_SMS (uid 2000 can write to content://sms directly).
   * 
   * Each Bundle in the list must contain:
   *   address (String)  — phone number
   *   body    (String)  — message text
   *   date    (long)    — timestamp in milliseconds since epoch
   *   type    (int)     — 1=inbox, 2=sent, 3=draft, 5=failed, 6=queued
   *   read    (int)     — 0=unread, 1=read
   * 
   * Returns the count of messages successfully inserted.
   */
  public int insertSmsMessages(java.util.List<android.os.Bundle> messages) throws android.os.RemoteException;
  // ── Permission Management ─────────────────────────────────────────────────
  /**
   * Revoke a single runtime permission from a package.
   * Uses 'pm revoke <pkg> <permission>'. Companion to restorePermissions().
   * Returns false if revoke fails (e.g. permission not granted or not revocable).
   */
  public boolean revokeRuntimePermission(java.lang.String packageName, java.lang.String permission) throws android.os.RemoteException;
  /**
   * Grant a single runtime permission to a package.
   * Uses 'pm grant <pkg> <permission>'. Finer-grained than restorePermissions().
   * Returns false if grant fails.
   */
  public boolean grantRuntimePermission(java.lang.String packageName, java.lang.String permission) throws android.os.RemoteException;
  /** @hide */
  static class _Parcel {
    static private <T> T readTypedObject(
        android.os.Parcel parcel,
        android.os.Parcelable.Creator<T> c) {
      if (parcel.readInt() != 0) {
          return c.createFromParcel(parcel);
      } else {
          return null;
      }
    }
    static private <T extends android.os.Parcelable> void writeTypedObject(
        android.os.Parcel parcel, T value, int parcelableFlags) {
      if (value != null) {
        parcel.writeInt(1);
        value.writeToParcel(parcel, parcelableFlags);
      } else {
        parcel.writeInt(0);
      }
    }
    static private <T extends android.os.Parcelable> void writeTypedList(
        android.os.Parcel parcel, java.util.List<T> value, int parcelableFlags) {
      if (value == null) {
        parcel.writeInt(-1);
      } else {
        int N = value.size();
        int i = 0;
        parcel.writeInt(N);
        while (i < N) {
    writeTypedObject(parcel, value.get(i), parcelableFlags);
          i++;
        }
      }
    }
  }
}
