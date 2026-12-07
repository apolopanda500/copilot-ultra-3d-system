package com.seuprojeto.copilot.automation.engine

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class LiveWorkAndTokenTelemetryTrackerTest {

    @Test
    fun staleExecutionCannotFinishOrCountTokensForNewerExecution() {
        val context: Context = RuntimeEnvironment.getApplication()
        LiveWorkAndTokenTelemetryTracker.resetarContadoresSessao(context)

        val idAntigo = LiveWorkAndTokenTelemetryTracker.iniciarTrabalho(
            context,
            "Tarefa antiga",
            "Processando"
        )
        val idNovo = LiveWorkAndTokenTelemetryTracker.iniciarTrabalho(
            context,
            "Tarefa nova",
            "Processando"
        )
        assertTrue(idNovo > idAntigo)

        val antesDaConclusaoAtrasada = LiveWorkAndTokenTelemetryTracker.obterSnapshot(context)
        LiveWorkAndTokenTelemetryTracker.concluirTrabalho(
            context,
            "resposta atrasada da tarefa antiga",
            idExecucao = idAntigo
        )

        val depoisDaConclusaoAtrasada = LiveWorkAndTokenTelemetryTracker.obterSnapshot(context)
        assertTrue(depoisDaConclusaoAtrasada.emExecucao)
        assertEquals("Tarefa nova", depoisDaConclusaoAtrasada.nomeTrabalhoAtual)
        assertEquals(antesDaConclusaoAtrasada.tokensEntradaSessao, depoisDaConclusaoAtrasada.tokensEntradaSessao)
        assertEquals(antesDaConclusaoAtrasada.tokensSaidaSessao, depoisDaConclusaoAtrasada.tokensSaidaSessao)

        LiveWorkAndTokenTelemetryTracker.concluirTrabalho(
            context,
            "resposta da tarefa nova",
            idExecucao = idNovo
        )
        val concluido = LiveWorkAndTokenTelemetryTracker.obterSnapshot(context)
        assertFalse(concluido.emExecucao)
        assertEquals(100, concluido.progressoPct)
        assertTrue(concluido.tokensSaidaSessao > antesDaConclusaoAtrasada.tokensSaidaSessao)

        LiveWorkAndTokenTelemetryTracker.resetarContadoresSessao(context)
        val resetado = LiveWorkAndTokenTelemetryTracker.obterSnapshot(context)
        assertEquals(0L, resetado.tokensEntradaSessao)
        assertEquals(0L, resetado.tokensSaidaSessao)
        assertEquals(0f, resetado.tokensPorSegundo, 0f)
    }
}
