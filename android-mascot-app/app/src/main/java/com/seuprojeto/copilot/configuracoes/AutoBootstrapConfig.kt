package com.seuprojeto.copilot.configuracoes

import android.content.Context
import com.seuprojeto.copilot.CopilotSettings
import com.seuprojeto.copilot.automation.engine.AutoAppModeMatcher
import com.seuprojeto.copilot.automation.engine.DailyAutoUpdaterAndHardwareMonitor
import com.seuprojeto.copilot.automation.engine.NotificationAndBatteryOptimizer
import com.seuprojeto.copilot.GeneroMascote
import com.seuprojeto.copilot.ui.design.GenderSystemReal
import com.seuprojeto.copilot.ui.design.OutfitAndArmorRenderer
import com.seuprojeto.copilot.ui.design.TrajeMascote
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object AutoBootstrapConfig {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun aplicarTudoAutomaticamente(context: Context) {
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences("copilot_bootstrap_v12", Context.MODE_PRIVATE)

        try { CopilotSettings.vozAtiva = true } catch (_: Exception) {}
        try { NotificationAndBatteryOptimizer.inicializar(appCtx) } catch (_: Exception) {}

        if (!prefs.getBoolean("setup_inicial_concluido", false)) {
            try { GenderSystemReal.definirGeneroReal(appCtx, GeneroMascote.MASCULINO) } catch (_: Exception) {}
            try { OutfitAndArmorRenderer.equiparTrajeInstantaneo(appCtx, TrajeMascote.JAQUETA_NEON) } catch (_: Exception) {}
            try { DailyAutoUpdaterAndHardwareMonitor.alternarTemaTerminal(appCtx, "CYBER_DARK") } catch (_: Exception) {}
            prefs.edit().putBoolean("setup_inicial_concluido", true).apply()
        }

        scope.launch {
            try { AutoAppModeMatcher.sincronizarAppsAutomaticamente(appCtx) } catch (_: Exception) {}
            try { DailyAutoUpdaterAndHardwareMonitor.sincronizarCatalogoDiarioSeNecessario(appCtx) } catch (_: Exception) {}
        }
    }
}
