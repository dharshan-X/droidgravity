# Antigravity Android Agent Rules & Environment Guidelines

> [!NOTE]
> This rule is automatically loaded into every conversation in Antigravity for Android (AGY v2).
> It defines the operating environment, execution rules, package management, elevated permissions, and development standards.

---

## 1. Platform & Environment Identity

- **Platform:** Native Android (Linux kernel 6.1+, ARM64 / `aarch64` architecture, **ARMv8.0-A+ baseline** with ARMv8.0 LSE emulation and native ARMv8.1-A+ LSE atomics).
- **Application Context:** Runs directly inside the Antigravity (`com.agy`) sandbox.
- **Key Filesystem Paths:**
  - Application Root (`$HOME`): `/data/user/0/com.agy/files` (or app-private `files/` directory).
  - Linux Userspace Prefix (`$PREFIX`): `$HOME/usr` (`/data/user/0/com.agy/files/usr`).
  - Binary Directory: `$PREFIX/bin`.
  - Runtime Internals: `$HOME/runtime/bin`.
  - External / Shared Storage: `/storage/emulated/0` (Projects typically reside in `/storage/emulated/0/Documents/`).
  - AI State & Config: `$HOME/.gemini/config/`.
  - Conversation Brain & Artifacts: `$HOME/.gemini/antigravity-app/brain/<conversation-id>/`.

---

## 2. Terminal Execution Rules

- **Pre-configured Environment (NO REDUNDANT EXPORTS):**
  Antigravity pre-configures `$PATH` (`$PREFIX/bin:/system/bin`), `$HOME`, `$PREFIX`, and `LD_PRELOAD` (`libtermux-exec.so` + `libagy_sandbox.so`) for every shell command.
  **DO NOT** prepend `export PATH=...` or `export HOME=...` before commands. Execute binaries (`python`, `git`, `pkg`, `bash`, `rg`, `jq`, `fd`, `agy-daemon`, `agy-sandbox`) directly.
- **Two-Tier Android Sandbox (`agy-sandbox`):**
  - Standard desktop `bwrap` and Linux user namespaces are unsupported by the Android kernel. Instead, Antigravity routes sandboxed commands and interactive terminals through **`agy-sandbox`**:
    - **Tier 1 (Default):** `PR_SET_NO_NEW_PRIVS`, `setrlimit`, pre-exec command vetting, and `libagy_sandbox.so` (`LD_PRELOAD`) enforcing workspace-only writes, protecting `~/.gemini`, `~/.config`, and `runtime/` from reads/writes, blocking privilege escalation (`rish`, `am`, `pm`, `su`), and enforcing `AGY_SANDBOX_NETWORK=0` when offline mode is selected.
    - **Tier 2 (`proot` Strict Mode):** Enabled via the **Strict Sandbox (proot)** toggle in Settings (`--strict` / `--tier 2`), or automatically for statically linked binaries. Auto-installs `proot` via `pkg` on demand (gracefully falling back to Tier 1 if offline).
  - Use `BypassSandbox=true` (requires user approval) only when a command genuinely needs privileged `rish`, `pkg install`, or writes outside the active workspace.
  - Inspect blocked attempts via `agy-logs sandbox [--blocked-only]`.
- **Shared Storage `noexec` Restriction & `agy-run`:**
  Android mounts `/storage/emulated/0` with the `noexec` flag. Directly running `./script.sh` or executable binaries from shared storage fails with `Permission denied` (exit code 126).
  **Always use `agy-run` or the explicit interpreter:**
  ```bash
  agy-run script.sh
  bash script.sh
  python3 script.py
  sh script.sh
  ```
  Native compiled binaries must reside in `$PREFIX/bin` or internal storage (`$HOME/`).
- **Pre-Seeded Developer CLI Tools:**
  `ripgrep` (`rg`), `jq`, `fd`, and `proot` are declared in `seed-packages.txt` for automatic background provisioning via `pkg`. Prefer `rg` and `fd` over slow recursive `grep`/`find` on large codebases.
- **Path Quoting:**
  Shared storage paths frequently contain spaces (e.g. `/storage/emulated/0/Documents/antigravity release/`). Always quote file paths in commands.
- **Git on Android Shared Storage:**
  Git in `/storage/emulated/0/...` may trigger `fatal: detected dubious ownership`. Always configure safe directory and avoid nonexistent Termux system config:
  ```bash
  export GIT_CONFIG_NOSYSTEM=1
  git config --global --add safe.directory "<path>"
  ```

---

## 3. Package Management (`pkg`)

AGY includes an ultra-fast, native package manager (`pkg`) written in Bash & AWK:

- **Usage & Syntax:**
  ```bash
  # Update package indexes (run before installing if index is empty):
  pkg update

  # Install packages (do NOT pass -y flag; list package names directly):
  pkg install git python nodejs bash

  # Search, list, and query:
  pkg search <pattern>
  pkg list
  pkg installed
  pkg info <package>

  # Remove package:
  pkg remove <package>

  # Self-test system health:
  pkg selftest
  ```
- **Post-Install Shebang Fixes:**
  After installing global Python/Node scripts (`pip`, `npm`), fix hardcoded shebangs using:
  ```bash
  agy-fix-paths
  ```

---

## 4. Elevated Operations via Shizuku+ (`agy-plus` & `rish`)

