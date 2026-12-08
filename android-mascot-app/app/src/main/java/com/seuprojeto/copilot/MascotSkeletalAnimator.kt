/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Animador Procedural — 10/10)
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.view.animation.AccelerateDecelerateInterpolator
import io.github.sceneview.math.Rotation
import kotlin.math.sin

class MascotSkeletalAnimator(private val modelNode: MascotPose) {

    private var activeProceduralLoop: ValueAnimator? = null
    private var touchAnimator: ValueAnimator? = null

    fun animateFlyingPose(directionX: Float) {
        stopProceduralLoop()
        playClipByNameOrIndex(listOf("Fly", "Jump", "Fall"), loop = true)
        val leanAngle = (directionX * 0.08f).coerceIn(-25f, 25f)
        modelNode.rotation = Rotation(18f, leanAngle, -leanAngle * 0.5f)
    }

    fun animateTouchAction(targetX: Float, currentWinX: Float, onImpactFrame: () -> Unit) {
        stopProceduralLoop()
        playClipByNameOrIndex(listOf("Point", "Touch", "Punch", "Click"), loop = false)

        val isRight = targetX >= currentWinX
        val side = if (isRight) 1f else -1f
        modelNode.rotation = Rotation(10f, 20f * side, 0f)

        var impactFired = false
        touchAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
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
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    if (!impactFired) {
                        impactFired = true
                        onImpactFrame()
                    }
                    touchAnimator = null
                }
            })
            start()
        }
    }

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

    fun resetToIdlePose() {
        stopProceduralLoop()
        modelNode.rotation = Rotation(0f, 0f, 0f)
        playClipByNameOrIndex(listOf("Idle", "idle", "Idle_A", "Breathing Idle"), loop = true)
    }

    fun stopProceduralLoop() {
        activeProceduralLoop?.cancel()
        activeProceduralLoop = null
        touchAnimator?.cancel()
        touchAnimator = null
    }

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
