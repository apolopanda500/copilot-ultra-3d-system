package com.seuprojeto.copilot.ui.design

import android.graphics.*
import android.view.MotionEvent
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

enum class FerramentaEstudoGrafico(val id: String, val nome: String, val exigeDoisPontos: Boolean) {
    NAVEGAR("NAV", "Mover", false),
    MIRA_OHLC("CROSSHAIR", "Mira", false),
    LINHA_TENDENCIA("TREND", "Tendencia", true),
    LINHA_HORIZONTAL("HLINE", "Linha", false),
    RETANGULO_ZONA("RECT", "Caixa", true),
    FIBONACCI("FIBO", "Fibo", true)
}

data class EstudoDesenhado(
    val tipo: FerramentaEstudoGrafico,
    val idx1: Int,
    val preco1: Double,
    val idx2: Int,
    val preco2: Double,
    val corHex: String = "#00E5FF"
)

object ChartInteractiveDrawingToolsEngine {

    var ferramentaAtiva: FerramentaEstudoGrafico = FerramentaEstudoGrafico.NAVEGAR
    var corDesenhoAtual: String = "#00E5FF"
    var snapMagneticoAtivo: Boolean = true

    private val estudosPorAtivo = mutableMapOf<String, MutableList<EstudoDesenhado>>()
    private var rascunhoAtual: EstudoDesenhado? = null
    private var miraIdx: Int = -1
    private var miraPreco: Double = 0.0

