# Copilot Ultra 3D System — Estado Atual do Projeto (16/11/2026)

> Documento vivo. Atualizado a cada release. **Se algo aqui conflita com o código, o código manda.**
> Última atualização: sessão atual (mic / voz / v9.7.0-silk-motion / v9.6.2).

---

## 1. Visão geral

**Copilot Ultra 3D System** é um ecossistema composto por:
- **Android 3D overlay** (`android-mascot-app`, Kotlin, Package `com.seuprojeto.copilot`) — mascote flutuante, overlay always-on-top, Filament/3D (legado), Canvas custom renderer, IA offline/online híbrida.
- **Cloud MCP Hub** (`nuvem_mcp_hub/cloud_copilot_hub.py`, FastAPI, Render Free) — `/health`, `/api/live-snapshot`, `/mascote/fila`, `/comando`, `/social/*`, `/v7/*` (ranking/clãs/duelos/backup PQC/escudo MT5).
- **MetaTrader 5 EA** (`mt5-adapter-ea/CopilotLiveBridge.mq5`) — ponte de ordens (app → Hub → EA → MT5).
- **Command Center Web** em `https://copilot-ultra-3d-hub.onrender.com`.

**Dev / autor:** Henrique De Carvalho — `rickjax123@gmail.com` · WhatsApp +55 (21) 98315-8911

---

## 2. Mapa rápido das telas (3 abas + login + overlay)

| Tela | Conteúdo |
|---|---|
| **LoginActivity** | ENTRAR / CRIAR CONTA · chips "Salvar login por N dias" · "Manter conectado" · botão ENTRAR · sessão salva aparece quando existe (session restore) |
| **Aba NÚCLEO** | Modos de Trabalho (10 modos, 1 toque) · Controle Rápido (🎭 Mascote · ▶/⏸ Turno · 🔥 Ultra) · Jornada do Piloto (barra 1–25 + patente + XP) · Tarefas Autônomas (INICIAR TURNO / PARAR) · Detecção Automática de Apps · Central de Atividades · Chat com Copilot · Comunidade (SocialCommunityCard) · Arena Global (GlobalArenaSocialCard) |
| **Aba ARENA & AJUSTES** | Corpos & Paletas · Classes & Emblemas · Roupas & Trajes · Voz & Personalidade · Missões & Metas · Memória Viva · CONTA & SEGURANÇA · OPERAR MT5 · PRIMEIRO ACESSO · VOZ & BACKUP · MODO TESTE · MASCOTE (P/M/G) · BATERIA & 24/7 · **MODO ULTRA no rodapé** |
| **Aba MERCADO** | OPERAÇÃO MT5 (status Conectado + Abrir MT5 + Atualizar fila) · OPERADOR & HUB (status enxuto) · COTAÇÕES UNIVERSAIS (ao vivo) · GRÁFICO OPERACIONAL (MiniChartView) · CALENDÁRIO ECONÔMICO (colapsável) · NOTÍCIAS (colapsável) · SETUP DA IA (colapsável) · 🛑 EMERGÊNCIA GLOBAL (Kill-Switch) |
| **Overlay** | Mascote flutuante (topo) · nuvem de pensamento unificada na mesma janela · emojis anti-repetição · HUD de partículas (anel ciano/dourado) · ciclo vital 24h |

---

## 3. Gestos do mascote (MascotInteractionController.kt)

| Gesto | Ação |
|---|---|
| **1 toque** | Restaura da borda (se minimizado) ou reação rápida (DANCINHA_VITORIA) |
| **2 toques** | 🎙️ **Push-to-Talk** — abre o microfone UMA vez (`listenOnce()`) |
| **3+ toques** | ⚡ Interação especial (GOLPE_ESPADA + `onInteracaoEspecial`) |
| **Toque longo** | Minimiza no canto mais próximo (rosto espiando) |
| **Arrastar** | Move o mascote livremente; soltar encostado na borda 25dp → minimiza no canto |

**Regra de ouro do microfone (final):** ele **só** abre com **2 toques no mascote** (push-to-talk), ouve **uma vez**, executa e fecha. **Nunca** aparece sozinho. O duplo toque habilita `vozAtiva` automaticamente e chama `liberarParaEscutaManual()`. O wake-word contínuo foi **desativado no serviço** (`wakeWordAtivo = false`, `stopWakeWord()`, watchdog só desliga) — validado: **14 s sem nenhum reconhecimento automático**. Voz desligada por default no app (`vozAtiva = false`).

**Removido nesta sessão:** gatilho secreto de 8 toques (eliminava a possibilidade de ativar Ultra por acidente).

---

## 4. Releases publicadas (GitHub Releases)

