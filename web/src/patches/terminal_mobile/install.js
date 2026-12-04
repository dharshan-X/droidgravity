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
