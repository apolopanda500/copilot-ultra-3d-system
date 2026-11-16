/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Pensamentos e falas flutuantes)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 * Mini balão flutuante com o texto de pensamento/fala do mascote.
 * Fica legível por ~6 s e só depois sobe + fade-out (tempo de ler).
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.TextView

class MascotBubbleView(context: Context, texto: String) : FrameLayout(context) {

    private val textoView = TextView(context)
    private val d = resources.displayMetrics.density

    init {
        isClickable = false
        isFocusable = false
        clipToPadding = false

        textoView.text = texto
        textoView.textSize = 14.5f
        textoView.setTextColor(Color.WHITE)
        textoView.typeface = Typeface.DEFAULT_BOLD
        textoView.setPadding((d * 18).toInt(), (d * 12).toInt(), (d * 18).toInt(), (d * 12).toInt())
        textoView.maxLines = 4
        textoView.maxWidth = (context.resources.displayMetrics.widthPixels * 0.82f).toInt()
        textoView.setLineSpacing(0f, 1.18f)
        textoView.gravity = Gravity.CENTER
        textoView.elevation = (d * 6).toFloat()
        textoView.background = GradientDrawable().apply {
            setColor(Color.parseColor("#101C2E"))
            setStroke((d * 1.5f).toInt().coerceAtLeast(1), Color.parseColor("#38BDF8"))
            cornerRadius = d * 20f
        }
        addView(textoView, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER))
    }

    /**
     * Mantém o balão parado (tempo de leitura) e depois sobe suavemente.
     * O tempo é controlado por Handler (postDelayed) para funcionar mesmo com
     * "escala de animação = 0" no aparelho — antes o balão sumia na hora.
     */
    private val duracaoVisivelMs = 3_000L
    private val duracaoFadeSaidaMs = 350L

    fun animarEDesaparecer(aoFim: (() -> Unit)? = null) {
        postDelayed({
            try {
                val fade = ObjectAnimator.ofFloat(this, "alpha", alpha, 0f).setDuration(duracaoFadeSaidaMs)
                val subida = ObjectAnimator.ofFloat(this, "translationY", translationY, translationY - 30f).setDuration(duracaoFadeSaidaMs)
                AnimatorSet().apply {
                    playTogether(fade, subida)
                    start()
                }
            } catch (_: Exception) {}
            // Remove sempre, mesmo que o sistema tenha desligado as animações
            postDelayed({ aoFim?.invoke() }, duracaoFadeSaidaMs)
        }, duracaoVisivelMs - duracaoFadeSaidaMs)
    }
}
