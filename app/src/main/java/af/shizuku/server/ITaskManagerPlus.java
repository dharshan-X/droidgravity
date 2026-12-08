/*
 * This file is auto-generated.  DO NOT MODIFY.
 * Using: aidl --lang=java -p/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/framework_types.aidl -I/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl -o/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/aidl_out /data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl/af/shizuku/server/ITaskManagerPlus.aidl
 *
 * DO NOT CHECK THIS FILE INTO A CODE TREE (e.g. git, etc..).
 * ALWAYS GENERATE THIS FILE FROM UPDATED AIDL COMPILER
 * AS A BUILD INTERMEDIATE ONLY. THIS IS NOT SOURCE CODE.
 */
package af.shizuku.server;
/**
 * Recent-tasks access for launchers and task switchers. Result Bundle keys are public
 * constants in rikka.shizuku.ShizukuPlusAPI.Tasks.
 */
public interface ITaskManagerPlus extends android.os.IInterface
{
  /** Default implementation for ITaskManagerPlus. */
  public static class Default implements af.shizuku.server.ITaskManagerPlus
  {
    /**
     * Recent tasks of the calling app's user, newest first. {@code flags} are
     * ActivityManager.RECENT_* flags; RECENT_IGNORE_UNAVAILABLE is always applied.
     * Bundle: int[] "taskIds" and String[] "components" (flattened ComponentName, parallel
     * arrays). Empty Bundle on failure.
     */
    @Override public android.os.Bundle getRecentTasks(int maxNum, int flags) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * The task's last screenshot as a HardwareBuffer (Parcelable) under "buffer".
     * Empty Bundle if there is none. The caller owns and must close the buffer.
     */
    @Override public android.os.Bundle getTaskThumbnail(int taskId) throws android.os.RemoteException
    {
      return null;
    }
    /** Brings a recent task to the front. {@code options} may be an ActivityOptions Bundle. */
    @Override public boolean startTaskFromRecents(int taskId, android.os.Bundle options) throws android.os.RemoteException
    {
      return false;
    }
    /** Removes the task from recents and finishes its activities. Never touches accounts. */
    @Override public boolean removeTask(int taskId) throws android.os.RemoteException
    {
      return false;
    }
    @Override
    public android.os.IBinder asBinder() {
      return null;
    }
  }
  /** Local-side IPC implementation stub class. */
  public static abstract class Stub extends android.os.Binder implements af.shizuku.server.ITaskManagerPlus
  {
    /** Construct the stub and attach it to the interface. */
    @SuppressWarnings("this-escape")
    public Stub()
    {
      this.attachInterface(this, DESCRIPTOR);
    }
    /**
     * Cast an IBinder object into an af.shizuku.server.ITaskManagerPlus interface,
     * generating a proxy if needed.
     */
    public static af.shizuku.server.ITaskManagerPlus asInterface(android.os.IBinder obj)
    {
      if ((obj==null)) {
        return null;
      }
      android.os.IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
      if (((iin!=null)&&(iin instanceof af.shizuku.server.ITaskManagerPlus))) {
        return ((af.shizuku.server.ITaskManagerPlus)iin);
      }
      return new af.shizuku.server.ITaskManagerPlus.Stub.Proxy(obj);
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
        case TRANSACTION_getRecentTasks:
        {
          int _arg0;
          _arg0 = data.readInt();
          int _arg1;
          _arg1 = data.readInt();
          android.os.Bundle _result = this.getRecentTasks(_arg0, _arg1);
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_getTaskThumbnail:
        {
          int _arg0;
          _arg0 = data.readInt();
          android.os.Bundle _result = this.getTaskThumbnail(_arg0);
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_startTaskFromRecents:
        {
          int _arg0;
          _arg0 = data.readInt();
          android.os.Bundle _arg1;
          _arg1 = _Parcel.readTypedObject(data, android.os.Bundle.CREATOR);
          boolean _result = this.startTaskFromRecents(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_removeTask:
        {
          int _arg0;
          _arg0 = data.readInt();
          boolean _result = this.removeTask(_arg0);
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
    private static class Proxy implements af.shizuku.server.ITaskManagerPlus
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
       * Recent tasks of the calling app's user, newest first. {@code flags} are
       * ActivityManager.RECENT_* flags; RECENT_IGNORE_UNAVAILABLE is always applied.
       * Bundle: int[] "taskIds" and String[] "components" (flattened ComponentName, parallel
       * arrays). Empty Bundle on failure.
       */
      @Override public android.os.Bundle getRecentTasks(int maxNum, int flags) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.Bundle _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(maxNum);
          _data.writeInt(flags);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getRecentTasks, _data, _reply, 0);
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
       * The task's last screenshot as a HardwareBuffer (Parcelable) under "buffer".
       * Empty Bundle if there is none. The caller owns and must close the buffer.
       */
      @Override public android.os.Bundle getTaskThumbnail(int taskId) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.Bundle _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(taskId);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getTaskThumbnail, _data, _reply, 0);
          _reply.readException();
          _result = _Parcel.readTypedObject(_reply, android.os.Bundle.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Brings a recent task to the front. {@code options} may be an ActivityOptions Bundle. */
      @Override public boolean startTaskFromRecents(int taskId, android.os.Bundle options) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(taskId);
          _Parcel.writeTypedObject(_data, options, 0);
          boolean _status = mRemote.transact(Stub.TRANSACTION_startTaskFromRecents, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Removes the task from recents and finishes its activities. Never touches accounts. */
      @Override public boolean removeTask(int taskId) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(taskId);
          boolean _status = mRemote.transact(Stub.TRANSACTION_removeTask, _data, _reply, 0);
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
    static final int TRANSACTION_getRecentTasks = (android.os.IBinder.FIRST_CALL_TRANSACTION + 0);
    static final int TRANSACTION_getTaskThumbnail = (android.os.IBinder.FIRST_CALL_TRANSACTION + 1);
    static final int TRANSACTION_startTaskFromRecents = (android.os.IBinder.FIRST_CALL_TRANSACTION + 2);
    static final int TRANSACTION_removeTask = (android.os.IBinder.FIRST_CALL_TRANSACTION + 3);
  }
  /** @hide */
  public static final java.lang.String DESCRIPTOR = "af.shizuku.server.ITaskManagerPlus";
  /**
   * Recent tasks of the calling app's user, newest first. {@code flags} are
   * ActivityManager.RECENT_* flags; RECENT_IGNORE_UNAVAILABLE is always applied.
   * Bundle: int[] "taskIds" and String[] "components" (flattened ComponentName, parallel
   * arrays). Empty Bundle on failure.
   */
  public android.os.Bundle getRecentTasks(int maxNum, int flags) throws android.os.RemoteException;
  /**
   * The task's last screenshot as a HardwareBuffer (Parcelable) under "buffer".
   * Empty Bundle if there is none. The caller owns and must close the buffer.
   */
  public android.os.Bundle getTaskThumbnail(int taskId) throws android.os.RemoteException;
  /** Brings a recent task to the front. {@code options} may be an ActivityOptions Bundle. */
  public boolean startTaskFromRecents(int taskId, android.os.Bundle options) throws android.os.RemoteException;
  /** Removes the task from recents and finishes its activities. Never touches accounts. */
  public boolean removeTask(int taskId) throws android.os.RemoteException;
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
