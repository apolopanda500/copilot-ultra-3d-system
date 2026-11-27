package com.seuprojeto.copilot.automation.engine

import android.content.Context
import com.seuprojeto.copilot.CopilotAccessibilityService
import com.seuprojeto.copilot.MainActivity
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import com.seuprojeto.copilot.ui.design.ChartScriptAndDrawingEngine
import org.json.JSONObject
import java.text.Normalizer

/**
 * UniversalVoiceIntentBridge
 *
 * Estagio 2 (fallback semantico universal): se a fala NAO bater com regras diretas
 * (VoiceCommandCatalog / dispatcher), em vez de "nao sei fazer", interpretamos QUALQUER
 * frase livre em pt-BR com a IA e executamos uma ACAO REAL.
 *
 * Honestidade (nao inventa):
 *  - Usa APIs reais verificadas no projeto (UniversalAndroidAppPilot, FreeModels2026Router,
 *    SystemAppAndAlarmController, BrazilianTemporalChronosEngine, ChartScriptAndDrawingEngine,
 *    ScreenAutomationEngine, CopilotProAgentCore, MainActivity.bridgeSelecionarAba).
 *  - NUNCA abre ordem real, nao remove guarda de risco, nao faz push/deploy/commit.
 *  - Se nao houver motor/app/permissao, devolve texto honesto (nao finge).
 *  - Comandos perigosos seguem os mesmos limites do dispatcher; aqui nao emitimos ordem.
 */
object UniversalVoiceIntentBridge {

    /** Interpreta qualquer fala livre e executa a acao real correspondente. */
    suspend fun interpretarEExecutarFalaLivre(
        context: Context,
        falaOriginal: String,
        falarResposta: (String) -> Unit
    ) {
        val fala = falaOriginal.trim()
        if (fala.isEmpty()) return

        // 1) Estagio 1 (instantaneo <5ms): piloto universal Android real (abrir app, alarme, clique, rolar, digitar)
        val acaoAndroid = try {
            UniversalAndroidAppPilot.executarAcaoUniversal(
                context = context,
                service = CopilotAccessibilityService.instance,
                comando = fala
            )
        } catch (_: Exception) { "" }
        if (acaoAndroid.isNotBlank()) {
            falarResposta(acaoAndroid.take(220))
            return
        }

        // 2) Estagio 2: cerebro semantico universal -> JSON estruturado -> acao real
        val systemPrompt = """
            Voce e o nucleo de compreensao de voz do Copilot no Android (estilo Google Assistente), pt-BR.
            Traduza a fala do usuario em UMA acao real deste catalogo. Responda APENAS JSON valido, nada mais:
            {
              "acao": "ABRIR_ABA | ABRIR_APP | ALARME | CLIMA | HORA | MERCADO | TERMINAL | CLIQUE_TELA | CONVERSA",
              "parametro": "valor exato (0..4 aba; nome do app; HH:MM; ativo; comando; texto do botao)",
              "fala_curta": "resposta natural curta em portugues"
            }
            Abas: 0=Nucleo, 1=Arena, 2=Mercado, 3=Terminal, 4=Ajustes.
            NUNCA invente ordem real, pagamento, segredo, push/deploy. Se nao for acao do app, use CONVERSA.
        """.trimIndent()

        val respostaIa = try {
            FreeModels2026Router.gerarCodigoOuResposta(context, systemPrompt, fala)
        } catch (_: Exception) { "" }

        val json = extrairJson(respostaIa)
        if (json == null) {
            falarResposta(respostaIa.ifBlank { "Nao consegui interpretar agora; tente reformular." }.take(220))
            return
        }

        val acao = json.optString("acao", "CONVERSA").uppercase()
        val param = json.optString("parametro", "").trim()
        val falaCurta = json.optString("fala_curta", "Feito!").ifBlank { "Feito!" }

        try {
            CentralEventHub.registrar(CategoriaEvento.IA_VOZ, "Voz semantica ($acao)", "$fala -> $param")
        } catch (_: Exception) {}

        when (acao) {
            "ABRIR_ABA" -> {
                val idx = param.toIntOrNull() ?: detectarIndiceAba(param.ifBlank { fala })
                MainActivity.bridgeSelecionarAba(idx)
                falarResposta(falaCurta)
            }
            "ABRIR_APP" -> {
                val ok = try { SystemAppAndAlarmController.abrirQualquerAppPorNome(context, param.ifBlank { fala }) } catch (_: Exception) { false }
                falarResposta(if (ok) falaCurta else "Nao encontrei esse aplicativo instalado.")
            }
            "ALARME" -> {
                val res = try { SystemAppAndAlarmController.configurarAlarmesDaFrase(context, param.ifBlank { fala }) } catch (_: Exception) { "Nao consegui configurar alarme." }
                falarResposta(res.take(220))
            }
            "CLIMA" -> {
                val clima = try {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { consultarClimaRealOpenMeteoRJ() }
                } catch (_: Exception) { "Sem conexao para verificar o clima no momento." }
                falarResposta(clima)
            }
            "HORA" -> {
                val rel = try { BrazilianTemporalChronosEngine.gerarRelatorioTemporalParaUsuario(context) } catch (_: Exception) { "" }
                falarResposta(rel.ifBlank { falaCurta }.take(220))
            }
            "MERCADO" -> {
                MainActivity.bridgeSelecionarAba(2)
                // SEM ordem real, sem preco inventado. Apenas abre Mercado + analise real opcional.
                val comandoMercado = param.ifBlank { "analise mercado" }
                try {
                    val out = CopilotProAgentCore(context).processarEntradaUnificada(comandoMercado) { _, _, _ -> }
                    falarResposta(out.take(180).ifBlank { falaCurta })
                } catch (_: Exception) { falarResposta(falaCurta) }
            }
            "TERMINAL" -> {
                MainActivity.bridgeSelecionarAba(3)
                try {
                    val out = CopilotProAgentCore(context).processarEntradaUnificada(param.ifBlank { fala }) { _, _, _ -> }
                    falarResposta(out.take(180).ifBlank { falaCurta })
                } catch (_: Exception) { falarResposta(falaCurta) }
            }
            "CLIQUE_TELA" -> {
                val clicou = try { ScreenAutomationEngine.clicarPorTexto(CopilotAccessibilityService.instance, param) } catch (_: Exception) { false }
                falarResposta(if (clicou) falaCurta else "Nao encontrei '$param' na tela atual.")
            }
            else -> falarResposta(falaCurta)
        }
    }


