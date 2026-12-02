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
