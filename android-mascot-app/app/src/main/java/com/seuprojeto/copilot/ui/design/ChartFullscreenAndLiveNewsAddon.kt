package com.seuprojeto.copilot.ui.design

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.SystemClock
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
import com.seuprojeto.copilot.automation.engine.InstitutionalOrderflowTerminalEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL

object ChartFullscreenAndLiveNewsAddon {

    private fun dp(context: Context, v: Int): Int = (v * context.resources.displayMetrics.density).toInt()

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

    /**
     * Tela cheia 100% dedicada apenas ao gráfico limpo (estilo MT5 / XM Global Mobile).
     */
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

        val mascoteEstavaVisivel = MascotOverlayService.instance != null
        runCatching { MascotOverlayService.instance?.atualizarVisibilidadePorAba(false) }

        chartView.modoTelaCheiaLimpa = true
        parentOriginal.removeView(chartView)

        val bgFundo = Color.parseColor("#060A12")
        val bgBarra = Color.parseColor("#0B111E")
        val bordaSutil = Color.parseColor("#182234")
        val cianoAtivo = Color.parseColor("#00E5FF")
        val verdeMt5 = Color.parseColor("#00C853")

        val dialog = Dialog(context, android.R.style.Theme_NoTitleBar_Fullscreen)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setCanceledOnTouchOutside(false)

        val root = FrameLayout(context).apply {
            setBackgroundColor(bgFundo)
            clipChildren = false
            clipToPadding = false
        }

