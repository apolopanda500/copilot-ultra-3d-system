/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * ============================================================================
 * MODOS DE TRABALHO AUTÔNOMO do Copilot.
 *
 * Modo padrão: LIVRE (normal) — mascote se move e interage na tela, mas NÃO toca
 * em nada sozinho; só toca quando o humano manda o comando (voz/texto) e ativa
 * um dos modos de trabalho.
 *
 * Modos (ativados por comando humano):
 *   TAREFAS      → trabalhador em tarefas (apps de recompensa, missões, anúncios)
 *   TRADERS      → trabalhador traders (mercado, setups, ordens via Hub/MT5)
 *   AUTO_COMPLETAR → auto-completar (ações automáticas em apps instalados)
 *   LIVRE        → modo livre normal (movimento, sem tocar sozinho)
 *
 * O copilot fica "vivo" dia a dia: sabe tudo que está acontecendo (ScreenEventLog,
 * HumanIdleWatcher, LivingMemory, CicloVida) e só age autonomamente nos modos ativos.
 * ============================================================================
 */
package com.seuprojeto.copilot

import android.content.Context

enum class ModoTrabalho(val id: String, val rotulo: String, val descricao: String) {
    LIVRE("livre", "Modo Livre (Normal)", "Se move e observa sem tocar sozinho. Só age quando o humano mandar ou ativar um modo."),
    TAREFAS("tarefas", "Trabalhador em Tarefas", "Executa tarefas/recompensas em apps-alvo, com pausas de segurança."),
    TRADERS("traders", "Trabalhador Traders", "Monitora mercado, setups e operações via Hub/MT5 quando ativado."),
    AUTO_COMPLETAR("auto", "Trabalhador Auto-Completar", "Auto-completa ações em apps permitidos quando ativado.");

    companion object {
        fun porId(id: String?): ModoTrabalho = values().firstOrNull { it.id == id } ?: LIVRE
    }
}

object ModosTrabalho {

    private const val PREFS = "copilot_modos_trabalho"

    private fun p(ctx: Context): android.content.SharedPreferences =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun modoAtual(ctx: Context): ModoTrabalho =
        ModoTrabalho.porId(p(ctx).getString("modo_atual", ModoTrabalho.LIVRE.id))

    fun setModo(ctx: Context, modo: ModoTrabalho) {
        p(ctx).edit().putString("modo_atual", modo.id).apply()
        if (modo == ModoTrabalho.LIVRE) {
            // Modo livre = sem execução autônoma de trabalho/tela
            CopilotSettings.tarefasAuto = false
        }
        LivingMemory.registrar(ctx, "MODOS", "Modo de trabalho alterado para ${modo.rotulo}.")
    }

    fun ehLivre(ctx: Context): Boolean = modoAtual(ctx) == ModoTrabalho.LIVRE
    fun ehAtivo(ctx: Context): Boolean = modoAtual(ctx) != ModoTrabalho.LIVRE
    fun permiteTarefas(ctx: Context): Boolean = modoAtual(ctx) == ModoTrabalho.TAREFAS
    fun permiteTraders(ctx: Context): Boolean = modoAtual(ctx) == ModoTrabalho.TRADERS
    fun permiteAutoCompletar(ctx: Context): Boolean = modoAtual(ctx) == ModoTrabalho.AUTO_COMPLETAR

    fun podeAgirNaTela(ctx: Context): Boolean = modoAtual(ctx) != ModoTrabalho.LIVRE

    fun resumo(ctx: Context): String = "Modo: ${modoAtual(ctx).rotulo} · ${modoAtual(ctx).descricao}"
}