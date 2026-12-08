/*
 * This file is auto-generated.  DO NOT MODIFY.
 * Using: aidl --lang=java -p/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/framework_types.aidl -I/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl -o/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/aidl_out /data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl/af/shizuku/server/IDisplayTunerPlus.aidl
 *
 * DO NOT CHECK THIS FILE INTO A CODE TREE (e.g. git, etc..).
 * ALWAYS GENERATE THIS FILE FROM UPDATED AIDL COMPILER
 * AS A BUILD INTERMEDIATE ONLY. THIS IS NOT SOURCE CODE.
 */
package af.shizuku.server;
/**
 * Privileged display configuration — override physical display resolution and
 * density (DPI) via the wm shell tool. Changes persist until explicitly reset
 * or the device reboots.
 * 
 * These are the same operations as `adb shell wm size/density`, exposed as a
 * clean IPC interface so apps running under Shizuku can control display layout
 * without needing ADB access themselves.
 */
public interface IDisplayTunerPlus extends android.os.IInterface
{
  /** Default implementation for IDisplayTunerPlus. */
  public static class Default implements af.shizuku.server.IDisplayTunerPlus
  {
    /**
     * Override the display resolution to width×height pixels.
     * Passing 0 for either dimension resets to device default.
     */
    @Override public boolean setDisplaySize(int width, int height) throws android.os.RemoteException
    {
      return false;
    }
    /** Clear any display size override and restore the physical default. */
    @Override public boolean resetDisplaySize() throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Override the display density (DPI).
     * Pass 0 to reset to the device default.
     */
    @Override public boolean setDisplayDensity(int dpi) throws android.os.RemoteException
    {
      return false;
    }
    /** Clear any density override and restore the physical default. */
    @Override public boolean resetDisplayDensity() throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Get current display size info.
     * Returns a Bundle with integer keys:
     *   "physical_width", "physical_height" — hardware resolution
     *   "width", "height"                   — effective (overridden if set)
     *   "has_override"                       — 1 if an override is active, 0 otherwise
     */
    @Override public android.os.Bundle getDisplaySize() throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Get current effective density in DPI.
     * Returns the override density if set, otherwise the physical density.
     */
    @Override public int getDisplayDensity() throws android.os.RemoteException
    {
      return 0;
    }
    /** Get physical (hardware) density in DPI, regardless of any override. */
    @Override public int getPhysicalDensity() throws android.os.RemoteException
    {
      return 0;
    }
    @Override
    public android.os.IBinder asBinder() {
      return null;
    }
  }
  /** Local-side IPC implementation stub class. */
  public static abstract class Stub extends android.os.Binder implements af.shizuku.server.IDisplayTunerPlus
  {
    /** Construct the stub and attach it to the interface. */
    @SuppressWarnings("this-escape")
    public Stub()
    {
      this.attachInterface(this, DESCRIPTOR);
    }
    /**
     * Cast an IBinder object into an af.shizuku.server.IDisplayTunerPlus interface,
     * generating a proxy if needed.
     */
    public static af.shizuku.server.IDisplayTunerPlus asInterface(android.os.IBinder obj)
    {
      if ((obj==null)) {
        return null;
      }
      android.os.IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
      if (((iin!=null)&&(iin instanceof af.shizuku.server.IDisplayTunerPlus))) {
        return ((af.shizuku.server.IDisplayTunerPlus)iin);
      }
      return new af.shizuku.server.IDisplayTunerPlus.Stub.Proxy(obj);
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
        case TRANSACTION_setDisplaySize:
        {
          int _arg0;
          _arg0 = data.readInt();
          int _arg1;
          _arg1 = data.readInt();
          boolean _result = this.setDisplaySize(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_resetDisplaySize:
        {
          boolean _result = this.resetDisplaySize();
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_setDisplayDensity:
        {
          int _arg0;
          _arg0 = data.readInt();
          boolean _result = this.setDisplayDensity(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_resetDisplayDensity:
        {
          boolean _result = this.resetDisplayDensity();
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_getDisplaySize:
        {
          android.os.Bundle _result = this.getDisplaySize();
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_getDisplayDensity:
        {
          int _result = this.getDisplayDensity();
          reply.writeNoException();
          reply.writeInt(_result);
          break;
        }
        case TRANSACTION_getPhysicalDensity:
        {
          int _result = this.getPhysicalDensity();
          reply.writeNoException();
          reply.writeInt(_result);
          break;
        }
        default:
        {
          return super.onTransact(code, data, reply, flags);
        }
      }
      return true;
    }
    private static class Proxy implements af.shizuku.server.IDisplayTunerPlus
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
       * Override the display resolution to width×height pixels.
       * Passing 0 for either dimension resets to device default.
       */
      @Override public boolean setDisplaySize(int width, int height) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(width);
          _data.writeInt(height);
          boolean _status = mRemote.transact(Stub.TRANSACTION_setDisplaySize, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Clear any display size override and restore the physical default. */
      @Override public boolean resetDisplaySize() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_resetDisplaySize, _data, _reply, 0);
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
       * Override the display density (DPI).
       * Pass 0 to reset to the device default.
       */
      @Override public boolean setDisplayDensity(int dpi) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(dpi);
          boolean _status = mRemote.transact(Stub.TRANSACTION_setDisplayDensity, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Clear any density override and restore the physical default. */
      @Override public boolean resetDisplayDensity() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_resetDisplayDensity, _data, _reply, 0);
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
       * Get current display size info.
       * Returns a Bundle with integer keys:
       *   "physical_width", "physical_height" — hardware resolution
       *   "width", "height"                   — effective (overridden if set)
       *   "has_override"                       — 1 if an override is active, 0 otherwise
       */
      @Override public android.os.Bundle getDisplaySize() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.Bundle _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getDisplaySize, _data, _reply, 0);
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
       * Get current effective density in DPI.
       * Returns the override density if set, otherwise the physical density.
       */
      @Override public int getDisplayDensity() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        int _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getDisplayDensity, _data, _reply, 0);
          _reply.readException();
          _result = _reply.readInt();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Get physical (hardware) density in DPI, regardless of any override. */
      @Override public int getPhysicalDensity() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        int _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getPhysicalDensity, _data, _reply, 0);
          _reply.readException();
          _result = _reply.readInt();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
    }
    static final int TRANSACTION_setDisplaySize = (android.os.IBinder.FIRST_CALL_TRANSACTION + 0);
    static final int TRANSACTION_resetDisplaySize = (android.os.IBinder.FIRST_CALL_TRANSACTION + 1);
    static final int TRANSACTION_setDisplayDensity = (android.os.IBinder.FIRST_CALL_TRANSACTION + 2);
    static final int TRANSACTION_resetDisplayDensity = (android.os.IBinder.FIRST_CALL_TRANSACTION + 3);
    static final int TRANSACTION_getDisplaySize = (android.os.IBinder.FIRST_CALL_TRANSACTION + 4);
    static final int TRANSACTION_getDisplayDensity = (android.os.IBinder.FIRST_CALL_TRANSACTION + 5);
    static final int TRANSACTION_getPhysicalDensity = (android.os.IBinder.FIRST_CALL_TRANSACTION + 6);
  }
  /** @hide */
  public static final java.lang.String DESCRIPTOR = "af.shizuku.server.IDisplayTunerPlus";
  /**
   * Override the display resolution to width×height pixels.
   * Passing 0 for either dimension resets to device default.
   */
  public boolean setDisplaySize(int width, int height) throws android.os.RemoteException;
  /** Clear any display size override and restore the physical default. */
  public boolean resetDisplaySize() throws android.os.RemoteException;
  /**
   * Override the display density (DPI).
   * Pass 0 to reset to the device default.
   */
  public boolean setDisplayDensity(int dpi) throws android.os.RemoteException;
  /** Clear any density override and restore the physical default. */
  public boolean resetDisplayDensity() throws android.os.RemoteException;
  /**
   * Get current display size info.
   * Returns a Bundle with integer keys:
   *   "physical_width", "physical_height" — hardware resolution
   *   "width", "height"                   — effective (overridden if set)
   *   "has_override"                       — 1 if an override is active, 0 otherwise
   */
  public android.os.Bundle getDisplaySize() throws android.os.RemoteException;
  /**
   * Get current effective density in DPI.
   * Returns the override density if set, otherwise the physical density.
   */
  public int getDisplayDensity() throws android.os.RemoteException;
  /** Get physical (hardware) density in DPI, regardless of any override. */
  public int getPhysicalDensity() throws android.os.RemoteException;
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
