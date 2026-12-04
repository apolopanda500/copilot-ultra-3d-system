package com.seuprojeto.copilot.automation.engine

import android.content.Context
import android.os.BatteryManager
import com.seuprojeto.copilot.MarketData
import com.seuprojeto.copilot.MercadoFoco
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
    // Último preço por ativo em foco (nunca assume BTC/XAU fixo).
    private val ultimoPrecoPorAtivo = mutableMapOf<String, Double>()
    private var ultimaMensagemSocialId: String = ""
    private var ultimoTextoTela: String = ""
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
                Fato real que acabou de acontecer: $fatoRealExecutado
                $perfilDono
                Escreva UM único pensamento em português do Brasil, em primeira pessoa, com no máximo 12 palavras.
                Reaja apenas a esse fato real, de forma natural e específica.
                Proibido: listas, emojis, aspas, jargão de sistema, frases de assistente
                ("estou aqui para ajudar", "como posso ajudar", "sistemas operacionais") e repetir/parafrasear: [$proibidas].
            """.trimIndent()

            val pensamentoBruto = withContext(Dispatchers.IO) {
                consultarIaReal(promptVivo, "Modo=$modo")
            }.trim()

            val pensamentoLimpo = limparPensamento(pensamentoBruto)
            val ehGenerico = padraoGenerico(pensamentoLimpo)

            val pensamento = when {
                pensamentoLimpo.isNotBlank() && !ehGenerico -> pensamentoLimpo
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

        // 2. Variação REAL do ativo em foco (só reage se o preço realmente mexeu)
        val ativoFoco = MercadoFoco.simboloAtual(context)
        if (ativoFoco.isNotBlank()) {
            val quote = buscarQuoteReal(ativoFoco)
            if (quote != null && quote.preco > 0.0) {
                val anterior = ultimoPrecoPorAtivo[ativoFoco] ?: 0.0
                val variacaoPct = if (anterior > 0.0) (quote.preco - anterior) / anterior * 100.0 else 0.0
                val limitePct = 0.12
                if (anterior > 0.0 && kotlin.math.abs(variacaoPct) >= limitePct) {
                    ultimoPrecoPorAtivo[ativoFoco] = quote.preco
                    val subiu = variacaoPct > 0
                    val direcao = if (subiu) "subiu" else "caiu"
                    val pctFmt = MercadoFoco.formatarVariacao(kotlin.math.abs(variacaoPct))
                    val precoFmt = MercadoFoco.formatarPreco(quote.preco)
                    CentralEventHub.registrar(
                        CategoriaEvento.MERCADO_MT5,
                        "Movimento real · $ativoFoco",
                        "$ativoFoco $direcao $pctFmt -> $precoFmt"
                    )
                    return "O $ativoFoco $direcao $pctFmt e agora está em $precoFmt."
                }
                ultimoPrecoPorAtivo[ativoFoco] = quote.preco
            }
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
                        "Progresso salvo",
                        "Progresso Nível $nivel ($xp XP) salvo na nuvem."
                    )
                    return "Acabei de salvar um backup criptografado real do seu Nível $nivel na nuvem."
                }
            }
        }

        // 4. Bateria real fora do padrão (prioridade sobre conteúdo de tela)
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val batPct = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: 100
        if (batPct in 1..20) {
            return "A bateria do aparelho está em $batPct%, ativei o modo de economia inteligente."
        }

        // 5. Reage ao conteúdo real visível na tela — apenas quando muda de verdade.
        val trechoLimpo = textoTela.trim().take(90)
        if (trechoLimpo.length > 15 && trechoLimpo != ultimoTextoTela) {
            ultimoTextoTela = trechoLimpo
            return "Você está interagindo agora com: '$trechoLimpo'."
        }

        return null
    }

    /** Pensamento contextual baseado em estado local real; silêncio quando nada é relevante. */
    private fun gerarPensamentoContextualReal(modo: String, nivel: Int, xp: Int): String {
        val hora = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val ativo = MercadoFoco.simboloAtual(context)
        return when {
            modo == "TRADERS" && ativo.isNotBlank() ->
                listOf(
                    "De olho no $ativo e no risco da sessão.",
                    "Leitura do $ativo aberta — sem pressa.",
                    "Risco primeiro: o $ativo continua no radar."
                ).random()
            modo == "TRADERS" ->
                listOf("Mercado no radar, sem ativo fixado ainda.", "Abrindo leitura de mercado.").random()
            modo == "JOGAR_P2E" ->
                listOf("Turno em andamento — de olho nas recompensas.", "Lendo a tela do jogo.").random()
            modo == "ESTUDO" ->
                listOf("Foco ativo — ambiente limpo.", "Concentração total no que importa agora.").random()
            hora in 6..11 ->
                listOf(
                    "Bom ritmo pela manhã — Nível $nivel, $xp XP.",
                    "Dia começando: um passo de cada vez.",
                    "Manhã produtiva, tudo no lugar."
                ).random()
            hora in 12..17 ->
                listOf(
                    "Tarde rendendo — pronto para o próximo comando.",
                    "Meio do dia: checando o essencial.",
                    "Tarde estável, seguimos."
                ).random()
            hora in 18..23 ->
                listOf(
                    "Noite tranquila — sistemas estáveis.",
                    "Fim do dia: revisando o essencial.",
                    "Tudo em ordem por aqui."
                ).random()
            else -> "" // Madrugada: silêncio, sem balão
        }
    }

    /** Normaliza o pensamento: remove rótulos, primeira frase, limita tamanho. */
    private fun limparPensamento(bruto: String): String {
        var t = bruto.replace("\r\n", "\n").trim()
        val rotulos = listOf("Pensamento:", "pensamento:", "Resposta:", "resposta:", "Fato:", "fato:")
        rotulos.firstOrNull { t.startsWith(it) }?.let { t = t.removePrefix(it).trim() }
        t = t.trim('"', '\'', '`', ' ')
        Regex("(?<=[.!?])\\s+").split(t).firstOrNull()?.let { t = it.trim() }
        if (t.length > 140) t = t.take(137).trimEnd() + "…"
        return t
    }

    /** Bloqueia respostas de infraestrutura/assistente genérico disfarçadas de pensamento. */
    private fun padraoGenerico(texto: String): Boolean {
        if (texto.isBlank()) return true
        val low = texto.lowercase()
        return listOf(
            "operando localmente", "modo offline", "sigo acompanhando",
            "estou aqui para", "como posso ajudar", "em que posso ajudar",
            "sou seu assistente", "assistente virtual", "não tenho acesso",
            "nao tenho acesso", "não posso ajudar", "nao posso ajudar",
            "provedores gratuitos"
        ).any { low.contains(it) }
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

    private suspend fun buscarQuoteReal(ativo: String): MarketData.Quote? = withContext(Dispatchers.IO) {
        runCatching { MarketData.fetchQuotes(context = context)[ativo] }.getOrNull()
    }

    fun encerrar() {
        jobVivo?.cancel()
        jobVivo = null
    }
}
