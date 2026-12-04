package com.seuprojeto.copilot.ui.design

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

object ResizablePaneAndSubIndicatorEngine {

    private const val PREFS = "copilot_resizable_layout_v1"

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

        val handleContainer = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(context, 4), 0, dp(context, 4))
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 18))
        }

        val pillGrip = View(context).apply {
            background = GradientDrawable().apply { cornerRadius = dp(context, 4).toFloat(); setColor(Color.parseColor("#254E7A")) }
            layoutParams = LinearLayout.LayoutParams(dp(context, 56), dp(context, 4))
        }
        handleContainer.addView(pillGrip)

        var startRawY = 0f
        var startHeightPx = 0
        handleContainer.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    v.parent?.requestDisallowInterceptTouchEvent(true)
                    startRawY = event.rawY
                    startHeightPx = targetView.height.coerceAtLeast(dp(context, minDp))
                    (pillGrip.background as? GradientDrawable)?.setColor(Color.parseColor("#00E5FF"))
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
                    (pillGrip.background as? GradientDrawable)?.setColor(Color.parseColor("#254E7A"))
                    val finalDp = (targetView.height / context.resources.displayMetrics.density).toInt()
                    salvarAlturaDp(context, chaveLayout, finalDp, minDp, maxDp)
                    v.parent?.requestDisallowInterceptTouchEvent(false)
                    true
                }
                else -> false
            }
        }
        return handleContainer
    }

    fun criarBarraControleDimensoesGrafico(
        context: Context,
        chartView: View,
        chaveGrafico: String = "mercado_chart_principal",
        onAtualizarCanvas: () -> Unit
    ): LinearLayout {
        val bar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(context, 6), dp(context, 4), dp(context, 6), dp(context, 4))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 7).toFloat()
                setColor(Color.parseColor("#0A101D"))
                setStroke(1, Color.parseColor("#1E3254"))
            }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, dp(context, 4), 0, dp(context, 2))
            }
        }
        val txtInfo = TextView(context).apply {
            textSize = 9.5f; typeface = Typeface.MONOSPACE; setTextColor(Color.parseColor("#94A3B8"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        fun atualizarLabel() {
            val hDp = obterAlturaDpSalva(context, chaveGrafico, 300)
            val subPct = (obterProporcaoSubIndicadores(context) * 100).toInt()
            txtInfo.text = "Tela: ${hDp}dp · RSI/Vol: ${subPct}%"
        }
        atualizarLabel()

        fun miniBtn(rotulo: String, corHex: String, onClick: () -> Unit): TextView = TextView(context).apply {
            text = rotulo; textSize = 9.5f; maxLines = 1
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.parseColor(corHex))
            setPadding(dp(context, 7), dp(context, 4), dp(context, 7), dp(context, 4))
            background = GradientDrawable().apply { cornerRadius = dp(context, 5).toFloat(); setColor(Color.parseColor("#131C2E")); setStroke(1, Color.parseColor("#253859")) }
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
