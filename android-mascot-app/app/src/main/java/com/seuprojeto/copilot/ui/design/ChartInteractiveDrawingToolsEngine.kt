package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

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
    var snapMagneticoAtivo: Boolean = false // Livre por padrão para ângulos exatos (30°, 45°, 60°)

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
    private val rectTmp = RectF()
    private val canalPathTmp = Path()

    fun isModoEstudoTravado(): Boolean = ferramentaAtiva != FerramentaEstudoGrafico.NAVEGAR
    fun temSelecao(): Boolean = selecionadoIndex >= 0
    fun limparSelecao() {
        selecionadoIndex = -1
        handleAtivo = HandleEstudo.NENHUM
        arrastandoEstudo = false
    }

    fun listarEstudosDoAtivo(simbolo: String): List<EstudoDesenhado> = estudosPorAtivo[simbolo.uppercase(Locale.US)]?.toList().orEmpty()

    fun desfazerUltimoEstudo(simbolo: String) {
        val lista = estudosPorAtivo[simbolo.uppercase(Locale.US)] ?: return
        if (lista.isNotEmpty()) lista.removeAt(lista.lastIndex)
        rascunhoAtual = null
        limparSelecao()
    }

    fun removerEstudo(simbolo: String, index: Int) {
        val chave = simbolo.uppercase(Locale.US)
        val lista = estudosPorAtivo[chave] ?: return
        if (index !in lista.indices) return
        lista.removeAt(index)
        rascunhoAtual = null
        if (selecionadoSimbolo == chave) limparSelecao()
        if (lista.isEmpty()) estudosPorAtivo.remove(chave)
    }

    fun removerEstudoPorId(simbolo: String, id: String) {
        val chave = simbolo.uppercase(Locale.US)
        val lista = estudosPorAtivo[chave] ?: return
        val idx = lista.indexOfFirst { it.id == id }
        if (idx < 0) return
        lista.removeAt(idx)
        rascunhoAtual = null
        if (selecionadoSimbolo == chave) limparSelecao()
        if (lista.isEmpty()) estudosPorAtivo.remove(chave)
    }

    fun limparEstudosDoAtivo(simbolo: String) {
        estudosPorAtivo[simbolo.uppercase(Locale.US)]?.clear()
        rascunhoAtual = null
        miraIdx = -1
        limparSelecao()
    }

    fun excluirSelecionado(simbolo: String) {
        val chave = simbolo.uppercase(Locale.US)
        val lista = estudosPorAtivo[chave] ?: return
        if (selecionadoIndex in lista.indices) lista.removeAt(selecionadoIndex)
        limparSelecao()
    }

    fun ciclarCorSelecionado(simbolo: String) {
        val lista = estudosPorAtivo[simbolo.uppercase(Locale.US)] ?: return
        val est = lista.getOrNull(selecionadoIndex) ?: return
        val cores = listOf("#00E5FF", "#FF5252", "#00E676", "#FACC15", "#A855F7", "#FFFFFF")
        val idx = (cores.indexOf(est.corHex.uppercase(Locale.US)).let { if (it < 0) 0 else it } + 1) % cores.size
        est.corHex = cores[idx]
    }

    fun obterEstudoSelecionado(simbolo: String): EstudoDesenhado? =
        estudosPorAtivo[simbolo.uppercase(Locale.US)]?.getOrNull(selecionadoIndex)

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
        val chave = simbolo.uppercase(Locale.US)
        val lista = estudosPorAtivo[chave] ?: return false
        val atual = obterEstudoSelecionado(simbolo) ?: return false
        val delta = if (offsetPreco != 0.0) offsetPreco else abs(atual.preco1 * 0.002).coerceAtLeast(0.0005)
        val clone = atual.copy(
            id = "EST_${System.nanoTime()}",
            idx1 = atual.idx1 + 2,
            idx2 = atual.idx2 + 2,
            preco1 = atual.preco1 - delta,
            preco2 = atual.preco2 - delta
        )
        lista.add(clone)
        selecionadoSimbolo = chave
        selecionadoIndex = lista.lastIndex
        return true
    }

    fun excluirEstudoSelecionado(simbolo: String): Boolean {
        val chave = simbolo.uppercase(Locale.US)
        val lista = estudosPorAtivo[chave] ?: return false
        if (selecionadoIndex !in lista.indices) return false
        lista.removeAt(selecionadoIndex)
        limparSelecao()
        return true
    }

    /** Plota automaticamente Suporte, Resistência e Linha de Tendência reais a partir dos candles. */
    fun criarSetupAutomatico(
        simbolo: String,
        highs: List<Double>,
        lows: List<Double>,
        closes: List<Double>
    ): String {
        val n = minOf(highs.size, lows.size, closes.size)
        if (n < 10) return "Aguardando candles para gerar setup."
        val chave = simbolo.uppercase(Locale.US)
        val lista = estudosPorAtivo.getOrPut(chave) { mutableListOf() }
        val ini = (n - 40).coerceAtLeast(0)
        var maxIdx = ini
        var minIdx = ini
        for (i in ini until n) {
            if (highs[i] > highs[maxIdx]) maxIdx = i
            if (lows[i] < lows[minIdx]) minIdx = i
        }
        val res = highs[maxIdx]
        val sup = lows[minIdx]
        lista.add(EstudoDesenhado(tipo = FerramentaEstudoGrafico.LINHA_HORIZONTAL, idx1 = maxIdx, preco1 = res, idx2 = n - 1, preco2 = res, corHex = "#FF5252"))
        lista.add(EstudoDesenhado(tipo = FerramentaEstudoGrafico.LINHA_HORIZONTAL, idx1 = minIdx, preco1 = sup, idx2 = n - 1, preco2 = sup, corHex = "#00E676"))
        lista.add(EstudoDesenhado(tipo = FerramentaEstudoGrafico.LINHA_TENDENCIA, idx1 = minIdx, preco1 = sup, idx2 = n + 6, preco2 = closes.last(), corHex = "#00E5FF"))
        selecionadoSimbolo = chave
        selecionadoIndex = lista.lastIndex
        return "Setup plotado: Resistência ${formatPreco(res)} · Suporte ${formatPreco(sup)} · LTA."
    }

    fun abrirEditorPrecoExato(context: Context, simbolo: String, onAtualizado: () -> Unit) {
        val est = obterEstudoSelecionado(simbolo) ?: return
        val edt = android.widget.EditText(context).apply {
            setText(if (est.preco1 >= 100.0) String.format(Locale.US, "%.2f", est.preco1) else String.format(Locale.US, "%.5f", est.preco1))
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

    var ultimoToqueX: Float = -1f
    var ultimoToqueY: Float = -1f
    var arrastandoEstudo: Boolean = false

    /**
     * Mapeamento 100% livre (360°, qualquer largura/altura):
     * Não prende X em `0..highs.lastIndex` nem Y em `minPreco..maxPreco`,
     * permitindo inclinar linhas em 60°/85° e estender para o futuro ou fora da janela.
     */
    private fun mapTouchLivre(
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
        val idxLivre = startIdx + (((event.x - left) / chartW) * visCount).roundToInt()
        var precoLivre = (maxPreco - (((event.y - top) / chartH) * (maxPreco - minPreco)))
            .coerceAtLeast(0.0000001)
        if (snapMagneticoAtivo && handleAtivo != HandleEstudo.CORPO &&
            idxLivre in highs.indices && idxLivre in lows.indices
        ) {
            val yHigh = bottom - (((highs[idxLivre] - minPreco) / (maxPreco - minPreco)).toFloat() * chartH)
            val yLow = bottom - (((lows[idxLivre] - minPreco) / (maxPreco - minPreco)).toFloat() * chartH)
            if (abs(event.y - yHigh) < 20f) precoLivre = highs[idxLivre]
            else if (abs(event.y - yLow) < 20f) precoLivre = lows[idxLivre]
        }
        return idxLivre to precoLivre
    }

    private fun idxParaX(idx: Int, startIdx: Int, visCount: Int, left: Float, chartW: Float): Float =
        left + ((idx - startIdx + 0.5f) / visCount) * chartW

    private fun precoParaY(p: Double, minPreco: Double, maxPreco: Double, top: Float, chartH: Float): Float =
        (top + chartH) - (((p - minPreco) / (maxPreco - minPreco)).toFloat() * chartH)

    private fun hitHandle(x: Float, y: Float, hx: Float, hy: Float, r: Float = 36f): Boolean =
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
        // 1º: Prioridade absoluta às alças das pontas (P1 / P2) para girar ângulos livres
        for (i in lista.indices.reversed()) {
            val e = lista[i]
            val x1 = idxParaX(e.idx1, startIdx, visCount, left, chartW)
            val y1 = precoParaY(e.preco1, minPreco, maxPreco, top, chartH)
            val x2 = idxParaX(e.idx2, startIdx, visCount, left, chartW)
            val y2 = precoParaY(e.preco2, minPreco, maxPreco, top, chartH)
            if (e.tipo != FerramentaEstudoGrafico.LINHA_HORIZONTAL) {
                if (hitHandle(x, y, x1, y1)) return i to HandleEstudo.P1
                if (hitHandle(x, y, x2, y2)) return i to HandleEstudo.P2
            }
        }
        // 2º: Corpo da linha/caixa apenas se tocou bem em cima (16px) — nunca rouba o pan do gráfico!
        for (i in lista.indices.reversed()) {
            val e = lista[i]
            val x1 = idxParaX(e.idx1, startIdx, visCount, left, chartW)
            val y1 = precoParaY(e.preco1, minPreco, maxPreco, top, chartH)
            val x2 = idxParaX(e.idx2, startIdx, visCount, left, chartW)
            val y2 = precoParaY(e.preco2, minPreco, maxPreco, top, chartH)
            when (e.tipo) {
                FerramentaEstudoGrafico.LINHA_HORIZONTAL -> {
                    if (abs(y - y1) <= 16f) return i to HandleEstudo.CORPO
                }
                FerramentaEstudoGrafico.LINHA_TENDENCIA,
                FerramentaEstudoGrafico.FIBONACCI,
                FerramentaEstudoGrafico.CANAL_PARALELO -> {
                    if (distSegmento(x, y, x1, y1, x2, y2) <= 16f) return i to HandleEstudo.CORPO
                }
                FerramentaEstudoGrafico.RETANGULO_ZONA,
                FerramentaEstudoGrafico.REGUA -> {
                    val l = min(x1, x2); val r = max(x1, x2); val t = min(y1, y2); val b = max(y1, y2)
                    val naBorda = (x in (l - 14f)..(r + 14f) && (abs(y - t) <= 14f || abs(y - b) <= 14f)) ||
                        (y in (t - 14f)..(b + 14f) && (abs(x - l) <= 14f || abs(x - r) <= 14f))
                    if (naBorda) return i to HandleEstudo.CORPO
                }
                else -> {}
            }
        }
        return -1 to HandleEstudo.NENHUM
    }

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
        val chave = simbolo.uppercase(Locale.US)
        val lista = estudosPorAtivo[chave] ?: return false
        if (maxPreco <= minPreco || endIdx <= startIdx) return false
        // Pinch (2º dedo): aborta imediatamente qualquer arrasto de estudo para não arrastar linhas junto com o zoom
        if (event.actionMasked == MotionEvent.ACTION_POINTER_DOWN || event.pointerCount >= 2) {
            if (handleAtivo != HandleEstudo.NENHUM || arrastandoEstudo) {
                handleAtivo = HandleEstudo.NENHUM
                arrastandoEstudo = false
                onEstadoMudou()
            }
            return false
        }
        val chartW = (right - left).coerceAtLeast(1f)
        val chartH = (bottom - top).coerceAtLeast(1f)
        val visCount = (endIdx - startIdx).coerceAtLeast(1)
        val (idxLivre, precoLivre) = mapTouchLivre(event, startIdx, endIdx, minPreco, maxPreco, highs, lows, left, top, right, bottom)
        ultimoToqueX = event.x
        ultimoToqueY = event.y

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                handleAtivo = HandleEstudo.NENHUM
                arrastandoEstudo = false
                val (hitIdx, hitHandle) = encontrarHit(lista, event.x, event.y, startIdx, visCount, minPreco, maxPreco, left, top, chartW, chartH)
                if (hitIdx >= 0) {
                    selecionadoSimbolo = chave
                    selecionadoIndex = hitIdx
                    handleAtivo = hitHandle
                    arrastandoEstudo = hitHandle != HandleEstudo.NENHUM
                    dragUltimoIdx = idxLivre
                    dragUltimoPreco = precoLivre
                    onEstadoMudou()
                    return true
                } else {
                    if (selecionadoIndex >= 0) {
                        limparSelecao()
                        onEstadoMudou()
                    }
                    return false
                }
            }
            MotionEvent.ACTION_MOVE -> {
                if (handleAtivo == HandleEstudo.NENHUM || !arrastandoEstudo) return false
                val est = lista.getOrNull(selecionadoIndex) ?: run {
                    handleAtivo = HandleEstudo.NENHUM
                    arrastandoEstudo = false
                    return false
                }
                val dIdx = idxLivre - dragUltimoIdx
                val dPreco = precoLivre - dragUltimoPreco
                when (handleAtivo) {
                    HandleEstudo.P1 -> { est.idx1 = idxLivre; est.preco1 = precoLivre }
                    HandleEstudo.P2 -> { est.idx2 = idxLivre; est.preco2 = precoLivre }
                    HandleEstudo.CORPO -> {
                        est.idx1 += dIdx; est.idx2 += dIdx
                        est.preco1 += dPreco; est.preco2 += dPreco
                    }
                    HandleEstudo.NENHUM -> {}
                }
                dragUltimoIdx = idxLivre
                dragUltimoPreco = precoLivre
                onEstadoMudou()
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                val estavaArrastando = handleAtivo != HandleEstudo.NENHUM || arrastandoEstudo
                handleAtivo = HandleEstudo.NENHUM
                arrastandoEstudo = false
                if (estavaArrastando) {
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
        val (idxLivre, precoLivre) = mapTouchLivre(event, startIdx, endIdx, minPreco, maxPreco, highs, lows, left, top, right, bottom)

        if (ferramentaAtiva == FerramentaEstudoGrafico.MIRA_OHLC) {
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> { miraIdx = idxLivre; miraPreco = precoLivre; onEstadoMudou() }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { onEstadoMudou() }
            }
            return true
        }

        val chave = simbolo.uppercase(Locale.US)
        val lista = estudosPorAtivo.getOrPut(chave) { mutableListOf() }
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (!ferramentaAtiva.exigeDoisPontos) {
                    lista.add(EstudoDesenhado(tipo = FerramentaEstudoGrafico.LINHA_HORIZONTAL, idx1 = idxLivre, preco1 = precoLivre, idx2 = idxLivre, preco2 = precoLivre, corHex = corDesenhoAtual))
                    selecionadoSimbolo = chave; selecionadoIndex = lista.lastIndex
                    ferramentaAtiva = FerramentaEstudoGrafico.NAVEGAR
                    onEstadoMudou()
                } else {
                    rascunhoAtual = EstudoDesenhado(tipo = ferramentaAtiva, idx1 = idxLivre, preco1 = precoLivre, idx2 = idxLivre, preco2 = precoLivre, corHex = corDesenhoAtual)
                    onEstadoMudou()
                }
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                rascunhoAtual?.let { r -> r.idx2 = idxLivre; r.preco2 = precoLivre; onEstadoMudou() }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                rascunhoAtual?.let { r ->
                    r.idx2 = idxLivre; r.preco2 = precoLivre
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
        // Sem clamp em yOf: permite desenhar linhas diagonais/60° perfeitamente retas mesmo quando uma ponta sai da tela
        fun xOf(idx: Int): Float = idxParaX(idx, startIdx, visCount, left, chartW)
        fun yOf(p: Double): Float = precoParaY(p, minPreco, maxPreco, top, chartH)

        canvas.save()
        canvas.clipRect(left, top, right, bottom)

        val chave = simbolo.uppercase(Locale.US)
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
                    if (y1 in (top - 20f)..(bottom + 20f)) {
                        canvas.drawLine(left, y1, right, y1, paintLinha)
                        paintTexto.textSize = 22f; paintTexto.color = cor
                        canvas.drawText(formatPreco(est.preco1), right - 130f, y1 - 6f, paintTexto)
                        if (sel) { desenharAlcaGrande(canvas, left + 22f, y1, cor); desenharAlcaGrande(canvas, right - 22f, y1, cor) }
                    }
                }
                FerramentaEstudoGrafico.LINHA_TENDENCIA -> {
                    canvas.drawLine(x1, y1, x2, y2, paintLinha)
                    if (sel) canvas.drawLine(x1, y1, x2, y2, paintSel)
                    if (sel) {
                        desenharAlcaGrande(canvas, x1, y1, cor)
                        desenharAlcaGrande(canvas, x2, y2, cor)
                    } else {
                        desenharAlca(canvas, x1, y1, cor)
                        desenharAlca(canvas, x2, y2, cor)
                    }
                }
                FerramentaEstudoGrafico.RETANGULO_ZONA -> {
                    val rLeft = min(x1, x2); val rRight = max(x1, x2)
                    val rTop = min(y1, y2); val rBot = max(y1, y2)
                    paintFill.color = Color.argb(if (sel) 58 else 42, Color.red(cor), Color.green(cor), Color.blue(cor))
                    canvas.drawRect(rLeft, rTop, rRight, rBot, paintFill)
                    canvas.drawRect(rLeft, rTop, rRight, rBot, paintLinha)
                    if (sel) {
                        canvas.drawRect(rLeft, rTop, rRight, rBot, paintSel)
                        desenharAlcaGrande(canvas, x1, y1, cor)
                        desenharAlcaGrande(canvas, x2, y2, cor)
                    } else {
                        desenharAlca(canvas, x1, y1, cor)
                        desenharAlca(canvas, x2, y2, cor)
                    }
                }
                FerramentaEstudoGrafico.FIBONACCI -> {
                    val xMin = min(x1, x2)
                    val xMax = max(x1, x2)
                    val niveis = listOf(0.0, 0.236, 0.382, 0.5, 0.618, 0.786, 1.0)
                    val diff = est.preco2 - est.preco1
                    for (nv in niveis) {
                        val pNv = est.preco1 + diff * nv
                        val yNv = yOf(pNv)
                        paintLinha.color = cor
                        paintLinha.strokeWidth = if (nv == 0.5 || nv == 0.618) 2.6f else 1.5f
                        canvas.drawLine(xMin, yNv, xMax, yNv, paintLinha)
                        paintTexto.textSize = 20f; paintTexto.color = cor
                        canvas.drawText(String.format(Locale.US, "%.1f%%", nv * 100), xMin + 6f, yNv - 4f, paintTexto)
                    }
                    paintLinha.strokeWidth = if (sel) (est.espessura + 0.8f) else est.espessura
                    if (sel) {
                        paintSel.color = Color.WHITE
                        canvas.drawRect(xMin, min(y1, y2), xMax, max(y1, y2), paintSel)
                        desenharAlcaGrande(canvas, x1, y1, cor)
                        desenharAlcaGrande(canvas, x2, y2, cor)
                    } else {
                        desenharAlca(canvas, x1, y1, cor)
                        desenharAlca(canvas, x2, y2, cor)
                    }
                }
                FerramentaEstudoGrafico.CANAL_PARALELO -> {
                    val offset = 48f
                    canvas.drawLine(x1, y1, x2, y2, paintLinha)
                    canvas.drawLine(x1, y1 + offset, x2, y2 + offset, paintLinha)
                    paintFill.color = Color.argb(30, Color.red(cor), Color.green(cor), Color.blue(cor))
                    canalPathTmp.reset()
                    canalPathTmp.moveTo(x1, y1); canalPathTmp.lineTo(x2, y2)
                    canalPathTmp.lineTo(x2, y2 + offset); canalPathTmp.lineTo(x1, y1 + offset); canalPathTmp.close()
                    canvas.drawPath(canalPathTmp, paintFill)
                    if (sel) {
                        desenharAlcaGrande(canvas, x1, y1, cor)
                        desenharAlcaGrande(canvas, x2, y2, cor)
                    } else {
                        desenharAlca(canvas, x1, y1, cor)
                        desenharAlca(canvas, x2, y2, cor)
                    }
                }
                FerramentaEstudoGrafico.REGUA -> {
                    paintFill.color = Color.argb(48, Color.red(cor), Color.green(cor), Color.blue(cor))
                    canvas.drawRect(min(x1, x2), min(y1, y2), max(x1, x2), max(y1, y2), paintFill)
                    paintSel.color = cor
                    canvas.drawRect(min(x1, x2), min(y1, y2), max(x1, x2), max(y1, y2), paintSel)
                    val delta = est.preco2 - est.preco1
                    val pct = if (est.preco1 != 0.0) (delta / est.preco1) * 100.0 else 0.0
                    val velas = abs(est.idx2 - est.idx1) + 1
                    val info = String.format(Locale.US, "%s%.2f (%.2f%%) · %dv", if (delta >= 0) "+" else "", delta, pct, velas)
                    paintFill.color = Color.argb(215, 10, 16, 29)
                    val lblY = (min(y1, y2) - 4f).coerceAtLeast(top + 36f)
                    rectTmp.set(min(x1, x2) + 4f, lblY - 30f, min(x1, x2) + 300f, lblY)
                    canvas.drawRoundRect(rectTmp, 6f, 6f, paintFill)
                    paintTexto.textSize = 19f; paintTexto.color = Color.WHITE
                    canvas.drawText(info, min(x1, x2) + 12f, lblY - 7f, paintTexto)
                    if (sel) {
                        desenharAlcaGrande(canvas, x1, y1, cor)
                        desenharAlcaGrande(canvas, x2, y2, cor)
                    } else {
                        desenharAlca(canvas, x1, y1, cor)
                        desenharAlca(canvas, x2, y2, cor)
                    }
                }
                else -> {}
            }
        }

        if (ferramentaAtiva == FerramentaEstudoGrafico.MIRA_OHLC && closes.isNotEmpty()) {
            val idxSafe = miraIdx.coerceIn(0, closes.lastIndex)
            val mx = xOf(idxSafe).coerceIn(left, right)
            val my = yOf(miraPreco).coerceIn(top, bottom)
            paintLinha.color = Color.argb(170, 226, 232, 240)
            paintLinha.strokeWidth = 1.6f
            paintLinha.pathEffect = DashPathEffect(floatArrayOf(10f, 8f), 0f)
            canvas.drawLine(mx, top, mx, bottom, paintLinha)
            canvas.drawLine(left, my, right, my, paintLinha)
            paintLinha.pathEffect = null
            val o = opens.getOrElse(idxSafe) { closes[idxSafe] }
            val h = highs.getOrElse(idxSafe) { closes[idxSafe] }
            val l = lows.getOrElse(idxSafe) { closes[idxSafe] }
            val c = closes[idxSafe]
            val fmt = if (abs(c) >= 100.0) "%.2f" else "%.5f"
            val info = String.format(Locale.US, "O:$fmt H:$fmt L:$fmt C:$fmt", o, h, l, c)
            paintFill.color = Color.argb(215, 10, 16, 29)
            val tw = paintTexto.apply { textSize = 22f }.measureText(info)
            rectTmp.set(left + 8f, top + 8f, left + 18f + tw, top + 42f)
            canvas.drawRoundRect(rectTmp, 8f, 8f, paintFill)
            paintTexto.color = Color.parseColor("#00E5FF")
            canvas.drawText(info, left + 14f, top + 32f, paintTexto)
        }

        canvas.restore()
    }

    private fun desenharAlcaGrande(canvas: Canvas, x: Float, y: Float, cor: Int) {
        paintAlca.color = Color.argb(85, Color.red(cor), Color.green(cor), Color.blue(cor))
        canvas.drawCircle(x, y, 24f, paintAlca)
        paintAlca.color = Color.WHITE; canvas.drawCircle(x, y, 12f, paintAlca)
        paintAlca.color = cor; canvas.drawCircle(x, y, 8f, paintAlca)
    }

    private fun desenharAlca(canvas: Canvas, x: Float, y: Float, cor: Int) {
        paintAlca.color = Color.WHITE; canvas.drawCircle(x, y, 9f, paintAlca)
        paintAlca.color = cor; canvas.drawCircle(x, y, 6f, paintAlca)
    }

    private fun formatPreco(p: Double): String = if (abs(p) >= 100) String.format(Locale.US, "%.2f", p) else String.format(Locale.US, "%.5f", p)
}
