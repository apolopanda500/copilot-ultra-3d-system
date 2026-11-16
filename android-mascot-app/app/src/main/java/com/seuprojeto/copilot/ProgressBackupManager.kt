package com.seuprojeto.copilot

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

data class BackupImportResult(
    val sucesso: Boolean,
    val mensagem: String,
    val payloadJson: String? = null
)

/**
 * Exporta/importa MascotProgressSave criptografado via CryptoVault,
 * com sanitização, schema/versionamento e checksum de integridade.
 */
object ProgressBackupManager {

    private const val SCHEMA_VERSION = 1
    private const val SCHEMA_NAME = "copilot_mascot_profile_backup"
    // Nunca incluir segredos/tokens no backup
    private val CHAVES_SENSIVEIS = setOf(
        "COPILOT_TOKEN", "ApiToken", "x-token", "token", "password", "senha",
        "secret", "apiKey", "apikey", "salt", "iv", "authorization"
    )

    fun exportarBackupCriptografado(
        context: Context,
        jsonPerfilSave: String = MascotProgressSave.exportJson(context),
        criptografarFunc: (String) -> String = { CryptoVault.encrypt(it) },
        nomeArquivo: String = "copilot_ultra_backup_v${SCHEMA_VERSION}_${System.currentTimeMillis()}.enc"
    ): Result<File> {
        return try {
            val jsonLimpo = sanitizarJson(JSONObject(jsonPerfilSave.ifBlank { "{}" }))
            val payloadString = jsonLimpo.toString()
            val sha256 = calcularSha256(payloadString)

            val envelope = JSONObject().apply {
                put("schemaName", SCHEMA_NAME)
                put("schemaVersion", SCHEMA_VERSION)
                put("timestamp", System.currentTimeMillis())
                put("checksumSha256", sha256)
                put("payload", payloadString)
            }

            val conteudoCriptografado = criptografarFunc(envelope.toString())
            val pastaBackups = File(context.getExternalFilesDir(null), "backups").apply {
                if (!exists()) mkdirs()
            }
            val arquivoDestino = File(pastaBackups, nomeArquivo)
            arquivoDestino.writeText(conteudoCriptografado, Charsets.UTF_8)

            Result.success(arquivoDestino)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun importarBackupCriptografado(
        context: Context,
        arquivoBackup: File,
        descriptografarFunc: (String) -> String? = { CryptoVault.decrypt(it) },
        onAplicarSaveValidado: (String) -> Boolean = { payload -> MascotProgressSave.importJson(context, payload) }
    ): BackupImportResult {
        if (!arquivoBackup.exists() || !arquivoBackup.isFile || arquivoBackup.length() == 0L) {
            return BackupImportResult(false, "Arquivo de backup inválido ou vazio.")
        }

        // Snapshot para rollback
        val snapshotAnterior = try { MascotProgressSave.exportJson(context) } catch (_: Exception) { "{}" }

        return try {
            val textoCriptografado = arquivoBackup.readText(Charsets.UTF_8)
            val textoClaro = descriptografarFunc(textoCriptografado)
                ?: return BackupImportResult(false, "Não foi possível descriptografar (chave/dispositivo diferente ou arquivo inválido).")

            val envelope = JSONObject(textoClaro)
            val schemaName = envelope.optString("schemaName", "")
            val versao = envelope.optInt("schemaVersion", -1)
            if (schemaName.isNotBlank() && schemaName != SCHEMA_NAME) {
                return BackupImportResult(false, "Tipo de backup incompatível.")
            }
            if (versao < 1 || versao > SCHEMA_VERSION) {
                return BackupImportResult(false, "Versão de backup incompatível (v$versao).")
            }

            val payload = envelope.optString("payload", "")
            val checksumEsperado = envelope.optString("checksumSha256", "")
            val checksumAtual = calcularSha256(payload)

            if (payload.isBlank() || checksumEsperado.isBlank() || !checksumEsperado.equals(checksumAtual, ignoreCase = true)) {
                return BackupImportResult(false, "Falha de integridade: backup corrompido ou adulterado.")
            }

            val aplicado = onAplicarSaveValidado(payload)
            if (aplicado) {
                BackupImportResult(true, "Progresso restaurado com sucesso!", payload)
            } else {
                // rollback
                try { MascotProgressSave.importJson(context, snapshotAnterior) } catch (_: Exception) {}
                BackupImportResult(false, "Rollback executado: erro ao aplicar dados no save.")
            }
        } catch (e: Exception) {
            try { MascotProgressSave.importJson(context, snapshotAnterior) } catch (_: Exception) {}
            BackupImportResult(false, "Erro ao importar backup: ${e.message ?: "formato inválido"}")
        }
    }

    fun listarBackups(context: Context): List<File> {
        val pastaBackups = File(context.getExternalFilesDir(null), "backups")
        if (!pastaBackups.exists()) return emptyList()
        return pastaBackups.listFiles { f -> f.isFile && f.extension.equals("enc", true) }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    private fun sanitizarJson(origem: JSONObject): JSONObject {
        val limpo = JSONObject()
        val keys = origem.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            if (CHAVES_SENSIVEIS.any { k.contains(it, ignoreCase = true) }) continue
            val valor = origem.opt(k) ?: continue
            limpo.put(k, when (valor) {
                is JSONObject -> sanitizarJson(valor)
                else -> valor
            })
        }
        return limpo
    }

    private fun calcularSha256(texto: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(texto.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
