#!/usr/bin/env bash
# Интеграция новых коммитов upstream в форк.
#
# Что делает:
#   1. Проверяет готовность (чистое дерево, нет merge/rebase, upstream remote).
#   2. Создаёт ветку upstream-sync/YYYYMMDD-<sha> от main.
#   3. Выполняет `git merge --no-ff upstream/main`.
#   4. При конфликтах — останавливается и печатает список файлов (merge не abort'ится,
#      чтобы сохранить состояние для ручного разрешения; rerere включён в рекомендациях).
#   5. При чистом мерже — запускает validate.sh и report.sh.
#
# Чего НЕ делает (по умолчанию):
#   - не трогает main напрямую;
#   - не пушит ветку (нужен флаг --push);
#   - не делает rebase и не переписывает историю;
#   - не abort'ит merge с конфликтами — состояние остаётся для разбора.
#
# Использование:
#   scripts/upstream/sync.sh [--push] [--no-validate] [--branch NAME]
#
# Коды выхода: 0 — синхронизировано/нечего делать; 2 — ошибки preflight;
#              3 — merge остановлен конфликтами; 4 — валидация не пройдена.

set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=lib.sh
source "$SCRIPT_DIR/lib.sh"

DO_PUSH=0
DO_VALIDATE=1
BRANCH_NAME=""

while [ "$#" -gt 0 ]; do
    case "$1" in
        --push) DO_PUSH=1 ;;
        --no-validate) DO_VALIDATE=0 ;;
        --branch) shift; BRANCH_NAME="${1:?--branch требует имя}" ;;
        *) die "Неизвестный аргумент: $1" ;;
    esac
    shift
done

require_repo
require_upstream_remote
check_no_git_operation_in_progress
check_clean_worktree

log "Получение изменений upstream..."
git fetch --prune "$UPSTREAM_REMOTE"

ahead="$(upstream_ahead_count)"
if [ "$ahead" -eq 0 ]; then
    log "Upstream не содержит новых коммитов относительно $FORK_BRANCH. Синхронизация не требуется."
    exit 0
fi

if [ -z "$BRANCH_NAME" ]; then
    short_sha="$(git rev-parse --short "$UPSTREAM_REMOTE/$UPSTREAM_BRANCH")"
    BRANCH_NAME="$SYNC_BRANCH_PREFIX/$(date '+%Y%m%d')-$short_sha"
fi

log "Создание ветки $BRANCH_NAME от $FORK_BRANCH..."
git checkout -b "$BRANCH_NAME" "$FORK_BRANCH"

log "Merge $UPSTREAM_REMOTE/$UPSTREAM_BRANCH ($(upstream_latest_subject))..."
if ! git merge --no-ff "$UPSTREAM_REMOTE/$UPSTREAM_BRANCH" \
        -m "Merge $UPSTREAM_REMOTE/$UPSTREAM_BRANCH into YANIME" \
        -m "Upstream HEAD: $(upstream_latest_subject)"; then
    conflicted="$(git diff --name-only --diff-filter=U)"
    log "MERGE ОСТАНОВЛЕН КОНФЛИКТАМИ. Ветка: $BRANCH_NAME" >&2
    log "Конфликтующие файлы:" >&2
    printf '%s\n' "$conflicted" | sed 's/^/  /' >&2
    cat >&2 <<'EOF'

Дальнейшие шаги:
  1. Разрешите конфликты в перечисленных файлах.
  2. git add <файлы> && git commit   (завершить merge)
  3. scripts/upstream/validate.sh && scripts/upstream/report.sh
  4. git push -u origin HEAD && откройте PR в main.

Откат при необходимости: git merge --abort (только до начала разрешения конфликтов).
EOF
    exit 3
fi

log "Merge завершён без конфликтов."

if [ "$DO_VALIDATE" -eq 1 ]; then
    log "Запуск валидации..."
    if ! "$SCRIPT_DIR/validate.sh"; then
        log "Валидация не пройдена. Исправьте ошибки до push/PR." >&2
        exit 4
    fi
else
    log "Валидация пропущена (--no-validate)."
fi

"$SCRIPT_DIR/report.sh" || log "Не удалось сформировать отчёт (не критично)."

if [ "$DO_PUSH" -eq 1 ]; then
    log "Push ветки $BRANCH_NAME в origin..."
    git push -u origin "$BRANCH_NAME"
    log "Создайте PR: https://github.com/MraK0ff/YANIME/compare/main...$BRANCH_NAME"
else
    log "Ветка $BRANCH_NAME готова локально. Для публикации:"
    log "  git push -u origin $BRANCH_NAME"
fi

log "Готово. main не изменён — интеграция попадёт в него только через PR/merge."
