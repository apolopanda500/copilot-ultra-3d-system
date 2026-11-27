package com.seuprojeto.copilot.automation.engine

import android.app.ActivityManager
import android.content.Context
import android.os.Process
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.RandomAccessFile
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TemaTerminalIde(
    val id: String,
    val nome: String,
    val fundoHex: String,
    val textoHex: String,
    val destaqueHex: String,
    val erroHex: String
)

object DailyAutoUpdaterAndHardwareMonitor {

    private const val PREFS = "copilot_daily_sync_v11"

    val TEMAS_TERMINAL = listOf(
        TemaTerminalIde("CYBER_DARK", "Cyber Dark", "#070B14", "#E2E8F0", "#00E5FF", "#FF5252"),
        TemaTerminalIde("MATRIX_GREEN", "Matrix Green", "#040D07", "#B9F6CA", "#00E676", "#FF1744"),
        TemaTerminalIde("DRACULA_PRO", "Dracula Pro", "#13111C", "#F8F8F2", "#BD93F9", "#FF5555"),
        TemaTerminalIde("AMBER_RETRO", "Amber Console", "#0F0A04", "#FFE082", "#FFB300", "#FF3D00")
    )

    @Volatile
    var temaTerminalAtual: TemaTerminalIde = TEMAS_TERMINAL.first()
        private set

    fun alternarTemaTerminal(context: Context, idTema: String? = null): TemaTerminalIde {
        val idxAtual = TEMAS_TERMINAL.indexOfFirst { it.id == temaTerminalAtual.id }
        val proximo = if (idTema != null) {
            TEMAS_TERMINAL.firstOrNull { it.id == idTema } ?: TEMAS_TERMINAL.first()
        } else {
            TEMAS_TERMINAL[((idxAtual + 1) % TEMAS_TERMINAL.size + TEMAS_TERMINAL.size) % TEMAS_TERMINAL.size]
        }
        temaTerminalAtual = proximo
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString("tema_terminal", proximo.id).apply()
        return proximo
    }

    suspend fun sincronizarCatalogoDiarioSeNecessario(
        context: Context,
        urlHub: String = UnifiedEcosystemRouter.URL_HUB_PRODUCAO,
        forcarAgora: Boolean = false
    ): List<JSONObject> = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val hoje = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val ultimaSync = prefs.getString("ultima_sync_catalogo", "")
        if (!forcarAgora && ultimaSync == hoje) {
            val salvo = prefs.getString("catalogo_json", "[]") ?: "[]"
            return@withContext converterArrayParaLista(JSONArray(salvo))
        }
        try {
            val endpoint = "${urlHub.trimEnd('/')}/ai/free-catalog${if (forcarAgora) "?forcar=true" else ""}"
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 10000
            }
            if (conn.responseCode == 200) {
                val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                val arr = json.optJSONArray("modelos") ?: JSONArray()
                if (arr.length() > 0) {
                    prefs.edit().putString("ultima_sync_catalogo", hoje).putString("catalogo_json", arr.toString()).apply()
                    return@withContext converterArrayParaLista(arr)
                }
            }
        } catch (_: Exception) {}
        val cache = prefs.getString("catalogo_json", "[]") ?: "[]"
        converterArrayParaLista(JSONArray(cache))
    }

    fun obterProximaChaveConta(context: Context, provedor: String): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString("contas_$provedor", "") ?: ""
        val listaChaves = raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (listaChaves.isEmpty()) return ""
        val indice = prefs.getInt("idx_conta_$provedor", 0) % listaChaves.size
        return listaChaves[indice]
    }

    fun rotacionarContaPorLimite(context: Context, provedor: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val atual = prefs.getInt("idx_conta_$provedor", 0)
        prefs.edit().putInt("idx_conta_$provedor", atual + 1).apply()
    }

    fun lerTelemetriaHardwareCompacta(context: Context): String {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = am?.getProcessMemoryInfo(intArrayOf(Process.myPid()))?.firstOrNull()
        val ramMb = (memInfo?.totalPss ?: 0) / 1024
        val cpuPct = lerCargaCpuProcesso()
        return "CPU: ${cpuPct}% · RAM: ${ramMb}MB"
    }

    private fun lerCargaCpuProcesso(): Int {
        return try {
            RandomAccessFile("/proc/stat", "r").use { reader ->
                val toks = reader.readLine().split("\\s+".toRegex())
                val idle = toks[4].toLong()
                val total = toks.slice(1..7).sumOf { it.toLong() }
                (((total - idle) * 100.0) / total.coerceAtLeast(1L)).toInt().coerceIn(1, 99)
            }
        } catch (_: Exception) {
            val cores = Runtime.getRuntime().availableProcessors()
            val threadsAtivas = Thread.activeCount()
            ((threadsAtivas * 100) / (cores * 6).coerceAtLeast(1)).coerceIn(2, 65)
        }
    }

    private fun converterArrayParaLista(arr: JSONArray): List<JSONObject> {
        val out = mutableListOf<JSONObject>()
        for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { out.add(it) }
        return out
    }
}
