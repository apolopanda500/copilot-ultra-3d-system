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
    var currentMode: CopilotMode = CopilotMode.NORMAL
    var isSystemPaused: Boolean = false
    fun toggleUltraSecretMode(onChanged: (CopilotMode) -> Unit) {
        isSystemPaused = false
        currentMode = if (currentMode == CopilotMode.NORMAL) CopilotMode.ULTRA_SECRET else CopilotMode.NORMAL
        onChanged(currentMode)
    }
}