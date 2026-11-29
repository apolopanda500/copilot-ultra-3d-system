package com.seuprojeto.copilot.ui.design

import android.app.Dialog
import android.content.Context
import android.graphics.*
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.Window
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

data class ScriptPlotadoGrafico(
    val nome: String,
    val tipoLinha: String,
    val periodo: Int,
    val nivelPreco: Float?,
    val corHex: String
)

object IndicatorScriptEngine {

    val scriptsAtivos = mutableListOf<ScriptPlotadoGrafico>()

    val TEMPLATES_PRONTOS = listOf(
        "EMA 9 / 21" to "ema(close,9)\nema(close,21)",
        "SMA 50" to "sma(close,50)",
        "Donchian 20" to "donchian(20)"
    )

    fun compilarEPlotarScript(context: Context, codigoRaw: String): String {
        val code = codigoRaw.trim()
        if (code.isEmpty()) return "Digite ou cole um script antes de aplicar."
        val low = code.lowercase()
        var adicionados = 0
        Regex("""ema\s*\(\s*close\s*,\s*(\d+)\s*\)""").findAll(low).forEachIndexed { idx, m ->
            val p = m.groupValues[1].toIntOrNull()?.coerceIn(2, 500) ?: 9
            scriptsAtivos.add(ScriptPlotadoGrafico("EMA($p)", "EMA", p, null, if (idx % 2 == 0) "#00E5FF" else "#FF9100"))
            adicionados++
        }
        Regex("""sma\s*\(\s*close\s*,\s*(\d+)\s*\)""").findAll(low).forEach { m ->
            val p = m.groupValues[1].toIntOrNull()?.coerceIn(2, 500) ?: 20
            scriptsAtivos.add(ScriptPlotadoGrafico("SMA($p)", "SMA", p, null, "#E040FB"))
            adicionados++
        }
        if (low.contains("donchian") || (low.contains("highest") && low.contains("lowest"))) {
            val p = Regex("""(\d+)""").find(low)?.value?.toIntOrNull()?.coerceIn(5, 200) ?: 20
            scriptsAtivos.add(ScriptPlotadoGrafico("Donchian($p)", "DONCHIAN", p, null, "#2962FF"))
            adicionados++
        }
        Regex("""hline\s*\(\s*([\d.]+)\s*\)""").findAll(low).forEach { m ->
            val preco = m.groupValues[1].toFloatOrNull()
            if (preco != null && preco > 0f) {
                scriptsAtivos.add(ScriptPlotadoGrafico("Nível $preco", "LINHA_FIXA", 1, preco, "#FFD600"))
                adicionados++
            }
        }
        if (adicionados == 0) {
            scriptsAtivos.add(ScriptPlotadoGrafico("Script Custom (SMA 14)", "SMA", 14, null, "#00E676"))
            adicionados = 1
        }
        return "Script aplicado no gráfico ($adicionados indicador(es))."
    }

    fun limparTodosScripts() { scriptsAtivos.clear() }

