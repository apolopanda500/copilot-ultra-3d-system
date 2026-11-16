/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System - GlobalLocalizationEngine
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */

package com.seuprojeto.copilot.configuracoes

import java.util.Locale

object GlobalLocalizationEngine {

    enum class IdiomaSuportado { PT, EN, ES }

    fun detectarIdiomaDispositivo(): IdiomaSuportado {
        val lang = Locale.getDefault().language.lowercase(Locale.US)
        return when {
            lang.startsWith("es") -> IdiomaSuportado.ES
            lang.startsWith("en") -> IdiomaSuportado.EN
            else -> IdiomaSuportado.PT
        }
    }

    fun texto(chave: String): String {
        val idioma = detectarIdiomaDispositivo()
        return dicionario[chave]?.get(idioma) ?: dicionario[chave]?.get(IdiomaSuportado.PT) ?: chave
    }

    private val dicionario = mapOf(
        "ABA_NUCLEO" to mapOf(
            IdiomaSuportado.PT to "NÚCLEO",
            IdiomaSuportado.EN to "CORE",
            IdiomaSuportado.ES to "NÚCLEO"
        ),
        "ABA_ARENA_AJUSTES" to mapOf(
            IdiomaSuportado.PT to "ARENA & AJUSTES",
            IdiomaSuportado.EN to "ARENA & SETTINGS",
            IdiomaSuportado.ES to "ARENA Y AJUSTES"
        ),
        "ABA_MERCADO" to mapOf(
            IdiomaSuportado.PT to "MERCADO",
            IdiomaSuportado.EN to "MARKET",
            IdiomaSuportado.ES to "MERCADO"
        ),
        "TITULO_CONQUISTAS" to mapOf(
            IdiomaSuportado.PT to "🏅 TÍTULOS, CONQUISTAS & HABILIDADES",
            IdiomaSuportado.EN to "🏅 TITLES, ACHIEVEMENTS & SKILLS",
            IdiomaSuportado.ES to "🏅 TÍTULOS, LOGROS Y HABILIDADES"
        ),
        "BTN_COMPARTILHAR" to mapOf(
            IdiomaSuportado.PT to "📲 COMPARTILHAR APP GLOBALMENTE",
            IdiomaSuportado.EN to "📲 SHARE APP GLOBALLY",
            IdiomaSuportado.ES to "📲 COMPARTIR APP GLOBALMENTE"
        )
    )
}