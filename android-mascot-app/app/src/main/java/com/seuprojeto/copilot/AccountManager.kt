/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Conta do app - segurança padrão 10/10)
 * ============================================================================
 * Senha com PBKDF2WithHmacSHA256 (120.000 iterações) + sal aleatório de 16 bytes.
 * Comparação em tempo constante e limpeza imediata do buffer de senha.
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object AccountManager {

    private const val PREFS = "copilot_account"
    private const val ITERATIONS = 120_000
    private const val KEY_BITS = 256

    private fun prefs(ctx: Context) =
        ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun accountExiste(ctx: Context): Boolean =
        !prefs(ctx).getString("email", null).isNullOrBlank() &&
            !prefs(ctx).getString("hash", null).isNullOrBlank()

    fun email(ctx: Context): String = prefs(ctx).getString("email", "") ?: ""
    fun nome(ctx: Context): String = prefs(ctx).getString("nome", "") ?: ""

    /** Cria ou substitui a conta (nome, email, senha). */
    fun criarConta(ctx: Context, nome: String, email: String, senha: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hashB64 = Base64.encodeToString(derivarHashBytes(senha, salt), Base64.NO_WRAP)
        prefs(ctx).edit()
            .putString("nome", nome.trim())
            .putString("email", email.trim().lowercase(Locale.ROOT))
            .putString("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString("hash", hashB64)
            .putBoolean("sessao_ativa", true)
            .apply()
    }

    fun verificarSenha(ctx: Context, senha: String): Boolean {
        val saltB64 = prefs(ctx).getString("salt", null) ?: return false
        val esperadoB64 = prefs(ctx).getString("hash", null) ?: return false
        return runCatching {
            val salt = Base64.decode(saltB64, Base64.NO_WRAP)
            val esperado = Base64.decode(esperadoB64, Base64.NO_WRAP)
            val atual = derivarHashBytes(senha, salt)
            MessageDigest.isEqual(atual, esperado)
        }.getOrDefault(false)
    }

    fun trocarSenha(ctx: Context, senhaAtual: String, novaSenha: String): Boolean {
        if (!verificarSenha(ctx, senhaAtual)) return false
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hashB64 = Base64.encodeToString(derivarHashBytes(novaSenha, salt), Base64.NO_WRAP)
        prefs(ctx).edit()
            .putString("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString("hash", hashB64)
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

    private fun derivarHashBytes(senha: String, salt: ByteArray): ByteArray {
        val chars = senha.toCharArray()
        val spec = PBEKeySpec(chars, salt, ITERATIONS, KEY_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            chars.fill('\u0000')
        }
    }
}
