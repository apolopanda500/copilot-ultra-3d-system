/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Autopilot 24/7)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 * Ciclo autônomo e honesto: só faz o que o Android permitir (acessibilidade e
 * sobreposição já concedidas). Registra memória viva, alimenta as metas do dia
 * e mantém o relógio de 24/7 do mascote.
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.Context

object AutopilotEngine {

    private const val PREFS = "copilot_autopilot"
    private const val INTERVALO_MIN_MS = 30_000L

    private var ultimoCicloMs = 0L

    private fun p(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun ultimoCiclo(context: Context): Long = p(context).getLong("ultimo_ciclo", 0L)

    fun ciclosHoje(context: Context): Int {
        val hoje = MissionEngine.hojeSP()
        val chave = "ciclos_$hoje"
        return p(context).getInt(chave, 0)
    }

    /**
     * Executa um ciclo. Barato: pode ser chamado a cada 30 s.
     * Retorna true quando realmente trabalhou.
     */
    fun ciclo(context: Context, forcar: Boolean = false): Boolean {
        if (CopilotCoreState.isSystemPaused) return false
        if (!CopilotSettings.autoInteligencia) return false

        val agora = System.currentTimeMillis()
        if (!forcar && agora - ultimoCicloMs < INTERVALO_MIN_MS) return false
        ultimoCicloMs = agora

        // 1) Vira o dia em São Paulo / grava a memória do dia anterior
        MissionEngine.resetarDiaSePreciso(context)
        LivingMemory.garantirDigestDiario(context)

        // 2) Aprende com o app em primeiro plano
        val fg = ScreenEventLog.appForeground
        if (!fg.isNullOrBlank()) MissionEngine.registrarApp(context, fg)

        // 3) Mantém o relógio 24/7 visível nos painéis
        val prefs = p(context)
        val hoje = MissionEngine.hojeSP()
        val chaveCiclos = "ciclos_$hoje"
        prefs.edit()
            .putLong("ultimo_ciclo", agora)
            .putInt(chaveCiclos, prefs.getInt(chaveCiclos, 0) + 1)
            .apply()

        // 4) Primeiro ciclo do dia vira memória real
        val chaveMarcador = "inicio_$hoje"
        if (!prefs.getBoolean(chaveMarcador, false)) {
            prefs.edit().putBoolean(chaveMarcador, true).apply()
            LivingMemory.registrar(context, "AUTOPILOT", "Autopilot 24/7 ativo em $hoje (São Paulo).")
        }
        return true
    }
}
