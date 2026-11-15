/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Motor de análise técnica REAL)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 * Indicadores calculados sobre candles REAIS (Yahoo Finance):
 *  - EMA 20/100 (tendência) · RSI 14 (momentum) · ADX 14 (força) · ATR 14 (volatilidade)
 * Gera um setup DINÂMICO por cenário: nunca o mesmo setup, sempre atual ao vivo.
 * ============================================================================
 */

package com.seuprojeto.copilot

object TechnicalAnalysis {

    data class Setup(
        val nome: String,
        val direcao: String,          // "COMPRA" | "VENDA" | "NEUTRO"
        val regime: String,
        val adx: Double,
        val ema20: Double,
        val ema100: Double,
        val rsi: Double,
        val atr: Double,
        val entrada: Double,
        val stopLoss: Double,
        val takeProfit: Double,
        val confianca: Int,           // 0-100
        val explicacao: String,
        val timestamp: Long
    )

    fun analisar(open: List<Double>, high: List<Double>, low: List<Double>, close: List<Double>): Setup? {
        val n = close.size
        if (n < 30) return null

        val ema20 = ema(close, 20).last()
        val ema100 = ema(close, minOf(100, n - 1)).last()
        val rsi = rsi(close, 14).last()
        val adx = adx(high, low, close, 14)
        val atr = atr(high, low, close, 14).last()
        val preco = close.last()

        val tendenciaAlta = ema20 > ema100
        val tendenciaBaixa = ema20 < ema100
        val lateral = adx < 20.0

        return when {
            // --- LATERAL: reversão nas bandas de RSI ---
            lateral && rsi < 30.0 -> Setup(
                "Reversão de Sobrevendido", "COMPRA", "Lateral (ADX ${"%.1f".format(adx)})",
                adx, ema20, ema100, rsi, atr,
                entrada = preco, stopLoss = preco - 1.5 * atr, takeProfit = preco + 2.0 * atr,
                confianca = (60 + (30 - rsi)).toInt().coerceIn(55, 90),
                explicacao = "RSI ${"%.1f".format(rsi)} em sobrevenda num regime lateral — compra de fundo com alvo na média.",
                timestamp = System.currentTimeMillis()
            )
            lateral && rsi > 70.0 -> Setup(
                "Reversão de Sobrecomprado", "VENDA", "Lateral (ADX ${"%.1f".format(adx)})",
                adx, ema20, ema100, rsi, atr,
                entrada = preco, stopLoss = preco + 1.5 * atr, takeProfit = preco - 2.0 * atr,
                confianca = (60 + (rsi - 70)).toInt().coerceIn(55, 90),
                explicacao = "RSI ${"%.1f".format(rsi)} em sobrecompra num regime lateral — venda de topo com alvo na média.",
                timestamp = System.currentTimeMillis()
            )
            lateral -> Setup(
                "Aguardar Rompimento", "NEUTRO", "Lateral (ADX ${"%.1f".format(adx)})",
                adx, ema20, ema100, rsi, atr,
                entrada = preco, stopLoss = 0.0, takeProfit = 0.0,
                confianca = 40,
                explicacao = "ADX ${"%.1f".format(adx)} < 20: mercado sem força. Sem entrada — aguardar rompimento ou RSI extremo.",
                timestamp = System.currentTimeMillis()
            )
            // --- TENDÊNCIA DE ALTA ---
            adx >= 20.0 && tendenciaAlta && rsi in 40.0..68.0 -> Setup(
                "Trend Rider · Pullback na EMA20", "COMPRA", "Tendência de ALTA (ADX ${"%.1f".format(adx)})",
                adx, ema20, ema100, rsi, atr,
                entrada = preco, stopLoss = preco - 1.5 * atr, takeProfit = preco + 2.5 * atr,
                confianca = (55 + adx / 2 + (68 - rsi) / 4).toInt().coerceIn(55, 95),
                explicacao = "EMA20 (${"%.2f".format(ema20)}) acima da EMA100 (${"%.2f".format(ema100)}), ADX ${"%.1f".format(adx)} — compra na tendência com stop de 1,5 ATR e alvo de 2,5 ATR.",
                timestamp = System.currentTimeMillis()
            )
            adx >= 25.0 && tendenciaAlta && rsi > 68.0 -> Setup(
                "Momentum de Rompimento", "COMPRA", "Tendência forte de ALTA (ADX ${"%.1f".format(adx)})",
                adx, ema20, ema100, rsi, atr,
                entrada = preco, stopLoss = preco - 2.0 * atr, takeProfit = preco + 3.0 * atr,
                confianca = (65 + (rsi - 68)).toInt().coerceIn(60, 92),
                explicacao = "ADX ${"%.1f".format(adx)} com RSI ${"%.1f".format(rsi)}: força compradora dominante — rompimento com stop largo (2 ATR) e alvo 3 ATR.",
                timestamp = System.currentTimeMillis()
            )
            // --- TENDÊNCIA DE BAIXA ---
            adx >= 20.0 && tendenciaBaixa && rsi in 32.0..60.0 -> Setup(
                "Trend Rider · Pullback na EMA20", "VENDA", "Tendência de BAIXA (ADX ${"%.1f".format(adx)})",
                adx, ema20, ema100, rsi, atr,
                entrada = preco, stopLoss = preco + 1.5 * atr, takeProfit = preco - 2.5 * atr,
                confianca = (55 + adx / 2 + (rsi - 32) / 4).toInt().coerceIn(55, 95),
                explicacao = "EMA20 abaixo da EMA100, ADX ${"%.1f".format(adx)} — venda na tendência com stop de 1,5 ATR e alvo de 2,5 ATR.",
                timestamp = System.currentTimeMillis()
            )
            adx >= 25.0 && tendenciaBaixa && rsi < 32.0 -> Setup(
                "Momentum de Rompimento", "VENDA", "Tendência forte de BAIXA (ADX ${"%.1f".format(adx)})",
                adx, ema20, ema100, rsi, atr,
                entrada = preco, stopLoss = preco + 2.0 * atr, takeProfit = preco - 3.0 * atr,
                confianca = (65 + (32 - rsi)).toInt().coerceIn(60, 92),
                explicacao = "ADX ${"%.1f".format(adx)} com RSI ${"%.1f".format(rsi)}: força vendedora dominante — rompimento com stop largo (2 ATR) e alvo 3 ATR.",
                timestamp = System.currentTimeMillis()
            )
            // --- exaustão contra a tendência ---
            tendenciaAlta && rsi > 70.0 -> Setup(
                "Exaustão de Compra — Cautela", "NEUTRO", "Alta esticada (RSI ${"%.1f".format(rsi)})",
                adx, ema20, ema100, rsi, atr,
                entrada = preco, stopLoss = 0.0, takeProfit = 0.0,
                confianca = 45,
                explicacao = "RSI ${"%.1f".format(rsi)} em sobrecompra na alta — não perseguir, aguardar pullback para a EMA20.",
                timestamp = System.currentTimeMillis()
            )
            else -> Setup(
                "Tendência de BAIXA Frágil", "VENDA", "Baixa sem força (ADX ${"%.1f".format(adx)})",
                adx, ema20, ema100, rsi, atr,
                entrada = preco, stopLoss = preco + 1.5 * atr, takeProfit = preco - 2.0 * atr,
                confianca = 52,
                explicacao = "EMA20 abaixo da EMA100 mas ADX fraco — operação pequena ou aguardar confirmação.",
                timestamp = System.currentTimeMillis()
            )
        }
    }

