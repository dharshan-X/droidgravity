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
 * patches/theme_sync/halloween.js - Halloween palette, haunted visuals & Android sync.
 */
var HALLOWEEN_WEB_SVG =
  'url("data:image/svg+xml,' +
  '%3Csvg xmlns=%27http://www.w3.org/2000/svg%27 viewBox=%270 0 180 180%27 fill=%27none%27%3E' +
  '%3Cg stroke=%27%23c084fc%27 stroke-opacity=%270.22%27 stroke-width=%271.1%27%3E' +
  '%3Cpath d=%27M180 0 L180 175 M180 0 L125 162 M180 0 L72 135 M180 0 L28 88 M180 0 L0 12%27/%3E' +
  '%3Cpath d=%27M180 34 Q158 34 148 22 Q144 9 148 0%27/%3E' +
  '%3Cpath d=%27M180 68 Q144 66 124 44 Q112 22 118 0%27/%3E' +
  '%3Cpath d=%27M180 106 Q128 102 98 70 Q80 36 86 0%27/%3E' +
  '%3Cpath d=%27M180 144 Q110 138 72 95 Q48 52 54 0%27/%3E' +
  '%3C/g%3E' +
  '%3C/svg%3E")';

var HALLOWEEN_SKY_SVG =
  'url("data:image/svg+xml,' +
  '%3Csvg xmlns=%27http://www.w3.org/2000/svg%27 viewBox=%270 0 800 500%27 preserveAspectRatio=%27xMidYMid slice%27 fill=%27none%27%3E' +
  '%3Cdefs%3E%3CradialGradient id=%27m%27 cx=%2750%25%27 cy=%2750%25%27 r=%2750%25%27%3E' +
  '%3Cstop offset=%270%25%27 stop-color=%27%23facc15%27 stop-opacity=%270.30%27/%3E' +
  '%3Cstop offset=%2755%25%27 stop-color=%27%23ff7518%27 stop-opacity=%270.12%27/%3E' +
  '%3Cstop offset=%27100%25%27 stop-color=%27%23120d1a%27 stop-opacity=%270%27/%3E' +
  '%3C/radialGradient%3E%3C/defs%3E' +
  '%3Ccircle cx=%27650%27 cy=%27108%27 r=%27130%27 fill=%27url(%23m)%27/%3E' +
  '%3Cpath d=%27M666 56 A52 52 0 1 0 704 140 A42 42 0 1 1 666 56 Z%27 fill=%27%23facc15%27 fill-opacity=%270.26%27/%3E' +
  '%3Cg fill=%27%23f4ede4%27 fill-opacity=%270.28%27%3E' +
  '%3Ccircle cx=%27110%27 cy=%2772%27 r=%271.5%27/%3E%3Ccircle cx=%27215%27 cy=%2748%27 r=%271.2%27/%3E' +
  '%3Ccircle cx=%27340%27 cy=%2792%27 r=%271.4%27/%3E%3Ccircle cx=%27485%27 cy=%2742%27 r=%271.8%27/%3E' +
  '%3Ccircle cx=%27545%27 cy=%27118%27 r=%271.1%27/%3E%3Ccircle cx=%27745%27 cy=%27168%27 r=%271.4%27/%3E' +
  '%3C/g%3E' +
  '%3Cg fill=%27%2309050e%27 fill-opacity=%270.65%27%3E' +
  '%3Cpath d=%27M552 132 Q564 121 574 129 L579 125 L583 129 Q593 121 605 132 Q592 131 586 138 Q579 134 579 139 Q579 134 572 138 Q566 131 552 132 Z%27/%3E' +
  '%3Cpath d=%27M468 95 Q476 87 483 93 L486 90 L489 93 Q496 87 504 95 Q495 94 491 99 Q486 96 486 100 Q486 96 481 99 Q477 94 468 95 Z%27/%3E' +
  '%3Cpath d=%27M135 152 Q144 144 152 150 L155 147 L158 150 Q166 144 175 152 Q165 151 160 156 Q155 153 155 157 Q155 153 150 156 Q145 151 135 152 Z%27/%3E' +
  '%3C/g%3E' +
  '%3C/svg%3E")';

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
      '  --home-glow: rgba(255, 117, 24, 0.26) !important;' +
      '  scrollbar-color: #4d2e75 #120d1a;' +
      '}' +
      ':root[data-ag-halloween="1"] ::selection {' +
      '  background-color: rgba(255, 117, 24, 0.30) !important;' +
      '  color: #fff7ed !important;' +
      '}' +
      ':root[data-ag-halloween="1"] .agy-sheet:has(.agy-home) {' +
      '  background-image: radial-gradient(64% 40% at 50% 0%, rgba(255, 117, 24, 0.24) 0%, rgba(147, 51, 234, 0.14) 55%, transparent 100%) !important;' +
      '}' +
      ':root[data-ag-halloween="1"] .agy-home {' +
      '  background-image: ' + HALLOWEEN_SKY_SVG + ' !important;' +
      '  background-repeat: no-repeat !important;' +
      '  background-size: cover !important;' +
      '  background-position: top center !important;' +
      '}' +
      ':root[data-ag-halloween="1"] .surface-composer {' +
      '  background: linear-gradient(135deg, rgba(255, 117, 24, 0.38), rgba(147, 51, 234, 0.30), rgba(250, 204, 21, 0.22)) !important;' +
      '  transition: box-shadow 180ms ease;' +
      '}' +
      ':root[data-ag-halloween="1"] .surface-composer:focus-within {' +
      '  box-shadow: 0 0 24px -6px rgba(255, 117, 24, 0.45), 0 0 12px -4px rgba(192, 132, 252, 0.28) !important;' +
      '}' +
      ':root[data-ag-halloween="1"] .group\\/terminal-card,' +
      ':root[data-ag-halloween="1"] .group\\/run-command {' +
      '  border-color: rgba(192, 132, 252, 0.24) !important;' +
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
      '}' +
      '#ag-halloween-fx {' +
      '  position: fixed; inset: 0; pointer-events: none; z-index: 2;' +
      '  overflow: hidden; display: none;' +
      '}' +
      ':root[data-ag-halloween="1"] #ag-halloween-fx { display: block; }' +
      '#ag-halloween-fx .ag-hlw-web {' +
      '  position: absolute; top: 0; right: 0; width: 140px; height: 140px;' +
      '  background-image: ' + HALLOWEEN_WEB_SVG + ';' +
      '  background-repeat: no-repeat; background-size: contain;' +
      '  opacity: 0.78;' +
      '}' +
      '#ag-halloween-fx .ag-hlw-lantern {' +
      '  position: absolute; bottom: 14px; right: 14px; width: 34px; height: 34px;' +
      '  opacity: 0.38;' +
      '  filter: drop-shadow(0 0 8px rgba(255, 117, 24, 0.45));' +
      '  animation: ag-hlw-float 4.5s ease-in-out infinite;' +
      '}' +
      '@keyframes ag-hlw-float {' +
      '  0%, 100% { transform: translateY(0); opacity: 0.34; }' +
      '  50% { transform: translateY(-4px); opacity: 0.52; }' +
      '}' +
      '@media (prefers-reduced-motion: reduce) {' +
      '  #ag-halloween-fx .ag-hlw-lantern { animation: none; }' +
      '}';
    (doc.head || doc.documentElement).appendChild(st);
  } catch (e) {}
}

