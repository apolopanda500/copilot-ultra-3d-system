# Inventário Completo da UI — Copilot Ultra 3D System (estado atual)

Documento gerado a partir do código-fonte real (`MainActivity.kt`, `ui/design/*`, `CopilotDesignSystem.kt`, `LoginActivity.kt`, `MascotOverlayService.kt`). Reflete o que o usuário vê em tela, organizado por aba/tela.

## 0. Telas / Abas

| Tela | Conteúdo |
|---|---|
| `LoginActivity` (porta de entrada) | COPILOT ULTRA 3D — "Seu companheiro de IA autônomo". Botões **ENTRAR** / **CRIAR CONTA**, chips de "Salvar login por N dias" (1/7/30/90), checkbox "Manter conectado", botão **ENTRAR** principal, sessão salva indicada quando existe |
| `MainActivity` → **Aba 1: Núcleo** | Operação diária, modos, permissões, atividade da tela, logs, chat |
| `MainActivity` → **Aba 2: Arena & Ajustes** | Personagem, aparência, classes, progressão, habilidades, sistema/conta |
| `MainActivity` → **Aba 3: Mercado** | Cotações, gráfico, calendário econômico, MT5, notícias, emergência |
| `Overlay` (`MascotOverlayService`) | Mascote flutuante + bolha/nuvem de pensamento + emojis + HUD |

## 1. ABA NÚCLEO — Cards e Botões

### 1.1 MODO DE TRABALHO AUTOMÁTICO (`WorkModesSelectorCard`)
- Botão **● ATIVO / ⏸ PAUSADO** (liga/desliga o turno)
- Grade 3×3 com **9 modos** (selecionar ativa na hora): Companhia Livre, Executor de Tarefas, Analista de Mercado, Piloto Integral 24/7, Foco & Estudo, Conexão Social, Bem-Estar & Pausas, Inspiração Criativa, Sentinela de Tela

### 1.2 HERÓI / TAREFAS AUTÔNOMAS (`tarefasCard`)
- Botão **▶ INICIAR TURNO (SEM LIMITE)** (verde)
- Botão **⏹ PARAR TURNO**

### 1.3 STATUS / INVOCAR MASCOTE (`hero` + `txtMascotState`)
- Botão **🚀 INVOCAR MASCOTE NA TELA / 🧹 RECOLHER MASCOTE** (`btnMascote`)

### 1.4 DETECÇÃO AUTOMÁTICA DE APPS (`autoAppsCard`) — novo v9.3
- Botão **🔄 RE-ESCANEAR APPS INSTALADOS**
- Texto: "Classificação inteligente ativa: N vínculos por modo"

### 1.5 CONFIGURAR APPS POR MODO (OPCIONAL) (`configAppsCard`)
- Botão **⚙️ ESCOLHER APP PARA MODO ATUAL** (dialogo "Escolher app para X")
- Botão **🗑️ LIMPAR CONFIGURAÇÃO**

### 1.6 PERMISSÕES (`chipsCard`)
- Linhas de status (sem botão): Sobreposição / Acessibilidade / Microfone / Notificações / Mascote / **Modo (ULTRA/NORMAL)** / Herói nível

### 1.7 ATIVIDADE DA TELA (AO VIVO) (`appsCard`)
- Texto "Em primeiro plano: …" + lista de apps recentes (sem botões)

### 1.8 LOGS · TUDO EM UM SÓ LUGAR (`logsCard`)
- Terminal de eventos (tela / mercado / tarefas / anúncios)

### 1.9 CENTRAL UNIFICADA DE LOGS & AVISOS (`CentralLogsConsoleCard`)
- Filtros (chips): **TODOS / MT5 / MERCADO / IA / RPG / ALERTAS / SISTEMA**
- Botão **LIMPAR** (texto de limpeza)

### 1.10 💬 FALAR COM O COPILOT (`chatCard`)
- Campo de texto + enviar (via `enviarAoCopilotChat`)

### 1.11 PROGRESSÃO REAL & COMUNIDADE (`SocialCommunityCard`)
- Botão **💾 SALVAR APELIDO & SINCRONIZAR**
- Botão **📲 COMPARTILHAR APP (LINK APK)**
- Botão **🚀 ENVIAR MENSAGEM GLOBAL (+20 XP)**
- Campo de apelido + lista de pilotos conectados + mural ao vivo

