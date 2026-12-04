/*
 * libagy_sandbox.c - Bionic LD_PRELOAD guard & Termux-compat exec shim for Android.
 *
 * Dual role:
 * 1. Always-on Bionic sub-exec compatibility: rewrites legacy Termux hardcoded
 *    paths (/data/data/com.termux/files/usr, /bin/sh, /bin/bash) in execve* AND
 *    posix_spawn* so GNU tools (e.g. tar -> gzip) work under com.agy.
 * 2. Tier-1 sandbox policy enforcement (when AGY_SANDBOX_ACTIVE=1):
 *    - Blocks reads/writes to sensitive app directories (~/.gemini, ~/.config,
 *      runtime/, ~/.ssh, ~/.gnupg, sandbox audit log).
 *    - Restricts filesystem writes/mutations to workspace roots & sandbox tmp.
 *    - Blocks privilege-escalation binaries (rish, am, pm, su, sudo, termux-am).
 *    - Enforces loopback-only networking when AGY_SANDBOX_NETWORK=0.
 */
#define _GNU_SOURCE
#include <arpa/inet.h>
#include <dlfcn.h>
#include <errno.h>
#include <fcntl.h>
#include <limits.h>
#include <netinet/in.h>
#include <pthread.h>
#include <pwd.h>
#undef getpwnam
#undef getpwuid
#undef getpwuid_r
#undef getpwnam_r
#if defined(__has_include) && __has_include(<spawn.h>)
#include <spawn.h>
#else
typedef void *posix_spawn_file_actions_t;
typedef void *posix_spawnattr_t;
#endif
#include <stdarg.h>
#include <stdbool.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/socket.h>
#include <sys/stat.h>
#include <sys/syscall.h>
#include <sys/types.h>
#include <time.h>
#include <unistd.h>

extern char **environ;

static __thread int g_in_hook = 0;
static __thread int g_in_init = 0;
/* 0 = uninitialized, 1 = initializing, 2 = ready */
static int g_init_state = 0;

/* Real libc function pointers */
static int (*real_open)(const char *, int, ...) = NULL;
static int (*real_open64)(const char *, int, ...) = NULL;
static int (*real_openat)(int, const char *, int, ...) = NULL;
static int (*real_openat64)(int, const char *, int, ...) = NULL;
static int (*real_creat)(const char *, mode_t) = NULL;
static int (*real_creat64)(const char *, mode_t) = NULL;
static FILE *(*real_fopen)(const char *, const char *) = NULL;
static FILE *(*real_fopen64)(const char *, const char *) = NULL;
static int (*real_unlink)(const char *) = NULL;
static int (*real_unlinkat)(int, const char *, int) = NULL;
static int (*real_rmdir)(const char *) = NULL;
static int (*real_mkdir)(const char *, mode_t) = NULL;
static int (*real_mkdirat)(int, const char *, mode_t) = NULL;
static int (*real_rename)(const char *, const char *) = NULL;
static int (*real_renameat)(int, const char *, int, const char *) = NULL;
static int (*real_renameat2)(int, const char *, int, const char *, unsigned int) = NULL;
static int (*real_chmod)(const char *, mode_t) = NULL;
static int (*real_fchmodat)(int, const char *, mode_t, int) = NULL;
static int (*real_chown)(const char *, uid_t, gid_t) = NULL;
static int (*real_lchown)(const char *, uid_t, gid_t) = NULL;
static int (*real_fchownat)(int, const char *, uid_t, gid_t, int) = NULL;
static int (*real_symlink)(const char *, const char *) = NULL;
static int (*real_symlinkat)(const char *, int, const char *) = NULL;
static int (*real_link)(const char *, const char *) = NULL;
static int (*real_linkat)(int, const char *, int, const char *, int) = NULL;
static int (*real_truncate)(const char *, off_t) = NULL;
static int (*real_truncate64)(const char *, off64_t) = NULL;
static int (*real_execve)(const char *, char *const[], char *const[]) = NULL;
static int (*real_execv)(const char *, char *const[]) = NULL;
static int (*real_execvp)(const char *, char *const[]) = NULL;
static int (*real_execvpe)(const char *, char *const[], char *const[]) = NULL;
static int (*real_posix_spawn)(pid_t *, const char *,
                               const posix_spawn_file_actions_t *,
                               const posix_spawnattr_t *,
                               char *const[], char *const[]) = NULL;
static int (*real_posix_spawnp)(pid_t *, const char *,
                                const posix_spawn_file_actions_t *,
                                const posix_spawnattr_t *,
                                char *const[], char *const[]) = NULL;
static int (*real_connect)(int, const struct sockaddr *, socklen_t) = NULL;
static ssize_t (*real_sendto)(int, const void *, size_t, int,
                              const struct sockaddr *, socklen_t) = NULL;
static int (*real_bind)(int, const struct sockaddr *, socklen_t) = NULL;
static int (*real_stat)(const char *, struct stat *) = NULL;
static int (*real_lstat)(const char *, struct stat *) = NULL;
static int (*real_fstatat)(int, const char *, struct stat *, int) = NULL;
static int (*real_access)(const char *, int) = NULL;
static int (*real_faccessat)(int, const char *, int, int) = NULL;
static int (*real_chdir)(const char *) = NULL;
static struct passwd *(*real_getpwuid)(uid_t) = NULL;
static int (*real_getpwuid_r)(uid_t, struct passwd *, char *, size_t, struct passwd **) = NULL;
static struct passwd *(*real_getpwnam)(const char *) = NULL;
static int (*real_getpwnam_r)(const char *, struct passwd *, char *, size_t, struct passwd **) = NULL;

static pthread_once_t g_init_once = PTHREAD_ONCE_INIT;

