/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Conta do app - segurança padrão)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 * Senha com PBKDF2WithHmacSHA256 (120.000 iterações) + sal aleatório de 16 bytes.
 * Nunca armazenada em texto puro. Sessão em prefs privadas do app.
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.Context
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object AccountManager {

    private const val PREFS = "copilot_account"
    private const val ITERATIONS = 120_000
    private const val KEY_BITS = 256

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun accountExiste(ctx: Context): Boolean =
        !prefs(ctx).getString("email", null).isNullOrBlank() && !prefs(ctx).getString("hash", null).isNullOrBlank()

    fun email(ctx: Context): String = prefs(ctx).getString("email", "") ?: ""
    fun nome(ctx: Context): String = prefs(ctx).getString("nome", "") ?: ""

    /** Cria ou substitui a conta (nome, email, senha). */
    fun criarConta(ctx: Context, nome: String, email: String, senha: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        prefs(ctx).edit()
            .putString("nome", nome.trim())
            .putString("email", email.trim().lowercase())
            .putString("salt", android.util.Base64.encodeToString(salt, android.util.Base64.NO_WRAP))
            .putString("hash", hashSenha(senha, salt))
            .putBoolean("sessao_ativa", true)
            .apply()
    }

    fun verificarSenha(ctx: Context, senha: String): Boolean {
        val saltB64 = prefs(ctx).getString("salt", null) ?: return false
        val esperado = prefs(ctx).getString("hash", null) ?: return false
        val salt = android.util.Base64.decode(saltB64, android.util.Base64.NO_WRAP)
        return hashSenha(senha, salt) == esperado
    }

    fun trocarSenha(ctx: Context, senhaAtual: String, novaSenha: String): Boolean {
        if (!verificarSenha(ctx, senhaAtual)) return false
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        prefs(ctx).edit()
            .putString("salt", android.util.Base64.encodeToString(salt, android.util.Base64.NO_WRAP))
            .putString("hash", hashSenha(novaSenha, salt))
            .apply()
        return true
    }

    fun esqueciSenha(ctx: Context): String =
        "Não é possível recuperar a senha localmente. Exclua a conta em Ajustes e crie uma nova — a senha nunca sai deste celular."

    fun excluirConta(ctx: Context) {
        prefs(ctx).edit().clear().apply()
    }

    fun sessaoAtiva(ctx: Context): Boolean = prefs(ctx).getBoolean("sessao_ativa", false)
    fun entrar(ctx: Context) { prefs(ctx).edit().putBoolean("sessao_ativa", true).apply() }
    fun sair(ctx: Context) { prefs(ctx).edit().putBoolean("sessao_ativa", false).apply() }
    fun exigirSenha(ctx: Context): Boolean = prefs(ctx).getBoolean("exigir_senha", true)
    fun setExigirSenha(ctx: Context, exigir: Boolean) { prefs(ctx).edit().putBoolean("exigir_senha", exigir).apply() }

    private fun hashSenha(senha: String, salt: ByteArray): String {
        val spec = PBEKeySpec(senha.toCharArray(), salt, ITERATIONS, KEY_BITS)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return android.util.Base64.encodeToString(factory.generateSecret(spec).encoded, android.util.Base64.NO_WRAP)
    }
}
