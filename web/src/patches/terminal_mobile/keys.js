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
