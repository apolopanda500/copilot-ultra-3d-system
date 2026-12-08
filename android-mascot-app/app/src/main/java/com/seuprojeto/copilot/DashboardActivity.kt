/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Dashboard Executivo — 10/10)
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.app.Activity
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.ScrollView
import com.seuprojeto.copilot.ui.design.AppGlobalThemeEngine
import java.util.Locale

class DashboardActivity : Activity() {

    private lateinit var rootContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tema = AppGlobalThemeEngine.obterTemaAtual(this)
        val scroll = ScrollView(this).apply {
            setBackgroundColor(tema.bgRoot())
        }
        val pad = CopilotDesignSystem.dp(this, 14)
        rootContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        scroll.addView(rootContainer)
        setContentView(scroll)
        renderizarDashboard()
    }

    override fun onResume() {
        super.onResume()
        renderizarDashboard()
    }

    private fun renderizarDashboard() {
        if (!::rootContainer.isInitialized) return
        rootContainer.removeAllViews()

        val stats = MascotGamerProgression.getStats(this)
        val nivelBat = AdaptiveBatteryGovernor.getBatteryLevel(this)
        val fpsAlvo = MascotOverlayService.instance?.getCurrentTargetFps() ?: 60f

        val card = CopilotDesignSystem.createCard(this)
        card.addView(CopilotDesignSystem.createSectionTitle(this, "Dashboard Copilot"))
        card.addView(
            CopilotDesignSystem.createStructuredTable(
                this,
                listOf(
                    "Indicador" to "Valor Atual",
                    "Nível & XP" to "Nível ${stats.level} · ${stats.currentXp}/${stats.xpToNextLevel} XP",
                    "Patente" to stats.rankTitle,
                    "Bateria" to if (nivelBat >= 0) "$nivelBat%" else "N/D",
                    "FPS Alvo 3D" to String.format(Locale.US, "%.0f FPS", fpsAlvo)
                )
            )
        )
        rootContainer.addView(card)
        rootContainer.addView(
            CopilotDesignSystem.createGhostButton(this, "Fechar") { finish() }
        )
    }
}
