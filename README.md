# Copilot Ultra 3D System (Android + MCP Cloud + MT5)

Ecossistema autonomo: Mascote 3D flutuante no Android + Cerebro Multimodal MCP na nuvem + Adaptador EA MQL5 para o MetaTrader 5.

## Estrutura

| Pasta | Papel |
|---|---|
| `android-mascot-app/` | App Android (Kotlin + SceneView 3D + Acessibilidade) |
| `nuvem_mcp_hub/` | Servidor Cerebro MCP (FastAPI + Gemini/Groq) — deploy na nuvem |
| `mt5-adapter-ea/` | Adaptador EA do MetaTrader 5 (MQL5) |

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

Push em `main` dispara o workflow `build_android_apk.yml`, que compila `app-debug.apk` e disponibiliza na aba Actions para download.
