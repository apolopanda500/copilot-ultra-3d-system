package com.seuprojeto.copilot.ui.design

import android.content.Context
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
    FIBONACCI("FIBO", "Fibo", true),
    CANAL_PARALELO("CHANNEL", "Canal", true),
    REGUA("RULER", "Régua", true)
}

data class EstudoDesenhado(
    val id: String = "EST_${System.nanoTime()}",
    val tipo: FerramentaEstudoGrafico,
    var idx1: Int,
    var preco1: Double,
    var idx2: Int,
    var preco2: Double,
    var corHex: String = "#00E5FF",
    var espessura: Float = 2.8f
)

private enum class HandleEstudo { NENHUM, P1, P2, CORPO }

object ChartInteractiveDrawingToolsEngine {

    var ferramentaAtiva: FerramentaEstudoGrafico = FerramentaEstudoGrafico.NAVEGAR
    var corDesenhoAtual: String = "#00E5FF"
    var snapMagneticoAtivo: Boolean = true

    private val estudosPorAtivo = mutableMapOf<String, MutableList<EstudoDesenhado>>()
    private var rascunhoAtual: EstudoDesenhado? = null
    private var miraIdx: Int = -1
    private var miraPreco: Double = 0.0

    private var selecionadoSimbolo: String = ""
    private var selecionadoIndex: Int = -1
    private var handleAtivo: HandleEstudo = HandleEstudo.NENHUM
    private var dragUltimoIdx: Int = 0
    private var dragUltimoPreco: Double = 0.0

