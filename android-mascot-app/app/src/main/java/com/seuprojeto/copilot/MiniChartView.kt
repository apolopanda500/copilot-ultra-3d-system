/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Gráfico de CANDLES operacional - OHLC real)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 * Gráfico reconstruído para uso operacional (estilo terminal de mercado):
 *  - Cabeçalho com ativo, preço vivo, variação % e OHLC do candle em foco
 *  - Eixo de preço à direita + etiqueta de preço vivo colorida
 *  - Eixo de tempo real (datas das velas) na base
 *  - Volume com escala própria e separador
 *  - Médias móveis EMA20 / EMA100 (toque na legenda liga/desliga)
 *  - Crosshair completo (linha vertical, horizontal, preço e data)
 *  - Pan (arrastar), zoom (pinça de 2 dedos) e "◀ AO VIVO"
 *  - Fontes escaladas por densidade (texto legível em qualquer tela)
 *  - Estado vazio claro (sem dados/rede) em vez de tela em branco
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.VelocityTracker
import android.view.View
import android.widget.OverScroller
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Gráfico de velas japonesas operacional, com dados OHLC reais e navegação por toque. */
class MiniChartView(
    context: Context,
    private val symbol: String = "XAUUSD"
) : View(context) {

    // ---------------- Dados ----------------
    private var opens: List<Double> = emptyList()
    private var highs: List<Double> = emptyList()
    private var lows: List<Double> = emptyList()
    private var closes: List<Double> = emptyList()
    private var volumes: List<Double> = emptyList()
    private var times: List<Long> = emptyList()
    private var fonte: String = ""
    private var rotuloTf: String = ""
    private var intraday: Boolean = false

    // ---------------- Estado de navegação (câmera livre estilo TradingView) ----------------
    private var visibleCount = 60
    private var offsetXCandles = 0f        // Câmera livre: 0 = live, >0 = passado, <0 = futuro
    private var panRestante = 0f          // sobra fracionária do arrasto (pan fino)
    private var crosshairIndex = -1
    private var mostrarMedias = true

    // ---------------- Escala de preço livre (eixo direito estilo TradingView) ----------------
    private var offsetYPreco = 0f          // Offset vertical livre da escala de preço
    private var zoomHorizontal = 1.0f      // Largura dos candles (pinch horizontal)
    private var zoomVertical = 1.0f        // Escala de altura dos candles (arraste no eixo/pinch)
    private var precoAuto: Boolean = true
    private var usuarioNavegandoPassado = false
    private var lastTouchX = 0f
    private var lastTouchY = 0f
    private var arrastandoEixoPreco = false
    private var isPinching = false
    private var pinchNoEixo = false       // pinça começou na coluna de preço
    private var ultimoToqueMs = 0L
    private var ultimoToqueX = 0f
    private var ultimoToqueY = 0f
    private val autoRect = RectF()

    // Inércia do pan (rolagem "solta", como terminal/TradingView)
    private var velocityTracker: VelocityTracker? = null
    private val flingScroller = OverScroller(context)
    private var lastFlingX = 0
    private val flingRunnable = object : Runnable {
        override fun run() {
            if (flingScroller.computeScrollOffset()) {
                val x = flingScroller.currX
                aplicarPanPixels((x - lastFlingX).toFloat())
                lastFlingX = x
                postOnAnimation(this)
            }
        }
    }

    private var lastPanX = 0f
    private var lastPanY = 0f
    private var downX = 0f
    private var downY = 0f
    private var downTime = 0L
    private var gestoDefinido = false      // já decidiu entre pan horizontal / rolagem vertical
    private var gestoVertical = false      // dedo desceu/saiu pela página: deixa o ScrollView rolar
    private var arrastou = false           // houve movimento real (não é toque)

    private val touchSlop = android.view.ViewConfiguration.get(context).scaledTouchSlop.toFloat()

    private val aoVivoRect = RectF()
    private val legendaEmaRect = RectF()

    // ---------------- Densidade / medidas ----------------
    private val d = resources.displayMetrics.density
    private fun dp(v: Float) = v * d

    private fun sp(v: Float) = v * d * 0.96f

    private val headerH get() = dp(62f)
    private val timeAxisH get() = dp(18f)
    private val axisW get() = dp(56f)
    private val padLeft get() = dp(8f)

    // ---------------- Paints ----------------
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#16202F"); strokeWidth = max(1f, d * 0.7f); style = Paint.Style.STROKE
    }
    private val gridVerticalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#111B28"); strokeWidth = max(1f, d * 0.6f); style = Paint.Style.STROKE
    }
    private val separadorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#223044"); strokeWidth = max(1f, d * 0.8f); style = Paint.Style.STROKE
    }
    private val altaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#22C55E"); style = Paint.Style.FILL
    }
    private val baixaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EF4444"); style = Paint.Style.FILL
    }
    private val pavioAlta = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#22C55E"); strokeWidth = max(1f, d * 0.9f); style = Paint.Style.STROKE
    }
    private val pavioBaixa = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EF4444"); strokeWidth = max(1f, d * 0.9f); style = Paint.Style.STROKE
    }
    private val volAltaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5522C55E"); style = Paint.Style.FILL
    }
    private val volBaixaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#55EF4444"); style = Paint.Style.FILL
    }
    private val volMediaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F59E0B"); strokeWidth = max(1f, d * 0.8f); style = Paint.Style.STROKE
    }
    private val ema20Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F59E0B"); strokeWidth = max(1.4f, d * 1.1f)
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
    }
    private val ema100Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#A78BFA"); strokeWidth = max(1.4f, d * 1.1f)
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F8FAFC"); textSize = sp(12f); isFakeBoldText = true
    }
    private val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9FB0C7"); textSize = sp(8.5f)
    }
    private val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9FB0C7"); textSize = sp(9f); textAlign = Paint.Align.RIGHT
    }
    private val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#8A9BB3"); textSize = sp(8.5f); textAlign = Paint.Align.CENTER
    }
    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FCD34D"); textSize = sp(21f); isFakeBoldText = true
    }
    private val ohlcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E2E8F0"); textSize = sp(9f)
        typeface = android.graphics.Typeface.MONOSPACE
    }
    private val changePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = sp(11f); isFakeBoldText = true
    }
    private val volumeLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#94A3B8"); textSize = sp(8f); isFakeBoldText = true
    }
    private val linhaPrecoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#38BDF8"); strokeWidth = max(1f, d * 0.8f); style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(dp(6f), dp(5f)), 0f)
    }
    private val crosshairPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#8FA3BC"); strokeWidth = max(1f, d * 0.7f); style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(dp(4f), dp(4f)), 0f)
    }
    private val tagBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val tagTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textSize = sp(9f); isFakeBoldText = true; textAlign = Paint.Align.CENTER
    }
    private val mediaPath = Path()

    private val fmtData = SimpleDateFormat("dd/MM", Locale.getDefault())
    private val fmtDataAno = SimpleDateFormat("MM/yy", Locale.getDefault())
    private val fmtDataHora = SimpleDateFormat("dd/MM/yy", Locale.getDefault())
    private val fmtHora = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val fmtDataHoraIntra = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())

    private val scaleDetector = ScaleGestureDetector(context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
                // Pinça que começa na coluna de preço controla a ESCALA de preço (eixo Y)
                pinchNoEixo = arrastandoEixoPreco
                return true
            }

            override fun onScale(detector: ScaleGestureDetector): Boolean {
                val fator = detector.scaleFactor
                if (fator == 1f) return true

                if (pinchNoEixo) {
                    // Zoom vertical independente do zoom de tempo (eixo de preço livre)
                    zoomVertical = (zoomVertical * fator).coerceIn(0.2f, 25f)
                    precoAuto = false
                    invalidate()
                    return true
                }

                val novo = (visibleCount / fator).roundToInt().coerceIn(12, 160)
                if (novo != visibleCount) {
                    visibleCount = novo
                    clampOffset()
                    invalidate()
                }
                return true
            }
        })

    init {
        // Gestos de terminal, sem travar a tela:
        //  • arrastar na HORIZONTAL   → navega no histórico (pan das velas)
        //  • arrastar na VERTICAL     → rola a página normalmente
        //  • arrastar na COLUNA DIREITA (preço) → move a escala de preço para cima/baixo
        //  • pinça no gráfico         → zoom do tempo
        //  • pinça na coluna de preço → zoom da escala de preço
        //  • duplo toque              → reenquadra (AUTO)
        //  • toque simples            → crosshair / legenda / "AO VIVO"
        setOnTouchListener { _, event ->
            scaleDetector.onTouchEvent(event)

            // Pinça sempre tem prioridade e nunca rola a página no meio do zoom
            if (event.pointerCount >= 2) {
                parent?.requestDisallowInterceptTouchEvent(true)
                gestoDefinido = true
                gestoVertical = false
                arrastou = true
                return@setOnTouchListener true
            }

            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    pararFling()
                    velocityTracker?.recycle()
                    velocityTracker = VelocityTracker.obtain().apply { addMovement(event) }
                    lastPanX = event.x
                    lastPanY = event.y
                    downX = event.x
                    downY = event.y
                    downTime = System.currentTimeMillis()
                    gestoDefinido = false
                    gestoVertical = false
                    arrastou = false
                    // Coluna de preço (à direita) = controle direto da escala vertical
                    arrastandoEixoPreco = width > 0 && event.x >= width - axisW - dp(6f)
                    if (arrastandoEixoPreco) {
                        lastTouchY = event.y
                        parent?.requestDisallowInterceptTouchEvent(true)
                    } else {
                        // NÃO bloqueia o pai aqui: só depois de saber que é horizontal
                        parent?.requestDisallowInterceptTouchEvent(false)
                    }
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    velocityTracker?.addMovement(event)
                    // ---- Arrasto no eixo de preço: move a escala livremente ----
                    if (arrastandoEixoPreco) {
                        val dy = event.y - lastTouchY
                        if (abs(dy) > 0f) {
                            val precoH = precoAltura()
                            if (precoH > 0f) {
                                offsetYPreco += (dy / precoH) * (1f / zoomVertical)
                                offsetYPreco = offsetYPreco.coerceIn(-3f, 3f)
                                precoAuto = false
                                arrastou = true
                                invalidate()
                            }
                            lastTouchY = event.y
                        }
                        return@setOnTouchListener true
                    }

                    if (gestoVertical) {
                        // A página está rolando: o gráfico não consome o gesto
                        return@setOnTouchListener false
                    }
                    val dxTotal = event.x - downX
                    val dyTotal = event.y - downY
                    val dxPasso = event.x - lastPanX

                    if (!gestoDefinido) {
                        if (abs(dxTotal) > touchSlop || abs(dyTotal) > touchSlop) {
                            gestoDefinido = true
                            gestoVertical = abs(dyTotal) > abs(dxTotal)
                            arrastou = true
                            if (gestoVertical) {
                                // Entrega o gesto ao ScrollView (rolagem normal)
                                parent?.requestDisallowInterceptTouchEvent(false)
                                return@setOnTouchListener false
                            }
                            // Horizontal confirmado: a partir daqui a página fica travada
                            parent?.requestDisallowInterceptTouchEvent(true)
                            crosshairIndex = -1
                        } else {
                            return@setOnTouchListener true
                        }
                    }

                    // Pan horizontal contínuo e fino (acumula fração de vela)
                    aplicarPanPixels(dxPasso)
                    // Marca se o usuário saiu do tempo real para não prender a tela no próximo tick
                    usuarioNavegandoPassado = kotlin.math.abs(offsetXCandles) > 1.5f
                    lastPanX = event.x
                    lastPanY = event.y
                    true
                }

                MotionEvent.ACTION_UP -> {
                    velocityTracker?.addMovement(event)
                    val vx = velocityTracker?.let {
                        it.computeCurrentVelocity(1000)
                        it.xVelocity
                    } ?: 0f
                    velocityTracker?.recycle()
                    velocityTracker = null
                    val dt = System.currentTimeMillis() - downTime
                    val tapX = event.x
                    val tapY = event.y
                    val foiToque = !arrastou && !gestoVertical && dt < 300L &&
                        abs(tapX - downX) < touchSlop && abs(tapY - downY) < touchSlop

                    // Duplo toque em qualquer lugar reenquadra a escala de preço
                    val agoraMs = System.currentTimeMillis()
                    val duploToque = foiToque &&
                        agoraMs - ultimoToqueMs < 320L &&
                        abs(tapX - ultimoToqueX) < touchSlop * 2f &&
                        abs(tapY - ultimoToqueY) < touchSlop * 2f

                    if (duploToque) {
                        resetEscalaPreco()
                        ultimoToqueMs = 0L
                    } else if (foiToque) {
                        ultimoToqueMs = agoraMs
                        ultimoToqueX = tapX
                        ultimoToqueY = tapY
                        when {
                            autoRect.contains(tapX, tapY) -> resetEscalaPreco()
                            offsetXCandles > 0f && aoVivoRect.contains(tapX, tapY) -> irAoVivo()
                            legendaEmaRect.contains(tapX, tapY) -> {
                                mostrarMedias = !mostrarMedias
                                invalidate()
                            }
                            else -> {
                                val slot = slotWidth()
                                val (inicio, fim) = janela()
                                if (slot > 0f && fim > inicio) {
                                    val idx = inicio + ((tapX - padLeft) / slot).toInt().coerceIn(0, fim - inicio - 1)
                                    crosshairIndex = idx.coerceIn(0, closes.size - 1)
                                    invalidate()
                                }
                            }
                        }
                    }
                    // Rolagem livre: mantém a inércia do gesto horizontal ao soltar o dedo
                    if (!arrastandoEixoPreco && !gestoVertical && arrastou) iniciarFling(vx)
                    gestoDefinido = false
                    gestoVertical = false
                    arrastou = false
                    arrastandoEixoPreco = false
                    panRestante = 0f
                    parent?.requestDisallowInterceptTouchEvent(false)
                    true
                }

                MotionEvent.ACTION_CANCEL -> {
                    velocityTracker?.recycle()
                    velocityTracker = null
                    gestoDefinido = false
                    gestoVertical = false
                    arrastou = false
                    arrastandoEixoPreco = false
                    panRestante = 0f
                    parent?.requestDisallowInterceptTouchEvent(false)
                    true
                }

                else -> false
            }
        }
    }

    override fun onDetachedFromWindow() {
        pararFling()
        velocityTracker?.recycle()
        velocityTracker = null
        super.onDetachedFromWindow()
    }

    fun setCandles(
        open: List<Double>,
        high: List<Double>,
        low: List<Double>,
        close: List<Double>,
        volume: List<Double> = emptyList(),
        candlesTimes: List<Long>? = null,
        fonteNome: String? = null,
        timeframeRotulo: String? = null
    ) {
        // Guarda: alinha tudo no menor tamanho comum (evita IndexOutOfBounds)
        val n = minOf(open.size, high.size, low.size, close.size)
        val corte = max(0, n - 160)
        atualizarDadosSemPrenderCamera(
            open.subList(corte, n),
            high.subList(corte, n),
            low.subList(corte, n),
            close.subList(corte, n),
            if (volume.size >= n) volume.subList(corte, n) else emptyList(),
            if ((candlesTimes?.size ?: 0) >= n) (candlesTimes?.subList(corte, n) ?: emptyList()) else emptyList(),
            fonteNome,
            timeframeRotulo
        )
        // Duas últimas velas muito próximas ⇒ gráfico intradiário (eixo mostra hora)
        intraday = times.size >= 2 && (times.last() - times[times.size - 2]) in 1..(12L * 60 * 60 * 1000)
        crosshairIndex = -1
        visibleCount = visibleCount.coerceIn(12, max(12, closes.size))
        clampOffset()
        invalidate()
    }

    /**
     * Atualiza os candles SEM prender a câmera (estilo TradingView):
     * se o usuário estiver navegando (offset fora do live ou futuro), preserva o offset;
     * senão, acompanha automaticamente o candle atual (AUTO).
     */
    fun atualizarDadosSemPrenderCamera(
        open: List<Double>,
        high: List<Double>,
        low: List<Double>,
        close: List<Double>,
        volume: List<Double> = emptyList(),
        candlesTimes: List<Long>? = null,
        fonteNome: String? = null,
        timeframeRotulo: String? = null
    ) {
        val tinhaCandles = closes.size
        val n = minOf(open.size, high.size, low.size, close.size)
        val corte = max(0, n - 160)
        opens = open.subList(corte, n)
        highs = high.subList(corte, n)
        lows = low.subList(corte, n)
        closes = close.subList(corte, n)
        volumes = if (volume.size >= n) volume.subList(corte, n) else emptyList()
        times = if ((candlesTimes?.size ?: 0) >= n) (candlesTimes?.subList(corte, n) ?: emptyList()) else emptyList()
        fonte = fonteNome.orEmpty()
        rotuloTf = timeframeRotulo.orEmpty()
        // Duas últimas velas muito próximas ⇒ gráfico intradiário (eixo mostra hora)
        intraday = times.size >= 2 && (times.last() - times[times.size - 2]) in 1..(12L * 60 * 60 * 1000)

        // Câmera: nunca puxa a tela se o usuário está analisando passado/futuro
        if (!usuarioNavegandoPassado && offsetXCandles in -1.5f..1.5f) {
            offsetXCandles = 0f
        } else if (closes.size > tinhaCandles && usuarioNavegandoPassado) {
            offsetXCandles += (closes.size - tinhaCandles).toFloat()
        }
        clampOffset()
        invalidate()
    }

    private fun clampOffset() {
        // Câmera livre estilo TradingView: sem parede dura — sobe livre para o futuro (até -25) e ao passado
        val maxPassadoLivre = (closes.size - 3).coerceAtLeast(10).toFloat()
        offsetXCandles = offsetXCandles.coerceIn(-25f, maxPassadoLivre)
    }

    /** Move o histórico em pixels, acumulando a fração de vela (pan fino e suave). */
    private fun aplicarPanPixels(dxPixels: Float) {
        val slot = slotWidth()
        if (slot <= 0f) return
        panRestante += dxPixels
        val passos = (panRestante / slot).toInt()
        if (passos != 0) {
            offsetXCandles += passos
            panRestante -= passos * slot
            panRestante = panRestante.coerceIn(-slot, slot)
            clampOffset()
            invalidate()
        }
    }

    /** Inicia a rolagem com inércia após soltar o dedo (rolagem solta, estilo terminal). */
    private fun iniciarFling(vx: Float) {
        if (abs(vx) < dp(320f)) return
        pararFling()
        lastFlingX = 0
        val limite = (slotWidth() * max(1, closes.size) * 4f).toInt().coerceAtLeast(1000)
        flingScroller.fling(0, 0, -vx.toInt(), 0, -limite, limite, 0, 0)
        postOnAnimation(flingRunnable)
    }

    private fun pararFling() {
        removeCallbacks(flingRunnable)
        if (!flingScroller.isFinished) flingScroller.forceFinished(true)
    }

    /** Altura útil da área de preço (sem cabeçalho, eixo de tempo e volume). */
    private fun precoAltura(): Float {
        val h = height.toFloat()
        if (h <= 0f) return 0f
        val topo = headerH
        val temVolume = volumes.isNotEmpty() && volumes.any { it > 0 }
        val volH = if (temVolume) (h - topo - timeAxisH) * 0.20f else 0f
        val precoBottom = h - timeAxisH - (if (temVolume) volH + dp(4f) else 0f)
        return max(dp(40f), precoBottom - topo)
    }

    /** Volta a escala de preço ao enquadramento automático (duplo toque / chip AUTO). */
    fun resetEscalaPreco() {
        offsetXCandles = 0f
        offsetYPreco = 0f
        zoomVertical = 1f
        precoAuto = true
        usuarioNavegandoPassado = false
        invalidate()
    }

    /** Reseta a câmera livre para o tempo real (chip AUTO / duplo toque / "◀ AO VIVO"). */
    fun resetarParaTempoRealTradingView() = resetEscalaPreco()

    private fun janela(): Pair<Int, Int> {
        val n = closes.size
        val fim = (n - offsetXCandles).toInt()
        val inicio = max(0, fim - visibleCount)
        return inicio to fim
    }

    private fun slotWidth(): Float {
        if (width == 0) return 0f
        val (inicio, fim) = janela()
        val n = (fim - inicio).coerceAtLeast(1)
        return (width - padLeft - axisW) / n
    }

    private fun fmtPrice(v: Double): String = when {
        v >= 10_000 -> "%,.0f".format(v)
        v >= 1000 -> "%,.1f".format(v)
        v >= 10 -> "%.2f".format(v)
        else -> "%.4f".format(v)
    }

    private fun fmtVolume(v: Double): String = when {
        v >= 1_000_000_000 -> "%.1fB".format(v / 1_000_000_000)
        v >= 1_000_000 -> "%.1fM".format(v / 1_000_000)
        v >= 1_000 -> "%.1fK".format(v / 1_000)
        else -> "%.0f".format(v)
    }

    private fun labelTempo(ms: Long): String {
        if (ms <= 0L) return ""
        if (intraday) return fmtHora.format(Date(ms))
        val anoAtual = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date()).toIntOrNull()
        val anoVela = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date(ms)).toIntOrNull()
        return if (anoAtual != null && anoVela != null && anoAtual != anoVela) fmtDataAno.format(Date(ms))
        else fmtData.format(Date(ms))
    }

    private fun ema(valores: List<Double>, periodo: Int): List<Double> {
        if (valores.isEmpty()) return emptyList()
        val k = 2.0 / (periodo + 1)
        val out = ArrayList<Double>(valores.size)
        var prev = valores.first()
        out.add(prev)
        for (i in 1 until valores.size) {
            prev = valores[i] * k + prev * (1 - k)
            out.add(prev)
        }
        return out
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        // ---- Estado vazio: explica em vez de deixar a tela em branco ----
        if (closes.size < 2) {
            canvas.drawText(symbol, padLeft, dp(24f), textPaint)
            canvas.drawText("SEM DADOS DE CANDLES", padLeft, h / 2f - dp(6f), Paint(textPaint).apply {
                textSize = sp(13f); color = Color.parseColor("#EF4444")
            })
            canvas.drawText("Verifique a conexão e toque em ATUALIZAR.", padLeft, h / 2f + dp(14f), smallPaint)
            canvas.drawText("Fontes: Yahoo Finance · Binance · Stooq", padLeft, h / 2f + dp(32f), smallPaint)
            return
        }

        val right = w - axisW
        val (inicio, fim) = janela()
        if (fim - inicio < 2) return
        // Janela nunca pode ultrapassar os dados reais (espaço futuro = área vazia)
        val fimDados = fim.coerceAtMost(closes.size)
        if (fimDados - inicio < 2) return

        val autoMin = lows.subList(inicio, fimDados).min()
        val autoMax = highs.subList(inicio, fimDados).max()
        val autoRange = max(0.0000001, autoMax - autoMin)
        val topo = headerH
        val baseTotal = h

        val temVolume = volumes.size >= closes.size && volumes.subList(inicio, fimDados).any { it > 0 }
        val volH = if (temVolume) (baseTotal - topo - timeAxisH) * 0.20f else 0f
        val precoBottom = baseTotal - timeAxisH - (if (temVolume) volH + dp(4f) else 0f)
        val precoH = max(dp(40f), precoBottom - topo)
        val volumeTop = precoBottom + dp(4f)
        val volumeBottom = baseTotal - timeAxisH

        // Escala de preço livre: zoom vertical + deslocamento (arrasto no eixo direito)
        val range = max(0.0000001, autoRange / zoomVertical)
        val centro = (autoMax + autoMin) / 2.0 + offsetYPreco * autoRange
        val maxVal = centro + range / 2.0
        val minVal = centro - range / 2.0

        fun yOf(v: Double) = topo + ((maxVal - v) / range) * precoH

        val n = fimDados - inicio
        val slot = (right - padLeft) / n
        val corpoW = max(dp(2f), slot * 0.62f)

        // ---------------- Coluna de preço (fundo) + chip AUTO ----------------
        val axisBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B1220"); style = Paint.Style.FILL
        }
        canvas.drawRect(right, topo, w, baseTotal, axisBg)
        canvas.drawLine(right, topo, right, baseTotal, separadorPaint)

        // ---------------- Grid horizontal + eixo de preço à direita ----------------
        for (i in 0..4) {
            val y = topo + precoH * i / 4f
            canvas.drawLine(padLeft, y, right, y, gridPaint)
            val preco = maxVal - range * i / 4.0
            canvas.drawText(fmtPrice(preco), w - dp(4f), y + dp(3f), axisPaint)
        }

        // ---------------- Grid vertical + eixo de tempo (datas reais) ----------------
        val passosTempo = 4
        for (i in 0..passosTempo) {
            val rel = (n - 1) * i / passosTempo
            val x = padLeft + rel * slot + slot / 2f
            canvas.drawLine(x, topo, x, precoBottom, gridVerticalPaint)
            val idx = inicio + rel
            if (idx in times.indices) {
                val label = labelTempo(times[idx])
                if (label.isNotBlank()) canvas.drawText(label, x, baseTotal - dp(4f), timePaint)
            }
        }

        // ---------------- Histograma de volume + média de volume ----------------
        if (temVolume) {
            canvas.drawLine(padLeft, volumeTop - dp(2f), right, volumeTop - dp(2f), separadorPaint)
            val maxVol = volumes.subList(inicio, fimDados).max().coerceAtLeast(1.0)
            for (i in 0 until n) {
                val idx = inicio + i
                val x = padLeft + i * slot + slot / 2f
                val vh = (volumes[idx] / maxVol) * volH
                if (vh > 0f) {
                    val alta = closes[idx] >= opens[idx]
                    canvas.drawRect(
                        x - corpoW / 2f, volumeBottom - vh.toFloat(),
                        x + corpoW / 2f, volumeBottom,
                        if (alta) volAltaPaint else volBaixaPaint
                    )
                }
            }
            // Linha da média de volume (20) na janela visível
            val mediaVol = ArrayList<Double>(n)
            val volBase = volumes
            for (i in 0 until n) {
                val idx = inicio + i
                val ini = max(0, idx - 19)
                var soma = 0.0
                for (j in ini..idx) soma += volBase[j]
                mediaVol.add(soma / (idx - ini + 1))
            }
            mediaPath.reset()
            for (i in 0 until n) {
                val x = padLeft + i * slot + slot / 2f
                val y = volumeBottom - ((mediaVol[i] / maxVol) * volH).toFloat()
                if (i == 0) mediaPath.moveTo(x, y) else mediaPath.lineTo(x, y)
            }
            canvas.drawPath(mediaPath, volMediaPaint)
            canvas.drawText("VOL", padLeft + dp(2f), volumeTop + dp(9f), volumeLabelPaint)
        }

        // ---------------- Candles ----------------
        for (i in 0 until n) {
            val idx = inicio + i
            val x = padLeft + i * slot + slot / 2f
            val yo = yOf(opens[idx]); val yc = yOf(closes[idx])
            val yh = yOf(highs[idx]); val yl = yOf(lows[idx])
            val alta = closes[idx] >= opens[idx]
            canvas.drawLine(x, yh.toFloat(), x, yl.toFloat(), if (alta) pavioAlta else pavioBaixa)
            val t = min(yo, yc); val b = max(yo, yc)
            canvas.drawRect(
                x - corpoW / 2f, t.toFloat(),
                x + corpoW / 2f, t.toFloat() + max(dp(1f), (b - t).toFloat()),
                if (alta) altaPaint else baixaPaint
            )
        }

        // ---------------- Médias móveis (EMA20 / EMA100) ----------------
        ema20Paint.alpha = if (mostrarMedias) 255 else 70
        ema100Paint.alpha = if (mostrarMedias) 255 else 70
        if (mostrarMedias && closes.size >= 3) {
            fun desenharEma(periodo: Int, paint: Paint) {
                val serie = ema(closes, periodo)
                mediaPath.reset()
                var iniciou = false
                for (i in 0 until n) {
                    val idx = inicio + i
                    if (idx !in serie.indices) continue
                    val x = padLeft + i * slot + slot / 2f
                    val y = yOf(serie[idx]).toFloat()
                    if (!iniciou) { mediaPath.moveTo(x, y); iniciou = true } else mediaPath.lineTo(x, y)
                }
                if (iniciou) canvas.drawPath(mediaPath, paint)
            }
            desenharEma(20, ema20Paint)
            desenharEma(100, ema100Paint)
        }

        // ---------------- Linha do último preço + etiqueta viva ----------------
        val ultPreco = closes[fimDados - 1]
        val ultAlta = ultPreco >= opens[fimDados - 1]
        val yUlt = yOf(ultPreco).toFloat()
        linhaPrecoPaint.color = if (ultAlta) Color.parseColor("#22C55E") else Color.parseColor("#EF4444")
        canvas.drawLine(padLeft, yUlt, right, yUlt, linhaPrecoPaint)
        tagBgPaint.color = if (ultAlta) Color.parseColor("#16A34A") else Color.parseColor("#DC2626")
        canvas.drawRoundRect(RectF(w - axisW + dp(1f), yUlt - dp(9f), w - dp(2f), yUlt + dp(9f)), dp(4f), dp(4f), tagBgPaint)
        canvas.drawText(fmtPrice(ultPreco), w - axisW / 2f - dp(1f), yUlt + dp(3.2f), tagTextPaint)

        // ---------------- Crosshair completo ----------------
        val idxFoco = if (crosshairIndex in inicio until fimDados) crosshairIndex else -1
        if (idxFoco >= 0) {
            val rel = idxFoco - inicio
            val cx = padLeft + rel * slot + slot / 2f
            canvas.drawLine(cx, topo, cx, volumeBottom, crosshairPaint)
            val yc = yOf(closes[idxFoco]).toFloat()
            canvas.drawLine(padLeft, yc, right, yc, crosshairPaint)
            tagBgPaint.color = Color.parseColor("#334155")
            canvas.drawRoundRect(RectF(w - axisW + dp(1f), yc - dp(9f), w - dp(2f), yc + dp(9f)), dp(4f), dp(4f), tagBgPaint)
            canvas.drawText(fmtPrice(closes[idxFoco]), w - axisW / 2f - dp(1f), yc + dp(3.2f), tagTextPaint)

            // Data do candle tocado na base
            if (idxFoco in times.indices && times[idxFoco] > 0L) {
                val label = if (intraday) fmtDataHoraIntra.format(Date(times[idxFoco]))
                else fmtDataHora.format(Date(times[idxFoco]))
                val tw = timePaint.measureText(label) + dp(12f)
                tagBgPaint.color = Color.parseColor("#334155")
                canvas.drawRoundRect(
                    RectF(cx - tw / 2f, baseTotal - timeAxisH + dp(1f), cx + tw / 2f, baseTotal - dp(1f)),
                    dp(4f), dp(4f), tagBgPaint
                )
                canvas.drawText(label, cx, baseTotal - dp(4f), Paint(timePaint).apply { color = Color.WHITE })
            }
        }

        // ---------------- Cabeçalho operacional ----------------
        val foco = if (idxFoco >= 0) idxFoco else fimDados - 1
        val corAlta = closes[foco] >= opens[foco]
        canvas.drawText(
            if (rotuloTf.isBlank()) symbol else "$symbol · $rotuloTf",
            padLeft, dp(17f), textPaint
        )
        if (fonte.isNotBlank()) {
            val fontePaint = Paint(smallPaint).apply { textAlign = Paint.Align.RIGHT; color = Color.parseColor("#64748B") }
            canvas.drawText(fonte, right, dp(16f), fontePaint)
        }

        valuePaint.color = if (corAlta) Color.parseColor("#22C55E") else Color.parseColor("#EF4444")
        canvas.drawText(fmtPrice(closes[foco]), padLeft, dp(41f), valuePaint)

        val penult = if (foco > 0) closes[foco - 1] else closes[foco]
        val varPct = if (penult > 0) (closes[foco] - penult) / penult * 100.0 else 0.0
        changePaint.color = if (varPct >= 0) Color.parseColor("#22C55E") else Color.parseColor("#EF4444")
        val precoW = valuePaint.measureText(fmtPrice(closes[foco]))
        canvas.drawText(
            (if (varPct >= 0) "▲ +" else "▼ ") + "%.2f%%".format(varPct),
            padLeft + precoW + dp(8f), dp(40f), changePaint
        )

        // OHLC do candle em foco (monoespaçado, sem colisão com o eixo)
        val ohlc = "O ${fmtPrice(opens[foco])}  H ${fmtPrice(highs[foco])}  L ${fmtPrice(lows[foco])}  C ${fmtPrice(closes[foco])}"
        canvas.drawText(ohlc, padLeft, dp(55f), ohlcPaint)

        // ---------------- Legenda EMA (toque liga/desliga) ----------------
        // Amostra de cor + rótulo de cada média, medida na ordem para nunca sobrepor o texto.
        val marcaW = dp(7f)
        val gapMarca = dp(4f)
        val gapEntre = dp(12f)
        val label20 = "EMA20"
        val label100 = "EMA100"
        val w20 = smallPaint.measureText(label20)
        val w100 = smallPaint.measureText(label100)
        val totalLargura = marcaW + gapMarca + w20 + gapEntre + marcaW + gapMarca + w100
        val legendaX = right - totalLargura
        legendaEmaRect.set(legendaX - dp(6f), topo + dp(1f), right, topo + dp(17f))

        fun marcaEma(x: Float, cor: Int) {
            tagBgPaint.color = cor
            canvas.drawRoundRect(
                RectF(x, topo + dp(4f), x + marcaW, topo + dp(11f)), dp(2f), dp(2f), tagBgPaint
            )
        }

        smallPaint.color = if (mostrarMedias) Color.parseColor("#9FB0C7") else Color.parseColor("#475569")
        marcaEma(legendaX, if (mostrarMedias) Color.parseColor("#F59E0B") else Color.parseColor("#6B5A34"))
        canvas.drawText(label20, legendaX + marcaW + gapMarca, topo + dp(12f), smallPaint)

        val x100 = legendaX + marcaW + gapMarca + w20 + gapEntre
        marcaEma(x100, if (mostrarMedias) Color.parseColor("#A78BFA") else Color.parseColor("#5B5279"))
        canvas.drawText(label100, x100 + marcaW + gapMarca, topo + dp(12f), smallPaint)

        smallPaint.color = Color.parseColor("#9FB0C7")

        // ---------------- Chip AUTO da escala de preço (canto superior da coluna) ----------------
        val rotuloAuto = "AUTO"
        val autoW = axisW - dp(8f)
        autoRect.set(right + dp(4f), baseTotal - timeAxisH - dp(22f), right + dp(4f) + autoW, baseTotal - timeAxisH - dp(6f))
        tagBgPaint.color = Color.parseColor(if (precoAuto) "#0EA5E9" else "#1E293B")
        canvas.drawRoundRect(autoRect, dp(4f), dp(4f), tagBgPaint)
        canvas.drawText(
            rotuloAuto,
            autoRect.centerX(),
            autoRect.centerY() + dp(3.2f),
            Paint(smallPaint).apply {
                color = if (precoAuto) Color.WHITE else Color.parseColor("#94A3B8")
                textAlign = Paint.Align.CENTER
                isFakeBoldText = true
                textSize = sp(8f)
            }
        )

        // Indicação discreta de que a escala está em modo livre
        if (!precoAuto) {
            canvas.drawText(
                "↕",
                autoRect.centerX(),
                autoRect.top - dp(4f),
                Paint(smallPaint).apply {
                    color = Color.parseColor("#38BDF8"); textAlign = Paint.Align.CENTER; textSize = sp(9f)
                }
            )
        }
        // ---------------- Botão "◀ AO VIVO" (canto inferior direito) ----------------
        if (offsetXCandles > 0f) {
            val label = "◀ AO VIVO"
            val tw = smallPaint.measureText(label) + dp(14f)
            val base = baseTotal - timeAxisH - dp(4f)
            aoVivoRect.set(right - tw, base - dp(16f), right, base)
            tagBgPaint.color = Color.parseColor("#1D4ED8")
            canvas.drawRoundRect(aoVivoRect, dp(5f), dp(5f), tagBgPaint)
            canvas.drawText(label, aoVivoRect.left + dp(7f), base - dp(5f), Paint(smallPaint).apply {
                color = Color.WHITE; isFakeBoldText = true
            })
        } else {
            aoVivoRect.setEmpty()
        }
    }

    /** Reposiciona para o último candle (toque em "◀ AO VIVO"). */
    fun irAoVivo() {
        offsetXCandles = 0f
        crosshairIndex = -1
        invalidate()
    }
}
