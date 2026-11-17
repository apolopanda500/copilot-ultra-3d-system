package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.seuprojeto.copilot.CopilotDesignSystem
import com.seuprojeto.copilot.automation.engine.ModoTrabalhoUltra
import com.seuprojeto.copilot.automation.engine.SmartWorkModesEngine
import com.seuprojeto.copilot.automation.engine.UnifiedEcosystemRouter

/**
 * Painel dos 9 Modos de Trabalho em 1 Toque:
 * Ligar/Pausar + grade 3x3 (tocou, ativou na hora sem piscar).
 */
class WorkModesSelectorCard(
    context: Context,
    private val onAtualizarAvatar: () -> Unit
) : LinearLayout(context) {

    private val txtPlanoAtivo: TextView
    private val btnLigaDesliga: TextView
    private val gradeModos: GridLayout

    init {
        orientation = VERTICAL
        SmartWorkModesEngine.carregarEstadoInicial(context)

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

        val header = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val tituloSecao = TextView(context).apply {
            text = "MODO DE TRABALHO AUTOMÁTICO"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#00E5FF"))
            layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
        }

        btnLigaDesliga = TextView(context).apply {
            textSize = 11.5f
            typeface = Typeface.MONOSPACE
            setTypeface(typeface, Typeface.BOLD)
            setPadding(28, 14, 28, 14)
            setOnClickListener {
                SmartWorkModesEngine.alternarLigarDesligar(context)
                atualizarVisualSemPiscar()
            }
        }

        header.addView(tituloSecao)
        header.addView(btnLigaDesliga)
        card.addView(header)

        txtPlanoAtivo = TextView(context).apply {
            textSize = 12.5f
            setTextColor(Color.parseColor("#E2E8F0"))
            setPadding(0, dp10, 0, dp10)
        }
        card.addView(txtPlanoAtivo)

        gradeModos = GridLayout(context).apply {
            columnCount = 3
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        }
        card.addView(gradeModos)

        atualizarVisualSemPiscar()
    }

    fun atualizarVisualSemPiscar() {
        val modo = SmartWorkModesEngine.modoAtivo
        val ligado = SmartWorkModesEngine.sistemaLigado

        btnLigaDesliga.text = if (ligado) "● ATIVO" else "⏸ PAUSADO"
        btnLigaDesliga.setTextColor(if (ligado) Color.BLACK else Color.WHITE)
        btnLigaDesliga.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 20f
            setColor(if (ligado) Color.parseColor("#00E676") else Color.parseColor("#334155"))
        }

        val statusTxt = if (ligado) "Em execução" else "Pausado"
        txtPlanoAtivo.text = "${modo.icone} ${modo.titulo} ($statusTxt)\n${modo.resumoPlano}"

        gradeModos.removeAllViews()
        val modos = ModoTrabalhoUltra.values()
        modos.forEachIndexed { index, item ->
            val selecionado = (item == modo)
            val tile = LinearLayout(context).apply {
                orientation = VERTICAL
                gravity = Gravity.CENTER
                setPadding(12, 18, 12, 18)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 22f
                    setColor(if (selecionado) Color.parseColor("#162A45") else Color.parseColor("#080C16"))
                    setStroke(
                        if (selecionado) 3 else 1,
                        if (selecionado) Color.parseColor("#00E5FF") else Color.parseColor("#1E293B")
                    )
                }

                val txtIcon = TextView(context).apply {
                    text = item.icone
                    textSize = 18f
                    gravity = Gravity.CENTER
                }
                val txtNome = TextView(context).apply {
                    text = item.titulo.split(" ").first()
                    textSize = 11f
                    gravity = Gravity.CENTER
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(if (selecionado) Color.parseColor("#00E5FF") else Color.parseColor("#CBD5E1"))
                    setPadding(0, 4, 0, 0)
                }

                addView(txtIcon)
                addView(txtNome)

                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = GridLayout.LayoutParams.WRAP_CONTENT
                    columnSpec = if (index == modos.size - 1 && modos.size % 3 != 0) {
                        GridLayout.spec(0, 3, 1f)
                    } else {
                        GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    }
                    setMargins(6, 6, 6, 6)
                }

                setOnClickListener {
                    SmartWorkModesEngine.selecionarEAtivarAutomaticamente(context, item) { msg, falar ->
                        UnifiedEcosystemRouter.onNotificarMascoteUi?.invoke(msg, falar)
                    }
                    atualizarVisualSemPiscar()
                    onAtualizarAvatar()
                }
            }
            gradeModos.addView(tile)
        }
    }
}
