/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Inventário RPG + Missões Diárias)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.Context

data class InventarioItem(
    val id: String,
    val nome: String,
    val raridade: String,
    val slot: String,
    val descricao: String,
    val bonusInt: Int,
    val bonusAgi: Int,
    val bonusPre: Int,
    val bonusCritPct: Int,
    val crit: Int,
    val nivel: Int,
    val emblema: String
)

data class MissaoDiaria(
    val id: String,
    val titulo: String,
    val desc: String,
    val recompensaXp: Int,
    val alvo: Int,
    val progresso: () -> Int,
    val isConcluida: () -> Boolean = { progresso() >= alvo }
)

object MascotInventory {

    private const val PREFS = "copilot_rpg_progression"

    /** Catálogo de equipamentos (tiers, stats, unlock por nível). */
    val ITENS: List<InventarioItem> = listOf(
        InventarioItem("selo_pressao", "Selo de Pressão", "Comum", "Acessório",
            "Interruptor de pressão confiável. +2 INT.", 2, 0, 0, 0, 0, 1, "◆"),
        InventarioItem("escudo_cofre", "Escudo do Cofre", "Raro", "Peito",
            "Peitoral de titânio com selo inteligente. +4 DEF.", 0, 0, 0, 0, 4, 2, "🪨"),
        InventarioItem("orbe_foco", "Orbe de Foco Neural", "Raro", "Mão",
            "Concentração amplificada pelo núcleo. +3 INT.", 3, 0, 0, 0, 0, 3, "🔮"),
        InventarioItem("manopla_helix", "Manopla Helix", "Épico", "Mão",
            "Precisão de forja cirúrgica. +4 AGI.", 0, 4, 0, 0, 0, 5, "🥊"),
        InventarioItem("asas_voltagem", "Asas de Voltagem", "Épico", "Costas",
            "Voo livre em 3D. +3 AGI. +1 PRE.", 0, 3, 1, 0, 0, 7, "🪶"),
        InventarioItem("coroa_mestre", "Coroa do Mestre", "Lendário", "Cabeça",
            "Soberania absoluta. +20% CRIT. +2 INT.", 2, 0, 0, 20, 0, 10, "👑")
    )

    fun porId(id: String): InventarioItem? = ITENS.find { it.id == id }

    fun desbloqueados(level: Int): List<InventarioItem> = ITENS.filter { it.nivel <= level }

