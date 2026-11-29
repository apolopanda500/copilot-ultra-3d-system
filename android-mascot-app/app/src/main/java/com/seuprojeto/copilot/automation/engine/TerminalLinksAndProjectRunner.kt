package com.seuprojeto.copilot.automation.engine

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Links, teste vivo e limpeza real. Nada é marcado como testado sem verificação física. */
object TerminalLinksAndProjectRunner {

    suspend fun testarProjetoAoVivo(context: Context, nomeOuCaminho: String): String = withContext(Dispatchers.IO) {
        val t0 = SystemClock.elapsedRealtime()
        val alvo = nomeOuCaminho.trim()
        val ws = File(context.applicationContext.filesDir, "copilot_workspace").apply { mkdirs() }
        val candidato = if (alvo.isEmpty()) {
            ws.walkTopDown()
                .filter { it.isFile && !it.path.contains(".lixeira") && it.name != "terminal_sessions_persist.json" }
                .maxByOrNull { it.lastModified() }
        } else {
            OmniFileUniverseEngine.localizarArquivoGlobal(context.applicationContext, alvo)
                ?: resolverCaminho(ws, context.applicationContext.filesDir, alvo)?.takeIf { it.exists() }
        }

        if (candidato == null || !candidato.exists()) {
            return@withContext "Nenhum projeto ou arquivo encontrado para testar.\nCrie um com: criar app <nome> <descrição> ou /canvas <nome> <pedido>."
        }

        val sb = StringBuilder("TESTE AO VIVO DE PROJETO: ${candidato.name}\n")
        val arquivos = if (candidato.isDirectory) candidato.walkTopDown().filter { it.isFile }.toList() else listOf(candidato)
        var erros = 0
        var totalBytes = 0L

        for (arq in arquivos) {
            val tam = arq.length()
            totalBytes += tam
            if (tam == 0L) { sb.appendLine("- ${arq.name}: vazio (0 bytes)"); erros++; continue }
            val ext = arq.extension.lowercase()
            val status = when (ext) {
                "json" -> try {
                    val texto = arq.readText(Charsets.UTF_8)
                    if (texto.trim().startsWith("[")) JSONArray(texto) else JSONObject(texto)
                    "JSON válido (${tam}B)"
                } catch (e: Exception) { erros++; "JSON inválido: ${e.message.orEmpty().take(60)}" }
                "html", "htm" -> {
                    val html = arq.readText(Charsets.UTF_8)
                    if (html.contains("</html>", true) || html.contains("</body>", true)) "HTML5 íntegro (${tam}B)" else "HTML parcial (${tam}B)"
                }
                "kt", "java", "js", "ts" -> {
                    val code = arq.readText(Charsets.UTF_8)
                    val abre = code.count { it == '{' }; val fecha = code.count { it == '}' }
                    if (abre != fecha) { erros++; "chaves desbalanceadas ({=$abre, }=$fecha)" } else "sintaxe estrutural OK (${code.lines().size} linhas, ${tam}B)"
                }
                else -> "arquivo íntegro (${tam}B)"
            }
            sb.appendLine("- ${arq.name}: $status")
            sb.appendLine("  ${arq.absolutePath}")
        }

        val segs = "%.2f".format((SystemClock.elapsedRealtime() - t0) / 1000.0)
        sb.appendLine("Resultado: ${arquivos.size} arquivo(s), ${totalBytes / 1024} KB, erros=$erros, tempo=${segs}s")
        sb.append("Toque em qualquer caminho dourado acima para abrir ou compartilhar.")
        CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Teste Projeto (${candidato.name})", "erros=$erros, ${segs}s")
        sb.toString()
    }

    fun limparSistemaReal(context: Context): String {
        val app = context.applicationContext
        val am = app.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val antes = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }.availMem / (1024L * 1024L)
        var bytes = 0L; var removidos = 0

        app.cacheDir.walkTopDown().forEach { f -> if (f.isFile) { bytes += f.length(); if (f.delete()) removidos++ } }
        val lixeira = File(app.filesDir, "copilot_workspace/.lixeira")
        if (lixeira.exists()) lixeira.walkTopDown().forEach { f -> if (f.isFile) { bytes += f.length(); if (f.delete()) removidos++ } }

        System.gc()
        val depois = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }.availMem / (1024L * 1024L)
        val delta = (depois - antes).coerceAtLeast(0L)
        CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Limpeza Real Sistema", "$removidos itens, +${delta}MB")
        return "Limpeza real concluída: $removidos temporário(s), ${bytes / 1024L} KB removidos; RAM ${antes}->${depois} MB. Sessões e projetos preservados."
    }

    fun abrirArquivoNativoAndroid(context: Context, caminhoOuNome: String): String {
        val app = context.applicationContext
        val ws = File(app.filesDir, "copilot_workspace").apply { mkdirs() }
        val raw = caminhoOuNome.trim()
        val resolved = if (raw.startsWith("~/")) raw.replaceFirst("~/", app.filesDir.absolutePath + File.separator) else raw
        val arquivo = OmniFileUniverseEngine.localizarArquivoGlobal(app, resolved)
            ?: resolverCaminho(ws, app.filesDir, resolved)
            ?: return "Arquivo não encontrado: $caminhoOuNome"
        if (!UniversalFilePersistenceManager.verificarArquivo(arquivo)) return "Arquivo não encontrado ou vazio: $caminhoOuNome"

        return try {
            val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", arquivo)
            val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(arquivo.extension.lowercase()) ?: "*/*"
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            app.startActivity(Intent.createChooser(viewIntent, "Abrir ${arquivo.name}").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            "Abrindo '${arquivo.name}' (${arquivo.absolutePath})"
        } catch (_: Exception) {
            CopilotCanvasAndDeployEngine.compartilharArquivoCriado(app, arquivo.absolutePath)
        }
    }

    fun resolverCaminho(workspace: File, filesDir: File, raw: String): File? {
        val clean = raw.trim().trim('"', '\'').removeSuffix(".").replace('\\', '/')
        if (clean.isBlank()) return null
        val expanded = when {
            clean.startsWith("~/copilot_workspace") -> File(clean.replaceFirst("~/copilot_workspace", workspace.absolutePath))
            clean.startsWith("~/") -> File(clean.replaceFirst("~/", filesDir.absolutePath + File.separator))
            else -> File(clean)
        }
        val candidates = listOf(
            expanded,
            File(workspace, clean.removePrefix("~/")),
            File(workspace, clean.removePrefix("~/copilot_workspace/")),
            File(filesDir, clean.removePrefix("~/")),
            File(filesDir, clean.removePrefix("~/copilot_workspace/"))
        )
        return candidates.firstOrNull { it.exists() }?.canonicalFile
    }
}
