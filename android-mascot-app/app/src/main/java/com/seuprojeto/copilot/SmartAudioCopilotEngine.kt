/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class SmartAudioCopilotEngine(
    private val context: Context,
    private val onCommandHeard: (String) -> Unit,
) {
    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private var isMascotSpeaking = false  // trava anti-eco absoluta
    private var isListening = false
    val isCurrentlyListening: Boolean get() = isListening

    // Hook para a animacao de fala do mascote (lip-sync)
    var onSpeakingStateChanged: ((Boolean) -> Unit)? = null

    init {
        initTtsWithEchoLock()
    }

    private fun initTtsWithEchoLock() {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("pt", "BR")
                tts?.setSpeechRate(1.12f)
                aplicarPersona()

                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
                tts?.setAudioAttributes(attrs)

                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        isMascotSpeaking = true
                        onSpeakingStateChanged?.invoke(true)
                        mainHandler.post { recognizer?.cancel() }
                        requestDuckingFocus(true)
                    }

                    override fun onDone(utteranceId: String?) {
                        onSpeakingStateChanged?.invoke(false)
                        releaseTtsAndRestoreFocus()
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        onSpeakingStateChanged?.invoke(false)
                        releaseTtsAndRestoreFocus()
                    }
                })
            }
        }
    }

    private fun releaseTtsAndRestoreFocus() {
        requestDuckingFocus(false)
        // Aguarda a reverberacao antes de liberar novo ciclo
        mainHandler.postDelayed({
            isMascotSpeaking = false
        }, 350L)
    }

    fun speak(text: String) {
        if (text.isBlank()) return
        if (!CopilotSettings.vozAtiva) return
        isMascotSpeaking = true
        onSpeakingStateChanged?.invoke(true)
        mainHandler.post { recognizer?.cancel() }
        val utteranceId = "utt_${System.currentTimeMillis()}"
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    /**
     * Aplica a personalidade de voz escolhida (Anime / Cinema / Mecha / Robotico).
     * Timbre e velocidade vem de CopilotSettings.voicePersona.
     */
    fun aplicarPersona() {
        CopilotSettings.init(context)
        val persona = CopilotSettings.voicePersona
        tts?.setPitch(persona.pitch)
        tts?.setSpeechRate(persona.rate)
    }

    // Push-to-Talk: abre o microfone UMA vez para uma unica frase
    fun listenOnce() {
        if (isMascotSpeaking) return
        if (isListening) {
            stopListening()
            return
        }
        isListening = true
        mainHandler.post { startRecognizer() }
    }

    fun stopListening() {
        isListening = false
        mainHandler.post {
            try {
                recognizer?.cancel()
                recognizer?.destroy()
                recognizer = null
            } catch (_: Exception) {
            }
        }
    }

    private fun startRecognizer() {
        try {
            recognizer?.destroy()
            recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val best = matches?.firstOrNull()?.lowercase(Locale("pt", "BR"))
                        if (!best.isNullOrBlank()) {
                            val cmd = best.removePrefix("mascote").trim()
                            onCommandHeard(if (cmd.isEmpty()) "ativar" else cmd)
                        }
                        stopListening()
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        // intencionalmente vazio: nada de alinganhamento automatico
                    }

                    override fun onError(error: Int) {
                        // Silencio, erro ou fala perdida: fecha o microfone limpo
                        stopListening()
                    }

                    override fun onReadyForSpeech(params: Bundle?) {}
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            recognizer?.startListening(intent)
        } catch (_: Exception) {
            stopListening()
        }
    }

    private fun requestDuckingFocus(duck: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                ).build()
            if (duck) audioManager.requestAudioFocus(focusRequest)
            else audioManager.abandonAudioFocusRequest(focusRequest)
        }
    }

    fun shutdown() {
        stopListening()
        tts?.shutdown()
    }
}
