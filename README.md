<div align="center">

<img src="docs/assets/icon.png" alt="Echoes Logo" width="110" height="110" />

# Echoes

**A native Android local music player â€” minimalist, atmospheric, 100% open source, and ad-free.**

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0+-7F52FF.svg?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4.svg?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84.svg?logo=android&logoColor=white)](https://www.android.com/)
[![Obtainium](https://img.shields.io/badge/Obtainium-Install%20FOSS-6750A4?logo=android&logoColor=white)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/axlandrade/echoes)

[Website](https://echoes-player.github.io/) â€¢ [Download](#-download) â€¢ [Overview](#-overview) â€¢ [Features](#-features) â€¢ [Philosophy & Support](#-philosophy--support) â€¢ [Tech Stack](#-tech-stack) â€¢ [Building](#-building-from-source) â€¢ [License](#-license)

</div>

---

## ðŸ“¥ Download

- **GitHub Releases (Signed FOSS APK â€” zero trackers, zero proprietary libraries):**  
  ðŸ‘‰ [**Download the latest release (`echoes-foss-vX.Y.Z.apk`)**](https://github.com/axlandrade/echoes/releases/latest)
- **Obtainium (Automatic updates directly from GitHub Releases):**  
  Add `https://github.com/axlandrade/echoes` in [Obtainium](https://github.com/ImranR98/Obtainium) or open the direct deep-link: `obtainium://add/https://github.com/axlandrade/echoes`.
- **FOSS Distribution Guide (F-Droid, IzzyOnDroid, Obtainium, and Aurora Store):** see [docs/FOSS_DISTRIBUTION.md](docs/FOSS_DISTRIBUTION.md).

---

## âœ¨ Overview

**Echoes** was created with a single goal: to deliver a clean, fluid, distraction-free offline listening experience focused entirely on your music library. No subscriptions, no ads, no trackers, and no essential playback features locked behind paywalls.

<p align="center">
  <img src="docs/assets/screenshot_library.png" alt="Library and Mini Player" width="190" />
  <img src="docs/assets/screenshot_albums.png" alt="Albums Grid" width="190" />
  <img src="docs/assets/screenshot_now_playing.png" alt="Now Playing" width="190" />
  <img src="docs/assets/screenshot_queue.png" alt="Playback Queue" width="190" />
  <img src="docs/assets/screenshot_supporter.png" alt="Settings and Support" width="190" />
</p>

---

## ðŸŽ§ Features

- **Atmospheric Dark Design:** Crafted in Material 3 with deep graphite surfaces and subtle dynamic accents extracted from the current album cover art via `Palette`.
- **Robust Background Playback:** Powered by **AndroidX Media3** (`ExoPlayer` + `MediaSessionService`) with system media notification, lock-screen transport controls, and full Bluetooth/AVRCP support.
- **Practical Library Organization:** Browse by **Songs**, **Albums**, **Artists**, and **Folders**, with real-time instant search and quick sorting (`Aâ€“Z` and `Most recent`).
- **Local Audio Format Support:** Plays MP3, FLAC, M4A, WAV, and OGG directly via Android's `MediaStore`.
- **Quality of Life:** Automatic pause when headphones disconnect (`ACTION_AUDIO_BECOMING_NOISY`) and smart audio focus management during calls or notifications.
- **Verifiable Privacy:** Operates **100% offline** â€” the app does not declare the `android.permission.INTERNET` permission, with zero data collection or telemetry.
- **Bilingual UI:** Full English (`en`) and Portuguese (`pt`) localization out of the box.

---

## ðŸ’œ Philosophy & Support

Echoes is **free, open source, and ad-free**. Every audio and library organization feature is free for everyone, forever.

The project ships with two isolated Gradle product flavors (`foss` and `play`):
- **`foss` (GitHub / F-Droid / IzzyOnDroid / Obtainium):** 100% free of proprietary Google libraries, with **all cosmetic extras unlocked out of the box** and optional voluntary support links ([Ko-fi](https://ko-fi.com/axlandrade), [GitHub Sponsors](https://github.com/sponsors/axlandrade), and Pix).
- **`play` (Google Play Store):** Includes an optional one-time supporter purchase via Google Play Billing to fund independent maintenance, unlocking strictly **cosmetic** extras as a thank-you:
  - **Pure Black (AMOLED `#000000`)** theme
  - Extra accent color palettes (*Aurora Teal*, *Midnight Amber*, *Rose Nebula*)
  - *Minimal Editorial* layout for the *Now Playing* screen
  - Alternative app launcher icons

> Can't or don't want to contribute financially? No problem at all â€” starring â­ this repository, reporting bugs, or sharing Echoes with friends already helps tremendously!

---

## ðŸ› ï¸ Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Kotlin 2.0+ (Coroutines & StateFlow) |
| **UI** | Jetpack Compose + Material 3 |
| **Audio & Session** | AndroidX Media3 (`ExoPlayer`, `MediaSessionService`) |
| **Architecture** | MVVM + Unidirectional Data Flow |
| **Artwork & Dynamic Color** | Coil + AndroidX Palette |
| **Preferences** | Jetpack DataStore Preferences |
| **Distribution Flavors** | Isolated `foss` (pure open source) & `play` (Google Play Billing v7) source sets |

---

## ðŸš€ Building from Source

### Via Docker (Recommended & Reproducible)

```bash
# 1. Clone the repository
git clone https://github.com/axlandrade/echoes.git
cd echoes

# 2. Build the isolated container image (JDK 17 + Android SDK 35)
docker compose build

# 3. Assemble debug APKs (both foss and play flavors)
docker compose run --rm android ./gradlew assembleDebug

# 4. Run unit tests and Android Lint
docker compose run --rm android ./gradlew test lintFossDebug lintPlayDebug
```

### Locally (Android Studio / JDK 17+)

```bash
./gradlew assembleFossDebug
```

> **Note on local & FOSS builds:** The `foss` flavor is set as `isDefault = true`, disables Google's `dependenciesInfo` block (`includeInApk = false`), contains zero proprietary dependencies, and compiles cleanly without any private keys or Play Console credentials.

---

## ðŸ¤ Contributing

Contributions are very welcome! If you found a bug or have an idea for an improvement:

1. **Fork** the repository.
2. Create a feature branch (`git checkout -b feat/my-improvement`).
3. Commit your changes (`git commit -m 'feat: add my improvement'`).
4. Push to your fork (`git push origin feat/my-improvement`).
5. Open a **Pull Request**.

---

## ðŸ“„ License & Privacy

This project is distributed under the **GNU General Public License v3.0 (GPLv3)**.  
You are free to study, modify, and redistribute the code, provided any derivative work retains the same open-source license.

See [LICENSE](LICENSE) for full license terms and our [Privacy Policy](PRIVACY_POLICY.md).
