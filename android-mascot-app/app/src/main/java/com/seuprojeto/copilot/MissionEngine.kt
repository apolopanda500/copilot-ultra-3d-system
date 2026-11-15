/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Missões diárias, semanais e mensais)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 * Metas reais, contadas a partir de eventos reais do aparelho:
 * anúncios fechados, recompensas coletadas, apps usados e comandos executados.
 * O dia vira às 00:00 no horário de São Paulo (America/Sao_Paulo).
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.Context
import java.util.Calendar
import java.util.TimeZone

enum class MissionPeriodo(val rotulo: String) {
    DIA("HOJE"),
    SEMANA("SEMANA"),
    MES("MÊS")
}

data class Missao(
    val id: String,
    val periodo: MissionPeriodo,
    val titulo: String,
    val descricao: String,
    val progresso: Int,
    val alvo: Int,
    val recompensaXp: Int
) {
    val concluida: Boolean get() = progresso >= alvo
    val percentual: Int get() = if (alvo <= 0) 0 else ((progresso * 100) / alvo).coerceIn(0, 100)
}

object MissionEngine {

    private const val PREFS = "copilot_missions"
    private const val TZ_SP = "America/Sao_Paulo"

    fun fusoSP(): TimeZone = TimeZone.getTimeZone(TZ_SP)

    fun calendarioSP(): Calendar = Calendar.getInstance(fusoSP())

