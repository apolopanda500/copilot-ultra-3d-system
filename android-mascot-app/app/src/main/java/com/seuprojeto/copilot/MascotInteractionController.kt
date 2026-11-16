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
import io.github.sceneview.math.Rotation

import kotlin.math.sin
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
    private val isMinimized: () -> Boolean = { false },
    private val onRestoreFromCorner: () -> Unit = {},
    private val onMinimizeToCorner: (Int) -> Unit = {},
    private val isPeekEdge: () -> Boolean = { false },
    private val onTogglePeekEdge: () -> Unit = {},
    /** 2 toques: abre microfone manual (push-to-talk). */
    private val onMicAtivado: () -> Unit = {},
    /** 3+ toques: interação especial (acrobacia + frase). */
    private val onInteracaoEspecial: () -> Unit = {}
) {
    private var initialX = 0
    private val mainHandler = Handler(Looper.getMainLooper())

    // --- Contagem de toques limpos: janela de 320 ms distingue 1 / 2 / 3 toques ---
    private var contadorToques = 0
    private var processarToques: Runnable? = null
    private var longPressDisparado = false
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

    /** Conta toques limpos no ACTION_UP — fora do GestureDetector (que suprime
     *  onSingleTapConfirmed quando há duplo toque). Janela curta de 320 ms. */
    private fun registrarToqueLimpo() {
        contadorToques++
        processarToques?.let { mainHandler.removeCallbacks(it) }
        val runnable = Runnable {
            val total = contadorToques
            contadorToques = 0
            try {
                when {
                    total <= 1 -> {
                        if (isMinimized()) {
                            onRestoreFromCorner()
                        } else {
                            visualEngine.avatarView.squashAndStretch()
                            visualEngine.avatarView.dispararMovimento(
                                com.seuprojeto.copilot.ui.design.MascotWeaponsAndMovesFX.MovimentoDivertido.DANCINHA_VITORIA
                            )
                            try { visualEngine.playIdleSafely() } catch (_: Exception) {}
                        }
                    }
                    total == 2 -> onMicAtivado()
                    else -> {
                        visualEngine.avatarView.dispararMovimento(
                            com.seuprojeto.copilot.ui.design.MascotWeaponsAndMovesFX.MovimentoDivertido.GOLPE_ESPADA
                        )
                        onInteracaoEspecial()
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
            // Toque longo: esconde no canto mais próximo (só o rosto espiando).
            longPressDisparado = true
            contadorToques = 0
            onMinimizeToCorner(nearestCorner())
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
                    longPressDisparado = false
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
                        // Gatilho secreto de 8 toques REMOVIDO (conflitava com 1/2/3 toques).
                        // Toque limpo entra na contagem de 320 ms.
                        if (!longPressDisparado) registrarToqueLimpo()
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
    // Sem mola paralela: o SmoothMascotMotionController já amortecia o soltar.
    private fun smoothBounceStabilize() {}

    // Pulo virou efeito visual no Canvas — sem animação paralela da janela.
    private fun hopToque() { visualEngine.avatarView.squashAndStretch() }
}