| Tag | Conteúdo |
|---|---|
| v1.0.0 → v2.0.0 | Base histórica |
| v6.0.0-global / v6.0.1-global | Hub v5.0, Android v6, auto-release |
| v6.1.0 | Polimento UI (loops de animação, bolha 6s, toggle Ultra) |
| v7.0.0 | Escudo MT5, backup PQC, ranking, clãs, duelos, Wear OS, endpoints `/v7/*` |
| v8.1.0-living-soul | Ciclo vital 24h + clima/cotações + animações ancoradas |
| v9.1.0-smart-modes | 9 modos de trabalho em 1 toque |
| v9.2.0-unified-window | Nuvem e mascote irmãos na mesma janela |
| v9.3.0-auto-apps | Detecção e aprendizado automático de apps por modo (PackageManager) |
| v9.5.0 | Ranking em tabela real, MT5 completo na aba Mercado, logs → CentralEventHub |
| v9.6.0 | (Cantos únicos + trava de passeio) |
| v9.6.2 | Gestos 1/2/3 toques + Modo Ultra no rodapé da Arena + debounce 600ms |
| v9.7.0-silk-motion | Curva Quintic Ease-In-Out, velocidade 140px/s, VSYNC Choreographer |

**Pipeline:** push em `main` → CI `Build Android Mascot APK & Validate Hub` (validate-hub-python + build-android-release) → **Release só com tag `v*`** (workflow `softprops/action-gh-release` com `contents: write`).

---

## 5. O que funciona (validado no aparelho R9XY1016R6V)

- App abre e renderiza as 3 abas (Núcleo / Arena & Ajustes / Mercado)
- Mascote flutua com ciclo vital 24h (acordar, trabalhar, descansar, dormir)
- Botão 🎭 Mascote / Turno / 🔥 Ultra (Controle Rápido)
- Jornada do Piloto (barra 1–25) e XP real (ex: Nível 5 · Analista de Sinais · 2090 XP)
- Ranking Global ao vivo (`/v7/ranking`, tabela real com medalhas)
- Operação MT5: **● Conectado** — Hub ONLINE, Fila MT5: 0 ordem(ns)
- Botões reais: **Abrir MetaTrader 5**, **Atualizar fila**
- Cotações UNIVERSAIS ao vivo (cripto / forex / índices / commodities)
- Backup PQC na nuvem (GlobalArenaSocialCard + Voz & Backup na Arena)
- Detecção automática de apps: **93 vínculos por modo detectados** no aparelho
- Missões com XP real + botões "Coletar +X XP"
- Ao tocar no mascote: emoji sobe (46f + wobble), reação corporal
- Voz: 2 toques → microfone abre **uma vez** (ouvinte único, `listenOnce()`)

---

## 6. PENDÊNCIAS / O QUE NÃO ESTÁ VALIDADO

| Item | Status | Notas |
|---|---|---|
| **FPS real / 60 FPS** | ⚠️ Não medido | Otimização feita no `NextGenSilhouetteRenderer` (shaders + paths cacheados), mas **nunca medido** via `dumpsys gfxinfo` |
| **Peek / Rosto espiando na borda** | ⚠️ Código existe, nunca validado ao vivo | `MascotOverlayService.alternarMinimizarNaBorda()` |
| **Emoji sobe inteiro (janela expandida 170dp)** | ⚠️ Não confirmado visualmente | Janela do overlay expande temporariamente ao disparar emoji |
| **E2E 8/8** | ⚠️ Última vez passou antes das v9.x | Rodar `python scripts\validate_100_percent_e2e.py` com `COPILOT_TOKEN` no ambiente |
| **T04 `/comando` 401** | ⚠️ Já passou (8/8) com token alinhado | Depende do `COPILOT_TOKEN` no Render = `android-mascot-app/local.properties` |
| **Release automática por commit em `main`** | ❌ Não existe | Só tags `v*` geram release; commits em main só geram artifact |
| **CI verde para commits** | ✅ Último: sucesso | `43953643258` in_progress (mic fix) |
| **Mojibake residual** | ⚠️ Existe | Alguns arquivos têm acentos quebrados (ex.: "Mascote" correto, mas comentários/outros textos com `Ã§` em algumas linhas) |
| **`SmartAudioCopilotEngine.kt` com alteração não commitada** | ⚠️ Local | Guarda de `wakeWordAtivo` (usuário adicionou fora do meu commit — **NÃO commitar sem autorização**) |
| **LoginActivity** | ⚠️ Padronizada parcial | Chips de sessão via `createChoiceChip`, mas ainda tem `Button` legado (`tabEntrar`/`tabCriar`) |
| **DashboardActivity / HistoryActivity / OnboardingWizardActivity** | ⚠️ Fora do padrão visual | Telas legadas, não migradas para `CopilotDesignSystem` |
| **Aba Núcleo ainda longa** | ⚠️ | Modos + controle + jornada + tarefas + detecção + chat + social + arena — scroll grande |
| **Colapsáveis na aba Mercado** | ✅ Feito | Calendário, Notícias, Setup IA colapsáveis |
| **Colapsáveis na aba Arena** | ✅ Feito | `collapsibleOf(...)` para Voz, Conta, Mascote, Bateria, Modo Teste, PRIMEIRO ACESSO |
| **Colapsáveis na aba Núcleo** | ❌ Não feito | Modos, Jornada, Social, Arena Global ainda não têm minimize |
| **Kit de comandos por voz (UnifiedCommandDispatcher)** | ❌ Não implementado | Spec da v10 não foi aplicada — exige sessão dedicada |
| **Autor do mascote respeita LIVRE (sem tela)** | ✅ OK | `ScreenActionAgent` bloqueia toques no modo LIVRE |
| **Armas únicas (MascotWeaponsAndMovesFX)** | ⚠️ Implementadas, não testadas ao vivo em produção | `LAMINA_PLASMA` default equipada |
| **Backup/Restaurar PQC na nuvem** | ⚠️ Código pronto, não testado com conta nova | `V7HyperModules.sincronizarBackupZeroKnowledge` + `restaurarBackupZeroKnowledge` |
| **Dupla ativação de voz** | ✅ Corrigido | `vozAtiva` default OFF; só escuta contínua com `wakeWordAtivo && vozAtiva` explícitos |

