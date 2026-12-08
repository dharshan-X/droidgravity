/*
 * This file is auto-generated.  DO NOT MODIFY.
 * Using: aidl --lang=java -p/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/framework_types.aidl -I/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl -o/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/aidl_out /data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl/af/shizuku/server/IStorageProxy.aidl
 *
 * DO NOT CHECK THIS FILE INTO A CODE TREE (e.g. git, etc..).
 * ALWAYS GENERATE THIS FILE FROM UPDATED AIDL COMPILER
 * AS A BUILD INTERMEDIATE ONLY. THIS IS NOT SOURCE CODE.
 */
package af.shizuku.server;
public interface IStorageProxy extends android.os.IInterface
{
  /** Default implementation for IStorageProxy. */
  public static class Default implements af.shizuku.server.IStorageProxy
  {
    /**
     * Open a file at the given path with the specified mode.
     * Requires biometric or user confirmation for sensitive paths.
     */
    @Override public android.os.ParcelFileDescriptor openFile(java.lang.String path, int mode) throws android.os.RemoteException
    {
      return null;
    }
    /** Check if a path exists. */
    @Override public boolean exists(java.lang.String path) throws android.os.RemoteException
    {
      return false;
    }
    /** List files in a directory. */
    @Override public java.util.List<java.lang.String> listFiles(java.lang.String path) throws android.os.RemoteException
    {
      return null;
    }
    /** Delete a file or empty directory at the given path. */
    @Override public boolean delete(java.lang.String path) throws android.os.RemoteException
    {
      return false;
    }
    /** Get file information. */
    @Override public android.os.Bundle getFileInfo(java.lang.String path) throws android.os.RemoteException
    {
      return null;
    }
    /** Create a directory at the given path. */
    @Override public boolean mkdir(java.lang.String path) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Copy a file from srcPath to destPath server-side.
     * Falls back to run-as <pkg> for /data/data/<pkg>/ paths on debuggable apps.
     * Returns false if the source is inaccessible or the copy fails.
     */
    @Override public boolean copyFile(java.lang.String srcPath, java.lang.String destPath) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Open a file at the given content:// URI using the shell 'content read' command.
     * Useful for reading files from app FileProviders without direct filesystem access.
     * Returns null if the URI is not readable.
     */
    @Override public android.os.ParcelFileDescriptor openContentUri(java.lang.String contentUri) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Create a gzip-compressed tar archive of dirPath and stream it through a pipe.
     * If packageContext is non-null and the target is a debuggable app's /data/data
     * directory, uses run-as <packageContext> to access it.
     * Returns a readable ParcelFileDescriptor to the tar stream, or null on failure.
     */
    @Override public android.os.ParcelFileDescriptor tarDirectory(java.lang.String dirPath, java.lang.String packageContext) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Restore a tar archive (optionally compressed) into destDirPath.
     * If packageContext is non-null and the target is an app's /data/data or /data/user
     * directory in ADB mode (UID 2000), uses run-as <packageContext> to extract directly
     * into the app sandbox as the app UID, bypassing the need for root chown/SELinux fixes.
     * Returns true on success, false on failure.
     */
    @Override public boolean restoreTarDirectory(java.lang.String destDirPath, java.lang.String packageContext, android.os.ParcelFileDescriptor tarPfd) throws android.os.RemoteException
    {
      return false;
    }
    @Override
    public android.os.IBinder asBinder() {
      return null;
    }
  }
  /** Local-side IPC implementation stub class. */
  public static abstract class Stub extends android.os.Binder implements af.shizuku.server.IStorageProxy
  {
    /** Construct the stub and attach it to the interface. */
    @SuppressWarnings("this-escape")
    public Stub()
    {
      this.attachInterface(this, DESCRIPTOR);
    }
    /**
     * Cast an IBinder object into an af.shizuku.server.IStorageProxy interface,
     * generating a proxy if needed.
     */
    public static af.shizuku.server.IStorageProxy asInterface(android.os.IBinder obj)
    {
      if ((obj==null)) {
        return null;
      }
      android.os.IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
      if (((iin!=null)&&(iin instanceof af.shizuku.server.IStorageProxy))) {
        return ((af.shizuku.server.IStorageProxy)iin);
      }
      return new af.shizuku.server.IStorageProxy.Stub.Proxy(obj);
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
        case TRANSACTION_openFile:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          int _arg1;
          _arg1 = data.readInt();
          android.os.ParcelFileDescriptor _result = this.openFile(_arg0, _arg1);
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_exists:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.exists(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_listFiles:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.util.List<java.lang.String> _result = this.listFiles(_arg0);
          reply.writeNoException();
          reply.writeStringList(_result);
          break;
        }
        case TRANSACTION_delete:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.delete(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_getFileInfo:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          android.os.Bundle _result = this.getFileInfo(_arg0);
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_mkdir:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.mkdir(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_copyFile:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _arg1;
          _arg1 = data.readString();
          boolean _result = this.copyFile(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_openContentUri:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          android.os.ParcelFileDescriptor _result = this.openContentUri(_arg0);
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_tarDirectory:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _arg1;
          _arg1 = data.readString();
          android.os.ParcelFileDescriptor _result = this.tarDirectory(_arg0, _arg1);
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_restoreTarDirectory:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _arg1;
          _arg1 = data.readString();
          android.os.ParcelFileDescriptor _arg2;
          _arg2 = _Parcel.readTypedObject(data, android.os.ParcelFileDescriptor.CREATOR);
          boolean _result = this.restoreTarDirectory(_arg0, _arg1, _arg2);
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
    private static class Proxy implements af.shizuku.server.IStorageProxy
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
       * Open a file at the given path with the specified mode.
       * Requires biometric or user confirmation for sensitive paths.
       */
      @Override public android.os.ParcelFileDescriptor openFile(java.lang.String path, int mode) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.ParcelFileDescriptor _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(path);
          _data.writeInt(mode);
          boolean _status = mRemote.transact(Stub.TRANSACTION_openFile, _data, _reply, 0);
          _reply.readException();
          _result = _Parcel.readTypedObject(_reply, android.os.ParcelFileDescriptor.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Check if a path exists. */
      @Override public boolean exists(java.lang.String path) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(path);
          boolean _status = mRemote.transact(Stub.TRANSACTION_exists, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** List files in a directory. */
      @Override public java.util.List<java.lang.String> listFiles(java.lang.String path) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.util.List<java.lang.String> _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(path);
          boolean _status = mRemote.transact(Stub.TRANSACTION_listFiles, _data, _reply, 0);
          _reply.readException();
          _result = _reply.createStringArrayList();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Delete a file or empty directory at the given path. */
      @Override public boolean delete(java.lang.String path) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(path);
          boolean _status = mRemote.transact(Stub.TRANSACTION_delete, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Get file information. */
      @Override public android.os.Bundle getFileInfo(java.lang.String path) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.Bundle _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(path);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getFileInfo, _data, _reply, 0);
          _reply.readException();
          _result = _Parcel.readTypedObject(_reply, android.os.Bundle.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Create a directory at the given path. */
      @Override public boolean mkdir(java.lang.String path) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(path);
          boolean _status = mRemote.transact(Stub.TRANSACTION_mkdir, _data, _reply, 0);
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
       * Copy a file from srcPath to destPath server-side.
       * Falls back to run-as <pkg> for /data/data/<pkg>/ paths on debuggable apps.
       * Returns false if the source is inaccessible or the copy fails.
       */
      @Override public boolean copyFile(java.lang.String srcPath, java.lang.String destPath) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(srcPath);
          _data.writeString(destPath);
          boolean _status = mRemote.transact(Stub.TRANSACTION_copyFile, _data, _reply, 0);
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
       * Open a file at the given content:// URI using the shell 'content read' command.
       * Useful for reading files from app FileProviders without direct filesystem access.
       * Returns null if the URI is not readable.
       */
      @Override public android.os.ParcelFileDescriptor openContentUri(java.lang.String contentUri) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.ParcelFileDescriptor _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(contentUri);
          boolean _status = mRemote.transact(Stub.TRANSACTION_openContentUri, _data, _reply, 0);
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
       * Create a gzip-compressed tar archive of dirPath and stream it through a pipe.
       * If packageContext is non-null and the target is a debuggable app's /data/data
       * directory, uses run-as <packageContext> to access it.
       * Returns a readable ParcelFileDescriptor to the tar stream, or null on failure.
       */
      @Override public android.os.ParcelFileDescriptor tarDirectory(java.lang.String dirPath, java.lang.String packageContext) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.ParcelFileDescriptor _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(dirPath);
          _data.writeString(packageContext);
          boolean _status = mRemote.transact(Stub.TRANSACTION_tarDirectory, _data, _reply, 0);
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
       * Restore a tar archive (optionally compressed) into destDirPath.
       * If packageContext is non-null and the target is an app's /data/data or /data/user
       * directory in ADB mode (UID 2000), uses run-as <packageContext> to extract directly
       * into the app sandbox as the app UID, bypassing the need for root chown/SELinux fixes.
       * Returns true on success, false on failure.
       */
      @Override public boolean restoreTarDirectory(java.lang.String destDirPath, java.lang.String packageContext, android.os.ParcelFileDescriptor tarPfd) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(destDirPath);
          _data.writeString(packageContext);
          _Parcel.writeTypedObject(_data, tarPfd, 0);
          boolean _status = mRemote.transact(Stub.TRANSACTION_restoreTarDirectory, _data, _reply, 0);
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
    static final int TRANSACTION_openFile = (android.os.IBinder.FIRST_CALL_TRANSACTION + 0);
    static final int TRANSACTION_exists = (android.os.IBinder.FIRST_CALL_TRANSACTION + 1);
    static final int TRANSACTION_listFiles = (android.os.IBinder.FIRST_CALL_TRANSACTION + 2);
    static final int TRANSACTION_delete = (android.os.IBinder.FIRST_CALL_TRANSACTION + 3);
    static final int TRANSACTION_getFileInfo = (android.os.IBinder.FIRST_CALL_TRANSACTION + 4);
    static final int TRANSACTION_mkdir = (android.os.IBinder.FIRST_CALL_TRANSACTION + 5);
    static final int TRANSACTION_copyFile = (android.os.IBinder.FIRST_CALL_TRANSACTION + 6);
    static final int TRANSACTION_openContentUri = (android.os.IBinder.FIRST_CALL_TRANSACTION + 7);
    static final int TRANSACTION_tarDirectory = (android.os.IBinder.FIRST_CALL_TRANSACTION + 8);
    static final int TRANSACTION_restoreTarDirectory = (android.os.IBinder.FIRST_CALL_TRANSACTION + 9);
  }
  /** @hide */
  public static final java.lang.String DESCRIPTOR = "af.shizuku.server.IStorageProxy";
  /**
   * Open a file at the given path with the specified mode.
   * Requires biometric or user confirmation for sensitive paths.
   */
  public android.os.ParcelFileDescriptor openFile(java.lang.String path, int mode) throws android.os.RemoteException;
  /** Check if a path exists. */
  public boolean exists(java.lang.String path) throws android.os.RemoteException;
  /** List files in a directory. */
  public java.util.List<java.lang.String> listFiles(java.lang.String path) throws android.os.RemoteException;
  /** Delete a file or empty directory at the given path. */
  public boolean delete(java.lang.String path) throws android.os.RemoteException;
  /** Get file information. */
  public android.os.Bundle getFileInfo(java.lang.String path) throws android.os.RemoteException;
  /** Create a directory at the given path. */
  public boolean mkdir(java.lang.String path) throws android.os.RemoteException;
  /**
   * Copy a file from srcPath to destPath server-side.
   * Falls back to run-as <pkg> for /data/data/<pkg>/ paths on debuggable apps.
   * Returns false if the source is inaccessible or the copy fails.
   */
  public boolean copyFile(java.lang.String srcPath, java.lang.String destPath) throws android.os.RemoteException;
  /**
   * Open a file at the given content:// URI using the shell 'content read' command.
   * Useful for reading files from app FileProviders without direct filesystem access.
   * Returns null if the URI is not readable.
   */
  public android.os.ParcelFileDescriptor openContentUri(java.lang.String contentUri) throws android.os.RemoteException;
  /**
   * Create a gzip-compressed tar archive of dirPath and stream it through a pipe.
   * If packageContext is non-null and the target is a debuggable app's /data/data
   * directory, uses run-as <packageContext> to access it.
   * Returns a readable ParcelFileDescriptor to the tar stream, or null on failure.
   */
  public android.os.ParcelFileDescriptor tarDirectory(java.lang.String dirPath, java.lang.String packageContext) throws android.os.RemoteException;
  /**
   * Restore a tar archive (optionally compressed) into destDirPath.
   * If packageContext is non-null and the target is an app's /data/data or /data/user
   * directory in ADB mode (UID 2000), uses run-as <packageContext> to extract directly
   * into the app sandbox as the app UID, bypassing the need for root chown/SELinux fixes.
   * Returns true on success, false on failure.
   */
  public boolean restoreTarDirectory(java.lang.String destDirPath, java.lang.String packageContext, android.os.ParcelFileDescriptor tarPfd) throws android.os.RemoteException;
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
