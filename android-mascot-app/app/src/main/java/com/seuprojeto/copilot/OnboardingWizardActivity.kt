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
                MascotRpgEngine.setGender(this@OnboardingWizardActivity, MascotGender.MASCULINE)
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
                MascotRpgEngine.setGender(this@OnboardingWizardActivity, MascotGender.FEMININE)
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
            "1 Toque" to "Estacionar vivo na borda / acordar",
            "Arrastar" to "Mover o mascote livremente pela tela",
            "Dizer \"Mascote...\"" to "Comando de voz sem tocar na tela",
            "Canto inf. esquerdo + 8 toques" to "Modo Ultra (habilidades pesadas)",
            "Volume (-) 3x" to "Parada de Emergência (Kill-Switch)",
            "2 Toques" to "Trocar o traje do mascote",
        )
        for ((gesture, desc) in items) {
            container.addView(makeGestureRow(gesture, desc))
        }
        container.addView(makePrimaryButton("PRÓXIMO: PERMISSÕES") { renderStep(2) })
    }

    // ========= Etapa 3: Checklist de Permissões =========
    private fun stepPermissoes() {
        container.addView(makeCardTitle("🛡️ PERMISSÕES (3/4)"))

        val desc = TextView(this).apply {
            text = "Para o HC operar de verdade, preciso destas permissões.\n" +
                "Sem elas eu fico limitado."
            textSize = 13f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 0, 0, 16)
        }
        container.addView(desc)

        // Botão A: permissões runtime
        val btnPerms = makeSecondaryButton("A. Permissões de Sistema (Voz & Notificações)") {
            ActivityCompat.requestPermissions(this, runtimePermissionsBySdk, 100)
        }
        container.addView(btnPerms)

        // Botão B: Overlay
        val btnOverlay = makeSecondaryButton("B. Sobreposição Flutuante (Tela)" ) {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            }
        }
        container.addView(btnOverlay)

        // Botão C: Battery
        val btnBattery = makeSecondaryButton("C. Energia 24/7 (Sem Hibernação)") {
            val pm = getSystemService(POWER_SERVICE) as PowerManager
            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent)
            }
        }
        container.addView(btnBattery)

        // Botão D: Acessibilidade
        val btnAccess = makeSecondaryButton("D. Olhos & Mãos (Acessibilidade)") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        container.addView(btnAccess)

        val tip = TextView(this).apply {
            text = "Dica Android 13+: se o botão D ficar bloqueado, vá em Configurações > " +
                "Aplicativos > Copilot Ultra 3D > Menu (3 pontos) > Permitir configurações restritas."
            textSize = 11f
            setTextColor(Color.parseColor("#64748B"))
            setPadding(0, 18, 0, 18)
        }
        container.addView(tip)

        container.addView(makePrimaryButton("PRÓXIMO: CONCLUIR") {
            renderStep(3)
        })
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
