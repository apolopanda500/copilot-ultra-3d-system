package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.os.BatteryManager
import android.widget.LinearLayout
import android.widget.TextView
import java.io.File

class LiveTelemetryCard(context: Context) : LinearLayout(context) {

    private val txtStatusHardware: TextView
    private val txtStatusIa: TextView

    init {
        orientation = VERTICAL
        setPadding(32, 28, 32, 28)
        setBackgroundColor(Color.parseColor("#121826"))

        val titulo = TextView(context).apply {
            text = "📡 TELEMETRIA AO VIVO (V4.0 QUANTUM & THERMAL)"
            setTextColor(Color.parseColor("#00E5FF"))
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
        }

        txtStatusHardware = TextView(context).apply {
            setTextColor(Color.WHITE)
            textSize = 13f
            setPadding(0, 14, 0, 8)
        }

        txtStatusIa = TextView(context).apply {
            setTextColor(Color.parseColor("#B0BEC5"))
            textSize = 12f
        }

        addView(titulo)
        addView(txtStatusHardware)
        addView(txtStatusIa)

        atualizarTelemetria(totalMemoriasVetoriais = 0, online = true)
    }

    fun atualizarTelemetria(totalMemoriasVetoriais: Int, online: Boolean) {
        val intent = try { context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) } catch (_: Exception) { null }
        val nivelBat = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, 100) ?: 100
        val tempCelsius = ((intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 300) ?: 300) / 10f)

        val pastaBrain = File(context.filesDir, "brain")
        val modeloOfflinePresente = try {
            pastaBrain.listFiles()?.any { f ->
                val ext = f.extension.lowercase()
                (ext == "bin" || ext == "task") && f.length() > 10_000_000L
            } ?: false
        } catch (_: Exception) { false }

        val fpsAlvo = when {
            tempCelsius >= 41.5f || nivelBat <= 15 -> 15
            nivelBat <= 40 -> 30
            else -> 60
        }
        val ramos = when {
            tempCelsius >= 41.5f || nivelBat <= 15 -> 1
            nivelBat <= 40 -> 2
            else -> 3
        }

        txtStatusHardware.text =
            "🔋 Bateria: $nivelBat%  |  🌡️ Temp: ${"%.1f".format(tempCelsius)}°C  |  🎞️ 3D Alvo: ${fpsAlvo} FPS"

        val redeLabel = if (online) "🌐 Online (Tempo Real)" else "📴 Offline (Autônomo)"
        val llmLabel = if (modeloOfflinePresente) "✅ LLM Local (.bin/.task)" else "⚡ Núcleo Simbólico Ativo"

        txtStatusIa.text =
            "$redeLabel  |  ⚛️ Ramos Quânticos: ${ramos}x\n" +
            "🧠 Cérebro: $llmLabel  |  🧬 Vetores na Memória: $totalMemoriasVetoriais"
    }
}
