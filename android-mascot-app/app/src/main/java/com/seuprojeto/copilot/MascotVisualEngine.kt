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

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.TextView
import io.github.sceneview.SceneView
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.node.ModelNode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class MascotSkin(
    val fileName: String,
    val displayName: String,
    val scale: Float,
    val isUltraOnly: Boolean,
    val signatureEmoji: String
) {
    // --- GUARDA-ROUPA MODO NORMAL (aparências leves, amigáveis) ---
    NORMAL_CASUAL("mascote_normal_casual.glb", "Casual Dia a Dia", 1.20f, false, "😊"),
    NORMAL_ESTUDO("mascote_normal_estudo.glb", "Visual Estudo & Foco", 1.20f, false, "📚"),
    NORMAL_SPORT("mascote_normal_sport.glb", "Visual Leve Esportivo", 1.20f, false, "✨"),

    // --- GUARDA-ROUPA MODO ULTRA (aparências pesadas, imponentes) ---
    ULTRA_ARMORED("mascote_ultra_armadura.glb", "Armadura Titânio Pesada", 1.38f, true, "🛡️"),
    ULTRA_CYBER("mascote_ultra_ciborgue.glb", "Exoesqueleto Cyber Neon", 1.40f, true, "⚡"),
    ULTRA_OVERLORD("mascote_ultra_soberano.glb", "Soberano Black & Gold", 1.42f, true, "🔥")
}

class MascotVisualEngine(
    private val context: Context,
    private val container: FrameLayout,
    private val sceneView: SceneView
) {
    private var normalIndex = 0
    private var ultraIndex = 0

    private val normalWardrobe = MascotSkin.values().filter { !it.isUltraOnly }
    private val ultraWardrobe = MascotSkin.values().filter { it.isUltraOnly }

    var activeNode: ModelNode? = null
        private set

    init {
        configureGpuCpuPipeline()
    }

    // Otimização GPU: camada de hardware + fundo transparente
    private fun configureGpuCpuPipeline() {
        sceneView.setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)
        sceneView.setBackgroundColor(Color.TRANSPARENT)
    }

    // Carregamento assíncrono de corpo inteiro (thread IO -> main para a cena)
    fun applySkin(skin: MascotSkin, onLoaded: (() -> Unit)? = null) {
        CoroutineScope(Dispatchers.IO).launch {
            val oldNode = activeNode
            val instance = sceneView.modelLoader.loadModelInstance(skin.fileName)

            withContext(Dispatchers.Main) {
                oldNode?.let { sceneView.removeChildNode(it) }
                if (instance != null) {
                    val newNode = ModelNode(
                        modelInstance = instance,
                        scaleToUnits = skin.scale
                    ).apply {
                        position = Position(0f, -0.55f, 0f)
                        rotation = Rotation(0f, 0f, 0f)
                    }
                    sceneView.addChildNode(newNode)
                    newNode.playAnimation("Idle", loop = true)
                    activeNode = newNode
                    onLoaded?.invoke()
                } else {
                    spawnEmojiReaction("⚠️")
                }
            }
        }
    }

    // Sincroniza o traje com o modo atual (chamado pelo gatilho secreto)
    fun syncSkinWithCurrentMode(mode: CopilotMode) {
        val targetSkin = if (mode == CopilotMode.ULTRA_SECRET) {
            ultraWardrobe[ultraIndex]
        } else {
            normalWardrobe[normalIndex]
        }
        applySkin(targetSkin) { spawnEmojiReaction(targetSkin.signatureEmoji) }
    }

    // Duplo toque: troca apenas dentro do modo atual
    fun cycleNextSkinInCurrentMode(): MascotSkin {
        return if (CopilotCoreState.currentMode == CopilotMode.ULTRA_SECRET) {
            ultraIndex = (ultraIndex + 1) % ultraWardrobe.size
            val next = ultraWardrobe[ultraIndex]
            applySkin(next) { spawnEmojiReaction(next.signatureEmoji) }
            next
        } else {
            normalIndex = (normalIndex + 1) % normalWardrobe.size
            val next = normalWardrobe[normalIndex]
            applySkin(next) { spawnEmojiReaction(next.signatureEmoji) }
            next
        }
    }

    fun spawnEmojiReaction(emoji: String) {
        if (container.width == 0 || container.height == 0) return
        val emojiView = TextView(context).apply {
            text = emoji
            textSize = 28f
            setShadowLayer(6f, 0f, 3f, Color.BLACK)
        }

        val lp = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            leftMargin = ((container.width / 2) - 30).coerceAtLeast(0)
            topMargin = (container.height / 4).coerceAtLeast(0)
        }

        container.addView(emojiView, lp)

        val moveUp = ObjectAnimator.ofFloat(emojiView, "translationY", 0f, -140f)
        val fadeOut = ObjectAnimator.ofFloat(emojiView, "alpha", 1f, 0f)
        val scaleX = ObjectAnimator.ofFloat(emojiView, "scaleX", 0.6f, 1.3f, 1.0f)
        val scaleY = ObjectAnimator.ofFloat(emojiView, "scaleY", 0.6f, 1.3f, 1.0f)

        AnimatorSet().apply {
            playTogether(moveUp, fadeOut, scaleX, scaleY)
            duration = 1100L
            interpolator = DecelerateInterpolator()
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    container.removeView(emojiView)
                }
            })
            start()
        }
    }

    // Reações corporais: cabeça=❤️, tronco=🎙️, pés=⚡
    fun reactToBodyTouch(relativeY: Float) {
        val node = activeNode ?: return
        when {
            relativeY < 0.35f -> {
                spawnEmojiReaction("❤️")
                node.rotation = Rotation(10f, 20f, 0f)
                playAnimationSafe(1)
            }
            relativeY <= 0.70f -> {
                spawnEmojiReaction("🎙️")
                node.rotation = Rotation(0f, -15f, 0f)
                playAnimationSafe(2)
            }
            else -> {
                spawnEmojiReaction("⚡")
                node.position = Position(0f, -0.35f, 0f)
                playAnimationSafe(3)
            }
        }

        Handler(Looper.getMainLooper()).postDelayed({
            node.rotation = Rotation(0f, 0f, 0f)
            node.position = Position(0f, -0.55f, 0f)
            node.playAnimation("Idle", loop = true)
        }, 900L)
    }

    private fun playAnimationSafe(index: Int) {
        val node = activeNode ?: return
        val clip = when (index) {
            1 -> "Wave"
            2 -> "Listen"
            3 -> "Jump"
            else -> "Idle"
        }
        try {
            node.playAnimation(clip, loop = false)
        } catch (_: Exception) {
            try {
                node.playAnimation("Idle", loop = false)
            } catch (_: Exception) {
                // Clip indisponível neste modelo: mantém idle
            }
        }
    }
}
