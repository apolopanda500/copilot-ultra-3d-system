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
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException

object DynamicEndpointManager {
    private const val PREFS = "copilot_cloud_prefs"

    // URL do Gist privado que publica o endpoint ativo.
    // Troque por uma URL completa (com scheme https://) ou deixe a constante vazia para desativar a descoberta.
    private const val GIST_RAW_URL = "https://raw.githubusercontent.com/SEU_USUARIO/SEU_GIST_ID/raw/config.json"

    // Fallback sempre válido (o servidor local/nuvem). Nunca vazio e sempre com scheme.
    private const val DEFAULT_URL = "https://copilot-ultra-3d-system.koyeb.app"
    private const val DEFAULT_TOKEN = "TOKEN_SECRETO_123"

    fun getUrl(ctx: Context): String =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("url", DEFAULT_URL)!!

    fun getToken(ctx: Context): String =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("token", DEFAULT_TOKEN)!!

    // Sincroniza o endpoint ativo da nuvem de forma segura (nunca derruba o serviço)
    fun syncFromCloud(ctx: Context) {
        if (GIST_RAW_URL.isBlank()) return
        try {
            val client = OkHttpClient()
            val request = Request.Builder().url(GIST_RAW_URL).build()
            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    // Sem rede ou URL inválida: mantém o fallback silenciosamente
                }

                override fun onResponse(call: Call, response: Response) {
                    response.use { resp ->
                        try {
                            if (!resp.isSuccessful) return@use
                            val body = resp.body?.string() ?: return@use
                            val json = JSONObject(body)
                            val hubUrl = json.optString("hub_url", getUrl(ctx))
                            val apiToken = json.optString("api_token", getToken(ctx))
                            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                                .putString("url", hubUrl)
                                .putString("token", apiToken)
                                .apply()
                        } catch (_: Exception) {
                            // JSON inválido: ignora, mantém o atual
                        }
                    }
                }
            })
        } catch (_: Exception) {
            // URL malformada: nunca derruba o serviço
        }
    }
}
