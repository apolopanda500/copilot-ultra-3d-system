package com.seuprojeto.copilot.automation.engine

import android.content.Context
import android.content.Intent
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.ZipInputStream

object UniversalArchiveAndFileOpener {

    private val EXTENSOES_TEXTO_CODIGO = setOf(
        "txt", "md", "kt", "kts", "java", "py", "mq5", "mqh", "js", "ts", "tsx", "jsx",
        "json", "xml", "yaml", "yml", "csv", "html", "css", "sql", "sh", "ps1", "bat",
        "c", "cpp", "h", "hpp", "rs", "go", "cs", "ini", "cfg", "log", "properties"
    )

    private val EXTENSOES_ZIP_COMPATIVEL = setOf("zip", "jar", "apk", "epub", "aar")

    /**
     * Ponto único para abrir, inspecionar ou extrair qualquer arquivo (ZIP, RAR, ISO, 7Z, TAR, GZ, Tools, Mídia, Docs).
     */
    fun abrirOuExtrairArquivo(context: Context, caminhoOuNome: String, extrair: Boolean = true): String {
        val arquivo = localizarArquivo(context, caminhoOuNome)
            ?: return "⚠️ Arquivo não encontrado: '$caminhoOuNome'. Verifique o nome com /ls ou na pasta Downloads."

        val ext = arquivo.extension.lowercase()
        CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Abrir Arquivo ($ext)", arquivo.name)

        return when {
            // 1. Pacotes ZIP / APK / JAR / EPUB -> Extração e listagem nativa completa
            ext in EXTENSOES_ZIP_COMPATIVEL -> {
                if (extrair) extrairPacoteZip(context, arquivo) else listarConteudoZip(arquivo)
            }

            // 2. Arquivos GZIP (.gz / .tgz)
            ext == "gz" || ext == "tgz" -> extrairGzip(context, arquivo)

            // 3. Imagens ISO-9660 (.iso) -> Leitura de metadados + abertura no sistema
            ext == "iso" -> inspecionarIsoEAbrirExterno(context, arquivo)

            // 4. Arquivos RAR / 7Z -> Valida assinatura, verifica se é ZIP renomeado ou abre no app externo
            ext == "rar" || ext == "7z" -> abrirRarOu7z(context, arquivo)

            // 5. Ferramentas, Scripts & Códigos -> Leitura direta numerada no Terminal
            ext in EXTENSOES_TEXTO_CODIGO -> {
                val linhas = arquivo.readLines(Charsets.UTF_8)
                val preview = linhas.take(80).mapIndexed { i, l ->
                    "${(i + 1).toString().padStart(3, ' ')} | $l"
                }.joinToString("\n")
                val avisoCorte = if (linhas.size > 80) "\n... (${linhas.size - 80} linhas restantes)" else ""
                "📄 ${arquivo.name} (${linhas.size} linhas):\n$preview$avisoCorte"
            }

            // 6. Qualquer outro arquivo (PDF, MP4, MP3, WAV, JPG, PNG, EXE, etc.) -> Abre via FileProvider
            else -> abrirComAplicativoExterno(context, arquivo)
        }
    }

    private fun localizarArquivo(context: Context, entrada: String): File? {
        val limpo = entrada.trim().removeSurrounding("\"")
        if (limpo.isEmpty()) return null

        val direto = File(limpo)
        if (direto.exists() && direto.isFile) return direto

        val workspace = File(context.filesDir, "copilot_workspace")
        val noWorkspace = File(workspace, limpo)
        if (noWorkspace.exists() && noWorkspace.isFile) return noWorkspace

        // Busca recursiva por nome parcial no workspace e nas pastas do app
        val achadoWs = workspace.walkTopDown().firstOrNull { it.isFile && it.name.equals(limpo, ignoreCase = true) }
        if (achadoWs != null) return achadoWs

        val downloads = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
        val noDownloads = File(downloads, limpo)
        if (noDownloads.exists() && noDownloads.isFile) return noDownloads

        return null
    }

    private fun listarConteudoZip(arquivoZip: File): String {
        return try {
            val itens = mutableListOf<String>()
            ZipInputStream(BufferedInputStream(FileInputStream(arquivoZip))).use { zis ->
                var entry = zis.nextEntry
                while (entry != null && itens.size < 60) {
                    val kb = "%.1f".format(entry.size.coerceAtLeast(0L) / 1024.0)
                    itens.add(if (entry.isDirectory) "📁 ${entry.name}" else "📄 ${entry.name} ($kb KB)")
                    entry = zis.nextEntry
                }
            }
            if (itens.isEmpty()) "Pacote ${arquivoZip.name} está vazio."
            else "📦 Conteúdo de ${arquivoZip.name}:\n${itens.joinToString("\n")}"
        } catch (e: Exception) {
            "Erro ao ler pacote ${arquivoZip.name}: ${e.message}"
        }
    }