        val main = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bgFundo)
            clipChildren = false
            clipToPadding = false
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val sys = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            main.setPadding(sys.left, sys.top, sys.right, sys.bottom)
            insets
        }

        fun aplicarEstiloPill(tv: TextView, corTexto: Int, corFundo: Int, bordaCor: Int = bordaSutil) {
            tv.setTextColor(corTexto)
            tv.background = GradientDrawable().apply {
                cornerRadius = dp(context, 5).toFloat()
                setColor(corFundo)
                setStroke(1, bordaCor)
            }
        }

        fun pill(rotulo: String, corTexto: Int, corFundo: Int, onClick: () -> Unit): TextView {
            return TextView(context).apply {
                text = rotulo
                textSize = 10.5f
                includeFontPadding = false
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                gravity = Gravity.CENTER
                minHeight = dp(context, 28)
                minWidth = dp(context, 30)
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setPadding(dp(context, 7), dp(context, 3), dp(context, 7), dp(context, 3))
                aplicarEstiloPill(this, corTexto, corFundo)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, dp(context, 4), 0) }
                isClickable = true
                isEnabled = true
                isFocusable = false
                setOnClickListener { runCatching { onClick() } }
            }
        }

        // 1. TOP BAR MINIMALISTA (estilo MT5/XM mobile) — só o essencial.
        val topBar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(bgBarra)
            setPadding(dp(context, 6), dp(context, 3), dp(context, 6), dp(context, 3))
            elevation = dp(context, 8).toFloat()
            descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        topBar.addView(pill("✕ Sair", Color.parseColor("#04101C"), verdeMt5) { dialog.dismiss() })

        var emPaisagem = context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val btnGirar = pill(if (emPaisagem) "Retrato" else "Girar", Color.WHITE, Color.parseColor("#1E3A8A")) {}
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
                .getString("tf_ativo", "1h") ?: "1h"
        )
        val rotuloInicial = chartView.rotuloTimeframeAtual().ifBlank {
            runCatching { MarketData.timeframe(tfInicialCanon).rotulo }.getOrDefault(tfInicialCanon)
        }
        val lblStatusTf = TextView(context).apply {
            text = "$simboloAtual · $rotuloInicial"
            textSize = 11f
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(cianoAtivo)
            setPadding(dp(context, 3), 0, dp(context, 6), 0)
        }
        topBar.addView(lblStatusTf)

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
        val tfs = listOf("1m", "3m", "5m", "10m", "15m", "30m", "1H", "2H", "4H", "12H", "1D", "1S", "1M")
        val tfButtons = LinkedHashMap<String, TextView>()
        for (tf in tfs) {
            val tfCanon = MarketData.timeframeIdCanonico(tf)
            val ativoInicial = (tfCanon == tfInicialCanon)
            val btnTf = pill(
                tf,
                if (ativoInicial) Color.parseColor("#04101C") else Color.parseColor("#CBD5E1"),
                if (ativoInicial) cianoAtivo else Color.parseColor("#111827")
            ) {
                tfButtons.forEach { (k, v) ->
                    if (k == tf) {
                        aplicarEstiloPill(v, Color.parseColor("#04101C"), cianoAtivo, Color.WHITE)
                    } else {
                        aplicarEstiloPill(v, Color.parseColor("#CBD5E1"), Color.parseColor("#111827"))
                    }
                }
                context.getSharedPreferences("copilot_setup_prefs", Context.MODE_PRIVATE)
                    .edit().putString("tf_ativo", tfCanon).apply()
                val seq = ++requisicaoTfSeq
                // Mostra o rótulo EXATO do botão (1m vs 1M) — sem uppercase que confunde minuto/mês.
                lblStatusTf.text = "$simboloAtual · $tf ⏳"
                runCatching { onTrocarTimeframe(tf) }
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
                            lblStatusTf.text = "$simboloAtual · $tf"
                        }
                        chartView.postInvalidate()
                        chartView.invalidate()
                    }
                }.start()
            }
            tfButtons[tf] = btnTf
            rowTf.addView(btnTf)
        }
        scrollTf.addView(rowTf)
        topBar.addView(scrollTf)

        // 2. FERRAMENTAS recolhidas por padrão (gráfico fica 100% limpo).
        val toolsScroll = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            isFocusable = false
            visibility = View.GONE
            setBackgroundColor(bgBarra)
            setPadding(dp(context, 6), dp(context, 3), dp(context, 6), dp(context, 3))
            descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        val rowTools = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        rowTools.addView(pill("Indicadores", Color.parseColor("#04101C"), cianoAtivo) { onAbrirIndicadores() })
        rowTools.addView(pill("Scripts", Color.parseColor("#04101C"), Color.parseColor("#38BDF8")) { onAbrirScripts() })
        rowTools.addView(pill("AUTO", verdeMt5, Color.parseColor("#111827")) {
            chartView.resetarParaTempoRealTradingView()
            chartView.postInvalidate(); chartView.invalidate()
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
                chartView.postInvalidate(); chartView.invalidate()
            })
        }
        rowTools.addView(pill("Desfazer", Color.parseColor("#FACC15"), Color.parseColor("#1E293B")) {
            ChartInteractiveDrawingToolsEngine.desfazerUltimoEstudo(simboloAtual)
            chartView.postInvalidate(); chartView.invalidate()
        })
        toolsScroll.addView(rowTools)

        // Painel rápido do Copilot dentro da tela cheia: scripts/setups/edição sem sair do gráfico.
        val painelCopilot = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            setBackgroundColor(bgBarra)
            setPadding(dp(context, 6), dp(context, 4), dp(context, 6), dp(context, 4))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(context, 4)) }
        }
        val lblFeedbackCopilot = TextView(context).apply {
            textSize = 9.5f
            setTextColor(Color.parseColor("#E2E8F0"))
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }
        fun feedbackCopilot(msg: String) {
            lblFeedbackCopilot.text = msg
            chartView.postInvalidate(); chartView.invalidate()
        }
        val edtCopilot = android.widget.EditText(context).apply {
            hint = "Copilot: ema(50) · bb(20) · sma(200) · hline(47800) · limpar"
            textSize = 11f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#64748B"))
            maxLines = 1
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val rowCopilotInput = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        rowCopilotInput.addView(edtCopilot)
        rowCopilotInput.addView(pill("Aplicar", Color.parseColor("#04101C"), cianoAtivo) {
            val txt = edtCopilot.text?.toString().orEmpty()
            if (txt.isBlank()) {
                feedbackCopilot("Digite um comando (ex: ema(50), bb(20), hline(47800)).")
            } else {
                val res = runCatching { ChartRealScriptEngine.compilarEAdicionarScript(context, txt) }
                    .getOrDefault("Erro ao aplicar o script.")
                feedbackCopilot(res)
            }
        })
        painelCopilot.addView(rowCopilotInput)
        val rowCopilotAcoes = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        rowCopilotAcoes.addView(pill("⚡ Setup Auto", Color.parseColor("#04101C"), verdeMt5) {
            val (hs, ls, cs) = chartView.obterCandlesAtuais()
            val res = runCatching { ChartInteractiveDrawingToolsEngine.criarSetupAutomatico(simboloAtual, hs, ls, cs) }
                .getOrDefault("Sem candles para gerar o setup.")
            feedbackCopilot(res)
        })
        rowCopilotAcoes.addView(pill("Cor", cianoAtivo, Color.parseColor("#111827")) {
            if (ChartInteractiveDrawingToolsEngine.obterEstudoSelecionado(simboloAtual) == null) feedbackCopilot("Toque numa linha para selecionar antes de editar.")
            else { ChartInteractiveDrawingToolsEngine.ciclarCorSelecionado(simboloAtual); feedbackCopilot("Cor alterada.") }
        })
        rowCopilotAcoes.addView(pill("Espessura", Color.parseColor("#E2E8F0"), Color.parseColor("#111827")) {
            if (ChartInteractiveDrawingToolsEngine.obterEstudoSelecionado(simboloAtual) == null) feedbackCopilot("Toque numa linha para selecionar antes de editar.")
            else { ChartInteractiveDrawingToolsEngine.alternarEspessuraEstudoSelecionado(simboloAtual); feedbackCopilot("Espessura alternada.") }
        })
        rowCopilotAcoes.addView(pill("Preço Exato", Color.parseColor("#FACC15"), Color.parseColor("#1E293B")) {
            if (ChartInteractiveDrawingToolsEngine.obterEstudoSelecionado(simboloAtual) == null) feedbackCopilot("Toque numa linha para selecionar antes de editar.")
            else ChartInteractiveDrawingToolsEngine.abrirEditorPrecoExato(context, simboloAtual) { feedbackCopilot("Preço atualizado.") }
        })
        rowCopilotAcoes.addView(pill("Duplicar", Color.parseColor("#38BDF8"), Color.parseColor("#111827")) {
            if (ChartInteractiveDrawingToolsEngine.obterEstudoSelecionado(simboloAtual) == null) feedbackCopilot("Toque numa linha para selecionar antes de editar.")
            else if (ChartInteractiveDrawingToolsEngine.clonarEstudoSelecionado(simboloAtual, 0.0)) feedbackCopilot("Linha duplicada.")
        })
        rowCopilotAcoes.addView(pill("Excluir", Color.WHITE, Color.parseColor("#DC2626")) {
            if (ChartInteractiveDrawingToolsEngine.excluirEstudoSelecionado(simboloAtual)) feedbackCopilot("Linha excluída.")
            else feedbackCopilot("Nenhuma linha selecionada.")
        })
        rowCopilotAcoes.addView(pill("Limpar", Color.parseColor("#FACC15"), Color.parseColor("#1E293B")) {
            ChartInteractiveDrawingToolsEngine.limparEstudosDoAtivo(simboloAtual)
            feedbackCopilot("Linhas do ativo limpas. Para remover scripts, use 'limpar' no campo acima.")
        })
        val scrollAcoesCopilot = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            isFocusable = false
        }
        scrollAcoesCopilot.addView(rowCopilotAcoes)
        painelCopilot.addView(scrollAcoesCopilot)
        painelCopilot.addView(lblFeedbackCopilot)
        // Painel rápido do Copilot (criar scripts/setups/editar linhas) dentro da tela cheia.
        val copilotPanel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            setBackgroundColor(bgBarra)
            setPadding(dp(context, 6), dp(context, 4), dp(context, 6), dp(context, 4))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        val cmdRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val inputCmd = android.widget.EditText(context).apply {
            hint = "Ex: ema(50) / hline(47800) / limpar"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#94A3B8"))
            textSize = 12f
            setSingleLine(true)
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 6).toFloat()
                setColor(Color.parseColor("#111827"))
                setStroke(1, bordaSutil)
            }
            setPadding(dp(context, 8), dp(context, 6), dp(context, 8), dp(context, 6))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val btnAplicarCmd = pill("Aplicar", Color.parseColor("#04101C"), cianoAtivo) {
            val cmd = inputCmd.text?.toString().orEmpty().trim()
            if (cmd.isNotEmpty()) {
                if (cmd.equals("limpar", true)) {
                    runCatching { ChartRealScriptEngine.limparTodosScripts(context) }
                } else {
                    runCatching { ChartRealScriptEngine.compilarEAdicionarScript(context, cmd) }
                }
                chartView.postInvalidate(); chartView.invalidate()
            }
        }
        cmdRow.addView(inputCmd)
        cmdRow.addView(btnAplicarCmd)
        copilotPanel.addView(cmdRow)

        val quickRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(context, 4), 0, 0)
        }
        quickRow.addView(pill("⚡ Setup", Color.parseColor("#04101C"), verdeMt5) {
            val c = chartView.obterCandlesAtuais() // Triple(highs, lows, closes)
            val msg = ChartInteractiveDrawingToolsEngine.criarSetupAutomatico(simboloAtual, c.first, c.second, c.third)
            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
            chartView.postInvalidate(); chartView.invalidate()
        })
        quickRow.addView(pill("Cor", cianoAtivo, Color.parseColor("#111827")) { ChartInteractiveDrawingToolsEngine.ciclarCorSelecionado(simboloAtual); chartView.postInvalidate() })
        quickRow.addView(pill("Espessura", Color.WHITE, Color.parseColor("#111827")) { ChartInteractiveDrawingToolsEngine.alternarEspessuraEstudoSelecionado(simboloAtual); chartView.postInvalidate() })
        quickRow.addView(pill("Preço", Color.parseColor("#FACC15"), Color.parseColor("#111827")) { ChartInteractiveDrawingToolsEngine.abrirEditorPrecoExato(context, simboloAtual) { chartView.postInvalidate() } })
        quickRow.addView(pill("Duplicar", Color.parseColor("#38BDF8"), Color.parseColor("#111827")) { ChartInteractiveDrawingToolsEngine.clonarEstudoSelecionado(simboloAtual, 0.0); chartView.postInvalidate() })
        quickRow.addView(pill("Excluir", Color.WHITE, Color.parseColor("#DC2626")) { ChartInteractiveDrawingToolsEngine.excluirEstudoSelecionado(simboloAtual); chartView.postInvalidate() })
        copilotPanel.addView(quickRow)

        val btnCalor = pill("🔥 Calor", Color.parseColor("#FACC15"), Color.parseColor("#111827")) {
            chartView.modoTelaCheiaLimpa = !chartView.modoTelaCheiaLimpa
            chartView.postInvalidate(); chartView.invalidate()
        }
        topBar.addView(btnCalor)

        val btnCopilot = pill("🤖 IA", cianoAtivo, Color.parseColor("#111827")) {
            copilotPanel.visibility = if (copilotPanel.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }
        topBar.addView(btnCopilot)

        val btnToggleTools = pill("🛠", cianoAtivo, Color.parseColor("#111827")) {
            toolsScroll.visibility = if (toolsScroll.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }
        topBar.addView(btnToggleTools)
        // 3. ÁREA 100% GRÁFICO LIMPO (nada além do gráfico).
        val chartContainer = FrameLayout(context).apply {
            clipChildren = false
            clipToPadding = false
            setBackgroundColor(bgFundo)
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
        chartView.modoTelaCheiaLimpa = true
        val formatoAntes = TradingViewProFeaturesEngine.formatoAtual
        TradingViewProFeaturesEngine.formatoAtual = FormatoGraficoTv.CANDLES
        chartContainer.addView(chartView)

        main.addView(topBar)
        main.addView(copilotPanel)
        main.addView(toolsScroll)
        main.addView(chartContainer)
        root.addView(main)

        // Loop ao vivo dedicado (nunca congela na tela cheia).
        var ultimoRefreshCandlesMs = 0L
        val sync = object : Runnable {
            override fun run() {
                if (!dialog.isShowing) return
                val agora = SystemClock.elapsedRealtime()
                val tfAtivo = MarketData.timeframeIdCanonico(
                    context.getSharedPreferences("copilot_setup_prefs", Context.MODE_PRIVATE)
                        .getString("tf_ativo", "1h") ?: "1h"
                )
                val precisaCandles = (agora - ultimoRefreshCandlesMs) >= 5_000L
                if (precisaCandles) ultimoRefreshCandlesMs = agora

                // Tick imediato do mid real do DOM (sem rede) quando o stream está ativo.
                val mid = InstitutionalOrderflowTerminalEngine.precoMidDom
                if (mid > 0.0) runCatching { chartView.atualizarPrecoAoVivo(mid) }

                Thread {
                    val candles = if (precisaCandles) {
                        runCatching {
                            MarketData.fetchCandles(simboloAtual, tfAtivo, force = true, context = context.applicationContext)
                        }.getOrNull()?.takeIf { it.valido }
                            ?: runCatching {
                                MarketData.fetchCandles(simboloAtual, tfAtivo, force = false, context = context.applicationContext)
                            }.getOrNull()?.takeIf { it.valido }
                    } else null
                    val quote = if (candles == null && mid <= 0.0) {
                        val yahooSym = MarketData.UNIVERSO.values.flatten()
                            .firstOrNull { it.first.equals(simboloAtual, true) }?.second ?: simboloAtual
                        runCatching { MarketData.fetchQuoteCustom(simboloAtual, yahooSym) }.getOrNull()
                    } else null

                    chartView.post {
                        if (!dialog.isShowing) return@post
                        if (candles != null && candles.valido) {
                            val rotulo = runCatching { MarketData.timeframe(candles.timeframe).rotulo }
                                .getOrDefault(tfAtivo)
                            chartView.setCandles(
                                candles.open, candles.high, candles.low, candles.close,
                                candles.volume, candles.times, candles.fonte, rotulo
                            )
                            lblStatusTf.text = "$simboloAtual · $rotulo"
                        } else if (quote != null && quote.preco > 0.0) {
                            chartView.atualizarPrecoAoVivo(quote.preco)
                        }
                        chartView.postInvalidate()
                        chartView.invalidate()
                    }
                }.start()

                chartView.postDelayed(this, 1_000L)
            }
        }
        chartView.postDelayed(sync, 250L)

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
                    layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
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
            chartView.modoTelaCheiaLimpa = false
            TradingViewProFeaturesEngine.formatoAtual = formatoAntes
            chartView.modoTelaCheiaLimpa = false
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

