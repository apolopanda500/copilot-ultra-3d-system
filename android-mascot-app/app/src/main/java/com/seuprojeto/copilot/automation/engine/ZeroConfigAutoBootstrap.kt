package com.seuprojeto.copilot.automation.engine

import android.content.Context
import com.seuprojeto.copilot.CopilotSettings
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import com.seuprojeto.copilot.ui.design.CantoTelaMascote
import com.seuprojeto.copilot.ui.design.MascotCornerAnchorController
import java.io.File

object ZeroConfigAutoBootstrap {

    private const val PREFS_BOOT = "copilot_zero_config_factory_v12"

    fun inicializarDeFabrica(context: Context) {
        val spBoot = context.getSharedPreferences(PREFS_BOOT, Context.MODE_PRIVATE)
        val primeiraVez = !spBoot.getBoolean("suite_completa_v12_3_ativa", false)

        listOf("plugins", "mods", "scripts", "canvas", "anexos").forEach { sub ->
            runCatching { File(context.filesDir, "copilot_workspace/$sub").mkdirs() }
        }

        val spModels = context.getSharedPreferences("copilot_free_models_2026", Context.MODE_PRIVATE)
        if (spModels.getString("modelo_ativo_id", "").isNullOrBlank()) {
            spModels.edit()
                .putString("modelo_ativo_id", "pollinations/openai-coder")
                .putString("modelo_ativo_nome", "Pollinations Coder (Zero-Key)")
                .putBoolean("modo_zero_key_ativo", true)
                .apply()
        }

        val spPrefs = context.getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE)
        if (spPrefs.getString("hub_url", "").isNullOrBlank()) {
            spPrefs.edit().putString("hub_url", "https://copilot-ultra-3d-hub.onrender.com").apply()
        }

        if (primeiraVez) {
            spPrefs.edit()
                .putString("gear_roupa_id", spPrefs.getString("gear_roupa_id", "CYBER_ARMOR"))
                .putString("gear_cabeca_id", spPrefs.getString("gear_cabeca_id", "VISOR"))
                .putString("gear_costas_id", spPrefs.getString("gear_costas_id", "ASAS"))
                .putString("classe_mascote_ativa", spPrefs.getString("classe_mascote_ativa", "Estrategista"))
                .putBoolean("auto_resume_opencode_ativo", true)
                .putBoolean("skills_esportes_web_ativos", true)
                .putBoolean("modo_mestre_unificado_ativo", true)
                .apply()

            runCatching { MascotCornerAnchorController.salvarCanto(context, CantoTelaMascote.INFERIOR_DIREITO) }
            runCatching { com.seuprojeto.copilot.ui.design.MestreUnificadoToggleCard.aplicarModoCompletoUnificado(context, true) }

            spBoot.edit()
                .putBoolean("suite_completa_v12_3_ativa", true)
                .putLong("instalado_em_ms", System.currentTimeMillis())
                .apply()

            runCatching {
                CentralEventHub.registrar(
                    CategoriaEvento.SISTEMA,
                    "Suíte Completa Ativada",
                    "Auto-Resume, Skills, Esportes, Pesquisa Web, MCP, Plugins, Canvas e Arsenal 3D ligados."
                )
            }
        } else {
            // Garante que modo mestre permanece ativo por padrão se nunca desativado explicitamente
            if (!spPrefs.contains("modo_mestre_unificado_ativo")) {
                spPrefs.edit().putBoolean("modo_mestre_unificado_ativo", true).apply()
            }
        }

        runCatching { RealtimeNotificationCommandCenter.garantirCanal(context) }
    }

    fun configurarChaveOpcionalUsuario(context: Context, provedorRaw: String, chaveRaw: String): String {
        val prov = provedorRaw.lowercase().trim()
        val chave = chaveRaw.trim()
        if (chave.isEmpty()) return "⚠️ Informe a chave. Exemplo: /key gemini SUA_CHAVE"

        val sp = context.getSharedPreferences("copilot_free_models_2026", Context.MODE_PRIVATE).edit()
        return when (prov) {
            "limpar", "reset" -> {
                sp.remove("key_gemini").remove("key_groq").remove("key_openrouter")
                    .remove("key_openai").remove("key_anthropic").remove("key_xai")
                    .remove("key_opencode").remove("key_cline").remove("key_github")
                    .remove("key_github_classic").remove("key_odds").remove("key_cerebras").remove("key_mistral")
                    .putString("modelo_ativo_id", "pollinations/openai-coder")
                    .putString("modelo_ativo_nome", "Pollinations Coder (Zero-Key)")
                    .putBoolean("modo_zero_key_ativo", true)
                    .apply()
                "🔄 Chaves opcionais removidas. Copilot voltou ao modo automático Zero-Key."
            }
            "odds", "sports", "theodds" -> { sp.putString("key_odds", chave).apply(); "✅ Chave odds salva e ativada." }
            "gemini", "google" -> { sp.putString("key_gemini", chave).putBoolean("modo_zero_key_ativo", false).apply(); "✅ Chave Gemini configurada." }
            "groq" -> { sp.putString("key_groq", chave).putBoolean("modo_zero_key_ativo", false).apply(); "✅ Chave Groq configurada." }
            "openrouter", "or" -> { sp.putString("key_openrouter", chave).putBoolean("modo_zero_key_ativo", false).apply(); "✅ Chave OpenRouter configurada." }
            "openai" -> { sp.putString("key_openai", chave).putBoolean("modo_zero_key_ativo", false).apply(); "✅ Chave OpenAI configurada." }
            "anthropic", "claude" -> { sp.putString("key_anthropic", chave).putBoolean("modo_zero_key_ativo", false).apply(); "✅ Chave Anthropic configurada." }
            "xai", "grok" -> { sp.putString("key_xai", chave).putBoolean("modo_zero_key_ativo", false).apply(); "✅ Chave xAI configurada." }
            "opencode" -> { sp.putString("key_opencode", chave).putBoolean("modo_zero_key_ativo", false).apply(); "✅ Chave OpenCode configurada." }
            "cline" -> { sp.putString("key_cline", chave).putBoolean("modo_zero_key_ativo", false).apply(); "✅ Chave Cline configurada." }
            "github" -> { sp.putString("key_github", chave).putBoolean("modo_zero_key_ativo", false).apply(); "✅ Chave GitHub configurada." }
            "cerebras" -> { sp.putString("key_cerebras", chave).apply(); "✅ Chave Cerebras configurada." }
            "mistral" -> { sp.putString("key_mistral", chave).apply(); "✅ Chave Mistral configurada." }
            else -> { sp.putString("key_$prov", chave).apply(); "✅ Chave '$prov' salva." }
        }
    }
}
