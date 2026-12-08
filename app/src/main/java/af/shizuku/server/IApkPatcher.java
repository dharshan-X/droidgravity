/*
 * This file is auto-generated.  DO NOT MODIFY.
 * Using: aidl --lang=java -p/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/framework_types.aidl -I/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl -o/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/aidl_out /data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl/af/shizuku/server/IApkPatcher.aidl
 *
 * DO NOT CHECK THIS FILE INTO A CODE TREE (e.g. git, etc..).
 * ALWAYS GENERATE THIS FILE FROM UPDATED AIDL COMPILER
 * AS A BUILD INTERMEDIATE ONLY. THIS IS NOT SOURCE CODE.
 */
package af.shizuku.server;
/**
 * Enables backup/restore of non-debuggable app data on Android 12+ without root.
 * 
 * The "temp-debug" technique:
 *   1. prepareTempDebug(pkg) — saves the original APK to /data/local/tmp/,
 *      patches android:debuggable="true" into its binary manifest, signs the
 *      patched APK with an ephemeral V1+V2 key, uninstalls (keeping data),
 *      and reinstalls the patched version. After this call, run-as <pkg> works.
 *   2. streamDataDir(pkg)  / restoreDataDir(pkg, pfd)
 *      — run-as <pkg> tar for backup and restore.
 *   3. restoreOriginal(pkg) — uninstalls (keeping data) and reinstalls the
 *      original APK from the saved copy. App data survives both round-trips.
 * 
 * Cross-device use:
 *   Device A: prepareTempDebug → streamDataDir → restoreOriginal → done.
 *   Device B: prepareTempDebug → restoreDataDir → restoreOriginal → done.
 *   Original APK (from streamOriginalApk) must be transferred separately.
 */
