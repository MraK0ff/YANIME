#!/usr/bin/env bash
# Проверка готовности к синхронизации с upstream.
# Использование: scripts/upstream/check.sh [--no-fetch]
# Код выхода: 0 — готово к sync; 2 — есть upstream-коммиты для интеграции; 1 — ошибка.

set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=lib.sh
source "$SCRIPT_DIR/lib.sh"

NO_FETCH=0
for arg in "$@"; do
    case "$arg" in
        --no-fetch) NO_FETCH=1 ;;
        *) die "Неизвестный аргумент: $arg" ;;
    esac
done

require_repo
require_upstream_remote
check_no_git_operation_in_progress
check_clean_worktree

if [ "$NO_FETCH" -eq 0 ]; then
    log "Получение изменений upstream..."
    git fetch --prune "$UPSTREAM_REMOTE"
fi

upstream_sha="$(git rev-parse "$UPSTREAM_REMOTE/$UPSTREAM_BRANCH")"
base_sha="$(merge_base)"
ahead="$(git rev-list --count "$FORK_BRANCH..$UPSTREAM_REMOTE/$UPSTREAM_BRANCH")"
behind="$(git rev-list --count "$UPSTREAM_REMOTE/$UPSTREAM_BRANCH..$FORK_BRANCH")"

log "Upstream ($UPSTREAM_REMOTE/$UPSTREAM_BRANCH): ${upstream_sha:0:9} — $(upstream_latest_subject)"
log "Merge-base: ${base_sha:0:9}"
log "Форк впереди upstream на $behind коммитов, upstream впереди форка на $ahead коммитов."

if [ "$ahead" -eq 0 ]; then
    log "Новых коммитов upstream для интеграции нет."
    exit 0
fi

log "Доступно $ahead новых коммитов upstream:"
git log --oneline "$FORK_BRANCH..$UPSTREAM_REMOTE/$UPSTREAM_BRANCH" | head -30
[ "$ahead" -gt 30 ] && log "... и ещё $((ahead - 30)) коммитов."
log "Запустите scripts/upstream/sync.sh для создания интеграционной ветки."
exit 2
