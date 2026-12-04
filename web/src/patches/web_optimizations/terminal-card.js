/**
 * patches/web_optimizations/terminal-card.js - fix cramped horizontal flex wrapping
 * in terminal/command output cards on narrow mobile viewports.
 */
function installTerminalCard(doc) {
  try {
    if (!doc.querySelector('style[data-agy="terminal-card-layout"]')) {
      var st = doc.createElement('style');
      st.setAttribute('data-agy', 'terminal-card-layout');
      st.textContent =
        'div.group\\/terminal-card > div.relative.flex {' +
        '  flex-wrap: wrap !important;' +
        '  row-gap: 0.125rem !important;' +
        '  column-gap: 0.5rem !important;' +
        '  padding-right: 2.75rem !important;' +
        '}' +
        'div.group\\/terminal-card > div.relative.flex > span.shrink-0 {' +
        '  flex-shrink: 1 !important;' +
        '  max-width: 100% !important;' +
        '  overflow: hidden !important;' +
        '  text-overflow: ellipsis !important;' +
        '  white-space: nowrap !important;' +
        '  opacity: 0.85;' +
        '}' +
        'div.group\\/terminal-card > div.relative.flex > span.flex-1 {' +
        '  flex: 1 1 14rem !important;' +
        '  min-width: 0 !important;' +
        '  max-width: 100% !important;' +
        '  word-break: normal !important;' +
        '  overflow-wrap: anywhere !important;' +
        '}' +
        'div.group\\/run-command > pre {' +
        '  padding-right: 2.5rem !important;' +
        '  word-break: normal !important;' +
        '  overflow-wrap: anywhere !important;' +
        '}' +
        'div.group\\/run-command > pre > span.whitespace-nowrap {' +
        '  white-space: normal !important;' +
        '  overflow-wrap: anywhere !important;' +
        '}';
      (doc.head || doc.documentElement).appendChild(st);
    }
  } catch (e) {}
}
