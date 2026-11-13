package com.seuprojeto.copilot

import android.animation.ValueAnimator
import android.os.Handler
import android.os.Looper
import android.view.animation.AccelerateDecelerateInterpolator
import io.github.sceneview.math.Rotation
import io.github.sceneview.node.ModelNode
import kotlin.math.sin

class MascotSkeletalAnimator(private val modelNode: ModelNode) {

    private var activeProceduralLoop: ValueAnimator? = null

    // 1. Pose de voo (usa o clip de animação do GLB se existir)
    fun animateFlyingPose(directionX: Float) {
        stopProceduralLoop()
        playClipByNameOrIndex(listOf("Fly", "Jump", "Fall"), fallbackIndex = 1, loop = true)
        val leanAngle = (directionX * 0.08f).coerceIn(-25f, 25f)
        modelNode.rotation = Rotation(18f, leanAngle, -leanAngle * 0.5f)
    }

    // 2. Ação de tocar/clicar (estende o braço no clip do GLB; dispara o clique no ápice)
    fun animateTouchAction(targetX: Float, currentWinX: Float, onImpactFrame: () -> Unit) {
        stopProceduralLoop()
        playClipByNameOrIndex(listOf("Point", "Touch", "Punch", "Click"), fallbackIndex = 2, loop = false)

        val isRight = targetX >= currentWinX
        val side = if (isRight) 1f else -1f
        // Inclina o tronco para o lado do alvo
        modelNode.rotation = Rotation(10f, 20f * side, 0f)

        var impactFired = false
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 220L
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener { anim ->
                val p = anim.animatedValue as Float
                modelNode.rotation = Rotation(10f + 10f * p, 20f * side * p, 0f)
                if (p >= 0.85f && !impactFired) {
                    impactFired = true
                    onImpactFrame()
                }
            }
            start()
        }
    }

    // 3. Loop de "trabalhando" (analise/operacao - clip alternado de digitacao)
    fun animateWorkingLoop() {
        stopProceduralLoop()
        playClipByNameOrIndex(listOf("Typing", "Work", "Think", "Talk"), fallbackIndex = 3, loop = true)

        // Balanco leve do tronco como feedback de "pensando/operando"
        activeProceduralLoop = ValueAnimator.ofFloat(0f, (2 * Math.PI).toFloat()).apply {
            duration = 1200L
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener { anim ->
                val phase = anim.animatedValue as Float
                modelNode.rotation = Rotation(
                    x = 8f + sin(phase) * 4f,
                    y = sin(phase * 0.5f) * 12f,
                    z = 0f
                )
            }
            start()
        }
    }

    // 4. Retorno suave à postura natural (Idle)
    fun resetToIdlePose() {
        stopProceduralLoop()
        modelNode.rotation = Rotation(0f, 0f, 0f)
        try {
            modelNode.playAnimation(0, loop = true)
        } catch (_: Exception) {
        }
    }

    private fun stopProceduralLoop() {
        activeProceduralLoop?.cancel()
        activeProceduralLoop = null
    }

    private fun playClipByNameOrIndex(names: List<String>, fallbackIndex: Int, loop: Boolean) {
        for (name in names) {
            try {
                val idx = modelNode.animationIndex(name)
                if (idx != null && idx >= 0) {
                    modelNode.playAnimation(idx, loop = loop)
                    return
                }
            } catch (_: Exception) {
            }
        }
        try {
            modelNode.playAnimation(fallbackIndex, loop = loop)
        } catch (_: Exception) {
            // Clip não disponível: mantém o primeiro clip disponível (0)
            try {
                modelNode.playAnimation(0, loop = loop)
            } catch (_: Exception) {
            }
        }
    }
}