---

## 7. Problemas conhecidos / dívidas técnicas

1. **Disco C: quase cheio** — já chegou a **0 bytes livres** (quebrou o build e apagou `MarketData.kt`). Hoje ~7,7 GB livres. **Atenção**: `git` e builds podem corromper arquivo aberto se o disco encher de novo.
2. **Mascote sobrepõe cards** — o overlay é sempre por cima; em algumas posições cobre texto da aba Núcleo. **Parcialmente mitigado** (spawn no canto inferior direito), mas o mascote passeia pelo centro.
3. **`MascotOverlayService.kt` cresceu demais** (>1300 linhas) — lógica de áudio, overlay, nuvem, MT5, social, ciclo vital, autonomia tudo junto. **Refactor recomendado** em módulos.
4. **`MainActivity.kt` ~2800 linhas** — abas e lógica de UI misturadas; difícil manter.
5. **Dead code** — `txtStatus*`, `atualizarStatusPainel`, `atualizarAppsELogs`, `telaRefresher` parcialmente podados; ainda há referências órfãs.
6. **Duplicação** — `PROCESSAMENTO PQC` existe em 3 lugares (`GlobalArenaSocialCard`, `VOZ & BACKUP`, `V7HyperModules`).
7. **`DashboardActivity.kt` / `HistoryActivity.kt`** — inativos/sem rota clara.
8. **`.idea/`** — pasta local não commitada (correto), mas presente.
9. **`Feed` de mensagens diretas** (`novas_mensagens_diretas`) — existe no Hub mas a UI do mural só mostra global; não há tela dedicada de DM.
10. **`AutoAppModeMatcher`** aprende apps, mas o usuário ainda precisa abrir o app com o modo ativo uma vez para ele "aprender".

---

## 8. Comandos essenciais (Windows + PowerShell)

```powershell
# Build de release
cd android-mascot-app
$env:JAVA_HOME = "C:\Users\Micro\.gradle\jdks\eclipse_adoptium-17-amd64-windows.2"
.\gradlew.bat assembleRelease

# Instalar no aparelho
adb -s R9XY1016R6V install -r app\build\outputs\apk\release\app-release.apk
adb -s R9XY1016R6V shell monkey -p com.seuprojeto.copilot -c android.intent.category.LAUNCHER 1

# E2E (token do local.properties = local.properties na raiz, NÃO o do Render — use o do RENDER para o T04)
$env:COPILOT_TOKEN = "<TOKEN_DO_RENDER>"
python scripts\validate_100_percent_e2e.py

# CI / Release (só tags disparam release)
git tag -a v9.8.0 -m "v9.8.0 - notas"
git push origin v9.8.0

# Ver CI
gh run list --repo apolopanda500/copilot-ultra-3d-system --limit 3
gh release view v9.7.0-silk-motion --repo apolopanda500/copilot-ultra-3d-system
```

