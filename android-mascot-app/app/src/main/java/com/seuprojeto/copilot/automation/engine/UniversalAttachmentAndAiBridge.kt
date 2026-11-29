package com.seuprojeto.copilot.automation.engine

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import java.io.File
import java.io.FileOutputStream

data class AnexoImportado(
    val nomeArquivo: String,
    val mimeType: String,
    val arquivoLocal: File,
    val resumoContextoIa: String
)

/**
 * Importação/anexo universal estilo Google AI: arquivos, imagens, áudios, vídeos, PDFs e código.
 * O anexo é copiado para workspace interno e consumido na próxima mensagem.
 */
object UniversalAttachmentAndAiBridge {

    @Volatile
    private var anexoPendenteAtual: AnexoImportado? = null

    fun obterAnexoPendente(): AnexoImportado? = anexoPendenteAtual

    fun limparAnexoPendente() {
        anexoPendenteAtual = null
    }

    fun importarUriSelecionada(context: Context, uri: Uri): AnexoImportado? {
        return try {
            val cr = context.contentResolver
            val mime = cr.getType(uri) ?: "application/octet-stream"
            var nomeOriginal = "anexo_${System.currentTimeMillis()}"

            cr.query(uri, null, null, null, null)?.use { cursor ->
                val idxNome = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idxNome >= 0 && cursor.moveToFirst()) {
                    nomeOriginal = cursor.getString(idxNome) ?: nomeOriginal
                }
            }

            val pastaAnexos = File(context.filesDir, "copilot_workspace/anexos").apply { mkdirs() }
            val nomeSeguro = nomeOriginal.replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "anexo" }
            val destino = File(pastaAnexos, nomeSeguro)

            cr.openInputStream(uri)?.use { input ->
                FileOutputStream(destino).use { output -> input.copyTo(output) }
            }

            val ext = destino.extension.lowercase()
            val isTextoOuCodigo = mime.startsWith("text/") || ext in setOf(
                "txt", "md", "kt", "java", "py", "mq5", "mqh", "js", "ts", "json", "xml",
                "csv", "html", "css", "sql", "sh", "ps1", "yaml", "yml", "gradle", "properties"
            )

            val resumo = if (isTextoOuCodigo) {
                val trecho = runCatching { destino.readText(Charsets.UTF_8).take(3500) }.getOrDefault("(não foi possível ler como texto)")
                "Arquivo de texto/código '${destino.name}' (${destino.length()} bytes):\n```\n$trecho\n```"
            } else {
                val tipoLabel = when {
                    mime.startsWith("image/") -> "Imagem"
                    mime.startsWith("audio/") -> "Áudio"
                    mime.startsWith("video/") -> "Vídeo"
                    ext == "pdf" -> "Documento PDF"
                    ext == "zip" || ext == "rar" || ext == "7z" -> "Arquivo compactado"
                    else -> "Arquivo ($ext)"
                }
                "$tipoLabel '${destino.name}' (${destino.length() / 1024} KB, mime=$mime) salvo em ${destino.absolutePath}."
            }

            val anexo = AnexoImportado(destino.name, mime, destino, resumo)
            anexoPendenteAtual = anexo
            runCatching { CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Anexo importado", "${destino.name} ($mime)") }
            anexo
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Combina anexo pendente + mensagem e chama IA gratuita.
     * Ação local direta é tratada pelo chamador antes, quando apropriado.
     */
    suspend fun processarEntradaComAnexoEAcao(
        context: Context,
        mensagemUsuario: String,
        executarAcaoLocal: suspend (String) -> String?
    ): String {
        val anexo = anexoPendenteAtual
        anexoPendenteAtual = null

        val textoLimpo = mensagemUsuario.trim()
        if (textoLimpo.isEmpty() && anexo == null) {
            return "Digite uma pergunta, comando ou toque em 📎 para anexar um arquivo, imagem ou áudio."
        }

        if (anexo == null && textoLimpo.isNotEmpty()) {
            val resultadoLocal = executarAcaoLocal(textoLimpo)
            if (!resultadoLocal.isNullOrBlank()) return resultadoLocal
        }

        val promptFinal = buildString {
            if (anexo != null) {
                appendLine("[ANEXO ENVIADO PELO USUÁRIO]")
                appendLine(anexo.resumoContextoIa)
                appendLine()
            }
            append(textoLimpo.ifEmpty { "Analise este arquivo anexado, descreva o conteúdo e sugira o que posso fazer com ele." })
        }

        return GeminiBrainCloneEngine.pensarEResponderGratis(
            context = context,
            perguntaUsuario = promptFinal,
            historicoContexto = "",
            systemPromptExtra = ""
        )
    }
}
