package com.seuprojeto.copilot.automation.engine

import android.content.Context
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit

/**
 * Execução REAL no kernel Android.
 *
 * - /sh  -> roda `/system/bin/sh -c <comando>` no diretório do projeto ativo.
 * - /curl -> faz uma requisição HTTP real (GET) e devolve status + corpo.
 *
 * Nada é simulado: o processo é criado no aparelho e o resultado é o stdout/
 * stderr verdadeiro, com código de saída e contagem de linhas/bytes.
 */
object RealShellExecutionEngine {

    private const val MAX_CHARS = 40_000

    private fun dirProjeto(context: Context): String {
        return runCatching {
            val proj = AutonomousAgenticWorkspaceEngine.obterProjetoAtual(context)
            if (proj.exists()) proj.absolutePath
            else context.filesDir.absolutePath + "/copilot_workspace"
        }.getOrElse { context.filesDir.absolutePath + "/copilot_workspace" }
    }

    fun executar(context: Context, comando: String): String {
        val inicio = System.currentTimeMillis()
        val dir = dirProjeto(context)
        return try {
            val pb = ProcessBuilder("/system/bin/sh", "-c", comando)
            pb.directory(java.io.File(dir))
            pb.redirectErrorStream(true)
            val proc = pb.start()
            val saida = StringBuilder()
            proc.inputStream.bufferedReader().useLines { linhas ->
                linhas.forEach { linha ->
                    if (saida.length < MAX_CHARS) {
                        saida.append(linha).append('\n')
                    }
                }
            }
            val terminou = proc.waitFor(30, TimeUnit.SECONDS)
            if (!terminou) { proc.destroyForcibly() }
            val codigo = runCatching { proc.exitValue() }.getOrDefault(-1)
            val ms = System.currentTimeMillis() - inicio
            val bruto = saida.toString().trimEnd()
            val corpo = if (bruto.isEmpty()) "(sem saída)" else bruto
            val nLinhas = if (bruto.isEmpty()) 0 else bruto.lines().size
            val nBytes = bruto.toByteArray(Charsets.UTF_8).size
            buildString {
                appendLine("⚡ [SHELL REAL] \$ $comando")
                appendLine("📂 cwd: $dir")
                appendLine("🕒 ${ms}ms · ${nLinhas} linha(s) · ${nBytes} byte(s) · exit=$codigo")
                appendLine("─────────────────────────────")
                append(corpo)
            }
        } catch (e: Exception) {
            "⚠️ Falha ao executar no shell real: ${e.message}"
        }
    }

    fun executarCurl(context: Context, urlRaw: String): String {
        val url = urlRaw.trim().let { if (it.startsWith("http")) it else "https://$it" }
        val inicio = System.currentTimeMillis()
        return try {
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 20_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "CopilotUltra3D/13.0 (Android)")
            }
            val status = conn.responseCode
            val stream = if (status in 200..399) conn.inputStream else conn.errorStream
            val corpo = stream?.bufferedReader()?.use(BufferedReader::readText).orEmpty()
            val ms = System.currentTimeMillis() - inicio
            val cortado = if (corpo.length > MAX_CHARS) corpo.take(MAX_CHARS) + "\n…(truncado)" else corpo
            conn.disconnect()
            buildString {
                appendLine("🌐 [HTTP REAL] GET $url")
                appendLine("📶 status=$status · ${ms}ms · ${corpo.toByteArray(Charsets.UTF_8).size} byte(s)")
                appendLine("─────────────────────────────")
                append(if (cortado.isBlank()) "(corpo vazio)" else cortado)
            }
        } catch (e: Exception) {
            "⚠️ Falha na conexão HTTP real: ${e.message}"
        }
    }
}
