package com.seuprojeto.copilot

import android.content.Context

/**
 * Fonte única do ativo em foco no app.
 *
 * O Terminal, o motor de pensamentos e o ciclo vital não devem assumir BTC,
 * XAUUSD ou qualquer símbolo fixo: eles leem a seleção real feita pelo usuário
 * na aba MERCADO (copilot_setup_prefs/foco_ativo) e, como compatibilidade,
 * copilot_prefs/simbolo_ativo_mercado.
 */
object MercadoFoco {

    private const val PREFS_SETUP = "copilot_setup_prefs"
    private const val PREFS_GERAL = "copilot_prefs"

    fun simboloAtual(context: Context): String {
        val setup = context.getSharedPreferences(PREFS_SETUP, Context.MODE_PRIVATE)
            .getString("foco_ativo", "").orEmpty().trim()
        if (setup.isNotEmpty()) return setup
        return context.getSharedPreferences(PREFS_GERAL, Context.MODE_PRIVATE)
            .getString("simbolo_ativo_mercado", "").orEmpty().trim()
    }

    /** Mapeia menções naturais no texto para o símbolo real do universo do app. */
    fun simboloMencionado(texto: String): String? {
        val low = texto.lowercase()
        fun tem(vararg termos: String): Boolean = termos.any { termo ->
            Regex("\\b" + Regex.escape(termo) + "\\b").containsMatchIn(low)
        }
        return when {
            tem("xauusd", "xau", "ouro", "gold") -> "XAUUSD"
            tem("xagusd", "xag", "prata", "silver") -> "XAGUSD"
            tem("btcusd", "btc", "bitcoin") -> "BTCUSD"
            tem("ethusd", "eth", "ethereum") -> "ETHUSD"
            tem("bnbusd", "bnb", "binancecoin") -> "BNBUSD"
            tem("solusd", "solana") -> "SOLUSD"
            tem("xrpusd", "xrp", "ripple") -> "XRPUSD"
            tem("adausd", "cardano") -> "ADAUSD"
            tem("eurusd", "euro") -> "EURUSD"
            tem("gbpusd", "libra", "gbp") -> "GBPUSD"
            tem("usdjpy", "iene", "jpy") -> "USDJPY"
            tem("wti", "petroleo", "petróleo", "oil") -> "WTI"
            tem("brent") -> "Brent"
            tem("nas100", "nasdaq") -> "NAS100"
            tem("us30", "dow", "dowjones") -> "US30"
            tem("us500", "sp500", "s&p") -> "US500"
            else -> null
        }
    }

    fun formatarPreco(valor: Double): String {
        if (valor <= 0.0) return "—"
        return when {
            valor >= 100.0 -> String.format(java.util.Locale.US, "%,.2f", valor)
            valor >= 1.0 -> String.format(java.util.Locale.US, "%.4f", valor)
            else -> String.format(java.util.Locale.US, "%.6f", valor)
        }
    }

    fun formatarVariacao(pct: Double): String =
        (if (pct >= 0) "+" else "") + String.format(java.util.Locale.US, "%.2f", pct) + "%"
}
