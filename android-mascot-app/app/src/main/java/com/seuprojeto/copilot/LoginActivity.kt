/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Tela inicial - login e criação de conta)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 * Tela inicial padrão: se já existe conta e a sessão expirou, pede a senha.
 * Caso contrário, permite criar a conta (nome, e-mail, senha) na hora.
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class LoginActivity : AppCompatActivity() {

    private var modoCriar = false
    private lateinit var nomeEdit: android.widget.EditText
    private lateinit var emailEdit: android.widget.EditText
    private lateinit var senhaEdit: android.widget.EditText
    private lateinit var erroTxt: TextView
    private lateinit var btnEntrar: Button
    private lateinit var tabEntrar: Button
    private lateinit var tabCriar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableImmersiveFullscreen()
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
        RealTimeSelfHealing.installGlobalCrashShield(this)

        // Mascote sempre presente: aparece também na tela de login e fora do app.
        if (android.provider.Settings.canDrawOverlays(this)) {
            try {
                val svc = Intent(this, MascotOverlayService::class.java)
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) startForegroundService(svc) else startService(svc)
            } catch (_: Exception) {}
        }

        // Sessão salva (local criptografada + espelho na nuvem): entra direto.
        if (SessaoManager.entrarAutomatico(this)) {
            irParaApp()
            return
        }
        // Migração: sessão antiga já ativa e sem exigência de senha -> salva e entra.
        if (AccountManager.accountExiste(this) && AccountManager.sessaoAtiva(this) &&
            !AccountManager.exigirSenha(this) && SessaoManager.loginAutomatico(this)
        ) {
            SessaoManager.lembrar(this)
            irParaApp()
            return
        }

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0B0F19"))
            isFillViewport = true
            clipToPadding = false
        }
        val v = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(56, 72, 56, 64)
        }
        scroll.addView(v)
        setContentView(scroll)
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(scroll) { view, insets ->
            val sys = insets.getInsets(
                androidx.core.view.WindowInsetsCompat.Type.systemBars() or
                    androidx.core.view.WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(sys.left, sys.top, sys.right, sys.bottom.coerceAtLeast(24))
            insets
        }

        // Cabeçalho
        v.addView(TextView(this).apply {
            text = "COPILOT ULTRA 3D"
            textSize = 24f
            setTextColor(Color.parseColor("#38BDF8"))
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 0, 0, 4)
        })
        v.addView(TextView(this).apply {
            text = "Seu companheiro de IA autônomo"
            textSize = 13f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 0, 0, 28)
        })

        // Card da conta
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 28, 28, 28)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#0F172A"))
                cornerRadius = 22f
                setStroke(2, Color.parseColor("#334155"))
            }
            layoutParams = LinearLayout.LayoutParams(-1, -2)
        }
        v.addView(card)

        // Abas ENTRAR / CRIAR CONTA
        val tabs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 2f
            setPadding(0, 0, 0, 14)
        }
        tabEntrar = Button(this).apply {
            isAllCaps = false; text = "ENTRAR"; textSize = 13f
            setTextColor(Color.parseColor("#0B0F19"))
            background = GradientDrawable().apply { setColor(Color.parseColor("#38BDF8")); cornerRadius = 12f }
            layoutParams = LinearLayout.LayoutParams(0, 88, 1f).apply { setMargins(0, 0, 6, 0) }
            setOnClickListener { setModo(false) }
        }
        tabCriar = Button(this).apply {
            isAllCaps = false; text = "CRIAR CONTA"; textSize = 13f
            setTextColor(Color.parseColor("#E2E8F0"))
            background = GradientDrawable().apply { setColor(Color.parseColor("#1E293B")); cornerRadius = 12f }
            layoutParams = LinearLayout.LayoutParams(0, 88, 1f).apply { setMargins(6, 0, 0, 0) }
            setOnClickListener { setModo(true) }
        }
        tabs.addView(tabEntrar)
        tabs.addView(tabCriar)
        card.addView(tabs)

        nomeEdit = campo("Nome", false)
        emailEdit = campo("E-mail", false)
        senhaEdit = campo("Senha", true)
        card.addView(nomeEdit)
        card.addView(emailEdit)
        card.addView(senhaEdit)

        val lembrar = android.widget.CheckBox(this).apply {
            text = "Entrar automaticamente neste celular (login salvo)"
            textSize = 12f
            setTextColor(Color.parseColor("#94A3B8"))
            isChecked = SessaoManager.loginAutomatico(this@LoginActivity)
            setPadding(4, 8, 4, 10)
            setOnCheckedChangeListener { _, marcado ->
                SessaoManager.setLoginAutomatico(this@LoginActivity, marcado)
            }
        }
        card.addView(lembrar)

        val sessaoSalva = SessaoManager.contaSalva(this)
        if (sessaoSalva.isNotBlank()) {
            card.addView(TextView(this).apply {
                text = "Sessão salva: $sessaoSalva · use ENTRAR para retomar"
                textSize = 10f
                setTextColor(Color.parseColor("#22C55E"))
                setPadding(4, 0, 4, 8)
            })
        }

        erroTxt = TextView(this).apply {
            text = ""
            textSize = 11f
            setTextColor(Color.parseColor("#EF4444"))
            setPadding(2, 6, 2, 10)
        }
        card.addView(erroTxt)

        btnEntrar = Button(this).apply {
            isAllCaps = false; text = "ENTRAR"; textSize = 14f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable().apply { setColor(Color.parseColor("#0284C7")); cornerRadius = 14f }
            layoutParams = LinearLayout.LayoutParams(-1, 140)
            setOnClickListener { entrarOuCriar() }
        }
        card.addView(btnEntrar)

        // Estado inicial: já existe conta? mostrar login; senão, criar
        if (AccountManager.accountExiste(this)) {
            emailEdit.setText(AccountManager.email(this))
            setModo(false)
        } else {
            emailEdit.setText("rickjax123@gmail.com")
            setModo(true)
        }

        v.addView(TextView(this).apply {
            text = "A senha fica salva só neste celular (PBKDF2 + sal).\nNem a nuvem vê a sua senha."
            textSize = 10f
            setTextColor(Color.parseColor("#64748B"))
            gravity = Gravity.CENTER
            setPadding(0, 22, 0, 0)
        })
    }

    private fun campo(dica: String, senha: Boolean) = android.widget.EditText(this).apply {
        hint = dica
        setHintTextColor(Color.parseColor("#64748B"))
        setTextColor(Color.WHITE)
        textSize = 15f
        inputType = if (senha) InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD else InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        setPadding(28, 20, 28, 20)
        background = GradientDrawable().apply {
            setColor(Color.parseColor("#111B31"))
            cornerRadius = 12f
            setStroke(1, Color.parseColor("#334155"))
        }
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, 10) }
    }

    private fun setModo(criar: Boolean) {
        modoCriar = criar
        nomeEdit.visibility = if (criar) View.VISIBLE else View.GONE
        btnEntrar.text = if (criar) "CRIAR CONTA" else "ENTRAR"
        tabEntrar.background = GradientDrawable().apply { setColor(Color.parseColor(if (criar) "#1E293B" else "#38BDF8")); cornerRadius = 12f }
        tabCriar.background = GradientDrawable().apply { setColor(Color.parseColor(if (criar) "#38BDF8" else "#1E293B")); cornerRadius = 12f }
        tabEntrar.setTextColor(Color.parseColor(if (criar) "#E2E8F0" else "#0B0F19"))
        tabCriar.setTextColor(Color.parseColor(if (criar) "#0B0F19" else "#E2E8F0"))
        erroTxt.text = ""
    }

    private fun entrarOuCriar() {
        val nome = nomeEdit.text.toString().trim()
        val email = emailEdit.text.toString().trim().lowercase()
        val senha = senhaEdit.text.toString()
        erroTxt.text = ""

        if (email.isBlank()) { erro("Digite o seu e-mail."); return }
        if (!email.contains("@")) { erro("E-mail inválido."); return }
        if (senha.length < 6) { erro("A senha deve ter pelo menos 6 caracteres."); return }

        if (modoCriar) {
            if (nome.isBlank()) { erro("Digite o seu nome."); return }
            AccountManager.criarConta(this, nome, email, senha)
            SessaoManager.lembrar(this)
            // Conta nova: zera a preferência do operador para usar o mesmo e-mail nos comandos
            getSharedPreferences("copilot_operator_auth", Context.MODE_PRIVATE)
                .edit().putString("operator_id", email).apply()
            irParaApp()
            return
        }

        // Entrar
        if (!AccountManager.accountExiste(this)) { setModo(true); return }
        if (!AccountManager.verificarSenha(this, senha)) { erro("Senha incorreta. Tente novamente."); return }
        AccountManager.entrar(this)
        SessaoManager.lembrar(this)
        irParaApp()
    }

    private fun erro(msg: String) { erroTxt.text = msg }

    private fun irParaApp() {
        val onboarded = getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE).getBoolean("onboarding_completed", false)
        val destino = if (onboarded) MainActivity::class.java else OnboardingWizardActivity::class.java
        startActivity(Intent(this, destino).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        })
        finish()
    }

    /** Status bar sempre visível; barra de navegação pode minimizar (aparece por gesto). */
    private fun enableImmersiveFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.show(WindowInsetsCompat.Type.statusBars())
        controller.hide(WindowInsetsCompat.Type.navigationBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}
