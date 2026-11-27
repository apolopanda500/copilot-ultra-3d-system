package com.seuprojeto.copilot.ui.design

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class LinhaTendenciaChart(
    val id: String,
    val rotulo: String,
    val indiceInicio: Int,
    val precoInicio: Double,
    val indiceFim: Int,
    val precoFim: Double,
    val corHex: String = "#00E5FF"
)

data class SimulacaoOrdemChart(
    val id: String,
    val tipo: String,
    val precoEntrada: Double,
    val stopLoss: Double,
    val takeProfit: Double,
    val lote: Double = 0.10
)

data class IndicadorScriptCustom(
    val nome: String,
    val corHex: String,
    val valores: List<Double>
)

object ChartScriptAndDrawingEngine {

    val linhasTendencia = mutableListOf<LinhaTendenciaChart>()
    val simulacoesOrdens = mutableListOf<SimulacaoOrdemChart>()
    val scriptsAplicados = mutableListOf<IndicadorScriptCustom>()

    @Volatile
    var onGraficoAtualizado: (() -> Unit)? = null

    @Volatile
    var ultimosCloses: List<Double> = emptyList()

    fun aplicarSetupNoGrafico(
        rotuloTendencia: String,
        idx1: Int, p1: Double,
        idx2: Int, p2: Double,
        tipoOrdem: String? = null,
        entrada: Double = 0.0,
        sl: Double = 0.0,
        tp: Double = 0.0
    ) {
        linhasTendencia.add(LinhaTendenciaChart("ln_${System.currentTimeMillis()}", rotuloTendencia, idx1, p1, idx2, p2))
        if (tipoOrdem != null && entrada > 0.0) {
            simulacoesOrdens.add(SimulacaoOrdemChart("sim_${System.currentTimeMillis()}", tipoOrdem.uppercase(), entrada, sl, tp))
        }
        onGraficoAtualizado?.invoke()
    }

    fun importarEAplicarScript(nomeScript: String, codigoOuFormula: String, closes: List<Double>): String {
        if (closes.isEmpty()) return "Sem candles carregados para aplicar o script."
        val cmd = codigoOuFormula.lowercase()
        val serieCalculada = when {
            cmd.trim().startsWith("{") -> {
                try {
                    val obj = JSONObject(codigoOuFormula)
                    val arr = obj.optJSONArray("valores") ?: JSONArray()
                    List(arr.length()) { i -> arr.optDouble(i) }
                } catch (_: Exception) { calcularEma(closes, 14) }
            }
            cmd.contains("sma") || cmd.contains("media simples") -> {
                val periodo = Regex("\\d+").find(cmd)?.value?.toIntOrNull() ?: 20
                calcularSma(closes, periodo)
            }
            cmd.contains("ema") || cmd.contains("media") -> {
                val periodo = Regex("\\d+").find(cmd)?.value?.toIntOrNull() ?: 21
                calcularEma(closes, periodo)
            }
            cmd.contains("bollinger") || cmd.contains("banda") -> calcularSma(closes, 20)
            else -> calcularEma(closes, 14)
        }
        scriptsAplicados.removeAll { it.nome.equals(nomeScript, ignoreCase = true) }
        scriptsAplicados.add(IndicadorScriptCustom(nomeScript, "#FFD600", serieCalculada))
        onGraficoAtualizado?.invoke()
        return "Script '$nomeScript' aplicado no gráfico."
    }

    fun limparTodosDesenhosESimulacoes() {
        linhasTendencia.clear()
        simulacoesOrdens.clear()
        scriptsAplicados.clear()
        onGraficoAtualizado?.invoke()
    }

    private fun calcularSma(dados: List<Double>, periodo: Int): List<Double> {
        val p = periodo.coerceAtLeast(1)
        return dados.indices.map { i ->
            val ini = (i - p + 1).coerceAtLeast(0)
            dados.subList(ini, i + 1).average()
        }
    }

