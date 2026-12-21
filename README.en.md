<p align="center">
  <img src="docs/images/yanime-app-icon.svg" width="128" height="128" alt="YANIME logo" />
</p>

<h1 align="center">YANIME</h1>

<p align="center">
  An unofficial <a href="https://yummyani.me/">YummyAnime</a> client for Android TV and Android.<br/>
  Native UI, built-in player, library, subscriptions, and remote-friendly TV navigation.
</p>

<p align="center">
  <a href="README.md">Русский</a> · <a href="README.en.md">English</a>
</p>

<p align="center">
  <a href="https://github.com/MraK0ff/YANIME/releases/latest/download/YANIME.apk">
    <img alt="Download APK" src="https://img.shields.io/badge/Download-APK-2ea44f?style=for-the-badge" />
  </a>
  <a href="https://github.com/MraK0ff/YANIME/releases/latest/download/YANIME.apk">
    <img alt="Latest release" src="https://img.shields.io/github/v/release/MraK0ff/YANIME?style=for-the-badge" />
  </a>
  <a href="https://github.com/MraK0ff/YANIME/releases">
    <img alt="Total downloads" src="https://img.shields.io/github/downloads/MraK0ff/YANIME/total?style=for-the-badge" />
  </a>
  <a href="https://github.com/MraK0ff/YANIME/stargazers">
    <img alt="GitHub stars" src="https://img.shields.io/github/stars/MraK0ff/YANIME?style=for-the-badge" />
  </a>
</p>

<p align="center">
  <img alt="Android" src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white" />
  <img alt="Android TV" src="https://img.shields.io/badge/Android%20TV-supported-4285F4?style=flat-square&logo=androidtv&logoColor=white" />
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white" />
  <img alt="Media3" src="https://img.shields.io/badge/Player-Media3%20%2F%20ExoPlayer-orange?style=flat-square" />
</p>

---

