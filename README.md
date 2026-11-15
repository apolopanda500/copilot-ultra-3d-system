# Copilot Ultra 3D System (Android + Hub/MCP Cloud + MT5)

Ecossistema integrado: **mascote flutuante no Android** + **hub/cérebro na nuvem** + **adaptador EA MQL5 para MetaTrader 5**.

## Estrutura do projeto

| Pasta | Papel |
|---|---|
| `android-mascot-app/` | App Android (Kotlin, overlay/mascote, acessibilidade, voz, modos, energia) |
| `nuvem_mcp_hub/` | Hub/Cérebro MCP (FastAPI) — deploy na nuvem (Render) |
| `mt5-adapter-ea/` | Adaptador EA do MetaTrader 5 (MQL5) |
| `docs/` | Documentação de uso, arquitetura e validação |
| `scripts/` | Scripts auxiliares (ex.: smoke tests) |

## Uso rápido (humano)

- **Gerenciador de modos (no app):** escolha um modo com 1 toque.
  - **Livre:** mascote ativo/observando, sem ações automáticas na tela.
  - **Tarefas:** foco em tarefas/recompensas (com segurança e contexto permitido).
  - **Trader:** foco em mercado/acompanhamento.
  - **Integral:** modo completo (estudo, criativo, social leitura, saúde, vigilância).
- **Turno:** botão **Iniciar turno (sem limite)** para trabalho contínuo; **Parar turno** para encerrar.
- **Voz:** comandos iniciam com **"Mascote, ..."** (quando voz ativa e sem mídia tocando, para não interferir em YouTube/música).
- **Energia:** modo economia pode atuar automaticamente conforme bateria (proteção e desempenho).

Mais detalhes: [`docs/MODOS_E_USO.md`](docs/MODOS_E_USO.md) e [`CHECKLIST_VALIDACAO.md`](CHECKLIST_VALIDACAO.md).

## Como Ativar o Modo Ultra Secreto

1. Arraste o mascote 3D para o canto inferior esquerdo da tela.
2. De 8 toques rapidos seguidos (reacoes progressivas em 4, 5, 6, 7 e 8).
3. Repita o mesmo gesto para selar e voltar ao Modo Normal.

## Parada de Emergencia (Kill-Switch)

- **Físico no celular:** pressione Volume Menos 3 vezes seguidas.
- **Remoto:** `POST /emergency/kill` com header `x-token`.

## Variaveis de Ambiente (Nuvem)

| Variavel | Descricao |
|---|---|
| `GEMINI_API_KEY` | Chave da API Google Gemini (AI Studio) |
| `GROQ_API_KEY` | Chave da API Groq |
| `GITHUB_TOKEN` | Fine-grained token (Contents: Read/Write) |
| `GITHUB_REPO` | `SEU_USUARIO/copilot-ultra-3d-system` |
| `COPILOT_TOKEN` | Token secreto compartilhado app<->hub |

## Deploy Rapido do Hub (Nuvem)

1. Suba este repo ao GitHub (privado).
2. No Koyeb/Render, crie Web Service apontando para `nuvem_mcp_hub/`.
3. Cadastre as 5 variaveis de ambiente acima.
4. Adicione a URL HTTPS gerada nas configuracoes do MT5 (WebRequest) e no Gist de descoberta do Android.

## Build do Android (GitHub Actions)

Push em `main` dispara o workflow `build_android_apk.yml`, que compila `app-release.apk` (assinado) e disponibiliza na aba Actions para download.

## Status de Producao (10/10)

- Hub em producao: https://copilot-ultra-3d-hub.onrender.com (health 200 OK, version 1.0.0-HC)
- CI: workflow `Build Android Mascot APK & Validate Hub` -> verde (ambos os jobs)
- applicationId preservado: `com.seuprojeto.copilot`
- Assinatura: `CN=Henrique De Carvalho` (copilot-release.jks)

## Permissoes (apenas as usadas de fato)

| Permissao | Motivo |
|---|---|
| SYSTEM_ALERT_WINDOW | Mascote flutuante sobre outros apps |
| INTERNET | Hub MCP + busca web |
| RECORD_AUDIO | Wake-word "Mascote" (SpeechRecognizer) |
| FOREGROUND_SERVICE / SPECIAL_USE / MICROPHONE | Servico 24/7 + mic em background (Android 14+) |
| RECEIVE_BOOT_COMPLETED | Ressurreicao ao ligar/reiniciar |
| REQUEST_IGNORE_BATTERY_OPTIMIZATIONS | Operacao 24/7 sem hibernar |
| VIBRATE | Feedback haptico |
| POST_NOTIFICATIONS | Notificacao permanente do FGS (Android 13+) |

## Variaveis de Ambiente (App Android - BuildConfig)

| Variavel (env) | local.properties | Descricao |
|---|---|---|
| HC_CLOUD_HUB_URL | copilot.hub.url | URL do Hub (default: Render) |
| HC_CLOUD_HUB_TOKEN | copilot.hub.token | Token secreto (nunca no git) |

## Checklist de Validacao 10/10

Ver `CHECKLIST_VALIDACAO.md`.
