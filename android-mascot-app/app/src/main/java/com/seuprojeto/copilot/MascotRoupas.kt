/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Roupas e Guarda-roupa do Mascote)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 *
 * ROUPAS e TRAJES do mascote - aditivo ao MascotWardrobe existente.
 * Cada traje tem um prompt para geracao de imagem IA gratuita (Pollinations/Puter).
 * Combinaveis com corpos (MascotCorpos) e vozes (MascotVozes).
 */

package com.seuprojeto.copilot

/**
 * Trajes disponiveis para o mascote (expandido).
 * Cada traje altera a aparencia visual do mascote no Canvas/imagem IA.
 */
enum class MascotRoupa(
    val id: String,
    val rotulo: String,
    val descricao: String,
    val corPredominante: String,  /* cor principal para o prompt IA */
    val nivelMinimo: Int = 1,
) {
    // Roupas basicas (nivel 1)
    AVENTUREIRO("aventureiro", "Aventureiro", "roupa de explorador com mochila", "marrom e verde", 1),
    PILOTO("piloto", "Piloto", "macacao de voo com capacete", "laranja e branco", 1),
    COZINHEIRO("cozinheiro", "Cozinheiro", "toca branca e avental", "branco", 1),

    // Roupas intermediarias (nivel 3-5)
    CAVALHEIRO("cavaleiro", "Cavaleiro", "armadura medieval com capa", "prata e vermelho", 3),
    BRUXO("bruxo", "Bruxo", "toga com capuz e varinha", "roxo e preto", 3),
    PIRATA("pirata", "Pirata", "roupa de pirata com tapa-olho e chapéu", "preto e dourado", 5),
    SUPER_HEROI("super_heroi", "Super-Herói", "capoe e maiot escalonado com emblema", "azul e vermelho", 5),

    // Roupas avancadas (nivel 7-10)
    SENHOR_TEMPO("senhor_tempo", "Senhor do Tempo", "toga com relogios e engrenagens", "dourado e azul", 7),
    ICE_QUEEN("ice_queen", "Reina do Gelo", "vestido de gelo e cristal", "azul claro e branco", 7),
    REINA_ELFICA("reina_elfica", "Reina Élfica", "vestido folhado com arco e flecha", "verde esmeralda", 9),
    IMPERADOR("imperador", "Imperador", "armadura imperial com cetro", "roxo e ouro", 9),
    DEUS_COSMICO("deus_cosmico", "Deus Cósmico", "toga estelar com galaxia no tecido", "preto estrelado", 10),
}

object MascotRoupas {
    fun porId(id: String?): MascotRoupa =
        MascotRoupa.values().firstOrNull { it.id == id } ?: MascotRoupa.AVENTUREIRO

    fun desbloqueadasPara(nivel: Int): List<MascotRoupa> =
        MascotRoupa.values().filter { it.nivelMinimo <= nivel }.sortedBy { it.nivelMinimo }

    /** Gera o prompt IA para criar a imagem desta roupa combinada com um corpo. */
    fun promptComCorpo(roupa: MascotRoupa, corpo: MascotCorpo): String =
        "cute 3D mascot character, ${corpo.rotulo}, wearing ${roupa.descricao}, color ${roupa.corPredominante}, full body, clean background, high quality, game asset"
}
