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
    val avatarView: MascotAvatarView,
    private val onExpandWindow: (() -> Unit)? = null
) {
    val activeNode: MascotPose = avatarView.pose

    /** Escala de referencia da arte (1.0 = arte no tamanho natural). */
    val baseScale: Float = 0.60f

    private val mainHandler = Handler(Looper.getMainLooper())

    // HistÃ³rico para nunca repetir o mesmo emoji logo em seguida
    private val historicoEmojis = ArrayDeque<String>()

    /** Escolhe um emoji GARANTIDAMENTE diferente dos Ãºltimos (filas sem repetiÃ§Ã£o). */
    fun emojiVivo(candidatos: List<String>): String {
        if (candidatos.isEmpty()) return "âœ¨"
        val disponiveis = candidatos.filter { it !in historicoEmojis }
        val escolhido = if (disponiveis.isNotEmpty()) disponiveis.random() else candidatos.random()
        if (historicoEmojis.size >= 8) historicoEmojis.removeLast()
        historicoEmojis.addFirst(escolhido)
        return escolhido
    }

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
     * Troca o traje/aparencia REAL do mascote: avanca PARA O PROXIMO tipo Canvas
     * (Robo > Gata > Dragao > Alien > Astronauta > Coruja > Fenix > Pirata > Coelho)
     * a partir do tipo atual (seja auto ou manual), ajusta o genero e redesenha.
     * Usado pelo botao TRAJE e pelo duplo toque.
     */
    fun cycleNextSkinInCurrentMode(): RpgMascotSkin {
        CopilotSettings.init(context)
        val tipos = TiposMascote.values()
        val atual = CopilotSettings.tipoIndex
        val base = if (atual >= 0) atual else {
            val nivel = MascotGamerProgression.getStats(context).level.coerceIn(1, 10)
            ((nivel - 1) * (tipos.size - 1) / 9).coerceIn(0, tipos.size - 1)
        }
        val novo = (base + 1).mod(tipos.size)
        CopilotSettings.tipoIndex = novo
        if (tipos[novo] == TiposMascote.GATA) CopilotSettings.genero = "feminino"
        avatarView.aplicarAparenciaSalva()
        spawnEmojiReaction("ðŸ‘•")
        return MascotRpgEngine.getCurrentSkin(context, CopilotCoreState.currentMode)
    }

    fun syncGender(gender: MascotGender) {
        MascotRpgEngine.setGender(context, gender)
        syncSkinWithCurrentMode(CopilotCoreState.currentMode)
    }

    fun cycleNextNormalSkin(): String = cycleNextSkinInCurrentMode().title

    fun spawnEmojiReaction(emoji: String) {
        if (container.width == 0 || container.height == 0) return
        // Abre espaÃ§o suficiente acima da janela para o emoji subir por inteiro
        try { onExpandWindow?.invoke() } catch (_: Exception) {}

        val emojiView = TextView(context).apply {
            text = emoji
            textSize = 46f // emoji maior e mais vivo
            setShadowLayer(9f, 0f, 4f, Color.BLACK)
        }

        val lp = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            leftMargin = ((container.width / 2) - 42).coerceAtLeast(0)
            topMargin = (container.height * 0.30f).toInt().coerceAtLeast(0)
        }

        container.addView(emojiView, lp)

        val moveUp = ObjectAnimator.ofFloat(emojiView, "translationY", 0f, -280f)
        val fadeOut = ObjectAnimator.ofFloat(emojiView, "alpha", 1f, 0f)
        val scaleX = ObjectAnimator.ofFloat(emojiView, "scaleX", 0.6f, 1.35f, 1.0f)
        val scaleY = ObjectAnimator.ofFloat(emojiView, "scaleY", 0.6f, 1.35f, 1.0f)
        val wobble = ObjectAnimator.ofFloat(emojiView, "rotation", -18f, 16f, -10f, 6f, -2f, 0f)

        AnimatorSet().apply {
            playTogether(moveUp, fadeOut, scaleX, scaleY, wobble)
            duration = 2500L // 2.5x mais tempo na tela para acompanhar o mascote
            interpolator = DecelerateInterpolator()
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    container.removeView(emojiView)
                }
            })
            start()
        }
        // Garantia: remove tambÃ©m por tempo, mesmo com animaÃ§Ãµes desligadas no aparelho
        mainHandler.postDelayed({ try { container.removeView(emojiView) } catch (_: Exception) {} }, 2700L)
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
        // Toque real: o corpo responde (squash + braÃ§os) na hora
        avatarView.acenar(1200L)
        avatarView.squashAndStretch()
        val funEmojisTopo = listOf("\u2764\uFE0F", "\uD83D\uDE0D", "\u2B50", "\u2728", "\uD83D\uDC98")
        val funEmojisPeito = listOf("\uD83C\uDF99\uFE0F", "\uD83C\uDFA4", "\uD83D\uDC43", "\uD83D\uDC41\uFE0F", "\uD83D\uDDE3\uFE0F")
        val funEmojisPernas = listOf("\u26A1", "\uD83E\uDD38", "\uD83D\uDD25", "\uD83D\uDCAA", "\uD83D\uDC9B")
        when {
            relativeY < 0.35f -> {
                spawnEmojiReaction(emojiVivo(funEmojisTopo))
                activeNode.rotation = Rotation(10f, 20f, 0f)
                avatarView.humor = "aberto"
            }
            relativeY <= 0.70f -> {
                spawnEmojiReaction(emojiVivo(funEmojisPeito))
                activeNode.rotation = Rotation(0f, -15f, 0f)
                avatarView.humor = "neutro"
            }
            else -> {
                spawnEmojiReaction(emojiVivo(funEmojisPernas))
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

    // -------- MOVIMENTOS COMPLEXOS (executados por voz/gesto) --------

    /** Acena: pulso de rotaÃ§Ã£o alternado nas "mÃ£os". */
    fun playWave() {
        spawnEmojiReaction("ðŸ‘‹")
        avatarView.acenar(1600L)
        activeNode.rotation = Rotation(10f, 28f, 0f)
        mainHandler.postDelayed({ activeNode.rotation = Rotation(10f, -28f, 0f) }, 180L)
        mainHandler.postDelayed({ activeNode.rotation = Rotation(10f, 28f, 0f) }, 360L)
        mainHandler.postDelayed({ activeNode.rotation = Rotation(0f, 0f, 0f) }, 620L)
    }

    /** DanÃ§a curta: pulsaÃ§Ã£o e balanÃ§o lateral. */
    fun playDance() {
        spawnEmojiReaction("ðŸ’ƒ")
        avatarView.acenar(2400L)
        var count = 0
        val tick = object : Runnable {
            override fun run() {
                count += 1
                val lado = if (count % 2 == 0) 18f else -18f
                val z = (Math.sin(count * 0.9) * 10.0).toFloat()
                activeNode.rotation = Rotation(22f, lado, z)
                if (count < 10) mainHandler.postDelayed(this, 140L)
                else activeNode.rotation = Rotation(0f, 0f, 0f)
            }
        }
        mainHandler.post(tick)
    }

    /** ReverÃªncia: inclina o corpo para frente. */
    fun playBow() {
        spawnEmojiReaction("ðŸ™‡")
        activeNode.rotation = Rotation(55f, 0f, 0f)
        mainHandler.postDelayed({ activeNode.rotation = Rotation(0f, 0f, 0f) }, 620L)
    }

    /** Pulo elÃ¡stico: 2 squash & stretch seguidos. */
    fun playJump() {
        spawnEmojiReaction("ðŸ¦˜")
        avatarView.squashAndStretch()
        mainHandler.postDelayed({ avatarView.squashAndStretch() }, 240L)
        mainHandler.postDelayed({ avatarView.squashAndStretch() }, 480L)
    }

    /** Giro completo de 360Â° com pico de escala no meio. */
    fun playSpin() {
        spawnEmojiReaction("ðŸŒ€")
        val base = activeNode.scale ?: scaled(1f)
        val big = Scale(base.x * 1.25f, base.y * 1.25f, base.z * 1.25f)
        val frames = 12
        for (i in 0..frames) {
            mainHandler.postDelayed({
                val t = i / frames.toFloat()
                val angulo = t * 360f
                val flip = if (t < 0.5f) t * 2f else (1f - t) * 2f
                val s = Scale(
                    base.x + (big.x - base.x) * flip,
                    base.y + (big.y - base.y) * flip,
                    base.z + (big.z - base.z) * flip
                )
                activeNode.rotation = Rotation(0f, angulo, if (t < 0.5f) 12f * flip else -12f * flip)
                activeNode.scale = s
                avatarView.invalidate()
            }, (i * 45L))
        }
        mainHandler.postDelayed({
            activeNode.rotation = Rotation(0f, 0f, 0f)
            activeNode.scale = base
            avatarView.invalidate()
        }, frames * 45L + 60L)
    }

    /** Chuva de 10 emojis aleatÃ³rios (festa no toque). */
    fun playEmojiRain() {
        val chuva = listOf("ðŸŽ‰", "âœ¨", "ðŸ’–", "ðŸŒŸ", "ðŸ’«", "â­", "ðŸ¥³", "ðŸ’›", "ðŸ’œ", "ðŸ’™", "ðŸŽŠ", "ðŸ˜„")
        for (i in 0 until 10) {
            mainHandler.postDelayed({ spawnEmojiReaction(emojiVivo(chuva)) }, i * 140L)
        }
        avatarView.squashAndStretch()
    }

    /**
     * TRANSFORMAÃ‡ÃƒO ULTRA: sequÃªncia Ã©pica em 3 atos.
     * 1) Encolhe (carga) â†’ 2) Giro 720Â° + explosÃ£o de escala â†’ 3) Coroa e chuva dourada.
     */
    fun playTransformUltra() {
        spawnEmojiReaction("âš¡")
        val base = activeNode.scale ?: scaled(1f)
        // Ato 1 Â· carga (0-500ms): encolhe pulsando
        val cargas = listOf(0.85f, 0.72f, 0.85f, 0.72f, 0.9f)
        cargas.forEachIndexed { i, f ->
            mainHandler.postDelayed({
                activeNode.scale = Scale(base.x * f, base.y * f, base.z * f)
                activeNode.rotation = Rotation(0f, 0f, if (i % 2 == 0) 8f else -8f)
                avatarView.invalidate()
            }, i * 100L)
        }
        // Ato 2 Â· explosÃ£o (500-1600ms): giro 720Â° + escala atÃ© 1.6x
        val passos = 16
        for (i in 0..passos) {
            mainHandler.postDelayed({
                val t = i / passos.toFloat()
                val angulo = t * 720f
                val pico = if (t < 0.5f) t * 2f else (1f - t) * 2f
                val mult = 1f + 0.6f * pico
                activeNode.rotation = Rotation(if (pico > 0.5f) 25f else 0f, angulo, 0f)
                activeNode.scale = Scale(base.x * mult, base.y * mult, base.z * mult)
                avatarView.invalidate()
            }, 500L + i * 70L)
        }
        // Ato 3 Â· coroaÃ§Ã£o (1600-2600ms): coroa + chuva dourada + volta ao normal
        mainHandler.postDelayed({
            spawnEmojiReaction("ðŸ‘‘")
            listOf("ðŸ‘‘", "âœ¨", "ðŸŒŸ", "ðŸ’›", "ðŸ‘‘", "ðŸ’«", "âœ¨", "â­").forEachIndexed { i, e ->
                mainHandler.postDelayed({ spawnEmojiReaction(e) }, i * 130L)
            }
            activeNode.rotation = Rotation(0f, 0f, 0f)
            activeNode.scale = Scale(base.x * 1.1f, base.y * 1.1f, base.z * 1.1f)
            avatarView.invalidate()
        }, 1700L)
        mainHandler.postDelayed({
            activeNode.scale = base
            avatarView.invalidate()
        }, 3200L)
    }
}
