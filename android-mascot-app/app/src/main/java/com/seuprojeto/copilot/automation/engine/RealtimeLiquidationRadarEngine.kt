package com.seuprojeto.copilot.automation.engine

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.seuprojeto.copilot.data.memory.SafeReadingGuard
import com.seuprojeto.copilot.ui.design.AppGlobalThemeEngine
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.LinkedList
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class EventoLiquidacao(
    val simbolo: String,
    val lado: String,
    val isLongLiq: Boolean,
    val preco: Double,
    val quantidade: Double,
    val valorUsd: Double,
    val horaMs: String
)

/**
 * Radar de liquidações de Futuros (Binance USDⓈ-M) em tempo real.
 *
 * Fonte pública, sem API Key:
 *  - Global: wss://fstream.binance.com/ws/!forceOrder@arr
 *  - Ativo:  wss://fstream.binance.com/ws/btcusdt@forceOrder
 *
 * Regra da Binance: SELL = long liquidado (queda forçada) | BUY = short liquidado (short squeeze).
 */
object RealtimeLiquidationRadarEngine {

    private const val BASE_WS = "wss://fstream.binance.com/ws/"
    private const val MAX_HISTORICO = 40

    private val client = OkHttpClient.Builder()
        .pingInterval(15, TimeUnit.SECONDS)
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()

    private val mainHandler = Handler(Looper.getMainLooper())
    private val historicoSessao = LinkedList<EventoLiquidacao>()

    @Volatile private var wsLiquidacao: WebSocket? = null
    @Volatile private var radarAtivo = false
    @Volatile private var reconectarAgendado = false
    @Volatile private var tentativasReconexao = 0
    private var reconexaoRunnable: Runnable? = null
    private const val MAX_RECONEXOES = 5

    @Volatile var totalLongLiquidadoUsd: Double = 0.0
        private set
    @Volatile var totalShortLiquidadoUsd: Double = 0.0
        private set
    @Volatile var statusRadarTexto: String = "Desconectado"
        private set
    @Volatile var ultimaAtualizacaoMs: Long = 0L
        private set

    var exibirMarcasNoGrafico: Boolean = true

    private var ultimoFiltro: String = "ALL"
    private var ultimoCallback: ((EventoLiquidacao) -> Unit)? = null
    private var ultimoStatusCallback: ((String) -> Unit)? = null
    @Volatile private var ultimoEventoFiltroMs: Long = 0L

    private fun atualizarStatus(status: String) {
        statusRadarTexto = status
        val cb = ultimoStatusCallback
        mainHandler.post { cb?.invoke(status) }
    }

    /**
     * Texto de status pronto para exibição, derivado do estado interno.
     * Garante que o card do radar nunca fique preso em texto genérico ("Aguardando")
     * quando o estado real é outro (conectando, reconectando, sem internet, pausado).
     */
    fun statusResumo(): String = when {
        statusRadarTexto.contains("AO VIVO", ignoreCase = true) -> "🟢 AO VIVO · Binance Futures · forceOrder"
        statusRadarTexto.contains("Conectando", ignoreCase = true) -> "🟡 Conectando ao stream Binance Futures..."
        statusRadarTexto.contains("Reconectando", ignoreCase = true) -> "🟡 Reconectando ao stream Binance Futures..."
        statusRadarTexto.contains("Sem internet", ignoreCase = true) -> "🔴 Sem internet — toque para reconectar"
        statusRadarTexto.contains("Falha", ignoreCase = true) -> "🔴 Falha na conexão — reconectando..."
        statusRadarTexto.contains("Radar pausado", ignoreCase = true) -> "⚪ Radar pausado"
        statusRadarTexto.isBlank() -> "⚪ Radar pausado"
        else -> "⚪ Radar pausado"
    }

