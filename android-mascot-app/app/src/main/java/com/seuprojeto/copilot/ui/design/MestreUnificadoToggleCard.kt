package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.StatFs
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
import com.seuprojeto.copilot.automation.engine.TerminalLinksAndProjectRunner
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import java.io.File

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

        CopilotSettings.permiteAcoesAutomaticas = ativarTudo
        runCatching { CopilotSettings.autoInteligencia = ativarTudo }

        if (ativarTudo) {
            if (Settings.canDrawOverlays(context)) {
                try { context.startService(Intent(context, MascotOverlayService::class.java)) } catch (_: Exception) {}
            }
            RealtimeNotificationCommandCenter.atualizarNotificacaoAgora(context)
            CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Modo Completo Ligado", "Todos os modos unificados ativos.")
        } else {
            CopilotMasterStopController.pararCopilotCompletamente(context)
        }
    }

    fun criarCartaoUnificadoAjustes(
        context: Context,
        onExportarBackup: () -> Unit,
        onRestaurarBackup: () -> Unit,
        onAbrirPrivacidade: () -> Unit,
        onExibirMensagem: (String) -> Unit = {}
    ): LinearLayout {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 10), dp(context, 8), dp(context, 10), dp(context, 16))
        }

        val sp = context.getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE)
        val tudoAtivo = sp.getBoolean("modo_mestre_unificado_ativo", true)
        val overlayOk = Settings.canDrawOverlays(context)
        val accOk = try { CopilotAccessibilityService.instance != null } catch (_: Exception) { false }

        val cardMestre = criarCardBase(context, true)
        val rowSwitch = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val colTextos = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) }
        colTextos.addView(TextView(context).apply {
            text = "MODO COMPLETO UNIFICADO"; textSize = 13.5f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.WHITE)
        })

        fun resumo(ativo: Boolean): String = if (ativo) {
            "Ativo: IA, Voz, Auto-Resume, Skills, Esportes, Web e Notificação Viva.\nSobreposição: ${if (overlayOk) "Liberada" else "Pendente"} · Acessibilidade: ${if (accOk) "Conectada" else "Opcional"}"
        } else "Sistema pausado. Ative o interruptor acima para ligar todos os modos."

        val txtSubStatus = TextView(context).apply {
            text = resumo(tudoAtivo); textSize = 11f; setTextColor(if (tudoAtivo) Color.parseColor("#00E676") else Color.parseColor("#94A3B8")); setPadding(0, dp(context, 4), dp(context, 8), 0)
        }
        colTextos.addView(txtSubStatus)

        fun aplicarTintSwitch(sw: Switch, ligado: Boolean) {
            if (ligado) {
                sw.thumbTintList = ColorStateList.valueOf(Color.parseColor("#00E5FF"))
                sw.trackTintList = ColorStateList.valueOf(Color.parseColor("#5900E5FF"))
            } else {
                sw.thumbTintList = ColorStateList.valueOf(Color.parseColor("#64748B"))
                sw.trackTintList = ColorStateList.valueOf(Color.parseColor("#1E293B"))
            }
        }

        val switchMestre = Switch(context).apply {
            isChecked = tudoAtivo
            aplicarTintSwitch(this, tudoAtivo)
            setOnCheckedChangeListener { _, isChecked ->
                aplicarModoCompletoUnificado(context, isChecked)
                aplicarTintSwitch(this, isChecked)
                txtSubStatus.text = resumo(isChecked)
                txtSubStatus.setTextColor(if (isChecked) Color.parseColor("#00E676") else Color.parseColor("#94A3B8"))
            }
        }
        rowSwitch.addView(colTextos); rowSwitch.addView(switchMestre); cardMestre.addView(rowSwitch)

        if (!overlayOk || !accOk) {
            cardMestre.addView(TextView(context).apply {
                text = if (!overlayOk) "Liberar Sobreposição de Tela no Android" else "Ativar Acessibilidade para Controle Total"
                textSize = 11.5f; gravity = Gravity.CENTER; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.parseColor("#04101C")); setPadding(dp(context, 10), dp(context, 9), dp(context, 10), dp(context, 9))
                background = GradientDrawable().apply { cornerRadius = dp(context, 8).toFloat(); setColor(Color.parseColor("#00E5FF")) }
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, dp(context, 10), 0, 0) }
                setOnClickListener {
                    val intent = if (!overlayOk) Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")) else Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); context.startActivity(intent)
                }
            })
        }
        root.addView(cardMestre)

        root.addView(DeviceFullMonitorAndShareBar.criarPainelMonitoramentoECompartilhamento(context) { relatorio -> onExibirMensagem(relatorio) })

        val cardInfra = criarCardBase(context, false)
        cardInfra.addView(TextView(context).apply { text = "Provedores, Workspace & Manutenção"; textSize = 12.5f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.WHITE); setPadding(0, 0, 0, dp(context, 8)) })

        val spModels = context.getSharedPreferences("copilot_free_models_2026", Context.MODE_PRIVATE)
        val modeloAtivo = spModels.getString("modelo_ativo_nome", "Pollinations Coder (Zero-Key)") ?: "Zero-Key"
        val chavesSalvasCount = spModels.all.count { it.key.startsWith("key_") && it.value?.toString()?.isNotBlank() == true }
        val wsDir = File(context.filesDir, "copilot_workspace").apply { mkdirs() }
        val qtdArquivos = wsDir.walkTopDown().count { it.isFile && !it.path.contains(".lixeira") }
        val stat = StatFs(context.filesDir.path)
        val livreGb = "%.1f".format((stat.availableBlocksLong * stat.blockSizeLong) / (1024.0 * 1024.0 * 1024.0))

        val linhasInfo = listOf(
            Triple("Motor IA Ativo", modeloAtivo, Color.parseColor("#00E676")),
            Triple("Chaves BYOK", if (chavesSalvasCount > 0) "$chavesSalvasCount provedor(es) conectado(s)" else "Modo Zero-Key (Sem chave)", Color.parseColor("#38BDF8")),
            Triple("Workspace Real", "$qtdArquivos arquivo(s) · $livreGb GB livres", Color.parseColor("#E2E8F0")),
            Triple("Auto-Resume", "Ativo (Sessões salvas automaticamente)", Color.parseColor("#00E5FF"))
        )
        linhasInfo.forEachIndexed { idx, (k, v, cor) ->
            cardInfra.addView(LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; minimumHeight = dp(context, 34); setPadding(dp(context, 8), dp(context, 5), dp(context, 8), dp(context, 5))
                background = GradientDrawable().apply { setColor(if (idx % 2 == 0) Color.parseColor("#0A101D") else Color.parseColor("#0E1628")); setStroke(1, Color.parseColor("#1E3254")) }
                addView(TextView(context).apply { text = k; textSize = 11f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.parseColor("#94A3B8")); layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.85f) })
                addView(TextView(context).apply { text = v; textSize = 11f; gravity = Gravity.END; typeface = Typeface.MONOSPACE; setTextColor(cor); layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.45f) })
            })
        }

        cardInfra.addView(TextView(context).apply {
            text = "Limpar Cache, Temporários e Liberar RAM"; textSize = 11f; gravity = Gravity.CENTER; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.parseColor("#FF9100")); setPadding(dp(context, 10), dp(context, 8), dp(context, 10), dp(context, 8))
            background = GradientDrawable().apply { cornerRadius = dp(context, 8).toFloat(); setColor(Color.parseColor("#161926")); setStroke(1, Color.parseColor("#3B2E1E")) }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, dp(context, 8), 0, 0) }
            setOnClickListener { onExibirMensagem(TerminalLinksAndProjectRunner.limparSistemaReal(context)) }
        })
        root.addView(cardInfra)

        val rowConta = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        fun compacto(rotulo: String, cor: Int, cb: () -> Unit) = TextView(context).apply {
            text = rotulo; textSize = 11f; gravity = Gravity.CENTER; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(cor); setPadding(dp(context, 6), dp(context, 9), dp(context, 6), dp(context, 9))
            background = GradientDrawable().apply { cornerRadius = dp(context, 8).toFloat(); setColor(Color.parseColor("#0C1324")); setStroke(dp(context, 2), Color.parseColor("#1E3254")) }
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(3, 0, 3, 0) }; setOnClickListener { cb() }
        }
        rowConta.addView(compacto("Salvar Conta", Color.parseColor("#00E676"), onExportarBackup))
        rowConta.addView(compacto("Restaurar", Color.parseColor("#38BDF8"), onRestaurarBackup))
        rowConta.addView(compacto("Privacidade", Color.parseColor("#CBD5E1"), onAbrirPrivacidade))
        root.addView(rowConta)
        return root
    }

    private fun criarCardBase(context: Context, destaqueCiano: Boolean): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL; setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10))
        background = GradientDrawable().apply { cornerRadius = dp(context, 12).toFloat(); setColor(Color.parseColor("#0C1324")); setStroke(dp(context, 2), if (destaqueCiano) Color.parseColor("#00E5FF") else Color.parseColor("#1E3254")) }
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, 0, dp(context, 8)) }
    }
}
