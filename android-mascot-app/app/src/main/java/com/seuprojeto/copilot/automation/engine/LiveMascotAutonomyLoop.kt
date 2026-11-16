/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Autonomia Viva do Mascote)
 * ============================================================================
 * Loop autonomo: a cada 8-14s escolhe um movimento divertido e, esporadicamente,
 * gera um pensamento espontaneo (injetando o perfil de espelhamento humano).
 * ============================================================================
 */
package com.seuprojeto.copilot.automation.engine

import android.content.Context
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import com.seuprojeto.copilot.data.memory.HumanMirroringEngine
import com.seuprojeto.copilot.ui.design.MascotWeaponsAndMovesFX.ArmaMascote
import com.seuprojeto.copilot.ui.design.MascotWeaponsAndMovesFX.MovimentoDivertido
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

class LiveMascotAutonomyLoop(
    private val context: Context,
    private val onExecutarMovimentoVisual: (MovimentoDivertido) -> Unit,
    private val onFalarEspontaneamente: (String) -> Unit,
    private val humanMirror: HumanMirroringEngine
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var jobVida: Job? = null

    var armaEquipadaAtual: ArmaMascote = ArmaMascote.LAMINA_PLASMA

    fun iniciarVidaPropria(obterModoAtual: () -> String) {
        if (jobVida?.isActive == true) return

        jobVida = scope.launch {
            while (isActive) {
                try {
                    executarPasso()
                } catch (_: Exception) {
                    // Auto-Revive: se qualquer excecao ocorrer, o ciclo se recupera
                    CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Auto-Revive ativado", "Autonomia do mascote restaurada apos falha.")
                }
                delay(Random.nextLong(8_000L, 14_000L))
            }
        }
    }

    private suspend fun executarPasso() {
        val movimentos = listOf(
            MovimentoDivertido.PIRUETA_360,
            MovimentoDivertido.GOLPE_ESPADA,
            MovimentoDivertido.DISPARO_ENERGIA,
            MovimentoDivertido.DANCINHA_VITORIA,
            MovimentoDivertido.MALABARISMO_ORBE,
            MovimentoDivertido.SALTO_ACROBATICO
        )
        val escolhido = movimentos.random()
        onExecutarMovimentoVisual(escolhido)
        armaEquipadaAtual = ArmaMascote.values().filter { it.ativaNoNivel }.random()

        if (Random.nextInt(4) == 0) {
            val frase = gerarFraseEspontanea()
            CentralEventHub.registrar(CategoriaEvento.IA_VOZ, "Pensamento Vivo", frase)
            onFalarEspontaneamente(frase)
        }
    }

    private fun gerarFraseEspontanea(): String {
        val contexto = "Modo: ${context.packageName}"
        val base = humanMirror.gerarPromptDeEspelhamentoHumano()
        val frases = listOf(
            "Bora focar no trade agora, tudo sob controle.",
            "Tudo tranquilo por aqui. Vou observar o mercado com calma.",
            "Bora evoluir. O proximo setup vai ser interessante.",
            "Estou aqui, de olho no canvas da operacao.",
            "Respira fundo e vamos com tudo no proximo ciclo.",
        )
        return frases.random() + " | Espelhamento: " + base.take(90)
    }

    fun encerrar() {
        jobVida?.cancel()
        jobVida = null
        scope.cancel()
    }
}
