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
 * CÉREBRO LOCAL do Copilot — intenção em PT-BR com:
 *  - Normalização (acentos/pontuação) e pontuação por palavras-chave/frases
 *  - Cálculo aritmético offline
 *  - Geração de ideias
 *  - Relógio/data e status local (XP, trabalhos, sistema)
 *  - Registro e consulta de memórias/notas locais
 *  - Fallback seguro para nuvem quando não souber
 */
object MascotBrain {

    enum class Intencao {
        CALCULAR, IDEIA, HORAS, DATA_HOJE, NOTA_SALVAR, NOTA_LER, STATUS_XP, STATUS_TRABALHO,
        DANCAR, ACENAR, REVERENCIA, PULAR, AJUDA, DESCONHECIDA
    }

    private fun norm(s: String): String = java.text.Normalizer
        .normalize(s.lowercase(java.util.Locale("pt", "BR")), java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "")
        .replace(Regex("[^a-z0-9+\\-*/().,: ]"), " ")
        .replace(Regex("\\s+"), " ").trim()

    private val PALETAS = mapOf(
        Intencao.CALCULAR to listOf("calcular", "quanto e", "quanto da", "conta", "resultado", "somar", "subtrair", "multiplicar", "dividir"),
        Intencao.IDEIA to listOf("ideia", "sugestao", "inspiracao", "me da uma ideia", "me de uma ideia", "sugira", "sugere"),
        Intencao.HORAS to listOf("que horas", "hora certa", "horas sao", "horario", "agora sao"),
        Intencao.DATA_HOJE to listOf("que dia", "data de hoje", "hoje e que dia", "qual a data", "dia e hoje"),
        Intencao.NOTA_SALVAR to listOf("anotar", "anote", "lembra que", "lembrar que", "memorizar", "salva nota", "salvar nota", "registrar que"),
        Intencao.NOTA_LER to listOf("minhas notas", "o que anotei", "o que eu anotei", "ler notas", "listar notas", "ver notas", "lembretes"),
        Intencao.STATUS_XP to listOf("meu nivel", "meu xp", "quanto xp", "meu level", "rank", "progresso"),
        Intencao.STATUS_TRABALHO to listOf("status tarefas", "status trabalho", "como estao as tarefas", "tarefas de hoje", "trabalho automatico", "ciclo de trabalho"),
        Intencao.DANCAR to listOf("dancar", "danca", "dance", "dancando"),
        Intencao.ACENAR to listOf("acenar", "acene", "aceno", "da um oi", "dar oi"),
        Intencao.REVERENCIA to listOf("reverencia", "incline", "se apresentar", "apresentar"),
        Intencao.PULAR to listOf("pular", "pule", "pulando", "salta"),
        Intencao.AJUDA to listOf("ajuda", "help", "comandos", "o que voce faz", "o que vc faz", "como usar")
    )

    /** Pontua cada intenção por frases/palavras-chave normalizadas e sinais fortes. */
    fun detectar(comando: String): Intencao {
        val cmd = norm(comando)
        if (cmd.isBlank()) return Intencao.DESCONHECIDA
        var melhor: Intencao = Intencao.DESCONHECIDA
        var melhorScore = 0
        for ((intencao, palavras) in PALETAS) {
            var score = 0
            for (p in palavras) {
                val pn = norm(p)
                if (pn.isEmpty()) continue
                if (cmd == pn) score += 6
                else if (cmd.contains(pn)) score += if (pn.contains(" ")) 4 else 2
            }
            // sinais fortes: expressão aritmética explícita
            if (intencao == Intencao.CALCULAR && Regex("""\d+\s*[-+*/]\s*\d+""").containsMatchIn(cmd)) score += 4
            if (score > melhorScore) {
                melhorScore = score
                melhor = intencao
            }
        }
        return if (melhorScore >= 3) melhor else Intencao.DESCONHECIDA
    }

