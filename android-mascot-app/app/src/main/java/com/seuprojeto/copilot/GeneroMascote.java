/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */

package com.seuprojeto.copilot;

/**
 * GÊNERO DO MASCOTE.
 *
 * Influencia o timbre da voz, o nome sugerido e pequenos detalhes visuais
 * (laço, cílios, bigode) desenhados no Canvas.
 */
public enum GeneroMascote {
    FEMININO("Feminino", 1.28f),
    MASCULINO("Masculino", 0.88f),
    NEUTRO("Neutro", 1.05f);

    public final String rotulo;
    public final float tomVozPadrao;

    GeneroMascote(String rotulo, float tomVozPadrao) {
        this.rotulo = rotulo;
        this.tomVozPadrao = tomVozPadrao;
    }

    public static GeneroMascote porNome(String nome) {
        if (nome == null) return NEUTRO;
        for (GeneroMascote g : values()) {
            if (g.name().equalsIgnoreCase(nome.trim())) return g;
        }
        return NEUTRO;
    }
}
