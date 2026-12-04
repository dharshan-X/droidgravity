#!/usr/bin/env python3
"""
test_bridge.py - Unit tests for System Gateway client and command formatting.
"""
import unittest
import os
import sys

TESTS_DIR = os.path.dirname(os.path.abspath(__file__))
ENV_ROOT = os.path.dirname(TESTS_DIR)
sys.path.insert(0, os.path.join(ENV_ROOT, "bridge"))

import client
import commands

class TestBridge(unittest.TestCase):
    def test_01_command_fallback(self):
        # Sending command to offline gateway returns fallback dictionary without raising exception
        offline_url = "http://127.0.0.1:59998/gateway"
        res = client.send_command("notify", {"title": "Title", "progress": 50}, gateway_url=offline_url)
        self.assertIn("fallback", res)
        self.assertEqual(res["packet"]["command"], "notify")
        self.assertEqual(res["packet"]["payload"]["title"], "Title")
        self.assertEqual(res["packet"]["payload"]["progress"], 50)

    def test_02_open_url_format(self):
        offline_url = "http://127.0.0.1:59998/gateway"
        res = client.send_command("open_url", {"url": "https://antigravity.google/auth"}, gateway_url=offline_url)
        self.assertEqual(res["packet"]["command"], "open_url")
        self.assertEqual(res["packet"]["payload"]["url"], "https://antigravity.google/auth")

    def test_03_wakelock_format(self):
        offline_url = "http://127.0.0.1:59998/gateway"
        res = client.send_command("wakelock", {"action": "acquire", "tag": "build_apk"}, gateway_url=offline_url)
        self.assertEqual(res["packet"]["command"], "wakelock")
        self.assertEqual(res["packet"]["payload"]["action"], "acquire")

    def test_04_commands_type_hints(self):
        import typing
        hints = typing.get_type_hints(commands.notify)
        self.assertIn("title", hints)
        self.assertIn("return", hints)

    def test_05_commands_methods_callable(self):
        # All command methods should construct valid packets
        self.assertTrue(callable(commands.notify))
        self.assertTrue(callable(commands.cancel_notify))
        self.assertTrue(callable(commands.open_url))
        self.assertTrue(callable(commands.wakelock))
        self.assertTrue(callable(commands.clipboard_set))
        self.assertTrue(callable(commands.clipboard_get))
        self.assertTrue(callable(commands.system_info))
        self.assertTrue(callable(commands.network_status))
        self.assertTrue(callable(commands.ssh_status))
        self.assertTrue(callable(commands.ssh_control))
        self.assertTrue(callable(commands.ssh_config))
        self.assertTrue(callable(commands.ssh_add_key))
        self.assertTrue(callable(commands.ssh_set_password))
        self.assertTrue(callable(commands.ssh_remote_hosts))
        self.assertTrue(callable(commands.ssh_remote_ls))
        self.assertTrue(callable(commands.ssh_remote_sync))
        self.assertTrue(callable(commands.ssh_remote_push))

    def test_07_ssh_commands_fallback_packets(self):
        offline_url = "http://127.0.0.1:59998/gateway"
        res_st = client.send_command("ssh_status", {}, gateway_url=offline_url)
        self.assertIn("fallback", res_st)
        self.assertEqual(res_st["packet"]["command"], "ssh_status")

        res_cfg = client.send_command("ssh_config", {"port": 2222, "bind": "local"}, gateway_url=offline_url)
        self.assertEqual(res_cfg["packet"]["command"], "ssh_config")
        self.assertEqual(res_cfg["packet"]["payload"]["port"], 2222)
        self.assertEqual(res_cfg["packet"]["payload"]["bind"], "local")

        res_rem = client.send_command("ssh_remote_ls", {"host": "devbox", "path": "/tmp"}, gateway_url=offline_url)
        self.assertEqual(res_rem["packet"]["command"], "ssh_remote_ls")
        self.assertEqual(res_rem["packet"]["payload"]["host"], "devbox")
        self.assertEqual(res_rem["packet"]["payload"]["path"], "/tmp")

    def test_06_loopback_client_bypasses_http_proxy(self):
        from http.server import BaseHTTPRequestHandler, HTTPServer
        import threading

        class Handler(BaseHTTPRequestHandler):
            def do_POST(self):
                length = int(self.headers.get("Content-Length", "0"))
                _ = self.rfile.read(length)
                body = b'{"ok":true,"transport":"wifi"}'
                self.send_response(200)
                self.send_header("Content-Type", "application/json")
                self.send_header("Content-Length", str(len(body)))
                self.end_headers()
                self.wfile.write(body)

            def log_message(self, fmt, *args):
                pass

        srv = HTTPServer(("127.0.0.1", 0), Handler)
        t = threading.Thread(target=srv.handle_request, daemon=True)
        t.start()
        prev_proxy = os.environ.get("HTTP_PROXY")
        os.environ["HTTP_PROXY"] = "http://127.0.0.1:9"
        try:
            res = client.send_command("network_status", {}, gateway_url=f"http://127.0.0.1:{srv.server_port}/gateway")
            self.assertTrue(res.get("ok"), msg=res)
            self.assertEqual(res.get("transport"), "wifi")
        finally:
            if prev_proxy is None:
                os.environ.pop("HTTP_PROXY", None)
            else:
                os.environ["HTTP_PROXY"] = prev_proxy
            srv.server_close()

if __name__ == "__main__":
    unittest.main()
