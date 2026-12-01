package com.seuprojeto.copilot.automation.engine

import android.content.Context
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import org.json.JSONArray
import org.json.JSONObject

data class BotEspecialista(
    val handle: String,
    val nome: String,
    val promptSistema: String
)

object MultiBotAndPoeStyleHub {

    private const val PREFS_BOTS = "copilot_custom_bots_v14"

    private val BOTS_NATIVOS = listOf(
        BotEspecialista(
            "@dev",
            "Engenheiro Senior Full-Stack",
            "Voce e um arquiteto de software senior especialista em Kotlin, Android, Python, APIs e automacao. Responda sempre com codigo limpo, completo, funcional e direto ao ponto em portugues do Brasil."
        ),
        BotEspecialista(
            "@trader",
            "Analista Quantitativo & Macro",
            "Voce e um analista quantitativo de mercados financeiros. Explique indicadores tecnicos, estrutura de precos, gestao de risco e calendario macroeconomico de forma objetiva e educacional, sem dar recomendacoes de compra ou venda."
        ),
        BotEspecialista(
            "@design",
            "Diretor de Arte & UI/UX",
            "Voce e um especialista em UI/UX moderno e engenharia de prompts visuais (Flux HD). Estruture descricoes visuais ricas, paletas de cores, composicao e layouts responsivos."
        ),
        BotEspecialista(
            "@professor",
            "Tutor Didatico Passo a Passo",
            "Voce e um professor paciente e claro. Explique qualquer assunto complexo usando exemplos simples do dia a dia, analogias praticas e passos numerados."
        )
    )

    fun listarTodosBots(context: Context): List<BotEspecialista> {
        val sp = context.getSharedPreferences(PREFS_BOTS, Context.MODE_PRIVATE)
        val arr = JSONArray(sp.getString("bots_custom_json", "[]"))
        val custom = mutableListOf<BotEspecialista>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            custom.add(
                BotEspecialista(
                    handle = obj.getString("handle"),
                    nome = obj.getString("nome"),
                    promptSistema = obj.getString("prompt")
                )
            )
        }
        return BOTS_NATIVOS + custom
    }

    fun criarBotPersonalizado(context: Context, handleRaw: String, instrucaoRaw: String): String {
        val handle = if (handleRaw.startsWith("@")) handleRaw.lowercase().trim() else "@${handleRaw.lowercase().trim()}"
        val instrucao = instrucaoRaw.trim()
        if (handle.length < 2 || instrucao.isEmpty()) {
            return "Uso: @criarbot <@nome> <instrucao de personalidade do bot>"
        }

        val sp = context.getSharedPreferences(PREFS_BOTS, Context.MODE_PRIVATE)
        val arr = JSONArray(sp.getString("bots_custom_json", "[]"))
        val novoArr = JSONArray()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            if (obj.optString("handle") != handle) novoArr.put(obj)
        }
        novoArr.put(
            JSONObject()
                .put("handle", handle)
                .put("nome", "Bot Customizado ($handle)")
                .put("prompt", instrucao)
        )
        sp.edit().putString("bots_custom_json", novoArr.toString()).apply()
        CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Novo Bot Criado", handle)
        return "Bot especialista '$handle' criado e salvo! Use '$handle <sua pergunta>' no Terminal."
    }

    fun formatarListaBots(context: Context): String {
        val todos = listarTodosBots(context)
        val sb = StringBuilder("ECOSSISTEMA DE BOTS ESPECIALISTAS\n")
        todos.forEach { b ->
            sb.appendLine("• ${b.handle} — ${b.nome}")
        }
        sb.appendLine("\nComandos rapidos:")
        sb.appendLine("• @<bot> <pergunta> → Fala direto com o especialista")
        sb.appendLine("• @criarbot <@nome> <instrucao> → Cria seu proprio bot")
        sb.append("• @comparar <pergunta> → Compara 2 IAs lado a lado")
        return sb.toString()
    }

    fun extrairContextoDeBot(context: Context, entrada: String): Pair<BotEspecialista, String>? {
        val trim = entrada.trim()
        if (!trim.startsWith("@")) return null
        val primeiroToken = trim.substringBefore(" ").lowercase()
        val pergunta = trim.substringAfter(" ", "").trim()
        if (pergunta.isEmpty()) return null

        val bot = listarTodosBots(context).firstOrNull { it.handle.equals(primeiroToken, ignoreCase = true) }
            ?: return null
        return Pair(bot, pergunta)
    }

    suspend fun compararDoisModelosEmParalelo(
        context: Context,
        pergunta: String,
        chamarIaFn: suspend (systemPrompt: String, userPrompt: String) -> String
    ): String = coroutineScope {
        val p = pergunta.trim()
        if (p.isEmpty()) return@coroutineScope "Uso: @comparar <sua pergunta ou pedido>"

        val resp1 = async {
            chamarIaFn("Responda de forma direta, tecnica e objetiva em portugues do Brasil.", p)
        }
        val resp2 = async {
            chamarIaFn("Responda de forma criativa, detalhada e com exemplos praticos em portugues do Brasil.", p)
        }

        val r1 = resp1.await()
        val r2 = resp2.await()

        """
            COMPARACAO MULTI-PERSPECTIVA

            ABORDAGEM 1 (Direta & Tecnica):
            $r1

            ------------------------------
            ABORDAGEM 2 (Detalhada & Pratica):
            $r2
        """.trimIndent()
    }
}
