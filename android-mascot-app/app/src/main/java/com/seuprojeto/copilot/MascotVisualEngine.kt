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
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.math.Scale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Motor visual do mascote.
 *
 * O personagem e desenhado em Canvas (MascotAvatarView) - sem Filament, sem
 * SurfaceView e sem o "quadrado preto" que aparecia atras do modelo 3D.
 */
class MascotVisualEngine(
    private val context: Context,
    private val container: FrameLayout,
    val avatarView: MascotAvatarView
) {
    val activeNode: MascotPose = avatarView.pose

    /** Escala de referencia da arte (1.0 = arte no tamanho natural). */
    val baseScale: Float = 0.68f

    private val mainHandler = Handler(Looper.getMainLooper())

    fun applySkin(skin: RpgMascotSkin, onLoaded: (() -> Unit)? = null) {
        CoroutineScope(Dispatchers.Main).launch {
            avatarView.baseScale = baseScale
            avatarView.setSkin(skin)
            activeNode.scale = Scale(1f, 1f, 1f)
            activeNode.rotation = Rotation(0f, 0f, 0f)
            activeNode.position = Position(0f, 0f, 0f)
            activeNode.playAnimation("Idle", 1f, true)
            avatarView.invalidate()
            spawnEmojiReaction(skin.powerEmoji)
            onLoaded?.invoke()
        }
    }

    fun playIdleSafely(node: MascotPose? = activeNode) {
        node?.playAnimation("Idle", 1f, true)
        avatarView.olhosFechados = false
        avatarView.humor = "neutro"
        avatarView.invalidate()
    }

    fun scaled(factor: Float): Scale = Scale(factor, factor, factor)

    @Suppress("UNUSED_PARAMETER")
    fun syncSkinWithCurrentMode(mode: CopilotMode) {
        // A arte Canvas e a fonte de verdade para tipo/paleta (tipoIndex/paletaIndex).
        avatarView.aplicarAparenciaSalva()
        avatarView.olhosFechados = false
        avatarView.humor = "neutro"
    }

    /**
     * Troca o traje/aparencia REAL do mascote: avanca o tipo Canvas
     * (Robo > Gata > Dragao > Alien > Astronauta > Coruja > Fenix > Pirata > Coelho),
     * ajusta o genero e redesenha. Usado pelo botao TRAJE e pelo duplo toque.
     */
    fun cycleNextSkinInCurrentMode(): RpgMascotSkin {
        CopilotSettings.init(context)
        val tipos = TiposMascote.values()
        val novo = (CopilotSettings.tipoIndex + 1).mod(tipos.size)
        CopilotSettings.tipoIndex = novo
        if (tipos[novo] == TiposMascote.GATA) CopilotSettings.genero = "feminino"
        avatarView.aplicarAparenciaSalva()
        spawnEmojiReaction("👕")
        return MascotRpgEngine.getCurrentSkin(context, CopilotCoreState.currentMode)
    }

    fun syncGender(gender: MascotGender) {
        MascotRpgEngine.setGender(context, gender)
        syncSkinWithCurrentMode(CopilotCoreState.currentMode)
    }

    fun cycleNextNormalSkin(): String = cycleNextSkinInCurrentMode().title

    fun spawnEmojiReaction(emoji: String) {
        if (container.width == 0 || container.height == 0) return
        val emojiView = TextView(context).apply {
            text = emoji
            textSize = 30f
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

    // Movimento vivo (importado do mascote-copilot): curva de Bezier + tremor + sway.
    // Modo OPCIONAL: ativado via CopilotCoreState.motionStyle = "bezier". Nao substitui o movimento atual.
    fun moveToBezier(targetX: Float, targetY: Float, onEnd: (() -> Unit)? = null) {
        val view = avatarView
        val path = android.graphics.Path().apply {
            moveTo(view.x, view.y)
            quadTo(
                (view.x + targetX) / 2f,
                view.y - 120f,
                targetX,
                targetY
            )
        }
        val anim = ObjectAnimator.ofFloat(view, android.view.View.X, android.view.View.Y, path).apply {
            duration = 420L
            interpolator = android.view.animation.AccelerateDecelerateInterpolator()
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    onEnd?.invoke()
                }
            })
        }
        anim.start()
    }

    // Reacoes corporais: cabeca, tronco, pes
    fun reactToBodyTouch(relativeY: Float) {
        when {
            relativeY < 0.35f -> {
                spawnEmojiReaction("\u2764\uFE0F")
                activeNode.rotation = Rotation(10f, 20f, 0f)
                avatarView.humor = "aberto"
            }
            relativeY <= 0.70f -> {
                spawnEmojiReaction("\uD83C\uDF99\uFE0F")
                activeNode.rotation = Rotation(0f, -15f, 0f)
                avatarView.humor = "neutro"
            }
            else -> {
                spawnEmojiReaction("\u26A1")
                activeNode.position = Position(0f, -0.35f, 0f)
                avatarView.humor = "aberto"
            }
        }
        avatarView.invalidate()

        mainHandler.postDelayed({
            activeNode.rotation = Rotation(0f, 0f, 0f)
            activeNode.position = Position(0f, 0f, 0f)
            avatarView.humor = "neutro"
            avatarView.invalidate()
        }, 900L)
    }
}
