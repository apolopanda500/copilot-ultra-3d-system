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
    private val onWakeCommand: (comandoLimpo: String) -> Unit
) {
    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private var isEngineRunning = false
    private var isMascotSpeaking = false
    private val WAKE_WORD = "mascote"

    // Hook para o lip-sync (MascotOverlayService.setTalkingState)
    var onSpeakingStateChanged: ((Boolean) -> Unit)? = null

    init {
        initTtsWithEchoLock()
    }

    // 1. TTS com bloqueio imediato do microfone durante a reproducao
    private fun initTtsWithEchoLock() {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("pt", "BR")
                tts?.setSpeechRate(1.12f)

                val audioAttrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
                tts?.setAudioAttributes(audioAttrs)

                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        isMascotSpeaking = true
                        onSpeakingStateChanged?.invoke(true)
                        mainHandler.post { speechRecognizer?.cancel() }
                        requestDuckingFocus(true)
                    }

                    override fun onDone(utteranceId: String?) {
                        onSpeakingStateChanged?.invoke(false)
                        releaseTtsAndResumeListening()
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        onSpeakingStateChanged?.invoke(false)
                        releaseTtsAndResumeListening()
                    }
                })
            }
        }
    }

    private fun releaseTtsAndResumeListening() {
        requestDuckingFocus(false)
        // Aguarda 350ms de reverberacao antes de reabrir o microfone
        mainHandler.postDelayed({
            isMascotSpeaking = false
            if (isEngineRunning) startListeningCycle()
        }, 350L)
    }

    fun speak(text: String) {
        if (text.isBlank()) return
        isMascotSpeaking = true
        onSpeakingStateChanged?.invoke(true)
        mainHandler.post { speechRecognizer?.cancel() }
        val utteranceId = "msg_${System.currentTimeMillis()}"
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun startAlwaysOn() {
        if (isEngineRunning) return
        isEngineRunning = true
        mainHandler.post { startListeningCycle() }
    }

    fun stopAlwaysOn() {
        isEngineRunning = false
        mainHandler.post {
            speechRecognizer?.destroy()
            speechRecognizer = null
        }
    }

    // 2. Escuta continua compativel com outros apps abertos
    private fun startListeningCycle() {
        if (!isEngineRunning || isMascotSpeaking || CopilotCoreState.isSystemPaused) return

        try {
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onResults(results: Bundle?) {
                        if (isMascotSpeaking) return
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val bestMatch = matches?.firstOrNull {
                            it.lowercase(Locale("pt", "BR")).contains(WAKE_WORD)
                        }?.lowercase(Locale("pt", "BR"))

                        if (bestMatch != null) {
                            extractAndFireCommand(bestMatch)
                        }
                        scheduleRestart(150L)
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        if (isMascotSpeaking) return
                        val partial = partialResults
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()?.lowercase(Locale("pt", "BR")) ?: ""
                        if (partial.startsWith(WAKE_WORD)) {
                            MascotOverlayService.instance?.onWakeWordAlert()
                        }
                    }

                    override fun onError(error: Int) {
                        if (isMascotSpeaking) return
                        val retryDelay = if (error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY ||
                            error == SpeechRecognizer.ERROR_AUDIO
                        ) 1000L else 250L
                        scheduleRestart(retryDelay)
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
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 900L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 700L)
            }

            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            scheduleRestart(1000L)
        }
    }

    // 3. Filtro anti-confusao: so aceita "mascote" nas 2 primeiras palavras
    private fun extractAndFireCommand(heardSentence: String) {
        val words = heardSentence.trim().split("\\s+".toRegex())
        val wakeIndex = words.indexOfFirst { it.contains(WAKE_WORD) }

        if (wakeIndex in 0..1) {
            val command = words.drop(wakeIndex + 1).joinToString(" ").trim()
            onWakeCommand(if (command.isEmpty()) "ativar" else command)
        }
    }

    private fun scheduleRestart(delayMs: Long) {
        if (!isEngineRunning || isMascotSpeaking) return
        mainHandler.postDelayed({ startListeningCycle() }, delayMs)
    }

    // Abaixa o volume de outros apps enquanto o mascote responde (sem pausar)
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
        stopAlwaysOn()
        tts?.shutdown()
    }
}
