package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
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
 * Fundo Interativo Vivo (60-144 FPS Zero-GC) sincronizado com os 4 Temas Globais do App.
 */
class ArenaLiveDimensionBackgroundView(context: Context) : View(context) {

    private val paintFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val paintStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val starX = FloatArray(60) { ((it * 73) % 100) / 100f }
    private val starY = FloatArray(60) { ((it * 41) % 100) / 100f }
    private val starSpeed = FloatArray(60) { 0.0008f + ((it % 7) * 0.00025f) }

    private var fase = 0f
    private var toqueX = -1f
    private var toqueY = -1f
    private var intensidadeToque = 0f

    private var _temaAtual: TemaFundoArena = obterTemaSalvo(context)
    var temaAtual: TemaFundoArena
        get() = _temaAtual
        set(value) {
            if (_temaAtual == value) return
            _temaAtual = value
            salvarTema(context, value)
            postInvalidateOnAnimation()
            notificarTema(value, this)
        }

    private fun aplicarTemaExterno(novo: TemaFundoArena) {
        if (_temaAtual == novo) return
        _temaAtual = novo
        postInvalidateOnAnimation()
    }

    init {
        registrarInstancia(this)
        DisplayRefreshRateAndVsyncEngine.otimizarViewParaGpu(this)
        DisplayRefreshRateAndVsyncEngine.vincularLoopVsync(this) { dt ->
            val fatorEco = com.seuprojeto.copilot.automation.engine.AutonomousSelfHealingAndEcoGovernor.fatorFpsEco
            fase = (fase + 48f * dt * fatorEco) % 3600f
            if (intensidadeToque > 0.01f) {
                intensidadeToque = (intensidadeToque - 1.8f * dt).coerceAtLeast(0f)
            }
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        registrarInstancia(this)
    }

    override fun onDetachedFromWindow() {
        removerInstancia(this)
        super.onDetachedFromWindow()
    }

    fun registrarPulsoToque(x: Float, y: Float) {
        toqueX = x
        toqueY = y
        intensidadeToque = 1.0f
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> registrarPulsoToque(event.x, event.y)
        }
        return super.onTouchEvent(event)
    }

    private data class Paleta(
        val isLight: Boolean,
        val bg1: Int, val bg2: Int, val bg3: Int,
        val prim: Int, val sec: Int
    )