static void init_syms_impl(void) {
    __atomic_store_n(&g_init_state, 1, __ATOMIC_RELAXED);
    real_open = dlsym(RTLD_NEXT, "open");
    real_open64 = dlsym(RTLD_NEXT, "open64");
    real_openat = dlsym(RTLD_NEXT, "openat");
    real_openat64 = dlsym(RTLD_NEXT, "openat64");
    real_creat = dlsym(RTLD_NEXT, "creat");
    real_creat64 = dlsym(RTLD_NEXT, "creat64");
    real_fopen = dlsym(RTLD_NEXT, "fopen");
    real_fopen64 = dlsym(RTLD_NEXT, "fopen64");
    real_unlink = dlsym(RTLD_NEXT, "unlink");
    real_unlinkat = dlsym(RTLD_NEXT, "unlinkat");
    real_rmdir = dlsym(RTLD_NEXT, "rmdir");
    real_mkdir = dlsym(RTLD_NEXT, "mkdir");
    real_mkdirat = dlsym(RTLD_NEXT, "mkdirat");
    real_rename = dlsym(RTLD_NEXT, "rename");
    real_renameat = dlsym(RTLD_NEXT, "renameat");
    real_renameat2 = dlsym(RTLD_NEXT, "renameat2");
    real_chmod = dlsym(RTLD_NEXT, "chmod");
    real_fchmodat = dlsym(RTLD_NEXT, "fchmodat");
    real_chown = dlsym(RTLD_NEXT, "chown");
    real_lchown = dlsym(RTLD_NEXT, "lchown");
    real_fchownat = dlsym(RTLD_NEXT, "fchownat");
    real_symlink = dlsym(RTLD_NEXT, "symlink");
    real_symlinkat = dlsym(RTLD_NEXT, "symlinkat");
    real_link = dlsym(RTLD_NEXT, "link");
    real_linkat = dlsym(RTLD_NEXT, "linkat");
    real_truncate = dlsym(RTLD_NEXT, "truncate");
    real_truncate64 = dlsym(RTLD_NEXT, "truncate64");
    real_execve = dlsym(RTLD_NEXT, "execve");
    real_execv = dlsym(RTLD_NEXT, "execv");
    real_execvp = dlsym(RTLD_NEXT, "execvp");
    real_execvpe = dlsym(RTLD_NEXT, "execvpe");
    real_posix_spawn = dlsym(RTLD_NEXT, "posix_spawn");
    real_posix_spawnp = dlsym(RTLD_NEXT, "posix_spawnp");
    real_connect = dlsym(RTLD_NEXT, "connect");
    real_sendto = dlsym(RTLD_NEXT, "sendto");
    real_bind = dlsym(RTLD_NEXT, "bind");
    real_stat = dlsym(RTLD_NEXT, "stat");
    real_lstat = dlsym(RTLD_NEXT, "lstat");
    real_fstatat = dlsym(RTLD_NEXT, "fstatat");
    real_access = dlsym(RTLD_NEXT, "access");
    real_faccessat = dlsym(RTLD_NEXT, "faccessat");
    real_chdir = dlsym(RTLD_NEXT, "chdir");
    real_getpwuid = dlsym(RTLD_NEXT, "getpwuid");
    real_getpwuid_r = dlsym(RTLD_NEXT, "getpwuid_r");
    real_getpwnam = dlsym(RTLD_NEXT, "getpwnam");
    real_getpwnam_r = dlsym(RTLD_NEXT, "getpwnam_r");
    __atomic_store_n(&g_init_state, 2, __ATOMIC_RELEASE);
}

static inline bool is_syms_ready(void) {
    return __atomic_load_n(&g_init_state, __ATOMIC_ACQUIRE) == 2;
}

static inline void ensure_init(void) {
    if (__builtin_expect(is_syms_ready() || g_in_init, 1)) {
        return;
    }
    g_in_init = 1;
    pthread_once(&g_init_once, init_syms_impl);
    g_in_init = 0;
}

__attribute__((constructor))
static void agy_sandbox_ctor(void) {
    ensure_init();
}

static bool is_sandbox_active(void) {
    const char *v = getenv("AGY_SANDBOX_ACTIVE");
    if (!v || strcmp(v, "1") != 0) return false;
    const char *bypass = getenv("AGY_SANDBOX_BYPASS");
    if (bypass && strcmp(bypass, "1") == 0) return false;
    return true;
}

static const char *get_prefix(void) {
    const char *p = getenv("PREFIX");
    if (p && p[0] == '/') return p;
    p = getenv("TERMUX__PREFIX");
    if (p && p[0] == '/') return p;
    return "/data/user/0/com.agy/files/usr";
}

static const char *get_home(char *buf, size_t sz) {
    const char *h = getenv("AGY_SANDBOX_HOME");
    if (h && h[0] == '/') return h;
    h = getenv("HOME");
    if (h && h[0] == '/') return h;
    const char *pref = get_prefix();
    snprintf(buf, sz, "%s", pref);
    char *slash = strrchr(buf, '/');
    if (slash && slash != buf) *slash = '\0';
    return buf;
}

static void json_escape(const char *src, char *dst, size_t dst_sz) {
    size_t j = 0;
    if (!src) src = "";
    for (size_t i = 0; src[i] != '\0' && j + 4 < dst_sz; i++) {
        unsigned char c = (unsigned char)src[i];
        if (c == '"' || c == '\\') {
            dst[j++] = '\\';
            dst[j++] = (char)c;
        } else if (c == '\n') {
            dst[j++] = '\\';
            dst[j++] = 'n';
        } else if (c == '\r') {
            dst[j++] = '\\';
            dst[j++] = 'r';
        } else if (c < 32) {
            dst[j++] = ' ';
        } else {
            dst[j++] = (char)c;
        }
    }
    dst[j] = '\0';
}

static void audit_log(const char *op, const char *target, const char *reason) {
    if (!real_openat) return;
    char home_buf[PATH_MAX];
    char log_path[PATH_MAX];
    const char *env_log = getenv("AGY_SANDBOX_LOG");
    if (env_log && env_log[0] == '/') {
        snprintf(log_path, sizeof(log_path), "%s", env_log);
    } else {
        const char *home = get_home(home_buf, sizeof(home_buf));
        snprintf(log_path, sizeof(log_path), "%s/logs/sandbox.jsonl", home);
    }

    int fd = real_openat(AT_FDCWD, log_path, O_WRONLY | O_CREAT | O_APPEND | O_CLOEXEC, 0600);
    if (fd < 0) return;

    char esc_op[64], esc_target[512], esc_reason[256];
    json_escape(op, esc_op, sizeof(esc_op));
    json_escape(target, esc_target, sizeof(esc_target));
    json_escape(reason, esc_reason, sizeof(esc_reason));

    const char *tier = getenv("AGY_SANDBOX_TIER");
    if (!tier || !tier[0]) tier = "1";
    const char *src = getenv("AGY_SANDBOX_SOURCE");
    if (!src || !src[0]) src = "terminal";

    char line[1024];
    long long ts_ms = (long long)time(NULL) * 1000LL;
    int len = snprintf(
        line, sizeof(line),
        "{\"ts\":%lld,\"pid\":%d,\"tier\":\"%s\",\"source\":\"%s\",\"action\":\"blocked\",\"op\":\"%s\",\"target\":\"%s\",\"reason\":\"%s\"}\n",
        ts_ms, (int)getpid(), tier, src, esc_op, esc_target, esc_reason);
    if (len > 0) {
        if ((size_t)len >= sizeof(line)) len = (int)(sizeof(line) - 1);
        ssize_t ignored = write(fd, line, (size_t)len);
        (void)ignored;
    }
    close(fd);
}

static bool has_prefix_Boundary(const char *path, const char *prefix) {
    size_t plen = strlen(prefix);
    while (plen > 1 && prefix[plen - 1] == '/') plen--;
    if (plen == 0) return false;
    if (strncmp(path, prefix, plen) != 0) return false;
    return path[plen] == '\0' || path[plen] == '/';
}

static void normalize_lexical(const char *in, char *out, size_t out_sz) {
    const char *parts[256];
    size_t lens[256];
    int n = 0;

    const char *p = in;
    while (*p) {
        while (*p == '/') p++;
        if (!*p) break;
        const char *start = p;
        while (*p && *p != '/') p++;
        size_t len = (size_t)(p - start);
        if (len == 1 && start[0] == '.') {
            continue;
        }
        if (len == 2 && start[0] == '.' && start[1] == '.') {
            if (n > 0) n--;
            continue;
        }
        if (n < 256) {
            parts[n] = start;
            lens[n] = len;
            n++;
        }
    }

    size_t pos = 0;
    if (n == 0) {
        if (out_sz >= 2) {
            out[0] = '/';
            out[1] = '\0';
        }
        return;
    }

    for (int i = 0; i < n; i++) {
        if (pos + 1 + lens[i] >= out_sz) break;
        out[pos++] = '/';
        memcpy(out + pos, parts[i], lens[i]);
        pos += lens[i];
    }
    out[pos] = '\0';

    /* Normalize /sdcard -> /storage/emulated/0 so Android aliases match rules */
    if (has_prefix_Boundary(out, "/sdcard")) {
        char tmp[PATH_MAX];
        snprintf(tmp, sizeof(tmp), "/storage/emulated/0%s", out + 7);
        snprintf(out, out_sz, "%s", tmp);
    }
}