    /** Executa intenção detectada. Retorna true se tratou localmente. */
    fun executar(
        context: Context,
        comando: String,
        intencao: Intencao,
        voice: SmartAudioCopilotEngine
    ): Boolean {
        when (intencao) {
            Intencao.CALCULAR -> {
                val expr = extrairExpressao(comando)
                val r = Calcular.calcular(expr)
                voice.speak(if (r != null) "O resultado de $expr é ${formatarNumero(r)}." else "Não consegui calcular isso. Tente algo como 12 vezes 3 ou (10+5)/3.")
                return true
            }
            Intencao.IDEIA -> {
                voice.speak("Minha ideia: " + IDEIAS.random() + ".")
                return true
            }
            Intencao.HORAS -> {
                val agora = java.util.Calendar.getInstance()
                val h = agora.get(java.util.Calendar.HOUR_OF_DAY)
                val m = agora.get(java.util.Calendar.MINUTE)
                voice.speak("Agora são %02d:%02d.".format(h, m))
                return true
            }
            Intencao.DATA_HOJE -> {
                val hoje = try {
                    java.text.SimpleDateFormat("EEEE, dd 'de' MMMM 'de' yyyy", java.util.Locale("pt", "BR")).format(java.util.Date())
                } catch (_: Exception) { "hoje" }
                voice.speak("Hoje é $hoje.")
                return true
            }
            Intencao.NOTA_SALVAR -> {
                val conteudo = extrairConteudoNota(comando)
                if (conteudo.isBlank()) {
                    voice.speak("O que você quer que eu anote?")
                    return true
                }
                try {
                    val db = NeuralMemoryDatabase(context)
                    db.storeMemory("NOTA", conteudo.take(500))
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
                    else voice.speak("Suas últimas notas: " + recentes.joinToString(" | "))
                } catch (_: Exception) {
                    voice.speak("Sem acesso às suas notas agora.")
                }
                return true
            }
            Intencao.STATUS_XP -> {
                try {
                    val stats = MascotGamerProgression.getStats(context)
                    voice.speak("Nível ${stats.level}, ${stats.currentXp} de XP. ${stats.rankTitle}.")
                } catch (_: Exception) {
                    voice.speak("Não consegui ler seu nível agora.")
                }
                return true
            }
            Intencao.STATUS_TRABALHO -> {
                try {
                    val w = WatchToEarnEngine.statusDetalhado(context)
                    val c = CicloTrabalho.status(context)
                    voice.speak(("Trabalhos: $w. Ciclo: $c").take(350))
                } catch (_: Exception) {
                    voice.speak("Não consegui ler o status dos trabalhos agora.")
                }
                return true
            }
            Intencao.AJUDA -> {
                voice.speak("Posso calcular contas, dar ideias, dizer hora e data, anotar e ler notas, informar seu XP e status dos trabalhos, além de dançar, acenar ou pular. Para abrir apps, mercado, visão da tela ou ordens, use os comandos do copilot.")
                return true
            }
            else -> return false
        }
    }

    private fun extrairConteudoNota(comando: String): String {
        val original = comando.trim()
        val padroes = listOf(
            Regex("""(?i)\b(?:anotar|anote|memorizar|registrar)\s*(?:que|:)?\s*(.+)"""),
            Regex("""(?i)\b(?:lembrar|lembra)\s*(?:que|de|:)?\s*(.+)"""),
            Regex("""(?i)\b(?:salvar nota|salva nota)\s*(?:que|:)?\s*(.+)""")
        )
        for (r in padroes) {
            val m = r.find(original)
            val g = m?.groupValues?.getOrNull(1)?.trim().orEmpty()
            if (g.isNotBlank()) return g.trimEnd('.', '!', ' ')
        }
        return ""
    }

    private fun extrairExpressao(cmd: String): String {
        val normalizado = cmd.lowercase(java.util.Locale("pt", "BR"))
            .replace("x", "*")
            .replace("×", "*")
            .replace("÷", "/")
            .replace("vezes", "*")
            .replace("multiplicado por", "*")
            .replace("dividido por", "/")
            .replace("mais", "+")
            .replace("menos", "-")
            .replace(",", ".")
        val match = Regex("""[0-9][0-9\s.+\-*/()]*[0-9)]""").find(normalizado)
        return match?.value?.replace(Regex("\\s+"), "") ?: normalizado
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
