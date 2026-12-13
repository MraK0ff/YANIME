# Карта конфликтов YANIME ↔ upstream

Форк намеренно глубоко изменяет upstream-код: ~620 файлов класса B
(modified upstream). Полностью убрать fork-правки из upstream-файлов
невозможно без потери функционала — этот документ фиксирует, **где**
будут конфликты и **как** их разрешать.

## Методология

Реальный конфликт возникает только там, где **обе стороны изменили одни и те
же строки**. Поэтому риск считается не по факту изменения файла, а по формуле:

```
conflict_risk = (коммиты upstream за 6 мес.) × (строки upstream, удалённые/изменённые форком)
```

- Файлы, где форк **только добавляет** строки (removed = 0), git сливает
  автоматически — подавляющее большинство из 620 файлов.
- Пересчёт: `python3 scripts/upstream/inventory.py` → таблица «Топ-30 по риску»
  в `changes-inventory.md`.

## Уже снятые источники конфликтов

| Мера | Эффект |
|---|---|
| Строки library-модулей → `app/.../yanime_library_strings.xml` | Library `strings.xml` = upstream + fork-added в конце; изменённые значения (~185) — в app override. Upstream-правки существующих строк больше не конфликтуют; конфликты возможны только при правке тех же upstream-строк, которые форк добавил (редко). Скрипт: `scripts/upstream/extract_string_overrides.py` |
| `yummytv.applicationId` вместо `yanime.applicationId` | `gradle.properties`, `app/build.gradle.kts`, `baselineprofile/build.gradle.kts` читают upstream-ключ; baselineprofile идентичен upstream. Возвращены inert-флаги `yummytv.source.*=true` |

## Оставшиеся горячие точки (топ по риску)

Разрешение: сохранять fork-функциональность, переносить на неё upstream-изменения.
Никогда не выбирать «ours/theirs» целиком для этих файлов.

| Файл | Upstream/6мес | Удалено форком | Что менял форк | Стратегия при конфликте |
|---|---:|---:|---|---|
| `MobileNativePlayer.kt` | 77 | 229 | Полный реворк мобильного плеера: свои панели, glass-стиль, источники, time display | Самый конфликтный файл. Сначала понять upstream-изменение (часто lifecycle/track/gesture), портировать в fork-структуру вручную |
| `PlayerViewModel.kt` | 117 | 85 | External streams (`externalStreamHeaders`, `isExternalStream`), `DubbingBalancerSelected`, замена adaptive-quality потока | Upstream-улучшения quality/retry переносить в fork-ветки `isExternalStream`; upstream-only фичи (raiseMasterCeiling и пр.) оценить на актуальность |
| `DetailsMobileScreen.kt` | 32 | 194 | Реворк экрана деталей: relations, trailers, banner height | Портировать upstream-изменения в fork-layout |
| `README.md` | 26 | 233 | README форка (YANIME-брендинг, особенности) | Конфликты текстовые; upstream README не переносить — ведём свой |
| `SettingsViewModel/State/Analytics` | ~90 | ~100 | Категории настроек YANIME, проверка обновлений yani | Fork-поля добавлять рядом с upstream-изменениями; upstream-секции переносить |
| `gradle.properties` | 136 | ~10 | JVM args, applicationId=app.yanime | После выравнивания ключей конфликты только в значениях — решать в пользу fork-значений |
| `MobilePlayerOverlay/TopBar/BalancerSheet/ProgressRow` | ~13–60 | ~300 | Реворк overlay-контролов плеера | То же, что MobileNativePlayer |
| `ScheduleViewModel.kt` | 18 | 74 | Перестройка timeline, фильтры библиотеки | Сохранять fork-фильтры + портировать upstream-логику расписания |
| `TvExoPlayerView.kt`, `TvPlayerPanelsHost.kt` | ~70/20 | ~70 | TV-плеер: свои панели, time overlay | Портировать upstream-изменения TV UI |
| `DataStoreSettingsStore.kt` | 46 | 29 | Новые ключи/категории настроек fork | Аддитивно — конфликты редки; upstream-методы добавлять рядом |
| `AndroidManifest.xml` | 33 | 35 | Receiver'ы, сервисы, deep links форка | Объединять обе стороны аккуратно (permissions/services не терять) |
| `MobileMainGraph/Scaffold/NavigationBar` | ~33 | ~150 | Шапка, FAB, overlay-навигация, свои табы | Fork-навигация — единая система; upstream-изменения маршрутов портировать вручную |

## Общее правило для sync

1. Файлы вне топ-30 рискуют слабо — merge пройдёт автоматически.
2. В файлах из таблицы сначала смотрите `git log upstream/main -- <file>`
   с merge-base: что именно поменял upstream, затем портируйте в fork-логику.
3. Если upstream добавил целую фичу, которой у форка нет — переносите её
   как новый код (часто это класс C — бесконфликтно).
4. Если форк удалил upstream-код намеренно (заменил своей реализацией) —
   убедитесь, что upstream не добавил туда критичный фикс после merge-base.
