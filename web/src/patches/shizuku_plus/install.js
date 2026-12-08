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
