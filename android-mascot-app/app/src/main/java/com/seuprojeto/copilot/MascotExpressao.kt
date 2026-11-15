/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Expressão facial em tempo real)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 * Estado de expressão usado pelo desenho do mascote:
 *  - olharX / olharY .... para onde os olhos apontam (-1..1)
 *  - bocaAbertura ....... 0 = fechada, 1 = falando alto (lip-sync)
 *  - aceno .............. 0 = braços em repouso, 1 = braço levantado
 *  - tempo .............. relógio monotônico em segundos (ondas de animação)
 * ============================================================================
 */

package com.seuprojeto.copilot

class MascotExpressao {
    @JvmField var olharX: Float = 0f
    @JvmField var olharY: Float = 0f
    @JvmField var bocaAbertura: Float = 0f
    @JvmField var aceno: Float = 0f
    @JvmField var tempo: Float = 0f
}