    /** IDs dos itens equipados, delimitados por vírgula. */
    fun equipados(context: Context): List<String> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getString("equipped_items", "selo_pressao")
            ?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
    }

    fun equipar(context: Context, id: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val atual = equipados(context).toMutableList()
        // Substitui item do mesmo slot; máximo 6 equipados
        val slot = porId(id)?.slot
        val novo = atual.filter { porId(it)?.slot != slot } + id
        prefs.edit().putString("equipped_items", novo.joinToString(",")).apply()
    }

    fun desequipar(context: Context, id: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val novo = equipados(context).filterNot { it == id }
        prefs.edit().putString("equipped_items", novo.joinToString(",")).apply()
    }

    // ---------- BÔNUS DE EQUIPAMENTO ----------

    fun bonusInt(context: Context): Int = ITENS.filter { equipados(context).contains(it.id) }.sumOf { it.bonusInt }
    fun bonusAgi(context: Context): Int = ITENS.filter { equipados(context).contains(it.id) }.sumOf { it.bonusAgi }
    fun bonusPre(context: Context): Int = ITENS.filter { equipados(context).contains(it.id) }.sumOf { it.bonusPre }
    fun bonusCrit(context: Context): Int = ITENS.filter { equipados(context).contains(it.id) }.sumOf { it.bonusCritPct }
    fun bonusDef(context: Context): Int = ITENS.filter { equipados(context).contains(it.id) }.sumOf { it.crit }

    // ---------- MISSÕES DIÁRIAS ----------

    private fun hoje(): String {
        val cal = java.util.Calendar.getInstance()
        return "%04d-%02d-%02d".format(cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH) + 1, cal.get(java.util.Calendar.DAY_OF_MONTH))
    }

    /** XP ganho hoje — acumulado enquanto o dia permanece igual. */
    fun xpHoje(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val dia = hoje()
        if (prefs.getString("xp_dia", null) != dia) {
            prefs.edit().putString("xp_dia", dia).putInt("xp_hoje", 0).apply()
            return 0
        }
        return prefs.getInt("xp_hoje", 0)
    }

    fun addXpHoje(context: Context, xp: Int) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val dia = hoje()
        val atual = if (prefs.getString("xp_dia", null) == dia) prefs.getInt("xp_hoje", 0) else {
            prefs.edit().putString("xp_dia", dia).putInt("xp_hoje", 0).apply(); 0
        }
        prefs.edit().putInt("xp_hoje", atual + xp).apply()
    }

    /** IDs de missões concluídas hoje (para anti-claim-duplo). */
    fun missoesConcluidasHoje(context: Context): List<String> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val dia = hoje()
        return prefs.getString("missoes_$dia", null)?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
    }

    fun marcarMissaoConcluida(context: Context, id: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val dia = hoje()
        val atual = missoesConcluidasHoje(context).toMutableList()
        if (!atual.contains(id)) {
            atual.add(id)
            prefs.edit().putString("missoes_$dia", atual.joinToString(",")).apply()
        }
    }

    /**
     * Resgata a recompensa de uma missão diária concluída. Anti-claim: só uma
     * vez por dia e somente se o progresso real atingiu o alvo.
     */
    fun reclamarMissao(context: Context, missao: MissaoDiaria): String {
        if (missoesConcluidasHoje(context).contains(missao.id)) {
            return "✅ Missão \"${missao.titulo}\" já foi resgatada hoje."
        }
        val progresso = try { missao.progresso() } catch (_: Exception) { 0 }
        if (progresso < missao.alvo) {
            return "🎯 Missão \"${missao.titulo}\" em andamento: $progresso/${missao.alvo}."
        }
        marcarMissaoConcluida(context, missao.id)
        try {
            com.seuprojeto.copilot.domain.rpg.MasterProgressionSystem.adicionarXp(
                context,
                missao.recompensaXp,
                "Missão diária: ${missao.titulo}"
            )
        } catch (_: Exception) {}
        try {
            MascotGamerProgression.addXp(context, missao.recompensaXp, "INT")
        } catch (_: Exception) {}
        return "🎁 Missão \"${missao.titulo}\" resgatada · +${missao.recompensaXp} XP."
    }

    /** 3 missões diárias com progresso real. */
    fun missoes(context: Context): List<MissaoDiaria> = listOf(
        MissaoDiaria(
            id = "cmd_1",
            titulo = "Execute 1 comando real no Terminal",
            desc = "Use o Terminal para uma tarefa real hoje.",
            recompensaXp = 20,
            alvo = 1,
            progresso = { MissionEngine.progresso(context, "cmds", MissionPeriodo.DIA) },
        ),
        MissaoDiaria(
            id = "videos_3",
            titulo = "Assista e complete 3 vídeos",
            desc = "Complete 3 recompensas de streaming do dia.",
            recompensaXp = 25,
            alvo = 3,
            progresso = { CopilotSettings.tarefasRecompensasHoje },
        ),
        MissaoDiaria(
            id = "ads_5",
            titulo = "Feche 5 anúncios irritantes",
            desc = "Ajude a limpar a tela fechando anúncios chatos.",
            recompensaXp = 30,
            alvo = 5,
            progresso = { CopilotSettings.adsFechadosHoje },
        ),
        MissaoDiaria(
            id = "xp_60",
            titulo = "Acumule 60 XP hoje",
            desc = "Ganhe XP de qualquer fonte hoje.",
            recompensaXp = 40,
            alvo = 60,
            progresso = { xpHoje(context) },
        )
    )
}
