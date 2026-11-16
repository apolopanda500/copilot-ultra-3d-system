/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * ============================================================================
 * MODOS DE TRABALHO — simples, por intenção do humano.
 *
 *   LIVRE      → mascote visível/observa, não executa ações autônomas na tela.
 *   TAREFAS    → foco em tarefas e recompensas (inclui auto-completar quando aplicável).
 *   TRADERS    → foco em mercado/monitoramento de trading (sem agir sozinho sem comando).
 *   INTEGRAL   → modo completo (estudo, criativo, social leitura, saúde, vigilância).
 *
 * O humano escolhe o modo; o sistema evita agir sozinho fora do contexto permitido.
 * ============================================================================
 */
package com.seuprojeto.copilot

import android.content.Context
import java.util.Calendar

enum class ModoTrabalho(
    val id: String,
    val rotulo: String,
    val icone: String,
    val descricao: String,
    val prioridade: Int,
    val horarioSugerido: String
) {
    LIVRE("livre", "Livre", "🚶", "Mascote ativo e observando, sem ações automáticas na tela.", 0, "Sempre"),
    TAREFAS("tarefas", "Tarefas", "🎯", "Foco em tarefas e recompensas (com segurança).", 100, "Sempre"),
    TRADERS("traders", "Trader", "📈", "Foco em mercado e acompanhamento de trading.", 90, "Sempre"),
    AUTO_COMPLETAR("auto", "Auto-completar", "⚡", "Apoio para completar ações permitidas em apps.", 80, "Sempre"),
    INTEGRAL("integral", "Integral", "🧠", "Modo completo: estudo, criativo, social (leitura), saúde e vigilância.", 60, "Sempre");

    companion object {
        private val LEGADO_INTEGRAL = setOf("estudo", "social", "saude", "criativo", "vigilancia")
        fun porId(id: String?): ModoTrabalho = when {
            id == null -> LIVRE
            id == "livre" -> LIVRE
            id in LEGADO_INTEGRAL -> INTEGRAL
            id == "auto" -> TAREFAS // simplifica: auto-completar tratado como perfil de tarefas
            else -> values().firstOrNull { it.id == id } ?: LIVRE
        }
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
        p(ctx).edit().putLong("ultima_ativacao", System.currentTimeMillis()).apply()
        registrarAtivacao(ctx, modo)

        when (modo) {
            ModoTrabalho.LIVRE -> {
                // Livre: sem ações autônomas/turno, mas mantém mascote e experiência visual ativos.
                try { CicloTrabalho.parar(ctx, "modo livre") } catch (_: Exception) {}
                try { TarefasAutomaticas.parar(ctx) } catch (_: Exception) {}
            }
            ModoTrabalho.TAREFAS, ModoTrabalho.AUTO_COMPLETAR -> {
                // Foco em tarefas; automação real depende das permissões/serviços e do contexto seguro.
                try { CopilotSettings.tarefasAuto = true } catch (_: Exception) {}
            }
            else -> {
                // Trader/Integral: modo selecionado, sem forçar parada do mascote.
            }
        }

        LivingMemory.registrar(ctx, "MODOS", "Modo alterado para ${modo.rotulo} (${modo.icone}).")
        try { MascotOverlayService.instance?.atualizarModoLivre() } catch (_: Exception) {}
    }

    fun ehLivre(ctx: Context): Boolean = modoAtual(ctx) == ModoTrabalho.LIVRE

    fun ehAtivo(ctx: Context): Boolean = modoAtual(ctx) != ModoTrabalho.LIVRE

    /** O copilot pode agir na tela: modo clássico OU modo 1-toque (SmartWorkModesEngine). */
    fun podeAgirNaTela(ctx: Context): Boolean {
        if (ehAtivo(ctx)) return true
        return try {
            com.seuprojeto.copilot.automation.engine.SmartWorkModesEngine.modoAtivo.id in setOf(
                "TAREFAS", "AUTO_COMPLETAR", "TRADERS", "VIGILANCIA", "JOGAR_P2E", "SOCIAL", "CRIATIVO", "SAUDE", "ESTUDO"
            )
        } catch (_: Exception) { false }
    }

    /** Permite ações de tarefas/recompensas (modo clássico ou 1-toque). */
    fun permiteTarefas(ctx: Context): Boolean {
        if (ehModo(ctx, ModoTrabalho.TAREFAS) || ehModo(ctx, ModoTrabalho.AUTO_COMPLETAR)) return true
        return try {
            com.seuprojeto.copilot.automation.engine.SmartWorkModesEngine.modoAtivo.id in setOf(
                "TAREFAS", "AUTO_COMPLETAR", "JOGAR_P2E"
            )
        } catch (_: Exception) { false }
    }

    fun ehModo(ctx: Context, modo: ModoTrabalho): Boolean = modoAtual(ctx) == modo

    /** Modos principais para exibir na UI (sem duplicados). */
    fun modosPrincipais(): List<ModoTrabalho> = listOf(
        ModoTrabalho.LIVRE,
        ModoTrabalho.TAREFAS,
        ModoTrabalho.TRADERS,
        ModoTrabalho.INTEGRAL
    )

    /** Horário sugerido para o modo (Sempre = sem restrição). */
    fun horarioOk(ctx: Context): Boolean {
        val modo = modoAtual(ctx)
        if (modo.horarioSugerido == "Sempre") return true
        val partes = modo.horarioSugerido.split("-")
        if (partes.size != 2) return true
        return try {
            val agora = Calendar.getInstance()
            val minAtual = agora.get(Calendar.HOUR_OF_DAY) * 60 + agora.get(Calendar.MINUTE)
            val inicio = partes[0].split(":").let { it[0].toInt() * 60 + it[1].toInt() }
            val fim = partes[1].split(":").let { it[0].toInt() * 60 + it[1].toInt() }
            minAtual in inicio..fim
        } catch (_: Exception) { true }
    }

    /** Resumo curto para o gerenciador humano. */
    fun resumo(ctx: Context): String {
        val m = modoAtual(ctx)
        val energia = try { AdaptiveBatteryGovernor.resumoCurto(ctx) } catch (_: Exception) { "" }
        val base = "${m.icone} ${m.rotulo} — ${m.descricao}"
        return if (energia.isBlank()) base else "$base\n$energia"
    }

    /** Lista modos principais com status (selecionado/ativo). */
    fun listarModos(ctx: Context): List<Pair<ModoTrabalho, Boolean>> {
        val atual = modoAtual(ctx)
        return modosPrincipais().map { it to (it == atual) }
    }

    /** Volta para modo seguro (Livre). */
    fun desativarTodos(ctx: Context) {
        setModo(ctx, ModoTrabalho.LIVRE)
    }

    /** Histórico de ativações. */
    fun historico(ctx: Context, limite: Int = 10): String {
        val linhas = p(ctx).getString("historico_modos", "").orEmpty().split('\n').filter { it.isNotBlank() }
        return if (linhas.isEmpty()) "Sem histórico de modos."
        else linhas.takeLast(limite).joinToString("\n")
    }

    fun registrarAtivacao(ctx: Context, modo: ModoTrabalho) {
        val agora = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
        val atual = p(ctx).getString("historico_modos", "").orEmpty()
        val novo = "$atual\n[$agora] ${modo.icone} ${modo.rotulo}".trim()
        p(ctx).edit().putString("historico_modos", novo).apply()
    }
}