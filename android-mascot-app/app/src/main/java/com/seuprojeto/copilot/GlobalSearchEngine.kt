/**
 * Motor de busca global (indexação leve em memória).
 * Versão robusta/compilável integrada aos catálogos expandidos do projeto.
 */
package com.seuprojeto.copilot

import android.content.Context
import android.util.Log
import java.util.Locale

data class SearchResult(
    val tipo: String,
    val titulo: String,
    val subtitulo: String?,
    val score: Float,
    val extra: Map<String, Any?>? = null
)

enum class TipoItem(val id: String) {
    SKIN("skin"),
    APARENCIA("aparencia"),
    CORPO("corpo"),
    CLASSE("classe"),
    HABILIDADE("habilidade"),
    EFEITO("efeito"),
    VOZ("voz"),
    MISSAO("missao"),
    MAPA("mapa"),
    RADAR("radar"),
    TOPICO("topico"),
    CONFIG("config")
}

data class SearchItem(
    val tipo: String,
    val titulo: String,
    val subtitulo: String?,
    val score: Float,
    val extra: Map<String, Any?>? = null,
    val idInterno: String,
    val moduloOrigem: String
)

class GlobalSearchEngine private constructor() {

    private val indexedItems = mutableListOf<SearchItem>()
    private var isInitialized = false
    private val observadores = mutableSetOf<(SearchItem) -> Unit>()

    companion object {
        @Volatile private var _instance: GlobalSearchEngine? = null
        val instance: GlobalSearchEngine
            get() = _instance ?: synchronized(this) {
                _instance ?: GlobalSearchEngine().also { _instance = it }
            }
    }

    val indexedList: List<SearchItem> get() = indexedItems.toList()

    fun registrarObservador(observer: (SearchItem) -> Unit) { observadores.add(observer) }
    fun removerObservador(observer: (SearchItem) -> Unit) { observadores.remove(observer) }
    private fun notificar(item: SearchItem) { observadores.forEach { runCatching { it(item) } } }

    fun inicializar(context: Context) {
        if (isInitialized) return
        indexarTodosOsModulos(context)
        isInitialized = true
        Log.i("GlobalSearchEngine", "Índice global inicializado com ${indexedItems.size} itens")
    }

    private fun indexarTodosOsModulos(context: Context) {
        indexedItems.clear()
        indexarAparenciasEClasses()
        indexarVozes(context)
        indexarMundo(context)
        indexarMissoesETopicos(context)
        notificar(SearchItem("indice", "Índice Global Pronto", "${indexedItems.size} itens indexados", 1f, mapOf("total" to indexedItems.size), "-1", "sistema"))
    }

    private fun indexarAparenciasEClasses() {
        MascotAppearanceCatalog.all().forEach { ap ->
            indexedItems.add(SearchItem(
                tipo = TipoItem.APARENCIA.id,
                titulo = ap.name,
                subtitulo = "${ap.gender.label} · ${ap.archetype} · ${ap.rarity.label} · ${ap.element.label} · Nv ${ap.levelReq}",
                score = 1f,
                extra = mapOf("id" to ap.id, "gender" to ap.gender.name, "tipo" to ap.baseTipo.name, "class" to ap.suggestedClassId),
                idInterno = ap.id,
                moduloOrigem = "MascotAppearanceCatalog"
            ))
        }
        MascotRpgCatalog.classes.forEach { c ->
            indexedItems.add(SearchItem(TipoItem.CLASSE.id, c.name, "${c.role} · ${c.description}", 0.95f, mapOf("id" to c.id), c.id, "MascotRpgCatalog"))
        }
        MascotRpgCatalog.skills.forEach { s ->
            indexedItems.add(SearchItem(TipoItem.HABILIDADE.id, s.name, "Nv ${s.levelReq} · ${s.description}", 0.9f, mapOf("id" to s.id, "classId" to s.classId), s.id, "MascotRpgCatalog"))
        }
        MascotRpgCatalog.effects.forEach { e ->
            indexedItems.add(SearchItem(TipoItem.EFEITO.id, e.name, "${e.type} · ${e.rarity.label} · ${e.description}", 0.9f, mapOf("id" to e.id), e.id, "MascotRpgCatalog"))
        }
        MascotCorpo.values().forEach { c ->
            indexedItems.add(SearchItem(TipoItem.CORPO.id, c.rotulo, "Nv ${c.nivelMinimo}", 0.85f, mapOf("id" to c.id), c.id, "MascotCorpo"))
        }
        MascotRoupa.values().forEach { r ->
            indexedItems.add(SearchItem(TipoItem.SKIN.id, r.rotulo, "${r.descricao} · Nv ${r.nivelMinimo}", 0.85f, mapOf("id" to r.id), r.id, "MascotRoupa"))
        }
    }

