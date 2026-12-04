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
