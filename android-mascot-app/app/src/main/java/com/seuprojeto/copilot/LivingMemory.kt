/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Memória viva real)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 * Grava aprendizados reais em SQLite (NeuralMemoryDatabase) e fecha o dia com
 * um resumo do que aconteceu de verdade, no horário de São Paulo.
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.Context

object LivingMemory {

    private const val PREFS = "copilot_living_memory"

    private fun p(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Registra um aprendizado/observação real. */
    fun registrar(ctx: Context, categoria: String, texto: String) {
        if (texto.isBlank()) return
        try {
            NeuralMemoryDatabase(ctx).storeMemory(categoria, texto)
        } catch (_: Exception) {
            return
        }
        val chave = "aprendizados_${MissionEngine.hojeSP()}"
        p(ctx).edit().putInt(chave, p(ctx).getInt(chave, 0) + 1).apply()
    }

    fun aprendizadosHoje(ctx: Context): Int =
        p(ctx).getInt("aprendizados_${MissionEngine.hojeSP()}", 0)

    fun resumoRecente(ctx: Context, limite: Int = 8): List<String> = try {
        NeuralMemoryDatabase(ctx).getRecentMemories(limite)
    } catch (_: Exception) {
        emptyList()
    }

    /**
     * Fecha o dia anterior com um resumo 100% baseado em eventos reais.
     * Executa uma única vez por dia, no primeiro toque após a meia-noite de SP.
     */
    fun garantirDigestDiario(ctx: Context) {
        val pref = p(ctx)
        val hoje = MissionEngine.hojeSP()
        val chave = "digest_$hoje"
        if (pref.getBoolean(chave, false)) return

        val ads = MissionEngine.progresso(ctx, "ads", MissionPeriodo.DIA)
        val tarefas = MissionEngine.progresso(ctx, "tarefas", MissionPeriodo.DIA)
        val comandos = MissionEngine.progresso(ctx, "cmds", MissionPeriodo.DIA)
        val xp = MissionEngine.progresso(ctx, "xp", MissionPeriodo.DIA)
        val apps = MissionEngine.appsDistintos(ctx, MissionPeriodo.DIA)

        if (ads + tarefas + comandos + xp + apps > 0) {
            val texto = "Dia $hoje em São Paulo: $ads anúncios fechados, " +
                "$tarefas recompensas coletadas, $apps apps diferentes, " +
                "$comandos comandos executados e $xp XP."
            try {
                NeuralMemoryDatabase(ctx).storeMemory("DIGEST_DIARIO", texto)
            } catch (_: Exception) {
                // Sem banco agora: tenta no próximo ciclo
                return
            }
        }
        pref.edit().putBoolean(chave, true).apply()
    }

    /** Resumo curto para o painel: o que o copilot aprendeu hoje. */
    fun resumoDoDia(ctx: Context): String {
        val ads = MissionEngine.progresso(ctx, "ads", MissionPeriodo.DIA)
        val tarefas = MissionEngine.progresso(ctx, "tarefas", MissionPeriodo.DIA)
        val apps = MissionEngine.appsDistintos(ctx, MissionPeriodo.DIA)
        val comandos = MissionEngine.progresso(ctx, "cmds", MissionPeriodo.DIA)
        val xp = MissionEngine.progresso(ctx, "xp", MissionPeriodo.DIA)
        if (ads + tarefas + apps + comandos + xp == 0) {
            return "Ainda sem eventos hoje. Use o celular normalmente que eu registro tudo."
        }
        return "$ads anúncios · $tarefas recompensas · $apps apps · $comandos comandos · $xp XP"
    }
}