    private fun indexarVozes(context: Context) {
        VoicePersona.values().forEach { p ->
            indexedItems.add(SearchItem(TipoItem.VOZ.id, p.rotulo, "Persona built-in · pitch ${p.pitch} · rate ${p.rate}", 1f, mapOf("id" to p.id, "builtin" to true), p.id, "VoicePersona"))
        }
        runCatching {
            CustomVoiceLibrary.allProfiles(context).forEach { v ->
                indexedItems.add(SearchItem(TipoItem.VOZ.id, v.name, "${v.sourceType} · ${v.provider} · ${v.language}", 0.9f, mapOf("id" to v.id, "source" to v.source), v.id, "CustomVoiceLibrary"))
            }
        }
        PollinationsFree.VOZES_GRATIS.forEach { v ->
            indexedItems.add(SearchItem(TipoItem.VOZ.id, v, "Pollinations TTS (gratuita)", 0.8f, mapOf("id" to v, "provider" to "pollinations"), v, "PollinationsFree"))
        }
    }

    private fun indexarMundo(context: Context) {
        runCatching {
            MascotWorldSystem.zones(context).forEach { z ->
                indexedItems.add(SearchItem(TipoItem.MAPA.id, z.name, "${z.type} · ${z.description}", 0.9f, mapOf("id" to z.id, "x" to z.x, "y" to z.y), z.id, "MascotWorldSystem"))
            }
            MascotWorldSystem.scanRadar(context).forEach { p ->
                indexedItems.add(SearchItem(TipoItem.RADAR.id, p.label, "${p.kind} · ${p.severity} · ${p.detail}", 0.85f, mapOf("id" to p.id, "angle" to p.angleDeg, "distance" to p.distance), p.id, "MascotWorldSystem"))
            }
        }
    }

    private fun indexarMissoesETopicos(context: Context) {
        runCatching {
            MissionEngine.missoes(context, MissionPeriodo.DIA).forEach { m ->
                indexedItems.add(SearchItem(TipoItem.MISSAO.id, m.titulo, "Dia · ${m.progresso}/${m.alvo} · ${m.descricao}", 0.9f, mapOf("id" to m.id, "periodo" to m.periodo.name), m.id, "MissionEngine"))
            }
        }
        listOf(
            Triple("Robótica Básica", "Fundamentos de robótica para mascotes", "tecnologia"),
            Triple("Automação e Acessibilidade", "Fluxos seguros de automação no Android", "automacao"),
            Triple("Mercado e Indicadores", "Conceitos de análise técnica e dados", "mercado"),
            Triple("Vozes IA", "TTS, personas e vozes personalizadas", "voz"),
            Triple("RPG do Mascote", "Classes, habilidades, efeitos e progressão", "rpg")
        ).forEachIndexed { i, (t, s, c) ->
            indexedItems.add(SearchItem(TipoItem.TOPICO.id, t, s, 0.8f, mapOf("categoria" to c), "topico_$i", "BibliotecaConhecimento"))
        }
    }

    fun buscar(query: String): List<SearchItem> {
        if (query.isBlank()) return indexedItems.sortedByDescending { it.score }
        val q = query.trim().lowercase(Locale.getDefault())
        val out = mutableListOf<SearchItem>()
        indexedItems.forEach { item ->
            val titulo = item.titulo.lowercase(Locale.getDefault()).contains(q)
            val sub = item.subtitulo?.lowercase(Locale.getDefault())?.contains(q) == true
            val extra = item.extra?.values?.any { it?.toString()?.lowercase(Locale.getDefault())?.contains(q) == true } == true
            val mod = item.moduloOrigem.lowercase(Locale.getDefault()).contains(q)
            if (titulo || sub || extra || mod) {
                var s = item.score
                if (titulo) s += 0.2f
                if (sub) s += 0.1f
                if (extra) s += 0.1f
                if (mod) s += 0.05f
                out.add(item.copy(score = s.coerceAtMost(1f)))
            }
        }
        return out.sortedByDescending { it.score }
    }

    fun filtrarPorTipo(tipo: TipoItem): List<SearchItem> = indexedItems.filter { it.tipo == tipo.id }

    fun obterPorId(idInterno: String, modulo: String? = null): SearchItem? =
        indexedItems.firstOrNull { it.idInterno == idInterno && (modulo == null || it.moduloOrigem == modulo) }

    fun reset() {
        indexedItems.clear()
        isInitialized = false
        Log.i("GlobalSearchEngine", "Índice global resetado")
    }
}