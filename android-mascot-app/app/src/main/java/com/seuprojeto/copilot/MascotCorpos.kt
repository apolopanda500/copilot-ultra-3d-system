/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Corpos e Variantes do Mascote)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 *
 * VARIANTES DE CORPOS do mascote - aditivo ao TiposMascote existente.
 * Cada corpo pode ser combinado com roupas (MascotRoupas) e vozes (MascotVozes).
 * Todas as variantes sao geradas com IA gratuita (Pollinations + Puter.ai).
 */

package com.seuprojeto.copilot

/**
 * Corpos disponiveis para o mascote (expandido).
 * Cada corpo tem um prompt base para geracao de imagem IA gratuita.
 */
enum class MascotCorpo(
    val id: String,
    val rotulo: String,
    val promptImagem: String,      /* prompt para gerar imagem deste corpo */
    val promptVoz: String,         /* descricao da voz ideal para este corpo */
    val nivelMinimo: Int = 1,      /* nivel RPG necessario para desbloquear */
) {
    // Corpos basicos (nivel 1)
    ROBO_PEQUENO("robo_pequeno", "Robô Pequeno",
        "cute 3D small robot mascot, white and blue metal, friendly, full body, clean background",
        "voz de robô suave e mecanica", 1),
    GATA_FOFINHA("gata_fofinha", "Gata Fofinha",
        "cute 3D cat girl mascot, fluffy fur, big eyes, friendly, full body, clean background",
        "voz suave e melodica de gata", 1),
    DRAGAO_MIRIM("dragao_mirim", "Dragão Mirim",
        "cute 3D baby dragon mascot, green scales, small wings, friendly, full body, clean background",
        "voz grave e gentil de dragao", 1),

    // Corpos intermediarios (nivel 3-5)
    ALIEN_VERDE("alien_verde", "Alienígena Verde",
        "cute 3D alien mascot, green skin, big black eyes, antenna, friendly, full body, clean background",
        "voz etérea e misteriosa", 3),
    ASTRONAUTA_ESPACO("astronauta_espaco", "Astronauta Espacial",
        "cute 3D astronaut mascot, white space suit, helmet, floating, full body, clean background",
        "voz de comunicacao espacial", 3),
    ANJO_LUMINOSO("anjo_luminoso", "Anjo Luminoso",
        "cute 3D angel mascot, white feathers, golden halo, soft glow, friendly, full body, clean background",
        "voz celestial e armoniosa", 5),

    // Corpos avançados (nivel 7-10)
    NINJA_SOMBRA("ninja_sombra", "Ninja da Sombra",
        "cute 3D ninja mascot, black outfit, mask, shuriken, agile pose, full body, clean background",
        "voz rapida e silenciosa", 7),
    CIBORGUE_DOURADO("ciborgue_dourado", "Ciborgue Dourado",
        "cute 3D cyborg mascot, gold and silver metal parts, glowing circuits, full body, clean background",
        "voz sintetizada poderosa", 7),
    FADA_NATUREZA("fada_natureza", "Fada da Natureza",
        "cute 3D fairy mascot, wings, flower dress, glowing dust, nature theme, full body, clean background",
        "voz delicada e magica", 9),
    SAMURAI_ETERNO("samurai_eterno", "Samurai Eterno",
        "cute 3D samurai mascot, armor, katana, disciplined pose, full body, clean background",
        "voz grave e disciplinada", 9),
    DEMONIO_FOGO("demonio_fogo", "Demônio do Fogo",
        "cute 3D demon mascot, red skin, horns, fire aura, playful, full body, clean background",
        "voz rouca e energetica", 10),
    MAGO_COSMICO("mago_cosmico", "Mago Cósmico",
        "cute 3D wizard mascot, starry robe, staff, cosmic magic, wise, full body, clean background",
        "voz sabia e misteriosa", 10),
}

object MascotCorpos {
    fun porId(id: String?): MascotCorpo =
        MascotCorpo.values().firstOrNull { it.id == id } ?: MascotCorpo.ROBO_PEQUENO

    /** Retorna corpos desbloqueados para um determinado nivel. */
    fun desbloqueadosPara(nivel: Int): List<MascotCorpo> =
        MascotCorpo.values().filter { it.nivelMinimo <= nivel }.sortedBy { it.nivelMinimo }
}
