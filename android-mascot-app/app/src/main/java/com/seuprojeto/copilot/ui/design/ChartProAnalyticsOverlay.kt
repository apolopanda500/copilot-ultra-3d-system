package com.seuprojeto.copilot.ui.design

import android.graphics.*

data class CandleOhlcPonto(
    val open: Float,
    val high: Float,
    val low: Float,
    val close: Float,
    val labelTempo: String = ""
)

object ChartProAnalyticsOverlay {

    var mostrarEma9e21: Boolean = true
    var mostrarFibonacciAuto: Boolean = false
    var mostrarMaxMinSessao: Boolean = true

    private val paintEma9 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#00E5FF")
        style = Paint.Style.STROKE
        strokeWidth = 2.4f
    }
    private val paintEma21 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF9100")
        style = Paint.Style.STROKE
        strokeWidth = 2.4f
    }
    private val paintFibo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(140, 255, 214, 0)
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
        pathEffect = DashPathEffect(floatArrayOf(10f, 8f), 0f)
    }
    private val paintFiboTxt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFD600")
        textSize = 20f
        typeface = Typeface.MONOSPACE
    }
    private val paintCrosshair = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(180, 148, 163, 184)
        strokeWidth = 1.5f
        pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
    }
    private val paintHudBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(215, 10, 17, 32)
        style = Paint.Style.FILL
    }
    private val paintHudBorda = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#233862")
        style = Paint.Style.STROKE
        strokeWidth = 1.8f
    }
    private val paintHudTxt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E2E8F0")
        textSize = 21f
        typeface = Typeface.MONOSPACE
    }
    private val paintMaxMin = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 20f
        typeface = Typeface.MONOSPACE
    }

    fun desenharAnaliseAvancada(
        canvas: Canvas,
        candles: List<CandleOhlcPonto>,
        larguraCandles: Float,
        alturaGrafico: Float,
        minPreco: Float,
        maxPreco: Float,
        passoX: Float,
        offsetX: Float,
        toqueX: Float?,
        toqueY: Float?
    ) {
        if (candles.size < 3 || maxPreco <= minPreco) return
        val range = maxPreco - minPreco

        fun precoParaY(p: Float): Float = alturaGrafico - ((p - minPreco) / range) * alturaGrafico

        val ema9Ativa = runCatching { TradingViewProWorkspaceEngine.isIndicadorAtivo("EMA_9") }.getOrDefault(false)
        val ema21Ativa = runCatching { TradingViewProWorkspaceEngine.isIndicadorAtivo("EMA_21") }.getOrDefault(false)
        if (ema9Ativa || ema21Ativa) {
            if (ema9Ativa) desenharLinhaEma(canvas, candles, 9, paintEma9, passoX, offsetX, larguraCandles, ::precoParaY)
            if (ema21Ativa) desenharLinhaEma(canvas, candles, 21, paintEma21, passoX, offsetX, larguraCandles, ::precoParaY)
        }

        val fiboAtiva = mostrarFibonacciAuto
        if (fiboAtiva) {
            val topo = candles.maxOf { it.high }
            val fundo = candles.minOf { it.low }
            val diff = topo - fundo
            if (diff > 0f) {
                val niveis = listOf(0.0f to "0%", 0.236f to "23.6%", 0.382f to "38.2%", 0.5f to "50%", 0.618f to "61.8%", 1.0f to "100%")
                for ((fator, label) in niveis) {
                    val precoNivel = topo - diff * fator
                    val y = precoParaY(precoNivel)
                    if (y in 20f..(alturaGrafico - 20f)) {
                        canvas.drawLine(8f, y, larguraCandles - 6f, y, paintFibo)
                        canvas.drawText("Fib $label · ${"%.2f".format(precoNivel)}", 14f, y - 5f, paintFiboTxt)
                    }
                }
            }
        }

        if (mostrarMaxMinSessao) {
            var idxMax = 0
            var idxMin = 0
            candles.forEachIndexed { i, c ->
                if (c.high > candles[idxMax].high) idxMax = i
                if (c.low < candles[idxMin].low) idxMin = i
            }
            // Respiro de ~14dp entre o rótulo MAX/MIN e a coluna de preço à direita.
            val respiroEixo = 38f
            val xMax = offsetX + idxMax * passoX
            val yMax = precoParaY(candles[idxMax].high)
            val txtMax = "▼ MAX ${"%.2f".format(candles[idxMax].high)}"
            if (xMax in 10f..(larguraCandles - 10f)) {
                paintMaxMin.color = Color.parseColor("#00E676")
                val xTxtMax = xMax.coerceIn(10f, (larguraCandles - paintMaxMin.measureText(txtMax) - respiroEixo).coerceAtLeast(10f))
                canvas.drawText(txtMax, xTxtMax, (yMax - 8f).coerceAtLeast(24f), paintMaxMin)
            }
            val xMin = offsetX + idxMin * passoX
            val yMin = precoParaY(candles[idxMin].low)
            val txtMin = "▲ MIN ${"%.2f".format(candles[idxMin].low)}"
            if (xMin in 10f..(larguraCandles - 10f)) {
                paintMaxMin.color = Color.parseColor("#FF2E54")
                val xTxtMin = xMin.coerceIn(10f, (larguraCandles - paintMaxMin.measureText(txtMin) - respiroEixo).coerceAtLeast(10f))
                // Quando a mínima está no fundo, o rótulo vai ACIMA da linha para não
                // dividir a faixa da etiqueta viva do preço no eixo direito.
                val yTxtMin = (yMin + 22f).takeIf { it <= alturaGrafico - 34f }
                    ?: (yMin - 10f).coerceAtLeast(24f)
                canvas.drawText(txtMin, xTxtMin, yTxtMin, paintMaxMin)
            }
        }

        if (toqueX != null && toqueY != null && toqueX in 0f..larguraCandles) {
            canvas.drawLine(toqueX, 0f, toqueX, alturaGrafico, paintCrosshair)
            canvas.drawLine(0f, toqueY, larguraCandles, toqueY, paintCrosshair)
            val idxSelecionado = (((toqueX - offsetX) / passoX).toInt()).coerceIn(0, candles.lastIndex)
            val c = candles[idxSelecionado]
            val varPct = if (c.open != 0f) ((c.close - c.open) / c.open) * 100f else 0f
            val sinal = if (varPct >= 0f) "+" else ""
            val txt = "O:${"%.2f".format(c.open)} H:${"%.2f".format(c.high)} L:${"%.2f".format(c.low)} C:${"%.2f".format(c.close)} ($sinal${"%.2f".format(varPct)}%)"
            val tw = paintHudTxt.measureText(txt)
            val box = RectF(14f, 14f, (tw + 38f).coerceAtMost(larguraCandles - 14f), 74f)
            canvas.drawRoundRect(box, 10f, 10f, paintHudBg)
            canvas.drawRoundRect(box, 10f, 10f, paintHudBorda)
            canvas.drawText(txt, box.left + 12f, box.top + 38f, paintHudTxt)
        }
    }

    private fun desenharLinhaEma(
        canvas: Canvas,
        candles: List<CandleOhlcPonto>,
        periodo: Int,
        paint: Paint,
        passoX: Float,
        offsetX: Float,
        limiteX: Float,
        precoParaY: (Float) -> Float
    ) {
        val k = 2f / (periodo + 1f)
        var ema = candles.first().close
        val path = Path()
        var iniciou = false
        candles.forEachIndexed { idx, c ->
            ema = c.close * k + ema * (1f - k)
            val x = offsetX + idx * passoX
            val y = precoParaY(ema)
            if (x in -20f..(limiteX + 20f)) {
                if (!iniciou) { path.moveTo(x, y); iniciou = true } else path.lineTo(x, y)
            }
        }
        if (iniciou) canvas.drawPath(path, paint)
    }
}
