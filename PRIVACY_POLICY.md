# Privacy Policy — Echoes

*Last updated: December 27, 2026*

**Echoes** (`com.echoes.music`) is an open-source local music player for Android, distributed under the **GNU General Public License v3.0 (GPLv3)** and designed exclusively to play audio files stored locally on the user's device.

---

## 1. Data Collection and Sharing

**Echoes does not collect, store on external servers, transmit, or share any personal or usage data.**

- The application operates **100% offline** and **does not declare the `android.permission.INTERNET` permission** in its manifest.
- Echoes contains zero advertising SDKs, trackers, telemetry modules, crash-reporting beacons, or third-party analytics.

---

## 2. Device Permissions Used

- **Local Audio Storage (`READ_MEDIA_AUDIO` on Android 13+ / `READ_EXTERNAL_STORAGE` up to Android 12):** used solely on-device to index and play local music files (MP3, FLAC, M4A, WAV, OGG) through Android's `MediaStore` API. No information about your music library ever leaves your device.
- **Media Playback Foreground Service (`FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_MEDIA_PLAYBACK` / `WAKE_LOCK`):** used strictly to maintain user-initiated audio playback in the background and display standard Android media notification and lock-screen transport controls.

---

## 3. Local Preferences and Optional Purchases

- User preferences (theme, sort order, layout style, and launcher icon selection) are stored strictly locally on the device using **Android Jetpack DataStore**.
- In the **Google Play Store (`play`)** edition, the optional one-time supporter purchase is processed entirely by **Google Play Billing** under [Google's Privacy Policy](https://policies.google.com/privacy). The developer never receives, accesses, or stores your payment card or personal billing details.
- In the **FOSS (`foss`)** edition (distributed via GitHub Releases, F-Droid, IzzyOnDroid, and Obtainium), no billing library is included in the application binary.

---

## 4. Open Source Verification & Contact

The complete source code of Echoes can be publicly audited at:

- **Official Repository:** https://github.com/axlandrade/echoes
- **Issue Tracker:** https://github.com/axlandrade/echoes/issues
- **Developer Contact:** `dev.axlandrade@proton.me`