public interface IApkPatcher extends android.os.IInterface
{
  /** Default implementation for IApkPatcher. */
  public static class Default implements af.shizuku.server.IApkPatcher
  {
    /**
     * Patch the installed APK to be debuggable and reinstall it, preserving
     * all app data. After this succeeds, run-as <pkg> works.
     * 
     * Internally:
     *   • saves /data/app/<pkg>/base.apk to /data/local/tmp/splus_td/<pkg>_orig.apk
     *   • patches android:debuggable="true" in the binary manifest
     *   • signs with V1+V2 using an ephemeral key
     *   • pm uninstall --user 0 -k <pkg>
     *   • pm install <patched.apk>
     * 
     * Returns false if the package is not found, patching fails, or install fails.
     * Idempotent: calling twice is safe (returns true immediately if already patched).
     */
    @Override public boolean prepareTempDebug(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Stream the app's /data/data/<pkg>/ as a gzip-compressed tar archive.
     * Only valid after prepareTempDebug(). The tar is produced by:
     *   run-as <pkg> tar -czf - -C /data/data/<pkg> .
     * Returns null if the app is not in temp-debug state or run-as fails.
     */
    @Override public android.os.ParcelFileDescriptor streamDataDir(java.lang.String packageName) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Restore a gzip-compressed tar into /data/data/<pkg>/.
     * Only valid after prepareTempDebug(). Runs:
     *   run-as <pkg> tar -xzf - -C /data/data/<pkg>
     * Returns false if run-as fails or the tar extraction errors.
     */
    @Override public boolean restoreDataDir(java.lang.String packageName, android.os.ParcelFileDescriptor tarStream) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Restore the original APK after a temp-debug session.
     *   • pm uninstall --user 0 -k <pkg>   (data survives)
     *   • pm install <original.apk>          (original key, fresh install)
     * Removes temp files from /data/local/tmp/splus_td/.
     * Returns false if no original APK was saved or reinstall fails.
     */
    @Override public boolean restoreOriginal(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Stream the original APK (saved during prepareTempDebug) as a PFD.
     * Useful for including the APK in a cross-device backup set.
     * Returns null if prepareTempDebug has not been called yet.
     */
    @Override public android.os.ParcelFileDescriptor streamOriginalApk(java.lang.String packageName) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Return true if prepareTempDebug() has been called and restoreOriginal()
     * has not yet been called for this package.
     */
    @Override public boolean isTempDebugging(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Restore all packages left in temp-debug state (e.g., after a server crash).
     * Calls restoreOriginal() for each package in the temp-debug set.
     * Should be called on server startup.
     */
    @Override public void cleanupAllTempDebug() throws android.os.RemoteException
    {
    }
    @Override
    public android.os.IBinder asBinder() {
      return null;
    }
  }
  /** Local-side IPC implementation stub class. */
  public static abstract class Stub extends android.os.Binder implements af.shizuku.server.IApkPatcher
  {
    /** Construct the stub and attach it to the interface. */
    @SuppressWarnings("this-escape")
    public Stub()
    {
      this.attachInterface(this, DESCRIPTOR);
    }
    /**
     * Cast an IBinder object into an af.shizuku.server.IApkPatcher interface,
     * generating a proxy if needed.
     */
    public static af.shizuku.server.IApkPatcher asInterface(android.os.IBinder obj)
    {
      if ((obj==null)) {
        return null;
      }
      android.os.IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
      if (((iin!=null)&&(iin instanceof af.shizuku.server.IApkPatcher))) {
        return ((af.shizuku.server.IApkPatcher)iin);
      }
      return new af.shizuku.server.IApkPatcher.Stub.Proxy(obj);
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
        case TRANSACTION_prepareTempDebug:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.prepareTempDebug(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_streamDataDir:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          android.os.ParcelFileDescriptor _result = this.streamDataDir(_arg0);
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_restoreDataDir:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          android.os.ParcelFileDescriptor _arg1;
          _arg1 = _Parcel.readTypedObject(data, android.os.ParcelFileDescriptor.CREATOR);
          boolean _result = this.restoreDataDir(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_restoreOriginal:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.restoreOriginal(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_streamOriginalApk:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          android.os.ParcelFileDescriptor _result = this.streamOriginalApk(_arg0);
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_isTempDebugging:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.isTempDebugging(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_cleanupAllTempDebug:
        {
          this.cleanupAllTempDebug();
          reply.writeNoException();
          break;
        }
        default:
        {
          return super.onTransact(code, data, reply, flags);
        }
      }
      return true;
    }
    private static class Proxy implements af.shizuku.server.IApkPatcher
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
       * Patch the installed APK to be debuggable and reinstall it, preserving
       * all app data. After this succeeds, run-as <pkg> works.
       * 
       * Internally:
       *   • saves /data/app/<pkg>/base.apk to /data/local/tmp/splus_td/<pkg>_orig.apk
       *   • patches android:debuggable="true" in the binary manifest
       *   • signs with V1+V2 using an ephemeral key
       *   • pm uninstall --user 0 -k <pkg>
       *   • pm install <patched.apk>
       * 
       * Returns false if the package is not found, patching fails, or install fails.
       * Idempotent: calling twice is safe (returns true immediately if already patched).
       */
      @Override public boolean prepareTempDebug(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_prepareTempDebug, _data, _reply, 0);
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
       * Stream the app's /data/data/<pkg>/ as a gzip-compressed tar archive.
       * Only valid after prepareTempDebug(). The tar is produced by:
       *   run-as <pkg> tar -czf - -C /data/data/<pkg> .
       * Returns null if the app is not in temp-debug state or run-as fails.
       */
      @Override public android.os.ParcelFileDescriptor streamDataDir(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.ParcelFileDescriptor _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_streamDataDir, _data, _reply, 0);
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
       * Restore a gzip-compressed tar into /data/data/<pkg>/.
       * Only valid after prepareTempDebug(). Runs:
       *   run-as <pkg> tar -xzf - -C /data/data/<pkg>
       * Returns false if run-as fails or the tar extraction errors.
       */
      @Override public boolean restoreDataDir(java.lang.String packageName, android.os.ParcelFileDescriptor tarStream) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          _Parcel.writeTypedObject(_data, tarStream, 0);
          boolean _status = mRemote.transact(Stub.TRANSACTION_restoreDataDir, _data, _reply, 0);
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
       * Restore the original APK after a temp-debug session.
       *   • pm uninstall --user 0 -k <pkg>   (data survives)
       *   • pm install <original.apk>          (original key, fresh install)
       * Removes temp files from /data/local/tmp/splus_td/.
       * Returns false if no original APK was saved or reinstall fails.
       */
      @Override public boolean restoreOriginal(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_restoreOriginal, _data, _reply, 0);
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
       * Stream the original APK (saved during prepareTempDebug) as a PFD.
       * Useful for including the APK in a cross-device backup set.
       * Returns null if prepareTempDebug has not been called yet.
       */
      @Override public android.os.ParcelFileDescriptor streamOriginalApk(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.ParcelFileDescriptor _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_streamOriginalApk, _data, _reply, 0);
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
       * Return true if prepareTempDebug() has been called and restoreOriginal()
       * has not yet been called for this package.
       */
      @Override public boolean isTempDebugging(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_isTempDebugging, _data, _reply, 0);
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
       * Restore all packages left in temp-debug state (e.g., after a server crash).
       * Calls restoreOriginal() for each package in the temp-debug set.
       * Should be called on server startup.
       */
      @Override public void cleanupAllTempDebug() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_cleanupAllTempDebug, _data, _reply, 0);
          _reply.readException();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
      }
    }
    static final int TRANSACTION_prepareTempDebug = (android.os.IBinder.FIRST_CALL_TRANSACTION + 0);
    static final int TRANSACTION_streamDataDir = (android.os.IBinder.FIRST_CALL_TRANSACTION + 1);
    static final int TRANSACTION_restoreDataDir = (android.os.IBinder.FIRST_CALL_TRANSACTION + 2);
    static final int TRANSACTION_restoreOriginal = (android.os.IBinder.FIRST_CALL_TRANSACTION + 3);
    static final int TRANSACTION_streamOriginalApk = (android.os.IBinder.FIRST_CALL_TRANSACTION + 4);
    static final int TRANSACTION_isTempDebugging = (android.os.IBinder.FIRST_CALL_TRANSACTION + 5);
    static final int TRANSACTION_cleanupAllTempDebug = (android.os.IBinder.FIRST_CALL_TRANSACTION + 6);
  }
  /** @hide */
  public static final java.lang.String DESCRIPTOR = "af.shizuku.server.IApkPatcher";
  /**
   * Patch the installed APK to be debuggable and reinstall it, preserving
   * all app data. After this succeeds, run-as <pkg> works.
   * 
   * Internally:
   *   • saves /data/app/<pkg>/base.apk to /data/local/tmp/splus_td/<pkg>_orig.apk
   *   • patches android:debuggable="true" in the binary manifest
   *   • signs with V1+V2 using an ephemeral key
   *   • pm uninstall --user 0 -k <pkg>
   *   • pm install <patched.apk>
   * 
   * Returns false if the package is not found, patching fails, or install fails.
   * Idempotent: calling twice is safe (returns true immediately if already patched).
   */
  public boolean prepareTempDebug(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Stream the app's /data/data/<pkg>/ as a gzip-compressed tar archive.
   * Only valid after prepareTempDebug(). The tar is produced by:
   *   run-as <pkg> tar -czf - -C /data/data/<pkg> .
   * Returns null if the app is not in temp-debug state or run-as fails.
   */
  public android.os.ParcelFileDescriptor streamDataDir(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Restore a gzip-compressed tar into /data/data/<pkg>/.
   * Only valid after prepareTempDebug(). Runs:
   *   run-as <pkg> tar -xzf - -C /data/data/<pkg>
   * Returns false if run-as fails or the tar extraction errors.
   */
  public boolean restoreDataDir(java.lang.String packageName, android.os.ParcelFileDescriptor tarStream) throws android.os.RemoteException;
  /**
   * Restore the original APK after a temp-debug session.
   *   • pm uninstall --user 0 -k <pkg>   (data survives)
   *   • pm install <original.apk>          (original key, fresh install)
   * Removes temp files from /data/local/tmp/splus_td/.
   * Returns false if no original APK was saved or reinstall fails.
   */
  public boolean restoreOriginal(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Stream the original APK (saved during prepareTempDebug) as a PFD.
   * Useful for including the APK in a cross-device backup set.
   * Returns null if prepareTempDebug has not been called yet.
   */
  public android.os.ParcelFileDescriptor streamOriginalApk(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Return true if prepareTempDebug() has been called and restoreOriginal()
   * has not yet been called for this package.
   */
  public boolean isTempDebugging(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Restore all packages left in temp-debug state (e.g., after a server crash).
   * Calls restoreOriginal() for each package in the temp-debug set.
   * Should be called on server startup.
   */
  public void cleanupAllTempDebug() throws android.os.RemoteException;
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
  }
}
