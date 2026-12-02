package com.seuprojeto.copilot.ui.design

import android.app.AlertDialog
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
import android.widget.ProgressBar
import android.widget.TextView
import com.seuprojeto.copilot.MiniChartView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.lang.ref.WeakReference
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*
import java.util.TimeZone

object Mt5ProfitMarketSuiteBuilder {

    private const val PREFS_MERCADO = "copilot_prefs"
    private const val KEY_ATIVO_FOCADO = "mercado_ativo_selecionado"

    private var timeframeAtual = "15m"
    private var formatoAtual = "Candles"
    private var categoriaAtiva = "Todos"
    private var termoBusca = ""

    private val moedasFiltro = mutableSetOf("USD", "EUR", "GBP", "JPY", "BRL")
    private var impactoFiltro = "TODOS"
    private var apenasHoje = false

    private var refTituloAtivo: WeakReference<TextView>? = null
    private var refPrecoBid: WeakReference<TextView>? = null
    private var refPrecoAsk: WeakReference<TextView>? = null
    private var refBarPressao: WeakReference<ProgressBar>? = null
    private var refTxtPressao: WeakReference<TextView>? = null
    private val celulasPrecoMap = mutableMapOf<String, Pair<WeakReference<TextView>, WeakReference<TextView>>>()

    private fun dp(context: Context, v: Int): Int = (v * context.resources.displayMetrics.density).toInt()

    fun obterAtivoFocado(context: Context, fallback: String = ""): String {
        val salvo = context.getSharedPreferences(PREFS_MERCADO, Context.MODE_PRIVATE)
            .getString(KEY_ATIVO_FOCADO, "")?.trim().orEmpty()
        return if (salvo.isNotEmpty()) salvo else fallback
    }

    fun salvarAtivoFocado(context: Context, simbolo: String) {
        val limpo = simbolo.trim().uppercase()
        if (limpo.isNotEmpty()) {
            context.getSharedPreferences(PREFS_MERCADO, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_ATIVO_FOCADO, limpo)
                .apply()
        }
    }

    /**
     * Atualiza apenas os valores numéricos na tela (chamado pelo pulso de 15s)
     * sem recriar views e sem resetar a posição do scroll.
     */
    fun atualizarValoresAoVivoSemScroll(context: Context, ativosAtualizados: List<AtivoGridLinha>) {
        val focado = obterAtivoFocado(context)
        for (item in ativosAtualizados) {
            val key = item.simbolo.trim().uppercase()
            celulasPrecoMap[key]?.let { (refP, refV) ->
                refP.get()?.text = item.precoFormatado
                refV.get()?.text = item.variacaoPct
                val alta = !item.variacaoPct.startsWith("-") && item.variacaoPct != "--"
                refV.get()?.setTextColor(
                    when {
                        item.variacaoPct == "--" -> Color.parseColor("#94A3B8")
                        alta -> Color.parseColor("#00E676")
                        else -> Color.parseColor("#FF5252")
                    }
                )
            }
            if (key.equals(focado, true)) {
                atualizarCabecalhoProfit(item)
            }
        }
    }

    private fun atualizarCabecalhoProfit(ativo: AtivoGridLinha) {
        refTituloAtivo?.get()?.text = "${ativo.simbolo} · $timeframeAtual (${ativo.variacaoPct})"
        refPrecoBid?.get()?.text = "VENDA (Sim)\\n${ativo.precoFormatado}"
        refPrecoAsk?.get()?.text = "COMPRA (Sim)\\n${ativo.precoFormatado}"

        val alta = !ativo.variacaoPct.startsWith("-") && ativo.variacaoPct != "--"
        val pctCompra = if (alta) 64 else 36
        refBarPressao?.get()?.progress = pctCompra
        refTxtPressao?.get()?.text = "Fluxo Profit: ${pctCompra}% Comprador · ${100 - pctCompra}% Vendedor"
    }

