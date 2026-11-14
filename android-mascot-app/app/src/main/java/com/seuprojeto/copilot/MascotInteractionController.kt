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
import androidx.dynamicanimation.animation.FloatValueHolder
import androidx.dynamicanimation.animation.SpringAnimation
import androidx.dynamicanimation.animation.SpringForce
import io.github.sceneview.math.Rotation

class MascotInteractionController(
    context: Context,
    private val windowManager: WindowManager,
    private val rootContainer: View,
    private val params: WindowManager.LayoutParams,
    private val visualEngine: MascotVisualEngine,
    private val secretController: SecretUnlockController,
    private val presenceController: MascotPresenceController,
    private val onActivateVoice: () -> Unit,
    private val onSkinAnnounce: (String) -> Unit,
    private val onGrab: () -> Unit = {},
    private val isMinimized: () -> Boolean = { false },
    private val onRestoreFromCorner: () -> Unit = {},
    private val onMinimizeToCorner: (Int) -> Unit = {}
) {
    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f
    private var isDragging = false

    /**
     * Tamanho REAL da tela.
     *
     * `resources.displayMetrics` devolve o tamanho na orientacao em que o app foi
     * criado (1080x2400 em retrato) e NAO acompanha a rotacao - por isso o clamp
     * prendia o mascote em y<=640 ("travado no canto"). Aqui usamos as metricas
     * da janela, que acompanham a rotacao atual.
     */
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
            // Altura relativa do toque no corpo (0.0 = topo da cabeca, 1.0 = pes)
            val relativeY = (e.y / params.height.toFloat()).coerceIn(0f, 1f)
            visualEngine.reactToBodyTouch(relativeY)
            visualEngine.avatarView.squashAndStretch()

            if (relativeY in 0.35f..0.70f) {
                // Tronco: ativa o microfone para conversar
                onActivateVoice()
            }
            // Um toque NAO estaciona mais o mascote na borda (era o que o deixava
            // "travado no canto"). Ele fica onde o usuario deixou.
            return true
        }

        override fun onDoubleTap(e: MotionEvent): Boolean {
            // Duplo toque: troca a roupa/aparência dentro do modo atual
            val newSkin = visualEngine.cycleNextSkinInCurrentMode()
            onSkinAnnounce("Aparência: ${newSkin.title}")
            return true
        }

        override fun onLongPress(e: MotionEvent) {
            // Pressionar longo: giro suave de 360 graus admirando o modelo
            visualEngine.spawnEmojiReaction("\uD83C\uDF1F")
            val node = visualEngine.activeNode ?: return
            var angle = 0
            val step = 15
            val handler = android.os.Handler(android.os.Looper.getMainLooper())
            val runnable = object : Runnable {
                override fun run() {
                    node.rotation = Rotation(0f, angle.toFloat(), 0f)
                    angle = (angle + step) % 360
                    if (angle != 0) handler.postDelayed(this, 30L)
                    else node.rotation = Rotation(0f, 0f, 0f)
                }
            }
            handler.post(runnable)
        }
    })

    @SuppressLint("ClickableViewAccessibility")
    fun attachToView() {
        rootContainer.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)

            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    isDragging = false
                    // O dedo manda: mata qualquer voo automatico em andamento
                    onGrab()
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()

                    if (Math.hypot(dx.toDouble(), dy.toDouble()) > 12.0) {
                        isDragging = true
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
                    if (!isDragging) {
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
                        // Soltou: o mascote sempre ATERRISSA no canto mais proximo (metade do rosto)
                        onMinimizeToCorner(nearestCorner())
                    }
                    true
                }
                else -> false
            }
        }
    }

    // Mola suave ao soltar o mascote na tela
    private fun smoothBounceStabilize() {
        SpringAnimation(FloatValueHolder(params.y.toFloat())).apply {
            spring = SpringForce(params.y.toFloat()).apply {
                stiffness = SpringForce.STIFFNESS_LOW
                dampingRatio = SpringForce.DAMPING_RATIO_MEDIUM_BOUNCY
            }
            addUpdateListener { _, value, _ ->
                params.y = value.toInt()
                windowManager.updateViewLayout(rootContainer, params)
            }
            start()
        }
    }
}