    fun riscoRetorno(setup: Setup): Double? {
        val risco = kotlin.math.abs(setup.entrada - setup.stopLoss)
        val retorno = kotlin.math.abs(setup.takeProfit - setup.entrada)
        if (risco <= 0.0 || retorno <= 0.0) return null
        return retorno / risco
    }

    fun resumoSetup(setup: Setup): String {
        val rr = riscoRetorno(setup)
        val rrTxt = rr?.let { " · R:R ${"%.2f".format(it)}" } ?: ""
        return "${setup.nome} | ${setup.direcao} | conf ${setup.confianca}%$rrTxt"
    }

    // ---------- indicadores ----------

    private fun ema(values: List<Double>, period: Int): List<Double> {
        val k = 2.0 / (period + 1)
        val out = ArrayList<Double>(values.size)
        var prev = values.first()
        out.add(prev)
        for (i in 1 until values.size) {
            prev = values[i] * k + prev * (1 - k)
            out.add(prev)
        }
        return out
    }

    private fun rsi(close: List<Double>, period: Int): List<Double> {
        val out = MutableList(close.size) { 50.0 }
        var gain = 0.0; var loss = 0.0
        for (i in 1 until close.size) {
            val d = close[i] - close[i - 1]
            val g = if (d > 0) d else 0.0
            val l = if (d < 0) -d else 0.0
            if (i <= period) {
                gain += g; loss += l
                if (i == period) { gain /= period; loss /= period }
            } else {
                gain = (gain * (period - 1) + g) / period
                loss = (loss * (period - 1) + l) / period
            }
            if (i >= period) {
                out[i] = if (loss == 0.0) 100.0 else 100.0 - 100.0 / (1.0 + gain / loss)
            }
        }
        return out
    }

