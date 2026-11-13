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
import io.github.sceneview.math.Scale
import io.github.sceneview.node.ModelNode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MascotVisualEngine(
    private val context: Context,
    private val container: FrameLayout,
    private val sceneView: SceneView
) {
    var activeNode: ModelNode? = null
        private set

    init {
        configureGpuCpuPipeline()
    }

    private fun configureGpuCpuPipeline() {
        // Camada de hardware + fundo translucida (cor principal do mascote sobre a tela)
        sceneView.setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)
        sceneView.setBackgroundColor(Color.TRANSPARENT)

        // O SurfaceView do Filament deve ficar SOB os nos filhos, nao acima de tudo
        tryZOrderMediaOverlay()
        trySetIntCall("holder.setFormat", android.graphics.PixelFormat.TRANSLUCENT)
        trySkyboxNull()

        // Enquadramento inicial da camera (aproxima o corpo do personagem)
        tryCameraFrame()

        // Luz principal do Filament (via reflexao: a assinatura exata varia entre versoes)
        tryAddMainLight()
    }

    // zOrderMediaOverlay coloca o SurfaceView POR CIMA das janelas normais MAS ABAIXO de outros
    // SurfaceViews da mesma janela - permitindo que os nos 3D do sceneview renderizem por cima.
    private fun tryZOrderMediaOverlay() {
        try {
            val m = sceneView.javaClass.getMethod("setZOrderMediaOverlay", Boolean::class.javaPrimitiveType)
            m.invoke(sceneView, true)
        } catch (_: Exception) {
        }
    }

    private fun tryAddMainLight() {
        try {
            val lightManagerClass = Class.forName("com.google.android.filament.LightManager")
            val typeDirectional = lightManagerClass.getField("TYPE_DIRECTIONAL").getInt(null)
            val lightNodeClass = Class.forName("io.github.sceneview.node.LightNode")
            val filamentEngineClass = Class.forName("com.google.android.filament.Engine")
            val engine = sceneView.javaClass.getMethod("getEngine").invoke(sceneView) ?: return
            val lightNode = lightNodeClass.getConstructor(filamentEngineClass, Int::class.javaPrimitiveType)
                .newInstance(engine, typeDirectional)
            // addChildNode: encontra o metodo aceitando o tipo base de no (Node/ModelNode/SceneviewNode)
            val addChild = sceneView.javaClass.methods.firstOrNull {
                it.name == "addChildNode" && it.parameterCount == 1
            } ?: return
            addChild.invoke(sceneView, lightNode)
        } catch (_: Exception) {
            // O sceneview ja tem iluminacao interna; se a API diferir, o build nao quebra
        }
    }

    // --- Helpers de reflexao: aplicam apenas se a API existir na versao usada ---
    private fun trySetFloatCall(methodName: String, value: Boolean) {
        try {
            val m = sceneView.javaClass.getMethod(methodName, Boolean::class.javaPrimitiveType)
            m.invoke(sceneView, value)
        } catch (_: Exception) {
        }
    }

    private fun trySetIntCall(path: String, value: Int) {
        try {
            val parts = path.split(".")
            var target: Any = sceneView
            for (i in 0 until parts.size - 1) {
                val g = target.javaClass.getMethod("get" + parts[i].replaceFirstChar { it.uppercase() })
                target = g.invoke(target) ?: return
            }
            val m = target.javaClass.getMethod(parts.last(), Int::class.javaPrimitiveType)
            m.invoke(target, value)
        } catch (_: Exception) {
        }
    }

    private fun trySkyboxNull() {
        try {
            val m = sceneView.javaClass.methods.firstOrNull {
                it.name == "setSkybox" && it.parameterCount == 1
            } ?: return
            m.invoke(sceneView, arrayOfNulls<Any>(1))
        } catch (_: Exception) {
        }
    }

    private fun tryCameraFrame() {
        try {
            val camera = sceneView.javaClass.getMethod("getCameraNode").invoke(sceneView) ?: return
            val positionClass = io.github.sceneview.math.Position::class.java
            try {
                camera.javaClass
                    .getMethod("setPosition", positionClass)
                    .invoke(camera, io.github.sceneview.math.Position(0f, 0.8f, 3.6f))
            } catch (_: Exception) {
            }
            try {
                camera.javaClass
                    .getMethod("lookAt", positionClass)
                    .invoke(camera, io.github.sceneview.math.Position(0f, 0f, 0f))
            } catch (_: Exception) {
            }
        } catch (_: Exception) {
        }
    }

    fun applySkin(skin: RpgMascotSkin, onLoaded: (() -> Unit)? = null) {
        CoroutineScope(Dispatchers.IO).launch {
            val oldNode = activeNode
            val instance = sceneView.modelLoader.loadModelInstance(skin.fileName)

            withContext(Dispatchers.Main) {
                oldNode?.let { sceneView.removeChildNode(it) }
                if (instance != null) {
                    // Enquadra o modelo na camera (se a API existir nesta versao)
                    try {
                        val ttuc = instance.javaClass.methods.firstOrNull { it.name == "transformToUnitCube" }
                        ttuc?.invoke(instance)
                    } catch (_: Exception) {
                    }

                    val newNode = ModelNode(
                        modelInstance = instance,
                        scaleToUnits = skin.scale
                    ).apply {
                        position = Position(0f, 0f, 0f)
                        rotation = Rotation(0f, 0f, 0f)
                        scale = Scale(skin.scale, skin.scale, skin.scale)
                    }
                    sceneView.addChildNode(newNode)
                    newNode.playAnimation("Idle", loop = true)
                    activeNode = newNode
                    spawnEmojiReaction(skin.powerEmoji)
                    onLoaded?.invoke()
                } else {
                    spawnEmojiReaction("\u26A0\uFE0F")
                }
            }
        }
    }

    // Sincroniza a skin com o modo atual (chamado pelos 8 toques)
    fun syncSkinWithCurrentMode(mode: CopilotMode) {
        val skin = MascotRpgEngine.getCurrentSkin(context, mode)
        applySkin(skin) { spawnEmojiReaction(skin.powerEmoji) }
    }

    // Troca a roupa dentro do modo atual (duplo toque)
    fun cycleNextSkinInCurrentMode(): RpgMascotSkin {
        val mode = CopilotCoreState.currentMode
        val skin = MascotRpgEngine.nextSkinInTier(context, mode)
        applySkin(skin) { spawnEmojiReaction(skin.powerEmoji) }
        return skin
    }

    fun syncGender(gender: MascotGender) {
        MascotRpgEngine.setGender(context, gender)
        syncSkinWithCurrentMode(CopilotCoreState.currentMode)
    }

    // Compatibilidade com codigo existente
    fun cycleNextNormalSkin(): String = cycleNextSkinInCurrentMode().title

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

    // Reações corporais: cabeça, tronco, pes
    fun reactToBodyTouch(relativeY: Float) {
        val node = activeNode ?: return
        when {
            relativeY < 0.35f -> {
                spawnEmojiReaction("\u2764\uFE0F")
                node.rotation = Rotation(10f, 20f, 0f)
                playAnimationSafe(1)
            }
            relativeY <= 0.70f -> {
                spawnEmojiReaction("\uD83C\uDF99\uFE0F")
                node.rotation = Rotation(0f, -15f, 0f)
                playAnimationSafe(2)
            }
            else -> {
                spawnEmojiReaction("\u26A1")
                node.position = Position(0f, -0.35f, 0f)
                playAnimationSafe(3)
            }
        }

        Handler(Looper.getMainLooper()).postDelayed({
            node.rotation = Rotation(0f, 0f, 0f)
            node.position = Position(0f, 0f, 0f)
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
            } catch (_: Exception) {}
        }
    }
}
