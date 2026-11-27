/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System - UnifiedEcosystemRouter
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */

package com.seuprojeto.copilot.automation.engine

import android.content.Context
import com.seuprojeto.copilot.domain.rpg.MasterProgressionSystem
import com.seuprojeto.copilot.services.external.SocialMultiverseBridge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject

object UnifiedEcosystemRouter {

    const val URL_HUB_PRODUCAO = "https://copilot-ultra-3d-hub.onrender.com"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    @Volatile
    var onNotificarMascoteUi: ((mensagem: String, falarVoz: Boolean) -> Unit)? = null

    @Volatile
    var onAtualizarCardsTela: (() -> Unit)? = null

    @Volatile
    var onAcionarVozViaNotificacao: (() -> Unit)? = null

    /**
     * Ponto único para registrar qualquer conquista real, evoluir nível e avisar o mascote.
     * Retorna true se houve subida de nível.
     */
    fun registrarEventoRealEAtualizarTudo(
        context: Context,
        evento: MasterProgressionSystem.EventoReal,
        detalheOpcional: String? = null
    ): Boolean {
        val novidades = MasterProgressionSystem.processarEventoReal(context, evento)
        val patente = MasterProgressionSystem.obterPatenteAtual(context)
        val xpAtual = MasterProgressionSystem.obterXpAtual(context)

        // Notifica subida de nível e conquistas primeiro
        novidades.filter { it.startsWith("⬆️ NÍVEL") }.forEach { n ->
            onNotificarMascoteUi?.invoke("🏆 $n", true)
        }
        novidades.filter { it.startsWith("🏅") }.forEach { n ->
            onNotificarMascoteUi?.invoke(n, true)
        }

        if (novidades.isEmpty() && !detalheOpcional.isNullOrBlank()) {
            onNotificarMascoteUi?.invoke("✨ +${evento.xpBase} XP • $detalheOpcional", false)
        } else if (novidades.isEmpty()) {
            onNotificarMascoteUi?.invoke("✨ +${evento.xpBase} XP ($xpAtual/total)", false)
        }

        onAtualizarCardsTela?.invoke()
        return novidades.any { it.startsWith("⬆️ NÍVEL") }
    }

    /**
     * Monta o pacote oficial de telemetria real enviado a cada pulso para o Hub no Render.
     */
    fun gerarPayloadTelemetriaReal(context: Context, modoAtual: String): JSONObject {
        val patente = MasterProgressionSystem.obterPatenteAtual(context)
        return JSONObject().apply {
            put("apelido", SocialMultiverseBridge.obterApelido(context))
            put("modo", modoAtual)
            put("nivelRpg", patente.nivel)
            put("patente", patente.titulo)
            put("xpAtual", MasterProgressionSystem.obterXpAtual(context))
            put("xpProximoNivel", patente.xpNecessario)
            put("metaAtual", patente.requisitoDesafio)
        }
    }

    /**
     * Verifica mensagens diretas enviadas por outros usuários online e entrega no mascote.
     */
    fun verificarMensagensDeOutrosPilotos(context: Context, urlHub: String = URL_HUB_PRODUCAO) {
        scope.launch {
            val feed = SocialMultiverseBridge.sincronizarFeedSocial(context, urlHub) ?: return@launch
            val diretas = feed.optJSONArray("novas_mensagens_diretas") ?: return@launch

            for (i in 0 until diretas.length()) {
                val msgObj = diretas.optJSONObject(i) ?: continue
                val remetente = msgObj.optString("remetente_nome", "Piloto")
                val tipo = msgObj.optString("tipo", "MENSAGEM")
                val conteudo = msgObj.optString("conteudo", "")

                if (tipo == "PRESENTE_XP") {
                    registrarEventoRealEAtualizarTudo(
                        context,
                        MasterProgressionSystem.EventoReal.INTERACAO_SOCIAL,
                        "Presente recebido de $remetente!"
                    )
                }

                onNotificarMascoteUi?.invoke("💬 Mensagem de $remetente: $conteudo", true)
            }
        }
    }
}