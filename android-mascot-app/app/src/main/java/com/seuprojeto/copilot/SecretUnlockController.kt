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
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.MotionEvent
import io.github.sceneview.math.Rotation
import io.github.sceneview.math.Scale
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

class SecretUnlockController(
    private val context: Context,
    private val visualEngine: MascotVisualEngine,
    private val onProgressReaction: (step: Int, emoji: String) -> Unit,
    private val onModeUnlocked: (CopilotMode) -> Unit
) {
    private var taps = 0
    private var lastTap = 0L
    private val TAP_TIMEOUT_MS = 1400L

    private fun isInBottomLeftCorner(winX: Int, winY: Int, @Suppress("UNUSED_PARAMETER") width: Int, height: Int): Boolean {
        val dm = context.resources.displayMetrics
        val inLeft = winX <= (dm.widthPixels * 0.25)
        val inBottom = (winY + height) >= (dm.heightPixels * 0.75)
        return inLeft && inBottom
    }

    fun registerTouch(event: MotionEvent, winX: Int, winY: Int, width: Int, height: Int): Boolean {
        if (event.action != MotionEvent.ACTION_UP) return false
        if (!isInBottomLeftCorner(winX, winY, width, height)) {
            taps = 0
            return false
        }

        val now = System.currentTimeMillis()
        taps = if (now - lastTap > TAP_TIMEOUT_MS) 1 else taps + 1
        lastTap = now

        // Reacoes progressivas (4 -> 5 -> 6 -> 7 -> 8)
        when (taps) {
            4 -> {
                vibrate(60L)
                visualEngine.activeNode?.rotation = Rotation(0f, -25f, 0f)
                visualEngine.spawnEmojiReaction("4️⃣ ⚠️")
                onProgressReaction(4, "4")
            }
            5 -> {
                vibrate(90L)
                visualEngine.activeNode?.rotation = Rotation(0f, 25f, 0f)
                visualEngine.activeNode?.scale = visualEngine.scaled(1.10f)
                visualEngine.spawnEmojiReaction("5️⃣ 🔓")
                onProgressReaction(5, "5")
            }
            6 -> {
                vibrate(130L)
                visualEngine.activeNode?.rotation = Rotation(-15f, -30f, 0f)
                visualEngine.activeNode?.scale = visualEngine.scaled(1.18f)
                visualEngine.spawnEmojiReaction("6️⃣ ⚡")
                onProgressReaction(6, "6")
            }
            7 -> {
                vibrate(180L)
                visualEngine.activeNode?.rotation = Rotation(15f, 30f, 0f)
                visualEngine.activeNode?.scale = visualEngine.scaled(1.26f)
                visualEngine.spawnEmojiReaction("7️⃣ 🔥")
                onProgressReaction(7, "7")
            }
            8 -> {
                taps = 0
                vibrate(500L)
                val wasUltra = CopilotCoreState.currentMode == CopilotMode.ULTRA_SECRET
                CopilotCoreState.currentMode = if (wasUltra) CopilotMode.NORMAL else CopilotMode.ULTRA_SECRET

                // Ao selar de volta para o Modo Normal: limpa ordens pendentes na nuvem
                if (wasUltra) {
                    clearMt5PendingQueue()
                }

                visualEngine.syncSkinWithCurrentMode(CopilotCoreState.currentMode)
                visualEngine.activeNode?.scale = visualEngine.scaled(1f)
                visualEngine.spawnEmojiReaction(
                    if (CopilotCoreState.currentMode == CopilotMode.ULTRA_SECRET) "8️⃣ 👑🚀" else "8️⃣ 🛡️"
                )
                onModeUnlocked(CopilotCoreState.currentMode)
            }
        }
        return taps >= 4
    }

    private fun vibrate(ms: Long) {
        val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            manager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        vib.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    // Limpa a fila de ordens MT5 pendentes na nuvem (com autenticacao) ao selar o modo Ultra
    private fun clearMt5PendingQueue() {
        try {
            val url = "${DynamicEndpointManager.getUrl(context)}/mt5/clear"
            val req = okhttp3.Request.Builder().url(url)
                .addHeader("x-token", DynamicEndpointManager.getToken(context))
                .post(
                    "{}".toRequestBody(
                        "application/json".toMediaType()
                    )
                ).build()
            okhttp3.OkHttpClient().newCall(req).enqueue(object : okhttp3.Callback {
                override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {}
                override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                    response.close()
                }
            })
        } catch (_: Exception) {
            // Sem rede: nao bloqueia a troca de modo
        }
    }
}
