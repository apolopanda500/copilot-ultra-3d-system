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
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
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

    /** Candles visíveis na tela (ajustável por pinça) */
    private var visibleCount = 40
    /** Quantos candles o fim do gráfico está recuado do último candle (pan) */
    private var offset = 0
    /** Índice do candle sob o crosshair (toque), ou -1 */
    private var crosshairIndex = -1
    private var crosshairX = 0f

    private var lastPanX = 0f
    private var downX = 0f
    private var downY = 0f
    private var downTime = 0L

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1E293B"); strokeWidth = 2f; style = Paint.Style.STROKE
    }
    private val altaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#22C55E"); style = Paint.Style.FILL }
    private val baixaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#EF4444"); style = Paint.Style.FILL }
    private val pavioAlta = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#22C55E"); strokeWidth = 3f; style = Paint.Style.STROKE }
    private val pavioBaixa = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#EF4444"); strokeWidth = 3f; style = Paint.Style.STROKE }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#94A3B8"); textSize = 22f }
    private val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#64748B"); textSize = 16f }
    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FCD34D"); textSize = 36f; isFakeBoldText = true }
    private val ohlcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E2E8F0"); textSize = 19f; isFakeBoldText = true }
    private val linhaPrecoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#38BDF8"); strokeWidth = 2f; style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(16f, 12f), 0f)
    }
    private val crosshairPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#64748B"); strokeWidth = 2f; style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(10f, 8f), 0f)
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
                    if (dt < 250L && abs(event.x - downX) < 24f && abs(event.y - downY) < 24f) {
                        // Toque simples: crosshair no candle mais próximo
                        val slot = slotWidth()
                        val (inicio, fim) = janela()
                        val idx = inicio + ((event.x - pad()) / slot).toInt().coerceIn(0, fim - inicio)
                        crosshairIndex = idx.coerceIn(0, closes.size - 1)
                        crosshairX = event.x
                        invalidate()
                    }
                    parent?.requestDisallowInterceptTouchEvent(false)
                    true
                }
                else -> false
            }
        }
    }

    fun setCandles(open: List<Double>, high: List<Double>, low: List<Double>, close: List<Double>) {
        opens = open.takeLast(160)
        highs = high.takeLast(160)
        lows = low.takeLast(160)
        closes = close.takeLast(160)
        clampOffset()
        invalidate()
    }

    private fun pad() = 22f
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
        return (width - pad() * 2) / n
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat(); val h = height.toFloat(); val p = pad()
        if (closes.size < 2) {
            canvas.drawText(symbol, p, p + 24f, textPaint)
            canvas.drawText("Carregando candles reais...", p, p + 70f, textPaint)
            return
        }
        val (inicio, fim) = janela()
        val minVal = lows.subList(inicio, fim).min()
        val maxVal = highs.subList(inicio, fim).max()
        val range = max(0.0001, maxVal - minVal)
        val topo = p + 70f // espaço para o cabeçalho/OHLC
        val areaH = h - topo - p
        fun yOf(v: Double) = topo + ((maxVal - v) / range) * areaH

        // Grid horizontal 4 linhas + rótulos de preço
        for (i in 0..4) {
            val y = topo + areaH * i / 4f
            canvas.drawLine(p, y, w - p, y, gridPaint)
            val price = maxVal - range * i / 4.0
            canvas.drawText(if (price >= 1000) "%,.0f".format(price) else "%.2f".format(price), p, y - 4f, smallPaint)
        }

        val n = fim - inicio
        val slot = (w - p * 2) / n
        val corpoW = max(4f, slot * 0.62f)

        for (i in 0 until n) {
            val idx = inicio + i
            val x = p + i * slot + slot / 2f
            val yo = yOf(opens[idx]); val yc = yOf(closes[idx])
            val yh = yOf(highs[idx]); val yl = yOf(lows[idx])
            val alta = closes[idx] >= opens[idx]
            canvas.drawLine(x, yh.toFloat(), x, yl.toFloat(), if (alta) pavioAlta else pavioBaixa)
            val t = min(yo, yc); val b = max(yo, yc)
            canvas.drawRect(x - corpoW / 2f, t.toFloat(), x + corpoW / 2f, t.toFloat() + max(2f, (b - t).toFloat()), if (alta) altaPaint else baixaPaint)
        }

        // Linha do último preço
        val ultPreco = closes[fim - 1]
        canvas.drawLine(p, yOf(ultPreco).toFloat(), w - p, yOf(ultPreco).toFloat(), linhaPrecoPaint)

        // Crosshair + OHLC do candle tocado
        if (crosshairIndex in 0 until closes.size) {
            val rel = crosshairIndex - inicio
            if (rel in 0 until n) {
                val cx = p + rel * slot + slot / 2f
                canvas.drawLine(cx, topo, cx, h - p, crosshairPaint)
            }
        }

        // Cabeçalho: símbolo + último preço + OHLC (crosshair ou último)
        canvas.drawText(symbol, p, p + 24f, textPaint)
        canvas.drawText("%,.2f".format(ultPreco), p, p + 60f, valuePaint)
        val i = if (crosshairIndex in 0 until closes.size) crosshairIndex else closes.size - 1
        val ohlc = "O %.2f   H %.2f   L %.2f   C %.2f".format(opens[i], highs[i], lows[i], closes[i])
        canvas.drawText(ohlc, p + 190f, p + 58f, ohlcPaint)
        if (offset > 0) {
            canvas.drawText("◀ $offset candles atrás (arraste)", w - 260f, p + 24f, smallPaint)
        }
    }

    /** Reposiciona para o último candle (botão "ir ao vivo"). */
    fun irAoVivo() {
        offset = 0
        crosshairIndex = -1
        invalidate()
    }
}