### 1.12 RANKING/ARENA GLOBAL (`GlobalArenaSocialCard`)
- Botões: **ATUALIZAR RANKING**, **CRIAR / ENTRAR NO CLÃ (+100 XP COLETIVO)**, **LANÇAR DESAFIO PVP (50 XP)**, **☁️ SALVAR BACKUP NA NUVEM (Zero-Knowledge PQC)**, **📥 RESTAURAR DA NUVEM**
- Campos: TAG do Clã, ID do rival, meta do duelo, ID antigo (restaurar)

## 2. ABA ARENA & AJUSTES — Cards e Botões

### 2.1 ARENA RPG & ACADEMIA (`intro`)
- Header "⚔️ ARENA RPG & ACADEMIA"

### 2.2 SEXO & GÊNERO (`genderCard`)
- Chips: **Masculino / Feminino**

### 2.3 CORPOS & PALETAS (`cardCorpos`)
- **CORPOS & FORMAS** (grid, 12 silhuetas): Robô Pequeno, Gata Fofinha, Dragão Mirim, Alienígena Verde, Astronauta Espacial, Anjo Luminoso, Ninja da Sombra, Ciborgue Dourado, Fada da Natureza, Samurai Eterno, Demônio do Fogo, Mago Cósmico
- **CORES & PALETAS** (grid, 9 paletas): Neon, Pastel, Dourado, Gelo, Sombra, Floresta, Coral, Arco-íris, Abismo

### 2.4 CLASSES & EMBLEMAS (`cardClasses`)
- Grid (12 classes): Guardião, Guerreiro, Arcano, Sombra (emblema), Caçador, Médico, Engenheiro, Berserker, Paladino, Assassino (e outras 2)

### 2.5 ROUPAS & TRAJES (`cardRoupas`)
- Grid (12 trajes): Aventureiro, Piloto, Cozinheiro, Cavaleiro, Bruxo, Pirata, Super-Herói, Senhor do Tempo, Rainha do Gelo, Rainha Élfica, Imperador, Deus Cósmico
- Cada toque troca a **VESTIMENTA REAL** desenhada sobre o corpo (`OutfitAndArmorRenderer`)

### 2.6 VOZ & PERSONALIDADE (`cardVoz`)
- Botão **Trocar voz** (diálogo com lista de `VoicePersona`)
- Nota "Tamanho do mascote fica em SISTEMA, CONTA & VOZ"
- Catálogo (rodapé): X corpos · Y paletas · Z classes · W trajes · V vozes

### 2.7 HERÓI & JORNADA (`heroCard`) — **Tabela estruturada**
- Tabela: Modo | ULTRA/Normal · Nível x/10 · XP atual · XP hoje · Patente · INT · AGI · PRE

### 2.8 OPERAÇÃO MT5 (`opCard`)
- Botão **Abrir MetaTrader 5**
- Botão **Atualizar fila** (consulta Hub)
- Texto da fila em monospace

### 2.9 SELOS & TÍTULOS (`selosCard`)
- Grade 3×3 de selos (Nascido/Dentado/Estrategista/Comandante/Soberano/Supremo); no clique, **equipa título** quando desbloqueado

### 2.10 MISSÕES & METAS (`missaoCard`)
- Chips de período: **HOJE / SEMANA / MÊS**
- Botão **Coletar +X XP** por missão concluída

### 2.11 MEMÓRIA VIVA (APRENDIZADO DIÁRIO) (`memoriaCard`)
- Texto/estatísticas (sem botões)

### 2.12 MASTER PROGRESSION (`MasterProgressionCard`)
- **TÍTULOS DESBLOQUEADOS** (chips; toque para equipar)
- **HABILIDADES ATIVAS (MÁX. 3)** (chips; toque para ativar/desativar)
- **CONQUISTAS REAIS** (lista)

