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
    private val rankingHeader: LinearLayout
    private val rankingContainer: LinearLayout
    private val inputNomeCla: EditText
    private val inputAlvoDuelo: EditText
    private val inputMetaDuelo: EditText
    private val inputIdRestaurar: EditText

    init {
        orientation = VERTICAL
        val card = CopilotDesignSystem.createCard(context)
        addView(card)

        card.addView(CopilotDesignSystem.createSectionTitle(context, "RANKING GLOBAL AO VIVO"))

        rankingHeader = criarCabecalhoRanking(context)
        rankingContainer = LinearLayout(context).apply { orientation = VERTICAL }
        card.addView(rankingHeader)
        card.addView(rankingContainer)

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
                rankingContainer.removeAllViews()
                if (arr == null || arr.length() == 0) {
                    rankingContainer.addView(
                        TextView(context).apply {
                            text = "Nenhum piloto ranqueado ainda."
                            textSize = 12f
                            typeface = Typeface.MONOSPACE
                            setTextColor(Color.parseColor("#64748B"))
                            setPadding(12, 12, 12, 12)
                        }
                    )
                    return@withContext
                }
                for (i in 0 until arr.length()) {
                    val item = arr.getJSONObject(i)
                    val pos = i + 1
                    rankingContainer.addView(criarLinhaRanking(context, pos, item))
                }
            }
        }
    }

    private fun criarCabecalhoRanking(ctx: Context): LinearLayout = LinearLayout(ctx).apply {
        orientation = LinearLayout.HORIZONTAL
        setPadding(10, 8, 10, 8)
        background = CopilotDesignSystem.createCard(ctx).background
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
            setMargins(0, 0, 0, 2)
        }
        fun cel(texto: String, weight: Float, cor: Int): TextView = TextView(ctx).apply {
            text = texto
            textSize = 10.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setTextColor(cor)
            layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, weight)
        }
        addView(cel("#", 0.5f, Color.parseColor("#FFD600")))
        addView(cel("PILOTO", 2.6f, Color.parseColor("#94A3B8")))
        addView(cel("LV", 0.8f, Color.parseColor("#94A3B8")))
        addView(cel("XP", 1.4f, Color.parseColor("#94A3B8")))
        addView(cel("CLÃ", 1.6f, Color.parseColor("#94A3B8")))
    }

    private fun criarLinhaRanking(ctx: Context, pos: Int, item: JSONObject): LinearLayout =
        LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(10, 7, 10, 7)
            val fundo = if (pos % 2 == 0) 0xFF0F1626.toInt() else 0xFF0B0F19.toInt()
            background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = CopilotDesignSystem.dp(ctx, 8).toFloat()
                setColor(fundo)
            }
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, 2, 0, 2)
            }
            val corPos = when (pos) {
                1 -> Color.parseColor("#FFD600")
                2 -> Color.parseColor("#C0C0C0")
                3 -> Color.parseColor("#CD7F32")
                else -> Color.parseColor("#00E5FF")
            }
            fun cel(texto: String, weight: Float, cor: Int, bold: Boolean = false): TextView =
                TextView(ctx).apply {
                    text = texto
                    textSize = 11.5f
                    typeface = if (bold) Typeface.create(Typeface.DEFAULT, Typeface.BOLD) else Typeface.DEFAULT
                    setTextColor(cor)
                    layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, weight)
                    maxLines = 1
                }
            addView(cel(if (pos <= 3) listOf("①", "②", "③")[pos - 1] else "$pos", 0.5f, corPos, true))
            addView(cel(item.optString("apelido", "piloto"), 2.6f, Color.parseColor("#F8FAFC"), true))
            addView(cel("${item.optInt("nivel", 1)}", 0.8f, Color.parseColor("#7C4DFF")))
            addView(cel("${item.optInt("xp", 0)}", 1.4f, Color.parseColor("#00E676")))
            addView(cel(item.optString("cla", "—"), 1.6f, Color.parseColor("#3296FF")))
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
