(function(){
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

/*
 * patches/effort_context/effort_slider.js - Interactive Effort Slider replacing vertical Thinking effort list.
 */
'use strict';

var EFFORT_INFO_TEXT =
  'Controls how much reasoning time and quota the model uses before answering. Higher effort helps on hard problems at the cost of latency and quota.';

function clamp(n, lo, hi) {
  return n < lo ? lo : (n > hi ? hi : n);
}

function createEffortSliderComp() {
  return function AgEffortSlider(props) {
    ensureStyles();
    var React = props.React;
    var efforts = Array.isArray(props.efforts) && props.efforts.length ? props.efforts : ['low', 'medium', 'high'];
    var labels = Array.isArray(props.labels) && props.labels.length === efforts.length ? props.labels : efforts;
    var currentEffort = props.currentEffort;
    var onSelectEffort = typeof props.onSelectEffort === 'function' ? props.onSelectEffort : function () {};

    var actualIdx = efforts.indexOf(currentEffort);
    if (actualIdx < 0) actualIdx = 0;

    var dragState = React.useState(null);
    var dragRatio = dragState[0];
    var setDragRatio = dragState[1];

    var hintState = React.useState(false);
    var showHint = hintState[0];
    var setShowHint = hintState[1];

    var trackRef = React.useRef(null);
    var draggingRef = React.useRef(false);
    var latestRatioRef = React.useRef(null);
    var lastSentIdxRef = React.useRef(actualIdx);

    React.useEffect(function () {
      lastSentIdxRef.current = actualIdx;
      if (!draggingRef.current) setDragRatio(null);
    }, [actualIdx]);

    var maxIdx = Math.max(1, efforts.length - 1);
    var isDragging = dragRatio !== null;
    var ratio = isDragging ? dragRatio : (efforts.length > 1 ? actualIdx / maxIdx : 1);
    var activeIdx = isDragging ? clamp(Math.round(ratio * maxIdx), 0, efforts.length - 1) : actualIdx;
    var activeLabel = labels[activeIdx] || currentEffort || '';

    function ratioFromClientX(clientX) {
      var el = trackRef.current;
      if (!el || efforts.length <= 1) return 1;
      var rect = el.getBoundingClientRect();
      if (!rect || rect.width <= 0) return actualIdx / maxIdx;
      var pad = 14;
      var usable = Math.max(1, rect.width - pad * 2);
      return clamp((clientX - rect.left - pad) / usable, 0, 1);
    }

    function commitIdx(idx) {
      if (idx === lastSentIdxRef.current) return;
      lastSentIdxRef.current = idx;
      onSelectEffort(efforts[idx]);
    }

    function stopEvent(e) {
      if (e && typeof e.stopPropagation === 'function') e.stopPropagation();
    }

    function stopAndPrevent(e) {
      stopEvent(e);
      if (e && typeof e.preventDefault === 'function' && e.cancelable !== false) e.preventDefault();
    }

    function startSlide(clientX, pointerId) {
      draggingRef.current = true;
      if (pointerId != null) {
        try {
          if (trackRef.current && typeof trackRef.current.setPointerCapture === 'function') {
            trackRef.current.setPointerCapture(pointerId);
          }
        } catch (_) {}
      }
      var r = ratioFromClientX(clientX);
      latestRatioRef.current = r;
      setDragRatio(r);
    }

    function moveSlide(clientX) {
      if (!draggingRef.current) return;
      var r = ratioFromClientX(clientX);
      latestRatioRef.current = r;
      setDragRatio(r);
    }

    function endSlide(clientX, pointerId) {
      if (!draggingRef.current) return;
      draggingRef.current = false;
      if (pointerId != null) {
        try {
          if (trackRef.current && typeof trackRef.current.releasePointerCapture === 'function') {
            trackRef.current.releasePointerCapture(pointerId);
          }
        } catch (_) {}
      }
      var r = typeof clientX === 'number' ? ratioFromClientX(clientX) : latestRatioRef.current;
      latestRatioRef.current = null;
      setDragRatio(null);
      if (r !== null && r !== undefined) {
        var idx = clamp(Math.round(r * maxIdx), 0, efforts.length - 1);
        commitIdx(idx);
      }
    }

    function onPointerDown(e) {
      if (typeof e.button === 'number' && e.button !== 0 && e.pointerType === 'mouse') return;
      stopAndPrevent(e);
      startSlide(e.clientX, e.pointerId);
    }

    function onPointerMove(e) {
      if (!draggingRef.current) return;
      stopAndPrevent(e);
      moveSlide(e.clientX);
    }

    function onPointerEnd(e) {
      if (!draggingRef.current) return;
      stopAndPrevent(e);
      endSlide(e && typeof e.clientX === 'number' ? e.clientX : null, e ? e.pointerId : null);
    }

    function onTouchStart(e) {
      stopEvent(e);
      var t = e && e.touches && e.touches[0];
      if (t) startSlide(t.clientX, null);
    }

    function onTouchMove(e) {
      if (!draggingRef.current) return;
      stopAndPrevent(e);
      var t = e && e.touches && e.touches[0];
      if (t) moveSlide(t.clientX);
    }

    function onTouchEnd(e) {
      if (!draggingRef.current) return;
      stopEvent(e);
      var t = e && e.changedTouches && e.changedTouches[0];
      endSlide(t ? t.clientX : null, null);
    }

    function onKeyDown(e) {
      if (e.key === 'ArrowRight' || e.key === 'ArrowUp') {
        e.preventDefault();
        stopEvent(e);
        commitIdx(clamp(activeIdx + 1, 0, efforts.length - 1));
      } else if (e.key === 'ArrowLeft' || e.key === 'ArrowDown') {
        e.preventDefault();
        stopEvent(e);
        commitIdx(clamp(activeIdx - 1, 0, efforts.length - 1));
      } else if (e.key === 'Home') {
        e.preventDefault();
        stopEvent(e);
        commitIdx(0);
      } else if (e.key === 'End') {
        e.preventDefault();
        stopEvent(e);
        commitIdx(efforts.length - 1);
      }
    }

    var fillPct = 8 + ratio * 92;
    var thumbLeftExpr = 'calc(' + (ratio * 100).toFixed(2) + '% - ' + (2 + ratio * 26).toFixed(2) + 'px)';

    var ticks = [];
    for (var ti = 0; ti < efforts.length; ti++) {
      ticks.push(React.createElement('span', { key: 't_' + ti, className: 'ag-eff-tick' }));
    }

    var stopButtons = efforts.map(function (eff, idx) {
      return React.createElement(
        'button',
        {
          key: eff,
          type: 'button',
          className: 'ag-eff-stop-btn',
          'data-testid': 'model-selector-effort-option',
          'data-effort': eff,
          'data-active': idx === activeIdx ? '1' : '0',
          'data-no-drag': '',
          onPointerDown: stopEvent,
          onClick: function (ev) {
            stopEvent(ev);
            commitIdx(idx);
          }
        },
        labels[idx]
      );
    });

    return React.createElement(
      'div',
      {
        className: 'ag-eff-wrap',
        'data-testid': 'model-selector-effort-slider-card',
        'data-no-drag': '',
        onClick: stopEvent,
        onPointerDown: stopEvent,
        onTouchStart: stopEvent
      },
      React.createElement(
        'div',
        { className: 'ag-eff-hd', 'data-testid': 'model-selector-effort-header' },
        React.createElement(
          'span',
          { className: 'ag-eff-title' },
          'Effort ',
          React.createElement('span', { className: 'ag-eff-val' }, activeLabel)
        ),
        React.createElement(
          'button',
          {
            type: 'button',
            className: 'ag-eff-info',
            'data-testid': 'model-selector-effort-info',
            'data-tooltip-id': props.infoId || undefined,
            'aria-expanded': showHint ? 'true' : 'false',
            'aria-label': EFFORT_INFO_TEXT,
            'data-no-drag': '',
            onPointerDown: stopEvent,
            onClick: function (ev) {
              stopEvent(ev);
              setShowHint(function (v) { return !v; });
            }
          },
          '?'
        )
      ),
      props.TooltipComp && props.infoId
        ? React.createElement(
            props.TooltipComp,
            { id: props.infoId, place: 'top', className: 'max-w-[240px] whitespace-normal' },
            EFFORT_INFO_TEXT
          )
        : null,
      showHint
        ? React.createElement('div', { className: 'ag-eff-hint' }, EFFORT_INFO_TEXT)
        : null,
      React.createElement(
        'div',
        { className: 'ag-eff-caps' },
        React.createElement('span', null, 'Faster'),
        React.createElement('span', null, 'Smarter')
      ),
      React.createElement(
        'div',
        {
          ref: trackRef,
          className: 'ag-eff-track',
          'data-no-drag': '',
          role: 'slider',
          tabIndex: 0,
          'aria-label': 'Thinking effort',
          'aria-valuemin': 0,
          'aria-valuemax': efforts.length - 1,
          'aria-valuenow': activeIdx,
          'aria-valuetext': activeLabel,
          'data-dragging': isDragging ? '1' : '0',
          onPointerDown: onPointerDown,
          onPointerMove: onPointerMove,
          onPointerUp: onPointerEnd,
          onPointerCancel: onPointerEnd,
          onTouchStart: onTouchStart,
          onTouchMove: onTouchMove,
          onTouchEnd: onTouchEnd,
          onTouchCancel: onTouchEnd,
          onKeyDown: onKeyDown
        },
        React.createElement(
          'div',
          { className: 'ag-eff-fill', style: { width: fillPct.toFixed(2) + '%' } },
          React.createElement('div', { className: 'ag-eff-mosaic' })
        ),
        React.createElement('div', { className: 'ag-eff-ticks' }, ticks),
        React.createElement('div', { className: 'ag-eff-thumb', style: { left: thumbLeftExpr } })
      ),
      React.createElement('div', { className: 'ag-eff-stops' }, stopButtons)
    );
  };
}

/*
 * patches/effort_context/context_data.js - Live contextWindowMetadata fetcher & breakdown calculator.
 */
'use strict';

var DEFAULT_MAX_CONTEXT = 512000;
var cacheByCascade = Object.create(null);

function resolveCoreBase() {
  try {
    if (window.AntigravityBridge && typeof window.AntigravityBridge.coreBase === 'function') {
      return window.AntigravityBridge.coreBase();
    }
  } catch (_) {}
  try {
    var ep = window.__AG_ENDPOINTS__ || {};
    var cfg = window.__APP_CONFIG__ || {};
    if (ep.core) return String(ep.core).replace(/\/$/, '');
    if (cfg.engineBaseUrl) return String(cfg.engineBaseUrl).replace(/\/$/, '');
    var port = cfg.enginePort || ep.enginePort || 45157;
    return 'https://127.0.0.1:' + port;
  } catch (_) {}
  return '';
}

function resolveCsrf() {
  try {
    if (window.AntigravityBridge && typeof window.AntigravityBridge.getCsrfToken === 'function') {
      var t = window.AntigravityBridge.getCsrfToken();
      if (t) return t;
    }
  } catch (_) {}
  try {
    if (window.__AG_CSRF__) return String(window.__AG_CSRF__);
    if (window.Android && typeof window.Android.getCsrfToken === 'function') {
      var at = window.Android.getCsrfToken();
      if (at) return String(at);
    }
  } catch (_) {}
  return '';
}

function postCoreRpc(method, body) {
  var base = resolveCoreBase();
  if (!base || typeof fetch !== 'function') return Promise.resolve(null);
  var url = base + '/exa.language_server_pb.LanguageServerService/' + method;
  var headers = { 'Content-Type': 'application/json' };
  var csrf = resolveCsrf();
  if (csrf) headers['x-codeium-csrf-token'] = csrf;
  return fetch(url, {
    method: 'POST',
    headers: headers,
    body: JSON.stringify(body || {})
  }).then(function (resp) {
    if (!resp || !resp.ok) return null;
    return resp.json().catch(function () { return null; });
  }).catch(function () {
    return null;
  });
}

function toNum(v) {
  var n = Number(v);
  return isFinite(n) && n > 0 ? n : 0;
}

function extractUsageFromGenMetaList(genMetas) {
  if (!Array.isArray(genMetas) || !genMetas.length) return null;
  for (var i = genMetas.length - 1; i >= 0; i--) {
    var gm = genMetas[i];
    var cm = gm && gm.chatModel;
    if (!cm) continue;
    var cwm = cm.chatStartMetadata && cm.chatStartMetadata.contextWindowMetadata;
    var usage = cm.usage || null;
    var tb = (cwm && cwm.tokenBreakdown) || null;
    var maxCtx = toNum(cwm && cwm.maxContextTokens) || DEFAULT_MAX_CONTEXT;
    var used = toNum(cwm && cwm.estimatedTokensUsed) ||
      toNum(tb && tb.totalTokens) ||
      toNum(usage && usage.inputTokens);
    if (!used && !(tb && Array.isArray(tb.groups) && tb.groups.length)) continue;

    return {
      estimatedTokensUsed: used,
      maxContextTokens: maxCtx,
      groups: (tb && Array.isArray(tb.groups)) ? tb.groups : [],
      lastUsage: usage ? {
        inputTokens: toNum(usage.inputTokens),
        outputTokens: toNum(usage.outputTokens),
        thinkingOutputTokens: toNum(usage.thinkingOutputTokens),
        cacheReadTokens: toNum(usage.cacheReadTokens),
        model: usage.model || cm.model || ''
      } : null,
      updatedAt: Date.now()
    };
  }
  return null;
}

function getCacheEntry(cascadeId) {
  if (!cascadeId) return null;
  var key = String(cascadeId);
  if (!cacheByCascade[key]) {
    cacheByCascade[key] = {
      cascadeId: key,
      totalGenMeta: 0,
      snapshot: null,
      loading: false,
      inFlight: null,
      listeners: new Set()
    };
  }
  return cacheByCascade[key];
}

function notifyEntry(entry) {
  if (!entry) return;
  entry.listeners.forEach(function (fn) {
    try { fn(entry.snapshot); } catch (_) {}
  });
}

function refreshCascadeContext(cascadeId, forceFull) {
  if (!cascadeId) return Promise.resolve(null);
  var entry = getCacheEntry(cascadeId);
  if (entry.inFlight) return entry.inFlight;

  entry.loading = true;
  var runPromise;

  if (!forceFull && entry.totalGenMeta > 0) {
    var offset = Math.max(0, entry.totalGenMeta - 1);
    runPromise = postCoreRpc('GetCascadeTrajectoryGeneratorMetadata', {
      cascadeId: entry.cascadeId,
      generatorMetadataOffset: offset
    }).then(function (tail) {
      if (tail && Array.isArray(tail.generatorMetadata) && tail.generatorMetadata.length > 0) {
        entry.totalGenMeta = Math.max(entry.totalGenMeta, offset + tail.generatorMetadata.length);
        var snap = extractUsageFromGenMetaList(tail.generatorMetadata);
        if (snap) {
          entry.snapshot = snap;
          notifyEntry(entry);
          return snap;
        }
      }
      return refreshCascadeContextFull(entry);
    });
  } else {
    runPromise = refreshCascadeContextFull(entry);
  }

  entry.inFlight = runPromise.finally(function () {
    entry.loading = false;
    entry.inFlight = null;
  });
  return entry.inFlight;
}

function refreshCascadeContextFull(entry) {
  return postCoreRpc('GetCascadeTrajectory', {
    cascadeId: entry.cascadeId,
    trajectoryVerbosity: 'CLIENT_TRAJECTORY_VERBOSITY_PROD_UI'
  }).then(function (resp) {
    var tr = resp && resp.trajectory;
    var gm = tr && Array.isArray(tr.generatorMetadata) ? tr.generatorMetadata : [];
    var total = toNum(resp && resp.numTotalGeneratorMetadata) || gm.length;
    entry.totalGenMeta = total;

    if (total > gm.length && gm.length >= 0) {
      var off = Math.max(0, total - 2);
      return postCoreRpc('GetCascadeTrajectoryGeneratorMetadata', {
        cascadeId: entry.cascadeId,
        generatorMetadataOffset: off
      }).then(function (tail) {
        var tailList = tail && Array.isArray(tail.generatorMetadata) && tail.generatorMetadata.length
          ? tail.generatorMetadata
          : gm;
        var snap = extractUsageFromGenMetaList(tailList);
        if (snap) entry.snapshot = snap;
        notifyEntry(entry);
        return entry.snapshot;
      });
    }

    var snap = extractUsageFromGenMetaList(gm);
    if (snap) entry.snapshot = snap;
    notifyEntry(entry);
    return entry.snapshot;
  });
}

/*
 * patches/effort_context/context_ring.js - Claude-style circular progress ring & inline Heat Map panel.
 */
'use strict';

var GROUP_META = {
  TOKEN_TYPE_SYSTEM_PROMPT: { short: 'System', color: '#6366f1' },
  TOKEN_TYPE_TOOLS:         { short: 'Tools', color: '#06b6d4' },
  TOKEN_TYPE_RULES:         { short: 'Rules', color: '#a855f7' },
  TOKEN_TYPE_SKILLS:        { short: 'Skills', color: '#3b82f6' },
  TOKEN_TYPE_PLUGINS:       { short: 'Plugins', color: '#0ea5e9' },
  TOKEN_TYPE_SUBAGENTS:     { short: 'Subagents', color: '#14b8a6' },
  TOKEN_TYPE_CHAT_MESSAGES: { short: 'Messages', color: '#22c55e' }
};

function fmtTokens(n) {
  var num = Number(n) || 0;
  if (num >= 1000000) return (num / 1000000).toFixed(1) + 'M';
  if (num >= 1000) return (num / 1000).toFixed(1) + 'K';
  return String(Math.round(num));
}

function usageColor(pct) {
  if (pct >= 85) return '#ef4444';
  if (pct >= 60) return '#f59e0b';
  return '#2dd4bf';
}

function heatColorForStep(stepTokens, peakStepTokens) {
  var r = peakStepTokens > 0 ? Math.min(1, stepTokens / peakStepTokens) : 0;
  if (r >= 0.72) return '#ef4444';
  if (r >= 0.45) return '#f97316';
  if (r >= 0.24) return '#eab308';
  return '#22c55e';
}

function useCascadeContextSnapshot(React, cascadeId, isRunning, expanded) {
  var state = React.useState(function () {
    var entry = cascadeId ? getCacheEntry(cascadeId) : null;
    return entry ? entry.snapshot : null;
  });
  var snap = state[0];
  var setSnap = state[1];
  var prevRunRef = React.useRef(!!isRunning);

  React.useEffect(function () {
    if (!cascadeId) {
      setSnap(null);
      return;
    }
    var entry = getCacheEntry(cascadeId);
    setSnap(entry.snapshot || null);
    entry.listeners.add(setSnap);
    refreshCascadeContext(cascadeId, false);
    return function () {
      entry.listeners.delete(setSnap);
    };
  }, [cascadeId]);

  React.useEffect(function () {
    var wasRunning = prevRunRef.current;
    prevRunRef.current = !!isRunning;
    if (cascadeId && ((wasRunning && !isRunning) || expanded)) {
      refreshCascadeContext(cascadeId, false);
    }
  }, [cascadeId, isRunning, expanded]);

  React.useEffect(function () {
    if (!cascadeId || !isRunning) return;
    var id = setInterval(function () {
      refreshCascadeContext(cascadeId, false);
    }, 4000);
    return function () { clearInterval(id); };
  }, [cascadeId, isRunning]);

  return snap;
}

function buildHeatModel(snap) {
  var maxTokens = (snap && snap.maxContextTokens) || DEFAULT_MAX_CONTEXT;
  var groups = (snap && Array.isArray(snap.groups)) ? snap.groups : [];
  var used = (snap && snap.estimatedTokensUsed) || 0;
  if (!used && groups.length) {
    used = groups.reduce(function (acc, g) { return acc + toNum(g.numTokens); }, 0);
  }
  var pct = maxTokens > 0 ? Math.min(100, (used / maxTokens) * 100) : 0;
  var freeTokens = Math.max(0, maxTokens - used);

  var categories = [];
  var rawSteps = [];
  groups.forEach(function (g) {
    var type = g.type || '';
    var meta = GROUP_META[type] || { short: g.name || 'Other', color: '#64748b' };
    var gTok = toNum(g.numTokens);
    if (gTok <= 0) return;
    categories.push({
      id: type || g.name,
      label: meta.short,
      fullName: g.name || meta.short,
      color: meta.color,
      tokens: gTok,
      children: Array.isArray(g.children) ? g.children : []
    });
    if (type === 'TOKEN_TYPE_CHAT_MESSAGES' && Array.isArray(g.children)) {
      g.children.forEach(function (ch) {
        var cTok = toNum(ch.numTokens);
        if (cTok > 0) {
          rawSteps.push({ name: ch.name || 'Step', tokens: cTok });
        }
      });
    }
  });

  var peakStepTokens = rawSteps.reduce(function (m, s) { return Math.max(m, s.tokens); }, 0);

  // Allocate 100 grid tiles proportionally across prefix groups, message steps (by heat), and free space
  var totalCells = 100;
  var usedCellsTarget = maxTokens > 0 ? Math.min(totalCells, Math.max(used > 0 ? 1 : 0, Math.round((used / maxTokens) * totalCells))) : 0;

  var nonMsgCategories = categories.filter(function (c) { return c.id !== 'TOKEN_TYPE_CHAT_MESSAGES'; });
  var cells = [];

  var prefixCellsBudget = 0;
  var nonMsgTotal = nonMsgCategories.reduce(function (a, c) { return a + c.tokens; }, 0);
  if (used > 0 && nonMsgTotal > 0) {
    prefixCellsBudget = Math.min(usedCellsTarget, Math.max(1, Math.round((nonMsgTotal / used) * usedCellsTarget)));
  }

  var prefixRemaining = prefixCellsBudget;
  nonMsgCategories.forEach(function (cat, idx) {
    var share = nonMsgTotal > 0 ? Math.round((cat.tokens / nonMsgTotal) * prefixCellsBudget) : 0;
    if (cat.tokens > 0 && share === 0 && prefixRemaining > 0) share = 1;
    if (idx === nonMsgCategories.length - 1) share = Math.max(0, prefixRemaining);
    share = Math.min(prefixRemaining, share);
    prefixRemaining -= share;
    for (var i = 0; i < share; i++) {
      cells.push({
        color: cat.color,
        categoryId: cat.id,
        title: cat.fullName + ': ' + fmtTokens(cat.tokens) + ' (' + ((cat.tokens / maxTokens) * 100).toFixed(1) + '%)',
        tokens: cat.tokens,
        empty: false
      });
    }
  });

  var msgCellsBudget = Math.max(0, usedCellsTarget - cells.length);
  if (msgCellsBudget > 0) {
    if (rawSteps.length > 0) {
      var bucketSize = rawSteps.length / msgCellsBudget;
      for (var cIdx = 0; cIdx < msgCellsBudget; cIdx++) {
        var sStart = Math.floor(cIdx * bucketSize);
        var sEnd = Math.max(sStart + 1, Math.floor((cIdx + 1) * bucketSize));
        var slice = rawSteps.slice(sStart, Math.min(rawSteps.length, sEnd));
        var sumTok = 0;
        var maxStep = slice[0] || { name: 'Message', tokens: 0 };
        slice.forEach(function (st) {
          sumTok += st.tokens;
          if (st.tokens >= maxStep.tokens) maxStep = st;
        });
        var avgTok = slice.length ? sumTok / slice.length : 0;
        var color = heatColorForStep(Math.max(avgTok, maxStep.tokens * 0.72), peakStepTokens);
        var label = slice.length > 1
          ? ('Steps ' + slice[0].name.split(':')[0] + '–' + slice[slice.length - 1].name.split(':')[0] +
            ': ' + fmtTokens(sumTok) + ' (peak ' + maxStep.name + ' · ' + fmtTokens(maxStep.tokens) + ')')
          : (maxStep.name + ': ' + fmtTokens(maxStep.tokens));
        cells.push({
          color: color,
          categoryId: 'TOKEN_TYPE_CHAT_MESSAGES',
          title: label,
          tokens: sumTok,
          empty: false
        });
      }
    } else {
      for (var m = 0; m < msgCellsBudget; m++) {
        cells.push({
          color: '#22c55e',
          categoryId: 'TOKEN_TYPE_CHAT_MESSAGES',
          title: 'Chat Messages: ' + fmtTokens(used - nonMsgTotal),
          tokens: used - nonMsgTotal,
          empty: false
        });
      }
    }
  }

  while (cells.length < totalCells) {
    cells.push({
      color: null,
      categoryId: 'FREE',
      title: 'Free context window: ' + fmtTokens(freeTokens),
      tokens: freeTokens,
      empty: true
    });
  }

  var hottestStep = rawSteps.reduce(function (best, s) {
    return !best || s.tokens > best.tokens ? s : best;
  }, null);

  return {
    used: used,
    maxTokens: maxTokens,
    pct: pct,
    freeTokens: freeTokens,
    categories: categories,
    cells: cells,
    hottestStep: hottestStep,
    lastUsage: snap && snap.lastUsage
  };
}

function createContextRingComp() {
  return function AgContextRing(props) {
    ensureStyles();
    var React = props.React;
    var snap = useCascadeContextSnapshot(React, props.cascadeId, props.isRunning, props.expanded);
    var used = (snap && snap.estimatedTokensUsed) || 0;
    var maxTok = (snap && snap.maxContextTokens) || DEFAULT_MAX_CONTEXT;
    var pct = maxTok > 0 ? Math.min(100, (used / maxTok) * 100) : 0;
    var roundedPct = Math.round(pct);
    var color = used > 0 ? usageColor(pct) : 'var(--muted-foreground,#9ca3af)';

    var r = 8.8;
    var circ = 2 * Math.PI * r;
    var dashOffset = circ * (1 - pct / 100);

    return React.createElement(
      'button',
      {
        type: 'button',
        className: 'ag-ctx-ring-btn',
        'data-testid': 'ag-context-ring-trigger',
        'data-open': props.expanded ? '1' : '0',
        'aria-expanded': props.expanded ? 'true' : 'false',
        'aria-label': 'Context window ' + fmtTokens(used) + ' of ' + fmtTokens(maxTok) + ' (' + roundedPct + '%)',
        title: fmtTokens(used) + ' / ' + fmtTokens(maxTok) + ' tokens (' + pct.toFixed(1) + '%)',
        onClick: function (e) {
          if (e && typeof e.stopPropagation === 'function') e.stopPropagation();
          if (typeof props.onToggle === 'function') props.onToggle();
        }
      },
      React.createElement(
        'svg',
        { className: 'ag-ctx-ring-svg', viewBox: '0 0 26 26', 'aria-hidden': 'true' },
        React.createElement('circle', {
          cx: 13,
          cy: 13,
          r: r,
          fill: 'none',
          stroke: 'var(--border,rgba(148,163,184,0.28))',
          strokeWidth: 4.5
        }),
        React.createElement('circle', {
          cx: 13,
          cy: 13,
          r: r,
          fill: 'none',
          stroke: color,
          strokeWidth: 4.5,
          strokeLinecap: 'round',
          strokeDasharray: circ.toFixed(2),
          strokeDashoffset: dashOffset.toFixed(2),
          transform: 'rotate(-90 13 13)'
        })
      )
    );
  };
}

function createContextHeatMapComp() {
  return function AgContextHeatMap(props) {
    ensureStyles();
    var React = props.React;
    var expanded = !!props.expanded;
    var hasOpenedRef = React.useRef(false);
    if (expanded) hasOpenedRef.current = true;
    var snap = useCascadeContextSnapshot(React, props.cascadeId, props.isRunning, expanded);

    var selState = React.useState(null);
    var selectedIdx = selState[0];
    var setSelectedIdx = selState[1];

    var catState = React.useState(null);
    var selectedCat = catState[0];
    var setSelectedCat = catState[1];

    React.useEffect(function () {
      if (!expanded) {
        setSelectedIdx(null);
        setSelectedCat(null);
      }
    }, [expanded]);

    var model = React.useMemo(function () { return buildHeatModel(snap); }, [snap]);
    var accent = usageColor(model.pct);

    var barSegments = model.categories.map(function (c) {
      var w = model.maxTokens > 0 ? Math.max(0.8, (c.tokens / model.maxTokens) * 100) : 0;
      return React.createElement('div', {
        key: c.id,
        className: 'ag-ctx-bar-seg',
        style: { width: w.toFixed(2) + '%', backgroundColor: c.color }
      });
    });

    var gridCells = model.cells.map(function (cell, idx) {
      var isSel = selectedIdx === idx || (selectedCat && cell.categoryId === selectedCat);
      return React.createElement('button', {
        key: 'c_' + idx,
        type: 'button',
        className: 'ag-ctx-cell',
        'data-empty': cell.empty ? '1' : '0',
        'data-sel': isSel ? '1' : '0',
        'aria-label': cell.title,
        title: cell.title,
        style: cell.color ? { backgroundColor: cell.color } : undefined,
        onClick: function (e) {
          if (e && typeof e.stopPropagation === 'function') e.stopPropagation();
          setSelectedCat(null);
          setSelectedIdx(function (prev) { return prev === idx ? null : idx; });
        }
      });
    });

    var legendItems = model.categories.map(function (cat) {
      return React.createElement(
        'button',
        {
          key: cat.id,
          type: 'button',
          className: 'ag-ctx-leg-item',
          'data-sel': selectedCat === cat.id ? '1' : '0',
          onClick: function (e) {
            if (e && typeof e.stopPropagation === 'function') e.stopPropagation();
            setSelectedIdx(null);
            setSelectedCat(function (prev) { return prev === cat.id ? null : cat.id; });
          }
        },
        React.createElement('span', { className: 'ag-ctx-dot', style: { backgroundColor: cat.color } }),
        React.createElement('span', null, cat.label + ' ' + fmtTokens(cat.tokens))
      );
    });

    legendItems.push(
      React.createElement(
        'span',
        { key: 'FREE', className: 'ag-ctx-leg-item', style: { cursor: 'default', opacity: 0.72 } },
        React.createElement('span', { className: 'ag-ctx-dot', style: { backgroundColor: 'rgba(148,163,184,0.28)' } }),
        React.createElement('span', null, 'Free ' + fmtTokens(model.freeTokens))
      )
    );

    var detailText = 'Tap any block or category to inspect token heat';
    if (selectedIdx !== null && model.cells[selectedIdx]) {
      detailText = model.cells[selectedIdx].title;
    } else if (selectedCat) {
      var foundCat = model.categories.find(function (c) { return c.id === selectedCat; });
      if (foundCat) {
        detailText = foundCat.fullName + ': ' + fmtTokens(foundCat.tokens) +
          ' (' + ((foundCat.tokens / model.maxTokens) * 100).toFixed(1) + '%)';
      }
    } else if (model.hottestStep) {
      detailText = 'Peak turn: ' + model.hottestStep.name + ' (' + fmtTokens(model.hottestStep.tokens) + ')';
    } else if (!props.cascadeId) {
      detailText = 'New conversation · ready (0 / ' + fmtTokens(model.maxTokens) + ')';
    }

    var turnIoText = model.lastUsage
      ? ('In ' + fmtTokens(model.lastUsage.inputTokens) +
         ' · Out ' + fmtTokens(model.lastUsage.outputTokens) +
         (model.lastUsage.cacheReadTokens ? (' · Cache ' + fmtTokens(model.lastUsage.cacheReadTokens)) : ''))
      : '';

    return React.createElement(
      'div',
      {
        className: 'ag-ctx-expand',
        'data-testid': 'ag-context-heatmap-panel',
        'data-open': expanded ? '1' : '0',
        'aria-hidden': expanded ? 'false' : 'true'
      },
      React.createElement(
        'div',
        { className: 'ag-ctx-expand-inner' },
        (expanded || hasOpenedRef.current)
          ? React.createElement(
              'div',
              { className: 'ag-ctx-panel' },
              React.createElement(
                'div',
                { className: 'ag-ctx-hdr' },
                React.createElement(
                  'div',
                  { className: 'ag-ctx-hdr-l' },
                  React.createElement('span', { style: { fontWeight: 600 } }, 'Context Heat Map')
                ),
                React.createElement(
                  'button',
                  {
                    type: 'button',
                    className: 'ag-ctx-close',
                    'aria-label': 'Close context heat map',
                    onClick: function (e) {
                      if (e && typeof e.stopPropagation === 'function') e.stopPropagation();
                      if (typeof props.onClose === 'function') props.onClose();
                    }
                  },
                  '\u00d7'
                )
              ),
              React.createElement('div', { className: 'ag-ctx-bar' }, barSegments),
              React.createElement('div', { className: 'ag-ctx-grid' }, gridCells),
              React.createElement(
                'div',
                { className: 'ag-ctx-detail' },
                React.createElement(
                  'span',
                  { style: { overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' } },
                  detailText
                ),
                turnIoText
                  ? React.createElement(
                      'span',
                      { style: { flexShrink: 0, fontVariantNumeric: 'tabular-nums', opacity: 0.85 } },
                      turnIoText
                    )
                  : null
              ),
              React.createElement('div', { className: 'ag-ctx-legend' }, legendItems)
            )
          : null
      )
    );
  };
}

if (typeof window !== 'undefined') {
  window.__agEffortSliderComp = createEffortSliderComp();
  window.__agContextRingComp = createContextRingComp();
  window.__agContextHeatMapComp = createContextHeatMapComp();
  window.__agEffortContext = {
    __installed: true,
    refresh: refreshCascadeContext,
    buildHeatModel: buildHeatModel
  };
}


})();
