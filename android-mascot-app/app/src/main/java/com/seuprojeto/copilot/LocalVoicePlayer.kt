package com.seuprojeto.copilot

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import java.io.File

/**
 * Player local para vozes personalizadas/baixadas (arquivos).
 * Fallback para TTS é responsabilidade do chamador.
 */
class LocalVoicePlayer(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val extensoesSuportadas = setOf("wav", "mp3", "ogg", "m4a", "aac", "3gp", "flac")

    fun validarArquivoVoz(caminho: String?): Boolean {
        if (caminho.isNullOrBlank()) return false
        return try {
            val arquivo = File(caminho)
            if (!arquivo.exists() || !arquivo.isFile || arquivo.length() <= 0L) return false
            val ext = arquivo.extension.lowercase()
            ext in extensoesSuportadas
        } catch (_: Exception) {
            false
        }
    }

    fun reproduzirOuFallback(
        caminhoArquivoLocal: String?,
        textoFallback: String,
        modoLivreSilencioso: Boolean,
        onAcionarTtsFallback: (String) -> Unit,
        onInicioFala: (audioSessionId: Int) -> Unit = {},
        onFimFala: () -> Unit = {}
    ) {
        // Não interfere com mídia externa/estado silencioso solicitado
        if (modoLivreSilencioso) return

        pararInterno(notifyEnd = false)

        if (validarArquivoVoz(caminhoArquivoLocal)) {
            try {
                val mp = MediaPlayer()
                mediaPlayer = mp
                mp.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_ASSISTANT)
                        .build()
                )
                mp.setDataSource(caminhoArquivoLocal!!)
                mp.setOnPreparedListener { prepared ->
                    try {
                        val sid = try { prepared.audioSessionId } catch (_: Exception) { 0 }
                        onInicioFala(sid)
                        prepared.start()
                    } catch (_: Exception) {
                        pararInterno(notifyEnd = false)
                        mainHandler.post { onAcionarTtsFallback(textoFallback) }
                    }
                }
                mp.setOnCompletionListener {
                    onFimFala()
                    pararInterno(notifyEnd = false)
                }
                mp.setOnErrorListener { _, _, _ ->
                    pararInterno(notifyEnd = false)
                    mainHandler.post { onAcionarTtsFallback(textoFallback) }
                    true
                }
                mp.prepareAsync()
                return
            } catch (_: Exception) {
                pararInterno(notifyEnd = false)
            }
        }

        onAcionarTtsFallback(textoFallback)
    }

    fun parar() {
        pararInterno(notifyEnd = false)
    }

    private fun pararInterno(notifyEnd: Boolean) {
        try {
            mediaPlayer?.let { mp ->
                try { if (mp.isPlaying) mp.stop() } catch (_: Exception) {}
                try { mp.reset() } catch (_: Exception) {}
                try { mp.release() } catch (_: Exception) {}
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
        }
    }
}
