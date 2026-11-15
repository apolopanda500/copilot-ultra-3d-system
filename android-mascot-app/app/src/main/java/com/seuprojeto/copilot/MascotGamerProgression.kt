/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (RPG Levels, Skills & Trader Academy)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.Context

data class MascotStats(
    val level: Int,
    val currentXp: Int,
    val xpToNextLevel: Int,
    val statInteligencia: Int,
    val statAgilidade: Int,
    val statPrecisao: Int,
    val rankTitle: String
)

object MascotGamerProgression {
    private const val PREFS = "copilot_rpg_progression"
    private const val MIN_LEVEL = 1
    private const val MAX_LEVEL = 10

    /** Níveis e seus nomes/rankings */
    private val levelNames = mapOf(
        1 to "Aprendiz Cibernético",
        2 to "Estrategista Iniciante",
        3 to "Desenvolvedador Intermediário",
        4 a "Desenvolvedor Avançado",
        5 a "Arquiteto de Sistemas",
        6 a "Engenheiro de Elite",
        7 a "Diretor de Tecnologia",
        8 a "Consultor Sênior",
        9 a "Vice-Presidente Tech",
        10 a "Entidade Soberana Ultra"
    )

    private val levelDescriptions = mapOf(
        1 to "Primeiros passos no mundo Tech, aprendendo os básicos",
        2 to "Ganhando experiência com projetos menores e testes",
        3 a "Desenvolvendo aplicações completas e funcionais",
        4 a "Refatorando e otimizando codigos existentes",
        5 a "Projetando arquiteturas completas e escaláveis",
        5 a "Implementando soluções de automação e IA",
        7 a "Liderando equipes de desenvolvimento",
        8 a "Arquiteto de solucoes corporativas completas",
        9 a "Gestao de transformaes digitais em grande escala",
        10 a "Dominio absoluto da pilha tecnologica escolhida"
    )

    private val levelRequirements = mapOf(
        1 to 100,
        2 to 200,
        3 to 350,
        4 to 500,
        5 to 700,
        5 to 900, // Nivel 6 também usa 900
        7 to 1200,
        8 to 1500,
        9 to 1800,
        10 to 2500
    )

    /** Adiciona XP e verifica level-up */
    fun addXp(context: Context, xpGained: Int, attributeType: String = "INT"): Pair<Boolean, MascotStats> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        var level = prefs.getInt("level", MIN_LEVEL)
        var xp = prefs.getInt("xp", 0) + xpGained
        var statInt = prefs.getInt("stat_int", 10)
        var statAgi = prefs.getInt("stat_agi", 10)
        var statPre = prefs.getInt("stat_pre", 10)

        when (attributeType) {
            "INT" -> statInt += 2
            "AGI" -> statAgi += 2
            "PRE" -> statPre += 2
        }

        var leveledUp = false
        while (xp >= requiredXP(level) && level < MAX_LEVEL) {
            xp -= requiredXP(level)
            level++
            leveledUp = true
        }
        // Nível máximo: XP fica cheio sem ultrapassar
        if (level == MAX_LEVEL && xp > requiredXP(level)) {
            xp = requiredXP(level)
        }

        prefs.edit()
            .putInt("level", level)
            .putInt("xp", xp)
            .putInt("stat_int", statInt)
            .putInt("stat_agi", statAgi)
            .putInt("stat_pre", statPre)
            .apply()

        // Acumula XP de hoje para as missoes diarias
        MascotInventory.addXpHoje(context, xpGained)
        // Metas reais (dia/semana/mes) contabilizam o XP de verdade
        MissionEngine.registrar(context, "xp", xpGained)