static bool resolve_path(int dirfd, const char *path, char *out, size_t out_sz) {
    if (!path || !path[0]) return false;
    char raw[PATH_MAX];
    if (path[0] == '/') {
        snprintf(raw, sizeof(raw), "%s", path);
    } else if (dirfd == AT_FDCWD) {
        char cwd[PATH_MAX];
        if (!getcwd(cwd, sizeof(cwd))) return false;
        snprintf(raw, sizeof(raw), "%s/%s", cwd, path);
    } else {
        char fd_link[64];
        char dir_path[PATH_MAX];
        snprintf(fd_link, sizeof(fd_link), "/proc/self/fd/%d", dirfd);
        ssize_t n = readlink(fd_link, dir_path, sizeof(dir_path) - 1);
        if (n <= 0) return false;
        dir_path[n] = '\0';
        snprintf(raw, sizeof(raw), "%s/%s", dir_path, path);
    }
    normalize_lexical(raw, out, out_sz);
    return true;
}

static bool list_contains_path(const char *colon_list, const char *norm_path) {
    if (!colon_list || !colon_list[0]) return false;
    char copy[4096];
    snprintf(copy, sizeof(copy), "%s", colon_list);
    char *saveptr = NULL;
    for (char *tok = strtok_r(copy, ":", &saveptr); tok; tok = strtok_r(NULL, ":", &saveptr)) {
        if (!tok[0]) continue;
        char norm_tok[PATH_MAX];
        normalize_lexical(tok, norm_tok, sizeof(norm_tok));
        if (has_prefix_Boundary(norm_path, norm_tok)) return true;
    }
    return false;
}

static bool is_device_allow(const char *p) {
    return strcmp(p, "/dev/null") == 0 ||
           strcmp(p, "/dev/zero") == 0 ||
           strcmp(p, "/dev/urandom") == 0 ||
           strcmp(p, "/dev/random") == 0 ||
           strcmp(p, "/dev/tty") == 0 ||
           strcmp(p, "/dev/ptmx") == 0 ||
           strcmp(p, "/dev/stdin") == 0 ||
           strcmp(p, "/dev/stdout") == 0 ||
           strcmp(p, "/dev/stderr") == 0 ||
           strcmp(p, "/dev/ashmem") == 0 ||
           has_prefix_Boundary(p, "/dev/pts") ||
           has_prefix_Boundary(p, "/proc/self/fd");
}

static bool check_path_allowed(int dirfd, const char *raw_path, bool is_write, const char *op) {
    if (!is_sandbox_active()) return true;
    if (!raw_path || !raw_path[0]) return true;

    char norm[PATH_MAX];
    if (!resolve_path(dirfd, raw_path, norm, sizeof(norm))) {
        if (is_write) {
            audit_log(op, raw_path, "unresolvable_write_path");
            errno = EACCES;
            return false;
        }
        return true;
    }

    if (is_device_allow(norm)) return true;

    char home_buf[PATH_MAX];
    char home_norm[PATH_MAX];
    const char *home_raw = get_home(home_buf, sizeof(home_buf));
    normalize_lexical(home_raw, home_norm, sizeof(home_norm));

    const char *pref_raw = get_prefix();
    char pref_norm[PATH_MAX];
    normalize_lexical(pref_raw, pref_norm, sizeof(pref_norm));

    /* Allow persistent_terminals tracking dir even though it sits under .gemini */
    const char *persist_dir = getenv("AGY_SANDBOX_PERSISTENT_DIR");
    if (persist_dir && persist_dir[0]) {
        char persist_norm[PATH_MAX];
        normalize_lexical(persist_dir, persist_norm, sizeof(persist_norm));
        if (has_prefix_Boundary(norm, persist_norm)) return true;
    }

    /* Secret paths: block both read and write unless explicitly granted */
    const char *secret_subs[] = { ".gemini", ".config", "runtime", ".ssh", ".gnupg", ".termux_authinfo", "etc/ssh", "logs/sandbox.jsonl" };
    char check_buf[PATH_MAX];
    for (size_t i = 0; i < sizeof(secret_subs) / sizeof(secret_subs[0]); i++) {
        snprintf(check_buf, sizeof(check_buf), "%s/%s", home_norm, secret_subs[i]);
        if (has_prefix_Boundary(norm, check_buf)) {
            if (is_write && list_contains_path(getenv("AGY_SANDBOX_RW_PATHS"), norm)) {
                return true;
            }
            audit_log(op, norm, "secret_path_protected");
            errno = EACCES;
            return false;
        }
    }

    const char *extra_deny = getenv("AGY_SANDBOX_DENY_PATHS");
    if (list_contains_path(extra_deny, norm)) {
        audit_log(op, norm, "explicit_deny_rule");
        errno = EACCES;
        return false;
    }

    if (!is_write) return true;

    /* Exact allow for interactive bash history file */
    snprintf(check_buf, sizeof(check_buf), "%s/.bash_history", home_norm);
    if (strcmp(norm, check_buf) == 0) return true;

    /* Writes allowed in active workspace roots, sandbox tmp, or explicit RW grants */
    if (list_contains_path(getenv("AGY_SANDBOX_WORKSPACE"), norm)) return true;
    if (list_contains_path(getenv("AGY_SANDBOX_TMP"), norm)) return true;
    if (list_contains_path(getenv("AGY_SANDBOX_RW_PATHS"), norm)) return true;

    /* Block pkg database mutation inside sandbox */
    snprintf(check_buf, sizeof(check_buf), "%s/var/lib/pkg", pref_norm);
    if (has_prefix_Boundary(norm, check_buf)) {
        audit_log(op, norm, "pkg_db_write_blocked");
        errno = EACCES;
        return false;
    }

    audit_log(op, norm, "write_outside_workspace");
    errno = EACCES;
    return false;
}

static bool is_write_flags(int flags) {
    int acc = flags & O_ACCMODE;
    if (acc == O_WRONLY || acc == O_RDWR) return true;
    if (flags & (O_CREAT | O_TRUNC | O_APPEND)) return true;
    return false;
}

static bool is_write_fopen_mode(const char *mode) {
    if (!mode) return false;
    return strchr(mode, 'w') != NULL ||
           strchr(mode, 'a') != NULL ||
           strchr(mode, '+') != NULL;
}

static const char *basename_ptr(const char *p) {
    if (!p) return "";
    const char *s = strrchr(p, '/');
    return s ? s + 1 : p;
}

static bool is_blocked_priv_exec(const char *path) {
    if (!is_sandbox_active() || !path) return false;
    const char *base = basename_ptr(path);
    if (strcmp(base, "rish") == 0 ||
        strcmp(base, "su") == 0 ||
        strcmp(base, "sudo") == 0 ||
        strcmp(base, "termux-am") == 0) {
        return true;
    }
    if (strcmp(path, "/system/bin/am") == 0 ||
        strcmp(path, "/system/bin/pm") == 0 ||
        strcmp(base, "am") == 0 ||
        strcmp(base, "pm") == 0) {
        return true;
    }
    return false;
}

