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
