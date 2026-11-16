/**
 * Gerenciador de vozes baixadas/importadas (registro local e metadados).
 * Implementação segura/compilável: registra vozes personalizadas no catálogo local.
 * Download real de arquivos depende de URL/permissões/disponibilidade do dispositivo.
 */
package com.seuprojeto.copilot

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.util.Log
import java.io.File
import java.security.MessageDigest

enum class StatusDownload {
    AGUARDANDO, BAIXANDO, CONCLUIDO, FALHOU, JA_EXISTE
}

data class BaixadoVoceMetadata(
    val voiceId: String,
    val rotulo: String,
    val pitch: Float = 1.0f,
    val rate: Float = 1.0f,
    val provedor: String = "download_customizado",
    val source: String = "",
    val sha256: String = ""
)

object VoiceDownloader {

    fun voicesDir(context: Context): File = File(context.filesDir, "voices").apply { mkdirs() }

    fun calcularHashSHA256(arquivo: File): String? = try {
        val digest = MessageDigest.getInstance("SHA-256")
        arquivo.inputStream().use { input ->
            val buf = ByteArray(8192)
            while (true) {
                val n = input.read(buf)
                if (n <= 0) break
                digest.update(buf, 0, n)
            }
        }
        digest.digest().joinToString("") { "%02x".format(it) }
    } catch (e: Exception) {
        com.seuprojeto.copilot.data.memory.CentralEventHub.registrar(com.seuprojeto.copilot.data.memory.CategoriaEvento.ALERTA, "Falha ao calcular hash da voz", e.message ?: "erro")
        null
    }

    /** Registra uma voz no catálogo local (CustomVoiceLibrary). */
    fun registrarNovaVoce(context: Context, metadata: BaixadoVoceMetadata, asLocalFile: Boolean = false) {
        try {
            val tipo = if (asLocalFile) VoiceSourceType.LOCAL_FILE else VoiceSourceType.URL
            val profile = CustomVoiceProfile(
                id = metadata.voiceId.ifBlank { "voice_${System.currentTimeMillis()}" },
                name = metadata.rotulo.ifBlank { metadata.voiceId.ifBlank { "Voz personalizada" } },
                sourceType = tipo,
                source = metadata.source.ifBlank { metadata.voiceId },
                provider = metadata.provedor,
                language = "pt-BR",
                tags = listOf("custom", "download"),
                funVoice = metadata.rotulo.contains("fun", true) || metadata.rotulo.contains("engra", true),
                notes = "Registrada por VoiceDownloader" + if (metadata.sha256.isNotBlank()) " · sha256:${metadata.sha256.take(12)}" else ""
            )
            CustomVoiceLibrary.addImported(context, profile)
            CustomVoiceLibrary.select(context, profile)
            // Se corresponder a persona built-in, aplica
            runCatching { CopilotSettings.voicePersona = VoicePersona.porId(profile.name) }
            com.seuprojeto.copilot.data.memory.CentralEventHub.registrar(com.seuprojeto.copilot.data.memory.CategoriaEvento.IA_VOZ, "Voz registrada", profile.id)
        } catch (e: Exception) {
            com.seuprojeto.copilot.data.memory.CentralEventHub.registrar(com.seuprojeto.copilot.data.memory.CategoriaEvento.ALERTA, "Erro ao registrar voz", e.message ?: "erro")
        }
    }

    /**
     * Agenda download via DownloadManager (quando possível) e registra metadados no catálogo.
     * Observação: o processamento automático pós-download pode variar por versão do Android.
     */
    fun iniciarDownload(context: Context, voiceId: String, url: String, rotulo: String? = null): StatusDownload {
        return try {
            val safeId = voiceId.ifBlank { "voice_${System.currentTimeMillis()}" }
            val nome = rotulo ?: safeId
            val destino = File(voicesDir(context), "$safeId.voice")
            if (destino.exists()) {
                val hash = calcularHashSHA256(destino) ?: ""
                registrarNovaVoce(context, BaixadoVoceMetadata(safeId, nome, source = destino.absolutePath, sha256 = hash, provedor = "local_existente"), asLocalFile = true)
                return StatusDownload.JA_EXISTE
            }

            if (url.isBlank()) {
                registrarNovaVoce(context, BaixadoVoceMetadata(safeId, nome, source = url, provedor = "custom_url"), asLocalFile = false)
                return StatusDownload.CONCLUIDO
            }

            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
            if (dm != null) {
                runCatching {
                    val req = DownloadManager.Request(Uri.parse(url))
                        .setTitle("Voz: $nome")
                        .setDescription("Baixando voz personalizada para o Copilot Ultra")
                        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
                        .setAllowedOverMetered(true)
                        .setAllowedOverRoaming(true)
                    // Tenta salvar em Downloads público para compatibilidade ampla
                    req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "copilot_voices/$safeId.voice")
                    dm.enqueue(req)
                }.onFailure {
                    // fallback: apenas registrar URL
                    com.seuprojeto.copilot.data.memory.CentralEventHub.registrar(com.seuprojeto.copilot.data.memory.CategoriaEvento.SISTEMA, "Download indisponivel; URL registrada", it.message ?: "erro")
                }
            }

            // Registra no catálogo como voz por URL/baixa em andamento
            registrarNovaVoce(context, BaixadoVoceMetadata(safeId, nome, source = url, provedor = "download_url"), asLocalFile = false)
            StatusDownload.BAIXANDO
        } catch (e: Exception) {
            com.seuprojeto.copilot.data.memory.CentralEventHub.registrar(com.seuprojeto.copilot.data.memory.CategoriaEvento.ALERTA, "Falha ao iniciar download de voz", e.message ?: "erro")
            StatusDownload.FALHOU
        }
    }
}

/** Função utilitária compatível com chamadas existentes. */
fun baixarNovaVoce(
    context: Context,
    voiceId: String,
    url: String,
    rotulo: String? = null
) {
    VoiceDownloader.iniciarDownload(context, voiceId, url, rotulo)
}

object VoiceDownloaderInstance {
    fun get(context: Context): VoiceDownloader = VoiceDownloader
}

