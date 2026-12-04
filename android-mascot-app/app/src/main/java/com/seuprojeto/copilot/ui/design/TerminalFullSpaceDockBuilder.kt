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

/** Dock inferior compacto: entrada unificada (barras fixas de comando removidas). */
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
            setPadding(dp(context, 6), dp(context, 4), dp(context, 6), dp(context, 4))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 10).toFloat()
                setColor(Color.parseColor("#0A101D"))
                setStroke(dp(context, 1), Color.parseColor("#1E3254"))
            }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, dp(context, 4), 0, 0) }
        }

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
}
