/**
 * Persistência completa/robusta do perfil RPG do mascote (save unificado).
 * Complementa CopilotSettings/MascotGamerProgression com estado expandido.
 */
package com.seuprojeto.copilot

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class MascotProfileState(
    var gender: String = MascotGender.MASCULINE.name,
    var appearanceId: String = "",
    var classId: String = MascotClass.GUERREIRO.id,
    var equippedSkills: MutableList<String> = mutableListOf(),
    var equippedEffects: MutableList<String> = mutableListOf(),
    var favoriteVoices: MutableList<String> = mutableListOf(),
    var unlockedAppearances: MutableSet<String> = mutableSetOf(),
    var unlockedEffects: MutableSet<String> = mutableSetOf(),
    var mapDiscoveries: MutableSet<String> = mutableSetOf(),
    var radarFilters: MutableSet<String> = mutableSetOf("task", "mission", "app", "market", "voice", "alert"),
    var notes: String = ""
)

object MascotProgressSave {
    private const val PREFS = "copilot_mascot_profile_v2"
    private const val KEY_STATE = "state_json"

    fun load(ctx: Context): MascotProfileState {
        val s = MascotProfileState()
        try {
            val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_STATE, null) ?: return ensureDefaults(ctx, s)
            val o = JSONObject(raw)
            s.gender = o.optString("gender", s.gender)
            s.appearanceId = o.optString("appearanceId", s.appearanceId)
            s.classId = o.optString("classId", s.classId)
            s.notes = o.optString("notes", "")
            fun arr(key: String): MutableList<String> {
                val a = o.optJSONArray(key) ?: JSONArray()
                return MutableList(a.length()) { i -> a.optString(i) }.filter { it.isNotBlank() }.toMutableList()
            }
            fun setArr(key: String): MutableSet<String> = arr(key).toMutableSet()
            s.equippedSkills = arr("equippedSkills")
            s.equippedEffects = arr("equippedEffects")
            s.favoriteVoices = arr("favoriteVoices")
            s.unlockedAppearances = setArr("unlockedAppearances")
            s.unlockedEffects = setArr("unlockedEffects")
            s.mapDiscoveries = setArr("mapDiscoveries")
            s.radarFilters = setArr("radarFilters").ifEmpty { s.radarFilters }
        } catch (_: Exception) {}
        return ensureDefaults(ctx, s)
    }

    private fun ensureDefaults(ctx: Context, s: MascotProfileState): MascotProfileState {
        val gender = runCatching { MascotGender.valueOf(s.gender) }.getOrDefault(MascotGender.MASCULINE)
        if (s.appearanceId.isBlank()) s.appearanceId = MascotAppearanceCatalog.defaultFor(gender).id
        if (s.unlockedAppearances.isEmpty()) {
            MascotAppearanceCatalog.byGender(MascotGender.MASCULINE).take(2).forEach { s.unlockedAppearances.add(it.id) }
            MascotAppearanceCatalog.byGender(MascotGender.FEMININE).take(2).forEach { s.unlockedAppearances.add(it.id) }
        }
        if (s.unlockedEffects.isEmpty()) {
            MascotRpgCatalog.effects.take(3).forEach { s.unlockedEffects.add(it.id) }
        }
        if (s.mapDiscoveries.isEmpty()) {
            MascotWorldSystem.defaultZones().forEach { s.mapDiscoveries.add(it.id) }
        }
        save(ctx, s)
        return s
    }

    fun save(ctx: Context, s: MascotProfileState) {
        try {
            val o = JSONObject().apply {
                put("gender", s.gender)
                put("appearanceId", s.appearanceId)
                put("classId", s.classId)
                put("equippedSkills", JSONArray(s.equippedSkills))
                put("equippedEffects", JSONArray(s.equippedEffects))
                put("favoriteVoices", JSONArray(s.favoriteVoices))
                put("unlockedAppearances", JSONArray(s.unlockedAppearances.toList()))
                put("unlockedEffects", JSONArray(s.unlockedEffects.toList()))
                put("mapDiscoveries", JSONArray(s.mapDiscoveries.toList()))
                put("radarFilters", JSONArray(s.radarFilters.toList()))
                put("notes", s.notes)
                put("savedAt", System.currentTimeMillis())
                put("level", MascotGamerProgression.getStats(ctx).level)
            }
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_STATE, o.toString()).apply()
        } catch (_: Exception) {}
    }

    fun update(ctx: Context, block: (MascotProfileState) -> Unit): MascotProfileState {
        val s = load(ctx)
        block(s)
        save(ctx, s)
        return s
    }

    fun exportJson(ctx: Context): String = try {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_STATE, "{}") ?: "{}"
    } catch (_: Exception) { "{}" }

    /**
     * Importa JSON do perfil (substitui estado salvo) com validação básica e normalização.
     * Usado por backup/restore; retorna false em caso de erro.
     */
    fun importJson(ctx: Context, rawJson: String): Boolean {
        return try {
            val obj = JSONObject(if (rawJson.isBlank()) "{}" else rawJson)
            // Mantém apenas campos esperados/seguros antes de persistir
            val clean = MascotProfileState()
            clean.gender = obj.optString("gender", clean.gender)
            clean.appearanceId = obj.optString("appearanceId", clean.appearanceId)
            clean.classId = obj.optString("classId", clean.classId)
            clean.notes = obj.optString("notes", "")
            fun arr(key: String): MutableList<String> {
                val a = obj.optJSONArray(key) ?: JSONArray()
                return MutableList(a.length()) { i -> a.optString(i) }.filter { it.isNotBlank() }.toMutableList()
            }
            fun setArr(key: String): MutableSet<String> = arr(key).toMutableSet()
            clean.equippedSkills = arr("equippedSkills")
            clean.equippedEffects = arr("equippedEffects")
            clean.favoriteVoices = arr("favoriteVoices")
            clean.unlockedAppearances = setArr("unlockedAppearances")
            clean.unlockedEffects = setArr("unlockedEffects")
            clean.mapDiscoveries = setArr("mapDiscoveries")
            clean.radarFilters = setArr("radarFilters").ifEmpty { clean.radarFilters }

            // Persistir e normalizar defaults (não grava segredos/tokens)
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_STATE, JSONObject().apply {
                put("gender", clean.gender)
                put("appearanceId", clean.appearanceId)
                put("classId", clean.classId)
                put("equippedSkills", JSONArray(clean.equippedSkills))
                put("equippedEffects", JSONArray(clean.equippedEffects))
                put("favoriteVoices", JSONArray(clean.favoriteVoices))
                put("unlockedAppearances", JSONArray(clean.unlockedAppearances.toList()))
                put("unlockedEffects", JSONArray(clean.unlockedEffects.toList()))
                put("mapDiscoveries", JSONArray(clean.mapDiscoveries.toList()))
                put("radarFilters", JSONArray(clean.radarFilters.toList()))
                put("notes", clean.notes)
                put("savedAt", System.currentTimeMillis())
                put("restoredAt", System.currentTimeMillis())
            }.toString()).apply()

            // Reaplica defaults/consistência e salva normalizado
            ensureDefaults(ctx, clean)
            true
        } catch (_: Exception) {
            false
        }
    }
}