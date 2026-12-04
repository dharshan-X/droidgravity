/*
 * patches/ssh_remote/bridge.js - Async bridge to AndroidBridge.sshRemoteCall and session state.
 */
'use strict';

var nextCallId = 1;
var pendingCalls = Object.create(null);
var sessionPasswords = Object.create(null);
var cachedHostData = {
  recent: [],
  recentHosts: [],
  recentConfigFiles: {},
  configHosts: [],
  workspaces: [],
  clientPublicKey: '',
  deviceSshHost: null
};

function getToken() {
  return (
    window.__AG_NATIVE_BRIDGE_TOKEN__ ||
    (window.__APP_CONFIG__ && window.__APP_CONFIG__.blobBridgeToken) ||
    ''
  );
}

function cacheKey(host, configFile) {
  return String(host || '') + '::' + String(configFile || '');
}

window.__agSshRemoteResolve = function (callId, result) {
  var entry = pendingCalls[callId];
  if (!entry) return;
  delete pendingCalls[callId];
  if (entry.timer) clearTimeout(entry.timer);
  entry.resolve(result && typeof result === 'object' ? result : { ok: false, error: 'Invalid response' });
};

function sanitizePayload(req) {
  var out = {};
  if (!req || typeof req !== 'object') return out;
  Object.keys(req).forEach(function (k) {
    var v = req[k];
    if (v !== null && v !== undefined) {
      out[k] = v;
    }
  });
  return out;
}

function callRemote(req, timeoutMs) {
  return new Promise(function (resolve) {
    if (!window.Android || typeof window.Android.sshRemoteCall !== 'function') {
      resolve({ ok: false, code: 'NO_BRIDGE', error: 'Android SSH remote bridge unavailable' });
      return;
    }
    var id = 'ssh_' + (nextCallId++) + '_' + Date.now();
    var limit = typeof timeoutMs === 'number' ? timeoutMs : 45000;
    var timer = setTimeout(function () {
      if (pendingCalls[id]) {
        delete pendingCalls[id];
        resolve({ ok: false, code: 'TIMEOUT', error: 'SSH operation timed out' });
      }
    }, limit);
    pendingCalls[id] = { resolve: resolve, timer: timer };
    try {
      window.Android.sshRemoteCall(getToken(), id, JSON.stringify(sanitizePayload(req)));
    } catch (e) {
      clearTimeout(timer);
      delete pendingCalls[id];
      resolve({ ok: false, code: 'BRIDGE_ERROR', error: String(e && e.message ? e.message : e) });
    }
  });
}

function getDeviceSshStatus() {
  try {
    if (!window.Android || typeof window.Android.getSshHostStatus !== 'function') return null;
    var raw = window.Android.getSshHostStatus(getToken());
    return raw ? JSON.parse(raw) : null;
  } catch (_) {
    return null;
  }
}

function copyText(text) {
  if (!text) return false;
  try {
    if (window.Android && typeof window.Android.writeClipboard === 'function') {
      if (window.Android.writeClipboard(getToken(), String(text))) return true;
    }
  } catch (_) {}
  try {
    if (navigator.clipboard && typeof navigator.clipboard.writeText === 'function') {
      navigator.clipboard.writeText(String(text));
      return true;
    }
  } catch (_) {}
  return false;
}

function openSyncedLocalPath(localPath) {
  if (!localPath) return false;
  window.__agPendingDialogPath = String(localPath);
  if (typeof window.__agOpenLocalFolderProject === 'function') {
    setTimeout(function () {
      try {
        window.__agOpenLocalFolderProject();
      } catch (e) {
        console.warn('[AGY ssh_remote] failed to open project handler:', e);
      }
    }, 60);
    return true;
  }
  return false;
}

function escHtml(s) {
  return String(s == null ? '' : s)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}
