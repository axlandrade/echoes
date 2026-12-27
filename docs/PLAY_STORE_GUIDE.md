# Guia de Publicação na Google Play Store — Echoes

Assim que o Google confirmar seus documentos de identidade na **Google Play Console** (`https://play.google.com/console`), siga este roteiro direto. Todos os arquivos binários, textos e imagens já estão prontos.

---

## 📦 1. Arquivos Prontos para Upload

Gerados e assinados com sua *keystore* privada (`C:\Users\axlsa\.echoes-signing\echoes-release.jks`):

- **Android App Bundle de Produção (`.aab`):**  
  `C:\Users\axlsa\.echoes-signing\playstore-v0.1.1\echoes-play-v0.1.1.aab`
- **Arquivo de Desofuscação R8 (`mapping.txt` — envie junto com o `.aab` para desofuscar stacktraces na Play Console):**  
  `C:\Users\axlsa\.echoes-signing\playstore-v0.1.1\mapping.txt`
- **Ícone de Alta Resolução (`512 x 512` PNG 32-bit):**  
  `e:\GitHub\Echoes\docs\assets\icon.png`
- **Imagem de Recurso / Feature Graphic (`1024 x 500` PNG):**  
  `e:\GitHub\Echoes\docs\assets\playstore\feature_graphic.png`
- **Capturas de Tela de Smartphone (`1080 x 1920`, proporção `9:16` PNG):**  
  - `e:\GitHub\Echoes\docs\assets\screenshot_library.png`
  - `e:\GitHub\Echoes\docs\assets\screenshot_albums.png`
  - `e:\GitHub\Echoes\docs\assets\screenshot_now_playing.png`
  - `e:\GitHub\Echoes\docs\assets\screenshot_queue.png`
  - `e:\GitHub\Echoes\docs\assets\screenshot_supporter.png`

---

## 🛒 2. Configurar a Compra Única Opcional (`echoes_supporter_tier`)

Para que o botão **"Apoiar o Echoes (R$ ...)"** carregue o preço dinâmico da Google Play:

1. Na Play Console, acesse **Monetizar com o Google Play → Produtos → Produtos no app** (*In-app products*).
2.*(Observação: se ainda não tiver vinculado um Perfil para Pagamentos / Conta de Comerciante na Play Console, ative-o em **Configurações → Conta de pagamentos**).*
3. Clique em **Criar produto** e preencha exatamente:
   - **ID do produto (Product ID):** `echoes_supporter_tier` *(deve ser idêntico a este texto!)*
   - **Nome:** `Apoiar o Echoes (Extras Cosméticos)`
   - **Descrição:** `Compra única opcional para apoiar o desenvolvimento independente do Echoes e desbloquear o tema Preto Puro AMOLED, paletas extras, layout alternativo e ícones do app.`
   - **Preço:** defina o valor desejado (ex: `R$ 9,90` ou `R$ 14,90`) e clique em **Aplicar preços** para converter automaticamente para as demais moedas.
4. Clique em **Salvar** e em **Ativar**.

---

## 🛡️ 3. Respostas para a Seção "Conteúdo do App" (Políticas Obrigatórias)

No menu lateral **Política e programas → Conteúdo do app**, preencha cada cartão assim:

1. **Política de Privacidade:**
   - Cole a URL pública oficial do seu repositório:
     `https://github.com/axlandrade/echoes/blob/main/PRIVACY_POLICY.md`
2. **Anúncios:**
   - Selecione: **"Não, meu app não contém anúncios"**.
3. **Acesso ao app:**
   - Selecione: **"Todas as funcionalidades estão disponíveis sem acesso especial"** (o app não exige login nem conta).
4. **Classificação indicativa (IARC):**
   - Categoria: **Utilitário / Produtividade / Player de Mídia**.
   - Responda **"Não"** para todos os itens de violência, conteúdo adulto, compras de itens aleatórios (*loot boxes*) ou compartilhamento de dados entre usuários (resultará em classificação **Livre / Everyone**).
5. **Público-alvo e conteúdo:**
   - Selecione faixas a partir de **13–15, 16–17 e 18+** (evite marcar menores de 13 anos para não acionar requisitos extras da *Families Policy* voltada a apps infantis).
   - "A página de detalhes da loja pode atrair crianças involuntariamente?": **Não**.
6. **Segurança dos dados (*Data Safety*):**
   - "Seu app coleta ou compartilha algum dos tipos de dados obrigatórios do usuário?": **Não** (o app funciona 100% offline e não possui permissão `INTERNET`).
7. **Apps governamentais / Recursos financeiros / Saúde:**
   - Marque **"Não"** / **"Meu app não oferece recursos financeiros/saúde"**.
8. **Permissões de Serviço em Primeiro Plano (`FOREGROUND_SERVICE_MEDIA_PLAYBACK`) — *Exigido para Android 14/15 (`targetSdk 35`)*:**
   - Marque o uso **`MEDIA_PLAYBACK` (Reprodução de mídia)**.
   - **Texto de justificativa pronto para colar:**
     > *Echoes is a local audio music player built on AndroidX Media3 (`MediaSessionService`). When the user taps Play on a local audio track, the foreground service (`mediaPlayback`) keeps music playing uninterrupted when the user locks the screen or switches to another app, displaying standard Android media notification and lock-screen transport controls. The service stops automatically when playback is paused/ended and the app is dismissed.*
   - **Link de vídeo exigido pelo Google nesse formulário:** grave um vídeo curto de 15 segundos da tela do emulador ou celular mostrando você abrindo o Echoes, dando *Play* em uma música, indo para a tela inicial do Android e puxando a barra de notificações mostrando o controle de mídia do Echoes tocando. Suba como *Não listado* no YouTube (ou link público no Google Drive) e cole no campo de vídeo.

---

## 🚀 4. Estratégia de Lançamento (Teste Interno → Teste Fechado → Produção)

1. **Teste Interno (Imediato — sem espera de revisão):**
   - Vá em **Testar e lançar → Testes → Teste interno**, crie uma versão, envie o arquivo `echoes-play-v0.1.1.aab` (e anexe o `mapping.txt`), adicione seu próprio e-mail na lista de testadores licenciados e salve. Em poucos minutos você já consegue instalar pela Play Store e testar a compra `echoes_supporter_tier` gratuitamente usando o cartão de teste da Google Play!
2. **Teste Fechado (Contas pessoais criadas após nov/2023):**
   - Se sua conta for pessoal nova, promova a versão do Teste Interno para **Teste fechado** com pelo menos 12 testadores inscritos (*opt-in*) durante 14 dias contínuos para desbloquear o botão de **Produção**.
3. **Produção:**
   - Promova a mesma build validada para **Produção** e envie para revisão final!

---

## 🔄 Como Gerar Futuras Versões `.aab` via Docker

Sempre que atualizar `versionCode` e `versionName` em `app/build.gradle.kts`, gere o novo `.aab` assinado com:

```powershell
$signingDir = "$env:USERPROFILE\.echoes-signing"
# Substitua <SUA_SENHA> pela senha salva em $signingDir\KEYSTORE_BACKUP_INFO.txt
docker compose run --rm `
  -v "${signingDir}:/signing:ro" `
  -e "ECHOES_KEYSTORE_PATH=/signing/echoes-release.jks" `
  -e "ECHOES_KEYSTORE_PASSWORD=<SUA_SENHA>" `
  -e "ECHOES_KEY_ALIAS=echoes-release" `
  -e "ECHOES_KEY_PASSWORD=<SUA_SENHA>" `
  android ./gradlew bundlePlayRelease
```
