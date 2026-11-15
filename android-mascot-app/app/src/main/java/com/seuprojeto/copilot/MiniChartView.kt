/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Gráfico de CANDLES interativo - OHLC real)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 * Interações (estilo TradingView):
 *  - Arrastar horizontal: navega no histórico (pan)
 *  - Pinça (2 dedos): zoom in/out dos candles
 *  - Toque simples: crosshair com OHLC do candle
 *  - Toque em "◀ AO VIVO": volta para o último candle
 *
 * Melhorias (referência: mini-gráficos/sparklines operacionais):
 *  - Eixo de preço à DIREITA (não sobrepõe as velas)
 *  - Etiqueta de preço vivo colorida na borda direita
 *  - Crosshair completo (vertical + horizontal + preço no eixo)
 *  - Histograma de VOLUME na base (padrão gráficos operacionais)
 *  - Variação % do dia colorida no cabeçalho (▲ verde / ▼ vermelho)
 *  - Guarda de tamanhos: listas OHLC sempre alinhadas
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Gráfico de velas japonesas com dados OHLC reais e navegação por toque. */
class MiniChartView(
    context: Context,
    private val symbol: String = "XAUUSD"
) : View(context) {

    private var opens: List<Double> = emptyList()
    private var highs: List<Double> = emptyList()
    private var lows: List<Double> = emptyList()
    private var closes: List<Double> = emptyList()
    private var volumes: List<Double> = emptyList()

    /** Candles visíveis na tela (ajustável por pinça) */
    private var visibleCount = 40
    /** Quantos candles o fim do gráfico está recuado do último candle (pan) */
    private var offset = 0
    /** Índice do candle sob o crosshair (toque), ou -1 */
    private var crosshairIndex = -1

    private var lastPanX = 0f
    private var downX = 0f
    private var downY = 0f
    private var downTime = 0L

    /** Área do texto "◀ AO VIVO" (toque para voltar ao último candle) */
    private val aoVivoRect = RectF()

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1E293B"); strokeWidth = 2f; style = Paint.Style.STROKE
    }
    private val altaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#22C55E"); style = Paint.Style.FILL }
    private val baixaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#EF4444"); style = Paint.Style.FILL }
    private val pavioAlta = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#22C55E"); strokeWidth = 3f; style = Paint.Style.STROKE }
    private val pavioBaixa = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#EF4444"); strokeWidth = 3f; style = Paint.Style.STROKE }
    private val volAltaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#5522C55E"); style = Paint.Style.FILL }
    private val volBaixaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#55EF4444"); style = Paint.Style.FILL }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#94A3B8"); textSize = 22f }
    private val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#64748B"); textSize = 16f }
    private val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#94A3B8"); textSize = 16f; textAlign = Paint.Align.RIGHT
    }
    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FCD34D"); textSize = 36f; isFakeBoldText = true }
    private val ohlcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E2E8F0"); textSize = 19f; isFakeBoldText = true }
    private val changePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 20f; isFakeBoldText = true }
    private val linhaPrecoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#38BDF8"); strokeWidth = 2f; style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(16f, 12f), 0f)
    }
    private val crosshairPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#64748B"); strokeWidth = 2f; style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(10f, 8f), 0f)
    }
    private val tagBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val tagTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textSize = 15f; isFakeBoldText = true; textAlign = Paint.Align.CENTER
    }

    private val scaleDetector = ScaleGestureDetector(context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                val fator = detector.scaleFactor
                if (fator == 1f) return true
                val novo = (visibleCount / fator).roundToInt().coerceIn(8, 90)
                if (novo != visibleCount) {
                    visibleCount = novo
                    clampOffset()
                    invalidate()
                }
                return true
            }
        })

    init {
        // Gráfico interativo: o toque horizontal não deve rolar o ScrollView pai
        setOnTouchListener { v, event ->
            scaleDetector.onTouchEvent(event)
            if (event.pointerCount >= 2) {
                parent?.requestDisallowInterceptTouchEvent(true)
                return@setOnTouchListener true
            }
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    lastPanX = event.x; downX = event.x; downY = event.y; downTime = System.currentTimeMillis()
                    parent?.requestDisallowInterceptTouchEvent(true)
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.x - lastPanX
                    if (abs(dx) > abs(event.y - downY) || abs(event.x - downX) > 12f) {
                        val slot = slotWidth()
                        if (slot > 0f) {
                            val delta = (dx / slot).roundToInt()
                            if (delta != 0) {
                                offset = (offset + delta).coerceAtLeast(0)
                                clampOffset()
                                lastPanX = event.x
                                crosshairIndex = -1
                                invalidate()
                            }
                        }
                        parent?.requestDisallowInterceptTouchEvent(true)
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    val dt = System.currentTimeMillis() - downTime
                    val tapX = event.x; val tapY = event.y
                    if (dt < 250L && abs(tapX - downX) < 24f && abs(tapY - downY) < 24f) {
                        // Toque no "◀ AO VIVO": reposiciona no último candle
                        if (offset > 0 && aoVivoRect.contains(tapX, tapY)) {
                            irAoVivo()
                        } else {
                            // Toque simples: crosshair no candle mais próximo
                            val slot = slotWidth()
                            val (inicio, fim) = janela()
                            if (slot > 0f && fim > inicio) {
                                val idx = inicio + ((tapX - padLeft()) / slot).toInt().coerceIn(0, fim - inicio - 1)
                                crosshairIndex = idx.coerceIn(0, closes.size - 1)
                                invalidate()
                            }
                        }
                    }
                    parent?.requestDisallowInterceptTouchEvent(false)
                    true
                }
                else -> false
            }
        }
    }

    fun setCandles(open: List<Double>, high: List<Double>, low: List<Double>, close: List<Double>, volume: List<Double> = emptyList()) {
        // Guarda: alinha tudo no menor tamanho comum (evita IndexOutOfBounds)
        val n = minOf(open.size, high.size, low.size, close.size)
        opens = open.takeLast(160).takeLast(n)
        highs = high.takeLast(160).takeLast(n)
        lows = low.takeLast(160).takeLast(n)
        closes = close.takeLast(160).takeLast(n)
        volumes = if (volume.isNotEmpty()) volume.takeLast(160).takeLast(min(n, volume.size)) else emptyList()
        crosshairIndex = -1
        clampOffset()
        invalidate()
    }

    private fun padLeft() = 10f
    /** Gutter direito para os rótulos de preço (eixo à direita, estilo TradingView) */
    private fun padRight() = 74f

    private fun clampOffset() {
        val maxOffset = max(0, closes.size - visibleCount)
        offset = offset.coerceIn(0, maxOffset)
    }
    private fun janela(): Pair<Int, Int> {
        val n = closes.size
        val fim = n - offset
        val inicio = max(0, fim - visibleCount)
        return inicio to fim
    }
    private fun slotWidth(): Float {
        if (width == 0) return 0f
        val (inicio, fim) = janela()
        val n = (fim - inicio).coerceAtLeast(1)
        return (width - padLeft() - padRight()) / n
    }

    private fun fmtPrice(v: Double): String =
        if (v >= 1000) "%,.0f".format(v) else "%.2f".format(v)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat(); val h = height.toFloat()
        val pL = padLeft(); val pR = padRight()
        val right = w - pR
        if (closes.size < 2) {
            canvas.drawText(symbol, pL, 30f, textPaint)
            canvas.drawText("Carregando candles reais...", pL, 70f, textPaint)
            return
        }
        val (inicio, fim) = janela()
        val minVal = lows.subList(inicio, fim).min()
        val maxVal = highs.subList(inicio, fim).max()
        val range = max(0.0001, maxVal - minVal)

        // ---------- ÁREA DO GRÁFICO ----------
        // Cabeçalho: símbolo (linha 1), preço + variação (linha 2), OHLC (linha 3)
        val topo = 96f
        val temVolume = volumes.isNotEmpty() && volumes.subList(inicio, fim).any { it > 0 }
        val baseTotal = h - 10f
        val volH = if (temVolume) (baseTotal - topo) * 0.18f else 0f
        val priceBottom = baseTotal - volH - if (temVolume) 8f else 0f
        val priceH = max(40f, priceBottom - topo)
        fun yOf(v: Double) = topo + ((maxVal - v) / range) * priceH

        // ---------- GRID + EIXO DE PREÇO À DIREITA ----------
        for (i in 0..4) {
            val y = topo + priceH * i / 4f
            canvas.drawLine(pL, y, right, y, gridPaint)
            val price = maxVal - range * i / 4.0
            canvas.drawText(fmtPrice(price), w - 6f, y - 4f, axisPaint)
        }

        val n = fim - inicio
        val slot = (right - pL) / n
        val corpoW = max(3f, slot * 0.62f)

        // ---------- HISTOGRAMA DE VOLUME (base) ----------
        if (temVolume) {
            val maxVol = volumes.subList(inicio, fim).max().coerceAtLeast(1.0)
            for (i in 0 until n) {
                val idx = inicio + i
                val x = pL + i * slot + slot / 2f
                val vh = (volumes[idx] / maxVol) * volH
                if (vh > 0f) {
                    val alta = closes[idx] >= opens[idx]
                    canvas.drawRect(
                        x - corpoW / 2f, baseTotal - vh.toFloat(),
                        x + corpoW / 2f, baseTotal,
                        if (alta) volAltaPaint else volBaixaPaint
                    )
                }
            }
        }

        // ---------- CANDLES OHLC ----------
        for (i in 0 until n) {
            val idx = inicio + i
            val x = pL + i * slot + slot / 2f
            val yo = yOf(opens[idx]); val yc = yOf(closes[idx])
            val yh = yOf(highs[idx]); val yl = yOf(lows[idx])
            val alta = closes[idx] >= opens[idx]
            canvas.drawLine(x, yh.toFloat(), x, yl.toFloat(), if (alta) pavioAlta else pavioBaixa)
            val t = min(yo, yc); val b = max(yo, yc)
            canvas.drawRect(x - corpoW / 2f, t.toFloat(), x + corpoW / 2f, t.toFloat() + max(2f, (b - t).toFloat()), if (alta) altaPaint else baixaPaint)
        }

        // ---------- LINHA DO ÚLTIMO PREÇO + ETIQUETA VIVA ----------
        val ultPreco = closes[fim - 1]
        val ultAlta = ultPreco >= opens[fim - 1]
        val yUlt = yOf(ultPreco).toFloat()
        canvas.drawLine(pL, yUlt, right, yUlt, linhaPrecoPaint)
        // Pill colorido no eixo direito (preço vivo)
        tagBgPaint.color = if (ultAlta) Color.parseColor("#22C55E") else Color.parseColor("#EF4444")
        canvas.drawRoundRect(RectF(w - pR + 2f, yUlt - 13f, w - 4f, yUlt + 13f), 6f, 6f, tagBgPaint)
        canvas.drawText(fmtPrice(ultPreco), w - pR / 2f - 2f, yUlt + 5f, tagTextPaint)

        // ---------- CROSSHAIR COMPLETO (vertical + horizontal + preço) ----------
        if (crosshairIndex in inicio until fim) {
            val rel = crosshairIndex - inicio
            val cx = pL + rel * slot + slot / 2f
            canvas.drawLine(cx, topo, cx, baseTotal, crosshairPaint)
            // Linha horizontal na abertura do candle tocado + etiqueta no eixo
            val yc = yOf(closes[crosshairIndex]).toFloat()
            canvas.drawLine(pL, yc, right, yc, crosshairPaint)
            tagBgPaint.color = Color.parseColor("#334155")
            canvas.drawRoundRect(RectF(w - pR + 2f, yc - 13f, w - 4f, yc + 13f), 6f, 6f, tagBgPaint)
            canvas.drawText(fmtPrice(closes[crosshairIndex]), w - pR / 2f - 2f, yc + 5f, tagTextPaint)
        }

        // ---------- CABEÇALHO ----------
        canvas.drawText(symbol, pL, 26f, textPaint)
        canvas.drawText(fmtPrice(ultPreco), pL, 64f, valuePaint)
        // Variação % do dia (último vs penúltimo fechamento) — cor por direção
        val penult = if (closes.size >= 2) closes[fim - 2] else ultPreco
        val varPct = if (penult > 0) (ultPreco - penult) / penult * 100.0 else 0.0
        changePaint.color = if (varPct >= 0) Color.parseColor("#22C55E") else Color.parseColor("#EF4444")
        val precoW = valuePaint.measureText(fmtPrice(ultPreco))
        canvas.drawText(
            (if (varPct >= 0) "▲ +" else "▼ ") + "%.2f%%".format(varPct),
            pL + precoW + 14f, 62f, changePaint
        )
        // OHLC do candle selecionado (ou do último) — alinhado à direita para não colidir
        val i = if (crosshairIndex in 0 until closes.size) crosshairIndex else fim - 1
        val ohlc = "O %.2f  H %.2f  L %.2f  C %.2f".format(opens[i], highs[i], lows[i], closes[i])
        canvas.drawText(ohlc, right, 90f, ohlcPaint)

        // ---------- BOTÃO "◀ AO VIVO" (toque para voltar ao último candle) ----------
        if (offset > 0) {
            val label = "◀ AO VIVO ($offset)"
            val tw = smallPaint.measureText(label)
            aoVivoRect.set(right - tw - 16f, 6f, right, 34f)
            tagBgPaint.color = Color.parseColor("#334155")
            canvas.drawRoundRect(aoVivoRect, 8f, 8f, tagBgPaint)
            canvas.drawText(label, right - tw / 2f - 8f, 26f, smallPaint)
        } else {
            aoVivoRect.setEmpty()
        }
    }

    /** Reposiciona para o último candle (toque em "◀ AO VIVO"). */
    fun irAoVivo() {
        offset = 0
        crosshairIndex = -1
        invalidate()
    }
}
