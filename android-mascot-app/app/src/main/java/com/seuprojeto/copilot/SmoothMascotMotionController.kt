/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.view.Choreographer
import android.view.WindowManager
import kotlin.math.cos
import kotlin.math.sin

/**
 * Controlador de movimento suave do mascote a ~60 FPS reais via Choreographer.
 *
 * Objetivo: substituir saltos/interpolação linear por aceleração amortecida
 * (exponential damping), com micro-flutuação orgânica (respiração/passarela),
 * mantendo o View invalidado a cada frame para um desenho fluido do avatar.
 */
class SmoothMascotMotionController(
    private val windowManager: WindowManager,
    private val overlayView: android.view.View,
    private val layoutParams: WindowManager.LayoutParams
) {

    private val choreographer = Choreographer.getInstance()
    private var rodando = false
    private var ultimoFrameNanos = 0L
    private var tempoVivo = 0f
    private var ultimoCallbackMovimentoMs = 0L

    // Posição real com ponto flutuante (evita "degraus" de pixel inteiro)
    private var posAtualX = layoutParams.x.toFloat()
    private var posAtualY = layoutParams.y.toFloat()

    // Destino para onde o mascote desliza
    var destinoX = posAtualX
    var destinoY = posAtualY
    var arrastandoPeloUsuario = false

    /** true enquanto o mascote está a caminho do destino (usado para disparar onChegou uma vez). */
    var emMovimento = false
        private set

    /** Chamado uma única vez quando o mascote atinge o destino (distância < 2.5px). */
    var onChegou: (() -> Unit)? = null

    /**
     * Callback quando o mascote se move (roaming ou arrasto). Usado para a bolha
     * de pensamento acompanhar a cabeça em tempo real.
     */
    var onMovimento: (() -> Unit)? = null

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!rodando) return

            val dt = if (ultimoFrameNanos == 0L) 0.016f
            else ((frameTimeNanos - ultimoFrameNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            ultimoFrameNanos = frameTimeNanos
            tempoVivo += dt

            if (!arrastandoPeloUsuario) {
                // 1. Interpolação exponencial suave (amortecimento realista)
                val suavizacao = 1f - Math.exp((-6.5 * dt)).toFloat()
                posAtualX += (destinoX - posAtualX) * suavizacao
                posAtualY += (destinoY - posAtualY) * suavizacao

                // 2. Move a janela SOMENTE quando há deslocamento real de destino/arraste.
                //    A flutuação/respiração fina já acontece no onDraw do MascotAvatarView
                //    (canvas.translate) — zero updateViewLayout em repouso (antes ~12/s).
                val novoX = posAtualX.toInt()
                val novoY = posAtualY.toInt()

                if (kotlin.math.abs(novoX - layoutParams.x) >= 2 ||
                    kotlin.math.abs(novoY - layoutParams.y) >= 2
                ) {
                    layoutParams.x = novoX
                    layoutParams.y = novoY
                    try { windowManager.updateViewLayout(overlayView, layoutParams) } catch (_: Exception) {}

                    // Acompanha o movimento (nuvem é filha da janela, move junto)
                    val agoraMs = System.currentTimeMillis()
                    if (agoraMs - ultimoCallbackMovimentoMs > 60) {
                        ultimoCallbackMovimentoMs = agoraMs
                        try { onMovimento?.invoke() } catch (_: Exception) {}
                    }
                }

                // 3. Detecta chegada ao destino (uma única vez por viagem)
                if (emMovimento) {
                    val distancia = kotlin.math.hypot(
                        (destinoX - posAtualX).toDouble(),
                        (destinoY - posAtualY).toDouble()
                    )
                    if (distancia < 2.5) {
                        emMovimento = false
                        try { onChegou?.invoke() } catch (_: Exception) {}
                    }
                }
            }

            // Força redesenho fluido do avatar interno (olhar, asas, respiração) a ~60 FPS
            overlayView.invalidate()

            choreographer.postFrameCallback(this)
        }
    }

    fun iniciar() {
        if (rodando) return
        rodando = true
        ultimoFrameNanos = 0L
        choreographer.postFrameCallback(frameCallback)
    }

    /** Define o destino e marca a viagem ativa (aciona onChegou ao chegar). */
    fun moverPara(x: Float, y: Float) {
        destinoX = x
        destinoY = y
        emMovimento = true
    }

    /** Sincroniza o controlador com uma posição real (normal após arraste pelo usuário). */
    fun sincronizarPosicaoAposArraste(x: Int, y: Int) {
        posAtualX = x.toFloat()
        posAtualY = y.toFloat()
        destinoX = posAtualX
        destinoY = posAtualY
    }

    fun parar() {
        rodando = false
        choreographer.removeFrameCallback(frameCallback)
    }
}