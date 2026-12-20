# Синхронизация YANIME с upstream YummyTV

YANIME — форк [Helandy/YummyTV](https://github.com/Helandy/YummyTV). upstream
живёт в remote `upstream`, форк — в `origin`. Ветка `main` всегда содержит
все коммиты upstream плюс коммиты форка; upstream никогда не вливается в `main`
напрямую — только через интеграционные ветки `upstream-sync/*` и Pull Request.

## 1. Архитектура форка

- **Код**: единый Gradle multi-module проект (`app`, `core/*`, `feature/*`,
  `source/*`). Пакет `su.afk.yummy.tv` сохранён — upstream-код и кастомный код
  физически не разделены по директориям.
- **Кастомизация**: ~700 файлов отличаются от upstream (см.
  `docs/upstream/changes-inventory.md`). Большая часть — точечные правки
  внутри upstream-файлов (плеер, экраны, строки), поэтому «конфликт-free»
  синхронизация невозможна: каждый upstream-мердж требует ручного разбора
  конфликтов. Автоматизация сокращает его до fetch → merge → список конфликтов
  → CI → PR.
- **Отдельные кастомные модули** уже изолированы насколько позволяет Gradle:
  `source/anistar`, `:private:sitesign` (приватный, вне git), новые файлы
  `Yani*`/`Mobile*`/`Tv*`-компоненты.

## 2. Конфигурация remote

```bash
git remote -v
# origin    https://github.com/MraK0ff/YANIME.git
git remote add upstream https://github.com/Helandy/YummyTV.git   # если отсутствует
git config rerere.enabled true    # повторные конфликты решаются автоматически
```

> Теги upstream не синхронизируются: namespace `v1.x` YummyTV пересекается
> с релизными тегами YANIME, `git fetch --tags upstream` падает на
> «would clobber existing tag». Версии upstream определяются по коммитам
> и `upstream_latest_subject`, а не по тегам.

## 3. Границы custom-кода

- Новая функциональность — новыми файлами/модулями, а не правками upstream-кода,
  где это возможно (см. [CODING_GUIDELINES.md](../CODING_GUIDELINES.md) §4).
- **Строки**: изменённые fork-значения строк library-модулей живут в
  `app/src/main/res/<locale>/yanime_library_strings.xml` (override по имени
  ресурса); новые строки форка остаются в library-файлах дописанными к
  upstream-версии. После upstream-sync можно повторить трансформацию:
  `python3 scripts/upstream/extract_string_overrides.py --dry-run [fork-ref]`.
  Важно: в override переносятся ТОЛЬКО изменённые значения — новые строки
  обязаны остаться в library-модуле, иначе его R-класс их не увидит.
- **Горячие точки конфликтов**: `docs/upstream/hotspots.md` — карта файлов,
  где fork глубоко изменил upstream-код, с правилом разрешения каждого.
- Правки upstream-файлов должны быть минимальными и объяснимыми — они станут
  кандидатами в конфликты при следующем sync.
- Изменения workflow upstream (`android-build.yml`, `unit-tests.yml`) в форке
  заменены на `ci.yml` + `upstream-sync.yml`; upstream-версии не возвращать.

## 4. Ветвление

| Ветка | Назначение |
|---|---|
| `main` | Стабильный форк. Только через PR. |
| `upstream-sync/<дата>-<sha>` | Временная ветка интеграции upstream. Создаётся скриптом/CI, удаляется после merge PR. |
| `feature/*`, `fix/*` | Разработка кастомных фич от `main`. |

## 5. Ручная синхронизация

```bash
scripts/upstream/check.sh     # preflight: чистое дерево, upstream remote, ahead/behind
scripts/upstream/fetch.sh     # git fetch --prune --tags upstream
scripts/upstream/sync.sh      # создаёт upstream-sync/* и делает merge upstream/main
```

`sync.sh` безопасен по умолчанию:

- отказывается работать при грязном дереве или незавершённой git-операции;
- создаёт отдельную ветку — `main` не трогает;
- при конфликтах **останавливается и оставляет merge в процессе** (ничего не
  abort'ит), печатает список конфликтующих файлов;
- при чистом merge запускает `validate.sh` и `report.sh`;
- не пушит без флага `--push`.

После чистого merge:

```bash
git push -u origin upstream-sync/<...>
# открыть PR в main, дождаться зелёного YANIME CI, влить
```

## 6. Разрешение конфликтов

1. `git status` → список `both modified` файлов.
2. Для каждого файла решить: оставить версию форка, взять upstream или слить
   обе. Кастомные фичи YANIME (плеер, шапка, источники) — главные кандидаты.
3. `git add` → `git commit` (завершает merge коммитом).
4. Если разрешение уже встречалось, `rerere` подставит его автоматически —
   статус записанных разрешений: `git rerere status`, `git rerere diff`,
   сброс: `git rerere forget <path>` / `git rerere clear`.
5. Прогнать `scripts/upstream/validate.sh` и `report.sh`, затем PR.

Откат до начала разрешения: `git merge --abort`. После merge-коммита —
`git reset --hard ORIG_HEAD` или revert merge-коммита (не amend/push --force).

## 7. Автоматизация (GitHub Actions)

`.github/workflows/upstream-sync.yml`:

- **Расписание**: каждый понедельник 06:00 UTC + `workflow_dispatch`
  (есть input `dry_run` — только показать diff без merge/push/PR).
- При новых коммитах upstream создаёт `upstream-sync/*`, мержит, пушит,
  открывает PR. В `main` ничего не попадает без ревью.
- При конфликтах — issue с меткой `upstream-sync` и списком файлов
  (повторный запуск добавляет комментарий, а не дублирует issue).
- Идемпотентно: если ветка/PR за эту версию уже существуют — пропускает.
- После push ветки `ci.yml` автоматически собирает проект — PR не будет
  зелёным без успешной сборки.

## 8. Тестирование совместимости

- `scripts/upstream/validate.sh` — `./gradlew :app:compileDebugKotlin`
  (при наличии Android SDK; иначе только проверка тулчейна).
- Релевантные unit-тесты: `./gradlew testDebugUnitTest` или конкретный модуль.
- Успешная сборка ≠ совместимость: после merge проверьте руками ключевые
  кастомные фичи из `README.md` → «Особенности форка».
- Перед крупным рефакторингом — сначала регрессионные тесты на затрагиваемую
  фичу ([CODING_GUIDELINES.md](../CODING_GUIDELINES.md) §2).

## 9. Обслуживание: инвентарь изменений

```bash
python3 scripts/upstream/inventory.py
```

Пересоздаёт `docs/upstream/changes-inventory.json` (машиночитаемый, классы
B/C/D/E/J) и `changes-inventory.md` (сводка + топ churn-файлов). Прогоняйте
после каждого upstream-sync — инвентарь показывает, какие файлы форка
конфликтуют чаще всего.

## 10. Rollback неудачного обновления

- PR не влит → просто закрыть PR и удалить ветку `upstream-sync/*`.
- Ветка влита, но сломано → `git revert -m 1 <merge-commit>` в `main`
  (merge-коммиты ревертятся с `-m 1`), либо revert отдельных коммитов.
- Катастрофический случай → `backup/*`-ветка перед sync (создавайте
  `git branch backup/pre-sync-<ver>` вручную при риске).

## 11. Удаление кастомизаций, которые upstream «догнал»

Если upstream реализовал эквивалентную функцию:

1. Найдите соответствующий коммит(ы) форка: `git log --oneline -- <файлы>`.
2. Сравните поведение, убедитесь что upstream-версия покрывает сценарий.
3. Удалите/откатите кастомный код **отдельным коммитом** `[INTERNAL]` или
   `[BUGFIX]` — не смешивайте с upstream-sync merge.
4. Обновите `README.md`, `docs/changelog/yanime.json`, инвентарь.

## 12. Чего автоматизация НЕ делает

- Не разрешает конфликты (только перечисляет их).
- Не проверяет UI/поведение — только сборку и unit-тесты через `ci.yml`.
- Не деплоит и не публикует релизы.
- Не мержит в `main` — решение всегда за человеком.
