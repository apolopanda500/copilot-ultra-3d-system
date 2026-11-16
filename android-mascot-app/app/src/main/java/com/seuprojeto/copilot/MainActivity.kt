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
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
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
    // Mensagens tecnicas/genéricas do dashboard (escondidas por padrão).
    // Mude para true se quiser rever as telas de desenvolvimento.
    private val MOSTRAR_EXTRAS = false

    private var currentTab: Int = 0

    private lateinit var tabInicio: ScrollView
    private lateinit var tabArenaAjustes: ScrollView
    private lateinit var tabMercado: ScrollView

    private lateinit var tabBtnInicio: Button
    private lateinit var tabBtnArenaAjustes: Button
    private lateinit var tabBtnMercado: Button

    private lateinit var uiModePill: TextView
    private lateinit var txtMascotState: TextView
    private lateinit var txtHeroResumo: TextView
    private lateinit var btnMascote: Button
    private lateinit var txtStatusOverlay: TextView
    private lateinit var txtStatusAccess: TextView
    private lateinit var txtStatusMic: TextView
    private lateinit var txtStatusNotif: TextView
    private lateinit var txtStatusMascote: TextView
    private lateinit var txtStatusMode: TextView
    private lateinit var txtStatusXp: TextView
    private lateinit var txtAppForeground: TextView
    private lateinit var txtAppList: TextView
    private lateinit var txtTarefasStatus: TextView
    private lateinit var txtLogsCard: TextView
    private var telaRefresher: Runnable? = null
    private var periodoMissoes: MissionPeriodo = MissionPeriodo.DIA

    private lateinit var chatLog: TextView

    /** Status bar sempre visível; barra de navegação pode minimizar (aparece por gesto). */
    private fun enableImmersiveFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.show(WindowInsetsCompat.Type.statusBars())
        controller.hide(WindowInsetsCompat.Type.navigationBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableImmersiveFullscreen()
        RealTimeSelfHealing.installGlobalCrashShield(this)
        CopilotSettings.init(this)
        HumanIdleWatcher.configure(packageName)

        // Porta de depuração (invisível): adb shell am start... --ei xp_debug <valor> para testar evolução
        val xpDebug = intent?.getIntExtra("xp_debug", 0) ?: 0
        if (xpDebug > 0) {
            MascotGamerProgression.addXp(this, xpDebug, "INT")
        }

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
        root.addView(buildTabContentContainer())
        root.addView(buildBottomNavBar())

        setContentView(root)

        // Sincroniza UI de todas as abas em tempo real (mascote, gesto, service, etc.)
        CopilotCoreState.registerModeListener {
            atualizarStatusPainel()
            // se a aba Mercado estiver aberta, reconstroi para alinhar o botao/fila ao vivo
            try { recarregarAbaMercado() } catch (_: Exception) {}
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
        mercadoAutoRunnable?.let { Handler(Looper.getMainLooper()).removeCallbacks(it) }
        mercadoAutoRunnable = null
        super.onDestroy()
        CopilotCoreState.unregisterModeListener()
    }

    override fun onResume() {
        super.onResume()
        enableImmersiveFullscreen()
        atualizarStatusPainel()
    }

    // =====================================================================
    // Top App Bar
    // =====================================================================
    private fun buildTopAppBar(): LinearLayout {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#0D1424"))
            setPadding(
                CopilotDesignSystem.dp(this@MainActivity, 20),
                CopilotDesignSystem.dp(this@MainActivity, 18),
                CopilotDesignSystem.dp(this@MainActivity, 20),
                CopilotDesignSystem.dp(this@MainActivity, 18),
            )
        }
        val left = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        left.addView(TextView(this).apply {
            text = "COPILOT ULTRA 3D"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(CopilotDesignSystem.COLOR_PRIMARY)
            letterSpacing = 0.08f
        })
        left.addView(TextView(this).apply {
            text = "v${BuildConfig.VERSION_NAME} • Sistema Autônomo"
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(0, 2, 0, 0)
        })
        uiModePill = TextView(this).apply {
            text = "🛡️ MODO NORMAL"
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#38BDF8"))
            setPadding(
                CopilotDesignSystem.dp(this@MainActivity, 14),
                CopilotDesignSystem.dp(this@MainActivity, 6),
                CopilotDesignSystem.dp(this@MainActivity, 14),
                CopilotDesignSystem.dp(this@MainActivity, 6),
            )
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#14202E"))
                cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 20).toFloat()
                setStroke(CopilotDesignSystem.dp(this@MainActivity, 1), CopilotDesignSystem.COLOR_PRIMARY)
            }
            // Toque alterna Normal/Ultra (o gesto secreto de 8 toques continua valendo)
            isClickable = true
            isFocusable = false
            setOnClickListener { toggleUltraMode() }
        }
        bar.addView(left)
        bar.addView(uiModePill)
        return bar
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
        val arenaContent = buildTabArenaRpgContent()
        val ajustesContent = buildTabAjustesContent()
        tabArenaAjustes = buildTabArenaAjustes(arenaContent, ajustesContent)
        tabMercado = buildTabMercadoSave()

        frame.addView(tabInicio)
        frame.addView(tabArenaAjustes)
        frame.addView(tabMercado)
        return frame
    }

    private fun buildBottomNavBar(): LinearLayout {
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#0D1424"))
            setPadding(
                CopilotDesignSystem.dp(this@MainActivity, 8),
                CopilotDesignSystem.dp(this@MainActivity, 8),
                CopilotDesignSystem.dp(this@MainActivity, 8),
                CopilotDesignSystem.dp(this@MainActivity, 8),
            )
        }
        tabBtnInicio = buildTabButton("🏠", "Núcleo")
        tabBtnArenaAjustes = buildTabButton("⚔️", "Arena & Ajustes")
        tabBtnMercado = buildTabButton("📈", "Mercado")

        nav.addView(tabBtnInicio, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        nav.addView(tabBtnArenaAjustes, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        nav.addView(tabBtnMercado, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        return nav
    }

    private fun buildTabButton(icon: String, label: String): Button = Button(this).apply {
        isAllCaps = false
        text = "$icon\n$label"
        textSize = 10f
        gravity = Gravity.CENTER
        setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
        background = null
        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 8), 0, CopilotDesignSystem.dp(this@MainActivity, 8))
        setOnClickListener {
            val tabIndex = when (icon) {
                "🏠" -> 0
                "⚔️" -> 1
                "📈" -> 2
                else -> 0
            }
            selectTab(tabIndex)
        }
    }

    private fun selectTab(index: Int) {
        currentTab = index
        tabInicio.visibility = if (index == 0) android.view.View.VISIBLE else android.view.View.GONE
        tabArenaAjustes.visibility = if (index == 1) android.view.View.VISIBLE else android.view.View.GONE
        tabMercado.visibility = if (index == 2) android.view.View.VISIBLE else android.view.View.GONE

        val selectedColor = CopilotDesignSystem.COLOR_PRIMARY
        val normalColor = CopilotDesignSystem.COLOR_TEXT_MUTED
        tabBtnInicio.setTextColor(if (index == 0) selectedColor else normalColor)
        tabBtnArenaAjustes.setTextColor(if (index == 1) selectedColor else normalColor)
        tabBtnMercado.setTextColor(if (index == 2) selectedColor else normalColor)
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

        // ---------- BARRA DE CONTROLE RÁPIDO (3 botões padronizados) ----------
        val controleCard = CopilotDesignSystem.createCard(this)
        controleCard.addView(CopilotDesignSystem.createSectionTitle(this, "CONTROLE RÁPIDO"))
        val ctrlRow = CopilotDesignSystem.createGridRow(this, 3)
        fun botaoCtrl(rotulo: String, tone: CopilotDesignSystem.Tone, onClick: () -> Unit): android.widget.Button =
            CopilotDesignSystem.createButton(this, rotulo, tone, true, true, onClick)
        ctrlRow.addView(botaoCtrl("🎭 Mascote", CopilotDesignSystem.Tone.PRIMARY) {
            if (MascotOverlayService.instance != null) {
                AutoRevive.marcarDesejado(this, false)
                stopService(Intent(this, MascotOverlayService::class.java))
            } else if (Settings.canDrawOverlays(this)) {
                val i = Intent(this, MascotOverlayService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i) else startService(i)
            } else {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            }
            atualizarStatusPainel()
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(0, 0, 4, 0) })
        ctrlRow.addView(botaoCtrl(if (CicloTrabalho.ativo(this)) "⏸ Turno" else "▶ Turno", CopilotDesignSystem.Tone.SUCCESS) {
            if (CicloTrabalho.ativo(this)) {
                CicloTrabalho.parar(this, "parado rápido")
                TarefasAutomaticas.parar(this)
            } else {
                CicloTrabalho.iniciar(this, 0)
                TarefasAutomaticas.iniciar(this)
            }
            recarregarAbaInicio()
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(2, 0, 2, 0) })
        ctrlRow.addView(botaoCtrl(if (CopilotSettings.modoUltra) "🛡️ Normal" else "🔥 Ultra", CopilotDesignSystem.Tone.WARNING) {
            toggleUltraMode()
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(4, 0, 0, 0) })
        controleCard.addView(ctrlRow)
        v.addView(controleCard)

        // ---------- JORNADA DO PILOTO (barra de progresso 1–25) ----------
        run {
            val jornadaCard = CopilotDesignSystem.createCard(this)
            jornadaCard.addView(CopilotDesignSystem.createSectionTitle(this, "JORNADA DO PILOTO"))
            val nivel = com.seuprojeto.copilot.domain.rpg.MasterProgressionSystem.obterNivel(this).coerceIn(1, 25)
            val xp = com.seuprojeto.copilot.domain.rpg.MasterProgressionSystem.obterXpAtual(this)
            val patente = com.seuprojeto.copilot.domain.rpg.MasterProgressionSystem.obterPatenteAtual(this).titulo
            jornadaCard.addView(TextView(this).apply {
                text = "Nível $nivel/25  ·  $patente  ·  $xp XP"
                textSize = 13f
                setTypeface(Typeface.DEFAULT_BOLD)
                setTextColor(CopilotDesignSystem.COLOR_PRIMARY)
                setPadding(0, 2, 0, 8)
            })
            val barra = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                weightSum = 25f
                background = GradientDrawable().apply { setColor(Color.parseColor("#0D1424")); cornerRadius = 8f }
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, CopilotDesignSystem.dp(this@MainActivity, 10))
            }
            barra.addView(android.view.View(this).apply {
                setBackgroundColor(CopilotDesignSystem.COLOR_PRIMARY)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, nivel.toFloat())
            })
            jornadaCard.addView(barra)
            v.addView(jornadaCard)
        }

        // Hero — só o essencial, sem repetir o que já aparece nos cards abaixo
        val hero = CopilotDesignSystem.createCard(this)
        hero.addView(TextView(this).apply {
            text = "👋 OLÁ, " + AccountManager.nome(this@MainActivity).uppercase().ifBlank { "OPERADOR" }
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_PRIMARY)
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = 0.1f
        })
        txtMascotState = TextView(this).apply {
            text = "○ Mascote recolhido"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 10), 0, 0)
        }
        hero.addView(txtMascotState)

        txtHeroResumo = TextView(this).apply {
            text = "Lendo a tela…"
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 4), 0, 0)
        }
        hero.addView(txtHeroResumo)
        v.addView(hero)

        // ---------- PRIMEIRAS TAREFAS (reais, no app instalado) ----------
        val tarefasCard = CopilotDesignSystem.createCard(this)
        tarefasCard.addView(CopilotDesignSystem.createSectionTitle(this, "TAREFAS AUTÔNOMAS"))
        txtTarefasStatus = TextView(this).apply {
            text = CicloTrabalho.status(this@MainActivity)
            textSize = 12f
            setTypeface(Typeface.DEFAULT_BOLD)
            setTextColor(CopilotDesignSystem.COLOR_PRIMARY)
            setPadding(0, 4, 0, 6)
        }
        tarefasCard.addView(txtTarefasStatus)
        tarefasCard.addView(TextView(this).apply {
            text = "Estuda a tela, aprende as seções (missões, tarefas, ganhos, baús), assiste vídeos, avança o feed, coleta recompensas e fecha anúncios com segurança. Turno contínuo sem limite de tempo, sem tocar em instalar/comprar/sacar."
            textSize = 10f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(0, 0, 0, 8)
        })
        // Botões iniciar/parar turno ficam apenas no CONTROLE RÁPIDO (sem duplicidade).
        v.addView(tarefasCard)

        // ---------- DETECÇÃO AUTOMÁTICA DE APPS POR MODO (zero configuração) ----------
        val autoAppsCard = CopilotDesignSystem.createCard(this)
        autoAppsCard.addView(CopilotDesignSystem.createSectionTitle(this, "DETECÇÃO AUTOMÁTICA DE APPS"))
        val totalAuto = try {
            com.seuprojeto.copilot.automation.engine.AutoAppModeMatcher
                .sincronizarAppsAutomaticamente(this@MainActivity)
                .values.sumOf { it.size }
        } catch (_: Exception) { 0 }
        autoAppsCard.addView(TextView(this).apply {
            text = "Classificação inteligente ativa: $totalAuto vínculos por modo detectados neste aparelho. " +
                    "O Copilot aprende sozinho quais apps você abre com cada modo ativo — nenhuma seleção manual é necessária."
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            setPadding(8, 0, 8, 8)
        })
        autoAppsCard.addView(CopilotDesignSystem.createButton(this, "🔄 RE-ESCANEAR APPS INSTALADOS", CopilotDesignSystem.Tone.NEUTRAL, true, true) {
            com.seuprojeto.copilot.automation.engine.AutoAppModeMatcher.sincronizarAppsAutomaticamente(this@MainActivity)
            aviso("Apps re-escaneados e vinculados automaticamente aos modos.")
        })
        v.addView(autoAppsCard)

        // ---------- BARRA DE PÍLULAS DE STATUS (compacta) ----------
        run {
            val pills = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 0, 0, CopilotDesignSystem.dp(this@MainActivity, 14))
                }
            }
            fun pill(texto: String, cor: Int): TextView = TextView(this).apply {
                text = texto
                textSize = 11f
                setTypeface(Typeface.DEFAULT_BOLD)
                setTextColor(cor)
                setPadding(CopilotDesignSystem.dp(this@MainActivity, 12), CopilotDesignSystem.dp(this@MainActivity, 7), CopilotDesignSystem.dp(this@MainActivity, 12), CopilotDesignSystem.dp(this@MainActivity, 7))
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#111A2E"))
                    cornerRadius = 20f
                    setStroke(1, cor)
                }
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(3, 0, 3, 0) }
                gravity = android.view.Gravity.CENTER
                maxLines = 1
            }
            val mascoteAtivo = MascotOverlayService.instance != null
            pills.addView(pill(if (mascoteAtivo) "● Online" else "○ Offline", if (mascoteAtivo) Color.parseColor("#22C55E") else Color.parseColor("#64748B")))
            pills.addView(pill(if (CopilotSettings.modoUltra) "🔥 Ultra" else "🛡️ Normal", if (CopilotSettings.modoUltra) CopilotDesignSystem.COLOR_ULTRA else CopilotDesignSystem.COLOR_PRIMARY))
            val nv = com.seuprojeto.copilot.domain.rpg.MasterProgressionSystem.obterNivel(this).coerceIn(1, 25)
            pills.addView(pill("Lv. $nv/25", CopilotDesignSystem.COLOR_PRIMARY))
            v.addView(pills)
        }

        // ---------- CENTRAL DE ATIVIDADES (cards visuais com ícones) ----------
        DynamicEndpointManager.aplicarPadroes(this)
        v.addView(com.seuprojeto.copilot.ui.design.ActivityCenterCard(this))

        // Atualização contínua (1,5s) enquanto a tela estiver aberta
        telaRefresher = object : Runnable {
            override fun run() {
                if (isFinishing || isDestroyed) return
                atualizarAppsELogs()
                atualizarStatusPainel()
                Handler(Looper.getMainLooper()).postDelayed(this, 1500L)
            }
        }
        Handler(Looper.getMainLooper()).post(telaRefresher!!)

        // Chat com copiloto
        val chatCard = CopilotDesignSystem.createCard(this)
        chatCard.addView(CopilotDesignSystem.createSectionTitle(this, "💬 FALAR COM O COPILOT"))

        chatLog = TextView(this).apply {
            text = "> Pronto para receber comandos..."
            textSize = 12f
            setTextColor(CopilotDesignSystem.COLOR_SUCCESS)
            typeface = Typeface.MONOSPACE
            setPadding(0, 8, 0, 12)
        }
        chatCard.addView(chatLog)

        val inputRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val chatInput = EditText(this).apply {
            id = 3001
            hint = "Ex: pesquise análise de mini-índice no YouTube…"
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            textSize = 13f
            setPadding(CopilotDesignSystem.dp(this@MainActivity, 14), 0, CopilotDesignSystem.dp(this@MainActivity, 14), 0)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#0D1424"))
                cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 12).toFloat()
                setStroke(CopilotDesignSystem.dp(this@MainActivity, 1), CopilotDesignSystem.COLOR_BORDER)
            }
            layoutParams = LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this@MainActivity, 50), 1f)
        }
        val btnSend = Button(this).apply {
            text = "➤"
            textSize = 18f
            isAllCaps = false
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            background = GradientDrawable().apply {
                setColor(CopilotDesignSystem.COLOR_PRIMARY)
                cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 12).toFloat()
            }
            layoutParams = LinearLayout.LayoutParams(
                CopilotDesignSystem.dp(this@MainActivity, 50),
                CopilotDesignSystem.dp(this@MainActivity, 50)
            ).apply { setMargins(CopilotDesignSystem.dp(this@MainActivity, 10), 0, 0, 0) }
            setOnClickListener {
                val msg = chatInput.text.toString().trim()
                if (msg.isNotEmpty()) {
                    chatLog.append("\nVocê: $msg")
                    enviarAoCopilotChat(msg, chatLog)
                    chatInput.setText("")
                }
            }
        }
        inputRow.addView(chatInput)
        inputRow.addView(btnSend)
        chatCard.addView(inputRow)
        if (MOSTRAR_EXTRAS) v.addView(chatCard)

        // ---------- PROGRESSÃO REAL & COMUNIDADE ONLINE ----------
        try {
            val socialCard = com.seuprojeto.copilot.ui.design.SocialCommunityCard(
                this,
                com.seuprojeto.copilot.automation.engine.UnifiedEcosystemRouter.URL_HUB_PRODUCAO
            )
            com.seuprojeto.copilot.automation.engine.UnifiedEcosystemRouter.onAtualizarCardsTela = {
                socialCard.atualizarDadosNaTela()
            }
            v.addView(socialCard)
        } catch (_: Exception) { /* card social nunca derruba a aba */ }

        // ---------- ARENA GLOBAL v7.0 (Ranking, Clãs, Duelos, Backup PQC) ----------
        try {
            val arenaCard = com.seuprojeto.copilot.ui.design.GlobalArenaSocialCard(
                this,
                com.seuprojeto.copilot.automation.engine.UnifiedEcosystemRouter.URL_HUB_PRODUCAO
            )
            v.addView(arenaCard)
        } catch (_: Exception) { /* arena global nunca derruba a aba */ }

        // Central de Atividades já exibida acima — console técnico removido (sem duplicidade).

        scroll.addView(v)
        return scroll
    }

    private fun enviarAoCopilotChat(texto: String, logView: android.widget.TextView) {
        try { com.seuprojeto.copilot.data.memory.HumanMirroringEngine(this).observarTextoDoDono(texto) } catch (_: Exception) {}
        val url = "${DynamicEndpointManager.getUrl(this)}/neural/executar"
        val token = DynamicEndpointManager.getToken(this)
        val payload = JSONObject().apply {
            put("modo", CopilotCoreState.currentMode.name)
            put("texto", texto)
        }
        val req = Request.Builder()
            .url(url)
            .addHeader("x-token", token)
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()
        OkHttpClient().newCall(req).enqueue(object : Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                logView.append("\nErro: ${e.message}")
            }
            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                response.use {
                    val resp = JSONObject(response.body?.string() ?: "{}").optString("resposta", "")
                    logView.post {
                        logView.append("\nCopilot: $resp")
                        logView.setPadding(0, 0, 0, 0)
                    }
                }
            }
        })
    }

    // =====================================================================
    // ABA 2: ARENA RPG
    // =====================================================================
    private fun buildTabArenaRpgContent(): LinearLayout {
        val v = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                CopilotDesignSystem.dp(this@MainActivity, 16),
                CopilotDesignSystem.dp(this@MainActivity, 18),
                CopilotDesignSystem.dp(this@MainActivity, 16),
                CopilotDesignSystem.dp(this@MainActivity, 18),
            )
        }

        val intro = CopilotDesignSystem.createCard(this)
        intro.addView(CopilotDesignSystem.createSectionTitle(this, "⚔️ ARENA RPG & ACADEMIA"))
        intro.addView(TextView(this).apply {
            text = "Evolua junto. Estude setups, execute com precisão e ganhe XP."
            textSize = 13f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
        })
        v.addView(intro)

        // Seleção de gênero — pílulas compactas (sem botões gigantes nem emojis quebrados)
        val genderCard = CopilotDesignSystem.createCard(this)
        genderCard.addView(CopilotDesignSystem.createSectionTitle(this, "SEXO & GÊNERO"))
        val genderRow = CopilotDesignSystem.createGridRow(this, 2)
        val generoAtual = CopilotSettings.genero
        val chipMasculino = CopilotDesignSystem.createChoiceChip(
            this, "Masculino", generoAtual == "masculino", CopilotDesignSystem.COLOR_PRIMARY
        ) {
            // Garante escrita imediata do genero + reset de skin para o masculino (nivel 01)
            CopilotSettings.genero = "masculino"
            MascotRpgEngine.setGender(this, MascotGender.MASCULINE)
            CopilotSettings.tipoIndex = -1
            MascotOverlayService.instance?.aplicarConfiguracoes()
            recarregarAbaArena()
        }
        genderRow.addView(chipMasculino, LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this, 44), 1f).apply { setMargins(0, 0, 5, 0) })
        val chipFeminino = CopilotDesignSystem.createChoiceChip(
            this, "Feminino", generoAtual == "feminino", Color.parseColor("#BE185D")
        ) {
            CopilotSettings.genero = "feminino"
            MascotRpgEngine.setGender(this, MascotGender.FEMININE)
            CopilotSettings.tipoIndex = -1
            MascotOverlayService.instance?.aplicarConfiguracoes()
            recarregarAbaArena()
        }
        genderRow.addView(chipFeminino, LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this, 44), 1f).apply { setMargins(5, 0, 0, 0) })
        genderCard.addView(genderRow)
        v.addView(genderCard)

        v.addView(buildAparenciaClassesCard { recarregarAbaArena() })

        // (OPERAÇÃO MT5 movida para a aba Mercado)
        // === SELOS & TÍTULOS DE PROGRESSO (validados por nível) ===
        val statsSelo = MascotGamerProgression.getStats(this)
        val selosCard = CopilotDesignSystem.createCard(this)
        selosCard.addView(CopilotDesignSystem.createSectionTitle(this, "SELOS & TÍTULOS"))
        val selosGrid = GridLayout(this).apply {
            columnCount = 3
        }
        val selos = listOf(
            Triple(1, "🐣", "Nascido"),
            Triple(3, "🪙", "Dentado"),
            Triple(5, "📜", "Estrategista"),
            Triple(7, "🏅", "Comandante"),
            Triple(8, "🏛️", "Soberano"),
            Triple(10, "🔱", "Supremo")
        )
        selos.forEachIndexed { idx, (nivelReq, emblema, titulo) ->
            val desbloqueado = statsSelo.level >= nivelReq
            val seloCard = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(6, 10, 6, 10)
                background = GradientDrawable().apply {
                    setColor(Color.parseColor(if (desbloqueado) "#0F172A" else "#050914"))
                    cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 12).toFloat()
                    setStroke(CopilotDesignSystem.dp(this@MainActivity, if (desbloqueado) 2 else 1), if (desbloqueado) Color.parseColor("#F59E0B") else Color.parseColor("#1E293B"))
                }
            }
            seloCard.addView(TextView(this).apply {
                text = emblema
                textSize = 28f
                setTextColor(if (desbloqueado) Color.parseColor("#F59E0B") else Color.parseColor("#475569"))
                gravity = Gravity.CENTER
            })
            seloCard.addView(TextView(this).apply {
                text = titulo
                textSize = 11f
                setTypeface(if (desbloqueado) android.graphics.Typeface.DEFAULT_BOLD else android.graphics.Typeface.DEFAULT)
                setTextColor(if (desbloqueado) Color.parseColor("#FCD34D") else Color.parseColor("#475569"))
                gravity = Gravity.CENTER
                setPadding(0, 4, 0, 0)
            })
            seloCard.addView(TextView(this).apply {
                text = if (desbloqueado) "Nível $nivelReq ✓" else "Nível $nivelReq"
                textSize = 9f
                setTextColor(if (desbloqueado) Color.parseColor("#F59E0B") else Color.parseColor("#334155"))
                gravity = Gravity.CENTER
            })
            selosGrid.addView(seloCard, GridLayout.LayoutParams().apply {
                rowSpec = GridLayout.spec(idx / 3)
                columnSpec = GridLayout.spec(idx % 3)
                height = GridLayout.LayoutParams.WRAP_CONTENT
                setMargins(4, 4, 4, 4)
            })
        }
        selosCard.addView(selosGrid)

        // === MISSÕES & METAS: HOJE / SEMANA / MÊS (progresso real) ===
        val missaoCard = CopilotDesignSystem.createCard(this)
        missaoCard.addView(CopilotDesignSystem.createSectionTitle(this, "MISSÕES & METAS"))

        val (metaFeitas, metaTotal) = MissionEngine.metaDoDia(this)
        missaoCard.addView(TextView(this).apply {
            text = "Meta do dia: $metaFeitas de $metaTotal · reinicia 00:00 (São Paulo) em ${MissionEngine.horasAteReset()}"
            textSize = 11f
            setTextColor(if (metaFeitas >= metaTotal) Color.parseColor("#22C55E") else CopilotDesignSystem.COLOR_PRIMARY)
            setTypeface(Typeface.DEFAULT_BOLD)
            setPadding(0, 0, 0, 8)
        })

        val periodoRow = CopilotDesignSystem.createGridRow(this, MissionPeriodo.values().size)
        periodoRow.setPadding(0, 2, 0, 6)
        MissionPeriodo.values().forEach { periodo ->
            periodoRow.addView(CopilotDesignSystem.createChoiceChip(
                this, periodo.rotulo, periodo == periodoMissoes, CopilotDesignSystem.COLOR_PRIMARY
            ) {
                periodoMissoes = periodo
                recarregarAbaArena()
            }, LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this, 40), 1f)
                .apply { setMargins(2, 0, 2, 0) })
        }
        missaoCard.addView(periodoRow)

        val reivindicadas = MissionEngine.reivindicadas(this, periodoMissoes)
        MissionEngine.missoes(this, periodoMissoes).forEach { missao ->
            val info = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, 8, 0, 2)
            }
            info.addView(TextView(this@MainActivity).apply {
                text = "${missao.titulo}  ·  ${missao.progresso}/${missao.alvo}"
                textSize = 12f
                setTypeface(Typeface.DEFAULT_BOLD)
                setTextColor(if (missao.concluida) Color.parseColor("#22C55E") else CopilotDesignSystem.COLOR_TEXT)
            })
            info.addView(TextView(this@MainActivity).apply {
                text = missao.descricao
                textSize = 10f
                setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
                setPadding(0, 2, 0, 4)
            })
            // Barra de progresso real
            val barra = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                weightSum = 100f
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#0D1424"))
                    cornerRadius = 8f
                }
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, CopilotDesignSystem.dp(this@MainActivity, 6))
            }
            if (missao.percentual > 0) {
                barra.addView(android.view.View(this@MainActivity).apply {
                    setBackgroundColor(if (missao.concluida) Color.parseColor("#22C55E") else CopilotDesignSystem.COLOR_PRIMARY)
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, missao.percentual.toFloat())
                })
            }
            if (missao.percentual < 100) {
                barra.addView(android.view.View(this@MainActivity).apply {
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, (100 - missao.percentual).toFloat())
                })
            }
            info.addView(barra)
            missaoCard.addView(info)

            val jaColetada = reivindicadas.contains(missao.id)
            if (missao.concluida && !jaColetada) {
                missaoCard.addView(CopilotDesignSystem.createButton(
                    this,
                    "Coletar +${missao.recompensaXp} XP",
                    CopilotDesignSystem.Tone.SUCCESS,
                    enabled = true,
                    compact = true
                ) {
                    if (MissionEngine.reivindicar(this@MainActivity, missao)) {
                        MascotGamerProgression.addXp(this@MainActivity, missao.recompensaXp, "INT")
                        LivingMemory.registrar(this@MainActivity, "MISSAO", "Missão concluída: ${missao.titulo} (+${missao.recompensaXp} XP).")
                        MascotOverlayService.instance?.aplicarConfiguracoes()
                        aviso("+${missao.recompensaXp} XP coletados.")
                        recarregarAbaArena()
                    }
                })
            } else if (jaColetada) {
                missaoCard.addView(TextView(this@MainActivity).apply {
                    text = "Recompensa coletada ✓"
                    textSize = 11f
                    setTypeface(Typeface.DEFAULT_BOLD)
                    setTextColor(CopilotDesignSystem.COLOR_SUCCESS)
                    setPadding(0, 4, 0, 8)
                })
            }
        }
        v.addView(missaoCard)

        // === MEMÓRIA VIVA (aprendizado diário real) ===
        val memoriaCard = CopilotDesignSystem.createCard(this)
        memoriaCard.addView(CopilotDesignSystem.createSectionTitle(this, "MEMÓRIA VIVA (APRENDIZADO DIÁRIO)"))
        memoriaCard.addView(TextView(this).apply {
            text = "Hoje: ${LivingMemory.resumoDoDia(this@MainActivity)}"
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            setPadding(0, 2, 0, 4)
        })
        val rede = AutopilotEngine.ciclosHoje(this)
        val ultimo = AutopilotEngine.ultimoCiclo(this)
        val ultimoTxt = if (ultimo > 0)
            java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(ultimo))
        else "—"
        memoriaCard.addView(TextView(this).apply {
            text = "Autopilot 24/7: $rede ciclos hoje · último $ultimoTxt · ${LivingMemory.aprendizadosHoje(this@MainActivity)} aprendizados gravados"
            textSize = 10f
            setTextColor(CopilotDesignSystem.COLOR_SUCCESS)
            setPadding(0, 0, 0, 6)
        })
        val memorias = LivingMemory.resumoRecente(this, 6)
        memoriaCard.addView(TextView(this).apply {
            text = if (memorias.isEmpty())
                "Nada gravado ainda. O copilot grava um resumo real por dia e a cada anúncio/recompensa."
            else memorias.joinToString("\n") { "• $it" }
            textSize = 10f
            typeface = Typeface.MONOSPACE
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(0, 0, 0, 2)
        })
        v.addView(memoriaCard)

        // (Atributos e habilidades simuladas removidos: HERÓI & JORNADA já mostra os dados reais)

        return v
    }

    // buildGenderButton REMOVIDO — agora usa createPillButton padronizado

    // =====================================================================
    // ABA 3: MERCADO UNIVERSAL — cotações, candles, calendário e notícias REAIS
    // =====================================================================

    private var mercadoGeracao = 0
    private var mercadoAutoRunnable: Runnable? = null

    /** Log unificado: tudo entra no ScreenEventLog (card único de logs). */
    private fun logMercado(msg: String) {
        ScreenEventLog.registrar("MERCADO", msg.take(120))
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
            textSize = 15f
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            typeface = android.graphics.Typeface.MONOSPACE
            setTypeface(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD)
            gravity = Gravity.START
            includeFontPadding = false
            setPadding(0, CopilotDesignSystem.dp(ctx, 6), 0, 0)
        }
        val varView = TextView(ctx).apply {
            text = "aguardando"
            textSize = 10.5f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setTypeface(android.graphics.Typeface.DEFAULT_BOLD)
            gravity = Gravity.START
            includeFontPadding = false
            setPadding(0, CopilotDesignSystem.dp(ctx, 3), 0, 0)
        }
        val card = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.START
            setPadding(
                CopilotDesignSystem.dp(ctx, 12),
                CopilotDesignSystem.dp(ctx, 10),
                CopilotDesignSystem.dp(ctx, 12),
                CopilotDesignSystem.dp(ctx, 11),
            )
            minimumHeight = CopilotDesignSystem.dp(ctx, 82)
            background = GradientDrawable().apply {
                setColor(Color.parseColor(if (destaque) "#122033" else "#0E1726"))
                cornerRadius = CopilotDesignSystem.dp(ctx, 12).toFloat()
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
                textSize = 11f
                setTextColor(if (destaque) CopilotDesignSystem.COLOR_PRIMARY else CopilotDesignSystem.COLOR_TEXT_MUTED)
                setTypeface(android.graphics.Typeface.DEFAULT_BOLD)
                letterSpacing = 0.06f
                includeFontPadding = false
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
            text = "⏳ Aguardando…"
            textSize = 12f
            setTypeface(Typeface.DEFAULT_BOLD)
            setTextColor(CopilotDesignSystem.COLOR_PRIMARY)
            setPadding(0, 2, 0, 4)
        }
        ponteCard.addView(ponteTxt)
        val filaInfo = TextView(this).apply {
            text = "Fila do Hub: consultando…"
            textSize = 11f
            typeface = Typeface.MONOSPACE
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
        ponteRow.addView(CopilotDesignSystem.createButton(this, "Atualizar fila", CopilotDesignSystem.Tone.NEUTRAL, true, true) {
            consultarPonteMt5Simples(ponteTxt)
            consultarMt5(filaInfo)
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(4, 2, 0, 2) })
        ponteCard.addView(ponteRow)
        ponteCard.post {
            consultarPonteMt5Simples(ponteTxt)
            consultarMt5(filaInfo)
        }
        v.addView(ponteCard)

        val operatorPrefs = getSharedPreferences("copilot_operator_auth", Context.MODE_PRIVATE)
        if (operatorPrefs.getString("operator_id", null).isNullOrBlank()) {
            operatorPrefs.edit().putString("operator_id", "rickjax123@gmail.com").apply()
        }

        // ========== CONEXÕES REAIS (honestas: app → Hub → MT5/corretoras) ==========
        val conexCard = CopilotDesignSystem.createCard(this)
        conexCard.addView(CopilotDesignSystem.createSectionTitle(this, "CONEXÕES REAIS"))

        // Identidade dos comandos (não é conta de corretora)
        conexCard.addView(TextView(this).apply {
            text = "OPERADOR (identidade dos comandos)"
            textSize = 10f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(22, 2, 22, 0)
        })
        conexCard.addView(TextView(this).apply {
            text = operatorPrefs.getString("operator_id", "rickjax123@gmail.com")
            textSize = 13f
            setTextColor(CopilotDesignSystem.COLOR_PRIMARY)
            setTypeface(android.graphics.Typeface.DEFAULT_BOLD)
            setPadding(22, 0, 22, 0)
        })
        conexCard.addView(TextView(this).apply {
            text = "Serve para o mascote reconhecer seus comandos. NÃO é login de corretora — nenhuma senha de corretora é salva no app."
            textSize = 10f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(22, 2, 22, 8)
        })

        // Hub (status real)
        val hubStatus = TextView(this).apply {
            text = "● HUB: verificando…"
            textSize = 15f
            setTypeface(android.graphics.Typeface.DEFAULT_BOLD)
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(22, 2, 22, 0)
        }
        conexCard.addView(hubStatus)
        val filaStatus = TextView(this).apply {
            text = "fila MT5: —"
            textSize = 12f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(22, 2, 22, 8)
        }
        conexCard.addView(filaStatus)

        // Onde a operação acontece de verdade
        conexCard.addView(TextView(this).apply {
            text = "CADEIA REAL DE EXECUÇÃO (para onde vai a ordem)"
            textSize = 10f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(22, 0, 22, 2)
        })
        conexCard.addView(TextView(this).apply {
            text = "1) App → Hub na nuvem\n   copilot-ultra-3d-hub.onrender.com\n   (o Hub recebe o comando e enfileira a ordem; ele não é uma corretora e não escolhe a corretora sozinho)\n\n" +
                "2) MT5 (caminho padrão de operação)\n   Fila do Hub → EA XAU_AI_PRO no SEU terminal MT5 → executa na conta logada no terminal.\n   A corretora é a do terminal MT5 (ex.: sua conta demo/real). O app NÃO vê nem escolhe a corretora — quem executa é o terminal. Saldo, posições e PnL reais: veja no MT5.\n\n" +
                "3) Outras corretoras via Hub (só com chaves na nuvem)\n   Binance · Bybit · OKX · KuCoin · Gate.io · Bitget · Kraken (CCXT)\n   Alpaca (ações/ETFs EUA) · Webhook universal (Profit/Tryd etc.)\n   Sem as chaves (.env no Render: BINANCE_API_KEY…), a ordem é RECUSADA pelo Hub — nunca sai silenciosamente."
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            setPadding(22, 0, 22, 8)
        })

        // Conta/carteira (honestidade)
        conexCard.addView(TextView(this).apply {
            text = "CARTEIRA / CONTA REAL\nNão existe \"carteira\" dentro do app nem no Hub. A sua conta real é a conta MT5 do terminal (saldo real aparece lá, não no app). O Hub guarda apenas a fila de ordens na memória do servidor — ele não acessa saldo."
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            setPadding(22, 0, 22, 4)
        })

        val fontesTxt = TextView(this).apply {
            text = "Cotações reais: Binance (cripto) · Yahoo Finance (FX/commodities/índices) · Candles: Yahoo Finance + Binance · Calendário: TradingView Economics (com resultado) · Notícias: Google News"
            textSize = 9f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(22, 0, 22, 12)
        }
        conexCard.addView(fontesTxt)
        v.addView(conexCard)
        pollMercadoStatus(hubStatus, filaStatus)

        // ---------- COTAÇÕES UNIVERSAIS (ao vivo, reais) ----------
        val cotacoesCard = CopilotDesignSystem.createCard(this)
        cotacoesCard.addView(CopilotDesignSystem.createSectionTitle(this, "COTAÇÕES UNIVERSAIS (AO VIVO)"))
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
                    getSharedPreferences("copilot_setup_prefs", Context.MODE_PRIVATE)
                        .edit().putString("grupo_ativo", grupo).apply()
                    recarregarAbaMercado()
                }
            }
            chipsRow.addView(chip, LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this, 38), 1f).apply {
                setMargins(CopilotDesignSystem.dp(this@MainActivity, 3), 0, CopilotDesignSystem.dp(this@MainActivity, 3), 0)
            })
        }
        cotacoesCard.addView(chipsRow)

        val updTxt = TextView(this).apply {
            text = "Aguardando cotações reais…"
            textSize = 10f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(22, 0, 22, 6)
        }
        cotacoesCard.addView(updTxt)

        val focoAtual = getSharedPreferences("copilot_setup_prefs", Context.MODE_PRIVATE)
            .getString("foco_ativo", "XAUUSD") ?: "XAUUSD"

        // Grade de ativos: 2 colunas com peso igual (largura cheia, texto legível)
        val grid = GridLayout(this).apply {
            columnCount = 2
            alignmentMode = GridLayout.ALIGN_BOUNDS
        }
        val colunas = 2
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

        // ---------- CANDLES DO ATIVO EM FOCO (reais, multi-timeframe) ----------
        val focoAtivo = focoAtual
        val tfAtual = getSharedPreferences("copilot_setup_prefs", Context.MODE_PRIVATE)
            .getString("tf_ativo", "1d") ?: "1d"
        val tfInfo = MarketData.timeframe(tfAtual)
        val chartCard = CopilotDesignSystem.createCard(this)
        chartCard.addView(CopilotDesignSystem.createSectionTitle(this, "GRÁFICO OPERACIONAL · $focoAtivo"))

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
            text = "Velas OHLC + volume · ${tfInfo.rotulo} · arraste na horizontal para navegar, pinça para zoom · vertical rola a página"
            textSize = 10f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(0, 2, 0, 4)
        })
        val chartView = MiniChartView(this, focoAtivo)
        chartCard.addView(chartView, LinearLayout.LayoutParams(-1, CopilotDesignSystem.dp(this, 330)))
        chartCard.addView(CopilotDesignSystem.createPrimaryButton(
            this, "↻ ATUALIZAR GRÁFICO E IA", Color.parseColor("#0EA5E9")
        ) {
            MarketData.limparCacheMercado()
            recarregarAbaMercado()
        })
        v.addView(chartCard)

        // ---------- CALENDÁRIO ECONÔMICO (resultados reais + agenda detalhada) ----------
        val calCard = CopilotDesignSystem.createCard(this)
        val calResumo = TextView(this).apply {
            text = "Carregando agenda econômica real…"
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
            if (ev.previsao.isNotBlank()) partes += "Prev ${ev.previsao}"
            if (ev.anterior.isNotBlank()) partes += "Ant ${ev.anterior}"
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
                calResumo.text = "Não foi possível carregar o calendário agora (sem rede ou feed offline)."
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
            text = "Carregando manchetes reais (Google News)…"
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            setPadding(22, 4, 22, 10)
        }
        newsCard.addView(newsTxt)
        v.addView(collapsibleOf("NOTÍCIAS DO MERCADO", false, newsCard))

        // ---------- SETUP DA IA (TEMPO REAL - indicadores sobre candles reais) ----------
        // ---------- SETUP DA IA (operacional: candles reais + motivo quando falha) ----------
        val aiCard = CopilotDesignSystem.createCard(this)
        val aiStatus = TextView(this).apply {
            text = "Carregando candles reais..."
            textSize = 10f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            typeface = android.graphics.Typeface.MONOSPACE
            setLineSpacing(0f, 1.15f)
            setPadding(0, 0, 0, CopilotDesignSystem.dp(this@MainActivity, 8))
        }
        aiCard.addView(aiStatus)
        val aiNome = TextView(this).apply {
            text = "Analisando cenário real."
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
            typeface = android.graphics.Typeface.MONOSPACE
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
            this, "↻ RECALCULAR IA (forçar dados novos)", Color.parseColor("#0EA5E9")
        ) {
            MarketData.limparCacheMercado()
            recarregarAbaMercado()
        })
        v.addView(collapsibleOf("SETUP DA IA (TEMPO REAL)", false, aiCard))

        // ---------- EMERGÊNCIA ----------
        val killCard = CopilotDesignSystem.createCard(this)
        killCard.addView(CopilotDesignSystem.createSectionTitle(this, "EMERGÊNCIA GLOBAL"))
        killCard.addView(CopilotDesignSystem.createPrimaryButton(
            this, "🛑 PARADA DE EMERGÊNCIA (KILL-SWITCH)",
            CopilotDesignSystem.COLOR_ALERT
        ) {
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
                    updTxt.text = "Atualizado às $agora · ${quotes.size}/$totalAtivos ativos reais · toque em um ativo para abrir no gráfico"

                    // --- gráfico de candles ---
                    if (candles.close.size >= 2) {
                        chartView.setCandles(
                            candles.open, candles.high, candles.low, candles.close,
                            candles.volume, candles.times, candles.fonte,
                            MarketData.timeframe(candles.timeframe).rotulo
                        )
                        val ultimaData = candles.times.lastOrNull()?.takeIf { it > 0L }?.let {
                            java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(java.util.Date(it))
                        } ?: "—"
                        aiStatus.text = "%s · %d velas · última %s".format(
                            candles.fonte.ifBlank { "fonte real" }, candles.close.size, ultimaData
                        )
                        aiStatus.setTextColor(CopilotDesignSystem.COLOR_SUCCESS)
                    } else {
                        aiStatus.text = "Sem candles agora (rede/fonte indisponível). O gráfico tentará de novo em 60s."
                        aiStatus.setTextColor(Color.parseColor("#F59E0B"))
                        aiNome.text = "SEM CANDLES REAIS"
                        aiNome.setTextColor(Color.parseColor("#F59E0B"))
                        aiDirecao.text = "—"
                        aiDirecao.setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
                        aiRegime.text = "Não há dados OHLC para calcular indicadores."
                        aiIndicadores.text = ""
                        aiPlano.text = "Verifique a internet e toque em RECALCULAR IA. Fontes: Yahoo Finance, Binance e Frankfurter (BCE)."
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
                            aiRegime.text = "Regime: ${setup.regime}"
                            aiIndicadores.text = "ADX %.1f · RSI %.1f · ATR %.2f\nEMA20 %s · EMA100 %s".format(
                                setup.adx, setup.rsi, setup.atr, fmtPreco(setup.ema20), fmtPreco(setup.ema100)
                            )
                            aiPlano.text = if (setup.entrada > 0 && setup.stopLoss > 0)
                                "${setup.explicacao}\nEntrada %s · SL %s · TP %s".format(
                                    fmtPreco(setup.entrada), fmtPreco(setup.stopLoss), fmtPreco(setup.takeProfit)
                                )
                            else setup.explicacao
                            aiConfianca.text = "Confiança da IA: ${setup.confianca}% · calculado às " +
                                java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
                            logMercado("IA: ${setup.nome} (${setup.direcao}) conf. ${setup.confianca}%")
                        }
                        candles.close.size in 1..29 -> {
                            aiNome.text = "POUCOS CANDLES"
                            aiNome.setTextColor(Color.parseColor("#F59E0B"))
                            aiDirecao.text = "—"
                            aiRegime.text = "A IA precisa de pelo menos 30 velas (recebidas: ${candles.close.size})."
                            aiIndicadores.text = ""
                            aiPlano.text = "Troque o ativo ou toque em RECALCULAR IA."
                            aiConfianca.text = ""
                        }
                    }

                    // --- calendário econômico real (agrupado por dia, com resultado) ---
                    renderCalendario(eventos)

                    // --- notícias reais ---
                    if (noticias.isEmpty()) {
                        newsTxt.text = "Não foi possível carregar as notícias (sem rede)."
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

                    logMercado("Cotações: ${quotes.size} ativos reais · candles: ${candles.close.size} (${candles.fonte.ifBlank { "-" }})")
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
    private fun enviarHubComando(texto: String) {
        try {
            val url = "${DynamicEndpointManager.getUrl(this)}/neural/executar"
            val token = DynamicEndpointManager.getToken(this)
            val payload = JSONObject().apply {
                put("modo", CopilotCoreState.currentMode.name)
                put("texto", texto)
                put("ui_tree", "")
            }
            val req = okhttp3.Request.Builder().url(url)
                .addHeader("x-token", token)
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()
            OkHttpClient().newCall(req).enqueue(object : okhttp3.Callback {
                override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {}
                override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                    response.close()
                }
            })
        } catch (_: Exception) {}
    }

    /** Lê /health do Hub e atualiza as linhas de status na thread principal. */
    private fun pollMercadoStatus(statusText: android.widget.TextView, filaText: android.widget.TextView) {
        Thread {
            try {
                val url = "${DynamicEndpointManager.getUrl(this)}/health"
                val client = OkHttpClient()
                client.newCall(okhttp3.Request.Builder().url(url).get().build()).execute().use { res ->
                    val body = res.body?.string().orEmpty()
                    val fila = JSONObject(body.ifEmpty { "{}" }).optInt("fila_mt5", -1)
                    val online = body.contains("\"status\":\"ONLINE\"")
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        statusText.text = if (online) "● HUB: ONLINE" else "● HUB: OFFLINE"
                        statusText.setTextColor(Color.parseColor(if (online) "#22C55E" else "#EF4444"))
                        filaText.text = if (fila >= 0) "fila MT5: $fila ordens pendentes" else "fila MT5: -"
                        logMercado(if (online) "Hub ONLINE · fila MT5: $fila" else "Hub OFFLINE")
                    }
                }
            } catch (_: Exception) {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    statusText.text = "● HUB: OFFLINE (sem rede)"
                    statusText.setTextColor(Color.parseColor("#EF4444"))
                    filaText.text = "fila MT5: —"
                }
            }
        }.start()
    }

    /**
     * Testa as 3 conexões do sistema em paralelo e atualiza as linhas na tela:
     *  - HUB : GET /health do servidor na nuvem
     *  - MT5 : GET /system/version (confirma o motor MT5-pull-EA) + fila via /health
     *  - DADOS: cotações reais (Yahoo/Binance) para ver se o mercado responde
     */
    private fun testarConexoes(
        hubTxt: android.widget.TextView,
        mt5Txt: android.widget.TextView,
        dadosTxt: android.widget.TextView
    ) {
        hubTxt.text = "● HUB: testando…"; hubTxt.setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
        mt5Txt.text = "● MT5: testando…"; mt5Txt.setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
        dadosTxt.text = "● DADOS: testando…"; dadosTxt.setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
        val main = android.os.Handler(android.os.Looper.getMainLooper())
        Thread {
            val baseUrl = DynamicEndpointManager.getUrl(this)
            val client = OkHttpClient()

            // 1) HUB
            val hubOk = try {
                client.newCall(okhttp3.Request.Builder().url("$baseUrl/health").get().build())
                    .execute().use { it.isSuccessful && it.body?.string().orEmpty().contains("ONLINE") }
            } catch (_: Exception) { false }

            // 2) MT5 (mesmo hub, endpoint público de versão do motor)
            var mt5Ok = false; var fila = -1; var motor = ""
            try {
                client.newCall(okhttp3.Request.Builder().url("$baseUrl/health").get().build())
                    .execute().use { res ->
                        val body = res.body?.string().orEmpty()
                        fila = JSONObject(body.ifEmpty { "{}" }).optInt("fila_mt5", -1)
                        mt5Ok = res.isSuccessful && fila >= 0
                    }
                client.newCall(okhttp3.Request.Builder().url("$baseUrl/system/version").get().build())
                    .execute().use { res ->
                        if (res.isSuccessful) {
                            val json = JSONObject(res.body?.string().orEmpty().ifEmpty { "{}" })
                            motor = json.optString("version", "")
                            val modelos = json.optJSONArray("models")
                            if (modelos != null) {
                                for (i in 0 until modelos.length()) {
                                    if (modelos.optString(i).startsWith("MT5")) { mt5Ok = true; break }
                                }
                            }
                        }
                    }
            } catch (_: Exception) {}

            // 3) DADOS (mercado real)
            val quotes = try { MarketData.fetchQuotes() } catch (_: Exception) { emptyMap() }

            main.post {
                hubTxt.text = if (hubOk) "● HUB: ONLINE ($baseUrl)" else "● HUB: OFFLINE (sem rede/servidor)"
                hubTxt.setTextColor(CopilotDesignSystem.COLOR_SUCCESS.takeIf { hubOk }
                    ?: Color.parseColor("#EF4444"))

                mt5Txt.text = if (mt5Ok)
                    "● MT5: conectado · fila $fila ordens" + if (motor.isNotEmpty()) " · hub $motor" else ""
                else "● MT5: indisponível (fila/adapter não respondendo)"
                mt5Txt.setTextColor(if (mt5Ok) CopilotDesignSystem.COLOR_SUCCESS else Color.parseColor("#EF4444"))

                dadosTxt.text = if (quotes.isNotEmpty())
                    "● DADOS: ${quotes.size} ativos em tempo real (Yahoo + Binance)"
                else "● DADOS: mercado não respondeu"
                dadosTxt.setTextColor(if (quotes.isNotEmpty()) CopilotDesignSystem.COLOR_SUCCESS else Color.parseColor("#F59E0B"))
            }
        }.start()
    }
    /** Abre o MetaTrader 5 instalado no celular (só para acompanhar conta/ordens). */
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
        info.text = "⏳ Aguardando…"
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
                        info.text = if (ok) "● Conectado — dispositivo e Hub sincronizados" else "⏳ Aguardando (HTTP ${res.code})"
                        info.setTextColor(if (ok) CopilotDesignSystem.COLOR_SUCCESS else CopilotDesignSystem.COLOR_TEXT_MUTED)
                    }
                }
            } catch (_: Exception) {
                main.post {
                    info.text = "⏳ Aguardando — sem resposta do dispositivo/Hub"
                    info.setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
                }
            }
        }.start()
    }

    private fun consultarMt5(info: android.widget.TextView) {
        info.text = "Fila do Hub: consultando…"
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
                            append("Hub: ").append(if (res.isSuccessful) "ONLINE" else "HTTP ${res.code}").append('\n')
                            append("Fila MT5: ").append(if (fila >= 0) "$fila ordem(ns)" else "sem resposta").append('\n')
                            append("Emergência: ").append(if (parada) "ATIVADA" else "normal").append('\n')
                            append("Execução: EA no terminal MT5 do PC")
                        }
                    }
                }
            } catch (_: Exception) {
                main.post { info.text = "Hub/MT5 sem resposta agora.\nVerifique rede e o serviço no Render." }
            }
        }.start()
    }

    /** Teste rápido do servidor MCP configurado (URL + token digitados). */
    private fun testarHubRapido(url: String, token: String) {
        if (url.isBlank()) { aviso("Informe a URL do Hub."); return }
        aviso("Testando servidor…")
        val main = android.os.Handler(android.os.Looper.getMainLooper())
        Thread {
            val ok = try {
                val req = okhttp3.Request.Builder().url("${url.trimEnd('/')}/health")
                    .addHeader("x-token", token).get().build()
                OkHttpClient().newCall(req).execute().use { it.isSuccessful }
            } catch (_: Exception) { false }
            main.post { aviso(if (ok) "Servidor ONLINE e respondendo." else "Servidor OFFLINE ou token inválido.") }
        }.start()
    }

    /** Cards de aparência divididos em seções limpas e independentes (sem mega-card único). */
    private fun buildAparenciaClassesCard(onRefresh: () -> Unit): LinearLayout {
        val v = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        v.addView(TextView(this).apply {
            text = "Estilize o corpo, a cor, a classe, o traje e a voz do seu mascote. Tudo aplicado na hora."
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(8, 2, 8, 10)
        })

        val cardCorpos = CopilotDesignSystem.createCard(this)
        cardCorpos.addView(CopilotDesignSystem.createSectionTitle(this, "CORPOS & PALETAS"))

        fun selecionadoBg(sel: Boolean, corBorda: Int = CopilotDesignSystem.COLOR_PRIMARY): GradientDrawable =
            GradientDrawable().apply {
                setColor(if (sel) Color.parseColor("#172554") else Color.parseColor("#0D1424"))
                cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 12).toFloat()
                setStroke(
                    CopilotDesignSystem.dp(this@MainActivity, if (sel) 2 else 1),
                    if (sel) corBorda else CopilotDesignSystem.COLOR_BORDER
                )
            }

        fun criarGrid(colunas: Int): GridLayout = GridLayout(this).apply {
            columnCount = colunas
            useDefaultMargins = false
        }

        fun cardOpcao(
            titulo: String,
            subtitulo: String?,
            selecionado: Boolean,
            corDestaque: Int,
            onClick: () -> Unit
        ): LinearLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = selecionadoBg(selecionado, corDestaque)
            setPadding(10, 10, 10, 10)
            isClickable = true
            isFocusable = true
            addView(TextView(this@MainActivity).apply {
                text = titulo
                textSize = 12f
                gravity = Gravity.CENTER
                setTypeface(if (selecionado) Typeface.DEFAULT_BOLD else Typeface.DEFAULT)
                setTextColor(if (selecionado) Color.WHITE else CopilotDesignSystem.COLOR_TEXT)
                maxLines = 2
            })
            if (!subtitulo.isNullOrBlank()) {
                addView(TextView(this@MainActivity).apply {
                    text = subtitulo
                    textSize = 9f
                    gravity = Gravity.CENTER
                    setTextColor(if (selecionado) Color.parseColor("#BFDBFE") else CopilotDesignSystem.COLOR_TEXT_MUTED)
                    setPadding(0, 2, 0, 0)
                    maxLines = 2
                })
            }
            setOnClickListener { onClick() }
        }

        cardCorpos.addView(CopilotDesignSystem.createSectionTitle(this, "CORPOS & FORMAS"))
        val gridCorpos = criarGrid(3)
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
            val selecionado = if (corpoSelecionadoId.isNotBlank()) corpoSelecionadoId == corpo.id
                else CopilotSettings.tipoIndex == tipoCompativel.ordinal
            val card = cardOpcao(
                corpo.rotulo,
                "Nv ${corpo.nivelMinimo}",
                selecionado,
                Color.parseColor("#3B82F6")
            ) {
                CopilotSettings.corpoId = corpo.id
                CopilotSettings.tipoIndex = tipoCompativel.ordinal
                MascotOverlayService.instance?.aplicarConfiguracoes()
                onRefresh()
            }
            val lp = GridLayout.LayoutParams().apply {
                width = 0
                height = GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(idx % 3, 1f)
                rowSpec = GridLayout.spec(idx / 3)
                setMargins(4, 4, 4, 4)
            }
            gridCorpos.addView(card, lp)
        }
        cardCorpos.addView(gridCorpos)

        cardCorpos.addView(CopilotDesignSystem.createSectionTitle(this, "CORES & PALETAS"))
        val gridPaletas = criarGrid(3)
        MascoteArte.PALETAS.forEachIndexed { idx, paleta ->
            val selecionado = CopilotSettings.paletaIndex == idx
            val card = cardOpcao(paleta.nome, if (selecionado) "Selecionada" else "Toque para aplicar", selecionado, paleta.olho) {
                CopilotSettings.paletaIndex = idx
                MascotOverlayService.instance?.aplicarConfiguracoes()
                onRefresh()
            }
            val barraCor = android.view.View(this).apply {
                setBackgroundColor(paleta.olho)
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, CopilotDesignSystem.dp(this@MainActivity, 4)).apply {
                    setMargins(0, 6, 0, 0)
                }
            }
            card.addView(barraCor)
            val lp = GridLayout.LayoutParams().apply {
                width = 0
                height = GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(idx % 3, 1f)
                rowSpec = GridLayout.spec(idx / 3)
                setMargins(4, 4, 4, 4)
            }
            gridPaletas.addView(card, lp)
        }
        cardCorpos.addView(gridPaletas)
        v.addView(cardCorpos)

        val cardClasses = CopilotDesignSystem.createCard(this)
        cardClasses.addView(CopilotDesignSystem.createSectionTitle(this, "CLASSES & EMBLEMAS"))
        val gridClasses = criarGrid(3)
        MascotClass.values().forEachIndexed { idx, cls ->
            val selecionado = MascotWardrobe.byId(CopilotSettings.classe).id == cls.id
            val card = cardOpcao("${cls.emblema} ${cls.rotulo}", if (selecionado) "Equipada" else "Toque para equipar", selecionado, cls.cor) {
                CopilotSettings.classe = cls.id
                MascotOverlayService.instance?.aplicarConfiguracoes()
                onRefresh()
            }
            val lp = GridLayout.LayoutParams().apply {
                width = 0
                height = GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(idx % 3, 1f)
                rowSpec = GridLayout.spec(idx / 3)
                setMargins(4, 4, 4, 4)
            }
            gridClasses.addView(card, lp)
        }
        cardClasses.addView(gridClasses)
        v.addView(cardClasses)

        val cardRoupas = CopilotDesignSystem.createCard(this)
        cardRoupas.addView(CopilotDesignSystem.createSectionTitle(this, "ROUPAS & TRAJES"))
        val gridRoupas = criarGrid(2)
        MascotRoupa.values().forEachIndexed { idx, roupa ->
            val selecionado = CopilotSettings.roupaId == roupa.id
            val card = cardOpcao(roupa.rotulo, roupa.descricao + " · Nv ${roupa.nivelMinimo}", selecionado, Color.parseColor("#F59E0B")) {
                CopilotSettings.roupaId = roupa.id
                com.seuprojeto.copilot.ui.design.OutfitAndArmorRenderer.invalidarCache()
                MascotOverlayService.instance?.aplicarConfiguracoes()
                onRefresh()
            }
            val lp = GridLayout.LayoutParams().apply {
                width = 0
                height = GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(idx % 2, 1f)
                rowSpec = GridLayout.spec(idx / 2)
                setMargins(4, 4, 4, 4)
            }
            gridRoupas.addView(card, lp)
        }
        cardRoupas.addView(gridRoupas)
        v.addView(cardRoupas)

        val cardVoz = CopilotDesignSystem.createCard(this)
        cardVoz.addView(CopilotDesignSystem.createSectionTitle(this, "VOZ & PERSONALIDADE"))
        val vozAtual = CopilotSettings.voicePersona
        val vozRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        vozRow.addView(TextView(this).apply {
            text = "${vozAtual.rotulo} · pitch ${String.format(java.util.Locale.US, "%.2f", vozAtual.pitch)}"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setPadding(8, 0, 8, 0)
        })
        vozRow.addView(CopilotDesignSystem.createButton(this, "Trocar voz", CopilotDesignSystem.Tone.NEUTRAL, true, true) {
            val nomes = VoicePersona.values().map { it.rotulo }.toTypedArray()
            android.app.AlertDialog.Builder(this)
                .setTitle("Escolher voz (${nomes.size})")
                .setItems(nomes) { _, which ->
                    CopilotSettings.voicePersona = VoicePersona.values()[which]
                    try { MascotOverlayService.instance?.aplicarConfiguracoes() } catch (_: Exception) {}
                    onRefresh()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        cardVoz.addView(vozRow)

        cardVoz.addView(TextView(this).apply {
            text = "Tamanho do mascote fica em SISTEMA, CONTA & VOZ — sem controle duplicado aqui."
            textSize = 10f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(8, 10, 8, 2)
        })

        cardVoz.addView(TextView(this).apply {
            text = "Catálogo: ${MascotCorpo.values().size} corpos · ${MascoteArte.PALETAS.size} paletas · ${MascotClass.values().size} classes · ${MascotRoupa.values().size} trajes · ${VoicePersona.values().size} vozes"
            textSize = 10f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(8, 12, 8, 2)
        })
        v.addView(cardVoz)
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

    private fun buildTabAjustesContent(): LinearLayout {
        val v = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                CopilotDesignSystem.dp(this@MainActivity, 16),
                CopilotDesignSystem.dp(this@MainActivity, 18),
                CopilotDesignSystem.dp(this@MainActivity, 16),
                CopilotDesignSystem.dp(this@MainActivity, 18),
            )
        }

        fun botao(
            label: String,
            tone: CopilotDesignSystem.Tone,
            enabled: Boolean = true,
            onClick: () -> Unit
        ): Button = CopilotDesignSystem.createButton(this, label, tone, enabled, true, onClick)

        fun par(card: LinearLayout, esquerda: android.view.View, direita: android.view.View) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                weightSum = 2f
            }
            row.addView(esquerda, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                .apply { setMargins(0, 2, 4, 2) })
            row.addView(direita, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                .apply { setMargins(4, 2, 0, 2) })
            card.addView(row)
        }

        fun subtitulo(card: LinearLayout, texto: String) {
            card.addView(TextView(this).apply {
                text = texto
                textSize = 11f
                setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
                setLineSpacing(0f, 1.12f)
                includeFontPadding = false
                setPadding(0, 2, 0, 8)
            })
        }

        // ---------------- Cabeçalho da seção sistema ----------------
        val sistemaIntro = CopilotDesignSystem.createCard(this)
        sistemaIntro.addView(CopilotDesignSystem.createSectionTitle(this, "SISTEMA, CONTA & VOZ"))
        subtitulo(sistemaIntro, "Conta, operação MT5, voz, backup e mascote — tudo em um só lugar.")
        v.addView(sistemaIntro)

        // ---------------- CONTA ----------------
        val contaCard = CopilotDesignSystem.createCard(this)
        contaCard.addView(CopilotDesignSystem.createSectionTitle(this, "CONTA & SEGURANÇA"))
        contaCard.addView(TextView(this).apply {
            text = "Sessão ${if (AccountManager.sessaoAtiva(this@MainActivity)) "ativa" else "encerrada"} neste aparelho"
            textSize = 12f
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            setPadding(0, 2, 0, 8)
        })
        val sessaoSalva = SessaoManager.sessaoLembradaValida(this)
        par(
            contaCard,
            botao("Salvar login", CopilotDesignSystem.Tone.PRIMARY) {
                SessaoManager.lembrar(this)
                SessaoManager.sincronizarNuvem(this)
                aviso("Login salvo neste celular e espelhado na nuvem (só o hash do token).")
                recarregarAbaAjustes()
            },
            botao("Alterar senha", CopilotDesignSystem.Tone.NEUTRAL) {
                mostrarDialogoAlterarSenha()
            }
        )
        par(
            contaCard,
            botao(
                if (AccountManager.exigirSenha(this)) "Senha sem sessão: ON" else "Senha sem sessão: OFF",
                if (AccountManager.exigirSenha(this)) CopilotDesignSystem.Tone.SUCCESS else CopilotDesignSystem.Tone.WARNING
            ) {
                AccountManager.setExigirSenha(this, !AccountManager.exigirSenha(this))
                recarregarAbaAjustes()
            },
            botao(
                if (sessaoSalva) "Esquecer sessão" else "Sessão não lembrada",
                CopilotDesignSystem.Tone.NEUTRAL,
                enabled = sessaoSalva
            ) {
                SessaoManager.esquecer(this)
                aviso("Sessão esquecida. A senha será pedida na próxima abertura.")
                recarregarAbaAjustes()
            }
        )
        par(
            contaCard,
            botao("Sair da conta", CopilotDesignSystem.Tone.WARNING) {
                AccountManager.sair(this)
                SessaoManager.esquecer(this)
                startActivity(Intent(this, LoginActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                })
                finish()
            },
            botao("Excluir conta", CopilotDesignSystem.Tone.DANGER) {
                android.app.AlertDialog.Builder(this)
                    .setTitle("Excluir conta?")
                    .setMessage("Apaga a conta e a senha salvas neste celular. Não afeta a nuvem nem as corretoras.")
                    .setPositiveButton("EXCLUIR") { _, _ ->
                        AccountManager.excluirConta(this)
                        SessaoManager.esquecer(this)
                        startActivity(Intent(this, LoginActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        })
                        finish()
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        )
        v.addView(contaCard)

        // ---------------- OPERAR MT5 (cadeia real Hub → EA → terminal) ----------------
        val mt5Card = CopilotDesignSystem.createCard(this)
        mt5Card.addView(CopilotDesignSystem.createSectionTitle(this, "OPERAR MT5"))
        val mt5Info = TextView(this).apply {
            text = "Fila do Hub: consultando…"
            textSize = 12f
            typeface = Typeface.MONOSPACE
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            setLineSpacing(0f, 1.15f)
            includeFontPadding = false
            setPadding(0, 2, 0, 8)
        }
        mt5Card.addView(mt5Info)
        par(
            mt5Card,
            botao("Abrir MetaTrader 5", CopilotDesignSystem.Tone.PRIMARY) { abrirMetaTrader() },
            botao("Atualizar status", CopilotDesignSystem.Tone.NEUTRAL) { consultarMt5(mt5Info) }
        )
        subtitulo(mt5Card, "As ordens do Copilot saem pelo Hub e são executadas pelo EA no terminal MT5 do PC (XAU_AI_PRO). No celular, o MT5 serve para acompanhar conta, ordens e preço.")
        mt5Card.post { consultarMt5(mt5Info) }
        v.addView(mt5Card)

        // ---------------- PRIMEIRO ACESSO ----------------
        val tutCard = CopilotDesignSystem.createCard(this)
        tutCard.addView(CopilotDesignSystem.createSectionTitle(this, "PRIMEIRO ACESSO"))
        subtitulo(tutCard, "Mostra de novo o passo a passo: boas-vindas, mascote e permissões (com ✓ ao vivo).")
        tutCard.addView(botao("Refazer tutorial / permissões", CopilotDesignSystem.Tone.NEUTRAL) {
            getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE)
                .edit().putBoolean("onboarding_completed", false).apply()
            startActivity(Intent(this, OnboardingWizardActivity::class.java))
        })
        v.addView(tutCard)

        // ---------------- VOZ & BACKUP (sem campos técnicos) ----------------
        // ---------------- VOZ ----------------
        val voiceCard = CopilotDesignSystem.createCard(this)
        voiceCard.addView(CopilotDesignSystem.createSectionTitle(this, "VOZ & BACKUP"))
        val vozAtivaAtual = CopilotSettings.voicePersona
        voiceCard.addView(TextView(this).apply {
            text = "Voz ativa: ${vozAtivaAtual.rotulo} · pitch ${String.format(java.util.Locale.US, "%.2f", vozAtivaAtual.pitch)} (${VoicePersona.values().size} disponíveis)"
            textSize = 12f
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            setTypeface(Typeface.DEFAULT_BOLD)
            setPadding(0, 2, 0, 8)
        })
        voiceCard.addView(botao("Escolher entre ${VoicePersona.values().size} vozes", CopilotDesignSystem.Tone.NEUTRAL) {
            val nomes = VoicePersona.values().map { "${it.rotulo}  ·  pitch ${String.format(java.util.Locale.US, "%.2f", it.pitch)}" }.toTypedArray()
            android.app.AlertDialog.Builder(this)
                .setTitle("Escolher voz")
                .setItems(nomes) { _, which ->
                    CopilotSettings.voicePersona = VoicePersona.values()[which]
                    MascotOverlayService.instance?.aplicarConfiguracoes()
                    MascotOverlayService.instance?.falar("${CopilotSettings.voicePersona.rotulo} ativo.")
                    recarregarAbaAjustes()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        })
        val wakeOn = CopilotSettings.wakeWordAtivo
        voiceCard.addView(botao(
            if (wakeOn) "Microfone contínuo: LIGADO" else "Microfone contínuo: desligado",
            if (wakeOn) CopilotDesignSystem.Tone.SUCCESS else CopilotDesignSystem.Tone.NEUTRAL
        ) {
            CopilotSettings.wakeWordAtivo = !CopilotSettings.wakeWordAtivo
            MascotOverlayService.instance?.aplicarWakeWord()
            recarregarAbaAjustes()
        })
        voiceCard.addView(botao("💾 SALVAR BACKUP NA NUVEM (Zero-Knowledge)", CopilotDesignSystem.Tone.SUCCESS) {
            Thread {
                val ok = runBlocking {
                    com.seuprojeto.copilot.automation.engine.V7HyperModules.sincronizarBackupZeroKnowledge(
                        this@MainActivity,
                        com.seuprojeto.copilot.automation.engine.UnifiedEcosystemRouter.URL_HUB_PRODUCAO,
                        null,
                        null
                    )
                }
                runOnUiThread { aviso(if (ok) "Backup do seu progresso salvo na nuvem." else "Falha ao salvar o backup.") }
            }.start()
        })
        voiceCard.addView(botao("📥 RESTAURAR BACKUP DA NUVEM", CopilotDesignSystem.Tone.NEUTRAL) {
            val input = EditText(this).apply { hint = "ID do piloto antigo (ex: PILOT-8056)" }
            android.app.AlertDialog.Builder(this)
                .setTitle("Restaurar backup")
                .setView(input)
                .setPositiveButton("Restaurar") { _, _ ->
                    val id = input.text.toString().trim()
                    if (id.isNotEmpty()) {
                        Thread {
                            val result = runBlocking {
                                com.seuprojeto.copilot.automation.engine.V7HyperModules.restaurarBackupZeroKnowledge(
                                    this@MainActivity,
                                    com.seuprojeto.copilot.automation.engine.UnifiedEcosystemRouter.URL_HUB_PRODUCAO,
                                    id
                                )
                            }
                            runOnUiThread {
                                if (result.isSuccess) {
                                    aviso("Backup restaurado da nuvem!")
                                } else {
                                    aviso("Falha: ${result.exceptionOrNull()?.message ?: "não encontrado"}")
                                }
                            }
                        }.start()
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        })
        v.addView(voiceCard)

        // ---------------- MODO TESTE ----------------
        val modoTesteOn = CopilotSettings.modoTesteAtivo
        val testeCard = CopilotDesignSystem.createCard(this)
        testeCard.addView(CopilotDesignSystem.createSectionTitle(this, "MODO TESTE"))
        testeCard.addView(TextView(this).apply {
            text = if (modoTesteOn)
                "ATIVADO — Ultra, nível máximo e voz ligados."
            else
                "INATIVO — ativa Ultra, nível máximo e voz de uma vez."
            textSize = 12f
            setTextColor(if (modoTesteOn) CopilotDesignSystem.COLOR_ULTRA else CopilotDesignSystem.COLOR_TEXT_MUTED)
            setTypeface(if (modoTesteOn) Typeface.DEFAULT_BOLD else Typeface.DEFAULT)
            setPadding(0, 2, 0, 8)
        })
        testeCard.addView(botao(
            if (modoTesteOn) "Desativar modo teste" else "Ativar tudo (modo teste)",
            if (modoTesteOn) CopilotDesignSystem.Tone.SUCCESS else CopilotDesignSystem.Tone.WARNING
        ) {
            ativarModoTeste()
        })
        v.addView(testeCard)

        // ---------------- MASCOTE ----------------
        val mascoteCard = CopilotDesignSystem.createCard(this)
        mascoteCard.addView(CopilotDesignSystem.createSectionTitle(this, "MASCOTE"))
        mascoteCard.addView(TextView(this).apply {
            text = "Presença 24/7: ${HumanIdleWatcher.resumo()}"
            textSize = 12f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(0, 2, 0, 8)
        })
        val sizeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = MascotSize.values().size.toFloat()
        }
        MascotSize.values().forEach { tamanho ->
            sizeRow.addView(CopilotDesignSystem.createChoiceChip(
                this,
                tamanho.rotulo,
                CopilotSettings.mascotSize == tamanho,
                CopilotDesignSystem.COLOR_PRIMARY
            ) {
                CopilotSettings.mascotSize = tamanho
                MascotOverlayService.instance?.aplicarConfiguracoes()
                recarregarAbaAjustes()
            }, LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this, 40), 1f)
                .apply { setMargins(2, 0, 2, 0) })
        }
        mascoteCard.addView(sizeRow)
        v.addView(mascoteCard)

        // ---------------- BATERIA & 24/7 ----------------
        val batteryCard = CopilotDesignSystem.createCard(this)
        batteryCard.addView(CopilotDesignSystem.createSectionTitle(this, "BATERIA & OPERAÇÃO 24/7"))
        val optOk = AdaptiveBatteryGovernor.isIgnoringBatteryOptimizations(this)
        val ecoOn = AdaptiveBatteryGovernor.isEcoModeEnabled(this)
        val lvl = AdaptiveBatteryGovernor.getBatteryLevel(this)
        val notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            androidx.core.content.ContextCompat.checkSelfPermission(
                this, android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        } else true
        val currentFps = MascotOverlayService.instance?.getCurrentTargetFps()
        val fpsLabel = when {
            currentFps == null && ecoOn -> "Eco · 15 FPS"
            currentFps == null -> "120 FPS Ultra-Smooth"
            currentFps <= 15f -> "Eco · 15 FPS"
            currentFps >= 120f -> "120 FPS Ultra-Smooth"
            else -> "${currentFps.toInt()} FPS"
        }
        batteryCard.addView(TextView(this).apply {
            text = "Bateria ${if (lvl >= 0) "$lvl%" else "—"} · Otimização ${if (optOk) "livre" else "otimizada"} · Economia ${if (ecoOn) "ativada" else "desativada"}"
            textSize = 12f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(0, 2, 0, 8)
        })
        par(
            batteryCard,
            botao(
                if (optOk) "Otimização liberada" else "Liberar otimização",
                if (optOk) CopilotDesignSystem.Tone.SUCCESS else CopilotDesignSystem.Tone.WARNING,
                enabled = !optOk
            ) {
                if (!AdaptiveBatteryGovernor.isIgnoringBatteryOptimizations(this)) {
                    AdaptiveBatteryGovernor.requestIgnoreBatteryOptimizations(this)
                }
            },
            botao(
                if (ecoOn) "Desativar economia" else "Ativar economia",
                CopilotDesignSystem.Tone.NEUTRAL
            ) {
                AdaptiveBatteryGovernor.toggleEcoBatteryMode(this)
                recarregarAbaAjustes()
            }
        )
        v.addView(batteryCard)

        // ---------------- (seção do Desenvolvedor removida: sem dados técnicos na tela) ----------------

        return v
    }

    /**
     * Aba fundida: ARENA RPG + AJUSTES em uma única tela (scroll único, seções empilhadas).
     */
    private fun buildTabArenaAjustes(
        arenaContent: LinearLayout,
        ajustesContent: LinearLayout
    ): ScrollView {
        val scroll = StableScrollView(this).apply {
            setBackgroundColor(CopilotDesignSystem.COLOR_BG)
        }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        container.addView(arenaContent)
        container.addView(ajustesContent)
        scroll.addView(container)
        return scroll
    }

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

    private fun aviso(texto: String) {
        android.widget.Toast.makeText(this, texto, android.widget.Toast.LENGTH_LONG).show()
    }

    /** Troca a aba fundida Arena & Ajustes por uma versão atualizada (preserva a rolagem). */
    private fun recarregarAbaArenaAjustes() {
        val parent = tabArenaAjustes.parent as? FrameLayout ?: return
        val scrollYAnt = tabArenaAjustes.scrollY
        val novo = buildTabArenaAjustes(
            buildTabArenaRpgContent(),
            buildTabAjustesContent()
        )
        // Sem flash: adiciona a nova aba por cima e só depois remove a antiga
        parent.addView(novo)
        parent.removeView(tabArenaAjustes)
        tabArenaAjustes = novo
        selectTab(currentTab) // mantem o foco na aba em que o usuario estava
        novo.post { novo.scrollTo(0, scrollYAnt) }
    }

    private fun recarregarAbaAjustes() = recarregarAbaArenaAjustes()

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
    private fun recarregarAbaArena() = recarregarAbaArenaAjustes()

    // =====================================================================
    // Painel de status
    // =====================================================================
    /** Modo TESTE: alterna entre ATIVAR TUDO e VOLTAR AO NORMAL, com feedback imediato. */
    private fun ativarModoTeste() {
        val ativo = CopilotSettings.modoTesteAtivo
        if (ativo) {
            // Volta: Ultra fora, modo teste off — mas mantém XP/itens (preserva progresso)
            CopilotCoreState.currentMode = CopilotMode.NORMAL
            CopilotSettings.modoUltra = false
            CopilotSettings.modoTesteAtivo = false
            CopilotSettings.vozAtiva = false
            MascotOverlayService.instance?.falar("Modo teste desativado.")
        } else {
            // Ativa: tudo ON, nível máximo, todos os equipamentos, Ultra
            MascotGamerProgression.addXp(this, 5000, "INT")
            // (Inventário removido a pedido: equipamentos automáticos desativados)
            CopilotSettings.modoTesteAtivo = true
            CopilotCoreState.currentMode = CopilotMode.ULTRA_SECRET
            CopilotSettings.modoUltra = true
            CopilotSettings.tarefasAuto = true
            CopilotSettings.autoInteligencia = true
            CopilotSettings.fecharAnuncios = true
            CopilotSettings.modoLivreQuandoOcioso = true
            CopilotSettings.passeioTotal = true
            CopilotSettings.vozAtiva = true
            MascotOverlayService.instance?.falar("Modo teste ativado. Tudo ligado.")
        }
        MascotOverlayService.instance?.aplicarConfiguracoes()
        MascotOverlayService.instance?.reanimarCorpo()
        recarregarAbaAjustes()
        recarregarAbaArena()
        recarregarAbaMercado()
    }

    /** Alterna Normal/Ultra sincronizando modo + preferência + visual. */
    private fun toggleUltraMode() {
        val ultraAntes = CopilotSettings.modoUltra
        CopilotCoreState.currentMode = if (ultraAntes) CopilotMode.NORMAL else CopilotMode.ULTRA_SECRET
        CopilotSettings.modoUltra = !ultraAntes
        MascotOverlayService.instance?.aplicarConfiguracoes()
        MascotOverlayService.instance?.reanimarCorpo()
        MascotOverlayService.instance?.falar(if (!ultraAntes) "Modo Ultra ativado." else "Modo Normal restaurado.")
        MascotOverlayService.instance?.showBubble(
            if (!ultraAntes) "🔥 Modo Ultra ativado" else "🛡 Modo Normal restaurado"
        )
        atualizarStatusPainel()
        // Reflete o modo nos cards (HERÓI & JORNADA / status) sem perder a rolagem
        recarregarAbaInicio()
        recarregarAbaArena()
    }

    private fun atualizarStatusPainel() {
        if (!::txtStatusOverlay.isInitialized) return
        fun linha(ok: Boolean, rotulo: String) = "● $rotulo: " + if (ok) "ATIVA" else "pendente"
        fun cor(ok: Boolean) = if (ok) CopilotDesignSystem.COLOR_SUCCESS else CopilotDesignSystem.COLOR_ULTRA
        val overlayOk = Settings.canDrawOverlays(this)
        val accessOk = isAccessibilityEnabled()
        val micOk = checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val notifOk = androidx.core.app.NotificationManagerCompat.from(this).areNotificationsEnabled()
        val mascotAtivo = MascotOverlayService.instance != null
        val ultra = CopilotSettings.modoUltra

        uiModePill.text = if (ultra) "🔥 MODO ULTRA" else "🛡 MODO NORMAL"
        uiModePill.setTextColor(if (ultra) CopilotDesignSystem.COLOR_ULTRA else CopilotDesignSystem.COLOR_PRIMARY)
        if (::txtStatusMode.isInitialized) {
            txtStatusMode.text = if (ultra) "🔥 Modo: ULTRA" else "🛡 Modo: NORMAL"
            txtStatusMode.setTextColor(if (ultra) CopilotDesignSystem.COLOR_ULTRA else CopilotDesignSystem.COLOR_PRIMARY)
        }

        txtStatusOverlay.text = linha(overlayOk, "Sobreposição")
        txtStatusOverlay.setTextColor(cor(overlayOk))
        txtStatusAccess.text = linha(accessOk, "Acessibilidade")
        txtStatusAccess.setTextColor(cor(accessOk))
        txtStatusMic.text = linha(micOk, "Microfone")
        txtStatusMic.setTextColor(cor(micOk))
        txtStatusNotif.text = linha(notifOk, "Notificações")
        txtStatusNotif.setTextColor(cor(notifOk))
        if (::txtMascotState.isInitialized) {
            txtMascotState.text = if (mascotAtivo) "● Mascote na tela" else "○ Mascote recolhido"
            txtMascotState.setTextColor(if (mascotAtivo) CopilotDesignSystem.COLOR_SUCCESS else CopilotDesignSystem.COLOR_TEXT_MUTED)
        }
        if (::btnMascote.isInitialized) {
            btnMascote.text = if (mascotAtivo) "🧹 RECOLHER MASCOTE" else "🚀 INVOCAR MASCOTE NA TELA"
            btnMascote.background = GradientDrawable().apply {
                setColor(if (mascotAtivo) Color.parseColor("#334155") else CopilotDesignSystem.COLOR_PRIMARY)
                cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 12).toFloat()
            }
        }
    }

    /** Atualiza o card único de atividade da tela (app em foco + eventos reais). */
    private fun atualizarAppsELogs() {
        if (!::txtAppForeground.isInitialized) return
        fun hms(ts: Long) = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(ts))
        val eventos = ScreenEventLog.snapshot()
        val fgPkg = ScreenEventLog.appForeground
        val fgLabel = fgPkg?.let { appLabel(it) } ?: "—"
        txtAppForeground.text = "Em primeiro plano: $fgLabel"

        val totalApps = eventos.count { it.tipo == "APP" }.coerceAtLeast(if (fgPkg != null) 1 else 0)
        if (::txtHeroResumo.isInitialized) {
            txtHeroResumo.text = if (fgPkg != null)
                "$totalApps apps monitorados · agora: $fgLabel"
            else
                "Aguardando o primeiro evento da tela"
        }

        fun formatarEventos(limite: Int): String = eventos.take(limite).joinToString("\n") { e ->
            val icone = when (e.tipo) {
                "APP" -> "📱"; "ADS" -> "📺"; "TAREFA" -> "🎯"; "MERCADO" -> "📈"
                "CLIMA" -> "🌤️"; "ARTE" -> "🎨"; else -> "•"
            }
            val detalhe = if (e.tipo == "APP") appLabel(e.detalhe) else e.detalhe
            "%s %s %s".format(hms(e.ts), icone, detalhe)
        }

        if (::txtTarefasStatus.isInitialized) {
            txtTarefasStatus.text = CicloTrabalho.status(this)
        }

        if (::txtLogsCard.isInitialized) {
            txtLogsCard.text = buildString {
                append("EVENTOS (tela · mercado · tarefas · anúncios):\n")
                val log = formatarEventos(20)
                append(if (log.isBlank()) "Sem eventos ainda." else log)
                append("\n\nPLANO AO VIVO (melhores ofertas primeiro):\n")
                append(PlanoMissoes.resumo(this@MainActivity))
                append("\n\nMISSÕES (por retorno):\n")
                append(CicloTrabalho.missoesResumo(this@MainActivity))
                append("\n\nANÚNCIOS estudados:\n")
                append(Anuncios.resumo(this@MainActivity))
                append("\n\nAPRENDIZADO: ${CicloTrabalho.mapaAprendido(this@MainActivity)}\n")
                append(CicloTrabalho.historico(this@MainActivity, 6))
            }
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
