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

import android.content.Context
import android.content.SharedPreferences

/**
 * PERSONALIDADE DE VOZ do copilot.
 *
 * Cada persona muda o timbre (pitch), a velocidade e o jeito de falar.
 * Aplicado no TextToSpeech sem depender de voz de rede.
 */
enum class VoicePersona(
    val id: String,
    val rotulo: String,
    val pitch: Float,
    val rate: Float
) {
    ANIME("anime", "Anime", 1.35f, 1.10f),
    CINEMA("cinema", "Cinema", 0.95f, 1.02f),
    MECHA("mecha", "Mecha", 0.72f, 0.94f),
    ROBOTICO("robotico", "Robótico", 0.85f, 1.18f),
    NOVA("nova", "Nova", 1.10f, 1.05f),
    ECHO("echo", "Echo", 0.90f, 1.00f),
    FABLE("fable", "Fable", 1.05f, 0.98f),
    ONYX("onyx", "Onyx", 0.78f, 0.96f),
    SHIMMER("shimmer", "Shimmer", 1.20f, 1.12f),
    ALLOY("alloy", "Alloy", 1.00f, 1.00f),
    CORAL("coral", "Coral", 1.15f, 1.08f),
    SAGE("sage", "Sage", 0.88f, 0.97f),
    VERSE("verse", "Verse", 1.08f, 1.03f),
    RACHEL("rachel", "Rachel", 1.12f, 1.06f),
    BELLA("bella", "Bella", 1.18f, 1.10f),
    CHARLOTTE("charlotte", "Charlotte", 1.14f, 1.07f),
    SARAH("sarah", "Sarah", 1.16f, 1.09f),
    EMILY("emily", "Emily", 1.13f, 1.06f),
    LILY("lily", "Lily", 1.22f, 1.14f),
    MATILDA("matilda", "Matilda", 1.06f, 1.01f),
    ADAM("adam", "Adam", 0.82f, 0.98f),
    ARNOLD("arnold", "Arnold", 0.70f, 0.92f),
    JOSH("josh", "Josh", 0.86f, 1.00f),
    SAM("sam", "Sam", 0.92f, 1.02f),
    DANIEL("daniel", "Daniel", 0.80f, 0.95f),
    CHARLIE("charlie", "Charlie", 0.94f, 1.01f),
    JAMES("james", "James", 0.76f, 0.93f),
    GEORGE("george", "George", 0.74f, 0.91f),
    BRIAN("brian", "Brian", 0.84f, 0.99f),
    CALLUM("callum", "Callum", 0.89f, 1.00f),
    LIAM("liam", "Liam", 0.91f, 1.01f),
    FIN("fin", "Fin", 0.93f, 1.02f),
    ANTONI("antoni", "Antoni", 0.83f, 0.97f);

    companion object {
        fun porId(id: String?): VoicePersona = values().firstOrNull { it.id == id } ?: CINEMA
    }
}

/**
 * Tamanho do mascote na tela (multiplicador da arte).
 */
enum class MascotSize(val id: String, val rotulo: String, val fator: Float) {
    PEQUENO("pequeno", "Pequeno", 0.49f),
    PADRAO("padrao", "Padrão", 0.62f),
    GRANDE("grande", "Grande", 0.84f);

    companion object {
        fun porId(id: String?): MascotSize = values().firstOrNull { it.id == id } ?: PADRAO
    }
}

/**
 * Fonte única de configuração do copilot no aparelho.
 *
 * Tudo que o usuário escolhe nas abas Ajustes/Arena fica aqui e é lido pelo
 * serviço do mascote (tamanho, voz, gênero, IA, fechar anúncios, modo livre).
 */
object CopilotSettings {

    private const val PREFS = "copilot_settings"
    private var prefs: SharedPreferences? = null
    private var appContext: Context? = null

    fun init(context: Context) {
        if (appContext == null) appContext = context.applicationContext
        if (prefs == null) {
            prefs = appContext!!.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        }
    }

    /** Ultima linha de defesa: inicializa com qualquer contexto ja visto; nunca estoura NPE. */
    private fun p(): SharedPreferences {
        prefs?.let { return it }
        val ctx = appContext
        if (ctx != null) {
            val s = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            prefs = s
            return s
        }
        // Nunca inicializado: retorna SharedPreferences em memoria (read-only default)
        return InMemoryPrefs
    }

