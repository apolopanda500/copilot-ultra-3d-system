# Arquitetura e Módulos (Copilot Ultra 3D)

Visão integrada dos módulos, responsabilidades e correlações do ecossistema.

## Visão geral

```
[Usuário] ⇄ [App Android (mascote/voz/modos/overlay)]
                 ⇅ HTTPS (hub)
           [Nuvem MCP Hub / FastAPI]
                 ⇅ fila/comandos
           [MT5 Adapter EA (MQL5)] ⇄ [MetaTrader 5 / Corretora]
```

- **Android**: interface viva (mascote), comandos de voz "Mascote", modos de trabalho, turnos, acessibilidade/overlay, gestão de energia e segurança local.
- **Hub (nuvem)**: orquestração, endpoints de saúde/mídia/MT5/IA, autenticação por token, integração com provedores.
- **MT5 EA**: consome fila do hub e executa operações com travas locais.
- **Scripts/Docs**: validação, simulação de regras e documentação operacional.

## Módulos principais (Android)

### Núcleo de experiência e controle
- `MainActivity`, `CopilotDesignSystem`: UI, gerenciador de modos, turno, status e configurações.
- `ModosTrabalho`: modos **Livre, Tarefas, Trader, Integral** (seleção humana, resumo, histórico, permissões de contexto).
- `CicloTrabalho`: ciclo/turno contínuo (sem limite por padrão), pausas por segurança (bateria baixa, mídia ativa, app pessoal, modo livre, sistema pausado), status e logs.
- `TarefasAutomaticas`, `ConfiguracaoApps`: alvo/configuração de apps e execução de tarefas no contexto permitido.
- `CopilotSettings`: preferências (voz, aparência, comportamento, energia, limites/contadores diários).

### Mascote, interação e presença
- `MascotOverlayService`, `MascotInteractionController`, `MascotAvatarView`, `MascotVisualEngine`, `MascotPresenceController`: overlay, animações, toque/arrasto, presença e feedback visual.
- `SmartAudioCopilotEngine`, `WakeCommandDispatcher`, `DjController`: voz/wake-word "Mascote", despacho de comandos, controle de mídia.
- `AdSweeper`, `CopilotAccessibilityService`: suporte a detecção/fechamento seguro de anúncios e automação assistida (respeitando limites de segurança da build).

### Energia, resiliência e memória
- `AdaptiveBatteryGovernor`: economia de bateria (manual/automática), resumo de energia e integração com render/overlay.
- `AutoRevive`, `BootReceiver`, `RealTimeSelfHealing`, `Supervisor24h`: continuidade operacional e recuperação.
- `NeuralMemoryDatabase`, `LivingMemory`, `ScreenEventLog`, `MissionEngine`, `PlanoMissoes`: memória, eventos, missões e planejamento.

### Mercado e integrações
- `MarketData`, `TechnicalAnalysis`, `BrokerVault`, `CryptoVault`: dados e utilidades de mercado/credenciais locais conforme implementação.
- Integração com hub via `DynamicEndpointManager` e clientes HTTP.

## Módulos externos

### `nuvem_mcp_hub/`
- `cloud_copilot_hub.py`: API FastAPI (health, neural/mídia, MT5 queue/status, etc.), autenticação por token, fallback de modelos/provedores.
- `multi_broker_router.py`, `quantum_hybrid_engine.py`, `puter_bridge.py`: roteamento e extensões.

### `mt5-adapter-ea/`
- `AdaptadorCopilot.mq5`: EA que consulta o hub, executa comandos e aplica travas locais (perda diária, posições, polling).

### `scripts/`
- `smoke.py`: smoke test do hub.
- `bateria_simulacao.py`: simulação de invariantes de lógica (modos, energia, anúncios, risco, turno).

## Correlações importantes
- **Modo + Turno + Segurança**: modo selecionado define foco; turno controla execução contínua; pausas automáticas protegem usuário/mídia/bateria.
- **Voz + Overlay**: wake-word ativo sem mídia; comandos sempre prefixados por "Mascote" com filtros para reduzir falsos positivos.
- **Energia + Experiência**: governor ajusta custo visual automaticamente em bateria baixa e informa status no gerenciador.
- **Hub + MT5 + App**: token compartilhado e endpoints padronizados; operações sensíveis protegidas por autenticação e kill-switch/travas.

## Expansão recomendada (incremental)
- Consolidar automações por "capabilities" habilitáveis por modo e permissão.
- Métricas/telemetria local estruturada para diagnóstico.
- Testes instrumentados Android para fluxos críticos (overlay, acessibilidade, voz).
- Contratos de API versionados entre app/hub/EA e suíte de integração end-to-end.