package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.*
import com.seuprojeto.copilot.CopilotSettings
import com.seuprojeto.copilot.MascotRoupas
import kotlin.math.sin

/**
 * Trajes reais desenhados sobre o tronco/ombros/peitoral do mascote.
 * Mapeia os IDs do app (CopilotSettings.roupaId / MascotRoupa) para os 8 looks
 * estruturados, para que o seletor existente mude a VESTIMENTA de verdade.
 */
enum class TrajeMascote(val id: String, val nome: String) {
    PADRAO_NUCLEO("TRAJE_PADRAO", "Nucleo Base"),
    TERNO_TRADER("TRAJE_TRADER", "Terno Executivo de Mercado"),
    ARMADURA_MECHA("TRAJE_MECHA", "Armadura Titanio MK-IV"),
    MANTO_ARCANO("TRAJE_ARCANO", "Manto Runico Celestial"),
    KIMONO_CYBER("TRAJE_NINJA", "Traje Tatico Shinobi"),
    TRAJE_ESPACIAL("TRAJE_ASTRO", "Traje Orbital Espacial"),
    JAQUETA_NEON("TRAJE_CYBER", "Jaqueta Cyberpunk 2099"),
    ARMADURA_SOBERANA("TRAJE_OMEGA", "Regalia Imperial Omega")
}

object OutfitAndArmorRenderer {

    @Volatile
    private var trajeCache: TrajeMascote? = null

    private val paintTecido = Paint(Paint.ANTI_ALIAS_FLAG)
    private val paintDetalhe = Paint(Paint.ANTI_ALIAS_FLAG)
    private val paintBorda = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    /** Mapeia o id de roupa salvo no app para o look renderizado. */
    private fun mapear(roupaId: String): TrajeMascote = when (roupaId.trim().lowercase()) {
        "", "aventureiro", "piloto" -> if (roupaId == "piloto") TrajeMascote.TRAJE_ESPACIAL else TrajeMascote.JAQUETA_NEON
        "cozinheiro" -> TrajeMascote.PADRAO_NUCLEO
        "cavaleiro", "super_heroi" -> TrajeMascote.ARMADURA_MECHA
        "bruxo", "senhor_tempo", "reina_elfica" -> TrajeMascote.MANTO_ARCANO
        "pirata" -> TrajeMascote.JAQUETA_NEON
        "ice_queen" -> TrajeMascote.TRAJE_ESPACIAL
        "imperador", "deus_cosmico" -> TrajeMascote.ARMADURA_SOBERANA
        else -> TrajeMascote.values().firstOrNull { it.id.equals(roupaId, ignoreCase = true) }
            ?: TrajeMascote.PADRAO_NUCLEO
    }

    /** Traje ativo (cache em memoria + leitura das preferencias). */
    fun obterTrajeAtivo(context: Context): TrajeMascote {
        trajeCache?.let { return it }
        CopilotSettings.init(context)
        val encontrado = mapear(CopilotSettings.roupaId)
        trajeCache = encontrado
        return encontrado
    }

    /** Invalida o cache (chamado pelos seletores de traje). */
    fun invalidarCache() {
        trajeCache = null
    }

    /** Equipa um traje do sistema instantaneamente (0ms, sem piscar a tela). */
    fun equiparTrajeInstantaneo(context: Context, traje: TrajeMascote) {
        trajeCache = traje
        CopilotSettings.init(context)
        CopilotSettings.roupaId = traje.id
    }

