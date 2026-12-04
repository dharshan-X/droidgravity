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