static bool translate_termux_path(const char *in, char *out, size_t out_sz) {
    if (!in || !in[0]) return false;
    const char *prefix = get_prefix();
    char home_buf[PATH_MAX];
    const char *home = get_home(home_buf, sizeof(home_buf));

    static const char *const legacy_usr[] = {
        "/data/data/com.termux/files/usr",
        "/data/user/0/com.termux/files/usr"
    };
    for (size_t i = 0; i < 2; i++) {
        size_t l = strlen(legacy_usr[i]);
        if (strncmp(in, legacy_usr[i], l) == 0 && (in[l] == '/' || in[l] == '\0')) {
            snprintf(out, out_sz, "%s%s", prefix, in + l);
            return true;
        }
    }

    static const char *const legacy_home[] = {
        "/data/data/com.termux/files/home",
        "/data/user/0/com.termux/files/home"
    };
    for (size_t i = 0; i < 2; i++) {
        size_t l = strlen(legacy_home[i]);
        if (strncmp(in, legacy_home[i], l) == 0 && (in[l] == '/' || in[l] == '\0')) {
            snprintf(out, out_sz, "%s%s", home, in + l);
            return true;
        }
    }
    return false;
}

static bool rewrite_exec_path(const char *in, char *out, size_t out_sz) {
    if (!in || !in[0]) return false;
    const char *prefix = get_prefix();

    if (translate_termux_path(in, out, out_sz)) {
        return true;
    }

    int (*acc_fn)(const char *, int) = real_access ? real_access : access;
    if (strcmp(in, "/bin/bash") == 0 || strcmp(in, "/usr/bin/bash") == 0) {
        snprintf(out, out_sz, "%s/bin/bash", prefix);
        if (acc_fn(out, X_OK) == 0) return true;
        snprintf(out, out_sz, "/system/bin/sh");
        return true;
    }
    if (strcmp(in, "/bin/sh") == 0 || strcmp(in, "/usr/bin/sh") == 0) {
        snprintf(out, out_sz, "%s/bin/sh", prefix);
        if (acc_fn(out, X_OK) == 0) return true;
        snprintf(out, out_sz, "/system/bin/sh");
        return true;
    }
    if (strcmp(in, "/usr/bin/env") == 0 || strcmp(in, "/bin/env") == 0) {
        snprintf(out, out_sz, "%s/bin/env", prefix);
        if (acc_fn(out, X_OK) == 0) return true;
    }
    return false;
}

static bool check_net_allowed(int sockfd, const struct sockaddr *addr, socklen_t addrlen, const char *op) {
    if (!is_sandbox_active()) return true;
    const char *net = getenv("AGY_SANDBOX_NETWORK");
    if (!net || strcmp(net, "0") != 0) return true;
    if (!addr || addrlen < sizeof(sa_family_t)) return true;

    sa_family_t fam = addr->sa_family;
    if (fam == AF_UNIX || fam == AF_NETLINK || fam == AF_UNSPEC) return true;

    if (fam == AF_INET && addrlen >= sizeof(struct sockaddr_in)) {
        const struct sockaddr_in *sin = (const struct sockaddr_in *)addr;
        uint32_t ip = ntohl(sin->sin_addr.s_addr);
        if ((ip >> 24) == 127 || (strcmp(op, "bind") == 0 && ip == 0)) {
            return true;
        }
        char ipbuf[INET_ADDRSTRLEN];
        inet_ntop(AF_INET, &sin->sin_addr, ipbuf, sizeof(ipbuf));
        char msg[96];
        snprintf(msg, sizeof(msg), "%s:%u", ipbuf, (unsigned)ntohs(sin->sin_port));
        audit_log(op, msg, "network_blocked");
        errno = EACCES;
        return false;
    }

    if (fam == AF_INET6 && addrlen >= sizeof(struct sockaddr_in6)) {
        const struct sockaddr_in6 *sin6 = (const struct sockaddr_in6 *)addr;
        static const uint8_t loop6[16] = {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1};
        static const uint8_t any6[16] = {0};
        if (memcmp(sin6->sin6_addr.s6_addr, loop6, 16) == 0) return true;
        if (strcmp(op, "bind") == 0 && memcmp(sin6->sin6_addr.s6_addr, any6, 16) == 0) return true;
        /* IPv4-mapped IPv6 ::ffff:127.x.x.x */
        if (IN6_IS_ADDR_V4MAPPED(&sin6->sin6_addr) && sin6->sin6_addr.s6_addr[12] == 127) {
            return true;
        }
        char ipbuf[INET6_ADDRSTRLEN];
        inet_ntop(AF_INET6, &sin6->sin6_addr, ipbuf, sizeof(ipbuf));
        char msg[128];
        snprintf(msg, sizeof(msg), "[%s]:%u", ipbuf, (unsigned)ntohs(sin6->sin6_port));
        audit_log(op, msg, "network_blocked");
        errno = EACCES;
        return false;
    }

    (void)sockfd;
    return true;
}

/* ---- File Hooks ---- */

static const char *rewrite_net_ro_path(const char *pathname, bool is_write, char *out, size_t out_sz) {
    if (is_write || !pathname || pathname[0] != '/') {
        return pathname;
    }
    char home_buf[PATH_MAX];
    const char *home = get_home(home_buf, sizeof(home_buf));
    const char *prefix = get_prefix();
    int (*acc_fn)(const char *, int) = real_access ? real_access : access;

    if (strcmp(pathname, "/etc/resolv.conf") == 0 ||
        strcmp(pathname, "/system/etc/resolv.conf") == 0) {
        snprintf(out, out_sz, "%s/etc/resolv.conf", home);
        if (acc_fn(out, R_OK) == 0) return out;
        snprintf(out, out_sz, "%s/etc/resolv.conf", prefix);
        if (acc_fn(out, R_OK) == 0) return out;
        return pathname;
    }
    if (strcmp(pathname, "/etc/hosts") == 0 ||
        strcmp(pathname, "/system/etc/hosts") == 0) {
        snprintf(out, out_sz, "%s/etc/hosts", home);
        if (acc_fn(out, R_OK) == 0) return out;
        snprintf(out, out_sz, "%s/etc/hosts", prefix);
        if (acc_fn(out, R_OK) == 0) return out;
        return pathname;
    }
    if (strcmp(pathname, "/etc/ssl/certs/ca-certificates.crt") == 0 ||
        strcmp(pathname, "/etc/ssl/cert.pem") == 0) {
        snprintf(out, out_sz, "%s/etc/tls/cert.pem", home);
        if (acc_fn(out, R_OK) == 0) return out;
        snprintf(out, out_sz, "%s/etc/tls/cert.pem", prefix);
        if (acc_fn(out, R_OK) == 0) return out;
        return pathname;
    }
    return pathname;
}

static bool prepare_fs_path(
        int dirfd, const char *raw_path, bool is_write, const char *op,
        char *trans_buf, size_t trans_sz,
        char *ro_buf, size_t ro_sz,
        const char **out_eff) {
    const char *canon = raw_path;
    if (raw_path && translate_termux_path(raw_path, trans_buf, trans_sz)) {
        canon = trans_buf;
    }
    if (!check_path_allowed(dirfd, canon, is_write, op)) {
        return false;
    }
    const char *ro = rewrite_net_ro_path(canon, is_write, ro_buf, ro_sz);
    *out_eff = ro;
    return true;
}

