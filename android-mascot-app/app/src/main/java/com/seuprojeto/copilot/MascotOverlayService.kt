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
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.net.wifi.WifiManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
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
import com.seuprojeto.copilot.automation.engine.AlwaysOnlineLiveEngine
import com.seuprojeto.copilot.automation.engine.LiveCloudStatus
import com.seuprojeto.copilot.automation.engine.UnifiedEcosystemRouter
import com.seuprojeto.copilot.automation.engine.LivingCompanionCycle
import com.seuprojeto.copilot.automation.engine.LocalOfflineLlmRunner
import com.seuprojeto.copilot.automation.engine.RealActionAndThoughtEngine
import com.seuprojeto.copilot.automation.engine.SmartWorkModesEngine
import com.seuprojeto.copilot.automation.engine.AutoAppModeMatcher
import com.seuprojeto.copilot.domain.rpg.MasterProgressionSystem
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
    private lateinit var rootContainer: LinearLayout
    private lateinit var corpoContainer: FrameLayout
    private lateinit var avatarView: MascotAvatarView
    private var minimized = false
    private var beforeMinWidth = 260
    private var beforeMinHeight = 340
    private var beforeMinX = 80
    private var beforeMinY = 260
    private lateinit var visualEngine: MascotVisualEngine
    private var cicloVital: com.seuprojeto.copilot.automation.engine.LivingCompanionCycle? = null
    private var autonomiaLoop: com.seuprojeto.copilot.automation.engine.LiveMascotAutonomyLoop? = null
    private var realEngine: RealActionAndThoughtEngine? = null
    private var bolhaAtual: MascotBubbleView? = null
    // Container UNIFICADO (LinearLayout vertical): nuvem em cima, mascote embaixo,
    // irmÃ£os na MESMA janela â€” o Android mantÃ©m colados sem recalcular x/y da bolha.
    private var baseWinW = 0
    private var baseWinH = 0
    private var bolhaAlturaAtual = 0
    private var bolhaLarguraAdicional = 0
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
    private var motionController: SmoothMascotMotionController? = null

    // Cache do ultimo pulso online/vivo (para LiveTelemetryCard/HUD)
    @Volatile var telemetryStatusCache: LiveCloudStatus? = null
    private var alwaysOnline: AlwaysOnlineLiveEngine? = null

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
        // 24/7: se o Android matar o serviÃ§o, o alarme revive. Dia vira Ã s 00:00 de SP.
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

        // Tamanho base do mascote (mantÃ©m o desenho idÃªntico ao da janela anterior)
        baseWinW = params.width
        baseWinH = params.height

        // Container ÃšNICO da janela: LinearLayout vertical com a NUVEM no topo e o
        // MASCOTE logo abaixo. IrmÃ£os na mesma janela => movem juntos no mesmo frame,
        // sem calcular x/y separados nem gravity conflitante.
        rootContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            isClickable = true
            isFocusable = false
            clipChildren = false
            clipToPadding = false
        }
        rootContainer.setBackgroundColor(Color.TRANSPARENT)

        // Corpo: FrameLayout mantÃ©m avatar + HUD de partÃ­culas sobrepostos.
        corpoContainer = FrameLayout(this).apply {
            clipChildren = false
            clipToPadding = false
            layoutParams = LinearLayout.LayoutParams(baseWinW, baseWinH).apply {
                gravity = Gravity.CENTER_HORIZONTAL
            }
        }
        avatarView = MascotAvatarView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        corpoContainer.addView(avatarView)

        // Banco de memoria local (SQLite) + HUD de particulas de energia
        memoryDb = NeuralMemoryDatabase(this)
        hudView = MascotReactionHudView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        corpoContainer.addView(hudView)
        rootContainer.addView(corpoContainer)

        // Detecção automática de apps por modo (zero configuração manual)
        try {
            AutoAppModeMatcher.sincronizarAppsAutomaticamente(applicationContext)
        } catch (_: Exception) {}

        visualEngine = MascotVisualEngine(this, corpoContainer, avatarView) { expandWindowForEmoji() }

        // Ciclo vital 24h: acorda/trabalha/descansa/dorme, clima+mercado em tempo real.
        // Toda animaÃ§Ã£o cotidiana fica ancorada ao corpo do avatar (DailyLifeActionsFX).
        try {
            cicloVital = LivingCompanionCycle(
                context = this,
                onAtualizarVisualAncorado = { _, acao ->
                    if (::avatarView.isInitialized) avatarView.acaoCotidianaAtual = acao
                },
                onNotificarDono = { mensagem, falarVoz ->
                    try { showBubble(mensagem) } catch (_: Exception) {}
                    if (falarVoz) try { audioEngine.speak(mensagem) } catch (_: Exception) {}
                }
            ).also {
                it.iniciarCicloVital24h(urlHub = com.seuprojeto.copilot.automation.engine.UnifiedEcosystemRouter.URL_HUB_PRODUCAO)
            }
        } catch (_: Exception) {}

        // Motor Real (Anti-RepetiÃ§Ã£o + AÃ§Ãµes Reais): sÃ³ pensa/executa sobre fatos reais
        try {
            val mirror = com.seuprojeto.copilot.data.memory.HumanMirroringEngine(this)
            val llm = LocalOfflineLlmRunner(this)
            realEngine = RealActionAndThoughtEngine(
                context = this,
                humanMirror = mirror,
                consultarIaReal = { prompt, ctx ->
                    runCatching { llm.gerarRespostaOffline("$prompt\nContexto: $ctx", "") }.getOrElse { "" }
                },
                onExecutarMovimentoUnico = { movimento, acao ->
                    if (::avatarView.isInitialized) {
                        avatarView.dispararMovimento(movimento)
                        avatarView.acaoCotidianaAtual = acao
                    }
                },
                onExibirPensamentoReal = { texto, falar ->
                    try {
                        if (!CopilotCoreState.isSystemPaused) {
                            showBubble(texto)
                            if (falar && ::audioEngine.isInitialized) audioEngine.speak(texto)
                        }
                    } catch (_: Exception) {}
                }
            ).also {
                it.iniciarOperacaoRealTempoReal(
                    obterModoAtual = { SmartWorkModesEngine.modoAtivo.id },
                    obterTextoTelaAtual = {
                        ScreenEventLog.snapshot().take(3).joinToString(" | ") { ev -> ev.detalhe.take(90) }
                    }
                )
            }
        } catch (_: Exception) {}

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
            onProgressReaction = { _, _ -> /* reaÃ§Ãµes jÃ¡ tratadas pelo controller */ },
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

        // WifiLock suave: impede o Android de desligar o radio Wi-Fi durante o sono
        // profundo enquanto o motor Always-Online mantem a ponte viva com a nuvem.
        try {
            val wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            wifiManager?.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "CopilotUltra:AlwaysOnlineLock")?.acquire()
        } catch (_: Exception) { /* sem wifi/permissions: o heartbeat segue mesmo assim */ }

        // Motor ALWAYS-ONLINE: pulso continuo a cada 10s com a nuvem (heartbeat +
        // telemetria real + fila de comandos da ponte MT5). Reconecta automaticamente
        // quando a rede oscila (NetworkCallback + loop tolerante a falhas).
        try {
            UnifiedEcosystemRouter.onNotificarMascoteUi = { mensagem, falar ->
                try { showBubble(mensagem) } catch (_: Exception) {}
                if (falar) try { audioEngine.speak(mensagem) } catch (_: Exception) {}
            }
            alwaysOnline = AlwaysOnlineLiveEngine(
                context = applicationContext,
                urlHubNuvem = UnifiedEcosystemRouter.URL_HUB_PRODUCAO,
                onStatusAlterado = { status ->
                    telemetryStatusCache = status
                    if (status.hubNuvemAtivo) try {
                        UnifiedEcosystemRouter.verificarMensagensDeOutrosPilotos(applicationContext)
                    } catch (_: Exception) {}
                },
                onComandoRemotoRecebido = { comando, payload ->
                    try { com.seuprojeto.copilot.data.memory.CentralEventHub.registrar(
                        com.seuprojeto.copilot.data.memory.CategoriaEvento.MERCADO_MT5,
                        "Comando remoto: ${comando.uppercase().trim()}",
                        payload
                    ) } catch (_: Exception) {}
                    val cmd = comando.uppercase().trim()
                    when (cmd) {
                        "FALAR" -> {
                            try { showBubble("ðŸŽ™ï¸ $payload") } catch (_: Exception) {}
                            try { audioEngine.speak(payload) } catch (_: Exception) {}
                        }
                        "ALERTA" -> {
                            try { showBubble("ðŸš¨ ALERTA: $payload") } catch (_: Exception) {}
                            try { visualEngine.spawnEmojiReaction("âš¡") } catch (_: Exception) {}
                            try { audioEngine.speak("AtenÃ§Ã£o: $payload") } catch (_: Exception) {}
                        }
                        "MODO" -> {
                            val alvo = ModoTrabalho.porId(payload.trim().lowercase())
                            ModosTrabalho.setModo(applicationContext, alvo)
                            val aviso = "Modo alterado remotamente para ${alvo.rotulo}."
                            try { showBubble("âš™ï¸ $aviso") } catch (_: Exception) {}
                            try { audioEngine.speak(aviso) } catch (_: Exception) {}
                        }
                        "RADAR" -> {
                            val sinais = try { MascotWorldSystem.scanRadar(applicationContext) } catch (_: Exception) { emptyList() }
                            val resumo = if (sinais.isEmpty()) {
                                "Radar limpo. Nenhum alerta critico no momento."
                            } else {
                                "Radar detectou ${sinais.size} sinais ativos. Principal: ${sinais.first().label} â€” ${sinais.first().detail}."
                            }
                            try { showBubble("ðŸ“¡ $resumo") } catch (_: Exception) {}
                            try { audioEngine.speak(resumo) } catch (_: Exception) {}
                            try { UnifiedEcosystemRouter.registrarEventoRealEAtualizarTudo(applicationContext, MasterProgressionSystem.EventoReal.VARREDURA_RADAR, "Varredura remota") } catch (_: Exception) {}
                        }
                        else -> {
                            try { showBubble("ðŸ“© $payload") } catch (_: Exception) {}
                        }
                    }
                }
            )
            alwaysOnline?.iniciarModoSempreOnline {
                UnifiedEcosystemRouter.gerarPayloadTelemetriaReal(
                    applicationContext,
                    ModosTrabalho.modoAtual(applicationContext).id
                )
            }
        } catch (_: Exception) {
            // Falha silenciosa: o servico de mascote continua funcionando offline-first
        }

        // Controlador de movimento suave (~60 FPS via Choreographer): aceleracao
        // amortecida exponencial + micro-flutuaÃ§Ã£o orgÃ¢nica (respiraÃ§Ã£o/passarela).
        motionController = SmoothMascotMotionController(wm, rootContainer, params).apply {
            onChegou = { onChegadaAoDestino() }
            // Sem onMovimento: a nuvem Ã© filha da janela e acompanha o mascote automaticamente.
        }
        motionController?.iniciar()

        interactionController = MascotInteractionController(
            context = this,
            windowManager = wm,
            rootContainer = rootContainer,
            params = params,
            visualEngine = visualEngine,
            secretController = secretController,
            presenceController = presenceController,
            onAnnounceStatus = { mostrarStatusEmBolha() },
            onGrab = {
                cancelFlight()
                motionController?.arrastandoPeloUsuario = true
            },
            onRelease = {
                // Devolve o controle ao motor de movimento: ressincroniza com a posiÃ§Ã£o real do dedo
                motionController?.arrastandoPeloUsuario = false
                motionController?.sincronizarPosicaoAposArraste(params.x, params.y)
            },
            isMinimized = { minimized },
            onRestoreFromCorner = { restoreFromCorner() },
            onMinimizeToCorner = { corner -> minimizeToCorner(corner) },
            isPeekEdge = { isMascoteMinimizadoBorda },
            onTogglePeekEdge = { alternarMinimizarNaBorda() }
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

        // Modo livre por padrÃ£o: mascote fantasma (nÃ£o atrapalha toques)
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

    // Watchdog interno (flag compartilhada watchdogArmed): monitora saÃºde do serviÃ§o
    private val watchdogHandler = Handler(Looper.getMainLooper())
    private var watchdogRunnable: Runnable? = null

    private fun iniciarPasseioOcioso() {
        pararPasseioOcioso()
        val r = object : Runnable {
            override fun run() {
                try {
                    if (!CopilotCoreState.isSystemPaused) {
                        val podePassear = !CopilotSettings.modoLivreQuandoOcioso || HumanIdleWatcher.devePassearLivre() || true
                        if (podePassear) {
                            darUmPasseio()
                        }
                        // InteraÃ§Ãµes espontÃ¢neas visuais livres (sem tocar na tela do usuÃ¡rio)
                        try {
                            val emojis = listOf("ðŸ˜Š", "ðŸ¤”", "ðŸ˜„", "âœ¨", "ðŸŽµ", "ðŸ‘€", "ðŸŒŸ", "ðŸ˜Œ", "ðŸ’­")
                            visualEngine.spawnEmojiReaction(visualEngine.emojiVivo(emojis))
                        } catch (_: Exception) {}
                        try {
                            val roll = (0..99).random()
                            when {
                                roll < 20 && ::avatarView.isInitialized -> {
                                    val x = (0..realScreenWidth()).random().toFloat()
                                    val y = (0..realScreenHeight()).random().toFloat()
                                    avatarView.olharPara(x, y)
                                }
                                roll < 35 && ::avatarView.isInitialized -> avatarView.acenar(900L)
                                roll < 45 -> {
                                    val msgs = listOf("Por aqui...", "Tudo tranquilo âœ¨", "SÃ³ observando ðŸ‘€", "Hmm...", "Estou aqui")
                                    showBubble(msgs.random())
                                }
                                roll < 55 -> {
                                    try { presenceController.enterFreeRoamingMode(visualEngine.activeNode) } catch (_: Exception) {}
                                }
                            }
                        } catch (_: Exception) {}
                        comentarSeOcioso()
                        // Autopilot 24/7: relÃ³gio, virada do dia em SP e memÃ³ria viva.
                        AutopilotEngine.ciclo(applicationContext)
                    }
                } catch (_: Exception) {
                }
                passeioHandler.postDelayed(this, 14_000L)
            }
        }
        passeioRunnable = r
        passeioHandler.postDelayed(r, 10_000L)
    }

    private fun pararPasseioOcioso() {
        passeioRunnable?.let { passeioHandler.removeCallbacks(it) }
        passeioRunnable = null
    }

    /** Move a janela para um ponto aleatorio VALIDO da tela inteira (deslize suave via Choreographer). */
    private fun darUmPasseio() {
        if (caminhando) return
        caminhando = true
        val largura = realScreenWidth()
        val altura = realScreenHeight()
        val maxX = (largura - params.width).coerceAtLeast(0)
        val maxY = (altura - params.height).coerceAtLeast(0)

        // "passeioTotal" usa a tela inteira; senÃ£o mantÃ©m a faixa superior
        val alvoY = if (CopilotSettings.passeioTotal) (0..maxY).random()
        else (0..(maxY * 0.45f).toInt().coerceAtLeast(0)).random()
        val alvoX = (0..maxX).random()

        // Evita saltos minÃºsculos (parece nervoso)
        if (Math.abs(alvoX - params.x) < 120 && Math.abs(alvoY - params.y) < 120) {
            caminhando = false
            return
        }

        // Movimento suave continuo via Choreographer (~60 FPS):
        // aceleracao amortecida exponencial + micro-flutuacao organica (respiracao/passo).
        visualEngine.activeNode?.playAnimation("Walk", 1f, true)
        if (::avatarView.isInitialized) avatarView.olharPara(alvoX.toFloat(), alvoY.toFloat())

        flightXAnim?.cancel(); flightYAnim?.cancel()
        flightXAnim = null; flightYAnim = null

        // O dedo manda: garante que o mascote esta liberado para andar
        motionController?.arrastandoPeloUsuario = false
        motionController?.moverPara(
            alvoX.toFloat().coerceIn(0f, maxX.toFloat()),
            alvoY.toFloat().coerceIn(0f, maxY.toFloat())
        )
    }

    /** Chamado uma unica vez quando o mascote atinge o destino do passeio. */
    private fun onChegadaAoDestino() {
        caminhando = false
        try { visualEngine.activeNode?.rotation = io.github.sceneview.math.Rotation(0f, 0f, 0f) } catch (_: Exception) {}
        visualEngine.playIdleSafely()
        try {
            val pensamentos = listOf("Hmm...", "Olhando ao redor ðŸ‘€", "Tudo calmo", "âœ¨", "ðŸ˜Š")
            showBubble(pensamentos.random())
        } catch (_: Exception) {}
    }

    /** Silencio proposital â€” o usuÃ¡rio nao quer o copiloto falando sem ele acionar. */
    private fun comentarSeOcioso() {
        // Nenhum audio automatico. Somente o usuario dispara as falas.
    }

    // =====================================================================
    // OUVIDOS (wake-word) + WATCHDOG + VISÃƒO
    // =====================================================================

    /** Liga/desliga o mic contÃ­nuo (wake-word) sob comando do humano. */
    fun aplicarWakeWord() {
        if (!::audioEngine.isInitialized) return
        try {
            if (CopilotSettings.vozAtiva) {
                iniciarWakeWordSePermitido()
            } else {
                audioEngine.stopWakeWord()
            }
        } catch (_: Exception) {}
    }

    private fun iniciarWakeWordSePermitido() {
        try {
            // Fica aguardando a palavra-chave "Mascote" para ativar comandos de voz.
            // Em modo livre, escuta comandos humanos (sem agir sozinho na tela).
            if (!CopilotSettings.vozAtiva) {
                if (::audioEngine.isInitialized && audioEngine.isWakeWordActive()) audioEngine.stopWakeWord()
                return
            }
            // NÃ£o escuta continuamente com mÃ­dia tocando (evita roubar Ã¡udio focus e pausar vÃ­deo/mÃºsica)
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
                        // SaÃºde do overlay: se a view sumiu, tenta reanexar
                        try {
                            if (::rootContainer.isInitialized && rootContainer.parent == null && ::params.isInitialized) {
                                wm.addView(rootContainer, params)
                            }
                        } catch (_: Exception) {}
                        // Ouvidos: aguarda palavra-chave "Mascote" quando possÃ­vel (sem mÃ­dia, voz ativa).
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
                        // Garante que AutoRevive continue agendado enquanto serviÃ§o desejado
                        try { AutoRevive.marcarDesejado(applicationContext, true) } catch (_: Exception) {}
                    }
                } catch (_: Exception) {}
                watchdogHandler.postDelayed(this, 5_000L)
            }
        }
        watchdogRunnable = r
        watchdogHandler.postDelayed(r, 5_000L)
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
        // O sceneview 2.x expÃµe Surface via camada Filament nativa; tentamos varios caminhos
        try {
            val surface = getSceneSurfaceReflective() ?: return
            surface.setFrameRate(fps, android.view.Surface.FRAME_RATE_COMPATIBILITY_DEFAULT)
        } catch (_: Exception) {
            // Versao do sceneview nao expoe a Surface publica â€” ignorar silenciosamente
        }
    }

    private fun getSceneSurfaceReflective(): android.view.Surface? {
        // O mascote agora e desenhado em Canvas (sem SurfaceView/Filament).
        return null
    }

    fun isEcoMode(): Boolean = isEco

    fun setTouchPassThrough(passThrough: Boolean) {
        // Mascote tocÃ¡vel para arrastar/interagir (desbloqueio de modos, gestos).
        // passThrough=true: adiciona FLAG_NOT_TOUCHABLE (toques passam por cima)
        // passThrough=false: remove FLAG_NOT_TOUCHABLE (mascote fica tocÃ¡vel)
        if (passThrough) {
            // adiciona flag: converte para Int e usa OR
            params.flags = params.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        } else {
            // remove flag: usa AND com inversÃ£o do flag
            // Use a constante diretamente para evitar problemas de tipo
            val notFlag = WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
            params.flags = params.flags and notFlag
        }
        rootContainer.alpha = 1.0f
        try { wm.updateViewLayout(rootContainer, params) } catch (_: Exception) {}
    }

    /** Atualiza estado visual/interaÃ§Ã£o do mascote conforme modo. */
    fun atualizarModoLivre() {
        // MantÃ©m o mascote visÃ­vel e tocÃ¡vel para o humano (arrastar, interaÃ§Ãµes, desbloqueios).
        setTouchPassThrough(false)
        try { wakeUpAndRoam() } catch (_: Exception) {}
        try { rootContainer.alpha = 1.0f } catch (_: Exception) {}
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
            showBubble("Te ouvi! ðŸ‘‚")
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

    // --- ExpansÃ£o temporÃ¡ria da janela do overlay para o emoji subir inteiro ---
    private var emojiWindowExpanded = false
    private var emojiSavedX = 0
    private var emojiSavedY = 0
    private var emojiSavedHeight = 0

    private fun expandWindowForEmoji() {
        if (emojiWindowExpanded) return
        emojiWindowExpanded = true
        emojiSavedX = params.x
        emojiSavedY = params.y
        emojiSavedHeight = params.height
        val expandPx = (170 * resources.displayMetrics.density).toInt()
        params.y = (params.y - expandPx).coerceAtLeast(0)
        params.height = emojiSavedHeight + (emojiSavedY - params.y)
        try { wm.updateViewLayout(rootContainer, params) } catch (_: Exception) {}
        Handler(Looper.getMainLooper()).postDelayed({
            params.x = emojiSavedX
            params.y = emojiSavedY
            params.height = emojiSavedHeight
            try { wm.updateViewLayout(rootContainer, params) } catch (_: Exception) {}
            emojiWindowExpanded = false
        }, 2700L)
    }

    // --- Peek/Edge-Dock: mascote recolhido na borda, sÃ³ o rosto espiando ---
    @Volatile
    var isMascoteMinimizadoBorda: Boolean = false
        private set

    /**
     * Alterna entre modo normal (inteiro) e Peek Mode (rosto espiando pela borda,
     * ~42% da largura visÃ­vel, corpo/armas/aura ocultos).
     */
    fun alternarMinimizarNaBorda() {
        val dm = resources.displayMetrics
        val larguraTela = realScreenWidth()
        val larguraView = rootContainer.width.takeIf { it > 0 } ?: (140 * dm.density).toInt()

        isMascoteMinimizadoBorda = !isMascoteMinimizadoBorda
        avatarView.modoApenasRostoEscondido = isMascoteMinimizadoBorda

        if (isMascoteMinimizadoBorda) {
            // Esconde a nuvem enquanto estiver recolhido
            try { removerBolha() } catch (_: Exception) {}

            val centroX = params.x + (larguraView / 2)
            val encostarNaEsquerda = centroX < (larguraTela / 2)
            val visivelPx = (larguraView * 0.42f).toInt()
            val destinoBordaX = if (encostarNaEsquerda) {
                -(larguraView - visivelPx)
            } else {
                larguraTela - visivelPx
            }

            avatarView.olharParaDirecaoBorda(espiandoDaEsquerda = encostarNaEsquerda)

            motionController?.moverPara(destinoBordaX.toFloat(), params.y.toFloat())
            params.x = destinoBordaX
            try { wm.updateViewLayout(rootContainer, params) } catch (_: Exception) {}
            motionController?.sincronizarPosicaoAposArraste(params.x, params.y)
        } else {
            // Restaura para dentro da tela com folga de 24dp
            val margemPx = (24 * dm.density).toInt()
            val destinoRestauradoX = if (params.x < 0) {
                margemPx
            } else {
                (larguraTela - larguraView - margemPx).coerceAtLeast(margemPx)
            }

            motionController?.moverPara(destinoRestauradoX.toFloat(), params.y.toFloat())
            params.x = destinoRestauradoX
            try { wm.updateViewLayout(rootContainer, params) } catch (_: Exception) {}
            motionController?.sincronizarPosicaoAposArraste(params.x, params.y)
            // A nuvem Ã© reconstruÃ­da naturalmente pelo prÃ³ximo pensamento/fala.
            reanimarCorpo()
        }

        avatarView.invalidate()
    }

    /**
     * Nuvem = PRIMEIRO filho do LinearLayout vertical (topo); o corpo Ã© o segundo.
     * O bottomMargin negativo encosta a ponta da nuvem na cabeÃ§a do mascote.
     *
     * A janela ÃšNICA cresce e se desloca UMA VEZ para compensar a nuvem, mantendo
     * o mascote na mesma posiÃ§Ã£o da tela. Nunca mexemos na origem/gravity da bolha.
     */
    private fun adicionarNuvemNaJanelaUnica(bolha: MascotBubbleView, altura: Int) {
        val encoste = (18 * resources.displayMetrics.density).toInt()
        val deslocamento = (altura - encoste).coerceAtLeast(0)
        val novaLargura = maxOf(baseWinW, bolha.measuredWidth)

        bolha.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            bottomMargin = -encoste
        }

        bolhaLarguraAdicional = novaLargura - baseWinW
        bolhaAlturaAtual = deslocamento
        params.width = novaLargura
        params.height = baseWinH + deslocamento
        params.x = maxOf(0, params.x - bolhaLarguraAdicional / 2)
        params.y = maxOf(0, params.y - deslocamento)

        rootContainer.addView(bolha, 0) // nuvem acima do corpo
        try { wm.updateViewLayout(rootContainer, params) } catch (_: Exception) {}
    }

    /** Devolve a janela Ãºnica ao tamanho original quando a nuvem sai. */
    private fun removerNuvemDaJanelaUnica() {
        if (bolhaAlturaAtual == 0 && bolhaLarguraAdicional == 0) return
        params.width = baseWinW
        params.height = baseWinH
        params.x = params.x + bolhaLarguraAdicional / 2
        params.y = params.y + bolhaAlturaAtual
        bolhaAlturaAtual = 0
        bolhaLarguraAdicional = 0
        try { wm.updateViewLayout(rootContainer, params) } catch (_: Exception) {}
    }

    /**
     * BalÃ£o de fala/pensamento acima do mascote (legÃ­vel por ~6 s).
     * Nuvem e mascote sÃ£o irmÃ£os na MESMA janela: zero descolamento e zero atraso.
     */
    fun showBubble(texto: String) {
        try {
            if (texto.isBlank()) return
            removerBolha()

            val dm = resources.displayMetrics
            val larguraMax = (realScreenWidth() * 0.82f).toInt().coerceAtMost((520f * dm.density).toInt())
            val bolha = MascotBubbleView(this, texto)
            bolha.alpha = 0f

            bolha.measure(
                android.view.View.MeasureSpec.makeMeasureSpec(larguraMax, android.view.View.MeasureSpec.AT_MOST),
                android.view.View.MeasureSpec.makeMeasureSpec(dm.heightPixels, android.view.View.MeasureSpec.AT_MOST)
            )
            val altura = bolha.measuredHeight.coerceAtLeast(56)
            adicionarNuvemNaJanelaUnica(bolha, altura)
            bolhaAtual = bolha

            bolha.animate().alpha(1f).setDuration(220L).start()
            bolha.animarEDesaparecer { removerBolha(bolha) }
            android.util.Log.d("MascotBubble", "nuvem unificada ${bolha.measuredWidth}x$altura na janela Ãºnica")
        } catch (e: Exception) {
            android.util.Log.e("MascotBubble", "falha ao mostrar nuvem unificada", e)
        }
    }

    /** Remove a nuvem atual (sem afetar o mascote). */
    private fun removerBolha(alvo: MascotBubbleView? = null) {
        val b = alvo ?: bolhaAtual ?: return
        try { b.animate().cancel() } catch (_: Exception) {}
        try { rootContainer.removeView(b) } catch (_: Exception) {}
        if (bolhaAtual === b) bolhaAtual = null
        removerNuvemDaJanelaUnica()
    }

    /** Agendador de emojis de pensamento fora de hora. */
    private fun agendarEmojiPensamento() {
        Handler(Looper.getMainLooper()).postDelayed({
            try {
                if (!CopilotCoreState.isSystemPaused) {
                    val emojis = listOf("\uD83D\uDCAD", "\uD83E\uDD14", "âœ¨", "\uD83C\uDFAE", "âš¡", "\uD83D\uDCA1", "\uD83E\uDDE0")
                    visualEngine.spawnEmojiReaction(visualEngine.emojiVivo(emojis))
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

    /** AvanÃ§a o traje 3D visÃ­vel do mascote (usado pelo botÃ£o de trocar aparÃªncia). */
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

    /** DÃ¡ um "reset" visÃ­vel no corpo do mascote (usado ao alternar Ultra/Normal). */
    fun reanimarCorpo() {
        try {
            avatarView.aplicarAparenciaSalva()
            avatarView.squashAndStretch()
            avatarView.acenar(1400L)
            visualEngine.playIdleSafely()
            visualEngine.spawnEmojiReaction("âœ¨")
            setTargetFps(60f)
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

    /** Devolve o mascote do canto para a tela â€” no lugar onde o dedo estiver arrastando. */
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

    /** Fala o status do sistema (nÃ­vel, XP, modo, tamanho) â€” usado pelo duplo toque e pelo comando "status". */
    /** Status em BOLHA (sem voz) â€” usado pelo toque; no comando de voz o dispatcher fala normalmente. */
    fun mostrarStatusEmBolha() {
        try {
            val stats = MascotGamerProgression.getStats(applicationContext)
            val modo = if (CopilotCoreState.currentMode == CopilotMode.ULTRA_SECRET) "Ultra" else "Normal"
            showBubble("Nv ${stats.level} Â· ${stats.currentXp} XP Â· $modo Â· ${CopilotSettings.mascotSize.rotulo}")
        } catch (_: Exception) {}
    }

    fun announceStatus() {
        try {
            wakeUpAndRoam()
            val stats = MascotGamerProgression.getStats(applicationContext)
            val modo = if (CopilotCoreState.currentMode == CopilotMode.ULTRA_SECRET) "Ultra" else "Normal"
            val posicao = if (minimized) "espiando no canto" else "solto na tela"
            audioEngine.speak("Sistema: nÃ­vel ${stats.level} com ${stats.currentXp} de XP. Modo $modo. Tamanho ${CopilotSettings.mascotSize.rotulo}. PosiÃ§Ã£o: $posicao.")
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
                avatarView.acenar(900L)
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
        avatarView.acenar(800L)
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
                        visualEngine.spawnEmojiReaction("ðŸŽ¯")
                        if (::avatarView.isInitialized) avatarView.acenar(900L)
                        onArrive()
                        // Restaura 60 FPS apos o voo concluir (economiza CPU/GPU entre quadros)
                        Handler(Looper.getMainLooper()).postDelayed({
                            setTouchPassThrough(false)
                            skeletalAnimator?.resetToIdlePose()
                            setTargetFps(60f)
                        }, 250L)
                    } ?: run {
                        setTouchPassThrough(false)
                        visualEngine.spawnEmojiReaction("ðŸŽ¯")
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
                // ReconstrÃ³i o mapa Set-of-Mark da tela atual (se a acessibilidade estiver ativa)
                val tagMapDescription = CopilotAccessibilityService.instance?.rebuildSoMMap().orEmpty()

                val url = "${DynamicEndpointManager.getUrl(this)}/neural/executar"
                val token = DynamicEndpointManager.getToken(this)
                val payload = JSONObject().apply {
                    put("modo", CopilotCoreState.currentMode.name)
                    put("texto", texto)
                    put("ui_tree", tagMapDescription)
                    // VisÃ£o real: screenshot em base64 enviado ao hub (aceita imagem_b64)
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
                        // Animators/TTS so podem rodar na thread principal â€” nunca na thread do OkHttp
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
            .setContentText("Ouvidos ativos: diga 'Mascote' ou toque para falar | Volume (-) 3x = emergÃªncia")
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
        motionController?.parar()
        try { realEngine?.encerrar() } catch (_: Exception) {}
        try { cicloVital?.encerrar() } catch (_: Exception) {}
        try { alwaysOnline?.encerrar() } catch (_: Exception) {}
        pararWatchdog()
        presenceController.stopOrganicIdleLife()
        try { if (::audioEngine.isInitialized) audioEngine.stopWakeWord() } catch (_: Exception) {}
        removerBolha()
        try { wm.removeView(rootContainer) } catch (_: Exception) {}
        try { audioEngine.shutdown() } catch (_: Exception) {}
        instance = null
    }
}
