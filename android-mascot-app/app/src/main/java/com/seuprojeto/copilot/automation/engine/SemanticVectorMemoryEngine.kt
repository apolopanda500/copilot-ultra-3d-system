package com.seuprojeto.copilot.automation.engine

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.sqrt

data class DocumentoMemoriaSemantica(
    val id: String,
    val categoria: String,
    val conteudo: String,
    val timestampMs: Long
)

/** Memória semântica local: TF-IDF leve + similaridade de cosseno, 100% offline. */
object SemanticVectorMemoryEngine {

    private const val PREFS = "copilot_semantic_memory_v1"
    private const val KEY_DOCS = "docs_vetoriais_json"
    private const val MAX_DOCS = 120

    private val STOPWORDS = setOf(
        "de", "da", "do", "das", "dos", "em", "no", "na", "nos", "nas",
        "um", "uma", "uns", "umas", "o", "a", "os", "as", "e", "ou",
        "que", "para", "com", "por", "como", "mais", "mas", "se", "ao"
    )

    fun indexarDocumento(context: Context, categoria: String, textoRaw: String) {
        val limpo = textoRaw.trim()
        if (limpo.length < 12) return

        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val arr = try { JSONArray(sp.getString(KEY_DOCS, "[]")) } catch (_: Exception) { JSONArray() }

        val resumo = limpo.take(600)
        for (i in (arr.length() - 1) downTo maxOf(0, arr.length() - 10)) {
            if (arr.optJSONObject(i)?.optString("conteudo") == resumo) return
        }

        val novo = JSONObject()
            .put("id", "MEM_${System.currentTimeMillis()}")
            .put("categoria", categoria)
            .put("conteudo", resumo)
            .put("ts", System.currentTimeMillis())

        val filtrado = JSONArray()
        val inicio = maxOf(0, arr.length() - (MAX_DOCS - 1))
        for (i in inicio until arr.length()) filtrado.put(arr.getJSONObject(i))
        filtrado.put(novo)

        sp.edit().putString(KEY_DOCS, filtrado.toString()).apply()
    }

    fun buscarContextoRelevante(context: Context, query: String, topK: Int = 3): List<DocumentoMemoriaSemantica> {
        val vecQuery = vetorizarTexto(query)
        if (vecQuery.isEmpty()) return emptyList()

        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val arr = try { JSONArray(sp.getString(KEY_DOCS, "[]")) } catch (_: Exception) { return emptyList() }

        val ranqueados = mutableListOf<Pair<Double, DocumentoMemoriaSemantica>>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val conteudo = obj.optString("conteudo", "")
            val sim = similaridadeCosseno(vecQuery, vetorizarTexto(conteudo))
            if (sim >= 0.16) {
                ranqueados.add(
                    sim to DocumentoMemoriaSemantica(
                        id = obj.optString("id"),
                        categoria = obj.optString("categoria", "GERAL"),
                        conteudo = conteudo,
                        timestampMs = obj.optLong("ts", 0L)
                    )
                )
            }
        }

        ranqueados.sortByDescending { it.first }
        return ranqueados.take(topK).map { it.second }
    }

    fun quantidadeDocumentos(context: Context): Int {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return try { JSONArray(sp.getString(KEY_DOCS, "[]")).length() } catch (_: Exception) { 0 }
    }

    private fun vetorizarTexto(texto: String): Map<String, Double> {
        val tokens = texto.lowercase()
            .split(Regex("[^a-zA-Z0-9áéíóúâêîôûãõçÁÉÍÓÚÂÊÎÔÛÃÕÇ]+"))
            .filter { it.length >= 3 && it !in STOPWORDS }
        if (tokens.isEmpty()) return emptyMap()

        val freq = mutableMapOf<String, Double>()
        for (t in tokens) freq[t] = (freq[t] ?: 0.0) + 1.0
        val total = tokens.size.toDouble()
        freq.replaceAll { _, v -> v / total }
        return freq
    }

    private fun similaridadeCosseno(v1: Map<String, Double>, v2: Map<String, Double>): Double {
        if (v1.isEmpty() || v2.isEmpty()) return 0.0
        var dot = 0.0
        var norm1 = 0.0
        var norm2 = 0.0
        for ((k, a) in v1) {
            norm1 += a * a
            val b = v2[k]
            if (b != null) dot += a * b
        }
        for ((_, b) in v2) norm2 += b * b
        val denom = sqrt(norm1) * sqrt(norm2)
        return if (denom > 0.0) dot / denom else 0.0
    }
}
