/*
 * This file is auto-generated.  DO NOT MODIFY.
 * Using: aidl --lang=java -p/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/framework_types.aidl -I/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl -o/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/aidl_out /data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl/af/shizuku/server/IContinuityBridge.aidl
 *
 * DO NOT CHECK THIS FILE INTO A CODE TREE (e.g. git, etc..).
 * ALWAYS GENERATE THIS FILE FROM UPDATED AIDL COMPILER
 * AS A BUILD INTERMEDIATE ONLY. THIS IS NOT SOURCE CODE.
 */
package af.shizuku.server;
public interface IContinuityBridge extends android.os.IInterface
{
  /** Default implementation for IContinuityBridge. */
  public static class Default implements af.shizuku.server.IContinuityBridge
  {
    /** Sync a piece of data to another device running Shizuku+. */
    @Override public boolean syncData(java.lang.String targetDeviceId, java.lang.String key, android.os.Bundle data) throws android.os.RemoteException
    {
      return false;
    }
    /** Register a listener for incoming continuity events. */
    @Override public void registerContinuityListener(android.os.IBinder listener) throws android.os.RemoteException
    {
    }
    /** List nearby devices running Shizuku+ that are eligible for handoff. */
    @Override public java.util.List<java.lang.String> listEligibleDevices() throws android.os.RemoteException
    {
      return null;
    }
    /** Request a secure handoff of a task to another device. */
    @Override public boolean requestHandoff(java.lang.String targetDeviceId, android.os.Bundle taskState) throws android.os.RemoteException
    {
      return false;
    }
    @Override
    public android.os.IBinder asBinder() {
      return null;
    }
  }
  /** Local-side IPC implementation stub class. */
  public static abstract class Stub extends android.os.Binder implements af.shizuku.server.IContinuityBridge
  {
    /** Construct the stub and attach it to the interface. */
    @SuppressWarnings("this-escape")
    public Stub()
    {
      this.attachInterface(this, DESCRIPTOR);
    }
    /**
     * Cast an IBinder object into an af.shizuku.server.IContinuityBridge interface,
     * generating a proxy if needed.
     */
    public static af.shizuku.server.IContinuityBridge asInterface(android.os.IBinder obj)
    {
      if ((obj==null)) {
        return null;
      }
      android.os.IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
      if (((iin!=null)&&(iin instanceof af.shizuku.server.IContinuityBridge))) {
        return ((af.shizuku.server.IContinuityBridge)iin);
      }
      return new af.shizuku.server.IContinuityBridge.Stub.Proxy(obj);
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
        case TRANSACTION_syncData:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _arg1;
          _arg1 = data.readString();
          android.os.Bundle _arg2;
          _arg2 = _Parcel.readTypedObject(data, android.os.Bundle.CREATOR);
          boolean _result = this.syncData(_arg0, _arg1, _arg2);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_registerContinuityListener:
        {
          android.os.IBinder _arg0;
          _arg0 = data.readStrongBinder();
          this.registerContinuityListener(_arg0);
          reply.writeNoException();
          break;
        }
        case TRANSACTION_listEligibleDevices:
        {
          java.util.List<java.lang.String> _result = this.listEligibleDevices();
          reply.writeNoException();
          reply.writeStringList(_result);
          break;
        }
        case TRANSACTION_requestHandoff:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          android.os.Bundle _arg1;
          _arg1 = _Parcel.readTypedObject(data, android.os.Bundle.CREATOR);
          boolean _result = this.requestHandoff(_arg0, _arg1);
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
    private static class Proxy implements af.shizuku.server.IContinuityBridge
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
      /** Sync a piece of data to another device running Shizuku+. */
      @Override public boolean syncData(java.lang.String targetDeviceId, java.lang.String key, android.os.Bundle data) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(targetDeviceId);
          _data.writeString(key);
          _Parcel.writeTypedObject(_data, data, 0);
          boolean _status = mRemote.transact(Stub.TRANSACTION_syncData, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Register a listener for incoming continuity events. */
      @Override public void registerContinuityListener(android.os.IBinder listener) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeStrongBinder(listener);
          boolean _status = mRemote.transact(Stub.TRANSACTION_registerContinuityListener, _data, _reply, 0);
          _reply.readException();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
      }
      /** List nearby devices running Shizuku+ that are eligible for handoff. */
      @Override public java.util.List<java.lang.String> listEligibleDevices() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.util.List<java.lang.String> _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_listEligibleDevices, _data, _reply, 0);
          _reply.readException();
          _result = _reply.createStringArrayList();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Request a secure handoff of a task to another device. */
      @Override public boolean requestHandoff(java.lang.String targetDeviceId, android.os.Bundle taskState) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(targetDeviceId);
          _Parcel.writeTypedObject(_data, taskState, 0);
          boolean _status = mRemote.transact(Stub.TRANSACTION_requestHandoff, _data, _reply, 0);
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
    static final int TRANSACTION_syncData = (android.os.IBinder.FIRST_CALL_TRANSACTION + 0);
    static final int TRANSACTION_registerContinuityListener = (android.os.IBinder.FIRST_CALL_TRANSACTION + 1);
    static final int TRANSACTION_listEligibleDevices = (android.os.IBinder.FIRST_CALL_TRANSACTION + 2);
    static final int TRANSACTION_requestHandoff = (android.os.IBinder.FIRST_CALL_TRANSACTION + 3);
  }
  /** @hide */
  public static final java.lang.String DESCRIPTOR = "af.shizuku.server.IContinuityBridge";
  /** Sync a piece of data to another device running Shizuku+. */
  public boolean syncData(java.lang.String targetDeviceId, java.lang.String key, android.os.Bundle data) throws android.os.RemoteException;
  /** Register a listener for incoming continuity events. */
  public void registerContinuityListener(android.os.IBinder listener) throws android.os.RemoteException;
  /** List nearby devices running Shizuku+ that are eligible for handoff. */
  public java.util.List<java.lang.String> listEligibleDevices() throws android.os.RemoteException;
  /** Request a secure handoff of a task to another device. */
  public boolean requestHandoff(java.lang.String targetDeviceId, android.os.Bundle taskState) throws android.os.RemoteException;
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