    private fun calcularEma(dados: List<Double>, periodo: Int): List<Double> {
        if (dados.isEmpty()) return emptyList()
        val p = periodo.coerceAtLeast(1)
        val k = 2.0 / (p + 1)
        var ema = dados.first()
        return dados.map { preco ->
            ema = preco * k + ema * (1 - k)
            ema
        }
    }

    fun desenharSobreGrafico(
        canvas: Canvas,
        visiveisCount: Int,
        indiceInicialVisivel: Int,
        precoParaY: (Double) -> Float,
        stepX: Float,
        larguraAreaGrafico: Float,
        paintTexto: Paint
    ) {
        val paintBoxTp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(48, 0, 230, 118); style = Paint.Style.FILL }
        val paintBoxSl = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(48, 255, 46, 84); style = Paint.Style.FILL }
        val paintBorda = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = 2.2f; style = Paint.Style.STROKE }
        val paintScript = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = 3f; style = Paint.Style.STROKE }

        for (sim in simulacoesOrdens.toList()) {
            val yEntrada = precoParaY(sim.precoEntrada)
            val yTp = precoParaY(sim.takeProfit)
            val ySl = precoParaY(sim.stopLoss)
            val xInicio = larguraAreaGrafico * 0.45f
            val xFim = larguraAreaGrafico - 8f
            canvas.drawRect(xInicio, min(yEntrada, yTp), xFim, max(yEntrada, yTp), paintBoxTp)
            canvas.drawRect(xInicio, min(yEntrada, ySl), xFim, max(yEntrada, ySl), paintBoxSl)
            paintBorda.color = Color.parseColor("#00E676"); canvas.drawLine(xInicio, yTp, xFim, yTp, paintBorda)
            paintBorda.color = Color.parseColor("#FF2E54"); canvas.drawLine(xInicio, ySl, xFim, ySl, paintBorda)
            paintBorda.color = Color.parseColor("#00E5FF"); canvas.drawLine(xInicio, yEntrada, xFim, yEntrada, paintBorda)
            val risco = abs(sim.precoEntrada - sim.stopLoss).coerceAtLeast(0.0001)
            val retorno = abs(sim.takeProfit - sim.precoEntrada)
            val rr = "%.1f".format(retorno / risco)
            canvas.drawText("SIM ${sim.tipo} RR 1:$rr", xInicio + 10f, yEntrada - 8f, paintTexto)
        }

        for (linha in linhasTendencia.toList()) {
            val x1 = ((linha.indiceInicio - indiceInicialVisivel) + 0.5f) * stepX
            val y1 = precoParaY(linha.precoInicio)
            val x2 = ((linha.indiceFim - indiceInicialVisivel) + 0.5f) * stepX
            val y2 = precoParaY(linha.precoFim)
            paintBorda.color = Color.parseColor(linha.corHex)
            canvas.drawLine(x1, y1, x2, y2, paintBorda)
            canvas.drawCircle(x1, y1, 6f, paintBorda)
            canvas.drawCircle(x2, y2, 6f, paintBorda)
            canvas.drawText(linha.rotulo, x2 + 8f, y2, paintTexto)
        }

        for (script in scriptsAplicados.toList()) {
            if (script.valores.isEmpty()) continue
            paintScript.color = try { Color.parseColor(script.corHex) } catch (_: Exception) { Color.parseColor("#FFD600") }
            val path = Path()
            var iniciou = false
            for (idxVisivel in 0 until visiveisCount) {
                val idxGlobal = indiceInicialVisivel + idxVisivel
                if (idxGlobal in script.valores.indices) {
                    val px = (idxVisivel + 0.5f) * stepX
                    val py = precoParaY(script.valores[idxGlobal])
                    if (!iniciou) { path.moveTo(px, py); iniciou = true } else path.lineTo(px, py)
                }
            }
            if (iniciou) canvas.drawPath(path, paintScript)
        }
    }
}
