#!/usr/bin/env bash
# Build web assets on a disposable copy and prove upstream main.js stays intact.
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
TMP_DIR="${TMPDIR:-${HOME:-.}/.tmp}"
mkdir -p "$TMP_DIR"
TMP="$(mktemp -d "$TMP_DIR/agy-web-test.XXXXXX")"
trap 'rm -rf "$TMP"' EXIT
cp -a "$ROOT/web" "$TMP/web"
before="$(sha256sum "$TMP/web/main.js" | cut -d' ' -f1)"
bash "$TMP/web/build.sh"
after="$(sha256sum "$TMP/web/main.js" | cut -d' ' -f1)"
[ "$before" = "$after" ] || { echo "web/build.sh modified source main.js" >&2; exit 1; }
[ -s "$TMP/web/generated/main.js" ] || { echo "generated/main.js missing" >&2; exit 1; }
grep -Fq 'src="./generated/main.js"' "$TMP/web/index.html"

# Verify no double IIFE wrappers in generated bundles (excluding vendor main.js)
for f in "$TMP"/web/generated/boot/*.js "$TMP"/web/generated/patches/*.js; do
    [ -f "$f" ] || continue
    if awk '
        BEGIN { iife_opens = 0; in_block = 0 }
        {
            line = $0
            if (in_block) {
                if (line ~ /\*\//) { sub(/^.*\*\//, "", line); in_block = 0 }
                else next
            }
            if (line ~ /\/\*/) { sub(/\/\*.*$/, "", line); in_block = 1 }
            sub(/^[ \t]+/, "", line)
            if (line ~ /^\(function/) iife_opens++
        }
        END { if (iife_opens > 1) exit 0; exit 1 }
    ' "$f"; then
        echo "Double IIFE wrapper detected in $f" >&2
        exit 1
    fi
done

grep -Fq 'terminal-card-layout' "$TMP/web/generated/patches/web_optimizations.js" || { echo "missing terminal-card-layout rule" >&2; exit 1; }
grep -Fq 'halloween-theme' "$TMP/web/generated/patches/theme_sync.js" || { echo "missing halloween-theme rule" >&2; exit 1; }
grep -Fq 'ag-halloween-fx' "$TMP/web/generated/patches/theme_sync.js" || { echo "missing ag-halloween-fx visuals" >&2; exit 1; }
grep -Fq 'data-ag-halloween' "$TMP/web/generated/boot/theme-bootstrap.js" || { echo "missing data-ag-halloween bootstrap" >&2; exit 1; }
grep -Fq 'window.sshRemote' "$TMP/web/generated/patches/ssh_remote.js" || { echo "missing window.sshRemote bundle" >&2; exit 1; }
grep -Fq 'window.__agShizukuPlus' "$TMP/web/generated/patches/shizuku_plus.js" || { echo "missing window.__agShizukuPlus bundle" >&2; exit 1; }
grep -Fq '__agShizukuSettingsRow' "$TMP/web/generated/main.js" || { echo "missing __agShizukuSettingsRow anchor injection" >&2; exit 1; }
grep -Fq '__agEffortSliderComp' "$TMP/web/generated/patches/effort_context.js" || { echo "missing __agEffortSliderComp bundle" >&2; exit 1; }
grep -Fq '__agContextRingComp' "$TMP/web/generated/patches/effort_context.js" || { echo "missing __agContextRingComp bundle" >&2; exit 1; }
grep -Fq '__agContextHeatMapComp' "$TMP/web/generated/patches/effort_context.js" || { echo "missing __agContextHeatMapComp bundle" >&2; exit 1; }

echo "web build selftest: OK"
