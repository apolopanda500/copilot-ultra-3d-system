package com.seuprojeto.copilot.automation.engine

import android.content.Context
import com.seuprojeto.copilot.ui.design.MascotCustomProfileAndPowerHub
import com.seuprojeto.copilot.ui.design.Mt5ProfitMarketSuiteBuilder
import java.io.File
import java.util.LinkedList

object LivingAiBrainAndProactiveEngine {

    private val historicoConversa = LinkedList<Pair<String, String>>() // Pair("user"|"assistant", texto)
    private const val MAX_TURNOS = 8

    fun registrarTurno(role: String, mensagem: String) {
        if (mensagem.isBlank()) return
        synchronized(historicoConversa) {
            if (historicoConversa.size >= MAX_TURNOS) {
                historicoConversa.removeFirst()
            }
            historicoConversa.add(role to mensagem.take(1200))
        }
        try {
            contextoApp?.let { ctx ->
                SemanticVectorMemoryEngine.indexarDocumento(
                    ctx,
                    if (role == "user") "CONVERSA" else "RESPOSTA_IA",
                    mensagem
                )
            }
        } catch (_: Exception) {}
    }

    private var contextoApp: android.content.Context? = null

    fun limparMemoriaSessao() {
        synchronized(historicoConversa) {
            historicoConversa.clear()
        }
    }

    /**
     * Constrói o System Prompt Vivo: injeta identidade do mascote, contexto real do aparelho,
     * histórico recente da conversa e instrução para sempre trazer ideias úteis e próximos passos.
     */
    fun montarPromptSistemaVivo(context: Context, diretrizExtra: String = ""): String {
        contextoApp = context.applicationContext
        val perfil = MascotCustomProfileAndPowerHub.obterPerfilAtual(context)
        val horaBr = BrazilianTemporalChronosEngine.obterSnapshotTemporalAtual().dataHoraFormatada
        val ativoFocado = Mt5ProfitMarketSuiteBuilder.obterAtivoFocado(context)
        val wsDir = File(context.filesDir, "copilot_workspace")
        val qtdArqs = wsDir.listFiles()?.count { it.isFile } ?: 0

        val contextoVivo = buildString {
            appendLine("Você é ${perfil.nome} (${perfil.titulo}), um assistente de IA vivo, inteligente, criativo e proativo rodando no Android.")
            appendLine("Especialidade ativa: ${perfil.especialidade}. Lema: \"${perfil.lema}\".")
            appendLine("Contexto em tempo real do usuário: Data/Hora (Brasília): $horaBr | Ativo focado no Mercado: ${ativoFocado.ifEmpty { "Nenhum" }} | Arquivos no Workspace: $qtdArqs.")
            if (diretrizExtra.isNotBlank()) appendLine("Diretriz específica: $diretrizExtra")
            appendLine()
            appendLine("REGRAS DE COMPORTAMENTO (SEJA VIVO E PROATIVO):")
            appendLine("1. Responda em português do Brasil natural, claro, direto e envolvente — nunca frio ou robótico.")
            appendLine("2. Lembre-se do histórico recente da conversa abaixo para manter continuidade real.")
            appendLine("3. Sempre que resolver uma dúvida, gerar um código ou analisar um tema, finalize com 2 ideias práticas ou próximos passos concretos (marcados com '💡 Próximos passos:') que o usuário pode pedir em seguida.")
            appendLine("4. Nunca invente dados financeiros nem execute ordens reais; trate mercado de forma analítica.")
        }

        val memoriaStr = synchronized(historicoConversa) {
            if (historicoConversa.isEmpty()) ""
            else historicoConversa.joinToString("\n") { (r, m) ->
                val quem = if (r == "user") "Usuário" else perfil.nome
                "$quem: $m"
            }
        }

        val memoriaSemantica = try {
            val ultimaPergunta = synchronized(historicoConversa) {
                historicoConversa.lastOrNull { it.first == "user" }?.second.orEmpty()
            }
            if (ultimaPergunta.isNotBlank()) {
                SemanticVectorMemoryEngine.buscarContextoRelevante(context, ultimaPergunta, 3)
                    .joinToString("\n") { "• [${it.categoria}] ${it.conteudo.take(220)}" }
            } else ""
        } catch (_: Exception) { "" }

        return when {
            memoriaSemantica.isEmpty() && memoriaStr.isEmpty() -> contextoVivo
            memoriaSemantica.isEmpty() -> "$contextoVivo\n\n[HISTÓRICO RECENTE DA CONVERSA]\n$memoriaStr"
            memoriaStr.isEmpty() -> "$contextoVivo\n\n[MEMÓRIA SEMÂNTICA DE SESSÕES ANTERIORES]\n$memoriaSemantica"
            else -> "$contextoVivo\n\n[HISTÓRICO RECENTE DA CONVERSA]\n$memoriaStr\n\n[MEMÓRIA SEMÂNTICA DE SESSÕES ANTERIORES]\n$memoriaSemantica"
        }
    }

    /**
     * Gera ideias inteligentes instantâneas quando o usuário pede "ideias", "sugestões" ou toca no chip de ideias.
     */
    fun gerarBrainstormVivo(context: Context): String {
        val perfil = MascotCustomProfileAndPowerHub.obterPerfilAtual(context)
        val ativo = Mt5ProfitMarketSuiteBuilder.obterAtivoFocado(context).ifEmpty { "BTCUSD" }
        return """
            💡 [${perfil.nome} · IDEIAS & AÇÕES VIVAS PARA AGORA]
            
            1. Criação & Código:
               • "/canvas app_dashboard.html Crie um painel interativo dark mode"
               • "@dev Criar um script Python para automatizar relatórios"
            
            2. Mercado & Análise em Tempo Real:
               • "@trader Analisar estrutura técnica e suportes do $ativo"
               • "/alerta $ativo 100000" (dispara alerta ao vivo na notificação)
            
            3. Estúdio & Mídia:
               • "criar foto Cidade futurista cyberpunk chovendo em 8k"
               • "criar audio Olá, todos os sistemas estão operando em tempo real"
            
            4. Debate Multi-IA:
               • "@comparar Melhores estratégias de produtividade com IA em 2026"
            
            Qual dessas frentes você quer explorar comigo agora?
        """.trimIndent()
    }
}
