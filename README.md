<div align="center">

<img src="docs/assets/alagu-tv-logo-dark.svg" alt="Alagu TV (AL TV) — Stream Without Limits" width="520">

<br/>

<img src="https://readme-typing-svg.demolab.com?font=Inter&weight=600&size=20&duration=3000&pause=1000&color=E9B949&center=true&vCenter=true&width=640&lines=Standalone+Android+TV+%26+Mobile+IPTV+App;Built-in+Media3+ExoPlayer+%E2%80%A2+Zero+External+Players;Grandparents+%E2%80%A2+Kids+%E2%80%A2+Adults+Family+Profiles;100%25+Free+%E2%80%A2+No+Ads+%E2%80%A2+No+Tracking" alt="Animated Tagline" />

<br/>

[![Version](https://img.shields.io/badge/Version-4.2-E9B949?style=for-the-badge&logo=android&logoColor=08080C)](releases/Alagu-TV-v4.2.apk)
[![Website](https://img.shields.io/badge/Website-Live%20on%20Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=08080C)](https://na-ip-tv-app.web.app)
[![Platform](https://img.shields.io/badge/Android-8.0%2B%20(TV%20%26%20Mobile)-25233D?style=for-the-badge&logo=androidtv&logoColor=white)](releases/Alagu-TV-v4.2.apk)
[![Player](https://img.shields.io/badge/Player-Media3%20ExoPlayer-6366F1?style=for-the-badge)](app/build.gradle)
[![License](https://img.shields.io/badge/License-MIT-22C55E?style=for-the-badge)](LICENSE)
[![Privacy](https://img.shields.io/badge/Privacy-Zero%20Tracking-0EA5E9?style=for-the-badge)](PRIVACY.md)

</div>

---

## Download App (Android TV & Android Mobile)

One **universal APK (~1.6 MB)** works on both **Android TV / Google TV / Fire TV** and **Android Phones / Tablets** (Android 8.0+, API 26+):

<div align="center">

| Platform | Direct Download | Notes |
|---|---|---|
| **Android TV / Google TV / Fire TV** | [**Download Alagu-TV-v4.2.apk**](https://github.com/nandakumarjobs9090-png/Alagu_TV/raw/main/releases/Alagu-TV-v4.2.apk) | Left Navigation Rail, Mini-TV Corner Preview, Remote `CH+/CH-` & `0-9` Zapping |
| **Android Mobile & Tablet** | [**Download Alagu-TV-v4.2.apk**](https://github.com/nandakumarjobs9090-png/Alagu_TV/raw/main/releases/Alagu-TV-v4.2.apk) | Frosted Bottom Bar, PiP, Pinch-to-Zoom, Swipe Brightness/Volume, Screen Lock |
| **Android Auto (Car Audio)** | **Included in APK** | Audio-only `MediaLibraryService` for Favorites, News & Music with steering-wheel `Next/Prev` zapping |
| **Web Landing & Browser Player** | [**Open na-ip-tv-app.web.app**](https://na-ip-tv-app.web.app) | Live browser streaming (`hls.js`), EPG preview & direct APK download ([`index.html`](index.html)) |

</div>

---

## Live Screenshots & Animation

<div align="center">

<img src="docs/screenshots/alagu-tv-demo.gif" alt="Alagu TV (AL TV) Animated Walkthrough" width="760"/>

### Android TV (`1920×1080`)

| Intro Splash | Editorial Home | Channel Grid |
| :---: | :---: | :---: |
| <img src="docs/screenshots/tv-1-intro.png" alt="Alagu TV Splash Intro" width="280"/> | <img src="docs/screenshots/tv-2-editorial.png" alt="Alagu TV Editorial Home" width="280"/> | <img src="docs/screenshots/tv-home.png" alt="Alagu TV Channel Grid" width="280"/> |

| Kids Profile | Kids PIN Lock |
| :---: | :---: |
| <img src="docs/screenshots/tv-4-kids.png" alt="Alagu TV Kids Profile" width="420"/> | <img src="docs/screenshots/tv-5-pin.png" alt="Alagu TV PIN Lock" width="420"/> |

### Android Mobile (`1080×2400`)

| Intro Splash | Family Profiles | Editorial Home | Channel Grid | Settings |
| :---: | :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/phone-1-intro.png" alt="Mobile Splash" width="160"/> | <img src="docs/screenshots/phone-profiles.png" alt="Mobile Profiles" width="160"/> | <img src="docs/screenshots/phone-editorial.png" alt="Mobile Editorial Home" width="160"/> | <img src="docs/screenshots/phone-home.png" alt="Mobile Channel Grid" width="160"/> | <img src="docs/screenshots/phone-settings.png" alt="Mobile Settings" width="160"/> |

</div>

---

## Three Family Profiles

Every profile keeps its own **Favorites**, **Recently Watched**, **Hidden Channels**, **Last-Watched Channel**, **Text Size**, **Lock Mode**, and **Sleep / Watch Limit**:

| Profile | Focus | Default Layout | Safety & Timers |
| :--- | :--- | :--- | :--- |
| **Grandparents** | Local language (`Tamil` via auto-location), News & Devotional | Extra-large text, 3-column grid, Gold accent (`#E9B949`) | Lock Mode **ON** (`PIN: 0000`) |
| **Kids** | Combines **Kids**, **Family & Science**, and **Music** (Tamil + India + English) | Large cards, Green accent (`#22C55E`) | **60-min** watch timer + PIN required to exit Kids Mode |
| **Adults** | **Entertainment**, **Movies**, **Sports**, **News**, **Music** (India & World) | 4-column grid, Indigo accent (`#6366F1`) | Full access to Search, Region & Settings |

---

## How It Works

```mermaid
flowchart LR
    A["App Launch"] --> B{"Startup Setting"}
    B -->|"Ask Every Time"| C["Who is Watching?"]
    B -->|"Default Profile"| D["Load Profile Rules"]
    C --> D
    D --> E["Fetch / Cache iptv-org M3U"]
    E --> F["Adaptive UI: TV Rail / Mobile Bottom Bar"]
    F --> G["Built-in Media3 ExoPlayer"]
    G -->|"CH+/CH- or Touch"| G
```

---

## Key Features

- **Zero External Players Required:** Powered by **AndroidX Media3 ExoPlayer** (`1.4.1`) with HLS (`media3-exoplayer-hls`), buffering spinner, **Fit / Fill / Stretch** aspect modes, live resolution OSD, and automatic retry on brief stream drops.
- **TV Remote Friendly:**
  - `CH+ / CH-` or `Up / Down` to zap channels during playback; `Play/Pause` and `Mute` keys supported
  - `OK` or `Left` to open the translucent **Mini Channel Guide** over video
  - `Back` once during playback shrinks into **Mini-TV corner preview** while browsing
  - `0–9` number keys to jump straight to any channel number
  - Hold `OK` on any card to **Favorite** or **Hide** a channel
- **Mobile Friendly:** Auto-rotates to landscape fullscreen with **Picture-in-Picture (`PiP`)**, **Pinch-to-Zoom**, **Swipe Brightness/Volume**, **Touch Screen Lock**, **Background Audio (`Bg: ON`)**, and **Audio/Subtitles** track selector.
- **Android Auto Car Audio:** Built-in `MediaLibraryService` exposes **Favorites**, **News**, **Music & Radio**, **Recent**, and **All Channels** in audio-only mode with steering-wheel `Next / Prev` channel zapping.
- **Smart Playlists & Backup:** **Auto-Location** (`ipapi.co` + `TimeZone`), **24-hour background playlist auto-sync**, **Auto-Hide Dead Streams**, **Custom M3U URL**, **Export / Import Backup** (`Alagu-TV-backup.json`), and **In-App Auto-Update** (`version.json`).
- **Kids Safety:** Dedicated **Kids** profile with **Watch Timer** and **Kids Bedtime Lock** (`9 PM–7 AM` / `10 PM–6 AM`).

---

## Channel Sources & Credits

All free-to-air live TV playlists and channel metadata are sourced from the open-source **`iptv-org`** ecosystem:
- **[iptv-org/awesome-iptv](https://github.com/iptv-org/awesome-iptv)** — curated IPTV resources & tools
- **[iptv-org/iptv](https://github.com/iptv-org/iptv)** — publicly available M3U playlists by language and country

> **Disclaimer:** `Alagu TV` (`AL TV`) does not host, upload, or broadcast any video streams. It only plays publicly available free-to-air links indexed by `iptv-org`. Paid/DRM-protected commercial channels are not included.

---

## Build From Source

### Requirements
- **JDK 17**
- **Android SDK** (`compileSdk 34`, `minSdk 26`, `targetSdk 34`)

```powershell
# Build Release APK
.\gradlew.bat assembleRelease

# Install via ADB (Wi-Fi or USB)
adb install -r app/build/outputs/apk/release/app-release.apk
```

---

## Disclaimer & Stream Sources

> [!IMPORTANT]
> - This app is a simple **M3U / M3U8 streaming player**.
> - It **does not host or provide any media content**.
> - All streams come from **third-party sources**.
> - The developer is **not responsible** for the legality or availability of external content.

- **Default Free-to-Air Sources:** **[iptv-org/iptv](https://github.com/iptv-org/iptv)** & **[iptv-org/awesome-iptv](https://github.com/iptv-org/awesome-iptv)**
- **Full Legal Notice:** Read [DISCLAIMER.md](DISCLAIMER.md) (User Responsibility, Trademarks, No Warranty, DMCA)
- **Privacy Policy:** Read [PRIVACY.md](PRIVACY.md) — **zero ads, zero tracking, zero accounts**, all preferences stay locally on your device.
- **License:** Released under the [MIT License](LICENSE).
