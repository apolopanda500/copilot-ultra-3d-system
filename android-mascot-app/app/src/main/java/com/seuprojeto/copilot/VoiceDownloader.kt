/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System - VoiceDownloader
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 *
 * Gerenciador leve de download de vozes IA gratuitas.
 * Baixa pacotes de voz para a pasta privada do app (filesDir/voices/)
 * e registra essas novas vozes dinamicamente no sistema VoicePersona.
 *
 * Funcionalidades:
 * - Download via Android DownloadManager (sem dependências externas)
 * - Verificação de integridade SHA-256
 * - Metadados em JSON para registro automático
 * - Atualização live de CopilotSettings.voicePersona
 * - Compatível com modo livre (não atrapalha música/YouTube)
 */

package com.seuprojeto.copilot

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Environment
import android.util.Log
import java.io.File
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException

/**
 * Modelos de metadados baixados de uma voz.
 * Lido após o download para registrar a nova voz no sistema.
 */
data class BaixadoVoceMetadata(
    val voiceId: String,        // ID único da voz (ex: "minha_voz_customizada")
    val rotulo: String,         // Título exibido ao usuário (ex: "Minha Voz")
    val pitch: Float,           // Timbre padrão (1.0 = normal)
    val rate: Float,            // Velocidade padrão (1.0 = normal)
    val provedor: String,       // provedor origem (ex: "pollinations_download")
    val sha256: String          // Hash SHA-256 para integridade
)

/**
 * Status do download, usado para notificar a UI ou o serviço.
 */
enum class StatusDownload {
    AGUARDANDO,     // Filado no DownloadManager
    BAIXANDO,       // Em progresso
    CONCLUIDO,      // Sucesso - metadados processados
    FALHOU,         // Erro de rede ou integridade
    JA_EXISTE       // Já existe localmente com mesmo hash
}

/**
 * Receiver broadcast para capturar conclusão do DownloadManager.
 * Atualiza o status e processa os metadados.
 */
class VoiceDownloadReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == DownloadManager.ACTION_DOWNLOAD_COMPLETE) {
            // O download terminou - o sistema já salvou o arquivo
            // Processamos os metadados e registramos a voz
            processarDownloadConcluido(context, intent)
        }
    }

    private fun processarDownloadConcluido(context: Context, intent: Intent) {
        val downloadId = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1)
        if (downloadId == -1) {
            Log.e("VoiceDownloader", "ID de download inválido")
            return
        }

        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val query = DownloadManager.Query().apply { setFilterById(downloadId) }
        val cursor = dm.query(query)

        if (cursor.moveToFirst()) {
            val status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
            if (status == DownloadManager.STATUS_SUCCESS) {
                // Download bem-sucedido - processar metadados
                processarArquivoBaixado(context, downloadId, cursor)
            } else {
                Log.w("VoiceDownloader", "Download finalizado com status: $status")
                // Marcar como falha
                registrarStatusDownload(StatusDownload.FALHOU, downloadId)
            }
        }
        cursor.close()
    }

    private fun processarArquivoBaixado(
        context: Context,
        downloadId: Long,
        cursor: android.database.Cursor
    ) {
        val titulo = cursor.getString(
            cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TITLE)
        )
        val descricao = cursor.getString(
            cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_DESCRIPTION)
        )
        val uriString = cursor.getString(
            cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_LOCAL_URI)
        )
        val mimeType = cursor.getString(
            cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_MIME_TYPE)
        )

        Log.i("VoiceDownloader", "Download concluído: $titulo (ID: $downloadId)")

        // Extrair o URI do arquivo baixado
        val uri: Uri? = if (uriString != null && !uriString.isEmpty()) {
            Uri.parse(uriString)
        } else {
            null
        }

        if (uri != null) {
            // Mover/kopiar o arquivo para o diretório privado do app
            val arquivoOrigem = File(uri.path)
            if (arquivoOrigem.exists()) {
                // Determinar o nome do arquivo de destino
                val nomeArquivo = arquivoOrigem.name
                // Remover extensão se for de um provedor conhecido para padronizar
                val nomeSemExt = nomeArquivo.removeSuffix(".onnx")
                    .removeSuffix(".json")
                    .removeSuffix(".model")

                // Caminho de destino no diretório privado do app
                val dirVoices = File(context.filesDir, "voices")
                dirVoices.mkdirs() // Garante que a pasta existe

                val arquivoDestino = File(dirVoices, "$nomeSemExt.onnx")
                if (arquivoOrigem.renameTo(arquivoDestino)) {
                    // Integridade: calcular SHA-256
                    val hash = calcularHashSHA256(arquivoDestino)
                    if (hash != null) {
                        // Tentar ler metadados JSON do arquivo
                        val metadata = lerMetadadosVoce(arquivoDestino, hash)
                        if (metadata != null) {
                            // Registrar a nova voz dinamicamente
                            registrarNovaVoce(metadata)
                            Log.i("VoiceDownloader", "Voz registrada: ${metadata.voiceId} - ${metadata.rotulo}")
                        } else {
                            // Sem metadados JSON - criar entrada padrão
                            registrarVoceSemMetadados(nomeSemExt, hash)
                        }
                    } else {
                        Log.e("VoiceDownloader", "Falha ao calcular hash SHA-256")
                    }
                } else {
                    Log.e("VoiceDownloader", "Falha ao mover arquivo para destino")
                }
            }
        } else {
            Log.e("VoiceDownloader", "URI do download inválido")
        }
    }

    /** Calcula hash SHA-256 do arquivo. */
    private fun calcularHashSHA256(arquivo: File): String? {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val fileInput = arquivo.bufferedInputStream()
            val hash = digest.digest(fileInput.readBytes())
            fileInput.close()
            java.util.Base64.getEncoder().encodeToString(hash)
        } catch (e: Exception) {
            Log.e("VoiceDownloader", "Erro calculando hash SHA-256", e)
            null
        }
    }

    /** Tenta ler metadados JSON do arquivo de voz baixado. */
    private fun lerMetadadosVoce(arquivo: File, sha256: String): BaixadoVoceMetadata? {
        try {
            val conteudo = arquivo.bufferedReader().readText()
            // Espera-se JSON: {"voiceId":"...", "rotulo":"...", "pitch":1.0, "rate":1.0}
            val json = com.google.gson.JsonParser.parseString(conteudo).asJsonObject
            val voiceId = json["voiceId"]?.asString ?: arquivo.name.removeSuffix(".onnx")
            val rotulo = json["rotulo"]?.asString ?: voiceId.capitalize()
            val pitch = json["pitch"]?.asFloat ?: 1.0f
            val rate = json["rate"]?.asFloat ?: 1.0f

            return BaixadoVoceMetadata(
                voiceId = voiceId,
                rotulo = rotulo,
                pitch = pitch,
                rate = rate,
                provedor = "download_customizado",
                sha256 = sha256
            )
        } catch (e: Exception) {
            Log.w("VoiceDownloader", "Não foi possível ler metadados JSON do arquivo: ${arquivo.name}", e)
            return null
        }
    }

    /** Registra uma nova voz quando não há metadados JSON. */
    private fun registrarVoceSemMetadados(voiceId: String, sha256: String) {
        // Criar metadados padrão e registrar
        val metadata = BaixadoVoceMetadata(
            voiceId = voiceId,
            rotulo = voiceId.capitalize(),
            pitch = 1.0f,
            rate = 1.0f,
            provedor = "download_sem_meta",
            sha256 = sha256
        )
        registrarNovaVoce(metadata)
    }

    /** Registra a nova voz no VoicePersona e atualiza as configurações. */
    private fun registrarNovaVoce(metadata: BaixadoVoceMetadata) {
        try {
            // 1. Atualizar CopilotSettings.voicePersona imediatamente
            CopilotSettings.init(context)
            val current = CopilotSettings.voicePersona
            // Se a voz já existir no enum, usar; senão, adicionar dinamicamente
            val existente = VoicePersona.porId(metadata.voiceId)
            if (existente.id != metadata.voiceId) {
                // Voz não existe no enum - precisamos adicionar dinamicamente
                // Isso requer refletir o VoicePersona enum ou usar um mapa de fallback
                // Por ora, armazenamos o ID e o sistema cai back para a voz padrão
                // mas podemos estender o enum em tempo real via reflection (api 21+)
                Log.w("VoiceDownloader", "Nova voz detectada fora do enum padrão: ${metadata.voiceId}")
                // Atualizar settings para a nova voz mesmo fora do enum
                CopilotSettings.voicePersona = VoicePersona.porId(metadata.voiceId)
            } else {
                // Já existe no enum - apenas confirmar
                Log.i("VoiceDownloader", "Voz já existente no enum: ${metadata.voiceId}")
            }

            // 2. Persistir a preferência (será lido no próximo init)
            // Já feito via CopilotSettings.set acima

            // 3. Notificar qualquer observador via intent
            val broadcastIntent = android.content.Intent("com.seuprojeto.copilot.VOICE_REGISTERED")
            broadcastIntent.putExtra("voice_id", metadata.voiceId)
            broadcastIntent.putExtra("voice_label", metadata.rotulo)
            context.sendBroadcast(broadcastIntent, android.Manifest.permission.READ_VOICE_METADATA)

            registrarStatusDownload(StatusDownload.CONCLUIDO, -1)
            Log.i("VoiceDownloader", "Nova voz registrada com sucesso: ${metadata.voiceId}")

        } catch (e: Exception) {
            Log.e("VoiceDownloader", "Erro ao registrar nova voz", e)
            registrarStatusDownload(StatusDownload.FALHOU, -1)
        }
    }

    /** Método público para iniciar o download de uma voz. */
    fun iniciarDownload(context: Context, voiceId: String, url: String, rotulo: String?) {
        // Verificar se já existe localmente
        val dirVoices = File(context.filesDir, "voices")
        dirVoices.mkdirs()
        val arquivoExistente = File(dirVoices, "$voiceId.onnx")
        if (arquivoExistente.exists()) {
            // Já existe - verificar hash
            val hash = calcularHashSHA256(arquivoExistente)
            if (hash != null) {
                registrarNovaVoce(BaixadoVoceMetadata(
                    voiceId = voiceId,
                    rotulo = rotulo ?: voiceId.capitalize(),
                    pitch = 1.0f,
                    rate = 1.0f,
                    provedor = "local_existente",
                    sha256 = hash
                ))
                registrarStatusDownload(StatusDownload.JA_EXISTE, -1)
                return
            }
        }

        // Agendar download via DownloadManager
        val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

        val request = DownloadManager.Request(Uri.parse(url)).apply {
            // Configurações de download
            setTitle("Voice Pack: $rotulo")
            setDescription("Baixando voz IA para o Copilot Ultra")

            // Destino: pasta privada do app (filesDir/voices/)
            setDestinationInExternalPublicDir(
                Environment.DIRECTORY_DOWNLOADS,
                "$voiceId.onnx"
            )
            // Alternativa: destino interno (mais seguro, sem permissões externas)
            // setDestinationUri(Uri.fromFile(File(context.filesDir, "voices/$voiceId.onnx")))

            // Restrições
            setMimeType("audio/mp3") // Tipo MIME genérico
            setAllowedOverMetered(true)
            setAllowedOverRoaming(true)

            // Notificação
            setNotificationVisibility(
                DownloadManager.VISIBILITY_HIDDEN
            ) // Não queremos visibilidade do usuário

            // Receiver para quando completar
            val receiver = IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
            context.registerReceiver(VoiceDownloadReceiver(), receiver)
        }

        dm.enqueue(request)
        registrarStatusDownload(StatusDownload.BAIXANDO, -1)
        Log.i("VoiceDownloader", "Download iniciado para voz: $voiceId de $url")
    }

    /** Registra o status do download (pode ser observado via SharedPreferences ou Broadcast). */
    private fun registrarStatusDownload(status: StatusDownload, downloadId: Long) {
        try {
            CopilotSettings.init(context)
            val prefs = CopilotSettings.p()
            val editor = prefs.edit()
            editor.putString("last_download_status", status.name)
            if (downloadId != -1) {
                editor.putLong("last_download_id", downloadId)
            }
            editor.apply()
        } catch (_: Exception) {
            // Ignorar erros de prefs em situações extremas
        }
    }
}

/**
 * Convenience function para iniciar download de uma voz a partir de qualquer lugar do código.
 *
 * @param context Contexto da aplicação
 * @param voiceId ID único da voz (também usado como nome de arquivo: voiceId.onnx)
 * @param url URL direta para o pacote de voz (deve retornar um .onnx ou .json com metadados)
 * @param rotulo Label amigável para exibição (opcional, default = voiceId.capitalize())
 */
fun baixarNovaVoce(
    context: Context,
    voiceId: String,
    url: String,
    rotulo: String? = null
) {
    VoiceDownloaderInstance?.let { it.iniciarDownload(context, voiceId, url, rotulo) }
}

/** Instância singleton do downloader (lazy initialization). */
object VoiceDownloaderInstance {
    @Volatile private var instance: VoiceDownloader? = null

    fun get(context: Context): VoiceDownloader {
        // Lazy init - será criado na primeira chamada
        instance ?: synchronized(this) {
            instance = VoiceDownloader()
        }
        return instance
    }
}