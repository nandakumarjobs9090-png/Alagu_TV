<div align="center">

<img src="docs/assets/alagu-tv-logo-dark.svg" alt="Alagu Cloud TV (AL TV) — Live Global IPTV" width="560">

<br/>

<img src="https://readme-typing-svg.demolab.com?font=Plus+Jakarta+Sans&weight=700&size=20&duration=3000&pause=1000&color=E50914&center=true&vCenter=true&width=660&lines=Alagu+Cloud+TV+%E2%80%A2+Android+TV%2C+Tablet%2C+Mobile+%26+Web;Kotlin+%2B+Jetpack+Compose+%2B+Media3+(HLS+%26+MPEG-DASH);Home+%E2%80%A2+Kids+(Exit+PIN)+%E2%80%A2+Adults+%2B+Add+Profile;100%25+Free+%E2%80%A2+No+Ads+%E2%80%A2+No+Tracking" alt="Animated Tagline" />

<br/>

[![Version](https://img.shields.io/badge/Version-8.8-E50914?style=for-the-badge&logo=android&logoColor=white)](https://github.com/nandakumarjobs9090-png/Alagu_TV/releases/download/v8.8/Alagu-TV-v8.8.apk)
[![Website](https://img.shields.io/badge/Website-Live%20on%20Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=000000)](https://na-ip-tv-app.web.app)
[![Platform](https://img.shields.io/badge/Android-8.0%2B%20(TV%20%26%20Mobile)-141414?style=for-the-badge&logo=androidtv&logoColor=white)](https://github.com/nandakumarjobs9090-png/Alagu_TV/releases/download/v8.8/Alagu-TV-v8.8.apk)
[![Player](https://img.shields.io/badge/Player-Media3%20HLS%20%2B%20DASH-46D369?style=for-the-badge)](app/build.gradle.kts)
[![License](https://img.shields.io/badge/License-MIT-22C55E?style=for-the-badge)](LICENSE)

</div>

---

## Download App (Android TV, Tablet & Mobile)

One **universal APK (~4.3 MB)** built with **Kotlin + Jetpack Compose + Media3** runs natively on **Android TV / Google TV**, **Android Tablets**, and **Android Phones** (Android 8.0+, API 26+):

<div align="center">

| Platform | Direct Download | Highlights |
|---|---|---|
| **Android TV / Google TV** | [**Download Alagu-TV-v8.8.apk**](https://github.com/nandakumarjobs9090-png/Alagu_TV/releases/download/v8.8/Alagu-TV-v8.8.apk) | Left `NavigationRail`, D-Pad focus rings, `FLAG_KEEP_SCREEN_ON`, In-App Check for Updates |
| **Android Phone & Tablet** | [**Download Alagu-TV-v8.8.apk**](https://github.com/nandakumarjobs9090-png/Alagu_TV/releases/download/v8.8/Alagu-TV-v8.8.apk) | Bottom `NavigationBar` (`Home`, `Live TV`, `My List`), PiP, Send to TV (Wi-Fi NSD) |
| **Android Auto (Car Audio)** | **Included in APK** | Audio-only `MediaLibraryService` for Favorites, News & Music |
| **Web Browser Player** | [**Open na-ip-tv-app.web.app**](https://na-ip-tv-app.web.app) | React + `hls.js` browser player with matching Netflix-style dark UI |

</div>

---

## Live Screenshots & Animation (`v8.4`)

<div align="center">

<img src="docs/screenshots/alagu-tv-demo.gif" alt="Alagu Cloud TV v8.4 Animated Walkthrough" width="760"/>

### Android TV (`1920×1080`)

| Brand Intro (`A` Ribbon) | TV Home & Vertical Grid | Media3 Player HUD |
| :---: | :---: | :---: |
| <img src="docs/screenshots/tv-1-intro.png" alt="Alagu Cloud TV Intro" width="280"/> | <img src="docs/screenshots/tv-2-home.png" alt="Alagu Cloud TV Home" width="280"/> | <img src="docs/screenshots/tv-3-player.png" alt="Alagu Cloud TV Player" width="280"/> |

### Android Mobile (`Portrait`)

| Profile Gate (`+ Add Profile`) | Mobile Home & Grid |
| :---: | :---: |
| <img src="docs/screenshots/phone-1-profiles.png" alt="Mobile Profiles" width="220"/> | <img src="docs/screenshots/phone-2-home.png" alt="Mobile Home" width="220"/> |

</div>

---

## Household Profiles & Safety

| Profile | Access | PIN Rule |
| :--- | :--- | :--- |
| **Home** | Location-based Country / Language channels (`iptv-org`) | **No PIN** |
| **Kids** | Kids, Music & family-safe channels | **No PIN to enter** — PIN required **only when exiting Kids** (default `1234`, changeable in Settings) |
| **Adults** | Full live channel directory & Settings | **No PIN** |
| **+ Add Profile** | Create custom profiles with custom name, color, Kids toggle & PIN lock | Configurable |

---

## Key Features (`v8.4`)

- **Media3 ExoPlayer (HLS `.m3u8` + MPEG-DASH `.mpd`):** Plays both HLS and DASH channels (including `Vijay Takkar`) natively with `Fit / Zoom / Stretch` aspect modes, `Auto / 1080p / 720p / 480p` quality selector, Picture-in-Picture (`PiP`), and auto-skip dead streams on zap.
- **TV Remote Ready:** Full D-Pad focus navigation across Home, Settings, Country/Language picker, and Player HUD (`Center OK`, `Up/Down` zap, `Right/Live TV` Quick Channel Drawer, `Search/Mic` key, `Back` preserves exact scroll & category position, `FLAG_KEEP_SCREEN_ON` prevents screensaver during playback).
- **Offline-First & Audio Chime:** Bundled `Plus Jakarta Sans` & `Bebas Neue` fonts, Room + DataStore local persistence, and procedural `AudioTrack` PCM startup chime.
- **Send to TV (Wi-Fi NSD) & Auto-Update:** Discover Alagu Cloud TV on your local Wi-Fi from your phone to cast streams/M3U playlists, plus automatic OTA update checks on launch (`version.json`).

---

## Channel Sources & Disclaimer

All free-to-air live TV playlists are sourced from **[iptv-org/iptv](https://github.com/iptv-org/iptv)**.
`Alagu Cloud TV` (`AL TV`) does not host, upload, or broadcast any media streams.
