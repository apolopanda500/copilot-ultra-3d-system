package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import com.seuprojeto.copilot.CopilotDesignSystem
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub

/**
 * Console unico de logs & avisos: a unica caixa de eventos do app.
 * Filtros: TODOS, MT5/MERCADO, IA & VOZ, RPG & SOCIAL, SISTEMA, ALERTAS.
 */
class CentralLogsConsoleCard(context: Context) : LinearLayout(context) {

    private var filtroAtivo: CategoriaEvento? = null
    private val containerLinhas: LinearLayout
    private val barraFiltros: LinearLayout
    private val ouvinte: () -> Unit = { post { atualizarListaVisual() } }

    init {
        orientation = VERTICAL

        val card = CopilotDesignSystem.createCard(context)
        addView(card)

        val header = LinearLayout(context).apply {
            orientation = HORIZONTAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        }
        val titulo = TextView(context).apply {
            text = "CENTRAL DE LOGS & AVISOS"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#00E5FF"))
            layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
        }
        val btnLimpar = TextView(context).apply {
            text = "LIMPAR"
            textSize = 11f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.parseColor("#FF5252"))
            setPadding(16, 8, 16, 8)
            setOnClickListener { CentralEventHub.limparTudo() }
        }
        header.addView(titulo)
        header.addView(btnLimpar)
        card.addView(header)

        val scrollFiltros = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            setPadding(0, 4, 0, 8)
        }
        barraFiltros = LinearLayout(context).apply { orientation = HORIZONTAL }
        scrollFiltros.addView(barraFiltros)
        card.addView(scrollFiltros)

        containerLinhas = LinearLayout(context).apply {
            orientation = VERTICAL
            setPadding(12, 12, 12, 12)
            background = CopilotDesignSystem.createCard(context).background
        }
        card.addView(containerLinhas)

        reconstruirFiltros()
        atualizarListaVisual()
        CentralEventHub.inscreverAtualizacao(ouvinte)
    }

    fun destruir() {
        CentralEventHub.desinscreverAtualizacao(ouvinte)
    }

    private fun reconstruirFiltros() {
        barraFiltros.removeAllViews()
        val opcoes = listOf(
            "TODOS" to null,
            "MT5 / MERCADO" to CategoriaEvento.MERCADO_MT5,
            "IA & VOZ" to CategoriaEvento.IA_VOZ,
            "RPG & SOCIAL" to CategoriaEvento.SOCIAL_RPG,
            "SISTEMA" to CategoriaEvento.SISTEMA,
            "ALERTAS" to CategoriaEvento.ALERTA
        )

        opcoes.forEach { (label, cat) ->
            val ativo = (filtroAtivo == cat)
            val chip = CopilotDesignSystem.createChoiceChip(
                context = context,
                label = label,
                selected = ativo,
                accent = 0xFF00E5FF.toInt()
            ) {
                filtroAtivo = cat
                reconstruirFiltros()
                atualizarListaVisual()
            }
            barraFiltros.addView(chip)
        }
    }

    private fun atualizarListaVisual() {
        containerLinhas.removeAllViews()
        val eventos = CentralEventHub.listarPorFiltro(filtroAtivo, limite = 25)

        if (eventos.isEmpty()) {
            containerLinhas.addView(TextView(context).apply {
                text = "Nenhum registro nesta categoria."
                textSize = 12f
                typeface = Typeface.MONOSPACE
                setTextColor(Color.parseColor("#64748B"))
                setPadding(8, 12, 8, 12)
            })
            return
        }

        eventos.forEach { ev ->
            val corBadge = when (ev.categoria) {
                CategoriaEvento.MERCADO_MT5 -> "#00E676"
                CategoriaEvento.IA_VOZ -> "#00E5FF"
                CategoriaEvento.SOCIAL_RPG -> "#FFD600"
                CategoriaEvento.ALERTA -> "#FF1744"
                CategoriaEvento.SISTEMA -> "#94A3B8"
            }
            val desc = if (ev.detalhe.isNotEmpty()) " — ${ev.detalhe}" else ""
            containerLinhas.addView(TextView(context).apply {
                text = "[${ev.horaBr}] [${ev.categoria.badge}] ${ev.titulo}$desc"
                textSize = 11.5f
                typeface = Typeface.MONOSPACE
                setTextColor(Color.parseColor(corBadge))
                setPadding(6, 6, 6, 6)
            })
        }
    }
}
