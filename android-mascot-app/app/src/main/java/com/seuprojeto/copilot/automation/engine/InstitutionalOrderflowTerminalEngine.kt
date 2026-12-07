package com.seuprojeto.copilot.automation.engine

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import com.seuprojeto.copilot.data.memory.SafeReadingGuard
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.LinkedList
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class NivelDom(val preco: Double, val qtdBid: Double, val qtdAsk: Double, val imbalancePct: Int)
data class ClusterHeatmap(val preco: Double, val valorUsd: Double, val isShortLiq: Boolean)
data class TradeExecutado(val preco: Double, val valorUsd: Double, val isCompra: Boolean, val hora: String)

object InstitutionalOrderflowTerminalEngine {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .pingInterval(15, TimeUnit.SECONDS)
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.MILLISECONDS)
            .build()
    }

    private val main = Handler(Looper.getMainLooper())
    private val fmtHora = SimpleDateFormat("HH:mm:ss", Locale("pt", "BR")).apply {
        timeZone = TimeZone.getTimeZone("America/Sao_Paulo")
    }

    @Volatile private var simboloAtivo = ""
    @Volatile private var wsOrderflow: WebSocket? = null
    @Volatile private var onAtualizarPainel: (() -> Unit)? = null

    private val niveisDom = LinkedList<NivelDom>()
    private val tradesRecentes = LinkedList<TradeExecutado>()
    private val clustersHeatmap = LinkedList<ClusterHeatmap>()

    @Volatile var totalBidsDom: Double = 0.0
        private set
    @Volatile var totalAsksDom: Double = 0.0
        private set

    private val paintHeatBar = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val paintHeatTagBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val paintHeatTagTxt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textSize = 20f
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }
    private val paintSinalBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val paintSinalTxt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 18f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
    }
    private val paintHighLowLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.6f
        pathEffect = DashPathEffect(floatArrayOf(6f, 6f), 0f)
    }
    private val rectTmp = RectF()

    fun iniciarStreamOrderflow(context: Context, simboloRaw: String, onUpdate: () -> Unit) {
        val base = simboloRaw.uppercase(Locale.US).replace("-", "").replace("/", "")
            .removeSuffix("USDT").removeSuffix("USD").trim()
        if (base.isEmpty()) return
        onAtualizarPainel = onUpdate
        if (base == simboloAtivo && wsOrderflow != null) return

        pararStreamOrderflow()
        simboloAtivo = base
        val par = base.lowercase(Locale.US) + "usdt"
        val url = "wss://fstream.binance.com/stream?streams=${par}@depth20@100ms/${par}@aggTrade"

        val req = Request.Builder().url(url).build()
        wsOrderflow = client.newWebSocket(req, object : WebSocketListener() {
            override fun onMessage(webSocket: WebSocket, text: String) {
                if (webSocket !== wsOrderflow) return
                val root = SafeReadingGuard.parseJsonSeguro(text) ?: return
                val stream = root.optString("stream", "")
                val data = root.optJSONObject("data") ?: return

                if (stream.endsWith("@depth20@100ms")) {
                    processarDepth(data)
                } else if (stream.endsWith("@aggTrade")) {
                    processarTrade(data)
                }
            }
        })

        RealtimeLiquidationRadarEngine.iniciarRadarLiquidacoes(context.applicationContext, base) {
            atualizarClustersHeatmap()
            main.post { runCatching { onAtualizarPainel?.invoke() } }
        }
    }

    private fun processarDepth(data: JSONObject) {
        val bids = data.optJSONArray("bids") ?: return
        val asks = data.optJSONArray("asks") ?: return

        val lista = mutableListOf<NivelDom>()
        var sumBid = 0.0
        var sumAsk = 0.0
        val n = minOf(12, maxOf(bids.length(), asks.length()))

        for (i in 0 until n) {
            val askArr = asks.optJSONArray(n - 1 - i)
            val bidArr = bids.optJSONArray(i)
            val askP = askArr?.optString(0)?.toDoubleOrNull() ?: 0.0
            val askQ = askArr?.optString(1)?.toDoubleOrNull() ?: 0.0
            val bidP = bidArr?.optString(0)?.toDoubleOrNull() ?: 0.0
            val bidQ = bidArr?.optString(1)?.toDoubleOrNull() ?: 0.0
            sumAsk += askQ
            sumBid += bidQ
            val tot = (bidQ + askQ).coerceAtLeast(0.0001)
            val imb = ((bidQ / tot) * 100.0).toInt()
            if (askP > 0.0) lista.add(NivelDom(askP, 0.0, askQ, imb))
            if (bidP > 0.0) lista.add(NivelDom(bidP, bidQ, 0.0, imb))
        }

        totalBidsDom = sumBid
        totalAsksDom = sumAsk
        synchronized(niveisDom) {
            niveisDom.clear()
            niveisDom.addAll(lista.sortedByDescending { it.preco }.take(18))
        }
        atualizarClustersHeatmap()
        main.post { runCatching { onAtualizarPainel?.invoke() } }
    }

    private fun processarTrade(data: JSONObject) {
        val preco = data.optString("p", "0").toDoubleOrNull() ?: return
        val qty = data.optString("q", "0").toDoubleOrNull() ?: return
        val usd = preco * qty
        if (usd < 1_500.0) return
        val isSell = data.optBoolean("m", false)
        val hora = synchronized(fmtHora) { fmtHora.format(Date(data.optLong("T", System.currentTimeMillis()))) }
        synchronized(tradesRecentes) {
            if (tradesRecentes.size >= 16) tradesRecentes.removeLast()
            tradesRecentes.addFirst(TradeExecutado(preco, usd, !isSell, hora))
        }
        main.post { runCatching { onAtualizarPainel?.invoke() } }
    }

    private fun atualizarClustersHeatmap() {
        val novos = mutableListOf<ClusterHeatmap>()
        synchronized(niveisDom) {
            niveisDom.forEach { nv ->
                val volUsd = nv.preco * (nv.qtdBid + nv.qtdAsk)
                if (volUsd >= 15_000.0) {
                    novos.add(ClusterHeatmap(nv.preco, volUsd, nv.qtdAsk > nv.qtdBid))
                }
            }
        }
        RealtimeLiquidationRadarEngine.obterUltimasLiquidacoes().take(12).forEach { liq ->
            if (liq.simbolo.startsWith(simboloAtivo, true)) {
                novos.add(ClusterHeatmap(liq.preco, liq.valorUsd * 8.0, !liq.isLongLiq))
            }
        }
        synchronized(clustersHeatmap) {
            clustersHeatmap.clear()
            clustersHeatmap.addAll(novos.sortedByDescending { it.valorUsd }.take(8))
        }
    }

    fun obterDomSnapshot(): List<NivelDom> = synchronized(niveisDom) { niveisDom.toList() }
    fun obterTradesSnapshot(): List<TradeExecutado> = synchronized(tradesRecentes) { tradesRecentes.toList() }
    fun obterClustersSnapshot(): List<ClusterHeatmap> = synchronized(clustersHeatmap) { clustersHeatmap.toList() }

    fun desenharCamadaInstitucionalNoGrafico(
        canvas: Canvas,
        candles: List<FloatArray>, // [open, high, low, close]
        minPreco: Double,
        maxPreco: Double,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float
    ) {
        if (maxPreco <= minPreco || bottom <= top) return
        val chartH = bottom - top
        fun precoParaY(p: Double): Float =
            bottom - (((p - minPreco) / (maxPreco - minPreco)).toFloat() * chartH)

        val clusters = obterClustersSnapshot()
        val maxVol = clusters.maxOfOrNull { it.valorUsd }?.coerceAtLeast(1.0) ?: 1.0
        val heatWidth = ((right - left) * 0.16f).coerceIn(55f, 120f)

        for (cl in clusters) {
            if (cl.preco !in minPreco..maxPreco) continue
            val y = precoParaY(cl.preco)
            val intensidade = (cl.valorUsd / maxVol).toFloat().coerceIn(0.15f, 1.0f)

            paintHeatBar.color = when {
                intensidade >= 0.75f -> Color.argb(65, 250, 204, 21)
                intensidade >= 0.45f -> Color.argb(55, 16, 185, 129)
                else -> Color.argb(45, 56, 189, 248)
            }
            canvas.drawRect(left, y - 5f, right, y + 5f, paintHeatBar)

            paintHeatTagBg.color = when {
                intensidade >= 0.75f -> Color.parseColor("#FACC15")
                intensidade >= 0.45f -> Color.parseColor("#34D399")
                else -> Color.parseColor("#38BDF8")
            }
            rectTmp.set(left + 4f, y - 12f, left + heatWidth, y + 12f)
            canvas.drawRoundRect(rectTmp, 4f, 4f, paintHeatTagBg)
            val label = formatarUsdCurto(cl.valorUsd)
            canvas.drawText(label, left + 10f, y + 6f, paintHeatTagTxt)
        }

        paintHighLowLine.color = Color.parseColor("#60A5FA")
        canvas.drawLine(left, top + 6f, right, top + 6f, paintHighLowLine)
        canvas.drawLine(left, bottom - 6f, right, bottom - 6f, paintHighLowLine)

        if (candles.size >= 6) {
            val stepX = (right - left - heatWidth) / candles.size.coerceAtLeast(1)
            for (i in 3 until candles.size - 1) {
                val prev2 = candles[i - 2]
                val prev1 = candles[i - 1]
                val cur = candles[i]
                val o = cur[0].toDouble(); val h = cur[1].toDouble(); val l = cur[2].toDouble(); val c = cur[3].toDouble()
                val corpo = abs(c - o).coerceAtLeast(0.00001)
                val pavioSup = h - max(o, c)
                val pavioInf = min(o, c) - l
                val cx = left + heatWidth + (i + 0.5f) * stepX

                if (pavioInf > corpo * 2.3 && c > prev1[3]) {
                    desenharBadgeSinal(canvas, cx, precoParaY(l) + 22f, "POSSIBLE REVERSAL", Color.parseColor("#6366F1"))
                } else if (pavioSup > corpo * 2.3 && c < prev1[3]) {
                    desenharBadgeSinal(canvas, cx, precoParaY(h) - 10f, "POSSIBLE REVERSAL", Color.parseColor("#6366F1"))
                } else if (c > prev1[1] && prev1[3] > prev2[1] && i % 7 == 0) {
                    desenharBadgeSinal(canvas, cx, precoParaY(l) + 22f, "BULLISH CONDITION", Color.parseColor("#16A34A"))
                } else if (c < prev1[2] && prev1[3] < prev2[2] && i % 7 == 0) {
                    desenharBadgeSinal(canvas, cx, precoParaY(h) - 10f, "BEARISH CONDITION", Color.parseColor("#DC2626"))
                }
            }
        }
    }

    private fun desenharBadgeSinal(canvas: Canvas, cx: Float, y: Float, texto: String, cor: Int) {
        val largura = paintSinalTxt.measureText(texto) + 16f
        paintSinalBg.color = cor
        rectTmp.set(cx - largura / 2f, y - 16f, cx + largura / 2f, y + 6f)
        canvas.drawRoundRect(rectTmp, 5f, 5f, paintSinalBg)
        canvas.drawText(texto, cx, y - 1f, paintSinalTxt)
    }

    fun pararStreamOrderflow() {
        simboloAtivo = ""
        val antigo = wsOrderflow
        wsOrderflow = null
        runCatching { antigo?.close(1000, "stop") }
        runCatching { antigo?.cancel() }
    }

    private fun formatarUsdCurto(v: Double): String = when {
        v >= 1_000_000.0 -> String.format(Locale.US, "$%.1fM", v / 1_000_000.0)
        v >= 1_000.0 -> String.format(Locale.US, "$%.1fK", v / 1_000.0)
        else -> String.format(Locale.US, "$%.0f", v)
    }
}
