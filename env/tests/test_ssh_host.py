#!/usr/bin/env python3
"""
test_ssh_host.py - End-to-end verification tests for agy-ssh and Bionic OpenSSH sshd.
"""
import json
import os
import shutil
import socket
import subprocess
import sys
import tempfile
import unittest

TESTS_DIR = os.path.dirname(os.path.abspath(__file__))
ENV_DIR = os.path.dirname(TESTS_DIR)
AGY_SSH = os.path.join(ENV_DIR, "overlay", "bin", "agy-ssh")
LIB_SANDBOX = os.path.join(ENV_DIR, "overlay", "lib", "libagy_sandbox.so")


def _free_port() -> int:
    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
        s.bind(("127.0.0.1", 0))
        return s.getsockname()[1]


class TestSshHost(unittest.TestCase):
    def setUp(self):
        self.real_prefix = os.environ.get("PREFIX", "/data/user/0/com.agy/files/usr")
        self.sshd_bin = os.path.join(self.real_prefix, "bin", "sshd")
        if not (os.path.isfile(self.sshd_bin) and os.access(self.sshd_bin, os.X_OK)):
            self.skipTest("openssh sshd not installed in PREFIX")
        if not os.path.isfile(LIB_SANDBOX):
            self.skipTest("libagy_sandbox.so missing")

        self.tmp = tempfile.TemporaryDirectory(prefix="agy_ssh_suite_")
        self.home = os.path.join(self.tmp.name, "home")
        os.makedirs(self.home, mode=0o700, exist_ok=True)
        self.port = _free_port()
        self.env = os.environ.copy()
        self.env["HOME"] = self.home
        self.env["AGY_SSH_HOME"] = self.home
        self.env["PREFIX"] = self.real_prefix
        self.env["AGY_SANDBOX_LIB"] = LIB_SANDBOX
        self.env["LD_LIBRARY_PATH"] = os.path.join(self.real_prefix, "lib")
        self.env["PATH"] = f"{os.path.join(self.real_prefix, 'bin')}:/system/bin"

    def tearDown(self):
        try:
            subprocess.run([sys.executable, AGY_SSH, "stop"], env=self.env, capture_output=True, timeout=5)
        except Exception:
            pass
        self.tmp.cleanup()

    def _run_cli(self, *args, stdin_text=None):
        return subprocess.run(
            [sys.executable, AGY_SSH, *args],
            env=self.env,
            input=stdin_text,
            capture_output=True,
            text=True,
            timeout=25,
        )

    def test_01_port_bind_and_key_validation(self):
        for bad_port in ("80", "45157", "45158", "45161", "70000"):
            res = self._run_cli("set-port", bad_port)
            self.assertNotEqual(res.returncode, 0, msg=f"port {bad_port} should be rejected")

        res_bind = self._run_cli("bind", "invalid-scope")
        self.assertNotEqual(res_bind.returncode, 0)

        res_key = self._run_cli("add-key", "not-a-valid-ssh-key")
        self.assertNotEqual(res_key.returncode, 0)

    def test_02_lifecycle_initial_password_pubkey_sftp_and_reset(self):
        # Configure local loopback bind and ephemeral test port, then start sshd.
        self.assertEqual(self._run_cli("bind", "local").returncode, 0)
        res_port = self._run_cli("set-port", str(self.port))
        self.assertEqual(res_port.returncode, 0, msg=res_port.stderr)

        res_start = self._run_cli("enable")
        self.assertEqual(res_start.returncode, 0, msg=f"out={res_start.stdout} err={res_start.stderr}")

        st_res = self._run_cli("status", "--json")
        self.assertEqual(st_res.returncode, 0, msg=st_res.stderr)
        st = json.loads(st_res.stdout)
        self.assertTrue(st["running"], msg=st)
        self.assertTrue(st["enabled"])
        self.assertEqual(st["port"], self.port)
        self.assertEqual(st["bind"], "local")
        init_pw = st["initial_password"]
        self.assertTrue(init_pw and len(init_pw) >= 12, msg=st)
        self.assertTrue(os.path.isfile(os.path.join(self.home, "etc", "ssh", "initial_password")))

        common_ssh = [
            "-o", "StrictHostKeyChecking=no",
            "-o", "UserKnownHostsFile=/dev/null",
            "-o", "ConnectTimeout=5",
            "-p", str(self.port),
        ]

        # 1. Verify auto-generated initial password works via sshpass if present.
        sshpass_bin = os.path.join(self.real_prefix, "bin", "sshpass")
        ssh_bin = os.path.join(self.real_prefix, "bin", "ssh")
        if os.path.isfile(sshpass_bin):
            pw_login = subprocess.run(
                [sshpass_bin, "-p", init_pw, ssh_bin, *common_ssh, "-o", "PubkeyAuthentication=no",
                 "127.0.0.1", "echo INIT_PW_OK"],
                env=self.env, capture_output=True, text=True, timeout=15,
            )
            self.assertEqual(pw_login.returncode, 0, msg=pw_login.stderr)
            self.assertIn("INIT_PW_OK", pw_login.stdout)

        # 2. Generate user key, add via agy-ssh add-key, verify pubkey auth + SetEnv + SFTP.
        user_key = os.path.join(self.tmp.name, "id_ed25519")
        subprocess.run(
            [os.path.join(self.real_prefix, "bin", "ssh-keygen"), "-q", "-t", "ed25519", "-N", "", "-f", user_key],
            check=True,
        )
        add_res = self._run_cli("add-key", user_key + ".pub")
        self.assertEqual(add_res.returncode, 0, msg=add_res.stderr)

        pub_login = subprocess.run(
            [ssh_bin, *common_ssh, "-o", "PasswordAuthentication=no", "-i", user_key,
             "127.0.0.1", 'printf "PUB_OK|%s|%s\n" "$HOME" "$PREFIX"'],
            env=self.env, capture_output=True, text=True, timeout=15,
        )
        self.assertEqual(pub_login.returncode, 0, msg=pub_login.stderr)
        self.assertIn(f"PUB_OK|{self.home}|{self.real_prefix}", pub_login.stdout)

        sftp_bin = os.path.join(self.real_prefix, "bin", "sftp")
        if os.path.isfile(sftp_bin):
            sftp_res = subprocess.run(
                [sftp_bin, "-b", "-", "-o", "StrictHostKeyChecking=no", "-o", "UserKnownHostsFile=/dev/null",
                 "-o", "BatchMode=yes", "-i", user_key, "-P", str(self.port), "127.0.0.1"],
                input="pwd\n",
                env=self.env, capture_output=True, text=True, timeout=15,
            )
            self.assertEqual(sftp_res.returncode, 0, msg=sftp_res.stderr)
            self.assertIn(os.path.basename(self.home), sftp_res.stdout)

        # 3. Changing password must clear initial_password file and replace accepted password.
        ch_pw = self._run_cli("set-password", "--stdin", stdin_text="NewStrongPass!99\n")
        self.assertEqual(ch_pw.returncode, 0, msg=ch_pw.stderr)
        self.assertFalse(os.path.exists(os.path.join(self.home, "etc", "ssh", "initial_password")))
        st_after = json.loads(self._run_cli("status", "--json").stdout)
        self.assertIsNone(st_after["initial_password"])

        if os.path.isfile(sshpass_bin):
            new_pw_login = subprocess.run(
                [sshpass_bin, "-p", "NewStrongPass!99", ssh_bin, *common_ssh, "-o", "PubkeyAuthentication=no",
                 "127.0.0.1", "echo NEW_PW_OK"],
                env=self.env, capture_output=True, text=True, timeout=15,
            )
            self.assertEqual(new_pw_login.returncode, 0, msg=new_pw_login.stderr)
            self.assertIn("NEW_PW_OK", new_pw_login.stdout)

            # Disabling password auth blocks password login while pubkey still succeeds.
            self.assertEqual(self._run_cli("disable-password").returncode, 0)
            blocked_pw = subprocess.run(
                [sshpass_bin, "-p", "NewStrongPass!99", ssh_bin, *common_ssh, "-o", "PubkeyAuthentication=no",
                 "127.0.0.1", "echo SHOULD_FAIL"],
                env=self.env, capture_output=True, text=True, timeout=15,
            )
            self.assertNotEqual(blocked_pw.returncode, 0)

        # 4. Key listing, removal, and disable stop lifecycle.
        lk = json.loads(self._run_cli("list-keys", "--json").stdout)
        self.assertEqual(len(lk), 1)
        self.assertEqual(self._run_cli("remove-key", "1").returncode, 0)
        self.assertEqual(len(json.loads(self._run_cli("list-keys", "--json").stdout)), 0)

        dis = self._run_cli("disable")
        self.assertEqual(dis.returncode, 0, msg=dis.stderr)
        st_end = json.loads(self._run_cli("status", "--json").stdout)
        self.assertFalse(st_end["running"])
        self.assertFalse(st_end["enabled"])


if __name__ == "__main__":
    unittest.main()
