package com.seuprojeto.copilot

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import io.github.sceneview.math.Rotation
import kotlin.math.hypot
import kotlin.random.Random

class MascotInteractionController(
    private val context: Context,
    private val windowManager: WindowManager,
    private val rootContainer: View,
    private val params: WindowManager.LayoutParams,
    private val visualEngine: MascotVisualEngine,
    private val presenceController: MascotPresenceController,
    private val onMicRequest: () -> Unit = {},
    private val onAnnounceStatus: () -> Unit = {},
    private val onGrab: () -> Unit = {},
    private val onRelease: () -> Unit = {},
    /** 2 toques: abre microfone manual (push-to-talk). */
    private val onMicAtivado: () -> Unit = {},
    /** 3 toques: descansar em canto / acordar. */
    private val onToggleRestCorner: () -> Unit = {},
    /** 1 toque quando descansando: acordar e voltar ao normal. */
    private val isResting: () -> Boolean = { false },
) {
    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f
    private var downTimeMs = 0L
    private var isDragging = false
    private var longPressDisparado = false

    private val mainHandler = Handler(Looper.getMainLooper())
    private var contadorToques = 0
    private var processarToques: Runnable? = null

    private val moves = com.seuprojeto.copilot.ui.design.MascotWeaponsAndMovesFX.MovimentoDivertido.values()
        .filter { it != com.seuprojeto.copilot.ui.design.MascotWeaponsAndMovesFX.MovimentoDivertido.NENHUM }

    private fun screenBounds(): Pair<Int, Int> {
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            val b = windowManager.currentWindowMetrics.bounds
            b.width() to b.height()
        } else {
            @Suppress("DEPRECATION")
            val dm = android.util.DisplayMetrics()
            windowManager.defaultDisplay.getRealMetrics(dm)
            dm.widthPixels to dm.heightPixels
        }
    }

    private fun clampX(x: Int, width: Int): Int {
        val (sw, _) = screenBounds()
        return x.coerceIn(0, (sw - width).coerceAtLeast(0))
    }

    private fun clampY(y: Int, height: Int): Int {
        val (_, sh) = screenBounds()
        return y.coerceIn(0, (sh - height).coerceAtLeast(0))
    }

    private fun dispararAnimacaoVariada() {
        try {
            val av = visualEngine.avatarView
            av.squashAndStretch()
            // Variação ampla: escolhe movimento, repetições e efeitos aleatórios
            val reps = Random.nextInt(1, 4)
            repeat(reps) { i ->
                val delay = i * 180L
                mainHandler.postDelayed({
                    try {
                        val move = moves[Random.nextInt(moves.size)]
                        av.dispararMovimento(move)
                        when (Random.nextInt(0, 6)) {
                            0 -> av.acenar(900L)
                            1 -> av.squashAndStretch()
                            2 -> try { visualEngine.playIdleSafely() } catch (_: Exception) {}
                            3 -> try { visualEngine.spawnEmojiReaction(listOf("✨","🔥","⚡","🎯","💫","🌀","⭐","🤖")[Random.nextInt(8)]) } catch (_: Exception) {}
                            4 -> try { visualEngine.playWave() } catch (_: Exception) {}
                            else -> try { visualEngine.playJump() } catch (_: Exception) {}
                        }
                    } catch (_: Exception) {}
                }, delay)
            }
        } catch (_: Exception) {}
    }

    private fun registrarToqueLimpo() {
        contadorToques++
        processarToques?.let { mainHandler.removeCallbacks(it) }
        val runnable = Runnable {
            val total = contadorToques
            contadorToques = 0
            android.util.Log.i("MascotToque", "PROCESSAR total=$total resting=${isResting()}")
            try {
                when {
                    total >= 3 -> onToggleRestCorner()
                    total == 2 -> onMicAtivado()
                    else -> {
                        if (isResting()) {
                            onToggleRestCorner() // 1 toque acorda
                        } else {
                            dispararAnimacaoVariada()
                        }
                    }
                }
            } catch (_: Exception) {}
        }
        processarToques = runnable
        mainHandler.postDelayed(runnable, 320L)
    }

    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onSingleTapConfirmed(e: MotionEvent): Boolean = true
        override fun onDoubleTap(e: MotionEvent): Boolean = true
        override fun onLongPress(e: MotionEvent) {
            longPressDisparado = true
        }
    })

    @SuppressLint("ClickableViewAccessibility")
    fun attachToView() {
        rootContainer.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    android.util.Log.i("MascotToque", "DOWN raw=(${event.rawX},${event.rawY}) params=(${params.x},${params.y}) flags=${params.flags}")
                    downTimeMs = android.os.SystemClock.uptimeMillis()
                    val realX = (params.x + rootContainer.translationX).toInt()
                    val realY = (params.y + rootContainer.translationY).toInt()
                    params.x = realX; params.y = realY
                    rootContainer.translationX = 0f; rootContainer.translationY = 0f
                    try { windowManager.updateViewLayout(rootContainer, params) } catch (_: Exception) {}
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    isDragging = false
                    longPressDisparado = false
                    try { visualEngine.avatarView.acenar(500L) } catch (_: Exception) {}
                    onGrab()
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()
                    if (hypot(dx.toDouble(), dy.toDouble()) > 12.0) {
                        isDragging = true
                        params.x = clampX(initialX + dx, params.width)
                        params.y = clampY(initialY + dy, params.height)
                        windowManager.updateViewLayout(rootContainer, params)
                        val tiltY = (dx * 0.12f).coerceIn(-30f, 30f)
                        val tiltZ = (-dx * 0.05f).coerceIn(-15f, 15f)
                        visualEngine.activeNode?.rotation = Rotation(0f, tiltY, tiltZ)
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    android.util.Log.i("MascotToque", "UP dragging=$isDragging contador=$contadorToques")
                    onRelease()
                    val duracaoToqueMs = android.os.SystemClock.uptimeMillis() - downTimeMs
                    try { com.seuprojeto.copilot.data.memory.HumanMirroringEngine(context).observarGestoEHorario(duracaoToqueMs, "TOQUE") } catch (_: Exception) {}
                    if (!isDragging && !longPressDisparado) {
                        // Micro-vibração: o toque "parece" real, sem ordens nem ações ocultas.
                        try { rootContainer.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP) } catch (_: Exception) {}
                        registrarToqueLimpo()
                    } else if (isDragging) {
                        // Cantos suaves: ao soltar perto da borda, dá um leve "encosto"
                        // visual e estabiliza a rotação sem travar o mascote.
                        val (sw, sh) = screenBounds()
                        val pertoDaBorda = params.x < 40 || params.x + params.width > sw - 40 ||
                            params.y < 40 || params.y + params.height > sh - 40
                        visualEngine.activeNode?.rotation = Rotation(0f, 0f, 0f)
                        if (pertoDaBorda) {
                            try { visualEngine.spawnEmojiReaction("✨") } catch (_: Exception) {}
                        }
                        try { visualEngine.avatarView.squashAndStretch() } catch (_: Exception) {}
                    }
                    true
                }
                else -> false
            }
        }
    }
}
