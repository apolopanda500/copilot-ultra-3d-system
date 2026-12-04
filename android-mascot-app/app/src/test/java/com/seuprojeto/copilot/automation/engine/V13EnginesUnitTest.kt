package com.seuprojeto.copilot.automation.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Testes determinísticos dos motores v13 (camada 100% offline, sem Android runtime).
 */
class V13EnginesUnitTest {

    @Test
    fun traduzTitulosMacroEAlertasParaPtBr() {
        val t = AutoLanguageDetectorAndTranslator
        assertEquals(
            "Folha de Pagamento Não-Agrícola (Payroll)",
            t.traduzirAutomaticamenteParaPtBr("Non-Farm Payrolls")
        )
        assertEquals(
            "Decisão da Taxa de Juros",
            t.traduzirAutomaticamenteParaPtBr("Interest Rate Decision")
        )
        assertEquals(
            "Alto Impacto",
            t.traduzirAutomaticamenteParaPtBr("High Impact")
        )
        assertEquals("Texto já em português", t.traduzirAutomaticamenteParaPtBr("Texto já em português"))
    }

    @Test
    fun detectaIdiomaEstrangeiroCorretamente() {
        val t = AutoLanguageDetectorAndTranslator
        assertTrue(t.detectarIdiomaEstrangeiro("Interest Rate Decision statement"))
        assertFalse(t.detectarIdiomaEstrangeiro("Decisão da taxa de juros hoje"))
    }

    @Test
    fun similaridadeCossenoFuncionaSemDependenciaAndroid() {
        // Valida a matemática base do motor via reflexão (métodos privados puros).
        val motor = SemanticVectorMemoryEngine
        val metodo = SemanticVectorMemoryEngine::class.java
            .getDeclaredMethod("similaridadeCosseno", Map::class.java, Map::class.java)
        metodo.setAccessible(true)
        val idêntico = metodo.invoke(
            motor,
            mapOf<String, Double>("juros" to 1.0, "taxa" to 1.0),
            mapOf<String, Double>("juros" to 1.0, "taxa" to 1.0)
        ) as Double
        val distinto = metodo.invoke(
            motor,
            mapOf<String, Double>("juros" to 1.0),
            mapOf<String, Double>("clima" to 1.0)
        ) as Double
        assertEquals(1.0, idêntico, 0.0001)
        assertEquals(0.0, distinto, 0.0001)
    }
}
