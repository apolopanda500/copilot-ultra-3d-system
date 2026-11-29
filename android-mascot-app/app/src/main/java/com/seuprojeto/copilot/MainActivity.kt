/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Dashboard AAA 2026/2027 - 4 Abas)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */
package com.seuprojeto.copilot

import android.Manifest
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import okhttp3.Callback
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private var badgeAnexoView: TextView? = null

    private val seletorArquivoUniversalLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val anexo = com.seuprojeto.copilot.automation.engine.UniversalAttachmentAndAiBridge.importarUriSelecionada(this, uri)
            runOnUiThread {
                if (anexo != null) {
                    badgeAnexoView?.apply {
                        text = "📎 ${anexo.nomeArquivo}  ✕"
                        visibility = android.view.View.VISIBLE
                    }
                } else {
                    badgeAnexoView?.apply {
                        text = "⚠️ Falha ao importar anexo"
                        visibility = android.view.View.VISIBLE
                    }
                }
            }
        }
    }

    companion object {
        @Volatile
        private var instancia: MainActivity? = null

        /** A tela principal esta viva e pode executar comandos no Terminal real. */
        fun bridgeAtiva(): Boolean = instancia != null

        /** Traz o Terminal para frente (usado pelo mascote antes de tocar e digitar). */
        fun bridgeSelecionarTerminal(): Boolean {
            val a = instancia ?: return false
            a.runOnUiThread { try { a.selectTab(3) } catch (_: Exception) {} }
            return true
        }

        /** Seleciona qualquer aba por indice real (0=Nucleo 1=Arena 2=Mercado 3=Terminal 4=Ajustes). */
        fun bridgeSelecionarAba(index: Int): Boolean {
            val a = instancia ?: return false
            a.runOnUiThread { try { a.selectTab(index) } catch (_: Exception) {} }
            return true
        }

        /** Executa o comando pelo mesmo motor do botao Run (sem simular nada). */
        fun bridgeExecutarComando(cmd: String): Boolean {
            val a = instancia ?: return false
            val executor = a.executorTerminalBridge ?: return false
            a.runOnUiThread { try { executor(cmd) } catch (_: Exception) {} }
            return true
        }

        /** Saida atual do Terminal (para o mascote conferir o resultado real). */
        fun bridgeOutputTerminal(): String =
            try { instancia?.leitorOutputTerminal?.invoke().orEmpty() } catch (_: Exception) { "" }

        /** Devolve ao mascote o campo de comando para digitacao assistida. */
        fun bridgeCampoTerminal(): android.widget.EditText? = instancia?.campoTerminalBridge
    }

    private var executorTerminalBridge: ((String) -> Unit)? = null
    private var leitorOutputTerminal: (() -> String)? = null
    private var campoTerminalBridge: android.widget.EditText? = null

    // Mensagens tecnicas/genéricas do dashboard (escondidas por padrão).
    // Mude para true se quiser rever as telas de desenvolvimento.

    private var currentTab: Int = 0

    /** Reflow sem recriar a Activity: guarda a última orientação aplicada. */
    private var ultimaOrientacaoLandscape: Boolean? = null

    /** Guarda do último modo aplicado na aba Mercado (evita rebuild fantasma no toque). */
    private var ultimoModoMercado: String? = null
    /** Immersive é idempotente: reaplicar a cada toque/resume fazia a tela recortar. */
    private var immersiveAplicado = false

    /** Colunas da Arena — padrão compacto 4 (landscape também 4, tiles mais baixos). */
    private fun colunasArena(): Int = 4

    /** Altura do tile da Arena recalculada na rotação (paisagem mais baixa). */
    private fun alturaTileArena(): Int =
        if (resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE) 40 else 46

    private lateinit var tabInicio: ScrollView
    private lateinit var tabArena: android.view.View
    private lateinit var tabMercado: ScrollView
    private lateinit var tabAjustes: ScrollView
    private lateinit var tabTerminal: ScrollView

    private lateinit var tabBtnInicio: TextView
    private lateinit var tabBtnArena: TextView
    private lateinit var tabBtnMercado: TextView
    private lateinit var tabBtnAjustes: TextView
    private lateinit var tabBtnTerminal: TextView

    private lateinit var uiModePill: TextView
    private var ultimoCliqueModoUltraMs: Long = 0L
    private lateinit var txtMascotState: TextView
    private lateinit var txtHeroResumo: TextView
    private lateinit var txtStatusMascote: TextView
    private lateinit var txtStatusXp: TextView
    private lateinit var txtAppList: TextView
    private lateinit var txtTarefasStatus: TextView
    private var telaRefresher: Runnable? = null
    private var periodoMissoes: MissionPeriodo = MissionPeriodo.DIA


    /** Status bar sempre visível; barra de navegação pode minimizar (aparece por gesto). */
    private fun enableImmersiveFullscreen() {
        if (immersiveAplicado) return
        immersiveAplicado = true
        // Layout fullscreen SEM recortar conteudo sob as barras do sistema (nada escondido/cortado).
        WindowCompat.setDecorFitsSystemWindows(window, true)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.show(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        instancia = this
        enableImmersiveFullscreen()
        RealTimeSelfHealing.installGlobalCrashShield(this)
        CopilotSettings.init(this)
        // Abrir o app é intenção explícita do humano: libera o portão que o botão
        // "Parar" fechou. Ações na tela continuam exigindo opt-in nos Ajustes.
        try { com.seuprojeto.copilot.automation.engine.CopilotMasterStopController
            .marcarComoAtivoNovamente(this) } catch (_: Exception) {}
        try { com.seuprojeto.copilot.configuracoes.AutoBootstrapConfig.aplicarTudoAutomaticamente(this) } catch (_: Exception) {}
        try { com.seuprojeto.copilot.automation.engine.ZeroConfigAutoBootstrap.inicializarDeFabrica(this) } catch (_: Exception) {}
        HumanIdleWatcher.configure(packageName)

        // (xp_debug removida: sem atalhos de XP para terceiros — evolução é sempre por ações reais)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            androidx.core.content.ContextCompat.checkSelfPermission(
                this, android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            androidx.core.app.ActivityCompat.requestPermissions(
                this, arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101
            )
        }

        // Segurança padrão: sessão encerrada + conta existe + senha exigida → volta para o login
        if (AccountManager.accountExiste(this) && AccountManager.exigirSenha(this) && !AccountManager.sessaoAtiva(this)) {
            startActivity(Intent(this, LoginActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            })
            finish()
            return
        }

        // Onboarding: se o setup ainda nao foi concluido, redireciona
        val onboarded = getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE)
            .getBoolean("onboarding_completed", false)
        if (!onboarded || !Settings.canDrawOverlays(this)) {
            startActivity(Intent(this, OnboardingWizardActivity::class.java))
            finish()
            return
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(CopilotDesignSystem.COLOR_BG)
        }

        root.addView(buildTopAppBar())
        root.addView(android.view.View(this).apply {
            setBackgroundColor(Color.parseColor("#1E293B"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                CopilotDesignSystem.dp(this@MainActivity, 1)
            )
        })
        root.addView(buildTabContentContainer())
        root.addView(buildBottomNavBar())

        setContentView(root)

        // Segunda janela (split-screen) pode pedir para abrir direto no Terminal.
        try {
            val abaForcada = intent.getIntExtra("aba_inicial_forcada", -1)
            if (abaForcada in 0..4) selectTab(abaForcada)
        } catch (_: Exception) {}

        // Android 15 (targetSdk=35) força edge-to-edge: setDecorFitsSystemWindows é ignorado.
        // Sem este inset a barra de abas ficava DENTRO da nav bar do sistema e cada toque
        // abria "Recentes"/Home (a tela parecia recortar sozinha). Reserva o espaço real.
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val nav = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            val gestos = insets.getInsets(WindowInsetsCompat.Type.systemGestures())
            // statusBars: empurra o cabecalho "Copilot" para baixo do relogio/bateria; respeita nav inferior/lateral.
            val status = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(
                maxOf(nav.left, gestos.left, bars.left),
                maxOf(status.top, bars.top),
                maxOf(nav.right, gestos.right, bars.right),
                maxOf(nav.bottom, gestos.bottom, bars.bottom, ime.bottom)
            )
            insets
        }
        ViewCompat.requestApplyInsets(root)
        root.requestApplyInsets()

        // Sincroniza UI de todas as abas em tempo real (mascote, gesto, service, etc.)
        CopilotCoreState.registerModeListener { modo ->
            atualizarStatusPainel()
            // CORREÇÃO: reconstruir a aba Mercado a cada evento fazia a tela "recortar"
            // no toque (ScrollView trocada + scroll restaurado depois). Só reconstrói
            // quando o MODO muda de fato e a aba está visível.
            val idModo = modo.name
            if (idModo != ultimoModoMercado && ::tabMercado.isInitialized &&
                tabMercado.visibility == android.view.View.VISIBLE) {
                ultimoModoMercado = idModo
                try { recarregarAbaMercado() } catch (_: Exception) {}
            }
        }

        selectTab(0)
        agendarPrimeiraTarefaDoDia()
    }

    /**
     * Autonomia 24/7: uma vez por dia (após o login humano), abre o app de
     * tarefas instalado e inicia o turno. Só quando o usuário permitiu, a
     * acessibilidade está ligada e nada está rodando ainda.
     */
    private fun agendarPrimeiraTarefaDoDia() {
        if (!CopilotSettings.tarefasAuto) return
        if (!isAccessibilityEnabled()) return
        if (TarefasAutomaticas.emAndamento(this)) return
        val prefs = getSharedPreferences("copilot_tarefas_auto", Context.MODE_PRIVATE)
        val chave = "auto_${MissionEngine.hojeSP()}"
        if (prefs.getBoolean(chave, false)) return
        Handler(Looper.getMainLooper()).postDelayed({
            if (isFinishing || isDestroyed) return@postDelayed
            if (TarefasAutomaticas.emAndamento(this)) return@postDelayed
            val msg = TarefasAutomaticas.iniciar(this)
            val abriu = !msg.startsWith("Nenhum") && !msg.startsWith("O app") && !msg.startsWith("Não")
            if (abriu) {
                CicloTrabalho.iniciar(this, 0)
                prefs.edit().putBoolean(chave, true).apply()
                MascotOverlayService.instance?.showBubble("▶️ tarefas de hoje iniciadas")
            }
        }, 4000L)
    }

    override fun onDestroy() {
        if (instancia === this) {
            instancia = null
            executorTerminalBridge = null
            leitorOutputTerminal = null
            campoTerminalBridge = null
        }
        mercadoAutoRunnable?.let { Handler(Looper.getMainLooper()).removeCallbacks(it) }
        mercadoAutoRunnable = null
        telaRefresher?.let { Handler(Looper.getMainLooper()).removeCallbacks(it) }
        telaRefresher = null
        super.onDestroy()
        CopilotCoreState.unregisterModeListener()
    }

    override fun onResume() {
        super.onResume()
        enableImmersiveFullscreen()
        atualizarStatusPainel()
    }

    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        try {
            // Reflow suave SEM reiniciar a Activity: o terminal, o áudio e o serviço
            // do mascote permanecem exatamente onde estão (configChanges no Manifest).
            val isLandscape = newConfig.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
            val mudouOrientacao = ultimaOrientacaoLandscape != isLandscape
            ultimaOrientacaoLandscape = isLandscape

            // 1) Recalcula colunas/altura da Arena quando a orientação realmente muda.
            if (mudouOrientacao && ::tabArena.isInitialized && tabArena.visibility == android.view.View.VISIBLE) {
                recarregarAbaArena()
            }

            // 2) Gráfico: ajusta altura direto no layout, sem recriar o View (mantém candles/zoom).
            if (::tabMercado.isInitialized && tabMercado.visibility == android.view.View.VISIBLE) {
                val alturaDp = if (isLandscape) 150 else 220
                val alturaPx = CopilotDesignSystem.dp(this, alturaDp)
                (tabMercado as? android.view.ViewGroup)?.let { group ->
                    percorrerEAdjustarGrafico(group, alturaPx)
                }
            }

            // 3) Limites da janela do mascote acompanham a nova orientação sem parar áudio.
            try { MascotOverlayService.instance?.recalcularLimitesJanela() } catch (_: Exception) {}

            // Reavalia insets da nova orientação (uma vez) — sem recortar o conteúdo.
            immersiveAplicado = false
            findViewById<android.view.View>(android.R.id.content)?.requestLayout()
            window?.decorView?.post { enableImmersiveFullscreen() }
        } catch (_: Exception) {}
    }

    /** Ajusta somente a altura do MiniChartView recursivamente, preservando seus dados. */
    private fun percorrerEAdjustarGrafico(group: android.view.ViewGroup, alturaPx: Int) {
        for (i in 0 until group.childCount) {
            val filho = group.getChildAt(i)
            if (filho is com.seuprojeto.copilot.MiniChartView) {
                val lp = filho.layoutParams
                if (lp != null && lp.height != alturaPx) {
                    lp.height = alturaPx
                    filho.layoutParams = lp
                    filho.postInvalidateOnAnimation()
                }
            } else if (filho is android.view.ViewGroup) {
                percorrerEAdjustarGrafico(filho, alturaPx)
            }
        }
    }

    // =====================================================================
    // Top App Bar
    // =====================================================================
    private fun buildTopAppBar(): LinearLayout {
        // Cabeçalho enxuto de 44dp: selo + "Copilot" + status discreto.
        return try {
            com.seuprojeto.copilot.ui.design.CopilotProPolishSystem
                .criarCabecalhoSuperiorProfissional(this, statusOnline = true)
        } catch (_: Exception) {
            LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundColor(Color.parseColor("#070B14"))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    CopilotDesignSystem.dp(this@MainActivity, 44)
                )
            }
        }
    }

    // =====================================================================
    // Container das 4 abas + bottom nav bar
    // =====================================================================
    private fun buildTabContentContainer(): FrameLayout {
        val frame = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0
            ).apply { weight = 1f }
        }

        tabInicio = buildTabInicio()
        tabArena = buildTabArenaRpgContent()
        tabMercado = buildTabMercadoSave()
        tabAjustes = buildScrollTabOf(buildTabAjustesContent())
        tabTerminal = buildScrollTabOf(buildTabTerminalContent())

        frame.addView(tabInicio)
        frame.addView(tabArena)
        frame.addView(tabMercado)
        frame.addView(tabAjustes)
        frame.addView(tabTerminal)
        return frame
    }

    private fun buildBottomNavBar(): LinearLayout {
        // Barra profissional de 42dp: rótulos limpos + indicador ciano inferior.
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor(com.seuprojeto.copilot.ui.design.CopilotProPolishSystem.COR_BARRA))
            setPadding(
                CopilotDesignSystem.dp(this@MainActivity, 4), 0,
                CopilotDesignSystem.dp(this@MainActivity, 4), 0
            )
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                CopilotDesignSystem.dp(this@MainActivity, com.seuprojeto.copilot.ui.design.CopilotProPolishSystem.ALTURA_ABAS_DP)
            )
        }
        tabBtnInicio = buildTabButton("Núcleo", 0)
        tabBtnArena = buildTabButton("Arena", 1)
        tabBtnTerminal = buildTabButton("Terminal", 3)
        tabBtnMercado = buildTabButton("Mercado", 2)
        tabBtnAjustes = buildTabButton("Ajustes", 4)

        nav.addView(tabBtnInicio, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f))
        nav.addView(tabBtnArena, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f))
        nav.addView(tabBtnTerminal, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f))
        nav.addView(tabBtnMercado, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f))
        nav.addView(tabBtnAjustes, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f))
        return nav
    }

    private fun buildTabButton(label: String, tabIndex: Int): TextView = TextView(this).apply {
        text = label
        textSize = 11.5f
        maxLines = 1
        ellipsize = android.text.TextUtils.TruncateAt.END
        includeFontPadding = false
        gravity = Gravity.CENTER
        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
        com.seuprojeto.copilot.ui.design.CopilotProPolishSystem.aplicarEstadoAba(this@MainActivity, this, false)
        setOnClickListener { selectTab(tabIndex) }
    }

    private fun selectTab(index: Int) {
        currentTab = index
        tabInicio.visibility = if (index == 0) android.view.View.VISIBLE else android.view.View.GONE
        tabArena.visibility = if (index == 1) android.view.View.VISIBLE else android.view.View.GONE
        tabMercado.visibility = if (index == 2) android.view.View.VISIBLE else android.view.View.GONE
        tabTerminal.visibility = if (index == 3) android.view.View.VISIBLE else android.view.View.GONE
        tabAjustes.visibility = if (index == 4) android.view.View.VISIBLE else android.view.View.GONE

        val polish = com.seuprojeto.copilot.ui.design.CopilotProPolishSystem
        polish.aplicarEstadoAba(this, tabBtnInicio, index == 0)
        polish.aplicarEstadoAba(this, tabBtnArena, index == 1)
        polish.aplicarEstadoAba(this, tabBtnMercado, index == 2)
        polish.aplicarEstadoAba(this, tabBtnTerminal, index == 3)
        polish.aplicarEstadoAba(this, tabBtnAjustes, index == 4)
        if (index == 3 && terminalAjudaAberta) atualizarSugestaoTerminal?.invoke()
    }

    // =====================================================================
    // ABA 1: NÚCLEO
    // =====================================================================
    /** Card recolhível simples: título clicável abre/fecha o conteúdo. */
    private fun collapsibleOf(
        titulo: String,
        expandidoInicial: Boolean,
        conteudo: android.view.View
    ): android.view.View {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        var expandido = expandidoInicial
        val cabecalho = TextView(this).apply {
            text = titulo
            textSize = 13f
            setTypeface(Typeface.DEFAULT_BOLD)
            setTextColor(CopilotDesignSystem.COLOR_PRIMARY)
            setPadding(22, CopilotDesignSystem.dp(this@MainActivity, 12), 22, CopilotDesignSystem.dp(this@MainActivity, 12))
        }
        conteudo.visibility = if (expandido) android.view.View.VISIBLE else android.view.View.GONE
        cabecalho.setOnClickListener {
            expandido = !expandido
            conteudo.visibility = if (expandido) android.view.View.VISIBLE else android.view.View.GONE
        }
        root.addView(cabecalho)
        root.addView(conteudo)
        return root
    }

    private fun buildTabInicio(): ScrollView {
        val scroll = StableScrollView(this).apply {
            setBackgroundColor(CopilotDesignSystem.COLOR_BG)
        }
        val v = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                CopilotDesignSystem.dp(this@MainActivity, 16),
                CopilotDesignSystem.dp(this@MainActivity, 18),
                CopilotDesignSystem.dp(this@MainActivity, 16),
                CopilotDesignSystem.dp(this@MainActivity, 18),
            )
        }

        // Card de Modos de Trabalho Automáticos — primeiro elemento da aba
        try {
            v.addView(
                com.seuprojeto.copilot.ui.design.WorkModesSelectorCard(this) {
                    try { MascotOverlayService.instance?.aplicarConfiguracoes() } catch (_: Exception) {}
                }
            )
        } catch (_: Exception) { /* card de modos nunca derruba a aba */ }

        // ---------- CONTROLE RÁPIDO AMPLIADO ----------
        val controleCard = CopilotDesignSystem.createCard(this)
        controleCard.addView(CopilotDesignSystem.createSectionTitle(this, "CONTROLE RÁPIDO"))
        fun botaoCtrl(rotulo: String, tone: CopilotDesignSystem.Tone, onClick: () -> Unit): android.widget.Button =
            CopilotDesignSystem.createButton(this, rotulo, tone, true, true, onClick).apply {
                // Compacto global: 32dp, raio 10dp, 11.5sp (sem estourar altura)
                minHeight = 0
                minimumHeight = 0
                com.seuprojeto.copilot.ui.design.CopilotProPolishSystem.estilizarBotaoCompactoPro(
                    this@MainActivity, this, destaquePrimario = tone == CopilotDesignSystem.Tone.PRIMARY
                )
                layoutParams = android.widget.LinearLayout.LayoutParams(
                    0, CopilotDesignSystem.dp(this@MainActivity, 32), 1f
                ).apply { marginEnd = CopilotDesignSystem.dp(this@MainActivity, 6) }
            }
        val row1 = CopilotDesignSystem.createGridRow(this, 3)
        val row2 = CopilotDesignSystem.createGridRow(this, 3)
        row1.addView(botaoCtrl("Falar Agora", CopilotDesignSystem.Tone.PRIMARY) {
            MascotOverlayService.instance?.falarAgora()
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(2, 0, 2, 0) })
        row1.addView(botaoCtrl("Economia", CopilotDesignSystem.Tone.NEUTRAL) {
            com.seuprojeto.copilot.automation.engine.NotificationAndBatteryOptimizer.alternarModoEconomiaBateria(this)
            atualizarStatusPainel()
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(4, 0, 0, 0) })
        row2.addView(botaoCtrl("Setup Gráfico", CopilotDesignSystem.Tone.SUCCESS) {
            selectTab(2)
            aviso("Use o Terminal ou voz: 'analisar gráfico e traçar setup'.")
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(0, 6, 4, 0) })
        row2.addView(botaoCtrl("Script Gráfico", CopilotDesignSystem.Tone.SUCCESS) {
            selectTab(2)
            aviso("Use: /script ema 21 ou importe script no gráfico.")
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(2, 6, 2, 0) })
        row2.addView(botaoCtrl("Limpar Tela", CopilotDesignSystem.Tone.NEUTRAL) {
            try { com.seuprojeto.copilot.ui.design.ChartScriptAndDrawingEngine.limparTodosDesenhosESimulacoes() } catch (_: Exception) {}
            try { MascotOverlayService.instance?.showBubble("") } catch (_: Exception) {}
            aviso("Gráfico e bolhas limpos.")
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(4, 6, 0, 0) })
        controleCard.addView(row1)
        controleCard.addView(row2)
        v.addView(controleCard)

        // ---------- STATUS OPERACIONAL (sério, direto) ----------
        val statusCard = CopilotDesignSystem.createCard(this)
        statusCard.addView(CopilotDesignSystem.createSectionTitle(this, "STATUS OPERACIONAL"))
        val statusTxt = TextView(this).apply {
            val mascoteAtivo = MascotOverlayService.instance != null
            text = if (mascoteAtivo) "Mascote ativo. Monitorando tela e pronto para executar quando acionado."
                   else "Mascote inativo. Ative em Controle Rápido para iniciar."
            textSize = 13f
            setTextColor(if (mascoteAtivo) CopilotDesignSystem.COLOR_SUCCESS else CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(0, 6, 0, 4)
        }
        statusCard.addView(statusTxt)
        val infoTxt = TextView(this).apply {
            text = "Modo: Copilot Vivo • Sem interferência automática indevida • Ação sob comando."
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(0, 0, 0, 4)
        }
        statusCard.addView(infoTxt)
        // STATUS OPERACIONAL removido (redundante com COPILOT VIVO + Controle Rapido)

        // ---------- STATUS COPILOT / IA ----------
        val iaCard = CopilotDesignSystem.createCard(this)
        iaCard.addView(CopilotDesignSystem.createSectionTitle(this, "STATUS DO COPILOT"))
        val iaStatusTxt = TextView(this).apply {
            text = "● Sincronizando com o Copilot..."
            textSize = 13f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setLineSpacing(0f, 1.2f)
        }
        iaCard.addView(iaStatusTxt)
        val iaDetailTxt = TextView(this).apply {
            text = "Conexão e serviços sendo verificados automaticamente."
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(0, 6, 0, 0)
        }
        iaCard.addView(iaDetailTxt)
        v.addView(iaCard)
        Thread {
            try {
                val base = DynamicEndpointManager.getUrl(this)
                val token = DynamicEndpointManager.getToken(this)
                var hubOk = false
                try {
                    val req = okhttp3.Request.Builder().url("$base/mt5/status")
                        .addHeader("x-token", token).get().build()
                    okhttp3.OkHttpClient.Builder().connectTimeout(25, java.util.concurrent.TimeUnit.SECONDS).readTimeout(25, java.util.concurrent.TimeUnit.SECONDS).build().newCall(req).execute().use { res -> hubOk = res.isSuccessful }
                } catch (_: Exception) {}
                runOnUiThread {
                    iaStatusTxt.text = if (hubOk) "● Conectado ao Copilot" else "● Aguardando conexão"
                    iaStatusTxt.setTextColor(if (hubOk) CopilotDesignSystem.COLOR_SUCCESS else Color.parseColor("#F59E0B"))
                    iaDetailTxt.text = if (hubOk) "Hub e serviços prontos para comandos." else "Quando a conexão voltar, o Copilot sincroniza automaticamente."
                }
            } catch (_: Exception) {}
        }.start()
        // auto-check once
        Thread {
            val base = DynamicEndpointManager.getUrl(this)
            val token = DynamicEndpointManager.getToken(this)
            val tokenOk = token.isNotBlank() && token != "TOKEN_SECRETO_123"
            var hubOk = false
            var msg = "sem resposta"
            try {
                val req = okhttp3.Request.Builder().url("$base/mt5/status")
                    .addHeader("x-token", token).get().build()
                okhttp3.OkHttpClient.Builder().connectTimeout(25, java.util.concurrent.TimeUnit.SECONDS).readTimeout(25, java.util.concurrent.TimeUnit.SECONDS).build().newCall(req).execute().use { res -> hubOk = res.isSuccessful; msg = "HTTP ${res.code}" }
            } catch (e: Exception) {
                msg = if (e is java.net.SocketTimeoutException) "Hub acordando (Render Free) · reconectando..." else e.javaClass.simpleName
            }
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                iaStatusTxt.text = if (hubOk) "COPILOT ON • Motor IA real conectado" else "COPILOT em espera • Hub não confirmou ($msg)"
                iaStatusTxt.setTextColor(if (hubOk) CopilotDesignSystem.COLOR_SUCCESS else Color.parseColor("#F59E0B"))
                iaDetailTxt.text = "Hub: ${base.take(48)} • Token: ${if (tokenOk) "configurado" else "ausente"} • Última resposta: $msg"
            }
        }.start()

        // Atualização contínua (1,5s) enquanto a tela estiver aberta
        // Cancela o refresher anterior antes de criar um novo (evita acúmulo de loops)
        telaRefresher?.let { Handler(Looper.getMainLooper()).removeCallbacks(it) }
        telaRefresher = object : Runnable {
            override fun run() {
                if (isFinishing || isDestroyed) return
                atualizarAppsELogs()
                atualizarStatusPainel()
                Handler(Looper.getMainLooper()).postDelayed(this, 1500L)
            }
        }
        Handler(Looper.getMainLooper()).post(telaRefresher!!)

        // Central de Atividades já exibida acima — console técnico removido (sem duplicidade).

        scroll.addView(v)
        return scroll
    }

    // =====================================================================
    // ABA 2: ARENA RPG
    // =====================================================================
    // =====================================================================
    // ABA 2: ARENA RPG
    // =====================================================================
    /** Wrapper de rolagem para abas de conteúdo simples. */
    private fun buildScrollTabOf(content: LinearLayout): ScrollView {
        val scroll = StableScrollView(this).apply {
            setBackgroundColor(CopilotDesignSystem.COLOR_BG)
        }
        scroll.addView(content)
        return scroll
    }

    private fun buildTabArenaRpgContent(): LinearLayout {
        val rootArena = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(CopilotDesignSystem.COLOR_BG)
        }

        // ===== CANTO DA TELA (corpo/cor ficam no card unico "ESCOLHA SEU CORPO" abaixo) =====
        val blocoMascote = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(16, 12, 16, 8) }
        blocoMascote.addView(CopilotDesignSystem.createSectionTitle(this, "CANTO DA TELA"))
        val cantos = com.seuprojeto.copilot.ui.design.CantoTelaMascote.entries
        val linhaCanto = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val scrollCanto = android.widget.HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false; addView(linhaCanto) }
        cantos.forEach { ct ->
            linhaCanto.addView(CopilotDesignSystem.createButton(this, ct.nome, CopilotDesignSystem.Tone.NEUTRAL, true, true) {
                com.seuprojeto.copilot.ui.design.MascotCornerAnchorController.salvarCanto(this@MainActivity, ct)
                try {
                    com.seuprojeto.copilot.MascotOverlayService.instance?.let { svc ->
                        svc.reancorarMascoteNoCanto()
                        svc.despertarMascoteAcionado()
                        svc.showBubble("Canto: " + ct.nome)
                    }
                } catch (_: Exception) {}
            }.apply { layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { marginEnd = 8 } })
        }
        blocoMascote.addView(scrollCanto)
        rootArena.addView(blocoMascote)

        val vitrineFixaTopo = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            // Plano de fundo cinematográfico com grade sutil (renderer unificado).
            background = com.seuprojeto.copilot.ui.design.AppThemeAndBadgesRenderer
                .criarPlanoDeFundo(this@MainActivity, destaque = true)
            setPadding(
                CopilotDesignSystem.dp(this@MainActivity, 8),
                CopilotDesignSystem.dp(this@MainActivity, 6),
                CopilotDesignSystem.dp(this@MainActivity, 8),
                CopilotDesignSystem.dp(this@MainActivity, 5)
            )
            elevation = 6f
        }

        val previewAvatar = MascotAvatarView(this).apply {
            runCatching { aplicarAparenciaSalva() }
            runCatching {
                armaEquipada = com.seuprojeto.copilot.ui.design.MascotWeaponsAndMovesFX.ArmaMascote.NENHUMA
            }
            runCatching {
                acaoCotidianaAtual = com.seuprojeto.copilot.ui.design.AcaoCotidianaMascote.ACENANDO_DONO
            }
            isClickable = false
            isFocusable = false
            contentDescription = "Prévia ao vivo do mascote"
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                CopilotDesignSystem.dp(this@MainActivity, if (colunasArena() == 4 && resources.configuration.orientation ==
                    android.content.res.Configuration.ORIENTATION_LANDSCAPE) 116 else 148)
            )
        }
        vitrineFixaTopo.addView(previewAvatar)

        // Selos medalhão iluminados: progreso REAL do piloto na vitrine da Arena.
        val nivelVitrine = try { MascotGamerProgression.getStats(this).level } catch (_: Exception) { 1 }
        vitrineFixaTopo.addView(
            com.seuprojeto.copilot.ui.design.AppThemeAndBadgesRenderer.criarFileiraSelos(
                this,
                listOf(
                    Triple("Iniciante", "🌱", Color.parseColor("#22C55E")),
                    Triple("Explorador", "🧭", Color.parseColor("#38BDF8")),
                    Triple("Estrategista", "🧩", Color.parseColor("#A78BFA")),
                    Triple("Comandante", "⚔", Color.parseColor("#F59E0B")),
                    Triple("Lenda", "👑", Color.parseColor("#FDE047"))
                ),
                nivelVitrine,
                listOf(1, 3, 5, 7, 10)
            )
        )

        val genderRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 6), 0, 0)
        }
        fun styleGenderChip(btn: Button, sel: Boolean, cor: Int) {
            btn.background = android.graphics.drawable.GradientDrawable().apply {
                setColor(if (sel) cor else Color.parseColor("#0D1424"))
                cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 12).toFloat()
                setStroke(CopilotDesignSystem.dp(this@MainActivity, if (sel) 2 else 1), if (sel) cor else CopilotDesignSystem.COLOR_BORDER)
            }
            btn.setTextColor(if (sel) Color.WHITE else CopilotDesignSystem.COLOR_TEXT_MUTED)
            btn.setTypeface(null, if (sel) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)
        }
        val chipMasculino = Button(this).apply { text = "♂ Masculino"; isAllCaps = false; textSize = 13f }
        val chipFeminino = Button(this).apply { text = "♀ Feminino"; isAllCaps = false; textSize = 13f }
        fun refreshGenderUI() {
            val g = com.seuprojeto.copilot.ui.design.GenderSystemReal.obterGeneroAtual(this@MainActivity)
            styleGenderChip(chipMasculino, g == GeneroMascote.MASCULINO, CopilotDesignSystem.COLOR_PRIMARY)
            styleGenderChip(chipFeminino, g == GeneroMascote.FEMININO, Color.parseColor("#BE185D"))
            try { previewAvatar.aplicarAparenciaSalva(); previewAvatar.invalidate() } catch (_: Exception) {}
            MascotOverlayService.instance?.aplicarConfiguracoes()
        }
        chipMasculino.setOnClickListener { com.seuprojeto.copilot.ui.design.GenderSystemReal.definirGeneroReal(this, GeneroMascote.MASCULINO); refreshGenderUI() }
        chipFeminino.setOnClickListener { com.seuprojeto.copilot.ui.design.GenderSystemReal.definirGeneroReal(this, GeneroMascote.FEMININO); refreshGenderUI() }
        refreshGenderUI()
        genderRow.addView(chipMasculino, LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this, 42), 1f).apply { setMargins(0, 0, 5, 0) })
        genderRow.addView(chipFeminino, LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this, 42), 1f).apply { setMargins(5, 0, 0, 0) })
        vitrineFixaTopo.addView(genderRow)
        rootArena.addView(vitrineFixaTopo)

        val inventarioScroll = StableScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            setBackgroundColor(CopilotDesignSystem.COLOR_BG)
        }
        val v = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                CopilotDesignSystem.dp(this@MainActivity, 16),
                CopilotDesignSystem.dp(this@MainActivity, 12),
                CopilotDesignSystem.dp(this@MainActivity, 16),
                CopilotDesignSystem.dp(this@MainActivity, 18),
            )
        }

        val refreshAparenciaLeve = {
            try { previewAvatar.aplicarAparenciaSalva(); previewAvatar.invalidate() } catch (_: Exception) {}
            try { MascotOverlayService.instance?.aplicarConfiguracoes() } catch (_: Exception) {}
        }
        v.addView(buildAparenciaClassesCard { refreshAparenciaLeve() })
        try { v.addView(buildMissoesPlanosCompactCard()) } catch (_: Exception) {}

        // (OPERAÇÃO MT5 movida para a aba Mercado)
        // === TÍTULOS & CONQUISTAS XP ===
        val statsSelo = MascotGamerProgression.getStats(this)
        val progCard = CopilotDesignSystem.createCard(this)
        progCard.addView(CopilotDesignSystem.createSectionTitle(this, "TÍTULOS & CONQUISTAS XP"))
        progCard.addView(TextView(this).apply {
            text = "Nível ${statsSelo.level} · ${statsSelo.currentXp} XP"
            textSize = 14f
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0,0,0,6)
        })
        val barBg = android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = ((statsSelo.currentXp * 100) / (statsSelo.xpToNextLevel.coerceAtLeast(1))).coerceIn(0,100)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, CopilotDesignSystem.dp(this@MainActivity,8))
        }
        progCard.addView(barBg)
        val titulos = listOf(
            Triple(1, "Iniciante", "Primeiro passo"),
            Triple(3, "Explorador", "Em evolução"),
            Triple(5, "Estrategista", "Decisões melhores"),
            Triple(7, "Comandante", "Controle total"),
            Triple(10, "Lenda", "Nível máximo")
        )
        titulos.forEach { (nv, titulo, desc) ->
            val ok = statsSelo.level >= nv
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(0, CopilotDesignSystem.dp(this@MainActivity,8), 0, CopilotDesignSystem.dp(this@MainActivity,8))
            }
            row.addView(TextView(this).apply {
                text = if (ok) "✓" else "•"
                textSize = 14f
                setTextColor(if (ok) CopilotDesignSystem.COLOR_SUCCESS else CopilotDesignSystem.COLOR_TEXT_MUTED)
                layoutParams = LinearLayout.LayoutParams(CopilotDesignSystem.dp(this@MainActivity,24), -2)
            })
            val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0,-2,1f) }
            col.addView(TextView(this).apply { text = titulo; textSize=13f; setTextColor(if(ok) CopilotDesignSystem.COLOR_TEXT else CopilotDesignSystem.COLOR_TEXT_MUTED); setTypeface(null, android.graphics.Typeface.BOLD) })
            col.addView(TextView(this).apply { text = "$desc • Nv $nv"; textSize=11f; setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED) })
            row.addView(col)
            row.addView(TextView(this).apply { text = if (ok) "Desbloqueado" else "Bloqueado"; textSize=11f; setTextColor(if(ok) CopilotDesignSystem.COLOR_SUCCESS else CopilotDesignSystem.COLOR_TEXT_MUTED) })
            progCard.addView(row)
        }
        v.addView(progCard)

        // (Atributos e habilidades simuladas removidos: HERÓI & JORNADA já mostra os dados reais)

        inventarioScroll.addView(v)
        rootArena.addView(inventarioScroll)
        return rootArena
    }


    // buildGenderButton REMOVIDO — agora usa createPillButton padronizado

    // =====================================================================
    // ABA 3: MERCADO UNIVERSAL — cotações, candles, calendário e notícias REAIS
    // =====================================================================

    private var mercadoGeracao = 0
    private var mercadoAutoRunnable: Runnable? = null

    /** Log unificado: mercado entra na Central de Atividades (e no resumo do herói). */
    private fun logMercado(msg: String) {
        ScreenEventLog.registrar("MERCADO", msg.take(120))
        com.seuprojeto.copilot.data.memory.CentralEventHub.registrar(
            com.seuprojeto.copilot.data.memory.CategoriaEvento.MERCADO_MT5,
            "Mercado",
            msg.take(120)
        )
    }

    private fun fmtPreco(v: Double): String = when {
        v >= 1000 -> "%,.0f".format(v)
        v >= 100 -> "%,.2f".format(v)
        else -> "%.4f".format(v)
    }

    /**
     * Célula de ativo do mercado: nome curto, preço monoespaçado e variação colorida.
     * Ocupa toda a largura da coluna do grid (nada de botões apertados/ilegíveis).
     */
    private fun buildQuoteRow(
        ctx: Context,
        nomeAtivo: String,
        destaque: Boolean = false,
        onClick: () -> Unit
    ): LinearLayout {
        val precoView = TextView(ctx).apply {
            text = "—"
            textSize = 10.5f
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            typeface = android.graphics.Typeface.MONOSPACE
            setTypeface(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD)
            gravity = Gravity.END
            includeFontPadding = false
            maxLines = 1
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val varView = TextView(ctx).apply {
            text = "…"
            textSize = 9.5f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setTypeface(android.graphics.Typeface.DEFAULT_BOLD)
            gravity = Gravity.END
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            includeFontPadding = false
            layoutParams = LinearLayout.LayoutParams(
                CopilotDesignSystem.dp(ctx, 54), LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        // Uma ÚNICA linha por ativo: nome · preço · variação (cabe em 4 colunas).
        val card = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(
                CopilotDesignSystem.dp(ctx, 6),
                CopilotDesignSystem.dp(ctx, 4),
                CopilotDesignSystem.dp(ctx, 6),
                CopilotDesignSystem.dp(ctx, 4),
            )
            minimumHeight = CopilotDesignSystem.dp(ctx, alturaTileArena())
            background = GradientDrawable().apply {
                setColor(Color.parseColor(if (destaque) "#122033" else "#0E1726"))
                cornerRadius = CopilotDesignSystem.dp(ctx, 9).toFloat()
                setStroke(
                    CopilotDesignSystem.dp(ctx, if (destaque) 2 else 1),
                    if (destaque) CopilotDesignSystem.COLOR_PRIMARY else CopilotDesignSystem.COLOR_BORDER_SOFT
                )
            }
            isClickable = true
            isFocusable = false
            setOnClickListener { onClick() }
            addView(TextView(ctx).apply {
                text = if (destaque) "● $nomeAtivo" else nomeAtivo
                textSize = 10f
                setTextColor(if (destaque) CopilotDesignSystem.COLOR_PRIMARY else CopilotDesignSystem.COLOR_TEXT_MUTED)
                setTypeface(android.graphics.Typeface.DEFAULT_BOLD)
                letterSpacing = 0.02f
                includeFontPadding = false
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            addView(precoView)
            addView(varView)
            tag = Pair(precoView, varView)
        }
        return card
    }

    private fun buildTabMercadoSave(): ScrollView {
        val scroll = StableScrollView(this).apply {
            setBackgroundColor(CopilotDesignSystem.COLOR_BG)
        }
        val v = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                CopilotDesignSystem.dp(this@MainActivity, 16),
                CopilotDesignSystem.dp(this@MainActivity, 18),
                CopilotDesignSystem.dp(this@MainActivity, 16),
                CopilotDesignSystem.dp(this@MainActivity, 18),
            )
        }
        val geracao = ++mercadoGeracao

        // ========== MT5 (Hub → EA → Terminal) — operação limpa na aba Mercado ==========
        val ponteCard = CopilotDesignSystem.createCard(this)
        ponteCard.addView(CopilotDesignSystem.createSectionTitle(this, "OPERAÇÃO MT5"))
        val ponteTxt = TextView(this).apply {
            text = "⏳ Conectando…"
            textSize = 12f
            setTypeface(Typeface.DEFAULT_BOLD)
            setTextColor(CopilotDesignSystem.COLOR_PRIMARY)
            setPadding(0, 2, 0, 4)
        }
        ponteCard.addView(ponteTxt)
        val filaInfo = TextView(this).apply {
            text = "Verificando conexão…"
            textSize = 11f
            typeface = Typeface.DEFAULT
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(0, 0, 0, 6)
        }
        ponteCard.addView(filaInfo)
        val ponteRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 2f
        }
        ponteRow.addView(CopilotDesignSystem.createButton(this, "Abrir MetaTrader 5", CopilotDesignSystem.Tone.PRIMARY, true, true) {
            abrirMetaTrader()
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(0, 2, 4, 2) })
        ponteRow.addView(CopilotDesignSystem.createButton(this, "Atualizar status", CopilotDesignSystem.Tone.NEUTRAL, true, true) {
            consultarPonteMt5Simples(ponteTxt)
            consultarMt5(filaInfo)
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(4, 2, 0, 2) })
        ponteCard.addView(ponteRow)
        ponteCard.post {
            consultarPonteMt5Simples(ponteTxt)
            consultarMt5(filaInfo)
        }
        v.addView(ponteCard)

        // ---------- COTAÇÕES UNIVERSAIS (ao vivo, reais) ----------
        val cotacoesCard = CopilotDesignSystem.createCard(this)
        cotacoesCard.addView(CopilotDesignSystem.createSectionTitle(this, "COTAÇÕES AO VIVO"))
        var grupoAtivo = getSharedPreferences("copilot_setup_prefs", Context.MODE_PRIVATE)
            .getString("grupo_ativo", "CRIPTO") ?: "CRIPTO"
        val namesGrupo = MarketData.UNIVERSO.keys.toList()
        if (grupoAtivo !in namesGrupo) grupoAtivo = namesGrupo.firstOrNull() ?: "CRIPTO"
        val chipsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = namesGrupo.size.toFloat().coerceAtLeast(1f)
            setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 2), 0, CopilotDesignSystem.dp(this@MainActivity, 8))
        }
        namesGrupo.forEach { grupo ->
            val ativo = grupo == grupoAtivo
            val chip = Button(this).apply {
                isAllCaps = false
                text = grupo
                textSize = 10f
                setTextColor(if (ativo) Color.WHITE else CopilotDesignSystem.COLOR_TEXT_MUTED)
                setTypeface(android.graphics.Typeface.DEFAULT_BOLD)
                letterSpacing = 0.02f
                gravity = Gravity.CENTER
                minWidth = 0
                minimumWidth = 0
                minHeight = 0
                minimumHeight = 0
                setPadding(0, 0, 0, 0)
                background = GradientDrawable().apply {
                    setColor(Color.parseColor(if (ativo) "#0EA5E9" else "#111B28"))
                    cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 999).toFloat()
                    setStroke(
                        CopilotDesignSystem.dp(this@MainActivity, 1),
                        if (ativo) Color.parseColor("#38BDF8") else CopilotDesignSystem.COLOR_BORDER_SOFT
                    )
                }
                setOnClickListener {
                    val primeiro = MarketData.UNIVERSO[grupo]?.firstOrNull()?.first ?: "XAUUSD"
                    getSharedPreferences("copilot_setup_prefs", Context.MODE_PRIVATE)
                        .edit().putString("grupo_ativo", grupo).putString("foco_ativo", primeiro).apply()
                    recarregarAbaMercado()
                }
            }
            chipsRow.addView(chip, LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this, 38), 1f).apply {
                setMargins(CopilotDesignSystem.dp(this@MainActivity, 3), 0, CopilotDesignSystem.dp(this@MainActivity, 3), 0)
            })
        }
        cotacoesCard.addView(chipsRow)

        val updTxt = TextView(this).apply {
            text = "Carregando cotações ao vivo..."
            textSize = 10f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(22, 0, 22, 6)
        }
        cotacoesCard.addView(updTxt)

        var focoAtual = getSharedPreferences("copilot_setup_prefs", Context.MODE_PRIVATE)
            .getString("foco_ativo", "XAUUSD") ?: "XAUUSD"
        val ativosGrupo = MarketData.UNIVERSO[grupoAtivo].orEmpty().map { it.first }
        if (focoAtual !in ativosGrupo) {
            focoAtual = ativosGrupo.firstOrNull() ?: "XAUUSD"
            getSharedPreferences("copilot_setup_prefs", Context.MODE_PRIVATE).edit().putString("foco_ativo", focoAtual).apply()
        }

        // Grade de ativos: 4 colunas compactas (1 linha por ativo, sem quebra)
        val grid = GridLayout(this).apply {
            columnCount = colunasArena()
            alignmentMode = GridLayout.ALIGN_BOUNDS
        }
        val colunas = colunasArena()
        val quoteViews = mutableMapOf<String, Pair<TextView, TextView>>()
        val ativos = MarketData.UNIVERSO[grupoAtivo].orEmpty()
        val linhas = (ativos.size + colunas - 1) / colunas
        ativos.forEachIndexed { i, (nomeAtivo, _) ->
            grid.addView(buildQuoteRow(this, nomeAtivo, destaque = nomeAtivo == focoAtual) {
                getSharedPreferences("copilot_setup_prefs", Context.MODE_PRIVATE)
                    .edit().putString("foco_ativo", nomeAtivo).apply()
                recarregarAbaMercado()
            }.apply {
                @Suppress("UNCHECKED_CAST")
                quoteViews[nomeAtivo] = tag as Pair<TextView, TextView>
            }, GridLayout.LayoutParams().apply {
                rowSpec = GridLayout.spec(i / colunas, 1f)
                columnSpec = GridLayout.spec(i % colunas, 1f)
                width = 0
                height = GridLayout.LayoutParams.WRAP_CONTENT
                val margem = CopilotDesignSystem.dp(this@MainActivity, 4)
                setMargins(margem, margem, margem, margem)
            })
        }
        // Células vazias para fechar a última linha quando o grupo é ímpar
        for (i in ativos.size until linhas * colunas) {
            grid.addView(android.view.View(this), GridLayout.LayoutParams().apply {
                rowSpec = GridLayout.spec(i / colunas, 1f)
                columnSpec = GridLayout.spec(i % colunas, 1f)
                width = 0
                height = 0
            })
        }
        cotacoesCard.addView(grid)
        v.addView(cotacoesCard)

        // ---------- EVOLUÇÃO DO MERCADO ----------
        val evolucaoCard = CopilotDesignSystem.createCard(this)
        evolucaoCard.addView(CopilotDesignSystem.createSectionTitle(this, "EVOLUÇÃO DO MERCADO"))
        val evolucaoTxt = TextView(this).apply {
            text = "Carregando evolução do mercado..."
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setLineSpacing(0f, 1.2f)
        }
        evolucaoCard.addView(evolucaoTxt)
        v.addView(evolucaoCard)

        // ---------- CANDLES DO ATIVO EM FOCO (reais, multi-timeframe) ----------
        val focoAtivo = focoAtual
        val tfAtual = getSharedPreferences("copilot_setup_prefs", Context.MODE_PRIVATE)
            .getString("tf_ativo", "1d") ?: "1d"
        val tfInfo = MarketData.timeframe(tfAtual)
        val chartCard = CopilotDesignSystem.createCard(this)
        chartCard.addView(CopilotDesignSystem.createSectionTitle(this, "GRÁFICO · $focoAtivo"))

        // Seletor de timeframe (1m → 1S), igual aos terminais de mercado
        val tfRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = MarketData.TIMEFRAMES.size.toFloat()
            setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 2), 0, CopilotDesignSystem.dp(this@MainActivity, 6))
        }
        MarketData.TIMEFRAMES.forEach { tf ->
            val ativo = tf.id == tfAtual
            val chip = Button(this).apply {
                isAllCaps = false
                text = tf.rotulo
                textSize = 11f
                setTextColor(if (ativo) Color.WHITE else CopilotDesignSystem.COLOR_TEXT_MUTED)
                setTypeface(android.graphics.Typeface.DEFAULT_BOLD)
                gravity = Gravity.CENTER
                minWidth = 0; minimumWidth = 0; minHeight = 0; minimumHeight = 0
                setPadding(0, 0, 0, 0)
                background = GradientDrawable().apply {
                    setColor(Color.parseColor(if (ativo) "#0EA5E9" else "#111B28"))
                    cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 8).toFloat()
                    setStroke(
                        CopilotDesignSystem.dp(this@MainActivity, 1),
                        if (ativo) Color.parseColor("#38BDF8") else CopilotDesignSystem.COLOR_BORDER_SOFT
                    )
                }
                setOnClickListener {
                    if (tf.id == tfAtual) return@setOnClickListener
                    getSharedPreferences("copilot_setup_prefs", Context.MODE_PRIVATE)
                        .edit().putString("tf_ativo", tf.id).apply()
                    recarregarAbaMercado()
                }
            }
            tfRow.addView(chip, LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this, 34), 1f).apply {
                setMargins(CopilotDesignSystem.dp(this@MainActivity, 2), 0, CopilotDesignSystem.dp(this@MainActivity, 2), 0)
            })
        }
        chartCard.addView(tfRow)
                chartCard.addView(TextView(this).apply {
            text = "Arraste para mover • Pinça para zoom • Duplo toque reseta • Modo desenho: toque no gráfico"
            textSize = 10f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(0, 2, 0, 4)
        })
        val modoDesenhoRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        fun chipDesenho(label: String, modo: com.seuprojeto.copilot.ui.design.ModoDesenhoChart): android.view.View = TextView(this).apply {
            text = label; textSize = 10f; setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(CopilotDesignSystem.dp(this@MainActivity,10), CopilotDesignSystem.dp(this@MainActivity,6), CopilotDesignSystem.dp(this@MainActivity,10), CopilotDesignSystem.dp(this@MainActivity,6))
            setTextColor(Color.parseColor("#E2E8F0"))
            background = android.graphics.drawable.GradientDrawable().apply { cornerRadius = 14f; setColor(Color.parseColor("#162235")); setStroke(1, Color.parseColor("#29405E")) }
            setOnClickListener {
                com.seuprojeto.copilot.ui.design.ChartScriptAndDrawingEngine.modoDesenho = modo
                com.seuprojeto.copilot.ui.design.ChartScriptAndDrawingEngine.pontoPendenteLinha = null
                com.seuprojeto.copilot.ui.design.ChartScriptAndDrawingEngine.pontoPendenteOrdem = null
                aviso("Modo gráfico: $label")
            }
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = CopilotDesignSystem.dp(this@MainActivity,6) }
        }
        modoDesenhoRow.addView(chipDesenho("Nav", com.seuprojeto.copilot.ui.design.ModoDesenhoChart.NAVEGAR))
        modoDesenhoRow.addView(chipDesenho("Linha", com.seuprojeto.copilot.ui.design.ModoDesenhoChart.LINHA_TENDENCIA))
        modoDesenhoRow.addView(chipDesenho("SL/TP", com.seuprojeto.copilot.ui.design.ModoDesenhoChart.ORDEM_SLTP))
        val btnLimparDesenho = TextView(this).apply {
            text = "Limpar"; textSize = 10f; setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(CopilotDesignSystem.dp(this@MainActivity,10), CopilotDesignSystem.dp(this@MainActivity,6), CopilotDesignSystem.dp(this@MainActivity,10), CopilotDesignSystem.dp(this@MainActivity,6))
            setTextColor(Color.parseColor("#FCA5A5"))
            background = android.graphics.drawable.GradientDrawable().apply { cornerRadius = 14f; setColor(Color.parseColor("#241417")); setStroke(1, Color.parseColor("#7F1D1D")) }
            setOnClickListener { com.seuprojeto.copilot.ui.design.ChartScriptAndDrawingEngine.limparTodosDesenhosESimulacoes(); aviso("Gráfico limpo.") }
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        modoDesenhoRow.addView(btnLimparDesenho)
        chartCard.addView(modoDesenhoRow)
        val chartView = MiniChartView(this, focoAtivo)
        val tfFmtRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        fun chipTv(label: String, onClick: () -> Unit): TextView = TextView(this).apply {
            text = label; textSize = 9f; setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(CopilotDesignSystem.dp(this@MainActivity,8), CopilotDesignSystem.dp(this@MainActivity,5), CopilotDesignSystem.dp(this@MainActivity,8), CopilotDesignSystem.dp(this@MainActivity,5))
            setTextColor(Color.parseColor("#CBD5E1")); background = android.graphics.drawable.GradientDrawable().apply { cornerRadius = 12f; setColor(Color.parseColor("#101A2B")); setStroke(1, Color.parseColor("#24364D")) }
            setOnClickListener { onClick() }; layoutParams = LinearLayout.LayoutParams(0,-2,1f).apply { marginEnd = CopilotDesignSystem.dp(this@MainActivity,4) }
        }
        listOf("1m","5m","15m","1H","4H","1D").forEach { lb ->
            tfFmtRow.addView(chipTv(lb) {
                com.seuprojeto.copilot.ui.design.TradingViewProFeaturesEngine.timeframeAtual = when(lb){ "1m"->com.seuprojeto.copilot.ui.design.TimeframeTv.M1; "5m"->com.seuprojeto.copilot.ui.design.TimeframeTv.M5; "15m"->com.seuprojeto.copilot.ui.design.TimeframeTv.M15; "1H"->com.seuprojeto.copilot.ui.design.TimeframeTv.H1; "4H"->com.seuprojeto.copilot.ui.design.TimeframeTv.H4; else->com.seuprojeto.copilot.ui.design.TimeframeTv.D1 }
                chartView.invalidate(); aviso("TF $lb")
            })
        }
        chartCard.addView(tfFmtRow)
        val fmtRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; layoutParams = LinearLayout.LayoutParams(-1,-2).apply { topMargin = CopilotDesignSystem.dp(this@MainActivity,4) } }
        listOf("Candles","Heikin","Área","Barras").forEach { lb ->
            fmtRow.addView(chipTv(lb) {
                com.seuprojeto.copilot.ui.design.TradingViewProFeaturesEngine.formatoAtual = when(lb){ "Heikin"->com.seuprojeto.copilot.ui.design.FormatoGraficoTv.HEIKIN_ASHI; "Área"->com.seuprojeto.copilot.ui.design.FormatoGraficoTv.AREA_LINHA; "Barras"->com.seuprojeto.copilot.ui.design.FormatoGraficoTv.BARRAS_OHLC; else->com.seuprojeto.copilot.ui.design.FormatoGraficoTv.CANDLES }
                chartView.invalidate(); aviso("Formato $lb")
            })
        }
        chartCard.addView(fmtRow)
        chartCard.addView(chartView, LinearLayout.LayoutParams(-1, CopilotDesignSystem.dp(this, 330)))
