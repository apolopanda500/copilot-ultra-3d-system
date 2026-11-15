/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * ============================================================================
 * MOTOR DE PARTÍCULAS — efeitos visuais ao vivo (explosões, estrelas, corações,
 * chamas, confete) renderizados em Canvas sobre o mascote.
 * ============================================================================
 */
package com.seuprojeto.copilot

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class MascotParticleView(context: Context) : View(context) {

    data class Particle(
        var x: Float, var y: Float,
        var vx: Float, var vy: Float,
        var life: Float, var maxLife: Float,
        val color: Int, val size: Float,
        val tipo: Tipo
    )

    enum class Tipo { ESTRELA, CORACAO, FOGO, CONFETE, FUMACA, BRILHO }

    private val particles = mutableListOf<Particle>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private var running = false

    private val tick = object : Runnable {
        override fun run() {
            if (!running) return
            update()
            invalidate()
            handler.postDelayed(this, 16L)
        }
    }

    fun iniciar() {
        if (running) return
        running = true
        handler.post(tick)
    }

    fun parar() {
        running = false
        handler.removeCallbacks(tick)
    }

    fun emitir(cx: Float, cy: Float, tipo: Tipo, quantidade: Int = 20) {
        repeat(quantidade) {
            val ang = Random.nextFloat() * Math.PI.toFloat() * 2f
            val vel = 2f + Random.nextFloat() * 6f
            val cor = when (tipo) {
                Tipo.ESTRELA -> Color.parseColor("#FCD34D")
                Tipo.CORACAO -> Color.parseColor("#EC4899")
                Tipo.FOGO -> Color.parseColor("#EF4444")
                Tipo.CONFETE -> listOf("#38BDF8", "#22C55E", "#F59E0B", "#EC4899").random().let { Color.parseColor(it) }
                Tipo.FUMACA -> Color.parseColor("#94A3B8")
                Tipo.BRILHO -> Color.parseColor("#FFFFFF")
            }
            particles.add(Particle(
                x = cx, y = cy,
                vx = cos(ang) * vel, vy = sin(ang) * vel - 2f,
                life = 1f, maxLife = 0.6f + Random.nextFloat() * 0.6f,
                color = cor, size = 2f + Random.nextFloat() * 4f,
                tipo = tipo
            ))
        }
    }

    private fun update() {
        val it = particles.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.x += p.vx
            p.y += p.vy
            p.vy += 0.15f
            p.life -= 1f / (p.maxLife * 60f)
            if (p.life <= 0f) it.remove()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (p in particles) {
            paint.color = p.color
            paint.alpha = (p.life * 255).toInt().coerceIn(0, 255)
            when (p.tipo) {
                Tipo.ESTRELA -> {
                    canvas.save()
                    canvas.translate(p.x, p.y)
                    canvas.rotate(p.life * 360f)
                    val s = p.size
                    canvas.drawRect(-s, -s / 4, s, s / 4, paint)
                    canvas.drawRect(-s / 4, -s, s / 4, s, paint)
                    canvas.restore()
                }
                Tipo.CORACAO -> {
                    canvas.drawCircle(p.x, p.y, p.size, paint)
                }
                else -> {
                    canvas.drawCircle(p.x, p.y, p.size, paint)
                }
            }
        }
    }

    fun explodir(cx: Float, cy: Float, tipo: Tipo = Tipo.CONFETE) = emitir(cx, cy, tipo, 30)
    fun estrelas(cx: Float, cy: Float) = emitir(cx, cy, Tipo.ESTRELA, 15)
    fun fogo(cx: Float, cy: Float) = emitir(cx, cy, Tipo.FOGO, 25)
    fun coracoes(cx: Float, cy: Float) = emitir(cx, cy, Tipo.CORACAO, 12)
}