    private fun atr(high: List<Double>, low: List<Double>, close: List<Double>, period: Int): List<Double> {
        val trs = ArrayList<Double>()
        trs.add(high[0] - low[0])
        for (i in 1 until close.size) {
            trs.add(maxOf(
                high[i] - low[i],
                kotlin.math.abs(high[i] - close[i - 1]),
                kotlin.math.abs(low[i] - close[i - 1])
            ))
        }
        val out = MutableList(trs.size) { trs[0] }
        var prev = trs[0]
        for (i in 1 until trs.size) {
            prev = if (i < period) (prev * i + trs[i]) / (i + 1) else (prev * (period - 1) + trs[i]) / period
            out[i] = prev
        }
        return out
    }

    private fun adx(high: List<Double>, low: List<Double>, close: List<Double>, period: Int): Double {
        val n = close.size
        if (n < period + 2) return 15.0
        val plusDM = DoubleArray(n); val minusDM = DoubleArray(n); val tr = DoubleArray(n)
        for (i in 1 until n) {
            val up = high[i] - high[i - 1]
            val down = low[i - 1] - low[i]
            plusDM[i] = if (up > down && up > 0) up else 0.0
            minusDM[i] = if (down > up && down > 0) down else 0.0
            tr[i] = maxOf(high[i] - low[i], kotlin.math.abs(high[i] - close[i - 1]), kotlin.math.abs(low[i] - close[i - 1]))
        }
        var atrS = 0.0; var plusS = 0.0; var minusS = 0.0
        for (i in 1..period) { atrS += tr[i]; plusS += plusDM[i]; minusS += minusDM[i] }
        val dx = DoubleArray(n)
        for (i in (period + 1) until n) {
            atrS = atrS - atrS / period + tr[i]
            plusS = plusS - plusS / period + plusDM[i]
            minusS = minusS - minusS / period + minusDM[i]
            if (atrS > 0) {
                val pdi = 100 * plusS / atrS
                val mdi = 100 * minusS / atrS
                val sum = pdi + mdi
                dx[i] = if (sum > 0) 100 * kotlin.math.abs(pdi - mdi) / sum else 0.0
            }
        }
        // ADX = média suavizada do DX
        var adx = 0.0; var count = 0
        for (i in (period + 1) until n) { adx += dx[i]; count++ }
        return if (count > 0) adx / count else 15.0
    }
}
