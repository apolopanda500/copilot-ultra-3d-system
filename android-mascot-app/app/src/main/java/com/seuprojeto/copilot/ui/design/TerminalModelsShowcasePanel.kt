package com.seuprojeto.copilot.ui.design

import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.Window
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.seuprojeto.copilot.automation.engine.ZeroConfigAutoBootstrap

data class InfoModeloTerminal(
    val id: String,
    val nome: String,
    val provedorKey: String, // "" = Zero-Key
    val descricaoClara: String,
    val exigeChaveOpcional: Boolean
)

object TerminalModelsShowcasePanel {

    val CATALOGO_COMPLETO_MODELOS = listOf(
        InfoModeloTerminal("pollinations/openai-coder", "Pollinations Coder", "", "Código, perguntas e ajuda geral — Pronto sem cadastro", false),
        InfoModeloTerminal("pollinations/flux-hd", "Pollinations Flux HD", "", "Geração de imagens HD — Pronto sem cadastro", false),
        InfoModeloTerminal("local/omni-engine", "Motor Local Instantâneo", "", "Clima RJ, hardware, arquivos, comandos locais", false),
        InfoModeloTerminal("gemini-2.5-flash", "Google Gemini 2.5 Flash", "gemini", "Texto/código avançado; multimodal com chave gratuita do AI Studio", true),
        InfoModeloTerminal("llama-3.3-70b-versatile", "Groq Llama 3.3 70B", "groq", "Respostas rápidas (chave gratuita Groq)", true),
        InfoModeloTerminal("qwen/qwen-2.5-coder-32b-instruct:free", "OpenRouter Qwen Coder 32B", "openrouter", "Engenharia/código (chave gratuita OpenRouter)", true),
        InfoModeloTerminal("cline/default", "Cline AI Agent", "cline", "Automação de código, CLI e tarefas em repositório (Chave Cline)", true),
        InfoModeloTerminal("opencode/default", "OpenCode Console", "opencode", "Modelos GPT/Claude via OpenCode Console (Chave OpenCode)", true),
        InfoModeloTerminal("gpt-4o", "OpenAI GPT-4o", "openai", "Raciocínio multimodal avançado (Chave OpenAI)", true),
        InfoModeloTerminal("claude-3-7-sonnet-latest", "Anthropic Claude 3.7", "anthropic", "Arquitetura e escrita técnica de alta precisão (Chave Anthropic)", true),
        InfoModeloTerminal("grok-3", "xAI Grok 3", "xai", "Análise direta e raciocínio técnico (Chave xAI)", true),
        InfoModeloTerminal("huggingface/auto", "HuggingFace Inference", "huggingface", "Modelos abertos hospedados (Chave HuggingFace)", true),
        InfoModeloTerminal("cerebras/llama-3.3-70b", "Cerebras Ultra-Fast", "cerebras", "Inferência em altíssima velocidade (Chave Cerebras)", true),
        InfoModeloTerminal("github/gpt-4o", "GitHub Models (GPT-4o / Llama)", "github", "Usa seu token GitHub (Classic ou Fine-Grained) para inferência IA + Push/Deploy", true)
    )

    private fun dp(context: Context, v: Int): Int = (v * context.resources.displayMetrics.density).toInt()

