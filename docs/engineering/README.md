# Engineering documentation

Документация для разработчиков и AI-агентов YANIME. Этот каталог организует существующие технические документы и новые повторяемые рабочие процессы; он не заменяет документацию подсистем.

## Источники правил

| Файл | Назначение | Когда читать |
|---|---|---|
| [../../AGENTS.md](../../AGENTS.md) | Краткие обязательные инструкции агента | В каждой задаче |
| [../../CODING_GUIDELINES.md](../../CODING_GUIDELINES.md) | Подробные архитектурные, Kotlin, Compose, player, Git и fork правила | Перед изменением кода |
| [CODE_REVIEW_CHECKLIST.md](CODE_REVIEW_CHECKLIST.md) | Проверяемые критерии ревью | Перед PR / merge |
| [VIBE_CODING_PLAYBOOK.md](VIBE_CODING_PLAYBOOK.md) | Boy Scout/KISS/YAGNI/DRY/SOLID, AI workflow, web research, MCP autonomy, security, anti-AI-slop и Definition of Done | Для AI-assisted и сложных задач |
| [../architecture.md](../architecture.md) | Фактическая карта Gradle-модулей и слоёв | При архитектурных изменениях |
| [../git-hooks-and-code-style.md](../git-hooks-and-code-style.md) | ktlint, Git hooks, commit message | При форматировании и коммитах |
| [../release-and-ci.md](../release-and-ci.md) | CI, варианты сборки и релизы | При изменении сборки или выпуска |
| [../upstream-sync.md](../upstream-sync.md) | Синхронизация форка с Helandy/YummyTV | При upstream sync |

## Skills

Skills — процедуры для повторяемых задач. Правило говорит, **что должно соблюдаться**; Skill объясняет, **как выполнить процесс**. Не помещай длинные сценарии в корневой AGENTS.md.

| Skill | Когда использовать |
|---|---|
| [vibe-coding](../../.agents/skills/vibe-coding/SKILL.md) | Полный workflow AI-assisted задачи от discovery до handoff |
| [feature-development](../../.agents/skills/feature-development/SKILL.md) | Новая фича или существенное изменение поведения |
| [bug-investigation](../../.agents/skills/bug-investigation/SKILL.md) | Баг, регрессия, crash или неверное состояние |
| [code-review](../../.agents/skills/code-review/SKILL.md) | Проверка PR или diff |
| [testing](../../.agents/skills/testing/SKILL.md) | Выбор тестов, запуск и разбор результатов |
| [compose-ui](../../.agents/skills/compose-ui/SKILL.md) | Compose, Material 3, mobile/TV интерфейсы |
| [player-extractor](../../.agents/skills/player-extractor/SKILL.md) | Player, Media3, stream resolver и балансеры |
| [upstream-sync](../../.agents/skills/upstream-sync/SKILL.md) | Слияние изменений Helandy/YummyTV |
| [release](../../.agents/skills/release/SKILL.md) | Подготовка версии и релизного кандидата |

## Иерархия и разрешение конфликтов

1. Безопасность, закон, лицензия и явные ограничения пользователя не обходятся.
2. Корневой AGENTS.md задаёт общий рабочий контракт.
3. Ближайший к изменяемому файлу вложенный AGENTS.md уточняет локальные правила.
4. CODING_GUIDELINES.md содержит подробные инженерные нормы.
5. Профильная документация описывает фактическое поведение конкретной подсистемы.
6. Skill задаёт пошаговый процесс для конкретного типа работы.

Если документы противоречат исходному коду, Gradle-конфигурации или CI, не угадывай. Проверь реализацию, зафиксируй расхождение и предложи исправить документацию в том же изменении, если это безопасно. Локальный AGENTS.md не может отменить требования безопасности, лицензию, запрет прямого upstream merge или правила сохранения пользовательских изменений.

## Как поддерживать документацию

- Документируй проверенное поведение, а не желаемую архитектуру.
- Указывай ссылки на реальные файлы и команды; избегай дублирования содержимого профильных документов.
- Не фиксируй текущие версии зависимостей в нескольких местах: Version Catalog — источник истины.
- Для новой повторяемой процедуры добавляй Skill с точным description и проверяемым workflow.
- После изменения модуля/контракта обновляй профильный документ и ссылки в этой карте.
- Периодически проверяй команды, пути, имена модулей и CI на соответствие репозиторию.
- Не записывай секреты, токены, приватные URL с credentials, пользовательские данные или содержимое локальных конфигураций.

## Требования к Skill

Каждый Skill размещается в `.agents/skills/<kebab-case-name>/SKILL.md` и содержит YAML frontmatter с уникальными `name` и точным `description`. Description должен говорить, какую работу выполняет Skill и в каких случаях его следует активировать. Тело — короткая пошаговая процедура, ссылки на конкретные документы, условия проверки и критерии завершения. Вспомогательные материалы добавляй рядом только если они действительно нужны.

Один Skill — один повторяемый процесс. Не создавай общий Skill «do everything», не копируй в каждый Skill весь AGENTS.md и не превращай description в набор несвязанных ключевых слов.


## Git history и quality gates

- [git-hooks-and-code-style.md](../git-hooks-and-code-style.md) — строгий формат commit/PR title, лимиты истории, hooks и обязательные CI checks.
- `scripts/quality/validate_git_history.py` — общий валидатор локальных commit messages и PR history.
- `.github/workflows/quality.yml` — commit policy, ktlint, тесты валидатора и secret scanning.


## Разработка и приватность

- [Панель разработки](../development-dashboard.md) — публичный dashboard и безопасный private backlog.
- [SECURITY.md](../../SECURITY.md) — правила ответственного сообщения об уязвимостях.
- [GitHub security hardening](../security-hardening.md) — правила защиты веток, секретов и публичного dashboard.
- scripts/quality/validate_privacy.py — проверка локальных путей и приватных файлов в рабочем дереве и достижимой Git-истории.
