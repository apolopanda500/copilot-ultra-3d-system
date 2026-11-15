/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Battery Governor & Modo Economia)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */
package com.seuprojeto.copilot

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.content.SharedPreferences
import android.os.Build
import android.os.BatteryManager
import android.os.PowerManager
import android.provider.Settings
import android.net.Uri

object AdaptiveBatteryGovernor {
    private const val PREFS = "copilot_battery_prefs"
    private const val KEY_ECO_MODE = "eco_mode_enabled"
    private const val KEY_AUTO_ECO = "auto_eco_enabled"

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        return try {
            val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            pm.isIgnoringBatteryOptimizations(context.packageName)
        } catch (_: Exception) {
            false
        }
    }

    fun requestIgnoreBatteryOptimizations(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.parse("package:${context.packageName}")
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            // Fallback
            try {
                context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            } catch (_: Exception) {
            }
        }
    }

    fun isEcoModeEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_ECO_MODE, false)

    fun isAutoEcoEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_AUTO_ECO, true)

    fun setAutoEcoEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_AUTO_ECO, enabled).apply()
        if (enabled) evaluateAutoEco(context)
    }

    fun setEcoBatteryMode(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_ECO_MODE, enabled).apply()

        // Ajusta render (redução de FPS) se possível
        MascotOverlayService.instance?.setEcoMode(enabled)
        if (enabled) {
            try { System.gc() } catch (_: Exception) {}
            try { NeuralMemoryDatabase(context).storeMemory("POWER", "Modo economia de bateria ativado") } catch (_: Exception) {}
        } else {
            try { NeuralMemoryDatabase(context).storeMemory("POWER", "Modo economia de bateria desativado") } catch (_: Exception) {}
        }
    }

    fun toggleEcoBatteryMode(context: Context): Boolean {
        val current = isEcoModeEnabled(context)
        setEcoBatteryMode(context, !current)
        return !current
    }

    // Retorna nível de bateria 0-100, ou -1 se não souber
    fun getBatteryLevel(context: Context): Int {
        return try {
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        } catch (_: Exception) {
            -1
        }
    }

    fun isCharging(context: Context): Boolean {
        return try {
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            bm.isCharging
        } catch (_: Exception) {
            true  // por segurança, assume carregando para não ativar o eco
        }
    }

    /**
     * Avalia automaticamente o modo economia:
     * - ativa abaixo de 20% sem carregamento (proteção)
     * - desativa quando >= 35% ou carregando (se foi auto)
     */
    fun evaluateAutoEco(context: Context): Boolean {
        val level = getBatteryLevel(context)
        val charging = isCharging(context)
        val eco = isEcoModeEnabled(context)
        if (level < 0) return eco

        if (!isAutoEcoEnabled(context)) return eco

        if (level <= 20 && !charging && !eco) {
            setEcoBatteryMode(context, true)
            return true
        }
        // Só desliga automaticamente se estava em eco por condição de bateria baixa/carregamento melhorou.
        if (eco && (charging || level >= 35)) {
            setEcoBatteryMode(context, false)
            return false
        }
        return isEcoModeEnabled(context)
    }

    fun resumoCurto(context: Context): String {
        val level = getBatteryLevel(context)
        val charging = isCharging(context)
        val eco = isEcoModeEnabled(context)
        val auto = isAutoEcoEnabled(context)
        val bat = if (level >= 0) "$level%" else "N/D"
        val estado = when {
            charging -> "carregando"
            level in 0..20 -> "bateria baixa"
            else -> "normal"
        }
        return "🔋 Bateria $bat ($estado) · Economia ${if (eco) "ON" else "OFF"}${if (auto) " · Auto" else ""}"
    }
}
