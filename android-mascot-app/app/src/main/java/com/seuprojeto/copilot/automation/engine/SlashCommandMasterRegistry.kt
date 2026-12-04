package com.seuprojeto.copilot.automation.engine

import android.content.Context
import com.seuprojeto.copilot.domain.rpg.RollerCoinStyleRackAndXpEngine
import com.seuprojeto.copilot.ui.design.ArenaLiveDimensionBackgroundView
import com.seuprojeto.copilot.ui.design.MascotCustomProfileAndPowerHub
import com.seuprojeto.copilot.ui.design.Mt5ProfitMarketSuiteBuilder
import com.seuprojeto.copilot.ui.design.TemaFundoArena
import java.io.File

data class DefinicaoComandoSlash(
    val comando: String,
    val categoria: String,
    val sintaxe: String,
    val descricaoReal: String
)

object SlashCommandMasterRegistry {

    val CATALOGO_COMPLETO = listOf(
        DefinicaoComandoSlash("/build", "Dev & IA", "/build <objetivo>", "Cria projeto multi-arquivo completo com agentes"),
        DefinicaoComandoSlash("/projeto", "Dev & IA", "/projeto <nome> <web|python|kotlin|mql5>", "Gera estrutura inicial de projeto no workspace"),
        DefinicaoComandoSlash("/editar", "Dev & IA", "/editar <arquivo> <instrucao>", "Cria ou modifica codigo em arquivo do projeto"),
        DefinicaoComandoSlash("/refatorar", "Dev & IA", "/refatorar <melhoria>", "Aplica refatoracao coordenada no projeto ativo"),
        DefinicaoComandoSlash("/ver", "Dev & IA", "/ver <arquivo>", "Exibe o codigo-fonte numerado linha por linha"),
        DefinicaoComandoSlash("/preview", "Dev & IA", "/preview", "Abre Live Preview (WebView) do index.html do projeto"),
        DefinicaoComandoSlash("/tree", "Dev & IA", "/tree", "Mostra arvore de arquivos do projeto ativo"),
        DefinicaoComandoSlash("/projetos", "Dev & IA", "/projetos", "Lista projetos do workspace"),
        DefinicaoComandoSlash("/cd", "Dev & IA", "/cd <nome>", "Alterna projeto ativo"),
        DefinicaoComandoSlash("/exportar", "Dev & IA", "/exportar", "Exporta projeto em ZIP para Downloads"),
        DefinicaoComandoSlash("/git", "Git & Deploy", "/git <status|log|commit|push>", "Versionamento e push via API REST GitHub"),
        DefinicaoComandoSlash("/deploy", "Git & Deploy", "/deploy <url_ou_repo>", "Dispara deploy (webhook ou GitHub Actions)"),
        DefinicaoComandoSlash("/key", "Git & Deploy", "/key <provedor> <chave>", "Salva chave de API (github, openrouter...)"),
        DefinicaoComandoSlash("/swarm", "Agentes IA", "/swarm <desafio>", "Conselho multi-agente (Arquiteto+Engenheiro+Auditor)"),
        DefinicaoComandoSlash("/ideias", "Agentes IA", "/ideias", "Sugestoes proativas com contexto atual"),
        DefinicaoComandoSlash("/limparmem", "Agentes IA", "/limparmem", "Reinicia memoria conversacional da sessao"),
        DefinicaoComandoSlash("/mercado", "Mercado", "/mercado <ATIVO>", "Ativa streaming do ativo e abre aba Mercado"),
        DefinicaoComandoSlash("/alerta", "Mercado", "/alerta <ATIVO> <PRECO>", "Cria alerta de preco na notificacao"),
        DefinicaoComandoSlash("/abrir", "Android", "/abrir <app_ou_config>", "Abre app instalado ou configuracoes"),
        DefinicaoComandoSlash("/lanterna", "Android", "/lanterna <on|off>", "Liga/desliga flash LED"),
        DefinicaoComandoSlash("/timer", "Android", "/timer <segundos>", "Cria temporizador no relogio"),
        DefinicaoComandoSlash("/alarme", "Android", "/alarme <HH:MM>", "Configura alarme no relogio"),
        DefinicaoComandoSlash("/aba", "Android", "/aba <nucleo|arena|terminal|mercado|ajustes>", "Navega para aba do app"),
        DefinicaoComandoSlash("/mascote", "Android", "/mascote <on|off>", "Ativa/oculta mascote flutuante"),
        DefinicaoComandoSlash("/fundo", "Android", "/fundo <3d|4d|5d|6d>", "Altera fundo da Arena"),
        DefinicaoComandoSlash("/limpar", "Android", "/limpar", "Limpa caches temporarios seguros"),
        DefinicaoComandoSlash("/status", "Android", "/status", "Telemetria (bateria, eco, rede, workspace)"),
        DefinicaoComandoSlash("/hash", "Utilitarios", "/hash <texto>", "SHA-256 offline"),
        DefinicaoComandoSlash("/base64", "Utilitarios", "/base64 <texto>", "Base64 offline"),
        DefinicaoComandoSlash("/json", "Utilitarios", "/json <json>", "Valida/formata JSON"),
        DefinicaoComandoSlash("/calc", "Utilitarios", "/calc <expressao>", "Calculadora offline simples"),
        DefinicaoComandoSlash("/rm", "Utilitarios", "/rm <arquivo>", "Remove arquivo do projeto ativo"),
        DefinicaoComandoSlash("/ajuda", "Utilitarios", "/ajuda [filtro]", "Lista comandos slash disponiveis")
    )

