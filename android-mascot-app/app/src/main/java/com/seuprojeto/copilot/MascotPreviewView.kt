/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Pré-visualização de trajes)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.view.View
import kotlin.math.min

/**
 * Mini mascote renderizado ao vivo — usado na Galeria de Trajes/Classes.
 * Desenha o tipo passado com a paleta/gênero atuais do usuário.
 */
class MascotPreviewView(
    context: Context,
    private val tipo: TiposMascote,
    private val genero: GeneroMascote,
    private val paleta: MascoteArte.Paleta
) : View(context) {

    private var phase = 0f
    private var animator: ValueAnimator? = null

    init {
        isClickable = false
        isFocusable = false
        startLifeLoop()
    }

    private fun startLifeLoop() {
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, (2 * Math.PI).toFloat()).apply {
            duration = 3200L
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener { phase = it.animatedValue as Float; invalidate() }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        animator = null
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        if (w <= 0f) return
        val cx = w / 2f
        val cy = w * 0.56f
        val r = w * 0.40f

        MascoteArte.desenhar(
            canvas, cx, cy, r,
            tipo, genero, false, "neutro", paleta,
            1f,
            phase,
            0f,
            0,
            null
        )
    }
}
