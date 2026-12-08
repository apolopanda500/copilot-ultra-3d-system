package com.seuprojeto.copilot.ui.design

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.abs

object ResizablePaneAndSubIndicatorEngine {

    private const val PREFS = "copilot_resizable_layout_v1"
    private const val HANDLE_TAG_PREFIX = "resizable_handle:"

    private fun dp(context: Context, v: Int): Int = (v * context.resources.displayMetrics.density).toInt()

    fun obterAlturaDpSalva(context: Context, chave: String, padraoDp: Int): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("altura_dp_$chave", padraoDp)

    fun salvarAlturaDp(context: Context, chave: String, alturaDp: Int, minDp: Int, maxDp: Int) {
        val clamped = alturaDp.coerceIn(minDp, maxDp)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt("altura_dp_$chave", clamped).apply()
    }

    fun obterProporcaoSubIndicadores(context: Context): Float =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getFloat("sub_indicadores_ratio", 0.26f).coerceIn(0.15f, 0.50f)

    fun salvarProporcaoSubIndicadores(context: Context, ratio: Float) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putFloat("sub_indicadores_ratio", ratio.coerceIn(0.15f, 0.50f)).apply()
    }

    // ---- Multi-Pane: pesos individuais VOL / RSI / MACD e divisórias arrastáveis ----
    private var divisorArrastandoId: String? = null
    private var dragStartYLocal: Float = 0f
    private var ratioInicialDrag: Float = 0.28f
    private var pesoAInicial: Float = 1f
    private var pesoBInicial: Float = 1f

    private val paintDivisor = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val paintPilula = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    fun obterPesoIndicador(context: Context, id: String): Float =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getFloat("peso_ind_${id.uppercase()}", 1.0f).coerceIn(0.35f, 3.0f)

    fun salvarPesoIndicador(context: Context, id: String, peso: Float) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putFloat("peso_ind_${id.uppercase()}", peso.coerceIn(0.35f, 3.0f)).apply()
    }

    fun calcularFaixasSubIndicadores(
        context: Context,
        ativosIds: List<String>,
        yTopoSubBloco: Float,
        yFundoSubBloco: Float
    ): List<Triple<String, Float, Float>> {
        if (ativosIds.isEmpty() || yFundoSubBloco <= yTopoSubBloco) return emptyList()
        val altura = yFundoSubBloco - yTopoSubBloco
        val pesos = ativosIds.map { obterPesoIndicador(context, it) }
        val soma = pesos.sum().coerceAtLeast(0.1f)
        val out = mutableListOf<Triple<String, Float, Float>>()
        var y = yTopoSubBloco
        for (i in ativosIds.indices) {
            val yFim = if (i == ativosIds.lastIndex) yFundoSubBloco else y + (pesos[i] / soma) * altura
            out.add(Triple(ativosIds[i], y, yFim))
            y = yFim
        }
        return out
    }

    fun processarArrasteDivisorInterno(
        context: Context,
        event: MotionEvent,
        ativosIds: List<String>,
        chartTop: Float,
        subTopo: Float,
        subFundo: Float,
        onAtualizarCanvas: () -> Unit
    ): Boolean {
        if (ativosIds.isEmpty() || subFundo <= subTopo) return false
        val alturaGrafico = (subFundo - chartTop).coerceAtLeast(1f)
        val alturaSub = (subFundo - subTopo).coerceAtLeast(1f)
        val faixas = calcularFaixasSubIndicadores(context, ativosIds, subTopo, subFundo)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                // Divisoria principal: exatamente onde e desenhada (fim das velas).
                if (abs(event.y - subTopo) <= 30f) {
                    divisorArrastandoId = "MAIN_SUB"; dragStartYLocal = event.y
                    ratioInicialDrag = obterProporcaoSubIndicadores(context); onAtualizarCanvas(); return true
                }
                for (i in 0 until faixas.size - 1) {
                    if (abs(event.y - faixas[i].third) <= 26f) {
                        divisorArrastandoId = "SUB_$i"; dragStartYLocal = event.y
                        pesoAInicial = obterPesoIndicador(context, faixas[i].first)
                        pesoBInicial = obterPesoIndicador(context, faixas[i + 1].first)
                        onAtualizarCanvas(); return true
                    }
                }
                return false
            }
            MotionEvent.ACTION_MOVE -> {
                val id = divisorArrastandoId ?: return false
                val dy = event.y - dragStartYLocal
                if (id == "MAIN_SUB") {
                    salvarProporcaoSubIndicadores(context, ratioInicialDrag - dy / alturaGrafico)
                    onAtualizarCanvas(); return true
                }
                val idx = id.removePrefix("SUB_").toIntOrNull() ?: return false
                if (idx in 0 until faixas.size - 1) {
                    val soma = pesoAInicial + pesoBInicial
                    val delta = (dy / alturaSub) * soma
                    val novoA = (pesoAInicial + delta).coerceIn(0.35f, soma - 0.35f)
                    salvarPesoIndicador(context, faixas[idx].first, novoA)
                    salvarPesoIndicador(context, faixas[idx + 1].first, soma - novoA)
                    onAtualizarCanvas(); return true
                }
                return false
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (divisorArrastandoId != null) {
                    divisorArrastandoId = null; onAtualizarCanvas(); return true
                }
                return false
            }
        }
        return false
    }

    fun desenharDivisoresArrastaveis(
        canvas: Canvas,
        faixasSub: List<Triple<String, Float, Float>>,
        left: Float,
        right: Float,
        isLight: Boolean
    ) {
        if (faixasSub.isEmpty()) return
        val cx = (left + right) * 0.5f
        faixasSub.forEachIndexed { idx, (_, yTopo, _) ->
            val id = if (idx == 0) "MAIN_SUB" else "SUB_${idx - 1}"
            val ativo = divisorArrastandoId == id
            paintDivisor.color = when {
                ativo -> Color.parseColor("#00E676")
                isLight -> Color.parseColor("#94A3B8")
                else -> Color.parseColor("#254E7A")
            }
            paintDivisor.strokeWidth = if (ativo) 3.5f else 2f
            canvas.drawLine(left, yTopo, right, yTopo, paintDivisor)
            paintPilula.color = when {
                ativo -> Color.parseColor("#00E676")
                isLight -> Color.parseColor("#0284C7")
                else -> Color.parseColor("#00E5FF")
            }
            canvas.drawRoundRect(RectF(cx - 34f, yTopo - 4f, cx + 34f, yTopo + 4f), 4f, 4f, paintPilula)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    fun criarAlcaArrastavelVertical(
        context: Context,
        chaveLayout: String,
        targetView: View,
        padraoDp: Int,
        minDp: Int = 140,
        maxDp: Int = 620,
        onRedimensionado: ((Int) -> Unit)? = null
    ): LinearLayout {
        val alturaInicialDp = obterAlturaDpSalva(context, chaveLayout, padraoDp).coerceIn(minDp, maxDp)
        targetView.layoutParams = (targetView.layoutParams ?: LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(context, alturaInicialDp)
        )).apply { height = dp(context, alturaInicialDp) }

        val handleTag = HANDLE_TAG_PREFIX + chaveLayout
        val handleContainer = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            isClickable = true
            isFocusable = true
            setPadding(0, dp(context, 8), 0, dp(context, 8))
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 28))
            contentDescription = "Alça para redimensionar o gráfico"
            tag = handleTag
        }

        val pillGrip = View(context).apply {
            isClickable = false
            isFocusable = false
            background = GradientDrawable().apply { cornerRadius = dp(context, 6).toFloat(); setColor(Color.parseColor("#00E5FF")) }
            layoutParams = LinearLayout.LayoutParams(dp(context, 96), dp(context, 10))
        }
        // Um único filho visual e um único listener por alça.
        handleContainer.addView(pillGrip)

        // O ScrollView/ScrollViewHorizontal acima rouba o gesto se so o pai
        // imediato receber requestDisallowInterceptTouchEvent. Percorre a cadeia.
        fun travarPais(v: View, travar: Boolean) {
            var atual: android.view.ViewParent? = v.parent
            while (atual != null) {
                atual.requestDisallowInterceptTouchEvent(travar)
                val proximo: android.view.ViewParent? = when (atual) {
                    is View -> atual.getParent()
                    else -> null
                }
                if (proximo == null) break
                atual = proximo
            }
        }

        var startRawY = 0f
        var startHeightPx = 0
        val toque = { v: View, event: android.view.MotionEvent ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    travarPais(v, true)
                    startRawY = event.rawY
                    startHeightPx = targetView.height.coerceAtLeast(dp(context, minDp))
                    (pillGrip.background as? GradientDrawable)?.setColor(Color.parseColor("#38BDF8"))
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val deltaPx = (event.rawY - startRawY).toInt()
                    val novaAlturaPx = (startHeightPx + deltaPx).coerceIn(dp(context, minDp), dp(context, maxDp))
                    targetView.layoutParams = targetView.layoutParams.apply { height = novaAlturaPx }
                    targetView.requestLayout(); targetView.postInvalidate()
                    onRedimensionado?.invoke((novaAlturaPx / context.resources.displayMetrics.density).toInt())
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    (pillGrip.background as? GradientDrawable)?.setColor(Color.parseColor("#00E5FF"))
                    val finalDp = (targetView.height / context.resources.displayMetrics.density).toInt()
                    salvarAlturaDp(context, chaveLayout, finalDp, minDp, maxDp)
                    travarPais(v, false)
                    true
                }
                else -> false
            }
        }
        handleContainer.setOnTouchListener(toque)

        // Reaproveito/recarrego: remove alças antigas com a mesma chave antes de reinflar.
        val parent = targetView.parent
        if (parent is android.view.ViewGroup) {
            val duplicadas = buildList {
                for (i in 0 until parent.childCount) {
                    val child = parent.getChildAt(i)
                    if (child !== handleContainer && child.tag == handleTag) add(child)
                }
            }
            duplicadas.forEach { parent.removeView(it) }
        }
        return handleContainer
    }

    fun criarBarraControleDimensoesGrafico(
        context: Context,
        chartView: View,
        chaveGrafico: String = "mercado_chart_principal",
        onAtualizarCanvas: () -> Unit
    ): LinearLayout {
        val tema = AppGlobalThemeEngine.obterTemaAtual(context)
        val bar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(context, 6), dp(context, 4), dp(context, 6), dp(context, 4))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 7).toFloat()
                setColor(tema.bgInput())
                setStroke(1, tema.borderCard())
            }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, dp(context, 4), 0, dp(context, 2))
            }
        }
        val txtInfo = TextView(context).apply {
            textSize = 9.5f; typeface = Typeface.MONOSPACE; setTextColor(tema.textSecondary())
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        fun atualizarLabel() {
            val hDp = obterAlturaDpSalva(context, chaveGrafico, 300)
            val subPct = (obterProporcaoSubIndicadores(context) * 100).toInt()
            txtInfo.text = "Tela: ${hDp}dp · RSI/Vol: ${subPct}%"
        }
        atualizarLabel()

        fun miniBtn(rotulo: String, @Suppress("UNUSED_PARAMETER") corHex: String, onClick: () -> Unit): TextView = TextView(context).apply {
            text = rotulo; textSize = 9.5f; maxLines = 1
            AppGlobalThemeEngine.estilizarBotaoPadrao(context, this, AppGlobalThemeEngine.EstiloBotaoApp.SECUNDARIO)
            setPadding(dp(context, 7), dp(context, 4), dp(context, 7), dp(context, 4))
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(dp(context, 3), 0, 0, 0) }
            setOnClickListener { onClick(); atualizarLabel(); onAtualizarCanvas() }
        }

        bar.addView(txtInfo)
        bar.addView(miniBtn("Tela -", "#CBD5E1") {
            val novo = (obterAlturaDpSalva(context, chaveGrafico, 300) - 35).coerceIn(180, 620)
            salvarAlturaDp(context, chaveGrafico, novo, 180, 620)
            chartView.layoutParams = chartView.layoutParams.apply { height = dp(context, novo) }
            chartView.requestLayout()
        })
        bar.addView(miniBtn("Tela +", "#00E5FF") {
            val novo = (obterAlturaDpSalva(context, chaveGrafico, 300) + 35).coerceIn(180, 620)
            salvarAlturaDp(context, chaveGrafico, novo, 180, 620)
            chartView.layoutParams = chartView.layoutParams.apply { height = dp(context, novo) }
            chartView.requestLayout()
        })
        bar.addView(miniBtn("RSI/Vol -", "#CBD5E1") { salvarProporcaoSubIndicadores(context, obterProporcaoSubIndicadores(context) - 0.05f) })
        bar.addView(miniBtn("RSI/Vol +", "#00E676") { salvarProporcaoSubIndicadores(context, obterProporcaoSubIndicadores(context) + 0.05f) })
        return bar
    }
}
