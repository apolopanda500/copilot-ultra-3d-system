package com.seuprojeto.copilot.automation.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class SmartCommandIntentParserTest {

    @Test
    fun criarAppExtraiPrimeiraPalavraUtilCaseInsensitive() {
        assertEquals(
            "/criarapp financas finanças",
            SmartCommandIntentParser.normalizarComandoNatural("Crie um app de finanças")
        )
        assertEquals(
            "/criarapp salao salão de beleza",
            SmartCommandIntentParser.normalizarComandoNatural("criar app para salão de beleza")
        )
    }

    @Test
    fun imagensEExpressoesRemovemPreposicoesCaseInsensitive() {
        assertEquals("/img gato", SmartCommandIntentParser.normalizarComandoNatural("Desenhe um gato"))
        assertEquals("/img dragão", SmartCommandIntentParser.normalizarComandoNatural("Criar foto de um dragão"))
        assertEquals("/calc 12 * 8", SmartCommandIntentParser.normalizarComandoNatural("Quanto é 12 * 8"))
        assertEquals("/calc (1450 * 0.15) + 85", SmartCommandIntentParser.normalizarComandoNatural("calcule (1450 * 0.15) + 85"))
    }

    @Test
    fun comandosNaturaisAdicionaisRoteiamParaRegistrosReais() {
        assertEquals("/canvas listar", SmartCommandIntentParser.normalizarComandoNatural("meus canvas"))
        assertEquals("/apps", SmartCommandIntentParser.normalizarComandoNatural("meus apps"))
        assertEquals("/backup", SmartCommandIntentParser.normalizarComandoNatural("fazer backup"))
        assertEquals("/restaurar", SmartCommandIntentParser.normalizarComandoNatural("restaurar backup"))
        assertEquals("/modelos", SmartCommandIntentParser.normalizarComandoNatural("listar modelos"))
        assertEquals("/mcp", SmartCommandIntentParser.normalizarComandoNatural("servidores mcp"))
        assertEquals("/git status", SmartCommandIntentParser.normalizarComandoNatural("meus repositórios"))
    }
}
