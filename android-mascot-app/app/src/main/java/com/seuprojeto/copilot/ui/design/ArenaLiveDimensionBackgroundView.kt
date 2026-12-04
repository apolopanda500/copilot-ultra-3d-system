package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.cos
import kotlin.math.sin

enum class TemaFundoArena(val id: String, val nomeExato: String) {
    NEBULOSA_PS5("BG_PS5_3D", "Nebulosa PS5"),
    GRADE_CYBER_4D("BG_GRID_4D", "Grade Cyber 4D"),
    PORTAL_ASTRAL_5D("BG_PORTAL_5D", "Portal Astral 5D"),
    SINGULARIDADE_6D("BG_HYPER_6D", "Singularidade 6D")
}

/**
 * Fundo Interativo Vivo (60 FPS Zero-GC) para a aba Arena.
 * Reage ao toque do usuário e renderiza cenários procedurais PS5 / 4D / 5D / 6D.
 */
class ArenaLiveDimensionBackgroundView(context: Context) : View(context) {

    private var fase = 0f
    private var toqueX = -1f
    private var toqueY = -1f
    private var intensidadeToque = 0f

    private val paintFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val paintStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    // Pool fixo de 60 estrelas/partículas (Zero alocação de memória por frame)
    private val starX = FloatArray(60) { ((it * 73) % 100) / 100f }
    private val starY = FloatArray(60) { ((it * 41) % 100) / 100f }
    private val starSpeed = FloatArray(60) { 0.0012f + ((it * 19) % 15) * 0.0002f }

    private var _temaAtual: TemaFundoArena = obterTemaSalvo(context)
    var temaAtual: TemaFundoArena
        get() = _temaAtual
        set(value) {
            if (_temaAtual == value) return
            _temaAtual = value
            salvarTema(context, value)
            notificarTema(value, this)
            invalidate()
        }

    init {
        registrarInstancia(this)
        com.seuprojeto.copilot.ui.design.DisplayRefreshRateAndVsyncEngine.otimizarViewParaGpu(this)
        com.seuprojeto.copilot.ui.design.DisplayRefreshRateAndVsyncEngine.vincularLoopVsync(this) { dt ->
            // Avanço de fase e decaimento do toque movidos para o loop VSYNC
            // (60–144 Hz reais), com deltaTime — sem depender de FPS fixo.
            fase = (fase + dt * 58.3f) % 3600f
            if (intensidadeToque > 0.02f) {
                intensidadeToque = (intensidadeToque * (1f - 3.5f * dt)).coerceAtLeast(0f)
            } else if (intensidadeToque != 0f) {
                intensidadeToque = 0f
            }
        }
    }

    override fun onDetachedFromWindow() {
        removerInstancia(this)
        super.onDetachedFromWindow()
    }

    fun aplicarTemaExterno(tema: TemaFundoArena) {
        if (_temaAtual == tema) return
        _temaAtual = tema
        invalidate()
    }

    fun registrarPulsoToque(x: Float, y: Float) {
        toqueX = x
        toqueY = y
        intensidadeToque = 1.0f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val isLightBg = runCatching { AppGlobalThemeEngine.obterTemaAtual(context).isLight }.getOrDefault(false)

        val cx = w * 0.5f
        val cy = h * 0.35f

        when (temaAtual) {
            TemaFundoArena.NEBULOSA_PS5 -> desenharNebulosaPs5(canvas, w, h, cx, cy)
            TemaFundoArena.GRADE_CYBER_4D -> desenharGradeCyber4D(canvas, w, h, cx)
            TemaFundoArena.PORTAL_ASTRAL_5D -> desenharPortalAstral5D(canvas, w, h, cx, cy)
            TemaFundoArena.SINGULARIDADE_6D -> desenharSingularidade6D(canvas, w, h, cx, cy)
        }

        if (intensidadeToque > 0.02f && toqueX >= 0f && toqueY >= 0f) {
            val raioOnda = (1f - intensidadeToque) * (w * 0.45f) + 24f
            paintStroke.strokeWidth = 2.5f * intensidadeToque
            paintStroke.color = Color.argb((intensidadeToque * 150).toInt(), 0, 229, 255)
            canvas.drawCircle(toqueX, toqueY, raioOnda, paintStroke)
        }
        // Fase e decaimento são avançados pelo loop VSYNC (ver init).
    }

