/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Primeiras tarefas reais)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 * Abre um app de vídeos/recompensas INSTALADO no aparelho e inicia o turno
 * automático (o watchdog de acessibilidade avança e coleta o que aparecer).
 * Nenhum nome de terceiros aparece na interface: os pacotes conhecidos ficam
 * apenas na heurística interna de busca.
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

object TarefasAutomaticas {

    private const val PREFS = "copilot_tarefas_auto"

    // Heurística interna (nunca exibida na tela)
    private val PACOTES_CONHECIDOS = listOf(
        "com.kwai.video",
        "com.kwai.video.lite",
        "com.bucks.drama.earn",
        "com.ss.android.ugc.trill",
        "com.zhiliaoapp.musically",
        "com.likee.video",
        "com.snackvideo",
        "com.ecoflix.reward",
        "com.cashz.rewards"
    )

    private val PALAVRAS_APP = listOf(
        "kwai", "video", "vídeo", "reward", "recompensa", "earn", "ganhe",
        "short", "drama", "coin", "moeda", "points", "pontos"
    )

    private fun p(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Pacote do app alvo configurado pelo humano (ou heurística interna). */
    /** Pacote do app alvo: configurado pelo humano para o modo atual, ou heurística. */
    fun appAlvo(ctx: Context): String? {
        val modo = ModosTrabalho.modoAtual(ctx)
        // 1. App configurado pelo humano para o modo atual tem prioridade
        ConfiguracaoApps.appDoModo(ctx, modo)?.let { if (instalado(ctx.packageManager, it)) return it }
        // 2. Para modos de tarefas/auto-completar, heurística interna (apps conhecidos)
        if (modo == ModoTrabalho.TAREFAS || modo == ModoTrabalho.AUTO_COMPLETAR) {
            val pm = ctx.packageManager
            PACOTES_CONHECIDOS.firstOrNull { instalado(pm, it) }?.let { return it }
            val candidatos = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            return candidatos.firstOrNull { info ->
                if (info.packageName == ctx.packageName) return@firstOrNull false
                if (info.packageName.startsWith("com.android.")) return@firstOrNull false
                val rotulo = try { pm.getApplicationLabel(info).toString().lowercase() } catch (_: Exception) { "" }
                val pacote = info.packageName.lowercase()
                PALAVRAS_APP.any { pacote.contains(it) || rotulo.contains(it) }
            }?.packageName
        }
        // 3. Outros modos: só roda se o humano configurou um app
        return null
    }

    private fun instalado(pm: PackageManager, pacote: String): Boolean = try {
        pm.getApplicationInfo(pacote, 0)
        true
    } catch (_: Exception) {
        false
    }

    /** Nome genérico exibido na tela (sem citar marcas). */
    fun rotuloGenerico(ctx: Context): String {
        val pkg = appAlvo(ctx)
        return if (pkg != null) {
            try { ctx.packageManager.getApplicationLabel(ctx.packageManager.getApplicationInfo(pkg, 0)).toString() } catch (_: Exception) { "app configurado" }
        } else {
            "nenhum app configurado (configure em Núcleo)"
        }
    }

    fun emAndamento(ctx: Context): Boolean =
        p(ctx).getBoolean("em_andamento", false)

    /** Abre o app alvo e marca o início do turno. Retorna mensagem honesta. */
    fun iniciar(ctx: Context): String {
        val pkg = appAlvo(ctx)
            ?: return "Nenhum app de vídeos/recompensas instalado. Instale um e toque de novo."
        val intent = ctx.packageManager.getLaunchIntentForPackage(pkg)
            ?: return "O app encontrado não permite abertura direta."
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(intent)
            p(ctx).edit()
                .putBoolean("em_andamento", true)
                .putString("pacote", pkg)
                .putLong("inicio", System.currentTimeMillis())
                .apply()
            ScreenEventLog.registrar("TAREFA", "turno automático iniciado")
            LivingMemory.registrar(ctx, "TAREFA", "Turno automático iniciado em ${rotuloGenerico(ctx)}.")
            "Turno iniciado. Deixe o app aberto: eu avanço e coleto as recompensas que aparecerem."
        } catch (_: Exception) {
            "Não foi possível abrir o app agora."
        }
    }

    fun parar(ctx: Context) {
        p(ctx).edit().putBoolean("em_andamento", false).remove("inicio").apply()
    }

    /** Linha de status real para o painel. */
    fun status(ctx: Context): String {
        if (!emAndamento(ctx)) {
            return "Parado · alvo: ${rotuloGenerico(ctx)}"
        }
        val inicio = p(ctx).getLong("inicio", 0L)
        val min = if (inicio > 0) {
            ((System.currentTimeMillis() - inicio) / 60_000L).coerceAtLeast(0)
        } else 0L
        val coletadas = MissionEngine.progresso(ctx, "tarefas", MissionPeriodo.DIA)
        return "Trabalhando há ${min}min · $coletadas recompensas coletadas hoje"
    }
}
