/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * ============================================================================
 * CICLO VIDA — cadeia completa de vida real, infinita e renovável.
 *
 * Domínios (áreas da vida) que o assistente percorre em ciclos infinitos:
 *   TRABALHO, APRENDIZADO, ANUNCIOS, MISSOES, SOCIAL, SAUDE, NEGOCIOS.
 * Cada dia (00:00 SP) reseta os contadores e renova o ciclo.
 * Gestos humanos reais, riscos e operações existenciais são tratados por domínio.
 * ============================================================================
 */
package com.seuprojeto.copilot

import android.content.Context
import android.util.Log

object CicloVida {

    private const val TAG = "CicloVida"
    private const val PREFS = "copilot_vida"

    enum class Dominio(val rotulo: String) {
        TRABALHO("Trabalho"),
        APRENDIZADO("Aprendizado"),
        ANUNCIOS("Anúncios"),
        MISSOES("Missões"),
        SOCIAL("Social"),
        SAUDE("Saúde"),
        NEGOCIOS("Negócios");
    }

    private val ORDEM = listOf(
        Dominio.TRABALHO, Dominio.MISSOES, Dominio.ANUNCIOS,
        Dominio.APRENDIZADO, Dominio.SOCIAL, Dominio.SAUDE, Dominio.NEGOCIOS
    )

    private fun p(ctx: Context): android.content.SharedPreferences =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun dominioAtual(ctx: Context): Dominio {
        val dia = MissionEngine.hojeSP()
        val key = p(ctx).getString("dia", "")
        if (key != dia) {
            // renovação diária: reset do ciclo
            p(ctx).edit()
                .putString("dia", dia)
                .putInt("idx_dominio", 0)
                .putLong("ciclos", 0)
                .putLong("ultima_rotacao", System.currentTimeMillis())
                .apply()
            LivingMemory.registrar(ctx, "VIDA", "Novo dia $dia — ciclo renovado.")
        }
        val idx = p(ctx).getInt("idx_dominio", 0).coerceIn(0, ORDEM.size - 1)
        return ORDEM[idx]
    }

    fun avancarDominio(ctx: Context) {
        val idx = p(ctx).getInt("idx_dominio", 0)
        val novo = (idx + 1) % ORDEM.size
        p(ctx).edit()
            .putInt("idx_dominio", novo)
            .putLong("ciclos", p(ctx).getLong("ciclos", 0) + 1)
            .putLong("ultima_rotacao", System.currentTimeMillis())
            .apply()
        Log.i(TAG, "domínio → ${ORDEM[novo].rotulo} · ciclo ${p(ctx).getLong("ciclos", 0)}")
    }

    fun ciclosInfinitos(ctx: Context): Long = p(ctx).getLong("ciclos", 0)

    fun resumo(ctx: Context): String {
        val d = dominioAtual(ctx)
        return "Domínio: ${d.rotulo} · ciclos: ${ciclosInfinitos(ctx)} · dia: ${MissionEngine.hojeSP()}"
    }
}