    private fun desenharNebulosaPs5(canvas: Canvas, w: Float, h: Float, cx: Float, cy: Float) {
        val isLightBg = runCatching { AppGlobalThemeEngine.obterTemaAtual(context).isLight }.getOrDefault(false)
        paintFill.shader = LinearGradient(0f, 0f, w, h,
            if (isLightBg) intArrayOf(Color.parseColor("#F8FAFC"), Color.parseColor("#E0F2FE"), Color.parseColor("#DBEAFE"))
            else intArrayOf(Color.parseColor("#050914"), Color.parseColor("#0B1936"), Color.parseColor("#060B16")),
            null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paintFill)
        paintFill.shader = null
        val shift = sin(Math.toRadians(fase * 0.5)).toFloat() * (w * 0.12f)
        paintFill.shader = RadialGradient(cx + shift, cy, w * 0.65f,
            intArrayOf(if (isLightBg) Color.argb(55, 2, 132, 199) else Color.argb(65, 0, 229, 255), Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx + shift, cy, w * 0.65f, paintFill)
        paintFill.shader = null
        desenharParticulasFlutuantes(canvas, w, h, if (isLightBg) Color.parseColor("#0284C7") else Color.parseColor("#38BDF8"))
    }

    private fun desenharGradeCyber4D(canvas: Canvas, w: Float, h: Float, cx: Float) {
        val isLightBg = runCatching { AppGlobalThemeEngine.obterTemaAtual(context).isLight }.getOrDefault(false)
        canvas.drawColor(if (isLightBg) Color.parseColor("#EEF4FB") else Color.parseColor("#040812"))
        val horizonteY = h * 0.28f
        paintFill.shader = LinearGradient(0f, horizonteY - 80f, 0f, horizonteY + 140f,
            intArrayOf(Color.TRANSPARENT, if (isLightBg) Color.argb(55, 2, 132, 199) else Color.argb(75, 0, 229, 255), Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, horizonteY - 80f, w, horizonteY + 140f, paintFill)
        paintFill.shader = null
        paintStroke.strokeWidth = 1.4f
        paintStroke.color = if (isLightBg) Color.argb(70, 2, 132, 199) else Color.argb(70, 0, 229, 255)
        for (i in -6..6) {
            val topX = cx + i * (w * 0.045f)
            val botX = cx + i * (w * 0.18f)
            canvas.drawLine(topX, horizonteY, botX, h, paintStroke)
        }
        val offsetProg = (fase % 40f) / 40f
        for (row in 0..12) {
            val t = ((row + offsetProg) / 12f)
            val y = horizonteY + (t * t) * (h - horizonteY)
            paintStroke.color = if (runCatching { AppGlobalThemeEngine.obterTemaAtual(context).isLight }.getOrDefault(false)) Color.argb((t * 90).toInt().coerceIn(15, 90), 2, 132, 199) else Color.argb((t * 110).toInt().coerceIn(15, 110), 56, 189, 248)
            canvas.drawLine(0f, y, w, y, paintStroke)
        }
    }

    private fun desenharPortalAstral5D(canvas: Canvas, w: Float, h: Float, cx: Float, cy: Float) {
        val isLightBg = runCatching { AppGlobalThemeEngine.obterTemaAtual(context).isLight }.getOrDefault(false)
        paintFill.shader = RadialGradient(cx, cy, h * 0.75f,
            if (isLightBg) intArrayOf(Color.parseColor("#EDE9FE"), Color.parseColor("#F8FAFC"))
            else intArrayOf(Color.parseColor("#1B1038"), Color.parseColor("#050812")), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paintFill)
        paintFill.shader = null
        for (ring in 1..5) {
            val rx = w * (0.14f + ring * 0.09f)
            val ry = rx * 0.65f
            paintStroke.strokeWidth = 1.8f
            paintStroke.color = if (isLightBg) (if (ring % 2 == 0) Color.argb(80, 124, 58, 237) else Color.argb(80, 2, 132, 199)) else (if (ring % 2 == 0) Color.argb(85, 168, 85, 247) else Color.argb(80, 0, 229, 255))
            canvas.save()
            canvas.rotate(fase * (if (ring % 2 == 0) 0.4f else -0.35f) + ring * 30f, cx, cy)
            canvas.drawOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), paintStroke)
            canvas.restore()
        }
        desenharParticulasFlutuantes(canvas, w, h, if (isLightBg) Color.parseColor("#7C3AED") else Color.parseColor("#C084FC"))
    }

    private fun desenharSingularidade6D(canvas: Canvas, w: Float, h: Float, cx: Float, cy: Float) {
        val isLightBg = runCatching { AppGlobalThemeEngine.obterTemaAtual(context).isLight }.getOrDefault(false)
        paintFill.shader = RadialGradient(cx, cy, h * 0.8f,
            if (isLightBg) intArrayOf(Color.parseColor("#E0F2FE"), Color.parseColor("#F8FAFC"), Color.parseColor("#EEF2FF"))
            else intArrayOf(Color.parseColor("#261136"), Color.parseColor("#0A1024"), Color.parseColor("#04060D")), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paintFill)
        paintFill.shader = null
        val eixos = 6
        val raioMax = w * 0.48f
        for (layer in 1..3) {
            val r = raioMax * (layer / 3f)
            val rotBase = Math.toRadians((fase * (if (layer % 2 == 0) 0.5f else -0.4f) + layer * 20f).toDouble())
            paintStroke.strokeWidth = 1.6f
            paintStroke.color = when (layer) {
                1 -> Color.argb(110, 250, 204, 21)
                2 -> Color.argb(95, 236, 72, 153)
                else -> Color.argb(85, 0, 229, 255)
            }
            var prevX = 0f; var prevY = 0f
            for (k in 0..eixos) {
                val ang = rotBase + k * (2.0 * Math.PI / eixos)
                val px = cx + (r * cos(ang)).toFloat()
                val py = cy + (r * 0.85f * sin(ang)).toFloat()
                if (k > 0) {
                    canvas.drawLine(prevX, prevY, px, py, paintStroke)
                    canvas.drawLine(cx, cy, px, py, paintStroke)
                }
                prevX = px; prevY = py
            }
        }
        desenharParticulasFlutuantes(canvas, w, h, Color.parseColor("#FACC15"))
    }

