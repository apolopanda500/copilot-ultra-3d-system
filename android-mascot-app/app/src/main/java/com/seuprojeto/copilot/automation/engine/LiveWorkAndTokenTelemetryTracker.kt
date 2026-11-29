package com.seuprojeto.copilot.automation.engine

import android.content.Context
import android.os.SystemClock
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub

data class SnapshotTrabalhoETokens(
    val emExecucao: Boolean,
    val nomeTrabalhoAtual: String,
    val etapaAtual: String,
    val progressoPct: Int,
    val tokensEntradaSessao: Long,
    val tokensSaidaSessao: Long,
    val tokensPorSegundo: Float,
    val ultimoTrabalhoConcluido: String,
    val tempoUltimaExecucaoSeg: Float
)

object LiveWorkAndTokenTelemetryTracker {

    private const val PREFS_TELEMETRY = "copilot_live_tokens_work_v12"

    @Volatile private var emExecucao: Boolean = false
    @Volatile private var nomeTrabalhoAtual: String = ""
    @Volatile private var etapaAtual: String = ""
    @Volatile private var progressoPct: Int = 0
    @Volatile private var inicioTrabalhoMs: Long = 0L
    @Volatile private var ultimoTokensPorSeg: Float = 0f

    /** Estimativa real de tokens (padrão ~4 caracteres por token em PT/Código). */
    fun estimarTokens(texto: String): Long {
        if (texto.isBlank()) return 0L
        return ((texto.trim().length + 3) / 4L).coerceAtLeast(1L)
    }

    /** Inicia o acompanhamento em tempo real de um trabalho e atualiza a notificação única (id=1001). */
    fun iniciarTrabalho(context: Context, nomeTrabalho: String, etapaInicial: String, promptEntrada: String = "") {
        emExecucao = true
        nomeTrabalhoAtual = nomeTrabalho.trim().ifEmpty { "Processando solicitação" }
        etapaAtual = etapaInicial.trim()
        progressoPct = 10
        inicioTrabalhoMs = SystemClock.elapsedRealtime()

        val tokIn = estimarTokens(promptEntrada)
        if (tokIn > 0L) {
            adicionarTokensEntrada(context, tokIn)
        }

        notificarEstadoAtual(context)
    }

    /** Atualiza a % real de progresso e a etapa atual enquanto o trabalho está rodando. */
    fun atualizarEtapaEProgresso(context: Context, novaEtapa: String, novoProgressoPct: Int) {
        if (!emExecucao) return
        etapaAtual = novaEtapa.trim()
        progressoPct = novoProgressoPct.coerceIn(1, 99)
        notificarEstadoAtual(context)
    }

    /** Finaliza o trabalho atual, contabiliza tokens reais de saída, calcula tok/s e atualiza notificação. */
    fun concluirTrabalho(context: Context, respostaSaida: String) {
        val duracaoMs = (SystemClock.elapsedRealtime() - inicioTrabalhoMs).coerceAtLeast(1L)
        val duracaoSeg = duracaoMs / 1000f
        val tokOut = estimarTokens(respostaSaida)

        if (tokOut > 0L) {
            adicionarTokensSaida(context, tokOut)
            ultimoTokensPorSeg = tokOut / duracaoSeg
        }

        val trabalhoFinalizado = nomeTrabalhoAtual.ifEmpty { "Tarefa" }
        emExecucao = false
        progressoPct = 100
        etapaAtual = "Concluído em ${"%.2f".format(duracaoSeg)}s"

        val sp = context.getSharedPreferences(PREFS_TELEMETRY, Context.MODE_PRIVATE)
        sp.edit()
            .putString("ultimo_trabalho", trabalhoFinalizado)
            .putFloat("ultimo_tempo_seg", duracaoSeg)
            .apply()

        CentralEventHub.registrar(
            CategoriaEvento.SISTEMA,
            "Concluído: $trabalhoFinalizado",
            "+$tokOut tok · ${"%.2f".format(duracaoSeg)}s (${"%.1f".format(ultimoTokensPorSeg)} tok/s)"
        )

        notificarEstadoAtual(context)
    }

    private fun adicionarTokensEntrada(context: Context, tokens: Long) {
        val sp = context.getSharedPreferences(PREFS_TELEMETRY, Context.MODE_PRIVATE)
        val atual = sp.getLong("tokens_in_total", 0L)
        sp.edit().putLong("tokens_in_total", atual + tokens).apply()
    }

    private fun adicionarTokensSaida(context: Context, tokens: Long) {
        val sp = context.getSharedPreferences(PREFS_TELEMETRY, Context.MODE_PRIVATE)
        val atual = sp.getLong("tokens_out_total", 0L)
        sp.edit().putLong("tokens_out_total", atual + tokens).apply()
    }

    fun obterSnapshot(context: Context): SnapshotTrabalhoETokens {
        val sp = context.getSharedPreferences(PREFS_TELEMETRY, Context.MODE_PRIVATE)
        return SnapshotTrabalhoETokens(
            emExecucao = emExecucao,
            nomeTrabalhoAtual = nomeTrabalhoAtual,
            etapaAtual = etapaAtual,
            progressoPct = progressoPct,
            tokensEntradaSessao = sp.getLong("tokens_in_total", 0L),
            tokensSaidaSessao = sp.getLong("tokens_out_total", 0L),
            tokensPorSegundo = ultimoTokensPorSeg,
            ultimoTrabalhoConcluido = sp.getString("ultimo_trabalho", "Aguardando primeira tarefa") ?: "Aguardando primeira tarefa",
            tempoUltimaExecucaoSeg = sp.getFloat("ultimo_tempo_seg", 0f)
        )
    }

    /** Formata o resumo real para a Única Barra de Notificação (id=1001) e para o Monitor. */
    fun formatarResumoNotificacaoReal(context: Context): Pair<String, String> {
        val snap = obterSnapshot(context)
        val totalTok = snap.tokensEntradaSessao + snap.tokensSaidaSessao
        val horaRj = BrazilianTemporalChronosEngine.obterSnapshotTemporalAtual().dataHoraFormatada.substringAfter(" ").take(5)

        return if (snap.emExecucao) {
            val titulo = "⚡ ${snap.nomeTrabalhoAtual} · ${snap.progressoPct}%"
            val corpo = "${snap.etapaAtual}\nTokens: ${snap.tokensEntradaSessao} in / ${snap.tokensSaidaSessao} out (Total: $totalTok tok) · RJ $horaRj"
            Pair(titulo, corpo)
        } else {
            val hw = runCatching { DailyAutoUpdaterAndHardwareMonitor.lerTelemetriaHardwareCompacta(context) }.getOrDefault("Monitor ativo")
            val velStr = if (snap.tokensPorSegundo > 0f) " · ${"%.1f".format(snap.tokensPorSegundo)} tok/s" else ""
            val titulo = "Copilot 3D · ${totalTok} tokens$velStr · RJ $horaRj"
            val corpo = "Último: ${snap.ultimoTrabalhoConcluido} (${"%.2f".format(snap.tempoUltimaExecucaoSeg)}s)\n$hw"
            Pair(titulo, corpo)
        }
    }

    private fun notificarEstadoAtual(context: Context) {
        val (titulo, corpo) = formatarResumoNotificacaoReal(context)
        val pct = if (emExecucao) progressoPct else -1
        RealtimeNotificationCommandCenter.atualizarProgressoEmTempoReal(context, titulo, corpo, pct)
    }
}
