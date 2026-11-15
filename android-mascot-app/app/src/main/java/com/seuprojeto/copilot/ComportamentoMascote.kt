/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * ============================================================================
 * COMPORTAMENTO DO MASCOTE — sabe quando ficar quieto, quando andar, quando
 * interagir. Baseado em presença humana, hora do dia e clima.
 * ============================================================================
 */
package com.seuprojeto.copilot

import android.content.Context
import java.util.Calendar

enum class EstadoMascote { QUIETO, PASSEAR, INTERAGIR, DORMIR }

object ComportamentoMascote {
    fun decidir(ctx: Context): EstadoMascote {
        val s = HumanIdleWatcher.segundosSemHumano()
        val hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        // Noite (22h-6h): dormir/quieto
        if (hora >= 22 || hora < 6) return EstadoMascote.DORMIR
        // Humano ativo: quieto (não atrapalha)
        if (s < 60) return EstadoMascote.QUIETO
        // Ocioso 5-30min: passear
        if (s < 1800) return EstadoMascote.PASSEAR
        // Ocioso >30min: interagir (comentar clima, hora, tarefas)
        return EstadoMascote.INTERAGIR
    }

    fun frase(ctx: Context, estado: EstadoMascote): String = when (estado) {
        EstadoMascote.QUIETO -> "Shh… estou quieto."
        EstadoMascote.PASSEAR -> "Vou dar uma volta pela tela."
        EstadoMascote.INTERAGIR -> {
            val clima = ClimaTempo.buscar()
            if (clima != null) ClimaTempo.dicaSaida(clima) else "Tudo calmo por aqui."
        }
        EstadoMascote.DORMIR -> "Boa noite. Descansando."
    }
}