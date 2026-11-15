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

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.core.app.NotificationCompat
import androidx.dynamicanimation.animation.FloatValueHolder
import androidx.dynamicanimation.animation.SpringAnimation
import androidx.dynamicanimation.animation.SpringForce
import io.github.sceneview.SceneView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.regex.Pattern

class MascotOverlayService : Service() {

    // Lifecycle artificial para o sceneview renderizar dentro de um Service (sem Activity)
    private object ServiceLifecycleOwner : androidx.lifecycle.LifecycleOwner {
        private val registry = androidx.lifecycle.LifecycleRegistry(this).apply {
            currentState = androidx.lifecycle.Lifecycle.State.RESUMED
        }
        override val lifecycle: androidx.lifecycle.Lifecycle
            get() = registry
    }

    companion object {
        var instance: MascotOverlayService? = null
        const val ACTION_STOP = "com.seuprojeto.copilot.ACTION_STOP"
        // Interruptor compartilhado (importado do mascote-copilot): watchdog desarmavel.
        @Volatile var watchdogArmed: Boolean = true
        fun disarmWatchdog() { watchdogArmed = false }
        fun armWatchdog() { watchdogArmed = true }
    }

    private lateinit var wm: WindowManager
    private lateinit var params: WindowManager.LayoutParams
    private lateinit var rootContainer: FrameLayout
    private lateinit var avatarView: MascotAvatarView
    private var minimized = false
    private var beforeMinWidth = 260
    private var beforeMinHeight = 340
    private var beforeMinX = 80
    private var beforeMinY = 260
    private lateinit var visualEngine: MascotVisualEngine
    private lateinit var interactionController: MascotInteractionController
    private lateinit var presenceController: MascotPresenceController
    private lateinit var secretController: SecretUnlockController
    private lateinit var audioEngine: SmartAudioCopilotEngine
    private lateinit var hudView: MascotReactionHudView
    private lateinit var memoryDb: NeuralMemoryDatabase
    private var skeletalAnimator: MascotSkeletalAnimator? = null
    // Animacoes de "voo" ate um alvo (usadas pela IA). Ficam em campos para poder
    // CANCELAR quando o humano pega o mascote com o dedo.
    private var flightXAnim: SpringAnimation? = null
    private var flightYAnim: SpringAnimation? = null
    private var currentTargetFps: Float = 60f

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            AutoRevive.marcarDesejado(this, false)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onCreate() {
        super.onCreate()
        RealTimeSelfHealing.installGlobalCrashShield(this)
        instance = this
        startImmortalNotification()
        DynamicEndpointManager.syncFromCloud(this)
        // 24/7: se o Android matar o serviço, o alarme revive. Dia vira às 00:00 de SP.
        AutoRevive.marcarDesejado(this, true)
        MissionEngine.resetarDiaSePreciso(this)
        LivingMemory.garantirDigestDiario(this)

        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        // Descobre a maior taxa de atualizacao suportada pela tela (ate 120Hz)
        val maxRefreshRate = discoverMaxRefreshRate()

        // Janela minima: envolve so a silhueta do corpo do mascote
        // Mascote tocavel por padrao (janela pequena 260x340; fora dela, toques vao para o app de baixo)
        params = WindowManager.LayoutParams(
            190,
            247,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 80
            y = 260
            // Desbloqueia 120 FPS reais (ou o maximo da tela)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                preferredRefreshRate = maxRefreshRate
            }
        }

        // Container raiz: mascote desenhado em Canvas (sem SurfaceView) + camada de emojis
        rootContainer = FrameLayout(this).apply {
            isClickable = true
            isFocusable = false
        }
        rootContainer.setBackgroundColor(Color.TRANSPARENT)
        avatarView = MascotAvatarView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        rootContainer.addView(avatarView)

        // Banco de memoria local (SQLite) + HUD de particulas de energia
        memoryDb = NeuralMemoryDatabase(this)
        hudView = MascotReactionHudView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        rootContainer.addView(hudView)

        visualEngine = MascotVisualEngine(this, rootContainer, avatarView)

        // Motor de audio unificado: wake-word + TTS anti-eco + convivencia com outros apps
        audioEngine = SmartAudioCopilotEngine(this) { comandoLimpo ->
            WakeCommandDispatcher.dispatch(
                context = this,
                comando = comandoLimpo,
                voiceEngine = audioEngine,
                onSendToCloud = { cmd: String, visao: Boolean -> enviarParaNuvem(cmd, visao) }
            )
        }
        audioEngine.onSpeakingStateChanged = { falando -> setTalkingState(falando) }
        audioEngine.onWakeWordDetected = { onWakeWordAlert() }
        iniciarWakeWordSePermitido()

        secretController = SecretUnlockController(
            context = this,
            visualEngine = visualEngine,
            onProgressReaction = { _, _ -> /* reações já tratadas pelo controller */ },
            onModeUnlocked = { newMode ->
                val msg = if (newMode == CopilotMode.ULTRA_SECRET) "Modo Ultra ativado e pronto." else "Modo Normal restaurado."
                CopilotSettings.modoUltra = newMode == CopilotMode.ULTRA_SECRET
                aplicarConfiguracoes()
                audioEngine.speak(msg)
            }
        )

