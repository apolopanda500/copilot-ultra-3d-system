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