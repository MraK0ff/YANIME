#!/usr/bin/env bash
# Получить свежие refs и теги upstream. Безопасно и идемпотентно.
# Использование: scripts/upstream/fetch.sh [remote] [branch]

set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=lib.sh
source "$SCRIPT_DIR/lib.sh"

REMOTE="${1:-$UPSTREAM_REMOTE}"
BRANCH="${2:-$UPSTREAM_BRANCH}"

require_repo
git remote get-url "$REMOTE" >/dev/null 2>&1 \
    || die "Remote '$REMOTE' не настроен."

# Теги upstream намеренно не забираются: namespace тегов YummyTV (v1.x)
# пересекается с релизными тегами YANIME — `fetch --tags` падает на
# "would clobber existing tag". Версии upstream определяются по коммитам.
log "git fetch --prune $REMOTE"
git fetch --prune "$REMOTE"

log "Текущее состояние $REMOTE/$BRANCH:"
git log -1 --format='  %h %s (%ci)' "$REMOTE/$BRANCH"
log "Ветка форка $FORK_BRANCH:"
git log -1 --format='  %h %s (%ci)' "$FORK_BRANCH"
log "Новых коммитов upstream относительно $FORK_BRANCH: $(git rev-list --count "$FORK_BRANCH..$REMOTE/$BRANCH")"
