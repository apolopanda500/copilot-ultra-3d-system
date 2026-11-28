package com.seuprojeto.copilot.automation.engine

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream

/**
 * Gravacao real e verificavel no celular. Nunca finge sucesso.
 * - Tenta diretorio publico (MediaStore em API 29+ / getExternalStoragePublicDirectory).
 * - Fallback automatico para getExternalFilesDir / filesDir.
 * - Verifica exists() && length() > 0.
 * - Nuvem/site: so reporta sincronizado quando houver integracao real configurada; caso contrario informa caminho local.
 */
object RealStorageVaultHelper {

    enum class ColecaoPublica(val dir: String, val mimePrefix: String) {
        PICTURES(Environment.DIRECTORY_PICTURES, "image/"),
        DOWNLOADS(Environment.DIRECTORY_DOWNLOADS, "application/"),
        MOVIES(Environment.DIRECTORY_MOVIES, "video/"),
        MUSIC(Environment.DIRECTORY_MUSIC, "audio/"),
        DOCUMENTS(Environment.DIRECTORY_DOCUMENTS, "application/")
    }

    data class ResultadoSalvamento(
        val arquivo: File,
        val caminhoAbsoluto: String,
        val salvoLocal: Boolean,
        val salvoNuvem: Boolean,
        val destinoNuvem: String?,
        val mensagem: String
    )

    fun salvarBytes(
        context: Context,
        bytes: ByteArray,
        nomeArquivo: String,
        subpasta: String,
        colecao: ColecaoPublica,
        mimeType: String,
        pedirNuvem: Boolean = false
    ): Result<ResultadoSalvamento> {
        val appCtx = context.applicationContext
        val nomeSeguro = nomeArquivo.replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "copilot_arquivo" }
        val erros = mutableListOf<String>()

