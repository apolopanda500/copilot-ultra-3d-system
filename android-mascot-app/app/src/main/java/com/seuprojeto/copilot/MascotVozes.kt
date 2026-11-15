/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Vozes IA Gratuitas do Mascote)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 *
 * VOZES gratuitas para o mascote - aditivo ao PollinationsFree existente.
 * Integra Puter.js (TTS ilimitado, sem API key) + Pollinations.ai (TTS gratuito).
 * Todas as vozes sao 100% gratuitas.
 */

package com.seuprojeto.copilot

/**
 * Provedores de voz gratuitos disponiveis.
 */
enum class ProvedorVozGratis(val id: String, val rotulo: String) {
    POLLINATIONS("pollinations", "Pollinations.ai (TTS gratuito)"),
    PUTER_POLLY("puter_polly", "Puter.ai / AWS Polly"),
    PUTER_GEMINI("puter_gemini", "Puter.ai / Google Gemini TTS"),
    PUTER_XAI("puter_xai", "Puter.ai / xAI Grok TTS"),
    PUTER_SPEECHIFY("puter_speechify", "Puter.ai / Speechify"),
}

/**
 * Vozes disponiveis por provedor.
 * Todas gratuitas e sem cartao de credito.
 */
object MascotVozes {

    // Pollinations (vozes OpenAI-compatible)
    val VOZES_POLLINATIONS = listOf(
        "alloy", "echo", "fable", "onyx", "nova", "shimmer",
        "ash", "ballad", "coral", "sage", "verse",
        "rachel", "bella", "charlotte", "sarah", "emily", "lily",
        "matilda", "adam", "arnold", "josh", "sam", "daniel",
        "charlie", "james", "george", "brian", "callum", "liam",
        "fin", "antoni"
    )

    // Puter / AWS Polly
    val VOZES_PUTER_POLLY = listOf(
        "Joanna", "Matthew", "Ivy", "Joey", "Justin", "Kendra", "Kimberly", "Salli"
    )

    // Puter / Gemini TTS
    val VOZES_PUTER_GEMINI = listOf(
        "Puck", "Charon", "Kore", "Fenrir", "Aoede"
    )

    // Puter / xAI Grok TTS
    val VOZES_PUTER_XAI = listOf(
        "eve", "ara", "rex", "sal", "leo"
    )

    // Puter / Speechify
    val VOZES_PUTER_SPEECHIFY = listOf(
        "geffen_32", "dominic_32", "harper_32", "hugh_32", "imogen_32"
    )

    /** Todas as vozes gratuitas (plana). */
    fun todasAsVozes(): List<String> =
        VOZES_POLLINATIONS + VOZES_PUTER_POLLY + VOZES_PUTER_GEMINI +
        VOZES_PUTER_XAI + VOZES_PUTER_SPEECHIFY

    /** Retorna as vozes de um provedor específico. */
    fun vozesDe(provedor: ProvedorVozGratis): List<String> = when (provedor) {
        ProvedorVozGratis.POLLINATIONS -> VOZES_POLLINATIONS
        ProvedorVozGratis.PUTER_POLLY -> VOZES_PUTER_POLLY
        ProvedorVozGratis.PUTER_GEMINI -> VOZES_PUTER_GEMINI
        ProvedorVozGratis.PUTER_XAI -> VOZES_PUTER_XAI
        ProvedorVozGratis.PUTER_SPEECHIFY -> VOZES_PUTER_SPEECHIFY
    }

    /** Voz sugerida para um corpo do mascote. */
    fun vozParaCorpo(corpo: MascotCorpo): String = when (corpo) {
        MascotCorpo.ROBO_PEQUENO -> "Joey"          // voz de robô
        MascotCorpo.GATA_FOFINHA -> "nova"          // voz suave
        MascotCorpo.DRAGAO_MIRIM -> "onyx"          // voz grave
        MascotCorpo.ALIEN_VERDE -> "Puck"           // voz etérea
        MascotCorpo.ASTRONAUTA_ESPACO -> "Matthew"  // voz espacial
        MascotCorpo.ANJO_LUMINOSO -> "Charon"       // voz celestial
        MascotCorpo.NINJA_SOMBRA -> "ash"           // voz rapida
        MascotCorpo.CIBORGUE_DOURADO -> "Kendra"    // voz sintetizada
        MascotCorpo.FADA_NATUREZA -> "bella"        // voz delicada
        MascotCorpo.SAMURAI_ETERNO -> "james"       // voz disciplinada
        MascotCorpo.DEMONIO_FOGO -> "rex"           // voz energetica
        MascotCorpo.MAGO_COSMICO -> "Aoede"         // voz sabia
    }

    /** URL de TTS gratuita (Pollinations). */
    fun urlTtsPollinations(texto: String, voz: String): String =
        "https://gen.pollinations.ai/audio/${java.net.URLEncoder.encode(texto, "UTF-8")}?voice=$voz"

    /** Configuracao de TTS Puter.js (para uso client-side via WebView). */
    fun configTtsPuter(texto: String, voz: String, provedor: ProvedorVozGratis): String {
        val engine = when (provedor) {
            ProvedorVozGratis.PUTER_POLLY -> "polly"
            ProvedorVozGratis.PUTER_GEMINI -> "gemini"
            ProvedorVozGratis.PUTER_XAI -> "xai"
            ProvedorVozGratis.PUTER_SPEECHIFY -> "speechify"
            ProvedorVozGratis.POLLINATIONS -> "polly"
        }
        return """
        puter.ai.txt2speech(\${java.net.URLEncoder.encode(texto, "UTF-8")}, {
          voice: "$voz",
          engine: "$engine",
          provider: "$provedor.id"
        })
        """.trimIndent()
    }
}
