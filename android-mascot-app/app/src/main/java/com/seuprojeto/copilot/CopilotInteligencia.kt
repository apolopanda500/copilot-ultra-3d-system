/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Camada de Inteligência do ciclo)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 * Raciocínio local do assistente para decidir o próximo passo do ciclo:
 * coleta > missão prioritária > seção > assistir > avançar feed > pausa.
 * Baseado em regras aprendidas (memória) e no estado real da tela.
 * ============================================================================
 */

package com.seuprojeto.copilot

object CopilotInteligencia {

    /** Ações possíveis no ciclo (ordem de prioridade do raciocínio). */
    enum class Acao(val rotulo: String) {
        COLETAR("coletar recompensa"),
        MISSAO("missão"),
        SECAO("abrir seção"),
        ASSISTIR("assistir vídeo"),
        AVANCAR("avançar feed"),
        ESPERA_AD("aguardar/fechar anúncio"),
        PAUSA("pausar ciclo");

        val prioridade: Int
            get() = when (this) {
                COLETAR -> 100
                MISSAO -> 90
                SECAO -> 70
                ASSISTIR -> 55
                AVANCAR -> 40
                ESPERA_AD -> 99
                PAUSA -> 0
            }
    }

    fun escolher(
        coleta: Boolean,
        missao: Boolean,
        secao: Boolean,
        assistir: Boolean,
        avancar: Boolean,
        ad: Boolean,
        boost: Boolean
    ): Acao {
        if (ad) return Acao.ESPERA_AD
        if (coleta) return Acao.COLETAR
        if (missao) return Acao.MISSAO
        if (secao) return Acao.SECAO
        if (assistir) return Acao.ASSISTIR
        if (avancar) return Acao.AVANCAR
        if (boost) return Acao.AVANCAR // booster: sempre avança enquanto não há ação mais valiosa
        return Acao.PAUSA
    }
}
