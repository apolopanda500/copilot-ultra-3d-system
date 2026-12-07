package com.seuprojeto.copilot.automation.engine

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class EstadoInteligenciaMercado(
    val rsi14: Double,
    val tendencia: String, // "UP", "DOWN", "NEUTRAL"
    val ultimaMudancaTexto: String,
    val supplyTopo: Double,
    val supplyBase: Double,
    val demandTopo: Double,
    val demandBase: Double
)

object MarketIntelligenceDashboardEngine {

    @Volatile var alertasVozAtivos: Boolean = true
    @Volatile private var ultimoSinalFalado: String = ""

    private val paintSupplyZone = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(46, 239, 68, 68)
        style = Paint.Style.FILL
    }
    private val paintDemandZone = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(46, 16, 185, 129)
        style = Paint.Style.FILL
    }
    private val paintHeatColuna = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val paintHeatTexto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textSize = 18f
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }
    private val paintBadgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val paintBadgeTxt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 17f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
    }
    private val paintNivelLinha = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.6f
        pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
    }
    private val rectTmp = RectF()

    fun analisarEstruturaMercado(candles: List<FloatArray>): EstadoInteligenciaMercado {
        if (candles.size < 15) {
            return EstadoInteligenciaMercado(50.0, "NEUTRAL", "Aguardando candles", 0.0, 0.0, 0.0, 0.0)
        }

        var ganhos = 0.0
        var perdas = 0.0
        val inicioRsi = candles.size - 14
        for (i in inicioRsi until candles.size) {
            val diff = candles[i][3].toDouble() - candles[i - 1][3].toDouble()
            if (diff >= 0.0) ganhos += diff else perdas += abs(diff)
        }
        val avgGain = ganhos / 14.0
        val avgLoss = perdas / 14.0
        val rsi = if (avgLoss == 0.0) 100.0 else 100.0 - (100.0 / (1.0 + (avgGain / avgLoss)))

        val janela = candles.takeLast(40)
        val maxHigh = janela.maxOf { it[1].toDouble() }
        val minLow = janela.minOf { it[2].toDouble() }
        val amplitude = (maxHigh - minLow).coerceAtLeast(0.0001)
        val espessuraZona = amplitude * 0.055

        val ultimoClose = candles.last()[3].toDouble()
        val prevClose = candles[candles.size - 4][3].toDouble()
        val tendencia = when {
            ultimoClose > prevClose && rsi >= 52.0 -> "UP"
            ultimoClose < prevClose && rsi <= 48.0 -> "DOWN"
            else -> "NEUTRAL"
        }

        val ultimaMudanca = when {
            rsi >= 68.0 -> "POSSIBLE REVERSAL (Sobrecompra)"
            rsi <= 32.0 -> "POSSIBLE REVERSAL (Sobrevenda)"
            tendencia == "UP" -> "BULLISH CONDITION"
            tendencia == "DOWN" -> "BEARISH CONDITION"
            else -> "CONSOLIDAÇÃO"
        }

        return EstadoInteligenciaMercado(
            rsi14 = rsi,
            tendencia = tendencia,
            ultimaMudancaTexto = ultimaMudanca,
            supplyTopo = maxHigh,
            supplyBase = maxHigh - espessuraZona,
            demandTopo = minLow + espessuraZona,
            demandBase = minLow
        )
    }

    fun desenharDashboardNoCanvas(
        context: Context,
        canvas: Canvas,
        simbolo: String,
        candles: List<FloatArray>,
        minPreco: Double,
        maxPreco: Double,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        onAlertaVoz: ((String) -> Unit)? = null
    ) {
        if (candles.size < 6 || maxPreco <= minPreco || bottom <= top) return
        val estado = analisarEstruturaMercado(candles)
        val chartH = bottom - top
        fun precoParaY(p: Double): Float =
            bottom - (((p - minPreco) / (maxPreco - minPreco)).toFloat() * chartH)

        if (estado.supplyTopo in minPreco..maxPreco) {
            canvas.drawRect(left, precoParaY(estado.supplyTopo), right, precoParaY(estado.supplyBase), paintSupplyZone)
        }
        if (estado.demandBase in minPreco..maxPreco) {
            canvas.drawRect(left, precoParaY(estado.demandTopo), right, precoParaY(estado.demandBase), paintDemandZone)
        }

        val heatW = ((right - left) * 0.15f).coerceIn(52f, 110f)
        val liqs = RealtimeLiquidationRadarEngine.obterUltimasLiquidacoes().take(8)
        for (liq in liqs) {
            if (liq.preco !in minPreco..maxPreco) continue
            val y = precoParaY(liq.preco)
            paintHeatColuna.color = when {
                liq.valorUsd >= 50_000.0 -> Color.parseColor("#FACC15")
                liq.valorUsd >= 10_000.0 -> Color.parseColor("#34D399")
                else -> Color.parseColor("#38BDF8")
            }
            rectTmp.set(left + 4f, y - 11f, left + heatW, y + 11f)
            canvas.drawRoundRect(rectTmp, 4f, 4f, paintHeatColuna)

            val tagUsd = if (liq.valorUsd >= 1_000_000.0) {
                String.format(Locale.US, "$%.1fM", liq.valorUsd / 1_000_000.0)
            } else {
                String.format(Locale.US, "$%.1fK", liq.valorUsd / 1_000.0)
            }
            canvas.drawText(tagUsd, left + 10f, y + 5f, paintHeatTexto)
        }

        paintNivelLinha.color = Color.parseColor("#60A5FA")
        canvas.drawLine(left, top + 6f, right, top + 6f, paintNivelLinha)
        canvas.drawLine(left, bottom - 6f, right, bottom - 6f, paintNivelLinha)

        val areaCandlesW = (right - left - heatW).coerceAtLeast(40f)
        val stepX = areaCandlesW / candles.size
        var sinalMaisRecente = ""

        for (i in 3 until candles.size) {
            val prev = candles[i - 1]
            val cur = candles[i]
            val o = cur[0].toDouble(); val h = cur[1].toDouble(); val l = cur[2].toDouble(); val c = cur[3].toDouble()
            val corpo = abs(c - o).coerceAtLeast(0.00001)
            val pavioSup = h - max(o, c)
            val pavioInf = min(o, c) - l
            val cx = left + heatW + (i + 0.5f) * stepX

            when {
                pavioInf > corpo * 2.2 && c > prev[3] -> {
                    desenharEtiqueta(canvas, cx, precoParaY(l) + 22f, "POSSIBLE REVERSAL", Color.parseColor("#6366F1"))
                    sinalMaisRecente = "Possível reversão de alta detectada em $simbolo"
                }
                pavioSup > corpo * 2.2 && c < prev[3] -> {
                    desenharEtiqueta(canvas, cx, precoParaY(h) - 10f, "POSSIBLE REVERSAL", Color.parseColor("#6366F1"))
                    sinalMaisRecente = "Possível reversão de baixa detectada em $simbolo"
                }
                i % 8 == 0 && c > prev[3] -> {
                    desenharEtiqueta(canvas, cx, precoParaY(l) + 22f, "BULLISH CONDITION", Color.parseColor("#16A34A"))
                    sinalMaisRecente = "Condição de alta ativa em $simbolo"
                }
                i % 8 == 0 && c < prev[3] -> {
                    desenharEtiqueta(canvas, cx, precoParaY(h) - 10f, "BEARISH CONDITION", Color.parseColor("#DC2626"))
                    sinalMaisRecente = "Condição de baixa ativa em $simbolo"
                }
            }
        }

        if (alertasVozAtivos && sinalMaisRecente.isNotEmpty() && sinalMaisRecente != ultimoSinalFalado) {
            ultimoSinalFalado = sinalMaisRecente
            onAlertaVoz?.invoke(sinalMaisRecente)
        }
    }

    private fun desenharEtiqueta(canvas: Canvas, cx: Float, y: Float, texto: String, cor: Int) {
        val w = paintBadgeTxt.measureText(texto) + 14f
        paintBadgeBg.color = cor
        rectTmp.set(cx - w / 2f, y - 14f, cx + w / 2f, y + 5f)
        canvas.drawRoundRect(rectTmp, 4f, 4f, paintBadgeBg)
        canvas.drawText(texto, cx, y - 1f, paintBadgeTxt)
    }
}
