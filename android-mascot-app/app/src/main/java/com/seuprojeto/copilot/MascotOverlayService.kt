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
    }

    private lateinit var wm: WindowManager
    private lateinit var params: WindowManager.LayoutParams
    private lateinit var rootContainer: FrameLayout
    private lateinit var sceneView: SceneView
    private lateinit var visualEngine: MascotVisualEngine
    private lateinit var interactionController: MascotInteractionController
    private lateinit var presenceController: MascotPresenceController
    private lateinit var secretController: SecretUnlockController
    private lateinit var audioEngine: SmartAudioCopilotEngine
    private lateinit var hudView: MascotReactionHudView
    private lateinit var memoryDb: NeuralMemoryDatabase
    private var skeletalAnimator: MascotSkeletalAnimator? = null
    private var currentTargetFps: Float = 60f

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        RealTimeSelfHealing.installGlobalCrashShield(this)
        instance = this
        startImmortalNotification()
        DynamicEndpointManager.syncFromCloud(this)

        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        // Descobre a maior taxa de atualizacao suportada pela tela (ate 120Hz)
        val maxRefreshRate = discoverMaxRefreshRate()

        // Janela compacta: envolve apenas a silhueta do corpo do mascote
        params = WindowManager.LayoutParams(
            240,
            340,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 60
            y = 400
            // Desbloqueia 120 FPS reais (ou o maximo da tela)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                preferredRefreshRate = maxRefreshRate
            }
        }

        // Container raiz: SceneView (mascote) + camada de emojis
        rootContainer = FrameLayout(this).apply {
            isClickable = true
            isFocusable = false
        }
        sceneView = SceneView(this).apply {
            setBackgroundColor(Color.TRANSPARENT)
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            // Aplica o LifecycleOwner artificial via reflexao (Sceneview aceita lifecycleOwner)
            try {
                val f = javaClass.methods.firstOrNull {
                    it.name == "setLifecycleOwner" && it.parameterCount == 1
                }
                if (f != null) {
                    f.invoke(this, ServiceLifecycleOwner)
                } else {
                    javaClass.getField("lifecycleOwner").set(this, ServiceLifecycleOwner)
                }
            } catch (_: Exception) {
            }
        }
        rootContainer.addView(sceneView)

        // Banco de memoria local (SQLite) + HUD de particulas de energia
        memoryDb = NeuralMemoryDatabase(this)
        hudView = MascotReactionHudView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        rootContainer.addView(hudView)

        visualEngine = MascotVisualEngine(this, rootContainer, sceneView)

        // Motor de audio unificado: wake-word offline + TTS anti-eco + convivencia com outros apps
        audioEngine = SmartAudioCopilotEngine(this) { comandoLimpo ->
            WakeCommandDispatcher.dispatch(
                context = this,
                comando = comandoLimpo,
                voiceEngine = audioEngine,
                onSendToCloud = { cmd -> enviarParaNuvem(cmd) }
            )
        }
        audioEngine.onSpeakingStateChanged = { falando -> setTalkingState(falando) }
        // NAO inicia escuta continua: o microfone so abre quando o usuario toca no mascote para falar (Push-to-Talk)

        secretController = SecretUnlockController(
            context = this,
            visualEngine = visualEngine,
            onProgressReaction = { step, _ -> /* reações já tratadas pelo controller */ },
            onModeUnlocked = { newMode ->
                val msg = if (newMode == CopilotMode.ULTRA_SECRET) "Modo Ultra ativado e pronto." else "Modo Normal restaurado."
                audioEngine.speak(msg)
            }
        )

        presenceController = MascotPresenceController(
            windowManager = wm,
            rootContainer = rootContainer,
            params = params,
            screenWidth = resources.displayMetrics.widthPixels
        )

        interactionController = MascotInteractionController(
            context = this,
            windowManager = wm,
            rootContainer = rootContainer,
            params = params,
            visualEngine = visualEngine,
            secretController = secretController,
            presenceController = presenceController,
            onActivateVoice = { wakeUpAndRoam(); audioEngine.listenOnce() },
            onSkinAnnounce = { msg -> audioEngine.speak(msg) }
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
        // 1) Tenta sceneView.holder.surface (SurfaceView direto)
        try {
            val holder = sceneView.javaClass.getMethod("getHolder").invoke(sceneView) ?: return null
            return holder.javaClass.getMethod("getSurface").invoke(holder) as? android.view.Surface
        } catch (_: Exception) { }

        // 2) Tenta sceneView.surface diretamente
        try {
            return sceneView.javaClass.getMethod("getSurface").invoke(sceneView) as? android.view.Surface
        } catch (_: Exception) { }

        // 3) Tenta encontrar um SurfaceView filho
        try {
            val findChildSurfaceView = sceneView.javaClass.methods.firstOrNull {
                it.name == "getSurfaceView" || it.name == "getScene" || it.name == "getSurface"
            }
            if (findChildSurfaceView != null) {
                val child = findChildSurfaceView.invoke(sceneView) ?: return null
                val findSub = child.javaClass.methods.firstOrNull { it.name == "getHolder" } ?: return null
                val holder2 = findSub.invoke(child) ?: return null
                return holder2.javaClass.getMethod("getSurface").invoke(holder2) as? android.view.Surface
            }
        } catch (_: Exception) { }

        return null
    }

    fun isEcoMode(): Boolean = isEco

    fun setTouchPassThrough(passThrough: Boolean) {
        if (passThrough) {
            params.flags = params.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
            rootContainer.alpha = 0.50f
        } else {
            params.flags = params.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
            rootContainer.alpha = 1.0f
        }
        wm.updateViewLayout(rootContainer, params)
    }

    fun enableTemporaryGhostMode(durationMs: Long = 3000L) {
        setTouchPassThrough(true)
        Handler(Looper.getMainLooper()).postDelayed({ setTouchPassThrough(false) }, durationMs)
    }

    // --- Presenca viva: wake-word, estacionar/liberar ---

    fun onWakeWordAlert() {
        visualEngine.spawnEmojiReaction("\uD83D\uDC42") // ouvido
        hudView.burstParticles(14)
    }

    fun wakeUpAndRoam() {
        presenceController.enterFreeRoamingMode(visualEngine.activeNode)
        setTargetFps(60f)
        visualEngine.spawnEmojiReaction("⚡")
        hudView.burstParticles(24)
    }

    fun dockToEdge() {
        presenceController.enterDockedSentinelMode(visualEngine.activeNode)
        setTargetFps(30f)
        hudView.setVoiceActivity(false)
    }

    // --- Lip-Sync: chamado durante a fala ---
    fun setTalkingState(falando: Boolean) {
        visualEngine.activeNode?.playAnimation(if (falando) "Talk" else "Idle", loop = falando)
        hudView.setVoiceActivity(falando)
    }

    fun isSkeletalReady(): Boolean = skeletalAnimator != null

    fun flyToAndTouch(tx: Float, ty: Float, onArrive: () -> Unit) {
        val destX = (tx - params.width / 2).coerceAtLeast(0f)
        val destY = (ty - params.height / 2).coerceAtLeast(0f)

        // 120 FPS durante o voo (zero ghosting)
        setTargetFps(120f)

        // Pose de voo durante o deslocamento
        skeletalAnimator?.animateFlyingPose(tx - params.x)

        var clicked = false

        SpringAnimation(FloatValueHolder(params.x.toFloat())).apply {
            spring = SpringForce(destX).apply { stiffness = SpringForce.STIFFNESS_MEDIUM }
            addUpdateListener { _, v, _ ->
                params.x = v.toInt()
                wm.updateViewLayout(rootContainer, params)
            }
            start()
        }

        SpringAnimation(FloatValueHolder(params.y.toFloat())).apply {
            spring = SpringForce(destY).apply { stiffness = SpringForce.STIFFNESS_MEDIUM }
            addUpdateListener { _, v, _ ->
                params.y = v.toInt()
                wm.updateViewLayout(rootContainer, params)
            }
            addEndListener { _, _, _, _ ->
                if (!clicked) {
                    clicked = true
                    skeletalAnimator?.animateTouchAction(tx, params.x.toFloat()) {
                        setTouchPassThrough(true)
                        onArrive()
                        // Restaura 60 FPS apos o voo concluir (economiza CPU/GPU entre quadros)
                        Handler(Looper.getMainLooper()).postDelayed({
                            setTouchPassThrough(false)
                            skeletalAnimator?.resetToIdlePose()
                            setTargetFps(60f)
                        }, 250L)
                    } ?: run {
                        setTouchPassThrough(true)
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

    private fun enviarParaNuvem(texto: String) {
        // Pose "trabalhando" enquanto a IA processa
        skeletalAnimator?.animateWorkingLoop()

        // Reconstrói o mapa Set-of-Mark da tela atual (se a acessibilidade estiver ativa)
        val tagMapDescription = CopilotAccessibilityService.instance?.rebuildSoMMap().orEmpty()

        val url = "${DynamicEndpointManager.getUrl(this)}/neural/executar"
        val token = DynamicEndpointManager.getToken(this)
        val payload = JSONObject().apply {
            put("modo", CopilotCoreState.currentMode.name)
            put("texto", texto)
            put("ui_tree", tagMapDescription)
        }
        val req = Request.Builder().url(url)
            .addHeader("x-token", token)
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()
        OkHttpClient().newCall(req).enqueue(object : Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                skeletalAnimator?.resetToIdlePose()
                audioEngine.speak("Erro de rede na nuvem.")
            }
            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                response.use {
                    val resp = JSONObject(response.body?.string() ?: "{}").optString("resposta", "")
                    processarRespostaDaNuvem(resp)
                }
            }
        })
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
            .setContentText("Diga 'Mascote' a qualquer hora | Volume (-) 3x = parada de emergencia")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                1001, notif,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(1001, notif)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        presenceController.stopOrganicIdleLife()
        try { wm.removeView(rootContainer) } catch (_: Exception) {}
        audioEngine.shutdown()
        instance = null
    }
}
