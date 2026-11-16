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
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class MascotReactionHudView(context: Context) : View(context) {

    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    private val particlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private var pulsePhase = 0f
    private var isListeningOrSpeaking = false
    private val particles = mutableListOf<EnergyParticle>()

    data class EnergyParticle(
        var x: Float,
        var y: Float,
        var vx: Float,
        var vy: Float,
        var alpha: Int,
        var color: Int
    )

    init {
        setLayerType(LAYER_TYPE_HARDWARE, null)
        ValueAnimator.ofFloat(0f, (2 * Math.PI).toFloat()).apply {
            duration = 2400L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                pulsePhase = it.animatedValue as Float
                updateParticles()
                invalidate()
            }
            start()
        }
    }

    fun setVoiceActivity(active: Boolean) {
        isListeningOrSpeaking = active
        if (active) burstParticles(12)
    }

    fun burstParticles(count: Int = 18) {
        val isUltra = CopilotCoreState.currentMode == CopilotMode.ULTRA_SECRET
        val baseColor = if (isUltra) Color.parseColor("#FBBF24") else Color.parseColor("#38BDF8")
        val cx = width / 2f
        val cy = height * 0.82f
        repeat(count) {
            val angle = Random.nextFloat() * 2f * Math.PI.toFloat()
            val speed = Random.nextFloat() * 4.5f + 1.5f
            particles.add(
                EnergyParticle(
                    x = cx,
                    y = cy,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 1.5f,
                    alpha = 255,
                    color = baseColor
                )
            )
        }
    }

    private fun updateParticles() {
        val it = particles.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.x += p.vx
            p.y += p.vy
            p.alpha -= 4 // decaimento 2.5x mais lento -> partículas duram muito mais
            if (p.alpha <= 0) it.remove()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height * 0.82f
        val isUltra = CopilotCoreState.currentMode == CopilotMode.ULTRA_SECRET

        val auraColor = if (isUltra) Color.parseColor("#F59E0B") else Color.parseColor("#38BDF8")
        ringPaint.color = auraColor
        ringPaint.alpha = if (isListeningOrSpeaking) 210 else 95

        val dynamicRadius = (width * 0.28f) +
            (sin(pulsePhase) * (if (isListeningOrSpeaking) 14f else 5f))
        canvas.save()
        canvas.scale(1.0f, 0.35f, cx, cy)
        canvas.drawCircle(cx, cy, dynamicRadius, ringPaint)
        if (isUltra) {
            ringPaint.color = Color.parseColor("#EF4444")
            canvas.drawCircle(cx, cy, dynamicRadius * 1.22f, ringPaint)
        }
        canvas.restore()

        for (p in particles) {
            particlePaint.color = p.color
            particlePaint.alpha = p.alpha.coerceIn(0, 255)
            canvas.drawCircle(p.x, p.y, 5f, particlePaint)
        }
    }
}
