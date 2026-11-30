package com.seuprojeto.copilot.automation.engine

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.seuprojeto.copilot.CryptoVault
import com.seuprojeto.copilot.MascotProgressSave
import com.seuprojeto.copilot.services.external.SocialMultiverseBridge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Módulos da Geracao v7.0 (Global Network & MT5 Shield):
 *  1. Escudo Economico MT5 (calendario economico -> Hub -> Expert Advisor)
 *  2. Backup Zero-Knowledge PQC na nuvem (servidor so armazena cifrado)
 *  3. Alerta estendido para Smartwatch (Wear OS)
 */
object V7HyperModules {

    private fun urlLimpa(url: String) = url.trimEnd('/')

    /** Ativa/desativa o Escudo Economico no Hub antes de eventos 3-Touros. */
    suspend fun acionarEscudoNoticiasMt5(
        urlHub: String,
        tokenHub: String,
        ativo: Boolean,
        motivoEvento: String,
        minutosBloqueio: Int = 15
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val conn = (URL("${urlLimpa(urlHub)}/v7/mt5/escudo").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 6000
                readTimeout = 8000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                if (tokenHub.isNotBlank()) setRequestProperty("X-Copilot-Token", tokenHub)
            }
            val body = JSONObject().apply {
                put("ativo", ativo)
                put("motivo", motivoEvento)
                put("minutos_duracao", minutosBloqueio)
            }
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            conn.responseCode in 200..299
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Backup Zero-Knowledge: cifra o save completo (PBKDF2/AES via CryptoVault)
     * e envia apenas o pacote cifrado ao Hub. O servidor nunca ve o conteudo.
     */
    suspend fun sincronizarBackupZeroKnowledge(
        context: Context,
        urlHub: String,
        jsonProgressoCompleto: String? = null,
        senhaMestreUsuario: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val json = jsonProgressoCompleto ?: MascotProgressSave.exportJson(context)
            val pacote = "PQC_V1:" + CryptoVault.encrypt(json)
            val meuId = SocialMultiverseBridge.obterIdUnicoUsuario(context)

            val conn = (URL("${urlLimpa(urlHub)}/v7/backup/salvar").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8000
                readTimeout = 10000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
            val body = JSONObject().apply {
                put("usuario_id", meuId)
                put("pacote_pqc_cifrado", pacote)
            }
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            conn.responseCode in 200..299
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Baixa o backup cifrado (PQC_V1:) da nuvem pelo ID do piloto e restaura o save.
     */
    suspend fun restaurarBackupZeroKnowledge(
        context: Context,
        urlHub: String,
        idPilotoAntigo: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val idLimpo = idPilotoAntigo.trim().uppercase()
            val conn = (URL("${urlLimpa(urlHub)}/v7/backup/restaurar/$idLimpo").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 10000
            }
            if (conn.responseCode !in 200..299) {
                return@withContext Result.failure(Exception("Backup nao encontrado para $idLimpo"))
            }
            val resposta = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val pacote = resposta.getString("pacote").removePrefix("PQC_V1:")
            val json = CryptoVault.decrypt(pacote)
                ?: return@withContext Result.failure(Exception("Falha ao decifrar o backup."))
            val ok = MascotProgressSave.importJson(context, json)
            if (!ok) return@withContext Result.failure(Exception("Backup decifrado, mas o save foi rejeitado."))
            Result.success(json)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Alerta Wear OS: roteado para a notificacao canonica unica (sem IDs aleatorios/spam). */
    fun enviarAlertaParaSmartwatch(context: Context, titulo: String, mensagem: String) {
        runCatching {
            com.seuprojeto.copilot.data.memory.CentralEventHub.registrar(
                com.seuprojeto.copilot.data.memory.CategoriaEvento.SISTEMA,
                titulo.take(80),
                mensagem.take(240)
            )
            RealtimeNotificationCommandCenter.atualizarNotificacaoAgora(context.applicationContext)
        }
    }
}
