package com.seuprojeto.copilot.ui.design

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.Sensor
import android.hardware.SensorManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.*
import android.provider.Settings
import android.view.Gravity
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.seuprojeto.copilot.MascotOverlayService
import com.seuprojeto.copilot.automation.engine.BrazilianTemporalChronosEngine
import com.seuprojeto.copilot.data.memory.CentralEventHub
import java.io.File
import java.net.Inet4Address
import java.net.NetworkInterface
import kotlin.math.sqrt

object NucleoDevCheckProBuilder {

    private val subAbas = listOf("Painel", "Hardware", "Sistema", "Bateria", "Rede", "Sensores", "Benchmarks")
    private var subAbaAtiva = "Painel"

    private fun dp(context: Context, v: Int): Int = (v * context.resources.displayMetrics.density).toInt()

    /**
     * Constrói a aba Núcleo completa no estilo DevCheck Pro (100% dados reais do dispositivo + Copilot Ao Vivo).
     */
    fun construirAbaNucleoDevCheck(
        context: Context,
        onAlternarMascote: () -> Unit,
        onFalarAgora: () -> Unit
    ): LinearLayout {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 10), dp(context, 6), dp(context, 10), dp(context, 16))
        }

        val scrollTabs = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            setPadding(0, 0, 0, dp(context, 8))
        }
        val rowTabs = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        val tabViews = mutableListOf<TextView>()
        val contentHost = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }

        fun renderizarSubAba(nomeAba: String) {
            contentHost.removeAllViews()
            when (nomeAba) {
                "Painel" -> montarSubAbaPainel(context, contentHost, onAlternarMascote, onFalarAgora)
                "Hardware" -> montarSubAbaHardware(context, contentHost)
                "Sistema" -> montarSubAbaSistema(context, contentHost)
                "Bateria" -> montarSubAbaBateria(context, contentHost)
                "Rede" -> montarSubAbaRede(context, contentHost)
                "Sensores" -> montarSubAbaSensores(context, contentHost)
                "Benchmarks" -> montarSubAbaBenchmarks(context, contentHost)
            }
        }

        for (nome in subAbas) {
            val tv = TextView(context).apply {
                text = nome.uppercase()
                textSize = 10.5f
                gravity = Gravity.CENTER
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setPadding(dp(context, 12), dp(context, 7), dp(context, 12), dp(context, 7))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, dp(context, 6), 0) }

                setOnClickListener {
                    subAbaAtiva = nome
                    tabViews.forEach { item ->
                        val sel = item.text.toString().equals(subAbaAtiva, ignoreCase = true)
                        item.setTextColor(if (sel) Color.parseColor("#04101C") else Color.parseColor("#94A3B8"))
                        item.background = GradientDrawable().apply {
                            cornerRadius = dp(context, 8).toFloat()
                            setColor(if (sel) Color.parseColor("#00E5FF") else Color.parseColor("#0C1324"))
                            setStroke(1, if (sel) Color.parseColor("#00E5FF") else Color.parseColor("#1E3254"))
                        }
                    }
                    renderizarSubAba(nome)
                }
            }
            tabViews.add(tv)
            rowTabs.addView(tv)
        }
        scrollTabs.addView(rowTabs)
        root.addView(scrollTabs)
        root.addView(contentHost)

        tabViews.firstOrNull { it.text.toString().equals(subAbaAtiva, true) }?.performClick()
            ?: tabViews.firstOrNull()?.performClick()

        return root
    }

    private fun montarSubAbaPainel(
        context: Context,
        host: LinearLayout,
        onAlternarMascote: () -> Unit,
        onFalarAgora: () -> Unit
    ) {
        val cardCopilot = criarCardDc(context, "#00E5FF")
        val horaRj = BrazilianTemporalChronosEngine.obterSnapshotTemporalAtual().dataHoraFormatada
        val overlayAtivo = MascotOverlayService.instance != null

        cardCopilot.addView(TextView(context).apply {
            text = "COPILOT AO VIVO"
            textSize = 12f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.parseColor("#00E5FF"))
        })

        val rowBtns = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(context, 8), 0, 0)
        }
        rowBtns.addView(criarBotaoDc(context, "Abrir Arena", "#132238") {
            onAlternarMascote()
        })
        rowBtns.addView(criarBotaoDc(context, "Falar Agora", "#132238") {
            onFalarAgora()
        })
        rowBtns.addView(criarBotaoDc(context, "Atualizar", "#0F2922") {
            host.removeAllViews()
            montarSubAbaPainel(context, host, onAlternarMascote, onFalarAgora)
        })
        cardCopilot.addView(rowBtns)
        host.addView(cardCopilot)

        val cardCpu = criarCardDc(context, "#1E3254")
        val numCores = Runtime.getRuntime().availableProcessors()
        cardCpu.addView(TextView(context).apply {
            text = "CPU · $numCores NÚCLEOS (${Build.HARDWARE.uppercase()})"
            textSize = 11.5f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, dp(context, 6))
        })

        for (rowIdx in 0 until (numCores + 1) / 2) {
            val rowCores = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 0, 0, dp(context, 5))
            }
            for (col in 0 until 2) {
                val coreId = rowIdx * 2 + col
                if (coreId >= numCores) break
                val curMhz = lerFreqCoreMhz(coreId, "scaling_cur_freq")
                val maxMhz = lerFreqCoreMhz(coreId, "cpuinfo_max_freq").coerceAtLeast(1)
                val pct = if (curMhz > 0) ((curMhz * 100) / maxMhz).coerceIn(5, 100) else 0

                val boxCore = LinearLayout(context).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(context, 8), dp(context, 6), dp(context, 8), dp(context, 6))
                    background = GradientDrawable().apply {
                        cornerRadius = dp(context, 7).toFloat()
                        setColor(Color.parseColor("#0A101D"))
                        setStroke(1, Color.parseColor("#1E3254"))
                    }
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                        setMargins(2, 0, 2, 0)
                    }
                    val tvCore = TextView(context).apply {
                        text = if (curMhz > 0) "Core $coreId: $curMhz MHz" else "Core $coreId: Idle"
                        textSize = 10.5f
                        typeface = Typeface.MONOSPACE
                        setTextColor(if (curMhz > 0) Color.parseColor("#00E676") else Color.parseColor("#94A3B8"))
                    }
                    val pbCore = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
                        max = 100
                        progress = pct
                        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 5)).apply {
                            setMargins(0, dp(context, 4), 0, 0)
                        }
                    }
                    addView(tvCore)
                    addView(pbCore)
                    runCatching {
                        com.seuprojeto.copilot.automation.engine.RealtimeLivePulseClockEngine.registrarCoreCpuAoVivo(coreId, tvCore, pbCore)
                    }
                }
                rowCores.addView(boxCore)
            }
            cardCpu.addView(rowCores)
        }
        host.addView(cardCpu)

        val cardMem = criarCardDc(context, "#1E3254")
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
        val ramTotalMb = mi.totalMem / (1024L * 1024L)
        val ramLivreMb = mi.availMem / (1024L * 1024L)
        val ramUsadaMb = (ramTotalMb - ramLivreMb).coerceAtLeast(0L)
        val ramPct = if (ramTotalMb > 0) ((ramUsadaMb * 100) / ramTotalMb).toInt() else 0

        val stat = StatFs(Environment.getDataDirectory().path)
        val diskTotalGb = (stat.blockCountLong * stat.blockSizeLong) / (1024.0 * 1024.0 * 1024.0)
        val diskLivreGb = (stat.availableBlocksLong * stat.blockSizeLong) / (1024.0 * 1024.0 * 1024.0)
        val diskUsadoGb = (diskTotalGb - diskLivreGb).coerceAtLeast(0.0)
        val diskPct = if (diskTotalGb > 0) ((diskUsadoGb * 100.0) / diskTotalGb).toInt() else 0

        val tvRam = TextView(context).apply {
            text = "MEMÃ“RIA RAM: $ramUsadaMb MB / $ramTotalMb MB ($ramPct%)"
            textSize = 11f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.WHITE)
        }
        val pbRam = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = ramPct
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 7)).apply {
                setMargins(0, dp(context, 4), 0, dp(context, 10))
            }
        }
        val tvDisk = TextView(context).apply {
            text = "ARMAZENAMENTO: ${"%.1f".format(diskUsadoGb)} GB / ${"%.1f".format(diskTotalGb)} GB ($diskPct%)"
            textSize = 11f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.parseColor("#38BDF8"))
        }
        val pbDisk = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = diskPct
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 7)).apply {
                setMargins(0, dp(context, 4), 0, 0)
            }
        }
        cardMem.addView(tvRam); cardMem.addView(pbRam); cardMem.addView(tvDisk); cardMem.addView(pbDisk)
        runCatching { com.seuprojeto.copilot.automation.engine.RealtimeLivePulseClockEngine.registrarRamEDiscoAoVivo(tvRam, pbRam, tvDisk, pbDisk) }
        host.addView(cardMem)

        val uptimeSec = SystemClock.elapsedRealtime() / 1000L
        val horas = uptimeSec / 3600L
        val mins = (uptimeSec % 3600L) / 60L
        val cardUptime = criarCardDc(context, "#1E3254")
        val rowUptime = criarLinhaSpec(context, "Tempo de Atividade (Uptime)", "${horas}h ${mins}m")
        val tvUptimeVal = rowUptime.findViewWithTag<TextView>("spec_value")
        cardUptime.addView(rowUptime)
        runCatching { com.seuprojeto.copilot.automation.engine.RealtimeLivePulseClockEngine.registrarBateriaCompletaAoVivo(null, null, null, tvUptimeVal) }
        host.addView(cardUptime)
    }

    private fun montarSubAbaHardware(context: Context, host: LinearLayout) {
        val dm = context.resources.displayMetrics
        val card = criarCardDc(context, "#1E3254")
        card.addView(TextView(context).apply {
            text = "ESPECIFICAÇÕES DE HARDWARE & TELA"
            textSize = 12f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.parseColor("#00E5FF"))
            setPadding(0, 0, 0, dp(context, 6))
        })
        val socModel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Build.SOC_MODEL else Build.HARDWARE
        val specs = listOf(
            "Plataforma / SoC" to socModel,
            "Arquitetura ABI" to Build.SUPPORTED_ABIS.joinToString(", "),
            "Núcleos Lógicos" to "${Runtime.getRuntime().availableProcessors()} Cores",
            "Placa (Board)" to Build.BOARD,
            "Resolução Tela" to "${dm.widthPixels} x ${dm.heightPixels} px",
            "Densidade (DPI)" to "${dm.densityDpi} dpi (${dm.density}x)"
        )
        specs.forEach { (k, v) -> card.addView(criarLinhaSpec(context, k, v)) }
        host.addView(card)
    }

    private fun montarSubAbaSistema(context: Context, host: LinearLayout) {
        val card = criarCardDc(context, "#1E3254")
        card.addView(TextView(context).apply {
            text = "SISTEMA OPERACIONAL & KERNEL"
            textSize = 12f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.parseColor("#00E5FF"))
            setPadding(0, 0, 0, dp(context, 6))
        })
        val patch = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Build.VERSION.SECURITY_PATCH else "N/D"
        val specs = listOf(
            "Dispositivo" to "${Build.MANUFACTURER} ${Build.MODEL}",
            "Codinome" to Build.DEVICE,
            "Versão Android" to "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            "Patch de Segurança" to patch,
            "Kernel Linux" to (System.getProperty("os.version") ?: "N/D"),
            "Bootloader" to Build.BOOTLOADER,
            "Sobreposição Tela" to if (Settings.canDrawOverlays(context)) "Liberada" else "Pendente"
        )
        specs.forEach { (k, v) -> card.addView(criarLinhaSpec(context, k, v)) }
        host.addView(card)
    }

    private fun montarSubAbaBateria(context: Context, host: LinearLayout) {
        val intentBat = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intentBat?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val tempDec = intentBat?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val voltage = intentBat?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val tech = intentBat?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY) ?: "Li-ion"
        val statusInt = intentBat?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val statusStr = when (statusInt) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Carregando"
            BatteryManager.BATTERY_STATUS_FULL -> "Carga Completa"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Descarregando"
            else -> "Em uso"
        }
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val correnteUa = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        val correnteMa = correnteUa / 1000

        val card = criarCardDc(context, "#1E3254")
        card.addView(TextView(context).apply {
            text = "TELEMETRIA DE BATERIA EM TEMPO REAL"
            textSize = 12f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.parseColor("#00E676"))
            setPadding(0, 0, 0, dp(context, 6))
        })

    }

    private fun montarSubAbaRede(context: Context, host: LinearLayout) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork
        val caps = cm.getNetworkCapabilities(net)
        val tipoRede = when {
            caps == null -> "Desconectado"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi Conectado"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Dados Móveis (4G/5G)"
            else -> "Rede Ativa"
        }
        val ipLocal = obterIpLocalIpv4()

        val card = criarCardDc(context, "#1E3254")
        card.addView(TextView(context).apply {
            text = "CONECTIVIDADE & INTERFACES DE REDE"
            textSize = 12f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.parseColor("#38BDF8"))
            setPadding(0, 0, 0, dp(context, 6))
        })

        val specs = listOf(
            "Status de Conexão" to tipoRede,
            "Endereço IPv4 Local" to ipLocal,
            "Downstream Estimado" to "${(caps?.linkDownstreamBandwidthKbps ?: 0) / 1000} Mbps",
            "Upstream Estimado" to "${(caps?.linkUpstreamBandwidthKbps ?: 0) / 1000} Mbps"
        )
        specs.forEach { (k, v) -> card.addView(criarLinhaSpec(context, k, v)) }
        host.addView(card)
    }

    private fun montarSubAbaSensores(context: Context, host: LinearLayout) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val listaSensores = sm.getSensorList(Sensor.TYPE_ALL)

        val card = criarCardDc(context, "#1E3254")
        card.addView(TextView(context).apply {
            text = "SENSORES DETECTADOS (${listaSensores.size} SENSORES)"
            textSize = 12f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.parseColor("#00E5FF"))
            setPadding(0, 0, 0, dp(context, 6))
        })

        listaSensores.take(25).forEach { s ->
            card.addView(criarLinhaSpec(context, s.name, "${s.vendor} (${s.power} mA)"))
        }
        host.addView(card)
    }

    private fun montarSubAbaBenchmarks(context: Context, host: LinearLayout) {
        val card = criarCardDc(context, "#00E5FF")
        card.addView(TextView(context).apply {
            text = "BENCHMARK REAL DE DESEMPENHO (CPU & I/O)"
            textSize = 12f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, dp(context, 6))
        })

        val txtResultadoBench = TextView(context).apply {
            text = "Toque abaixo para executar um teste matemático de CPU e gravação física em disco."
            textSize = 11f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 0, 0, dp(context, 8))
        }
        card.addView(txtResultadoBench)

        card.addView(criarBotaoDc(context, "Executar Benchmark Real", "#2962FF") {
            val t0 = SystemClock.elapsedRealtime()
            var acc = 0.0
            for (i in 1..1_500_000) {
                acc += sqrt(i.toDouble())
            }
            val cpuMs = (SystemClock.elapsedRealtime() - t0).coerceAtLeast(1L)

            val tDisk = SystemClock.elapsedRealtime()
            val fTmp = File(context.cacheDir, "bench_io.bin")
            val bloco = ByteArray(1024 * 1024) { 0x5A }
            fTmp.writeBytes(bloco)
            val lido = fTmp.readBytes().size
            fTmp.delete()
            val diskMs = (SystemClock.elapsedRealtime() - tDisk).coerceAtLeast(1L)
            val scoreCpu = ((1_500_000.0 / cpuMs) * 10.0).toInt()
            val velDiskMb = if (diskMs > 0) "%.1f".format((lido / (1024.0 * 1024.0)) / (diskMs / 1000.0)) else "N/D"

            txtResultadoBench.text = "✓ CPU Score: $scoreCpu pts (${cpuMs}ms) | acc=${acc.toLong()}\n✓ Disco I/O: $velDiskMb MB/s (${diskMs}ms)"
            txtResultadoBench.setTextColor(Color.parseColor("#00E676"))
        })

        host.addView(card)
    }

    private fun lerFreqCoreMhz(coreId: Int, arquivo: String): Int {
        return try {
            val f = File("/sys/devices/system/cpu/cpu$coreId/cpufreq/$arquivo")
            if (f.exists() && f.canRead()) (f.readText().trim().toLong() / 1000L).toInt() else -1
        } catch (_: Exception) {
            -1
        }
    }

    private fun obterIpLocalIpv4(): String {
        return try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val intf = interfaces.nextElement()
                val addrs = intf.inetAddresses
                while (addrs.hasMoreElements()) {
                    val addr = addrs.nextElement()
                    if (!addr.isLoopbackAddress && addr is Inet4Address) {
                        return addr.hostAddress ?: "N/D"
                    }
                }
            }
            "N/D"
        } catch (_: Exception) {
            "N/D"
        }
    }

    private fun criarCardDc(context: Context, corBordaHex: String): LinearLayout {
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 10).toFloat()
                setColor(Color.parseColor("#0C1324"))
                setStroke(dp(context, 2), Color.parseColor(corBordaHex))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(context, 8)) }
        }
    }

    private fun criarLinhaSpec(context: Context, chave: String, valor: String): LinearLayout {
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(context, 6), dp(context, 5), dp(context, 6), dp(context, 5))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#0A101D"))
                setStroke(1, Color.parseColor("#1E3254"))
            }
            addView(TextView(context).apply {
                text = chave
                textSize = 10.5f
                setTextColor(Color.parseColor("#94A3B8"))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            addView(TextView(context).apply {
                text = valor
                textSize = 10.5f
                gravity = Gravity.END
                typeface = Typeface.MONOSPACE
                setTextColor(Color.WHITE)
                tag = "spec_value"
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.2f)
            })
        }
    }

    private fun criarBotaoDc(context: Context, rotulo: String, corBgHex: String, onClick: () -> Unit): TextView {
        return TextView(context).apply {
            text = rotulo
            textSize = 10.5f
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(dp(context, 8), dp(context, 8), dp(context, 8), dp(context, 8))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 7).toFloat()
                setColor(Color.parseColor(corBgHex))
                setStroke(1, Color.parseColor("#233862"))
            }
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(2, 0, 2, 0)
            }
            setOnClickListener { onClick() }
        }
    }
}
