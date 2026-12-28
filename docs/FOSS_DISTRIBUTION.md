# FOSS Distribution Guide — Echoes

This document provides the step-by-step checklist for distributing and maintaining the **FOSS (`foss`)** edition of **Echoes** across open-source Android app stores and package managers (**F-Droid**, **IzzyOnDroid**, **Obtainium**, and **Aurora Store**).

---

## ✅ Technical Compliance Checklist (Already Configured)

- [x] **Free Software License:** Licensed under **GNU GPLv3** (`LICENSE`).
- [x] **Isolated `foss` Product Flavor:** Zero `com.android.billingclient` or proprietary Google libraries (`app/build.gradle.kts` + `app/src/foss/`).
- [x] **Zero Network Permission:** `AndroidManifest.xml` does not declare `android.permission.INTERNET`.
- [x] **No `DEPENDENCY_INFO_BLOCK`:** `dependenciesInfo { includeInApk = false; includeInBundle = false }` configured in `app/build.gradle.kts` (required by F-Droid and IzzyOnDroid scanners).
- [x] **Fastlane Metadata (`en-US` and `pt-BR`):** Located in `fastlane/metadata/android/` with titles, descriptions, `changelogs/`, and `images/phoneScreenshots/`.
- [x] **Predictable Release Asset Naming:** `.github/workflows/release-foss.yml` automatically builds, signs, and attaches `echoes-foss-vX.Y.Z.apk` and `echoes-foss-vX.Y.Z.apk.sha256` on every `v*` tag.

---

## 0. Automated GitHub Releases Workflow

Ensure the following 4 encrypted repository secrets are configured under **Settings → Secrets and variables → Actions**:

1. `SIGNING_KEY_BASE64`: Base64-encoded release `.jks` file.
2. `KEYSTORE_PASSWORD`: Keystore password.
3. `KEY_ALIAS`: Key alias (`echoes-release`).
4. `KEY_PASSWORD`: Key password.

> **Important:** Always sign every release with the **same** keystore so users on GitHub Releases, IzzyOnDroid, and Obtainium receive seamless in-place updates.

To cut a new FOSS release:

```bash
# 1. Bump versionCode and versionName in app/build.gradle.kts
# 2. Add fastlane/metadata/android/{en-US,pt-BR}/changelogs/<versionCode>.txt
git commit -am "chore(release): bump version to v0.2.0"
git tag -a v0.2.0 -m "Echoes v0.2.0"
git push origin main --tags
```

---

## 1. Official F-Droid Submission (`fdroiddata` / RFP)

**F-Droid** builds the APK directly from upstream source code on its own build servers.

- **Active RFP Issue:** https://gitlab.com/fdroid/rfp/-/issues/5144

### Direct `fdroiddata` Metadata Recipe (`metadata/com.echoes.music.yml`)

```yaml
Categories:
  - Multimedia
License: GPL-3.0-or-later
AuthorName: Axl Andrade
SourceCode: https://github.com/axlandrade/echoes
IssueTracker: https://github.com/axlandrade/echoes/issues
Donate: https://ko-fi.com/axlandrade
GitHub: axlandrade

AutoName: Echoes

RepoType: git
Repo: https://github.com/axlandrade/echoes.git

Builds:
  - versionName: 0.1.3
    versionCode: 4
    commit: v0.1.3
    subdir: app
    gradle:
      - foss
    gradleParameters:
      - -PfossOnly=true

AutoUpdateMode: Version
UpdateCheckMode: Tags
CurrentVersion: 0.1.3
CurrentVersionCode: 4
```

---

## 2. IzzyOnDroid Submission

**IzzyOnDroid** is the largest supplementary repository in the F-Droid ecosystem (compatible with F-Droid, Droid-ify, and Neo Store) and distributes the upstream-signed APK directly from GitHub Releases.

1. Ensure the latest GitHub Release includes the signed `echoes-foss-vX.Y.Z.apk` asset.
2. Open an App Inclusion Request at https://codeberg.org/IzzyOnDroid/repodata/issues/new/choose:
   - **Repository URL:** `https://github.com/axlandrade/echoes`
   - **Application ID:** `com.echoes.music`
   - **License:** `GPL-3.0-or-later`
   - **APK Asset Pattern:** `echoes-foss-v*.apk` (`foss` flavor, free of Google Play Billing and `DEPENDENCY_INFO_BLOCK`).
   - **Fastlane Metadata:** present in `fastlane/metadata/android/` (`en-US` and `pt-BR`).
3. Once accepted, IzzyOnDroid's daily updater automatically picks up every new `v*` tag published on GitHub Releases.

---

## 3. Direct Installation via Obtainium

**Obtainium** allows users to install and auto-update Echoes directly from **GitHub Releases** while verifying the cryptographic APK signature on-device.

- **Source URL:**
  ```text
  https://github.com/axlandrade/echoes
  ```
- **Recommended APK Filter Regex:**
  ```text
  echoes-foss-.*\.apk$
  ```
- **One-Click Deep Link:**
  ```text
  obtainium://add/https://github.com/axlandrade/echoes
  ```
- **Markdown Badge:**
  ```markdown
  [![Obtainium](https://img.shields.io/badge/Obtainium-Install%20FOSS-6750A4?logo=android&logoColor=white)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/axlandrade/echoes)
  ```

---

## 4. Aurora Store Availability

**Aurora Store** is an open-source client that mirrors the Google Play Store catalog:
- No separate registration is needed. Once the `play` flavor Android App Bundle (`./gradlew bundlePlayRelease`) is published on Google Play Console under `com.echoes.music`, Echoes automatically becomes searchable and downloadable on Aurora Store.
- For users on de-Googled Android OSes (GrapheneOS, LineageOS without GApps, CalyxOS) who want **all cosmetic extras unlocked out of the box**, always recommend the **`foss`** edition via **GitHub Releases / Obtainium / IzzyOnDroid / F-Droid**.
