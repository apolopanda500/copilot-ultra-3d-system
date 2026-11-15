/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * ============================================================================
 * CONFIGURAÇÃO DE APPS POR MODO DE TRABALHO.
 *
 * O humano configura qual app o copilot vai executar/interagir em cada modo.
 * Nada fica fixo: o copilot só age no app configurado pelo humano.
 * ============================================================================
 */
package com.seuprojeto.copilot

import android.content.Context
import android.content.pm.PackageManager

object ConfiguracaoApps {
    private const val PREFS = "copilot_config_apps"

    private fun p(ctx: Context): android.content.SharedPreferences =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Lista de apps instalados (exceto o próprio copilot e sistema). */
    fun appsInstalados(ctx: Context): List<Pair<String, String>> {
        val pm = ctx.packageManager
        return pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { it.packageName != ctx.packageName }
            .filter { !it.packageName.startsWith("com.android.") }
            .filter { !it.packageName.startsWith("com.google.android.") }
            .map { info ->
                val label = try { pm.getApplicationLabel(info).toString() } catch (_: Exception) { info.packageName }
                info.packageName to label
            }
            .sortedBy { it.second.lowercase() }
    }

    /** App configurado para um modo (ou null se não configurado). */
    fun appDoModo(ctx: Context, modo: ModoTrabalho): String? =
        p(ctx).getString("app_${modo.id}", null)

    /** Nome amigável do app configurado para um modo. */
    fun nomeAppDoModo(ctx: Context, modo: ModoTrabalho): String {
        val pkg = appDoModo(ctx, modo) ?: return "Não configurado"
        return try { ctx.packageManager.getApplicationLabel(ctx.packageManager.getApplicationInfo(pkg, 0)).toString() } catch (_: Exception) { pkg }
    }

    /** Configura o app de um modo. */
    fun configurar(ctx: Context, modo: ModoTrabalho, packageName: String) {
        p(ctx).edit().putString("app_${modo.id}", packageName).apply()
        LivingMemory.registrar(ctx, "CONFIG", "Modo ${modo.rotulo} → app $packageName")
    }

    /** Remove a configuração de um modo. */
    fun remover(ctx: Context, modo: ModoTrabalho) {
        p(ctx).edit().remove("app_${modo.id}").apply()
    }

    /** Resumo de todas as configurações. */
    fun resumo(ctx: Context): String = ModoTrabalho.values().joinToString("\n") { m ->
        "${m.icone} ${m.rotulo}: ${nomeAppDoModo(ctx, m)}"
    }
}