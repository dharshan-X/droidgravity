#!/usr/bin/env python3
"""
agy_system.py - Unified CLI controller communicating with the Android System Gateway.
"""
import sys
import os
import argparse
import json

# Ensure modules/env is in sys.path
SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
MODULES_ENV_DIR = os.path.dirname(SCRIPT_DIR)
if MODULES_ENV_DIR not in sys.path:
    sys.path.insert(0, MODULES_ENV_DIR)

try:
    from bridge import client, commands
except ImportError:
    import bridge.client as client
    import bridge.commands as commands


def cmd_notify(args):
    if args.action == "cancel":
        res = client.send_command("notify", {"action": "cancel", "tag": args.tag, "id": args.id})
    else:
        payload = {
            "action": "post",
            "title": args.title,
            "message": args.message or "",
            "tag": args.tag,
            "channel": args.channel
        }
        if args.progress is not None:
            payload["progress"] = args.progress
        if args.ongoing:
            payload["ongoing"] = True
        res = client.send_command("notify", payload)
    
    if args.json:
        print(json.dumps(res, indent=2))
    elif res.get("ok"):
        print(f"[OK] Notification {args.action}ed (tag={args.tag})")
    else:
        print(f"[ERROR] Notification failed: {res.get('error', 'unknown error')}", file=sys.stderr)
        sys.exit(1)


def cmd_open(args):
    res = client.send_command("open_url", {"url": args.url})
    if args.json:
        print(json.dumps(res, indent=2))
    elif res.get("ok"):
        print(f"[OK] Opened URL: {args.url}")
    else:
        print(f"[ERROR] Failed to open URL: {res.get('error')}", file=sys.stderr)
        sys.exit(1)


def cmd_wakelock(args):
    action = "acquire" if args.state == "on" else "release"
    res = client.send_command("wakelock", {"action": action, "tag": args.tag})
    if args.json:
        print(json.dumps(res, indent=2))
    elif res.get("ok"):
        print(f"[OK] Wakelock {action}d (tag={args.tag})")
    else:
        print(f"[ERROR] Wakelock error: {res.get('error')}", file=sys.stderr)
        sys.exit(1)


def cmd_info(args):
    res = client.send_command("system_info")
    if args.json or not res.get("ok"):
        print(json.dumps(res, indent=2))
    else:
        print("=== Android System Info ===")
        print(f"  Battery:      {res.get('battery', '?')}% {'(Charging)' if res.get('charging') else ''}")
        print(f"  Network:      {res.get('network', 'unknown')}")
        details = res.get("network_details") or {}
        if details:
            print(f"  Validated:    {details.get('validated')} (PrivateDNS={details.get('private_dns_active')})")
            if details.get("dns_servers"):
                print(f"  DNS Servers:  {', '.join(details['dns_servers'])}")
            if details.get("http_proxy"):
                print(f"  HTTP Proxy:   {details['http_proxy']}")
        print(f"  Storage Free: {res.get('storage_free_mb', '?')} MB")
        print(f"  Memory Free:  {res.get('memory_free_mb', '?')} MB")


def cmd_net(args):
    out = {"gateway": client.send_command("network_status", {"refresh": bool(getattr(args, "refresh", False))})}
    if getattr(args, "check", False):
        sys.path.insert(0, os.path.join(MODULES_ENV_DIR, "diagnostics"))
        import network_check
        out["local_check"] = network_check.run_network_check(live_dns=getattr(args, "live", False))
    if args.json:
        print(json.dumps(out, indent=2))
    else:
        gw = out["gateway"]
        print("=== Android Network Status ===")
        if gw.get("ok"):
            print(f"  Transport:    {gw.get('transport', '?')} (validated={gw.get('validated')}, metered={gw.get('metered')})")
            print(f"  Private DNS:  {gw.get('private_dns_active')} ({gw.get('private_dns_server') or 'auto/off'})")
            print(f"  DNS Servers:  {', '.join(gw.get('dns_servers', []))}")
            print(f"  HTTP Proxy:   {gw.get('http_proxy') or 'direct'}")
            print(f"  NO_PROXY:     {gw.get('no_proxy', '')}")
            print(f"  User CAs:     {gw.get('user_ca_count', 0)}")
        else:
            print(f"  Gateway:      offline ({gw.get('error', 'unreachable')})")
        if "local_check" in out:
            lc = out["local_check"]
            print(f"  Local Check:  ok={lc.get('ok')} resolv_aligned={lc.get('resolv_aligned')} ca_certs={lc.get('ca_bundle', {}).get('cert_count', 0)}")
            if "system_dns_lookup" in lc:
                print(f"  DNS Lookup:   {lc['system_dns_lookup']}")


