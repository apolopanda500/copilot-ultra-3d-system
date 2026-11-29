package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

object ClineStyleTerminalBackgroundAndBlocks {

    var modoPlanejarAtivo: Boolean = false

    private fun dp(context: Context, v: Int): Int = (v * context.resources.displayMetrics.density).toInt()

    /**
     * Cria um fundo estilo Cline + OpenCode para o visor do Terminal:
     * Fundo escuro #070B14 + grade micro-pontilhada sutil + filete lateral ciano luminoso + borda 2dp.
     */
    fun criarFundoGradeCline(context: Context): Drawable {
        val densidade = context.resources.displayMetrics.density
        val espacoGrade = 22f * densidade
        val raioCanto = 12f * densidade

        return object : Drawable() {
            private val paintBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#070B14")
                style = Paint.Style.FILL
            }
            private val paintPonto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(36, 56, 189, 248) // Pontos azul-ciano bem discretos
                style = Paint.Style.FILL
            }
            private val paintFileteCiano = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(170, 0, 229, 255)
                style = Paint.Style.FILL
            }
            private val paintBorda = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1E3254")
                style = Paint.Style.STROKE
                strokeWidth = 2f * densidade
            }

            override fun draw(canvas: Canvas) {
                val rect = RectF(bounds)
                if (rect.width() <= 0f || rect.height() <= 0f) return

                val saveCount = canvas.save()
                val clipPath = Path().apply { addRoundRect(rect, raioCanto, raioCanto, Path.Direction.CW) }
                canvas.clipPath(clipPath)

                // 1. Fundo base escuro
                canvas.drawRect(rect, paintBg)

                // 2. Grade micro-pontilhada técnica
                var x = espacoGrade
                while (x < rect.right) {
                    var y = espacoGrade
                    while (y < rect.bottom) {
                        canvas.drawCircle(x, y, 1.3f * densidade, paintPonto)
                        y += espacoGrade
                    }
                    x += espacoGrade
                }

                // 3. Filete vertical luminoso à esquerda (assinatura visual Cline/IDE)
                canvas.drawRect(rect.left, rect.top, rect.left + (3f * densidade), rect.bottom, paintFileteCiano)

                canvas.restoreToCount(saveCount)

                // 4. Borda externa nítida 2dp
                canvas.drawRoundRect(rect, raioCanto, raioCanto, paintBorda)
            }

            override fun setAlpha(alpha: Int) { paintBg.alpha = alpha }
            override fun setColorFilter(colorFilter: ColorFilter?) { paintBg.colorFilter = colorFilter }
            @Deprecated("Deprecated in Java")
            override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
        }
    }

    /**
     * Cria a pílula alternadora estilo Cline: [📋 Planejar] <-> [⚡ Agir]
     */
    fun criarAlternadorPlanejarAgirCline(
        context: Context,
        onModoAlterado: (Boolean) -> Unit
    ): TextView {
        return TextView(context).apply {
            textSize = 10.5f
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setPadding(dp(context, 10), dp(context, 5), dp(context, 10), dp(context, 5))

            fun atualizarVisual() {
                if (modoPlanejarAtivo) {
                    text = "📋 Planejar"
                    setTextColor(Color.parseColor("#38BDF8"))
                    background = GradientDrawable().apply {
                        cornerRadius = dp(context, 7).toFloat()
                        setColor(Color.parseColor("#0F233C"))
                        setStroke(1, Color.parseColor("#38BDF8"))
                    }
                } else {
                    text = "⚡ Agir"
                    setTextColor(Color.parseColor("#00E676"))
                    background = GradientDrawable().apply {
                        cornerRadius = dp(context, 7).toFloat()
                        setColor(Color.parseColor("#0B261D"))
                        setStroke(1, Color.parseColor("#00E676"))
                    }
                }
            }

            atualizarVisual()
            setOnClickListener {
                modoPlanejarAtivo = !modoPlanejarAtivo
                atualizarVisual()
                onModoAlterado(modoPlanejarAtivo)
            }
        }
    }
}
