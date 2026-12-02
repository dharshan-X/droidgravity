#!/usr/bin/env python3
"""
test_terminal.py - Tests for interactive terminal config (00-env.sh, bash.bashrc, inputrc) and agy-run.
"""
import os
import subprocess
import tempfile
import unittest

TESTS_DIR = os.path.dirname(os.path.abspath(__file__))
ENV_DIR = os.path.dirname(TESTS_DIR)
ENV_SH = os.path.join(ENV_DIR, "overlay", "etc", "profile.d", "00-env.sh")
BASHRC = os.path.join(ENV_DIR, "overlay", "etc", "bash.bashrc")
INPUTRC = os.path.join(ENV_DIR, "overlay", "etc", "inputrc")
AGY_RUN = os.path.join(ENV_DIR, "overlay", "bin", "agy-run")


class TestTerminalSetup(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.root = self.tmp.name
        self.real_prefix = os.environ.get("PREFIX", "/data/user/0/com.agy/files/usr")
        self.bash = os.path.join(self.real_prefix, "bin", "bash")
        if not os.path.isfile(self.bash):
            self.bash = "bash"

    def tearDown(self):
        self.tmp.cleanup()

    def test_01_00_env_exports_paths_and_preload(self):
        fake_home = os.path.join(self.root, "app_home")
        fake_prefix = os.path.join(fake_home, "usr")
        os.makedirs(os.path.join(fake_prefix, "lib"), exist_ok=True)
        os.makedirs(os.path.join(fake_prefix, "bin"), exist_ok=True)
        open(os.path.join(fake_prefix, "lib", "libtermux-exec.so"), "w").close()
        open(os.path.join(fake_prefix, "lib", "libagy_sandbox.so"), "w").close()

        env = {
            "PATH": f"{self.real_prefix}/bin:/system/bin",
            "LD_LIBRARY_PATH": f"{self.real_prefix}/lib",
            "PREFIX": fake_prefix,
            "HOME": fake_home,
        }
        cmd = f'. "{ENV_SH}"; printf "PATH=%s\\nTP=%s\\nPRELOAD=%s\\n" "$PATH" "$TERMUX__PREFIX" "$LD_PRELOAD"'
        res = subprocess.run([self.bash, "-c", cmd], env=env, capture_output=True, text=True)
        self.assertEqual(res.returncode, 0, msg=res.stderr)
        self.assertIn(f"PATH={fake_prefix}/bin:/system/bin", res.stdout)
        self.assertIn(f"TP={fake_prefix}", res.stdout)
        self.assertIn("libtermux-exec.so", res.stdout)
        self.assertIn("libagy_sandbox.so", res.stdout)
        self.assertNotIn("liblse_compat.so", res.stdout)

    def test_02_bashrc_prompt_badges_for_sandbox_tiers(self):
        cases = [
            ({"AGY_SANDBOX_ACTIVE": "1", "AGY_SANDBOX_TIER": "1", "AGY_SANDBOX_NETWORK": "1"}, "[SB:T1]"),
            ({"AGY_SANDBOX_ACTIVE": "1", "AGY_SANDBOX_TIER": "2", "AGY_SANDBOX_NETWORK": "0"}, "[SB:proot:offline]"),
            ({"AGY_SANDBOX_ACTIVE": "0"}, "[DIRECT]"),
        ]
        for extra_env, expected_badge in cases:
            env = {
                "PATH": f"{self.real_prefix}/bin:/system/bin",
                "LD_LIBRARY_PATH": f"{self.real_prefix}/lib",
                "HOME": self.root,
                "PREFIX": self.real_prefix,
                "TERMUX__PREFIX": self.real_prefix,
            }
            env.update(extra_env)
            # Simulate interactive flag via 'set -- -i' and explicit source -> __agy_prompt_cmd
            script = (
                f'PS1="\\$ "; set -o posix >/dev/null 2>&1 || true; '
                f'eval "case $- in *i*) ;; *) : ;; esac"; '
                f'. <(sed "s/^case \\$- in/case i in/" "{BASHRC}"); '
                f'__agy_prompt_cmd; printf "%s" "$PS1"'
            )
            res = subprocess.run([self.bash, "-c", script], env=env, capture_output=True, text=True)
            self.assertEqual(res.returncode, 0, msg=res.stderr)
            self.assertIn(expected_badge, res.stdout)

    def test_03_inputrc_contains_mobile_bindings(self):
        with open(INPUTRC, "r", encoding="utf-8") as f:
            txt = f.read()
        self.assertIn("set enable-bracketed-paste on", txt)
        self.assertIn("history-search-backward", txt)
        self.assertIn("forward-word", txt)

    def test_04_agy_run_executes_non_executable_scripts_on_noexec_paths(self):
        py_script = os.path.join(self.root, "sample.py")
        with open(py_script, "w") as f:
            f.write("#!/usr/bin/env python3\nimport sys\nprint('PY_ARGS:' + ','.join(sys.argv[1:]))\n")
        os.chmod(py_script, 0o644)

        sh_script = os.path.join(self.root, "sample.sh")
        with open(sh_script, "w") as f:
            f.write("echo \"SH_ARG:$1\"\n")
        os.chmod(sh_script, 0o644)

        env = {
            "PATH": f"{self.real_prefix}/bin:/system/bin",
            "LD_LIBRARY_PATH": f"{self.real_prefix}/lib",
            "PREFIX": self.real_prefix,
            "HOME": self.root,
        }
        res_py = subprocess.run([self.bash, AGY_RUN, py_script, "one", "two"], env=env, capture_output=True, text=True)
        self.assertEqual(res_py.returncode, 0, msg=res_py.stderr)
        self.assertEqual(res_py.stdout.strip(), "PY_ARGS:one,two")

        res_sh = subprocess.run([self.bash, AGY_RUN, sh_script, "hello"], env=env, capture_output=True, text=True)
        self.assertEqual(res_sh.returncode, 0, msg=res_sh.stderr)
        self.assertEqual(res_sh.stdout.strip(), "SH_ARG:hello")


if __name__ == "__main__":
    unittest.main()
