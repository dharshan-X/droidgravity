/*
 * This file is auto-generated.  DO NOT MODIFY.
 * Using: aidl --lang=java -p/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/framework_types.aidl -I/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl -o/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/aidl_out /data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl/af/shizuku/server/IActivityManagerPlus.aidl
 *
 * DO NOT CHECK THIS FILE INTO A CODE TREE (e.g. git, etc..).
 * ALWAYS GENERATE THIS FILE FROM UPDATED AIDL COMPILER
 * AS A BUILD INTERMEDIATE ONLY. THIS IS NOT SOURCE CODE.
 */
package af.shizuku.server;
public interface IActivityManagerPlus extends android.os.IInterface
{
  /** Default implementation for IActivityManagerPlus. */
  public static class Default implements af.shizuku.server.IActivityManagerPlus
  {
    /** Force stop a package and clear its background tasks deeply. */
    @Override public boolean deepForceStop(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    /** Set the standby bucket for an app (e.g., ACTIVE, WORKING_SET, FREQUENT, RARE, RESTRICTED). */
    @Override public boolean setAppStandbyBucket(java.lang.String packageName, int bucket) throws android.os.RemoteException
    {
      return false;
    }
    /** Kill all background processes for memory optimization. */
    @Override public boolean killAllBackgroundProcesses() throws android.os.RemoteException
    {
      return false;
    }
    /** Freeze (disable) an application. */
    @Override public boolean freezeApp(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    /** Unfreeze (enable) an application. */
    @Override public boolean unfreezeApp(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    /** Check if an application is currently frozen (disabled). */
    @Override public boolean isAppFrozen(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    /** Set the maximum number of background processes the system should maintain. */
    @Override public void setAppProcessLimit(int limit) throws android.os.RemoteException
    {
    }
    /** Get a list of currently running processes with their importance. */
    @Override public java.util.List<java.lang.String> getRunningProcesses() throws android.os.RemoteException
    {
      return null;
    }
    /** Clear the cache of a specific application. */
    @Override public boolean clearAppCache(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    /** Clear all data of a specific application. */
    @Override public boolean clearAppData(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    @Override
    public android.os.IBinder asBinder() {
      return null;
    }
  }
  /** Local-side IPC implementation stub class. */
  public static abstract class Stub extends android.os.Binder implements af.shizuku.server.IActivityManagerPlus
  {
    /** Construct the stub and attach it to the interface. */
    @SuppressWarnings("this-escape")
    public Stub()
    {
      this.attachInterface(this, DESCRIPTOR);
    }
    /**
     * Cast an IBinder object into an af.shizuku.server.IActivityManagerPlus interface,
     * generating a proxy if needed.
     */
    public static af.shizuku.server.IActivityManagerPlus asInterface(android.os.IBinder obj)
    {
      if ((obj==null)) {
        return null;
      }
      android.os.IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
      if (((iin!=null)&&(iin instanceof af.shizuku.server.IActivityManagerPlus))) {
        return ((af.shizuku.server.IActivityManagerPlus)iin);
      }
      return new af.shizuku.server.IActivityManagerPlus.Stub.Proxy(obj);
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
        case TRANSACTION_deepForceStop:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.deepForceStop(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_setAppStandbyBucket:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          int _arg1;
          _arg1 = data.readInt();
          boolean _result = this.setAppStandbyBucket(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_killAllBackgroundProcesses:
        {
          boolean _result = this.killAllBackgroundProcesses();
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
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
        case TRANSACTION_setAppProcessLimit:
        {
          int _arg0;
          _arg0 = data.readInt();
          this.setAppProcessLimit(_arg0);
          reply.writeNoException();
          break;
        }
        case TRANSACTION_getRunningProcesses:
        {
          java.util.List<java.lang.String> _result = this.getRunningProcesses();
          reply.writeNoException();
          reply.writeStringList(_result);
          break;
        }
        case TRANSACTION_clearAppCache:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.clearAppCache(_arg0);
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
        default:
        {
          return super.onTransact(code, data, reply, flags);
        }
      }
      return true;
    }
    private static class Proxy implements af.shizuku.server.IActivityManagerPlus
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
      /** Force stop a package and clear its background tasks deeply. */
      @Override public boolean deepForceStop(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_deepForceStop, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Set the standby bucket for an app (e.g., ACTIVE, WORKING_SET, FREQUENT, RARE, RESTRICTED). */
      @Override public boolean setAppStandbyBucket(java.lang.String packageName, int bucket) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          _data.writeInt(bucket);
          boolean _status = mRemote.transact(Stub.TRANSACTION_setAppStandbyBucket, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Kill all background processes for memory optimization. */
      @Override public boolean killAllBackgroundProcesses() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_killAllBackgroundProcesses, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Freeze (disable) an application. */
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
      /** Unfreeze (enable) an application. */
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
      /** Check if an application is currently frozen (disabled). */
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
      /** Set the maximum number of background processes the system should maintain. */
      @Override public void setAppProcessLimit(int limit) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(limit);
          boolean _status = mRemote.transact(Stub.TRANSACTION_setAppProcessLimit, _data, _reply, 0);
          _reply.readException();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
      }
      /** Get a list of currently running processes with their importance. */
      @Override public java.util.List<java.lang.String> getRunningProcesses() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.util.List<java.lang.String> _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getRunningProcesses, _data, _reply, 0);
          _reply.readException();
          _result = _reply.createStringArrayList();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Clear the cache of a specific application. */
      @Override public boolean clearAppCache(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_clearAppCache, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Clear all data of a specific application. */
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
    }
    static final int TRANSACTION_deepForceStop = (android.os.IBinder.FIRST_CALL_TRANSACTION + 0);
    static final int TRANSACTION_setAppStandbyBucket = (android.os.IBinder.FIRST_CALL_TRANSACTION + 1);
    static final int TRANSACTION_killAllBackgroundProcesses = (android.os.IBinder.FIRST_CALL_TRANSACTION + 2);
    static final int TRANSACTION_freezeApp = (android.os.IBinder.FIRST_CALL_TRANSACTION + 3);
    static final int TRANSACTION_unfreezeApp = (android.os.IBinder.FIRST_CALL_TRANSACTION + 4);
    static final int TRANSACTION_isAppFrozen = (android.os.IBinder.FIRST_CALL_TRANSACTION + 5);
    static final int TRANSACTION_setAppProcessLimit = (android.os.IBinder.FIRST_CALL_TRANSACTION + 6);
    static final int TRANSACTION_getRunningProcesses = (android.os.IBinder.FIRST_CALL_TRANSACTION + 7);
    static final int TRANSACTION_clearAppCache = (android.os.IBinder.FIRST_CALL_TRANSACTION + 8);
    static final int TRANSACTION_clearAppData = (android.os.IBinder.FIRST_CALL_TRANSACTION + 9);
  }
  /** @hide */
  public static final java.lang.String DESCRIPTOR = "af.shizuku.server.IActivityManagerPlus";
  /** Force stop a package and clear its background tasks deeply. */
  public boolean deepForceStop(java.lang.String packageName) throws android.os.RemoteException;
  /** Set the standby bucket for an app (e.g., ACTIVE, WORKING_SET, FREQUENT, RARE, RESTRICTED). */
  public boolean setAppStandbyBucket(java.lang.String packageName, int bucket) throws android.os.RemoteException;
  /** Kill all background processes for memory optimization. */
  public boolean killAllBackgroundProcesses() throws android.os.RemoteException;
  /** Freeze (disable) an application. */
  public boolean freezeApp(java.lang.String packageName) throws android.os.RemoteException;
  /** Unfreeze (enable) an application. */
  public boolean unfreezeApp(java.lang.String packageName) throws android.os.RemoteException;
  /** Check if an application is currently frozen (disabled). */
  public boolean isAppFrozen(java.lang.String packageName) throws android.os.RemoteException;
  /** Set the maximum number of background processes the system should maintain. */
  public void setAppProcessLimit(int limit) throws android.os.RemoteException;
  /** Get a list of currently running processes with their importance. */
  public java.util.List<java.lang.String> getRunningProcesses() throws android.os.RemoteException;
  /** Clear the cache of a specific application. */
  public boolean clearAppCache(java.lang.String packageName) throws android.os.RemoteException;
  /** Clear all data of a specific application. */
  public boolean clearAppData(java.lang.String packageName) throws android.os.RemoteException;
}
