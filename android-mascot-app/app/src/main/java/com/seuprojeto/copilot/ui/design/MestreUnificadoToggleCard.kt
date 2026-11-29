package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.provider.Settings
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import com.seuprojeto.copilot.CopilotAccessibilityService
import com.seuprojeto.copilot.CopilotSettings
import com.seuprojeto.copilot.MascotOverlayService
import com.seuprojeto.copilot.automation.engine.CopilotMasterStopController
import com.seuprojeto.copilot.automation.engine.RealtimeNotificationCommandCenter
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub

object MestreUnificadoToggleCard {

    private fun dp(context: Context, v: Int): Int = (v * context.resources.displayMetrics.density).toInt()

    fun aplicarModoCompletoUnificado(context: Context, ativarTudo: Boolean) {
        val sp = context.getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE)
        sp.edit()
            .putBoolean("modo_mestre_unificado_ativo", ativarTudo)
            .putBoolean("acoes_automaticas_tela", ativarTudo)
            .putBoolean("auto_resume_opencode_ativo", ativarTudo)
            .putBoolean("skills_esportes_web_ativos", ativarTudo)
            .putBoolean("monitoramento_continuo_ativo", ativarTudo)
            .apply()


        if (ativarTudo) {
            if (Settings.canDrawOverlays(context)) {
                try { context.startService(Intent(context, MascotOverlayService::class.java)) } catch (_: Exception) {}
            }
            runCatching { RealtimeNotificationCommandCenter.atualizarNotificacaoAgora(context) }
            CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Modo Completo Ligado", "Todos os modos unificados ativos.")
        } else {
            runCatching { CopilotMasterStopController.pararCopilotCompletamente(context) }
        }
    }

    fun criarCartaoUnificadoAjustes(
        context: Context,
        onExportarBackup: () -> Unit,
        onRestaurarBackup: () -> Unit,
        onAbrirPrivacidade: () -> Unit
    ): LinearLayout {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 10), dp(context, 8), dp(context, 10), dp(context, 16))
        }

        val sp = context.getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE)
        val tudoAtivo = sp.getBoolean("modo_mestre_unificado_ativo", true)

        val cardMestre = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 14), dp(context, 12), dp(context, 14), dp(context, 12))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 12).toFloat()
                setColor(Color.parseColor("#0C1324"))
                setStroke(dp(context, 2), Color.parseColor("#00E5FF"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(context, 10)) }
        }

        val rowSwitch = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val colTextos = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        colTextos.addView(TextView(context).apply {
            text = "⚡ MODO COMPLETO UNIFICADO"
            textSize = 13.5f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.WHITE)
        })
        val txtSubStatus = TextView(context).apply {
            text = if (tudoAtivo) "● Tudo ativo: IA, Voz, Overlay, Auto-Resume, Skills, Esportes, Web e Ações." else "○ Sistema pausado. Toque para ligar todos os modos de uma só vez."
            textSize = 11f
            setTextColor(if (tudoAtivo) Color.parseColor("#00E676") else Color.parseColor("#94A3B8"))
            setPadding(0, dp(context, 4), dp(context, 8), 0)
        }
        colTextos.addView(txtSubStatus)

        val switchMestre = Switch(context).apply {
            isChecked = tudoAtivo
            setOnCheckedChangeListener { _, isChecked ->
                aplicarModoCompletoUnificado(context, isChecked)
                txtSubStatus.text = if (isChecked) "● Tudo ativo: IA, Voz, Overlay, Auto-Resume, Skills, Esportes, Web e Ações." else "○ Sistema pausado. Toque para ligar todos os modos de uma só vez."
                txtSubStatus.setTextColor(if (isChecked) Color.parseColor("#00E676") else Color.parseColor("#94A3B8"))
            }
        }

        rowSwitch.addView(colTextos)
        rowSwitch.addView(switchMestre)
        cardMestre.addView(rowSwitch)

        val overlayOk = Settings.canDrawOverlays(context)
        val accOk = CopilotAccessibilityService.instance != null
        if (!overlayOk || !accOk) {
            cardMestre.addView(TextView(context).apply {
                text = if (!overlayOk) "🔓 Liberar Sobreposição de Tela no Android" else "🔓 Ativar Acessibilidade para Controle Total"
                textSize = 11.5f
                gravity = Gravity.CENTER
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setTextColor(Color.parseColor("#04101C"))
                setPadding(dp(context, 10), dp(context, 9), dp(context, 10), dp(context, 9))
                background = GradientDrawable().apply {
                    cornerRadius = dp(context, 8).toFloat()
                    setColor(Color.parseColor("#00E5FF"))
                }
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, dp(context, 10), 0, 0) }

                setOnClickListener {
                    val intent = if (!overlayOk) {
                        Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                    } else {
                        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    }.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                    context.startActivity(intent)
                }
            })
        }

        root.addView(cardMestre)

        val rowConta = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        fun criarBotaoCompacto(rotulo: String, corTxt: Int, onClick: () -> Unit): TextView {
            return TextView(context).apply {
                text = rotulo
                textSize = 11f
                gravity = Gravity.CENTER
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setTextColor(corTxt)
                setPadding(dp(context, 6), dp(context, 9), dp(context, 6), dp(context, 9))
                background = GradientDrawable().apply {
                    cornerRadius = dp(context, 8).toFloat()
                    setColor(Color.parseColor("#0C1324"))
                    setStroke(dp(context, 2), Color.parseColor("#1E3254"))
                }
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(3, 0, 3, 0) }
                setOnClickListener { onClick() }
            }
        }

        rowConta.addView(criarBotaoCompacto("💾 Salvar Conta", Color.parseColor("#00E676"), onExportarBackup))
        rowConta.addView(criarBotaoCompacto("♻️ Restaurar", Color.parseColor("#38BDF8"), onRestaurarBackup))
        rowConta.addView(criarBotaoCompacto("📄 Privacidade", Color.parseColor("#CBD5E1"), onAbrirPrivacidade))
        root.addView(rowConta)

        return root
    }
}
