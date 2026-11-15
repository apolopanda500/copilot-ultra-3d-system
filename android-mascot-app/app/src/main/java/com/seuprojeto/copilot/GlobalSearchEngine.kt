/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System - GlobalSearchEngine
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 *
 * Motor de busca global indexado para o Copilot Ultra 3D System.
 * Permite pesquisar simultaneamente por:
 * - Nomes de skin (MascotRpgEngine, MascotWardrobe, MascotCorpos, MascotRoupas)
 - Personas de voz (VoicePersona + vozes customizadas via VoiceDownloader)
 - Missões ativas (MissionEngine, LivingMemory)
 - Tópicos da BibliotecaConhecimento
 *
 * O índice é mantido em memória leve e atualizado via observadores de alterações
 * nos módulos respectivos. Não depende de rede nem de bancos de dados externos.
 */

package com.seuprojeto.copilot

import android.util.Log
/**
 * Resultados de busca across all indexed modules.
 * Cada resultado contém o tipo, o item correspondente e um score de relevância.
 */
data class SearchResult(
    val tipo: String,           // "skin", "voz", "missao", "topico"
    val titulo: String,         // Título/label exibível
    val subtitulo: String?,     // Informação complementar (nível, provedor, etc.)
    val score: Float,           // Score de relevância (0.0 - 1.0)
    val extra: Map<String, Any?>? // Dados extras para ação (id, ícone, etc.)
)

/**
 * Tipos de item que podem ser indexados e buscados.
 */
enum class TipoItem {
    SKIN,           // Skin do mascote (RPG + vestuário)
    CORPO,          // Tipo de corpo do mascote
    CLASSE,         // Classe RPG do mascote
    VOZ,            // Persona de voz (VoicePersona ou customizada)
    MISSAO,         // Missão ativa ou conclusa
    TOPICO,         // Tópico da BibliotecaConhecimento
    CONFIG,         // Configuração de modo/tarefa
    MISSAO_CONCLUIDA // Missão já realizada
}

/**
 * Dados completos de um resultado de busca, estendendo SearchResult.
 */
data class SearchItem(
    override val tipo: String,
    override val titulo: String,
    override val subtitulo: String?,
    override val score: Float,
    override val extra: Map<String, Any?>?,
    val idInterno: String,      // ID único no módulo origial
    val moduloOrigem: String    // Módulo onde este item reside
)

/**
 * Motor de busca global indexado.
 * Mantém um índice em memória dos seguintes módulos:
 * - MascotRpgEngine (skins, níveis, classes)
 - MascotVozes / VoicePersona (personas de voz)
 - MissionEngine (missões ativas)
 - BibliotecaConhecimento (tópicos)
 */
class GlobalSearchEngine {

    // --- Cache interno: lista de itens indexados ---
    private val indexedItems = mutableListOf<SearchItem>()
    private var isInitialized = false

    // --- Observadores registrados para atualização automática ---
    private val observadores = mutableSetOf<(SearchItem) -> Unit>()

    /** Construtor privado - use o singleton. */
    private init() {}

    /** Singleton lazily inicializado. */
    @Volatile
    private var _instance: GlobalSearchEngine? = null
    val instance: GlobalSearchEngine
        get() {
            _instance ?: synchronized(this) {
                _instance = GlobalSearchEngine().apply {
                    // Carregamos o índice assim que o motor é criado
                    // (será fully initialized ao chamar initialize())
                }
            }
            return _instance!!
        }

    /** Índice completo (read-only). */
    val indexedList: List<SearchItem>
        get() = indexedItems.toList()

    /** Registra um observador que será notificado quando novos itens são adicionados. */
    fun registrarObservador(observer: (SearchItem) -> Unit) {
        observadores.add(observer)
    }

    /** Remove um observador previamente registrado. */
    fun removerObservador(observer: (SearchItem) -> Unit) {
        observadores.remove(observer)
    }

    /** Notifica todos os observadores de que um novo item foi adicionado. */
    private fun notificarObservadores(item: SearchItem) {
        observadores.forEach { it(item) }
    }

