package com.seuprojeto.copilot.automation.engine

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Detector real de internet viva + IA online prioritária.
 *
 * Verifica em tempo real se há Wi-Fi, Dados Móveis (4G/5G) ou Ethernet ativos.
 * Só aciona o cérebro offline quando realmente não há conexão ou quando TODAS
 * as rotas online falharam.
 */
object SmartConnectivityBrain {

    /** Verifica em tempo real se o aparelho está conectado via Wi-Fi, Rede Móvel (4G/5G) ou Ethernet. */
    fun temInternetAtivaNoAparelho(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val redeAtiva = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(redeAtiva) ?: return false

        val temTransporte = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)

        return temTransporte && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    /**
     * Consulta a IA online sempre que houver Wi-Fi ou Rede Móvel.
     * Só recorre ao motor offline se não houver conexão ou se todas as rotas online falharem.
     */
    suspend fun consultarComPrioridadeOnline(
        context: Context,
        prompt: String,
        contextoSistema: String,
        executarOfflineQuandoPreciso: suspend (String, String) -> String
    ): String = withContext(Dispatchers.IO) {
        if (temInternetAtivaNoAparelho(context)) {
            // Primeira tentativa com timeout generoso para redes móveis (12s)
            val respostaOnline = chamarIaOnlineGratuita(prompt, contextoSistema, timeoutMs = 12_000)
            if (!respostaOnline.isNullOrBlank()) {
                return@withContext respostaOnline
            }

            // Segunda tentativa rápida antes de assumir queda de internet
            val segundaTentativa = chamarIaOnlineGratuita(prompt, contextoSistema, timeoutMs = 10_000)
            if (!segundaTentativa.isNullOrBlank()) {
                return@withContext segundaTentativa
            }
        }

        // Aciona inteligência offline SOMENTE quando estiver realmente sem internet
        return@withContext executarOfflineQuandoPreciso(prompt, contextoSistema)
    }

    /** Rota gratuita (compatível com OpenAI): Pollinations.ai chat/completions. */
    private fun chamarIaOnlineGratuita(prompt: String, contexto: String, timeoutMs: Int): String? {
        return try {
            val url = URL("https://gen.pollinations.ai/v1/chat/completions")
            val body = JSONObject().apply {
                put("model", "openai")
                put("temperature", 0.7)
                put("max_tokens", 120)
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", "Você é o mascote-copiloto do aparelho. Responda em português, natural e direto, em 1 frase curta. Contexto: $contexto")
                    })
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", prompt)
                    })
                })
            }.toString()

            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("User-Agent", "CopilotUltra3D/10.0")
            }

            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }

            if (conn.responseCode in 200..299) {
                val resp = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }.trim()
                val json = JSONObject(resp)
                json.optJSONArray("choices")
                    ?.optJSONObject(0)
                    ?.optJSONObject("message")
                    ?.optString("content")
                    ?.trim()
                    ?.takeIf { it.isNotBlank() }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }
}
