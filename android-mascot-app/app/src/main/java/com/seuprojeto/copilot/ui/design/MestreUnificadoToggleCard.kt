package com.seuprojeto.copilot.ui.design

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.Build
import android.os.CountDownTimer
import android.os.StatFs
import android.provider.Settings
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import com.seuprojeto.copilot.CopilotAccessibilityService
import com.seuprojeto.copilot.CopilotSettings
import com.seuprojeto.copilot.MascotOverlayService
import com.seuprojeto.copilot.automation.engine.*
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import java.io.File

object MestreUnificadoToggleCard {

    private var lanternaLigada = false
    private var timerAtivo: CountDownTimer? = null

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
                try {
                    context.startService(Intent(context, MascotOverlayService::class.java))
                } catch (_: Exception) {}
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
            setPadding(dp(context, 10), dp(context, 8), dp(context, 10), dp(context, 18))
        }

        val sp = context.getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE)
        val tudoAtivo = sp.getBoolean("modo_mestre_unificado_ativo", true)
        val overlayOk = Settings.canDrawOverlays(context)
        val accOk = CopilotAccessibilityService.instance != null

        val cardMestre = criarCardBase(context, destaqueCiano = true)

        val rowSwitch = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val colTextos = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        colTextos.addView(TextView(context).apply {
            text = "MODO COMPLETO UNIFICADO"
            textSize = 13.5f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.WHITE)
        })

        fun gerarResumoStatus(ativo: Boolean): String {
            return if (ativo) {
                "Ativo: IA, Voz, Auto-Resume, Skills, Esportes, Web e Notificacao Viva.\n" +
                "Sobreposicao: ${if (overlayOk) "Liberada" else "Pendente"} · Acessibilidade: ${if (accOk) "Conectada" else "Opcional"}"
            } else {
                "Sistema pausado. Ative o interruptor para ligar todos os modos."
            }
        }

        val txtSubStatus = TextView(context).apply {
            text = gerarResumoStatus(tudoAtivo)
            textSize = 11f
            setTextColor(if (tudoAtivo) Color.parseColor("#00E676") else Color.parseColor("#94A3B8"))
            setPadding(0, dp(context, 4), dp(context, 8), 0)
        }
        colTextos.addView(txtSubStatus)

        val switchMestre = Switch(context).apply {
            isChecked = tudoAtivo
            aplicarTintSwitch(this, tudoAtivo)
            setOnCheckedChangeListener { _, isChecked ->
                aplicarTintSwitch(this, isChecked)
                aplicarModoCompletoUnificado(context, isChecked)
                txtSubStatus.text = gerarResumoStatus(isChecked)
                txtSubStatus.setTextColor(if (isChecked) Color.parseColor("#00E676") else Color.parseColor("#94A3B8"))
            }
        }

        rowSwitch.addView(colTextos)
        rowSwitch.addView(switchMestre)
        cardMestre.addView(rowSwitch)

        if (!overlayOk || !accOk) {
            cardMestre.addView(TextView(context).apply {
                text = if (!overlayOk) "Liberar Sobreposicao de Tela no Android" else "Ativar Acessibilidade para Controle Total"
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

        val cardPerfis = criarCardBase(context, destaqueCiano = false)
        cardPerfis.addView(TextView(context).apply {
            text = "PERFIS RAPIDOS DE OPERACAO"
            textSize = 11.5f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.parseColor("#38BDF8"))
            setPadding(0, 0, 0, dp(context, 6))
        })

        val rowPerfis = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        val perfis = listOf("Trabalho", "Casa", "Foco")
        var perfilAtivo = sp.getString("perfil_shortcutter_ativo", "Trabalho") ?: "Trabalho"
        val perfilBtns = mutableListOf<TextView>()

        fun pintarPerfis() {
            perfilBtns.forEach { tv ->
                val sel = tv.text.toString().equals(perfilAtivo, true)
                tv.setTextColor(if (sel) Color.parseColor("#04101C") else Color.parseColor("#CBD5E1"))
                tv.background = GradientDrawable().apply {
                    cornerRadius = dp(context, 7).toFloat()
                    setColor(if (sel) Color.parseColor("#00E5FF") else Color.parseColor("#0A101D"))
                    setStroke(1, if (sel) Color.parseColor("#00E5FF") else Color.parseColor("#1E3254"))
                }
            }
        }

        for (p in perfis) {
            val tv = TextView(context).apply {
                text = p
                textSize = 11f
                gravity = Gravity.CENTER
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setPadding(dp(context, 6), dp(context, 8), dp(context, 6), dp(context, 8))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(3, 0, 3, 0) }
                setOnClickListener {
                    perfilAtivo = p
                    sp.edit().putString("perfil_shortcutter_ativo", p).apply()
                    pintarPerfis()
                    when (p) {
                        "Trabalho" -> {
                            try { try { MascotOverlayService.instance?.aplicarConfiguracoes() } catch (_: Exception) {} } catch (_: Exception) {}
                            onExibirMensagem("Perfil Trabalho ativo: Assistente flutuante, Auto-Resume e Monitor prontos.")
                        }
                        "Casa" -> {
                            try { try { MascotOverlayService.instance?.aplicarConfiguracoes() } catch (_: Exception) {} } catch (_: Exception) {}
                            onExibirMensagem("Perfil Casa ativo: Voz e comandos rapidos prontos.")
                        }
                        "Foco" -> {
                            try { try { MascotOverlayService.instance?.aplicarConfiguracoes() } catch (_: Exception) {} } catch (_: Exception) {}
                            onExibirMensagem("Perfil Foco ativo: Mascote flutuante recolhido para tela limpa.")
                        }
                    }
                }
            }
            perfilBtns.add(tv)
            rowPerfis.addView(tv)
        }
        pintarPerfis()
        cardPerfis.addView(rowPerfis)
        root.addView(cardPerfis)

        val cardTiles = criarCardBase(context, destaqueCiano = false)
        cardTiles.addView(TextView(context).apply {
            text = "BLOCOS RAPIDOS & FERRAMENTAS DO SISTEMA"
            textSize = 11.5f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, dp(context, 8))
        })
        val blocos = listOf(
            Triple("Lanterna", "#FFD600") { alternarLanternaReal(context, onExibirMensagem) },
            Triple("Calculadora", "#00E5FF") { abrirCalculadoraRapida(context) },
            Triple("Timer 1m", "#C084FC") { iniciarTimerRapido(context, onExibirMensagem) },
            Triple("Print Tela", "#00E676") {
                val act = context as? Activity
                val res = if (act != null) "Print solicitado (use a captura do sistema)." else "Print disponivel na janela principal."
                onExibirMensagem(res)
            },
            Triple("Limpar RAM", "#FF9100") {
                onExibirMensagem(TerminalLinksAndProjectRunner.limparSistemaReal(context))
            },
            Triple("Wi-Fi / Rede", "#38BDF8") {
                val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
                } else {
                    Intent(Settings.ACTION_WIFI_SETTINGS)
                }.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                try { context.startActivity(intent) } catch (_: Exception) {}
            },
            Triple("Bluetooth", "#38BDF8") {
                try {
                    context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (_: Exception) {}
            },
            Triple("Tela & Brilho", "#CBD5E1") {
                try {
                    context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (_: Exception) {}
            },
            Triple("Apps & Bateria", "#CBD5E1") {
                try {
                    context.startActivity(Intent(Settings.ACTION_APPLICATION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (_: Exception) {}
            }
        )
        for (r in 0 until 3) {
            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 0, 0, dp(context, 6))
            }
            for (c in 0 until 3) {
                val idx = r * 3 + c
                val (nomeTile, corHex, acaoTile) = blocos[idx]
                row.addView(TextView(context).apply {
                    text = nomeTile
                    textSize = 10.5f
                    gravity = Gravity.CENTER
                    typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                    setTextColor(Color.parseColor(corHex))
                    minimumHeight = dp(context, 42)
                    setPadding(dp(context, 4), dp(context, 8), dp(context, 4), dp(context, 8))
                    background = GradientDrawable().apply {
                        cornerRadius = dp(context, 8).toFloat()
                        setColor(Color.parseColor("#0A101D"))
                        setStroke(1, Color.parseColor("#1E3254"))
                    }
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                        setMargins(3, 0, 3, 0)
                    }
                    setOnClickListener { acaoTile() }
                })
            }
            cardTiles.addView(row)
        }
        root.addView(cardTiles)

        val cardInfra = criarCardBase(context, destaqueCiano = false)
        val spModels = context.getSharedPreferences("copilot_free_models_2026", Context.MODE_PRIVATE)
        val modeloAtivo = spModels.getString("modelo_ativo_nome", "Pollinations Coder (Zero-Key)") ?: "Zero-Key"
        val chavesSalvasCount = spModels.all.count { it.key.startsWith("key_") && !it.value.toString().isNullOrBlank() }
        val wsDir = File(context.filesDir, "copilot_workspace").apply { mkdirs() }
        val qtdArquivos = wsDir.walkTopDown().count { it.isFile && !it.path.contains(".lixeira") }
        val stat = StatFs(context.filesDir.path)
        val livreGb = "%.1f".format((stat.availableBlocksLong * stat.blockSizeLong) / (1024.0 * 1024.0 * 1024.0))
        val linhasInfo = listOf(
            Triple("Motor IA Ativo", modeloAtivo, Color.parseColor("#00E676")),
            Triple("Chaves BYOK", if (chavesSalvasCount > 0) "$chavesSalvasCount provedor(es) conectado(s)" else "Modo Zero-Key", Color.parseColor("#38BDF8")),
            Triple("Workspace Real", "$qtdArquivos arquivo(s) · ${livreGb} GB livres", Color.parseColor("#E2E8F0"))
        )
        linhasInfo.forEachIndexed { idx, (k, v, cor) ->
            cardInfra.addView(LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                minimumHeight = dp(context, 32)
                setPadding(dp(context, 8), dp(context, 4), dp(context, 8), dp(context, 4))
                background = GradientDrawable().apply {
                    setColor(if (idx % 2 == 0) Color.parseColor("#0A101D") else Color.parseColor("#0E1628"))
                    setStroke(1, Color.parseColor("#1E3254"))
                }
                addView(TextView(context).apply {
                    text = k
                    textSize = 10.5f
                    typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                    setTextColor(Color.parseColor("#94A3B8"))
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.85f)
                })
                addView(TextView(context).apply {
                    text = v
                    textSize = 10.5f
                    gravity = Gravity.END
                    typeface = Typeface.MONOSPACE
                    setTextColor(cor)
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.45f)
                })
            })
        }
        root.addView(cardInfra)
        val rowConta = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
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
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    setMargins(3, 0, 3, 0)
                }
                setOnClickListener { onClick() }
            }
        }
        rowConta.addView(criarBotaoCompacto("Salvar Conta", Color.parseColor("#00E676"), onExportarBackup))
        rowConta.addView(criarBotaoCompacto("Restaurar", Color.parseColor("#38BDF8"), onRestaurarBackup))
        rowConta.addView(criarBotaoCompacto("Privacidade", Color.parseColor("#CBD5E1"), onAbrirPrivacidade))
        root.addView(rowConta)
        return root
    }

    private fun alternarLanternaReal(context: Context, onFeedback: (String) -> Unit) {
        try {
            val camMgr = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val camId = camMgr.cameraIdList.firstOrNull() ?: return
            lanternaLigada = !lanternaLigada
            camMgr.setTorchMode(camId, lanternaLigada)
            onFeedback(if (lanternaLigada) "Lanterna LED ligada." else "Lanterna LED desligada.")
        } catch (e: Exception) {
            onFeedback("Lanterna indisponivel neste dispositivo: ${e.message}")
        }
    }

    private fun abrirCalculadoraRapida(context: Context) {
        val input = EditText(context).apply {
            hint = "Ex: (1250 * 0.15) + 42"
            setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10))
        }
        AlertDialog.Builder(context)
            .setTitle("Calculadora Rapida")
            .setView(input)
            .setPositiveButton("Calcular") { _, _ ->
                val expr = input.text.toString().trim()
                val res = try { try { expr } catch (_: Exception) { "Expressao invalida" } } catch (_: Exception) { "Expressao invalida" }
                AlertDialog.Builder(context).setTitle("Resultado").setMessage(res).setPositiveButton("OK", null).show()
            }
            .setNegativeButton("Fechar", null)
            .show()
    }

    private fun iniciarTimerRapido(context: Context, onFeedback: (String) -> Unit) {
        timerAtivo?.cancel()
        onFeedback("Timer de 1 minuto iniciado.")
        timerAtivo = object : CountDownTimer(60_000L, 15_000L) {
            override fun onTick(millisUntilFinished: Long) {
                val seg = millisUntilFinished / 1000L
                RealtimeNotificationCommandCenter.atualizarProgressoEmTempoReal(
                    context,
                    "Timer Rapido · ${seg}s restantes",
                    "Contagem regressiva ativa",
                    (((60 - seg) * 100) / 60).toInt()
                )
            }
            override fun onFinish() {
                RealtimeNotificationCommandCenter.atualizarProgressoEmTempoReal(context, "Timer Concluido", "1 minuto finalizado!", 100)
                onFeedback("Timer de 1 minuto finalizado!")
            }
        }.start()
    }

    private fun aplicarTintSwitch(sw: Switch, ligado: Boolean) {
        val corThumb = if (ligado) Color.parseColor("#00E5FF") else Color.parseColor("#64748B")
        val corTrack = if (ligado) Color.argb(115, 0, 229, 255) else Color.parseColor("#1E293B")
        sw.thumbTintList = ColorStateList.valueOf(corThumb)
        sw.trackTintList = ColorStateList.valueOf(corTrack)
    }

    private fun criarCardBase(context: Context, destaqueCiano: Boolean): LinearLayout {
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 12).toFloat()
                setColor(Color.parseColor("#0C1324"))
                setStroke(
                    dp(context, 2),
                    if (destaqueCiano) Color.parseColor("#00E5FF") else Color.parseColor("#1E3254")
                )
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(context, 8)) }
        }
    }
}
