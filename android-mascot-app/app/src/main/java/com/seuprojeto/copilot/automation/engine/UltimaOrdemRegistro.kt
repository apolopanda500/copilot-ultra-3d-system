package com.seuprojeto.copilot.automation.engine

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Registro LOCAL da última ordem enviada pelo Copilot (/operar).
 *
 * Existe apenas para responder "a ordem saiu?" enquanto o hub nao devolve a
 * confirmacao do MT5. Nao guarda chave, saldo, ticket nem dado de conta — so o
 * payload de envio, o horario e o status do disparo. Leitura pura no Terminal:
 * nao consulta rede e nao mexe em posicao.
 */
object UltimaOrdemRegistro {

    const val STATUS_ENVIADO = "enviado ao hub (sem confirmacao do MT5)"
    const val STATUS_FALHOU = "nao enviado (servico do mascote inativo)"
    const val STATUS_LOCAL = "nao enviado (modo local ativo)"
    const val STATUS_REDE = "falha de rede (nao chegou ao hub)"

    private const val PREF = "copilot_ultima_ordem"
    private const val K_HORA = "hora_ms"
    private const val K_PAYLOAD = "payload"
    private const val K_STATUS = "status"

    data class Ordem(val horaMs: Long, val payload: String, val status: String)

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREF, Context.MODE_PRIVATE)

    /** Grava o disparo. Chamado no exato momento do envio (ou da falha de envio). */
    fun registrar(context: Context, payload: String, status: String) {
        try {
            prefs(context).edit()
                .putLong(K_HORA, System.currentTimeMillis())
                .putString(K_PAYLOAD, payload)
                .putString(K_STATUS, status)
                .apply()
        } catch (_: Exception) {
        }
    }

    fun limpar(context: Context) {
        try {
            prefs(context).edit().clear().apply()
        } catch (_: Exception) {
        }
    }

    /** Refina o status depois da resposta HTTP, sem apagar payload nem horario originais. */
    fun atualizarStatus(context: Context, status: String) {
        try {
            val p = prefs(context)
            if (p.getLong(K_HORA, 0L) <= 0L) return
            p.edit().putString(K_STATUS, status).apply()
        } catch (_: Exception) {
        }
    }

    /** Traduz o codigo HTTP do hub para um status honesto (o hub exige token: 401). */
    fun statusDoHttp(codigo: Int): String = when {
        codigo == 401 || codigo == 403 -> "hub recusou ($codigo - exige token)"
        codigo == 5203 -> "hub sem mercado (5203)"
        codigo in 200..299 -> "hub recebeu; aguardando confirmacao do MT5"
        else -> "hub recusou (HTTP $codigo)"
    }

    fun ler(context: Context): Ordem? {
        val p = prefs(context)
        val hora = p.getLong(K_HORA, 0L)
        val payload = p.getString(K_PAYLOAD, "").orEmpty()
        if (hora <= 0L || payload.isBlank()) return null
        return Ordem(hora, payload, p.getString(K_STATUS, "").orEmpty())
    }

    /** Extrai o token seguinte a uma chave do payload ("ativo", "lote", "alvo_usd"...). */
    private fun campo(payload: String, chave: String): String? {
        val partes = payload.split(" ").filter { it.isNotBlank() }
        val i = partes.indexOf(chave)
        return if (i >= 0) partes.getOrNull(i + 1) else null
    }

    private fun lado(payload: String): String =
        payload.split(" ").filter { it.isNotBlank() }.getOrNull(2)?.uppercase().orEmpty().ifBlank { "?" }

    private fun horaFormatada(ms: Long): String =
        SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale("pt", "BR")).format(Date(ms))

    /** Uma linha curta para encaixar no /status. */
    fun linhaCurta(context: Context): String {
        val o = ler(context) ?: return "nenhuma ordem enviada neste aparelho"
        val ativo = campo(o.payload, "ativo") ?: "?"
        val lote = campo(o.payload, "lote") ?: "?"
        val hora = SimpleDateFormat("HH:mm:ss", Locale("pt", "BR")).format(Date(o.horaMs))
        return "${lado(o.payload)} $ativo $lote · $hora · ${o.status}"
    }

    /** Bloco completo exibido pelo /ordem. */
    fun resumo(context: Context): String {
        val o = ler(context) ?: return "🧾 Nenhuma ordem registrada neste aparelho ainda.\n" +
            "Use /operar <ativo> <compra|venda> <lote> para preparar e enviar."

        val ativo = campo(o.payload, "ativo") ?: "?"
        val lote = campo(o.payload, "lote") ?: "?"
        val alvoUsd = campo(o.payload, "alvo_usd")
        val tpPts = campo(o.payload, "tppts")
        val slPts = campo(o.payload, "slpts")
        val semStop = o.payload.contains("sem_stop")

        val alvoTxt = when {
            alvoUsd != null -> "Alvo: $alvoUsd USD"
            tpPts != null -> "TP: $tpPts pts"
            else -> "Alvo: nao definido (manual)"
        }
        val slTxt = when {
            slPts != null -> "SL: $slPts pts"
            semStop -> "SL: SEM STOP"
            else -> "SL: nao informado"
        }

        return buildString {
            appendLine("🧾 ULTIMA ORDEM ENVIADA (registro local do Copilot)")
            appendLine("• Hora: ${horaFormatada(o.horaMs)} (horario do aparelho)")
            appendLine("• Ativo: $ativo · Lado: ${lado(o.payload)} · Lote: $lote")
            appendLine("• $alvoTxt")
            appendLine("• $slTxt")
            appendLine("• Status: ${o.status}")
            appendLine("• Payload: ${o.payload}")
            appendLine()
            appendLine("⚠️ Isto registra o ENVIO, nao a confirmacao de execucao do MT5.")
            appendLine("   Posicao, preco e P/L reais: MT5 → aba Negociacao/Trade.")
            append("/ordem limpar  → apaga este registro")
        }
    }
}
