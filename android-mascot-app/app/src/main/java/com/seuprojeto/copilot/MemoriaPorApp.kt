/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * ============================================================================
 * MEMÓRIA POR APP — aprendizado e lições por aplicativo (portado do
 * mascote-copilot/aprendizado.py). Cada app tem seu próprio histórico de
 * ações, XP ganho, erros e padrões aprendidos.
 * ============================================================================
 */
package com.seuprojeto.copilot

import android.content.Context
import org.json.JSONObject

object MemoriaPorApp {
    private const val PREFS = "copilot_memoria_app"

    private fun p(ctx: Context): android.content.SharedPreferences =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    data class Licao(val app: String, val acao: String, val resultado: String, val ts: Long)

    fun registrar(ctx: Context, app: String, acao: String, resultado: String) {
        val key = "licoes_$app"
        val arr = try { org.json.JSONArray(p(ctx).getString(key, "[]")) } catch (_: Exception) { org.json.JSONArray() }
        arr.put(JSONObject().apply {
            put("acao", acao); put("resultado", resultado); put("ts", System.currentTimeMillis())
        })
        // manter últimas 50
        val trimmed = if (arr.length() > 50) {
            val n = org.json.JSONArray()
            for (i in arr.length() - 50 until arr.length()) n.put(arr.get(i))
            n
        } else arr
        p(ctx).edit().putString(key, trimmed.toString()).apply()
        LivingMemory.registrar(ctx, "APP:$app", "$acao → $resultado")
    }

    fun licoes(ctx: Context, app: String, limite: Int = 10): List<Licao> {
        val key = "licoes_$app"
        val arr = try { org.json.JSONArray(p(ctx).getString(key, "[]")) } catch (_: Exception) { org.json.JSONArray() }
        val out = mutableListOf<Licao>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(Licao(app, o.optString("acao"), o.optString("resultado"), o.optLong("ts")))
        }
        return out.takeLast(limite)
    }

    fun xpPorApp(ctx: Context, app: String): Int = p(ctx).getInt("xp_$app", 0)

    fun addXp(ctx: Context, app: String, xp: Int) {
        p(ctx).edit().putInt("xp_$app", xpPorApp(ctx, app) + xp).apply()
    }

    fun resumo(ctx: Context, app: String): String {
        val l = licoes(ctx, app, 5)
        val xp = xpPorApp(ctx, app)
        return "App: $app · XP: $xp · lições: ${l.size}\n" +
            l.joinToString("\n") { "  [${java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date(it.ts))}] ${it.acao} → ${it.resultado}" }
    }

    fun todosApps(ctx: Context): List<String> {
        return p(ctx).all.keys.filter { it.startsWith("licoes_") }.map { it.removePrefix("licoes_") }
    }
}