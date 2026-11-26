package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import com.seuprojeto.copilot.CopilotDesignSystem
import com.seuprojeto.copilot.automation.engine.ModoTrabalhoUltra
import com.seuprojeto.copilot.automation.engine.SmartWorkModesEngine

/**
 * Modo único "Copilot Vivo": sem liga/desliga, sem grade de modos.
 * Ao abrir o app, o Copilot já fica ativo e pronto para ajudar.
 */
class WorkModesSelectorCard(
    context: Context,
    private val onAtualizarAvatar: () -> Unit
) : LinearLayout(context) {

    private val txtPlanoAtivo: TextView

    init {
        orientation = VERTICAL
        SmartWorkModesEngine.carregarEstadoInicial(context)
        SmartWorkModesEngine.garantirCopilotVivo(context)

        val dp10 = CopilotDesignSystem.dp(context, 10)
        val dp14 = CopilotDesignSystem.dp(context, 14)

        val card = LinearLayout(context).apply {
            orientation = VERTICAL
            setPadding(dp14, dp14, dp14, dp14)
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = CopilotDesignSystem.dp(context, 16).toFloat()
                setColor(Color.parseColor("#0F1626"))
                setStroke(CopilotDesignSystem.dp(context, 1), Color.parseColor("#1E2D4A"))
            }
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, dp10, 0, dp10)
            }
        }
        addView(card)

        val tituloSecao = TextView(context).apply {
            text = "COPILOT VIVO"
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#00E676"))
        }
        card.addView(tituloSecao)

        txtPlanoAtivo = TextView(context).apply {
            textSize = 12.5f
            setTextColor(Color.parseColor("#E2E8F0"))
            setPadding(0, dp10, 0, 0)
        }
        card.addView(txtPlanoAtivo)

        val dica = TextView(context).apply {
            text = "Acompanha a tela em tempo real, sem interferir. Quando você acionar, ele ajuda com tudo."
            textSize = 11.5f
            setTextColor(Color.parseColor("#9FB0C7"))
            setPadding(0, CopilotDesignSystem.dp(context, 6), 0, 0)
        }
        card.addView(dica)

        atualizarVisualSemPiscar()
    }

    fun atualizarVisualSemPiscar() {
        SmartWorkModesEngine.garantirCopilotVivo(context)
        txtPlanoAtivo.text = "● Ativo • acompanhando em tempo real\nPronto para ajudar quando você acionar."
        onAtualizarAvatar()
    }
}
