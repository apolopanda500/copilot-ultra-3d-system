package com.seuprojeto.copilot.ui.design

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import com.seuprojeto.copilot.automation.engine.GoogleUniversalAssistantTools
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object GoogleGlobalUtilityInjector {

    private fun dp(context: Context, v: Int): Int = (v * context.resources.displayMetrics.density).toInt()

    fun criarBarraUtilidadesGlobais(
        context: Context,
        scope: CoroutineScope,
        obterTextoContextoAtual: () -> String,
        onColarNoCampo: ((String) -> Unit)? = null,
        onResultadoPesquisa: (String) -> Unit
    ): LinearLayout {
        val bar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(context, 4), 0, dp(context, 4))
        }

        fun criarPill(rotulo: String, corTexto: Int, onClick: () -> Unit): TextView = TextView(context).apply {
            text = rotulo; textSize = 10.5f; gravity = Gravity.CENTER; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(corTexto)
            setPadding(dp(context, 6), dp(context, 5), dp(context, 6), dp(context, 5))
            background = GradientDrawable().apply { cornerRadius = dp(context, 7).toFloat(); setColor(Color.parseColor("#0E172A")); setStroke(1, Color.parseColor("#1E3254")) }
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(2, 0, 2, 0) }; setOnClickListener { onClick() }
        }

        bar.addView(criarPill("Colar", Color.parseColor("#38BDF8")) {
            val t = GoogleUniversalAssistantTools.lerTextoColar(context)
            if (t.isNotBlank()) { onColarNoCampo?.invoke(t); onResultadoPesquisa("Texto colado (${t.length} caracteres).") }
            else onResultadoPesquisa("Area de transferencia vazia.")
        })
        bar.addView(criarPill("Copiar", Color.parseColor("#00E5FF")) {
            onResultadoPesquisa(GoogleUniversalAssistantTools.copiarTexto(context, "Copilot Ultra 3D", obterTextoContextoAtual()))
        })
        bar.addView(criarPill("Enviar", Color.parseColor("#00E676")) {
            onResultadoPesquisa(GoogleUniversalAssistantTools.compartilharTexto(context, "Copilot Ultra 3D", obterTextoContextoAtual()))
        })
        bar.addView(criarPill("Pesquisar", Color.WHITE) { abrirDialogoPesquisa(context, scope, onResultadoPesquisa) })
        return bar
    }

    private fun abrirDialogoPesquisa(context: Context, scope: CoroutineScope, onResultado: (String) -> Unit) {
        val input = EditText(context).apply { hint = "Pesquisar assunto, definicao ou calculo..."; setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10)) }
        AlertDialog.Builder(context)
            .setTitle("Pesquisa Rapida")
            .setView(input)
            .setPositiveButton("Pesquisar") { _, _ ->
                val q = input.text.toString().trim()
                if (q.isNotEmpty()) {
                    onResultado("Pesquisando '$q'...")
                    scope.launch(Dispatchers.IO) {
                        val resp = GoogleUniversalAssistantTools.pesquisarNaWebAoVivo(context, q)
                        withContext(Dispatchers.Main) { onResultado(resp) }
                    }
                }
            }
            .setNegativeButton("Cancelar", null).show()
    }
}