    fun desenharScriptsNoCanvas(
        canvas: Canvas, candles: List<CandleOhlcPonto>, larguraCandles: Float, alturaGrafico: Float,
        minPreco: Float, maxPreco: Float, passoX: Float, offsetX: Float
    ) {
        if (scriptsAtivos.isEmpty() || candles.size < 3 || maxPreco <= minPreco) return
        val range = maxPreco - minPreco
        fun precoParaY(p: Float): Float = alturaGrafico - ((p - minPreco) / range) * alturaGrafico
        for (sc in scriptsAtivos) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = try { Color.parseColor(sc.corHex) } catch (_: Exception) { Color.CYAN }
                style = Paint.Style.STROKE; strokeWidth = 2.4f
            }
            when (sc.tipoLinha) {
                "LINHA_FIXA" -> {
                    val y = precoParaY(sc.nivelPreco ?: continue)
                    if (y in 8f..(alturaGrafico - 8f)) {
                        paint.pathEffect = DashPathEffect(floatArrayOf(10f, 6f), 0f)
                        canvas.drawLine(0f, y, larguraCandles, y, paint)
                    }
                }
                "EMA" -> {
                    val k = 2f / (sc.periodo + 1f); var ema = candles.first().close; val path = Path(); var started = false
                    candles.forEachIndexed { idx, c -> ema = c.close * k + ema * (1f - k); val x = offsetX + idx * passoX; val y = precoParaY(ema)
                        if (x in -20f..(larguraCandles + 20f)) { if (!started) { path.moveTo(x, y); started = true } else path.lineTo(x, y) } }
                    if (started) canvas.drawPath(path, paint)
                }
                "SMA" -> {
                    val path = Path(); var started = false
                    for (i in candles.indices) { val ini = (i - sc.periodo + 1).coerceAtLeast(0); val media = candles.subList(ini, i + 1).map { it.close }.average().toFloat(); val x = offsetX + i * passoX; val y = precoParaY(media)
                        if (x in -20f..(larguraCandles + 20f)) { if (!started) { path.moveTo(x, y); started = true } else path.lineTo(x, y) } }
                    if (started) canvas.drawPath(path, paint)
                }
                "DONCHIAN" -> {
                    val pathSup = Path(); val pathInf = Path(); var started = false
                    for (i in candles.indices) { val ini = (i - sc.periodo + 1).coerceAtLeast(0); val slice = candles.subList(ini, i + 1); val sup = slice.maxOf { it.high }; val inf = slice.minOf { it.low }; val x = offsetX + i * passoX
                        if (x in -20f..(larguraCandles + 20f)) { if (!started) { pathSup.moveTo(x, precoParaY(sup)); pathInf.moveTo(x, precoParaY(inf)); started = true } else { pathSup.lineTo(x, precoParaY(sup)); pathInf.lineTo(x, precoParaY(inf)) } } }
                    if (started) { canvas.drawPath(pathSup, paint); canvas.drawPath(pathInf, paint) }
                }
            }
        }
    }

    fun abrirEditorScript(context: Context, onScriptAplicado: (String) -> Unit) {
        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val dp12 = (12 * context.resources.displayMetrics.density).toInt()
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp12, dp12, dp12, dp12)
            background = GradientDrawable().apply { cornerRadius = dp12.toFloat(); setColor(Color.parseColor("#131722")); setStroke(2, Color.parseColor("#2962FF")) }
        }
        card.addView(TextView(context).apply { text = "📜 Editor de Script Técnico"; textSize = 13.5f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.WHITE) })
        val editor = EditText(context).apply {
            setText(TEMPLATES_PRONTOS.first().second); textSize = 11.5f; typeface = Typeface.MONOSPACE
            setTextColor(Color.parseColor("#D1D4DC")); setBackgroundColor(Color.parseColor("#0B0E17")); setPadding(dp12, dp12, dp12, dp12); minLines = 5
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, dp12, 0, dp12) }
        }
        card.addView(editor)
        val rowTpl = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        for ((titulo, tpl) in TEMPLATES_PRONTOS) {
            rowTpl.addView(TextView(context).apply {
                text = titulo; textSize = 10.5f; gravity = Gravity.CENTER; setTextColor(Color.parseColor("#38BDF8"))
                setPadding(8, 6, 8, 6); background = GradientDrawable().apply { cornerRadius = 8f; setColor(Color.parseColor("#1E222D")) }
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(2, 0, 2, 0) }
                setOnClickListener { editor.setText(tpl) }
            })
        }
        card.addView(rowTpl)
        val rowAcoes = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, dp12, 0, 0) }
        fun btn(txt: String, color: Int, weight: Float, onClick: () -> Unit) = TextView(context).apply {
            text = txt; textSize = 11.5f; gravity = Gravity.CENTER; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.WHITE)
            setPadding(10, 10, 10, 10); background = GradientDrawable().apply { cornerRadius = 8f; setColor(color) }
            layoutParams = LinearLayout.LayoutParams(0, -2, weight).apply { setMargins(0, 0, 6, 0) }; setOnClickListener { onClick() }
        }
        rowAcoes.addView(btn("Aplicar", Color.parseColor("#2962FF"), 1.2f) { val msg = compilarEPlotarScript(context, editor.text.toString()); onScriptAplicado(msg); dialog.dismiss() })
        rowAcoes.addView(btn("Limpar", Color.parseColor("#7F1D1D"), 0.8f) { limparTodosScripts(); onScriptAplicado("Scripts removidos."); dialog.dismiss() })
        rowAcoes.addView(btn("✕", Color.parseColor("#1E222D"), 0.4f) { dialog.dismiss() })
        card.addView(rowAcoes)
        dialog.setContentView(card)
        dialog.window?.setLayout((context.resources.displayMetrics.widthPixels * 0.94).toInt(), -2)
        dialog.show()
    }
}
