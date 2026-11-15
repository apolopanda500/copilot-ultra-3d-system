/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Mini-plano ao vivo de missões)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * ============================================================================
 * Monta, a cada leitura da tela, um mini-plano ordenado das missões:
 *   1) lê tudo que foi detectado (valor, progresso, score);
 *   2) ordena pelas melhores ofertas (retorno esperado);
 *   3) persiste o plano ao vivo (sobrevive a rebuilds e ao serviço cair);
 *   4) marca as concluídas (100%) e aponta o próximo passo.
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object PlanoMissoes {

    private const val PREFS = "copilot_ciclo"
    private const val KEY_PLANO = "plano_json"
    private const val KEY_CONCLUIDAS_HOJE = "plano_concluidas_hoje"
    private const val KEY_DIA = "plano_dia"

    data class Passo(
        val titulo: String,
        val feito: Int,
        val alvo: Int,
        val valor: Double,
        val score: Double,
        val concluida: Boolean,
    )

    private fun p(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Reconstrói o plano a partir do mapa de missões lido da tela. Chamado a cada tick. */
    fun reconstruir(ctx: Context) {
        val pref = p(ctx)
        val mapa = try {
            JSONObject(pref.getString("missoes", "{}").orEmpty())
        } catch (_: Exception) {
            return
        }
        if (mapa.length() == 0) return

        val passos = mapa.keys().asSequence()
            .mapNotNull { mapa.optJSONObject(it) }
            .filter { it.optInt("alvo", 0) > 0 }
            .map { o ->
                val feito = o.optInt("feito")
                val alvo = o.optInt("alvo")
                Passo(
                    titulo = o.optString("titulo").take(60),
                    feito = feito,
                    alvo = alvo,
                    valor = o.optDouble("valor", 0.0),
                    score = o.optDouble("score", 0.0),
                    concluida = feito >= alvo,
                )
            }
            // Melhores ofertas primeiro; concluídas no fim
            .sortedWith(compareBy({ it.concluida }, { -it.score }))
            .take(8)
            .toList()

        // Contador de concluídas por dia (para "acompanhar progresso")
        val hoje = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .format(java.util.Date())
        if (pref.getString(KEY_DIA, "") != hoje) {
            pref.edit().putString(KEY_DIA, hoje).putInt(KEY_CONCLUIDAS_HOJE, 0).apply()
        }

        val arr = JSONArray()
        passos.forEach { s ->
            arr.put(
                JSONObject().apply {
                    put("titulo", s.titulo)
                    put("feito", s.feito)
                    put("alvo", s.alvo)
                    put("valor", s.valor)
                    put("score", s.score)
                    put("concluida", s.concluida)
                }
            )
        }
        pref.edit().putString(KEY_PLANO, arr.toString()).apply()
    }

    /** Registra uma missão que chegou a 100% agora (chamado pelo CicloTrabalho). */
    fun registrarConclusao(ctx: Context, titulo: String) {
        val pref = p(ctx)
        val hoje = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .format(java.util.Date())
        if (pref.getString(KEY_DIA, "") != hoje) {
            pref.edit().putString(KEY_DIA, hoje).putInt(KEY_CONCLUIDAS_HOJE, 0).apply()
        }
        pref.edit().putInt(KEY_CONCLUIDAS_HOJE, pref.getInt(KEY_CONCLUIDAS_HOJE, 0) + 1).apply()
        ScreenEventLog.registrar("TAREFA", "plano · concluída: ${titulo.take(40)}")
    }

    /** Plano ao vivo para exibir no app (e no card de logs unificado). */
    fun resumo(ctx: Context): String {
        val pref = p(ctx)
        val raw = pref.getString(KEY_PLANO, "").orEmpty()
        if (raw.isBlank()) return "Plano ao vivo: aguardando leitura da página de missões…"
        val arr = try {
            JSONArray(raw)
        } catch (_: Exception) {
            return "Plano ao vivo: montando…"
        }
        if (arr.length() == 0) return "Plano ao vivo: nenhuma missão com valor detectada ainda."

        val foco = pref.getString("foco_missao", "").orEmpty()
        val sb = StringBuilder()
        var pendentes = 0
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val feito = o.optInt("feito")
            val alvo = o.optInt("alvo")
            val pct = if (alvo > 0) (feito * 100 / alvo) else 0
            val titulo = o.optString("titulo").take(38)
            val concluida = o.optBoolean("concluida")
            if (!concluida) pendentes++
            val marca = when {
                concluida -> "✅"
                titulo.startsWith(foco.take(12)) -> "▶"
                else -> "○"
            }
            sb.append("$marca $pct% · $titulo\n")
        }
        val feitasHoje = pref.getInt(KEY_CONCLUIDAS_HOJE, 0)
        sb.append("— $pendentes pendente(s) · $feitasHoje concluída(s) hoje")
        return sb.toString().trimEnd()
    }

    /** Próximo passo do plano (o foco atual), para o log e decisões. */
    fun passoAtual(ctx: Context): String =
        p(ctx).getString("foco_missao", "").orEmpty().ifBlank { "nenhuma oferta priorizada" }
}
