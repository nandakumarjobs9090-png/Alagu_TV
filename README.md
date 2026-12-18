# NA-ip tv — Stream Without Limits

A lightweight, standalone Android TV & Android Mobile IPTV application built with **AndroidX Media3 (ExoPlayer)** and **RecyclerView**, designed for effortless family viewing with dedicated **Grandparents**, **Kids**, and **Adults** profiles.

## Channel Sources & Credits

All free-to-air live TV playlists and channel metadata are sourced from the open-source **`iptv-org`** ecosystem:
- **[iptv-org/awesome-iptv](https://github.com/iptv-org/awesome-iptv)** — curated IPTV resources & ecosystem
- **[iptv-org/iptv](https://github.com/iptv-org/iptv)** — publicly available M3U playlists by language and country (e.g., `tam.m3u`, `in.m3u`, `mal.m3u`, `tel.m3u`, `kan.m3u`, `hin.m3u`, `eng.m3u`)

> **Note:** Only publicly available free-to-air streams indexed by `iptv-org` are included. Paid/DRM-protected commercial channels are not included.

---

## Features

### 1. Built-In Standalone Player (No External Player Needed)
- Powered by **AndroidX Media3 ExoPlayer** (`1.4.1`) with HLS support (`media3-exoplayer-hls`).
- **TV Remote Controls:**
  - `CH+ / CH-` or `Up / Down` to zap channels during playback.
  - `OK` or `Left` to open the translucent **Mini Channel Guide** overlay.
  - `0–9` number keys to jump directly to a channel number.
  - `Back` to return cleanly to the channel grid.
- **Mobile Touch Controls:**
  - Automatically switches to **Landscape Fullscreen** during playback.
  - On-screen **Prev**, **Channels**, **Fit / Fill** aspect ratio toggle, **Next**, and **Exit** bar.
- **Reliability:** Buffering indicator and automatic single retry on brief stream drops.

### 2. Three Family Profiles ("Who is watching?")
Each profile stores its own **Favorites**, **Recently Watched**, **Hidden Channels**, **Last-Watched Channel**, **Text Size**, **Lock Mode**, and **Sleep / Watch Limit**:
- **Grandparents:** Focuses on local language channels (`Tamil` by default via auto-location), extra-large text, 3-column grid, warm gold accent (`#E9B949`), and Lock Mode (`PIN: 0000`) enabled by default.
- **Kids:** Combines **Kids**, **Family & Science**, and **Music** channels across Tamil, India, and English, with a 60-minute default watch timer and PIN lock to exit Kids Mode or open Settings.
- **Adults:** Full access to **Entertainment**, **Movies**, **Sports**, **News**, **Music**, **Recent**, **Search**, **Region/Language**, and **Settings**.

### 3. Adaptive TV & Mobile UI
- **Android TV:** Left navigation rail, Hero Focus Strip, horizontal category tabs, and a uniform `RecyclerView` grid with crisp white focus rings.
- **Android Mobile:** Clean top bar, bottom navigation tabs (`Home`, `Favorites`, `Recent`, `Refresh`, `Settings`), and a uniform 2-column grid.
- **Custom Dark-Glass Overlays:** Branded in-app PIN pad (`0000`), Search, Region/Language picker (with IP/Timezone auto-detection), Settings, and Channel Options.

---

## Build & Install

### Requirements
- **JDK 17**
- **Android SDK** (`compileSdk 34`, `minSdk 26`, `targetSdk 34`)

### Build Release APK
```powershell
.\gradlew.bat assembleRelease
```
The output APK is generated at:
`app/build/outputs/apk/release/app-release.apk`

### Install via ADB (Wi-Fi or USB)
```powershell
adb install -r app/build/outputs/apk/release/app-release.apk
```
