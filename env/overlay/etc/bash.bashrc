# /etc/bash.bashrc -- interactive bash configuration for Antigravity Android terminals.
case $- in
  *i*) ;;
  *) return ;;
esac

# Ensure profile environment is initialized for non-login interactive shells
if [ -z "${TERMUX__PREFIX:-}" ] && [ -n "${PREFIX:-}" ] && [ -r "$PREFIX/etc/profile" ]; then
  . "$PREFIX/etc/profile"
fi

# Persistent history & responsive window resize
export HISTFILE="${AGY_HISTFILE:-$HOME/.bash_history}"
export HISTSIZE=10000
export HISTFILESIZE=20000
export HISTCONTROL=ignoredups:erasedups
shopt -s histappend checkwinsize cmdhist 2>/dev/null || true

# Readline defaults
[ -f "${PREFIX:-}/etc/inputrc" ] && [ -z "${INPUTRC:-}" ] && export INPUTRC="$PREFIX/etc/inputrc"

# Useful aliases & colors
if command -v ls >/dev/null 2>&1; then
  alias ls='ls --color=auto'
  alias ll='ls -la --color=auto'
  alias la='ls -A --color=auto'
  alias l='ls -CF --color=auto'
fi
if command -v grep >/dev/null 2>&1; then
  alias grep='grep --color=auto'
fi
alias cls='clear'

# Bash completion if installed
if [ -r "${PREFIX:-}/share/bash-completion/bash_completion" ]; then
  . "$PREFIX/share/bash-completion/bash_completion" 2>/dev/null || true
fi

# Prompt with sandbox badge, shortened cwd, and lightweight git branch
__agy_prompt_cmd() {
  local rc=$?
  local c_reset='\[\e[0m\]'
  local c_cyan='\[\e[36m\]'
  local c_green='\[\e[32m\]'
  local c_yellow='\[\e[33m\]'
  local c_red='\[\e[31m\]'
  local c_magenta='\[\e[35m\]'
  local c_dim='\[\e[90m\]'

  local sb_badge
  if [ "${AGY_SANDBOX_ACTIVE:-0}" = "1" ]; then
    local net_tag=""
    [ "${AGY_SANDBOX_NETWORK:-1}" = "0" ] && net_tag=":offline"
    if [ "${AGY_SANDBOX_TIER:-1}" = "2" ]; then
      sb_badge="${c_magenta}[SB:proot${net_tag}]${c_reset} "
    else
      sb_badge="${c_green}[SB:T1${net_tag}]${c_reset} "
    fi
  else
    sb_badge="${c_dim}[DIRECT]${c_reset} "
  fi

  local git_seg=""
  if command -v git >/dev/null 2>&1; then
    local branch
    branch="$(git symbolic-ref --short HEAD 2>/dev/null || git rev-parse --short HEAD 2>/dev/null || true)"
    if [ -n "$branch" ]; then
      local dirty=""
      if ! git diff --quiet --ignore-submodules HEAD 2>/dev/null; then
        dirty="*"
      fi
      git_seg=" ${c_yellow}(${branch}${dirty})${c_reset}"
    fi
  fi

  local status_seg=""
  [ "$rc" -ne 0 ] && status_seg=" ${c_red}[${rc}]${c_reset}"

  PS1="${sb_badge}${c_cyan}\w${c_reset}${git_seg}${status_seg}\n\$ "
}

if [ -z "${PROMPT_COMMAND:-}" ]; then
  PROMPT_COMMAND="__agy_prompt_cmd"
fi
