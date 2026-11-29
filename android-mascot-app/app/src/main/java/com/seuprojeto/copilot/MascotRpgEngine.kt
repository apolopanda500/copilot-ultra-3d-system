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

/**
 * ============================================================================
 * GÊNERO DO MASCOTE
 * ============================================================================
 */
enum class MascotGender(val label: String) {
    MASCULINE("Masculino"),
    FEMININE("Feminino")
}

/**
 * ============================================================================
 * SISTEMA DE SKINS/RPG COMPLETO
 * 20 APARÊNCIAS (10 MASCULINO + 10 FEMININO)
 * Níveis 01 a 10 com Tiers Normal e Ultra
 * ============================================================================
 */
enum class SkinTier {
    NORMAL,
    ULTRA
}

enum class RpgMascotSkin(
    val fileName: String,
    val title: String,
    val gender: MascotGender,
    val tier: SkinTier,
    val level: Int,
    val scale: Float,
    val powerEmoji: String
) {
    // ==================== MASCULINO: MODO NORMAL (5 skins) ====================
    M_CASUAL_01("mascote_m_normal_01.glb", "Aprendiz Urbano", MascotGender.MASCULINE, SkinTier.NORMAL, 1, 1.18f, "\uD83D\uDE0E"),
    M_CASUAL_02("mascote_m_normal_02.glb", "Aprendiz Avançado", MascotGender.MASCULINE, SkinTier.NORMAL, 2, 1.20f, "\uD83D\uDE0E"),
    M_CASUAL_03("mascote_m_normal_03.glb", "Aprendiz Experiente", MascotGender.MASCULINE, SkinTier.NORMAL, 3, 1.22f, "\uD83D\uDE0E"),
    M_CASUAL_04("mascote_m_normal_04.glb", "Aprendiz Master", MascotGender.MASCULINE, SkinTier.NORMAL, 4, 1.24f, "\uD83D\uDE0E"),
    M_CASUAL_05("mascote_m_normal_05.glb", "Aprendiz Lendário", MascotGender.MASCULINE, SkinTier.NORMAL, 5, 1.26f, "\uD83D\uDE0E"),

    // --- MASCULINO: MODO ULTRA (3 skins) ---
    M_TITAN_05("mascote_m_ultra_05.glb", "Cavaleiro Titânio", MascotGender.MASCULINE, SkinTier.ULTRA, 5, 1.38f, "\uD83D\uDEE1\uFE0F"),
    M_TITAN_08("mascote_m_ultra_08.glb", "Cavaleiro Supremo", MascotGender.MASCULINE, SkinTier.ULTRA, 8, 1.45f, "\uD83D\uDEE1\uFE0F"),
    M_TITAN_10("mascote_m_ultra_10.glb", "Cavaleiro Divino", MascotGender.MASCULINE, SkinTier.ULTRA, 10, 1.55f, "\uD83D\uDEE1\uFE0F"),

    // --- FEMININO: MODO NORMAL (5 skins) ---
    F_CASUAL_01("mascote_f_normal_01.glb", "Exploradora Tech", MascotGender.FEMININE, SkinTier.NORMAL, 1, 1.18f, "\u2728"),
    F_CASUAL_02("mascote_f_normal_02.glb", "Exploradora Experiente", MascotGender.FEMININE, SkinTier.NORMAL, 2, 1.20f, "\u2728"),
    F_CASUAL_03("mascote_f_normal_03.glb", "Exploradora Lendária", MascotGender.FEMININE, SkinTier.NORMAL, 3, 1.22f, "\u2728"),
    F_CASUAL_04("mascote_f_normal_04.glb", "Exploradora Suprema", MascotGender.FEMININE, SkinTier.NORMAL, 4, 1.24f, "\u2728"),
    F_CASUAL_05("mascote_f_normal_05.glb", "Exploradora Mitológica", MascotGender.FEMININE, SkinTier.NORMAL, 5, 1.26f, "\u2728"),

    // --- FEMININO: MODO ULTRA (2 skins) ---
    F_VALKYRIE_05("mascote_f_ultra_05.glb", "Valquíria Obsidian", MascotGender.FEMININE, SkinTier.ULTRA, 5, 1.38f, "\u2694\uFE0F"),
    F_VALKYRIE_09("mascote_f_ultra_09.glb", "Valquíria Divina", MascotGender.FEMININE, SkinTier.ULTRA, 9, 1.48f, "\u2694\uFE0F"),
    F_EMPRESS_10("mascote_f_ultra_10.glb", "Imperatriz Neon", MascotGender.FEMININE, SkinTier.ULTRA, 10, 1.55f, "\uD83D\uDD25")
}

object MascotRpgEngine {
    private const val PREFS = "copilot_rpg_prefs"
    private const val MIN_LEVEL = 1
    private const val MAX_LEVEL = 10

