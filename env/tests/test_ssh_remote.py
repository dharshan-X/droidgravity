#!/usr/bin/env python3
"""
test_ssh_remote.py - End-to-end verification tests for agy-ssh-remote against live OpenSSH sshd.
"""
import importlib.util
import json
import os
import socket
import subprocess
import sys
import tempfile
import unittest

TESTS_DIR = os.path.dirname(os.path.abspath(__file__))
ENV_DIR = os.path.dirname(TESTS_DIR)
AGY_SSH = os.path.join(ENV_DIR, "overlay", "bin", "agy-ssh")
AGY_SSH_REMOTE = os.path.join(ENV_DIR, "overlay", "bin", "agy-ssh-remote")
LIB_SANDBOX = os.path.join(ENV_DIR, "overlay", "lib", "libagy_sandbox.so")


def _free_port() -> int:
    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
        s.bind(("127.0.0.1", 0))
        return s.getsockname()[1]


class TestSshRemote(unittest.TestCase):
    def setUp(self):
        self.real_prefix = os.environ.get("PREFIX", "/data/user/0/com.agy/files/usr")
        self.sshd_bin = os.path.join(self.real_prefix, "bin", "sshd")
        if not (os.path.isfile(self.sshd_bin) and os.access(self.sshd_bin, os.X_OK)):
            self.skipTest("openssh sshd not installed in PREFIX")
        if not os.path.isfile(LIB_SANDBOX):
            self.skipTest("libagy_sandbox.so missing")

        self.tmp = tempfile.TemporaryDirectory(prefix="agy_ssh_remote_")
        self.server_home = os.path.join(self.tmp.name, "server_home")
        self.client_home = os.path.join(self.tmp.name, "client_home")
        os.makedirs(self.server_home, mode=0o700, exist_ok=True)
        os.makedirs(self.client_home, mode=0o700, exist_ok=True)

        self.remote_proj = os.path.join(self.server_home, "projects", "demo_app")
        os.makedirs(os.path.join(self.remote_proj, "src"), exist_ok=True)
        os.makedirs(os.path.join(self.remote_proj, "node_modules", "pkg"), exist_ok=True)
        with open(os.path.join(self.remote_proj, "README.md"), "w", encoding="utf-8") as f:
            f.write("# Demo Remote App\n")
        with open(os.path.join(self.remote_proj, "src", "main.py"), "w", encoding="utf-8") as f:
            f.write("print('hello from remote')\n")
        with open(os.path.join(self.remote_proj, "node_modules", "pkg", "index.js"), "w", encoding="utf-8") as f:
            f.write("// excluded dependency\n")

        self.port = _free_port()
        base_env = os.environ.copy()
        base_env["PREFIX"] = self.real_prefix
        base_env["AGY_SANDBOX_LIB"] = LIB_SANDBOX
        base_env["LD_LIBRARY_PATH"] = os.path.join(self.real_prefix, "lib")
        base_env["PATH"] = f"{os.path.join(self.real_prefix, 'bin')}:/system/bin"

        self.server_env = dict(base_env)
        self.server_env["HOME"] = self.server_home
        self.server_env["AGY_SSH_HOME"] = self.server_home

        self.client_env = dict(base_env)
        self.client_env["HOME"] = self.client_home
        self.client_env["AGY_SSH_HOME"] = self.client_home

    def tearDown(self):
        try:
            subprocess.run([sys.executable, AGY_SSH, "stop"], env=self.server_env, capture_output=True, timeout=5)
        except Exception:
            pass
        self.tmp.cleanup()

    def _run_remote(self, *args, stdin_text=None):
        return subprocess.run(
            [sys.executable, AGY_SSH_REMOTE, *args],
            env=self.client_env,
            input=stdin_text,
            capture_output=True,
            text=True,
            timeout=30,
        )

    def _load_remote_module(self, mod_name: str):
        import importlib.machinery

        prev_dont_write = sys.dont_write_bytecode
        sys.dont_write_bytecode = True
        try:
            loader = importlib.machinery.SourceFileLoader(mod_name, AGY_SSH_REMOTE)
            spec = importlib.util.spec_from_loader(loader.name, loader)
            mod = importlib.util.module_from_spec(spec)
            loader.exec_module(mod)
            return mod
        finally:
            sys.dont_write_bytecode = prev_dont_write

    def test_01_tar_path_traversal_blocked(self):
        import io
        import tarfile
        from pathlib import Path

        mod = self._load_remote_module("agy_ssh_remote_mod")

        buf = io.BytesIO()
        with tarfile.open(fileobj=buf, mode="w:gz") as tf:
            data = b"pwn"
            ti = tarfile.TarInfo("../../evil.txt")
            ti.size = len(data)
            tf.addfile(ti, io.BytesIO(data))

        with self.assertRaises(mod.RemoteSshError) as ctx:
            mod._safe_extract_tar_bytes(buf.getvalue(), Path(self.tmp.name) / "extract")
        self.assertEqual(ctx.exception.code, "UNSAFE_ARCHIVE")

    def test_02_list_hosts_probe_ls_pull_push_and_forget(self):
        # 1. Configure SSH config hosts in client_home and list-hosts
        ssh_dir = os.path.join(self.client_home, ".ssh")
        os.makedirs(ssh_dir, mode=0o700, exist_ok=True)
        with open(os.path.join(ssh_dir, "config"), "w", encoding="utf-8") as f:
            f.write(
                f"Host devbox staging\n"
                f"  HostName 127.0.0.1\n"
                f"  Port {self.port}\n"
                f"Host *\n"
                f"  ServerAliveInterval 60\n"
            )

        lh = self._run_remote("list-hosts", "--json")
        self.assertEqual(lh.returncode, 0, msg=lh.stderr + lh.stdout)
        hosts = json.loads(lh.stdout)
        self.assertTrue(hosts["ok"])
        self.assertEqual(hosts["configHosts"], ["devbox", "staging"])
        self.assertTrue(hosts["clientPublicKey"].startswith("ssh-ed25519 "), msg=hosts)

        # 2. Start live loopback sshd in server_home with password + client_home key
        self.assertEqual(subprocess.run([sys.executable, AGY_SSH, "bind", "local"], env=self.server_env).returncode, 0)
        self.assertEqual(subprocess.run([sys.executable, AGY_SSH, "set-port", str(self.port)], env=self.server_env).returncode, 0)
        self.assertEqual(
            subprocess.run([sys.executable, AGY_SSH, "set-password", "--stdin"], input="RemotePass!88\n",
                           env=self.server_env, text=True).returncode,
            0,
        )
        start_res = subprocess.run([sys.executable, AGY_SSH, "enable"], env=self.server_env, capture_output=True, text=True)
        self.assertEqual(start_res.returncode, 0, msg=start_res.stderr + start_res.stdout)

        # 3. Before adding client key, BatchMode probe without password must request password
        unauth = self._run_remote("probe", f"127.0.0.1:{self.port}", "--json")
        self.assertNotEqual(unauth.returncode, 0)
        unauth_data = json.loads(unauth.stdout)
        self.assertTrue(unauth_data.get("needsPassword"), msg=unauth_data)

        # 4. Password-authenticated probe via stdin succeeds cleanly
        if os.path.isfile(os.path.join(self.real_prefix, "bin", "sshpass")):
            pw_probe = self._run_remote("probe", f"127.0.0.1:{self.port}", "--password-stdin", "--json", stdin_text="RemotePass!88\n")
            self.assertEqual(pw_probe.returncode, 0, msg=pw_probe.stdout + pw_probe.stderr)
            pw_data = json.loads(pw_probe.stdout)
            self.assertTrue(pw_data["ok"])
            self.assertEqual(os.path.realpath(pw_data["home"]), os.path.realpath(self.server_home))

        # 5. Add client's public key to server authorized_keys and verify key-based alias probe, ls, sync-pull, sync-push
        add_key = subprocess.run(
            [sys.executable, AGY_SSH, "add-key", hosts["clientPublicKey"]],
            env=self.server_env, capture_output=True, text=True,
        )
        self.assertEqual(add_key.returncode, 0, msg=add_key.stderr)

        pr = self._run_remote("probe", "devbox", "--json")
        self.assertEqual(pr.returncode, 0, msg=pr.stdout + pr.stderr)
        self.assertTrue(json.loads(pr.stdout)["ok"])

        ls_res = self._run_remote("ls", "devbox", "--path", "~/projects", "--json")
        self.assertEqual(ls_res.returncode, 0, msg=ls_res.stdout + ls_res.stderr)
        ls_data = json.loads(ls_res.stdout)
        self.assertTrue(ls_data["ok"])
        self.assertTrue(any(e["name"] == "demo_app" and e["isDir"] for e in ls_data["entries"]), msg=ls_data)

        pull_res = self._run_remote("sync-pull", "devbox", "--remote-path", self.remote_proj, "--json")
        self.assertEqual(pull_res.returncode, 0, msg=pull_res.stdout + pull_res.stderr)
        pull_data = json.loads(pull_res.stdout)
        self.assertTrue(pull_data["ok"])
        local_path = pull_data["localPath"]
        self.assertTrue(os.path.isfile(os.path.join(local_path, "src", "main.py")))
        self.assertFalse(os.path.exists(os.path.join(local_path, "node_modules")))

        # Verify remote file changes push cleanly back to server_home
        with open(os.path.join(local_path, "src", "from_android.txt"), "w", encoding="utf-8") as f:
            f.write("synced back\n")
        push_res = self._run_remote("sync-push", local_path, "--json")
        self.assertEqual(push_res.returncode, 0, msg=push_res.stdout + push_res.stderr)
        self.assertTrue(os.path.isfile(os.path.join(self.remote_proj, "src", "from_android.txt")))

        # Recent host tracking and forget
        lh2 = json.loads(self._run_remote("list-hosts", "--json").stdout)
        self.assertIn("devbox", lh2["recentHosts"])
        self.assertTrue(len(lh2["workspaces"]) >= 1)

        fg = json.loads(self._run_remote("forget", "devbox", "--json").stdout)
        self.assertEqual(fg["removed"], 1)

    def test_03_error_classification_preserves_non_auth_errors(self):
        mod = self._load_remote_module("agy_ssh_remote_err_cls")

        cfg_err = mod._classify_ssh_failure("Can't open user config file null: No such file or directory", 255, False)
        self.assertEqual(cfg_err.code, "SSH_CONFIG_ERROR")
        self.assertFalse(cfg_err.needs_password)

        net_err = mod._classify_ssh_failure("ssh: connect to host 10.0.0.1 port 22: Network is unreachable", 255, False)
        self.assertEqual(net_err.code, "UNREACHABLE")
        self.assertFalse(net_err.needs_password)

        auth_err = mod._classify_ssh_failure("user@10.0.0.1: Permission denied (publickey,password).", 255, False)
        self.assertEqual(auth_err.code, "AUTH_REQUIRED")
        self.assertTrue(auth_err.needs_password)

        pass_err = mod._classify_ssh_failure("", 5, True)
        self.assertEqual(pass_err.code, "AUTH_REQUIRED")
        self.assertTrue(pass_err.needs_password)

    def test_04_ls_empty_directory_and_posix_sh_wrapper(self):
        mod = self._load_remote_module("agy_ssh_remote_sh_wrap")
        wrapped = mod._wrap_posix_sh('echo "$HOME"')
        self.assertTrue(wrapped.startswith("sh -c "), msg=wrapped)

        # Verify empty directory listing works cleanly under sh -c (and zsh if present)
        empty_dir = os.path.join(self.server_home, "empty_proj")
        os.makedirs(empty_dir, exist_ok=True)
        self.assertEqual(subprocess.run([sys.executable, AGY_SSH, "bind", "local"], env=self.server_env).returncode, 0)
        self.assertEqual(subprocess.run([sys.executable, AGY_SSH, "set-port", str(self.port)], env=self.server_env).returncode, 0)
        pub_res = json.loads(self._run_remote("list-hosts", "--json").stdout)
        self.assertEqual(
            subprocess.run([sys.executable, AGY_SSH, "add-key", pub_res["clientPublicKey"]], env=self.server_env).returncode,
            0,
        )
        self.assertEqual(subprocess.run([sys.executable, AGY_SSH, "enable"], env=self.server_env).returncode, 0)

        ls_empty = self._run_remote("ls", f"127.0.0.1:{self.port}", "--path", empty_dir, "--json")
        self.assertEqual(ls_empty.returncode, 0, msg=ls_empty.stdout + ls_empty.stderr)
        data = json.loads(ls_empty.stdout)
        self.assertTrue(data["ok"])
        self.assertEqual(data["entries"], [])
        self.assertEqual(data["dirCount"], 0)
        self.assertEqual(data["fileCount"], 0)


if __name__ == "__main__":
    unittest.main()
