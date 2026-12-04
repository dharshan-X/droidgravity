(function(){
/**
 * patches/web_optimizations/taps.js - kill the 300ms double-tap delay.
 */
'use strict';

function installTaps(doc) {
  try {
    var style = doc.createElement('style');
    style.setAttribute('data-agy', 'web-optimizations');
    style.textContent =
      'button,a,[role="button"],input,select,textarea{touch-action:manipulation;}';
    (doc.head || doc.documentElement).appendChild(style);
  } catch (e) {}
}

/**
 * patches/web_optimizations/viewport.js - keep --agy-vvh honest while the
 * soft keyboard opens.
 */
function installViewport(global, doc) {
  try {
    if (global.visualViewport) {
      global.visualViewport.addEventListener('resize', function () {
        var vv = global.visualViewport;
        if (vv && vv.height && doc.documentElement) {
          doc.documentElement.style.setProperty(
            '--agy-vvh', Math.round(vv.height) + 'px');
        }
      }, { passive: true });
    }
  } catch (e) {}
}

/**
 * patches/web_optimizations/gpu.js - GPU-accelerate scroll/animation surfaces
 * and isolate layout for lists.
 */
function installGpu(doc) {
  try {
    if (!doc.querySelector('style[data-agy="gpu-acceleration"]')) {
      var gpu = doc.createElement('style');
      gpu.setAttribute('data-agy', 'gpu-acceleration');
      // Promote ONLY the real scroll containers. Never inline <code>/<pre>:
      // per-element layers explode on Mali and saturate RenderThread.
      gpu.textContent =
        'main, [data-testid="chat-container"], .scrollable {' +
        ' transform: translateZ(0);' +
        ' -webkit-overflow-scrolling: touch; }' +
        '[role="listitem"], .message-row, .artifact-viewer {' +
        ' contain: layout style; }' +
        '*{ -webkit-tap-highlight-color: transparent; }';
      (doc.head || doc.documentElement).appendChild(gpu);
    }
  } catch (e) {}
}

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

/**
 * patches/web_optimizations/public-api.js - install and expose.
 */
var global = window;

if (global.__AG_WEB_OPTIMIZATIONS__) return;
global.__AG_WEB_OPTIMIZATIONS__ = true;

var doc = global.document;
if (!doc) return;

installTaps(doc);
installViewport(global, doc);
installGpu(doc);
installTerminalCard(doc);

global.__agWebOptimizations = { installed: true };


})();
