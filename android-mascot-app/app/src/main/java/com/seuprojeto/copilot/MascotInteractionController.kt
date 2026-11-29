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
    /** 2 toques: ativa comando por voz. */
    private val onMicAtivado: () -> Unit = {},
    /** Mantido por compatibilidade; nao usado no novo gesto simplificado. */
    private val onToggleRestCorner: () -> Unit = {},
    private val isResting: () -> Boolean = { false },
    /** 1 toque: abre mini teclado para comando escrito. */
    private val onSingleTap: () -> Unit = {},
    /** Soltar apos arraste: ancora no canto mais proximo. */
    private val onSnapToCorner: (() -> Unit)? = null,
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

    private fun snapToNearestCorner() {
        if (onSnapToCorner != null) {
            try { onSnapToCorner.invoke() } catch (_: Exception) {}
            return
        }
        try {
            val (sw, sh) = screenBounds()
            val margin = (16 * context.resources.displayMetrics.density).toInt()
            val maxX = (sw - params.width - margin).coerceAtLeast(margin)
            val maxY = (sh - params.height - margin).coerceAtLeast(margin)
            val centerX = params.x + params.width / 2
            val centerY = params.y + params.height / 2
            val targetX = if (centerX < sw / 2) margin else maxX
            val targetY = if (centerY < sh / 2) margin else maxY
            params.x = targetX
            params.y = targetY
            windowManager.updateViewLayout(rootContainer, params)
        } catch (_: Exception) {}
    }

    private fun registrarToqueLimpo() {
        contadorToques++
        processarToques?.let { mainHandler.removeCallbacks(it) }
        val runnable = Runnable {
            val total = contadorToques
            contadorToques = 0
            try {
                when {
                    total >= 2 -> onMicAtivado() // 2 toques: comando por voz
                    else -> onSingleTap()          // 1 toque: mini teclado para comando escrito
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
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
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
                        try { windowManager.updateViewLayout(rootContainer, params) } catch (_: Exception) {}
                        val tiltY = (dx * 0.12f).coerceIn(-30f, 30f)
                        val tiltZ = (-dx * 0.05f).coerceIn(-15f, 15f)
                        try { visualEngine.activeNode?.rotation = Rotation(0f, tiltY, tiltZ) } catch (_: Exception) {}
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    onRelease()
                    val duracaoToqueMs = android.os.SystemClock.uptimeMillis() - downTimeMs
                    try { com.seuprojeto.copilot.data.memory.HumanMirroringEngine(context).observarGestoEHorario(duracaoToqueMs, "TOQUE") } catch (_: Exception) {}
                    if (!isDragging && !longPressDisparado && event.actionMasked == MotionEvent.ACTION_UP) {
                        try { rootContainer.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP) } catch (_: Exception) {}
                        registrarToqueLimpo()
                    } else if (isDragging) {
                        try { visualEngine.activeNode?.rotation = Rotation(0f, 0f, 0f) } catch (_: Exception) {}
                        snapToNearestCorner()
                        try { visualEngine.avatarView.squashAndStretch() } catch (_: Exception) {}
                    }
                    true
                }
                else -> false
            }
        }
    }
}
