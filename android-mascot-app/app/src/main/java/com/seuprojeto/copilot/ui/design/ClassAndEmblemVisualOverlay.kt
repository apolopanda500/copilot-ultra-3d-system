package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.seuprojeto.copilot.CopilotSettings
import com.seuprojeto.copilot.MascotClass
import com.seuprojeto.copilot.MascotWardrobe
import kotlin.math.cos
import kotlin.math.sin

/**
 * ClassAndEmblemVisualOverlay
 *
 * Desenha, por CIMA do corpo (clasico ou novo), a Classe (anel/cor + particulas) e o
 * Emblema no peito (medalhao). Sincroniza com `CopilotSettings.classe`.
 * NAO esconde atividade; NAO remove guarda; so overlay visual.
 */
object ClassAndEmblemVisualOverlay {

    private val paintRing = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 4f }
    private val paintMedalhao = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val paintBorda = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2f; color = Color.WHITE }
    private val paintEmblema = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textAlign = Paint.Align.CENTER; typeface = android.graphics.Typeface.DEFAULT_BOLD }
    private val paintPart = Paint(Paint.ANTI_ALIAS_FLAG)

    fun classeAtual(context: Context): MascotClass = MascotWardrobe.byId(CopilotSettings.classe)

    /** Salva classe visual + persiste + (o chamador deve invalidate + atualizarAparenciaAoVivo). */
    fun definirClasseVisual(context: Context, nomeOuIdClasse: String) {
        val id = MascotClass.entries.firstOrNull { it.id.equals(nomeOuIdClasse, true) || it.rotulo.equals(nomeOuIdClasse, true) }?.id ?: nomeOuIdClasse
        try { CopilotSettings.init(context); CopilotSettings.classe = id } catch (_: Exception) {}
    }

    fun definirEmblemaVisual(context: Context, iconeEmblema: String, corHexEmblema: String? = null) {
        // emblema real vem da classe; guarda override opcional
        val prefs = context.getSharedPreferences("copilot_emblem_override", Context.MODE_PRIVATE).edit().putString("icone", iconeEmblema)
        if (!corHexEmblema.isNullOrBlank()) prefs.putString("cor", corHexEmblema)
        prefs.apply()
    }

    fun desenharClasseEEmblemaNoMascote(context: Context, canvas: Canvas, cx: Float, cy: Float, escala: Float, tempoSegundos: Float) {
        val classe = classeAtual(context); val cor = classe.cor
        paintRing.color = cor; paintMedalhao.color = cor
        // anel externo de classe
        canvas.drawCircle(cx, cy, 52f * escala, paintRing)
        // particulas de classe
        paintPart.color = cor
        for (i in 0 until 6) {
            val ang = (tempoSegundos * 1.6f + i * (Math.PI.toFloat() / 3f))
            val px = cx + cos(ang) * 46f * escala; val py = cy + sin(ang) * 46f * escala
            canvas.drawCircle(px, py, 3f * escala, paintPart)
        }
        // medalhao no peito
        val peitoY = cy + 22f * escala; val r = 13f * escala
        canvas.drawCircle(cx, peitoY, r, paintMedalhao); canvas.drawCircle(cx, peitoY, r, paintBorda)
        val emblema = emblemaOverride(context) ?: classe.emblema
        paintEmblema.textSize = 16f * escala
        canvas.drawText(emblema.take(2), cx, peitoY + 5.5f * escala, paintEmblema)
    }

    private fun emblemaOverride(context: Context): String? =
        try { context.getSharedPreferences("copilot_emblem_override", Context.MODE_PRIVATE).getString("icone", null)?.ifBlank { null } } catch (_: Exception) { null }
}
