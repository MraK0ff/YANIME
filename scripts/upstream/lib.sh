#!/usr/bin/env bash
# Общие helpers для скриптов синхронизации с upstream (Helandy/YummyTV).
# Не является точкой входа — подключается через `source`.

set -euo pipefail

UPSTREAM_REMOTE="${UPSTREAM_REMOTE:-upstream}"
UPSTREAM_BRANCH="${UPSTREAM_BRANCH:-main}"
FORK_BRANCH="${FORK_BRANCH:-main}"
SYNC_BRANCH_PREFIX="${SYNC_BRANCH_PREFIX:-upstream-sync}"

log() {
    printf '[upstream %s] %s\n' "$(date '+%Y-%m-%d %H:%M:%S')" "$*"
}

die() {
    log "ОШИБКА: $*" >&2
    exit 1
}

repo_root() {
    git rev-parse --show-toplevel
}

require_repo() {
    git rev-parse --is-inside-work-tree >/dev/null 2>&1 \
        || die "Запустите скрипт изнутри git-репозитория YANIME."
}

require_upstream_remote() {
    git remote get-url "$UPSTREAM_REMOTE" >/dev/null 2>&1 \
        || die "Remote '$UPSTREAM_REMOTE' не настроен. Добавьте: git remote add $UPSTREAM_REMOTE https://github.com/Helandy/YummyTV.git"
}

# Прерванная git-операция (merge/rebase/cherry-pick/revert) блокирует sync.
check_no_git_operation_in_progress() {
    local git_dir
    git_dir="$(git rev-parse --git-dir)"
    for marker in MERGE_HEAD REBASE_HEAD CHERRY_PICK_HEAD REVERT_HEAD rebase-merge rebase-apply; do
        if [ -e "$git_dir/$marker" ]; then
            die "Обнаружена незавершённая git-операция ($marker). Завершите или прервите её перед синхронизацией."
        fi
    done
}

# Рабочее дерево должно быть чистым: синхронизация никогда не должна
# молча терять незакоммиченные изменения.
check_clean_worktree() {
    if [ -n "$(git status --porcelain)" ]; then
        git status --short >&2
        die "Рабочее дерево содержит незакоммиченные изменения. Закоммитьте, сохраните (stash) или уберите их перед синхронизацией."
    fi
}

merge_base() {
    git merge-base "$FORK_BRANCH" "$UPSTREAM_REMOTE/$UPSTREAM_BRANCH"
}

upstream_ahead_count() {
    # Коммиты upstream, которых ещё нет в форке.
    git rev-list --count "$FORK_BRANCH..$UPSTREAM_REMOTE/$UPSTREAM_BRANCH"
}

upstream_latest_subject() {
    git log -1 --format='%h %s' "$UPSTREAM_REMOTE/$UPSTREAM_BRANCH"
}
