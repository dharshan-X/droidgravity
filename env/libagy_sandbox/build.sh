#!/usr/bin/env bash
# build.sh - compile libagy_sandbox.so targeting baseline ARMv8.0-A Bionic
set -euo pipefail

DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ENV_DIR="$(dirname "$DIR")"
CC="${CC:-clang}"
CFLAGS="${CFLAGS:--march=armv8-a -O2 -Wall -Wextra -fPIC -shared}"
OUT_LOCAL="$DIR/libagy_sandbox.so"
OUT_OVERLAY="$ENV_DIR/overlay/lib/libagy_sandbox.so"

"$CC" $CFLAGS "$DIR/libagy_sandbox.c" -ldl -o "$OUT_LOCAL"
mkdir -p "$(dirname "$OUT_OVERLAY")"
cp -f "$OUT_LOCAL" "$OUT_OVERLAY"
chmod 755 "$OUT_LOCAL" "$OUT_OVERLAY"
echo "Built: $OUT_LOCAL -> $OUT_OVERLAY"
