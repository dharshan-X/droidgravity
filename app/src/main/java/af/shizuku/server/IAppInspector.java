/*
 * This file is auto-generated.  DO NOT MODIFY.
 * Using: aidl --lang=java -p/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/framework_types.aidl -I/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl -o/data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/aidl_out /data/user/0/com.agy/files/.gemini/antigravity-app/brain/f836519e-5f0b-4c27-8f5a-92d8d4f6ffe3/scratch/ShizukuPlus/api/aidl/src/main/aidl/af/shizuku/server/IAppInspector.aidl
 *
 * DO NOT CHECK THIS FILE INTO A CODE TREE (e.g. git, etc..).
 * ALWAYS GENERATE THIS FILE FROM UPDATED AIDL COMPILER
 * AS A BUILD INTERMEDIATE ONLY. THIS IS NOT SOURCE CODE.
 */
package af.shizuku.server;
/**
 * Non-obvious privileged observation and data-access capabilities available to uid 2000 (shell).
 * Each method here represents something developers assume requires root, but doesn't on some
 * Android versions or configurations. All methods are side-effect-free (read-only).
 */
public interface IAppInspector extends android.os.IInterface
{
  /** Default implementation for IAppInspector. */
  public static class Default implements af.shizuku.server.IAppInspector
  {
    /**
     * Stream an app's backup data using the system 'bu backup' command.
     * On Android ≤ 11, shell uid can call this without the BACKUP permission — it was
     * the original mechanism for 'adb backup' and bypasses normal permission enforcement.
     * On Android 12+, this returns null because the permission gate was tightened.
     * The returned PFD carries a raw ADB backup stream (gzip + tar, parseable with Android Backup Extractor).
     * Requires allowBackup=true in the target app's manifest.
     */
    @Override public android.os.ParcelFileDescriptor backupViaSystemAgent(java.lang.String packageName) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Dump the JVM heap of a running process to a local file (HPROF format).
     * On standard AOSP, 'am dumpheap <pid>' from shell succeeds for processes where the caller
     * is in the same package — but on several Samsung/Xiaomi/OEM builds with relaxed policy,
     * shell can heap-dump ANY running user process. Returns false if SELinux blocks it.
     */
    @Override public boolean dumpHeap(int pid, java.lang.String destPath) throws android.os.RemoteException
    {
      return false;
    }
    /**
     * Capture recent logcat lines, optionally filtered to a package's process(es).
     * Shell uid 2000 has implicit READ_LOGS access — no runtime permission needed.
     * This captures everything an app has written to logcat including production releases
     * that accidentally log sensitive data (tokens, SQL queries, API payloads).
     * Returns at most maxLines lines (clamped to 10,000).
     */
    @Override public java.lang.String readLogcat(java.lang.String packageName, int maxLines) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * List all file paths currently open by a process, resolved from /proc/<pid>/fd/ symlinks.
     * Shell can traverse /proc/<pid>/fd/ for any user process (SELinux allows this in all
     * stock AOSP builds). This reveals: open SQLite databases, SharedPreferences XML files,
     * OAT files, open sockets — the exact file paths, even for paths we can't open directly.
     */
    @Override public java.util.List<java.lang.String> getOpenFiles(int pid) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * List exported content provider authorities for a package.
     * Exported providers are accessible to any caller including shell — discovering them
     * via 'pm dump' lets backup apps know what data is systematically queryable.
     */
    @Override public java.util.List<java.lang.String> getExportedProviders(java.lang.String packageName) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Invoke an arbitrary method on an exported content provider via 'content call'.
     * Many apps implement undocumented provider methods for inter-process communication
     * within their app suite — these respond to method calls from any uid including shell.
     * Returns the result Bundle, or an empty Bundle on failure.
     */
    @Override public android.os.Bundle callContentProvider(java.lang.String uri, java.lang.String method, java.lang.String arg) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Query an exported content provider and return rows as Bundles.
     * Equivalent to 'content query --uri <uri> [--projection <cols>]'.
     * Projection is a comma-separated list of column names, or null for all columns.
     */
    @Override public java.util.List<android.os.Bundle> queryContentProvider(java.lang.String uri, java.lang.String projection) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Get the full dumpsys output for a named system service.
     * Shell can call 'dumpsys <service>' for most services. Particularly useful:
     * 'package', 'activity', 'meminfo', 'netstats', 'alarm', 'account', 'location', 'dropbox'.
     * Service name must be alphanumeric to prevent injection.
     */
    @Override public java.lang.String getDumpsys(java.lang.String serviceName) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Read a specific file from /proc/<pid>/ using a whitelist of safe filenames.
     * Allowed: maps, status, cmdline, comm, oom_score, net/tcp, net/tcp6, net/unix, smaps_rollup.
     * '/proc/<pid>/maps' reveals all memory-mapped files (databases, open libraries) by path.
     * '/proc/<pid>/net/tcp6' shows active TCP connections (IP:port) without packet contents.
     */
    @Override public java.lang.String readProcFile(int pid, java.lang.String filename) throws android.os.RemoteException
    {
      return null;
    }
    /**
     * Return a Bundle mapping running app package names to their primary PID.
     * Parsed from 'ps -A -o PID,NAME'. Only entries with dots in the name (package names)
     * are included. Use alongside getOpenFiles() to discover what a specific app has open.
     */
    @Override public android.os.Bundle getRunningAppPids() throws android.os.RemoteException
    {
      return null;
    }
    @Override
    public android.os.IBinder asBinder() {
      return null;
    }
  }
  /** Local-side IPC implementation stub class. */
  public static abstract class Stub extends android.os.Binder implements af.shizuku.server.IAppInspector
  {
    /** Construct the stub and attach it to the interface. */
    @SuppressWarnings("this-escape")
    public Stub()
    {
      this.attachInterface(this, DESCRIPTOR);
    }
    /**
     * Cast an IBinder object into an af.shizuku.server.IAppInspector interface,
     * generating a proxy if needed.
     */
    public static af.shizuku.server.IAppInspector asInterface(android.os.IBinder obj)
    {
      if ((obj==null)) {
        return null;
      }
      android.os.IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
      if (((iin!=null)&&(iin instanceof af.shizuku.server.IAppInspector))) {
        return ((af.shizuku.server.IAppInspector)iin);
      }
      return new af.shizuku.server.IAppInspector.Stub.Proxy(obj);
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
        case TRANSACTION_backupViaSystemAgent:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          android.os.ParcelFileDescriptor _result = this.backupViaSystemAgent(_arg0);
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_dumpHeap:
        {
          int _arg0;
          _arg0 = data.readInt();
          java.lang.String _arg1;
          _arg1 = data.readString();
          boolean _result = this.dumpHeap(_arg0, _arg1);
          reply.writeNoException();
          reply.writeInt(((_result)?(1):(0)));
          break;
        }
        case TRANSACTION_readLogcat:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          int _arg1;
          _arg1 = data.readInt();
          java.lang.String _result = this.readLogcat(_arg0, _arg1);
          reply.writeNoException();
          reply.writeString(_result);
          break;
        }
        case TRANSACTION_getOpenFiles:
        {
          int _arg0;
          _arg0 = data.readInt();
          java.util.List<java.lang.String> _result = this.getOpenFiles(_arg0);
          reply.writeNoException();
          reply.writeStringList(_result);
          break;
        }
        case TRANSACTION_getExportedProviders:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.util.List<java.lang.String> _result = this.getExportedProviders(_arg0);
          reply.writeNoException();
          reply.writeStringList(_result);
          break;
        }
        case TRANSACTION_callContentProvider:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _arg1;
          _arg1 = data.readString();
          java.lang.String _arg2;
          _arg2 = data.readString();
          android.os.Bundle _result = this.callContentProvider(_arg0, _arg1, _arg2);
          reply.writeNoException();
          _Parcel.writeTypedObject(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_queryContentProvider:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _arg1;
          _arg1 = data.readString();
          java.util.List<android.os.Bundle> _result = this.queryContentProvider(_arg0, _arg1);
          reply.writeNoException();
          _Parcel.writeTypedList(reply, _result, android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
          break;
        }
        case TRANSACTION_getDumpsys:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _result = this.getDumpsys(_arg0);
          reply.writeNoException();
          reply.writeString(_result);
          break;
        }
        case TRANSACTION_readProcFile:
        {
          int _arg0;
          _arg0 = data.readInt();
          java.lang.String _arg1;
          _arg1 = data.readString();
          java.lang.String _result = this.readProcFile(_arg0, _arg1);
          reply.writeNoException();
          reply.writeString(_result);
          break;
        }
        case TRANSACTION_getRunningAppPids:
        {
          android.os.Bundle _result = this.getRunningAppPids();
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
    private static class Proxy implements af.shizuku.server.IAppInspector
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
       * Stream an app's backup data using the system 'bu backup' command.
       * On Android ≤ 11, shell uid can call this without the BACKUP permission — it was
       * the original mechanism for 'adb backup' and bypasses normal permission enforcement.
       * On Android 12+, this returns null because the permission gate was tightened.
       * The returned PFD carries a raw ADB backup stream (gzip + tar, parseable with Android Backup Extractor).
       * Requires allowBackup=true in the target app's manifest.
       */
      @Override public android.os.ParcelFileDescriptor backupViaSystemAgent(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.ParcelFileDescriptor _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_backupViaSystemAgent, _data, _reply, 0);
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
       * Dump the JVM heap of a running process to a local file (HPROF format).
       * On standard AOSP, 'am dumpheap <pid>' from shell succeeds for processes where the caller
       * is in the same package — but on several Samsung/Xiaomi/OEM builds with relaxed policy,
       * shell can heap-dump ANY running user process. Returns false if SELinux blocks it.
       */
      @Override public boolean dumpHeap(int pid, java.lang.String destPath) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        boolean _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(pid);
          _data.writeString(destPath);
          boolean _status = mRemote.transact(Stub.TRANSACTION_dumpHeap, _data, _reply, 0);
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
       * Capture recent logcat lines, optionally filtered to a package's process(es).
       * Shell uid 2000 has implicit READ_LOGS access — no runtime permission needed.
       * This captures everything an app has written to logcat including production releases
       * that accidentally log sensitive data (tokens, SQL queries, API payloads).
       * Returns at most maxLines lines (clamped to 10,000).
       */
      @Override public java.lang.String readLogcat(java.lang.String packageName, int maxLines) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.lang.String _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          _data.writeInt(maxLines);
          boolean _status = mRemote.transact(Stub.TRANSACTION_readLogcat, _data, _reply, 0);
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
       * List all file paths currently open by a process, resolved from /proc/<pid>/fd/ symlinks.
       * Shell can traverse /proc/<pid>/fd/ for any user process (SELinux allows this in all
       * stock AOSP builds). This reveals: open SQLite databases, SharedPreferences XML files,
       * OAT files, open sockets — the exact file paths, even for paths we can't open directly.
       */
      @Override public java.util.List<java.lang.String> getOpenFiles(int pid) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.util.List<java.lang.String> _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(pid);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getOpenFiles, _data, _reply, 0);
          _reply.readException();
          _result = _reply.createStringArrayList();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * List exported content provider authorities for a package.
       * Exported providers are accessible to any caller including shell — discovering them
       * via 'pm dump' lets backup apps know what data is systematically queryable.
       */
      @Override public java.util.List<java.lang.String> getExportedProviders(java.lang.String packageName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.util.List<java.lang.String> _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(packageName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getExportedProviders, _data, _reply, 0);
          _reply.readException();
          _result = _reply.createStringArrayList();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      /**
       * Invoke an arbitrary method on an exported content provider via 'content call'.
       * Many apps implement undocumented provider methods for inter-process communication
       * within their app suite — these respond to method calls from any uid including shell.
       * Returns the result Bundle, or an empty Bundle on failure.
       */
      @Override public android.os.Bundle callContentProvider(java.lang.String uri, java.lang.String method, java.lang.String arg) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.Bundle _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(uri);
          _data.writeString(method);
          _data.writeString(arg);
          boolean _status = mRemote.transact(Stub.TRANSACTION_callContentProvider, _data, _reply, 0);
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
       * Query an exported content provider and return rows as Bundles.
       * Equivalent to 'content query --uri <uri> [--projection <cols>]'.
       * Projection is a comma-separated list of column names, or null for all columns.
       */
      @Override public java.util.List<android.os.Bundle> queryContentProvider(java.lang.String uri, java.lang.String projection) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.util.List<android.os.Bundle> _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(uri);
          _data.writeString(projection);
          boolean _status = mRemote.transact(Stub.TRANSACTION_queryContentProvider, _data, _reply, 0);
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
       * Get the full dumpsys output for a named system service.
       * Shell can call 'dumpsys <service>' for most services. Particularly useful:
       * 'package', 'activity', 'meminfo', 'netstats', 'alarm', 'account', 'location', 'dropbox'.
       * Service name must be alphanumeric to prevent injection.
       */
      @Override public java.lang.String getDumpsys(java.lang.String serviceName) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.lang.String _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(serviceName);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getDumpsys, _data, _reply, 0);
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
       * Read a specific file from /proc/<pid>/ using a whitelist of safe filenames.
       * Allowed: maps, status, cmdline, comm, oom_score, net/tcp, net/tcp6, net/unix, smaps_rollup.
       * '/proc/<pid>/maps' reveals all memory-mapped files (databases, open libraries) by path.
       * '/proc/<pid>/net/tcp6' shows active TCP connections (IP:port) without packet contents.
       */
      @Override public java.lang.String readProcFile(int pid, java.lang.String filename) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.lang.String _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeInt(pid);
          _data.writeString(filename);
          boolean _status = mRemote.transact(Stub.TRANSACTION_readProcFile, _data, _reply, 0);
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
       * Return a Bundle mapping running app package names to their primary PID.
       * Parsed from 'ps -A -o PID,NAME'. Only entries with dots in the name (package names)
       * are included. Use alongside getOpenFiles() to discover what a specific app has open.
       */
      @Override public android.os.Bundle getRunningAppPids() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        android.os.Bundle _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getRunningAppPids, _data, _reply, 0);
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
    static final int TRANSACTION_backupViaSystemAgent = (android.os.IBinder.FIRST_CALL_TRANSACTION + 0);
    static final int TRANSACTION_dumpHeap = (android.os.IBinder.FIRST_CALL_TRANSACTION + 1);
    static final int TRANSACTION_readLogcat = (android.os.IBinder.FIRST_CALL_TRANSACTION + 2);
    static final int TRANSACTION_getOpenFiles = (android.os.IBinder.FIRST_CALL_TRANSACTION + 3);
    static final int TRANSACTION_getExportedProviders = (android.os.IBinder.FIRST_CALL_TRANSACTION + 4);
    static final int TRANSACTION_callContentProvider = (android.os.IBinder.FIRST_CALL_TRANSACTION + 5);
    static final int TRANSACTION_queryContentProvider = (android.os.IBinder.FIRST_CALL_TRANSACTION + 6);
    static final int TRANSACTION_getDumpsys = (android.os.IBinder.FIRST_CALL_TRANSACTION + 7);
    static final int TRANSACTION_readProcFile = (android.os.IBinder.FIRST_CALL_TRANSACTION + 8);
    static final int TRANSACTION_getRunningAppPids = (android.os.IBinder.FIRST_CALL_TRANSACTION + 9);
  }
  /** @hide */
  public static final java.lang.String DESCRIPTOR = "af.shizuku.server.IAppInspector";
  /**
   * Stream an app's backup data using the system 'bu backup' command.
   * On Android ≤ 11, shell uid can call this without the BACKUP permission — it was
   * the original mechanism for 'adb backup' and bypasses normal permission enforcement.
   * On Android 12+, this returns null because the permission gate was tightened.
   * The returned PFD carries a raw ADB backup stream (gzip + tar, parseable with Android Backup Extractor).
   * Requires allowBackup=true in the target app's manifest.
   */
  public android.os.ParcelFileDescriptor backupViaSystemAgent(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Dump the JVM heap of a running process to a local file (HPROF format).
   * On standard AOSP, 'am dumpheap <pid>' from shell succeeds for processes where the caller
   * is in the same package — but on several Samsung/Xiaomi/OEM builds with relaxed policy,
   * shell can heap-dump ANY running user process. Returns false if SELinux blocks it.
   */
  public boolean dumpHeap(int pid, java.lang.String destPath) throws android.os.RemoteException;
  /**
   * Capture recent logcat lines, optionally filtered to a package's process(es).
   * Shell uid 2000 has implicit READ_LOGS access — no runtime permission needed.
   * This captures everything an app has written to logcat including production releases
   * that accidentally log sensitive data (tokens, SQL queries, API payloads).
   * Returns at most maxLines lines (clamped to 10,000).
   */
  public java.lang.String readLogcat(java.lang.String packageName, int maxLines) throws android.os.RemoteException;
  /**
   * List all file paths currently open by a process, resolved from /proc/<pid>/fd/ symlinks.
   * Shell can traverse /proc/<pid>/fd/ for any user process (SELinux allows this in all
   * stock AOSP builds). This reveals: open SQLite databases, SharedPreferences XML files,
   * OAT files, open sockets — the exact file paths, even for paths we can't open directly.
   */
  public java.util.List<java.lang.String> getOpenFiles(int pid) throws android.os.RemoteException;
  /**
   * List exported content provider authorities for a package.
   * Exported providers are accessible to any caller including shell — discovering them
   * via 'pm dump' lets backup apps know what data is systematically queryable.
   */
  public java.util.List<java.lang.String> getExportedProviders(java.lang.String packageName) throws android.os.RemoteException;
  /**
   * Invoke an arbitrary method on an exported content provider via 'content call'.
   * Many apps implement undocumented provider methods for inter-process communication
   * within their app suite — these respond to method calls from any uid including shell.
   * Returns the result Bundle, or an empty Bundle on failure.
   */
  public android.os.Bundle callContentProvider(java.lang.String uri, java.lang.String method, java.lang.String arg) throws android.os.RemoteException;
  /**
   * Query an exported content provider and return rows as Bundles.
   * Equivalent to 'content query --uri <uri> [--projection <cols>]'.
   * Projection is a comma-separated list of column names, or null for all columns.
   */
  public java.util.List<android.os.Bundle> queryContentProvider(java.lang.String uri, java.lang.String projection) throws android.os.RemoteException;
  /**
   * Get the full dumpsys output for a named system service.
   * Shell can call 'dumpsys <service>' for most services. Particularly useful:
   * 'package', 'activity', 'meminfo', 'netstats', 'alarm', 'account', 'location', 'dropbox'.
   * Service name must be alphanumeric to prevent injection.
   */
  public java.lang.String getDumpsys(java.lang.String serviceName) throws android.os.RemoteException;
  /**
   * Read a specific file from /proc/<pid>/ using a whitelist of safe filenames.
   * Allowed: maps, status, cmdline, comm, oom_score, net/tcp, net/tcp6, net/unix, smaps_rollup.
   * '/proc/<pid>/maps' reveals all memory-mapped files (databases, open libraries) by path.
   * '/proc/<pid>/net/tcp6' shows active TCP connections (IP:port) without packet contents.
   */
  public java.lang.String readProcFile(int pid, java.lang.String filename) throws android.os.RemoteException;
  /**
   * Return a Bundle mapping running app package names to their primary PID.
   * Parsed from 'ps -A -o PID,NAME'. Only entries with dots in the name (package names)
   * are included. Use alongside getOpenFiles() to discover what a specific app has open.
   */
  public android.os.Bundle getRunningAppPids() throws android.os.RemoteException;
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