    private val paintLinha = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2.6f; strokeCap = Paint.Cap.ROUND }
    private val paintFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val paintAlca = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val paintTexto = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 24f; typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) }
    private val paintSel = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1.5f; color = Color.WHITE; pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f) }

    fun isModoEstudoTravado(): Boolean = ferramentaAtiva != FerramentaEstudoGrafico.NAVEGAR
    fun temSelecao(): Boolean = selecionadoIndex >= 0
    fun limparSelecao() { selecionadoIndex = -1; handleAtivo = HandleEstudo.NENHUM }

    fun listarEstudosDoAtivo(simbolo: String): List<EstudoDesenhado> = estudosPorAtivo[simbolo.uppercase()]?.toList().orEmpty()

    fun desfazerUltimoEstudo(simbolo: String) {
        val lista = estudosPorAtivo[simbolo.uppercase()] ?: return
        if (lista.isNotEmpty()) lista.removeAt(lista.lastIndex)
        rascunhoAtual = null
        limparSelecao()
    }

    /** Remove um estudo individual pelo índice atual (lista já re-renderiza depois). */
    fun removerEstudo(simbolo: String, index: Int) {
        val chave = simbolo.uppercase()
        val lista = estudosPorAtivo[chave] ?: return
        if (index !in lista.indices) return
        lista.removeAt(index)
        rascunhoAtual = null
        if (selecionadoSimbolo == chave || selecionadoSimbolo == simbolo.uppercase()) {
            limparSelecao()
        }
        if (lista.isEmpty()) estudosPorAtivo.remove(chave)
    }

    /** Remove um estudo individual pelo id interno, robusto contra re-ordenação. */
    fun removerEstudoPorId(simbolo: String, id: String) {
        val chave = simbolo.uppercase()
        val lista = estudosPorAtivo[chave] ?: return
        val idx = lista.indexOfFirst { it.id == id }
        if (idx < 0) return
        lista.removeAt(idx)
        rascunhoAtual = null
        if (selecionadoSimbolo == chave) limparSelecao()
        if (lista.isEmpty()) estudosPorAtivo.remove(chave)
    }

    fun limparEstudosDoAtivo(simbolo: String) {
        estudosPorAtivo[simbolo.uppercase()]?.clear()
        rascunhoAtual = null
        miraIdx = -1
        limparSelecao()
    }

    fun excluirSelecionado(simbolo: String) {
        val chave = simbolo.uppercase()
        val lista = estudosPorAtivo[chave] ?: return
        if (selecionadoIndex in lista.indices) lista.removeAt(selecionadoIndex)
        limparSelecao()
    }

    fun ciclarCorSelecionado(simbolo: String) {
        val lista = estudosPorAtivo[simbolo.uppercase()] ?: return
        val est = lista.getOrNull(selecionadoIndex) ?: return
        val cores = listOf("#00E5FF", "#FF5252", "#00E676", "#FACC15", "#A855F7", "#FFFFFF")
        val idx = (cores.indexOf(est.corHex.uppercase()).let { if (it < 0) 0 else it } + 1) % cores.size
        est.corHex = cores[idx]
    }

    /** Estudo atualmente selecionado para edição (cor/exclusão) na barra do gráfico. */
    fun obterEstudoSelecionado(simbolo: String): EstudoDesenhado? =
        estudosPorAtivo[simbolo.uppercase()]?.getOrNull(selecionadoIndex)

    fun selecionadoId(simbolo: String): String? = obterEstudoSelecionado(simbolo)?.id

    fun alternarEspessuraEstudoSelecionado(simbolo: String): Boolean {
        val est = obterEstudoSelecionado(simbolo) ?: return false
        est.espessura = when {
            est.espessura < 2.2f -> 2.8f
            est.espessura < 3.8f -> 4.5f
            else -> 1.6f
        }
        return true
    }

    fun clonarEstudoSelecionado(simbolo: String, offsetPreco: Double): Boolean {
        val chave = simbolo.uppercase()
        val lista = estudosPorAtivo[chave] ?: return false
        val atual = obterEstudoSelecionado(simbolo) ?: return false
        val clone = atual.copy(
            id = "EST_${System.nanoTime()}",
            preco1 = atual.preco1 - offsetPreco,
            preco2 = atual.preco2 - offsetPreco
        )
        lista.add(clone)
        selecionadoIndex = lista.lastIndex
        return true
    }

    fun excluirEstudoSelecionado(simbolo: String): Boolean {
        val chave = simbolo.uppercase()
        val lista = estudosPorAtivo[chave] ?: return false
        if (selecionadoIndex !in lista.indices) return false
        lista.removeAt(selecionadoIndex)
        limparSelecao()
        return true
    }

    /** Diálogo numérico para digitar o preço exato do estudo selecionado. */
    fun abrirEditorPrecoExato(context: Context, simbolo: String, onAtualizado: () -> Unit) {
        val est = obterEstudoSelecionado(simbolo) ?: return
        val edt = android.widget.EditText(context).apply {
            setText(if (est.preco1 >= 100.0) "%.2f".format(est.preco1) else "%.5f".format(est.preco1))
            hint = "Preço exato (ex: 98500.00)"
        }
        android.app.AlertDialog.Builder(context)
            .setTitle("Editar Preço Exato · ${est.tipo.nome}")
            .setView(edt)
            .setPositiveButton("Aplicar") { _, _ ->
                val novo = edt.text.toString().replace(",", ".").toDoubleOrNull()
                if (novo != null && novo > 0.0) {
                    val delta = novo - est.preco1
                    est.preco1 = novo
                    est.preco2 += delta
                    onAtualizado()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    /** Ponto de toque atual (para lupa de precisão durante arraste). */
    var ultimoToqueX: Float = -1f
    var ultimoToqueY: Float = -1f
    var arrastandoEstudo: Boolean = false

    private fun mapTouch(
        event: MotionEvent,
        startIdx: Int,
        endIdx: Int,
        minPreco: Double,
        maxPreco: Double,
        highs: List<Double>,
        lows: List<Double>,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float
    ): Pair<Int, Double> {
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
        return idxCandle to precoTocado
    }

    private fun idxParaX(idx: Int, startIdx: Int, visCount: Int, left: Float, chartW: Float): Float =
        left + ((idx - startIdx + 0.5f) / visCount) * chartW
    private fun precoParaY(p: Double, minPreco: Double, maxPreco: Double, top: Float, chartH: Float): Float =
        (top + chartH) - (((p - minPreco) / (maxPreco - minPreco)).toFloat() * chartH)

    private fun hitHandle(x: Float, y: Float, hx: Float, hy: Float, r: Float = 28f): Boolean =
        abs(x - hx) <= r && abs(y - hy) <= r

    private fun distSegmento(px: Float, py: Float, ax: Float, ay: Float, bx: Float, by: Float): Float {
        val dx = bx - ax; val dy = by - ay
        val len2 = dx * dx + dy * dy
        val t = if (len2 == 0f) 0f else (((px - ax) * dx + (py - ay) * dy) / len2).coerceIn(0f, 1f)
        val cx = ax + t * dx; val cy = ay + t * dy
        return kotlin.math.hypot((px - cx).toDouble(), (py - cy).toDouble()).toFloat()
    }

    private fun encontrarHit(
        lista: List<EstudoDesenhado>, x: Float, y: Float,
        startIdx: Int, visCount: Int, minPreco: Double, maxPreco: Double,
        left: Float, top: Float, chartW: Float, chartH: Float
    ): Pair<Int, HandleEstudo> {
        for (i in lista.indices.reversed()) {
            val e = lista[i]
            val x1 = idxParaX(e.idx1, startIdx, visCount, left, chartW)
            val y1 = precoParaY(e.preco1, minPreco, maxPreco, top, chartH)
            val x2 = idxParaX(e.idx2, startIdx, visCount, left, chartW)
            val y2 = precoParaY(e.preco2, minPreco, maxPreco, top, chartH)
            when (e.tipo) {
                FerramentaEstudoGrafico.LINHA_HORIZONTAL -> {
                    if (abs(y - y1) <= 24f) return i to HandleEstudo.CORPO
                }
                FerramentaEstudoGrafico.LINHA_TENDENCIA,
                FerramentaEstudoGrafico.FIBONACCI,
                FerramentaEstudoGrafico.CANAL_PARALELO -> {
                    if (hitHandle(x, y, x1, y1)) return i to HandleEstudo.P1
                    if (hitHandle(x, y, x2, y2)) return i to HandleEstudo.P2
                    if (distSegmento(x, y, x1, y1, x2, y2) <= 24f) return i to HandleEstudo.CORPO
                }
                FerramentaEstudoGrafico.RETANGULO_ZONA,
                FerramentaEstudoGrafico.REGUA -> {
                    if (hitHandle(x, y, x1, y1)) return i to HandleEstudo.P1
                    if (hitHandle(x, y, x2, y2)) return i to HandleEstudo.P2
                    val l = min(x1, x2); val r = max(x1, x2); val t = min(y1, y2); val b = max(y1, y2)
                    if (x in (l - 18f)..(r + 18f) && y in (t - 18f)..(b + 18f)) return i to HandleEstudo.CORPO
                }
                else -> {}
            }
        }
        return -1 to HandleEstudo.NENHUM
    }

    /** Tenta selecionar/arrastar estudo existente em modo NAVEGAR. Retorna true se consumiu o toque. */
    fun processarToqueSelecaoOuEdicao(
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
        val chave = simbolo.uppercase()
        val lista = estudosPorAtivo[chave] ?: return false
        if (maxPreco <= minPreco || endIdx <= startIdx) return false
        val chartW = (right - left).coerceAtLeast(1f)
        val chartH = (bottom - top).coerceAtLeast(1f)
        val visCount = (endIdx - startIdx).coerceAtLeast(1)
        val (idxCandle, precoTocado) = mapTouch(event, startIdx, endIdx, minPreco, maxPreco, highs, lows, left, top, right, bottom)
        ultimoToqueX = event.x
        ultimoToqueY = event.y

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val (hitIdx, hitHandle) = encontrarHit(lista, event.x, event.y, startIdx, visCount, minPreco, maxPreco, left, top, chartW, chartH)
                if (hitIdx >= 0) {
                    selecionadoSimbolo = chave
                    selecionadoIndex = hitIdx
                    handleAtivo = hitHandle
                    arrastandoEstudo = hitHandle != HandleEstudo.NENHUM
                    dragUltimoIdx = idxCandle
                    dragUltimoPreco = precoTocado
                    onEstadoMudou()
                    return true
                } else {
                    if (selecionadoIndex >= 0) { limparSelecao(); onEstadoMudou() }
                    return false
                }
            }
            MotionEvent.ACTION_MOVE -> {
                val est = lista.getOrNull(selecionadoIndex) ?: return false
                if (handleAtivo == HandleEstudo.NENHUM) return false
                val dIdx = idxCandle - dragUltimoIdx
                val dPreco = precoTocado - dragUltimoPreco
                when (handleAtivo) {
                    HandleEstudo.P1 -> { est.idx1 = idxCandle; est.preco1 = precoTocado }
                    HandleEstudo.P2 -> { est.idx2 = idxCandle; est.preco2 = precoTocado }
                    HandleEstudo.CORPO -> {
                        est.idx1 += dIdx; est.idx2 += dIdx
                        est.preco1 += dPreco; est.preco2 += dPreco
                    }
                    HandleEstudo.NENHUM -> {}
                }
                dragUltimoIdx = idxCandle
                dragUltimoPreco = precoTocado
                onEstadoMudou()
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (handleAtivo != HandleEstudo.NENHUM) {
                    handleAtivo = HandleEstudo.NENHUM
                    arrastandoEstudo = false
                    onEstadoMudou()
                    return true
                }
            }
        }
        return false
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
        if (ferramentaAtiva == FerramentaEstudoGrafico.NAVEGAR) {
            return processarToqueSelecaoOuEdicao(event, simbolo, startIdx, endIdx, minPreco, maxPreco, highs, lows, left, top, right, bottom, onEstadoMudou)
        }
        if (maxPreco <= minPreco || endIdx <= startIdx) return false
        val (idxCandle, precoTocado) = mapTouch(event, startIdx, endIdx, minPreco, maxPreco, highs, lows, left, top, right, bottom)

        if (ferramentaAtiva == FerramentaEstudoGrafico.MIRA_OHLC) {
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> { miraIdx = idxCandle; miraPreco = precoTocado; onEstadoMudou() }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { onEstadoMudou() }
            }
            return true
        }

        val chave = simbolo.uppercase()
        val lista = estudosPorAtivo.getOrPut(chave) { mutableListOf() }

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (!ferramentaAtiva.exigeDoisPontos) {
                    lista.add(EstudoDesenhado(tipo = FerramentaEstudoGrafico.LINHA_HORIZONTAL, idx1 = idxCandle, preco1 = precoTocado, idx2 = idxCandle, preco2 = precoTocado, corHex = corDesenhoAtual))
                    selecionadoSimbolo = chave; selecionadoIndex = lista.lastIndex
                    ferramentaAtiva = FerramentaEstudoGrafico.NAVEGAR
                    onEstadoMudou()
                } else {
                    rascunhoAtual = EstudoDesenhado(tipo = ferramentaAtiva, idx1 = idxCandle, preco1 = precoTocado, idx2 = idxCandle, preco2 = precoTocado, corHex = corDesenhoAtual)
                    onEstadoMudou()
                }
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                rascunhoAtual?.let { r -> r.idx2 = idxCandle; r.preco2 = precoTocado; onEstadoMudou() }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                rascunhoAtual?.let { r ->
                    r.idx2 = idxCandle; r.preco2 = precoTocado
                    lista.add(r)
                    selecionadoSimbolo = chave; selecionadoIndex = lista.lastIndex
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

        fun xOf(idx: Int): Float = idxParaX(idx, startIdx, visCount, left, chartW)
        fun yOf(p: Double): Float = precoParaY(p, minPreco, maxPreco, top, chartH).coerceIn(top, bottom)

        val chave = simbolo.uppercase()
        val lista = estudosPorAtivo[chave].orEmpty()
        val todos = lista + listOfNotNull(rascunhoAtual)
        for ((i, est) in todos.withIndex()) {
            val cor = try { Color.parseColor(est.corHex) } catch (_: Exception) { Color.CYAN }
            val sel = (est !== rascunhoAtual && i == selecionadoIndex && selecionadoSimbolo == chave)
            paintLinha.color = cor
            paintLinha.strokeWidth = if (sel) (est.espessura + 0.8f) else est.espessura
            paintLinha.pathEffect = null

            val x1 = xOf(est.idx1); val y1 = yOf(est.preco1)
            val x2 = xOf(est.idx2); val y2 = yOf(est.preco2)

            when (est.tipo) {
                FerramentaEstudoGrafico.LINHA_HORIZONTAL -> {
                    canvas.drawLine(left, y1, right, y1, paintLinha)
                    paintTexto.textSize = 22f; paintTexto.color = cor
                    canvas.drawText(formatPreco(est.preco1), right - 130f, y1 - 6f, paintTexto)
                    if (sel) { desenharAlca(canvas, left + 18f, y1, cor); desenharAlca(canvas, right - 18f, y1, cor) }
                }
                FerramentaEstudoGrafico.LINHA_TENDENCIA -> {
                    canvas.drawLine(x1, y1, x2, y2, paintLinha)
                    if (sel) { canvas.drawLine(x1, y1, x2, y2, paintSel) }
                    desenharAlca(canvas, x1, y1, cor); desenharAlca(canvas, x2, y2, cor)
                }
                FerramentaEstudoGrafico.RETANGULO_ZONA -> {
                    val rLeft = min(x1, x2); val rRight = max(x1, x2)
                    val rTop = min(y1, y2); val rBot = max(y1, y2)
                    paintFill.color = Color.argb(if (sel) 58 else 42, Color.red(cor), Color.green(cor), Color.blue(cor))
                    canvas.drawRect(rLeft, rTop, rRight, rBot, paintFill)
                    canvas.drawRect(rLeft, rTop, rRight, rBot, paintLinha)
                    if (sel) canvas.drawRect(rLeft, rTop, rRight, rBot, paintSel)
                    desenharAlca(canvas, x1, y1, cor); desenharAlca(canvas, x2, y2, cor)
                }
                FerramentaEstudoGrafico.FIBONACCI -> {
                    val xMin = min(x1, x2).coerceAtLeast(left)
                    val xMax = max(x1, x2).coerceAtMost(right)
                    val niveis = listOf(0.0, 0.236, 0.382, 0.5, 0.618, 0.786, 1.0)
                    val diff = est.preco2 - est.preco1
                    for (nv in niveis) {
                        val pNv = est.preco1 + diff * nv
                        val yNv = yOf(pNv)
                        paintLinha.color = cor
                        paintLinha.strokeWidth = if (nv == 0.5 || nv == 0.618) 2.6f else 1.5f
                        canvas.drawLine(xMin, yNv, xMax, yNv, paintLinha)
                        paintTexto.textSize = 20f; paintTexto.color = cor
                        canvas.drawText("${"%.1f".format(nv * 100)}%", xMin + 6f, yNv - 4f, paintTexto)
                    }
                    paintLinha.strokeWidth = if (sel) (est.espessura + 0.8f) else est.espessura
                    if (sel) {
                        paintSel.color = Color.WHITE
                        canvas.drawRect(xMin, min(y1, y2), xMax, max(y1, y2), paintSel)
                    }
                    desenharAlca(canvas, x1, y1, cor); desenharAlca(canvas, x2, y2, cor)
                }
                FerramentaEstudoGrafico.CANAL_PARALELO -> {
                    val offset = 48f
                    canvas.drawLine(x1, y1, x2, y2, paintLinha)
                    canvas.drawLine(x1, (y1 + offset).coerceIn(top, bottom), x2, (y2 + offset).coerceIn(top, bottom), paintLinha)
                    paintFill.color = Color.argb(30, Color.red(cor), Color.green(cor), Color.blue(cor))
                    val path = Path().apply {
                        moveTo(x1, y1); lineTo(x2, y2)
                        lineTo(x2, (y2 + offset).coerceIn(top, bottom))
                        lineTo(x1, (y1 + offset).coerceIn(top, bottom)); close()
                    }
                    canvas.drawPath(path, paintFill)
                    if (sel) {
                        desenharAlcaGrande(canvas, x1, y1, cor)
                        desenharAlcaGrande(canvas, x2, y2, cor)
                    }
                }
                FerramentaEstudoGrafico.REGUA -> {
                    paintFill.color = Color.argb(48, Color.red(cor), Color.green(cor), Color.blue(cor))
                    canvas.drawRect(min(x1, x2), min(y1, y2), max(x1, x2), max(y1, y2), paintFill)
                    paintSel.color = cor
                    canvas.drawRect(min(x1, x2), min(y1, y2), max(x1, x2), max(y1, y2), paintSel)
                    val delta = est.preco2 - est.preco1
                    val pct = if (est.preco1 != 0.0) (delta / est.preco1) * 100.0 else 0.0
                    val velas = kotlin.math.abs(est.idx2 - est.idx1) + 1
                    val info = "${if (delta >= 0) "+" else ""}%.2f (%.2f%%) · ${velas}v".format(delta, pct)
                    paintFill.color = Color.argb(215, 10, 16, 29)
                    canvas.drawRoundRect(RectF(min(x1, x2) + 4f, min(y1, y2) - 34f, min(x1, x2) + 300f, min(y1, y2) - 4f), 6f, 6f, paintFill)
                    paintTexto.textSize = 19f; paintTexto.color = Color.WHITE
                    canvas.drawText(info, min(x1, x2) + 12f, min(y1, y2) - 11f, paintTexto)
                    desenharAlca(canvas, x1, y1, cor); desenharAlca(canvas, x2, y2, cor)
                }
                else -> {}
            }
        }

        if (ferramentaAtiva == FerramentaEstudoGrafico.MIRA_OHLC && miraIdx in closes.indices) {
            val mx = xOf(miraIdx).coerceIn(left, right)
            val my = yOf(miraPreco)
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

    private fun desenharAlcaGrande(canvas: Canvas, x: Float, y: Float, cor: Int) {
        paintAlca.color = Color.argb(70, Color.red(cor), Color.green(cor), Color.blue(cor))
        canvas.drawCircle(x, y, 22f, paintAlca)
        paintAlca.color = Color.WHITE; canvas.drawCircle(x, y, 12f, paintAlca)
        paintAlca.color = cor; canvas.drawCircle(x, y, 8f, paintAlca)
    }

    private fun desenharAlca(canvas: Canvas, x: Float, y: Float, cor: Int) {
        paintAlca.color = Color.WHITE; canvas.drawCircle(x, y, 9f, paintAlca)
        paintAlca.color = cor; canvas.drawCircle(x, y, 6f, paintAlca)
    }

    private fun formatPreco(p: Double): String = if (kotlin.math.abs(p) >= 100) "%.2f".format(p) else "%.5f".format(p)
}
