package com.seuprojeto.copilot.automation.engine

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object GoogleUniversalAssistantTools {

    fun copiarTexto(context: Context, titulo: String, texto: String): String {
        val limpo = texto.trim()
        if (limpo.isEmpty()) return "Nada para copiar no momento."
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(titulo, limpo))
        return "Copiado para a area de transferencia (${limpo.length} caracteres)."
    }

    fun lerTextoColar(context: Context): String {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        return cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString() ?: ""
    }

    fun compartilharTexto(context: Context, titulo: String, texto: String): String {
        val limpo = texto.trim()
        if (limpo.isEmpty()) return "Nenhum conteudo disponivel para compartilhar."
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, titulo)
            putExtra(Intent.EXTRA_TEXT, limpo)
        }
        val chooser = Intent.createChooser(sendIntent, "Compartilhar com...").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        return "Abrindo opcoes de compartilhamento..."
    }

    suspend fun pesquisarNaWebAoVivo(context: Context, consultaRaw: String): String = withContext(Dispatchers.IO) {
        val termo = consultaRaw.trim()
        if (termo.isEmpty()) return@withContext "Uso: /search <assunto ou pergunta>"

        val resultados = mutableListOf<String>()
        try {
            val encoded = URLEncoder.encode(termo, "UTF-8")
            val searchUrl = URL("https://pt.wikipedia.org/w/api.php?action=query&list=search&srsearch=$encoded&utf8=1&format=json&limit=1")
            val conn = (searchUrl.openConnection() as HttpURLConnection).apply {
                setRequestProperty("User-Agent", "CopilotUltra3D/12.2")
                connectTimeout = 8_000; readTimeout = 8_000
            }
            if (conn.responseCode == 200) {
                val raw = conn.inputStream.bufferedReader().use { it.readText() }
                val titulo = Regex("\"title\":\"(.*?)\"").find(raw)?.groupValues?.getOrNull(1)
                if (!titulo.isNullOrBlank()) {
                    val titleEnc = URLEncoder.encode(titulo.replace(" ", "_"), "UTF-8")
                    val summaryUrl = URL("https://pt.wikipedia.org/api/rest_v1/page/summary/$titleEnc")
                    val sumConn = (summaryUrl.openConnection() as HttpURLConnection).apply { setRequestProperty("User-Agent", "CopilotUltra3D/12.2"); connectTimeout = 8_000 }
                    if (sumConn.responseCode == 200) {
                        val sumRaw = sumConn.inputStream.bufferedReader().use { it.readText() }
                        val extract = Regex("\"extract\":\"(.*?)\"").find(sumRaw)?.groupValues?.getOrNull(1)
                        if (!extract.isNullOrBlank()) resultados.add("Wikipedia ($titulo):\n${extract.replace("\\\"", "\"")}")
                    }
                }
            }
        } catch (_: Exception) {}

        CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Pesquisa Web", termo)

        return@withContext if (resultados.isNotEmpty()) {
            "[PESQUISA AO VIVO: '$termo']\n\n${resultados.joinToString("\n\n")}"
        } else {
            val respIa = GeminiBrainCloneEngine.pensarEResponderGratis(context, "Explique de forma clara, direta e em topicos praticos em portugues sobre: $termo")
            "[RESPOSTA ASSISTENTE: '$termo']\n\n$respIa"
        }
    }

    fun calcularExpressao(expressaoRaw: String): String {
        val expr = expressaoRaw.trim().replace(",", ".").replace("x", "*").replace("×", "*").replace("÷", "/")
        if (expr.isEmpty()) return "Uso: /calc <expressao>"
        return try {
            val resultado = avaliarMatematicaSegura(expr)
            val formatado = if (resultado % 1.0 == 0.0) resultado.toLong().toString() else "%.4f".format(resultado).trimEnd('0').trimEnd('.')
            "$expressaoRaw = $formatado"
        } catch (_: Exception) {
            "Expressao matematica invalida: '$expressaoRaw'"
        }
    }

    private fun avaliarMatematicaSegura(str: String): Double {
        return object : Any() {
            var pos = -1; var ch = 0
            fun nextChar() { ch = if (++pos < str.length) str[pos].code else -1 }
            fun eat(c: Int): Boolean { while (ch == ' '.code) nextChar(); if (ch == c) { nextChar(); return true }; return false }
            fun parse(): Double { nextChar(); val x = parseExpression(); if (pos < str.length) throw RuntimeException(); return x }
            fun parseExpression(): Double { var x = parseTerm(); while (true) { x = when { eat('+'.code) -> x + parseTerm(); eat('-'.code) -> x - parseTerm(); else -> return x } } }
            fun parseTerm(): Double { var x = parseFactor(); while (true) { x = when { eat('*'.code) -> x * parseFactor(); eat('/'.code) -> x / parseFactor(); else -> return x } } }
            fun parseFactor(): Double {
                if (eat('+'.code)) return parseFactor(); if (eat('-'.code)) return -parseFactor(); var x: Double; val startPos = pos
                if (eat('('.code)) { x = parseExpression(); eat(')'.code) }
                else if (ch in '0'.code..'9'.code || ch == '.'.code) { while (ch in '0'.code..'9'.code || ch == '.'.code) nextChar(); x = str.substring(startPos, pos).toDouble() }
                else throw RuntimeException("fator invalido"); return x
            }
        }.parse()
    }
}
