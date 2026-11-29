package com.seuprojeto.copilot.ui.design

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.os.StatFs
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import com.seuprojeto.copilot.automation.engine.CopilotCanvasAndDeployEngine
import com.seuprojeto.copilot.automation.engine.NetworkAndVpnPilotEngine
import com.seuprojeto.copilot.automation.engine.OmniSystemAndAppCatalogEngine
import java.io.File

object DeviceFullMonitorAndShareBar {

    private var indiceModo = 0
    private val MODOS = listOf("CPU & NÚCLEOS", "RAM & MEMÓRIA APP", "BATERIA & TÉRMICO", "REDE & DISCO")

    fun avancarMonitoramentoDispositivo(context: Context): Pair<String, String> {
        indiceModo = (indiceModo + 1) % MODOS.size
        val titulo = "MODO ${indiceModo + 1}/4 · ${MODOS[indiceModo]}"
        return titulo to lerDadosModoAtual(context)
    }

    fun lerDadosModoAtual(context: Context): String = lerDadosModo(context, indiceModo)

    private fun lerDadosModo(context: Context, modo: Int): String {
        return when (modo) {
            0 -> {
                val cores = Runtime.getRuntime().availableProcessors()
                val clocks = (0 until cores.coerceAtMost(8)).mapNotNull { idx ->
                    runCatching {
                        val khz = File("/sys/devices/system/cpu/cpu$idx/cpufreq/scaling_cur_freq").readText().trim().toLong()
                        "C$idx:${khz / 1000}MHz"
                    }.getOrNull()
                }
                "CPU: $cores núcleos (${Build.SUPPORTED_ABIS.firstOrNull() ?: "?"}) · ${if (clocks.isNotEmpty()) clocks.joinToString(" ") else "governador dinâmico"}"
            }
            1 -> {
                val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                val mi = ActivityManager.MemoryInfo()
                am.getMemoryInfo(mi)
                val totalMb = mi.totalMem / (1024L * 1024L)
                val livreMb = mi.availMem / (1024L * 1024L)
                val heapMb = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024L * 1024L)
                "RAM: ${totalMb - livreMb}MB/${totalMb}MB (livre ${livreMb}MB) · Heap app ${heapMb}MB"
            }
            2 -> {
                val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
                val nivel = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
                val ma = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) / 1000
                val termico = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
                    when (pm.currentThermalStatus) {
                        PowerManager.THERMAL_STATUS_NONE -> "Normal"
                        PowerManager.THERMAL_STATUS_LIGHT -> "Leve"
                        PowerManager.THERMAL_STATUS_MODERATE -> "Moderado"
                        else -> "Elevado"
                    }
                } else "N/D"
                "Bateria: $nivel% (${ma}mA) · Térmico: $termico"
            }
            else -> {
                val stat = StatFs(context.filesDir.path)
                val livreGb = String.format("%.1f", (stat.availableBlocksLong * stat.blockSizeLong) / (1024.0 * 1024.0 * 1024.0))
                val rede = runCatching { NetworkAndVpnPilotEngine.obterDiagnosticoRedeCompleto(context) }.getOrDefault("rede: n/d")
                "Disco livre: ${livreGb}GB · $rede"
            }
        }
    }

    fun criarPainelMonitoramentoECompartilhamento(context: Context, onExibirRelatorioCompleto: (String) -> Unit): LinearLayout {
        fun dp(v: Int) = (v * context.resources.displayMetrics.density).toInt()
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(8), dp(10), dp(8))
            background = GradientDrawable().apply { cornerRadius = dp(10).toFloat(); setColor(Color.parseColor("#0B1324")); setStroke(2, Color.parseColor("#1E3A5F")) }
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, dp(8)) }
        }
        val txtTitulo = TextView(context).apply { text = "🔬 MODO ${indiceModo + 1}/4 · ${MODOS[indiceModo]}"; textSize = 11f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.parseColor("#00E5FF")) }
        val txtLeitura = TextView(context).apply { text = lerDadosModoAtual(context); textSize = 11.5f; typeface = Typeface.MONOSPACE; setTextColor(Color.parseColor("#E2E8F0")); setPadding(0, dp(4), 0, dp(8)) }
        val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        fun btn(rotulo: String, cor: Int, onClick: () -> Unit) = TextView(context).apply {
            text = rotulo; textSize = 11f; gravity = Gravity.CENTER; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(cor); setPadding(dp(8), dp(6), dp(8), dp(6))
            background = GradientDrawable().apply { cornerRadius = dp(8).toFloat(); setColor(Color.parseColor("#101D35")); setStroke(1, Color.parseColor("#24426E")) }
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(2), 0, dp(2), 0) }
            setOnClickListener { onClick() }
        }
        row.addView(btn("⏭️ Monitor", Color.parseColor("#00E5FF")) {
            val (t, l) = avancarMonitoramentoDispositivo(context); txtTitulo.text = "🔬 $t"; txtLeitura.text = l
        })
        row.addView(btn("📊 360°", Color.parseColor("#38BDF8")) {
            onExibirRelatorioCompleto(runCatching { OmniSystemAndAppCatalogEngine.lerRaioXCompletoSistema(context) }.getOrDefault("Relatório indisponível"))
        })
        row.addView(btn("📤 Share", Color.parseColor("#00E676")) {
            val ultimo = CopilotCanvasAndDeployEngine.buscarUltimoArquivoGerado(context)
            if (ultimo != null) CopilotCanvasAndDeployEngine.compartilharArquivoCriado(context, ultimo.absolutePath)
            else {
                val rel = runCatching { OmniSystemAndAppCatalogEngine.lerRaioXCompletoSistema(context) }.getOrDefault("")
                val i = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, rel) }
                context.startActivity(Intent.createChooser(i, "Compartilhar diagnóstico").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        })
        card.addView(txtTitulo); card.addView(txtLeitura); card.addView(row)
        return card
    }
}
