/*
 * This file is auto-generated.  DO NOT MODIFY.
 * Using: aidl --lang=java -p/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/framework_types.aidl -I/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl -o/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/aidl_out /data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl/af/shizuku/server/IPrivilegedDataSource.aidl
 *
 * DO NOT CHECK THIS FILE INTO A CODE TREE (e.g. git, etc..).
 * ALWAYS GENERATE THIS FILE FROM UPDATED AIDL COMPILER
 * AS A BUILD INTERMEDIATE ONLY. THIS IS NOT SOURCE CODE.
 */
package af.shizuku.server;
/**
 * Privileged data and control APIs that work from uid 2000 because com.android.shell
 * has them granted as SYSTEM_FIXED — meaning the user cannot revoke them.
 * 
 * Install-time grants (signature-level, always active):
 *   CONTROL_KEYGUARD, READ_WIFI_CREDENTIAL, READ_FRAME_BUFFER, INJECT_EVENTS,
 *   MANAGE_APP_OPS_MODES, CAPTURE_VIDEO_OUTPUT, READ_CLIPBOARD_IN_BACKGROUND,
 *   MODIFY_PHONE_STATE, DUMP, INSTALL_PACKAGES, DELETE_PACKAGES
 * 
 * Runtime grants (SYSTEM_FIXED, cannot be revoked):
 *   READ_SMS, SEND_SMS, READ_CONTACTS, READ_CALL_LOG, CALL_PHONE, READ_PHONE_STATE,
 *   READ_PHONE_NUMBERS, ACCESS_FINE_LOCATION, READ_CALENDAR, GET_ACCOUNTS,
 *   CAMERA, RECORD_AUDIO, WRITE_CONTACTS, WRITE_CALENDAR, WRITE_CALL_LOG
 */
