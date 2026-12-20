# Панель разработки YANIME

Публичная read-only панель: [Development dashboard](../site/dashboard/).

## Что отображается

- последние GitHub Actions runs и их реальные conclusion/status;
- открытые pull requests и issues;
- последние опубликованные релизы;
- ссылки на исходные данные GitHub.

Страница не содержит формы ввода и не хранит данные в браузере. Она получает публичные данные GitHub API при открытии и по кнопке обновления. Ошибка API отображается как ошибка, а не как зелёный статус.

## Личные пожелания и приватные TODO

YANIME — публичный репозиторий, поэтому его issues, pull requests, комментарии, Git-история, Actions logs и artifacts нельзя считать приватными.

Для личного backlog предпочтителен отдельный приватный workspace. После подключения Notion можно вести там приватную базу YANIME Backlog: агент сможет искать пожелания, добавлять задачи и поддерживать статусы через подключённую интеграцию. Если Notion не используется, подойдёт отдельный GitHub Project с видимостью **Private**:
1. Открой [свои GitHub Projects](https://github.com/users/MraK0ff/projects).
2. Создай Project и в настройках выставь Visibility = Private.
3. Добавляй идеи как **draft issues** непосредственно в Project. Не конвертируй их в issue публичного репозитория, если в них есть личные или конфиденциальные сведения.
4. Создай поля Status (Inbox / Planned / In progress / Blocked / Done), Priority, Area, Acceptance criteria и Target.
5. Добавляй в приватный Project публичные PR/issues только если сам объект не содержит приватных сведений.

Приватность Project не меняет видимость связанных issues. Приватный Project доступен только пользователям с доступом к нему, но issue из публичного репозитория остаётся публичным. Draft issue, созданный только внутри Project, остаётся элементом самого Project.

Официальная документация:
- [Project visibility](https://docs.github.com/en/issues/planning-and-tracking-with-projects/managing-your-project/managing-visibility-of-your-projects)
- [Draft issues in Projects](https://docs.github.com/en/issues/planning-and-tracking-with-projects/managing-items-in-your-project/adding-items-to-your-project)
- [GitHub Projects](https://docs.github.com/en/issues/planning-and-tracking-with-projects/learning-about-projects/about-projects)

## Публикация

Существующий .github/workflows/pages.yml публикует основной сайт и dashboard в /dashboard/. После merge проверь Settings → Pages → Build and deployment → Source: GitHub Actions. Сайт публичный; не включай публикацию, пока не проверишь весь контент dashboard.

## Ограничения интеграции

Текущий GitHub-инструментарий не предоставляет Projects API. Поэтому автоматическое чтение/изменение приватного backlog агентом пока не включено. До подключения поддерживаемого Project API передавай приватные пожелания через private Project UI и добавляй их в запрос агенту, не публикуя в public issues. Не добавляй PAT/token в репозиторий или страницу.
