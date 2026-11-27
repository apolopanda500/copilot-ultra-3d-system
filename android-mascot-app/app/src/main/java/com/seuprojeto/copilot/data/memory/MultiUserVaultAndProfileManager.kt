package com.seuprojeto.copilot.data.memory

import android.content.Context
import java.security.MessageDigest
import java.util.UUID

object MultiUserVaultAndProfileManager {

    private const val PREFS = "copilot_multiuser_identity_v12"

    fun obterOuCriarIdUsuario(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        var id = prefs.getString("user_unique_id", null)
        if (id.isNullOrBlank()) {
            id = "PILOT-" + UUID.randomUUID().toString().substring(0, 8).uppercase()
            prefs.edit().putString("user_unique_id", id).commit()
        }
        return id
    }

    fun obterApelidoUsuario(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getString("user_nickname", obterOuCriarIdUsuario(context)) ?: "Piloto"
    }

    fun definirIdentidadeUsuario(context: Context, apelido: String, fraseSecreta: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val idBase = if (apelido.isNotBlank()) "USR-" + sha256Curto(apelido.lowercase().trim()) else obterOuCriarIdUsuario(context)
        prefs.edit()
            .putString("user_unique_id", idBase)
            .putString("user_nickname", apelido.trim().ifEmpty { idBase })
            .putString("user_secret_hash", sha256Curto(fraseSecreta.trim()))
            .commit()
    }

    fun gerarChaveCofreIndividual(context: Context, fraseDigitada: String = ""): String {
        val id = obterOuCriarIdUsuario(context)
        val segredo = fraseDigitada.trim().ifEmpty {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("user_secret_hash", id) ?: id
        }
        return "${id}_${sha256Curto(segredo)}"
    }

    private fun sha256Curto(texto: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(texto.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }.take(12).uppercase()
    }
}
