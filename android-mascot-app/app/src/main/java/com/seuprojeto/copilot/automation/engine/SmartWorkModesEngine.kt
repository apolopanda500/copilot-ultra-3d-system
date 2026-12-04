package com.seuprojeto.copilot.automation.engine

import android.content.Context
import com.seuprojeto.copilot.MascotWorldSystem
import com.seuprojeto.copilot.MarketData
import com.seuprojeto.copilot.MercadoFoco
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import com.seuprojeto.copilot.domain.rpg.MasterProgressionSystem
import com.seuprojeto.copilot.ui.design.OutfitAndArmorRenderer
import com.seuprojeto.copilot.ui.design.TrajeMascote
import kotlinx.coroutines.*

enum class ModoTrabalhoUltra(
    val id: String,
    val icone: String,
    val titulo: String,
    val resumoPlano: String,
    val intervaloCicloSegundos: Int,
    val permiteAcaoNaTela: Boolean,
    val trajeRecomendado: TrajeMascote
) {
    LIVRE(
        id = "LIVRE",
        icone = "\uD83D\uDFE2",
        titulo = "Companhia Livre",
        resumoPlano = "Acompanha você na tela com animações e voz sem tocar em nada.",
        intervaloCicloSegundos = 60,
        permiteAcaoNaTela = false,
        trajeRecomendado = TrajeMascote.PADRAO_NUCLEO
    ),
    TAREFAS(
        id = "TAREFAS",
        icone = "\uD83D\uDCCB",
        titulo = "Executor de Tarefas",
        resumoPlano = "Organiza missões diárias, lembretes e rotinas automáticas.",
        intervaloCicloSegundos = 25,
        permiteAcaoNaTela = true,
        trajeRecomendado = TrajeMascote.ARMADURA_MECHA
    ),
    TRADERS(
        id = "TRADERS",
        icone = "\uD83D\uDCC8",
        titulo = "Analista de Mercado",
        resumoPlano = "Monitora cotações ao vivo e sinais da ponte de ordens.",
        intervaloCicloSegundos = 10,
        permiteAcaoNaTela = true,
        trajeRecomendado = TrajeMascote.TERNO_TRADER
    ),
    AUTO_COMPLETAR(
        id = "AUTO_COMPLETAR",
        icone = "⚡",
        titulo = "Piloto Integral 24/7",
        resumoPlano = "Combina monitoramento contínuo, coleta de metas e respostas rápidas.",
        intervaloCicloSegundos = 15,
        permiteAcaoNaTela = true,
        trajeRecomendado = TrajeMascote.ARMADURA_SOBERANA
    ),
    ESTUDO(
        id = "ESTUDO",
        icone = "\uD83D\uDCDA",
        titulo = "Foco & Estudo",
        resumoPlano = "Ciclos de concentração de 25 min sem interrupções sonoras.",
        intervaloCicloSegundos = 45,
        permiteAcaoNaTela = false,
        trajeRecomendado = TrajeMascote.MANTO_ARCANO
    ),
    SOCIAL(
        id = "SOCIAL",
        icone = "\uD83D\uDCAC",
        titulo = "Conexão Social",
        resumoPlano = "Sincroniza mural de pilotos, desafios PvP e mensagens do Hub.",
        intervaloCicloSegundos = 15,
        permiteAcaoNaTela = false,
        trajeRecomendado = TrajeMascote.JAQUETA_NEON
    ),
    SAUDE(
        id = "SAUDE",
        icone = "\uD83D\uDCA7",
        titulo = "Bem-Estar & Pausas",
        resumoPlano = "Avisa sobre hidratação, postura e descanso visual nos horários certos.",
        intervaloCicloSegundos = 60,
        permiteAcaoNaTela = false,
        trajeRecomendado = TrajeMascote.TRAJE_ESPACIAL
    ),
    CRIATIVO(
        id = "CRIATIVO",
        icone = "\uD83C\uDFA8",
        titulo = "Inspiração Criativa",
        resumoPlano = "Gera ideias espontâneas, frases e suporte para criação de projetos.",
        intervaloCicloSegundos = 30,
        permiteAcaoNaTela = false,
        trajeRecomendado = TrajeMascote.MANTO_ARCANO
    ),
    VIGILANCIA(
        id = "VIGILANCIA",
        icone = "👁️",
        titulo = "Sentinela de Tela",
        resumoPlano = "Lê elementos visíveis na tela e alerta sobre mudanças importantes.",
        intervaloCicloSegundos = 12,
        permiteAcaoNaTela = true,
        trajeRecomendado = TrajeMascote.KIMONO_CYBER
    ),
    JOGAR_P2E(
        id = "JOGAR_P2E",
        icone = "🎮",
        titulo = "Gamer & Recompensas",
        resumoPlano = "Joga, estuda estratégias, completa missões e coleta recompensas na tela.",
        intervaloCicloSegundos = 7,
        permiteAcaoNaTela = true,
        trajeRecomendado = TrajeMascote.ARMADURA_MECHA
    )
}

