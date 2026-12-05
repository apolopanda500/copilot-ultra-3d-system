package com.seuprojeto.copilot.automation.engine

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Agendador recorrente REAL do Terminal: executa um comando de shell no kernel
 * Android a cada N segundos (ex.: /cron 10 /sh uptime) e devolve cada saída ao
 * visor. /cron stop encerra. Sobrevive à ida para segundo plano/PiP enquanto o
 * processo do app estiver vivo.
 */
object RecurringShellScheduler {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var job: Job? = null

    @Volatile var ativo: Boolean = false
        private set
    @Volatile var intervaloAtual: Int = 0
        private set
    @Volatile var comandoAtual: String = ""
        private set
    @Volatile var ciclos: Int = 0
        private set

    fun iniciar(context: Context, intervaloSeg: Int, comando: String, onLinha: (String) -> Unit) {
        parar()
        val ctx = context.applicationContext
        val intervalo = intervaloSeg.coerceIn(1, 3600)
        // Aceita "/sh uptime" ou "uptime": dentro do agendador roda no shell nativo.
        val comandoLimpo = comando.trim()
            .removePrefix("/sh ").removePrefix("/shell ")
            .ifBlank { comando.trim() }
        ativo = true
        intervaloAtual = intervalo
        comandoAtual = comandoLimpo
        ciclos = 0
        job = scope.launch {
            var n = 0
            while (isActive && ativo) {
                n++
                ciclos = n
                val saida = RealShellExecutionEngine.executar(ctx, comandoLimpo)
                // Primeiras linhas úteis da saída (sem o cabeçalho longo).
                val corpo = saida.lines()
                    .dropWhile { !it.startsWith("────") && !it.startsWith("⚡") }
                    .dropWhile { it.startsWith("────") }
                    .filter { it.isNotBlank() }
                    .take(6)
                    .joinToString(" ")
                val resumo = if (corpo.isBlank()) "(sem saída)" else corpo
                withContext(Dispatchers.Main) { onLinha("⏱️ [cron $n · ${intervalo}s] $resumo") }
                delay(intervalo * 1000L)
            }
        }
    }

    fun parar(): Boolean {
        val estava = ativo
        ativo = false
        job?.cancel()
        job = null
        return estava
    }
}
