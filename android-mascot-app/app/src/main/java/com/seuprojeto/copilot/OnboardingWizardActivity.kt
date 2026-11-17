/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Onboarding Humano & Wizard de Permissoes)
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
import android.content.pm.PackageManager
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
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class OnboardingWizardActivity : AppCompatActivity() {
    // Mensagens tecnicas/genéricas escondidas por padrão (Cloud Save etc.).
    private val MOSTRAR_EXTRAS = false

    private var stepIndex = 0
    private lateinit var container: LinearLayout
    private val stepViews = mutableListOf<View>()

    private val runtimePermissionsBySdk: Array<String>
        get() {
            val perms = mutableListOf(
                Manifest.permission.RECORD_AUDIO,
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                perms.add(Manifest.permission.POST_NOTIFICATIONS)
            }
            return perms.toTypedArray()
        }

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

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0B0F19"))
            isFillViewport = true
        }
        container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 64)
        }
        scroll.addView(container)
        setContentView(scroll)

        renderHeader()
        renderStep(stepIndex)
    }

    private fun renderHeader() {
        val title = TextView(this).apply {
            text = "COPILOT ULTRA 3D"
            textSize = 22f
            setTextColor(Color.parseColor("#38BDF8"))
            typeface = Typeface.DEFAULT_BOLD
        }
        container.addView(title)

        val sub = TextView(this).apply {
            text = "Bem-vindo. Vamos preparar tudo em 4 passos."
            textSize = 14f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 6, 0, 24)
        }
        container.addView(sub)
    }

    private fun renderStep(step: Int) {
        stepIndex = step
        // Remove views antigas (exceto o header)
        val headerViewsCount = 2
        while (container.childCount > headerViewsCount) {
            container.removeViewAt(container.childCount - 1)
        }

        when (step) {
            0 -> stepBoasVindas()
            1 -> stepTutorial()
            2 -> stepPermissoes()
            3 -> stepConcluir()
            else -> finish()
        }
    }

    private fun salvaIdOperador() {
        val edit = findViewById<android.widget.EditText>(1001)
        if (edit != null) {
            val v = edit.text.toString().trim()
            if (v.isNotEmpty()) {
                getSharedPreferences("copilot_operator_auth", Context.MODE_PRIVATE)
                    .edit().putString("operator_id", v).apply()
            }
        }
    }

    // ========= Etapa 1: Boas-Vindas & Identidade =========
    private fun stepBoasVindas() {
        container.addView(makeCardTitle("👋 BOAS-VINDAS"))

        val nome = TextView(this).apply {
            text = "Oi! Eu sou o HC, seu companheiro 3D autônomo.\n" +
                "Vou aprender seu jeito, proteger sua tela e te ajudar no dia a dia."
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 18)
        }
        container.addView(nome)

        val operator = TextView(this).apply {
            text = "ID / E-mail do operador (para Cloud Save):"
            textSize = 12f
            setTextColor(Color.parseColor("#94A3B8"))
        }
        if (MOSTRAR_EXTRAS) container.addView(operator)

        val edit = android.widget.EditText(this).apply {
            id = 1001
            hint = "rickjax123@gmail.com"
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            textSize = 14f
            setPadding(32, 24, 32, 24)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#0F172A"))
                cornerRadius = 12f
                setStroke(2, Color.parseColor("#334155"))
            }
        }
        val savedId = getSharedPreferences("copilot_operator_auth", Context.MODE_PRIVATE)
            .getString("operator_id", "")
        edit.setText(savedId)
        edit.layoutParams = LinearLayout.LayoutParams(-1, -2).apply {
            setMargins(0, 8, 0, 18)
        }
        if (MOSTRAR_EXTRAS) container.addView(edit)

        val genderLabel = TextView(this).apply {
            text = "Escolha seu mascote:"
            textSize = 12f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 0, 0, 10)
        }
        container.addView(genderLabel)

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 2f
        }
        val btnMasc = Button(this).apply {
            isAllCaps = false
            text = "♂️ MASCULINO"
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#1D4ED8"))
                cornerRadius = 14f
            }
            layoutParams = LinearLayout.LayoutParams(0, 110, 1f)
            setOnClickListener {
                salvaIdOperador()
                com.seuprojeto.copilot.ui.design.GenderSystemReal.definirGeneroReal(
                    this@OnboardingWizardActivity, com.seuprojeto.copilot.GeneroMascote.MASCULINO
                )
                avanca()
            }
        }
        val btnFem = Button(this).apply {
            isAllCaps = false
            text = "♀️ FEMININO"
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#BE185D"))
                cornerRadius = 14f
            }
            layoutParams = LinearLayout.LayoutParams(0, 110, 1f)
            setOnClickListener {
                salvaIdOperador()
                com.seuprojeto.copilot.ui.design.GenderSystemReal.definirGeneroReal(
                    this@OnboardingWizardActivity, com.seuprojeto.copilot.GeneroMascote.FEMININO
                )
                avanca()
            }
        }
        row.addView(btnMasc)
        row.addView(btnFem)
        container.addView(row)
    }

    // ========= Etapa 2: Tutorial =========
    private fun stepTutorial() {
        container.addView(makeCardTitle("📖 COMO USAR (2/4)"))
        val items = listOf(
            "1 Toque" to "Reação do mascote (emoji + elasticidade)",
            "Arrastar" to "Mover o mascote; soltar trava no canto (metade do rosto)",
            "Segurar e arrastar para fora do canto" to "Liberta o mascote inteiro (soltar reativa)",
            "Toque na bolha" to "Devolver o mascote para a tela",
            "Segurar" to "Falar com o Copilot (Push-to-Talk)",
            "2 Toques" to "Ouvir comando (voz ou digitação) — modo OUVIR ativado",
            "Dizer \"Mascote...\"" to "Comando de voz sem tocar na tela",
            "Canto inf. esquerdo + 8 toques" to "Modo Ultra (habilidades pesadas)",
            "Volume (-) 3x" to "Parada de Emergência (Kill-Switch)",
        )
        for ((gesture, desc) in items) {
            container.addView(makeGestureRow(gesture, desc))
        }
        container.addView(makePrimaryButton("PRÓXIMO: PERMISSÕES") { renderStep(2) })
    }

    // ========= Etapa 3: Checklist de Permissões (ao vivo, com redirecionamento) =========
    private var checklistResumo: TextView? = null
    private val checklistStatus = mutableListOf<Pair<TextView, () -> Boolean>>()

    private fun stepPermissoes() {
        container.addView(makeCardTitle("🔐 PERMISSÕES (3/4)"))

        val desc = TextView(this).apply {
            text = "Toque em cada item para abrir a tela certa. Quando o botão ficar verde (✓), pode seguir. Nada aqui é opcional para o mascote operar de verdade."
            textSize = 13f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 0, 0, 12)
        }
        container.addView(desc)

        // Resumo no topo: "3 de 5 permissões ativas"
        checklistResumo = TextView(this).apply {
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#FCD34D"))
            setPadding(0, 0, 0, 16)
        }
        container.addView(checklistResumo)

        checklistStatus.clear()

        fun addRow(
            titulo: String,
            detalhe: String,
            rotuloAcao: String,
            status: () -> Boolean,
            onClick: () -> Unit
        ) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                isClickable = true
                setOnClickListener { onClick() }
                setPadding(24, 18, 24, 18)
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#0F172A"))
                    cornerRadius = 16f
                    setStroke(1, Color.parseColor("#334155"))
                }
                layoutParams = LinearLayout.LayoutParams(-1, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 0, 0, 12)
                }
            }
            val info = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            info.addView(TextView(this).apply {
                text = titulo; textSize = 13f; setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD
            })
            info.addView(TextView(this).apply {
                text = detalhe; textSize = 10f; setTextColor(Color.parseColor("#94A3B8")); setPadding(0, 2, 0, 0)
            })
            info.addView(TextView(this).apply {
                text = "→ $rotuloAcao"; textSize = 10f; setTextColor(Color.parseColor("#38BDF8")); setPadding(0, 4, 0, 0)
            })
            val statusTxt = TextView(this).apply {
                text = "…"; textSize = 22f; setPadding(16, 0, 0, 0)
            }
            row.addView(info)
            row.addView(statusTxt)
            container.addView(row)
            checklistStatus.add(statusTxt to status)
        }

        // 1) Microfone + Voz (runtime)
        addRow(
            "Microfone & Voz",
            "Para o mascote te ouvir, responder por voz e entender comandos.",
            "Permitir microfone",
            { ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED }
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 100)
        }

        // 2) Notificações (runtime API 33+ / tela de configurações)
        addRow(
            "Notificações",
            "Para o mascote te avisar de alertas, sinais e emergências.",
            "Permitir notificações",
            {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                    ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                else androidx.core.app.NotificationManagerCompat.from(this).areNotificationsEnabled()
            }
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            } else {
                startActivity(Intent("android.settings.APP_NOTIFICATION_SETTINGS").apply {
                    putExtra("android.provider.extra.APP_PACKAGE", packageName)
                })
            }
        }

        // 3) Sobreposição / flutuar sobre outros apps
        addRow(
            "Sobreposição Flutuante (Tela)",
            "Permite o mascote ficar flutuando sobre qualquer app (o coração do Copilot).",
            "Abrir: Permitir sobreposição",
            { Settings.canDrawOverlays(this) }
        ) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }

        // 4) Acessibilidade (olhos e mãos do mascote)
        addRow(
            "Olhos & Mãos (Acessibilidade)",
            "Permite ao mascote ver a tela, fechar anúncios e preencher/clicar por você.",
            "Abrir: Acessibilidade",
            {
                val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
                enabled?.contains(packageName) == true
            }
        ) {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        // 5) Bateria sem hibernação (24/7)
        addRow(
            "Energia 24/7 (Sem Hibernar)",
            "Impede o Android de apagar o mascote quando a tela fica ociosa.",
            "Abrir: Otimização de bateria",
            {
                val pm = getSystemService(POWER_SERVICE) as PowerManager
                pm.isIgnoringBatteryOptimizations(packageName)
            }
        ) {
            startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.parse("package:$packageName")
            })
        }

        val tip = TextView(this).apply {
            text = "Dica Android 13+: se o botão de Acessibilidade ficar bloqueado, vá em " +
                "Configurações › Aplicativos › Copilot Ultra 3D › menu (3 pontos) › " +
                "\"Permitir configurações restritas\" e ative."
            textSize = 11f
            setTextColor(Color.parseColor("#64748B"))
            setPadding(0, 4, 0, 14)
        }
        container.addView(tip)

        atualizarChecklist()

        container.addView(makePrimaryButton("VERIFICAR DE NOVO ↻") { atualizarChecklist() })
        container.addView(makePrimaryButton("PRÓXIMO: CONCLUIR") { renderStep(3) })
    }

    /** Atualiza ✓/… e o resumo "X de 5 permissões ativas". */
    private fun atualizarChecklist() {
        var ok = 0
        for ((txt, provider) in checklistStatus) {
            val ativado = try { provider() } catch (_: Exception) { false }
            txt.text = if (ativado) "✓" else "○"
            txt.setTextColor(if (ativado) Color.parseColor("#22C55E") else Color.parseColor("#F59E0B"))
            if (ativado) ok++
        }
        checklistResumo?.text = when (ok) {
            checklistStatus.size -> "✅ $ok de ${checklistStatus.size} permissões ativas — tudo pronto!"
            0 -> "○ 0 de ${checklistStatus.size} permissões ativas — toque nos itens acima"
            else -> "● $ok de ${checklistStatus.size} permissões ativas — faltam ${checklistStatus.size - ok}"
        }
    }

    // ========= Etapa 4: Concluir =========
    private fun stepConcluir() {
        container.addView(makeCardTitle("✅ PRONTO!"))

        val summary = TextView(this).apply {
            text = "Tudo preparado. Seu mascote 3D está pronto"
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 8)
        }
        container.addView(summary)

        val detail = TextView(this).apply {
            text = "Ao concluir, o Dashboard abre e o HC já estará flutuando na sua tela."
            textSize = 13f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 0, 0, 24)
        }
        container.addView(detail)

        container.addView(makePrimaryButton("CONCLUIR E INVOCAR MASCOTE") {
            getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE)
                .edit().putBoolean("onboarding_completed", true).apply()
            // Invoca o mascote imediatamente (se a permissão de sobreposição estiver ativa)
            if (Settings.canDrawOverlays(this)) {
                try {
                    val svc = Intent(this, MascotOverlayService::class.java)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(svc) else startService(svc)
                } catch (_: Exception) {}
            }
            val i = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
            startActivity(i)
            finish()
        })
    }

    private fun avanca() {
        renderStep(stepIndex.coerceAtMost(3).plus(1))
    }

    // ========= Helpers Visuais =========
    private fun makeCardTitle(title: String): TextView = TextView(this).apply {
        text = title
        textSize = 13f
        setTextColor(Color.parseColor("#38BDF8"))
        typeface = Typeface.DEFAULT_BOLD
        setPadding(0, 0, 0, 14)
    }

    private fun makeGestureRow(gesture: String, desc: String): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 6, 0, 6)
        }
        row.addView(TextView(this).apply {
            text = gesture
            textSize = 12f
            setTextColor(Color.parseColor("#38BDF8"))
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.2f)
        })
        row.addView(TextView(this).apply {
            text = desc
            textSize = 12f
            setTextColor(Color.parseColor("#E2E8F0"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.8f)
        })
        return row
    }

    private fun makePrimaryButton(label: String, onClick: () -> Unit): Button = Button(this).apply {
        isAllCaps = false
        text = label
        textSize = 14f
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER
        background = GradientDrawable().apply {
            setColor(Color.parseColor("#0284C7"))
            cornerRadius = 16f
        }
        layoutParams = LinearLayout.LayoutParams(-1, 140).apply {
            setMargins(0, 12, 0, 6)
        }
        setOnClickListener { onClick() }
    }

    private fun makeSecondaryButton(label: String, onClick: () -> Unit): Button = Button(this).apply {
        isAllCaps = false
        text = label
        textSize = 12f
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER
        background = GradientDrawable().apply {
            setColor(Color.parseColor("#1E293B"))
            cornerRadius = 14f
        }
        layoutParams = LinearLayout.LayoutParams(-1, 120).apply {
            setMargins(0, 6, 0, 12)
        }
        setOnClickListener { onClick() }
    }

    override fun onResume() {
        super.onResume()
        // Atualiza checklist ao voltar das configurações do sistema
        if (stepIndex == 2) renderStep(2)
    }
}