int open(const char *pathname, int flags, ...) {
    mode_t mode = 0;
    if (flags & O_CREAT) {
        va_list ap;
        va_start(ap, flags);
        mode = (mode_t)va_arg(ap, int);
        va_end(ap);
    }
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_openat, AT_FDCWD, pathname, flags, mode);
    }
    bool wr = is_write_flags(flags);
    char tbuf[PATH_MAX], rwbuf[PATH_MAX];
    const char *eff = pathname;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = prepare_fs_path(AT_FDCWD, pathname, wr, "open", tbuf, sizeof(tbuf), rwbuf, sizeof(rwbuf), &eff);
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_open) {
        return (int)syscall(SYS_openat, AT_FDCWD, eff, flags, mode);
    }
    return (flags & O_CREAT) ? real_open(eff, flags, mode) : real_open(eff, flags);
}

int open64(const char *pathname, int flags, ...) {
    mode_t mode = 0;
    if (flags & O_CREAT) {
        va_list ap;
        va_start(ap, flags);
        mode = (mode_t)va_arg(ap, int);
        va_end(ap);
    }
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_openat, AT_FDCWD, pathname, flags, mode);
    }
    bool wr = is_write_flags(flags);
    char tbuf[PATH_MAX], rwbuf[PATH_MAX];
    const char *eff = pathname;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = prepare_fs_path(AT_FDCWD, pathname, wr, "open64", tbuf, sizeof(tbuf), rwbuf, sizeof(rwbuf), &eff);
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_open64) {
        return (int)syscall(SYS_openat, AT_FDCWD, eff, flags, mode);
    }
    return (flags & O_CREAT) ? real_open64(eff, flags, mode) : real_open64(eff, flags);
}

int openat(int dirfd, const char *pathname, int flags, ...) {
    mode_t mode = 0;
    if (flags & O_CREAT) {
        va_list ap;
        va_start(ap, flags);
        mode = (mode_t)va_arg(ap, int);
        va_end(ap);
    }
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_openat, dirfd, pathname, flags, mode);
    }
    bool wr = is_write_flags(flags);
    char tbuf[PATH_MAX], rwbuf[PATH_MAX];
    const char *eff = pathname;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = prepare_fs_path(dirfd, pathname, wr, "openat", tbuf, sizeof(tbuf), rwbuf, sizeof(rwbuf), &eff);
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_openat) {
        return (int)syscall(SYS_openat, dirfd, eff, flags, mode);
    }
    return (flags & O_CREAT) ? real_openat(dirfd, eff, flags, mode) : real_openat(dirfd, eff, flags);
}

int openat64(int dirfd, const char *pathname, int flags, ...) {
    mode_t mode = 0;
    if (flags & O_CREAT) {
        va_list ap;
        va_start(ap, flags);
        mode = (mode_t)va_arg(ap, int);
        va_end(ap);
    }
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_openat, dirfd, pathname, flags, mode);
    }
    bool wr = is_write_flags(flags);
    char tbuf[PATH_MAX], rwbuf[PATH_MAX];
    const char *eff = pathname;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = prepare_fs_path(dirfd, pathname, wr, "openat64", tbuf, sizeof(tbuf), rwbuf, sizeof(rwbuf), &eff);
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_openat64) {
        return (int)syscall(SYS_openat, dirfd, eff, flags, mode);
    }
    return (flags & O_CREAT) ? real_openat64(dirfd, eff, flags, mode) : real_openat64(dirfd, eff, flags);
}

int creat(const char *pathname, mode_t mode) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_openat, AT_FDCWD, pathname, O_CREAT | O_WRONLY | O_TRUNC, mode);
    }
    char tbuf[PATH_MAX], rwbuf[PATH_MAX];
    const char *eff = pathname;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = prepare_fs_path(AT_FDCWD, pathname, true, "creat", tbuf, sizeof(tbuf), rwbuf, sizeof(rwbuf), &eff);
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_creat) return (int)syscall(SYS_openat, AT_FDCWD, eff, O_CREAT | O_WRONLY | O_TRUNC, mode);
    return real_creat(eff, mode);
}

int creat64(const char *pathname, mode_t mode) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_openat, AT_FDCWD, pathname, O_CREAT | O_WRONLY | O_TRUNC, mode);
    }
    char tbuf[PATH_MAX], rwbuf[PATH_MAX];
    const char *eff = pathname;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = prepare_fs_path(AT_FDCWD, pathname, true, "creat64", tbuf, sizeof(tbuf), rwbuf, sizeof(rwbuf), &eff);
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_creat64) return (int)syscall(SYS_openat, AT_FDCWD, eff, O_CREAT | O_WRONLY | O_TRUNC, mode);
    return real_creat64(eff, mode);
}

FILE *fopen(const char *pathname, const char *mode) {
    ensure_init();
    bool wr = is_write_fopen_mode(mode);
    char tbuf[PATH_MAX], rwbuf[PATH_MAX];
    const char *eff = pathname;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = prepare_fs_path(AT_FDCWD, pathname, wr, "fopen", tbuf, sizeof(tbuf), rwbuf, sizeof(rwbuf), &eff);
        g_in_hook = 0;
        if (!ok) return NULL;
    }
    if (!real_fopen) {
        errno = ENOSYS;
        return NULL;
    }
    return real_fopen(eff, mode);
}

FILE *fopen64(const char *pathname, const char *mode) {
    ensure_init();
    bool wr = is_write_fopen_mode(mode);
    char tbuf[PATH_MAX], rwbuf[PATH_MAX];
    const char *eff = pathname;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = prepare_fs_path(AT_FDCWD, pathname, wr, "fopen64", tbuf, sizeof(tbuf), rwbuf, sizeof(rwbuf), &eff);
        g_in_hook = 0;
        if (!ok) return NULL;
    }
    if (!real_fopen64) {
        errno = ENOSYS;
        return NULL;
    }
    return real_fopen64(eff, mode);
}

int unlink(const char *pathname) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_unlinkat, AT_FDCWD, pathname, 0);
    }
    char tbuf[PATH_MAX], rwbuf[PATH_MAX];
    const char *eff = pathname;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = prepare_fs_path(AT_FDCWD, pathname, true, "unlink", tbuf, sizeof(tbuf), rwbuf, sizeof(rwbuf), &eff);
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_unlink) return (int)syscall(SYS_unlinkat, AT_FDCWD, eff, 0);
    return real_unlink(eff);
}

int unlinkat(int dirfd, const char *pathname, int flags) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_unlinkat, dirfd, pathname, flags);
    }
    char tbuf[PATH_MAX], rwbuf[PATH_MAX];
    const char *eff = pathname;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = prepare_fs_path(dirfd, pathname, true, "unlinkat", tbuf, sizeof(tbuf), rwbuf, sizeof(rwbuf), &eff);
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_unlinkat) return (int)syscall(SYS_unlinkat, dirfd, eff, flags);
    return real_unlinkat(dirfd, eff, flags);
}

int stat(const char *pathname, struct stat *statbuf) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_newfstatat, AT_FDCWD, pathname, statbuf, 0);
    }
    char tbuf[PATH_MAX], rwbuf[PATH_MAX];
    const char *eff = pathname;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = prepare_fs_path(AT_FDCWD, pathname, false, "stat", tbuf, sizeof(tbuf), rwbuf, sizeof(rwbuf), &eff);
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_stat) return (int)syscall(SYS_newfstatat, AT_FDCWD, eff, statbuf, 0);
    return real_stat(eff, statbuf);
}