    // ---------------- VOZ ----------------
    var voicePersona: VoicePersona
        get() = VoicePersona.porId(p().getString("voice_persona", VoicePersona.CINEMA.id))
        set(v) = p().edit().putString("voice_persona", v.id).apply()

    var vozAtiva: Boolean
        get() = true // sempre ativo; 2 toques acionam
        set(_) = p().edit().putBoolean("voz_ativa", true).apply()

    // ---------------- APARÊNCIA ----------------
    var mascotSize: MascotSize
        get() = MascotSize.porId(p().getString("mascot_size", MascotSize.PADRAO.id))
        set(v) = p().edit().putString("mascot_size", v.id).apply()

    /** Limites da escala contínua do mascote (slider horizontal na aba Ajustes). */
    val ESCALA_MASCOTE_MIN = 0.35f
    val ESCALA_MASCOTE_MAX = 1.30f

    /**
     * Escala contínua do mascote. NaN = ainda não configurada, usa o fator do
     * enum [MascotSize] (compatibilidade com configurações antigas).
     */
    var mascotScale: Float
        get() = p().getFloat("mascot_scale", Float.NaN)
        set(v) = p().edit().putFloat("mascot_scale", v.coerceIn(ESCALA_MASCOTE_MIN, ESCALA_MASCOTE_MAX)).apply()

    /** Fator efetivo de tamanho: escala contínua se existir, senão o enum legado. */
    val fatorTamanhoMascote: Float
        get() {
            val s = mascotScale
            return if (s.isNaN()) mascotSize.fator else s.coerceIn(ESCALA_MASCOTE_MIN, ESCALA_MASCOTE_MAX)
        }

    var genero: String
        get() = p().getString("genero", "masculino") ?: "masculino"
        set(v) = p().edit().putString("genero", v).apply()

    /** Índice de paleta em MascoteArte.PALETAS (0 = Neon). */
    var paletaIndex: Int
        get() = p().getInt("paleta_index", -1)
        set(v) = p().edit().putInt("paleta_index", v).apply()

    /** Índice do tipo (TiposMascote.values()). */
    var tipoIndex: Int
        get() = p().getInt("tipo_index", -1)
        set(v) = p().edit().putInt("tipo_index", v).apply()

    /**
     * Acessórios próprios do corpo (asas, caudas, capas, orbes, propulsores
     * do tipo escolhido). Desligado = silhueta limpa, sem apêndices fixos.
     */
    var acessoriosCorpoAtivos: Boolean
        get() = p().getBoolean("acessorios_corpo_ativos", true)
        set(v) = p().edit().putBoolean("acessorios_corpo_ativos", v).apply()

    /**
     * Mini telas/painéis holográficos e linha de scanner (ROBO/CIBORGUE).
     * Desligado = sem HUD flutuante colado no corpo.
     */
    var miniTelasAtivas: Boolean
        get() = p().getBoolean("mini_telas_ativas", true)
        set(v) = p().edit().putBoolean("mini_telas_ativas", v).apply()

    /** Classe RPG equipada (ver MascotClass). */
    var classe: String
        get() = p().getString("classe", MascotClass.GUERREIRO.id) ?: MascotClass.GUERREIRO.id
        set(v) = p().edit().putString("classe", v).apply()

    /** Corpo/forma expandida do mascote (ver MascotCorpo). */
    var corpoId: String
        get() = p().getString("corpo_id", "") ?: ""
        set(v) = p().edit().putString("corpo_id", v).apply()

    /** Roupa/traje selecionado (ver MascotRoupa). */
    var roupaId: String
        get() = p().getString("roupa_id", "") ?: ""
        set(v) = p().edit().putString("roupa_id", v).apply()

    // ---------------- COMPORTAMENTO ----------------
    /** IA sempre ativa (decide tudo); desligado = regras locais. */
    var autoInteligencia: Boolean
        get() = p().getBoolean("auto_inteligencia", true)
        set(v) = p().edit().putBoolean("auto_inteligencia", v).apply()