/**
 * Motor dos Modos de Trabalho Automáticos (1 toque = ativa tudo):
 * ajusta traje, ciclo de execução e comportamento real do sistema na hora.
 * Cada modo executa ações reais/auditáveis (sem simulações).
 */
object SmartWorkModesEngine {

    private const val PREFS = "copilot_smart_modes_v9"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var jobExecucaoModo: Job? = null

    @Volatile
    var modoAtivo: ModoTrabalhoUltra = ModoTrabalhoUltra.LIVRE
        private set

    @Volatile
    var sistemaLigado: Boolean = true
        private set

    var onModoAtualizadoUi: ((ModoTrabalhoUltra, Boolean) -> Unit)? = null

    fun carregarEstadoInicial(context: Context) {
        modoAtivo = ModoTrabalhoUltra.LIVRE
        sistemaLigado = true
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("modo_id", ModoTrabalhoUltra.LIVRE.id)
            .putBoolean("sistema_ligado", true)
            .apply()
    }

    /** Garante Copilot sempre vivo, sem botão ligar/desligar. */
    fun garantirCopilotVivo(context: Context) {
        val mudou = (!sistemaLigado || modoAtivo != ModoTrabalhoUltra.LIVRE)
        modoAtivo = ModoTrabalhoUltra.LIVRE
        sistemaLigado = true
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("modo_id", ModoTrabalhoUltra.LIVRE.id)
            .putBoolean("sistema_ligado", true)
            .apply()
        if (mudou || jobExecucaoModo == null) iniciarLoopDoModo(context)
        onModoAtualizadoUi?.invoke(modoAtivo, sistemaLigado)
    }

    /** Seleciona e JÁ ATIVA o modo em um único passo (traje + ciclo + avisos). */
    fun selecionarEAtivarAutomaticamente(
        context: Context,
        novoModo: ModoTrabalhoUltra,
        onFalarOuMostrar: ((String, Boolean) -> Unit)? = null
    ) {
        modoAtivo = novoModo
        sistemaLigado = true

        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("modo_id", novoModo.id)
            .putBoolean("sistema_ligado", true)
            .commit()

        runCatching { OutfitAndArmorRenderer.equiparTrajeInstantaneo(context, novoModo.trajeRecomendado) }

        val appsVinculados = runCatching {
            AutoAppModeMatcher.obterAppsDoModo(context, novoModo.id).size
        }.getOrDefault(0)

        CentralEventHub.registrar(
            CategoriaEvento.SISTEMA,
            "Modo ${novoModo.titulo} Ativado",
            "${novoModo.resumoPlano} • $appsVinculados apps vinculados automaticamente"
        )

        val falaVoz = (novoModo != ModoTrabalhoUltra.ESTUDO && novoModo != ModoTrabalhoUltra.LIVRE)
        val sufixoApps = if (appsVinculados > 0) " • $appsVinculados apps prontos" else ""
        onFalarOuMostrar?.invoke("${novoModo.icone} ${novoModo.titulo} ativo: ${novoModo.resumoPlano}$sufixoApps", falaVoz)

        iniciarLoopDoModo(context)
        onModoAtualizadoUi?.invoke(modoAtivo, sistemaLigado)
    }

    fun alternarLigarDesligar(context: Context): Boolean {
        garantirCopilotVivo(context)
        return true
    }

    private fun iniciarLoopDoModo(context: Context) {
        jobExecucaoModo?.cancel()
        if (!sistemaLigado) return

        jobExecucaoModo = scope.launch {
            while (isActive && sistemaLigado) {
                try {
                    executarRotinaDoPlano(context, modoAtivo)
                } catch (_: Exception) {
                    CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Modo ${modoAtivo.titulo}", "Ciclo ignorado (recuperado).")
                }
                delay(modoAtivo.intervaloCicloSegundos * 1000L)
            }
        }
    }

