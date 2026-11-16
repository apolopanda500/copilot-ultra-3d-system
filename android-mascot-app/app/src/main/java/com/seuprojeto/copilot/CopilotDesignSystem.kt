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

    // --- Card padronizado ---
    fun createCard(context: Context): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(context, 18), dp(context, 16), dp(context, 18), dp(context, 16))
        background = roundedBg(COLOR_SURFACE, dp(context, 16), COLOR_BORDER, dp(context, 1))
        elevation = dp(context, 1).toFloat()
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(0, 0, 0, dp(context, 14))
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
        background = roundedBg(COLOR_SURFACE_ALT, dp(context, 12), COLOR_BORDER_SOFT, dp(context, 1))
        setPadding(dp(context, 12), dp(context, 4), dp(context, 12), dp(context, 4))

        for ((index, pair) in rows.withIndex()) {
            val valueText = pair.second.trim()
            val numericLike = valueText.matches(Regex("^[+\\-]?[0-9.,%/:xX\\s]+.*$"))
            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                minimumHeight = dp(context, 44)
                setPadding(dp(context, 6), dp(context, 11), dp(context, 6), dp(context, 11))
                if (index % 2 == 1) {
                    background = roundedBg(Color.parseColor("#0E1826"), dp(context, 8))
                }
            }
            row.addView(TextView(context).apply {
                text = pair.first
                textSize = 12f
                setTextColor(COLOR_TEXT_MUTED)
                letterSpacing = 0.01f
                includeFontPadding = false
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            row.addView(TextView(context).apply {
                text = valueText
                textSize = 13.5f
                setTextColor(COLOR_TEXT)
                typeface = if (numericLike) Typeface.MONOSPACE else Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                gravity = Gravity.END
                includeFontPadding = false
                setLineSpacing(0f, 1.08f)
                maxLines = 4
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.2f).apply {
                    marginStart = dp(context, 10)
                }
            })
            addView(row)
        }
    }

    // --- Botão primário padronizado ---
    fun createPrimaryButton(
        context: Context,
        label: String,
        bgColor: Int = COLOR_PRIMARY,
        onClick: () -> Unit
    ): Button = Button(context).apply {
        isAllCaps = false
        text = label
        textSize = 14f
        setTextColor(Color.WHITE)
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        gravity = Gravity.CENTER
        letterSpacing = 0.01f
        background = roundedBg(bgColor, dp(context, 14), Color.argb(40, 255, 255, 255), dp(context, 1))
        minHeight = dp(context, 50)
        setPadding(dp(context, 14), dp(context, 10), dp(context, 14), dp(context, 10))
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(0, dp(context, 8), 0, dp(context, 8))
        }
        setOnClickListener { onClick() }
    }

    // --- Pílula de status ---
    fun createBadgePill(
        context: Context,
        text: String,
        isOk: Boolean
    ): TextView = TextView(context).apply {
        this.text = text
        textSize = 11.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        setTextColor(if (isOk) COLOR_SUCCESS else COLOR_ULTRA)
        gravity = Gravity.CENTER
        letterSpacing = 0.01f
        setPadding(dp(context, 12), dp(context, 7), dp(context, 12), dp(context, 7))
        background = roundedBg(
            if (isOk) Color.parseColor("#10261B") else Color.parseColor("#2A2111"),
            dp(context, 999),
            if (isOk) Color.parseColor("#1F7A4D") else Color.parseColor("#8A6420"),
            dp(context, 1)
        )
    }

    // --- Título de seção ---
    fun createSectionTitle(context: Context, title: String): TextView = TextView(context).apply {
        text = title.uppercase()
        textSize = 11.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        setTextColor(COLOR_TEXT_MUTED)
        setPadding(dp(context, 2), 0, dp(context, 2), dp(context, 10))
        letterSpacing = 0.12f
        includeFontPadding = false
    }

    // --- Texto secundário ---
    fun createSecondaryText(context: Context, text: String): TextView = TextView(context).apply {
        this.text = text
        textSize = 13f
        setTextColor(COLOR_TEXT_MUTED)
        setLineSpacing(0f, 1.15f)
        includeFontPadding = false
    }

    // --- Texto principal ---
    fun createPrimaryText(context: Context, text: String): TextView = TextView(context).apply {
        this.text = text
        textSize = 15.5f
        setTextColor(COLOR_TEXT)
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        setLineSpacing(0f, 1.1f)
        includeFontPadding = false
    }
}
