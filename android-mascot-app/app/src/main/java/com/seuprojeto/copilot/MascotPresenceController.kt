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
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import androidx.dynamicanimation.animation.FloatValueHolder
import androidx.dynamicanimation.animation.SpringAnimation
import androidx.dynamicanimation.animation.SpringForce
import io.github.sceneview.math.Rotation
import io.github.sceneview.math.Scale

import kotlin.math.sin
import kotlin.random.Random

enum class PresenceState {
    FREE_ROAMING,     // Movimentos 100% liberados
    DOCKED_SENTINEL   // Estacionado vivo na borda (respira/pisca, mas não anda)
}

class MascotPresenceController(
    private val windowManager: WindowManager,
    private val rootContainer: android.view.View,
    private val params: WindowManager.LayoutParams,
    private val screenWidthProvider: () -> Int,
    private val baseScaleProvider: () -> Float = { 1f }
) {
    var currentState: PresenceState = PresenceState.FREE_ROAMING
        private set

    private var lifePulseAnimator: ValueAnimator? = null
    private var glanceAnimator: ValueAnimator? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var glanceRunnable: Runnable? = null

    // Largura REAL da tela (acompanha a rotacao atual).
    private val screenWidth: Int get() = screenWidthProvider()

    private fun poseScale(factor: Float): Scale {
        val s = baseScaleProvider() * factor
        return Scale(s, s, s)
    }

    // Alterna entre Parado Vivo (DOCKED) e Movimento Livre (FREE) com 1 toque
    fun togglePresenceState(mascotNode: MascotPose?, onStateChanged: (PresenceState) -> Unit) {
        if (currentState == PresenceState.FREE_ROAMING) {
            enterDockedSentinelMode(mascotNode)
        } else {
            enterFreeRoamingMode(mascotNode)
        }
        onStateChanged(currentState)
    }

    // 1. Entra em Modo Estacionado Vivo (borda, compacto, mas vivo)
    fun enterDockedSentinelMode(mascotNode: MascotPose?) {
        currentState = PresenceState.DOCKED_SENTINEL

        val isLeftCloser = (params.x + params.width / 2) < (screenWidth / 2)
        val targetEdgeX = if (isLeftCloser) -30f else (screenWidth - params.width + 30).toFloat()

        SpringAnimation(FloatValueHolder(params.x.toFloat())).apply {
            spring = SpringForce(targetEdgeX).apply {
                stiffness = SpringForce.STIFFNESS_LOW
                dampingRatio = SpringForce.DAMPING_RATIO_NO_BOUNCY
            }
            addUpdateListener { _, value, _ ->
                params.x = value.toInt()
                windowManager.updateViewLayout(rootContainer, params)
            }
            start()
        }

        rootContainer.animate().alpha(0.78f).setDuration(300L).start()
        mascotNode?.scale = poseScale(0.85f)
        val watchAngle = if (isLeftCloser) 22f else -22f
        mascotNode?.rotation = Rotation(0f, watchAngle, 0f)

        startOrganicIdleLife(mascotNode)
    }

    // 2. Libera todos os movimentos novamente ao tocar nele
    fun enterFreeRoamingMode(mascotNode: MascotPose?) {
        currentState = PresenceState.FREE_ROAMING

        rootContainer.animate().alpha(1.0f).setDuration(250L).start()
        mascotNode?.scale = poseScale(1.0f)
        mascotNode?.rotation = Rotation(0f, 0f, 0f)

        val pullInsideX = when {
            params.x < 0 -> 40f
            params.x > screenWidth - params.width -> (screenWidth - params.width - 40).toFloat()
            else -> params.x.toFloat()
        }
        SpringAnimation(FloatValueHolder(params.x.toFloat())).apply {
            spring = SpringForce(pullInsideX).apply {
                stiffness = SpringForce.STIFFNESS_MEDIUM
                dampingRatio = SpringForce.DAMPING_RATIO_MEDIUM_BOUNCY
            }
            addUpdateListener { _, value, _ ->
                params.x = value.toInt()
                windowManager.updateViewLayout(rootContainer, params)
            }
            start()
        }

        startOrganicIdleLife(mascotNode)
    }

    // 3. Pulso de vida orgânico (nunca parece morto, mesmo estacionado)
    fun startOrganicIdleLife(mascotNode: MascotPose?) {
        stopOrganicIdleLife()
        if (mascotNode == null) return

        // Respiração sutil (expansão torácica)
        lifePulseAnimator = ValueAnimator.ofFloat(0f, (2 * Math.PI).toFloat()).apply {
            duration = 3200L
            repeatCount = ValueAnimator.INFINITE
            interpolator = DecelerateInterpolator()
            addUpdateListener { anim ->
                val phase = anim.animatedValue as Float
                val breathOffset = 1f + sin(phase) * 0.015f
                val k = if (currentState == PresenceState.DOCKED_SENTINEL) 0.85f else 1.0f
                val s = baseScaleProvider() * k
                mascotNode.scale = Scale(s, s * breathOffset, s)
            }
            start()
        }

        // Micro-olhadas curiosas em intervalos humanos (3s a 6s)
        glanceRunnable = object : Runnable {
            override fun run() {
                triggerNaturalGlance(mascotNode)
                val next = Random.nextLong(3000L, 6000L)
                mainHandler.postDelayed(this, next)
            }
        }
        mainHandler.postDelayed(glanceRunnable!!, 2500L)
    }

    private fun triggerNaturalGlance(mascotNode: MascotPose) {
        // Micro-oscilação do corpo como se olhasse a tela
        glanceAnimator?.cancel()
        val baseRotation = if (currentState == PresenceState.DOCKED_SENTINEL) {
            if (params.x + params.width / 2 < screenWidth / 2) 22f else -22f
        } else 0f

        val glanceY = Random.nextFloat() * 10f - 5f
        val glanceX = Random.nextFloat() * 6f - 3f

        glanceAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 700L
            interpolator = DecelerateInterpolator()
            addUpdateListener { anim ->
                val p = anim.animatedValue as Float
                val ease = sin(p * Math.PI.toFloat())
                mascotNode.rotation = Rotation(
                    0f + glanceX * ease,
                    baseRotation + glanceY * ease,
                    0f
                )
            }
            start()
        }
    }

    fun stopOrganicIdleLife() {
        lifePulseAnimator?.cancel()
        glanceAnimator?.cancel()
        glanceRunnable?.let { mainHandler.removeCallbacks(it) }
    }
}
