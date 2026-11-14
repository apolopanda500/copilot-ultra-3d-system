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

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.view.View
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Mascote desenhado em Canvas (mesma arte do Copilot antigo: robo com visor,
 * aura e anel de energia). Nao usa SurfaceView/Filament, portanto:
 *  - nao existe o "quadrado preto" atras do personagem;
 *  - o toque e o arrasto funcionam normalmente;
 *  - a janela pode passear por toda a tela.
 */
class MascotAvatarView(context: Context) : View(context) {

    val pose = MascotPose()

    var tipo: TiposMascote = TiposMascote.ROBO
    var genero: GeneroMascote = GeneroMascote.MASCULINO
    var paleta: MascoteArte.Paleta = MascoteArte.PALETAS[0]
    var olhosFechados: Boolean = false
    var humor: String = "neutro"

    /** Fator que normaliza a escala pedida pelos controladores (0.85 / 1.0 / 1.18...). */
    var baseScale: Float = 1f

    private var phase = 0f
    private var animator: ValueAnimator? = null

    private val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }

    init {
        setBackgroundColor(Color.TRANSPARENT)
        // NAO pode ser clicavel: se consumir o DOWN, o OnTouchListener do container
        // (arrasto/toques) nunca recebe o evento e o mascote fica preso no lugar.
        isClickable = false
        isFocusable = false
        isLongClickable = false
        // Aplica a aparencia salva (tipo, paleta, genero e tamanho)
        aplicarAparenciaSalva()
        startLifeLoop()
    }

    /** Le tipo/paleta/genero do armazenamento e redesenha. */
    fun aplicarAparenciaSalva() {
        CopilotSettings.init(context)
        val nivel = MascotGamerProgression.getStats(context).level.coerceIn(1, 10)
        // Modo automatico (tipoIndex < 0): a aparencia evolui com o nivel 01->10.
        if (CopilotSettings.tipoIndex < 0) {
            val tipos = TiposMascote.values()
            val idx = ((nivel - 1) * (tipos.size - 1) / 9).coerceIn(0, tipos.size - 1)
            tipo = tipos[idx]
        } else {
            val tipos = TiposMascote.values()
            tipo = tipos.getOrElse(CopilotSettings.tipoIndex) { TiposMascote.ROBO }
        }
        genero = if (CopilotSettings.genero == "feminino") GeneroMascote.FEMININO else GeneroMascote.MASCULINO
        val ultra = CopilotCoreState.currentMode == CopilotMode.ULTRA_SECRET
        paleta = when {
            CopilotSettings.paletaIndex >= 0 ->
                MascoteArte.PALETAS.getOrElse(CopilotSettings.paletaIndex) { MascoteArte.PALETAS[0] }
            ultra -> PALETA_ULTRA
            else -> {
                val paletas = MascoteArte.PALETAS
                val idx = ((nivel - 1) * (paletas.size - 1) / 9).coerceIn(0, paletas.size - 1)
                paletas.getOrElse(idx) { MascoteArte.PALETAS[0] }
            }
        }
        invalidate()
    }

    private fun startLifeLoop() {
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, (2 * Math.PI).toFloat()).apply {
            duration = 3200L
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener {
                phase = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        animator = null
        super.onDetachedFromWindow()
    }

    fun setSkin(skin: RpgMascotSkin) {
        tipo = when (skin.gender) {
            MascotGender.FEMININE -> TiposMascote.GATA
            else -> TiposMascote.ROBO
        }
        genero = when (skin.gender) {
            MascotGender.FEMININE -> GeneroMascote.FEMININO
            else -> GeneroMascote.MASCULINO
        }
        paleta = if (skin.isUltraTier) PALETA_ULTRA else PALETA_NORMAL
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return

        val breath = 1f + sin(phase) * 0.025f
        val factor = if (baseScale > 0f) pose.scale.x / baseScale else 1f
        val tilt = pose.rotation.y
        val tiltZ = pose.rotation.z

        val cx = width / 2f
        val cy = height * 0.54f
        // Tamanho escolhido pelo usuario (Pequeno / Padrao / Grande).
        val sizeFactor = CopilotSettings.mascotSize.fator
        val r = min(width, height) * 0.30f * factor * sizeFactor

        // Aura de energia atras do corpo.
        // O raio NUNCA pode passar das bordas da view: se passar, o gradiente e
        // cortado e aparece uma borda quadrada em volta do mascote.
        val maxAura = min(min(cx, width - cx), min(cy, height - cy)) * 0.98f
        val auraRadius = min(r * 1.7f, maxAura)
        auraPaint.shader = RadialGradient(
            cx, cy + r * 0.2f, auraRadius,
            intArrayOf(withAlpha(paleta.olho, 90), withAlpha(paleta.olho, 26), Color.TRANSPARENT),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy + r * 0.2f, auraRadius, auraPaint)
        auraPaint.shader = null

        canvas.save()
        canvas.rotate(tilt * 0.35f + tiltZ, cx, cy)
        canvas.scale(1f, breath, cx, cy + r)

        // Personagem
        MascoteArte.desenhar(
            canvas, cx, cy, r,
            tipo, genero, olhosFechados, humor, paleta,
            if (olhosFechados) 1f else 1.06f
        )

        // Anel de energia na base
        val ultra = CopilotCoreState.currentMode == CopilotMode.ULTRA_SECRET
        ringPaint.color = withAlpha(paleta.olho, 200)
        ringPaint.strokeWidth = r * (if (ultra) 0.085f else 0.055f)
        val ringW = r * 1.35f
        val ringH = r * 0.34f
        val ringY = cy + r * 1.02f
        canvas.drawOval(RectF(cx - ringW, ringY - ringH, cx + ringW, ringY + ringH), ringPaint)

        ringPaint.color = withAlpha(paleta.olho, 60)
        ringPaint.strokeWidth = r * 0.16f
        canvas.drawOval(RectF(cx - ringW * 1.15f, ringY - ringH * 1.25f,
            cx + ringW * 1.15f, ringY + ringH * 1.25f), ringPaint)

        // Reflexo do anel (gira com o tempo)
        val dotX = cx + cos(phase) * ringW
        val dotY = ringY + sin(phase) * ringH * 0.9f
        auraPaint.color = withAlpha(paleta.olho, 230)
        canvas.drawCircle(dotX, dotY, r * 0.055f, auraPaint)

        canvas.restore()
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        (color and 0x00FFFFFF) or ((alpha.coerceIn(0, 255)) shl 24)

    companion object {
        private val PALETA_NORMAL = MascoteArte.PALETAS[0]
        private val PALETA_ULTRA = MascoteArte.PALETAS[2]
    }
}
