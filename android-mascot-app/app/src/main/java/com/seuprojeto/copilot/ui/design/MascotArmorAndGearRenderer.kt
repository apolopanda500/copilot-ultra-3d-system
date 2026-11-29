package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.*
import kotlin.math.sin

enum class ConjuntoRoupaMascote(val id: String, val nome: String, val corPrincipal: String, val corEnergia: String) {
    PADRAO_TACTICAL("TACTICAL", "Traje Tático Base", "#1E293B", "#00E5FF"),
    ARMADURA_CYBER("CYBER_ARMOR", "Armadura Cyber Titan", "#0F172A", "#38BDF8"),
    MANTO_ARCANO("ARCANO_CLOAK", "Manto Quântico", "#1E1B4B", "#D500F9"),
    EXOSKELETON_GOLD("EXO_GOLD", "Exoesqueleto Solar", "#27201C", "#FFD600"),
    STEALTH_NINJA("STEALTH", "Traje Sombra Neon", "#090D16", "#00E676"),
    MECHA_COMMANDER("MECHA_CMD", "Comandante Mecha", "#1F2937", "#FF5252")
}

enum class AcessorioCabecaMascote(val id: String, val nome: String) {
    NENHUM("NONE", "Sem Visor"),
    VISOR_HOLO("VISOR", "Visor Holográfico"),
    COROA_ENERGIA("COROA", "Coroa de Energia"),
    ANTENAS_MECHA("ANTENAS", "Antenas Táticas")
}

enum class CostasAsasMascote(val id: String, val nome: String) {
    NENHUM("NONE", "Costas Limpas"),
    ASAS_CYBER("ASAS", "Asas de Energia 3D"),
    PROPULSOR_JET("JETPACK", "Propulsor Orbital"),
    CAPA_REAL("CAPA", "Capa Dinâmica")
}

object MascotArmorAndGearRenderer {

