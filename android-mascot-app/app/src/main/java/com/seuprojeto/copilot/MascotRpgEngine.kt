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
    M_CASUAL("mascote_m_normal_casual.glb", "Aprendiz Urbano (Lv.01)", MascotGender.MASCULINE, false, 1.18f, "\uD83D\uDE0E"),
    M_ESTUDO("mascote_m_normal_estudo.glb", "Estrategista Neural (Lv.04)", MascotGender.MASCULINE, false, 1.26f, "\uD83D\uDCD8"),

    // --- MASCULINO: MODO ULTRA ---
    M_TITAN("mascote_m_ultra_titanio.glb", "Cavaleiro Titânio (Lv.05)", MascotGender.MASCULINE, true, 1.38f, "\uD83D\uDEE1\uFE0F"),
    M_SOVEREIGN("mascote_m_ultra_soberano.glb", "Soberano Black & Gold (Lv.10)", MascotGender.MASCULINE, true, 1.50f, "\uD83D\uDC51"),

    // --- FEMININO: MODO NORMAL ---
    F_CASUAL("mascote_f_normal_casual.glb", "Exploradora Tech (Lv.01)", MascotGender.FEMININE, false, 1.18f, "\u2728"),
    F_ESTUDO("mascote_f_normal_estudo.glb", "Analista Cyber (Lv.04)", MascotGender.FEMININE, false, 1.26f, "\uD83D\uDCDA"),

    // --- FEMININO: MODO ULTRA ---
    F_VALKYRIE("mascote_f_ultra_valquiria.glb", "Valquíria Obsidian (Lv.05)", MascotGender.FEMININE, true, 1.38f, "\u2694\uFE0F"),
    F_EMPRESS("mascote_f_ultra_imperatriz.glb", "Imperatriz Neon (Lv.10)", MascotGender.FEMININE, true, 1.50f, "\uD83D\uDD25")
}

object MascotRpgEngine {
    private const val PREFS = "copilot_rpg_prefs"
    private const val MIN_LEVEL = 1
    private const val MAX_LEVEL = 10

    fun getSelectedGender(context: Context): MascotGender {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("gender", MascotGender.MASCULINE.name)
        return MascotGender.valueOf(saved ?: MascotGender.MASCULINE.name)
    }

    fun setGender(context: Context, gender: MascotGender) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().putString("gender", gender.name).putInt("skin_index", 0).remove("skin_override").apply()
    }

    fun getCurrentSkin(context: Context, mode: CopilotMode): RpgMascotSkin {
        val gender = getSelectedGender(context)
        val isUltra = (mode == CopilotMode.ULTRA_SECRET)
        val level = MascotGamerProgression.getStats(context).level.coerceIn(MIN_LEVEL, MAX_LEVEL)

        val pool = RpgMascotSkin.values().filter { it.gender == gender && it.isUltraTier == isUltra }
        // Se o usuario escolheu um traje manualmente (botoes/gesto de troca),
        // respeita a escolha. Caso contrario, interpola pelo nivel 01->10.
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val override = prefs.getInt("skin_override", -1)
        if (override in 0 until pool.size) return pool[override]
        // Interpola idx por nivel (0..3 dentro do pool de 2)
        val idxConfidence = ((level - 1).toFloat() / (MAX_LEVEL - 1).toFloat())
        val idx = (idxConfidence * (pool.size - 1)).toInt().coerceIn(0, pool.size - 1)
        return pool[idx]
    }

    fun nextSkinInTier(context: Context, mode: CopilotMode): RpgMascotSkin {
        val gender = getSelectedGender(context)
        val isUltra = (mode == CopilotMode.ULTRA_SECRET)
        val pool = RpgMascotSkin.values().filter { it.gender == gender && it.isUltraTier == isUltra }
        if (pool.isEmpty()) return getCurrentSkin(context, mode)
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val atual = getCurrentSkin(context, mode)
        val atualIdx = pool.indexOf(atual).coerceAtLeast(0)
        val proximo = (atualIdx + 1) % pool.size
        // Força gravação imediata para garantir efeito visual
        prefs.edit().putInt("skin_override", proximo).apply()
        // Recarrega skin imediatamente após salvar
        return pool[proximo]
    }

    fun getLevelSuffix(context: Context): String {
        val level = MascotGamerProgression.getStats(context).level
        return "-Lv%02d".format(level)
    }

    /** Reseta skin para estado padrão (nivel 01, tipo masculino). */
    fun resetSkinPrefs(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().remove("skin_override").remove("gender").putInt("level", 1).apply()
    }
}
