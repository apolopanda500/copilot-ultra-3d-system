/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Cerebra Local)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.Context

/**
 * CÉREBRO LOCAL do Copilot — parse de intenção em PT-BR com:
 *  - Detecção por scores de palavras-chave (não por "if solto")
 *  - Cálculo aritmético offline
 *  - Geração de ideias
 *  - Consulta ao relógio / status de XP
 *  - Registro e consulta de memórias locais
 *  - Encaminhamento seguro para a nuvem quando não souber (fallback)
 */
object MascotBrain {

    enum class Intencao {
        CALCULAR, IDEIA, HORAS, NOTA_SALVAR, NOTA_LER, STATUS_XP,
        DANCAR, ACENAR, REVERENCIA, PULAR, AJUDA, DESCONHECIDA
    }

    private val PALETAS = mapOf(
        Intencao.CALCULAR to listOf("calcular", "quanto é", "quanto e", "conta", "resultado", "+", "-", "*", "/"),
        Intencao.IDEIA to listOf("ideia", "sugestão", "sugestao", "inspiracao", "inspiração", "me dá", "me da"),
        Intencao.HORAS to listOf("horas", "que horas", "hora certa", "agora"),
        Intencao.NOTA_SALVAR to listOf("anotar", "lembra", "memorizar", "salva", "registrar"),
        Intencao.NOTA_LER to listOf("o que eu", "listar", "ver minhas", "minhas notas", "lembra disso", "o que anotei"),
        Intencao.STATUS_XP to listOf("meu nível", "meu nivel", "xp", "nível", "nivel"),
        Intencao.DANCAR to listOf("dançar", "danca", "dança", "dance", "dançando"),
        Intencao.ACENAR to listOf("acenar", "acene", "aceno"),
        Intencao.REVERENCIA to listOf("reverencia", "reverência", "incline", "apresentar"),
        Intencao.PULAR to listOf("pular", "pule", "pulando"),
        Intencao.AJUDA to listOf("ajuda", "help", "comandos", "whatsapp", "o que você faz")
    )

    /** Pontua cada intenção pelo número de palavras-chave presentes. */
    fun detectar(comando: String): Intencao {
        val cmd = comando.lowercase(java.util.Locale("pt", "BR"))
        var melhor: Intencao = Intencao.DESCONHECIDA
        var melhorScore = 0
        for ((intencao, palavras) in PALETAS) {
            var score = 0
            for (p in palavras) if (cmd.contains(p)) score += 2
            if (score > melhorScore) {
                melhorScore = score
                melhor = intencao
            }
        }
        return if (melhorScore >= 2) melhor else Intencao.DESCONHECIDA
    }

    /** Executa intencao detectada. Retorna a resposta (null se não souber). */
    fun executar(
        context: Context,
        comando: String,
        intencao: Intencao,
        voice: SmartAudioCopilotEngine
    ): Boolean {
        val cmd = comando.lowercase(java.util.Locale("pt", "BR"))
        when (intencao) {
            Intencao.CALCULAR -> {
                val expr = extrairExpressao(cmd)
                val r = Calcular.calcular(expr)
                voice.speak(if (r != null) "O resultado de $expr é ${formatarNumero(r)}." else "Não consegui calcular isso.")
                return true
            }
            Intencao.IDEIA -> {
                voice.speak("Minha ideia: " + IDEIAS.random() + ".")
                return true
            }
            Intencao.HORAS -> {
                val agora = java.util.Calendar.getInstance()
                voice.speak("Agora são ${agora.get(java.util.Calendar.HOUR_OF_DAY)} e ${agora.get(java.util.Calendar.MINUTE)} minutos.")
                return true
            }
            Intencao.NOTA_SALVAR -> {
                val conteudo = cmd.substringAfter("anotar", "").substringAfter("lembra", "")
                    .substringAfter("salva", "").trim().ifEmpty { cmd }
                try {
                    val db = NeuralMemoryDatabase(context)
                    db.storeMemory("NOTA", conteudo)
                    voice.speak("Anotado: $conteudo")
                } catch (_: Exception) {
                    voice.speak("Não consegui anotar agora.")
                }
                return true
            }
            Intencao.NOTA_LER -> {
                try {
                    val db = NeuralMemoryDatabase(context)
                    val recentes = db.getRecentMemories(5)
                    if (recentes.isEmpty()) voice.speak("Nenhuma nota recente.")
                    else voice.speak("Suas últimas notas: " + recentes.joinToString(", "))
                } catch (_: Exception) {
                    voice.speak("Sem acesso às suas notas agora.")
                }
                return true
            }
            Intencao.STATUS_XP -> {
                try {
                    val stats = MascotGamerProgression.getStats(context)
                    voice.speak("Você está no nível ${stats.level}, com ${stats.currentXp} de XP. ${stats.rankTitle}.")
                } catch (_: Exception) {
                    voice.speak("Não consegui ler seu nível agora.")
                }
                return true
            }
            Intencao.AJUDA -> {
                voice.speak("Posso: calcular contas, dar ideias, dizer as horas, anotar notas, dizer seu XP, dançar, acenar ou pular.")
                return true
            }
            else -> return false
        }
    }