def cmd_clipboard(args):
    if args.action == "set":
        text = args.text or sys.stdin.read()
        res = client.send_command("clipboard", {"action": "set", "text": text})
        if args.json:
            print(json.dumps(res, indent=2))
        elif res.get("ok"):
            print(f"[OK] Copied {len(text)} characters to clipboard.")
        else:
            print(f"[ERROR] Clipboard set failed: {res.get('error', 'unknown error')}", file=sys.stderr)
            sys.exit(1)
    else:
        res = client.send_command("clipboard", {"action": "get"})
        if args.json:
            print(json.dumps(res, indent=2))
        elif res.get("ok"):
            print(res.get("text", ""))
        else:
            print(f"[ERROR] Clipboard get failed: {res.get('error', 'unknown error')}", file=sys.stderr)
            sys.exit(1)


def cmd_ssh(args):
    action = args.action
    if action == "status":
        res = commands.ssh_status()
    elif action in ("start", "stop", "restart", "enable", "disable"):
        res = commands.ssh_control(action)
    elif action == "port":
        if not args.value:
            print("[ERROR] port value required", file=sys.stderr)
            sys.exit(1)
        res = commands.ssh_config(port=int(args.value))
    elif action == "bind":
        if not args.value:
            print("[ERROR] bind scope required (all|local)", file=sys.stderr)
            sys.exit(1)
        res = commands.ssh_config(bind=args.value)
    elif action == "add-key":
        key = args.value or sys.stdin.read().strip()
        res = commands.ssh_add_key(key)
    elif action == "set-password":
        pw = args.value if args.value is not None else sys.stdin.readline().rstrip("\r\n")
        res = commands.ssh_set_password(pw)
    else:
        res = {"ok": False, "error": f"Unknown ssh action: {action}"}

    if args.json:
        print(json.dumps(res, indent=2))
    elif res.get("ok"):
        state = "running" if res.get("running") else "stopped"
        print(f"=== Android SSH Host ({state}) ===")
        print(f"  Enabled:       {res.get('enabled')}")
        print(f"  Listen:        {res.get('bind', 'all')}:{res.get('port', 8022)}")
        print(f"  User:          {res.get('user', '?')}")
        if res.get("ips"):
            print(f"  LAN IP(s):     {', '.join(res['ips'])}")
        for c in res.get("connect_commands") or []:
            print(f"  LAN Connect:   {c}")
        if res.get("adb_command"):
            print(f"  ADB Connect:   {res['adb_command']}")
        if res.get("initial_password"):
            print(f"  Initial Pass:  {res['initial_password']}")
        if res.get("message"):
            print(f"  Note:          {res['message']}")
    else:
        print(f"[ERROR] SSH command failed: {res.get('error', 'unknown error')}", file=sys.stderr)
        sys.exit(1)


def cmd_plus(args):
    sub = args.action
    if sub == "status":
        res = commands.shizuku_status(probe=getattr(args, "probe", False))
    elif sub == "logs":
        res = commands.shizuku_logs()
    elif sub == "permission":
        res = commands.shizuku_permission(getattr(args, "target", None) or "request")
    elif sub == "exec":
        cmd_str = " ".join(args.rest).strip() if getattr(args, "rest", None) else ""
        res = commands.shizuku_exec(cmd_str, detached=getattr(args, "detached", False))
    elif sub == "call":
        domain = args.domain or ""
        act = args.op or ""
        kv = {}
        for item in getattr(args, "kv", None) or []:
            if "=" in item:
                k, v = item.split("=", 1)
                if v.lower() in ("true", "false"):
                    kv[k] = (v.lower() == "true")
                elif v.isdigit():
                    kv[k] = int(v)
                else:
                    kv[k] = v
        res = commands.plus_call(domain, act, **kv)
    else:
        res = {"ok": False, "error": f"Unknown plus action: {sub}"}

    if args.json:
        print(json.dumps(res, indent=2))
    elif res.get("ok"):
        if sub == "status":
            print(f"=== Shizuku+ Status ({res.get('serverFlavor', 'unknown')}) ===")
            print(f"  Binder Alive:  {res.get('binderAlive')} (transport={res.get('transport')})")
            print(f"  Granted:       {res.get('permissionGranted')}")
            print(f"  Enhanced API:  {res.get('enhancedApi')}")
            print(f"  UID / API:     {res.get('serverUid')} / v{res.get('serverApiVersion')}")
            print(f"  SELinux:       {res.get('seLinuxContext') or '-'}")
            print(f"  Rish Fallback: {res.get('rishAvailable')}")
        elif sub == "exec":
            if res.get("stdout"):
                print(res["stdout"])
        else:
            print(json.dumps(res, indent=2))
    else:
        print(f"[ERROR] plus {sub} failed: {res.get('error', 'unknown error')}", file=sys.stderr)
        sys.exit(1)