    fun criarBarraSeletorModelosTerminal(
        context: Context,
        onModeloAlterado: (String) -> Unit
    ): TextView {
        val sp = context.getSharedPreferences("copilot_free_models_2026", Context.MODE_PRIVATE)
        val nomeAtual = sp.getString("modelo_ativo_nome", "Pollinations Coder (Zero-Key)") ?: "Pollinations Coder (Zero-Key)"
        return TextView(context).apply {
            text = "🤖 IA: $nomeAtual  •  Ver modelos ▾"
            textSize = 11.5f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.parseColor("#00E5FF"))
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(context, 10), dp(context, 6), dp(context, 10), dp(context, 6))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(context, 8).toFloat()
                setColor(Color.parseColor("#0B1628"))
                setStroke(dp(context, 1), Color.parseColor("#1E3A5F"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(context, 6)) }
            setOnClickListener {
                abrirPainelTodosModelos(context) { novoNome ->
                    text = "🤖 IA: $novoNome  •  Ver modelos ▾"
                    onModeloAlterado(novoNome)
                }
            }
        }
    }

    fun abrirPainelTodosModelos(context: Context, onModeloSelecionado: (String) -> Unit) {
        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val sp = context.getSharedPreferences("copilot_free_models_2026", Context.MODE_PRIVATE)
        val modeloAtivoId = sp.getString("modelo_ativo_id", "pollinations/openai-coder") ?: ""

        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 14), dp(context, 14), dp(context, 14), dp(context, 14))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 14).toFloat()
                setColor(Color.parseColor("#0E1525"))
                setStroke(dp(context, 2), Color.parseColor("#1E3A5F"))
            }
        }

        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(TextView(context).apply {
                text = "Modelos de IA disponíveis"
                textSize = 14f
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setTextColor(Color.WHITE)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            addView(TextView(context).apply {
                text = "✕"
                textSize = 14f
                setTextColor(Color.parseColor("#94A3B8"))
                setPadding(dp(context, 8), dp(context, 4), dp(context, 4), dp(context, 4))
                setOnClickListener { dialog.dismiss() }
            })
        }
        card.addView(header)
        card.addView(TextView(context).apply {
            text = "Zero-Key = pronto de fábrica. Chave opcional = grátis pelo provedor, você cola sua própria chave."
            textSize = 11f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, dp(context, 4), 0, dp(context, 10))
        })

        val btnSync = TextView(context).apply {
            text = "🔄 Sincronizar Modelos Ao Vivo"
            textSize = 11f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.parseColor("#00E5FF"))
            gravity = Gravity.CENTER
            setPadding(dp(context, 10), dp(context, 8), dp(context, 10), dp(context, 8))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 8).toFloat()
                setColor(Color.parseColor("#0B1628"))
                setStroke(1, Color.parseColor("#1E3A5F"))
            }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                .apply { bottomMargin = dp(context, 8) }
        }
        card.addView(btnSync)

        val lista = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val scrollLista = ScrollView(context).apply {
            addView(lista)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (context.resources.displayMetrics.heightPixels * 0.58).toInt()
            )
        }

        fun renderModelos() {
            lista.removeAllViews()
            val todos = mutableListOf<InfoModeloTerminal>()
            todos.addAll(CATALOGO_COMPLETO_MODELOS)
            val cache = sp.getString("modelos_vivos_cache_json", "").orEmpty()
            if (cache.isNotBlank()) {
                runCatching {
                    val arr = org.json.JSONArray(cache)
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val id = o.optString("id")
                        if (id.isBlank() || todos.any { it.id == id }) continue
                        todos.add(
                            InfoModeloTerminal(
                                id = id,
                                nome = o.optString("nomeExibicao", id),
                                provedorKey = o.optString("provedor", ""),
                                descricaoClara = if (o.optBoolean("isGratuito", false)) "Modelo descoberto ao vivo (gratuito)" else "Modelo descoberto ao vivo",
                                exigeChaveOpcional = !o.optBoolean("isGratuito", false)
                            )
                        )
                    }
                }
            }

            for (mod in todos) {
                val chaveSalva = !mod.exigeChaveOpcional || sp.getString("key_${mod.provedorKey}", "").orEmpty().isNotBlank()
                val isAtivo = modeloAtivoId == mod.id || sp.getString("modelo_ativo_id", "") == mod.id
                val badge = when {
                    isAtivo -> "● ATIVO"
                    !mod.exigeChaveOpcional -> "✓ PRONTO (SEM CHAVE)"
                    chaveSalva -> "✓ CHAVE CONFIGURADA"
                    else -> "+ CHAVE GRÁTIS OPCIONAL"
                }
                val corBadge = when {
                    isAtivo || !mod.exigeChaveOpcional || chaveSalva -> Color.parseColor("#00E676")
                    else -> Color.parseColor("#38BDF8")
                }

                val item = LinearLayout(context).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(context, 10), dp(context, 8), dp(context, 10), dp(context, 8))
                    background = GradientDrawable().apply {
                        cornerRadius = dp(context, 10).toFloat()
                        setColor(if (isAtivo) Color.parseColor("#11263E") else Color.parseColor("#0A101D"))
                        setStroke(dp(context, if (isAtivo) 2 else 1), if (isAtivo) Color.parseColor("#00E5FF") else Color.parseColor("#1E293B"))
                    }
                    layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                        .apply { setMargins(0, 0, 0, dp(context, 6)) }

                    addView(LinearLayout(context).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        addView(TextView(context).apply {
                            text = mod.nome
                            textSize = 12.5f
                            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                            setTextColor(Color.WHITE)
                            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                        })
                        addView(TextView(context).apply {
                            text = badge
                            textSize = 10f
                            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                            setTextColor(corBadge)
                        })
                    })
                    addView(TextView(context).apply {
                        text = mod.descricaoClara
                        textSize = 11f
                        setTextColor(Color.parseColor("#94A3B8"))
                        setPadding(0, dp(context, 3), 0, 0)
                    })
                    setOnClickListener {
                        if (!mod.exigeChaveOpcional || chaveSalva) {
                            sp.edit().putString("modelo_ativo_id", mod.id).putString("modelo_ativo_nome", mod.nome)
                                .putBoolean("modo_zero_key_ativo", !mod.exigeChaveOpcional).apply()
                            onModeloSelecionado(mod.nome)
                            dialog.dismiss()
                        } else {
                            dialog.dismiss()
                            abrirDialogoChaveOpcional(context, mod, onModeloSelecionado)
                        }
                    }
                }
                lista.addView(item)
            }
        }

        renderModelos()
        btnSync.setOnClickListener {
            btnSync.text = "Sincronizando..."
            btnSync.isEnabled = false
            Thread {
                runCatching { kotlinx.coroutines.runBlocking { com.seuprojeto.copilot.automation.engine.DynamicLiveModelsRegistry.sincronizarModelosAoVivo(context, forcar = true) } }
                val act = context as? android.app.Activity
                val ui = Runnable {
                    btnSync.text = "🔄 Sincronizar Modelos Ao Vivo"
                    btnSync.isEnabled = true
                    renderModelos()
                }
                if (act != null) act.runOnUiThread(ui) else btnSync.post(ui)
            }.start()
        }

        card.addView(scrollLista)
        dialog.setContentView(card)
        dialog.window?.setLayout((context.resources.displayMetrics.widthPixels * 0.92).toInt(), LinearLayout.LayoutParams.WRAP_CONTENT)
        dialog.show()
    }

    private fun abrirDialogoChaveOpcional(context: Context, modelo: InfoModeloTerminal, onAtivado: (String) -> Unit) {
        val input = EditText(context).apply { hint = "Cole sua chave gratuita (${modelo.provedorKey})" }
        AlertDialog.Builder(context)
            .setTitle("Ativar ${modelo.nome}")
            .setMessage("${modelo.descricaoClara}\n\nOpcional: cole sua chave. Ou cancele para continuar no modo Zero-Key.")
            .setView(input)
            .setPositiveButton("Salvar e ativar") { _, _ ->
                val chave = input.text.toString().trim()
                if (chave.isNotEmpty()) {
                    ZeroConfigAutoBootstrap.configurarChaveOpcionalUsuario(context, modelo.provedorKey, chave)
                    context.getSharedPreferences("copilot_free_models_2026", Context.MODE_PRIVATE).edit()
                        .putString("modelo_ativo_id", modelo.id)
                        .putString("modelo_ativo_nome", modelo.nome)
                        .putBoolean("modo_zero_key_ativo", false)
                        .apply()
                    onAtivado(modelo.nome)
                }
            }
            .setNegativeButton("Continuar Zero-Key", null)
            .show()
    }
}
