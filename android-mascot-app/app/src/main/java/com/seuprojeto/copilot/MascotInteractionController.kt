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
    private val onSkinAnnounce: (String) -> Unit
) {
    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f
    private var isDragging = false

    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {

        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            // Altura relativa do toque no corpo (0.0 = topo da cabeca, 1.0 = pes)
            val relativeY = (e.y / params.height.toFloat()).coerceIn(0f, 1f)
            visualEngine.reactToBodyTouch(relativeY)

            if (relativeY in 0.35f..0.70f) {
                // Tronco: ativa o microfone para conversar
                onActivateVoice()
            } else {
                // Cabeca ou pes: alterna FREE_ROAMING <-> DOCKED_SENTINEL
                presenceController.togglePresenceState(visualEngine.activeNode) { _ -> }
            }
            return true
        }

        override fun onDoubleTap(e: MotionEvent): Boolean {
            // Duplo toque: troca a roupa/aparencia dentro do modo atual
            val newSkin = visualEngine.cycleNextSkinInCurrentMode()
            onSkinAnnounce("Aparencia alterada para ${newSkin.displayName}")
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
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()

                    if (Math.hypot(dx.toDouble(), dy.toDouble()) > 12.0) {
                        isDragging = true
                        params.x = initialX + dx
                        params.y = initialY + dy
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
                        // Toque no canto inferior esquerdo: verifica o gatilho secreto progressivo (4-5-6-7-8)
                        secretController.registerTouch(
                            event = event,
                            winX = params.x,
                            winY = params.y,
                            width = params.width,
                            height = params.height
                        )
                    } else {
                        // Volta a rotacao frontal com inercia elastica
                        visualEngine.activeNode?.rotation = Rotation(0f, 0f, 0f)
                        smoothBounceStabilize()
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
