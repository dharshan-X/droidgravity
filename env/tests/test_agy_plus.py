#!/usr/bin/env python3
"""
test_agy_plus.py - Functional tests for env/overlay/bin/agy-plus CLI & sandbox/token gating.
"""
import json
import os
import subprocess
import sys
import tempfile
import threading
import unittest
from http.server import BaseHTTPRequestHandler, HTTPServer

TESTS_DIR = os.path.dirname(os.path.abspath(__file__))
ENV_DIR = os.path.dirname(TESTS_DIR)
AGY_PLUS = os.path.join(ENV_DIR, "overlay", "bin", "agy-plus")


class TestAgyPlus(unittest.TestCase):

    def test_01_help(self):
        res = subprocess.run([sys.executable, AGY_PLUS, "--help"], capture_output=True, text=True)
        self.assertEqual(res.returncode, 0, msg=res.stderr)
        for sub in ("status", "exec", "pkg", "storage", "ai", "device", "wm", "pii", "patcher"):
            self.assertIn(sub, res.stdout)

    def test_02_sandbox_blocks_mutating_calls_allows_status(self):
        with tempfile.TemporaryDirectory() as tmp:
            class Handler(BaseHTTPRequestHandler):
                def do_POST(self):
                    length = int(self.headers.get("Content-Length", "0"))
                    req = json.loads(self.rfile.read(length).decode("utf-8"))
                    resp = {"ok": True, "command": req.get("command"), "serverFlavor": "shizuku_plus"}
                    raw = json.dumps(resp).encode("utf-8")
                    self.send_response(200)
                    self.send_header("Content-Type", "application/json")
                    self.send_header("Content-Length", str(len(raw)))
                    self.end_headers()
                    self.wfile.write(raw)

                def log_message(self, fmt, *args):
                    pass

            srv = HTTPServer(("127.0.0.1", 0), Handler)
            t = threading.Thread(target=srv.serve_forever, daemon=True)
            t.start()
            try:
                env = os.environ.copy()
                env["HOME"] = tmp
                env["AGY_GATEWAY_URL"] = f"http://127.0.0.1:{srv.server_port}/gateway"
                env["AGY_SANDBOX_ACTIVE"] = "1"
                env.pop("AGY_SANDBOX_BYPASS", None)

                # Read-only status still allowed
                res_st = subprocess.run([sys.executable, AGY_PLUS, "--json", "status"], env=env, capture_output=True, text=True)
                self.assertEqual(res_st.returncode, 0, msg=res_st.stderr)
                self.assertEqual(json.loads(res_st.stdout).get("serverFlavor"), "shizuku_plus")

                # Mutating call blocked when sandboxed
                res_mut = subprocess.run([sys.executable, AGY_PLUS, "--json", "ai", "tap", "10", "20"], env=env, capture_output=True, text=True)
                self.assertNotEqual(res_mut.returncode, 0)
                self.assertEqual(json.loads(res_mut.stdout).get("code"), "UNAUTHORIZED_SANDBOX")
            finally:
                srv.shutdown()
                srv.server_close()

    def test_03_token_header_and_domain_mapping(self):
        captured = {}

        class Handler(BaseHTTPRequestHandler):
            def do_POST(self):
                length = int(self.headers.get("Content-Length", "0"))
                captured["token"] = self.headers.get("X-Agy-Gateway-Token", "")
                captured["body"] = json.loads(self.rfile.read(length).decode("utf-8"))
                raw = json.dumps({"ok": True, "entries": ["com.example"]}).encode("utf-8")
                self.send_response(200)
                self.send_header("Content-Type", "application/json")
                self.send_header("Content-Length", str(len(raw)))
                self.end_headers()
                self.wfile.write(raw)

            def log_message(self, fmt, *args):
                pass

        with tempfile.TemporaryDirectory() as tmp:
            cfg_dir = os.path.join(tmp, ".config", "agy")
            os.makedirs(cfg_dir, exist_ok=True)
            with open(os.path.join(cfg_dir, "gateway.token"), "w", encoding="utf-8") as f:
                f.write("secret-token-123\n")

            srv = HTTPServer(("127.0.0.1", 0), Handler)
            t = threading.Thread(target=srv.handle_request, daemon=True)
            t.start()
            try:
                env = os.environ.copy()
                env["HOME"] = tmp
                env["AGY_GATEWAY_URL"] = f"http://127.0.0.1:{srv.server_port}/gateway"
                env.pop("AGY_SANDBOX_ACTIVE", None)

                res = subprocess.run(
                    [sys.executable, AGY_PLUS, "--json", "storage", "ls", "/sdcard/Android/data"],
                    env=env, capture_output=True, text=True,
                )
                self.assertEqual(res.returncode, 0, msg=res.stderr)
                self.assertEqual(captured["token"], "secret-token-123")
                self.assertEqual(captured["body"]["command"], "plus_storage")
                self.assertEqual(captured["body"]["payload"]["action"], "ls")
                self.assertEqual(captured["body"]["payload"]["path"], "/sdcard/Android/data")
            finally:
                srv.server_close()


if __name__ == "__main__":
    unittest.main()
