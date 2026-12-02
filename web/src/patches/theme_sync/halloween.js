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