> [!TIP]
> 💬 App community on Telegram: [@etozhesandy_dev](https://t.me/etozhesandy_dev) — news, updates,
> and discussion.

> [!IMPORTANT]
> 💼 Open to work: [@Etozhesandy](https://t.me/Etozhesandy) (Android, Compose, Kotlin).
> Please don't message there with app questions — use
> [Issues](https://github.com/MraK0ff/YANIME/issues) instead.

## What is YANIME?

**YANIME** is a native Android app for watching anime from YummyAnime. The project includes two
separate experiences: a TV-first interface for Android TV / set-top boxes and a mobile interface for
Android phones.

Beyond streaming, the built-in player, and the library, the app includes community features
(comments, reviews, news, bloggers), social features (profiles, user search, direct messages), and
episode downloads for offline viewing.

On TV, the app is designed for remote control, D-pad navigation, and large UI elements. On mobile,
it supports bottom navigation, player gestures, and Picture-in-Picture.

<p align="center">
  <a href="https://github.com/MraK0ff/YANIME/releases/latest/download/YANIME.apk"><b>Download APK</b></a>
  ·
  <a href="#screenshots"><b>Screenshots</b></a>
  ·
  <a href="#features"><b>Features</b></a>
  ·
  <a href="#for-developers"><b>For developers</b></a>
</p>

---

## Screenshots

### Android TV

<div align="center">
<table align="center">
  <tr>
    <td align="center"><b>Home</b></td>
    <td align="center"><b>Title details</b></td>
    <td align="center"><b>Top</b></td>
  </tr>
  <tr>
    <td align="center"><img src="site/screenshots/tv/home.webp" width="420" alt="Home" /></td>
    <td align="center"><img src="site/screenshots/tv/details.webp" width="420" alt="Title details" /></td>
  </tr>
  <tr>
    <td align="center"><b>Episodes</b></td>
    <td align="center"><b>Balancers</b></td>
    <td align="center"><b>Viewing order</b></td>
  </tr>
  <tr>
    <td align="center"><img src="site/screenshots/tv/episodes.webp" width="420" alt="Episodes" /></td>
    <td align="center"><img src="site/screenshots/tv/viewing-order.webp" width="420" alt="Viewing order" /></td>
  </tr>
  <tr>
    <td align="center"><b>Catalog</b></td>
    <td align="center"><b>Library</b></td>
  </tr>
  <tr>
    <td align="center"><img src="site/screenshots/tv/catalog.webp" width="420" alt="Catalog" /></td>
    <td align="center"><img src="site/screenshots/tv/library.webp" width="420" alt="Library" /></td>
  </tr>
  <tr>
    <td align="center"><b>Collections</b></td>
    <td align="center"><b>Schedule</b></td>
  </tr>
  <tr>
    <td align="center"><img src="site/screenshots/tv/collections.webp" width="420" alt="Collections" /></td>
    <td align="center"><img src="site/screenshots/tv/schedule.webp" width="420" alt="Schedule" /></td>
  </tr>
</table>
</div>

<p align="center">
  <b>Player</b><br/>
  <img src="site/screenshots/tv/player.webp" width="640" alt="TV player screen" />
</p>

### Android Mobile

<div align="center">
<table align="center">
  <tr>
    <td align="center"><b>Home</b></td>
    <td align="center"><b>Title page</b></td>
    <td align="center"><b>Top</b></td>
    <td align="center"><b>Library</b></td>
  </tr>
  <tr>
    <td align="center"><img src="site/screenshots/mobile/home.webp" width="260" alt="Home" /></td>
    <td align="center"><img src="site/screenshots/mobile/details.webp" width="260" alt="Title details" /></td>
    <td align="center"><img src="site/screenshots/mobile/title-info.webp" width="260" alt="Title information" /></td>
  </tr>
  <tr>
    <td align="center"><b>Voice tracks</b></td>
    <td align="center"><b>Catalog</b></td>
    <td align="center"><b>Community</b></td>
  </tr>
  <tr>
    <td align="center"><img src="site/screenshots/mobile/voices.webp" width="260" alt="Voice tracks" /></td>
    <td align="center"><img src="site/screenshots/mobile/catalog.webp" width="260" alt="Catalog" /></td>
    <td align="center"><img src="site/screenshots/mobile/community.webp" width="260" alt="Community" /></td>
  </tr>
  <tr>
    <td align="center"><b>Episodes</b></td>
    <td align="center"><b>Downloads</b></td>
    <td align="center"><b>Profile</b></td>
    <td align="center"><b>Balancers</b></td>
  </tr>
  <tr>
    <td align="center"><img src="site/screenshots/mobile/downloads.webp" width="260" alt="Downloads" /></td>
    <td align="center"><img src="site/screenshots/mobile/profile.webp" width="260" alt="Profile" /></td>
    <td align="center"><img src="site/screenshots/mobile/player-settings.webp" width="260" alt="Player settings" /></td>
  </tr>
</table>
</div>

<p align="center">
  <b>Player</b><br/>
  <img src="site/screenshots/mobile/player.webp" width="640" alt="Mobile player screen" />
</p>

---

## Features

### Interface

- 📺 Separate interfaces for Android TV and Android Mobile.
- 🎮 Remote, D-pad, and touch navigation.
- 🏠 Home screen with collections and quick continue watching.
- 🔎 Catalog search with filters (genre, type, status, year, season, rating, sorting), plus search by
  studio and director.
- 🏆 Top anime series and movies, and the episode release schedule.
- 🖼️ Poster and screenshot viewer inside the app.

### Library and account

- 🔐 YummyAnime account login.
- 📚 Library sections: continue watching, favorites, watching, planned, completed, postponed, and
  dropped.
- 🔔 Subscriptions for new episodes from selected voice-over teams, with a prompt to subscribe to
  ongoing titles.
- ⭐ Favorites, user lists, and ratings.
- 📄 Title page: description, ratings, episodes with titles, trailers, similar titles, viewing order,
  screenshots, collections, and a countdown to the next episode.

### Community and social

- 💬 Comments with replies, sorting, voting, and spoiler hiding.
- 📝 Title reviews with ratings, reactions, and moderation status.
- 📰 Site news and publications, plus blogger videos with subscriptions.
- 👤 User profiles, search, friends, and direct messages (on mobile).

### YANIME-specific improvements

- **Expressive player UI:** refined glass-style mobile controls, configurable on-screen clock and episode end time, a wavy timeline with frame previews and a 10-second seek step, and direct remote Play/Pause handling.
- **Voice-over balancers everywhere:** the balancer picker works on both mobile and TV, including per-track balancer selection.
- **External playback:** opening video from other apps shows a clean player screen without technical titles or false quality labels.
- **Smarter episode tracking:** new episodes are matched against selected library lists; late uploads of already available episodes do not create false new-release entries. "Continue · Episode N" opens the episode list focused on the right episode instead of starting playback immediately.
- **Schedule controls:** filter releases by library membership, hide watched episodes, and see favorite status.
- **Background notifications:** new-episode notifications are scheduled locally, while notification actions can be queued offline and synchronized later.
- **Multi-account:** several YummyAnime accounts with switching and data isolation; messages update in real time over WebSocket with a REST fallback.
- **Custom mobile navigation:** reorder or hide tabs, choose between classic / pill / floating bar styles, pick a tab-switch animation, hide the header on scroll, and switch destinations with a swipe gesture.
- **Seasonal decorations:** Halloween and New Year themes dress up the UI — garlands, snowfall, themed launcher icons, avatar wreaths, and accent colors that adapt to the active tab and bar style.
- **Material 3 Expressive:** shared mobile and TV components follow the updated design system.

## Downloads and offline

- ⬇️ Download episodes for offline viewing, a download manager, and MP4 export (on mobile).

### Player

The built-in player is based on **Media3 / ExoPlayer** and supports:

- quality, voice-over, and balancer selection (Kodik, Aksor, Alloha, CVH, VK, Rutube, Sibnet,
  Zedfilm, Aniboom, Anistar, Amedia, AniLibria, AniDub, AiLiberty, Studio MIR, Sameband, AnimeVost, Animebesst, Ashdi,
  Fenix, Dream Cast, Collaps, Movy, AnimeON, Mikai, 4K);
- playback speed, scale and zoom, and automatic opening/ending skip;
- video quality enhancement with shaders (Anime4K);
- external subtitles via OpenSubtitles;
- "Filler/Recap" episode marks from Tenrai;
- previous/next episode navigation and auto-play of the next episode;
- mobile gestures (brightness, volume, seeking, zoom) and mouse control on TV;
- Picture-in-Picture, local file playback, and a rating suggestion after watching.

### Settings and integrations

- 🎨 App themes and background mode (light / dark / system).
- 🧩 Card sizes, poster quality, and content language.
- 🏡 TV Home (Preview Channel, Watch Next), FAQ, and GitHub Releases updates.

---

## Download

The latest version is available on **GitHub Releases**:

<p align="center">
  <a href="https://github.com/MraK0ff/YANIME/releases/latest/download/YANIME.apk">
    <img alt="Download latest APK" src="https://img.shields.io/badge/Download%20latest%20APK-2ea44f?style=for-the-badge&logo=android&logoColor=white" />
  </a>
</p>

Download the APK, transfer it to your Android TV, set-top box, or Android device, and open the file
to install it.

### How to install on Android TV

The easiest way to transfer the APK to a TV is [LocalSend](https://localsend.org/):

1. Install LocalSend on your phone or computer.
2. Install LocalSend on Android TV.
3. Connect both devices to the same Wi-Fi network.
4. Send the APK to your TV.
5. Open the APK on TV and allow installation from this source if Android asks for confirmation.

---

## For developers

The project is built with Kotlin and a modular architecture.

### Structure

- `core/*` — shared systems: navigation, design system, network, storage, settings, updates, deep
  links, analytics, and TV integrations.
- `feature/*` — user scenarios: main, home, search, top, library, details, player, settings,
  account, collection, schedule, plus comments, reviews, posts, bloggers, messages, video-download,
  faq, pages, watching, and commonScreen.
- `ui-tv` and `ui-mobile` — separate UI modules for TV and mobile devices.

## Limitations

YANIME depends on YummyAnime and third-party video balancers. If the website, API, player, or
source is temporarily unavailable, some features or video playback may not work.

For users outside CIS countries, some video balancers may be unavailable due to regional
restrictions or IP blocks.

---

## ☕ Support the project

YANIME is developed and maintained independently.

If you enjoy using the app and want to support its future development:

[![Support on Boosty](https://img.shields.io/badge/Support%20on-Boosty-orange?style=for-the-badge)](https://boosty.to/etozhesandy)

You can also support the project for free:

* ⭐ **Star the repository** — it helps others discover the project
* 🐞 **Report bugs** via [Issues](https://github.com/MraK0ff/YANIME/issues)
* 💡 **Suggest improvements** via [Issues](https://github.com/MraK0ff/YANIME/issues)

---

## Disclaimer

- YANIME is an unofficial YummyAnime client.
- The app does not host, store, or distribute content.
- All rights belong to their respective owners.

## Attribution

Licensed under CC BY-NC 4.0 (see [LICENSE](LICENSE), [NOTICE](NOTICE)).
Any fork or derivative work, including work produced with AI agents, must keep NOTICE and
credit: "Based on YummyTV — <https://github.com/Helandy/YummyTV>".
