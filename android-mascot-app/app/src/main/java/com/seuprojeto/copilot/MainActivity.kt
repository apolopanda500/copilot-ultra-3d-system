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
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import okhttp3.Callback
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

    private val IDEIAS = listOf(
        "Ideia: grave um audio de 10s explicando seu projeto para o Copilot.",
        "Ideia: peça ao Copilot 3 melhorias no app que você usa mais.",
        "Ideia: organize suas tarefas de hoje em 3 prioridades.",
        "Ideia: salve seus links importantes no seu Gist pessoal.",
        "Ideia: peça uma revisão rápida no seu código mais complexo.",
        "Ideia: registre suas despesas desta semana em uma planilha.",
        "Ideia: teste sua meta de hoje no simulador antes de executar.",
        "Ideia: peça ao Copilot um plano de 7 dias para destravar seu objetivo."
    )

    /** Mini-avaliadora de expressoes aritméticas (ex.: 2 + 3 * 4). */
    private fun calcularLocal(expr: String): Double? {
        val tokens = Regex("\\d+(\\.\\d+)?|[+\\-*/()]").findAll(expr).map { it.value }.toList()
        if (tokens.isEmpty()) return null
        return CalcParser(tokens).parse()
    }

    private var currentTab: Int = 0

    private lateinit var tabInicio: ScrollView
    private lateinit var tabArena: ScrollView
    private lateinit var tabMercado: ScrollView
    private lateinit var tabAjustes: ScrollView

    private lateinit var tabBtnInicio: Button
    private lateinit var tabBtnArena: Button
    private lateinit var tabBtnMercado: Button
    private lateinit var tabBtnAjustes: Button

    private lateinit var uiModePill: TextView
    private lateinit var txtMascotState: TextView
    private lateinit var txtStatusOverlay: TextView
    private lateinit var txtStatusAccess: TextView

    private lateinit var chatLog: TextView

    /** Tela cheia immersive sticky: esconde a status bar e a navigation bar. */
    private fun enableImmersiveFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableImmersiveFullscreen()
        RealTimeSelfHealing.installGlobalCrashShield(this)
        CopilotSettings.init(this)
        HumanIdleWatcher.configure(packageName)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            androidx.core.content.ContextCompat.checkSelfPermission(
                this, android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            androidx.core.app.ActivityCompat.requestPermissions(
                this, arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101
            )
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

        selectTab(0)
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
            text = "v1.0-HC • Sistema Autônomo"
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
        tabArena = buildTabArenaRpg()
        tabMercado = buildTabMercadoSave()
        tabAjustes = buildTabAjustes()

        frame.addView(tabInicio)
        frame.addView(tabArena)
        frame.addView(tabMercado)
        frame.addView(tabAjustes)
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
        tabBtnArena = buildTabButton("⚔️", "Arena RPG")
        tabBtnMercado = buildTabButton("📈", "Mercado")
        tabBtnAjustes = buildTabButton("⚙️", "Ajustes")

        nav.addView(tabBtnInicio, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        nav.addView(tabBtnArena, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        nav.addView(tabBtnMercado, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        nav.addView(tabBtnAjustes, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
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
                "⚙️" -> 3
                else -> 0
            }
            selectTab(tabIndex)
        }
    }

    private fun selectTab(index: Int) {
        currentTab = index
        tabInicio.visibility = if (index == 0) android.view.View.VISIBLE else android.view.View.GONE
        tabArena.visibility = if (index == 1) android.view.View.VISIBLE else android.view.View.GONE
        tabMercado.visibility = if (index == 2) android.view.View.VISIBLE else android.view.View.GONE
        tabAjustes.visibility = if (index == 3) android.view.View.VISIBLE else android.view.View.GONE

        val selectedColor = CopilotDesignSystem.COLOR_PRIMARY
        val normalColor = CopilotDesignSystem.COLOR_TEXT_MUTED
        tabBtnInicio.setTextColor(if (index == 0) selectedColor else normalColor)
        tabBtnArena.setTextColor(if (index == 1) selectedColor else normalColor)
        tabBtnMercado.setTextColor(if (index == 2) selectedColor else normalColor)
        tabBtnAjustes.setTextColor(if (index == 3) selectedColor else normalColor)
    }

    // =====================================================================
    // ABA 1: NÚCLEO
    // =====================================================================
    private fun buildTabInicio(): ScrollView {
        val scroll = ScrollView(this).apply { setBackgroundColor(CopilotDesignSystem.COLOR_BG) }
        val v = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                CopilotDesignSystem.dp(this@MainActivity, 16),
                CopilotDesignSystem.dp(this@MainActivity, 18),
                CopilotDesignSystem.dp(this@MainActivity, 16),
                CopilotDesignSystem.dp(this@MainActivity, 18),
            )
        }

        // Hero Card
        val hero = CopilotDesignSystem.createCard(this)
        hero.addView(TextView(this).apply {
            text = "👋 OLÁ, HENRIQUE"
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_PRIMARY)
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = 0.1f
        })
        hero.addView(TextView(this).apply {
            text = "O seu companheiro de IA está pronto."
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 8), 0, CopilotDesignSystem.dp(this@MainActivity, 4))
        })
        hero.addView(CopilotDesignSystem.createSecondaryText(this, "Flutua sobre seus apps, responde a voz e opera junto."))

        txtMascotState = TextView(this).apply {
            text = "○ MASCOTE: recolhido"
            textSize = 12f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 14), 0, 0)
        }
        hero.addView(txtMascotState)

        hero.addView(CopilotDesignSystem.createPrimaryButton(
            this, "🚀 INVOCAR MASCOTE NA TELA",
            CopilotDesignSystem.COLOR_PRIMARY
        ) {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                ))
                return@createPrimaryButton
            }
            val i = Intent(this, MascotOverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i) else startService(i)
            txtMascotState.text = "● MASCOTE: ativo"
            txtMascotState.setTextColor(CopilotDesignSystem.COLOR_SUCCESS)
            atualizarStatusPainel()
        })
        v.addView(hero)

        // Chips rápidos (2x2)
        val chipsCard = CopilotDesignSystem.createCard(this)
        chipsCard.addView(CopilotDesignSystem.createSectionTitle(this, "STATUS RÁPIDO"))

        txtStatusOverlay = TextView(this).apply {
            text = "⏳ Sobreposição: verificando…"
            textSize = 13f
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            setPadding(0, 6, 0, 6)
        }
        txtStatusAccess = TextView(this).apply {
            text = "⏳ Acessibilidade: verificando…"
            textSize = 13f
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            setPadding(0, 6, 0, 6)
        }
        chipsCard.addView(txtStatusOverlay)
        chipsCard.addView(txtStatusAccess)
        v.addView(chipsCard)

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

        scroll.addView(v)
        return scroll
    }

    private fun enviarAoCopilotChat(texto: String, logView: android.widget.TextView) {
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
    private fun buildTabArenaRpg(): ScrollView {
        val scroll = ScrollView(this).apply { setBackgroundColor(CopilotDesignSystem.COLOR_BG) }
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

        // Seleção de Gênero (2 botões lado a lado)
        val genderCard = CopilotDesignSystem.createCard(this)
        genderCard.addView(CopilotDesignSystem.createSectionTitle(this, "PERSONAGEM"))
        val genderRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 2f
        }
        genderRow.addView(buildGenderButton("♂️ MASCULINO", CopilotDesignSystem.COLOR_PRIMARY) {
            MascotRpgEngine.setGender(this, MascotGender.MASCULINE)
            CopilotSettings.genero = "masculino"
            CopilotSettings.tipoIndex = -1
            MascotOverlayService.instance?.aplicarConfiguracoes()
        }, LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this, 80), 1f).apply {
            setMargins(0, 0, 8, 0)
        })
        genderRow.addView(buildGenderButton("♀️ FEMININO", Color.parseColor("#BE185D")) {
            MascotRpgEngine.setGender(this, MascotGender.FEMININE)
            CopilotSettings.genero = "feminino"
            CopilotSettings.tipoIndex = -1
            MascotOverlayService.instance?.aplicarConfiguracoes()
        }, LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this, 80), 1f))
        genderCard.addView(genderRow)
        if (MOSTRAR_EXTRAS) v.addView(genderCard)

        // Aparência: traje 3D real, tipo Canvas e paleta (SEMPRE visível)
        val aparenciaCard = CopilotDesignSystem.createCard(this)
        aparenciaCard.addView(CopilotDesignSystem.createSectionTitle(this, "🎨 APARÊNCIA"))
        val aparenciaRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 2f
        }
        aparenciaRow.addView(CopilotDesignSystem.createPrimaryButton(
            this, "👕 TRAJE", Color.parseColor("#A855F7")
        ) {
            // Troca o traje REAL do mascote (tipo Canvas + paleta aplicada na hora)
            MascotOverlayService.instance?.cycleSkin()
            MascotOverlayService.instance?.aplicarConfiguracoes()
            recarregarAbaAjustes()
        }, LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this, 54), 1f).apply { setMargins(0, 0, 6, 0) })
        aparenciaRow.addView(CopilotDesignSystem.createPrimaryButton(
            this, "🌈 PALETA", Color.parseColor("#8B5CF6")
        ) {
            val total = MascoteArte.PALETAS.size
            CopilotSettings.paletaIndex = (CopilotSettings.paletaIndex + 1).mod(total)
            MascotOverlayService.instance?.aplicarConfiguracoes()
            recarregarAbaAjustes()
        }, LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this, 54), 1f).apply { setMargins(6, 0, 0, 0) })
        aparenciaCard.addView(aparenciaRow)
        v.addView(aparenciaCard)

        // Atributos RPG (tabela estruturada)
        val attrsCard = CopilotDesignSystem.createCard(this)
        attrsCard.addView(CopilotDesignSystem.createSectionTitle(this, "ATRIBUTOS"))
        attrsCard.addView(CopilotDesignSystem.createStructuredTable(
            this,
            listOf(
                "Level" to "${MascotGamerProgression.getStats(this).level.toString().padStart(2, '0')} / 10",
                "XP atual" to "${MascotGamerProgression.getStats(this).currentXp} / ${MascotGamerProgression.getStats(this).xpToNextLevel}",
                "Patente" to MascotGamerProgression.getStats(this).rankTitle,
                "🧠 Inteligência" to "${MascotGamerProgression.getStats(this).statInteligencia}",
                "⚡ Agilidade" to "${MascotGamerProgression.getStats(this).statAgilidade}",
                "🎯 Precisão" to "${MascotGamerProgression.getStats(this).statPrecisao}",
            )
        ))
        if (MOSTRAR_EXTRAS) v.addView(attrsCard)

        // Habilidades (tabela)
        val skillsCard = CopilotDesignSystem.createCard(this)
        skillsCard.addView(CopilotDesignSystem.createSectionTitle(this, "HABILIDADES"))
        skillsCard.addView(CopilotDesignSystem.createStructuredTable(
            this,
            listOf(
                "Caçador de Anúncios" to "Nível 1",
                "Sintonia Neural" to "Nível 2",
                "Mestre de Setups" to "Nível 3",
                "Arquiteto de Bots" to "Nível 5",
                "Sobrecarga Ultra" to "Nível 8",
            )
        ))
        skillsCard.addView(CopilotDesignSystem.createPrimaryButton(
            this, "📈 TREINAR UM SETUP (+40 XP)",
            Color.parseColor("#7C3AED")
        ) {
            // Ganho de XP simulado localmente (persistência via NeuralMemoryDatabase)
            NeuralMemoryDatabase(this).storeMemory("XP_GAIN", "+40 XP por estudo de setup de trading")
        })
        if (MOSTRAR_EXTRAS) v.addView(skillsCard)

        scroll.addView(v)
        return scroll
    }

    private fun buildGenderButton(label: String, color: Int, onClick: () -> Unit): Button =
        Button(this).apply {
            isAllCaps = false
            text = label
            textSize = 14f
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(color)
                cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 14).toFloat()
            }
            setOnClickListener { onClick() }
        }

    // =====================================================================
    // ABA 3: MERCADO & SAVE
    // =====================================================================
    private fun buildTabMercadoSave(): ScrollView {
        val scroll = ScrollView(this).apply { setBackgroundColor(CopilotDesignSystem.COLOR_BG) }
        val v = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                CopilotDesignSystem.dp(this@MainActivity, 16),
                CopilotDesignSystem.dp(this@MainActivity, 18),
                CopilotDesignSystem.dp(this@MainActivity, 16),
                CopilotDesignSystem.dp(this@MainActivity, 18),
            )
        }

        val brokersCard = CopilotDesignSystem.createCard(this)
        brokersCard.addView(CopilotDesignSystem.createSectionTitle(this, "CORRETORAS SUPORTADAS"))
        brokersCard.addView(CopilotDesignSystem.createStructuredTable(
            this,
            listOf(
                "MT5 B3 / Forex" to "XP • BTG • Clear",
                "Binance / Bybit / OKX" to "CCXT (100+)",
                "Alpaca EUA" to "Papel & Real",
                "Profit / Tryd" to "Webhook universal",
            )
        ))
        if (MOSTRAR_EXTRAS) v.addView(brokersCard)

        val cloudCard = CopilotDesignSystem.createCard(this)
        cloudCard.addView(CopilotDesignSystem.createSectionTitle(this, "☁️ COFRE CLOUD SAVE"))

        val prefs = getSharedPreferences("copilot_operator_auth", Context.MODE_PRIVATE)
        val input = EditText(this).apply {
            setText(prefs.getString("operator_id", ""))
            hint = "E-mail / ID de Operador"
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            textSize = 14f
            setPadding(CopilotDesignSystem.dp(this@MainActivity, 16), CopilotDesignSystem.dp(this@MainActivity, 18), CopilotDesignSystem.dp(this@MainActivity, 16), CopilotDesignSystem.dp(this@MainActivity, 18))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#0D1424"))
                cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 12).toFloat()
                setStroke(CopilotDesignSystem.dp(this@MainActivity, 1), CopilotDesignSystem.COLOR_BORDER)
            }
        }
        cloudCard.addView(input)

        val btnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 2f
            setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 12), 0, 0)
        }
        btnRow.addView(CopilotDesignSystem.createPrimaryButton(
            this, "☁️ SALVAR",
            Color.parseColor("#059669")
        ) {
            prefs.edit().putString("operator_id", input.text.toString().trim()).apply()
        }, LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this@MainActivity, 50), 1f).apply {
            setMargins(0, 0, CopilotDesignSystem.dp(this@MainActivity, 6), 0)
        })
        btnRow.addView(CopilotDesignSystem.createPrimaryButton(
            this, "🔄 RESTAURAR",
            CopilotDesignSystem.COLOR_PRIMARY
        ) {
            // Restauração via endpoint: implemente no servidor quando tiver GITHUB_TOKEN
        }, LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this@MainActivity, 50), 1f).apply {
            setMargins(CopilotDesignSystem.dp(this@MainActivity, 6), 0, 0, 0)
        })
        cloudCard.addView(btnRow)
        if (MOSTRAR_EXTRAS) v.addView(cloudCard)

        val killCard = CopilotDesignSystem.createCard(this)
        killCard.addView(CopilotDesignSystem.createSectionTitle(this, "EMERGÊNCIA GLOBAL"))
        killCard.addView(CopilotDesignSystem.createPrimaryButton(
            this, "⚠️ PARADA DE EMERGÊNCIA (KILL-SWITCH)",
            CopilotDesignSystem.COLOR_ALERT
        ) {
            CopilotCoreState.currentMode = CopilotMode.NORMAL
            CopilotCoreState.isSystemPaused = true
            stopService(Intent(this, MascotOverlayService::class.java))
            atualizarStatusPainel()
        })
        v.addView(killCard)

        scroll.addView(v)
        return scroll
    }

    // =====================================================================
    // ABA 4: AJUSTES
    // =====================================================================
    private fun buildTabAjustes(): ScrollView {
        val scroll = ScrollView(this).apply { setBackgroundColor(CopilotDesignSystem.COLOR_BG) }
        val v = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                CopilotDesignSystem.dp(this@MainActivity, 16),
                CopilotDesignSystem.dp(this@MainActivity, 18),
                CopilotDesignSystem.dp(this@MainActivity, 16),
                CopilotDesignSystem.dp(this@MainActivity, 18),
            )
        }

        val serverCard = CopilotDesignSystem.createCard(this)
        serverCard.addView(CopilotDesignSystem.createSectionTitle(this, "☁️ SERVIDOR MCP"))
        val prefs = getSharedPreferences("copilot_cloud_prefs", Context.MODE_PRIVATE)

        val urlEdit = EditText(this).apply {
            setText(DynamicEndpointManager.getUrl(this@MainActivity))
            hint = "URL (ex: https://koyeb.app)"
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            textSize = 14f
            setPadding(CopilotDesignSystem.dp(this@MainActivity, 16), CopilotDesignSystem.dp(this@MainActivity, 18), CopilotDesignSystem.dp(this@MainActivity, 16), CopilotDesignSystem.dp(this@MainActivity, 18))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#0D1424"))
                cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 12).toFloat()
                setStroke(CopilotDesignSystem.dp(this@MainActivity, 1), CopilotDesignSystem.COLOR_BORDER)
            }
        }
        val tokenEdit = EditText(this).apply {
            setText(DynamicEndpointManager.getToken(this@MainActivity))
            hint = "Token Secreto (COPILOT_TOKEN)"
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            textSize = 14f
            setPadding(CopilotDesignSystem.dp(this@MainActivity, 16), CopilotDesignSystem.dp(this@MainActivity, 18), CopilotDesignSystem.dp(this@MainActivity, 16), CopilotDesignSystem.dp(this@MainActivity, 18))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#0D1424"))
                cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 12).toFloat()
                setStroke(CopilotDesignSystem.dp(this@MainActivity, 1), CopilotDesignSystem.COLOR_BORDER)
            }
        }
        serverCard.addView(urlEdit)
        serverCard.addView(tokenEdit)
        serverCard.addView(CopilotDesignSystem.createPrimaryButton(
            this, "💾 SALVAR CONEXÃO",
            Color.parseColor("#059669")
        ) {
            prefs.edit()
                .putString("url", urlEdit.text.toString().trim())
                .putString("token", tokenEdit.text.toString().trim())
                .apply()
        })
        if (MOSTRAR_EXTRAS) v.addView(serverCard)

        val voiceCard = CopilotDesignSystem.createCard(this)
        voiceCard.addView(CopilotDesignSystem.createSectionTitle(this, "🎙️ VOZ DO COPILOT"))
        val voiceRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 4f
        }
        VoicePersona.values().forEach { persona ->
            val cor = when (persona) {
                VoicePersona.ANIME -> Color.parseColor("#EC4899")
                VoicePersona.CINEMA -> CopilotDesignSystem.COLOR_PRIMARY
                VoicePersona.MECHA -> Color.parseColor("#EF4444")
                VoicePersona.ROBOTICO -> Color.parseColor("#22C55E")
            }
            val btn = buildVoiceButton(persona.rotulo, cor)
            btn.setOnClickListener {
                CopilotSettings.voicePersona = persona
                MascotOverlayService.instance?.aplicarConfiguracoes()
                MascotOverlayService.instance?.falar("Exemplo de voz ${persona.rotulo}")
            }
            voiceRow.addView(btn, LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this, 60), 1f)
                .apply { setMargins(2, 0, 2, 0) })
        }
        voiceCard.addView(voiceRow)

        val vozAtiva = CopilotSettings.vozAtiva
        voiceCard.addView(CopilotDesignSystem.createPrimaryButton(
            this,
            if (vozAtiva) "🔇 SILENCIAR VOZ" else "🔊 ATIVAR VOZ",
            if (vozAtiva) Color.parseColor("#334155") else Color.parseColor("#059669")
        ) {
            CopilotSettings.vozAtiva = !CopilotSettings.vozAtiva
            recarregarAbaAjustes()
        })
        v.addView(voiceCard)

        // ---- MASCOTE: tamanho, IA, anúncios, modo livre ----
        val mascoteCard = CopilotDesignSystem.createCard(this)
        mascoteCard.addView(CopilotDesignSystem.createSectionTitle(this, "🤖 MASCOTE"))
        mascoteCard.addView(CopilotDesignSystem.createStructuredTable(
            this,
            listOf(
                "Tamanho" to CopilotSettings.mascotSize.rotulo,
                "Presença humana" to HumanIdleWatcher.resumo(),
                "Passeio livre após" to "${CopilotSettings.minutosParaLivre} min sem toque",
            )
        ))

        val sizeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 3f
            setPadding(0, CopilotDesignSystem.dp(this@MainActivity, 8), 0, 0)
        }
        MascotSize.values().forEach { tamanho ->
            sizeRow.addView(CopilotDesignSystem.createPrimaryButton(
                this, tamanho.rotulo,
                if (CopilotSettings.mascotSize == tamanho) CopilotDesignSystem.COLOR_PRIMARY
                else Color.parseColor("#334155")
            ) {
                CopilotSettings.mascotSize = tamanho
                MascotOverlayService.instance?.aplicarConfiguracoes()
                recarregarAbaAjustes()
            }, LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(this, 48), 1f)
                .apply { setMargins(3, 0, 3, 0) })
        }
        mascoteCard.addView(sizeRow)

        mascoteCard.addView(buildToggleButton(
            "🧠 INTELIGÊNCIA AUTOMÁTICA",
            CopilotSettings.autoInteligencia
        ) {
            CopilotSettings.autoInteligencia = !CopilotSettings.autoInteligencia
            recarregarAbaAjustes()
        })

        mascoteCard.addView(buildToggleButton(
            "🚫 FECHAR ANÚNCIOS CHATOS",
            CopilotSettings.fecharAnuncios
        ) {
            CopilotSettings.fecharAnuncios = !CopilotSettings.fecharAnuncios
            recarregarAbaAjustes()
        })

        mascoteCard.addView(buildToggleButton(
            "🌙 PASSEAR QUANDO ESTIVER OCIOSO",
            CopilotSettings.modoLivreQuandoOcioso
        ) {
            CopilotSettings.modoLivreQuandoOcioso = !CopilotSettings.modoLivreQuandoOcioso
            recarregarAbaAjustes()
        })

        mascoteCard.addView(buildToggleButton(
            "🗺️ PASSEAR POR TODA A TELA",
            CopilotSettings.passeioTotal
        ) {
            CopilotSettings.passeioTotal = !CopilotSettings.passeioTotal
            recarregarAbaAjustes()
        })
        v.addView(mascoteCard)

        val tutorialCard = CopilotDesignSystem.createCard(this)
        tutorialCard.addView(CopilotDesignSystem.createSectionTitle(this, "📚 TUTORIAL & AJUDA"))
        tutorialCard.addView(CopilotDesignSystem.createPrimaryButton(
            this, "❓ ABRIR TUTORIAL & PERMISSÕES",
            CopilotDesignSystem.COLOR_PRIMARY
        ) {
            startActivity(Intent(this, OnboardingWizardActivity::class.java))
        })
        if (MOSTRAR_EXTRAS) v.addView(tutorialCard)

        // --- CARTAO DE BATERIA & 24/7 ---
        val batteryCard = CopilotDesignSystem.createCard(this)
        batteryCard.addView(CopilotDesignSystem.createSectionTitle(this, "🔋 BATERIA & OPERAÇÃO 24/7"))

        val optOk = AdaptiveBatteryGovernor.isIgnoringBatteryOptimizations(this)
        val ecoOn = AdaptiveBatteryGovernor.isEcoModeEnabled(this)
        val lvl = AdaptiveBatteryGovernor.getBatteryLevel(this)
        val notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            androidx.core.content.ContextCompat.checkSelfPermission(
                this, android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        } else true
        val currentFps = MascotOverlayService.instance?.getCurrentTargetFps()
        val fpsLabel = if (currentFps == null) {
            if (ecoOn) "🔋 Modo Eco: 15 FPS" else "⚡ Renderização: 120 FPS Ultra-Smooth"
        } else if (currentFps <= 15f) {
            "🔋 Modo Eco: 15 FPS"
        } else if (currentFps >= 120f) {
            "⚡ Renderização: 120 FPS Ultra-Smooth"
        } else {
            "⚡ Renderização: ${currentFps.toInt()} FPS"
        }

        batteryCard.addView(CopilotDesignSystem.createStructuredTable(
            this,
            listOf(
                "Nível da bateria" to (if (lvl >= 0) "$lvl%" else "Desconhecido"),
                "Otimização de bateria" to if (optOk) "✅Sem restrições" else "⚠️ Otimizada",
                "Modo Economia" to if (ecoOn) "🔋 Ativado (15 FPS)" else "⚡ Modo normal",
                "Renderização (motor 3D)" to fpsLabel,
                "Notificações (FGS)" to if (notifGranted) "✅ Permitidas" else "⚠️ Bloqueadas",
            )
        ))

        batteryCard.addView(CopilotDesignSystem.createPrimaryButton(
            this,
            if (optOk) "🔓 OTIMIZAÇÃO: SEM RESTRIÇÕES" else "🛡️ LIBERAR OTIMIZAÇÃO",
            if (optOk) Color.parseColor("#10B981") else Color.parseColor("#F59E0B")
        ) {
            if (!AdaptiveBatteryGovernor.isIgnoringBatteryOptimizations(this)) {
                AdaptiveBatteryGovernor.requestIgnoreBatteryOptimizations(this)
            }
        })

        batteryCard.addView(CopilotDesignSystem.createPrimaryButton(
            this,
            if (ecoOn) "🔋 DESATIVAR MODO ECONOMIA" else "🔋 ATIVAR MODO ECONOMIA",
            Color.parseColor("#334155")
        ) {
            AdaptiveBatteryGovernor.toggleEcoBatteryMode(this)
            // Re-render da aba Ajustes para refletir estado
            recarregarAbaAjustes()
        })
        if (MOSTRAR_EXTRAS) v.addView(batteryCard)

        // --- CARTAO: CALCULO RAPIDO ---
        val calcCard = CopilotDesignSystem.createCard(this)
        calcCard.addView(CopilotDesignSystem.createSectionTitle(this, "CALCULO RAPIDO"))
        val calcEdit = EditText(this).apply {
            hint = "2 + 3 * 4"
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            textSize = 15f
            setPadding(28, 18, 28, 18)
            inputType = android.text.InputType.TYPE_CLASS_TEXT
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#0F172A"))
                cornerRadius = 10f
                setStroke(1, Color.parseColor("#334155"))
            }
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, 8) }
        }
        val calcResult = TextView(this).apply {
            text = "Resultado: —"
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 16f
            setPadding(22, 10, 22, 10)
        }
        calcCard.addView(calcEdit)
        calcCard.addView(calcResult)
        calcCard.addView(CopilotDesignSystem.createPrimaryButton(
            this, "CALCULAR", Color.parseColor("#22C55E")
        ) {
            val expr = calcEdit.text?.toString().orEmpty()
            val r = calcularLocal(expr)
            calcResult.text = if (r != null) "Resultado: $r" else "Expressao invalida"
        })
        v.addView(calcCard)

        // --- CARTAO: IDEIA DO DIA ---
        val ideaCard = CopilotDesignSystem.createCard(this)
        ideaCard.addView(CopilotDesignSystem.createSectionTitle(this, "IDEIA & INSPIRACAO"))
        val ideaText = TextView(this).apply {
            text = "Toque no botao e seu Copilot te da uma ideia na hora."
            setTextColor(Color.parseColor("#C4B5FD"))
            textSize = 13f
            setPadding(22, 10, 22, 10)
        }
        ideaCard.addView(ideaText)
        ideaCard.addView(CopilotDesignSystem.createPrimaryButton(
            this, "ME DE UMA IDEIA", Color.parseColor("#A855F7")
        ) {
            val ideia = IDEIAS.random()
            ideaText.text = ideia
            MascotOverlayService.instance?.falar(ideia)
        })
        v.addView(ideaCard)

        val devCard = CopilotDesignSystem.createCard(this)
        devCard.addView(CopilotDesignSystem.createSectionTitle(this, "👤 DESENVOLVIDOR"))
        devCard.addView(CopilotDesignSystem.createStructuredTable(
            this,
            listOf(
                "Desenvolvedor" to "Henrique De Carvalho",
                "WhatsApp" to "+55 (21) 98315-8911",
                "E-mail" to "rickjax123@gmail.com",
                "Versão" to "1.0.0-HC",
            )
        ))
        v.addView(devCard)

        scroll.addView(v)
        return scroll
    }

    private fun buildVoiceButton(label: String, color: Int): Button =
        Button(this).apply {
            isAllCaps = false
            text = label
            textSize = 12f
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(color)
                cornerRadius = CopilotDesignSystem.dp(this@MainActivity, 12).toFloat()
            }
        }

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
    private fun recarregarAbaAjustes() {
        val parent = tabAjustes.parent as? FrameLayout ?: return
        val novo = buildTabAjustes()
        parent.removeView(tabAjustes)
        parent.addView(novo)
        tabAjustes = novo
        selectTab(currentTab) // mantem o foco na aba em que o usuario estava
    }

    // =====================================================================
    // Painel de status
    // =====================================================================
    private fun atualizarStatusPainel() {
        val overlayOk = Settings.canDrawOverlays(this)
        val accessOk = isAccessibilityEnabled()
        val ultra = CopilotCoreState.currentMode == CopilotMode.ULTRA_SECRET

        uiModePill.text = if (ultra) "🔥 MODO ULTRA" else "🛡️ MODO NORMAL"
        uiModePill.setTextColor(
            if (ultra) CopilotDesignSystem.COLOR_ULTRA else CopilotDesignSystem.COLOR_PRIMARY
        )

        txtStatusOverlay.text = if (overlayOk) "✅ Sobreposição: ATIVA" else "⏳ Sobreposição: pendente"
        txtStatusOverlay.setTextColor(if (overlayOk) CopilotDesignSystem.COLOR_SUCCESS else CopilotDesignSystem.COLOR_ULTRA)

        txtStatusAccess.text = if (accessOk) "✅ Acessibilidade: ATIVA" else "⏳ Acessibilidade: pendente"
        txtStatusAccess.setTextColor(if (accessOk) CopilotDesignSystem.COLOR_SUCCESS else CopilotDesignSystem.COLOR_ULTRA)
    }

    private fun isAccessibilityEnabled(): Boolean {
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabledServices.contains(packageName)
    }
}

