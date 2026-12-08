/*
 * This file is auto-generated.  DO NOT MODIFY.
 * Using: aidl --lang=java -p/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/framework_types.aidl -I/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl -o/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/aidl_out /data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl/af/shizuku/server/IAICorePlus.aidl
 *
 * DO NOT CHECK THIS FILE INTO A CODE TREE (e.g. git, etc..).
 * ALWAYS GENERATE THIS FILE FROM UPDATED AIDL COMPILER
 * AS A BUILD INTERMEDIATE ONLY. THIS IS NOT SOURCE CODE.
 */
package af.shizuku.server;
public interface IAICorePlus extends android.os.IInterface
{
  /** Default implementation for IAICorePlus. */
  public static class Default implements af.shizuku.server.IAICorePlus
  {
    /**
     * Get a color sample from any pixel on the screen.
     * Extension of the Android 17 EyeDropper API for privileged use.
     */
    @Override public int getPixelColor(int x, int y) throws android.os.RemoteException
    {
      return 0;
    }
    /** Schedule a high-priority task on the Neural Processing Unit (NPU). */
    @Override public android.os.Bundle scheduleNPULoad(android.os.Bundle taskData) throws android.os.RemoteException
    {
      return null;
    }
    /** Capture a privileged screenshot of a specific window/layer for AI analysis. */
    @Override public android.graphics.Bitmap captureLayer(int layerId) throws android.os.RemoteException
    {
      return null;
    }
    /** Get current system intelligence context (detected entities, screen text). */
    @Override public android.os.Bundle getSystemContext() throws android.os.RemoteException
    {
      return null;
    }
    /** Simulate a physical touch on the screen. */
    @Override public boolean simulateTouch(float x, float y) throws android.os.RemoteException
    {
      return false;
    }
    /** Simulate a swipe gesture on the screen. */
    @Override public boolean simulateSwipe(float x1, float y1, float x2, float y2, int duration) throws android.os.RemoteException
    {
      return false;
    }
    /** Simulate typing text input. */
    @Override public boolean simulateText(java.lang.String text) throws android.os.RemoteException
    {
      return false;
    }
    /** Get the current window hierarchy (UI elements and text) for AI parsing. */
    @Override public java.lang.String getWindowHierarchy() throws android.os.RemoteException
    {
      return null;
    }
    /** Get real-time server performance and diagnostic statistics. */
    @Override public android.os.Bundle getServerStats() throws android.os.RemoteException
    {
      return null;
    }
    @Override
    public android.os.IBinder asBinder() {
      return null;
    }
  }
  /** Local-side IPC implementation stub class. */
  public static abstract class Stub extends android.os.Binder implements af.shizuku.server.IAICorePlus
  {
    /** Construct the stub and attach it to the interface. */
    @SuppressWarnings("this-escape")
    public Stub()
    {
      this.attachInterface(this, DESCRIPTOR);
    }
    /**
     * Cast an IBinder object into an af.shizuku.server.IAICorePlus interface,
     * generating a proxy if needed.
     */
    public static af.shizuku.server.IAICorePlus asInterface(android.os.IBinder obj)
    {
      if ((obj==null)) {
        return null;
      }
      android.os.IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
      if (((iin!=null)&&(iin instanceof af.shizuku.server.IAICorePlus))) {
        return ((af.shizuku.server.IAICorePlus)iin);
      }
      return new af.shizuku.server.IAICorePlus.Stub.Proxy(obj);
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
        case TRANSACTION_getPixelColor:
        {
          int _arg0;
          _arg0 = data.readInt();
          int _arg1;
          _arg1 = data.readInt();
          int _result = this.getPixelColor(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(_result);
          break;
        }
        case TRANSACTION_scheduleNPULoad:
        {
          android.os.Bundle _arg0;
          _arg0 = _Parcel.readTypedObject(data, android.os.Bundle.CREATOR);
          android.os.Bundle _result = this.scheduleNPULoad(_arg0);
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_captureLayer:
        {
          int _arg0;
          _arg0 = data.readInt();
          android.graphics.Bitmap _result = this.captureLayer(_arg0);
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_getSystemContext:
        {
          android.os.Bundle _result = this.getSystemContext();
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_simulateTouch:
        {
          float _arg0;
          _arg0 = data.readFloat();
          float _arg1;
          _arg1 = data.readFloat();
          boolean _result = this.simulateTouch(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_simulateSwipe:
        {
          float _arg0;
          _arg0 = data.readFloat();
          float _arg1;
          _arg1 = data.readFloat();
          float _arg2;
          _arg2 = data.readFloat();
          float _arg3;
          _arg3 = data.readFloat();
          int _arg4;
          _arg4 = data.readInt();
          boolean _result = this.simulateSwipe(_arg0, _arg1, _arg2, _arg3, _arg4);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_simulateText:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.simulateText(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_getWindowHierarchy:
        {
          java.lang.String _result = this.getWindowHierarchy();
          reply.writeNoException();
          reply.writeString(_result);
          break;
        }
        case TRANSACTION_getServerStats:
        {
          android.os.Bundle _result = this.getServerStats();
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        default:
        {
          return super.onTransact(code, data, reply, flags);
        }
      }
      return true;
    }
    private static class Proxy implements af.shizuku.server.IAICorePlus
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
       * Get a color sample from any pixel on the screen.
       * Extension of the Android 17 EyeDropper API for privileged use.
       */
      @Override public int getPixelColor(int x, int y) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        int _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(x);
          _data.writeInt(y);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getPixelColor, _data, _reply, 0);
          _reply.readException();
          _result = _reply.readInt();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Schedule a high-priority task on the Neural Processing Unit (NPU). */
      @Override public android.os.Bundle scheduleNPULoad(android.os.Bundle taskData) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.Bundle _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _Parcel.writeTypedObject(_data, taskData, 0);
          boolean _status = mRemote.transact(Stub.TRANSACTION_scheduleNPULoad, _data, _reply, 0);
          _reply.readException();
          _result = _Parcel.readTypedObject(_reply, android.os.Bundle.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Capture a privileged screenshot of a specific window/layer for AI analysis. */
      @Override public android.graphics.Bitmap captureLayer(int layerId) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.graphics.Bitmap _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(layerId);
          boolean _status = mRemote.transact(Stub.TRANSACTION_captureLayer, _data, _reply, 0);
          _reply.readException();
          _result = _Parcel.readTypedObject(_reply, android.graphics.Bitmap.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Get current system intelligence context (detected entities, screen text). */
      @Override public android.os.Bundle getSystemContext() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.Bundle _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getSystemContext, _data, _reply, 0);
          _reply.readException();
          _result = _Parcel.readTypedObject(_reply, android.os.Bundle.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Simulate a physical touch on the screen. */
      @Override public boolean simulateTouch(float x, float y) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeFloat(x);
          _data.writeFloat(y);
          boolean _status = mRemote.transact(Stub.TRANSACTION_simulateTouch, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Simulate a swipe gesture on the screen. */
      @Override public boolean simulateSwipe(float x1, float y1, float x2, float y2, int duration) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeFloat(x1);
          _data.writeFloat(y1);
          _data.writeFloat(x2);
          _data.writeFloat(y2);
          _data.writeInt(duration);
          boolean _status = mRemote.transact(Stub.TRANSACTION_simulateSwipe, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Simulate typing text input. */
      @Override public boolean simulateText(java.lang.String text) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(text);
          boolean _status = mRemote.transact(Stub.TRANSACTION_simulateText, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Get the current window hierarchy (UI elements and text) for AI parsing. */
      @Override public java.lang.String getWindowHierarchy() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.lang.String _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getWindowHierarchy, _data, _reply, 0);
          _reply.readException();
          _result = _reply.readString();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Get real-time server performance and diagnostic statistics. */
      @Override public android.os.Bundle getServerStats() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.Bundle _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getServerStats, _data, _reply, 0);
          _reply.readException();
          _result = _Parcel.readTypedObject(_reply, android.os.Bundle.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
    }
    static final int TRANSACTION_getPixelColor = (android.os.IBinder.FIRST_CALL_TRANSACTION + 0);
    static final int TRANSACTION_scheduleNPULoad = (android.os.IBinder.FIRST_CALL_TRANSACTION + 1);
    static final int TRANSACTION_captureLayer = (android.os.IBinder.FIRST_CALL_TRANSACTION + 2);
    static final int TRANSACTION_getSystemContext = (android.os.IBinder.FIRST_CALL_TRANSACTION + 3);
    static final int TRANSACTION_simulateTouch = (android.os.IBinder.FIRST_CALL_TRANSACTION + 4);
    static final int TRANSACTION_simulateSwipe = (android.os.IBinder.FIRST_CALL_TRANSACTION + 5);
    static final int TRANSACTION_simulateText = (android.os.IBinder.FIRST_CALL_TRANSACTION + 6);
    static final int TRANSACTION_getWindowHierarchy = (android.os.IBinder.FIRST_CALL_TRANSACTION + 7);
    static final int TRANSACTION_getServerStats = (android.os.IBinder.FIRST_CALL_TRANSACTION + 8);
  }
  /** @hide */
  public static final java.lang.String DESCRIPTOR = "af.shizuku.server.IAICorePlus";
  /**
   * Get a color sample from any pixel on the screen.
   * Extension of the Android 17 EyeDropper API for privileged use.
   */
  public int getPixelColor(int x, int y) throws android.os.RemoteException;
  /** Schedule a high-priority task on the Neural Processing Unit (NPU). */
  public android.os.Bundle scheduleNPULoad(android.os.Bundle taskData) throws android.os.RemoteException;
  /** Capture a privileged screenshot of a specific window/layer for AI analysis. */
  public android.graphics.Bitmap captureLayer(int layerId) throws android.os.RemoteException;
  /** Get current system intelligence context (detected entities, screen text). */
  public android.os.Bundle getSystemContext() throws android.os.RemoteException;
  /** Simulate a physical touch on the screen. */
  public boolean simulateTouch(float x, float y) throws android.os.RemoteException;
  /** Simulate a swipe gesture on the screen. */
  public boolean simulateSwipe(float x1, float y1, float x2, float y2, int duration) throws android.os.RemoteException;
  /** Simulate typing text input. */
  public boolean simulateText(java.lang.String text) throws android.os.RemoteException;
  /** Get the current window hierarchy (UI elements and text) for AI parsing. */
  public java.lang.String getWindowHierarchy() throws android.os.RemoteException;
  /** Get real-time server performance and diagnostic statistics. */
  public android.os.Bundle getServerStats() throws android.os.RemoteException;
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
