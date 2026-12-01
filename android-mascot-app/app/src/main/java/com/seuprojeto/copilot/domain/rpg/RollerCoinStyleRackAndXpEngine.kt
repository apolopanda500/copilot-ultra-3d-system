/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System - RollerCoinStyleRackAndXpEngine
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 *
 * Progressão gamificada inspirada em racks de mineração virtuais: Poder
 * (GH/s -> TH/s -> PH/s), bateria diária, streak, Compute Points (CP) e rigs
 * equipáveis. Tudo 100% local e fictício: nenhuma moeda real, cripto ou
 * pagamento. O XP só é creditado por ações reais, recarga diária e desafios.
 */

package com.seuprojeto.copilot.domain.rpg

import android.content.Context
import com.seuprojeto.copilot.MascotOverlayService
import com.seuprojeto.copilot.automation.engine.BrazilianTemporalChronosEngine
import com.seuprojeto.copilot.automation.engine.RealtimeNotificationCommandCenter
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import com.seuprojeto.copilot.ui.design.LevelEvolution3DVisualSystem
import org.json.JSONArray
import org.json.JSONObject

data class RigVirtualItem(
    val id: String,
    val nome: String,
    val poderBaseGhz: Int,
    val custoCp: Int,
    val raridade: String
)

data class EstadoRollerCoinHud(
    val nivel: Int,
    val xpAtualNoNivel: Int,
    val xpMetaNivel: Int,
    val pctNivel: Int,
    val poderTotalFormatado: String,
    val poderPermanenteGhz: Int,
    val poderTemporarioGhz: Int,
    val poderEfetivoGhz: Int,
    val bateriaPct: Int,
    val computePoints: Int,
    val streakDias: Int,
    val rigsEquipadosIds: List<String>,
    val estagioVisualNome: String,
    val minutosUsoAcumulados: Int
)

object RollerCoinStyleRackAndXpEngine {

    private const val PREFS_RC = "copilot_rollercoin_xp_v13"
    private const val PREFS_UI = "copilot_rollercoin_ui_v14"

    /** Custo em minutos de uso ativo para converter poder em XP persistente. */
    private const val MINUTOS_POR_CONVERSAO = 10

    val CATALOGO_RIGS = listOf(
        RigVirtualItem("RIG_NANO", "Núcleo Nano", 250, 0, "Comum"),
        RigVirtualItem("RIG_TURBO", "Turbina Ciano X2", 600, 120, "Raro"),
        RigVirtualItem("RIG_QUANTUM", "Matriz Quântica 3D", 1400, 350, "Épico"),
        RigVirtualItem("RIG_OMEGA", "Reator Ômega Astral", 3200, 800, "Lendário")
    )

    /** Inicializa o rack padrão (Núcleo Nano + 100% bateria) na primeira abertura. */
    fun garantirEstadoInicial(context: Context) {
        val sp = context.getSharedPreferences(PREFS_RC, Context.MODE_PRIVATE)
        if (!sp.getBoolean("inicializado_rc", false)) {
            val rigsIniciais = JSONArray().put("RIG_NANO").toString()
            val hoje = obterDataHojeRj()
            sp.edit()
                .putBoolean("inicializado_rc", true)
                .putString("rigs_possuidos_json", rigsIniciais)
                .putString("rigs_equipados_json", rigsIniciais)
                .putInt("bateria_pct", 100)
                .putInt("compute_points", 50)
                .putInt("streak_dias", 1)
                .putString("ultimo_dia_recarga_rj", hoje)
                .putString("ultimo_dia_decaimento_rj", hoje)
                .putString("boosts_ativos_json", "[]")
                .putInt("minutos_uso_total", 0)
                .putLong("ultimo_pulso_uso_ms", 0L)
                .apply()
        }
        atualizarDecaimentoDiarioBateria(context)
    }

    private fun obterDataHojeRj(): String =
        try {
            BrazilianTemporalChronosEngine.obterSnapshotTemporalAtual()
                .dataHoraFormatada.substringBefore(" ")
        } catch (_: Exception) {
            java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                .format(java.util.Date())
        }

