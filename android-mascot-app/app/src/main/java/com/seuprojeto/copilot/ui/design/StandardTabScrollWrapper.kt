package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ScrollView
import android.widget.TextView

object StandardTabScrollWrapper {

    private fun dp(context: Context, v: Int): Int = (v * context.resources.displayMetrics.density).toInt()

    /**
     * Envolve qualquer aba em um contêiner padronizado com:
     * 1. Barra lateral de rolagem visível (isVerticalScrollBarEnabled = true)
     * 2. Scroll suave sem perder posição
     * 3. Botão padrão discreto (↓ Fim / ↑ Topo) no canto inferior direito para navegação rápida
     */
    fun envolverAbaComScrollPadrao(
        context: Context,
        conteudoAba: View,
        exibirBotaoRapido: Boolean = true
    ): FrameLayout {
        val frame = FrameLayout(context).apply {
            setBackgroundColor(Color.parseColor("#070B14"))
        }

        val scrollView = ScrollView(context).apply {
            isVerticalScrollBarEnabled = true
            scrollBarStyle = View.SCROLLBARS_INSIDE_OVERLAY
            // Evita NPE de ScrollBarDrawable.mutate() em alguns devices Samsung.
            isScrollbarFadingEnabled = true
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_ALWAYS
            addView(conteudoAba)
        }
        frame.addView(
            scrollView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        if (exibirBotaoRapido) {
            var noTopo = true
            val btnScrollRapido = TextView(context).apply {
                text = "↓ Fim"
                textSize = 10.5f
                gravity = Gravity.CENTER
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setTextColor(Color.parseColor("#00E5FF"))
                setPadding(dp(context, 10), dp(context, 7), dp(context, 10), dp(context, 7))
                background = GradientDrawable().apply {
                    cornerRadius = dp(context, 16).toFloat()
                    setColor(Color.argb(230, 12, 19, 36))
                    setStroke(dp(context, 1), Color.parseColor("#00E5FF"))
                }
                setOnClickListener {
                    if (noTopo) {
                        scrollView.fullScroll(View.FOCUS_DOWN)
                        text = "↑ Topo"
                        noTopo = false
                    } else {
                        scrollView.fullScroll(View.FOCUS_UP)
                        text = "↓ Fim"
                        noTopo = true
                    }
                }
            }

            scrollView.setOnScrollChangeListener { _, _, scrollY, _, _ ->
                val pertoDoTopo = scrollY < dp(context, 140)
                if (pertoDoTopo && !noTopo) {
                    noTopo = true
                    btnScrollRapido.text = "↓ Fim"
                } else if (!pertoDoTopo && noTopo) {
                    noTopo = false
                    btnScrollRapido.text = "↑ Topo"
                }
            }

            val paramsBtn = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.BOTTOM or Gravity.END
                setMargins(0, 0, dp(context, 12), dp(context, 12))
            }
            frame.addView(btnScrollRapido, paramsBtn)
        }

        return frame
    }
}