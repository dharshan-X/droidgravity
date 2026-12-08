(function(){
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

/*
 * patches/shizuku_plus/modal.js - Themed Shizuku+ Control Hub modal UI.
 */
'use strict';

var SHZ_STYLE_ID = 'ag-shizuku-hub-style';
var SHZ_MODAL_ID = 'ag-shizuku-hub-modal';
var SHZ_POLL_TIMER = null;

var SCOPE_ITEMS = [
  {
    key: 'shell_exec',
    label: 'Core Shell & Detached Exec',
    desc: 'Allows Shizuku.newProcess / SHIZUKU_DETACHED (and rish fallback) for elevated commands.'
  },
  {
    key: 'package_process',
    label: 'Package, Process & Backup',
    desc: 'Plus PackageGovernor, ActivityManagerPlus, and BackupRestorePlus (apk install, permissions, freeze).'
  },
  {
    key: 'storage_proxy',
    label: 'Privileged Storage & Inspector',
    desc: 'StorageProxy (/Android/data, OBB, tar/PFD) and AppInspector (logcat, dumpsys, /proc, PIDs).'
  },
  {
    key: 'ai_automation',
    label: 'AI Screen & UI Automation',
    desc: 'AICorePlus + PrivilegedDataSource UI hierarchy, tap/swipe/text injection, screenshots, AppOps.'
  },
  {
    key: 'device_window',
    label: 'Device, Window, Display & Tasks',
    desc: 'DeviceControlPlus settings/radios/display, WindowManagerPlus freeform/DeX, QS tiles, recents.'
  },
  {
    key: 'experimental_pii',
    label: 'Experimental & High-Risk Extensions',
    desc: 'SMS/Contacts/Location/WiFi PSKs, ApkPatcher temp-debug, OverlayManager, Dhizuku (requires Unrestricted access in Shizuku+).'
  }
];

function ensureHubStyles() {
  if (document.getElementById(SHZ_STYLE_ID)) return;
  var st = document.createElement('style');
  st.id = SHZ_STYLE_ID;
  st.textContent =
    '#' + SHZ_MODAL_ID + '{position:fixed;inset:0;z-index:2147483100;background:rgba(0,0,0,.64);display:flex;align-items:center;justify-content:center;padding:12px;backdrop-filter:blur(4px);font-family:inherit;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-card{width:100%;max-width:560px;max-height:88vh;display:flex;flex-direction:column;border-radius:14px;border:1px solid var(--border,rgba(255,255,255,.15));background:var(--background,#12141a);color:var(--foreground,#f3f4f6);box-shadow:0 22px 54px rgba(0,0,0,.6);overflow:hidden;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-hd{display:flex;align-items:center;justify-content:space-between;gap:8px;padding:12px 14px;border-bottom:1px solid var(--border,rgba(255,255,255,.12));}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-title-wrap{display:flex;align-items:center;gap:8px;min-width:0;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-title{font-size:14px;font-weight:600;white-space:nowrap;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-pill{font-size:11px;font-weight:600;padding:2px 8px;border-radius:999px;border:1px solid var(--border,rgba(255,255,255,.16));background:var(--secondary,rgba(255,255,255,.08));}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-pill[data-tone="plus"]{color:#34d399;border-color:rgba(52,211,153,.35);background:rgba(16,185,129,.12);}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-pill[data-tone="warn"]{color:#fbbf24;border-color:rgba(251,191,36,.35);background:rgba(245,158,11,.12);}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-pill[data-tone="err"]{color:#f87171;border-color:rgba(248,113,113,.35);background:rgba(239,68,68,.12);}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-body{padding:12px 14px;display:flex;flex-direction:column;gap:12px;overflow-y:auto;flex:1;min-height:0;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-sec{border:1px solid var(--border,rgba(255,255,255,.12));border-radius:10px;background:var(--card,rgba(255,255,255,.03));padding:10px 12px;display:flex;flex-direction:column;gap:8px;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-sec-hd{font-size:12px;font-weight:600;opacity:.9;display:flex;align-items:center;justify-content:space-between;gap:6px;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-grid{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:6px 10px;font-size:11.5px;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-kv{display:flex;flex-direction:column;gap:1px;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-k{opacity:.62;font-size:10.5px;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-v{font-weight:500;word-break:break-word;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-actions{display:flex;flex-wrap:wrap;gap:6px;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-btn{border-radius:8px;border:1px solid var(--border,rgba(255,255,255,.16));background:var(--secondary,rgba(255,255,255,.08));color:inherit;padding:6px 10px;font-size:12px;font-weight:500;cursor:pointer;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-btn:disabled{opacity:.48;cursor:not-allowed;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-btn-pri{background:var(--primary,#3b82f6);color:var(--primary-foreground,#fff);border-color:transparent;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-scope{display:flex;align-items:flex-start;justify-content:space-between;gap:10px;padding:6px 0;border-top:1px solid var(--border,rgba(255,255,255,.08));}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-scope:first-of-type{border-top:none;padding-top:2px;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-scope-lbl{font-size:12.5px;font-weight:500;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-scope-dsc{font-size:11px;opacity:.68;line-height:1.35;margin-top:2px;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-sw{width:38px;height:22px;flex-shrink:0;border-radius:999px;border:1px solid var(--border,rgba(255,255,255,.2));background:rgba(128,128,128,.3);position:relative;cursor:pointer;transition:background .15s;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-sw[data-on="1"]{background:var(--primary,#3b82f6);border-color:transparent;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-sw::after{content:"";position:absolute;top:2px;left:2px;width:16px;height:16px;border-radius:50%;background:#fff;transition:transform .15s;}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-sw[data-on="1"]::after{transform:translateX(16px);}' +
    '#' + SHZ_MODAL_ID + ' .ag-shz-out{font-family:ui-monospace,SFMono-Regular,Menlo,monospace;font-size:11px;line-height:1.4;white-space:pre-wrap;word-break:break-word;background:rgba(0,0,0,.28);border:1px solid var(--border,rgba(255,255,255,.1));border-radius:8px;padding:8px;max-height:160px;overflow-y:auto;}';
  (document.head || document.documentElement).appendChild(st);
}

function flavorLabel(st) {
  if (!st) return { text: 'Bridge Offline', tone: 'err' };
  if (st.serverFlavor === 'shizuku_plus') return { text: 'Shizuku+ Enhanced', tone: 'plus' };
  if (st.serverFlavor === 'sui') return { text: 'Sui Root', tone: 'plus' };
  if (st.serverFlavor === 'shizuku') {
    return st.permissionGranted
      ? { text: 'Stock Shizuku', tone: 'warn' }
      : { text: 'Permission Needed', tone: 'warn' };
  }
  if (st.serverFlavor === 'rish_only') return { text: 'Rish Fallback', tone: 'warn' };
  return { text: 'Unavailable', tone: 'err' };
}

function stopPollTimer() {
  if (SHZ_POLL_TIMER) {
    clearInterval(SHZ_POLL_TIMER);
    SHZ_POLL_TIMER = null;
  }
}

function closeShizukuHubModal() {
  stopPollTimer();
  var overlay = document.getElementById(SHZ_MODAL_ID);
  if (overlay && overlay.parentNode) {
    overlay.parentNode.removeChild(overlay);
  }
}

function renderModalContent(overlay, st, outText) {
  var badge = flavorLabel(st);
  var scopes = (st && st.scopes) || {};
  var scopesHtml = SCOPE_ITEMS.map(function (item) {
    var on = !!scopes[item.key];
    return (
      '<div class="ag-shz-scope">' +
        '<div>' +
          '<div class="ag-shz-scope-lbl">' + escHtml(item.label) + '</div>' +
          '<div class="ag-shz-scope-dsc">' + escHtml(item.desc) + '</div>' +
        '</div>' +
        '<button type="button" class="ag-shz-sw" role="switch" aria-checked="' + (on ? 'true' : 'false') + '" data-scope="' + escHtml(item.key) + '" data-on="' + (on ? '1' : '0') + '"></button>' +
      '</div>'
    );
  }).join('');

  var grantBtnText = st && st.permissionGranted ? 'Granted' : 'Request Permission';
  var grantDisabled = st && (st.permissionGranted || !st.binderAlive);
  var uidStr = (st && st.serverUid >= 0) ? String(st.serverUid) : '-';
  var apiStr = (st && st.serverApiVersion >= 0)
    ? ('v' + st.serverApiVersion + (st.serverPatchVersion >= 0 ? '.' + st.serverPatchVersion : ''))
    : '-';

  overlay.innerHTML =
    '<div class="ag-shz-card" role="dialog" aria-modal="true" data-testid="shizuku-plus-hub-modal">' +
      '<div class="ag-shz-hd">' +
        '<div class="ag-shz-title-wrap">' +
          '<span class="ag-shz-title">Shizuku+ API Integration</span>' +
          '<span class="ag-shz-pill" data-tone="' + escHtml(badge.tone) + '">' + escHtml(badge.text) + '</span>' +
        '</div>' +
        '<button type="button" class="ag-shz-btn" data-act="close">&times;</button>' +
      '</div>' +
      '<div class="ag-shz-body">' +
        '<div class="ag-shz-sec">' +
          '<div class="ag-shz-sec-hd"><span>Connection &amp; Capabilities</span><span style="font-size:11px;opacity:.7;">' + escHtml((st && st.transport) || 'none') + '</span></div>' +
          '<div class="ag-shz-grid">' +
            '<div class="ag-shz-kv"><span class="ag-shz-k">Binder / Enhanced</span><span class="ag-shz-v">' + escHtml((st && st.binderAlive ? 'Connected' : 'Disconnected') + (st && st.enhancedApi ? ' · Plus AIDLs' : '')) + '</span></div>' +
            '<div class="ag-shz-kv"><span class="ag-shz-k">UID / Server API</span><span class="ag-shz-v">' + escHtml(uidStr + ' · ' + apiStr) + '</span></div>' +
            '<div class="ag-shz-kv"><span class="ag-shz-k">SELinux Context</span><span class="ag-shz-v">' + escHtml((st && st.seLinuxContext) || '-') + '</span></div>' +
            '<div class="ag-shz-kv"><span class="ag-shz-k">Manager / Rish</span><span class="ag-shz-v">' + escHtml(((st && st.installedManager) || 'None') + ' · rish=' + (st && st.rishAvailable ? 'yes' : 'no')) + '</span></div>' +
          '</div>' +
          '<div class="ag-shz-actions">' +
            '<button type="button" class="ag-shz-btn ag-shz-btn-pri" data-act="req-perm"' + (grantDisabled ? ' disabled' : '') + '>' + escHtml(grantBtnText) + '</button>' +
            '<button type="button" class="ag-shz-btn" data-act="open-mgr">Open Manager</button>' +
            '<button type="button" class="ag-shz-btn" data-act="refresh">Refresh</button>' +
          '</div>' +
        '</div>' +
        '<div class="ag-shz-sec">' +
          '<div class="ag-shz-sec-hd"><span>Gateway &amp; Agent Capability Scopes</span><span style="font-size:11px;opacity:.65;">Enforced outside agy-sandbox</span></div>' +
          scopesHtml +
        '</div>' +
        '<div class="ag-shz-sec">' +
          '<div class="ag-shz-sec-hd"><span>Diagnostics &amp; Server Feed</span></div>' +
          '<div class="ag-shz-actions">' +
            '<button type="button" class="ag-shz-btn" data-act="probe-id">Probe id</button>' +
            '<button type="button" class="ag-shz-btn" data-act="probe-stats">Server Stats</button>' +
            '<button type="button" class="ag-shz-btn" data-act="logs">Server Logs</button>' +
          '</div>' +
          '<div class="ag-shz-out" data-field="out">' + escHtml(outText || 'Ready. Use agy-plus CLI in BypassSandbox or gateway tools.') + '</div>' +
        '</div>' +
      '</div>' +
    '</div>';
}

function openShizukuHubModal() {
  ensureHubStyles();
  closeShizukuHubModal();

  var overlay = document.createElement('div');
  overlay.id = SHZ_MODAL_ID;
  document.body.appendChild(overlay);

  var currentStatus = getStatusSync();
  var currentOut = '';

  function redraw(outMsg) {
    if (typeof outMsg === 'string') currentOut = outMsg;
    renderModalContent(overlay, currentStatus, currentOut);
    bindHandlers();
    emitStatusUpdated(currentStatus);
  }

  function refresh(outMsg) {
    currentStatus = getStatusSync();
    redraw(outMsg);
  }

  function bindHandlers() {
    overlay.onclick = function (e) {
      if (e.target === overlay) closeShizukuHubModal();
    };
    var closeBtn = overlay.querySelector('[data-act="close"]');
    if (closeBtn) closeBtn.onclick = closeShizukuHubModal;

    var reqBtn = overlay.querySelector('[data-act="req-perm"]');
    if (reqBtn) {
      reqBtn.onclick = function () {
        var r = requestPermissionSync();
        refresh(JSON.stringify(r, null, 2));
        stopPollTimer();
        var tries = 0;
        SHZ_POLL_TIMER = setInterval(function () {
          tries++;
          currentStatus = getStatusSync();
          if ((currentStatus && currentStatus.permissionGranted) || tries >= 20) {
            stopPollTimer();
            redraw(currentStatus && currentStatus.permissionGranted ? 'Permission granted.' : currentOut);
          }
        }, 500);
      };
    }

    var mgrBtn = overlay.querySelector('[data-act="open-mgr"]');
    if (mgrBtn) {
      mgrBtn.onclick = function () {
        var r = openManagerSync();
        redraw(JSON.stringify(r, null, 2));
      };
    }

    var refBtn = overlay.querySelector('[data-act="refresh"]');
    if (refBtn) {
      refBtn.onclick = function () {
        hubCall('shizuku_status', { probe: true }, 10000).then(function (r) {
          if (r && r.ok) currentStatus = r;
          redraw(JSON.stringify(r, null, 2));
        });
      };
    }

    var idBtn = overlay.querySelector('[data-act="probe-id"]');
    if (idBtn) {
      idBtn.onclick = function () {
        redraw('Running id via Shizuku Binder/fallback...');
        hubCall('shizuku_exec', { cmd: 'id', timeout_ms: 8000 }, 10000).then(function (r) {
          redraw(JSON.stringify(r, null, 2));
        });
      };
    }

    var statsBtn = overlay.querySelector('[data-act="probe-stats"]');
    if (statsBtn) {
      statsBtn.onclick = function () {
        redraw('Querying AICorePlus server stats...');
        hubCall('plus_ai', { action: 'server_stats' }, 10000).then(function (r) {
          redraw(JSON.stringify(r, null, 2));
        });
      };
    }

    var logsBtn = overlay.querySelector('[data-act="logs"]');
    if (logsBtn) {
      logsBtn.onclick = function () {
        redraw('Fetching Shizuku+ server logs...');
        hubCall('shizuku_logs', {}, 10000).then(function (r) {
          redraw(JSON.stringify(r, null, 2));
        });
      };
    }

    function bindScopeSwitch(sw) {
      sw.onclick = function () {
        var scope = sw.getAttribute('data-scope');
        var nxt = sw.getAttribute('data-on') !== '1';
        var res = setScopeSync(scope, nxt);
        currentStatus = getStatusSync();
        redraw(res && res.ok ? ('Scope "' + scope + '" -> ' + (nxt ? 'ON' : 'OFF')) : JSON.stringify(res, null, 2));
      };
    }

    var switches = overlay.querySelectorAll('.ag-shz-sw[data-scope]');
    for (var i = 0; i < switches.length; i++) {
      bindScopeSwitch(switches[i]);
    }
  }

  redraw('');
}

/*
 * patches/shizuku_plus/install.js - Installs window.__agShizukuPlus API and Settings UI helpers.
 */
'use strict';

if (typeof window !== 'undefined' && !window.__agShizukuPlus) {
  window.__agShizukuPlus = {
    openModal: openShizukuHubModal,
    closeModal: closeShizukuHubModal,
    getStatus: getStatusSync,
    requestPermission: requestPermissionSync,
    setScope: setScopeSync,
    openManager: openManagerSync,
    hubCall: hubCall,
    formatSummary: function (st) {
      if (!st) return 'Shizuku bridge offline · Configure permissions & scopes';
      var b = flavorLabel(st);
      var uid = (st.serverUid >= 0) ? (' · UID ' + st.serverUid) : '';
      return b.text + uid + (st.permissionGranted ? ' · Tap Configure to manage scopes' : ' · Tap Configure to grant access');
    }
  };
}


})();
