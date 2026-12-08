/*
 * patches/shizuku_plus/bridge.js - Native AndroidBridge transport for Shizuku+ Hub UI.
 */
'use strict';

var nextHubCallId = 1;
var pendingHubCalls = Object.create(null);

function getBridgeToken() {
  return (
    (typeof window !== 'undefined' && window.__AG_NATIVE_BRIDGE_TOKEN__) ||
    (typeof window !== 'undefined' && window.__APP_CONFIG__ && window.__APP_CONFIG__.blobBridgeToken) ||
    ''
  );
}

window.__agShizukuResolve = function (callId, result) {
  var entry = pendingHubCalls[callId];
  if (!entry) return;
  delete pendingHubCalls[callId];
  if (entry.timer) clearTimeout(entry.timer);
  entry.resolve(result && typeof result === 'object' ? result : { ok: false, error: 'Invalid response' });
};

function emitStatusUpdated(status) {
  try {
    if (typeof window !== 'undefined' && typeof CustomEvent === 'function') {
      window.dispatchEvent(new CustomEvent('ag-shizuku-status-updated', { detail: status }));
    }
  } catch (_) {}
}

function getStatusSync() {
  try {
    if (!window.Android || typeof window.Android.getShizukuStatus !== 'function') {
      return null;
    }
    var raw = window.Android.getShizukuStatus(getBridgeToken());
    return raw ? JSON.parse(raw) : null;
  } catch (_) {
    return null;
  }
}

function requestPermissionSync() {
  try {
    if (!window.Android || typeof window.Android.requestShizukuPermission !== 'function') {
      return { ok: false, code: 'NO_BRIDGE', error: 'Android Shizuku bridge unavailable' };
    }
    var raw = window.Android.requestShizukuPermission(getBridgeToken());
    return raw ? JSON.parse(raw) : { ok: false, error: 'Empty response' };
  } catch (e) {
    return { ok: false, error: String(e && e.message ? e.message : e) };
  }
}

function setScopeSync(scope, enabled) {
  try {
    if (!window.Android || typeof window.Android.setShizukuScope !== 'function') {
      return { ok: false, code: 'NO_BRIDGE', error: 'Android Shizuku bridge unavailable' };
    }
    var raw = window.Android.setShizukuScope(getBridgeToken(), String(scope || ''), !!enabled);
    return raw ? JSON.parse(raw) : { ok: false, error: 'Empty response' };
  } catch (e) {
    return { ok: false, error: String(e && e.message ? e.message : e) };
  }
}

function openManagerSync() {
  try {
    if (!window.Android || typeof window.Android.openShizukuManager !== 'function') {
      return { ok: false, code: 'NO_BRIDGE', error: 'Android Shizuku bridge unavailable' };
    }
    var raw = window.Android.openShizukuManager(getBridgeToken());
    return raw ? JSON.parse(raw) : { ok: false, error: 'Empty response' };
  } catch (e) {
    return { ok: false, error: String(e && e.message ? e.message : e) };
  }
}

function hubCall(command, payload, timeoutMs) {
  return new Promise(function (resolve) {
    if (!window.Android || typeof window.Android.shizukuHubCall !== 'function') {
      resolve({ ok: false, code: 'NO_BRIDGE', error: 'Android Shizuku hub bridge unavailable' });
      return;
    }
    var id = 'shz_' + (nextHubCallId++) + '_' + Date.now();
    var limit = typeof timeoutMs === 'number' ? timeoutMs : 30000;
    var timer = setTimeout(function () {
      if (pendingHubCalls[id]) {
        delete pendingHubCalls[id];
        resolve({ ok: false, code: 'TIMEOUT', error: 'Shizuku+ request timed out' });
      }
    }, limit);
    pendingHubCalls[id] = { resolve: resolve, timer: timer };
    try {
      window.Android.shizukuHubCall(
        getBridgeToken(),
        id,
        JSON.stringify({ command: command, payload: payload || {} })
      );
    } catch (e) {
      clearTimeout(timer);
      delete pendingHubCalls[id];
      resolve({ ok: false, code: 'BRIDGE_ERROR', error: String(e && e.message ? e.message : e) });
    }
  });
}

function escHtml(s) {
  return String(s == null ? '' : s)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}
