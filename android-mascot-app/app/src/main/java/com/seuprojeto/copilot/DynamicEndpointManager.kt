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
import com.seuprojeto.copilot.BuildConfig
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
    // Lê copilot.hub.url de local.properties (ou HC_CLOUD_HUB_URL do ambiente);
    // sem nenhuma constante configurada, cai no Render default.
    // O token NAO fica no codigo: vem do BuildConfig (local.properties / env var).
    private val DEFAULT_URL: String get() = BuildConfig.CLOUD_HUB_URL.ifBlank { "https://copilot-ultra-3d-hub.onrender.com" }
    private val DEFAULT_TOKEN: String get() = BuildConfig.CLOUD_HUB_TOKEN

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // Endpoints mortos/placeholder que podem ter ficado salvos por versoes antigas.
    private fun urlSaneada(bruta: String?): String {
        val v = bruta?.trim().orEmpty()
        val obsoleta = v.isEmpty() || v.contains("koyeb.app") || v.contains("SEU_USUARIO") ||
            v.contains("copilot-ultra-3d-system.")
        return if (obsoleta) DEFAULT_URL else v
    }

    private fun tokenSaneado(bruto: String?): String {
        val v = bruto?.trim().orEmpty()
        return if (v.isEmpty() || v == "TOKEN_SECRETO_123") DEFAULT_TOKEN else v
    }

    /** Reescreve os padroes uma vez, para a tela de Ajustes ja exibir os valores corretos. */
    fun aplicarPadroes(ctx: Context) {
        val p = prefs(ctx)
        val url = urlSaneada(p.getString("url", null))
        val token = tokenSaneado(p.getString("token", null))
        if (p.getString("url", null) != url || p.getString("token", null) != token) {
            p.edit().putString("url", url).putString("token", token).apply()
        }
    }

    fun getUrl(ctx: Context): String = urlSaneada(prefs(ctx).getString("url", null))

    fun getToken(ctx: Context): String = tokenSaneado(prefs(ctx).getString("token", null))

    // Sincroniza o endpoint ativo da nuvem de forma segura (nunca derruba o serviço)
    fun syncFromCloud(ctx: Context) {
        aplicarPadroes(ctx)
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