    private val paintLinha = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2.6f; strokeCap = Paint.Cap.ROUND }
    private val paintFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val paintAlca = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val paintTexto = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 24f; typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) }

    fun isModoEstudoTravado(): Boolean = ferramentaAtiva != FerramentaEstudoGrafico.NAVEGAR

    fun desfazerUltimoEstudo(simbolo: String) {
        val lista = estudosPorAtivo[simbolo.uppercase()] ?: return
        if (lista.isNotEmpty()) lista.removeAt(lista.lastIndex)
        rascunhoAtual = null
    }

    fun limparEstudosDoAtivo(simbolo: String) {
        estudosPorAtivo[simbolo.uppercase()]?.clear()
        rascunhoAtual = null
        miraIdx = -1
    }

    fun processarToqueEstudo(
        event: MotionEvent,
        simbolo: String,
        startIdx: Int,
        endIdx: Int,
        minPreco: Double,
        maxPreco: Double,
        highs: List<Double>,
        lows: List<Double>,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        onEstadoMudou: () -> Unit
    ): Boolean {
        if (ferramentaAtiva == FerramentaEstudoGrafico.NAVEGAR) return false
        val chartW = (right - left).coerceAtLeast(1f)
        val chartH = (bottom - top).coerceAtLeast(1f)
        val visCount = (endIdx - startIdx).coerceAtLeast(1)

        val xClamped = event.x.coerceIn(left, right)
        val yClamped = event.y.coerceIn(top, bottom)
        val idxCandle = (startIdx + (((xClamped - left) / chartW) * visCount).toInt())
            .coerceIn(0, (highs.size - 1).coerceAtLeast(0))
        var precoTocado = maxPreco - (((yClamped - top) / chartH) * (maxPreco - minPreco))

        if (snapMagneticoAtivo && idxCandle in highs.indices && idxCandle in lows.indices) {
            val yHigh = bottom - (((highs[idxCandle] - minPreco) / (maxPreco - minPreco)).toFloat() * chartH)
            val yLow = bottom - (((lows[idxCandle] - minPreco) / (maxPreco - minPreco)).toFloat() * chartH)
            if (abs(yClamped - yHigh) < 26f) precoTocado = highs[idxCandle]
            else if (abs(yClamped - yLow) < 26f) precoTocado = lows[idxCandle]
        }

        if (ferramentaAtiva == FerramentaEstudoGrafico.MIRA_OHLC) {
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                    miraIdx = idxCandle; miraPreco = precoTocado; onEstadoMudou()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { onEstadoMudou() }
            }
            return true
        }

        val chave = simbolo.uppercase()
        val lista = estudosPorAtivo.getOrPut(chave) { mutableListOf() }

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (!ferramentaAtiva.exigeDoisPontos) {
                    lista.add(EstudoDesenhado(FerramentaEstudoGrafico.LINHA_HORIZONTAL, idxCandle, precoTocado, idxCandle, precoTocado, corDesenhoAtual))
                    ferramentaAtiva = FerramentaEstudoGrafico.NAVEGAR
                    onEstadoMudou()
                } else {
                    rascunhoAtual = EstudoDesenhado(ferramentaAtiva, idxCandle, precoTocado, idxCandle, precoTocado, corDesenhoAtual)
                    onEstadoMudou()
                }
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                rascunhoAtual?.let { r -> rascunhoAtual = r.copy(idx2 = idxCandle, preco2 = precoTocado); onEstadoMudou() }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                rascunhoAtual?.let { r ->
                    lista.add(r.copy(idx2 = idxCandle, preco2 = precoTocado))
                    rascunhoAtual = null
                    ferramentaAtiva = FerramentaEstudoGrafico.NAVEGAR
                    onEstadoMudou()
                }
                return true
            }
        }
        return true
    }

    fun desenharEstudosNoCanvas(
        canvas: Canvas,
        simbolo: String,
        startIdx: Int,
        endIdx: Int,
        minPreco: Double,
        maxPreco: Double,
        opens: List<Double>,
        highs: List<Double>,
        lows: List<Double>,
        closes: List<Double>,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float
    ) {
        if (maxPreco <= minPreco || endIdx <= startIdx) return
        val chartW = right - left
        val chartH = bottom - top
        val visCount = (endIdx - startIdx).coerceAtLeast(1)

        fun idxParaX(idx: Int): Float = left + ((idx - startIdx + 0.5f) / visCount) * chartW
        fun precoParaY(p: Double): Float = bottom - (((p - minPreco) / (maxPreco - minPreco)).toFloat() * chartH)

        val todos = (estudosPorAtivo[simbolo.uppercase()].orEmpty()) + listOfNotNull(rascunhoAtual)
        for (est in todos) {
            val cor = try { Color.parseColor(est.corHex) } catch (_: Exception) { Color.CYAN }
            paintLinha.color = cor
            paintLinha.strokeWidth = 2.6f
            paintLinha.pathEffect = null

            val x1 = idxParaX(est.idx1)
            val y1 = precoParaY(est.preco1).coerceIn(top, bottom)
            val x2 = idxParaX(est.idx2)
            val y2 = precoParaY(est.preco2).coerceIn(top, bottom)

            when (est.tipo) {
                FerramentaEstudoGrafico.LINHA_HORIZONTAL -> {
                    canvas.drawLine(left, y1, right, y1, paintLinha)
                    paintTexto.textSize = 22f; paintTexto.color = cor
                    canvas.drawText(formatPreco(est.preco1), right - 130f, y1 - 6f, paintTexto)
                }
                FerramentaEstudoGrafico.LINHA_TENDENCIA -> {
                    canvas.drawLine(x1, y1, x2, y2, paintLinha)
                    desenharAlca(canvas, x1, y1, cor)
                    desenharAlca(canvas, x2, y2, cor)
                }
                FerramentaEstudoGrafico.RETANGULO_ZONA -> {
                    val rLeft = min(x1, x2); val rRight = max(x1, x2)
                    val rTop = min(y1, y2); val rBot = max(y1, y2)
                    paintFill.color = Color.argb(42, Color.red(cor), Color.green(cor), Color.blue(cor))
                    canvas.drawRect(rLeft, rTop, rRight, rBot, paintFill)
                    canvas.drawRect(rLeft, rTop, rRight, rBot, paintLinha)
                    desenharAlca(canvas, x1, y1, cor); desenharAlca(canvas, x2, y2, cor)
                }
                FerramentaEstudoGrafico.FIBONACCI -> {
                    val xMin = min(x1, x2).coerceAtLeast(left)
                    val xMax = max(x1, x2).coerceAtMost(right)
                    val niveis = listOf(0.0, 0.236, 0.382, 0.5, 0.618, 0.786, 1.0)
                    val diff = est.preco2 - est.preco1
                    for (nv in niveis) {
                        val pNv = est.preco1 + diff * nv
                        val yNv = precoParaY(pNv).coerceIn(top, bottom)
                        paintLinha.strokeWidth = if (nv == 0.5 || nv == 0.618) 2.6f else 1.5f
                        canvas.drawLine(xMin, yNv, xMax, yNv, paintLinha)
                        paintTexto.textSize = 20f; paintTexto.color = cor
                        canvas.drawText("${"%.1f".format(nv * 100)}%", xMin + 6f, yNv - 4f, paintTexto)
                    }
                    paintLinha.strokeWidth = 2.6f
                }
                else -> {}
            }
        }

        if (ferramentaAtiva == FerramentaEstudoGrafico.MIRA_OHLC && miraIdx in closes.indices) {
            val mx = idxParaX(miraIdx).coerceIn(left, right)
            val my = precoParaY(miraPreco).coerceIn(top, bottom)
            paintLinha.color = Color.argb(170, 226, 232, 240)
            paintLinha.strokeWidth = 1.6f
            paintLinha.pathEffect = DashPathEffect(floatArrayOf(10f, 8f), 0f)
            canvas.drawLine(mx, top, mx, bottom, paintLinha)
            canvas.drawLine(left, my, right, my, paintLinha)
            paintLinha.pathEffect = null

            val o = opens.getOrElse(miraIdx) { closes[miraIdx] }
            val h = highs.getOrElse(miraIdx) { closes[miraIdx] }
            val l = lows.getOrElse(miraIdx) { closes[miraIdx] }
            val c = closes[miraIdx]
            val fmt = if (kotlin.math.abs(c) >= 100.0) "%.2f" else "%.5f"
            val info = "O:${fmt.format(o)} H:${fmt.format(h)} L:${fmt.format(l)} C:${fmt.format(c)}"
            paintFill.color = Color.argb(215, 10, 16, 29)
            val tw = paintTexto.apply { textSize = 22f }.measureText(info)
            canvas.drawRoundRect(RectF(left + 8f, top + 8f, left + 18f + tw, top + 42f), 8f, 8f, paintFill)
            paintTexto.color = Color.parseColor("#00E5FF")
            canvas.drawText(info, left + 14f, top + 32f, paintTexto)
        }
    }

    private fun desenharAlca(canvas: Canvas, x: Float, y: Float, cor: Int) {
        paintAlca.color = Color.WHITE; canvas.drawCircle(x, y, 9f, paintAlca)
        paintAlca.color = cor; canvas.drawCircle(x, y, 6f, paintAlca)
    }

    private fun formatPreco(p: Double): String = if (kotlin.math.abs(p) >= 100) "%.2f".format(p) else "%.5f".format(p)
}
