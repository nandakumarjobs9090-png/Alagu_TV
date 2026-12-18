<p align="center">
  <img src="docs/assets/banner.png" alt="NA-ip tv: live television, beautifully simple" width="100%">
</p>

<p align="center">
  <b>A premium, open-source Android TV & Mobile IPTV experience.</b><br>
  A standalone app powered by <b>Media3 ExoPlayer</b> that streams free-to-air live channels from <a href="https://github.com/iptv-org/iptv">iptv-org/iptv</a> and <a href="https://github.com/iptv-org/awesome-iptv">awesome-iptv</a> — with zero external players needed.
</p>

<p align="center">
  <a href="https://github.com/nandakumarjobs9090-png/NA_ip-tv/raw/main/releases/NA-ip-tv-v3.8.apk"><img alt="Download APK" src="https://img.shields.io/badge/DOWNLOAD-v3.8%20APK-e9b949?style=for-the-badge&labelColor=14131f"></a>
  <img alt="Platform" src="https://img.shields.io/badge/Android-8.0%2B%20(TV%20%26%20Mobile)-2e2b52?style=for-the-badge&labelColor=14131f">
  <a href="LICENSE"><img alt="License" src="https://img.shields.io/badge/LICENSE-MIT-2e2b52?style=for-the-badge&labelColor=14131f"></a>
  <a href="PRIVACY.md"><img alt="Privacy" src="https://img.shields.io/badge/PRIVACY-Zero%20Tracking-2e2b52?style=for-the-badge&labelColor=14131f"></a>
</p>

---

## Download App (Android TV & Mobile)

One **universal APK (~1.6 MB)** works on **Android TV / Google TV / Fire TV** and **Android Phones / Tablets** (`minSdk 26` / Android 8.0+):

| Platform | Direct Download | Highlights |
|---|---|---|
| **Android TV / Google TV / Fire TV** | [**Download NA-ip-tv-v3.8.apk**](https://github.com/nandakumarjobs9090-png/NA_ip-tv/raw/main/releases/NA-ip-tv-v3.8.apk) | Left Navigation Rail, Mini-TV Corner Preview, Remote `CH+/CH-` & `0–9` Zapping |
| **Android Mobile & Tablet** | [**Download NA-ip-tv-v3.8.apk**](https://github.com/nandakumarjobs9090-png/NA_ip-tv/raw/main/releases/NA-ip-tv-v3.8.apk) | Frosted Bottom Bar, Picture-in-Picture (`PiP`), Swipe Brightness/Volume |

---

## Screenshots

<p align="center">
  <img src="docs/screenshots/tv-home.png" alt="NA-ip tv on Android TV" width="60%">
  <img src="docs/screenshots/phone-home.png" alt="NA-ip tv on Android Mobile" width="24%">
</p>

---

## What is NA-ip tv?

**NA-ip tv** is a lightweight, standalone IP TV app built around one idea: live television should feel as polished as the best streaming apps, without accounts, ads, or heavy bloat.

### Three Family Profiles ("Who's watching?")

| Profile | Focus | Default Layout | Safety & Timers |
| :--- | :--- | :--- | :--- |
| **Grandparents** | Local language (`Tamil` via auto-location), News & Devotional | Extra-large text, 3-column grid, Gold accent (`#E9B949`) | Lock Mode **ON** (`PIN: 0000`) |
| **Kids** | Combines **Kids**, **Family & Science**, and **Music** (Tamil + India + English) | Large cards, Green accent (`#22C55E`) | **60-min** watch timer + **Bedtime Lock** + PIN required to exit |
| **Adults** | **Entertainment**, **Movies**, **Sports**, **News**, **Music** (India & World) | 4-column grid, Indigo accent (`#6366F1`) | Full access to Search, Region, Custom M3U & Backup |

---

## Features

**Live channels & playlists**
- Channels come straight from the public [iptv-org/iptv](https://github.com/iptv-org/iptv) playlists (and support **Custom `.m3u` URLs** in Settings).
- Browse **Home** (Editorial Hero banner + horizontal category rails), **Favorites**, **Recent**, or filter by **category**, **country**, or **language**.
- Procedural color-glow channel tiles with bold fallback initials, white-backed logos, and pulsing **LIVE** dot indicators.
- **Auto-Hide Dead Streams** filters out offline links automatically, plus **Auto-Location** detects your country/state via IP/Timezone on first launch.

**Built-in ExoPlayer (No VLC required)**
- Plays HLS (`.m3u8`) streams natively with **AndroidX Media3** (`1.4.1`), buffering spinner, and automatic retry.
- **TV:** `CH+ / CH-` zapping, `0–9` number-key jump, `OK` translucent **Mini Channel Guide**, and **Mini-TV corner preview** on `Back`.
- **Mobile:** Auto-landscape fullscreen, **Picture-in-Picture (`PiP`)**, **Swipe Brightness/Volume**, **Fit/Fill** aspect toggle, and **Audio/Subtitles** track selector.

**In-App Updates & Backup**
- Checks [version.json](version.json) automatically (and via **Settings → Check for Updates**) for 1-click signed in-app upgrades.
- **Export / Import Backup** saves Favorites and Custom M3U settings to `NA-ip-tv-backup.json`.

---

## How it works

```mermaid
flowchart LR
  A["iptv-org / Custom M3U"] -->|fetch & cache| B["M3U Parser"]
  B --> C["Home Hero & Category Rails"]
  C -->|tap / OK| D["Media3 ExoPlayer"]
  D --> E(("Live Stream / PiP / Mini-TV"))
  C <--> F[("Local Prefs & Backup JSON")]
```

---

## Build & Install From Source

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

## Credits, Privacy & License

- **Channel Sources:** [iptv-org/awesome-iptv](https://github.com/iptv-org/awesome-iptv) & [iptv-org/iptv](https://github.com/iptv-org/iptv). `NA-ip tv` does not host or broadcast any streams.
- **Privacy Policy:** Read [PRIVACY.md](PRIVACY.md) — zero ads, zero tracking, zero accounts.
- **License:** Released under the [MIT License](LICENSE).