**Device:** `R9XY1016R6V` (ADB) · **App:** `com.seuprojeto.copilot` · **Hub:** `https://copilot-ultra-3d-hub.onrender.com` (Render Free — dorme, ~50s p/ acordar)

**Token do Hub (Render env `COPILOT_TOKEN`):** o mesmo valor configurado em `local.properties` (chave `copilot.hub.token`) — **não commitar** (`.gitignore` protege `local.properties`). Nunca registrar o valor real em documentação.

---

## 9. Working tree (final da sessão)

```
?? .idea/          ← pasta local (correto não commitar)
?? docs/*.png      ← screenshots de validação (preservados)
```

Todas as correções de código foram commitadas. Último commit de código: `19bc4a3` — `fix(mic): desativa wake-word automatico; microfone apenas por duplo toque`. Registro completo da sessão em `docs/REGISTRO_SESSAO_2026-11-16_FINAL.md`.

---

## 10. Mapa de dependências / pontos sensíveis

| Componente | Arquivo | Risco |
|---|---|---|
| Overlay 24/7 | `MascotOverlayService.kt` | Crash derruba mascote; timeout no Render derruba Hub |
| Mascote 3D | `MascotAvatarView.kt` + `NextGenSilhouetteRenderer.kt` | Alocação por frame → GC stutter; shaders cacheados hoje |
| Voz | `SmartAudioCopilotEngine.kt` | Wake-word sempre ativo se mal configurado |
| IA offline | `LocalOfflineLlmRunner.kt` | Modelo não baixado → fallback simbólico (ok) |
| Comandos | `WakeCommandDispatcher.kt` | Executa ações reais (instalar apps) — supervisionar |
| Hub | `nuvem_mcp_hub/cloud_copilot_hub.py` | FastAPI + persistência em disco (`hub_persistent_state.json`) |
| MT5 | `mt5-adapter-ea/CopilotLiveBridge.mq5` | EA no terminal — órbita externa ao app |

---

## 11. Próximos passos sugeridos (ordem de impacto)

1. **Medir FPS real** (`adb shell dumpsys gfxinfo com.seuprojeto.copilot framestats`) — confirmar se a otimização de ponteiros/shaders resolveu o "picotado".
2. **Commitar o guard `wakeWordAtivo`** (alinhado à correção do mic).
3. **E2E 8/8** — revalidar após as v9.6/v9.7 (especialmente T04 `/comando`).
4. **Colapsáveis na aba Núcleo** (grandes demais hoje).
5. **Unificar `LoginActivity`** ao `CopilotDesignSystem` (remover botões legados).
6. **`.gitignore` dos `.idea/`** — garantir que nunca entra no repo.
7. **Tag v9.8.0** quando houver polimento acumulado.
8. **`Backup PQC`** — testar salvar num celular "limpo" e restaurar em outro (único jeito de garantir Zero-Knowledge de verdade).
9. **`ls` dos logs do Hub no Render** — ver se `/heartbeat` e `/comando` estão com latência aceitável.
10. **Remover `DashboardActivity` / `HistoryActivity`** se não forem usados (ou migrar).

---

## 12. Segurança / Segredos

- `local.properties` (token do Hub) → no `.gitignore` (raiz e `android-mascot-app/`)
- `.env` do Render → não commitado; `COPILOT_TOKEN` vive nas env vars do serviço
- GitHub Actions secrets: `RELEASE_KEYSTORE_*` (keystore do APK release), `CLOUD_HUB_TOKEN` (não obrigatório; mascarado no log)
- **Regra**: nunca commitar chave/keystore; nunca logar o token (hoje `Log.d` foi removido dos fluxos de auth)

---

## 13. Notas de versão rápidas (últimas 5)

| Versão | Data | Destaque |
|---|---|---|
| v9.7.0-silk-motion | hoje | Curva Quintic, 140px/s, VSYNC, Choreographer, pausas 16s |
| v9.6.2 | hoje | Gestos 1/2/3 toques, Ultra no rodapé, debounce 600ms |
| v9.6.0 | hoje | Cantos únicos, trava de passeio, validadores |
| v9.5.0 | hoje | Ranking real, MT5 em Mercado, logs→CentralEventHub, CI Release fix |
| v9.3.0-auto-apps | hoje | Detecção automática de apps por modo |

---

## 14. Links úteis

- Repositório: `https://github.com/apolopanda500/copilot-ultra-3d-system`
- Releases: `https://github.com/apolopanda500/copilot-ultra-3d-system/releases`
- Hub: `https://copilot-ultra-3d-hub.onrender.com`
- CI: `https://github.com/apolopanda500/copilot-ultra-3d-system/actions`

---

*Fim do documento. Manter atualizado após cada release.*
