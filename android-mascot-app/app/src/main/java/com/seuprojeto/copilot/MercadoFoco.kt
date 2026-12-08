package com.seuprojeto.copilot

import android.content.Context
import java.text.Normalizer
import java.util.Locale

/**
 * Fonte única do ativo em foco no app (10/10).
 * Lê apenas a seleção real feita pelo usuário na aba MERCADO sem fallback fixo.
 */
object MercadoFoco {

    private const val PREFS_SETUP = "copilot_setup_prefs"
    private const val PREFS_GERAL = "copilot_prefs"

    fun simboloAtual(context: Context): String {
        val appCtx = context.applicationContext
        val setup = appCtx.getSharedPreferences(PREFS_SETUP, Context.MODE_PRIVATE)
            .getString("foco_ativo", "").orEmpty().trim()
        if (setup.isNotEmpty()) return setup
        return appCtx.getSharedPreferences(PREFS_GERAL, Context.MODE_PRIVATE)
            .getString("simbolo_ativo_mercado", "").orEmpty().trim()
    }

    /** Mapeia menções naturais no texto para o símbolo real do universo do app. */
    fun simboloMencionado(texto: String): String? {
        val low = Normalizer.normalize(texto.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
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
            tem("wti", "petroleo", "oil") -> "WTI"
            tem("brent") -> "Brent"
            tem("nas100", "nasdaq") -> "NAS100"
            tem("us30", "dow", "dowjones") -> "US30"
            tem("us500", "sp500", "s&p") -> "US500"
            else -> null
        }
    }

    fun formatarPreco(valor: Double): String {
        if (valor <= 0.0 || !valor.isFinite()) return "—"
        return when {
            valor >= 100.0 -> String.format(Locale.US, "%,.2f", valor)
            valor >= 1.0 -> String.format(Locale.US, "%.4f", valor)
            else -> String.format(Locale.US, "%.6f", valor)
        }
    }

    fun formatarVariacao(pct: Double): String {
        if (!pct.isFinite()) return "—"
        return (if (pct >= 0) "+" else "") + String.format(Locale.US, "%.2f", pct) + "%"
    }
}
