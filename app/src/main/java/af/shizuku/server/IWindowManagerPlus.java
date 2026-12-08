/*
 * This file is auto-generated.  DO NOT MODIFY.
 * Using: aidl --lang=java -p/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/framework_types.aidl -I/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl -o/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/aidl_out /data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl/af/shizuku/server/IWindowManagerPlus.aidl
 *
 * DO NOT CHECK THIS FILE INTO A CODE TREE (e.g. git, etc..).
 * ALWAYS GENERATE THIS FILE FROM UPDATED AIDL COMPILER
 * AS A BUILD INTERMEDIATE ONLY. THIS IS NOT SOURCE CODE.
 */
package af.shizuku.server;
public interface IWindowManagerPlus extends android.os.IInterface
{
  /** Default implementation for IWindowManagerPlus. */
  public static class Default implements af.shizuku.server.IWindowManagerPlus
  {
    /**
     * Force enable free-form resizing for a specific package,
     * bypassing the app's manifest restrictions.
     */
    @Override public void forceResizable(java.lang.String packageName, boolean enabled) throws android.os.RemoteException
    {
    }
    /** Pin a window to a specific region of the screen (Desktop Mode). */
    @Override public void pinToRegion(int taskId, android.graphics.Rect region) throws android.os.RemoteException
    {
    }
    /** Force an app into a system bubble. */
    @Override public void setAsBubble(int taskId, boolean enabled) throws android.os.RemoteException
    {
    }
    /** Configure the position and visibility of the Android 17 'Bubble Bar'. */
    @Override public void configureBubbleBar(android.os.Bundle settings) throws android.os.RemoteException
    {
    }
    /** Set a window as 'Always on Top' using privileged flags. */
    @Override public void setAlwaysOnTop(int taskId, boolean enabled) throws android.os.RemoteException
    {
    }
    /** Force immersive mode (hide bars) for the entire system or specific app. */
    @Override public void setImmersiveMode(boolean enabled) throws android.os.RemoteException
    {
    }
    /** Force high refresh rate (120Hz+) in Samsung DeX mode. */
    @Override public void setDexHighRefreshRate(boolean enabled) throws android.os.RemoteException
    {
    }
    /** Get a list of visible windows and their basic properties. */
    @Override public android.os.Bundle getVisibleWindows() throws android.os.RemoteException
    {
      return null;
    }
    @Override
    public android.os.IBinder asBinder() {
      return null;
    }
  }
  /** Local-side IPC implementation stub class. */
  public static abstract class Stub extends android.os.Binder implements af.shizuku.server.IWindowManagerPlus
  {
    /** Construct the stub and attach it to the interface. */
    @SuppressWarnings("this-escape")
    public Stub()
    {
      this.attachInterface(this, DESCRIPTOR);
    }
    /**
     * Cast an IBinder object into an af.shizuku.server.IWindowManagerPlus interface,
     * generating a proxy if needed.
     */
    public static af.shizuku.server.IWindowManagerPlus asInterface(android.os.IBinder obj)
    {
      if ((obj==null)) {
        return null;
      }
      android.os.IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
      if (((iin!=null)&&(iin instanceof af.shizuku.server.IWindowManagerPlus))) {
        return ((af.shizuku.server.IWindowManagerPlus)iin);
      }
      return new af.shizuku.server.IWindowManagerPlus.Stub.Proxy(obj);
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
        case TRANSACTION_forceResizable:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _arg1;
          _arg1 = (0!=data.readInt());
          this.forceResizable(_arg0, _arg1);
          reply.writeNoException();
          break;
        }
        case TRANSACTION_pinToRegion:
        {
          int _arg0;
          _arg0 = data.readInt();
          android.graphics.Rect _arg1;
          _arg1 = _Parcel.readTypedObject(data, android.graphics.Rect.CREATOR);
          this.pinToRegion(_arg0, _arg1);
          reply.writeNoException();
          break;
        }
        case TRANSACTION_setAsBubble:
        {
          int _arg0;
          _arg0 = data.readInt();
          boolean _arg1;
          _arg1 = (0!=data.readInt());
          this.setAsBubble(_arg0, _arg1);
          reply.writeNoException();
          break;
        }
        case TRANSACTION_configureBubbleBar:
        {
          android.os.Bundle _arg0;
          _arg0 = _Parcel.readTypedObject(data, android.os.Bundle.CREATOR);
          this.configureBubbleBar(_arg0);
          reply.writeNoException();
          break;
        }
        case TRANSACTION_setAlwaysOnTop:
        {
          int _arg0;
          _arg0 = data.readInt();
          boolean _arg1;
          _arg1 = (0!=data.readInt());
          this.setAlwaysOnTop(_arg0, _arg1);
          reply.writeNoException();
          break;
        }
        case TRANSACTION_setImmersiveMode:
        {
          boolean _arg0;
          _arg0 = (0!=data.readInt());
          this.setImmersiveMode(_arg0);
          reply.writeNoException();
          break;
        }
        case TRANSACTION_setDexHighRefreshRate:
        {
          boolean _arg0;
          _arg0 = (0!=data.readInt());
          this.setDexHighRefreshRate(_arg0);
          reply.writeNoException();
          break;
        }
        case TRANSACTION_getVisibleWindows:
        {
          android.os.Bundle _result = this.getVisibleWindows();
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
    private static class Proxy implements af.shizuku.server.IWindowManagerPlus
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
       * Force enable free-form resizing for a specific package,
       * bypassing the app's manifest restrictions.
       */
      @Override public void forceResizable(java.lang.String packageName, boolean enabled) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          _data.writeInt(((enabled)?(1):(0)));
          boolean _status = mRemote.transact(Stub.TRANSACTION_forceResizable, _data, _reply, 0);
          _reply.readException();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
      }
      /** Pin a window to a specific region of the screen (Desktop Mode). */
      @Override public void pinToRegion(int taskId, android.graphics.Rect region) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(taskId);
          _Parcel.writeTypedObject(_data, region, 0);
          boolean _status = mRemote.transact(Stub.TRANSACTION_pinToRegion, _data, _reply, 0);
          _reply.readException();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
      }
      /** Force an app into a system bubble. */
      @Override public void setAsBubble(int taskId, boolean enabled) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(taskId);
          _data.writeInt(((enabled)?(1):(0)));
          boolean _status = mRemote.transact(Stub.TRANSACTION_setAsBubble, _data, _reply, 0);
          _reply.readException();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
      }
      /** Configure the position and visibility of the Android 17 'Bubble Bar'. */
      @Override public void configureBubbleBar(android.os.Bundle settings) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _Parcel.writeTypedObject(_data, settings, 0);
          boolean _status = mRemote.transact(Stub.TRANSACTION_configureBubbleBar, _data, _reply, 0);
          _reply.readException();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
      }
      /** Set a window as 'Always on Top' using privileged flags. */
      @Override public void setAlwaysOnTop(int taskId, boolean enabled) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(taskId);
          _data.writeInt(((enabled)?(1):(0)));
          boolean _status = mRemote.transact(Stub.TRANSACTION_setAlwaysOnTop, _data, _reply, 0);
          _reply.readException();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
      }
      /** Force immersive mode (hide bars) for the entire system or specific app. */
      @Override public void setImmersiveMode(boolean enabled) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(((enabled)?(1):(0)));
          boolean _status = mRemote.transact(Stub.TRANSACTION_setImmersiveMode, _data, _reply, 0);
          _reply.readException();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
      }
      /** Force high refresh rate (120Hz+) in Samsung DeX mode. */
      @Override public void setDexHighRefreshRate(boolean enabled) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(((enabled)?(1):(0)));
          boolean _status = mRemote.transact(Stub.TRANSACTION_setDexHighRefreshRate, _data, _reply, 0);
          _reply.readException();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
      }
      /** Get a list of visible windows and their basic properties. */
      @Override public android.os.Bundle getVisibleWindows() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.Bundle _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getVisibleWindows, _data, _reply, 0);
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
    static final int TRANSACTION_forceResizable = (android.os.IBinder.FIRST_CALL_TRANSACTION + 0);
    static final int TRANSACTION_pinToRegion = (android.os.IBinder.FIRST_CALL_TRANSACTION + 1);
    static final int TRANSACTION_setAsBubble = (android.os.IBinder.FIRST_CALL_TRANSACTION + 2);
    static final int TRANSACTION_configureBubbleBar = (android.os.IBinder.FIRST_CALL_TRANSACTION + 3);
    static final int TRANSACTION_setAlwaysOnTop = (android.os.IBinder.FIRST_CALL_TRANSACTION + 4);
    static final int TRANSACTION_setImmersiveMode = (android.os.IBinder.FIRST_CALL_TRANSACTION + 5);
    static final int TRANSACTION_setDexHighRefreshRate = (android.os.IBinder.FIRST_CALL_TRANSACTION + 6);
    static final int TRANSACTION_getVisibleWindows = (android.os.IBinder.FIRST_CALL_TRANSACTION + 7);
  }
  /** @hide */
  public static final java.lang.String DESCRIPTOR = "af.shizuku.server.IWindowManagerPlus";
  /**
   * Force enable free-form resizing for a specific package,
   * bypassing the app's manifest restrictions.
   */
  public void forceResizable(java.lang.String packageName, boolean enabled) throws android.os.RemoteException;
  /** Pin a window to a specific region of the screen (Desktop Mode). */
  public void pinToRegion(int taskId, android.graphics.Rect region) throws android.os.RemoteException;
  /** Force an app into a system bubble. */
  public void setAsBubble(int taskId, boolean enabled) throws android.os.RemoteException;
  /** Configure the position and visibility of the Android 17 'Bubble Bar'. */
  public void configureBubbleBar(android.os.Bundle settings) throws android.os.RemoteException;
  /** Set a window as 'Always on Top' using privileged flags. */
  public void setAlwaysOnTop(int taskId, boolean enabled) throws android.os.RemoteException;
  /** Force immersive mode (hide bars) for the entire system or specific app. */
  public void setImmersiveMode(boolean enabled) throws android.os.RemoteException;
  /** Force high refresh rate (120Hz+) in Samsung DeX mode. */
  public void setDexHighRefreshRate(boolean enabled) throws android.os.RemoteException;
  /** Get a list of visible windows and their basic properties. */
  public android.os.Bundle getVisibleWindows() throws android.os.RemoteException;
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
