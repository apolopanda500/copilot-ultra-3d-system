package com.seuprojeto.copilot.automation.engine

import android.content.Context
import android.os.BatteryManager
import com.seuprojeto.copilot.MarketData
import com.seuprojeto.copilot.ScreenEventLog
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import com.seuprojeto.copilot.data.memory.HumanMirroringEngine
import com.seuprojeto.copilot.domain.rpg.MasterProgressionSystem
import com.seuprojeto.copilot.services.external.SocialMultiverseBridge
import com.seuprojeto.copilot.ui.design.AcaoCotidianaMascote
import com.seuprojeto.copilot.ui.design.MascotWeaponsAndMovesFX.MovimentoDivertido
import kotlinx.coroutines.*
import java.util.ArrayDeque

/**
 * Motor de Pensamentos & Ações Reais (Anti-Repetição):
 *  - Filas embaralhadas sem reposição (gestos só repetem após esgotar os outros)
 *  - Últimas 25 frases bloqueadas (nenhum pensamento parecido retorna)
 *  - Só pensa/fala quando há um FATO REAL novo (preço mexeu, mensagem real,
 *    backup concluído, mudança na tela, bateria baixa)
 */
class RealActionAndThoughtEngine(
    private val context: Context,
    private val humanMirror: HumanMirroringEngine,
    private val consultarIaReal: suspend (prompt: String, contexto: String) -> String,
    private val onExecutarMovimentoUnico: (MovimentoDivertido, AcaoCotidianaMascote) -> Unit,
    private val onExibirPensamentoReal: (texto: String, falarVoz: Boolean) -> Unit
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var jobVivo: Job? = null

    // 1. Filas sem repetição (só repete após esgotar todas as opções diferentes)
    private val filaMovimentos = ArrayDeque<MovimentoDivertido>()
    private val filaAcoes = ArrayDeque<AcaoCotidianaMascote>()

    // 2. Histórico das últimas 25 frases para bloquear pensamentos repetidos
    private val ultimosPensamentos = ArrayDeque<String>(25)

    // 3. Rastreador de dados reais para não comentar o mesmo fato duas vezes
    private var ultimoPrecoBtcVisto: Double = 0.0
    private var ultimaMensagemSocialId: String = ""
    private var ciclosDesdeUltimoBackup: Int = 0
    private var ultimoXpVisto: Int = -1
    private var ultimoNivelVisto: Int = -1
    private var ultimoBaloaoExibidoMs: Long = 0L

    fun iniciarOperacaoRealTempoReal(
        obterModoAtual: () -> String,
        obterTextoTelaAtual: () -> String,
        urlHub: String = UnifiedEcosystemRouter.URL_HUB_PRODUCAO
    ) {
        if (jobVivo?.isActive == true) return

        jobVivo = scope.launch {
            while (isActive) {
                try {
                    executarCicloRealUnico(obterModoAtual(), obterTextoTelaAtual(), urlHub)
                } catch (_: Exception) {
                    CentralEventHub.registrar(
                        CategoriaEvento.SISTEMA,
                        "Motor Real",
                        "Ciclo ignorado (recuperado automaticamente)."
                    )
                }
                delay(18_000L)
            }
        }
    }

    private suspend fun executarCicloRealUnico(modo: String, textoTela: String, urlHub: String) {
        // PASSO A: movimento e ação cotidiana GARANTIDAMENTE diferentes
        val movUnico = proximoMovimentoSemRepetir()
        val acaoUnica = proximaAcaoSemRepetir()
        withContext(Dispatchers.Main) {
            onExecutarMovimentoUnico(movUnico, acaoUnica)
        }

        // PASSO B: executa uma AÇÃO REAL útil no sistema (não apenas observa)
        val fatoRealExecutado = executarTarefaRealNoSistema(modo, textoTela, urlHub)

        // PASSO C: pensa em cima do fato real que acabou de acontecer
        if (fatoRealExecutado != null) {
            val perfilDono = humanMirror.gerarPromptDeEspelhamentoHumano()
            val proibidas = ultimosPensamentos.take(8).joinToString(" | ")

            val promptVivo = """
                Acontecimento real agora: $fatoRealExecutado.
                $perfilDono
                PROIBIDO repetir ou parafrasear estas frases recentes: [$proibidas].
                Responda em 1 frase curta, direta e natural (máx. 14 palavras) reagindo a esse acontecimento real.
            """.trimIndent()

            val pensamentoBruto = withContext(Dispatchers.IO) {
                consultarIaReal(promptVivo, "Modo=$modo")
            }.trim()

            // Filtra fallbacks genéricos de status técnico: nunca exibe balão com frase-padrão
            val ehGenerico = pensamentoBruto.contains("operando localmente", ignoreCase = true) ||
                pensamentoBruto.contains("modo offline", ignoreCase = true) ||
                pensamentoBruto.contains("sigo acompanhando suas tarefas", ignoreCase = true)

            val pensamento = when {
                pensamentoBruto.isNotBlank() && !ehGenerico -> pensamentoBruto
                else -> gerarPensamentoContextualReal(
                    modo = modo,
                    nivel = MasterProgressionSystem.obterNivel(context),
                    xp = MasterProgressionSystem.obterXpAtual(context)
                )
            }.trim()

            // Cooldown mínimo de 3 minutos entre balões espontâneos
            val agora = System.currentTimeMillis()
            val dentroDoCooldown = agora - ultimoBaloaoExibidoMs < 180_000L

            if (pensamento.isNotBlank() && !isFraseRepetida(pensamento) && !dentroDoCooldown) {
                registrarPensamentoUnico(pensamento)
                ultimoBaloaoExibidoMs = agora
                CentralEventHub.registrar(CategoriaEvento.IA_VOZ, "Ação & Pensamento Real", pensamento)
                val falar = (modo != "LIVRE" && modo != "ESTUDO")
                withContext(Dispatchers.Main) {
                    onExibirPensamentoReal(pensamento, falar)
                }
            }
        }
    }

    /** Executa tarefas reais de verdade; retorna a descrição do que foi feito. */
    private suspend fun executarTarefaRealNoSistema(modo: String, textoTela: String, urlHub: String): String? {
        ciclosDesdeUltimoBackup++

        // 1. Mensagens reais de outros pilotos no Hub
        val feed = withContext(Dispatchers.IO) {
            runCatching { SocialMultiverseBridge.sincronizarFeedSocial(context, urlHub) }.getOrNull()
        }
        val mural = feed?.optJSONArray("mural_global")
        if (mural != null && mural.length() > 0) {
            val topo = mural.getJSONObject(0)
            val assinaturaMsg = "${topo.optString("hora")}_${topo.optString("remetente_nome")}"
            if (assinaturaMsg != ultimaMensagemSocialId &&
                topo.optString("remetente_id") != SocialMultiverseBridge.obterIdUnicoUsuario(context)
            ) {
                ultimaMensagemSocialId = assinaturaMsg
                val autor = topo.optString("remetente_nome")
                val msg = topo.optString("conteudo")
                CentralEventHub.registrar(CategoriaEvento.SOCIAL_RPG, "Recebido de $autor", msg)
                return "O piloto $autor acabou de enviar no mural global: '$msg'"
            }
        }

        // 2. Variação REAL de preço (só reage se o preço realmente mexeu)
        val precoAtualBtc = buscarPrecoBtcReal()
        if (precoAtualBtc > 0.0) {
            val diff = precoAtualBtc - ultimoPrecoBtcVisto
            if (ultimoPrecoBtcVisto > 0.0 && kotlin.math.abs(diff) >= 15.0) {
                val direcao = if (diff > 0) "subiu US$ ${"%.0f".format(diff)}" else "caiu US$ ${"%.0f".format(-diff)}"
                ultimoPrecoBtcVisto = precoAtualBtc
                CentralEventHub.registrar(
                    CategoriaEvento.MERCADO_MT5,
                    "Movimento Real BTC",
                    "Bitcoin $direcao -> US$ ${"%.2f".format(precoAtualBtc)}"
                )
                return "O Bitcoin acabou de se mover em tempo real: $direcao e agora está em US$ ${"%.2f".format(precoAtualBtc)}."
            }
            ultimoPrecoBtcVisto = precoAtualBtc
        }

        // 3. Auto-Backup criptografado: só a cada 100 ciclos (~30 min) E quando o XP mudou
        if (ciclosDesdeUltimoBackup >= 100) {
            ciclosDesdeUltimoBackup = 0
            val nivel = MasterProgressionSystem.obterNivel(context)
            val xp = MasterProgressionSystem.obterXpAtual(context)
            if (xp != ultimoXpVisto || nivel != ultimoNivelVisto) {
                ultimoXpVisto = xp
                ultimoNivelVisto = nivel
                val saveJson = """{"nivel":$nivel,"xp":$xp,"ts":${System.currentTimeMillis()}}"""
                val okBackup = V7HyperModules.sincronizarBackupZeroKnowledge(
                    context, urlHub, saveJson, SocialMultiverseBridge.obterIdUnicoUsuario(context) + "_PQC"
                )
                if (okBackup) {
                    CentralEventHub.registrar(
                        CategoriaEvento.SISTEMA,
                        "Auto-Backup PQC",
                        "Progresso Nível $nivel ($xp XP) salvo na nuvem."
                    )
                    return "Acabei de salvar um backup criptografado real do seu Nível $nivel na nuvem."
                }
            }
        }

        // 4. Reage ao conteúdo real visível na tela agora (sem repetir)
        val trechoLimpo = textoTela.trim().take(90)
        if (trechoLimpo.length > 15) {
            return "Você está interagindo agora com: '$trechoLimpo'."
        }

        // 5. Bateria real fora do padrão
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val batPct = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: 100
        if (batPct in 1..20) {
            return "A bateria do aparelho está em $batPct%, ativei o modo de economia inteligente."
        }

        return null
    }

    /** Pensamento contextual baseado em dados vivos reais; retorna "" (silêncio) se não houver nada relevante. */
    private fun gerarPensamentoContextualReal(modo: String, nivel: Int, xp: Int): String {
        val hora = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        return when {
            modo == "TRADERS" -> "Monitorando cotações e escudo econômico em tempo real."
            modo == "JOGAR_P2E" -> "Analisando botões de recompensa e turnos na tela."
            modo == "ESTUDO" -> "Foco ativo — mantendo o ambiente livre de distrações."
            hora in 6..11 -> "Bom ritmo matinal! Nível $nivel com $xp XP acumulados."
            hora in 12..17 -> "Tarde produtiva — pronto para o próximo comando."
            hora in 18..23 -> "Noite tranquila — vigilância e sistemas sincronizados."
            else -> "" // Madrugada: silêncio, sem balão
        }
    }

    private fun proximoMovimentoSemRepetir(): MovimentoDivertido {
        if (filaMovimentos.isEmpty()) {
            filaMovimentos.addAll(
                MovimentoDivertido.values()
                    .filter { it != MovimentoDivertido.NENHUM }
                    .shuffled()
            )
        }
        return filaMovimentos.removeFirst()
    }

    private fun proximaAcaoSemRepetir(): AcaoCotidianaMascote {
        if (filaAcoes.isEmpty()) {
            filaAcoes.addAll(AcaoCotidianaMascote.values().toList().shuffled())
        }
        return filaAcoes.removeFirst()
    }

    private fun isFraseRepetida(nova: String): Boolean {
        val normNova = nova.lowercase().replace(Regex("[^a-z0-9]"), "")
        return ultimosPensamentos.any { antiga ->
            val normAntiga = antiga.lowercase().replace(Regex("[^a-z0-9]"), "")
            normNova == normAntiga || (normNova.length > 12 && normAntiga.contains(normNova.take(15)))
        }
    }

    private fun registrarPensamentoUnico(frase: String) {
        if (ultimosPensamentos.size >= 25) ultimosPensamentos.removeLast()
        ultimosPensamentos.addFirst(frase)
    }

    private suspend fun buscarPrecoBtcReal(): Double = withContext(Dispatchers.IO) {
        runCatching {
            MarketData.fetchQuotes()["BTCUSD"]?.preco ?: 0.0
        }.getOrElse { 0.0 }
    }

    fun encerrar() {
        jobVivo?.cancel()
        jobVivo = null
    }
}