    fun fmt(cal: Calendar): String = "%04d%02d%02d".format(
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH)
    )

    fun hojeSP(): String = fmt(calendarioSP())

    /** Próximo reset (00:00 de São Paulo) em millis. */
    fun proximoResetMs(): Long {
        val cal = calendarioSP()
        cal.add(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun horasAteReset(): String {
        val ms = (proximoResetMs() - System.currentTimeMillis()).coerceAtLeast(0)
        val h = ms / 3_600_000
        val m = (ms % 3_600_000) / 60_000
        return "%dh%02d".format(h, m)
    }

    private fun p(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // ---------------- CONTADORES REAIS ----------------

    /** Registra um evento real do dia (ads, tarefas, comandos, xp). */
    fun registrar(ctx: Context, tipo: String, qtd: Int = 1) {
        if (qtd <= 0) return
        val pref = p(ctx)
        val chave = "c_${hojeSP()}_$tipo"
        pref.edit().putInt(chave, pref.getInt(chave, 0) + qtd).apply()
    }

    /** Registra um app diferente usado hoje (para a meta de apps). */
    fun registrarApp(ctx: Context, pacote: String?) {
        if (pacote.isNullOrBlank()) return
        if (pacote == ctx.packageName) return
        if (pacote.startsWith("com.android.systemui")) return
        val pref = p(ctx)
        val chave = "s_${hojeSP()}_apps"
        val atual = pref.getString(chave, "").orEmpty()
            .split(',').filter { it.isNotBlank() }.toMutableList()
        if (atual.contains(pacote)) return
        atual.add(pacote)
        pref.edit().putString(chave, atual.takeLast(80).joinToString(",")).apply()
    }

    /** Soma o contador num período. DIA/SEMANA (seg→dom)/MÊS, sempre em SP. */
    fun progresso(ctx: Context, tipo: String, periodo: MissionPeriodo): Int {
        val pref = p(ctx)
        return diasDoPeriodo(periodo).sumOf { pref.getInt("c_${it}_$tipo", 0) }
    }

    fun appsDistintos(ctx: Context, periodo: MissionPeriodo): Int {
        val pref = p(ctx)
        val set = HashSet<String>()
        diasDoPeriodo(periodo).forEach { dia ->
            pref.getString("s_${dia}_apps", "").orEmpty()
                .split(',').filter { it.isNotBlank() }.forEach { set.add(it) }
        }
        return set.size
    }

    private fun diasDoPeriodo(periodo: MissionPeriodo): List<String> {
        val out = ArrayList<String>(32)
        val cal = calendarioSP()
        when (periodo) {
            MissionPeriodo.DIA -> out.add(fmt(cal))
            MissionPeriodo.SEMANA -> {
                while (cal.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
                    cal.add(Calendar.DAY_OF_MONTH, -1)
                }
                repeat(7) {
                    out.add(fmt(cal))
                    cal.add(Calendar.DAY_OF_MONTH, 1)
                }
            }
            MissionPeriodo.MES -> {
                val ano = cal.get(Calendar.YEAR)
                val mes = cal.get(Calendar.MONTH) + 1
                val total = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                for (dia in 1..total) out.add("%04d%02d%02d".format(ano, mes, dia))
            }
        }
        return out
    }

    // ---------------- MISSÕES ----------------

    fun missoes(ctx: Context, periodo: MissionPeriodo): List<Missao> {
        fun missao(id: String, titulo: String, desc: String, alvo: Int, xp: Int, progresso: Int) =
            Missao(id, periodo, titulo, desc, progresso.coerceAtLeast(0), alvo, xp)

        return when (periodo) {
            MissionPeriodo.DIA -> listOf(
                missao(
                    "dia_ads", "Feche 5 anúncios",
                    "Faxina automática da tela, com espera de segurança.",
                    5, 30, progresso(ctx, "ads", periodo)
                ),
                missao(
                    "dia_tarefas", "Colete 3 recompensas",
                    "Vídeos e recompensas concluídos pelo mascote.",
                    3, 25, progresso(ctx, "tarefas", periodo)
                ),
                missao(
                    "dia_apps", "Use 8 apps diferentes",
                    "O mascote aprende com cada app que você abre.",
                    8, 20, appsDistintos(ctx, periodo)
                ),
                missao(
                    "dia_comandos", "Execute 10 comandos",
                    "Voz ou toque, o copilot executa de verdade.",
                    10, 20, progresso(ctx, "cmds", periodo)
                ),
                missao(
                    "dia_xp", "Meta de 100 XP hoje",
                    "Meta diária do herói.",
                    100, 40, progresso(ctx, "xp", periodo)
                )
            )
            MissionPeriodo.SEMANA -> listOf(
                missao(
                    "sem_ads", "Feche 30 anúncios na semana",
                    "Faxina contínua, dia após dia.",
                    30, 150, progresso(ctx, "ads", periodo)
                ),
                missao(
                    "sem_tarefas", "Colete 20 recompensas",
                    "Automação de recompensas da semana.",
                    20, 120, progresso(ctx, "tarefas", periodo)
                ),
                missao(
                    "sem_comandos", "Execute 50 comandos",
                    "Uso real do copilot durante a semana.",
                    50, 100, progresso(ctx, "cmds", periodo)
                ),
                missao(
                    "sem_xp", "Acumule 500 XP na semana",
                    "Progresso semanal do herói.",
                    500, 200, progresso(ctx, "xp", periodo)
                )
            )
            MissionPeriodo.MES -> listOf(
                missao(
                    "mes_ads", "Feche 120 anúncios no mês",
                    "Faxina total do mês.",
                    120, 500, progresso(ctx, "ads", periodo)
                ),
                missao(
                    "mes_tarefas", "Colete 80 recompensas",
                    "Automação de recompensas do mês.",
                    80, 400, progresso(ctx, "tarefas", periodo)
                ),
                missao(
                    "mes_comandos", "Execute 200 comandos",
                    "Constância de uso no mês.",
                    200, 300, progresso(ctx, "cmds", periodo)
                ),
                missao(
                    "mes_xp", "Acumule 2.000 XP no mês",
                    "Meta mensal do herói.",
                    2000, 600, progresso(ctx, "xp", periodo)
                )
            )
        }
    }

    // ---------------- COLETA (uma vez por período) ----------------

    private fun chaveReivindicadas(periodo: MissionPeriodo): String {
        val cal = calendarioSP()
        return when (periodo) {
            MissionPeriodo.DIA -> "r_dia_${fmt(cal)}"
            MissionPeriodo.SEMANA -> {
                while (cal.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
                    cal.add(Calendar.DAY_OF_MONTH, -1)
                }
                "r_sem_${fmt(cal)}"
            }
            MissionPeriodo.MES -> "r_mes_${cal.get(Calendar.YEAR)}_${cal.get(Calendar.MONTH) + 1}"
        }
    }

    fun reivindicadas(ctx: Context, periodo: MissionPeriodo): Set<String> =
        p(ctx).getString(chaveReivindicadas(periodo), "").orEmpty()
            .split(',').filter { it.isNotBlank() }.toSet()

    /** Marca a missão como coletada. Retorna false se não estava concluída ou já foi coletada. */
    fun reivindicar(ctx: Context, missao: Missao): Boolean {
        if (!missao.concluida) return false
        val atual = reivindicadas(ctx, missao.periodo).toMutableSet()
        if (!atual.add(missao.id)) return false
        p(ctx).edit().putString(chaveReivindicadas(missao.periodo), atual.joinToString(",")).apply()
        return true
    }

    /** Meta do dia: (concluídas, total). */
    fun metaDoDia(ctx: Context): Pair<Int, Int> {
        val lista = missoes(ctx, MissionPeriodo.DIA)
        return Pair(lista.count { it.concluida }, lista.size)
    }

    // ---------------- RESET 00:00 SÃO PAULO ----------------

    /**
     * Garante que os contadores do dia anterior fiquem congelados e o novo dia
     * comece do zero. As chaves já são por data, então o "reset" é atômico;
     * aqui só limpamos as marcações de coleta antigas para não crescer sem fim.
     */
    fun resetarDiaSePreciso(ctx: Context) {
        val pref = p(ctx)
        val hoje = hojeSP()
        if (pref.getString("ultimo_reset_sp", null) == hoje) return
        val edit = pref.edit().putString("ultimo_reset_sp", hoje)
        // Remove chaves de coleta de dias anteriores (mantém as do dia/semana/mês atuais)
        pref.all.keys
            .filter { it.startsWith("r_dia_") && it != "r_dia_$hoje" }
            .forEach { edit.remove(it) }
        edit.apply()
        LivingMemory.garantirDigestDiario(ctx)
    }
}
