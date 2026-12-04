package com.seuprojeto.copilot.automation.engine

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.webkit.WebSettings
import android.webkit.WebView
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

/**
 * TerminalLocalRuntimeAndPreviewEngine (v1.0) — Runtime local, Live Preview e Conselho Multi-Agente.
 *
 * - `/preview` → Live Preview instantâneo: WebView sandboxed num AlertDialog renderizando o
 *   `index.html` do projeto ativo do workspace, direto do storage do app (zero backend, zero RAM).
 * - `/run <alvo>` → Avaliador local: matemática, JSON, regex, Base64/SHA-256.
 * - `/swarm <tema>` → Conselho Multi-Agente 2026: 3 agentes (Arquiteto, Engenheiro, Auditor) via LLM.
 */
object TerminalLocalRuntimeAndPreviewEngine {

    suspend fun processarRuntimeESwarm(
        context: Context,
        entradaRaw: String,
        chamarIa: suspend (systemPrompt: String, userPrompt: String) -> String
    ): String? {
        val cmd = entradaRaw.trim()
        val low = cmd.lowercase()
        if (cmd.isEmpty()) return null

        if (low == "/preview" || low == "/visualizar" || low == "preview") {
            val projDir = AutonomousAgenticWorkspaceEngine.obterProjetoAtual(context)
            val indexHtml = File(projDir, "index.html")
            if (!indexHtml.exists()) {
                return "⚠️ Nenhum 'index.html' encontrado no projeto '${projDir.name}'. Crie um com '/build <ideia>' primeiro."
            }
            abrirModalPreviewProjetoWeb(context, projDir, indexHtml)
            return "🖥️ Abrindo Live Preview interativo de '${projDir.name}/index.html'..."
        }

        if (low.startsWith("/swarm ") || low.startsWith("/conselho ")) {
            val tema = cmd.substringAfter(" ").trim()
            if (tema.isEmpty()) {
                return "Uso: /swarm <descreva o desafio técnico ou projeto para os 3 agentes resolverem juntos>"
            }
            return executarConselhoMultiAgente(tema, chamarIa)
        }

        if (low.startsWith("/hash ")) {
            val texto = cmd.substringAfter(" ").trim()
            if (texto.isEmpty()) return "Uso: /hash <texto>"
            val sha = MessageDigest.getInstance("SHA-256").digest(texto.toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it) }
            return "🔐 SHA-256:\n$sha"
        }
        if (low.startsWith("/base64 ")) {
            val texto = cmd.substringAfter(" ").trim()
            if (texto.isEmpty()) return "Uso: /base64 <texto>"
            val enc = Base64.encodeToString(texto.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
            return "📦 Base64:\n$enc"
        }
        if (low.startsWith("/json ")) {
            val rawJson = cmd.substringAfter(" ").trim()
            if (rawJson.isEmpty()) return "Uso: /json <json>"
            return try {
                val formatted = if (rawJson.startsWith("[")) JSONArray(rawJson).toString(2) else JSONObject(rawJson).toString(2)
                "✅ JSON Válido:\n$formatted"
            } catch (e: Exception) { "❌ JSON Inválido: ${e.message}" }
        }
        if (low.startsWith("/run ")) {
            val alvo = cmd.substringAfter(" ").trim()
            if (alvo.isEmpty()) return "Uso: /run <expressao|json|shell>"
            return executarRunLocal(context, alvo)
        }

        return null
    }

    private suspend fun executarRunLocal(context: Context, alvo: String): String {
        val limpo = alvo.trim().lowercase()
        val expr = limpo.removePrefix("calcular").removePrefix("calc").trim()
        val pareceMath = expr.matches(Regex("^[0-9+\\-*/().,\\s]+$")) && expr.any { it in "+-*/" }
        if (pareceMath) {
            val normalizado = expr.replace(",", ".").replace("\\s+".toRegex(), "")
            val tokens = Regex("(?<=[+\\-*/()])|(?=[+\\-*/()])").split(normalizado).filter { it.isNotEmpty() }
            if (tokens.size == 3) {
                val a = tokens[0].toDouble()
                val op = tokens[1]
                val b = tokens[2].toDouble()
                val r: Double = when (op) { "+" -> a + b; "-" -> a - b; "*" -> a * b; else -> if (b != 0.0) a / b else return "Divisão por zero" }
                return if (r % 1.0 == 0.0) r.toLong().toString() else "%.4f".format(r)
            }
        }
        if (limpo.startsWith("{") || limpo.startsWith("[")) {
            return try {
                val formatted = if (limpo.startsWith("[")) JSONArray(limpo).toString(2) else JSONObject(limpo).toString(2)
                "✅ JSON Válido:\n$formatted"
            } catch (e: Exception) { "❌ JSON Inválido: ${e.message}" }
        }
        return try {
            val shell = com.seuprojeto.copilot.automation.engine.CopilotCliShellEngine
                .tentarExecutarComandoNativoCli(context, alvo)
            if (shell.isNullOrBlank()) "Comando /run '${alvo}' não reconhecido." else shell
        } catch (_: Exception) { "Falha no runtime local" }
    }

    private suspend fun executarConselhoMultiAgente(
        tema: String,
        chamarIa: suspend (systemPrompt: String, userPrompt: String) -> String
    ): String = coroutineScope {
        val arqJob = async { chamarIa("Você é o Agente Arquiteto 2026. Defina em 4 tópicos objetivos a melhor arquitetura, stack e fluxo de dados.", tema) }
        val devJob = async { chamarIa("Você é o Agente Engenheiro Principal 2026. Forneça o núcleo de implementação prática e otimizada.", tema) }
        val secJob = async { chamarIa("Você é o Agente Auditor de Segurança & Performance 2026. Aponte riscos, edge cases e otimizações críticas.", tema) }
        val rArq = arqJob.await().trim()
        val rDev = devJob.await().trim()
        val rSec = secJob.await().trim()
        """
            🧠 [CONSELHO MULTI-AGENTE 2026 · RESULTADO UNIFICADO]

            1️⃣ ARQUITETURA (@architect):
            $rArq

            2️⃣ IMPLEMENTAÇÃO (@coder):
            $rDev

            3️⃣ SEGURANÇA & PERFORMANCE (@auditor):
            $rSec
        """.trimIndent()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun abrirModalPreviewProjetoWeb(context: Context, projDir: File, indexFile: File) {
        Handler(Looper.getMainLooper()).post {
            try {
                val webView = WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = true
                    settings.cacheMode = WebSettings.LOAD_NO_CACHE
                    loadUrl("file://${indexFile.absolutePath}")
                }
                AlertDialog.Builder(context)
                    .setTitle("Live Preview · ${projDir.name}")
                    .setView(webView)
                    .setPositiveButton("Fechar") { d, _ -> d.dismiss() }
                    .setOnDismissListener { try { webView.destroy() } catch (_: Exception) {} }
                    .show()
            } catch (e: Exception) {
                // preview indisponível (ex.: contexto de dialogo inválido) — falha segura
            }
        }
    }
}