        // 1) MediaStore (API 29+) para colecoes publicas
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                val resolver = appCtx.contentResolver
                val relative = "${colecao.dir}/$subpasta"
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, nomeSeguro)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, relative)
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
                val collection = when (colecao) {
                    ColecaoPublica.PICTURES -> MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                    ColecaoPublica.MOVIES -> MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                    ColecaoPublica.MUSIC -> MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                    else -> MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                }
                val uri = resolver.insert(collection, values)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { it.write(bytes) }
                        ?: throw IllegalStateException("openOutputStream nulo")
                    values.clear()
                    values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    val publico = File(Environment.getExternalStoragePublicDirectory(colecao.dir), "$subpasta/$nomeSeguro")
                    if (publico.exists() && publico.length() > 0L) {
                        return@runCatching finalizar(appCtx, publico, pedirNuvem)
                    }
                    // MediaStore escreveu mas caminho publico nao resolvido: confirma por query size
                    val tamanho = resolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: -1L
                    if (tamanho > 0L) {
                        val pseudo = File("/storage/emulated/0/${colecao.dir}/$subpasta/$nomeSeguro")
                        return@runCatching finalizar(appCtx, pseudo, pedirNuvem, salvoLocal = true)
                    }
                }
                Unit
            }.onFailure { erros += "MediaStore:${it.message.orEmpty().take(80)}" }
        }

        // 2) Diretorio publico legado
        runCatching {
            val dir = File(Environment.getExternalStoragePublicDirectory(colecao.dir), subpasta).apply { mkdirs() }
            val f = File(dir, nomeSeguro)
            FileOutputStream(f).use { it.write(bytes) }
            try { MediaScannerConnection.scanFile(appCtx, arrayOf(f.absolutePath), arrayOf(mimeType), null) } catch (_: Exception) {}
            if (f.exists() && f.length() > 0L) return Result.success(finalizar(appCtx, f, pedirNuvem))
            erros += "publico:arquivo vazio"
        }.onFailure { erros += "publico:${it.message.orEmpty().take(80)}" }

        // 3) Fallback app-specific externo
        runCatching {
            val base = appCtx.getExternalFilesDir(colecao.dir) ?: appCtx.filesDir
            val dir = File(base, subpasta).apply { mkdirs() }
            val f = File(dir, nomeSeguro)
            FileOutputStream(f).use { it.write(bytes) }
            if (f.exists() && f.length() > 0L) return Result.success(finalizar(appCtx, f, pedirNuvem))
            erros += "app-specific:vazio"
        }.onFailure { erros += "app:${it.message.orEmpty().take(80)}" }

        // 4) Fallback final filesDir
        return runCatching {
            val dir = File(appCtx.filesDir, "copilot_vault/$subpasta").apply { mkdirs() }
            val f = File(dir, nomeSeguro)
            FileOutputStream(f).use { it.write(bytes) }
            if (!f.exists() || f.length() <= 0L) {
                throw IllegalStateException("Falha ao gravar arquivo real. ${erros.joinToString(" | ").take(220)}")
            }
            finalizar(appCtx, f, pedirNuvem)
        }
    }

    fun salvarTexto(context: Context, texto: String, nomeArquivo: String, subpasta: String, colecao: ColecaoPublica, mimeType: String, pedirNuvem: Boolean = false) =
        salvarBytes(context, texto.toByteArray(Charsets.UTF_8), nomeArquivo, subpasta, colecao, mimeType, pedirNuvem)

    fun salvarArquivoExistente(context: Context, origem: File, subpasta: String, colecao: ColecaoPublica, mimeType: String, pedirNuvem: Boolean = false): Result<ResultadoSalvamento> {
        if (!origem.exists() || origem.length() <= 0L) return Result.failure(IllegalStateException("Arquivo origem inexistente/vazio: ${origem.absolutePath}"))
        return salvarBytes(context, origem.readBytes(), origem.name, subpasta, colecao, mimeType, pedirNuvem)
    }

    private fun finalizar(context: Context, arquivo: File, pedirNuvem: Boolean, salvoLocal: Boolean = true): ResultadoSalvamento {
        val caminho = arquivo.absolutePath
        val (salvoNuvem, destinoNuvem, msgNuvem) = resolverNuvem(context, arquivo, pedirNuvem)
        val msg = buildString {
            append("Salvo localmente em: ").append(caminho)
            if (pedirNuvem) append(" | ").append(msgNuvem)
        }
        return ResultadoSalvamento(arquivo, caminho, salvoLocal, salvoNuvem, destinoNuvem, msg)
    }

    private fun resolverNuvem(context: Context, arquivo: File, pedirNuvem: Boolean): Triple<Boolean, String?, String> {
        if (!pedirNuvem) return Triple(false, null, "Nuvem nao solicitada")
        // Honesto: sem integracao real configurada/confirmada, nao fingir upload.
        val tokenGithub = runCatching {
            context.applicationContext.getSharedPreferences("copilot_free_models_2026", Context.MODE_PRIVATE)
                .getString("key_github", "")?.trim().orEmpty()
        }.getOrDefault("")
        val temCloudSync = runCatching {
            Class.forName("com.seuprojeto.copilot.data.memory.CloudProgressSyncEngine")
            true
        }.getOrDefault(false)
        return when {
            tokenGithub.isNotBlank() -> Triple(false, null, "GitHub conectado, mas upload automatico deste arquivo nao foi solicitado/configurado; mantido local em ${arquivo.absolutePath}")
            temCloudSync -> Triple(false, null, "Cloud sync presente, mas destino nao configurado para este arquivo; mantido local em ${arquivo.absolutePath}")
            else -> Triple(false, null, "Nenhuma integracao de nuvem configurada; mantido local em ${arquivo.absolutePath}")
        }
    }

    // Alias solicitado: salvarArquivoReal(...)
    fun salvarArquivoReal(
        context: Context,
        origem: File,
        subpasta: String,
        colecao: ColecaoPublica,
        mimeType: String,
        pedirNuvem: Boolean = false
    ) = salvarArquivoExistente(context, origem, subpasta, colecao, mimeType, pedirNuvem)
}
