/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */

package com.seuprojeto.copilot

enum class CopilotMode { NORMAL, ULTRA_SECRET }

object CopilotCoreState {
    private var _currentMode: CopilotMode = CopilotMode.NORMAL
    var isSystemPaused: Boolean = false

    private var modeListener: ((CopilotMode) -> Unit)? = null

    var currentMode: CopilotMode
        get() = _currentMode
        set(v) {
            if (_currentMode == v) return
            _currentMode = v
            // Persistência unificada: UI lê modoUltra de prefs
            CopilotSettings.modoUltra = (v == CopilotMode.ULTRA_SECRET)
            modeListener?.invoke(v)
        }

    fun registerModeListener(l: (CopilotMode) -> Unit) {
        modeListener = l
    }

    fun unregisterModeListener() {
        modeListener = null
    }

    fun toggleUltraSecretMode(onChanged: (CopilotMode) -> Unit) {
        isSystemPaused = false
        currentMode = if (_currentMode == CopilotMode.NORMAL) CopilotMode.ULTRA_SECRET else CopilotMode.NORMAL
        onChanged(currentMode)
    }
}