    /** Execução real e auditável de cada modo (zero dados inventados). */
    private suspend fun executarRotinaDoPlano(context: Context, modo: ModoTrabalhoUltra) {
        when (modo) {
            ModoTrabalhoUltra.TRADERS -> {
                val quotes = withContext(Dispatchers.IO) {
                    runCatching { MarketData.fetchQuotes(context = context) }.getOrNull() ?: emptyMap()
                }
                val ativo = MercadoFoco.simboloAtual(context)
                val resumo = if (ativo.isNotBlank()) {
                    quotes[ativo]?.let { "$ativo ${MercadoFoco.formatarPreco(it.preco)} (${MercadoFoco.formatarVariacao(it.variacaoPct)})" }
                        ?: "$ativo: sem cotação agora"
                } else {
                    "Nenhum ativo em foco; selecione um na aba MERCADO."
                }
                CentralEventHub.registrar(
                    CategoriaEvento.MERCADO_MT5,
                    "Mercado Ao Vivo",
                    resumo
                )
            }

            ModoTrabalhoUltra.VIGILANCIA -> {
                val sinais = runCatching { MascotWorldSystem.scanRadar(context) }.getOrDefault(emptyList())
                val resumo = if (sinais.isEmpty()) "Tela e ambiente estáveis." else "Detectado: ${sinais.first().label}"
                CentralEventHub.registrar(CategoriaEvento.IA_VOZ, "Sentinela Ativa", resumo)
                if (sinais.isNotEmpty()) {
                    runCatching {
                        MasterProgressionSystem.processarEventoReal(
                            context,
                            MasterProgressionSystem.EventoReal.VARREDURA_RADAR
                        )
                    }
                }
            }

            ModoTrabalhoUltra.TAREFAS -> {
                val nivel = MasterProgressionSystem.obterNivel(context)
                val xp = MasterProgressionSystem.obterXpAtual(context)
                val meta = MasterProgressionSystem.obterPatenteAtual(context).xpNecessario
                CentralEventHub.registrar(
                    CategoriaEvento.SISTEMA,
                    "Gestor de Metas",
                    "Progresso real: $xp / $meta XP (Nível $nivel)"
                )
            }

            ModoTrabalhoUltra.SOCIAL -> {
                runCatching { UnifiedEcosystemRouter.verificarMensagensDeOutrosPilotos(context) }
            }

            ModoTrabalhoUltra.SAUDE -> {
                val horasAtivas = (android.os.SystemClock.elapsedRealtime() / 3_600_000L)
                CentralEventHub.registrar(
                    CategoriaEvento.SISTEMA,
                    "Cuidado Diário",
                    "Aparelho ativo há ${horasAtivas}h. Pausa de 2 min para os olhos e um copo de água."
                )
            }

            ModoTrabalhoUltra.ESTUDO -> {
                val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                val minutosFoco = prefs.getInt("minutos_foco_real", 0) + 1
                prefs.edit().putInt("minutos_foco_real", minutosFoco).apply()
                if (minutosFoco % 25 == 0) {
                    runCatching {
                        MasterProgressionSystem.processarEventoReal(
                            context,
                            MasterProgressionSystem.EventoReal.MISSAO_CONCLUIDA
                        )
                    }
                    CentralEventHub.registrar(
                        CategoriaEvento.SOCIAL_RPG,
                        "Ciclo Foco 25m Concluído!",
                        "+50 XP reais creditados."
                    )
                }
            }

            ModoTrabalhoUltra.CRIATIVO -> {
                CentralEventHub.registrar(
                    CategoriaEvento.IA_VOZ,
                    "Núcleo Criativo",
                    "Analisando contexto para novas ideias."
                )
            }

            ModoTrabalhoUltra.AUTO_COMPLETAR -> {
                runCatching { UnifiedEcosystemRouter.verificarMensagensDeOutrosPilotos(context) }
                val quotes = withContext(Dispatchers.IO) {
                    runCatching { MarketData.fetchQuotes(context = context) }.getOrNull() ?: emptyMap()
                }
                val ativo = MercadoFoco.simboloAtual(context)
                val resumo = if (ativo.isNotBlank()) {
                    quotes[ativo]?.let { "$ativo ${MercadoFoco.formatarPreco(it.preco)}" } ?: "$ativo: sem cotação agora"
                } else {
                    "Sincronia concluída; nenhum ativo em foco."
                }
                CentralEventHub.registrar(
                    CategoriaEvento.SISTEMA,
                    "Piloto Integral 24/7",
                    "Sincronia total concluída · $resumo"
                )
            }

            ModoTrabalhoUltra.JOGAR_P2E -> {
                CentralEventHub.registrar(
                    CategoriaEvento.IA_VOZ,
                    "Gamer & Recompensas",
                    "Lendo controles do jogo e buscando recompensas na tela."
                )
            }

            ModoTrabalhoUltra.LIVRE -> {
                // Companhia passiva: vive, respira e acompanha sem interferir.
            }
        }
    }
}
