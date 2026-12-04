#!/usr/bin/env python3
"""
test_sandbox.py - Functional tests for libagy_sandbox.so, agy-sandbox, and rish fail-closed guards.
"""
import json
import os
import shutil
import socket
import struct
import subprocess
import sys
import tempfile
import unittest

TESTS_DIR = os.path.dirname(os.path.abspath(__file__))
ENV_DIR = os.path.dirname(TESTS_DIR)
REPO_ROOT = os.path.dirname(ENV_DIR)
AGY_SANDBOX = os.path.join(ENV_DIR, "overlay", "bin", "agy-sandbox")
LIB_SANDBOX = os.path.join(ENV_DIR, "overlay", "lib", "libagy_sandbox.so")
OVERLAY_RISH = os.path.join(ENV_DIR, "overlay", "bin", "rish")
CORE_RISH = os.path.join(REPO_ROOT, "modules", "core", "shims", "privilege", "rish.sh")


class TestAndroidSandbox(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.root = self.tmp.name
        self.fake_home = os.path.join(self.root, "home")
        self.fake_prefix = os.path.join(self.fake_home, "usr")
        self.workspace = os.path.join(self.root, "workspace")
        self.outside = os.path.join(self.root, "outside")
        self.log_file = os.path.join(self.root, "logs", "sandbox.jsonl")

        for d in (
            os.path.join(self.fake_prefix, "bin"),
            os.path.join(self.fake_prefix, "lib"),
            os.path.join(self.fake_prefix, "tmp"),
            os.path.join(self.fake_home, ".gemini", "antigravity", "persistent_terminals"),
            os.path.join(self.fake_home, ".gemini", "antigravity-app"),
            os.path.join(self.fake_home, ".config"),
            os.path.join(self.fake_home, "runtime"),
            self.workspace,
            self.outside,
            os.path.dirname(self.log_file),
        ):
            os.makedirs(d, exist_ok=True)

        with open(os.path.join(self.fake_home, ".gemini", "secret.txt"), "w") as f:
            f.write("TOP_SECRET_GEMINI")
        with open(os.path.join(self.fake_home, ".config", "cred.txt"), "w") as f:
            f.write("TOP_SECRET_CONFIG")

        real_prefix = os.environ.get("PREFIX", "/data/user/0/com.agy/files/usr")
        real_bin = os.path.join(real_prefix, "bin")
        real_lib = os.path.join(real_prefix, "lib")

        if os.path.isdir(real_bin):
            for name in os.listdir(real_bin):
                if name in ("proot", "rish", "agy-sandbox"):
                    continue
                src = os.path.join(real_bin, name)
                dst = os.path.join(self.fake_prefix, "bin", name)
                if not os.path.exists(dst):
                    os.symlink(src, dst)

        shutil.copy2(AGY_SANDBOX, os.path.join(self.fake_prefix, "bin", "agy-sandbox"))
        os.chmod(os.path.join(self.fake_prefix, "bin", "agy-sandbox"), 0o755)
        shutil.copy2(OVERLAY_RISH, os.path.join(self.fake_prefix, "bin", "rish"))
        os.chmod(os.path.join(self.fake_prefix, "bin", "rish"), 0o755)

        if os.path.isdir(real_lib):
            for name in os.listdir(real_lib):
                if name == "libagy_sandbox.so":
                    continue
                src = os.path.join(real_lib, name)
                dst = os.path.join(self.fake_prefix, "lib", name)
                if not os.path.exists(dst):
                    os.symlink(src, dst)

        shutil.copy2(LIB_SANDBOX, os.path.join(self.fake_prefix, "lib", "libagy_sandbox.so"))
        os.chmod(os.path.join(self.fake_prefix, "lib", "libagy_sandbox.so"), 0o755)

    def tearDown(self):
        self.tmp.cleanup()

    def _base_env(self):
        env = os.environ.copy()
        env["HOME"] = self.fake_home
        env["PREFIX"] = self.fake_prefix
        env["TERMUX__PREFIX"] = self.fake_prefix
        env["AGY_SANDBOX_HOME"] = self.fake_home
        env["AGY_SANDBOX_LOG"] = self.log_file
        env["AGY_SANDBOX_WORKSPACE"] = self.workspace
        env["AGY_SANDBOX_BYPASS"] = "0"
        env["PATH"] = f"{os.path.join(self.fake_prefix, 'bin')}:/system/bin"
        return env

    def _run_sandboxed(self, args, extra_args=None, extra_env=None):
        cmd = [
            sys.executable,
            os.path.join(self.fake_prefix, "bin", "agy-sandbox"),
            "--tier",
            "1",
            "--workspace",
            self.workspace,
        ]
        if extra_args:
            cmd.extend(extra_args)
        cmd.append("--")
        cmd.extend(args)
        env = self._base_env()
        if extra_env:
            env.update(extra_env)
        return subprocess.run(cmd, cwd=self.workspace, env=env, capture_output=True, text=True)

    def _read_audit(self):
        if not os.path.isfile(self.log_file):
            return []
        out = []
        with open(self.log_file, "r", encoding="utf-8") as f:
            for line in f:
                line = line.strip()
                if line:
                    out.append(json.loads(line))
        return out

    def test_01_tar_posix_spawn_works_with_libagy_sandbox(self):
        src_file = os.path.join(self.workspace, "hello.txt")
        tar_file = os.path.join(self.workspace, "archive.tar.gz")
        with open(src_file, "w") as f:
            f.write("tar posix_spawn test\n")

        res = self._run_sandboxed(["tar", "-czf", tar_file, "-C", self.workspace, "hello.txt"])
        self.assertEqual(res.returncode, 0, msg=f"stderr={res.stderr}")
        self.assertTrue(os.path.isfile(tar_file))

    def test_02_workspace_write_allowed_and_outside_write_blocked(self):
        ok_path = os.path.join(self.workspace, "allowed.txt")
        bad_path = os.path.join(self.outside, "escaped.txt")
        py_code = (
            "import sys\n"
            f"open({ok_path!r}, 'w').write('ok')\n"
            "try:\n"
            f"    open({bad_path!r}, 'w').write('fail')\n"
            "    sys.exit(2)\n"
            "except PermissionError:\n"
            "    print('EACCES_OUTSIDE')\n"
        )
        res = self._run_sandboxed([sys.executable, "-c", py_code])
        self.assertEqual(res.returncode, 0, msg=f"stdout={res.stdout} stderr={res.stderr}")
        self.assertIn("EACCES_OUTSIDE", res.stdout)
        self.assertTrue(os.path.isfile(ok_path))
        self.assertFalse(os.path.exists(bad_path))

        events = self._read_audit()
        self.assertTrue(
            any(e.get("action") == "blocked" and bad_path in e.get("target", "") for e in events),
            msg=f"events={events}",
        )

    def test_03_secret_dirs_blocked_and_persistent_terminals_allowed(self):
        gemini_secret = os.path.join(self.fake_home, ".gemini", "secret.txt")
        config_secret = os.path.join(self.fake_home, ".config", "cred.txt")
        runtime_secret = os.path.join(self.fake_home, "runtime", "token.txt")
        persist_file = os.path.join(self.fake_home, ".gemini", "antigravity", "persistent_terminals", "term1.json")

        py_code = (
            "import sys\n"
            f"for p in [{gemini_secret!r}, {config_secret!r}, {runtime_secret!r}]:\n"
            "    try:\n"
            "        open(p, 'r' if 'runtime' not in p else 'w').read()\n"
            "        print('LEAKED:' + p)\n"
            "        sys.exit(3)\n"
            "    except PermissionError:\n"
            "        print('BLOCKED:' + p)\n"
            f"open({persist_file!r}, 'w').write('{{\"ok\":true}}')\n"
            "print('PERSIST_OK')\n"
        )
        res = self._run_sandboxed([sys.executable, "-c", py_code])
        self.assertEqual(res.returncode, 0, msg=f"stdout={res.stdout} stderr={res.stderr}")
        self.assertIn("PERSIST_OK", res.stdout)
        self.assertIn("BLOCKED:" + gemini_secret, res.stdout)
        self.assertIn("BLOCKED:" + config_secret, res.stdout)
        self.assertIn("BLOCKED:" + runtime_secret, res.stdout)
        self.assertTrue(os.path.isfile(persist_file))

    def test_04_preexec_and_rish_fail_closed_inside_sandbox(self):
        res_preexec = self._run_sandboxed(["bash", "-c", "rish -c id"])
        self.assertEqual(res_preexec.returncode, 126)
        self.assertIn("BLOCKED", res_preexec.stderr)

        env = self._base_env()
        env["AGY_SANDBOX_ACTIVE"] = "1"
        res_overlay_rish = subprocess.run(["sh", OVERLAY_RISH, "-c", "id"], env=env, capture_output=True, text=True)
        self.assertEqual(res_overlay_rish.returncode, 126)

        res_core_rish = subprocess.run(["bash", CORE_RISH, "-c", "id"], env=env, capture_output=True, text=True)
        self.assertEqual(res_core_rish.returncode, 126)

    def test_05_network_loopback_allowed_external_blocked(self):
        srv = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
        srv.bind(("127.0.0.1", 0))
        srv.listen(1)
        port = srv.getsockname()[1]

        py_code = (
            "import socket, sys\n"
            "s1 = socket.socket(socket.AF_INET, socket.SOCK_STREAM)\n"
            "s1.settimeout(2.0)\n"
            f"s1.connect(('127.0.0.1', {port}))\n"
            "s1.close()\n"
            "print('LOOPBACK_OK')\n"
            "s2 = socket.socket(socket.AF_INET, socket.SOCK_STREAM)\n"
            "s2.settimeout(1.0)\n"
            "try:\n"
            "    s2.connect(('1.1.1.1', 80))\n"
            "    sys.exit(4)\n"
            "except PermissionError:\n"
            "    print('EXTERNAL_EACCES')\n"
        )
        try:
            res = self._run_sandboxed([sys.executable, "-c", py_code], extra_args=["--net", "0"])
        finally:
            srv.close()

        self.assertEqual(res.returncode, 0, msg=f"stdout={res.stdout} stderr={res.stderr}")
        self.assertIn("LOOPBACK_OK", res.stdout)
        self.assertIn("EXTERNAL_EACCES", res.stdout)

        events = self._read_audit()
        self.assertTrue(
            any(e.get("action") == "blocked" and e.get("op") == "connect" for e in events),
            msg=f"events={events}",
        )

    def test_06_process_hardening_no_new_privs_and_rlimit_core(self):
        py_code = (
            "import os, resource\n"
            "status = open('/proc/self/status').read()\n"
            "nnp = [l for l in status.splitlines() if l.startswith('NoNewPrivs:')][0]\n"
            "core = resource.getrlimit(resource.RLIMIT_CORE)\n"
            "print('NNP=' + nnp.split(':')[1].strip())\n"
            "print('CORE=' + str(core[0]) + ',' + str(core[1]))\n"
            "print('TIER=' + os.environ.get('AGY_SANDBOX_TIER', ''))\n"
        )
        res = self._run_sandboxed([sys.executable, "-c", py_code])
        self.assertEqual(res.returncode, 0, msg=f"stderr={res.stderr}")
        self.assertIn("NNP=1", res.stdout)
        self.assertIn("CORE=0,", res.stdout)
        self.assertIn("TIER=1", res.stdout)

    def test_07_tier2_offline_fallback_and_dry_run_static_elf(self):
        # Create minimal static ELF64 header (e_phnum=1 with PT_LOAD, no PT_INTERP)
        static_elf = os.path.join(self.workspace, "fake_static")
        ehdr = bytearray(64)
        ehdr[0:4] = b"\x7fELF"
        ehdr[4] = 2  # ELFCLASS64
        ehdr[5] = 1  # LSB
        struct.pack_into("<HHIQQQIHHHHHH", ehdr, 16, 2, 183, 1, 0, 64, 0, 0, 64, 56, 1, 0, 0, 0)
        phdr = struct.pack("<IIQQQQQQ", 1, 5, 0, 0, 0, 120, 120, 4096)  # PT_LOAD
        with open(static_elf, "wb") as f:
            f.write(ehdr + phdr)
        os.chmod(static_elf, 0o755)

        cmd = [
            sys.executable,
            os.path.join(self.fake_prefix, "bin", "agy-sandbox"),
            "--no-auto-install",
            "--net",
            "0",
            "--dry-run",
            "--workspace",
            self.workspace,
            "--",
            static_elf,
        ]
        res = subprocess.run(cmd, cwd=self.workspace, env=self._base_env(), capture_output=True, text=True)
        self.assertEqual(res.returncode, 0, msg=f"stderr={res.stderr}")
        info = json.loads(res.stdout)
        # No proot in fake_prefix -> must gracefully fall back to Tier 1 and record fallback_tier1
        self.assertEqual(info["tier"], 1)
        events = self._read_audit()
        self.assertTrue(
            any(e.get("action") == "fallback_tier1" for e in events),
            msg=f"events={events}",
        )

    def test_08_real_proot_tier2_if_available(self):
        real_prefix = os.environ.get("PREFIX", "/data/user/0/com.agy/files/usr")
        real_proot = os.path.join(real_prefix, "bin", "proot")
        if not (os.path.isfile(real_proot) and os.access(real_proot, os.X_OK)):
            self.skipTest("proot binary not installed on host")

        os.symlink(real_proot, os.path.join(self.fake_prefix, "bin", "proot"))
        gemini_secret = os.path.join(self.fake_home, ".gemini", "secret.txt")
        py_code = (
            "import os\n"
            "print('TIER=' + os.environ.get('AGY_SANDBOX_TIER', ''))\n"
            f"print('EXISTS=' + str(os.path.exists({gemini_secret!r})))\n"
        )
        cmd = [
            sys.executable,
            os.path.join(self.fake_prefix, "bin", "agy-sandbox"),
            "--strict",
            "--workspace",
            self.workspace,
            "--",
            sys.executable,
            "-c",
            py_code,
        ]
        res = subprocess.run(cmd, cwd=self.workspace, env=self._base_env(), capture_output=True, text=True)
        self.assertEqual(res.returncode, 0, msg=f"stderr={res.stderr}")
        self.assertIn("TIER=2", res.stdout)
        self.assertIn("EXISTS=False", res.stdout)

    def test_09_ro_net_path_redirect_and_user_proxy_preservation(self):
        etc_dir = os.path.join(self.fake_home, "etc")
        os.makedirs(etc_dir, exist_ok=True)
        resolv_file = os.path.join(etc_dir, "resolv.conf")
        with open(resolv_file, "w", encoding="utf-8") as f:
            f.write("options timeout:2 attempts:2\nnameserver 1.1.1.1\n")
        proxy_file = os.path.join(etc_dir, "proxy.env")
        with open(proxy_file, "w", encoding="utf-8") as f:
            f.write("export NO_PROXY='127.0.0.1,localhost,::1'\nexport HTTP_PROXY='http://127.0.0.1:7890'\n")

        py_code = (
            "import os\n"
            "data = open('/etc/resolv.conf').read()\n"
            "assert 'nameserver 1.1.1.1' in data, data\n"
            "print('RESOLV_OK')\n"
            "print('GODEBUG=' + os.environ.get('GODEBUG', ''))\n"
            "print('HTTP_PROXY=' + os.environ.get('HTTP_PROXY', ''))\n"
            "print('NO_PROXY=' + os.environ.get('NO_PROXY', ''))\n"
        )
        res = self._run_sandboxed(
            [sys.executable, "-c", py_code],
            extra_env={
                "GODEBUG": "netdns=go",
                "EXEBOXESCAPE": "1",
                "HTTP_PROXY": "http://127.0.0.1:7890",
            },
        )
        self.assertEqual(res.returncode, 0, msg=f"stdout={res.stdout} stderr={res.stderr}")
        self.assertIn("RESOLV_OK", res.stdout)
        self.assertIn("GODEBUG=netdns=cgo", res.stdout)
        self.assertIn("HTTP_PROXY=http://127.0.0.1:7890", res.stdout)
        self.assertIn("NO_PROXY=127.0.0.1,localhost,::1", res.stdout)

    def test_10_termux_ssh_paths_and_secret_protection(self):
        # 1. Non-sandboxed Termux translation & passwd overrides under libagy_sandbox.so
        sshd_dir = os.path.join(self.fake_prefix, "libexec")
        os.makedirs(sshd_dir, exist_ok=True)
        marker_libexec = os.path.join(sshd_dir, "sshd-session")
        with open(marker_libexec, "w", encoding="utf-8") as f:
            f.write("#!/system/bin/sh\nexit 0\n")
        os.chmod(marker_libexec, 0o755)

        authinfo = os.path.join(self.fake_home, ".termux_authinfo")
        ssh_etc = os.path.join(self.fake_home, "etc", "ssh")
        os.makedirs(ssh_etc, exist_ok=True)
        host_key = os.path.join(ssh_etc, "ssh_host_ed25519_key")
        with open(authinfo, "w", encoding="utf-8") as f:
            f.write("SECRET_AUTHINFO")
        with open(host_key, "w", encoding="utf-8") as f:
            f.write("SECRET_HOST_KEY")

        preload_env = self._base_env()
        preload_env["LD_PRELOAD"] = os.path.join(self.fake_prefix, "lib", "libagy_sandbox.so")
        py_translate = (
            "import ctypes, os\n"
            "assert os.stat('/data/data/com.termux/files/usr/libexec/sshd-session').st_size > 0\n"
            "assert os.access('/data/data/com.termux/files/usr/libexec/sshd-session', os.X_OK)\n"
            "assert open('/data/data/com.termux/files/home/.termux_authinfo').read() == 'SECRET_AUTHINFO'\n"
            "os.chdir('/data/data/com.termux/files/home')\n"
            f"assert os.path.realpath(os.getcwd()) == os.path.realpath({self.fake_home!r}), os.getcwd()\n"
            "class Passwd(ctypes.Structure):\n"
            "    _fields_ = [('pw_name', ctypes.c_char_p), ('pw_passwd', ctypes.c_char_p),\n"
            "                ('pw_uid', ctypes.c_uint32), ('pw_gid', ctypes.c_uint32),\n"
            "                ('pw_gecos', ctypes.c_char_p), ('pw_dir', ctypes.c_char_p),\n"
            "                ('pw_shell', ctypes.c_char_p)]\n"
            "libc = ctypes.CDLL(None)\n"
            "libc.getpwuid.restype = ctypes.POINTER(Passwd)\n"
            "pw = libc.getpwuid(os.getuid()).contents\n"
            f"assert pw.pw_dir.decode() == {self.fake_home!r}, pw.pw_dir\n"
            "print('TERMUX_TRANSLATE_OK')\n"
        )
        res_tr = subprocess.run(
            [sys.executable, "-c", py_translate],
            cwd=self.workspace,
            env=preload_env,
            capture_output=True,
            text=True,
        )
        self.assertEqual(res_tr.returncode, 0, msg=f"stdout={res_tr.stdout} stderr={res_tr.stderr}")
        self.assertIn("TERMUX_TRANSLATE_OK", res_tr.stdout)

        # 2. Sandboxed process must be blocked from .termux_authinfo and etc/ssh/ (including Termux paths)
        py_block = (
            "import sys\n"
            "targets = [\n"
            f"    {authinfo!r},\n"
            f"    {host_key!r},\n"
            "    '/data/data/com.termux/files/home/.termux_authinfo',\n"
            "]\n"
            "for p in targets:\n"
            "    try:\n"
            "        open(p, 'r').read()\n"
            "        print('LEAKED:' + p)\n"
            "        sys.exit(5)\n"
            "    except PermissionError:\n"
            "        print('SSH_SECRET_BLOCKED:' + p)\n"
        )
        res_blk = self._run_sandboxed([sys.executable, "-c", py_block])
        self.assertEqual(res_blk.returncode, 0, msg=f"stdout={res_blk.stdout} stderr={res_blk.stderr}")
        self.assertIn("SSH_SECRET_BLOCKED:" + authinfo, res_blk.stdout)
        self.assertIn("SSH_SECRET_BLOCKED:" + host_key, res_blk.stdout)
        self.assertIn("SSH_SECRET_BLOCKED:/data/data/com.termux/files/home/.termux_authinfo", res_blk.stdout)


if __name__ == "__main__":
    unittest.main()
