package com.seuprojeto.copilot.automation.engine

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import java.io.File

enum class DominioAppAndroid(val rotulo: String) {
    CONVERSAS_SOCIAL("Conversas & Redes Sociais"),
    MERCADO_FINANCAS("Mercado, Corretoras & Bancos"),
    GRAVACAO_MIDIA("Gravacao, Camera & Editores"),
    GAMES_TURBO("Jogos & Modo Gamer"),
    GPS_MAPAS("GPS, Mapas & Mobilidade"),
    LIVES_STREAMING("Lives, Videos & Streaming"),
    MONITORAMENTO_DEV("Monitoramento, Dev & Ferramentas"),
    SISTEMA_ANDROID("Sistema & Configuracoes")
}

object OmniSystemAndAppCatalogEngine {

    fun lerRaioXCompletoSistema(context: Context): String {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        val ramTotalMb = mi.totalMem / (1024L * 1024L)
        val ramLivreMb = mi.availMem / (1024L * 1024L)
        val ramUsoPct = (((ramTotalMb - ramLivreMb).toDouble() / ramTotalMb.coerceAtLeast(1L)) * 100).toInt()

        val cores = Runtime.getRuntime().availableProcessors()
        val freqMaxMhz = try {
            val raw = File("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq").readText().trim().toLong()
            "${raw / 1000L} MHz"
        } catch (_: Exception) { "Dinamica ($cores nucleos)" }

        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val batPct = runCatching { bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) }.getOrDefault(-1)
        val correnteMa = runCatching { bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) / 1000 }.getOrDefault(0)

        val statusTermico = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            when (runCatching { pm.currentThermalStatus }.getOrDefault(PowerManager.THERMAL_STATUS_NONE)) {
                PowerManager.THERMAL_STATUS_NONE -> "Normal (Frio/Estavel)"
                PowerManager.THERMAL_STATUS_LIGHT -> "Leve aquecimento"
                PowerManager.THERMAL_STATUS_MODERATE -> "Moderado"
                PowerManager.THERMAL_STATUS_SEVERE, PowerManager.THERMAL_STATUS_CRITICAL, PowerManager.THERMAL_STATUS_EMERGENCY, PowerManager.THERMAL_STATUS_SHUTDOWN -> "Elevado (Reduzir carga)"
                else -> "Monitorado"
            }
        } else "Estavel"

        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val totalSensores = runCatching { sm.getSensorList(Sensor.TYPE_ALL).size }.getOrDefault(0)

        val socInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            "${Build.SOC_MANUFACTURER} ${Build.SOC_MODEL}".trim()
        } else Build.HARDWARE ?: "desconhecido"

        return """
            [RAIO-X COMPLETO DO SISTEMA - ${Build.MODEL} (Android ${Build.VERSION.RELEASE})]
            • Processador / SoC: $socInfo · $cores nucleos · Clock max: $freqMaxMhz
            • Memoria RAM: ${ramTotalMb - ramLivreMb} MB / $ramTotalMb MB ($ramUsoPct% em uso · $ramLivreMb MB livre)
            • Bateria & Energia: $batPct% (${correnteMa} mA) · Termico: $statusTermico
            • Sensores Fisicos: $totalSensores sensores ativos · Arquitetura: ${Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64"}
        """.trimIndent()
    }

    fun listarAppsPorDominio(context: Context, filtroTexto: String = ""): String {
        val pm = context.packageManager
        val todosPacotes = runCatching {
            pm.getInstalledApplications(PackageManager.GET_META_DATA).filter { pm.getLaunchIntentForPackage(it.packageName) != null }
        }.getOrDefault(emptyList())

        val agrupados = mutableMapOf<DominioAppAndroid, MutableList<String>>()
        for (app in todosPacotes) {
            val nome = runCatching { pm.getApplicationLabel(app).toString().trim() }.getOrDefault(app.packageName)
            val pkg = app.packageName.lowercase()
            val isSystem = (app.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val dominio = classificarApp(nome.lowercase(), pkg, app.category, isSystem)
            agrupados.getOrPut(dominio) { mutableListOf() }.add("$nome ($pkg)")
        }

        val lowFiltro = filtroTexto.lowercase().trim()
        val dominiosFiltrados = if (lowFiltro.isEmpty()) DominioAppAndroid.values().toList()
        else DominioAppAndroid.values().filter { it.rotulo.lowercase().contains(lowFiltro) || it.name.lowercase().contains(lowFiltro) }

        val sb = StringBuilder("[ECOSSISTEMA DE APPS INSTALADOS: ${todosPacotes.size} apps prontos]\n")
        for (dom in dominiosFiltrados) {
            val lista = agrupados[dom] ?: continue
            sb.appendLine("\n▸ ${dom.rotulo} (${lista.size}):")
            lista.sorted().take(8).forEach { sb.appendLine("  • $it") }
            if (lista.size > 8) sb.appendLine("  ... +${lista.size - 8} app(s)")
        }
        return sb.toString().trim()
    }

    fun iniciarNavegacaoGps(context: Context, destino: String): String {
        val alvo = destino.trim()
        if (alvo.isEmpty()) return "Uso: /gps <endereco ou local> (ex: /gps Centro Rio de Janeiro)"
        return try {
            val uri = Uri.parse("google.navigation:q=${Uri.encode(alvo)}")
            val mapIntent = Intent(Intent.ACTION_VIEW, uri).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            context.startActivity(mapIntent)
            CentralEventHub.registrar(CategoriaEvento.SISTEMA, "GPS Iniciado", alvo)
            "Iniciando rota GPS para '$alvo' no aplicativo de Mapas."
        } catch (_: Exception) {
            try {
                val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(alvo)}")
                context.startActivity(Intent(Intent.ACTION_VIEW, webUri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                "Abrindo '$alvo' no Mapa (web)."
            } catch (e: Exception) { "Falha ao abrir GPS: ${e.message}" }
        }
    }

    fun abrirFerramentaNativaSistema(context: Context, tipo: String): String {
        val low = tipo.lowercase()
        return try {
            when {
                low.contains("gravar tela") || low.contains("gravacao") -> {
                    val abriu = runCatching { SystemAppAndAlarmController.abrirQualquerAppPorNome(context, "gravador") }.getOrDefault(false) ||
                            runCatching { SystemAppAndAlarmController.abrirQualquerAppPorNome(context, "screen recorder") }.getOrDefault(false)
                    if (abriu) "Abrindo gravador de tela."
                    else "Puxe a barra superior do Android e toque em 'Gravador de tela' para iniciar a captura."
                }
                low.contains("desenvolvedor") || low.contains("dev") -> {
                    context.startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    "Abrindo Opcoes do Desenvolvedor."
                }
                low.contains("aplicativos") || low.contains("gerenciar apps") -> {
                    context.startActivity(Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    "Abrindo Gerenciador de Aplicativos do Sistema."
                }
                else -> {
                    context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    "Abrindo Configuracoes do Sistema."
                }
            }
        } catch (e: Exception) { "Falha ao abrir configuracao: ${e.message}" }
    }

    private fun classificarApp(nome: String, pkg: String, category: Int, isSystem: Boolean): DominioAppAndroid {
        return when {
            pkg.contains("whatsapp") || pkg.contains("telegram") || pkg.contains("instagram") || pkg.contains("discord") || pkg.contains("facebook") || pkg.contains("messenger") || pkg.contains("tiktok") || pkg.contains("twitter") || pkg.contains("x.android") -> DominioAppAndroid.CONVERSAS_SOCIAL
            pkg.contains("metatrader") || pkg.contains("tradingview") || pkg.contains("binance") || pkg.contains("nubank") || pkg.contains("inter") || pkg.contains("itau") || pkg.contains("bradesco") || pkg.contains("xp") || pkg.contains("clear") || pkg.contains("investing") || nome.contains("bank") || nome.contains("trade") -> DominioAppAndroid.MERCADO_FINANCAS
            pkg.contains("maps") || pkg.contains("waze") || pkg.contains("uber") || pkg.contains("99") || nome.contains("gps") || nome.contains("mapa") -> DominioAppAndroid.GPS_MAPAS
            pkg.contains("youtube") || pkg.contains("twitch") || pkg.contains("netflix") || pkg.contains("primevideo") || pkg.contains("spotify") || nome.contains("live") -> DominioAppAndroid.LIVES_STREAMING
            pkg.contains("capcut") || pkg.contains("camera") || pkg.contains("recorder") || pkg.contains("snapseed") || pkg.contains("lightroom") || nome.contains("gravador") -> DominioAppAndroid.GRAVACAO_MIDIA
            category == ApplicationInfo.CATEGORY_GAME || pkg.contains("game") || pkg.contains("pubg") || pkg.contains("freefire") || pkg.contains("roblox") || pkg.contains("minecraft") -> DominioAppAndroid.GAMES_TURBO
            pkg.contains("termux") || pkg.contains("github") || pkg.contains("sockslite") || pkg.contains("vpn") || pkg.contains("cpu") || pkg.contains("aida64") || pkg.contains("devcheck") || pkg.contains("shizuku") -> DominioAppAndroid.MONITORAMENTO_DEV
            isSystem -> DominioAppAndroid.SISTEMA_ANDROID
            else -> DominioAppAndroid.MONITORAMENTO_DEV
        }
    }
}