chartCard.addView(CopilotDesignSystem.createPrimaryButton(
            this, "↻ ATUALIZAR", Color.parseColor("#0EA5E9")
        ) {
            MarketData.limparCacheMercado()
            recarregarAbaMercado()
        })
        v.addView(chartCard)

        // ---------- INDICADORES PRINCIPAIS ----------
        val indCard = CopilotDesignSystem.createCard(this)
        indCard.addView(CopilotDesignSystem.createSectionTitle(this, "INDICADORES PRINCIPAIS"))
        val indTxt = TextView(this).apply {
            text = "Carregando indicadores do gráfico..."
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setLineSpacing(0f, 1.25f)
        }
        indCard.addView(indTxt)
        v.addView(indCard)

        // ---------- CALENDÁRIO ECONÔMICO (resultados reais + agenda detalhada) ----------
        val calCard = CopilotDesignSystem.createCard(this)
        val calResumo = TextView(this).apply {
            text = "Buscando próximos eventos…"
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setLineSpacing(0f, 1.15f)
            setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 2), 0, CopilotDesignSystem.dp(this@MainActivity, 6))
        }
        calCard.addView(calResumo)

        val calLista = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        calCard.addView(calLista)

        var filtroCal = "TODOS"
        var calEventosCache: List<MarketData.CalendarioEvento> = emptyList()
        val calChips = mutableListOf<Button>()
        val fmtHoraCal = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
        val fmtChaveDia = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.getDefault())
        val fmtDiaLongo = java.text.SimpleDateFormat("EEE, dd/MM", java.util.Locale("pt", "BR"))
        val fmtDiaCurto = java.text.SimpleDateFormat("dd/MM", java.util.Locale.getDefault())

        fun chaveDia(ms: Long) = fmtChaveDia.format(java.util.Date(ms))

        fun labelDia(ms: Long): String {
            val hoje = chaveDia(System.currentTimeMillis())
            val amanha = chaveDia(System.currentTimeMillis() + 24L * 60 * 60 * 1000)
            val ontem = chaveDia(System.currentTimeMillis() - 24L * 60 * 60 * 1000)
            val chave = chaveDia(ms)
            val dia = fmtDiaLongo.format(java.util.Date(ms))
            return when (chave) {
                hoje -> "HOJE · $dia"
                amanha -> "AMANHÃ · $dia"
                ontem -> "ONTEM · $dia"
                else -> dia.uppercase(java.util.Locale("pt", "BR"))
            }
        }

        fun quandoCal(ms: Long): String {
            val hoje = chaveDia(System.currentTimeMillis())
            val amanha = chaveDia(System.currentTimeMillis() + 24L * 60 * 60 * 1000)
            val hora = fmtHoraCal.format(java.util.Date(ms))
            return when (chaveDia(ms)) {
                hoje -> "hoje $hora"
                amanha -> "amanhã $hora"
                else -> "${fmtDiaCurto.format(java.util.Date(ms))} $hora"
            }
        }

        fun duracaoCal(ms: Long): String {
            val diff = ms - System.currentTimeMillis()
            val abs = kotlin.math.abs(diff)
            val h = abs / 3_600_000L
            val m = (abs % 3_600_000L) / 60_000L
            val d = abs / 86_400_000L
            val corpo = when {
                d >= 1 -> "${d}d ${h % 24}h"
                h >= 1 -> "${h}h ${"%02d".format(m)}min"
                else -> "${m}min"
            }
            return if (diff >= 0) "em $corpo" else "há $corpo"
        }

        fun numeroEcon(txt: String): Double? =
            Regex("[-+]?[0-9]+([.,][0-9]+)?").find(txt)?.value?.replace(",", ".")?.toDoubleOrNull()

        fun linhaCalendario(ev: MarketData.CalendarioEvento): LinearLayout {
            val corImpacto = when (ev.impacto) {
                "ALTO" -> Color.parseColor("#EF4444")
                "MEDIO" -> Color.parseColor("#F59E0B")
                else -> Color.parseColor("#64748B")
            }
            val passou = ev.dataHoraMs < System.currentTimeMillis()
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.TOP
                setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 7), 0, CopilotDesignSystem.dp(this@MainActivity, 7))
            }
            // Barra de impacto
            row.addView(android.view.View(this).apply {
                setBackgroundColor(corImpacto)
            }, LinearLayout.LayoutParams(CopilotDesignSystem.dp(this, 3), LinearLayout.LayoutParams.MATCH_PARENT).apply {
                topMargin = CopilotDesignSystem.dp(this@MainActivity, 2)
            })
            // Hora
            row.addView(TextView(this).apply {
                text = fmtHoraCal.format(java.util.Date(ev.dataHoraMs))
                textSize = 10.5f
                typeface = android.graphics.Typeface.MONOSPACE
                setTextColor(if (passou) CopilotDesignSystem.COLOR_TEXT_MUTED else CopilotDesignSystem.COLOR_TEXT)
                setPadding(CopilotDesignSystem.dp(this@MainActivity, 8), 0, CopilotDesignSystem.dp(this@MainActivity, 8), 0)
                includeFontPadding = false
            }, LinearLayout.LayoutParams(CopilotDesignSystem.dp(this, 44), LinearLayout.LayoutParams.WRAP_CONTENT))

            val conteudo = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            // Título + moeda + selo de impacto
            conteudo.addView(TextView(this).apply {
                text = "${ev.titulo}  ·  ${ev.moeda}"
                textSize = 12f
                setTypeface(android.graphics.Typeface.DEFAULT_BOLD)
                setTextColor(if (passou) Color.parseColor("#CBD5E1") else CopilotDesignSystem.COLOR_TEXT)
                includeFontPadding = false
            })
            // Previsão / anterior / resultado
            val partes = mutableListOf<String>()
            if (ev.periodo.isNotBlank()) partes += ev.periodo
            if (ev.previsao.isNotBlank()) partes += "Previsto ${ev.previsao}"
            if (ev.anterior.isNotBlank()) partes += "Anterior ${ev.anterior}"
            if (partes.isNotEmpty()) {
                conteudo.addView(TextView(this).apply {
                    text = partes.joinToString("  ·  ")
                    textSize = 9.5f
                    setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
                    includeFontPadding = false
                    setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 2), 0, 0)
                })
            }
            if (ev.atual.isNotBlank()) {
                val prev = numeroEcon(ev.previsao)
                val atu = numeroEcon(ev.atual)
                val seta = when {
                    prev == null || atu == null -> ""
                    atu > prev + 1e-9 -> "  ▲ acima da previsão"
                    atu < prev - 1e-9 -> "  ▼ abaixo da previsão"
                    else -> "  = em linha com a previsão"
                }
                conteudo.addView(TextView(this).apply {
                    text = "Resultado ${ev.atual}$seta"
                    textSize = 10.5f
                    setTypeface(android.graphics.Typeface.DEFAULT_BOLD)
                    setTextColor(Color.parseColor("#FCD34D"))
                    includeFontPadding = false
                    setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 3), 0, 0)
                })
            } else if (!passou) {
                conteudo.addView(TextView(this).apply {
                    text = "Aguardando divulgação · ${duracaoCal(ev.dataHoraMs)}"
                    textSize = 9.5f
                    setTextColor(Color.parseColor("#38BDF8"))
                    includeFontPadding = false
                    setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 3), 0, 0)
                })
            }
            row.addView(conteudo)
            return row
        }

        fun renderCalendario(eventos: List<MarketData.CalendarioEvento>) {
            calEventosCache = eventos
            calLista.removeAllViews()
            if (eventos.isEmpty()) {
                calResumo.text = "Sem eventos por aqui agora."
                return
            }
            val agoraMs = System.currentTimeMillis()
            val proximoAlto = eventos.firstOrNull { it.impacto == "ALTO" && it.dataHoraMs > agoraMs }
            calResumo.text = if (proximoAlto != null) {
                "Próximo alto impacto: ${proximoAlto.moeda} ${proximoAlto.titulo} · " +
                    "${quandoCal(proximoAlto.dataHoraMs)} (${duracaoCal(proximoAlto.dataHoraMs)})"
            } else {
                "Sem evento de alto impacto nas próximas horas."
            }
            val base = when (filtroCal) {
                "ALTO IMPACTO" -> eventos.filter { it.impacto == "ALTO" }
                "RESULTADOS" -> eventos.filter { it.atual.isNotBlank() }
                else -> eventos
            }
            // Mostra de 6h atrás (resultados frescos) para frente, no máximo 80 linhas
            val visiveis = base.filter { it.dataHoraMs >= agoraMs - 6L * 60 * 60 * 1000 }
                .take(80)
                .ifEmpty { base.takeLast(20) }
            if (visiveis.isEmpty()) {
                calLista.addView(TextView(this).apply {
                    text = "Nenhum evento neste filtro agora."
                    textSize = 11f
                    setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
                    setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 8), 0, 0)
                })
                return
            }
            var diaAtual = ""
            for (ev in visiveis) {
                val chave = chaveDia(ev.dataHoraMs)
                if (chave != diaAtual) {
                    diaAtual = chave
                    calLista.addView(TextView(this).apply {
                        text = labelDia(ev.dataHoraMs)
                        textSize = 10f
                        setTextColor(CopilotDesignSystem.COLOR_PRIMARY)
                        setTypeface(android.graphics.Typeface.DEFAULT_BOLD)
                        letterSpacing = 0.08f
                        setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 10), 0, CopilotDesignSystem.dp(this@MainActivity, 2))
                    })
                }
                calLista.addView(linhaCalendario(ev))
            }
        }

        val calFiltersRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 3f
            setPadding(0, 0, 0, CopilotDesignSystem.dp(this@MainActivity, 4))
        }
        listOf("TODOS", "ALTO IMPACTO", "RESULTADOS").forEach { rotulo ->
            val ativoInicial = rotulo == filtroCal
            val chip = Button(this).apply {
                isAllCaps = false
                text = rotulo
                textSize = 9.5f
                setTypeface(android.graphics.Typeface.DEFAULT_BOLD)
                gravity = Gravity.CENTER
                minWidth = 0; minimumWidth = 0; minHeight = 0; minimumHeight = 0
                setPadding(0, 0, 0, 0)
                setTextColor(if (ativoInicial) Color.WHITE else CopilotDesignSystem.COLOR_TEXT_MUTED)
                background = GradientDrawable().apply {
                    setColor(Color.parseColor(if (ativoInicial) "#0EA5E9" else "#111B28"))
                    cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 8).toFloat()
                    setStroke(
                        CopilotDesignSystem.dp(this@MainActivity, 1),
                        if (ativoInicial) Color.parseColor("#38BDF8") else CopilotDesignSystem.COLOR_BORDER_SOFT
                    )
                }
                setOnClickListener {
                    filtroCal = rotulo
                    calChips.forEach { b ->
                        val on = b.text == rotulo
                        b.setTextColor(if (on) Color.WHITE else CopilotDesignSystem.COLOR_TEXT_MUTED)
                        (b.background as? GradientDrawable)?.setColor(
                            Color.parseColor(if (on) "#0EA5E9" else "#111B28")
                        )
                    }
                    renderCalendario(calEventosCache)
                }
            }
            calChips.add(chip)
            calFiltersRow.addView(chip, LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this, 32), 1f).apply {
                setMargins(CopilotDesignSystem.dp(this@MainActivity, 2), 0, CopilotDesignSystem.dp(this@MainActivity, 2), 0)
            })
        }
        calCard.addView(calFiltersRow, calCard.childCount - 1)
        v.addView(collapsibleOf("CALENDÁRIO ECONÔMICO", false, calCard))

        // ---------- NOTÍCIAS REAIS ----------
        val newsCard = CopilotDesignSystem.createCard(this)
        val newsTxt = TextView(this).apply {
            text = "Buscando notícias…"
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            setPadding(22, 4, 22, 10)
        }
        newsCard.addView(newsTxt)
        v.addView(collapsibleOf("NOTÍCIAS DO MERCADO", false, newsCard))

        // ---------- ANÁLISE DO MERCADO ----------
        val aiCard = CopilotDesignSystem.createCard(this)
        val aiStatus = TextView(this).apply {
            text = "Buscando o gráfico…"
            textSize = 10f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            typeface = android.graphics.Typeface.DEFAULT
            setLineSpacing(0f, 1.15f)
            setPadding(0, 0, 0, CopilotDesignSystem.dp(this@MainActivity, 8))
        }
        aiCard.addView(aiStatus)
        val aiNome = TextView(this).apply {
            text = "Analisando o mercado…"
            textSize = 17f
            setTypeface(android.graphics.Typeface.DEFAULT_BOLD)
            setTextColor(Color.parseColor("#38BDF8"))
            setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 2), 0, 0)
        }
        aiCard.addView(aiNome)
        val aiDirecao = TextView(this).apply {
            text = ""
            textSize = 13f
            setTypeface(android.graphics.Typeface.DEFAULT_BOLD)
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 2), 0, 0)
        }
        aiCard.addView(aiDirecao)
        val aiRegime = TextView(this).apply {
            text = ""
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 2), 0, 0)
        }
        aiCard.addView(aiRegime)
        val aiIndicadores = TextView(this).apply {
            text = ""
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            typeface = android.graphics.Typeface.DEFAULT
            setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 6), 0, 0)
        }
        aiCard.addView(aiIndicadores)
        val aiPlano = TextView(this).apply {
            text = ""
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setLineSpacing(0f, 1.15f)
            setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 4), 0, 0)
        }
        aiCard.addView(aiPlano)
        val aiConfianca = TextView(this).apply {
            text = ""
            textSize = 11f
            setTypeface(android.graphics.Typeface.DEFAULT_BOLD)
            setTextColor(Color.parseColor("#FCD34D"))
            setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 6), 0, CopilotDesignSystem.dp(this@MainActivity, 2))
        }
        aiCard.addView(aiConfianca)
        aiCard.addView(CopilotDesignSystem.createPrimaryButton(
            this, "↻ ANALISAR DE NOVO", Color.parseColor("#0EA5E9")
        ) {
            MarketData.limparCacheMercado()
            recarregarAbaMercado()
        })
        v.addView(collapsibleOf("ANÁLISE DO MERCADO", false, aiCard))

        // ---------- EMERGÊNCIA ----------
        val killCard = CopilotDesignSystem.createCard(this)
        killCard.addView(CopilotDesignSystem.createSectionTitle(this, "EMERGÊNCIA GLOBAL"))
        killCard.addView(CopilotDesignSystem.createPrimaryButton(
            this, "🛑 PARAR TUDO AGORA",
            CopilotDesignSystem.COLOR_ALERT
        ) {
            try {
                com.seuprojeto.copilot.automation.engine.CopilotMasterStopController
                    .pararCopilotCompletamente(this, false)
            } catch (_: Exception) {}
            CopilotCoreState.currentMode = CopilotMode.NORMAL
            CopilotCoreState.isSystemPaused = true
            stopService(Intent(this, MascotOverlayService::class.java))
            atualizarStatusPainel()
        })
        v.addView(killCard)

        scroll.addView(v)

        // ============ CARGA ASSÍNCRONA DE DADOS REAIS ============
        // ============ CARGA ASSÍNCRONA + ATUALIZAÇÃO CONTÍNUA ============
        // Recalcula cotações, candles, gráfico, IA, calendário e notícias.
        // Chamada ao abrir a aba e a cada 60s enquanto o Mercado estiver visível.
        fun carregarDados(forcar: Boolean = false) {
            Thread {
                val quotes = MarketData.fetchQuotes(forcar)
                val candles = MarketData.fetchCandles(focoAtivo, tfAtual, force = forcar)
                val eventos = MarketData.fetchCalendario(forcar)
                val noticias = MarketData.fetchNoticias(forcar)
                Handler(Looper.getMainLooper()).post {
                    if (geracao != mercadoGeracao || isFinishing || isDestroyed) return@post

                    // --- cotações reais ---
                    quoteViews.forEach { (nome, par) ->
                        val q = quotes[nome]
                        if (q != null) {
                            par.first.text = fmtPreco(q.preco)
                            val up = q.variacaoPct >= 0
                            par.second.text = "${if (up) "▲ +" else "▼ "}%.2f%%".format(q.variacaoPct)
                            par.second.setTextColor(Color.parseColor(if (up) "#22C55E" else "#EF4444"))
                        } else {
                            par.first.text = "—"
                            par.second.text = "sem dados"
                            par.second.setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
                        }
                    }
                    val agora = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
                    val totalAtivos = MarketData.UNIVERSO.values.sumOf { it.size }
                    updTxt.text = "Atualizado às $agora • toque em um ativo para ver o gráfico"
                    val grupoQuotes = ativos.mapNotNull { (n, _) -> quotes[n]?.let { n to it } }
                    val sortedUp = grupoQuotes.sortedByDescending { it.second.variacaoPct }
                    val sortedDown = grupoQuotes.sortedBy { it.second.variacaoPct }
                    val focoQ = quotes[focoAtivo]
                    val focoLine = if (focoQ != null) "Foco $focoAtivo: ${fmtPreco(focoQ.preco)} (${if (focoQ.variacaoPct>=0) "+" else ""}${"%.2f".format(focoQ.variacaoPct)}%)" else "Foco $focoAtivo: sem dados"
                    val altas = sortedUp.take(2).joinToString(" | ") { "${it.first} ${if (it.second.variacaoPct >= 0) "+" else ""}${"%.2f".format(it.second.variacaoPct)}%" }
                    val baixas = sortedDown.take(2).joinToString(" | ") { "${it.first} ${if (it.second.variacaoPct >= 0) "+" else ""}${"%.2f".format(it.second.variacaoPct)}%" }
                    evolucaoTxt.text = "$focoLine\nAltas: ${altas.ifBlank { "-" }}\nBaixas: ${baixas.ifBlank { "-" }}"
                    evolucaoTxt.setTextColor(CopilotDesignSystem.COLOR_TEXT)

                    // --- gráfico de candles ---
                    if (candles.close.size >= 2) {
                        chartView.setCandles(
                            candles.open, candles.high, candles.low, candles.close,
                            candles.volume, candles.times, candles.fonte,
                            MarketData.timeframe(candles.timeframe).rotulo
                        )
                        fun emaCalc(src: List<Double>, p: Int): Double {
                            if (src.isEmpty()) return 0.0
                            val k = 2.0 / (p + 1.0)
                            var e = src.first()
                            for (i in 1 until src.size) e = src[i]*k + e*(1-k)
                            return e
                        }
                        fun rsiCalc(src: List<Double>, p: Int): Double {
                            if (src.size <= p) return 50.0
                            var g=0.0; var l=0.0
                            for (i in src.size-p until src.size) {
                                val d = src[i]-src[i-1]
                                if (d>=0) g+=d else l-=d
                            }
                            val ag=g/p; val al=l/p
                            return if (al==0.0) 100.0 else 100.0 - (100.0/(1.0+ag/al))
                        }
                        val cList = candles.close
                        val ema20v = emaCalc(cList,20); val ema100v = emaCalc(cList,100); val rsi14v = rsiCalc(cList,14)
                        val lastPx = cList.last()
                        val trendTxt = when { ema20v>ema100v && lastPx>ema20v -> "Alta" ; ema20v<ema100v && lastPx<ema20v -> "Baixa" ; else -> "Neutro" }
                        indTxt.text = "EMA20: ${fmtPreco(ema20v)}\nEMA100: ${fmtPreco(ema100v)}\nRSI(14): ${"%.1f".format(rsi14v)}\nTendência: $trendTxt\nCandles: ${cList.size}"
                        indTxt.setTextColor(CopilotDesignSystem.COLOR_TEXT)
                        val ultimaData = candles.times.lastOrNull()?.takeIf { it > 0L }?.let {
                            java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(java.util.Date(it))
                        } ?: "—"
                        aiStatus.text = "Atualizado · última $ultimaData"
                        aiStatus.setTextColor(CopilotDesignSystem.COLOR_SUCCESS)
                    } else {
                        aiStatus.text = "Sem dados agora. Tentaremos de novo em instantes."
                        aiStatus.setTextColor(Color.parseColor("#F59E0B"))
                        aiNome.text = "SEM DADOS AGORA"
                        aiNome.setTextColor(Color.parseColor("#F59E0B"))
                        aiDirecao.text = "—"
                        aiDirecao.setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
                        aiRegime.text = "Precisamos de mais dados para analisar."
                        aiIndicadores.text = ""
                        aiPlano.text = "Verifique sua conexão e toque em ANALISAR DE NOVO."
                        aiConfianca.text = ""
                    }

                    // --- setup da IA sobre os candles reais ---
                    val setup = TechnicalAnalysis.analisar(candles.open, candles.high, candles.low, candles.close)
                    when {
                        setup != null -> {
                            val dirColor = if (setup.direcao == "COMPRA") "#22C55E" else if (setup.direcao == "VENDA") "#EF4444" else "#94A3B8"
                            val seta = when (setup.direcao) {
                                "COMPRA" -> "▲ COMPRA"
                                "VENDA" -> "▼ VENDA"
                                else -> "● NEUTRO"
                            }
                            aiNome.text = setup.nome
                            aiNome.setTextColor(Color.parseColor("#38BDF8"))
                            aiDirecao.text = seta
                            aiDirecao.setTextColor(Color.parseColor(dirColor))
                            aiRegime.text = "Mercado: ${setup.regime}"
                            aiIndicadores.text = ""
                            aiPlano.text = if (setup.entrada > 0 && setup.stopLoss > 0)
                                "${setup.explicacao}\nEntrada %s · SL %s · TP %s".format(
                                    fmtPreco(setup.entrada), fmtPreco(setup.stopLoss), fmtPreco(setup.takeProfit)
                                )
                            else setup.explicacao
                            aiConfianca.text = "Confiança: ${setup.confianca}%"
                            logMercado("IA: ${setup.nome} (${setup.direcao}) conf. ${setup.confianca}%")
                        }
                        candles.close.size in 1..29 -> {
                            aiNome.text = "AGUARDANDO DADOS"
                            aiNome.setTextColor(Color.parseColor("#F59E0B"))
                            aiDirecao.text = "—"
                            aiRegime.text = "Precisamos de mais dados para analisar."
                            aiIndicadores.text = ""
                            aiPlano.text = "Troque o ativo ou toque em ANALISAR DE NOVO."
                            aiConfianca.text = ""
                        }
                    }

                    // --- calendário econômico real (agrupado por dia, com resultado) ---
                    renderCalendario(eventos)

                    // --- notícias reais ---
                    if (noticias.isEmpty()) {
                        newsTxt.text = "Sem notícias agora."
                    } else {
                        val links = noticias.take(6)
                        newsTxt.text = links.joinToString("\n\n") { n ->
                            val fonteNoticia = n.fonte.ifBlank { "Google News" }
                            "• ${n.titulo}\n   $fonteNoticia"
                        }
                        newsTxt.isClickable = true
                        newsTxt.setOnClickListener {
                            links.firstOrNull()?.let { n ->
                                try { startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(n.link))) } catch (_: Exception) {}
                            }
                        }
                    }

                    logMercado("Cotações atualizadas · ${quotes.size} ativos")
                    if (eventos.isNotEmpty()) logMercado("Calendário: ${eventos.size} eventos reais desta semana")
                    if (noticias.isNotEmpty()) logMercado("Notícias: ${noticias.size} manchetes reais")
                }
            }.start()
        }

        carregarDados()

        // Atualização contínua: só continua enquanto esta aba existir e estiver visível.
        val handlerMercado = Handler(Looper.getMainLooper())
        val atualizador = object : Runnable {
            override fun run() {
                // Para de vez quando a aba é reconstruída ou a Activity morre;
                // apenas pausa (e continua agendado) quando o usuário está em outra aba.
                if (geracao != mercadoGeracao || isFinishing || isDestroyed) return
                if (currentTab == 2) carregarDados()
                handlerMercado.postDelayed(this, 60_000L)
            }
        }
        mercadoAutoRunnable = atualizador
        handlerMercado.postDelayed(atualizador, 60_000L)

        return scroll
    }

    private fun impactoOrdem(impacto: String): Int = when (impacto) {
        "High" -> 0; "Medium" -> 1; else -> 2
    }
    /** Recarrega a aba Mercado (mantém a seleção da aba atual). */
    private fun recarregarAbaMercado() {
        val parent = tabMercado.parent as? FrameLayout ?: return
        // Mantém a posição de rolagem: trocar timeframe/ativo não deve voltar ao topo
        val scrollAnterior = tabMercado.scrollY
        val novo = buildTabMercadoSave()
        // Sem flash: adiciona a nova aba por cima e só depois remove a antiga
        parent.addView(novo)
        parent.removeView(tabMercado)
        tabMercado = novo
        selectTab(currentTab)
        novo.post { novo.scrollTo(0, scrollAnterior) }
    }

    /** Envia comando de texto livre para o Hub (/neural/executar). */
    private fun abrirMetaTrader() {
        try {
            val intent = packageManager.getLaunchIntentForPackage("net.metaquotes.metatrader5")
            if (intent != null) {
                startActivity(intent)
            } else {
                aviso("MetaTrader 5 não está instalado neste celular.")
            }
        } catch (_: Exception) {
            aviso("Não foi possível abrir o MetaTrader 5.")
        }
    }

    /** Consulta o status REAL da fila MT5 no Hub e mostra no card de operação. */
    /** Status rápido e limpo da ponte MT5: apenas Conectado / Aguardando. */
    private fun consultarPonteMt5Simples(info: android.widget.TextView) {
        info.text = "Verificando…"
        val main = android.os.Handler(android.os.Looper.getMainLooper())
        Thread {
            val base = DynamicEndpointManager.getUrl(this)
            val token = DynamicEndpointManager.getToken(this)
            try {
                val req = okhttp3.Request.Builder().url("$base/mt5/status")
                    .addHeader("x-token", token).get().build()
                OkHttpClient().newCall(req).execute().use { res ->
                    val ok = res.isSuccessful
                    main.post {
                        info.text = if (ok) "● Conectado e sincronizado" else "Conectando…"
                        info.setTextColor(if (ok) CopilotDesignSystem.COLOR_SUCCESS else CopilotDesignSystem.COLOR_TEXT_MUTED)
                    }
                }
            } catch (_: Exception) {
                main.post {
                    info.text = "Conectando…"
                    info.setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
                }
            }
        }.start()
    }

    private fun consultarMt5(info: android.widget.TextView) {
        info.text = "Verificando conexão…"
        val main = android.os.Handler(android.os.Looper.getMainLooper())
        Thread {
            val base = DynamicEndpointManager.getUrl(this)
            val token = DynamicEndpointManager.getToken(this)
            try {
                val req = okhttp3.Request.Builder().url("$base/mt5/status")
                    .addHeader("x-token", token).get().build()
                OkHttpClient().newCall(req).execute().use { res ->
                    val corpo = res.body?.string().orEmpty().ifEmpty { "{}" }
                    val json = JSONObject(corpo)
                    val fila = json.optInt("fila_mt5", -1)
                    val parada = json.optBoolean("emergency_stop", false)
                    main.post {
                        info.text = buildString {
                            append(if (res.isSuccessful) "● Tudo pronto para operar" else "Conectando…").append('\n')
                            if (fila >= 0) append("Ordens na fila: $fila").append('\n')
                            if (parada) append("Operações pausadas")
                        }
                    }
                }
            } catch (_: Exception) {
                main.post { info.text = "Sem conexão agora. Tente de novo em instantes." }
            }
        }.start()
    }

    /** Teste rápido do servidor MCP configurado (URL + token digitados). */
    private fun buildMissoesPlanosCompactCard(): LinearLayout {
        val card = CopilotDesignSystem.createCard(this)
        card.addView(CopilotDesignSystem.createSectionTitle(this, "PLANOS & MISSÕES"))
        // Planos 4x1
        val planoRow = CopilotDesignSystem.createGridRow(this, 4)
        val planoAtivo = com.seuprojeto.copilot.domain.rpg.ProgressionMissionsAndPlansEngine.obterPlanoAtivo(this)
        com.seuprojeto.copilot.domain.rpg.PlanoJornada.values().forEach { plano ->
            val sel = plano.id == planoAtivo.id
            val b = CopilotDesignSystem.createChoiceChip(this, "${plano.icone} ${plano.nome}", sel, CopilotDesignSystem.COLOR_PRIMARY) {
                com.seuprojeto.copilot.domain.rpg.ProgressionMissionsAndPlansEngine.selecionarPlanoJornada(this, plano)
                recarregarAbaArena()
            }
            b.textSize = 10f
            planoRow.addView(b, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(2,2,2,2) })
        }
        card.addView(planoRow)

        // Passivas por nível (1 linha por item)
        card.addView(CopilotDesignSystem.createSectionTitle(this, "PASSIVAS POR NÍVEL"))
        com.seuprojeto.copilot.domain.rpg.ProgressionMissionsAndPlansEngine.obterPassivasDesbloqueadas(this).forEach { (p, ok) ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = android.view.Gravity.CENTER_VERTICAL; setPadding(0,6,0,6) }
            row.addView(TextView(this).apply { text = if (ok) "${p.icone} ${p.nome}" else "🔒 ${p.nome}"; textSize=11f; setTextColor(if(ok) CopilotDesignSystem.COLOR_TEXT else CopilotDesignSystem.COLOR_TEXT_MUTED); layoutParams=LinearLayout.LayoutParams(0,-2,1f) })
            row.addView(TextView(this).apply { text = if (ok) "ATIVA" else "Nv.${p.nivelDesbloqueio}"; textSize=10f; setTypeface(null, android.graphics.Typeface.BOLD); setTextColor(if(ok) CopilotDesignSystem.COLOR_SUCCESS else CopilotDesignSystem.COLOR_TEXT_MUTED) })
            card.addView(row)
        }

        // Missões por ciclo
        card.addView(CopilotDesignSystem.createSectionTitle(this, "MISSÕES"))
        val ciclos = com.seuprojeto.copilot.domain.rpg.CicloMissao.values()
        var cicloSel = ciclos.first()
        val chipsCiclo = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val listaMissoes = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        fun renderMissoes() {
            listaMissoes.removeAllViews()
            com.seuprojeto.copilot.domain.rpg.ProgressionMissionsAndPlansEngine.MISSOES_TEMPORAIS.filter { it.ciclo == cicloSel }.forEach { m ->
                val (prog, pronta, coletada) = com.seuprojeto.copilot.domain.rpg.ProgressionMissionsAndPlansEngine.obterStatusMissao(this, m)
                val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = android.view.Gravity.CENTER_VERTICAL; setPadding(0,6,0,6) }
                row.addView(TextView(this).apply { text = "${m.tituloCurto} · ${prog}/${m.meta}"; textSize=11f; setTextColor(CopilotDesignSystem.COLOR_TEXT); layoutParams=LinearLayout.LayoutParams(0,-2,1f) })
                val btn = TextView(this).apply {
                    text = when { coletada -> "OK"; pronta -> "Coletar"; else -> "+${m.xpRecompensa}XP" }
                    textSize=10f; setTypeface(null, android.graphics.Typeface.BOLD)
                    setPadding(14,8,14,8)
                    setTextColor(if (pronta) Color.WHITE else CopilotDesignSystem.COLOR_TEXT_MUTED)
                    background = android.graphics.drawable.GradientDrawable().apply { cornerRadius = 14f; setColor(if (pronta) CopilotDesignSystem.COLOR_SUCCESS else Color.parseColor("#182235")) }
                    if (pronta) setOnClickListener { com.seuprojeto.copilot.domain.rpg.ProgressionMissionsAndPlansEngine.coletarRecompensaMissao(this@MainActivity, m); recarregarAbaArena() }
                }
                row.addView(btn)
                listaMissoes.addView(row)
            }
        }
        fun refreshChips() {
            chipsCiclo.removeAllViews()
            ciclos.forEach { c ->
                val sel = c == cicloSel
                val b = CopilotDesignSystem.createChoiceChip(this, c.labelCurto, sel, CopilotDesignSystem.COLOR_PRIMARY) { cicloSel = c; refreshChips(); renderMissoes() }
                b.textSize = 10f
                chipsCiclo.addView(b, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(2,2,2,2) })
            }
        }
        refreshChips(); renderMissoes()
        card.addView(chipsCiclo)
        card.addView(listaMissoes)
        return card
    }

    private fun buildAparenciaClassesCard(onRefresh: () -> Unit): LinearLayout {
        val v = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        fun selecionadoBg(sel: Boolean, corBorda: Int = CopilotDesignSystem.COLOR_PRIMARY): GradientDrawable =
            GradientDrawable().apply {
                setColor(if (sel) Color.parseColor("#172554") else Color.parseColor("#0D1424"))
                cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 12).toFloat()
                setStroke(
                    CopilotDesignSystem.dp(this@MainActivity, if (sel) 2 else 1),
                    if (sel) corBorda else CopilotDesignSystem.COLOR_BORDER
                )
            }

        fun criarGrid(colunas: Int): GridLayout = GridLayout(this).apply { columnCount = colunas; useDefaultMargins = false }

        data class OptCard(val card: LinearLayout, val title: TextView, val sub: TextView?, val bar: android.view.View?, val cor: Int, val key: String)

        fun cardOpcao(titulo: String, subtitulo: String?, selecionado: Boolean, corDestaque: Int, onClick: () -> Unit): Pair<LinearLayout, OptCard> {
            val title = TextView(this@MainActivity).apply {
                text = titulo; textSize = 10.5f; gravity = Gravity.CENTER
                setTypeface(if (selecionado) Typeface.DEFAULT_BOLD else Typeface.DEFAULT)
                setTextColor(if (selecionado) Color.WHITE else CopilotDesignSystem.COLOR_TEXT); maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                includeFontPadding = false
            }
            var subTv: TextView? = null
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
                background = selecionadoBg(selecionado, corDestaque)
                setPadding(6, 5, 6, 5); isClickable = true; isFocusable = true
                addView(title)
                if (!subtitulo.isNullOrBlank()) {
                    subTv = TextView(this@MainActivity).apply {
                        text = subtitulo; textSize = 8.5f; gravity = Gravity.CENTER
                        setTextColor(if (selecionado) Color.parseColor("#BFDBFE") else CopilotDesignSystem.COLOR_TEXT_MUTED)
                        setPadding(0, 1, 0, 0); maxLines = 1
                        ellipsize = android.text.TextUtils.TruncateAt.END
                        includeFontPadding = false
                    }
                    addView(subTv)
                }
                setOnClickListener { onClick() }
            }
            return card to OptCard(card, title, subTv, null, corDestaque, titulo)
        }

        fun aplicarSel(opt: OptCard, sel: Boolean, subTexto: String? = null) {
            opt.card.background = selecionadoBg(sel, opt.cor)
            opt.title.setTypeface(if (sel) Typeface.DEFAULT_BOLD else Typeface.DEFAULT)
            opt.title.setTextColor(if (sel) Color.WHITE else CopilotDesignSystem.COLOR_TEXT)
            opt.sub?.let { it.text = subTexto ?: it.text; it.setTextColor(if (sel) Color.parseColor("#BFDBFE") else CopilotDesignSystem.COLOR_TEXT_MUTED) }
            opt.bar?.setBackgroundColor(if (sel) opt.cor else Color.parseColor("#334155"))
        }

        val cardCorpos = CopilotDesignSystem.createCard(this)
        cardCorpos.addView(CopilotDesignSystem.createSectionTitle(this, "ESCOLHA SEU CORPO"))
        val gridCorpos = criarGrid(colunasArena())
        val corpoOpts = mutableListOf<Pair<MascotCorpo, OptCard>>()
        val corpoSelecionadoId = CopilotSettings.corpoId
        MascotCorpo.values().forEachIndexed { idx, corpo ->
            val tipoCompativel = when (corpo) {
                MascotCorpo.ROBO_PEQUENO -> TiposMascote.ROBO
                MascotCorpo.GATA_FOFINHA -> TiposMascote.GATA
                MascotCorpo.DRAGAO_MIRIM -> TiposMascote.DRAGAO
                MascotCorpo.ALIEN_VERDE -> TiposMascote.ALIEN
                MascotCorpo.ASTRONAUTA_ESPACO -> TiposMascote.ASTRONAUTA
                MascotCorpo.ANJO_LUMINOSO -> TiposMascote.ANJO
                MascotCorpo.NINJA_SOMBRA -> TiposMascote.NINJA
                MascotCorpo.CIBORGUE_DOURADO -> TiposMascote.CIBORGUE
                MascotCorpo.FADA_NATUREZA -> TiposMascote.FADA
                MascotCorpo.SAMURAI_ETERNO -> TiposMascote.SAMURAI
                MascotCorpo.DEMONIO_FOGO -> TiposMascote.DEMONIO
                MascotCorpo.MAGO_COSMICO -> TiposMascote.MAGO
            }
            val selecionado = if (corpoSelecionadoId.isNotBlank()) corpoSelecionadoId == corpo.id else CopilotSettings.tipoIndex == tipoCompativel.ordinal
            val (card, opt) = cardOpcao(corpo.rotulo, "Nível ${corpo.nivelMinimo}", selecionado, Color.parseColor("#3B82F6")) {
                CopilotSettings.corpoId = corpo.id
                CopilotSettings.tipoIndex = tipoCompativel.ordinal
                try { getSharedPreferences("copilot_body_shape_v12", MODE_PRIVATE).edit().putBoolean("corpo_completo_ativo", false).apply() } catch (_: Exception) {}
                MascotOverlayService.instance?.aplicarConfiguracoes()
                corpoOpts.forEach { (c, o) -> aplicarSel(o, CopilotSettings.corpoId == c.id) }
                onRefresh()
            }
            corpoOpts.add(corpo to opt)
            val lp = GridLayout.LayoutParams().apply { width = 0; height = GridLayout.LayoutParams.WRAP_CONTENT; columnSpec = GridLayout.spec(idx % colunasArena(), 1f); rowSpec = GridLayout.spec(idx / colunasArena()); setMargins(4,4,4,4) }
            gridCorpos.addView(card, lp)
        }
        cardCorpos.addView(gridCorpos)
        cardCorpos.addView(android.view.View(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, CopilotDesignSystem.dp(this@MainActivity, 1)).apply { setMargins(16, 12, 16, 0) }
            setBackgroundColor(CopilotDesignSystem.COLOR_BORDER)
        })

        cardCorpos.addView(CopilotDesignSystem.createSectionTitle(this, "ESCOLHA SUAS CORES"))
        val gridPaletas = criarGrid(colunasArena())
        val paletaOpts = mutableListOf<Pair<Int, OptCard>>()
        MascoteArte.PALETAS.forEachIndexed { idx, paleta ->
            val selecionado = CopilotSettings.paletaIndex == idx
            val (card, optBase) = cardOpcao(paleta.nome, if (selecionado) "Em uso" else "", selecionado, paleta.olho) {
                CopilotSettings.paletaIndex = idx
                MascotOverlayService.instance?.aplicarConfiguracoes()
                paletaOpts.forEach { (i, o) -> aplicarSel(o, CopilotSettings.paletaIndex == i, if (CopilotSettings.paletaIndex == i) "Em uso" else "") }
                onRefresh()
            }
            val barraCor = android.view.View(this).apply {
                setBackgroundColor(paleta.olho)
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, CopilotDesignSystem.dp(this@MainActivity, 4)).apply { setMargins(0, 6, 0, 0) }
            }
            card.addView(barraCor)
            val opt = optBase.copy(bar = barraCor)
            paletaOpts.add(idx to opt)
            val lp = GridLayout.LayoutParams().apply { width = 0; height = GridLayout.LayoutParams.WRAP_CONTENT; columnSpec = GridLayout.spec(idx % colunasArena(), 1f); rowSpec = GridLayout.spec(idx / colunasArena()); setMargins(4,4,4,4) }
            gridPaletas.addView(card, lp)
        }
        cardCorpos.addView(gridPaletas)
        v.addView(cardCorpos)

        val cardClasses = CopilotDesignSystem.createCard(this)
        cardClasses.addView(CopilotDesignSystem.createSectionTitle(this, "CLASSES & EMBLEMAS"))
        val gridClasses = criarGrid(colunasArena())
        val classeOpts = mutableListOf<Pair<MascotClass, OptCard>>()
        MascotClass.values().forEachIndexed { idx, cls ->
            val selecionado = MascotWardrobe.byId(CopilotSettings.classe).id == cls.id
            val (card, opt) = cardOpcao("${cls.emblema} ${cls.rotulo}", if (selecionado) "Em uso" else "", selecionado, cls.cor) {
                CopilotSettings.classe = cls.id
                try { com.seuprojeto.copilot.ui.design.ClassAndEmblemVisualOverlay.definirClasseVisual(this@MainActivity, cls.id) } catch (_: Exception) {}
                MascotOverlayService.instance?.aplicarConfiguracoes()
                // redesenhar vitrine + mascote ao vivo
                try { com.seuprojeto.copilot.MascotOverlayService.atualizarAparenciaAoVivo() } catch (_: Exception) {}
                classeOpts.forEach { (c, o) -> aplicarSel(o, MascotWardrobe.byId(CopilotSettings.classe).id == c.id, if (MascotWardrobe.byId(CopilotSettings.classe).id == c.id) "Em uso" else "") }
                onRefresh()
            }
            classeOpts.add(cls to opt)
            val lp = GridLayout.LayoutParams().apply { width = 0; height = GridLayout.LayoutParams.WRAP_CONTENT; columnSpec = GridLayout.spec(idx % colunasArena(), 1f); rowSpec = GridLayout.spec(idx / colunasArena()); setMargins(4,4,4,4) }
            gridClasses.addView(card, lp)
        }
        cardClasses.addView(gridClasses)
        v.addView(cardClasses)

        val cardRoupas = CopilotDesignSystem.createCard(this)
        cardRoupas.addView(CopilotDesignSystem.createSectionTitle(this, "ROUPAS & TRAJES"))
        val gridRoupas = criarGrid(colunasArena())
        val roupaOpts = mutableListOf<Pair<MascotRoupa, OptCard>>()
        MascotRoupa.values().forEachIndexed { idx, roupa ->
            val selecionado = CopilotSettings.roupaId == roupa.id
            val (card, opt) = cardOpcao(roupa.rotulo, "${roupa.descricao} • Nível ${roupa.nivelMinimo}", selecionado, Color.parseColor("#F59E0B")) {
                CopilotSettings.roupaId = roupa.id
                com.seuprojeto.copilot.ui.design.OutfitAndArmorRenderer.invalidarCache()
                MascotOverlayService.instance?.aplicarConfiguracoes()
                roupaOpts.forEach { (r, o) -> aplicarSel(o, CopilotSettings.roupaId == r.id) }
                onRefresh()
            }
            roupaOpts.add(roupa to opt)
            val lp = GridLayout.LayoutParams().apply { width = 0; height = GridLayout.LayoutParams.WRAP_CONTENT; columnSpec = GridLayout.spec(idx % colunasArena(), 1f); rowSpec = GridLayout.spec(idx / colunasArena()); setMargins(4,4,4,4) }
            gridRoupas.addView(card, lp)
        }
        cardRoupas.addView(gridRoupas)
        v.addView(cardRoupas)

        return v
    }

    // ABA 4: AJUSTES
    // =====================================================================
    /** Card colapsável: header com título + chevron (▸/▾) que expande/colapsa o conteúdo. */
    private fun collapsibleOf(sectionTitle: String, defaultOpen: Boolean, card: LinearLayout): LinearLayout {
        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, CopilotDesignSystem.dp(this@MainActivity, 14)) }
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            isClickable = true
            isFocusable = true
            setPadding(
                CopilotDesignSystem.dp(this@MainActivity, 6),
                CopilotDesignSystem.dp(this@MainActivity, 10),
                CopilotDesignSystem.dp(this@MainActivity, 6),
                CopilotDesignSystem.dp(this@MainActivity, 10)
            )
        }
        val titulo = TextView(this).apply {
            text = sectionTitle.uppercase()
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            letterSpacing = 0.12f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val chevron = TextView(this).apply {
            text = if (defaultOpen) "▾" else "▸"
            textSize = 16f
            setTextColor(CopilotDesignSystem.COLOR_PRIMARY)
            gravity = Gravity.CENTER
        }
        header.addView(titulo)
        header.addView(chevron)
        header.setOnClickListener {
            card.visibility = if (card.visibility == android.view.View.GONE) android.view.View.VISIBLE else android.view.View.GONE
            chevron.text = if (card.visibility == android.view.View.VISIBLE) "▾" else "▸"
        }
        wrapper.addView(header)

        card.visibility = if (defaultOpen) android.view.View.VISIBLE else android.view.View.GONE
        card.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        wrapper.addView(card)
        return wrapper
    }


    // ========== ABA TERMINAL / AGENTE / MCP / PC / ANDROID ==========
    private var terminalTabManager: com.seuprojeto.copilot.ui.design.MultiTabTerminalManager? = null
    /** Sugestão contextual chamada ao abrir a aba Terminal (preenchida em buildTabTerminalContent). */
    private var atualizarSugestaoTerminal: (() -> Unit)? = null
    /** Próximos passos em 1 toque, atualizados após cada comando do Terminal. */
    private var atualizarSugestoesTerminal: ((String) -> Unit)? = null
    private var terminalAjudaAberta = false
    private var onAjudaTerminalAberta: (() -> Unit)? = null
    private fun appendTerminalLog(line: String) {
        val ts = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
        val txt = "[" + ts + "] " + line + "\n"
        val mgr = terminalTabManager
        if (mgr != null) {
            val aba = mgr.obterAbaAtiva()
            aba.bufferSaida.append(txt)
            if (aba.bufferSaida.length > 12000) aba.bufferSaida.delete(0, aba.bufferSaida.length - 9000)
        }
    }
    private fun terminalLogText(): String {
        val mgr = terminalTabManager ?: return ""
        return mgr.obterAbaAtiva().bufferSaida.toString()
    }
    private fun clearTerminalLog() {
        val mgr = terminalTabManager ?: return
        mgr.obterAbaAtiva().bufferSaida.clear()
    }

    private val terminalHistory = mutableListOf<String>()

    private fun buildTabTerminalContent(): LinearLayout {
        val v = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(CopilotDesignSystem.dp(this@MainActivity,14), CopilotDesignSystem.dp(this@MainActivity,16), CopilotDesignSystem.dp(this@MainActivity,14), CopilotDesignSystem.dp(this@MainActivity,24))
            setBackgroundColor(CopilotDesignSystem.COLOR_BG)
        }

        fun card(): LinearLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.parseColor("#0F1724"))
                cornerRadius = CopilotDesignSystem.dp(this@MainActivity,16).toFloat()
                setStroke(CopilotDesignSystem.dp(this@MainActivity,1), Color.parseColor("#1E2D42"))
            }
            setPadding(CopilotDesignSystem.dp(this@MainActivity,14), CopilotDesignSystem.dp(this@MainActivity,14), CopilotDesignSystem.dp(this@MainActivity,14), CopilotDesignSystem.dp(this@MainActivity,14))
            layoutParams = LinearLayout.LayoutParams(-1,-2).apply { bottomMargin = CopilotDesignSystem.dp(this@MainActivity,12) }
        }
        fun label(t:String, sz:Float=12f, c:Int=CopilotDesignSystem.COLOR_TEXT_MUTED, bold:Boolean=false): TextView = TextView(this).apply {
            text=t; textSize=sz; setTextColor(c); if(bold) setTypeface(typeface, android.graphics.Typeface.BOLD); setLineSpacing(0f,1.2f)
        }

        val head = card()
        head.addView(label("COPILOT IDE", 18f, Color.parseColor("#E6EDF7"), true))
        val telemetry = label("● modelo: ... · contexto: 0% · workspace: MQL5", 11f, Color.parseColor("#7DD3FC"), true)
        head.addView(telemetry)
        fun refreshTelemetry() {
            val st = com.seuprojeto.copilot.automation.engine.FreeModels2026Router.statusAtual
            telemetry.text = "● ${st.modeloAtivo} · Contexto: ${st.percentualUso}% (${st.tokensUsados}/${st.limiteContexto}) · main"
        }
        val status = label("● Pronto • Auditoria ativa • Guardas ativas", 12f, Color.parseColor("#34D399"), true)
        status.setPadding(0, CopilotDesignSystem.dp(this,8), 0, 0)
        head.addView(status)
        val modelSelectorBar = com.seuprojeto.copilot.ui.design.TerminalModelsShowcasePanel.criarBarraSeletorModelosTerminal(this) {
            try { refreshTelemetry() } catch (_: Exception) {}
        }
        modelSelectorBar.layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = CopilotDesignSystem.dp(this@MainActivity, 8) }
        head.addView(modelSelectorBar)
        v.addView(head)
        refreshTelemetry()

        val ide = card()
        var outRef: TextView? = null
        val tabMgr = com.seuprojeto.copilot.ui.design.MultiTabTerminalManager(this) { aba ->
            try { outRef?.text = if (aba.bufferSaida.isEmpty()) "$ copilot agent --workspace MQL5\nDigite /help para ver comandos." else aba.bufferSaida.toString().takeLast(12000) } catch (_: Exception) {}
        }
        terminalTabManager = tabMgr
        ide.addView(tabMgr.viewBarraAbas)
        val tabsRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; layoutParams = LinearLayout.LayoutParams(-1,-2).apply { topMargin = CopilotDesignSystem.dp(this@MainActivity,2) } }
        var currentMode = "OUTPUT"
        val out = TextView(this).apply {
            text = "$ copilot agent --workspace MQL5\nDigite comando, /models, /mcp, /rules, /undo, /compact, /push."
            textSize = 12f; typeface = android.graphics.Typeface.MONOSPACE
            setTextColor(Color.parseColor("#B7F7C6"))
            setPadding(CopilotDesignSystem.dp(this@MainActivity,12), CopilotDesignSystem.dp(this@MainActivity,12), CopilotDesignSystem.dp(this@MainActivity,12), CopilotDesignSystem.dp(this@MainActivity,12))
            setTextIsSelectable(true)
            background = android.graphics.drawable.GradientDrawable().apply { setColor(Color.parseColor("#07111D")); cornerRadius = CopilotDesignSystem.dp(this@MainActivity,12).toFloat(); setStroke(CopilotDesignSystem.dp(this@MainActivity,1), Color.parseColor("#16324A")) }
        }
        outRef = out
        val outScroll = ScrollView(this).apply {
            addView(out)
            // Ocupa o espaco util restante; minHeight preserva a leitura quando o
            // container e medido em modo UNSPECIFIED (ScrollView externa).
            layoutParams = LinearLayout.LayoutParams(-1, 0, 1f).apply {
                topMargin = CopilotDesignSystem.dp(this@MainActivity,10)
                minimumHeight = CopilotDesignSystem.dp(this@MainActivity,220)
            }
        }
        if (terminalLogText().isEmpty()) {
            try { appendTerminalLog(com.seuprojeto.copilot.ui.design.TerminalUserHelper.gerarBoasVindasInterativa("Piloto")) } catch (_: Exception) {}
        }
        fun refreshOut() { val tl = terminalLogText(); out.text = if (tl.isEmpty()) "$ copilot agent --workspace MQL5\nDigite /help para ver comandos." else tl.takeLast(12000) }
        // Ponte UI <-> daemon em segundo plano / cofre de sessões (sem tocar na UI fora da thread principal).
        fun registrarEstadoTerminal() {
            try {
                com.seuprojeto.copilot.automation.engine.TerminalSessionVault.registrarEstadoAbas(
                    tabMgr.listarAbas(), tabMgr.abaAtivaId, tabMgr.mapearLogs()
                )
            } catch (_: Exception) {}
        }
        registrarEstadoTerminal()

        com.seuprojeto.copilot.automation.engine.PersistentTerminalDaemon.abaAtivaProvider = { tabMgr.abaAtivaId }
        val tamanhosDaemonPorAba = mutableMapOf<Int, Int>()
        com.seuprojeto.copilot.automation.engine.PersistentTerminalDaemon.onAtualizacaoTerminalLive = { abaId, textoCompleto ->
            runOnUiThread {
                val inicio = tamanhosDaemonPorAba[abaId] ?: 0
                val trechoNovo = if (textoCompleto.length >= inicio) textoCompleto.substring(inicio) else textoCompleto
                tamanhosDaemonPorAba[abaId] = textoCompleto.length
                if (trechoNovo.isNotBlank()) tabMgr.adicionarLinhaNaAba(abaId, trechoNovo.trimEnd())
                registrarEstadoTerminal()
                if (tabMgr.abaAtivaId == abaId) {
                    refreshOut()
                    outScroll.post { outScroll.fullScroll(android.view.View.FOCUS_DOWN) }
                }
            }
        }
        com.seuprojeto.copilot.automation.engine.TerminalSessionVault.restauradorUi = { id, titulo, conteudoLog, ativa ->
            runOnUiThread {
                tabMgr.restaurarAba(id, titulo, conteudoLog, ativa)
                registrarEstadoTerminal()
                refreshOut()
                status.text = "● Sessão restaurada"
                status.setTextColor(Color.parseColor("#34D399"))
            }
        }

        fun renderLogs() {
            try {
                val ev = com.seuprojeto.copilot.data.memory.CentralEventHub.listarPorFiltro(null, 50).joinToString("\n") { e -> "[${e.categoria}] ${e.titulo}: ${e.detalhe}" }
                val scr = com.seuprojeto.copilot.ScreenEventLog.snapshot().takeLast(30).joinToString("\n")
                out.text = "=== LOGS UNIFICADOS ===\n-- CentralEventHub --\n${ev.ifBlank { "(vazio)" }}\n\n-- ScreenEventLog --\n${scr.ifBlank { "(vazio)" }}"
            } catch (e: Exception) { out.text = "ERRO logs: ${e.message}" }
        }
        fun setMode(m: String) { currentMode = m; if (m == "LOGS") renderLogs() else if (m == "ARQUIVOS") out.text = "Use /search, listar arquivos, git status, ou comandos do agente." else refreshOut() }
        fun modeBtn(t:String): Button = Button(this).apply {
            text=t; isAllCaps=false; textSize=11f; setTypeface(typeface, android.graphics.Typeface.BOLD)
            background = android.graphics.drawable.GradientDrawable().apply { setColor(Color.parseColor("#111B2A")); cornerRadius = CopilotDesignSystem.dp(this@MainActivity,10).toFloat(); setStroke(CopilotDesignSystem.dp(this@MainActivity,1), Color.parseColor("#24364D")) }
            setTextColor(Color.parseColor("#B6C7DD"))
            layoutParams = LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this@MainActivity,36), 1f).apply { marginEnd = CopilotDesignSystem.dp(this@MainActivity,6) }
            setOnClickListener {
                for (i in 0 until tabsRow.childCount) { val b=tabsRow.getChildAt(i) as? Button ?: continue; val sel=b.text.toString()==t; b.setTextColor(if(sel) Color.WHITE else Color.parseColor("#B6C7DD")); (b.background as? android.graphics.drawable.GradientDrawable)?.setColor(if(sel) Color.parseColor("#1D4ED8") else Color.parseColor("#111B2A")) }
                setMode(t)
            }
        }
        val bOut=modeBtn("OUTPUT"); val bLogs=modeBtn("LOGS"); val bFiles=modeBtn("ARQUIVOS"); (bFiles.layoutParams as LinearLayout.LayoutParams).marginEnd=0
        tabsRow.addView(bOut); tabsRow.addView(bLogs); tabsRow.addView(bFiles)
        ide.addView(tabsRow)
        ide.addView(outScroll)

        val hintSugestao = TextView(this).apply {
            text = ""
            textSize = 11f
            setTextColor(Color.parseColor("#64748B"))
            visibility = android.view.View.GONE
            setPadding(4, 4, 4, 0)
        }
        ide.addView(hintSugestao)

        val input = android.widget.EditText(this).apply {
            hint = "Digite um comando..."
            // Campo explicitamente focável e identificável por acessibilidade/uiautomator.
            contentDescription = "campo_comando_terminal"
            isFocusable = true
            isFocusableInTouchMode = true
            importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_YES
            setTextColor(Color.parseColor("#E6EDF7")); setHintTextColor(Color.parseColor("#6B829E"))
            textSize = 14f; typeface = android.graphics.Typeface.MONOSPACE; minLines = 2; maxLines = 5
            setPadding(CopilotDesignSystem.dp(this@MainActivity,14), CopilotDesignSystem.dp(this@MainActivity,12), CopilotDesignSystem.dp(this@MainActivity,14), CopilotDesignSystem.dp(this@MainActivity,12))
            background = android.graphics.drawable.GradientDrawable().apply { setColor(Color.parseColor("#0B1624")); cornerRadius = CopilotDesignSystem.dp(this@MainActivity,12).toFloat(); setStroke(CopilotDesignSystem.dp(this@MainActivity,1), Color.parseColor("#24415F")) }
            layoutParams = LinearLayout.LayoutParams(-1,-2).apply { topMargin = CopilotDesignSystem.dp(this@MainActivity,6) }
        }
        input.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val sug = try { com.seuprojeto.copilot.automation.engine.GitHubCopilotInlineEngine.sugerirComplementoInline(s?.toString().orEmpty()) } catch (_: Exception) { null }
                if (sug.isNullOrBlank()) { hintSugestao.visibility = android.view.View.GONE; hintSugestao.text = "" }
                else { hintSugestao.text = "Sugestão: $sug"; hintSugestao.visibility = android.view.View.VISIBLE; hintSugestao.setOnClickListener { input.setText(sug); input.setSelection(sug.length) } }
            }
        })

        val agent = com.seuprojeto.copilot.automation.engine.CopilotProAgentCore(this)
        fun runCmd(cmd: String) {
            // Estagio 0: facilitacao + comando nativo CLI instantaneo (<5ms, sem IA)
            val bruta = cmd.trim()
            val c = com.seuprojeto.copilot.automation.engine.UniversalEasyCommandAssistant.normalizarEFacilitarEntrada(bruta)
            if (c.isEmpty()) return
            try {
                val nativo = com.seuprojeto.copilot.automation.engine.CopilotCliShellEngine.tentarExecutarComandoNativoCli(this@MainActivity, c)
                if (nativo != null) {
                    appendTerminalLog("$ " + c); appendTerminalLog(nativo); setMode("OUTPUT"); refreshOut(); return
                }
            } catch (_: Exception) {}
            val cLow = c.lowercase()
            if (cLow == "/help" || cLow == "/ajuda" || cLow == "ajuda" || cLow == "?") {
                runOnUiThread {
                    terminalAjudaAberta = true
                    try { onAjudaTerminalAberta?.invoke() } catch (_: Exception) {}
                }
            }
            if (cLow == "/new" || cLow.startsWith("/new ")) {
                val nome = c.removePrefix("/new").removePrefix("/NEW").trim().ifBlank { null }
                val aba = tabMgr.criarNovaAba(nome)
                appendTerminalLog("Nova aba: ${aba.titulo}")
                registrarEstadoTerminal()
                refreshOut(); return
            }
            if (cLow == "/close" || cLow.startsWith("/close ")) {
                val alvo = c.substringAfter(" ", "").trim().toIntOrNull() ?: tabMgr.abaAtivaId
                tabMgr.fecharAba(alvo)
                registrarEstadoTerminal()
                refreshOut(); return
            }
            terminalHistory.add(0, c); while (terminalHistory.size > 20) terminalHistory.removeAt(terminalHistory.lastIndex)
            val anexoPendente = com.seuprojeto.copilot.automation.engine.UniversalAttachmentAndAiBridge.obterAnexoPendente()
            val cmdParaAgente = if (anexoPendente != null) {
                com.seuprojeto.copilot.automation.engine.UniversalAttachmentAndAiBridge.limparAnexoPendente()
                runOnUiThread { badgeAnexoView?.visibility = android.view.View.GONE; badgeAnexoView?.text = "" }
                buildString {
                    appendLine("[ANEXO IMPORTADO PELO USUÁRIO]")
                    appendLine("Nome: ${anexoPendente.nomeArquivo}")
                    appendLine("MIME: ${anexoPendente.mimeType}")
                    appendLine("Caminho local: ${anexoPendente.arquivoLocal.absolutePath}")
                    appendLine(anexoPendente.resumoContextoIa)
                    appendLine()
                    appendLine("[PEDIDO DO USUÁRIO]")
                    append(c.ifBlank { "Analise este anexo e sugira a próxima ação." })
                }
            } else c
            val abaExecId = tabMgr.abaAtivaId
            appendTerminalLog("$ " + if (anexoPendente != null) "${c.ifBlank { "(anexo)" }} [📎 ${anexoPendente.nomeArquivo}]" else c)
            registrarEstadoTerminal()
            setMode("OUTPUT"); refreshOut()
            status.text = "⏳ Processando..."; status.setTextColor(Color.parseColor("#FBBF24"))
            tabMgr.marcarStatusOcupada(abaExecId, true)
            Thread {
                try {
                    kotlinx.coroutines.runBlocking {
                        agent.processarEntradaUnificada(cmdParaAgente) { badge, titulo, detalhe ->
                            val line = "[$badge] $titulo${if (detalhe.isNotBlank()) ": $detalhe" else ""}"
                            runOnUiThread {
                                tabMgr.adicionarLinhaNaAba(abaExecId, line)
                                registrarEstadoTerminal()
                                if (tabMgr.abaAtivaId == abaExecId) { refreshOut(); outScroll.post { outScroll.fullScroll(android.view.View.FOCUS_DOWN) } }
                                refreshTelemetry()
                            }
                        }
                    }
                } catch (e: Exception) {
                    val detalhe = e.message.orEmpty().take(280)
                    runOnUiThread {
                        tabMgr.adicionarLinhaNaAba(abaExecId, "ERRO: $detalhe")
                        registrarFalhaTerminal("Terminal: falha ao executar comando", detalhe)
                    }
                }
                runOnUiThread {
                    tabMgr.marcarStatusOcupada(abaExecId, false)
                    status.text = "● Pronto • Auditoria ativa • Guardas ativas"; status.setTextColor(Color.parseColor("#34D399"))
                    if (tabMgr.abaAtivaId == abaExecId) { refreshOut(); outScroll.post { outScroll.fullScroll(android.view.View.FOCUS_DOWN) } }
                    refreshTelemetry()
                    registrarEstadoTerminal()
                    atualizarSugestoesTerminal?.invoke(c)
                }
            }.start()
        }

        // Sugestão proativa ao abrir a aba Terminal: 1 toque já executa a análise real.
        atualizarSugestaoTerminal = {
            val sug = try { agent.sugestaoContextualTerminal() } catch (_: Exception) { "" }
            if (sug.isBlank()) {
                hintSugestao.visibility = android.view.View.GONE
                hintSugestao.text = ""
            } else {
                hintSugestao.text = sug
                hintSugestao.visibility = android.view.View.VISIBLE
                hintSugestao.setOnClickListener {
                    input.setText("analise mercado")
                    runCmd("analise mercado")
                }
            }
        }

        // Ponte real usada pelo mascote: mesmo motor do botao Run.
        executorTerminalBridge = { cmd -> try { runCmd(cmd) } catch (_: Exception) {} }
        leitorOutputTerminal = { terminalLogText() }
        campoTerminalBridge = input

        val btnRow = LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; layoutParams=LinearLayout.LayoutParams(-1,-2).apply { topMargin = CopilotDesignSystem.dp(this@MainActivity,10) } }
        fun actionBtn(t:String, tone:CopilotDesignSystem.Tone, w:Float, onClick:()->Unit): android.view.View =
            CopilotDesignSystem.createButton(this, t, tone, true, true, onClick).apply { layoutParams = LinearLayout.LayoutParams(0,-2,w).apply { marginEnd = CopilotDesignSystem.dp(this@MainActivity,8) } }
        btnRow.addView(actionBtn("Run", CopilotDesignSystem.Tone.PRIMARY, 1.1f) { val c = input.text?.toString().orEmpty(); input.setText(""); runCmd(c) })
        // Mascote toca, digita o que esta no campo e aperta Run sozinho (acessibilidade).
        btnRow.addView(actionBtn("Mascote", CopilotDesignSystem.Tone.NEUTRAL, 0.8f) {
            val comando = input.text?.toString().orEmpty().trim().ifBlank { "/help" }
            Thread {
                try {
                    val cmd = com.seuprojeto.copilot.automation.engine.MascotTerminalCommander
                    val ok = cmd.executar(
                        comando = comando,
                        falar = { _ -> },
                        bubble = { _ -> }
                    )
                    runOnUiThread {
                        status.text = if (ok) "Mascote executou e conferiu" else "Mascote nao conseguiu validar"
                        status.setTextColor(Color.parseColor(if (ok) "#34D399" else "#FBBF24"))
                    }
                } catch (e: Exception) {
                    runOnUiThread { status.text = "Erro mascote: " + e.message.orEmpty().take(60) }
                }
            }.start()
        })
        btnRow.addView(actionBtn("Copiar", CopilotDesignSystem.Tone.NEUTRAL, 0.8f) { val cm = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager; cm.setPrimaryClip(android.content.ClipData.newPlainText("terminal", out.text.toString())); status.text="● Saída copiada"; status.setTextColor(Color.parseColor("#7DD3FC")) })
        btnRow.addView(actionBtn("Limpar", CopilotDesignSystem.Tone.NEUTRAL, 0.8f) { clearTerminalLog(); refreshOut() }.apply { (layoutParams as LinearLayout.LayoutParams).marginEnd = 0 })

        // Faixa compacta de 1 toque ACIMA do campo — sem digitar para ações comuns.
        val stripScroll = android.widget.HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            visibility = android.view.View.GONE
            contentDescription = "terminal_chips_acao"
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = CopilotDesignSystem.dp(this@MainActivity, 6) }
        }
        val stripRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        fun chipAcao(rotulo: String, desc: String, comando: String, limpar: Boolean = false): TextView = TextView(this).apply {
            text = rotulo
            contentDescription = desc
            importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_YES
            textSize = 11f
            maxLines = 1
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(Color.parseColor("#E2E8F0"))
            setPadding(CopilotDesignSystem.dp(this@MainActivity, 12), CopilotDesignSystem.dp(this@MainActivity, 7),
                CopilotDesignSystem.dp(this@MainActivity, 12), CopilotDesignSystem.dp(this@MainActivity, 7))
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 16).toFloat()
                setColor(Color.parseColor("#132339"))
                setStroke(CopilotDesignSystem.dp(this@MainActivity, 1), Color.parseColor("#2B4B70"))
            }
            layoutParams = LinearLayout.LayoutParams(-2, -2).apply { marginEnd = CopilotDesignSystem.dp(this@MainActivity, 6) }
            setOnClickListener {
                if (limpar) { clearTerminalLog(); refreshOut(); status.text = "● Terminal limpo"; status.setTextColor(Color.parseColor("#7DD3FC")) }
                else runCmd(comando)
                if (!input.requestFocus()) registrarFalhaTerminal("Terminal: falha de foco", desc)
            }
        }
        stripRow.addView(chipAcao("Analisar", "terminal_chip_analisar", "analise mercado"))
        stripRow.addView(chipAcao("Tendência", "terminal_chip_tendencia", "desenhe tendência"))
        stripRow.addView(chipAcao("SL/TP", "terminal_chip_sltp", "simule sl tp"))
        stripRow.addView(chipAcao("/sys", "terminal_chip_sys", "/sys"))
        stripRow.addView(chipAcao("/models", "terminal_chip_models", "/models"))
        stripRow.addView(chipAcao("Ajuda", "terminal_chip_ajuda", "/help"))
        stripRow.addView(chipAcao("Clima", "terminal_chip_clima", "Olhe o tempo e clima da região"))
        stripRow.addView(chipAcao("Limpar", "terminal_chip_limpar", "", true))
        stripScroll.addView(stripRow)
        ide.addView(stripScroll)

        // Próximos passos contextuais (1 toque): surgem após cada ação real do agente.
        val sugestoesScroll = android.widget.HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            visibility = android.view.View.GONE
            contentDescription = "terminal_sugestoes_proximos_passos"
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = CopilotDesignSystem.dp(this@MainActivity, 6) }
        }
        val sugestoesRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        sugestoesScroll.addView(sugestoesRow)
        ide.addView(sugestoesScroll)
        atualizarSugestoesTerminal = { acao ->
            try {
                sugestoesRow.removeAllViews()
                com.seuprojeto.copilot.automation.engine.UniversalEasyCommandAssistant
                    .sugerirProximosPassosContextuais(acao).take(3).forEach { sug ->
                        sugestoesRow.addView(TextView(this).apply {
                            text = "→ " + sug.tituloBotao
                            contentDescription = "sugestao_" + sug.tituloBotao
                            importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_YES
                            textSize = 11f
                            setTypeface(typeface, android.graphics.Typeface.BOLD)
                            setTextColor(Color.parseColor("#93C5FD"))
                            setPadding(CopilotDesignSystem.dp(this@MainActivity, 12), CopilotDesignSystem.dp(this@MainActivity, 6),
                                CopilotDesignSystem.dp(this@MainActivity, 12), CopilotDesignSystem.dp(this@MainActivity, 6))
                            background = android.graphics.drawable.GradientDrawable().apply {
                                cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 14).toFloat()
                                setColor(Color.parseColor("#0E2036"))
                                setStroke(CopilotDesignSystem.dp(this@MainActivity, 1), Color.parseColor("#244E7A"))
                            }
                            layoutParams = LinearLayout.LayoutParams(-2, -2).apply { marginEnd = CopilotDesignSystem.dp(this@MainActivity, 6) }
                            setOnClickListener { input.setText(sug.comandoExecutar); runCmd(sug.comandoExecutar) }
                        })
                    }
                sugestoesScroll.visibility = if (sugestoesRow.childCount > 0) android.view.View.VISIBLE else android.view.View.GONE
            } catch (_: Exception) {}
        }
        onAjudaTerminalAberta = {
            try { stripScroll.visibility = android.view.View.VISIBLE } catch (_: Exception) {}
            try { sugestoesScroll.visibility = android.view.View.VISIBLE } catch (_: Exception) {}
            try { atualizarSugestaoTerminal?.invoke() } catch (_: Exception) {}
            try { atualizarSugestoesTerminal?.invoke("ajuda") } catch (_: Exception) {}
        }
        // Sugestoes ocultas na abertura inicial - mostrar apenas em /ajuda
        badgeAnexoView = TextView(this).apply {
            text = ""
            textSize = 12f
            setTextColor(Color.parseColor("#00E5FF"))
            visibility = android.view.View.GONE
            setPadding(8, 6, 8, 6)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.parseColor("#102235"))
                cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 8).toFloat()
                setStroke(CopilotDesignSystem.dp(this@MainActivity, 1), Color.parseColor("#1E88E5"))
            }
            setOnClickListener {
                com.seuprojeto.copilot.automation.engine.UniversalAttachmentAndAiBridge.limparAnexoPendente()
                visibility = android.view.View.GONE
                text = ""
            }
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = CopilotDesignSystem.dp(this@MainActivity, 4) }
        }
        ide.addView(badgeAnexoView)

        val inputRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = CopilotDesignSystem.dp(this@MainActivity, 6) }
        }
        val btnAnexar = TextView(this).apply {
            text = "📎"
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#00E5FF"))
            setPadding(CopilotDesignSystem.dp(this@MainActivity, 10), CopilotDesignSystem.dp(this@MainActivity, 10), CopilotDesignSystem.dp(this@MainActivity, 10), CopilotDesignSystem.dp(this@MainActivity, 10))
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.parseColor("#0B1624"))
                cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 12).toFloat()
                setStroke(CopilotDesignSystem.dp(this@MainActivity, 1), Color.parseColor("#24415F"))
            }
            contentDescription = "Anexar arquivo"
            setOnClickListener {
                try { seletorArquivoUniversalLauncher.launch(arrayOf("*/*")) } catch (_: Exception) {}
            }
            layoutParams = LinearLayout.LayoutParams(CopilotDesignSystem.dp(this@MainActivity, 44), CopilotDesignSystem.dp(this@MainActivity, 44)).apply { marginEnd = CopilotDesignSystem.dp(this@MainActivity, 8) }
        }
        (input.layoutParams as? LinearLayout.LayoutParams)?.let { it.width = 0; it.weight = 1f; it.topMargin = 0 } ?: run {
            input.layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        inputRow.addView(btnAnexar)
        inputRow.addView(input)
        ide.addView(inputRow)
        // Segunda fileira de atalhos removida: os atalhos vivos estao unificados
        // na unica faixa rolavel acima do campo (Analisar ... Ajuda | Clima | Limpar).
        ide.addView(btnRow)
        v.addView(ide)
        bOut.performClick()

        fun chip(label:String, cmd:String): android.view.View = CopilotDesignSystem.createButton(this, label, CopilotDesignSystem.Tone.NEUTRAL, false, true) { input.setText(cmd); runCmd(cmd) }.apply {
            layoutParams = LinearLayout.LayoutParams(0,-2,1f).apply { marginEnd = CopilotDesignSystem.dp(this@MainActivity,8); bottomMargin = CopilotDesignSystem.dp(this@MainActivity,8) }
        }
        fun chipsCard(title:String, items: List<Pair<String,String>>): LinearLayout {
            val c = card(); c.addView(label(title, 13f, Color.parseColor("#93C5FD"), true))
            var row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; layoutParams = LinearLayout.LayoutParams(-1,-2).apply { topMargin = CopilotDesignSystem.dp(this@MainActivity,8) } }
            var count = 0
            items.forEach { (l,cmd) -> if (count == 2) { c.addView(row); row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }; count = 0 }; row.addView(chip(l,cmd)); count++ }
            if (count>0) c.addView(row)
            return c
        }

        // AGENTE / IDE removido: comandos /models /mcp /rules /undo /compact ficam na faixa de chips acima + agente real no Terminal
        // MT5/mercado removido do Terminal - pertence à aba Mercado.

        val guard = card()
        guard.addView(label("GUARDAS", 13f, Color.parseColor("#F59E0B"), true))
        guard.addView(label("Comando explícito para ações sensíveis. Ordens só no fluxo autorizado/auditável. Sem remoção de guardas de risco. Sem ocultar atividade. Sem falsificar histórico.", 12f, Color.parseColor("#FCD34D")))
        v.addView(guard)
        return v
    }


    private fun buildTabAjustesContent(): LinearLayout =
        com.seuprojeto.copilot.ui.design.AjustesTabBuilder(
            context = this,
            onAjustesChanged = ::recarregarAbaAjustes,
            onNotify = ::aviso,
            onShowAlterarSenha = ::mostrarDialogoAlterarSenha,
            onToggleUltraMode = ::toggleUltraMode
        ).build()

    // buildVoiceButton REMOVIDO — agora usa createPillButton padronizado

    /** Botão de liga/desliga com estado visível (verde = ativo). */
    private fun buildToggleButton(label: String, ativo: Boolean, onClick: () -> Unit): Button =
        Button(this).apply {
            isAllCaps = false
            text = "${if (ativo) "✅" else "⬜"} $label"
            textSize = 12f
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
            setPadding(
                CopilotDesignSystem.dp(this@MainActivity, 14), 0,
                CopilotDesignSystem.dp(this@MainActivity, 14), 0
            )
            background = GradientDrawable().apply {
                setColor(if (ativo) Color.parseColor("#134E4A") else Color.parseColor("#0D1424"))
                cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 12).toFloat()
                setStroke(
                    CopilotDesignSystem.dp(this@MainActivity, 1),
                    if (ativo) Color.parseColor("#10B981") else CopilotDesignSystem.COLOR_BORDER
                )
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                CopilotDesignSystem.dp(this@MainActivity, 52)
            ).apply { setMargins(0, CopilotDesignSystem.dp(this@MainActivity, 6), 0, 0) }
            setOnClickListener { onClick() }
        }

    /** Troca a aba Ajustes por uma versão atualizada (reflete o estado salvo). */
    /** Diálogo de alteração de senha (atual → nova → confirmar). */
    private fun mostrarDialogoAlterarSenha() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        fun campo(dica: String) = EditText(this).apply {
            hint = dica
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            setPadding(24, 16, 24, 16)
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, 10) }
        }
        val atual = campo("Senha atual")
        val nova = campo("Nova senha (mín. 6 caracteres)")
        val confirmar = campo("Confirmar nova senha")
        container.addView(atual); container.addView(nova); container.addView(confirmar)
        android.app.AlertDialog.Builder(this)
            .setTitle("Alterar senha")
            .setView(container)
            .setPositiveButton("Salvar") { _, _ ->
                val a = atual.text.toString(); val n = nova.text.toString(); val c = confirmar.text.toString()
                when {
                    n.length < 6 -> aviso("A nova senha deve ter pelo menos 6 caracteres.")
                    n != c -> aviso("A confirmação não bate com a nova senha.")
                    !AccountManager.trocarSenha(this, a, n) -> aviso("Senha atual incorreta.")
                    else -> aviso("Senha alterada com sucesso.")
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    /** Registra no painel LOGS falhas de foco/exceção do Terminal. */
    private fun registrarFalhaTerminal(titulo: String, detalhe: String) {
        com.seuprojeto.copilot.data.memory.CentralEventHub.registrar(
            com.seuprojeto.copilot.data.memory.CategoriaEvento.ALERTA,
            titulo,
            detalhe.take(180)
        )
    }

    private fun aviso(texto: String) {
        android.widget.Toast.makeText(this, texto, android.widget.Toast.LENGTH_LONG).show()
        com.seuprojeto.copilot.data.memory.CentralEventHub.registrar(
            com.seuprojeto.copilot.data.memory.CategoriaEvento.ALERTA,
            "Aviso",
            texto.take(140)
        )
    }

    /** Recarrega a aba Arena preservando rolagem do inventário interno. */
    private fun recarregarAbaArena() {
        val parent = tabArena.parent as? FrameLayout ?: return
        val scrollInternoAnt = (tabArena as? android.view.ViewGroup)?.let { findFirstScrollView(it)?.scrollY } ?: 0
        val novo = buildTabArenaRpgContent()
        parent.addView(novo)
        parent.removeView(tabArena)
        tabArena = novo
        selectTab(currentTab)
        novo.post { (novo as? android.view.ViewGroup)?.let { findFirstScrollView(it)?.scrollTo(0, scrollInternoAnt) } }
    }

    private fun findFirstScrollView(root: android.view.ViewGroup): ScrollView? {
        for (i in 0 until root.childCount) {
            val c = root.getChildAt(i)
            if (c is ScrollView) return c
            if (c is android.view.ViewGroup) findFirstScrollView(c)?.let { return it }
        }
        return null
    }

    private fun recarregarAbaAjustes() {
        val parent = tabAjustes.parent as? FrameLayout ?: return
        val scrollYAnt = tabAjustes.scrollY
        val novo = buildScrollTabOf(buildTabAjustesContent())
        parent.addView(novo)
        parent.removeView(tabAjustes)
        tabAjustes = novo
        selectTab(currentTab)
        novo.post { novo.scrollTo(0, scrollYAnt) }
    }


    
    /** Troca a aba Núcleo por uma versão atualizada (preserva a rolagem). */
    private fun recarregarAbaInicio() {
        val parent = tabInicio.parent as? FrameLayout ?: return
        val scrollYAnt = tabInicio.scrollY
        val novo = buildTabInicio()
        // Sem flash: adiciona a nova aba por cima e só depois remove a antiga
        parent.addView(novo)
        parent.removeView(tabInicio)
        tabInicio = novo
        selectTab(currentTab)
        novo.post { novo.scrollTo(0, scrollYAnt) }
    }

    /** Troca a aba fundida Arena & Ajustes por uma versão atualizada (preserva a posição de rolagem atual). */
    
    // =====================================================================
    // Painel de status
    // =====================================================================
    /** Alterna Normal/Ultra sincronizando modo + preferência + visual. */
        /** Modo simplificado: sem Ultra. */
    private fun toggleUltraMode() {
        CopilotCoreState.currentMode = CopilotMode.NORMAL
        CopilotSettings.modoUltra = false
        MascotOverlayService.instance?.aplicarConfiguracoes()
        MascotOverlayService.instance?.reanimarCorpo()
        atualizarStatusPainel()
    }

    private fun atualizarStatusPainel() {
        val mascotAtivo = MascotOverlayService.instance != null

        if (::uiModePill.isInitialized) {
            uiModePill.text = "MODO NORMAL"
            uiModePill.setTextColor(CopilotDesignSystem.COLOR_PRIMARY)
            uiModePill.background = android.graphics.drawable.GradientDrawable().apply {
                setColor(android.graphics.Color.parseColor("#14202E"))
                cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 20).toFloat()
                setStroke(CopilotDesignSystem.dp(this@MainActivity, 1), CopilotDesignSystem.COLOR_PRIMARY)
            }
        }

        if (::txtMascotState.isInitialized) {
            txtMascotState.text = if (mascotAtivo) "Mascote ativo na tela" else "Mascote recolhido"
            txtMascotState.setTextColor(if (mascotAtivo) CopilotDesignSystem.COLOR_SUCCESS else CopilotDesignSystem.COLOR_TEXT_MUTED)
        }
    }

    private fun atualizarAppsELogs() {
        if (::txtHeroResumo.isInitialized) {
            val fgPkg = ScreenEventLog.appForeground
            val eventos = ScreenEventLog.snapshot()
            val totalApps = eventos.count { it.tipo == "APP" }.coerceAtLeast(if (fgPkg != null) 1 else 0)
            txtHeroResumo.text = if (fgPkg != null)
                "Agora você está no ${appLabel(fgPkg)}"
            else
                "Tudo pronto quando você estiver."
        }

        if (::txtTarefasStatus.isInitialized) {
            txtTarefasStatus.text = CicloTrabalho.status(this)
        }

    }

    private fun appLabel(pacote: String): String = try {
        packageManager.getApplicationLabel(packageManager.getApplicationInfo(pacote, 0)).toString()
    } catch (_: Exception) { pacote.substringAfterLast('.') }

    private fun isAccessibilityEnabled(): Boolean {
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabledServices.contains(packageName)
    }
}
