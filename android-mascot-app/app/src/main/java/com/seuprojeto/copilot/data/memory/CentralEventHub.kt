package com.seuprojeto.copilot.data.memory

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.CopyOnWriteArrayList

enum class CategoriaEvento(val badge: String) {
    SISTEMA("SYS"),
    IA_VOZ("IA"),
    MERCADO_MT5("MT5"),
    SOCIAL_RPG("RPG"),
    ALERTA("ALR")
}

data class EventoCentralizado(
    val id: Long,
    val horaBr: String,
    val categoria: CategoriaEvento,
    val titulo: String,
    val detalhe: String
)

/** Central unica de logs, mensagens e avisos de todo o app. */
object CentralEventHub {

    private const val MAX_EVENTOS = 120
    private val listaEventos = CopyOnWriteArrayList<EventoCentralizado>()
    private val ouvintesUi = CopyOnWriteArrayList<() -> Unit>()

    private val sdfBr = SimpleDateFormat("HH:mm:ss", Locale("pt", "BR")).apply {
        timeZone = TimeZone.getTimeZone("America/Sao_Paulo")
    }

    fun registrar(categoria: CategoriaEvento, titulo: String, detalhe: String = "") {
        // Não poluir o console com o mesmo evento repetido consecutivamente (ex.: offline aguardando reconexão)
        val primeiro = listaEventos.firstOrNull()
        if (primeiro != null && primeiro.titulo == titulo.trim() && primeiro.detalhe == detalhe.trim()) return
        val novo = EventoCentralizado(
            id = System.nanoTime(),
            horaBr = sdfBr.format(Date()),
            categoria = categoria,
            titulo = titulo.trim(),
            detalhe = detalhe.trim()
        )
        listaEventos.add(0, novo)
        while (listaEventos.size > MAX_EVENTOS) {
            listaEventos.removeAt(listaEventos.size - 1)
        }
        ouvintesUi.forEach { runCatching { it.invoke() } }
    }

    fun listarPorFiltro(filtro: CategoriaEvento? = null, limite: Int = 30): List<EventoCentralizado> {
        val base = if (filtro == null) listaEventos else listaEventos.filter { it.categoria == filtro }
        return base.take(limite)
    }

    fun limparTudo() {
        listaEventos.clear()
        registrar(CategoriaEvento.SISTEMA, "Terminal de logs limpo pelo usuario.")
    }

    fun inscreverAtualizacao(callback: () -> Unit) {
        if (callback !in ouvintesUi) ouvintesUi.add(callback)
    }

    fun desinscreverAtualizacao(callback: () -> Unit) {
        ouvintesUi.remove(callback)
    }
}