    private fun paleta(): Paleta {
        val t = runCatching { AppGlobalThemeEngine.obterTemaAtual(context) }.getOrDefault(TemaGlobalApp.PADRAO_CYBER)
        return when (t) {
            TemaGlobalApp.CLARO_LIGHT -> Paleta(true,
                Color.parseColor("#F8FAFC"), Color.parseColor("#E0F2FE"), Color.parseColor("#F1F5F9"),
                Color.parseColor("#0284C7"), Color.parseColor("#0D9488"))
            TemaGlobalApp.ULTRA_DARK -> Paleta(false,
                Color.parseColor("#000000"), Color.parseColor("#0C0518"), Color.parseColor("#000000"),
                Color.parseColor("#A855F7"), Color.parseColor("#EC4899"))
            TemaGlobalApp.ROBOTICO_TACTICAL -> Paleta(false,
                Color.parseColor("#060A05"), Color.parseColor("#0F1C0C"), Color.parseColor("#070B06"),
                Color.parseColor("#00E676"), Color.parseColor("#FACC15"))
            TemaGlobalApp.PADRAO_CYBER -> Paleta(false,
                Color.parseColor("#050914"), Color.parseColor("#0B1936"), Color.parseColor("#060B16"),
                Color.parseColor("#00E5FF"), Color.parseColor("#38BDF8"))
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val p = paleta()
        val cx = w * 0.5f
        val cy = h * 0.35f

        when (temaAtual) {
            TemaFundoArena.NEBULOSA_PS5 -> desenharNebulosaPs5(canvas, w, h, cx, cy, p)
            TemaFundoArena.GRADE_CYBER_4D -> desenharGradeCyber4D(canvas, w, h, cx, p)
            TemaFundoArena.PORTAL_ASTRAL_5D -> desenharPortalAstral5D(canvas, w, h, cx, cy, p)
            TemaFundoArena.SINGULARIDADE_6D -> desenharSingularidade6D(canvas, w, h, cx, cy, p)
        }

        if (intensidadeToque > 0.02f && toqueX >= 0f && toqueY >= 0f) {
            val raioOnda = (1f - intensidadeToque) * (w * 0.45f) + 24f
            paintStroke.strokeWidth = 2.5f * intensidadeToque
            paintStroke.color = Color.argb((intensidadeToque * (if (p.isLight) 110 else 150)).toInt(), Color.red(p.prim), Color.green(p.prim), Color.blue(p.prim))
            canvas.drawCircle(toqueX, toqueY, raioOnda, paintStroke)
        }
    }

    private fun desenharNebulosaPs5(canvas: Canvas, w: Float, h: Float, cx: Float, cy: Float, p: Paleta) {
        paintFill.shader = LinearGradient(0f, 0f, w, h, intArrayOf(p.bg1, p.bg2, p.bg3), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paintFill)
        paintFill.shader = null
        val shift = sin(Math.toRadians(fase * 0.5)).toFloat() * (w * 0.12f)
        val a = if (p.isLight) 45 else 65
        paintFill.shader = RadialGradient(cx + shift, cy, w * 0.65f,
            intArrayOf(Color.argb(a, Color.red(p.prim), Color.green(p.prim), Color.blue(p.prim)), Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx + shift, cy, w * 0.65f, paintFill)
        paintFill.shader = null
        desenharParticulasFlutuantes(canvas, w, h, p)
    }

    private fun desenharGradeCyber4D(canvas: Canvas, w: Float, h: Float, cx: Float, p: Paleta) {
        canvas.drawColor(p.bg1)
        val horizonteY = h * 0.28f
        paintFill.shader = LinearGradient(0f, horizonteY - 80f, 0f, horizonteY + 140f,
            intArrayOf(Color.TRANSPARENT, Color.argb(if (p.isLight) 45 else 75, Color.red(p.prim), Color.green(p.prim), Color.blue(p.prim)), Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, horizonteY - 80f, w, horizonteY + 140f, paintFill)
        paintFill.shader = null
        paintStroke.strokeWidth = 1.4f
        paintStroke.color = Color.argb(if (p.isLight) 55 else 70, Color.red(p.prim), Color.green(p.prim), Color.blue(p.prim))
        for (i in -6..6) {
            val topX = cx + i * (w * 0.045f)
            val botX = cx + i * (w * 0.18f)
            canvas.drawLine(topX, horizonteY, botX, h, paintStroke)
        }
        val offsetProg = (fase % 40f) / 40f
        for (row in 0..12) {
            val t = ((row + offsetProg) / 12f)
            val y = horizonteY + (t * t) * (h - horizonteY)
            paintStroke.color = Color.argb((t * (if (p.isLight) 75 else 110)).toInt().coerceIn(15, 110), Color.red(p.sec), Color.green(p.sec), Color.blue(p.sec))
            canvas.drawLine(0f, y, w, y, paintStroke)
        }
    }

    private fun desenharPortalAstral5D(canvas: Canvas, w: Float, h: Float, cx: Float, cy: Float, p: Paleta) {
        paintFill.shader = RadialGradient(cx, cy, h * 0.75f, intArrayOf(p.bg2, p.bg1), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paintFill)
        paintFill.shader = null
        for (ring in 1..5) {
            val rx = w * (0.14f + ring * 0.09f)
            val ry = rx * 0.65f
            paintStroke.strokeWidth = 1.8f
            val c = if (ring % 2 == 0) p.sec else p.prim
            paintStroke.color = Color.argb(if (p.isLight) 70 else 85, Color.red(c), Color.green(c), Color.blue(c))
            canvas.save()
            canvas.rotate(fase * (if (ring % 2 == 0) 0.4f else -0.35f) + ring * 30f, cx, cy)
            canvas.drawOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), paintStroke)
            canvas.restore()
        }
        desenharParticulasFlutuantes(canvas, w, h, p)
    }

    private fun desenharSingularidade6D(canvas: Canvas, w: Float, h: Float, cx: Float, cy: Float, p: Paleta) {
        paintFill.shader = RadialGradient(cx, cy, h * 0.8f, intArrayOf(p.bg2, p.bg3, p.bg1), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paintFill)
        paintFill.shader = null
        val eixos = 6
        val raioMax = w * 0.48f
        for (layer in 1..3) {
            val r = raioMax * (layer / 3f)
            val rotBase = Math.toRadians((fase * (if (layer % 2 == 0) 0.5f else -0.4f) + layer * 20f).toDouble())
            paintStroke.strokeWidth = 1.6f
            val c = when (layer) { 1 -> p.sec; 2 -> p.prim; else -> p.sec }
            paintStroke.color = Color.argb(if (p.isLight) 70 else 100, Color.red(c), Color.green(c), Color.blue(c))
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
        desenharParticulasFlutuantes(canvas, w, h, p)
    }

    private fun desenharParticulasFlutuantes(canvas: Canvas, w: Float, h: Float, p: Paleta) {
        val maxA = if (p.isLight) 110 else 190
        for (i in 0 until 60) {
            starY[i] -= starSpeed[i]
            if (starY[i] < 0f) starY[i] = 1f
            val px = starX[i] * w
            val py = starY[i] * h
            val c = if (i % 3 == 0) p.sec else p.prim
            val alpha = (55 + ((i * 23) % 130)).coerceAtMost(maxA)
            paintFill.color = Color.argb(alpha, Color.red(c), Color.green(c), Color.blue(c))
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
            val id = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_BG, TemaFundoArena.NEBULOSA_PS5.id)
            return TemaFundoArena.values().firstOrNull { it.id == id } ?: TemaFundoArena.NEBULOSA_PS5
        }

        fun salvarTema(context: Context, tema: TemaFundoArena) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_BG, tema.id).apply()
        }