        presenceController = MascotPresenceController(
            windowManager = wm,
            rootContainer = rootContainer,
            params = params,
            screenWidthProvider = { realScreenWidth() },
            baseScaleProvider = { visualEngine.baseScale }
        )

        interactionController = MascotInteractionController(
            context = this,
            windowManager = wm,
            rootContainer = rootContainer,
            params = params,
            visualEngine = visualEngine,
            secretController = secretController,
            presenceController = presenceController,
            onAnnounceStatus = { mostrarStatusEmBolha() },
            onGrab = { cancelFlight() },
            isMinimized = { minimized },
            onRestoreFromCorner = { restoreFromCorner() },
            onMinimizeToCorner = { corner -> minimizeToCorner(corner) }
        )
        interactionController.attachToView()

        // Carrega a skin inicial do modo Normal
        CoroutineScope(Dispatchers.Main).launch {
            visualEngine.applySkin(
                MascotRpgEngine.getCurrentSkin(applicationContext, CopilotCoreState.currentMode)
            ) {
                visualEngine.activeNode?.let {
                    skeletalAnimator = MascotSkeletalAnimator(it)
                    presenceController.startOrganicIdleLife(it)
                }
            }
        }

        wm.addView(rootContainer, params)

        // Modo livre por padrão: mascote fantasma (não atrapalha toques)
        atualizarModoLivre()

