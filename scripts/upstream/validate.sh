#!/usr/bin/env bash
# Проверка сборки после merge upstream. По умолчанию — компиляция app-модуля.
# Использование: scripts/upstream/validate.sh [дополнительные gradle-задачи...]
# Примеры:
#   scripts/upstream/validate.sh                          # :app:compileDebugKotlin
#   scripts/upstream/validate.sh :app:assembleDebug test  # полная сборка + тесты
#
# Если Android SDK недоступен (нет ANDROID_HOME/local.properties), выполняется
# только проверка Gradle-тулчейна и скрипт завершается с предупреждением.

set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=lib.sh
source "$SCRIPT_DIR/lib.sh"

require_repo
cd "$(repo_root)"

TASKS=("$@")
if [ "${#TASKS[@]}" -eq 0 ]; then
    TASKS=(":app:compileDebugKotlin")
fi

sdk_detected=0
if [ -n "${ANDROID_HOME:-}" ] || [ -n "${ANDROID_SDK_ROOT:-}" ] || [ -f local.properties ]; then
    sdk_detected=1
fi

log "Проверка Gradle-тулчейна..."
./gradlew --version >/dev/null

if [ "$sdk_detected" -eq 0 ]; then
    log "ВНИМАНИЕ: Android SDK не обнаружен (нет ANDROID_HOME, ANDROID_SDK_ROOT, local.properties)."
    log "Полная Gradle-компиляция недоступна в этой среде — пропускаю задачи: ${TASKS[*]}"
    log "Запустите проверку в среде с Android SDK или дождитесь GitHub Actions."
    exit 0
fi

log "Выполнение Gradle-задач: ${TASKS[*]}"
./gradlew "${TASKS[@]}"
log "Валидация пройдена."