/** Mini-parser de expressoes aritmeticas: 2 + 3 * 4, (1+2) * 3, etc. */
private class CalcParser(private val tokens: List<String>) {
    private var pos = 0

    private fun peek(): String? = tokens.getOrNull(pos)
    private fun next(): String? = tokens.getOrNull(pos++)

    fun parse(): Double? {
        val v = parseExpr()
        return if (pos == tokens.size) v else null
    }

    private fun parseExpr(): Double? {
        var v = parseTerm() ?: return null
        while (true) {
            when (peek()) {
                "+" -> { next(); val r = parseTerm() ?: return null; v += r }
                "-" -> { next(); val r = parseTerm() ?: return null; v -= r }
                else -> return v
            }
        }
    }

    private fun parseTerm(): Double? {
        var v = parseFactor() ?: return null
        while (true) {
            when (peek()) {
                "*" -> { next(); val r = parseFactor() ?: return null; v *= r }
                "/" -> { next(); val r = parseFactor() ?: return null; if (r == 0.0) return null; v /= r }
                else -> return v
            }
        }
    }

    private fun parseFactor(): Double? {
        val t = next() ?: return null
        return when (t) {
            "(" -> { val v = parseExpr(); if (next() == ")") v else null }
            "+" -> parseFactor()
            "-" -> parseFactor()?.let { -it }
            else -> t.toDoubleOrNull()
        }
    }
}