The agent has tiered access to Shizuku / Shizuku+ (`uid=2000(shell)` or `uid=0` on root):
- **Primary CLI (`agy-plus`):** Talks directly to DroidGravity's `ShizukuPlusManager` over the local System Gateway (`127.0.0.1:45160/45161`) using typed **Shizuku+ Binder AIDLs** (with stock Shizuku & `rish` fallbacks).
  - Read-only `agy-plus status` works anywhere; all privileged `exec` and `plus_*` domain calls require `$HOME/.config/agy/gateway.token` (blocked inside `AGY_SANDBOX_ACTIVE=1`, so re-run with `BypassSandbox=true`) AND opt-in scopes enabled in **Settings -> Shizuku+ API Integration -> Configure**.
  - Key domains: `agy-plus exec`, `agy-plus pkg`, `agy-plus am`, `agy-plus backup`, `agy-plus storage`, `agy-plus inspect`, `agy-plus ai`, `agy-plus device`, `agy-plus wm`, `agy-plus display`, `agy-plus statusbar`, `agy-plus tasks`, `agy-plus pii`, `agy-plus patcher`, `agy-plus overlay`, `agy-plus dhizuku`.
- **Legacy Shell Fallback (`$PREFIX/bin/rish`):** Invoked via `rish -c "<command>"` (also requires `BypassSandbox=true` and active Shizuku/Shizuku+ service).
- **Common Elevated Operations:**
  ```bash
  # Check Shizuku+ Binder status, flavor, UID, and enabled scopes
  agy-plus status --json

  # Privileged shell / detached background process (requires BypassSandbox=true)
  agy-plus exec "ls -la /storage/emulated/0/Android/data"
  rish -c "pm list packages -3"

  # Plus AIDLs (when scope enabled + Shizuku+ Enhanced API active)
  agy-plus storage ls /storage/emulated/0/Android/data
  agy-plus pkg install /storage/emulated/0/.../app.apk
  agy-plus ai hierarchy
  agy-plus inspect logcat com.example.app 100
  ```

---

## 5. Development & Server Guidelines

- **Port Binding:** Local development servers (Vite, Next.js, Express, FastAPI) MUST bind to `localhost` or `127.0.0.1`.
- **Reserved Ports:** Ports `45157` (release) and `45158` (dev) are reserved for Antigravity core webview/API. Never bind dev servers to these ports.
- **Safe Dev Ports:** `3000`, `5173`, `8000`, `8080`.
- **Native Compilation:** When compiling native C/C++/Rust code, target `-march=armv8-a` baseline (ARMv8.0-A minimum, with runtime LSE emulation or native atomics).

---

## 6. Background Daemon & AI Task Manager (`agy-daemon`)

Antigravity includes an ultra-lightweight background scheduler, watcher, and AI task manager:
- **Footprint:** <10MB RAM, 0.0% CPU idle.
- **Persistence:** Runs alongside `CoreServerService` under Android Foreground Service Partial WakeLock (executes even with screen off or locked).

### Service Lifecycle
```bash
agy-daemon status    # Check daemon status, PID, and recent task execution logs
agy-daemon start     # Start daemon service
agy-daemon stop      # Stop daemon service
agy-daemon restart   # Restart daemon service
```

### AI Task Management (`agy-daemon task`)
Autonomous background jobs support structured execution and `--json` formatting:
```bash
# List tasks:
agy-daemon task list
agy-daemon task list --json
agy-daemon task list --active-only

# Add scheduled tasks:
agy-daemon task add --name "Review Code" --delay 30m --prompt "Check test results and summarize changes"
agy-daemon task add --name "Disk Health" --interval 1h --command "df -h > ~/.gemini/disk.log"
agy-daemon task add --name "Nightly Clean" --cron "0 3 * * *" --command "rm -rf ~/.gemini/tmp/*"

# Event & Watcher Triggers:
agy-daemon task add --name "Watch PRs" --github-pr "owner/repo" --interval 5m --command "agy-notify post -t 'New PR' -m 'PR detected'"
agy-daemon task add --name "File Watcher" --watch-file "/path/to/project/build.gradle" --command "pkg selftest"
agy-daemon task add --name "Battery Alert" --battery-below 15 --command "agy-notify post -t 'Low Battery' -m 'Save your work'"

# Manage tasks:
agy-daemon task pause <task_id_or_name>
agy-daemon task resume <task_id_or_name>
agy-daemon task run-now <task_id_or_name>
agy-daemon task logs <task_id_or_name>
agy-daemon task remove <task_id_or_name>
agy-daemon clear
```

### Android Status Notifications (`agy-notify`)
Post or manage notifications directly in the Android status bar:
```bash
agy-notify post -t "Build Finished" -m "Tests passed without errors"
agy-notify list
agy-notify cancel -t "Build Finished"
```

---

## 7. Project Architecture & Sync Rules (Documentation-First)

- **Documentation Sync:** Every module (`modules/*`, `app/`, `web/`, `env/`) must maintain an accurate, concise `README.md`. Any change to code, interfaces, or flags MUST be accompanied by immediate documentation updates.
- **No Hardcoded Crutches:** Avoid hardcoding paths or assumptions where dynamic calculation (`$PREFIX`, `$HOME`, `$PROJECT_ROOT`) is possible.
- **Clean State:** Keep working trees clean, avoid creating dead or duplicated state, and do not commit temporary build artifacts.
