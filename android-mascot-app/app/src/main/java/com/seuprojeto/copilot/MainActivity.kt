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
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class MainActivity : AppCompatActivity() {

    private lateinit var txtStatusOverlay: TextView
    private lateinit var txtStatusAccess: TextView
    private lateinit var txtStatusMode: TextView
    private lateinit var txtConsoleLog: TextView
    private lateinit var editHubUrl: EditText
    private lateinit var editApiToken: EditText
    private lateinit var advancedLayout: LinearLayout
    private lateinit var btnToggleAdvanced: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RealTimeSelfHealing.installGlobalCrashShield(this)

        val onboarded = getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE)
            .getBoolean("onboarding_completed", false)
        if (!onboarded || !Settings.canDrawOverlays(this)) {
            val i = Intent(this, OnboardingWizardActivity::class.java)
            startActivity(i)
            finish()
            return
        }

        val rootScroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0B0F19"))
            isFillViewport = true
        }

        val mainContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 56, 36, 60)
        }

        // =====================================================
        // 1) HERO CARD — foco total no mascote
        // =====================================================
        val heroCard = createCardLayout(
            padding = 40,
            stroke = Color.parseColor("#38BDF8")
        )

        heroCard.addView(TextView(this).apply {
            text = "👋 OLÁ, HENRIQUE"
            textSize = 13f
            setTextColor(Color.parseColor("#38BDF8"))
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 0, 0, 6)
        })
        heroCard.addView(TextView(this).apply {
            text = "O SEU COMPANHEIRO DE IA ESTÁ PRONTO"
            textSize = 15f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 0, 0, 4)
        })
        heroCard.addView(TextView(this).apply {
            text = "Flutua sobre os seus apps, fecha anúncios,"
            textSize = 12f
            setTextColor(Color.parseColor("#94A3B8"))
        })
        heroCard.addView(TextView(this).apply {
            text = "responde a voz e opera junto com você."
            textSize = 12f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 0, 0, 22)
        })

        val btnHero = createStyledButton("🚀 INVOCAR MASCOTE NA TELA", "#0284C7", height = 150) {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                ))
                return@createStyledButton
            }
            val i = Intent(this, MascotOverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(i)
            } else {
                startService(i)
            }
            atualizarStatusPainel()
        }
        val btnRecolher = createStyledButton("Recolher mascote", "#334155", height = 100) {
            stopService(Intent(this, MascotOverlayService::class.java))
            atualizarStatusPainel()
        }

        heroCard.addView(btnHero)
        heroCard.addView(btnRecolher)

        // Chips de status (tetris: 3 pequenos)
        txtStatusOverlay = createChip("Sobreposição: verificando…")
        txtStatusAccess = createChip("Acessibilidade: verificando…")
        txtStatusMode = createChip("Modo: verificando…")

        val chipsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        chipsRow.addView(txtStatusOverlay, chipParams(1.2f))
        chipsRow.addView(txtStatusAccess, chipParams(1.2f))
        chipsRow.addView(txtStatusMode, chipParams(1.0f))
        heroCard.addView(chipsRow)

        mainContainer.addView(heroCard)

        // =====================================================
        // 2) GUIA DE GESTOS (compacto)
        // =====================================================
        val gestureCard = createCardLayout()
        gestureCard.addView(createSectionTitle("✋ GESTO DO MASCOTE"))
        gestureCard.addView(createGestureRow("1 toque", "Para/continua no canto (Estacionado vivo)"))
        gestureCard.addView(createGestureRow("Arrastar", "Mover livremente pela tela"))
        gestureCard.addView(createGestureRow("Dizer \"Mascote…\"", "Comando de voz (sem tocar na tela)"))
        gestureCard.addView(createGestureRow("Canto inferior esquerdo + 8 toques", "Entra/sai do Modo Ultra"))
        mainContainer.addView(gestureCard)

        // =====================================================
        // 3) RPG — SELEÇÃO DE PERSONAGEM
        // =====================================================
        val rpgCard = createCardLayout()
        rpgCard.addView(createSectionTitle("⚔️ PERSONAGEM DO MASCOTE"))

        val genderRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 2f
        }
        val btnMasc = createHalfButton("♂️ MASCULINO", "#1D4ED8") {
            MascotRpgEngine.setGender(this@MainActivity, MascotGender.MASCULINE)
        }
        val btnFem = createHalfButton("♀️ FEMININO", "#BE185D") {
            MascotRpgEngine.setGender(this@MainActivity, MascotGender.FEMININE)
        }
        genderRow.addView(btnMasc)
        genderRow.addView(btnFem)
        rpgCard.addView(genderRow)
        mainContainer.addView(rpgCard)

        // =====================================================
        // 4) TOGGLE — CONFIGURAÇÕES AVANÇADAS
        // =====================================================
        btnToggleAdvanced = Button(this).apply {
            text = "⚙️ Configurações avançadas"
            textSize = 13f
            setTextColor(Color.parseColor("#94A3B8"))
            isAllCaps = false
            background = null
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener {
                advancedLayout.visibility = if (advancedLayout.visibility == View.VISIBLE) {
                    text = "⚙️ Configurações avançadas"
                    View.GONE
                } else {
                    text = "⚙️ Ocultar configurações avançadas"
                    View.VISIBLE
                }
            }
        }
        mainContainer.addView(btnToggleAdvanced)

        // Botao discreto para reabrir o tutorial (sempre visivel)
        val btnReview = Button(this).apply {
            text = "❓ Rever Tutorial & Permissões"
            textSize = 11f
            setTextColor(Color.parseColor("#64748B"))
            isAllCaps = false
            background = null
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener {
                startActivity(Intent(this@MainActivity, OnboardingWizardActivity::class.java))
            }
        }
        mainContainer.addView(btnReview)

        advancedLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
        }

        // --- Permissões ---
        val permCard = createCardLayout()
        permCard.addView(createSectionTitle("🛡️ PERMISSÕES & BATERIA"))

        permCard.addView(createStyledButton("1. Liberar Voz, Sobreposição & Bateria", "#1E293B") {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 10)
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                ))
            }
            val pm = getSystemService(POWER_SERVICE) as PowerManager
            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                startActivity(Intent(
                    Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:$packageName")
                ))
            }
            log("Solicitação de permissões base enviada.")
        })
        permCard.addView(createStyledButton("2. Ativar Acessibilidade (Anti-Anúncio)", "#1E293B") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        advancedLayout.addView(permCard)

        // --- Conexão nuvem ---
        val prefs = getSharedPreferences("copilot_cloud_prefs", Context.MODE_PRIVATE)
        val cloudCard = createCardLayout()
        cloudCard.addView(createSectionTitle("☁️ CONEXÃO NUVEM (MCP / MT5)"))

        editHubUrl = createStyledInput(
            "URL do Servidor (ex: https://koyeb.app)",
            prefs.getString("url", "") ?: ""
        )
        editApiToken = createStyledInput(
            "Token Secreto (COPILOT_TOKEN)",
            prefs.getString("token", "") ?: ""
        )

        cloudCard.addView(editHubUrl)
        cloudCard.addView(editApiToken)
        cloudCard.addView(createStyledButton("Salvar conexão", "#059669") {
            prefs.edit()
                .putString("url", editHubUrl.text.toString().trim())
                .putString("token", editApiToken.text.toString().trim())
                .apply()
            log("Credenciais salvas.")
        })
        advancedLayout.addView(cloudCard)

        // --- Kill-switch ---
        advancedLayout.addView(createStyledButton("⚠️ PARADA DE EMERGÊNCIA (KILL-SWITCH)", "#DC2626") {
            CopilotCoreState.currentMode = CopilotMode.NORMAL
            CopilotCoreState.isSystemPaused = true
            stopService(Intent(this, MascotOverlayService::class.java))
            atualizarStatusPainel()
        })

        // --- Console ---
        val logCard = createCardLayout()
        logCard.addView(createSectionTitle("📟 CONSOLE"))
        txtConsoleLog = TextView(this).apply {
            text = "> Sistema inicializado."
            textSize = 11f
            setTextColor(Color.parseColor("#4ADE80"))
            typeface = Typeface.MONOSPACE
        }
        logCard.addView(txtConsoleLog)
        advancedLayout.addView(logCard)

        // --- Desenvolvedor ---
        val devCard = createCardLayout()
        devCard.addView(createSectionTitle("👨‍💻 DESENVOLVEDOR"))
        devCard.addView(TextView(this).apply {
            text = "Henrique De Carvalho\n+55 (21) 98315-8911\nrickjax123@gmail.com\n\nversão 1.0.0-HC"
            textSize = 12f
            setTextColor(Color.parseColor("#E2E8F0"))
            setLineSpacing(4f, 1.0f)
        })
        advancedLayout.addView(devCard)

        mainContainer.addView(advancedLayout)

        rootScroll.addView(mainContainer)
        setContentView(rootScroll)
    }

    override fun onResume() {
        super.onResume()
        atualizarStatusPainel()
    }

    private fun atualizarStatusPainel() {
        val overlayOk = Settings.canDrawOverlays(this)
        paintChip(txtStatusOverlay, overlayOk, "Sobreposição", "✅ ON", "❌ OFF")

        val accessOk = isAccessibilityEnabled()
        paintChip(txtStatusAccess, accessOk, "Acessibilidade", "✅ ON", "❌ OFF")

        val isUltra = CopilotCoreState.currentMode == CopilotMode.ULTRA_SECRET
        txtStatusMode.text = if (isUltra) "🔥 ULTRA" else "🛡️ NORMAL"
        txtStatusMode.setTextColor(if (isUltra) Color.parseColor("#FBBF24") else Color.parseColor("#38BDF8"))
    }

    private fun paintChip(view: TextView, ok: Boolean, none: String, on: String, off: String) {
        view.text = if (ok) on else off
        view.setTextColor(if (ok) Color.parseColor("#4ADE80") else Color.parseColor("#F87171"))
    }

    private fun isAccessibilityEnabled(): Boolean {
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabledServices.contains(packageName)
    }

    private fun log(msg: String) {
        if (::txtConsoleLog.isInitialized) {
            txtConsoleLog.append("\n> $msg")
        }
    }

    private fun chipParams(weight: Float) = LinearLayout.LayoutParams(
        0,
        LinearLayout.LayoutParams.WRAP_CONTENT,
        weight
    ).apply { setMargins(0, 0, 8, 0) }

    private fun createChip(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 11f
            setPadding(12, 10, 12, 10)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#0F172A"))
                cornerRadius = 12f
                setStroke(2, Color.parseColor("#1E293B"))
            }
        }
    }

    private fun createGestureRow(gesture: String, desc: String): LinearLayout {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(TextView(this).apply {
            text = gesture
            textSize = 12f
            setTextColor(Color.parseColor("#38BDF8"))
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.1f)
        })
        row.addView(TextView(this).apply {
            text = desc
            textSize = 12f
            setTextColor(Color.parseColor("#E2E8F0"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2.0f)
        })
        row.setPadding(0, 6, 0, 6)
        return row
    }

    private fun createCardLayout(
        padding: Int = 32,
        stroke: Int = Color.parseColor("#1E293B")
    ): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(padding, padding, padding, padding)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#161E2E"))
                cornerRadius = 24f
                setStroke(2, stroke)
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 24) }
        }
    }

    private fun createSectionTitle(title: String): TextView {
        return TextView(this).apply {
            text = title
            textSize = 12f
            setTextColor(Color.parseColor("#94A3B8"))
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 0, 0, 14)
        }
    }

    private fun createStyledButton(
        label: String,
        hexColor: String,
        height: Int = 115,
        onClick: () -> Unit
    ): Button {
        return Button(this).apply {
            text = label
            textSize = 13f
            isAllCaps = false
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(Color.parseColor(hexColor))
                cornerRadius = 16f
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                height
            ).apply { setMargins(0, 8, 0, 12) }
            setOnClickListener { onClick() }
        }
    }

    private fun createHalfButton(label: String, hexColor: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 12f
            isAllCaps = false
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(Color.parseColor(hexColor))
                cornerRadius = 14f
            }
            layoutParams = LinearLayout.LayoutParams(
                0,
                105,
                1f
            ).apply { setMargins(6, 6, 6, 6) }
            setOnClickListener { onClick() }
        }
    }

    private fun createStyledInput(hintText: String, initialValue: String): EditText {
        return EditText(this).apply {
            hint = hintText
            setText(initialValue)
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            textSize = 13f
            setPadding(22, 18, 22, 18)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#0F172A"))
                cornerRadius = 12f
                setStroke(2, Color.parseColor("#334155"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 6, 0, 12) }
        }
    }
}
