#!/usr/bin/env bash
# Формирует markdown-отчёт о состоянии синхронизации с upstream.
# Использование: scripts/upstream/report.sh [output-file]
# По умолчанию пишет в docs/upstream/reports/sync-<timestamp>.md и печатает путь.

set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=lib.sh
source "$SCRIPT_DIR/lib.sh"

require_repo
OUT="${1:-}"

branch="$(git rev-parse --abbrev-ref HEAD)"
head_sha="$(git rev-parse HEAD)"
upstream_ref="$UPSTREAM_REMOTE/$UPSTREAM_BRANCH"
upstream_sha="$(git rev-parse "$upstream_ref" 2>/dev/null || echo 'n/a')"
base_sha="$(merge_base 2>/dev/null || echo 'n/a')"
ahead="$(git rev-list --count "$FORK_BRANCH..$upstream_ref" 2>/dev/null || echo '?')"
behind="$(git rev-list --count "$upstream_ref..HEAD" 2>/dev/null || echo '?')"

if [ -z "$OUT" ]; then
    mkdir -p "$(repo_root)/docs/upstream/reports"
    OUT="$(repo_root)/docs/upstream/reports/sync-$(date '+%Y%m%d-%H%M%S').md"
fi

{
    echo "# Отчёт синхронизации с upstream"
    echo
    echo "- Дата: $(date '+%Y-%m-%d %H:%M:%S %z')"
    echo "- Ветка: \`$branch\`"
    echo "- HEAD: \`$head_sha\`"
    echo "- Upstream: \`$upstream_ref\` = \`$upstream_sha\` ($(upstream_latest_subject 2>/dev/null || echo 'n/a'))"
    echo "- Merge-base: \`$base_sha\`"
    echo "- Upstream впереди форка: $ahead коммитов; HEAD впереди upstream: $behind коммитов"
    echo

    git_dir="$(git rev-parse --git-dir)"
    if [ -e "$git_dir/MERGE_HEAD" ]; then
        echo "## Статус: MERGE в процессе"
        echo
        echo "Незавершённые конфликты:"
        echo
        echo '```'
        git diff --name-only --diff-filter=U || true
        echo '```'
        echo
    elif git merge-base --is-ancestor "$upstream_ref" HEAD 2>/dev/null; then
        echo "## Статус: upstream полностью интегрирован"
        echo
    else
        echo "## Статус: upstream ещё не влит в HEAD"
        echo
    fi

    echo "## Diffstat merge-base..HEAD (сводка)"
    echo
    if [ "$base_sha" != "n/a" ]; then
        git diff --shortstat "$base_sha"..HEAD || true
        echo
        echo "### Топ-15 файлов по изменённым строкам"
        echo
        echo '| Файл | + | - |'
        echo '|---|---:|---:|'
        git diff --numstat "$base_sha"..HEAD > /tmp/upstream-numstat.txt || true
        sort -rn /tmp/upstream-numstat.txt | head -15 | \
            awk '{ printf "| `%s` | %s | %s |\n", $3, $1, $2 }' || true
    fi
    echo
    echo "## Следующие шаги"
    echo
    echo '1. Проверить `scripts/upstream/validate.sh`.'
    echo '2. Закоммитить результат, push ветки, открыть PR в `main`.'
    echo '3. Подробности: `docs/upstream-sync.md`.'
} > "$OUT"

log "Отчёт записан: $OUT"
echo "$OUT"
