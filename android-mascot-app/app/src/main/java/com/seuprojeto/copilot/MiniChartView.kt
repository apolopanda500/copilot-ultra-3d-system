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
 *  - Médias móveis EMA9 / EMA21 (toque na legenda liga/desliga)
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
import android.graphics.Typeface
import android.view.MotionEvent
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
data class CandleOhlcSimples(val open: Float, val high: Float, val low: Float, val close: Float)

class MiniChartView(
    context: Context,
    symbolInicial: String = "XAUUSD"
) : View(context) {

    @Volatile private var symbol: String = symbolInicial.trim().ifBlank { "XAUUSD" }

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
    private var visibleCountFloat = 60f       // escala contínua do pinch (sem saltos de 1 vela)
    private var offsetXCandles = 0f        // Câmera livre: 0 = live, >0 = passado, <0 = futuro
    private var panRestante = 0f          // sobra fracionária do arrasto (pan fino)
    private var crosshairX = -1f
    private var crosshairY = -1f
    private var mostrarCrosshair = false
    private var arrastandoCrosshair = false
    private var longPressAtivo = false
    private val longPressRunnable = Runnable {
        if (!isPinching && !arrastandoEixoPreco) {
            val modoLp = try { com.seuprojeto.copilot.ui.design.ChartScriptAndDrawingEngine.modoDesenho } catch (_: Exception) { com.seuprojeto.copilot.ui.design.ModoDesenhoChart.NAVEGAR }
            if (modoLp == com.seuprojeto.copilot.ui.design.ModoDesenhoChart.NAVEGAR) {
                mostrarCrosshair = true
                arrastandoCrosshair = true
                longPressAtivo = true
                crosshairX = lastTouchXDown.coerceIn(padLeft, (width - axisW).toFloat())
                crosshairY = lastTouchYDown.coerceIn(lastTopo, (height - dp(22f)).toFloat())
                try { performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS) } catch (_: Exception) {}
                invalidate()
            }
        }
    }
    private var lastTouchXDown = 0f
    private var lastTouchYDown = 0f
    private var mostrarMedias = true

    // ---------------- Escala de preço livre (eixo direito estilo TradingView) ----------------
    private var offsetYPreco = 0f          // Offset vertical livre da escala de preço
    private var zoomHorizontal = 1.0f      // Largura dos candles (pinch horizontal)
    private var zoomVertical = 1.0f        // Escala de altura dos candles (arraste no eixo/pinch)
    private var precoAuto: Boolean = true
    private var usuarioNavegandoPassado = false

    // ---------------- Modo VIVO / LIVRE ----------------
    // VIVO: câmera travada na borda ao vivo (qualquer arrasto destrava).
    // LIVRE: navegação livre; os dados continuam em tempo real.
    // Não existe retorno automático por tempo.
    @Volatile private var seguirAoVivoSempre: Boolean = false

    /** Tela cheia limpa estilo MT5/XM: sem HUD/heatmap/tags/bolhas sobre as velas (só o gráfico). */
    @Volatile var modoTelaCheiaLimpa: Boolean = false
    /** Liga/desliga somente o calor lateral (sem ativar VPVR/overlays no meio das velas). */
    @Volatile var mostrarCalorLateral: Boolean = true

    /** Cabeçalho interno de 1 linha estilo XM/TradingView (quando usado com a barra superior XM). */
    @Volatile var modoCabecalhoCompactoXm: Boolean = false

    /** Callback disparado a cada tick ao vivo para atualizar Bid/Ask na boleta XM. */
    var onPrecoAoVivoListener: ((precoAtual: Double, variacaoPct: Double) -> Unit)? = null
    private val aoVivoSempreRect = RectF()
    // Último preço recebido por streaming (tick a tick), se houver.
    @Volatile private var ultimoPrecoVivo: Double = 0.0
    private var lastTouchX = 0f
    private var lastTouchY = 0f
    private var arrastandoEixoPreco = false
    private var isPinching = false
    private var ultimoToqueMs = 0L
    private var ultimoToqueX = 0f
    private var ultimoToqueY = 0f
    private val autoRect = RectF()
    private var lastMaxVal = 1.0
    private var lastMinVal = 0.0
    private var lastTopo = 0f
    private var lastPrecoH = 1f
    private var lastInicio = 0
    private var lastFimDados = 0
    private var lastFimJanela = 0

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

    // ---------------- Para gestos de rolagem vertical sobre o gráfico ----------------
