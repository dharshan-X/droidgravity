(function(){
/**
 * patches/theme_sync/config.js - host theme, state and guard.
 *
 * First fragment: if the patch already installed, exit the whole IIFE.
 */
'use strict';

if (window.__agThemeSync && window.__agThemeSync.__installed) {
  return;
}

var doc = window.document;
var hostTheme = 'system';
try {
  var params = new URLSearchParams(window.location.search);
  hostTheme = params.get('hostTheme') || window.__AG_HOST_THEME__ || 'system';
} catch (e) {
  hostTheme = window.__AG_HOST_THEME__ || 'system';
}
if (hostTheme !== 'light' && hostTheme !== 'dark') {
  hostTheme = 'system';
}

var state = {
  installed: false,
  last: null,
  halloweenOverride: null,
  notifications: 0,
  observer: null,
  storageBound: false,
  hasAndroid: false
};

/**
 * patches/theme_sync/resolve.js - theme resolution (classList > storage > host).
 */
function fromClassList() {
  try {
    var body = doc && doc.body;
    if (body && body.classList) {
      if (body.classList.contains('theme-light')) return 'light';
      if (body.classList.contains('theme-dark')) return 'dark';
    }
  } catch (e) { /* ignore */ }
  return null;
}

function resolveTheme() {
  var cl = fromClassList();
  if (cl) return cl;
  if (hostTheme === 'light') return 'light';
  if (hostTheme === 'dark') return 'dark';
  if (typeof window !== 'undefined' && window.Android && typeof window.Android.getTheme === 'function') {
    try {
      var t = window.Android.getTheme();
      if (t === 'dark' || t === 'light') return t;
    } catch (e) {}
  }
  if (typeof window !== 'undefined' && window.__AG_RESOLVED_THEME__) {
    return window.__AG_RESOLVED_THEME__;
  }
  if (window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches) {
    return 'dark';
  }
  return 'light';
}

/**
 * patches/theme_sync/halloween.js - Halloween color token stylesheet & Android variant sync.
 */
function injectHalloweenStyles() {
  if (!doc) return;
  try {
    if (doc.querySelector('style[data-agy="halloween-theme"]')) return;
    var st = doc.createElement('style');
    st.setAttribute('data-agy', 'halloween-theme');
    st.textContent =
      ':root[data-ag-halloween="1"], body[data-ag-halloween="1"] {' +
      '  --background: #120d1a !important;' +
      '  --foreground: #f4ede4 !important;' +
      '  --primary: #ff7518 !important;' +
      '  --primary-foreground: #120d1a !important;' +
      '  --cta: #ff7518 !important;' +
      '  --cta-foreground: #120d1a !important;' +
      '  --secondary: #261b38 !important;' +
      '  --secondary-foreground: #e2d6f3 !important;' +
      '  --muted: #181124 !important;' +
      '  --muted-foreground: #9f8ec0 !important;' +
      '  --placeholder: #625080 !important;' +
      '  --border: #2f2145 !important;' +
      '  --card: #1b1328 !important;' +
      '  --card-border: #3a2756 !important;' +
      '  --glass: #1b1328 !important;' +
      '  --glass-border: #3a2756 !important;' +
      '  --sidebar: #160f22 !important;' +
      '  --sidebar-secondary: #1e1530 !important;' +
      '  --sidebar-muted: #160f22 !important;' +
      '  --shell: #0f0a16 !important;' +
      '  --link: #c084fc !important;' +
      '  --success: #4ade80 !important;' +
      '  --warning: #facc15 !important;' +
      '  --error: #ff4d6d !important;' +
      '  --code-foreground: #ffb86c !important;' +
      '  --home-glow: rgba(255, 117, 24, 0.24) !important;' +
      '}' +
      ':root[data-ag-halloween="1"] #ag-terminal-mobile-bar {' +
      '  background: rgba(22, 15, 34, 0.96);' +
      '  border-top-color: rgba(255, 117, 24, 0.32);' +
      '  color: #f4ede4;' +
      '}' +
      ':root[data-ag-halloween="1"] #ag-terminal-mobile-bar .ag-term-btn {' +
      '  background: rgba(192, 132, 252, 0.12);' +
      '  border-color: rgba(192, 132, 252, 0.26);' +
      '  color: #f4ede4;' +
      '}' +
      ':root[data-ag-halloween="1"] #ag-terminal-mobile-bar .ag-term-btn.ag-active {' +
      '  background: #ff7518; border-color: #ffb86c; color: #120d1a;' +
      '}' +
      ':root[data-ag-halloween="1"] #ag-terminal-mobile-bar .ag-term-btn.ag-locked {' +
      '  background: #9333ea; border-color: #d8b4fe; color: #ffffff;' +
      '}';
    (doc.head || doc.documentElement).appendChild(st);
  } catch (e) {}
}

function detectHalloweenFlag() {
  try {
    if (state.halloweenOverride !== null) return state.halloweenOverride;
    if (doc && doc.documentElement && doc.documentElement.getAttribute('data-ag-halloween') === '1') {
      return true;
    }
    if (typeof window !== 'undefined' && window.__AG_THEME_VARIANT__ === 'halloween') return true;
    if (window.localStorage) {
      if (window.localStorage.getItem('ag_halloween_theme') === '1') return true;
      if (window.localStorage.getItem('theme-preset-dark') === 'Halloween') return true;
    }
  } catch (e) {}
  return false;
}

function setHalloween(enabled) {
  var next = !!enabled;
  state.halloweenOverride = next;
  injectHalloweenStyles();
  try {
    if (doc && doc.documentElement) {
      if (next) {
        doc.documentElement.setAttribute('data-ag-halloween', '1');
        doc.documentElement.style.backgroundColor = '#120d1a';
      } else {
        doc.documentElement.removeAttribute('data-ag-halloween');
        doc.documentElement.style.removeProperty('background-color');
      }
    }
    if (window.localStorage) {
      if (next) window.localStorage.setItem('ag_halloween_theme', '1');
      else window.localStorage.removeItem('ag_halloween_theme');
    }
    if (window.Android && typeof window.Android.setThemeVariant === 'function') {
      window.Android.setThemeVariant(next ? 'halloween' : '');
    }
  } catch (e) {}
  return next;
}

/**
 * patches/theme_sync/notify.js - push the resolved theme to native Android.
 */
function notify() {
  injectHalloweenStyles();
  var theme = resolveTheme();
  var hlw = (theme === 'dark') && detectHalloweenFlag();
  try {
    if (doc && doc.documentElement) {
      if (hlw) doc.documentElement.setAttribute('data-ag-halloween', '1');
      else doc.documentElement.removeAttribute('data-ag-halloween');
    }
    if (window.Android && typeof window.Android.setThemeVariant === 'function') {
      window.Android.setThemeVariant(hlw ? 'halloween' : '');
    }
  } catch (e) {}
  if (theme === state.last) return theme;
  state.last = theme;
  state.notifications++;
  try {
    var isDark = (theme === 'dark');
    document.documentElement.classList.toggle('dark', isDark);
    document.documentElement.classList.toggle('light', !isDark);
    document.documentElement.style.colorScheme = theme;
  } catch (e) { /* ignore */ }
  try {
    if (window.Android) {
      state.hasAndroid = true;
      if (typeof window.Android.setThemeByUser === 'function') {
        window.Android.setThemeByUser(theme);
      } else if (typeof window.Android.setTheme === 'function') {
        window.Android.setTheme(theme);
      }
      if (typeof window.Android.onVisualThemeChanged === 'function') {
        window.Android.onVisualThemeChanged(theme);
      }
    }
  } catch (e) { /* never throw into JS */ }
  return theme;
}

/**
 * patches/theme_sync/install.js - observe class/storage changes.
 */
function install() {
  if (state.installed) return;
  state.installed = true;

  if (window.MutationObserver && doc.documentElement) {
    try {
      state.observer = new MutationObserver(function () { notify(); });
      state.observer.observe(doc.documentElement, {
        attributes: true, attributeFilter: ['class']
      });
      if (doc.body) {
        state.observer.observe(doc.body, {
          attributes: true, attributeFilter: ['class']
        });
      } else if (doc.addEventListener) {
        doc.addEventListener('DOMContentLoaded', function () {
          if (doc.body && state.observer) {
            try {
              state.observer.observe(doc.body, {
                attributes: true, attributeFilter: ['class']
              });
            } catch (e) { /* ignore */ }
            notify();
          }
        });
      }
    } catch (e) { /* ignore */ }
  }

  try {
    if (!state.storageBound) {
      window.addEventListener('storage', function () { notify(); }, false);
      state.storageBound = true;
    }
    if (window.matchMedia) {
      var mql = window.matchMedia('(prefers-color-scheme: dark)');
      if (mql.addEventListener) {
        mql.addEventListener('change', function () { notify(); });
      }
    }
  } catch (e) { /* ignore */ }

  notify();
}

/**
 * patches/theme_sync/public-api.js - expose probe and start.
 */
window.__agThemeSync = {
  __installed: true,
  getTheme: resolveTheme,
  setHalloween: setHalloween,
  sync: notify,
  probe: function () {
    return {
      installed: state.installed,
      theme: resolveTheme(),
      halloween: detectHalloweenFlag(),
      last: state.last,
      notifications: state.notifications,
      hostTheme: hostTheme,
      hasAndroid: state.hasAndroid,
      observers: state.observer ? 1 : 0
    };
  }
};

if (doc && doc.readyState === 'loading') {
  doc.addEventListener('DOMContentLoaded', install);
} else {
  install();
}


})();
