/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * ============================================================================
 * INTEGRAÇÃO GRATUITA — Pollinations.ai (100% grátis, sem cartão).
 *
 * Imagens (mascote, avatares, roupas, corpos): GET https://gen.pollinations.ai/image/{prompt}?model=...
 * Vozes (TTS): GET https://gen.pollinations.ai/audio/{text}?voice={voice}
 * 3D (corpo): GET https://gen.pollinations.ai/3d/...?model=microsoft/trellis-2
 * Vídeo: GET https://gen.pollinations.ai/video/...
 * Texto/IA: POST /v1/chat/completions
 *
 * Chave gratuita (opcional, aumenta limites): https://enter.pollinations.ai/keys
 * ============================================================================
 */
package com.seuprojeto.copilot

object PollinationsFree {
    private const val BASE = "https://gen.pollinations.ai"

    /** URL de imagem gratuita para avatar/roupa/corpo do mascote. */
    fun imagemUrl(prompt: String, model: String = "black-forest-labs/flux.1-schnell"): String =
        "$BASE/image/${java.net.URLEncoder.encode(prompt, "UTF-8")}?model=$model&width=512&height=512"

    /** URL de voz TTS gratuita. */
    fun vozUrl(texto: String, voz: String = "nova"): String =
        "$BASE/audio/${java.net.URLEncoder.encode(texto, "UTF-8")}?voice=$voz"

    /** URL de modelo 3D gratuito (corpo do mascote). */
    fun modelo3DUrl(prompt: String): String =
        "$BASE/3d/${java.net.URLEncoder.encode(prompt, "UTF-8")}?model=microsoft/trellis-2&resolution=low"

    /** Prompt padrão para gerar roupas/corpos variados do mascote. */
    fun promptMascote(tipo: String, roupa: String, cor: String): String =
        "cute 3D mascot character, $tipo style, wearing $roupa, color $cor, full body, clean background, high quality, game asset"

    /** Lista de vozes gratuitas (Pollinations/OpenAI-compatible). */
    val VOZES_GRATIS = listOf(
        "alloy", "echo", "fable", "onyx", "nova", "shimmer", "ash", "ballad", "coral",
        "sage", "verse", "rachel", "bella", "charlotte", "sarah", "emily", "lily",
        "matilda", "adam", "arnold", "josh", "sam", "daniel", "charlie", "james",
        "george", "brian", "callum", "liam", "fin", "antoni"
    )
}