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

import android.annotation.SuppressLint
import android.content.Context
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.os.Handler
import android.os.Looper
import androidx.dynamicanimation.animation.FloatValueHolder
import androidx.dynamicanimation.animation.SpringAnimation
import androidx.dynamicanimation.animation.SpringForce
import io.github.sceneview.math.Rotation

import kotlin.math.sin
import kotlin.math.hypot

class MascotInteractionController(
    private val context: Context,
    private val windowManager: WindowManager,
    private val rootContainer: View,
    private val params: WindowManager.LayoutParams,
    private val visualEngine: MascotVisualEngine,
    private val secretController: SecretUnlockController,
    private val presenceController: MascotPresenceController,
    private val onAnnounceStatus: () -> Unit = {},
    private val onGrab: () -> Unit = {},
    private val onRelease: () -> Unit = {},
    private val isMinimized: () -> Boolean = { false },
    private val onRestoreFromCorner: () -> Unit = {},
    private val onMinimizeToCorner: (Int) -> Unit = {},
    private val isPeekEdge: () -> Boolean = { false },
    private val onTogglePeekEdge: () -> Unit = {}
) {
    private var initialX = 0
    private val mainHandler = Handler(Looper.getMainLooper())

    // --- Contagem de toques para os comandos (1, 2, 3 toques) — 4+ = só emojis ---
    private var tapStreak = 0
    private var tapResolve: Runnable? = null
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f
    private var downTimeMs = 0L
    private var isDragging = false
    private var wasMinimizedOnDown = false
    private var freedThisGesture = false

    /**
     * Tamanho REAL da tela.
     *
     * `resources.displayMetrics` devolve o tamanho na orientacao em que o app foi
     * criado (1080x2400 em retrato) e NAO acompanha a rotacao - por isso o clamp
     * prendia o mascote em y<=640 ("travado no canto"). Aqui usamos as metricas
     * da janela, que acompanham a rotacao atual.
     */
    /** O mascote está no canto inferior esquerdo (zona do desbloqueio secreto Ultra)? */
    private fun isInSecretCorner(): Boolean {
        val dm = context.resources.displayMetrics
        val inLeft = params.x <= dm.widthPixels * 0.25f
        val inBottom = (params.y + params.height) >= dm.heightPixels * 0.75f
        return inLeft && inBottom
    }

    private fun screenBounds(): Pair<Int, Int> {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            val b = windowManager.currentWindowMetrics.bounds
            return b.width() to b.height()
        }
        @Suppress("DEPRECATION")
        val dm = android.util.DisplayMetrics()
        windowManager.defaultDisplay.getRealMetrics(dm)
        return dm.widthPixels to dm.heightPixels
    }

    private fun clampX(x: Int, width: Int): Int {
        val (sw, _) = screenBounds()
        return x.coerceIn(0, (sw - width).coerceAtLeast(0))
    }

    private fun clampY(y: Int, height: Int): Int {
        val (_, sh) = screenBounds()
        return y.coerceIn(0, (sh - height).coerceAtLeast(0))
    }

    /** Sempre devolve um canto valido (o mais proximo), para ATERRAR o mascote no canto ao soltar. */
    private fun nearestCorner(): Int {
        val (sw, sh) = screenBounds()
        val left = (params.x + params.width / 2) < sw / 2
        val top = (params.y + params.height / 2) < sh / 2
        return when {
            left && top -> 0
            !left && top -> 1
            left && !top -> 2
            else -> 3
        }
    }

    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {

        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            // Bolha de rosto (minimizado): um toque devolve o mascote para a tela.
            if (isMinimized()) {
                onRestoreFromCorner()
                return true
            }
            // No canto do desbloqueio Ultra, toques são do SEGREDO — não do mascote
            if (isInSecretCorner()) {
                visualEngine.spawnEmojiReaction("🛡️")
                return true
            }
            // --- MAPA DE TOQUES: 1=reação corporal · 2=voz · 3=status · 4+=só emojis ---
            tapStreak += 1
            val n = tapStreak
            tapResolve?.let { mainHandler.removeCallbacks(it) }
            val relativeY = (e.y / params.height.toFloat()).coerceIn(0f, 1f)
            // Feedback imediato em qualquer toque (emoji + pulso)
            visualEngine.spawnEmojiReaction(
                listOf("😄", "✨", "💖", "🌟", "😊", "👏", "💫").random()
            )
            visualEngine.avatarView.squashAndStretch()
            if (n == 1) {
                // 1 toque · comando: cortucão corporal (reage na hora)
                visualEngine.reactToBodyTouch(relativeY)
                hopToque()
            }
            // Resolve o comando quando a sequência de toques "fecha" (1.1s sem novo toque)
            val resolve = Runnable {
                when (tapStreak) {
                    2 -> {
                        // 2 toques · giro festivo (varredura) — SEM toque-voz; fala só por "mascote"
                        visualEngine.playSpin()
                        visualEngine.spawnEmojiReaction("🌀")
                    }
                    3 -> {
                        // 3 toques · reverência animada + status em bolha (nunca voz)
                        onAnnounceStatus()
                        visualEngine.spawnEmojiReaction("📋")
                        visualEngine.playBow()
                    }
                    else -> if (tapStreak >= 4) {
                        // 4+ toques · SOMENTE emojis/danças (nenhum comando)
                        visualEngine.playEmojiRain()
                        if (tapStreak >= 6) visualEngine.playDance()
                    }
                }
                tapStreak = 0
            }
            tapResolve = resolve
            mainHandler.postDelayed(resolve, 1100L)
            return true
        }

        override fun onDoubleTap(e: MotionEvent): Boolean {
            // 2 toques já ativam o modo ouvir no onSingleTapConfirmed — não duplicar
            return true
        }

        override fun onLongPress(e: MotionEvent) {
            // Seguro vira ANIMAÇÃO de onda — voz somente pela palavra "mascote"
            visualEngine.playWave()
            visualEngine.spawnEmojiReaction("👋")
        }
    })

    @SuppressLint("ClickableViewAccessibility")
    fun attachToView() {
        rootContainer.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)

            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downTimeMs = android.os.SystemClock.uptimeMillis()
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    isDragging = false
                    wasMinimizedOnDown = isMinimized()
                    freedThisGesture = false
                    // Toque real: braços reagem na hora
                    visualEngine.avatarView.acenar(700L)
                    // O dedo manda: mata qualquer voo automatico em andamento
                    onGrab()
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()

                    if (Math.hypot(dx.toDouble(), dy.toDouble()) > 12.0) {
                        isDragging = true
                        // Segurar e arrastar para fora do canto: LIBERTA o mascote inteiro na hora
                        if (wasMinimizedOnDown && Math.hypot(dx.toDouble(), dy.toDouble()) > 160.0) {
                            onRestoreFromCorner()
                            wasMinimizedOnDown = false
                            freedThisGesture = true
                        }
                        // Movimento livre por TODA a tela, sempre dentro dos limites
                        params.x = clampX(initialX + dx, params.width)
                        params.y = clampY(initialY + dy, params.height)
                        windowManager.updateViewLayout(rootContainer, params)

                        // Inclinacao aerodinamica conforme a direcao do arraste
                        val tiltY = (dx * 0.12f).coerceIn(-30f, 30f)
                        val tiltZ = (-dx * 0.05f).coerceIn(-15f, 15f)
                        visualEngine.activeNode?.rotation = Rotation(0f, tiltY, tiltZ)
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    wasMinimizedOnDown = false
                    onRelease()
                    val duracaoToqueMs = android.os.SystemClock.uptimeMillis() - downTimeMs
                    try { com.seuprojeto.copilot.data.memory.HumanMirroringEngine(context).observarGestoEHorario(duracaoToqueMs, "TOQUE") } catch (_: Exception) {}
                    // Peek mode ativo: toque no rosto espiando restaura o mascote
                    if (isPeekEdge() && !isDragging) {
                        onTogglePeekEdge()
                    } else if (!isDragging) {
                        // Bolha de rosto (minimizado): toque NAO dispara o gatilho secreto
                        if (!isMinimized()) {
                            // Toque no canto inferior esquerdo: verifica o gatilho secreto progressivo (4-5-6-7-8)
                            secretController.registerTouch(
                                event = event,
                                winX = params.x,
                                winY = params.y,
                                width = params.width,
                                height = params.height
                            )
                        }
                    } else {
                        // Soltou: minimiza apenas se o mascote estiver realmente encostando em DUAS bordas (canto).
                        // Se foi libertado no centro (freedThisGesture) ou esta no meio da tela, fica onde esta.
                        val (sw, sh) = screenBounds()
                        val encostadoNaBordaEsq = params.x < 150
                        val encostadoNaBordaDir = params.x + params.width > sw - 150
                        val encostadoNaBordaCima = params.y < 150
                        val encostadoNaBordaBaixo = params.y + params.height > sh - 150
                        val emCanto = (encostadoNaBordaEsq || encostadoNaBordaDir) && (encostadoNaBordaCima || encostadoNaBordaBaixo)
                        if (emCanto && !freedThisGesture) {
                            onMinimizeToCorner(nearestCorner())
                        } else {
                            // Peek/Edge-Dock: soltar encostado na borda (25dp) recolhe só o rosto
                            val margemSnapPx = (25 * context.resources.displayMetrics.density).toInt()
                            if (!isPeekEdge() && (params.x <= margemSnapPx || params.x + params.width >= sw - margemSnapPx)) {
                                // Encaixa no canto pelo MESMO sistema dos 4 cantos (sem peek paralelo)
                                onMinimizeToCorner(nearestCorner())
                            } else {
                                // Volta a rotacao frontal com inercia elastica (mascote fica onde soltou)
                                visualEngine.activeNode?.rotation = Rotation(0f, 0f, 0f)
                                visualEngine.avatarView.squashAndStretch()
                                smoothBounceStabilize()
                            }
                        }
                    }
                    true
                }
                else -> false
            }
        }
    }

    /** Pulinho curto e elástico quando o humano toca (tempo real, sem ValueAnimator). */
    private fun hopToque() {
        val baseY = params.y
        val hop = (params.height * 0.09f).toInt().coerceAtLeast(24)
        val inicio = System.nanoTime()
        val duracaoMs = 520f
        val tick = object : Runnable {
            override fun run() {
                val t = (((System.nanoTime() - inicio) / 1_000_000L) / duracaoMs).coerceIn(0f, 1f)
                params.y = baseY - (sin(t * Math.PI) * hop).toInt()
                try { windowManager.updateViewLayout(rootContainer, params) } catch (_: Exception) {}
                if (t < 1f) rootContainer.postOnAnimation(this) else params.y = baseY
            }
        }
        rootContainer.postOnAnimation(tick)
    }

    // Mola suave ao soltar o mascote na tela
    private fun smoothBounceStabilize() {
        SpringAnimation(FloatValueHolder(params.y.toFloat())).apply {
            spring = SpringForce(params.y.toFloat()).apply {
                stiffness = SpringForce.STIFFNESS_LOW
                // Damping crítico: 1.0f = sem bounce, suave (mascote gruda no dedo sem oscilar)
                dampingRatio = 1.0f
            }
            addUpdateListener { _, value, _ ->
                params.y = value.toInt()
                windowManager.updateViewLayout(rootContainer, params)
            }
            start()
        }
    }
}
