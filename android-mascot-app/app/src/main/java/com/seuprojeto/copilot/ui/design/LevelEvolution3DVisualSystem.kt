package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.seuprojeto.copilot.domain.rpg.MasterProgressionSystem
import kotlin.math.cos
import kotlin.math.sin

data class EstagioVisualNivel(
    val estagio: Int,
    val nomeEstilo: String,
    val corPrimariaHex: String,
    val corSecundariaHex: String,
    val qtdAneisOrbitais: Int,
    val temAuraHexagonal: Boolean,
    val temHaloSuperior: Boolean,
    val temParticulasAscendentes: Boolean
)

object LevelEvolution3DVisualSystem {

    fun obterEstagioPorNivel(nivelReal: Int): EstagioVisualNivel = when {
        nivelReal >= 12 -> EstagioVisualNivel(5, "Soberano Omega 10/10", "#00E5FF", "#FFD600", 3, true, true, true)
        nivelReal >= 8 -> EstagioVisualNivel(4, "Comandante Astral", "#38BDF8", "#D500F9", 2, true, true, false)
        nivelReal >= 5 -> EstagioVisualNivel(3, "Cavaleiro Quantico", "#00E5FF", "#00E676", 2, true, false, false)
        nivelReal >= 3 -> EstagioVisualNivel(2, "Guardiao Cibernetico", "#00E5FF", "#2962FF", 1, false, false, false)
        else -> EstagioVisualNivel(1, "Nucleo Tatico Base", "#00B8D4", "#1E3A5F", 0, false, false, false)
    }

    fun desenharEfeitosNivelTraseiros(context: Context, canvas: Canvas, cx: Float, cy: Float, raioBase: Float, tempoSeg: Float) {
        val est = obterEstagioPorNivel(MasterProgressionSystem.obterNivel(context))
        val cor1 = Color.parseColor(est.corPrimariaHex); val cor2 = Color.parseColor(est.corSecundariaHex)
        if (est.temAuraHexagonal) {
            val pulso = 1f + sin(tempoSeg * 2.8f) * 0.05f; val rHex = raioBase * 1.48f * pulso; val hex = Path()
            for (i in 0 until 6) { val ang = Math.toRadians(i * 60.0 + tempoSeg * 18.0); val hx = cx + cos(ang).toFloat() * rHex; val hy = cy + sin(ang).toFloat() * rHex; if (i == 0) hex.moveTo(hx, hy) else hex.lineTo(hx, hy) }
            hex.close()
            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; shader = RadialGradient(cx, cy, rHex.coerceAtLeast(1f), intArrayOf(Color.argb(48, Color.red(cor1), Color.green(cor1), Color.blue(cor1)), Color.TRANSPARENT), floatArrayOf(0.2f, 1f), Shader.TileMode.CLAMP) }
            val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1.6f; color = Color.argb(95, Color.red(cor1), Color.green(cor1), Color.blue(cor1)) }
            canvas.drawPath(hex, fill); canvas.drawPath(hex, stroke)
        }
        for (i in 0 until est.qtdAneisOrbitais) {
            val save = canvas.save(); canvas.rotate(if (i == 0) -22f else if (i == 1) 24f else 0f, cx, cy)
            Engine3DLightingAndDepth.desenharAnelOrbital3D(canvas, cx, cy + i * 4f, raioBase * (1.35f + i * 0.14f), raioBase * (0.34f + i * 0.05f), tempoSeg + i * 1.4f, if (i % 2 == 0) cor1 else cor2, true); canvas.restoreToCount(save)
        }
    }

    fun desenharEfeitosNivelFrontais(context: Context, canvas: Canvas, cx: Float, cyCorpo: Float, cyCabeca: Float, raioBase: Float, tempoSeg: Float) {
        val est = obterEstagioPorNivel(MasterProgressionSystem.obterNivel(context)); val cor1 = Color.parseColor(est.corPrimariaHex); val cor2 = Color.parseColor(est.corSecundariaHex)
        for (i in 0 until est.qtdAneisOrbitais) {
            val save = canvas.save(); canvas.rotate(if (i == 0) -22f else if (i == 1) 24f else 0f, cx, cyCorpo)
            Engine3DLightingAndDepth.desenharAnelOrbital3D(canvas, cx, cyCorpo + i * 4f, raioBase * (1.35f + i * 0.14f), raioBase * (0.34f + i * 0.05f), tempoSeg + i * 1.4f, if (i % 2 == 0) cor1 else cor2, false); canvas.restoreToCount(save)
        }
        if (est.temHaloSuperior) {
            val flutuarY = cyCabeca - raioBase * 0.92f + sin(tempoSeg * 4f) * 3f; val halo = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2.8f; color = cor2; setShadowLayer(10f, 0f, 0f, cor2) }; canvas.drawOval(RectF(cx - raioBase * 0.42f, flutuarY - 6f, cx + raioBase * 0.42f, flutuarY + 6f), halo)
        }
        if (est.temParticulasAscendentes) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cor2 }
            for (i in 0 until 6) { val ciclo = (tempoSeg * 0.9f + i * 0.17f) % 1f; val px = cx + sin(i * 2.1f + ciclo * 4f) * raioBase * 0.95f; val py = cyCorpo + raioBase * 0.6f - ciclo * raioBase * 1.8f; p.alpha = ((1f - ciclo) * 210).toInt().coerceIn(0, 255); canvas.drawCircle(px, py, 3.2f * (1f - ciclo * 0.4f), p) }
        }
    }
}