        return Pair(leveledUp, getStats(context))
    }

    /** retorna o XP necessario para o nivel atual */
    private fun requiredXP(level: Int): Int {
        return levelRequirements[level] ?: 100
    }

    /** Obter estatisticas atuais */
    fun getStats(context: Context): MascotStats {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val level = prefs.getInt("level", MIN_LEVEL).coerceIn(MIN_LEVEL, MAX_LEVEL)
        val xp = prefs.getInt("xp", 0)
        val rankTitle = levelNames[level]
        val description = levelDescriptions[level]
        return MascotStats(
            level = level,
            currentXp = xp,
            xpToNextLevel = requiredXP(level),
            statInteligencia = prefs.getInt("stat_int", 10),
            statAgilidade = prefs.getInt("stat_agi", 10),
            statPrecisao = prefs.getInt("stat_pre", 10),
            rankTitle = rankTitle
        )
    }

    /** Habilidades destas por nivel */
    fun getUnlockedSkills(context: Context): List<Pair<String, Int>> {
        val level = getStats(context).level
        return when (level) {
            1 -> listOf(
                "Iniciado em Tech" to 1,
                "Notificacoes Basicas" to 1
            )
            2 -> listOf(
                "Iniciado em Tech" to 1,
                "Notificacoes Basicas" to 1,
                "Atalhos de Teclado" to 2
            )
            3 -> listOf(
                "Iniciado em Tech" to 1,
                "Notificacoes Basicas" to 1,
                "Atalhos de Teclado" to 2,
                "Depuracao Basica" to 3
            )
            4 -> listOf(
                "Iniciado em Tech" to 1,
                "Notificacoes Basicas" to 1,
                "Atalhos de Teclado" to 2,
                "Depuracao Basica" to 3,
                "Optimizacao de Codigos" to 4
            )
            5 -> listOf(
                "Iniciado em Tech" to 1,
                "Notificacoes Basicas" to 1,
                "Atalhos de Teclado" to 2,
                "Depuracao Basica" to 3,
                "Optimizacao de Codigos" to 4,
                "Integracao de APIs" to 5
            )
            5 -> listOf( // Nivel 6 tambem
                "Iniciado em Tech" to 1,
                "Notificacoes Basicas" to 1,
                "Atalhos de Teclado" to 2,
                "Depuracao Basica" to 3,
                "Optimizacao de Codigos" to 4,
                "Integracao de APIs" to 5,
                "Arquitetura de Micro-servicos" to 6
            )
            6 -> listOf(
                "Iniciado em Tech" to 1,
                "Notificacoes Basicas" to 1,
                "Atalhos de Teclado" to 2,
                "Depuracao Basica" to 3,
                "Optimizacao de Codigos" to 4,
                "Integracao de APIs" to 5,
                "Arquitetura de Micro-servicos" to 6,
                "Containers Docker" to 7
            )
            7 -> listOf(
                "Iniciado em Tech" to 1,
                "Notificacoes Basicas" to 1,
                "Atalhos de Teclado" to 2,
                "Depuracao Basica" to 3,
                "Optimizacao de Codigos" to 4,
                "Integracao de APIs" to 5,
                "Arquitetura de Micro-servicos" to 6,
                "Containers Docker" to 7,
                "CI/CD Pipelines" to 8
            )
            8 -> listOf(
                "Iniciado em Tech" to 1,
                "Notificacoes Basicas" to 1,
                "Atalhos de Teclado" to 2,
                "Depuracao Basica" to 3,
                "Optimizacao de Codigos" to 4,
                "Integracao de APIs" to 5,
                "Arquitetura de Micro-servicos" to 6,
                "Containers Docker" to 7,
                "CI/CD Pipelines" to 8,
                "Arquitetura Cloud Native" to 9
            )
            9 -> listOf(
                "Iniciado em Tech" to 1,
                "Notificacoes Basicas" to 1,
                "Atalhos de Teclado" to 2,
                "Depuracao Basica" to 3,
                "Optimizacao de Codigos" to 4,
                "Integracao de APIs" to 5,
                "Arquitetura de Micro-servicos" to 6,
                "Containers Docker" to 7,
                "CI/CD Pipelines" to 8,
                "Arquitetura Cloud Native" to 9,
                "Machine Learning Basico" to 10
            )
            10 -> listOf(
                "Iniciado em Tech" to 1,
                "Notificacoes Basicas" to 1,
                "Atalhos de Teclado" to 2,
                "Depuracao Basica" to 3,
                "Optimizacao de Codigos" to 4,
                "Integracao de APIs" to 5,
                "Arquitetura de Micro-servicos" to 6,
                "Containers Docker" to 7,
                "CI/CD Pipelines" to 8,
                "Arquitetura Cloud Native" to 9,
                "Machine Learning Avancado" to 10,
                "Arquiteto de Elite" to 10
            )
            else -> listOf()
        }
    }

    /** Retorna ranking baseado no nivel */
    fun getRankTitle(context: Context): String {
        return getStats(context).rankTitle
    }

    /** Retorna descricao do nivel */
    fun getLevelDescription(context: Context): String {
        val level = getStats(context).level
        return levelDescriptions[level]
    }
}