        // Relogio de presenca humana: depois de N minutos sem ninguem tocar no
        // celular, o mascote passeia sozinho pela tela e comenta o ambiente.
        CopilotSettings.init(this)
        HumanIdleWatcher.configure(packageName)
        // Restaura o modo Ultra (persistente) ao subir o servico
        if (CopilotSettings.modoUltra) CopilotCoreState.currentMode = CopilotMode.ULTRA_SECRET
        audioEngine.aplicarPersona()
        iniciarPasseioOcioso()
        agendarEmojiPensamento()
        iniciarWatchdog()
    }

    // =====================================================================
    // PASSEIO LIVRE QUANDO O HUMANO SOME (>= 10 min sem toque)
    // =====================================================================

    private val passeioHandler = Handler(Looper.getMainLooper())
    private var passeioRunnable: Runnable? = null
    private var ultimaFalaOciosaMs = 0L
    private var caminhando = false

    // Watchdog interno (flag compartilhada watchdogArmed): monitora saúde do serviço
    private val watchdogHandler = Handler(Looper.getMainLooper())
    private var watchdogRunnable: Runnable? = null

    private fun iniciarPasseioOcioso() {
        pararPasseioOcioso()
        val r = object : Runnable {
            override fun run() {
                try {
                    if (!CopilotCoreState.isSystemPaused) {
                        val modoLivre = ModosTrabalho.ehLivre(applicationContext)
                        val podePassear = modoLivre || !CopilotSettings.modoLivreQuandoOcioso || HumanIdleWatcher.devePassearLivre()
                        if (podePassear) {
                            darUmPasseio()
                        }
                        // Modo livre: interações espontâneas visuais (sem tocar na tela do usuário)
                        if (modoLivre) {
                            try {
                                val emojis = listOf("😊", "🤔", "😄", "✨", "🎵", "👀", "🌟", "😌", "💭")
                                visualEngine.spawnEmojiReaction(emojis.random())
                            } catch (_: Exception) {}
                            try {
                                val roll = (0..99).random()
                                when {
                                    roll < 20 && ::avatarView.isInitialized -> {
                                        val x = (0..realScreenWidth()).random().toFloat()
                                        val y = (0..realScreenHeight()).random().toFloat()
                                        avatarView.olharPara(x, y)
                                    }
                                    roll < 35 && ::avatarView.isInitialized -> avatarView.acenar(700L)
                                    roll < 45 -> {
                                        val msgs = listOf("Por aqui...", "Tudo tranquilo ✨", "Só observando 👀", "Hmm...", "Modo livre")
                                        showBubble(msgs.random())
                                    }
                                    roll < 55 -> {
                                        try { presenceController.enterFreeRoamingMode(visualEngine.activeNode) } catch (_: Exception) {}
                                    }
                                }
                            } catch (_: Exception) {}
                        }
                        comentarSeOcioso()
                        // Autopilot 24/7: relógio, virada do dia em SP e memória viva.
                        AutopilotEngine.ciclo(applicationContext)
                    }
                } catch (_: Exception) {
                }
                passeioHandler.postDelayed(this, if (ModosTrabalho.ehLivre(applicationContext)) 14_000L else 22_000L)
            }
        }
        passeioRunnable = r
        passeioHandler.postDelayed(r, 10_000L)
    }

    private fun pararPasseioOcioso() {
        passeioRunnable?.let { passeioHandler.removeCallbacks(it) }
        passeioRunnable = null
    }

    /** Move a janela para um ponto aleatorio VALIDO da tela inteira (curva Bezier + sway). */
    private fun darUmPasseio() {
        if (caminhando) return
        caminhando = true
        val largura = realScreenWidth()
        val altura = realScreenHeight()
        val maxX = (largura - params.width).coerceAtLeast(0)
        val maxY = (altura - params.height).coerceAtLeast(0)

        // "passeioTotal" usa a tela inteira; senão mantém a faixa superior
        val alvoY = if (CopilotSettings.passeioTotal) (0..maxY).random()
        else (0..(maxY * 0.45f).toInt().coerceAtLeast(0)).random()
        val alvoX = (0..maxX).random()

        // Evita saltos minúsculos (parece nervoso)
        if (Math.abs(alvoX - params.x) < 120 && Math.abs(alvoY - params.y) < 120) {
            caminhando = false
            return
        }

        val startX = params.x.toFloat()
        val startY = params.y.toFloat()
        val destX = alvoX.toFloat()
        val destY = alvoY.toFloat()
        // Ponto de controle da curva de Bezier (arco suave) + leve balanço lateral
        val ctrlX = (startX + destX) / 2f + ((-80..80).random()).toFloat()
        val ctrlY = ((startY + destY) / 2f - (60..160).random()).coerceIn(0f, maxY.toFloat())

        visualEngine.activeNode?.playAnimation("Walk", 1f, true)
        if (::avatarView.isInitialized) avatarView.olharPara(destX, destY)

        flightXAnim?.cancel(); flightYAnim?.cancel()
        flightXAnim = null; flightYAnim = null

        val anim = android.animation.ValueAnimator.ofFloat(0f, 1f).apply {
            duration = (1100L..1800L).random()
            interpolator = android.view.animation.AccelerateDecelerateInterpolator()
            addUpdateListener { va ->
                val t = va.animatedValue as Float
                val inv = 1f - t
                // Quadrática: B(t) = (1-t)^2*P0 + 2(1-t)t*P1 + t^2*P2
                val x = inv * inv * startX + 2f * inv * t * ctrlX + t * t * destX
                // Oscilação vertical de passada (2 passos visíveis) — parece humano caminhando
                val passoBob = kotlin.math.sin(t * Math.PI * 4).toFloat() * 6f
                val y = inv * inv * startY + 2f * inv * t * ctrlY + t * t * destY + passoBob
                params.x = x.toInt().coerceIn(0, maxX)
                params.y = y.toInt().coerceIn(0, maxY)
                try { wm.updateViewLayout(rootContainer, params) } catch (_: Exception) {}
                // Sway corporal durante o passo (liga o motor visual) — mais amplo e orgânico
                try {
                    visualEngine.activeNode?.rotation = io.github.sceneview.math.Rotation(
                        kotlin.math.sin(t * Math.PI * 3).toFloat() * 4f,
                        (kotlin.math.sin(t * Math.PI * 4).toFloat() * 12f),
                        (kotlin.math.sin(t * Math.PI * 2).toFloat() * 4f)
                    )
                } catch (_: Exception) {}
            }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    caminhando = false
                    try { visualEngine.activeNode?.rotation = io.github.sceneview.math.Rotation(0f, 0f, 0f) } catch (_: Exception) {}
                    visualEngine.playIdleSafely()
                    if (ModosTrabalho.ehLivre(this@MascotOverlayService)) {
                        try {
                            val pensamentos = listOf("Hmm...", "Olhando ao redor 👀", "Tudo calmo", "✨", "💭")
                            showBubble(pensamentos.random())
                        } catch (_: Exception) {}
                    }
                }
                override fun onAnimationCancel(animation: android.animation.Animator) {
                    caminhando = false
                    try { visualEngine.activeNode?.rotation = io.github.sceneview.math.Rotation(0f, 0f, 0f) } catch (_: Exception) {}
                }
            })
        }
        anim.start()
    }

    /** Silencio proposital — o usuário nao quer o copiloto falando sem ele acionar. */
    private fun comentarSeOcioso() {
        // Nenhum audio automatico. Somente o usuario dispara as falas.
    }

    // =====================================================================
    // OUVIDOS (wake-word) + WATCHDOG + VISÃO
    // =====================================================================

    /** Liga/desliga o mic contínuo (wake-word) sob comando do humano. */
    fun aplicarWakeWord() {
        if (!::audioEngine.isInitialized) return
        try {
            // Em modo livre: wake-word sempre desabilitado, não interfere com música/YouTube
            if (ModosTrabalho.ehLivre(this)) {
                if (CopilotSettings.wakeWordAtivo) {
                    CopilotSettings.wakeWordAtivo = false
                }
                audioEngine.stopWakeWord()
                return
            }
            if (CopilotSettings.wakeWordAtivo) {
                iniciarWakeWordSePermitido()
            } else {
                audioEngine.stopWakeWord()
            }
        } catch (_: Exception) {}
    }

    private fun iniciarWakeWordSePermitido() {
        try {
            // Em modo livre: wake-word DESLIGADO — não interfere com música/YouTube
            if (ModosTrabalho.ehLivre(this)) {
                if (::audioEngine.isInitialized && audioEngine.isWakeWordActive()) audioEngine.stopWakeWord()
                return
            }
            // Fica aguardando a palavra-chave "Mascote" para ativar comandos de voz.
            if (!CopilotSettings.vozAtiva) {
                if (::audioEngine.isInitialized && audioEngine.isWakeWordActive()) audioEngine.stopWakeWord()
                return
            }
            // Não escuta continuamente com mídia tocando (evita roubar áudio focus e pausar vídeo/música)
            val am = getSystemService(android.content.Context.AUDIO_SERVICE) as android.media.AudioManager
            if (am.isMusicActive) {
                if (::audioEngine.isInitialized && audioEngine.isWakeWordActive()) audioEngine.stopWakeWord()
                return
            }
            val granted = androidx.core.content.ContextCompat.checkSelfPermission(
                this, android.Manifest.permission.RECORD_AUDIO
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) return
            if (!android.speech.SpeechRecognizer.isRecognitionAvailable(this)) return
            audioEngine.startWakeWord()
        } catch (_: Exception) {}
    }

    private fun iniciarWatchdog() {
        pararWatchdog()
        val r = object : Runnable {
            override fun run() {
                try {
                    if (watchdogArmed) {
                        // Saúde do overlay: se a view sumiu, tenta reanexar
                        try {
                            if (::rootContainer.isInitialized && rootContainer.parent == null && ::params.isInitialized) {
                                wm.addView(rootContainer, params)
                            }
                        } catch (_: Exception) {}
                        // Ouvidos: aguarda palavra-chave "Mascote" quando possível (sem mídia, voz ativa).
                        try {
                            if (::audioEngine.isInitialized) {
                                val am = getSystemService(android.content.Context.AUDIO_SERVICE) as android.media.AudioManager
                                if (!CopilotSettings.vozAtiva && audioEngine.isWakeWordActive()) {
                                    audioEngine.stopWakeWord()
                                } else if (am.isMusicActive && audioEngine.isWakeWordActive()) {
                                    audioEngine.stopWakeWord()
                                } else if (CopilotSettings.vozAtiva && !audioEngine.isWakeWordActive() && !am.isMusicActive) {
                                    iniciarWakeWordSePermitido()
                                }
                            }
                        } catch (_: Exception) {}
                        // Garante que AutoRevive continue agendado enquanto serviço desejado
                        try { AutoRevive.marcarDesejado(applicationContext, true) } catch (_: Exception) {}
                    }
                } catch (_: Exception) {}
                watchdogHandler.postDelayed(this, 30_000L)
            }
        }
        watchdogRunnable = r
        watchdogHandler.postDelayed(r, 30_000L)
    }

    private fun pararWatchdog() {
        watchdogRunnable?.let { watchdogHandler.removeCallbacks(it) }
        watchdogRunnable = null
    }

    private fun realScreenHeight(): Int {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return wm.currentWindowMetrics.bounds.height()
        }
        @Suppress("DEPRECATION")
        val dm = android.util.DisplayMetrics()
        wm.defaultDisplay.getRealMetrics(dm)
        return dm.heightPixels
    }

    // --- Ghost Mode: toques atravessam o mascote e vao para o app de fundo ---

    // Captura a maior taxa de atualizacao suportada pelo display
    private fun discoverMaxRefreshRate(): Float {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val wmDisplay = display ?: return 60f
                val modes = wmDisplay.supportedModes
                if (modes.isNullOrEmpty()) return 60f
                modes.maxOfOrNull { it.refreshRate } ?: 60f
            } else {
                60f
            }
        } catch (_: Exception) {
            60f
        }
    }

    // --- Modo Economia de Bateria: reduz FPS e reduz renderizacao ---
    private var isEco = false

    fun setEcoMode(enabled: Boolean) {
        isEco = enabled
        currentTargetFps = if (enabled) 15f else if (AdaptiveBatteryGovernor.isEcoModeEnabled(this)) 15f else 60f
        try {
            rootContainer.alpha = if (enabled) 0.75f else 1.0f
        } catch (_: Exception) {
        }
        applySurfaceFrameRate(currentTargetFps)
    }

    fun getCurrentTargetFps(): Float = currentTargetFps

    fun setTargetFps(fps: Float) {
        currentTargetFps = fps.coerceIn(15f, 120f)
        applySurfaceFrameRate(currentTargetFps)
    }

    private fun applySurfaceFrameRate(fps: Float) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        // O sceneview 2.x expõe Surface via camada Filament nativa; tentamos varios caminhos
        try {
            val surface = getSceneSurfaceReflective() ?: return
            surface.setFrameRate(fps, android.view.Surface.FRAME_RATE_COMPATIBILITY_DEFAULT)
        } catch (_: Exception) {
            // Versao do sceneview nao expoe a Surface publica — ignorar silenciosamente
        }
    }

    private fun getSceneSurfaceReflective(): android.view.Surface? {
        // O mascote agora e desenhado em Canvas (sem SurfaceView/Filament).
        return null
    }

    fun isEcoMode(): Boolean = isEco

    fun setTouchPassThrough(passThrough: Boolean) {
        // Em modo livre: não atrapalha toques do humano, mas permanece visível.
        // Se alguém pedir "tocável" (false), agenda reativação do pass-through
        // após 3s para não travar o humano em YouTube/música.
        val forcarFantasma = ModosTrabalho.ehLivre(this) && !passThrough
        if (forcarFantasma) {
            // permite tocar por 3s (ex: arrastar), depois volta a não interferir
            Handler(Looper.getMainLooper()).postDelayed({ setTouchPassThrough(true) }, 3000L)
        }
        if (passThrough || forcarFantasma) {
            params.flags = params.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
            rootContainer.alpha = if (ModosTrabalho.ehLivre(this)) 1.0f else 0.85f
        } else {
            params.flags = params.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
            rootContainer.alpha = 1.0f
        }
        try { wm.updateViewLayout(rootContainer, params) } catch (_: Exception) {}
    }

    /** Atualiza o pass-through de toque conforme o modo de trabalho.
     *  Em modo livre, o mascote não intercepta toques (não atrapalha), mas permanece visível. */
    fun atualizarModoLivre() {
        val livre = ModosTrabalho.ehLivre(this)
        setTouchPassThrough(livre)
        if (livre) {
            try { wakeUpAndRoam() } catch (_: Exception) {}
            try { rootContainer.alpha = 1.0f } catch (_: Exception) {}
        }
    }

    fun pararWakeWord() {
        try { if (::audioEngine.isInitialized) audioEngine.stopWakeWord() } catch (_: Exception) {}
    }

    // --- Presenca viva: wake-word, estacionar/liberar ---

    fun onWakeWordAlert() {
        try {
            visualEngine.spawnEmojiReaction("\uD83D\uDC42") // ouvido
            hudView.burstParticles(14)
            try { wakeUpAndRoam() } catch (_: Exception) {}
            showBubble("Te ouvi! 👂")
        } catch (t: Throwable) {
            android.util.Log.e("CopilotVoice", "Falha no alerta de wake-word", t)
        }
    }

    fun wakeUpAndRoam() {
        // wakeUpAndRoam: roaming livre; mascote continua tocavel (janela pequena)
        setTouchPassThrough(false)
        presenceController.enterFreeRoamingMode(visualEngine.activeNode)
        setTargetFps(60f)
        visualEngine.spawnEmojiReaction("\uD83D\uDC42")
        hudView.burstParticles(24)
        showBubble("To aqui! \uD83D\uDC42")
    }

    /** Mini balao de fala/pensamento acima do mascote. */
    fun showBubble(texto: String) {
        try {
            val bolha = MascotBubbleView(this, texto)
            bolha.elevation = 14f
            bolha.translationY = -40f
            bolha.alpha = 0.9f
            val lp = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.CENTER_HORIZONTAL or android.view.Gravity.TOP
            ).apply { setMargins(0, 24, 0, 0) }
            rootContainer.addView(bolha, lp)
            bolha.animate().translationY(0f).alpha(1f).setDuration(180L).withEndAction {
                bolha.animarEDesaparecer { try { rootContainer.removeView(bolha) } catch (_: Exception) {} }
            }.start()
        } catch (_: Exception) {}
    }

    /** Agendador de emojis de pensamento fora de hora. */
    private fun agendarEmojiPensamento() {
        Handler(Looper.getMainLooper()).postDelayed({
            try {
                if (!CopilotCoreState.isSystemPaused) {
                    val emojis = listOf("\uD83D\uDCAD", "\uD83E\uDD14", "✨", "\uD83C\uDFAE", "⚡", "\uD83D\uDCA1", "\uD83E\uDDE0")
                    visualEngine.spawnEmojiReaction(emojis.random())
                }
            } catch (_: Exception) {}
            agendarEmojiPensamento()
        }, 45_000L)
    }

    fun dockToEdge() {
        presenceController.enterDockedSentinelMode(visualEngine.activeNode)
        setTargetFps(30f)
        hudView.setVoiceActivity(false)
    }

    // --- Lip-Sync: chamado durante a fala ---
    fun setTalkingState(falando: Boolean) {
        if (falando) {
            try {
                visualEngine.activeNode?.playAnimation("Talk", 1f, true)
            } catch (_: Exception) {
                visualEngine.playIdleSafely()
            }
        } else {
            visualEngine.playIdleSafely()
        }
        if (::avatarView.isInitialized) avatarView.bocaFalando(falando)
        hudView.setVoiceActivity(falando)
    }

    fun isSkeletalReady(): Boolean = skeletalAnimator != null

    /** Avança o traje 3D visível do mascote (usado pelo botão de trocar aparência). */
    fun cycleSkin(): String? = try {
        visualEngine.cycleNextNormalSkin()
    } catch (_: Exception) {
        null
    }

    /** Danca o mascote. */
    fun dance() = try { visualEngine.playDance() } catch (_: Exception) {}

    /** Acena o mascote. */
    fun wave() = try { visualEngine.playWave() } catch (_: Exception) {}

    /** Faz reverencia. */
    fun bow() = try { visualEngine.playBow() } catch (_: Exception) {}

    /** Pulo elastico. */
    fun jump() = try { visualEngine.playJump() } catch (_: Exception) {}

    /** Reaplica aparencia/voz/tamanho escolhidos nos Ajustes (sem reiniciar). */
    fun aplicarConfiguracoes() {
        try {
            avatarView.aplicarAparenciaSalva()
            visualEngine.syncSkinWithCurrentMode(CopilotCoreState.currentMode)
            audioEngine.aplicarPersona()
        } catch (_: Exception) {
        }
    }

    /** Minimiza o mascote para a bolha de rosto no canto informado (0=sup-esq, 1=sup-dir, 2=inf-esq, 3=inf-dir). */
    fun minimizeToCorner(corner: Int) {
        if (minimized) return
        minimized = true
        beforeMinWidth = params.width
        beforeMinHeight = params.height
        beforeMinX = params.x
        beforeMinY = params.y

        val density = resources.displayMetrics.density
        val face = (72f * density).toInt().coerceAtLeast(96)
        val sw = realScreenWidth()
        val sh = realScreenHeight()
        params.width = face
        params.height = face
        params.x = when (corner) {
            1, 3 -> sw - face
            else -> 0
        }
        params.y = when (corner) {
            2, 3 -> sh - face
            else -> 0
        }
        avatarView.minimalCorner = corner
        avatarView.minimalMode = true
        try {
            visualEngine.spawnEmojiReaction("\uD83D\uDE0E")
        } catch (_: Exception) {
        }
        wm.updateViewLayout(rootContainer, params)
    }

    /** Devolve o mascote do canto para a tela — no lugar onde o dedo estiver arrastando. */
    fun restoreFromCorner() {
        if (!minimized) return
        minimized = false
        avatarView.minimalMode = false
        params.width = beforeMinWidth
        params.height = beforeMinHeight
        val sw = realScreenWidth()
        val sh = realScreenHeight()
        params.x = params.x.coerceIn(0, (sw - params.width).coerceAtLeast(0))
        params.y = params.y.coerceIn(0, (sh - params.height).coerceAtLeast(0))
        try {
            visualEngine.spawnEmojiReaction("\uD83D\uDC4B")
        } catch (_: Exception) {
        }
        wm.updateViewLayout(rootContainer, params)
    }

    fun isMinimized(): Boolean = minimized

    /** Fala o status do sistema (nível, XP, modo, tamanho) — usado pelo duplo toque e pelo comando "status". */
    /** Status em BOLHA (sem voz) — usado pelo toque; no comando de voz o dispatcher fala normalmente. */
    fun mostrarStatusEmBolha() {
        try {
            val stats = MascotGamerProgression.getStats(applicationContext)
            val modo = if (CopilotCoreState.currentMode == CopilotMode.ULTRA_SECRET) "Ultra" else "Normal"
            showBubble("Nv ${stats.level} · ${stats.currentXp} XP · $modo · ${CopilotSettings.mascotSize.rotulo}")
        } catch (_: Exception) {}
    }

    fun announceStatus() {
        try {
            wakeUpAndRoam()
            val stats = MascotGamerProgression.getStats(applicationContext)
            val modo = if (CopilotCoreState.currentMode == CopilotMode.ULTRA_SECRET) "Ultra" else "Normal"
            val posicao = if (minimized) "espiando no canto" else "solto na tela"
            audioEngine.speak("Sistema: nível ${stats.level} com ${stats.currentXp} de XP. Modo $modo. Tamanho ${CopilotSettings.mascotSize.rotulo}. Posição: $posicao.")
        } catch (_: Exception) {
        }
    }

    /** Consulta /health do Hub e fala o estado da nuvem/fila MT5 (sem consumir a fila). */
    fun announceConnectionStatus() {
        try {
            val url = DynamicEndpointManager.getUrl(this)
            val client = OkHttpClient()
            client.newCall(Request.Builder().url("$url/health").get().build()).enqueue(object : okhttp3.Callback {
                override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {
                    Handler(Looper.getMainLooper()).post {
                        audioEngine.speak("Hub offline ou sem rede agora.")
                    }
                }
                override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                    response.use { res ->
                        val body = res.body?.string().orEmpty()
                        val fila = org.json.JSONObject(body.ifEmpty { "{}" }).optInt("fila_mt5", -1)
                        val modo = CopilotCoreState.currentMode.name
                        Handler(Looper.getMainLooper()).post {
                            audioEngine.speak(if (fila >= 0) "Hub online. Fila MT5: $fila ordens pendentes. Modo $modo." else "Hub respondeu algo estranho.")
                        }
                    }
                }
            })
        } catch (_: Exception) {
            audioEngine.speak("Erro ao consultar o hub.")
        }
    }

    /** Fala uma frase (usado pelos botoes de voz dos Ajustes). */
    fun falar(texto: String) {
        try {
            audioEngine.aplicarPersona()
            audioEngine.speak(texto)
            // Lip-sync: a boca acompanha o tempo estimado da fala.
            if (::avatarView.isInitialized) {
                avatarView.falar((texto.length * 85L).coerceIn(900L, 7000L))
                avatarView.acenar(700L)
            }
        } catch (_: Exception) {
        }
    }

    /**
     * O humano tocou em algum lugar da tela: o mascote olha para o ponto,
     * acena e reage. Chamado a cada clique real capturado pela acessibilidade.
     */
    fun reagirAClique(telaX: Float?, telaY: Float?) {
        if (!::avatarView.isInitialized) return
        if (telaX != null && telaY != null) avatarView.olharPara(telaX, telaY)
        avatarView.acenar(600L)
    }

    /** Largura REAL da tela (acompanha a rotacao; displayMetrics nao acompanha). */
    private fun realScreenWidth(): Int {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return wm.currentWindowMetrics.bounds.width()
        }
        @Suppress("DEPRECATION")
        val dm = android.util.DisplayMetrics()
        wm.defaultDisplay.getRealMetrics(dm)
        return dm.widthPixels
    }

    /**
     * O humano pegou o mascote: para qualquer voo automatico em andamento para
     * que o dedo mande (sem "briga" entre o arrasto e a animacao).
     */
    fun cancelFlight() {
        flightXAnim?.cancel()
        flightYAnim?.cancel()
        flightXAnim = null
        flightYAnim = null
        setTouchPassThrough(false)
        setTargetFps(60f)
    }

    fun flyToAndTouch(tx: Float, ty: Float, onArrive: () -> Unit) {
        val destX = (tx - params.width / 2).coerceAtLeast(0f)
        val destY = (ty - params.height / 2).coerceAtLeast(0f)

        // 120 FPS durante o voo (zero ghosting)
        setTargetFps(120f)

        // Pose de voo durante o deslocamento
        skeletalAnimator?.animateFlyingPose(tx - params.x)
        if (::avatarView.isInitialized) avatarView.olharPara(tx, ty)

        var clicked = false

        flightXAnim = SpringAnimation(FloatValueHolder(params.x.toFloat())).apply {
            spring = SpringForce(destX).apply { stiffness = SpringForce.STIFFNESS_MEDIUM }
            addUpdateListener { _, v, _ ->
                params.x = v.toInt()
                wm.updateViewLayout(rootContainer, params)
            }
            start()
        }

        flightYAnim = SpringAnimation(FloatValueHolder(params.y.toFloat())).apply {
            spring = SpringForce(destY).apply { stiffness = SpringForce.STIFFNESS_MEDIUM }
            addUpdateListener { _, v, _ ->
                params.y = v.toInt()
                wm.updateViewLayout(rootContainer, params)
            }
            addEndListener { _, _, _, _ ->
                if (!clicked) {
                    clicked = true
                    skeletalAnimator?.animateTouchAction(tx, params.x.toFloat()) {
                        setTouchPassThrough(false)
                        visualEngine.spawnEmojiReaction("🎯")
                        if (::avatarView.isInitialized) avatarView.acenar(700L)
                        onArrive()
                        // Restaura 60 FPS apos o voo concluir (economiza CPU/GPU entre quadros)
                        Handler(Looper.getMainLooper()).postDelayed({
                            setTouchPassThrough(false)
                            skeletalAnimator?.resetToIdlePose()
                            setTargetFps(60f)
                        }, 250L)
                    } ?: run {
                        setTouchPassThrough(false)
                        visualEngine.spawnEmojiReaction("🎯")
                        onArrive()
                        Handler(Looper.getMainLooper()).postDelayed({
                            setTouchPassThrough(false)
                            setTargetFps(60f)
                        }, 150L)
                    }
                }
            }
            start()
        }
    }

    private fun enviarParaNuvem(texto: String, incluirVisao: Boolean = false) {
        // Sem "inteligencia automatica" o copilot responde pelas regras locais.
        if (!CopilotSettings.autoInteligencia) {
            audioEngine.speak("Modo local ativo. Vou seguir as regras do aparelho.")
            visualEngine.playIdleSafely()
            return
        }
        // Pose "trabalhando" enquanto a IA processa
        skeletalAnimator?.animateWorkingLoop()

        Thread {
            try {
                // Reconstrói o mapa Set-of-Mark da tela atual (se a acessibilidade estiver ativa)
                val tagMapDescription = CopilotAccessibilityService.instance?.rebuildSoMMap().orEmpty()

                val url = "${DynamicEndpointManager.getUrl(this)}/neural/executar"
                val token = DynamicEndpointManager.getToken(this)
                val payload = JSONObject().apply {
                    put("modo", CopilotCoreState.currentMode.name)
                    put("texto", texto)
                    put("ui_tree", tagMapDescription)
                    // Visão real: screenshot em base64 enviado ao hub (aceita imagem_b64)
                    if (incluirVisao) {
                        try {
                            val img = CopilotAccessibilityService.instance?.capturarScreenshotBase64()
                            if (!img.isNullOrBlank()) put("imagem_b64", img)
                        } catch (_: Exception) {}
                    }
                }
                val req = Request.Builder().url(url)
                    .addHeader("x-token", token)
                    .post(payload.toString().toRequestBody("application/json".toMediaType()))
                    .build()
                OkHttpClient().newCall(req).enqueue(object : Callback {
                    override fun onFailure(call: okhttp3.Call, e: IOException) {
                        Handler(Looper.getMainLooper()).post {
                            skeletalAnimator?.resetToIdlePose()
                            audioEngine.speak("Erro de rede na nuvem.")
                        }
                    }
                    override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                        // Animators/TTS so podem rodar na thread principal — nunca na thread do OkHttp
                        Handler(Looper.getMainLooper()).post {
                            response.use { res ->
                                val resp = JSONObject(res.body?.string() ?: "{}").optString("resposta", "")
                                processarRespostaDaNuvem(resp)
                            }
                        }
                    }
                })
            } catch (_: Exception) {
                Handler(Looper.getMainLooper()).post {
                    skeletalAnimator?.resetToIdlePose()
                    audioEngine.speak("Falha ao preparar o envio para a nuvem.")
                }
            }
        }.start()
    }

    // Processa as tags de acao devolvidas pela nuvem e executa uma a uma
    private fun processarRespostaDaNuvem(resp: String) {
        val clickPattern = Regex("\\[CLICK_TAG:(\\d+)\\]")
        val typePattern = Regex("\\[TYPE_TAG:(\\d+):([^\\]]*)\\]")
        val scrollPattern = Regex("\\[SCROLL_DOWN\\]")
        val donePattern = Regex("\\[DONE\\]")

        // 1) [TAP:x,y] - toque direto antigo (fallback)
        val m = Pattern.compile("\\[TAP:(\\d+),(\\d+)\\]").matcher(resp)
        if (m.find()) {
            val tx = m.group(1)!!.toFloat()
            val ty = m.group(2)!!.toFloat()
            Handler(Looper.getMainLooper()).post {
                flyToAndTouch(tx, ty) {
                    CopilotAccessibilityService.instance?.performPhysicalTap(tx, ty)
                }
            }
        }

        // 2) [CLICK_TAG:id] - clique exato pelo mapa Set-of-Mark
        for (match in clickPattern.findAll(resp)) {
            val tagId = match.groupValues[1].toIntOrNull() ?: continue
            Handler(Looper.getMainLooper()).post {
                CopilotAccessibilityService.instance?.clickByTagId(tagId)
            }
        }

        // 3) [TYPE_TAG:id:texto] - digitacao automatica em campo editavel
        for (match in typePattern.findAll(resp)) {
            val tagId = match.groupValues[1].toIntOrNull() ?: continue
            val text = match.groupValues[2]
            Handler(Looper.getMainLooper()).post {
                CopilotAccessibilityService.instance?.setTextOnTag(tagId, text)
            }
        }

        // 4) [SCROLL_DOWN] - rolar para baixo
        if (scrollPattern.containsMatchIn(resp)) {
            Handler(Looper.getMainLooper()).post {
                val sw = resources.displayMetrics.widthPixels
                val sh = resources.displayMetrics.heightPixels
                CopilotAccessibilityService.instance?.performSwipe(
                    startX = sw / 2f,
                    startY = sh * 0.8f,
                    endX = sw / 2f,
                    endY = sh * 0.2f,
                    durationMs = 300L
                )
            }
        }

        // 5) [DONE] - marcou a tarefa como concluida, cancela estado de trabalho
        if (donePattern.containsMatchIn(resp)) {
            Handler(Looper.getMainLooper()).post {
                skeletalAnimator?.resetToIdlePose()
            }
        }

        // Limpa todas as tags de acao do texto e fala o restante
        var fala = resp
            .replace(Regex("\\[TAP:\\d+,\\d+\\]"), "")
            .replace(Regex("\\[CLICK_TAG:\\d+\\]"), "")
            .replace(Regex("\\[TYPE_TAG:\\d+:[^\\]]*\\]"), "")
            .replace(Regex("\\[SCROLL_DOWN\\]"), "")
            .replace(Regex("\\[DONE\\]"), "")
            .trim()
        if (fala.isNotEmpty()) audioEngine.speak(fala)

        Handler(Looper.getMainLooper()).postDelayed({
            skeletalAnimator?.resetToIdlePose()
        }, 500L)
    }

    private fun startImmortalNotification() {
        val chId = "copilot_24_7"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(
                    NotificationChannel(chId, "Copilot 3D", NotificationManager.IMPORTANCE_LOW)
                )
        }
        val notif = NotificationCompat.Builder(this, chId)
            .setContentTitle("Copilot 3D Ativo")
            .setContentText("Ouvidos ativos: diga 'Mascote' ou toque para falar | Volume (-) 3x = emergência")
            .setSmallIcon(R.drawable.ic_launcher_custom)
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(
                PendingIntent.getActivity(
                    this, 0,
                    Intent(this, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Parar",
                PendingIntent.getService(
                    this, 1,
                    Intent(this, MascotOverlayService::class.java).apply { action = ACTION_STOP },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            .build()
        val fgsType = if (androidx.core.content.ContextCompat.checkSelfPermission(
                this, android.Manifest.permission.RECORD_AUDIO
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE or ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
        } else {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                1001, notif,
                fgsType
            )
        } else {
            startForeground(1001, notif)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        pararPasseioOcioso()
        pararWatchdog()
        presenceController.stopOrganicIdleLife()
        try { if (::audioEngine.isInitialized) audioEngine.stopWakeWord() } catch (_: Exception) {}
        try { wm.removeView(rootContainer) } catch (_: Exception) {}
        try { audioEngine.shutdown() } catch (_: Exception) {}
        instance = null
    }
}
