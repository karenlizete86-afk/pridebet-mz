# PRIDEBET MZ

## 1.1 — menu e interface Aviator nativa

Menu, relógio móvel de Maputo e tela Kotlin/Compose implementados. A sessão HTTP utiliza as chamadas capturadas. **Apostas/cashout não estão operacionais**: a captura não inclui URL/handshake/autenticação do WebSocket Aviator nem o comando completo de cashout.

[Estado e limites da integração](docs/AVIATOR-NATIVO.md).

Validação: [30 testes unitários + 8 de interface aprovados no GitHub Actions](https://github.com/karenlizete86-afk/pridebet-mz/actions/runs/51538304777), sem conta real ou transações.

<img src="docs/images/native-menu.png" width="240" alt="Menu nativo" /> <img src="docs/images/native-clock.png" width="240" alt="Relógio flutuante e Aviator pendente" />

Importação do projeto Android, dos mockups e das ferramentas CDP fornecidos pelo proprietário.

- Código Android/Gradle na raiz, sem alteração da lógica da aplicação.
- `mockups/`: HTML e utilitário de geração de variantes.
- `capture-tools/`: scripts CDP originais, sem as capturas privadas.
- [Detalhes da importação e exclusões](docs/IMPORTACAO.md).

Esta importação não compilou o aplicativo, não instalou o APK e não testou login nem apostas.

---

# PrideBet (Android / Kotlin)

App Android **100% Kotlin** (sem WebView) para login na PrideBet (Moçambique) e visualização de **saldo em tempo real**.

> Projeto criado com base nos endpoints capturados da PrideBet (`/api/v1/pt/auth/login` e `/api/v1/pt/user/get`).

## Screenshots (mockup aprovado)

| Splash | Login | Saldo (Home) |
|---|---|---|
| ![Splash](docs/images/splash.png) | ![Login](docs/images/login.png) | ![Home](docs/images/home.png) |

### Visão geral
![Mockup overview](docs/images/mockup-overview.png)

## Funcionalidades

- Splash screen animado ao iniciar
- Login nativo (sem WebView) com número + senha
- Tela principal com saldo em destaque
- Atualização automática do saldo em tempo real (polling a cada 5s)
- Botão para atualizar saldo manualmente
- Sessão guardada localmente (para reabrir a app)
- Tema escuro premium: preto + branco + laranja queimado

## Stack

- Kotlin
- Jetpack Compose (Material 3)
- OkHttp
- Coroutines / ViewModel
- Gradle (Android Gradle Plugin)

## Como funciona

1. O utilizador informa **número de telefone** e **senha**.
2. A app faz `POST` para `https://pridebet.co.mz/api/v1/pt/auth/login` com:
   - `{"phone":"258XXXXXXXXX","password":"..."}`
   - header `x-platform: web-desktop`
3. A resposta devolve `accessToken` e dados do utilizador (incluindo saldo).
4. Após login, a app consulta `GET https://pridebet.co.mz/api/v1/pt/user/get` com header `access-token` para obter/atualizar o saldo.
5. O saldo é atualizado automaticamente (loop periódico) e também pode ser atualizado manualmente.

## Estrutura do projeto

```text
app/src/main/java/mz/pridebet/app/
  data/
    AppViewModel.kt        # Estado da app + polling do saldo
    AppViewModelFactory.kt
    Models.kt              # Modelos de sessão/utilizador
    PrideBetApi.kt         # Chamadas HTTP (login / get user)
    SessionStore.kt        # Persistência local da sessão
  ui/
    Screens.kt             # Splash, Login e Home (Compose)
    theme/
      Color.kt
      Theme.kt
  MainActivity.kt
```

## Build (APK debug)

### Pré-requisitos
- Android SDK
- JDK 17+

Este projeto foi compilado com:
- `compileSdk 35`
- `minSdk 24`
- `targetSdk 35`

### Comando (Windows)

```powershell
.\gradlew.bat :app:assembleDebug
```

APK gerado em:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Observações importantes

- A app usa os endpoints da PrideBet diretamente (sem WebView).
- Dependendo da rede/dispositivo, o Cloudflare pode bloquear pedidos automatizados à API (resposta `403 / Just a moment...`). Nesse caso, o login pode falhar até a rede/dispositivo permitir a requisição.
- Este repositório é um projeto de demonstração/técnico baseado em endpoints capturados para estudo/integração.

## Licença

Uso livre para fins de estudo/demonstração.
