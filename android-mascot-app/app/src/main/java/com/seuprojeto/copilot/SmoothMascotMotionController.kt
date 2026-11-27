package com.seuprojeto.copilot

import android.view.Choreographer
import android.view.WindowManager
import kotlin.math.hypot
import kotlin.math.pow

/** Controlador de posição do mascote: movimento 100% GPU via translationX/Y,
 *  consolidando no WindowManager apenas ao final do trajeto. */
class SmoothMascotMotionController(
    private val windowManager: WindowManager,
    private val overlayView: android.view.View,
    private val layoutParams: WindowManager.LayoutParams
) {
    private val choreographer = Choreographer.getInstance()
    private var rodando = false
    private var ultimoCallbackMovimentoMs = 0L

    private var posAtualX = layoutParams.x.toFloat()
    private var posAtualY = layoutParams.y.toFloat()
    var destinoX = posAtualX
    var destinoY = posAtualY
    var arrastandoPeloUsuario = false
    @Volatile private var economiaDesligandoMovimento = false

    private var origemX = posAtualX
    private var origemY = posAtualY
    private var inicioViagemNs = System.nanoTime()
    private var duracaoViagemMs = 3200f

    private companion object {
        const val DURACAO_MINIMA_MS = 3200L
        const val DURACAO_MAXIMA_MS = 6500L
        const val VELOCIDADE_HUMANA_PX_POR_SEG = 140f
    }

    var emMovimento = false
        private set
    var onChegou: (() -> Unit)? = null
    var onMovimento: (() -> Unit)? = null

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!rodando) return
            if (arrastandoPeloUsuario) {
                overlayView.translationX = 0f
                overlayView.translationY = 0f
                posAtualX = layoutParams.x.toFloat()
                posAtualY = layoutParams.y.toFloat()
                emMovimento = false
                choreographer.postFrameCallback(this)
                return
            }

            if (emMovimento) {
                val decorrido = (System.nanoTime() - inicioViagemNs) / 1_000_000f
                val t = (decorrido / duracaoViagemMs).coerceIn(0f, 1f)
                val e = interpolacaoQuinticHumana(t)
                posAtualX = origemX + (destinoX - origemX) * e
                posAtualY = origemY + (destinoY - origemY) * e

                // GPU-only durante o trajeto: sem updateViewLayout por frame
                overlayView.translationX = posAtualX - layoutParams.x
                overlayView.translationY = posAtualY - layoutParams.y

                val agora = System.currentTimeMillis()
                if (agora - ultimoCallbackMovimentoMs > 60) {
                    ultimoCallbackMovimentoMs = agora
                    try { onMovimento?.invoke() } catch (_: Exception) {}
                }

                if (t >= 1f) {
                    consolidarPosicaoFinal()
                }
            }
            choreographer.postFrameCallback(this)
        }
    }

    private fun consolidarPosicaoFinal() {
        posAtualX = destinoX
        posAtualY = destinoY
        layoutParams.x = destinoX.toInt()
        layoutParams.y = destinoY.toInt()
        overlayView.translationX = 0f
        overlayView.translationY = 0f
        try { windowManager.updateViewLayout(overlayView, layoutParams) } catch (_: Exception) {}
        if (emMovimento) {
            emMovimento = false
            try { onChegou?.invoke() } catch (_: Exception) {}
        }
    }

    private fun interpolacaoQuinticHumana(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        return if (x < 0.5f) 16f * x * x * x * x * x
        else 1f - (-2.0 * x + 2.0).pow(5.0).toFloat() / 2f
    }

    fun iniciar() {
        if (rodando) return
        rodando = true
        choreographer.postFrameCallback(frameCallback)
    }

    fun moverPara(x: Float, y: Float) {
        if (com.seuprojeto.copilot.automation.engine.NotificationAndBatteryOptimizer.modoEconomiaAtivo) return
        val posRealX = layoutParams.x + overlayView.translationX
        val posRealY = layoutParams.y + overlayView.translationY
        if (emMovimento && x == destinoX && y == destinoY) return
        origemX = posRealX
        origemY = posRealY
        posAtualX = posRealX
        posAtualY = posRealY
        destinoX = x
        destinoY = y
        duracaoViagemMs = calcularDuracaoTrajetoHumano(x - origemX, y - origemY).toFloat()
        inicioViagemNs = System.nanoTime()
        emMovimento = true
    }

    fun calcularDuracaoTrajetoHumano(dx: Float, dy: Float): Long {
        val distanciaPx = hypot(dx.toDouble(), dy.toDouble()).toFloat()
        val msCalculado = ((distanciaPx / VELOCIDADE_HUMANA_PX_POR_SEG) * 1000f).toLong()
        return msCalculado.coerceIn(DURACAO_MINIMA_MS, DURACAO_MAXIMA_MS)
    }

    fun sincronizarPosicaoAposArraste(x: Int, y: Int) {
        posAtualX = x.toFloat(); posAtualY = y.toFloat()
        destinoX = posAtualX; destinoY = posAtualY
        origemX = posAtualX; origemY = posAtualY
        emMovimento = false
        inicioViagemNs = System.nanoTime()
        overlayView.translationX = 0f
        overlayView.translationY = 0f
    }

    fun setEconomiaAtiva(ativa: Boolean) {
        economiaDesligandoMovimento = ativa
        if (ativa && emMovimento) {
            layoutParams.x = (layoutParams.x + overlayView.translationX).toInt()
            layoutParams.y = (layoutParams.y + overlayView.translationY).toInt()
            overlayView.translationX = 0f
            overlayView.translationY = 0f
            posAtualX = layoutParams.x.toFloat()
            posAtualY = layoutParams.y.toFloat()
            destinoX = posAtualX; destinoY = posAtualY
            emMovimento = false
            try { windowManager.updateViewLayout(overlayView, layoutParams) } catch (_: Exception) {}
        }
    }

    fun parar() {
        rodando = false
        choreographer.removeFrameCallback(frameCallback)
    }
}