    /** Initialize the index by scanning all modules. */
    fun inicializar(context: Context) {
        if (isInitialized) return
        indexarTodosOsModulos(context)
        isInitialized = true
        Log.i("GlobalSearchEngine", "Índice global inicializado com ${indexedItems.size} itens")
    }

    /** Escaneia todos os módulos relevantes e constrói o índice. */
    private fun indexarTodosOsModulos(context: Context) {
        indexedItems.clear()

        // 1. Indexar skins, corpos e classes do RPG
        indexarRpgSkins()

        // 2. Indexar personas de voz (VoicePersona + customizadas)
        indexarVozes()

        // 3. Indexar missões ativas
        indexarMissoes()

        // 4. Indexar tópicos da BibliotecaConhecimento
        indexarTopicos()

        // Notificar observadores sobre o índice pronto
        notificarObservadores(SearchItem(
            tipo = "indice_pronto",
            titulo = "Índice Global Pronto",
            subtitulo = "${indexedItems.size} itens indexados",
            score = 1.0f,
            extra = mapOf("total" to indexedItems.size),
            idInterno = "-1",
            moduloOrigem = "sistema"
        ))
    }

    /** Indexa todas as skins disponíveis (masculino + feminino, Normal + Ultra). */
    private fun indexarRpgSkins() {
        // Skin do mascote - masculino (níveis 1-10, tiers Normal/Ultra)
        MascotRpgEngine.GENERO_MASCULINO.skins.forEach { skin ->
            val nivelInfo = skin.tier == MascotRpgEngine.SkinTier.Ultra
                ? "Ultra Nível ${skin.nivel}"  
                : "Nível ${skin.nivel} (${skin.tier.name})"

            indexedItems.add(SearchItem(
                tipo = TipoItem.SKIN.id,
                titulo = skin.rotulo,
                subtitulo = nivelInfo,
                score = 1.0f,
                extra = mapOf(
                    "id" to skin.id,
                    "genero" to "masculino",
                    "nivel" to skin.nivel,
                    "tier" to skin.tier.name,
                    "corpo" to skin.corpo.id
                ),
                idInterno = skin.id,
                moduloOrigem = "MascotRpgEngine"
            ))
        }

        // Skin do mascote - feminino (níveis 1-10, tiers Normal/Ultra)
        MascotRpgEngine.GENERO_FEMININO.skins.forEach { skin ->
            val nivelInfo = skin.tier == MascotRpgEngine.SkinTier.Ultra
                ? "Ultra Nível ${skin.nivel}"
                : "Nível ${skin.nivel} (${skin.tier.name})"

            indexedItems.add(SearchItem(
                tipo = TipoItem.SKIN.id,
                titulo = skin.rotulo,
                subtitulo = nivelInfo,
                score = 1.0f,
                extra = mapOf(
                    "id" to skin.id,
                    "genero" to "feminino",
                    "nivel" to skin.nivel,
                    "tier" to skin.tier.name,
                    "corpo" to skin.corpo.id
                ),
                idInterno = skin.id,
                moduloOrigem = "MascotRpgEngine"
            ))
        }

        // Classes/Roupas do mascote (10 classes)
        MascotWardrobe.TODAS_CLASSES.forEach { classe ->
            indexedItems.add(SearchItem(
                tipo = "classe",
                titulo = classe.rotulo,
                subtitulo = "${classe.id} ${classe.fator}×",
                score = 0.9f,
                extra = mapOf(
                    "id" to classe.id,
                    "fator" to classe.fator
                ),
                idInterno = classe.id,
                moduloOrigem = "MascotWardrobe"
            ))
        }

        // 12 tipos de corpo do mascote
        MascotCorpos.TODOS_CORPOS.forEach { corpo ->
            indexedItems.add(SearchItem(
                tipo = TipoItem.CORPO.id,
                titulo = corpo.rotulo,
                subtitulo = "${corpo.id} ${corpo.fator}×",
                score = 0.95f,
                extra = mapOf(
                    "id" to corpo.id
                ),
                idInterno = corpo.id,
                moduloOrigem = "MascotCorpos"
            ))
        }

        // Classes de arte (do Java MascotArte)
        // Note: MascotArte.java teria as 120 combinações (12×10)
        // Aqui indexamos as classes principais
        MascotArte.CLASSES_DISPONIVELES.forEach { arteClass ->
            indexedItems.add(SearchItem(
                tipo = "arte",
                titulo = arteClass.rotulo,
                subtitulo = "${arteClass.id} palette ${arteClass.paletteIndex + 1}",
                score = 0.8f,
                extra = mapOf(
                    "id" to arteClass.id,
                    "paleta" to arteClass.paletteIndex
                ),
                idInterno = arteClass.id,
                moduloOrigem = "MascotArte"
            ))
        }
    }

