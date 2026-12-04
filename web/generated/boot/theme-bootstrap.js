// Fast theme bootstrap. Runs before the app bundle so the first paint already
// uses the host-selected color scheme. Fixed: honor "light" instead of always
// forcing the dark class.
(function () {
  'use strict';

  var theme = 'system';
  try {
    var params = new URLSearchParams(window.location.search);
    theme = params.get('hostTheme') || window.__AG_HOST_THEME__ || 'system';
  } catch (e) {
    theme = window.__AG_HOST_THEME__ || 'system';
  }
  if (theme === 'system') {
    var isDark;
    if (typeof window !== 'undefined' && window.Android && typeof window.Android.getTheme === 'function') {
      try {
        var t = window.Android.getTheme();
        if (t === 'dark' || t === 'light') isDark = (t === 'dark');
      } catch (e) {}
    }
    if (isDark === undefined && typeof window !== 'undefined' && window.__AG_RESOLVED_THEME__) {
      isDark = (window.__AG_RESOLVED_THEME__ === 'dark');
    }
    if (isDark === undefined) {
      isDark = window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches;
    }
    theme = isDark ? 'dark' : 'light';
  } else {
    theme = theme === 'light' ? 'light' : 'dark';
  }

  var halloween = false;
  if (theme === 'dark') {
    try {
      var v = (typeof window !== 'undefined' && window.Android && typeof window.Android.getThemeVariant === 'function')
        ? window.Android.getThemeVariant()
        : (typeof window !== 'undefined' ? window.__AG_THEME_VARIANT__ : '');
      if (v === 'halloween') halloween = true;
      else if (localStorage.getItem('ag_halloween_theme') === '1' || localStorage.getItem('theme-preset-dark') === 'Halloween') halloween = true;
    } catch (e) {}
  }

  document.documentElement.style.colorScheme = theme;
  document.documentElement.classList.add(theme);
  if (halloween) {
    document.documentElement.setAttribute('data-ag-halloween', '1');
    document.documentElement.style.backgroundColor = '#120d1a';
  }
})();

