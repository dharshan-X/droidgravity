#!/usr/bin/env python3
"""
test_android_sandbox.py - Unit tests for modular android_sandbox patch.
"""
import os
import struct
import sys
import unittest
from unittest import mock

SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
MODULES_DIR = os.path.abspath(os.path.join(SCRIPT_DIR, ".."))
sys.path.insert(0, os.path.join(MODULES_DIR, "groups", "syscalls"))

import android_sandbox


class TestAndroidSandbox(unittest.TestCase):
    def _build_synthetic_binary(self, shift: int = 0xC0) -> bytearray:
        buf = bytearray(0x3000)
        # exebox.Availability @ entry_off=0x100 -> real 0x11C0
        avail_entry = 0x1000 + 0x100 + shift
        struct.pack_into("<IIII", buf, avail_entry, 0xF9400B90, 0xEB3063FF, 0x54000229, 0xF81E0FFE)
        # exebox.(*Box).init @ entry_off=0x400 -> real 0x14C0
        init_entry = 0x1000 + 0x400 + shift
        # prologue + ldr x0, [sp, #120]; ldr x2, [x0]; ldrb w2, [x2]; tbz w2, #0, +0x1c0
        struct.pack_into("<IIIII", buf, init_entry, 0xF9400B90, 0xF9403FE0, 0xF9400002, 0x39400042, 0x36000E02)
        return buf

    def _mock_find_fn(self, _data, _pcln, name):
        if name == android_sandbox.AVAIL_FUNC:
            return (0x100, 0x60)
        if name == android_sandbox.INIT_FUNC:
            return (0x400, 0x220)
        return None

    def test_scan_apply_verify_and_idempotency(self):
        raw = self._build_synthetic_binary(shift=0xC0)
        with mock.patch.object(android_sandbox.elf_scanner, "find_elf_headers", return_value=[0]), \
             mock.patch.object(android_sandbox.elf_scanner, "get_text_section", return_value=(0x1000, 0x2000)), \
             mock.patch.object(android_sandbox.pclntab_scanner, "find_pclntab", return_value={"stub": True}), \
             mock.patch.object(android_sandbox.pclntab_scanner, "find_function", side_effect=self._mock_find_fn):

            sites = android_sandbox.scan(raw)
            self.assertEqual(sites["avail_clean"], [0x11C0])
            self.assertEqual(sites["init_clean"], [0x14D0])

            ok, info = android_sandbox.apply(raw, verify=True)
            self.assertFalse(ok)
            self.assertEqual(info["status"], "verify_failed")

            ok, info = android_sandbox.apply(raw, dry_run=True)
            self.assertTrue(ok)
            self.assertEqual(info["status"], "dry_run")
            self.assertNotEqual(raw[0x11C0:0x11D0], android_sandbox.AVAIL_PATCH)

            ok, info = android_sandbox.apply(raw, dry_run=False)
            self.assertTrue(ok)
            self.assertEqual(info["status"], "patched")
            self.assertEqual(raw[0x11C0:0x11D0], android_sandbox.AVAIL_PATCH)
            self.assertEqual(raw[0x14D0:0x14D4], android_sandbox.NOP_BYTES)

            ok, info = android_sandbox.apply(raw, dry_run=False)
            self.assertTrue(ok)
            self.assertEqual(info["status"], "already_patched")

            ok, info = android_sandbox.apply(raw, verify=True)
            self.assertTrue(ok)
            self.assertEqual(info["status"], "verified")

    def test_missing_signature_respects_allow_missing(self):
        raw = bytearray(0x2000)
        with mock.patch.object(android_sandbox.elf_scanner, "find_elf_headers", return_value=[]):
            ok, info = android_sandbox.apply(raw, allow_missing=False)
            self.assertFalse(ok)
            self.assertEqual(info["status"], "signature_not_found")

            ok, info = android_sandbox.apply(raw, allow_missing=True)
            self.assertTrue(ok)
            self.assertEqual(info["status"], "skipped_missing")


if __name__ == "__main__":
    unittest.main()