    /** Bateria cai 15% por dia de inatividade, com piso de 20%. */
    private fun atualizarDecaimentoDiarioBateria(context: Context) {
        val sp = context.getSharedPreferences(PREFS_RC, Context.MODE_PRIVATE)
        val hoje = obterDataHojeRj()
        val ultimoDia = sp.getString("ultimo_dia_decaimento_rj", "") ?: ""
        if (ultimoDia != hoje) {
            val batAtual = (sp.getInt("bateria_pct", 100) - 15).coerceAtLeast(20)
            sp.edit()
                .putInt("bateria_pct", batAtual)
                .putString("ultimo_dia_decaimento_rj", hoje)
                .apply()
        }
    }

    /**
     * Recarga diária gratuita: restaura 100% da bateria, avança o streak e
     * concede uma recompensa fixa de uso diário. Uma vez por dia.
     */
    fun recarregarEnergiaDiaria(context: Context): String {
        garantirEstadoInicial(context)
        val sp = context.getSharedPreferences(PREFS_RC, Context.MODE_PRIVATE)
        val hoje = obterDataHojeRj()
        val ultimoDiaRecarga = sp.getString("ultimo_dia_recarga_rj", "") ?: ""
        val jaRecarregouHoje = (ultimoDiaRecarga == hoje && sp.getInt("bateria_pct", 100) >= 100)

        if (jaRecarregouHoje) {
            return "⚡ Bateria já está em 100% hoje! Volte amanhã para manter o streak."
        }

        val novoStreak = if (ultimoDiaRecarga != hoje) {
            sp.getInt("streak_dias", 1).coerceAtLeast(1) + 1
        } else {
            sp.getInt("streak_dias", 1)
        }
        val novosCp = sp.getInt("compute_points", 0) + 15

        sp.edit()
            .putInt("bateria_pct", 100)
            .putInt("streak_dias", novoStreak)
            .putInt("compute_points", novosCp)
            .putString("ultimo_dia_recarga_rj", hoje)
            .apply()

        MasterProgressionSystem.adicionarXp(context, 15, "Recarga Diária do Rack")
        CentralEventHub.registrar(
            CategoriaEvento.SISTEMA,
            "Energia 100% Recarregada",
            "Streak: ${novoStreak}d · +15 XP · +15 CP"
        )
        return "⚡ Energia restaurada para 100%! Streak: ${novoStreak} dia(s) · +15 XP e +15 CP ganhos."
    }

    /**
     * Cada tarefa real executada concede poder temporário (24h), XP e CP.
     * O XP/CP é ajustado pela distribuição de poder e pela eficiência da bateria.
     */
    fun registrarAtividadeComPoder(
        context: Context,
        nomeAcao: String,
        poderBonusGhz: Int,
        xpBase: Int,
        cpGanho: Int
    ): String {
        garantirEstadoInicial(context)
        val sp = context.getSharedPreferences(PREFS_RC, Context.MODE_PRIVATE)
        val agora = System.currentTimeMillis()
        val expiraEm = agora + 24L * 60L * 60L * 1000L

        // Mantém apenas boosts ainda válidos e adiciona o novo.
        val arr = JSONArray(sp.getString("boosts_ativos_json", "[]"))
        val limpo = JSONArray()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            if (obj.optLong("expira_ms", 0L) > agora) limpo.put(obj)
        }
        limpo.put(JSONObject().put("ghz", poderBonusGhz).put("expira_ms", expiraEm))

        val batPct = sp.getInt("bateria_pct", 100)
        val multBateria = (batPct / 100f).coerceIn(0.2f, 1.0f)

        val modo = context.getSharedPreferences(PREFS_UI, Context.MODE_PRIVATE)
            .getString("power_distribution", "50% XP / 50% CP") ?: "50% XP / 50% CP"
        val (fatorXp, fatorCp) = when (modo) {
            "100% XP 3D" -> 2.0f to 0.5f
            "100% CP Rigs" -> 0.5f to 2.0f
            else -> 1.0f to 1.0f
        }

        val xpFinal = (xpBase * multBateria * fatorXp).toInt().coerceAtLeast(1)
        val cpFinal = (cpGanho * fatorCp).toInt().coerceAtLeast(1)
        val novosCp = sp.getInt("compute_points", 0) + cpFinal

