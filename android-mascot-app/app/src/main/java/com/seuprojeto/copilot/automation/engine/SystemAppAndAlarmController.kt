package com.seuprojeto.copilot.automation.engine

import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import kotlinx.coroutines.delay

object SystemAppAndAlarmController {

    fun abrirQualquerAppPorNome(context: Context, nomeFalado: String): Boolean {
        val alvo = nomeFalado.lowercase()
            .replace("abrir", "")
            .replace("abra", "")
            .replace("o app", "")
            .replace("app", "")
            .replace("aplicativo", "")
            .trim()
        if (alvo.isEmpty()) return false

        val pm = context.packageManager
        val intentPrincipal = Intent(Intent.ACTION_MAIN, null).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
        val appsInstalados = try { pm.queryIntentActivities(intentPrincipal, 0) } catch (_: Exception) { emptyList() }
        val match = appsInstalados.firstOrNull { info ->
            val label = runCatching { info.loadLabel(pm).toString().lowercase() }.getOrDefault("")
            val pkg = info.activityInfo?.packageName?.lowercase().orEmpty()
            label == alvo || label.contains(alvo) || pkg.contains(alvo)
        } ?: return false

        val pkg = match.activityInfo?.packageName ?: return false
        val launchIntent = pm.getLaunchIntentForPackage(pkg)?.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) } ?: return false
        return try {
            context.startActivity(launchIntent)
            val nomeReal = runCatching { match.loadLabel(pm).toString() }.getOrDefault(pkg)
            CentralEventHub.registrar(CategoriaEvento.SISTEMA, "App Aberto", nomeReal)
            true
        } catch (_: Exception) { false }
    }

    suspend fun configurarAlarmesDaFrase(context: Context, frase: String): String {
        val regexHorarios = Regex("\\b([01]?\\d|2[0-3])[:hH]([0-5]\\d)?\\b")
        val matches = regexHorarios.findAll(frase).toList()
        if (matches.isEmpty()) {
            val abriu = abrirQualquerAppPorNome(context, "relógio") || abrirQualquerAppPorNome(context, "clock")
            return if (abriu) "⏰ Abrindo o aplicativo Relógio." else "Não encontrei o aplicativo Relógio."
        }

        val horariosCriados = mutableListOf<String>()
        matches.forEachIndexed { idx, match ->
            val hora = match.groupValues[1].toIntOrNull() ?: return@forEachIndexed
            val minuto = match.groupValues[2].toIntOrNull() ?: 0
            val rotulo = "Copilot Alarme ${idx + 1}"
            val intentAlarme = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_HOUR, hora)
                putExtra(AlarmClock.EXTRA_MINUTES, minuto)
                putExtra(AlarmClock.EXTRA_MESSAGE, rotulo)
                putExtra(AlarmClock.EXTRA_SKIP_UI, true)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(intentAlarme)
                horariosCriados.add("%02d:%02d".format(hora, minuto))
                if (matches.size > 1) delay(450L)
            } catch (_: Exception) {}
        }

        return if (horariosCriados.isNotEmpty()) {
            val lista = horariosCriados.joinToString(" e ")
            CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Alarmes Configurados", lista)
            "⏰ Configurei ${horariosCriados.size} alarme(s) para $lista no Relógio."
        } else {
            "⚠️ Não foi possível programar o alarme neste aparelho."
        }
    }
}
