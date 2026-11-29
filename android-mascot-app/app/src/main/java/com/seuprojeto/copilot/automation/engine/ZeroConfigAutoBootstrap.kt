package com.seuprojeto.copilot.automation.engine

import android.content.Context
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import com.seuprojeto.copilot.ui.design.CantoTelaMascote
import com.seuprojeto.copilot.ui.design.MascotCornerAnchorController

/**
 * Configuração de fábrica zero-config: prepara defaults seguros e funcionais no primeiro boot.
 * Não embute segredos; chaves são opcionais e fornecidas pelo próprio usuário via /key.
 */
object ZeroConfigAutoBootstrap {

    private const val PREFS_BOOT = "copilot_zero_config_factory_v12"

    fun inicializarDeFabrica(context: Context) {
        val spBoot = context.getSharedPreferences(PREFS_BOOT, Context.MODE_PRIVATE)
        if (spBoot.getBoolean("fabrica_configurada_v12", false)) return

        // Motor zero-key padrão (funciona sem cadastro)
        val spModels = context.getSharedPreferences("copilot_free_models_2026", Context.MODE_PRIVATE)
        if (spModels.getString("modelo_ativo_id", "").isNullOrBlank()) {
            spModels.edit()
                .putString("modelo_ativo_id", "pollinations/openai-coder")
                .putString("modelo_ativo_nome", "Pollinations Coder (Zero-Key)")
                .putBoolean("modo_zero_key_ativo", true)
                .apply()
        }

        // Hub padrão (público) se vazio
        val spHub = context.getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE)
        if (spHub.getString("hub_url", "").isNullOrBlank()) {
            spHub.edit().putString("hub_url", "https://copilot-ultra-3d-hub.onrender.com").apply()
        }

        // Posição discreta padrão do mascote
        runCatching { MascotCornerAnchorController.salvarCanto(context, CantoTelaMascote.INFERIOR_DIREITO) }

        // Inicializa log da aba principal do terminal
        runCatching { PersistentTerminalDaemon.obterLogAba(context, 1) }

        spBoot.edit()
            .putBoolean("fabrica_configurada_v12", true)
            .putLong("instalado_em_ms", System.currentTimeMillis())
            .apply()

        runCatching {
            CentralEventHub.registrar(
                CategoriaEvento.SISTEMA,
                "Auto-configuração de fábrica",
                "Modo Zero-Key ativo; chaves opcionais disponíveis via /key."
            )
        }
    }

    fun configurarChaveOpcionalUsuario(context: Context, provedorRaw: String, chaveRaw: String): String {
        val prov = provedorRaw.lowercase().trim()
        val chave = chaveRaw.trim()
        if (chave.isEmpty()) return "Informe a chave. Exemplo: /key gemini SUA_CHAVE"

        val sp = context.getSharedPreferences("copilot_free_models_2026", Context.MODE_PRIVATE).edit()
        return when (prov) {
            "gemini", "google" -> {
                sp.putString("key_gemini", chave)
                    .putString("modelo_ativo_id", "gemini-2.5-flash")
                    .putString("modelo_ativo_nome", "Gemini 2.5 Flash (Free)")
                    .putBoolean("modo_zero_key_ativo", false)
                    .apply()
                "Chave Gemini configurada."
            }
            "groq" -> {
                sp.putString("key_groq", chave)
                    .putString("modelo_ativo_id", "llama-3.3-70b-versatile")
                    .putString("modelo_ativo_nome", "Groq Llama 3.3 70B")
                    .putBoolean("modo_zero_key_ativo", false)
                    .apply()
                "Chave Groq configurada."
            }
            "openrouter", "or" -> {
                sp.putString("key_openrouter", chave)
                    .putString("modelo_ativo_id", "qwen/qwen-2.5-coder-32b-instruct:free")
                    .putString("modelo_ativo_nome", "OpenRouter Qwen Coder (Free)")
                    .putBoolean("modo_zero_key_ativo", false)
                    .apply()
                "Chave OpenRouter configurada."
            }
            "cerebras" -> {
                sp.putString("key_cerebras", chave).apply()
                "Chave Cerebras configurada."
            }
            "mistral" -> {
                sp.putString("key_mistral", chave).apply()
                "Chave Mistral configurada."
            }
            "limpar", "reset" -> {
                sp.remove("key_gemini").remove("key_groq").remove("key_openrouter")
                    .remove("key_cerebras").remove("key_mistral")
                    .putString("modelo_ativo_id", "pollinations/openai-coder")
                    .putString("modelo_ativo_nome", "Pollinations Coder (Zero-Key)")
                    .putBoolean("modo_zero_key_ativo", true)
                    .apply()
                "Chaves opcionais removidas. Modo Zero-Key ativo."
            }
            else -> "Provedores suportados: gemini, groq, openrouter, cerebras, mistral, limpar."
        }
    }
}