public interface IPrivilegedDataSource extends android.os.IInterface
{
  /** Default implementation for IPrivilegedDataSource. */
  public static class Default implements af.shizuku.server.IPrivilegedDataSource
  {
    // ── Screen / Input (READ_FRAME_BUFFER + INJECT_EVENTS) ───────────────────
    /** Capture the screen as a PNG byte stream. Shell has READ_FRAME_BUFFER. */
    @Override public android.os.ParcelFileDescriptor screenshotAsPfd() throws android.os.RemoteException
    {
      return null;
    }
    /** Synthesize a tap at device coordinates. Shell has INJECT_EVENTS. */
    @Override public boolean injectTap(int x, int y) throws android.os.RemoteException
    {
      return false;
    }
    /** Type text by injecting individual key events. Shell has INJECT_EVENTS. */
    @Override public boolean injectText(java.lang.String text) throws android.os.RemoteException
    {
      return false;
    }
    /** Perform a swipe gesture. Shell has INJECT_EVENTS. */
    @Override public boolean injectSwipe(int startX, int startY, int endX, int endY, int durationMs) throws android.os.RemoteException
    {
      return false;
    }
    /** Press a key by keycode (e.g. 3=Home, 4=Back, 66=Enter). Shell has INJECT_EVENTS. */
    @Override public boolean injectKeyEvent(int keyCode) throws android.os.RemoteException
    {
      return false;
    }
    // ── Messaging (READ_SMS / SEND_SMS — SYSTEM_FIXED runtime) ───────────────
    /**
     * Query the SMS content provider. folder: inbox, sent, draft, outbox, all.
     * Works because uid 2000 has READ_SMS SYSTEM_FIXED — it can never be revoked.
     */
    @Override public java.util.List<android.os.Bundle> getSmsMessages(java.lang.String folder, int maxCount) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Send an SMS directly via the system SMS send API.
     * Shell has SEND_SMS SYSTEM_FIXED. Returns false on failure.
     */
    @Override public boolean sendSms(java.lang.String recipient, java.lang.String body) throws android.os.RemoteException
    {
      return false;
    }
    // ── Contacts (READ_CONTACTS — SYSTEM_FIXED runtime) ──────────────────────
    /**
     * Query the Contacts content provider for contact display names, phones, and emails.
     * uid 2000 has READ_CONTACTS SYSTEM_FIXED.
     */
    @Override public java.util.List<android.os.Bundle> getContacts(int maxCount) throws android.os.RemoteException
    {
      return null;
    }
    // ── Call Log (READ_CALL_LOG — SYSTEM_FIXED runtime) ──────────────────────
    /**
     * Query call log entries (type, number, duration, date).
     * uid 2000 has READ_CALL_LOG SYSTEM_FIXED.
     */
    @Override public java.util.List<android.os.Bundle> getCallLog(int maxCount) throws android.os.RemoteException
    {
      return null;
    }
    // ── Telephony (READ_PHONE_STATE + READ_PHONE_NUMBERS — SYSTEM_FIXED) ─────
    /**
     * Return IMEI, MEID, phone number, network operator, and SIM serial number.
     * uid 2000 has READ_PHONE_STATE + READ_PHONE_NUMBERS SYSTEM_FIXED.
     */
    @Override public android.os.Bundle getPhoneInfo() throws android.os.RemoteException
    {
      return null;
    }
    // ── Calendar (READ_CALENDAR — SYSTEM_FIXED runtime) ──────────────────────
    /**
     * Query calendar events: title, description, start/end time, location.
     * uid 2000 has READ_CALENDAR SYSTEM_FIXED.
     */
    @Override public java.util.List<android.os.Bundle> getCalendarEvents(int maxCount) throws android.os.RemoteException
    {
      return null;
    }
    // ── Accounts (GET_ACCOUNTS — SYSTEM_FIXED runtime) ───────────────────────
    /**
     * List all accounts registered with AccountManager (type + name).
     * uid 2000 has GET_ACCOUNTS SYSTEM_FIXED. Reveals Google, Samsung, app accounts.
     */
    @Override public java.util.List<android.os.Bundle> getAccounts() throws android.os.RemoteException
    {
      return null;
    }
    // ── Location (ACCESS_FINE_LOCATION — SYSTEM_FIXED runtime) ───────────────
    /**
     * Get the last known GPS fix from the location service.
     * uid 2000 has ACCESS_FINE_LOCATION SYSTEM_FIXED.
     * Bundle keys: provider, latitude, longitude, accuracy, altitude, speed, bearing, time.
     */
    @Override public android.os.Bundle getLastKnownLocation() throws android.os.RemoteException
    {
      return null;
    }
    // ── AppOps (MANAGE_APP_OPS_MODES — install permission) ───────────────────
    /**
     * Set the AppOps mode for a specific operation on a package.
     * Mode: "allow", "deny", "ignore", "default".
     * With MANAGE_APP_OPS_MODES, shell can grant any app access to any AppOps-gated
     * capability (camera, microphone, SMS, location, etc.) without user confirmation.
     * This is MORE powerful than pm grant for restricted permissions.
     */
    @Override public boolean setAppOpsMode(java.lang.String packageName, java.lang.String op, java.lang.String mode) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Get the current AppOps mode for a package/op pair.
     * Returns "allow", "deny", "ignore", "default", or "" on failure.
     */
    @Override public java.lang.String getAppOpsMode(java.lang.String packageName, java.lang.String op) throws android.os.RemoteException
    {
      return null;
    }
    // ── Keyguard (CONTROL_KEYGUARD — install permission) ─────────────────────
    /**
     * Dismiss the keyguard. On non-secure devices: fully unlocks. On secure devices
     * (PIN/pattern): transitions to the credential entry screen, bypassing swipe-only lock.
     * Shell has CONTROL_KEYGUARD as an install-time grant.
     */
    @Override public boolean dismissKeyguard() throws android.os.RemoteException
    {
      return false;
    }
    // ── WiFi (READ_WIFI_CREDENTIAL — install permission) ─────────────────────
    /**
     * List saved WiFi networks including pre-shared keys (passwords).
     * Shell has READ_WIFI_CREDENTIAL as an install-time grant — this was specifically
     * added to allow ADB to read credentials for testing automation.
     * Bundle keys: ssid, bssid, key_mgmt, psk (password), frequency.
     */
    @Override public java.util.List<android.os.Bundle> getSavedWifiNetworks() throws android.os.RemoteException
    {
      return null;
    }
    // ── Clipboard (READ_CLIPBOARD_IN_BACKGROUND — install permission) ─────────
    /**
     * Read the current system clipboard content.
     * Shell has READ_CLIPBOARD_IN_BACKGROUND — bypasses the Android 12+ foreground
     * restriction that prevents background apps from reading the clipboard.
     */
    @Override public java.lang.String getClipboard() throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Write plain text to the system clipboard.
     * Uses direct IClipboard binder IPC — no Context required.
     * Shell's uid 2000 is always permitted to write to the clipboard without
     * being in the foreground (it is in the shell package whitelist).
     * Returns false if the IClipboard service is unavailable.
     */
    @Override public boolean setClipboard(java.lang.String text) throws android.os.RemoteException
    {
      return false;
    }
    // ── Notifications (DUMP — install permission) ─────────────────────────────
    /**
     * Get all current notifications with full content via 'dumpsys notification --noredact'.
     * The --noredact flag suppresses the normally-applied content masking.
     * Shell has DUMP as an install-time grant.
     */
    @Override public java.lang.String getNotifications() throws android.os.RemoteException
    {
      return null;
    }
    @Override
    public android.os.IBinder asBinder() {
      return null;
    }
  }
  /** Local-side IPC implementation stub class. */
  public static abstract class Stub extends android.os.Binder implements af.shizuku.server.IPrivilegedDataSource
  {
    /** Construct the stub and attach it to the interface. */
    @SuppressWarnings("this-escape")
    public Stub()
    {
      this.attachInterface(this, DESCRIPTOR);
    }
    /**
     * Cast an IBinder object into an af.shizuku.server.IPrivilegedDataSource interface,
     * generating a proxy if needed.
     */
    public static af.shizuku.server.IPrivilegedDataSource asInterface(android.os.IBinder obj)
    {
      if ((obj==null)) {
        return null;
      }
      android.os.IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
      if (((iin!=null)&&(iin instanceof af.shizuku.server.IPrivilegedDataSource))) {
        return ((af.shizuku.server.IPrivilegedDataSource)iin);
      }
      return new af.shizuku.server.IPrivilegedDataSource.Stub.Proxy(obj);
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
        case TRANSACTION_screenshotAsPfd:
        {
          android.os.ParcelFileDescriptor _result = this.screenshotAsPfd();
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_injectTap:
        {
          int _arg0;
          _arg0 = data.readInt();
          int _arg1;
          _arg1 = data.readInt();
          boolean _result = this.injectTap(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_injectText:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.injectText(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_injectSwipe:
        {
          int _arg0;
          _arg0 = data.readInt();
          int _arg1;
          _arg1 = data.readInt();
          int _arg2;
          _arg2 = data.readInt();
          int _arg3;
          _arg3 = data.readInt();
          int _arg4;
          _arg4 = data.readInt();
          boolean _result = this.injectSwipe(_arg0, _arg1, _arg2, _arg3, _arg4);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_injectKeyEvent:
        {
          int _arg0;
          _arg0 = data.readInt();
          boolean _result = this.injectKeyEvent(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_getSmsMessages:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          int _arg1;
          _arg1 = data.readInt();
          java.util.List<android.os.Bundle> _result = this.getSmsMessages(_arg0, _arg1);
          reply.writeNoException();
          _Parcel.writeTypedList(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_sendSms:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _arg1;
          _arg1 = data.readString();
          boolean _result = this.sendSms(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_getContacts:
        {
          int _arg0;
          _arg0 = data.readInt();
          java.util.List<android.os.Bundle> _result = this.getContacts(_arg0);
          reply.writeNoException();
          _Parcel.writeTypedList(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_getCallLog:
        {
          int _arg0;
          _arg0 = data.readInt();
          java.util.List<android.os.Bundle> _result = this.getCallLog(_arg0);
          reply.writeNoException();
          _Parcel.writeTypedList(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_getPhoneInfo:
        {
          android.os.Bundle _result = this.getPhoneInfo();
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_getCalendarEvents:
        {
          int _arg0;
          _arg0 = data.readInt();
          java.util.List<android.os.Bundle> _result = this.getCalendarEvents(_arg0);
          reply.writeNoException();
          _Parcel.writeTypedList(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_getAccounts:
        {
          java.util.List<android.os.Bundle> _result = this.getAccounts();
          reply.writeNoException();
          _Parcel.writeTypedList(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_getLastKnownLocation:
        {
          android.os.Bundle _result = this.getLastKnownLocation();
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_setAppOpsMode:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _arg1;
          _arg1 = data.readString();
          java.lang.String _arg2;
          _arg2 = data.readString();
          boolean _result = this.setAppOpsMode(_arg0, _arg1, _arg2);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_getAppOpsMode:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _arg1;
          _arg1 = data.readString();
          java.lang.String _result = this.getAppOpsMode(_arg0, _arg1);
          reply.writeNoException();
          reply.writeString(_result);
          break;
        }
        case TRANSACTION_dismissKeyguard:
        {
          boolean _result = this.dismissKeyguard();
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_getSavedWifiNetworks:
        {
          java.util.List<android.os.Bundle> _result = this.getSavedWifiNetworks();
          reply.writeNoException();
          _Parcel.writeTypedList(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_getClipboard:
        {
          java.lang.String _result = this.getClipboard();
          reply.writeNoException();
          reply.writeString(_result);
          break;
        }
        case TRANSACTION_setClipboard:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          boolean _result = this.setClipboard(_arg0);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_getNotifications:
        {
          java.lang.String _result = this.getNotifications();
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
    private static class Proxy implements af.shizuku.server.IPrivilegedDataSource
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
      // ── Screen / Input (READ_FRAME_BUFFER + INJECT_EVENTS) ───────────────────
      /** Capture the screen as a PNG byte stream. Shell has READ_FRAME_BUFFER. */
      @Override public android.os.ParcelFileDescriptor screenshotAsPfd() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.ParcelFileDescriptor _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_screenshotAsPfd, _data, _reply, 0);
          _reply.readException();
          _result = _Parcel.readTypedObject(_reply, android.os.ParcelFileDescriptor.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Synthesize a tap at device coordinates. Shell has INJECT_EVENTS. */
      @Override public boolean injectTap(int x, int y) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(x);
          _data.writeInt(y);
          boolean _status = mRemote.transact(Stub.TRANSACTION_injectTap, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Type text by injecting individual key events. Shell has INJECT_EVENTS. */
      @Override public boolean injectText(java.lang.String text) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(text);
          boolean _status = mRemote.transact(Stub.TRANSACTION_injectText, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Perform a swipe gesture. Shell has INJECT_EVENTS. */
      @Override public boolean injectSwipe(int startX, int startY, int endX, int endY, int durationMs) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(startX);
          _data.writeInt(startY);
          _data.writeInt(endX);
          _data.writeInt(endY);
          _data.writeInt(durationMs);
          boolean _status = mRemote.transact(Stub.TRANSACTION_injectSwipe, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /** Press a key by keycode (e.g. 3=Home, 4=Back, 66=Enter). Shell has INJECT_EVENTS. */
      @Override public boolean injectKeyEvent(int keyCode) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(keyCode);
          boolean _status = mRemote.transact(Stub.TRANSACTION_injectKeyEvent, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── Messaging (READ_SMS / SEND_SMS — SYSTEM_FIXED runtime) ───────────────
      /**
       * Query the SMS content provider. folder: inbox, sent, draft, outbox, all.
       * Works because uid 2000 has READ_SMS SYSTEM_FIXED — it can never be revoked.
       */
      @Override public java.util.List<android.os.Bundle> getSmsMessages(java.lang.String folder, int maxCount) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.util.List<android.os.Bundle> _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(folder);
          _data.writeInt(maxCount);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getSmsMessages, _data, _reply, 0);
          _reply.readException();
          _result = _reply.createTypedArrayList(android.os.Bundle.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Send an SMS directly via the system SMS send API.
       * Shell has SEND_SMS SYSTEM_FIXED. Returns false on failure.
       */
      @Override public boolean sendSms(java.lang.String recipient, java.lang.String body) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(recipient);
          _data.writeString(body);
          boolean _status = mRemote.transact(Stub.TRANSACTION_sendSms, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── Contacts (READ_CONTACTS — SYSTEM_FIXED runtime) ──────────────────────
      /**
       * Query the Contacts content provider for contact display names, phones, and emails.
       * uid 2000 has READ_CONTACTS SYSTEM_FIXED.
       */
      @Override public java.util.List<android.os.Bundle> getContacts(int maxCount) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.util.List<android.os.Bundle> _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(maxCount);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getContacts, _data, _reply, 0);
          _reply.readException();
          _result = _reply.createTypedArrayList(android.os.Bundle.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── Call Log (READ_CALL_LOG — SYSTEM_FIXED runtime) ──────────────────────
      /**
       * Query call log entries (type, number, duration, date).
       * uid 2000 has READ_CALL_LOG SYSTEM_FIXED.
       */
      @Override public java.util.List<android.os.Bundle> getCallLog(int maxCount) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.util.List<android.os.Bundle> _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(maxCount);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getCallLog, _data, _reply, 0);
          _reply.readException();
          _result = _reply.createTypedArrayList(android.os.Bundle.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── Telephony (READ_PHONE_STATE + READ_PHONE_NUMBERS — SYSTEM_FIXED) ─────
      /**
       * Return IMEI, MEID, phone number, network operator, and SIM serial number.
       * uid 2000 has READ_PHONE_STATE + READ_PHONE_NUMBERS SYSTEM_FIXED.
       */
      @Override public android.os.Bundle getPhoneInfo() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.Bundle _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getPhoneInfo, _data, _reply, 0);
          _reply.readException();
          _result = _Parcel.readTypedObject(_reply, android.os.Bundle.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── Calendar (READ_CALENDAR — SYSTEM_FIXED runtime) ──────────────────────
      /**
       * Query calendar events: title, description, start/end time, location.
       * uid 2000 has READ_CALENDAR SYSTEM_FIXED.
       */
      @Override public java.util.List<android.os.Bundle> getCalendarEvents(int maxCount) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.util.List<android.os.Bundle> _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(maxCount);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getCalendarEvents, _data, _reply, 0);
          _reply.readException();
          _result = _reply.createTypedArrayList(android.os.Bundle.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── Accounts (GET_ACCOUNTS — SYSTEM_FIXED runtime) ───────────────────────
      /**
       * List all accounts registered with AccountManager (type + name).
       * uid 2000 has GET_ACCOUNTS SYSTEM_FIXED. Reveals Google, Samsung, app accounts.
       */
      @Override public java.util.List<android.os.Bundle> getAccounts() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.util.List<android.os.Bundle> _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getAccounts, _data, _reply, 0);
          _reply.readException();
          _result = _reply.createTypedArrayList(android.os.Bundle.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── Location (ACCESS_FINE_LOCATION — SYSTEM_FIXED runtime) ───────────────
      /**
       * Get the last known GPS fix from the location service.
       * uid 2000 has ACCESS_FINE_LOCATION SYSTEM_FIXED.
       * Bundle keys: provider, latitude, longitude, accuracy, altitude, speed, bearing, time.
       */
      @Override public android.os.Bundle getLastKnownLocation() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.Bundle _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getLastKnownLocation, _data, _reply, 0);
          _reply.readException();
          _result = _Parcel.readTypedObject(_reply, android.os.Bundle.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── AppOps (MANAGE_APP_OPS_MODES — install permission) ───────────────────
      /**
       * Set the AppOps mode for a specific operation on a package.
       * Mode: "allow", "deny", "ignore", "default".
       * With MANAGE_APP_OPS_MODES, shell can grant any app access to any AppOps-gated
       * capability (camera, microphone, SMS, location, etc.) without user confirmation.
       * This is MORE powerful than pm grant for restricted permissions.
       */
      @Override public boolean setAppOpsMode(java.lang.String packageName, java.lang.String op, java.lang.String mode) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          _data.writeString(op);
          _data.writeString(mode);
          boolean _status = mRemote.transact(Stub.TRANSACTION_setAppOpsMode, _data, _reply, 0);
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
       * Get the current AppOps mode for a package/op pair.
       * Returns "allow", "deny", "ignore", "default", or "" on failure.
       */
      @Override public java.lang.String getAppOpsMode(java.lang.String packageName, java.lang.String op) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.lang.String _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          _data.writeString(op);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getAppOpsMode, _data, _reply, 0);
          _reply.readException();
          _result = _reply.readString();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── Keyguard (CONTROL_KEYGUARD — install permission) ─────────────────────
      /**
       * Dismiss the keyguard. On non-secure devices: fully unlocks. On secure devices
       * (PIN/pattern): transitions to the credential entry screen, bypassing swipe-only lock.
       * Shell has CONTROL_KEYGUARD as an install-time grant.
       */
      @Override public boolean dismissKeyguard() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_dismissKeyguard, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── WiFi (READ_WIFI_CREDENTIAL — install permission) ─────────────────────
      /**
       * List saved WiFi networks including pre-shared keys (passwords).
       * Shell has READ_WIFI_CREDENTIAL as an install-time grant — this was specifically
       * added to allow ADB to read credentials for testing automation.
       * Bundle keys: ssid, bssid, key_mgmt, psk (password), frequency.
       */
      @Override public java.util.List<android.os.Bundle> getSavedWifiNetworks() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.util.List<android.os.Bundle> _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getSavedWifiNetworks, _data, _reply, 0);
          _reply.readException();
          _result = _reply.createTypedArrayList(android.os.Bundle.CREATOR);
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── Clipboard (READ_CLIPBOARD_IN_BACKGROUND — install permission) ─────────
      /**
       * Read the current system clipboard content.
       * Shell has READ_CLIPBOARD_IN_BACKGROUND — bypasses the Android 12+ foreground
       * restriction that prevents background apps from reading the clipboard.
       */
      @Override public java.lang.String getClipboard() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.lang.String _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getClipboard, _data, _reply, 0);
          _reply.readException();
          _result = _reply.readString();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Write plain text to the system clipboard.
       * Uses direct IClipboard binder IPC — no Context required.
       * Shell's uid 2000 is always permitted to write to the clipboard without
       * being in the foreground (it is in the shell package whitelist).
       * Returns false if the IClipboard service is unavailable.
       */
      @Override public boolean setClipboard(java.lang.String text) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(text);
          boolean _status = mRemote.transact(Stub.TRANSACTION_setClipboard, _data, _reply, 0);
          _reply.readException();
          _result = (0!=_reply.readInt());
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // ── Notifications (DUMP — install permission) ─────────────────────────────
      /**
       * Get all current notifications with full content via 'dumpsys notification --noredact'.
       * The --noredact flag suppresses the normally-applied content masking.
       * Shell has DUMP as an install-time grant.
       */
      @Override public java.lang.String getNotifications() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.lang.String _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getNotifications, _data, _reply, 0);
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
    static final int TRANSACTION_screenshotAsPfd = (android.os.IBinder.FIRST_CALL_TRANSACTION + 0);
    static final int TRANSACTION_injectTap = (android.os.IBinder.FIRST_CALL_TRANSACTION + 1);
    static final int TRANSACTION_injectText = (android.os.IBinder.FIRST_CALL_TRANSACTION + 2);
    static final int TRANSACTION_injectSwipe = (android.os.IBinder.FIRST_CALL_TRANSACTION + 3);
    static final int TRANSACTION_injectKeyEvent = (android.os.IBinder.FIRST_CALL_TRANSACTION + 4);
    static final int TRANSACTION_getSmsMessages = (android.os.IBinder.FIRST_CALL_TRANSACTION + 5);
    static final int TRANSACTION_sendSms = (android.os.IBinder.FIRST_CALL_TRANSACTION + 6);
    static final int TRANSACTION_getContacts = (android.os.IBinder.FIRST_CALL_TRANSACTION + 7);
    static final int TRANSACTION_getCallLog = (android.os.IBinder.FIRST_CALL_TRANSACTION + 8);
    static final int TRANSACTION_getPhoneInfo = (android.os.IBinder.FIRST_CALL_TRANSACTION + 9);
    static final int TRANSACTION_getCalendarEvents = (android.os.IBinder.FIRST_CALL_TRANSACTION + 10);
    static final int TRANSACTION_getAccounts = (android.os.IBinder.FIRST_CALL_TRANSACTION + 11);
    static final int TRANSACTION_getLastKnownLocation = (android.os.IBinder.FIRST_CALL_TRANSACTION + 12);
    static final int TRANSACTION_setAppOpsMode = (android.os.IBinder.FIRST_CALL_TRANSACTION + 13);
    static final int TRANSACTION_getAppOpsMode = (android.os.IBinder.FIRST_CALL_TRANSACTION + 14);
    static final int TRANSACTION_dismissKeyguard = (android.os.IBinder.FIRST_CALL_TRANSACTION + 15);
    static final int TRANSACTION_getSavedWifiNetworks = (android.os.IBinder.FIRST_CALL_TRANSACTION + 16);
    static final int TRANSACTION_getClipboard = (android.os.IBinder.FIRST_CALL_TRANSACTION + 17);
    static final int TRANSACTION_setClipboard = (android.os.IBinder.FIRST_CALL_TRANSACTION + 18);
    static final int TRANSACTION_getNotifications = (android.os.IBinder.FIRST_CALL_TRANSACTION + 19);
  }
  /** @hide */
  public static final java.lang.String DESCRIPTOR = "af.shizuku.server.IPrivilegedDataSource";
  // ── Screen / Input (READ_FRAME_BUFFER + INJECT_EVENTS) ───────────────────
  /** Capture the screen as a PNG byte stream. Shell has READ_FRAME_BUFFER. */
  public android.os.ParcelFileDescriptor screenshotAsPfd() throws android.os.RemoteException;
  /** Synthesize a tap at device coordinates. Shell has INJECT_EVENTS. */
  public boolean injectTap(int x, int y) throws android.os.RemoteException;
  /** Type text by injecting individual key events. Shell has INJECT_EVENTS. */
  public boolean injectText(java.lang.String text) throws android.os.RemoteException;
  /** Perform a swipe gesture. Shell has INJECT_EVENTS. */
  public boolean injectSwipe(int startX, int startY, int endX, int endY, int durationMs) throws android.os.RemoteException;
  /** Press a key by keycode (e.g. 3=Home, 4=Back, 66=Enter). Shell has INJECT_EVENTS. */
  public boolean injectKeyEvent(int keyCode) throws android.os.RemoteException;
  // ── Messaging (READ_SMS / SEND_SMS — SYSTEM_FIXED runtime) ───────────────
  /**
   * Query the SMS content provider. folder: inbox, sent, draft, outbox, all.
   * Works because uid 2000 has READ_SMS SYSTEM_FIXED — it can never be revoked.
   */
  public java.util.List<android.os.Bundle> getSmsMessages(java.lang.String folder, int maxCount) throws android.os.RemoteException;
  /**
   * Send an SMS directly via the system SMS send API.
   * Shell has SEND_SMS SYSTEM_FIXED. Returns false on failure.
   */
  public boolean sendSms(java.lang.String recipient, java.lang.String body) throws android.os.RemoteException;
  // ── Contacts (READ_CONTACTS — SYSTEM_FIXED runtime) ──────────────────────
  /**
   * Query the Contacts content provider for contact display names, phones, and emails.
   * uid 2000 has READ_CONTACTS SYSTEM_FIXED.
   */
  public java.util.List<android.os.Bundle> getContacts(int maxCount) throws android.os.RemoteException;
  // ── Call Log (READ_CALL_LOG — SYSTEM_FIXED runtime) ──────────────────────
  /**
   * Query call log entries (type, number, duration, date).
   * uid 2000 has READ_CALL_LOG SYSTEM_FIXED.
   */
  public java.util.List<android.os.Bundle> getCallLog(int maxCount) throws android.os.RemoteException;
  // ── Telephony (READ_PHONE_STATE + READ_PHONE_NUMBERS — SYSTEM_FIXED) ─────
  /**
   * Return IMEI, MEID, phone number, network operator, and SIM serial number.
   * uid 2000 has READ_PHONE_STATE + READ_PHONE_NUMBERS SYSTEM_FIXED.
   */
  public android.os.Bundle getPhoneInfo() throws android.os.RemoteException;
  // ── Calendar (READ_CALENDAR — SYSTEM_FIXED runtime) ──────────────────────
  /**
   * Query calendar events: title, description, start/end time, location.
   * uid 2000 has READ_CALENDAR SYSTEM_FIXED.
   */
  public java.util.List<android.os.Bundle> getCalendarEvents(int maxCount) throws android.os.RemoteException;
  // ── Accounts (GET_ACCOUNTS — SYSTEM_FIXED runtime) ───────────────────────
  /**
   * List all accounts registered with AccountManager (type + name).
   * uid 2000 has GET_ACCOUNTS SYSTEM_FIXED. Reveals Google, Samsung, app accounts.
   */
  public java.util.List<android.os.Bundle> getAccounts() throws android.os.RemoteException;
  // ── Location (ACCESS_FINE_LOCATION — SYSTEM_FIXED runtime) ───────────────
  /**
   * Get the last known GPS fix from the location service.
   * uid 2000 has ACCESS_FINE_LOCATION SYSTEM_FIXED.
   * Bundle keys: provider, latitude, longitude, accuracy, altitude, speed, bearing, time.
   */
  public android.os.Bundle getLastKnownLocation() throws android.os.RemoteException;
  // ── AppOps (MANAGE_APP_OPS_MODES — install permission) ───────────────────
  /**
   * Set the AppOps mode for a specific operation on a package.
   * Mode: "allow", "deny", "ignore", "default".
   * With MANAGE_APP_OPS_MODES, shell can grant any app access to any AppOps-gated
   * capability (camera, microphone, SMS, location, etc.) without user confirmation.
   * This is MORE powerful than pm grant for restricted permissions.
   */
  public boolean setAppOpsMode(java.lang.String packageName, java.lang.String op, java.lang.String mode) throws android.os.RemoteException;
  /**
   * Get the current AppOps mode for a package/op pair.
   * Returns "allow", "deny", "ignore", "default", or "" on failure.
   */
  public java.lang.String getAppOpsMode(java.lang.String packageName, java.lang.String op) throws android.os.RemoteException;
  // ── Keyguard (CONTROL_KEYGUARD — install permission) ─────────────────────
  /**
   * Dismiss the keyguard. On non-secure devices: fully unlocks. On secure devices
   * (PIN/pattern): transitions to the credential entry screen, bypassing swipe-only lock.
   * Shell has CONTROL_KEYGUARD as an install-time grant.
   */
  public boolean dismissKeyguard() throws android.os.RemoteException;
  // ── WiFi (READ_WIFI_CREDENTIAL — install permission) ─────────────────────
  /**
   * List saved WiFi networks including pre-shared keys (passwords).
   * Shell has READ_WIFI_CREDENTIAL as an install-time grant — this was specifically
   * added to allow ADB to read credentials for testing automation.
   * Bundle keys: ssid, bssid, key_mgmt, psk (password), frequency.
   */
  public java.util.List<android.os.Bundle> getSavedWifiNetworks() throws android.os.RemoteException;
  // ── Clipboard (READ_CLIPBOARD_IN_BACKGROUND — install permission) ─────────
  /**
   * Read the current system clipboard content.
   * Shell has READ_CLIPBOARD_IN_BACKGROUND — bypasses the Android 12+ foreground
   * restriction that prevents background apps from reading the clipboard.
   */
  public java.lang.String getClipboard() throws android.os.RemoteException;
  /**
   * Write plain text to the system clipboard.
   * Uses direct IClipboard binder IPC — no Context required.
   * Shell's uid 2000 is always permitted to write to the clipboard without
   * being in the foreground (it is in the shell package whitelist).
   * Returns false if the IClipboard service is unavailable.
   */
  public boolean setClipboard(java.lang.String text) throws android.os.RemoteException;
  // ── Notifications (DUMP — install permission) ─────────────────────────────
  /**
   * Get all current notifications with full content via 'dumpsys notification --noredact'.
   * The --noredact flag suppresses the normally-applied content masking.
   * Shell has DUMP as an install-time grant.
   */
  public java.lang.String getNotifications() throws android.os.RemoteException;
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
    static private <T extends android.os.Parcelable> void writeTypedList(
        android.os.Parcel parcel, java.util.List<T> value, int parcelableFlags) {
      if (value == null) {
        parcel.writeInt(-1);
      } else {
        int N = value.size();
        int i = 0;
        parcel.writeInt(N);
        while (i < N) {
    writeTypedObject(parcel, value.get(i), parcelableFlags);
          i++;
        }
      }
    }
  }
}
