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

import android.animation.ValueAnimator
import android.view.animation.AccelerateDecelerateInterpolator
import io.github.sceneview.math.Rotation
import io.github.sceneview.node.ModelNode
import kotlin.math.sin

class MascotSkeletalAnimator(private val modelNode: ModelNode) {

    private var activeProceduralLoop: ValueAnimator? = null

    // 1. Pose de voo (usa o clip de animacao do GLB se existir)
    fun animateFlyingPose(directionX: Float) {
        stopProceduralLoop()
        playClipByNameOrIndex(listOf("Fly", "Jump", "Fall"), loop = true)
        val leanAngle = (directionX * 0.08f).coerceIn(-25f, 25f)
        modelNode.rotation = Rotation(18f, leanAngle, -leanAngle * 0.5f)
    }

    // 2. Acao de tocar/clicar (clip do GLB; dispara o clique no apice)
    fun animateTouchAction(targetX: Float, currentWinX: Float, onImpactFrame: () -> Unit) {
        stopProceduralLoop()
        playClipByNameOrIndex(listOf("Point", "Touch", "Punch", "Click"), loop = false)

        val isRight = targetX >= currentWinX
        val side = if (isRight) 1f else -1f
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

    // 3. Loop de "trabalhando" (clip alternado de digitacao)
    fun animateWorkingLoop() {
        stopProceduralLoop()
        playClipByNameOrIndex(listOf("Typing", "Work", "Think", "Talk"), loop = true)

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

    // 4. Retorno suave a postura natural (Idle)
    fun resetToIdlePose() {
        stopProceduralLoop()
        modelNode.rotation = Rotation(0f, 0f, 0f)
        playClipByNameOrIndex(listOf("Idle", "idle", "Idle_A", "Breathing Idle"), loop = true)
    }

    private fun stopProceduralLoop() {
        activeProceduralLoop?.cancel()
        activeProceduralLoop = null
    }

    // SceneView 2.2.1: playAnimation(animationName: String, speed: Float, loop: Boolean)
    // Nao ha animationIndex(name); o loader retorna animacoes por nome.
    private fun playClipByNameOrIndex(names: List<String>, loop: Boolean) {
        for (name in names) {
            try {
                modelNode.playAnimation(name, loop = loop)
                return
            } catch (_: Exception) {
            }
        }
    }
}