        sp.edit()
            .putString("boosts_ativos_json", limpo.toString())
            .putInt("compute_points", novosCp)
            .apply()

        val nivelAntes = MasterProgressionSystem.obterNivel(context)
        MasterProgressionSystem.adicionarXp(context, xpFinal, nomeAcao)
        val nivelDepois = MasterProgressionSystem.obterNivel(context)

        val hud = obterEstadoHud(context)
        if (nivelDepois > nivelAntes) {
            try { MascotOverlayService.instance?.aplicarConfiguracoes() } catch (_: Exception) {}
            RealtimeNotificationCommandCenter.atualizarProgressoEmTempoReal(
                context,
                "LEVEL UP! Nível $nivelDepois (${hud.estagioVisualNome})",
                "Poder Total: ${hud.poderTotalFormatado} · +$cpFinal CP",
                100
            )
            return "🏆 LEVEL UP! Nível $nivelDepois (${hud.estagioVisualNome})!\n" +
                "⚡ +${poderBonusGhz} GH/s (24h) · +$xpFinal XP (${hud.pctNivel}%) · +$cpFinal CP"
        }

        return "⚡ +${poderBonusGhz} GH/s (Total: ${hud.poderTotalFormatado}) · " +
            "+$xpFinal XP (${hud.pctNivel}%) · +$cpFinal CP"
    }

    /**
     * Converte uso real do app em XP persistente: a cada 10 minutos de uso
     * ativo acumulado, o poder total é convertido em XP (sem clique livre).
     */
    fun registrarTempoDeUsoAtivo(context: Context): String? {
        garantirEstadoInicial(context)
        val sp = context.getSharedPreferences(PREFS_RC, Context.MODE_PRIVATE)
        val agora = System.currentTimeMillis()
        val ultimo = sp.getLong("ultimo_pulso_uso_ms", 0L)
        if (ultimo <= 0L) {
            sp.edit().putLong("ultimo_pulso_uso_ms", agora).apply()
            return null
        }
        val deltaMin = ((agora - ultimo) / 60_000L).toInt().coerceIn(0, 30)
        if (deltaMin <= 0) return null

        var acumulado = sp.getInt("minutos_uso_acumulados", 0) + deltaMin
        sp.edit()
            .putLong("ultimo_pulso_uso_ms", agora)
            .putInt("minutos_uso_total", sp.getInt("minutos_uso_total", 0) + deltaMin)
            .putInt("minutos_uso_acumulados", acumulado)
            .apply()

        if (acumulado < MINUTOS_POR_CONVERSAO) return null

        val ciclos = acumulado / MINUTOS_POR_CONVERSAO
        acumulado -= ciclos * MINUTOS_POR_CONVERSAO
        sp.edit().putInt("minutos_uso_acumulados", acumulado).apply()

        val hud = obterEstadoHud(context)
        val xpConvertido = (ciclos * (5 + hud.poderEfetivoGhz / 400)).coerceIn(5, 200)
        MasterProgressionSystem.adicionarXp(context, xpConvertido, "Conversão de uso ativo")
        CentralEventHub.registrar(
            CategoriaEvento.SISTEMA,
            "Poder convertido em XP",
            "${ciclos * MINUTOS_POR_CONVERSAO} min ativos · +$xpConvertido XP · ${hud.poderTotalFormatado}"
        )
        return "⚡ +$xpConvertido XP convertidos de ${ciclos * MINUTOS_POR_CONVERSAO} min de uso ativo."
    }

    /** Desbloqueia e/ou equipa um rig virtual usando Compute Points (CP). */
    fun desbloquearOuEquiparRig(context: Context, rigId: String): String {
        garantirEstadoInicial(context)
        val rig = CATALOGO_RIGS.firstOrNull { it.id == rigId } ?: return "Rig não encontrado."
        val sp = context.getSharedPreferences(PREFS_RC, Context.MODE_PRIVATE)

        val possuidos = jsonParaLista(sp.getString("rigs_possuidos_json", "[]")).toMutableSet()
        val equipados = jsonParaLista(sp.getString("rigs_equipados_json", "[]")).toMutableList()

        if (!possuidos.contains(rig.id)) {
            val cpAtual = sp.getInt("compute_points", 0)
            if (cpAtual < rig.custoCp) {
                return "🔒 Faltam ${rig.custoCp - cpAtual} CP para desbloquear ${rig.nome} (use o Terminal/Mercado para ganhar CP)."
            }
            possuidos.add(rig.id)
            sp.edit().putInt("compute_points", cpAtual - rig.custoCp).apply()
        }

        if (!equipados.contains(rig.id)) {
            if (equipados.size >= 4) equipados.removeAt(0)
            equipados.add(rig.id)
        }

        sp.edit()
            .putString("rigs_possuidos_json", JSONArray(possuidos.toList()).toString())
            .putString("rigs_equipados_json", JSONArray(equipados).toString())
            .apply()

        val hud = obterEstadoHud(context)
        CentralEventHub.registrar(
            CategoriaEvento.SISTEMA,
            "Rig Equipado: ${rig.nome}",
            "Poder Total: ${hud.poderTotalFormatado}"
        )
        return "🖥️ ${rig.nome} (+${rig.poderBaseGhz} GH/s) equipado no Rack! Poder Total: ${hud.poderTotalFormatado}"
    }

    fun obterEstadoHud(context: Context): EstadoRollerCoinHud {
        garantirEstadoInicial(context)
        val sp = context.getSharedPreferences(PREFS_RC, Context.MODE_PRIVATE)
        val agora = System.currentTimeMillis()

        val equipados = jsonParaLista(sp.getString("rigs_equipados_json", "[]"))
        val poderPerm = equipados.sumOf { id ->
            CATALOGO_RIGS.firstOrNull { it.id == id }?.poderBaseGhz ?: 0
        }

        var poderTemp = 0
        val arr = JSONArray(sp.getString("boosts_ativos_json", "[]"))
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            if (obj.optLong("expira_ms", 0L) > agora) {
                poderTemp += obj.optInt("ghz", 0)
            }
        }

        val batPct = sp.getInt("bateria_pct", 100)
        val poderEfetivo = ((poderPerm + poderTemp) * (batPct / 100f)).toInt()
        val poderStr = formatarPoder(poderEfetivo)

        val nivel = MasterProgressionSystem.obterNivel(context)
        val xpNoNivel = MasterProgressionSystem.obterXpAtual(context)
        val xpMeta = MasterProgressionSystem.NIVEIS_25
            .firstOrNull { it.nivel == nivel }?.xpNecessario ?: 100
        val estagio = LevelEvolution3DVisualSystem.obterEstagioPorNivel(nivel)

        return EstadoRollerCoinHud(
            nivel = nivel,
            xpAtualNoNivel = xpNoNivel,
            xpMetaNivel = xpMeta,
            pctNivel = ((xpNoNivel.toFloat() / xpMeta.coerceAtLeast(1)) * 100f).toInt().coerceIn(0, 100),
            poderTotalFormatado = poderStr,
            poderPermanenteGhz = poderPerm,
            poderTemporarioGhz = poderTemp,
            poderEfetivoGhz = poderEfetivo,
            bateriaPct = batPct,
            computePoints = sp.getInt("compute_points", 0),
            streakDias = sp.getInt("streak_dias", 1),
            rigsEquipadosIds = equipados,
            estagioVisualNome = estagio.nomeEstilo,
            minutosUsoAcumulados = sp.getInt("minutos_uso_acumulados", 0)
        )
    }

    private fun formatarPoder(ghz: Int): String = when {
        ghz >= 1_000_000 -> "%.2f PH/s".format(java.util.Locale.US, ghz / 1_000_000.0)
        ghz >= 1_000 -> "%.2f TH/s".format(java.util.Locale.US, ghz / 1_000.0)
        else -> "$ghz GH/s"
    }

    private fun jsonParaLista(jsonStr: String?): List<String> {
        val out = mutableListOf<String>()
        val arr = try { JSONArray(jsonStr ?: "[]") } catch (_: Exception) { JSONArray() }
        for (i in 0 until arr.length()) {
            val valor = arr.optString(i, "")
            if (valor.isNotBlank()) out.add(valor)
        }
        return out
    }
}