function syncHalloweenOverlay(active) {
  if (!doc || !doc.body) return;
  try {
    var fx = doc.getElementById('ag-halloween-fx');
    if (active) {
      if (!fx) {
        fx = doc.createElement('div');
        fx.id = 'ag-halloween-fx';
        fx.setAttribute('aria-hidden', 'true');
        var web = doc.createElement('div');
        web.className = 'ag-hlw-web';
        var lantern = doc.createElement('div');
        lantern.className = 'ag-hlw-lantern';
        lantern.innerHTML =
          '<svg viewBox="0 0 64 64" width="34" height="34" fill="none" xmlns="http://www.w3.org/2000/svg">' +
          '<path d="M30 8 C30 5 35 4 36 8 L35 15 L29 15 Z" fill="#4ade80"/>' +
          '<ellipse cx="32" cy="36" rx="24" ry="20" fill="#ff7518"/>' +
          '<ellipse cx="32" cy="36" rx="15" ry="20" fill="#ff8c38" fill-opacity="0.45"/>' +
          '<path d="M18 30 L26 25 L26 33 Z" fill="#fef08a"/>' +
          '<path d="M46 30 L38 25 L38 33 Z" fill="#fef08a"/>' +
          '<path d="M30 37 L34 37 L32 33 Z" fill="#fef08a"/>' +
          '<path d="M17 42 Q22 48 26 44 L29 48 L32 44 L35 48 L38 44 Q42 48 47 42 Q41 52 32 52 Q23 52 17 42 Z" fill="#fef08a"/>' +
          '</svg>';
        fx.appendChild(web);
        fx.appendChild(lantern);
        doc.body.appendChild(fx);
      }
    } else if (fx && fx.parentNode) {
      fx.parentNode.removeChild(fx);
    }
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
    syncHalloweenOverlay(next);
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
    syncHalloweenOverlay(hlw);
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
