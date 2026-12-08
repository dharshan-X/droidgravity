/*
 * This file is auto-generated.  DO NOT MODIFY.
 * Using: aidl --lang=java -p/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/framework_types.aidl -I/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl -o/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/aidl_out /data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl/af/shizuku/server/IOverlayManagerPlus.aidl
 *
 * DO NOT CHECK THIS FILE INTO A CODE TREE (e.g. git, etc..).
 * ALWAYS GENERATE THIS FILE FROM UPDATED AIDL COMPILER
 * AS A BUILD INTERMEDIATE ONLY. THIS IS NOT SOURCE CODE.
 */
package af.shizuku.server;
public interface IOverlayManagerPlus extends android.os.IInterface
{
  /** Default implementation for IOverlayManagerPlus. */
  public static class Default implements af.shizuku.server.IOverlayManagerPlus
  {
    /** Enable or disable a specific system overlay. */
    @Override public boolean setOverlayEnabled(java.lang.String packageName, boolean enabled) throws android.os.RemoteException
    {
      return false;
    }
    /** Change the priority of an overlay. */
    @Override public boolean setHighestPriority(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    /** List all installed overlays and their states. */
    @Override public java.util.List<java.lang.String> getAllOverlays() throws android.os.RemoteException
    {
      return null;
    }
    /** Inject a dynamic resource overlay (Android 12+). */
    @Override public boolean injectResourceOverlay(java.lang.String targetPackage, java.lang.String resourceName, int type, java.lang.String value) throws android.os.RemoteException
    {
      return false;
    }
    /** [Ghost Bridge] Prepares an OverlayFS shadow mount for rootless system modification simulation. */
    @Override public boolean prepareShadowMount(java.lang.String callingPackage, java.lang.String partition) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * [Samsung One UI 7+] Write `current_sec_active_themepackage` to the system settings table.
     * 
     * On One UI 7+ (Android 15 / API 35+) Samsung shows a mandatory setup wizard the first time
     * a theme package is activated. Writing this setting before (or right after) enabling overlays
     * bypasses that flow entirely. Pass the overlay/theme package name that is being activated, or
     * pass null / empty string to clear the setting and reset to the default state.
     * 
     * No-op (returns true) on non-Samsung devices.
     */
    @Override public boolean setActiveThemePackage(java.lang.String packageName) throws android.os.RemoteException
    {
      return false;
    }
    @Override
    public android.os.IBinder asBinder() {
      return null;
    }
  }
  /** Local-side IPC implementation stub class. */
  public static abstract class Stub extends android.os.Binder implements af.shizuku.server.IOverlayManagerPlus
  {
    /** Construct the stub and attach it to the interface. */
    @SuppressWarnings("this-escape")
    public Stub()
    {
      this.attachInterface(this, DESCRIPTOR);
    }
    /**
     * Cast an IBinder object into an af.shizuku.server.IOverlayManagerPlus interface,
     * generating a proxy if needed.
     */
    public static af.shizuku.server.IOverlayManagerPlus asInterface(android.os.IBinder obj)
    {
      if ((obj==null)) {
        return null;
      }
      android.os.IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
      if (((iin!=null)&&(iin instanceof af.shizuku.server.IOverlayManagerPlus))) {
        return ((af.shizuku.server.IOverlayManagerPlus)iin);
      }
      return new af.shizuku.server.IOverlayManagerPlus.Stub.Proxy(obj);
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
        case TRANSACTION_setOverlayEnabled:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _arg1;
          _arg1 = (0!=data.readInt());
          boolean _result = this.setOverlayEnabled(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_setHighestPriority:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.setHighestPriority(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_getAllOverlays:
        {
          java.util.List<java.lang.String> _result = this.getAllOverlays();
          reply.writeNoException();
          reply.writeStringList(_result);
          break;
        }
        case TRANSACTION_injectResourceOverlay:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _arg1;
          _arg1 = data.readString();
          int _arg2;
          _arg2 = data.readInt();
          java.lang.String _arg3;
          _arg3 = data.readString();
          boolean _result = this.injectResourceOverlay(_arg0, _arg1, _arg2, _arg3);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_prepareShadowMount:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _arg1;
          _arg1 = data.readString();
          boolean _result = this.prepareShadowMount(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_setActiveThemePackage:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.setActiveThemePackage(_arg0);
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
    private static class Proxy implements af.shizuku.server.IOverlayManagerPlus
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
      /** Enable or disable a specific system overlay. */
      @Override public boolean setOverlayEnabled(java.lang.String packageName, boolean enabled) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          _data.writeInt(((enabled)?(1):(0)));
          boolean _status = mRemote.transact(Stub.TRANSACTION_setOverlayEnabled, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Change the priority of an overlay. */
      @Override public boolean setHighestPriority(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_setHighestPriority, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** List all installed overlays and their states. */
      @Override public java.util.List<java.lang.String> getAllOverlays() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.util.List<java.lang.String> _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getAllOverlays, _data, _reply, 0);
          _reply.readException();
          _result = _reply.createStringArrayList();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Inject a dynamic resource overlay (Android 12+). */
      @Override public boolean injectResourceOverlay(java.lang.String targetPackage, java.lang.String resourceName, int type, java.lang.String value) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(targetPackage);
          _data.writeString(resourceName);
          _data.writeInt(type);
          _data.writeString(value);
          boolean _status = mRemote.transact(Stub.TRANSACTION_injectResourceOverlay, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** [Ghost Bridge] Prepares an OverlayFS shadow mount for rootless system modification simulation. */
      @Override public boolean prepareShadowMount(java.lang.String callingPackage, java.lang.String partition) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(callingPackage);
          _data.writeString(partition);
          boolean _status = mRemote.transact(Stub.TRANSACTION_prepareShadowMount, _data, _reply, 0);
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
       * [Samsung One UI 7+] Write `current_sec_active_themepackage` to the system settings table.
       * 
       * On One UI 7+ (Android 15 / API 35+) Samsung shows a mandatory setup wizard the first time
       * a theme package is activated. Writing this setting before (or right after) enabling overlays
       * bypasses that flow entirely. Pass the overlay/theme package name that is being activated, or
       * pass null / empty string to clear the setting and reset to the default state.
       * 
       * No-op (returns true) on non-Samsung devices.
       */
      @Override public boolean setActiveThemePackage(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_setActiveThemePackage, _data, _reply, 0);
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
    static final int TRANSACTION_setOverlayEnabled = (android.os.IBinder.FIRST_CALL_TRANSACTION + 0);
    static final int TRANSACTION_setHighestPriority = (android.os.IBinder.FIRST_CALL_TRANSACTION + 1);
    static final int TRANSACTION_getAllOverlays = (android.os.IBinder.FIRST_CALL_TRANSACTION + 2);
    static final int TRANSACTION_injectResourceOverlay = (android.os.IBinder.FIRST_CALL_TRANSACTION + 3);
    static final int TRANSACTION_prepareShadowMount = (android.os.IBinder.FIRST_CALL_TRANSACTION + 4);
    static final int TRANSACTION_setActiveThemePackage = (android.os.IBinder.FIRST_CALL_TRANSACTION + 5);
  }
  /** @hide */
  public static final java.lang.String DESCRIPTOR = "af.shizuku.server.IOverlayManagerPlus";
  /** Enable or disable a specific system overlay. */
  public boolean setOverlayEnabled(java.lang.String packageName, boolean enabled) throws android.os.RemoteException;
  /** Change the priority of an overlay. */
  public boolean setHighestPriority(java.lang.String packageName) throws android.os.RemoteException;
  /** List all installed overlays and their states. */
  public java.util.List<java.lang.String> getAllOverlays() throws android.os.RemoteException;
  /** Inject a dynamic resource overlay (Android 12+). */
  public boolean injectResourceOverlay(java.lang.String targetPackage, java.lang.String resourceName, int type, java.lang.String value) throws android.os.RemoteException;
  /** [Ghost Bridge] Prepares an OverlayFS shadow mount for rootless system modification simulation. */
  public boolean prepareShadowMount(java.lang.String callingPackage, java.lang.String partition) throws android.os.RemoteException;
  /**
   * [Samsung One UI 7+] Write `current_sec_active_themepackage` to the system settings table.
   * 
   * On One UI 7+ (Android 15 / API 35+) Samsung shows a mandatory setup wizard the first time
   * a theme package is activated. Writing this setting before (or right after) enabling overlays
   * bypasses that flow entirely. Pass the overlay/theme package name that is being activated, or
   * pass null / empty string to clear the setting and reset to the default state.
   * 
   * No-op (returns true) on non-Samsung devices.
   */
  public boolean setActiveThemePackage(java.lang.String packageName) throws android.os.RemoteException;
}
