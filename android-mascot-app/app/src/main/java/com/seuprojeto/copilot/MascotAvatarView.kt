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
import android.os.Handler
import android.os.Looper
import android.view.View
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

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

    /** Índice da silhueta corporal (0-11) — define a geometria base do mascote. */
    var tipoSilhuetaIdx: Int = 0

    /** Modo minimizado: desenha apenas o rosto do mascote (espiao do canto). */
    var minimalMode: Boolean = false
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    /** Canto da bolha quando minimizado (0=sup-esq, 1=sup-dir, 2=inf-esq, 3=inf-dir). */
    var minimalCorner: Int = 0
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    private var phase = 0f
    private var animator: ValueAnimator? = null

    /** Estado de expressão em tempo real (olhar, boca, braço). */
    val expressao = MascotExpressao()

    // Alvo do olhar (normalizado -1..1) e relógios das reações
    private var alvoOlharX = 0f
    private var alvoOlharY = 0f
    private var acenoAteMs = 0L
    private var bocaAteMs = 0L
    private val tempoInicioNs = System.nanoTime()
    private val uiHandler = Handler(Looper.getMainLooper())

    // --- "Vida" do mascote ---
    private val blinkHandler = Handler(Looper.getMainLooper())
    private var blinkRunnable: Runnable? = null

    /** Escala elastica (squash & stretch) aplicada aos toques/arrasto. */
    private var squashX = 1f
    private var squashY = 1f
    private var squashOn = false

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
        startBlinkLoop()
    }

    /** Pisca os olhos periodicamente para parecer vivo. */
    private fun startBlinkLoop() {
        blinkRunnable?.let { blinkHandler.removeCallbacks(it) }
        val r = object : Runnable {
            override fun run() {
                olhosFechados = true
                invalidate()
                blinkHandler.postDelayed({
                    olhosFechados = false
                    invalidate()
                }, 130L)
                blinkHandler.postDelayed(this, 2400L + Random.nextLong(2000L))
            }
        }
        blinkRunnable = r
        blinkHandler.postDelayed(r, 900L)
    }

    /** Elasticidade squash & stretch: o mascote "sente" cada toque. */
    fun squashAndStretch() {
        if (squashOn) return
        squashOn = true
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 560L
            interpolator = android.view.animation.AccelerateDecelerateInterpolator()
            addUpdateListener { anim ->
                val p = anim.animatedFraction
                val amp = kotlin.math.sin(p * Math.PI).toFloat()
                squashX = 1f + amp * 0.17f
                squashY = 1f - amp * 0.15f
                invalidate()
            }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    squashOn = false
                    squashX = 1f
                    squashY = 1f
                    invalidate()
                }
            })
            start()
        }
    }

    // =====================================================================
    // EXPRESSÃO EM TEMPO REAL (olhar, aceno e lip-sync)
    // =====================================================================

    /** Olha para um ponto da tela (coordenadas absolutas em pixels). */
    fun olharPara(telaX: Float, telaY: Float) {
        if (width <= 0 || height <= 0) return
        val loc = IntArray(2)
        getLocationOnScreen(loc)
        val cx = loc[0] + width / 2f
        val cy = loc[1] + height * 0.54f
        alvoOlharX = ((telaX - cx) / (width * 1.4f)).coerceIn(-1f, 1f)
        alvoOlharY = ((telaY - cy) / (height * 1.4f)).coerceIn(-1f, 1f)
        uiHandler.removeCallbacks(voltarOlhar)
        uiHandler.postDelayed(voltarOlhar, 1800L)
        invalidate()
    }

    private val voltarOlhar = Runnable {
        alvoOlharX = 0f
        alvoOlharY = 0f
        invalidate()
    }

    /** Acena com o braço (comemoração / "vim aqui"). */
    fun acenar(duracaoMs: Long = 900L) {
        acenoAteMs = System.currentTimeMillis() + duracaoMs.coerceIn(300L, 5000L)
        invalidate()
    }

    /** Anima a boca como se estivesse falando (usado pelo TTS). */
    fun falar(duracaoMs: Long) {
        bocaAteMs = System.currentTimeMillis() + duracaoMs.coerceIn(300L, 8000L)
        invalidate()
    }

    /** Liga/desliga a boca animada (estado de fala do motor de voz). */
    fun bocaFalando(ativo: Boolean) {
        bocaAteMs = if (ativo) System.currentTimeMillis() + 500L else 0L
        invalidate()
    }

    /** Le tipo/paleta/genero do armazenamento e redesenha. */
    fun aplicarAparenciaSalva() {        CopilotSettings.init(context)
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
            duration = 4000L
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
        blinkRunnable?.let { blinkHandler.removeCallbacks(it) }
        blinkRunnable = null
        uiHandler.removeCallbacksAndMessages(null)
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
        paleta = if (skin.tier == SkinTier.ULTRA) PALETA_ULTRA else PALETA_NORMAL
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return

        // Relógio + aproximação suave das expressões (olhar, aceno, boca).
        val agoraMs = System.currentTimeMillis()
        expressao.tempo = ((System.nanoTime() - tempoInicioNs) / 1_000_000_000.0).toFloat()
        expressao.olharX += (alvoOlharX - expressao.olharX) * 0.22f
        expressao.olharY += (alvoOlharY - expressao.olharY) * 0.22f
        val acenoAlvo = if (agoraMs < acenoAteMs) 1f else 0f
        expressao.aceno += (acenoAlvo - expressao.aceno) * 0.18f
        expressao.bocaAbertura =
            if (agoraMs < bocaAteMs) 0.35f + 0.65f * abs(sin(expressao.tempo * 15f)) else 0f

        if (minimalMode) {
            drawMinimalFace(canvas)
            return
        }

        val breath = 1f + sin(phase) * 0.025f
        val factor = if (baseScale > 0f) pose.scale.x / baseScale else 1f
        val tilt = pose.rotation.y
        val tiltZ = pose.rotation.z

        val cx = width / 2f
        val cy = height * 0.54f
        // Deriva organica 4D/5D: o mascote flutua no espaco (parallax)
        val driftX = sin(phase * 0.35f) * 4f
        val driftY = cos(phase * 0.28f) * 3f
        // Tamanho escolhido pelo usuario (Pequeno / Padrao / Grande).
        val sizeFactor = CopilotSettings.mascotSize.fator
        val r = min(width, height) * 0.255f * factor * sizeFactor

        canvas.translate(driftX, driftY)

        // --- Atualizações de física para o renderer Next-Gen ---
        val pulsoAudio = if (bocaAteMs > 0L) 1.1f else 1.0f
        val tilt = pose.rotation.y
        val ultimoToqueX = 0f // poderia vir de histórico de toques

        // Inicializa o renderer Next-Gen (12 silhuetas distintas)
        NextGenSilhouetteRenderer.desenharNextGen(
            canvas = canvas,
            cx = width / 2f,
            cy = height / 2f,
            raio = r,
            tipo = tipo,
            genero = genero,
            ultraSecret = CopilotCoreState.currentMode == CopilotMode.ULTRA_SECRET,
            fase = phase,
            olharX = expressao.olharX,
            olharY = expressao.olharY,
            pulsoAudio = pulsoAudio,
            palette = paleta
        )

        // O renderer Next-Gen já desenha a silhueta, rosto, acessórios e lip-sync.
        // Os elementos a seguir são mantidos para compatidade retro ou podem ser removidos
        // em uma versão clean v2.0. Desenhamos a aura simplificada por cima.
        
        // Aura de energia atras do corpo (sobreposta ao NextGen)
        val maxAura = min(min(cx, width - cx), min(cy, height - cy)) * 0.95f
        val auraRadius = min(r * 1.5f, maxAura)
        auraPaint.shader = RadialGradient(
            cx, cy + r * 0.2f, auraRadius,
            intArrayOf(withAlpha(paleta.olho, 70), withAlpha(paleta.olho, 20), Color.TRANSPARENT),
            floatArrayOf(0f, 0.4f, 0.8f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy + r * 0.2f, auraRadius, auraPaint)
        auraPaint.shader = null

        // Desenho retro-compatível: anel de energia na base (pode ficar sobreposto)
        val ultra = CopilotCoreState.currentMode == CopilotMode.ULTRA_SECRET
        ringPaint.color = withAlpha(paleta.olho, if (ultra) 200 else 100)
        ringPaint.strokeWidth = r * (if (ultra) 0.08f else 0.05f)
        val ringW = r * 1.3f
        val ringH = r * 0.3f
        val ringY = cy + r * 1.0f
        canvas.drawOval(RectF(cx - ringW, ringY - ringH, cx + ringW, ringY + ringH), ringPaint)

        ringPaint.color = withAlpha(paleta.olho, 50)
        ringPaint.strokeWidth = r * 0.14f
        canvas.drawOval(RectF(cx - ringW * 1.2f, ringY - ringH * 1.3f, cx + ringW * 1.2f, ringY + ringH * 1.3f), ringPaint)

        // Reflexo do anel (gira com o tempo)
        val dotX = cx + cos(phase) * ringW
        val dotY = ringY + sin(phase) * ringH * 0.9f
        auraPaint.color = withAlpha(paleta.olho, 230)
        canvas.drawCircle(dotX, dotY, r * 0.055f, auraPaint)

        // Orbita de particulas 5D (energia viva ao redor do mascote) - mantido como efeito extra
        for (i in 0 until 3) {
            val a = phase * 0.9f + i * (Math.PI.toFloat() * 2f / 3f)
            val px = cx + cos(a) * r * 1.8f
            val py = cy + sin(a * 1.3f) * r * 1.3f + r * 0.3f
            val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    px, py, r * 0.07f,
                    intArrayOf(Color.WHITE, withAlpha(paleta.olho, 200), Color.TRANSPARENT),
                    floatArrayOf(0f, 0.4f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(px, py, r * 0.07f, glow)
            glow.shader = null
        }

        // Brilho especular 4D: reflexo deslizante no rosto
        val specAlpha = (90 + sin(phase * 0.7f + 1.2f) * 45).toInt().coerceIn(40, 135)
        val spec = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx - r * 0.28f, cy - r * 0.42f, r * 0.55f,
                intArrayOf(Color.argb(specAlpha, 255, 255, 255), Color.TRANSPARENT),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy - r * 0.42f, r * 0.55f, spec)
        spec.shader = null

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

        // Orbita de particulas 5D (energia viva ao redor do mascote)
        for (i in 0 until 3) {
            val a = phase * 0.9f + i * (Math.PI.toFloat() * 2f / 3f)
            val px = cx + cos(a) * r * 1.85f
            val py = cy + sin(a * 1.3f) * r * 1.4f + r * 0.35f
            val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    px, py, r * 0.075f,
                    intArrayOf(Color.WHITE, withAlpha(paleta.olho, 220), Color.TRANSPARENT),
                    floatArrayOf(0f, 0.45f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(px, py, r * 0.075f, glow)
            glow.shader = null
        }

        canvas.restore()
    }

    /**
     * Desenha METADE do rosto colada no canto (espiar de fora):
     * - Cantos SUPERIORES: mostra só a parte de CIMA do rosto.
     * - Cantos INFERIORES: mostra só a parte de BAIXO do rosto.
     * O resto do corpo fica fora da janela.
     */
    private fun drawMinimalFace(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val hr = min(w, h) * 0.60f
        val r = hr / 0.62f
        val fx = if (minimalCorner == 1 || minimalCorner == 3) w - hr * 0.38f else hr * 0.38f
        val headY = h * 0.5f
        val cy = headY + r * 0.42f // cabecaY = cy - r*0.42f

        canvas.save()
        if (minimalCorner == 0 || minimalCorner == 1) {
            // Cantos superiores: esconde a parte de baixo (ombros/corpo)
            canvas.clipRect(0f, 0f, w, h * 0.58f)
        } else {
            // Cantos inferiores: esconde a parte de cima
            canvas.clipRect(0f, h * 0.42f, w, h)
        }

        // Halo escuro suave atras do rosto (contrasta em qualquer app)
        val halo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                fx, headY, hr * 1.15f,
                intArrayOf(Color.parseColor("#DD141B2E"), Color.TRANSPARENT),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(fx, headY, hr * 1.15f, halo)
        halo.shader = null

        MascoteArte.desenhar(
            canvas, fx, cy, r,
            tipo, genero, olhosFechados, humor, paleta,
            1f + sin(phase) * 0.02f,
            phase,
            pose.rotation.y,
            expressao
        )
        canvas.restore()
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        (color and 0x00FFFFFF) or ((alpha.coerceIn(0, 255)) shl 24)

    companion object {
        private val PALETA_NORMAL = MascoteArte.PALETAS[0]
        private val PALETA_ULTRA = MascoteArte.PALETAS[2]
    }
}
