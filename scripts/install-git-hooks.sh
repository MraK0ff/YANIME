#!/bin/sh

set -eu

repo_root=$(git rev-parse --show-toplevel 2>/dev/null) || {
  echo "install-git-hooks: this script must be run inside a Git repository." >&2
  exit 1
}

cd "$repo_root"

for hook_file in ".githooks/commit-msg" ".githooks/pre-commit" ".githooks/pre-push" ".githooks/ktlint.sh" "scripts/quality/validate_git_history.py"; do
  if [ ! -f "$hook_file" ]; then
    echo "install-git-hooks: missing $hook_file." >&2
    exit 1
  fi
  chmod +x "$hook_file"
done

if ! command -v python3 >/dev/null 2>&1; then
  echo "install-git-hooks: python3 is required by commit-msg validation." >&2
  exit 1
fi

git config core.hooksPath .githooks

echo "Git hooks installed: core.hooksPath=.githooks"
