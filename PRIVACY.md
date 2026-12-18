# Privacy Policy — Alagu TV (AL TV)

**Effective Date:** December 19, 2026

`Alagu TV` (`AL TV`) is a free, open-source Android TV and Android Mobile IPTV player. Your privacy is respected by design:

## 1. Data Stored Locally on Your Device
All preferences—including your selected profile (**Grandparents**, **Kids**, **Adults**), **Favorites**, **Recently Watched**, **Hidden Channels**, **Text Size**, **Sleep/Watch Timer**, cached channel logos, and downloaded `.m3u` playlists—are stored **strictly locally** on your device (`SharedPreferences` and app cache). Nothing is uploaded to any server.

## 2. Network Requests Made by the App
The app only makes the following direct requests over your internet connection:
- **Public IPTV Playlists & Channel Logos:** Fetches `.m3u` playlists from `iptv-org.github.io` and channel logo images specified in those playlists.
- **Live Video Streams:** Connects directly to the public stream URL you choose to watch via AndroidX Media3 (ExoPlayer).
- **Optional Auto-Region Detection:** On initial setup (or when you tap *Auto-Detect by Location*), the app queries `https://ipapi.co/json/` once to detect your coarse country/state so it can pre-select your regional language playlist. No GPS or precise location permissions are requested or used.

## 3. Zero Ads, Zero Tracking, Zero Accounts
- No user accounts or sign-in required.
- No analytics SDKs, crash-reporting trackers, or advertising networks.
- No `ACCESS_FINE_LOCATION`, `READ_CONTACTS`, or microphone permissions.

## 4. Contact
For questions or issues, please open an issue in the [Alagu_TV GitHub repository](https://github.com/nandakumarjobs9090-png/Alagu_TV).
