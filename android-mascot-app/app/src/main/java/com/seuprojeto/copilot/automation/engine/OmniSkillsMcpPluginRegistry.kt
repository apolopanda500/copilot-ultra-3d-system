package com.seuprojeto.copilot.automation.engine

import android.content.Context
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

object OmniSkillsMcpPluginRegistry {

    private const val PREFS_EXT = "copilot_extensions_vault_v12"

    fun listarTodasSkillsReais(context: Context): String {
        val spModels = context.getSharedPreferences("copilot_free_models_2026", Context.MODE_PRIVATE)
        val modeloAtivo = spModels.getString("modelo_ativo_nome", "Pollinations Coder (Zero-Key)") ?: "Zero-Key"

        return """
            🧩 [SKILLS & PODERES ATIVOS DO COPILOT]
            
            1. 🎨 Geração Visual & Canvas:
               • criar foto <descrição>  → Gera imagem HD (Flux) e salva na galeria
               • criar script <pedido>   → Cria código completo e salva no disco
               • /canvas <nome> <pedido> → Abre editor visual com botão de envio
            
            2. 🌐 Pesquisa, Esportes & Cálculo:
               • pesquisar <assunto>     → Busca ao vivo (Wikipedia PT + Web)
               • esportes / jogos / odds → Placares e cotações reais do dia
               • calcular <expressão>    → Calculadora matemática e porcentagens
            
            3. 🤖 Motores de IA & Auto-Sync:
               • Motor Ativo: $modeloAtivo
               • modelos / /models sync  → Atualiza lista viva de IAs grátis/BYOK
            
            4. 🔌 Extensões (MCP, Plugins, Mods & Bots):
               • /mcp                    → Gerenciar servidores MCP conectados
               • /plugins e /mods        → Listar/executar plugins e mods locais
               • /bots                   → Gerenciar bots Webhook / Telegram
            
            5. 💾 Continuidade & Hardware:
               • salvar / continuar      → Auto-resume de sessões igual OpenCode
               • backup / restaurar      → Exporta/restaura conta, XP e arquivos
               • /hw e /turbo            → Telemetria real e otimização de RAM
        """.trimIndent()
    }

    suspend fun gerenciarMcp(context: Context, argsRaw: String): String = withContext(Dispatchers.IO) {
        val args = argsRaw.trim()
        val sp = context.getSharedPreferences(PREFS_EXT, Context.MODE_PRIVATE)
        val hubUrl = context.getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE)
            .getString("hub_url", "https://copilot-ultra-3d-hub.onrender.com") ?: ""

        if (args.startsWith("add ", ignoreCase = true)) {
            val partes = args.removePrefix("add ").trim().split("\\s+".toRegex(), limit = 2)
            val nome = partes.getOrElse(0) { "" }.trim()
            val url = partes.getOrElse(1) { "" }.trim()
            if (nome.isEmpty() || !url.startsWith("http")) {
                return@withContext "Uso: /mcp add <nome> <https://url-do-servidor-mcp>"
            }
            val arr = JSONArray(sp.getString("mcp_servers_json", "[]"))
            arr.put(JSONObject().put("nome", nome).put("url", url))
            sp.edit().putString("mcp_servers_json", arr.toString()).apply()
            CentralEventHub.registrar(CategoriaEvento.SISTEMA, "MCP Adicionado", "$nome ($url)")
            return@withContext "✅ Servidor MCP '$nome' conectado ($url)."
        }

        val sb = StringBuilder("🔌 [SERVIDORES MCP CONECTADOS]\n")
        sb.appendLine("• Hub Principal: $hubUrl (Ativo)")

        val arr = JSONArray(sp.getString("mcp_servers_json", "[]"))
        if (arr.length() == 0) {
            sb.appendLine("• Nenhum servidor MCP adicional cadastrado.")
        } else {
            for (i in 0 until arr.length()) {
                val item = arr.getJSONObject(i)
                val nome = item.optString("nome")
                val url = item.optString("url")
                val statusHttp = testarPingUrl(url)
                sb.appendLine("• $nome → $url [$statusHttp]")
            }
        }
        sb.append("\nPara adicionar novo servidor: /mcp add <nome> <https://url>")
        return@withContext sb.toString()
    }

    fun listarOuCriarExtensaoLocal(context: Context, tipoPasta: String, argsRaw: String): String {
        val dir = File(context.filesDir, "copilot_workspace/$tipoPasta").apply { mkdirs() }
        val args = argsRaw.trim()

        if (args.startsWith("criar ", ignoreCase = true)) {
            val partes = args.removePrefix("criar ").trim().split("\\s+".toRegex(), limit = 2)
            val nome = partes.getOrElse(0) { "ext_${System.currentTimeMillis() / 1000}" }
                .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val conteudo = partes.getOrElse(1) { "// $tipoPasta criado pelo Copilot" }
            val nomeFinal = if (nome.contains(".")) nome else "$nome.json"
            val arquivo = File(dir, nomeFinal)
            arquivo.writeText(conteudo, Charsets.UTF_8)
            CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Novo $tipoPasta", arquivo.absolutePath)
            return "✅ $tipoPasta salvo em:\n${arquivo.absolutePath}"
        }

        val arquivos = dir.listFiles()?.filter { it.isFile }?.sortedByDescending { it.lastModified() } ?: emptyList()
        if (arquivos.isEmpty()) {
            return "📦 Pasta '$tipoPasta' vazia (${dir.absolutePath}).\nCrie um novo com: /$tipoPasta criar <nome> <conteudo> ou peça 'criar script ...'"
        }

        val sb = StringBuilder("📦 [${tipoPasta.uppercase()} INSTALADOS (${arquivos.size})]\n")
        arquivos.forEachIndexed { idx, f ->
            sb.appendLine("${idx + 1}. ${f.name} (${(f.length() / 1024L).coerceAtLeast(1L)} KB)")
            sb.appendLine("   ${f.absolutePath}")
        }
        return sb.toString().trim()
    }

    fun listarMotoresAtivos(context: Context): String {
        val spModels = context.getSharedPreferences("copilot_free_models_2026", Context.MODE_PRIVATE)
        val iaAtiva = spModels.getString("modelo_ativo_nome", "Pollinations Coder (Zero-Key)") ?: "Zero-Key"

        return """
            ⚙️ [MOTORES REAIS EM OPERAÇÃO]
            • Motor IA Principal: $iaAtiva (Auto-Sync Vivo)
            • Motor Visual HD: Pollinations Flux Engine (1024x1024)
            • Motor Gráfico Analítico: Pro Chart + EMA/Fibonacci + IndicatorScript
            • Motor Esportivo: ESPN Public Scoreboard + The Odds API
            • Motor Pesquisa Web: Wikipedia PT REST + DuckDuckGo Instant
            • Motor Persistência: RealStorageVault + Auto-Resume OpenCode
            • Motor Cronos & Hardware: America/Sao_Paulo + Kernel CPU/RAM/Bat
        """.trimIndent()
    }

    private fun testarPingUrl(urlStr: String): String {
        return try {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "HEAD"
                connectTimeout = 4_000
                readTimeout = 4_000
            }
            "HTTP ${conn.responseCode}"
        } catch (_: Exception) {
            "Offline/Timeout"
        }
    }
}
