import os
import json
from typing import Dict, Any

try:
    from . import path_resolver
except ImportError:
    import path_resolver

SPEC_DIR = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "spec")

def _load_proxy_exports(app_root: str) -> Dict[str, str]:
    out: Dict[str, str] = {}
    proxy_file = os.path.join(app_root, "etc", "proxy.env")
    if not os.path.isfile(proxy_file):
        return out
    try:
        with open(proxy_file, "r", encoding="utf-8", errors="replace") as f:
            for raw in f:
                line = raw.strip()
                if line.startswith("export ") and "=" in line:
                    k, v = line[7:].split("=", 1)
                    k, v = k.strip(), v.strip()
                    if len(v) >= 2 and ((v[0] == "'" and v[-1] == "'") or (v[0] == '"' and v[-1] == '"')):
                        v = v[1:-1]
                    if k:
                        out[k] = v
    except Exception:
        pass
    return out


def build_process_env(custom_spec_dir: str = None, extra_env: Dict[str, str] = None, app_id: str = None, role: str = "core") -> Dict[str, str]:
    spec_dir = custom_spec_dir or SPEC_DIR
    paths = path_resolver.load_paths(os.path.join(spec_dir, "paths.json"), app_id=app_id)
    
    with open(os.path.join(spec_dir, "env_vars.json"), "r", encoding="utf-8") as f:
        spec = json.load(f)

    env = dict(spec.get("static", {}))
    if role == "cli":
        env.update(spec.get("cli_overrides", {}))
    app_root = paths["app_root"]
    prefix = paths.get("prefix", os.path.join(app_root, "usr"))
    env["HOME"] = app_root
    env["PREFIX"] = prefix
    env["TERMUX__PREFIX"] = prefix
    env["TERMUX_APP__DATA_DIR"] = app_root
    env["TMPDIR"] = paths["cache"]
    env["GIT_CONFIG_NOSYSTEM"] = "1"
    pkg_id = app_id or path_resolver.get_application_id()
    env["AGY_APPLICATION_ID"] = pkg_id

    # CA bundle resolution (merged $HOME/etc/tls/cert.pem -> prefix -> runtime)
    ca_candidates = [
        os.path.join(app_root, "etc", "tls", "cert.pem"),
        os.path.join(prefix, "etc", "tls", "cert.pem"),
        os.path.join(paths["runtime"], "certs", "ca-certificates.crt"),
    ]
    for cand in ca_candidates:
        if os.path.isfile(cand) and os.path.getsize(cand) > 0:
            env["SSL_CERT_FILE"] = cand
            env["CURL_CA_BUNDLE"] = cand
            env["GIT_SSL_CAINFO"] = cand
            env["REQUESTS_CA_BUNDLE"] = cand
            env["PIP_CERT"] = cand
            break
    user_cas = os.path.join(app_root, "etc", "tls", "user-cas.pem")
    if os.path.isfile(user_cas) and os.path.getsize(user_cas) > 0:
        env["NODE_EXTRA_CA_CERTS"] = user_cas
    openssl_conf = os.path.join(prefix, "etc", "tls", "openssl.cnf")
    if os.path.isfile(openssl_conf):
        env["OPENSSL_CONF"] = openssl_conf

    env.update(_load_proxy_exports(app_root))

    # Build PATH
    path_entries = [p.format(**paths) for p in spec.get("path_order", [])]
    env["PATH"] = ":".join(path_entries)

    # Build LD_LIBRARY_PATH
    ld_entries = [p.format(**paths) for p in spec.get("ld_library_paths", []) if os.path.isdir(p.format(**paths))]
    if ld_entries:
        env["LD_LIBRARY_PATH"] = ":".join(ld_entries)

    if extra_env:
        env.update(extra_env)

    return env

