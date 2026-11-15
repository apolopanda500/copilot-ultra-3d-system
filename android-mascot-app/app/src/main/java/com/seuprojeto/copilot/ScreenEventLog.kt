/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Log de eventos da tela em tempo real)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */

package com.seuprojeto.copilot

/** Registro global de eventos reais da tela/apps (thread-safe). */
object ScreenEventLog {

    data class Evento(val tipo: String, val detalhe: String, val ts: Long)

    private val lock = Any()
    private val eventos = mutableListOf<Evento>()

    /** Pacote do app em primeiro plano agora (ou null). */
    @Volatile var appForeground: String? = null
        private set

    fun registrar(tipo: String, detalhe: String = "") {
        synchronized(lock) {
            // Anti-spam: ignora evento idêntico dentro de 2s
            val topo = eventos.firstOrNull()
            if (topo != null && topo.tipo == tipo && topo.detalhe == detalhe &&
                System.currentTimeMillis() - topo.ts < 2000L) return
            eventos.add(0, Evento(tipo, detalhe, System.currentTimeMillis()))
            if (eventos.size > 40) eventos.removeAt(eventos.size - 1)
        }
    }

    fun registrarAppForeground(pacote: String?) {
        if (pacote.isNullOrBlank()) return
        val mudou = appForeground != pacote
        appForeground = pacote
        if (mudou) registrar("APP", pacote)
    }

    fun snapshot(): List<Evento> = synchronized(lock) { eventos.toList() }
}