int lstat(const char *pathname, struct stat *statbuf) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_newfstatat, AT_FDCWD, pathname, statbuf, AT_SYMLINK_NOFOLLOW);
    }
    char tbuf[PATH_MAX], rwbuf[PATH_MAX];
    const char *eff = pathname;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = prepare_fs_path(AT_FDCWD, pathname, false, "lstat", tbuf, sizeof(tbuf), rwbuf, sizeof(rwbuf), &eff);
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_lstat) return (int)syscall(SYS_newfstatat, AT_FDCWD, eff, statbuf, AT_SYMLINK_NOFOLLOW);
    return real_lstat(eff, statbuf);
}

int fstatat(int dirfd, const char *pathname, struct stat *statbuf, int flags) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_newfstatat, dirfd, pathname, statbuf, flags);
    }
    char tbuf[PATH_MAX], rwbuf[PATH_MAX];
    const char *eff = pathname;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = prepare_fs_path(dirfd, pathname, false, "fstatat", tbuf, sizeof(tbuf), rwbuf, sizeof(rwbuf), &eff);
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_fstatat) return (int)syscall(SYS_newfstatat, dirfd, eff, statbuf, flags);
    return real_fstatat(dirfd, eff, statbuf, flags);
}

int access(const char *pathname, int mode) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_faccessat, AT_FDCWD, pathname, mode);
    }
    bool wr = (mode & W_OK) != 0;
    char tbuf[PATH_MAX], rwbuf[PATH_MAX];
    const char *eff = pathname;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = prepare_fs_path(AT_FDCWD, pathname, wr, "access", tbuf, sizeof(tbuf), rwbuf, sizeof(rwbuf), &eff);
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_access) return (int)syscall(SYS_faccessat, AT_FDCWD, eff, mode);
    return real_access(eff, mode);
}

int faccessat(int dirfd, const char *pathname, int mode, int flags) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
#ifdef SYS_faccessat2
        if (flags != 0) return (int)syscall(SYS_faccessat2, dirfd, pathname, mode, flags);
#endif
        return (int)syscall(SYS_faccessat, dirfd, pathname, mode);
    }
    bool wr = (mode & W_OK) != 0;
    char tbuf[PATH_MAX], rwbuf[PATH_MAX];
    const char *eff = pathname;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = prepare_fs_path(dirfd, pathname, wr, "faccessat", tbuf, sizeof(tbuf), rwbuf, sizeof(rwbuf), &eff);
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_faccessat) {
#ifdef SYS_faccessat2
        if (flags != 0) return (int)syscall(SYS_faccessat2, dirfd, eff, mode, flags);
#endif
        return (int)syscall(SYS_faccessat, dirfd, eff, mode);
    }
    return real_faccessat(dirfd, eff, mode, flags);
}

int chdir(const char *path) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_chdir, path);
    }
    char tbuf[PATH_MAX];
    const char *eff = path;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        if (path && translate_termux_path(path, tbuf, sizeof(tbuf))) {
            eff = tbuf;
        }
        g_in_hook = 0;
    }
    if (!real_chdir) return (int)syscall(SYS_chdir, eff);
    return real_chdir(eff);
}

int rmdir(const char *pathname) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_unlinkat, AT_FDCWD, pathname, AT_REMOVEDIR);
    }
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = check_path_allowed(AT_FDCWD, pathname, true, "rmdir");
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_rmdir) return (int)syscall(SYS_unlinkat, AT_FDCWD, pathname, AT_REMOVEDIR);
    return real_rmdir(pathname);
}

int mkdir(const char *pathname, mode_t mode) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_mkdirat, AT_FDCWD, pathname, mode);
    }
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = check_path_allowed(AT_FDCWD, pathname, true, "mkdir");
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_mkdir) return (int)syscall(SYS_mkdirat, AT_FDCWD, pathname, mode);
    return real_mkdir(pathname, mode);
}

int mkdirat(int dirfd, const char *pathname, mode_t mode) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_mkdirat, dirfd, pathname, mode);
    }
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = check_path_allowed(dirfd, pathname, true, "mkdirat");
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_mkdirat) return (int)syscall(SYS_mkdirat, dirfd, pathname, mode);
    return real_mkdirat(dirfd, pathname, mode);
}

int rename(const char *oldpath, const char *newpath) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_renameat2, AT_FDCWD, oldpath, AT_FDCWD, newpath, 0);
    }
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = check_path_allowed(AT_FDCWD, oldpath, true, "rename") &&
                  check_path_allowed(AT_FDCWD, newpath, true, "rename");
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_rename) return (int)syscall(SYS_renameat2, AT_FDCWD, oldpath, AT_FDCWD, newpath, 0);
    return real_rename(oldpath, newpath);
}

int renameat(int olddirfd, const char *oldpath, int newdirfd, const char *newpath) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_renameat2, olddirfd, oldpath, newdirfd, newpath, 0);
    }
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = check_path_allowed(olddirfd, oldpath, true, "renameat") &&
                  check_path_allowed(newdirfd, newpath, true, "renameat");
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_renameat) return (int)syscall(SYS_renameat2, olddirfd, oldpath, newdirfd, newpath, 0);
    return real_renameat(olddirfd, oldpath, newdirfd, newpath);
}

int renameat2(int olddirfd, const char *oldpath, int newdirfd, const char *newpath, unsigned int flags) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_renameat2, olddirfd, oldpath, newdirfd, newpath, flags);
    }
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = check_path_allowed(olddirfd, oldpath, true, "renameat2") &&
                  check_path_allowed(newdirfd, newpath, true, "renameat2");
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_renameat2) return (int)syscall(SYS_renameat2, olddirfd, oldpath, newdirfd, newpath, flags);
    return real_renameat2(olddirfd, oldpath, newdirfd, newpath, flags);
}

int chmod(const char *pathname, mode_t mode) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_fchmodat, AT_FDCWD, pathname, mode);
    }
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = check_path_allowed(AT_FDCWD, pathname, true, "chmod");
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_chmod) return (int)syscall(SYS_fchmodat, AT_FDCWD, pathname, mode);
    return real_chmod(pathname, mode);
}

int fchmodat(int dirfd, const char *pathname, mode_t mode, int flags) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_fchmodat, dirfd, pathname, mode);
    }
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = check_path_allowed(dirfd, pathname, true, "fchmodat");
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_fchmodat) return (int)syscall(SYS_fchmodat, dirfd, pathname, mode);
    return real_fchmodat(dirfd, pathname, mode, flags);
}

int chown(const char *pathname, uid_t owner, gid_t group) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_fchownat, AT_FDCWD, pathname, owner, group, 0);
    }
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = check_path_allowed(AT_FDCWD, pathname, true, "chown");
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_chown) return (int)syscall(SYS_fchownat, AT_FDCWD, pathname, owner, group, 0);
    return real_chown(pathname, owner, group);
}

