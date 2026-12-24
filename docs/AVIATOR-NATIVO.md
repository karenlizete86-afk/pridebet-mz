# Aviator nativo: implementação e limites verificados

## Implementado
- Menu superior esquerdo: `1 - Aviator`, `2 - Horário Flutuante`.
- Relógio arrastável dentro da app, hora de Maputo, alternável e fechável. Não prevê resultados.
- Tela Aviator em Jetpack Compose/Kotlin, sem WebView, Custom Tab ou abertura de navegador.
- Consulta autenticada do catálogo `GET /api/v1/pt/Games/Get/Aviator-10`.
- Inicialização explícita via `POST /api/v1/BetFounders/Init`, corpo `{"gameKey":"Aviator-10"}`.
- Autenticação com a sessão atual da aplicação, não com tokens capturados.
- Não exibe URL de lançamento, tokens, saldo inventado ou multiplicadores simulados.
- Dois painéis de valor/auto cashout. Apostas e cashout permanecem desativados.
- Nenhuma aposta, depósito, cashout ou autenticação com contas reais foi executada na validação.

## Bloqueio técnico: não é um cliente de apostas operacional

O ZIP tem frames binários do jogo, incluindo exemplos de `betHandler` e `betHistoryHandler`.
A captura começou depois da abertura do socket do jogo: não registou a sua URL, o upgrade de conexão,
o handshake inicial nem a autenticação. O comando completo de cashout também não foi confirmado.
O único `wsCreated` com endereço é `wss://api.engagd.tech/wsjackpot`, serviço de jackpot diferente.
Não é tecnicamente correto usá-lo como ligação Aviator ou inventar um endpoint.

A resposta de Init contém uma URL HTTPS de lançamento da experiência web do provedor.
Receber essa URL não equivale a autenticar um cliente Kotlin no WebSocket do jogo.
A app apenas confirma a sessão HTTP recebida e continua a indicar `WS não conectado`.

Para completar a integração real é necessária documentação do fornecedor ou uma captura autorizada
nova, iniciada ANTES da abertura do Aviator, com o endereço e o protocolo de sessão e comandos
completos. Exemplos de autenticação devem ser tratados em privado e redigidos antes de publicação.
Não devem ser pedidos nem enviados PINs, senhas ou chaves de conta em documentação pública.

## Segurança operacional

- Sem apostas automáticas, reenvio automático de POSTs ou repetição de ações financeiras.
- HTTP da integração Aviator não segue redirects nem tenta contornar recusas do serviço.
- Ao alterar/sair da sessão, a inicialização do jogo é cancelada e descartada.
- A imagem de avião é apenas um ícone de ligação pendente, não um jogo em execução.
- Campos/botões desativados são uma representação honesta do protocolo incompleto, não uma promessa de funcionamento.

## Validação

Workflow manual `android-native.yml`: compila e executa testes apenas no GitHub Actions.
Testes HTTP usam MockWebServer local, dados fictícios e nenhuma conta PrideBet.
Testes de interface abrem menu, tela, relógio, navegação e verificam os controlos bloqueados.
Resultados e capturas devem ser consultados na execução correspondente; a presença deste documento
não significa que o CI já tenha passado.
