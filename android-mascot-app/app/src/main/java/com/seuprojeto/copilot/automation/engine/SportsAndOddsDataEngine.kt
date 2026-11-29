package com.seuprojeto.copilot.automation.engine

import android.content.Context
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object SportsAndOddsDataEngine {

    suspend fun consultarEsportesAoVivo(context: Context, consultaRaw: String): String = withContext(Dispatchers.IO) {
        val low = consultaRaw.lowercase().trim()

        val (ligaSlug, nomeLiga) = when {
            low.contains("nba") || low.contains("basquete") -> "basketball/nba" to "NBA (Basquete)"
            low.contains("champions") || low.contains("uefa") -> "soccer/uefa.champions" to "UEFA Champions League"
            low.contains("premier") || low.contains("ingles") -> "soccer/eng.1" to "Premier League"
            low.contains("libertadores") -> "soccer/conmebol.libertadores" to "CONMEBOL Libertadores"
            else -> "soccer/bra.1" to "Campeonato Brasileiro Série A"
        }

        val sb = StringBuilder("⚽ [ESPORTES AO VIVO · $nomeLiga]\n")
        var encontrouJogos = false

        try {
            val url = URL("https://site.api.espn.com/apis/site/v2/sports/$ligaSlug/scoreboard")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                setRequestProperty("User-Agent", "CopilotUltra3D/12.2")
                connectTimeout = 10_000
                readTimeout = 12_000
            }

            if (conn.responseCode == 200) {
                val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                val events = json.optJSONArray("events")
                if (events != null && events.length() > 0) {
                    for (i in 0 until events.length().coerceAtMost(10)) {
                        val ev = events.optJSONObject(i) ?: continue
                        val nomeJogo = ev.optString("shortName", ev.optString("name", ""))
                        val statusObj = ev.optJSONObject("status")?.optJSONObject("type")
                        val estado = statusObj?.optString("shortDetail", "") ?: ""

                        val comp = ev.optJSONArray("competitions")?.optJSONObject(0)
                        val competitors = comp?.optJSONArray("competitors")
                        val timeCasa = competitors?.optJSONObject(0)?.optJSONObject("team")?.optString("abbreviation", "") ?: ""
                        val placarCasa = competitors?.optJSONObject(0)?.optString("score", "0") ?: "0"
                        val timeFora = competitors?.optJSONObject(1)?.optJSONObject("team")?.optString("abbreviation", "") ?: ""
                        val placarFora = competitors?.optJSONObject(1)?.optString("score", "0") ?: "0"

                        if (timeCasa.isNotBlank() && timeFora.isNotBlank()) {
                            sb.appendLine("• $timeCasa $placarCasa x $placarFora $timeFora  ($estado)")
                        } else if (nomeJogo.isNotBlank()) {
                            sb.appendLine("• $nomeJogo  ($estado)")
                        }
                        encontrouJogos = true
                    }
                }
            }
        } catch (_: Exception) {}

        if (!encontrouJogos) {
            sb.appendLine("ℹ️ Nenhum jogo programado neste momento para $nomeLiga.")
        }

        val sp = context.getSharedPreferences("copilot_free_models_2026", Context.MODE_PRIVATE)
        val oddsKey = sp.getString("key_odds", "")?.trim() ?: ""
        if (oddsKey.isNotBlank() && (low.contains("odds") || low.contains("cotac") || low.contains("cotaç") || low.contains("bet"))) {
            val sportOddsKey = if (ligaSlug.contains("nba")) "basketball_nba" else "soccer_brazil_campeonato"
            val oddsTexto = buscarOddsReais(oddsKey, sportOddsKey)
            if (oddsTexto.isNotBlank()) {
                sb.appendLine("\n📊 [COTAÇÕES INFORMATIVAS · THE ODDS API]")
                sb.append(oddsTexto)
            }
        } else if (low.contains("odds") || low.contains("bet")) {
            sb.appendLine("\n💡 Dica: Para ver cotações (1X2) ao vivo, cadastre uma chave gratuita de the-odds-api.com com: /key odds SUA_CHAVE")
        }

        sb.append("\n\n🛡️ Dados puramente informativos e estatísticos (sem execução de apostas).")
        CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Consulta Esportes", nomeLiga)
        return@withContext sb.toString().trim()
    }

    private fun buscarOddsReais(apiKey: String, sportKey: String): String {
        return try {
            val url = URL("https://api.the-odds-api.com/v4/sports/$sportKey/odds/?regions=us,eu,br&markets=h2h&oddsFormat=decimal&apiKey=$apiKey")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 12_000
            }
            if (conn.responseCode != 200) return ""
            val arr = org.json.JSONArray(conn.inputStream.bufferedReader().use { it.readText() })
            val out = StringBuilder()
            for (i in 0 until arr.length().coerceAtMost(5)) {
                val game = arr.optJSONObject(i) ?: continue
                val home = game.optString("home_team", "")
                val away = game.optString("away_team", "")
                val book = game.optJSONArray("bookmakers")?.optJSONObject(0)
                val outcomes = book?.optJSONArray("markets")?.optJSONObject(0)?.optJSONArray("outcomes")
                if (outcomes != null && outcomes.length() >= 2) {
                    val listaOdds = (0 until outcomes.length()).joinToString(" | ") { idx ->
                        val o = outcomes.getJSONObject(idx)
                        "${o.optString("name")}: ${o.optDouble("price")}"
                    }
                    out.appendLine("• $home vs $away → $listaOdds")
                }
            }
            out.toString().trim()
        } catch (_: Exception) {
            ""
        }
    }
}
