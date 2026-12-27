# Guia de Distribuição FOSS — Echoes

Este documento traz o checklist passo a passo para publicar e manter a edição **FOSS (`foss`)** do **Echoes** nas principais lojas e gerenciadores de aplicativos livres para Android (**F-Droid**, **IzzyOnDroid**, **Obtainium** e **Aurora Store**).

---

## ✅ Pré-requisitos Técnicos (Já Configurados no Repositório)

- [x] **Licença Livre:** Código-fonte sob **GNU GPLv3** (`LICENSE`).
- [x] **Product Flavor `foss` isolado:** Sem `com.android.billingclient` nem nenhuma biblioteca proprietária do Google (`app/build.gradle.kts` + `app/src/foss/`).
- [x] **Zero Permissão de Rede:** O `AndroidManifest.xml` não solicita `android.permission.INTERNET`.
- [x] **Sem `DEPENDENCY_INFO_BLOCK`:** `dependenciesInfo { includeInApk = false; includeInBundle = false }` configurado no `app/build.gradle.kts` (exigido pelos scanners do F-Droid e IzzyOnDroid).
- [x] **Metadados Fastlane (`en-US` e `pt-BR`):** Disponíveis em `fastlane/metadata/android/` com textos, `changelogs/` e `images/phoneScreenshots/`.
- [x] **Nomenclatura Previsível nas Releases:** Workflow `.github/workflows/release-foss.yml` gera automaticamente `echoes-foss-vX.Y.Z.apk` e `echoes-foss-vX.Y.Z.apk.sha256` a cada tag `v*`.

---

## 0. Configurar Segredos de Assinatura no GitHub Actions

Antes de criar novas tags `v*`, configure os segredos da sua *keystore* de release no GitHub (**Settings → Secrets and variables → Actions → New repository secret**) para que o workflow `.github/workflows/release-foss.yml` assine os APKs automaticamente:

1. `SIGNING_KEY_BASE64`: conteúdo em Base64 do arquivo `.jks` de release.
2. `KEYSTORE_PASSWORD`: senha da *keystore*.
3. `KEY_ALIAS`: alias da chave (`echoes-release`).
4. `KEY_PASSWORD`: senha da chave.

> **Importante:** Use sempre a **mesma** chave de assinatura para todas as releases no GitHub, IzzyOnDroid e Obtainium, garantindo atualizações contínuas sem exigir desinstalação.

Para disparar uma nova release FOSS:
```bash
# 1. Atualize versionCode e versionName em app/build.gradle.kts
# 2. Adicione fastlane/metadata/android/{en-US,pt-BR}/changelogs/<versionCode>.txt
git commit -am "chore(release): bump version to v0.2.0"
git tag -a v0.2.0 -m "Echoes v0.2.0"
git push origin main --tags
```

---

## 1. Submissão ao F-Droid Oficial (`fdroiddata` / RFP)

O **F-Droid** compila o APK diretamente a partir do código-fonte do GitHub nos servidores deles e assina com a chave oficial do F-Droid (ou suporta *Reproducible Builds*).

### Opção A — Pedido Rápido (RFP - Request for Packaging)
1. Acesse https://gitlab.com/fdroid/rfp/-/issues/new.
2. Selecione o template **RFP** e preencha:
   - **App Name:** `Echoes`
   - **Source Code URL:** `https://github.com/axlandrade/echoes`
   - **License:** `GPL-3.0-or-later`
   - **Categories:** `Multimedia`
   - **Notes:** Informe que o projeto usa **Gradle Product Flavors** e deve ser compilado com o flavor **`foss`** (`assembleFossRelease`), já possui estrutura `fastlane/metadata/android/` completa, `dependenciesInfo` desativado e zero dependências proprietárias.

### Opção B — Merge Request Direto no `fdroiddata` (Aprovação mais rápida)
1. Faça um fork de https://gitlab.com/fdroid/fdroiddata.
2. Crie o arquivo `metadata/com.echoes.music.yml` com a receita base abaixo:

