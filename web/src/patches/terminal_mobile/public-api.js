/**
 * patches/terminal_mobile/public-api.js - install and expose mobile terminal controller.
 */
var global = window;

if (global.__AG_TERMINAL_MOBILE__) return;
global.__AG_TERMINAL_MOBILE__ = true;

var doc = global.document;
if (!doc) return;

global.__agTerminalMobile = installMobileTerminal(global, doc);
