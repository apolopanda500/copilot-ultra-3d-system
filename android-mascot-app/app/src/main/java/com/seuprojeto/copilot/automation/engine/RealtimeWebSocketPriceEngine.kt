package com.seuprojeto.copilot.automation.engine

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Streaming de preço em tempo real (tick a tick) para cripto via WebSocket público da Binance.
 *
 * Motor primário do gráfico:
 *  - Sem polling: cada negociação (@trade) chega por push e atualiza a linha de preço na hora.
 *  - Rotação de hosts espelhos (stream.binance.com / data-stream.binance.vision).
 *  - Reconexão automática com backoff + watchdog de silêncio.
 *  - Para ativos que não são cripto o engine simplesmente não conecta (o app usa o fallback de quotes).
 */
object RealtimeWebSocketPriceEngine {

    /** Hosts espelho — se um cair/for bloqueado, tenta o próximo. */
    private val hosts = listOf(
        "wss://stream.binance.com:9443",
        "wss://stream.binance.com:443",
        "wss://data-stream.binance.vision"
    )

    private val handler = Handler(Looper.getMainLooper())
    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.MILLISECONDS) // conexão de streaming (sem timeout de leitura)
            .pingInterval(15, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    @Volatile private var rodando = false
    @Volatile private var conectado = false
    @Volatile private var simboloApp: String? = null
    @Volatile private var binSymbol: String? = null
    private var webSocket: WebSocket? = null
    private var hostIdx = 0
    private var tentativas = 0
    private var ultimoEmitMs = 0L
    @Volatile private var ultimoMsgMs = 0L
    @Volatile private var ultimoPreco = 0.0

    /** Listener: (símbolo do app, preço). Chamado na thread principal. */
    @Volatile private var onPreco: ((String, Double) -> Unit)? = null

    fun definirListener(listener: ((String, Double) -> Unit)?) {
        onPreco = listener
    }

    /** Bases cripto conhecidas (evita tentar WebSocket de ativo inválido). */
    private val basesCripto = setOf(
        "BTC","ETH","BNB","XRP","SOL","ADA","DOGE","AVAX","DOT","LINK","LTC","TRX",
        "MATIC","POL","SHIB","ATOM","ETC","XLM","BCH","FIL","APT","ARB","OP","NEAR",
        "INJ","SUI","TON","PEPE","WIF","SEI","TIA","RNDR","GALA","SAND","MANA","AXS",
        "FTM","HBAR","VET","ALGO","EOS","EGLD","THETA","AAVE","UNI","MKR","GRT","IMX",
        "FLOW","CHZ","CRV","SNX","COMP","LDO","STX","KAS","AR","WLD","JUP","PYTH",
        "ENA","ONDO","FET","RENDER","TAO","JTO","STRK","MANTA","BLUR","ORDI","1000SATS"
    )

    private val watchdog = object : Runnable {
        override fun run() {
            if (!rodando) return
            val agora = SystemClock.elapsedRealtime()
            // Sem mensagens por 25s mesmo "conectado" ⇒ força reconexão.
            if (conectado && agora - ultimoMsgMs > 25_000L) {
                conectado = false
                runCatching { webSocket?.cancel() }
                webSocket = null
                hostIdx = (hostIdx + 1) % hosts.size
                conectar(binSymbol ?: return)
            }
            handler.postDelayed(this, 10_000L)
        }
    }

    private fun paraBinance(simbolo: String): String? {
        val s = simbolo.trim().uppercase().replace("-", "").replace("/", "").replace("_", "")
        if (s.isBlank()) return null
        if (s.endsWith("USDT")) {
            val base = s.removeSuffix("USDT")
            return if (base in basesCripto) s else null
        }
        if (s.endsWith("USD")) {
            val base = s.removeSuffix("USD")
            return if (base in basesCripto) base + "USDT" else null
        }
        return if (s in basesCripto) s + "USDT" else null
    }

    /** True quando o WebSocket está ativo (conectado) para o símbolo informado. */
    fun estaTransmitindo(simbolo: String): Boolean {
        val b = paraBinance(simbolo) ?: return false
        return rodando && conectado && binSymbol == b && webSocket != null
    }

    fun ultimoPrecoRecebido(): Double = ultimoPreco

    fun iniciar(simboloApp: String) {
        val sym = simboloApp.trim().uppercase()
        val bin = paraBinance(sym)
        if (bin == null) {
            parar()
            return
        }
        if (rodando && binSymbol == bin && webSocket != null) return
        parar()
        this.simboloApp = sym
        this.binSymbol = bin
        rodando = true
        conectado = false
        tentativas = 0
        hostIdx = 0
        ultimoMsgMs = SystemClock.elapsedRealtime()
        handler.removeCallbacks(watchdog)
        handler.postDelayed(watchdog, 10_000L)
        conectar(bin)
    }

    private fun conectar(bin: String) {
        if (!rodando) return
        val host = hosts[hostIdx % hosts.size]
        val url = "$host/ws/${bin.lowercase()}@trade"
        val req = Request.Builder().url(url).build()
        webSocket = client.newWebSocket(req, object : WebSocketListener() {
            override fun onOpen(ws: WebSocket, response: Response) {
                tentativas = 0
                conectado = true
                ultimoMsgMs = SystemClock.elapsedRealtime()
            }

            override fun onMessage(ws: WebSocket, text: String) {
                try {
                    val o = JSONObject(text)
                    val p = o.optDouble("p", Double.NaN)
                    if (p.isNaN() || p <= 0.0) return
                    ultimoMsgMs = SystemClock.elapsedRealtime()
                    ultimoPreco = p
                    val s = simboloApp ?: return
                    handler.post {
                        // Coalesce: no máximo ~1 atualização a cada 33 ms (30 fps),
                        // imperceptível e evita fila/engasgo na UI.
                        val agora = SystemClock.elapsedRealtime()
                        if (agora - ultimoEmitMs < 33L) return@post
                        ultimoEmitMs = agora
                        runCatching { onPreco?.invoke(s, p) }
                    }
                } catch (_: Exception) {
                }
            }

            override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
                conectado = false
                if (!rodando) return
                tentativas++
                hostIdx++
                val delay = (400L * tentativas).coerceAtMost(6_000L)
                handler.postDelayed({
                    if (rodando && binSymbol == bin) conectar(bin)
                }, delay)
            }

            override fun onClosed(ws: WebSocket, code: Int, reason: String) {
                conectado = false
            }
        })
    }

    fun parar() {
        rodando = false
        conectado = false
        handler.removeCallbacks(watchdog)
        try { webSocket?.close(1000, "stop") } catch (_: Exception) {}
        webSocket = null
        binSymbol = null
        simboloApp = null
        tentativas = 0
    }
}
