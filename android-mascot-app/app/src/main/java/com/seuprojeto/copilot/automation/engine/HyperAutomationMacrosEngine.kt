package com.seuprojeto.copilot.automation.engine

import android.accessibilityservice.AccessibilityService
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.accessibility.AccessibilityNodeInfo
import com.seuprojeto.copilot.CopilotAccessibilityService
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import kotlinx.coroutines.delay

object HyperAutomationMacrosEngine {

    /**
     * PODER 1 - VISAO DE TELA EM TEMPO REAL (le texto visivel no app aberto)
     */
    fun extrairTextoCompletoDaTelaAtual(service: AccessibilityService? = CopilotAccessibilityService.instance): String {
        val root = service?.rootInActiveWindow
            ?: return "Ative o servico de Acessibilidade do Copilot para eu ler o que esta na tela."
        val textos = linkedSetOf<String>()
        coletarTextosRecursivo(root, textos)
        return if (textos.isEmpty()) {
            "Nenhum texto legivel encontrado nesta tela."
        } else {
            val compilado = textos.take(45).joinToString(" · ")
            CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Leitura de Tela", "${textos.size} blocos lidos")
            "Conteudo visivel na tela:\n$compilado"
        }
    }

    private fun coletarTextosRecursivo(node: AccessibilityNodeInfo?, out: MutableSet<String>) {
        if (node == null || out.size >= 60) return
        val t = node.text?.toString()?.trim()
        val d = node.contentDescription?.toString()?.trim()
        if (!t.isNullOrEmpty() && t.length > 1) out.add(t)
        else if (!d.isNullOrEmpty() && d.length > 1) out.add(d)
        for (i in 0 until node.childCount) {
            coletarTextosRecursivo(node.getChild(i), out)
        }
    }

    /**
     * PODER 2 - AREA DE TRANSFERENCIA INTELIGENTE
     */
    fun lerAreaTransferencia(context: Context): String {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val texto = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()?.trim() ?: ""
        return if (texto.isEmpty()) "Área de transferência vazia." else texto
    }

    fun copiarParaAreaTransferencia(context: Context, rotulo: String, texto: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText(rotulo, texto))
    }

    /**
     * PODER 3 - MACROS ENCADEADAS
     * Ex: "/macro abrir whatsapp -> esperar 2s -> ler tela"
     */
    suspend fun executarMacroSequencial(
        context: Context,
        roteiroMacro: String,
        onPassoExecutado: (String) -> Unit
    ): String {
        val passos = roteiroMacro.split("->").map { it.trim() }.filter { it.isNotEmpty() }
        if (passos.isEmpty()) return "Uso: /macro passo 1 -> passo 2 -> passo 3"
        val relatorio = mutableListOf<String>()
        for ((idx, passo) in passos.withIndex()) {
            val low = passo.lowercase()
            val resultadoPasso = when {
                low.startsWith("esperar ") || low.startsWith("aguardar ") -> {
                    val segs = Regex("\\d+").find(low)?.value?.toLongOrNull()?.coerceIn(1L, 15L) ?: 2L
                    delay(segs * 1000L)
                    "Aguardou ${segs}s"
                }
                low == "ler tela" || low == "/readscreen" -> extrairTextoCompletoDaTelaAtual()
                else -> {
                    val resAndroid = try {
                        UniversalAndroidAppPilot.executarAcaoUniversal(
                            context = context,
                            service = CopilotAccessibilityService.instance,
                            comando = passo
                        )
                    } catch (e: Exception) { "Erro: ${e.message?.take(120)}" }
                    resAndroid.ifEmpty { "Passo '${passo}' processado" }
                }
            }
            val linha = "${idx + 1}. $resultadoPasso"
            relatorio.add(linha)
            onPassoExecutado(linha)
            delay(450L)
        }
        CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Macro Concluída", "${passos.size} passos executados")
        return "Macro concluida (${passos.size} etapas):\n${relatorio.joinToString("\n")}"
    }
}