    /**
     * Portão mestre de ações na tela. Desligado por propósito: nenhum clique,
     * toque, digitação, faxina de anúncio, tarefa ou comando remoto "encosta"
     * no app do usuário sem ele ligar explicitamente aqui.
     */
    var permiteAcoesAutomaticas: Boolean
        get() = p().getBoolean("permite_acoes_automaticas", false)
        set(v) = p().edit().putBoolean("permite_acoes_automaticas", v).apply()

    /**
     * Mascote captura toques na própria janela (arrastar/gestos).
     * Desligado = FLAG_NOT_TOUCHABLE, o toque vai direto para o app de baixo.
     */
    var mascoteInterceptaToques: Boolean
        get() = p().getBoolean("mascote_intercepta_toques", false)
        set(v) = p().edit().putBoolean("mascote_intercepta_toques", v).apply()

    /** Fecha anúncios chatos automaticamente (só em contexto de anúncio). */
    var fecharAnuncios: Boolean
        get() = p().getBoolean("fechar_anuncios", true)
        set(v) = p().edit().putBoolean("fechar_anuncios", v).apply()

    /** Segundos de espera após detectar o anúncio. 0 = agir imediatamente (automático). */
    var segundosEsperaAnuncio: Int
        get() = p().getInt("ads_espera_segundos", 0)
        set(v) = p().edit().putInt("ads_espera_segundos", v).apply()

    /** Depois de N minutos sem toque humano, o mascote passeia livre e comenta. */
    var modoLivreQuandoOcioso: Boolean
        get() = p().getBoolean("livre_ocioso", true)
        set(v) = p().edit().putBoolean("livre_ocioso", v).apply()

    var minutosParaLivre: Int
        get() = p().getInt("minutos_livre", 10)
        set(v) = p().edit().putInt("minutos_livre", v.coerceIn(1, 120)).apply()

    /** Vagar pelo corpo inteiro da tela (não só pela faixa central). */
    var passeioTotal: Boolean
        get() = p().getBoolean("passeio_total", true)
        set(v) = p().edit().putBoolean("passeio_total", v).apply()

    /** Auto completar tarefas de recompensas (videos e anuncios). Sempre ativa por padrão. */
    var tarefasAuto: Boolean
        get() = p().getBoolean("tarefas_auto", true)
        set(v) = p().edit().putBoolean("tarefas_auto", v).apply()

    /** Wake-word: fica aguardando a palavra-chave "Mascote" para ativar comandos de voz. */
    var wakeWordAtivo: Boolean
        get() = p().getBoolean("wake_word_ativo", false)
        set(v) = p().edit().putBoolean("wake_word_ativo", v).apply()

    /** Modo teste: liga Ultra + nível máx + equipado + tudo ON (alternância do botão). */
    var modoTesteAtivo: Boolean
        get() = p().getBoolean("modo_teste_ativo", false)
        set(v) = p().edit().putBoolean("modo_teste_ativo", v).apply()

    /** Limite diario de ações (clicks/tarefas). */
    var tarefasMaxAcoes: Int
        get() = p().getInt("tarefas_max_acoes", 500)
        set(v) = p().edit().putInt("tarefas_max_acoes", v.coerceIn(1, 5000)).apply()

    /** Limite diario de recompensas coletadas. */
    var tarefasMaxRecompensas: Int
        get() = p().getInt("tarefas_max_recompensas", 200)
        set(v) = p().edit().putInt("tarefas_max_recompensas", v.coerceIn(1, 5000)).apply()

    /** Booster do ciclo: acelera ações de tarefa/coleta, swipes e dedupe (trabalho mais rápido). */
    var modoBoost: Boolean
        get() = p().getBoolean("modo_boost", true)
        set(v) = p().edit().putBoolean("modo_boost", v).apply()

    private fun hojeKey(): String {
        // Dia oficial do sistema: 00:00 no horário de São Paulo (America/Sao_Paulo).
        return MissionEngine.hojeSP()
    }

    /** Reseta automaticamente contadores de dias passados. */
    private fun podarContadoresAntigos() {
        val hoje = hojeKey()
        if (p().getString("contador_dia", null) != hoje) {
            p().edit()
                .putString("contador_dia", hoje)
                .putInt("tarefas_acoes_hoje", 0)
                .putInt("tarefas_recompensas_hoje", 0)
                .putInt("ads_fechados_hoje", 0)
                .apply()
        }
    }

