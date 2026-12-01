package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import com.seuprojeto.copilot.MiniChartView
import com.seuprojeto.copilot.automation.engine.BrazilianTemporalChronosEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class EventoMacro3Em1(
    val horaRj: String,
    val dataIso: String,
    val ehHojeRj: Boolean,
    val moeda: String,
    val impacto: String,
    val titulo: String,
    val atual: String,
    val previsao: String,
    val anterior: String
)

object Mercado3Em1MasterSuiteBuilder {

    private var visaoAtiva3Em1 = "TUDO"
    private var timeframeAtual = "15m"
    private var formatoAtual = "Candles"
    private var categoriaAtivoAtual = "Todos"
    private var termoBuscaAtivo = ""
    private val moedasSelecionadas = mutableSetOf("USD", "EUR", "GBP", "JPY", "BRL")
    private var impactoSelecionado = "TODOS"
    private var apenasHojeCalendario = false

    private fun dp(context: Context, v: Int): Int = (v * context.resources.displayMetrics.density).toInt()

    fun construirAbaMercado3Em1(
        context: Context,
        scope: CoroutineScope,
        chartView: MiniChartView,
        ativosDinamicos: List<AtivoGridLinha>,
        ativosCustomSimbolos: Set<String>,
        simboloFocado: String,
        timeframeInicial: String,
        onSelecionarAtivo: (String) -> Unit,
        onAdicionarAtivo: (String, String, String) -> Unit,
        onRemoverAtivo: (String) -> Unit,
        onTrocarTimeframe: (String) -> Unit,
        onTrocarFormato: (String) -> Unit,
        onAtualizarMercado: () -> Unit,
        onFeedbackStatus: (String) -> Unit
    ): LinearLayout {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 10), dp(context, 6), dp(context, 10), dp(context, 18))
        }

        if (timeframeInicial.isNotBlank()) timeframeAtual = timeframeInicial
        val listaUnica = ativosDinamicos.distinctBy { it.simbolo.trim().uppercase() }
        val ativoFoco = listaUnica.firstOrNull { it.simbolo.equals(simboloFocado, true) } ?: listaUnica.firstOrNull()
        val snapRj = BrazilianTemporalChronosEngine.obterSnapshotTemporalAtual()
        val horaStr = snapRj.dataHoraFormatada.substringAfter(" ", snapRj.dataHoraFormatada)

        val rowTopNav = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(context, 8))
        }
        val modos3Em1 = listOf("TUDO" to "3 em 1", "GRAFICO" to "Gráfico", "ATIVOS" to "Ativos & Conv.", "CALENDARIO" to "Calendário")
        val navViews = mutableListOf<Pair<String, TextView>>()
        val secGrafico = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val secAtivos = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val secCalendario = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }

        fun aplicarVisibilidadeSecoes() {
            secGrafico.visibility = if (visaoAtiva3Em1 == "TUDO" || visaoAtiva3Em1 == "GRAFICO") LinearLayout.VISIBLE else LinearLayout.GONE
            secAtivos.visibility = if (visaoAtiva3Em1 == "TUDO" || visaoAtiva3Em1 == "ATIVOS") LinearLayout.VISIBLE else LinearLayout.GONE
            secCalendario.visibility = if (visaoAtiva3Em1 == "TUDO" || visaoAtiva3Em1 == "CALENDARIO") LinearLayout.VISIBLE else LinearLayout.GONE
            navViews.forEach { (id, tv) ->
                val sel = id == visaoAtiva3Em1
                tv.setTextColor(if (sel) Color.parseColor("#04101C") else Color.parseColor("#CBD5E1"))
                tv.background = GradientDrawable().apply {
                    cornerRadius = dp(context, 7).toFloat()
                    setColor(if (sel) Color.parseColor("#00E5FF") else Color.parseColor("#0C1324"))
                    setStroke(1, if (sel) Color.parseColor("#00E5FF") else Color.parseColor("#1E3254"))
                }
            }
        }

        for ((id, rotulo) in modos3Em1) {
            val tv = TextView(context).apply {
                text = rotulo; textSize = 9.5f; gravity = Gravity.CENTER; maxLines = 1
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setPadding(dp(context, 6), dp(context, 7), dp(context, 6), dp(context, 7))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(2, 0, 2, 0) }
                setOnClickListener { visaoAtiva3Em1 = id; aplicarVisibilidadeSecoes() }
            }
            navViews.add(id to tv); rowTopNav.addView(tv)
        }
        root.addView(rowTopNav)

        // ===== MÓDULO 1: GRÁFICO =====
        val cardGrafico = criarCard3Em1(context, "#2962FF")
        val txtTituloAtivo = TextView(context).apply {
            val s0 = ativoFoco?.simbolo ?: "ATIVO"
            val p0 = ativoFoco?.precoFormatado ?: ""
            text = "$s0 · $timeframeAtual  $p0"
            textSize = 12.5f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        fun criarPillGraf(rotulo: String, cor: Int, onClick: () -> Unit): TextView = TextView(context).apply {
            text = rotulo; textSize = 10f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(cor)
            setPadding(dp(context, 7), dp(context, 5), dp(context, 7), dp(context, 5))
            background = GradientDrawable().apply { cornerRadius = dp(context, 6).toFloat(); setColor(Color.parseColor("#182032")); setStroke(1, Color.parseColor("#2A3958")) }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(dp(context, 4), 0, 0, 0) }
            setOnClickListener { onClick() }
        }
        val rowHeadGraf = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, 0, 0, dp(context, 6)) }
        rowHeadGraf.addView(txtTituloAtivo)
        rowHeadGraf.addView(criarPillGraf("fx", Color.parseColor("#38BDF8")) { TradingViewProWorkspaceEngine.abrirModalIndicadoresTv(context) { chartView.postInvalidate() } })
        rowHeadGraf.addView(criarPillGraf("Script", Color.parseColor("#00E5FF")) { IndicatorScriptEngine.abrirEditorScript(context) { msg -> chartView.postInvalidate(); onFeedbackStatus(msg) } })
        rowHeadGraf.addView(criarPillGraf("Tema", Color.parseColor("#CBD5E1")) { val temas = TemaGraficoTv.values(); TradingViewProWorkspaceEngine.temaAtual = temas[(temas.indexOf(TradingViewProWorkspaceEngine.temaAtual) + 1) % temas.size]; chartView.postInvalidate() })
        rowHeadGraf.addView(criarPillGraf("⛶", Color.parseColor("#00E676")) { ChartFullscreenAndLiveNewsAddon.abrirGraficoEmTelaCheia(context, chartView, txtTituloAtivo.text.toString().substringBefore(" ·"), onTrocarTimeframe) })
        cardGrafico.addView(rowHeadGraf)

        val rowTfs = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 0, 0, dp(context, 6)) }
        val tfBtns = mutableListOf<TextView>()
        fun pintarTfs() { tfBtns.forEach { tv -> val sel = tv.text.toString() == timeframeAtual; tv.setTextColor(if (sel) Color.WHITE else Color.parseColor("#787B86")); tv.background = GradientDrawable().apply { cornerRadius = dp(context, 6).toFloat(); setColor(if (sel) Color.parseColor("#2962FF") else Color.parseColor("#131A2A")) } } }
        for (tf in listOf("1m", "5m", "15m", "1H", "4H", "1D", "1S")) {
            val tv = TextView(context).apply {
                text = tf; textSize = 10.5f; gravity = Gravity.CENTER; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setPadding(dp(context, 4), dp(context, 5), dp(context, 4), dp(context, 5))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(2, 0, 2, 0) }
                setOnClickListener { timeframeAtual = tf; pintarTfs(); onTrocarTimeframe(tf); chartView.postInvalidate() }
            }
            tfBtns.add(tv); rowTfs.addView(tv)
        }
        pintarTfs(); cardGrafico.addView(rowTfs)

        chartView.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 290)).apply { setMargins(0, 0, 0, dp(context, 6)) }
        cardGrafico.addView(chartView)

        val rowFerramentas = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        val toolsList = listOf(
            "Fibo" to { ChartProAnalyticsOverlay.mostrarFibonacciAuto = !ChartProAnalyticsOverlay.mostrarFibonacciAuto; chartView.postInvalidate() },
            "EMA 9/21" to {
                val novo = !ChartProAnalyticsOverlay.mostrarEma9e21
                ChartProAnalyticsOverlay.mostrarEma9e21 = novo
                runCatching {
                    com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.LISTA_INDICADORES.find { it.id == "EMA_9" }?.ativo = novo
                    com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.LISTA_INDICADORES.find { it.id == "EMA_21" }?.ativo = novo
                }
                chartView.postInvalidate()
            },
            "Volume" to {
                runCatching {
                    val ind = com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.LISTA_INDICADORES.find { it.id == "VOL" }
                    ind?.ativo = !(ind?.ativo ?: true)
                }
                chartView.postInvalidate()
            },
            "Estilo: $formatoAtual" to {
                val fmts = listOf("Candles", "Heikin", "Área", "Barras")
                formatoAtual = fmts[(fmts.indexOf(formatoAtual) + 1) % fmts.size]
                onTrocarFormato(formatoAtual); chartView.postInvalidate()
            },
            "Limpar" to {
                ChartProAnalyticsOverlay.mostrarFibonacciAuto = false
                ChartProAnalyticsOverlay.mostrarEma9e21 = false
                runCatching {
                    com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.LISTA_INDICADORES.find { it.id == "EMA_9" }?.ativo = false
                    com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.LISTA_INDICADORES.find { it.id == "EMA_21" }?.ativo = false
                    com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.LISTA_INDICADORES.find { it.id == "VOL" }?.ativo = false
                }
                IndicatorScriptEngine.limparTodosScripts(); chartView.postInvalidate()
            }
        )
        for ((lbl, fn) in toolsList) {
            rowFerramentas.addView(TextView(context).apply {
                text = lbl; textSize = 10.5f; gravity = Gravity.CENTER; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setTextColor(Color.parseColor("#CBD5E1")); setPadding(dp(context, 4), dp(context, 6), dp(context, 4), dp(context, 6))
                background = GradientDrawable().apply { cornerRadius = dp(context, 6).toFloat(); setColor(Color.parseColor("#131A2A")); setStroke(1, Color.parseColor("#233862")) }
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(2, 0, 2, 0) }
                setOnClickListener { fn(); if (lbl.startsWith("Estilo:")) text = "Estilo: $formatoAtual" }
            })
        }
        cardGrafico.addView(rowFerramentas)
        secGrafico.addView(cardGrafico); root.addView(secGrafico)

        // ===== MÓDULO 2: WATCHLIST + CONVERSOR =====
        val cardAtivos = criarCard3Em1(context, "#233862")
        val txtContagemAtivos = TextView(context).apply {
            text = "COTACOES AO VIVO (${listaUnica.size})"; textSize = 11.5f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val rowHeadAtivos = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, 0, 0, dp(context, 6)) }
        rowHeadAtivos.addView(txtContagemAtivos)
        rowHeadAtivos.addView(TextView(context).apply { text = "Atualizar"; textSize = 10.5f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.parseColor("#00E5FF")); setPadding(dp(context, 10), dp(context, 5), dp(context, 10), dp(context, 5)); background = GradientDrawable().apply { cornerRadius = dp(context, 6).toFloat(); setColor(Color.parseColor("#132238")); setStroke(1, Color.parseColor("#254E7A")) }; setOnClickListener { onAtualizarMercado() } })
        cardAtivos.addView(rowHeadAtivos)

        val edtBusca = EditText(context).apply {
            hint = "Pesquisar símbolo ou categoria..."; textSize = 11.5f; setTextColor(Color.WHITE); setHintTextColor(Color.parseColor("#64748B"))
            setPadding(dp(context, 10), dp(context, 7), dp(context, 10), dp(context, 7))
            background = GradientDrawable().apply { cornerRadius = dp(context, 7).toFloat(); setColor(Color.parseColor("#0A101D")); setStroke(1, Color.parseColor("#1E3254")) }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, 0, dp(context, 6)) }
        }
        cardAtivos.addView(edtBusca)

        val categorias = listOf("Todos") + listaUnica.map { it.categoria }.distinct()
        val rowCats = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 0, 0, dp(context, 6)) }
        val catBtns = mutableListOf<TextView>()
        val gradeAtivosContainer = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }

        fun renderizarPlanilhaAtivos() {
            gradeAtivosContainer.removeAllViews()
            val header = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; setPadding(dp(context, 8), dp(context, 5), dp(context, 8), dp(context, 5)); background = GradientDrawable().apply { setColor(Color.parseColor("#132038")); setStroke(1, Color.parseColor("#1E3254")) } }
            header.addView(celula3Em1(context, "ATIVO", 1.15f, Gravity.START, Color.parseColor("#38BDF8"), bold = true))
            header.addView(celula3Em1(context, "ÚLTIMO", 1.05f, Gravity.END, Color.parseColor("#38BDF8"), bold = true))
            header.addView(celula3Em1(context, "VAR 24H", 0.90f, Gravity.END, Color.parseColor("#38BDF8"), bold = true))
            header.addView(celula3Em1(context, "SINAL", 0.90f, Gravity.END, Color.parseColor("#38BDF8"), bold = true))
            gradeAtivosContainer.addView(header)
            val filtrados = listaUnica.filter { item ->
                val matchCat = categoriaAtivoAtual == "Todos" || item.categoria.equals(categoriaAtivoAtual, true)
                val matchBusca = termoBuscaAtivo.isBlank() || item.simbolo.contains(termoBuscaAtivo, true) || item.categoria.contains(termoBuscaAtivo, true)
                matchCat && matchBusca
            }.distinctBy { it.simbolo.uppercase() }
            txtContagemAtivos.text = "COTACOES (${filtrados.size}/${listaUnica.size})"
            if (filtrados.isEmpty()) {
                gradeAtivosContainer.addView(TextView(context).apply { text = "Nenhum ativo encontrado para '$termoBuscaAtivo'."; textSize = 10.5f; setTextColor(Color.parseColor("#94A3B8")); setPadding(dp(context, 8), dp(context, 8), dp(context, 8), dp(context, 8)) })
                return
            }
            filtrados.forEachIndexed { idx, item ->
                val v = item.variacaoPct.replace("%", "").replace(",", ".").trim().toDoubleOrNull() ?: 0.0
                val corVar = when { item.variacaoPct == "--" -> Color.parseColor("#94A3B8"); v > 0 -> Color.parseColor("#00E676"); v < 0 -> Color.parseColor("#FF5252"); else -> Color.parseColor("#94A3B8") }
                val ehCustom = ativosCustomSimbolos.contains(item.simbolo.uppercase())
                val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; minimumHeight = dp(context, 34); setPadding(dp(context, 8), dp(context, 4), dp(context, 8), dp(context, 4)); background = GradientDrawable().apply { setColor(if (idx % 2 == 0) Color.parseColor("#0B1220") else Color.parseColor("#0F182B")); setStroke(1, Color.parseColor("#1E3254")) } }
                row.addView(celula3Em1(context, item.simbolo, 1.15f, Gravity.START, Color.WHITE, bold = true))
                row.addView(celula3Em1(context, item.precoFormatado, 1.05f, Gravity.END, Color.parseColor("#E2E8F0"), mono = true))
                row.addView(celula3Em1(context, item.variacaoPct, 0.90f, Gravity.END, corVar, mono = true, bold = true))
                if (ehCustom) {
                    row.addView(TextView(context).apply { text = "✕"; textSize = 11f; gravity = Gravity.END; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.parseColor("#FF5252")); layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.90f); setOnClickListener { onRemoverAtivo(item.simbolo) } })
                } else {
                    row.addView(celula3Em1(context, item.momentumSinal, 0.90f, Gravity.END, Color.parseColor("#38BDF8"), bold = true))
                }
                row.setOnClickListener { txtTituloAtivo.text = "${item.simbolo} · $timeframeAtual  ${item.precoFormatado}"; onSelecionarAtivo(item.simbolo) }
                gradeAtivosContainer.addView(row)
            }
        }

        for (cat in categorias) {
            val tv = TextView(context).apply {
                text = cat; textSize = 9.5f; gravity = Gravity.CENTER; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setPadding(dp(context, 3), dp(context, 5), dp(context, 3), dp(context, 5))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(2, 0, 2, 0) }
                setOnClickListener { categoriaAtivoAtual = cat; catBtns.forEach { b -> val sel = b.text.toString().equals(categoriaAtivoAtual, true); b.setTextColor(if (sel) Color.WHITE else Color.parseColor("#94A3B8")); b.background = GradientDrawable().apply { cornerRadius = dp(context, 6).toFloat(); setColor(if (sel) Color.parseColor("#2962FF") else Color.parseColor("#0A101D")) } }; renderizarPlanilhaAtivos() }
            }
            catBtns.add(tv); rowCats.addView(tv)
        }
        catBtns.firstOrNull()?.performClick()
        edtBusca.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { termoBuscaAtivo = s?.toString()?.trim().orEmpty(); renderizarPlanilhaAtivos() }
            override fun afterTextChanged(s: Editable?) {}
        })
        cardAtivos.addView(rowCats); cardAtivos.addView(gradeAtivosContainer)

        val rowAdd = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, dp(context, 8), 0, 0) }
        val edtNovoSimb = miniInput3Em1(context, "Símbolo (ex: SOLUSD)")
        val edtYahooOpt = miniInput3Em1(context, "Yahoo (opcional)")
        val btnAdd = TextView(context).apply { text = "+ Add"; textSize = 10.5f; gravity = Gravity.CENTER; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.parseColor("#04101C")); setPadding(dp(context, 12), dp(context, 7), dp(context, 12), dp(context, 7)); background = GradientDrawable().apply { cornerRadius = dp(context, 6).toFloat(); setColor(Color.parseColor("#00E676")) }; setOnClickListener { val s = edtNovoSimb.text.toString().trim().uppercase(); val y = edtYahooOpt.text.toString().trim(); if (s.isNotEmpty()) { edtNovoSimb.setText(""); edtYahooOpt.setText(""); onAdicionarAtivo(s, "CRIPTO", y) } } }
        rowAdd.addView(edtNovoSimb); rowAdd.addView(edtYahooOpt); rowAdd.addView(btnAdd)
        cardAtivos.addView(rowAdd)
        secAtivos.addView(cardAtivos)
        secAtivos.addView(criarConversorMoedasCard(context))
        root.addView(secAtivos)

        // ===== MÓDULO 3: CALENDÁRIO + NOTÍCIAS =====
        secCalendario.addView(criarCalendarioForexStyleCard(context, scope))
        secCalendario.addView(ChartFullscreenAndLiveNewsAddon.criarCardNoticiasTempoReal(context, scope))
        root.addView(secCalendario)

        val cardLegal = criarCard3Em1(context, "#1E3254")
        cardLegal.addView(TextView(context).apply { text = "Aviso Informativo: dados de mercado, gráficos e calendário econômico são para fins informativos/educacionais. Sem recomendação de investimento e sem execução automática de ordens reais."; textSize = 10f; setTextColor(Color.parseColor("#94A3B8")) })
        root.addView(cardLegal)

        aplicarVisibilidadeSecoes()
        return root
    }

    private fun criarConversorMoedasCard(context: Context): LinearLayout {
        val card = criarCard3Em1(context, "#1E3254")
        card.addView(TextView(context).apply { text = "CONVERSOR INSTANTÂNEO"; textSize = 11.5f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.parseColor("#00E5FF")); setPadding(0, 0, 0, dp(context, 6)) })
        val rowConv = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        val edtValor = miniInput3Em1(context, "Valor (ex: 100)")
        val edtTaxa = miniInput3Em1(context, "Cotação (ex: 5.75)")
        val txtResultado = TextView(context).apply { text = "Informe valor e cotação para conversão direta."; textSize = 10.5f; typeface = Typeface.MONOSPACE; setTextColor(Color.parseColor("#94A3B8")); setPadding(0, dp(context, 6), 0, 0) }
        val btnCalc = TextView(context).apply { text = "Converter"; textSize = 10.5f; gravity = Gravity.CENTER; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.WHITE); setPadding(dp(context, 10), dp(context, 7), dp(context, 10), dp(context, 7)); background = GradientDrawable().apply { cornerRadius = dp(context, 6).toFloat(); setColor(Color.parseColor("#2962FF")) }; setOnClickListener { val v = edtValor.text.toString().replace(",", ".").toDoubleOrNull(); val t = edtTaxa.text.toString().replace(",", ".").toDoubleOrNull(); if (v != null && t != null && t > 0.0) { txtResultado.text = "✓ ${"%.2f".format(v)} × ${"%.4f".format(t)} = ${"%.2f".format(v * t)}  |  Inverso: ${"%.6f".format(v / t)}"; txtResultado.setTextColor(Color.parseColor("#00E676")) } else { txtResultado.text = "Informe valores numéricos válidos."; txtResultado.setTextColor(Color.parseColor("#FF5252")) } } }
        rowConv.addView(edtValor); rowConv.addView(edtTaxa); rowConv.addView(btnCalc)
        card.addView(rowConv); card.addView(txtResultado)
        return card
    }

    private fun criarCalendarioForexStyleCard(context: Context, scope: CoroutineScope): LinearLayout {
        val card = criarCard3Em1(context, "#1E3254")
        val rowHeader = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, 0, 0, dp(context, 6)) }
        val txtStatusCal = TextView(context).apply { text = "CALENDÁRIO ECONÔMICO"; textSize = 11.5f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.WHITE); layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) }
        val btnHojeSemana = TextView(context).apply { text = "Semana"; textSize = 10f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.parseColor("#00E5FF")); setPadding(dp(context, 8), dp(context, 4), dp(context, 8), dp(context, 4)); background = GradientDrawable().apply { cornerRadius = dp(context, 6).toFloat(); setColor(Color.parseColor("#132238")) } }
        val btnImpacto = TextView(context).apply { text = "Imp: TODOS"; textSize = 10f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.parseColor("#FF9100")); setPadding(dp(context, 8), dp(context, 4), dp(context, 8), dp(context, 4)); background = GradientDrawable().apply { cornerRadius = dp(context, 6).toFloat(); setColor(Color.parseColor("#182032")) }; layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(dp(context, 4), 0, 0, 0) } }
        rowHeader.addView(txtStatusCal); rowHeader.addView(btnHojeSemana); rowHeader.addView(btnImpacto); card.addView(rowHeader)

        val scrollMoedas = HorizontalScrollView(context).apply { isHorizontalScrollBarEnabled = false; setPadding(0, 0, 0, dp(context, 6)) }
        val rowMoedas = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        val todasMoedas = listOf("USD", "EUR", "GBP", "JPY", "BRL", "AUD", "CAD", "CHF", "NZD")
        val listaEventosContainer = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        var eventosCache = emptyList<EventoMacro3Em1>()

        fun renderizarEventosFiltrados() {
            listaEventosContainer.removeAllViews()
            val header = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; setPadding(dp(context, 6), dp(context, 5), dp(context, 6), dp(context, 5)); background = GradientDrawable().apply { setColor(Color.parseColor("#132038")); setStroke(1, Color.parseColor("#1E3254")) } }
            header.addView(celula3Em1(context, "HORA", 0.55f, Gravity.START, Color.parseColor("#38BDF8"), bold = true))
            header.addView(celula3Em1(context, "MOEDA", 0.55f, Gravity.CENTER, Color.parseColor("#38BDF8"), bold = true))
            header.addView(celula3Em1(context, "EVENTO & DADOS (AT/PR/AN)", 1.90f, Gravity.START, Color.parseColor("#38BDF8"), bold = true))
            header.addView(celula3Em1(context, "IMP", 0.55f, Gravity.END, Color.parseColor("#38BDF8"), bold = true))
            listaEventosContainer.addView(header)
            val filtrados = eventosCache.filter { ev -> (moedasSelecionadas.isEmpty() || moedasSelecionadas.contains(ev.moeda)) && (impactoSelecionado == "TODOS" || ev.impacto == impactoSelecionado) && (!apenasHojeCalendario || ev.ehHojeRj) }.take(15)
            txtStatusCal.text = "CALENDÁRIO ECONÔMICO (${filtrados.size} eventos)"
            if (filtrados.isEmpty()) { listaEventosContainer.addView(TextView(context).apply { text = "Nenhum evento para os filtros selecionados."; textSize = 10.5f; setTextColor(Color.parseColor("#94A3B8")); setPadding(dp(context, 8), dp(context, 8), dp(context, 8), dp(context, 8)) }); return }
            filtrados.forEachIndexed { idx, ev ->
                val corImp = when (ev.impacto) { "ALTO" -> Color.parseColor("#FF5252"); "MEDIO" -> Color.parseColor("#FF9100"); else -> Color.parseColor("#38BDF8") }
                val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(context, 6), dp(context, 5), dp(context, 6), dp(context, 5)); background = GradientDrawable().apply { setColor(if (idx % 2 == 0) Color.parseColor("#0B1220") else Color.parseColor("#0F182B")); setStroke(1, Color.parseColor("#1E3254")) } }
                row.addView(celula3Em1(context, ev.horaRj, 0.55f, Gravity.START, Color.parseColor("#94A3B8"), mono = true))
                row.addView(celula3Em1(context, ev.moeda, 0.55f, Gravity.CENTER, Color.WHITE, bold = true))
                val colEv = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.90f) }
                colEv.addView(TextView(context).apply { text = ev.titulo; textSize = 10.5f; setTextColor(Color.parseColor("#E2E8F0")) })
                if (ev.atual != "-" || ev.previsao != "-" || ev.anterior != "-") colEv.addView(TextView(context).apply { text = "At: ${ev.atual} · Pr: ${ev.previsao} · An: ${ev.anterior}"; textSize = 9.5f; typeface = Typeface.MONOSPACE; setTextColor(Color.parseColor("#38BDF8")) })
                row.addView(colEv)
                row.addView(celula3Em1(context, ev.impacto, 0.55f, Gravity.END, corImp, bold = true))
                listaEventosContainer.addView(row)
            }
        }

        for (m in todasMoedas) {
            val tvM = TextView(context).apply { text = m; textSize = 10f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setPadding(dp(context, 8), dp(context, 4), dp(context, 8), dp(context, 4)); layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, dp(context, 4), 0) } }
            fun pintarMoeda() { val ativa = moedasSelecionadas.contains(m); tvM.setTextColor(if (ativa) Color.parseColor("#04101C") else Color.parseColor("#94A3B8")); tvM.background = GradientDrawable().apply { cornerRadius = dp(context, 6).toFloat(); setColor(if (ativa) Color.parseColor("#00E5FF") else Color.parseColor("#0A101D")); setStroke(1, if (ativa) Color.parseColor("#00E5FF") else Color.parseColor("#1E3254")) } }
            pintarMoeda()
            tvM.setOnClickListener { if (moedasSelecionadas.contains(m)) moedasSelecionadas.remove(m) else moedasSelecionadas.add(m); pintarMoeda(); renderizarEventosFiltrados() }
            rowMoedas.addView(tvM)
        }
        scrollMoedas.addView(rowMoedas); card.addView(scrollMoedas)

        btnHojeSemana.setOnClickListener { apenasHojeCalendario = !apenasHojeCalendario; btnHojeSemana.text = if (apenasHojeCalendario) "Hoje" else "Semana"; renderizarEventosFiltrados() }
        btnImpacto.setOnClickListener { impactoSelecionado = when (impactoSelecionado) { "TODOS" -> "ALTO"; "ALTO" -> "MEDIO"; else -> "TODOS" }; btnImpacto.text = "Imp: $impactoSelecionado"; renderizarEventosFiltrados() }
        card.addView(listaEventosContainer)

        scope.launch(Dispatchers.IO) {
            eventosCache = buscarFeedMacroReal()
            withContext(Dispatchers.Main) { renderizarEventosFiltrados() }
        }
        return card
    }

    private fun buscarFeedMacroReal(): List<EventoMacro3Em1> {
        val out = mutableListOf<EventoMacro3Em1>()
        val fmtDataRj = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("America/Sao_Paulo") }
        val hojeRjStr = fmtDataRj.format(Date())
        try {
            val conn = (URL("https://nfs.faireconomy.media/ff_calendar_thisweek.json").openConnection() as HttpURLConnection).apply {
                setRequestProperty("User-Agent", "CopilotUltra3D/12.4"); connectTimeout = 8000; readTimeout = 10000
            }
            if (conn.responseCode == 200) {
                val arr = JSONArray(conn.inputStream.bufferedReader().use { it.readText() })
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val impRaw = obj.optString("impact", "").lowercase()
                    val impPt = when { impRaw.contains("high") -> "ALTO"; impRaw.contains("medium") -> "MEDIO"; else -> "BAIXO" }
                    val dateIso = obj.optString("date", "")
                    val (horaRj, dataDiaRj) = converterIsoParaRj(dateIso)
                    val title = obj.optString("title", "").trim()
                    if (title.isNotEmpty()) {
                        out.add(EventoMacro3Em1(horaRj, dateIso, dataDiaRj == hojeRjStr, obj.optString("country", "USD").uppercase(), impPt, title, obj.optString("actual", "").ifBlank { "-" }, obj.optString("forecast", "").ifBlank { "-" }, obj.optString("previous", "").ifBlank { "-" }))
                    }
                }
            }
        } catch (_: Exception) {}
        return out
    }

    private fun converterIsoParaRj(dateIso: String): Pair<String, String> {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US)
            val data = parser.parse(dateIso) ?: return Pair("--:--", "")
            val tzRj = TimeZone.getTimeZone("America/Sao_Paulo")
            Pair(SimpleDateFormat("HH:mm", Locale.US).apply { timeZone = tzRj }.format(data), SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tzRj }.format(data))
        } catch (_: Exception) { Pair(if (dateIso.contains("T")) dateIso.substringAfter("T").take(5) else "--:--", dateIso.take(10)) }
    }

    private fun criarCard3Em1(context: Context, corBordaHex: String): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL; setPadding(dp(context, 10), dp(context, 9), dp(context, 10), dp(context, 9))
        background = GradientDrawable().apply { cornerRadius = dp(context, 12).toFloat(); setColor(Color.parseColor("#0C1324")); setStroke(dp(context, 2), Color.parseColor(corBordaHex)) }
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, 0, dp(context, 8)) }
    }

    private fun celula3Em1(context: Context, txt: String, peso: Float, grav: Int, cor: Int, mono: Boolean = false, bold: Boolean = false): TextView = TextView(context).apply {
        text = txt; textSize = 10f; gravity = grav; setTextColor(cor)
        typeface = when { mono && bold -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD); mono -> Typeface.MONOSPACE; bold -> Typeface.create("sans-serif-medium", Typeface.BOLD); else -> Typeface.DEFAULT }
        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, peso)
    }

    private fun miniInput3Em1(context: Context, hintTxt: String): EditText = EditText(context).apply {
        hint = hintTxt; textSize = 10.5f; setTextColor(Color.WHITE); setHintTextColor(Color.parseColor("#64748B"))
        setPadding(dp(context, 8), dp(context, 6), dp(context, 8), dp(context, 6))
        background = GradientDrawable().apply { cornerRadius = dp(context, 6).toFloat(); setColor(Color.parseColor("#0A101D")); setStroke(1, Color.parseColor("#1E3254")) }
        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(0, 0, dp(context, 4), 0) }
    }
}
