package com.seuprojeto.copilot.automation.engine

import android.content.Context
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object GitHubApiDirectEngine {

    suspend fun commitEPushArquivoReal(
        context: Context,
        ownerRepo: String,
        caminhoNoRepo: String,
        conteudoArquivo: String,
        mensagemCommit: String,
        branch: String = "main"
    ): Result<String> = withContext(Dispatchers.IO) {
        val token = context.getSharedPreferences("copilot_free_models_2026", Context.MODE_PRIVATE)
            .getString("key_github", "") ?: ""

        if (token.isBlank()) {
            return@withContext Result.failure(Exception("Token GitHub não configurado."))
        }

        try {
            val encodedPath = caminhoNoRepo.split("/").joinToString("/") { URLEncoder.encode(it, "UTF-8").replace("+", "%20") }
            val apiUrl = "https://api.github.com/repos/$ownerRepo/contents/$encodedPath"

            var shaExistente: String? = null
            val getConn = (URL("$apiUrl?ref=${URLEncoder.encode(branch, "UTF-8")}").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "CopilotUltra3D")
            }
            if (getConn.responseCode == 200) {
                val existingJson = JSONObject(getConn.inputStream.bufferedReader().use { it.readText() })
                shaExistente = existingJson.optString("sha", null)
            }

            val putConn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "PUT"
                doOutput = true
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("User-Agent", "CopilotUltra3D")
            }

            val base64Content = Base64.encodeToString(conteudoArquivo.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
            val body = JSONObject().apply {
                put("message", mensagemCommit)
                put("content", base64Content)
                put("branch", branch)
                if (!shaExistente.isNullOrBlank()) put("sha", shaExistente)
            }
            putConn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }

            if (putConn.responseCode in 200..201) {
                val respJson = JSONObject(putConn.inputStream.bufferedReader().use { it.readText() })
                val commitSha = respJson.optJSONObject("commit")?.optString("sha")?.take(7) ?: "ok"
                Result.success("Commit & Push concluídos ($commitSha) em $branch → $caminhoNoRepo")
            } else {
                val err = putConn.errorStream?.bufferedReader()?.use { it.readText() } ?: "HTTP ${putConn.responseCode}"
                Result.failure(Exception("Falha no push: ${err.take(300)}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
