# Google Play Store Publication Guide â€” Echoes

Once Google Play Console (`https://play.google.com/console`) completes identity verification on your developer account, follow this checklist to publish the **`play`** flavor of **Echoes**.

---

## ðŸ“¦ 1. Ready-to-Upload Release Artifacts

Generated via `./gradlew bundlePlayRelease` inside the reproducible Docker environment (kept outside Git in your private signing folder):

- **Production Android App Bundle (`.aab`):** `echoes-play-vX.Y.Z.aab` (`app/build/outputs/bundle/playRelease/app-play-release.aab` — compiled with `targetSdk 36`, Play Billing `8.0.0`, and native debug symbols embedded automatically via `ndk.debugSymbolLevel = "FULL"`)
- **R8 Deobfuscation Mapping (`mapping.txt`):** `app/build/outputs/mapping/playRelease/mapping.txt` (upload alongside the `.aab` for readable crash stacktraces)
- **High-Res App Icon (`512 x 512` 32-bit PNG):** `docs/assets/icon.png`
- **Feature Graphic (`1024 x 500` PNG):** `docs/assets/playstore/feature_graphic.png`
- **Phone Screenshots (`1080 x 1920`, `9:16` PNG):**
  - `docs/assets/screenshot_library.png`
  - `docs/assets/screenshot_albums.png`
  - `docs/assets/screenshot_now_playing.png`
  - `docs/assets/screenshot_queue.png`
  - `docs/assets/screenshot_supporter.png`

---

## ðŸ›’ 2. Configure the One-Time Supporter Product (`echoes_supporter_tier`)

1. In Google Play Console, navigate to **Monetize with Play â†’ Products â†’ In-app products**.
2. Click **Create product** and enter:
   - **Product ID:** `echoes_supporter_tier` *(must match `SupporterBillingConfig.PRODUCT_ID_SUPPORTER` exactly)*
   - **Name:** `Support Echoes (Cosmetic Pack)`
   - **Description:** `Optional one-time purchase to support independent development of Echoes and unlock Pure Black AMOLED mode, extra color palettes, alternative Now Playing layout, and custom app icons.`
   - **Price:** set your base one-time price and click **Apply prices** to convert across regions.
3. Click **Save** and **Activate**.

---

## ðŸ›¡ï¸ 3. App Content Declarations (Required Policies)

Under **Policy and programs â†’ App content**, complete each declaration as follows:

1. **Privacy Policy:**
   - Official Website URL: `https://echoes-player.github.io/privacy` (or Markdown fallback: `https://github.com/axlandrade/echoes/blob/main/PRIVACY_POLICY.md`)
2. **Ads:**
   - Select: **"No, my app does not contain ads"**.
3. **App access:**
   - Select: **"All functionality in my app is available without any access restrictions"** (no login or account required).
4. **Content ratings (IARC):**
   - Category: **Utility, Productivity, Communication, or Other** (Media Player).
   - Answer **"No"** to violence, mature content, user-to-user sharing, and randomized virtual items (yields **Everyone / All Ages** rating).
5. **Target audience and content:**
   - Select age groups **13â€“15, 16â€“17, and 18+** (avoid selecting under-13 so the app is not classified as child-directed under Families Policy).
6. **Data safety:**
   - "Does your app collect or share any of the required user data types?": **No** (Echoes operates 100% offline and does not request `android.permission.INTERNET`).
7. **Foreground service permissions (`FOREGROUND_SERVICE_MEDIA_PLAYBACK`) â€” *Required for Android 14/15 (`targetSdk 35`)*:**
   - Check **`MEDIA_PLAYBACK`**.
   - **Justification text:**
     > *Echoes is a local audio music player built on AndroidX Media3 (`MediaSessionService`). When the user taps Play on a local audio track, the foreground service (`mediaPlayback`) keeps music playing uninterrupted when the user locks the screen or switches to another app, displaying standard Android media notification and lock-screen transport controls. The service stops automatically when playback is paused/ended and the app is dismissed.*
   - **Video link:** upload a short 15-second screen recording (unlisted YouTube or public Google Drive link) showing a song playing in Echoes, minimizing to the Android home screen, and pulling down the notification shade displaying the active media notification controls.

---

## ðŸš€ 4. Building Future `.aab` Releases via Docker

```bash
docker compose run --rm \
  -v "$HOME/.echoes-signing:/signing:ro" \
  -e "ECHOES_KEYSTORE_PATH=/signing/echoes-release.jks" \
  -e "ECHOES_KEYSTORE_PASSWORD=<YOUR_PASSWORD>" \
  -e "ECHOES_KEY_ALIAS=echoes-release" \
  -e "ECHOES_KEY_PASSWORD=<YOUR_PASSWORD>" \
  android ./gradlew bundlePlayRelease
```
