package com.seuprojeto.copilot.ui.design

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.seuprojeto.copilot.MarketData
import com.seuprojeto.copilot.MascotOverlayService
import com.seuprojeto.copilot.MiniChartView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

object ChartFullscreenAndLiveNewsAddon {

    private fun dp(context: Context, v: Int): Int = (v * context.resources.displayMetrics.density).toInt()

    /** Card de notícias reais (RSS de economia) — com disconnect garantido. */
    fun criarCardNoticiasTempoReal(
        context: Context,
        scope: CoroutineScope
    ): LinearLayout {
        val tema = AppGlobalThemeEngine.obterTemaAtual(context)
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 10), dp(context, 9), dp(context, 10), dp(context, 9))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 12).toFloat()
                setColor(tema.bgCard())
                setStroke(dp(context, 2), tema.borderCard())
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(context, 8)) }
        }
        card.addView(TextView(context).apply {
            text = "Notícias do Mercado"
            textSize = 12f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(tema.textPrimary())
        })
        val lista = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        card.addView(lista)

        lista.addView(TextView(context).apply {
            text = "Buscando manchetes..."
            textSize = 10.5f
            setTextColor(tema.textSecondary())
        })

        scope.launch(Dispatchers.IO) {
            val itens = mutableListOf<Pair<String, String>>()
            val conn = runCatching {
                val url = URL("https://news.google.com/rss/search?q=economia+mercado+financeiro&hl=pt-BR&gl=BR&ceid=BR:pt-419")
                (url.openConnection() as HttpURLConnection).apply {
                    setRequestProperty("User-Agent", "CopilotUltra3D/13.0")
                    connectTimeout = 7_000
                    readTimeout = 9_000
                }
            }.getOrNull()

            if (conn != null) {
                try {
                    if (conn.responseCode == 200) {
                        val xml = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                        val parser = XmlPullParserFactory.newInstance().newPullParser()
                        parser.setInput(StringReader(xml))
                        var dentro = false
                        var titulo = ""
                        var link = ""
                        var ev = parser.eventType
                        while (ev != XmlPullParser.END_DOCUMENT && itens.size < 6) {
                            val tag = parser.name ?: ""
                            when (ev) {
                                XmlPullParser.START_TAG -> {
                                    if (tag == "item") dentro = true
                                    else if (dentro && tag == "title") titulo = runCatching { parser.nextText().trim() }.getOrDefault("")
                                    else if (dentro && tag == "link") link = runCatching { parser.nextText().trim() }.getOrDefault("")
                                }
                                XmlPullParser.END_TAG -> {
                                    if (tag == "item" && titulo.isNotBlank() && link.isNotBlank()) {
                                        itens.add(titulo to link)
                                        dentro = false
                                        titulo = ""
                                        link = ""
                                    }
                                }
                            }
                            ev = parser.next()
                        }
                    }
                } catch (_: Exception) {
                } finally {
                    runCatching { conn.disconnect() }
                }
            }

            withContext(Dispatchers.Main) {
                if (!card.isAttachedToWindow) return@withContext
                lista.removeAllViews()
                if (itens.isEmpty()) {
                    lista.addView(TextView(context).apply {
                        text = "Sem manchetes no momento (offline)."
                        textSize = 10.5f
                        setTextColor(tema.textSecondary())
                    })
                } else {
                    itens.forEach { (titulo, link) ->
                        lista.addView(TextView(context).apply {
                            text = com.seuprojeto.copilot.automation.engine.AutoLanguageDetectorAndTranslator
                                .traduzirAutomaticamenteParaPtBr(titulo)
                            textSize = 10.5f
                            setTextColor(tema.textPrimary())
                            setPadding(dp(context, 4), dp(context, 5), dp(context, 4), dp(context, 5))
                            setOnClickListener {
                                runCatching {
                                    com.seuprojeto.copilot.automation.engine.AndroidExternalExecutionBridge
                                        .abrirNoNavegadorReal(context, link)
                                }
                            }
                        })
                    }
                }
            }
        }
        return card
    }

    fun abrirGraficoEmTelaCheia(
        context: Context,
        chartView: MiniChartView,
        simboloAtual: String,
        onTrocarTimeframe: (String) -> Unit,
        onAbrirIndicadores: () -> Unit = {
            TradingViewProWorkspaceEngine.abrirModalIndicadoresTv(context) {
                chartView.postInvalidate(); chartView.invalidate()
            }
        },
        onAbrirScripts: () -> Unit = {
            ChartRealScriptEngine.abrirEditorDiretoNoGrafico(context) {
                chartView.postInvalidate(); chartView.invalidate()
            }
        },
        onSincronizarAoSair: () -> Unit = {}
    ) {
        val parentOriginal = chartView.parent as? ViewGroup ?: return
        val indexOriginal = parentOriginal.indexOfChild(chartView)
        val paramsOriginais = chartView.layoutParams
        val activity = context as? Activity
        val orientacaoOriginal = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

        // Oculta temporariamente o mascote flutuante enquanto o fullscreen estiver aberto
        // para que o WindowManager overlay nunca intercepte toques na barra superior.
        val mascoteEstavaVisivel = MascotOverlayService.instance != null
        runCatching { MascotOverlayService.instance?.atualizarVisibilidadePorAba(false) }

        parentOriginal.removeView(chartView)

        // Paleta do dashboard de referência (live Bitcoin 1H): fundo escuro, bordas suaves, ciano de destaque.
        val bgDashboard = Color.parseColor("#05080F")
        val bgBarra = Color.parseColor("#0A101D")
        val bordaPainel = Color.parseColor("#1E293B")
        val cianoLive = Color.parseColor("#00E5FF")
        val verdeBull = Color.parseColor("#00E676")

        val dialog = Dialog(context, android.R.style.Theme_NoTitleBar_Fullscreen)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setCanceledOnTouchOutside(false)

        val root = FrameLayout(context).apply {
            setBackgroundColor(bgDashboard)
            clipChildren = false
            clipToPadding = false
            isClickable = false
            isFocusable = false
        }

        // Tela cheia estilo live: margens externas mínimas (dp 2) para o gráfico ocupar ~100% da tela.
        val baseTopPad = dp(context, 2)
        val baseSidePad = dp(context, 2)
        val baseBottomPad = dp(context, 2)

        val main = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bgDashboard)
            clipChildren = false
            clipToPadding = false
            setPadding(baseSidePad, baseTopPad, baseSidePad, baseBottomPad)
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        // Zero recorte: aplica exatamente systemBars|displayCutout ao main (notch + gestos, Retrato e Paisagem).
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val sys = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            main.setPadding(
                baseSidePad + sys.left,
                baseTopPad + sys.top,
                baseSidePad + sys.right,
                baseBottomPad + sys.bottom
            )
            insets
        }

        fun aplicarEstiloPill(tv: TextView, corTexto: Int, corFundo: Int, bordaCor: Int = bordaPainel) {
            tv.setTextColor(corTexto)
            tv.background = GradientDrawable().apply {
                cornerRadius = dp(context, 6).toFloat()
                setColor(corFundo)
                setStroke(1, bordaCor)
            }
        }

        fun pill(rotulo: String, corTexto: Int, corFundo: Int, onClick: () -> Unit): TextView {
            return TextView(context).apply {
                text = rotulo
                textSize = 10.5f
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                gravity = Gravity.CENTER
                minHeight = dp(context, 30)
                minWidth = dp(context, 34)
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setPadding(dp(context, 8), dp(context, 4), dp(context, 8), dp(context, 4))
                aplicarEstiloPill(this, corTexto, corFundo)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, dp(context, 5), 0) }
                isClickable = true
                isEnabled = true
                isFocusable = false
                setOnClickListener {
                    runCatching { onClick() }.onFailure { e ->
                        runCatching {
                            com.seuprojeto.copilot.data.memory.CentralEventHub.registrar(
                                com.seuprojeto.copilot.data.memory.CategoriaEvento.SISTEMA,
                                "Botão gráfico",
                                e.message.orEmpty().take(120)
                            )
                        }
                    }
                }
            }
        }

        // 1. TOP BAR ESTILO LIVE DASHBOARD (Sair + Girar + Ativo/Timeframe + Multi-TF)
        val topBar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(bgBarra)
            setPadding(dp(context, 6), dp(context, 5), dp(context, 6), dp(context, 5))
            elevation = dp(context, 16).toFloat()
            descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(context, 4)) }
        }
        val btnSair = pill("✕ Sair", Color.parseColor("#04101C"), verdeBull) {
            dialog.dismiss()
        }
        topBar.addView(btnSair)

        var emPaisagem = false
        val btnGirar = pill("Girar", Color.WHITE, Color.parseColor("#1E3A8A")) {}
        btnGirar.setOnClickListener {
            emPaisagem = !emPaisagem
            activity?.requestedOrientation = if (emPaisagem) {
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
            btnGirar.text = if (emPaisagem) "Retrato" else "Girar"
            ViewCompat.requestApplyInsets(root)
        }
        topBar.addView(btnGirar)

        val tfInicialCanon = MarketData.timeframeIdCanonico(
            context.getSharedPreferences("copilot_setup_prefs", Context.MODE_PRIVATE)
                .getString("tf_ativo", "1d") ?: "1d"
        )
        val lblStatusTf = TextView(context).apply {
            text = "$simboloAtual · ${tfInicialCanon.uppercase(Locale.US)}"
            textSize = 10f
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(cianoLive)
            setPadding(dp(context, 4), 0, dp(context, 8), 0)
        }
        // lblStatusTf entra DEPOIS do scrollTf (fim da barra): libera o inicio p/ os TFs em retrato.

        val scrollTf = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            isFocusable = false
            descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val rowTf = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        var requisicaoTfSeq = 0
        // Timeframes da live (1m/3m/5m/15m/1H/4H...) + preservados 10m/2H/12H já existentes.
        // "1S" = semanal (rotulo 1S em MarketData) e "1M" = mensal, como antes.
        val tfs = listOf("1m", "3m", "5m", "10m", "15m", "30m", "1H", "2H", "4H", "12H", "1D", "1S", "1M")
        val tfButtons = LinkedHashMap<String, TextView>()
        var btnTfAtivo: TextView? = null
        for (tf in tfs) {
            val tfCanon = MarketData.timeframeIdCanonico(tf)
            val ativoInicial = (tfCanon == tfInicialCanon)
            val btnTf = pill(
                tf,
                if (ativoInicial) Color.parseColor("#04101C") else Color.parseColor("#CBD5E1"),
                if (ativoInicial) cianoLive else Color.parseColor("#111827")
            ) {
                tfButtons.forEach { (k, v) ->
                    if (k == tf) {
                        aplicarEstiloPill(v, Color.parseColor("#04101C"), cianoLive, Color.WHITE)
                    } else {
                        aplicarEstiloPill(v, Color.parseColor("#CBD5E1"), Color.parseColor("#111827"))
                    }
                }
                context.getSharedPreferences("copilot_setup_prefs", Context.MODE_PRIVATE)
                    .edit().putString("tf_ativo", tfCanon).apply()
                val seq = ++requisicaoTfSeq
                lblStatusTf.text = "$simboloAtual · $tf ⏳"
                runCatching { onTrocarTimeframe(tf) }

                // Busca os candles REAIS do novo timeframe e injeta direto no chartView da tela cheia.
                Thread {
                    val candles = runCatching {
                        MarketData.fetchCandles(
                            displaySymbol = simboloAtual,
                            timeframeId = tfCanon,
                            force = false,
                            context = context.applicationContext
                        )
                    }.getOrNull()
                    chartView.post {
                        if (!dialog.isShowing || seq != requisicaoTfSeq) return@post
                        if (candles != null && candles.valido) {
                            val rotulo = runCatching {
                                MarketData.timeframe(candles.timeframe).rotulo
                            }.getOrDefault(tf)
                            chartView.setCandles(
                                candles.open, candles.high, candles.low, candles.close,
                                candles.volume, candles.times, candles.fonte, rotulo
                            )
                            lblStatusTf.text = "$simboloAtual · $rotulo"
                        } else {
                            lblStatusTf.text = "$simboloAtual · $tf (sem dados)"
                        }
                        chartView.postInvalidate()
                        chartView.invalidate()
                    }
                }.start()
            }
            // Pills de TF compactas: em retrato (1080px) os principais (ate 1H/4H) ficam visiveis sem rolar.
            btnTf.textSize = 9.5f
            btnTf.setPadding(dp(context, 4), dp(context, 3), dp(context, 4), dp(context, 3))
            btnTf.minimumWidth = dp(context, 22)
            (btnTf.layoutParams as LinearLayout.LayoutParams).rightMargin = dp(context, 3)
            tfButtons[tf] = btnTf
            if (ativoInicial) btnTfAtivo = btnTf
            rowTf.addView(btnTf)
        }
        scrollTf.addView(rowTf)
        topBar.addView(scrollTf)
        topBar.addView(lblStatusTf)
        // Garante o TF ativo visivel na abertura (retrato): rola a fileira ate a pill ativa.
        scrollTf.post {
            val alvo = btnTfAtivo ?: return@post
            val x = (alvo.left - dp(context, 8)).coerceAtLeast(0)
            scrollTf.scrollTo(x, 0)
        }


        // 2. BARRA DE FERRAMENTAS & INDICADORES (compacta, sem sobrepor o canvas)
        // Recolhida por padrão: o gráfico ocupa 100% da altura; 🛠 na topBar expande sob demanda.
        val toolsScroll = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            isFocusable = false
            visibility = View.GONE
            setBackgroundColor(bgBarra)
            setPadding(dp(context, 6), dp(context, 4), dp(context, 6), dp(context, 4))
            descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(context, 4)) }
        }
        val rowTools = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        rowTools.addView(pill("Indicadores", Color.parseColor("#04101C"), cianoLive) {
            onAbrirIndicadores()
        })
        rowTools.addView(pill("Scripts", Color.parseColor("#04101C"), Color.parseColor("#38BDF8")) {
            onAbrirScripts()
        })
        rowTools.addView(pill("VPVR", Color.parseColor("#FACC15"), Color.parseColor("#1E293B")) {
            ProTradingChartAddons2026.mostrarVolumeProfile = !ProTradingChartAddons2026.mostrarVolumeProfile
            chartView.postInvalidate()
            chartView.invalidate()
        })
        rowTools.addView(pill("AUTO", verdeBull, Color.parseColor("#111827")) {
            chartView.resetarParaTempoRealTradingView()
            chartView.postInvalidate()
            chartView.invalidate()
        })
        val ferramentas = listOf(
            FerramentaEstudoGrafico.MIRA_OHLC to "Mira",
            FerramentaEstudoGrafico.LINHA_TENDENCIA to "Tendência",
            FerramentaEstudoGrafico.LINHA_HORIZONTAL to "Linha",
            FerramentaEstudoGrafico.RETANGULO_ZONA to "Caixa",
            FerramentaEstudoGrafico.FIBONACCI to "Fibo",
            FerramentaEstudoGrafico.CANAL_PARALELO to "Canal",
            FerramentaEstudoGrafico.REGUA to "Régua"
        )
        for ((f, nome) in ferramentas) {
            rowTools.addView(pill(nome, Color.parseColor("#E2E8F0"), Color.parseColor("#111827")) {
                ChartInteractiveDrawingToolsEngine.ferramentaAtiva = f
                chartView.postInvalidate()
                chartView.invalidate()
            })
        }
        rowTools.addView(pill("Desfazer", Color.parseColor("#FACC15"), Color.parseColor("#1E293B")) {
            ChartInteractiveDrawingToolsEngine.desfazerUltimoEstudo(simboloAtual)
            chartView.postInvalidate()
            chartView.invalidate()
        })
        toolsScroll.addView(rowTools)

        // Botão compacto que expande/recolhe a barra de ferramentas sob demanda.
        val btnToggleTools = pill("🛠", cianoLive, Color.parseColor("#111827")) {
            toolsScroll.visibility = if (toolsScroll.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }
        topBar.addView(btnToggleTools)

        // Barra de ferramentas recolhida por padrão (estilo live): o botão 🛠 expande quando o usuário desenha.
        toolsScroll.visibility = View.GONE
        val btnToggleTools = pill("🛠", Color.parseColor("#00E5FF"), Color.parseColor("#111827")) {
            toolsScroll.visibility = if (toolsScroll.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }
        topBar.addView(btnToggleTools)

        // 3. BARRA CONTEXTUAL DE EDIÇÃO DE ESTUDO SELECIONADO
        val barraEdicao = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(context, 6), dp(context, 4), dp(context, 6), dp(context, 4))
            setBackgroundColor(Color.argb(240, 10, 16, 29))
            visibility = View.GONE
        }
        fun atualizarBarraEdicao() {
            val sel = ChartInteractiveDrawingToolsEngine.obterEstudoSelecionado(simboloAtual)
            barraEdicao.visibility = if (sel != null) View.VISIBLE else View.GONE
        }
        barraEdicao.addView(pill("Cor", cianoLive, Color.parseColor("#1E293B")) {
            ChartInteractiveDrawingToolsEngine.ciclarCorSelecionado(simboloAtual)
            atualizarBarraEdicao(); chartView.postInvalidate(); chartView.invalidate()
        })
        barraEdicao.addView(pill("Espessura", Color.parseColor("#F1F5F9"), Color.parseColor("#1E293B")) {
            ChartInteractiveDrawingToolsEngine.alternarEspessuraEstudoSelecionado(simboloAtual)
            chartView.postInvalidate(); chartView.invalidate()
        })
        barraEdicao.addView(pill("Preço Exato", Color.parseColor("#FACC15"), Color.parseColor("#1E293B")) {
            ChartInteractiveDrawingToolsEngine.abrirEditorPrecoExato(context, simboloAtual) {
                chartView.postInvalidate(); chartView.invalidate()
            }
        })
        barraEdicao.addView(pill("Duplicar", Color.parseColor("#38BDF8"), Color.parseColor("#1E293B")) {
            ChartInteractiveDrawingToolsEngine.clonarEstudoSelecionado(simboloAtual, 0.0)
            chartView.postInvalidate(); chartView.invalidate()
        })
        barraEdicao.addView(pill("Excluir", Color.WHITE, Color.parseColor("#DC2626")) {
            ChartInteractiveDrawingToolsEngine.excluirEstudoSelecionado(simboloAtual)
            atualizarBarraEdicao(); chartView.postInvalidate(); chartView.invalidate()
        })
        barraEdicao.addView(pill("Limpar", Color.parseColor("#FACC15"), Color.parseColor("#1E293B")) {
            ChartInteractiveDrawingToolsEngine.limparEstudosDoAtivo(simboloAtual)
            atualizarBarraEdicao(); chartView.postInvalidate(); chartView.invalidate()
        })

        main.addView(topBar)
        main.addView(toolsScroll)
        main.addView(barraEdicao)

        // 4. ÁREA PRINCIPAL DO GRÁFICO (100% ENQUADRADA, ZERO RECORTE)
        val chartContainer = FrameLayout(context).apply {
            clipChildren = false
            clipToPadding = false
            background = GradientDrawable().apply {
                setColor(bgDashboard)
                setStroke(1, bordaPainel)
                cornerRadius = dp(context, 6).toFloat()
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        chartView.layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )
        chartView.elevation = 0f
        chartView.translationZ = 0f
        chartView.isClickable = true
        chartContainer.addView(chartView)
        main.addView(chartContainer)
        root.addView(main)

        val sync = object : Runnable {
            override fun run() {
                if (!dialog.isShowing) return
                atualizarBarraEdicao()
                chartView.postDelayed(this, 300L)
            }
        }
        chartView.postDelayed(sync, 300L)

        dialog.setContentView(root)
        dialog.window?.let { win ->
            WindowCompat.setDecorFitsSystemWindows(win, false)
            win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            win.setBackgroundDrawableResource(android.R.color.transparent)
            win.clearFlags(
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
            )
            win.addFlags(WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                win.attributes = win.attributes.apply {
                    layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                win.insetsController?.let { ctrl ->
                    ctrl.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                    ctrl.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                }
            } else {
                @Suppress("DEPRECATION")
                win.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    )
            }
        }
        dialog.setOnDismissListener {
            chartView.removeCallbacks(sync)
            chartView.parent?.requestDisallowInterceptTouchEvent(false)
            activity?.requestedOrientation = orientacaoOriginal
            (chartView.parent as? ViewGroup)?.removeView(chartView)
            chartView.layoutParams = paramsOriginais
            if (indexOriginal in 0..parentOriginal.childCount) {
                parentOriginal.addView(chartView, indexOriginal)
            } else {
                parentOriginal.addView(chartView)
            }
            chartView.postInvalidate()
            chartView.invalidate()
            if (mascoteEstavaVisivel) {
                runCatching { MascotOverlayService.instance?.atualizarVisibilidadePorAba(true) }
            }
            runCatching { onSincronizarAoSair() }
        }
        dialog.show()
        ViewCompat.requestApplyInsets(root)
    }
}
