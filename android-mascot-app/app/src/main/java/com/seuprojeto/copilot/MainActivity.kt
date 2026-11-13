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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rootScroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0B0F19"))
            isFillViewport = true
        }

        val mainContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 60, 40, 60)
        }

        // --- CABEÇALHO ---
        val headerTitle = TextView(this).apply {
            text = "COPILOT ULTRA 3D"
            textSize = 24f
            setTextColor(Color.parseColor("#38BDF8"))
            typeface = Typeface.DEFAULT_BOLD
        }
        val headerSub = TextView(this).apply {
            text = "Nucleo Autonomo - Visao, Voz & Execucao MT5"
            textSize = 13f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 4, 0, 32)
        }
        mainContainer.addView(headerTitle)
        mainContainer.addView(headerSub)

        // --- CARD 1: TELEMETRIA ---
        val statusCard = createCardLayout()
        statusCard.addView(createSectionTitle("📡 TELEMETRIA DO SISTEMA"))
        txtStatusOverlay = createStatusRow("Verificando sobreposicao...")
        txtStatusAccess = createStatusRow("Verificando acessibilidade...")
        txtStatusMode = createStatusRow("Verificando modo...")
        statusCard.addView(txtStatusOverlay)
        statusCard.addView(txtStatusAccess)
        statusCard.addView(txtStatusMode)
        mainContainer.addView(statusCard)

        // --- CARD RPG: SELECAO DE GENERO / PERSONAGEM ---
        val rpgCard = createCardLayout()
        rpgCard.addView(createSectionTitle("⚔️ SELEÇÃO DE PERSONAGEM RPG"))

        val genderRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 2f
        }

        val btnMasc = Button(this).apply {
            text = "♂️ MASCULINO"
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#1D4ED8"))
                cornerRadius = 14f
            }
            layoutParams = LinearLayout.LayoutParams(0, 105, 1f).apply {
                setMargins(0, 0, 10, 0)
            }
            setOnClickListener {
                MascotRpgEngine.setGender(this@MainActivity, MascotGender.MASCULINE)
                log("Gênero selecionado: MASCULINO (Aprendiz Urbano / Cavaleiro Titânio)")
                atualizarStatusPainel()
            }
        }

        val btnFem = Button(this).apply {
            text = "♀️ FEMININO"
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#BE185D"))
                cornerRadius = 14f
            }
            layoutParams = LinearLayout.LayoutParams(0, 105, 1f).apply {
                setMargins(10, 0, 0, 0)
            }
            setOnClickListener {
                MascotRpgEngine.setGender(this@MainActivity, MascotGender.FEMININE)
                log("Gênero selecionado: FEMININO (Exploradora Tech / Valquíria Obsidian)")
                atualizarStatusPainel()
            }
        }

        genderRow.addView(btnMasc)
        genderRow.addView(btnFem)
        rpgCard.addView(genderRow)
        mainContainer.addView(rpgCard)

        // --- CARD 2: CONTROLE DO MASCOTE ---
        val controlCard = createCardLayout()
        controlCard.addView(createSectionTitle("🤖 CONTROLE DO MASCOTE 3D"))

        val btnInvocar = createStyledButton("🚀 INVOCAR MASCOTE NA TELA", "#0284C7") {
            if (!Settings.canDrawOverlays(this)) {
                log("ERRO: Libere a permissao 'Aparecer sobre outros' primeiro.")
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
                return@createStyledButton
            }
            val i = Intent(this, MascotOverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i) else startService(i)
            log("Mascote 3D invocado e ativo sobre a tela.")
            atualizarStatusPainel()
        }

        val btnPararMascote = createStyledButton("🛑 RECOLHER MASCOTE (PARAR SERVIÇO)", "#334155") {
            stopService(Intent(this, MascotOverlayService::class.java))
            log("Mascote 3D recolhido da tela.")
            atualizarStatusPainel()
        }

        controlCard.addView(btnInvocar)
        controlCard.addView(btnPararMascote)
        mainContainer.addView(controlCard)

        // --- CARD 3: PERMISSÕES ---
        val permCard = createCardLayout()
        permCard.addView(createSectionTitle("🛡️ PERMISSÕES & PERSISTÊNCIA 24/7"))

        val btnPermBase = createStyledButton("1. Liberar Voz, Sobreposição & Bateria", "#1E293B") {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 10)
            if (!Settings.canDrawOverlays(this)) {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            }
            val pm = getSystemService(POWER_SERVICE) as PowerManager
            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                startActivity(
                    Intent(
                        Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                        Uri.parse("package:$packageName")
                    )
                )
            }
            log("Solicitacao de permissoes base enviada.")
        }

        val btnPermAccess = createStyledButton("2. Ativar Acessibilidade (Anti-Anúncio/Volume)", "#1E293B") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            log("Abrindo menu de Acessibilidade do sistema.")
        }

        permCard.addView(btnPermBase)
        permCard.addView(btnPermAccess)
        mainContainer.addView(permCard)

        // --- CARD 4: CONEXÃO NUVEM ---
        val prefs = getSharedPreferences("copilot_cloud_prefs", Context.MODE_PRIVATE)
        val cloudCard = createCardLayout()
        cloudCard.addView(createSectionTitle("☁️ CONEXÃO NUVEM MCP & MT5"))

        editHubUrl = createStyledInput(
            "URL do Servidor (ex: https://koyeb.app)",
            prefs.getString("url", "") ?: ""
        )
        editApiToken = createStyledInput(
            "Token Secreto (COPILOT_TOKEN)",
            prefs.getString("token", "") ?: ""
        )

        val btnSalvarConfig = createStyledButton("💾 SALVAR CONEXÃO DIRETO NO APP", "#059669") {
            prefs.edit()
                .putString("url", editHubUrl.text.toString().trim())
                .putString("token", editApiToken.text.toString().trim())
                .apply()
            log("Credenciais da nuvem salvas internamente com sucesso.")
        }

        cloudCard.addView(editHubUrl)
        cloudCard.addView(editApiToken)
        cloudCard.addView(btnSalvarConfig)
        mainContainer.addView(cloudCard)

        // --- CARD 5: KILL-SWITCH ---
        val btnKill = createStyledButton("⚠️ PARADA DE EMERGÊNCIA (KILL-SWITCH)", "#DC2626") {
            CopilotCoreState.currentMode = CopilotMode.NORMAL
            CopilotCoreState.isSystemPaused = true
            stopService(Intent(this, MascotOverlayService::class.java))
            log("KILL-SWITCH ACIONADO: sistema pausado em Modo Normal.")
            atualizarStatusPainel()
        }
        mainContainer.addView(btnKill)

        // --- CONSOLE ---
        val logCard = createCardLayout()
        logCard.addView(createSectionTitle("📟 CONSOLE DE ATIVIDADE"))
        txtConsoleLog = TextView(this).apply {
            text = "> Sistema inicializado. Aguardando comandos..."
            textSize = 12f
            setTextColor(Color.parseColor("#4ADE80"))
            typeface = Typeface.MONOSPACE
        }
        logCard.addView(txtConsoleLog)
        mainContainer.addView(logCard)

        // --- CARD 6: DESENVOLVEDOR & AUTORIA ---
        val devCard = createCardLayout()
        devCard.addView(createSectionTitle("👨‍💻 DESENVOLVEDOR & PROPRIEDADE INTELECTUAL"))
        val txtDevInfo = TextView(this).apply {
            text = "Desenvolvido por: Henrique De Carvalho\n" +
                "Contato: +55 (21) 98315-8911\n" +
                "E-mail: rickjax123@gmail.com\n" +
                "Versao: 1.0.0-HC (Arquitetura Propria)\n" +
                "Repositorio: apolopanda500/copilot-ultra-3d-system"
            textSize = 13f
            setTextColor(Color.parseColor("#E2E8F0"))
            setLineSpacing(6f, 1.0f)
        }
        devCard.addView(txtDevInfo)
        mainContainer.addView(devCard)

        rootScroll.addView(mainContainer)
        setContentView(rootScroll)
    }

    override fun onResume() {
        super.onResume()
        atualizarStatusPainel()
    }

    private fun atualizarStatusPainel() {
        val overlayOk = Settings.canDrawOverlays(this)
        txtStatusOverlay.text = if (overlayOk) {
            "✅ Sobreposicao Flutuante: LIBERADA"
        } else {
            "❌ Sobreposicao Flutuante: PENDENTE"
        }
        txtStatusOverlay.setTextColor(
            if (overlayOk) Color.parseColor("#4ADE80") else Color.parseColor("#F87171")
        )

        val accessOk = isAccessibilityEnabled()
        txtStatusAccess.text = if (accessOk) {
            "✅ Acessibilidade (Olhos/Maos): ATIVA"
        } else {
            "❌ Acessibilidade (Olhos/Maos): INATIVA"
        }
        txtStatusAccess.setTextColor(
            if (accessOk) Color.parseColor("#4ADE80") else Color.parseColor("#F87171")
        )

        val isUltra = CopilotCoreState.currentMode == CopilotMode.ULTRA_SECRET
        txtStatusMode.text = if (isUltra) {
            "🔥 Modo Ativo: ULTRA DESBLOQUEADO"
        } else {
            "🛡️ Modo Ativo: NORMAL (Seguro)"
        }
        txtStatusMode.setTextColor(
            if (isUltra) Color.parseColor("#FBBF24") else Color.parseColor("#38BDF8")
        )
    }

    private fun isAccessibilityEnabled(): Boolean {
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabledServices.contains(packageName)
    }

    private fun log(msg: String) {
        txtConsoleLog.append("\n> $msg")
    }

    private fun createCardLayout(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 28, 32, 28)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#161E2E"))
                cornerRadius = 24f
                setStroke(2, Color.parseColor("#1E293B"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 28)
            }
        }
    }

    private fun createSectionTitle(title: String): TextView {
        return TextView(this).apply {
            text = title
            textSize = 12f
            setTextColor(Color.parseColor("#94A3B8"))
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 0, 0, 16)
        }
    }

    private fun createStatusRow(label: String): TextView {
        return TextView(this).apply {
            text = label
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(0, 6, 0, 6)
        }
    }

    private fun createStyledButton(label: String, hexColor: String, onClick: () -> Unit): Button {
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
                115
            ).apply {
                setMargins(0, 8, 0, 12)
            }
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
            setPadding(24, 20, 24, 20)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#0F172A"))
                cornerRadius = 12f
                setStroke(2, Color.parseColor("#334155"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 6, 0, 14)
            }
        }
    }
}
