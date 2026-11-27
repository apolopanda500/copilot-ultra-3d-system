package com.seuprojeto.copilot.automation.engine

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.os.Build
import android.graphics.Path

/**
 * Agente Autonomo de Fluxo em Tela (Screen-Action Loop).
 * Guarda de seguranca absoluta: Modo LIVRE nunca toca na tela sozinho.
 * A analise de tela deve ser provida pela camada chamadora (ML Kit / radar).
 */
object ScreenActionAgent {

    /** Executa fluxo assistido somente fora do modo LIVRE. */
    fun modoPermiteExecucao(modoAtual: String): Boolean =
        !modoAtual.equals("LIVRE", ignoreCase = true)

    /** Dispara um toque fisico seguro via AccessibilityService (bloqueado no modo LIVRE). */
    fun tocarCoordenadaSegura(
        service: AccessibilityService?,
        modoAtual: String,
        x: Float,
        y: Float
    ): Boolean {
        if (!modoPermiteExecucao(modoAtual)) return false
        if (service == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false
        if (!com.seuprojeto.copilot.CopilotInteractionGuard.podeAgirNaTela(service.applicationContext)) return false

        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0L, 60L))
            .build()

        return service.dispatchGesture(gesture, null, null)
    }
}
