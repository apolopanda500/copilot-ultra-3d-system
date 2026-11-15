/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (RPG Levels, Skills & Trader Academy)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * ============================================================================
 */
package com.seuprojeto.copilot

import android.content.Context

data class MascotStats(
    val level: Int,
    val currentXp: Int,
    val xpToNextLevel: Int,
    val statInteligencia: Int,
    val statAgilidade: Int,
    val statPrecisao: Int,
    val rankTitle: String
)

object MascotGamerProgression {
    private const val PREFS = "copilot_rpg_progression"
    private const val MIN_LEVEL = 1
    private const val MAX_LEVEL = 10

    fun addXp(context: Context, xpGained: Int, attributeType: String = "INT"): Pair<Boolean, MascotStats> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        var level = prefs.getInt("level", MIN_LEVEL)
        var xp = prefs.getInt("xp", 0) + xpGained
        var statInt = prefs.getInt("stat_int", 10)
        var statAgi = prefs.getInt("stat_agi", 10)
        var statPre = prefs.getInt("stat_pre", 10)

        when (attributeType) {
            "INT" -> statInt += 2
            "AGI" -> statAgi += 2
            "PRE" -> statPre += 2
        }

        var leveledUp = false
        var required = level * 100
        while (xp >= required && level < MAX_LEVEL) {
            xp -= required
            level++
            leveledUp = true
            required = level * 100
        }
        // Nível máximo: XP fica cheio sem ultrapassar
        if (level == MAX_LEVEL && xp > required) {
            xp = required
        }

        prefs.edit()
            .putInt("level", level)
            .putInt("xp", xp)
            .putInt("stat_int", statInt)
            .putInt("stat_agi", statAgi)
            .putInt("stat_pre", statPre)
            .apply()

        // Acumula XP de hoje para as missoes diarias
        MascotInventory.addXpHoje(context, xpGained)
        // Metas reais (dia/semana/mês) contabilizam o XP de verdade
        MissionEngine.registrar(context, "xp", xpGained)

        return Pair(leveledUp, getStats(context))
    }

    fun getStats(context: Context): MascotStats {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val level = prefs.getInt("level", MIN_LEVEL).coerceIn(MIN_LEVEL, MAX_LEVEL)
        val xp = prefs.getInt("xp", 0)
        val rank = when {
            level < 3 -> "Aprendiz Cibernético"
            level < 6 -> "Estrategista Quant"
            level < 8 -> "Comandante Neural"
            level < 10 -> "Mestre da Interface"
            else -> "Entidade Soberana Ultra"
        }
        return MascotStats(
            level = level,
            currentXp = xp,
            xpToNextLevel = level * 100,
            statInteligencia = prefs.getInt("stat_int", 10),
            statAgilidade = prefs.getInt("stat_agi", 10),
            statPrecisao = prefs.getInt("stat_pre", 10),
            rankTitle = rank
        )
    }

    // XP validado (importado do mascote-copilot): so concede quando ha aprendizado validado.
    fun addValidatedXp(context: Context, xpGained: Int, validated: Boolean, attributeType: String = "INT"): Pair<Boolean, MascotStats> {
        if (!validated) return Pair(false, getStats(context))
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val validatedCount = prefs.getInt("validated_count", 0) + 1
        prefs.edit().putInt("validated_count", validatedCount).apply()
        return addXp(context, xpGained, attributeType)
    }

    fun getUnlockedSkills(context: Context): List<Pair<String, Int>> {
        val level = getStats(context).level
        return listOf(
            "Caçador de Anúncios" to 1,
            "Sintonia Neural" to 2,
            "Mestre de Setups" to 3,
            "Arquiteto de Bots" to 5,
            "Sobrecarga Ultra" to 8,
        ).filter { (_, reqLevel) -> level >= reqLevel }
    }
}