    suspend fun executarComandoSlash(
        context: Context,
        entradaRaw: String,
        onStatusProgresso: (String) -> Unit,
        chamarIa: suspend (systemPrompt: String, userPrompt: String) -> String
    ): String? {
        val cmd = entradaRaw.trim()
        if (!cmd.startsWith("/")) return null

        val token = cmd.substringBefore(" ").lowercase()
        val arg = cmd.substringAfter(" ", "").trim()

        if (token == "/" || token == "/ajuda" || token == "/help" || token == "/comandos") {
            return renderizarCatalogoSlash(arg)
        }

        if (token == "/status" || token == "/diag") {
            val perfil = MascotCustomProfileAndPowerHub.obterPerfilAtual(context)
            val hud = try { RollerCoinStyleRackAndXpEngine.obterEstadoHud(context) } catch (_: Exception) { null }
            val eco = try { AutonomousSelfHealingAndEcoGovernor.avaliarEstadoTermicoEBateria(context) } catch (_: Exception) { "N/D" }
            val online = try { OfflineResilienceAndLocalEngine.temInternetAtiva(context) } catch (_: Exception) { false }
            val proj = try { AutonomousAgenticWorkspaceEngine.obterProjetoAtual(context) } catch (_: Exception) { null }
            val arqs = proj?.walkTopDown()?.count { it.isFile } ?: 0
            val ativo = try { Mt5ProfitMarketSuiteBuilder.obterAtivoFocado(context).ifEmpty { "Nenhum" } } catch (_: Exception) { "N/D" }
            return buildString {
                appendLine("STATUS OPERACIONAL (${perfil.nome})")
                appendLine("- Rede: ${if (online) "ONLINE" else "OFFLINE"}")
                appendLine("- Energia/Eco: $eco")
                if (hud != null) appendLine("- Nivel ${hud.nivel} (${hud.xpAtualNoNivel}/${hud.xpMetaNivel} XP)")
                appendLine("- Workspace: ${proj?.name ?: "N/D"} ($arqs arquivos)")
                appendLine("- Mercado focado: $ativo")
            }.trim()
        }

        if (token == "/limparmem" || token == "/limpamem") {
            LivingAiBrainAndProactiveEngine.limparMemoriaSessao()
            return "Memoria conversacional da sessao reiniciada."
        }

        if (token == "/aba") {
            val alvo = arg.lowercase()
            val mapa = mapOf(
                "nucleo" to 0, "nucleo" to 0, "arena" to 1, "terminal" to 3, "mercado" to 2, "ajustes" to 4
            )
            val idx = mapa[alvo] ?: return "Uso: /aba <nucleo|arena|terminal|mercado|ajustes>"
            val intent = android.content.Intent(context, com.seuprojeto.copilot.MainActivity::class.java).apply {
                putExtra("abrir_aba_index", idx)
                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            context.startActivity(intent)
            return "Navegando para aba solicitada."
        }

        when (token) {
            "/abrir" -> return RealSystemActionExecutor.tentarExecutarAcaoReal(context, "abrir $arg")
            "/lanterna" -> {
                val ligar = arg.lowercase() in listOf("on", "1", "ligar", "sim", "true")
                return RealSystemActionExecutor.tentarExecutarAcaoReal(context, if (ligar) "ligar lanterna" else "desligar lanterna")
            }
            "/timer" -> return RealSystemActionExecutor.tentarExecutarAcaoReal(context, "timer $arg")
            "/alarme" -> return RealSystemActionExecutor.tentarExecutarAcaoReal(context, "alarme $arg")
            "/mercado" -> return RealSystemActionExecutor.tentarExecutarAcaoReal(context, "mercado ${arg.ifEmpty { "BTCUSD" }}")
            "/mascote" -> {
                val ligar = arg.lowercase() in listOf("on", "1", "ligar", "sim", "true")
                return RealSystemActionExecutor.tentarExecutarAcaoReal(context, if (ligar) "ligar mascote" else "desligar mascote")
            }
            "/fundo" -> {
                val tema = when {
                    arg.contains("6") -> TemaFundoArena.SINGULARIDADE_6D
                    arg.contains("5") -> TemaFundoArena.PORTAL_ASTRAL_5D
                    arg.contains("4") -> TemaFundoArena.GRADE_CYBER_4D
                    else -> TemaFundoArena.NEBULOSA_PS5
                }
                ArenaLiveDimensionBackgroundView.salvarTema(context, tema)
                return "Fundo da Arena alterado para: ${tema.nomeExato}."
            }
            "/limpar" -> return RealSystemActionExecutor.tentarExecutarAcaoReal(context, "limpar cache")
            "/calc" -> {
                if (arg.isBlank()) return "Uso: /calc (1450 * 0.15) + 85"
                return try {
                    val expr = arg.replace(",", ".").replace(" ", "")
                    val r = avaliarExpressaoSimples(expr)
                    if (r != null) "Resultado: $arg = ${if (r % 1.0 == 0.0) r.toLong().toString() else "%.6f".format(r).trimEnd('0').trimEnd('.')}" else "Uso: /calc 10+20*3"
                } catch (_: Exception) { "Nao foi possivel calcular. Uso: /calc 10+20*3" }
            }
            "/rm" -> {
                if (arg.isEmpty() || arg.contains("..")) return "Uso: /rm <caminho_arquivo_no_projeto>"
                val alvo = File(AutonomousAgenticWorkspaceEngine.obterProjetoAtual(context), arg)
                return if (alvo.exists() && alvo.isFile && alvo.delete()) "Arquivo removido: $arg" else "Arquivo '$arg' nao encontrado."
            }
        }

        // Runtime preview/swarm/hash/base64/json/run
        TerminalLocalRuntimeAndPreviewEngine.processarRuntimeESwarm(context, cmd, chamarIa)?.let { return it }

        // Workspace multi-arquivo
        AutonomousAgenticWorkspaceEngine.processarWorkspaceAutonomo(context, cmd, onStatusProgresso, chamarIa)?.let { return it }

        // Dev/git/deploy
        TerminalCodingAndGitDeployEngine.processarComandoDev(context, cmd) { sys, usr ->
            chamarIa(sys, usr)
        }?.let { return it }

        val parecidos = CATALOGO_COMPLETO.filter { it.comando.contains(token.removePrefix("/")) }
        return if (parecidos.isNotEmpty()) {
            "Comando '$token' nao reconhecido. Voce quis dizer:\n" +
                parecidos.joinToString("\n") { "  - ${it.sintaxe} — ${it.descricaoReal}" }
        } else {
            "Comando '$token' desconhecido. Digite '/ajuda' para listar comandos."
        }
    }

    private fun renderizarCatalogoSlash(filtroRaw: String): String {
        val filtro = filtroRaw.lowercase()
        val filtrados = if (filtro.isEmpty()) CATALOGO_COMPLETO else {
            CATALOGO_COMPLETO.filter {
                it.comando.contains(filtro) ||
                    it.categoria.lowercase().contains(filtro) ||
                    it.descricaoReal.lowercase().contains(filtro)
            }
        }
        if (filtrados.isEmpty()) return "Nenhum comando encontrado para '$filtroRaw'. Digite '/ajuda'."
        return buildString {
            appendLine("CENTRAL DE COMANDOS '/' (${filtrados.size}):")
            filtrados.groupBy { it.categoria }.forEach { (cat, lista) ->
                appendLine("\n[$cat]")
                lista.forEach { def ->
                    appendLine("  - ${def.sintaxe} -> ${def.descricaoReal}")
                }
            }
        }.trim()
    }

    private fun avaliarExpressaoSimples(expr: String): Double? {
        // Parser simples: suporta + - * / e parenteses
        return try {
            object {
                var i = 0
                fun peek() = expr.getOrNull(i)
                fun consume() = expr[i++]
                fun parseExpr(): Double {
                    var v = parseTerm()
                    while (peek() == '+' || peek() == '-') {
                        val op = consume()
                        val r = parseTerm()
                        v = if (op == '+') v + r else v - r
                    }
                    return v
                }
                fun parseTerm(): Double {
                    var v = parseFactor()
                    while (peek() == '*' || peek() == '/') {
                        val op = consume()
                        val r = parseFactor()
                        v = if (op == '*') v * r else v / r
                    }
                    return v
                }
                fun parseFactor(): Double {
                    if (peek() == '-') { consume(); return -parseFactor() }
                    if (peek() == '+') { consume(); return parseFactor() }
                    if (peek() == '(') {
                        consume(); val v = parseExpr(); if (peek() == ')') consume(); return v
                    }
                    val start = i
                    while (peek()?.isDigit() == true || peek() == '.') consume()
                    if (start == i) throw IllegalArgumentException("num")
                    return expr.substring(start, i).toDouble()
                }
            }.parseExpr()
        } catch (_: Exception) { null }
    }
}
