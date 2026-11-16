# COPILOT ULTRA 3D SYSTEM

Assistente flutuante autônomo 24/7 para Android com renderização 3D nativa, inteligência artificial híbrida (online e 100% offline), visão computacional em tela, raciocínio paralelo quântico-inspirado, rede social multiusuário e integração em tempo real com MetaTrader 5 — sem custo recorrente de APIs.

---

## Evolução das Versões

| Versão | Edição | Principais Marcos Implementados |
| :--- | :--- | :--- |
| **`v1.0.0`** | **Core & RPG Edition** | Arquitetura modular em 11 pacotes, cofre PBKDF2 + AES-256/GCM, 60+ vozes IA + download dinâmico, sistema RPG (20 skins, 12 corpos, 10 classes), 9 modos de trabalho e automação 24/7. |
| **`v2.0.0`** | **Next-Gen Silhouette** | 12 silhuetas geométricas distintas com acessórios físicos articulados, física de mola (*Spring Physics*), rastreamento ocular em tempo real e Lip-Sync reativo à voz TTS. |
| **`v3.0.0`** | **Quantum & FullBody** | Corpo 3D articulado via **Google Filament** (`.glb` procedural), cérebro híbrido online/offline com **MediaPipe GenAI** (Gemma/Llama), raciocínio paralelo com **Superposição Quântica** e blindagem **Pós-Quântica** (PBKDF2-SHA512 210k iterações). |
| **`v4.0.0`** | **Multimodal & Thermal** | Visão computacional offline de tela via **ML Kit**, memória semântica vetorial por similaridade de cosseno (128D), governador térmico/bateria adaptativo e painel de telemetria ao vivo. |
| **`v5.0.0`** | **Command Center & RPG 25** | Painel web ao vivo no Render (`cloud_copilot_hub.py`), progressão exponencial de 25 níveis (`MasterProgressionSystem`), títulos equipáveis, conquistas auditáveis e suporte multi-idioma (PT-BR/EN/ES). |
| **`v7.0.0`** | **Global Arena & MT5 Shield** | Ranking Global ao vivo, sistema de Clãs, Duelos PvP assíncronos, Backup Pós-Quântico Zero-Knowledge na nuvem, suporte Wear OS e Escudo Econômico automático para MetaTrader 5. |
| **`v8.2.0`** | **Living Soul & Outfits** | Ciclo vital 24h (acordar, trabalhar, descansar, dormir), clima e cotações em tempo real, espelhamento comportamental (`HumanMirroringEngine`), 8 trajes reais e 6 armas equipáveis. |
| **`v9.6.0`** | **Unified Window & Auto-Apps** | Detecção automática de aplicativos por modo (`AutoAppModeMatcher`), modo Gamer & Recompensas (`GamePlayAndLearnEngine`), Central de Atividades limpa, janela unificada (nuvem + mascote), 4 cantos com trava de passeio e renderização GPU 60 FPS. |

---

## Pilares Tecnológicos

* **Renderização Híbrida 2.5D + 3D Nativo:** `FullBodyFilamentView` (PBR transparente) combinado com `NextGenSilhouetteRenderer`, `OutfitAndArmorRenderer` (8 trajes reais), `MascotWeaponsAndMovesFX` (6 armas + acrobacias) e `QuantumVisualRenderer` (Esfera de Bloch).
* **Cérebro Híbrido Sempre Vivo (24/7):** Alterna automaticamente entre nuvem gratuita (`Pollinations.ai`, `Open-Meteo`, `MarketData`) e inferência local offline no dispositivo (`LocalOfflineLlmRunner`), sincronizando aprendizados ao reconectar.
* **Percepção Visual, Jogos & Automação:** Leitura óptica da tela (`ScreenVisionAnalyzer`), aprendizado contínuo de aplicativos (`AutoAppModeMatcher`) e execução de turnos/recompensas em jogos (`GamePlayAndLearnEngine`) com trava estrita de segurança no modo Livre.
* **Command Center & Ponte MT5:** Painel web ao vivo hospedado no Render com fila de comandos remotos (`/heartbeat`, `/comando`, `/social/feed`, `/v7/ranking`) e envio direto de ordens do MetaTrader 5 para a voz do mascote.
* **Segurança Pós-Quântica:** `CryptoVault` + `PostQuantumVaultUpgrade` (PBKDF2-SHA512 + AES-256/GCM) com backup Zero-Knowledge na nuvem.

---

## Estrutura do Repositório

```text
copilot-ultra-3d-system/
├── android-mascot-app/      # Aplicativo Android nativo (Kotlin + Java + Filament + MediaPipe)
├── nuvem_mcp_hub/           # Servidor FastAPI Command Center & Hub MCP (Render)
├── mt5-adapter-ea/          # Expert Advisor MQL5 para alertas e escudo econômico
├── scripts/                 # Baterias de auditoria E2E, Doctor360 e validadores de UI
├── docs/                    # Relatórios de homologação, inventário de UI e manuais
└── render.yaml              # Blueprint de deploy contínuo na nuvem
```

---

## Instalação Rápida (APK)

### 1. Download Direto (Usuários)
Acesse a aba [**Releases**](https://github.com) deste repositório, baixe o arquivo **`app-release.apk`** da versão mais recente e instale no seu dispositivo Android.

### 2. Compilação e Instalação via ADB (Desenvolvedores)
```powershell
cd android-mascot-app
.\gradlew.bat assembleRelease
adb install -r app\build\outputs\apk\release\app-release.apk
```

### 3. Instalação Opcional de Modelo LLM Offline (Modo Avião)
Para ativar respostas neurais 100% sem internet no aparelho, transfira um modelo quantizado (`.bin` ou `.task`, como `gemma-2b-it-gpu-int4.bin`) para o diretório privado do aplicativo:
```powershell
adb push gemma-2b-it-gpu-int4.bin /sdcard/Download/
adb shell run-as com.seuprojeto.copilot mkdir -p files/brain/
adb shell run-as com.seuprojeto.copilot cp /sdcard/Download/gemma-2b-it-gpu-int4.bin files/brain/
```

---

## Documentação Adicional

* [Arquitetura e Módulos](./ARQUITETURA_E_MODULOS.md)
* [Guia de Personalização](./GUIA_DE_PERSONALIZACAO.md)
* [Checklist de Validação](./CHECKLIST_VALIDACAO.md)
* [Segurança e Privacidade](./SECURITY.md)
* [Direitos Autorais](./AUTHOR_COPYRIGHT.md)
* [Manual Definitivo](./docs/MANUAL_DEFINITIVO_V6.md)
* [Relatório de Homologação E2E](./docs/RELATORIO_HOMOLOGACAO_100_E2E.md)
* [Inventário Completo da UI](./docs/RELATORIO_INVENTARIO_UI.md)
