/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (RPG Character & Wardrobe Engine)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */
package com.seuprojeto.copilot

import android.content.Context

enum class MascotGender(val label: String) {
    MASCULINE("Masculino"),
    FEMININE("Feminino")
}

enum class RpgMascotSkin(
    val fileName: String,
    val title: String,
    val gender: MascotGender,
    val isUltraTier: Boolean,
    val scale: Float,
    val powerEmoji: String
) {
    // --- MASCULINO: MODO NORMAL ---
    M_CASUAL("mascote_m_normal_casual.glb", "Aprendiz Urbano", MascotGender.MASCULINE, false, 1.22f, "\uD83D\uDE0E"),
    M_ESTUDO("mascote_m_normal_estudo.glb", "Estrategista", MascotGender.MASCULINE, false, 1.22f, "\uD83D\uDCD8"),

    // --- MASCULINO: MODO ULTRA (ARMADURAS PESADAS) ---
    M_TITAN("mascote_m_ultra_titanio.glb", "Cavaleiro Titânio", MascotGender.MASCULINE, true, 1.38f, "\uD83D\uDEE1\uFE0F"),
    M_SOVEREIGN("mascote_m_ultra_soberano.glb", "Soberano Black & Gold", MascotGender.MASCULINE, true, 1.42f, "\uD83D\uDC51"),

    // --- FEMININO: MODO NORMAL ---
    F_CASUAL("mascote_f_normal_casual.glb", "Exploradora Tech", MascotGender.FEMININE, false, 1.20f, "\u2728"),
    F_ESTUDO("mascote_f_normal_estudo.glb", "Analista Cyber", MascotGender.FEMININE, false, 1.20f, "\uD83D\uDCDA"),

    // --- FEMININO: MODO ULTRA (ARMADURAS PESADAS) ---
    F_VALKYRIE("mascote_f_ultra_valquiria.glb", "Valquíria Obsidian", MascotGender.FEMININE, true, 1.36f, "\u2694\uFE0F"),
    F_EMPRESS("mascote_f_ultra_imperatriz.glb", "Imperatriz Neon", MascotGender.FEMININE, true, 1.40f, "\uD83D\uDD25")
}

object MascotRpgEngine {
    private const val PREFS = "copilot_rpg_prefs"
    private var skinIndex = 0

    fun getSelectedGender(context: Context): MascotGender {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("gender", MascotGender.MASCULINE.name)
        return MascotGender.valueOf(saved ?: MascotGender.MASCULINE.name)
    }

    fun setGender(context: Context, gender: MascotGender) {
        skinIndex = 0
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString("gender", gender.name).apply()
    }

    fun getCurrentSkin(context: Context, mode: CopilotMode): RpgMascotSkin {
        val gender = getSelectedGender(context)
        val isUltra = (mode == CopilotMode.ULTRA_SECRET)
        val pool = RpgMascotSkin.values().filter { it.gender == gender && it.isUltraTier == isUltra }
        return pool[skinIndex % pool.size]
    }

    fun nextSkinInTier(context: Context, mode: CopilotMode): RpgMascotSkin {
        skinIndex++
        return getCurrentSkin(context, mode)
    }
}