    private val paintArmadura = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val paintBordaMetal = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.4f
    }
    private val paintBrilhoEnergia = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }

    fun desenharCamadaTraseira(
        context: Context,
        canvas: Canvas,
        cx: Float,
        cy: Float,
        raioCorpo: Float,
        tempoSeg: Float
    ) {
        val sp = context.getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE)
        val costasId = sp.getString("gear_costas_id", "ASAS") ?: "ASAS"
        val roupa = obterRoupaAtiva(context)
        val corEnergia = Color.parseColor(roupa.corEnergia)
        val pulsar = 1f + sin(tempoSeg * 3.5f) * 0.06f

        when (costasId) {
            "ASAS" -> {
                paintArmadura.color = Color.argb(95, Color.red(corEnergia), Color.green(corEnergia), Color.blue(corEnergia))
                paintBordaMetal.color = corEnergia
                for (lado in listOf(-1f, 1f)) {
                    val asaSup = Path().apply {
                        moveTo(cx + lado * raioCorpo * 0.4f, cy - raioCorpo * 0.1f)
                        lineTo(cx + lado * raioCorpo * 1.65f * pulsar, cy - raioCorpo * 0.75f)
                        lineTo(cx + lado * raioCorpo * 1.45f, cy + raioCorpo * 0.05f)
                        close()
                    }
                    val asaInf = Path().apply {
                        moveTo(cx + lado * raioCorpo * 0.45f, cy + raioCorpo * 0.05f)
                        lineTo(cx + lado * raioCorpo * 1.35f * pulsar, cy + raioCorpo * 0.45f)
                        lineTo(cx + lado * raioCorpo * 0.85f, cy + raioCorpo * 0.55f)
                        close()
                    }
                    canvas.drawPath(asaSup, paintArmadura)
                    canvas.drawPath(asaSup, paintBordaMetal)
                    canvas.drawPath(asaInf, paintArmadura)
                    canvas.drawPath(asaInf, paintBordaMetal)
                }
            }
            "JETPACK" -> {
                paintArmadura.color = Color.parseColor("#1E293B")
                paintBordaMetal.color = corEnergia
                for (lado in listOf(-1f, 1f)) {
                    val tx = cx + lado * raioCorpo * 0.95f
                    val rectTurbina = RectF(tx - 12f, cy - raioCorpo * 0.25f, tx + 12f, cy + raioCorpo * 0.35f)
                    canvas.drawRoundRect(rectTurbina, 6f, 6f, paintArmadura)
                    canvas.drawRoundRect(rectTurbina, 6f, 6f, paintBordaMetal)
                    paintBrilhoEnergia.color = corEnergia
                    val chamaLen = (16f + sin(tempoSeg * 14f) * 6f)
                    canvas.drawLine(tx, rectTurbina.bottom, tx, rectTurbina.bottom + chamaLen, paintBrilhoEnergia)
                }
            }
            "CAPA" -> {
                val onda = sin(tempoSeg * 3f) * 8f
                paintArmadura.color = Color.parseColor(roupa.corPrincipal)
                paintBordaMetal.color = corEnergia
                val capa = Path().apply {
                    moveTo(cx - raioCorpo * 0.7f, cy - raioCorpo * 0.1f)
                    lineTo(cx + raioCorpo * 0.7f, cy - raioCorpo * 0.1f)
                    lineTo(cx + raioCorpo * 1.05f + onda, cy + raioCorpo * 1.15f)
                    lineTo(cx - raioCorpo * 1.05f + onda, cy + raioCorpo * 1.15f)
                    close()
                }
                canvas.drawPath(capa, paintArmadura)
                canvas.drawPath(capa, paintBordaMetal)
            }
        }
    }

    fun desenharCamadaFrontalEquipamentos(
        context: Context,
        canvas: Canvas,
        cx: Float,
        cyCorpo: Float,
        cyCabeca: Float,
        raioCorpo: Float
    ) {
        val sp = context.getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE)
        val cabecaId = sp.getString("gear_cabeca_id", "VISOR") ?: "VISOR"
        val roupa = obterRoupaAtiva(context)
        val corMetal = Color.parseColor(roupa.corPrincipal)
        val corEnergia = Color.parseColor(roupa.corEnergia)

        paintArmadura.color = corMetal
        paintBordaMetal.color = corEnergia

        val peitoral = Path().apply {
            moveTo(cx - raioCorpo * 0.68f, cyCorpo - raioCorpo * 0.28f)
            lineTo(cx + raioCorpo * 0.68f, cyCorpo - raioCorpo * 0.28f)
            lineTo(cx + raioCorpo * 0.52f, cyCorpo + raioCorpo * 0.42f)
            lineTo(cx, cyCorpo + raioCorpo * 0.56f)
            lineTo(cx - raioCorpo * 0.52f, cyCorpo + raioCorpo * 0.42f)
            close()
        }
        canvas.drawPath(peitoral, paintArmadura)
        canvas.drawPath(peitoral, paintBordaMetal)
        paintArmadura.color = corEnergia
        canvas.drawCircle(cx, cyCorpo + raioCorpo * 0.08f, raioCorpo * 0.16f, paintArmadura)

        for (lado in listOf(-1f, 1f)) {
            val ox = cx + lado * raioCorpo * 0.78f
            val oy = cyCorpo - raioCorpo * 0.22f
            paintArmadura.color = corMetal
            val ombreira = RectF(ox - raioCorpo * 0.26f, oy - raioCorpo * 0.18f, ox + raioCorpo * 0.26f, oy + raioCorpo * 0.22f)
            canvas.drawRoundRect(ombreira, 10f, 10f, paintArmadura)
            canvas.drawRoundRect(ombreira, 10f, 10f, paintBordaMetal)
        }

        when (cabecaId) {
            "VISOR" -> {
                paintArmadura.color = Color.argb(110, Color.red(corEnergia), Color.green(corEnergia), Color.blue(corEnergia))
                val visorRect = RectF(cx - raioCorpo * 0.62f, cyCabeca - raioCorpo * 0.14f, cx + raioCorpo * 0.62f, cyCabeca + raioCorpo * 0.12f)
                canvas.drawRoundRect(visorRect, 10f, 10f, paintArmadura)
                canvas.drawRoundRect(visorRect, 10f, 10f, paintBordaMetal)
            }
            "COROA" -> {
                paintArmadura.color = corEnergia
                val coroa = Path().apply {
                    moveTo(cx - raioCorpo * 0.42f, cyCabeca - raioCorpo * 0.65f)
                    lineTo(cx - raioCorpo * 0.22f, cyCabeca - raioCorpo * 0.92f)
                    lineTo(cx, cyCabeca - raioCorpo * 0.75f)
                    lineTo(cx + raioCorpo * 0.22f, cyCabeca - raioCorpo * 0.92f)
                    lineTo(cx + raioCorpo * 0.42f, cyCabeca - raioCorpo * 0.65f)
                    close()
                }
                canvas.drawPath(coroa, paintArmadura)
            }
            "ANTENAS" -> {
                paintBrilhoEnergia.color = corEnergia
                for (lado in listOf(-1f, 1f)) {
                    val bx = cx + lado * raioCorpo * 0.55f
                    canvas.drawLine(bx, cyCabeca - raioCorpo * 0.35f, bx + lado * 12f, cyCabeca - raioCorpo * 0.88f, paintBrilhoEnergia)
                    canvas.drawCircle(bx + lado * 12f, cyCabeca - raioCorpo * 0.88f, 4.5f, paintArmadura)
                }
            }
        }
    }

    fun desenharEquipamentosNasMaosECorpo(context: Context, canvas: Canvas, cx: Float, cyCorpo: Float, raioCorpo: Float, tempoSeg: Float) {
        val sp = context.getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE)
        val maoDireitaId = sp.getString("gear_mao_dir_id", "ESPADA_PLASMA") ?: "ESPADA_PLASMA"
        val maoEsquerdaId = sp.getString("gear_mao_esq_id", "ESCUDO_HOLO") ?: "ESCUDO_HOLO"
        val corEnergia = Color.parseColor(obterRoupaAtiva(context).corEnergia)
        val maoEsqX = cx - raioCorpo * 0.82f; val maoEsqY = cyCorpo + raioCorpo * 0.14f
        val maoDirX = cx + raioCorpo * 0.82f; val maoDirY = cyCorpo + raioCorpo * 0.14f
        val paintNeon = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = corEnergia; style = Paint.Style.STROKE; strokeWidth = 3.2f; strokeCap = Paint.Cap.ROUND }
        val paintPreench = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(120, Color.red(corEnergia), Color.green(corEnergia), Color.blue(corEnergia)); style = Paint.Style.FILL }
        when (maoDireitaId) {
            "ESPADA_PLASMA" -> { canvas.drawLine(maoDirX - 4f, maoDirY + 8f, maoDirX + 6f, maoDirY - 6f, paintNeon); paintNeon.strokeWidth = 4.2f; canvas.drawLine(maoDirX + 6f, maoDirY - 6f, maoDirX + raioCorpo * 0.65f, maoDirY - raioCorpo * 0.95f, paintNeon); paintNeon.strokeWidth = 3.2f }
            "CETRO_IA" -> { canvas.drawLine(maoDirX, maoDirY + raioCorpo * 0.35f, maoDirX + 4f, maoDirY - raioCorpo * 0.75f, paintNeon); canvas.drawCircle(maoDirX + 4f, maoDirY - raioCorpo * 0.82f, 7f, paintPreench); canvas.drawCircle(maoDirX + 4f, maoDirY - raioCorpo * 0.82f, 7f, paintNeon) }
        }
        when (maoEsquerdaId) {
            "ESCUDO_HOLO" -> { val rEscudo = raioCorpo * 0.42f; val escudo = Path(); for (i in 0 until 6) { val ang = Math.toRadians(i * 60.0); val sx = maoEsqX + (kotlin.math.cos(ang) * rEscudo).toFloat(); val sy = maoEsqY + (kotlin.math.sin(ang) * rEscudo * 1.15f).toFloat(); if (i == 0) escudo.moveTo(sx, sy) else escudo.lineTo(sx, sy) }; escudo.close(); canvas.drawPath(escudo, paintPreench); canvas.drawPath(escudo, paintNeon) }
            "ORBE_DADOS" -> { val pulso = 1f + kotlin.math.sin(tempoSeg * 5f) * 0.12f; canvas.drawCircle(maoEsqX, maoEsqY - 6f, 9f * pulso, paintPreench); canvas.drawCircle(maoEsqX, maoEsqY - 6f, 9f * pulso, paintNeon) }
        }
    }

    fun obterRoupaAtiva(context: Context): ConjuntoRoupaMascote {
        val sp = context.getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE)
        val id = sp.getString("gear_roupa_id", "CYBER_ARMOR") ?: "CYBER_ARMOR"
        return ConjuntoRoupaMascote.values().firstOrNull { it.id == id } ?: ConjuntoRoupaMascote.ARMADURA_CYBER
    }
}
