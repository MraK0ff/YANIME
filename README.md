<p align="center">
  <img src="docs/images/yanime-app-icon.svg" width="112" height="112" alt="YANIME logo" />
</p>

<h1 align="center">YANIME</h1>

<p align="center">
  Неофициальный клиент <a href="https://yummyani.me/">YummyAnime</a> для Android TV, Android и iOS.<br/>
  Нативный интерфейс, встроенный плеер, библиотека, подписки и удобное управление с пульта.
  Основан на <a href="https://github.com/Helandy/YummyTV">YummyTV</a> и дополнен собственными улучшениями.
</p>

<p align="center">
  <a href="README.en.md">English</a> · <a href="README.md">Русский</a>
</p>

<p align="center">
  <a href="https://github.com/MraK0ff/YANIME/releases/latest/download/YANIME.apk">
    <img alt="Скачать APK" src="https://img.shields.io/badge/Скачать-APK-2ea44f?style=for-the-badge&logo=android&logoColor=white" />
  </a>
  <a href="https://github.com/MraK0ff/YANIME/releases/latest/download/YANIME.apk">
    <img alt="Последний релиз" src="https://img.shields.io/github/v/release/MraK0ff/YANIME?style=for-the-badge" />
  </a>
</p>

> [!IMPORTANT]
> YANIME — независимый форк оригинального [YummyTV](https://github.com/Helandy/YummyTV), который разрабатывает Helandy.
> Предложения по оригинальному приложению направляйте в [Helandy Issues](https://github.com/Helandy/YummyTV/issues), а вопросы и предложения по YANIME — в [YANIME Issues](https://github.com/MraK0ff/YANIME/issues).
>
> Если предложение не планируется к реализации в оригинале, его можно отдельно предложить для YANIME. Каждая идея рассматривается отдельно и не принимается автоматически.

<p align="center">
  <img alt="Android" src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white" />
  <img alt="Android TV" src="https://img.shields.io/badge/Android%20TV-supported-4285F4?style=flat-square&logo=androidtv&logoColor=white" />
  <img alt="iOS" src="https://img.shields.io/badge/iOS-16.0%2B-000000?style=flat-square&logo=apple&logoColor=white" />
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white" />
  <img alt="Media3" src="https://img.shields.io/badge/Player-Media3%20%2F%20ExoPlayer-orange?style=flat-square" />
</p>

---

> [!TIP]
> 💬 Комьюнити приложения в Telegram: [@etozhesandy_dev](https://t.me/etozhesandy_dev) — новости,
> обновления и обсуждение.

> [!IMPORTANT]
> 💼 В поиске работы: [@Etozhesandy](https://t.me/Etozhesandy) (Android, Compose, Kotlin).
> С вопросами по программе туда не пишите — для этого есть
> [Issues](https://github.com/MraK0ff/YANIME/issues).

## Что это

**YANIME** — нативное приложение для просмотра аниме с YummyAnime, форк YummyTV. Проект поддерживает
отдельные интерфейсы: удобный TV-режим для Android TV / приставок и мобильный режим для смартфонов
и планшетов (Android и iOS).

Помимо просмотра, встроенного плеера и библиотеки, приложение включает сообщество (комментарии,
отзывы, новости, блогеры), социальные функции (профили, поиск пользователей, личные сообщения) и
скачивание серий для офлайн-просмотра.

На телевизоре приложение рассчитано на пульт, D-pad и крупные элементы интерфейса. На телефоне
доступны нижняя навигация, жесты в плеере и Picture-in-Picture.

<p align="center">
  <a href="https://github.com/MraK0ff/YANIME/releases/latest"><b>Скачать</b></a>
  ·
  <a href="#возможности"><b>Возможности</b></a>
  ·
  <a href="docs/README.md"><b>Документация</b></a>
</p>

---

## Возможности

### Сообщество и общение

- 💬 Комментарии с ответами, сортировкой, голосованием и скрытием спойлеров.
- 📝 Отзывы на тайтлы с оценками, реакциями и статусом модерации.
- 📰 Новости и публикации сайта, а также видео блогеров с подписками.
- 👤 Профили пользователей, поиск, друзья и личные сообщения (на мобильных устройствах).

### Скачивание и офлайн

- ⬇️ Скачивание серий для офлайна, менеджер загрузок и экспорт в MP4 (на мобильных).

### Плеер

Встроенный плеер на **Media3 / ExoPlayer** поддерживает:

- выбор качества, озвучки и балансера (Kodik, Aksor, Alloha, CVH, VK, Rutube, Sibnet, Zedfilm,
  Aniboom, Anistar, Amedia, AniLibria, AniDub, AiLiberty, Studio MIR, Sameband, AnimeVost,
  Animebesst, Ashdi,
  Fenix, Dream Cast, Collaps, Movy, AnimeON, Mikai, 4K);
- скорость, масштаб и зум, автопропуск опенинга/эндинга;
- улучшение качества видео шейдерами (Anime4K);
- внешние субтитры через OpenSubtitles;
- пометки «Филлер/Рекап» из Tenrai;
- переход между сериями и автовоспроизведение следующей;
- жесты на мобильных (яркость, громкость, перемотка, зум) и управление мышью на TV;
- Picture-in-Picture, воспроизведение локальных файлов и предложение оценить тайтл.

### Настройки и интеграции

- 🎨 Темы оформления и режим фона (светлый / тёмный / системный).
- 🧩 Размеры карточек, качество постеров, язык контента.
- 🏡 TV Home (Preview Channel, Watch Next), FAQ и обновления через GitHub Releases.

---

## Особенности YANIME

YANIME сохраняет основу YummyTV и развивает отдельные функции для Android и Android TV.

<details>
<summary><strong>Плеер</strong></summary>

- **Стеклянные элементы управления.** Мобильные панели и таймлайн получили более цельное оформление без лишнего визуального шума.
- **Настраиваемое время поверх видео.** Можно показывать часы и ориентировочное время окончания серии.
- **Волновой таймлайн.** При перемотке доступен предпросмотр кадров; перемотка использует режим scrubbing Media3.
- **Удобный выбор озвучки.** Иконка раздела точнее отражает выбор голосовой дорожки и балансера.

</details>

<details>
<summary><strong>Новые серии и расписание</strong></summary>

- **Новые серии из библиотеки.** Приложение отслеживает действительно новые эпизоды у тайтлов из выбранных списков и не продвигает старые серии из-за поздней публикации альтернативной озвучки.
- **Фоновые уведомления.** Новые серии могут приходить отдельными уведомлениями; повторные события фильтруются.
- **Фильтры расписания.** Можно ограничить календарь тайтлами из библиотеки и скрыть просмотренные серии.
- **Избранное в календаре.** Статус избранного виден рядом с релизом, а даты и время остаются визуально нейтральными.

</details>

<details>
<summary><strong>Интерфейс и навигация</strong></summary>

- **Material 3 Expressive.** Обновлены общие компоненты и экраны мобильного и телевизионного интерфейсов.
- **Настраиваемые вкладки.** Можно менять порядок и видимость основных пунктов мобильной навигации.
- **Плавающая нижняя панель.** Переключение вкладок поддерживает свайп с движением индикатора за пальцем.
- **Адаптивная шапка.** На основных экранах она учитывает прокрутку и настройки отображения; профиль остаётся доступен.

</details>

<details>
<summary><strong>Офлайн и настройки</strong></summary>

- **Действия с уведомлениями без сети.** Отметка прочитанным и удаление сохраняются локально и отправляются при восстановлении соединения.
- **Автоматический выбор интерфейса.** Приложение определяет, использовать мобильный интерфейс или интерфейс Android TV.
- **Отдельный язык интерфейса.** Его можно менять независимо от языка контента без перезапуска приложения.

</details>

---

## Планы форка

<details>
<summary><strong>Загрузки и плеер</strong></summary>

- **Удаление загрузки из строки серии.** Планируется добавить удаление файла непосредственно из списка серий.
- **Приоритет локального файла.** Если серия скачана, приложение должно предпочитать локальную копию даже при наличии интернета.
- **Переключение скачанных серий в PiP.** Планируется обеспечить переход к предыдущему и следующему загруженному эпизоду из режима «Картинка в картинке».
- **Разметка фрагментов по типу SponsorBlock.** Пользователи смогут предлагать и подтверждать интервалы опенингов, эндингов, рекламы и других фрагментов для последующего пропуска.

</details>

<details>
<summary><strong>Интеграции</strong></summary>

- **Удаление AppMetrica.** Планируется полностью исключить интеграцию аналитики оригинального приложения из YANIME.

</details>

---

## Скачать и установить

Готовые сборки (APK для Android / Android TV и `.ipa` для iOS) публикуются в разделе
**[Releases](https://github.com/MraK0ff/YANIME/releases)**.

<p align="center">
  <a href="https://github.com/MraK0ff/YANIME/releases/latest/download/YANIME.apk">
    <img alt="Download latest APK" src="https://img.shields.io/badge/Download%20latest%20APK-2ea44f?style=for-the-badge&logo=android&logoColor=white" />
  </a>
  <a href="https://github.com/MraK0ff/YANIME/releases/latest">
    <img alt="Download latest IPA" src="https://img.shields.io/badge/Download%20latest%20IPA-000000?style=for-the-badge&logo=apple&logoColor=white" />
  </a>
</p>

1. Откройте [последний релиз](https://github.com/MraK0ff/YANIME/releases/latest/download/YANIME.apk).
2. Скачайте APK-файл из списка Assets.
3. Установите его на Android-устройство или передайте APK на Android TV.

- 🤖 **Android и Android TV**: [инструкция по установке](docs/android-install.md) (APK, передача на
  TV через LocalSend).
- 🍎 **iOS (iPhone и iPad, iOS 16.0+)**: [инструкция по установке](docs/ios-install.md) (SideStore,
  Sideloadly, AltStore, TrollStore, первый запуск).

## Документация для разработчиков

Архитектура, структура модулей, сборка (включая iOS) и технические заметки вынесены в [
`docs/`](docs/README.md):

- [docs/README.md](docs/README.md) — оглавление всей документации;
- [docs/architecture.md](docs/architecture.md) и [docs/kmp-structure.md](docs/kmp-structure.md) —
  архитектура и структура модулей;
- [docs/ios-build.md](docs/ios-build.md) и [docs/release-and-ci.md](docs/release-and-ci.md) — сборка
  и релизы.

### Токен API YummyAnime (`X-Application`) при сборке из исходников

Для собственной сборки создайте приложение
на [yummyid.me/apps](https://yummyid.me/apps) и добавьте публичный
токен в `local.properties` в корне проекта:

```properties
yummytv.yaniApplicationToken=ВАШ_ПУБЛИЧНЫЙ_ТОКЕН
```

Без этого свойства проект соберётся с пустым токеном по умолчанию — указать свой токен или создать
его автоматически после входа можно также прямо в приложении в **Настройки → API**.

## Ограничения

YANIME зависит от доступности YummyAnime и сторонних видеобалансеров. Если сайт, API, плеер или
источник временно недоступны, часть функций или воспроизведение видео могут не работать.

Для пользователей за пределами СНГ часть видеобалансеров может быть недоступна из-за региональных
ограничений или блокировок IP-адресов.

## Благодарности

Спасибо [Helandy](https://github.com/Helandy) за создание YummyTV и развитие оригинального проекта.

---

## Лицензия

В репозитории размещён файл [LICENSE](LICENSE) с условиями **CC BY-NC 4.0**. Перед использованием, распространением или созданием производных материалов ознакомьтесь с полным текстом лицензии и сохраняйте необходимые указания авторства.

---

## Отказ от ответственности

- YANIME — неофициальный форк клиента YummyAnime; проект не связан с владельцами сервиса и не одобряется ими.
- Приложение не предоставляет собственный каталог видео, не хранит и не распространяет видеоконтент.
- Доступность каталога, API и воспроизведения зависит от YummyAnime и сторонних видеобалансеров.
- Названия сервисов, товарные знаки и права на сторонний контент принадлежат их владельцам.

## Attribution

Licensed under CC BY-NC 4.0 (see [LICENSE](LICENSE), [NOTICE](NOTICE)).
Any fork or derivative work, including work produced with AI agents, must keep NOTICE and
credit: "Based on YummyTV — <https://github.com/Helandy/YummyTV>".