    private val paintLiqLinha = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.4f
        pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
    }
    private val paintLiqTexto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 20f
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }

    private val fmtHora = SimpleDateFormat("HH:mm:ss.SSS", Locale("pt", "BR")).apply {
        timeZone = TimeZone.getTimeZone("America/Sao_Paulo")
    }

    private fun formatarHoraMs(ms: Long): String = synchronized(fmtHora) { fmtHora.format(Date(ms)) }

    /** Inicia (ou reinicia) o stream de liquidações. */
    fun iniciarRadarLiquidacoes(
        context: Context,
        filtroSimbolo: String = "ALL",
        onAtualizarUi: (EventoLiquidacao) -> Unit
    ) {
        pararRadar(silencioso = true)
        tentativasReconexao = 0
        ultimoFiltro = filtroSimbolo
        ultimoCallback = onAtualizarUi
        if (!runCatching { OfflineResilienceAndLocalEngine.temInternetAtiva(context) }.getOrDefault(true)) {
            atualizarStatus("🔴 Sem internet — toque para reconectar")
            return
        }
        conectarSomenteStream(filtroSimbolo, onAtualizarUi)
    }

    /** Retoma o último stream usado (após voltar do background). */
    fun retomarRadar(context: Context) {
        val cb = ultimoCallback ?: return
        if (radarAtivo) return
        iniciarRadarLiquidacoes(context, ultimoFiltro, cb)
    }

    private fun agendarReconexao() {
        if (!radarAtivo || reconectarAgendado) return
        if (tentativasReconexao >= MAX_RECONEXOES) {
            radarAtivo = false
            reconectarAgendado = false
            atualizarStatus("🔴 Falha na conexão — reconecte manualmente")
            return
        }
        reconectarAgendado = true
        tentativasReconexao++
        atualizarStatus("🟡 Reconectando ao stream Binance Futures...")
        val espera = (600L * tentativasReconexao).coerceAtMost(8_000L)
        val r = Runnable {
            reconexaoRunnable = null
            val filtro = ultimoFiltro
            val cb = ultimoCallback
            reconectarAgendado = false
            if (radarAtivo && cb != null) {
                val antigo = wsLiquidacao
                wsLiquidacao = null
                runCatching { antigo?.cancel() }
                conectarSomenteStream(filtro, cb)
            }
        }
        reconexaoRunnable = r
        mainHandler.postDelayed(r, espera)
    }

    private fun conectarSomenteStream(filtroSimbolo: String, onAtualizarUi: (EventoLiquidacao) -> Unit) {
        val filtro = filtroSimbolo.uppercase(Locale.US).trim()
        val base = filtro.replace("-", "").replace("/", "")
            .removeSuffix("USDT").removeSuffix("USD")
        // Sempre no stream global: garante liquidações reais imediatas mesmo quando o
        // par selecionado (ex.: BTCUSD/XAUUSD) está sem liquidações há minutos.
        val url = if (base.isBlank() || base == "ALL") {
            BASE_WS + "!forceOrder@arr"
        } else {
            "wss://fstream.binance.com/stream?streams=!forceOrder@arr/${base.lowercase(Locale.US)}usdt@forceOrder"
        }
        radarAtivo = true
        ultimoFiltro = filtroSimbolo
        ultimoCallback = onAtualizarUi
        atualizarStatus("🟡 Conectando ao stream Binance Futures...")
        val req = Request.Builder().url(url).build()
        val listener = object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                if (webSocket != wsLiquidacao) return
                reconectarAgendado = false
                tentativasReconexao = 0
                atualizarStatus("🟢 AO VIVO · Binance Futures (forceOrder)")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                if (webSocket != wsLiquidacao) return
                val trimmed = text.trimStart()
                val payload = when {
                    trimmed.startsWith("[") -> SafeReadingGuard.parseJsonArraySeguro(trimmed)?.optJSONObject(0)
                    else -> {
                        val root = SafeReadingGuard.parseJsonSeguro(trimmed) ?: return
                        // Envelope combinado: {"stream":"!forceOrder@arr","data":{"e":"forceOrder",...}}
                        root.optJSONObject("data") ?: root
                    }
                } ?: return
                processarEvento(payload)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (webSocket != wsLiquidacao) return
                atualizarStatus("🔴 Falha na conexão (${t.message ?: "rede"}) — reconectando...")
                agendarReconexao()
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (webSocket != wsLiquidacao) return
                if (radarAtivo && code != 1000) {
                    atualizarStatus("🟡 Conexão fechada ($code) — reconectando...")
                    agendarReconexao()
                } else if (!radarAtivo) {
                    atualizarStatus("⚪ Radar pausado")
                }
            }
        }
        wsLiquidacao = client.newWebSocket(req, listener)
    }

    private fun processarEvento(root: JSONObject) {
        val o = root.optJSONObject("o") ?: return
        val simbRaw = o.optString("s", "")
        if (simbRaw.isEmpty()) return

        val filtroLimpo = ultimoFiltro.replace("-", "").replace("/", "").uppercase(Locale.US)
            .replace("USD", "USDT")
        val baseFiltro = filtroLimpo.removeSuffix("USDT")
        val correspondeFiltro = baseFiltro.isEmpty() || baseFiltro == "ALL" ||
            simbRaw.contains(baseFiltro, true)
        if (correspondeFiltro) {
            ultimoEventoFiltroMs = System.currentTimeMillis()
        } else {
            // Par selecionado sem liquidação recente: mostra liquidações reais globais
            // (com o par real no rótulo) para o radar nunca ficar preso em "aguardando".
            val semEventoDoFiltro = System.currentTimeMillis() - ultimoEventoFiltroMs > 8_000L
            if (!semEventoDoFiltro) return
        }

        val side = o.optString("S", "SELL") // SELL = long liquidado | BUY = short liquidado
        val preco = o.optString("ap", o.optString("p", "0")).toDoubleOrNull() ?: 0.0
        val qty = o.optString("q", "0").toDoubleOrNull() ?: 0.0
        val usd = preco * qty
        if (usd < 150.0) return

        val isLong = side.equals("SELL", true)
        if (isLong) totalLongLiquidadoUsd += usd else totalShortLiquidadoUsd += usd

        val base = simbRaw.uppercase(Locale.US).removeSuffix("USDT")
        val ev = EventoLiquidacao(
            simbolo = "$base/USDT",
            lado = if (isLong) "LONG LIQ" else "SHORT LIQ",
            isLongLiq = isLong,
            preco = preco,
            quantidade = qty,
            valorUsd = usd,
            horaMs = formatarHoraMs(root.optLong("E", System.currentTimeMillis()))
        )

        synchronized(historicoSessao) {
            if (historicoSessao.size >= MAX_HISTORICO) historicoSessao.removeLast()
            historicoSessao.addFirst(ev)
        }

        ultimaAtualizacaoMs = System.currentTimeMillis()
        val cb = ultimoCallback
        val st = ultimoStatusCallback
        val status = "🟢 AO VIVO · Binance Futures · " + ev.horaMs
        mainHandler.post {
            cb?.invoke(ev)
            st?.invoke(status)
        }
    }

    /** Encerra o radar. */
    fun pararRadar(silencioso: Boolean = false) {
        radarAtivo = false
        reconectarAgendado = false
        tentativasReconexao = 0
        reconexaoRunnable?.let { mainHandler.removeCallbacks(it) }
        reconexaoRunnable = null
        val antigo = wsLiquidacao
        wsLiquidacao = null
        try { antigo?.close(1000, "Radar pausado") } catch (_: Exception) {}
        try { antigo?.cancel() } catch (_: Exception) {}
        if (!silencioso) atualizarStatus("⚪ Radar pausado")
    }

    fun obterUltimasLiquidacoes(): List<EventoLiquidacao> =
        synchronized(historicoSessao) { historicoSessao.toList() }

    /**
     * Desenha os níveis recentes de liquidação do ativo focado diretamente sobre o gráfico de candles.
     */
    fun desenharMarcasLiquidacaoNoGrafico(
        canvas: Canvas,
        simboloGrafico: String,
        minPreco: Double,
        maxPreco: Double,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float
    ) {
        if (!exibirMarcasNoGrafico || maxPreco <= minPreco || bottom <= top) return
        val baseAtivo = simboloGrafico.replace("-", "").replace("/", "").uppercase(Locale.US)
            .removeSuffix("USDT").removeSuffix("USD")
        if (baseAtivo.isEmpty()) return

        val recentesDoAtivo = obterUltimasLiquidacoes()
            .filter { it.simbolo.startsWith(baseAtivo, true) && it.preco in minPreco..maxPreco }
            .take(4)
        if (recentesDoAtivo.isEmpty()) return

        val chartH = bottom - top
        for (ev in recentesDoAtivo) {
            val y = bottom - (((ev.preco - minPreco) / (maxPreco - minPreco)).toFloat() * chartH)
            val cor = if (ev.isLongLiq) Color.parseColor("#EF4444") else Color.parseColor("#10B981")

            paintLiqLinha.color = Color.argb(185, Color.red(cor), Color.green(cor), Color.blue(cor))
            canvas.drawLine(left, y, right, y, paintLiqLinha)

            paintLiqTexto.color = cor
            val tag = "${ev.lado} $${formatarK(ev.valorUsd)}"
            canvas.drawText(tag, left + 10f, (y - 5f).coerceAtLeast(top + 20f), paintLiqTexto)
        }
    }

    fun criarCardRadarLiquidacoesAoVivo(context: Context): LinearLayout {
        val tema = AppGlobalThemeEngine.obterTemaAtual(context)
        val density = context.resources.displayMetrics.density
        fun dp(v: Int) = (v * density).toInt()

        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = GradientDrawable().apply {
                cornerRadius = dp(12).toFloat()
                setColor(tema.bgCard())
                setStroke(1, tema.borderCard())
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(8), 0, dp(8)) }
        }

        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(6))
        }
        header.addView(TextView(context).apply {
            text = "RADAR DE LIQUIDAÇÕES AO VIVO (TEMPO REAL)"
            textSize = 11f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(tema.accent())
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })

        var modoFiltro = "ALL"
        val btnFiltro = TextView(context).apply {
            text = "Global (Todos)"
            textSize = 9.5f
            AppGlobalThemeEngine.estilizarBotaoPadrao(context, this, AppGlobalThemeEngine.EstiloBotaoApp.PRIMARIO)
        }
        header.addView(btnFiltro)
        card.addView(header)

        val txtStatus = TextView(context).apply {
            text = statusResumo()
            textSize = 9.5f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(tema.textSecondary())
            setPadding(0, 0, 0, dp(2))
        }
        card.addView(txtStatus)

        val txtResumo = TextView(context).apply {
            text = "Aguardando dados reais de liquidação..."
            textSize = 10f
            typeface = Typeface.MONOSPACE
            setTextColor(tema.textSecondary())
            setPadding(0, 0, 0, dp(6))
        }
        card.addView(txtResumo)

        val barraPressao = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(8)
            ).apply { setMargins(0, 0, 0, dp(8)) }
        }
        val barraLong = View(context).apply {
            setBackgroundColor(if (tema.isLight) Color.parseColor("#B91C1C") else Color.parseColor("#EF4444"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 0.5f)
        }
        val barraShort = View(context).apply {
            setBackgroundColor(if (tema.isLight) Color.parseColor("#047857") else Color.parseColor("#10B981"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 0.5f)
        }
        barraPressao.addView(barraLong)
        barraPressao.addView(barraShort)
        card.addView(barraPressao)

        val feedContainer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }
        AppGlobalThemeEngine.vincularAutoTemaEmContainerDinamico(context, feedContainer)
        card.addView(feedContainer)

        fun renderizarFeed() {
            if (!card.isAttachedToWindow) return
            val tAtual = AppGlobalThemeEngine.obterTemaAtual(context)
            val totalLong = totalLongLiquidadoUsd
            val totalShort = totalShortLiquidadoUsd
            val total = (totalLong + totalShort).coerceAtLeast(1.0)
            val pctLong = if (totalLong + totalShort > 0.0) ((totalLong / (totalLong + totalShort)) * 100.0).toFloat().coerceIn(5f, 95f) else 50f
            val pctShort = 100f - pctLong

            (barraLong.layoutParams as LinearLayout.LayoutParams).weight = pctLong
            (barraShort.layoutParams as LinearLayout.LayoutParams).weight = pctShort
            barraLong.requestLayout()
            barraShort.requestLayout()
            val stResumo = statusResumo()
            txtStatus.text = stResumo
            txtStatus.setTextColor(if (stResumo.startsWith("🟢") || stResumo.startsWith("🟡")) tAtual.accent() else tAtual.textSecondary())
            val totalFmt = formatarK(totalLong + totalShort)
            txtResumo.text = when {
                stResumo.contains("AO VIVO", ignoreCase = true) ->
                    if (totalLong + totalShort > 0.0) {
                        "Sessão: $totalFmt  |  Longs: $${formatarK(totalLong)} (${pctLong.toInt()}%)  |  Shorts: $${formatarK(totalShort)} (${pctShort.toInt()}%)"
                    } else {
                        "AO VIVO · Aguardando primeira liquidação do mercado..."
                    }
                stResumo.contains("Conectando", ignoreCase = true) || stResumo.contains("Reconectando", ignoreCase = true) ||
                    stResumo.contains("Falha", ignoreCase = true) || stResumo.contains("Sem internet", ignoreCase = true) -> stResumo
                else -> "Radar ${if (stResumo.isBlank()) "pausado" else stResumo} — toque para iniciar"
            }
            txtResumo.setTextColor(tAtual.textSecondary())
            feedContainer.removeAllViews()
            for (ev in obterUltimasLiquidacoes().take(6)) {
                val corBadge = if (ev.isLongLiq)
                    (if (tAtual.isLight) Color.parseColor("#B91C1C") else Color.parseColor("#EF4444"))
                else (if (tAtual.isLight) Color.parseColor("#047857") else Color.parseColor("#10B981"))
                val row = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(8), dp(5), dp(8), dp(5))
                    background = GradientDrawable().apply {
                        cornerRadius = dp(6).toFloat()
                        setColor(tAtual.bgInput())
                        setStroke(1, tAtual.borderCard())
                    }
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { setMargins(0, 0, 0, dp(4)) }
                }
                row.addView(TextView(context).apply {
                    text = ev.lado
                    textSize = 9f
                    typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                    setTextColor(Color.WHITE)
                    setPadding(dp(6), dp(2), dp(6), dp(2))
                    background = GradientDrawable().apply {
                        cornerRadius = dp(4).toFloat()
                        setColor(corBadge)
                    }
                })
                row.addView(TextView(context).apply {
                    text = "  ${ev.simbolo} · $${formatarK(ev.valorUsd)} @ ${if (ev.preco >= 100) String.format(Locale.US, "%.2f", ev.preco) else String.format(Locale.US, "%.4f", ev.preco)}"
                    textSize = 10f
                    typeface = Typeface.MONOSPACE
                    setTextColor(tAtual.textPrimary())
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                })
                row.addView(TextView(context).apply {
                    text = ev.horaMs
                    textSize = 9f
                    typeface = Typeface.MONOSPACE
                    setTextColor(tAtual.textSecondary())
                })
                feedContainer.addView(row)
            }
            if (feedContainer.childCount == 0) {
                feedContainer.addView(TextView(context).apply {
                    text = when {
                        statusRadarTexto.contains("AO VIVO", true) -> "Aguardando liquidações reais do mercado..."
                        statusRadarTexto.contains("Conectando", true) || statusRadarTexto.contains("Reconectando", true) ||
                            statusRadarTexto.contains("Falha", true) || statusRadarTexto.contains("Sem internet", true) -> statusRadarTexto
                        else -> "Aguardando liquidações do mercado — toque para iniciar o radar"
                    }
                    textSize = 9.5f
                    typeface = Typeface.MONOSPACE
                    setTextColor(tAtual.textSecondary())
                    setPadding(dp(2), dp(4), dp(2), dp(4))
                })
            }
        }

        val uiCb: (EventoLiquidacao) -> Unit = { renderizarFeed() }
        val statusCb: (String) -> Unit = { renderizarFeed() }
        val appCtx = context.applicationContext

        txtStatus.setOnClickListener {
            iniciarRadarLiquidacoes(appCtx, modoFiltro, uiCb)
        }
        btnFiltro.setOnClickListener {
            modoFiltro = when (modoFiltro) {
                "ALL" -> "BTC"
                "BTC" -> "ETH"
                "ETH" -> "SOL"
                else -> "ALL"
            }
            btnFiltro.text = when (modoFiltro) {
                "ALL" -> "Global (Todos)"
                "BTC" -> "Filtro: BTC"
                "ETH" -> "Filtro: ETH"
                else -> "Filtro: SOL"
            }
            iniciarRadarLiquidacoes(appCtx, modoFiltro, uiCb)
        }

        card.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) {
                ultimoStatusCallback = statusCb
                ultimoCallback = uiCb
                renderizarFeed()
                if (!radarAtivo) iniciarRadarLiquidacoes(appCtx, modoFiltro, uiCb)
            }

            override fun onViewDetachedFromWindow(v: View) {
                if (ultimoCallback === uiCb) ultimoCallback = null
                if (ultimoStatusCallback === statusCb) ultimoStatusCallback = null
            }
        })
        return card
    }

    private fun formatarK(valor: Double): String = when {
        valor >= 1_000_000.0 -> String.format(Locale.US, "%.2fM", valor / 1_000_000.0)
        valor >= 1_000.0 -> String.format(Locale.US, "%.1fK", valor / 1_000.0)
        else -> String.format(Locale.US, "%.0f", valor)
    }
}
