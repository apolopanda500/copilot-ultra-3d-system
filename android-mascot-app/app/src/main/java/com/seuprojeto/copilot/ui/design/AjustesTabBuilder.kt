package com.seuprojeto.copilot.ui.design

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.seuprojeto.copilot.AdaptiveBatteryGovernor
import com.seuprojeto.copilot.AccountManager
import com.seuprojeto.copilot.CopilotDesignSystem
import com.seuprojeto.copilot.CopilotSettings
import com.seuprojeto.copilot.CustomVoiceLibrary
import com.seuprojeto.copilot.MainActivity
import com.seuprojeto.copilot.MascotOverlayService
import com.seuprojeto.copilot.MascotSize
import com.seuprojeto.copilot.OnboardingWizardActivity
import com.seuprojeto.copilot.SessaoManager
import com.seuprojeto.copilot.VoiceDownloader
import com.seuprojeto.copilot.VoicePersona
import com.seuprojeto.copilot.VoiceSourceType
import kotlinx.coroutines.runBlocking

/**
 * Aba AJUSTES — configuração e permissões em um só lugar.
 */
class AjustesTabBuilder(
    private val context: Activity,
    private val onAjustesChanged: () -> Unit,
    private val onNotify: (String) -> Unit,
    private val onShowAlterarSenha: () -> Unit,
    private val onToggleUltraMode: () -> Unit,
    private val onTemaAlterado: () -> Unit = {}
) {
    private val collapsibles = mutableListOf<Pair<LinearLayout, TextView>>()

    fun build(): LinearLayout {
        val v = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                CopilotDesignSystem.dp(context, 12),
                CopilotDesignSystem.dp(context, 12),
                CopilotDesignSystem.dp(context, 12),
                CopilotDesignSystem.dp(context, 18),
            )
        }

        val master = MestreUnificadoToggleCard.criarCartaoUnificadoAjustes(
            context = context,
            onExportarBackup = {
                try {
                    val res = com.seuprojeto.copilot.automation.engine.FullAccountVaultBackupEngine.exportarBackupCompletoConta(context)
                    onNotify(res)
                } catch (e: Exception) { onNotify("Falha backup: ${e.message}") }
            },
            onRestaurarBackup = {
                try {
                    val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "*/*"
                    }
                    context.startActivity(intent)
                    onNotify("Selecione o arquivo de backup para restaurar.")
                } catch (e: Exception) { onNotify("Falha restaurar: ${e.message}") }
            },
            onAbrirPrivacidade = {
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/apolopanda500/copilot-ultra-3d-system"))
                    context.startActivity(intent)
                } catch (_: Exception) { onNotify("Não foi possível abrir a política.") }
            },
            onExibirMensagem = { msg -> onNotify(msg) },
            onTemaAlterado = { onTemaAlterado() }
        )
        v.addView(master)
        v.addView(buildMascoteCard())
        v.addView(buildPermissoesCard())

        return v
    }

    /**
     * Controle explícito do que o Copilot pode tocar. Ambos desligados por padrão:
     * o mascote apenas observa e o dedo do humano sempre chega ao app de baixo.
     */
    private fun buildInteracaoCard(): LinearLayout {
        val body = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(CopilotDesignSystem.dp(context, 14), CopilotDesignSystem.dp(context, 10),
                CopilotDesignSystem.dp(context, 14), CopilotDesignSystem.dp(context, 14))
        }
        val acoes = CopilotSettings.permiteAcoesAutomaticas
        val toques = CopilotSettings.mascoteInterceptaToques
        body.addView(TextView(context).apply {
            text = "Segurança: por padrão o Copilot só observa. Cliques/toques automáticos e captura de toques pelo mascote exigem ativação explícita."
            textSize = 12f; setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED); setPadding(0, 2, 0, 8)
        })
        body.addView(CopilotDesignSystem.createButton(
            context,
            if (acoes) "Ações automáticas na tela: LIGADAS" else "Ações automáticas na tela: DESLIGADAS",
            if (acoes) CopilotDesignSystem.Tone.SUCCESS else CopilotDesignSystem.Tone.NEUTRAL,
            true, true
        ) {
            CopilotSettings.permiteAcoesAutomaticas = !CopilotSettings.permiteAcoesAutomaticas
            onAjustesChanged()
        })
        body.addView(CopilotDesignSystem.createButton(
            context,
            if (toques) "Mascote intercepta toques: LIGADO" else "Mascote intercepta toques: DESLIGADO",
            if (toques) CopilotDesignSystem.Tone.SUCCESS else CopilotDesignSystem.Tone.NEUTRAL,
            true, true
        ) {
            CopilotSettings.mascoteInterceptaToques = !CopilotSettings.mascoteInterceptaToques
            try { MascotOverlayService.instance?.aplicarPoliticaToques() } catch (_: Exception) {}
            onAjustesChanged()
        })
        return collapsible("SEGURANÇA E TOQUES", true, body)
    }

    private fun buildEnergiaCard(): LinearLayout {
        val body = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(CopilotDesignSystem.dp(context, 14), CopilotDesignSystem.dp(context, 10),
                CopilotDesignSystem.dp(context, 14), CopilotDesignSystem.dp(context, 14))
        }
        val status = TextView(context).apply { textSize = 12f; setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED) }
        lateinit var btn: Button
        btn = CopilotDesignSystem.createButton(context, "", CopilotDesignSystem.Tone.PRIMARY, true, true) {
            com.seuprojeto.copilot.automation.engine.NotificationAndBatteryOptimizer.alternarModoEconomiaBateria(context)
            val ativoAgora = com.seuprojeto.copilot.automation.engine.NotificationAndBatteryOptimizer.modoEconomiaAtivo
            btn.text = if (ativoAgora) "⚡ Desempenho Máximo" else "🔋 Economia Inteligente"
            status.text = if (ativoAgora) "Economia Inteligente ativa: 30 FPS adaptativo, IA e voz 100% ativas." else "Desempenho Máximo ativo: animação mais fluida."
            onAjustesChanged()
        }
        val ativo = com.seuprojeto.copilot.automation.engine.NotificationAndBatteryOptimizer.modoEconomiaAtivo
        btn.text = if (ativo) "⚡ Desempenho Máximo" else "🔋 Economia Inteligente"
        status.text = if (ativo) "Economia Inteligente ativa: 30 FPS adaptativo, IA e voz 100% ativas." else "Desempenho Máximo ativo: animação mais fluida."
        body.addView(status)
        body.addView(btn)
        return collapsible("ENERGIA & DESEMPENHO", true, body)
    }

    private fun collapsible(title: String, initiallyOpen: Boolean, body: LinearLayout): LinearLayout {
        val wrap = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(CopilotDesignSystem.dp(context, 14), CopilotDesignSystem.dp(context, 12),
                CopilotDesignSystem.dp(context, 14), CopilotDesignSystem.dp(context, 12))
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.parseColor("#0F1626"))
                cornerRadius = CopilotDesignSystem.dp(context, 12).toFloat()
                setStroke(CopilotDesignSystem.dp(context, 1), Color.parseColor("#1E2D4A"))
            }
        }
        val titleTv = TextView(context).apply {
            text = title
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#E2E8F0"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val arrow = TextView(context).apply {
            text = if (initiallyOpen) "▾" else "▸"
            textSize = 16f
            setTextColor(CopilotDesignSystem.COLOR_PRIMARY)
        }
        header.addView(titleTv)
        header.addView(arrow)
        body.visibility = if (initiallyOpen) android.view.View.VISIBLE else android.view.View.GONE
        header.setOnClickListener {
            val open = body.visibility != android.view.View.VISIBLE
            body.visibility = if (open) android.view.View.VISIBLE else android.view.View.GONE
            arrow.text = if (open) "▾" else "▸"
        }
        wrap.addView(header)
        wrap.addView(body)
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        lp.setMargins(0, CopilotDesignSystem.dp(context, 8), 0, 0)
        wrap.layoutParams = lp
        collapsibles.add(Pair(body, arrow))
        return wrap
    }

    private fun statusRow(label: String, ok: Boolean, actionLabel: String, onAction: () -> Unit): LinearLayout {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(0, CopilotDesignSystem.dp(context, 6), 0, CopilotDesignSystem.dp(context, 6))
        }
        val status = TextView(context).apply {
            text = (if (ok) "● " else "○ ") + label
            textSize = 12f
            setTextColor(if (ok) Color.parseColor("#22C55E") else Color.parseColor("#F59E0B"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        row.addView(status)
        val btn = CopilotDesignSystem.createButton(
            context, if (ok) "OK" else actionLabel,
            if (ok) CopilotDesignSystem.Tone.SUCCESS else CopilotDesignSystem.Tone.WARNING,
            enabled = !ok, compact = true
        ) { onAction() }
        btn.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        row.addView(btn)
        return row
    }

    private fun buildPermissoesCard(): LinearLayout {
        val body = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(CopilotDesignSystem.dp(context, 14), CopilotDesignSystem.dp(context, 10),
                CopilotDesignSystem.dp(context, 14), CopilotDesignSystem.dp(context, 14))
        }
        body.addView(TextView(context).apply {
            text = "Todas as permissões em um só lugar."
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(0, 0, 0, 8)
        })

        // Assistente guiado: cada permissão exige confirmação explícita do usuário.
        val statusWizard = com.seuprojeto.copilot.automation.engine.UserConfirmedPermissionsWizard.listarStatusPermissoes(context)
        body.addView(CopilotDesignSystem.createButton(
            context,
            "Revisar e Confirmar Permissões (${statusWizard.count { it.concedida }}/${statusWizard.size})",
            CopilotDesignSystem.Tone.PRIMARY, true, true
        ) {
            com.seuprojeto.copilot.automation.engine.UserConfirmedPermissionsWizard
                .iniciarAssistenteConfirmacaoUsuario(context) { onAjustesChanged() }
        })

        val overlayOk = Settings.canDrawOverlays(context)
        body.addView(statusRow("Sobrepor a outros apps (overlay)", overlayOk, if (overlayOk) "Mostrar na tela" else "Permitir") {
            if (overlayOk) {
                try {
                    val svc = Intent(context, MascotOverlayService::class.java)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(svc) else context.startService(svc)
                    onNotify("Mascote flutuante ativado na tela.")
                } catch (_: Exception) { onNotify("Não foi possível iniciar o mascote flutuante.") }
            } else {
                context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
            }
        })

        val notifOk = if (Build.VERSION.SDK_INT >= 33)
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        else true
        body.addView(statusRow("Notificações", notifOk, "Permitir") {
            if (Build.VERSION.SDK_INT >= 33) {
                context.requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            } else onNotify("Notificações já liberadas nesta versão do Android.")
        })

        val micOk = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        body.addView(statusRow("Microfone (voz)", micOk, "Permitir") {
            context.requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 102)
        })

        val accOk = isAccessibilityEnabled()
        body.addView(statusRow("Acessibilidade (controle de tela)", accOk, "Abrir") {
            try { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } catch (_: Exception) {}
        })

        val battOk = AdaptiveBatteryGovernor.isIgnoringBatteryOptimizations(context)
        body.addView(statusRow("Segundo plano sem bateria limitada", battOk, "Permitir") {
            if (!AdaptiveBatteryGovernor.isIgnoringBatteryOptimizations(context))
                AdaptiveBatteryGovernor.requestIgnoreBatteryOptimizations(context)
        })

        body.addView(CopilotDesignSystem.createButton(
            context, "Atualizar status das permissões", CopilotDesignSystem.Tone.NEUTRAL, true, true
        ) { onAjustesChanged() })

        return collapsible("PERMISSÕES", true, body)
    }

    private fun isAccessibilityEnabled(): Boolean {
        return try {
            val enabled = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: ""
            enabled.contains(context.packageName)
        } catch (_: Exception) { false }
    }

    private fun buildMascoteCard(): LinearLayout {
        val body = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(CopilotDesignSystem.dp(context, 14), CopilotDesignSystem.dp(context, 10),
                CopilotDesignSystem.dp(context, 14), CopilotDesignSystem.dp(context, 14))
        }

        val tema = AppGlobalThemeEngine.obterTemaAtual(context)
        val escalaMin = CopilotSettings.ESCALA_MASCOTE_MIN
        val escalaMax = CopilotSettings.ESCALA_MASCOTE_MAX
        val passos = 100
        fun pctParaEscala(p: Int): Float = escalaMin + (p.toFloat() / passos) * (escalaMax - escalaMin)
        fun escalaParaPct(e: Float): Int =
            (((e - escalaMin) / (escalaMax - escalaMin)) * passos).toInt().coerceIn(0, passos)

        // Cabeçalho profissional: título + pill com o valor ao vivo.
        val rowHeader = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, CopilotDesignSystem.dp(context, 6))
        }
        val txtTamanho = TextView(context).apply {
            text = "TAMANHO DO MASCOTE"
            textSize = 11f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(tema.accent())
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val pillValor = TextView(context).apply {
            text = "${(CopilotSettings.fatorTamanhoMascote * 100).toInt()}%"
            textSize = 11f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(if (tema.isLight) Color.WHITE else Color.parseColor("#04101C"))
            setPadding(CopilotDesignSystem.dp(context, 10), CopilotDesignSystem.dp(context, 4),
                CopilotDesignSystem.dp(context, 10), CopilotDesignSystem.dp(context, 4))
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = CopilotDesignSystem.dp(context, 20).toFloat()
                setColor(tema.accent())
            }
        }
        rowHeader.addView(txtTamanho)
        rowHeader.addView(pillValor)
        body.addView(rowHeader)

        // Barra horizontal contínua (0..100) mapeada para a escala real do mascote.
        val seekTamanho = android.widget.SeekBar(context).apply {
            max = passos
            progress = escalaParaPct(CopilotSettings.fatorTamanhoMascote)
            setPadding(0, CopilotDesignSystem.dp(context, 8), 0, CopilotDesignSystem.dp(context, 4))
            progressTintList = android.content.res.ColorStateList.valueOf(tema.accent())
            thumbTintList = android.content.res.ColorStateList.valueOf(tema.accent())
            backgroundTintList = android.content.res.ColorStateList.valueOf(
                if (tema.isLight) Color.parseColor("#CBD5E1") else Color.parseColor("#334155")
            )
        }
        val rowMinMax = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }
        rowMinMax.addView(TextView(context).apply {
            text = "${(escalaMin * 100).toInt()}% · Mín"
            textSize = 9.5f
            setTextColor(tema.textSecondary())
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })
        rowMinMax.addView(TextView(context).apply {
            text = "Arraste para ajustar"
            textSize = 9.5f
            gravity = android.view.Gravity.CENTER
            setTextColor(tema.textSecondary())
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.2f)
        })
        rowMinMax.addView(TextView(context).apply {
            text = "${(escalaMax * 100).toInt()}% · Máx"
            textSize = 9.5f
            gravity = android.view.Gravity.END
            setTextColor(tema.textSecondary())
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })
        seekTamanho.setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
                val escala = pctParaEscala(progress.coerceIn(0, passos))
                pillValor.text = "${(escala * 100).toInt()}%"
                if (fromUser) {
                    CopilotSettings.mascotScale = escala
                    MascotOverlayService.instance?.aplicarConfiguracoes()
                    MascotOverlayService.instance?.reanimarCorpo()
                }
            }
            override fun onStartTrackingTouch(seekBar: android.widget.SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: android.widget.SeekBar?) {
                val escala = pctParaEscala((seekBar?.progress ?: 0).coerceIn(0, passos))
                CopilotSettings.mascotScale = escala
                onNotify("Tamanho do mascote: ${(escala * 100).toInt()}%")
                onAjustesChanged()
            }
        })
        body.addView(seekTamanho)
        body.addView(rowMinMax)

        body.addView(CopilotDesignSystem.createButton(
            context, "Aplicar tamanho / reanimar", CopilotDesignSystem.Tone.PRIMARY, true, true
        ) {
            MascotOverlayService.instance?.aplicarConfiguracoes()
            MascotOverlayService.instance?.reanimarCorpo()
            onNotify("Configuração do mascote aplicada.")
        })

        // Resumo técnico de ciclo de vida removido para manter Ajustes limpo.

        return collapsible("MASCOTE", true, body)
    }

    private fun buildVozCard(): LinearLayout {
        val body = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(CopilotDesignSystem.dp(context, 14), CopilotDesignSystem.dp(context, 10),
                CopilotDesignSystem.dp(context, 14), CopilotDesignSystem.dp(context, 14))
        }
        val vozesDisponiveis = CustomVoiceLibrary.allProfiles(context)
        val vozSelecionadaId = CustomVoiceLibrary.selectedId(context)
        val vozSelecionadaNome = vozesDisponiveis.firstOrNull { it.id == vozSelecionadaId }?.name ?: CopilotSettings.voicePersona.rotulo
        body.addView(TextView(context).apply {
            text = "Voz ativa: $vozSelecionadaNome"
            textSize = 12f
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            setTypeface(Typeface.DEFAULT_BOLD)
            setPadding(0, 2, 0, 8)
        })
        body.addView(CopilotDesignSystem.createButton(context, "Escolher voz", CopilotDesignSystem.Tone.NEUTRAL, true, true) {
            val perfis = CustomVoiceLibrary.allProfiles(context)
            val nomes = perfis.map { p -> if (p.sourceType == VoiceSourceType.BUILTIN) p.name else "${p.name} · personalizada" }.toTypedArray()
            val atual = CustomVoiceLibrary.selectedId(context)
            val marcado = perfis.indexOfFirst { it.id == atual }
            android.app.AlertDialog.Builder(context)
                .setTitle("Escolher voz")
                .setSingleChoiceItems(nomes, marcado) { dlg, which ->
                    val perfil = perfis[which]
                    CustomVoiceLibrary.select(context, perfil)
                    if (perfil.sourceType == VoiceSourceType.BUILTIN) {
                        VoicePersona.porId(perfil.source).let { CopilotSettings.voicePersona = it }
                    }
                    MascotOverlayService.instance?.aplicarConfiguracoes()
                    MascotOverlayService.instance?.falar("${perfil.name} ativo.")
                    dlg.dismiss()
                    onAjustesChanged()
                }
                .setNegativeButton("Cancelar", null).show()
        })
        body.addView(CopilotDesignSystem.createButton(context, "Adicionar voz personalizada", CopilotDesignSystem.Tone.NEUTRAL, true, true) {
            val box = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setPadding(CopilotDesignSystem.dp(context,20), CopilotDesignSystem.dp(context,8), CopilotDesignSystem.dp(context,20), 0) }
            val nomeInput = EditText(context).apply { hint = "Nome da voz" }
            val urlInput = EditText(context).apply { hint = "Link do áudio (.mp3 / .wav)" }
            box.addView(nomeInput); box.addView(urlInput)
            android.app.AlertDialog.Builder(context).setTitle("Nova voz personalizada").setView(box)
                .setPositiveButton("Adicionar") { _, _ ->
                    val nome = nomeInput.text.toString().trim()
                    val url = urlInput.text.toString().trim()
                    if (nome.isBlank()) { onNotify("Dê um nome para a voz."); return@setPositiveButton }
                    val id = "custom_" + nome.lowercase().replace(Regex("[^a-z0-9]+"), "_") + "_" + (System.currentTimeMillis() % 100000)
                    Thread {
                        val st = VoiceDownloader.iniciarDownload(context, id, url, nome)
                        context.runOnUiThread {
                            onNotify(when (st) {
                                com.seuprojeto.copilot.StatusDownload.CONCLUIDO -> "Voz $nome adicionada."
                                com.seuprojeto.copilot.StatusDownload.BAIXANDO -> "Baixando voz $nome."
                                com.seuprojeto.copilot.StatusDownload.JA_EXISTE -> "Essa voz já estava na lista."
                                else -> "Não deu para adicionar a voz agora."
                            })
                            onAjustesChanged()
                        }
                    }.start()
                }.setNegativeButton("Cancelar", null).show()
        })
        return collapsible("VOZ & PERSONALIDADE", false, body)
    }

    private fun buildContaCard(): LinearLayout {
        val body = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(CopilotDesignSystem.dp(context, 14), CopilotDesignSystem.dp(context, 10),
                CopilotDesignSystem.dp(context, 14), CopilotDesignSystem.dp(context, 14))
        }
        body.addView(TextView(context).apply {
            text = "Sessão ${if (AccountManager.sessaoAtiva(context)) "ativa" else "encerrada"} neste aparelho"
            textSize = 12f; setTextColor(CopilotDesignSystem.COLOR_TEXT); setPadding(0,2,0,8)
        })
        val sessaoSalva = SessaoManager.sessaoLembradaValida(context)
        body.addView(CopilotDesignSystem.createButton(context, "Salvar login", CopilotDesignSystem.Tone.PRIMARY, true, true) {
            SessaoManager.lembrar(context); SessaoManager.sincronizarNuvem(context); onNotify("Login salvo."); onAjustesChanged()
        })
        body.addView(CopilotDesignSystem.createButton(context, "Alterar senha", CopilotDesignSystem.Tone.NEUTRAL, true, true) { onShowAlterarSenha() })
        body.addView(CopilotDesignSystem.createButton(context,
            if (AccountManager.exigirSenha(context)) "Pedir senha: SIM" else "Pedir senha: NÃO",
            if (AccountManager.exigirSenha(context)) CopilotDesignSystem.Tone.SUCCESS else CopilotDesignSystem.Tone.WARNING, true, true) {
            AccountManager.setExigirSenha(context, !AccountManager.exigirSenha(context)); onAjustesChanged()
        })
        body.addView(CopilotDesignSystem.createButton(context, if (sessaoSalva) "Esquecer login" else "Login não lembrado", CopilotDesignSystem.Tone.NEUTRAL, sessaoSalva, true) {
            SessaoManager.esquecer(context); onNotify("Login esquecido."); onAjustesChanged()
        })
        body.addView(CopilotDesignSystem.createButton(context, "Refazer tutorial", CopilotDesignSystem.Tone.NEUTRAL, true, true) {
            context.getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE).edit().putBoolean("onboarding_completed", false).apply()
            context.startActivity(Intent(context, OnboardingWizardActivity::class.java))
        })
        return collapsible("CONTA & ACESSO", false, body)
    }

    private fun buildBateriaCard(): LinearLayout {
        val body = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(CopilotDesignSystem.dp(context, 14), CopilotDesignSystem.dp(context, 10),
                CopilotDesignSystem.dp(context, 14), CopilotDesignSystem.dp(context, 14))
        }
        val lvl = AdaptiveBatteryGovernor.getBatteryLevel(context)
        val ecoOn = AdaptiveBatteryGovernor.isEcoModeEnabled(context)
        body.addView(TextView(context).apply {
            text = "Bateria: ${if (lvl >= 0) "$lvl%" else "—"} • Economia: ${if (ecoOn) "ligada" else "desligada"}"
            textSize = 12f; setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED); setPadding(0,2,0,8)
        })
        body.addView(CopilotDesignSystem.createButton(context, if (ecoOn) "Desativar economia" else "Ativar economia", CopilotDesignSystem.Tone.NEUTRAL, true, true) {
            AdaptiveBatteryGovernor.toggleEcoBatteryMode(context); onAjustesChanged()
        })
        return collapsible("BATERIA", false, body)
    }

    private fun buildConfigCard(): LinearLayout {
        val body = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(CopilotDesignSystem.dp(context, 14), CopilotDesignSystem.dp(context, 10),
                CopilotDesignSystem.dp(context, 14), CopilotDesignSystem.dp(context, 14))
        }
        // Monitor técnico já exibido no cartão unificado mestre (evita triplicidade).
        body.addView(TextView(context).apply {
            text = "Comandos rapidos de configuracao"
            textSize = 12f; setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED); setPadding(0,2,0,8)
        })
        body.addView(CopilotDesignSystem.createButton(context, "Abrir configurações do app", CopilotDesignSystem.Tone.NEUTRAL, true, true) {
            try { context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))) } catch (_: Exception) {}
        })
        body.addView(CopilotDesignSystem.createButton(context, "Abrir notificações do app", CopilotDesignSystem.Tone.NEUTRAL, true, true) {
            try {
                val i = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                context.startActivity(i)
            } catch (_: Exception) {}
        })
        body.addView(CopilotDesignSystem.createButton(context, "Salvar progresso na nuvem", CopilotDesignSystem.Tone.SUCCESS, true, true) {
            Thread {
                val ok = runBlocking {
                    com.seuprojeto.copilot.automation.engine.V7HyperModules.sincronizarBackupZeroKnowledge(
                        context, com.seuprojeto.copilot.automation.engine.UnifiedEcosystemRouter.URL_HUB_PRODUCAO, null, null
                    )
                }
                context.runOnUiThread { onNotify(if (ok) "Progresso salvo na nuvem." else "Não deu para salvar agora.") }
            }.start()
        })
        return collapsible("CONFIGURAÇÕES", false, body)
    }
}