    private fun extrairPacoteZip(context: Context, arquivoZip: File): String {
        return try {
            val pastaDestino = File(
                context.filesDir,
                "copilot_workspace/extraidos/${arquivoZip.nameWithoutExtension}"
            ).apply { mkdirs() }
            val destinoCanonico = pastaDestino.canonicalPath

            var arquivosExtraidos = 0
            ZipInputStream(BufferedInputStream(FileInputStream(arquivoZip))).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    val novoArquivo = File(pastaDestino, entry.name)
                    // Proteção obrigatória contra Zip-Slip
                    if (!novoArquivo.canonicalPath.startsWith(destinoCanonico)) {
                        throw SecurityException("Entrada ZIP fora do diretório permitido: ${entry.name}")
                    }
                    if (entry.isDirectory) {
                        novoArquivo.mkdirs()
                    } else {
                        novoArquivo.parentFile?.mkdirs()
                        FileOutputStream(novoArquivo).use { fos -> zis.copyTo(fos) }
                        arquivosExtraidos++
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
            "✅ Extraído '${arquivoZip.name}' ($arquivosExtraidos arquivo(s)) em:\n${pastaDestino.absolutePath}"
        } catch (e: Exception) {
            "⚠️ Falha ao extrair '${arquivoZip.name}': ${e.message}"
        }
    }

    private fun extrairGzip(context: Context, arquivoGz: File): String {
        return try {
            val pastaDestino = File(context.filesDir, "copilot_workspace/extraidos").apply { mkdirs() }
            val nomeSaida = arquivoGz.nameWithoutExtension.ifEmpty { "${arquivoGz.name}.out" }
            val arquivoSaida = File(pastaDestino, nomeSaida)

            GZIPInputStream(BufferedInputStream(FileInputStream(arquivoGz))).use { gis ->
                FileOutputStream(arquivoSaida).use { fos -> gis.copyTo(fos) }
            }
            "✅ Arquivo GZIP descompactado em:\n${arquivoSaida.absolutePath}"
        } catch (e: Exception) {
            "⚠️ Erro ao descompactar GZIP: ${e.message}"
        }
    }

    private fun inspecionarIsoEAbrirExterno(context: Context, arquivoIso: File): String {
        val mb = "%.2f".format(arquivoIso.length() / (1024.0 * 1024.0))
        // Verifica assinatura padrão ISO-9660 ("CD001" no offset 0x8001)
        var ehIsoValida = false
        try {
            FileInputStream(arquivoIso).use { fis ->
                if (fis.skip(0x8001L) == 0x8001L) {
                    val sig = ByteArray(5)
                    if (fis.read(sig) == 5 && String(sig, Charsets.US_ASCII) == "CD001") {
                        ehIsoValida = true
                    }
                }
            }
        } catch (_: Exception) {}

        val statusIso = if (ehIsoValida) "Imagem ISO-9660 válida ($mb MB)" else "Imagem de disco ($mb MB)"
        val resExterno = abrirComAplicativoExterno(context, arquivoIso, "application/x-iso9660-image")
        return "💿 $statusIso\n$resExterno"
    }

    private fun abrirRarOu7z(context: Context, arquivo: File): String {
        // Verifica assinatura mágica: muitos arquivos baixados como .rar são na verdade ZIP (PK\x03\x04)
        try {
            FileInputStream(arquivo).use { fis ->
                val header = ByteArray(4)
                if (fis.read(header) == 4 && header[0] == 0x50.toByte() && header[1] == 0x4B.toByte()) {
                    return extrairPacoteZip(context, arquivo)
                }
            }
        } catch (_: Exception) {}

        val mime = if (arquivo.extension.equals("rar", ignoreCase = true)) {
            "application/x-rar-compressed"
        } else {
            "application/x-7z-compressed"
        }
        return abrirComAplicativoExterno(context, arquivo, mime)
    }

    fun abrirComAplicativoExterno(context: Context, arquivo: File, mimeForcado: String? = null): String {
        return try {
            val authority = "${context.packageName}.fileprovider"
            val uri = FileProvider.getUriForFile(context, authority, arquivo)
            val mime = mimeForcado ?: MimeTypeMap.getSingleton()
                .getMimeTypeFromExtension(arquivo.extension.lowercase()) ?: "*/*"

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Abrir ${arquivo.name}").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            "📂 Abrindo '${arquivo.name}' (${arquivo.absolutePath}) no visualizador do Android."
        } catch (e: Exception) {
            "ℹ️ Arquivo localizado em: ${arquivo.absolutePath} (nenhum app externo associado para .${arquivo.extension})."
        }
    }
}
