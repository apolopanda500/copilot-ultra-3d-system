package com.seuprojeto.copilot.automation.engine

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class StatusContextoAgente(
    val modeloAtivo: String,
    val tokensUsados: Int,
    val limiteContexto: Int,
    val percentualUso: Int
)

object FreeModels2026Router {

    private const val PREFS = "copilot_free_models_2026"
    private const val LIMITE_TOKENS_PADRAO = 128_000

    /** Cadeias de modelos gratuitos por provedor. A variante escolhe qual modelo usar. */
    private val MODELOS_OPENROUTER = listOf(
        "qwen/qwen-2.5-coder-32b-instruct:free" to "OpenRouter · Qwen-Coder-32B (Free)",
        "deepseek/deepseek-chat-v3-0324:free" to "OpenRouter · DeepSeek-V3 (Free)",
        "meta-llama/llama-3.3-70b-instruct:free" to "OpenRouter · Llama-3.3-70B (Free)",
        "google/gemma-3-27b-it:free" to "OpenRouter · Gemma-3-27B (Free)",
        "mistralai/mistral-small-3.2-24b-instruct:free" to "OpenRouter · Mistral-Small-3.2 (Free)"
    )
    private val MODELOS_GROQ = listOf(
        "llama-3.3-70b-versatile" to "Groq · Llama-3.3-70B (Free)",
        "llama-3.1-8b-instant" to "Groq · Llama-3.1-8B (Free)",
        "qwen/qwen3-32b" to "Groq · Qwen3-32B (Free)",
        "deepseek-r1-distill-llama-70b" to "Groq · DeepSeek-R1-70B (Free)"
    )
    private val MODELOS_CEREBRAS = listOf(
        "llama3.1-70b" to "Cerebras · Llama-3.1-70B (Free)",
        "llama3.1-8b" to "Cerebras · Llama-3.1-8B (Free)"
    )

    private fun escolher(lista: List<Pair<String, String>>, variante: Int): Pair<String, String> =
        lista[Math.floorMod(variante, lista.size)]

    @Volatile
    var statusAtual = StatusContextoAgente("Pollinations-Coder (Grátis)", 0, LIMITE_TOKENS_PADRAO, 0)
        private set