    /** Desenha a roupa/traje real sobre o tronco e ombros. */
    fun desenharTrajeSobreCorpo(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        raio: Float,
        traje: TrajeMascote,
        corPaletaPrimaria: Int,
        corPaletaSecundaria: Int,
        faseRespiracao: Float
    ) {
        if (traje == TrajeMascote.PADRAO_NUCLEO) return

        canvas.save()
        canvas.translate(cx, cy)

        val resp = sin(faseRespiracao * 2.5f) * 2.5f
        val topTronco = raio * 0.25f + resp
        val baseTronco = raio * 0.88f + resp
        val largOmbro = raio * 0.62f

        when (traje) {
            TrajeMascote.TERNO_TRADER -> {
                paintTecido.color = Color.parseColor("#0F172A")
                canvas.drawRoundRect(RectF(-largOmbro, topTronco, largOmbro, baseTronco), 18f, 18f, paintTecido)
                paintDetalhe.color = Color.WHITE
                val camisa = Path().apply {
                    moveTo(-raio * 0.22f, topTronco)
                    lineTo(raio * 0.22f, topTronco)
                    lineTo(0f, topTronco + raio * 0.42f)
                    close()
                }
                canvas.drawPath(camisa, paintDetalhe)
                paintDetalhe.color = Color.parseColor("#FFD600")
                val gravata = Path().apply {
                    moveTo(-5f, topTronco + 4f)
                    lineTo(5f, topTronco + 4f)
                    lineTo(8f, baseTronco - 10f)
                    lineTo(0f, baseTronco - 3f)
                    lineTo(-8f, baseTronco - 10f)
                    close()
                }
                canvas.drawPath(gravata, paintDetalhe)
            }

            TrajeMascote.ARMADURA_MECHA -> {
                paintTecido.color = Color.parseColor("#334155")
                val peitoral = Path().apply {
                    moveTo(-largOmbro * 1.15f, topTronco - 4f)
                    lineTo(largOmbro * 1.15f, topTronco - 4f)
                    lineTo(largOmbro * 0.82f, baseTronco)
                    lineTo(-largOmbro * 0.82f, baseTronco)
                    close()
                }
                canvas.drawPath(peitoral, paintTecido)
                paintDetalhe.color = corPaletaPrimaria
                canvas.drawRoundRect(RectF(-largOmbro * 1.25f, topTronco - 10f, -largOmbro * 0.65f, topTronco + 18f), 10f, 10f, paintDetalhe)
                canvas.drawRoundRect(RectF(largOmbro * 0.65f, topTronco - 10f, largOmbro * 1.25f, topTronco + 18f), 10f, 10f, paintDetalhe)
                paintDetalhe.color = Color.WHITE
                canvas.drawCircle(0f, (topTronco + baseTronco) / 2f, 10f, paintDetalhe)
            }

            TrajeMascote.MANTO_ARCANO -> {
                paintTecido.color = corPaletaSecundaria
                val tunica = Path().apply {
                    moveTo(-largOmbro * 0.95f, topTronco)
                    lineTo(largOmbro * 0.95f, topTronco)
                    lineTo(largOmbro * 1.25f, baseTronco + 8f)
                    lineTo(-largOmbro * 1.25f, baseTronco + 8f)
                    close()
                }
                canvas.drawPath(tunica, paintTecido)
                paintBorda.color = Color.parseColor("#FFD600")
                paintBorda.strokeWidth = 3.5f
                canvas.drawLine(0f, topTronco, 0f, baseTronco + 8f, paintBorda)
            }

            TrajeMascote.KIMONO_CYBER -> {
                paintTecido.color = Color.parseColor("#111827")
                canvas.drawRoundRect(RectF(-largOmbro, topTronco, largOmbro, baseTronco), 14f, 14f, paintTecido)
                paintBorda.color = corPaletaPrimaria
                paintBorda.strokeWidth = 4f
                canvas.drawLine(-largOmbro * 0.5f, topTronco, largOmbro * 0.35f, baseTronco - 12f, paintBorda)
                canvas.drawLine(largOmbro * 0.5f, topTronco, -largOmbro * 0.35f, baseTronco - 12f, paintBorda)
                paintDetalhe.color = corPaletaPrimaria
                canvas.drawRect(-largOmbro, baseTronco - 16f, largOmbro, baseTronco - 6f, paintDetalhe)
            }

            TrajeMascote.TRAJE_ESPACIAL -> {
                paintTecido.color = Color.parseColor("#F1F5F9")
                canvas.drawRoundRect(RectF(-largOmbro * 1.05f, topTronco, largOmbro * 1.05f, baseTronco), 22f, 22f, paintTecido)
                paintDetalhe.color = Color.parseColor("#1E293B")
                canvas.drawRoundRect(RectF(-raio * 0.28f, topTronco + 10f, raio * 0.28f, baseTronco - 12f), 8f, 8f, paintDetalhe)
                paintDetalhe.color = Color.parseColor("#FF1744")
                canvas.drawCircle(-10f, topTronco + 22f, 4f, paintDetalhe)
                paintDetalhe.color = Color.parseColor("#00E676")
                canvas.drawCircle(10f, topTronco + 22f, 4f, paintDetalhe)
            }

            TrajeMascote.JAQUETA_NEON -> {
                paintTecido.color = Color.parseColor("#18181B")
                canvas.drawRoundRect(RectF(-largOmbro * 1.08f, topTronco - 4f, largOmbro * 1.08f, baseTronco), 16f, 16f, paintTecido)
                paintBorda.color = corPaletaPrimaria
                paintBorda.strokeWidth = 5f
                canvas.drawLine(-largOmbro * 0.8f, topTronco - 4f, largOmbro * 0.8f, topTronco - 4f, paintBorda)
                canvas.drawLine(-raio * 0.22f, topTronco, -raio * 0.22f, baseTronco, paintBorda)
                canvas.drawLine(raio * 0.22f, topTronco, raio * 0.22f, baseTronco, paintBorda)
            }

            TrajeMascote.ARMADURA_SOBERANA -> {
                paintTecido.color = Color.parseColor("#090D16")
                canvas.drawRoundRect(RectF(-largOmbro * 1.15f, topTronco - 4f, largOmbro * 1.15f, baseTronco), 20f, 20f, paintTecido)
                paintBorda.color = Color.parseColor("#FFD600")
                paintBorda.strokeWidth = 4.5f
                canvas.drawRoundRect(RectF(-largOmbro * 1.15f, topTronco - 4f, largOmbro * 1.15f, baseTronco), 20f, 20f, paintBorda)
                paintDetalhe.color = Color.parseColor("#FFD600")
                val midY = (topTronco + baseTronco) / 2f
                val brasao = Path().apply {
                    moveTo(0f, midY - 14f)
                    lineTo(14f, midY)
                    lineTo(0f, midY + 14f)
                    lineTo(-14f, midY)
                    close()
                }
                canvas.drawPath(brasao, paintDetalhe)
            }

            else -> {}
        }

        // Acabamento universal aplicado a todos os trajes: bainha, cinto e emblema.
        paintBorda.color = corPaletaPrimaria
        paintBorda.strokeWidth = 2.5f
        paintBorda.style = Paint.Style.STROKE
        canvas.drawLine(-largOmbro * 0.92f, baseTronco - 3f, largOmbro * 0.92f, baseTronco - 3f, paintBorda)
        paintBorda.style = Paint.Style.FILL
        paintDetalhe.color = Color.WHITE
        canvas.drawCircle(0f, topTronco + raio * 0.16f, raio * 0.045f, paintDetalhe)

        canvas.restore()
    }
}