int lchown(const char *pathname, uid_t owner, gid_t group) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_fchownat, AT_FDCWD, pathname, owner, group, AT_SYMLINK_NOFOLLOW);
    }
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = check_path_allowed(AT_FDCWD, pathname, true, "lchown");
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_lchown) return (int)syscall(SYS_fchownat, AT_FDCWD, pathname, owner, group, AT_SYMLINK_NOFOLLOW);
    return real_lchown(pathname, owner, group);
}

int fchownat(int dirfd, const char *pathname, uid_t owner, gid_t group, int flags) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_fchownat, dirfd, pathname, owner, group, flags);
    }
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = check_path_allowed(dirfd, pathname, true, "fchownat");
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_fchownat) return (int)syscall(SYS_fchownat, dirfd, pathname, owner, group, flags);
    return real_fchownat(dirfd, pathname, owner, group, flags);
}

int symlink(const char *target, const char *linkpath) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_symlinkat, target, AT_FDCWD, linkpath);
    }
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = check_path_allowed(AT_FDCWD, linkpath, true, "symlink");
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_symlink) return (int)syscall(SYS_symlinkat, target, AT_FDCWD, linkpath);
    return real_symlink(target, linkpath);
}

int symlinkat(const char *target, int newdirfd, const char *linkpath) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_symlinkat, target, newdirfd, linkpath);
    }
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = check_path_allowed(newdirfd, linkpath, true, "symlinkat");
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_symlinkat) return (int)syscall(SYS_symlinkat, target, newdirfd, linkpath);
    return real_symlinkat(target, newdirfd, linkpath);
}

int link(const char *oldpath, const char *newpath) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_linkat, AT_FDCWD, oldpath, AT_FDCWD, newpath, 0);
    }
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = check_path_allowed(AT_FDCWD, oldpath, false, "link") &&
                  check_path_allowed(AT_FDCWD, newpath, true, "link");
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_link) return (int)syscall(SYS_linkat, AT_FDCWD, oldpath, AT_FDCWD, newpath, 0);
    return real_link(oldpath, newpath);
}

int linkat(int olddirfd, const char *oldpath, int newdirfd, const char *newpath, int flags) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_linkat, olddirfd, oldpath, newdirfd, newpath, flags);
    }
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = check_path_allowed(olddirfd, oldpath, false, "linkat") &&
                  check_path_allowed(newdirfd, newpath, true, "linkat");
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_linkat) return (int)syscall(SYS_linkat, olddirfd, oldpath, newdirfd, newpath, flags);
    return real_linkat(olddirfd, oldpath, newdirfd, newpath, flags);
}

int truncate(const char *pathname, off_t length) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_truncate, pathname, length);
    }
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = check_path_allowed(AT_FDCWD, pathname, true, "truncate");
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_truncate) return (int)syscall(SYS_truncate, pathname, length);
    return real_truncate(pathname, length);
}

int truncate64(const char *pathname, off64_t length) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_truncate, pathname, length);
    }
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = check_path_allowed(AT_FDCWD, pathname, true, "truncate64");
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_truncate64) return (int)syscall(SYS_truncate, pathname, length);
    return real_truncate64(pathname, length);
}

/* ---- Exec & Spawn Hooks ---- */

static char *const *build_sandbox_envp(char *const envp[], char ***heap_out) {
    *heap_out = NULL;
    if (!is_sandbox_active() || !envp) return envp;

    static const char *const keep_keys[] = {
        "AGY_SANDBOX_ACTIVE=",
        "AGY_SANDBOX_TIER=",
        "AGY_SANDBOX_SOURCE=",
        "AGY_SANDBOX_HOME=",
        "AGY_SANDBOX_WORKSPACE=",
        "AGY_SANDBOX_TMP=",
        "AGY_SANDBOX_RW_PATHS=",
        "AGY_SANDBOX_DENY_PATHS=",
        "AGY_SANDBOX_PERSISTENT_DIR=",
        "AGY_SANDBOX_NETWORK=",
        "AGY_SANDBOX_LOG=",
        "LD_PRELOAD=",
        "PREFIX=",
    };
    const size_t n_keep = sizeof(keep_keys) / sizeof(keep_keys[0]);

    size_t count = 0;
    while (envp[count]) count++;

    char **out = (char **)calloc(count + n_keep + 1, sizeof(char *));
    if (!out) return envp;

    size_t out_i = 0;
    for (size_t i = 0; i < count; i++) {
        bool drop = false;
        for (size_t k = 0; k < n_keep; k++) {
            if (strncmp(envp[i], keep_keys[k], strlen(keep_keys[k])) == 0) {
                /* Preserve child's PREFIX/LD_PRELOAD only if it does not strip libagy_sandbox.so */
                if (strcmp(keep_keys[k], "LD_PRELOAD=") == 0 &&
                    strstr(envp[i], "libagy_sandbox.so") != NULL) {
                    drop = false;
                } else {
                    drop = true;
                }
                break;
            }
        }
        if (!drop) out[out_i++] = envp[i];
    }

    for (size_t k = 0; k < n_keep; k++) {
        size_t klen = strlen(keep_keys[k]);
        /* Strip trailing '=' for getenv */
        char key_name[64];
        snprintf(key_name, sizeof(key_name), "%.*s", (int)(klen - 1), keep_keys[k]);
        const char *val = getenv(key_name);
        if (!val || !val[0]) continue;
        bool already = false;
        for (size_t j = 0; j < out_i; j++) {
            if (strncmp(out[j], keep_keys[k], klen) == 0) {
                already = true;
                break;
            }
        }
        if (!already) {
            size_t entry_len = klen + strlen(val) + 1;
            char *entry = (char *)malloc(entry_len);
            if (entry) {
                snprintf(entry, entry_len, "%s%s", keep_keys[k], val);
                out[out_i++] = entry;
            }
        }
    }
    out[out_i] = NULL;
    *heap_out = out;
    return out;
}

static void free_sandbox_envp(char *const orig_envp[], char **heap_envp) {
    if (!heap_envp) return;
    for (size_t i = 0; heap_envp[i]; i++) {
        bool is_orig = false;
        if (orig_envp) {
            for (size_t j = 0; orig_envp[j]; j++) {
                if (heap_envp[i] == orig_envp[j]) {
                    is_orig = true;
                    break;
                }
            }
        }
        if (!is_orig) free(heap_envp[i]);
    }
    free(heap_envp);
}

static bool pre_exec_guard(const char *op, const char *pathname, char *rewritten, size_t rewritten_sz, const char **effective) {
    if (rewrite_exec_path(pathname, rewritten, rewritten_sz)) {
        *effective = rewritten;
    } else {
        *effective = pathname;
    }
    if (is_blocked_priv_exec(*effective)) {
        audit_log(op, *effective, "privilege_escalation_blocked");
        fprintf(stderr, "[AGY-SANDBOX BLOCKED] %s is disabled inside sandbox. Re-run with BypassSandbox or user approval to elevate.\n", *effective);
        errno = EACCES;
        return false;
    }
    return true;
}

int execve(const char *pathname, char *const argv[], char *const envp[]) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_execve, pathname, argv, envp);
    }
    char rewritten[PATH_MAX];
    const char *eff = pathname;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = pre_exec_guard("execve", pathname, rewritten, sizeof(rewritten), &eff);
        g_in_hook = 0;
        if (!ok) return -1;
    }
    char **heap_env = NULL;
    char *const *eff_env = build_sandbox_envp(envp, &heap_env);
    int rc = real_execve ? real_execve(eff, argv, eff_env) : (int)syscall(SYS_execve, eff, argv, eff_env);
    int saved = errno;
    free_sandbox_envp(envp, heap_env);
    errno = saved;
    return rc;
}

