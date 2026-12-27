# Política de Privacidade — Echoes / Privacy Policy — Echoes

*Última atualização / Last updated: 27 de dezembro de 2026*

---

## 🇧🇷 Português (Brasil)

O **Echoes** (`com.echoes.music`) é um aplicativo de código aberto (licenciado sob **GNU GPLv3**) para reprodução de arquivos de áudio armazenados localmente no dispositivo do usuário.

### 1. Coleta e Compartilhamento de Dados
**O Echoes não coleta, não armazena em servidores externos, não transmite e não compartilha nenhum dado pessoal ou de uso.**
- O aplicativo funciona **100% offline** e **não declara a permissão `android.permission.INTERNET`** em seu manifesto.
- Não utilizamos SDKs de anúncios, rastreadores, ferramentas de telemetria ou *analytics* de terceiros.

### 2. Permissões Utilizadas no Dispositivo
- **Leitura de Áudio Local (`READ_MEDIA_AUDIO` no Android 13+ / `READ_EXTERNAL_STORAGE` até o Android 12):** utilizada exclusivamente no próprio aparelho para listar e reproduzir arquivos musicais locais (MP3, FLAC, M4A, WAV, OGG) através da API `MediaStore` do Android. Nenhuma informação da sua biblioteca musical sai do seu dispositivo.
- **Serviço de Mídia em Primeiro Plano (`FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_MEDIA_PLAYBACK` / `WAKE_LOCK`):** utilizada apenas para manter a reprodução de música ativa em segundo plano e exibir os controles de mídia na notificação e na tela de bloqueio enquanto o usuário escuta música.

### 3. Preferências Locais e Compras Opcionais
- As preferências visuais (tema, ordenação e estilo de layout) são salvas apenas localmente no dispositivo utilizando **Android Jetpack DataStore**.
- Na versão distribuída pela **Google Play Store**, a compra única opcional de apoio ao desenvolvedor é processada integralmente pelo sistema oficial **Google Play Billing**, sujeita à [Política de Privacidade do Google](https://policies.google.com/privacy). O desenvolvedor não tem acesso a dados de cartão de crédito ou informações financeiras pessoais do comprador.

### 4. Código Aberto e Contato
Todo o código-fonte do Echoes pode ser auditado publicamente em:
- Repositório oficial: https://github.com/axlandrade/echoes
- Contato do desenvolvedor: `dev.axlandrade@proton.me`

---

## 🌐 English

**Echoes** (`com.echoes.music`) is an open-source application (licensed under **GNU GPLv3**) designed strictly for playing local audio files stored on the user's Android device.

### 1. Data Collection and Sharing
**Echoes does not collect, store on external servers, transmit, or share any personal or usage data.**
- The application operates **100% offline** and **does not request the `android.permission.INTERNET` permission** in its manifest.
- There are zero advertising SDKs, trackers, telemetry modules, or third-party analytics in the app.

### 2. Device Permissions Used
- **Local Audio Storage (`READ_MEDIA_AUDIO` on Android 13+ / `READ_EXTERNAL_STORAGE` up to Android 12):** used solely on-device to index and play local music files (MP3, FLAC, M4A, WAV, OGG) via Android's `MediaStore`. No information about your music library ever leaves your device.
- **Media Playback Foreground Service (`FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_MEDIA_PLAYBACK` / `WAKE_LOCK`):** used strictly to continue playing user-initiated audio in the background and display system media notification / lock-screen controls.

### 3. Local Preferences and Optional Purchases
- User preferences (theme, sort order, layout style) are stored strictly locally on the device using **Android Jetpack DataStore**.
- In the **Google Play Store** edition, the optional one-time supporter purchase is processed entirely by **Google Play Billing** under [Google's Privacy Policy](https://policies.google.com/privacy). The developer never receives or processes your payment card or personal billing details.

### 4. Open Source Verification & Contact
The complete source code of Echoes can be audited publicly at:
- Official repository: https://github.com/axlandrade/echoes
- Developer contact: `dev.axlandrade@proton.me`
