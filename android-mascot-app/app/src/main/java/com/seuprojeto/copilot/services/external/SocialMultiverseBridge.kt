/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System - SocialMultiverseBridge
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */

package com.seuprojeto.copilot.services.external

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

object SocialMultiverseBridge {

    private const val PREFS = "copilot_social_prefs"
    private const val KEY_USER_ID = "public_user_id"
    private const val KEY_APELIDO = "public_apelido"

    /**
     * Gera ou recupera um ID único por aparelho (ex: PILOT-4F9A) para permitir multiusuários.
     */
    fun obterIdUnicoUsuario(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        var id = prefs.getString(KEY_USER_ID, null)
        if (id.isNullOrBlank()) {
            id = "PILOT-" + UUID.randomUUID().toString().replace("-", "").take(4).uppercase()
            prefs.edit().putString(KEY_USER_ID, id).apply()
        }
        return id
    }

    fun obterApelido(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getString(KEY_APELIDO, obterIdUnicoUsuario(context)) ?: "Piloto"
    }

    fun salvarApelido(context: Context, novoApelido: String) {
        if (novoApelido.isBlank()) return
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_APELIDO, novoApelido.trim().take(20)).apply()
    }

    suspend fun enviarInteracao(
        context: Context,
        urlHub: String,
        destinatarioId: String, // ID de outro usuário ou "TODOS"
        tipo: String,           // "MENSAGEM", "PRESENTE_XP", "EMOJI"
        conteudo: String
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val endpoint = "${urlHub.trimEnd('/')}/social/enviar"
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 6000
                readTimeout = 8000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }

            val body = JSONObject().apply {
                put("remetente_id", obterIdUnicoUsuario(context))
                put("remetente_nome", obterApelido(context))
                put("destinatario_id", destinatarioId)
                put("tipo", tipo)
                put("conteudo", conteudo)
            }

            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            conn.responseCode in 200..299
        } catch (_: Exception) {
            false
        }
    }

    suspend fun sincronizarFeedSocial(context: Context, urlHub: String): JSONObject? = withContext(Dispatchers.IO) {
        try {
            val meuId = obterIdUnicoUsuario(context)
            val endpoint = "${urlHub.trimEnd('/')}/social/feed/$meuId"
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 8000
            }
            if (conn.responseCode in 200..299) {
                val texto = conn.inputStream.bufferedReader().use { it.readText() }
                JSONObject(texto)
            } else null
        } catch (_: Exception) {
            null
        }
    }
}