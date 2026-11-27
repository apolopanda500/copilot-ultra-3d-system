package com.seuprojeto.copilot.automation.engine

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Context
import android.content.Intent
import android.graphics.Path
import android.net.Uri
import android.os.Bundle
import android.provider.AlarmClock
import android.provider.Settings
import android.view.accessibility.AccessibilityNodeInfo
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import java.net.URLEncoder
import java.text.Normalizer

object UniversalAndroidAppPilot {

    suspend fun executarAcaoUniversal(
        context: Context,
        service: AccessibilityService?,
        comando: String
    ): String {
        val low = normalizar(comando)

        if (low.startsWith("abrir ") || low.startsWith("abra ") || low.startsWith("iniciar ")) {
            val nomeApp = low.removePrefix("abrir ").removePrefix("abra ").removePrefix("iniciar ").trim()
            return if (abrirAppPorNomeFlexivel(context, nomeApp)) "🚀 Abrindo $nomeApp..." else "Não encontrei '$nomeApp' instalado."
        }

        if (low.startsWith("pesquisar ") || low.startsWith("buscar ") || low.startsWith("procurar ")) {
            val termo = comando.substringAfter(" ").trim()
            if (digitarNoCampoFocadoOuBusca(service, termo)) {
                CentralEventHub.registrar(CategoriaEvento.IA_VOZ, "Busca no App", termo)
                return "🔍 Pesquisando '$termo' na tela atual."
            }
            return try {
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=${URLEncoder.encode(termo, "UTF-8")}")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(webIntent)
                "🌐 Pesquisando '$termo' no navegador."
            } catch (e: Exception) { "Falha ao abrir navegador: ${e.message}" }
        }

        if (low.startsWith("clicar em ") || low.startsWith("clique em ") || low.startsWith("tocar em ") || low.startsWith("toque em ")) {
            val alvo = comando.substringAfter(" em ").trim()
            val ok = ScreenAutomationEngine.clicarPorTexto(service, alvo)
            return if (ok) "👆 Cliquei em '$alvo'." else "Não encontrei '$alvo' visível na tela."
        }

        if (low.startsWith("escrever ") || low.startsWith("escreva ") || low.startsWith("digitar ") || low.startsWith("digite ")) {
            val textoParaDigitar = comando.substringAfter(" ").trim()
            val ok = digitarNoCampoFocadoOuBusca(service, textoParaDigitar)
            return if (ok) "⌨️ Texto inserido." else "Nenhum campo de texto ativo encontrado."
        }

        when {
            low == "voltar" || low == "volte" -> {
                service?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
                return "↩️ Voltando."
            }
            low.contains("tela inicial") || low == "home" || low.contains("ir para inicio") -> {
                service?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)
                return "🏠 Tela inicial."
            }
            low.contains("rolar para baixo") || low.contains("descer tela") -> { rolarTela(service, true); return "⬇️ Rolando para baixo." }
            low.contains("rolar para cima") || low.contains("subir tela") -> { rolarTela(service, false); return "⬆️ Rolando para cima." }
        }

        if (low.contains("alarme") || low.contains("despertador")) {
            return SystemAppAndAlarmController.configurarAlarmesDaFrase(context, comando)
        }
        if (low.contains("timer") || low.contains("temporizador") || low.contains("cronometro")) {
            val minutos = Regex("\\d+").find(low)?.value?.toIntOrNull() ?: 5
            return try {
                val intentTimer = Intent(AlarmClock.ACTION_SET_TIMER).apply {
                    putExtra(AlarmClock.EXTRA_LENGTH, minutos * 60)
                    putExtra(AlarmClock.EXTRA_MESSAGE, "Copilot Timer")
                    putExtra(AlarmClock.EXTRA_SKIP_UI, true)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intentTimer)
                "⏱️ Timer de $minutos minuto(s) iniciado."
            } catch (e: Exception) { "Falha ao criar timer: ${e.message}" }
        }

        when {
            low.contains("wi-fi") || low.contains("wifi") -> {
                context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return "📶 Configurações de Wi-Fi."
            }
            low.contains("bluetooth") -> {
                context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return "🔵 Configurações de Bluetooth."
            }
            low.contains("configuracoes do celular") || low.contains("ajustes do android") || low == "configuracoes" || low == "configurações" -> {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return "⚙️ Configurações do Android."
            }
        }

        return ""
    }

    private fun abrirAppPorNomeFlexivel(context: Context, nomeBusca: String): Boolean {
        val alvo = normalizar(nomeBusca).replace("o ", "").replace("app ", "").replace("aplicativo ", "").trim()
        if (alvo.isEmpty()) return false
        val termoFinal = when (alvo) {
            "zap", "whats" -> "whatsapp"
            "insta" -> "instagram"
            "face" -> "facebook"
            "yt", "tube" -> "youtube"
            "mt5", "metatrader" -> "metatrader"
            "config", "ajustes" -> "config"
            "galeria", "fotos" -> "galeria"
            else -> alvo
        }
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
        val apps = runCatching { pm.queryIntentActivities(mainIntent, 0) }.getOrDefault(emptyList())
        val match = apps.firstOrNull { info ->
            val labelNorm = normalizar(runCatching { info.loadLabel(pm).toString() }.getOrDefault(""))
            val pkgNorm = info.activityInfo?.packageName?.lowercase().orEmpty()
            labelNorm == termoFinal || labelNorm.contains(termoFinal) || pkgNorm.contains(termoFinal)
        } ?: return false
        val launch = pm.getLaunchIntentForPackage(match.activityInfo.packageName)?.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) } ?: return false
        return try {
            context.startActivity(launch)
            CentralEventHub.registrar(CategoriaEvento.SISTEMA, "App Aberto", runCatching { match.loadLabel(pm).toString() }.getOrDefault(termoFinal))
            true
        } catch (_: Exception) { false }
    }

    private fun digitarNoCampoFocadoOuBusca(service: AccessibilityService?, texto: String): Boolean {
        val root = service?.rootInActiveWindow ?: return false
        val focado = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
        val alvo = if (focado != null && focado.isEditable) focado else encontrarPrimeiroEditavel(root)
        if (alvo != null) {
            val args = Bundle().apply { putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, texto) }
            return alvo.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        }
        return false
    }

    private fun encontrarPrimeiroEditavel(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        if (node == null) return null
        if (node.isEditable && node.isVisibleToUser) return node
        for (i in 0 until node.childCount) {
            val achado = encontrarPrimeiroEditavel(node.getChild(i))
            if (achado != null) return achado
        }
        return null
    }

    private fun rolarTela(service: AccessibilityService?, paraBaixo: Boolean) {
        if (service == null) return
        val dm = service.resources.displayMetrics
        val cx = dm.widthPixels / 2f
        val yInicio = if (paraBaixo) dm.heightPixels * 0.72f else dm.heightPixels * 0.28f
        val yFim = if (paraBaixo) dm.heightPixels * 0.28f else dm.heightPixels * 0.72f
        val path = Path().apply { moveTo(cx, yInicio); lineTo(cx, yFim) }
        val gesture = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0L, 320L)).build()
        service.dispatchGesture(gesture, null, null)
    }

    private fun normalizar(s: String): String {
        return Normalizer.normalize(s.lowercase().trim(), Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    }
}
