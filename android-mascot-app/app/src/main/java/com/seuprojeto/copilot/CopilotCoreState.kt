/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Estado Central — 10/10)
 * ============================================================================
 */

package com.seuprojeto.copilot

enum class CopilotMode { NORMAL, ULTRA_SECRET }

object CopilotCoreState {

    @Volatile
    var isSystemPaused: Boolean = false

    @Volatile
    private var modeListener: ((CopilotMode) -> Unit)? = null

    var currentMode: CopilotMode
        get() = CopilotMode.NORMAL
        set(_) {
            CopilotSettings.modoUltra = false
            modeListener?.invoke(CopilotMode.NORMAL)
        }

    fun registerModeListener(l: (CopilotMode) -> Unit) {
        modeListener = l
    }

    fun unregisterModeListener() {
        modeListener = null
    }

    fun toggleUltraSecretMode(onChanged: (CopilotMode) -> Unit) {
        isSystemPaused = false
        CopilotSettings.modoUltra = false
        onChanged(CopilotMode.NORMAL)
    }
}