def main():
    parser = argparse.ArgumentParser(description="Antigravity System Gateway Controller")
    parser.add_argument("--json", action="store_true", help="Output raw JSON")
    subparsers = parser.add_subparsers(dest="command")

    # notify
    p_notify = subparsers.add_parser("notify")
    p_notify.add_argument("action", choices=["post", "cancel"], default="post", nargs="?")
    p_notify.add_argument("-t", "--title", default="Antigravity")
    p_notify.add_argument("-m", "--message")
    p_notify.add_argument("--tag", default="agy_task")
    p_notify.add_argument("--id", type=int, default=1001)
    p_notify.add_argument("--progress", type=int, help="0-100 progress value")
    p_notify.add_argument("--ongoing", action="store_true")
    p_notify.add_argument("--channel", default="agy_tasks")
    p_notify.set_defaults(func=cmd_notify)

    # open
    p_open = subparsers.add_parser("open")
    p_open.add_argument("url")
    p_open.set_defaults(func=cmd_open)

    # wakelock
    p_wake = subparsers.add_parser("wakelock")
    p_wake.add_argument("state", choices=["on", "off"])
    p_wake.add_argument("--tag", default="agy_cli")
    p_wake.set_defaults(func=cmd_wakelock)

    # info
    p_info = subparsers.add_parser("info")
    p_info.set_defaults(func=cmd_info)

    # net
    p_net = subparsers.add_parser("net")
    p_net.add_argument("--refresh", action="store_true", help="Force Android NetworkConfigWriter sync")
    p_net.add_argument("--check", action="store_true", help="Run local resolv.conf/CA/proxy verification")
    p_net.add_argument("--live", action="store_true", help="Probe live DNS with --check")
    p_net.set_defaults(func=cmd_net)

    # clipboard
    p_clip = subparsers.add_parser("clipboard")
    p_clip.add_argument("action", choices=["get", "set"])
    p_clip.add_argument("text", nargs="?", default="")
    p_clip.set_defaults(func=cmd_clipboard)

    # ssh
    p_ssh = subparsers.add_parser("ssh")
    p_ssh.add_argument(
        "action",
        choices=["status", "start", "stop", "restart", "enable", "disable", "port", "bind", "add-key", "set-password"],
        default="status",
        nargs="?",
    )
    p_ssh.add_argument("value", nargs="?", default=None)
    p_ssh.set_defaults(func=cmd_ssh)

    # plus (Shizuku+ API gateway interface)
    p_plus = subparsers.add_parser("plus", help="Shizuku+ status, exec, and Plus API gateway dispatch")
    p_plus.add_argument("action", choices=["status", "logs", "permission", "exec", "call"], default="status", nargs="?")
    p_plus.add_argument("domain", nargs="?", default=None, help="Domain command for 'call' (e.g. plus_pkg, plus_ai)")
    p_plus.add_argument("op", nargs="?", default=None, help="Operation/action for 'call'")
    p_plus.add_argument("--probe", action="store_true", help="Live-probe rish fallback in status")
    p_plus.add_argument("--detached", action="store_true", help="Run exec detached")
    p_plus.add_argument("--target", help="Target option for permission (request|open_manager)")
    p_plus.add_argument("--arg", dest="kv", action="append", help="key=value payload entry for 'call'")
    p_plus.add_argument("rest", nargs=argparse.REMAINDER)
    p_plus.set_defaults(func=cmd_plus)

    args = parser.parse_args()
    if hasattr(args, "func"):
        args.func(args)
    else:
        parser.print_help()


if __name__ == "__main__":
    main()
