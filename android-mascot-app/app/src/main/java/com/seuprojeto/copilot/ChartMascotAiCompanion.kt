package com.seuprojeto.copilot

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams
import android.view.View.OnTouchListener
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.seuprojeto.copilot.ui.design.ChartMascotSetupEngine
import kotlin.math.abs

/**
 * Companheiro do gráfico: mascote vivo dentro da área do candle (aba Mercado e Tela Cheia).
 *
 * O overlay não interfere nos gestos do gráfico: só consome toque dentro do próprio
 * cartão (mascote/bolha/chips). Ele apenas MONTA o cenário e enfileira o desenho no
 * MT5 — nenhuma ordem é enviada por aqui.
 */
class ChartMascotAiCompanion(
    context: Context,
    private val chart: MiniChartView
) : FrameLayout(context) {

    private val cartao = LinearLayout(context)
    private val avatar = MascotAvatarView(context)
    private val bolha = TextView(context)
    private val linhaChips = LinearLayout(context)
    private val btnSetup = chip("⚡ Setup", "#00E5FF")
    private val btnSimular = chip("▶ Simular", "#A855F7")
    private val btnMt5 = chip("MT5", "#F59E0B")
    private val btnLimpar = chip("✕", "#64748B")

    /** Dica discreta que fica junto do mascote quando o painel está fechado. */
    private val badgeDica = TextView(context)

    private var painelAberto = false
    private var setupAtual: SetupMascote? = null

    private fun dp(v: Float): Int = (v * resources.displayMetrics.density).toInt()

    init {
        setWillNotDraw(true)
        isClickable = false
        clipChildren = false
        clipToPadding = false

        cartao.orientation = LinearLayout.HORIZONTAL
        cartao.gravity = Gravity.CENTER_VERTICAL
        cartao.background = GradientDrawable().apply {
            cornerRadius = dp(14f).toFloat()
            setColor(Color.parseColor("#E60B1524"))
            setStroke(dp(1f), Color.parseColor("#4D00E5FF"))
        }
        cartao.setPadding(dp(5f), dp(5f), dp(5f), dp(5f))
        cartao.isClickable = true

        avatar.layoutParams = LinearLayout.LayoutParams(dp(46f), dp(46f))
        avatar.baseScale = 0.8f
        avatar.humor = "focado"
        avatar.contentDescription = "Mascote do gráfico. Toque para abrir o copiloto de setups."

        badgeDica.apply {
            text = "⚡ IA"
            textSize = 9f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#04101C"))
            background = GradientDrawable().apply {
                cornerRadius = dp(8f).toFloat()
                setColor(Color.parseColor("#00E5FF"))
            }
            setPadding(dp(6f), dp(3f), dp(6f), dp(3f))
        }

        val coluna = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4f), 0, dp(6f), 0)
            layoutParams = LinearLayout.LayoutParams(dp(200f), ViewGroup.LayoutParams.WRAP_CONTENT)
        }
        bolha.apply {
            text = dicaInicial()
            textSize = 10.5f
            setTextColor(Color.parseColor("#E2E8F0"))
            typeface = Typeface.DEFAULT
            maxWidth = dp(196f)
            maxLines = 5
            setLineSpacing(0f, 1.05f)
        }
        linhaChips.apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.START
            setPadding(0, dp(4f), 0, 0)
        }
        linhaChips.addView(btnSetup)
        linhaChips.addView(btnSimular)
        linhaChips.addView(btnMt5)
        linhaChips.addView(btnLimpar)
        coluna.addView(bolha)
        coluna.addView(linhaChips)

        // Ordem: painel (esquerda) -> dica -> mascote (direita, sempre visível).
        cartao.addView(coluna)
        cartao.addView(badgeDica)
        cartao.addView(avatar)
        val lpBadge = badgeDica.layoutParams as? LinearLayout.LayoutParams
        lpBadge?.setMargins(0, 0, dp(2f), 0)
        addView(cartao, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.BOTTOM or Gravity.START
            setMargins(dp(6f), dp(6f), dp(6f), dp(6f))
        })

        btnSetup.setOnClickListener { montarSetup() }
        btnSimular.setOnClickListener { simular() }
        btnMt5.setOnClickListener { aplicarNoMt5() }
        btnLimpar.setOnClickListener { limpar() }

        // Arrasto pelo mascote/bolha; chips continuam clicáveis normalmente.
        instalarArrasto(avatar)
        instalarArrasto(bolha)
        instalarArrasto(badgeDica)
        avatar.setOnClickListener { alternarPainel() }
        badgeDica.setOnClickListener { alternarPainel() }

        aplicarEstadoDoPainel()
    }

    private fun dicaInicial(): String =
        "Oi! Sou seu copiloto de gráfico. Toque em ⚡ Setup que eu leio EMA, RSI, volume e swing e monto o cenário."

    private fun aplicarEstadoDoPainel() {
        bolha.visibility = if (painelAberto) View.VISIBLE else View.GONE
        linhaChips.visibility = if (painelAberto) View.VISIBLE else View.GONE
        badgeDica.visibility = if (painelAberto) View.GONE else View.VISIBLE
        val lado = dp(if (painelAberto) 58f else 46f)
        avatar.layoutParams = LinearLayout.LayoutParams(lado, lado)
        if (painelAberto) avatar.falar(700L)
    }

    private fun chip(rotulo: String, corHex: String): TextView = TextView(context).apply {
        text = rotulo
        textSize = 9.5f
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setTextColor(Color.parseColor("#04101C"))
        background = GradientDrawable().apply {
            cornerRadius = dp(7f).toFloat()
            setColor(Color.parseColor(corHex))
        }
        setPadding(dp(7f), dp(3f), dp(7f), dp(3f))
        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        lp.setMargins(0, 0, dp(4f), 0)
        layoutParams = lp
    }

    private fun instalarArrasto(alvo: View) {
        alvo.setOnTouchListener(object : OnTouchListener {
            private var inicioX = 0f
            private var inicioY = 0f
            private var downRawX = 0f
            private var downRawY = 0f
            private var arrastando = false

            override fun onTouch(v: View, e: MotionEvent): Boolean {
                when (e.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        inicioX = cartao.translationX
                        inicioY = cartao.translationY
                        downRawX = e.rawX
                        downRawY = e.rawY
                        arrastando = false
                        cartao.animate().cancel()
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = e.rawX - downRawX
                        val dy = e.rawY - downRawY
                        if (abs(dx) > dp(6f) || abs(dy) > dp(6f)) arrastando = true
                        if (arrastando) moverCartao(inicioX + dx, inicioY + dy)
                        return true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        if (!arrastando) v.performClick()
                        return true
                    }
                }
                return false
            }
        })
    }

    private fun moverCartao(x: Float, y: Float) {
        val larguraPai = (parent as? View)?.width?.toFloat() ?: width.toFloat()
        val alturaPai = (parent as? View)?.height?.toFloat() ?: height.toFloat()
        val maxX = (larguraPai - cartao.width - dp(12f).toFloat()).coerceAtLeast(0f)
        val maxY = (alturaPai - cartao.height - dp(12f).toFloat()).coerceAtLeast(0f)
        cartao.translationX = x.coerceIn(-dp(4f).toFloat(), maxX)
        cartao.translationY = y.coerceIn(-dp(4f).toFloat(), maxY)
    }

    /** Ancora o cartão no canto escolhido (direita e vertical) sem bloquear o gráfico. */
    fun posicionarNoCanto(direita: Boolean, vertical: Int = Gravity.BOTTOM, deslocamentoYDp: Float = 0f) {
        (cartao.layoutParams as? LayoutParams)?.let { lp ->
            lp.gravity = vertical or if (direita) Gravity.END else Gravity.START
            cartao.layoutParams = lp
        }
        if (deslocamentoYDp != 0f) cartao.translationY = dp(deslocamentoYDp).toFloat()
    }

    private fun alternarPainel() {
        painelAberto = !painelAberto
        if (painelAberto && setupAtual == null) bolha.text = dicaInicial()
        aplicarEstadoDoPainel()
    }

    /** Abre o painel automaticamente quando há um resultado novo para mostrar. */
    private fun garantirPainelAberto() {
        if (!painelAberto) {
            painelAberto = true
            aplicarEstadoDoPainel()
        }
    }

    /** Lê o gráfico e monta um cenário real; devolve null se ainda não há candles suficientes. */
    fun montarSetup(): SetupMascote? {
        garantirPainelAberto()
        val series = chart.obterSnapshotParaIA()
        if (series == null || series.closes.size < 40) {
            bolha.text = "Ainda estou carregando os candles. Aguarde a conexão do gráfico."
            return null
        }
        val tf = runCatching { chart.rotuloTimeframeAtual() }.getOrDefault("")
        val setup = ChartMascotSetupEngine.montar(series, tf) ?: run {
            bolha.text = "Sem dados suficientes para um cenário confiável agora."
            return null
        }
        setupAtual = setup
        chart.aplicarSetupMascote(setup)
        avatar.dispararMovimento(com.seuprojeto.copilot.ui.design.MascotWeaponsAndMovesFX.MovimentoDivertido.POSE_HEROI)
        avatar.falar(1200L)
        bolha.text = resumo(setup)
        return setup
    }

    fun simular() {
        val setup = setupAtual ?: montarSetup() ?: return
        chart.iniciarSimulacaoMascote()
        bolha.text = buildString {
            append(if (setup.operavel) "Simulando ${setup.direcao} em ${setup.simbolo}." else "Simulando o cenário neutro.")
            append(" R:R ${fmt(setup.rr1)} no alvo 1 e ${fmt(setup.rr2)} no alvo 2.")
            append(" Nada é enviado ao mercado.")
        }
        avatar.humor = "animado"
        avatar.dispararMovimento(com.seuprojeto.copilot.ui.design.MascotWeaponsAndMovesFX.MovimentoDivertido.SALTO_ACROBATICO)
    }

    fun aplicarNoMt5() {
        val setup = setupAtual ?: montarSetup() ?: return
        bolha.text = "Enviando o cenário para o EA CopilotChartPainter no MT5..."
        Mt5ChartBridgeClient.enviarSetup(context, setup) { ok, msg ->
            bolha.text = if (ok) {
                "$msg. Abra o gráfico de ${setup.simbolo} no MT5 com o EA anexado."
            } else {
                "Não consegui enviar: $msg"
            }
            avatar.humor = if (ok) "feliz" else "neutro"
        }
    }

    fun limpar() {
        setupAtual = null
        chart.limparSetupMascote()
        Mt5ChartBridgeClient.limparGrafico(context, runCatching { chart.simboloAtual() }.getOrDefault("XAUUSD")) { _, _ -> }
        bolha.text = "Cenário limpo do gráfico e do MT5. Quando quiser, monto outro."
    }

    private fun resumo(s: SetupMascote): String = buildString {
        if (s.operavel) {
            append("${s.direcao} ${s.simbolo}: entrada ${fmt(s.entrada)} · stop ${fmt(s.stop)} · ")
            append("alvo1 ${fmt(s.alvo1)} (R:R ${fmt(s.rr1)}) · alvo2 ${fmt(s.alvo2)} (R:R ${fmt(s.rr2)}). ")
        } else {
            append("Sem gatilho em ${s.simbolo}: aguardar rompimento da faixa de decisão. ")
        }
        append("Confiança ${s.confianca}%.")
        s.confluencias.take(2).forEach { append("$it. ") }
        append("Toque em ▶ Simular ou MT5.")
    }

    private fun fmt(v: Double): String = String.format(java.util.Locale.US, "%.2f", v)
}
