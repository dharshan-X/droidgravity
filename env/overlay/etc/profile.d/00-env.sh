# 00-env.sh -- core environment of the tlx prefix.
export HOME="${HOME:-$(dirname "$PREFIX")}"
export TMPDIR="${TMPDIR:-$PREFIX/tmp}"
export PATH="$PREFIX/bin:/system/bin"
export LD_LIBRARY_PATH="$PREFIX/lib"

# Build Bionic LD_PRELOAD cleanly (libagy_sandbox first to handle posix_spawn + Termux paths, then libtermux-exec; never glibc libs)
_agy_preload=""
[ -f "$PREFIX/lib/libagy_sandbox.so" ] && _agy_preload="$PREFIX/lib/libagy_sandbox.so"
[ -f "$PREFIX/lib/libtermux-exec.so" ] && _agy_preload="${_agy_preload:+$_agy_preload:}$PREFIX/lib/libtermux-exec.so"
if [ -n "$_agy_preload" ]; then
    export LD_PRELOAD="$_agy_preload"
fi
unset _agy_preload

export TERMUX__PREFIX="$PREFIX"
export TERMUX__ROOTFS="/"
export TERMUX_APP__DATA_DIR="$(dirname "$PREFIX")"

# Bridges set the package id for core-launched tools; derive it for direct shells.
if [ -z "${AGY_APPLICATION_ID:-}" ]; then
    _agy_pkg_dir="$(dirname "$(dirname "$PREFIX")")"
    AGY_APPLICATION_ID="$(basename "$_agy_pkg_dir")"
    unset _agy_pkg_dir
fi
export AGY_APPLICATION_ID

export SSL_CERT_FILE="$PREFIX/etc/tls/cert.pem"
export CURL_CA_BUNDLE="$PREFIX/etc/tls/cert.pem"
export GIT_SSL_CAINFO="$PREFIX/etc/tls/cert.pem"
export GIT_CONFIG_NOSYSTEM=1
export GIT_ATTR_NOSYSTEM=1
export GIT_TEMPLATE_DIR="$PREFIX/share/git-core/templates"
export GIT_EXEC_PATH="$PREFIX/libexec/git-core"
export EDITOR="${EDITOR:-nano}"
export PAGER="${PAGER:-less -R}"
export OPENSSL_CONF="$PREFIX/etc/tls/openssl.cnf"
export LANG="${LANG:-C.UTF-8}"
export LC_ALL="${LC_ALL:-C.UTF-8}"
export TZ="${TZ:-UTC}"
[ -d "$PREFIX/share/terminfo" ] && export TERMINFO="$PREFIX/share/terminfo"
[ -f "$PREFIX/etc/inputrc" ] && export INPUTRC="$PREFIX/etc/inputrc"

# CPU & toolchain compatibility: baseline ARMv8.0-A with dynamic outline atomics
export CFLAGS="-march=armv8-a -moutline-atomics ${CFLAGS:-}"
export CXXFLAGS="-march=armv8-a -moutline-atomics ${CXXFLAGS:-}"
mkdir -p "$TMPDIR" "$HOME" 2>/dev/null || true
