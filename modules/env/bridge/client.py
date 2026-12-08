"""
client.py - Lightweight IPC client sending command envelopes to the Android System Gateway.
"""
import json
import os
import urllib.request
import urllib.error
from typing import Dict, Any, Optional


def resolve_gateway_url() -> str:
    if "AGY_GATEWAY_URL" in os.environ:
        return os.environ["AGY_GATEWAY_URL"]

    candidates = []
    home = os.environ.get("HOME")
    if home:
        candidates.append(os.path.join(home, "logs", "gateway.port"))

    try:
        from ..context import path_resolver
        app_root = path_resolver.load_paths().get("app_root")
        if app_root:
            candidates.append(os.path.join(app_root, "logs", "gateway.port"))
    except Exception:
        pass

    candidates.extend([
        "/data/user/0/com.agy.dev/files/logs/gateway.port",
        "/data/user/0/com.agy/files/logs/gateway.port"
    ])

    for pfile in candidates:
        if os.path.isfile(pfile):
            try:
                with open(pfile, "r") as f:
                    p = f.read().strip()
                    if p.isdigit():
                        return f"http://127.0.0.1:{p}/gateway"
            except Exception:
                pass

    is_dev = (
        os.environ.get("DEV_MODE") == "1"
        or os.environ.get("AGY_APPLICATION_ID") == "com.agy.dev"
        or "com.agy.dev" in (os.environ.get("HOME") or "")
    )
    return "http://127.0.0.1:45161/gateway" if is_dev else "http://127.0.0.1:45160/gateway"


def resolve_gateway_token() -> str:
    env_tok = os.environ.get("AGY_GATEWAY_TOKEN", "").strip()
    if env_tok:
        return env_tok

    candidates = []
    home = os.environ.get("HOME")
    if home:
        candidates.append(os.path.join(home, ".config", "agy", "gateway.token"))

    try:
        from ..context import path_resolver
        app_root = path_resolver.load_paths().get("app_root")
        if app_root:
            candidates.append(os.path.join(app_root, ".config", "agy", "gateway.token"))
    except Exception:
        pass

    candidates.extend([
        "/data/user/0/com.agy.dev/files/.config/agy/gateway.token",
        "/data/user/0/com.agy/files/.config/agy/gateway.token",
    ])

    for tfile in candidates:
        try:
            if os.path.isfile(tfile):
                with open(tfile, "r", encoding="utf-8") as f:
                    tok = f.read().strip()
                    if tok:
                        return tok
        except OSError:
            pass
    return ""


DEFAULT_GATEWAY_URL = resolve_gateway_url()


def _post_json(
    url: str,
    data: bytes,
    timeout: float = 1.0,
    headers: Optional[Dict[str, str]] = None,
) -> Dict[str, Any]:
    req_headers = {"Content-Type": "application/json"}
    if headers:
        req_headers.update(headers)
    req = urllib.request.Request(url, data=data, headers=req_headers)
    # Never route localhost System Gateway IPC through an HTTP proxy.
    opener = urllib.request.build_opener(urllib.request.ProxyHandler({}))
    with opener.open(req, timeout=timeout) as resp:
        return json.loads(resp.read().decode("utf-8"))


def send_command(
    command: str,
    payload: Dict[str, Any] = None,
    gateway_url: str = None,
    timeout: float = 1.0,
    auth_token: Optional[str] = None,
) -> Dict[str, Any]:
    url = gateway_url or resolve_gateway_url()
    packet = {
        "command": command,
        "payload": payload or {}
    }
    data = json.dumps(packet).encode("utf-8")
    tok = auth_token if auth_token is not None else resolve_gateway_token()
    headers = {"X-Agy-Gateway-Token": tok} if tok else {}

    try:
        return _post_json(url, data, timeout=timeout, headers=headers)
    except (urllib.error.URLError, OSError) as e:
        # If default url was used, try the alternate port (45160 <-> 45161)
        if gateway_url is None:
            alt_url = "http://127.0.0.1:45160/gateway" if ":45161/" in url else "http://127.0.0.1:45161/gateway"
            try:
                return _post_json(alt_url, data, timeout=timeout, headers=headers)
            except Exception:
                pass
        return {"ok": False, "fallback": True, "error": str(e), "packet": packet}
