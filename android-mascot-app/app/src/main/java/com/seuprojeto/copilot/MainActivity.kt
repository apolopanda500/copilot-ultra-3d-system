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

    override fun onPause() {
        try {
            val tm = terminalTabManager
            if (tm != null) {
                val abas = tm.listarAbas()
                val nomes = abas.toMap()
                com.seuprojeto.copilot.automation.engine.AutoSessionResumeAndEasyCommands.salvarEstadoAutomatico(this, tm.abaAtivaId, tm.mapearLogs(), nomes)
            }
        } catch (_: Exception) {}
        super.onPause()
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
        tabTerminal = buildScrollTabOf(buildTabTerminalContent()).apply { layoutParams = android.widget.FrameLayout.LayoutParams(android.widget.FrameLayout.LayoutParams.MATCH_PARENT, android.widget.FrameLayout.LayoutParams.MATCH_PARENT) }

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
        val content = com.seuprojeto.copilot.ui.design.NucleoRealTabBuilder.construirAbaNucleoReal(
            context = this,
            onAlternarMascote = {
                if (MascotOverlayService.instance != null) {
                    stopService(Intent(this, MascotOverlayService::class.java))
                    aviso("Mascote desativado.")
                } else {
                    try {
                        if (android.provider.Settings.canDrawOverlays(this)) {
                            val svc = Intent(this, MascotOverlayService::class.java)
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) startForegroundService(svc) else startService(svc)
                            aviso("Mascote ativado.")
                        } else {
                            aviso("Permissão de sobreposição necessária.")
                        }
                    } catch (e: Exception) { aviso("Falha ao ativar mascote: ${e.message}") }
                }
            },
            onAcionarVoz = {
                try { MascotOverlayService.instance?.falarAgora() } catch (_: Exception) { aviso("Voz indisponível no momento.") }
            },
            onConsultarHubReal = { txtHub ->
                Thread {
                    try {
                        val base = DynamicEndpointManager.getUrl(this)
                        val token = DynamicEndpointManager.getToken(this)
                        var hubOk = false
                        var msg = "sem resposta"
                        try {
                            val req = okhttp3.Request.Builder().url("$base/mt5/status")
                                .addHeader("x-token", token).get().build()
                            okhttp3.OkHttpClient.Builder().connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS).readTimeout(15, java.util.concurrent.TimeUnit.SECONDS).build().newCall(req).execute().use { res -> hubOk = res.isSuccessful; msg = "HTTP ${res.code}" }
                        } catch (e: Exception) { msg = e.javaClass.simpleName }
                        runOnUiThread {
                            if (isFinishing || isDestroyed) return@runOnUiThread
                            txtHub.text = if (hubOk) "Online ($msg)" else "Aguardando ($msg)"
                            txtHub.setTextColor(if (hubOk) android.graphics.Color.parseColor("#00E676") else android.graphics.Color.parseColor("#F59E0B"))
                        }
                    } catch (_: Exception) {}
                }.start()
            }
        )
        scroll.addView(content)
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
        val previewAvatar = MascotAvatarView(this).apply {
            runCatching { aplicarAparenciaSalva() }
            isClickable = false
            isFocusable = false
        }
        return com.seuprojeto.copilot.ui.design.ArenaInventoryTabBuilder.construirAbaArenaCompleta(
            context = this,
            previewAvatarView = previewAvatar,
            onAtualizarOverlayFlutuante = {
                try { MascotOverlayService.instance?.aplicarConfiguracoes() } catch (_: Exception) {}
            }
        )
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
        ponteCard.addView(CopilotDesignSystem.createSectionTitle(this, "TERMINAL DE EXECUÇÃO EXTERNA"))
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
        ponteRow.addView(CopilotDesignSystem.createButton(this, "Abrir terminal externo", CopilotDesignSystem.Tone.PRIMARY, true, true) {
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
        // ponteCard movido para abaixo da Robo-Grid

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

        // Robo-Grid compacta: ATIVO | ÚLTIMO | VAR % | SINAL (32dp, bordas 2dp, divisores 1dp)
        val roboTable = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#0C1422"))
                cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 8).toFloat()
                setStroke(CopilotDesignSystem.dp(this@MainActivity, 2), Color.parseColor("#1E3254"))
            }
        }
        fun mkCell(txt: String, w: Float, bold: Boolean = false, color: Int = CopilotDesignSystem.COLOR_TEXT_MUTED, gravityEnd: Boolean = false): TextView =
            TextView(this).apply {
                text = txt
                textSize = 10.5f
                setTextColor(color)
                if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
                gravity = (if (gravityEnd) Gravity.END else Gravity.START) or Gravity.CENTER_VERTICAL
                setPadding(CopilotDesignSystem.dp(this@MainActivity, 6), 0, CopilotDesignSystem.dp(this@MainActivity, 6), 0)
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                layoutParams = LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this@MainActivity, 32), w)
            }
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setBackgroundColor(Color.parseColor("#111D30")) }
        header.addView(mkCell("ATIVO", 1.1f, true, Color.parseColor("#93C5FD")))
        header.addView(mkCell("ÚLTIMO", 1.1f, true, Color.parseColor("#93C5FD"), true))
        header.addView(mkCell("VAR %", 0.9f, true, Color.parseColor("#93C5FD"), true))
        header.addView(mkCell("SINAL", 0.9f, true, Color.parseColor("#93C5FD"), true))
        roboTable.addView(header)
        roboTable.addView(android.view.View(this).apply { layoutParams = LinearLayout.LayoutParams(-1, CopilotDesignSystem.dp(this@MainActivity, 1)); setBackgroundColor(Color.parseColor("#1E3254")) })

        val quoteViews = mutableMapOf<String, Triple<TextView, TextView, TextView>>()
        val ativos = MarketData.UNIVERSO[grupoAtivo].orEmpty()
        ativos.forEachIndexed { idx, (nomeAtivo, _) ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                minimumHeight = CopilotDesignSystem.dp(this@MainActivity, 32)
                setBackgroundColor(if (nomeAtivo == focoAtual) Color.parseColor("#122033") else Color.parseColor("#0C1422"))
                isClickable = true
                setOnClickListener {
                    getSharedPreferences("copilot_setup_prefs", Context.MODE_PRIVATE).edit().putString("foco_ativo", nomeAtivo).apply()
                    recarregarAbaMercado()
                }
            }
            val tvAtivo = mkCell(nomeAtivo, 1.1f, true, if (nomeAtivo == focoAtual) CopilotDesignSystem.COLOR_PRIMARY else CopilotDesignSystem.COLOR_TEXT)
            val tvUlt = mkCell("-", 1.1f, true, CopilotDesignSystem.COLOR_TEXT, true)
            val tvVar = mkCell("-", 0.9f, true, CopilotDesignSystem.COLOR_TEXT_MUTED, true)
            val tvSinal = mkCell("-", 0.9f, true, CopilotDesignSystem.COLOR_TEXT_MUTED, true)
            row.addView(tvAtivo); row.addView(tvUlt); row.addView(tvVar); row.addView(tvSinal)
            roboTable.addView(row)
            if (idx < ativos.lastIndex) roboTable.addView(android.view.View(this).apply { layoutParams = LinearLayout.LayoutParams(-1, CopilotDesignSystem.dp(this@MainActivity, 1)); setBackgroundColor(Color.parseColor("#18263A")) })
            quoteViews[nomeAtivo] = Triple(tvUlt, tvVar, tvSinal)
        }
        cotacoesCard.addView(roboTable)
        // chart on top: cotacoesCard added after chartCard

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
        val chartView = MiniChartView(this, focoAtivo).apply { layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, CopilotDesignSystem.dp(this@MainActivity, 310)) }
        val rowFx = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; layoutParams = LinearLayout.LayoutParams(-1,-2).apply { topMargin = CopilotDesignSystem.dp(this@MainActivity,4); bottomMargin = CopilotDesignSystem.dp(this@MainActivity,4) } }
        fun chipFx(txt: String, cor: Int, onClick: () -> Unit) = TextView(this).apply {
            text = txt; textSize = 10.5f; gravity = Gravity.CENTER; typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD)
            setTextColor(cor); setPadding(CopilotDesignSystem.dp(this@MainActivity,8), CopilotDesignSystem.dp(this@MainActivity,6), CopilotDesignSystem.dp(this@MainActivity,8), CopilotDesignSystem.dp(this@MainActivity,6))
            background = android.graphics.drawable.GradientDrawable().apply { cornerRadius = CopilotDesignSystem.dp(this@MainActivity,8).toFloat(); setColor(Color.parseColor("#1E222D")); setStroke(1, Color.parseColor("#363A45")) }
            layoutParams = LinearLayout.LayoutParams(0,-2,1f).apply { setMargins(2,0,2,0) }; setOnClickListener { onClick() }
        }
        rowFx.addView(chipFx("ƒx Indicadores", Color.parseColor("#2962FF")) {
            try { com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.abrirModalIndicadoresTv(this) { chartView.invalidate() } } catch (e: Exception) { aviso("Indicadores indisponíveis: ${e.message}") }
        })
        rowFx.addView(chipFx("📜 Script", Color.parseColor("#00E5FF")) {
            try { com.seuprojeto.copilot.ui.design.IndicatorScriptEngine.abrirEditorScript(this) { msg -> chartView.invalidate(); aviso(msg) } } catch (e: Exception) { aviso("Script indisponível: ${e.message}") }
        })
        rowFx.addView(chipFx("🎨 Tema", Color.parseColor("#D1D4DC")) {
            try {
                val temas = com.seuprojeto.copilot.ui.design.TemaGraficoTv.values()
                val prox = (temas.indexOf(com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.temaAtual) + 1) % temas.size
                com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.temaAtual = temas[prox]
                chartView.invalidate(); aviso("Tema: ${com.seuprojeto.copilot.ui.design.TradingViewProWorkspaceEngine.temaAtual.nome}")
            } catch (_: Exception) {}
        })
        chartCard.addView(rowFx)
        fun chipTv(label: String, onClick: () -> Unit): TextView = TextView(this).apply {
            text = label; textSize = 9f; setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(CopilotDesignSystem.dp(this@MainActivity,8), CopilotDesignSystem.dp(this@MainActivity,5), CopilotDesignSystem.dp(this@MainActivity,8), CopilotDesignSystem.dp(this@MainActivity,5))
            setTextColor(Color.parseColor("#CBD5E1")); background = android.graphics.drawable.GradientDrawable().apply { cornerRadius = 12f; setColor(Color.parseColor("#101A2B")); setStroke(1, Color.parseColor("#24364D")) }
            setOnClickListener { onClick() }; layoutParams = LinearLayout.LayoutParams(0,-2,1f).apply { marginEnd = CopilotDesignSystem.dp(this@MainActivity,4) }
        }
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
        v.addView(cotacoesCard)
        v.addView(ponteCard)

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
                    quoteViews.forEach { (nome, triple) ->
                        val q = quotes[nome]
                        if (q != null) {
                            triple.first.text = fmtPreco(q.preco)
                            val up = q.variacaoPct >= 0
                            triple.second.text = (if (up) "+" else "") + "%.2f%%".format(q.variacaoPct)
                            triple.second.setTextColor(Color.parseColor(if (up) "#22C55E" else "#EF4444"))
                            val sinal = when { q.variacaoPct > 0.05 -> "COMPRA"; q.variacaoPct < -0.05 -> "VENDA"; else -> "NEUTRO" }
                            triple.third.text = sinal
                            triple.third.setTextColor(Color.parseColor(if (up) "#22C55E" else if (q.variacaoPct < -0.05) "#EF4444" else "#F59E0B"))
                        } else {
                            triple.first.text = "-"
                            triple.second.text = "-"
                            triple.second.setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
                            triple.third.text = "-"
                            triple.third.setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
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

        val cardConformidade = CopilotDesignSystem.createCard(this)
        cardConformidade.addView(TextView(this).apply {
            text = "Terminal Analítico · Conformidade & Segurança"
            textSize = 12.5f
            typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD)
            setTextColor(android.graphics.Color.parseColor("#00E676"))
        })
        cardConformidade.addView(TextView(this).apply {
            text = "Ferramenta exclusivamente educacional e analítica. Cotações, indicadores e projeções SL/TP são simulações visuais e não constituem recomendação de investimento. Nenhuma ordem real é executada automaticamente."
            textSize = 10.5f
            setTextColor(android.graphics.Color.parseColor("#94A3B8"))
            setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 4), 0, 0)
        })
        v.addView(cardConformidade)

        carregarDados()

        // Atualizacao continua: so continua enquanto esta aba existir e estiver visivel.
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
                aviso("Plataforma de negociação não encontrada neste aparelho.")
            }
        } catch (_: Exception) {
            aviso("Não foi possível abrir a plataforma de negociação.")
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
    private var terminalHeaderHandles: com.seuprojeto.copilot.ui.design.TerminalHeaderHandles? = null
    /** Sugestão contextual chamada ao abrir a aba Terminal (preenchida em buildTabTerminalContent). */
    /** Próximos passos em 1 toque, atualizados após cada comando do Terminal. */
    private var terminalAjudaAberta = false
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
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            setPadding(CopilotDesignSystem.dp(this@MainActivity,14), CopilotDesignSystem.dp(this@MainActivity,12), CopilotDesignSystem.dp(this@MainActivity,14), CopilotDesignSystem.dp(this@MainActivity,8))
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

        val terminalHeader = com.seuprojeto.copilot.ui.design.TerminalRealHeaderBuilder.criarCabecalhoTerminalReal(this) { novoModelo ->
            appendTerminalLog("[IA] Modelo ativo alterado para: $novoModelo")
        }
        terminalHeaderHandles = terminalHeader
        v.addView(terminalHeader.container)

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
            movementMethod = android.text.method.LinkMovementMethod.getInstance()
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
        }
        outRef = out
        val outScroll = ScrollView(this).apply {
            addView(out)
            background = com.seuprojeto.copilot.ui.design.ClineStyleTerminalBackgroundAndBlocks.criarFundoGradeCline(this@MainActivity)
            setPadding(CopilotDesignSystem.dp(this@MainActivity,2), CopilotDesignSystem.dp(this@MainActivity,2), CopilotDesignSystem.dp(this@MainActivity,2), CopilotDesignSystem.dp(this@MainActivity,2))
            layoutParams = LinearLayout.LayoutParams(-1, 0, 1f).apply {
                topMargin = CopilotDesignSystem.dp(this@MainActivity,10)
            }
        }
        if (terminalLogText().isEmpty()) {
            out.text = ""
        }
        fun refreshOut() { val tl = terminalLogText(); out.setText(com.seuprojeto.copilot.ui.design.TerminalSyntaxColorizer.colorirConsole(if (tl.isEmpty()) "" else tl.takeLast(12000)), android.widget.TextView.BufferType.SPANNABLE); terminalHeaderHandles?.atualizarDadosReais?.invoke(1, tl.length) }
        // Ponte UI <-> daemon em segundo plano / cofre de sessões (sem tocar na UI fora da thread principal).
        fun registrarEstadoTerminal() {
            try {
                com.seuprojeto.copilot.automation.engine.TerminalSessionVault.registrarEstadoAbas(
                    tabMgr.listarAbas(), tabMgr.abaAtivaId, tabMgr.mapearLogs()
                )
            } catch (_: Exception) {}
            try {
                val abas = tabMgr.listarAbas()
                val nomes = abas.toMap()
                com.seuprojeto.copilot.automation.engine.AutoSessionResumeAndEasyCommands.salvarEstadoAutomatico(this@MainActivity, tabMgr.abaAtivaId, tabMgr.mapearLogs(), nomes)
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
            }
        }
        try {
            val estadoSalvo = com.seuprojeto.copilot.automation.engine.AutoSessionResumeAndEasyCommands.restaurarEstadoAutomatico(this@MainActivity)
            if (estadoSalvo != null) {
                val ids = estadoSalvo.logsPorAba.keys.sorted()
                ids.forEach { id ->
                    val nome = estadoSalvo.nomesAbas[id] ?: if (id == 1) "Principal" else "Agente #$id"
                    val log = estadoSalvo.logsPorAba[id] ?: ""
                    tabMgr.restaurarAba(id, nome, log, id == estadoSalvo.abaAtivaId)
                }
                registrarEstadoTerminal()
                refreshOut()
                appendTerminalLog("🔄 Sessão restaurada automaticamente (última atividade: ${estadoSalvo.ultimaAtividadeRj} · RJ). Continue de onde parou.")
                refreshOut()
            }
        } catch (_: Exception) {}

        fun renderLogs() {
            try {
                val ev = com.seuprojeto.copilot.data.memory.CentralEventHub.listarPorFiltro(null, 50).joinToString("\n") { e -> "[${e.categoria}] ${e.titulo}: ${e.detalhe}" }
                val scr = com.seuprojeto.copilot.ScreenEventLog.snapshot().takeLast(30).joinToString("\n")
                out.setText(com.seuprojeto.copilot.ui.design.TerminalSyntaxColorizer.colorirConsole("=== LOGS UNIFICADOS ===\n-- CentralEventHub --\n${ev.ifBlank { "(vazio)" }}\n\n-- ScreenEventLog --\n${scr.ifBlank { "(vazio)" }}"), android.widget.TextView.BufferType.SPANNABLE)
            } catch (e: Exception) { out.setText(com.seuprojeto.copilot.ui.design.TerminalSyntaxColorizer.colorirConsole("ERRO logs: ${e.message}"), android.widget.TextView.BufferType.SPANNABLE) }
        }
        fun renderArquivosReais() {
            try {
                val dirs = mutableListOf<java.io.File>()
                dirs.add(java.io.File(filesDir, "copilot_workspace"))
                dirs.add(java.io.File(android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_PICTURES), "CopilotStudio"))
                dirs.add(java.io.File(android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS), "CopilotBackups"))
                val ssb = android.text.SpannableStringBuilder()
                ssb.append("=== ARQUIVOS REAIS ===\n(Toque no caminho para Ler/Canvas/Compartilhar)\n")
                var total = 0
                for (dir in dirs) {
                    ssb.append("\n[").append(dir.absolutePath).append("]\n")
                    val files = dir.walkTopDown().maxDepth(2).filter { it.isFile }.sortedByDescending { it.lastModified() }.take(25).toList()
                    if (files.isEmpty()) { ssb.append("  (vazio)\n"); continue }
                    for (f in files) {
                        total++
                        val kb = (f.length() / 1024.0)
                        val dt = java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale.getDefault()).format(java.util.Date(f.lastModified()))
                        ssb.append("  - ").append(f.name).append("  (").append(String.format(java.util.Locale.US, "%.1f", kb)).append(" KB, ").append(dt).append(")\n")
                        val pathStart = ssb.length
                        ssb.append("    ").append(f.absolutePath).append("\n")
                        val pathEnd = ssb.length - 1
                        val pathStr = f.absolutePath
                        ssb.setSpan(android.text.style.ForegroundColorSpan(android.graphics.Color.parseColor("#FACC15")), pathStart, pathEnd, android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                        ssb.setSpan(object : android.text.style.ClickableSpan() {
                            override fun onClick(widget: android.view.View) {
                                com.seuprojeto.copilot.ui.design.TerminalSuperPowerAddon.abrirAcoesArquivoReal(widget.context, pathStr) { preview ->
                                    appendTerminalLog(preview); refreshOut()
                                }
                            }
                            override fun updateDrawState(ds: android.text.TextPaint) { ds.color = android.graphics.Color.parseColor("#FACC15"); ds.isUnderlineText = true }
                        }, pathStart, pathEnd, android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                    }
                }
                if (total == 0) ssb.append("\nNenhum arquivo encontrado ainda. Use /img ou /canvas para gerar.")
                out.setText(ssb, android.widget.TextView.BufferType.SPANNABLE)
            } catch (e: Exception) {
                out.setText(com.seuprojeto.copilot.ui.design.TerminalSyntaxColorizer.colorirConsole("ERRO ao listar arquivos: ${e.message}"), android.widget.TextView.BufferType.SPANNABLE)
            }
        }
        fun setMode(m: String) { currentMode = m; if (m == "LOGS") renderLogs() else if (m == "ARQUIVOS") renderArquivosReais() else refreshOut() }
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
            }
        })

        val agent = com.seuprojeto.copilot.automation.engine.CopilotProAgentCore(this)
        fun runCmd(cmd: String) {
            // Estagio 0: facilitacao + comando nativo CLI instantaneo (<5ms, sem IA)
            val bruta = cmd.trim()
            val c0 = com.seuprojeto.copilot.automation.engine.UniversalEasyCommandAssistant.normalizarEFacilitarEntrada(bruta)
            val c = com.seuprojeto.copilot.automation.engine.SmartCommandIntentParser.normalizarComandoNatural(c0)
            if (c.isEmpty()) return
            try {
                val nativo = com.seuprojeto.copilot.automation.engine.CopilotCliShellEngine.tentarExecutarComandoNativoCli(this@MainActivity, c)
                if (nativo != null) {
                    val logCmd = if (c.trim().lowercase().startsWith("/key ")) { val ps = c.trim().split("\\s+".toRegex(), 3); if (ps.size >= 3) "${ps[0]} ${ps[1]} ********" else c } else c
                    appendTerminalLog("$ " + logCmd); appendTerminalLog(nativo); setMode("OUTPUT"); refreshOut(); return
                }
            } catch (_: Exception) {}
            com.seuprojeto.copilot.ui.design.TerminalSuperPowerAddon.registrarNoHistorico(c)
            val cLow = c.lowercase()
            if (cLow.startsWith("/bg ")) {
                val bgCmd = c.removePrefix("/bg ").trim()
                appendTerminalLog("$ /bg $bgCmd")
                val msg = com.seuprojeto.copilot.ui.design.TerminalSuperPowerAddon.executarEmSegundoPlano(this@MainActivity, kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main), bgCmd, { one ->
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        var r = ""
                        agent.processarEntradaUnificada(one) { badge, titulo, detalhe ->
                            r += "[$badge] $titulo${if (detalhe.isNotBlank()) ": $detalhe" else ""}\n"
                        }
                        r.ifBlank { "Concluído." }
                    }
                }) { done -> runOnUiThread { appendTerminalLog(done); refreshOut() } }
                appendTerminalLog(msg); refreshOut(); return
            }
            if (c.contains("&&")) {
                appendTerminalLog("$ " + c)
                Thread {
                    val res = kotlinx.coroutines.runBlocking {
                        com.seuprojeto.copilot.ui.design.TerminalSuperPowerAddon.executarPipelineComCronometro(this@MainActivity, c) { one ->
                            var r = ""
                            agent.processarEntradaUnificada(one) { badge, titulo, detalhe ->
                                r += "[$badge] $titulo${if (detalhe.isNotBlank()) ": $detalhe" else ""}\n"
                            }
                            r.ifBlank { "Concluído." }
                        }
                    }
                    runOnUiThread { appendTerminalLog(res); refreshOut() }
                }.start()
                return
            }
            if (cLow.contains("novo terminal") || cLow.contains("nova aba terminal") || cLow.contains("abrir novo terminal") || cLow == "nova aba") {
                runOnUiThread {
                    val aba = tabMgr.criarNovaAba("Aba ${tabMgr.listarAbas().size + 1}")
                    appendTerminalLog("[OK] Nova aba de terminal aberta: ${aba.titulo}")
                    registrarEstadoTerminal(); refreshOut()
                }
                return
            }
            if (cLow.contains("abrir pasta local") || cLow.contains("meus arquivos") || cLow.contains("abrir workspace") || cLow.contains("pasta do workspace")) {
                runOnUiThread {
                    try {
                        val dir = java.io.File(filesDir, "copilot_workspace").apply { mkdirs() }
                        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW)
                        intent.setDataAndType(android.net.Uri.parse(dir.absolutePath), "resource/folder")
                        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        try { startActivity(intent) } catch (_: Exception) {
                            val i2 = android.content.Intent(android.content.Intent.ACTION_GET_CONTENT).apply { type = "*/*"; addCategory(android.content.Intent.CATEGORY_OPENABLE) }
                            startActivity(android.content.Intent.createChooser(i2, "Abrir arquivos"))
                        }
                        appendTerminalLog("[OK] Pasta local: ${dir.absolutePath}")
                    } catch (e: Exception) { appendTerminalLog("[ERRO] ${e.message}") }
                    refreshOut()
                }
                return
            }
            if (cLow == "/help" || cLow == "/ajuda" || cLow == "ajuda" || cLow == "?") {
                runOnUiThread {
                    terminalAjudaAberta = true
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
            val isImagemAnexo = anexoPendente?.mimeType?.startsWith("image/") == true
            val pedeMelhoriaImg = isImagemAnexo && listOf("melhorar", "melhore", "refazer", "refaca", "transformar", "versao 3d", "versão 3d", "aprimorar", "melhorar imagem").any { cLow.contains(it) }
            if (pedeMelhoriaImg && anexoPendente != null) {
                com.seuprojeto.copilot.automation.engine.UniversalAttachmentAndAiBridge.limparAnexoPendente()
                runOnUiThread { badgeAnexoView?.visibility = android.view.View.GONE; badgeAnexoView?.text = "" }
                appendTerminalLog("$ " + c + " [📎 ${anexoPendente.nomeArquivo}]")
                appendTerminalLog("[IMG] Gerando nova versão aprimorada...")
                Thread {
                    val prompt = "Improve and regenerate as high quality 3D render: ${c}. Reference attached image: ${anexoPendente.arquivoLocal.absolutePath}"
                    val res = kotlinx.coroutines.runBlocking { com.seuprojeto.copilot.automation.engine.CopilotCanvasAndDeployEngine.gerarImagemRealVerificada(this@MainActivity, prompt) }
                    runOnUiThread { appendTerminalLog(res); refreshOut() }
                }.start()
                return
            }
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
            val logCmd2 = if (c.trim().lowercase().startsWith("/key ")) { val ps = c.trim().split("\\s+".toRegex(), 3); if (ps.size >= 3) "${ps[0]} ${ps[1]} ********" else c } else c
            appendTerminalLog("$ " + if (anexoPendente != null) "${logCmd2.ifBlank { "(anexo)" }} [📎 ${anexoPendente.nomeArquivo}]" else logCmd2)
            registrarEstadoTerminal()
            setMode("OUTPUT"); refreshOut()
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
                                terminalHeaderHandles?.atualizarDadosReais?.invoke(1, terminalLogText().length)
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
                    if (tabMgr.abaAtivaId == abaExecId) { refreshOut(); outScroll.post { outScroll.fullScroll(android.view.View.FOCUS_DOWN) } }
                    terminalHeaderHandles?.atualizarDadosReais?.invoke(1, terminalLogText().length)
                    registrarEstadoTerminal()
                }
            }.start()
        }

        // Ponte real usada pelo mascote: mesmo motor do botao Run.
        executorTerminalBridge = { cmd -> try { runCmd(cmd) } catch (_: Exception) {} }
        leitorOutputTerminal = { terminalLogText() }
        campoTerminalBridge = input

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

        (input.parent as? android.view.ViewGroup)?.removeView(input)
        val planRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = android.view.Gravity.CENTER_VERTICAL; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = CopilotDesignSystem.dp(this@MainActivity,6) } }
        planRow.addView(TextView(this).apply { text = "Modo agente:"; textSize = 10f; setTextColor(Color.parseColor("#94A3B8")); layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
        planRow.addView(com.seuprojeto.copilot.ui.design.ClineStyleTerminalBackgroundAndBlocks.criarAlternadorPlanejarAgirCline(this) { isPlan ->
            appendTerminalLog(if (isPlan) "📋 Modo PLANEJAR ativo: o agente detalhará o plano antes de agir." else "⚡ Modo AGIR ativo: execução direta habilitada.")
            refreshOut()
        })
        ide.addView(planRow)
        val dock = com.seuprojeto.copilot.ui.design.TerminalBottomDockBuilder.criarRodapeProfissionalTerminal(
            context = this,
            campoInput = input,
            onAnexarArquivo = { try { seletorArquivoUniversalLauncher.launch(arrayOf("*/*")) } catch (_: Exception) {} },
            onExecutarComando = { cmd -> runCmd(cmd) },
            onObterUltimoOutput = { terminalLogText().takeLast(4000) },
            onLimparVisorAba = { clearTerminalLog(); refreshOut() },
            onNotificarStatus = { msg -> try { android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_SHORT).show() } catch (_: Exception) {} }
        )
        ide.addView(dock)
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
