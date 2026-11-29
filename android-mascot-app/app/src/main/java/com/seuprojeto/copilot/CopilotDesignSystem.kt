/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Design System Unificado 2026/2027)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */
package com.seuprojeto.copilot

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.seuprojeto.copilot.ui.design.CopilotProPolishSystem

object CopilotDesignSystem {

    // --- Paleta Unificada 2026 (contraste e legibilidade aprimorados) ---
    val COLOR_BG          = Color.parseColor("#090D16")
    val COLOR_SURFACE     = Color.parseColor("#101827")
    val COLOR_SURFACE_ALT = Color.parseColor("#0C1422")
    val COLOR_BORDER      = Color.parseColor("#243041")
    val COLOR_BORDER_SOFT = Color.parseColor("#1A2636")
    val COLOR_PRIMARY     = Color.parseColor("#38BDF8")
    val COLOR_ULTRA       = Color.parseColor("#F59E0B")
    val COLOR_SUCCESS     = Color.parseColor("#22C55E")
    val COLOR_ALERT       = Color.parseColor("#EF4444")
    val COLOR_TEXT        = Color.parseColor("#F8FAFC")
    val COLOR_TEXT_MUTED  = Color.parseColor("#9FB0C7")

    // --- Densidade (dp real) ---
    fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density).toInt()

    private fun roundedBg(color: Int, radiusDp: Int, strokeColor: Int? = null, strokeDp: Int = 1): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radiusDp.toFloat()
            if (strokeColor != null) setStroke(strokeDp, strokeColor)
        }

    private fun compactarTexto(bruto: String): String = bruto
        .replace("ATIVAR ", "")
        .replace("DESATIVAR ", "")
        .replace("CONFIGURAR ", "")
        .replace("AUTOMÁTICO", "AUTO")
        .replace("AUTOMATICO", "AUTO")
        .replace("INICIAR ", "")
        .trim()

    // --- Card padronizado (escala compacta) ---
    fun createCard(context: Context): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(context, 12), dp(context, 9), dp(context, 12), dp(context, 9))
        val radius = dp(context, 12).toFloat()
        val base = android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(android.graphics.Color.parseColor("#131E36"), android.graphics.Color.parseColor("#0A101D"))
        ).apply {
            cornerRadius = radius
            setStroke(dp(context, 2), android.graphics.Color.parseColor("#233862"))
        }
        val topLine = android.graphics.drawable.GradientDrawable().apply {
            cornerRadius = radius
            setColor(android.graphics.Color.TRANSPARENT)
            setStroke(dp(context, 1), android.graphics.Color.parseColor("#3300E5FF"))
        }
        background = android.graphics.drawable.LayerDrawable(arrayOf(base, topLine)).apply {
            setLayerInset(1, dp(context, 1), 0, dp(context, 1), dp(context, 1))
        }
        elevation = dp(context, 6).toFloat()
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(0, 0, 0, dp(context, 8))
        }
    }

    // --- Linha com colunas iguais ---
    fun createGridRow(context: Context, columns: Int): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        weightSum = columns.toFloat()
        gravity = Gravity.CENTER_VERTICAL
    }

    // --- Tabela estruturada (rótulo à esquerda, valor à direita, visual limpo) ---
    fun createStructuredTable(
        context: Context,
        rows: List<Pair<String, String>>
    ): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(COLOR_SURFACE_ALT, dp(context, 12), android.graphics.Color.parseColor("#233862"), dp(context, 2))
        setPadding(dp(context, 8), dp(context, 4), dp(context, 8), dp(context, 4))

        for ((index, pair) in rows.withIndex()) {
            val valueText = pair.second.trim()
            val numericLike = valueText.matches(Regex("^[+\\-]?[0-9.,%/:xX\\s]+.*$"))
            val isHeader = index == 0
            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                minimumHeight = dp(context, 36)
                setPadding(dp(context, 6), dp(context, 5), dp(context, 6), dp(context, 5))
                background = roundedBg(
                    when {
                        isHeader -> android.graphics.Color.parseColor("#132038")
                        index % 2 == 1 -> android.graphics.Color.parseColor("#0F182B")
                        else -> android.graphics.Color.parseColor("#0B1220")
                    },
                    dp(context, 6)
                )
            }
            row.addView(TextView(context).apply {
                text = pair.first
                textSize = 10.5f
                setTextColor(if (isHeader) android.graphics.Color.parseColor("#38BDF8") else COLOR_TEXT_MUTED)
                typeface = if (isHeader) Typeface.create(Typeface.DEFAULT, Typeface.BOLD) else Typeface.DEFAULT
                letterSpacing = 0.01f
                includeFontPadding = false
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            row.addView(TextView(context).apply {
                text = valueText
                textSize = if (isHeader) 10.5f else 11.5f
                setTextColor(if (isHeader) android.graphics.Color.parseColor("#38BDF8") else COLOR_TEXT)
                typeface = when {
                    isHeader -> Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    numericLike -> Typeface.MONOSPACE
                    else -> Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                gravity = Gravity.END
                includeFontPadding = false
                setLineSpacing(0f, 1.08f)
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.2f).apply {
                    marginStart = dp(context, 6)
                }
            })
            if (index > 0) {
                addView(View(context).apply {
                    layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 1)).apply {
                        setMargins(0, dp(context, 1), 0, dp(context, 1))
                    }
                    setBackgroundColor(android.graphics.Color.parseColor("#1E3254"))
                })
            }
            addView(row)
        }
    }

    // --- Botão primário padronizado (compatibilidade: cores antigas continuam válidas) ---
    fun createPrimaryButton(
        context: Context,
        label: String,
        bgColor: Int = COLOR_PRIMARY,
        onClick: () -> Unit
    ): Button = createButton(
        context,
        label,
        tone = toneDaCor(bgColor),
        enabled = true,
        onClick = onClick
    )

    // --- Novo sistema de botões: um único desenho para o app inteiro ---
    enum class Tone { PRIMARY, SUCCESS, WARNING, DANGER, NEUTRAL }

    /** Converte as cores legadas para o tom semântico equivalente. */
    private fun toneDaCor(cor: Int): Tone = when (cor) {
        COLOR_SUCCESS, Color.parseColor("#22C55E"), Color.parseColor("#10B981"),
        Color.parseColor("#059669"), Color.parseColor("#134E4A") -> Tone.SUCCESS
        COLOR_ULTRA, Color.parseColor("#F59E0B"), Color.parseColor("#D97706"),
        Color.parseColor("#0EA5E9") -> Tone.WARNING
        COLOR_ALERT, Color.parseColor("#DC2626") -> Tone.DANGER
        COLOR_PRIMARY, Color.parseColor("#38BDF8") -> Tone.PRIMARY
        else -> Tone.NEUTRAL
    }

    private fun corDoTom(tone: Tone): Int = when (tone) {
        Tone.PRIMARY -> 0xFF38BDF8.toInt()
        Tone.SUCCESS -> 0xFF22C55E.toInt()
        Tone.WARNING -> 0xFFF59E0B.toInt()
        Tone.DANGER  -> 0xFFEF4444.toInt()
        Tone.NEUTRAL -> 0xFF64748B.toInt()
    }

    /**
     * Botão único e bonito do sistema.
     * Preenchido = ação principal/confirmada; contornado = ação secundária.
     */
    fun createButton(
        context: Context,
        label: String,
        tone: Tone = Tone.PRIMARY,
        enabled: Boolean = true,
        compact: Boolean = false,
        onClick: () -> Unit
    ): Button = Button(context).apply {
        isAllCaps = false
        text = CopilotProPolishSystem.formatarRotuloElegante(compactarTexto(label))
        includeFontPadding = false
        isFocusable = false
        isFocusableInTouchMode = false
        maxLines = 1
        ellipsize = android.text.TextUtils.TruncateAt.END

        if (enabled) {
            CopilotProPolishSystem.estilizarBotaoCompactoPro(
                context,
                this,
                destaquePrimario = tone == Tone.PRIMARY || tone == Tone.SUCCESS,
                perigo = tone == Tone.DANGER
            )
        } else {
            textSize = 11.5f
            typeface = CopilotProPolishSystem.FONTE_UI_LIMPA
            setTextColor(0xFF5A6B80.toInt())
            gravity = Gravity.CENTER
            setPadding(dp(context, 8), dp(context, 4), dp(context, 8), dp(context, 4))
            minHeight = dp(context, 29)
            background = roundedBg(0xFF111A28.toInt(), dp(context, 9), COLOR_BORDER_SOFT, dp(context, 1))
        }

        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(0, dp(context, if (compact) 2 else 3), 0, dp(context, if (compact) 2 else 3))
        }
        isEnabled = enabled
        if (enabled) setOnClickListener { onClick() }
    }

    /** Pílula de escolha (timeframe, período, persona…): selecionada = preenchida. */
    fun createChoiceChip(
        context: Context,
        label: String,
        selected: Boolean,
        accent: Int = COLOR_PRIMARY,
        onClick: () -> Unit
    ): Button = Button(context).apply {
        isAllCaps = false
        text = compactarTexto(label)
        textSize = 10.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        gravity = Gravity.CENTER
        includeFontPadding = false
        isFocusable = false
        isFocusableInTouchMode = false
        maxLines = 1
        ellipsize = android.text.TextUtils.TruncateAt.END
        minHeight = dp(context, 30)
        minWidth = 0
        backgroundTintList = null
        stateListAnimator = null
        elevation = 0f
        setPadding(dp(context, 6), dp(context, 3), dp(context, 6), dp(context, 3))
        background = if (selected) {
            GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(
                clarear(accent, 0.12f), accent
            )).apply {
                cornerRadius = dp(context, 999).toFloat()
                setStroke(dp(context, 1), clarear(accent, 0.35f))
            }
        } else {
            roundedBg(0xFF111A28.toInt(), dp(context, 999), COLOR_BORDER, dp(context, 1))
        }
        setTextColor(if (selected) Color.WHITE else COLOR_TEXT_MUTED)
        setOnClickListener { onClick() }
    }

    // --- Utilitários de cor ---
    private fun clarear(cor: Int, fator: Float): Int {
        val r = (Color.red(cor) + (255 - Color.red(cor)) * fator).toInt().coerceIn(0, 255)
        val g = (Color.green(cor) + (255 - Color.green(cor)) * fator).toInt().coerceIn(0, 255)
        val b = (Color.blue(cor) + (255 - Color.blue(cor)) * fator).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    private fun comAlfa(cor: Int, alfa: Int): Int =
        Color.argb(alfa, Color.red(cor), Color.green(cor), Color.blue(cor))


    // --- Pílula de status ---
    fun createBadgePill(
        context: Context,
        text: String,
        isOk: Boolean
    ): TextView = TextView(context).apply {
        this.text = text
        textSize = 11f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        setTextColor(if (isOk) COLOR_SUCCESS else COLOR_ULTRA)
        gravity = Gravity.CENTER
        letterSpacing = 0.01f
        setPadding(dp(context, 9), dp(context, 4), dp(context, 9), dp(context, 4))
        background = roundedBg(
            if (isOk) Color.parseColor("#10261B") else Color.parseColor("#2A2111"),
            dp(context, 999),
            if (isOk) Color.parseColor("#1F7A4D") else Color.parseColor("#8A6420"),
            dp(context, 1)
        )
    }

    // --- Título de seção ---
    fun createSectionTitle(context: Context, title: String): TextView = TextView(context).apply {
        text = CopilotProPolishSystem.formatarRotuloElegante(title)
        textSize = 11.5f
        typeface = CopilotProPolishSystem.FONTE_UI_BOLD
        setTextColor(0xFFCBD5E1.toInt())
        setPadding(dp(context, 2), dp(context, 2), dp(context, 2), dp(context, 2))
        includeFontPadding = false
    }

    // --- Texto secundário ---
    fun createSecondaryText(context: Context, text: String): TextView = TextView(context).apply {
        this.text = compactarTexto(text)
        textSize = 11.5f
        setTextColor(COLOR_TEXT_MUTED)
        setLineSpacing(0f, 1.12f)
        includeFontPadding = false
    }

    // --- Texto principal ---
    fun createPrimaryText(context: Context, text: String): TextView = TextView(context).apply {
        this.text = compactarTexto(text)
        textSize = 13f
        setTextColor(COLOR_TEXT)
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        setLineSpacing(0f, 1.1f)
        includeFontPadding = false
    }

    // =====================================================================
    // Botões UNIFICADOS — usados em todo o app para acabar com botões
    // genéricos, duplicados e com cores hardcoded
    // =====================================================================

    /** Tile de seleção unificado: ícone/emoji + título + subtítulo.
     *  Substitui cardOpcao, buildGenderButton, buildVoiceButton, etc. */
    fun createSelectionTile(
        context: Context,
        titulo: String,
        subtitulo: String? = null,
        selecionado: Boolean,
        accent: Int = COLOR_PRIMARY,
        onClick: () -> Unit
    ): Button = Button(context).apply {
        isAllCaps = false
        text = if (subtitulo.isNullOrBlank()) titulo else "$titulo\n$subtitulo"
        textSize = 11f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        gravity = Gravity.CENTER
        includeFontPadding = false
        setLineSpacing(0f, 1.06f)
        setTextColor(if (selecionado) Color.WHITE else COLOR_TEXT)
        background = roundedBg(
            if (selecionado) Color.parseColor("#16244A") else COLOR_SURFACE_ALT,
            dp(context, 12),
            if (selecionado) accent else COLOR_BORDER_SOFT,
            dp(context, if (selecionado) 2 else 1)
        )
        minHeight = dp(context, 46)
        setPadding(dp(context, 5), dp(context, 4), dp(context, 5), dp(context, 4))
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(context, if (subtitulo.isNullOrBlank()) 46 else 58)
        )
        setOnClickListener { onClick() }
    }

    /** Botão pill compacto (VOZES, TAMANHO, PERÍODO) — linha única de 3–4 opções. */
    fun createPillButton(
        context: Context,
        label: String,
        color: Int = COLOR_PRIMARY,
        selecionado: Boolean = false,
        onClick: () -> Unit
    ): Button = Button(context).apply {
        isAllCaps = false
        text = label
        textSize = 10f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        gravity = Gravity.CENTER
        setTextColor(Color.WHITE)
        background = roundedBg(
            if (selecionado) color else COLOR_SURFACE_ALT,
            dp(context, 999),
            if (selecionado) Color.argb(255, 255, 255, 255) else COLOR_BORDER,
            dp(context, if (selecionado) 2 else 1)
        )
        minHeight = dp(context, 36)
        setPadding(dp(context, 3), 0, dp(context, 3), 0)
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(context, 36)
        ).apply { setMargins(dp(context, 2), 0, dp(context, 2), 0) }
        setOnClickListener { onClick() }
    }

    /** Botão de sucesso (coletar/confirmar) — delega ao sistema Tone. */
    fun createSuccessButton(
        context: Context,
        label: String,
        onClick: () -> Unit
    ): Button = createButton(context, label, tone = Tone.SUCCESS, onClick = onClick)

    /** Botão de alerta/destrutivo — delega ao sistema Tone. */
    fun createDangerButton(
        context: Context,
        label: String,
        onClick: () -> Unit
    ): Button = createButton(context, label, tone = Tone.DANGER, onClick = onClick)

    /** Botão neutro (secundário) — delega ao sistema Tone. */
    fun createGhostButton(
        context: Context,
        label: String,
        onClick: () -> Unit
    ): Button = createButton(context, label, tone = Tone.NEUTRAL, onClick = onClick)
}
