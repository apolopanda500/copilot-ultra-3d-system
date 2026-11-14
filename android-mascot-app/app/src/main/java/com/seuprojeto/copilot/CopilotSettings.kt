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
    ROBOTICO("robotico", "Robótico", 0.85f, 1.18f);

    companion object {
        fun porId(id: String?): VoicePersona = values().firstOrNull { it.id == id } ?: CINEMA
    }
}

/**
 * Tamanho do mascote na tela (multiplicador da arte).
 */
enum class MascotSize(val id: String, val rotulo: String, val fator: Float) {
    PEQUENO("pequeno", "Pequeno", 0.72f),
    PADRAO("padrao", "Padrão", 0.88f),
    GRANDE("grande", "Grande", 1.10f);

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

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        }
    }

    private fun p(): SharedPreferences = prefs!!

    // ---------------- VOZ ----------------
    var voicePersona: VoicePersona
        get() = VoicePersona.porId(p().getString("voice_persona", VoicePersona.CINEMA.id))
        set(v) = p().edit().putString("voice_persona", v.id).apply()

    var vozAtiva: Boolean
        get() = p().getBoolean("voz_ativa", true)
        set(v) = p().edit().putBoolean("voz_ativa", v).apply()

    // ---------------- APARÊNCIA ----------------
    var mascotSize: MascotSize
        get() = MascotSize.porId(p().getString("mascot_size", MascotSize.PADRAO.id))
        set(v) = p().edit().putString("mascot_size", v.id).apply()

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

    // ---------------- COMPORTAMENTO ----------------
    /** IA sempre ativa (decide tudo); desligado = regras locais. */
    var autoInteligencia: Boolean
        get() = p().getBoolean("auto_inteligencia", true)
        set(v) = p().edit().putBoolean("auto_inteligencia", v).apply()

    /** Fecha anúncios chatos automaticamente (só em contexto de anúncio). */
    var fecharAnuncios: Boolean
        get() = p().getBoolean("fechar_anuncios", true)
        set(v) = p().edit().putBoolean("fechar_anuncios", v).apply()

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

    var modoUltra: Boolean
        get() = p().getBoolean("modo_ultra", false)
        set(v) = p().edit().putBoolean("modo_ultra", v).apply()
}
