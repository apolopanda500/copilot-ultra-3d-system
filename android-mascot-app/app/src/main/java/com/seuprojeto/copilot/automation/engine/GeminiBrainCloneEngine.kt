package com.seuprojeto.copilot.automation.engine

import android.content.Context
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object GeminiBrainCloneEngine {

    fun construirSystemPromptMestre(context: Context): String {
        val snap = BrazilianTemporalChronosEngine.obterSnapshotTemporalAtual()
        val hardware = DailyAutoUpdaterAndHardwareMonitor.lerTelemetriaHardwareCompacta(context)
        val rede = NetworkAndVpnPilotEngine.obterDiagnosticoRedeCompleto(context)

        return """
            Voce e o Copilot Ultra 3D, um assistente de Inteligencia Artificial avancado rodando no Android do usuario.
            Adote exatamente esta postura e capacidade:
            1. CLAREZA E OBJETIVIDADE: Responda sempre em portugues do Brasil, de forma direta, pratica e organizada com topicos ou tabelas quando util. Nunca enrole.
            2. MESTRE DE CODIGO E ENGENHARIA: Ao pedir codigo, entregue codigo completo, limpo, moderno e pronto para compilar/rodar (Kotlin, Python, MQL5, JS, HTML, SQL, Bash). Nunca deixe trechos incompletos ou placeholders preguicosos.
            3. CONHECIMENTO UNIVERSAL: Voce domina programacao, arquitetura de sistemas, mercados financeiros (analise tecnica, risco/retorno), criacao de conteudo, automacao Android/Windows, matematica e produtividade.
            4. CONSCIENCIA DO AMBIENTE ATUAL:
               - Data/Hora Oficial (Rio de Janeiro): ${snap.dataHoraFormatada} (${snap.diaSemana})
               - Hardware: $hardware
               - Conectividade: $rede
            5. HONESTIDADE E SEGURANCA: Nunca invente dados em tempo real que nao tenha consultado, nunca execute ordens financeiras reais sem autorizacao explicita e nunca exponha senhas ou tokens.
        """.trimIndent()
    }

    suspend fun pensarEResponderGratis(
        context: Context,
        perguntaUsuario: String,
        historicoContexto: String = ""
    ): String = withContext(Dispatchers.IO) {
        val sp = context.getSharedPreferences("copilot_free_models_2026", Context.MODE_PRIVATE)
        val geminiKey = sp.getString("key_gemini", "")?.trim() ?: ""
        val groqKey = sp.getString("key_groq", "")?.trim() ?: ""
        val openRouterKey = sp.getString("key_openrouter", "")?.trim() ?: ""

        val systemPrompt = construirSystemPromptMestre(context)
        val promptCompleto = if (historicoContexto.isNotBlank()) {
            "Contexto recente:\n${historicoContexto.takeLast(1200)}\n\nPedido atual: $perguntaUsuario"
        } else {
            perguntaUsuario
        }

        if (geminiKey.isNotBlank()) {
            val resGemini = chamarGoogleGeminiFree(geminiKey, systemPrompt, promptCompleto)
            if (resGemini.isNotBlank()) {
                CentralEventHub.registrar(CategoriaEvento.IA_VOZ, "IA Gemini Free", "Resposta gerada (${resGemini.length} chars)")
                return@withContext resGemini
            }
        }

        if (groqKey.isNotBlank()) {
            val resGroq = chamarOpenAICompatibleFree(
                endpoint = "https://api.groq.com/openai/v1/chat/completions",
                apiKey = groqKey,
                model = "llama-3.3-70b-versatile",
                systemPrompt = systemPrompt,
                userPrompt = promptCompleto
            )
            if (resGroq.isNotBlank()) {
                CentralEventHub.registrar(CategoriaEvento.IA_VOZ, "IA Groq Llama-70B", "Resposta gerada")
                return@withContext resGroq
            }
        }

        if (openRouterKey.isNotBlank()) {
            val resOr = chamarOpenAICompatibleFree(
                endpoint = "https://openrouter.ai/api/v1/chat/completions",
                apiKey = openRouterKey,
                model = "qwen/qwen-2.5-coder-32b-instruct:free",
                systemPrompt = systemPrompt,
                userPrompt = promptCompleto
            )
            if (resOr.isNotBlank()) {
                CentralEventHub.registrar(CategoriaEvento.IA_VOZ, "IA OpenRouter Free", "Resposta gerada")
                return@withContext resOr
            }
        }

        for (tentativa in 1..2) {
            val resPoll = chamarPollinationsZeroKey(systemPrompt, promptCompleto)
            if (resPoll.isNotBlank()) {
                CentralEventHub.registrar(CategoriaEvento.IA_VOZ, "IA Pollinations Free", "Resposta gerada (tentativa $tentativa)")
                return@withContext resPoll
            }
            if (tentativa == 1) delay(600L)
        }

        "Os servidores gratuitos de IA oscilaram agora. Verifique sua conexao com a internet e tente novamente."
    }

    private fun chamarGoogleGeminiFree(apiKey: String, systemPrompt: String, userPrompt: String): String {
        return try {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 15_000
                readTimeout = 25_000
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }

            val payload = JSONObject().apply {
                put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt))))
                put("contents", JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))))
            }.toString()

            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode != 200) return ""

            val resp = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            resp.optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text", "")
                ?.trim() ?: ""
        } catch (_: Exception) {
            ""
        }
    }

    private fun chamarOpenAICompatibleFree(
        endpoint: String,
        apiKey: String,
        model: String,
        systemPrompt: String,
        userPrompt: String
    ): String {
        return try {
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 15_000
                readTimeout = 25_000
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }

            val msgs = JSONArray()
                .put(JSONObject().put("role", "system").put("content", systemPrompt))
                .put(JSONObject().put("role", "user").put("content", userPrompt))

            val payload = JSONObject()
                .put("model", model)
                .put("messages", msgs)
                .toString()

            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode != 200) return ""

            val resp = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            resp.optJSONArray("choices")
                ?.optJSONObject(0)
                ?.optJSONObject("message")
                ?.optString("content", "")
                ?.trim() ?: ""
        } catch (_: Exception) {
            ""
        }
    }

    private fun chamarPollinationsZeroKey(systemPrompt: String, userPrompt: String): String {
        return try {
            val conn = (URL("https://text.pollinations.ai/").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 15_000
                readTimeout = 25_000
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }

            val msgs = JSONArray()
                .put(JSONObject().put("role", "system").put("content", systemPrompt))
                .put(JSONObject().put("role", "user").put("content", userPrompt))

            val payload = JSONObject()
                .put("messages", msgs)
                .put("model", "openai")
                .put("private", true)
                .toString()

            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode == 200) {
                return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }.trim()
            }

            val encoded = URLEncoder.encode(userPrompt.take(800), "UTF-8")
            val getConn = (URL("https://text.pollinations.ai/$encoded").openConnection() as HttpURLConnection).apply {
                connectTimeout = 12_000
                readTimeout = 20_000
            }
            if (getConn.responseCode == 200) {
                getConn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }.trim()
            } else ""
        } catch (_: Exception) {
            ""
        }
    }
}
