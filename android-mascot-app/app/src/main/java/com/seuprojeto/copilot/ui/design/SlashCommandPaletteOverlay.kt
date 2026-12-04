package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.seuprojeto.copilot.automation.engine.DefinicaoComandoSlash
import com.seuprojeto.copilot.automation.engine.SlashCommandMasterRegistry

/**
 * Palette interativa de comandos '/' estilo OpenCode:
 * Abre imediatamente acima do input ao digitar '/', filtra em tempo real
 * e exibe comando à esquerda + descrição à direita com destaque #E08A5E.
 */
object SlashCommandPaletteOverlay {

    private fun dp(context: Context, v: Int): Int = (v * context.resources.displayMetrics.density).toInt()

    /**
     * Cria o painel flutuante da palette e vincula automaticamente ao EditText do Terminal.
     * Deve ser posicionado logo acima da caixa de digitação na aba Terminal.
     */
    fun criarEVincularPalette(
        context: Context,
        edtInput: EditText,
        onExecutarImediato: (String) -> Unit
    ): LinearLayout {
        val paletteContainer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            isClickable = true
            isFocusable = true
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 6).toFloat()
                setColor(Color.parseColor("#141414"))
                setStroke(dp(context, 1), Color.parseColor("#2E2E2E"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(dp(context, 8), 0, dp(context, 8), dp(context, 4))
            }
            setOnTouchListener { v, event ->
                when (event.actionMasked) {
                    android.view.MotionEvent.ACTION_DOWN, android.view.MotionEvent.ACTION_MOVE -> {
                        var p = v.parent
                        while (p != null) { p.requestDisallowInterceptTouchEvent(true); p = p.parent }
                    }
                    android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL -> {
                        var p = v.parent
                        while (p != null) { p.requestDisallowInterceptTouchEvent(false); p = p.parent }
                    }
                }
                false
            }
        }

        val scrollLista = ScrollView(context).apply {
            isVerticalScrollBarEnabled = true
            isScrollbarFadingEnabled = false
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(context, 220)
            )
            setOnTouchListener { v, event ->
                when (event.actionMasked) {
                    android.view.MotionEvent.ACTION_DOWN, android.view.MotionEvent.ACTION_MOVE -> {
                        var p = v.parent
                        while (p != null) {
                            p.requestDisallowInterceptTouchEvent(true)
                            p = p.parent
                        }
                    }
                    android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL -> {
                        var p = v.parent
                        while (p != null) {
                            p.requestDisallowInterceptTouchEvent(false)
                            p = p.parent
                        }
                    }
                }
                false
            }
        }

        val listaRows = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(context, 4), 0, dp(context, 4))
        }
        scrollLista.addView(listaRows)
        paletteContainer.addView(scrollLista)

        var indiceDestaque = 0

        fun renderizarItensFiltrados(queryRaw: String, onExecutar: (String) -> Unit) {
            listaRows.removeAllViews()
            val filtro = queryRaw.trim().lowercase()

            if (!filtro.startsWith("/") || filtro.contains(" ")) {
                paletteContainer.visibility = View.GONE
                return
            }

            val termo = filtro.removePrefix("/")
            val correspondencias: List<DefinicaoComandoSlash> = if (termo.isEmpty()) {
                SlashCommandMasterRegistry.CATALOGO_COMPLETO
            } else {
                SlashCommandMasterRegistry.CATALOGO_COMPLETO.filter { item ->
                    item.comando.removePrefix("/").startsWith(termo) ||
                        item.comando.contains(termo) ||
                        item.descricaoReal.lowercase().contains(termo)
                }
            }

            if (correspondencias.isEmpty()) {
                paletteContainer.visibility = View.GONE
                return
            }

            if (indiceDestaque >= correspondencias.size) indiceDestaque = 0
            paletteContainer.visibility = View.VISIBLE

            correspondencias.forEachIndexed { idx, def ->
                val focado = (idx == indiceDestaque)

                val row = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    isClickable = true
                    isFocusable = true
                    setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10))
                    setBackgroundColor(if (focado) Color.parseColor("#E08A5E") else Color.TRANSPARENT)
                }

                val txtCmd = TextView(context).apply {
                    text = def.comando
                    textSize = 12f
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    setTextColor(if (focado) Color.parseColor("#121212") else Color.parseColor("#F1F5F9"))
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.36f)
                }

                val txtDesc = TextView(context).apply {
                    text = def.descricaoReal
                    textSize = 11.5f
                    maxLines = 1
                    typeface = Typeface.MONOSPACE
                    setTextColor(if (focado) Color.parseColor("#1E1E1E") else Color.parseColor("#9CA3AF"))
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.64f)
                }

                row.addView(txtCmd)
                row.addView(txtDesc)

                row.setOnClickListener {
                    paletteContainer.visibility = View.GONE
                    val precisaArgumento = def.sintaxe.contains("<")
                    if (precisaArgumento) {
                        val preenchido = "${def.comando} "
                        edtInput.setText(preenchido)
                        edtInput.setSelection(preenchido.length)
                        edtInput.requestFocus()
                    } else {
                        edtInput.setText("")
                        onExecutar(def.comando)
                    }
                }

                listaRows.addView(row)
            }
        }

        edtInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                indiceDestaque = 0
                renderizarItensFiltrados(s?.toString().orEmpty(), onExecutarImediato)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        return paletteContainer
    }
}
