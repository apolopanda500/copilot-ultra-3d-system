package com.seuprojeto.copilot.ui.design

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import com.seuprojeto.copilot.automation.engine.GoogleUniversalAssistantTools

/** Dock inferior compacto: 2 faixas horizontais deslizáveis + entrada unificada. */
object TerminalFullSpaceDockBuilder {

    private fun dp(context: Context, v: Int): Int = (v * context.resources.displayMetrics.density).toInt()

    fun criarDockCompletoTerminal(
        context: Context,
        campoInput: EditText,
        onAnexarArquivo: () -> Unit,
        onExecutarComando: (String) -> Unit,
        onObterUltimoOutput: () -> String,
        onLimparVisorAba: () -> Unit,
        onNotificarStatus: (String) -> Unit
    ): LinearLayout {
        val dock = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 8), dp(context, 6), dp(context, 8), dp(context, 6))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 12).toFloat()
                setColor(Color.parseColor("#0A101D"))
                setStroke(dp(context, 2), Color.parseColor("#233862"))
            }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, dp(context, 4), 0, 0) }
        }

        fun pill(rotulo: String, cor: Int, corBorda: String = "#1E3254", onClick: () -> Unit): TextView = TextView(context).apply {
            text = rotulo; textSize = 10.5f; gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(cor)
            setPadding(dp(context, 12), 0, dp(context, 12), 0)
            background = GradientDrawable().apply { cornerRadius = dp(context, 7).toFloat(); setColor(Color.parseColor("#111B2E")); setStroke(1, Color.parseColor(corBorda)) }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(context, 32)).apply { setMargins(0, 0, dp(context, 5), 0) }
            setOnClickListener { onClick() }
        }

        fun faixa(add: (LinearLayout) -> Unit): HorizontalScrollView {
            val scroll = HorizontalScrollView(context).apply {
                isHorizontalScrollBarEnabled = false
                overScrollMode = View.OVER_SCROLL_NEVER
                setPadding(0, 0, 0, dp(context, 5))
            }
            val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
            add(row); scroll.addView(row); return scroll
        }

        dock.addView(faixa { row ->
            row.addView(pill("Canvas", Color.parseColor("#38BDF8"), "#254E7A") { abrirDialogo(context, "Criar Canvas Real", "Ex: painel_vendas Pagina HTML responsiva") { v -> onExecutarComando("/canvas $v") } })
            row.addView(pill("Foto/Selo", Color.parseColor("#00E5FF"), "#007A8C") {
                val tipos = arrayOf("Foto HD Realista", "Selo / Brasao Oficial", "Icone de Aplicativo")
                AlertDialog.Builder(context).setTitle("Estudio Visual HD").setItems(tipos) { _, idx ->
                    val prefixo = when (idx) { 1 -> "criar selo"; 2 -> "criar icone"; else -> "criar foto" }
                    abrirDialogo(context, tipos[idx], "Descreva o que deseja criar...") { desc -> onExecutarComando("$prefixo $desc") }
                }.show()
            })
            row.addView(pill("Audio WAV", Color.parseColor("#C084FC")) { abrirDialogo(context, "Gerar Audio Real PT-BR", "Digite o texto para narrar e salvar em WAV...") { txt -> onExecutarComando("criar audio $txt") } })
            row.addView(pill("Print", Color.parseColor("#FACC15")) { onExecutarComando("tirar print") })
            row.addView(pill("Repo", Color.parseColor("#00E676")) { abrirDialogo(context, "Criar Repositorio Real no GitHub", "Nome do repositorio (ex: meu-app-pro)") { repo -> onExecutarComando("criar repositorio $repo") } })
            row.addView(pill("Testar", Color.parseColor("#38BDF8")) { onExecutarComando("testar") })
        })

        dock.addView(faixa { row ->
            row.addView(pill("Esportes", Color.parseColor("#00E676")) { onExecutarComando("esportes") })
            row.addView(pill("Pesquisar", Color.WHITE) { abrirDialogo(context, "Pesquisa Web Ao Vivo", "O que deseja pesquisar?") { q -> onExecutarComando("/search $q") } })
            row.addView(pill("Hosts", Color.parseColor("#A78BFA")) { TermiusInspiredTerminalHub.abrirHosts(context, onExecutarComando) })
            row.addView(pill("Snips", Color.parseColor("#F472B6")) { TermiusInspiredTerminalHub.abrirSnippets(context, onExecutarComando) })
            row.addView(pill("Salvar", Color.parseColor("#38BDF8")) { onExecutarComando("/backup") })
            row.addView(pill("Limpar Sys", Color.parseColor("#FF9100")) { onExecutarComando("limpar sistema") })
            row.addView(pill("Colar", Color.parseColor("#CBD5E1")) { val colado = GoogleUniversalAssistantTools.lerTextoColar(context); if (colado.isNotBlank()) campoInput.append(colado) else onNotificarStatus("Area de transferencia vazia.") })
            row.addView(pill("Copiar", Color.parseColor("#00E5FF")) { onNotificarStatus(GoogleUniversalAssistantTools.copiarTexto(context, "Copilot", onObterUltimoOutput())) })
            row.addView(pill("Visor", Color.parseColor("#94A3B8")) { onLimparVisorAba() })
        })

        val rowInput = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val btnAnexo = TextView(context).apply {
            text = "Anexo"; textSize = 11f; gravity = Gravity.CENTER; setTextColor(Color.parseColor("#00E5FF")); setPadding(dp(context, 8), dp(context, 7), dp(context, 8), dp(context, 7))
            background = GradientDrawable().apply { cornerRadius = dp(context, 8).toFloat(); setColor(Color.parseColor("#111C30")); setStroke(1, Color.parseColor("#1E3A5F")) }
            setOnClickListener { onAnexarArquivo() }
        }
        val btnHist = TextView(context).apply {
            text = "↑"; textSize = 13f; gravity = Gravity.CENTER; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.parseColor("#94A3B8")); setPadding(dp(context, 7), dp(context, 7), dp(context, 7), dp(context, 7))
            background = GradientDrawable().apply { cornerRadius = dp(context, 7).toFloat(); setColor(Color.parseColor("#0F182B")) }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(dp(context, 4), 0, 0, 0) }
            setOnClickListener { TerminalSuperPowerAddon.obterComandoAnterior()?.let { anterior -> campoInput.setText(anterior); campoInput.setSelection(anterior.length) } }
        }
        campoInput.apply {
            hint = "Comando, pedido ou /ajuda..."; textSize = 12.5f; setTextColor(Color.WHITE); setHintTextColor(Color.parseColor("#64748B")); background = null
            setPadding(dp(context, 8), dp(context, 6), dp(context, 6), dp(context, 6)); imeOptions = EditorInfo.IME_ACTION_SEND
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnEditorActionListener { _, actionId, _ -> if (actionId == EditorInfo.IME_ACTION_SEND) { val cmd = text.toString().trim(); if (cmd.isNotEmpty()) { setText(""); onExecutarComando(cmd) }; true } else false }
        }
        val btnEnviar = TextView(context).apply {
            text = "Enviar"; textSize = 11.5f; gravity = Gravity.CENTER; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.parseColor("#04101C")); setPadding(dp(context, 13), dp(context, 7), dp(context, 13), dp(context, 7))
            background = GradientDrawable().apply { cornerRadius = dp(context, 8).toFloat(); setColor(Color.parseColor("#00E5FF")) }
            setOnClickListener { val cmd = campoInput.text.toString().trim(); if (cmd.isNotEmpty()) { campoInput.setText(""); onExecutarComando(cmd) } }
        }
        rowInput.addView(btnAnexo); rowInput.addView(btnHist); rowInput.addView(campoInput); rowInput.addView(btnEnviar); dock.addView(rowInput)
        return dock
    }

    private fun abrirDialogo(context: Context, titulo: String, hintTxt: String, onOk: (String) -> Unit) {
        val input = EditText(context).apply { hint = hintTxt; setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10)) }
        AlertDialog.Builder(context).setTitle(titulo).setView(input).setPositiveButton("Executar") { _, _ -> val v = input.text.toString().trim(); if (v.isNotEmpty()) onOk(v) }.setNegativeButton("Cancelar", null).show()
    }
}