int execv(const char *pathname, char *const argv[]) {
    ensure_init();
    char rewritten[PATH_MAX];
    const char *eff = pathname;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = pre_exec_guard("execv", pathname, rewritten, sizeof(rewritten), &eff);
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_execv) {
        errno = ENOSYS;
        return -1;
    }
    return real_execv(eff, argv);
}

int execvp(const char *file, char *const argv[]) {
    ensure_init();
    char rewritten[PATH_MAX];
    const char *eff = file;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = pre_exec_guard("execvp", file, rewritten, sizeof(rewritten), &eff);
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_execvp) {
        errno = ENOSYS;
        return -1;
    }
    return real_execvp(eff, argv);
}

int execvpe(const char *file, char *const argv[], char *const envp[]) {
    ensure_init();
    char rewritten[PATH_MAX];
    const char *eff = file;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = pre_exec_guard("execvpe", file, rewritten, sizeof(rewritten), &eff);
        g_in_hook = 0;
        if (!ok) return -1;
    }
    char **heap_env = NULL;
    char *const *eff_env = build_sandbox_envp(envp, &heap_env);
    int rc = -1;
    if (real_execvpe) {
        rc = real_execvpe(eff, argv, eff_env);
    } else {
        errno = ENOSYS;
    }
    int saved = errno;
    free_sandbox_envp(envp, heap_env);
    errno = saved;
    return rc;
}

int posix_spawn(pid_t *pid, const char *path,
                const posix_spawn_file_actions_t *file_actions,
                const posix_spawnattr_t *attrp,
                char *const argv[], char *const envp[]) {
    ensure_init();
    char rewritten[PATH_MAX];
    const char *eff = path;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = pre_exec_guard("posix_spawn", path, rewritten, sizeof(rewritten), &eff);
        g_in_hook = 0;
        if (!ok) return EACCES;
    }
    char **heap_env = NULL;
    char *const *eff_env = build_sandbox_envp(envp, &heap_env);
    int rc = real_posix_spawn ? real_posix_spawn(pid, eff, file_actions, attrp, argv, eff_env) : ENOSYS;
    free_sandbox_envp(envp, heap_env);
    return rc;
}

int posix_spawnp(pid_t *pid, const char *file,
                 const posix_spawn_file_actions_t *file_actions,
                 const posix_spawnattr_t *attrp,
                 char *const argv[], char *const envp[]) {
    ensure_init();
    char rewritten[PATH_MAX];
    const char *eff = file;
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = pre_exec_guard("posix_spawnp", file, rewritten, sizeof(rewritten), &eff);
        g_in_hook = 0;
        if (!ok) return EACCES;
    }
    char **heap_env = NULL;
    char *const *eff_env = build_sandbox_envp(envp, &heap_env);
    int rc = real_posix_spawnp ? real_posix_spawnp(pid, eff, file_actions, attrp, argv, eff_env) : ENOSYS;
    free_sandbox_envp(envp, heap_env);
    return rc;
}

/* ---- Network Hooks ---- */

int connect(int sockfd, const struct sockaddr *addr, socklen_t addrlen) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_connect, sockfd, addr, addrlen);
    }
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = check_net_allowed(sockfd, addr, addrlen, "connect");
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_connect) return (int)syscall(SYS_connect, sockfd, addr, addrlen);
    return real_connect(sockfd, addr, addrlen);
}

ssize_t sendto(int sockfd, const void *buf, size_t len, int flags,
               const struct sockaddr *dest_addr, socklen_t addrlen) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (ssize_t)syscall(SYS_sendto, sockfd, buf, len, flags, dest_addr, addrlen);
    }
    if (dest_addr && !g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = check_net_allowed(sockfd, dest_addr, addrlen, "sendto");
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_sendto) return (ssize_t)syscall(SYS_sendto, sockfd, buf, len, flags, dest_addr, addrlen);
    return real_sendto(sockfd, buf, len, flags, dest_addr, addrlen);
}

int bind(int sockfd, const struct sockaddr *addr, socklen_t addrlen) {
    if (__builtin_expect(!is_syms_ready(), 0)) {
        return (int)syscall(SYS_bind, sockfd, addr, addrlen);
    }
    if (!g_in_hook && !g_in_init) {
        g_in_hook = 1;
        bool ok = check_net_allowed(sockfd, addr, addrlen, "bind");
        g_in_hook = 0;
        if (!ok) return -1;
    }
    if (!real_bind) return (int)syscall(SYS_bind, sockfd, addr, addrlen);
    return real_bind(sockfd, addr, addrlen);
}

/* ---- Passwd Lookup Overrides (Android/Termux Home & Shell Normalization) ---- */

static pthread_mutex_t g_pw_lock = PTHREAD_MUTEX_INITIALIZER;
static char g_pw_home[PATH_MAX] = "";
static char g_pw_shell[PATH_MAX] = "";

static void patch_passwd_struct(struct passwd *pw) {
    if (!pw || pw->pw_uid != getuid()) return;
    pthread_mutex_lock(&g_pw_lock);
    char home_buf[PATH_MAX];
    const char *home = get_home(home_buf, sizeof(home_buf));
    const char *prefix = get_prefix();
    if (home && home[0] == '/') {
        snprintf(g_pw_home, sizeof(g_pw_home), "%s", home);
        pw->pw_dir = g_pw_home;
    }
    char sh_cand[PATH_MAX];
    int (*acc_fn)(const char *, int) = real_access ? real_access : access;
    snprintf(sh_cand, sizeof(sh_cand), "%s/bin/bash", prefix);
    if (acc_fn(sh_cand, X_OK) == 0) {
        snprintf(g_pw_shell, sizeof(g_pw_shell), "%s", sh_cand);
        pw->pw_shell = g_pw_shell;
    } else if (acc_fn("/system/bin/sh", X_OK) == 0) {
        snprintf(g_pw_shell, sizeof(g_pw_shell), "/system/bin/sh");
        pw->pw_shell = g_pw_shell;
    }
    pthread_mutex_unlock(&g_pw_lock);
}

struct passwd *getpwuid(uid_t uid) {
    ensure_init();
    struct passwd *pw = real_getpwuid ? real_getpwuid(uid) : NULL;
    patch_passwd_struct(pw);
    return pw;
}

int getpwuid_r(uid_t uid, struct passwd *pwd, char *buf, size_t buflen, struct passwd **result) {
    ensure_init();
    if (!real_getpwuid_r) return ENOSYS;
    int rc = real_getpwuid_r(uid, pwd, buf, buflen, result);
    if (rc == 0 && result && *result) {
        patch_passwd_struct(*result);
    }
    return rc;
}

struct passwd *getpwnam(const char *name) {
    ensure_init();
    struct passwd *pw = real_getpwnam ? real_getpwnam(name) : NULL;
    patch_passwd_struct(pw);
    return pw;
}

int getpwnam_r(const char *name, struct passwd *pwd, char *buf, size_t buflen, struct passwd **result) {
    ensure_init();
    if (!real_getpwnam_r) return ENOSYS;
    int rc = real_getpwnam_r(name, pwd, buf, buflen, result);
    if (rc == 0 && result && *result) {
        patch_passwd_struct(*result);
    }
    return rc;
}
