/**
 * patches/terminal_mobile/ime-resize.js - Soft-keyboard viewport refit & font scale.
 */
function loadTermFontScale(global) {
  try {
    var raw = global.localStorage.getItem(TERM_CFG.fontScaleKey);
    var n = parseFloat(raw);
    if (!isNaN(n) && n >= TERM_CFG.minScale && n <= TERM_CFG.maxScale) {
      return n;
    }
  } catch (_) {}
  return 1.0;
}

function applyTermFontScale(global, doc, scale) {
  var clamped = Math.max(TERM_CFG.minScale, Math.min(TERM_CFG.maxScale, Math.round(scale * 100) / 100));
  try {
    global.localStorage.setItem(TERM_CFG.fontScaleKey, String(clamped));
  } catch (_) {}

  var style = doc.getElementById(TERM_CFG.fontStyleId);
  if (!style) {
    style = doc.createElement('style');
    style.id = TERM_CFG.fontStyleId;
    (doc.head || doc.documentElement).appendChild(style);
  }
  if (Math.abs(clamped - 1.0) < 0.01) {
    style.textContent = '';
  } else {
    style.textContent =
      '.xterm .xterm-screen { zoom: ' + clamped + '; }\n';
  }
  triggerXtermResize(global);
  return clamped;
}

function triggerXtermResize(global) {
  try {
    global.dispatchEvent(new Event('resize'));
    global.setTimeout(function () {
      try { global.dispatchEvent(new Event('resize')); } catch (_) {}
    }, 120);
  } catch (_) {}
}

function syncBarWithKeyboard(global, bar) {
  if (!bar) return;
  try {
    var vv = global.visualViewport;
    if (vv) {
      var bottomInset = Math.max(0, Math.round(global.innerHeight - vv.height - vv.offsetTop));
      bar.style.bottom = bottomInset + 'px';
    }
  } catch (_) {}
}

function installImeResizeHooks(global, doc, onViewportChange) {
  var resizeTimer = null;
  function handleVv() {
    if (onViewportChange) onViewportChange();
    if (resizeTimer) global.clearTimeout(resizeTimer);
    resizeTimer = global.setTimeout(function () {
      triggerXtermResize(global);
    }, 80);
  }

  try {
    if (global.visualViewport) {
      global.visualViewport.addEventListener('resize', handleVv, { passive: true });
      global.visualViewport.addEventListener('scroll', onViewportChange || function () {}, { passive: true });
    }
  } catch (_) {}
}
