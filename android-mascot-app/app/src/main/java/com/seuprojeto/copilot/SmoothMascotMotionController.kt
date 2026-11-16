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

    private companion object {
        const val DURACAO_MINIMA_MS = 3200L
        const val DURACAO_MAXIMA_MS = 6500L
        const val VELOCIDADE_HUMANA_PX_POR_SEG = 140f
        const val PAUSA_ENTRE_PASSEIOS_MS = 16_000L
    }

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
                val e = interpolacaoQuinticHumana(t)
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

    /** Curva Quintic Ease-In-Out: saída ultra suave, cruzeiro linear e parada sem tranco. */
    private fun interpolacaoQuinticHumana(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        return if (x < 0.5f) {
            16f * x * x * x * x * x
        } else {
            1f - Math.pow((-2.0 * x + 2.0), 5.0).toFloat() / 2f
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
        duracaoViagemMs = calcularDuracaoTrajetoHumano(x - origemX, y - origemY).toFloat()
        inicioViagemNs = System.nanoTime()
        emMovimento = true
    }

    /** Duração proporcional à distância em ritmo humano sereno (3,2s a 6,5s). */
    fun calcularDuracaoTrajetoHumano(dx: Float, dy: Float): Long {
        val distanciaPx = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
        val msCalculado = ((distanciaPx / VELOCIDADE_HUMANA_PX_POR_SEG) * 1000f).toLong()
        return msCalculado.coerceIn(DURACAO_MINIMA_MS, DURACAO_MAXIMA_MS)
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