private fun sp(v: Float) = v * d * 0.96f

    private val headerH get() = if (modoCabecalhoCompactoXm) dp(24f) else dp(62f)
    private val timeAxisH get() = dp(18f)
    private val axisW get() = dp(58f)
    private val padLeft get() = dp(8f)

    // ---------------- Paints ----------------
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2A2E39"); strokeWidth = max(1f, d * 0.7f); style = Paint.Style.STROKE
    }
    private val gridVerticalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1E222D"); strokeWidth = max(1f, d * 0.6f); style = Paint.Style.STROKE
    }
    private val separadorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#223044"); strokeWidth = max(1f, d * 0.8f); style = Paint.Style.STROKE
    }
    private val altaPaint = Paint().apply {
        color = Color.parseColor("#00E676"); style = Paint.Style.FILL
    }
    private val baixaPaint = Paint().apply {
        color = Color.parseColor("#FF1744"); style = Paint.Style.FILL
    }
    private val pavioAlta = Paint().apply {
        color = Color.parseColor("#69F0AE"); strokeWidth = max(1.4f, d * 1.15f); style = Paint.Style.STROKE
    }
    private val pavioBaixa = Paint().apply {
        color = Color.parseColor("#FF5252"); strokeWidth = max(1.4f, d * 1.15f); style = Paint.Style.STROKE
    }
    private val volAltaPaint = Paint().apply {
        color = Color.parseColor("#5500E676"); style = Paint.Style.FILL
    }
    private val volBaixaPaint = Paint().apply {
        color = Color.parseColor("#55FF1744"); style = Paint.Style.FILL
    }

    // Bolhas de cluster de volume (candles >= 1.8x a média) — paints reutilizados (zero-GC).
    // Calor lateral estilo Live BTC (paints reutilizados, zero-GC por frame).
    private val lateralHeatBgPaint = Paint().apply { style = Paint.Style.FILL }
    private val lateralHeatBorderPaint = Paint().apply { style = Paint.Style.STROKE; strokeWidth = 1f }
    private val lateralHeatTxtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = sp(7.5f)
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textAlign = Paint.Align.LEFT
    }

    private val bubblePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val bubbleTxtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; isFakeBoldText = true; textAlign = Paint.Align.CENTER
    }

    private val volMediaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F59E0B"); strokeWidth = max(1f, d * 0.8f); style = Paint.Style.STROKE
    }
    private val ema9Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F59E0B"); strokeWidth = max(1.4f, d * 1.1f)
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
    }
    private val ema21Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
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
        color = Color.parseColor("#B4C4DA"); textSize = sp(9.5f); textAlign = Paint.Align.RIGHT
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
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
        color = Color.parseColor("#7C93B2"); textSize = sp(8f); isFakeBoldText = true
    }
    private val linhaPrecoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#38BDF8"); strokeWidth = max(1f, d * 0.8f); style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(dp(6f), dp(5f)), 0f)
    }
    private val crosshairPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9FB3C8"); strokeWidth = max(1f, d * 0.8f); style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(dp(4f), dp(4f)), 0f)
    }
    private val tagBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val tagTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textSize = sp(9f); isFakeBoldText = true; textAlign = Paint.Align.CENTER
    }
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val mediaPath = Path()

    // Zero-GC no onDraw: paints/formatters/rect reutilizados durante pan, pinch e streaming.
    private val rectTmp = RectF()
    private val bordaFramePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = dp(1.2f) }
    private val axisBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val bordaEixoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = dp(1.2f) }
    private val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = dp(1f) }
    private val linhaAtualPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = max(1f, d * 0.7f)
        pathEffect = DashPathEffect(floatArrayOf(dp(4f), dp(3f)), 0f)
    }
    private val tagRightTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textSize = sp(8.5f); typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.RIGHT
    }
    private val clockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E2E8F0"); textSize = sp(7.0f)
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD); textAlign = Paint.Align.RIGHT
    }
    private val clockBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val scrollBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val scrollFgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val comparePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = max(1.5f, d * 1.2f); color = Color.parseColor("#FF9100") }

    // Throttle de ticks de rede: durante gesto (pan/pinch) redesenha a cada frame;
    // fora de gesto, agrupa ticks em ~15 FPS (65 ms) em vez de invalidar a cada pacote.
    private var emGestoToque = false
    private var tickInvalidatePend = false
    private val tickInvalidateRunnable = Runnable {
        tickInvalidatePend = false
        postInvalidateOnAnimation()
    }

    private fun invalidateCoalescedDeTick() {
        if (emGestoToque) {
            postInvalidateOnAnimation()
            return
        }
        if (tickInvalidatePend) return
        tickInvalidatePend = true
        postDelayed(tickInvalidateRunnable, 65L)
    }
    private val chipCenterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val emptyTitlePaint = Paint(textPaint).apply { textSize = sp(13f); color = Color.parseColor("#F87171") }
    private val areaFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val areaLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = max(1.8f, d * 1.4f); color = Color.parseColor("#00E5FF") }
    private val areaPath = Path()
    private val areaFillPath = Path()
    private val crosshairTimePaint = Paint(timePaint).apply { color = Color.WHITE }
    private val footerPaint = Paint(smallPaint).apply { color = Color.parseColor("#64748B") }
    private val fmtAno = SimpleDateFormat("yyyy", Locale.US)
    private val fmtClock = SimpleDateFormat("HH:mm:ss", Locale.US)

    private val fmtData = SimpleDateFormat("dd/MM", Locale.getDefault())
    private val fmtDataAno = SimpleDateFormat("MM/yy", Locale.getDefault())
    private val fmtDataHora = SimpleDateFormat("dd/MM/yy", Locale.getDefault())
    private val fmtHora = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val fmtDataHoraIntra = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())

    // Gestos 2 dedos: pan livre + zoom contínuo X (tempo) e Y (preço), focal ancorado
    private var lastPinchSpanX = 0f
    private var lastPinchSpanY = 0f
    private var lastPinchSpanDiag = 0f
    private var lastPinchMidX = 0f
    private var lastPinchMidY = 0f

    private fun atualizarPinchRefs(ev: MotionEvent) {
        if (ev.pointerCount < 2) return
        val dx = abs(ev.getX(0) - ev.getX(1))
        val dy = abs(ev.getY(0) - ev.getY(1))
        lastPinchSpanDiag = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(dp(24f))
        lastPinchSpanX = dx.coerceAtLeast(dp(18f))
        lastPinchSpanY = dy.coerceAtLeast(dp(18f))
        lastPinchMidX = (ev.getX(0) + ev.getX(1)) / 2f
        lastPinchMidY = (ev.getY(0) + ev.getY(1)) / 2f
        visibleCountFloat = visibleCount.toFloat()
    }

    private fun aplicarPinch(ev: MotionEvent) {
        if (ev.pointerCount < 2) return
        if (lastPinchSpanDiag <= 0f) { atualizarPinchRefs(ev); return }
        val dx = abs(ev.getX(0) - ev.getX(1))
        val dy = abs(ev.getY(0) - ev.getY(1))
        val diag = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(dp(24f))
        val spanX = dx.coerceAtLeast(dp(18f))
        val spanY = dy.coerceAtLeast(dp(18f))
        val midX = (ev.getX(0) + ev.getX(1)) / 2f
        val midY = (ev.getY(0) + ev.getY(1)) / 2f

        // Gesto predominantemente horizontal, vertical ou diagonal uniforme (pinch natural).
        val razaoGestual = dx / dy.coerceAtLeast(1f)
        val fatorDiag = (diag / lastPinchSpanDiag).coerceIn(0.75f, 1.35f)
        val fx = when {
            razaoGestual > 2.2f -> (spanX / lastPinchSpanX).coerceIn(0.75f, 1.35f)
            razaoGestual < 0.45f -> 1f
            else -> fatorDiag
        }
        val fy = when {
            razaoGestual < 0.45f -> (spanY / lastPinchSpanY).coerceIn(0.75f, 1.35f)
            razaoGestual > 2.2f -> 1f
            else -> 1f + (fatorDiag - 1f) * 0.55f
        }

        // 1. Zoom horizontal contínuo (Float) ancorado no ponto médio X entre os dedos:
        //    o candle sob midX fica parado na tela durante o zoom (sem saltos de 1 vela).
        val maxCandlesVis = max(12, closes.size.coerceAtMost(240)).toFloat()
        val antesVis = visibleCountFloat
        visibleCountFloat = (visibleCountFloat / fx).coerceIn(10f, maxCandlesVis)
        val novoInt = visibleCountFloat.roundToInt().coerceIn(12, maxCandlesVis.toInt())
        if (novoInt != visibleCount) {
            val chartW = (width - padLeft - axisW).toFloat()
            val fracMidX = if (chartW > 1f) ((midX - padLeft) / chartW).coerceIn(0f, 1f) else 0.5f
            offsetXCandles += (antesVis - visibleCountFloat) * (1f - fracMidX)
            visibleCount = novoInt
            clampOffset()
        }

        // 2. Zoom vertical contínuo na escala de preço.
        if (abs(fy - 1f) > 0.002f) {
            zoomVertical = (zoomVertical * fy).coerceIn(0.2f, 25f)
            precoAuto = false
        }

        // 3. Pan suave com 2 dedos pelo ponto médio.
        val mdx = midX - lastPinchMidX
        val mdy = midY - lastPinchMidY
        if (abs(mdx) > 0.2f) {
            aplicarPanPixels(mdx)
            usuarioNavegandoPassado = true
        }
        if (abs(mdy) > 0.2f) {
            val precoH = precoAltura()
            if (precoH > 0f) {
                offsetYPreco += (mdy / precoH) * (1f / zoomVertical)
                offsetYPreco = offsetYPreco.coerceIn(-8f, 8f)
                precoAuto = false
            }
        }

        lastPinchSpanX = spanX
        lastPinchSpanY = spanY
        lastPinchSpanDiag = diag
        lastPinchMidX = midX
        lastPinchMidY = midY
        arrastou = true
        postInvalidateOnAnimation()
    }

    init {
        instanciaVisivel = java.lang.ref.WeakReference(this)
        restaurarCallbackGrafico()
        // Gestos: 1 dedo pan/crosshair, 2 dedos pan+zoom X/Y, duplo toque reseta/crosshair.
        setOnTouchListener { _, event ->
            // Prioridade máxima para pinch/zoom de 2 dedos: estudos/divisórias nunca travam o gesto.
            if (event.pointerCount >= 2 || isPinching) {
                when (event.actionMasked) {
                    MotionEvent.ACTION_POINTER_DOWN -> {
                        parent?.requestDisallowInterceptTouchEvent(true)
                        removeCallbacks(longPressRunnable)
                        pararFling()
                        isPinching = true
                        gestoDefinido = true
                        arrastou = true
                        arrastandoCrosshair = false
                        longPressAtivo = false
                        atualizarPinchRefs(event)
                        return@setOnTouchListener true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        parent?.requestDisallowInterceptTouchEvent(true)
                        if (event.pointerCount >= 2) aplicarPinch(event)
                        return@setOnTouchListener true
                    }
                    MotionEvent.ACTION_POINTER_UP -> {
                        val remaining = event.pointerCount - 1
                        if (remaining <= 1) {
                            val idx = if (event.actionIndex == 0) 1 else 0
                            if (idx < event.pointerCount) {
                                lastPanX = event.getX(idx)
                                lastPanY = event.getY(idx)
                                downX = lastPanX
                                downY = lastPanY
                            }
                            isPinching = false
                            panRestante = 0f
                            velocityTracker?.clear() // sem fling falso ao soltar o 2º dedo
                        } else {
                            atualizarPinchRefs(event)
                        }
                        return@setOnTouchListener true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        emGestoToque = false
                        isPinching = false
                        arrastou = false
                        panRestante = 0f
                        velocityTracker?.recycle()
                        velocityTracker = null
                        parent?.requestDisallowInterceptTouchEvent(false)
                        return@setOnTouchListener true
                    }
                }
            }

            // Divisórias internas arrastáveis (Velas ↔ Indicadores, VOL ↔ RSI ↔ MACD)
            run {
                // A divisoria principal e desenhada no fim das velas (precoBottom)
                // e os sub-indicadores ocupam ate a area de tempo. O toque usa as
                // MESMAS coordenadas do desenho.
                val subTopo = lastTopo + lastPrecoH
                val subFundo = height.toFloat() - timeAxisH
                val subs = buildList {
                    if (runCatching { com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.isIndicadorAtivo("VOL") }.getOrDefault(true)) add("VOL")
                    if (runCatching { com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.isIndicadorAtivo("RSI_14") }.getOrDefault(false)) add("RSI")
                    if (runCatching { com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.isIndicadorAtivo("MACD") }.getOrDefault(false)) add("MACD")
                }
                if (com.seuprojeto.copilot.ui.design.ResizablePaneAndSubIndicatorEngine.processarArrasteDivisorInterno(
                        context, event, subs, lastTopo, subTopo, subFundo
                    ) { invalidate() }
                ) {
                    parent?.requestDisallowInterceptTouchEvent(true)
                    return@setOnTouchListener true
                }
            }

            // Modo estudo/desenho ou seleção/edição de objetos no gráfico
            run {
                val rightChart = (width - axisW).toFloat()
                val bottomChart = lastTopo + lastPrecoH
                val consumido = com.seuprojeto.copilot.ui.design.ChartInteractiveDrawingToolsEngine.processarToqueEstudo(
                    event = event,
                    simbolo = symbol.ifBlank { "ATIVO" },
                    startIdx = lastInicio,
                    endIdx = if (lastFimJanela > lastInicio) lastFimJanela else lastFimDados,
                    minPreco = lastMinVal,
                    maxPreco = lastMaxVal,
                    highs = highs,
                    lows = lows,
                    left = padLeft,
                    top = lastTopo,
                    right = rightChart,
                    bottom = bottomChart
                ) { invalidate() }
                if (consumido) {
                    parent?.requestDisallowInterceptTouchEvent(true)
                    return@setOnTouchListener true
                }
            }
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    emGestoToque = true
                    pararFling()
                    velocityTracker?.recycle()
                    velocityTracker = VelocityTracker.obtain().apply { addMovement(event) }
                    lastPanX = event.x; lastPanY = event.y; downX = event.x; downY = event.y
                    downTime = System.currentTimeMillis()
                    gestoDefinido = false; gestoVertical = false; arrastou = false; isPinching = false
                    arrastandoEixoPreco = width > 0 && event.x >= width - axisW - dp(6f)
                    arrastandoCrosshair = false; longPressAtivo = false
                    lastTouchXDown = event.x; lastTouchYDown = event.y
                    removeCallbacks(longPressRunnable)
                    if (!arrastandoEixoPreco) postDelayed(longPressRunnable, 420L)
                    // Dentro do gráfico: captura gestos (pan/zoom/linhas). Para rolar a página, use a margem fora do gráfico.
                    parent?.requestDisallowInterceptTouchEvent(true)
                    true
                }
                MotionEvent.ACTION_POINTER_DOWN -> {
                    parent?.requestDisallowInterceptTouchEvent(true)
                    removeCallbacks(longPressRunnable)
                    isPinching = true; gestoDefinido = true; arrastou = true
                    arrastandoCrosshair = false; longPressAtivo = false
                    atualizarPinchRefs(event)
                    velocityTracker?.addMovement(event)
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    parent?.requestDisallowInterceptTouchEvent(true)
                    velocityTracker?.addMovement(event)
                    if (event.pointerCount >= 2) { isPinching = true; gestoDefinido = true; aplicarPinch(event); return@setOnTouchListener true }
                    if (isPinching) { lastPanX = event.x; lastPanY = event.y; return@setOnTouchListener true }
                    val dxTotal = event.x - downX; val dyTotal = event.y - downY
                    if (!arrastandoCrosshair && (abs(dxTotal) > touchSlop || abs(dyTotal) > touchSlop)) removeCallbacks(longPressRunnable)
                    if (arrastandoCrosshair) {
                        gestoDefinido = true; arrastou = true
                        crosshairX = event.x.coerceIn(padLeft, (width - axisW).toFloat())
                        crosshairY = event.y.coerceIn(lastTopo, (height - dp(22f)).toFloat())
                        lastPanX = event.x; lastPanY = event.y; invalidate(); return@setOnTouchListener true
                    }
                    if (!gestoDefinido) {
                        if (abs(dxTotal) > touchSlop || abs(dyTotal) > touchSlop) { gestoDefinido = true; arrastou = true; if (!longPressAtivo) mostrarCrosshair = false }
                        else return@setOnTouchListener true
                    }
                    val dxPasso = event.x - lastPanX; val dyPasso = event.y - lastPanY
                    if (arrastandoEixoPreco) {
                        // Arrasto na coluna de preço = UM único zoom vertical (exponencial).
                        // Puxar para baixo afasta a escala (zoom out); para cima aproxima.
                        // Antes o gesto mexia em dois fatores opostos e brigava consigo mesmo.
                        if (abs(dyPasso) > 0f) {
                            val fator = kotlin.math.exp((dyPasso / dp(200f)).toDouble()).toFloat()
                            zoomVertical = (zoomVertical / fator).coerceIn(0.2f, 25f)
                            precoAuto = false
                            invalidate()
                        }
                    } else {
                        if (abs(dxPasso) > 0f) { aplicarPanPixels(dxPasso); usuarioNavegandoPassado = true }
                        if (abs(dyPasso) > 0f) {
                            val precoH = precoAltura()
                            if (precoH > 0f) { offsetYPreco += (dyPasso / precoH) * (1f / zoomVertical); offsetYPreco = offsetYPreco.coerceIn(-8f, 8f); precoAuto = false }
                        }
                        if (abs(dxPasso) > 0f || abs(dyPasso) > 0f) invalidate()
                    }
                    lastPanX = event.x; lastPanY = event.y; true
                }
                MotionEvent.ACTION_POINTER_UP -> {
                    velocityTracker?.addMovement(event)
                    val remaining = event.pointerCount - 1
                    if (remaining <= 1) {
                        val idx = if (event.actionIndex == 0) 1 else 0
                        if (idx < event.pointerCount) { lastPanX = event.getX(idx); lastPanY = event.getY(idx); downX = lastPanX; downY = lastPanY }
                        isPinching = false; panRestante = 0f
                    } else atualizarPinchRefs(event)
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    emGestoToque = false
                    removeCallbacks(longPressRunnable)
                    val wasCrosshairDrag = arrastandoCrosshair
                    val wasPinching = isPinching
                    isPinching = false
                    val actionUp = event.actionMasked == MotionEvent.ACTION_UP
                    if (actionUp) velocityTracker?.addMovement(event)
                    val vx = if (actionUp) velocityTracker?.let { it.computeCurrentVelocity(1000, 6000f); it.xVelocity } ?: 0f else 0f
                    velocityTracker?.recycle(); velocityTracker = null
                    val dt = System.currentTimeMillis() - downTime
                    val tapX = event.x; val tapY = event.y
                    val foiToque = actionUp && !arrastou && !wasPinching && dt < 320L && abs(tapX - downX) < touchSlop && abs(tapY - downY) < touchSlop
                    val agoraMs = System.currentTimeMillis()
                    val duploToque = foiToque && agoraMs - ultimoToqueMs < 320L && abs(tapX - ultimoToqueX) < touchSlop * 2f && abs(tapY - ultimoToqueY) < touchSlop * 2f
                    if (duploToque) {
                        if (mostrarCrosshair) { mostrarCrosshair = false; arrastandoCrosshair = false; invalidate() } else resetEscalaPreco()
                        ultimoToqueMs = 0L
                    } else if (foiToque) {
                        ultimoToqueMs = agoraMs; ultimoToqueX = tapX; ultimoToqueY = tapY
                        when {
                            aoVivoSempreRect.contains(tapX, tapY) -> {
                                if (seguirAoVivoSempre) {
                                    // Destrava a câmera sem mexer nos dados.
                                    seguirAoVivoSempre = false
                                    invalidate()
                                } else {
                                    seguirAoVivoSempre = true
                                    irAoVivo()
                                }
                            }
                            autoRect.contains(tapX, tapY) -> resetEscalaPreco()
                            offsetXCandles != -8f && aoVivoRect.contains(tapX, tapY) -> irAoVivo()
                            legendaEmaRect.contains(tapX, tapY) -> {
                                val novo = !(com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.isIndicadorAtivo("EMA_9") || com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.isIndicadorAtivo("EMA_21"))
                                com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.LISTA_INDICADORES.find { it.id == "EMA_9" }?.ativo = novo
                                com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.LISTA_INDICADORES.find { it.id == "EMA_21" }?.ativo = novo
                                com.seuprojeto.copilot.ui.design.ChartProAnalyticsOverlay.mostrarEma9e21 = novo
                                mostrarMedias = novo; invalidate()
                            }
                            else -> {
                                val slot = slotWidth(); val (inicio, fim) = janela()
                                val modo = try { com.seuprojeto.copilot.ui.design.ChartScriptAndDrawingEngine.modoDesenho } catch (_: Exception) { com.seuprojeto.copilot.ui.design.ModoDesenhoChart.NAVEGAR }
                                if (slot > 0f && fim > inicio) {
                                    val idx = inicio + ((tapX - padLeft) / slot).toInt().coerceIn(0, fim - inicio - 1)
                                    val modoDesenho = modo != com.seuprojeto.copilot.ui.design.ModoDesenhoChart.NAVEGAR
                                    val idxSafe = if (modoDesenho) idx.coerceIn(0, (fim - 1).coerceAtLeast(0)) else idx.coerceIn(0, (closes.size - 1).coerceAtLeast(0))
                                    if (modoDesenho) {
                                        val preco = lastMaxVal - ((tapY - lastTopo) / lastPrecoH.coerceAtLeast(1f)) * (lastMaxVal - lastMinVal)
                                        val msg = try {
                                            com.seuprojeto.copilot.ui.design.ChartScriptAndDrawingEngine.adicionarPontoToque(idxSafe, preco)
                                        } catch (_: Exception) { "" }
                                        if (msg.isNotBlank()) {
                                            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                        invalidate()
                                    } else { crosshairX = tapX; crosshairY = tapY; mostrarCrosshair = true; invalidate() }
                                }
                            }
                        }
                    }
                    if (actionUp && !wasPinching && arrastou && !wasCrosshairDrag) iniciarFling(vx)
                    gestoDefinido = false; gestoVertical = false; arrastou = false
                    arrastandoEixoPreco = false; arrastandoCrosshair = false; longPressAtivo = false
                    panRestante = 0f
                    parent?.requestDisallowInterceptTouchEvent(false)
                    true
                }
                else -> false
            }
        }
    }

    private fun restaurarCallbackGrafico() {
        runCatching { com.seuprojeto.copilot.ui.design.ChartScriptAndDrawingEngine.onGraficoAtualizado = { postInvalidateOnAnimation() } }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        restaurarCallbackGrafico()
    }

    override fun onDetachedFromWindow() {
        pararFling()
        velocityTracker?.recycle()
        velocityTracker = null
        removeCallbacks(longPressRunnable)
        removeCallbacks(tickInvalidateRunnable)
        tickInvalidatePend = false
        emGestoToque = false
        runCatching { com.seuprojeto.copilot.ui.design.ChartScriptAndDrawingEngine.onGraficoAtualizado = null }
        super.onDetachedFromWindow()
    }

    /** Rótulo do timeframe dos candles atualmente exibidos (ex.: "1m", "1H", "1D"). */
    fun rotuloTimeframeAtual(): String = rotuloTf

    // Calor lateral (estilo Live BTC): faixas térmicas com valores reais DENTRO da coluna do eixo,
    // sem poluir o meio das velas. Cache de 1s (clusters do DOM são recalculados por chamada).
    private val lateralHeatYs = FloatArray(16)
    private var lateralHeatCount = 0

    private class BinPerfilReal(
        val precoLow: Double,
        val precoHigh: Double,
        val total: Double,
        val compra: Double,
        val venda: Double
    )
    private var perfilRealCache: List<BinPerfilReal> = emptyList()
    private var perfilRealDensMax: Double = 0.0
    private var perfilRealPocIdx: Int = -1
    private var perfilRealChave: String = ""
    private var perfilRealUltimaAtualizacaoMs: Long = 0L

    /** Marcas/peso de liquidações só aparecem com o item LIQUIDACOES ativo E a flag do Radar ligada. */
    private fun liquidacoesExibicaoAtiva(): Boolean {
        val wsOk = runCatching {
            com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.LISTA_INDICADORES
                .firstOrNull { it.id == "LIQUIDACOES" }?.ativo
        }.getOrNull() ?: true
        val radarOk = runCatching {
            com.seuprojeto.copilot.automation.engine.RealtimeLiquidationRadarEngine.exibirMarcasNoGrafico
        }.getOrDefault(true)
        return wsOk && radarOk
    }

    /** Reconstrói (somente quando os dados mudam) o perfil ancorado em níveis reais de preço. */
    private fun reconstruirPerfilRealSeNecessario() {
        val liqAtiva = liquidacoesExibicaoAtiva()
        if (closes.isEmpty() || highs.isEmpty() || lows.isEmpty()) {
            perfilRealCache = emptyList()
            perfilRealDensMax = 0.0
            perfilRealPocIdx = -1
            return
        }

        val volSum = if (volumes.isEmpty()) 0.0 else volumes.sumOf { if (it.isFinite()) it else 0.0 }
        val hiMax = highs.maxOrNull() ?: 0.0
        val loMin = lows.minOrNull() ?: 0.0
        val chaveDados = "${symbol}_${closes.size}_${closes.lastOrNull()}_${hiMax}_${loMin}_${volSum}_${closes.lastIndex}_liq:$liqAtiva"

        val agora = System.currentTimeMillis()
        if (chaveDados == perfilRealChave && perfilRealCache.isNotEmpty()) return
        // Atualiza liquidações/clusters/DOM reais ao menos a cada 700ms mesmo sem novo candle.
        if (chaveDados == perfilRealChave && (agora - perfilRealUltimaAtualizacaoMs) < 700L && perfilRealCache.isNotEmpty()) return
        perfilRealChave = chaveDados
        perfilRealUltimaAtualizacaoMs = agora

        val globalMin = loMin
        val globalMax = hiMax
        val globalRange = globalMax - globalMin
        if (globalRange <= 0.0 || !globalRange.isFinite()) return

        val numBins = 96
        val binStep = globalRange / numBins
        val somaTotal = DoubleArray(numBins)
        val somaCompra = DoubleArray(numBins)
        val somaVenda = DoubleArray(numBins)

        // 1. Volume-at-price real sobre TODAS as velas carregadas (não só as visíveis).
        for (i in closes.indices) {
            val lo = lows.getOrNull(i) ?: closes[i]
            val hi = highs.getOrNull(i) ?: closes[i]
            val precoRef = closes[i].coerceAtLeast(1.0)
            val volVela = volumes.getOrNull(i) ?: 0.0
            val peso = when {
                volVela > 0.0 && volVela.isFinite() -> volVela * precoRef
                hi > lo -> (hi - lo) * precoRef
                else -> precoRef
            }
            if (peso <= 0.0 || !peso.isFinite()) continue
            val bLo = (((lo - globalMin) / binStep).toInt()).coerceIn(0, numBins - 1)
            val bHi = (((hi - globalMin) / binStep).toInt()).coerceIn(0, numBins - 1)
            val qtd = (bHi - bLo + 1).coerceAtLeast(1)
            val compra = closes[i] >= (opens.getOrNull(i) ?: closes[i])
            val fatia = peso / qtd
            for (b in bLo..bHi) {
                somaTotal[b] += fatia
                if (compra) somaCompra[b] += fatia else somaVenda[b] += fatia
            }
        }

        // 2. Liquidações reais + clusters + DOM ancorados no preço exato.
        fun adicionarNivelFixo(preco: Double, valorUsd: Double, peso: Double, compra: Boolean) {
            if (preco !in globalMin..globalMax || valorUsd <= 0.0 || !valorUsd.isFinite()) return
            val b = (((preco - globalMin) / binStep).toInt()).coerceIn(0, numBins - 1)
            val v = valorUsd * peso
            somaTotal[b] += v
            if (compra) somaCompra[b] += v else somaVenda[b] += v
        }
        val baseAtivo = symbol.replace("-", "").replace("/", "").uppercase(Locale.US)
            .removeSuffix("USDT").removeSuffix("USD")
        if (liqAtiva) {
            runCatching {
                val liqs = com.seuprojeto.copilot.automation.engine.RealtimeLiquidationRadarEngine.obterUltimasLiquidacoes()
                val filtradas = liqs.filter { baseAtivo.isEmpty() || it.simbolo.startsWith(baseAtivo, ignoreCase = true) }
                for (item in (if (filtradas.isNotEmpty()) filtradas else liqs)) {
                    adicionarNivelFixo(item.preco, item.valorUsd, 8.0, compra = !item.isLongLiq)
                }
            }
        }
        runCatching {
            for (c in com.seuprojeto.copilot.automation.engine.InstitutionalOrderflowTerminalEngine.obterClustersSnapshot()) {
                adicionarNivelFixo(c.preco, c.valorUsd, 5.0, compra = c.isShortLiq)
            }
        }
        runCatching {
            for (n in com.seuprojeto.copilot.automation.engine.InstitutionalOrderflowTerminalEngine.obterDomSnapshot()) {
                adicionarNivelFixo(n.preco, n.qtdBid * n.preco, 2.5, compra = true)
                adicionarNivelFixo(n.preco, n.qtdAsk * n.preco, 2.5, compra = false)
            }
        }

        fun suavizar(v: DoubleArray): DoubleArray {
            val out = DoubleArray(numBins)
            for (b in 0 until numBins) {
                var s = 0.0
                var w = 0.0
                for (k in -1..1) {
                    val j = b + k
                    if (j in 0 until numBins) {
                        val pp = if (k == 0) 2.0 else 1.0
                        s += v[j] * pp
                        w += pp
                    }
                }
                out[b] = if (w > 0.0) s / w else 0.0
            }
            return out
        }
        val totS = suavizar(somaTotal)
        val compS = suavizar(somaCompra)
        val vendS = suavizar(somaVenda)

        var maxD = 0.0
        var poc = -1
        val lista = ArrayList<BinPerfilReal>(numBins)
        for (b in 0 until numBins) {
            val pLow = globalMin + b * binStep
            val pHigh = pLow + binStep
            if (totS[b] > maxD) {
                maxD = totS[b]
                poc = b
            }
            lista.add(BinPerfilReal(pLow, pHigh, totS[b], compS[b], vendS[b]))
        }
        perfilRealCache = lista
        perfilRealDensMax = maxD
        perfilRealPocIdx = poc
    }

    /** Calor das zonas reais de acumulação/distribuição dentro da barra lateral direita. */
    private fun desenharCalorNaBarraLateral(
        canvas: Canvas,
        axisLeft: Float,
        axisRight: Float,
        topo: Float,
        precoBottom: Float,
        minVal: Double,
        maxVal: Double,
        barraBottom: Float = precoBottom
    ) {
        lateralHeatCount = 0
        val range = maxVal - minVal
        if (range <= 0.0 || precoBottom <= topo || axisRight <= axisLeft + dp(4f)) return
        val precoH = precoBottom - topo

        reconstruirPerfilRealSeNecessario()
        val bins = perfilRealCache
        val densMax = perfilRealDensMax
        if (bins.isEmpty() || densMax <= 0.0) return

        fun yPreco(v: Double): Float = (topo + ((maxVal - v) / range) * precoH).toFloat()

        fun corPerfil(t: Float): Int {
            val x = t.coerceIn(0f, 1f)
            return when {
                x < 0.28f -> misturarCor(Color.parseColor("#6D28D9"), Color.parseColor("#A855F7"), x / 0.28f)
                x < 0.50f -> misturarCor(Color.parseColor("#A855F7"), Color.parseColor("#0284C7"), (x - 0.28f) / 0.22f)
                x < 0.68f -> misturarCor(Color.parseColor("#0284C7"), Color.parseColor("#10B981"), (x - 0.50f) / 0.18f)
                x < 0.85f -> misturarCor(Color.parseColor("#10B981"), Color.parseColor("#FACC15"), (x - 0.68f) / 0.17f)
                else -> misturarCor(Color.parseColor("#FACC15"), Color.parseColor("#EF4444"), (x - 0.85f) / 0.15f)
            }
        }

        val ribbonW = dp(3f)
        val limiarZona = densMax * 0.55

        canvas.save()

        // 1. Bins ancorados na faixa real de preço [precoLow..precoHigh] (não mudam no pan/zoom).
        val totalArr = DoubleArray(bins.size) { bins[it].total }
        for (i in bins.indices) {
            val bin = bins[i]
            if (bin.precoHigh < minVal || bin.precoLow > maxVal) continue
            val yTop = yPreco(bin.precoHigh).coerceIn(topo, precoBottom)
            val yBot = yPreco(bin.precoLow).coerceIn(topo, precoBottom)
            if (yBot <= yTop) continue

            val bruto = bin.total / densMax
            val t = max(Math.pow(bruto, 0.50).toFloat(), 0.14f)
            val cor = corPerfil(t)
            val alfa = (65 + 120f * t).toInt().coerceIn(55, 195)
            lateralHeatBgPaint.color = Color.argb(alfa, Color.red(cor), Color.green(cor), Color.blue(cor))
            rectTmp.set(axisLeft, yTop, axisRight, yBot + 0.6f)
            canvas.drawRect(rectTmp, lateralHeatBgPaint)

            // Ribbons direcionais ancorados no preço.
            if (bin.total > 0.0) {
                val shareV = (bin.venda / bin.total).toFloat().coerceIn(0f, 1f)
                val shareC = (bin.compra / bin.total).toFloat().coerceIn(0f, 1f)
                val intBase = (bin.total / densMax).toFloat().coerceIn(0f, 1f)
                if (shareV > 0.08f) {
                    lateralHeatBgPaint.color = Color.argb((65 + 145 * shareV * intBase).toInt().coerceIn(35, 210), 239, 68, 68)
                    rectTmp.set(axisLeft, yTop, axisLeft + ribbonW, yBot + 0.6f)
                    canvas.drawRect(rectTmp, lateralHeatBgPaint)
                }
                if (shareC > 0.08f) {
                    lateralHeatBgPaint.color = Color.argb((65 + 145 * shareC * intBase).toInt().coerceIn(35, 210), 34, 197, 94)
                    rectTmp.set(axisRight - ribbonW, yTop, axisRight, yBot + 0.6f)
                    canvas.drawRect(rectTmp, lateralHeatBgPaint)
                }
            }

            // Zona de acumulação real > 55% do pico.
            if (bin.total >= limiarZona) {
                lateralHeatBgPaint.color = Color.argb(26, 250, 204, 21)
                rectTmp.set(axisLeft, yTop, axisRight, yBot)
                canvas.drawRect(rectTmp, lateralHeatBgPaint)
            }

            // Linha do POC real.
            if (i == perfilRealPocIdx) {
                val yPoc = (yTop + yBot) * 0.5f
                lateralHeatBorderPaint.color = Color.argb(225, 251, 191, 36)
                lateralHeatBorderPaint.strokeWidth = dp(1.5f)
                canvas.drawLine(axisLeft, yPoc, axisRight, yPoc, lateralHeatBorderPaint)
            }
        }

        // 2. Continua o calor com gradiente + ribbons ate o rodape (ao lado de VOL/RSI/MACD),
        //    usando a media dos bins inferiores visiveis para manter a continuidade viva.
        if (barraBottom > precoBottom + dp(1f)) {
            val subBins = 12
            val subH = (barraBottom - precoBottom) / subBins
            val visiveisBaixo = bins.filter { it.precoHigh >= minVal }.take(6)
            val amostra = if (visiveisBaixo.isNotEmpty()) visiveisBaixo else bins.take(6)
            var somaInf = 0.0
            var somaCompInf = 0.0
            var somaVendInf = 0.0
            for (bb in amostra) {
                somaInf += bb.total
                somaCompInf += bb.compra
                somaVendInf += bb.venda
            }
            val mediaInf = if (amostra.isNotEmpty()) somaInf / amostra.size else 0.0
            val tBase = max(Math.pow((mediaInf / densMax).coerceIn(0.0, 1.0), 0.45).toFloat(), 0.24f)
            val totInf = (somaCompInf + somaVendInf).coerceAtLeast(0.0001)
            val shareVInf = (somaVendInf / totInf).toFloat().coerceIn(0f, 1f)
            val shareCInf = (somaCompInf / totInf).toFloat().coerceIn(0f, 1f)
            for (sb in 0 until subBins) {
                val frac = sb.toFloat() / subBins
                val tStep = (tBase * (1f - frac * 0.35f)).coerceIn(0.18f, 1f)
                val corStep = corPerfil(tStep)
                val alfaStep = (85 + 115f * tStep).toInt().coerceIn(75, 200)
                lateralHeatBgPaint.color = Color.argb(alfaStep, Color.red(corStep), Color.green(corStep), Color.blue(corStep))
                val yT = precoBottom + sb * subH
                val yB = yT + subH + 0.6f
                rectTmp.set(axisLeft, yT, axisRight, yB)
                canvas.drawRect(rectTmp, lateralHeatBgPaint)
                if (shareVInf > 0.08f) {
                    lateralHeatBgPaint.color = Color.argb((75 + 135 * shareVInf * tStep).toInt().coerceIn(45, 210), 239, 68, 68)
                    rectTmp.set(axisLeft, yT, axisLeft + ribbonW, yB)
                    canvas.drawRect(rectTmp, lateralHeatBgPaint)
                }
                if (shareCInf > 0.08f) {
                    lateralHeatBgPaint.color = Color.argb((75 + 135 * shareCInf * tStep).toInt().coerceIn(45, 210), 34, 197, 94)
                    rectTmp.set(axisRight - ribbonW, yT, axisRight, yB)
                    canvas.drawRect(rectTmp, lateralHeatBgPaint)
                }
            }
        }

        // 3. Rótulos dos picos reais (ancorados no preço exato) + POC.
        val peaks = ArrayList<Int>()
        for (i in 1 until bins.size - 1) {
            if (totalArr[i] > totalArr[i - 1] && totalArr[i] >= totalArr[i + 1] && totalArr[i] > densMax * 0.14) {
                peaks.add(i)
            }
        }
        if (perfilRealPocIdx in bins.indices && !peaks.contains(perfilRealPocIdx)) peaks.add(perfilRealPocIdx)
        if (peaks.isEmpty()) peaks.add(totalArr.indices.maxByOrNull { totalArr[it] } ?: 0)
        val pocBin = perfilRealPocIdx

        lateralHeatTxtPaint.textSize = sp(6.3f)
        lateralHeatTxtPaint.typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        lateralHeatTxtPaint.setShadowLayer(dp(2.5f), 0f, 0f, Color.BLACK)
        val passoTexto = dp(10.5f)
        var ultimoY = Float.NEGATIVE_INFINITY
        for (bi in peaks.sortedByDescending { totalArr[it] }.take(12)) {
            val bin = bins[bi]
            val pMid = (bin.precoLow + bin.precoHigh) * 0.5
            if (pMid !in minVal..maxVal) continue
            val y = yPreco(pMid)
            if (y < topo + dp(5f) || y > precoBottom - dp(5f)) continue
            if (abs(y - ultimoY) < passoTexto) continue
            val valor = bin.total
            val t = Math.pow((valor / densMax).coerceIn(0.0, 1.0), 0.50).toFloat()
            val corTxt = when {
                bi == pocBin -> Color.parseColor("#FBBF24")
                t >= 0.72f -> Color.parseColor("#FDE047")
                t >= 0.42f -> Color.parseColor("#4ADE80")
                else -> Color.parseColor("#E9D5FF")
            }
            var txt = when {
                valor >= 1_000_000_000.0 -> String.format(Locale.US, "$%.1fB", valor / 1_000_000_000.0)
                valor >= 1_000_000.0 -> String.format(Locale.US, "$%.1fM", valor / 1_000_000.0)
                valor >= 1_000.0 -> String.format(Locale.US, "$%.0fK", valor / 1_000.0)
                else -> String.format(Locale.US, "$%.0f", valor)
            }
            if (bi == pocBin) txt = "POC $txt"
            lateralHeatTxtPaint.color = corTxt
            val base = y - (lateralHeatTxtPaint.descent() + lateralHeatTxtPaint.ascent()) / 2f
            canvas.drawText(txt, axisLeft + dp(2.5f), base, lateralHeatTxtPaint)
            if (lateralHeatCount < lateralHeatYs.size) {
                lateralHeatYs[lateralHeatCount] = y
                lateralHeatCount++
            }
            ultimoY = y
        }

        // 4. High / Low reais da sessão.
        if (highs.isNotEmpty() && lows.isNotEmpty()) {
            val highSessao = highs.maxOrNull() ?: maxVal
            val lowSessao = lows.minOrNull() ?: minVal
            lateralHeatTxtPaint.textSize = sp(5.8f)
            fun rotuloFaixa(preco: Double, rotulo: String, cor: Int) {
                if (preco !in minVal..maxVal) return
                val y = yPreco(preco)
                if (y < topo + dp(5f) || y > precoBottom - dp(5f)) return
                lateralHeatTxtPaint.color = cor
                val txt = "$rotulo ${fmtPrice(preco)}"
                var larg = lateralHeatTxtPaint.measureText(txt)
                val maxLarg = (axisRight - axisLeft) - dp(4f)
                if (larg > maxLarg && maxLarg > 0f) {
                    lateralHeatTxtPaint.textSize = (lateralHeatTxtPaint.textSize * (maxLarg / larg)).coerceAtLeast(sp(4.0f))
                    larg = lateralHeatTxtPaint.measureText(txt)
                }
                val base = y - (lateralHeatTxtPaint.descent() + lateralHeatTxtPaint.ascent()) / 2f
                canvas.drawText(txt, axisRight - dp(2f) - larg, base, lateralHeatTxtPaint)
            }
            rotuloFaixa(highSessao, "High", Color.parseColor("#38BDF8"))
            rotuloFaixa(lowSessao, "Low", Color.parseColor("#F87171"))
        }

        lateralHeatTxtPaint.clearShadowLayer()
        canvas.restore()
    }

    /** Interpolação linear entre duas cores ARGB (usada no gradiente do perfil de calor). */
    private fun misturarCor(de: Int, para: Int, t: Float): Int {
        val f = t.coerceIn(0f, 1f)
        val a = (Color.alpha(de) + (Color.alpha(para) - Color.alpha(de)) * f).toInt()
        val r = (Color.red(de) + (Color.red(para) - Color.red(de)) * f).toInt()
        val g = (Color.green(de) + (Color.green(para) - Color.green(de)) * f).toInt()
        val b = (Color.blue(de) + (Color.blue(para) - Color.blue(de)) * f).toInt()
        return Color.argb(a, r, g, b)
    }

    /** Candles atualmente exibidos (highs, lows, closes) para setups automáticos do Copilot. */
    fun obterCandlesAtuais(): Triple<List<Double>, List<Double>, List<Double>> = Triple(highs, lows, closes)

    fun obterPenultimoCandleOuNull(): CandleOhlcSimples? {
        val n = minOf(opens.size, highs.size, lows.size, closes.size)
        if (n < 2) return null
        val i = n - 2
        return CandleOhlcSimples(opens[i].toFloat(), highs[i].toFloat(), lows[i].toFloat(), closes[i].toFloat())
    }

    fun obterEstadoInteligenciaAtual(): com.seuprojeto.copilot.automation.engine.EstadoInteligenciaMercado? {
        val n = minOf(opens.size, highs.size, lows.size, closes.size)
        if (n < 15) return null
        val janela = ArrayList<FloatArray>(40)
        val inicio = (n - 40).coerceAtLeast(0)
        for (i in inicio until n) {
            janela.add(floatArrayOf(opens[i].toFloat(), highs[i].toFloat(), lows[i].toFloat(), closes[i].toFloat()))
        }
        return com.seuprojeto.copilot.automation.engine.MarketIntelligenceDashboardEngine.analisarEstruturaMercado(janela)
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
        var n = minOf(open.size, high.size, low.size, close.size)
        // Descarta velas discrepantes de outro ativo (ex.: 1 candle EURUSD 1.08 misturado no BTC 47k):
        // mediana dos closes; fora de [mediana/5, mediana*5] sai da lista.
        var openF = open; var highF = high; var lowF = low; var closeF = close
        var volumeF = volume; var timesF = candlesTimes
        if (n >= 4) {
            val ordenados = close.subList(0, n).sorted()
            val mediana = ordenados[ordenados.size / 2]
            if (mediana > 0.0) {
                val idxValidos = (0 until n).filter { val c = close[it]; c >= mediana / 5.0 && c <= mediana * 5.0 }
                if (idxValidos.size >= 2 && idxValidos.size < n) {
                    openF = idxValidos.map { open[it] }; highF = idxValidos.map { high[it] }
                    lowF = idxValidos.map { low[it] }; closeF = idxValidos.map { close[it] }
                    volumeF = if (volume.size >= n) idxValidos.map { volume[it] } else emptyList()
                    timesF = if ((candlesTimes?.size ?: 0) >= n) idxValidos.map { candlesTimes?.getOrNull(it) ?: 0L } else emptyList()
                    n = closeF.size
                }
            }
        }
        val corte = max(0, n - 160)
        atualizarDadosSemPrenderCamera(
            openF.subList(corte, n),
            highF.subList(corte, n),
            lowF.subList(corte, n),
            closeF.subList(corte, n),
            if (volumeF.size >= n) volumeF.subList(corte, n) else emptyList(),
            if ((timesF?.size ?: 0) >= n) (timesF?.subList(corte, n) ?: emptyList()) else emptyList(),
            fonteNome,
            timeframeRotulo
        )
        // Duas últimas velas muito próximas ⇒ gráfico intradiário (eixo mostra hora)
        intraday = times.size >= 2 && (times.last() - times[times.size - 2]) in 1..(12L * 60 * 60 * 1000)
        mostrarCrosshair = false
        visibleCount = visibleCount.coerceIn(12, max(12, closes.size))
        visibleCountFloat = visibleCount.toFloat()
        clampOffset()
        invalidate()
    }

    /**
     * Troca o símbolo exibido no cabeçalho e descarta candles antigos de outro ativo,
     * evitando o bug de EURUSD no título com preço do Bitcoin e variação absurda.
     */
    fun atualizarSimbolo(novoSimbolo: String) {
        val limpo = novoSimbolo.trim()
        if (limpo.isEmpty() || symbol.equals(limpo, ignoreCase = true)) return
        symbol = limpo
        opens = emptyList(); highs = emptyList(); lows = emptyList()
        closes = emptyList(); volumes = emptyList(); times = emptyList()
        // Limpa o cache térmico ancorado: nunca exibe picos do ativo anterior.
        perfilRealChave = ""
        perfilRealCache = emptyList()
        perfilRealDensMax = 0.0
        perfilRealPocIdx = -1
        offsetXCandles = -8f
        resetEscalaPreco()
        invalidate()
    }

    /** Ajusta o zoom da janela pelo seletor rápido inferior estilo XM (1H, 1D, 1W, 1M, 3M, 1Y, MAX). */
    fun aplicarPeriodoRapidoXm(codigo: String) {
        val total = closes.size.coerceAtLeast(12)
        val alvo = when (codigo.uppercase(Locale.US)) {
            "1H" -> 20
            "1D" -> 48
            "1W" -> 80
            "1M" -> 110
            "3M" -> 140
            "1Y", "MAX" -> total
            else -> 60
        }.coerceIn(12, total)
        visibleCount = alvo
        visibleCountFloat = alvo.toFloat()
        offsetXCandles = -8f
        usuarioNavegandoPassado = false
        precoAuto = true
        resetEscalaPreco()
        invalidate()
    }

    /** Atualiza último candle em tempo real com preço atual (sem refetch). */
    fun atualizarPrecoAoVivo(preco: Double) {
        if (closes.isEmpty() || preco <= 0.0) return
        ultimoPrecoVivo = preco
        // Notifica boleta XM (VENDER/COMPRAR) a cada tick, sem recarregar a tela.
        val refAbertura = opens.firstOrNull() ?: preco
        val varSessao = if (refAbertura > 0.0) ((preco - refAbertura) / refAbertura) * 100.0 else 0.0
        runCatching { onPrecoAoVivoListener?.invoke(preco, varSessao) }
        val nowMs = System.currentTimeMillis()
        val last = closes.lastIndex
        val intervalMs = when {
            times.size >= 2 -> (times.last() - times[times.size - 2]).takeIf { it in 30_000L..7L*24*60*60*1000 } ?: inferIntervalMs()
            else -> inferIntervalMs()
        }
        val lastTime = times.getOrNull(last) ?: 0L
        if (lastTime > 0L && nowMs >= lastTime + intervalMs) {
            // novo candle no tempo certo
            val aligned = lastTime + ((nowMs - lastTime) / intervalMs) * intervalMs
            opens = (opens.toMutableList().also { it.add(preco) })
            highs = (highs.toMutableList().also { it.add(preco) })
            lows = (lows.toMutableList().also { it.add(preco) })
            closes = (closes.toMutableList().also { it.add(preco) })
            volumes = (volumes.toMutableList().also { it.add(0.0) })
            times = (times.toMutableList().also { it.add(aligned) })
            if (closes.size > 320) {
                val corte = closes.size - 320
                opens = opens.drop(corte); highs = highs.drop(corte); lows = lows.drop(corte); closes = closes.drop(corte)
                volumes = if (volumes.size > corte) volumes.drop(corte) else volumes
                times = if (times.size > corte) times.drop(corte) else times
            }
            // VIVO: novo candle mantém a câmera na borda ao vivo.
            // LIVRE: mantém a mesma janela visível (não puxa a tela).
            if (seguirAoVivoSempre) offsetXCandles = -8f
            else if (offsetXCandles != -8f) offsetXCandles += 1f
            clampOffset()
            invalidateCoalescedDeTick()
            return
        }
        fun setAt(list: List<Double>, idx: Int, v: Double): List<Double> {
            val m = if (list is MutableList<Double>) list else list.toMutableList()
            m[idx] = v
            return m
        }
        closes = setAt(closes, last, preco)
        if (last in highs.indices) highs = setAt(highs, last, maxOf(highs[last], preco))
        if (last in lows.indices) lows = setAt(lows, last, minOf(lows[last], preco))
        invalidateCoalescedDeTick()
    }

    private fun inferIntervalMs(): Long {
        val tf = rotuloTf.trim().lowercase()
        return when {
            tf.contains("1m") -> 60_000L
            tf.contains("5m") -> 5 * 60_000L
            tf.contains("15") -> 15 * 60_000L
            tf.contains("1h") || tf.contains("60") -> 60 * 60_000L
            tf.contains("4h") || tf.contains("240") -> 4 * 60 * 60_000L
            tf.contains("1d") || tf.contains("d") -> 24 * 60 * 60_000L
            tf.contains("1w") || tf.contains("w") || tf.contains("s") -> 7 * 24 * 60 * 60_000L
            else -> 60_000L
        }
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
        try { com.seuprojeto.copilot.ui.design.ChartScriptAndDrawingEngine.ultimosCloses = closes } catch (_: Exception) {}
        volumes = if (volume.size >= n) volume.subList(corte, n) else emptyList()
        times = if ((candlesTimes?.size ?: 0) >= n) (candlesTimes?.subList(corte, n) ?: emptyList()) else emptyList()
        fonte = fonteNome.orEmpty()
        rotuloTf = timeframeRotulo.orEmpty()
        // Duas últimas velas muito próximas ⇒ gráfico intradiário (eixo mostra hora)
        intraday = times.size >= 2 && (times.last() - times[times.size - 2]) in 1..(12L * 60 * 60 * 1000)

        // Câmera: em VIVO acompanha a borda; em LIVRE nunca puxa a tela.
        if (seguirAoVivoSempre || !usuarioNavegandoPassado) {
            offsetXCandles = -8f
        } else if (closes.size > tinhaCandles) {
            offsetXCandles += (closes.size - tinhaCandles).toFloat()
        }
        clampOffset()
        invalidate()
    }

    private fun clampOffset() {
        val maxPassado = (closes.size - visibleCount).coerceAtLeast(0).toFloat()
        val maxFuturo = -(visibleCount * 0.70f)
        offsetXCandles = offsetXCandles.coerceIn(maxFuturo, maxPassado)
    }

    /** Move o histórico em pixels, acumulando a fração de vela (pan fino e suave). */
    private fun aplicarPanPixels(dxPixels: Float) {
        val slot = slotWidth()
        if (slot <= 0f) return
        panRestante += dxPixels
        val passos = (panRestante / slot).toInt()
        if (passos != 0) {
            // Arrastar destrava o modo VIVO: o usuário assumiu o controle da câmera.
            if (seguirAoVivoSempre) seguirAoVivoSempre = false
            offsetXCandles += passos
            usuarioNavegandoPassado = true
            panRestante -= passos * slot
            panRestante = panRestante.coerceIn(-slot, slot)
            clampOffset()
            invalidate()
        }
    }

    /** Inicia a rolagem com inércia após soltar o dedo (rolagem solta, estilo terminal). */
    private fun iniciarFling(vx: Float) {
        // Mesma direção do arrasto: dx > 0 (dedo para a direita) aumenta offsetXCandles (passado).
        val vxSegura = vx.coerceIn(-3500f, 3500f)
        if (abs(vxSegura) < 180f) return
        pararFling()
        lastFlingX = 0
        val limite = (slotWidth() * max(1, closes.size) * 4f).toInt().coerceAtLeast(1000)
        flingScroller.fling(0, 0, vxSegura.toInt(), 0, -limite, limite, 0, 0)
        postOnAnimation(flingRunnable)
    }

    private fun pararFling() {
        removeCallbacks(flingRunnable)
        if (!flingScroller.isFinished) flingScroller.forceFinished(true)
    }

    /** Altura útil da área de preço (sem cabeçalho, eixo de tempo e sub-indicadores). */
    private fun precoAltura(): Float {
        val h = height.toFloat()
        if (h <= 0f) return 0f
        val topo = headerH
        val volAtivo = runCatching { com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.isIndicadorAtivo("VOL") }.getOrDefault(true)
        val rsiAtivo = runCatching { com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.isIndicadorAtivo("RSI_14") }.getOrDefault(false)
        val macdAtivo = runCatching { com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.isIndicadorAtivo("MACD") }.getOrDefault(false)
        val temVolume = volAtivo && volumes.isNotEmpty() && volumes.any { it > 0 }
        val temSubPaineis = temVolume || rsiAtivo || macdAtivo
        val ratioSub = com.seuprojeto.copilot.ui.design.ResizablePaneAndSubIndicatorEngine.obterProporcaoSubIndicadores(context)
        val volH = if (temSubPaineis) (h - topo - timeAxisH) * ratioSub else 0f
        val precoBottom = h - timeAxisH - (if (temSubPaineis) volH + dp(4f) else 0f)
        return max(dp(40f), precoBottom - topo)
    }

    /** Volta apenas a escala de preço ao enquadramento automático (chip AUTO / duplo toque). */
    fun resetEscalaPreco() {
        offsetYPreco = 0f
        zoomVertical = 1f
        precoAuto = true
        runCatching { com.seuprojeto.copilot.ui.design.ProTradingChartAddons2026.fatorZoomVerticalY = 1f }
        invalidate()
    }

    /** Reseta câmera (tempo) + escala de preço para o tempo real. */
    fun resetarParaTempoRealTradingView() {
        irAoVivo()
        resetEscalaPreco()
    }

    private fun janela(): Pair<Int, Int> {
        val n = closes.size
        val fimDesejado = (n - offsetXCandles).toInt()
        val fim = fimDesejado.coerceAtLeast(2)
        val inicio = (fim - visibleCount).coerceAtLeast(0)
        return inicio to fim
    }

    private fun slotWidth(): Float {
        if (width == 0) return 0f
        val (inicio, fim) = janela()
        val n = (fim - inicio).coerceAtLeast(1)
        return ((width - padLeft - axisW) / n.toFloat()).coerceAtLeast(1f)
    }

    private fun fmtPrice(v: Double): String = when {
        v >= 10_000 -> String.format(Locale.US, "%,.0f", v)
        v >= 1000 -> String.format(Locale.US, "%,.1f", v)
        v >= 10 -> String.format(Locale.US, "%.2f", v)
        else -> String.format(Locale.US, "%.4f", v)
    }

    /** Arredonda o passo da escala para 1/2/2,5/5 x 10^n (rótulos limpos, estilo MT5/TradingView). */
    private fun passoBonito(bruto: Double): Double {
        if (!bruto.isFinite() || bruto <= 0.0) return 0.0000001
        val magnitude = Math.pow(10.0, kotlin.math.floor(kotlin.math.log10(bruto)))
        val norm = bruto / magnitude
        val nice = when {
            norm <= 1.0 -> 1.0
            norm <= 2.0 -> 2.0
            norm <= 2.5 -> 2.5
            norm <= 5.0 -> 5.0
            else -> 10.0
        }
        return nice * magnitude
    }

    private fun fmtVolume(v: Double): String = when {
        v >= 1_000_000_000 -> String.format(Locale.US, "%.1fB", v / 1_000_000_000)
        v >= 1_000_000 -> String.format(Locale.US, "%.1fM", v / 1_000_000)
        v >= 1_000 -> String.format(Locale.US, "%.1fK", v / 1_000)
        else -> String.format(Locale.US, "%.0f", v)
    }

    private fun labelTempo(ms: Long): String {
        if (ms <= 0L) return ""
        if (intraday) return fmtHora.format(Date(ms))
        val anoAtual = fmtAno.format(Date()).toIntOrNull()
        val anoVela = fmtAno.format(Date(ms)).toIntOrNull()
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

        /** Não expande por conta própria; respeita EXACTLY/AT_MOST do pai (altura fixa no Terminal). */
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val hMode = MeasureSpec.getMode(heightMeasureSpec)
        val hSize = MeasureSpec.getSize(heightMeasureSpec)
        val hFinal = if (hMode == MeasureSpec.EXACTLY || hMode == MeasureSpec.AT_MOST) {
            hSize
        } else {
            dp(300f).toInt()
        }
        setMeasuredDimension(w, hFinal)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val tema = runCatching { com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.temaAtual }.getOrNull()
        val isLightTheme = runCatching { com.seuprojeto.copilot.ui.design.AppGlobalThemeEngine.obterTemaAtual(context).isLight }.getOrDefault(false)
        val corFundo = tema?.corFundo ?: if (isLightTheme) Color.WHITE else Color.parseColor("#0B1220")
        val corGrade = tema?.corGrade ?: if (isLightTheme) Color.parseColor("#CBD5E1") else Color.parseColor("#2A2E39")
        val corEixo = tema?.corEixo ?: if (isLightTheme) Color.parseColor("#E2E8F0") else Color.parseColor("#070D17")
        // Contraste do cabeçalho/OHLC/eixo de tempo: escuro no tema claro, claro no tema escuro.
        textPaint.color = if (isLightTheme) Color.parseColor("#0F172A") else Color.parseColor("#F8FAFC")
        ohlcPaint.color = if (isLightTheme) Color.parseColor("#334155") else Color.parseColor("#E2E8F0")
        timePaint.color = if (isLightTheme) Color.parseColor("#475569") else Color.parseColor("#94A3B8")
        smallPaint.color = if (isLightTheme) Color.parseColor("#334155") else Color.parseColor("#9FB0C7")
        footerPaint.color = if (isLightTheme) Color.parseColor("#64748B") else Color.parseColor("#64748B")
        gridPaint.color = corGrade
        gridVerticalPaint.color = Color.argb(180, Color.red(corGrade), Color.green(corGrade), Color.blue(corGrade))
        separadorPaint.color = corGrade
        bgPaint.shader = android.graphics.LinearGradient(0f, 0f, 0f, h,
            intArrayOf(corFundo, corEixo, Color.argb(255, (Color.red(corEixo)*0.8f).toInt(), (Color.green(corEixo)*0.8f).toInt(), (Color.blue(corEixo)*0.8f).toInt())),
            floatArrayOf(0f, 0.55f, 1f), android.graphics.Shader.TileMode.CLAMP)
        rectTmp.set(0f, 0f, w, h)
        canvas.drawRoundRect(rectTmp, dp(10f), dp(10f), bgPaint)
        bgPaint.shader = null
        // Borda/grade externa do gráfico (visível em volta de toda a área).
        bordaFramePaint.color = Color.argb(210, Color.red(corGrade), Color.green(corGrade), Color.blue(corGrade))
        rectTmp.set(dp(1f), dp(1f), w - dp(1f), h - dp(1f))
        canvas.drawRoundRect(rectTmp, dp(10f), dp(10f), bordaFramePaint)

        if (closes.size < 2) {
            canvas.drawText(symbol, padLeft, dp(24f), textPaint)
            canvas.drawText("SEM DADOS DE CANDLES", padLeft, h / 2f - dp(6f), emptyTitlePaint)
            canvas.drawText("Verifique a conexao e toque em ATUALIZAR.", padLeft, h / 2f + dp(14f), smallPaint)
            val radarStTxt = runCatching { com.seuprojeto.copilot.automation.engine.RealtimeLiquidationRadarEngine.statusRadarTexto }.getOrDefault("Desconectado")
            val txtAguardar = when {
                radarStTxt.contains("AO VIVO", ignoreCase = true) -> "Aguardando dados de mercado... (Radar AO VIVO ativo)"
                radarStTxt.contains("Conectando", ignoreCase = true) || radarStTxt.contains("Reconectando", ignoreCase = true) -> "Aguardando dados de mercado... (Radar reconectando)"
                radarStTxt.contains("Falha", ignoreCase = true) || radarStTxt.contains("Sem internet", ignoreCase = true) -> "Sem dados de mercado — radar offline. Toque em ATUALIZAR."
                else -> "Aguardando dados de mercado..."
            }
            canvas.drawText(txtAguardar, padLeft, h / 2f + dp(32f), smallPaint)
            return
        }

        val right = w - axisW
        val (inicio, fim) = janela()
        if (fim - inicio < 2) return
        val fimDados = fim.coerceAtMost(closes.size)
        val inicioDados = inicio.coerceAtLeast(0).coerceAtMost((closes.size - 2).coerceAtLeast(0))
        if (fimDados - inicioDados < 2) return

        // Auto-fit vertical: calcula min/max APENAS sobre as velas visíveis para que
        // o pan horizontal nunca faça os candles fugirem da tela.
        val autoMin = lows.subList(inicioDados, fimDados).min()
        val autoMax = highs.subList(inicioDados, fimDados).max()
        val autoRange = max(0.0000001, autoMax - autoMin)
        val visMid = (autoMax + autoMin) * 0.5
        val visHalf = (autoRange * 0.56) /
            com.seuprojeto.copilot.ui.design.ProTradingChartAddons2026.fatorZoomVerticalY.toDouble()
        val autoMaxFit = visMid + visHalf
        val autoMinFit = visMid - visHalf
        val topo = headerH
        val baseTotal = h

        val volAtivo = runCatching { com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.isIndicadorAtivo("VOL") }.getOrDefault(true)
        val rsiAtivo = runCatching { com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.isIndicadorAtivo("RSI_14") }.getOrDefault(false)
        val macdAtivo = runCatching { com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.isIndicadorAtivo("MACD") }.getOrDefault(false)
        val temVolume = volAtivo && volumes.size >= closes.size && volumes.subList(inicioDados, fimDados).any { it > 0 }
        val temSubPaineis = temVolume || rsiAtivo || macdAtivo
        val ratioSub = com.seuprojeto.copilot.ui.design.ResizablePaneAndSubIndicatorEngine.obterProporcaoSubIndicadores(context)
        val volH = if (temSubPaineis) (baseTotal - topo - timeAxisH) * ratioSub else 0f
        val precoBottom = baseTotal - timeAxisH - (if (temSubPaineis) volH + dp(4f) else 0f)
        val precoH = max(dp(40f), precoBottom - topo)
        val volumeTop = precoBottom + dp(4f)
        val volumeBottom = baseTotal - timeAxisH

        // Escala de preço livre: zoom vertical + deslocamento (arrasto no eixo direito)
        val rangeBase = max(0.0000001, (autoMaxFit - autoMinFit) / zoomVertical)
        val centro = visMid + offsetYPreco * (autoMaxFit - autoMinFit)
        val (maxAjustado, minAjustado) = com.seuprojeto.copilot.ui.design.ProTradingChartAddons2026
            .aplicarZoomVertical(centro + rangeBase / 2.0, centro - rangeBase / 2.0)
        val maxVal = maxAjustado
        val minVal = minAjustado
        val range = max(0.0000001, maxVal - minVal)

        lastMaxVal = maxVal; lastMinVal = minVal; lastTopo = topo; lastPrecoH = precoH
        lastInicio = inicio; lastFimDados = fimDados; lastFimJanela = fim
        fun yOf(v: Double) = topo + ((maxVal - v) / range) * precoH

        val n = (fim - inicio).coerceAtLeast(1) // inclui espaço futuro
        val slot = (right - padLeft) / n
        // Velas robustas estilo live (nunca palitos finos invisíveis).
        val corpoW = max(dp(3.5f), slot * 0.78f).coerceAtMost(dp(28f))

        // ---------------- Coluna de preço (fundo) + chip AUTO ----------------
        val isLightAxis = runCatching { com.seuprojeto.copilot.ui.design.AppGlobalThemeEngine.obterTemaAtual(context).isLight }.getOrDefault(false)
        if (isLightAxis) {
            altaPaint.color = Color.parseColor("#15803D")
            baixaPaint.color = Color.parseColor("#B91C1C")
            pavioAlta.color = Color.parseColor("#15803D")
            pavioBaixa.color = Color.parseColor("#B91C1C")
            pavioAlta.strokeWidth = 2.6f
            pavioBaixa.strokeWidth = 2.6f
            // Âmbar escuro para manter contraste no fundo claro.
            volMediaPaint.color = Color.parseColor("#B45309")
            ema9Paint.color = Color.parseColor("#B45309")
        } else {
            altaPaint.color = Color.parseColor("#00E676")
            baixaPaint.color = Color.parseColor("#FF1744")
            pavioAlta.color = Color.parseColor("#69F0AE")
            pavioBaixa.color = Color.parseColor("#FF5252")
            pavioAlta.strokeWidth = max(1.4f, d * 1.15f)
            pavioBaixa.strokeWidth = max(1.4f, d * 1.15f)
            volMediaPaint.color = Color.parseColor("#F59E0B")
            ema9Paint.color = Color.parseColor("#F59E0B")
        }
        axisBgPaint.color = if (isLightAxis) Color.parseColor("#F1F5F9") else Color.parseColor("#0B1220")
        canvas.drawRect(right, topo, w, baseTotal, axisBgPaint)
        bordaEixoPaint.color = if (isLightAxis) Color.parseColor("#CBD5E1") else Color.parseColor("#182234")
        bordaEixoPaint.strokeWidth = dp(1f)
        canvas.drawLine(right, topo, right, baseTotal, bordaEixoPaint)

        // Calor com valores reais dentro da barra lateral (igual à Live BTC);
        // no modo limpo MT5/XM (tela cheia) fica desligado pelo toggle 🔥.
        if (mostrarCalorLateral) desenharCalorNaBarraLateral(canvas, right, w, topo, precoBottom, minVal, maxVal, baseTotal - timeAxisH)

        // ---------------- Grid horizontal + eixo de preço à direita ----------------
        // Grid horizontal + eixo de preço à direita.
        val precoAtual = closes[fimDados - 1]
        val yAtualReal = yOf(precoAtual).toFloat()
        val yPrecoAtualTag = yAtualReal
            .coerceIn(topo + dp(10f), precoBottom - dp(10f))
        val corAtual = if (fimDados >= 2 && precoAtual >= closes[fimDados - 2]) {
            if (isLightAxis) Color.parseColor("#15803D") else Color.parseColor("#00E676")
        } else {
            if (isLightAxis) Color.parseColor("#B91C1C") else Color.parseColor("#FF1744")
        }

        // Linha horizontal + verticais discretos; estilo MT5/XM com etiqueta atual no eixo direito.
        tickPaint.color = if (isLightAxis) Color.parseColor("#0284C7") else Color.parseColor("#24324A")
        tickPaint.strokeWidth = dp(1f)
        axisPaint.color = if (isLightAxis) Color.parseColor("#5B6B82") else Color.parseColor("#8FA3BF")
        axisPaint.textSize = sp(9.5f)
        gridPaint.color = Color.argb(26, 148, 163, 184)
        run {
            // Quantidade de divisões se adapta à altura útil e ao zoom atual:
            // quanto mais afastado o zoom, menos rótulos e com valores "redondos".
            val alvoDivisoes = (precoH / dp(34f)).toInt().coerceIn(2, 8)
            val passo = passoBonito(range / alvoDivisoes.toDouble())
            val alturaTexto = axisPaint.textSize + dp(5f)
            var ultimoY = -1e9f
            var ultimoTexto = ""
            var guarda = 0
            var valor = kotlin.math.ceil(minVal / passo) * passo
            if (valor <= minVal) valor += passo
            while (valor < maxVal && guarda < 60) {
                guarda++
                val y = yOf(valor).toFloat()
                if (y in (topo + dp(1f))..(precoBottom - dp(1f))) {
                    canvas.drawLine(padLeft, y, right, y, gridPaint)
                    canvas.drawLine(right, y, right + dp(3f), y, tickPaint)
                    val rotulo = fmtPrice(valor)
                    // Folga maior abaixo da etiqueta: ali fica o relógio em ms sob o badge.
                    val longeDaEtiqueta = y < yPrecoAtualTag - dp(18f) || y > yPrecoAtualTag + dp(26f)
                    val longeDoAnterior = kotlin.math.abs(y - ultimoY) >= alturaTexto
                    var pertoDoCalor = false
                    for (hi in 0 until lateralHeatCount) {
                        if (kotlin.math.abs(y - lateralHeatYs[hi]) < dp(9f)) { pertoDoCalor = true; break }
                    }
                    if (longeDaEtiqueta && longeDoAnterior && !pertoDoCalor && rotulo != ultimoTexto) {
                        canvas.drawText(rotulo, w - dp(5f), y + dp(3f), axisPaint)
                        ultimoY = y
                        ultimoTexto = rotulo
                    }
                }
                valor += passo
            }
        }

        // Preço atual destacado: linha pontilhada; a etiqueta única é desenhada
        // depois em "Linha do último preço + etiqueta viva" (evita etiqueta dupla).
        if (yAtualReal in topo..precoBottom) {
            linhaAtualPaint.color = Color.argb(185, Color.red(corAtual), Color.green(corAtual), Color.blue(corAtual))
            canvas.drawLine(padLeft, yAtualReal, right, yAtualReal, linhaAtualPaint)
        }
        canvas.drawLine(right, yPrecoAtualTag, right + dp(3f), yPrecoAtualTag, tickPaint.apply { color = corAtual; strokeWidth = dp(1.2f) })

        // ---------------- Grid vertical + eixo de tempo (datas reais) ----------------
        val passosTempo = 4
        var lastTimeLabel = ""
        var lastTimeX = -9999f
        for (i in 0..passosTempo) {
            val rel = if (passosTempo == 0) 0 else (n - 1) * i / passosTempo
            val x = padLeft + rel * slot + slot / 2f
            canvas.drawLine(x, topo, x, precoBottom, gridVerticalPaint)
            val idx = inicio + rel
            if (idx in times.indices) {
                val label = labelTempo(times[idx])
                val tw = timePaint.measureText(label)
                if (label.isNotBlank() && label != lastTimeLabel && x - lastTimeX > tw * 0.75f) {
                    canvas.drawText(label, x, baseTotal - dp(5.5f), timePaint)
                    lastTimeLabel = label
                    lastTimeX = x
                }
            }
        }

        // ---------------- Histograma de volume + média de volume ----------------
        // Barra de rolagem horizontal (posição real da janela)
        run {
            val trackTop = baseTotal - dp(2.5f)
            val trackBot = baseTotal - dp(0.5f)
            val trackLeft = padLeft
            val trackRight = right
            val total = closes.size.coerceAtLeast(1)
            val vis = (fim - inicio).coerceAtLeast(1)
            val maxOffset = (total - vis).coerceAtLeast(0).toFloat()
            val offsetClamped = offsetXCandles.coerceIn(0f, maxOffset)
            val visibleRatio = (vis.toFloat() / (total.toFloat() + (vis * 0.7f))).coerceIn(0.08f, 1f)
            val trackW = (trackRight - trackLeft).coerceAtLeast(1f)
            val thumbW = (trackW * visibleRatio).coerceAtLeast(dp(28f))
            val progress = if (maxOffset > 0f) 1f - (offsetClamped / maxOffset) else 1f
            val thumbLeft = trackLeft + ((trackW - thumbW) * progress).coerceIn(0f, (trackW - thumbW).coerceAtLeast(0f))
            val bg = scrollBgPaint.apply { color = Color.argb(90, 148, 163, 184) }
            val fg = scrollFgPaint.apply { color = if (seguirAoVivoSempre || offsetXCandles <= 0f) Color.parseColor("#00E5FF") else Color.parseColor("#94A3B8") }
            rectTmp.set(trackLeft, trackTop, trackRight, trackBot)
            canvas.drawRoundRect(rectTmp, dp(2f), dp(2f), bg)
            rectTmp.set(thumbLeft, trackTop, thumbLeft + thumbW, trackBot)
            canvas.drawRoundRect(rectTmp, dp(2f), dp(2f), fg)
        }

        // Bolhas de absorção sobre as velas (volume >= 1.8x a média 20).
        // VOL/RSI/MACD em si são desenhados nas faixas próprias pelo
        // ResizablePaneAndSubIndicatorEngine.desenharSubIndicadoresComCamadas.
        if (temVolume && slot >= dp(5f) && !modoTelaCheiaLimpa) {
            val maxVol = volumes.subList(inicioDados, fimDados).max().coerceAtLeast(1.0)
            val simboloTexto = symbol.uppercase()
            val ehParUsd = simboloTexto.endsWith("USD") || simboloTexto.endsWith("USDT")
            bubbleTxtPaint.textSize = sp(7f)
            canvas.save()
            canvas.clipRect(padLeft, topo, right, precoBottom)
            for (i in 0 until n) {
                val idx = inicio + i
                if (idx !in volumes.indices || idx !in closes.indices) continue
                val vol = volumes[idx]
                if (vol <= 0.0) continue
                val iniM = max(0, idx - 19)
                var soma = 0.0
                for (j in iniM..idx) if (j in volumes.indices) soma += volumes[j]
                val media = soma / (idx - iniM + 1)
                if (media <= 0.0 || vol < media * 1.8) continue
                val xB = padLeft + i * slot + slot / 2f
                val yB = yOf(closes[idx]).toFloat()
                val raio = (kotlin.math.sqrt(vol / maxVol) * dp(12f).toDouble()).toFloat().coerceIn(dp(5f), dp(13f))
                val altaB = closes[idx] >= opens[idx]
                bubblePaint.color = if (altaB) Color.argb(85, 0, 230, 118) else Color.argb(85, 255, 23, 68)
                canvas.drawCircle(xB, yB, raio, bubblePaint)
                val textoBolha = if (ehParUsd) "\$" + fmtVolume(vol * closes[idx]) else fmtVolume(vol)
                val baseBolha = yB - (bubbleTxtPaint.descent() + bubbleTxtPaint.ascent()) / 2f
                canvas.drawText(textoBolha, xB, baseBolha, bubbleTxtPaint)
            }
            canvas.restore()
        }

        // Clip estrito: velas/pavios nunca invadem cabeçalho nem subgráficos no pan/zoom.
        canvas.save()
        canvas.clipRect(padLeft, topo, right, precoBottom)

        // ---------------- Candles / Formatos TradingView ----------------
        val formatoTv = try { com.seuprojeto.copilot.ui.design.TradingViewProFeaturesEngine.formatoAtual } catch (_: Exception) { com.seuprojeto.copilot.ui.design.FormatoGraficoTv.CANDLES }
        if (formatoTv == com.seuprojeto.copilot.ui.design.FormatoGraficoTv.AREA_LINHA) {
            areaPath.reset(); areaFillPath.reset()
            var primeiroX = -1f; var ultimoX = -1f
            for (i in 0 until n) {
                val idx = inicio + i
                if (idx !in closes.indices) continue
                val x = padLeft + i * slot + slot / 2f
                val y = yOf(closes[idx]).toFloat()
                if (primeiroX < 0f) {
                    primeiroX = x; areaPath.moveTo(x, y); areaFillPath.moveTo(x, precoBottom); areaFillPath.lineTo(x, y)
                } else { areaPath.lineTo(x, y); areaFillPath.lineTo(x, y) }
                ultimoX = x
            }
            if (primeiroX >= 0f && ultimoX > primeiroX) {
                areaFillPath.lineTo(ultimoX, precoBottom); areaFillPath.close()
                areaFillPaint.shader = android.graphics.LinearGradient(0f, topo, 0f, precoBottom, Color.argb(80,0,229,255), Color.TRANSPARENT, android.graphics.Shader.TileMode.CLAMP)
                canvas.drawPath(areaFillPath, areaFillPaint)
                areaFillPaint.shader = null
                canvas.drawPath(areaPath, areaLinePaint)
            }
        } else {
            for (i in 0 until n) {
                val idx = inicio + i
                if (idx !in closes.indices) continue
                val x = padLeft + i * slot + slot / 2f
                val yo = yOf(opens[idx]); val yc = yOf(closes[idx])
                val yh = yOf(highs[idx]); val yl = yOf(lows[idx])
                val alta = closes[idx] >= opens[idx]
                val pCor = if (alta) pavioAlta else pavioBaixa
                canvas.drawLine(x, yh.toFloat(), x, yl.toFloat(), pCor)
                if (formatoTv == com.seuprojeto.copilot.ui.design.FormatoGraficoTv.BARRAS_OHLC) {
                    canvas.drawLine(x - corpoW / 2f, yo.toFloat(), x, yo.toFloat(), pCor)
                    canvas.drawLine(x, yc.toFloat(), x + corpoW / 2f, yc.toFloat(), pCor)
                } else {
                    val tt = min(yo, yc); val bb = max(yo, yc)
                    canvas.drawRect(x - corpoW / 2f, tt.toFloat(), x + corpoW / 2f, tt.toFloat() + max(dp(1f), (bb - tt).toFloat()), if (alta) altaPaint else baixaPaint)
                }
            }
        }
        canvas.restore()

        // EMAs desenhadas pelo ChartProAnalyticsOverlay (fonte única) para evitar duplicação/persistência.

                // ---------------- Compare overlay ----------------
        try {
            val cmp = com.seuprojeto.copilot.ui.design.TradingViewProFeaturesEngine.serieComparadaNormalizada
            if (cmp.isNotEmpty()) {
                mediaPath.reset(); var iniCmp=false
                for (i in 0 until n) {
                    val idxC = inicio + i
                    if (idxC !in cmp.indices) continue
                    val x = padLeft + i * slot + slot / 2f
                    val y = yOf(cmp[idxC]).toFloat()
                    if (!iniCmp) { mediaPath.moveTo(x,y); iniCmp=true } else mediaPath.lineTo(x,y)
                }
                if (iniCmp) canvas.drawPath(mediaPath, comparePaint)
            }
        } catch (_: Exception) {}

// ---------------- Linha do último preço + etiqueta viva ----------------
        val ultPreco = closes[fimDados - 1]
        val ultAlta = ultPreco >= opens[fimDados - 1]
        val yUlt = yOf(ultPreco).toFloat()
        // Etiqueta viva nunca encosta na borda/timeframe: mantém 10dp de respiro.
        val yTag = yUlt.coerceIn(topo + dp(10f), precoBottom - dp(10f))
        linhaPrecoPaint.color = if (ultAlta) Color.parseColor("#00E676") else Color.parseColor("#FF1744")
        canvas.drawLine(padLeft, yUlt, right, yUlt, linhaPrecoPaint)
        tagBgPaint.color = if (ultAlta) Color.parseColor("#00C853") else Color.parseColor("#FF1744")
        rectTmp.set(w - axisW + dp(1f), yTag - dp(9f), w - dp(2f), yTag + dp(9f))
        canvas.drawRoundRect(rectTmp, dp(4f), dp(4f), tagBgPaint)
        tagTextPaint.textSize = sp(9.5f)
        canvas.drawText(fmtPrice(ultPreco), w - axisW / 2f - dp(1f), yTag + dp(3.2f), tagTextPaint)
        // Relógio em ms sob o badge, dentro da coluna do eixo (nunca sobre os rótulos da escala,
        // que já pulam a faixa yTag-18dp..yTag+26dp). Perto da borda inferior, vai para cima do badge.
        run {
            val hh = fmtClock.format(Date())
            val clockH = dp(12f)
            var clockTop = yTag + dp(10f)
            if (clockTop + clockH > precoBottom - dp(2f)) clockTop = yTag - dp(10f) - clockH
            clockTop = clockTop.coerceAtLeast(topo)
            clockBgPaint.color = if (isLightAxis) Color.parseColor("#E2E8F0") else Color.parseColor("#0F172A")
            clockPaint.color = if (isLightAxis) Color.parseColor("#0F172A") else Color.parseColor("#E2E8F0")
            rectTmp.set(w - axisW + dp(2f), clockTop, w - dp(2f), clockTop + clockH)
            canvas.drawRoundRect(rectTmp, dp(2f), dp(2f), clockBgPaint)
            val baselineClock = rectTmp.centerY() - (clockPaint.descent() + clockPaint.ascent()) / 2f
            canvas.drawText(hh, w - dp(5f), baselineClock, clockPaint)
        }


        // ---------------- Crosshair livre (estilo TradingView, não preso aos candles) ----------------
        // Overlay analítico Pro (EMA/Fibo/MaxMin/HUD)
        try {
            val pontosOverlay = ArrayList<com.seuprojeto.copilot.ui.design.CandleOhlcPonto>(fimDados - inicioDados)
            for (idx in inicioDados until fimDados) {
                pontosOverlay.add(
                    com.seuprojeto.copilot.ui.design.CandleOhlcPonto(
                        open = opens[idx].toFloat(),
                        high = highs[idx].toFloat(),
                        low = lows[idx].toFloat(),
                        close = closes[idx].toFloat(),
                        labelTempo = if (idx in times.indices && times[idx] > 0L) labelTempo(times[idx]) else ""
                    )
                )
            }
            val toqueOverlayX: Float? = null
            val toqueOverlayY: Float? = null
            canvas.save()
            canvas.clipRect(padLeft, topo, right, precoBottom)
            canvas.translate(0f, topo)
            val maxMinAntes = com.seuprojeto.copilot.ui.design.ChartProAnalyticsOverlay.mostrarMaxMinSessao
            // MAX/MIN da sessão: só na tela cheia Live (no embutido compacto colide com badges/EMA).
            com.seuprojeto.copilot.ui.design.ChartProAnalyticsOverlay.mostrarMaxMinSessao =
                !modoTelaCheiaLimpa && height.toFloat() > dp(500f)
            com.seuprojeto.copilot.ui.design.ChartProAnalyticsOverlay.desenharAnaliseAvancada(
                canvas = canvas,
                candles = pontosOverlay,
                larguraCandles = right,
                alturaGrafico = precoH,
                minPreco = lastMinVal.toFloat(),
                maxPreco = lastMaxVal.toFloat(),
                passoX = slot,
                offsetX = padLeft + slot / 2f,
                toqueX = toqueOverlayX,
                toqueY = toqueOverlayY,
                isLight = isLightAxis,
                incluirSubIndicadores = false
            )
            com.seuprojeto.copilot.ui.design.ChartProAnalyticsOverlay.mostrarMaxMinSessao = maxMinAntes
            com.seuprojeto.copilot.ui.design.IndicatorScriptEngine.desenharScriptsNoCanvas(
                canvas = canvas,
                candles = pontosOverlay,
                larguraCandles = right,
                alturaGrafico = precoH,
                minPreco = lastMinVal.toFloat(),
                maxPreco = lastMaxVal.toFloat(),
                passoX = slot,
                offsetX = padLeft + slot / 2f,
                pularUnificados = true   // EMA/SMA/BB/HLine ja vao no ChartRealScriptEngine
            )
            canvas.restore()

            // Scripts reais (/script, EMA/SMA/BB/HLINE) desenhados sobre a area de preco
            com.seuprojeto.copilot.ui.design.ChartRealScriptEngine.renderizarScriptsSobreCandles(
                context = context,
                canvas = canvas,
                closes = closes,
                startIdx = inicio,
                endIdx = fimDados,
                minPreco = lastMinVal,
                maxPreco = lastMaxVal,
                left = padLeft,
                top = topo,
                right = right,
                bottom = precoBottom
            )
        } catch (_: Exception) {}

        var idxFocoCross = -1
        if (mostrarCrosshair && crosshairX >= padLeft && crosshairX <= right) {
            val cx = crosshairX.coerceIn(padLeft, right)
            val cy = crosshairY.coerceIn(topo, volumeBottom)
            canvas.drawLine(cx, topo, cx, volumeBottom, crosshairPaint)
            canvas.drawLine(padLeft, cy, right, cy, crosshairPaint)
            val precoCross = lastMaxVal - ((cy - lastTopo) / lastPrecoH.coerceAtLeast(1f)) * (lastMaxVal - lastMinVal)
            tagBgPaint.color = Color.parseColor("#334155")
            rectTmp.set(w - axisW + dp(1f), cy - dp(9f), w - dp(2f), cy + dp(9f))
            canvas.drawRoundRect(rectTmp, dp(4f), dp(4f), tagBgPaint)
            canvas.drawText(fmtPrice(precoCross), w - axisW / 2f - dp(1f), cy + dp(3.2f), tagTextPaint)

            val rel = ((cx - padLeft) / slot).toInt().coerceIn(0, (n - 1).coerceAtLeast(0))
            val idxCand = inicio + rel
            if (idxCand in times.indices && times[idxCand] > 0L) {
                idxFocoCross = idxCand.coerceIn(inicio, (fimDados - 1).coerceAtLeast(inicio))
                val label = if (intraday) fmtDataHoraIntra.format(Date(times[idxCand]))
                else fmtDataHora.format(Date(times[idxCand]))
                val tw = timePaint.measureText(label) + dp(12f)
                tagBgPaint.color = Color.parseColor("#334155")
                rectTmp.set(cx - tw / 2f, baseTotal - timeAxisH + dp(1f), cx + tw / 2f, baseTotal - dp(1f))
                canvas.drawRoundRect(rectTmp, dp(4f), dp(4f), tagBgPaint)
                canvas.drawText(label, cx, baseTotal - dp(5.5f), crosshairTimePaint)
            } else if (idxCand in closes.indices) {
                idxFocoCross = idxCand.coerceIn(inicio, (fimDados - 1).coerceAtLeast(inicio))
            }
        }

        // ---------------- Cabeçalho operacional ----------------
        try {
            com.seuprojeto.copilot.ui.design.ChartScriptAndDrawingEngine.desenharSobreGrafico(
                canvas = canvas,
                visiveisCount = n,
                indiceInicialVisivel = inicio,
                precoParaY = { yOf(it).toFloat() },
                stepX = slot,
                larguraAreaGrafico = right,
                paintTexto = smallPaint
            )
        } catch (_: Exception) {}

        // Ferramentas interativas de estudo (Mira, Tendencia, Linha, Caixa, Fibo)
        try {
            com.seuprojeto.copilot.ui.design.ChartInteractiveDrawingToolsEngine.desenharEstudosNoCanvas(
                canvas = canvas,
                simbolo = symbol.ifBlank { "ATIVO" },
                startIdx = inicio,
                endIdx = fim,
                minPreco = lastMinVal,
                maxPreco = lastMaxVal,
                opens = opens,
                highs = highs,
                lows = lows,
                closes = closes,
                left = padLeft,
                top = topo,
                right = right,
                bottom = precoBottom
            )
        } catch (_: Exception) {}

        // Calor: removido do miolo do grafico (sem VPVR/bandas sobre as velas).
        // A unica camada termica e a barra lateral direita (desenharCalorNaBarraLateral).

        // Liquidações ao vivo (Radar Binance Futures) desenhadas no preço exato.
        // Respeita o toggle LIQUIDACOES (modal/chips) e a flag exibirMarcasNoGrafico do Radar.
        try {
            if (!modoTelaCheiaLimpa && liquidacoesExibicaoAtiva()) {
                com.seuprojeto.copilot.automation.engine.RealtimeLiquidationRadarEngine
                    .desenharMarcasLiquidacaoNoGrafico(
                        canvas, symbol, lastMinVal, lastMaxVal, padLeft, topo, right, precoBottom
                    )
            }
        } catch (_: Exception) {}

        // Terminal institucional: heatmap DOM/liquidez + sinais estruturais + supply/demand.
        try {
            val candlesJanela = ArrayList<FloatArray>((fimDados - inicio).coerceAtLeast(0))
            var ci = inicio
            var primeiroReal = inicio
            var encontrouCandleReal = false
            while (ci < fimDados) {
                if (ci in opens.indices && ci in highs.indices && ci in lows.indices && ci in closes.indices) {
                    if (!encontrouCandleReal) {
                        primeiroReal = ci
                        encontrouCandleReal = true
                    }
                    candlesJanela.add(
                        floatArrayOf(
                            opens[ci].toFloat(),
                            highs[ci].toFloat(),
                            lows[ci].toFloat(),
                            closes[ci].toFloat()
                        )
                    )
                }
                ci++
            }
            if (!modoTelaCheiaLimpa && candlesJanela.isNotEmpty()) {
                val xInicioCandles = padLeft + slot / 2f + ((primeiroReal - inicio).coerceAtLeast(0)) * slot
                // Heatmap de bandas sobre as velas removido: o calor vive so na barra lateral.
                com.seuprojeto.copilot.automation.engine.MarketIntelligenceDashboardEngine
                    .desenharDashboardNoCanvas(
                        context = context,
                        canvas = canvas,
                        simbolo = symbol,
                        candles = candlesJanela,
                        minPreco = lastMinVal,
                        maxPreco = lastMaxVal,
                        left = padLeft,
                        top = topo,
                        right = right,
                        bottom = precoBottom,
                        onAlertaVoz = { mensagem ->
                            if (com.seuprojeto.copilot.CopilotSettings.vozAtiva) {
                                runCatching { com.seuprojeto.copilot.MascotOverlayService.instance?.falar(mensagem) }
                            }
                        },
                        passoX = slot,
                        xInicioCandles = xInicioCandles,
                        incluirHeatmap = false
                    )
            }
        } catch (_: Exception) {}

        // Sub-indicadores (VOL / RSI / MACD) nas faixas arrastáveis, com camadas
        // de cor + barra térmica/momentum no rodapé, seguidos das divisórias.
        try {
            val subs = buildList {
                if (temVolume) add("VOL")
                if (rsiAtivo) add("RSI")
                if (macdAtivo) add("MACD")
            }
            if (subs.isNotEmpty()) {
                val faixas = com.seuprojeto.copilot.ui.design.ResizablePaneAndSubIndicatorEngine.calcularFaixasSubIndicadores(
                    context, subs, precoBottom, baseTotal - timeAxisH
                )
                com.seuprojeto.copilot.ui.design.ResizablePaneAndSubIndicatorEngine.desenharSubIndicadoresComCamadas(
                    context = context,
                    canvas = canvas,
                    faixasSub = faixas,
                    opens = opens,
                    closes = closes,
                    volumes = volumes,
                    inicio = inicio,
                    fimJanela = fim,
                    left = padLeft,
                    right = right,
                    isLight = isLightAxis
                )
                com.seuprojeto.copilot.ui.design.ResizablePaneAndSubIndicatorEngine.desenharDivisoresArrastaveis(
                    canvas, faixas, padLeft, right, isLightAxis
                )
            }
        } catch (_: Exception) {}

        // Lupa de precisão enquanto arrasta uma alça de estudo
        try {
            if (com.seuprojeto.copilot.ui.design.ChartInteractiveDrawingToolsEngine.arrastandoEstudo) {
                val addon = com.seuprojeto.copilot.ui.design.ProTradingChartAddons2026
                val precoToque = lastMaxVal - ((com.seuprojeto.copilot.ui.design.ChartInteractiveDrawingToolsEngine.ultimoToqueY - topo) / lastPrecoH.coerceAtLeast(1f)) * (lastMaxVal - lastMinVal)
                addon.desenharLupaPrecisaoToque(
                    canvas,
                    com.seuprojeto.copilot.ui.design.ChartInteractiveDrawingToolsEngine.ultimoToqueX,
                    com.seuprojeto.copilot.ui.design.ChartInteractiveDrawingToolsEngine.ultimoToqueY,
                    precoToque, isLightAxis, padLeft, topo, right
                )
            }
        } catch (_: Exception) {}

        val foco = if (idxFocoCross >= 0) idxFocoCross else fimDados - 1
        val corAlta = closes[foco] >= opens[foco]
        if (modoCabecalhoCompactoXm) {
            // Linha única compacta estilo XM Global / TradingView:
            // "BTCUSD · 5m   Abr 47,125.65  Máx 47,148.35  Mín 47,054.85  Fch 47,072.65 (-0.11%)"
            val penultC = if (foco > 0) closes[foco - 1] else closes[foco]
            val varPctC = if (penultC > 0) (closes[foco] - penultC) / penultC * 100.0 else 0.0
            val tituloLinha = buildString {
                append(symbol)
                if (rotuloTf.isNotBlank()) append(" · ").append(rotuloTf)
                append("   Abr ").append(fmtPrice(opens[foco]))
                append("  Máx ").append(fmtPrice(highs[foco]))
                append("  Mín ").append(fmtPrice(lows[foco]))
                append("  Fch ").append(fmtPrice(closes[foco]))
                append(String.format(Locale.US, " (%+.2f%%)", varPctC))
            }
            val tamOrigOhlc = ohlcPaint.textSize
            ohlcPaint.textSize = sp(8.5f)
            val largMax = (right - padLeft).coerceAtLeast(dp(40f))
            val largTxt = ohlcPaint.measureText(tituloLinha)
            if (largTxt > largMax && largTxt > 0f) {
                ohlcPaint.textSize = (ohlcPaint.textSize * (largMax / largTxt)).coerceAtLeast(sp(5f))
            }
            ohlcPaint.color = if (corAlta) Color.parseColor("#00E676") else Color.parseColor("#FF5252")
            canvas.drawText(tituloLinha, padLeft, dp(16f), ohlcPaint)
            ohlcPaint.textSize = tamOrigOhlc
        } else {
        // Título no padrão do dashboard de referência ("BTC/USD 1 HOUR TIME FRAME");
        // em largura curta volta ao formato compacto para não colidir com a fonte à direita.
        val simboloRef = run {
            val s = symbol.trim()
            val sufixos = listOf("USD", "EUR", "GBP", "JPY", "BRL")
            val suf = sufixos.firstOrNull { s.endsWith(it) && !s.endsWith("USDT") && !s.endsWith("USDC") }
            if (suf != null && s.length > suf.length + 1 && !s.contains("/")) {
                s.dropLast(suf.length) + "/" + suf
            } else {
                s
            }
        }
        val tfRef = when (rotuloTf.trim().lowercase()) {
            "1m" -> "1 MINUTE TIME FRAME"
            "3m" -> "3 MINUTES TIME FRAME"
            "5m" -> "5 MINUTES TIME FRAME"
            "10m" -> "10 MINUTES TIME FRAME"
            "15m" -> "15 MINUTES TIME FRAME"
            "30m" -> "30 MINUTES TIME FRAME"
            "1h", "60m" -> "1 HOUR TIME FRAME"
            "2h" -> "2 HOURS TIME FRAME"
            "4h" -> "4 HOURS TIME FRAME"
            "12h" -> "12 HOURS TIME FRAME"
            "1d" -> "1 DAY TIME FRAME"
            "1w" -> "1 WEEK TIME FRAME"
            "1mo", "mn" -> "1 MONTH TIME FRAME"
            else -> ""
        }
        val tituloRef = when {
            rotuloTf.isBlank() -> simboloRef
            tfRef.isNotBlank() -> "$simboloRef $tfRef"
            else -> "$simboloRef · $rotuloTf"
        }
        val tituloFinal = if (textPaint.measureText(tituloRef) > right * 0.62f) {
            if (rotuloTf.isBlank()) symbol else "$symbol · $rotuloTf"
        } else {
            tituloRef
        }
        canvas.drawText(tituloFinal, padLeft, dp(17f), textPaint)
        if (fonte.isNotBlank()) {
            canvas.drawText(fonte, right, dp(16f), footerPaint.apply { textAlign = Paint.Align.RIGHT })
        }

        valuePaint.color = if (corAlta) Color.parseColor("#00E676") else Color.parseColor("#FF1744")
        canvas.drawText(fmtPrice(closes[foco]), padLeft, dp(41f), valuePaint)

        val penult = if (foco > 0) closes[foco - 1] else closes[foco]
        val varPct = if (penult > 0) (closes[foco] - penult) / penult * 100.0 else 0.0
        val deltaAbs = closes[foco] - penult
        changePaint.color = if (varPct >= 0) Color.parseColor("#00E676") else Color.parseColor("#FF1744")
        val precoW = valuePaint.measureText(fmtPrice(closes[foco]))
        // Estilo do dashboard de referência: "+1.02% (+483.93)" — % e absoluto da mesma base (candle anterior).
        val changeTxt = (if (varPct >= 0) "▲ +" else "▼ ") + "%.2f%%".format(varPct) +
            " (" + (if (deltaAbs >= 0) "+" else "") + fmtPrice(deltaAbs) + ")"
        val changeX = padLeft + precoW + dp(8f)
        // A variação termina antes dos chips ○ LIVRE/AUTO (112dp reservados à direita).
        val larguraUtilChange = (right - dp(112f) - changeX).coerceAtLeast(dp(28f))
        var changeTxtFinal = changeTxt
        if (changePaint.measureText(changeTxtFinal) > larguraUtilChange) {
            changeTxtFinal = (if (varPct >= 0) "▲ +" else "▼ ") + "%.2f%%".format(varPct)
        }
        while (changeTxtFinal.length > 4 && changePaint.measureText(changeTxtFinal) > larguraUtilChange) {
            changeTxtFinal = changeTxtFinal.dropLast(1)
        }
        canvas.drawText(changeTxtFinal, changeX, dp(40f), changePaint)

        // OHLC do candle em foco (monoespaçado, sem colisão com o eixo)
        val ohlc = "O ${fmtPrice(opens[foco])}  H ${fmtPrice(highs[foco])}  L ${fmtPrice(lows[foco])}  C ${fmtPrice(closes[foco])}"
        canvas.drawText(ohlc, padLeft, dp(55f), ohlcPaint)
        } // fim else cabeçalho completo (3 linhas)

        // ---------------- Legenda EMA (toque liga/desliga) ----------------
        // No modo compacto XM a linha única substitui legenda/chips para não colidir.
        if (!modoCabecalhoCompactoXm) {
        // Amostra de cor + rótulo de cada média, medida na ordem para nunca sobrepor o texto.
        val marcaW = dp(7f)
        val gapMarca = dp(4f)
        val gapEntre = dp(12f)
        val label9 = "EMA9"
        val label21 = "EMA21"
        val w20 = smallPaint.measureText(label9)
        val w100 = smallPaint.measureText(label21)
        val totalLargura = marcaW + gapMarca + w20 + gapEntre + marcaW + gapMarca + w100
        val legendaX = right - totalLargura - dp(8f)
        legendaEmaRect.set(legendaX - dp(6f), topo + dp(1f), right, topo + dp(17f))

        fun marcaEma(x: Float, cor: Int) {
            tagBgPaint.color = cor
            rectTmp.set(x, topo + dp(4f), x + marcaW, topo + dp(11f))
            canvas.drawRoundRect(rectTmp, dp(2f), dp(2f), tagBgPaint)
        }

        val emaAtivaUi = runCatching { com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.isIndicadorAtivo("EMA_9") || com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.isIndicadorAtivo("EMA_21") }.getOrDefault(mostrarMedias)
        smallPaint.color = if (emaAtivaUi) (if (isLightAxis) Color.parseColor("#334155") else Color.parseColor("#9FB0C7")) else (if (isLightAxis) Color.parseColor("#64748B") else Color.parseColor("#475569"))
        marcaEma(legendaX, if (emaAtivaUi) (if (isLightAxis) Color.parseColor("#B45309") else Color.parseColor("#F59E0B")) else Color.parseColor("#6B5A34"))
        canvas.drawText(label9, legendaX + marcaW + gapMarca, topo + dp(12f), smallPaint)

        val x21 = legendaX + marcaW + gapMarca + w20 + gapEntre
        marcaEma(x21, if (emaAtivaUi) Color.parseColor("#A78BFA") else Color.parseColor("#5B5279"))
        canvas.drawText(label21, x21 + marcaW + gapMarca, topo + dp(12f), smallPaint)

        smallPaint.color = if (isLightAxis) Color.parseColor("#334155") else Color.parseColor("#9FB0C7")

        // ---------------- Chip AUTO da escala de preço (barra superior, longe do eixo) ----------------
        // Fica no cabeçalho à direita, antes da coluna de preço, para nunca
        // colidir com a etiqueta viva nem com os níveis do eixo direito.
        val rotuloAuto = "AUTO"
        val autoW = dp(40f)
        val autoH = dp(18f)
        autoRect.set(
            (right - autoW - dp(2f)).coerceAtLeast(padLeft),
            dp(24f),
            right - dp(2f),
            dp(24f) + autoH
        )
        tagBgPaint.color = Color.parseColor(if (precoAuto) "#0EA5E9" else "#1E293B")
        canvas.drawRoundRect(autoRect, dp(4f), dp(4f), tagBgPaint)
        canvas.drawText(
            rotuloAuto,
            autoRect.centerX(),
            autoRect.centerY() + dp(3.2f),
            chipCenterPaint.apply {
                color = if (precoAuto) Color.WHITE else Color.parseColor("#94A3B8")
                isFakeBoldText = true
                textSize = sp(8f)
            }
        )

        // (Símbolo ↕ removido: ficava encostado no chip ○ LIVRE e poluía o cabeçalho.)
        // ---------------- Chip "VIVO" (trava de acompanhamento automático) ----------------
        val vivoW = dp(56f)
        val vivoH = autoH
        aoVivoSempreRect.set(
            (autoRect.left - vivoW - dp(4f)).coerceAtLeast(padLeft),
            dp(24f),
            (autoRect.left - dp(4f)).coerceAtLeast(padLeft + vivoW),
            dp(24f) + vivoH
        )
        tagBgPaint.color = Color.parseColor(if (seguirAoVivoSempre) "#059669" else "#334155")
        canvas.drawRoundRect(aoVivoSempreRect, dp(4f), dp(4f), tagBgPaint)
        canvas.drawText(
            if (seguirAoVivoSempre) "● VIVO" else "○ LIVRE",
            aoVivoSempreRect.centerX(),
            aoVivoSempreRect.centerY() + dp(3.2f),
            chipCenterPaint.apply {
                color = Color.WHITE
                textAlign = Paint.Align.CENTER
                isFakeBoldText = true
                textSize = sp(8f)
            }
        )
        } // fim legenda EMA + chips (modo completo)

        // ---------------- Indicador do modo de desenho ativo ----------------
        val modoDesenhoAtivo = try {
            com.seuprojeto.copilot.ui.design.ChartScriptAndDrawingEngine.modoDesenho
        } catch (_: Exception) {
            com.seuprojeto.copilot.ui.design.ModoDesenhoChart.NAVEGAR
        }
        if (modoDesenhoAtivo != com.seuprojeto.copilot.ui.design.ModoDesenhoChart.NAVEGAR) {
            val rotuloModo = when (modoDesenhoAtivo) {
                com.seuprojeto.copilot.ui.design.ModoDesenhoChart.LINHA_TENDENCIA -> "✎ TENDÊNCIA"
                com.seuprojeto.copilot.ui.design.ModoDesenhoChart.LINHA_HORIZONTAL -> "✎ HORIZONTAL"
                com.seuprojeto.copilot.ui.design.ModoDesenhoChart.ORDEM_SLTP -> "✎ ORDEM SL/TP"
                else -> ""
            }
            if (rotuloModo.isNotBlank()) {
                val twM = smallPaint.measureText(rotuloModo) + dp(14f)
                val baseM = baseTotal - timeAxisH - dp(4f)
                rectTmp.set(padLeft + dp(4f), baseM - dp(16f), padLeft + dp(4f) + twM, baseM)
                tagBgPaint.color = Color.parseColor("#7C3AED")
                canvas.drawRoundRect(rectTmp, dp(5f), dp(5f), tagBgPaint)
                canvas.drawText(rotuloModo, rectTmp.left + dp(7f), baseM - dp(5f), chipCenterPaint.apply {
                    color = Color.WHITE; isFakeBoldText = true; textAlign = Paint.Align.LEFT
                })
            }
        }

        // ---------------- Botão "◀ AO VIVO" (canto inferior direito) ----------------
        if (offsetXCandles != -8f) {
            val label = "◀ AO VIVO"
            val tw = smallPaint.measureText(label) + dp(14f)
            val base = baseTotal - timeAxisH - dp(4f)
            aoVivoRect.set(right - tw, base - dp(16f), right, base)
            tagBgPaint.color = Color.parseColor("#1D4ED8")
            canvas.drawRoundRect(aoVivoRect, dp(5f), dp(5f), tagBgPaint)
            canvas.drawText(label, aoVivoRect.left + dp(7f), base - dp(5f), chipCenterPaint.apply {
                color = Color.WHITE; isFakeBoldText = true; textAlign = Paint.Align.LEFT
            })
        } else {
            aoVivoRect.setEmpty()
        }
    }

    /** Liga/desliga o acompanhamento automático da borda ao vivo. */
    fun definirSeguirAoVivoSempre(ligado: Boolean) {
        seguirAoVivoSempre = ligado
        if (ligado) irAoVivo() else invalidate()
    }

    fun estaSeguindoAoVivoSempre(): Boolean = seguirAoVivoSempre

    /** Reposiciona para o último candle e trava a câmera no ao vivo. */
    fun irAoVivo() {
        pararFling()
        seguirAoVivoSempre = true
        offsetXCandles = -8f
        usuarioNavegandoPassado = false
        precoAuto = true
        mostrarCrosshair = false
        invalidate()
    }

    companion object {
        @Volatile
        private var instanciaVisivel: java.lang.ref.WeakReference<MiniChartView>? = null

        /** Ação real disparada pelo Terminal: mostra a cruz no centro do gráfico aberto. */
        fun mostrarCruzNoCentro(): Boolean {
            val vista = instanciaVisivel?.get() ?: return false
            if (vista.width <= 0 || vista.height <= 0) return false
            vista.mostrarCrosshair = true
            vista.crosshairX = (vista.padLeft + (vista.width - vista.axisW).toFloat()) / 2f
            vista.crosshairY = (vista.lastTopo + (vista.height - vista.dp(22f)).toFloat()) / 2f
            vista.invalidate()
            return true
        }
    }
}
