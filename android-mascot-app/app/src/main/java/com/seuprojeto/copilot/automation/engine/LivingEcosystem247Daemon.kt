package com.seuprojeto.copilot.automation.engine

import android.content.Context
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import com.seuprojeto.copilot.data.memory.CloudProgressSyncEngine
import com.seuprojeto.copilot.domain.rpg.MasterProgressionSystem
import com.seuprojeto.copilot.domain.rpg.ProgressionMissionsAndPlansEngine
import kotlinx.coroutines.*
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar

object LivingEcosystem247Daemon {

    private const val PREFS = "copilot_vital_cycles_v12"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var daemonJob: Job? = null

    @Volatile var energiaVital: Int = 100
        private set
    @Volatile var geracaoAtual: Int = 1
        private set
    @Volatile var estadoCicloAtual: String = "Ativo & Sincronizado"
        private set

    fun iniciarEcossistema247(context: Context) {
        val appCtx = context.applicationContext
        if (CopilotMasterStopController.foiParadoManualmente(appCtx)) return
        if (daemonJob?.isActive == true) return
        val prefs = appCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        energiaVital = prefs.getInt("energia_vital", 100)
        geracaoAtual = prefs.getInt("geracao_atual", 1)

        daemonJob = scope.launch {
            var ticksMinuto = 0
            while (isActive && !CopilotMasterStopController.foiParadoManualmente(appCtx)) {
                val intervaloMs = if (NotificationAndBatteryOptimizer.modoEconomiaAtivo) 60_000L else 30_000L
                delay(intervaloMs)
                if (CopilotMasterStopController.foiParadoManualmente(appCtx)) break
                ticksMinuto++
                try { atualizarCicloVitalERegeneracao(appCtx) } catch (_: Exception) {}
                try { BrazilianTemporalChronosEngine.verificarViradaDeCiclosBrasil(appCtx) } catch (_: Exception) {}
                try { AutonomousSoulAndStorageGuard.executarPulsoAlmaEAutoLimpeza(appCtx) } catch (_: Exception) {}
                try { pulsarConexaoOnlineHub() } catch (_: Exception) {}
                if (ticksMinuto % 10 == 0) {
                    try { executarCicloTrabalhoEAprendizado(appCtx) } catch (_: Exception) {}
                }
                if (ticksMinuto % 60 == 0) {
                    try { CloudProgressSyncEngine.autoSyncSilenciosoSeNecessario(appCtx) } catch (_: Exception) {}
                }
            }
        }
    }

    private fun atualizarCicloVitalERegeneracao(context: Context) {
        val hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val regeneracao = when {
            NotificationAndBatteryOptimizer.modoEconomiaAtivo -> 4
            hora in 0..6 -> 5
            else -> 2
        }
        energiaVital = (energiaVital + regeneracao).coerceIn(10, 100)
        val nivel = try { MasterProgressionSystem.obterNivel(context) } catch (_: Exception) { 1 }
        val novaGeracao = (nivel / 10) + 1
        if (novaGeracao > geracaoAtual) {
            geracaoAtual = novaGeracao
            CentralEventHub.registrar(CategoriaEvento.SOCIAL_RPG, "Renascimento & Legado", "Geração $geracaoAtual alcançada mantendo XP e aprendizados!")
        }
        estadoCicloAtual = when (hora) {
            in 6..11 -> "Manhã • Foco & Mercado ($energiaVital%)"
            in 12..17 -> "Tarde • Produção & Código ($energiaVital%)"
            in 18..22 -> "Noite • Revisão & Aprendizado ($energiaVital%)"
            else -> "Madrugada • Regeneração & Vigília ($energiaVital%)"
        }
        prefs.edit().putInt("energia_vital", energiaVital).putInt("geracao_atual", geracaoAtual).apply()
    }

    private fun pulsarConexaoOnlineHub() {
        try {
            val baseUrl = UnifiedEcosystemRouter.URL_HUB_PRODUCAO.trimEnd('/')
            val conn = (URL("$baseUrl/health").openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
            }
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {}
    }

    private suspend fun executarCicloTrabalhoEAprendizado(context: Context) {
        try { DailyAutoUpdaterAndHardwareMonitor.sincronizarCatalogoDiarioSeNecessario(context) } catch (_: Exception) {}
        try { ProgressionMissionsAndPlansEngine.registrarProgressoMissaoReal(context, "D_ATIVO", 5) } catch (_: Exception) {}
        try { BackgroundLivingAndXpEngine.registrarAprendizadoDiarioReal(context, "Ciclo autônomo 24/7: catálogo, memória e pulso verificados.") } catch (_: Exception) {}
    }

    fun encerrar() {
        daemonJob?.cancel()
        daemonJob = null
    }
}