    private fun desenharParticulasFlutuantes(canvas: Canvas, w: Float, h: Float, corBase: Int) {
        for (i in 0 until 60) {
            starY[i] -= starSpeed[i]
            if (starY[i] < 0f) starY[i] = 1f
            val px = starX[i] * w
            val py = starY[i] * h
            val alpha = (70 + ((i * 23) % 140))
            paintFill.color = Color.argb(alpha, Color.red(corBase), Color.green(corBase), Color.blue(corBase))
            canvas.drawCircle(px, py, if (i % 4 == 0) 2.2f else 1.3f, paintFill)
        }
    }

    companion object {
        private const val PREFS = "copilot_prefs"
        private const val KEY_BG = "arena_fundo_vivo_id"
        private val instancias = java.util.Collections.synchronizedList(mutableListOf<java.lang.ref.WeakReference<ArenaLiveDimensionBackgroundView>>())

        private fun registrarInstancia(v: ArenaLiveDimensionBackgroundView) { instancias.add(java.lang.ref.WeakReference(v)) }
        private fun removerInstancia(v: ArenaLiveDimensionBackgroundView) { instancias.removeAll { it.get() == null || it.get() === v } }
        private fun notificarTema(tema: TemaFundoArena, origem: ArenaLiveDimensionBackgroundView) {
            val snapshot = synchronized(instancias) { instancias.mapNotNull { it.get() } }
            snapshot.forEach { v -> if (v !== origem) v.post { v.aplicarTemaExterno(tema) } }
            synchronized(instancias) { instancias.removeAll { it.get() == null } }
        }

        fun obterTemaSalvo(context: Context): TemaFundoArena {
            val id = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_BG, TemaFundoArena.NEBULOSA_PS5.id)
            return TemaFundoArena.values().firstOrNull { it.id == id } ?: TemaFundoArena.NEBULOSA_PS5
        }

        fun salvarTema(context: Context, tema: TemaFundoArena) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_BG, tema.id).apply()
        }

        fun criarSeletorFundoVivoArena(
            context: Context,
            bgView: ArenaLiveDimensionBackgroundView
        ): LinearLayout {
            val card = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(12, 10, 12, 10)
                background = GradientDrawable().apply {
                    cornerRadius = 12f
                    setColor(Color.argb(215, 10, 16, 29))
                    setStroke(1, Color.parseColor("#254E7A"))
                }
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 0, 0, 8)
                }
            }
            card.addView(TextView(context).apply {
                text = "AMBIENTE INTERATIVO DA ARENA (3D · 4D · 5D · 6D)"
                textSize = 10.5f
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setTextColor(Color.parseColor("#38BDF8"))
                setPadding(0, 0, 0, 6)
            })
            val rowBtns = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
            val btns = mutableListOf<Pair<TemaFundoArena, TextView>>()
            fun pintar() {
                btns.forEach { (tema, tv) ->
                    val sel = tema == bgView.temaAtual
                    tv.setTextColor(if (sel) Color.parseColor("#04101C") else Color.parseColor("#E2E8F0"))
                    tv.background = GradientDrawable().apply {
                        cornerRadius = 7f
                        setColor(if (sel) Color.parseColor("#00E5FF") else Color.parseColor("#131C2E"))
                        setStroke(1, if (sel) Color.parseColor("#00E5FF") else Color.parseColor("#253859"))
                    }
                }
            }
            for (tema in TemaFundoArena.values()) {
                val tv = TextView(context).apply {
                    text = tema.nomeExato
                    textSize = 9f
                    maxLines = 1
                    gravity = Gravity.CENTER
                    typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                    setPadding(4, 7, 4, 7)
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(2, 0, 2, 0) }
                    setOnClickListener { if (bgView.temaAtual == tema) return@setOnClickListener; bgView.temaAtual = tema; pintar() }
                }
                btns.add(tema to tv); rowBtns.addView(tv)
            }
            pintar(); card.addView(rowBtns)
            return card
        }
    }
}
