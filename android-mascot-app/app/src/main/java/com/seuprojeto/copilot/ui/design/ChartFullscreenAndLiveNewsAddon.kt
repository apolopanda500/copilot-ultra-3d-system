package com.seuprojeto.copilot.ui.design

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import android.widget.LinearLayout
import android.widget.TextView
import com.seuprojeto.copilot.MarketData
import com.seuprojeto.copilot.MiniChartView
import com.seuprojeto.copilot.automation.engine.AndroidExternalExecutionBridge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

data class NoticiaMercadoItem(val titulo: String, val fonte: String, val link: String, val dataHora: String = "")

object ChartFullscreenAndLiveNewsAddon {
    private fun dp(context: Context, v: Int): Int = (v * context.resources.displayMetrics.density).toInt()

    fun abrirGraficoEmTelaCheia(context: Context, chartView: MiniChartView, simboloAtual: String, onTrocarTimeframe: (String) -> Unit) {
        val parentOriginal = chartView.parent as? ViewGroup ?: return
        val indexOriginal = parentOriginal.indexOfChild(chartView)
        val paramsOriginais = chartView.layoutParams

        parentOriginal.removeView(chartView)

        val dialog = Dialog(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val fsRoot = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#060A13"))
            setPadding(dp(context, 8), dp(context, 8), dp(context, 8), dp(context, 8))
        }

        val topBar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(context, 8), dp(context, 6), dp(context, 8), dp(context, 8))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 10).toFloat()
                setColor(Color.parseColor("#0C1324"))
            }
        }
        topBar.addView(TextView(context).apply {
            text = "$simboloAtual · TELA CHEIA"
            textSize = 13f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })
        fun pill(rotulo: String, cor: Int, onClick: () -> Unit) = TextView(context).apply {
            text = rotulo; textSize = 10.5f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(cor)
            setPadding(dp(context, 8), dp(context, 5), dp(context, 8), dp(context, 5))
            background = GradientDrawable().apply { cornerRadius = dp(context, 6).toFloat(); setColor(Color.parseColor("#182032")); setStroke(1, Color.parseColor("#2A3958")) }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(dp(context, 4), 0, 0, 0) }
            setOnClickListener { onClick() }
        }
        topBar.addView(pill("fx", Color.parseColor("#38BDF8")) { TradingViewProWorkspaceEngine.abrirModalIndicadoresTv(context) { chartView.postInvalidate(); chartView.invalidate() } })
        topBar.addView(pill("Fibo", Color.parseColor("#FFD600")) { ChartProAnalyticsOverlay.mostrarFibonacciAuto = !ChartProAnalyticsOverlay.mostrarFibonacciAuto; chartView.postInvalidate(); chartView.invalidate() })
        topBar.addView(pill("Sair", Color.parseColor("#04101C")) { dialog.dismiss() })
        // fix: last pill had background override after creation above; rebuild Sair properly
        // (remove the last added and add clean)
        topBar.removeViewAt(topBar.childCount - 1)
        topBar.addView(TextView(context).apply {
            text = "Sair"
            textSize = 10.5f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.parseColor("#04101C"))
            setPadding(dp(context, 10), dp(context, 5), dp(context, 10), dp(context, 5))
            background = GradientDrawable().apply { cornerRadius = dp(context, 6).toFloat(); setColor(Color.parseColor("#00E5FF")) }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(dp(context, 6), 0, 0, 0) }
            setOnClickListener { dialog.dismiss() }
        })
        fsRoot.addView(topBar)

        val scrollTfs = android.widget.HorizontalScrollView(context).apply { isHorizontalScrollBarEnabled = false; setPadding(0, dp(context, 6), 0, dp(context, 6)) }
        val rowTfs = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        for (tf in MarketData.TIMEFRAMES) {
            rowTfs.addView(TextView(context).apply {
                text = tf.rotulo; textSize = 10.5f; gravity = Gravity.CENTER; maxLines = 1
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.parseColor("#CBD5E1"))
                setPadding(dp(context, 10), dp(context, 6), dp(context, 10), dp(context, 6))
                background = GradientDrawable().apply { cornerRadius = dp(context, 6).toFloat(); setColor(Color.parseColor("#131A2A")); setStroke(1, Color.parseColor("#1E3254")) }
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, dp(context, 4), 0) }
                setOnClickListener { onTrocarTimeframe(tf.id); chartView.postInvalidate(); chartView.invalidate() }
            })
        }
        scrollTfs.addView(rowTfs)
        fsRoot.addView(scrollTfs)

        chartView.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        fsRoot.addView(chartView)

        dialog.setOnDismissListener {
            try { (chartView.parent as? ViewGroup)?.removeView(chartView) } catch (_: Exception) {}
            chartView.layoutParams = paramsOriginais
            if (indexOriginal in 0..parentOriginal.childCount) parentOriginal.addView(chartView, indexOriginal)
            else parentOriginal.addView(chartView)
            chartView.postInvalidate(); chartView.invalidate()
        }
        dialog.setContentView(fsRoot)
        dialog.show()
    }

    fun criarCardNoticiasTempoReal(context: Context, scope: CoroutineScope): LinearLayout {
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 10), dp(context, 9), dp(context, 10), dp(context, 9))
            background = GradientDrawable().apply { cornerRadius = dp(context, 12).toFloat(); setColor(Color.parseColor("#0C1324")); setStroke(dp(context, 2), Color.parseColor("#1E3254")) }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, 0, dp(context, 8)) }
        }
        val header = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, 0, 0, dp(context, 4)) }
        header.addView(TextView(context).apply {
            text = "Notícias do Mercado"; textSize = 12f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })
        val txtAtualizado = TextView(context).apply { text = ""; textSize = 9f; setTextColor(Color.parseColor("#64748B")); setPadding(0, 0, dp(context, 8), 0) }
        val btn = TextView(context).apply {
            text = "Atualizar"; textSize = 10f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.parseColor("#00E5FF"))
            setPadding(dp(context, 8), dp(context, 4), dp(context, 8), dp(context, 4))
            background = GradientDrawable().apply { cornerRadius = dp(context, 6).toFloat(); setColor(Color.parseColor("#132038")) }
        }
        header.addView(txtAtualizado); header.addView(btn); card.addView(header)
        val lista = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }; card.addView(lista)

        fun carregar() {
            lista.removeAllViews()
            lista.addView(TextView(context).apply { text = "Buscando manchetes..."; textSize = 10.5f; setTextColor(Color.parseColor("#94A3B8")) })
            scope.launch(Dispatchers.IO) {
                val itens = buscarManchetesReaisEconomia()
                val agora = SimpleDateFormat("dd/MM HH:mm:ss", Locale("pt", "BR")).format(java.util.Date())
                withContext(Dispatchers.Main) {
                    txtAtualizado.text = "Atualizado: $agora"
                    lista.removeAllViews()
                    if (itens.isEmpty()) {
                        lista.addView(TextView(context).apply { text = "Sem manchetes no momento."; textSize = 10.5f; setTextColor(Color.parseColor("#94A3B8")) })
                    } else {
                        itens.take(8).forEachIndexed { idx, n ->
                            val row = LinearLayout(context).apply {
                                orientation = LinearLayout.VERTICAL
                                setPadding(dp(context, 8), dp(context, 6), dp(context, 8), dp(context, 6))
                                background = GradientDrawable().apply { setColor(if (idx % 2 == 0) Color.parseColor("#0B1220") else Color.parseColor("#0F182B")); setStroke(1, Color.parseColor("#1E3254")) }
                                addView(TextView(context).apply { text = n.titulo; textSize = 11f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.parseColor("#E2E8F0")) })
                                val meta = buildString {
                                    if (n.dataHora.isNotBlank()) append(n.dataHora)
                                    if (n.fonte.isNotBlank()) { if (isNotEmpty()) append(" • "); append(n.fonte) }
                                    append(" • Toque para ler")
                                }
                                addView(TextView(context).apply { text = meta; textSize = 9.5f; setTextColor(Color.parseColor("#38BDF8")); setPadding(0, dp(context, 2), 0, 0) })
                                setOnClickListener { if (n.link.startsWith("http")) AndroidExternalExecutionBridge.abrirNoNavegadorReal(context, n.link) }
                            }
                            lista.addView(row)
                        }
                    }
                }
            }
        }
        btn.setOnClickListener { carregar() }
        carregar()
        return card
    }

    private fun formatarDataHoraRss(raw: String): String {
        val entrada = raw.trim()
        if (entrada.isBlank()) return ""
        val formatos = listOf(
            "EEE, dd MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm:ss zzz",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd HH:mm:ss"
        )
        for (pat in formatos) {
            try {
                val sdf = SimpleDateFormat(pat, Locale.US)
                if (pat.contains("'Z'") && !pat.contains("X")) sdf.timeZone = TimeZone.getTimeZone("UTC")
                val dt = sdf.parse(entrada) ?: continue
                val out = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))
                out.timeZone = TimeZone.getDefault()
                return out.format(dt)
            } catch (_: Exception) {}
        }
        return entrada.take(16)
    }

    private fun buscarManchetesReaisEconomia(): List<NoticiaMercadoItem> {
        val lista = mutableListOf<NoticiaMercadoItem>()
        try {
            val url = URL("https://news.google.com/rss/search?q=economia+mercado+financeiro&hl=pt-BR&gl=BR&ceid=BR:pt-419")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                setRequestProperty("User-Agent", "CopilotUltra3D/12.3")
                connectTimeout = 8000; readTimeout = 10000
            }
            if (conn.responseCode == 200) {
                val xml = conn.inputStream.bufferedReader().use { it.readText() }
                val parser = XmlPullParserFactory.newInstance().newPullParser()
                parser.setInput(StringReader(xml))
                var dentro = false; var titulo = ""; var link = ""; var pubDate = ""
                var event = parser.eventType
                while (event != XmlPullParser.END_DOCUMENT && lista.size < 10) {
                    val tag = parser.name ?: ""
                    when (event) {
                        XmlPullParser.START_TAG -> {
                            if (tag == "item") dentro = true
                            else if (dentro && tag == "title") titulo = runCatching { parser.nextText().trim() }.getOrDefault("")
                            else if (dentro && tag == "link") link = runCatching { parser.nextText().trim() }.getOrDefault("")
                            else if (dentro && (tag == "pubDate" || tag == "published" || tag == "updated")) pubDate = runCatching { parser.nextText().trim() }.getOrDefault("")
                        }
                        XmlPullParser.END_TAG -> {
                            if (tag == "item") {
                                if (titulo.isNotEmpty() && link.isNotEmpty()) {
                                    val partes = titulo.split(" - ")
                                    val fonte = if (partes.size > 1) partes.last() else "Mercado & Economia"
                                    val tituloLimpo = if (partes.size > 1) partes.dropLast(1).joinToString(" - ").ifEmpty { titulo } else titulo
                                    lista.add(NoticiaMercadoItem(tituloLimpo, fonte, link, formatarDataHoraRss(pubDate)))
                                }
                                dentro = false; titulo = ""; link = ""; pubDate = ""
                            }
                        }
                    }
                    event = parser.next()
                }
            }
        } catch (_: Exception) {}
        return lista
    }
}
