/*
 * This file is auto-generated.  DO NOT MODIFY.
 * Using: aidl --lang=java -p/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/framework_types.aidl -I/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl -o/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/aidl_out /data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl/af/shizuku/server/IPackageGovernorPlus.aidl
 *
 * DO NOT CHECK THIS FILE INTO A CODE TREE (e.g. git, etc..).
 * ALWAYS GENERATE THIS FILE FROM UPDATED AIDL COMPILER
 * AS A BUILD INTERMEDIATE ONLY. THIS IS NOT SOURCE CODE.
 */
package af.shizuku.server;
/**
 * Privileged package operations accessible to the ADB/shell process (uid 2000).
 * All methods that take a packageName operate on the current user (user 0 or the
 * calling user) unless otherwise noted.
 */
public interface IPackageGovernorPlus extends android.os.IInterface
{
  /** Default implementation for IPackageGovernorPlus. */
  public static class Default implements af.shizuku.server.IPackageGovernorPlus
  {
    /**
     * Grant a declared runtime permission to an app without a user prompt.
     * The permission must be listed in the app's manifest; this call cannot
     * grant permissions the app did not declare.
     */
    @Override public boolean grantPermission(java.lang.String packageName, java.lang.String permission) throws android.os.RemoteException
    {
      return false;
    }
    /** Revoke a runtime permission from an app. */
    @Override public boolean revokePermission(java.lang.String packageName, java.lang.String permission) throws android.os.RemoteException
    {
      return false;
    }
    /** Return the list of runtime permissions currently granted to a package. */
    @Override public java.util.List<java.lang.String> getGrantedPermissions(java.lang.String packageName) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Remove a package for the current user only (soft-debloat).
     * System apps are removed only for the user; user-installed apps are
     * fully uninstalled. Reversible via restoreSystemApp() for system apps.
     */
    @Override public boolean uninstallForUser(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Re-enable a system app that was previously removed for this user via
     * uninstallForUser(). Has no effect on user-installed apps.
     */
    @Override public boolean restoreSystemApp(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Suspend an app for the current user. The app appears greyed-out in the
     * launcher and cannot be launched. Unlike disabling, all app data is preserved.
     */
    @Override public boolean suspendApp(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    /** Unsuspend an app, restoring it to normal operation. */
    @Override public boolean unsuspendApp(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    /** Check whether an app is currently suspended for the current user. */
    @Override public boolean isAppSuspended(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Silently install an APK from a file path accessible to the server process.
     * Grants all declared permissions automatically (-g flag).
     * Returns false if the path is null/blank or install fails.
     */
    @Override public boolean installApk(java.lang.String apkPath) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Check if an app is debuggable (android:debuggable="true" in its manifest).
     * Debuggable apps can be accessed via run-as, enabling full data directory read.
     */
    @Override public boolean isAppDebuggable(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Check if an app has android:allowBackup="true" in its manifest.
     * Apps with backup allowed can be backed up via BackupManager.
     */
    @Override public boolean isBackupAllowed(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Return the primary data directory path for a package (e.g. /data/data/com.example.app).
     * Returns null if the package is not installed.
     */
    @Override public java.lang.String getAppDataDir(java.lang.String packageName) throws android.os.RemoteException
    {
      return null;
    }
    @Override
    public android.os.IBinder asBinder() {
      return null;
    }
  }
  /** Local-side IPC implementation stub class. */
  public static abstract class Stub extends android.os.Binder implements af.shizuku.server.IPackageGovernorPlus
  {
    /** Construct the stub and attach it to the interface. */
    @SuppressWarnings("this-escape")
    public Stub()
    {
      this.attachInterface(this, DESCRIPTOR);
    }
    /**
     * Cast an IBinder object into an af.shizuku.server.IPackageGovernorPlus interface,
     * generating a proxy if needed.
     */
    public static af.shizuku.server.IPackageGovernorPlus asInterface(android.os.IBinder obj)
    {
      if ((obj==null)) {
        return null;
      }
      android.os.IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
      if (((iin!=null)&&(iin instanceof af.shizuku.server.IPackageGovernorPlus))) {
        return ((af.shizuku.server.IPackageGovernorPlus)iin);
      }
      return new af.shizuku.server.IPackageGovernorPlus.Stub.Proxy(obj);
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
        case TRANSACTION_grantPermission:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _arg1;
          _arg1 = data.readString();
          boolean _result = this.grantPermission(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_revokePermission:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _arg1;
          _arg1 = data.readString();
          boolean _result = this.revokePermission(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_getGrantedPermissions:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.util.List<java.lang.String> _result = this.getGrantedPermissions(_arg0);
          reply.writeNoException();
          reply.writeStringList(_result);
          break;
        }
        case TRANSACTION_uninstallForUser:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.uninstallForUser(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_restoreSystemApp:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.restoreSystemApp(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_suspendApp:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.suspendApp(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_unsuspendApp:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.unsuspendApp(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_isAppSuspended:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.isAppSuspended(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_installApk:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.installApk(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_isAppDebuggable:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.isAppDebuggable(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_isBackupAllowed:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.isBackupAllowed(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_getAppDataDir:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _result = this.getAppDataDir(_arg0);
          reply.writeNoException();
          reply.writeString(_result);
          break;
        }
        default:
        {
          return super.onTransact(code, data, reply, flags);
        }
      }
      return true;
    }
    private static class Proxy implements af.shizuku.server.IPackageGovernorPlus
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
      /**
       * Grant a declared runtime permission to an app without a user prompt.
       * The permission must be listed in the app's manifest; this call cannot
       * grant permissions the app did not declare.
       */
      @Override public boolean grantPermission(java.lang.String packageName, java.lang.String permission) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          _data.writeString(permission);
          boolean _status = mRemote.transact(Stub.TRANSACTION_grantPermission, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Revoke a runtime permission from an app. */
      @Override public boolean revokePermission(java.lang.String packageName, java.lang.String permission) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          _data.writeString(permission);
          boolean _status = mRemote.transact(Stub.TRANSACTION_revokePermission, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Return the list of runtime permissions currently granted to a package. */
      @Override public java.util.List<java.lang.String> getGrantedPermissions(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.util.List<java.lang.String> _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getGrantedPermissions, _data, _reply, 0);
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
       * Remove a package for the current user only (soft-debloat).
       * System apps are removed only for the user; user-installed apps are
       * fully uninstalled. Reversible via restoreSystemApp() for system apps.
       */
      @Override public boolean uninstallForUser(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_uninstallForUser, _data, _reply, 0);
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
       * Re-enable a system app that was previously removed for this user via
       * uninstallForUser(). Has no effect on user-installed apps.
       */
      @Override public boolean restoreSystemApp(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_restoreSystemApp, _data, _reply, 0);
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
       * Suspend an app for the current user. The app appears greyed-out in the
       * launcher and cannot be launched. Unlike disabling, all app data is preserved.
       */
      @Override public boolean suspendApp(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_suspendApp, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Unsuspend an app, restoring it to normal operation. */
      @Override public boolean unsuspendApp(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_unsuspendApp, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Check whether an app is currently suspended for the current user. */
      @Override public boolean isAppSuspended(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_isAppSuspended, _data, _reply, 0);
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
       * Silently install an APK from a file path accessible to the server process.
       * Grants all declared permissions automatically (-g flag).
       * Returns false if the path is null/blank or install fails.
       */
      @Override public boolean installApk(java.lang.String apkPath) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(apkPath);
          boolean _status = mRemote.transact(Stub.TRANSACTION_installApk, _data, _reply, 0);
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
       * Check if an app is debuggable (android:debuggable="true" in its manifest).
       * Debuggable apps can be accessed via run-as, enabling full data directory read.
       */
      @Override public boolean isAppDebuggable(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_isAppDebuggable, _data, _reply, 0);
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
       * Check if an app has android:allowBackup="true" in its manifest.
       * Apps with backup allowed can be backed up via BackupManager.
       */
      @Override public boolean isBackupAllowed(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_isBackupAllowed, _data, _reply, 0);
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
       * Return the primary data directory path for a package (e.g. /data/data/com.example.app).
       * Returns null if the package is not installed.
       */
      @Override public java.lang.String getAppDataDir(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.lang.String _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getAppDataDir, _data, _reply, 0);
          _reply.readException();
          _result = _reply.readString();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
    }
    static final int TRANSACTION_grantPermission = (android.os.IBinder.FIRST_CALL_TRANSACTION + 0);
    static final int TRANSACTION_revokePermission = (android.os.IBinder.FIRST_CALL_TRANSACTION + 1);
    static final int TRANSACTION_getGrantedPermissions = (android.os.IBinder.FIRST_CALL_TRANSACTION + 2);
    static final int TRANSACTION_uninstallForUser = (android.os.IBinder.FIRST_CALL_TRANSACTION + 3);
    static final int TRANSACTION_restoreSystemApp = (android.os.IBinder.FIRST_CALL_TRANSACTION + 4);
    static final int TRANSACTION_suspendApp = (android.os.IBinder.FIRST_CALL_TRANSACTION + 5);
    static final int TRANSACTION_unsuspendApp = (android.os.IBinder.FIRST_CALL_TRANSACTION + 6);
    static final int TRANSACTION_isAppSuspended = (android.os.IBinder.FIRST_CALL_TRANSACTION + 7);
    static final int TRANSACTION_installApk = (android.os.IBinder.FIRST_CALL_TRANSACTION + 8);
    static final int TRANSACTION_isAppDebuggable = (android.os.IBinder.FIRST_CALL_TRANSACTION + 9);
    static final int TRANSACTION_isBackupAllowed = (android.os.IBinder.FIRST_CALL_TRANSACTION + 10);
    static final int TRANSACTION_getAppDataDir = (android.os.IBinder.FIRST_CALL_TRANSACTION + 11);
  }
  /** @hide */
  public static final java.lang.String DESCRIPTOR = "af.shizuku.server.IPackageGovernorPlus";
  /**
   * Grant a declared runtime permission to an app without a user prompt.
   * The permission must be listed in the app's manifest; this call cannot
   * grant permissions the app did not declare.
   */
  public boolean grantPermission(java.lang.String packageName, java.lang.String permission) throws android.os.RemoteException;
  /** Revoke a runtime permission from an app. */
  public boolean revokePermission(java.lang.String packageName, java.lang.String permission) throws android.os.RemoteException;
  /** Return the list of runtime permissions currently granted to a package. */
  public java.util.List<java.lang.String> getGrantedPermissions(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Remove a package for the current user only (soft-debloat).
   * System apps are removed only for the user; user-installed apps are
   * fully uninstalled. Reversible via restoreSystemApp() for system apps.
   */
  public boolean uninstallForUser(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Re-enable a system app that was previously removed for this user via
   * uninstallForUser(). Has no effect on user-installed apps.
   */
  public boolean restoreSystemApp(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Suspend an app for the current user. The app appears greyed-out in the
   * launcher and cannot be launched. Unlike disabling, all app data is preserved.
   */
  public boolean suspendApp(java.lang.String packageName) throws android.os.RemoteException;
  /** Unsuspend an app, restoring it to normal operation. */
  public boolean unsuspendApp(java.lang.String packageName) throws android.os.RemoteException;
  /** Check whether an app is currently suspended for the current user. */
  public boolean isAppSuspended(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Silently install an APK from a file path accessible to the server process.
   * Grants all declared permissions automatically (-g flag).
   * Returns false if the path is null/blank or install fails.
   */
  public boolean installApk(java.lang.String apkPath) throws android.os.RemoteException;
  /**
   * Check if an app is debuggable (android:debuggable="true" in its manifest).
   * Debuggable apps can be accessed via run-as, enabling full data directory read.
   */
  public boolean isAppDebuggable(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Check if an app has android:allowBackup="true" in its manifest.
   * Apps with backup allowed can be backed up via BackupManager.
   */
  public boolean isBackupAllowed(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Return the primary data directory path for a package (e.g. /data/data/com.example.app).
   * Returns null if the package is not installed.
   */
  public java.lang.String getAppDataDir(java.lang.String packageName) throws android.os.RemoteException;
}
