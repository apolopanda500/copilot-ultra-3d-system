package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.seuprojeto.copilot.CopilotDesignSystem
import com.seuprojeto.copilot.automation.engine.V7HyperModules
import com.seuprojeto.copilot.domain.rpg.MasterProgressionSystem
import com.seuprojeto.copilot.services.external.SocialMultiverseBridge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Card da Aba Nucleo: Ranking Global ao vivo, Criar/Entrar em Cla,
 * Desafio PvP assincrono e Backup Zero-Knowledge na nuvem.
 */
class GlobalArenaSocialCard(
    context: Context,
    private val urlHubNuvem: String
) : LinearLayout(context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val txtPlacarMundial: TextView
    private val inputNomeCla: EditText
    private val inputAlvoDuelo: EditText
    private val inputMetaDuelo: EditText
    private val inputIdRestaurar: EditText

    init {
        orientation = VERTICAL
        val card = CopilotDesignSystem.createCard(context)
        addView(card)

        card.addView(CopilotDesignSystem.createSectionTitle(context, "Ranking Global ao Vivo"))

        txtPlacarMundial = TextView(context).apply {
            setTextColor(Color.parseColor("#F8FAFC"))
            textSize = 12f
            typeface = Typeface.MONOSPACE
            text = "Carregando classificacao mundial..."
            setPadding(0, 4, 0, 12)
        }
        card.addView(txtPlacarMundial)

        card.addView(
            CopilotDesignSystem.createButton(
                context, "ATUALIZAR RANKING", CopilotDesignSystem.Tone.NEUTRAL, true, true
            ) { atualizarRanking() }
        )

        card.addView(CopilotDesignSystem.createSectionTitle(context, "Esquadrao / Cla"))
        inputNomeCla = criarCampo(context, "Tag do Cla (ex: OMEGA_BR)")
        card.addView(inputNomeCla)
        card.addView(
            CopilotDesignSystem.createButton(
                context, "CRIAR / ENTRAR NO CLA (+100 XP COLETIVO)", CopilotDesignSystem.Tone.NEUTRAL, true, true
            ) {
                val tag = inputNomeCla.text.toString().trim()
                if (tag.isNotEmpty()) {
                    scope.launch {
                        val ok = postJson(
                            "/v7/cla/criar",
                            JSONObject().apply {
                                put("nome_cla", tag)
                                put("lider_id", SocialMultiverseBridge.obterIdUnicoUsuario(context))
                                put("lider_nome", SocialMultiverseBridge.obterApelido(context))
                            }
                        )
                        if (ok) {
                            Toast.makeText(context, "Conectado ao Cla ${tag.uppercase()}!", Toast.LENGTH_SHORT).show()
                            atualizarRanking()
                        } else {
                            Toast.makeText(context, "Falha ao entrar no cla.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        )

        card.addView(CopilotDesignSystem.createSectionTitle(context, "Duelo de Arena (desafiar piloto)"))
        inputAlvoDuelo = criarCampo(context, "ID do Piloto Rival (ex: PILOT-8056)")
        card.addView(inputAlvoDuelo)
        inputMetaDuelo = criarCampo(context, "Desafio (ex: Completar 3 missoes hoje)")
        card.addView(inputMetaDuelo)
        card.addView(
            CopilotDesignSystem.createButton(
                context, "LANCAR DESAFIO PVP (50 XP)", CopilotDesignSystem.Tone.PRIMARY, true, true
            ) {
                val alvo = inputAlvoDuelo.text.toString().trim().uppercase()
                val meta = inputMetaDuelo.text.toString().trim()
                if (alvo.isNotEmpty() && meta.isNotEmpty()) {
                    scope.launch {
                        val ok = postJson(
                            "/v7/duelo/desafiar",
                            JSONObject().apply {
                                put("desafiante_id", SocialMultiverseBridge.obterIdUnicoUsuario(context))
                                put("desafiante_nome", SocialMultiverseBridge.obterApelido(context))
                                put("alvo_id", alvo)
                                put("meta_descricao", meta)
                                put("xp_apostado", 50)
                            }
                        )
                        if (ok) {
                            inputMetaDuelo.setText("")
                            runCatching {
                                MasterProgressionSystem.processarEventoReal(
                                    context,
                                    MasterProgressionSystem.EventoReal.INTERACAO_SOCIAL
                                )
                            }
                            Toast.makeText(context, "Desafio enviado para $alvo!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Falha ao enviar desafio.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        )

        card.addView(CopilotDesignSystem.createSectionTitle(context, "Backup Zero-Knowledge PQC"))
        card.addView(
            CopilotDesignSystem.createButton(
                context, "SALVAR BACKUP NA NUVEM", CopilotDesignSystem.Tone.SUCCESS, true, true
            ) {
                scope.launch {
                    val ok = V7HyperModules.sincronizarBackupZeroKnowledge(
                        context = context,
                        urlHub = urlHubNuvem,
                        jsonProgressoCompleto = null,
                        senhaMestreUsuario = null
                    )
                    if (ok) {
                        runCatching {
                            MasterProgressionSystem.processarEventoReal(
                                context,
                                MasterProgressionSystem.EventoReal.BACKUP_PQC
                            )
                        }
                        Toast.makeText(context, "Save cifrado salvo na nuvem (+45 XP)!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Falha ao sincronizar backup.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
        inputIdRestaurar = criarCampo(context, "ID do piloto antigo (ex: PILOT-8056)")
        card.addView(inputIdRestaurar)
        card.addView(
            CopilotDesignSystem.createButton(
                context, "RESTAURAR DA NUVEM", CopilotDesignSystem.Tone.NEUTRAL, true, true
            ) {
                val id = inputIdRestaurar.text.toString().trim()
                if (id.isNotEmpty()) {
                    scope.launch {
                        val result = V7HyperModules.restaurarBackupZeroKnowledge(context, urlHubNuvem, id)
                        if (result.isSuccess) {
                            Toast.makeText(context, "Save restaurado da nuvem!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(
                                context,
                                "Falha: ${result.exceptionOrNull()?.message ?: "erro desconhecido"}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        )

        atualizarRanking()
    }

    fun atualizarRanking() {
        scope.launch {
            val json = getJson("/v7/ranking")
            withContext(Dispatchers.Main) {
                val arr = json?.optJSONArray("ranking_top_20")
                if (arr == null || arr.length() == 0) {
                    txtPlacarMundial.text = "Nenhum piloto ranqueado ainda."
                    return@withContext
                }
                val sb = StringBuilder()
                for (i in 0 until arr.length()) {
                    val item = arr.getJSONObject(i)
                    val pos = i + 1
                    val medalha = when (pos) {
                        1 -> "1o"
                        2 -> "2o"
                        3 -> "3o"
                        else -> "#$pos"
                    }
                    sb.append(
                        "$medalha ${item.optString("apelido")} [${item.optString("cla")}]\n" +
                            "   Lv.${item.optInt("nivel")} (${item.optString("titulo")}) - ${item.optInt("xp")} XP\n"
                    )
                }
                txtPlacarMundial.text = sb.toString().trim()
            }
        }
    }

    private fun criarCampo(context: Context, dica: String): EditText =
        EditText(context).apply {
            hint = dica
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#94A3B8"))
            setBackgroundColor(Color.parseColor("#0B0F19"))
            setPadding(24, 18, 24, 18)
        }

    private suspend fun getJson(path: String): JSONObject? = withContext(Dispatchers.IO) {
        try {
            val conn = (URL("${urlHubNuvem.trimEnd('/')}$path").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 8000
            }
            if (conn.responseCode in 200..299) {
                JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            } else null
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun postJson(path: String, body: JSONObject): Boolean = withContext(Dispatchers.IO) {
        try {
            val conn = (URL("${urlHubNuvem.trimEnd('/')}$path").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 6000
                readTimeout = 8000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            conn.responseCode in 200..299
        } catch (_: Exception) {
            false
        }
    }
}
