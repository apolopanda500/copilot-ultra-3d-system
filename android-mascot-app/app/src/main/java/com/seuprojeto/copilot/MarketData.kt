/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Cotações REAIS de mercado)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 * Fontes públicas, sem chave, dados reais de mercado:
 *  - Cripto  : Binance ticker/24hr  (tempo real, inclui variação %)
 *  - FX/Com/Índices : Yahoo Finance v8/finance/chart (preço + fechamento anterior)
 * ============================================================================
 */

package com.seuprojeto.copilot

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object MarketData {

    data class Quote(val nome: String, val preco: Double, val variacaoPct: Double)

    /** nome exibido -> símbolo do Yahoo (se null, usa Binance) */
    val UNIVERSO = linkedMapOf(
        "FOREX" to listOf(
            "EURUSD" to "EURUSD=X", "GBPUSD" to "GBPUSD=X", "USDJPY" to "USDJPY=X",
            "USDCHF" to "USDCHF=X", "USDCAD" to "USDCAD=X", "AUDUSD" to "AUDUSD=X",
            "NZDUSD" to "NZDUSD=X", "EURGBP" to "EURGBP=X"
        ),
        "COMODITIES" to listOf(
            "XAUUSD" to "GC=F", "XAGUSD" to "SI=F", "WTI" to "CL=F",
            "Brent" to "BZ=F", "NatGas" to "NG=F", "Soja" to "ZS=F"
        ),
        "ÍNDICES" to listOf(
            "US30" to "^DJI", "NAS100" to "^NDX", "US500" to "^GSPC",
            "GER40" to "^GDAXI", "UK100" to "^FTSE", "JPN225" to "^N225"
        ),
        "CRIPTO" to listOf(
            "BTCUSD" to "BTC-USD", "ETHUSD" to "ETH-USD", "BNBUSD" to "BNB-USD",
            "XRPUSD" to "XRP-USD", "SOLUSD" to "SOL-USD", "ADAUSD" to "ADA-USD"
        )
    )

    /** nome exibido -> símbolo Binance (para variação % real em cripto) */
    private val BINANCE = mapOf(
        "BTCUSD" to "BTCUSDT", "ETHUSD" to "ETHUSDT", "BNBUSD" to "BNBUSDT",
        "XRPUSD" to "XRPUSDT", "SOLUSD" to "SOLUSDT", "ADAUSD" to "ADAUSDT"
    )

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    // Cache simples para reduzir latência/requisições repetidas (UI + análise)
    private data class CacheEntry<T>(val ts: Long, val valor: T)
    private val quotesCacheLock = Any()
    @Volatile private var quotesCache: CacheEntry<Map<String, Quote>>? = null
    private val candlesCache = java.util.concurrent.ConcurrentHashMap<String, CacheEntry<Candles>>()
    private val calendarioCacheLock = Any()
    @Volatile private var calendarioCache: CacheEntry<List<CalendarioEvento>>? = null
    private val noticiasCacheLock = Any()
    @Volatile private var noticiasCache: CacheEntry<List<Noticia>>? = null

    private const val QUOTES_TTL_MS = 15_000L
    private const val CANDLES_TTL_MS = 60_000L
    private const val CALENDARIO_TTL_MS = 10 * 60_000L
    private const val NOTICIAS_TTL_MS = 5 * 60_000L

    fun limparCacheMercado() {
        synchronized(quotesCacheLock) { quotesCache = null }
        candlesCache.clear()
        synchronized(calendarioCacheLock) { calendarioCache = null }
        synchronized(noticiasCacheLock) { noticiasCache = null }
    }

    private fun yahooChart(symbol: String, range: String): JSONObject? {
        val url = "https://query1.finance.yahoo.com/v8/finance/chart/${java.net.URLEncoder.encode(symbol, "UTF-8")}?range=$range&interval=1d"
        return try {
            client.newCall(
                Request.Builder().url(url).get()
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36")
                    .build()
            ).execute().use { res ->
                if (!res.isSuccessful) null else JSONObject(res.body?.string().orEmpty())
            }
        } catch (_: Exception) { null }
    }

    /** Cotação real via Yahoo (preço atual vs. fechamento anterior). */
    private fun yahooQuote(symbol: String): Quote? {
        val json = yahooChart(symbol, "2d") ?: return null
        return try {
            val result = json.optJSONObject("chart")?.optJSONArray("result")?.optJSONObject(0) ?: return null
            val meta = result.optJSONObject("meta") ?: return null
            val preco = meta.optDouble("regularMarketPrice", Double.NaN)
            var anterior = meta.optDouble("chartPreviousClose", Double.NaN)
            if (anterior.isNaN() || anterior <= 0.0) {
                anterior = result.optJSONObject("indicators")?.optJSONArray("quote")?.optJSONObject(0)
                    ?.optJSONArray("close")?.let { arr ->
                        if (arr.length() >= 2) arr.optDouble(arr.length() - 2, Double.NaN) else Double.NaN
                    } ?: Double.NaN
            }
            if (preco.isNaN()) return null
            val varPct = if (!anterior.isNaN() && anterior > 0) (preco - anterior) / anterior * 100.0 else 0.0
            Quote(symbol, preco, varPct)
        } catch (_: Exception) { null }
    }

    /** Cotações cripto em tempo real via Binance (lastPrice + priceChangePercent). */
    private fun binanceQuotes(): Map<String, Quote> {
        val out = mutableMapOf<String, Quote>()
        return try {
            val symbols = BINANCE.values.joinToString(",") { "\"$it\"" }
            val url = "https://api.binance.com/api/v3/ticker/24hr?symbols=[$symbols]"
            client.newCall(Request.Builder().url(url).get().build()).execute().use { res ->
                if (!res.isSuccessful) return emptyMap()
                val arr = org.json.JSONArray(res.body?.string().orEmpty())
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val sym = o.optString("symbol")
                    val display = BINANCE.entries.firstOrNull { it.value == sym }?.key ?: continue
                    out[display] = Quote(display, o.optDouble("lastPrice", 0.0), o.optDouble("priceChangePercent", 0.0))
                }
            }
            out
        } catch (_: Exception) { out }
    }

    private val pool = java.util.concurrent.Executors.newFixedThreadPool(10)

    /** Busca TODAS as cotações reais (FX/commodities/índices via Yahoo; cripto via Binance), em paralelo. */
    fun fetchQuotes(force: Boolean = false): Map<String, Quote> {
        val agora = System.currentTimeMillis()
        if (!force) {
            val cached = synchronized(quotesCacheLock) { quotesCache }
            if (cached != null && agora - cached.ts < QUOTES_TTL_MS && cached.valor.isNotEmpty()) {
                return cached.valor
            }
        }
        val tarefas = mutableListOf<Pair<String, java.util.concurrent.Future<Quote?>>>()
        for ((grupo, assets) in UNIVERSO) {
            if (grupo == "CRIPTO") continue
            for ((display, yahooSymbol) in assets) {
                tarefas.add(display to pool.submit<Quote?> { yahooQuote(yahooSymbol)?.copy(nome = display) })
            }
        }
        val quotes = mutableMapOf<String, Quote>()
        for ((display, future) in tarefas) {
            try { future.get(12, TimeUnit.SECONDS)?.let { quotes[display] = it } } catch (_: Exception) {}
        }
        quotes.putAll(binanceQuotes())
        if (quotes.isNotEmpty()) {
            synchronized(quotesCacheLock) { quotesCache = CacheEntry(agora, quotes) }
        }
        return quotes
    }

    data class Candles(
        val open: List<Double>,
        val high: List<Double>,
        val low: List<Double>,
        val close: List<Double>,
        val volume: List<Double> = emptyList() // opcional (Yahoo pode não retornar)
    )

    /**
     * Velas REAIS diárias (OHLC + volume) via Yahoo Finance. range: "1mo","3mo","6mo"
     *
     * CORREÇÃO: as colunas são alinhadas pelo ÍNDICE original. Antes cada coluna filtrava
     * NaN isoladamente, o que dessincronizava O/H/L/C (vela errada) e podia gerar listas de
     * tamanhos diferentes (IndexOutOfBounds no gráfico).
     */
    fun fetchCandles(displaySymbol: String, range: String = "3mo", force: Boolean = false): Candles {
        val key = "$displaySymbol|$range"
        val agora = System.currentTimeMillis()
        if (!force) {
            val cached = candlesCache[key]
            if (cached != null && agora - cached.ts < CANDLES_TTL_MS && cached.valor.close.isNotEmpty()) {
                return cached.valor
            }
        }
        val vazio = Candles(emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        val yahooSymbol = UNIVERSO.values.flatten().firstOrNull { it.first == displaySymbol }?.second
            ?: return vazio
        val json = yahooChart(yahooSymbol, range) ?: return vazio
        return try {
            val result = json.optJSONObject("chart")?.optJSONArray("result")?.optJSONObject(0) ?: return vazio
            val quote = result.optJSONObject("indicators")?.optJSONArray("quote")?.optJSONObject(0) ?: return vazio
            fun arr(key: String) = quote.optJSONArray(key)

            val aOpen = arr("open"); val aHigh = arr("high")
            val aLow = arr("low");   val aClose = arr("close")
            val aVol = arr("volume")
            if (aOpen == null || aHigh == null || aLow == null || aClose == null) return vazio

            val n = minOf(aOpen.length(), aHigh.length(), aLow.length(), aClose.length())
            val opens = mutableListOf<Double>(); val highs = mutableListOf<Double>()
            val lows = mutableListOf<Double>();  val closes = mutableListOf<Double>()
            val volumes = mutableListOf<Double>()
            for (i in 0 until n) {
                val o = aOpen.optDouble(i, Double.NaN)
                val h = aHigh.optDouble(i, Double.NaN)
                val l = aLow.optDouble(i, Double.NaN)
                val c = aClose.optDouble(i, Double.NaN)
                // Só mantém a vela se OHLC completo — índices sempre alinhados entre si
                if (o.isNaN() || h.isNaN() || l.isNaN() || c.isNaN()) continue
                opens += o; highs += h; lows += l; closes += c
                volumes += aVol?.optDouble(i, 0.0)?.takeIf { !it.isNaN() && it > 0 } ?: 0.0
            }
            val resultCandles = Candles(opens, highs, lows, closes, volumes)
            if (resultCandles.close.isNotEmpty()) candlesCache[key] = CacheEntry(agora, resultCandles)
            resultCandles
        } catch (_: Exception) { vazio }
    }

    // ============ CALENDÁRIO ECONÔMICO (ForexFactory XML - real) ============
    data class CalendarioEvento(
        val titulo: String, val pais: String, val data: String, val hora: String,
        val impacto: String, val previsao: String, val anterior: String
    )

    /** Calendário econômico real desta semana (feed oficial ForexFactory). */
    fun fetchCalendario(force: Boolean = false): List<CalendarioEvento> {
        val agora = System.currentTimeMillis()
        if (!force) {
            val cached = synchronized(calendarioCacheLock) { calendarioCache }
            if (cached != null && agora - cached.ts < CALENDARIO_TTL_MS && cached.valor.isNotEmpty()) return cached.valor
        }
        val out = try {
            val req = Request.Builder().url("https://nfs.faireconomy.media/ff_calendar_thisweek.xml")
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 13)").get().build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return emptyList()
                val bytes = res.body?.bytes() ?: return emptyList()
                val xml = String(bytes, charset("windows-1252"))
                val eventos = mutableListOf<CalendarioEvento>()
                val regex = Regex("<event>(.*?)</event>", RegexOption.DOT_MATCHES_ALL)
                for (m in regex.findAll(xml)) {
                    fun tag(nome: String): String {
                        val r = Regex("<$nome>(?:<!\\[CDATA\\[)?(.*?)(?:\\]\\]>)?</$nome>", RegexOption.DOT_MATCHES_ALL)
                        return r.find(m.value)?.groupValues?.get(1)?.trim() ?: ""
                    }
                    eventos.add(CalendarioEvento(
                        titulo = tag("title"), pais = tag("country"), data = tag("date"),
                        hora = tag("time"), impacto = tag("impact"),
                        previsao = tag("forecast"), anterior = tag("previous")
                    ))
                }
                eventos
            }
        } catch (_: Exception) { emptyList() }
        if (out.isNotEmpty()) synchronized(calendarioCacheLock) { calendarioCache = CacheEntry(agora, out) }
        return out
    }

    // ============ NOTÍCIAS DO MERCADO (Google News RSS - real) ============
    data class Noticia(val titulo: String, val fonte: String, val link: String, val publicado: String)

    /** Notícias reais de mercado financeiro (Google News RSS em português). */
    fun fetchNoticias(force: Boolean = false): List<Noticia> {
        val agora = System.currentTimeMillis()
        if (!force) {
            val cached = synchronized(noticiasCacheLock) { noticiasCache }
            if (cached != null && agora - cached.ts < NOTICIAS_TTL_MS && cached.valor.isNotEmpty()) return cached.valor
        }
        val out = try {
            val q = java.net.URLEncoder.encode("mercado financeiro OR ouro OR bitcoin OR S&P 500 OR dólar", "UTF-8")
            val req = Request.Builder().url("https://news.google.com/rss/search?q=$q&hl=pt-BR&gl=BR&ceid=BR:pt-419")
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 13)").get().build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return emptyList()
                val xml = res.body?.string().orEmpty()
                val itens = mutableListOf<Noticia>()
                val itemRegex = Regex("<item>(.*?)</item>", RegexOption.DOT_MATCHES_ALL)
                for (m in itemRegex.findAll(xml)) {
                    fun tag(nome: String): String {
                        val r = Regex("<$nome>(?:<!\\[CDATA\\[)?(.*?)(?:\\]\\]>)?</$nome>", RegexOption.DOT_MATCHES_ALL)
                        return r.find(m.value)?.groupValues?.get(1)?.trim()
                            ?.replace("&amp;", "&")?.replace("&lt;", "<")?.replace("&gt;", ">")
                            ?.replace("&quot;", "\"")?.replace("&#39;", "'") ?: ""
                    }
                    val titulo = tag("title")
                    // Google News: título vem como "manchete - Fonte"
                    val fonte = titulo.substringAfterLast(" - ", "").trim()
                    val manchete = if (fonte.isNotEmpty()) titulo.substringBeforeLast(" - ").trim() else titulo
                    itens.add(Noticia(manchete, fonte, tag("link"), tag("pubDate")))
                }
                itens
            }
        } catch (_: Exception) { emptyList() }
        if (out.isNotEmpty()) synchronized(noticiasCacheLock) { noticiasCache = CacheEntry(agora, out) }
        return out
    }
}
