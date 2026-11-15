/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Auto-reviver 24/7)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 * Se o Android matar o mascote, um alarme periódico o traz de volta.
 * Também fecha o dia (00:00 de São Paulo) e grava a memória do dia anterior.
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings

object AutoRevive {

    private const val PREFS = "copilot_revive"
    private const val INTERVALO_MS = 15 * 60 * 1000L
    private const val RC = 4711

    private fun p(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** O usuário quer o mascote na tela? (persistido entre reinícios) */
    fun desejado(ctx: Context): Boolean = p(ctx).getBoolean("mascote_ativo", false)

    fun marcarDesejado(ctx: Context, ativo: Boolean) {
        p(ctx).edit().putBoolean("mascote_ativo", ativo).apply()
        if (ativo) {
            agendar(ctx)
            garantirServicos(ctx)
        } else {
            cancelar(ctx)
        }
    }

    private fun pending(ctx: Context): PendingIntent {
        val i = Intent(ctx, ReviveReceiver::class.java)
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        else PendingIntent.FLAG_UPDATE_CURRENT
        return PendingIntent.getBroadcast(ctx, RC, i, flags)
    }

    fun agendar(ctx: Context) {
        try {
            val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            am.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                System.currentTimeMillis() + 60_000L,
                INTERVALO_MS,
                pending(ctx)
            )
        } catch (_: Exception) {
            // Sem permissão de alarme: o START_STICKY e o boot receiver continuam valendo
        }
    }

    fun cancelar(ctx: Context) {
        try {
            val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            am.cancel(pending(ctx))
        } catch (_: Exception) {
        }
    }

    /** Recoloca o mascote na tela se ele era desejado e foi morto pelo sistema. */
    fun garantirServicos(ctx: Context): Boolean {
        MissionEngine.resetarDiaSePreciso(ctx)
        LivingMemory.garantirDigestDiario(ctx)
        if (!desejado(ctx)) return false
        if (!Settings.canDrawOverlays(ctx)) return false
        if (MascotOverlayService.instance != null) return true
        return try {
            val i = Intent(ctx, MascotOverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ctx.startForegroundService(i)
            else ctx.startService(i)
            true
        } catch (_: Exception) {
            false
        }
    }
}

class ReviveReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        AutoRevive.agendar(context)
        AutoRevive.garantirServicos(context)
        AutopilotEngine.ciclo(context, forcar = true)
    }
}
