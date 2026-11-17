package com.seuprojeto.copilot.data.memory

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Blindagem de leitura: HTML de erro do Render/servidor ou JSON corrompido
 * nunca deve ser parseado como objeto válido.
 */
@RunWith(RobolectricTestRunner::class)
class SafeReadingGuardTest {

    @Test
    fun parseJsonSeguroRejeitaHtmlDeErroDoServidor() {
        assertNull(SafeReadingGuard.parseJsonSeguro("<html>502 Bad Gateway</html>"))
        assertNull(SafeReadingGuard.parseJsonSeguro("<!DOCTYPE html><html>503</html>"))
        assertNull(SafeReadingGuard.parseJsonSeguro("<html><body>Internal Server Error</body></html>"))
    }

    @Test
    fun parseJsonSeguroRejeitaTextoCorrompidoOuNulo() {
        assertNull(SafeReadingGuard.parseJsonSeguro(null))
        assertNull(SafeReadingGuard.parseJsonSeguro(""))
        assertNull(SafeReadingGuard.parseJsonSeguro("   "))
        assertNull(SafeReadingGuard.parseJsonSeguro("{corrompido"))
        assertNull(SafeReadingGuard.parseJsonSeguro("{chave: sem aspas}"))
        assertNull(SafeReadingGuard.parseJsonSeguro("[]"))
    }

    @Test
    fun parseJsonSeguroAceitaJsonValido() {
        val obj = SafeReadingGuard.parseJsonSeguro("""{"ok":true,"n":5}""")
        assertNotNull(obj)
        assertEquals(true, obj?.getBoolean("ok"))
        assertEquals(5, obj?.getInt("n"))
        val comEspaco = SafeReadingGuard.parseJsonSeguro("  {\"a\": 1}  ")
        assertNotNull(comEspaco)
    }

    @Test
    fun parseJsonArraySeguroAceitaArrayValidoEREjeitaObjeto() {
        assertNull(SafeReadingGuard.parseJsonArraySeguro("{}"))
        assertNull(SafeReadingGuard.parseJsonArraySeguro("not-json"))
        val arr = SafeReadingGuard.parseJsonArraySeguro("""[{"id":1}]""")
        assertNotNull(arr)
        assertEquals(1, arr?.length())
    }

    @Test
    fun parseJsonUmObjetoArrayAmbosCoexistem() {
        // O bug original: servidor devolve HTML de hibernação no lugar de JSON
        val htmlServidor = "<html><head><title>GATEWAY TIMEOUT</title></head><body>504</body></html>"
        assertNull(SafeReadingGuard.parseJsonSeguro(htmlServidor))
        assertNull(SafeReadingGuard.parseJsonArraySeguro(htmlServidor))
    }
}
