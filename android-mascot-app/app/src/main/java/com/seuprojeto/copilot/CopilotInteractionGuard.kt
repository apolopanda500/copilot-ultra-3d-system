/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * ============================================================================
 * PORTÃO ÚNICO DE INTERAÇÃO COM A TELA.
 *
 * Antes deste guard, cada motor (acessibilidade, anúncios, tarefas, gamer,
 * nuvem) tinha o seu próprio "sim" e varios deles nasciam ligados. Resultado:
 * o Copilot apertava coisas na tela sem o humano pedir.
 *
 * Regra agora: para agir na tela do usuario é preciso
 *   1) nao estar em parada de emergencia (isSystemPaused),
 *   2) nao estar parado manualmente ("Parar" / /stop),
 *   3) ter ligado explicitamente "Ações automáticas na tela" nos Ajustes.
 *
 * O mesmo vale para o mascote "começar" toques destinados ao app de baixo:
 * so acontece se "Mascote intercepta toques" estiver ligado.
 * ============================================================================
 */
package com.seuprojeto.copilot

import android.content.Context
import com.seuprojeto.copilot.automation.engine.CopilotMasterStopController

object CopilotInteractionGuard {

    /** Nenhum clique/toque/digitação automático sem consentimento explícito. */
    fun podeAgirNaTela(ctx: Context): Boolean {
        if (CopilotCoreState.isSystemPaused) return false
        if (CopilotMasterStopController.foiParadoManualmente(ctx)) return false
        return CopilotSettings.permiteAcoesAutomaticas
    }

    /** A janela do mascote captura toques apenas se o humano quiser. */
    fun podeCapturarToques(ctx: Context): Boolean {
        if (CopilotMasterStopController.foiParadoManualmente(ctx)) return false
        return CopilotSettings.mascoteInterceptaToques
    }
}
