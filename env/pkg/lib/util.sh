#!/data/data/com.agy/files/usr/bin/bash
# util.sh -- shared helpers for pkg.

PKG_VERSION="0.1.0"

: "${PREFIX:?PREFIX must be exported by the AGY shell profile or pkg wrapper}"
PKG_ROOT="${PKG_ROOT:-$PREFIX/var/lib/pkg}"
PKG_DB="$PKG_ROOT/installed"
PKG_CACHE="$PKG_ROOT/cache"
PKG_INDEX="$PKG_ROOT/index"
PKG_ETC="$PREFIX/etc/pkg"

# TLS trust & system proxy sync: prefer merged user+Mozilla bundle at
# $HOME/etc/tls/cert.pem, falling back to $PREFIX/etc/tls/cert.pem.
_pkg_home="${HOME:-$(dirname "$PREFIX")}"
if [ -r "$_pkg_home/etc/proxy.env" ]; then
    . "$_pkg_home/etc/proxy.env"
fi
export NO_PROXY="${NO_PROXY:-127.0.0.1,localhost,::1,.local}"
export no_proxy="${no_proxy:-$NO_PROXY}"

PKG_CERT="$PREFIX/etc/tls/cert.pem"
if [ -s "$_pkg_home/etc/tls/cert.pem" ]; then
    PKG_CERT="$_pkg_home/etc/tls/cert.pem"
fi
unset _pkg_home
export SSL_CERT_FILE="$PKG_CERT"
export CURL_CA_BUNDLE="$PKG_CERT"
export REQUESTS_CA_BUNDLE="$PKG_CERT"
export OPENSSL_CONF="${OPENSSL_CONF:-$PREFIX/etc/tls/openssl.cnf}"

pkg_diagnose_curl_error() {
    local rc="$1" url="$2"
    case "$rc" in
        6)  warn "DNS resolution failed for $url (check Wi-Fi/cellular DNS or resolv.conf)" ;;
        5|7|56) warn "Connection/proxy failed for $url (HTTP_PROXY=${HTTP_PROXY:-direct})" ;;
        28) warn "Connection timed out for $url" ;;
        35|60|77) warn "TLS/certificate verification failed for $url (CA=$PKG_CERT)" ;;
    esac
}

log()  { printf 'pkg: %s\n' "$*" >&2; }
warn() { printf 'pkg: warn: %s\n' "$*" >&2; }
die()  { printf 'pkg: error: %s\n' "$*" >&2; exit 1; }

ensure_dirs() { mkdir -p "$PKG_DB" "$PKG_CACHE" "$PKG_INDEX" "$PKG_ROOT/tmp"; }

# rewrite_prefix [FILES_OR_DIRS...] -- rewrite legacy /data/data and modern
# /data/user/<id> app-private paths to the active $PREFIX. Every occurrence is
# replaced, not only the shebang, so helper bodies and generated .list files
# work after extraction. Text-only, no symlink traversal, idempotent.
# Accepts file/dir paths as arguments, or list of file paths via stdin (newline
# or null-separated). If no targets are provided or stdin is empty, scans $PREFIX.
rewrite_prefix() {
    local f esc pattern='/data/(data|user/[0-9]+)/[^/]*/files/usr'
    # Escape sed-replacement metacharacters in $PREFIX (never expected, cheap).
    esc="$(printf '%s' "$PREFIX" | sed 's/[\\&@]/\\&/g')"

    local targets=("$@")
    if [ "${#targets[@]}" -eq 0 ]; then
        if [ ! -t 0 ]; then
            # Read targets from stdin
            local item
            while IFS= read -r item; do
                [ -n "$item" ] && targets+=("$item")
            done
        fi
    fi

    # Fall back to $PREFIX if no arguments and stdin was empty
    if [ "${#targets[@]}" -eq 0 ]; then
        targets=("$PREFIX")
    fi

    # Separate existing regular files from directories/other
    local files=() dirs=() t
    for t in "${targets[@]}"; do
        if [ -f "$t" ] && [ ! -L "$t" ]; then
            files+=("$t")
        elif [ -d "$t" ]; then
            dirs+=("$t")
        elif [ -e "$t" ]; then
            # Symlink or special file, skip
            continue
        fi
    done

    # 1. Process explicit regular files directly
    if [ "${#files[@]}" -gt 0 ]; then
        grep -IlZ -E -e "$pattern" -- "${files[@]}" 2>/dev/null \
            | while IFS= read -r -d '' f; do
                sed -i -E "s@$pattern@$esc@g" "$f" 2>/dev/null || true
            done
    fi

    # 2. Process directories recursively
    if [ "${#dirs[@]}" -gt 0 ]; then
        grep -rIlZ -E -e "$pattern" -- "${dirs[@]}" 2>/dev/null \
            | while IFS= read -r -d '' f; do
                sed -i -E "s@$pattern@$esc@g" "$f" 2>/dev/null || true
            done
    fi
}


load_conf() {
    [ -f "$PKG_ETC/repo.conf" ] && . "$PKG_ETC/repo.conf"
    : "${PKG_REPOS:=https://packages.termux.dev/apt/termux-main}"
    : "${PKG_CHANNEL:=stable}"
    : "${PKG_COMPONENT:=main}"
    : "${PKG_ARCH:=aarch64}"
    # data.tar paths are ./data/data/com.<id>/files/usr/... -> 6 components.
    # deb_files strips by component count, not by a hardcoded prefix string.
    : "${PKG_DEB_STRIP:=6}"
}
