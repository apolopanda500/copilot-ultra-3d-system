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
        get() = CopilotMode.NORMAL
        set(_) {
            _currentMode = CopilotMode.NORMAL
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
        _currentMode = CopilotMode.NORMAL
        CopilotSettings.modoUltra = false
        onChanged(CopilotMode.NORMAL)
    }
}
