/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Pensamentos e falas flutuantes)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.LinearLayout

/**
 * Mini balão flutuante com o texto de pensamento/fala do mascote.
 * Exibe texto por ~2,4 s, subindo + fade-out, e se remove sozinho.
 */
class MascotBubbleView(context: Context, texto: String) : FrameLayout(context) {

    private val textoView = TextView(context)

    init {
        isClickable = false
        isFocusable = false
        clipToPadding = false

        textoView.text = texto
        textoView.textSize = 13f
        textoView.setTextColor(Color.WHITE)
        textoView.typeface = Typeface.DEFAULT_BOLD
        textoView.setPadding(24, 14, 24, 14)
        textoView.maxLines = 3
        textoView.setLineSpacing(1f, 0.95f)
        textoView.gravity = Gravity.CENTER
        textoView.background = GradientDrawable().apply {
            setColor(Color.parseColor("#1E293B"))
            setStroke(1, Color.parseColor("#334155"))
            cornerRadius = 18f
        }
        addView(textoView, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER))
    }

    fun animarEDesaparecer(aoFim: (() -> Unit)? = null) {
        val subida = ObjectAnimator.ofFloat(this, "translationY", 0f, -170f)
        val fade   = ObjectAnimator.ofFloat(this, "alpha", 1f, 0f)
        subida.duration = 2400L
        fade.duration = 2400L

        subida.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) { aoFim?.invoke() }
        })
        fade.addListener(object : AnimatorListenerAdapter() {})

        subida.start()
        fade.start()
    }
}
