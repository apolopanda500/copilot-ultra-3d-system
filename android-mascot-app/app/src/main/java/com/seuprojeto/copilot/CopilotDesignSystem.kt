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

    // --- Paleta Unificada 2026 ---
    val COLOR_BG          = Color.parseColor("#090D16")
    val COLOR_SURFACE     = Color.parseColor("#111827")
    val COLOR_BORDER      = Color.parseColor("#1F2937")
    val COLOR_PRIMARY     = Color.parseColor("#38BDF8")
    val COLOR_ULTRA       = Color.parseColor("#F59E0B")
    val COLOR_SUCCESS     = Color.parseColor("#10B981")
    val COLOR_ALERT       = Color.parseColor("#EF4444")
    val COLOR_TEXT        = Color.parseColor("#F8FAFC")
    val COLOR_TEXT_MUTED  = Color.parseColor("#94A3B8")

    // --- Densidade (dp real) ---
    fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density).toInt()

    // --- Card padronizado 16dp radius ---
    fun createCard(context: Context): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(context, 18), dp(context, 18), dp(context, 18), dp(context, 18))
        background = GradientDrawable().apply {
            setColor(COLOR_SURFACE)
            cornerRadius = dp(context, 16).toFloat()
            setStroke(dp(context, 1), COLOR_BORDER)
        }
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
    }

    // --- Tabela estruturada (rótulo à esquerda, valor em negrito à direita) ---
    fun createStructuredTable(
        context: Context,
        rows: List<Pair<String, String>>
    ): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL

        for ((index, pair) in rows.withIndex()) {
            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(context, 10), 0, dp(context, 10))
            }
            row.addView(TextView(context).apply {
                text = pair.first
                textSize = 12f
                setTextColor(COLOR_TEXT_MUTED)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.4f)
            })
            row.addView(TextView(context).apply {
                text = pair.second
                textSize = 13f
                setTextColor(COLOR_TEXT)
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.END
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            addView(row)

            if (index < rows.lastIndex) {
                addView(View(context).apply {
                    setBackgroundColor(COLOR_BORDER)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(context, 1)
                    )
                })
            }
        }
    }

    // --- Botão primário padronizado (50dp, cantos 12dp) ---
    fun createPrimaryButton(
        context: Context,
        label: String,
        bgColor: Int = COLOR_PRIMARY,
        onClick: () -> Unit
    ): Button = Button(context).apply {
        isAllCaps = false
        text = label
        textSize = 14f
        setTextColor(COLOR_TEXT)
        gravity = Gravity.CENTER
        background = GradientDrawable().apply {
            setColor(bgColor)
            cornerRadius = dp(context, 12).toFloat()
        }
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(context, 50)
        ).apply {
            setMargins(0, dp(context, 8), 0, dp(context, 8))
        }
        setOnClickListener { onClick() }
    }

    // --- Pílula de status (✅ / ⏳) ---
    fun createBadgePill(
        context: Context,
        text: String,
        isOk: Boolean
    ): TextView = TextView(context).apply {
        this.text = text
        textSize = 11f
        setTextColor(if (isOk) COLOR_SUCCESS else COLOR_ULTRA)
        gravity = Gravity.CENTER
        setPadding(dp(context, 12), dp(context, 6), dp(context, 12), dp(context, 6))
        background = GradientDrawable().apply {
            setColor(if (isOk) Color.parseColor("#0F2E22") else Color.parseColor("#2E2412"))
            cornerRadius = dp(context, 20).toFloat()
            setStroke(dp(context, 1), if (isOk) COLOR_SUCCESS else COLOR_ULTRA)
        }
    }

    // --- Título de seção ---
    fun createSectionTitle(context: Context, title: String): TextView = TextView(context).apply {
        text = title
        textSize = 11f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(COLOR_TEXT_MUTED)
        setPadding(0, 0, 0, dp(context, 12))
        letterSpacing = 0.08f
    }

    // --- Texto secundário ---
    fun createSecondaryText(context: Context, text: String): TextView = TextView(context).apply {
        this.text = text
        textSize = 13f
        setTextColor(COLOR_TEXT_MUTED)
    }

    // --- Texto principal ---
    fun createPrimaryText(context: Context, text: String): TextView = TextView(context).apply {
        this.text = text
        textSize = 15f
        setTextColor(COLOR_TEXT)
        typeface = Typeface.DEFAULT_BOLD
    }
}
