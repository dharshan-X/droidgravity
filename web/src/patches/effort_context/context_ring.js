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
