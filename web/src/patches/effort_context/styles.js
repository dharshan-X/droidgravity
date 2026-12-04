/*
 * patches/effort_context/styles.js - Shared styles & guard for Effort Slider and Context Heat Map.
 */
'use strict';

if (window.__agEffortContext && window.__agEffortContext.__installed) {
  return;
}

var STYLE_ID = 'ag-effort-context-style';

function ensureStyles() {
  if (typeof document === 'undefined' || document.getElementById(STYLE_ID)) return;
  var st = document.createElement('style');
  st.id = STYLE_ID;
  st.textContent =
    /* ---- Effort Slider Card (Ref Image 2) ---- */
    '.ag-eff-wrap{width:100%;min-width:236px;padding:10px 12px 12px;box-sizing:border-box;display:flex;flex-direction:column;gap:8px;user-select:none;-webkit-user-select:none;}' +
    '.ag-eff-hd{display:flex;align-items:center;justify-content:space-between;gap:10px;font-size:15px;line-height:1.2;}' +
    '.ag-eff-title{display:inline-flex;align-items:baseline;gap:6px;font-weight:500;color:var(--foreground,#e5e7eb);}' +
    '.ag-eff-val{color:#8b5cf6;font-weight:600;}' +
    ':root[data-theme="dark"] .ag-eff-val,.dark .ag-eff-val{color:#a78bfa;}' +
    '.ag-eff-info{width:20px;height:20px;border-radius:9999px;border:1.4px solid var(--border,rgba(148,163,184,.45));background:transparent;color:var(--muted-foreground,#9ca3af);display:inline-flex;align-items:center;justify-content:center;font-size:11px;font-weight:600;cursor:pointer;padding:0;flex-shrink:0;}' +
    '.ag-eff-info:hover,.ag-eff-info[aria-expanded="true"]{color:var(--foreground,#fff);border-color:#8b5cf6;}' +
    '.ag-eff-hint{font-size:11.5px;line-height:1.35;color:var(--muted-foreground,#9ca3af);background:var(--secondary,rgba(128,128,145,.12));border-radius:8px;padding:6px 8px;}' +
    '.ag-eff-caps{display:flex;align-items:center;justify-content:space-between;font-size:12px;color:var(--muted-foreground,#9ca3af);margin-top:2px;}' +
    '.ag-eff-track{position:relative;height:34px;border-radius:9999px;border:1px solid var(--border,rgba(148,163,184,.3));background:linear-gradient(90deg,rgba(148,163,184,.22) 0%,rgba(148,163,184,.13) 100%);overflow:hidden;touch-action:none;cursor:pointer;outline:none;box-shadow:inset 0 1px 2px rgba(0,0,0,.12);}' +
    '.ag-eff-track:focus-visible{box-shadow:0 0 0 2px rgba(139,92,246,.55);}' +
    '.ag-eff-fill{position:absolute;inset:0 auto 0 0;border-radius:9999px;pointer-events:none;background:linear-gradient(90deg,rgba(161,161,170,.05) 0%,rgba(167,139,250,.32) 38%,rgba(139,92,246,.76) 100%);transition:width 120ms cubic-bezier(.22,1,.36,1);overflow:hidden;}' +
    '.ag-eff-track[data-dragging="1"] .ag-eff-fill,.ag-eff-track[data-dragging="1"] .ag-eff-thumb{transition:none;}' +
    '.ag-eff-mosaic{position:absolute;inset:0;opacity:.92;pointer-events:none;' +
      'background-image:' +
        'linear-gradient(90deg,rgba(255,255,255,.32) 1px,transparent 1px),' +
        'linear-gradient(0deg,rgba(255,255,255,.26) 1px,transparent 1px),' +
        'radial-gradient(circle at 25% 30%,rgba(245,243,255,.55) 1.5px,transparent 2px),' +
        'radial-gradient(circle at 75% 70%,rgba(109,40,217,.45) 2px,transparent 2.5px);' +
      'background-size:6px 6px,6px 6px,12px 12px,18px 18px;' +
      '-webkit-mask-image:linear-gradient(90deg,transparent 0%,rgba(0,0,0,.18) 28%,rgba(0,0,0,.92) 72%,#000 100%);' +
      'mask-image:linear-gradient(90deg,transparent 0%,rgba(0,0,0,.18) 28%,rgba(0,0,0,.92) 72%,#000 100%);}' +
    '.ag-eff-ticks{position:absolute;inset:0;display:flex;align-items:center;justify-content:space-between;padding:0 14px;pointer-events:none;}' +
    '.ag-eff-tick{width:4px;height:4px;border-radius:9999px;background:rgba(148,163,184,.42);}' +
    '.ag-eff-thumb{position:absolute;top:2px;height:28px;width:26px;border-radius:10px;background:#ffffff;border:1px solid rgba(15,23,42,.22);box-shadow:0 2px 6px rgba(0,0,0,.28);pointer-events:none;transition:left 120ms cubic-bezier(.22,1,.36,1);display:flex;align-items:center;justify-content:center;}' +
    '.ag-eff-thumb::after{content:"";width:2px;height:10px;border-radius:2px;background:rgba(139,92,246,.32);}' +
    '.ag-eff-stops{display:flex;align-items:center;justify-content:space-between;gap:4px;padding:0 2px;}' +
    '.ag-eff-stop-btn{border:none;background:transparent;color:var(--muted-foreground,#9ca3af);font-size:11px;font-weight:500;padding:2px 4px;border-radius:5px;cursor:pointer;}' +
    '.ag-eff-stop-btn[data-active="1"]{color:#8b5cf6;font-weight:600;}' +
    ':root[data-theme="dark"] .ag-eff-stop-btn[data-active="1"],.dark .ag-eff-stop-btn[data-active="1"]{color:#a78bfa;}' +

    /* ---- Composer Context Circular Progress Ring ---- */
    '.ag-ctx-input-row{display:flex;align-items:flex-start;gap:4px;width:100%;}' +
    '.ag-ctx-ring-btn{position:relative;flex-shrink:0;width:28px;height:28px;margin:5px 5px 0 0;padding:0;border-radius:9999px;border:none;background:transparent;color:var(--foreground,#e5e7eb);display:inline-flex;align-items:center;justify-content:center;cursor:pointer;transition:background-color 140ms ease,transform 120ms ease;-webkit-tap-highlight-color:transparent;}' +
    '.ag-ctx-ring-btn:hover{background:var(--secondary,rgba(148,163,184,.14));}' +
    '.ag-ctx-ring-btn:active{transform:scale(.94);}' +
    '.ag-ctx-ring-btn[data-open="1"]{background:var(--secondary,rgba(139,92,246,.16));}' +
    '.ag-ctx-ring-svg{display:block;width:24px;height:24px;}' +

    /* ---- Expandable Inline Context Heat Map ---- */
    '.ag-ctx-expand{display:grid;grid-template-rows:0fr;opacity:0;transition:grid-template-rows 240ms cubic-bezier(.22,1,.36,1),opacity 180ms ease;pointer-events:none;}' +
    '.ag-ctx-expand[data-open="1"]{grid-template-rows:1fr;opacity:1;pointer-events:auto;}' +
    '.ag-ctx-expand-inner{overflow:hidden;min-height:0;}' +
    '.ag-ctx-panel{display:flex;flex-direction:column;gap:8px;padding:8px 8px 9px;margin-bottom:4px;border-bottom:1px solid var(--border,rgba(148,163,184,.2));font-size:11.5px;color:var(--foreground,#e5e7eb);}' +
    '.ag-ctx-hdr{display:flex;align-items:center;justify-content:space-between;gap:8px;}' +
    '.ag-ctx-hdr-l{display:flex;align-items:center;gap:6px;min-width:0;flex-wrap:wrap;}' +
    '.ag-ctx-close{width:22px;height:22px;border-radius:6px;border:1px solid var(--border,rgba(148,163,184,.25));background:transparent;color:var(--muted-foreground,#9ca3af);display:inline-flex;align-items:center;justify-content:center;cursor:pointer;font-size:13px;line-height:1;padding:0;flex-shrink:0;}' +
    '.ag-ctx-bar{height:5px;border-radius:9999px;background:var(--secondary,rgba(148,163,184,.16));overflow:hidden;display:flex;gap:1px;}' +
    '.ag-ctx-bar-seg{height:100%;transition:width 220ms ease;}' +
    '.ag-ctx-grid{display:grid;grid-template-columns:repeat(20,minmax(0,1fr));gap:2.5px;padding:2px 0;}' +
    '.ag-ctx-cell{aspect-ratio:1/1;border-radius:2.5px;border:none;padding:0;cursor:pointer;transition:transform 90ms ease,outline-color 90ms ease;background:var(--secondary,rgba(148,163,184,.14));}' +
    '.ag-ctx-cell[data-empty="1"]{cursor:default;opacity:.45;}' +
    '.ag-ctx-cell[data-sel="1"]{outline:1.5px solid var(--foreground,#fff);outline-offset:1px;transform:scale(1.15);z-index:1;}' +
    '.ag-ctx-detail{font-size:11px;line-height:1.35;color:var(--muted-foreground,#9ca3af);display:flex;align-items:center;justify-content:space-between;gap:6px;min-height:16px;}' +
    '.ag-ctx-legend{display:flex;flex-wrap:wrap;gap:4px 8px;}' +
    '.ag-ctx-leg-item{display:inline-flex;align-items:center;gap:4px;font-size:10.5px;color:var(--secondary-foreground,#cbd5e1);background:transparent;border:none;padding:1px 2px;cursor:pointer;border-radius:4px;font-variant-numeric:tabular-nums;}' +
    '.ag-ctx-leg-item:hover,.ag-ctx-leg-item[data-sel="1"]{background:var(--secondary,rgba(148,163,184,.18));}' +
    '.ag-ctx-dot{width:7px;height:7px;border-radius:2px;flex-shrink:0;}';
  (document.head || document.documentElement).appendChild(st);
}
