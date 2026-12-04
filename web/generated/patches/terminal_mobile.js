(function(){
/**
 * patches/terminal_mobile/config.js - Configuration and key definitions for mobile xterm toolbar.
 */
var TERM_CFG = {
  barId: 'ag-terminal-bar',
  styleId: 'ag-terminal-mobile-style',
  fontStyleId: 'ag-terminal-font-style',
  fontScaleKey: 'ag_term_font_scale',
  collapsedKey: 'ag_term_bar_collapsed',
  minScale: 0.75,
  maxScale: 1.60,
  stepScale: 0.10,
  keys: [
    { id: 'esc', label: 'ESC', type: 'key', key: 'Escape', code: 'Escape', keyCode: 27 },
    { id: 'tab', label: 'TAB', type: 'key', key: 'Tab', code: 'Tab', keyCode: 9 },
    { id: 'ctrl', label: 'CTRL', type: 'mod', mod: 'ctrl' },
    { id: 'alt', label: 'ALT', type: 'mod', mod: 'alt' },
    { id: 'left', label: '←', type: 'key', key: 'ArrowLeft', code: 'ArrowLeft', keyCode: 37 },
    { id: 'down', label: '↓', type: 'key', key: 'ArrowDown', code: 'ArrowDown', keyCode: 40 },
    { id: 'up', label: '↑', type: 'key', key: 'ArrowUp', code: 'ArrowUp', keyCode: 38 },
    { id: 'right', label: '→', type: 'key', key: 'ArrowRight', code: 'ArrowRight', keyCode: 39 },
    { id: 'slash', label: '/', type: 'char', ch: '/' },
    { id: 'pipe', label: '|', type: 'char', ch: '|' },
    { id: 'tilde', label: '~', type: 'char', ch: '~' },
    { id: 'dash', label: '-', type: 'char', ch: '-' },
    { id: 'ctrlc', label: '^C', type: 'combo', key: 'c', code: 'KeyC', keyCode: 67, ctrl: true },
    { id: 'ctrld', label: '^D', type: 'combo', key: 'd', code: 'KeyD', keyCode: 68, ctrl: true },
    { id: 'ctrll', label: '^L', type: 'combo', key: 'l', code: 'KeyL', keyCode: 76, ctrl: true },
    { id: 'copy', label: 'Copy', type: 'action', action: 'copy' },
    { id: 'paste', label: 'Paste', type: 'action', action: 'paste' },
    { id: 'fontdown', label: 'A-', type: 'action', action: 'fontDown' },
    { id: 'fontup', label: 'A+', type: 'action', action: 'fontUp' },
    { id: 'kb', label: 'KB', type: 'action', action: 'keyboard' }
  ]
};

/**
 * patches/terminal_mobile/keys.js - Synthetic xterm key, modifier, and clipboard dispatch.
 */
function findActiveTerminalRoot(doc, lastXterm) {
  var active = doc.activeElement;
  if (active) {
    var closest = active.closest && active.closest('.xterm');
    if (closest && doc.contains(closest)) return closest;
  }
  if (lastXterm && doc.contains(lastXterm)) {
    return lastXterm;
  }
  var all = doc.querySelectorAll('.xterm');
  for (var i = 0; i < all.length; i++) {
    if (all[i].offsetParent !== null) return all[i];
  }
  return all.length ? all[0] : null;
}

function focusXtermTextarea(doc, xtermRoot, openIme) {
  if (!xtermRoot) return null;
  var ta = xtermRoot.querySelector('.xterm-helper-textarea');
  if (!ta) return null;
  try {
    ta.focus({ preventScroll: true });
    if (openIme && typeof ta.click === 'function') {
      ta.click();
    }
  } catch (_) {}
  return ta;
}

function sendKeyToXterm(ta, spec, ctrlActive, altActive) {
  if (!ta) return;
  var useCtrl = !!(spec.ctrl || ctrlActive);
  var useAlt = !!(spec.alt || altActive);

  var evInit = {
    key: spec.key,
    code: spec.code || '',
    keyCode: spec.keyCode || 0,
    which: spec.keyCode || 0,
    ctrlKey: useCtrl,
    altKey: useAlt,
    shiftKey: false,
    metaKey: false,
    bubbles: true,
    cancelable: true
  };

  try {
    var kd = new KeyboardEvent('keydown', evInit);
    ta.dispatchEvent(kd);
    var ku = new KeyboardEvent('keyup', evInit);
    ta.dispatchEvent(ku);
  } catch (_) {}
}

function sendCharToXterm(ta, ch, ctrlActive, altActive) {
  if (!ta || !ch) return;
  if (ctrlActive || altActive) {
    var code = ch.toUpperCase().charCodeAt(0);
    sendKeyToXterm(ta, { key: ch, code: '', keyCode: code }, ctrlActive, altActive);
    return;
  }
  try {
    ta.value = ch;
    var ie = new InputEvent('input', {
      data: ch,
      inputType: 'insertText',
      bubbles: true,
      cancelable: false
    });
    ta.dispatchEvent(ie);
    if (ta.value === ch) {
      ta.value = '';
    }
  } catch (_) {
    sendKeyToXterm(ta, { key: ch, keyCode: ch.charCodeAt(0) }, false, false);
  }
}

function pasteTextToXterm(ta, text) {
  if (!ta || !text) return;
  try {
    var dt = typeof DataTransfer === 'function' ? new DataTransfer() : null;
    if (dt) {
      dt.setData('text/plain', text);
      var ce = new ClipboardEvent('paste', {
        clipboardData: dt,
        bubbles: true,
        cancelable: true
      });
      if (!ta.dispatchEvent(ce)) {
        return;
      }
    }
  } catch (_) {}

  try {
    ta.value = text;
    ta.dispatchEvent(new InputEvent('input', {
      data: text,
      inputType: 'insertFromPaste',
      bubbles: true,
      cancelable: false
    }));
    if (ta.value === text) {
      ta.value = '';
    }
  } catch (_) {}
}

function readHostClipboard(global) {
  try {
    var tok = global.__AG_NATIVE_BRIDGE_TOKEN__;
    if (global.Android && typeof global.Android.readClipboard === 'function' && tok) {
      return Promise.resolve(global.Android.readClipboard(tok) || '');
    }
    if (global.navigator && global.navigator.clipboard && global.navigator.clipboard.readText) {
      return global.navigator.clipboard.readText();
    }
  } catch (_) {}
  return Promise.resolve('');
}

function writeHostClipboard(global, text) {
  try {
    var tok = global.__AG_NATIVE_BRIDGE_TOKEN__;
    if (global.Android && typeof global.Android.writeClipboard === 'function' && tok) {
      return Promise.resolve(!!global.Android.writeClipboard(tok, text));
    }
    if (global.navigator && global.navigator.clipboard && global.navigator.clipboard.writeText) {
      return global.navigator.clipboard.writeText(text).then(function () { return true; });
    }
  } catch (_) {}
  return Promise.resolve(false);
}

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

/**
 * patches/terminal_mobile/install.js - Builds and mounts the auto-docked Extra Keys bar.
 */
function injectTerminalStyles(doc) {
  if (doc.getElementById(TERM_CFG.styleId)) return;
  var style = doc.createElement('style');
  style.id = TERM_CFG.styleId;
  style.textContent = [
    '.xterm .xterm-viewport { touch-action: pan-y; -webkit-overflow-scrolling: touch; }',
    '#' + TERM_CFG.barId + ' {',
    '  position: fixed; left: 0; right: 0; bottom: 0; z-index: 2147483000;',
    '  display: none; align-items: center; gap: 4px; padding: 5px 6px;',
    '  background: rgba(24, 24, 28, 0.94); color: #e4e4e7;',
    '  border-top: 1px solid rgba(255, 255, 255, 0.14);',
    '  backdrop-filter: blur(8px); -webkit-backdrop-filter: blur(8px);',
    '  font-family: ui-monospace, SFMono-Regular, Menlo, monospace;',
    '  user-select: none; -webkit-user-select: none;',
    '}',
    '#' + TERM_CFG.barId + '.ag-term-visible { display: flex; }',
    '#' + TERM_CFG.barId + ' .ag-term-scroll {',
    '  display: flex; align-items: center; gap: 4px; flex: 1 1 auto;',
    '  overflow-x: auto; scrollbar-width: none; -ms-overflow-style: none;',
    '}',
    '#' + TERM_CFG.barId + ' .ag-term-scroll::-webkit-scrollbar { display: none; }',
    '#' + TERM_CFG.barId + ' .ag-term-btn {',
    '  flex: 0 0 auto; min-width: 34px; height: 30px; padding: 0 8px;',
    '  border-radius: 6px; border: 1px solid rgba(255, 255, 255, 0.14);',
    '  background: rgba(255, 255, 255, 0.08); color: #f4f4f5;',
    '  font-size: 12px; font-weight: 600; line-height: 28px; text-align: center;',
    '  touch-action: manipulation; cursor: pointer;',
    '}',
    '#' + TERM_CFG.barId + ' .ag-term-btn:active { background: rgba(255, 255, 255, 0.22); }',
    '#' + TERM_CFG.barId + ' .ag-term-btn.ag-active {',
    '  background: #2563eb; border-color: #60a5fa; color: #ffffff;',
    '}',
    '#' + TERM_CFG.barId + ' .ag-term-btn.ag-locked {',
    '  background: #7c3aed; border-color: #c4b5fd; color: #ffffff;',
    '}',
    '#' + TERM_CFG.barId + ' .ag-term-collapse {',
    '  flex: 0 0 auto; min-width: 28px; padding: 0 6px;',
    '}',
    '#' + TERM_CFG.barId + '.ag-term-collapsed .ag-term-scroll { display: none; }',
    '#' + TERM_CFG.barId + '.ag-term-collapsed { left: auto; right: 8px; width: auto; border: 1px solid rgba(255,255,255,0.16); border-radius: 8px 8px 0 0; }'
  ].join('\n');
  (doc.head || doc.documentElement).appendChild(style);
}

function installMobileTerminal(global, doc) {
  injectTerminalStyles(doc);

  var state = {
    lastXterm: null,
    ctrl: 0, // 0=off, 1=oneshot, 2=locked
    alt: 0,
    fontScale: loadTermFontScale(global),
    collapsed: false,
    visible: false
  };

  try {
    state.collapsed = global.localStorage.getItem(TERM_CFG.collapsedKey) === 'true';
  } catch (_) {}

  if (Math.abs(state.fontScale - 1.0) >= 0.01) {
    applyTermFontScale(global, doc, state.fontScale);
  }

  var bar = doc.createElement('div');
  bar.id = TERM_CFG.barId;
  bar.setAttribute('role', 'toolbar');
  bar.setAttribute('aria-label', 'Terminal Extra Keys');
  if (state.collapsed) bar.classList.add('ag-term-collapsed');

  var scrollWrap = doc.createElement('div');
  scrollWrap.className = 'ag-term-scroll';
  bar.appendChild(scrollWrap);

  var btnById = {};

  function updateModifierVisuals() {
    ['ctrl', 'alt'].forEach(function (m) {
      var b = btnById[m];
      if (!b) return;
      b.classList.remove('ag-active', 'ag-locked');
      if (state[m] === 1) b.classList.add('ag-active');
      else if (state[m] === 2) b.classList.add('ag-locked');
    });
  }

  function consumeOneShotMods() {
    var changed = false;
    if (state.ctrl === 1) { state.ctrl = 0; changed = true; }
    if (state.alt === 1) { state.alt = 0; changed = true; }
    if (changed) updateModifierVisuals();
  }

  function setBarVisible(vis) {
    state.visible = !!vis;
    if (state.visible) {
      bar.classList.add('ag-term-visible');
      syncBarWithKeyboard(global, bar);
    } else {
      bar.classList.remove('ag-term-visible');
    }
  }

  function handleKeySpec(spec) {
    var root = findActiveTerminalRoot(doc, state.lastXterm);
    if (!root) return;
    state.lastXterm = root;

    if (spec.type === 'mod') {
      state[spec.mod] = (state[spec.mod] + 1) % 3;
      updateModifierVisuals();
      focusXtermTextarea(doc, root, false);
      return;
    }

    var ta = focusXtermTextarea(doc, root, spec.action === 'keyboard');
    if (spec.type === 'key' || spec.type === 'combo') {
      sendKeyToXterm(ta, spec, state.ctrl > 0, state.alt > 0);
      consumeOneShotMods();
      return;
    }
    if (spec.type === 'char') {
      sendCharToXterm(ta, spec.ch, state.ctrl > 0, state.alt > 0);
      consumeOneShotMods();
      return;
    }
    if (spec.type === 'action') {
      if (spec.action === 'copy') {
        var sel = '';
        try {
          var s = global.getSelection();
          sel = s ? s.toString() : '';
        } catch (_) {}
        if (sel) {
          writeHostClipboard(global, sel);
        }
      } else if (spec.action === 'paste') {
        readHostClipboard(global).then(function (txt) {
          if (txt) {
            var targetTa = focusXtermTextarea(doc, root, false);
            pasteTextToXterm(targetTa, txt);
          }
        });
      } else if (spec.action === 'fontDown') {
        state.fontScale = applyTermFontScale(global, doc, state.fontScale - TERM_CFG.stepScale);
      } else if (spec.action === 'fontUp') {
        state.fontScale = applyTermFontScale(global, doc, state.fontScale + TERM_CFG.stepScale);
      } else if (spec.action === 'keyboard') {
        focusXtermTextarea(doc, root, true);
      }
    }
  }

  TERM_CFG.keys.forEach(function (spec) {
    var btn = doc.createElement('button');
    btn.type = 'button';
    btn.className = 'ag-term-btn';
    btn.textContent = spec.label;
    btn.setAttribute('data-ag-key', spec.id);
    btn.addEventListener('pointerdown', function (ev) {
      ev.preventDefault();
      ev.stopPropagation();
    });
    btn.addEventListener('click', function (ev) {
      ev.preventDefault();
      ev.stopPropagation();
      handleKeySpec(spec);
    });
    btnById[spec.id] = btn;
    scrollWrap.appendChild(btn);
  });

  var collapseBtn = doc.createElement('button');
  collapseBtn.type = 'button';
  collapseBtn.className = 'ag-term-btn ag-term-collapse';
  collapseBtn.textContent = state.collapsed ? '▲' : '▼';
  collapseBtn.title = 'Toggle Extra Keys';
  collapseBtn.addEventListener('pointerdown', function (ev) {
    ev.preventDefault();
    ev.stopPropagation();
  });
  collapseBtn.addEventListener('click', function (ev) {
    ev.preventDefault();
    ev.stopPropagation();
    state.collapsed = !state.collapsed;
    bar.classList.toggle('ag-term-collapsed', state.collapsed);
    collapseBtn.textContent = state.collapsed ? '▲' : '▼';
    try {
      global.localStorage.setItem(TERM_CFG.collapsedKey, String(state.collapsed));
    } catch (_) {}
  });
  bar.appendChild(collapseBtn);

  function mountBar() {
    if (!bar.parentNode && doc.body) {
      doc.body.appendChild(bar);
    }
  }
  if (doc.body) {
    mountBar();
  } else {
    doc.addEventListener('DOMContentLoaded', mountBar, { once: true });
  }

  // Track terminal focus and tap-to-focus without blocking touch scrolling
  var tapStart = null;
  doc.addEventListener('pointerdown', function (ev) {
    var t = ev.target;
    if (t && t.closest && t.closest('#' + TERM_CFG.barId)) return;
    var xterm = t && t.closest && t.closest('.xterm');
    if (xterm) {
      state.lastXterm = xterm;
      tapStart = { x: ev.clientX || 0, y: ev.clientY || 0, xterm: xterm };
      setBarVisible(true);
    } else {
      tapStart = null;
      var active = doc.activeElement;
      if (!active || !active.closest || !active.closest('.xterm')) {
        setBarVisible(false);
      }
    }
  }, true);

  doc.addEventListener('pointerup', function (ev) {
    if (!tapStart) return;
    var dx = Math.abs((ev.clientX || 0) - tapStart.x);
    var dy = Math.abs((ev.clientY || 0) - tapStart.y);
    var xterm = tapStart.xterm;
    tapStart = null;
    if (dx < 10 && dy < 10) {
      focusXtermTextarea(doc, xterm, false);
    }
  }, true);

  doc.addEventListener('focusin', function (ev) {
    var t = ev.target;
    if (t && t.closest && t.closest('#' + TERM_CFG.barId)) return;
    var xterm = t && t.closest && t.closest('.xterm');
    if (xterm) {
      state.lastXterm = xterm;
      setBarVisible(true);
    } else {
      setBarVisible(false);
    }
  }, true);

  installImeResizeHooks(global, doc, function () {
    syncBarWithKeyboard(global, bar);
  });

  return {
    show: function () { setBarVisible(true); },
    hide: function () { setBarVisible(false); },
    getFontScale: function () { return state.fontScale; }
  };
}

/**
 * patches/terminal_mobile/public-api.js - install and expose mobile terminal controller.
 */
var global = window;

if (global.__AG_TERMINAL_MOBILE__) return;
global.__AG_TERMINAL_MOBILE__ = true;

var doc = global.document;
if (!doc) return;

global.__agTerminalMobile = installMobileTerminal(global, doc);


})();
