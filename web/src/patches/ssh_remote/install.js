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