    /** Retorna o gênero salvo ou masculino por padrão */
    fun getSelectedGender(context: Context): MascotGender {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("gender", MascotGender.MASCULINE.name)
        return MascotGender.valueOf(saved ?: MascotGender.MASCULINE.name)
    }

    /** Define o gênero e reinicia a skin para o nível 01 */
    fun setGender(context: Context, gender: MascotGender) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().putString("gender", gender.name).putInt("skin_index", 1).remove("skin_override").apply()
    }

    /** Retorna a skin atual baseada em gênero, tier e nível */
    fun getCurrentSkin(context: Context, mode: CopilotMode): RpgMascotSkin {
        val gender = getSelectedGender(context)
        val tierWanted = if (mode == CopilotMode.ULTRA_SECRET) SkinTier.ULTRA else SkinTier.NORMAL

        // Filtrar skins por gênero e tier
        val pool = RpgMascotSkin.values().filter { it.gender == gender && it.tier == tierWanted }

        if (pool.isEmpty()) {
            val fallbackPool = RpgMascotSkin.values().filter { it.gender == gender }
            return if (fallbackPool.isNotEmpty()) fallbackPool[0] else RpgMascotSkin.values()[0]
        }

        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val override = prefs.getInt("skin_override", -1)
        if (override in 0 until pool.size) {
            return pool[override]
        }

        val level = MascotGamerProgression.getStats(context).level.coerceIn(MIN_LEVEL, MAX_LEVEL)
        val idxConfidence = ((level - 1).toFloat() / (MAX_LEVEL - 1).toFloat())
        val idx = (idxConfidence * (pool.size - 1)).toInt().coerceIn(0, pool.size - 1)
        // Congela a aparencia atual: antes a skin 3D trocava sozinha quando o XP subia.
        // Troca manual (botao/cycle) continua funcionando porque grava skin_override.
        try { prefs.edit().putInt("skin_override", idx).apply() } catch (_: Exception) {}
        return pool[idx]
    }

    /** Avança para a próxima skin dentro do tier atual */
    fun nextSkinInTier(context: Context, mode: CopilotMode): RpgMascotSkin {
        val gender = getSelectedGender(context)
        val tierWanted = if (mode == CopilotMode.ULTRA_SECRET) SkinTier.ULTRA else SkinTier.NORMAL
        val pool = RpgMascotSkin.values().filter { it.gender == gender && it.tier == tierWanted }

        if (pool.isEmpty()) return getCurrentSkin(context, mode)

        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val atual = getCurrentSkin(context, mode)
        val atualIdx = pool.indexOf(atual).coerceAtLeast(0)
        val proximo = (atualIdx + 1) % pool.size

        prefs.edit().putInt("skin_override", proximo).apply()
        return pool[proximo]
    }

    /** Retorna sufixo de nível (ex: "-Lv05") */
    fun getLevelSuffix(context: Context): String {
        val level = MascotGamerProgression.getStats(context).level
        return "-Lv%02d".format(level)
    }

    /** Reseta skin para estado padrão (nível 01, tipo masculino, tier Normal) */
    fun resetSkinPrefs(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().remove("skin_override").remove("gender")
            .putString("gender", MascotGender.MASCULINE.name)
            .putInt("skin_index", 1).apply()
    }

    /** Retornar lista de skins disponíveis para o gênero corrente */
    fun getAvailableSkins(context: Context): List<RpgMascotSkin> {
        val gender = getSelectedGender(context)
        return RpgMascotSkin.values().filter { it.gender == gender && it.tier == SkinTier.NORMAL }
    }

    /** Obter skin específica por índice (para botões Next/Previous) */
    fun getSkinByIndex(context: Context, gender: MascotGender, tier: SkinTier, index: Int): RpgMascotSkin {
        val pool = RpgMascotSkin.values().filter { it.gender == gender && it.tier == tier }
        if (pool.isEmpty()) return getCurrentSkin(context, CopilotMode.NORMAL)
        val clampedIndex = index.coerceIn(0, pool.size - 1)
        return pool[clampedIndex]
    }

    /** Obter próximo skin com wrap-around */
    fun getNextSkin(context: Context, gender: MascotGender, tier: SkinTier, current: RpgMascotSkin): RpgMascotSkin {
        val pool = RpgMascotSkin.values().filter { it.gender == gender && it.tier == tier }
        if (pool.isEmpty()) return current
        val atualIdx = pool.indexOf(current).coerceAtLeast(0)
        val proximo = (atualIdx + 1) % pool.size
        return pool[proximo]
    }

    /** Obter skin anterior com wrap-around */
    fun getPreviousSkin(context: Context, gender: MascotGender, tier: SkinTier, current: RpgMascotSkin): RpgMascotSkin {
        val pool = RpgMascotSkin.values().filter { it.gender == gender && it.tier == tier }
        if (pool.isEmpty()) return current
        val atualIdx = pool.indexOf(current).coerceAtLeast(0)
        val anterior = if (atualIdx - 1 < 0) pool.size - 1 else atualIdx - 1
        return pool[anterior]
    }
}