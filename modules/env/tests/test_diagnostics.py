#!/usr/bin/env python3
"""
test_diagnostics.py - Unit tests for preflight checks and port validation.
"""
import unittest
import os
import sys

TESTS_DIR = os.path.dirname(os.path.abspath(__file__))
ENV_ROOT = os.path.dirname(TESTS_DIR)
sys.path.insert(0, os.path.join(ENV_ROOT, "diagnostics"))

import preflight
import port_checker
import network_check

class TestDiagnostics(unittest.TestCase):
    def test_01_preflight_current_root(self):
        # Run preflight on current directory
        cwd = os.getcwd()
        res = preflight.run_preflight(app_root=cwd, min_mb_free=1)
        self.assertIn("arch", res)
        self.assertIn("free_disk_mb", res)
        self.assertTrue(res["space_ok"])
        self.assertTrue(res["write_ok"])

    def test_02_port_checker(self):
        # Port 0 or ephemeral port should be bindable
        res = port_checker.check_port_available(59123)
        self.assertIn("available", res)
        self.assertEqual(res["port"], 59123)

    def test_03_preflight_default_root(self):
        # Preflight without explicit app_root should resolve dynamically
        res = preflight.run_preflight(min_mb_free=1)
        self.assertIn("arch", res)
        self.assertIn("app_root", res)
        self.assertTrue(res["app_root"].startswith("/"))

    def test_04_network_check_synthetic_root(self):
        import tempfile
        with tempfile.TemporaryDirectory() as tmp:
            for sub in ("etc", os.path.join("etc", "tls"), os.path.join("usr", "etc"), os.path.join("runtime", "etc")):
                os.makedirs(os.path.join(tmp, sub), exist_ok=True)
            for rel in ("etc/resolv.conf", "usr/etc/resolv.conf", "runtime/etc/resolv.conf"):
                with open(os.path.join(tmp, rel), "w", encoding="utf-8") as f:
                    f.write("options timeout:2 attempts:2\nnameserver 1.1.1.1\nnameserver 8.8.8.8\n")
            with open(os.path.join(tmp, "etc", "tls", "cert.pem"), "w", encoding="utf-8") as f:
                f.write("-----BEGIN CERTIFICATE-----\nAAAA\n-----END CERTIFICATE-----\n")
            res = network_check.run_network_check(app_root=tmp, live_dns=False)
            self.assertTrue(res["ok"], msg=res)
            self.assertTrue(res["resolv_aligned"])
            self.assertEqual(res["ca_bundle"]["cert_count"], 1)

if __name__ == "__main__":
    unittest.main()