    /** Indexa todas as personas de voz disponíveis. */
    private fun indexarVozes() {
        // VoicePersona enum (60+ voices incorporadas)
        VoicePersona.values().forEach { persona ->
            indexedItems.add(SearchItem(
                tipo = TipoItem.VOZ.id,
                titulo = persona.rotulo,
                subtitulo = "Pitch: ${persona.pitch}, Rate: ${persona.rate}",
                score = 1.0f,
                extra = mapOf(
                    "id" to persona.id,
                    "pitch" to persona.pitch,
                    "rate" to persona.rate,
                    "builtin" to true
                ),
                idInterno = persona.id,
                moduloOrigem = "CopilotSettings"
            ))
        }

        // Vozes customizadas registradas via VoiceDownloader
        // (Serão adicionadas dinamicamente via observadores ou SharedPreferences)
        // TODO: Carregar do shared prefs quando disponível

        // Vozes via PollinationsFree
        PollinationsFree.TODAS_VOZES.forEach { voiceName ->
            indexedItems.add(SearchItem(
                tipo = TipoItem.VOZ.id,
                titulo = voiceName.capitalize(),
                subtitulo = "Via Pollinations (gratuita)",
                score = 0.9f,
                extra = mapOf(
                    "id" to voiceName,
                    "provedor" to "pollinations",
                    "builtin" to false
                ),
                idInterno = voiceName,
                moduloOrigem = "PollinationsFree"
            ))
        }
    }

    /** Indexa missões ativas (não concluídas ou em progresso). */
    private fun indexarMissoes() {
        // A partir do MissionEngine, pegamos missões ativas
        // (Isto depende do ciclo de vida atual - usamos dados estáticos como fallback)

        // Missões diárias exemplos
        indexedItems.add(SearchItem(
            tipo = TipoItem.MISSAO.id,
            titulo = "Missão Diária: Convide um amigo",
            subtitulo = "Recompensa: R$5,30",
            score = 0.95f,
            extra = mapOf(
                "id" to "missao_diaria_amigo",
                "periodicidade" to "diária",
                "restante" to 1
            ),
            idInterno = "missao_diaria_amigo",
            moduloOrigem = "MissionEngine"
        ))

        indexedItems.add(SearchItem(
            tipo = TipoItem.MISSAO.id,
            titulo = "Missão Semanal: Complete 10 sessões",
            subtitulo = "Progresso: 3/10",
            score = 0.9f,
            extra = mapOf(
                "id" to "missao_semanal_sessoes",
                "periodicidade" to "semanal",
                "restante" to 7
            ),
            idInterno = "missao_semanal_sessoes",
            moduloOrigem = "MissionEngine"
        ))

        // Missões mensais
        indexedItems.add(SearchItem(
            tipo = TipoItem.MISSAO.id,
            titulo = "Missão Mensal: Alcance nível 5 no RPG",
            subtitulo = "Progresso: 0/30 dias",
            score = 0.85f,
            extra = mapOf(
                "id" to "missao_mensal_nivel5",
                "periodicidade" to "mensal",
                "restante" a 30
            ),
            idInterno = "missao_mensal_nivel5",
            moduloOrigem = "MissionEngine"
        ))
    }