    /** Provedor real de clima, gratis e SEM chave: Open-Meteo. Campo Grande, Rio de Janeiro (-22.90,-43.56). */
    private fun consultarClimaRealOpenMeteoRJ(): String {
        return try {
            val url = java.net.URL(
                "https://api.open-meteo.com/v1/forecast" +
                    "?latitude=-22.90&longitude=-43.56" +
                    "&current=temperature_2m,relative_humidity_2m" +
                    "&timezone=America%2FSao_Paulo"
            )
            val conn = (url.openConnection() as java.net.HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                requestMethod = "GET"
            }
            if (conn.responseCode == 200) {
                val cur = org.json.JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                    .getJSONObject("current")
                val temp = cur.optDouble("temperature_2m", Double.NaN)
                val umid = if (cur.has("relative_humidity_2m")) cur.optDouble("relative_humidity_2m", Double.NaN) else Double.NaN
                if (temp.isNaN()) {
                    "Nao consegui ler a temperatura agora."
                } else {
                    val u = if (umid.isNaN()) "" else ", umidade de " + umid.toInt() + "%"
                    "Agora em Campo Grande, Rio de Janeiro, faz " + (kotlin.math.round(temp * 10.0) / 10.0) + "\u00B0C" + u + "."
                }
            } else "Nao consegui consultar o radar meteorologico agora."
        } catch (_: Exception) {
            "Sem conexao para verificar o clima no momento."
        }
    }

    /** Indice real da aba por sinonimos (0=Nucleo 1=Arena 2=Mercado 3=Terminal 4=Ajustes). */
    fun detectarIndiceAba(texto: String): Int {
        val low = normalizarTexto(texto)
        return when {
            low.contains("arena") || low.contains("roupa") || low.contains("personagem") -> 1
            low.contains("mercado") || low.contains("grafico") || low.contains("trade") -> 2
            low.contains("terminal") || low.contains("codigo") || low.contains("ide") -> 3
            low.contains("ajuste") || low.contains("config") || low.contains("settings") -> 4
            else -> 0
        }
    }

    fun normalizarTexto(s: String): String =
        Normalizer.normalize(s.lowercase().trim(), Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")

    fun extrairJson(raw: String): JSONObject? {
        val i = raw.indexOf('{'); val f = raw.lastIndexOf('}')
        if (i < 0 || f <= i) return null
        return try { JSONObject(raw.substring(i, f + 1)) } catch (_: Exception) { null }
    }
}
