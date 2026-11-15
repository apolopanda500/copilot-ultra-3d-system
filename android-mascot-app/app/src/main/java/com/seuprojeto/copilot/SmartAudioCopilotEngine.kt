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

    // ---- Wake-word (ouvidos sempre atentos): escuta contínua e reage a "mascote"/"copilot" ----
    var onWakeWordDetected: (() -> Unit)? = null
    private var wakeWordMode = false
    private var wakeWordRestartAttempts = 0
    @Volatile private var commandHandledInSession = false
    // Chave de ativação: SOMENTE "mascote" (palavra única eleita pelo humano)
    private val wakeWordKeys = listOf("mascote", "ei mascote", "ok mascote", "fala mascote", "oi mascote")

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
                    .setUsage(AudioAttributes.USAGE_ASSISTANT)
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
            // Wake-word: retoma a escuta contínua assim que o mascote termina de falar
            if (wakeWordMode && !isListening) scheduleWakeWordRestart(250L)
        }, 350L)
    }

    fun speak(text: String) {
        if (text.isBlank()) return
        if (!CopilotSettings.vozAtiva) return
        // Se houver mídia tocando, evita falar automaticamente por cima (TTS pode disputar áudio em alguns devices).
        try {
            val am = context.getSystemService(android.content.Context.AUDIO_SERVICE) as android.media.AudioManager
            if (am.isMusicActive) return
        } catch (_: Exception) {}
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
            // Em modo wake-word, "parar" apenas pausa o ciclo; o usuário pode religar via UI
            if (!wakeWordMode) stopListening() else stopWakeWord()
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

    /** Inicia escuta contínua por wake-word ("mascote"/"copilot"). */
    fun startWakeWord() {
        // Em modo livre: wake-word DESLIGADO — não interfere com música/YouTube
        if (ModosTrabalho.ehLivre(context)) {
            wakeWordMode = false
            return
        }
        wakeWordMode = true
        wakeWordRestartAttempts = 0
        if (isMascotSpeaking || isListening) return
        if (isMediaActive()) {
            scheduleWakeWordRestart(3000L)
            return
        }
        isListening = true
        mainHandler.post { startRecognizer() }
    }

    /** Para a escuta contínua por wake-word. */
    fun stopWakeWord() {
        wakeWordMode = false
        stopListening()
    }

    fun isWakeWordActive(): Boolean = wakeWordMode

    private fun scheduleWakeWordRestart(delayMs: Long = 350L) {
        if (!wakeWordMode) return
        mainHandler.postDelayed({
            if (!wakeWordMode || isMascotSpeaking || isListening) return@postDelayed
            if (isMediaActive()) {
                scheduleWakeWordRestart(3000L)
                return@postDelayed
            }
            isListening = true
            startRecognizer()
        }, delayMs)
    }

    private fun isMediaActive(): Boolean = try {
        audioManager.isMusicActive
    } catch (_: Exception) {
        false
    }

    private fun startRecognizer() {
        // Nunca abrir microfone automaticamente com mídia tocando: o reconhecimento
        // rouba áudio focus e pausa YouTube/música. Escuta manual (push-to-talk) é permitida.
        if (isMediaActive() && wakeWordMode) {
            isListening = false
            scheduleWakeWordRestart(3000L)
            return
        }
        commandHandledInSession = false
        try {
            recognizer?.destroy()
            recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onResults(results: Bundle?) {
                        isListening = false
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val best = matches?.firstOrNull()?.lowercase(Locale("pt", "BR")).orEmpty()
                        android.util.Log.i("CopilotVoice", "RECONHECEU (wake): \"$best\"")
                        try {
                            if (wakeWordMode) {
                                if (!commandHandledInSession) handleWakeWordResult(best)
                                else scheduleWakeWordRestart(250L)
                            } else {
                                if (best.isNotBlank()) {
                                    val cmd = best.removePrefix("mascote").removePrefix("copiloto").removePrefix("copilot").trim()
                                    onCommandHeard(if (cmd.isEmpty()) "ativar" else cmd)
                                }
                            }
                        } catch (t: Throwable) {
                            android.util.Log.e("CopilotVoice", "Falha ao tratar o comando reconhecido", t)
                            if (wakeWordMode) scheduleWakeWordRestart(400L)
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        if (!wakeWordMode || commandHandledInSession) return
                        val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()?.lowercase(Locale("pt", "BR")).orEmpty()
                        if (partial.isBlank()) return
                        val normal = partial.trim()
                        val key = wakeWordKeys.firstOrNull { k ->
                            normal == k || normal.startsWith("$k ") || normal.contains(" $k ") || normal.endsWith(" $k")
                        }
                        if (key != null) {
                            onWakeWordDetected?.invoke()
                            val idx = normal.indexOf(key)
                            val resto = normal.substring(idx + key.length).trim().trimStart(',', '.', ':', ';', '-', '—')
                            if (resto.isNotBlank() && resto.split("\\s+".toRegex()).size >= 1) {
                                commandHandledInSession = true
                                try { recognizer?.stopListening() } catch (_: Exception) {}
                                onCommandHeard(resto)
                            }
                        }
                    }

                    override fun onError(error: Int) {
                        isListening = false
                        if (wakeWordMode) {
                            // Silêncio/no-match são normais aguardando "Mascote": retoma rápido para tempo real
                            val backoff = when (error) {
                                SpeechRecognizer.ERROR_RECOGNIZER_BUSY,
                                SpeechRecognizer.ERROR_CLIENT -> 700L
                                SpeechRecognizer.ERROR_NO_MATCH,
                                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> 250L
                                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> return
                                SpeechRecognizer.ERROR_NETWORK,
                                SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
                                SpeechRecognizer.ERROR_SERVER -> 900L
                                else -> 400L
                            }
                            wakeWordRestartAttempts = (wakeWordRestartAttempts + 1).coerceAtMost(10)
                            scheduleWakeWordRestart(backoff)
                        }
                    }

                    override fun onReadyForSpeech(params: Bundle?) {
                        if (wakeWordMode) wakeWordRestartAttempts = 0
                    }
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {
                        // Em push-to-talk aguardamos onResults/onError; em wake-word o reinício fica no handler acima
                    }
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                // Tecnologia Google: modelo livre on-line (mais preciso que offline)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, false)
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context?.packageName ?: "com.seuprojeto.copilot")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "pt-BR")
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                if (wakeWordMode) {
                    // Resposta rápida: detecta "Mascote ..." e finaliza sem longas esperas
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 900L)
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 700L)
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 300L)
                } else {
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1200L)
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 900L)
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 300L)
                }
            }
            recognizer?.startListening(intent)
        } catch (_: Exception) {
            isListening = false
            if (wakeWordMode) scheduleWakeWordRestart(1500L)
        }
    }

    private fun handleWakeWordResult(texto: String) {
        if (texto.isBlank()) {
            scheduleWakeWordRestart(250L)
            return
        }
        val normal = texto.lowercase(Locale("pt", "BR")).trim()
        // REGRA DE OURO: NUNCA executa nada sem a palavra-chave "mascote".
        // Usa detecção por palavra (evita falso positivo em ruído/texto aleatório).
        val key = wakeWordKeys.firstOrNull { k ->
            normal == k || normal.startsWith("$k ") || normal.contains(" $k ") || normal.endsWith(" $k")
        }
        if (key != null) {
            val idx = normal.indexOf(key)
            val resto = normal.substring(idx + key.length).trim().trimStart(',', '.', ':', ';', '-', '—')
            onWakeWordDetected?.invoke()
            if (resto.isNotBlank()) onCommandHeard(resto)
            scheduleWakeWordRestart(250L)
            return
        }
        // Sem "mascote": ignora e volta a aguardar rapidamente (tempo real)
        scheduleWakeWordRestart(350L)
    }

    private fun requestDuckingFocus(duck: Boolean) {
        // Não solicitar áudio focus: evita pausar/abaixar música e YouTube.
        // O anti-eco é tratado cancelando o reconhecimento durante a fala.
    }

    fun shutdown() {
        stopListening()
        tts?.shutdown()
    }
}
