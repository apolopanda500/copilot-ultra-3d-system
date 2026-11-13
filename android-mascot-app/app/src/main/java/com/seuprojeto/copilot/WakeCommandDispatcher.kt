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

import android.content.Context
import android.content.Intent
import android.net.Uri

object WakeCommandDispatcher {

    fun dispatch(
        context: Context,
        comando: String,
        voiceEngine: SmartAudioCopilotEngine,
        onSendToCloud: (String) -> Unit
    ) {
        val cmd = comando.lowercase(java.util.Locale("pt", "BR"))

        // 1. "mascote ativar" / "acordar" / "liberar" -> sai da borda
        if (cmd.contains("ativar") || cmd.contains("acordar") || cmd.contains("liberar")) {
            MascotOverlayService.instance?.wakeUpAndRoam()
            voiceEngine.speak("Estou pronto. Pode falar.")
            return
        }

        // 2. "mascote descansar" / "estacionar" / "parar" -> vai para a borda
        if (cmd.contains("descansar") || cmd.contains("estacionar") || cmd.contains("parar")) {
            MascotOverlayService.instance?.dockToEdge()
            voiceEngine.speak("Estacionado na borda.")
            return
        }

        // 3. "mascote abrir [app]" -> abre YouTube, WhatsApp, Instagram, MT5, Chrome
        if (cmd.startsWith("abrir ")) {
            val appName = cmd.removePrefix("abrir ").trim()
            if (launchAppByName(context, appName)) {
                voiceEngine.speak("Abrindo $appName.")
                return
            }
        }

        // 4. Qualquer outro comando -> acorda e envia para o Cérebro MCP na nuvem
        MascotOverlayService.instance?.wakeUpAndRoam()
        onSendToCloud(cmd)
    }

    private fun launchAppByName(context: Context, name: String): Boolean {
        val packageMap = mapOf(
            "youtube" to "com.google.android.youtube",
            "whatsapp" to "com.whatsapp",
            "instagram" to "com.instagram.android",
            "tiktok" to "com.zhiliaoapp.musically",
            "chrome" to "com.android.chrome",
            "navegador" to "com.android.chrome",
            "metatrader" to "net.metaquotes.metatrader5",
            "mt5" to "net.metaquotes.metatrader5"
        )

        val pkg = packageMap.entries.firstOrNull { name.contains(it.key) }?.value
        try {
            if (pkg != null) {
                val launchIntent = context.packageManager.getLaunchIntentForPackage(pkg)
                if (launchIntent != null) {
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(launchIntent)
                    return true
                }
            }
            if (name.contains("youtube")) {
                // Fallback: abre YouTube no navegador
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://youtube.com")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(webIntent)
                return true
            }
        } catch (_: Exception) {
        }
        return false
    }
}
