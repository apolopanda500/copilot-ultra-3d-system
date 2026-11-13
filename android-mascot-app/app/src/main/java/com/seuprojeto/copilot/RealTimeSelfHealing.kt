/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Auto-Cura & Telemetria em Tempo Real)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */
package com.seuprojeto.copilot

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException

object RealTimeSelfHealing {

    // Instala o crash handler global: reporta o erro para o hub na nuvem e tenta reviver o mascote.
    fun installGlobalCrashShield(context: Context) {
        val appCtx = context.applicationContext
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()

        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val stackTrace = throwable.stackTraceToString().take(2000)

            reportErrorToCloud(appCtx, thread.name, stackTrace)

            if (!CopilotCoreState.isSystemPaused) {
                Handler(Looper.getMainLooper()).postDelayed({
                    val intent = Intent(appCtx, MascotOverlayService::class.java)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        appCtx.startForegroundService(intent)
                    } else {
                        appCtx.startService(intent)
                    }
                }, 800L)
            }

            previousHandler?.uncaughtException(thread, throwable)
        }
    }

    private fun reportErrorToCloud(context: Context, threadName: String, trace: String) {
        try {
            val url = "${DynamicEndpointManager.getUrl(context)}/neural/auto-heal"
            val token = DynamicEndpointManager.getToken(context)
            val json = JSONObject().apply {
                put("origem", "ANDROID_RUNTIME")
                put("thread", threadName)
                put("erro", trace)
            }
            val req = Request.Builder()
                .url(url)
                .addHeader("x-token", token)
                .post(json.toString().toRequestBody("application/json".toMediaType()))
                .build()

            OkHttpClient().newCall(req).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {}
                override fun onResponse(call: Call, response: Response) {
                    response.close()
                }
            })
        } catch (_: Exception) {
            // Sem rede ou endpoint indisponivel: nao derruba o app
        }
    }
}
