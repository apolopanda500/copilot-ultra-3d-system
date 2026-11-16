# COPILOT ULTRA 3D SYSTEM

Assistente flutuante autônomo 24/7 para Android com renderização 3D nativa, inteligência artificial híbrida (online e 100% offline), visão computacional em tela, raciocínio paralelo quântico-inspirado, rede social multiusuário e integração em tempo real com MetaTrader 5 — sem custo recorrente de APIs.

---

## Evolução das Versões

| Versão | Edição | Principais Marcos Implementados |
| :--- | :--- | :--- |
| **`v1.0.0`** | **Core & RPG Edition** | Arquitetura modular (75+ arquivos, 11 pacotes), cofre PBKDF2 + AES-256/GCM, 60+ vozes IA + download dinâmico, sistema RPG completo (20 skins, 12 corpos, 10 classes), 9 modos de trabalho e automação 24/7. |
| **`v2.0.0`** | **Next-Gen Silhouette** | 12 silhuetas geométricas distintas com acessórios físicos, física de mola (*Spring Physics*), rastreamento ocular em tempo real e Lip-Sync reativo à voz TTS. |
| **`v3.0.0`** | **Quantum & FullBody** | Corpo 3D articulado via **Google Filament** (`.glb` procedural), cérebro híbrido online/offline com **MediaPipe GenAI** (Gemma/Llama), raciocínio paralelo com **Superposição Quântica** e blindagem **Pós-Quântica** (PBKDF2-SHA512 210k iterações). |
| **`v4.0.0`** | **Multimodal & Thermal** | Visão computacional offline de tela via **ML Kit**, memória semântica vetorial por similaridade de cosseno, governador térmico/bateria adaptativo e painel de telemetria ao vivo. |
| **`v4.3+`** | **Always-Online & Social** | Motor `AlwaysOnlineLiveEngine` com `WifiLock`, Command Center web em tempo real (`cloud_copilot_hub.py`), ponte **MetaTrader 5** (`CopilotLiveBridge.mq5`), progressão estendida e rede social multiusuário. |
| **`v5.0`** | **Global Multiplayer** | Artistas 25 níveis (MasterProgressionSystem), títulos equipáveis, conquistas auditáveis e internacionalização nativa (PT-BR/EN/ES). |
| **`v6.0`** | **Complete Global Edition** | Centro de Comando v5.0, persistência em disco, histórico de eventos, suíte de auditoria E2E (`scripts/validate_100_percent_e2e.py`) e CI próprio. |

---

## Pilares Tecnológicos

* **Renderização Híbrida 2.5D + 3D Nativo:** `FullBodyFilamentView` (PBR transparente) combinado com `NextGenSilhouetteRenderer`, `ExclusiveBodyVariantsFX` (asas, caudas, jetpacks, runas e capas) e `QuantumVisualRenderer` (Esfera de Bloch).
* **Cérebro Híbrido Sempre Vivo (24/7):** Alterna automaticamente entre nuvem gratuita (`Pollinations.ai`, `Open-Meteo`, `MarketData`) e inferência local offline no dispositivo (`LocalOfflineLlmRunner`), sincronizando aprendizados ao reconectar.
* **Percepção Visual e Memória Vetorial:** Leitura óptica instantânea da tela (`ScreenVisionAnalyzer`) e recuperação contextual por embeddings locais (`SemanticVectorMemory`).
* **Command Center & Ponte MT5:** Painel web ao vivo hospedado no Render com fila de comandos remotos (`/heartbeat`, `/comando`, `/social/feed`) e envio direto de ordens do MetaTrader 5 para a voz do mascote.
* **Segurança de Nível Bancário e Pós-Quântico:** `CryptoVault` + `PostQuantumVaultUpgrade` com sanitização estrita de backups (`ProgressBackupManager`).
* **Progressão Real & Social:** `MasterProgressionSystem` (25 níveis), `SocialMultiverseBridge` (multiusuário) e `UnifiedEcosystemRouter` (tudo interligado em tempo real).

---

## Estrutura do Repositório

```text
copilot-ultra-3d-system/
├── android-mascot-app/      # Aplicativo Android nativo (Kotlin + Java + Filament + MediaPipe)
├── nuvem_mcp_hub/           # Servidor FastAPI Command Center & Hub MCP (Render)
├── mt5-adapter-ea/          # Expert Advisor MQL5 para alertas de trade em tempo real
├── scripts/                 # Baterias de auditoria E2E, simulação e automação ADB
├── docs/                    # Documentação técnica, mapas de arquitetura e relatórios
└── render.yaml              # Blueprint de deploy contínuo na nuvem
```

---

## Instalação Rápida (APK)

### 1. Download Direto (Usuários)
Acesse a aba **Releases** deste repositório, baixe o arquivo `app-release.apk` mais recente e instale no seu dispositivo Android.

### 2. Compilação e Instalação via ADB (Desenvolvedores)
```powershell
cd android-mascot-app
.\gradlew.bat assembleRelease
adb install -r app\build\outputs\apk\release\app-release.apk
```

### 3. Instalação Opcional de Modelo LLM Offline (Modo Avião)
Para ativar respostas neurais 100% sem internet no aparelho, transfira um modelo quantizado (`.bin` ou `.task`) para o diretório privado do aplicativo:
```powershell
adb push gemma-2b-it-gpu-int4.bin /sdcard/Download/
adb shell run-as com.seuprojeto.copilot mkdir -p files/brain/
adb shell run-as com.seuprojeto.copilot cp /sdcard/Download/gemma-2b-it-gpu-int4.bin files/brain/
```

---

## Documentação Adicional

* [Arquitetura e Módulos](./docs/ARQUITETURA_E_MODULOS.md)
* [Guia de Personalização](./docs/GUIA_DE_PERSONALIZACAO.md)
* [Checklist de Validação](./docs/VALIDACAO_LONGA.md)
* [Segurança e Privacidade](./SECURITY.md)
* [Direitos Autorais](./AUTHOR_COPYRIGHT.md)
* [Manual Definitivo V6.0](./docs/MANUAL_DEFINITIVO_V6.md)
* [Relatório de Homologação E2E](./docs/RELATORIO_HOMOLOGACAO_100_E2E.md)
