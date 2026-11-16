package com.seuprojeto.copilot

import android.view.Choreographer
import android.view.WindowManager

/** Controlador único de posição do mascote: curva humana (smootherstep), subpixel
 *  na view e WindowManager atualizado só quando o pixel inteiro muda. */
class SmoothMascotMotionController(
    private val windowManager: WindowManager,
    private val overlayView: android.view.View,
    private val layoutParams: WindowManager.LayoutParams
) {
    private val choreographer = Choreographer.getInstance()
    private var rodando = false
    private var ultimoFrameNanos = 0L
    private var ultimoCallbackMovimentoMs = 0L

    private var posAtualX = layoutParams.x.toFloat()
    private var posAtualY = layoutParams.y.toFloat()
    private var ultimoXEnviado = layoutParams.x
    private var ultimoYEnviado = layoutParams.y
    var destinoX = posAtualX
    var destinoY = posAtualY
    var arrastandoPeloUsuario = false

    private var origemX = posAtualX
    private var origemY = posAtualY
    private var inicioViagemNs = System.nanoTime()
    private var duracaoViagemMs = 900f

    var emMovimento = false
        private set
    var onChegou: (() -> Unit)? = null
    var onMovimento: (() -> Unit)? = null

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!rodando) return
            ultimoFrameNanos = frameTimeNanos

            if (!arrastandoPeloUsuario) {
                val decorrido = (System.nanoTime() - inicioViagemNs) / 1_000_000f
                val t = (decorrido / duracaoViagemMs).coerceIn(0f, 1f)
                val e = t * t * t * (t * (t * 6f - 15f) + 10f)
                posAtualX = origemX + (destinoX - origemX) * e
                posAtualY = origemY + (destinoY - origemY) * e
                if (t >= 1f) {
                    posAtualX = destinoX; posAtualY = destinoY
                    if (emMovimento) {
                        emMovimento = false
                        try { onChegou?.invoke() } catch (_: Exception) {}
                    }
                }
                val novoX = kotlin.math.floor(posAtualX).toInt()
                val novoY = kotlin.math.floor(posAtualY).toInt()
                if (novoX != ultimoXEnviado || novoY != ultimoYEnviado) {
                    ultimoXEnviado = novoX; ultimoYEnviado = novoY
                    layoutParams.x = novoX; layoutParams.y = novoY
                    try { windowManager.updateViewLayout(overlayView, layoutParams) } catch (_: Exception) {}
                    val agora = System.currentTimeMillis()
                    if (agora - ultimoCallbackMovimentoMs > 60) {
                        ultimoCallbackMovimentoMs = agora
                        try { onMovimento?.invoke() } catch (_: Exception) {}
                    }
                }
                overlayView.translationX = posAtualX - novoX
                overlayView.translationY = posAtualY - novoY
            } else {
                overlayView.translationX = 0f; overlayView.translationY = 0f
                ultimoXEnviado = layoutParams.x; ultimoYEnviado = layoutParams.y
            }
            choreographer.postFrameCallback(this)
        }
    }

    fun iniciar() {
        if (rodando) return
        rodando = true
        ultimoFrameNanos = 0L
        choreographer.postFrameCallback(frameCallback)
    }

    fun moverPara(x: Float, y: Float) {
        if (emMovimento && x == destinoX && y == destinoY) return
        origemX = posAtualX; origemY = posAtualY
        destinoX = x; destinoY = y
        val dist = kotlin.math.hypot((x - origemX).toDouble(), (y - origemY).toDouble()).toFloat()
        duracaoViagemMs = (520f + dist * 2.6f).coerceIn(800f, 2_400f)
        inicioViagemNs = System.nanoTime()
        emMovimento = true
    }

    fun sincronizarPosicaoAposArraste(x: Int, y: Int) {
        posAtualX = x.toFloat(); posAtualY = y.toFloat()
        destinoX = posAtualX; destinoY = posAtualY
        origemX = posAtualX; origemY = posAtualY
        emMovimento = false
        inicioViagemNs = System.nanoTime()
        ultimoXEnviado = x; ultimoYEnviado = y
        overlayView.translationX = 0f; overlayView.translationY = 0f
    }

    fun parar() {
        rodando = false
        choreographer.removeFrameCallback(frameCallback)
    }
}
