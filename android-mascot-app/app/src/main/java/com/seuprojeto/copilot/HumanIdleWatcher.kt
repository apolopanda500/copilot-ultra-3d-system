/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */

package com.seuprojeto.copilot

/**
 * RELÓGIO DE PRESENÇA HUMANA.
 *
 * Marca a última vez que o HUMANO interagiu com o aparelho (toque, rolagem,
 * troca de tela). O mascote usa isso para:
 *  - esperar quieto enquanto o humano está usando o celular;
 *  - depois de N minutos sem ninguém tocar, passear livre pela tela e comentar
 *    o que está vendo ("interações ao vivo").
 *
 * Só conta eventos de outros apps: os toques do próprio copilot não contam.
 */
object HumanIdleWatcher {

    @Volatile
    var lastHumanTouchMs: Long = System.currentTimeMillis()
        private set

    /** Pacote do copilot: os eventos dele não são "presença humana". */
    private var ownPackage: String = "com.seuprojeto.copilot"

    /** Quando o ciclo autônomo está trabalhando, ele mesmo não marca "humano" (suas ações não o afastam). */
    @Volatile
    var autonomoAtivo = false
        private set

    fun marcarAutonomia() {
        autonomoAtivo = true
    }

    fun marcarFimAutonomia() {
        autonomoAtivo = false
    }

    fun configure(packageName: String) {
        ownPackage = packageName
    }

    fun markHuman() {
        lastHumanTouchMs = System.currentTimeMillis()
    }

    fun markHumanIfExternal(packageName: CharSequence?): Boolean {
        val pkg = packageName?.toString().orEmpty()
        if (pkg.isNotEmpty() && pkg == ownPackage) return false
        if (autonomoAtivo) return false // ciclo autônomo em ação: ignora a marca
        markHuman()
        return true
    }

    fun segundosSemHumano(): Long =
        ((System.currentTimeMillis() - lastHumanTouchMs) / 1000L).coerceAtLeast(0L)

    fun minutosSemHumano(): Int = (segundosSemHumano() / 60L).toInt()

    /** Verdadeiro quando já passou o tempo configurado sem toque humano. */
    fun devePassearLivre(): Boolean {
        if (!CopilotSettings.modoLivreQuandoOcioso) return false
        return minutosSemHumano() >= CopilotSettings.minutosParaLivre
    }

    /** Texto curto para o painel de status. */
    fun resumo(): String {
        val s = segundosSemHumano()
        return when {
            s < 60 -> "humano ativo agora"
            s < 3600 -> "${s / 60} min sem toque"
            else -> "${s / 3600} h ${(s % 3600) / 60} min sem toque"
        }
    }
}