    fun construirPaginaMercadoMt5Profit(
        context: Context,
        scope: CoroutineScope,
        chartView: MiniChartView,
        ativosDinamicos: List<AtivoGridLinha>,
        ativosCustomSimbolos: Set<String>,
        onSelecionarAtivo: (String) -> Unit,
        onAdicionarAtivo: (String, String, String) -> Unit,
        onRemoverAtivo: (String) -> Unit,
        onTrocarTimeframe: (String) -> Unit,
        onTrocarFormato: (String) -> Unit,
        onAtualizarMercado: () -> Unit,
        onFeedbackStatus: (String) -> Unit
    ): LinearLayout {
        celulasPrecoMap.clear()

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 10), dp(context, 6), dp(context, 10), dp(context, 18))
        }

        val listaUnica = ativosDinamicos.distinctBy { it.simbolo.trim().uppercase() }
        val simbolo = obterAtivoFocado(context, listaUnica.firstOrNull()?.simbolo ?: "")
        val ativoAtual = listaUnica.firstOrNull { it.simbolo.equals(simbolo, true) } ?: listaUnica.firstOrNull()

        // =========================================================================
        // 1. TOPO ESTILO PROFIT MOBILE + METATRADER 5 (BOLETA ANALÍTICA + GRÁFICO)
        // =========================================================================
        val cardChart = criarCardDark(context, "#1E3A8A")

        val rowTopTools = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(context, 6))
        }

        val txtAtivoHead = TextView(context).apply {
            val s0 = ativoAtual?.simbolo ?: simbolo
            val v0 = ativoAtual?.variacaoPct ?: ""
            text = "$s0 · $timeframeAtual ($v0)"
            textSize = 12f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        refTituloAtivo = WeakReference(txtAtivoHead)

        fun pillAcao(rotulo: String, corHex: String, onClick: () -> Unit): TextView {
            return TextView(context).apply {
                text = rotulo
                textSize = 10f
                maxLines = 1
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setTextColor(Color.parseColor(corHex))
                setPadding(dp(context, 8), dp(context, 5), dp(context, 8), dp(context, 5))
                background = GradientDrawable().apply {
                    cornerRadius = dp(context, 6).toFloat()
                    setColor(Color.parseColor("#131C2E"))
                    setStroke(1, Color.parseColor("#253859"))
                }
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(dp(context, 4), 0, 0, 0) }
                setOnClickListener { onClick() }
            }
        }

        rowTopTools.addView(txtAtivoHead)
        rowTopTools.addView(pillAcao("Indicadores", "#00E5FF") {
            abrirHubUnicoIndicadoresProfit(context, chartView, onTrocarFormato)
        })
        rowTopTools.addView(pillAcao("Script", "#38BDF8") {
            IndicatorScriptEngine.abrirEditorScript(context) { msg ->
                chartView.postInvalidate()
                onFeedbackStatus(msg)
            }
        })
        rowTopTools.addView(pillAcao("Tema", "#CBD5E1") {
            val temas = TemaGraficoTv.values()
            TradingViewProWorkspaceEngine.temaAtual =
                temas[(temas.indexOf(TradingViewProWorkspaceEngine.temaAtual) + 1) % temas.size]
            chartView.postInvalidate()
        })
        rowTopTools.addView(pillAcao("⛶", "#00E676") {
            ChartFullscreenAndLiveNewsAddon.abrirGraficoEmTelaCheia(
                context = context,
                chartView = chartView,
                simboloAtual = obterAtivoFocado(context),
                onTrocarTimeframe = onTrocarTimeframe
            )
        })
        cardChart.addView(rowTopTools)

        val rowBoleta = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(context, 6))
        }

        val btnSellSim = TextView(context).apply {
            text = "VENDA (Sim)\\n${ativoAtual?.precoFormatado ?: "--"}"
            textSize = 10.5f
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(dp(context, 6), dp(context, 6), dp(context, 6), dp(context, 6))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 7).toFloat()
                setColor(Color.parseColor("#B91C1C"))
            }
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                abrirSimuladorRiscoPaperTrading(context, obterAtivoFocado(context), "VENDA (Simulado)", ativoAtual?.precoFormatado ?: "--")
            }
        }
        refPrecoBid = WeakReference(btnSellSim)

        val txtMeioBoleta = TextView(context).apply {
            text = "PAPER\\nDEMO"
            textSize = 9f
            gravity = Gravity.CENTER
            typeface = Typeface.MONOSPACE
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(dp(context, 8), 0, dp(context, 8), 0)
        }

        val btnBuySim = TextView(context).apply {
            text = "COMPRA (Sim)\\n${ativoAtual?.precoFormatado ?: "--"}"
            textSize = 10.5f
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(dp(context, 6), dp(context, 6), dp(context, 6), dp(context, 6))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 7).toFloat()
                setColor(Color.parseColor("#15803D"))
            }
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                abrirSimuladorRiscoPaperTrading(context, obterAtivoFocado(context), "COMPRA (Simulado)", ativoAtual?.precoFormatado ?: "--")
            }
        }
        refPrecoAsk = WeakReference(btnBuySim)

        rowBoleta.addView(btnSellSim)
        rowBoleta.addView(txtMeioBoleta)
        rowBoleta.addView(btnBuySim)
        cardChart.addView(rowBoleta)

        val rowTfs = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, dp(context, 6))
        }
        val tfViews = mutableListOf<TextView>()
        fun pintarTfs() {
            tfViews.forEach { tv ->
                val sel = tv.text.toString() == timeframeAtual
                tv.setTextColor(if (sel) Color.WHITE else Color.parseColor("#787B86"))
                tv.background = GradientDrawable().apply {
                    cornerRadius = dp(context, 5).toFloat()
                    setColor(if (sel) Color.parseColor("#2563EB") else Color.parseColor("#0F172A"))
                }
            }
        }
        for (tf in listOf("1m", "5m", "15m", "1H", "4H", "1D", "1S")) {
            val tv = TextView(context).apply {
                text = tf
                textSize = 10f
                gravity = Gravity.CENTER
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setPadding(dp(context, 4), dp(context, 5), dp(context, 4), dp(context, 5))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(2, 0, 2, 0) }
                setOnClickListener {
                    timeframeAtual = tf
                    pintarTfs()
                    onTrocarTimeframe(tf)
                    chartView.postInvalidate()
                }
            }
            tfViews.add(tv)
            rowTfs.addView(tv)
        }
        pintarTfs()
        cardChart.addView(rowTfs)

        chartView.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(context, 295)
        )
        cardChart.addView(chartView)

        val txtPressao = TextView(context).apply {
            text = "Fluxo Profit: 55% Comprador · 45% Vendedor"
            textSize = 9.5f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, dp(context, 6), 0, dp(context, 3))
        }
        val barPressao = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = 55
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 5))
        }
        refTxtPressao = WeakReference(txtPressao)
        refBarPressao = WeakReference(barPressao)
        ativoAtual?.let { atualizarCabecalhoProfit(it) }
        cardChart.addView(txtPressao)
        cardChart.addView(barPressao)
        root.addView(cardChart)

        // =========================================================================
        // 2. COTAÇÕES ESTILO METATRADER 5 (QUOTES + BUSCA + MODAL "+ ATIVO")
        // =========================================================================
        val cardQuotes = criarCardDark(context, "#1E3254")

        val rowHeadQuotes = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(context, 6))
        }
        val txtQuotesTitle = TextView(context).apply {
            text = "COTAÇÕES MT5 (${listaUnica.size})"
            textSize = 11.5f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val btnAddAtivo = TextView(context).apply {
            text = "+ Ativo"
            textSize = 10f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.parseColor("#04101C"))
            setPadding(dp(context, 10), dp(context, 5), dp(context, 10), dp(context, 5))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 6).toFloat()
                setColor(Color.parseColor("#00E676"))
            }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, 0, dp(context, 6), 0)
            }
            setOnClickListener { abrirModalNovoAtivo(context, onAdicionarAtivo) }
        }
        val btnRefreshQuotes = TextView(context).apply {
            text = "Atualizar"
            textSize = 10f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.parseColor("#00E5FF"))
            setPadding(dp(context, 10), dp(context, 5), dp(context, 10), dp(context, 5))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 6).toFloat()
                setColor(Color.parseColor("#132238"))
                setStroke(1, Color.parseColor("#254E7A"))
            }
            setOnClickListener { onAtualizarMercado() }
        }
        rowHeadQuotes.addView(txtQuotesTitle)
        rowHeadQuotes.addView(btnAddAtivo)
        rowHeadQuotes.addView(btnRefreshQuotes)
        cardQuotes.addView(rowHeadQuotes)

        val edtBusca = EditText(context).apply {
            hint = "Buscar símbodo no MetaTrader / Profit..."
            textSize = 11f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#64748B"))
            setPadding(dp(context, 10), dp(context, 7), dp(context, 10), dp(context, 7))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 7).toFloat()
                setColor(Color.parseColor("#0A101D"))
                setStroke(1, Color.parseColor("#1E3254"))
            }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, 0, 0, dp(context, 6))
            }
        }
        cardQuotes.addView(edtBusca)

        val cats = listOf("Todos") + listaUnica.map { it.categoria.uppercase() }.distinct()
        val scrollCats = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            setPadding(0, 0, 0, dp(context, 6))
            setFillViewport(true)
        }
        val rowCats = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        val catBtns = mutableListOf<TextView>()
        val tabelaQuotes = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }

        fun renderizarQuotes() {
            tabelaQuotes.removeAllViews()
            celulasPrecoMap.clear()
            val selecionadoAgora = obterAtivoFocado(context)
            tabelaQuotes.addView(LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(dp(context, 8), dp(context, 5), dp(context, 8), dp(context, 5))
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#132038"))
                    setStroke(1, Color.parseColor("#1E3254"))
                }
                addView(celulaTab(context, "SÍMODO", 1.20f, Gravity.START, Color.parseColor("#38BDF8"), bold = true))
                addView(celulaTab(context, "PREÇO", 1.00f, Gravity.END, Color.parseColor("#38BDF8"), bold = true))
                addView(celulaTab(context, "VAR %", 0.90f, Gravity.END, Color.parseColor("#38BDF8"), bold = true))
                addView(celulaTab(context, "STATUS", 0.90f, Gravity.END, Color.parseColor("#38BDF8"), bold = true))
            })
            val filtrados = listaUnica.filter { item ->
                val okCat = categoriaAtiva.equals("Todos", true) || item.categoria.equals(categoriaAtiva, true)
                val okBusca = termoBusca.isBlank() || item.simbolo.contains(termoBusca, true) || item.categoria.contains(termoBusca, true)
                okCat && okBusca
            }
            txtQuotesTitle.text = "COTAÇÕES MT5 (${filtrados.size}/${listaUnica.size})"
            filtrados.forEachIndexed { idx, item ->
                val isSel = item.simbolo.equals(selecionadoAgora, true)
                val alta = !item.variacaoPct.startsWith("-") && item.variacaoPct != "--"
                val corVar = when {
                    item.variacaoPct == "--" -> Color.parseColor("#94A3B8")
                    alta -> Color.parseColor("#00E676")
                    else -> Color.parseColor("#FF5252")
                }
                val ehCustom = ativosCustomSimbolos.contains(item.simbolo.uppercase())
                val tvPreco = celulaTab(context, item.precoFormatado, 1.00f, Gravity.END, Color.WHITE, mono = true)
                val tvVar = celulaTab(context, item.variacaoPct, 0.90f, Gravity.END, corVar, mono = true, bold = true)
                celulasPrecoMap[item.simbolo.uppercase()] = Pair(WeakReference(tvPreco), WeakReference(tvVar))
                val row = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    minimumHeight = dp(context, 34)
                    setPadding(dp(context, 8), dp(context, 4), dp(context, 8), dp(context, 4))
                    background = GradientDrawable().apply {
                        setColor(if (isSel) Color.parseColor("#13284A") else if (idx % 2 == 0) Color.parseColor("#0B1220") else Color.parseColor("#0F182B"))
                        setStroke(1, if (isSel) Color.parseColor("#00E5FF") else Color.parseColor("#1E3254"))
                    }
                    addView(celulaTab(context, item.simbolo, 1.20f, Gravity.START, if (isSel) Color.parseColor("#00E5FF") else Color.WHITE, bold = true))
                    addView(tvPreco)
                    addView(tvVar)
                    if (ehCustom) {
                        addView(TextView(context).apply {
                            text = "✕"
                            textSize = 11f
                            gravity = Gravity.END
                            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                            setTextColor(Color.parseColor("#FF5252"))
                            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.90f)
                            setOnClickListener { onRemoverAtivo(item.simbolo) }
                        })
                    } else {
                        addView(celulaTab(context, item.momentumSinal, 0.90f, Gravity.END, Color.parseColor("#38BDF8"), bold = true))
                    }
                    setOnClickListener {
                        salvarAtivoFocado(context, item.simbolo)
                        atualizarCabecalhoProfit(item)
                        renderizarQuotes()
                        onSelecionarAtivo(item.simbolo)
                    }
                }
                tabelaQuotes.addView(row)
            }
        }

        for (c in cats) {
            val tv = TextView(context).apply {
                text = c
                textSize = 9.5f
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setPadding(dp(context, 10), dp(context, 5), dp(context, 10), dp(context, 5))
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 0, dp(context, 4), 0)
                }
                setOnClickListener {
                    categoriaAtiva = c
                    catBtns.forEach { b ->
                        val s = b.text.toString().equals(categoriaAtiva, true)
                        b.setTextColor(if (s) Color.WHITE else Color.parseColor("#94A3B8"))
                        b.background = GradientDrawable().apply {
                            cornerRadius = dp(context, 6).toFloat()
                            setColor(if (s) Color.parseColor("#2563EB") else Color.parseColor("#0A101D"))
                        }
                    }
                    renderizarQuotes()
                }
            }
            catBtns.add(tv)
            rowCats.addView(tv)
        }
        scrollCats.addView(rowCats)
        catBtns.firstOrNull { it.text.toString().equals(categoriaAtiva, true) }?.performClick()
            ?: catBtns.firstOrNull()?.performClick()
        edtBusca.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                termoBusca = s?.toString()?.trim().orEmpty()
                renderizarQuotes()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        cardQuotes.addView(scrollCats)
        cardQuotes.addView(tabelaQuotes)
        root.addView(cardQuotes)

        // =========================================================================
        // 3. CALENDÁRIO ECONÔMICO (DIA + HORA EXATA RJ) & NOTÍCIAS FUNDIDOS
        // =========================================================================
        root.addView(criarCalendarioIntegradoCard(context, scope))
        root.addView(ChartFullscreenAndLiveNewsAddon.criarCardNoticiasTempoReal(context, scope))
        return root
    }

    private fun abrirHubUnicoIndicadoresProfit(
        context: Context,
        chartView: MiniChartView,
        onTrocarFormato: (String) -> Unit
    ) {
        val itens = arrayOf(
            "EMA 9 / EMA 21: ${if (TradingViewProWorkspaceEngine.isIndicadorAtivo("EMA_9")) "ATIVO" else "OFF"}",
            "EMA 200: ${if (TradingViewProWorkspaceEngine.isIndicadorAtivo("EMA_200")) "ATIVO" else "OFF"}",
            "Bandas de Bollinger (BB 20): ${if (TradingViewProWorkspaceEngine.isIndicadorAtivo("BB_20")) "ATIVO" else "OFF"}",
            "VWAP Intradiário: ${if (TradingViewProWorkspaceEngine.isIndicadorAtivo("VWAP")) "ATIVO" else "OFF"}",
            "Fibonacci Automático: ${if (ChartProAnalyticsOverlay.mostrarFibonacciAuto) "ATIVO" else "OFF"}",
            "Volume no Gráfico: ${if (TradingViewProWorkspaceEngine.isIndicadorAtivo("VOL")) "ATIVO" else "OFF"}",
            "Tipo de Gráfico ($formatoAtual → Alternar)",
            "Limpar Todos os Indicadores e Scripts"
        )
        AlertDialog.Builder(context)
            .setTitle("Indicadores & Ferramentas (Profit / MT5)")
            .setItems(itens) { _, idx ->
                when (idx) {
                    0 -> {
                        val v = !TradingViewProWorkspaceEngine.isIndicadorAtivo("EMA_9")
                        TradingViewProWorkspaceEngine.LISTA_INDICADORES.firstOrNull { it.id == "EMA_9" }?.ativo = v
                        TradingViewProWorkspaceEngine.LISTA_INDICADORES.firstOrNull { it.id == "EMA_21" }?.ativo = v
                        ChartProAnalyticsOverlay.mostrarEma9e21 = v
                    }
                    1 -> TradingViewProWorkspaceEngine.LISTA_INDICADORES.firstOrNull { it.id == "EMA_200" }?.ativo = !TradingViewProWorkspaceEngine.isIndicadorAtivo("EMA_200")
                    2 -> TradingViewProWorkspaceEngine.LISTA_INDICADORES.firstOrNull { it.id == "BB_20" }?.ativo = !TradingViewProWorkspaceEngine.isIndicadorAtivo("BB_20")
                    3 -> TradingViewProWorkspaceEngine.LISTA_INDICADORES.firstOrNull { it.id == "VWAP" }?.ativo = !TradingViewProWorkspaceEngine.isIndicadorAtivo("VWAP")
                    4 -> ChartProAnalyticsOverlay.mostrarFibonacciAuto = !ChartProAnalyticsOverlay.mostrarFibonacciAuto
                    5 -> TradingViewProWorkspaceEngine.LISTA_INDICADORES.firstOrNull { it.id == "VOL" }?.ativo = !TradingViewProWorkspaceEngine.isIndicadorAtivo("VOL")
                    6 -> {
                        val fmts = listOf("Candles", "Heikin", "Área", "Barras")
                        formatoAtual = fmts[(fmts.indexOf(formatoAtual) + 1) % fmts.size]
                        onTrocarFormato(formatoAtual)
                    }
                    7 -> {
                        listOf("EMA_9", "EMA_21", "EMA_200", "BB_20", "VWAP", "VOL").forEach {
                            TradingViewProWorkspaceEngine.LISTA_INDICADORES.firstOrNull { ind -> ind.id == it }?.ativo = false
                        }
                        ChartProAnalyticsOverlay.mostrarEma9e21 = false
                        ChartProAnalyticsOverlay.mostrarFibonacciAuto = false
                        IndicatorScriptEngine.limparTodosScripts()
                    }
                }
                chartView.postInvalidate()
            }
            .setNegativeButton("Fechar", null)
            .show()
    }

    private fun abrirSimuladorRiscoPaperTrading(context: Context, simbolo: String, lado: String, precoStr: String) {
        val box = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 16), dp(context, 10), dp(context, 16), dp(context, 6))
        }
        val edtStop = EditText(context).apply { hint = "Stop Loss (pontos/pips, ex: 150)" }
        val edtAlvo = EditText(context).apply { hint = "Take Profit (pontos/pips, ex: 300)" }
        box.addView(TextView(context).apply {
            text = "Ativo: $simbolo · Preço Ref: $precoStr\\nSimulação educacional (nenhuma ordem real é enviada)."
            textSize = 11f
            setPadding(0, 0, 0, dp(context, 8))
        })
        box.addView(edtStop)
        box.addView(edtAlvo)
        AlertDialog.Builder(context)
            .setTitle("Boleta Paper Trading · $lado")
            .setView(box)
            .setPositiveButton("Calcular Risco/Retorno") { _, _ ->
                val sl = edtStop.text.toString().toDoubleOrNull() ?: 100.0
                val tp = edtAlvo.text.toString().toDoubleOrNull() ?: 200.0
                val rr = if (sl > 0) "%.2f".format(tp / sl) else "0.00"
                AlertDialog.Builder(context)
                    .setTitle("Simulação $simbolo")
                    .setMessage("Operação: $lado\\nStop: ${sl.toInt()} pts · Alvo: ${tp.toInt()} pts\\nRelação Risco/Retorno: 1 : $rr")
                    .setPositiveButton("OK", null)
                    .show()
            }
            .setNegativeButton("Fechar", null)
            .show()
    }

    private fun abrirModalNovoAtivo(context: Context, onAdicionarAtivo: (String, String, String) -> Unit) {
        val box = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 16), dp(context, 10), dp(context, 16), dp(context, 6))
        }
        val edtS = EditText(context).apply { hint = "Símbodo (ex: SOLUSD, WIN, PETR4)" }
        val edtC = EditText(context).apply { hint = "Categoria (CRIPTO, FOREX, ÍNDICES)" }
        val edtY = EditText(context).apply { hint = "Ticker Yahoo opcional (ex: SOL-USD)" }
        box.addView(edtS)
        box.addView(edtC)
        box.addView(edtY)
        AlertDialog.Builder(context)
            .setTitle("Adicionar Ativo")
            .setView(box)
            .setPositiveButton("Salvar") { _, _ ->
                val s = edtS.text.toString().trim().uppercase()
                val c = edtC.text.toString().trim().uppercase().ifEmpty { "CUSTOM" }
                val y = edtY.text.toString().trim()
                if (s.isNotEmpty()) {
                    salvarAtivoFocado(context, s)
                    onAdicionarAtivo(s, c, y)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun criarCalendarioIntegradoCard(context: Context, scope: CoroutineScope): LinearLayout {
        val card = criarCardDark(context, "#1E3254")
        val rowHead = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(context, 6))
        }
        val txtTitle = TextView(context).apply {
            text = "CALENDÁRIO ECONÔMICO"
            textSize = 11.5f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val btnPeriodo = TextView(context).apply {
            text = "Semana"
            textSize = 10f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.parseColor("#00E5FF"))
            setPadding(dp(context, 8), dp(context, 4), dp(context, 8), dp(context, 4))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 6).toFloat()
                setColor(Color.parseColor("#132238"))
            }
        }
        val btnImp = TextView(context).apply {
            text = "Imp: TODOS"
            textSize = 10f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.parseColor("#FF9100"))
            setPadding(dp(context, 8), dp(context, 4), dp(context, 8), dp(context, 4))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 6).toFloat()
                setColor(Color.parseColor("#182032"))
            }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(dp(context, 4), 0, 0, 0)
            }
        }
        rowHead.addView(txtTitle)
        rowHead.addView(btnPeriodo)
        rowHead.addView(btnImp)
        card.addView(rowHead)

        val scrollMoedas = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            setPadding(0, 0, 0, dp(context, 6))
        }
        val rowMoedas = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        val listaContainer = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        var cacheEventos: List<EventoMacro3Em1> = emptyList()
        fun renderizarEventos() {
            listaContainer.removeAllViews()
            listaContainer.addView(LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(dp(context, 6), dp(context, 5), dp(context, 6), dp(context, 5))
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#132038"))
                    setStroke(1, Color.parseColor("#1E3254"))
                }
                addView(celulaTab(context, "DIA / HORA", 0.85f, Gravity.START, Color.parseColor("#38BDF8"), bold = true))
                addView(celulaTab(context, "MOEDA", 0.50f, Gravity.CENTER, Color.parseColor("#38BDF8"), bold = true))
                addView(celulaTab(context, "EVENTO", 1.75f, Gravity.START, Color.parseColor("#38BDF8"), bold = true))
                addView(celulaTab(context, "IMP", 0.50f, Gravity.END, Color.parseColor("#38BDF8"), bold = true))
            })
            val filtrados = cacheEventos.filter { ev ->
                (moedasFiltro.isEmpty() || moedasFiltro.contains(ev.moeda)) &&
                    (impactoFiltro == "TODOS" || ev.impacto == impactoFiltro) &&
                    (!apenasHoje || ev.ehHojeRj)
            }.take(15)
            txtTitle.text = "CALENDÁRIO (${filtrados.size})"
            filtrados.forEachIndexed { idx, ev ->
                val corImp = when (ev.impacto) {
                    "ALTO" -> Color.parseColor("#FF5252")
                    "MEDIO" -> Color.parseColor("#FF9100")
                    else -> Color.parseColor("#38BDF8")
                }
                val row = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(context, 6), dp(context, 5), dp(context, 6), dp(context, 5))
                    background = GradientDrawable().apply {
                        setColor(if (idx % 2 == 0) Color.parseColor("#0B1220") else Color.parseColor("#0F182B"))
                        setStroke(1, Color.parseColor("#1E3254"))
                    }
                    addView(celulaTab(context, ev.horaRj, 0.85f, Gravity.START, if (ev.ehHojeRj) Color.parseColor("#00E676") else Color.parseColor("#94A3B8"), mono = true, bold = ev.ehHojeRj))
                    addView(celulaTab(context, ev.moeda, 0.50f, Gravity.CENTER, Color.WHITE, bold = true))
                    val colEv = LinearLayout(context).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.75f)
                        addView(TextView(context).apply {
                            text = ev.titulo
                            textSize = 10.5f
                            setTextColor(Color.parseColor("#E2E8F0"))
                        })
                        if (ev.atual != "-" || ev.previsao != "-" || ev.anterior != "-") {
                            addView(TextView(context).apply {
                                text = "At: ${ev.atual} · Pr: ${ev.previsao} · An: ${ev.anterior}"
                                textSize = 9.5f
                                typeface = Typeface.MONOSPACE
                                setTextColor(Color.parseColor("#38BDF8"))
                            })
                        }
                    }
                    addView(colEv)
                    addView(celulaTab(context, ev.impacto, 0.50f, Gravity.END, corImp, bold = true))
                }
                listaContainer.addView(row)
            }
        }
        for (m in listOf("USD", "EUR", "GBP", "JPY", "BRL", "AUD", "CAD", "CHF", "NZD")) {
            val tv = TextView(context).apply {
                text = m
                textSize = 10f
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setPadding(dp(context, 8), dp(context, 4), dp(context, 8), dp(context, 4))
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 0, dp(context, 4), 0)
                }
                fun pintar() {
                    val on = moedasFiltro.contains(m)
                    setTextColor(if (on) Color.parseColor("#04101C") else Color.parseColor("#94A3B8"))
                    background = GradientDrawable().apply {
                        cornerRadius = dp(context, 6).toFloat()
                        setColor(if (on) Color.parseColor("#00E5FF") else Color.parseColor("#0A101D"))
                        setStroke(1, if (on) Color.parseColor("#00E5FF") else Color.parseColor("#1E3254"))
                    }
                }
                pintar()
                setOnClickListener {
                    if (moedasFiltro.contains(m)) moedasFiltro.remove(m) else moedasFiltro.add(m)
                    pintar()
                    renderizarEventos()
                }
            }
            rowMoedas.addView(tv)
        }
        scrollMoedas.addView(rowMoedas)
        card.addView(scrollMoedas)
        btnPeriodo.setOnClickListener {
            apenasHoje = !apenasHoje
            btnPeriodo.text = if (apenasHoje) "Hoje" else "Semana"
            renderizarEventos()
        }
        btnImp.setOnClickListener {
            impactoFiltro = when (impactoFiltro) {
                "TODOS" -> "ALTO"
                "ALTO" -> "MEDIO"
                else -> "TODOS"
            }
            btnImp.text = "Imp: $impactoFiltro"
            renderizarEventos()
        }
        card.addView(listaContainer)
        scope.launch(Dispatchers.IO) {
            cacheEventos = buscarFeedMacroCronologico()
            withContext(Dispatchers.Main) { renderizarEventos() }
        }
        return card
    }

    private fun buscarFeedMacroCronologico(): List<EventoMacro3Em1> {
        val tzRj = TimeZone.getTimeZone("America/Sao_Paulo")
        val localePt = Locale("pt", "BR")
        val fmtDiaChave = SimpleDateFormat("yyyy-MM-dd", localePt).apply { timeZone = tzRj }
        val fmtDiaSem = SimpleDateFormat("EEE dd/MM", localePt).apply { timeZone = tzRj }
        val fmtHora = SimpleDateFormat("HH:mm", localePt).apply { timeZone = tzRj }
        val hojeStr = fmtDiaChave.format(Date())
        val listaOrdenada = mutableListOf<Pair<Long, EventoMacro3Em1>>()
        try {
            val conn = (URL("faireconomy.media").openConnection() as HttpURLConnection).apply {
                setRequestProperty("User-Agent", "CopilotUltra3D/12.5")
                connectTimeout = 8_000
                readTimeout = 10_000
            }
            if (conn.responseCode == 200) {
                val arr = JSONArray(conn.inputStream.bufferedReader().use { it.readText() })
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val impRaw = obj.optString("impact", "").lowercase()
                    val imp = when {
                        impRaw.contains("high") -> "ALTO"
                        impRaw.contains("medium") -> "MEDIO"
                        else -> "BAIXO"
                    }
                    val dateIso = obj.optString("date", "")
                    val parsed = parseDataIso(dateIso)
                    val ts = parsed?.time ?: Long.MAX_VALUE
                    val (labelHora, ehHoje) = if (parsed != null) {
                        val diaStr = fmtDiaChave.format(parsed)
                        val isHoje = diaStr == hojeStr
                        val pref = if (isHoje) "HOJE" else fmtDiaSem.format(parsed).replace(".", "").replaceFirstChar { it.uppercase() }
                        Pair("$pref · ${fmtHora.format(parsed)}", isHoje)
                    } else {
                        Pair(dateIso.take(16).replace("T", " "), false)
                    }
                    val title = obj.optString("title", "").trim()
                    if (title.isNotEmpty()) {
                        listaOrdenada.add(
                            ts to EventoMacro3Em1(
                                horaRj = labelHora,
                                dataIso = dateIso,
                                ehHojeRj = ehHoje,
                                moeda = obj.optString("country", "USD").uppercase(),
                                impacto = imp,
                                titulo = title,
                                atual = obj.optString("actual", "").ifBlank { "-" },
                                previsao = obj.optString("forecast", "").ifBlank { "-" },
                                anterior = obj.optString("previous", "").ifBlank { "-" }
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {}
        listaOrdenada.sortBy { it.first }
        return listaOrdenada.map { it.second }
    }

    private fun parseDataIso(iso: String): Date? {
        for (fmt in listOf("yyyy-MM-dd'T'HH:mm:ssXXX", "yyyy-MM-dd'T'HH:mm:ssZ", "yyyy-MM-dd'T'HH:mm:ss'Z'")) {
            try {
                val sdf = SimpleDateFormat(fmt, Locale.US)
                if (fmt.endsWith("'Z'")) sdf.timeZone = TimeZone.getTimeZone("UTC")
                val d = sdf.parse(iso)
                if (d != null) return d
            } catch (_: Exception) {}
        }
        return null
    }

    private fun criarCardDark(context: Context, corBordaHex: String): LinearLayout {
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 10), dp(context, 9), dp(context, 10), dp(context, 9))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 12).toFloat()
                setColor(Color.parseColor("#0C1324"))
                setStroke(dp(context, 2), Color.parseColor(corBordaHex))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(context, 8)) }
        }
    }

    private fun celulaTab(
        context: Context,
        txt: String,
        peso: Float,
        grav: Int,
        cor: Int,
        mono: Boolean = false,
        bold: Boolean = false
    ): TextView {
        return TextView(context).apply {
            text = txt
            textSize = 10f
            gravity = grav
            setTextColor(cor)
            typeface = when {
                mono && bold -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                mono -> Typeface.MONOSPACE
                bold -> Typeface.create("sans-serif-medium", Typeface.BOLD)
                else -> Typeface.DEFAULT
            }
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, peso)
        }
    }
}