    var tarefasAcoesHoje: Int
        get() { podarContadoresAntigos(); return p().getInt("tarefas_acoes_hoje", 0) }
        set(v) { podarContadoresAntigos(); p().edit().putInt("tarefas_acoes_hoje", v).apply() }

    var tarefasRecompensasHoje: Int
        get() { podarContadoresAntigos(); return p().getInt("tarefas_recompensas_hoje", 0) }
        set(v) { podarContadoresAntigos(); p().edit().putInt("tarefas_recompensas_hoje", v).apply() }

    var adsFechadosHoje: Int
        get() { podarContadoresAntigos(); return p().getInt("ads_fechados_hoje", 0) }
        set(v) { podarContadoresAntigos(); p().edit().putInt("ads_fechados_hoje", v).apply() }

    var modoUltra: Boolean
        get() = p().getBoolean("modo_ultra", false)
        set(v) = p().edit().putBoolean("modo_ultra", v).apply()
}

/** Compartilhamento em memoria - somente ultimo recurso de seguranca se o app nao inicializar as prefs. */
private object InMemoryPrefs : SharedPreferences {
    private val map = HashMap<String, Any?>()

    override fun contains(key: String): Boolean = map.containsKey(key)

    override fun getAll(): MutableMap<String, *> = HashMap(map)

    override fun edit(): SharedPreferences.Editor = DummyEditor(HashMap(map))

    override fun getBoolean(key: String, defValue: Boolean): Boolean = map[key] as? Boolean ?: defValue

    override fun getFloat(key: String, defValue: Float): Float = map[key] as? Float ?: defValue

    override fun getInt(key: String, defValue: Int): Int = map[key] as? Int ?: defValue

    override fun getLong(key: String, defValue: Long): Long = map[key] as? Long ?: defValue

    override fun getString(key: String, defValue: String?): String? = map[key] as? String ?: defValue

    override fun getStringSet(key: String, defValue: MutableSet<String>?): MutableSet<String>? =
        (map[key] as? Set<*>)?.filterIsInstance<String>()?.toMutableSet() ?: defValue

    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}

    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}

    private class DummyEditor(private val data: HashMap<String, Any?>) : SharedPreferences.Editor {
        override fun clear(): SharedPreferences.Editor = apply { data.clear() }
        override fun remove(key: String): SharedPreferences.Editor = apply { data.remove(key) }
        override fun putBoolean(key: String, value: Boolean): SharedPreferences.Editor = apply { data[key] = value }
        override fun putFloat(key: String, value: Float): SharedPreferences.Editor = apply { data[key] = value }
        override fun putInt(key: String, value: Int): SharedPreferences.Editor = apply { data[key] = value }
        override fun putLong(key: String, value: Long): SharedPreferences.Editor = apply { data[key] = value }
        override fun putString(key: String, value: String?): SharedPreferences.Editor = apply { data[key] = value }
        override fun putStringSet(key: String, values: MutableSet<String>?): SharedPreferences.Editor = apply { data[key] = values }
        override fun commit(): Boolean = true
        override fun apply() {
            map.clear()
            map.putAll(data)
        }
    }

    fun obterTipoIndex(context: android.content.Context): Int =
        context.getSharedPreferences("copilot_prefs", android.content.Context.MODE_PRIVATE).getInt("tipo_index", 0)

    fun salvarTipoIndex(context: android.content.Context, index: Int) {
        context.getSharedPreferences("copilot_prefs", android.content.Context.MODE_PRIVATE).edit().putInt("tipo_index", index).apply()
    }

    fun definirModoAtivo(context: android.content.Context, ativo: Boolean) {
        context.getSharedPreferences("copilot_prefs", android.content.Context.MODE_PRIVATE).edit().putBoolean("modo_mestre_unificado_ativo", ativo).putBoolean("modo_ativo", ativo).apply()
    }

    fun salvarPreferenciasSegurasPadrao(context: android.content.Context) {
        context.getSharedPreferences("copilot_prefs", android.content.Context.MODE_PRIVATE).edit().putBoolean("acoes_automaticas_tela", false).apply()
    }
}
