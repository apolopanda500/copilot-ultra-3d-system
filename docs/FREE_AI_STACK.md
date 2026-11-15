# 🆓 Stack 100% Gratuita e Autônoma — Copilot Ultra 3D System

Este documento descreve **todos os componentes gratuitos** usados no projeto,
sem cartão de crédito, sem API key paga, e como manter o sistema rodando
**24/7 online sempre gratuito**.

---

## 1. Visão Geral

| Camada | Componente | Custo | API Key? | Limite |
|--------|-----------|-------|----------|--------|
| IA Texto/LLM | Groq + Gemini + Pollinations | Grátis | Opcional | Rate limits generosos |
| IA Imagens | Pollinations.ai + Puter.ai (txt2img) | Grátis | Não | Ilimitado (Puter) |
| IA Voz/TTS | Pollinations.ai + Puter.ai (txt2speech) | Grátis | Não | Ilimitado (Puter) |
| IA 3D | Pollinations.ai + Microsoft Trellis | Grátis | Não | Grátis |
| Backend/Hospedagem | Render (free tier) | Grátis | Não | Dorme após 15 min → veja Keepalive |
| Android | Kotlin + Canvas 2D + WebView (Puter.js) | Grátis | Não | APK assinado grátis |
| CI/CD | GitHub Actions | Grátis | Não | 2000 min/mês |
| MT5 | EA `.mq5` nativo (demo/real) | Grátis | Não | Depende da corretora |

**Custo total: R$ 0,00 por mês.**

---

## 2. Provedores de IA Gratuitos (sem cartão de crédito)

### 2.1 Pollinations.ai (já integrado no app)
- Imagens: `https://gen.pollinations.ai/image/{prompt}`
- Áudio/TTS: `https://gen.pollinations.ai/audio/{texto}?voice={voz}`
- 3D: `https://gen.pollinations.ai/3d/{texto}?model=microsoft/trellis-2`
- Texto: `https://text.pollinations.ai/{prompt}`
- Chave gratuita opcional: https://enter.pollinations.ai/keys

### 2.2 Puter.ai / Puter.js (NOVO — ilimitado, sem API key)
- TTS: `puter.ai.txt2speech()` — vozes AWS Polly, Gemini, xAI Grok, Speechify
- Imagens: `puter.ai.txt2img()` — Stable Diffusion XL
- Incluído via `PuterJsBridge.kt` (WebView no Android)
- Endpoints server-side: `/ai/imagem`, `/ai/voz`, `/ai/texto`, `/ai/3d/modelo`

### 2.3 Groq (LLM — já integrado no hub)
- Modelos: `llama-3.x`, `qwen`, `mixtral`, etc.
- Rate limit: generous free tier
- Chave: https://console.groq.com/

### 2.4 Google Gemini (LLM — já integrado no hub)
- Modelos: `gemini-*.flash`
- Rate limit: generous free tier
- Chave: https://aistudio.google.com/

---

## 3. Arquivos Novos (aditivos, nada substituído)

### Backend — `nuvem_mcp_hub/`
| Arquivo | Função |
|---------|--------|
| `puter_bridge.py` | Endpoints `/ai/*` para imagens, voz, texto e 3D gratuitos |
| `cloud_copilot_hub.py` | Registra `puter_bridge.router` (linhas 699-702) |

### Android — `android-mascot-app/.../copilot/`
| Arquivo | Função |
|---------|--------|
| `MascotCorpos.kt` | 12 variantes de corpos (Robô, Gata, Dragão, Alienígena, Astronauta, Anjo, Ninja, Ciborgue, Fada, Samurai, Demônio, Mago Cósmico) com níveis de desbloqueio |
| `MascotRoupas.kt` | 12 trajes (Aventureiro, Piloto, Cozinheiro, Cavaleiro, Bruxo, Pirata, Super-Herói, Senhor do Tempo, Reina do Gelo, Reina Élfica, Imperador, Deus Cósmico) |
| `MascotVozes.kt` | 5 provedores de voz grátis (Pollinations, Puter Polly/Gemini/xAI/Speechify) + ~45 vozes |
| `PuterJsBridge.kt` | Bridge WebView para Puter.js (TTS + imagens ilimitados client-side) |

### CI/CD — `.github/workflows/`
| Arquivo | Função |
|---------|--------|
| `keepalive.yml` | Cron a cada 14 min fazendo ping ao `/health` e `/ai/health` do Render para **não dormir nunca** |
