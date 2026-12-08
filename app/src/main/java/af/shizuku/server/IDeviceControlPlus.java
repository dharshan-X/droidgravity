/*
 * This file is auto-generated.  DO NOT MODIFY.
 * Using: aidl --lang=java -p/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/framework_types.aidl -I/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl -o/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/aidl_out /data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl/af/shizuku/server/IDeviceControlPlus.aidl
 *
 * DO NOT CHECK THIS FILE INTO A CODE TREE (e.g. git, etc..).
 * ALWAYS GENERATE THIS FILE FROM UPDATED AIDL COMPILER
 * AS A BUILD INTERMEDIATE ONLY. THIS IS NOT SOURCE CODE.
 */
package af.shizuku.server;
/**
 * Device-level control operations accessible from uid 2000 (ADB/shell).
 * 
 * Covers everything that `adb shell svc / settings / media` commands expose but that
 * previously had no clean IPC interface in ShizukuPlus:
 * 
 *   - Connectivity toggles  (airplane, WiFi, BT, mobile data, NFC)
 *   - USB function switching (MTP, ADB, charging, RNDIS)
 *   - Power lifecycle       (reboot with optional reason, shutdown)
 *   - Display comfort       (brightness level, auto-brightness, screen timeout, auto-rotate)
 *   - Audio                 (per-stream volume get/set)
 *   - System appearance     (font scale, animation scales)
 *   - Settings convenience  (put/get any system|secure|global key)
 * 
 * Shell (uid 2000) can perform all of these without root because:
 *   - WRITE_SETTINGS / WRITE_SECURE_SETTINGS are shell install-time grants
 *   - `svc` commands delegate to system services the shell is already authorised to call
 *   - `reboot` and `svc power shutdown` require no special permission for uid 2000
 */
