/**
 * Biblioteca de vozes (built-in + personalizadas/baixadas/importadas).
 * Guarda metadados e seleção; integração com TTS local e provedores suportados.
 */
package com.seuprojeto.copilot

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

enum class VoiceSourceType { BUILTIN, URL, LOCAL_FILE, PROVIDER }

data class CustomVoiceProfile(
    val id: String,
    val name: String,
    val sourceType: VoiceSourceType,
    val source: String, // persona id, URL, path, provider ref
    val provider: String = "",
    val language: String = "pt-BR",
    val tags: List<String> = emptyList(),
    val funVoice: Boolean = false,
    val notes: String = ""
)

object CustomVoiceLibrary {
    private const val PREFS = "copilot_voice_library"
    private const val KEY_VOICES = "voices_json"
    private const val KEY_SELECTED = "selected_voice_id"

    /** Catálogo curado de fontes/sites de voz IA (referência para pesquisa e importação). */
    val webSources: List<Pair<String, String>> = listOf(
        "ElevenLabs" to "https://elevenlabs.io/ (TTS de alta qualidade, vozes e clonagem; APIs e biblioteca)",
        "PlayHT" to "https://play.ht/ (TTS realista, múltiplos idiomas e vozes)",
        "Murf AI" to "https://murf.ai/ (vozes para narração e personagens)",
        "LOVO / Genny" to "https://lovo.ai/ (vozes criativas e personagens)",
        "Uberduck" to "https://www.uberduck.ai/ (vozes divertidas/personagens, TTS e música)",
        "FakeYou" to "https://fakeyou.com/ (vozes de personagens/comunidade, uso conforme termos)",
        "Coqui TTS" to "https://github.com/coqui-ai/TTS (open-source, modelos locais/baixáveis)",
        "Piper TTS" to "https://github.com/rhasspy/piper (open-source rápido, vozes ONNX locais)",
        "Bark" to "https://github.com/suno-ai/bark (open-source, voz e efeitos, local)",
        "Tortoise TTS" to "https://github.com/neonbjb/tortoise-tts (open-source, alta qualidade, local)",
        "AllTalk TTS" to "https://github.com/erew123/alltalk_tts (servidor local com múltiplos engines)",
        "OpenVoice" to "https://github.com/myshell-ai/OpenVoice (clonagem/controle de voz, open-source)",
        "Voice.ai" to "https://voice.ai/ (voz em tempo real e biblioteca; verificar licenças)",
        "Pollinations Audio" to "https://pollinations.ai/ (TTS gratuito via endpoint de áudio, já integrado no projeto)",
        "Puter AI TTS" to "https://puter.com/ (TTS via providers integráveis, já referenciado no projeto)"
    )

    fun builtInProfiles(): List<CustomVoiceProfile> = VoicePersona.values().map {
        CustomVoiceProfile(
            id = "builtin_${it.id}",
            name = it.rotulo,
            sourceType = VoiceSourceType.BUILTIN,
            source = it.id,
            provider = "android_tts_persona",
            tags = listOf("built-in", "persona"),
            funVoice = it.pitch >= 1.15f || it.pitch <= 0.85f,
            notes = "Persona local (pitch/rate)"
        )
    }

    fun loadCustom(ctx: Context): MutableList<CustomVoiceProfile> {
        val out = mutableListOf<CustomVoiceProfile>()
        try {
            val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_VOICES, "[]") ?: "[]"
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val tags = mutableListOf<String>()
                val ta = o.optJSONArray("tags") ?: JSONArray()
                for (j in 0 until ta.length()) tags.add(ta.optString(j))
                out.add(
                    CustomVoiceProfile(
                        id = o.optString("id", "v_$i"),
                        name = o.optString("name", "Voz"),
                        sourceType = runCatching { VoiceSourceType.valueOf(o.optString("sourceType", "URL")) }.getOrDefault(VoiceSourceType.URL),
                        source = o.optString("source", ""),
                        provider = o.optString("provider", ""),
                        language = o.optString("language", "pt-BR"),
                        tags = tags,
                        funVoice = o.optBoolean("funVoice", false),
                        notes = o.optString("notes", "")
                    )
                )
            }
        } catch (_: Exception) {}
        return out
    }

    fun saveCustom(ctx: Context, list: List<CustomVoiceProfile>) {
        val arr = JSONArray()
        list.forEach { v ->
            arr.put(JSONObject().apply {
                put("id", v.id); put("name", v.name); put("sourceType", v.sourceType.name)
                put("source", v.source); put("provider", v.provider); put("language", v.language)
                put("tags", JSONArray(v.tags)); put("funVoice", v.funVoice); put("notes", v.notes)
            })
        }
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_VOICES, arr.toString()).apply()
    }

    fun allProfiles(ctx: Context): List<CustomVoiceProfile> = builtInProfiles() + loadCustom(ctx)

    fun selectedId(ctx: Context): String = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_SELECTED, "builtin_${CopilotSettings.voicePersona.id}") ?: "builtin_${CopilotSettings.voicePersona.id}"

    fun select(ctx: Context, profile: CustomVoiceProfile) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_SELECTED, profile.id).apply()
        if (profile.sourceType == VoiceSourceType.BUILTIN) {
            val personaId = profile.source.removePrefix("builtin_")
            CopilotSettings.voicePersona = VoicePersona.porId(personaId)
        }
        // Perfis personalizados/baixados: seleção persistida; reprodução depende do provider/arquivo disponível.
    }

    fun addImported(ctx: Context, profile: CustomVoiceProfile) {
        val list = loadCustom(ctx)
        list.removeAll { it.id == profile.id }
        list.add(0, profile)
        saveCustom(ctx, list)
    }

    fun remove(ctx: Context, id: String) {
        val list = loadCustom(ctx).filterNot { it.id == id }
        saveCustom(ctx, list)
    }

    fun isLocalFileAvailable(profile: CustomVoiceProfile): Boolean {
        if (profile.sourceType != VoiceSourceType.LOCAL_FILE) return false
        return try { File(profile.source).exists() } catch (_: Exception) { false }
    }
}