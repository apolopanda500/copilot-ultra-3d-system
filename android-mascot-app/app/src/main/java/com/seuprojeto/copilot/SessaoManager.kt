/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Camada de login local + nuvem)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 * Depois do primeiro acesso humano, o login fica guardado:
 *  - LOCAL: token aleatório criptografado com AES-256/GCM (Android Keystore).
 *            A senha NUNCA é guardada em texto puro nem sai do aparelho.
 *  - NUVEM: apenas o HASH SHA-256 desse token + identificador do aparelho são
 *           espelhados no Hub. Não serve para entrar em lugar nenhum além do
 *           próprio Hub; a senha continua só no celular.
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.Context
import com.seuprojeto.copilot.BuildConfig
import android.provider.Settings
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom

object SessaoManager {

    private const val PREFS = "copilot_sessao"
    private const val DIA_MS = 24L * 60 * 60 * 1000
    private const val VALIDADE_PADRAO_DIAS = 30
    val OPCOES_DIAS = listOf(7, 30, 90)

    private fun p(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Dias escolhidos para manter a sessão salva neste aparelho. */
    fun diasValidade(ctx: Context): Int {
        val d = p(ctx).getInt("validade_dias", VALIDADE_PADRAO_DIAS)
        return if (d in OPCOES_DIAS) d else VALIDADE_PADRAO_DIAS
    }

    fun setDiasValidade(ctx: Context, dias: Int) {
        val d = if (dias in OPCOES_DIAS) dias else VALIDADE_PADRAO_DIAS
        p(ctx).edit().putInt("validade_dias", d).apply()
    }

    private fun validadeMs(ctx: Context): Long = diasValidade(ctx) * DIA_MS

    /** O usuário quer entrar direto (sem digitar senha) neste celular? */
    fun loginAutomatico(ctx: Context): Boolean = p(ctx).getBoolean("login_automatico", true)

    fun setLoginAutomatico(ctx: Context, ativo: Boolean) {
        p(ctx).edit().putBoolean("login_automatico", ativo).apply()
        if (!ativo) esquecer(ctx)
    }

    /** Existe uma sessão lembrada e ainda válida? */
    fun sessaoLembradaValida(ctx: Context): Boolean = payload(ctx) != null

    fun contaSalva(ctx: Context): String = payload(ctx)?.optString("email").orEmpty()

    private fun payload(ctx: Context): JSONObject? {
        val cifrado = p(ctx).getString("sessao_cifrada", null) ?: return null
        val plano = CryptoVault.decrypt(cifrado) ?: return null
        return try {
            val json = JSONObject(plano)
            if (json.optLong("expira", 0L) < System.currentTimeMillis()) return null
            if (!json.optString("email").equals(AccountManager.email(ctx), ignoreCase = true)) return null
            json
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Entrada automática: chamada na tela de login. Se a sessão lembrada for
     * válida, entra sem pedir senha de novo. Retorna true quando entrou.
     */
    fun entrarAutomatico(ctx: Context): Boolean {
        if (!loginAutomatico(ctx)) return false
        if (!AccountManager.accountExiste(ctx)) return false
        if (!sessaoLembradaValida(ctx)) return false
        AccountManager.entrar(ctx)
        // Mantém o espelho da nuvem atualizado sem travar a abertura do app.
        sincronizarNuvem(ctx)
        return true
    }

    /**
     * Grava a sessão lembrada (após login/criação bem-sucedida) e espelha o
     * hash do token no Hub. Nada de senha em texto puro em lugar nenhum.
     */
    fun lembrar(ctx: Context) {
        if (!AccountManager.accountExiste(ctx)) return
        if (!loginAutomatico(ctx)) {
            esquecer(ctx)
            return
        }
        val token = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val tokenB64 = android.util.Base64.encodeToString(token, android.util.Base64.NO_WRAP)
        val agora = System.currentTimeMillis()
        val dias = diasValidade(ctx)
        val json = JSONObject()
            .put("email", AccountManager.email(ctx))
            .put("token", tokenB64)
            .put("criado", agora)
            .put("expira", agora + validadeMs(ctx))
            .put("dias", dias)
        try {
            p(ctx).edit()
                .putString("sessao_cifrada", CryptoVault.encrypt(json.toString()))
                .putLong("ultimo_login", agora)
                .putInt("validade_dias", dias)
                .apply()
        } catch (_: Exception) {
            // Sem Keystore disponível: segue sem login automático (senha continua valendo)
            return
        }
        sincronizarNuvem(ctx)
    }

    fun esquecer(ctx: Context) {
        p(ctx).edit()
            .remove("sessao_cifrada")
            .putBoolean("nuvem_ok", false)
            .apply()
    }

    /** Texto curto para a tela de Ajustes (100% baseado no estado real). */
    fun statusLocal(ctx: Context): String = when {
        !loginAutomatico(ctx) -> "desligado"
        sessaoLembradaValida(ctx) -> "ativo (sessão salva por ${payload(ctx)?.optInt("dias", diasValidade(ctx)) ?: diasValidade(ctx)} dias)"
        else -> "sem sessão salva"
    }

    fun statusNuvem(ctx: Context): String {
        if (p(ctx).getString("sessao_cifrada", null) == null) return "sem sessão local"
        return if (p(ctx).getBoolean("nuvem_ok", false)) {
            "espelhada no Hub em ${p(ctx).getString("nuvem_quando", "—")}"
        } else {
            p(ctx).getString("nuvem_msg", "não sincronizada ainda").orEmpty()
        }
    }

    /**
     * Envia ao Hub só o hash do token + dispositivo. Funciona quando o Hub
     * estiver online; se estiver offline o login local continua valendo.
     */
    fun sincronizarNuvem(ctx: Context) {
        val dados = payload(ctx) ?: return
        val conta = dados.optString("email")
        val token = dados.optString("token")
        if (conta.isBlank() || token.isBlank()) return
        val hash = MessageDigest.getInstance("SHA-256")
            .digest(token.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        val dispositivo = try {
            Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ANDROID_ID).orEmpty()
        } catch (_: Exception) {
            ""
        }
        Thread {
            var ok = false
            var msg = "Hub indisponível agora"
            try {
                val url = "${DynamicEndpointManager.getUrl(ctx)}/conta/sessao"
                val corpo = JSONObject()
                    .put("conta", conta)
                    .put("dispositivo", dispositivo)
                    .put("token_hash", hash)
                    .put("criado_em", dados.optLong("criado"))
                    .toString()
                val client = okhttp3.OkHttpClient()
                fun enviar(apiToken: String): Pair<Boolean, String> {
                    val req = okhttp3.Request.Builder()
                        .url(url)
                        .addHeader("x-token", apiToken)
                        .post(corpo.toRequestBody("application/json".toMediaType()))
                        .build()
                    client.newCall(req).execute().use { res ->
                        val sucesso = res.isSuccessful
                        val detalhe = when {
                            sucesso -> "espelhada no Hub"
                            res.code == 401 -> "Hub recusou (401): ${res.body?.string()?.take(80)?.replace("\"", "") ?: "token"}"
                            res.code == 404 -> "Hub sem endpoint de sessão (atualize o servidor)"
                            else -> "Hub respondeu ${res.code}"
                        }
                        return Pair(sucesso, detalhe)
                    }
                }
                val tokenPrimario = DynamicEndpointManager.getToken(ctx)
                var (sucesso, detalhe) = enviar(tokenPrimario)
                if (!sucesso && detalhe.contains("(401)") && BuildConfig.CLOUD_HUB_TOKEN.isNotBlank() && tokenPrimario != BuildConfig.CLOUD_HUB_TOKEN) {
                    val retry = enviar(BuildConfig.CLOUD_HUB_TOKEN)
                    sucesso = retry.first
                    detalhe = if (sucesso) "espelhada no Hub (token padrão)" else retry.second
                }
                ok = sucesso
                msg = detalhe
            } catch (_: Exception) {
                ok = false
            }
            val quando = java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale("pt", "BR"))
                .format(java.util.Date())
            p(ctx).edit()
                .putBoolean("nuvem_ok", ok)
                .putString("nuvem_msg", msg)
                .putString("nuvem_quando", quando)
                .apply()
        }.start()
}
}
