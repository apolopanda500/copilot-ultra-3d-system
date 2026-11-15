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
 * TIPOS DE MASCOTE (silhuetas desenhadas no Canvas).
 *
 * Cada tipo tem seu "cenário" desenhado no Canvas - sem imagens externas,
 * sem peso extra no APK.
 */
public enum TiposMascote {
    ROBO("Robô"),
    GATA("Gata"),
    DRAGAO("Dragão"),
    ALIEN("Alienígena"),
    ASTRONAUTA("Astronauta"),
    ANJO("Anjo"),
    NINJA("Ninja"),
    CIBORGUE("Ciborgue"),
    FADA("Fada"),
    DEMONIO("Demônio"),
    SAMURAI("Samurai"),
    MAGO("Mago");

    public final String rotulo;

    TiposMascote(String rotulo) {
        this.rotulo = rotulo;
    }

    public static TiposMascote porNome(String nome) {
        if (nome == null) return ROBO;
        for (TiposMascote t : values()) {
            if (t.name().equalsIgnoreCase(nome.trim())) return t;
        }
        return ROBO;
    }
}
