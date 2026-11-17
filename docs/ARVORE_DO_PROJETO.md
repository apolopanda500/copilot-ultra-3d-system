# 🌳 Árvore Completa do Projeto — Copilot Ultra 3D System

> Gerada automaticamente a partir do código-fonte (cada arquivo com seu objetivo).
> Para entender o "porquê" das camadas, veja `docs/ARQUITETURA_CAMADAS.md`.

## Como ler
- Cada arquivo lista: pacote/módulo · objetivo (do cabeçalho) · tipos principais.
- Ordem por pasta, igual ao disco.


## 📱 Aplicativo Android (Kotlin + Java)

_127 arquivos_


### `android-mascot-app/app/`
- `build.gradle.kts` (4 KB) — (sem cabeçalho)

### `android-mascot-app/app/src/main/`
- `AndroidManifest.xml` (6 KB) — (sem cabeçalho)

### `android-mascot-app/app/src/main/java/com/seuprojeto/copilot/`
- `AccountManager.kt` (4 KB) — PROJETO: Copilot Ultra 3D System (Conta do app - segurança padrão) — tipos: AccountManager
- `AdaptiveBatteryGovernor.kt` (5 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System (Battery Governor & Modo Economia) — tipos: AdaptiveBatteryGovernor
- `AdSweeper.kt` (16 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: AdSweeper
- `Anuncios.kt` (9 KB) — PROJETO: Copilot Ultra 3D System (Inteligência de anúncios) — tipos: Anuncios

### `android-mascot-app/app/src/main/java/com/seuprojeto/copilot/automation/engine/`
- `AlwaysOnlineLiveEngine.kt` (8 KB) — PROJETO: Copilot Ultra 3D System - AlwaysOnlineLiveEngine — tipos: LiveCloudStatus, AlwaysOnlineLiveEngine
- `AutoAppModeMatcher.kt` (6 KB) — `com.seuprojeto.copilot.automation.engine` — Detector Automático de Apps por Modo — zero configuração manual. — tipos: AutoAppModeMatcher
- `FullBody3DController.kt` (4 KB) — PROJETO: Copilot Ultra 3D System - FullBody3DController (v3.0) — tipos: FullBodyPoseState, FullBody3DController
- `GamePlayAndLearnEngine.kt` (7 KB) — `com.seuprojeto.copilot.automation.engine` — Motor de Visão & Execução Gamer. — tipos: GamePlayAndLearnEngine
- `LiveMascotAutonomyLoop.kt` (4 KB) — `com.seuprojeto.copilot.automation.engine` — PROJETO: Copilot Ultra 3D System (Autonomia Viva do Mascote) — tipos: LiveMascotAutonomyLoop
- `LivingCompanionCycle.kt` (7 KB) — `com.seuprojeto.copilot.automation.engine` — Motor de Ciclo Vital 24h do mascote (horario de Brasilia): — tipos: EstadoVitalMascote, LivingCompanionCycle
- `LocalOfflineLlmRunner.kt` (5 KB) — PROJETO: Copilot Ultra 3D System - LocalOfflineLlmRunner (v3.0) — tipos: LocalOfflineLlmRunner
- `QuantumCoreV4Integration.kt` (2 KB) — `com.seuprojeto.copilot.automation.engine` — Stub compilável de integração v4.0. — tipos: V4State, PowerProfile, QuantumCoreV4Integration
- `RealActionAndThoughtEngine.kt` (12 KB) — `com.seuprojeto.copilot.automation.engine` — Motor de Pensamentos & Ações Reais (Anti-Repetição): — tipos: RealActionAndThoughtEngine
- `ScreenActionAgent.kt` (1 KB) — `com.seuprojeto.copilot.automation.engine` — Agente Autonomo de Fluxo em Tela (Screen-Action Loop). — tipos: ScreenActionAgent
- `SmartConnectivityBrain.kt` (5 KB) — `com.seuprojeto.copilot.automation.engine` — Detector real de internet viva + IA online prioritária. — tipos: SmartConnectivityBrain
- `SmartWorkModesEngine.kt` (13 KB) — `com.seuprojeto.copilot.automation.engine` — Motor dos Modos de Trabalho Automáticos (1 toque = ativa tudo): — tipos: ModoTrabalhoUltra, SmartWorkModesEngine
- `UnifiedEcosystemRouter.kt` (4 KB) — `com.seuprojeto.copilot.automation.engine` — PROJETO: Copilot Ultra 3D System - UnifiedEcosystemRouter — tipos: UnifiedEcosystemRouter
- `V7HyperModules.kt` (6 KB) — `com.seuprojeto.copilot.automation.engine` — Módulos da Geracao v7.0 (Global Network & MT5 Shield): — tipos: V7HyperModules

### `android-mascot-app/app/src/main/java/com/seuprojeto/copilot/`
- `AutopilotEngine.kt` (3 KB) — PROJETO: Copilot Ultra 3D System (Autopilot 24/7) — tipos: AutopilotEngine
- `AutoRevive.kt` (3 KB) — PROJETO: Copilot Ultra 3D System (Auto-reviver 24/7) — tipos: AutoRevive, ReviveReceiver
- `BibliotecaConhecimento.kt` (21 KB) — PROJETO: Copilot Ultra 3D System (Biblioteca de Conhecimento) — tipos: BibliotecaConhecimento
- `BootReceiver.kt` (1 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: BootReceiver
- `BrokerVault.kt` (8 KB) — PROJETO: Copilot Ultra 3D System (Cofre de corretoras - 100% no celular) — tipos: BrokerVault
- `CicloTrabalho.kt` (15 KB) — PROJETO: Copilot Ultra 3D System (Ciclo de trabalho autônomo) — tipos: CicloTrabalho
- `CicloVida.kt` (3 KB) — PROJETO: Copilot Ultra 3D System — tipos: CicloVida
- `ClimaTempo.kt` (3 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: ClimaTempo
- `ComportamentoMascote.kt` (2 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: EstadoMascote, ComportamentoMascote
- `ConfiguracaoApps.kt` (3 KB) — PROJETO: Copilot Ultra 3D System — tipos: ConfiguracaoApps

### `android-mascot-app/app/src/main/java/com/seuprojeto/copilot/configuracoes/`
- `GlobalLocalizationEngine.kt` (2 KB) — `com.seuprojeto.copilot.configuracoes` — PROJETO: Copilot Ultra 3D System - GlobalLocalizationEngine — tipos: GlobalLocalizationEngine

### `android-mascot-app/app/src/main/java/com/seuprojeto/copilot/`
- `CopilotAccessibilityService.kt` (24 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: CopilotAccessibilityService
- `CopilotCoreState.kt` (1 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: CopilotMode, CopilotCoreState
- `CopilotDesignSystem.kt` (16 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System (Design System Unificado 2026/2027) — tipos: CopilotDesignSystem
- `CopilotInteligencia.kt` (2 KB) — PROJETO: Copilot Ultra 3D System (Camada de Inteligência do ciclo) — tipos: CopilotInteligencia
- `CopilotSettings.kt` (12 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: VoicePersona, MascotSize, CopilotSettings
- `CryptoVault.kt` (3 KB) — PROJETO: Copilot Ultra 3D System (Cofre criptográfico - Android Keystore) — tipos: CryptoVault
- `CustomVoiceLibrary.kt` (6 KB) — `com.seuprojeto.copilot` — Biblioteca de vozes (built-in + personalizadas/baixadas/importadas). — tipos: VoiceSourceType, CustomVoiceProfile, CustomVoiceLibrary
- `DashboardActivity.kt` (1 KB) — `com.seuprojeto.copilot` — tipos: DashboardActivity

### `android-mascot-app/app/src/main/java/com/seuprojeto/copilot/data/memory/`
- `CentralEventHub.kt` (2 KB) — `com.seuprojeto.copilot.data.memory` — Central unica de logs, mensagens e avisos de todo o app. — tipos: CategoriaEvento, EventoCentralizado, CentralEventHub
- `HumanMirroringEngine.kt` (3 KB) — `com.seuprojeto.copilot.data.memory` — PROJETO: Copilot Ultra 3D System (Espelhamento Comportamental Humano) — tipos: HumanMirroringEngine
- `SafeReadingGuard.kt` (4 KB) — `com.seuprojeto.copilot.data.memory` — Blindagem única contra erros de leitura: — tipos: SafeReadingGuard

### `android-mascot-app/app/src/main/java/com/seuprojeto/copilot/`
- `DjController.kt` (5 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System (Controle de MP3 / DJ / Mídia por voz) — tipos: DjController

### `android-mascot-app/app/src/main/java/com/seuprojeto/copilot/domain/rpg/`
- `MascotLifeCycle.kt` (4 KB) — `com.seuprojeto.copilot.domain.rpg` — Fases da vida do mascote — começo, meio e fim, com renascimento. — tipos: FaseVida, CicloVida, MascotLifeCycle
- `MasterProgressionSystem.kt` (12 KB) — PROJETO: Copilot Ultra 3D System - MasterProgressionSystem — tipos: PatenteNivel, ConquistaMestre, HabilidadeSistema, MasterProgressionSystem
- `RealProgressionEngine.kt` (6 KB) — `com.seuprojeto.copilot.domain.rpg` — PROJETO: Copilot Ultra 3D System - RealProgressionEngine — tipos: ObjetivoNivel, RegistroXpReal, RealProgressionEngine

### `android-mascot-app/app/src/main/java/com/seuprojeto/copilot/`
- `DynamicEndpointManager.kt` (4 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: DynamicEndpointManager
- `GeneroMascote.java` (1 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System
- `GlobalSearchEngine.kt` (8 KB) — `com.seuprojeto.copilot` — Motor de busca global (indexação leve em memória). — tipos: SearchResult, TipoItem, SearchItem, GlobalSearchEngine
- `HistoryActivity.kt` (1 KB) — `com.seuprojeto.copilot` — tipos: HistoryActivity
- `HumanIdleWatcher.kt` (3 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: HumanIdleWatcher
- `LivingMemory.kt` (4 KB) — PROJETO: Copilot Ultra 3D System (Memória viva real) — tipos: LivingMemory
- `LocalVoicePlayer.kt` (3 KB) — `com.seuprojeto.copilot` — Player local para vozes personalizadas/baixadas (arquivos). — tipos: LocalVoicePlayer
- `LoginActivity.kt` (14 KB) — PROJETO: Copilot Ultra 3D System (Tela inicial - login e criação de conta) — tipos: LoginActivity
- `MainActivity.kt` (118 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System (Dashboard AAA 2026/2027 - 4 Abas) — tipos: MainActivity
- `MarketData.kt` (30 KB) — PROJETO: Copilot Ultra 3D System (Cotações REAIS de mercado) — tipos: MarketData
- `MascotAppearanceCatalog.kt` (6 KB) — `com.seuprojeto.copilot` — Catálogo expandido de aparências/skins do mascote flutuante. — tipos: Rarity, ElementTag, MascotAppearance, MascotAppearanceCatalog
- `MascotAvatarView.kt` (27 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: MascotAvatarView
- `MascotBrain.kt` (11 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System (Cerebra Local) — tipos: MascotBrain
- `MascotBubbleView.kt` (3 KB) — PROJETO: Copilot Ultra 3D System (Pensamentos e falas flutuantes) — tipos: MascotBubbleView
- `MascotCorpos.kt` (4 KB) — PROJETO: Copilot Ultra 3D System (Corpos e Variantes do Mascote) — tipos: MascotCorpo, MascotCorpos
- `MascoteArte.java` (35 KB) — `com.seuprojeto.copilot` — ARTE DO MASCOTE (desenho do personagem no Canvas).
- `MascotExpressao.kt` (1 KB) — PROJETO: Copilot Ultra 3D System (Expressão facial em tempo real) — tipos: MascotExpressao
- `MascotGamerProgression.kt` (5 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System (RPG Levels, Skills & Trader Academy) — tipos: MascotStats, MascotGamerProgression
- `MascotInteractionController.kt` (12 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: MascotInteractionController
- `MascotInventory.kt` (7 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System (Inventário RPG + Missões Diárias) — tipos: InventarioItem, MissaoDiaria, MascotInventory
- `MascotOverlayService.kt` (63 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: MascotOverlayService
- `MascotParticleView.kt` (4 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: MascotParticleView
- `MascotPose.kt` (1 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: MascotPose
- `MascotPresenceController.kt` (6 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: PresenceState, MascotPresenceController
- `MascotPreviewView.kt` (2 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System (Pré-visualização de trajes) — tipos: MascotPreviewView
- `MascotProgressSave.kt` (7 KB) — `com.seuprojeto.copilot` — Persistência completa/robusta do perfil RPG do mascote (save unificado). — tipos: MascotProfileState, MascotProgressSave
- `MascotReactionHudView.kt` (4 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: MascotReactionHudView
- `MascotRoupas.kt` (3 KB) — PROJETO: Copilot Ultra 3D System (Roupas e Guarda-roupa do Mascote) — tipos: MascotRoupa, MascotRoupas
- `MascotRpgCatalog.kt` (5 KB) — `com.seuprojeto.copilot` — Catálogo RPG expandido: classes, habilidades, efeitos e filtros. — tipos: RpgClassDef, RpgSkillDef, RpgEffectDef, RpgFilterState
- `MascotRpgEngine.kt` (9 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System (RPG Character & Wardrobe Engine) — tipos: MascotGender, SkinTier, RpgMascotSkin, MascotRpgEngine
- `MascotSkeletalAnimator.kt` (4 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: MascotSkeletalAnimator
- `MascotVisualEngine.kt` (14 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: MascotVisualEngine
- `MascotVozes.kt` (5 KB) — PROJETO: Copilot Ultra 3D System (Vozes IA Gratuitas do Mascote) — tipos: ProvedorVozGratis, MascotVozes
- `MascotWardrobe.kt` (2 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System (Guarda-roupa / Classes RPG) — tipos: MascotClass, MascotWardrobe
- `MascotWorldSystem.kt` (7 KB) — `com.seuprojeto.copilot` — Sistema de Radar e Mapa (mundos/zonas) para o mascote flutuante. — tipos: MapZone, RadarPing, MascotWorldSystem
- `MemoriaPorApp.kt` (3 KB) — PROJETO: Copilot Ultra 3D System — tipos: MemoriaPorApp
- `MiniChartView.kt` (41 KB) — PROJETO: Copilot Ultra 3D System (Gráfico de CANDLES operacional - OHLC real) — tipos: MiniChartView
- `MiniRadarHudRenderer.kt` (4 KB) — `com.seuprojeto.copilot` — HUD de mini-radar desenhado no canvas do mascote (overlay). — tipos: MiniRadarHudRenderer
- `MissionEngine.kt` (11 KB) — PROJETO: Copilot Ultra 3D System (Missões diárias, semanais e mensais) — tipos: MissionPeriodo, Missao, MissionEngine
- `ModosTrabalho.kt` (7 KB) — PROJETO: Copilot Ultra 3D System — tipos: ModoTrabalho, ModosTrabalho
- `NeuralMemoryDatabase.kt` (3 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: NeuralMemoryDatabase
- `NextGenSilhouetteRenderer.kt` (40 KB) — PROJETO: Copilot Ultra 3D System - NextGenSilhouetteRenderer (v2.0) — tipos: NextGenSilhouetteRenderer
- `OnboardingWizardActivity.kt` (26 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System (Onboarding Humano & Wizard de Permissoes) — tipos: OnboardingWizardActivity
- `PlanoMissoes.kt` (6 KB) — PROJETO: Copilot Ultra 3D System (Mini-plano ao vivo de missões) — tipos: PlanoMissoes
- `PollinationsFree.kt` (2 KB) — PROJETO: Copilot Ultra 3D System — tipos: PollinationsFree
- `ProgressBackupManager.kt` (6 KB) — `com.seuprojeto.copilot` — Exporta/importa MascotProgressSave criptografado via CryptoVault, — tipos: BackupImportResult, ProgressBackupManager
- `PuterJsBridge.kt` (4 KB) — PROJETO: Copilot Ultra 3D System (Puter.js Bridge para Android) — tipos: PuterJsBridge
- `RealTimeSelfHealing.kt` (3 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System (Auto-Cura & Telemetria em Tempo Real) — tipos: RealTimeSelfHealing
- `ScreenEventLog.kt` (2 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System (Log de eventos da tela em tempo real) — tipos: ScreenEventLog
- `SecretUnlockController.kt` (5 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: SecretUnlockController

### `android-mascot-app/app/src/main/java/com/seuprojeto/copilot/services/external/`
- `SocialMultiverseBridge.kt` (4 KB) — `com.seuprojeto.copilot.services.external` — PROJETO: Copilot Ultra 3D System - SocialMultiverseBridge — tipos: SocialMultiverseBridge

### `android-mascot-app/app/src/main/java/com/seuprojeto/copilot/`
- `SessaoManager.kt` (9 KB) — PROJETO: Copilot Ultra 3D System (Camada de login local + nuvem) — tipos: SessaoManager
- `SmartAudioCopilotEngine.kt` (21 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: SmartAudioCopilotEngine
- `SmoothMascotMotionController.kt` (5 KB) — `com.seuprojeto.copilot` — Controlador único de posição do mascote: curva humana (smootherstep), subpixel — tipos: SmoothMascotMotionController
- `SoMVisualTagger.kt` (3 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System (Set-of-Mark Visual Grounding 2026) — tipos: SoMVisualTagger
- `StableScrollView.kt` (2 KB) — PROJETO: Copilot Ultra 3D System — tipos: StableScrollView
- `Supervisor24h.kt` (2 KB) — PROJETO: Copilot Ultra 3D System — tipos: Supervisor24h
- `TarefasAutomaticas.kt` (6 KB) — PROJETO: Copilot Ultra 3D System (Primeiras tarefas reais) — tipos: TarefasAutomaticas
- `TechnicalAnalysis.kt` (11 KB) — PROJETO: Copilot Ultra 3D System (Motor de análise técnica REAL) — tipos: TechnicalAnalysis
- `TiposMascote.java` (1 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System

### `android-mascot-app/app/src/main/java/com/seuprojeto/copilot/ui/design/`
- `ActivityCenterCard.kt` (8 KB) — `com.seuprojeto.copilot.ui.design` — PROJETO: Copilot Ultra 3D System — tipos: ActivityCenterCard
- `DailyLifeActionsFX.kt` (8 KB) — `com.seuprojeto.copilot.ui.design` — Acoes cotidianas do mascote desenhadas ancoradas ao corpo no mesmo canvas — tipos: AcaoCotidianaMascote, DailyLifeActionsFX
- `ExclusiveBodyVariantsFX.kt` (19 KB) — PROJETO: Copilot Ultra 3D System - ExclusiveBodyVariantsFX — tipos: ExclusiveBodyVariantsFX
- `FullBodyFilamentView.kt` (8 KB) — PROJETO: Copilot Ultra 3D System - FullBodyFilamentView (v3.0) — tipos: FullBodyFilamentView
- `GenderSystemReal.kt` (3 KB) — `com.seuprojeto.copilot.ui.design` — GenderSystemReal — fachada única de verdade para o gênero do mascote. — tipos: GenderSystemReal
- `GlobalArenaSocialCard.kt` (11 KB) — `com.seuprojeto.copilot.ui.design` — Card da Aba Nucleo: Ranking Global ao vivo, Criar/Entrar em Cla, — tipos: GlobalArenaSocialCard
- `LiveTelemetryCard.kt` (3 KB) — `com.seuprojeto.copilot.ui.design` — tipos: LiveTelemetryCard
- `MascotWeaponsAndMovesFX.kt` (9 KB) — `com.seuprojeto.copilot.ui.design` — PROJETO: Copilot Ultra 3D System (Armas Equipadas & Movimentos Divertidos) — tipos: MascotWeaponsAndMovesFX
- `MasterProgressionCard.kt` (5 KB) — `com.seuprojeto.copilot.ui.design` — PROJETO: Copilot Ultra 3D System - MasterProgressionCard — tipos: MasterProgressionCard
- `OutfitAndArmorRenderer.kt` (10 KB) — `com.seuprojeto.copilot.ui.design` — Trajes reais desenhados sobre o tronco/ombros/peitoral do mascote. — tipos: TrajeMascote, OutfitAndArmorRenderer
- `ProceduralGlbGenerator.kt` (8 KB) — PROJETO: Copilot Ultra 3D System - ProceduralGlbGenerator (v3.0) — tipos: ProceduralGlbGenerator
- `SocialCommunityCard.kt` (9 KB) — `com.seuprojeto.copilot.ui.design` — PROJETO: Copilot Ultra 3D System - SocialCommunityCard — tipos: SocialCommunityCard
- `WorkModesSelectorCard.kt` (6 KB) — `com.seuprojeto.copilot.ui.design` — Painel dos 9 Modos de Trabalho em 1 Toque: — tipos: WorkModesSelectorCard

### `android-mascot-app/app/src/main/java/com/seuprojeto/copilot/`
- `VoiceDownloader.kt` (6 KB) — `com.seuprojeto.copilot` — Gerenciador de vozes baixadas/importadas (registro local e metadados). — tipos: StatusDownload, BaixadoVoceMetadata, VoiceDownloader, VoiceDownloaderInstance
- `WakeCommandDispatcher.kt` (54 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System — tipos: WakeCommandDispatcher
- `WatchToEarnEngine.kt` (10 KB) — `com.seuprojeto.copilot` — PROJETO: Copilot Ultra 3D System (WatchToEarn + Metas + Energia) — tipos: WatchToEarnEngine

### `android-mascot-app/app/src/main/res/drawable/`
- `ic_launcher_custom.xml` (1 KB) — (sem cabeçalho)

### `android-mascot-app/app/src/main/res/xml/`
- `accessibility_service_config.xml` (0 KB) — (sem cabeçalho)
- `network_security_config.xml` (1 KB) — (sem cabeçalho)

### `android-mascot-app/./`
- `build.gradle.kts` (0 KB) — (sem cabeçalho)
- `settings.gradle.kts` (0 KB) — (sem cabeçalho)

## ☁️ Hub na nuvem (FastAPI · Render)

_6075 arquivos_


### `nuvem_mcp_hub/.venv/Lib/site-packages/aiohappyeyeballs/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_staggered.py` (7 KB) — (sem cabeçalho)
- `impl.py` (9 KB) — (sem cabeçalho)
- `types.py` (0 KB) — (sem cabeçalho)
- `utils.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/aiohttp/`
- `__init__.py` (8 KB) — (sem cabeçalho)
- `_cookie_helpers.py` (16 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/aiohttp/_websocket/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `helpers.py` (5 KB) — (sem cabeçalho)
- `models.py` (3 KB) — tipos: WSCloseCode, WSMsgType, WSMessage, WSMessageTextBytes
- `reader.py` (1 KB) — (sem cabeçalho)
- `reader_py.py` (26 KB) — tipos: WebSocketDataQueue, WebSocketReader
- `writer.py` (11 KB) — tipos: WebSocketWriter

### `nuvem_mcp_hub/.venv/Lib/site-packages/aiohttp/`
- `abc.py` (8 KB) — tipos: AbstractRouter, AbstractMatchInfo, AbstractView, ResolveResult
- `base_protocol.py` (5 KB) — tipos: BaseProtocol
- `client.py` (66 KB) — tipos: _RequestOptions, _WSConnectOptions, ClientTimeout, ClientSession
- `client_exceptions.py` (11 KB) — tipos: ClientError, ClientResponseError, ContentTypeError, WSServerHandshakeError
- `client_middleware_digest_auth.py` (19 KB) — tipos: DigestAuthChallenge, DigestAuthMiddleware
- `client_middlewares.py` (2 KB) — (sem cabeçalho)
- `client_proto.py` (14 KB) — tipos: ResponseHandler
- `client_reqrep.py` (63 KB) — tipos: ContentDisposition, _RequestInfo, RequestInfo, Fingerprint
- `client_ws.py` (20 KB) — tipos: ClientWSTimeout, ClientWebSocketResponse
- `compression_utils.py` (18 KB) — tipos: TooManyMembersError, ZLibCompressObjProtocol, ZLibDecompressObjProtocol, ZLibBackendProtocol
- `connector.py` (70 KB) — tipos: _DeprecationWaiter, Connection, _ConnectTunnelConnection, _TransportPlaceholder
- `cookiejar.py` (39 KB) — tipos: _RestrictedCookieUnpickler, CookieJar, _UnlimitedCookieJar, DummyCookieJar
- `formdata.py` (6 KB) — tipos: FormData
- `hdrs.py` (8 KB) — (sem cabeçalho)
- `helpers.py` (32 KB) — tipos: noop, BasicAuth, ProxyInfo, MimeType
- `http.py` (2 KB) — (sem cabeçalho)
- `http_exceptions.py` (3 KB) — tipos: HttpProcessingError, BadHttpMessage, HttpBadRequest, PayloadEncodingError
- `http_parser.py` (49 KB) — tipos: RawRequestMessage, RawResponseMessage, PayloadState, ParseState
- `http_websocket.py` (1 KB) — (sem cabeçalho)
- `http_writer.py` (13 KB) — tipos: HttpVersion, StreamWriter
- `log.py` (0 KB) — (sem cabeçalho)
- `multipart.py` (45 KB) — tipos: BadContentDispositionHeader, BadContentDispositionParam, MultipartResponseWrapper, BodyPartReader
- `payload.py` (41 KB) — tipos: LookupError, Order, payload_type, PayloadRegistry
- `payload_streamer.py` (2 KB) — tipos: _stream_wrapper, streamer, StreamWrapperPayload, StreamPayload
- `pytest_plugin.py` (13 KB) — tipos: AiohttpClient, AiohttpServer, AiohttpRawServer
- `resolver.py` (11 KB) — tipos: ThreadedResolver, AsyncResolver, _DNSResolverManager
- `streams.py` (24 KB) — tipos: EofStream, AsyncStreamIterator, ChunkTupleAsyncStreamIterator, StreamReader
- `tcp_helpers.py` (1 KB) — (sem cabeçalho)
- `test_utils.py` (24 KB) — tipos: BaseTestServer, TestServer, RawTestServer, TestClient
- `tracing.py` (14 KB) — tipos: TraceConfig, TraceRequestStartParams, TraceRequestChunkSentParams, TraceResponseChunkReceivedParams
- `typedefs.py` (2 KB) — tipos: Middleware
- `web.py` (18 KB) — (sem cabeçalho)
- `web_app.py` (19 KB) — tipos: Application, CleanupError, CleanupContext
- `web_exceptions.py` (10 KB) — tipos: NotAppKeyWarning, HTTPException, HTTPError, HTTPRedirection
- `web_fileresponse.py` (16 KB) — tipos: _FileResponseResult, FileResponse
- `web_log.py` (8 KB) — tipos: KeyMethod, AccessLogger
- `web_middlewares.py` (4 KB) — (sem cabeçalho)
- `web_protocol.py` (32 KB) — tipos: RequestPayloadError, PayloadAccessError, _ErrInfo, RequestHandler
- `web_request.py` (35 KB) — tipos: FileField, BaseRequest, Request
- `web_response.py` (30 KB) — tipos: ContentCoding, StreamResponse, Response
- `web_routedef.py` (6 KB) — tipos: AbstractRouteDef, RouteDef, StaticDef, RouteTableDef
- `web_runner.py` (12 KB) — tipos: GracefulExit, BaseSite, TCPSite, UnixSite
- `web_server.py` (3 KB) — tipos: Server
- `web_urldispatcher.py` (43 KB) — tipos: _InfoDict, AbstractResource, AbstractRoute, UrlMappingMatchInfo
- `web_ws.py` (28 KB) — tipos: WebSocketReady, WebSocketResponse
- `worker.py` (9 KB) — tipos: GunicornWebWorker, GunicornUVLoopWebWorker

### `nuvem_mcp_hub/.venv/Lib/site-packages/aiohttp_fast_zlib/`
- `__init__.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/aiosignal/`
- `__init__.py` (2 KB) — tipos: Signal

### `nuvem_mcp_hub/.venv/Lib/site-packages/annotated_doc/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `main.py` (1 KB) — tipos: Doc

### `nuvem_mcp_hub/.venv/Lib/site-packages/annotated_types/`
- `__init__.py` (13 KB) — tipos: SupportsGt, SupportsGe, SupportsLt, SupportsLe
- `test_cases.py` (6 KB) — tipos: Case

### `nuvem_mcp_hub/.venv/Lib/site-packages/anyio/`
- `__init__.py` (7 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/anyio/_backends/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_asyncio.py` (110 KB) — tipos: CancelScope, TaskState, _AsyncioTaskStatus, TaskGroup
- `_trio.py` (45 KB) — tipos: CancelScope, _TrioTaskStatus, TaskGroup, ReceiveStreamWrapper

### `nuvem_mcp_hub/.venv/Lib/site-packages/anyio/_core/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_asyncio_selector_thread.py` (5 KB) — tipos: Selector
- `_concurrency_utils.py` (4 KB) — (sem cabeçalho)
- `_contextmanagers.py` (7 KB) — tipos: _SupportsCtxMgr, _SupportsAsyncCtxMgr, ContextManagerMixin, AsyncContextManagerMixin
- `_eventloop.py` (7 KB) — (sem cabeçalho)
- `_exceptions.py` (5 KB) — tipos: BrokenResourceError, BrokenWorkerProcess, BrokenWorkerInterpreter, BusyResourceError
- `_fileio.py` (33 KB) — tipos: AsyncFile, _PathIterator, Path
- `_futures.py` (6 KB) — tipos: Future
- `_resources.py` (0 KB) — (sem cabeçalho)
- `_signals.py` (1 KB) — (sem cabeçalho)
- `_sockets.py` (35 KB) — tipos: TCPConnectable, UNIXConnectable
- `_streams.py` (2 KB) — tipos: create_memory_object_stream
- `_subprocesses.py` (8 KB) — (sem cabeçalho)
- `_synchronization.py` (21 KB) — tipos: EventStatistics, CapacityLimiterStatistics, LockStatistics, ConditionStatistics
- `_tasks.py` (15 KB) — tipos: _IgnoredTaskStatus, CancelScope, TaskHandle
- `_tempfile.py` (20 KB) — tipos: TemporaryFile, NamedTemporaryFile, SpooledTemporaryFile, TemporaryDirectory
- `_testing.py` (2 KB) — tipos: TaskInfo
- `_typedattr.py` (3 KB) — tipos: TypedAttributeSet, TypedAttributeProvider

### `nuvem_mcp_hub/.venv/Lib/site-packages/anyio/`
- `_lazyimport.py` (6 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/anyio/abc/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `_eventloop.py` (11 KB) — tipos: AsyncBackend
- `_resources.py` (1 KB) — tipos: AsyncResource
- `_sockets.py` (13 KB) — tipos: SocketAttribute, _SocketProvider, SocketStream, UNIXSocketStream
- `_streams.py` (7 KB) — tipos: UnreliableObjectReceiveStream, UnreliableObjectSendStream, UnreliableObjectStream, ObjectReceiveStream
- `_subprocesses.py` (2 KB) — tipos: Process
- `_tasks.py` (7 KB) — tipos: TaskStatus, TaskGroup
- `_testing.py` (2 KB) — tipos: TestRunner

### `nuvem_mcp_hub/.venv/Lib/site-packages/anyio/`
- `from_thread.py` (23 KB) — tipos: _BlockingAsyncContextManager, _BlockingPortalTaskStatus, BlockingPortal, BlockingPortalProvider
- `functools.py` (12 KB) — tipos: _InitialMissingType, AsyncCacheInfo, AsyncCacheParameters, _LRUMethodWrapper
- `itertools.py` (16 KB) — tipos: _IterableAsyncIterator, _TeeLink, _TeeState, _TeeAsyncIterator
- `lowlevel.py` (6 KB) — tipos: EventLoopToken, _NoValueSet, RunvarToken, RunVar
- `pytest_plugin.py` (14 KB) — tipos: FreePortFactory

### `nuvem_mcp_hub/.venv/Lib/site-packages/anyio/streams/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `buffered.py` (7 KB) — tipos: BufferedByteReceiveStream, BufferedByteStream, BufferedConnectable
- `file.py` (5 KB) — tipos: FileStreamAttribute, _BaseFileStream, FileReadStream, FileWriteStream
- `memory.py` (12 KB) — tipos: MemoryObjectStreamStatistics, _MemoryObjectItemReceiver, _MemoryObjectStreamState, MemoryObjectReceiveStream
- `stapled.py` (5 KB) — tipos: StapledByteStream, StapledObjectStream, MultiListener
- `text.py` (6 KB) — tipos: TextReceiveStream, TextSendStream, TextStream, TextConnectable
- `tls.py` (16 KB) — tipos: TLSAttribute, TLSStream, TLSListener, TLSConnectable

### `nuvem_mcp_hub/.venv/Lib/site-packages/anyio/`
- `to_interpreter.py` (7 KB) — (sem cabeçalho)
- `to_process.py` (10 KB) — (sem cabeçalho)
- `to_thread.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/`
- `appdirs.py` (24 KB) — tipos: AppDirs

### `nuvem_mcp_hub/.venv/Lib/site-packages/attr/`
- `__init__.py` (2 KB) — tipos: AttrsInstance
- `_cmp.py` (4 KB) — (sem cabeçalho)
- `_compat.py` (3 KB) — tipos: _AnnotationExtractor
- `_config.py` (1 KB) — (sem cabeçalho)
- `_funcs.py` (16 KB) — (sem cabeçalho)
- `_make.py` (104 KB) — tipos: _Nothing, _CacheHashWrapper, _Attributes, _ClassBuilder
- `_next_gen.py` (26 KB) — (sem cabeçalho)
- `_version_info.py` (2 KB) — tipos: VersionInfo
- `converters.py` (4 KB) — (sem cabeçalho)
- `exceptions.py` (2 KB) — tipos: FrozenError, FrozenInstanceError, FrozenAttributeError, AttrsAttributeNotFoundError
- `filters.py` (2 KB) — (sem cabeçalho)
- `setters.py` (2 KB) — (sem cabeçalho)
- `validators.py` (21 KB) — tipos: _InstanceOfValidator, _MatchesReValidator, _OptionalValidator, _InValidator

### `nuvem_mcp_hub/.venv/Lib/site-packages/attrs/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `converters.py` (0 KB) — (sem cabeçalho)
- `exceptions.py` (0 KB) — (sem cabeçalho)
- `filters.py` (0 KB) — (sem cabeçalho)
- `setters.py` (0 KB) — (sem cabeçalho)
- `validators.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/autograd/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `builtins.py` (6 KB) — tipos: SequenceBox, DictBox, TupleMeta, tuple
- `core.py` (12 KB) — tipos: VJPNode, JVPNode, VSpace, SparseBox
- `differential_operators.py` (8 KB) — (sem cabeçalho)
- `extend.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/autograd/misc/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `fixed_points.py` (1 KB) — (sem cabeçalho)
- `flatten.py` (1 KB) — (sem cabeçalho)
- `optimizers.py` (3 KB) — (sem cabeçalho)
- `tracers.py` (2 KB) — tipos: ConstGraphNode, FullGraphNode

### `nuvem_mcp_hub/.venv/Lib/site-packages/autograd/numpy/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `fft.py` (5 KB) — (sem cabeçalho)
- `linalg.py` (11 KB) — (sem cabeçalho)
- `numpy_boxes.py` (4 KB) — tipos: ArrayBox
- `numpy_jvps.py` (10 KB) — (sem cabeçalho)
- `numpy_vjps.py` (32 KB) — (sem cabeçalho)
- `numpy_vspaces.py` (4 KB) — tipos: ArrayVSpace, ComplexArrayVSpace
- `numpy_wrapper.py` (5 KB) — tipos: r_class, c_class
- `random.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/autograd/scipy/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `integrate.py` (3 KB) — (sem cabeçalho)
- `linalg.py` (4 KB) — (sem cabeçalho)
- `signal.py` (6 KB) — (sem cabeçalho)
- `special.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/autograd/scipy/stats/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `beta.py` (1 KB) — (sem cabeçalho)
- `chi2.py` (1 KB) — (sem cabeçalho)
- `dirichlet.py` (1 KB) — (sem cabeçalho)
- `gamma.py` (1 KB) — (sem cabeçalho)
- `multivariate_normal.py` (2 KB) — (sem cabeçalho)
- `norm.py` (3 KB) — (sem cabeçalho)
- `poisson.py` (1 KB) — (sem cabeçalho)
- `t.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/autograd/`
- `test_util.py` (3 KB) — (sem cabeçalho)
- `tracer.py` (4 KB) — tipos: Node, TraceStack, Box
- `util.py` (1 KB) — (sem cabeçalho)
- `wrap_util.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/autoray/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `_version.py` (1 KB) — (sem cabeçalho)
- `autoray.py` (86 KB) — tipos: Leaf, Composed, InjectDtypeDevice, AutoNamespace
- `compiler.py` (11 KB) — tipos: CompilePython, CompileJax, CompileTensorFlow, CompileTorch

### `nuvem_mcp_hub/.venv/Lib/site-packages/autoray/experimental/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `complexity_tracing.py` (7 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/autoray/lazy/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `core.py` (56 KB) — tipos: Function, Placeholder, LazyArray
- `draw.py` (25 KB) — (sem cabeçalho)
- `linalg.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/cachetools/`
- `__init__.py` (24 KB) — tipos: Cache, FIFOCache, LFUCache, LRUCache
- `_cached.py` (3 KB) — tipos: _WrapperBase, _BasicWrapper, _LockedWrapper, _ConditionWrapper
- `_cachedmethod.py` (5 KB) — tipos: _WrapperBase, _BasicWrapper, _LockedWrapper, _ConditionWrapper
- `_decorator.py` (6 KB) — tipos: _BasicMixin, _LockedMixin, _ConditionMixin, _InfoMixin
- `_descriptor.py` (6 KB) — tipos: _MethodDescriptor, _Unbound
- `func.py` (3 KB) — tipos: _UnboundTTLCache
- `keys.py` (2 KB) — tipos: _HashedTuple

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/`
- `__init__.py` (16 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/abstract/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `alpaca.py` (17 KB) — tipos: ImplicitAPI
- `apex.py` (4 KB) — tipos: ImplicitAPI
- `aster.py` (24 KB) — tipos: ImplicitAPI
- `backpack.py` (10 KB) — tipos: ImplicitAPI
- `bequant.py` (18 KB) — tipos: ImplicitAPI
- `bigone.py` (6 KB) — tipos: ImplicitAPI
- `binance.py` (113 KB) — tipos: ImplicitAPI
- `binancecoinm.py` (113 KB) — tipos: ImplicitAPI
- `binanceus.py` (120 KB) — tipos: ImplicitAPI
- `binanceusdm.py` (113 KB) — tipos: ImplicitAPI
- `bingx.py` (33 KB) — tipos: ImplicitAPI
- `bit2c.py` (4 KB) — tipos: ImplicitAPI
- `bitbank.py` (4 KB) — tipos: ImplicitAPI
- `bitbns.py` (5 KB) — tipos: ImplicitAPI
- `bitfinex.py` (21 KB) — tipos: ImplicitAPI
- `bitflyer.py` (4 KB) — tipos: ImplicitAPI
- `bitget.py` (142 KB) — tipos: ImplicitAPI
- `bithumb.py` (9 KB) — tipos: ImplicitAPI
- `bitopro.py` (4 KB) — tipos: ImplicitAPI
- `bitrue.py` (10 KB) — tipos: ImplicitAPI
- `bitso.py` (5 KB) — tipos: ImplicitAPI
- `bitstamp.py` (34 KB) — tipos: ImplicitAPI
- `bitteam.py` (4 KB) — tipos: ImplicitAPI
- `bittrade.py` (15 KB) — tipos: ImplicitAPI
- `bitvavo.py` (5 KB) — tipos: ImplicitAPI
- `blockchaincom.py` (3 KB) — tipos: ImplicitAPI
- `blofin.py` (16 KB) — tipos: ImplicitAPI
- `btcbox.py` (1 KB) — tipos: ImplicitAPI
- `btcmarkets.py` (4 KB) — tipos: ImplicitAPI
- `btcturk.py` (3 KB) — tipos: ImplicitAPI
- `btse.py` (22 KB) — tipos: ImplicitAPI
- `bullish.py` (11 KB) — tipos: ImplicitAPI
- `bybit.py` (74 KB) — tipos: ImplicitAPI
- `bybiteu.py` (74 KB) — tipos: ImplicitAPI
- `bybitid.py` (74 KB) — tipos: ImplicitAPI
- `bydfi.py` (9 KB) — tipos: ImplicitAPI
- `cex.py` (4 KB) — tipos: ImplicitAPI
- `coinbase.py` (16 KB) — tipos: ImplicitAPI
- `coinbaseexchange.py` (14 KB) — tipos: ImplicitAPI
- `coinbaseinternational.py` (17 KB) — tipos: ImplicitAPI
- `coincheck.py` (4 KB) — tipos: ImplicitAPI
- `coinmate.py` (9 KB) — tipos: ImplicitAPI
- `coinone.py` (10 KB) — tipos: ImplicitAPI
- `coinsph.py` (14 KB) — tipos: ImplicitAPI
- `coinspot.py` (10 KB) — tipos: ImplicitAPI
- `cryptocom.py` (25 KB) — tipos: ImplicitAPI
- `cryptomus.py` (5 KB) — tipos: ImplicitAPI
- `deepcoin.py` (12 KB) — tipos: ImplicitAPI
- `delta.py` (7 KB) — tipos: ImplicitAPI
- `deribit.py` (20 KB) — tipos: ImplicitAPI
- `derive.py` (16 KB) — tipos: ImplicitAPI
- `digifinex.py` (13 KB) — tipos: ImplicitAPI
- `dydx.py` (9 KB) — tipos: ImplicitAPI
- `extended.py` (10 KB) — tipos: ImplicitAPI
- `fmfwio.py` (18 KB) — tipos: ImplicitAPI
- `foxbit.py` (4 KB) — tipos: ImplicitAPI
- `gate.py` (65 KB) — tipos: ImplicitAPI
- `gateeu.py` (65 KB) — tipos: ImplicitAPI
- `gemini.py` (17 KB) — tipos: ImplicitAPI
- `grvt.py` (12 KB) — tipos: ImplicitAPI
- `hashkey.py` (11 KB) — tipos: ImplicitAPI
- `hibachi.py` (4 KB) — tipos: ImplicitAPI
- `hitbtc.py` (18 KB) — tipos: ImplicitAPI
- `hollaex.py` (3 KB) — tipos: ImplicitAPI
- `htx.py` (84 KB) — tipos: ImplicitAPI
- `hyperliquid.py` (0 KB) — tipos: ImplicitAPI
- `independentreserve.py` (6 KB) — tipos: ImplicitAPI
- `indodax.py` (3 KB) — tipos: ImplicitAPI
- `kraken.py` (7 KB) — tipos: ImplicitAPI
- `krakenfutures.py` (7 KB) — tipos: ImplicitAPI
- `kucoin.py` (52 KB) — tipos: ImplicitAPI
- `kucoinfutures.py` (52 KB) — tipos: ImplicitAPI
- `latoken.py` (8 KB) — tipos: ImplicitAPI
- `lbank.py` (10 KB) — tipos: ImplicitAPI
- `lighter.py` (7 KB) — tipos: ImplicitAPI
- `luno.py` (5 KB) — tipos: ImplicitAPI
- `mercado.py` (3 KB) — tipos: ImplicitAPI
- `mexc.py` (38 KB) — tipos: ImplicitAPI
- `modetrade.py` (21 KB) — tipos: ImplicitAPI
- `mudrex.py` (4 KB) — tipos: ImplicitAPI
- `myokx.py` (75 KB) — tipos: ImplicitAPI
- `nado.py` (2 KB) — tipos: ImplicitAPI
- `ndax.py` (14 KB) — tipos: ImplicitAPI
- `okx.py` (75 KB) — tipos: ImplicitAPI
- `okxus.py` (75 KB) — tipos: ImplicitAPI
- `onetrading.py` (4 KB) — tipos: ImplicitAPI
- `p2b.py` (2 KB) — tipos: ImplicitAPI
- `pacifica.py` (11 KB) — tipos: ImplicitAPI
- `paradex.py` (17 KB) — tipos: ImplicitAPI
- `paymium.py` (3 KB) — tipos: ImplicitAPI
- `phemex.py` (18 KB) — tipos: ImplicitAPI
- `poloniex.py` (15 KB) — tipos: ImplicitAPI
- `polymarket.py` (5 KB) — tipos: ImplicitAPI

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/abstract/prediction/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `binance.py` (3 KB) — tipos: ImplicitAPI
- `hyperliquid.py` (0 KB) — tipos: ImplicitAPI
- `kalshi.py` (13 KB) — tipos: ImplicitAPI
- `limitless.py` (10 KB) — tipos: ImplicitAPI
- `myriad.py` (5 KB) — tipos: ImplicitAPI
- `opinion.py` (3 KB) — tipos: ImplicitAPI
- `polymarket.py` (18 KB) — tipos: ImplicitAPI
- `predictfun.py` (4 KB) — tipos: ImplicitAPI
- `sxbet.py` (5 KB) — tipos: ImplicitAPI

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/abstract/`
- `revolutx.py` (3 KB) — tipos: ImplicitAPI
- `tokocrypto.py` (5 KB) — tipos: ImplicitAPI
- `toobit.py` (15 KB) — tipos: ImplicitAPI
- `upbit.py` (8 KB) — tipos: ImplicitAPI
- `weex.py` (17 KB) — tipos: ImplicitAPI
- `whitebit.py` (21 KB) — tipos: ImplicitAPI
- `woo.py` (19 KB) — tipos: ImplicitAPI
- `woofipro.py` (22 KB) — tipos: ImplicitAPI
- `xt.py` (38 KB) — tipos: ImplicitAPI
- `zaif.py` (5 KB) — tipos: ImplicitAPI
- `zebpay.py` (8 KB) — tipos: ImplicitAPI

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/`
- `alpaca.py` (98 KB) — tipos: alpaca
- `apex.py` (85 KB) — tipos: apex
- `aster.py` (200 KB) — tipos: aster

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/async_support/`
- `__init__.py` (16 KB) — (sem cabeçalho)
- `alpaca.py` (99 KB) — tipos: alpaca
- `apex.py` (86 KB) — tipos: apex
- `aster.py` (201 KB) — tipos: aster
- `backpack.py` (153 KB) — tipos: backpack

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/async_support/base/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `exchange.py` (147 KB) — tipos: BaseExchange, Exchange
- `prediction_exchange.py` (77 KB) — tipos: PredictionExchange
- `throttler.py` (4 KB) — tipos: Throttler

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/async_support/base/ws/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `cache.py` (14 KB) — tipos: Delegate, BaseCache, ArrayCache, ArrayCacheByTimestamp
- `client.py` (21 KB) — tipos: Client
- `functions.py` (1 KB) — (sem cabeçalho)
- `future.py` (3 KB) — tipos: Future
- `order_book.py` (4 KB) — tipos: OrderBook, CountedOrderBook, IndexedOrderBook
- `order_book_side.py` (6 KB) — tipos: OrderBookSide, CountedOrderBookSide, IndexedOrderBookSide, Asks

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/async_support/`
- `bequant.py` (1 KB) — tipos: bequant
- `bigone.py` (98 KB) — tipos: bigone
- `binance.py` (765 KB) — tipos: binance
- `binancecoinm.py` (2 KB) — tipos: binancecoinm
- `binanceus.py` (12 KB) — tipos: binanceus
- `binanceusdm.py` (3 KB) — tipos: binanceusdm
- `bingx.py` (314 KB) — tipos: bingx
- `bit2c.py` (44 KB) — tipos: bit2c
- `bitbank.py` (51 KB) — tipos: bitbank
- `bitbns.py` (52 KB) — tipos: bitbns
- `bitfinex.py` (173 KB) — tipos: bitfinex
- `bitflyer.py` (49 KB) — tipos: bitflyer
- `bitget.py` (593 KB) — tipos: bitget
- `bithumb.py` (149 KB) — tipos: bithumb
- `bitopro.py` (77 KB) — tipos: bitopro
- `bitrue.py` (143 KB) — tipos: bitrue
- `bitso.py` (80 KB) — tipos: bitso
- `bitstamp.py` (117 KB) — tipos: bitstamp
- `bitteam.py` (106 KB) — tipos: bitteam
- `bittrade.py` (97 KB) — tipos: bittrade
- `bitvavo.py` (116 KB) — tipos: bitvavo
- `blockchaincom.py` (53 KB) — tipos: blockchaincom
- `blofin.py` (163 KB) — tipos: blofin
- `btcbox.py` (33 KB) — tipos: btcbox
- `btcmarkets.py` (59 KB) — tipos: btcmarkets
- `btcturk.py` (43 KB) — tipos: btcturk
- `btse.py` (179 KB) — tipos: btse
- `bullish.py` (138 KB) — tipos: bullish
- `bybit.py` (478 KB) — tipos: bybit
- `bybiteu.py` (3 KB) — tipos: bybiteu
- `bybitid.py` (2 KB) — tipos: bybitid
- `bydfi.py` (133 KB) — tipos: bydfi
- `cex.py` (77 KB) — tipos: cex
- `coinbase.py` (247 KB) — tipos: coinbase
- `coinbaseexchange.py` (94 KB) — tipos: coinbaseexchange
- `coinbaseinternational.py` (150 KB) — tipos: coinbaseinternational
- `coincheck.py` (42 KB) — tipos: coincheck
- `coinmate.py` (55 KB) — tipos: coinmate
- `coinone.py` (54 KB) — tipos: coinone
- `coinsph.py` (104 KB) — tipos: coinsph
- `coinspot.py` (34 KB) — tipos: coinspot
- `cryptocom.py` (157 KB) — tipos: cryptocom
- `cryptomus.py` (50 KB) — tipos: cryptomus
- `deepcoin.py` (133 KB) — tipos: deepcoin
- `delta.py` (182 KB) — tipos: delta
- `deribit.py` (177 KB) — tipos: deribit
- `derive.py` (208 KB) — tipos: derive
- `digifinex.py` (186 KB) — tipos: digifinex
- `dydx.py` (111 KB) — tipos: dydx
- `extended.py` (158 KB) — tipos: extended
- `fmfwio.py` (1 KB) — tipos: fmfwio
- `foxbit.py` (87 KB) — tipos: foxbit
- `gate.py` (381 KB) — tipos: gate
- `gateeu.py` (2 KB) — tipos: gateeu
- `gemini.py` (93 KB) — tipos: gemini
- `grvt.py` (155 KB) — tipos: grvt
- `hashkey.py` (200 KB) — tipos: hashkey
- `hibachi.py` (97 KB) — tipos: hibachi
- `hitbtc.py` (164 KB) — tipos: hitbtc
- `hollaex.py` (84 KB) — tipos: hollaex
- `htx.py` (460 KB) — tipos: htx
- `hyperliquid.py` (217 KB) — tipos: hyperliquid
- `independentreserve.py` (47 KB) — tipos: independentreserve
- `indodax.py` (63 KB) — tipos: indodax
- `kraken.py` (157 KB) — tipos: kraken
- `krakenfutures.py` (165 KB) — tipos: krakenfutures
- `kucoin.py` (548 KB) — tipos: kucoin
- `kucoinfutures.py` (5 KB) — tipos: kucoinfutures
- `latoken.py` (91 KB) — tipos: latoken
- `lbank.py` (130 KB) — tipos: lbank
- `lighter.py` (159 KB) — tipos: lighter
- `luno.py` (77 KB) — tipos: luno
- `mercado.py` (42 KB) — tipos: mercado
- `mexc.py` (279 KB) — tipos: mexc
- `modetrade.py` (141 KB) — tipos: modetrade
- `mudrex.py` (62 KB) — tipos: mudrex
- `myokx.py` (2 KB) — tipos: myokx
- `nado.py` (138 KB) — tipos: nado
- `ndax.py` (120 KB) — tipos: ndax
- `okx.py` (451 KB) — tipos: okx
- `okxus.py` (2 KB) — tipos: okxus
- `onetrading.py` (84 KB) — tipos: onetrading
- `p2b.py` (61 KB) — tipos: p2b
- `pacifica.py` (160 KB) — tipos: pacifica
- `paradex.py` (148 KB) — tipos: paradex
- `paymium.py` (27 KB) — tipos: paymium
- `phemex.py` (269 KB) — tipos: phemex
- `poloniex.py` (171 KB) — tipos: poloniex
- `polymarket.py` (118 KB) — tipos: polymarket
- `revolutx.py` (66 KB) — tipos: revolutx
- `tokocrypto.py` (134 KB) — tipos: tokocrypto
- `toobit.py` (148 KB) — tipos: toobit
- `upbit.py` (106 KB) — tipos: upbit
- `weex.py` (201 KB) — tipos: weex
- `whitebit.py` (192 KB) — tipos: whitebit
- `woo.py` (212 KB) — tipos: woo
- `woofipro.py` (150 KB) — tipos: woofipro
- `xt.py` (256 KB) — tipos: xt
- `zaif.py` (34 KB) — tipos: zaif
- `zebpay.py` (83 KB) — tipos: zebpay

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/`
- `backpack.py` (153 KB) — tipos: backpack

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/base/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `decimal_to_precision.py` (9 KB) — (sem cabeçalho)
- `errors.py` (5 KB) — tipos: BaseError, ExchangeError, AuthenticationError, PermissionDenied
- `exchange.py` (440 KB) — tipos: BaseExchange, Exchange
- `order_router.py` (168 KB) — tipos: OrderRouter
- `precise.py` (10 KB) — tipos: Precise
- `types.py` (22 KB) — tipos: Entry, FeeInterface, TradingFeeInterface, DepositWithdrawFeeNetwork

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/`
- `bequant.py` (1 KB) — tipos: bequant
- `bigone.py` (98 KB) — tipos: bigone
- `binance.py` (762 KB) — tipos: binance
- `binancecoinm.py` (2 KB) — tipos: binancecoinm
- `binanceus.py` (12 KB) — tipos: binanceus
- `binanceusdm.py` (3 KB) — tipos: binanceusdm
- `bingx.py` (312 KB) — tipos: bingx
- `bit2c.py` (44 KB) — tipos: bit2c
- `bitbank.py` (50 KB) — tipos: bitbank
- `bitbns.py` (52 KB) — tipos: bitbns
- `bitfinex.py` (172 KB) — tipos: bitfinex
- `bitflyer.py` (49 KB) — tipos: bitflyer
- `bitget.py` (590 KB) — tipos: bitget
- `bithumb.py` (148 KB) — tipos: bithumb
- `bitopro.py` (76 KB) — tipos: bitopro
- `bitrue.py` (142 KB) — tipos: bitrue
- `bitso.py` (79 KB) — tipos: bitso
- `bitstamp.py` (116 KB) — tipos: bitstamp
- `bitteam.py` (106 KB) — tipos: bitteam
- `bittrade.py` (96 KB) — tipos: bittrade
- `bitvavo.py` (116 KB) — tipos: bitvavo
- `blockchaincom.py` (52 KB) — tipos: blockchaincom
- `blofin.py` (162 KB) — tipos: blofin
- `btcbox.py` (33 KB) — tipos: btcbox
- `btcmarkets.py` (59 KB) — tipos: btcmarkets
- `btcturk.py` (43 KB) — tipos: btcturk
- `btse.py` (178 KB) — tipos: btse
- `bullish.py` (137 KB) — tipos: bullish
- `bybit.py` (476 KB) — tipos: bybit
- `bybiteu.py` (3 KB) — tipos: bybiteu
- `bybitid.py` (1 KB) — tipos: bybitid
- `bydfi.py` (132 KB) — tipos: bydfi
- `cex.py` (76 KB) — tipos: cex
- `coinbase.py` (246 KB) — tipos: coinbase
- `coinbaseexchange.py` (94 KB) — tipos: coinbaseexchange
- `coinbaseinternational.py` (149 KB) — tipos: coinbaseinternational
- `coincheck.py` (42 KB) — tipos: coincheck
- `coinmate.py` (54 KB) — tipos: coinmate
- `coinone.py` (54 KB) — tipos: coinone
- `coinsph.py` (104 KB) — tipos: coinsph
- `coinspot.py` (34 KB) — tipos: coinspot
- `cryptocom.py` (156 KB) — tipos: cryptocom
- `cryptomus.py` (50 KB) — tipos: cryptomus
- `deepcoin.py` (133 KB) — tipos: deepcoin
- `delta.py` (182 KB) — tipos: delta
- `deribit.py` (176 KB) — tipos: deribit
- `derive.py` (207 KB) — tipos: derive
- `digifinex.py` (185 KB) — tipos: digifinex
- `dydx.py` (111 KB) — tipos: dydx
- `extended.py` (157 KB) — tipos: extended
- `fmfwio.py` (1 KB) — tipos: fmfwio
- `foxbit.py` (87 KB) — tipos: foxbit
- `gate.py` (379 KB) — tipos: gate
- `gateeu.py` (2 KB) — tipos: gateeu
- `gemini.py` (92 KB) — tipos: gemini
- `grvt.py` (154 KB) — tipos: grvt
- `hashkey.py` (199 KB) — tipos: hashkey
- `hibachi.py` (96 KB) — tipos: hibachi
- `hitbtc.py` (163 KB) — tipos: hitbtc
- `hollaex.py` (83 KB) — tipos: hollaex
- `htx.py` (458 KB) — tipos: htx
- `hyperliquid.py` (216 KB) — tipos: hyperliquid
- `independentreserve.py` (47 KB) — tipos: independentreserve
- `indodax.py` (63 KB) — tipos: indodax
- `kraken.py` (156 KB) — tipos: kraken
- `krakenfutures.py` (165 KB) — tipos: krakenfutures
- `kucoin.py` (545 KB) — tipos: kucoin
- `kucoinfutures.py` (5 KB) — tipos: kucoinfutures
- `latoken.py` (90 KB) — tipos: latoken
- `lbank.py` (130 KB) — tipos: lbank
- `lighter.py` (158 KB) — tipos: lighter
- `luno.py` (77 KB) — tipos: luno
- `mercado.py` (42 KB) — tipos: mercado
- `mexc.py` (277 KB) — tipos: mexc
- `modetrade.py` (140 KB) — tipos: modetrade
- `mudrex.py` (61 KB) — tipos: mudrex
- `myokx.py` (2 KB) — tipos: myokx
- `nado.py` (138 KB) — tipos: nado
- `ndax.py` (120 KB) — tipos: ndax
- `okx.py` (450 KB) — tipos: okx
- `okxus.py` (2 KB) — tipos: okxus
- `onetrading.py` (84 KB) — tipos: onetrading
- `p2b.py` (61 KB) — tipos: p2b
- `pacifica.py` (159 KB) — tipos: pacifica
- `paradex.py` (147 KB) — tipos: paradex
- `paymium.py` (27 KB) — tipos: paymium
- `phemex.py` (268 KB) — tipos: phemex
- `poloniex.py` (170 KB) — tipos: poloniex
- `polymarket.py` (117 KB) — tipos: polymarket

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/prediction/`
- `__init__.py` (5 KB) — (sem cabeçalho)
- `binance.py` (85 KB) — tipos: binance
- `hyperliquid.py` (95 KB) — tipos: hyperliquid
- `kalshi.py` (122 KB) — tipos: kalshi
- `limitless.py` (150 KB) — tipos: limitless
- `myriad.py` (179 KB) — tipos: myriad
- `opinion.py` (98 KB) — tipos: opinion
- `polymarket.py` (161 KB) — tipos: polymarket
- `predictfun.py` (196 KB) — tipos: predictfun
- `sxbet.py` (133 KB) — tipos: sxbet

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/pro/`
- `__init__.py` (11 KB) — (sem cabeçalho)
- `alpaca.py` (29 KB) — tipos: alpaca
- `apex.py` (45 KB) — tipos: apex
- `aster.py` (96 KB) — tipos: aster
- `backpack.py` (76 KB) — tipos: backpack
- `bequant.py` (2 KB) — tipos: bequant
- `binance.py` (282 KB) — tipos: binance
- `binancecoinm.py` (1 KB) — tipos: binancecoinm
- `binanceus.py` (3 KB) — tipos: binanceus
- `binanceusdm.py` (2 KB) — tipos: binanceusdm
- `bingx.py` (77 KB) — tipos: bingx
- `bitfinex.py` (50 KB) — tipos: bitfinex
- `bitget.py` (126 KB) — tipos: bitget
- `bithumb.py` (45 KB) — tipos: bithumb
- `bitopro.py` (20 KB) — tipos: bitopro
- `bitrue.py` (35 KB) — tipos: bitrue
- `bitstamp.py` (41 KB) — tipos: bitstamp
- `bittrade.py` (25 KB) — tipos: bittrade
- `bitvavo.py` (78 KB) — tipos: bitvavo
- `blockchaincom.py` (30 KB) — tipos: blockchaincom
- `blofin.py` (42 KB) — tipos: blofin
- `bullish.py` (34 KB) — tipos: bullish
- `bybit.py` (116 KB) — tipos: bybit
- `bybiteu.py` (4 KB) — tipos: bybiteu
- `bybitid.py` (4 KB) — tipos: bybitid
- `bydfi.py` (46 KB) — tipos: bydfi
- `cex.py` (60 KB) — tipos: cex
- `coinbase.py` (43 KB) — tipos: coinbase
- `coinbaseexchange.py` (41 KB) — tipos: coinbaseexchange
- `coinbaseinternational.py` (91 KB) — tipos: coinbaseinternational
- `coincheck.py` (8 KB) — tipos: coincheck
- `coinone.py` (16 KB) — tipos: coinone
- `cryptocom.py` (63 KB) — tipos: cryptocom
- `deepcoin.py` (53 KB) — tipos: deepcoin
- `deribit.py` (47 KB) — tipos: deribit
- `derive.py` (46 KB) — tipos: derive
- `dydx.py` (16 KB) — tipos: dydx
- `extended.py` (35 KB) — tipos: extended
- `gate.py` (104 KB) — tipos: gate
- `gateeu.py` (1 KB) — tipos: gateeu
- `gemini.py` (39 KB) — tipos: gemini
- `grvt.py` (40 KB) — tipos: grvt
- `hashkey.py` (37 KB) — tipos: hashkey
- `hitbtc.py` (69 KB) — tipos: hitbtc
- `hollaex.py` (23 KB) — tipos: hollaex
- `htx.py` (123 KB) — tipos: htx
- `hyperliquid.py` (80 KB) — tipos: hyperliquid
- `independentreserve.py` (12 KB) — tipos: independentreserve
- `kraken.py` (78 KB) — tipos: kraken
- `krakenfutures.py` (72 KB) — tipos: krakenfutures
- `kucoin.py` (148 KB) — tipos: kucoin
- `kucoinfutures.py` (5 KB) — tipos: kucoinfutures
- `lbank.py` (45 KB) — tipos: lbank
- `lighter.py` (68 KB) — tipos: lighter
- `luno.py` (18 KB) — tipos: luno
- `mexc.py` (87 KB) — tipos: mexc
- `modetrade.py` (54 KB) — tipos: modetrade
- `mudrex.py` (9 KB) — tipos: mudrex
- `myokx.py` (1 KB) — tipos: myokx
- `nado.py` (84 KB) — tipos: nado
- `ndax.py` (25 KB) — tipos: ndax
- `okx.py` (116 KB) — tipos: okx
- `okxus.py` (1 KB) — tipos: okxus
- `onetrading.py` (56 KB) — tipos: onetrading
- `p2b.py` (21 KB) — tipos: p2b
- `pacifica.py` (58 KB) — tipos: pacifica
- `paradex.py` (67 KB) — tipos: paradex
- `phemex.py` (64 KB) — tipos: phemex
- `poloniex.py` (63 KB) — tipos: poloniex
- `polymarket.py` (47 KB) — tipos: polymarket

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/pro/test/base/`
- `test_abnormal_close.py` (2 KB) — (sem cabeçalho)
- `test_cache.py` (31 KB) — (sem cabeçalho)
- `test_cache_native.py` (14 KB) — (sem cabeçalho)
- `test_client_reset.py` (8 KB) — (sem cabeçalho)
- `test_close.py` (11 KB) — (sem cabeçalho)
- `test_future.py` (9 KB) — (sem cabeçalho)
- `test_order_book.py` (21 KB) — (sem cabeçalho)
- `tests_init.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/pro/test/Exchange/`
- `test_un_watch_positions.py` (3 KB) — (sem cabeçalho)
- `test_watch_balance.py` (1 KB) — (sem cabeçalho)
- `test_watch_bids_asks.py` (3 KB) — (sem cabeçalho)
- `test_watch_liquidations.py` (2 KB) — (sem cabeçalho)
- `test_watch_liquidations_for_symbols.py` (2 KB) — (sem cabeçalho)
- `test_watch_my_trades.py` (2 KB) — (sem cabeçalho)
- `test_watch_ohlcv.py` (2 KB) — (sem cabeçalho)
- `test_watch_ohlcv_for_symbols.py` (3 KB) — (sem cabeçalho)
- `test_watch_order_book.py` (2 KB) — (sem cabeçalho)
- `test_watch_order_book_for_symbols.py` (2 KB) — (sem cabeçalho)
- `test_watch_orders.py` (2 KB) — (sem cabeçalho)
- `test_watch_position.py` (1 KB) — (sem cabeçalho)
- `test_watch_positions.py` (3 KB) — (sem cabeçalho)
- `test_watch_ticker.py` (2 KB) — (sem cabeçalho)
- `test_watch_tickers.py` (3 KB) — (sem cabeçalho)
- `test_watch_trades.py` (2 KB) — (sem cabeçalho)
- `test_watch_trades_for_symbols.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/pro/`
- `toobit.py` (51 KB) — tipos: toobit
- `upbit.py` (31 KB) — tipos: upbit
- `weex.py` (83 KB) — tipos: weex
- `whitebit.py` (45 KB) — tipos: whitebit
- `woo.py` (64 KB) — tipos: woo
- `woofipro.py` (53 KB) — tipos: woofipro
- `xt.py` (69 KB) — tipos: xt

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/protobuf/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/protobuf/mexc/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `PrivateAccountV3Api_pb2.py` (2 KB) — (sem cabeçalho)
- `PrivateDealsV3Api_pb2.py` (2 KB) — (sem cabeçalho)
- `PrivateOrdersV3Api_pb2.py` (3 KB) — (sem cabeçalho)
- `PublicAggreBookTickerV3Api_pb2.py` (2 KB) — (sem cabeçalho)
- `PublicAggreDealsV3Api_pb2.py` (2 KB) — (sem cabeçalho)
- `PublicAggreDepthsV3Api_pb2.py` (2 KB) — (sem cabeçalho)
- `PublicBookTickerBatchV3Api_pb2.py` (2 KB) — (sem cabeçalho)
- `PublicBookTickerV3Api_pb2.py` (2 KB) — (sem cabeçalho)
- `PublicDealsV3Api_pb2.py` (2 KB) — (sem cabeçalho)
- `PublicIncreaseDepthsBatchV3Api_pb2.py` (2 KB) — (sem cabeçalho)
- `PublicIncreaseDepthsV3Api_pb2.py` (2 KB) — (sem cabeçalho)
- `PublicLimitDepthsV3Api_pb2.py` (2 KB) — (sem cabeçalho)
- `PublicMiniTickersV3Api_pb2.py` (2 KB) — (sem cabeçalho)
- `PublicMiniTickerV3Api_pb2.py` (2 KB) — (sem cabeçalho)
- `PublicSpotKlineV3Api_pb2.py` (2 KB) — (sem cabeçalho)
- `PushDataV3ApiWrapper_pb2.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/`
- `revolutx.py` (66 KB) — tipos: revolutx

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/dydx_v4_client/amino/`
- `amino_pb2.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/dydx_v4_client/cosmos/base/v1beta1/`
- `coin_pb2.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/dydx_v4_client/cosmos/crypto/multisig/v1beta1/`
- `multisig_pb2.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/dydx_v4_client/cosmos/crypto/secp256k1/`
- `keys_pb2.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/dydx_v4_client/cosmos/msg/v1/`
- `msg_pb2.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/dydx_v4_client/cosmos/tx/signing/v1beta1/`
- `signing_pb2.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/dydx_v4_client/cosmos/tx/v1beta1/`
- `tx_pb2.py` (7 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/dydx_v4_client/cosmos_proto/`
- `cosmos_pb2.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/dydx_v4_client/dydxprotocol/accountplus/`
- `tx_pb2.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/dydx_v4_client/dydxprotocol/clob/`
- `block_rate_limit_config_pb2.py` (3 KB) — (sem cabeçalho)
- `clob_pair_pb2.py` (3 KB) — (sem cabeçalho)
- `equity_tier_limit_config_pb2.py` (2 KB) — (sem cabeçalho)
- `liquidations_config_pb2.py` (3 KB) — (sem cabeçalho)
- `liquidations_pb2.py` (3 KB) — (sem cabeçalho)
- `matches_pb2.py` (5 KB) — (sem cabeçalho)
- `order_pb2.py` (9 KB) — (sem cabeçalho)
- `order_removals_pb2.py` (2 KB) — (sem cabeçalho)
- `tx_pb2.py` (12 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/dydx_v4_client/dydxprotocol/sending/`
- `transfer_pb2.py` (5 KB) — (sem cabeçalho)
- `tx_pb2.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/dydx_v4_client/dydxprotocol/subaccounts/`
- `asset_position_pb2.py` (2 KB) — (sem cabeçalho)
- `perpetual_position_pb2.py` (2 KB) — (sem cabeçalho)
- `subaccount_pb2.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/dydx_v4_client/gogoproto/`
- `gogo_pb2.py` (14 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/dydx_v4_client/`
- `registry.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/ethabi/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `abi.py` (11 KB) — tipos: EncodingError, EncodingTypeError, ValueOutOfBounds, ABITypeError
- `typed_data.py` (9 KB) — tipos: SignableMessage

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/keccak/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `keccak.py` (7 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/lighter_client/`
- `signer.py` (12 KB) — tipos: ApiKeyResponse, CreateOrderTxReq, StrOrErr, SignedTxResponse

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/msgpack/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `exceptions.py` (1 KB) — tipos: UnpackException, BufferFull, OutOfData, FormatError
- `ext.py` (5 KB) — tipos: ExtType, Timestamp
- `fallback.py` (32 KB) — tipos: Unpacker, Packer

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/starknet/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/starknet/cairo/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `felt.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/starknet/`
- `ccxt_utils.py` (0 KB) — (sem cabeçalho)
- `common.py` (0 KB) — (sem cabeçalho)
- `constants.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/starknet/hash/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `address.py` (2 KB) — (sem cabeçalho)
- `poseidon.py` (2 KB) — (sem cabeçalho)
- `selector.py` (0 KB) — (sem cabeçalho)
- `utils.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/starknet/models/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `typed_data.py` (1 KB) — tipos: Revision, ParameterDict, StarkNetDomainDict, TypedDataDict

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/starknet/utils/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `typed_data.py` (7 KB) — tipos: Parameter, TypedData

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/starkware/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/static_dependencies/starkware/crypto/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `fast_pedersen_hash.py` (3 KB) — (sem cabeçalho)
- `math_utils.py` (5 KB) — (sem cabeçalho)
- `rfc6979.py` (3 KB) — (sem cabeçalho)
- `signature.py` (14 KB) — tipos: InvalidPublicKeyError
- `utils.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/test/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/test/base/language_specific/`
- `test_close_session_leak.py` (5 KB) — tipos: SessionLeakExchange
- `test_extend_slow_path.py` (3 KB) — (sem cabeçalho)
- `test_language_specific.py` (1 KB) — (sem cabeçalho)
- `test_option_types.py` (1 KB) — (sem cabeçalho)
- `test_precise_instance.py` (2 KB) — (sem cabeçalho)
- `test_sort_by_fallback.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/test/base/`
- `test_after_constructor.py` (17 KB) — (sem cabeçalho)
- `test_aggregate.py` (4 KB) — (sem cabeçalho)
- `test_array_concat.py` (1 KB) — (sem cabeçalho)
- `test_arrays_concat.py` (1 KB) — (sem cabeçalho)
- `test_base16_to_binary.py` (2 KB) — (sem cabeçalho)
- `test_base58_to_binary.py` (2 KB) — (sem cabeçalho)
- `test_base64_to_binary.py` (2 KB) — (sem cabeçalho)
- `test_binary_concat.py` (1 KB) — (sem cabeçalho)
- `test_binary_to_base16.py` (2 KB) — (sem cabeçalho)
- `test_binary_to_base58.py` (2 KB) — (sem cabeçalho)
- `test_binary_to_base64.py` (2 KB) — (sem cabeçalho)
- `test_capitalize.py` (2 KB) — (sem cabeçalho)
- `test_check_address.py` (2 KB) — (sem cabeçalho)
- `test_clone.py` (6 KB) — (sem cabeçalho)
- `test_cryptography.py` (8 KB) — (sem cabeçalho)
- `test_datetime.py` (9 KB) — (sem cabeçalho)
- `test_decimal_to_precision.py` (26 KB) — (sem cabeçalho)
- `test_deep_extend.py` (2 KB) — (sem cabeçalho)
- `test_encode_decode.py` (1 KB) — (sem cabeçalho)
- `test_eth_methods.py` (1 KB) — (sem cabeçalho)
- `test_extend.py` (6 KB) — (sem cabeçalho)
- `test_extract_params.py` (3 KB) — (sem cabeçalho)
- `test_fetch_history.py` (3 KB) — (sem cabeçalho)
- `test_filter_by.py` (1 KB) — (sem cabeçalho)
- `test_group_by.py` (1 KB) — (sem cabeçalho)
- `test_handle_http_status_code.py` (4 KB) — (sem cabeçalho)
- `test_handle_methods.py` (4 KB) — (sem cabeçalho)
- `test_implode_params.py` (1 KB) — (sem cabeçalho)
- `test_in_array.py` (1 KB) — (sem cabeçalho)
- `test_incrementing_nonce.py` (1 KB) — (sem cabeçalho)
- `test_index_by.py` (4 KB) — (sem cabeçalho)
- `test_io.py` (1 KB) — (sem cabeçalho)
- `test_is_dictionary.py` (1 KB) — (sem cabeçalho)
- `test_is_empty.py` (1 KB) — (sem cabeçalho)
- `test_is_json_encoded_object.py` (1 KB) — (sem cabeçalho)
- `test_json.py` (1 KB) — (sem cabeçalho)
- `test_keysort.py` (3 KB) — (sem cabeçalho)
- `test_merge_balance_account.py` (3 KB) — (sem cabeçalho)
- `test_network_methods.py` (5 KB) — (sem cabeçalho)
- `test_number.py` (24 KB) — (sem cabeçalho)
- `test_number_to_be.py` (4 KB) — (sem cabeçalho)
- `test_number_to_string.py` (2 KB) — (sem cabeçalho)
- `test_omit.py` (1 KB) — (sem cabeçalho)
- `test_order_router.py` (109 KB) — tipos: StubVenue, RecordingRouter, StubResponse, StubSession
- `test_parse_precision.py` (1 KB) — (sem cabeçalho)
- `test_precise.py` (12 KB) — (sem cabeçalho)
- `test_precision_from_string.py` (4 KB) — (sem cabeçalho)
- `test_rawencode.py` (1 KB) — (sem cabeçalho)
- `test_remove_repeated_elements_from_array.py` (2 KB) — (sem cabeçalho)
- `test_safe_methods.py` (27 KB) — (sem cabeçalho)
- `test_safe_position.py` (8 KB) — (sem cabeçalho)
- `test_safe_ticker.py` (6 KB) — (sem cabeçalho)
- `test_set_markets_from_exchange.py` (3 KB) — (sem cabeçalho)
- `test_sort.py` (2 KB) — (sem cabeçalho)
- `test_sort_by.py` (7 KB) — (sem cabeçalho)
- `test_string_to_base16.py` (1 KB) — (sem cabeçalho)
- `test_string_to_base64.py` (1 KB) — (sem cabeçalho)
- `test_strip.py` (1 KB) — (sem cabeçalho)
- `test_sum.py` (1 KB) — (sem cabeçalho)
- `test_timeframes.py` (4 KB) — (sem cabeçalho)
- `test_to_array.py` (2 KB) — (sem cabeçalho)
- `test_unique.py` (1 KB) — (sem cabeçalho)
- `test_urlencode.py` (1 KB) — (sem cabeçalho)
- `test_urlencode_base64.py` (2 KB) — (sem cabeçalho)
- `test_urlencode_nested.py` (1 KB) — (sem cabeçalho)
- `test_urlencode_with_array_repeat.py` (1 KB) — (sem cabeçalho)
- `test_uuid.py` (3 KB) — (sem cabeçalho)
- `tests_init.py` (7 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/test/`
- `conftest.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/test/exchange/async/`
- `test_after_construct.py` (5 KB) — (sem cabeçalho)
- `test_create_order.py` (18 KB) — (sem cabeçalho)
- `test_features.py` (4 KB) — (sem cabeçalho)
- `test_fetch_accounts.py` (1 KB) — (sem cabeçalho)
- `test_fetch_balance.py` (1 KB) — (sem cabeçalho)
- `test_fetch_borrow_interest.py` (1 KB) — (sem cabeçalho)
- `test_fetch_closed_orders.py` (1 KB) — (sem cabeçalho)
- `test_fetch_currencies.py` (4 KB) — (sem cabeçalho)
- `test_fetch_deposit_withdrawals.py` (1 KB) — (sem cabeçalho)
- `test_fetch_deposits.py` (1 KB) — (sem cabeçalho)
- `test_fetch_funding_rate_history.py` (1 KB) — (sem cabeçalho)
- `test_fetch_l2_order_book.py` (1 KB) — (sem cabeçalho)
- `test_fetch_last_prices.py` (2 KB) — (sem cabeçalho)
- `test_fetch_ledger.py` (1 KB) — (sem cabeçalho)
- `test_fetch_ledger_entry.py` (1 KB) — (sem cabeçalho)
- `test_fetch_leverage_tiers.py` (1 KB) — (sem cabeçalho)
- `test_fetch_liquidations.py` (1 KB) — (sem cabeçalho)
- `test_fetch_margin_mode.py` (1 KB) — (sem cabeçalho)
- `test_fetch_margin_modes.py` (1 KB) — (sem cabeçalho)
- `test_fetch_market_leverage_tiers.py` (1 KB) — (sem cabeçalho)
- `test_fetch_markets.py` (2 KB) — (sem cabeçalho)
- `test_fetch_my_liquidations.py` (1 KB) — (sem cabeçalho)
- `test_fetch_my_trades.py` (1 KB) — (sem cabeçalho)
- `test_fetch_ohlcv.py` (2 KB) — (sem cabeçalho)
- `test_fetch_open_interest_history.py` (1 KB) — (sem cabeçalho)
- `test_fetch_open_orders.py` (1 KB) — (sem cabeçalho)
- `test_fetch_order_book.py` (1 KB) — (sem cabeçalho)
- `test_fetch_order_books.py` (1 KB) — (sem cabeçalho)
- `test_fetch_orders.py` (1 KB) — (sem cabeçalho)
- `test_fetch_positions.py` (2 KB) — (sem cabeçalho)
- `test_fetch_status.py` (1 KB) — (sem cabeçalho)
- `test_fetch_ticker.py` (1 KB) — (sem cabeçalho)
- `test_fetch_tickers.py` (4 KB) — (sem cabeçalho)
- `test_fetch_trades.py` (5 KB) — (sem cabeçalho)
- `test_fetch_trading_fee.py` (1 KB) — (sem cabeçalho)
- `test_fetch_trading_fees.py` (1 KB) — (sem cabeçalho)
- `test_fetch_transaction_fees.py` (1 KB) — (sem cabeçalho)
- `test_fetch_transfers.py` (1 KB) — (sem cabeçalho)
- `test_fetch_withdrawals.py` (1 KB) — (sem cabeçalho)
- `test_load_markets.py` (3 KB) — (sem cabeçalho)
- `test_proxies.py` (4 KB) — (sem cabeçalho)
- `test_sign_in.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/test/exchange/base/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `test_account.py` (1 KB) — (sem cabeçalho)
- `test_balance.py` (3 KB) — (sem cabeçalho)
- `test_borrow_interest.py` (2 KB) — (sem cabeçalho)
- `test_borrow_rate.py` (1 KB) — (sem cabeçalho)
- `test_currency.py` (5 KB) — (sem cabeçalho)
- `test_deposit_withdrawal.py` (3 KB) — (sem cabeçalho)
- `test_funding_rate_history.py` (1 KB) — (sem cabeçalho)
- `test_last_price.py` (1 KB) — (sem cabeçalho)
- `test_ledger_entry.py` (2 KB) — (sem cabeçalho)
- `test_leverage_tier.py` (2 KB) — (sem cabeçalho)
- `test_liquidation.py` (3 KB) — (sem cabeçalho)
- `test_margin_mode.py` (1 KB) — (sem cabeçalho)
- `test_margin_modification.py` (2 KB) — (sem cabeçalho)
- `test_market.py` (15 KB) — (sem cabeçalho)
- `test_ohlcv.py` (2 KB) — (sem cabeçalho)
- `test_open_interest.py` (2 KB) — (sem cabeçalho)
- `test_order.py` (4 KB) — (sem cabeçalho)
- `test_order_book.py` (4 KB) — (sem cabeçalho)
- `test_position.py` (10 KB) — (sem cabeçalho)
- `test_shared_methods.py` (34 KB) — (sem cabeçalho)
- `test_status.py` (1 KB) — (sem cabeçalho)
- `test_ticker.py` (18 KB) — (sem cabeçalho)
- `test_trade.py` (3 KB) — (sem cabeçalho)
- `test_trading_fee.py` (1 KB) — (sem cabeçalho)
- `test_transfer.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/test/exchange/sync/`
- `test_after_construct.py` (5 KB) — (sem cabeçalho)
- `test_create_order.py` (18 KB) — (sem cabeçalho)
- `test_features.py` (4 KB) — (sem cabeçalho)
- `test_fetch_accounts.py` (1 KB) — (sem cabeçalho)
- `test_fetch_balance.py` (1 KB) — (sem cabeçalho)
- `test_fetch_borrow_interest.py` (1 KB) — (sem cabeçalho)
- `test_fetch_closed_orders.py` (1 KB) — (sem cabeçalho)
- `test_fetch_currencies.py` (4 KB) — (sem cabeçalho)
- `test_fetch_deposit_withdrawals.py` (1 KB) — (sem cabeçalho)
- `test_fetch_deposits.py` (1 KB) — (sem cabeçalho)
- `test_fetch_funding_rate_history.py` (1 KB) — (sem cabeçalho)
- `test_fetch_l2_order_book.py` (1 KB) — (sem cabeçalho)
- `test_fetch_last_prices.py` (2 KB) — (sem cabeçalho)
- `test_fetch_ledger.py` (1 KB) — (sem cabeçalho)
- `test_fetch_ledger_entry.py` (1 KB) — (sem cabeçalho)
- `test_fetch_leverage_tiers.py` (1 KB) — (sem cabeçalho)
- `test_fetch_liquidations.py` (1 KB) — (sem cabeçalho)
- `test_fetch_margin_mode.py` (1 KB) — (sem cabeçalho)
- `test_fetch_margin_modes.py` (1 KB) — (sem cabeçalho)
- `test_fetch_market_leverage_tiers.py` (1 KB) — (sem cabeçalho)
- `test_fetch_markets.py` (2 KB) — (sem cabeçalho)
- `test_fetch_my_liquidations.py` (1 KB) — (sem cabeçalho)
- `test_fetch_my_trades.py` (1 KB) — (sem cabeçalho)
- `test_fetch_ohlcv.py` (2 KB) — (sem cabeçalho)
- `test_fetch_open_interest_history.py` (1 KB) — (sem cabeçalho)
- `test_fetch_open_orders.py` (1 KB) — (sem cabeçalho)
- `test_fetch_order_book.py` (1 KB) — (sem cabeçalho)
- `test_fetch_order_books.py` (1 KB) — (sem cabeçalho)
- `test_fetch_orders.py` (1 KB) — (sem cabeçalho)
- `test_fetch_positions.py` (2 KB) — (sem cabeçalho)
- `test_fetch_status.py` (1 KB) — (sem cabeçalho)
- `test_fetch_ticker.py` (1 KB) — (sem cabeçalho)
- `test_fetch_tickers.py` (4 KB) — (sem cabeçalho)
- `test_fetch_trades.py` (4 KB) — (sem cabeçalho)
- `test_fetch_trading_fee.py` (1 KB) — (sem cabeçalho)
- `test_fetch_trading_fees.py` (1 KB) — (sem cabeçalho)
- `test_fetch_transaction_fees.py` (1 KB) — (sem cabeçalho)
- `test_fetch_transfers.py` (1 KB) — (sem cabeçalho)
- `test_fetch_withdrawals.py` (1 KB) — (sem cabeçalho)
- `test_load_markets.py` (3 KB) — (sem cabeçalho)
- `test_proxies.py` (4 KB) — (sem cabeçalho)
- `test_sign_in.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/test/`
- `tests_async.py` (190 KB) — tipos: testMainClass
- `tests_helpers.py` (14 KB) — tipos: Argv, FakeWsConnection
- `tests_init.py` (7 KB) — (sem cabeçalho)
- `tests_sync.py` (188 KB) — tipos: testMainClass

### `nuvem_mcp_hub/.venv/Lib/site-packages/ccxt/`
- `tokocrypto.py` (134 KB) — tipos: tokocrypto
- `toobit.py` (147 KB) — tipos: toobit
- `upbit.py` (105 KB) — tipos: upbit
- `weex.py` (199 KB) — tipos: weex
- `whitebit.py` (191 KB) — tipos: whitebit
- `woo.py` (211 KB) — tipos: woo
- `woofipro.py` (149 KB) — tipos: woofipro
- `xt.py` (254 KB) — tipos: xt
- `zaif.py` (34 KB) — tipos: zaif
- `zebpay.py` (82 KB) — tipos: zebpay

### `nuvem_mcp_hub/.venv/Lib/site-packages/certifi/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `__main__.py` (0 KB) — (sem cabeçalho)
- `core.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/certifi/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_certify.py` (0 KB) — tipos: TestCertifi

### `nuvem_mcp_hub/.venv/Lib/site-packages/cffi/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_imp_emulation.py` (3 KB) — (sem cabeçalho)
- `_shimmed_dist_utils.py` (2 KB) — (sem cabeçalho)
- `api.py` (41 KB) — tipos: FFI
- `backend_ctypes.py` (41 KB) — tipos: CTypesType, CTypesData, CTypesGenericPrimitive, CTypesGenericArray
- `cffi_opcode.py` (6 KB) — tipos: CffiOp
- `commontypes.py` (3 KB) — (sem cabeçalho)
- `cparser.py` (44 KB) — tipos: Parser
- `error.py` (1 KB) — tipos: FFIError, CDefError, VerificationError, VerificationMissing
- `ffiplatform.py` (4 KB) — (sem cabeçalho)
- `lock.py` (1 KB) — (sem cabeçalho)
- `model.py` (21 KB) — tipos: BaseTypeByIdentity, BaseType, VoidType, BasePrimitiveType
- `pkgconfig.py` (4 KB) — (sem cabeçalho)
- `recompiler.py` (64 KB) — tipos: GlobalExpr, FieldExpr, StructUnionExpr, EnumExpr
- `setuptools_ext.py` (9 KB) — (sem cabeçalho)
- `vengine_cpy.py` (43 KB) — tipos: VCPythonEngine
- `vengine_gen.py` (26 KB) — tipos: VGenericEngine
- `verifier.py` (11 KB) — tipos: Verifier

### `nuvem_mcp_hub/.venv/Lib/site-packages/charset_normalizer/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `__main__.py` (0 KB) — (sem cabeçalho)
- `api.py` (39 KB) — (sem cabeçalho)
- `cd.py` (15 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/charset_normalizer/cli/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `__main__.py` (12 KB) — tipos: FileType

### `nuvem_mcp_hub/.venv/Lib/site-packages/charset_normalizer/`
- `constant.py` (45 KB) — (sem cabeçalho)
- `legacy.py` (3 KB) — (sem cabeçalho)
- `md.py` (31 KB) — tipos: CharInfo, MessDetectorPlugin, TooManySymbolOrPunctuationPlugin, TooManyAccentuatedPlugin
- `models.py` (13 KB) — tipos: CharsetMatch, CharsetMatches, CliDetectionResult
- `utils.py` (12 KB) — (sem cabeçalho)
- `version.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/click/`
- `__init__.py` (5 KB) — (sem cabeçalho)
- `_compat.py` (18 KB) — tipos: _NonClosingTextIOWrapper, _FixupStream, _AtomicFile
- `_termui_impl.py` (32 KB) — tipos: ProgressBar, _PagerWriter, Editor
- `_textwrap.py` (6 KB) — tipos: TextWrapper
- `_utils.py` (1 KB) — tipos: Sentinel
- `_winconsole.py` (8 KB) — tipos: _WindowsConsoleRawIOBase, _WindowsConsoleReader, _WindowsConsoleWriter, ConsoleStream
- `core.py` (146 KB) — tipos: ParameterSource, Context, Command, _FakeSubclassCheck
- `decorators.py` (21 KB) — (sem cabeçalho)
- `exceptions.py` (12 KB) — tipos: ClickException, UsageError, BadParameter, MissingParameter
- `formatting.py` (10 KB) — tipos: HelpFormatter
- `globals.py` (2 KB) — (sem cabeçalho)
- `parser.py` (19 KB) — tipos: _Option, _Argument, _ParsingState, _OptionParser
- `shell_completion.py` (25 KB) — tipos: CompletionItem, _SourceVarsDict, ShellComplete, BashComplete
- `termui.py` (35 KB) — (sem cabeçalho)
- `testing.py` (27 KB) — tipos: EchoingStdin, _FDCapture, BytesIOCopy, StreamMixer
- `types.py` (46 KB) — tipos: ParamTypeInfoDict, ParamType, CompositeParamType, FuncParamType
- `utils.py` (21 KB) — tipos: _LazyFile, _KeepOpenFile, _PacifyFlushWrapper

### `nuvem_mcp_hub/.venv/Lib/site-packages/coincurve/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `context.py` (1 KB) — tipos: Context
- `der.py` (9 KB) — (sem cabeçalho)
- `ecdsa.py` (4 KB) — (sem cabeçalho)
- `flags.py` (0 KB) — (sem cabeçalho)
- `keys.py` (27 KB) — tipos: PrivateKey, PublicKey, PublicKeyXOnly
- `types.py` (0 KB) — (sem cabeçalho)
- `utils.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/cryptography/`
- `__about__.py` (0 KB) — (sem cabeçalho)
- `__init__.py` (0 KB) — (sem cabeçalho)
- `cobblestone.py` (1 KB) — (sem cabeçalho)
- `exceptions.py` (1 KB) — tipos: UnsupportedAlgorithm, AlreadyFinalized, AlreadyUpdated, NotYetFinalized
- `fernet.py` (8 KB) — tipos: InvalidToken, Fernet, MultiFernet

### `nuvem_mcp_hub/.venv/Lib/site-packages/cryptography/hazmat/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_oid.py` (18 KB) — tipos: ExtensionOID, OCSPExtensionOID, CRLEntryExtensionOID, NameOID

### `nuvem_mcp_hub/.venv/Lib/site-packages/cryptography/hazmat/asn1/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `asn1.py` (19 KB) — tipos: Variant, Default

### `nuvem_mcp_hub/.venv/Lib/site-packages/cryptography/hazmat/backends/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/cryptography/hazmat/backends/openssl/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `backend.py` (10 KB) — tipos: Backend

### `nuvem_mcp_hub/.venv/Lib/site-packages/cryptography/hazmat/bindings/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/cryptography/hazmat/bindings/openssl/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_conditional.py` (5 KB) — (sem cabeçalho)
- `binding.py` (4 KB) — tipos: Binding

### `nuvem_mcp_hub/.venv/Lib/site-packages/cryptography/hazmat/decrepit/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/cryptography/hazmat/decrepit/ciphers/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `algorithms.py` (4 KB) — tipos: ARC4, TripleDES, _DES, Blowfish
- `modes.py` (2 KB) — tipos: OFB, CFB, CFB8

### `nuvem_mcp_hub/.venv/Lib/site-packages/cryptography/hazmat/primitives/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_asymmetric.py` (1 KB) — tipos: AsymmetricPadding
- `_cipheralgorithm.py` (1 KB) — tipos: CipherAlgorithm, BlockCipherAlgorithm
- `_modes.py` (3 KB) — tipos: Mode, ModeWithInitializationVector, ModeWithTweak, ModeWithNonce
- `_serialization.py` (4 KB) — tipos: PBES, KeySerializationEncryption, BestAvailableEncryption, NoEncryption

### `nuvem_mcp_hub/.venv/Lib/site-packages/cryptography/hazmat/primitives/asymmetric/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `dh.py` (6 KB) — tipos: DHParameters, DHPublicKey, DHPrivateKey
- `dsa.py` (4 KB) — tipos: DSAParameters, DSAPrivateKey, DSAPublicKey
- `ec.py` (10 KB) — tipos: EllipticCurveOID, EllipticCurve, EllipticCurveSignatureAlgorithm, EllipticCurvePrivateKey
- `ed25519.py` (3 KB) — tipos: Ed25519PublicKey, Ed25519PrivateKey
- `ed448.py` (4 KB) — tipos: Ed448PublicKey, Ed448PrivateKey
- `mldsa.py` (13 KB) — tipos: MLDSA44PublicKey, MLDSA44PrivateKey, MLDSA65PublicKey, MLDSA65PrivateKey
- `mlkem.py` (8 KB) — tipos: MLKEM768PublicKey, MLKEM768PrivateKey, MLKEM1024PublicKey, MLKEM1024PrivateKey
- `padding.py` (4 KB) — tipos: PKCS1v15, _MaxLength, _Auto, _DigestLength
- `rsa.py` (8 KB) — tipos: RSAPrivateKey, RSAPublicKey
- `types.py` (3 KB) — (sem cabeçalho)
- `utils.py` (1 KB) — tipos: NoDigestInfo, Prehashed
- `x25519.py` (4 KB) — tipos: X25519PublicKey, X25519PrivateKey
- `x448.py` (4 KB) — tipos: X448PublicKey, X448PrivateKey

### `nuvem_mcp_hub/.venv/Lib/site-packages/cryptography/hazmat/primitives/ciphers/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `aead.py` (1 KB) — (sem cabeçalho)
- `algorithms.py` (3 KB) — tipos: AES, AES128, AES256, ChaCha20
- `base.py` (4 KB) — tipos: CipherContext, AEADCipherContext, AEADDecryptionContext, AEADEncryptionContext
- `modes.py` (6 KB) — tipos: CBC, XTS, ECB, CTR

### `nuvem_mcp_hub/.venv/Lib/site-packages/cryptography/hazmat/primitives/`
- `cmac.py` (0 KB) — (sem cabeçalho)
- `constant_time.py` (0 KB) — (sem cabeçalho)
- `hashes.py` (8 KB) — tipos: HashAlgorithm, HashContext, ExtendableOutputFunction, SHA1
- `hmac.py` (0 KB) — (sem cabeçalho)
- `hpke.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/cryptography/hazmat/primitives/kdf/`
- `__init__.py` (1 KB) — tipos: KeyDerivationFunction
- `argon2.py` (1 KB) — (sem cabeçalho)
- `concatkdf.py` (1 KB) — (sem cabeçalho)
- `hkdf.py` (1 KB) — (sem cabeçalho)
- `kbkdf.py` (1 KB) — tipos: Mode, CounterLocation
- `pbkdf2.py` (0 KB) — (sem cabeçalho)
- `scrypt.py` (1 KB) — (sem cabeçalho)
- `x963kdf.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/cryptography/hazmat/primitives/`
- `keywrap.py` (1 KB) — tipos: InvalidUnwrap
- `padding.py` (2 KB) — tipos: PaddingContext, PKCS7, ANSIX923
- `poly1305.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/cryptography/hazmat/primitives/serialization/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `base.py` (1 KB) — (sem cabeçalho)
- `pkcs12.py` (5 KB) — tipos: PKCS12KeyAndCertificates
- `pkcs7.py` (14 KB) — tipos: PKCS7Options, PKCS7SignatureBuilder, PKCS7EnvelopeBuilder, OpenSSLMimePart
- `ssh.py` (52 KB) — tipos: _SSHCipher, _FragList, _SSHFormatRSA, _SSHFormatDSA

### `nuvem_mcp_hub/.venv/Lib/site-packages/cryptography/hazmat/primitives/twofactor/`
- `__init__.py` (0 KB) — tipos: InvalidToken
- `hotp.py` (3 KB) — tipos: HOTP
- `totp.py` (2 KB) — tipos: TOTP

### `nuvem_mcp_hub/.venv/Lib/site-packages/cryptography/`
- `utils.py` (5 KB) — tipos: CryptographyDeprecationWarning, InterfaceNotImplemented, _DeprecatedValue, _ModuleWithDeprecations

### `nuvem_mcp_hub/.venv/Lib/site-packages/cryptography/x509/`
- `__init__.py` (8 KB) — (sem cabeçalho)
- `base.py` (28 KB) — tipos: AttributeNotFound, Attribute, Attributes, Version
- `certificate_transparency.py` (1 KB) — tipos: LogEntryType, Version, SignatureAlgorithm
- `extensions.py` (76 KB) — tipos: DuplicateExtension, ExtensionNotFound, ExtensionType, Extensions
- `general_name.py` (8 KB) — tipos: UnsupportedGeneralNameType, GeneralName, RFC822Name, DNSName
- `name.py` (15 KB) — tipos: _ASN1Type, NameAttribute, RelativeDistinguishedName, Name
- `ocsp.py` (12 KB) — tipos: OCSPResponderEncoding, OCSPResponseStatus, OCSPCertStatus, _SingleResponse
- `oid.py` (1 KB) — (sem cabeçalho)
- `verification.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/distro/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `__main__.py` (0 KB) — (sem cabeçalho)
- `distro.py` (48 KB) — tipos: VersionDict, InfoDict, LinuxDistribution

### `nuvem_mcp_hub/.venv/Lib/site-packages/doc/_static/draw_mpl/`
- `draw_mpl_examples.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/doc/_static/drawer/`
- `mpldrawer_examples.py` (8 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/doc/_static/pulse/`
- `make_pulse_images.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/doc/_static/style/`
- `style_examples.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/doc/_static/tape_mpl/`
- `tape_mpl_examples.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/doc/`
- `conf.py` (13 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/fastapi/.agents/skills/fastapi/references/`
- `dependencies.md` (3 KB) — tipos: DatabasePaginator, DatabasePaginator
- `fastapi-cloud.md` (1 KB) — (sem cabeçalho)
- `other-tools.md` (2 KB) — (sem cabeçalho)
- `parameter-models.md` (3 KB) — tipos: Pagination, DateRange
- `path-operations.md` (2 KB) — tipos: Item, Item
- `pydantic.md` (2 KB) — tipos: Item, Item, ItemList
- `responses.md` (2 KB) — tipos: Item, Item, InternalItem, Item
- `streaming.md` (3 KB) — tipos: Item, PNGStreamingResponse, PNGStreamingResponse

### `nuvem_mcp_hub/.venv/Lib/site-packages/fastapi/.agents/skills/fastapi/`
- `SKILL.md` (12 KB) — tipos: Item, Item, Item

### `nuvem_mcp_hub/.venv/Lib/site-packages/fastapi/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `__main__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/fastapi/_compat/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `shared.py` (7 KB) — (sem cabeçalho)
- `v2.py` (18 KB) — tipos: GenerateJsonSchema, ModelField

### `nuvem_mcp_hub/.venv/Lib/site-packages/fastapi/`
- `applications.py` (181 KB) — tipos: FastAPI
- `background.py` (2 KB) — tipos: BackgroundTasks
- `cli.py` (0 KB) — (sem cabeçalho)
- `concurrency.py` (2 KB) — (sem cabeçalho)
- `datastructures.py` (5 KB) — tipos: UploadFile, DefaultPlaceholder

### `nuvem_mcp_hub/.venv/Lib/site-packages/fastapi/dependencies/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `models.py` (8 KB) — tipos: Dependant, _CallIdentity
- `utils.py` (55 KB) — tipos: ParamDetails, SolvedDependency

### `nuvem_mcp_hub/.venv/Lib/site-packages/fastapi/`
- `encoders.py` (11 KB) — (sem cabeçalho)
- `exception_handlers.py` (1 KB) — (sem cabeçalho)
- `exceptions.py` (7 KB) — tipos: EndpointContext, HTTPException, WebSocketException, FastAPIError
- `logger.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/fastapi/middleware/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `asyncexitstack.py` (1 KB) — tipos: AsyncExitStackMiddleware
- `cors.py` (0 KB) — (sem cabeçalho)
- `gzip.py` (0 KB) — (sem cabeçalho)
- `httpsredirect.py` (0 KB) — (sem cabeçalho)
- `trustedhost.py` (0 KB) — (sem cabeçalho)
- `wsgi.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/fastapi/openapi/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `constants.py` (0 KB) — (sem cabeçalho)
- `docs.py` (12 KB) — (sem cabeçalho)
- `models.py` (14 KB) — tipos: BaseModelWithConfig, Contact, License, Info
- `utils.py` (28 KB) — tipos: _OpenAPIDependencyData

### `nuvem_mcp_hub/.venv/Lib/site-packages/fastapi/`
- `param_functions.py` (73 KB) — (sem cabeçalho)
- `params.py` (28 KB) — tipos: ParamTypes, Param, Path, Query
- `requests.py` (0 KB) — (sem cabeçalho)
- `responses.py` (4 KB) — tipos: _UjsonModule, _OrjsonModule, UJSONResponse, ORJSONResponse
- `routing.py` (254 KB) — tipos: _AsyncLiftContextManager, _DefaultLifespan, APIWebSocketRoute, _RouteWithPath

### `nuvem_mcp_hub/.venv/Lib/site-packages/fastapi/security/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `api_key.py` (10 KB) — tipos: APIKeyBase, APIKeyQuery, APIKeyHeader, APIKeyCookie
- `base.py` (0 KB) — tipos: SecurityBase
- `http.py` (13 KB) — tipos: HTTPBasicCredentials, HTTPAuthorizationCredentials, HTTPBase, HTTPBasic
- `oauth2.py` (24 KB) — tipos: OAuth2PasswordRequestForm, OAuth2PasswordRequestFormStrict, OAuth2, OAuth2PasswordBearer
- `open_id_connect_url.py` (3 KB) — tipos: OpenIdConnect
- `utils.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/fastapi/`
- `sse.py` (7 KB) — tipos: EventSourceResponse, ServerSentEvent
- `staticfiles.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/fastapi/telemetry/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_api.py` (10 KB) — tipos: TelemetryConfig, TelemetryData, _RequestTelemetry
- `_asgi.py` (17 KB) — tipos: _HeadersGetter, ExceptionTelemetryMiddleware, NativeTelemetry
- `_runtime.py` (10 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/fastapi/`
- `templating.py` (0 KB) — (sem cabeçalho)
- `testclient.py` (0 KB) — (sem cabeçalho)
- `types.py` (0 KB) — (sem cabeçalho)
- `utils.py` (4 KB) — (sem cabeçalho)
- `websockets.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/frozenlist/`
- `__init__.py` (2 KB) — tipos: FrozenList

### `nuvem_mcp_hub/.venv/Lib/site-packages/gast/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `ast2.py` (13 KB) — tipos: Ast2ToGAst, GAstToAst2
- `ast3.py` (19 KB) — tipos: Ast3ToGAst, GAstToAst3
- `astn.py` (1 KB) — (sem cabeçalho)
- `gast.py` (27 KB) — (sem cabeçalho)
- `unparser.py` (42 KB) — tipos: nullcontext, _Precedence, _Unparser
- `version.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/auth/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_agent_identity_utils.py` (16 KB) — (sem cabeçalho)
- `_cache.py` (2 KB) — tipos: LRUCache
- `_cloud_sdk.py` (5 KB) — (sem cabeçalho)
- `_credentials_async.py` (10 KB) — tipos: Credentials, CredentialsWithQuotaProject, AnonymousCredentials, ReadOnlyScoped
- `_credentials_base.py` (3 KB) — tipos: _BaseCredentials
- `_default.py` (31 KB) — (sem cabeçalho)
- `_default_async.py` (12 KB) — (sem cabeçalho)
- `_exponential_backoff.py` (5 KB) — tipos: _BaseExponentialBackoff, ExponentialBackoff, AsyncExponentialBackoff
- `_helpers.py` (17 KB) — (sem cabeçalho)
- `_jwt_async.py` (6 KB) — tipos: Credentials, OnDemandCredentials
- `_oauth2client.py` (6 KB) — (sem cabeçalho)
- `_refresh_worker.py` (3 KB) — tipos: RefreshThreadManager, RefreshThread
- `_regional_access_boundary_utils.py` (23 KB) — tipos: _RegionalAccessBoundaryData, _RegionalAccessBoundaryManager, _RegionalAccessBoundaryRefreshThread, _RegionalAccessBoundaryRefreshManager
- `_service_account_info.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/auth/aio/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_helpers.py` (3 KB) — (sem cabeçalho)
- `credentials.py` (5 KB) — tipos: Credentials, StaticCredentials, AnonymousCredentials

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/auth/aio/transport/`
- `__init__.py` (5 KB) — tipos: Response, Request
- `aiohttp.py` (11 KB) — tipos: Response, Request
- `mtls.py` (8 KB) — (sem cabeçalho)
- `sessions.py` (43 KB) — tipos: _SyncCredentialsAdapter, AsyncAuthorizedSession

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/auth/`
- `api_key.py` (2 KB) — tipos: Credentials
- `app_engine.py` (6 KB) — tipos: Signer, Credentials
- `aws.py` (34 KB) — tipos: RequestSigner, AwsSecurityCredentials, AwsSecurityCredentialsSupplier, _DefaultAwsSecurityCredentialsSupplier

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/auth/compute_engine/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_metadata.py` (20 KB) — (sem cabeçalho)
- `_mtls.py` (6 KB) — tipos: MdsMtlsConfig, MdsMtlsMode, MdsMtlsAdapter
- `credentials.py` (23 KB) — tipos: Credentials, IDTokenCredentials

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/auth/`
- `credentials.py` (30 KB) — tipos: Credentials, CredentialsWithQuotaProject, CredentialsWithTokenUri, CredentialsWithUniverseDomain

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/auth/crypt/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `_cryptography_rsa.py` (5 KB) — tipos: RSAVerifier, RSASigner
- `_helpers.py` (0 KB) — (sem cabeçalho)
- `_python_rsa.py` (7 KB) — tipos: RSAVerifier, RSASigner
- `base.py` (4 KB) — tipos: Verifier, Signer, FromServiceAccountMixin
- `es.py` (8 KB) — tipos: _ESAttributes, EsVerifier, EsSigner
- `es256.py` (1 KB) — tipos: ES256Verifier, ES256Signer
- `rsa.py` (5 KB) — tipos: RSAVerifier, RSASigner

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/auth/`
- `downscoped.py` (21 KB) — tipos: CredentialAccessBoundary, AccessBoundaryRule, AvailabilityCondition, Credentials
- `environment_vars.py` (6 KB) — (sem cabeçalho)
- `exceptions.py` (3 KB) — tipos: GoogleAuthError, TransportError, RefreshError, UserAccessTokenError
- `external_account.py` (32 KB) — tipos: SupplierContext, Credentials
- `external_account_authorized_user.py` (17 KB) — tipos: Credentials
- `iam.py` (5 KB) — tipos: Signer
- `identity_pool.py` (25 KB) — tipos: SubjectTokenSupplier, _TokenContent, _FileSupplier, _UrlSupplier
- `impersonated_credentials.py` (27 KB) — tipos: Credentials, IDTokenCredentials
- `jwt.py` (32 KB) — tipos: Credentials, OnDemandCredentials
- `metrics.py` (6 KB) — (sem cabeçalho)
- `pluggable.py` (18 KB) — tipos: Credentials

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/auth/transport/`
- `__init__.py` (4 KB) — tipos: Response, Request
- `_aiohttp_requests.py` (18 KB) — tipos: _CombinedResponse, _Response, Request, AuthorizedSession
- `_custom_tls_signer.py` (10 KB) — tipos: CustomTlsSigner
- `_http_client.py` (4 KB) — tipos: Response, Request
- `_mtls_helper.py` (35 KB) — tipos: _MemfdCreationError
- `_requests_base.py` (2 KB) — tipos: _BaseAuthorizedSession
- `grpc.py` (15 KB) — tipos: AuthMetadataPlugin, SslCredentials
- `mtls.py` (11 KB) — tipos: UseMtlsEndpointMode
- `requests.py` (34 KB) — tipos: _Response, TimeoutGuard, Request, _MutualTlsAdapter
- `urllib3.py` (20 KB) — tipos: _Response, Request, AuthorizedHttp

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/auth/`
- `version.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_adapters.py` (2 KB) — tipos: McpToGenAiToolAdapter
- `_api_client.py` (104 KB) — tipos: EphemeralTokenAPIKeyError, HttpRequest, HttpResponse, BaseApiClient
- `_api_module.py` (1 KB) — tipos: BaseModule
- `_automatic_function_calling_util.py` (16 KB) — (sem cabeçalho)
- `_base_transformers.py` (1 KB) — (sem cabeçalho)
- `_base_url.py` (2 KB) — (sem cabeçalho)
- `_common.py` (28 KB) — tipos: ExperimentalWarning, BaseModel, CaseInSensitiveEnum
- `_extra_utils.py` (49 KB) — tipos: _StreamHop, StreamContinuation

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/_hooks/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `adapters.py` (8 KB) — tipos: SyncToAsyncBeforeRequestAdapter, SyncToAsyncAfterSuccessAdapter, SyncToAsyncAfterErrorAdapter, SyncToAsyncAfterParseErrorAdapter
- `asyncregistration.py` (3 KB) — (sem cabeçalho)
- `asyncsdkhooks.py` (3 KB) — tipos: AsyncSDKHooks
- `asynctypes.py` (2 KB) — tipos: AsyncBeforeRequestHook, AsyncAfterSuccessHook, AsyncAfterErrorHook, AsyncAfterParseErrorHook
- `google_genai_auth.py` (5 KB) — tipos: GoogleGenAISecurityProvider, GoogleGenAIAuthHook
- `registration.py` (1 KB) — (sem cabeçalho)
- `sdkhooks.py` (4 KB) — tipos: SDKHooks
- `types.py` (5 KB) — tipos: ResponseContext, HookContext, BeforeRequestContext, AfterSuccessContext

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/`
- `_internal.py` (17 KB) — tipos: Internal, InternalWithRawResponse, InternalWithStreamingResponse, AsyncInternal
- `_version.py` (1 KB) — (sem cabeçalho)
- `agents.py` (56 KB) — tipos: Agents, AgentsWithRawResponse, AgentsWithStreamingResponse, AsyncAgents
- `basesdk.py` (20 KB) — tipos: BaseSDK, AsyncBaseSDK
- `credentials.py` (132 KB) — tipos: Credentials, CredentialsWithRawResponse, CredentialsWithStreamingResponse, AsyncCredentials
- `decisions.py` (17 KB) — tipos: Decisions, DecisionsWithRawResponse, DecisionsWithStreamingResponse, AsyncDecisions
- `environments.py` (59 KB) — tipos: Environments, EnvironmentsWithRawResponse, EnvironmentsWithStreamingResponse, AsyncEnvironments

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/errors/`
- `__init__.py` (4 KB) — (sem cabeçalho)
- `cancelinteractionbyid.py` (2 KB) — tipos: CancelInteractionByIDServerErrorData, CancelInteractionByIDServerError, CancelInteractionByIDClientErrorData, CancelInteractionByIDClientError
- `createinteraction.py` (2 KB) — tipos: CreateInteractionServerErrorData, CreateInteractionServerError, CreateInteractionClientErrorData, CreateInteractionClientError
- `deleteinteraction.py` (2 KB) — tipos: DeleteInteractionServerErrorData, DeleteInteractionServerError, DeleteInteractionClientErrorData, DeleteInteractionClientError
- `genaidefaulterror.py` (2 KB) — tipos: GenAiDefaultError
- `genaierror.py` (2 KB) — tipos: GenAiError
- `getinteractionbyid.py` (2 KB) — tipos: GetInteractionByIDServerErrorData, GetInteractionByIDServerError, GetInteractionByIDClientErrorData, GetInteractionByIDClientError
- `no_response_error.py` (1 KB) — tipos: NoResponseError
- `responsevalidationerror.py` (1 KB) — tipos: ResponseValidationError

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/`
- `files.py` (16 KB) — tipos: Files, FilesWithRawResponse, FilesWithStreamingResponse, AsyncFiles
- `google_genai.py` (73 KB) — tipos: _GoogleGenAIAccessTokenProvider, GeminiNextGenInteractions, AsyncGeminiNextGenInteractions, GeminiNextGenWebhooks
- `httpclient.py` (5 KB) — tipos: HttpClient, AsyncHttpClient, ClientOwner
- `interactions.py` (124 KB) — tipos: Interactions, InteractionsWithRawResponse, InteractionsWithStreamingResponse, AsyncInteractions

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/lib/`
- `compat_errors.py` (19 KB) — tipos: GeminiNextGenAPIClientError, APIError, APIResponseValidationError, APIStatusError

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/models/`
- `__init__.py` (21 KB) — (sem cabeçalho)
- `cancelinteractionbyid.py` (4 KB) — tipos: CancelInteractionByIDGlobalsTypedDict, CancelInteractionByIDGlobals, CancelInteractionByIDRequestParam, CancelInteractionByIDRequest
- `createagent.py` (4 KB) — tipos: CreateAgentGlobalsTypedDict, CreateAgentGlobals, CreateAgentRequestParam, CreateAgentRequest
- `createcredential.py` (5 KB) — tipos: CreateCredentialGlobalsTypedDict, CreateCredentialGlobals, CreateCredentialRequestParam, CreateCredentialRequest
- `createdecision.py` (5 KB) — tipos: CreateDecisionGlobalsTypedDict, CreateDecisionGlobals, CreateDecisionRequestParam, CreateDecisionRequest
- `createenvironment.py` (5 KB) — tipos: CreateEnvironmentGlobalsTypedDict, CreateEnvironmentGlobals, CreateEnvironmentRequestParam, CreateEnvironmentRequest
- `createinteraction.py` (6 KB) — tipos: CreateInteractionGlobalsTypedDict, CreateInteractionGlobals, CreateInteractionRequestParam, CreateInteractionRequest
- `createtrigger.py` (5 KB) — tipos: CreateTriggerGlobalsTypedDict, CreateTriggerGlobals, CreateTriggerRequestParam, CreateTriggerRequest
- `createvoice.py` (4 KB) — tipos: CreateVoiceGlobalsTypedDict, CreateVoiceGlobals, CreateVoiceRequestParam, CreateVoiceRequest
- `createwebhook.py` (4 KB) — tipos: CreateWebhookGlobalsTypedDict, CreateWebhookGlobals, CreateWebhookRequestParam, CreateWebhookRequest
- `deleteagent.py` (4 KB) — tipos: DeleteAgentGlobalsTypedDict, DeleteAgentGlobals, DeleteAgentRequestParam, DeleteAgentRequest
- `deletecredential.py` (5 KB) — tipos: DeleteCredentialGlobalsTypedDict, DeleteCredentialGlobals, DeleteCredentialRequestParam, DeleteCredentialRequest
- `deleteenvironment.py` (5 KB) — tipos: DeleteEnvironmentGlobalsTypedDict, DeleteEnvironmentGlobals, DeleteEnvironmentRequestParam, DeleteEnvironmentRequest
- `deleteinteraction.py` (4 KB) — tipos: DeleteInteractionGlobalsTypedDict, DeleteInteractionGlobals, DeleteInteractionRequestParam, DeleteInteractionRequest
- `deletetrigger.py` (4 KB) — tipos: DeleteTriggerGlobalsTypedDict, DeleteTriggerGlobals, DeleteTriggerRequestParam, DeleteTriggerRequest
- `deletevoice.py` (5 KB) — tipos: DeleteVoiceGlobalsTypedDict, DeleteVoiceGlobals, DeleteVoiceRequestParam, DeleteVoiceRequest
- `deletewebhook.py` (4 KB) — tipos: DeleteWebhookGlobalsTypedDict, DeleteWebhookGlobals, DeleteWebhookRequestParam, DeleteWebhookRequest
- `getagent.py` (4 KB) — tipos: GetAgentGlobalsTypedDict, GetAgentGlobals, GetAgentRequestParam, GetAgentRequest
- `getcredential.py` (5 KB) — tipos: GetCredentialGlobalsTypedDict, GetCredentialGlobals, GetCredentialRequestParam, GetCredentialRequest
- `getenvironment.py` (5 KB) — tipos: GetEnvironmentGlobalsTypedDict, GetEnvironmentGlobals, GetEnvironmentRequestParam, GetEnvironmentRequest
- `getenvironmentfiles.py` (6 KB) — tipos: GetEnvironmentFilesGlobalsTypedDict, GetEnvironmentFilesGlobals, GetEnvironmentFilesRequestParam, GetEnvironmentFilesRequest
- `getinteractionbyid.py` (6 KB) — tipos: GetInteractionByIDGlobalsTypedDict, GetInteractionByIDGlobals, GetInteractionByIDRequestParam, GetInteractionByIDRequest
- `gettrigger.py` (4 KB) — tipos: GetTriggerGlobalsTypedDict, GetTriggerGlobals, GetTriggerRequestParam, GetTriggerRequest
- `getvoice.py` (5 KB) — tipos: GetVoiceGlobalsTypedDict, GetVoiceGlobals, GetVoiceRequestParam, GetVoiceRequest
- `getwebhook.py` (4 KB) — tipos: GetWebhookGlobalsTypedDict, GetWebhookGlobals, GetWebhookRequestParam, GetWebhookRequest

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/models/internal/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `globals.py` (3 KB) — tipos: GlobalsTypedDict, Globals

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/models/`
- `listagents.py` (5 KB) — tipos: ListAgentsGlobalsTypedDict, ListAgentsGlobals, ListAgentsRequestParam, ListAgentsRequest
- `listcredentials.py` (5 KB) — tipos: ListCredentialsGlobalsTypedDict, ListCredentialsGlobals, ListCredentialsRequestParam, ListCredentialsRequest
- `listenvironments.py` (5 KB) — tipos: ListEnvironmentsGlobalsTypedDict, ListEnvironmentsGlobals, ListEnvironmentsRequestParam, ListEnvironmentsRequest
- `listtriggerexecutions.py` (5 KB) — tipos: ListTriggerExecutionsGlobalsTypedDict, ListTriggerExecutionsGlobals, ListTriggerExecutionsRequestParam, ListTriggerExecutionsRequest
- `listtriggers.py` (5 KB) — tipos: ListTriggersGlobalsTypedDict, ListTriggersGlobals, ListTriggersRequestParam, ListTriggersRequest
- `listvoices.py` (11 KB) — tipos: ListVoicesGlobalsTypedDict, ListVoicesGlobals, ListVoicesRequestParam, ListVoicesRequest
- `listwebhooks.py` (5 KB) — tipos: ListWebhooksGlobalsTypedDict, ListWebhooksGlobals, ListWebhooksRequestParam, ListWebhooksRequest
- `pingwebhook.py` (5 KB) — tipos: PingWebhookGlobalsTypedDict, PingWebhookGlobals, PingWebhookRequestParam, PingWebhookRequest
- `rotatesigningsecret.py` (5 KB) — tipos: RotateSigningSecretGlobalsTypedDict, RotateSigningSecretGlobals, RotateSigningSecretRequestParam, RotateSigningSecretRequest
- `runtrigger.py` (4 KB) — tipos: RunTriggerGlobalsTypedDict, RunTriggerGlobals, RunTriggerRequestParam, RunTriggerRequest
- `startenvironmentfileupload.py` (8 KB) — tipos: StartEnvironmentFileUploadGlobalsTypedDict, StartEnvironmentFileUploadGlobals, StartEnvironmentFileUploadRequestParam, StartEnvironmentFileUploadRequest
- `updatecredential.py` (5 KB) — tipos: UpdateCredentialGlobalsTypedDict, UpdateCredentialGlobals, UpdateCredentialRequestParam, UpdateCredentialRequest
- `updatetrigger.py` (5 KB) — tipos: UpdateTriggerGlobalsTypedDict, UpdateTriggerGlobals, UpdateTriggerRequestParam, UpdateTriggerRequest
- `updatewebhook.py` (5 KB) — tipos: UpdateWebhookGlobalsTypedDict, UpdateWebhookGlobals, UpdateWebhookRequestParam, UpdateWebhookRequest

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/agents/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/credentials/`
- `__init__.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/decisions/`
- `__init__.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/environments/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/`
- `__init__.py` (10 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/annotation/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/codeexecutioncallstep/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/codemenderagentconfig/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/codemenderagentconfig/findrequest/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/codemenderagentconfig/fixrequest/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/environment/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/environment/environmentnetworkegressallowlist/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/errorevent/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/googlemapscallstep/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/googlemapsresult/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/googlemapsresult/place/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/googlemapsresultstep/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/googlemapsresultstep/result/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/googlemapsresultstep/result/place/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/googlesearchcallstep/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/googlesearchresultstep/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/placecitation/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/retrievalcalldelta/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/retrievalcallstep/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/stepdelta/`
- `__init__.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/tool/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/tool/retrieval/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/transcriptionmode/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/urlcontextcallstep/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/urlcontextresultstep/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/usage/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/interactions/videocontent/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/triggers/`
- `__init__.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/voices/`
- `__init__.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/voices/createvoicerequest/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/voices/voicelistresponse/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/resources/webhooks/`
- `__init__.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/`
- `sdk.py` (19 KB) — tipos: GenAI, GenAIWithRawResponse, GenAIWithStreamingResponse, AsyncGenAI
- `sdkconfiguration.py` (2 KB) — tipos: SDKConfiguration
- `triggers.py` (97 KB) — tipos: Triggers, TriggersWithRawResponse, TriggersWithStreamingResponse, AsyncTriggers

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/types/`
- `__init__.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/types/agents/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `agent.py` (5 KB) — tipos: AgentParam, Agent
- `agentlistresponse.py` (3 KB) — tipos: AgentListResponseTypedDict, AgentListResponse
- `agenttool.py` (3 KB) — tipos: UnknownAgentTool

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/types/`
- `base64fileinput.py` (2 KB) — (sem cabeçalho)
- `basemodel.py` (8 KB) — tipos: BaseModel, Unset, UnrecognizedStr, UnrecognizedInt

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/types/credentials/`
- `__init__.py` (5 KB) — (sem cabeçalho)
- `credential.py` (4 KB) — tipos: CredentialTypedDict, Credential
- `credentialcreateparams.py` (1 KB) — (sem cabeçalho)
- `credentiallistresponse.py` (3 KB) — tipos: CredentialListResponseTypedDict, CredentialListResponse
- `credentialupdate.py` (2 KB) — (sem cabeçalho)
- `environmentvariableconfig.py` (5 KB) — tipos: EnvironmentVariableConfigParam, EnvironmentVariableConfig
- `environmentvariableupdateconfig.py` (5 KB) — tipos: EnvironmentVariableUpdateConfigParam, EnvironmentVariableUpdateConfig
- `httpbearerconfig.py` (4 KB) — tipos: HTTPBearerConfigParam, HTTPBearerConfig
- `httpbearerupdateconfig.py` (4 KB) — tipos: HTTPBearerUpdateConfigParam, HTTPBearerUpdateConfig
- `injectionlocation_enum.py` (1 KB) — (sem cabeçalho)
- `oauth2config.py` (4 KB) — tipos: OAuth2ConfigParam, OAuth2Config
- `oauth2updateconfig.py` (4 KB) — tipos: OAuth2UpdateConfigParam, OAuth2UpdateConfig

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/types/decisions/`
- `__init__.py` (5 KB) — (sem cabeçalho)
- `answer.py` (2 KB) — tipos: UnknownAnswer
- `choiceanswer.py` (3 KB) — tipos: ChoiceAnswerTypedDict, ChoiceAnswer
- `choicequestion.py` (3 KB) — tipos: ChoiceQuestionParam, ChoiceQuestion
- `createdecisionrequest.py` (3 KB) — tipos: CreateDecisionRequestParam, CreateDecisionRequest
- `createdecisionresponse.py` (3 KB) — tipos: CreateDecisionResponseTypedDict, CreateDecisionResponse
- `decisioninputcontent.py` (2 KB) — (sem cabeçalho)
- `decisioninstructioncontent.py` (1 KB) — (sem cabeçalho)
- `noulanswer.py` (2 KB) — tipos: NoulAnswerTypedDict, NoulAnswer
- `noulcriteria.py` (3 KB) — tipos: NoulCriteriaParam, NoulCriteria
- `noulquestion.py` (4 KB) — tipos: NoulQuestionParam, NoulQuestion
- `promptfeedback.py` (3 KB) — tipos: PromptFeedbackTypedDict, PromptFeedback
- `question.py` (1 KB) — (sem cabeçalho)
- `scoreanswer.py` (3 KB) — tipos: ScoreAnswerTypedDict, ScoreAnswer
- `scorequestion.py` (3 KB) — tipos: ScoreQuestionParam, ScoreQuestion

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/types/environments/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `createenvironmentrequest.py` (4 KB) — tipos: CreateEnvironmentRequestParam, CreateEnvironmentRequest
- `environment.py` (6 KB) — tipos: EnvironmentTypedDict, Environment
- `environmentfile.py` (5 KB) — tipos: EnvironmentFileTypedDict, EnvironmentFile
- `getenvironmentfilesresponse.py` (3 KB) — tipos: GetEnvironmentFilesResponseTypedDict, GetEnvironmentFilesResponse
- `listenvironmentsresponse.py` (3 KB) — tipos: ListEnvironmentsResponseTypedDict, ListEnvironmentsResponse

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/types/interactions/`
- `__init__.py` (48 KB) — (sem cabeçalho)
- `agentoption.py` (1 KB) — (sem cabeçalho)
- `allowedtools.py` (3 KB) — tipos: AllowedToolsParam, AllowedTools
- `allowlistentry.py` (4 KB) — tipos: AllowlistEntryParam, AllowlistEntry
- `annotation.py` (3 KB) — tipos: UnknownAnnotation
- `antigravityagentconfig.py` (4 KB) — tipos: AntigravityAgentConfigParam, AntigravityAgentConfig
- `argumentsdelta.py` (3 KB) — tipos: ArgumentsDeltaTypedDict, ArgumentsDelta
- `audiocontent.py` (4 KB) — tipos: AudioContentParam, AudioContent
- `audiodelta.py` (4 KB) — tipos: AudioDeltaTypedDict, AudioDelta
- `audioresponseformat.py` (4 KB) — tipos: AudioResponseFormatParam, AudioResponseFormat
- `codeexecution.py` (2 KB) — tipos: CodeExecutionParam, CodeExecution
- `codeexecutioncallarguments.py` (3 KB) — tipos: CodeExecutionCallArgumentsParam, CodeExecutionCallArguments
- `codeexecutioncalldelta.py` (3 KB) — tipos: CodeExecutionCallDeltaTypedDict, CodeExecutionCallDelta
- `codeexecutioncallstep.py` (4 KB) — tipos: CodeExecutionCallStepParam, CodeExecutionCallStep
- `codeexecutionresultdelta.py` (3 KB) — tipos: CodeExecutionResultDeltaTypedDict, CodeExecutionResultDelta
- `codeexecutionresultstep.py` (4 KB) — tipos: CodeExecutionResultStepParam, CodeExecutionResultStep
- `codemenderagentconfig.py` (5 KB) — tipos: CodeMenderAgentConfigParam, CodeMenderAgentConfig
- `computeruse.py` (5 KB) — tipos: ComputerUseParam, ComputerUse
- `content.py` (2 KB) — tipos: UnknownContent
- `createagentinteraction.py` (11 KB) — tipos: CreateAgentInteractionParam, CreateAgentInteraction
- `createmodelinteraction.py` (11 KB) — tipos: CreateModelInteractionParam, CreateModelInteraction
- `deepresearchagentconfig.py` (4 KB) — tipos: DeepResearchAgentConfigParam, DeepResearchAgentConfig
- `documentcontent.py` (4 KB) — tipos: DocumentContentParam, DocumentContent
- `documentdelta.py` (4 KB) — tipos: DocumentDeltaTypedDict, DocumentDelta
- `dynamicagentconfig.py` (2 KB) — tipos: DynamicAgentConfigParam, DynamicAgentConfig
- `empty.py` (1 KB) — tipos: EmptyTypedDict, Empty
- `environment.py` (4 KB) — tipos: EnvironmentParam, Environment
- `environmentnetworkegressallowlist.py` (3 KB) — tipos: EnvironmentNetworkEgressAllowlistParam, EnvironmentNetworkEgressAllowlist
- `envvar.py` (3 KB) — tipos: EnvVarParam, EnvVar
- `error.py` (3 KB) — tipos: ErrorTypedDict, Error
- `errorevent.py` (3 KB) — tipos: ErrorEventTypedDict, ErrorEvent
- `exaaisearchconfig.py` (3 KB) — tipos: ExaAISearchConfigParam, ExaAISearchConfig
- `filecitation.py` (5 KB) — tipos: FileCitationParam, FileCitation
- `filecontent.py` (3 KB) — tipos: FileContentParam, FileContent
- `filesearch.py` (4 KB) — tipos: FileSearchParam, FileSearch
- `filesearchcalldelta.py` (3 KB) — tipos: FileSearchCallDeltaTypedDict, FileSearchCallDelta
- `filesearchcallstep.py` (3 KB) — tipos: FileSearchCallStepParam, FileSearchCallStep
- `filesearchresult.py` (1 KB) — tipos: FileSearchResultTypedDict, FileSearchResult
- `filesearchresultdelta.py` (3 KB) — tipos: FileSearchResultDeltaTypedDict, FileSearchResultDelta
- `filesearchresultstep.py` (3 KB) — tipos: FileSearchResultStepParam, FileSearchResultStep
- `filter_.py` (3 KB) — tipos: FilterParam, Filter
- `findrequest.py` (4 KB) — tipos: FindRequestParam, FindRequest
- `fixrequest.py` (4 KB) — tipos: FixRequestParam, FixRequest
- `function.py` (4 KB) — tipos: FunctionParam, Function
- `functioncallstep.py` (2 KB) — tipos: FunctionCallStepParam, FunctionCallStep
- `functionresultdelta.py` (4 KB) — tipos: FunctionResultDeltaResultTypedDict, FunctionResultDeltaResult, FunctionResultDeltaTypedDict, FunctionResultDelta
- `functionresultstep.py` (4 KB) — tipos: FunctionResultStepResultParam, FunctionResultStepResult, FunctionResultStepParam, FunctionResultStep
- `functionresultsubcontent.py` (3 KB) — tipos: UnknownFunctionResultSubcontent
- `generationconfig.py` (7 KB) — tipos: GenerationConfigParam, GenerationConfig
- `googlemaps.py` (4 KB) — tipos: GoogleMapsParam, GoogleMaps
- `googlemapscallarguments.py` (3 KB) — tipos: GoogleMapsCallArgumentsParam, GoogleMapsCallArguments
- `googlemapscalldelta.py` (3 KB) — tipos: GoogleMapsCallDeltaTypedDict, GoogleMapsCallDelta
- `googlemapscallstep.py` (4 KB) — tipos: GoogleMapsCallStepParam, GoogleMapsCallStep
- `googlemapsresult.py` (3 KB) — tipos: GoogleMapsResultParam, GoogleMapsResult
- `googlemapsresultdelta.py` (3 KB) — tipos: GoogleMapsResultDeltaTypedDict, GoogleMapsResultDelta
- `googlemapsresultplaces.py` (3 KB) — tipos: GoogleMapsResultPlacesParam, GoogleMapsResultPlaces
- `googlemapsresultstep.py` (4 KB) — tipos: GoogleMapsResultStepParam, GoogleMapsResultStep
- `googlesearch.py` (3 KB) — tipos: GoogleSearchParam, GoogleSearch
- `googlesearchcallarguments.py` (3 KB) — tipos: GoogleSearchCallArgumentsParam, GoogleSearchCallArguments
- `googlesearchcalldelta.py` (3 KB) — tipos: GoogleSearchCallDeltaTypedDict, GoogleSearchCallDelta
- `googlesearchcallstep.py` (4 KB) — tipos: GoogleSearchCallStepParam, GoogleSearchCallStep
- `googlesearchresult.py` (3 KB) — tipos: GoogleSearchResultParam, GoogleSearchResult
- `googlesearchresultdelta.py` (3 KB) — tipos: GoogleSearchResultDeltaTypedDict, GoogleSearchResultDelta
- `googlesearchresultstep.py` (4 KB) — tipos: GoogleSearchResultStepParam, GoogleSearchResultStep
- `groundingtoolcount.py` (3 KB) — tipos: GroundingToolCountTypedDict, GroundingToolCount
- `harmcategory.py` (1 KB) — (sem cabeçalho)
- `hybridsearch.py` (3 KB) — tipos: HybridSearchParam, HybridSearch
- `imageconfig.py` (4 KB) — tipos: ImageConfigParam, ImageConfig
- `imagecontent.py` (4 KB) — tipos: ImageContentParam, ImageContent
- `imagedelta.py` (3 KB) — tipos: ImageDeltaTypedDict, ImageDelta
- `imageresponseformat.py` (5 KB) — tipos: ImageResponseFormatParam, ImageResponseFormat
- `interaction.py` (21 KB) — tipos: UnknownInteractionAgentConfig, InteractionTypedDict, Interaction
- `interactioncompletedevent.py` (4 KB) — tipos: InteractionCompletedEventTypedDict, InteractionCompletedEvent
- `interactioncreatedevent.py` (4 KB) — tipos: InteractionCreatedEventTypedDict, InteractionCreatedEvent
- `interactionsinput.py` (12 KB) — (sem cabeçalho)
- `interactionsseevent.py` (3 KB) — tipos: UnknownInteractionSSEEvent
- `interactionsseeventinteraction.py` (6 KB) — tipos: InteractionSseEventInteractionTypedDict, InteractionSseEventInteraction
- `interactionssestreamevent.py` (1 KB) — tipos: InteractionSSEStreamEventTypedDict, InteractionSSEStreamEvent
- `interactionstatusupdate.py` (4 KB) — tipos: InteractionStatusUpdateTypedDict, InteractionStatusUpdate
- `mcpserver.py` (4 KB) — tipos: MCPServerParam, MCPServer
- `mcpservertoolcalldelta.py` (2 KB) — tipos: MCPServerToolCallDeltaTypedDict, MCPServerToolCallDelta
- `mcpservertoolcallstep.py` (2 KB) — tipos: MCPServerToolCallStepParam, MCPServerToolCallStep
- `mcpservertoolresultdelta.py` (4 KB) — tipos: MCPServerToolResultDeltaResultTypedDict, MCPServerToolResultDeltaResult, MCPServerToolResultDeltaTypedDict, MCPServerToolResultDelta
- `mcpservertoolresultstep.py` (5 KB) — tipos: MCPServerToolResultStepResultParam, MCPServerToolResultStepResult, MCPServerToolResultStepParam, MCPServerToolResultStep
- `mediaprocessing.py` (1 KB) — (sem cabeçalho)
- `mediaresolution.py` (1 KB) — (sem cabeçalho)
- `modalitytokens.py` (3 KB) — tipos: ModalityTokensTypedDict, ModalityTokens
- `model.py` (6 KB) — (sem cabeçalho)
- `modeloutputstep.py` (4 KB) — tipos: ModelOutputStepParam, ModelOutputStep
- `parallelaisearchconfig.py` (3 KB) — tipos: ParallelAISearchConfigParam, ParallelAISearchConfig
- `placecitation.py` (4 KB) — tipos: PlaceCitationParam, PlaceCitation
- `processingcalldelta.py` (3 KB) — tipos: ProcessingCallDeltaTypedDict, ProcessingCallDelta
- `processingcallstep.py` (3 KB) — tipos: ProcessingCallStepParam, ProcessingCallStep
- `processingresultdelta.py` (3 KB) — tipos: ProcessingResultDeltaTypedDict, ProcessingResultDelta
- `processingresultstep.py` (3 KB) — tipos: ProcessingResultStepParam, ProcessingResultStep
- `ragresource.py` (3 KB) — tipos: RagResourceParam, RagResource
- `ragretrievalconfig.py` (3 KB) — tipos: RagRetrievalConfigParam, RagRetrievalConfig
- `ragstoreconfig.py` (4 KB) — tipos: RagStoreConfigParam, RagStoreConfig
- `ranking.py` (3 KB) — tipos: RankingParam, Ranking
- `rankservice.py` (2 KB) — tipos: RankServiceParam, RankService
- `responseformat.py` (2 KB) — (sem cabeçalho)
- `responsemodality.py` (1 KB) — (sem cabeçalho)
- `retrieval.py` (5 KB) — tipos: RetrievalParam, Retrieval
- `retrievalcallarguments.py` (3 KB) — tipos: RetrievalCallArgumentsParam, RetrievalCallArguments
- `retrievalcalldelta.py` (4 KB) — tipos: RetrievalCallDeltaTypedDict, RetrievalCallDelta
- `retrievalcallstep.py` (4 KB) — tipos: RetrievalCallStepParam, RetrievalCallStep
- `retrievalresultdelta.py` (3 KB) — tipos: RetrievalResultDeltaTypedDict, RetrievalResultDelta
- `retrievalresultstep.py` (4 KB) — tipos: RetrievalResultStepParam, RetrievalResultStep
- `reviewsnippet.py` (3 KB) — tipos: ReviewSnippetParam, ReviewSnippet
- `safetysetting.py` (4 KB) — tipos: SafetySettingParam, SafetySetting
- `servicetier.py` (1 KB) — (sem cabeçalho)
- `sessionconfig.py` (3 KB) — tipos: SessionConfigParam, SessionConfig
- `smarttranscriptionmode.py` (3 KB) — tipos: SmartTranscriptionModeParam, SmartTranscriptionMode
- `source.py` (4 KB) — tipos: SourceParam, Source
- `speakerconfig.py` (3 KB) — tipos: SpeakerConfigParam, SpeakerConfig
- `speechannotation.py` (4 KB) — tipos: SpeechAnnotationParam, SpeechAnnotation
- `speechconfig.py` (3 KB) — tipos: SpeechConfigParam, SpeechConfig
- `staticmediaprocessing.py` (4 KB) — tipos: StaticMediaProcessingParam, StaticMediaProcessing
- `status.py` (4 KB) — tipos: StatusParam, Status
- `step.py` (6 KB) — tipos: UnknownStep
- `stepdelta.py` (3 KB) — tipos: StepDeltaTypedDict, StepDelta
- `stepdeltadata.py` (7 KB) — tipos: UnknownStepDeltaData
- `stepdeltametadata.py` (3 KB) — tipos: StepDeltaMetadataTypedDict, StepDeltaMetadata
- `stepstart.py` (3 KB) — tipos: StepStartTypedDict, StepStart
- `stepstop.py` (4 KB) — tipos: StepStopTypedDict, StepStop
- `textannotationdelta.py` (3 KB) — tipos: TextAnnotationDeltaTypedDict, TextAnnotationDelta
- `textcontent.py` (3 KB) — tipos: TextContentParam, TextContent
- `textdelta.py` (1 KB) — tipos: TextDeltaTypedDict, TextDelta
- `textresponseformat.py` (4 KB) — tipos: TextResponseFormatParam, TextResponseFormat
- `thinkinglevel.py` (1 KB) — (sem cabeçalho)
- `thinkingsummaries.py` (1 KB) — (sem cabeçalho)
- `thoughtsignaturedelta.py` (3 KB) — tipos: ThoughtSignatureDeltaTypedDict, ThoughtSignatureDelta
- `thoughtstep.py` (3 KB) — tipos: ThoughtStepParam, ThoughtStep
- `thoughtsummarycontent.py` (2 KB) — tipos: UnknownThoughtSummaryContent
- `thoughtsummarydelta.py` (3 KB) — tipos: ThoughtSummaryDeltaTypedDict, ThoughtSummaryDelta
- `tool.py` (3 KB) — tipos: UnknownTool
- `toolchoiceconfig.py` (3 KB) — tipos: ToolChoiceConfigParam, ToolChoiceConfig
- `toolchoicetype.py` (1 KB) — (sem cabeçalho)
- `transcriptionconfig.py` (6 KB) — tipos: TranscriptionConfigParam, TranscriptionConfig
- `transcriptionmode.py` (2 KB) — tipos: UnknownTranscriptionMode
- `urlcitation.py` (4 KB) — tipos: URLCitationParam, URLCitation
- `urlcontext.py` (2 KB) — tipos: URLContextParam, URLContext
- `urlcontextcallarguments.py` (3 KB) — tipos: URLContextCallArgumentsParam, URLContextCallArguments
- `urlcontextcalldelta.py` (3 KB) — tipos: URLContextCallDeltaTypedDict, URLContextCallDelta
- `urlcontextcallstep.py` (4 KB) — tipos: URLContextCallStepParam, URLContextCallStep
- `urlcontextresult.py` (3 KB) — tipos: URLContextResultParam, URLContextResult
- `urlcontextresultdelta.py` (3 KB) — tipos: URLContextResultDeltaTypedDict, URLContextResultDelta
- `urlcontextresultstep.py` (4 KB) — tipos: URLContextResultStepParam, URLContextResultStep
- `usage.py` (6 KB) — tipos: UsageTypedDict, Usage
- `userinputstep.py` (3 KB) — tipos: UserInputStepParam, UserInputStep
- `verbatimtranscriptionmode.py` (4 KB) — tipos: VerbatimTranscriptionModeParam, VerbatimTranscriptionMode
- `vertexaisearchconfig.py` (3 KB) — tipos: VertexAISearchConfigParam, VertexAISearchConfig
- `videoconfig.py` (3 KB) — tipos: VideoConfigParam, VideoConfig
- `videocontent.py` (5 KB) — tipos: VideoContentParam, VideoContent
- `videodelta.py` (3 KB) — tipos: VideoDeltaTypedDict, VideoDelta
- `videoresponseformat.py` (5 KB) — tipos: VideoResponseFormatParam, VideoResponseFormat
- `webhookconfig.py` (3 KB) — tipos: WebhookConfigParam, WebhookConfig
- `wordinfo.py` (5 KB) — tipos: WordInfoParam, WordInfo

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/types/`
- `security.py` (4 KB) — tipos: SecurityTypedDict, Security

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/types/triggers/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `listtriggerexecutionsresponse.py` (3 KB) — tipos: ListTriggerExecutionsResponseTypedDict, ListTriggerExecutionsResponse
- `listtriggersresponse.py` (3 KB) — tipos: ListTriggersResponseTypedDict, ListTriggersResponse
- `trigger.py` (7 KB) — tipos: TriggerTypedDict, Trigger
- `triggercreateparams.py` (4 KB) — tipos: TriggerCreateParamsParam, TriggerCreateParams
- `triggerexecution.py` (5 KB) — tipos: TriggerExecutionTypedDict, TriggerExecution
- `triggerupdate.py` (3 KB) — tipos: TriggerUpdateParam, TriggerUpdate

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/types/voices/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `audiodata.py` (1 KB) — tipos: AudioDataParam, AudioData
- `createvoicerequest.py` (5 KB) — tipos: CreateVoiceRequestParam, CreateVoiceRequest
- `deletevoiceresponse.py` (1 KB) — tipos: DeleteVoiceResponseTypedDict, DeleteVoiceResponse
- `listvoicesresponse.py` (3 KB) — tipos: ListVoicesResponseTypedDict, ListVoicesResponse
- `pitch.py` (1 KB) — (sem cabeçalho)
- `promptedvoice.py` (4 KB) — tipos: PromptedVoiceParam, PromptedVoice
- `replicatedvoice.py` (2 KB) — tipos: ReplicatedVoiceParam, ReplicatedVoice
- `voice_input.py` (7 KB) — tipos: VoiceInputParam, VoiceInput
- `voice_output.py` (10 KB) — tipos: VoiceOutputTypedDict, VoiceOutput
- `voicetype.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/types/webhooks/`
- `__init__.py` (4 KB) — (sem cabeçalho)
- `pingwebhookrequest.py` (1 KB) — tipos: PingWebhookRequestParam, PingWebhookRequest
- `rotatesigningsecretrequest.py` (3 KB) — tipos: RotateSigningSecretRequestParam, RotateSigningSecretRequest
- `signingsecret.py` (3 KB) — tipos: SigningSecretTypedDict, SigningSecret
- `webhook.py` (8 KB) — tipos: WebhookTypedDict, Webhook, WebhookInputParam, WebhookInput
- `webhooklistresponse.py` (3 KB) — tipos: WebhookListResponseTypedDict, WebhookListResponse
- `webhookpingresponse.py` (1 KB) — tipos: WebhookPingResponseTypedDict, WebhookPingResponse
- `webhookrotatesigningsecretresponse.py` (3 KB) — tipos: WebhookRotateSigningSecretResponseTypedDict, WebhookRotateSigningSecretResponse
- `webhookupdate.py` (4 KB) — tipos: WebhookUpdateParam, WebhookUpdate

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/utils/`
- `__init__.py` (6 KB) — (sem cabeçalho)
- `annotations.py` (3 KB) — (sem cabeçalho)
- `datetimes.py` (2 KB) — (sem cabeçalho)
- `dynamic_imports.py` (3 KB) — (sem cabeçalho)
- `enums.py` (6 KB) — tipos: OpenEnumMeta
- `eventstreaming.py` (9 KB) — tipos: Stream, AsyncStream, ServerEvent
- `forms.py` (8 KB) — (sem cabeçalho)
- `headers.py` (4 KB) — (sem cabeçalho)
- `logger.py` (1 KB) — tipos: Logger, NoOpLogger
- `metadata.py` (4 KB) — tipos: SecurityMetadata, ParamMetadata, PathParamMetadata, QueryParamMetadata
- `queryparams.py` (7 KB) — (sem cabeçalho)
- `requestbodies.py` (3 KB) — tipos: SerializedRequestBody
- `response_helpers.py` (25 KB) — tipos: _APIResponseBase, APIResponse, StreamedAPIResponse, _AsyncAPIResponseBase
- `retries.py` (16 KB) — tipos: BackoffStrategy, RetryConfig, Retries, TemporaryError
- `security.py` (7 KB) — (sem cabeçalho)
- `serializers.py` (13 KB) — (sem cabeçalho)
- `unions.py` (9 KB) — (sem cabeçalho)
- `unmarshal_json_response.py` (2 KB) — (sem cabeçalho)
- `url.py` (6 KB) — (sem cabeçalho)
- `values.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_gaos/`
- `voices.py` (65 KB) — tipos: Voices, VoicesWithRawResponse, VoicesWithStreamingResponse, AsyncVoices
- `webhooks.py` (100 KB) — tipos: Webhooks, WebhooksWithRawResponse, WebhooksWithStreamingResponse, AsyncWebhooks

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_interactions/`
- `__init__.py` (8 KB) — tipos: NotGiven, Omit, RequestOptions, _BaseGeminiNextGenAPIClientAdapter

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/_interactions/core/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `error.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/`
- `_interactions_continuation.py` (38 KB) — tipos: ContinuationTimeoutError, CallDeadline, ContinuationRequest, _StreamHop
- `_live_converters.py` (66 KB) — (sem cabeçalho)
- `_local_tokenizer_loader.py` (8 KB) — tipos: _TokenizerConfig
- `_mcp_utils.py` (9 KB) — (sem cabeçalho)
- `_operations_converters.py` (12 KB) — (sem cabeçalho)
- `_replay_api_client.py` (27 KB) — tipos: ReplayRequest, ReplayResponse, ReplayInteraction, ReplayFile
- `_test_api_client.py` (5 KB) — (sem cabeçalho)
- `_tokens_converters.py` (20 KB) — (sem cabeçalho)
- `_transformers.py` (43 KB) — (sem cabeçalho)
- `agents.py` (1 KB) — (sem cabeçalho)
- `batches.py` (92 KB) — tipos: Batches, AsyncBatches
- `caches.py` (61 KB) — tipos: Caches, AsyncCaches
- `chats.py` (39 KB) — tipos: _BaseChat, Chat, Chats, AsyncChat
- `client.py` (23 KB) — tipos: AsyncClient, DebugConfig, Client
- `credentials.py` (3 KB) — (sem cabeçalho)
- `decisions.py` (3 KB) — (sem cabeçalho)
- `documents.py` (18 KB) — tipos: Documents, AsyncDocuments
- `environments.py` (2 KB) — (sem cabeçalho)
- `errors.py` (12 KB) — tipos: APIError, ClientError, ServerError, UnknownFunctionCallArgumentError
- `file_search_stores.py` (49 KB) — tipos: FileSearchStores, AsyncFileSearchStores
- `files.py` (47 KB) — tipos: Files, AsyncFiles
- `interactions.py` (5 KB) — tipos: CreateModelInteractionParamsNonStreaming, CreateModelInteractionParamsStreaming, CreateAgentInteractionParamsNonStreaming, CreateAgentInteractionParamsStreaming
- `live.py` (46 KB) — tipos: AsyncSession, AsyncLive
- `live_music.py` (7 KB) — tipos: AsyncMusicSession, AsyncLiveMusic
- `local_tokenizer.py` (15 KB) — tipos: _TextsAccumulator, LocalTokenizer
- `models.py` (287 KB) — tipos: Models, AsyncModels
- `operations.py` (19 KB) — tipos: Operations, AsyncOperations
- `pagers.py` (7 KB) — tipos: _BasePager, Pager, AsyncPager

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/afc/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_convert_if_exist_pydantic_model.py` (9 KB) — (sem cabeçalho)
- `test_convert_number_values_for_function_call_args.py` (2 KB) — (sem cabeçalho)
- `test_find_afc_incompatible_tool_indexes.py` (9 KB) — tipos: MockMcpClientSession
- `test_future_annotations.py` (4 KB) — tipos: Location
- `test_generate_content_stream_afc.py` (16 KB) — (sem cabeçalho)
- `test_generate_content_stream_afc_thoughts.py` (2 KB) — (sem cabeçalho)
- `test_get_function_map.py` (5 KB) — (sem cabeçalho)
- `test_get_function_response_parts.py` (8 KB) — (sem cabeçalho)
- `test_get_max_remote_calls_for_afc.py` (14 KB) — (sem cabeçalho)
- `test_get_usage_header.py` (6 KB) — (sem cabeçalho)
- `test_invoke_function_from_dict_args.py` (7 KB) — (sem cabeçalho)
- `test_raise_error_for_afc_incompatible_config.py` (5 KB) — (sem cabeçalho)
- `test_should_append_afc_history.py` (2 KB) — (sem cabeçalho)
- `test_should_disable_afc.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/batches/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_cancel.py` (2 KB) — (sem cabeçalho)
- `test_create.py` (4 KB) — (sem cabeçalho)
- `test_create_with_bigquery.py` (4 KB) — (sem cabeçalho)
- `test_create_with_file.py` (2 KB) — (sem cabeçalho)
- `test_create_with_gcs.py` (4 KB) — (sem cabeçalho)
- `test_create_with_inlined_requests.py` (8 KB) — (sem cabeçalho)
- `test_create_with_vertex_dataset.py` (4 KB) — (sem cabeçalho)
- `test_delete.py` (3 KB) — (sem cabeçalho)
- `test_embedding.py` (5 KB) — (sem cabeçalho)
- `test_get.py` (3 KB) — (sem cabeçalho)
- `test_list.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/caches/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `constants.py` (1 KB) — (sem cabeçalho)
- `test_create.py` (8 KB) — (sem cabeçalho)
- `test_create_custom_url.py` (4 KB) — (sem cabeçalho)
- `test_delete.py` (2 KB) — (sem cabeçalho)
- `test_delete_custom_url.py` (2 KB) — (sem cabeçalho)
- `test_get.py` (3 KB) — (sem cabeçalho)
- `test_get_custom_url.py` (2 KB) — (sem cabeçalho)
- `test_list.py` (2 KB) — (sem cabeçalho)
- `test_update.py` (2 KB) — (sem cabeçalho)
- `test_update_custom_url.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/chats/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_continuation_token.py` (71 KB) — (sem cabeçalho)
- `test_get_history.py` (15 KB) — (sem cabeçalho)
- `test_send_message.py` (27 KB) — (sem cabeçalho)
- `test_send_message_continuation_token.py` (4 KB) — (sem cabeçalho)
- `test_validate_response.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/client/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `conftest.py` (1 KB) — (sem cabeçalho)
- `test_aiohttp_retries.py` (6 KB) — (sem cabeçalho)
- `test_async_stream.py` (16 KB) — tipos: MockHTTPXResponse, MockAIOHTTPResponse, MockAIOHTTPResponseWithLineLimits
- `test_client_close.py` (7 KB) — (sem cabeçalho)
- `test_client_initialization.py` (84 KB) — (sem cabeçalho)
- `test_client_requests.py` (7 KB) — (sem cabeçalho)
- `test_custom_client.py` (3 KB) — (sem cabeçalho)
- `test_http_options.py` (9 KB) — (sem cabeçalho)
- `test_httpx2_client.py` (50 KB) — (sem cabeçalho)
- `test_replay_client_equality.py` (5 KB) — (sem cabeçalho)
- `test_retries.py` (38 KB) — (sem cabeçalho)
- `test_upload_api_version.py` (10 KB) — tipos: _Recorder
- `test_upload_errors.py` (6 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/common/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_common.py` (30 KB) — tipos: SimpleModel, Chain, Tree, ReprFalseModel
- `test_duck_type.py` (2 KB) — tipos: TestIsDuckTypeOf

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/`
- `conftest.py` (8 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/documents/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_delete.py` (2 KB) — (sem cabeçalho)
- `test_get.py` (3 KB) — (sem cabeçalho)
- `test_list.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/errors/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_api_error.py` (12 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/file_search_stores/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_create.py` (2 KB) — (sem cabeçalho)
- `test_delete.py` (2 KB) — (sem cabeçalho)
- `test_get.py` (3 KB) — (sem cabeçalho)
- `test_import_file.py` (4 KB) — (sem cabeçalho)
- `test_list.py` (2 KB) — (sem cabeçalho)
- `test_multimodal_flow.py` (5 KB) — tipos: MultimodalFlowParams
- `test_upload_to_file_search_store.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/files/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_delete.py` (1 KB) — (sem cabeçalho)
- `test_download.py` (16 KB) — tipos: _AsyncMockChunkIter, _AsyncHttpxMockChunkIter, _AsyncWriter
- `test_get.py` (1 KB) — (sem cabeçalho)
- `test_list.py` (2 KB) — (sem cabeçalho)
- `test_register.py` (8 KB) — tipos: FakeCredentials
- `test_register_table.py` (2 KB) — (sem cabeçalho)
- `test_upload.py` (8 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/gaos/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `conftest.py` (7 KB) — tipos: CapturedRequest, RawHttpResponse, MockGaosServer, _GaosHTTPServer
- `test_api_version.py` (3 KB) — (sem cabeçalho)
- `test_credentials_lifecycle.py` (11 KB) — (sem cabeçalho)
- `test_decisions.py` (4 KB) — (sem cabeçalho)
- `test_environments_lifecycle.py` (19 KB) — (sem cabeçalho)
- `test_serialization_requirements.py` (17 KB) — (sem cabeçalho)
- `test_triggers_lifecycle.py` (5 KB) — (sem cabeçalho)
- `test_unknown_fields.py` (14 KB) — (sem cabeçalho)
- `test_voices_lifecycle.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/imports/`
- `test_local_tokenizer_extras.py` (2 KB) — (sem cabeçalho)
- `test_no_optional_imports.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/interactions/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_auth.py` (23 KB) — (sem cabeçalho)
- `test_automatic_continuation.py` (82 KB) — tipos: _FakeClock
- `test_httpx_compat.py` (13 KB) — (sem cabeçalho)
- `test_integration.py` (11 KB) — (sem cabeçalho)
- `test_paths.py` (6 KB) — (sem cabeçalho)
- `test_retry_options.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/live/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_live.py` (82 KB) — (sem cabeçalho)
- `test_live_music.py` (12 KB) — (sem cabeçalho)
- `test_live_response.py` (5 KB) — (sem cabeçalho)
- `test_send_client_content.py` (5 KB) — (sem cabeçalho)
- `test_send_context_update.py` (5 KB) — (sem cabeçalho)
- `test_send_realtime_input.py` (9 KB) — (sem cabeçalho)
- `test_send_tool_response.py` (10 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/live_api/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `conftest.py` (1 KB) — (sem cabeçalho)
- `test_live_session.py` (9 KB) — tipos: _Turn

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/local_tokenizer/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_local_tokenizer.py` (15 KB) — tipos: TestLocalTokenizer, TestParseHexByte, TestLocalTokenizerHuggingFace
- `test_local_tokenizer_loader.py` (8 KB) — tipos: TestGetTokenizerName, TestLoaderFunctions, TestGetHuggingfaceTokenizer

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/mcp/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_has_mcp_tool_usage.py` (2 KB) — (sem cabeçalho)
- `test_mcp_to_gemini_tools.py` (11 KB) — (sem cabeçalho)
- `test_parse_config_for_mcp_sessions.py` (6 KB) — (sem cabeçalho)
- `test_parse_config_for_mcp_usage.py` (4 KB) — (sem cabeçalho)
- `test_set_mcp_usage_header.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/models/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `constants.py` (0 KB) — (sem cabeçalho)
- `test_compute_tokens.py` (4 KB) — (sem cabeçalho)
- `test_count_tokens.py` (5 KB) — (sem cabeçalho)
- `test_delete.py` (3 KB) — (sem cabeçalho)
- `test_edit_image.py` (9 KB) — (sem cabeçalho)
- `test_embed_content.py` (9 KB) — (sem cabeçalho)
- `test_function_call_streaming.py` (14 KB) — (sem cabeçalho)
- `test_gc_continuation_token.py` (139 KB) — (sem cabeçalho)
- `test_generate_content.py` (83 KB) — tipos: InstrumentEnum
- `test_generate_content_cached_content.py` (5 KB) — (sem cabeçalho)
- `test_generate_content_config_zero_value.py` (3 KB) — (sem cabeçalho)
- `test_generate_content_continuation_token.py` (4 KB) — (sem cabeçalho)
- `test_generate_content_from_apikey.py` (1 KB) — (sem cabeçalho)
- `test_generate_content_http_options.py` (1 KB) — (sem cabeçalho)
- `test_generate_content_image_generation.py` (5 KB) — (sem cabeçalho)
- `test_generate_content_mcp.py` (10 KB) — (sem cabeçalho)
- `test_generate_content_media_resolution.py` (3 KB) — (sem cabeçalho)
- `test_generate_content_model.py` (4 KB) — (sem cabeçalho)
- `test_generate_content_multi_regional.py` (3 KB) — (sem cabeçalho)
- `test_generate_content_part.py` (27 KB) — (sem cabeçalho)
- `test_generate_content_thought.py` (2 KB) — (sem cabeçalho)
- `test_generate_content_tools.py` (71 KB) — tipos: FunctionHolder
- `test_generate_images.py` (7 KB) — (sem cabeçalho)
- `test_generate_videos.py` (21 KB) — (sem cabeçalho)
- `test_get.py` (3 KB) — (sem cabeçalho)
- `test_list.py` (7 KB) — (sem cabeçalho)
- `test_recontext_image.py` (3 KB) — (sem cabeçalho)
- `test_segment_image.py` (5 KB) — (sem cabeçalho)
- `test_update.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/operations/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_get.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/public_samples/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_gemini_text_only.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/`
- `pytest_helper.py` (9 KB) — tipos: TestTableItem

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/shared/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/shared/batches/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_create_delete.py` (2 KB) — (sem cabeçalho)
- `test_create_get_cancel.py` (2 KB) — (sem cabeçalho)
- `test_list.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/shared/caches/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_create_get_delete.py` (2 KB) — (sem cabeçalho)
- `test_create_update_get.py` (2 KB) — (sem cabeçalho)
- `test_list.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/shared/chats/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_send_message.py` (1 KB) — tipos: _SendMessageParameters
- `test_send_message_stream.py` (1 KB) — tipos: _SendMessageStreamParameters

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/shared/files/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_list.py` (1 KB) — (sem cabeçalho)
- `test_upload_get_delete.py` (2 KB) — tipos: _UploadGetDeleteParameters

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/shared/models/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_compute_tokens.py` (1 KB) — (sem cabeçalho)
- `test_count_tokens.py` (1 KB) — (sem cabeçalho)
- `test_edit_image.py` (2 KB) — (sem cabeçalho)
- `test_embed.py` (1 KB) — (sem cabeçalho)
- `test_generate_content.py` (2 KB) — (sem cabeçalho)
- `test_generate_content_stream.py` (1 KB) — tipos: _GenerateContentStreamParameters
- `test_generate_images.py` (1 KB) — (sem cabeçalho)
- `test_generate_videos.py` (2 KB) — (sem cabeçalho)
- `test_list.py` (1 KB) — (sem cabeçalho)
- `test_recontext_image.py` (2 KB) — (sem cabeçalho)
- `test_segment_image.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/shared/tunings/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_create.py` (1 KB) — (sem cabeçalho)
- `test_create_get_cancel.py` (2 KB) — (sem cabeçalho)
- `test_list.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/tokens/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_create.py` (6 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/transformers/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_blobs.py` (2 KB) — (sem cabeçalho)
- `test_bytes.py` (0 KB) — (sem cabeçalho)
- `test_function_responses.py` (2 KB) — (sem cabeçalho)
- `test_schema.py` (20 KB) — tipos: CurrencyInfo, CountryInfo, CountryInfoWithCurrency, CountryInfoWithNullFields
- `test_t_batch.py` (11 KB) — tipos: TestBatchJobSource, TestBatchJobDestination, TestBatchJobName, TestJobState
- `test_t_content.py` (4 KB) — (sem cabeçalho)
- `test_t_contents.py` (10 KB) — (sem cabeçalho)
- `test_t_part.py` (2 KB) — (sem cabeçalho)
- `test_t_parts.py` (2 KB) — (sem cabeçalho)
- `test_t_tool.py` (5 KB) — (sem cabeçalho)
- `test_t_tools.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/tunings/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_cancel.py` (1 KB) — (sem cabeçalho)
- `test_end_to_end.py` (3 KB) — (sem cabeçalho)
- `test_get.py` (3 KB) — (sem cabeçalho)
- `test_list.py` (3 KB) — (sem cabeçalho)
- `test_tune.py` (24 KB) — (sem cabeçalho)
- `test_validate_reward.py` (8 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/tests/types/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `test_bytes_internal.py` (8 KB) — (sem cabeçalho)
- `test_bytes_type.py` (6 KB) — tipos: MyBytesModel, MyAnyModel
- `test_future.py` (4 KB) — tipos: ComplexType, FakeClient
- `test_optional_types.py` (1 KB) — (sem cabeçalho)
- `test_part_type.py` (17 KB) — (sem cabeçalho)
- `test_schema_from_json_schema.py` (14 KB) — (sem cabeçalho)
- `test_schema_json_schema.py` (15 KB) — (sem cabeçalho)
- `test_types.py` (86 KB) — tipos: SubPart, SubFunctionResponsePart, FakeClient

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/genai/`
- `tokens.py` (12 KB) — tipos: Tokens, AsyncTokens
- `triggers.py` (2 KB) — (sem cabeçalho)
- `tunings.py` (133 KB) — tipos: Tunings, AsyncTunings, _IpythonUtils
- `types.py` (884 KB) — tipos: MediaProcessing, Outcome, Language, FunctionResponseScheduling
- `version.py` (1 KB) — (sem cabeçalho)
- `voices.py` (1 KB) — (sem cabeçalho)
- `webhooks.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/google/oauth2/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_client.py` (22 KB) — (sem cabeçalho)
- `_client_async.py` (16 KB) — (sem cabeçalho)
- `_credentials_async.py` (4 KB) — tipos: Credentials, UserAccessTokenCredentials
- `_id_token_async.py` (12 KB) — (sem cabeçalho)
- `_reauth_async.py` (11 KB) — (sem cabeçalho)
- `_service_account_async.py` (5 KB) — tipos: Credentials, IDTokenCredentials
- `challenges.py` (10 KB) — tipos: ReauthChallenge, PasswordChallenge, SecurityKeyChallenge, SamlChallenge
- `credentials.py` (25 KB) — tipos: Credentials, UserAccessTokenCredentials
- `gdch_credentials.py` (9 KB) — tipos: ServiceAccountCredentials
- `id_token.py` (17 KB) — (sem cabeçalho)
- `reauth.py` (13 KB) — (sem cabeçalho)
- `service_account.py` (33 KB) — tipos: Credentials, IDTokenCredentials
- `sts.py` (8 KB) — tipos: Client
- `utils.py` (6 KB) — tipos: ClientAuthType, ClientAuthentication, OAuthClientAuthHandler
- `webauthn_handler.py` (3 KB) — tipos: WebAuthnHandler, PluginHandler
- `webauthn_handler_factory.py` (0 KB) — tipos: WebauthnHandlerFactory
- `webauthn_types.py` (5 KB) — tipos: PublicKeyCredentialDescriptor, AuthenticationExtensionsClientInputs, GetRequest, AuthenticatorAssertionResponse

### `nuvem_mcp_hub/.venv/Lib/site-packages/groq/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `_base_client.py` (72 KB) — tipos: PageInfo, BasePage, BaseSyncPage, AsyncPaginator
- `_client.py` (22 KB) — tipos: Groq, AsyncGroq, GroqWithRawResponse, AsyncGroqWithRawResponse
- `_compat.py` (7 KB) — tipos: _ModelDumpKwargs
- `_constants.py` (0 KB) — (sem cabeçalho)
- `_exceptions.py` (3 KB) — tipos: GroqError, APIError, APIResponseValidationError, APIStatusError
- `_files.py` (5 KB) — (sem cabeçalho)
- `_models.py` (34 KB) — tipos: _ConfigProtocol, BaseModel, _EagerIterable, CachedDiscriminatorType
- `_qs.py` (5 KB) — tipos: Querystring, Options
- `_resource.py` (1 KB) — tipos: SyncAPIResource, AsyncAPIResource
- `_response.py` (28 KB) — tipos: BaseAPIResponse, APIResponse, AsyncAPIResponse, BinaryAPIResponse
- `_streaming.py` (13 KB) — tipos: Stream, AsyncStream, ServerSentEvent, SSEDecoder
- `_types.py` (8 KB) — tipos: RequestOptions, NotGiven, Omit, ModelBuilderProtocol

### `nuvem_mcp_hub/.venv/Lib/site-packages/groq/_utils/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `_compat.py` (1 KB) — (sem cabeçalho)
- `_datetime_parse.py` (4 KB) — (sem cabeçalho)
- `_json.py` (1 KB) — tipos: _CustomEncoder
- `_logs.py` (1 KB) — (sem cabeçalho)
- `_path.py` (5 KB) — (sem cabeçalho)
- `_proxy.py` (2 KB) — tipos: LazyProxy
- `_reflection.py` (1 KB) — (sem cabeçalho)
- `_resources_proxy.py` (1 KB) — tipos: ResourcesProxy
- `_streams.py` (0 KB) — (sem cabeçalho)
- `_sync.py` (2 KB) — (sem cabeçalho)
- `_transform.py` (16 KB) — tipos: PropertyInfo
- `_typing.py` (5 KB) — (sem cabeçalho)
- `_utils.py` (13 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/groq/`
- `_version.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/groq/resources/`
- `__init__.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/groq/resources/audio/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `audio.py` (5 KB) — tipos: Audio, AsyncAudio, AudioWithRawResponse, AsyncAudioWithRawResponse
- `speech.py` (8 KB) — tipos: Speech, AsyncSpeech, SpeechWithRawResponse, AsyncSpeechWithRawResponse
- `transcriptions.py` (17 KB) — tipos: Transcriptions, AsyncTranscriptions, TranscriptionsWithRawResponse, AsyncTranscriptionsWithRawResponse
- `translations.py` (10 KB) — tipos: Translations, AsyncTranslations, TranslationsWithRawResponse, AsyncTranslationsWithRawResponse

### `nuvem_mcp_hub/.venv/Lib/site-packages/groq/resources/`
- `batches.py` (16 KB) — tipos: Batches, AsyncBatches, BatchesWithRawResponse, AsyncBatchesWithRawResponse

### `nuvem_mcp_hub/.venv/Lib/site-packages/groq/resources/chat/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `chat.py` (3 KB) — tipos: Chat, AsyncChat, ChatWithRawResponse, AsyncChatWithRawResponse
- `completions.py` (53 KB) — tipos: Completions, AsyncCompletions, CompletionsWithRawResponse, AsyncCompletionsWithRawResponse

### `nuvem_mcp_hub/.venv/Lib/site-packages/groq/resources/`
- `embeddings.py` (8 KB) — tipos: Embeddings, AsyncEmbeddings, EmbeddingsWithRawResponse, AsyncEmbeddingsWithRawResponse
- `files.py` (19 KB) — tipos: Files, AsyncFiles, FilesWithRawResponse, AsyncFilesWithRawResponse
- `models.py` (10 KB) — tipos: Models, AsyncModels, ModelsWithRawResponse, AsyncModelsWithRawResponse

### `nuvem_mcp_hub/.venv/Lib/site-packages/groq/types/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/groq/types/audio/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `speech_create_params.py` (1 KB) — tipos: SpeechCreateParams
- `transcription.py` (0 KB) — tipos: Transcription
- `transcription_create_params.py` (4 KB) — tipos: TranscriptionCreateParams
- `translation.py` (0 KB) — tipos: Translation
- `translation_create_params.py` (2 KB) — tipos: TranslationCreateParams

### `nuvem_mcp_hub/.venv/Lib/site-packages/groq/types/`
- `batch_cancel_response.py` (3 KB) — tipos: ErrorsData, Errors, RequestCounts, BatchCancelResponse
- `batch_create_params.py` (1 KB) — tipos: BatchCreateParams
- `batch_create_response.py` (3 KB) — tipos: ErrorsData, Errors, RequestCounts, BatchCreateResponse
- `batch_list_response.py` (3 KB) — tipos: DataErrorsData, DataErrors, DataRequestCounts, Data
- `batch_retrieve_response.py` (3 KB) — tipos: ErrorsData, Errors, RequestCounts, BatchRetrieveResponse

### `nuvem_mcp_hub/.venv/Lib/site-packages/groq/types/chat/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `chat_completion.py` (6 KB) — tipos: ChoiceLogprobs, Choice, McpListToolTool, McpListTool
- `chat_completion_assistant_message_param.py` (2 KB) — tipos: FunctionCall, ChatCompletionAssistantMessageParam
- `chat_completion_chunk.py` (7 KB) — tipos: ChoiceDeltaFunctionCall, ChoiceDeltaToolCallFunction, ChoiceDeltaToolCall, ChoiceDelta
- `chat_completion_content_part_image_param.py` (1 KB) — tipos: ImageURL, ChatCompletionContentPartImageParam
- `chat_completion_content_part_param.py` (1 KB) — tipos: ChatCompletionRequestMessageContentPartDocumentDocument, ChatCompletionRequestMessageContentPartDocument
- `chat_completion_content_part_text_param.py` (0 KB) — tipos: ChatCompletionContentPartTextParam
- `chat_completion_function_call_option_param.py` (0 KB) — tipos: ChatCompletionFunctionCallOptionParam
- `chat_completion_function_message_param.py` (1 KB) — tipos: ChatCompletionFunctionMessageParam
- `chat_completion_message.py` (8 KB) — tipos: AnnotationDocumentCitation, AnnotationFunctionCitation, Annotation, ExecutedToolBrowserResult
- `chat_completion_message_param.py` (1 KB) — (sem cabeçalho)
- `chat_completion_message_tool_call.py` (1 KB) — tipos: Function, ChatCompletionMessageToolCall
- `chat_completion_message_tool_call_param.py` (1 KB) — tipos: Function, ChatCompletionMessageToolCallParam
- `chat_completion_named_tool_choice_param.py` (1 KB) — tipos: Function, ChatCompletionNamedToolChoiceParam
- `chat_completion_role.py` (0 KB) — (sem cabeçalho)
- `chat_completion_system_message_param.py` (1 KB) — tipos: ChatCompletionSystemMessageParam
- `chat_completion_token_logprob.py` (2 KB) — tipos: TopLogprob, ChatCompletionTokenLogprob
- `chat_completion_tool_choice_option_param.py` (0 KB) — (sem cabeçalho)
- `chat_completion_tool_message_param.py` (1 KB) — tipos: ChatCompletionToolMessageParam
- `chat_completion_tool_param.py` (1 KB) — tipos: ChatCompletionToolParam
- `chat_completion_user_message_param.py` (1 KB) — tipos: ChatCompletionUserMessageParam
- `completion_create_params.py` (17 KB) — tipos: CompletionCreateParams, CompoundCustomModels, CompoundCustomToolsWolframSettings, CompoundCustomTools

### `nuvem_mcp_hub/.venv/Lib/site-packages/groq/types/`
- `completion_usage.py` (1 KB) — tipos: CompletionTokensDetails, PromptTokensDetails, CompletionUsage
- `create_embedding_response.py` (1 KB) — tipos: Usage, CreateEmbeddingResponse
- `embedding.py` (1 KB) — tipos: Embedding
- `embedding_create_params.py` (1 KB) — tipos: EmbeddingCreateParams
- `file_create_params.py` (1 KB) — tipos: FileCreateParams
- `file_create_response.py` (1 KB) — tipos: FileCreateResponse
- `file_delete_response.py` (0 KB) — tipos: FileDeleteResponse
- `file_info_response.py` (1 KB) — tipos: FileInfoResponse
- `file_list_response.py` (1 KB) — tipos: Data, FileListResponse
- `model.py` (1 KB) — tipos: Model
- `model_deleted.py` (0 KB) — tipos: ModelDeleted
- `model_list_response.py` (0 KB) — tipos: ModelListResponse

### `nuvem_mcp_hub/.venv/Lib/site-packages/groq/types/shared/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `error_object.py` (1 KB) — tipos: Debug, ErrorObject
- `function_definition.py` (1 KB) — tipos: FunctionDefinition
- `function_parameters.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/groq/types/shared_params/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `function_definition.py` (1 KB) — tipos: FunctionDefinition
- `function_parameters.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/h11/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_abnf.py` (5 KB) — (sem cabeçalho)
- `_connection.py` (26 KB) — tipos: NEED_DATA, PAUSED, Connection
- `_events.py` (12 KB) — tipos: Event, Request, _ResponseBase, InformationalResponse
- `_headers.py` (10 KB) — tipos: Headers
- `_readers.py` (8 KB) — tipos: ContentLengthReader, ChunkedReader, Http10Reader
- `_receivebuffer.py` (5 KB) — tipos: ReceiveBuffer
- `_state.py` (13 KB) — tipos: CLIENT, SERVER, IDLE, SEND_RESPONSE
- `_util.py` (5 KB) — tipos: ProtocolError, LocalProtocolError, RemoteProtocolError, Sentinel
- `_version.py` (1 KB) — (sem cabeçalho)
- `_writers.py` (5 KB) — tipos: BodyWriter, ContentLengthWriter, ChunkedWriter, Http10Writer

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpcore/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `_api.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpcore/_async/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `connection.py` (8 KB) — tipos: AsyncHTTPConnection
- `connection_pool.py` (17 KB) — tipos: AsyncPoolRequest, AsyncConnectionPool, PoolByteStream
- `http11.py` (14 KB) — tipos: HTTPConnectionState, AsyncHTTP11Connection, HTTP11ConnectionByteStream, AsyncHTTP11UpgradeStream
- `http2.py` (23 KB) — tipos: HTTPConnectionState, AsyncHTTP2Connection, HTTP2ConnectionByteStream
- `http_proxy.py` (14 KB) — tipos: AsyncHTTPProxy, AsyncForwardHTTPConnection, AsyncTunnelHTTPConnection
- `interfaces.py` (4 KB) — tipos: AsyncRequestInterface, AsyncConnectionInterface
- `socks_proxy.py` (14 KB) — tipos: AsyncSOCKSProxy, AsyncSocks5Connection

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpcore/_backends/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `anyio.py` (5 KB) — tipos: AnyIOStream, AnyIOBackend
- `auto.py` (2 KB) — tipos: AutoBackend
- `base.py` (3 KB) — tipos: NetworkStream, NetworkBackend, AsyncNetworkStream, AsyncNetworkBackend
- `mock.py` (4 KB) — tipos: MockSSLObject, MockStream, MockBackend, AsyncMockStream
- `sync.py` (8 KB) — tipos: TLSinTLSStream, SyncStream, SyncBackend
- `trio.py` (6 KB) — tipos: TrioStream, TrioBackend

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpcore/`
- `_exceptions.py` (1 KB) — tipos: ConnectionNotAvailable, ProxyError, UnsupportedProtocol, ProtocolError
- `_models.py` (17 KB) — tipos: ByteStream, Origin, URL, Request
- `_ssl.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpcore/_sync/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `connection.py` (8 KB) — tipos: HTTPConnection
- `connection_pool.py` (17 KB) — tipos: PoolRequest, ConnectionPool, PoolByteStream
- `http11.py` (13 KB) — tipos: HTTPConnectionState, HTTP11Connection, HTTP11ConnectionByteStream, HTTP11UpgradeStream
- `http2.py` (23 KB) — tipos: HTTPConnectionState, HTTP2Connection, HTTP2ConnectionByteStream
- `http_proxy.py` (14 KB) — tipos: HTTPProxy, ForwardHTTPConnection, TunnelHTTPConnection
- `interfaces.py` (4 KB) — tipos: RequestInterface, ConnectionInterface
- `socks_proxy.py` (13 KB) — tipos: SOCKSProxy, Socks5Connection

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpcore/`
- `_synchronization.py` (9 KB) — tipos: AsyncLock, AsyncThreadLock, AsyncEvent, AsyncSemaphore
- `_trace.py` (4 KB) — tipos: Trace
- `_utils.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpcore-1.0.9.dist-info/licenses/`
- `LICENSE.md` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpcore2/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `_api.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpcore2/_async/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `connection.py` (8 KB) — tipos: AsyncHTTPConnection
- `connection_pool.py` (19 KB) — tipos: AsyncPoolRequest, AsyncConnectionPool, PoolByteStream
- `http11.py` (14 KB) — tipos: HTTPConnectionState, AsyncHTTP11Connection, HTTP11ConnectionByteStream, AsyncHTTP11UpgradeStream
- `http2.py` (25 KB) — tipos: HTTPConnectionState, AsyncHTTP2Connection, HTTP2ConnectionByteStream
- `http_proxy.py` (15 KB) — tipos: AsyncHTTPProxy, AsyncForwardHTTPConnection, AsyncTunnelHTTPConnection
- `interfaces.py` (5 KB) — tipos: AsyncRequestInterface, AsyncConnectionInterface
- `socks_proxy.py` (14 KB) — tipos: AsyncSOCKSProxy, AsyncSocks5Connection

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpcore2/_backends/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `anyio.py` (5 KB) — tipos: AnyIOStream, AnyIOBackend
- `auto.py` (2 KB) — tipos: AutoBackend
- `base.py` (3 KB) — tipos: NetworkStream, NetworkBackend, AsyncNetworkStream, AsyncNetworkBackend
- `mock.py` (4 KB) — tipos: MockSSLObject, MockStream, MockBackend, AsyncMockStream
- `sync.py` (8 KB) — tipos: TLSinTLSStream, SyncStream, SyncBackend
- `trio.py` (6 KB) — tipos: TrioStream, TrioBackend

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpcore2/`
- `_exceptions.py` (1 KB) — tipos: ConnectionNotAvailable, ProxyError, UnsupportedProtocol, ProtocolError
- `_models.py` (17 KB) — tipos: ByteStream, Origin, URL, Request
- `_ssl.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpcore2/_sync/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `connection.py` (8 KB) — tipos: HTTPConnection
- `connection_pool.py` (19 KB) — tipos: PoolRequest, ConnectionPool, PoolByteStream
- `http11.py` (13 KB) — tipos: HTTPConnectionState, HTTP11Connection, HTTP11ConnectionByteStream, HTTP11UpgradeStream
- `http2.py` (24 KB) — tipos: HTTPConnectionState, HTTP2Connection, HTTP2ConnectionByteStream
- `http_proxy.py` (14 KB) — tipos: HTTPProxy, ForwardHTTPConnection, TunnelHTTPConnection
- `interfaces.py` (5 KB) — tipos: RequestInterface, ConnectionInterface
- `socks_proxy.py` (13 KB) — tipos: SOCKSProxy, Socks5Connection

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpcore2/`
- `_synchronization.py` (10 KB) — tipos: AsyncLock, AsyncThreadLock, AsyncEvent, AsyncSemaphore
- `_trace.py` (4 KB) — tipos: Trace
- `_utils.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpcore2-2.16.0.dist-info/licenses/`
- `LICENSE.md` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpx/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `__version__.py` (0 KB) — (sem cabeçalho)
- `_api.py` (11 KB) — (sem cabeçalho)
- `_auth.py` (12 KB) — tipos: Auth, FunctionAuth, BasicAuth, NetRCAuth
- `_client.py` (64 KB) — tipos: UseClientDefault, ClientState, BoundSyncStream, BoundAsyncStream
- `_config.py` (8 KB) — tipos: UnsetType, Timeout, Limits, Proxy
- `_content.py` (8 KB) — tipos: ByteStream, IteratorByteStream, AsyncIteratorByteStream, UnattachedStream
- `_decoders.py` (12 KB) — tipos: ContentDecoder, IdentityDecoder, DeflateDecoder, GZipDecoder
- `_exceptions.py` (8 KB) — tipos: HTTPError, RequestError, TransportError, TimeoutException
- `_main.py` (15 KB) — (sem cabeçalho)
- `_models.py` (44 KB) — tipos: Headers, Request, Response, Cookies
- `_multipart.py` (10 KB) — tipos: DataField, FileField, MultipartStream
- `_status_codes.py` (6 KB) — tipos: codes

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpx/_transports/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `asgi.py` (5 KB) — tipos: ASGIResponseStream, ASGITransport
- `base.py` (2 KB) — tipos: BaseTransport, AsyncBaseTransport
- `default.py` (14 KB) — tipos: ResponseStream, HTTPTransport, AsyncResponseStream, AsyncHTTPTransport
- `mock.py` (1 KB) — tipos: MockTransport
- `wsgi.py` (5 KB) — tipos: WSGIByteStream, WSGITransport

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpx/`
- `_types.py` (3 KB) — tipos: SyncByteStream, AsyncByteStream
- `_urlparse.py` (18 KB) — tipos: ParseResult
- `_urls.py` (21 KB) — tipos: URL, QueryParams
- `_utils.py` (8 KB) — tipos: URLPattern

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpx-0.28.1.dist-info/licenses/`
- `LICENSE.md` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpx2/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `__version__.py` (0 KB) — (sem cabeçalho)
- `_alias.py` (2 KB) — tipos: _AliasLoader, _AliasFinder
- `_api.py` (14 KB) — (sem cabeçalho)
- `_auth.py` (12 KB) — tipos: Auth, FunctionAuth, BasicAuth, NetRCAuth
- `_client.py` (74 KB) — tipos: UseClientDefault, ClientState, BoundSyncStream, BoundAsyncStream
- `_config.py` (7 KB) — tipos: UnsetType, Timeout, Limits, Proxy
- `_content.py` (8 KB) — tipos: ByteStream, IteratorByteStream, AsyncIteratorByteStream, UnattachedStream
- `_cookies.py` (3 KB) — tipos: IndexedCookieJar
- `_decoders.py` (15 KB) — tipos: Decompressor, ZlibDecompressor, ContentDecoder, IdentityDecoder
- `_exceptions.py` (9 KB) — tipos: HTTPXDeprecationWarning, HTTPError, RequestError, TransportError
- `_main.py` (15 KB) — (sem cabeçalho)
- `_models.py` (45 KB) — tipos: Headers, Request, Response, Cookies
- `_multipart.py` (10 KB) — tipos: DataField, FileField, MultipartStream
- `_sse.py` (7 KB) — tipos: SSEError, ServerSentEvent, _SSEEventDecoder, _SSELineDecoder
- `_status_codes.py` (6 KB) — tipos: _CodesMeta, codes

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpx2/_transports/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `asgi.py` (5 KB) — tipos: ASGIResponseStream, ASGITransport
- `base.py` (3 KB) — tipos: BaseTransport, AsyncBaseTransport
- `default.py` (14 KB) — tipos: ResponseStream, HTTPTransport, AsyncResponseStream, AsyncHTTPTransport
- `mock.py` (1 KB) — tipos: MockTransport
- `wsgi.py` (5 KB) — tipos: WSGIByteStream, WSGITransport

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpx2/`
- `_types.py` (3 KB) — tipos: SyncByteStream, AsyncByteStream
- `_urlparse.py` (18 KB) — tipos: ParseResult
- `_urls.py` (23 KB) — tipos: URL, Origin, QueryParams
- `_utils.py` (10 KB) — tipos: URLPattern

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpx2/websockets/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `_api.py` (62 KB) — tipos: ShouldClose, EndOfStream, WebSocketSession, AsyncWebSocketSession
- `_exceptions.py` (1 KB) — tipos: HTTPXWSException, WebSocketUpgradeError, WebSocketDisconnect, WebSocketInvalidTypeReceived
- `_ping.py` (1 KB) — tipos: PingManagerBase, PingManager, AsyncPingManager
- `_transport.py` (11 KB) — tipos: ASGIWebSocketTransportError, UnhandledASGIMessageType, UnhandledWebSocketEvent, ASGIWebSocketAsyncNetworkStream

### `nuvem_mcp_hub/.venv/Lib/site-packages/httpx2-2.16.0.dist-info/licenses/`
- `LICENSE.md` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/idna/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `__main__.py` (0 KB) — (sem cabeçalho)
- `cli.py` (4 KB) — (sem cabeçalho)
- `codec.py` (5 KB) — tipos: Codec, IncrementalEncoder, IncrementalDecoder, StreamWriter
- `compat.py` (1 KB) — (sem cabeçalho)
- `core.py` (24 KB) — tipos: IDNAError, IDNABidiError, InvalidCodepoint, InvalidCodepointContext
- `idnadata.py` (44 KB) — (sem cabeçalho)
- `intranges.py` (2 KB) — (sem cabeçalho)
- `package_data.py` (0 KB) — (sem cabeçalho)
- `uts46data.py` (229 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/idna-3.18.dist-info/licenses/`
- `LICENSE.md` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/malt/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `_version.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/malt/converters/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `asserts.py` (2 KB) — tipos: AssertTransformer
- `break_statements.py` (6 KB) — tipos: _Break, BreakTransformer
- `call_trees.py` (7 KB) — tipos: _Function, _ArgTemplateBuilder, CallTreeTransformer
- `conditional_expressions.py` (2 KB) — tipos: ConditionalExpressionTransformer
- `continue_statements.py` (6 KB) — tipos: _Continue, _Block, ContinueCanonicalizationTransformer
- `control_flow.py` (14 KB) — tipos: _Function, ControlFlowTransformer, AnnotatedDef
- `directives.py` (7 KB) — tipos: _LoopScope, DirectivesTransformer
- `functions.py` (5 KB) — tipos: _Function, FunctionTransformer
- `lists.py` (8 KB) — tipos: _Statement, ListTransformer
- `logical_expressions.py` (4 KB) — tipos: LogicalExpressionTransformer
- `return_statements.py` (13 KB) — tipos: _RewriteBlock, ConditionalReturnRewriter, _Block, _Function
- `slices.py` (5 KB) — tipos: SliceTransformer
- `variables.py` (3 KB) — tipos: VariableAccessTransformer

### `nuvem_mcp_hub/.venv/Lib/site-packages/malt/core/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `ag_ctx.py` (3 KB) — tipos: Status, ControlStatusCtx, NullCtx
- `config.py` (2 KB) — (sem cabeçalho)
- `config_lib.py` (2 KB) — tipos: Rule, Action, DoNotConvert, Convert
- `converter.py` (10 KB) — tipos: Feature, ConversionOptions, ProgramContext, Base
- `unsupported_features_checker.py` (2 KB) — tipos: UnsupportedFeaturesChecker

### `nuvem_mcp_hub/.venv/Lib/site-packages/malt/impl/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `api.py` (25 KB) — tipos: AutoGraphError, ConversionError, StagingError, _ErrorMetadata
- `conversion.py` (8 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/malt/lang/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `directives.py` (3 KB) — (sem cabeçalho)
- `special_functions.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/malt/operators/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `conditional_expressions.py` (1 KB) — (sem cabeçalho)
- `control_flow.py` (8 KB) — (sem cabeçalho)
- `data_structures.py` (4 KB) — tipos: ListPopOpts, ListStackOpts
- `dispatch_context.py` (1 KB) — tipos: DispatchContext
- `exceptions.py` (2 KB) — (sem cabeçalho)
- `function_wrappers.py` (3 KB) — tipos: FunctionScope
- `logical.py` (2 KB) — (sem cabeçalho)
- `py_builtins.py` (12 KB) — (sem cabeçalho)
- `slices.py` (2 KB) — tipos: GetItemOpts
- `variables.py` (3 KB) — tipos: Undefined, UndefinedReturnValue

### `nuvem_mcp_hub/.venv/Lib/site-packages/malt/pyct/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `anno.py` (6 KB) — tipos: NoValue, Basic, Static
- `ast_util.py` (10 KB) — tipos: CleanCopier, SymbolRenamer, PatternMatcher
- `cache.py` (3 KB) — tipos: _TransformedFnCache, CodeObjectCache, UnboundInstanceCache
- `cfg.py` (31 KB) — tipos: Node, Graph, _WalkMode, GraphVisitor

### `nuvem_mcp_hub/.venv/Lib/site-packages/malt/pyct/common_transformers/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `anf.py` (23 KB) — tipos: DummyGensym, ASTEdgePattern, AnfTransformer

### `nuvem_mcp_hub/.venv/Lib/site-packages/malt/pyct/`
- `error_utils.py` (7 KB) — tipos: FrameInfo, MultilineMessageKeyError, ErrorMetadataBase
- `errors.py` (1 KB) — tipos: PyCTError, UnsupportedLanguageElementError, InaccessibleSourceCodeError
- `inspect_utils.py` (11 KB) — (sem cabeçalho)
- `loader.py` (3 KB) — (sem cabeçalho)
- `naming.py` (2 KB) — tipos: Namer
- `origin_info.py` (10 KB) — tipos: LineLocation, Location, OriginInfo, _Function
- `parser.py` (12 KB) — (sem cabeçalho)
- `pretty_printer.py` (4 KB) — tipos: PrettyPrinter
- `qual_names.py` (8 KB) — tipos: CallerMustSetThis, Symbol, Literal, QN

### `nuvem_mcp_hub/.venv/Lib/site-packages/malt/pyct/static_analysis/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `activity.py` (25 KB) — tipos: Scope, _Comprehension, _FunctionOrClass, ActivityAnalyzer
- `annos.py` (2 KB) — tipos: NoValue, NodeAnno
- `liveness.py` (8 KB) — tipos: Analyzer, TreeAnnotator
- `reaching_definitions.py` (9 KB) — tipos: Definition, _NodeState, Analyzer, TreeAnnotator
- `reaching_fndefs.py` (5 KB) — tipos: Definition, _NodeState, Analyzer, TreeAnnotator
- `type_inference.py` (19 KB) — tipos: Resolver, _TypeMap, StmtInferrer, Analyzer

### `nuvem_mcp_hub/.venv/Lib/site-packages/malt/pyct/`
- `templates.py` (10 KB) — tipos: ContextAdjuster, ReplaceTransformer
- `transformer.py` (16 KB) — tipos: AnalysisLevel, Context, EntityInfo, _StateStack
- `transpiler.py` (17 KB) — tipos: _PythonFnFactory, GenericTranspiler, PyToPy

### `nuvem_mcp_hub/.venv/Lib/site-packages/malt/utils/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `ag_logging.py` (4 KB) — (sem cabeçalho)
- `type_registry.py` (2 KB) — tipos: TypeRegistry

### `nuvem_mcp_hub/.venv/Lib/site-packages/multidict/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_abc.py` (3 KB) — tipos: SupportsKeys, SupportsIKeys, MultiMapping, MutableMultiMapping
- `_compat.py` (0 KB) — (sem cabeçalho)
- `_multidict_py.py` (50 KB) — tipos: istr, _PairLock, _Iter, _ViewBase

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/`
- `__init__.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/`
- `__init__.py` (6 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/approximation/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `clique.py` (8 KB) — (sem cabeçalho)
- `clustering_coefficient.py` (2 KB) — (sem cabeçalho)
- `connectivity.py` (13 KB) — (sem cabeçalho)
- `density.py` (15 KB) — (sem cabeçalho)
- `distance_measures.py` (6 KB) — (sem cabeçalho)
- `dominating_set.py` (5 KB) — (sem cabeçalho)
- `kcomponents.py` (13 KB) — tipos: _AntiGraph
- `matching.py` (1 KB) — (sem cabeçalho)
- `maxcut.py` (4 KB) — (sem cabeçalho)
- `ramsey.py` (1 KB) — (sem cabeçalho)
- `steinertree.py` (9 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/approximation/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_approx_clust_coeff.py` (1 KB) — (sem cabeçalho)
- `test_clique.py` (3 KB) — tipos: TestCliqueRemoval, TestMaxClique
- `test_connectivity.py` (6 KB) — tipos: TestAllPairsNodeConnectivityApprox
- `test_density.py` (5 KB) — (sem cabeçalho)
- `test_distance_measures.py` (2 KB) — tipos: TestDiameter
- `test_dominating_set.py` (3 KB) — tipos: TestMinWeightDominatingSet
- `test_kcomponents.py` (11 KB) — tipos: TestAntiGraph
- `test_matching.py` (0 KB) — (sem cabeçalho)
- `test_maxcut.py` (3 KB) — (sem cabeçalho)
- `test_ramsey.py` (1 KB) — (sem cabeçalho)
- `test_steinertree.py` (10 KB) — tipos: TestSteinerTree
- `test_traveling_salesman.py` (31 KB) — tipos: TestBase, TestGreedyTSP, TestSimulatedAnnealingTSP, TestThresholdAcceptingTSP
- `test_treewidth.py` (9 KB) — tipos: TestTreewidthMinDegree, TestTreewidthMinFillIn
- `test_vertex_cover.py` (2 KB) — tipos: TestMWVC

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/approximation/`
- `traveling_salesman.py` (55 KB) — (sem cabeçalho)
- `treewidth.py` (8 KB) — tipos: MinDegreeHeuristic
- `vertex_cover.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/assortativity/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `connectivity.py` (4 KB) — (sem cabeçalho)
- `correlation.py` (9 KB) — (sem cabeçalho)
- `mixing.py` (7 KB) — (sem cabeçalho)
- `neighbor_degree.py` (5 KB) — (sem cabeçalho)
- `pairs.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/assortativity/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `base_test.py` (3 KB) — tipos: BaseTestAttributeMixing, BaseTestDegreeMixing
- `test_connectivity.py` (5 KB) — tipos: TestNeighborConnectivity
- `test_correlation.py` (6 KB) — tipos: TestDegreeMixingCorrelation, TestAttributeMixingCorrelation
- `test_mixing.py` (7 KB) — tipos: TestDegreeMixingDict, TestDegreeMixingMatrix, TestAttributeMixingDict, TestAttributeMixingMatrix
- `test_neighbor_degree.py` (4 KB) — tipos: TestAverageNeighbor
- `test_pairs.py` (3 KB) — tipos: TestAttributeMixingXY, TestDegreeMixingXY

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/`
- `asteroidal.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/bipartite/`
- `__init__.py` (4 KB) — (sem cabeçalho)
- `basic.py` (8 KB) — (sem cabeçalho)
- `centrality.py` (9 KB) — (sem cabeçalho)
- `cluster.py` (13 KB) — (sem cabeçalho)
- `community.py` (9 KB) — (sem cabeçalho)
- `covering.py` (2 KB) — (sem cabeçalho)
- `edgelist.py` (13 KB) — (sem cabeçalho)
- `extendability.py` (4 KB) — (sem cabeçalho)
- `generators.py` (20 KB) — (sem cabeçalho)
- `link_analysis.py` (12 KB) — (sem cabeçalho)
- `matching.py` (21 KB) — (sem cabeçalho)
- `matrix.py` (8 KB) — (sem cabeçalho)
- `projection.py` (17 KB) — (sem cabeçalho)
- `redundancy.py` (3 KB) — (sem cabeçalho)
- `spectral.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/bipartite/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_basic.py` (4 KB) — tipos: TestBipartiteBasic
- `test_centrality.py` (6 KB) — tipos: TestBipartiteCentrality
- `test_cluster.py` (5 KB) — tipos: TestButterflies
- `test_community.py` (14 KB) — tipos: TestBipartiteModularity, TestBipartiteModularityMergeDelta
- `test_covering.py` (1 KB) — tipos: TestMinEdgeCover
- `test_edgelist.py` (8 KB) — tipos: TestEdgelist
- `test_extendability.py` (7 KB) — (sem cabeçalho)
- `test_generators.py` (13 KB) — tipos: TestGeneratorsBipartite
- `test_link_analysis.py` (7 KB) — tipos: TestBipartiteLinkAnalysis
- `test_matching.py` (11 KB) — tipos: TestMatching, TestMinimumWeightFullMatching
- `test_matrix.py` (5 KB) — tipos: TestBiadjacencyMatrix
- `test_project.py` (15 KB) — tipos: TestBipartiteProject, TestBipartiteWeightedProjection
- `test_redundancy.py` (1 KB) — (sem cabeçalho)
- `test_spectral_bipartivity.py` (2 KB) — tipos: TestSpectralBipartivity

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/`
- `boundary.py` (5 KB) — (sem cabeçalho)
- `bridges.py` (6 KB) — (sem cabeçalho)
- `broadcasting.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/centrality/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `betweenness.py` (23 KB) — (sem cabeçalho)
- `betweenness_subset.py` (8 KB) — (sem cabeçalho)
- `closeness.py` (11 KB) — (sem cabeçalho)
- `current_flow_betweenness.py` (12 KB) — (sem cabeçalho)
- `current_flow_betweenness_subset.py` (8 KB) — (sem cabeçalho)
- `current_flow_closeness.py` (3 KB) — (sem cabeçalho)
- `degree_alg.py` (4 KB) — (sem cabeçalho)
- `dispersion.py` (4 KB) — (sem cabeçalho)
- `eigenvector.py` (13 KB) — (sem cabeçalho)
- `flow_matrix.py` (4 KB) — tipos: InverseLaplacian, FullInverseLaplacian, SuperLUInverseLaplacian, CGInverseLaplacian
- `group.py` (30 KB) — (sem cabeçalho)
- `harmonic.py` (3 KB) — (sem cabeçalho)
- `katz.py` (11 KB) — (sem cabeçalho)
- `laplacian.py` (5 KB) — (sem cabeçalho)
- `load.py` (7 KB) — (sem cabeçalho)
- `percolation.py` (4 KB) — (sem cabeçalho)
- `reaching.py` (7 KB) — (sem cabeçalho)
- `second_order.py` (5 KB) — (sem cabeçalho)
- `subgraph_alg.py` (10 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/centrality/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_betweenness_centrality.py` (33 KB) — tipos: TestBetweennessCentrality, TestWeightedBetweennessCentrality, TestEdgeBetweennessCentrality, TestWeightedEdgeBetweennessCentrality
- `test_betweenness_centrality_subset.py` (13 KB) — tipos: TestSubsetBetweennessCentrality, TestEdgeSubsetBetweennessCentrality
- `test_closeness_centrality.py` (10 KB) — tipos: TestClosenessCentrality, TestIncrementalClosenessCentrality
- `test_current_flow_betweenness_centrality.py` (10 KB) — tipos: TestFlowBetweennessCentrality, TestApproximateFlowBetweennessCentrality, TestWeightedFlowBetweennessCentrality, TestEdgeFlowBetweennessCentrality
- `test_current_flow_betweenness_centrality_subset.py` (6 KB) — tipos: TestFlowBetweennessCentrality, TestEdgeFlowBetweennessCentrality
- `test_current_flow_closeness.py` (2 KB) — tipos: TestFlowClosenessCentrality, TestWeightedFlowClosenessCentrality
- `test_degree_centrality.py` (4 KB) — tipos: TestDegreeCentrality
- `test_dispersion.py` (2 KB) — tipos: TestDispersion
- `test_eigenvector_centrality.py` (5 KB) — tipos: TestEigenvectorCentrality, TestEigenvectorCentralityDirected, TestEigenvectorCentralityExceptions
- `test_group.py` (15 KB) — tipos: TestGroupBetweennessCentrality, TestProminentGroup, TestGroupClosenessCentrality, TestGroupDegreeCentrality
- `test_harmonic_centrality.py` (4 KB) — tipos: TestClosenessCentrality
- `test_katz_centrality.py` (11 KB) — tipos: TestKatzCentrality, TestKatzCentralityNumpy, TestKatzCentralityDirected, TestKatzCentralityDirectedNumpy
- `test_laplacian_centrality.py` (6 KB) — (sem cabeçalho)
- `test_load_centrality.py` (11 KB) — tipos: TestLoadCentrality
- `test_percolation_centrality.py` (3 KB) — (sem cabeçalho)
- `test_reaching.py` (5 KB) — tipos: TestGlobalReachingCentrality, TestLocalReachingCentrality
- `test_second_order_centrality.py` (2 KB) — (sem cabeçalho)
- `test_subgraph.py` (4 KB) — tipos: TestSubgraph
- `test_trophic.py` (9 KB) — (sem cabeçalho)
- `test_voterank.py` (2 KB) — tipos: TestVoteRankCentrality

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/centrality/`
- `trophic.py` (5 KB) — (sem cabeçalho)
- `voterank_alg.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/`
- `chains.py` (7 KB) — (sem cabeçalho)
- `chordal.py` (13 KB) — tipos: NetworkXTreewidthBoundExceeded
- `clique.py` (27 KB) — tipos: MaxWeightClique
- `cluster.py` (24 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/coloring/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `equitable_coloring.py` (16 KB) — (sem cabeçalho)
- `greedy_coloring.py` (20 KB) — tipos: _Node, _AdjEntry

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/coloring/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_coloring.py` (23 KB) — tipos: TestColoring

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/`
- `communicability_alg.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/community/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `asyn_fluid.py` (6 KB) — (sem cabeçalho)
- `bipartitions.py` (12 KB) — (sem cabeçalho)
- `centrality.py` (6 KB) — (sem cabeçalho)
- `community_utils.py` (2 KB) — (sem cabeçalho)
- `divisive.py` (6 KB) — (sem cabeçalho)
- `kclique.py` (2 KB) — (sem cabeçalho)
- `label_propagation.py` (12 KB) — (sem cabeçalho)
- `leiden.py` (31 KB) — (sem cabeçalho)
- `local.py` (7 KB) — (sem cabeçalho)
- `louvain.py` (15 KB) — (sem cabeçalho)
- `lukes.py` (8 KB) — (sem cabeçalho)
- `modularity_max.py` (18 KB) — (sem cabeçalho)
- `quality.py` (24 KB) — tipos: NotAPartition

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/community/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_asyn_fluid.py` (4 KB) — (sem cabeçalho)
- `test_bipartitions.py` (5 KB) — (sem cabeçalho)
- `test_centrality.py` (3 KB) — tipos: TestGirvanNewman
- `test_divisive.py` (3 KB) — (sem cabeçalho)
- `test_kclique.py` (2 KB) — tipos: TestZacharyKarateClub
- `test_label_propagation.py` (8 KB) — tipos: TestAsynLpaCommunities, TestFastLabelPropagationCommunities
- `test_leiden.py` (16 KB) — (sem cabeçalho)
- `test_local.py` (2 KB) — (sem cabeçalho)
- `test_louvain.py` (9 KB) — (sem cabeçalho)
- `test_lukes.py` (4 KB) — (sem cabeçalho)
- `test_modularity_max.py` (10 KB) — (sem cabeçalho)
- `test_quality.py` (18 KB) — tipos: TestPerformance, TestCoverage, TestOverlappingModularity
- `test_utils.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/components/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `attracting.py` (3 KB) — (sem cabeçalho)
- `biconnected.py` (12 KB) — (sem cabeçalho)
- `connected.py` (8 KB) — (sem cabeçalho)
- `semiconnected.py` (2 KB) — (sem cabeçalho)
- `strongly_connected.py` (11 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/components/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_attracting.py` (2 KB) — tipos: TestAttractingComponents
- `test_biconnected.py` (6 KB) — (sem cabeçalho)
- `test_connected.py` (5 KB) — tipos: TestConnected
- `test_semiconnected.py` (2 KB) — tipos: TestIsSemiconnected
- `test_strongly_connected.py` (6 KB) — tipos: TestStronglyConnected
- `test_weakly_connected.py` (3 KB) — tipos: TestWeaklyConnected

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/components/`
- `weakly_connected.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/connectivity/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `connectivity.py` (30 KB) — (sem cabeçalho)
- `cuts.py` (25 KB) — (sem cabeçalho)
- `disjoint_paths.py` (14 KB) — (sem cabeçalho)
- `edge_augmentation.py` (43 KB) — (sem cabeçalho)
- `edge_kcomponents.py` (20 KB) — tipos: EdgeComponentAuxGraph
- `kcomponents.py` (11 KB) — (sem cabeçalho)
- `kcutsets.py` (9 KB) — (sem cabeçalho)
- `stoerwagner.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/connectivity/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_connectivity.py` (18 KB) — tipos: TestAllPairsNodeConnectivity
- `test_cuts.py` (10 KB) — (sem cabeçalho)
- `test_disjoint_paths.py` (8 KB) — (sem cabeçalho)
- `test_edge_augmentation.py` (15 KB) — (sem cabeçalho)
- `test_edge_kcomponents.py` (16 KB) — (sem cabeçalho)
- `test_kcomponents.py` (14 KB) — (sem cabeçalho)
- `test_kcutsets.py` (9 KB) — (sem cabeçalho)
- `test_stoer_wagner.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/connectivity/`
- `utils.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/`
- `core.py` (17 KB) — (sem cabeçalho)
- `covering.py` (5 KB) — (sem cabeçalho)
- `cuts.py` (10 KB) — (sem cabeçalho)
- `cycles.py` (42 KB) — tipos: _NeighborhoodCache
- `d_separation.py` (25 KB) — (sem cabeçalho)
- `dag.py` (46 KB) — (sem cabeçalho)
- `distance_measures.py` (37 KB) — (sem cabeçalho)
- `distance_regular.py` (8 KB) — (sem cabeçalho)
- `dominance.py` (4 KB) — (sem cabeçalho)
- `dominating.py` (8 KB) — (sem cabeçalho)
- `efficiency_measures.py` (5 KB) — (sem cabeçalho)
- `euler.py` (14 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/flow/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `boykovkolmogorov.py` (13 KB) — (sem cabeçalho)
- `capacityscaling.py` (14 KB) — (sem cabeçalho)
- `dinitz_alg.py` (9 KB) — (sem cabeçalho)
- `edmondskarp.py` (9 KB) — (sem cabeçalho)
- `gomory_hu.py` (7 KB) — (sem cabeçalho)
- `maxflow.py` (26 KB) — (sem cabeçalho)
- `mincost.py` (13 KB) — (sem cabeçalho)
- `networksimplex.py` (25 KB) — tipos: _DataEssentialsAndFunctions
- `preflowpush.py` (16 KB) — (sem cabeçalho)
- `shortestaugmentingpath.py` (11 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/flow/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_gomory_hu.py` (4 KB) — tipos: TestGomoryHuTree
- `test_maxflow.py` (21 KB) — tipos: TestMaxflowMinCutCommon, TestMaxFlowMinCutInterface, TestCutoff
- `test_maxflow_large_graph.py` (5 KB) — tipos: TestMaxflowLargeGraph
- `test_mincost.py` (17 KB) — tipos: TestMinCostFlow
- `test_networksimplex.py` (14 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/flow/`
- `utils.py` (7 KB) — tipos: CurrentEdge, Level, GlobalRelabelThreshold

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/`
- `graph_hashing.py` (17 KB) — (sem cabeçalho)
- `graphical.py` (15 KB) — (sem cabeçalho)
- `hierarchy.py` (2 KB) — (sem cabeçalho)
- `hybrid.py` (6 KB) — (sem cabeçalho)
- `isolate.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/isomorphism/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `ismags.py` (70 KB) — tipos: EdgeLookup, ISMAGS
- `isomorph.py` (8 KB) — (sem cabeçalho)
- `isomorphvf2.py` (46 KB) — tipos: GraphMatcher, DiGraphMatcher, GMState, DiGMState
- `matchhelpers.py` (12 KB) — (sem cabeçalho)
- `temporalisomorphvf2.py` (11 KB) — tipos: TimeRespectingGraphMatcher, TimeRespectingDiGraphMatcher

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/isomorphism/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_common.py` (37 KB) — (sem cabeçalho)
- `test_ismags.py` (32 KB) — tipos: TestSelfIsomorphism, TestSubgraphIsomorphism, TestWikipediaExample, TestLargestCommonSubgraph
- `test_isomorphism.py` (4 KB) — tipos: TestIsomorph
- `test_isomorphvf2.py` (16 KB) — tipos: TestWikipediaExample, TestVF2GraphDB, TestAtlas
- `test_match_helpers.py` (5 KB) — (sem cabeçalho)
- `test_temporalisomorphvf2.py` (7 KB) — tipos: TestTimeRespectingGraphMatcher, TestDiTimeRespectingGraphMatcher
- `test_tree_isomorphism.py` (6 KB) — (sem cabeçalho)
- `test_vf2pp.py` (51 KB) — tipos: TestPreCheck, TestAllGraphTypesEdgeCases, TestGraphISOVF2pp, TestMultiGraphISOVF2pp
- `test_vf2pp_helpers.py` (43 KB) — tipos: TestNodeOrdering, TestCandidateSelection, TestISOFeasibility, TestTinoutUpdating
- `test_vf2userfunc.py` (6 KB) — tipos: TestMatch_Graph, TestMatch_DiGraph, TestMatch_MultiGraph, TestMatch_MultiDiGraph

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/isomorphism/`
- `tree_isomorphism.py` (9 KB) — (sem cabeçalho)
- `vf2pp.py` (38 KB) — (sem cabeçalho)
- `vf2userfunc.py` (7 KB) — tipos: GraphMatcher, DiGraphMatcher, MultiGraphMatcher, MultiDiGraphMatcher

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/link_analysis/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `hits_alg.py` (9 KB) — (sem cabeçalho)
- `pagerank_alg.py` (17 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/link_analysis/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_hits.py` (3 KB) — tipos: TestHITS
- `test_pagerank.py` (7 KB) — tipos: TestPageRank, TestPageRankScipy

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/`
- `link_prediction.py` (22 KB) — (sem cabeçalho)
- `lowest_common_ancestors.py` (9 KB) — (sem cabeçalho)
- `matching.py` (43 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/minors/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `contraction.py` (27 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/minors/tests/`
- `test_contraction.py` (17 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/`
- `mis.py` (4 KB) — (sem cabeçalho)
- `moral.py` (1 KB) — (sem cabeçalho)
- `node_classification.py` (6 KB) — (sem cabeçalho)
- `non_randomness.py` (6 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/operators/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `all.py` (9 KB) — (sem cabeçalho)
- `binary.py` (13 KB) — (sem cabeçalho)
- `product.py` (19 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/operators/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_all.py` (8 KB) — (sem cabeçalho)
- `test_binary.py` (12 KB) — (sem cabeçalho)
- `test_product.py` (15 KB) — (sem cabeçalho)
- `test_unary.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/operators/`
- `unary.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/`
- `perfect_graph.py` (3 KB) — (sem cabeçalho)
- `planar_drawing.py` (16 KB) — (sem cabeçalho)
- `planarity.py` (50 KB) — tipos: Interval, ConflictPair, LRPlanarity, PlanarEmbedding
- `polynomials.py` (11 KB) — (sem cabeçalho)
- `reciprocity.py` (3 KB) — (sem cabeçalho)
- `regular.py` (5 KB) — (sem cabeçalho)
- `richclub.py` (6 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/shortest_paths/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `astar.py` (9 KB) — (sem cabeçalho)
- `dense.py` (16 KB) — (sem cabeçalho)
- `generic.py` (25 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/shortest_paths/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_astar.py` (9 KB) — tipos: TestAStar
- `test_dense.py` (10 KB) — tipos: TestFloyd
- `test_dense_numpy.py` (4 KB) — (sem cabeçalho)
- `test_generic.py` (20 KB) — tipos: TestGenericPath, TestAverageShortestPathLength, TestAverageShortestPathLengthNumpy
- `test_unweighted.py` (6 KB) — tipos: TestUnweightedPath
- `test_weighted.py` (35 KB) — tipos: WeightedTestBase, TestWeightedPath, TestDijkstraPathLength, TestMultiSourceDijkstra

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/shortest_paths/`
- `unweighted.py` (17 KB) — (sem cabeçalho)
- `weighted.py` (82 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/`
- `similarity.py` (71 KB) — (sem cabeçalho)
- `simple_paths.py` (30 KB) — tipos: PathBuffer
- `smallworld.py` (13 KB) — (sem cabeçalho)
- `smetric.py` (1 KB) — (sem cabeçalho)
- `sparsifiers.py` (10 KB) — (sem cabeçalho)
- `structuralholes.py` (12 KB) — (sem cabeçalho)
- `summarization.py` (23 KB) — (sem cabeçalho)
- `swap.py` (14 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_asteroidal.py` (0 KB) — (sem cabeçalho)
- `test_boundary.py` (6 KB) — tipos: TestNodeBoundary, TestEdgeBoundary
- `test_bridges.py` (4 KB) — tipos: TestBridges, TestHasBridges, TestLocalBridges
- `test_broadcasting.py` (3 KB) — (sem cabeçalho)
- `test_chains.py` (4 KB) — tipos: TestChainDecomposition
- `test_chordal.py` (6 KB) — tipos: TestMCS
- `test_clique.py` (7 KB) — (sem cabeçalho)
- `test_cluster.py` (19 KB) — tipos: TestTriangles, TestDirectedClustering, TestDirectedWeightedClustering, TestWeightedClustering
- `test_communicability.py` (2 KB) — (sem cabeçalho)
- `test_core.py` (9 KB) — tipos: TestCore
- `test_covering.py` (3 KB) — tipos: TestMinEdgeCover, TestIsEdgeCover
- `test_cuts.py` (5 KB) — tipos: TestCutSize, TestVolume, TestNormalizedCutSize, TestConductance
- `test_cycles.py` (34 KB) — tipos: TestCycles, TestCycleEnumeration, TestFindCycle, TestMinimumCycleBasis
- `test_d_separation.py` (10 KB) — (sem cabeçalho)
- `test_dag.py` (30 KB) — tipos: TestDagLongestPath, TestDagLongestPathLength, TestDAG, TestDagToBranching
- `test_distance_measures.py` (28 KB) — tipos: TestDistance, TestWeightedDistance, TestResistanceDistance, TestEffectiveGraphResistance
- `test_distance_regular.py` (3 KB) — tipos: TestDistanceRegular, TestStronglyRegular
- `test_dominance.py` (10 KB) — tipos: TestImmediateDominators, TestDominanceFrontiers
- `test_dominating.py` (3 KB) — (sem cabeçalho)
- `test_efficiency.py` (2 KB) — tipos: TestEfficiency
- `test_euler.py` (11 KB) — tipos: TestIsEulerian, TestEulerianCircuit, TestIsSemiEulerian, TestHasEulerianPath
- `test_graph_hashing.py` (31 KB) — (sem cabeçalho)
- `test_graphical.py` (5 KB) — tipos: TestAtlas
- `test_hierarchy.py` (1 KB) — (sem cabeçalho)
- `test_hybrid.py` (1 KB) — (sem cabeçalho)
- `test_isolate.py` (1 KB) — (sem cabeçalho)
- `test_link_prediction.py` (20 KB) — tipos: TestResourceAllocationIndex, TestJaccardCoefficient, TestAdamicAdarIndex, TestCommonNeighborCentrality
- `test_lowest_common_ancestors.py` (14 KB) — tipos: TestTreeLCA, TestMultiTreeLCA, TestDAGLCA, TestMultiDiGraph_DAGLCA
- `test_matching.py` (18 KB) — tipos: TestMaxWeightMatching, TestIsMatching, TestIsMaximalMatching, TestIsPerfectMatching
- `test_max_weight_clique.py` (7 KB) — tipos: TestMaximumWeightClique
- `test_mis.py` (2 KB) — (sem cabeçalho)
- `test_moral.py` (0 KB) — (sem cabeçalho)
- `test_node_classification.py` (5 KB) — tipos: TestHarmonicFunction, TestLocalAndGlobalConsistency
- `test_non_randomness.py` (2 KB) — (sem cabeçalho)
- `test_perfect_graph.py` (1 KB) — (sem cabeçalho)
- `test_planar_drawing.py` (9 KB) — tipos: Vector
- `test_planarity.py` (19 KB) — tipos: TestLRPlanarity, TestPlanarEmbeddingClass
- `test_polynomials.py` (2 KB) — (sem cabeçalho)
- `test_reciprocity.py` (1 KB) — tipos: TestReciprocity
- `test_regular.py` (3 KB) — tipos: TestKFactor, TestIsRegular, TestIsKRegular
- `test_richclub.py` (4 KB) — (sem cabeçalho)
- `test_similarity.py` (40 KB) — tipos: TestSimilarity
- `test_simple_paths.py` (25 KB) — tipos: TestIsSimplePath
- `test_smallworld.py` (2 KB) — (sem cabeçalho)
- `test_smetric.py` (0 KB) — (sem cabeçalho)
- `test_sparsifiers.py` (4 KB) — (sem cabeçalho)
- `test_structuralholes.py` (7 KB) — tipos: TestStructuralHolesNoScipy, TestStructuralHoles
- `test_summarization.py` (21 KB) — tipos: TestDirectedDedensification, TestUnDirectedDedensification, AbstractSNAP, TestSNAPNoEdgeTypes
- `test_swap.py` (6 KB) — (sem cabeçalho)
- `test_threshold.py` (9 KB) — tipos: TestGeneratorThreshold
- `test_time_dependent.py` (13 KB) — tipos: TestCdIndex
- `test_tournament.py` (4 KB) — (sem cabeçalho)
- `test_triads.py` (9 KB) — (sem cabeçalho)
- `test_vitality.py` (1 KB) — tipos: TestClosenessVitality
- `test_voronoi.py` (3 KB) — tipos: TestVoronoiCells
- `test_walks.py` (5 KB) — tipos: TestNumberOfWalks
- `test_wiener.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/`
- `threshold.py` (30 KB) — (sem cabeçalho)
- `time_dependent.py` (6 KB) — (sem cabeçalho)
- `tournament.py` (11 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/traversal/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `beamsearch.py` (3 KB) — (sem cabeçalho)
- `breadth_first_search.py` (19 KB) — (sem cabeçalho)
- `depth_first_search.py` (16 KB) — (sem cabeçalho)
- `edgebfs.py` (6 KB) — (sem cabeçalho)
- `edgedfs.py` (6 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/traversal/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_beamsearch.py` (1 KB) — (sem cabeçalho)
- `test_bfs.py` (7 KB) — tipos: TestBFS, TestBreadthLimitedSearch
- `test_dfs.py` (10 KB) — tipos: TestDFS, TestDepthLimitedSearch
- `test_edgebfs.py` (5 KB) — tipos: TestEdgeBFS
- `test_edgedfs.py` (5 KB) — tipos: TestEdgeDFS

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/tree/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `branchings.py` (33 KB) — tipos: ArborescenceIterator
- `coding.py` (13 KB) — tipos: NotATree
- `decomposition.py` (3 KB) — (sem cabeçalho)
- `distance_measures.py` (7 KB) — (sem cabeçalho)
- `mst.py` (46 KB) — tipos: EdgePartition, SpanningTreeIterator
- `operations.py` (4 KB) — (sem cabeçalho)
- `recognition.py` (7 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/tree/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_branchings.py` (17 KB) — (sem cabeçalho)
- `test_coding.py` (4 KB) — tipos: TestPruferSequence, TestNestedTuple
- `test_decomposition.py` (2 KB) — (sem cabeçalho)
- `test_distance_measures.py` (3 KB) — tipos: TestCenter, TestDistance
- `test_mst.py` (32 KB) — tipos: MinimumSpanningTreeTestBase, TestBoruvka, MultigraphMSTTestBase, TestKruskal
- `test_operations.py` (2 KB) — (sem cabeçalho)
- `test_recognition.py` (4 KB) — tipos: TestTreeRecognition, TestDirectedTreeRecognition

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/algorithms/`
- `triads.py` (14 KB) — (sem cabeçalho)
- `vitality.py` (2 KB) — (sem cabeçalho)
- `voronoi.py` (3 KB) — (sem cabeçalho)
- `walks.py` (7 KB) — (sem cabeçalho)
- `wiener.py` (9 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/classes/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `coreviews.py` (13 KB) — tipos: AtlasView, AdjacencyView, MultiAdjacencyView, UnionAtlas
- `digraph.py` (48 KB) — tipos: _CachedPropertyResetterAdjAndSucc, _CachedPropertyResetterPred, DiGraph
- `filters.py` (3 KB) — tipos: show_nodes
- `function.py` (44 KB) — (sem cabeçalho)
- `graph.py` (69 KB) — tipos: _CachedPropertyResetterAdj, _CachedPropertyResetterNode, Graph
- `graphviews.py` (8 KB) — (sem cabeçalho)
- `multidigraph.py` (36 KB) — tipos: MultiDiGraph
- `multigraph.py` (47 KB) — tipos: MultiGraph
- `reportviews.py` (52 KB) — tipos: NodeView, NodeDataView, DiDegreeView, DegreeView

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/classes/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `dispatch_interface.py` (7 KB) — tipos: LoopbackGraph, LoopbackDiGraph, LoopbackMultiGraph, LoopbackMultiDiGraph
- `historical_tests.py` (16 KB) — tipos: HistoricalTests
- `test_coreviews.py` (12 KB) — tipos: TestAtlasView, TestAdjacencyView, TestMultiAdjacencyView, TestUnionAtlas
- `test_digraph.py` (12 KB) — tipos: BaseDiGraphTester, BaseAttrDiGraphTester, TestDiGraph, TestEdgeSubgraph
- `test_digraph_historical.py` (4 KB) — tipos: TestDiGraphHistorical
- `test_filters.py` (6 KB) — tipos: TestFilterFactory
- `test_function.py` (35 KB) — tipos: TestFunction, TestCommonNeighbors
- `test_graph.py` (34 KB) — tipos: BaseGraphTester, BaseAttrGraphTester, TestGraph, TestEdgeSubgraph
- `test_graph_historical.py` (0 KB) — tipos: TestGraphHistorical
- `test_graphviews.py` (11 KB) — tipos: TestReverseView, TestMultiReverseView, TestToDirected, TestToUndirected
- `test_multidigraph.py` (16 KB) — tipos: BaseMultiDiGraphTester, TestMultiDiGraph, TestEdgeSubgraph, CustomDictClass
- `test_multigraph.py` (18 KB) — tipos: BaseMultiGraphTester, TestMultiGraph, TestEdgeSubgraph, CustomDictClass
- `test_reportviews.py` (41 KB) — tipos: TestNodeView, TestNodeDataView, TestNodeViewSetOps, TestNodeDataViewSetOps
- `test_special.py` (4 KB) — tipos: TestSpecialGraph, TestThinGraph, TestSpecialDiGraph, TestThinDiGraph
- `test_subgraphviews.py` (13 KB) — tipos: TestSubGraphView, TestSubDiGraphView, TestMultiGraphView, TestMultiDiGraphView

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/`
- `conftest.py` (9 KB) — (sem cabeçalho)
- `convert.py` (16 KB) — (sem cabeçalho)
- `convert_matrix.py` (46 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/drawing/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `layout.py` (65 KB) — (sem cabeçalho)
- `nx_agraph.py` (14 KB) — (sem cabeçalho)
- `nx_latex.py` (27 KB) — (sem cabeçalho)
- `nx_pydot.py` (10 KB) — (sem cabeçalho)
- `nx_pylab.py` (102 KB) — tipos: CurvedArrowTextBase, FancyArrowFactory

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/drawing/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_agraph.py` (9 KB) — tipos: TestAGraph
- `test_image_comparison_pylab_mpl.py` (6 KB) — (sem cabeçalho)
- `test_latex.py` (8 KB) — (sem cabeçalho)
- `test_layout.py` (25 KB) — tipos: TestLayout
- `test_pydot.py` (5 KB) — tipos: TestPydot
- `test_pylab.py` (54 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/`
- `exception.py` (4 KB) — tipos: NetworkXException, NetworkXError, NetworkXPointlessConcept, NetworkXAlgorithmError

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/generators/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `atlas.py` (7 KB) — (sem cabeçalho)
- `classic.py` (32 KB) — (sem cabeçalho)
- `cographs.py` (2 KB) — (sem cabeçalho)
- `community.py` (34 KB) — (sem cabeçalho)
- `degree_seq.py` (30 KB) — tipos: DegreeSequenceRandomGraph
- `directed.py` (18 KB) — (sem cabeçalho)
- `duplication.py` (6 KB) — (sem cabeçalho)
- `ego.py` (2 KB) — (sem cabeçalho)
- `expanders.py` (15 KB) — (sem cabeçalho)
- `geometric.py` (39 KB) — (sem cabeçalho)
- `harary_graph.py` (5 KB) — (sem cabeçalho)
- `internet_as_graphs.py` (14 KB) — tipos: AS_graph_generator
- `intersection.py` (4 KB) — (sem cabeçalho)
- `interval_graph.py` (2 KB) — (sem cabeçalho)
- `joint_degree_seq.py` (24 KB) — (sem cabeçalho)
- `lattice.py` (14 KB) — (sem cabeçalho)
- `line.py` (17 KB) — (sem cabeçalho)
- `mycielski.py` (3 KB) — (sem cabeçalho)
- `nonisomorphic_trees.py` (6 KB) — (sem cabeçalho)
- `random_clustered.py` (4 KB) — (sem cabeçalho)
- `random_graphs.py` (54 KB) — (sem cabeçalho)
- `small.py` (32 KB) — (sem cabeçalho)
- `social.py` (23 KB) — (sem cabeçalho)
- `spectral_graph_forge.py` (4 KB) — (sem cabeçalho)
- `stochastic.py` (2 KB) — (sem cabeçalho)
- `sudoku.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/generators/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_atlas.py` (2 KB) — tipos: TestAtlasGraph, TestAtlasGraphG
- `test_classic.py` (24 KB) — tipos: TestGeneratorClassic
- `test_cographs.py` (1 KB) — (sem cabeçalho)
- `test_community.py` (12 KB) — (sem cabeçalho)
- `test_degree_seq.py` (7 KB) — tipos: TestConfigurationModel
- `test_directed.py` (6 KB) — tipos: TestGeneratorsDirected, TestRandomKOutGraph, TestUniformRandomKOutGraph
- `test_duplication.py` (3 KB) — tipos: TestDuplicationDivergenceGraph, TestPartialDuplicationGraph
- `test_ego.py` (1 KB) — tipos: TestGeneratorEgo
- `test_expanders.py` (6 KB) — (sem cabeçalho)
- `test_geometric.py` (18 KB) — tipos: TestRandomGeometricGraph, TestSoftRandomGeometricGraph, TestGeographicalThresholdGraph, TestWaxmanGraph
- `test_harary_graph.py` (5 KB) — tipos: TestHararyGraph
- `test_internet_as_graphs.py` (8 KB) — tipos: TestInternetASTopology
- `test_intersection.py` (1 KB) — tipos: TestIntersectionGraph
- `test_interval_graph.py` (4 KB) — tipos: TestIntervalGraph
- `test_joint_degree_seq.py` (4 KB) — (sem cabeçalho)
- `test_lattice.py` (10 KB) — tipos: TestGrid2DGraph, TestGridGraph, TestHypercubeGraph, TestTriangularLatticeGraph
- `test_line.py` (10 KB) — tipos: TestGeneratorLine, TestGeneratorInverseLine, TestGeneratorPrivateFunctions
- `test_mycielski.py` (1 KB) — tipos: TestMycielski
- `test_nonisomorphic_trees.py` (3 KB) — tipos: TestGeneratorNonIsomorphicTrees
- `test_random_clustered.py` (1 KB) — tipos: TestRandomClusteredGraph
- `test_random_graphs.py` (21 KB) — tipos: TestGeneratorsRandom
- `test_small.py` (8 KB) — tipos: TestGeneratorsSmall
- `test_spectral_graph_forge.py` (2 KB) — (sem cabeçalho)
- `test_stochastic.py` (2 KB) — tipos: TestStochasticGraph
- `test_sudoku.py` (2 KB) — (sem cabeçalho)
- `test_time_series.py` (2 KB) — (sem cabeçalho)
- `test_trees.py` (7 KB) — (sem cabeçalho)
- `test_triads.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/generators/`
- `time_series.py` (2 KB) — (sem cabeçalho)
- `trees.py` (36 KB) — (sem cabeçalho)
- `triads.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/`
- `lazy_imports.py` (6 KB) — tipos: DelayedImportErrorModule

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/linalg/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `algebraicconnectivity.py` (20 KB) — tipos: _PCGSolver, _LUSolver
- `attrmatrix.py` (16 KB) — (sem cabeçalho)
- `bethehessianmatrix.py` (2 KB) — (sem cabeçalho)
- `graphmatrix.py` (6 KB) — (sem cabeçalho)
- `laplacianmatrix.py` (21 KB) — (sem cabeçalho)
- `modularitymatrix.py` (5 KB) — (sem cabeçalho)
- `spectrum.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/linalg/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_algebraic_connectivity.py` (13 KB) — tipos: TestAlgebraicConnectivity, TestSpectralOrdering
- `test_attrmatrix.py` (3 KB) — (sem cabeçalho)
- `test_bethehessian.py` (1 KB) — tipos: TestBetheHessian
- `test_graphmatrix.py` (9 KB) — tipos: TestGraphMatrix
- `test_laplacian.py` (19 KB) — tipos: TestLaplacian, TestMagneticLaplacian
- `test_modularity.py` (3 KB) — tipos: TestModularity
- `test_spectrum.py` (4 KB) — tipos: TestSpectrum

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/readwrite/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `adjlist.py` (10 KB) — (sem cabeçalho)
- `edgelist.py` (17 KB) — (sem cabeçalho)
- `gexf.py` (44 KB) — tipos: GEXF, GEXFWriter, GEXFReader
- `gml.py` (31 KB) — tipos: Pattern, Token
- `graph6.py` (11 KB) — (sem cabeçalho)
- `graphml.py` (40 KB) — tipos: GraphML, GraphMLWriter, IncrementalElement, GraphMLWriterLxml

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/readwrite/json_graph/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `adjacency.py` (5 KB) — (sem cabeçalho)
- `cytoscape.py` (6 KB) — (sem cabeçalho)
- `node_link.py` (8 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/readwrite/json_graph/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_adjacency.py` (2 KB) — tipos: TestAdjacency
- `test_cytoscape.py` (2 KB) — (sem cabeçalho)
- `test_node_link.py` (3 KB) — tipos: TestNodeLink
- `test_tree.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/readwrite/json_graph/`
- `tree.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/readwrite/`
- `leda.py` (3 KB) — (sem cabeçalho)
- `multiline_adjlist.py` (12 KB) — (sem cabeçalho)
- `p2g.py` (3 KB) — (sem cabeçalho)
- `pajek.py` (9 KB) — (sem cabeçalho)
- `sparse6.py` (10 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/readwrite/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_adjlist.py` (12 KB) — tipos: TestGenerateAdjlist, TestAdjlist, TestMultilineAdjlist
- `test_edgelist.py` (10 KB) — tipos: TestEdgelist
- `test_gexf.py` (25 KB) — tipos: TestGEXF
- `test_gml.py` (21 KB) — tipos: TestGraph, TestPropertyLists
- `test_graph6.py` (7 KB) — tipos: TestGraph6Utils, TestFromGraph6Bytes, TestReadGraph6, TestWriteGraph6
- `test_graphml.py` (66 KB) — tipos: BaseGraphML, TestReadGraphML, TestWriteGraphML, TestXMLGraphML
- `test_leda.py` (1 KB) — tipos: TestLEDA
- `test_p2g.py` (2 KB) — tipos: TestP2G
- `test_pajek.py` (6 KB) — tipos: TestPajek
- `test_sparse6.py` (6 KB) — tipos: TestSparseGraph6, TestWriteSparse6
- `test_text.py` (54 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/readwrite/`
- `text.py` (28 KB) — tipos: BaseGlyphs, AsciiBaseGlyphs, AsciiDirectedGlyphs, AsciiUndirectedGlyphs

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/`
- `relabel.py` (10 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_all_random_functions.py` (8 KB) — (sem cabeçalho)
- `test_convert.py` (12 KB) — tipos: TestConvert
- `test_convert_numpy.py` (19 KB) — tipos: TestConvertNumpyArray
- `test_convert_pandas.py` (13 KB) — tipos: TestConvertPandas
- `test_convert_scipy.py` (10 KB) — tipos: TestConvertScipy
- `test_exceptions.py` (1 KB) — (sem cabeçalho)
- `test_import.py` (0 KB) — (sem cabeçalho)
- `test_lazy_imports.py` (3 KB) — (sem cabeçalho)
- `test_relabel.py` (15 KB) — tipos: TestRelabel
- `test_removed_functions_exception_messages.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/utils/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `backends.py` (95 KB) — tipos: _dispatchable, _LazyArgsRepr
- `configs.py` (15 KB) — tipos: Config, BackendPriorities, NetworkXConfig
- `decorators.py` (44 KB) — tipos: argmap
- `heaps.py` (10 KB) — tipos: MinHeap, PairingHeap, BinaryHeap
- `mapped_queue.py` (10 KB) — tipos: _HeapElement, MappedQueue
- `misc.py` (23 KB) — tipos: PythonRandomViaNumpyBits, PythonRandomInterface
- `random_sequence.py` (5 KB) — (sem cabeçalho)
- `rcm.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/utils/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test__init.py` (0 KB) — (sem cabeçalho)
- `test_backends.py` (8 KB) — (sem cabeçalho)
- `test_config.py` (9 KB) — tipos: ExampleConfig, EmptyConfig
- `test_decorators.py` (14 KB) — tipos: TestOpenFileDecorator, TestRandomState, TestArgmap
- `test_heaps.py` (4 KB) — tipos: X
- `test_mapped_queue.py` (7 KB) — tipos: TestMappedQueue, TestMappedDict
- `test_misc.py` (14 KB) — tipos: TestNumpyArray
- `test_random_sequence.py` (1 KB) — (sem cabeçalho)
- `test_rcm.py` (1 KB) — (sem cabeçalho)
- `test_unionfind.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/networkx/utils/`
- `union_find.py` (3 KB) — tipos: UnionFind

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/`
- `__config__.py` (6 KB) — tipos: DisplayModes
- `__init__.py` (26 KB) — (sem cabeçalho)
- `_array_api_info.py` (11 KB) — tipos: __array_namespace_info__
- `_configtool.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/_core/`
- `__init__.py` (7 KB) — (sem cabeçalho)
- `_add_newdocs.py` (217 KB) — (sem cabeçalho)
- `_add_newdocs_scalars.py` (13 KB) — (sem cabeçalho)
- `_asarray.py` (4 KB) — (sem cabeçalho)
- `_dtype.py` (11 KB) — (sem cabeçalho)
- `_dtype_ctypes.py` (4 KB) — (sem cabeçalho)
- `_exceptions.py` (5 KB) — tipos: UFuncTypeError, _UFuncNoLoopError, _UFuncBinaryResolutionError, _UFuncCastingError
- `_internal.py` (30 KB) — tipos: dummy_ctype, _missing_ctypes, _ctypes, _Stream
- `_methods.py` (9 KB) — (sem cabeçalho)
- `_string_helpers.py` (3 KB) — (sem cabeçalho)
- `_type_aliases.py` (4 KB) — (sem cabeçalho)
- `_ufunc_config.py` (16 KB) — tipos: _unspecified, errstate
- `arrayprint.py` (66 KB) — tipos: FloatingFormat, IntegerFormat, BoolFormat, ComplexFloatingFormat
- `cversions.py` (0 KB) — (sem cabeçalho)
- `defchararray.py` (39 KB) — tipos: chararray
- `einsumfunc.py` (58 KB) — (sem cabeçalho)
- `fromnumeric.py` (145 KB) — (sem cabeçalho)
- `function_base.py` (20 KB) — (sem cabeçalho)
- `getlimits.py` (15 KB) — tipos: finfo, iinfo
- `memmap.py` (13 KB) — tipos: memmap
- `multiarray.py` (57 KB) — (sem cabeçalho)
- `numeric.py` (81 KB) — (sem cabeçalho)
- `numerictypes.py` (15 KB) — tipos: _PreprocessDTypeError
- `overrides.py` (7 KB) — (sem cabeçalho)
- `printoptions.py` (1 KB) — (sem cabeçalho)
- `records.py` (37 KB) — tipos: format_parser, record, recarray
- `shape_base.py` (33 KB) — (sem cabeçalho)
- `strings.py` (51 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/_core/tests/`
- `_locales.py` (2 KB) — tipos: CommaDecimalPointLocale
- `_natype.py` (4 KB) — tipos: NAType

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/_core/tests/examples/cython/`
- `setup.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/_core/tests/examples/limited_api/`
- `setup.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/_core/tests/`
- `test__exceptions.py` (3 KB) — tipos: TestArrayMemoryError, TestUFuncNoLoopError, TestAxisError
- `test_abc.py` (2 KB) — tipos: TestABC
- `test_api.py` (25 KB) — (sem cabeçalho)
- `test_argparse.py` (3 KB) — (sem cabeçalho)
- `test_array_api_info.py` (3 KB) — (sem cabeçalho)
- `test_array_coercion.py` (36 KB) — tipos: TestStringDiscovery, TestScalarDiscovery, TestTimeScalars, TestNested
- `test_array_interface.py` (8 KB) — (sem cabeçalho)
- `test_arraymethod.py` (3 KB) — tipos: TestResolveDescriptors, TestSimpleStridedCall, TestClassGetItem
- `test_arrayobject.py` (7 KB) — tipos: MyArr, MyArrNoWrap
- `test_arrayprint.py` (52 KB) — tipos: TestArrayRepr, TestComplexArray, TestArray2String, TestPrintOptions
- `test_casting_floatingpoint_errors.py` (5 KB) — (sem cabeçalho)
- `test_casting_unittests.py` (41 KB) — tipos: Casting, TestChanges, TestCasting
- `test_conversion_utils.py` (7 KB) — tipos: StringConverterTestCase, TestByteorderConverter, TestSortkindConverter, TestSelectkindConverter
- `test_cpu_dispatcher.py` (2 KB) — (sem cabeçalho)
- `test_cpu_features.py` (19 KB) — tipos: AbstractTest, TestEnvPrivation, Test_X86_Features, Test_POWER_Features
- `test_custom_dtypes.py` (20 KB) — tipos: TestSFloat
- `test_cython.py` (12 KB) — tipos: TestDatetimeStrings
- `test_datetime.py` (143 KB) — tipos: TestDateTime, TestDateTimeData
- `test_defchararray.py` (31 KB) — tipos: TestBasic, TestVecString, TestWhitespace, TestChar
- `test_deprecations.py` (19 KB) — tipos: _DeprecationTestCase, _VisibleDeprecationTestCase, TestTestDeprecated, TestCtypesGetter
- `test_dlpack.py` (9 KB) — tipos: TestDLPack, TestRegisterDlpackDtype
- `test_dtype.py` (84 KB) — tipos: TestBuiltin, TestRecord, TestSubarray, TestStructuredDtypeSparseFields
- `test_einsum.py` (58 KB) — tipos: TestEinsum, TestEinsumPath
- `test_errstate.py` (5 KB) — tipos: TestErrstate
- `test_extint128.py` (6 KB) — (sem cabeçalho)
- `test_finfo.py` (3 KB) — tipos: MachArLike
- `test_function_base.py` (18 KB) — tipos: PhysicalQuantity, PhysicalQuantity2, TestLogspace, TestGeomspace
- `test_getlimits.py` (6 KB) — tipos: TestPythonFloat, TestHalf, TestSingle, TestDouble
- `test_half.py` (25 KB) — tipos: TestHalf
- `test_hashtable.py` (5 KB) — (sem cabeçalho)
- `test_indexerrors.py` (5 KB) — tipos: TestIndexErrors
- `test_indexing.py` (66 KB) — tipos: TestIndexing, TestFieldIndexing, TestBroadcastedAssignments, TestSubclasses
- `test_item_selection.py` (7 KB) — tipos: TestTake, TestPutMask, TestPut
- `test_limited_api.py` (10 KB) — (sem cabeçalho)
- `test_longdouble.py` (13 KB) — tipos: TestFileBased, TestCommaDecimalPointLocale
- `test_mem_overlap.py` (30 KB) — tipos: TestUFunc
- `test_mem_policy.py` (17 KB) — (sem cabeçalho)
- `test_memmap.py` (10 KB) — tipos: TestMemmap, TestPatternMatching
- `test_multiarray.py` (444 KB) — tipos: TestFlags, TestHash, TestAttributes, TestArrayConstruction
- `test_multiprocessing.py` (2 KB) — (sem cabeçalho)
- `test_multithreading.py` (24 KB) — (sem cabeçalho)
- `test_nditer.py` (140 KB) — tipos: TestIterNested
- `test_nep50_promotions.py` (10 KB) — (sem cabeçalho)
- `test_numeric.py` (160 KB) — tipos: TestResize, TestNonarrayArgs, TestIsscalar, TestBoolScalar
- `test_numerictypes.py` (24 KB) — tipos: CreateZeros, TestCreateZerosPlain, TestCreateZerosNested, CreateValues
- `test_overrides.py` (28 KB) — tipos: TestGetImplementingArgs, TestNDArrayArrayFunction, TestArrayFunctionDispatch, TestVerifyMatchingSignatures
- `test_print.py` (7 KB) — tipos: TestCommaDecimalPointLocale
- `test_protocols.py` (1 KB) — (sem cabeçalho)
- `test_records.py` (23 KB) — tipos: TestFromrecords, TestPathUsage, TestRecord, TestPatternMatching
- `test_regression.py` (96 KB) — tipos: TestRegression
- `test_scalar_ctors.py` (7 KB) — tipos: TestFromString, TestExtraArgs, TestFromInt, TestArrayFromScalar
- `test_scalar_methods.py` (14 KB) — tipos: TestAsIntegerRatio, TestIsInteger, TestClassGetItem, TestBitCount
- `test_scalarbuffer.py` (6 KB) — tipos: TestScalarPEP3118
- `test_scalarinherit.py` (3 KB) — tipos: A, B, C, D
- `test_scalarmath.py` (46 KB) — tipos: TestTypes, TestBaseMath, TestPower, TestModulus
- `test_scalarprint.py` (20 KB) — tipos: TestRealScalars
- `test_shape_base.py` (32 KB) — tipos: TestAtleast1d, TestAtleast2d, TestAtleast3d, TestHstack
- `test_simd.py` (49 KB) — tipos: _Test_Utility, _SIMD_BOOL, _SIMD_INT, _SIMD_FP32
- `test_simd_module.py` (4 KB) — tipos: Test_SIMD_MODULE
- `test_stringdtype.py` (100 KB) — tipos: TestStringLikeCasts, TestImplementation
- `test_strings.py` (60 KB) — tipos: TestMethods, TestMethodsWithUnicode, TestMixedTypeMethods, TestUnicodeOnlyMethodsRaiseWithBytes
- `test_ufunc.py` (143 KB) — tipos: TestUfuncKwargs, TestUfuncGenericLoops, TestUfunc, TestGUFuncProcessCoreDims
- `test_umath.py` (202 KB) — tipos: _FilterInvalids, TestConstants, TestOut, TestComparisons
- `test_umath_accuracy.py` (4 KB) — tipos: TestAccuracy
- `test_umath_complex.py` (24 KB) — tipos: TestCexp, TestClog, TestCsqrt, TestCpow
- `test_unicode.py` (13 KB) — tipos: CreateZeros, TestCreateZeros_1, TestCreateZeros_2, TestCreateZeros_1009

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/_core/`
- `umath.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/`
- `_distributor_init.py` (0 KB) — (sem cabeçalho)
- `_expired_attrs_2_0.py` (4 KB) — (sem cabeçalho)
- `_globals.py` (4 KB) — tipos: _NoValueType, _CopyMode, _SignatureDescriptor

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/_pyinstaller/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `hook-numpy.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/_pyinstaller/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `pyinstaller-smoke.py` (1 KB) — (sem cabeçalho)
- `test_pyinstaller.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/`
- `_pytesttester.py` (6 KB) — tipos: PytestTester

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/_typing/`
- `__init__.py` (5 KB) — (sem cabeçalho)
- `_add_docstring.py` (4 KB) — (sem cabeçalho)
- `_array_like.py` (3 KB) — tipos: _SupportsArray, _SupportsArrayFunc
- `_char_codes.py` (7 KB) — (sem cabeçalho)
- `_dtype_like.py` (4 KB) — tipos: _DTypeDict, _HasDType, _HasNumPyDType
- `_extended_precision.py` (0 KB) — (sem cabeçalho)
- `_nbit.py` (1 KB) — (sem cabeçalho)
- `_nbit_base.py` (3 KB) — tipos: NBitBase, _128Bit, _96Bit, _64Bit
- `_nested_sequence.py` (3 KB) — tipos: _NestedSequence
- `_scalars.py` (1 KB) — (sem cabeçalho)
- `_shape.py` (0 KB) — (sem cabeçalho)
- `_ufunc.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/_utils/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `_conversions.py` (0 KB) — (sem cabeçalho)
- `_inspect.py` (7 KB) — (sem cabeçalho)
- `_pep440.py` (14 KB) — tipos: Infinity, NegativeInfinity, InvalidVersion, _BaseVersion

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/char/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/`
- `conftest.py` (9 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/core/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_dtype.py` (0 KB) — (sem cabeçalho)
- `_dtype_ctypes.py` (0 KB) — (sem cabeçalho)
- `_internal.py` (1 KB) — (sem cabeçalho)
- `_multiarray_umath.py` (2 KB) — (sem cabeçalho)
- `_utils.py` (1 KB) — (sem cabeçalho)
- `arrayprint.py` (0 KB) — (sem cabeçalho)
- `defchararray.py` (0 KB) — (sem cabeçalho)
- `einsumfunc.py` (0 KB) — (sem cabeçalho)
- `fromnumeric.py` (0 KB) — (sem cabeçalho)
- `function_base.py` (0 KB) — (sem cabeçalho)
- `getlimits.py` (0 KB) — (sem cabeçalho)
- `multiarray.py` (1 KB) — (sem cabeçalho)
- `numeric.py` (0 KB) — (sem cabeçalho)
- `numerictypes.py` (0 KB) — (sem cabeçalho)
- `overrides.py` (0 KB) — (sem cabeçalho)
- `records.py` (0 KB) — (sem cabeçalho)
- `shape_base.py` (0 KB) — (sem cabeçalho)
- `umath.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/ctypeslib/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_ctypeslib.py` (19 KB) — tipos: _ndptr, _concrete_ndptr

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/doc/`
- `ufuncs.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/`
- `dtypes.py` (3 KB) — (sem cabeçalho)
- `exceptions.py` (8 KB) — tipos: ComplexWarning, ModuleDeprecationWarning, VisibleDeprecationWarning, RankWarning

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/f2py/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `__main__.py` (0 KB) — (sem cabeçalho)
- `__version__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/f2py/_backends/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_backend.py` (1 KB) — tipos: Backend
- `_meson.py` (9 KB) — tipos: MesonTemplate, MesonBackend

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/f2py/`
- `_isocbind.py` (2 KB) — (sem cabeçalho)
- `_src_pyf.py` (8 KB) — (sem cabeçalho)
- `auxfuncs.py` (27 KB) — tipos: F2PYError, throw_error
- `capi_maps.py` (30 KB) — (sem cabeçalho)
- `cb_rules.py` (25 KB) — (sem cabeçalho)
- `cfuncs.py` (54 KB) — (sem cabeçalho)
- `common_rules.py` (5 KB) — (sem cabeçalho)
- `crackfortran.py` (147 KB) — (sem cabeçalho)
- `diagnose.py` (1 KB) — (sem cabeçalho)
- `f2py2e.py` (28 KB) — tipos: CombineIncludePaths
- `f90mod_rules.py` (10 KB) — (sem cabeçalho)
- `func2subr.py` (10 KB) — (sem cabeçalho)
- `rules.py` (64 KB) — (sem cabeçalho)
- `symbolic.py` (54 KB) — tipos: Language, Op, RelOp, ArithOp

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/f2py/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_abstract_interface.py` (1 KB) — tipos: TestAbstractInterface
- `test_array_from_pyobj.py` (27 KB) — tipos: Intent, Type, Array, TestIntent
- `test_assumed_shape.py` (2 KB) — tipos: TestAssumedShapeSumExample, TestF2cmapOption
- `test_block_docstring.py` (0 KB) — tipos: TestBlockDocString
- `test_callback.py` (7 KB) — tipos: TestF77Callback, TestF77CallbackPythonTLS, TestF90Callback, TestGH18335
- `test_capi_maps.py` (0 KB) — (sem cabeçalho)
- `test_character.py` (22 KB) — tipos: TestCharacterString, TestCharacter, TestMiscCharacter, TestStringScalarArr
- `test_common.py` (1 KB) — tipos: TestCommonBlock, TestCommonWithUse
- `test_crackfortran.py` (17 KB) — tipos: TestNoSpace, TestPublicPrivate, TestModuleProcedure, TestExternal
- `test_data.py` (3 KB) — tipos: TestData, TestDataF77, TestDataMultiplierF77, TestDataWithCommentsF77
- `test_docs.py` (2 KB) — tipos: TestDocAdvanced
- `test_f2cmap.py` (0 KB) — tipos: TestF2Cmap
- `test_f2py2e.py` (29 KB) — (sem cabeçalho)
- `test_inplace.py` (2 KB) — tipos: TestInplace
- `test_isoc.py` (1 KB) — tipos: TestISOC
- `test_kind.py` (2 KB) — tipos: TestKind
- `test_mixed.py` (1 KB) — tipos: TestMixed
- `test_modules.py` (2 KB) — tipos: TestModuleFilterPublicEntities, TestModuleWithoutPublicEntities, TestModuleDocString, TestModuleAndSubroutine
- `test_parameter.py` (4 KB) — tipos: TestParameters
- `test_pyf_src.py` (1 KB) — (sem cabeçalho)
- `test_quoted_character.py` (1 KB) — tipos: TestQuotedCharacter
- `test_regression.py` (7 KB) — tipos: TestIntentInOut, TestDataOnlyMultiModule, TestModuleWithDerivedType, TestNegativeBounds
- `test_return_character.py` (2 KB) — tipos: TestReturnCharacter, TestFReturnCharacter
- `test_return_complex.py` (2 KB) — tipos: TestReturnComplex, TestFReturnComplex
- `test_return_integer.py` (2 KB) — tipos: TestReturnInteger, TestFReturnInteger
- `test_return_logical.py` (2 KB) — tipos: TestReturnLogical, TestFReturnLogical
- `test_return_real.py` (3 KB) — tipos: TestReturnReal, TestCReturnReal, function, TestFReturnReal
- `test_routines.py` (1 KB) — tipos: TestRenamedFunc, TestRenamedSubroutine
- `test_semicolon_split.py` (2 KB) — tipos: TestMultiline, TestCallstatement
- `test_size.py` (1 KB) — tipos: TestSizeSumExample
- `test_string.py` (3 KB) — tipos: TestString, TestDocStringArguments, TestFixedString
- `test_symbolic.py` (19 KB) — tipos: TestSymbolic
- `test_value_attrspec.py` (0 KB) — tipos: TestValueAttr
- `util.py` (12 KB) — tipos: CompilerChecker, SimplifiedMesonBackend, F2PyTest

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/f2py/`
- `use_rules.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/fft/`
- `__init__.py` (8 KB) — (sem cabeçalho)
- `_helper.py` (7 KB) — (sem cabeçalho)
- `_pocketfft.py` (63 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/fft/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_helper.py` (6 KB) — tipos: TestFFTShift, TestFFTFreq, TestRFFTFreq, TestIRFFTN
- `test_pocketfft.py` (25 KB) — tipos: TestFFTShift, TestFFT1D, TestFFTThreadSafe

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/lib/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `_array_utils_impl.py` (2 KB) — (sem cabeçalho)
- `_arraypad_impl.py` (34 KB) — (sem cabeçalho)
- `_arraysetops_impl.py` (38 KB) — tipos: UniqueAllResult, UniqueCountsResult, UniqueInverseResult
- `_arrayterator_impl.py` (7 KB) — tipos: Arrayterator
- `_datasource.py` (23 KB) — tipos: _FileOpeners, DataSource, Repository
- `_format_impl.py` (37 KB) — (sem cabeçalho)
- `_function_base_impl.py` (195 KB) — tipos: vectorize
- `_histograms_impl.py` (39 KB) — (sem cabeçalho)
- `_index_tricks_impl.py` (32 KB) — tipos: nd_grid, MGridClass, OGridClass, AxisConcatenator
- `_iotools.py` (31 KB) — tipos: LineSplitter, NameValidator, ConverterError, ConverterLockError
- `_nanfunctions_impl.py` (72 KB) — (sem cabeçalho)
- `_npyio_impl.py` (96 KB) — tipos: BagObj, NpzFile
- `_polynomial_impl.py` (45 KB) — tipos: poly1d
- `_scimath_impl.py` (16 KB) — (sem cabeçalho)
- `_shape_base_impl.py` (38 KB) — (sem cabeçalho)
- `_stride_tricks_impl.py` (22 KB) — tipos: DummyArray
- `_twodim_base_impl.py` (36 KB) — (sem cabeçalho)
- `_type_check_impl.py` (20 KB) — (sem cabeçalho)
- `_ufunclike_impl.py` (6 KB) — (sem cabeçalho)
- `_user_array_impl.py` (8 KB) — tipos: container
- `_utils_impl.py` (17 KB) — (sem cabeçalho)
- `_version.py` (5 KB) — tipos: NumpyVersion
- `array_utils.py` (0 KB) — (sem cabeçalho)
- `format.py` (0 KB) — (sem cabeçalho)
- `introspect.py` (3 KB) — (sem cabeçalho)
- `mixins.py` (7 KB) — tipos: NDArrayOperatorsMixin
- `npyio.py` (0 KB) — (sem cabeçalho)
- `recfunctions.py` (60 KB) — (sem cabeçalho)
- `scimath.py` (0 KB) — (sem cabeçalho)
- `stride_tricks.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/lib/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test__datasource.py` (11 KB) — tipos: TestDataSourceOpen, TestDataSourceExists, TestDataSourceAbspath, TestRepositoryAbspath
- `test__iotools.py` (14 KB) — tipos: TestLineSplitter, TestNameValidator, TestStringConverter, TestMiscFunctions
- `test__version.py` (2 KB) — (sem cabeçalho)
- `test_array_utils.py` (1 KB) — tipos: TestByteBounds
- `test_arraypad.py` (57 KB) — tipos: TestAsPairs, TestConditionalShortcuts, TestStatistic, TestConstant
- `test_arraysetops.py` (47 KB) — tipos: TestSetOps, TestUnique
- `test_arrayterator.py` (1 KB) — (sem cabeçalho)
- `test_format.py` (41 KB) — tipos: BytesIOSRandomSize
- `test_function_base.py` (181 KB) — tipos: TestRot90, TestFlip, TestAny, TestAll
- `test_histograms.py` (34 KB) — tipos: TestHistogram, TestHistogramOptimBinNums, TestHistogramdd
- `test_index_tricks.py` (25 KB) — tipos: TestRavelUnravelIndex, TestGrid, TestConcatenator, TestNdenumerate
- `test_io.py` (106 KB) — tipos: TextIO, RoundtripTest, TestSaveLoad, TestSavezLoad
- `test_loadtxt.py` (39 KB) — tipos: TestCReaderUnitTests
- `test_mixins.py` (7 KB) — tipos: ArrayLike, TestNDArrayOperatorsMixin
- `test_nanfunctions.py` (55 KB) — tipos: TestSignatureMatch, TestNanFunctions_MinMax, TestNanFunctions_ArgminArgmax, TestNanFunctions_NumberTypes
- `test_packbits.py` (17 KB) — tipos: TestCount
- `test_polynomial.py` (13 KB) — tipos: TestPolynomial
- `test_recfunctions.py` (44 KB) — tipos: TestRecFunctions, TestRecursiveFillFields, TestMergeArrays, TestAppendFields
- `test_regression.py` (8 KB) — tipos: TestRegression
- `test_shape_base.py` (28 KB) — tipos: TestTakeAlongAxis, TestPutAlongAxis, TestApplyAlongAxis, TestApplyOverAxes
- `test_stride_tricks.py` (30 KB) — tipos: TestSlidingWindowView, VerySimpleSubClass, SimpleSubClass
- `test_twodim_base.py` (19 KB) — tipos: TestEye, TestDiag, TestFliplr, TestFlipud
- `test_type_check.py` (15 KB) — tipos: TestCommonType, TestMintypecode, TestIsscalar, TestReal
- `test_ufunclike.py` (4 KB) — tipos: TestUfunclike, TestFixDeprecation
- `test_utils.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/lib/`
- `user_array.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/linalg/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `_linalg.py` (116 KB) — tipos: EigResult, EighResult, QRResult, SlogdetResult

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/linalg/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_deprecations.py` (1 KB) — (sem cabeçalho)
- `test_linalg.py` (89 KB) — tipos: LinalgCase, LinalgTestCase, LinalgSquareTestCase, LinalgNonsquareTestCase
- `test_regression.py` (7 KB) — tipos: TestRegression

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/ma/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `core.py` (295 KB) — tipos: MaskedArrayFutureWarning, MAError, MaskError, _DomainCheckInterval
- `extras.py` (68 KB) — tipos: MAxisConcatenator, mr_class
- `mrecords.py` (26 KB) — tipos: MaskedRecords

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/ma/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_arrayobject.py` (1 KB) — (sem cabeçalho)
- `test_core.py` (235 KB) — tipos: TestMaskedArray, TestMaskedArrayArithmetic, TestMaskedArrayAttributes, TestFillingValues
- `test_deprecations.py` (2 KB) — tipos: TestArgsort, TestMinimumMaximum, TestDtypeSet
- `test_extras.py` (75 KB) — tipos: TestGeneric, TestAverage, TestConcatenator, TestNotMasked
- `test_mrecords.py` (20 KB) — tipos: TestMRecords, TestView, TestMRecordsImport
- `test_old_ma.py` (33 KB) — tipos: TestMa, TestUfuncs, TestArrayMethods
- `test_regression.py` (3 KB) — tipos: TestRegression
- `test_subclassing.py` (17 KB) — tipos: SubArray, SubMaskedArray, MSubArray, CSAIterator

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/ma/`
- `testutils.py` (10 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/`
- `matlib.py` (11 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/matrixlib/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `defmatrix.py` (31 KB) — tipos: matrix

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/matrixlib/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_defmatrix.py` (16 KB) — tipos: TestCtor, TestProperties, TestCasting, TestAlgebra
- `test_interaction.py` (12 KB) — tipos: TestConcatenatorMatrix
- `test_masked_matrix.py` (9 KB) — tipos: MMatrix, TestMaskedMatrix, TestSubclassing, TestConcatenator
- `test_matrix_linalg.py` (2 KB) — tipos: MatrixTestCase, TestSolveMatrix, TestInvMatrix, TestEigvalsMatrix
- `test_multiarray.py` (1 KB) — tipos: TestView
- `test_numeric.py` (0 KB) — tipos: TestDot
- `test_regression.py` (1 KB) — tipos: TestRegression

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/polynomial/`
- `__init__.py` (7 KB) — (sem cabeçalho)
- `_polybase.py` (40 KB) — tipos: ABCPolyBase
- `chebyshev.py` (65 KB) — tipos: Chebyshev
- `hermite.py` (57 KB) — tipos: Hermite
- `hermite_e.py` (55 KB) — tipos: HermiteE
- `laguerre.py` (55 KB) — tipos: Laguerre
- `legendre.py` (53 KB) — tipos: Legendre
- `polynomial.py` (55 KB) — tipos: Polynomial
- `polyutils.py` (23 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/polynomial/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_chebyshev.py` (21 KB) — tipos: TestPrivate, TestConstants, TestArithmetic, TestEvaluation
- `test_classes.py` (19 KB) — tipos: TestInterpolate
- `test_hermite.py` (19 KB) — tipos: TestConstants, TestArithmetic, TestEvaluation, TestIntegral
- `test_hermite_e.py` (20 KB) — tipos: TestConstants, TestArithmetic, TestEvaluation, TestIntegral
- `test_laguerre.py` (18 KB) — tipos: TestConstants, TestArithmetic, TestEvaluation, TestIntegral
- `test_legendre.py` (19 KB) — tipos: TestConstants, TestArithmetic, TestEvaluation, TestIntegral
- `test_polynomial.py` (24 KB) — tipos: TestConstants, TestArithmetic, TestFraction, TestEvaluation
- `test_polyutils.py` (4 KB) — tipos: TestMisc, TestDomain
- `test_printing.py` (22 KB) — tipos: TestStrUnicodeSuperSubscripts, TestStrAscii, TestLinebreaking, TestFormat
- `test_symbol.py` (5 KB) — tipos: TestInit, TestUnaryOperators, TestBinaryOperatorsSameSymbol, TestBinaryOperatorsDifferentSymbol

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/random/`
- `__init__.py` (8 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/random/_examples/cffi/`
- `extending.py` (1 KB) — (sem cabeçalho)
- `parse.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/random/_examples/numba/`
- `extending.py` (2 KB) — (sem cabeçalho)
- `extending_distributions.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/random/`
- `_pickle.py` (3 KB) — (sem cabeçalho)
- `LICENSE.md` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/random/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/random/tests/data/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/random/tests/`
- `test_direct.py` (21 KB) — tipos: Base, TestPhilox, TestPCG64, TestPCG64DXSM
- `test_extending.py` (5 KB) — (sem cabeçalho)
- `test_generator_mt19937.py` (119 KB) — tipos: TestSeed, TestBinomial, TestMultinomial, TestMultivariateHypergeometric
- `test_generator_mt19937_regressions.py` (9 KB) — tipos: TestRegression
- `test_random.py` (71 KB) — tipos: TestSeed, TestBinomial, TestMultinomial, TestSetState
- `test_randomstate.py` (88 KB) — tipos: TestSeed, TestBinomial, TestMultinomial, TestSetState
- `test_randomstate_regression.py` (9 KB) — tipos: TestRegression
- `test_regression.py` (6 KB) — tipos: TestRegression
- `test_seed_sequence.py` (4 KB) — (sem cabeçalho)
- `test_smoke.py` (30 KB) — tipos: RNGData, RNG, TestMT19937, TestPhilox

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/rec/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/strings/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/testing/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/testing/_private/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `extbuild.py` (8 KB) — (sem cabeçalho)
- `utils.py` (102 KB) — tipos: KnownFailureException, _Dummy, IgnoreException, clear_and_catch_warnings

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/testing/`
- `overrides.py` (2 KB) — (sem cabeçalho)
- `print_coercion_tables.py` (6 KB) — tipos: GenericObject

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/testing/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_utils.py` (82 KB) — tipos: _GenericTest, TestArrayEqual, TestBuildErrorMessage, TestEqual

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test__all__.py` (0 KB) — (sem cabeçalho)
- `test_configtool.py` (2 KB) — tipos: TestNumpyConfig
- `test_ctypeslib.py` (14 KB) — tipos: TestLoadLibrary, TestNdpointer, TestNdpointerCFunc, TestAsArray
- `test_lazyloading.py` (1 KB) — (sem cabeçalho)
- `test_matlib.py` (2 KB) — (sem cabeçalho)
- `test_numpy_config.py` (1 KB) — tipos: TestNumPyConfigs
- `test_numpy_version.py` (2 KB) — (sem cabeçalho)
- `test_public_api.py` (25 KB) — (sem cabeçalho)
- `test_reloading.py` (3 KB) — (sem cabeçalho)
- `test_scripts.py` (1 KB) — (sem cabeçalho)
- `test_warnings.py` (3 KB) — tipos: ParseCall, FindFuncs

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/typing/`
- `__init__.py` (7 KB) — (sem cabeçalho)
- `mypy_plugin.py` (7 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/typing/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/typing/tests/data/pass/`
- `arithmetic.py` (8 KB) — tipos: Object
- `array_constructors.py` (3 KB) — tipos: Index, SubClass
- `array_like.py` (1 KB) — tipos: A
- `arrayprint.py` (1 KB) — (sem cabeçalho)
- `arrayterator.py` (0 KB) — (sem cabeçalho)
- `bitwise_ops.py` (1 KB) — (sem cabeçalho)
- `comparisons.py` (4 KB) — (sem cabeçalho)
- `dtype.py` (1 KB) — tipos: Test
- `einsumfunc.py` (1 KB) — (sem cabeçalho)
- `flatiter.py` (0 KB) — (sem cabeçalho)
- `fromnumeric.py` (4 KB) — (sem cabeçalho)
- `index_tricks.py` (1 KB) — (sem cabeçalho)
- `lib_user_array.py` (1 KB) — (sem cabeçalho)
- `lib_utils.py` (0 KB) — (sem cabeçalho)
- `lib_version.py` (0 KB) — (sem cabeçalho)
- `literal.py` (1 KB) — (sem cabeçalho)
- `ma.py` (4 KB) — (sem cabeçalho)
- `mod.py` (2 KB) — (sem cabeçalho)
- `modules.py` (1 KB) — (sem cabeçalho)
- `multiarray.py` (1 KB) — (sem cabeçalho)
- `ndarray_conversion.py` (1 KB) — (sem cabeçalho)
- `ndarray_misc.py` (4 KB) — tipos: SubClass, IntSubClass
- `ndarray_shape_manipulation.py` (1 KB) — (sem cabeçalho)
- `nditer.py` (0 KB) — (sem cabeçalho)
- `numeric.py` (2 KB) — tipos: SubClass
- `numerictypes.py` (0 KB) — (sem cabeçalho)
- `random.py` (62 KB) — (sem cabeçalho)
- `recfunctions.py` (5 KB) — (sem cabeçalho)
- `scalars.py` (4 KB) — tipos: D, C, B, A
- `shape.py` (0 KB) — tipos: XYGrid
- `simple.py` (3 KB) — (sem cabeçalho)
- `ufunc_config.py` (1 KB) — tipos: Write1, Write2, Write3
- `ufunclike.py` (1 KB) — tipos: Object
- `ufuncs.py` (0 KB) — (sem cabeçalho)
- `warnings_and_errors.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/typing/tests/`
- `test_isfile.py` (1 KB) — tipos: TestIsFile
- `test_runtime.py` (3 KB) — tipos: TypeTup, TestRuntimeProtocol
- `test_typing.py` (6 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy/`
- `version.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy-2.5.4.dist-info/licenses/numpy/_core/src/npysort/x86-simd-sort/`
- `LICENSE.md` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy-2.5.4.dist-info/licenses/numpy/fft/pocketfft/`
- `LICENSE.md` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy-2.5.4.dist-info/licenses/numpy/random/`
- `LICENSE.md` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy-2.5.4.dist-info/licenses/numpy/random/src/distributions/`
- `LICENSE.md` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy-2.5.4.dist-info/licenses/numpy/random/src/mt19937/`
- `LICENSE.md` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy-2.5.4.dist-info/licenses/numpy/random/src/pcg64/`
- `LICENSE.md` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy-2.5.4.dist-info/licenses/numpy/random/src/philox/`
- `LICENSE.md` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy-2.5.4.dist-info/licenses/numpy/random/src/sfc64/`
- `LICENSE.md` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/numpy-2.5.4.dist-info/licenses/numpy/random/src/splitmix64/`
- `LICENSE.md` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/opentelemetry/_logs/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/opentelemetry/_logs/_internal/`
- `__init__.py` (15 KB) — tipos: LogRecord, Logger, NoOpLogger, ProxyLogger

### `nuvem_mcp_hub/.venv/Lib/site-packages/opentelemetry/_logs/severity/`
- `__init__.py` (1 KB) — tipos: SeverityNumber

### `nuvem_mcp_hub/.venv/Lib/site-packages/opentelemetry/attributes/`
- `__init__.py` (9 KB) — tipos: BoundedAttributes

### `nuvem_mcp_hub/.venv/Lib/site-packages/opentelemetry/baggage/`
- `__init__.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/opentelemetry/baggage/propagation/`
- `__init__.py` (5 KB) — tipos: W3CBaggagePropagator

### `nuvem_mcp_hub/.venv/Lib/site-packages/opentelemetry/context/`
- `__init__.py` (5 KB) — (sem cabeçalho)
- `context.py` (2 KB) — tipos: Context, _RuntimeContext
- `contextvars_context.py` (1 KB) — tipos: ContextVarsRuntimeContext

### `nuvem_mcp_hub/.venv/Lib/site-packages/opentelemetry/environment_variables/`
- `__init__.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/opentelemetry/metrics/`
- `__init__.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/opentelemetry/metrics/_internal/`
- `__init__.py` (30 KB) — tipos: MeterProvider, NoOpMeterProvider, _ProxyMeterProvider, _InstrumentRegistrationStatus
- `instrument.py` (16 KB) — tipos: _MetricsHistogramAdvisory, CallbackOptions, Instrument, _ProxyInstrument
- `observation.py` (1 KB) — tipos: Observation

### `nuvem_mcp_hub/.venv/Lib/site-packages/opentelemetry/propagate/`
- `__init__.py` (6 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/opentelemetry/propagators/`
- `_envcarrier.py` (3 KB) — tipos: EnvironmentGetter, EnvironmentSetter
- `composite.py` (3 KB) — tipos: CompositePropagator, CompositeHTTPPropagator
- `textmap.py` (6 KB) — tipos: Getter, Setter, DefaultGetter, DefaultSetter

### `nuvem_mcp_hub/.venv/Lib/site-packages/opentelemetry/trace/`
- `__init__.py` (23 KB) — tipos: _LinkBase, Link, SpanKind, TracerProvider

### `nuvem_mcp_hub/.venv/Lib/site-packages/opentelemetry/trace/propagation/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `tracecontext.py` (4 KB) — tipos: TraceContextTextMapPropagator

### `nuvem_mcp_hub/.venv/Lib/site-packages/opentelemetry/trace/`
- `span.py` (20 KB) — tipos: Span, TraceFlags, TraceState, SpanContext
- `status.py` (2 KB) — tipos: StatusCode, Status

### `nuvem_mcp_hub/.venv/Lib/site-packages/opentelemetry/util/`
- `_decorator.py` (3 KB) — tipos: _AgnosticContextManager
- `_importlib_metadata.py` (2 KB) — (sem cabeçalho)
- `_once.py` (1 KB) — tipos: Once
- `_providers.py` (1 KB) — (sem cabeçalho)
- `re.py` (4 KB) — (sem cabeçalho)
- `types.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/opentelemetry/version/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/orjson/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/packaging/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_elffile.py` (3 KB) — tipos: to, ELFInvalid, EIClass, EIData
- `_manylinux.py` (10 KB) — tipos: _GLibCVersion
- `_musllinux.py` (3 KB) — tipos: _MuslVersion
- `_parser.py` (12 KB) — tipos: Node, Variable, Value, Op
- `_ranges.py` (30 KB) — tipos: BoundaryKind, BoundaryVersion, LowerBound, UpperBound
- `_structures.py` (1 KB) — tipos: InfinityType, NegativeInfinityType
- `_tokenizer.py` (5 KB) — tipos: Token, ParserSyntaxError, Tokenizer
- `dependency_groups.py` (11 KB) — tipos: DuplicateGroupNames, CyclicDependencyGroup, InvalidDependencyGroupObject, DependencyGroupInclude
- `direct_url.py` (11 KB) — tipos: _FromMappingProtocol, DirectUrlValidationError, _DirectUrlRequiredKeyError, VcsInfo
- `errors.py` (3 KB) — tipos: _ErrorCollector

### `nuvem_mcp_hub/.venv/Lib/site-packages/packaging/licenses/`
- `__init__.py` (8 KB) — tipos: InvalidLicenseExpression
- `_spdx.py` (50 KB) — tipos: SPDXLicense, SPDXException

### `nuvem_mcp_hub/.venv/Lib/site-packages/packaging/`
- `markers.py` (20 KB) — tipos: InvalidMarker, UndefinedComparison, UndefinedEnvironmentName, Environment
- `metadata.py` (41 KB) — tipos: InvalidMetadata, RawMetadata, RFC822Policy, RFC822Message
- `pylock.py` (34 KB) — tipos: _FromMappingProtocol, PylockValidationError, _PylockRequiredKeyError, PylockUnsupportedVersionError
- `ranges.py` (81 KB) — tipos: _SetOp, VersionRange
- `requirements.py` (7 KB) — tipos: InvalidRequirement, Requirement
- `specifiers.py` (52 KB) — tipos: InvalidSpecifier, BaseSpecifier, Specifier, SpecifierSet
- `tags.py` (37 KB) — tipos: UnsortedTagsError, InvalidTag, TooManyTagsError, Tag
- `utils.py` (12 KB) — tipos: InvalidName, InvalidWheelFilename, InvalidSdistFilename
- `version.py` (38 KB) — tipos: _VersionReplace, InvalidVersion, _BaseVersion, _Version

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/`
- `__init__.py` (6 KB) — (sem cabeçalho)
- `_entry_points_utils.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/_grad/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `grad.py` (27 KB) — tipos: grad, jacobian
- `jvp.py` (8 KB) — (sem cabeçalho)
- `value_and_grad.py` (10 KB) — tipos: value_and_grad
- `vjp.py` (7 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/`
- `_version.py` (1 KB) — (sem cabeçalho)
- `about.py` (4 KB) — (sem cabeçalho)
- `allocation.py` (15 KB) — tipos: AllocateState, Allocate, Deallocate, DynamicRegister
- `boolean_fn.py` (7 KB) — tipos: BooleanFn, And, Or, Xor

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/bose/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `bosonic.py` (22 KB) — tipos: BoseWord, BoseSentence
- `bosonic_mapping.py` (14 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/capture/`
- `__init__.py` (7 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/capture/autograph/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `ag_primitives.py` (22 KB) — tipos: Patcher, PRange, PEnumerate
- `transformer.py` (14 KB) — tipos: PennyLaneTransformer, DisableAutograph

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/capture/`
- `base_interpreter.py` (28 KB) — tipos: PlxprInterpreter, FlattenedInterpreter
- `capture_meta.py` (3 KB) — tipos: CaptureMeta, ABCCaptureMeta
- `custom_primitives.py` (3 KB) — tipos: PrimitiveType, QpPrimitive
- `dynamic_shapes.py` (12 KB) — (sem cabeçalho)
- `expand_transforms.py` (5 KB) — tipos: ExpandTransformsInterpreter
- `flatfn.py` (3 KB) — tipos: FlatFn
- `jax_patches.py` (12 KB) — (sem cabeçalho)
- `make_plxpr.py` (6 KB) — (sem cabeçalho)
- `patching.py` (4 KB) — tipos: Patcher
- `primitives.py` (3 KB) — (sem cabeçalho)
- `subroutine.py` (8 KB) — (sem cabeçalho)
- `switches.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/`
- `circuit_graph.py` (19 KB) — tipos: CircuitGraph

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/compiler/`
- `__init__.py` (8 KB) — (sem cabeçalho)
- `compiler.py` (8 KB) — tipos: AvailableCompilers
- `qjit_api.py` (12 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/concurrency/`
- `__init__.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/concurrency/executors/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `backends.py` (2 KB) — tipos: ExecBackends
- `base.py` (10 KB) — tipos: ExecBackendConfig, RemoteExec, IntExec, ExtExec

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/concurrency/executors/external/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `dask.py` (4 KB) — tipos: DaskExec
- `mpi.py` (8 KB) — tipos: MPIPoolExec, MPICommExec

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/concurrency/executors/native/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `api.py` (3 KB) — tipos: PyNativeExec
- `conc_futures.py` (4 KB) — tipos: ProcPoolExec, ThreadPoolExec
- `multiproc.py` (3 KB) — tipos: MPPoolExec
- `serial.py` (4 KB) — tipos: StdLibBackend, SerialExec

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/`
- `configuration.py` (4 KB) — tipos: Configuration

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/control_flow/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_loop_abstract_axes.py` (13 KB) — tipos: _CalculateLoopAbstractedAxes
- `for_loop.py` (21 KB) — tipos: ForLoopCallable
- `while_loop.py` (15 KB) — tipos: WhileLoopCallable

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/data/`
- `__init__.py` (8 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/data/attributes/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `array.py` (2 KB) — tipos: DatasetArray
- `dictionary.py` (3 KB) — tipos: DatasetDict
- `json.py` (1 KB) — tipos: DatasetJSON
- `list.py` (4 KB) — tipos: DatasetList
- `molecule.py` (2 KB) — tipos: DatasetMolecule
- `none.py` (1 KB) — tipos: DatasetNone

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/data/attributes/operator/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_wires.py` (2 KB) — tipos: UnserializableWireError
- `operator.py` (11 KB) — tipos: DatasetOperator

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/data/attributes/`
- `pytree.py` (2 KB) — tipos: DatasetPyTree
- `scalar.py` (1 KB) — tipos: DatasetScalar
- `serialization.py` (5 KB) — (sem cabeçalho)
- `sparse_array.py` (4 KB) — tipos: DatasetSparseArray
- `string.py` (1 KB) — tipos: DatasetString
- `tuple.py` (2 KB) — tipos: DatasetTuple

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/data/base/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_lazy_modules.py` (3 KB) — tipos: lazy_module
- `attribute.py` (18 KB) — tipos: AttributeInfo, DatasetAttribute
- `dataset.py` (16 KB) — tipos: Field, _InitArg, _DatasetTransform, Dataset
- `hdf5.py` (4 KB) — (sem cabeçalho)
- `mapper.py` (5 KB) — tipos: that, DatasetNotWriteableError, AttributeTypeMapper, MapperMixin
- `typing_util.py` (5 KB) — tipos: UnsetType

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/data/data_manager/`
- `__init__.py` (20 KB) — (sem cabeçalho)
- `foldermap.py` (7 KB) — tipos: DataPath, FolderMapView
- `graphql.py` (4 KB) — tipos: GraphQLError
- `params.py` (6 KB) — tipos: ParamArg, Description

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/data/data_manager/progress/`
- `__init__.py` (3 KB) — tipos: Task, Progress

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/data/data_manager/progress/_default/`
- `__init__.py` (6 KB) — tipos: Task, TerminalInfo, DefaultProgress
- `term.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/data/data_manager/progress/`
- `_rich.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/debugging/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `debugger.py` (14 KB) — tipos: PLDB
- `snapshot.py` (13 KB) — tipos: _SnapshotDebugger

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/decomposition/`
- `__init__.py` (8 KB) — (sem cabeçalho)
- `collect_resource_ops.py` (5 KB) — tipos: CollectResourceOps
- `decomposition_graph.py` (38 KB) — tipos: _OperatorNode, _DecompositionNode, DecompositionGraph, DecompGraphSolution
- `decomposition_rule.py` (42 KB) — tipos: WorkWireSpec, DecompositionRule, DecompCollection, _DecompInfo
- `gate_set.py` (5 KB) — tipos: GateSet
- `gate_sets.py` (4 KB) — (sem cabeçalho)
- `reconstruct.py` (5 KB) — (sem cabeçalho)
- `resources.py` (23 KB) — tipos: Resources, CompressedResourceOp
- `symbolic_decomposition.py` (19 KB) — (sem cabeçalho)
- `utils.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/devices/`
- `__init__.py` (6 KB) — (sem cabeçalho)
- `_legacy_device.py` (38 KB) — tipos: _LegacyMeta, Device
- `_qubit_device.py` (73 KB) — tipos: QubitDevice
- `_qutrit_device.py` (18 KB) — tipos: QutritDevice
- `capabilities.py` (19 KB) — tipos: ExecutionCondition, OperatorProperties, DeviceCapabilities
- `default_clifford.py` (46 KB) — tipos: DefaultClifford
- `default_gaussian.py` (28 KB) — tipos: DefaultGaussian
- `default_mixed.py` (13 KB) — tipos: DefaultMixed
- `default_qubit.py` (46 KB) — tipos: DefaultQubit
- `default_qutrit.py` (20 KB) — tipos: DefaultQutrit
- `default_qutrit_mixed.py` (17 KB) — tipos: DefaultQutritMixed
- `default_tensor.py` (42 KB) — tipos: DefaultTensor
- `device_api.py` (48 KB) — tipos: Device
- `device_constructor.py` (8 KB) — (sem cabeçalho)
- `execution_config.py` (11 KB) — tipos: FrozenMapping, MCM_METHOD, POSTSELECT_MODE, MCMConfig
- `legacy_facade.py` (19 KB) — tipos: LegacyDeviceFacade

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/devices/modifiers/`
- `__init__.py` (1 KB) — tipos: and
- `simulator_tracking.py` (11 KB) — (sem cabeçalho)
- `single_tape_support.py` (7 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/devices/`
- `null_qubit.py` (18 KB) — tipos: NullQubit
- `preprocess.py` (32 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/devices/qubit/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `adjoint_jacobian.py` (16 KB) — (sem cabeçalho)
- `apply_operation.py` (38 KB) — (sem cabeçalho)
- `dq_interpreter.py` (10 KB) — tipos: DefaultQubitInterpreter
- `initialize_state.py` (2 KB) — (sem cabeçalho)
- `jaxpr_adjoint.py` (6 KB) — (sem cabeçalho)
- `measure.py` (9 KB) — (sem cabeçalho)
- `sampling.py` (21 KB) — (sem cabeçalho)
- `simulate.py` (40 KB) — tipos: TreeTraversalStack, _FlexShots

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/devices/qubit_mixed/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `apply_operation.py` (32 KB) — (sem cabeçalho)
- `einsum_manpulation.py` (4 KB) — (sem cabeçalho)
- `initialize_state.py` (4 KB) — (sem cabeçalho)
- `measure.py` (12 KB) — (sem cabeçalho)
- `sampling.py` (13 KB) — (sem cabeçalho)
- `simulate.py` (11 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/devices/qutrit_mixed/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `apply_operation.py` (7 KB) — (sem cabeçalho)
- `initialize_state.py` (3 KB) — (sem cabeçalho)
- `measure.py` (11 KB) — (sem cabeçalho)
- `sampling.py` (17 KB) — (sem cabeçalho)
- `simulate.py` (7 KB) — (sem cabeçalho)
- `utils.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/devices/`
- `reference_qubit.py` (7 KB) — tipos: ReferenceQubit

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/devices/tests/`
- `__init__.py` (8 KB) — (sem cabeçalho)
- `conftest.py` (9 KB) — tipos: StoreDictKeyPair
- `test_compare_default_qubit.py` (9 KB) — tipos: TestComparison
- `test_gates.py` (20 KB) — tipos: TestSupportedGates, TestGatesQubit
- `test_gates_with_expval.py` (10 KB) — tipos: TestGatesQubitExpval
- `test_gradients_autograd.py` (8 KB) — tipos: TestGradients
- `test_gradients_jax.py` (8 KB) — tipos: TestGradients
- `test_gradients_torch.py` (8 KB) — tipos: TestGradients
- `test_measurements.py` (68 KB) — tipos: TestSupportedObservables, TestHamiltonianSupport, TestExpval, TestTensorExpval
- `test_properties.py` (11 KB) — tipos: TestDeviceProperties, TestCapabilities
- `test_return_system.py` (4 KB) — tipos: TestIntegrationMultipleReturns
- `test_templates.py` (33 KB) — tipos: TestTemplates, TestMoleculeTemplates
- `test_tracker.py` (2 KB) — tipos: TestTracker
- `test_wires.py` (2 KB) — tipos: TestWiresIntegration

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/devices/`
- `toml_check.py` (4 KB) — (sem cabeçalho)
- `tracker.py` (9 KB) — tipos: Tracker

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/drawer/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_add_obj.py` (14 KB) — (sem cabeçalho)
- `draw.py` (33 KB) — (sem cabeçalho)
- `drawable_layers.py` (9 KB) — (sem cabeçalho)
- `label.py` (5 KB) — tipos: LabelledOp
- `mpldrawer.py` (44 KB) — tipos: MPLDrawer
- `style.py` (9 KB) — (sem cabeçalho)
- `tape_mpl.py` (20 KB) — (sem cabeçalho)
- `tape_text.py` (17 KB) — tipos: _CurrentTotals, _Config
- `utils.py` (13 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/estimator/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `compact_hamiltonian.py` (15 KB) — tipos: CDFHamiltonian, THCHamiltonian, VibrationalHamiltonian, VibronicHamiltonian
- `estimate.py` (21 KB) — (sem cabeçalho)
- `measurement.py` (7 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/estimator/ops/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `identity.py` (11 KB) — tipos: Identity, GlobalPhase

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/estimator/ops/op_math/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `controlled_ops.py` (100 KB) — tipos: CH, CY, CZ, CSWAP
- `symbolic.py` (44 KB) — tipos: Adjoint, Controlled, Pow, Prod

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/estimator/ops/qubit/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `matrix_ops.py` (8 KB) — tipos: QubitUnitary
- `non_parametric_ops.py` (48 KB) — tipos: Hadamard, S, SWAP, T
- `parametric_ops_multi_qubit.py` (32 KB) — tipos: MultiRZ, PauliRot, PCPhase
- `parametric_ops_single_qubit.py` (35 KB) — tipos: PhaseShift, RX, RY, RZ
- `qchem_ops.py` (6 KB) — tipos: SingleExcitation
- `state_preparation.py` (3 KB) — tipos: BasisState

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/estimator/qpe_resources/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `first_quantization.py` (39 KB) — tipos: FirstQuantization
- `second_quantization.py` (25 KB) — tipos: DoubleFactorization

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/estimator/`
- `resource_config.py` (15 KB) — tipos: DecompositionType, ResourceConfig
- `resource_mapping.py` (16 KB) — (sem cabeçalho)
- `resource_operator.py` (24 KB) — tipos: CompressedResourceOp, ResourceOperator, GateCount
- `resources_base.py` (17 KB) — tipos: Resources

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/estimator/templates/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `comparators.py` (29 KB) — tipos: SingleQubitComparator, TwoQubitComparator, IntegerComparator, RegisterComparator
- `embeddings.py` (1 KB) — tipos: BasisEmbedding
- `qsp.py` (37 KB) — tipos: GQSP, GQSPTimeEvolution, QSVT, QSP
- `qubitize.py` (19 KB) — tipos: QubitizeTHC
- `select.py` (34 KB) — tipos: SelectTHC, SelectPauli
- `stateprep.py` (54 KB) — tipos: UniformStatePrep, AliasSampling, MPSPrep, QROMStatePreparation
- `subroutines.py` (156 KB) — tipos: OutOfPlaceSquare, IQP, SelectOnlyQRAM, PhaseGradient
- `trotter.py` (87 KB) — tipos: TrotterProduct, TrotterCDF, TrotterTHC, TrotterVibrational

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/estimator/`
- `wires_manager.py` (11 KB) — tipos: WireResourceManager, _WireAction, Allocate, Deallocate

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/`
- `exceptions.py` (7 KB) — tipos: AllocationError, CaptureError, DeviceError, QuantumFunctionError

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/fermi/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `conversion.py` (20 KB) — (sem cabeçalho)
- `fermionic.py` (30 KB) — tipos: FermiWord, FermiSentence, FermiC, FermiA

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/fourier/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `circuit_spectrum.py` (10 KB) — (sem cabeçalho)
- `coefficients.py` (12 KB) — (sem cabeçalho)
- `mark.py` (4 KB) — tipos: MarkedOp
- `qnode_spectrum.py` (24 KB) — (sem cabeçalho)
- `reconstruct.py` (31 KB) — (sem cabeçalho)
- `utils.py` (3 KB) — (sem cabeçalho)
- `visualize.py` (27 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/ftqc/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `conditional_measure.py` (6 KB) — (sem cabeçalho)
- `decomposition.py` (20 KB) — (sem cabeçalho)
- `graph_state_preparation.py` (12 KB) — tipos: GraphStatePrep
- `lattice.py` (6 KB) — tipos: Lattice, LatticeShape
- `operations.py` (4 KB) — tipos: RotXZX
- `parametric_midmeasure.py` (31 KB) — tipos: ParametricMidMeasure, XMidMeasure, YMidMeasure
- `pauli_tracker.py` (17 KB) — (sem cabeçalho)
- `primitives.py` (1 KB) — (sem cabeçalho)
- `qubit_graph.py` (34 KB) — tipos: QubitGraph
- `utils.py` (9 KB) — tipos: QubitMgr

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/gradients/`
- `__init__.py` (12 KB) — (sem cabeçalho)
- `adjoint_metric_tensor.py` (11 KB) — (sem cabeçalho)
- `classical_jacobian.py` (8 KB) — (sem cabeçalho)
- `finite_difference.py` (24 KB) — (sem cabeçalho)
- `fisher.py` (16 KB) — (sem cabeçalho)
- `general_shift_rules.py` (21 KB) — (sem cabeçalho)
- `gradient_transform.py` (19 KB) — (sem cabeçalho)
- `hadamard_gradient.py` (33 KB) — (sem cabeçalho)
- `jvp.py` (18 KB) — (sem cabeçalho)
- `metric_tensor.py` (37 KB) — (sem cabeçalho)
- `parameter_shift.py` (51 KB) — (sem cabeçalho)
- `parameter_shift_cv.py` (32 KB) — (sem cabeçalho)
- `parameter_shift_hessian.py` (29 KB) — (sem cabeçalho)
- `pulse_gradient.py` (39 KB) — (sem cabeçalho)
- `pulse_gradient_odegen.py` (34 KB) — (sem cabeçalho)
- `spsa_gradient.py` (17 KB) — (sem cabeçalho)
- `vjp.py` (20 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/io/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `io.py` (32 KB) — (sem cabeçalho)
- `qasm_interpreter.py` (59 KB) — tipos: Variable, Context, BreakException, ContinueException
- `qualtran_io.py` (56 KB) — tipos: FromBloq, _QReg, ToBloq
- `to_openqasm.py` (11 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/kernels/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `cost_functions.py` (7 KB) — (sem cabeçalho)
- `postprocessing.py` (11 KB) — (sem cabeçalho)
- `utils.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/dla/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `dense_util.py` (13 KB) — (sem cabeçalho)
- `recursive_cartan_decomp.py` (11 KB) — (sem cabeçalho)
- `variational_kak.py` (18 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/estimator_beta/`
- `__init__.py` (5 KB) — (sem cabeçalho)
- `estimate.py` (16 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/estimator_beta/ops/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/estimator_beta/ops/op_math/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `controlled_ops.py` (11 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/estimator_beta/ops/qubit/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `non_parametric_ops.py` (6 KB) — (sem cabeçalho)
- `parametric_ops_multi_qubit.py` (6 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/estimator_beta/`
- `resource_config.py` (5 KB) — tipos: LabsResourceConfig

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/estimator_beta/templates/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `comparators.py` (15 KB) — tipos: OutOfPlaceIntegerComparator, RegisterEquality
- `state_prep.py` (18 KB) — tipos: LabsMottonenStatePreparation, LabsCosineWindow, LabsSumOfSlatersPrep
- `subroutines.py` (63 KB) — tipos: LabsQROM

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/estimator_beta/wires_manager/`
- `base_classes.py` (11 KB) — tipos: Allocate, Deallocate, MarkQubits, MarkClean
- `wire_counting.py` (18 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/phox/`
- `__init__.py` (5 KB) — (sem cabeçalho)
- `expval_functions.py` (10 KB) — tipos: CircuitConfig
- `mmd_loss.py` (8 KB) — tipos: MMDConfig
- `training.py` (12 KB) — tipos: TrainingOptions, TrainingResult, BatchResult
- `utils.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/tests/`
- `conftest.py` (8 KB) — tipos: StoreDictKeyPair

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/tests/dla/`
- `test_dense_utils.py` (12 KB) — tipos: TestPauliCoefficients, TestPauliDecompose
- `test_variational_kak.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/tests/estimator_beta/ops/`
- `test_controlledops_labs.py` (9 KB) — tipos: TestLabsCH, TestLabsMultiControlledX
- `test_non_parametricops_labs.py` (8 KB) — tipos: TestHadamard
- `test_parametric_multiqubit_labs.py` (11 KB) — tipos: TestPauliRot

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/tests/estimator_beta/templates/`
- `test_comparators_labs.py` (11 KB) — tipos: TestOutOfPlaceIntegerComparator, TestRegisterEquality
- `test_stateprep_labs.py` (12 KB) — tipos: TestMottonenStatePreparation, TestCosineWindow, TestSumOfSlatersPrep
- `test_subroutines_labs.py` (93 KB) — tipos: TestLabsSelectPauliRot, TestLabsQFT, TestLabsAQFT, TestLabsSelectTHC

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/tests/estimator_beta/`
- `test_estimate.py` (23 KB) — tipos: DummyCNOT, DummyHadamard, DummyT, DummyZ
- `test_mapper.py` (1 KB) — (sem cabeçalho)
- `utils.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/tests/estimator_beta/wire_manager_tests/`
- `test_classes.py` (22 KB) — tipos: TestAllocate, TestDeallocate, TestMarkQubits
- `test_wire_counting.py` (73 KB) — tipos: AllocateOp, DeallocateOp, AllocOpFree, TestProcessCircuitLst

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/tests/phox/`
- `test_iqp_expval.py` (13 KB) — tipos: TestIQPExpval
- `test_mmd_loss.py` (21 KB) — tipos: TestMedianHeuristic, TestBinaryOpsToPauliInt, TestComputeSingleMmd, TestExactMMDConsistency
- `test_training.py` (7 KB) — (sem cabeçalho)
- `test_utils.py` (4 KB) — tipos: TestGateGeneration, TestObservableGeneration

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/tests/`
- `test_placeholder.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/tests/transforms/`
- `test_decomp_rz_phase_gradient.py` (8 KB) — (sem cabeçalho)
- `test_decomp_selectpaulirot_phase_gradient.py` (8 KB) — (sem cabeçalho)
- `test_select_pauli_rot_phase_gradient.py` (6 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/tests/trotter_error/fragments/`
- `test_sparse_trotter.py` (7 KB) — (sem cabeçalho)
- `test_vibrational_trotter.py` (11 KB) — tipos: TestHarmonic1Mode, TestHarmonicMultiMode, TestExpectation
- `test_vibronic_trotter.py` (6 KB) — tipos: Test1Mode, TestHarmonic

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/tests/trotter_error/product_formulas/`
- `test_bch.py` (11 KB) — (sem cabeçalho)
- `test_error_trotter.py` (4 KB) — (sem cabeçalho)
- `test_pf.py` (6 KB) — (sem cabeçalho)
- `test_pt_integration.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/tests/trotter_error/realspace/`
- `test_matrix_trotter.py` (5 KB) — tipos: TestMatrix

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/transforms/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `decomp_rz_phase_gradient.py` (6 KB) — (sem cabeçalho)
- `decomp_selectpaulirot_phase_gradient.py` (11 KB) — (sem cabeçalho)
- `select_pauli_rot_phase_gradient.py` (6 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/trotter_error/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `abstract.py` (6 KB) — tipos: Fragment, AbstractState

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/trotter_error/fragments/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `generic_fragments.py` (5 KB) — tipos: GenericFragment
- `sparse_fragments.py` (7 KB) — tipos: SparseFragment, SparseState
- `vibrational_fragments.py` (6 KB) — (sem cabeçalho)
- `vibronic_fragments.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/trotter_error/product_formulas/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `bch.py` (16 KB) — (sem cabeçalho)
- `error.py` (14 KB) — tipos: _AdditiveIdentity
- `product_formula.py` (9 KB) — tipos: ProductFormula, _MultiplicativeIdentity

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/labs/trotter_error/realspace/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `ho_state.py` (12 KB) — tipos: HOState, VibronicHO
- `matrix.py` (6 KB) — (sem cabeçalho)
- `realspace_coefficients.py` (21 KB) — tipos: RealspaceCoeffs, _NodeType, _RealspaceTree
- `realspace_matrix.py` (20 KB) — tipos: RealspaceMatrix
- `realspace_operator.py` (19 KB) — tipos: RealspaceOperator, RealspaceSum

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/liealg/`
- `__init__.py` (5 KB) — (sem cabeçalho)
- `cartan_decomp.py` (11 KB) — (sem cabeçalho)
- `center.py` (9 KB) — (sem cabeçalho)
- `horizontal_cartan_subalgebra.py` (24 KB) — (sem cabeçalho)
- `involutions.py` (25 KB) — (sem cabeçalho)
- `lie_closure.py` (15 KB) — (sem cabeçalho)
- `structure_constants.py` (17 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/logging/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `configuration.py` (6 KB) — (sem cabeçalho)
- `decorators.py` (3 KB) — (sem cabeçalho)
- `filter.py` (2 KB) — tipos: LocalProcessFilter, DebugOnlyFilter

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/logging/formatters/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `formatter.py` (7 KB) — tipos: ColorScheme, DefaultFormatter, DynamicFormatter, SimpleFormatter

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/logging/`
- `utils.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/math/`
- `__init__.py` (6 KB) — tipos: NumpyMimic
- `binary_linalg.py` (15 KB) — (sem cabeçalho)
- `decomposition.py` (29 KB) — (sem cabeçalho)
- `fidelity.py` (12 KB) — (sem cabeçalho)
- `grad.py` (9 KB) — (sem cabeçalho)
- `interface_utils.py` (7 KB) — tipos: Interface
- `is_independent.py` (14 KB) — (sem cabeçalho)
- `matrix_manipulation.py` (17 KB) — (sem cabeçalho)
- `multi_dispatch.py` (37 KB) — (sem cabeçalho)
- `quantum.py` (57 KB) — (sem cabeçalho)
- `single_dispatch.py` (31 KB) — (sem cabeçalho)
- `utils.py` (20 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/measurements/`
- `__init__.py` (13 KB) — (sem cabeçalho)
- `capture_measurements.py` (8 KB) — (sem cabeçalho)
- `classical_shadow.py` (33 KB) — tipos: ClassicalShadowMP, ShadowExpvalMP
- `counts.py` (19 KB) — tipos: CountsMP
- `expval.py` (6 KB) — tipos: ExpectationMP
- `measurements.py` (23 KB) — tipos: MeasurementProcess, SampleMeasurement, StateMeasurement, MeasurementTransform
- `mutual_info.py` (6 KB) — tipos: MutualInfoMP
- `null_measurement.py` (2 KB) — tipos: NullMeasurement
- `probs.py` (14 KB) — tipos: ProbabilityMP
- `process_samples.py` (4 KB) — (sem cabeçalho)
- `purity.py` (3 KB) — tipos: PurityMP
- `sample.py` (13 KB) — tipos: SampleMP
- `shots.py` (11 KB) — tipos: ShotCopies, Shots
- `state.py` (9 KB) — tipos: StateMP, DensityMatrixMP
- `var.py` (6 KB) — tipos: VarianceMP
- `vn_entropy.py` (4 KB) — tipos: VnEntropyMP

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/noise/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `add_noise.py` (25 KB) — (sem cabeçalho)
- `conditionals.py` (28 KB) — tipos: WiresIn, WiresEq, OpIn, OpEq
- `insert_ops.py` (11 KB) — (sem cabeçalho)
- `mitigate.py` (25 KB) — (sem cabeçalho)
- `noise_model.py` (7 KB) — tipos: NoiseModel

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/numpy/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `fft.py` (1 KB) — (sem cabeçalho)
- `linalg.py` (1 KB) — (sem cabeçalho)
- `random.py` (2 KB) — (sem cabeçalho)
- `tensor.py` (11 KB) — tipos: tensor
- `wrapper.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/`
- `operation.py` (92 KB) — tipos: ClassPropertyDescriptor, Operator, Operation, Channel

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/ops/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `channel.py` (33 KB) — tipos: AmplitudeDamping, GeneralizedAmplitudeDamping, PhaseDamping, DepolarizingChannel
- `cv.py` (42 KB) — tipos: Rotation, Squeezing, Displacement, Beamsplitter

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/ops/functions/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `assert_valid.py` (26 KB) — (sem cabeçalho)
- `bind_new_parameters.py` (9 KB) — (sem cabeçalho)
- `commutator.py` (5 KB) — (sem cabeçalho)
- `dot.py` (8 KB) — (sem cabeçalho)
- `eigvals.py` (7 KB) — (sem cabeçalho)
- `equal.py` (32 KB) — (sem cabeçalho)
- `evolve.py` (6 KB) — (sem cabeçalho)
- `generator.py` (8 KB) — (sem cabeçalho)
- `is_commuting.py` (12 KB) — (sem cabeçalho)
- `is_hermitian.py` (2 KB) — (sem cabeçalho)
- `is_unitary.py` (1 KB) — (sem cabeçalho)
- `iterative_qpe.py` (4 KB) — (sem cabeçalho)
- `map_wires.py` (5 KB) — (sem cabeçalho)
- `matrix.py` (10 KB) — (sem cabeçalho)
- `simplify.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/ops/`
- `identity.py` (17 KB) — tipos: Identity, GlobalPhase
- `meta.py` (10 KB) — tipos: Barrier, WireCut, Snapshot

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/ops/mid_measure/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `measurement_value.py` (9 KB) — tipos: MeasurementValue
- `mid_measure.py` (15 KB) — tipos: MidMeasure
- `pauli_measure.py` (8 KB) — tipos: PauliMeasure

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/ops/op_math/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `adjoint.py` (16 KB) — tipos: Adjoint, AdjointOperation
- `change_op_basis.py` (14 KB) — tipos: ChangeOpBasis
- `composite.py` (16 KB) — tipos: CompositeOp
- `condition.py` (29 KB) — tipos: Conditional, CondCallable
- `controlled.py` (42 KB) — tipos: Controlled, ControlledOp
- `controlled_decompositions.py` (9 KB) — (sem cabeçalho)
- `controlled_ops.py` (92 KB) — tipos: ControlledQubitUnitary, CH, CY, CZ

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/ops/op_math/decompositions/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `controlled_decompositions.py` (46 KB) — (sem cabeçalho)
- `grid_problems.py` (37 KB) — tipos: Ellipse, EllipseState, GridOp, GridIterator
- `norm_solver.py` (14 KB) — (sem cabeçalho)
- `normal_forms.py` (12 KB) — (sem cabeçalho)
- `rings.py` (27 KB) — tipos: ZSqrtTwo, ZOmega, DyadicMatrix, SO3Matrix
- `ross_selinger.py` (14 KB) — (sem cabeçalho)
- `solovay_kitaev.py` (20 KB) — (sem cabeçalho)
- `unitary_decompositions.py` (44 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/ops/op_math/`
- `evolution.py` (6 KB) — tipos: Evolution
- `exp.py` (18 KB) — tipos: Exp
- `linear_combination.py` (21 KB) — tipos: LinearCombination, Hamiltonian
- `pow.py` (13 KB) — tipos: Pow, PowOperation
- `prod.py` (25 KB) — tipos: Prod, _ProductFactorsGrouping
- `sprod.py` (12 KB) — tipos: SProd
- `sum.py` (23 KB) — tipos: Sum, _SumSummandsGrouping
- `symbolicop.py` (11 KB) — tipos: SymbolicOp, ScalarSymbolicOp

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/ops/qubit/`
- `__init__.py` (4 KB) — (sem cabeçalho)
- `arithmetic_ops.py` (31 KB) — tipos: QubitCarry, QubitSum, IntegerComparator
- `attributes.py` (7 KB) — tipos: Attribute
- `matrix_ops.py` (34 KB) — tipos: QubitUnitary, DiagonalQubitUnitary, BlockEncode
- `non_parametric_ops.py` (66 KB) — tipos: Hadamard, PauliX, PauliY, PauliZ
- `observables.py` (32 KB) — tipos: Hermitian, SparseHamiltonian, Projector, BasisStateProjector
- `parametric_ops_multi_qubit.py` (94 KB) — tipos: MultiRZ, PauliRot, PCPhase, IsingXX
- `parametric_ops_single_qubit.py` (55 KB) — tipos: RX, RY, RZ, PhaseShift
- `qchem_ops.py` (55 KB) — tipos: SingleExcitation, SingleExcitationMinus, SingleExcitationPlus, DoubleExcitation
- `special_unitary.py` (32 KB) — tipos: SpecialUnitary, TmpPauliRot
- `state_preparation.py` (26 KB) — tipos: BasisState, StatePrep, QubitDensityMatrix

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/ops/qutrit/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `channel.py` (20 KB) — tipos: QutritDepolarizingChannel, QutritAmplitudeDamping, TritFlip, QutritChannel
- `matrix_ops.py` (16 KB) — tipos: QutritUnitary, ControlledQutritUnitary
- `non_parametric_ops.py` (18 KB) — tipos: TShift, TClock, TAdd, TSWAP
- `observables.py` (13 KB) — tipos: THermitian, GellMann
- `parametric_ops.py` (18 KB) — tipos: TRX, TRY, TRZ
- `state_preparation.py` (4 KB) — tipos: QutritBasisState

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/optimize/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `adagrad.py` (3 KB) — tipos: AdagradOptimizer
- `adam.py` (5 KB) — tipos: AdamOptimizer
- `adaptive.py` (10 KB) — tipos: AdaptiveOptimizer
- `gradient_descent.py` (6 KB) — tipos: GradientDescentOptimizer
- `momentum.py` (3 KB) — tipos: MomentumOptimizer
- `momentum_qng.py` (6 KB) — tipos: MomentumQNGOptimizer
- `momentum_qng_qjit.py` (5 KB) — tipos: MomentumQNGOptimizerQJIT
- `nesterov_momentum.py` (3 KB) — tipos: NesterovMomentumOptimizer
- `qng.py` (15 KB) — tipos: QNGOptimizer
- `qng_qjit.py` (10 KB) — tipos: QNGOptimizerQJIT
- `qnspsa.py` (19 KB) — tipos: QNSPSAOptimizer
- `riemannian_gradient.py` (13 KB) — tipos: RiemannianGradientOptimizer
- `rms_prop.py` (3 KB) — tipos: RMSPropOptimizer
- `rotoselect.py` (10 KB) — tipos: RotoselectOptimizer
- `rotosolve.py` (31 KB) — tipos: RotosolveOptimizer
- `shot_adaptive.py` (20 KB) — tipos: ShotAdaptiveOptimizer
- `spsa.py` (13 KB) — tipos: SPSAOptimizer

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/pauli/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `conversion.py` (24 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/pauli/grouping/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `graph_colouring.py` (6 KB) — (sem cabeçalho)
- `group_observables.py` (25 KB) — tipos: PauliGroupingStrategy
- `optimize_measurements.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/pauli/`
- `pauli_arithmetic.py` (39 KB) — tipos: PauliWord, PauliSentence
- `pauli_interface.py` (3 KB) — (sem cabeçalho)
- `pauli_vspace.py` (12 KB) — tipos: PauliVSpace
- `trace_inner_product.py` (4 KB) — (sem cabeçalho)
- `utils.py` (43 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/pulse/`
- `__init__.py` (10 KB) — (sem cabeçalho)
- `convenience_functions.py` (13 KB) — (sem cabeçalho)
- `hardware_hamiltonian.py` (21 KB) — tipos: HardwareHamiltonian, HardwarePulse, AmplitudeAndPhase
- `parametrized_evolution.py` (25 KB) — tipos: ParametrizedEvolution
- `parametrized_hamiltonian.py` (16 KB) — tipos: ParametrizedHamiltonian
- `parametrized_hamiltonian_pytree.py` (5 KB) — tipos: ParametrizedHamiltonianPytree, LazyDotPytree
- `rydberg.py` (14 KB) — tipos: RydbergSettings
- `transmon.py` (23 KB) — tipos: TransmonSettings, AmplitudeAndPhaseAndFreq

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/pytrees/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `pytrees.py` (9 KB) — tipos: PyTreeStructure

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/qaoa/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `cost.py` (27 KB) — (sem cabeçalho)
- `cycle.py` (23 KB) — (sem cabeçalho)
- `layers.py` (5 KB) — (sem cabeçalho)
- `mixers.py` (8 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/qchem/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `basis_data.py` (28 KB) — (sem cabeçalho)
- `basis_set.py` (7 KB) — tipos: BasisFunction
- `convert.py` (55 KB) — (sem cabeçalho)
- `convert_openfermion.py` (6 KB) — (sem cabeçalho)
- `dipole.py` (19 KB) — (sem cabeçalho)
- `factorization.py` (40 KB) — (sem cabeçalho)
- `hamiltonian.py` (23 KB) — (sem cabeçalho)
- `hartree_fock.py` (10 KB) — (sem cabeçalho)
- `integrals.py` (40 KB) — (sem cabeçalho)
- `matrices.py` (15 KB) — (sem cabeçalho)
- `molecule.py` (10 KB) — tipos: Molecule
- `number.py` (2 KB) — (sem cabeçalho)
- `observable_hf.py` (5 KB) — (sem cabeçalho)
- `openfermion_pyscf.py` (36 KB) — (sem cabeçalho)
- `spin.py` (9 KB) — (sem cabeçalho)
- `structure.py` (23 KB) — (sem cabeçalho)
- `tapering.py` (31 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/qchem/vibrational/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `christiansen_ham.py` (17 KB) — (sem cabeçalho)
- `christiansen_utils.py` (55 KB) — (sem cabeçalho)
- `localize_modes.py` (9 KB) — (sem cabeçalho)
- `pes_generator.py` (34 KB) — (sem cabeçalho)
- `taylor_ham.py` (32 KB) — (sem cabeçalho)
- `vibrational_class.py` (12 KB) — tipos: VibrationalPES
- `vscf.py` (18 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/qcut/`
- `__init__.py` (4 KB) — (sem cabeçalho)
- `cutcircuit.py` (17 KB) — (sem cabeçalho)
- `cutcircuit_mc.py` (25 KB) — (sem cabeçalho)
- `cutstrategy.py` (18 KB) — tipos: CutStrategy
- `kahypar.py` (8 KB) — (sem cabeçalho)
- `ops.py` (3 KB) — tipos: PrepareNode, MeasureNode
- `processing.py` (19 KB) — (sem cabeçalho)
- `tapes.py` (14 KB) — (sem cabeçalho)
- `utils.py` (27 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/qnn/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `iqp.py` (13 KB) — (sem cabeçalho)
- `torch.py` (21 KB) — tipos: TorchLayer

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/`
- `queuing.py` (20 KB) — tipos: WrappedObj, QueuingManager, AnnotatedQueue
- `registers.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/resource/`
- `__init__.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/resource/error/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `error.py` (9 KB) — tipos: AlgorithmicError, ErrorOperation, SpectralNormError
- `trotter_error.py` (12 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/resource/`
- `resource.py` (41 KB) — tipos: Resources, SpecsResources, CircuitSpecs, ResourcesOperation
- `specs.py` (40 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/shadows/`
- `__init__.py` (4 KB) — (sem cabeçalho)
- `classical_shadow.py` (24 KB) — tipos: ClassicalShadow
- `transforms.py` (6 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/spin/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `lattice.py` (23 KB) — tipos: Lattice
- `spin_hamiltonian.py` (29 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/tape/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `expand_tape.py` (11 KB) — (sem cabeçalho)
- `operation_recorder.py` (4 KB) — tipos: OperationRecorder
- `plxpr_conversion.py` (11 KB) — tipos: CollectOpsandMeas
- `qscript.py` (48 KB) — tipos: QuantumScript
- `tape.py` (12 KB) — tipos: QuantumTape

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/templates/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `core.py` (34 KB) — tipos: AbstractArray, SubroutineOp, Subroutine, CollectedSubroutine

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/templates/embeddings/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `amplitude.py` (4 KB) — tipos: AmplitudeEmbedding
- `angle.py` (6 KB) — tipos: AngleEmbedding
- `basis.py` (3 KB) — tipos: BasisEmbedding
- `displacement.py` (6 KB) — tipos: DisplacementEmbedding
- `iqp.py` (12 KB) — tipos: IQPEmbedding
- `qaoaembedding.py` (16 KB) — tipos: QAOAEmbedding
- `squeezing.py` (6 KB) — tipos: SqueezingEmbedding

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/templates/`
- `layer.py` (8 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/templates/layers/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `basic_entangler.py` (9 KB) — tipos: BasicEntanglerLayers
- `cv_neural_net.py` (10 KB) — tipos: CVNeuralNetLayers
- `gate_fabric.py` (14 KB) — tipos: GateFabric
- `particle_conserving_u1.py` (16 KB) — tipos: ParticleConservingU1
- `particle_conserving_u2.py` (12 KB) — tipos: ParticleConservingU2
- `random.py` (9 KB) — tipos: RandomLayers
- `simplified_two_design.py` (10 KB) — tipos: SimplifiedTwoDesign
- `strongly_entangling.py` (12 KB) — tipos: StronglyEntanglingLayers

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/templates/state_preparations/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `arbitrary_state_preparation.py` (6 KB) — tipos: ArbitraryStatePreparation
- `basis_qutrit.py` (5 KB) — tipos: QutritBasisStatePreparation
- `cosine_window.py` (6 KB) — tipos: CosineWindow
- `mottonen.py` (19 KB) — tipos: MottonenStatePreparation
- `multiplexer_state_prep.py` (5 KB) — tipos: MultiplexerStatePreparation
- `qrom_state_prep.py` (10 KB) — tipos: QROMStatePreparation
- `state_prep_mps.py` (22 KB) — tipos: MPSPrep
- `sum_of_slaters.py` (83 KB) — tipos: SumOfSlatersPrep
- `superposition.py` (16 KB) — tipos: Superposition

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/templates/subroutines/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `amplitude_amplification.py` (11 KB) — tipos: AmplitudeAmplification
- `aqft.py` (9 KB) — tipos: AQFT
- `arbitrary_unitary.py` (5 KB) — tipos: ArbitraryUnitary

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/templates/subroutines/arithmetic/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `adder.py` (9 KB) — tipos: Adder
- `mod_exp.py` (11 KB) — tipos: ModExp
- `multiplier.py` (13 KB) — tipos: Multiplier
- `out_adder.py` (13 KB) — tipos: OutAdder
- `out_multiplier.py` (13 KB) — tipos: OutMultiplier
- `out_poly.py` (19 KB) — tipos: OutPoly
- `phase_adder.py` (13 KB) — tipos: PhaseAdder
- `semi_adder.py` (16 KB) — tipos: SemiAdder
- `temporary_and.py` (11 KB) — tipos: TemporaryAND

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/templates/subroutines/`
- `controlled_sequence.py` (8 KB) — tipos: ControlledSequence
- `fable.py` (11 KB) — tipos: FABLE
- `flip_sign.py` (5 KB) — tipos: FlipSign
- `gqsp.py` (7 KB) — tipos: GQSP
- `grover.py` (9 KB) — tipos: GroverOperator
- `hilbert_schmidt.py` (21 KB) — tipos: HilbertSchmidt, LocalHilbertSchmidt
- `interferometer.py` (12 KB) — tipos: Interferometer
- `iqp.py` (7 KB) — tipos: IQP
- `permute.py` (11 KB) — tipos: Permute
- `prepselprep.py` (8 KB) — tipos: PrepSelPrep

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/templates/subroutines/qchem/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `all_singles_doubles.py` (12 KB) — tipos: AllSinglesDoubles
- `basis_rotation.py` (21 KB) — tipos: BasisRotation
- `fermionic_double_excitation.py` (37 KB) — tipos: FermionicDoubleExcitation
- `fermionic_single_excitation.py` (10 KB) — tipos: FermionicSingleExcitation
- `kupccgsd.py` (15 KB) — tipos: kUpCCGSD
- `uccsd.py` (16 KB) — tipos: UCCSD

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/templates/subroutines/`
- `qft.py` (8 KB) — tipos: QFT
- `qmc.py` (18 KB) — tipos: QuantumMonteCarlo
- `qpe.py` (12 KB) — tipos: QuantumPhaseEstimation
- `qram.py` (40 KB) — tipos: _QRAMWires, BBQRAM, HybridQRAM, SelectOnlyQRAM
- `qrom.py` (21 KB) — tipos: QROM
- `qsvt.py` (54 KB) — tipos: QSVT
- `qubitization.py` (7 KB) — tipos: Qubitization
- `reflection.py` (9 KB) — tipos: Reflection
- `select.py` (52 KB) — tipos: Select
- `select_pauli_rot.py` (9 KB) — tipos: SelectPauliRot

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/templates/subroutines/time_evolution/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `approx_time_evolution.py` (10 KB) — tipos: ApproxTimeEvolution
- `commuting_evolution.py` (9 KB) — tipos: CommutingEvolution
- `qdrift.py` (11 KB) — tipos: QDrift
- `trotter.py` (34 KB) — tipos: TrotterProduct, TrotterizedQfunc

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/templates/swapnetworks/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `ccl2.py` (11 KB) — tipos: TwoLocalSwapNetwork

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/templates/tensornetworks/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `mera.py` (11 KB) — tipos: MERA
- `mps.py` (12 KB) — tipos: MPS
- `ttn.py` (9 KB) — tipos: TTN

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/transforms/`
- `__init__.py` (16 KB) — (sem cabeçalho)
- `batch_input.py` (4 KB) — (sem cabeçalho)
- `batch_params.py` (8 KB) — (sem cabeçalho)
- `batch_partial.py` (8 KB) — (sem cabeçalho)
- `broadcast_expand.py` (7 KB) — (sem cabeçalho)
- `combine_global_phases.py` (5 KB) — (sem cabeçalho)
- `commutation_dag.py` (14 KB) — tipos: CommutationDAGNode, CommutationDAG
- `compile.py` (9 KB) — (sem cabeçalho)
- `convert_to_numpy_parameters.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/transforms/core/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `compile_pipeline.py` (38 KB) — tipos: ProtectedLevel, CompilePipeline
- `cotransform_cache.py` (9 KB) — tipos: CotransformCache
- `transform.py` (47 KB) — tipos: Transform, BoundTransform

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/transforms/`
- `decomp_inspector.py` (38 KB) — tipos: _DecompInGraphInfo, _DecompInGraphInfoCollection, DecompGraphInspector
- `decompose.py` (45 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/transforms/decompositions/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `clifford_t_transform.py` (26 KB) — tipos: _CachedCallable
- `gridsynth.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/transforms/`
- `defer_measurements.py` (38 KB) — (sem cabeçalho)
- `diagonalize_measurements.py` (19 KB) — (sem cabeçalho)
- `dynamic_one_shot.py` (22 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/transforms/intermediate_reps/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `parity_matrix.py` (4 KB) — (sem cabeçalho)
- `phase_polynomial.py` (9 KB) — (sem cabeçalho)
- `rowcol.py` (18 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/transforms/optimization/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `cancel_inverses.py` (18 KB) — (sem cabeçalho)
- `commute_controlled.py` (19 KB) — (sem cabeçalho)
- `merge_amplitude_embedding.py` (17 KB) — (sem cabeçalho)
- `merge_rotations.py` (21 KB) — (sem cabeçalho)
- `optimization_utils.py` (6 KB) — (sem cabeçalho)
- `pattern_matching.py` (69 KB) — tipos: ForwardMatch, Match, MatchingScenarios, MatchingScenariosList
- `relative_phases.py` (8 KB) — (sem cabeçalho)
- `remove_barrier.py` (3 KB) — (sem cabeçalho)
- `single_qubit_fusion.py` (24 KB) — (sem cabeçalho)
- `undo_swaps.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/transforms/`
- `qmc.py` (17 KB) — (sem cabeçalho)
- `resolve_dynamic_wires.py` (12 KB) — tipos: _WireManager
- `rz_phase_gradient.py` (10 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/transforms/sign_expand/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `sign_expand.py` (13 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/transforms/`
- `split_non_commuting.py` (36 KB) — tipos: SingleTermMP
- `split_to_single_terms.py` (8 KB) — (sem cabeçalho)
- `tape_expand.py` (10 KB) — (sem cabeçalho)
- `transpile.py` (10 KB) — (sem cabeçalho)
- `unitary_to_rot.py` (10 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/transforms/zx/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `converter.py` (24 KB) — tipos: VertexType, EdgeType
- `helper.py` (1 KB) — (sem cabeçalho)
- `optimize_t_count.py` (4 KB) — (sem cabeçalho)
- `push_hadamards.py` (4 KB) — (sem cabeçalho)
- `reduce_non_clifford.py` (5 KB) — (sem cabeçalho)
- `todd.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/`
- `typing.py` (4 KB) — tipos: InterfaceTensorMeta, InterfaceTensor
- `wires.py` (26 KB) — tipos: Wires, DynamicWire

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/workflow/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `_cache_transform.py` (3 KB) — (sem cabeçalho)
- `_capture_qnode.py` (21 KB) — (sem cabeçalho)
- `_setup_transform_program.py` (4 KB) — (sem cabeçalho)
- `construct_batch.py` (19 KB) — (sem cabeçalho)
- `construct_execution_config.py` (5 KB) — (sem cabeçalho)
- `construct_tape.py` (3 KB) — (sem cabeçalho)
- `execution.py` (11 KB) — (sem cabeçalho)
- `get_best_diff_method.py` (3 KB) — (sem cabeçalho)
- `get_compile_pipeline.py` (11 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/workflow/interfaces/`
- `__init__.py` (1 KB) — tipos: InterfaceUnsupportedError
- `autograd.py` (8 KB) — (sem cabeçalho)
- `jax.py` (8 KB) — tipos: _NonPytreeWrapper
- `jax_jit.py` (12 KB) — (sem cabeçalho)
- `tensorflow.py` (11 KB) — (sem cabeçalho)
- `tensorflow_autograph.py` (13 KB) — (sem cabeçalho)
- `torch.py` (9 KB) — tipos: ExecuteTapes

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane/workflow/`
- `jacobian_products.py` (30 KB) — tipos: JacobianProductCalculator, NoGradients, TransformJacobianProducts, DeviceDerivatives
- `marker.py` (4 KB) — (sem cabeçalho)
- `qnode.py` (38 KB) — tipos: QNode
- `resolution.py` (13 KB) — (sem cabeçalho)
- `run.py` (13 KB) — (sem cabeçalho)
- `set_shots.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane_lightning/core/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_version.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane_lightning/core/simulators/lightning_kokkos/gates/`
- `README.md` (6 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane_lightning/core/simulators/lightning_qubit/gates/cpu_kernels/avx_common/`
- `README.md` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane_lightning/core/simulators/lightning_qubit/gates/tests/`
- `README.md` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane_lightning/lightning_base/`
- `_adjoint_jacobian.py` (11 KB) — tipos: LightningBaseAdjointJacobian
- `_measurements.py` (21 KB) — tipos: LightningBaseMeasurements
- `_mid_circuit_measure_tree_traversal.py` (13 KB) — (sem cabeçalho)
- `_serialize.py` (25 KB) — tipos: QuantumScriptSerializer
- `_state_vector.py` (9 KB) — tipos: LightningBaseStateVector
- `lightning_base.py` (31 KB) — tipos: LightningBase

### `nuvem_mcp_hub/.venv/Lib/site-packages/pennylane_lightning/lightning_qubit/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_adjoint_jacobian.py` (4 KB) — tipos: LightningAdjointJacobian
- `_measurements.py` (3 KB) — tipos: LightningMeasurements
- `_state_vector.py` (12 KB) — tipos: LightningStateVector
- `lightning_qubit.py` (19 KB) — tipos: LightningQubit

### `nuvem_mcp_hub/.venv/Lib/site-packages/propcache/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_helpers.py` (2 KB) — (sem cabeçalho)
- `_helpers_py.py` (2 KB) — tipos: _CacheImpl, under_cached_property
- `api.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pyasn1/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pyasn1/codec/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pyasn1/codec/ber/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `decoder.py` (80 KB) — tipos: AbstractPayloadDecoder, AbstractSimplePayloadDecoder, RawPayloadDecoder, IntegerPayloadDecoder
- `encoder.py` (29 KB) — tipos: AbstractItemEncoder, EndOfOctetsEncoder, BooleanEncoder, IntegerEncoder
- `eoo.py` (1 KB) — tipos: EndOfOctets

### `nuvem_mcp_hub/.venv/Lib/site-packages/pyasn1/codec/cer/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `decoder.py` (4 KB) — tipos: BooleanPayloadDecoder, SingleItemDecoder, StreamingDecoder, Decoder
- `encoder.py` (10 KB) — tipos: BooleanEncoder, RealEncoder, TimeEncoderMixIn, GeneralizedTimeEncoder

### `nuvem_mcp_hub/.venv/Lib/site-packages/pyasn1/codec/der/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `decoder.py` (3 KB) — tipos: BitStringPayloadDecoder, OctetStringPayloadDecoder, SingleItemDecoder, StreamingDecoder
- `encoder.py` (3 KB) — tipos: SetEncoder, SingleItemEncoder, Encoder

### `nuvem_mcp_hub/.venv/Lib/site-packages/pyasn1/codec/native/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `decoder.py` (9 KB) — tipos: AbstractScalarPayloadDecoder, BitStringPayloadDecoder, SequenceOrSetPayloadDecoder, SequenceOfOrSetOfPayloadDecoder
- `encoder.py` (9 KB) — tipos: AbstractItemEncoder, BooleanEncoder, IntegerEncoder, BitStringEncoder

### `nuvem_mcp_hub/.venv/Lib/site-packages/pyasn1/codec/`
- `streaming.py` (6 KB) — tipos: CachingStreamWrapper

### `nuvem_mcp_hub/.venv/Lib/site-packages/pyasn1/compat/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `integer.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pyasn1/`
- `debug.py` (3 KB) — tipos: Printer, Debug, Scope
- `error.py` (3 KB) — tipos: PyAsn1Error, ValueConstraintError, SubstrateUnderrunError, EndOfStreamError

### `nuvem_mcp_hub/.venv/Lib/site-packages/pyasn1/type/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `base.py` (22 KB) — tipos: Asn1Item, Asn1Type, NoValue, SimpleAsn1Type
- `char.py` (9 KB) — tipos: AbstractCharacterString, NumericString, PrintableString, TeletexString
- `constraint.py` (21 KB) — tipos: AbstractConstraint, SingleValueConstraint, ContainedSubtypeConstraint, ValueRangeConstraint
- `error.py` (0 KB) — tipos: ValueConstraintError
- `namedtype.py` (16 KB) — tipos: NamedType, OptionalNamedType, DefaultedNamedType, NamedTypes
- `namedval.py` (5 KB) — tipos: NamedValues
- `opentype.py` (3 KB) — tipos: OpenType
- `tag.py` (10 KB) — tipos: Tag, TagSet
- `tagmap.py` (3 KB) — tipos: TagMap
- `univ.py` (107 KB) — tipos: Integer, Boolean, SizedInteger, BitString
- `useful.py` (5 KB) — tipos: ObjectDescriptor, TimeMixIn, GeneralizedTime, UTCTime

### `nuvem_mcp_hub/.venv/Lib/site-packages/pyasn1_modules/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `pem.py` (2 KB) — (sem cabeçalho)
- `rfc1155.py` (3 KB) — tipos: ObjectName, SimpleSyntax, IpAddress, NetworkAddress
- `rfc1157.py` (3 KB) — tipos: Version, Community, RequestID, ErrorStatus
- `rfc1901.py` (1 KB) — tipos: Message
- `rfc1902.py` (4 KB) — tipos: Integer, Integer32, OctetString, IpAddress
- `rfc1905.py` (5 KB) — tipos: _BindValue, VarBind, VarBindList, PDU
- `rfc2251.py` (26 KB) — tipos: LDAPString, LDAPOID, LDAPDN, RelativeLDAPDN
- `rfc2314.py` (1 KB) — tipos: Attributes, Version, CertificationRequestInfo, Signature
- `rfc2315.py` (9 KB) — tipos: Attribute, AttributeValueAssertion, ContentType, ContentEncryptionAlgorithmIdentifier
- `rfc2437.py` (3 KB) — tipos: Version, RSAPrivateKey, RSAPublicKey, RSAES_OAEP_params
- `rfc2459.py` (49 KB) — tipos: UniversalString, BMPString, UTF8String, X520name
- `rfc2511.py` (10 KB) — tipos: GeneralName, UTF8Pairs, ProtocolEncrKey, CertId
- `rfc2560.py` (8 KB) — tipos: CRLReason, GeneralName, AcceptableResponses, ArchiveCutoff
- `rfc2631.py` (1 KB) — tipos: KeySpecificInfo, OtherInfo
- `rfc2634.py` (9 KB) — tipos: Hash, IssuerSerial, ESSCertID, SigningCertificate
- `rfc2876.py` (1 KB) — tipos: Skipjack_Parm
- `rfc2985.py` (14 KB) — tipos: AttributeType, AttributeValue, AttributeValues, SingleAttributeValues
- `rfc2986.py` (2 KB) — tipos: Attributes, CertificationRequestInfo, CertificationRequest
- `rfc3058.py` (1 KB) — tipos: IDEA_CBCPar
- `rfc3114.py` (2 KB) — tipos: Amoco_SecurityClassification, Caterpillar_SecurityClassification, Whirlpool_SecurityClassification, SecurityCategoryValues
- `rfc3125.py` (16 KB) — tipos: CertPolicyId, AcceptablePolicySet, SignPolExtn, SignPolExtensions
- `rfc3161.py` (4 KB) — tipos: Accuracy, MessageImprint, PKIFailureInfo, PKIStatus
- `rfc3274.py` (2 KB) — tipos: CompressionAlgorithmIdentifier, CompressedData
- `rfc3279.py` (7 KB) — tipos: DSAPublicKey, Dss_Parms, Dss_Sig_Value, RSAPublicKey
- `rfc3280.py` (46 KB) — tipos: OrganizationalUnitName, OrganizationalUnitNames, AttributeType, PDSParameter
- `rfc3281.py` (10 KB) — tipos: ObjectDigestInfo, IssuerSerial, TargetCert, Target
- `rfc3370.py` (3 KB) — tipos: RC2ParameterVersion, RC2wrapParameter, Dss_Pub_Key
- `rfc3412.py` (2 KB) — tipos: ScopedPDU, ScopedPduData, HeaderData, SNMPv3Message
- `rfc3414.py` (1 KB) — tipos: UsmSecurityParameters
- `rfc3447.py` (2 KB) — tipos: OtherPrimeInfo, OtherPrimeInfos, RSAPrivateKey
- `rfc3537.py` (1 KB) — (sem cabeçalho)
- `rfc3560.py` (2 KB) — tipos: RSAES_OAEP_params
- `rfc3565.py` (1 KB) — tipos: AlgorithmIdentifier, AES_IV
- `rfc3657.py` (2 KB) — tipos: Camellia_IV, CamelliaSMimeCapability
- `rfc3709.py` (6 KB) — tipos: HashAlgAndValue, LogotypeDetails, LogotypeAudioInfo, LogotypeAudio
- `rfc3739.py` (5 KB) — tipos: DateOfBirth, PlaceOfBirth, Gender, CountryOfCitizenship
- `rfc3770.py` (2 KB) — tipos: SSID, SSIDList
- `rfc3779.py` (3 KB) — tipos: IPAddress, IPAddressRange, IPAddressOrRange, IPAddressChoice
- `rfc3820.py` (1 KB) — tipos: ProxyCertPathLengthConstraint, ProxyPolicy, ProxyCertInfoExtension
- `rfc3852.py` (20 KB) — tipos: AttributeValue, Attribute, SignedAttributes, OtherRevocationInfoFormat
- `rfc4010.py` (1 KB) — tipos: SeedIV, SeedCBCParameter, SeedSMimeCapability
- `rfc4043.py` (1 KB) — tipos: PermanentIdentifier
- `rfc4055.py` (10 KB) — tipos: RSAPublicKey, HashAlgorithm, MaskGenAlgorithm, RSAES_OAEP_params
- `rfc4073.py` (2 KB) — tipos: ContentCollection, ContentWithAttributes
- `rfc4108.py` (10 KB) — tipos: HardwareSerialEntry, HardwareModules, CommunityIdentifier, PreferredPackageIdentifier
- `rfc4210.py` (28 KB) — tipos: KeyIdentifier, CMPCertificate, OOBCert, CertAnnContent
- `rfc4211.py` (12 KB) — tipos: SinglePubInfo, UTF8Pairs, PKMACValue, POPOSigningKeyInput
- `rfc4334.py` (2 KB) — tipos: SSID, SSIDList
- `rfc4357.py` (15 KB) — tipos: Gost28147_89_ParamSet, Gost28147_89_BlobParameters, Gost28147_89_MAC, Gost28147_89_Key
- `rfc4387.py` (0 KB) — (sem cabeçalho)
- `rfc4476.py` (2 KB) — tipos: ACUserNotice, ACPSuri, AcPolicyId, PolicyInformation
- `rfc4490.py` (3 KB) — tipos: Gost28147_89_KeyWrapParameters, GostR3410_TransportParameters, GostR3410_KeyTransport, GostR3410_94_Signature
- `rfc4491.py` (1 KB) — (sem cabeçalho)
- `rfc4683.py` (2 KB) — tipos: HashContent, SIM, EncryptedPEPSI
- `rfc4985.py` (1 KB) — tipos: SRVName
- `rfc5035.py` (4 KB) — tipos: ESSCertIDv2, SigningCertificateV2
- `rfc5083.py` (2 KB) — tipos: AuthEnvelopedData
- `rfc5084.py` (3 KB) — tipos: AES_CCM_ICVlen, AES_GCM_ICVlen, CCMParameters, GCMParameters
- `rfc5126.py` (15 KB) — tipos: OtherHashValue, OtherHashAlgAndValue, OtherHash, OtherCertID
- `rfc5208.py` (1 KB) — tipos: KeyEncryptionAlgorithms, PrivateKeyAlgorithms, EncryptedData, EncryptedPrivateKeyInfo
- `rfc5275.py` (11 KB) — tipos: Certificates, GLInfo, GLOwnerInfo, GLAdministration
- `rfc5280.py` (50 KB) — tipos: TerminalType, Extension, Extensions, UnformattedPostalAddress
- `rfc5480.py` (5 KB) — tipos: ECParameters
- `rfc5636.py` (2 KB) — tipos: UserKey, Timeout, BlinedCertificateHash, PartiallySignedCertificateHash
- `rfc5639.py` (1 KB) — (sem cabeçalho)
- `rfc5649.py` (1 KB) — tipos: AlgorithmIdentifier
- `rfc5652.py` (21 KB) — tipos: AttCertVersionV1, AttributeCertificateInfoV1, AttributeCertificateV1, AttributeValue
- `rfc5697.py` (2 KB) — tipos: SCVPIssuerSerial, SCVPCertID, OtherCertificates
- `rfc5751.py` (3 KB) — tipos: SMIMECapability, SMIMECapabilities, SMIMECapabilitiesParametersForRC2CBC, SMIMEEncryptionKeyPreference
- `rfc5752.py` (1 KB) — tipos: SignAttrsHash, MultipleSignatures
- `rfc5753.py` (4 KB) — tipos: IV, CBCParameter, KeyWrapAlgorithm, ECC_CMS_SharedInfo
- `rfc5755.py` (12 KB) — tipos: AttCertVersion, IssuerSerial, ObjectDigestInfo, Holder
- `rfc5913.py` (1 KB) — tipos: AuthorityClearanceConstraints
- `rfc5914.py` (4 KB) — tipos: CertPolicyFlags, CertPathControls, TrustAnchorTitle, TrustAnchorInfoVersion
- `rfc5915.py` (1 KB) — tipos: ECPrivateKey
- `rfc5916.py` (1 KB) — (sem cabeçalho)
- `rfc5917.py` (1 KB) — tipos: DirectoryString
- `rfc5924.py` (0 KB) — (sem cabeçalho)
- `rfc5934.py` (23 KB) — tipos: TAMPVersion, TerseOrVerbose, HardwareSerialEntry, HardwareModules
- `rfc5940.py` (2 KB) — tipos: SCVPReqRes
- `rfc5958.py` (3 KB) — tipos: KeyEncryptionAlgorithmIdentifier, PrivateKeyAlgorithmIdentifier, EncryptedData, EncryptedPrivateKeyInfo
- `rfc5990.py` (5 KB) — tipos: NullParms, Camellia_KeyWrappingScheme, DataEncapsulationMechanism, KDF2_HashFunction
- `rfc6010.py` (2 KB) — tipos: AttrConstraint, AttrConstraintList, ContentTypeGeneration, ContentTypeConstraint
- `rfc6019.py` (1 KB) — tipos: BinaryTime, BinarySigningTime
- `rfc6031.py` (12 KB) — tipos: at_pskc_manufacturer, at_pskc_serialNo, at_pskc_model, at_pskc_issueNo
- `rfc6032.py` (2 KB) — tipos: ContentDecryptKeyID, EncryptedKeyPackage
- `rfc6120.py` (1 KB) — tipos: XmppAddr
- `rfc6170.py` (0 KB) — (sem cabeçalho)
- `rfc6187.py` (0 KB) — (sem cabeçalho)
- `rfc6210.py` (1 KB) — tipos: MD5_XOR_EXPERIMENT
- `rfc6211.py` (2 KB) — tipos: CMSAlgorithmProtection
- `rfc6402.py` (17 KB) — tipos: ChangeSubjectName, AttributeValue, CMCStatus, PendInfo
- `rfc6482.py` (2 KB) — tipos: ASID, IPAddress, ROAIPAddress, ROAIPAddressFamily
- `rfc6486.py` (2 KB) — tipos: FileAndHash, Manifest
- `rfc6487.py` (0 KB) — (sem cabeçalho)
- `rfc6664.py` (4 KB) — tipos: RSAKeySize, RSAKeyCapabilities, RsaSsa_Pss_sig_caps, DSAKeySize
- `rfc6955.py` (3 KB) — tipos: DhSigStatic
- `rfc6960.py` (8 KB) — tipos: CertID, SingleResponse, ResponderID, ResponseData
- `rfc7030.py` (1 KB) — tipos: AsymmetricDecryptKeyIdentifier, AttrOrOID, CsrAttrs
- `rfc7191.py` (7 KB) — tipos: AttributeValue, AttributeValues, SingleAttribute, SIREntityNameType
- `rfc7229.py` (1 KB) — (sem cabeçalho)
- `rfc7292.py` (8 KB) — tipos: AttributeType, AttributeValue, AttributeValues, CMSSingleAttribute
- `rfc7296.py` (1 KB) — tipos: CertificateOrCRL, CertificateBundle
- `rfc7508.py` (2 KB) — tipos: Algorithm, HeaderFieldStatus, HeaderFieldName, HeaderFieldValue
- `rfc7585.py` (1 KB) — tipos: NAIRealm
- `rfc7633.py` (1 KB) — tipos: Features
- `rfc7773.py` (1 KB) — tipos: AuthenticationContext, AuthenticationContexts
- `rfc7894.py` (3 KB) — tipos: DirectoryString
- `rfc7906.py` (18 KB) — tipos: KeyProvinceV2, ShortTitle, Manifest, KeyAlgorithm
- `rfc7914.py` (1 KB) — tipos: Scrypt_params
- `rfc8017.py` (4 KB) — tipos: DigestAlgorithm, HashAlgorithm, MaskGenAlgorithm, PSourceAlgorithm
- `rfc8018.py` (6 KB) — tipos: PBEParameter, PBES2_params, PBMAC1_params, PBKDF2_params
- `rfc8103.py` (1 KB) — tipos: AEADChaCha20Poly1305Nonce
- `rfc8209.py` (0 KB) — (sem cabeçalho)
- `rfc8226.py` (4 KB) — tipos: JWTClaimName, JWTClaimNames, JWTClaimPermittedValues, JWTClaimPermittedValuesList
- `rfc8358.py` (1 KB) — (sem cabeçalho)
- `rfc8360.py` (1 KB) — (sem cabeçalho)
- `rfc8398.py` (1 KB) — tipos: SmtpUTF8Mailbox
- `rfc8410.py` (1 KB) — tipos: SignatureAlgorithmIdentifier, KeyEncryptionAlgorithmIdentifier, CurvePrivateKey
- `rfc8418.py` (1 KB) — tipos: KeyEncryptionAlgorithmIdentifier, KeyWrapAlgorithmIdentifier
- `rfc8419.py` (2 KB) — tipos: ShakeOutputLen
- `rfc8479.py` (1 KB) — tipos: ValidationParams
- `rfc8494.py` (2 KB) — tipos: AlgorithmID_ShortForm, ContentType_ShortForm, CompressedContentInfo, CompressionAlgorithmIdentifier
- `rfc8520.py` (1 KB) — tipos: MUDURLSyntax, MUDsignerSyntax
- `rfc8619.py` (1 KB) — (sem cabeçalho)
- `rfc8649.py` (1 KB) — tipos: HashedRootKey
- `rfc8692.py` (2 KB) — (sem cabeçalho)
- `rfc8696.py` (3 KB) — tipos: PreSharedKeyIdentifier, KeyTransRecipientInfos, KeyTransPSKRecipientInfo, KeyAgreePSKRecipientInfo
- `rfc8702.py` (3 KB) — tipos: KMACwithSHAKE128_params, KMACwithSHAKE256_params
- `rfc8708.py` (1 KB) — tipos: HSS_LMS_HashSig_PublicKey
- `rfc8769.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pycparser/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `_ast_gen.py` (11 KB) — tipos: ASTCodeGenerator, NodeCfg, Node, NodeVisitor
- `ast_transforms.py` (6 KB) — (sem cabeçalho)
- `c_ast.py` (32 KB) — tipos: Node, NodeVisitor, ArrayDecl, ArrayRef
- `c_generator.py` (20 KB) — tipos: CGenerator
- `c_lexer.py` (25 KB) — tipos: _Token, CLexer, _RegexAction, _RegexRule
- `c_parser.py` (88 KB) — tipos: Coord, ParseError, CParser, _TokenStream

### `nuvem_mcp_hub/.venv/Lib/site-packages/pydantic/`
- `__init__.py` (16 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pydantic/_internal/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_config.py` (15 KB) — tipos: ConfigWrapper, ConfigWrapperStack
- `_contextlib.py` (4 KB) — tipos: _GeneratorContextManager
- `_core_metadata.py` (5 KB) — tipos: CoreMetadata
- `_core_utils.py` (6 KB) — (sem cabeçalho)
- `_dataclasses.py` (13 KB) — (sem cabeçalho)
- `_decorators.py` (35 KB) — tipos: ValidatorDecoratorInfo, FieldValidatorDecoratorInfo, RootValidatorDecoratorInfo, FieldSerializerDecoratorInfo
- `_decorators_v1.py` (6 KB) — tipos: V1OnlyValueValidator, V1ValidatorWithValues, V1ValidatorWithValuesKwOnly, V1ValidatorWithKwargs
- `_discriminated_union.py` (27 KB) — tipos: MissingDefinitionForUnionRef, _ApplyInferredDiscriminator
- `_docs_extraction.py` (5 KB) — tipos: DocstringVisitor
- `_fields.py` (40 KB) — tipos: PydanticMetadata, PydanticExtraInfo, ModelNamespaceInfo
- `_forward_ref.py` (1 KB) — tipos: PydanticRecursiveRef
- `_generate_schema.py` (142 KB) — tipos: InvalidSchemaError, GenerateSchema, _Definitions, _FieldNameStack
- `_generics.py` (24 KB) — tipos: LimitedDict, PydanticGenericMetadata
- `_git.py` (1 KB) — (sem cabeçalho)
- `_import_utils.py` (0 KB) — (sem cabeçalho)
- `_known_annotated_metadata.py` (17 KB) — (sem cabeçalho)
- `_mock_val_ser.py` (9 KB) — tipos: AttemptRebuild, MockCoreSchema, MockValSer
- `_model_construction.py` (36 KB) — tipos: _ModelNamespaceDict, ModelMetaclass, _DeprecatedFieldDescriptor, _PydanticWeakRef
- `_namespace_utils.py` (13 KB) — tipos: NamespacesTuple, LazyLocalNamespace, NsResolver
- `_repr.py` (5 KB) — tipos: PlainRepr, Representation
- `_schema_gather.py` (2 KB) — tipos: GatherResult
- `_schema_generation_shared.py` (5 KB) — tipos: GenerateJsonSchemaHandler, CallbackGetCoreSchemaHandler
- `_serializers.py` (2 KB) — (sem cabeçalho)
- `_signature.py` (7 KB) — tipos: _HAS_DEFAULT_FACTORY_CLASS
- `_type_refs.py` (4 KB) — (sem cabeçalho)
- `_typing_extra.py` (21 KB) — (sem cabeçalho)
- `_utils.py` (15 KB) — tipos: ValueItems, SafeGetItemProxy, deprecated_instance_property
- `_validate_call.py` (5 KB) — tipos: ValidateCallWrapper
- `_validators.py` (20 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pydantic/`
- `_migration.py` (12 KB) — (sem cabeçalho)
- `alias_generators.py` (2 KB) — (sem cabeçalho)
- `aliases.py` (5 KB) — tipos: AliasPath, AliasChoices, AliasGenerator
- `annotated_handlers.py` (4 KB) — tipos: GetJsonSchemaHandler, GetCoreSchemaHandler
- `class_validators.py` (0 KB) — (sem cabeçalho)
- `color.py` (21 KB) — tipos: RGBA, Color
- `config.py` (44 KB) — tipos: ConfigDict
- `dataclasses.py` (18 KB) — (sem cabeçalho)
- `datetime_parse.py` (0 KB) — (sem cabeçalho)
- `decorator.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pydantic/deprecated/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `class_validators.py` (10 KB) — (sem cabeçalho)
- `config.py` (3 KB) — tipos: _ConfigMetaclass, BaseConfig, _ExtraMeta, Extra
- `copy_internals.py` (7 KB) — (sem cabeçalho)
- `decorator.py` (11 KB) — tipos: ValidatedFunction
- `json.py` (5 KB) — (sem cabeçalho)
- `parse.py` (2 KB) — tipos: Protocol
- `tools.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pydantic/`
- `env_settings.py` (0 KB) — (sem cabeçalho)
- `error_wrappers.py` (0 KB) — (sem cabeçalho)
- `errors.py` (6 KB) — tipos: PydanticErrorMixin, PydanticUserError, PydanticUndefinedAnnotation, PydanticImportError

### `nuvem_mcp_hub/.venv/Lib/site-packages/pydantic/experimental/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `arguments_schema.py` (2 KB) — (sem cabeçalho)
- `missing_sentinel.py` (1 KB) — (sem cabeçalho)
- `pipeline.py` (24 KB) — tipos: _ValidateAs, _ValidateAsDefer, _Transform, _PipelineOr

### `nuvem_mcp_hub/.venv/Lib/site-packages/pydantic/`
- `fields.py` (86 KB) — tipos: _FromFieldInfoInputs, _FieldInfoAsDict, FieldInfo, _EmptyKwargs
- `functional_serializers.py` (18 KB) — tipos: PlainSerializer, WrapSerializer
- `functional_validators.py` (32 KB) — tipos: AfterValidator, BeforeValidator, PlainValidator, WrapValidator
- `generics.py` (0 KB) — (sem cabeçalho)
- `json.py` (0 KB) — (sem cabeçalho)
- `json_schema.py` (141 KB) — tipos: PydanticJsonSchemaWarning, _DefinitionsRemapping, GenerateJsonSchema, WithJsonSchema
- `main.py` (90 KB) — tipos: BaseModel
- `mypy.py` (63 KB) — tipos: PydanticPlugin, PydanticPluginConfig, PydanticModelField, PydanticModelClassVar
- `networks.py` (43 KB) — tipos: Model, Model, UrlConstraints, _BaseUrl
- `parse.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pydantic/plugin/`
- `__init__.py` (7 KB) — tipos: SchemaTypePath, PydanticPluginProtocol, BaseValidateHandlerProtocol, ValidatePythonHandlerProtocol
- `_loader.py` (2 KB) — (sem cabeçalho)
- `_schema_validator.py` (6 KB) — tipos: PluggableSchemaValidator

### `nuvem_mcp_hub/.venv/Lib/site-packages/pydantic/`
- `root_model.py` (9 KB) — tipos: RootModel
- `schema.py` (0 KB) — (sem cabeçalho)
- `tools.py` (0 KB) — (sem cabeçalho)
- `type_adapter.py` (36 KB) — tipos: TypeAdapter
- `types.py` (108 KB) — tipos: Strict, Model, Model, Model
- `typing.py` (0 KB) — (sem cabeçalho)
- `utils.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pydantic/v1/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `_hypothesis_plugin.py` (14 KB) — (sem cabeçalho)
- `annotated_types.py` (3 KB) — (sem cabeçalho)
- `class_validators.py` (14 KB) — tipos: Validator, ValidatorGroup
- `color.py` (16 KB) — tipos: RGBA, Color
- `config.py` (6 KB) — tipos: Extra, BaseConfig
- `dataclasses.py` (18 KB) — tipos: M, DataclassProxy
- `datetime_parse.py` (8 KB) — (sem cabeçalho)
- `decorator.py` (10 KB) — tipos: ValidatedFunction
- `env_settings.py` (14 KB) — tipos: SettingsError, BaseSettings, InitSettingsSource, EnvSettingsSource
- `error_wrappers.py` (5 KB) — tipos: ErrorWrapper, ValidationError
- `errors.py` (17 KB) — tipos: PydanticErrorMixin, PydanticTypeError, PydanticValueError, ConfigError
- `fields.py` (49 KB) — tipos: UndefinedType, FieldInfo, ModelField, ModelPrivateAttr
- `generics.py` (17 KB) — tipos: GenericModel
- `json.py` (3 KB) — (sem cabeçalho)
- `main.py` (45 KB) — tipos: ModelMetaclass, BaseModel
- `mypy.py` (38 KB) — tipos: PydanticPlugin, PydanticPluginConfig, PydanticModelTransformer, PydanticModelField
- `networks.py` (22 KB) — tipos: AnyUrl, AnyHttpUrl, HttpUrl, FileUrl
- `parse.py` (2 KB) — tipos: Protocol
- `schema.py` (47 KB) — tipos: SkipField
- `tools.py` (3 KB) — (sem cabeçalho)
- `types.py` (35 KB) — tipos: ConstrainedNumberMeta, ConstrainedInt, ConstrainedFloat, ConstrainedBytes
- `typing.py` (20 KB) — (sem cabeçalho)
- `utils.py` (25 KB) — tipos: PyObjectStr, Representation, GetterDict, ValueItems
- `validators.py` (22 KB) — tipos: IfConfig
- `version.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/pydantic/`
- `validate_call_decorator.py` (5 KB) — (sem cabeçalho)
- `validators.py` (0 KB) — (sem cabeçalho)
- `version.py` (4 KB) — (sem cabeçalho)
- `warnings.py` (5 KB) — tipos: PydanticDeprecationWarning, PydanticDeprecatedSince20, PydanticDeprecatedSince26, PydanticDeprecatedSince29

### `nuvem_mcp_hub/.venv/Lib/site-packages/pydantic_core/`
- `__init__.py` (6 KB) — tipos: ErrorDetails, InitErrorDetails, ErrorTypeInfo, MultiHostHost
- `core_schema.py` (177 KB) — tipos: CoreConfig, SerializationInfo, FieldSerializationInfo, ValidationInfo

### `nuvem_mcp_hub/.venv/Lib/site-packages/requests/`
- `__init__.py` (6 KB) — (sem cabeçalho)
- `__version__.py` (0 KB) — (sem cabeçalho)
- `_internal_utils.py` (2 KB) — (sem cabeçalho)
- `_types.py` (6 KB) — tipos: SupportsRead, SupportsItems
- `adapters.py` (27 KB) — tipos: BaseAdapter, HTTPAdapter
- `api.py` (7 KB) — (sem cabeçalho)
- `auth.py` (12 KB) — tipos: AuthBase, HTTPBasicAuth, HTTPProxyAuth, HTTPDigestAuth
- `certs.py` (0 KB) — (sem cabeçalho)
- `compat.py` (2 KB) — (sem cabeçalho)
- `cookies.py` (21 KB) — tipos: MockRequest, MockResponse, CookieConflictError, RequestsCookieJar
- `exceptions.py` (4 KB) — tipos: RequestException, InvalidJSONError, JSONDecodeError, HTTPError
- `help.py` (4 KB) — (sem cabeçalho)
- `hooks.py` (1 KB) — (sem cabeçalho)
- `models.py` (41 KB) — tipos: RequestEncodingMixin, RequestHooksMixin, Request, PreparedRequest
- `packages.py` (1 KB) — (sem cabeçalho)
- `sessions.py` (33 KB) — tipos: SessionRedirectMixin, Session
- `status_codes.py` (4 KB) — (sem cabeçalho)
- `structures.py` (4 KB) — tipos: CaseInsensitiveDict, LookupDict
- `utils.py` (35 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/rustworkx/`
- `__init__.py` (108 KB) — tipos: PyDAG

### `nuvem_mcp_hub/.venv/Lib/site-packages/rustworkx/generators/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/rustworkx/`
- `visit.py` (5 KB) — tipos: StopSearch, PruneSearch, BFSVisitor, DFSVisitor

### `nuvem_mcp_hub/.venv/Lib/site-packages/rustworkx/visualization/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `graphviz.py` (8 KB) — (sem cabeçalho)
- `matplotlib.py` (40 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/`
- `__config__.py` (6 KB) — tipos: DisplayModes
- `__init__.py` (5 KB) — (sem cabeçalho)
- `_distributor_init.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_external/`
- `_array_api_compat_vendor.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_external/array_api_compat/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_internal.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_external/array_api_compat/common/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_aliases.py` (19 KB) — tipos: UniqueAllResult, UniqueCountsResult, UniqueInverseResult
- `_fft.py` (5 KB) — (sem cabeçalho)
- `_helpers.py` (33 KB) — tipos: _ClsToXPInfo, _dask_device
- `_linalg.py` (7 KB) — tipos: EighResult, EigResult, QRResult, SlogdetResult
- `_typing.py` (5 KB) — tipos: JustInt, JustFloat, JustComplex, NestedSequence

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_external/array_api_compat/cupy/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_aliases.py` (6 KB) — (sem cabeçalho)
- `_info.py` (10 KB) — tipos: __array_namespace_info__
- `_typing.py` (1 KB) — (sem cabeçalho)
- `fft.py` (1 KB) — (sem cabeçalho)
- `linalg.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_external/array_api_compat/dask/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_external/array_api_compat/dask/array/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_aliases.py` (11 KB) — (sem cabeçalho)
- `_info.py` (12 KB) — tipos: __array_namespace_info__
- `fft.py` (0 KB) — (sem cabeçalho)
- `linalg.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_external/array_api_compat/numpy/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_aliases.py` (6 KB) — (sem cabeçalho)
- `_info.py` (11 KB) — tipos: __array_namespace_info__
- `_typing.py` (1 KB) — (sem cabeçalho)
- `fft.py` (1 KB) — (sem cabeçalho)
- `linalg.py` (7 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_external/array_api_compat/torch/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_aliases.py` (33 KB) — (sem cabeçalho)
- `_info.py` (12 KB) — tipos: __array_namespace_info__
- `_typing.py` (0 KB) — (sem cabeçalho)
- `fft.py` (2 KB) — (sem cabeçalho)
- `linalg.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_external/array_api_extra/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_delegation.py` (38 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_external/array_api_extra/_lib/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_at.py` (15 KB) — tipos: _AtOp, Undef, at
- `_backends.py` (2 KB) — tipos: Backend
- `_funcs.py` (26 KB) — (sem cabeçalho)
- `_lazy.py` (14 KB) — (sem cabeçalho)
- `_testing.py` (10 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_external/array_api_extra/_lib/_utils/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_compat.py` (2 KB) — (sem cabeçalho)
- `_helpers.py` (20 KB) — tipos: _AutoJITWrapper
- `_typing.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_external/array_api_extra/`
- `testing.py` (20 KB) — tipos: Deprecated, CountingDaskScheduler

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_external/cobyqa/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `framework.py` (39 KB) — tipos: TrustRegion
- `main.py` (58 KB) — (sem cabeçalho)
- `models.py` (51 KB) — tipos: Interpolation, Quadratic, Models
- `problem.py` (41 KB) — tipos: ObjectiveFunction, BoundConstraints, LinearConstraints, NonlinearConstraints
- `settings.py` (4 KB) — tipos: ExitStatus, Options, Constants

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_external/cobyqa/subsolvers/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `geometry.py` (14 KB) — (sem cabeçalho)
- `optim.py` (46 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_external/cobyqa/utils/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `exceptions.py` (0 KB) — tipos: MaxEvalError, TargetSuccess, CallbackSuccess, FeasibleSuccess
- `math.py` (2 KB) — (sem cabeçalho)
- `versions.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_external/packaging_version/`
- `_structures.py` (1 KB) — tipos: InfinityType, NegativeInfinityType
- `version.py` (17 KB) — tipos: _Version, InvalidVersion, _BaseVersion, Version

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_external/pyprima/`
- `__init__.py` (8 KB) — tipos: ConstraintType

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_external/pyprima/cobyla/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `cobyla.py` (22 KB) — tipos: COBYLAResult
- `cobylb.py` (41 KB) — (sem cabeçalho)
- `geometry.py` (11 KB) — (sem cabeçalho)
- `initialize.py` (9 KB) — (sem cabeçalho)
- `trustregion.py` (25 KB) — (sem cabeçalho)
- `update.py` (14 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_external/pyprima/common/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_bounds.py` (2 KB) — (sem cabeçalho)
- `_linear_constraints.py` (2 KB) — (sem cabeçalho)
- `_nonlinear_constraints.py` (2 KB) — (sem cabeçalho)
- `_project.py` (8 KB) — (sem cabeçalho)
- `checkbreak.py` (3 KB) — (sem cabeçalho)
- `consts.py` (1 KB) — (sem cabeçalho)
- `evaluate.py` (3 KB) — (sem cabeçalho)
- `history.py` (1 KB) — (sem cabeçalho)
- `infos.py` (1 KB) — (sem cabeçalho)
- `linalg.py` (14 KB) — (sem cabeçalho)
- `message.py` (10 KB) — (sem cabeçalho)
- `powalg.py` (7 KB) — (sem cabeçalho)
- `preproc.py` (14 KB) — (sem cabeçalho)
- `present.py` (0 KB) — (sem cabeçalho)
- `ratio.py` (2 KB) — (sem cabeçalho)
- `redrho.py` (1 KB) — (sem cabeçalho)
- `selectx.py` (14 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_lib/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_array_api.py` (45 KB) — tipos: _XPSphinxCapability
- `_array_api_docs_tables.py` (11 KB) — tipos: BackendSupportStatus
- `_array_api_no_0d.py` (4 KB) — (sem cabeçalho)
- `_array_api_override.py` (6 KB) — tipos: _ArrayClsInfo
- `_bunch.py` (8 KB) — (sem cabeçalho)
- `_ccallback.py` (7 KB) — tipos: CData, LowLevelCallable
- `_disjoint_set.py` (6 KB) — tipos: DisjointSet
- `_docscrape.py` (24 KB) — tipos: Reader, ParseError, NumpyDocString, FunctionDoc
- `_elementwise_iterative_method.py` (15 KB) — (sem cabeçalho)
- `_gcutils.py` (2 KB) — tipos: ReferenceError
- `_public_api.py` (2 KB) — (sem cabeçalho)
- `_sparse.py` (1 KB) — tipos: SparseABC
- `_testutils.py` (13 KB) — tipos: FPUModeChangeWarning, PytestTester, _TestPythranFunc

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_lib/_uarray/`
- `__init__.py` (5 KB) — (sem cabeçalho)
- `_backend.py` (21 KB) — tipos: Dispatchable

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_lib/`
- `_util.py` (47 KB) — tipos: _FunctionWrapper, _ScalarFunctionWrapper, MapWrapper, _RichResult
- `deprecation.py` (10 KB) — tipos: _DeprecationHelperStr
- `doccer.py` (11 KB) — tipos: Decorator

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_lib/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test__gcutils.py` (3 KB) — (sem cabeçalho)
- `test__testutils.py` (1 KB) — (sem cabeçalho)
- `test__util.py` (23 KB) — tipos: TestValidateInt, TestRenameParameter, TestContainsNaN, TestTransitionToRNG
- `test_array_api.py` (16 KB) — tipos: TestArrayAPI
- `test_bunch.py` (6 KB) — tipos: TestMakeTupleBunch
- `test_ccallback.py` (6 KB) — (sem cabeçalho)
- `test_config.py` (1 KB) — tipos: TestSciPyConfigs
- `test_deprecation.py` (0 KB) — (sem cabeçalho)
- `test_doccer.py` (4 KB) — (sem cabeçalho)
- `test_import_cycles.py` (1 KB) — (sem cabeçalho)
- `test_public_api.py` (18 KB) — (sem cabeçalho)
- `test_scipy_version.py` (1 KB) — (sem cabeçalho)
- `test_warnings.py` (5 KB) — tipos: ParseCall, FindFuncs
- `test_xp_capabilities.py` (2 KB) — tipos: A, B

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/_lib/`
- `uarray.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/cluster/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/cluster/hierarchy/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `_hierarchy_impl.py` (155 KB) — tipos: ClusterWarning, ClusterNode

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/cluster/hierarchy/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `hierarchy_test_data.py` (7 KB) — (sem cabeçalho)
- `test_disjoint_set.py` (6 KB) — (sem cabeçalho)
- `test_hierarchy.py` (51 KB) — tipos: eager, TestLinkage, TestInconsistent, TestCopheneticDistance

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/cluster/vq/`
- `__init__.py` (4 KB) — (sem cabeçalho)
- `_vq_impl.py` (28 KB) — tipos: ClusterError

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/cluster/vq/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_vq.py` (19 KB) — tipos: TestWhiten, TestVq, TestKMeans

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/`
- `conftest.py` (31 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/constants/`
- `__init__.py` (15 KB) — (sem cabeçalho)
- `_codata.py` (200 KB) — tipos: ConstantWarning
- `_constants.py` (11 KB) — (sem cabeçalho)
- `codata.py` (1 KB) — (sem cabeçalho)
- `constants.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/constants/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_codata.py` (3 KB) — (sem cabeçalho)
- `test_constants.py` (4 KB) — tipos: TestConvertTemperature, TestLambdaToNu, TestNuToLambda

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/datasets/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `_download_all.py` (2 KB) — (sem cabeçalho)
- `_fetchers.py` (7 KB) — (sem cabeçalho)
- `_registry.py` (1 KB) — (sem cabeçalho)
- `_utils.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/datasets/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_data.py` (4 KB) — tipos: TestDatasets

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/differentiate/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_differentiate.py` (52 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/differentiate/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_differentiate.py` (28 KB) — tipos: TestDerivative, JacobianHessianTest, TestJacobian, TestHessian

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/fft/`
- `__init__.py` (4 KB) — (sem cabeçalho)
- `_backend.py` (7 KB) — tipos: _ScipyBackend
- `_basic.py` (64 KB) — (sem cabeçalho)
- `_basic_backend.py` (7 KB) — (sem cabeçalho)
- `_debug_backends.py` (1 KB) — tipos: NumPyBackend, EchoBackend

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/fft/_duccfft/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `basic.py` (9 KB) — (sem cabeçalho)
- `helper.py` (7 KB) — (sem cabeçalho)
- `LICENSE.md` (1 KB) — (sem cabeçalho)
- `realtransforms.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/fft/_duccfft/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_basic.py` (36 KB) — tipos: _TestFFTBase, TestLongDoubleFFT, TestDoubleFFT, TestSingleFFT
- `test_real_transforms.py` (17 KB) — tipos: TestDCT, Test_DCTN_IDCTN

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/fft/`
- `_fftlog.py` (8 KB) — (sem cabeçalho)
- `_fftlog_backend.py` (5 KB) — (sem cabeçalho)
- `_helper.py` (12 KB) — (sem cabeçalho)
- `_realtransforms.py` (29 KB) — (sem cabeçalho)
- `_realtransforms_backend.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/fft/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `mock_backend.py` (3 KB) — tipos: _MockFunction
- `test_backend.py` (4 KB) — (sem cabeçalho)
- `test_basic.py` (23 KB) — tipos: TestFFT, TestFFTThreadSafe, TestIRFFTN
- `test_fftlog.py` (8 KB) — (sem cabeçalho)
- `test_helper.py` (20 KB) — tipos: TestNextFastLen, TestPrevFastLen, Test_init_nd_shape_and_axes, TestFFTShift
- `test_multithreading.py` (2 KB) — (sem cabeçalho)
- `test_real_transforms.py` (9 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/fftpack/`
- `__init__.py` (3 KB) — (sem cabeçalho)
- `_basic.py` (13 KB) — (sem cabeçalho)
- `_helper.py` (3 KB) — (sem cabeçalho)
- `_pseudo_diffs.py` (16 KB) — (sem cabeçalho)
- `_realtransforms.py` (19 KB) — (sem cabeçalho)
- `basic.py` (1 KB) — (sem cabeçalho)
- `helper.py` (1 KB) — (sem cabeçalho)
- `pseudo_diffs.py` (1 KB) — (sem cabeçalho)
- `realtransforms.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/fftpack/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_basic.py` (31 KB) — tipos: _TestFFTBase, TestDoubleFFT, TestSingleFFT, TestFloat16FFT
- `test_helper.py` (2 KB) — tipos: TestFFTShift, TestFFTFreq, TestRFFTFreq
- `test_import.py` (1 KB) — tipos: TestFFTPackImport
- `test_pseudo_diffs.py` (14 KB) — tipos: TestDiff, TestTilbert, TestITilbert, TestHilbert
- `test_real_transforms.py` (25 KB) — tipos: TestComplex, _TestDCTBase, _TestDCTIBase, _TestDCTIIBase

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/integrate/`
- `__init__.py` (4 KB) — (sem cabeçalho)
- `_bvp.py` (42 KB) — tipos: BVPResult
- `_cubature.py` (26 KB) — tipos: CubatureRegion, CubatureResult, _VariableTransform, _InfiniteLimitsTransform

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/integrate/_ivp/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `base.py` (11 KB) — tipos: OdeSolver, DenseOutput, ConstantDenseOutput
- `bdf.py` (18 KB) — tipos: BDF, BdfDenseOutput
- `common.py` (16 KB) — tipos: OdeSolution
- `dop853_coefficients.py` (7 KB) — (sem cabeçalho)
- `ivp.py` (32 KB) — tipos: OdeResult
- `lsoda.py` (10 KB) — tipos: LSODA, LsodaDenseOutput
- `radau.py` (20 KB) — tipos: Radau, RadauDenseOutput
- `rk.py` (29 KB) — tipos: RungeKutta, RK23, RK45, DOP853

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/integrate/_ivp/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_ivp.py` (44 KB) — (sem cabeçalho)
- `test_rk.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/integrate/`
- `_lebedev.py` (261 KB) — (sem cabeçalho)
- `_ode.py` (51 KB) — tipos: ode, complex_ode, ode, complex_ode
- `_odepack_py.py` (11 KB) — tipos: ODEintWarning
- `_quad_vec.py` (22 KB) — tipos: LRUDict, SemiInfiniteFunc, DoubleInfiniteFunc, _Bunch
- `_quadpack_py.py` (55 KB) — tipos: IntegrationWarning, _RangeFunc, _OptFunc, _NQuad
- `_quadrature.py` (50 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/integrate/_rules/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_base.py` (18 KB) — tipos: Rule, FixedRule, NestedFixedRule, ProductNestedFixed
- `_gauss_kronrod.py` (8 KB) — tipos: GaussKronrodQuadrature
- `_gauss_legendre.py` (2 KB) — tipos: GaussLegendreQuadrature
- `_genz_malik.py` (7 KB) — tipos: GenzMalikCubature

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/integrate/`
- `_tanhsinh.py` (62 KB) — (sem cabeçalho)
- `dop.py` (0 KB) — (sem cabeçalho)
- `lsoda.py` (0 KB) — (sem cabeçalho)
- `odepack.py` (1 KB) — (sem cabeçalho)
- `quadpack.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/integrate/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test__quad_vec.py` (7 KB) — tipos: TestQuadVec
- `test_banded_ode_solvers.py` (9 KB) — (sem cabeçalho)
- `test_bvp.py` (20 KB) — (sem cabeçalho)
- `test_cubature.py` (38 KB) — tipos: TestCubature, TestCubatureProblems, TestRules, TestRulesQuadrature
- `test_integrate.py` (26 KB) — tipos: TestOdeint, TestODEClass, TestOde, TestComplexOde
- `test_quadpack.py` (30 KB) — tipos: TestCtypesQuad, TestMultivariateCtypesQuad, TestQuad, TestDblquad
- `test_quadrature.py` (32 KB) — tipos: TestFixedQuad, TestRomb, TestNewtonCotes, TestSimpson
- `test_tanhsinh.py` (46 KB) — tipos: TestTanhSinh, TestNSum

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/integrate/`
- `vode.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/interpolate/`
- `__init__.py` (4 KB) — (sem cabeçalho)
- `_bary_rational.py` (30 KB) — tipos: _BarycentricRational, AAA, FloaterHormannInterpolator
- `_bsplines.py` (99 KB) — tipos: _BSpline, BSpline
- `_cubic.py` (41 KB) — tipos: CubicHermiteSpline, PchipInterpolator, Akima1DInterpolator, CubicSpline
- `_fitpack2.py` (102 KB) — tipos: UnivariateSpline, InterpolatedUnivariateSpline, LSQUnivariateSpline, _BivariateSplineBase
- `_fitpack_impl.py` (29 KB) — (sem cabeçalho)
- `_fitpack_py.py` (33 KB) — (sem cabeçalho)
- `_fitpack_repro.py` (52 KB) — tipos: F, Fperiodic, Bunch
- `_interpolate.py` (99 KB) — tipos: interp2d, interp1d, _PPolyBase, _PPoly
- `_ndbspline.py` (18 KB) — tipos: NdBSpline
- `_ndgriddata.py` (13 KB) — tipos: NearestNDInterpolator
- `_pade.py` (2 KB) — (sem cabeçalho)
- `_polyint.py` (40 KB) — tipos: _Interpolator1D, _Interpolator1DWithDerivatives, KroghInterpolator, BarycentricInterpolator
- `_rbf.py` (12 KB) — tipos: Rbf
- `_rbfinterp.py` (20 KB) — tipos: RBFInterpolator
- `_rbfinterp_common.py` (1 KB) — (sem cabeçalho)
- `_rbfinterp_np.py` (3 KB) — (sem cabeçalho)
- `_rbfinterp_xp.py` (8 KB) — (sem cabeçalho)
- `_regrid.py` (42 KB) — tipos: PackedMatrix, F
- `_rgi.py` (34 KB) — tipos: RegularGridInterpolator
- `dfitpack.py` (1 KB) — (sem cabeçalho)
- `fitpack.py` (1 KB) — (sem cabeçalho)
- `fitpack2.py` (1 KB) — (sem cabeçalho)
- `interpnd.py` (1 KB) — (sem cabeçalho)
- `interpolate.py` (1 KB) — (sem cabeçalho)
- `ndgriddata.py` (1 KB) — (sem cabeçalho)
- `polyint.py` (1 KB) — (sem cabeçalho)
- `rbf.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/interpolate/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_bary_rational.py` (17 KB) — tipos: TestAAA, BatchFloaterHormann, TestFloaterHormann
- `test_bsplines.py` (159 KB) — tipos: TestBSpline, TestInsert, TestInterop, TestInterp
- `test_fitpack.py` (18 KB) — tipos: TestSmokeTests, TestSplev, TestSplder, TestSplint
- `test_fitpack2.py` (82 KB) — tipos: TestUnivariateSpline, TestLSQBivariateSpline, TestSmoothBivariateSpline, TestLSQSphereBivariateSpline
- `test_gil.py` (2 KB) — tipos: TestGIL
- `test_interpnd.py` (19 KB) — tipos: TestLinearNDInterpolation, TestEstimateGradients2DGlobal, TestCloughTocher2DInterpolator
- `test_interpolate.py` (111 KB) — tipos: TestInterp2D, TestInterp1D, TestLagrange, TestAkima1DInterpolator
- `test_ndgriddata.py` (11 KB) — tipos: TestGriddata, TestNearestNDInterpolator, TestNDInterpolators
- `test_pade.py` (4 KB) — (sem cabeçalho)
- `test_polyint.py` (38 KB) — tipos: TestKrogh, TestTaylor, TestBarycentric, TestPCHIP
- `test_rbf.py` (7 KB) — (sem cabeçalho)
- `test_rbfinterp.py` (21 KB) — tipos: _TestRBFInterpolator, TestRBFInterpolatorNeighborsNone, TestRBFInterpolatorNeighbors20, TestRBFInterpolatorNeighborsInf
- `test_rgi.py` (51 KB) — tipos: TestRegularGridInterpolator, MyValue, TestInterpN

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/io/`
- `__init__.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/io/_fast_matrix_market/`
- `__init__.py` (19 KB) — tipos: _TextToBytesWrapper

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/io/`
- `_fortran.py` (11 KB) — tipos: FortranEOFError, FortranFormattingError, FortranFile

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/io/_harwell_boeing/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_fortran_format_parser.py` (9 KB) — tipos: BadFortranFormat, IntFormat, ExpFormat, Token
- `hb.py` (21 KB) — tipos: MalformedHeader, LineOverflow, HBInfo, HBMatrixType

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/io/_harwell_boeing/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_fortran_format.py` (2 KB) — tipos: TestFortranFormatParser, TestIntFormat, TestExpFormat
- `test_hb.py` (3 KB) — tipos: TestHBReader, TestHBReadWrite

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/io/`
- `_idl.py` (27 KB) — tipos: Pointer, ObjectPointer, AttrDict
- `_mmio.py` (34 KB) — tipos: MMFile
- `_netcdf.py` (40 KB) — tipos: netcdf_file, netcdf_variable

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/io/arff/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_arffread.py` (27 KB) — tipos: ArffError, ParseArffError, Attribute, NominalAttribute
- `arffread.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/io/arff/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_arffread.py` (13 KB) — tipos: TestData, TestMissingData, TestNoData, TestHeader

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/io/`
- `harwell_boeing.py` (1 KB) — (sem cabeçalho)
- `idl.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/io/matlab/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `_byteordercodes.py` (2 KB) — (sem cabeçalho)
- `_mio.py` (15 KB) — (sem cabeçalho)
- `_mio4.py` (21 KB) — tipos: VarHeader4, VarReader4, MatFile4Reader, VarWriter4
- `_mio5.py` (35 KB) — tipos: MatFile5Reader, EmptyStructMarker, VarWriter5, MatFile5Writer
- `_mio5_params.py` (9 KB) — tipos: mat_struct, MatlabObject, MatlabFunction, MatlabOpaque
- `_miobase.py` (13 KB) — tipos: MatReadError, MatWriteError, MatReadWarning, MatWriteWarning
- `byteordercodes.py` (1 KB) — (sem cabeçalho)
- `mio.py` (1 KB) — (sem cabeçalho)
- `mio4.py` (1 KB) — (sem cabeçalho)
- `mio5.py` (1 KB) — (sem cabeçalho)
- `mio5_params.py` (1 KB) — (sem cabeçalho)
- `mio5_utils.py` (1 KB) — (sem cabeçalho)
- `mio_utils.py` (1 KB) — (sem cabeçalho)
- `miobase.py` (1 KB) — (sem cabeçalho)
- `streams.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/io/matlab/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_byteordercodes.py` (1 KB) — (sem cabeçalho)
- `test_mio.py` (51 KB) — (sem cabeçalho)
- `test_mio5_utils.py` (5 KB) — (sem cabeçalho)
- `test_mio_funcs.py` (1 KB) — (sem cabeçalho)
- `test_mio_utils.py` (2 KB) — (sem cabeçalho)
- `test_miobase.py` (1 KB) — (sem cabeçalho)
- `test_pathological.py` (1 KB) — (sem cabeçalho)
- `test_streams.py` (8 KB) — tipos: TestZlibInputStream

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/io/`
- `mmio.py` (1 KB) — (sem cabeçalho)
- `netcdf.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/io/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_fortran.py` (11 KB) — (sem cabeçalho)
- `test_idl.py` (21 KB) — tipos: TestIdict, TestScalars, TestCompressed, TestArrayDimensions
- `test_mmio.py` (30 KB) — tipos: TestMMIOArray, TestMMIOSparseCSR, TestMMIOReadLargeIntegers, TestMMIOCoordinate
- `test_netcdf.py` (20 KB) — (sem cabeçalho)
- `test_paths.py` (3 KB) — tipos: TestPaths
- `test_wavfile.py` (19 KB) — tipos: Nonseekable

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/io/`
- `wavfile.py` (31 KB) — tipos: WavFileWarning, SeekEmulatingReader, WAVE_FORMAT

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/linalg/`
- `__init__.py` (7 KB) — (sem cabeçalho)
- `_basic.py` (76 KB) — (sem cabeçalho)
- `_decomp.py` (65 KB) — (sem cabeçalho)
- `_decomp_cholesky.py` (17 KB) — (sem cabeçalho)
- `_decomp_cossin.py` (10 KB) — (sem cabeçalho)
- `_decomp_ldl.py` (13 KB) — (sem cabeçalho)
- `_decomp_lu.py` (13 KB) — (sem cabeçalho)
- `_decomp_polar.py` (4 KB) — (sem cabeçalho)
- `_decomp_qr.py` (17 KB) — (sem cabeçalho)
- `_decomp_qz.py` (17 KB) — (sem cabeçalho)
- `_decomp_schur.py` (12 KB) — (sem cabeçalho)
- `_decomp_svd.py` (19 KB) — (sem cabeçalho)
- `_expm_frechet.py` (13 KB) — (sem cabeçalho)
- `_matfuncs.py` (27 KB) — (sem cabeçalho)
- `_matfuncs_inv_ssq.py` (28 KB) — tipos: LogmRankWarning, LogmExactlySingularWarning, LogmNearlySingularWarning, LogmError
- `_matfuncs_sqrtm.py` (3 KB) — tipos: SqrtmError
- `_misc.py` (9 KB) — tipos: LinAlgWarning
- `_procrustes.py` (4 KB) — (sem cabeçalho)
- `_sketches.py` (7 KB) — (sem cabeçalho)
- `_solvers.py` (30 KB) — (sem cabeçalho)
- `_special_matrices.py` (42 KB) — (sem cabeçalho)
- `_testutils.py` (2 KB) — tipos: _FakeMatrix, _FakeMatrix2
- `basic.py` (1 KB) — (sem cabeçalho)
- `blas.py` (13 KB) — (sem cabeçalho)
- `decomp.py` (1 KB) — (sem cabeçalho)
- `decomp_cholesky.py` (1 KB) — (sem cabeçalho)
- `decomp_lu.py` (1 KB) — (sem cabeçalho)
- `decomp_qr.py` (1 KB) — (sem cabeçalho)
- `decomp_schur.py` (1 KB) — (sem cabeçalho)
- `decomp_svd.py` (1 KB) — (sem cabeçalho)
- `interpolative.py` (31 KB) — (sem cabeçalho)
- `lapack.py` (20 KB) — (sem cabeçalho)
- `matfuncs.py` (1 KB) — (sem cabeçalho)
- `misc.py` (1 KB) — (sem cabeçalho)
- `special_matrices.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/linalg/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_basic.py` (116 KB) — tipos: TestSolveBanded, TestSolveHBanded, TestSolve, TestSolveTriangular
- `test_batch.py` (33 KB) — tipos: TestBatch
- `test_blas.py` (41 KB) — tipos: TestFBLAS1Simple, TestFBLAS2Simple, TestFBLAS3Simple, TestBLAS3Symm
- `test_cython_abi.py` (4 KB) — (sem cabeçalho)
- `test_cython_blas.py` (5 KB) — tipos: TestBlasInt, TestDGEMM, TestWfuncPointers
- `test_cython_lapack.py` (2 KB) — tipos: TestLamch, TestBlasInt
- `test_cythonized_array_utils.py` (5 KB) — (sem cabeçalho)
- `test_decomp.py` (134 KB) — tipos: TestEigVals, TestEig, TestEigBanded, TestEigTridiagonal
- `test_decomp_cholesky.py` (17 KB) — tipos: TestCholesky, TestCholeskyBanded, TestOverwrite, TestChoFactor
- `test_decomp_cossin.py` (13 KB) — (sem cabeçalho)
- `test_decomp_ldl.py` (5 KB) — (sem cabeçalho)
- `test_decomp_lu.py` (13 KB) — tipos: TestLU, TestLUFactor, TestLUSolve
- `test_decomp_polar.py` (3 KB) — (sem cabeçalho)
- `test_decomp_update.py` (69 KB) — tipos: BaseQRdeltas, BaseQRdelete, TestQRdelete_f, TestQRdelete_F
- `test_deprecations.py` (7 KB) — (sem cabeçalho)
- `test_extending.py` (2 KB) — (sem cabeçalho)
- `test_fblas.py` (19 KB) — tipos: BaseAxpy, TestDaxpy, TestZaxpy, BaseScal
- `test_interpolative.py` (9 KB) — tipos: TestInterpolativeDecomposition
- `test_lapack.py` (139 KB) — tipos: TestFlapackSimple, TestLeastSquaresSolvers, TestRegression, TestDpotr
- `test_matfuncs.py` (46 KB) — tipos: TestSignM, TestLogM, TestSqrtM, TestFractionalMatrixPower
- `test_matmul_toeplitz.py` (4 KB) — tipos: TestMatmulToeplitz
- `test_procrustes.py` (9 KB) — tipos: TestOrthogonalProcrustes
- `test_sketches.py` (4 KB) — tipos: TestClarksonWoodruffTransform
- `test_solve_toeplitz.py` (5 KB) — (sem cabeçalho)
- `test_solvers.py` (35 KB) — tipos: TestSolveLyapunov, TestSolveContinuousAre, TestSolveDiscreteAre, TestSolveCommonAre
- `test_special_matrices.py` (25 KB) — tipos: TestToeplitz, TestHankel, TestCirculant, TestHadamard

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/misc/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `common.py` (0 KB) — (sem cabeçalho)
- `doccer.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/ndimage/`
- `__init__.py` (5 KB) — (sem cabeçalho)
- `_delegators.py` (9 KB) — (sem cabeçalho)
- `_filters.py` (94 KB) — (sem cabeçalho)
- `_fourier.py` (11 KB) — (sem cabeçalho)
- `_interpolation.py` (38 KB) — (sem cabeçalho)
- `_measurements.py` (57 KB) — (sem cabeçalho)
- `_morphology.py` (101 KB) — (sem cabeçalho)
- `_ndimage_api.py` (1 KB) — (sem cabeçalho)
- `_ni_docstrings.py` (9 KB) — (sem cabeçalho)
- `_ni_support.py` (5 KB) — (sem cabeçalho)
- `_support_alternative_backends.py` (4 KB) — (sem cabeçalho)
- `filters.py` (1 KB) — (sem cabeçalho)
- `fourier.py` (1 KB) — (sem cabeçalho)
- `interpolation.py` (1 KB) — (sem cabeçalho)
- `measurements.py` (1 KB) — (sem cabeçalho)
- `morphology.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/ndimage/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_c_api.py` (4 KB) — (sem cabeçalho)
- `test_datatypes.py` (3 KB) — (sem cabeçalho)
- `test_filters.py` (145 KB) — tipos: TestNdimageFilters, TestThreading, TestVectorizedFilter
- `test_fourier.py` (8 KB) — tipos: TestNdimageFourier
- `test_interpolation.py` (63 KB) — tipos: TestBoundaries, TestSpline, TestGeometricTransform, TestGeometricTransformExtra
- `test_measurements.py` (63 KB) — tipos: Test_measurements_stats, Test_measurements_select, TestFindObjects, TestWatershedIft
- `test_morphology.py` (138 KB) — tipos: TestNdimageMorphology, TestDilateFix, TestBinaryOpeningClosing
- `test_ni_support.py` (3 KB) — (sem cabeçalho)
- `test_splines.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/odr/`
- `__init__.py` (6 KB) — (sem cabeçalho)
- `_add_newdocs.py` (1 KB) — (sem cabeçalho)
- `_models.py` (9 KB) — tipos: _MultilinearModel, _ExponentialModel, _UnilinearModel, _QuadraticModel
- `_odrpack.py` (44 KB) — tipos: OdrWarning, OdrError, OdrStop, Data
- `models.py` (1 KB) — (sem cabeçalho)
- `odrpack.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/odr/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_odr.py` (23 KB) — tipos: TestODR

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/optimize/`
- `__init__.py` (13 KB) — tipos: can
- `_basinhopping.py` (30 KB) — tipos: Storage, BasinHoppingRunner, AdaptiveStepsize, RandomDisplacement
- `_bracket.py` (31 KB) — (sem cabeçalho)
- `_chandrupatla.py` (25 KB) — (sem cabeçalho)
- `_cobyla_py.py` (11 KB) — (sem cabeçalho)
- `_cobyqa_py.py` (3 KB) — (sem cabeçalho)
- `_constraints.py` (25 KB) — tipos: NonlinearConstraint, LinearConstraint, Bounds, PreparedConstraint
- `_dcsrch.py` (25 KB) — tipos: DCSRCH
- `_differentiable_functions.py` (30 KB) — tipos: _ScalarGradWrapper, _ScalarHessWrapper, ScalarFunction, _VectorFunWrapper
- `_differentialevolution.py` (90 KB) — tipos: DifferentialEvolutionSolver, _ConstraintWrapper
- `_direct_py.py` (12 KB) — (sem cabeçalho)
- `_dual_annealing.py` (31 KB) — tipos: VisitingDistribution, EnergyState, StrategyChain, ObjectiveFunWrapper
- `_elementwise.py` (35 KB) — (sem cabeçalho)
- `_hessian_update_strategy.py` (18 KB) — tipos: HessianUpdateStrategy, FullHessianUpdateStrategy, BFGS, SR1

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/optimize/_highspy/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_highs_wrapper.py` (11 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/optimize/`
- `_isotonic.py` (6 KB) — (sem cabeçalho)
- `_lbfgsb_py.py` (21 KB) — tipos: LbfgsInvHessProduct
- `_linesearch.py` (28 KB) — tipos: LineSearchWarning
- `_linprog.py` (30 KB) — (sem cabeçalho)
- `_linprog_doc.py` (62 KB) — (sem cabeçalho)
- `_linprog_highs.py` (17 KB) — (sem cabeçalho)
- `_linprog_ip.py` (47 KB) — (sem cabeçalho)
- `_linprog_rs.py` (23 KB) — (sem cabeçalho)
- `_linprog_simplex.py` (25 KB) — (sem cabeçalho)
- `_linprog_util.py` (63 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/optimize/_lsq/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `bvls.py` (5 KB) — (sem cabeçalho)
- `common.py` (21 KB) — (sem cabeçalho)
- `dogbox.py` (12 KB) — (sem cabeçalho)
- `least_squares.py` (43 KB) — tipos: _WrapArgsKwargs
- `lsq_linear.py` (15 KB) — (sem cabeçalho)
- `trf.py` (21 KB) — (sem cabeçalho)
- `trf_linear.py` (8 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/optimize/`
- `_milp.py` (15 KB) — (sem cabeçalho)
- `_minimize.py` (53 KB) — tipos: _Patch_Callback_Equal_Variables, _Remove_From_Func
- `_minpack_py.py` (46 KB) — (sem cabeçalho)
- `_nnls.py` (3 KB) — (sem cabeçalho)
- `_nonlin.py` (53 KB) — tipos: NoConvergence, TerminationCondition, Jacobian, InverseJacobian
- `_numdiff.py` (37 KB) — tipos: _Fun_Wrapper
- `_optimize.py` (150 KB) — tipos: MemoizeJac, OptimizeResult, OptimizeWarning, _MaxFuncCallError
- `_qap.py` (27 KB) — (sem cabeçalho)
- `_remove_redundancy.py` (19 KB) — (sem cabeçalho)
- `_root.py` (29 KB) — (sem cabeçalho)
- `_root_scalar.py` (20 KB) — tipos: MemoizeDer
- `_shgo.py` (64 KB) — tipos: SHGO, LMap, LMapCache

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/optimize/_shgo_lib/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_complex.py` (50 KB) — tipos: Complex
- `_vertex.py` (14 KB) — tipos: VertexBase, VertexScalarField, VertexVectorField, VertexCacheBase

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/optimize/`
- `_slsqp_py.py` (24 KB) — (sem cabeçalho)
- `_spectral.py` (8 KB) — tipos: _NoConvergence
- `_tnc.py` (17 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/optimize/_trlib/`
- `__init__.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/optimize/`
- `_trustregion.py` (12 KB) — tipos: BaseQuadraticSubproblem

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/optimize/_trustregion_constr/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `canonical_constraint.py` (13 KB) — tipos: CanonicalConstraint
- `equality_constrained_sqp.py` (9 KB) — (sem cabeçalho)
- `minimize_trustregion_constr.py` (27 KB) — tipos: HessianLinearOperator, LagrangianHessian
- `projections.py` (14 KB) — (sem cabeçalho)
- `qp_subproblem.py` (23 KB) — (sem cabeçalho)
- `report.py` (2 KB) — tipos: ReportBase, BasicReport, SQPReport, IPReport

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/optimize/_trustregion_constr/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_canonical_constraint.py` (10 KB) — (sem cabeçalho)
- `test_nested_minimize.py` (1 KB) — (sem cabeçalho)
- `test_projections.py` (9 KB) — tipos: TestProjections, TestOrthogonality
- `test_qp_subproblem.py` (28 KB) — tipos: TestEQPDirectFactorization, TestSphericalBoundariesIntersections, TestBoxBoundariesIntersections, TestBoxSphereBoundariesIntersections
- `test_report.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/optimize/_trustregion_constr/`
- `tr_interior_point.py` (15 KB) — tipos: BarrierSubproblem

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/optimize/`
- `_trustregion_dogleg.py` (4 KB) — tipos: DoglegSubproblem
- `_trustregion_exact.py` (17 KB) — tipos: IterativeSubproblem
- `_trustregion_krylov.py` (3 KB) — (sem cabeçalho)
- `_trustregion_ncg.py` (5 KB) — tipos: CGSteihaugSubproblem
- `_tstutils.py` (34 KB) — (sem cabeçalho)
- `_zeros_py.py` (57 KB) — tipos: RootResults, TOMS748Solver
- `cobyla.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/optimize/cython_optimize/`
- `__init__.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/optimize/`
- `elementwise.py` (1 KB) — (sem cabeçalho)
- `lbfgsb.py` (1 KB) — (sem cabeçalho)
- `linesearch.py` (1 KB) — (sem cabeçalho)
- `minpack.py` (1 KB) — (sem cabeçalho)
- `minpack2.py` (1 KB) — (sem cabeçalho)
- `moduleTNC.py` (1 KB) — (sem cabeçalho)
- `nonlin.py` (1 KB) — (sem cabeçalho)
- `optimize.py` (1 KB) — (sem cabeçalho)
- `slsqp.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/optimize/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test__basinhopping.py` (19 KB) — tipos: MyTakeStep1, MyAcceptTest, MyCallBack, TestBasinHopping
- `test__differential_evolution.py` (72 KB) — tipos: TestDifferentialEvolutionSolver
- `test__dual_annealing.py` (17 KB) — tipos: TestDualAnnealing
- `test__linprog_clean_inputs.py` (12 KB) — (sem cabeçalho)
- `test__numdiff.py` (37 KB) — tipos: TestAdjustSchemeToBounds, TestApproxDerivativesDense, TestApproxDerivativeSparse, TestApproxDerivativeLinearOperator
- `test__remove_redundancy.py` (7 KB) — tipos: RRCommonTests, TestRRSVD, TestRRPivotDense, TestRRID
- `test__root.py` (4 KB) — tipos: TestRoot
- `test__shgo.py` (42 KB) — tipos: StructTestFunction, StructTest1, StructTest2, StructTest3
- `test__spectral.py` (7 KB) — (sem cabeçalho)
- `test_bracket.py` (37 KB) — tipos: TestBracketRoot, TestBracketMinimum
- `test_chandrupatla.py` (39 KB) — tipos: TestChandrupatlaMinimize, TestFindRoot
- `test_cobyla.py` (7 KB) — tipos: TestCobyla, TestBounds
- `test_cobyqa.py` (8 KB) — tipos: TestCOBYQA
- `test_constraint_conversion.py` (13 KB) — tipos: TestOldToNew, TestNewToOld, TestNewToOldSLSQP, TestNewToOldCobyla
- `test_constraints.py` (10 KB) — tipos: TestStrictBounds, TestBounds, TestLinearConstraint
- `test_cython_abi.py` (3 KB) — (sem cabeçalho)
- `test_cython_optimize.py` (3 KB) — (sem cabeçalho)
- `test_differentiable_functions.py` (39 KB) — tipos: ExScalarFunction, TestScalarFunction, ExVectorialFunction, TestVectorialFunction
- `test_direct.py` (14 KB) — tipos: TestDIRECT
- `test_extending.py` (1 KB) — (sem cabeçalho)
- `test_hessian_update_strategy.py` (14 KB) — tipos: Rosenbrock, TestHessianUpdateStrategy
- `test_isotonic_regression.py` (7 KB) — tipos: TestIsotonicRegression
- `test_lbfgsb_hessinv.py` (2 KB) — (sem cabeçalho)
- `test_lbfgsb_setulb.py` (4 KB) — (sem cabeçalho)
- `test_least_squares.py` (38 KB) — tipos: Fun_Rosenbrock, BroydenTridiagonal, ExponentialFittingProblem, BaseMixin
- `test_linear_assignment.py` (4 KB) — (sem cabeçalho)
- `test_linesearch.py` (12 KB) — tipos: TestLineSearch
- `test_linprog.py` (105 KB) — tipos: LinprogCommonTests, LinprogSimplexTests, LinprogIPTests, LinprogRSTests
- `test_lsq_common.py` (10 KB) — tipos: TestBounds, TestQuadraticFunction, TestTrustRegion
- `test_lsq_linear.py` (11 KB) — tipos: BaseMixin, SparseMixin, TestTRF, TestBVLS
- `test_milp.py` (19 KB) — (sem cabeçalho)
- `test_minimize_constrained.py` (35 KB) — tipos: Maratos, MaratosTestArgs, MaratosGradInFunc, HyperbolicIneq
- `test_minpack.py` (45 KB) — tipos: ReturnShape, TestFSolve, TestRootHybr, TestRootLM
- `test_nnls.py` (27 KB) — tipos: TestNNLS
- `test_nonlin.py` (20 KB) — tipos: TestNonlin, TestSecant, TestLinear, TestJacobianDotSolve
- `test_optimize.py` (143 KB) — tipos: CheckOptimize, CheckOptimizeParameterized, TestOptimizeWrapperDisp, TestOptimizeWrapperNoDisp
- `test_quadratic_assignment.py` (16 KB) — tipos: QAPCommonTests, TestFAQ, Test2opt, TestQAPOnce
- `test_regression.py` (1 KB) — tipos: TestRegression
- `test_slsqp.py` (26 KB) — tipos: MyCallBack, TestSLSQP
- `test_tnc.py` (13 KB) — tipos: TestTnc
- `test_trustregion.py` (5 KB) — tipos: Accumulator, TestTrustRegionSolvers
- `test_trustregion_exact.py` (22 KB) — tipos: TestEstimateSmallestSingularValue, TestSingularLeadingSubmatrix, TestIterativeSubproblem
- `test_trustregion_krylov.py` (7 KB) — tipos: TestKrylovQuadraticSubproblem
- `test_zeros.py` (39 KB) — tipos: TestScalarRootFinders, TestBracketMethods, TestNewton, TestRootResults

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/optimize/`
- `tnc.py` (1 KB) — (sem cabeçalho)
- `zeros.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/signal/`
- `__init__.py` (14 KB) — (sem cabeçalho)
- `_arraytools.py` (8 KB) — (sem cabeçalho)
- `_czt.py` (20 KB) — tipos: CZT, ZoomFFT
- `_delegators.py` (15 KB) — (sem cabeçalho)
- `_filter_design.py` (206 KB) — tipos: BadCoefficients
- `_fir_filter_design.py` (64 KB) — (sem cabeçalho)
- `_lti_conversion.py` (20 KB) — (sem cabeçalho)
- `_ltisys.py` (133 KB) — tipos: LinearTimeInvariant, lti, dlti, TransferFunction
- `_max_len_seq.py` (5 KB) — (sem cabeçalho)
- `_peak_finding.py` (49 KB) — (sem cabeçalho)
- `_polyutils.py` (8 KB) — (sem cabeçalho)
- `_savitzky_golay.py` (15 KB) — (sem cabeçalho)
- `_short_time_fft.py` (103 KB) — tipos: ShortTimeFFT
- `_signal_api.py` (1 KB) — (sem cabeçalho)
- `_signaltools.py` (199 KB) — (sem cabeçalho)
- `_spectral_py.py` (97 KB) — (sem cabeçalho)
- `_spline_filters.py` (26 KB) — (sem cabeçalho)
- `_support_alternative_backends.py` (18 KB) — (sem cabeçalho)
- `_upfirdn.py` (8 KB) — tipos: _UpFIRDn
- `_waveforms.py` (23 KB) — (sem cabeçalho)
- `_wavelets.py` (1 KB) — (sem cabeçalho)
- `_whittaker.py` (18 KB) — (sem cabeçalho)
- `bsplines.py` (1 KB) — (sem cabeçalho)
- `filter_design.py` (1 KB) — (sem cabeçalho)
- `fir_filter_design.py` (1 KB) — (sem cabeçalho)
- `lti_conversion.py` (1 KB) — (sem cabeçalho)
- `ltisys.py` (1 KB) — (sem cabeçalho)
- `signaltools.py` (1 KB) — (sem cabeçalho)
- `spectral.py` (1 KB) — (sem cabeçalho)
- `spline.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/signal/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_scipy_spectral_test_shim.py` (13 KB) — (sem cabeçalho)
- `mpsig.py` (3 KB) — (sem cabeçalho)
- `test_array_tools.py` (4 KB) — tipos: TestArrayTools
- `test_bsplines.py` (19 KB) — tipos: TestBSplines, TestSepfir2d
- `test_cont2discrete.py` (16 KB) — tipos: TestC2D, TestC2dLti, TestC2dInvariants
- `test_czt.py` (7 KB) — (sem cabeçalho)
- `test_dltisys.py` (22 KB) — tipos: TestDLTI, TestDlti, TestStateSpaceDisc, TestTransferFunction
- `test_filter_design.py` (231 KB) — tipos: TestCplxPair, TestCplxReal, TestTf2zpk, TestZpk2Tf
- `test_fir_filter_design.py` (38 KB) — tipos: TestFirwin, TestFirWinMore, TestFirwin2, TestRemez
- `test_ltisys.py` (48 KB) — tipos: TestPlacePoles, TestSS2TF, TestLsim, TestImpulse
- `test_max_len_seq.py` (3 KB) — tipos: TestMLS
- `test_peak_finding.py` (38 KB) — tipos: TestLocalMaxima1d, TestRidgeLines, TestArgrel, TestPeakProminences
- `test_result_type.py` (2 KB) — (sem cabeçalho)
- `test_savitzky_golay.py` (14 KB) — (sem cabeçalho)
- `test_short_time_fft.py` (48 KB) — (sem cabeçalho)
- `test_signaltools.py` (197 KB) — tipos: TestConvolve, TestConvolve2d, TestFFTConvolve, TestOAConvolve
- `test_spectral.py` (84 KB) — tipos: TestPeriodogram, TestWelch, TestCSD, TestCoherence
- `test_splines.py` (17 KB) — tipos: TestSymIIR
- `test_upfirdn.py` (13 KB) — tipos: UpFIRDnCase, TestUpfirdn
- `test_waveforms.py` (17 KB) — tipos: TestChirp, TestSweepPoly, TestGaussPulse, TestUnitImpulse
- `test_wavelets.py` (2 KB) — tipos: TestWavelets
- `test_whittaker.py` (16 KB) — (sem cabeçalho)
- `test_windows.py` (59 KB) — tipos: TestBartHann, TestBartlett, TestBlackman, TestBlackmanHarris

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/signal/`
- `waveforms.py` (1 KB) — (sem cabeçalho)
- `wavelets.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/signal/windows/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `_windows.py` (95 KB) — (sem cabeçalho)
- `windows.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/`
- `__init__.py` (8 KB) — (sem cabeçalho)
- `_base.py` (64 KB) — tipos: SparseWarning, SparseFormatWarning, SparseEfficiencyWarning, _spbase
- `_bsr.py` (33 KB) — tipos: _bsr_base, bsr_array, bsr_matrix
- `_compressed.py` (53 KB) — tipos: _cs_matrix
- `_construct.py` (66 KB) — (sem cabeçalho)
- `_coo.py` (78 KB) — tipos: _coo_base, coo_array, coo_matrix
- `_csc.py` (13 KB) — tipos: _csc_base, csc_array, csc_matrix
- `_csr.py` (21 KB) — tipos: _csr_base, csr_array, csr_matrix
- `_data.py` (21 KB) — tipos: _data_matrix, _minmax_mixin
- `_dia.py` (27 KB) — tipos: _dia_base, dia_array, dia_matrix
- `_dok.py` (28 KB) — tipos: _dok_base, dok_array, dok_matrix
- `_extract.py` (8 KB) — (sem cabeçalho)
- `_index.py` (18 KB) — tipos: IndexMixin
- `_lil.py` (23 KB) — tipos: _lil_base, lil_array, lil_matrix
- `_matrix.py` (6 KB) — tipos: spmatrix
- `_matrix_io.py` (6 KB) — (sem cabeçalho)
- `_spfuncs.py` (2 KB) — (sem cabeçalho)
- `_sputils.py` (21 KB) — (sem cabeçalho)
- `base.py` (1 KB) — (sem cabeçalho)
- `bsr.py` (1 KB) — (sem cabeçalho)
- `compressed.py` (1 KB) — (sem cabeçalho)
- `construct.py` (1 KB) — (sem cabeçalho)
- `coo.py` (1 KB) — (sem cabeçalho)
- `csc.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/csgraph/`
- `__init__.py` (8 KB) — (sem cabeçalho)
- `_laplacian.py` (18 KB) — (sem cabeçalho)
- `_validation.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/csgraph/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_connected_components.py` (5 KB) — (sem cabeçalho)
- `test_conversions.py` (2 KB) — tipos: TestReconstructPath
- `test_flow.py` (8 KB) — (sem cabeçalho)
- `test_graph_laplacian.py` (11 KB) — (sem cabeçalho)
- `test_index_arrays_dtype.py` (3 KB) — (sem cabeçalho)
- `test_matching.py` (12 KB) — (sem cabeçalho)
- `test_pydata_sparse.py` (5 KB) — (sem cabeçalho)
- `test_reordering.py` (3 KB) — (sem cabeçalho)
- `test_shortest_path.py` (19 KB) — (sem cabeçalho)
- `test_spanning_tree.py` (2 KB) — (sem cabeçalho)
- `test_traversal.py` (6 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/`
- `csr.py` (1 KB) — (sem cabeçalho)
- `data.py` (1 KB) — (sem cabeçalho)
- `dia.py` (1 KB) — (sem cabeçalho)
- `dok.py` (1 KB) — (sem cabeçalho)
- `extract.py` (1 KB) — (sem cabeçalho)
- `lil.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/linalg/`
- `__init__.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/linalg/_dsolve/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `_add_newdocs.py` (4 KB) — (sem cabeçalho)
- `linsolve.py` (34 KB) — tipos: MatrixRankWarning

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/linalg/_dsolve/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_linsolve.py` (35 KB) — tipos: TestFactorized, TestLinsolve, TestSplu, TestGstrsErrors

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/linalg/_eigen/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_svds.py` (20 KB) — (sem cabeçalho)
- `_svds_doc.py` (15 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/linalg/_eigen/arpack/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `arpack.py` (70 KB) — tipos: ArpackError, ArpackNoConvergence, _ArpackParams, _SymmetricArpackParams

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/linalg/_eigen/arpack/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_arpack.py` (25 KB) — tipos: DictWithRepr, SymmetricParams, NonSymmetricParams

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/linalg/_eigen/lobpcg/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `lobpcg.py` (42 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/linalg/_eigen/lobpcg/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_lobpcg.py` (28 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/linalg/_eigen/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_svds.py` (37 KB) — tipos: CheckingLinearOperator, SVDSCommonTests, Test_SVDS_once, Test_SVDS_ARPACK

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/linalg/`
- `_expm_multiply.py` (27 KB) — tipos: LazyOperatorNormInfo
- `_funm_multiply_krylov.py` (12 KB) — (sem cabeçalho)
- `_interface.py` (42 KB) — tipos: LinearOperator, _CustomLinearOperator, _AdjointLinearOperator, _TransposedLinearOperator

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/linalg/_isolve/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_gcrotmk.py` (16 KB) — (sem cabeçalho)
- `iterative.py` (34 KB) — (sem cabeçalho)
- `lgmres.py` (9 KB) — (sem cabeçalho)
- `lsmr.py` (16 KB) — (sem cabeçalho)
- `lsqr.py` (22 KB) — (sem cabeçalho)
- `minres.py` (11 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/linalg/_isolve/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_gcrotmk.py` (6 KB) — tipos: TestGCROTMK
- `test_iterative.py` (32 KB) — tipos: Case, SingleTest, IterativeParams, TestQMR
- `test_lgmres.py` (8 KB) — tipos: TestLGMRES
- `test_lsmr.py` (7 KB) — tipos: TestLSMR, TestLSMRReturns
- `test_lsqr.py` (4 KB) — (sem cabeçalho)
- `test_minres.py` (4 KB) — (sem cabeçalho)
- `test_utils.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/linalg/_isolve/`
- `tfqmr.py` (6 KB) — (sem cabeçalho)
- `utils.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/linalg/`
- `_matfuncs.py` (30 KB) — tipos: MatrixPowerOperator, ProductOperator, _ExpmPadeHelper
- `_norm.py` (6 KB) — (sem cabeçalho)
- `_onenormest.py` (12 KB) — (sem cabeçalho)
- `_special_sparse_arrays.py` (34 KB) — tipos: LaplacianNd, Sakurai, MikotaM, MikotaK
- `_svdp.py` (11 KB) — tipos: _AProd
- `dsolve.py` (1 KB) — (sem cabeçalho)
- `eigen.py` (1 KB) — (sem cabeçalho)
- `interface.py` (1 KB) — (sem cabeçalho)
- `isolve.py` (1 KB) — (sem cabeçalho)
- `matfuncs.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/linalg/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_expm_multiply.py` (15 KB) — tipos: TestExpmActionSimple, TestExpmActionInterval
- `test_funm_multiply_krylov.py` (7 KB) — tipos: TestKrylovFunmv
- `test_interface.py` (51 KB) — tipos: TestLinearOperator, TestDotTests, TestAsLinearOperator
- `test_matfuncs.py` (22 KB) — tipos: TestExpM, TestOperators
- `test_norm.py` (7 KB) — tipos: TestNorm, TestVsNumpyNorm
- `test_onenormest.py` (9 KB) — tipos: MatrixProductOperator, TestOnenormest
- `test_propack.py` (7 KB) — (sem cabeçalho)
- `test_pydata_sparse.py` (7 KB) — (sem cabeçalho)
- `test_special_sparse_arrays.py` (13 KB) — tipos: TestLaplacianNd, TestSakurai, TestMikotaPair

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/`
- `sparsetools.py` (1 KB) — (sem cabeçalho)
- `spfuncs.py` (1 KB) — (sem cabeçalho)
- `sputils.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/sparse/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_64bit.py` (13 KB) — tipos: RunAll64Bit, Test64BitArray, Test64BitMatrix, Test64BitMatrixSameAsArray
- `test_arithmetic1d.py` (12 KB) — tipos: TestArithmetic1D
- `test_array_api.py` (15 KB) — (sem cabeçalho)
- `test_base.py` (228 KB) — tipos: for, BinopTester, BinopTester_with_shape, ComparisonTester
- `test_common1d.py` (16 KB) — tipos: TestCommon1D
- `test_construct.py` (51 KB) — tipos: TestConstructUtils
- `test_coo.py` (49 KB) — (sem cabeçalho)
- `test_csc.py` (4 KB) — (sem cabeçalho)
- `test_csr.py` (10 KB) — (sem cabeçalho)
- `test_dok.py` (7 KB) — (sem cabeçalho)
- `test_extract.py` (2 KB) — tipos: TestExtract
- `test_indexing1d.py` (21 KB) — tipos: TestGetSet1D, TestSlicingAndFancy1D
- `test_matrix_io.py` (3 KB) — (sem cabeçalho)
- `test_minmax1d.py` (4 KB) — tipos: Test_MinMaxMixin1D, Test_ShapeMinMax2DWithAxis
- `test_sparsetools.py` (11 KB) — tipos: TestInt32Overflow
- `test_spfuncs.py` (3 KB) — tipos: TestSparseFunctions
- `test_sputils.py` (17 KB) — tipos: TestSparseUtils

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/spatial/`
- `__init__.py` (4 KB) — (sem cabeçalho)
- `_geometric_slerp.py` (9 KB) — (sem cabeçalho)
- `_kdtree.py` (38 KB) — tipos: Rectangle, KDTree
- `_plotutils.py` (7 KB) — (sem cabeçalho)
- `_procrustes.py` (4 KB) — (sem cabeçalho)
- `_spherical_voronoi.py` (14 KB) — tipos: SphericalVoronoi
- `ckdtree.py` (1 KB) — (sem cabeçalho)
- `distance.py` (93 KB) — tipos: CDistMetricWrapper, PDistMetricWrapper, MetricInfo
- `kdtree.py` (1 KB) — (sem cabeçalho)
- `qhull.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/spatial/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test__plotutils.py` (4 KB) — tipos: TestPlotting
- `test__procrustes.py` (5 KB) — tipos: TestProcrustes
- `test_distance.py` (85 KB) — tipos: TestCdist, TestPdist, TestSomeDistanceFunctions, TestSquareForm
- `test_hausdorff.py` (8 KB) — tipos: TestHausdorff
- `test_kdtree.py` (53 KB) — tipos: ConsistencyTests, _Test_random, _Test_random_far, _Test_small
- `test_qhull.py` (50 KB) — tipos: Test_Qhull, TestUtilities, TestVertexNeighborVertices, TestDelaunay
- `test_slerp.py` (18 KB) — tipos: TestGeometricSlerp
- `test_spherical_voronoi.py` (15 KB) — tipos: TestSphericalVoronoi

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/spatial/transform/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_rigid_transform.py` (73 KB) — tipos: RigidTransform
- `_rigid_transform_xp.py` (17 KB) — (sem cabeçalho)
- `_rotation.py` (107 KB) — tipos: Rotation, Slerp
- `_rotation_groups.py` (4 KB) — (sem cabeçalho)
- `_rotation_spline.py` (14 KB) — tipos: RotationSpline
- `_rotation_xp.py` (44 KB) — (sem cabeçalho)
- `rotation.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/spatial/transform/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_rigid_transform.py` (61 KB) — (sem cabeçalho)
- `test_rotation.py` (118 KB) — (sem cabeçalho)
- `test_rotation_groups.py` (6 KB) — (sem cabeçalho)
- `test_rotation_spline.py` (6 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/special/`
- `__init__.py` (32 KB) — (sem cabeçalho)
- `_add_newdocs.py` (245 KB) — (sem cabeçalho)
- `_basic.py` (109 KB) — (sem cabeçalho)
- `_ellip_harm.py` (5 KB) — (sem cabeçalho)
- `_input_validation.py` (0 KB) — (sem cabeçalho)
- `_lambertw.py` (4 KB) — (sem cabeçalho)
- `_logsumexp.py` (15 KB) — (sem cabeçalho)
- `_mptestutils.py` (15 KB) — tipos: Arg, FixedArg, ComplexArg, IntArg
- `_multiufuncs.py` (23 KB) — tipos: MultiUFunc
- `_orthogonal.py` (83 KB) — tipos: orthopoly1d

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/special/_precompute/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `cosine_cdf.py` (0 KB) — (sem cabeçalho)
- `expn_asy.py` (1 KB) — (sem cabeçalho)
- `gammainc_asy.py` (3 KB) — (sem cabeçalho)
- `gammainc_data.py` (4 KB) — (sem cabeçalho)
- `hyp2f1_data.py` (15 KB) — (sem cabeçalho)
- `lambertw.py` (2 KB) — (sem cabeçalho)
- `loggamma.py` (1 KB) — (sem cabeçalho)
- `struve_convergence.py` (4 KB) — (sem cabeçalho)
- `utils.py` (1 KB) — (sem cabeçalho)
- `wright_bessel.py` (13 KB) — (sem cabeçalho)
- `wright_bessel_data.py` (6 KB) — (sem cabeçalho)
- `wrightomega.py` (1 KB) — (sem cabeçalho)
- `zetac.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/special/`
- `_sf_error.py` (0 KB) — tipos: SpecialFunctionWarning, SpecialFunctionError
- `_spfun_stats.py` (6 KB) — (sem cabeçalho)
- `_spherical_bessel.py` (13 KB) — (sem cabeçalho)
- `_support_alternative_backends.py` (31 KB) — tipos: _FuncInfo
- `_testutils.py` (12 KB) — tipos: MissingModule, FuncData
- `_ufunc_tools.py` (6 KB) — (sem cabeçalho)
- `add_newdocs.py` (0 KB) — (sem cabeçalho)
- `basic.py` (2 KB) — (sem cabeçalho)
- `orthogonal.py` (2 KB) — (sem cabeçalho)
- `sf_error.py` (1 KB) — (sem cabeçalho)
- `specfun.py` (1 KB) — (sem cabeçalho)
- `spfun_stats.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/special/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/special/tests/data/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/special/tests/`
- `test_basic.py` (200 KB) — tipos: TestCephes, TestAiry, TestAssocLaguerre, TestBesselpoly
- `test_bdtr.py` (3 KB) — tipos: TestBdtr, TestBdtrc, TestBdtri
- `test_boost_ufuncs.py` (3 KB) — (sem cabeçalho)
- `test_boxcox.py` (3 KB) — (sem cabeçalho)
- `test_cdflib.py` (35 KB) — tipos: ProbArg, EndpointFilter, _CDFData, TestCDFlib
- `test_cdft_asymptotic.py` (2 KB) — (sem cabeçalho)
- `test_cephes_intp_cast.py` (1 KB) — (sem cabeçalho)
- `test_cosine_distr.py` (3 KB) — (sem cabeçalho)
- `test_cython_abi.py` (3 KB) — (sem cabeçalho)
- `test_cython_special.py` (19 KB) — (sem cabeçalho)
- `test_data.py` (28 KB) — (sem cabeçalho)
- `test_dd.py` (2 KB) — (sem cabeçalho)
- `test_digamma.py` (1 KB) — (sem cabeçalho)
- `test_ellip_harm.py` (10 KB) — (sem cabeçalho)
- `test_erfinv.py` (3 KB) — tipos: TestInverseErrorFunction
- `test_exponential_integrals.py` (4 KB) — tipos: TestExp1, TestScaledExp1, TestExpi, TestExpn
- `test_extending.py` (1 KB) — (sem cabeçalho)
- `test_faddeeva.py` (3 KB) — tipos: TestVoigtProfile
- `test_gamma.py` (0 KB) — tipos: TestRgamma
- `test_gammainc.py` (4 KB) — tipos: TestGammainc, TestGammaincc
- `test_gen_harmonic.py` (3 KB) — (sem cabeçalho)
- `test_hyp2f1.py` (93 KB) — tipos: Hyp2f1TestCase, TestHyp2f1, TestHyp2f1ExtremeInputs
- `test_hypergeometric.py` (10 KB) — tipos: TestHyperu, TestHyp1f1
- `test_iv_ratio.py` (10 KB) — tipos: TestIvRatio, TestIvRatioC
- `test_kolmogorov.py` (19 KB) — tipos: TestSmirnov, TestSmirnovi, TestSmirnovp, TestKolmogorov
- `test_lambertw.py` (5 KB) — (sem cabeçalho)
- `test_legendre.py` (54 KB) — tipos: TestLegendre, TestLegendreP, TestAssocLegendreP, TestMultiAssocLegendreP
- `test_log1mexp.py` (3 KB) — (sem cabeçalho)
- `test_loggamma.py` (2 KB) — (sem cabeçalho)
- `test_logit.py` (6 KB) — tipos: TestLogit, TestExpit, TestLogExpit
- `test_logsumexp.py` (19 KB) — tipos: TestLogSumExp, TestSoftmax, TestLogSoftmax
- `test_mpmath.py` (70 KB) — tipos: TestSystematic
- `test_nan_inputs.py` (2 KB) — (sem cabeçalho)
- `test_ndtr.py` (3 KB) — tipos: TestNdtri, TestLogNdtr
- `test_ndtri_exp.py` (4 KB) — tipos: TestNdtriExp
- `test_orthogonal.py` (33 KB) — tipos: TestCheby, TestGegenbauer, TestHermite, TestShLegendre
- `test_orthogonal_eval.py` (13 KB) — tipos: TestPolys, TestRecurrence
- `test_owens_t.py` (2 KB) — (sem cabeçalho)
- `test_pcf.py` (1 KB) — (sem cabeçalho)
- `test_pdtr.py` (1 KB) — tipos: TestPdtr, TestPdtrc
- `test_powm1.py` (2 KB) — (sem cabeçalho)
- `test_precompute_expn_asy.py` (1 KB) — (sem cabeçalho)
- `test_precompute_gammainc.py` (5 KB) — (sem cabeçalho)
- `test_precompute_utils.py` (1 KB) — tipos: TestInversion
- `test_round.py` (1 KB) — (sem cabeçalho)
- `test_sf_error.py` (5 KB) — (sem cabeçalho)
- `test_sici.py` (1 KB) — (sem cabeçalho)
- `test_specfun.py` (2 KB) — (sem cabeçalho)
- `test_spence.py` (1 KB) — (sem cabeçalho)
- `test_spfun_stats.py` (2 KB) — tipos: TestMultiGammaLn
- `test_sph_harm.py` (2 KB) — tipos: TestSphHarm
- `test_spherical_bessel.py` (15 KB) — tipos: TestSphericalJn, TestSphericalYn, TestSphericalJnYnCrossProduct, TestSphericalIn
- `test_support_alternative_backends.py` (16 KB) — (sem cabeçalho)
- `test_trig.py` (2 KB) — (sem cabeçalho)
- `test_ufunc_infra.py` (1 KB) — (sem cabeçalho)
- `test_ufunc_signatures.py` (4 KB) — (sem cabeçalho)
- `test_wright_bessel.py` (8 KB) — (sem cabeçalho)
- `test_wrightomega.py` (4 KB) — (sem cabeçalho)
- `test_zeta.py` (12 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/stats/`
- `__init__.py` (19 KB) — (sem cabeçalho)
- `_axis_nan_policy.py` (33 KB) — tipos: SmallSampleWarning
- `_binned_statistic.py` (33 KB) — (sem cabeçalho)
- `_binomtest.py` (15 KB) — tipos: BinomTestResult, _SimpleBinomial
- `_bws_test.py` (9 KB) — (sem cabeçalho)
- `_censored_data.py` (19 KB) — tipos: CensoredData
- `_common.py` (0 KB) — (sem cabeçalho)
- `_constants.py` (1 KB) — (sem cabeçalho)
- `_continued_fraction.py` (16 KB) — (sem cabeçalho)
- `_continuous_distns.py` (416 KB) — tipos: ksone_gen, kstwo_gen, kstwobign_gen, norm_gen
- `_correlation.py` (31 KB) — (sem cabeçalho)
- `_covariance.py` (24 KB) — tipos: Covariance, CovViaPrecision, CovViaDiagonal, CovViaCholesky
- `_crosstab.py` (7 KB) — (sem cabeçalho)
- `_discrete_distns.py` (67 KB) — tipos: binom_gen, bernoulli_gen, betabinom_gen, nbinom_gen
- `_distn_infrastructure.py` (156 KB) — tipos: rv_frozen, rv_discrete_frozen, rv_continuous_frozen, rv_generic
- `_distr_params.py` (9 KB) — (sem cabeçalho)
- `_distribution_infrastructure.py` (234 KB) — tipos: _Domain, _Interval, _RealInterval, _IntegerInterval
- `_entropy.py` (16 KB) — (sem cabeçalho)
- `_finite_differences.py` (4 KB) — (sem cabeçalho)
- `_fit.py` (60 KB) — tipos: FitResult
- `_hypotests.py` (89 KB) — tipos: CramerVonMisesResult, SomersDResult, BarnardExactResult, BoschlooExactResult
- `_kde.py` (26 KB) — tipos: gaussian_kde
- `_ksstats.py` (20 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/stats/_levy_stable/`
- `__init__.py` (47 KB) — tipos: levy_stable_gen, levy_stable_frozen

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/stats/`
- `_mannwhitneyu.py` (22 KB) — tipos: _MWU
- `_mgc.py` (21 KB) — tipos: _ParallelP
- `_morestats.py` (195 KB) — tipos: _BigFloat, _ABW, DirectionalStats
- `_mstats_basic.py` (131 KB) — (sem cabeçalho)
- `_mstats_extras.py` (17 KB) — (sem cabeçalho)
- `_multicomp.py` (17 KB) — tipos: DunnettResult
- `_multivariate.py` (275 KB) — tipos: _PSD, multi_rv_generic, multi_rv_frozen, multivariate_normal_gen
- `_new_distributions.py` (20 KB) — tipos: Normal, StandardNormal, Logistic, _LogUniform
- `_odds_ratio.py` (17 KB) — tipos: OddsRatioResult
- `_page_trend_test.py` (19 KB) — tipos: PageTrendTestResult, _PageL
- `_probability_distribution.py` (75 KB) — tipos: _ProbabilityDistribution
- `_qmc.py` (108 KB) — tipos: QMCEngine, Halton, LatinHypercube, Sobol
- `_qmvnt.py` (17 KB) — (sem cabeçalho)
- `_quantile.py` (33 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/stats/_rcont/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/stats/`
- `_relative_risk.py` (10 KB) — tipos: RelativeRiskResult
- `_resampling.py` (106 KB) — tipos: BootstrapResult, MonteCarloTestResult, PowerResult, PermutationTestResult
- `_result_classes.py` (1 KB) — (sem cabeçalho)
- `_sampling.py` (47 KB) — tipos: CustomDistPINV, FastGeneratorInversion, RatioUniforms
- `_sensitivity_analysis.py` (25 KB) — tipos: BootstrapSobolResult, SobolResult
- `_stats_mstats_common.py` (1 KB) — (sem cabeçalho)
- `_stats_py.py` (442 KB) — tipos: AlexanderGovernResult, PearsonRResult, TtestResult, QuantileTestResult
- `_survival.py` (26 KB) — tipos: EmpiricalDistributionFunction, ECDFResult, LogRankResult
- `_tukeylambda_stats.py` (7 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/stats/_unuran/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/stats/`
- `_variation.py` (5 KB) — (sem cabeçalho)
- `_warnings_errors.py` (2 KB) — tipos: DegenerateDataWarning, ConstantInputWarning, NearConstantInputWarning, FitError
- `_wilcoxon.py` (11 KB) — tipos: WilcoxonDistribution
- `biasedurn.py` (0 KB) — (sem cabeçalho)
- `contingency.py` (19 KB) — (sem cabeçalho)
- `distributions.py` (1 KB) — (sem cabeçalho)
- `kde.py` (1 KB) — (sem cabeçalho)
- `morestats.py` (1 KB) — (sem cabeçalho)
- `mstats.py` (3 KB) — (sem cabeçalho)
- `mstats_basic.py` (1 KB) — (sem cabeçalho)
- `mstats_extras.py` (1 KB) — (sem cabeçalho)
- `mvn.py` (1 KB) — (sem cabeçalho)
- `qmc.py` (12 KB) — (sem cabeçalho)
- `sampling.py` (2 KB) — (sem cabeçalho)
- `stats.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/stats/tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `common_tests.py` (12 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/stats/tests/data/`
- `_mvt.py` (7 KB) — (sem cabeçalho)
- `fisher_exact_results_from_r.py` (27 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/stats/tests/`
- `test_axis_nan_policy.py` (66 KB) — (sem cabeçalho)
- `test_binned_statistic.py` (20 KB) — tipos: TestBinnedStatistic
- `test_censored_data.py` (7 KB) — tipos: TestCensoredData
- `test_contingency.py` (11 KB) — tipos: TestChi2Contingency
- `test_continued_fraction.py` (6 KB) — tipos: TestContinuedFraction
- `test_continuous.py` (99 KB) — tipos: Test_RealInterval, TestDistributions, TestAttributes, TestMakeDistribution
- `test_continuous_basic.py` (44 KB) — (sem cabeçalho)
- `test_continuous_fit_censored.py` (24 KB) — (sem cabeçalho)
- `test_correlation.py` (19 KB) — tipos: TestChatterjeeXi, TestSpearmanRho, RobustSlopesTest, TestTheilslopes
- `test_crosstab.py` (4 KB) — (sem cabeçalho)
- `test_device_dtype.py` (10 KB) — (sem cabeçalho)
- `test_discrete_basic.py` (23 KB) — (sem cabeçalho)
- `test_discrete_distns.py` (27 KB) — tipos: TestZipfian, TestNCH, TestBetaNBinom, TestZipf
- `test_distributions.py` (425 KB) — tipos: TestVonMises, TestRandInt, TestBinom, TestArcsine
- `test_entropy.py` (13 KB) — tipos: TestEntropy, TestDifferentialEntropy
- `test_fast_gen_inversion.py` (16 KB) — tipos: TestQRVS
- `test_fit.py` (49 KB) — tipos: TestFit, TestGoodnessOfFit, TestFitResult

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/stats/tests/test_generation/`
- `reference_distribution_infrastructure_tests.py` (3 KB) — (sem cabeçalho)
- `reference_distributions.py` (15 KB) — tipos: ReferenceDistribution, SkewNormal, BetaPrime, Burr
- `studentized_range_mpmath_ref.py` (8 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/stats/tests/`
- `test_hypotests.py` (101 KB) — tipos: TestEppsSingleton, TestCvm, TestMannWhitneyU, TestSomersD
- `test_kdeoth.py` (23 KB) — tipos: _kde_subclass1, _kde_subclass2, _kde_subclass4
- `test_marray.py` (29 KB) — tipos: TestKendallTau
- `test_mgc.py` (9 KB) — tipos: TestMGCErrorWarnings, TestMGCStat
- `test_morestats.py` (179 KB) — tipos: TestBayes_mvs, TestMvsdist, TestShapiro, TestAnderson
- `test_mstats_basic.py` (91 KB) — tipos: TestMquantiles, TestGeoMean, TestHarMean, TestRanking
- `test_mstats_extras.py` (7 KB) — tipos: TestQuantiles
- `test_multicomp.py` (18 KB) — tipos: TestDunnett
- `test_multivariate.py` (199 KB) — tipos: TestCovariance, MVNProblem, SingularMVNProblem, TestMultivariateNormal
- `test_new_distributions.py` (1 KB) — tipos: TestBinomial
- `test_odds_ratio.py` (7 KB) — tipos: TestOddsRatio
- `test_qmc.py` (59 KB) — tipos: TestUtils, TestVDC, RandomEngine, QMCEngineTests
- `test_quantile.py` (35 KB) — tipos: TestQuantile, Test_XPSearchsorted, TestEstimatedCDF
- `test_rank.py` (13 KB) — tipos: TestTieCorrect, TestRankData
- `test_relative_risk.py` (4 KB) — (sem cabeçalho)
- `test_resampling.py` (94 KB) — tipos: TestBootstrap, TestMonteCarloHypothesisTest, TestPower, TestPermutationTest
- `test_sampling.py` (55 KB) — tipos: StandardNormal, TestQRVS, TestTransformedDensityRejection, TestDiscreteAliasUrn
- `test_sensitivity_analysis.py` (11 KB) — tipos: TestSobolIndices
- `test_stats.py` (430 KB) — tipos: TestTrimmedStats, TestPearsonrWilkinson, TestPearsonr, TestFisherExact
- `test_survival.py` (22 KB) — tipos: TestSurvival, TestLogRank
- `test_tukeylambda_stats.py` (3 KB) — (sem cabeçalho)
- `test_variation.py` (9 KB) — tipos: TestVariation

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy/`
- `version.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/scipy_openblas32/`
- `__init__.py` (6 KB) — (sem cabeçalho)
- `__main__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/sniffio/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_impl.py` (3 KB) — tipos: _ThreadLocal, AsyncLibraryNotFoundError

### `nuvem_mcp_hub/.venv/Lib/site-packages/sniffio/_tests/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `test_sniffio.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/sniffio/`
- `_version.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/starlette/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_exception_handler.py` (2 KB) — (sem cabeçalho)
- `_utils.py` (4 KB) — tipos: ParsedHost, AwaitableOrContextManager, SupportsAsyncClose, AwaitableOrContextManagerWrapper
- `applications.py` (6 KB) — tipos: Starlette
- `authentication.py` (5 KB) — tipos: AuthenticationError, AuthenticationBackend, AuthCredentials, BaseUser
- `background.py` (1 KB) — tipos: BackgroundTask, BackgroundTasks
- `concurrency.py` (2 KB) — tipos: _StopIteration
- `config.py` (4 KB) — tipos: undefined, EnvironError, Environ, Config
- `convertors.py` (2 KB) — tipos: Convertor, StringConvertor, PathConvertor, IntegerConvertor
- `datastructures.py` (23 KB) — tipos: Address, URL, URLPath, Secret
- `endpoints.py` (5 KB) — tipos: HTTPEndpoint, WebSocketEndpoint
- `exceptions.py` (1 KB) — tipos: HTTPException, WebSocketException, StarletteDeprecationWarning
- `formparsers.py` (11 KB) — tipos: FormMessage, MultipartPart, MultiPartException, FormParser

### `nuvem_mcp_hub/.venv/Lib/site-packages/starlette/middleware/`
- `__init__.py` (1 KB) — tipos: _MiddlewareFactory, Middleware
- `authentication.py` (2 KB) — tipos: AuthenticationMiddleware
- `base.py` (10 KB) — tipos: _CachedRequest, BaseHTTPMiddleware, _StreamingResponse
- `body_limit.py` (5 KB) — tipos: _Missing, _RequestBodyTooLarge, _RequestBodyLimitResponseSent, RequestBodyLimitMiddleware
- `cors.py` (8 KB) — tipos: CORSMiddleware
- `errors.py` (8 KB) — tipos: ServerErrorMiddleware
- `exceptions.py` (3 KB) — tipos: ExceptionMiddleware
- `gzip.py` (9 KB) — tipos: GZipMiddleware, IdentityResponder, GZipResponder
- `httpsredirect.py` (1 KB) — tipos: HTTPSRedirectMiddleware
- `opentelemetry.py` (6 KB) — tipos: OpenTelemetryMiddleware
- `sessions.py` (5 KB) — tipos: SessionMiddleware, Session
- `trustedhost.py` (2 KB) — tipos: TrustedHostMiddleware
- `wsgi.py` (5 KB) — tipos: WSGIMiddleware, WSGIResponder

### `nuvem_mcp_hub/.venv/Lib/site-packages/starlette/`
- `requests.py` (13 KB) — tipos: ClientDisconnect, HTTPConnection, Request
- `responses.py` (23 KB) — tipos: Response, HTMLResponse, PlainTextResponse, JSONResponse
- `routing.py` (30 KB) — tipos: NoMatchFound, Match, BaseRoute, Route
- `schemas.py` (5 KB) — tipos: OpenAPIResponse, EndpointInfo, BaseSchemaGenerator, SchemaGenerator
- `staticfiles.py` (9 KB) — tipos: NotModifiedResponse, StaticFiles
- `status.py` (6 KB) — (sem cabeçalho)
- `templating.py` (5 KB) — tipos: _TemplateResponse, Jinja2Templates
- `testclient.py` (23 KB) — tipos: _WrapASGI2, _AsyncBackend, _Upgrade, WebSocketDenialResponse
- `types.py` (1 KB) — (sem cabeçalho)
- `websockets.py` (8 KB) — tipos: WebSocketState, WebSocketDisconnect, WebSocketDisconnected, WebSocket

### `nuvem_mcp_hub/.venv/Lib/site-packages/starlette-1.10.0.dist-info/licenses/`
- `LICENSE.md` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tenacity/`
- `__init__.py` (25 KB) — tipos: IterState, TryAgain, DoAttempt, DoSleep
- `_utils.py` (3 KB) — tipos: LoggerProtocol
- `after.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tenacity/asyncio/`
- `__init__.py` (8 KB) — tipos: AsyncRetrying
- `retry.py` (4 KB) — tipos: async_retry_base, retry_if_exception, retry_if_result, retry_any

### `nuvem_mcp_hub/.venv/Lib/site-packages/tenacity/`
- `before.py` (1 KB) — (sem cabeçalho)
- `before_sleep.py` (2 KB) — (sem cabeçalho)
- `nap.py` (1 KB) — tipos: sleep_using_event
- `retry.py` (9 KB) — tipos: retry_base, _retry_never, _retry_always, retry_if_exception
- `stop.py` (4 KB) — tipos: stop_base, stop_any, stop_all, _stop_never
- `tornadoweb.py` (2 KB) — tipos: TornadoRetrying
- `wait.py` (9 KB) — tipos: wait_base, wait_fixed, wait_none, wait_random

### `nuvem_mcp_hub/.venv/Lib/site-packages/termcolor/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `__main__.py` (3 KB) — (sem cabeçalho)
- `termcolor.py` (6 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/bose/`
- `test_binary_mapping.py` (21 KB) — tipos: TestBoseWordMapping, TestBoseSentencesMapping
- `test_bosonic.py` (46 KB) — tipos: TestBoseWord, TestBoseWordArithmetic, TestBoseSentence, TestBoseSentenceArithmetic
- `test_christiansen_mapping.py` (13 KB) — tipos: TestBoseWordMapping, TestBoseSentencesMapping
- `test_unary_mapping.py` (19 KB) — tipos: TestBoseWordMapping, TestBoseSentenceMapping

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/capture/autograph/`
- `conftest.py` (1 KB) — (sem cabeçalho)
- `test_autograph.py` (23 KB) — tipos: TestPennyLaneTransformer, TestIntegration, TestCodePrinting, TestDisableAutograph
- `test_autograph_array_update.py` (5 KB) — tipos: TestUnsupportedArrayUpdates
- `test_autograph_for_loop.py` (25 KB) — tipos: TestCustomRangeAndEnumeration, TestForLoops, TestErrors, TestPennyLaneForLoops
- `test_autograph_item_assignment.py` (8 KB) — (sem cabeçalho)
- `test_autograph_logical_ops.py` (14 KB) — tipos: TestAnd, TestOr, TestNot
- `test_autograph_while_loop.py` (6 KB) — tipos: TestWhileLoops
- `test_helpers.py` (2 KB) — (sem cabeçalho)
- `test_if_else.py` (10 KB) — tipos: TestConditionals

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/capture/`
- `capture_utils.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/capture/gradients/`
- `test_capture_diff.py` (28 KB) — tipos: TestGradJacobian, TestGrad, TestJacobian
- `test_capture_jvp.py` (8 KB) — tipos: TestErrors, TestCapturingJVP
- `test_capture_value_and_grad.py` (7 KB) — (sem cabeçalho)
- `test_capture_vjp.py` (8 KB) — tipos: TestErrors, TestCapturingVJP

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/capture/`
- `test_base_interpreter.py` (30 KB) — tipos: SimplifyInterpreter, ConstAdder, TestHigherOrderPrimitiveRegistrations, TestDynamicShapes
- `test_capture_cond.py` (36 KB) — tipos: TestCond, TestCondReturns, TestCondCircuits, TestPytree
- `test_capture_for_loop.py` (30 KB) — tipos: TestCaptureForLoop, TestDynamicShapes, TestCaptureCircuitsForLoop
- `test_capture_mid_measure.py` (20 KB) — tipos: TestMidMeasureUnit, TestMidMeasureCapture, TestMidMeasureExecute
- `test_capture_module.py` (1 KB) — (sem cabeçalho)
- `test_capture_pauli_measure.py` (3 KB) — tipos: TestPauliMeasure
- `test_capture_subroutine.py` (4 KB) — tipos: TestCaptureUse
- `test_capture_transforms.py` (26 KB) — tipos: TestCaptureTransforms, TestTapeTransformFallback
- `test_capture_while_loop.py` (20 KB) — tipos: TestCaptureWhileLoop, TestCaptureCircuitsWhileLoop, TestCaptureWhileLoopDynamicShapes
- `test_custom_primitives.py` (2 KB) — (sem cabeçalho)
- `test_dynamic_shapes.py` (7 KB) — tipos: TestDyanmicShapes
- `test_make_plxpr.py` (7 KB) — tipos: TestMakePLxPR, TestAutoGraphIntegration
- `test_measurements_capture.py` (25 KB) — tipos: TestCounts, TestExpvalVar, TestProbs, TestSample
- `test_meta_type.py` (2 KB) — (sem cabeçalho)
- `test_nested_plxpr.py` (18 KB) — tipos: TestAdjointQfunc, TestAdjointDynamicShapes, TestCtrlQfunc, TestCtrlDynamicShapeInput
- `test_operators.py` (18 KB) — tipos: TestSpecialOps, TestTemplates, TestOpmath, TestAbstractDunders
- `test_switches.py` (2 KB) — (sem cabeçalho)
- `test_templates.py` (54 KB) — tipos: TestModifiedTemplates

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/capture/transforms/`
- `test_capture_cancel_inverses.py` (20 KB) — tipos: TestCancelInversesInterpreter
- `test_capture_commute_controlled.py` (26 KB) — tipos: TestCommuteControlledInterpreter, TestCommuteControlledHigherOrderPrimitives, TestCommuteControlledPLXPR
- `test_capture_decompose.py` (24 KB) — tipos: TestDecomposeInterpreter, TestControlledDecompositions
- `test_capture_defer_measurements.py` (25 KB) — tipos: TestDeferMeasurementsInterpreter, TestDeferMeasurementsHigherOrderPrimitives
- `test_capture_graph_decompose.py` (24 KB) — tipos: CustomOpDynamicWireDecomp, LargeOpDynamicWireDecomp, TestDecomposeInterpreterGraphEnabled
- `test_capture_merge_amplitude_embedding.py` (40 KB) — tipos: TestRepeatedQubitTransformErrors, TestMergeAmplitudeEmbeddingInterpreter, TestHigherOrderPrimitiveIntegration, TestDynamicWiresControlFlowPrimitivesIntegration
- `test_capture_merge_rotations.py` (28 KB) — tipos: TestMergeRotationsInterpreter, TestHigherOrderPrimitiveIntegration, TestExpandPlxprTransformIntegration
- `test_capture_single_qubit_fusion.py` (30 KB) — tipos: TestSingleQubitFusionInterpreter, TestSingleQubitFusionHigherOrderPrimitives, TestSingleQubitFusionPLXPR
- `test_capture_unitary_to_rot.py` (18 KB) — tipos: TestUnitaryToRotInterpreter, TestHigherOrderPrimitiveIntegration, TestExpandPlxprTransformIntegration
- `test_expand_plxpr_transforms.py` (11 KB) — tipos: TestExpandTransformsInterpreter, TestExpandPlxprTransforms
- `test_mcm_execution.py` (14 KB) — tipos: TestExecutionAnalytic, TestExecutionFiniteShots

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/capture/workflow/`
- `test_capture_finite_diff.py` (4 KB) — tipos: TestGradients
- `test_capture_qnode.py` (62 KB) — tipos: TestShots, TestUserTransforms, TestDevicePreprocessing, TestDifferentiation
- `test_jvp_integration.py` (5 KB) — tipos: TestJVPIntegration

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/circuit_graph/`
- `test_circuit_graph.py` (15 KB) — tipos: CustomOpDepth2, CustomOpDepth3, CustomOpDepth4, TestCircuitGraph
- `test_circuit_graph_hash.py` (24 KB) — tipos: TestCircuitGraphHash, TestQNodeCircuitHashIntegration, TestQNodeCircuitHashDifferentHashIntegration

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/concurrency/`
- `test_executors_local.py` (9 KB) — tipos: TestExecutorBackends, TestLocalExecutor

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/`
- `conftest.py` (11 KB) — tipos: DummyDevice

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/control_flow/`
- `test_for_loop.py` (2 KB) — (sem cabeçalho)
- `test_while_loop.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/data/attributes/operator/`
- `test__wires.py` (3 KB) — tipos: TestWiresToJson
- `test_operator.py` (8 KB) — tipos: TestDatasetOperatorObservable, TestDatasetArithmeticOperators, TestDatasetOperator

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/data/attributes/`
- `test_array.py` (3 KB) — tipos: TestDatasetArray
- `test_dict.py` (4 KB) — tipos: TestDatasetDict
- `test_json.py` (1 KB) — tipos: TestDatasetJSON
- `test_list.py` (6 KB) — tipos: TestList
- `test_molecule_.py` (3 KB) — tipos: TestDatasetMolecule
- `test_none.py` (2 KB) — tipos: TestDatasetsNone
- `test_pytree.py` (3 KB) — tipos: CustomNode, TestDatasetPyTree
- `test_scalar.py` (2 KB) — tipos: TestDatasetScalar
- `test_serialization.py` (7 KB) — tipos: CustomNode
- `test_sparse_array.py` (2 KB) — tipos: TestDatasetsSparseArray
- `test_string.py` (1 KB) — tipos: TestDatasetString
- `test_tuple.py` (2 KB) — tipos: TestDatasetTuple

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/data/base/`
- `test_attribute.py` (12 KB) — tipos: TestAttributeInfo, NoDefaultAttribute, TestAttribute
- `test_hdf5.py` (3 KB) — (sem cabeçalho)
- `test_mapper.py` (3 KB) — tipos: TestMapper
- `test_typing_util.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/data/data_manager/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `support.py` (78 KB) — (sem cabeçalho)
- `test_dataset_access.py` (26 KB) — tipos: TestLoadInteractive, TestMiscHelpers, TestGetGraphql
- `test_foldermap.py` (11 KB) — tipos: TestFolderMapView
- `test_graphql.py` (1 KB) — tipos: TestGetGraphql
- `test_params.py` (6 KB) — tipos: TestParamArg, TestDescription
- `test_progress.py` (7 KB) — tipos: TestProgress, TestDefaultProgress

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/data/`
- `test_dataset.py` (14 KB) — tipos: MyDataset, TestDataset
- `test_namespace.py` (14 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/debugging/`
- `test_debugger.py` (4 KB) — tipos: _DecomposingOp, TestQueuePollution
- `test_PLDB.py` (10 KB) — tipos: TestPLDB
- `test_snapshots.py` (28 KB) — tipos: TestSnapshotTape, TestSnapshotGeneral, TestSnapshotSupportedQNode, TestSnapshotUnsupportedQNode

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/decomposition/`
- `conftest.py` (5 KB) — (sem cabeçalho)
- `test_collect_resource_ops.py` (5 KB) — tipos: TestCollectResourceOps
- `test_decomp_utils.py` (3 KB) — (sem cabeçalho)
- `test_decomposition_graph.py` (39 KB) — tipos: CustomOp, MultiWireOp, AnotherOp, TestDecompositionGraph
- `test_decomposition_rule.py` (40 KB) — tipos: CustomOp, TestDecompositionRule, TestDecompCollection, CustomParametrizedOp
- `test_gate_set.py` (5 KB) — tipos: TestGateSet
- `test_reconstructor.py` (3 KB) — (sem cabeçalho)
- `test_resources.py` (21 KB) — tipos: TestResources, DummyOp, TestCompressedResourceOp, TestResourceRep
- `test_symbolic_decomposition.py` (36 KB) — tipos: CustomOpWithoutReconstructor, CustomOpWithReconstructor, TestAdjointDecompositionRules, TestPowDecomposition

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/`
- `default_qubit_legacy.py` (41 KB) — tipos: DefaultQubitLegacy
- `device_shots_to_analytic.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/devices/`
- `conftest.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/devices/default_qubit/`
- `test_default_qubit.py` (88 KB) — tipos: TestSupportsDerivatives, TestBasicCircuit, TestSampleMeasurements, TestExecutingBatches
- `test_default_qubit_native_mcm.py` (15 KB) — tipos: TestJaxIntegration
- `test_default_qubit_plxpr.py` (8 KB) — tipos: TestPreprocess, TestExecution, TestJVP
- `test_default_qubit_preprocessing.py` (47 KB) — tipos: NoMatOp, MatOp, MyTemplate, CustomIsingXX
- `test_default_qubit_tracking.py` (10 KB) — tipos: TestTracking

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/devices/default_tensor/`
- `test_default_tensor.py` (26 KB) — tipos: TestSupportedGatesAndObservables, TestSupportsDerivatives, TestJaxSupport, TestMCMs
- `test_scalability.py` (4 KB) — tipos: TestMultiQubitGates, TestMultiQubitMeasurements
- `test_tensor_expval.py` (13 KB) — tipos: TestExpval, TestOperatorArithmetic, TestTensorExpval
- `test_tensor_var.py` (13 KB) — tipos: TestVar, TestOperatorArithmetic, TestTensorVar

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/devices/modifiers/`
- `test_all_modifiers.py` (4 KB) — tipos: TestModifierDefaultBeahviour
- `test_simulator_tracking.py` (7 KB) — (sem cabeçalho)
- `test_single_tape_support.py` (6 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/devices/qubit/`
- `test_adjoint_jacobian.py` (30 KB) — tipos: TestAdjointJacobian, TestAdjointJacobianState, TestAdjointJVP, TestAdjointVJP
- `test_apply_operation.py` (82 KB) — tipos: TestSparseOperation, TestTwoQubitStateSpecialCases, TestApplyParametrizedEvolution, TestSnapshot
- `test_dq_interpreter.py` (22 KB) — tipos: TestSampling, TestCustomPrimitiveRegistrations, TestClassicalComponents, TestDynamicShapes
- `test_initialize_state.py` (6 KB) — tipos: TestInitializeState
- `test_jaxpr_adjoint_jvp.py` (8 KB) — tipos: TestErrors, TestCorrectResults
- `test_measure.py` (19 KB) — tipos: TestCurrentlyUnsupportedCases, TestMeasurementDispatch, TestMeasurements, TestBroadcasting
- `test_sampling.py` (49 KB) — tipos: TestSampleState, TestMeasureSamples, TestInvalidStateSamples, TestRenormalization
- `test_simulate.py` (62 KB) — tipos: TestCurrentlyUnsupportedCases, TestSparsePipeline, TestStatePrepBase, TestBasicCircuit

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/devices/qubit_mixed/`
- `conftest.py` (2 KB) — (sem cabeçalho)
- `test_qubit_mixed_apply_operation.py` (41 KB) — tipos: TestOperation, TestApplyGroverOperator, TestApplyMultiControlledX, TestApplyChannel
- `test_qubit_mixed_initialize_state.py` (5 KB) — tipos: TestInitializeState
- `test_qubit_mixed_measure.py` (29 KB) — tipos: TestCurrentlyUnsupportedCases, TestMeasurementDispatch, TestMeasurements, TestExpValAnalytical
- `test_qubit_mixed_preprocessing.py` (16 KB) — tipos: NoMatOp, NoMatNoDecompOp, TestPreprocessing
- `test_qubit_mixed_sampling.py` (23 KB) — tipos: TestSampleState, TestMeasurements, TestBatchedOperations, TestJaxSampling
- `test_qubit_mixed_simulate.py` (19 KB) — tipos: TestResultInterface, TestStatePrepBase, TestBasicCircuit, TestBroadcasting

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/devices/qutrit_mixed/`
- `conftest.py` (2 KB) — (sem cabeçalho)
- `test_qutrit_mixed_apply_operation.py` (22 KB) — tipos: CustomChannel, TestSnapshot, TestOperation, TestChannels
- `test_qutrit_mixed_initialize_state.py` (4 KB) — tipos: TestInitializeState
- `test_qutrit_mixed_measure.py` (23 KB) — tipos: TestCurrentlyUnsupportedCases, TestMeasurementDispatch, TestMeasurements, TestExpValAnalytical
- `test_qutrit_mixed_preprocessing.py` (13 KB) — tipos: NoMatOp, NoMatNoDecompOp, TestPreprocessing, TestPreprocessingIntegration
- `test_qutrit_mixed_sampling.py` (31 KB) — tipos: TestSampleState, TestMeasureWithSamples, TestInvalidSampling, TestBroadcasting
- `test_qutrit_mixed_simulate.py` (28 KB) — tipos: TestCurrentlyUnsupportedCases, TestStatePrepBase, TestBasicCircuit, TestBroadcasting
- `test_qutrit_mixed_tracking.py` (8 KB) — tipos: TestTracking, TestExecuteTracker

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/devices/`
- `test_capabilities.py` (27 KB) — tipos: TestTOML, TestDeviceCapabilities
- `test_default_clifford.py` (25 KB) — (sem cabeçalho)
- `test_default_gaussian.py` (32 KB) — tipos: TestExceptions, TestAuxillaryFunctions, TestGates, TestStates
- `test_default_mixed.py` (6 KB) — tipos: TestDefaultMixedInit, TestDefaultMixedTrainability
- `test_default_qutrit.py` (73 KB) — tipos: TestApply, TestExpval, TestVar, TestSample
- `test_default_qutrit_mixed.py` (64 KB) — tipos: TestDeviceProperties, TestSupportsDerivatives, TestBasicCircuit, TestSampleMeasurements
- `test_device_api.py` (31 KB) — tipos: TestDeviceCapabilities, TestSetupExecutionConfig, TestPreprocessTransforms, TestMinimalDevice
- `test_execution_config.py` (14 KB) — tipos: TestFrozenMapping, TestExecutionConfig, TestMCMConfig
- `test_legacy_device.py` (43 KB) — tipos: TestDeviceSupportedLogic, TestInternalFunctions, TestClassmethods, TestOperations
- `test_legacy_facade.py` (18 KB) — tipos: DummyDevice, TestGradientSupport
- `test_lightning_qubit.py` (4 KB) — tipos: TestDtypePreserved
- `test_null_qubit.py` (51 KB) — tipos: TestSupportsDerivatives, TestBasicCircuit, TestSampleMeasurements, TestExecutingBatches
- `test_preprocess.py` (42 KB) — tipos: NoMatOp, NoMatNoDecompOp, InfiniteOp, TestPrivateHelpers
- `test_qubit_device.py` (63 KB) — tipos: TestOperations, TestObservables, TestParameters, TestExtractStatistics
- `test_qutrit_device.py` (44 KB) — tipos: TestOperations, TestObservables, TestParameters, TestExtractStatistics
- `test_reference_qubit.py` (1 KB) — (sem cabeçalho)
- `test_tracker.py` (9 KB) — tipos: TestTrackerCoreBehavior, TestDefaultTrackerIntegration

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/docs/`
- `test_supported_confs.py` (23 KB) — tipos: TestSupportedConfs

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/drawer/`
- `test_draw.py` (49 KB) — tipos: TestLabelling, TestDecimals, TestMatrixParameters, TestMaxLength
- `test_draw_catalyst.py` (8 KB) — tipos: TestCatalystDraw, TestCatalystDrawMpl
- `test_draw_mpl.py` (23 KB) — tipos: TestLevelExpansionStrategy, TestKwargs, TestWireBehaviour, TestMPLIntegration
- `test_drawable_layers.py` (7 KB) — tipos: TestRecursiveFindLayer, TestDrawableLayers
- `test_drawer_utils.py` (18 KB) — tipos: TestDefaultWireMap, TestDefaultBitMap, TestConvertWireOrder, TestUnwrapControls
- `test_label.py` (2 KB) — tipos: TestLabelledOp
- `test_mpldrawer.py` (39 KB) — tipos: TestInitialization, TestLabels, TestBoxGate, TestCTRL
- `test_style.py` (7 KB) — (sem cabeçalho)
- `test_tape_mpl.py` (41 KB) — tipos: TestLabelling, TestWires, TestSpecialGates, TestControlledGates
- `test_tape_text.py` (33 KB) — tipos: TestHelperFunctions, TestEmptyTapes, TestLabeling, TestDecimals

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/`
- `dummy_debugger.py` (1 KB) — tipos: Debugger

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/estimator/ops/`
- `test_estimator_controlled.py` (42 KB) — tipos: TestCH, TestCY, TestCZ, TestCSWAP
- `test_estimator_identity.py` (7 KB) — tipos: TestIdentity, TestGlobalPhase
- `test_estimator_matrix_ops.py` (7 KB) — tipos: TestResourceQubitUnitary
- `test_estimator_non_parameteric.py` (25 KB) — tipos: TestHadamard, TestSWAP, TestS, TestT
- `test_estimator_parametric_multi_qubit.py` (20 KB) — tipos: TestMultiRZ, TestPauliRot, TestPCPhase
- `test_estimator_parametric_single_qubit.py` (15 KB) — tipos: TestPauliRotation, TestRot, TestPhaseShift
- `test_estimator_qchem.py` (3 KB) — tipos: TestSingleExcitation
- `test_estimator_symbolics.py` (27 KB) — tipos: DummyOp, TestAdjoint, TestControlled, TestPow

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/estimator/templates/`
- `test_estimator_comparators.py` (15 KB) — tipos: TestSingleQubitComparator, TestTwoQubitComparator, TestIntegerComparator, TestRegisterComparator
- `test_estimator_qsp.py` (20 KB) — tipos: DummyOp, TestQSVT, TestQSP, TestGQSP
- `test_estimator_qubitize.py` (10 KB) — tipos: TestQubitizeTHC
- `test_estimator_select.py` (19 KB) — tipos: TestSelectTHC, TestSelectPauli
- `test_estimator_stateprep.py` (69 KB) — tipos: TestBasisStatePrep, TestUniformStatePrep, TestAliasSampling, TestMPSPrep
- `test_estimator_subroutines.py` (122 KB) — tipos: TestResourceOutOfPlaceSquare, TestIQP, TestHybridQRAM, TestSelectOnlyQRAM
- `test_estimator_trotter.py` (37 KB) — tipos: TestResourceTrotterProduct, TestTrotterCDF, TestTrotterTHC, TestTrotterVibrational

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/estimator/`
- `test_compact_hamiltonian.py` (17 KB) — tipos: TestPauliHamiltonian
- `test_config_class.py` (9 KB) — tipos: DummyOp, TestResourceConfig
- `test_estimate.py` (19 KB) — tipos: DummyCNOT, DummyHadamard, DummyT, DummyZ
- `test_estimator_first_quantization.py` (13 KB) — (sem cabeçalho)
- `test_estimator_mapping.py` (24 KB) — tipos: TestMapToResourceOp
- `test_estimator_measurement.py` (2 KB) — (sem cabeçalho)
- `test_estimator_resOp.py` (25 KB) — tipos: DummyX, DummyQFT, DummyQSVT, DummyTrotterProduct
- `test_estimator_resources.py` (14 KB) — tipos: DummyResOp, TestResources
- `test_estimator_second_quantization.py` (13 KB) — (sem cabeçalho)
- `test_wires_manager.py` (9 KB) — tipos: TestWireResourceManager, TestAllocate, TestDeallocate

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/fermi/`
- `test_bravyi_kitaev.py` (29 KB) — (sem cabeçalho)
- `test_fermi_mapping.py` (27 KB) — (sem cabeçalho)
- `test_fermionic.py` (48 KB) — tipos: TestFermiWord, TestFermiWordArithmetic, TestFermiSentence, TestFermiSentenceArithmetic
- `test_fermionic_operators.py` (2 KB) — tipos: TestFermiC, TestFermiA
- `test_parity_mapping.py` (29 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/fourier/`
- `test_circuit_spectrum.py` (7 KB) — tipos: TestCircuits, TestInterfaces
- `test_coefficients.py` (13 KB) — tipos: TestExceptions, TestFourierCoefficientSingleVariable, TestFourierCoefficientCircuits, TestAntiAliasing
- `test_fourier_utils.py` (3 KB) — (sem cabeçalho)
- `test_mark.py` (2 KB) — tipos: TestMarkedOp
- `test_qnode_spectrum.py` (20 KB) — tipos: TestHelpers, TestCircuits, TestAutograd, TestTorch
- `test_reconstruct.py` (42 KB) — tipos: Lambda, TestErrors, TestWarnings, TestReconstructEqu
- `test_visualize.py` (12 KB) — tipos: TestValidateCoefficients, TestInvalidAxesPassing, TestReturnType

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/ftqc/`
- `test_cond_measure.py` (11 KB) — tipos: TestCondMeas, TestValidation, TestWorkflows
- `test_decomposition.py` (23 KB) — tipos: TestGateSetDecomposition, TestMBQCFormalismConversion
- `test_ftqc_graph_state_prep.py` (26 KB) — tipos: TestGraphStatePrep, TestMakeGraphState, TestGraphStateInvariantUnderInternalGraphOrdering
- `test_ftqc_lattice.py` (5 KB) — tipos: TestLattice, TestGenerateLattice
- `test_mbqc_gates.py` (6 KB) — tipos: TestIndividualGates
- `test_operations.py` (3 KB) — tipos: TestRotXZX
- `test_parametric_mid_measure.py` (39 KB) — tipos: TestParametricMidMeasure, TestMidMeasureXAndY, TestMeasureFunctions, TestDrawParametricMidMeasure
- `test_pauli_tracker.py` (11 KB) — tipos: TestPauliTracker, TestOfflineCorrection
- `test_primitives.py` (1 KB) — (sem cabeçalho)
- `test_qubit_graph.py` (27 KB) — tipos: TestQubitGraphsInitialization, TestQubitGraphConnectivityAttributes, TestQubitGraphOperations, TestQubitGraphIterationMethods
- `test_utils.py` (11 KB) — tipos: TestQubitMgr

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/`
- `gate_data.py` (19 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/gpu/`
- `test_gpu_torch.py` (8 KB) — tipos: TestTorchGPUDevice, TestTorchMultiGPUDevice

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/gradients/core/`
- `test_adjoint_diff.py` (16 KB) — tipos: TestAdjointJacobian
- `test_adjoint_metric_tensor.py` (22 KB) — tipos: TestAdjointMetricTensorTape, TestAdjointMetricTensorQNode, TestAdjointMetricTensorDifferentiability
- `test_fisher.py` (20 KB) — tipos: TestMakeProbs, TestComputeClassicalFisher, TestIntegration, TestInterfacesClassicalFisher
- `test_general_shift_rules.py` (19 KB) — tipos: TestEigvalsToFrequencies, TestFrequenciesToPeriod, TestIterateShiftRuleWithMultipliers, TestGenerateShiftRule
- `test_gradient_transform.py` (29 KB) — tipos: TestGradAnalysis, TestGradMethodValidation, TestChooseParams, TestGradientTransformIntegration
- `test_hadamard_gradient.py` (64 KB) — tipos: TestHadamardValidation, TestDifferentModes, TestHadamardGrad, TestHadamardGradEdgeCases
- `test_jvp.py` (37 KB) — tipos: TestComputeJVPSingle, TestJVP, TestJVPGradients, TestBatchJVP
- `test_metric_tensor.py` (61 KB) — tipos: TestMetricTensor, TestFullMetricTensor, TestDifferentiabilityDiag, TestDifferentiability
- `test_pulse_gradient.py` (72 KB) — tipos: TestSplitEvolOps, TestSplitEvolTapes, TestParshiftAndIntegrate, TestStochPulseGradErrors
- `test_pulse_odegen.py` (62 KB) — tipos: TestOneParameterGenerators, TestOneParameterPauliRotCoeffs, TestNonzeroCoeffsAndWords, TestInsertOp
- `test_vjp.py` (24 KB) — tipos: TestComputeVJP, TestVJP, TestVJPGradients, TestBatchVJP

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/gradients/finite_diff/`
- `test_finite_diff_jvp.py` (6 KB) — (sem cabeçalho)
- `test_finite_difference.py` (43 KB) — tipos: TestCoeffs, TestFiniteDiff, TestFiniteDiffIntegration, TestFiniteDiffGradients
- `test_finite_difference_shot_vec.py` (45 KB) — tipos: TestFiniteDiff, TestFiniteDiffIntegration, TestFiniteDiffGradients, TestReturn
- `test_spsa_gradient.py` (45 KB) — tipos: TestRademacherSampler, TestSpsaGradient, TestSpsaGradientIntegration, TestSpsaGradientDifferentiation
- `test_spsa_gradient_shot_vec.py` (49 KB) — tipos: TestSpsaGradient, TestSpsaGradientIntegration, TestSpsaGradientDifferentiation, TestReturn

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/gradients/parameter_shift/`
- `test_cv_gradients.py` (13 KB) — tipos: PolyN, TestCVGradient
- `test_parameter_shift.py` (175 KB) — tipos: TestEvaluateGradient, RY_with_F, RX_with_F, RX_par_dep_recipe
- `test_parameter_shift_cv.py` (46 KB) — tipos: TestGradAnalysis, TestTransformObservable, TestParameterShiftLogic, TestExpectationQuantumGradients
- `test_parameter_shift_hessian.py` (72 KB) — tipos: TestProcessArgnum, TestCollectRecipes, TestGenerateOffDiagTapes, TestParameterShiftHessian
- `test_parameter_shift_shot_vec.py` (88 KB) — tipos: RY_with_F, RX_with_F, RX_par_dep_recipe, TestParamShift

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/helpers/`
- `mcm_utils.py` (5 KB) — (sem cabeçalho)
- `stat_utils.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/io/qasm_interpreter/`
- `test_interpreter.py` (49 KB) — tipos: TestBuiltIns, TestIO, TestMeasurementReset, TestControlFlow

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/io/`
- `test_io.py` (14 KB) — tipos: MockPluginConverter, TestLoad, TestOpenQasm
- `test_qasm.py` (25 KB) — tipos: TestToQasmUnitTests, TestQNodeQasmIntegrationTests, TestQASMConformanceTests
- `test_qualtran_io.py` (58 KB) — tipos: TestFromBloq, TestToBloqDecomposition, TestToBloqEstimator

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/kernels/`
- `test_kernels.py` (29 KB) — tipos: TestKernelMatrix, TestKernelPolarity, TestKernelTargetAlignment, TestRegularization

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/liealg/`
- `test_cartan_decomp.py` (8 KB) — tipos: TestCartanDecomposition, TestCheckFunctions, TestInvolutions
- `test_center.py` (4 KB) — (sem cabeçalho)
- `test_horizontal_cartan_subalgebra.py` (20 KB) — tipos: TestCartanSubalgebra, TestChangeBasisAdRep, TestData, TestAdjvecToOp
- `test_involutions.py` (10 KB) — tipos: TestMatrixConstructors, TestInvolutionExceptions, TestInvolutions
- `test_lie_closure.py` (19 KB) — tipos: TestLieClosure, TestLieClosureDense, TestLieClosureInterfaces
- `test_structure_constants.py` (7 KB) — tipos: TestAdjointRepr, TestInterfacesStructureConstants

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/logging/`
- `test_logging_autograd.py` (7 KB) — tipos: TestLogging

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/math/`
- `test_basic_math.py` (4 KB) — tipos: TestCeilLog2, TestFrobeniusInnerProduct
- `test_binary_linalg.py` (20 KB) — tipos: TestIntToBinary, TestBinaryDecimals, TestBinaryFiniteReducedRowEchelon, TestBinaryRank
- `test_catalyst_math.py` (1 KB) — (sem cabeçalho)
- `test_choi.py` (3 KB) — (sem cabeçalho)
- `test_decomposition_math.py` (2 KB) — (sem cabeçalho)
- `test_density_matrices.py` (17 KB) — tipos: TestDensityMatrixFromStateVectors, TestDensityMatrixFromMatrix, TestDensityMatrixBroadcasting
- `test_entropies_math.py` (21 KB) — tipos: TestPurity, TestVonNeumannEntropy, TestMutualInformation, TestEntanglementEntropy
- `test_expectation_value.py` (7 KB) — tipos: TestExpectationValueMath
- `test_fidelity_math.py` (15 KB) — tipos: TestFidelityMath, TestGradient
- `test_functions.py` (96 KB) — tipos: TestGetMultiTensorbox, TestAllCloseSparse, TestCast, TestConcatenate
- `test_givens_rotations.py` (17 KB) — (sem cabeçalho)
- `test_init.py` (3 KB) — tipos: TestNumpyMimicForFFT, TestIsRealObjOrClose
- `test_is_abstract.py` (5 KB) — tipos: TestTensorFlow, TestJAX
- `test_is_independent.py` (14 KB) — tipos: TestIsIndependentAutograd, TestIsIndependentJax, TestIsIndependentTorch, TestOther
- `test_math_grad.py` (6 KB) — tipos: TestGrad, TestJacobian, TestJacobianPytreeOutput
- `test_matrix_manipulation.py` (52 KB) — tipos: TestExpandMatrix, TestExpandMatrixQutrit, TestExpandMatrixSparse, TestReduceMatrices
- `test_multi_dispatch.py` (13 KB) — tipos: TestMatmul, TestDetach, TestNorm, TestSVD
- `test_trace_distance_math.py` (11 KB) — tipos: TestTraceDistanceMath

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/measurements/`
- `test_classical_shadow.py` (42 KB) — tipos: TestProcessState, TestProcessDensityMatrix, TestClassicalShadow, TestExpvalMeasurement
- `test_counts.py` (38 KB) — tipos: TestCounts, TestProcessSamples, TestCountsIntegration, TestProcessCounts
- `test_expval.py` (15 KB) — tipos: TestExpval
- `test_measurements.py` (19 KB) — tipos: NotValidMeasurement, TestStatisticsQueuing, TestProperties, TestDiagonalizingGates
- `test_measurements_legacy.py` (6 KB) — tipos: NotValidMeasurement, TestSampleMeasurement, TestStateMeasurement, TestMeasurementTransform
- `test_mutual_info.py` (20 KB) — tipos: TestMutualInfoUnitTests, TestIntegration
- `test_null_measurement.py` (2 KB) — (sem cabeçalho)
- `test_probs.py` (35 KB) — tipos: TestProbs
- `test_purity_measurement.py` (16 KB) — tipos: TestPurityUnitTest, TestPurityIntegration
- `test_sample.py` (24 KB) — tipos: TestSample, TestJAXCompatibility, TestSampleProcessCounts
- `test_shots.py` (13 KB) — tipos: TestAbstractShots, TestShotCopies, TestShotsConstruction, TestProperties
- `test_state.py` (39 KB) — tipos: TestStateMP, TestDensityMatrixMP, TestState, TestDensityMatrix
- `test_var.py` (10 KB) — tipos: TestVar
- `test_vn_entropy.py` (16 KB) — tipos: TestInitialization, TestIntegration

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/noise/`
- `test_add_noise.py` (25 KB) — tipos: TestAddNoise, TestAddNoiseInterface, TestAddNoiseLevels, TestGetTransformProgramHelper
- `test_conditionals.py` (16 KB) — tipos: TestNoiseConditionals, TestNoiseFunctions
- `test_insert_ops.py` (21 KB) — tipos: TestInsert
- `test_mitigate.py` (34 KB) — tipos: TestMitigateWithZNE, TestMitiqIntegration, TestDifferentiableZNE
- `test_noise_model.py` (8 KB) — tipos: TestNoiseModels

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/numpy/`
- `test_numpy_random.py` (4 KB) — tipos: TestGeneratorDistributions, Test_default_rng
- `test_numpy_wrapper.py` (19 KB) — tipos: TestExtractTensors, TestTensor, TestNumpyIntegration, TestAutogradIntegration
- `test_pickling.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/ops/functions/`
- `conftest.py` (8 KB) — (sem cabeçalho)
- `test_assert_valid.py` (19 KB) — tipos: TestDecompositionErrors, TestBadMatrix, TestBadCopyComparison, BadPickling0
- `test_bind_new_parameters.py` (15 KB) — (sem cabeçalho)
- `test_commutator.py` (8 KB) — tipos: TestcommPauli, TestcommPauliFalse
- `test_dot.py` (18 KB) — tipos: TestDotSum, TestDotPauliSentence
- `test_eigvals.py` (19 KB) — tipos: TestSingleOperation, TestMultipleOperations, TestCompositeOperations, TestTemplates
- `test_equal.py` (119 KB) — tipos: TestEqual, TestPauliErrorEqual, TestPauliWordsEqual, TestPauliSentencesEqual
- `test_evolve.py` (3 KB) — tipos: TestEvolveConstructor
- `test_generator.py` (18 KB) — tipos: CustomOp, ObservableOp, TensorOp, HamiltonianOp
- `test_is_commuting.py` (28 KB) — tipos: TestGetTargetName, TestCheckMatCommutation, TestControlledOps, TestCommutingFunction
- `test_is_hermitian.py` (3 KB) — tipos: TestIsHermitian
- `test_is_unitary.py` (3 KB) — tipos: TestIsUnitary
- `test_iterative_qpe.py` (9 KB) — tipos: TestIQPE
- `test_map_wires.py` (7 KB) — tipos: TestMapWiresOperators, TestMapWiresTapes, TestMapWiresQNodes, TestMapWiresCallables
- `test_matrix.py` (35 KB) — tipos: TestSingleOperation, TestMultipleOperations, TestWithParameterBroadcasting, TestCustomWireOrdering
- `test_simplify.py` (7 KB) — tipos: TestSimplifyOperators, TestSimplifyTapes, TestSimplifyQNodes, TestSimplifyCallables

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/ops/op_math/decompositions/`
- `test_grid_problems.py` (8 KB) — tipos: TestEllipse, TestEllipseState, TestGridOp, TestGridIterator
- `test_norm_solvers.py` (7 KB) — tipos: TestGCD, TestFactorization
- `test_normal_forms.py` (7 KB) — tipos: TestNormalForms
- `test_rings.py` (11 KB) — tipos: TestZSqrtTwo, TestZOmega, TestDyadicMatrix, TestSO3Matrix
- `test_ross_selinger.py` (7 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/ops/op_math/`
- `test_adjoint.py` (37 KB) — tipos: PlainOperator, TestInheritanceMixins, TestInitialization, TestProperties
- `test_change_op_basis.py` (17 KB) — tipos: MyOp, TestInitialization, TestProperties, TestWrapperFunc
- `test_composite.py` (17 KB) — tipos: ValidOp, TestConstruction, TestMscMethods, TestProperties
- `test_condition.py` (23 KB) — tipos: TestCond, TestAdditionalCond, TestOtherTransforms, TestProperties
- `test_controlled.py` (86 KB) — tipos: TempOperator, TempOperation, OpWithDecomposition, TestControlledInheritance
- `test_controlled_decompositions.py` (40 KB) — tipos: TestControlledDecompositionZYZ, TestControlledDecompBisect, TestMultiControlledUnitary, TestControlledUnitaryRecursive
- `test_controlled_ops.py` (30 KB) — tipos: TestControlledQubitUnitary, TestComputations
- `test_decompositions.py` (59 KB) — tipos: TestQubitUnitaryZYZDecomposition, TestQubitUnitaryXYXDecomposition, TestQubitUnitaryXZXDecomposition, TestQubitUnitaryZXZDecomposition
- `test_evolution.py` (9 KB) — tipos: TestEvolution
- `test_exp.py` (34 KB) — tipos: TestInitialization, TestProperties, TestMatrix, TestDecomposition
- `test_linear_combination.py` (70 KB) — tipos: TestLinearCombination, TestLinearCombinationCoefficients, TestLinearCombinationArithmeticTF, TestLinearCombinationArithmeticTorch
- `test_pow_op.py` (36 KB) — tipos: TempOperator, TestConstructor, TestInheritanceMixins, TestInitialization
- `test_prod.py` (61 KB) — tipos: MyOp, TestInitialization, TestMatrix, TestProperties
- `test_solovay_kitaev.py` (9 KB) — (sem cabeçalho)
- `test_sprod.py` (43 KB) — tipos: TestInitialization, TestMscMethods, TestDecomposition, TestMatrix
- `test_sum.py` (54 KB) — tipos: TestInitialization, TestMatrix, TestProperties, TestSimplify
- `test_symbolic_op.py` (9 KB) — tipos: TempScalar, TempScalarCopy, TestProperties, TestQueuing

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/ops/qubit/`
- `test_all_qubit_ops.py` (2 KB) — tipos: TestOperations
- `test_arithmetic_ops.py` (19 KB) — tipos: TestQubitCarry, TestQubitSum, TestIntegerComparator
- `test_attributes.py` (19 KB) — tipos: TestAttribute, TestSupportsBroadcasting, TestHasUnitaryGenerator
- `test_matrix_ops.py` (64 KB) — tipos: TestQubitUnitaryCSR, TestQubitUnitary, TestWalshHadamardTransform, TestDiagonalQubitUnitary
- `test_non_parametric_ops.py` (49 KB) — tipos: TestOperations, TestDecompositions, TestEigenval, TestMultiControlledX
- `test_observables.py` (39 KB) — tipos: TestSimpleObservables, TestHermitian, TestProjector, TestBasisStateProjector
- `test_parametric_ops.py` (152 KB) — tipos: TestSparseOperators, TestOperations, TestParameterFrequencies, TestDecompositions
- `test_qchem_ops.py` (43 KB) — tipos: TestParameterFrequencies, TestDecomposition, TestSingleExcitation, TestDoubleExcitation
- `test_sparse.py` (13 KB) — tipos: TestSparse
- `test_special_unitary.py` (40 KB) — tipos: TestPauliUtils, TestGetOneParameterGenerators, TestGetOneParameterGeneratorsDiffability, TestGetOneParameterCoeffs
- `test_state_prep.py` (26 KB) — tipos: TestStandardValidityBasisState, TestDecomposition, TestStatePrepIntegration, TestStateVector

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/ops/qutrit/`
- `test_qutrit_channel_ops.py` (19 KB) — tipos: TestQutritDepolarizingChannel, TestQutritAmplitudeDamping, TestTritFlip, TestQutritChannel
- `test_qutrit_matrix_ops.py` (27 KB) — tipos: TestQutritUnitary, TestControlledQutritUnitary, TestUnitaryLabels, TestInterfaceMatricesLabel
- `test_qutrit_non_parametric_ops.py` (8 KB) — tipos: TestOperations, TestEigenval, TestPowMethod
- `test_qutrit_observables.py` (16 KB) — tipos: TestTHermitian, TestGellMann
- `test_qutrit_parametric_ops.py` (22 KB) — tipos: TestOperations, TestParameterFrequencies, TestMatrix, TestLabel
- `test_qutrit_state_prep.py` (5 KB) — tipos: TestStateVector

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/ops/`
- `test_channel_ops.py` (42 KB) — tipos: TestChannels, TestAmplitudeDamping, TestGeneralizedAmplitudeDamping, TestPhaseDamping
- `test_cv_ops.py` (12 KB) — tipos: TestCV, TestNonGaussian, TestLabel
- `test_identity.py` (4 KB) — tipos: TestIdentity
- `test_meta.py` (11 KB) — tipos: TestBarrier, TestWireCut, TestSnapshot
- `test_mid_measure.py` (25 KB) — tipos: TestMeasure, TestMidMeasure, TestMeasurementValueManipulation, TestMeasurementCompositeValueManipulation
- `test_pauli_measure.py` (3 KB) — tipos: TestPauliMeasure

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/optimize/`
- `test_adagrad.py` (5 KB) — tipos: TestAdagradOptimizer
- `test_adam.py` (7 KB) — tipos: TestAdamOptimizer
- `test_adaptive.py` (7 KB) — (sem cabeçalho)
- `test_gradient_descent.py` (8 KB) — tipos: TestGradientDescentOptimizer
- `test_momentum.py` (4 KB) — tipos: TestMomentumOptimizer
- `test_momentum_qng.py` (13 KB) — tipos: TestBasics, TestOptimize
- `test_momentum_qng_qjit.py` (9 KB) — tipos: TestBasics, TestOptimize
- `test_nesterov_momentum.py` (7 KB) — tipos: TestNesterovMomentumOptimizer
- `test_optimize.py` (7 KB) — tipos: TestOverOpts
- `test_optimize_shot_adaptive.py` (26 KB) — tipos: TestExceptions, TestSingleShotGradientIntegration, TestQNodeWeightedRandomSampling, TestOptimization
- `test_qng.py` (16 KB) — tipos: TestBasics, TestAttrsAffectingMetricTensor, TestExceptions, TestOptimize
- `test_qng_qjit.py` (14 KB) — tipos: TestBasics, TestGradients, TestMetricTensor, TestExceptions
- `test_qnspsa.py` (18 KB) — tipos: TestQNSPSAOptimizer
- `test_riemannian_gradient_optimizer.py` (11 KB) — (sem cabeçalho)
- `test_rmsprop.py` (5 KB) — tipos: TestRMSPropOptimizer
- `test_rotoselect.py` (7 KB) — tipos: TestRotoselectOptimizer
- `test_rotosolve.py` (18 KB) — tipos: TestWithClassicalFunction, TestDeactivatedTrainingWithClassicalFunctions, TestWithQNodes
- `test_spsa.py` (17 KB) — tipos: TestSPSAOptimizer

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/`
- `param_shift_dev.py` (7 KB) — tipos: ParamShiftDerivativesDevice

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/pauli/grouping/`
- `test_pauli_graph_colouring.py` (3 KB) — tipos: TestGraphcolouringFunctions
- `test_pauli_group_observables.py` (27 KB) — tipos: TestOldRX, TestPauliGroupingStrategy, TestGroupObservables, TestComputePartitionIndices
- `test_pauli_optimize_measurements.py` (5 KB) — tipos: TestOptimizeMeasurements

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/pauli/`
- `test_conversion.py` (33 KB) — tipos: TestDecomposition, TestPhasedDecomposition, TestPauliSentence
- `test_measurement_transformations.py` (7 KB) — tipos: TestMeasurementTransformations
- `test_pauli_arithmetic.py` (63 KB) — tipos: TestPauliWord, TestPauliSentence, TestPauliSentenceMatrix, TestPaulicomms
- `test_pauli_interface.py` (2 KB) — (sem cabeçalho)
- `test_pauli_utils.py` (42 KB) — tipos: TestGroupingUtils, TestPauliGroup, TestPartitionPauliGroup, TestMeasurementTransformations
- `test_pauli_vspace.py` (11 KB) — tipos: TestPauliVSpace
- `test_trace_inner_product.py` (4 KB) — tipos: TestTraceInnerProductInterfaces

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/pulse/`
- `test_convenience_functions.py` (8 KB) — tipos: TestConstant, TestRect, TestIntegration
- `test_hardware_hamiltonian.py` (27 KB) — tipos: TestHardwareHamiltonian, TestInteractionWithOperators, TestDrive, TestAmplitudeAndPhase
- `test_parametrized_evolution.py` (31 KB) — tipos: MyOp, TestPytree, TestInitialization, TestMatrix
- `test_parametrized_hamiltonian.py` (19 KB) — tipos: TestInitialization, TestCall, TestInteractionWithOperators, TestProperties
- `test_parametrized_hamiltonian_pytree.py` (7 KB) — tipos: TestParametrizedHamiltonianPytree, TestLazyDotPytree
- `test_pwc_functions.py` (18 KB) — tipos: TestPWC, TestPWC_from_function, TestIntegration
- `test_rydberg.py` (17 KB) — tipos: TestRydbergInteraction, TestRydbergDrive, TestRydbergSettings, TestIntegration
- `test_transmon.py` (24 KB) — tipos: TestTransmonDrive, TestTransmonInteraction, TestTransmonSettings, TestIntegration

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/pytrees/`
- `test_pytrees.py` (9 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/qchem/openfermion_pyscf_tests/`
- `conftest.py` (2 KB) — (sem cabeçalho)
- `test_convert.py` (85 KB) — (sem cabeçalho)
- `test_convert_openfermion.py` (13 KB) — tipos: TestFromOpenFermion, TestToOpenFermion
- `test_decompose.py` (22 KB) — (sem cabeçalho)
- `test_dipole_of.py` (9 KB) — (sem cabeçalho)
- `test_meanfield.py` (4 KB) — (sem cabeçalho)
- `test_molecular_dipole.py` (11 KB) — (sem cabeçalho)
- `test_molecular_hamiltonian.py` (44 KB) — (sem cabeçalho)
- `test_observable_of.py` (6 KB) — (sem cabeçalho)
- `test_one_particle.py` (6 KB) — (sem cabeçalho)
- `test_two_particle.py` (14 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/qchem/`
- `test_basis_set.py` (32 KB) — tipos: TestBasis, TestLoadBasis
- `test_dipole.py` (12 KB) — (sem cabeçalho)
- `test_factorization.py` (38 KB) — (sem cabeçalho)
- `test_hamiltonians.py` (17 KB) — tipos: TestJax
- `test_hartree_fock.py` (13 KB) — tipos: TestJax
- `test_integrals.py` (55 KB) — tipos: TestNorm, TestParams, TestAuxiliary, TestOverlap
- `test_matrices.py` (40 KB) — tipos: TestMoldensMat, TestOverlapMat, TestMomentMat, TestKineticMat
- `test_molecule.py` (14 KB) — tipos: TestMolecule
- `test_observable_hf.py` (9 KB) — (sem cabeçalho)
- `test_particle_number.py` (2 KB) — (sem cabeçalho)
- `test_spin.py` (9 KB) — (sem cabeçalho)
- `test_structure.py` (20 KB) — (sem cabeçalho)
- `test_tapering.py` (34 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/qchem/vibrational/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `conftest.py` (3 KB) — (sem cabeçalho)
- `test_christiansen_ham.py` (13 KB) — (sem cabeçalho)
- `test_pes_generator.py` (17 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/qchem/vibrational/test_ref_files/`
- `cform_ops_data.py` (466 KB) — (sem cabeçalho)
- `pes_object.py` (42 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/qchem/vibrational/`
- `test_taylor_ham.py` (34 KB) — (sem cabeçalho)
- `test_vibrational_class.py` (16 KB) — (sem cabeçalho)
- `test_vscf.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/qnn/`
- `conftest.py` (5 KB) — (sem cabeçalho)
- `test_iqp_expval.py` (5 KB) — (sem cabeçalho)
- `test_qnn_torch.py` (38 KB) — tipos: TestTorchLayer, TestTorchLayerIntegration

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/resource/test_error/`
- `test_error.py` (16 KB) — tipos: SimpleError, ErrorNoGetError, TestAlgorithmicError, TestSpectralNormError
- `test_trotter_error.py` (9 KB) — tipos: TestErrorFunctions

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/resource/`
- `test_resource.py` (37 KB) — tipos: TestResources, TestResourcesOperation, TestSpecsResources, TestCircuitSpecs
- `test_specs.py` (22 KB) — tipos: TestSpecsTransform, TestSpecsGraphModeExclusive

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/shadow/`
- `test_shadow_class.py` (18 KB) — tipos: TestUnitTestClassicalShadows, TestIntegrationShadows, TestStateReconstruction, TestStateReconstructionInterfaces
- `test_shadow_entropies.py` (7 KB) — tipos: TestShadowEntropies
- `test_shadow_transforms.py` (12 KB) — tipos: TestReplaceObs, TestStateForward, TestStateForwardInterfaces, TestStateBackward

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/spin/`
- `test_lattice.py` (32 KB) — (sem cabeçalho)
- `test_spin_hamiltonian.py` (55 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/tape/`
- `test_operation_recorder.py` (3 KB) — tipos: TestOperationRecorder
- `test_plxpr_conversion.py` (19 KB) — tipos: TestCollectOpsandMeas, TestPlxprToTape
- `test_qscript.py` (50 KB) — tipos: TestInitialization, TestUpdate, TestMapToStandardWires, TestIteration
- `test_tape.py` (62 KB) — tipos: TestConstruction, TestIteration, TestGraph, TestResourceEstimation

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/templates/embeddings/`
- `test_amplitude.py` (22 KB) — tipos: TestDecomposition, TestInputs, TestInterfaces, TestInterfaceDtypes
- `test_angle.py` (11 KB) — tipos: TestCorrectness, TestDecomposition, TestInputs, TestInterfaces
- `test_basis.py` (11 KB) — tipos: TestDecomposition, TestInputs, TestInterfaces
- `test_displacement_emb.py` (11 KB) — tipos: TestDecomposition, TestInputs, TestInterfaces
- `test_iqp_emb.py` (13 KB) — tipos: TestDecomposition, TestInputs, TestInterfaces
- `test_qaoa_emb.py` (19 KB) — tipos: TestCorrectness, TestDecomposition, TestInputs, TestInterfaces
- `test_squeezing_emb.py` (11 KB) — tipos: TestDecomposition, TestInputs, TestInterfaces

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/templates/layers/`
- `test_basic_entangler.py` (10 KB) — tipos: TestCorrectness, TestDecomposition, TestInputs, TestAttributes
- `test_cv_neural_net.py` (12 KB) — tipos: DummyDevice, TestDecomposition, TestInputs, TestAttributes
- `test_gate_fabric.py` (31 KB) — tipos: TestCorrectness, TestDecomposition, TestInputs, TestAttributes
- `test_particle_conserving_u1.py` (15 KB) — tipos: TestDecomposition, TestInputs, TestAttributes, TestInterfaces
- `test_particle_conserving_u2.py` (14 KB) — tipos: TestCorrectness, TestDecomposition, TestInputs, TestAttributes
- `test_random.py` (11 KB) — tipos: TestDecomposition, TestInputs, TestAttributes, TestInterfaces
- `test_simplified_twodesign.py` (13 KB) — tipos: TestCorrectness, TestDecomposition, TestInputs, TestAttributes
- `test_strongly_entangling.py` (18 KB) — tipos: TestDecomposition, TestDynamicDecomposition, TestInputs, TestAttributes

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/templates/state_preparations/`
- `test_arbitrary_state_prep.py` (13 KB) — tipos: TestHelpers, TestDecomposition, TestInputs, TestAttributes
- `test_cosine_window.py` (7 KB) — tipos: TestDecomposition, TestRepresentation, TestStateVector, TestInterfaces
- `test_mottonen_state_prep.py` (24 KB) — tipos: TestHelpers, TestDecomposition, TestInputs, TestGradient
- `test_multiplexer_state_prep.py` (7 KB) — tipos: TestMultiplexerStatePreparation
- `test_qrom_state_prep.py` (8 KB) — tipos: TestQROMStatePreparation
- `test_qutrit_basis_state_prep.py` (10 KB) — tipos: TestDecomposition, TestInputs
- `test_state_prep_mps.py` (30 KB) — tipos: TestMPSPrep
- `test_sum_of_slaters.py` (24 KB) — tipos: TestHelperFunctions, TestComputeSosEncoding, TestSumOfSlatersPrep
- `test_superposition.py` (11 KB) — tipos: TestSuperposition, TestInterfaces

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/templates/subroutines/arithmetic/`
- `test_adder.py` (8 KB) — tipos: TestAdder
- `test_mod_exp.py` (7 KB) — tipos: TestModExp
- `test_multiplier.py` (7 KB) — tipos: TestMultiplier, TestMultiplierUnit
- `test_out_adder.py` (9 KB) — tipos: TestOutAdder
- `test_out_multiplier.py` (9 KB) — tipos: TestOutMultiplier
- `test_out_poly.py` (9 KB) — tipos: TestOutPoly
- `test_phase_adder.py` (10 KB) — tipos: TestPhaseAdder
- `test_temporary_and.py` (12 KB) — tipos: TestTemporaryAND

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/templates/subroutines/qchem/`
- `test_all_singles_doubles.py` (17 KB) — tipos: TestDecomposition, TestInputs, TestAttributes, TestInterfaces
- `test_basis_rotation.py` (25 KB) — tipos: TestDecomposition, TestInputs, TestInterfaces
- `test_double_excitation.py` (14 KB) — tipos: TestDecomposition, TestInputs, TestInterfaces
- `test_kupccgsd.py` (21 KB) — tipos: TestDecomposition, TestInputs, TestAttributes, TestInterfaces
- `test_single_excitation.py` (10 KB) — tipos: TestDecomposition, TestInputs, TestInterfaces
- `test_uccsd.py` (22 KB) — tipos: TestDecomposition, TestInputs, TestInterfaces

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/templates/subroutines/`
- `test_amplitude_amplification.py` (11 KB) — tipos: TestInitialization, TestDifferentiability
- `test_aqft.py` (5 KB) — tipos: TestAQFT
- `test_arbitrary_unitary.py` (13 KB) — tipos: TestHelpers, TestDecomposition, TestInputs, TestAttributes
- `test_controlled_sequence.py` (14 KB) — tipos: TestInitialization, TestProperties, TestMethods, TestIntegration
- `test_fable.py` (16 KB) — tipos: TestFable
- `test_flip_sign.py` (6 KB) — tipos: TestFlipSign
- `test_gqsp.py` (8 KB) — tipos: TestGQSP
- `test_grover.py` (13 KB) — tipos: TestDynamicDecomposition
- `test_hilbert_schmidt.py` (25 KB) — tipos: TestHilbertSchmidt, TestLocalHilbertSchmidt
- `test_interferometer.py` (12 KB) — tipos: TestInterferometer
- `test_iqp.py` (4 KB) — (sem cabeçalho)
- `test_permute.py` (15 KB) — tipos: TestDecomposition, TestInputs
- `test_prepselprep.py` (18 KB) — tipos: TestPrepSelPrep, TestInterfaces
- `test_qft.py` (10 KB) — tipos: TestQFT, TestDynamicDecomposition
- `test_qmc.py` (17 KB) — tipos: TestProbsToUnitary, TestFuncToUnitary, TestQuantumMonteCarlo
- `test_qpe.py` (16 KB) — tipos: TestError, TestDecomposition, TestInputs
- `test_qram.py` (36 KB) — (sem cabeçalho)
- `test_qrom.py` (16 KB) — tipos: TestQROM
- `test_qsvt.py` (41 KB) — tipos: TestQSVTBasics, TestQSVTIntegration, TestQSVTMatrix, Testqsvt
- `test_qsvt_optax.py` (9 KB) — tipos: TestOptaxAngleSolver, TestOptaxInternalFunctions
- `test_qubitization.py` (10 KB) — tipos: TestDifferentiability
- `test_reflection.py` (11 KB) — tipos: TestIntegration
- `test_select.py` (36 KB) — tipos: TestSelect, TestErrorMessages, TestInterfaces, TestUnaryIterator
- `test_select_pauli_rot.py` (9 KB) — tipos: TestSelectPauliRot
- `test_semi_adder.py` (10 KB) — tipos: TestSemiAdder

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/templates/subroutines/time_evolution/`
- `test_approx_time_evolution.py` (15 KB) — tipos: TestDecomposition, TestInputs, TestInterfaces
- `test_commuting_evolution.py` (9 KB) — tipos: TestInputs, TestGradients
- `test_qdrift.py` (22 KB) — tipos: TestInitialization, TestDecomposition, TestIntegration
- `test_trotter.py` (80 KB) — tipos: TestInitialization, TestPrivateFunctions, TestError, TestResources

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/templates/swapnetworks/`
- `test_ccl2.py` (16 KB) — tipos: TestDecomposition, TestInputs, TestAttributes, TestInterfaces

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/templates/tensornetworks/`
- `test_MERA.py` (17 KB) — tipos: TestIndicesMERA, TestTemplateInputs, TestAttributes, TestDifferentiability
- `test_MPS.py` (17 KB) — tipos: TestIndicesMPS, TestTemplateInputs, TestAttributes, TestTemplateOutputs
- `test_TTN.py` (15 KB) — tipos: TestIndicesTTN, TestTemplateInputs, TestAttributes, TestDifferentiability

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/templates/`
- `test_layer.py` (5 KB) — tipos: TestLayer
- `test_subroutine.py` (39 KB) — tipos: TestInitialization, TestSubroutineOp, TestSubroutineCall, TestSubroutineCapture

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/`
- `test_about.py` (3 KB) — (sem cabeçalho)
- `test_allocation.py` (12 KB) — tipos: TestDynamicWire, TestAllocateOp, TestDeallocate, TestCaptureIntegration
- `test_autograd_grad.py` (1 KB) — (sem cabeçalho)
- `test_boolean_fn.py` (2 KB) — tipos: TestBooleanFn
- `test_classical_gradients.py` (13 KB) — tipos: TestGradientUnivar, TestGradientMultiVar, TestGradientMultiargs, TestGradientMultivarMultidim
- `test_compiler.py` (29 KB) — tipos: TestCatalyst, TestCatalystControlFlow, TestCatalystGrad, TestCatalystSample
- `test_configuration.py` (7 KB) — tipos: TestConfigurationFileInteraction, TestProperties, TestPennyLaneInit
- `test_grad.py` (4 KB) — (sem cabeçalho)
- `test_observable.py` (1 KB) — (sem cabeçalho)
- `test_operation.py` (68 KB) — tipos: TestOperatorConstruction, TestPytreeMethods, TestBroadcasting, TestHasReprProperties
- `test_qaoa.py` (75 KB) — tipos: TestMixerHamiltonians, TestCostHamiltonians, TestUtils, TestLayers
- `test_qcut.py` (202 KB) — tipos: TestMeasurePrepareNodes, TestTapeToGraph, TestReplaceWireCut, TestFragmentGraph
- `test_queuing.py` (16 KB) — tipos: TestStopRecording, TestQueuingManager, TestAnnotatedQueue, TestApplyOp
- `test_registers.py` (4 KB) — tipos: TestRegisters
- `test_return_types.py` (45 KB) — tipos: TestSingleReturnExecute, TestMultipleReturns, TestShotVector, TestSameMeasurementShotVector
- `test_return_types_legacy.py` (43 KB) — tipos: TestSingleReturnExecute, TestMultipleReturns, TestShotVector, TestSameMeasurementShotVector
- `test_return_types_qnode.py` (107 KB) — tipos: TestIntegrationSingleReturn, TestIntegrationSingleReturnTensorFlow, TestIntegrationSingleReturnTorch, TestIntegrationSingleReturnJax
- `test_tensor_measurements.py` (15 KB) — tipos: TestTensorExpval, TestTensorVar, TestTensorSample
- `test_typing.py` (3 KB) — tipos: TestTensorLike
- `test_vqe.py` (36 KB) — tipos: TestVQE, TestNewVQE, TestInterfaces
- `test_wires.py` (21 KB) — tipos: TestWires, TestWiresJax

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/transforms/core/`
- `test_compile_pipeline.py` (94 KB) — tipos: TestUtilityHelpers, TestCompilePipelineDunders, TestCompilePipelineConstruction, TestCompilePipeline
- `test_cotransform_cache.py` (5 KB) — (sem cabeçalho)
- `test_transform.py` (41 KB) — tipos: TestBoundTransform, TestTransformExtension, TestTransform, TestSetupInputs

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/transforms/intermediate_reps/`
- `test_parity_matrix.py` (4 KB) — tipos: TestParityMatrix
- `test_phase_polynomial.py` (4 KB) — tipos: TestPhasePolynomial
- `test_rowcol.py` (11 KB) — tipos: TestTreeTraversal, TestRowCol

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/transforms/`
- `test_batch_input.py` (29 KB) — tipos: TestDiffSingle, TestDiffMulti
- `test_batch_params.py` (28 KB) — tipos: TestDiffSingle, TestDiffMulti
- `test_batch_partial.py` (24 KB) — (sem cabeçalho)
- `test_broadcast_expand.py` (15 KB) — tipos: TestBroadcastExpand
- `test_classical_jacobian.py` (22 KB) — tipos: TestJax
- `test_cliffordt_transform.py` (27 KB) — tipos: CustomOneQubitOperation, CustomTwoQubitOperation, TestCliffordCompile, TestCliffordCached
- `test_combine_global_phases.py` (7 KB) — (sem cabeçalho)
- `test_commutation_dag.py` (16 KB) — tipos: TestCommutationDAG
- `test_compile.py` (22 KB) — tipos: TestCompile, TestCompileIntegration, TestCompileInterfaces
- `test_convert_to_numpy_parameters.py` (5 KB) — (sem cabeçalho)
- `test_decomp_inspector.py` (17 KB) — tipos: TestInspectDecompGraph
- `test_decompose_transform.py` (14 KB) — tipos: NoMatOp, NoMatNoDecompOp, InfiniteOp, TestDecompose
- `test_decompose_transform_graph.py` (27 KB) — tipos: CustomOp, AnotherOp, CustomOpDynamicWireDecomp, LargeOpDynamicWireDecomp

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/transforms/test_decompositions/`
- `test_relative_phases.py` (20 KB) — tipos: TestMultiControlledPhaseXGate, TestPhaseXGate, TestRelativePhaseToffoli

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/transforms/`
- `test_defer_measurements.py` (62 KB) — tipos: TestQNode, TestConditionalOperations, TestExpressionConditionals, TestTemplates
- `test_diagonalize_measurements.py` (24 KB) — tipos: TestDiagonalizeObservable, TestDiagonalizeTapeMeasurements
- `test_dynamic_one_shot.py` (19 KB) — tipos: TestInterfaces
- `test_gridsynth.py` (2 KB) — tipos: TestGridsynth

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/transforms/test_optimization/`
- `test_cancel_inverses.py` (18 KB) — tipos: TestCancelInverses, TestCancelInversesInterfaces, TestTransformDispatch
- `test_commute_controlled.py` (18 KB) — tipos: TestCommuteControlled, TestCommuteControlledInterfaces, TestTransformDispatch
- `test_merge_amplitude_embedding.py` (6 KB) — tipos: TestMergeAmplitudeEmbedding, TestMergeAmplitudeEmbeddingInterfaces
- `test_merge_rotations.py` (20 KB) — tipos: TestMergeRotations, TestMergeRotationsInterfaces, TestTransformDispatch
- `test_optimization_utils.py` (16 KB) — tipos: TestFindNextGate, TestRotGateFusion
- `test_pattern_matching.py` (38 KB) — tipos: TestPatternMatchingOptimization, TestPatternMatching
- `test_single_qubit_fusion.py` (14 KB) — tipos: TestSingleQubitFusion, TestSingleQubitFusionInterfaces
- `test_undo_swaps.py` (10 KB) — tipos: TestUndoSwaps, TestUndoSwapsInterfaces
- `utils.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/transforms/`
- `test_qmc_transform.py` (10 KB) — tipos: TestApplyControlledQ, TestQuantumMonteCarlo
- `test_resolve_dynamic_wires.py` (10 KB) — tipos: TestFirstExtraction, TestReuse
- `test_rz_phase_gradient.py` (5 KB) — (sem cabeçalho)
- `test_sign_expand.py` (7 KB) — tipos: TestSignExpand
- `test_split_non_commuting.py` (41 KB) — tipos: TestSplitNonCommuting, TestQNodeIntegration, TestDifferentiability, TestShotDistribution
- `test_split_to_single_terms.py` (23 KB) — tipos: NoTermsDevice, TestUnits, TestIntegration, TestDifferentiability
- `test_tape_expand.py` (18 KB) — tipos: PreprocessDevice, TestCreateExpandFn, TestExpandTrainableMultipar, TestExpandMultipar
- `test_transpile.py` (19 KB) — tipos: TestTranspile
- `test_unitary_to_rot.py` (28 KB) — tipos: TestRecursiveDecomposition, TestDecomposeSingleQubitUnitaryTransform, TestQubitUnitaryDifferentiability, TestTwoQubitUnitaryDifferentiability

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/transforms/zx/`
- `test_converter.py` (21 KB) — tipos: TestConvertersZX
- `test_optimize_t_count.py` (7 KB) — tipos: TestOptimizeTCount
- `test_push_hadamards.py` (6 KB) — tipos: TestPushHadamards
- `test_reduce_non_clifford.py` (9 KB) — tipos: TestReduceNonClifford
- `test_todd.py` (7 KB) — tipos: TestTODD

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/workflow/interfaces/execute/`
- `test_autograd.py` (35 KB) — tipos: TestCaching, TestAutogradExecuteIntegration, TestHigherOrderDerivatives, TestHamiltonianWorkflows
- `test_execute.py` (2 KB) — (sem cabeçalho)
- `test_jax.py` (34 KB) — tipos: TestCaching, TestJaxExecuteIntegration, TestHigherOrderDerivatives, TestHamiltonianWorkflows
- `test_jax_jit.py` (33 KB) — tipos: TestJaxExecuteUnitTests, TestCaching, TestJaxExecuteIntegration, TestVectorValuedJIT
- `test_torch.py` (35 KB) — tipos: TestCaching, TestTorchExecuteIntegration, TestHigherOrderDerivatives, TestHamiltonianWorkflows

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/workflow/interfaces/legacy_devices_integration/`
- `test_execute_legacy.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/workflow/interfaces/qnode/`
- `test_autograd_qnode.py` (81 KB) — tipos: TestQNode, TestShotsIntegration, TestQubitIntegration, TestTapeExpansion
- `test_autograd_qnode_shot_vector.py` (22 KB) — tipos: TestReturnWithShotVectors, TestReturnShotVectorHessian, TestReturnShotVectorIntegration
- `test_jax_jit_qnode.py` (123 KB) — tipos: TestQNode, TestVectorValuedQNode, TestShotsIntegration, TestQubitIntegration
- `test_jax_qnode.py` (93 KB) — tipos: TestQNode, TestVectorValuedQNode, TestShotsIntegration, TestQubitIntegration
- `test_jax_qnode_shot_vector.py` (34 KB) — tipos: TestReturnWithShotVectors, TestReturnShotVectorIntegration
- `test_qnode_integration_all.py` (2 KB) — tipos: TestHadamardGradients
- `test_torch_qnode.py` (90 KB) — tipos: TestQNode, TestShotsIntegration, TestQubitIntegration, TestTapeExpansion

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/workflow/interfaces/run/`
- `conftest.py` (3 KB) — (sem cabeçalho)
- `test_autograd_run.py` (6 KB) — tipos: TestAutogradRun
- `test_jax_jit_run.py` (6 KB) — tipos: TestJaxJitRun
- `test_jax_run.py` (6 KB) — tipos: TestJaxRun
- `test_run.py` (3 KB) — tipos: TestNoInterfaceRequired
- `test_torch_run.py` (6 KB) — tipos: TestTorchRun

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/workflow/interfaces/`
- `test_jacobian_products.py` (34 KB) — tipos: TestBasics, TestJacobianProductResults, TestCachingDeviceDerivatives, TestProbsTransformJacobians
- `test_transform_program_integration.py` (10 KB) — tipos: TestCompilePipeline

### `nuvem_mcp_hub/.venv/Lib/site-packages/tests/workflow/`
- `test_cache_transform.py` (4 KB) — (sem cabeçalho)
- `test_construct_batch.py` (12 KB) — tipos: TestMarker, TestConstructBatch
- `test_construct_execution_config.py` (5 KB) — (sem cabeçalho)
- `test_construct_tape.py` (4 KB) — tipos: TestConstructTape
- `test_get_best_diff_method.py` (4 KB) — tipos: CustomDevice, CustomDeviceWithDiffMethod, TestValidation
- `test_get_compile_pipeline.py` (15 KB) — tipos: TestValidation, TestUserLevel, TestGradientLevel, TestDeviceLevel
- `test_marker.py` (5 KB) — tipos: TestMarkerQNode
- `test_qnode.py` (95 KB) — tipos: CustomDevice, CustomDeviceWithDiffMethod, TestUpdate, TestInitialization
- `test_qnode_legacy.py` (58 KB) — tipos: DummyDevice, DeviceDerivatives, TestValidation, TestTapeConstruction
- `test_resolve_diff_method.py` (10 KB) — tipos: CustomDeviceWithDiffMethod, CustomDevice, DerivativeDevice, BackpropDevice
- `test_resolve_execution_config.py` (6 KB) — (sem cabeçalho)
- `test_resolve_interface.py` (5 KB) — (sem cabeçalho)
- `test_resolve_mcm_config.py` (3 KB) — (sem cabeçalho)
- `test_setup_transform_program.py` (5 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/tomlkit/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_compat.py` (0 KB) — (sem cabeçalho)
- `_types.py` (2 KB) — (sem cabeçalho)
- `_utils.py` (4 KB) — (sem cabeçalho)
- `api.py` (10 KB) — (sem cabeçalho)
- `container.py` (51 KB) — tipos: Container, OutOfOrderTableProxy
- `exceptions.py` (6 KB) — tipos: TOMLKitError, ParseError, MixedArrayTypesError, InvalidNumberError
- `items.py` (75 KB) — tipos: StringType, BoolType, Trivia, KeyType
- `parser.py` (45 KB) — tipos: Parser
- `source.py` (8 KB) — tipos: _State, _StateHandler, Source
- `toml_document.py` (0 KB) — tipos: TOMLDocument
- `toml_file.py` (2 KB) — tipos: TOMLFile

### `nuvem_mcp_hub/.venv/Lib/site-packages/truststore/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `_api.py` (13 KB) — tipos: SSLContext
- `_macos.py` (20 KB) — tipos: CFConst
- `_openssl.py` (2 KB) — (sem cabeçalho)
- `_ssl_constants.py` (1 KB) — (sem cabeçalho)
- `_windows.py` (18 KB) — tipos: CERT_CONTEXT, CERT_ENHKEY_USAGE, CERT_USAGE_MATCH, CERT_CHAIN_PARA

### `nuvem_mcp_hub/.venv/Lib/site-packages/`
- `typing_extensions.py` (161 KB) — tipos: _SpecialForm, _ExtensionsSpecialForm, _DefaultMixin, _TypeVarLikeMeta

### `nuvem_mcp_hub/.venv/Lib/site-packages/typing_inspection/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `introspection.py` (23 KB) — tipos: AnnotationSource, ForbiddenQualifier, _UnknownTypeEnum, InspectedAnnotation
- `typing_objects.py` (17 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/urllib3/`
- `__init__.py` (7 KB) — (sem cabeçalho)
- `_base_connection.py` (5 KB) — tipos: ProxyConfig, _ResponseOptions
- `_collections.py` (17 KB) — tipos: _Sentinel, RecentlyUsedContainer, HTTPHeaderDictItemView, HTTPHeaderDict
- `_request_methods.py` (10 KB) — tipos: RequestMethods
- `_version.py` (1 KB) — (sem cabeçalho)
- `connection.py` (47 KB) — tipos: HTTPConnection, HTTPSConnection, _WrappedAndVerifiedSocket, DummyConnection
- `connectionpool.py` (44 KB) — tipos: ConnectionPool, HTTPConnectionPool, HTTPSConnectionPool

### `nuvem_mcp_hub/.venv/Lib/site-packages/urllib3/contrib/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/urllib3/contrib/emscripten/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `connection.py` (9 KB) — tipos: EmscriptenHTTPConnection, EmscriptenHTTPSConnection
- `emscripten_fetch_worker.js` (4 KB) — (sem cabeçalho)
- `fetch.py` (23 KB) — tipos: _RequestError, _StreamingError, _TimeoutError, _ReadStream
- `request.py` (1 KB) — tipos: EmscriptenRequest
- `response.py` (9 KB) — tipos: EmscriptenResponse, EmscriptenHttpResponseWrapper

### `nuvem_mcp_hub/.venv/Lib/site-packages/urllib3/contrib/`
- `pyopenssl.py` (21 KB) — tipos: WrappedSocket, PyOpenSSLContext
- `socks.py` (7 KB) — tipos: _TYPE_SOCKS_OPTIONS, SOCKSConnection, SOCKSHTTPSConnection, SOCKSHTTPConnectionPool

### `nuvem_mcp_hub/.venv/Lib/site-packages/urllib3/`
- `exceptions.py` (10 KB) — tipos: HTTPError, HTTPWarning, PoolError, RequestError
- `fields.py` (11 KB) — tipos: RequestField
- `filepost.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/urllib3/http2/`
- `__init__.py` (2 KB) — (sem cabeçalho)
- `connection.py` (12 KB) — tipos: _LockedObject, HTTP2Connection, HTTP2Response
- `probe.py` (3 KB) — tipos: _HTTP2ProbeCache

### `nuvem_mcp_hub/.venv/Lib/site-packages/urllib3/`
- `poolmanager.py` (24 KB) — tipos: PoolKey, PoolManager, ProxyManager
- `response.py` (53 KB) — tipos: ContentDecoder, DeflateDecoder, GzipDecoderState, GzipDecoder

### `nuvem_mcp_hub/.venv/Lib/site-packages/urllib3/util/`
- `__init__.py` (1 KB) — (sem cabeçalho)
- `connection.py` (4 KB) — (sem cabeçalho)
- `proxy.py` (1 KB) — (sem cabeçalho)
- `request.py` (10 KB) — tipos: _TYPE_FAILEDTELL, ChunksAndContentLength
- `response.py` (3 KB) — (sem cabeçalho)
- `retry.py` (20 KB) — tipos: RequestHistory, Retry
- `ssl_.py` (17 KB) — (sem cabeçalho)
- `ssl_match_hostname.py` (5 KB) — tipos: CertificateError
- `ssltransport.py` (9 KB) — tipos: SSLTransport
- `timeout.py` (10 KB) — tipos: _TYPE_DEFAULT, Timeout
- `url.py` (19 KB) — tipos: Url
- `util.py` (1 KB) — (sem cabeçalho)
- `wait.py` (4 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/uvicorn/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `__main__.py` (0 KB) — (sem cabeçalho)
- `_ansi.py` (1 KB) — (sem cabeçalho)
- `_compat.py` (3 KB) — (sem cabeçalho)
- `_subprocess.py` (3 KB) — (sem cabeçalho)
- `_types.py` (8 KB) — tipos: ASGIVersions, HTTPScope, WebSocketScope, LifespanScope
- `config.py` (25 KB) — tipos: UvicornDeprecationWarning, Config
- `importer.py` (1 KB) — tipos: ImportFromStringError

### `nuvem_mcp_hub/.venv/Lib/site-packages/uvicorn/lifespan/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `off.py` (0 KB) — tipos: LifespanOff
- `on.py` (5 KB) — tipos: LifespanOn

### `nuvem_mcp_hub/.venv/Lib/site-packages/uvicorn/`
- `logging.py` (4 KB) — tipos: ColourizedFormatter, DefaultFormatter, AccessFormatter

### `nuvem_mcp_hub/.venv/Lib/site-packages/uvicorn/loops/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `asyncio.py` (0 KB) — (sem cabeçalho)
- `auto.py` (1 KB) — (sem cabeçalho)
- `uvloop.py` (0 KB) — (sem cabeçalho)
- `zuvloop.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/uvicorn/`
- `main.py` (19 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/uvicorn/middleware/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `asgi2.py` (0 KB) — tipos: ASGI2Middleware
- `message_logger.py` (3 KB) — tipos: MessageLoggerMiddleware
- `proxy_headers.py` (7 KB) — tipos: ProxyHeadersMiddleware, _TrustedHosts
- `wsgi.py` (7 KB) — tipos: _WSGIMiddleware, WSGIResponder

### `nuvem_mcp_hub/.venv/Lib/site-packages/uvicorn/protocols/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/uvicorn/protocols/http/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `auto.py` (0 KB) — (sem cabeçalho)
- `auto_zttp_impl.py` (3 KB) — tipos: AutoZttpProtocol
- `flow_control.py` (2 KB) — tipos: FlowControl
- `h11_impl.py` (20 KB) — tipos: H11Protocol, RequestResponseCycle
- `httptools_impl.py` (22 KB) — tipos: HttpToolsProtocol, RequestResponseCycle
- `zttp_h2_impl.py` (21 KB) — tipos: ZttpH2Protocol, RequestResponseCycle
- `zttp_impl.py` (21 KB) — tipos: ZttpProtocol, RequestResponseCycle

### `nuvem_mcp_hub/.venv/Lib/site-packages/uvicorn/protocols/`
- `utils.py` (2 KB) — tipos: ClientDisconnected

### `nuvem_mcp_hub/.venv/Lib/site-packages/uvicorn/protocols/websockets/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `auto.py` (1 KB) — (sem cabeçalho)
- `websockets_impl.py` (15 KB) — tipos: Server, WebSocketProtocol
- `websockets_sansio_impl.py` (23 KB) — tipos: WebSocketsSansIOProtocol
- `wsproto_impl.py` (21 KB) — tipos: FrameTooLargeError, WebsocketBuffer, WSProtocol

### `nuvem_mcp_hub/.venv/Lib/site-packages/uvicorn/`
- `server.py` (13 KB) — tipos: ServerState, Server

### `nuvem_mcp_hub/.venv/Lib/site-packages/uvicorn/supervisors/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `basereload.py` (4 KB) — tipos: BaseReload
- `multiprocess.py` (10 KB) — tipos: Process, Multiprocess
- `statreload.py` (2 KB) — tipos: StatReload
- `watchfilesreload.py` (3 KB) — tipos: FileFilter, WatchFilesReload

### `nuvem_mcp_hub/.venv/Lib/site-packages/uvicorn/`
- `workers.py` (4 KB) — tipos: UvicornWorker, UvicornH11Worker

### `nuvem_mcp_hub/.venv/Lib/site-packages/uvicorn-0.54.0.dist-info/licenses/`
- `LICENSE.md` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/websockets/`
- `__init__.py` (8 KB) — (sem cabeçalho)
- `__main__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/websockets/asyncio/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `client.py` (31 KB) — tipos: ClientConnection, connect, HTTPProxyConnection
- `connection.py` (50 KB) — tipos: Connection
- `messages.py` (11 KB) — tipos: SimpleQueue, Assembler
- `router.py` (8 KB) — tipos: Router
- `server.py` (35 KB) — tipos: ServerConnection, Server

### `nuvem_mcp_hub/.venv/Lib/site-packages/websockets/`
- `auth.py` (1 KB) — (sem cabeçalho)
- `cli.py` (7 KB) — (sem cabeçalho)
- `client.py` (16 KB) — tipos: ClientProtocol, ClientConnection
- `connection.py` (0 KB) — (sem cabeçalho)
- `datastructures.py` (7 KB) — tipos: MultipleValuesError, Headers, SupportsKeysAndGetItem
- `exceptions.py` (15 KB) — tipos: WebSocketException, ConnectionClosed, ConnectionClosedOK, ConnectionClosedError

### `nuvem_mcp_hub/.venv/Lib/site-packages/websockets/extensions/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `base.py` (3 KB) — tipos: Extension, ClientExtensionFactory, ServerExtensionFactory
- `permessage_deflate.py` (27 KB) — tipos: PerMessageDeflate, ClientPerMessageDeflateFactory, ServerPerMessageDeflateFactory

### `nuvem_mcp_hub/.venv/Lib/site-packages/websockets/`
- `frames.py` (18 KB) — tipos: Opcode, CloseCode, Frame, Close
- `headers.py` (16 KB) — (sem cabeçalho)
- `http11.py` (19 KB) — tipos: Request, Response
- `imports.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/websockets/legacy/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `auth.py` (7 KB) — tipos: BasicAuthWebSocketServerProtocol
- `client.py` (27 KB) — tipos: WebSocketClientProtocol, Connect
- `exceptions.py` (2 KB) — tipos: InvalidStatusCode, AbortHandshake, RedirectHandshake
- `framing.py` (6 KB) — tipos: Frame
- `handshake.py` (5 KB) — (sem cabeçalho)
- `http.py` (7 KB) — (sem cabeçalho)
- `protocol.py` (64 KB) — tipos: WebSocketCommonProtocol
- `server.py` (45 KB) — tipos: WebSocketServerProtocol, WebSocketServer, Serve

### `nuvem_mcp_hub/.venv/Lib/site-packages/websockets/`
- `protocol.py` (27 KB) — tipos: Side, State, Protocol
- `proxy.py` (5 KB) — tipos: Proxy
- `server.py` (25 KB) — tipos: ServerProtocol, ServerConnection
- `streams.py` (5 KB) — tipos: StreamReader

### `nuvem_mcp_hub/.venv/Lib/site-packages/websockets/sync/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `client.py` (40 KB) — tipos: ClientConnection, reconnect, SSLSSLSocket
- `connection.py` (50 KB) — tipos: Connection
- `messages.py` (13 KB) — tipos: Assembler
- `router.py` (7 KB) — tipos: Router
- `server.py` (35 KB) — tipos: ServerConnection, Server
- `utils.py` (1 KB) — tipos: Deadline

### `nuvem_mcp_hub/.venv/Lib/site-packages/websockets/trio/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `client.py` (30 KB) — tipos: ClientConnection, connect
- `connection.py` (50 KB) — tipos: Connection
- `messages.py` (11 KB) — tipos: Assembler
- `router.py` (7 KB) — tipos: Router
- `server.py` (26 KB) — tipos: ServerConnection, Server
- `utils.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/websockets/`
- `typing.py` (2 KB) — (sem cabeçalho)
- `uri.py` (3 KB) — tipos: WebSocketURI
- `utils.py` (2 KB) — (sem cabeçalho)
- `version.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/winloop/`
- `__init__.py` (8 KB) — tipos: Loop
- `_noop.py` (0 KB) — (sem cabeçalho)
- `_testbase.py` (16 KB) — tipos: MockPattern, TestCaseDict, BaseTestCaseMeta, BaseTestCase
- `_version.py` (1 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/winloop/includes/`
- `__init__.py` (0 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Lib/site-packages/yarl/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_parse.py` (10 KB) — (sem cabeçalho)
- `_path.py` (1 KB) — (sem cabeçalho)
- `_query.py` (4 KB) — (sem cabeçalho)
- `_quoters.py` (1 KB) — (sem cabeçalho)
- `_quoting.py` (0 KB) — (sem cabeçalho)
- `_quoting_py.py` (9 KB) — tipos: _Quoter, _Unquoter
- `_url.py` (62 KB) — tipos: UndefinedType, CacheInfo, _InternalURLCache, URL

### `nuvem_mcp_hub/.venv/Lib/site-packages/zlib_ng/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `_version.py` (1 KB) — (sem cabeçalho)
- `gzip_ng.py` (12 KB) — tipos: GzipNGFile
- `gzip_ng_threaded.py` (16 KB) — tipos: _ThreadedGzipReader, FlushableBufferedWriter, _ThreadedGzipWriter

### `nuvem_mcp_hub/.venv/Lib/site-packages/zlib_ng/zlib-ng/`
- `LICENSE.md` (1 KB) — (sem cabeçalho)
- `README.md` (14 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/.venv/Scripts/`
- `activate_this.py` (2 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/./`
- `cloud_copilot_hub.py` (51 KB) — tipos: AndroidRequest, AutoHealReport, SessaoConta, HeartbeatPayload

### `nuvem_mcp_hub/mt5_adapter_mc/`
- `__init__.py` (0 KB) — (sem cabeçalho)
- `ai_brain.py` (3 KB) — (sem cabeçalho)
- `auto_operator.py` (13 KB) — tipos: AutoOperator
- `learning_loop.py` (12 KB) — (sem cabeçalho)
- `mcp_server.py` (5 KB) — (sem cabeçalho)
- `mt5_core.py` (13 KB) — tipos: AdapterError
- `piloto_continuo.py` (2 KB) — (sem cabeçalho)
- `README.md` (3 KB) — (sem cabeçalho)
- `rest_server.py` (6 KB) — tipos: OrderIn, CloseIn, DeleteIn, CompileIn

### `nuvem_mcp_hub/./`
- `multi_broker_router.py` (7 KB) — (sem cabeçalho)
- `puter_bridge.py` (7 KB) — tipos: ImagemRequest, VozRequest, TextoRequest
- `quantum_hybrid_engine.py` (3 KB) — (sem cabeçalho)

### `nuvem_mcp_hub/tests/`
- `mega_bateria_15_cenarios.py` (12 KB) — (sem cabeçalho)
- `test_quantum_e_bateria.py` (4 KB) — (sem cabeçalho)
- `test_suite_caos_real.py` (6 KB) — (sem cabeçalho)

## 📈 Expert Advisor (MQL5 · MetaTrader 5)

_1 arquivos_


### `mt5-adapter-ea/./`
- `README.md` (1 KB) — (sem cabeçalho)

## 🧪 Scripts de teste & validação

_9 arquivos_


### `scripts/./`
- `bateria_simulacao.py` (6 KB) — (sem cabeçalho)
- `doctor_copilot_360.py` (10 KB) — tipos: CopilotDoctor360
- `gerar_arvore_projeto.py` (4 KB) — (sem cabeçalho)
- `README.md` (1 KB) — (sem cabeçalho)
- `smoke.py` (3 KB) — (sem cabeçalho)
- `stress_test_2000_cycles.py` (6 KB) — (sem cabeçalho)
- `validar_cantos_e_tempos.py` (4 KB) — (sem cabeçalho)
- `validar_dicionarios.py` (2 KB) — (sem cabeçalho)
- `validate_100_percent_e2e.py` (6 KB) — (sem cabeçalho)

## 🔁 CI/CD (GitHub Actions)

_3 arquivos_


### `.github/./`
- `dependabot.yml` (1 KB) — (sem cabeçalho)

### `.github/workflows/`
- `build_android_apk.yml` (3 KB) — (sem cabeçalho)
- `keepalive.yml` (1 KB) — (sem cabeçalho)

## 🚀 Blueprint de deploy (Render)

- `render.yaml` — (sem cabeçalho)

---

## Arquivos-raiz

- `.gitignore` — exclui `local.properties` (token secreto), builds e caches.
- `README.md` — porta de entrada do repositório: visão geral, releases, status do CI, instalação rápida.
- `render.yaml` — Blueprint Render: sobe o Hub `cloud_copilot_hub.py` com as variáveis de ambiente seguras.
