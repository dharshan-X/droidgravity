#!/usr/bin/env python3
"""
test_cli.py - Unit tests for modules/env/cli (agy_system.py and agy_logs.py).
"""
import unittest
import subprocess
import sys
import os
import json

TESTS_DIR = os.path.dirname(os.path.abspath(__file__))
ENV_DIR = os.path.dirname(TESTS_DIR)
CLI_DIR = os.path.join(ENV_DIR, "cli")


class TestCli(unittest.TestCase):

    def test_system_cli_help(self):
        script = os.path.join(CLI_DIR, "agy_system.py")
        res = subprocess.run([sys.executable, script, "--help"], capture_output=True, text=True)
        self.assertEqual(res.returncode, 0)
        self.assertIn("notify", res.stdout)
        self.assertIn("wakelock", res.stdout)
        self.assertIn("clipboard", res.stdout)
        self.assertIn("ssh", res.stdout)
        self.assertIn("plus", res.stdout)

    def test_system_cli_plus_status_json(self):
        script = os.path.join(CLI_DIR, "agy_system.py")
        env = os.environ.copy()
        env["AGY_GATEWAY_URL"] = "http://127.0.0.1:59998/gateway"
        res = subprocess.run([sys.executable, script, "--json", "plus", "status"], env=env, capture_output=True, text=True)
        self.assertEqual(res.returncode, 0, msg=res.stderr)
        data = json.loads(res.stdout)
        self.assertEqual(data.get("packet", {}).get("command"), "shizuku_status")

    def test_system_cli_ssh_status_json(self):
        script = os.path.join(CLI_DIR, "agy_system.py")
        env = os.environ.copy()
        env["AGY_GATEWAY_URL"] = "http://127.0.0.1:59998/gateway"
        res = subprocess.run([sys.executable, script, "--json", "ssh", "status"], env=env, capture_output=True, text=True)
        self.assertEqual(res.returncode, 0, msg=res.stderr)
        data = json.loads(res.stdout)
        self.assertEqual(data.get("packet", {}).get("command"), "ssh_status")

    def test_system_cli_info_json(self):
        script = os.path.join(CLI_DIR, "agy_system.py")
        res = subprocess.run([sys.executable, script, "--json", "info"], capture_output=True, text=True)
        self.assertEqual(res.returncode, 0)
        data = json.loads(res.stdout)
        self.assertIn("ok", data)

    def test_system_cli_net_check_json(self):
        script = os.path.join(CLI_DIR, "agy_system.py")
        res = subprocess.run([sys.executable, script, "--json", "net", "--check"], capture_output=True, text=True)
        self.assertEqual(res.returncode, 0, msg=res.stderr)
        data = json.loads(res.stdout)
        self.assertIn("gateway", data)
        self.assertIn("local_check", data)

    def test_logs_cli_help(self):
        script = os.path.join(CLI_DIR, "agy_logs.py")
        res = subprocess.run([sys.executable, script, "--help"], capture_output=True, text=True)
        self.assertEqual(res.returncode, 0)
        self.assertIn("--crash", res.stdout)
        self.assertIn("--tail", res.stdout)

    def test_logs_cli_crash_check(self):
        script = os.path.join(CLI_DIR, "agy_logs.py")
        res = subprocess.run([sys.executable, script, "--crash"], capture_output=True, text=True)
        self.assertEqual(res.returncode, 0)

    def test_system_cli_clipboard_json(self):
        script = os.path.join(CLI_DIR, "agy_system.py")
        res = subprocess.run([sys.executable, script, "--json", "clipboard", "get"], capture_output=True, text=True)
        self.assertEqual(res.returncode, 0)
        data = json.loads(res.stdout)
        self.assertIn("ok", data)

    def test_logs_cli_commands(self):
        script = os.path.join(CLI_DIR, "agy_logs.py")
        res = subprocess.run([sys.executable, script, "--commands"], capture_output=True, text=True)
        self.assertEqual(res.returncode, 0)

    def test_logs_cli_sandbox_subcommand_and_blocked_filter(self):
        import tempfile
        script = os.path.join(CLI_DIR, "agy_logs.py")
        with tempfile.TemporaryDirectory() as tmp:
            log_dir = os.path.join(tmp, "logs")
            os.makedirs(log_dir, exist_ok=True)
            log_path = os.path.join(log_dir, "sandbox.jsonl")
            records = [
                {"ts": 1000, "tier": "1", "source": "agent", "action": "blocked", "op": "openat", "target": "/tmp/x", "reason": "outside_workspace"},
                {"ts": 2000, "tier": "2", "source": "terminal", "action": "fallback_tier1", "op": "proot_unavailable", "target": "/bin/a", "reason": "no_proot"},
            ]
            with open(log_path, "w", encoding="utf-8") as f:
                for rec in records:
                    f.write(json.dumps(rec) + "\n")

            env = os.environ.copy()
            env["HOME"] = tmp
            env["AGY_GATEWAY_URL"] = "http://127.0.0.1:9/gateway"
            res = subprocess.run(
                [sys.executable, script, "sandbox", "--blocked-only", "--json"],
                env=env,
                capture_output=True,
                text=True,
            )
            self.assertEqual(res.returncode, 0, msg=res.stderr)
            data = json.loads(res.stdout)
            self.assertEqual(len(data["events"]), 1)
            self.assertEqual(data["events"][0]["action"], "blocked")
            self.assertEqual(data["events"][0]["reason"], "outside_workspace")


if __name__ == "__main__":
    unittest.main()
