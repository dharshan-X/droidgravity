(function(){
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

/*
 * patches/ssh_remote/ui.js - SSH Remote folder browser, auth prompt, and device sshd panel.
 */
'use strict';

var STYLE_ID = 'ag-ssh-remote-style';
var MODAL_ID = 'ag-ssh-remote-modal';
var PANEL_CLASS = 'ag-ssh-device-panel';

function ensureStyles() {
  if (document.getElementById(STYLE_ID)) return;
  var st = document.createElement('style');
  st.id = STYLE_ID;
  st.textContent =
    '#' + MODAL_ID + '{position:fixed;inset:0;z-index:2147483000;pointer-events:auto;background:rgba(0,0,0,.62);display:flex;align-items:center;justify-content:center;padding:12px;backdrop-filter:blur(3px);font-family:inherit;}' +
    '#' + MODAL_ID + ' .ag-ssh-card{width:100%;max-width:520px;max-height:86vh;display:flex;flex-direction:column;border-radius:14px;border:1px solid var(--border,rgba(255,255,255,.14));background:var(--background,#141418);color:var(--foreground,#f3f4f6);box-shadow:0 20px 50px rgba(0,0,0,.55);overflow:hidden;}' +
    '#' + MODAL_ID + ' .ag-ssh-hd{display:flex;align-items:center;justify-content:space-between;gap:8px;padding:12px 14px;border-bottom:1px solid var(--border,rgba(255,255,255,.12));}' +
    '#' + MODAL_ID + ' .ag-ssh-title{font-size:14px;font-weight:600;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;}' +
    '#' + MODAL_ID + ' .ag-ssh-body{padding:12px 14px;display:flex;flex-direction:column;gap:10px;overflow:hidden;flex:1;min-height:0;}' +
    '#' + MODAL_ID + ' .ag-ssh-row{display:flex;align-items:center;gap:6px;}' +
    '#' + MODAL_ID + ' .ag-ssh-in{flex:1;min-width:0;border-radius:8px;border:1px solid var(--border,rgba(255,255,255,.18));background:var(--card,rgba(255,255,255,.04));color:inherit;padding:7px 10px;font-size:13px;outline:none;}' +
    '#' + MODAL_ID + ' .ag-ssh-btn{border-radius:8px;border:1px solid var(--border,rgba(255,255,255,.16));background:var(--secondary,rgba(255,255,255,.08));color:inherit;padding:7px 11px;font-size:12px;font-weight:500;cursor:pointer;white-space:nowrap;}' +
    '#' + MODAL_ID + ' .ag-ssh-btn:disabled{opacity:.45;cursor:not-allowed;}' +
    '#' + MODAL_ID + ' .ag-ssh-btn-pri{background:var(--primary,#3b82f6);color:var(--primary-foreground,#fff);border-color:transparent;}' +
    '#' + MODAL_ID + ' .ag-ssh-list{flex:1;min-height:170px;max-height:46vh;overflow-y:auto;border:1px solid var(--border,rgba(255,255,255,.12));border-radius:10px;padding:4px;}' +
    '#' + MODAL_ID + ' .ag-ssh-item{display:flex;align-items:center;gap:8px;width:100%;text-align:left;padding:8px 10px;border-radius:7px;border:none;background:transparent;color:inherit;font-size:13px;cursor:pointer;}' +
    '#' + MODAL_ID + ' .ag-ssh-item:hover{background:var(--secondary,rgba(255,255,255,.08));}' +
    '#' + MODAL_ID + ' .ag-ssh-item[data-dir="0"]{opacity:.62;cursor:default;}' +
    '#' + MODAL_ID + ' .ag-ssh-err{font-size:12px;color:#f87171;background:rgba(239,68,68,.12);border:1px solid rgba(239,68,68,.3);border-radius:8px;padding:7px 10px;word-break:break-word;}' +
    '#' + MODAL_ID + ' .ag-ssh-ft{display:flex;align-items:center;justify-content:space-between;gap:8px;padding:10px 14px;border-top:1px solid var(--border,rgba(255,255,255,.12));}' +
    '.' + PANEL_CLASS + '{margin-top:8px;padding:9px 10px;border-radius:10px;border:1px solid var(--border,rgba(255,255,255,.14));background:var(--secondary,rgba(255,255,255,.04));font-size:12px;display:flex;flex-direction:column;gap:6px;}' +
    '.' + PANEL_CLASS + ' .ag-ssh-mini{display:inline-flex;align-items:center;gap:4px;border-radius:6px;border:1px solid var(--border,rgba(255,255,255,.16));background:var(--background,rgba(0,0,0,.2));color:inherit;padding:3px 8px;font-size:11px;cursor:pointer;}';
  (document.head || document.documentElement).appendChild(st);
}

function closeModal(overlay) {
  if (overlay && overlay.parentNode) {
    overlay.parentNode.removeChild(overlay);
  }
}

function showPasswordPrompt(host, hintText) {
  return new Promise(function (resolve) {
    ensureStyles();
    var existing = document.getElementById(MODAL_ID);
    if (existing) closeModal(existing);

    var overlay = document.createElement('div');
    overlay.id = MODAL_ID;
    overlay.innerHTML =
      '<div class="ag-ssh-card" role="dialog" aria-modal="true">' +
        '<div class="ag-ssh-hd">' +
          '<span class="ag-ssh-title">SSH Authentication &middot; ' + escHtml(host) + '</span>' +
          '<button type="button" class="ag-ssh-btn" data-act="cancel">Cancel</button>' +
        '</div>' +
        '<form class="ag-ssh-body" data-form="pw">' +
          '<div style="font-size:12px;opacity:.82">' + escHtml(hintText || 'Enter password for remote SSH host:') + '</div>' +
          '<input type="password" class="ag-ssh-in" data-field="pw" placeholder="SSH password" autocomplete="current-password" />' +
          '<label style="display:flex;align-items:center;gap:6px;font-size:12px;opacity:.85">' +
            '<input type="checkbox" data-field="keep" checked /> Remember for this app session' +
          '</label>' +
          '<div class="ag-ssh-ft" style="padding:8px 0 0;border-top:none;">' +
            '<span style="font-size:11px;opacity:.65">Encrypted in transit via OpenSSH</span>' +
            '<button type="submit" class="ag-ssh-btn ag-ssh-btn-pri">Connect</button>' +
          '</div>' +
        '</form>' +
      '</div>';

    document.body.appendChild(overlay);
    var pwIn = overlay.querySelector('[data-field="pw"]');
    var keepCb = overlay.querySelector('[data-field="keep"]');
    setTimeout(function () { if (pwIn) pwIn.focus(); }, 30);

    function finish(val) {
      closeModal(overlay);
      resolve(val);
    }

    overlay.querySelector('[data-act="cancel"]').addEventListener('click', function () { finish(null); });
    overlay.addEventListener('click', function (e) { if (e.target === overlay) finish(null); });
    overlay.querySelector('[data-form="pw"]').addEventListener('submit', function (e) {
      e.preventDefault();
      var pw = pwIn ? pwIn.value : '';
      if (!pw) return;
      finish({ password: pw, remember: !!(keepCb && keepCb.checked) });
    });
  });
}

function showRemoteFolderModal(host, opts) {
  opts = opts || {};
  var configFile = opts.configFile || null;
  var cKey = cacheKey(host, configFile);
  var notifyProgress = typeof opts.onProgress === 'function' ? opts.onProgress : function () {};

  return new Promise(async function (resolve) {
    var password = sessionPasswords[cKey] || null;
    notifyProgress('Connecting to ' + host + '...');

    var probe = await callRemote({
      action: 'probe',
      host: host,
      configFile: configFile,
      password: password
    }, 30000);

    if (!probe.ok && probe.needsPassword) {
      var ans = await showPasswordPrompt(host, probe.error || 'SSH password required');
      if (!ans) {
        resolve({ ok: false, code: 'CANCELLED', message: 'Cancelled by user' });
        return;
      }
      password = ans.password;
      if (ans.remember) {
        sessionPasswords[cKey] = password;
      }
      notifyProgress('Authenticating to ' + host + '...');
      probe = await callRemote({
        action: 'probe',
        host: host,
        configFile: configFile,
        password: password
      }, 30000);
      if (!probe.ok && !probe.needsPassword && ans.remember) {
        delete sessionPasswords[cKey];
      }
    }

    if (!probe.ok) {
      if (probe.needsPassword) delete sessionPasswords[cKey];
      resolve({
        ok: false,
        code: probe.code || 'SSH_CONNECT_FAILED',
        message: probe.error || ('Could not connect to ' + host)
      });
      return;
    }

    ensureStyles();
    var existing = document.getElementById(MODAL_ID);
    if (existing) closeModal(existing);

    var overlay = document.createElement('div');
    overlay.id = MODAL_ID;
    overlay.innerHTML =
      '<div class="ag-ssh-card" role="dialog" aria-modal="true" data-testid="ssh-remote-browser">' +
        '<div class="ag-ssh-hd">' +
          '<span class="ag-ssh-title">SSH Host &middot; ' + escHtml(host) +
            (probe.remoteHostname ? ' (' + escHtml(probe.remoteHostname) + ')' : '') + '</span>' +
          '<button type="button" class="ag-ssh-btn" data-act="close">Cancel</button>' +
        '</div>' +
        '<div class="ag-ssh-body">' +
          '<div class="ag-ssh-row">' +
            '<button type="button" class="ag-ssh-btn" data-act="up" title="Parent directory">.. Up</button>' +
            '<input type="text" class="ag-ssh-in" data-field="path" placeholder="/path/to/project" />' +
            '<button type="button" class="ag-ssh-btn" data-act="go">Go</button>' +
          '</div>' +
          '<div class="ag-ssh-err" data-field="err" style="display:none;"></div>' +
          '<div class="ag-ssh-list" data-field="list"></div>' +
        '</div>' +
        '<div class="ag-ssh-ft">' +
          '<span style="font-size:11px;opacity:.75;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;" data-field="summary">Pick a remote project directory</span>' +
          '<button type="button" class="ag-ssh-btn ag-ssh-btn-pri" data-act="sync">Sync &amp; Open Project</button>' +
        '</div>' +
      '</div>';

    document.body.appendChild(overlay);

    var pathIn = overlay.querySelector('[data-field="path"]');
    var errEl = overlay.querySelector('[data-field="err"]');
    var listEl = overlay.querySelector('[data-field="list"]');
    var summaryEl = overlay.querySelector('[data-field="summary"]');
    var upBtn = overlay.querySelector('[data-act="up"]');
    var goBtn = overlay.querySelector('[data-act="go"]');
    var syncBtn = overlay.querySelector('[data-act="sync"]');
    var closeBtn = overlay.querySelector('[data-act="close"]');

    var currentPath = opts.initialPath || probe.home || '/';
    var parentPath = null;
    var busy = false;
    var settled = false;

    function done(out) {
      if (settled) return;
      settled = true;
      closeModal(overlay);
      resolve(out);
    }

    function setErr(msg) {
      if (msg) {
        errEl.textContent = msg;
        errEl.style.display = 'block';
      } else {
        errEl.style.display = 'none';
      }
    }

    function setBusy(flag, label) {
      busy = flag;
      upBtn.disabled = flag || !parentPath;
      goBtn.disabled = flag;
      syncBtn.disabled = flag;
      syncBtn.textContent = flag && label ? label : 'Sync & Open Project';
    }

    async function loadDir(targetPath) {
      setErr('');
      pathIn.value = targetPath || '/';
      setBusy(true, 'Listing...');
      listEl.innerHTML = '<div style="padding:14px;font-size:12px;opacity:.7;">Loading remote folders...</div>';
      var res = await callRemote({
        action: 'ls',
        host: host,
        path: targetPath,
        configFile: configFile,
        password: password
      }, 30000);
      setBusy(false);
      if (!res.ok) {
        listEl.innerHTML = '';
        setErr(res.error || 'Failed to list remote directory');
        return;
      }
      currentPath = res.path || targetPath;
      parentPath = res.parent || null;
      pathIn.value = currentPath;
      upBtn.disabled = !parentPath;
      summaryEl.textContent = currentPath + ' (' + (res.dirCount || 0) + ' dirs, ' + (res.fileCount || 0) + ' files)';

      var entries = Array.isArray(res.entries) ? res.entries : [];
      if (!entries.length) {
        listEl.innerHTML = '<div style="padding:14px;font-size:12px;opacity:.65;">Empty directory (tap Sync & Open Project to use this folder)</div>';
        return;
      }
      listEl.innerHTML = '';
      entries.forEach(function (item) {
        var btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'ag-ssh-item';
        btn.setAttribute('data-dir', item.isDir ? '1' : '0');
        btn.innerHTML =
          '<span style="width:18px;text-align:center;flex-shrink:0;">' + (item.isDir ? '&#128193;' : '&#128196;') + '</span>' +
          '<span style="flex:1;min-width:0;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;">' + escHtml(item.name) + '</span>';
        if (item.isDir) {
          btn.addEventListener('click', function () {
            if (!busy) loadDir(item.path);
          });
        }
        listEl.appendChild(btn);
      });
    }

    closeBtn.addEventListener('click', function () {
      done({ ok: false, code: 'CANCELLED', message: 'Cancelled by user' });
    });
    upBtn.addEventListener('click', function () {
      if (!busy && parentPath) loadDir(parentPath);
    });
    goBtn.addEventListener('click', function () {
      if (!busy && pathIn.value.trim()) loadDir(pathIn.value.trim());
    });
    pathIn.addEventListener('keydown', function (e) {
      if (e.key === 'Enter' && !busy && pathIn.value.trim()) {
        e.preventDefault();
        loadDir(pathIn.value.trim());
      }
    });
    syncBtn.addEventListener('click', async function () {
      if (busy) return;
      var target = (pathIn.value || currentPath || '').trim();
      if (!target) return;
      setErr('');
      setBusy(true, 'Syncing files...');
      notifyProgress('Syncing ' + host + ':' + target + '...');
      var syncRes = await callRemote({
        action: 'sync_pull',
        host: host,
        remotePath: target,
        configFile: configFile,
        password: password
      }, 180000);
      if (!syncRes.ok) {
        setBusy(false);
        setErr(syncRes.error || 'Sync failed');
        return;
      }
      openSyncedLocalPath(syncRes.localPath);
      done({ ok: true, localPath: syncRes.localPath, remotePath: target });
    });

    loadDir(currentPath);
  });
}

function renderDeviceSshPanel(dialogEl) {
  if (!dialogEl || dialogEl.querySelector('.' + PANEL_CLASS)) return;
  ensureStyles();
  var st = getDeviceSshStatus();
  var panel = document.createElement('div');
  panel.className = PANEL_CLASS;

  var clientPub = (cachedHostData && cachedHostData.clientPublicKey) || '';
  var workspaces = (cachedHostData && cachedHostData.workspaces) || [];
  var stText = st
    ? (st.running ? ('Running · port ' + st.port) : (st.enabled ? 'Enabled (starting)' : 'Stopped'))
    : 'Status unavailable';
  var cmd = (st && st.connect_commands && st.connect_commands.length)
    ? st.connect_commands[0]
    : (st && st.adb_command) || '';

  var html =
    '<div style="display:flex;align-items:center;justify-content:space-between;gap:6px;font-weight:600;">' +
      '<span>This Device SSH Host (sshd): ' + escHtml(stText) + '</span>' +
    '</div>';

  if (cmd) {
    html +=
      '<div style="display:flex;align-items:center;justify-content:space-between;gap:6px;">' +
        '<code style="overflow:hidden;text-overflow:ellipsis;white-space:nowrap;opacity:.85;">' + escHtml(cmd) + '</code>' +
        '<button type="button" class="ag-ssh-mini" data-copy-cmd="1">Copy</button>' +
      '</div>';
  }
  if (st && st.initial_password) {
    html +=
      '<div style="display:flex;align-items:center;justify-content:space-between;gap:6px;">' +
        '<span style="opacity:.8;">Init pass: <code>' + escHtml(st.initial_password) + '</code></span>' +
        '<button type="button" class="ag-ssh-mini" data-copy-pw="1">Copy</button>' +
      '</div>';
  }
  if (clientPub) {
    html +=
      '<div style="display:flex;align-items:center;justify-content:space-between;gap:6px;">' +
        '<span style="opacity:.78;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;">Device Key: ' + escHtml(clientPub.slice(0, 38)) + '...</span>' +
        '<button type="button" class="ag-ssh-mini" data-copy-pub="1">Copy Key</button>' +
      '</div>';
  }
  if (workspaces.length > 0) {
    html += '<div style="margin-top:2px;font-weight:600;">Synced SSH Projects</div>';
    workspaces.slice(0, 3).forEach(function (ws, idx) {
      html +=
        '<div style="display:flex;align-items:center;justify-content:space-between;gap:6px;">' +
          '<span style="overflow:hidden;text-overflow:ellipsis;white-space:nowrap;opacity:.85;" title="' + escHtml(ws.localPath) + '">' +
            escHtml(ws.host + ':' + ws.remotePath) +
          '</span>' +
          '<span style="display:inline-flex;gap:4px;flex-shrink:0;">' +
            '<button type="button" class="ag-ssh-mini" data-ws-open="' + idx + '">Open</button>' +
            '<button type="button" class="ag-ssh-mini" data-ws-pull="' + idx + '">Pull</button>' +
            '<button type="button" class="ag-ssh-mini" data-ws-push="' + idx + '">Push</button>' +
          '</span>' +
        '</div>';
    });
  }

  panel.innerHTML = html;
  dialogEl.appendChild(panel);

  var copyCmdBtn = panel.querySelector('[data-copy-cmd]');
  if (copyCmdBtn) {
    copyCmdBtn.addEventListener('click', function () {
      if (copyText(cmd)) copyCmdBtn.textContent = 'Copied';
    });
  }
  var copyPwBtn = panel.querySelector('[data-copy-pw]');
  if (copyPwBtn && st && st.initial_password) {
    copyPwBtn.addEventListener('click', function () {
      if (copyText(st.initial_password)) copyPwBtn.textContent = 'Copied';
    });
  }
  var copyPubBtn = panel.querySelector('[data-copy-pub]');
  if (copyPubBtn && clientPub) {
    copyPubBtn.addEventListener('click', function () {
      if (copyText(clientPub)) copyPubBtn.textContent = 'Copied';
    });
  }

  Array.prototype.forEach.call(panel.querySelectorAll('[data-ws-open]'), function (btn) {
    btn.addEventListener('click', function () {
      var ws = workspaces[Number(btn.getAttribute('data-ws-open'))];
      if (!ws) return;
      openSyncedLocalPath(ws.localPath);
      var esc = new KeyboardEvent('keydown', { key: 'Escape', bubbles: true });
      dialogEl.dispatchEvent(esc);
    });
  });

  Array.prototype.forEach.call(panel.querySelectorAll('[data-ws-pull]'), function (btn) {
    btn.addEventListener('click', async function () {
      var ws = workspaces[Number(btn.getAttribute('data-ws-pull'))];
      if (!ws) return;
      btn.textContent = '...';
      btn.disabled = true;
      var pw = sessionPasswords[cacheKey(ws.host, ws.configFile)] || null;
      var r = await callRemote({
        action: 'sync_pull',
        host: ws.host,
        remotePath: ws.remotePath,
        localPath: ws.localPath,
        configFile: ws.configFile,
        password: pw
      }, 180000);
      btn.disabled = false;
      btn.textContent = r.ok ? 'Synced' : 'Err';
    });
  });

  Array.prototype.forEach.call(panel.querySelectorAll('[data-ws-push]'), function (btn) {
    btn.addEventListener('click', async function () {
      var ws = workspaces[Number(btn.getAttribute('data-ws-push'))];
      if (!ws) return;
      btn.textContent = '...';
      btn.disabled = true;
      var pw = sessionPasswords[cacheKey(ws.host, ws.configFile)] || null;
      var r = await callRemote({
        action: 'sync_push',
        localPath: ws.localPath,
        host: ws.host,
        remotePath: ws.remotePath,
        configFile: ws.configFile,
        password: pw
      }, 180000);
      btn.disabled = false;
      btn.textContent = r.ok ? 'Pushed' : 'Err';
    });
  });
}

function installDialogObserver() {
  if (typeof MutationObserver !== 'function') return;
  var obs = new MutationObserver(function () {
    var dlg = document.querySelector('[data-testid="ssh-connect-dialog"]');
    if (dlg) renderDeviceSshPanel(dlg);
  });
  if (document.body) {
    obs.observe(document.body, { childList: true, subtree: true });
  } else {
    document.addEventListener('DOMContentLoaded', function () {
      if (document.body) obs.observe(document.body, { childList: true, subtree: true });
    }, { once: true });
  }
}

/*
 * patches/ssh_remote/install.js - Installs window.sshRemote and mounts dialog enhancements.
 */
'use strict';

if (typeof window !== 'undefined' && !window.sshRemote) {
  window.sshRemote = {
    kind: 'local',

    getState: function () {
      return Promise.resolve({
        currentHost: null,
        connected: [],
        connectedHosts: []
      });
    },

    listHosts: function (opts) {
      var cfg = (opts && opts.configFile) || null;
      return callRemote({ action: 'list_hosts', configFile: cfg }, 15000).then(function (res) {
        if (res && res.ok) {
          cachedHostData = res;
          var dlg = document.querySelector('[data-testid="ssh-connect-dialog"]');
          if (dlg) {
            var old = dlg.querySelector('.' + PANEL_CLASS);
            if (old && old.parentNode) old.parentNode.removeChild(old);
            renderDeviceSshPanel(dlg);
          }
          return {
            recent: Array.isArray(res.recent) ? res.recent : [],
            recentHosts: Array.isArray(res.recentHosts) ? res.recentHosts : [],
            recentConfigFiles: res.recentConfigFiles || {},
            configHosts: Array.isArray(res.configHosts) ? res.configHosts : []
          };
        }
        return {
          recent: [],
          recentHosts: [],
          recentConfigFiles: {},
          configHosts: []
        };
      });
    },

    connect: function (host, opts) {
      return showRemoteFolderModal(host, opts || {});
    },

    forgetRecentHost: function (item) {
      if (!item || !item.host) return Promise.resolve();
      return callRemote({
        action: 'forget',
        host: item.host,
        configFile: item.configFile || null
      }, 10000);
    },

    openLocalWindow: function () {
      return Promise.resolve({ ok: true });
    },

    stopServer: function () {
      return Promise.resolve({ ok: true });
    }
  };

  window.__agSshRemote = {
    callRemote: callRemote,
    openRemoteBrowser: showRemoteFolderModal,
    openLocalPath: openSyncedLocalPath,
    getDeviceSshStatus: getDeviceSshStatus
  };

  installDialogObserver();
}


})();
