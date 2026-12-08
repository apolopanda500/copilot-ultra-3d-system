/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Comportamento do Mascote — 10/10)
 * ============================================================================
 * Decide estado com base na presença humana e horário oficial de Brasília,
 * consultando clima de forma assíncrona em Dispatchers.IO com cache de 30 min.
 * ============================================================================
 */
package com.seuprojeto.copilot

import android.content.Context
import android.os.SystemClock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.TimeZone

enum class EstadoMascote { QUIETO, PASSEAR, INTERAGIR, DORMIR }

object ComportamentoMascote {

    private val TZ_BR = TimeZone.getTimeZone("America/Sao_Paulo")
    private const val CACHE_CLIMA_MS = 30L * 60L * 1000L

    @Volatile private var ultimoClimaResumo: ClimaTempo.Resumo? = null
    @Volatile private var ultimoClimaElapsedMs: Long = 0L

    fun decidir(ctx: Context): EstadoMascote {
        val s = HumanIdleWatcher.segundosSemHumano()
        val hora = Calendar.getInstance(TZ_BR).get(Calendar.HOUR_OF_DAY)
        // Noite e início da manhã (22h–07h59): repouso silencioso
        if (hora >= 22 || hora < 8) return EstadoMascote.DORMIR
        // Humano ativo (< 60s): quieto para não atrapalhar
        if (s < 60) return EstadoMascote.QUIETO
        // Ocioso entre 1 min e 30 min: passear discretamente
        if (s < 1800) return EstadoMascote.PASSEAR
        // Ocioso > 30 min: interagir com contexto útil
        return EstadoMascote.INTERAGIR
    }

    suspend fun frase(ctx: Context, estado: EstadoMascote): String = when (estado) {
        EstadoMascote.QUIETO -> "Shh… estou quieto."
        EstadoMascote.PASSEAR -> "Vou dar uma volta pela tela."
        EstadoMascote.INTERAGIR -> {
            val clima = obterClimaComCache()
            if (clima != null) ClimaTempo.dicaSaida(clima) else "Tudo calmo por aqui."
        }
        EstadoMascote.DORMIR -> "Boa noite. Descansando."
    }

    private suspend fun obterClimaComCache(): ClimaTempo.Resumo? {
        val agora = SystemClock.elapsedRealtime()
        val cache = ultimoClimaResumo
        if (cache != null && (agora - ultimoClimaElapsedMs) < CACHE_CLIMA_MS) {
            return cache
        }
        return withContext(Dispatchers.IO) {
            ClimaTempo.buscar()?.also { novo ->
                ultimoClimaResumo = novo
                ultimoClimaElapsedMs = SystemClock.elapsedRealtime()
            }
        }
    }
}