public interface IDeviceControlPlus extends android.os.IInterface
{
  /** Default implementation for IDeviceControlPlus. */
  public static class Default implements af.shizuku.server.IDeviceControlPlus
  {
    // ── Connectivity ──────────────────────────────────────────────────────────
    /**
     * Enable or disable airplane mode.
     * Uses 'settings put global airplane_mode_on' + broadcasts AIRPLANE_MODE intent.
     */
    @Override public boolean setAirplaneModeEnabled(boolean enabled) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Enable or disable WiFi radio.
     * Uses 'svc wifi enable|disable'.
     */
    @Override public boolean setWifiEnabled(boolean enabled) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Enable or disable Bluetooth adapter.
     * Uses 'svc bluetooth enable|disable'.
     */
    @Override public boolean setBluetoothEnabled(boolean enabled) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Enable or disable mobile data.
     * Uses 'svc data enable|disable'.
     */
    @Override public boolean setMobileDataEnabled(boolean enabled) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Enable or disable NFC adapter.
     * Uses 'svc nfc enable|disable'.
     */
    @Override public boolean setNfcEnabled(boolean enabled) throws android.os.RemoteException
    {
      return false;
    }
    // ── USB ───────────────────────────────────────────────────────────────────
    /**
     * Switch the USB function.
     * Valid values: "mtp", "adb", "charging", "none", "rndis", "midi".
     * Uses 'svc usb setFunctions <function>'.
     */
    @Override public boolean setUsbFunction(java.lang.String function) throws android.os.RemoteException
    {
      return false;
    }
    // ── Power ─────────────────────────────────────────────────────────────────
    /**
     * Reboot the device.
     * reason: null = normal reboot; "recovery", "bootloader", "fastboot", "edl" for modes.
     * Uses the 'reboot' binary or PowerManager binder.
     */
    @Override public boolean reboot(java.lang.String reason) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Shut down the device.
     * Uses 'svc power shutdown'.
     */
    @Override public boolean shutdown() throws android.os.RemoteException
    {
      return false;
    }
    // ── Display ───────────────────────────────────────────────────────────────
    /**
     * Set screen brightness level (0-255).
     * Also disables auto-brightness to make the setting take immediate effect.
     * Uses 'settings put system screen_brightness'.
     */
    @Override public boolean setScreenBrightness(int level) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Enable or disable adaptive (auto) brightness.
     * Uses 'settings put system screen_brightness_mode 1|0'.
     */
    @Override public boolean setAutoBrightnessEnabled(boolean enabled) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Set screen-off timeout in milliseconds (e.g. 30000 = 30 s, -1 = never).
     * Uses 'settings put system screen_off_timeout'.
     */
    @Override public boolean setScreenTimeout(int ms) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Enable or disable auto-rotate (accelerometer-based rotation).
     * Uses 'settings put system accelerometer_rotation 1|0'.
     */
    @Override public boolean setAutoRotateEnabled(boolean enabled) throws android.os.RemoteException
    {
      return false;
    }
    // ── Audio ─────────────────────────────────────────────────────────────────
    /**
     * Set the volume level for an audio stream.
     * stream: AudioManager.STREAM_* (0=VOICE_CALL, 1=SYSTEM, 2=RING, 3=MUSIC,
     *         4=ALARM, 5=NOTIFICATION).
     * Uses 'media volume --stream <s> --set <level>'.
     */
    @Override public boolean setStreamVolume(int stream, int level) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Get the current volume level for an audio stream.
     * Returns -1 on failure.
     * Uses 'media volume --stream <s> --get'.
     */
    @Override public int getStreamVolume(int stream) throws android.os.RemoteException
    {
      return 0;
    }
    // ── System Appearance ─────────────────────────────────────────────────────
    /**
     * Override the system font scale (e.g. 0.85, 1.0, 1.15, 1.3).
     * Uses 'settings put system font_scale'.
     */
    @Override public boolean setFontScale(float scale) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Enable or disable all animation scales (window, transition, animator).
     * Disabling (false) sets all three global scales to 0 — matches what Developer
     * Options "Disable animations" does. Enabling (true) restores them to 1.0.
     * Uses 'settings put global window_animation_scale / transition_animation_scale /
     * animator_duration_scale'.
     */
    @Override public boolean setAnimationsEnabled(boolean enabled) throws android.os.RemoteException
    {
      return false;
    }
    // ── Settings convenience ──────────────────────────────────────────────────
    /**
     * Write a single settings key.
     * namespace: "system", "secure", or "global".
     * Uses 'settings put <namespace> <key> <value>'.
     * Shell has WRITE_SETTINGS + WRITE_SECURE_SETTINGS.
     */
    @Override public boolean putSetting(java.lang.String namespace, java.lang.String key, java.lang.String value) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Read a single settings key.
     * namespace: "system", "secure", or "global".
     * Uses 'settings get <namespace> <key>'.
     * Returns null if the key does not exist or the call fails.
     */
    @Override public java.lang.String getSetting(java.lang.String namespace, java.lang.String key) throws android.os.RemoteException
    {
      return null;
    }
    @Override
    public android.os.IBinder asBinder() {
      return null;
    }
  }
  /** Local-side IPC implementation stub class. */
  public static abstract class Stub extends android.os.Binder implements af.shizuku.server.IDeviceControlPlus
  {
    /** Construct the stub and attach it to the interface. */
    @SuppressWarnings("this-escape")
    public Stub()
    {
      this.attachInterface(this, DESCRIPTOR);
    }
    /**
     * Cast an IBinder object into an af.shizuku.server.IDeviceControlPlus interface,
     * generating a proxy if needed.
     */
    public static af.shizuku.server.IDeviceControlPlus asInterface(android.os.IBinder obj)
    {
      if ((obj==null)) {
        return null;
      }
      android.os.IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
      if (((iin!=null)&&(iin instanceof af.shizuku.server.IDeviceControlPlus))) {
        return ((af.shizuku.server.IDeviceControlPlus)iin);
      }
      return new af.shizuku.server.IDeviceControlPlus.Stub.Proxy(obj);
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
        case TRANSACTION_setAirplaneModeEnabled:
        {
          boolean _arg0;
          _arg0 = (0!=data.readInt());
          boolean _result = this.setAirplaneModeEnabled(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_setWifiEnabled:
        {
          boolean _arg0;
          _arg0 = (0!=data.readInt());
          boolean _result = this.setWifiEnabled(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_setBluetoothEnabled:
        {
          boolean _arg0;
          _arg0 = (0!=data.readInt());
          boolean _result = this.setBluetoothEnabled(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_setMobileDataEnabled:
        {
          boolean _arg0;
          _arg0 = (0!=data.readInt());
          boolean _result = this.setMobileDataEnabled(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_setNfcEnabled:
        {
          boolean _arg0;
          _arg0 = (0!=data.readInt());
          boolean _result = this.setNfcEnabled(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_setUsbFunction:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.setUsbFunction(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_reboot:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.reboot(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_shutdown:
        {
          boolean _result = this.shutdown();
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_setScreenBrightness:
        {
          int _arg0;
          _arg0 = data.readInt();
          boolean _result = this.setScreenBrightness(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_setAutoBrightnessEnabled:
        {
          boolean _arg0;
          _arg0 = (0!=data.readInt());
          boolean _result = this.setAutoBrightnessEnabled(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_setScreenTimeout:
        {
          int _arg0;
          _arg0 = data.readInt();
          boolean _result = this.setScreenTimeout(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_setAutoRotateEnabled:
        {
          boolean _arg0;
          _arg0 = (0!=data.readInt());
          boolean _result = this.setAutoRotateEnabled(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_setStreamVolume:
        {
          int _arg0;
          _arg0 = data.readInt();
          int _arg1;
          _arg1 = data.readInt();
          boolean _result = this.setStreamVolume(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_getStreamVolume:
        {
          int _arg0;
          _arg0 = data.readInt();
          int _result = this.getStreamVolume(_arg0);
          reply.writeNoException();
          reply.writeInt(_result);
          break;
        }
        case TRANSACTION_setFontScale:
        {
          float _arg0;
          _arg0 = data.readFloat();
          boolean _result = this.setFontScale(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_setAnimationsEnabled:
        {
          boolean _arg0;
          _arg0 = (0!=data.readInt());
          boolean _result = this.setAnimationsEnabled(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_putSetting:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _arg1;
          _arg1 = data.readString();
          java.lang.String _arg2;
          _arg2 = data.readString();
          boolean _result = this.putSetting(_arg0, _arg1, _arg2);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_getSetting:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _arg1;
          _arg1 = data.readString();
          java.lang.String _result = this.getSetting(_arg0, _arg1);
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
    private static class Proxy implements af.shizuku.server.IDeviceControlPlus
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
      // ── Connectivity ──────────────────────────────────────────────────────────
      /**
       * Enable or disable airplane mode.
       * Uses 'settings put global airplane_mode_on' + broadcasts AIRPLANE_MODE intent.
       */
      @Override public boolean setAirplaneModeEnabled(boolean enabled) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(((enabled)?(1):(0)));
          boolean _status = mRemote.transact(Stub.TRANSACTION_setAirplaneModeEnabled, _data, _reply, 0);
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
       * Enable or disable WiFi radio.
       * Uses 'svc wifi enable|disable'.
       */
      @Override public boolean setWifiEnabled(boolean enabled) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(((enabled)?(1):(0)));
          boolean _status = mRemote.transact(Stub.TRANSACTION_setWifiEnabled, _data, _reply, 0);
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
       * Enable or disable Bluetooth adapter.
       * Uses 'svc bluetooth enable|disable'.
       */
      @Override public boolean setBluetoothEnabled(boolean enabled) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(((enabled)?(1):(0)));
          boolean _status = mRemote.transact(Stub.TRANSACTION_setBluetoothEnabled, _data, _reply, 0);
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
       * Enable or disable mobile data.
       * Uses 'svc data enable|disable'.
       */
      @Override public boolean setMobileDataEnabled(boolean enabled) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(((enabled)?(1):(0)));
          boolean _status = mRemote.transact(Stub.TRANSACTION_setMobileDataEnabled, _data, _reply, 0);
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
       * Enable or disable NFC adapter.
       * Uses 'svc nfc enable|disable'.
       */
      @Override public boolean setNfcEnabled(boolean enabled) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(((enabled)?(1):(0)));
          boolean _status = mRemote.transact(Stub.TRANSACTION_setNfcEnabled, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── USB ───────────────────────────────────────────────────────────────────
      /**
       * Switch the USB function.
       * Valid values: "mtp", "adb", "charging", "none", "rndis", "midi".
       * Uses 'svc usb setFunctions <function>'.
       */
      @Override public boolean setUsbFunction(java.lang.String function) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(function);
          boolean _status = mRemote.transact(Stub.TRANSACTION_setUsbFunction, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── Power ─────────────────────────────────────────────────────────────────
      /**
       * Reboot the device.
       * reason: null = normal reboot; "recovery", "bootloader", "fastboot", "edl" for modes.
       * Uses the 'reboot' binary or PowerManager binder.
       */
      @Override public boolean reboot(java.lang.String reason) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(reason);
          boolean _status = mRemote.transact(Stub.TRANSACTION_reboot, _data, _reply, 0);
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
       * Shut down the device.
       * Uses 'svc power shutdown'.
       */
      @Override public boolean shutdown() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_shutdown, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── Display ───────────────────────────────────────────────────────────────
      /**
       * Set screen brightness level (0-255).
       * Also disables auto-brightness to make the setting take immediate effect.
       * Uses 'settings put system screen_brightness'.
       */
      @Override public boolean setScreenBrightness(int level) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(level);
          boolean _status = mRemote.transact(Stub.TRANSACTION_setScreenBrightness, _data, _reply, 0);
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
       * Enable or disable adaptive (auto) brightness.
       * Uses 'settings put system screen_brightness_mode 1|0'.
       */
      @Override public boolean setAutoBrightnessEnabled(boolean enabled) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(((enabled)?(1):(0)));
          boolean _status = mRemote.transact(Stub.TRANSACTION_setAutoBrightnessEnabled, _data, _reply, 0);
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
       * Set screen-off timeout in milliseconds (e.g. 30000 = 30 s, -1 = never).
       * Uses 'settings put system screen_off_timeout'.
       */
      @Override public boolean setScreenTimeout(int ms) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(ms);
          boolean _status = mRemote.transact(Stub.TRANSACTION_setScreenTimeout, _data, _reply, 0);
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
       * Enable or disable auto-rotate (accelerometer-based rotation).
       * Uses 'settings put system accelerometer_rotation 1|0'.
       */
      @Override public boolean setAutoRotateEnabled(boolean enabled) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(((enabled)?(1):(0)));
          boolean _status = mRemote.transact(Stub.TRANSACTION_setAutoRotateEnabled, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── Audio ─────────────────────────────────────────────────────────────────
      /**
       * Set the volume level for an audio stream.
       * stream: AudioManager.STREAM_* (0=VOICE_CALL, 1=SYSTEM, 2=RING, 3=MUSIC,
       *         4=ALARM, 5=NOTIFICATION).
       * Uses 'media volume --stream <s> --set <level>'.
       */
      @Override public boolean setStreamVolume(int stream, int level) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(stream);
          _data.writeInt(level);
          boolean _status = mRemote.transact(Stub.TRANSACTION_setStreamVolume, _data, _reply, 0);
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
       * Get the current volume level for an audio stream.
       * Returns -1 on failure.
       * Uses 'media volume --stream <s> --get'.
       */
      @Override public int getStreamVolume(int stream) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        int _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(stream);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getStreamVolume, _data, _reply, 0);
          _reply.readException();
          _result = _reply.readInt();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── System Appearance ─────────────────────────────────────────────────────
      /**
       * Override the system font scale (e.g. 0.85, 1.0, 1.15, 1.3).
       * Uses 'settings put system font_scale'.
       */
      @Override public boolean setFontScale(float scale) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeFloat(scale);
          boolean _status = mRemote.transact(Stub.TRANSACTION_setFontScale, _data, _reply, 0);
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
       * Enable or disable all animation scales (window, transition, animator).
       * Disabling (false) sets all three global scales to 0 — matches what Developer
       * Options "Disable animations" does. Enabling (true) restores them to 1.0.
       * Uses 'settings put global window_animation_scale / transition_animation_scale /
       * animator_duration_scale'.
       */
      @Override public boolean setAnimationsEnabled(boolean enabled) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(((enabled)?(1):(0)));
          boolean _status = mRemote.transact(Stub.TRANSACTION_setAnimationsEnabled, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── Settings convenience ──────────────────────────────────────────────────
      /**
       * Write a single settings key.
       * namespace: "system", "secure", or "global".
       * Uses 'settings put <namespace> <key> <value>'.
       * Shell has WRITE_SETTINGS + WRITE_SECURE_SETTINGS.
       */
      @Override public boolean putSetting(java.lang.String namespace, java.lang.String key, java.lang.String value) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(namespace);
          _data.writeString(key);
          _data.writeString(value);
          boolean _status = mRemote.transact(Stub.TRANSACTION_putSetting, _data, _reply, 0);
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
       * Read a single settings key.
       * namespace: "system", "secure", or "global".
       * Uses 'settings get <namespace> <key>'.
       * Returns null if the key does not exist or the call fails.
       */
      @Override public java.lang.String getSetting(java.lang.String namespace, java.lang.String key) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.lang.String _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(namespace);
          _data.writeString(key);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getSetting, _data, _reply, 0);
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
    static final int TRANSACTION_setAirplaneModeEnabled = (android.os.IBinder.FIRST_CALL_TRANSACTION + 0);
    static final int TRANSACTION_setWifiEnabled = (android.os.IBinder.FIRST_CALL_TRANSACTION + 1);
    static final int TRANSACTION_setBluetoothEnabled = (android.os.IBinder.FIRST_CALL_TRANSACTION + 2);
    static final int TRANSACTION_setMobileDataEnabled = (android.os.IBinder.FIRST_CALL_TRANSACTION + 3);
    static final int TRANSACTION_setNfcEnabled = (android.os.IBinder.FIRST_CALL_TRANSACTION + 4);
    static final int TRANSACTION_setUsbFunction = (android.os.IBinder.FIRST_CALL_TRANSACTION + 5);
    static final int TRANSACTION_reboot = (android.os.IBinder.FIRST_CALL_TRANSACTION + 6);
    static final int TRANSACTION_shutdown = (android.os.IBinder.FIRST_CALL_TRANSACTION + 7);
    static final int TRANSACTION_setScreenBrightness = (android.os.IBinder.FIRST_CALL_TRANSACTION + 8);
    static final int TRANSACTION_setAutoBrightnessEnabled = (android.os.IBinder.FIRST_CALL_TRANSACTION + 9);
    static final int TRANSACTION_setScreenTimeout = (android.os.IBinder.FIRST_CALL_TRANSACTION + 10);
    static final int TRANSACTION_setAutoRotateEnabled = (android.os.IBinder.FIRST_CALL_TRANSACTION + 11);
    static final int TRANSACTION_setStreamVolume = (android.os.IBinder.FIRST_CALL_TRANSACTION + 12);
    static final int TRANSACTION_getStreamVolume = (android.os.IBinder.FIRST_CALL_TRANSACTION + 13);
    static final int TRANSACTION_setFontScale = (android.os.IBinder.FIRST_CALL_TRANSACTION + 14);
    static final int TRANSACTION_setAnimationsEnabled = (android.os.IBinder.FIRST_CALL_TRANSACTION + 15);
    static final int TRANSACTION_putSetting = (android.os.IBinder.FIRST_CALL_TRANSACTION + 16);
    static final int TRANSACTION_getSetting = (android.os.IBinder.FIRST_CALL_TRANSACTION + 17);
  }
  /** @hide */
  public static final java.lang.String DESCRIPTOR = "af.shizuku.server.IDeviceControlPlus";
  // ── Connectivity ──────────────────────────────────────────────────────────
  /**
   * Enable or disable airplane mode.
   * Uses 'settings put global airplane_mode_on' + broadcasts AIRPLANE_MODE intent.
   */
  public boolean setAirplaneModeEnabled(boolean enabled) throws android.os.RemoteException;
  /**
   * Enable or disable WiFi radio.
   * Uses 'svc wifi enable|disable'.
   */
  public boolean setWifiEnabled(boolean enabled) throws android.os.RemoteException;
  /**
   * Enable or disable Bluetooth adapter.
   * Uses 'svc bluetooth enable|disable'.
   */
  public boolean setBluetoothEnabled(boolean enabled) throws android.os.RemoteException;
  /**
   * Enable or disable mobile data.
   * Uses 'svc data enable|disable'.
   */
  public boolean setMobileDataEnabled(boolean enabled) throws android.os.RemoteException;
  /**
   * Enable or disable NFC adapter.
   * Uses 'svc nfc enable|disable'.
   */
  public boolean setNfcEnabled(boolean enabled) throws android.os.RemoteException;
  // ── USB ───────────────────────────────────────────────────────────────────
  /**
   * Switch the USB function.
   * Valid values: "mtp", "adb", "charging", "none", "rndis", "midi".
   * Uses 'svc usb setFunctions <function>'.
   */
  public boolean setUsbFunction(java.lang.String function) throws android.os.RemoteException;
  // ── Power ─────────────────────────────────────────────────────────────────
  /**
   * Reboot the device.
   * reason: null = normal reboot; "recovery", "bootloader", "fastboot", "edl" for modes.
   * Uses the 'reboot' binary or PowerManager binder.
   */
  public boolean reboot(java.lang.String reason) throws android.os.RemoteException;
  /**
   * Shut down the device.
   * Uses 'svc power shutdown'.
   */
  public boolean shutdown() throws android.os.RemoteException;
  // ── Display ───────────────────────────────────────────────────────────────
  /**
   * Set screen brightness level (0-255).
   * Also disables auto-brightness to make the setting take immediate effect.
   * Uses 'settings put system screen_brightness'.
   */
  public boolean setScreenBrightness(int level) throws android.os.RemoteException;
  /**
   * Enable or disable adaptive (auto) brightness.
   * Uses 'settings put system screen_brightness_mode 1|0'.
   */
  public boolean setAutoBrightnessEnabled(boolean enabled) throws android.os.RemoteException;
  /**
   * Set screen-off timeout in milliseconds (e.g. 30000 = 30 s, -1 = never).
   * Uses 'settings put system screen_off_timeout'.
   */
  public boolean setScreenTimeout(int ms) throws android.os.RemoteException;
  /**
   * Enable or disable auto-rotate (accelerometer-based rotation).
   * Uses 'settings put system accelerometer_rotation 1|0'.
   */
  public boolean setAutoRotateEnabled(boolean enabled) throws android.os.RemoteException;
  // ── Audio ─────────────────────────────────────────────────────────────────
  /**
   * Set the volume level for an audio stream.
   * stream: AudioManager.STREAM_* (0=VOICE_CALL, 1=SYSTEM, 2=RING, 3=MUSIC,
   *         4=ALARM, 5=NOTIFICATION).
   * Uses 'media volume --stream <s> --set <level>'.
   */
  public boolean setStreamVolume(int stream, int level) throws android.os.RemoteException;
  /**
   * Get the current volume level for an audio stream.
   * Returns -1 on failure.
   * Uses 'media volume --stream <s> --get'.
   */
  public int getStreamVolume(int stream) throws android.os.RemoteException;
  // ── System Appearance ─────────────────────────────────────────────────────
  /**
   * Override the system font scale (e.g. 0.85, 1.0, 1.15, 1.3).
   * Uses 'settings put system font_scale'.
   */
  public boolean setFontScale(float scale) throws android.os.RemoteException;
  /**
   * Enable or disable all animation scales (window, transition, animator).
   * Disabling (false) sets all three global scales to 0 — matches what Developer
   * Options "Disable animations" does. Enabling (true) restores them to 1.0.
   * Uses 'settings put global window_animation_scale / transition_animation_scale /
   * animator_duration_scale'.
   */
  public boolean setAnimationsEnabled(boolean enabled) throws android.os.RemoteException;
  // ── Settings convenience ──────────────────────────────────────────────────
  /**
   * Write a single settings key.
   * namespace: "system", "secure", or "global".
   * Uses 'settings put <namespace> <key> <value>'.
   * Shell has WRITE_SETTINGS + WRITE_SECURE_SETTINGS.
   */
  public boolean putSetting(java.lang.String namespace, java.lang.String key, java.lang.String value) throws android.os.RemoteException;
  /**
   * Read a single settings key.
   * namespace: "system", "secure", or "global".
   * Uses 'settings get <namespace> <key>'.
   * Returns null if the key does not exist or the call fails.
   */
  public java.lang.String getSetting(java.lang.String namespace, java.lang.String key) throws android.os.RemoteException;
}
