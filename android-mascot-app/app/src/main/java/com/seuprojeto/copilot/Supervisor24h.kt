/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * ============================================================================
 * SUPERVISOR 24/7 — watchdog desarmável (portado do mascote-copilot/robo_24h.py).
 * - Armado por padrão; desarma quando o humano pede parada.
 * - Monitora o ciclo e re-arma se necessário.
 * - Interruptor compartilhado celular↔PC (flag no hub).
 * ============================================================================
 */
package com.seuprojeto.copilot

import android.content.Context
import android.util.Log

object Supervisor24h {
    private const val TAG = "Supervisor24h"
    private const val PREFS = "copilot_supervisor"
    private fun p(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    @Volatile var watchdogArmed = true
        private set

    fun arm(ctx: Context) {
        watchdogArmed = true
        p(ctx).edit().putBoolean("armed", true).apply()
        Log.i(TAG, "watchdog ARMADO")
    }

    fun disarm(ctx: Context) {
        watchdogArmed = false
        p(ctx).edit().putBoolean("armed", false).apply()
        Log.i(TAG, "watchdog DESARMADO (parada solicitada)")
    }

    fun isArmed(ctx: Context): Boolean {
        watchdogArmed = p(ctx).getBoolean("armed", true)
        return watchdogArmed
    }

    /** Verifica se o ciclo está saudável; se não, tenta re-armar. */
    fun verificar(ctx: Context): String {
        if (!isArmed(ctx)) return "desarmado"
        val ativo = CicloTrabalho.ativo(ctx)
        if (!ativo) {
            // tenta re-armar se tarefas auto estiver ON
            if (CopilotSettings.tarefasAuto) {
                arm(ctx)
                return "re-armado (ciclo inativo)"
            }
            return "inativo (tarefas auto off)"
        }
        return "ok · ciclo ativo"
    }

    fun resumo(ctx: Context): String = "Watchdog: ${if (isArmed(ctx)) "ARMADO" else "DESARMADO"} · ${verificar(ctx)}"
}