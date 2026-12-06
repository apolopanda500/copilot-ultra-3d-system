/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 * CENTRAL DE ATIVIDADES â€” eventos reais em linguagem humana, sem cara de terminal.
 * ============================================================================
 */
package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.Gravity
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import com.seuprojeto.copilot.CopilotDesignSystem
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub

class ActivityCenterCard(context: Context) : LinearLayout(context) {

    private var filtroSelecionado: CategoriaEvento? = null
    private val listaContainer: LinearLayout
    private val filtrosRow: LinearLayout

    private val aoAtualizar: () -> Unit = { post { renderizarEventos() } }

    init {
        orientation = VERTICAL
        val dp8 = CopilotDesignSystem.dp(context, 8)
        val dp14 = CopilotDesignSystem.dp(context, 14)

        val card = LinearLayout(context).apply {
            orientation = VERTICAL
            setPadding(dp14, dp14, dp14, dp14)
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = CopilotDesignSystem.dp(context, 16).toFloat()
                setColor(Color.parseColor("#0F1626"))
                setStroke(1, Color.parseColor("#1E2D4A"))
            }
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, dp8, 0, dp14)
            }
        }
        addView(card)

        val topBar = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        }
        topBar.addView(TextView(context).apply {
            text = "ðŸ“‹ CENTRAL DE ATIVIDADES AO VIVO"
            textSize = 13.5f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#F8FAFC"))
            layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
        })
        topBar.addView(TextView(context).apply {
            text = "Limpar"
            textSize = 12f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(dp8, 4, dp8, 4)
            setOnClickListener { CentralEventHub.limparTudo() }
        })
        card.addView(topBar)

        val scroll = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            setPadding(0, dp8, 0, dp8)
        }
        filtrosRow = LinearLayout(context).apply { orientation = HORIZONTAL }
        scroll.addView(filtrosRow)
        card.addView(scroll)

        listaContainer = LinearLayout(context).apply { orientation = VERTICAL }
        card.addView(listaContainer)

        renderizarFiltros()
        renderizarEventos()
        CentralEventHub.inscreverAtualizacao(aoAtualizar)
    }

    override fun onDetachedFromWindow() {
        runCatching { CentralEventHub.desinscreverAtualizacao(aoAtualizar) }
        super.onDetachedFromWindow()
    }

    private fun renderizarFiltros() {
        filtrosRow.removeAllViews()
        val abas = listOf(
            "Tudo" to null,
            "Mercado" to CategoriaEvento.MERCADO_MT5,
            "IA & Jogos" to CategoriaEvento.IA_VOZ,
            "Conquistas" to CategoriaEvento.SOCIAL_RPG,
            "Alertas" to CategoriaEvento.ALERTA
        )
        abas.forEach { (nome, cat) ->
            val ativo = filtroSelecionado == cat
            filtrosRow.addView(TextView(context).apply {
                text = nome
                textSize = 12f
                setTypeface(null, if (ativo) Typeface.BOLD else Typeface.NORMAL)
                setTextColor(if (ativo) Color.BLACK else Color.parseColor("#CBD5E1"))
                setPadding(28, 12, 28, 12)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 30f
                    setColor(if (ativo) Color.parseColor("#00E5FF") else Color.parseColor("#162035"))
                }
                layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 0, 12, 0)
                }
                setOnClickListener {
                    filtroSelecionado = cat
                    renderizarFiltros()
                    renderizarEventos()
                }
            })
        }
    }

    private fun renderizarEventos() {
        listaContainer.removeAllViews()
        val eventos = CentralEventHub.listarPorFiltro(filtroSelecionado, limite = 15)
            .filter { it.categoria != CategoriaEvento.SISTEMA || filtroSelecionado == null }

        if (eventos.isEmpty()) {
            listaContainer.addView(TextView(context).apply {
                text = "Nenhuma atividade recente registrada."
                textSize = 12.5f
                setTextColor(Color.parseColor("#64748B"))
                setPadding(8, 16, 8, 16)
            })
            return
        }

        eventos.forEach { ev ->
            val (icone, corDestaque) = when (ev.categoria) {
                CategoriaEvento.MERCADO_MT5 -> "ðŸ“ˆ" to "#00E676"
                CategoriaEvento.IA_VOZ -> "ðŸ¤–" to "#00E5FF"
                CategoriaEvento.SOCIAL_RPG -> "ðŸŽ®" to "#FFD600"
                CategoriaEvento.ORDEM_REAL -> "ðŸ’¹" to "#22C55E"
                CategoriaEvento.ALERTA -> "âš ï¸" to "#FF5252"
                CategoriaEvento.SISTEMA -> "âš™ï¸" to "#94A3B8"
            }

            // Uma linha por evento: Ã­cone + tÃ­tulo Â· detalhe (elipsado) + hora.
            val resumo = if (ev.detalhe.isBlank()) ev.titulo else "${ev.titulo} Â· ${ev.detalhe}"
            val itemRow = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(10, 4, 10, 4)
                minimumHeight = 26
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 10f
                    setColor(Color.parseColor("#0A0F1C"))
                }
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 3, 0, 3)
                }
            }
            itemRow.addView(TextView(context).apply {
                text = icone
                textSize = 12f
                setPadding(0, 0, 8, 0)
                includeFontPadding = false
            })
            itemRow.addView(TextView(context).apply {
                text = resumo
                textSize = 11f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor(corDestaque))
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                includeFontPadding = false
                layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
            })
            itemRow.addView(TextView(context).apply {
                text = ev.horaBr.take(5)
                textSize = 9.5f
                setTextColor(Color.parseColor("#64748B"))
                setPadding(6, 0, 0, 0)
                includeFontPadding = false
            })
            listaContainer.addView(itemRow)
        }
    }
}