    private fun extrairExpressao(cmd: String): String {
        val match = Regex("""[-+]?[\d\s]*([-+*/()][\d\s.()+\-*/=])+[\d.)]+""").find(cmd)
        return match?.value?.trim() ?: cmd
    }

    private fun formatarNumero(n: Double): String =
        if (n == n.toLong().toDouble()) n.toLong().toString() else "%.2f".format(n)

    private val IDEIAS = listOf(
        "uma rotina de 10 minutos de revisão antes de codar",
        "um teste automatizado para o botão mais usado do app",
        "apagar a função que ninguém usa há 30 dias",
        "um fluxo no celular para responder mensagens sem abrir o chat",
        "uma documentação em 3 linhas do sistema de trades",
        "medir o tempo médio de resposta do Hub Render",
        "um atalho de voz para o próximo trabalho",
        "um checklist de deploy antes de cada push"
    )
}

/** Avalia uma expressão aritmética (ex.: "2 + 3 * 4"). Pública para uso no app. */
fun calcularExpressao(expr: String): Double? = Calcular.calcular(expr)

/** Parser aritmético robusto (+ - * / parênteses). */
private object Calcular {
    fun calcular(expr: String): Double? {
        val tokens = Regex("""\d+(\.\d+)?|[+\-*/()]""").findAll(expr).map { it.value }.toList()
        if (tokens.isEmpty()) return null
        return CalcParser(tokens).parse()
    }
}

private class CalcParser(private val tokens: List<String>) {
    private var pos = 0
    private fun peek(): String? = tokens.getOrNull(pos)
    private fun next(): String? = tokens.getOrNull(pos++)

    fun parse(): Double? {
        val v = parseExpr()
        return if (pos == tokens.size) v else null
    }

    private fun parseExpr(): Double? {
        var v = parseTerm() ?: return null
        while (true) {
            when (peek()) {
                "+" -> { next(); val r = parseTerm() ?: return null; v += r }
                "-" -> { next(); val r = parseTerm() ?: return null; v -= r }
                else -> return v
            }
        }
    }

    private fun parseTerm(): Double? {
        var v = parseFactor() ?: return null
        while (true) {
            when (peek()) {
                "*" -> { next(); val r = parseFactor() ?: return null; v *= r }
                "/" -> { next(); val r = parseFactor() ?: return null; if (r == 0.0) return null; v /= r }
                else -> return v
            }
        }
    }

    private fun parseFactor(): Double? {
        val t = next() ?: return null
        return when (t) {
            "(" -> { val v = parseExpr(); if (next() == ")") v else null }
            "+" -> parseFactor()
            "-" -> parseFactor()?.let { -it }
            else -> t.toDoubleOrNull()
        }
    }
}
