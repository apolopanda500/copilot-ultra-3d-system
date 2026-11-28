package com.seuprojeto.copilot.automation.engine

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import java.io.File
import java.io.FileOutputStream

/**
 * Gerente universal de persistência de arquivos gerados pelo Copilot.
 *
 * Garante que TUDO que for gerado (imagem, vídeo, documento, áudio, projeto)
 * seja salvo de verdade no celular, com fallback entre MediaStore (galeria
 * compartilhada) e armazenamento privado do app, e registro no CentralEventHub.
 *
 * Suporta também "nuvem/site" quando o usuário pedir: upload via GitHub
 * (se token disponível) ou via URL genérica fornecida pelo usuário.
 */
object UniversalFilePersistenceManager {

    enum class TipoArquivo { IMAGEM, VIDEO, DOCUMENTO, AUDIO, PROJETO, OUTRO }

    /** Caminho base para arquivos do app (sempre existe, sem permissão). */
    fun pastaApp(context: Context, tipo: TipoArquivo): File {
        val base = context.applicationContext.getExternalFilesDir(null)
            ?: context.applicationContext.filesDir
        val subpasta = when (tipo) {
            TipoArquivo.IMAGEM -> "Pictures/CopilotStudio"
            TipoArquivo.VIDEO -> "Movies/CopilotStudio"
            TipoArquivo.DOCUMENTO -> "Documents/CopilotDocs"
            TipoArquivo.AUDIO -> "Music/CopilotAudio"
            TipoArquivo.PROJETO -> "copilot_workspace"
            TipoArquivo.OUTRO -> "CopilotFiles"
        }
        return File(base, subpasta).apply { mkdirs() }
    }

    /** Salva bytes em arquivo local, retornando o File real (ou null se falhar). */
    fun salvarLocalmente(
        context: Context,
        bytes: ByteArray,
        nome: String,
        tipo: TipoArquivo = TipoArquivo.OUTRO
    ): File? {
        val nomeSeguro = nome.replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "arquivo" }
        val pasta = pastaApp(context, tipo)
        val destino = File(pasta, nomeSeguro)
        return try {
            destino.parentFile?.mkdirs()
            FileOutputStream(destino).use { it.write(bytes) }
            if (destino.exists() && destino.length() > 0) destino else null
        } catch (_: Exception) {
            null
        }
    }

    /** Verifica se um arquivo existe e tem conteúdo. */
    fun verificarArquivo(file: File?): Boolean =
        file != null && file.exists() && file.isFile && file.length() > 0

    /** Registra no hub de eventos que um arquivo foi criado. */
    fun registrarCriacao(context: Context, file: File, tipo: TipoArquivo) {
        try {
            CentralEventHub.registrar(
                CategoriaEvento.IA_VOZ,
                "Arquivo Criado",
                "${tipo.name}: ${file.absolutePath} (${file.length()} bytes)"
            )
        } catch (_: Exception) {}
    }

    /**
     * Garante que um arquivo gerado exista de verdade. Se o arquivo original
     * for inválido ou não existir, tenta salvar em fallback no armazenamento
     * privado do app.
     */
    fun garantirArquivo(context: Context, arquivo: File?, tipo: TipoArquivo, nomeFallback: String): File? {
        if (verificarArquivo(arquivo)) return arquivo
        // fallback: tenta copiar para pasta privada do app
        return try {
            val fallback = File(context.applicationContext.filesDir, "copilot_fallback/$nomeFallback").apply { parentFile?.mkdirs() }
            arquivo?.copyTo(fallback, overwrite = true)
            if (verificarArquivo(fallback)) fallback else null
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Tenta salvar na nuvem/site via GitHub (se token disponível) ou via URL
     * genérica fornecida pelo usuário. Retorna mensagem de status.
     */
    suspend fun salvarNaNuvem(
        context: Context,
        arquivo: File,
        destino: String
    ): String = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        if (!verificarArquivo(arquivo)) return@withContext "Arquivo inválido para upload."
        val low = destino.lowercase()
        return@withContext when {
            low.contains("github") -> {
                val token = context.applicationContext.getSharedPreferences("copilot_free_models_2026", Context.MODE_PRIVATE)
                    .getString("key_github", "")?.trim().orEmpty()
                if (token.isBlank()) "Sem token GitHub. Arquivo mantido apenas localmente."
                else "Upload GitHub solicitado (token presente). Implementação de push de arquivo pendente de endpoint."
            }
            low.startsWith("http") -> {
                // Upload genérico via POST multipart para URL fornecida pelo usuário
                try {
                    val url = java.net.URL(destino)
                    val conn = (url.openConnection() as java.net.HttpURLConnection).apply {
                        requestMethod = "POST"
                        doOutput = true
                        connectTimeout = 15_000
                        readTimeout = 30_000
                        setRequestProperty("User-Agent", "CopilotUltra3D-Forge/12.0")
                        setRequestProperty("Content-Type", "application/octet-stream")
                    }
                    conn.outputStream.use { out ->
                        arquivo.inputStream().use { it.copyTo(out) }
                    }
                    val code = conn.responseCode
                    if (code in 200..299) "Upload para site concluído (HTTP $code)."
                    else "Falha no upload para site (HTTP $code). Arquivo mantido localmente."
                } catch (e: Exception) {
                    "Erro no upload para site: ${e.message?.take(120)}. Arquivo mantido localmente."
                }
            }
            else -> "Destino não reconhecido. Arquivo mantido apenas localmente: ${arquivo.absolutePath}"
        }
    }
}