    /** Indexa tópicos da BibliotecaConhecimento. */
    private fun indexarTopicos() {
        // Tópicos exemplo da BibliotecaConhecimento
        indexedItems.add(SearchItem(
            tipo = TipoItem.TOPICO.id,
            titulo = "Robótica Basica",
            subtitulo = "Fundamentos de robótica para mascotes",
            score = 0.9f,
            extra = mapOf(
                "id" to "topico_robostandard",
                "categoria" to "tecnologia"
            ),
            idInterno = "topico_robostandard",
            moduloOrigem = "BibliotecaConhecimento"
        ))

        indexedItems.add(SearchItem(
            tipo = TipoItem.TOPICO.id,
            titulo = "Hidroponia Urbana",
            subtitulo = "Cultivo de plantas sem solo",
            score = 0.88f,
            extra = mapOf(
                "id" to "topico_hidroponia",
                "categoria" to "agricultura"
            ),
            idInterno = "topico_hidroponia",
            moduloOrigem = "BibliotecaConhecimento"
        ))

        indexedItems.add(SearchItem(
            tipo = TipoItem.TOPICO.id,
            titulo = "Análise de Candles",
            subtitulo = "Indicadores técnicos para modo TRADERS",
            score = 0.92f,
            extra = mapOf(
                "id" to "topico_candles",
                "categoria" to "financeiro"
            ),
            idInterno = "topico_candles",
            moduloOrigem = "BibliotecaConhecimento"
        ))
    }

    /** Pesquisa no índice atual.
     * 
     * @param query Termo de busca (case-insensitive)
     * @return Lista de SearchItem ordenada por relevância (score descending)
     */
    fun buscar(query: String): List<SearchItem> {
        if (query.isBlank()) return indexedItems.sortedBy { -it.score }

        val lowerQuery = query.trim().toLowerCase()
        val resultados = mutableListOf<SearchItem>()

        indexedItems.forEach { item ->
            // Buscar no título
            val tituloMatch = item.titulo.toLowerCase().contains(lowerQuery)
            // Buscar no subtítulo
            val subtituloMatch = item.subtitulo?.toLower()?.contains(lowerQuery) == true
            // Buscar em extras (id, rótulos, etc.)
            val extraMatch = item.extra?.values.any { it.toString().toLowerCase().contains(lowerQuery) } == true
            // Buscar no módulo origem
            val moduloMatch = item.moduloOrigem.toLowerCase().contains(lowerQuery)

            if (tituloMatch || subtituloMatch || extraMatch || moduloMatch) {
                // Ajustar score baseado em onde a correspondência ocorreu
                var scoreAjustado = item.score
                if (tituloMatch) scoreAjustado += 0.2
                if (subtituloMatch) scoreAjustado += 0.1
                if (extraMatch) scoreAjustado += 0.1
                if (moduloMatch) scoreAjustado += 0.05

                resultados.add(item.copy(score = scoreAjustado.coerceIn(0.0f, 1.0f)))
            }
        }

        // Ordenar por score descending
        return resultados.sortedBy { -it.score }
    }

    /** Filtra o índice por tipo de item. */
    fun filtrarPorTipo(tipo: TipoItem): List<SearchItem> {
        return indexedItems.filter { it.tipo == tipo.id }
    }

    /** Retorna o item com o melhor score para um dado ID interno. */
    fun obterPorId(idInterno: String, modulo: String? = null): SearchItem? {
        return indexedItems.firstOrNull { it.idInterno == idInterno && (modulo == null || it.moduloOrigem == modulo) }
    }

    /** Reset do índice (útil quando dados mudam). */
    fun reset() {
        indexedItems.clear()
        isInitialized = false
        Log.i("GlobalSearchEngine", "Índice global resetado")
    }
}

/** Extensões úteis para strings usadas no search. */
fun String.capitalizeFirst(): String {
    return if (isNotEmpty()) {
        charAt(0).toUpperCase() + substring(1)
    } else {
        this
    }
}

fun String.toLower(): String {
    return this.lowercase(Locale("pt", "BR"))
}