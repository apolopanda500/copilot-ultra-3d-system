package com.seuprojeto.copilot.automation.engine

import android.content.Context
import com.seuprojeto.copilot.ClimaTempo
import com.seuprojeto.copilot.MarketData
import com.seuprojeto.copilot.MercadoFoco
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import com.seuprojeto.copilot.services.external.SocialMultiverseBridge
import com.seuprojeto.copilot.ui.design.AcaoCotidianaMascote
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.TimeZone

enum class EstadoVitalMascote(val label: String) {
    ACORDANDO("Acordando & Alongando"),
    ATIVO_TRABALHO("Foco & Ajuda ao Dono"),
    VIDA_INDIVIDUAL("Treinando / Lendo Sozinho"),
    VIDA_SOCIAL("Interagindo com Pilotos"),
    DESCANSANDO("Pausa & Descanso"),
    DORMINDO("Dormindo (Modo Economia)")
}

/**
 * Motor de Ciclo Vital 24h do mascote (horario de Brasilia):
 * acorda, ajuda o dono, alterna vida individual/social, descanca, dorme.
 * Auto-Revive embutido: qualquer erro no ciclo e absorvido e o ciclo continua.
 * Clima (Open-Meteo) e cotacoes (MarketData/Binance/Yahoo) 100% gratis, sem chave.
 */
