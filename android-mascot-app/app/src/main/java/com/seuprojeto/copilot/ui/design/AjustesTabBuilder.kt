package com.seuprojeto.copilot.ui.design

import android.os.Build
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import com.seuprojeto.copilot.AdaptiveBatteryGovernor
import com.seuprojeto.copilot.AccountManager
import com.seuprojeto.copilot.CopilotDesignSystem
import com.seuprojeto.copilot.CopilotSettings
import com.seuprojeto.copilot.CustomVoiceLibrary
import com.seuprojeto.copilot.LoginActivity
import com.seuprojeto.copilot.MascotOverlayService
import com.seuprojeto.copilot.MascotSize
import com.seuprojeto.copilot.OnboardingWizardActivity
import com.seuprojeto.copilot.SessaoManager
import com.seuprojeto.copilot.VoiceDownloader
import com.seuprojeto.copilot.VoicePersona
import com.seuprojeto.copilot.VoiceSourceType
import kotlinx.coroutines.runBlocking

/**
 * Construtor da aba ⚙️ AJUSTES — configuração do app, separada da Arena (diversão).
 * Conteúdo: Conta & Segurança · Primeiro Acesso · Voz & Personalidade · Mascote · Bateria · Modo Ultra.
 */
class AjustesTabBuilder(
    private val context: android.app.Activity,
    private val onAjustesChanged: () -> Unit,
    private val onNotify: (String) -> Unit,
    private val onShowAlterarSenha: () -> Unit,
    private val onToggleUltraMode: () -> Unit
) {

    fun build(): LinearLayout {
        val v = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                CopilotDesignSystem.dp(context, 16),
                CopilotDesignSystem.dp(context, 18),
                CopilotDesignSystem.dp(context, 16),
                CopilotDesignSystem.dp(context, 18),
            )
        }

        fun botao(
            label: String,
            tone: CopilotDesignSystem.Tone,
            enabled: Boolean = true,
            onClick: () -> Unit
        ): Button = CopilotDesignSystem.createButton(context, label, tone, enabled, true, onClick)

        fun par(card: LinearLayout, esquerda: android.view.View, direita: android.view.View) {
            val row = LinearLayout(context).apply {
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
            card.addView(TextView(context).apply {
                text = texto
                textSize = 11f
                setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
                setLineSpacing(0f, 1.12f)
                includeFontPadding = false
                setPadding(0, 2, 0, 8)
            })
        }

        // ---------------- CONTA ----------------
        val contaCard = CopilotDesignSystem.createCard(context)
        contaCard.addView(CopilotDesignSystem.createSectionTitle(context, "CONTA & SEGURANÇA"))
        contaCard.addView(TextView(context).apply {
            text = "Sessão ${if (AccountManager.sessaoAtiva(context)) "ativa" else "encerrada"} neste aparelho"
            textSize = 12f
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            setPadding(0, 2, 0, 8)
        })
        val sessaoSalva = SessaoManager.sessaoLembradaValida(context)
        par(
            contaCard,
            botao("Salvar login", CopilotDesignSystem.Tone.PRIMARY) {
                SessaoManager.lembrar(context)
                SessaoManager.sincronizarNuvem(context)
                onNotify("Login salvo com segurança.")
                onAjustesChanged()
            },
            botao("Alterar senha", CopilotDesignSystem.Tone.NEUTRAL) {
                onShowAlterarSenha()
            }
        )
        par(
            contaCard,
            botao(
                if (AccountManager.exigirSenha(context)) "Pedir senha: SIM" else "Pedir senha: NÃO",
                if (AccountManager.exigirSenha(context)) CopilotDesignSystem.Tone.SUCCESS else CopilotDesignSystem.Tone.WARNING
            ) {
                AccountManager.setExigirSenha(context, !AccountManager.exigirSenha(context))
                onAjustesChanged()
            },
            botao(
                if (sessaoSalva) "Esquecer login" else "Login lembrado",
                CopilotDesignSystem.Tone.NEUTRAL,
                enabled = sessaoSalva
            ) {
                SessaoManager.esquecer(context)
                onNotify("Login esquecido. A senha será pedida na próxima abertura.")
                onAjustesChanged()
            }
        )
        par(
            contaCard,
            botao("Sair da conta", CopilotDesignSystem.Tone.WARNING) {
                AccountManager.sair(context)
                SessaoManager.esquecer(context)
                context.startActivity(Intent(context, LoginActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                })
                (context as? android.app.Activity)?.finish()
            },
            botao("Excluir conta", CopilotDesignSystem.Tone.DANGER) {
                android.app.AlertDialog.Builder(context)
                    .setTitle("Excluir conta?")
                    .setMessage("Isso apaga sua conta deste aparelho. Seu progresso na nuvem continua salvo.")
                    .setPositiveButton("EXCLUIR") { _, _ ->
                        AccountManager.excluirConta(context)
                        SessaoManager.esquecer(context)
                        context.startActivity(Intent(context, LoginActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        })
                        (context as? android.app.Activity)?.finish()
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        )
        v.addView(contaCard)

        // ---------------- PRIMEIRO ACESSO ----------------
        val tutCard = CopilotDesignSystem.createCard(context)
        tutCard.addView(CopilotDesignSystem.createSectionTitle(context, "PRIMEIRO ACESSO"))
        subtitulo(tutCard, "Revise o passo a passo inicial.")
        tutCard.addView(botao("Refazer o tutorial", CopilotDesignSystem.Tone.NEUTRAL) {
            context.getSharedPreferences("copilot_prefs", android.content.Context.MODE_PRIVATE)
                .edit().putBoolean("onboarding_completed", false).apply()
            context.startActivity(Intent(context, OnboardingWizardActivity::class.java))
        })
        v.addView(tutCard)

        // ---------------- VOZ & PERSONALIDADE (embutidas + personalizadas) ----------------
        val voiceCard = CopilotDesignSystem.createCard(context)
        voiceCard.addView(CopilotDesignSystem.createSectionTitle(context, "VOZ & PERSONALIDADE"))
        val vozesDisponiveis = CustomVoiceLibrary.allProfiles(context)
        val vozSelecionadaId = CustomVoiceLibrary.selectedId(context)
        val vozSelecionadaNome = vozesDisponiveis.firstOrNull { it.id == vozSelecionadaId }?.name
            ?: CopilotSettings.voicePersona.rotulo
        voiceCard.addView(TextView(context).apply {
            text = "Voz ativa: $vozSelecionadaNome"
            textSize = 12f
            setTextColor(CopilotDesignSystem.COLOR_TEXT)
            setTypeface(Typeface.DEFAULT_BOLD)
            setPadding(0, 2, 0, 4)
        })
        voiceCard.addView(TextView(context).apply {
            text = "${vozesDisponiveis.size} vozes disponíveis — embutidas e personalizadas"
            textSize = 11f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(0, 0, 0, 8)
        })
        voiceCard.addView(botao("Escolher voz", CopilotDesignSystem.Tone.NEUTRAL) {
            val perfis = CustomVoiceLibrary.allProfiles(context)
            val nomes = perfis.map { p ->
                if (p.sourceType == VoiceSourceType.BUILTIN) p.name else "${p.name} · personalizada"
            }.toTypedArray()
            val atual = CustomVoiceLibrary.selectedId(context)
            val marcado = perfis.indexOfFirst { it.id == atual }
            android.app.AlertDialog.Builder(context)
                .setTitle("Escolher voz")
                .setSingleChoiceItems(nomes, marcado) { dlg, which ->
                    val perfil = perfis[which]
                    CustomVoiceLibrary.select(context, perfil)
                    if (perfil.sourceType == VoiceSourceType.BUILTIN) {
                        VoicePersona.porId(perfil.source)?.let { CopilotSettings.voicePersona = it }
                    }
                    MascotOverlayService.instance?.aplicarConfiguracoes()
                    MascotOverlayService.instance?.falar("${perfil.name} ativo.")
                    dlg.dismiss()
                    onAjustesChanged()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        })
        voiceCard.addView(botao("➕ Adicionar voz personalizada", CopilotDesignSystem.Tone.NEUTRAL) {
            val box = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(CopilotDesignSystem.dp(context, 20), CopilotDesignSystem.dp(context, 8),
                    CopilotDesignSystem.dp(context, 20), 0)
            }
            val nomeInput = EditText(context).apply { hint = "Nome da voz (ex: Narradora)" }
            val urlInput = EditText(context).apply { hint = "Link do áudio (.mp3 / .wav)" }
            box.addView(nomeInput)
            box.addView(urlInput)
            android.app.AlertDialog.Builder(context)
                .setTitle("Nova voz personalizada")
                .setMessage("Cole o link de um áudio de voz. Ele vira uma opção na sua lista.")
                .setView(box)
                .setPositiveButton("Adicionar") { _, _ ->
                    val nome = nomeInput.text.toString().trim()
                    val url = urlInput.text.toString().trim()
                    if (nome.isBlank()) {
                        onNotify("Dê um nome para a voz.")
                    } else {
                        val id = "custom_" + nome.lowercase().replace(Regex("[^a-z0-9]+"), "_") +
                            "_" + (System.currentTimeMillis() % 100000)
                        Thread {
                            val st = VoiceDownloader.iniciarDownload(context, id, url, nome)
                            context.runOnUiThread {
                                onNotify(
                                    when (st) {
                                        com.seuprojeto.copilot.StatusDownload.CONCLUIDO -> "Voz $nome adicionada."
                                        com.seuprojeto.copilot.StatusDownload.BAIXANDO -> "Baixando a voz $nome em segundo plano."
                                        com.seuprojeto.copilot.StatusDownload.JA_EXISTE -> "Essa voz já estava na lista."
                                        else -> "Não deu para adicionar a voz agora."
                                    }
                                )
                                onAjustesChanged()
                            }
                        }.start()
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        })
        voiceCard.addView(botao("💾 SALVAR PROGRESSO NA NUVEM", CopilotDesignSystem.Tone.SUCCESS) {
            Thread {
                val ok = runBlocking {
                    com.seuprojeto.copilot.automation.engine.V7HyperModules.sincronizarBackupZeroKnowledge(
                        context,
                        com.seuprojeto.copilot.automation.engine.UnifiedEcosystemRouter.URL_HUB_PRODUCAO,
                        null,
                        null
                    )
                }
                context.runOnUiThread { onNotify(if (ok) "Progresso salvo na nuvem." else "Não deu para salvar agora.") }
            }.start()
        })
        voiceCard.addView(botao("📥 RESTAURAR PROGRESSO DA NUVEM", CopilotDesignSystem.Tone.NEUTRAL) {
            val input = EditText(context).apply { hint = "Seu ID antigo" }
            android.app.AlertDialog.Builder(context)
                .setTitle("Restaurar backup")
                .setView(input)
                .setPositiveButton("Restaurar") { _, _ ->
                    val id = input.text.toString().trim()
                    if (id.isNotEmpty()) {
                        Thread {
                            val result = runBlocking {
                                com.seuprojeto.copilot.automation.engine.V7HyperModules.restaurarBackupZeroKnowledge(
                                    context,
                                    com.seuprojeto.copilot.automation.engine.UnifiedEcosystemRouter.URL_HUB_PRODUCAO,
                                    id
                                )
                            }
                            context.runOnUiThread {
                                if (result.isSuccess) {
                                    onNotify("Progresso de volta!")
                                } else {
                                    onNotify("Não encontramos esse progresso.")
                                }
                            }
                        }.start()
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        })
        v.addView(voiceCard)

        // ---------------- MASCOTE ----------------
        val mascoteCard = CopilotDesignSystem.createCard(context)
        mascoteCard.addView(CopilotDesignSystem.createSectionTitle(context, "MASCOTE"))
        mascoteCard.addView(TextView(context).apply {
            text = "Sempre com você"
            textSize = 12f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(0, 2, 0, 8)
        })
        val sizeRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = MascotSize.values().size.toFloat()
        }
        MascotSize.values().forEach { tamanho ->
            sizeRow.addView(CopilotDesignSystem.createChoiceChip(
                context,
                tamanho.rotulo,
                CopilotSettings.mascotSize == tamanho,
                CopilotDesignSystem.COLOR_PRIMARY
            ) {
                CopilotSettings.mascotSize = tamanho
                MascotOverlayService.instance?.aplicarConfiguracoes()
                onAjustesChanged()
            }, LinearLayout.LayoutParams(0, CopilotDesignSystem.dp(context, 44), 1f)
                .apply { setMargins(3, 0, 3, 0) })
        }
        mascoteCard.addView(sizeRow)

        // Ciclo de vida: começo, meio, fim e renascimento — visível em linguagem humana.
        val cicloVida = runCatching {
            com.seuprojeto.copilot.domain.rpg.MascotLifeCycle.atualizar(context)
        }.getOrNull()
        if (cicloVida != null) {
            mascoteCard.addView(TextView(context).apply {
                text = cicloVida.resumo()
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(CopilotDesignSystem.COLOR_PRIMARY)
                setPadding(0, 12, 0, 0)
            })
            mascoteCard.addView(TextView(context).apply {
                text = "Renasce em ${cicloVida.diasParaRenascar} dias — a memória fica com você."
                textSize = 10.5f
                setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
                setPadding(0, 2, 0, 0)
            })
        }
        v.addView(mascoteCard)

        // ---------------- BATERIA & 24/7 ----------------
        val batteryCard = CopilotDesignSystem.createCard(context)
        batteryCard.addView(CopilotDesignSystem.createSectionTitle(context, "BATERIA"))
        val optOk = AdaptiveBatteryGovernor.isIgnoringBatteryOptimizations(context)
        val ecoOn = AdaptiveBatteryGovernor.isEcoModeEnabled(context)
        val lvl = AdaptiveBatteryGovernor.getBatteryLevel(context)
        val notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            androidx.core.content.ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        } else true
        batteryCard.addView(TextView(context).apply {
            text = "Bateria: ${if (lvl >= 0) "$lvl%" else "—"}"
            textSize = 12f
            setTextColor(CopilotDesignSystem.COLOR_TEXT_MUTED)
            setPadding(0, 2, 0, 8)
        })
        par(
            batteryCard,
            botao(
                if (optOk) "Segundo plano liberado" else "Permitir segundo plano",
                if (optOk) CopilotDesignSystem.Tone.SUCCESS else CopilotDesignSystem.Tone.WARNING,
                enabled = !optOk
            ) {
                if (!AdaptiveBatteryGovernor.isIgnoringBatteryOptimizations(context)) {
                    AdaptiveBatteryGovernor.requestIgnoreBatteryOptimizations(context)
                }
            },
            botao(
                if (ecoOn) "Desativar economia" else "Ativar economia",
                CopilotDesignSystem.Tone.NEUTRAL
            ) {
                AdaptiveBatteryGovernor.toggleEcoBatteryMode(context)
                onAjustesChanged()
            }
        )
        v.addView(batteryCard)

        // ---------------- MODO ULTRA (final da aba) ----------------
        val cardModoUltra = CopilotDesignSystem.createCard(context)
        cardModoUltra.addView(CopilotDesignSystem.createSectionTitle(context, "MODO ULTRA"))
        val descUltra = TextView(context).apply {
            text = "Tudo no máximo para o seu mascote."
            textSize = 12.5f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 4, 0, 14)
        }
        cardModoUltra.addView(descUltra)
        var ultimoCliqueUltraMs = 0L
        val ultraAtivo = CopilotSettings.modoUltra
        cardModoUltra.addView(
            CopilotDesignSystem.createButton(
                context = context,
                label = if (ultraAtivo) "MODO ULTRA ATIVO (TOQUE PARA NORMAL)" else "ATIVAR MODO ULTRA",
                tone = if (ultraAtivo) CopilotDesignSystem.Tone.WARNING else CopilotDesignSystem.Tone.PRIMARY
            ) {
                val agora = android.os.SystemClock.elapsedRealtime()
                if (agora - ultimoCliqueUltraMs < 600L) return@createButton
                ultimoCliqueUltraMs = agora
                onToggleUltraMode()
            }
        )
        v.addView(cardModoUltra)

        // ---------------- (seção do Desenvolvedor removida: sem dados técnicos na tela) ----------------

        return v

    }

}
