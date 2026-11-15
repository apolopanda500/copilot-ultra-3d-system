/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * ============================================================================
 * MODOS DE TRABALHO COMPLETOS — cadeia organizada por camadas.
 *
 * Modo padrão: LIVRE (normal) — mascote se move, não toca sozinho.
 * Modos de trabalho (ativados por comando humano):
 *   TAREFAS        → trabalhador em tarefas/recompensas
 *   TRADERS        → trabalhador traders (mercado, setups, ordens)
 *   AUTO_COMPLETAR → auto-completa ações em apps instalados
 *   INTEGRAL       → fundido: estudo + criativo + social (só leitura) + saúde + vigilância
 *   LIVRE          → modo livre normal (movimento, sem tocar sozinho)
 *
 * Cada modo tem: ícone, descrição, prioridade, ações permitidas, horário sugerido.
 * O copilot fica "vivo" dia a dia, camada por camada, sessão por sessão.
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
    LIVRE("livre", "Modo Livre (Normal)", "🚶", "Move-se e interage sem tocar sozinho. Só toca quando o humano manda.", 0, "Sempre"),
    TAREFAS("tarefas", "Trabalhador em Tarefas", "🎯", "Autônomo em apps de tarefas/recompensas.", 100, "08:00-22:00"),
    TRADERS("traders", "Trabalhador Traders", "📈", "Autônomo em mercado, setups e ordens.", 90, "09:00-18:00"),
    AUTO_COMPLETAR("auto", "Trabalhador Auto-Completar", "⚡", "Auto-completa ações em apps instalados.", 80, "08:00-23:00"),
    INTEGRAL("integral", "Integral (Estudo+Criativo+Social+Saúde+Vigilância)", "🧠", "Modo fundido: estuda e memoriza, cria, acompanha social (só leitura), cuida de bem-estar e vigia a tela/anúncios.", 60, "Sempre");

    companion object {
        private val LEGADO_INTEGRAL = setOf("estudo", "social", "saude", "criativo", "vigilancia")
        fun porId(id: String?): ModoTrabalho = when {
            id == null -> INTEGRAL
            id == "livre" -> INTEGRAL
            id in LEGADO_INTEGRAL -> INTEGRAL
            else -> values().firstOrNull { it.id == id } ?: INTEGRAL
        }
    }
}

object ModosTrabalho {

    private const val PREFS = "copilot_modos_trabalho"

    private fun p(ctx: Context): android.content.SharedPreferences =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun modoAtual(ctx: Context): ModoTrabalho =
        ModoTrabalho.porId(p(ctx).getString("modo_atual", ModoTrabalho.INTEGRAL.id))

    fun setModo(ctx: Context, modo: ModoTrabalho) {
        p(ctx).edit().putString("modo_atual", modo.id).apply()
        p(ctx).edit().putLong("ultima_ativacao", System.currentTimeMillis()).apply()
        registrarAtivacao(ctx, modo)
        // Em modo livre: para qualquer turno autônomo e esconde o mascote (não atrapalha)
        if (modo == ModoTrabalho.LIVRE) {
            try { CicloTrabalho.parar(ctx, "modo livre ativado") } catch (_: Exception) {}
            try { TarefasAutomaticas.parar(ctx) } catch (_: Exception) {}
            try { MascotOverlayService.instance?.pararWakeWord() } catch (_: Exception) {}
            try {
                val i = android.content.Intent(ctx, MascotOverlayService::class.java)
                ctx.stopService(i)
            } catch (_: Exception) {}
        }
        LivingMemory.registrar(ctx, "MODOS", "Modo de trabalho alterado para ${modo.rotulo} (${modo.icone}).")
        // Atualiza o pass-through do mascote (livre = fantasma, não atrapalha)
        MascotOverlayService.instance?.atualizarModoLivre()
    }

    fun ehLivre(ctx: Context): Boolean = modoAtual(ctx) == ModoTrabalho.LIVRE

    fun ehAtivo(ctx: Context): Boolean = modoAtual(ctx) != ModoTrabalho.LIVRE

    /** O copilot pode agir na tela (modo de trabalho ativo, não livre). */
    fun podeAgirNaTela(ctx: Context): Boolean = ehAtivo(ctx)

    /** Permite ações de tarefas/recompensas. */
    fun permiteTarefas(ctx: Context): Boolean =
        ehModo(ctx, ModoTrabalho.TAREFAS) || ehModo(ctx, ModoTrabalho.AUTO_COMPLETAR)

    fun ehModo(ctx: Context, modo: ModoTrabalho): Boolean = modoAtual(ctx) == modo

    /** Horário sugerido para o modo (ex: "08:00-22:00"). */
    fun horarioOk(ctx: Context): Boolean {
        val modo = modoAtual(ctx)
        if (modo.horarioSugerido == "Sempre") return true
        val partes = modo.horarioSugerido.split("-")
        if (partes.size != 2) return true
        val agora = Calendar.getInstance()
        val minAtual = agora.get(Calendar.HOUR_OF_DAY) * 60 + agora.get(Calendar.MINUTE)
        val inicio = partes[0].split(":").let { it[0].toInt() * 60 + it[1].toInt() }
        val fim = partes[1].split(":").let { it[0].toInt() * 60 + it[1].toInt() }
        return minAtual in inicio..fim
    }

    /** Resumo completo do modo atual. */
    fun resumo(ctx: Context): String {
        val m = modoAtual(ctx)
        val horario = if (horarioOk(ctx)) "✅ horário ok" else "⏰ fora do horário sugerido"
        return "${m.icone} ${m.rotulo}\n${m.descricao}\n$horario · prioridade ${m.prioridade}"
    }

    /** Lista todos os modos com status. */
    fun listarModos(ctx: Context): List<Pair<ModoTrabalho, Boolean>> {
        val atual = modoAtual(ctx)
        return ModoTrabalho.values().map { it to (it == atual) }
    }

    /** Garante modo Integral ativo. */
    fun desativarTodos(ctx: Context) {
        setModo(ctx, ModoTrabalho.INTEGRAL)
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