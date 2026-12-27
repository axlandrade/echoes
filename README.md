<div align="center">

<img src="docs/assets/icon.png" alt="Echoes Logo" width="110" height="110" />

# Echoes

**Player de música local para Android — minimalista, atmosférico, 100% open source e sem anúncios.**

[![Licença: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0+-7F52FF.svg?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4.svg?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84.svg?logo=android&logoColor=white)](https://www.android.com/)

[Download](#-download) • [Visão Geral](#-visão-geral) • [Recursos](#-recursos) • [Filosofia & Apoio](#-filosofia--apoio) • [Stack Técnica](#-stack-técnica) • [Como Compilar](#-como-compilar) • [Licença](#-licença)

</div>

---

## 📥 Download

- **GitHub Releases (APK FOSS assinado, 100% livre de rastreadores e binários proprietários):**  
  👉 [**Baixar versão mais recente (`echoes-foss-vX.Y.Z.apk`)**](https://github.com/axlandrade/echoes/releases/latest)
- **Obtainium (Atualizações automáticas direto do GitHub):**  
  Adicione a URL `https://github.com/axlandrade/echoes` no [Obtainium](https://github.com/ImranR98/Obtainium) ou abra pelo link direto: `obtainium://add/https://github.com/axlandrade/echoes`.
- **Guia de Distribuição FOSS (F-Droid, IzzyOnDroid, Obtainium e Aurora Store):** consulte [docs/FOSS_DISTRIBUTION.md](docs/FOSS_DISTRIBUTION.md).

---

## ✨ Visão Geral

O **Echoes** nasceu com um objetivo simples: oferecer uma experiência de audição local linda, fluida e focada exclusivamente na sua música. Sem assinaturas obrigatórias, sem anúncios, sem rastreadores e sem recursos essenciais trancados atrás de paywalls.

<p align="center">
  <img src="docs/assets/screenshot_library.png" alt="Biblioteca e Mini Player" width="190" />
  <img src="docs/assets/screenshot_albums.png" alt="Grade de Álbuns" width="190" />
  <img src="docs/assets/screenshot_now_playing.png" alt="Tocando Agora" width="190" />
  <img src="docs/assets/screenshot_queue.png" alt="Fila de Reprodução" width="190" />
  <img src="docs/assets/screenshot_supporter.png" alt="Configurações e Apoio" width="190" />
</p>

---

## 🎧 Recursos

- **Design Atmosférico (Dark Mode):** Interface limpa em Material 3 com cores dinâmicas sutis extraídas da capa do álbum atual via `Palette`.
- **Reprodução Robusta em Segundo Plano:** Baseado em **AndroidX Media3** (`ExoPlayer` + `MediaSessionService`), com controles na notificação, tela de bloqueio e suporte completo a comandos Bluetooth.
- **Organização Prática:** Navegue por **Músicas**, **Álbuns**, **Artistas** e **Pastas**, com busca instantânea em tempo real e ordenação rápida (`A–Z` e `Mais recentes`).
- **Suporte a Formatos Locais:** Reproduz MP3, FLAC, M4A, WAV e OGG diretamente via `MediaStore`.
- **Qualidade de Vida:** Pausa automática ao desconectar fones de ouvido (`ACTION_AUDIO_BECOMING_NOISY`) e gerenciamento inteligente de foco de áudio.
- **Privacidade Total:** Funciona 100% offline (sem permissão `INTERNET` no manifesto), zero coleta de dados ou telemetria.

---

## 💜 Filosofia & Apoio

O Echoes é **gratuito, open source e livre de anúncios**. Todas as funcionalidades de reprodução e organização da biblioteca estão disponíveis para todos, para sempre.

Na versão da **Google Play Store**, existe uma **compra única opcional** que funciona como uma doação para apoiar o desenvolvimento contínuo do projeto. Como agradecimento, apoiadores desbloqueiam extras **estritamente cosméticos**, com prévia visual interativa integrada:

- Modo **Preto Puro (AMOLED `#000000`)**
- Paletas de cores e temas alternativos (*Aurora Teal*, *Âmbar Noturno*, *Nebulosa Rosa*)
- Estilo alternativo *Editorial Minimalista* para a tela *Tocando Agora*
- Ícones alternativos do aplicativo

> Não pode ou não quer contribuir financeiramente? Sem problemas — deixar uma estrela ⭐ neste repositório, reportar bugs ou compartilhar o app já ajuda muito!

---

## 🛠️ Stack Técnica

| Camada | Tecnologia |
| :--- | :--- |
| **Linguagem** | Kotlin 2.0+ (Coroutines & StateFlow) |
| **Interface** | Jetpack Compose + Material 3 |
| **Áudio & Sessão** | AndroidX Media3 (`ExoPlayer`, `MediaSessionService`) |
| **Arquitetura** | MVVM com fluxo de dados unidirecional |
| **Imagens & Cores** | Coil + AndroidX Palette |
| **Preferências** | Jetpack DataStore Preferences |
| **Monetização** | Google Play Billing Library v7 (abstraída por flavors `foss` e `play`) |

---

## 🚀 Como Compilar

### Via Docker (Recomendado e Reproduzível)

```bash
# 0. Clone o repositório
git clone https://github.com/axlandrade/echoes.git
cd echoes

# 1. Construa a imagem isolada com JDK 17 + Android SDK 35
docker compose build

# 2. Compile os APKs de debug (flavors foss e play)
docker compose run --rm android ./gradlew assembleDebug

# 3. Execute testes unitários e Android Lint
docker compose run --rm android ./gradlew test lintFossDebug lintPlayDebug
```

### Localmente (Android Studio / JDK 17+)

```bash
./gradlew assembleFossDebug
```

> **Nota sobre builds locais:** A camada de compras da Play Store é desacoplada pela interface `SupporterManager`. Ao compilar o flavor padrão `foss`, o projeto não inclui nenhuma biblioteca proprietária nem exige chaves privadas ou configuração da Google Play Console.

---

## 📦 Assets para Google Play Store

Os recursos gráficos prontos nas dimensões oficiais da Google Play Console encontram-se em `docs/assets/`:

- **Ícone de alta resolução (`512 x 512` PNG 32-bit):** `docs/assets/icon.png`
- **Imagem de recurso / Feature Graphic (`1024 x 500` PNG):** `docs/assets/playstore/feature_graphic.png`
- **Capturas de tela de smartphone (`1080 x 1920`, proporção `9:16` PNG):** `docs/assets/screenshot_*.png`

---

## 🤝 Contribuindo

Contribuições são muito bem-vindas! Se você encontrou um bug ou tem uma ideia de melhoria:

1. Faça um **Fork** do projeto.
2. Crie uma branch para sua feature (`git checkout -b feat/minha-melhoria`).
3. Faça o commit das suas alterações (`git commit -m 'feat: adiciona minha melhoria'`).
4. Envie para o seu fork (`git push origin feat/minha-melhoria`).
5. Abra um **Pull Request**.

---

## 📄 Licença

Este projeto é distribuído sob a licença **GNU General Public License v3.0 (GPLv3)**.  
Você é livre para estudar, modificar e redistribuir o código, desde que qualquer trabalho derivado mantenha a mesma licença aberta.

Consulte o arquivo [LICENSE](LICENSE) para mais detalhes e a nossa [Política de Privacidade](PRIVACY_POLICY.md).