class LivingCompanionCycle(
    private val context: Context,
    private val onAtualizarVisualAncorado: (EstadoVitalMascote, AcaoCotidianaMascote) -> Unit,
    private val onNotificarDono: (mensagem: String, falarVoz: Boolean) -> Unit
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var jobCiclo: kotlinx.coroutines.Job? = null

    @Volatile
    var estadoVitalAtual: EstadoVitalMascote = EstadoVitalMascote.ATIVO_TRABALHO
        private set

    @Volatile
    var acaoAncoradaAtual: AcaoCotidianaMascote = AcaoCotidianaMascote.LENDO_DADOS
        private set

    private val dicasDoDia = listOf(
        "Respire fundo por 4 segundos e solte por 6. Postura primeiro, execucao depois.",
        "Beba um copo de agua agora. O cerebro opera melhor hidratado.",
        "Revise sua meta de hoje: um passo de cada vez vence pressa.",
        "Descanse a vista por 20 segundos olhando para algo distante.",
        "Se uma posicao estiver incomoda, o mercado nao vai te avisar. Voce desliga voce.",
        "Uma coisa de cada vez: feche tudo que nao e a tarefa principal."
    )
    private var indiceDica = 0

    fun iniciarCicloVital24h(
        latClima: Double = -22.90, // Rio de Janeiro (ajustavel)
        lonClima: Double = -43.56,
        urlHub: String = UnifiedEcosystemRouter.URL_HUB_PRODUCAO
    ) {
        if (jobCiclo?.isActive == true) return

        jobCiclo = scope.launch {
            while (isActive) {
                try {
                    executarPassoDeVida(latClima, lonClima, urlHub)
                } catch (_: Exception) {
                    // Auto-Revive: se qualquer excecao ocorrer, o ciclo se recupera sozinho
                    CentralEventHub.registrar(
                        CategoriaEvento.SISTEMA,
                        "Auto-Revive ativado",
                        "Ciclo vital restaurado apos falha."
                    )
                }
                kotlinx.coroutines.delay(45_000L) // avalia o ritmo a cada 45s
            }
        }
    }

    private suspend fun executarPassoDeVida(lat: Double, lon: Double, urlHub: String) {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("America/Sao_Paulo"))
        val hora = cal.get(Calendar.HOUR_OF_DAY)
        val minuto = cal.get(Calendar.MINUTE)

        // 1. RELOGIO BIOLOGICO REAL (Acordar, Trabalhar, Descansar, Dormir)
        val novoEstado = when (hora) {
            in 0..5 -> EstadoVitalMascote.DORMINDO
            6 -> EstadoVitalMascote.ACORDANDO
            12, 13, 18, 19 -> EstadoVitalMascote.DESCANSANDO // almoço e jantar como humanos
            else -> when ((minuto / 10) % 3) {
                0 -> EstadoVitalMascote.ATIVO_TRABALHO
                1 -> EstadoVitalMascote.VIDA_INDIVIDUAL
                else -> EstadoVitalMascote.VIDA_SOCIAL
            }
        }

        val novaAcao = when (novoEstado) {
            EstadoVitalMascote.DORMINDO -> AcaoCotidianaMascote.BOCEJANDO_SONO
            EstadoVitalMascote.ACORDANDO -> AcaoCotidianaMascote.ACENANDO_DONO
            EstadoVitalMascote.DESCANSANDO -> AcaoCotidianaMascote.TOMANDO_CAFE
            EstadoVitalMascote.VIDA_INDIVIDUAL -> listOf(
                AcaoCotidianaMascote.TREINANDO_GOLPES,
                AcaoCotidianaMascote.MEDITANDO_FLUTUANDO,
                AcaoCotidianaMascote.PENSANDO_PROFUNDO
            ).random()
            EstadoVitalMascote.VIDA_SOCIAL -> AcaoCotidianaMascote.ESCANEANDO_AMBIENTE
            EstadoVitalMascote.ATIVO_TRABALHO -> AcaoCotidianaMascote.LENDO_DADOS
        }

        val mudouEstado = novoEstado != estadoVitalAtual
        estadoVitalAtual = novoEstado
        acaoAncoradaAtual = novaAcao
        withContext(Dispatchers.Main) {
            onAtualizarVisualAncorado(estadoVitalAtual, acaoAncoradaAtual)
        }

        if (mudouEstado && novoEstado != EstadoVitalMascote.DORMINDO) {
            CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Ritmo Vital", novoEstado.label)
        }

        // 2. UTILIDADES PRATICAS NO DIA A DIA (nos horarios certos)
        when {
            novoEstado == EstadoVitalMascote.ACORDANDO && minuto < 2 -> {
                val clima = consultarClima(lat, lon)
                onNotificarDono("Bom dia! $clima. Estou acordado e pronto para organizar seu dia.", true)
                CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Briefing Matinal", clima)
            }

            novoEstado == EstadoVitalMascote.ATIVO_TRABALHO && minuto % 20 == 0 -> {
                val clima = consultarClima(lat, lon)
                val ativo = consultarAtivoFoco()
                val dica = dicasDoDia[indiceDica % dicasDoDia.size].also { indiceDica++ }
                CentralEventHub.registrar(
                    CategoriaEvento.IA_VOZ,
                    "Assistencia Diaria",
                    listOf(clima, ativo).filter { it.isNotBlank() }.joinToString(" | ")
                )
                onNotificarDono("Lembrete: $dica", false)
            }

            novoEstado == EstadoVitalMascote.VIDA_SOCIAL -> {
                val feed = withContext(Dispatchers.IO) {
                    runCatching { SocialMultiverseBridge.sincronizarFeedSocial(context, urlHub) }.getOrNull()
                }
                val qtdOnline = feed?.optJSONArray("usuarios_online")?.length() ?: 0
                if (qtdOnline > 1) {
                    CentralEventHub.registrar(
                        CategoriaEvento.SOCIAL_RPG,
                        "Vida Social",
                        "$qtdOnline pilotos ativos no Hub agora."
                    )
                }
            }
        }
    }

    private suspend fun consultarClima(lat: Double, lon: Double): String = withContext(Dispatchers.IO) {
        runCatching {
            ClimaTempo.buscar(lat, lon)?.let { r ->
                "Clima local: ${"%.1f".format(r.tempC)}C, ${r.descricao}, max ${"%.0f".format(r.maxC)}C / min ${"%.0f".format(r.minC)}C, chuva ${r.chuvaProb}%"
            } ?: "Clima indisponivel agora"
        }.getOrElse { "Clima em cache local" }
    }

    private suspend fun consultarAtivoFoco(): String = withContext(Dispatchers.IO) {
        val ativo = MercadoFoco.simboloAtual(context)
        if (ativo.isBlank()) return@withContext ""
        runCatching {
            MarketData.fetchQuotes(context = context)[ativo]?.let { q ->
                "$ativo ${MercadoFoco.formatarPreco(q.preco)} (${MercadoFoco.formatarVariacao(q.variacaoPct)})"
            } ?: "$ativo: sem cotação agora"
        }.getOrElse { "$ativo: cache local" }
    }

    fun encerrar() {
        jobCiclo?.cancel()
        jobCiclo = null
    }
}