### 2.13 SISTEMA, CONTA & VOZ (`sistemaIntro` … `devCard`)
- **CONTA & SEGURANÇA** (`contaCard`) — **Tabela estruturada**: Nome/ID/email/sessão + botões de conta (exportar/backup)
- **CONEXÕES** (`conexoesCard`) — URL do Hub + **campo Token mascarado** (senha, sem preencher) + botões **Salvar conexão / Testar servidor** (senhas nunca exibidas)
- **OPERAR MT5** (`mt5Card`)
- **PRIMEIRO ACESSO** (`tutCard`)
- **SERVIDOR MCP** (`serverCard`)
- **VOZ DO COPILOT** (`voiceCard`)
- **MODO TESTE** (`testeCard`) — Botão **ATIVAR TUDO / VOLTAR AO NORMAL**
- **MASCOTE** (`mascoteCard`) — **Tabela estruturada**: tipo/tamanho/silhueta
- **BATERIA & OPERAÇÃO 24/7** (`batteryCard`) — **Tabela estruturada**: economia/24-7/proteção
- **DESENVOLVEDOR** (`devCard`) — **Tabela estruturada**: PID/versões

### 2.14 Emoji / overlay
- Toque simples = aceno+emoji (anti-repetição), duplo toque = chuva de emojis (`playEmojiRain`), arraste = move com inércia, soltar encostado na borda = **Peek Mode** (rosto espiando), toque no rosto = restaura

## 3. ABA MERCADO — Cards e Botões

### 3.1 COTAÇÕES UNIVERSAIS (AO VIVO) (`cotacoesCard`)
- Grid de cards de cotação (BTC/ETH/BNB/SOL/XRP + índices + FX) — preço ao vivo monospace

### 3.2 GRÁFICO OPERACIONAL · focoAtivo (`chartCard`)
- **MiniChartView** (candles): arrasto eixo Y = escala, duplo toque = reenquadrar, pan horizontal, chips de timeframe (1m/5m/15m/30m/1H/4H/D/W)
- Botão **↻ ATUALIZAR GRÁFICO E IA**
- EMA/VWAP/SMA chips, "AUTO"

### 3.3 CALENDÁRIO ECONÔMICO (`calCard`)
- Lista de eventos com impacto (filtro de impacto/touros)
- Botões/chips de impacto

### 3.4 CONEXÕES REAIS (`conexCard`)
- Links reais de corretoras/plataformas

### 3.5 NOTÍCIAS DO MERCADO (REAL) (`newsCard`)
- Feed de notícias ao vivo

### 3.6 SETUP DA IA (TEMPO REAL) (`aiCard`)
- Botões **↻ RECALCULAR IA (forçar dados novos)** (+ detalhes do setup atual)

### 3.7 EMERGÊNCIA GLOBAL (`killCard`)
- Botão **🛑 PARADA DE EMERGÊNCIA (KILL-SWITCH)** (vermelho)

## 4. TABELAS (estruturadas / técnicas)

| Tabela | Local | Conteúdo |
|---|---|---|
| **HERÓI & JORNADA** | Arena | Modo, Nível, XP, XP hoje, Patente, INT/AGI/PRE |
| **CONTA & SEGURANÇA** | Ajustes | Conta, ID PILOT-XXXX, sessão, saúde da conta |
| **MASCOTE** | Ajustes | Tipo/silhueta, tamanho, paleta |
| **BATERIA & 24/7** | Ajustes | Economia, vigília 24/7, proteção térmica |
| **DESENVOLVEDOR** | Ajustes | PID, versão, commit/build |
| **LOGS · TUDO EM UM SÓ LUGAR** | Núcleo | Terminal de eventos (sem tabela viva: é console) |
| **COTAÇÕES** | Mercado | Preço/variação por ativo (grid, não `createStructuredTable`) |
| **HERÓI & JORNADA** usa `createStructuredTable` | | |

## 5. Overlay / Mascote flutuante
- **Bolha/Nuvem de pensamento** (janela unificada) — texto curto + auto-desaparece (~6 s)
- **Emojis** (46f + wobble, anti-repetição): aceno no toque, chuva no toque duplo
- **HUD de partículas + anel** (dourado no Ultra / ciano no Normal)

## 6. Dívidas técnicas visíveis (a atacar na próxima rodada)
- `LoginActivity` usa Buttons legados (fora do `CopilotDesignSystem`)
- `DashboardActivity` / `HistoryActivity` / `OnboardingWizardActivity` fora do padrão novo
- Seção **CONEXÕES** ainda contém campo de **Token do Hub** (sem exibição, mas dá para mascarar com ocultação de valor + só salvar explicitamente — já ajustado)
- Status **Modo** na aba Núcleo já sincronizado (corrigido)
- Avatares/grades sem virtualização (12×12 grids reconstruídos por troca de seleção — mitigado pelo no-flash swap)