```yaml
Categories:
  - Multimedia
License: GPL-3.0-or-later
AuthorName: Axl Andrade
SourceCode: https://github.com/axlandrade/echoes
IssueTracker: https://github.com/axlandrade/echoes/issues
Donate: https://ko-fi.com/axlandrade
Liberapay: ''
GitHub: axlandrade

AutoName: Echoes

RepoType: git
Repo: https://github.com/axlandrade/echoes.git

Builds:
  - versionName: 0.1.1
    versionCode: 2
    commit: v0.1.1
    subdir: app
    gradle:
      - foss

AutoUpdateMode: Version
UpdateCheckMode: Tags
CurrentVersion: 0.1.1
CurrentVersionCode: 2
```

3. Abra o Merge Request no `fdroiddata`. O F-Droid importará automaticamente os textos, ícone e screenshots de `fastlane/metadata/android/`.

---

## 2. Submissão ao IzzyOnDroid

O **IzzyOnDroid** é o maior repositório complementar do ecossistema F-Droid (compatível com o cliente F-Droid, Droid-ify e Neo Store), com aprovação geralmente em **24 a 48 horas**, distribuindo o **APK oficial assinado por você** direto das GitHub Releases.

### Passo a passo
1. Certifique-se de que a última GitHub Release possui o APK assinado `echoes-foss-vX.Y.Z.apk` anexado.
2. Acesse https://codeberg.org/IzzyOnDroid/repodata/issues/new/choose.
3. Escolha o template de inclusão de app e informe:
   - **Repository URL:** `https://github.com/axlandrade/echoes`
   - **Application ID:** `com.echoes.music`
   - **License:** `GPL-3.0-or-later`
   - **APK Asset Pattern:** `echoes-foss-v*.apk` (flavor `foss`, livre de Google Play Billing e sem `DEPENDENCY_INFO_BLOCK`).
   - **Fastlane Metadata:** presente em `fastlane/metadata/android/` (`en-US` e `pt-BR`).
4. Após aprovado, o rastreador diário do IzzyOnDroid detectará automaticamente todas as novas tags/releases `v*` publicadas no GitHub!

---

## 3. Instalação Direta e Divulgação via Obtainium

O **Obtainium** permite que usuários instalem e atualizem o Echoes diretamente a partir das **GitHub Releases**, verificando a assinatura criptográfica do seu APK sem intermediários.

### Links prontos para divulgação (README, site ou redes sociais)
- **URL da fonte para colar no Obtainium:**
  ```text
  https://github.com/axlandrade/echoes
  ```
- **Filtro Regex de APK recomendado (caso haja múltiplos anexos na Release):**
  ```text
  echoes-foss-.*\.apk$
  ```
- **Deep-link de 1 clique (para dispositivos que já possuem o Obtainium instalado):**
  ```text
  obtainium://add/https://github.com/axlandrade/echoes
  ```
- **Link Web Redirecionador Oficial do Obtainium:**
  ```markdown
  [![Obter no Obtainium](https://img.shields.io/badge/Obtainium-Instalar%20FOSS-6750A4?logo=android&logoColor=white)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/axlandrade/echoes)
  ```

---

## 4. Disponibilidade na Aurora Store

A **Aurora Store** é um cliente open source alternativo que acessa diretamente o catálogo da Google Play Store:
- Não requer cadastro separado: assim que o bundle `.aab` do flavor **`play`** (`./gradlew bundlePlayRelease`) for publicado na **Google Play Console** sob o `applicationId` `com.echoes.music`, o Echoes ficará automaticamente disponível para busca e download na Aurora Store.
- Para usuários de ROMs totalmente desgooglizadas (GrapheneOS, LineageOS sem GApps, CalyxOS) que desejam **todos os extras cosméticos liberados gratuitamente**, recomende sempre o download da edição **`foss`** via **GitHub Releases / Obtainium / IzzyOnDroid / F-Droid**.
