package com.seuprojeto.copilot.automation.engine

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.StatFs
import java.io.File

object OfflineResilienceAndLocalEngine {

    private const val PREFS_OFFLINE_CACHE = "copilot_offline_cache_v14"

    fun temInternetAtiva(context: Context): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val net = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(net) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                 caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                 caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))
        } catch (_: Exception) {
            false
        }
    }

    fun salvarCacheLocal(context: Context, chave: String, valor: String) {
        if (valor.isBlank()) return
        context.getSharedPreferences(PREFS_OFFLINE_CACHE, Context.MODE_PRIVATE)
            .edit()
            .putString("cache_$chave", valor.take(32_000))
            .putLong("ts_$chave", System.currentTimeMillis())
            .apply()
    }

    fun lerCacheLocal(context: Context, chave: String): String? {
        return context.getSharedPreferences(PREFS_OFFLINE_CACHE, Context.MODE_PRIVATE)
            .getString("cache_$chave", null)
    }

    fun processarSolicitacaoOffline(context: Context, entrada: String): String {
        val cmd = entrada.trim()
        val low = cmd.lowercase()
        val horaRj = BrazilianTemporalChronosEngine.obterSnapshotTemporalAtual().dataHoraFormatada

        val exprLimpa = low.removePrefix("calcular").removePrefix("calc").trim()
        if (exprLimpa.matches(Regex("^[0-9+\\-*/().,\\s]+$")) && exprLimpa.any { it in "+-*/" }) {
            val resMath = avaliarExpressaoOffline(exprLimpa)
            if (resMath != null) {
                return "MODO OFFLINE - CALCULADORA LOCAL\n• Expressao: $exprLimpa\n• Resultado: $resMath"
            }
        }

        if (low.contains("hora") || low.contains("data") || low.contains("dia") || low.contains("relogio")) {
            return "MODO OFFLINE - RELOGIO LOCAL\n• Horario Oficial (Rio de Janeiro): $horaRj"
        }

        if (low.contains("bateria") || low.contains("ram") || low.contains("memoria") ||
            low.contains("hardware") || low.contains("sistema") || low.contains("status")) {
            return gerarDiagnosticoHardwareOffline(context, horaRj)
        }

        if (low.contains("arquivo") || low.contains("pasta") || low.contains("workspace") || low.contains("projetos")) {
            val ws = File(context.filesDir, "copilot_workspace").apply { mkdirs() }
            val arqs = ws.walkTopDown().filter { it.isFile && !it.path.contains(".lixeira") }.toList()
            val lista = if (arqs.isEmpty()) "• Nenhum arquivo criado ainda."
            else arqs.take(15).joinToString("\n") { "• ${it.name} (${it.length()} bytes) — ${it.absolutePath}" }
            return "MODO OFFLINE - WORKSPACE LOCAL (${arqs.size} arquivos)\n$lista"
        }

        return """
            MODO OFFLINE ATIVO - SEM CONEXAO COM A INTERNET
            Seu dispositivo esta sem internet no momento, mas estes recursos continuam 100% disponiveis offline:

            • Shell & Arquivos: ls -la, cat <arquivo>, grep <termo>, pwd, uname -a, testar
            • Criacao Local: /canvas <nome> <codigo>, criar audio <texto>, recortar <imagem>, tirar print
            • Sistema & Hardware: status, bateria, limpar sistema, /backup
            • Calculadora: digite qualquer conta (ex: 1450 * 0.12 + 85)
            • Arena & Ajustes: Mini-Games de Poder 24h, Lanterna LED, Timer 1m e Calculadora

            Assim que o Wi-Fi ou dados moveis voltarem, os modelos de IA online, cotacoes ao vivo e noticias retomam automaticamente.
        """.trimIndent()
    }

    private fun gerarDiagnosticoHardwareOffline(context: Context, horaRj: String): String {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
        val ramLivreMb = mi.availMem / (1024L * 1024L)
        val ramTotalMb = mi.totalMem / (1024L * 1024L)

        val intentBat = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val batPct = intentBat?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val tempC = (intentBat?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10.0

        val stat = StatFs(context.filesDir.path)
        val livreGb = "%.1f".format((stat.availableBlocksLong * stat.blockSizeLong) / (1024.0 * 1024.0 * 1024.0))

        return """
            DIAGNOSTICO LOCAL OFFLINE - RJ $horaRj
            • Dispositivo: ${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE})
            • CPU: ${Runtime.getRuntime().availableProcessors()} nucleos (${Build.HARDWARE})
            • Memoria RAM: ${ramLivreMb} MB livres de ${ramTotalMb} MB
            • Armazenamento Livre: ${livreGb} GB
            • Bateria: ${batPct}% (${tempC} °C)
        """.trimIndent()
    }

    private fun avaliarExpressaoOffline(expr: String): String? {
        return try {
            val clean = expr.replace(",", ".").replace("\\s+".toRegex(), "")
            val tokens = Regex("(?<=[+\\-*/()])|(?=[+\\-*/()])").split(clean).filter { it.isNotEmpty() }
            if (tokens.size == 3) {
                val a = tokens[0].toDouble()
                val op = tokens[1]
                val b = tokens[2].toDouble()
                val r = when (op) {
                    "+" -> a + b
                    "-" -> a - b
                    "*" -> a * b
                    "/" -> if (b != 0.0) a / b else return "Divisao por zero"
                    else -> return null
                }
                if (r % 1.0 == 0.0) r.toLong().toString() else "%.4f".format(r)
            } else null
        } catch (_: Exception) {
            null
        }
    }
}