        fun criarSeletorFundoVivoArena(
            context: Context,
            bgView: ArenaLiveDimensionBackgroundView
        ): LinearLayout {
            val temaGlobal = AppGlobalThemeEngine.obterTemaAtual(context)
            val card = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(12, 10, 12, 10)
                background = GradientDrawable().apply {
                    cornerRadius = 12f
                    setColor(temaGlobal.bgCard())
                    setStroke(1, temaGlobal.borderCard())
                }
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 0, 0, 8)
                }
            }
            card.addView(TextView(context).apply {
                text = "AMBIENTE INTERATIVO DA ARENA (3D - 4D - 5D - 6D)"
                textSize = 10.5f
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setTextColor(temaGlobal.accent())
                setPadding(0, 0, 0, 6)
            })
            val rowBtns = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
            val btns = mutableListOf<Pair<TemaFundoArena, TextView>>()
            fun pintar() {
                val tAtual = AppGlobalThemeEngine.obterTemaAtual(context)
                btns.forEach { (tema, tv) ->
                    val sel = tema == bgView.temaAtual
                    tv.setTextColor(when {
                        sel && tAtual.isLight -> Color.WHITE
                        sel -> Color.parseColor("#04101C")
                        else -> tAtual.textPrimary()
                    })
                    tv.background = GradientDrawable().apply {
                        cornerRadius = 7f
                        setColor(if (sel) tAtual.accent() else tAtual.bgInput())
                        setStroke(1, if (sel) tAtual.accentAlt() else tAtual.borderCard())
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
                    setOnClickListener {
                        if (bgView.temaAtual == tema) return@setOnClickListener
                        bgView.temaAtual = tema
                        pintar()
                    }
                }
                btns.add(tema to tv)
                rowBtns.addView(tv)
            }
            pintar()
            card.addView(rowBtns)
            return card
        }
    }
}
