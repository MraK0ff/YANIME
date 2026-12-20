# Code review checklist — YANIME

Используй этот список для ревью diff/PR. Проверяй только применимые пункты, но не пропускай критические риски. Сначала сообщай о дефектах, затем о maintainability и стиле.

## 1. Корректность и регрессии
- [ ] Изменение соответствует задаче и acceptance criteria.
- [ ] Исправлена первопричина, а не замаскирован симптом.
- [ ] Обработаны loading / empty / success / error / retry / offline состояния, если применимо.
- [ ] Проверены nullable, boundary, duplicate request, cancellation и race conditions.
- [ ] Нет изменения публичного поведения вне заявленного scope.

## 2. Архитектура и модули
- [ ] Направление зависимостей соответствует docs/architecture.md.
- [ ] Domain остаётся чистым JVM; Data не протекает в Presentation/UI.
- [ ] Нет core -> feature, циклических или случайных межфичевых зависимостей.
- [ ] DTO, domain, storage и UI models разделены; mapping находится в mapper.
- [ ] Переиспользованы существующие контракты и компоненты; новая абстракция оправдана.

## 3. Kotlin и concurrency
- [ ] API, package, visibility и call sites проверены по объявлениям.
- [ ] Нет ненужных !!, unsafe casts, broad suppressions или swallowed exceptions.
- [ ] Structured concurrency соблюдена; CancellationException не проглатывается.
- [ ] Нет тяжёлой работы на Main; Flow dispatcher/buffering/error policy осознанны.
- [ ] Retry, timeout, cache и session lifecycle не изменены случайно.

## 4. Compose и UX
- [ ] Бизнес-логика не перенесена в composable.
- [ ] Нет side effects во время композиции; effect keys корректны.
- [ ] Используются токены core:designsystem, а не локальные дубликаты.
- [ ] Lazy keys стабильны и уникальны; contentType отражает реальную структуру.
- [ ] Проверены recomposition, state restoration, loading/error/empty.
- [ ] Mobile и TV варианты проверены отдельно.
- [ ] TV D-pad focus, focus restoration, back navigation и TalkBack не сломаны.
- [ ] Анимации учитывают системное отключение анимаций; контраст и доступность сохранены.

## 5. Player и streaming (если затронуты)
- [ ] PlayerMediaSessionService остаётся владельцем ExoPlayer; UI взаимодействует через MediaController.
- [ ] PlayerViewModel не получает прямую ответственность за ExoPlayer.
- [ ] Проверены stream resolving, headers, quality, source behavior, retry и cancellation.
- [ ] Смена серии/озвучки/балансера не теряет последний рабочий поток.
- [ ] Учтены PiP, Cast, audio focus, lifecycle, Activity recreation и background/foreground.
- [ ] Extractor соблюдает общий контракт и не дублирует инфраструктуру.
- [ ] Provider-specific docs обновлены, если изменилось реальное поведение.

## 6. Data, offline и security
- [ ] Сохранена совместимость Room/DataStore и миграции безопасны.
- [ ] Offline-first cache, pending mutations и retry не нарушены.
- [ ] Внешние данные валидируются; ошибки и частичные ответы обрабатываются.
- [ ] Нет секретов, персональных данных в логах, небезопасных разрешений или новых лишних привилегий.
- [ ] Новые зависимости проверены и заведены через Version Catalog.

## 7. Тесты и проверки
- [ ] Добавлен regression test для исправленного дефекта, если логика тестируема.
- [ ] Проверены позитивные, негативные и граничные сценарии.
- [ ] Тесты не ослаблены и не удалены ради зелёного CI.
- [ ] Запущены релевантные Gradle-задачи; результаты подтверждены.
- [ ] Не заявлены проверки, которые фактически не запускались.

## 8. Fork, upstream и пользовательская документация
- [ ] Изменение не затирает fork-функциональность и не делает upstream sync сложнее без необходимости.
- [ ] Не выполнен прямой merge upstream в main.
- [ ] LICENSE, NOTICE и атрибуция сохранены.
- [ ] README/README.en, changelog и профильные docs согласованы с реальным поведением.
- [ ] Коммит использует допустимый тег и стиль проекта.

## Формат результата ревью

Для каждого finding укажи:
1. Severity: Blocker / High / Medium / Low.
2. Файл и строку (если доступно).
3. Конкретный сценарий отказа или регрессии.
4. Почему текущая реализация приводит к проблеме.
5. Минимальный вариант исправления.

Не выдавай предположения за подтверждённые дефекты. Если проблем не найдено, укажи проверенные области и ограничения ревью.


## 9. Git history и PR hygiene
- [ ] PR title и каждый commit subject соответствуют строгому формату YANIME `[TAG] Конкретное описание`.
- [ ] Используются только разрешённые теги; нет Conventional Commits, WIP, generic titles или служебных fixup/squash commits.
- [ ] Не более 5 логических коммитов; нет merge commits в feature branch.
- [ ] Один коммит соответствует одному законченному результату; независимые изменения не смешаны.
- [ ] Diff ограничен задачей; превышение size limits обосновано label и описанием.
- [ ] Локальные hooks установлены, CI Commit policy / Code quality / Secret scan / Build checks завершились успешно.
- [ ] Проверен полный diff; нет случайного churn и не относящихся к задаче изменений.
