package com.seuprojeto.copilot.data.memory

import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONObject

/**
 * Blindagem única contra erros de leitura:
 *  - Mutex: apenas UMA leitura de tela por vez (zero colisão entre serviços)
 *  - Árvore de acessibilidade com proteção contra nós nulos/expirados
 *  - Último texto válido preservado como fallback
 *  - parseJsonSeguro: valida antes de fazer parse (ignora HTML de erro do Render/APIs)
 */
object SafeReadingGuard {

    private val leituraMutex = Mutex()

    /**
     * Tenta travar a leitura SEM bloquear (retorna null se outra leitura estiver em andamento).
     * Ideal para a Main Thread da acessibilidade durante transições de tela.
     */
    fun <T> tryComLeitura(block: () -> T): T? {
        if (!leituraMutex.tryLock()) return null
        return try {
            block()
        } finally {
            leituraMutex.unlock()
        }
    }

    @Volatile
    var ultimoTextoValidoTela: String = ""
        private set

    /** Lê a árvore de acessibilidade com segurança total. */
    suspend fun lerTelaComSeguranca(
        rootNode: AccessibilityNodeInfo?,
        pacoteProprioApp: String
    ): String = leituraMutex.withLock {
        if (rootNode == null) return@withLock ultimoTextoValidoTela

        val pkg = rootNode.packageName?.toString() ?: ""
        if (pkg == pacoteProprioApp || pkg == "com.android.systemui") {
            return@withLock ultimoTextoValidoTela
        }

        val textosColetados = LinkedHashSet<String>()
        try {
            extrairTextosRecursivo(rootNode, textosColetados, profundidade = 0)
        } catch (_: Exception) {
            return@withLock ultimoTextoValidoTela
        }

        val resultado = textosColetados.joinToString(" | ").take(600)
        if (resultado.length >= 6) {
            ultimoTextoValidoTela = resultado
        }
        ultimoTextoValidoTela
    }

    private fun extrairTextosRecursivo(
        node: AccessibilityNodeInfo?,
        destino: MutableSet<String>,
        profundidade: Int
    ) {
        if (node == null || profundidade > 14 || destino.size >= 30) return

        val txt = node.text?.toString()?.trim()
        if (!txt.isNullOrBlank() && txt.length in 2..120) {
            destino.add(txt)
        } else {
            val desc = node.contentDescription?.toString()?.trim()
            if (!desc.isNullOrBlank() && desc.length in 2..120) {
                destino.add(desc)
            }
        }

        for (i in 0 until node.childCount) {
            val filho = try { node.getChild(i) } catch (_: Exception) { null }
            extrairTextosRecursivo(filho, destino, profundidade + 1)
        }
    }

    /**
     * Valida e faz parse de respostas HTTP com segurança.
     * Retorna null quando o servidor retorna HTML de erro/hibernação ou texto inválido.
     */
    fun parseJsonSeguro(respostaBruta: String?): JSONObject? {
        if (respostaBruta.isNullOrBlank()) return null
        val limpo = respostaBruta.trim()
        if (!limpo.startsWith("{")) return null
        return try {
            JSONObject(limpo)
        } catch (_: Exception) {
            null
        }
    }

    /** parseJsonSeguro para arrays (endpoints que retornam [...]). */
    fun parseJsonArraySeguro(respostaBruta: String?): org.json.JSONArray? {
        if (respostaBruta.isNullOrBlank()) return null
        val limpo = respostaBruta.trim()
        if (!limpo.startsWith("[")) return null
        return try {
            org.json.JSONArray(limpo)
        } catch (_: Exception) {
            null
        }
    }
}
