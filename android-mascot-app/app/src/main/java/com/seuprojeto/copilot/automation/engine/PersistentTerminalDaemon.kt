package com.seuprojeto.copilot.automation.engine

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

data class SubProcessoVivo(
    val pidVirtual: Int,
    val abaId: Int,
    val nomeTarefa: String,
    val inicioMs: Long,
    @Volatile var status: String, // RODANDO, CONCLUIDO, PAUSADO, INTERROMPIDO, ERRO, TIMEOUT
    val job: Job
)

/**
 * PersistentTerminalDaemon
 *
 * Terminal multi-aba + sub-processos vivos em SEGUNDO PLANO, sobrevivem a minimizar/app em bg/tela apagada,
 * salvam cada saida em `terminal_sessions_persist.json`, restauram. NAO esconde atividade nem remove guarda.
 *
 * TRAVA DE SEGURANCA: [encerrarTodosSubProcessos] + [CopilotMasterStopController.pararCopilotCompletamente],
 * botao Parar, `/kill all`, `/stop`, voz. `MAX_PROCESSOS=5`, `TIMEOUT_MS=10min` anti-loop/sobrecarga.
 * NOTA honesta: isto NAO transforma Android num Linux completo nem roda binarios nativos arbitrarios;
 * `blocoExecucao` eh codigo Kotlin real; builds pesados sao hibridos (nuvem GitHub Actions).
 */
object PersistentTerminalDaemon {

    const val MAX_PROCESSOS = 5
    const val TIMEOUT_MS = 10L * 60L * 1000L

    private val daemonScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val processosAtivos = ConcurrentHashMap<Int, SubProcessoVivo>()
    private val logsPorAba = ConcurrentHashMap<Int, StringBuilder>()
    private val contadorPid = AtomicInteger(1000)

    @Volatile var onAtualizacaoTerminalLive: ((abaId: Int, textoCompleto: String) -> Unit)? = null

    /** Ponte opcional com a aba ativa da UI: evita fixar todas as tarefas na aba 1. */
    @Volatile var abaAtivaProvider: (() -> Int)? = null

    private fun abaAtivaAtual(): Int = try { abaAtivaProvider?.invoke()?.coerceAtLeast(1) ?: 1 } catch (_: Exception) { 1 }

    /** Aba atual informada pela Activity (ou 1 quando o app esta em segundo plano). */
    fun abaAtivaVinculada(): Int = abaAtivaAtual()

    fun lancarSubProcessoVivo(
        context: Context,
        abaId: Int,
        nomeTarefa: String,
        blocoExecucao: suspend (emitirSaida: (String) -> Unit) -> Unit
    ): Int {
        val appCtx = context.applicationContext

        // Teto anti-sobrecarga: max 5 simultaneos; nova tarefa nao inicia
        if (processosAtivos.count { it.value.status == "RODANDO" } >= MAX_PROCESSOS) {
            val pidBloq = -1
            registrarSaidaNaAba(appCtx, abaId, "[BLOQUEADO] Limite de $MAX_PROCESSOS sub-processos. Use /kill <pid> ou /kill all.")
            return pidBloq
        }

        val pid = contadorPid.incrementAndGet()
        registrarSaidaNaAba(appCtx, abaId, "[PID $pid] Iniciado em segundo plano: $nomeTarefa")

        val job = daemonScope.launch {
            try {
                withTimeout(TIMEOUT_MS) {
                    blocoExecucao { linha -> registrarSaidaNaAba(appCtx, abaId, linha) }
                }
                processosAtivos[pid]?.status = "CONCLUIDO"
                registrarSaidaNaAba(appCtx, abaId, "[PID $pid] Concluido.")
            } catch (_: CancellationException) {
                processosAtivos[pid]?.status = "INTERROMPIDO"
                registrarSaidaNaAba(appCtx, abaId, "[PID $pid] Encerrado.")
            } catch (_: kotlinx.coroutines.TimeoutCancellationException) {
                processosAtivos[pid]?.status = "TIMEOUT"
                registrarSaidaNaAba(appCtx, abaId, "[PID $pid] Timeout de seguranca (10min). Encerrado.")
            } catch (e: Exception) {
                processosAtivos[pid]?.status = "ERRO"
                registrarSaidaNaAba(appCtx, abaId, "[PID $pid] Falha: ${e.message.orEmpty().take(160)}")
            } finally {
                salvarEstadoSessoesEmDisco(appCtx)
            }
        }

        processosAtivos[pid] = SubProcessoVivo(pid, abaId, nomeTarefa, System.currentTimeMillis(), "RODANDO", job)
        return pid
    }

    fun registrarSaidaNaAba(context: Context, abaId: Int, linha: String) {
        val sb = logsPorAba.getOrPut(abaId) { StringBuilder() }
        synchronized(sb) {
            sb.appendLine(linha)
            if (sb.length > 25_000) sb.delete(0, sb.length - 20_000)
        }
        val snapshot = sb.toString()
        try { onAtualizacaoTerminalLive?.invoke(abaId, snapshot) } catch (_: Exception) {}
        salvarEstadoSessoesEmDisco(context.applicationContext)
    }

    fun obterLogAba(context: Context, abaId: Int): String {
        if (logsPorAba.isEmpty()) carregarEstadoSessoesDoDisco(context)
        return logsPorAba[abaId]?.toString() ?: "Copilot CLI pronto. Digite um comando ou /ajuda.\n"
    }

    /** /ps estilo PC. */
    fun listarSubProcessosVivos(): String {
        if (processosAtivos.isEmpty()) return "Nenhum sub-processo em execucao."
        return processosAtivos.values.sortedBy { it.pidVirtual }.joinToString("\n") { p ->
            val segs = (System.currentTimeMillis() - p.inicioMs) / 1000
            "PID ${p.pidVirtual} | Aba #${p.abaId} | ${p.status} (${segs}s) | ${p.nomeTarefa}"
        }
    }

    /** /kill <pid>. */
    fun encerrarSubProcesso(pid: Int): Boolean {
        val proc = processosAtivos[pid] ?: return false
        try { proc.job.cancel() } catch (_: Exception) {}
        proc.status = "INTERROMPIDO"
        processosAtivos.remove(pid)
        return true
    }

    /** TRAVA: /kill all. */
    fun encerrarTodosSubProcessos(context: Context) {
        processosAtivos.values.forEach { try { it.job.cancel() } catch (_: Exception) {} }
        processosAtivos.clear()
        salvarEstadoSessoesEmDisco(context.applicationContext)
    }

    fun salvarEstadoSessoesEmDisco(context: Context) {
        try {
            val arr = JSONArray()
            logsPorAba.forEach { (id, sb) ->
                arr.put(JSONObject().apply { put("aba_id", id); put("log", sb.toString().takeLast(12_000)) })
            }
            File(context.filesDir, "terminal_sessions_persist.json").writeText(arr.toString(), Charsets.UTF_8)
        } catch (_: Exception) {}
    }

    fun carregarEstadoSessoesDoDisco(context: Context) {
        try {
            val file = File(context.filesDir, "terminal_sessions_persist.json")
            if (!file.exists()) return
            val arr = JSONArray(file.readText(Charsets.UTF_8))
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                logsPorAba[obj.getInt("aba_id")] = StringBuilder(obj.optString("log"))
            }
        } catch (_: Exception) {}
    }
}
