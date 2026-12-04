"""
network_check.py - DNS, CA bundle, proxy, and loopback diagnostics for DroidGravity.
"""
import json
import os
import socket
import struct
from typing import Any, Dict, List, Optional


def _parse_resolv(path: str) -> Dict[str, Any]:
    if not os.path.isfile(path):
        return {"path": path, "exists": False, "nameservers": [], "search": [], "options": []}
    nameservers: List[str] = []
    search: List[str] = []
    options: List[str] = []
    try:
        with open(path, "r", encoding="utf-8", errors="replace") as f:
            for raw in f:
                line = raw.strip()
                if not line or line.startswith("#") or line.startswith(";"):
                    continue
                parts = line.split()
                kw = parts[0].lower()
                if kw == "nameserver" and len(parts) >= 2:
                    nameservers.append(parts[1])
                elif kw in ("search", "domain") and len(parts) >= 2:
                    search.extend(parts[1:])
                elif kw == "options" and len(parts) >= 2:
                    options.extend(parts[1:])
    except Exception:
        pass
    return {
        "path": path,
        "exists": True,
        "nameservers": nameservers,
        "search": search,
        "options": options,
    }


def _inspect_ca_bundle(path: str) -> Dict[str, Any]:
    if not path or not os.path.isfile(path):
        return {"path": path, "exists": False, "cert_count": 0}
    count = 0
    try:
        with open(path, "r", encoding="utf-8", errors="replace") as f:
            for line in f:
                if "BEGIN CERTIFICATE" in line:
                    count += 1
    except Exception:
        pass
    return {"path": path, "exists": True, "cert_count": count}


def _udp_dns_query(server: str, host: str, timeout_sec: float = 2.0) -> Dict[str, Any]:
    family = socket.AF_INET6 if ":" in server else socket.AF_INET
    labels = b"".join(bytes([len(p)]) + p.encode("ascii") for p in host.strip(".").split(".") if p) + b"\x00"
    pkt = struct.pack("!HHHHHH", 0x4147, 0x0100, 1, 0, 0, 0) + labels + struct.pack("!HH", 1, 1)
    try:
        with socket.socket(family, socket.SOCK_DGRAM) as s:
            s.settimeout(timeout_sec)
            s.sendto(pkt, (server, 53))
            data, _ = s.recvfrom(1024)
        ancount = struct.unpack("!H", data[6:8])[0] if len(data) >= 12 else 0
        return {"ok": len(data) >= 12, "server": server, "answers": ancount}
    except Exception as e:
        return {"ok": False, "server": server, "error": str(e)}


def run_network_check(
    app_root: Optional[str] = None,
    probe_host: str = "api.github.com",
    probe_port: int = 443,
    timeout_sec: float = 3.0,
    live_dns: bool = False,
) -> Dict[str, Any]:
    explicit_root = app_root is not None
    if app_root is None:
        app_root = os.environ.get("HOME", "/data/user/0/com.agy/files")
    prefix = os.path.join(app_root, "usr") if explicit_root else os.environ.get("PREFIX", os.path.join(app_root, "usr"))
    runtime = os.path.join(app_root, "runtime")

    resolv_files = [
        _parse_resolv(os.path.join(app_root, "etc", "resolv.conf")),
        _parse_resolv(os.path.join(prefix, "etc", "resolv.conf")),
        _parse_resolv(os.path.join(runtime, "etc", "resolv.conf")),
    ]
    home_ns = resolv_files[0]["nameservers"]
    aligned = all(
        (not r["exists"]) or (r["nameservers"] == home_ns)
        for r in resolv_files[1:]
    ) if home_ns else False

    ca_bundle = _inspect_ca_bundle(os.path.join(app_root, "etc", "tls", "cert.pem"))
    if not ca_bundle["exists"]:
        ca_bundle = _inspect_ca_bundle(os.path.join(prefix, "etc", "tls", "cert.pem"))

    no_proxy = os.environ.get("NO_PROXY") or os.environ.get("no_proxy") or ""
    no_proxy_tokens = {t.strip() for t in no_proxy.split(",") if t.strip()}
    loopback_protected = {"127.0.0.1", "localhost"}.issubset(no_proxy_tokens)

    telemetry = {}
    net_json = os.path.join(app_root, "etc", "network.json")
    if os.path.isfile(net_json):
        try:
            with open(net_json, "r", encoding="utf-8") as f:
                telemetry = json.load(f)
        except Exception:
            pass

    res: Dict[str, Any] = {
        "ok": bool(resolv_files[0]["exists"] and home_ns and ca_bundle["cert_count"] > 0),
        "app_root": app_root,
        "resolv": resolv_files,
        "resolv_aligned": aligned,
        "ca_bundle": ca_bundle,
        "godebug": os.environ.get("GODEBUG", ""),
        "http_proxy": os.environ.get("HTTP_PROXY") or os.environ.get("http_proxy") or "",
        "https_proxy": os.environ.get("HTTPS_PROXY") or os.environ.get("https_proxy") or "",
        "no_proxy": no_proxy,
        "loopback_no_proxy_ok": loopback_protected,
        "telemetry": telemetry,
    }

    if live_dns:
        try:
            addrs = socket.getaddrinfo(probe_host, probe_port, type=socket.SOCK_STREAM)
            res["system_dns_lookup"] = {
                "ok": len(addrs) > 0,
                "host": probe_host,
                "addrs": [a[4][0] for a in addrs[:3]],
            }
        except Exception as e:
            res["system_dns_lookup"] = {"ok": False, "host": probe_host, "error": str(e)}
        if home_ns:
            res["raw_resolv_probe"] = _udp_dns_query(home_ns[0], probe_host, timeout_sec=timeout_sec)
        else:
            res["raw_resolv_probe"] = {"ok": False, "error": "no nameservers in HOME/etc/resolv.conf"}
        res["ok"] = res["ok"] and res["system_dns_lookup"]["ok"]

    return res