    fun salvarChavesOpcionaisGratuitas(
        context: Context,
        openRouterKey: String = "",
        groqKey: String = "",
        geminiKey: String = "",
        cerebrasKey: String = "",
        huggingfaceKey: String = "",
        githubToken: String = "",
        mistralKey: String = ""
    ) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().apply {
            if (openRouterKey.isNotBlank()) putString("key_openrouter", openRouterKey.trim())
            if (groqKey.isNotBlank()) putString("key_groq", groqKey.trim())
            if (geminiKey.isNotBlank()) putString("key_gemini", geminiKey.trim())
            if (cerebrasKey.isNotBlank()) putString("key_cerebras", cerebrasKey.trim())
            if (huggingfaceKey.isNotBlank()) putString("key_huggingface", huggingfaceKey.trim())
            if (githubToken.isNotBlank()) putString("key_github", githubToken.trim())
            if (mistralKey.isNotBlank()) putString("key_mistral", mistralKey.trim())
            apply()
        }
    }

    suspend fun gerarCodigoOuResposta(
        context: Context,
        systemPrompt: String,
        userPrompt: String,
        variante: Int = 0
    ): String = withContext(Dispatchers.IO) {
        // Delega para o cerebro unificado (GeminiBrainCloneEngine) que usa o System Prompt mestre
        // e rotas gratuitas com fallback automatico (Gemini -> Groq -> OpenRouter -> Pollinations).
        val respostaClone = try {
            GeminiBrainCloneEngine.pensarEResponderGratis(context, userPrompt)
        } catch (_: Exception) { "" }
        if (respostaClone.isNotBlank() && !respostaClone.startsWith("⚠️") && !respostaClone.startsWith("Os servidores")) {
            return@withContext respostaClone
        }

        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val tokensEstimadosEntrada = ((systemPrompt.length + userPrompt.length) / 4).coerceAtLeast(1)

        val orKey = prefs.getString("key_openrouter", "") ?: ""
        if (orKey.isNotBlank()) {
            val (modeloOr, nomeOr) = escolher(MODELOS_OPENROUTER, variante)
            comRetry {
                chamarOpenAiCompatible(
                    endpoint = "https://openrouter.ai/api/v1/chat/completions",
                    apiKey = orKey,
                    model = modeloOr,
                    nomeExibicao = nomeOr,
                    system = systemPrompt,
                    user = userPrompt,
                    tokensEntrada = tokensEstimadosEntrada
                )
            }?.let { return@withContext it }
        }

        val groqKey = prefs.getString("key_groq", "") ?: ""
        if (groqKey.isNotBlank()) {
            val (modeloGroq, nomeGroq) = escolher(MODELOS_GROQ, variante)
            comRetry {
                chamarOpenAiCompatible(
                    endpoint = "https://api.groq.com/openai/v1/chat/completions",
                    apiKey = groqKey,
                    model = modeloGroq,
                    nomeExibicao = nomeGroq,
                    system = systemPrompt,
                    user = userPrompt,
                    tokensEntrada = tokensEstimadosEntrada
                )
            }?.let { return@withContext it }
        }

        val cerebrasKey = prefs.getString("key_cerebras", "") ?: ""
        if (cerebrasKey.isNotBlank()) {
            val (modeloCer, nomeCer) = escolher(MODELOS_CEREBRAS, variante)
            comRetry {
                chamarOpenAiCompatible(
                    endpoint = "https://api.cerebras.ai/v1/chat/completions",
                    apiKey = cerebrasKey,
                    model = modeloCer,
                    nomeExibicao = nomeCer,
                    system = systemPrompt,
                    user = userPrompt,
                    tokensEntrada = tokensEstimadosEntrada
                )
            }?.let { return@withContext it }
        }

        val mistralKey = prefs.getString("key_mistral", "") ?: ""
        if (mistralKey.isNotBlank()) {
            comRetry {
                chamarOpenAiCompatible(
                    endpoint = "https://api.mistral.ai/v1/chat/completions",
                    apiKey = mistralKey,
                    model = "mistral-small-latest",
                    nomeExibicao = "Mistral · Small (Free Tier)",
                    system = systemPrompt,
                    user = userPrompt,
                    tokensEntrada = tokensEstimadosEntrada
                )
            }?.let { return@withContext it }
        }

val geminiKey = prefs.getString("key_gemini", "") ?: ""
        if (geminiKey.isNotBlank()) {
            comRetry { chamarGeminiGratuito(geminiKey, systemPrompt, userPrompt, tokensEstimadosEntrada) }
                ?.let { return@withContext it }
        }

        comRetry { chamarPollinationsSemChave(systemPrompt, userPrompt, tokensEstimadosEntrada) }
            ?: "Sem resposta dos provedores gratuitos no momento. Verifique sua conexão."
    }

    /** Uma nova tentativa automática quando a chamada gratuita oscila (timeout/rede). */
    private fun <T> comRetry(bloco: () -> T?): T? {
        bloco()?.let { return it }
        try { Thread.sleep(400L) } catch (_: InterruptedException) { Thread.currentThread().interrupt() }
        return bloco()
    }

    /**
     * Matriz de saúde das rotas gratuitas. Mostra apenas se a chave existe,
     * nunca o valor. Usada pelo diagnóstico local sem depender de LLM.
     */
    fun matrizSaudeGratuita(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        fun estado(k: String) = if ((prefs.getString(k, "") ?: "").isNotBlank()) "chave configurada" else "sem chave"
        val st = statusAtual
        return buildString {
            appendLine("Modelo ativo: ${st.modeloAtivo} · contexto ${st.percentualUso}%")
            appendLine("- OpenRouter (:free): ${estado("key_openrouter")}")
            appendLine("- Groq (Llama 3.3 70B): ${estado("key_groq")}")
            appendLine("- Cerebras (Llama 3.1 70B): ${estado("key_cerebras")}")
            appendLine("- HuggingFace: ${estado("key_huggingface")}")
            appendLine("- Gemini 2.5 Flash: ${estado("key_gemini")}")
            appendLine("- Mistral Small: ${estado("key_mistral")}")
            appendLine("- Pollinations (zero-key): pronto (sem chave)")
            appendLine("- Cadeias: ${MODELOS_OPENROUTER.size} OpenRouter · ${MODELOS_GROQ.size} Groq · ${MODELOS_CEREBRAS.size} Cerebras")
            append("Fallback: 1 retry automático por provedor")
        }
    }


    private fun chamarOpenAiCompatible(
        endpoint: String,
        apiKey: String,
        model: String,
        nomeExibicao: String,
        system: String,
        user: String,
        tokensEntrada: Int
    ): String? {
        return try {
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 35_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Authorization", "Bearer $apiKey")
            }
            val payload = JSONObject().apply {
                put("model", model)
                put("temperature", 0.2)
                put("messages", JSONArray().apply {
                    put(JSONObject().put("role", "system").put("content", system))
                    put(JSONObject().put("role", "user").put("content", user))
                })
            }
            conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode in 200..299) {
                val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                val texto = json.getJSONArray("choices").getJSONObject(0)
                    .getJSONObject("message").getString("content").trim()
                atualizarTelemetriaTokens(nomeExibicao, tokensEntrada + (texto.length / 4))
                texto
            } else null
        } catch (_: Exception) {
            null
        }
    }

    private fun chamarGeminiGratuito(
        apiKey: String,
        system: String,
        user: String,
        tokensEntrada: Int
    ): String? {
        return try {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-lite-latest:generateContent?key=$apiKey")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 35_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
            val body = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().put("parts", JSONArray().apply {
                        put(JSONObject().put("text", "$system\n\nPedido:\n$user"))
                    }))
                })
            }
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode in 200..299) {
                val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                val texto = json.getJSONArray("candidates").getJSONObject(0)
                    .getJSONObject("content").getJSONArray("parts").getJSONObject(0)
                    .getString("text").trim()
                atualizarTelemetriaTokens("Gemini 2.5 Flash (Free)", tokensEntrada + (texto.length / 4))
                texto
            } else null
        } catch (_: Exception) {
            null
        }
    }

    private fun chamarPollinationsSemChave(system: String, user: String, tokensEntrada: Int): String? {
        return try {
            val prompt = URLEncoder.encode("$system\n\n$user", "UTF-8")
            val url = URL("https://text.pollinations.ai/$prompt")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 35_000
            }
            if (conn.responseCode in 200..299) {
                val texto = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }.trim()
                if (texto.isNotBlank() && !texto.startsWith("<")) {
                    atualizarTelemetriaTokens("Pollinations AI (Zero-Key Free)", tokensEntrada + (texto.length / 4))
                    texto
                } else null
            } else null
        } catch (_: Exception) {
            null
        }
    }

    private fun atualizarTelemetriaTokens(modelo: String, novosTokens: Int) {
        val acumulado = (statusAtual.tokensUsados + novosTokens).coerceAtMost(LIMITE_TOKENS_PADRAO)
        val pct = ((acumulado * 100.0) / LIMITE_TOKENS_PADRAO).toInt().coerceIn(0, 100)
        statusAtual = StatusContextoAgente(modelo, acumulado, LIMITE_TOKENS_PADRAO, pct)
    }

    fun resetarContextoSessao() {
        statusAtual = statusAtual.copy(tokensUsados = 0, percentualUso = 0)
    }
}
