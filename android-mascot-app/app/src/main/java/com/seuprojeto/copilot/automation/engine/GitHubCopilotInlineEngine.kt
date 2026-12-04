package com.seuprojeto.copilot.automation.engine

import android.content.Context
import com.seuprojeto.copilot.ui.design.ChartScriptAndDrawingEngine
import java.io.File

object GitHubCopilotInlineEngine {

    private val SUGESTOES_INLINE = mapOf(
        "vamos operar" to "Vamos analisar o ativo em foco no gráfico",
        "crie um" to "Crie um script Python para analisar tendência e volume",
        "olhe o" to "Olhe o tempo e clima da região agora",
        "concluir" to "Concluir tarefas e coletas na tela atual",
        "@workspace" to "@workspace revise os arquivos e sugira melhorias",
        "@market" to "@market trace suporte, resistência e simulação no gráfico",
        "@screen" to "@screen leia o que está aberto na tela e me ajude",
        "@terminal" to "@terminal corrija o último erro",
        "/explain" to "/explain ",
        "/fix" to "/fix ",
        "/tests" to "/tests "
    )

    fun sugerirComplementoInline(textoDigitado: String): String? {
        val limpo = textoDigitado.lowercase().trimStart()
        if (limpo.length < 4) return null
        val match = SUGESTOES_INLINE.entries.firstOrNull { (prefixo, completo) ->
            completo.lowercase().startsWith(limpo) && completo.length > textoDigitado.length
        }
        return match?.value
    }

    fun expandirContextoMencoes(context: Context, entradaUsuario: String, ultimoLogTerminal: String): String {
        var promptEnriquecido = entradaUsuario
        val workspaceDir = File(context.filesDir, "copilot_workspace")
        if (entradaUsuario.contains("@workspace", ignoreCase = true)) {
            val arquivos = workspaceDir.walkTopDown().filter { it.isFile }.map { "${it.name} (${it.length()}b)" }.take(20).joinToString(", ")
            promptEnriquecido += "\n[Contexto @workspace]: [$arquivos]."
        }
        if (entradaUsuario.contains("@market", ignoreCase = true)) {
            val setups = ChartScriptAndDrawingEngine.simulacoesOrdens.size
            val linhas = ChartScriptAndDrawingEngine.linhasTendencia.size
            val scripts = ChartScriptAndDrawingEngine.scriptsAplicados.map { it.nome }
            promptEnriquecido += "\n[Contexto @market]: $linhas linhas, $setups simulações, scripts=$scripts."
        }
        if (entradaUsuario.contains("@screen", ignoreCase = true)) {
            val textoTela = try {
                val cls = Class.forName("com.seuprojeto.copilot.data.memory.SafeReadingGuard")
                val field = cls.getDeclaredField("ultimoTextoValidoTela")
                (field.get(null) as? String)?.take(400).orEmpty()
            } catch (_: Exception) { "" }
            promptEnriquecido += "\n[Contexto @screen]: '$textoTela'."
        }
        if (entradaUsuario.contains("@terminal", ignoreCase = true)) {
            promptEnriquecido += "\n[Contexto @terminal]: '${ultimoLogTerminal.take(350)}'."
        }
        return promptEnriquecido
    }

    fun traduzirSlashCommandCopilot(cmd: String): String? {
        val low = cmd.trim()
        return when {
            low.startsWith("/explain") -> "Leia o arquivo '${low.removePrefix("/explain").trim()}' no workspace e explique de forma clara o que faz."
            low.startsWith("/fix") -> "Analise o arquivo '${low.removePrefix("/fix").trim()}' no workspace, corrija bugs/falhas e salve a versão corrigida."
            low.startsWith("/tests") -> "Leia o arquivo '${low.removePrefix("/tests").trim()}' e crie testes unitários completos para validar as funções."
            else -> null
        }
    }
}
