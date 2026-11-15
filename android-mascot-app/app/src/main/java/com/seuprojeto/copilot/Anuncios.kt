/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Inteligência de anúncios)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 * Conhece TODOS os formatos de anúncio que aparecem no caminho e trata cada um
 * do jeito certo: espera os segundos reais de cada um, reconhece as armadilhas
 * (X falso, botão gigante, "instalar", contagem que reinicia) e guarda tudo no
 * catálogo para aprender o comportamento de cada plataforma.
 * Nunca toca em CTA de anunciante.
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.Context
import android.view.accessibility.AccessibilityNodeInfo
import org.json.JSONObject

object Anuncios {

    enum class Formato(val rotulo: String) {
        VIDEO_RECOMPENSADO("vídeo recompensado"),
        INTERSTICIAL("tela cheia (intersticial)"),
        NATIVO("nativo no feed"),
        BANNER("banner"),
        JOGAVEL("anúncio jogável"),
        PESQUISA("pesquisa/anúncio de loja"),
        DESCONHECIDO("formato não identificado")
    }

    private const val PREFS = "copilot_anuncios"

    private val PISTAS_JOGAVEL = listOf("jogar", "play", "jogo", "mini game", "minigame", "toque para jogar")
    private val PISTAS_PESQUISA = listOf("responda", "pesquisa", "survey", "avaliação", "quantas")
    private val PISTAS_VIDEO = listOf("seja recompensado", "recompensado após", "assista", "watch", "rewarded", "vídeo")
    private val PISTAS_INTERSTICIAL = listOf("pular", "skip", "fechar", "anúncio", "anuncio", "advertisement", "publicidade")
    private val PISTAS_NATIVO = listOf("patrocinado", "publicidade", "sponsored", "ad")
    private val PISTAS_LOJA = listOf("instalar", "install", "abrir app", "google play", "app store", "baixar", "download")

    /** Armadilhas clássicas (não são fechar de verdade). */
    val ARMADILHAS = listOf(
        "instalar", "install", "baixar", "download", "abrir", "open", "continuar", "continue",
        "saiba mais", "learn more", "visitar", "visit", "comprar", "buy", "assinar", "subscribe",
        "jogar", "play", "grátis", "free", "resgatar", "claim", "get", "ganhar", "receber",
        "toque para", "tap to", "deslize", "swipe", "girar", "roleta", "sorteio"
    )

    private val CONTAGEM_RE = Regex("""(\d{1,3})\s*(s\b|seg\b|segundos?\b)""", RegexOption.IGNORE_CASE)

    // ------------------------------------------------------------------
    // LEITURA DA TELA
    // ------------------------------------------------------------------
    private fun textos(root: AccessibilityNodeInfo, limite: Int = 160): List<String> {
        val out = ArrayList<String>(limite)
        val fila = ArrayDeque<AccessibilityNodeInfo>()
        fila.add(root)
        var v = 0
        while (fila.isNotEmpty() && v < 400) {
            val n = fila.removeFirst()
            v++
            val t = n.text?.toString()?.trim().orEmpty()
            val d = n.contentDescription?.toString()?.trim().orEmpty()
            if (t.isNotEmpty()) out.add(t)
            if (d.isNotEmpty()) out.add(d)
            for (i in 0 until n.childCount) n.getChild(i)?.let { fila.add(it) }
        }
        return out
    }

    /** Segundos de contagem que o anúncio impõe (o maior número com "s"). */
    fun segundosDeEspera(root: AccessibilityNodeInfo?): Int {
        if (root == null) return 0
        var maior = 0
        textos(root).forEach { texto ->
            CONTAGEM_RE.findAll(texto.lowercase()).forEach { m ->
                val n = m.groupValues[1].toIntOrNull() ?: 0
                if (n in 1..90 && n > maior) maior = n
            }
        }
        return maior
    }

    fun classificar(root: AccessibilityNodeInfo?, pkg: String?, cls: String?): Formato {
        val alvo = listOf(pkg.orEmpty(), cls.orEmpty()).joinToString(" ").lowercase()
        val juntos = if (root != null) textos(root).joinToString(" ").lowercase() else alvo
        val tudo = "$alvo $juntos"
        if (PISTAS_JOGAVEL.any { tudo.contains(it) } && contemContagem(juntos)) return Formato.JOGAVEL
        if (PISTAS_PESQUISA.any { tudo.contains(it) }) return Formato.PESQUISA
        if (PISTAS_LOJA.any { tudo.contains(it) } && contemContagem(juntos)) return Formato.PESQUISA
        if (PISTAS_VIDEO.any { juntos.contains(it) }) return Formato.VIDEO_RECOMPENSADO
        if (contemContagem(juntos) && PISTAS_INTERSTICIAL.any { tudo.contains(it) }) return Formato.INTERSTICIAL
        if (PISTAS_NATIVO.any { tudo.contains(it) }) return Formato.NATIVO
        if (alvo.contains("ad") || alvo.contains("reward")) return Formato.INTERSTICIAL
        return Formato.DESCONHECIDO
    }

    private fun contemContagem(texto: String) = CONTAGEM_RE.containsMatchIn(texto)

    /** Armadilhas presentes na tela agora (para nunca tocar nelas). */
    fun armadilhasNaTela(root: AccessibilityNodeInfo?): List<String> {
        if (root == null) return emptyList()
        val juntos = textos(root).joinToString(" ").lowercase()
        return ARMADILHAS.filter { juntos.contains(it) }
    }

    // ------------------------------------------------------------------
    // CATÁLOGO APRENDIDO (persistente)
    // ------------------------------------------------------------------
    private fun p(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    @Synchronized
    fun registrar(ctx: Context, formato: Formato, segundos: Int, pkg: String?) {
        val pref = p(ctx)
        val cat = try {
            JSONObject(pref.getString("catalogo", "{}").orEmpty())
        } catch (_: Exception) {
            JSONObject()
        }
        val chave = formato.name
        val item = cat.optJSONObject(chave) ?: JSONObject()
        item.put("vezes", item.optInt("vezes", 0) + 1)
        if (segundos > 0) {
            val lista = item.optJSONArray("segundos") ?: org.json.JSONArray()
            if (lista.length() < 40) lista.put(segundos)
            item.put("segundos", lista)
            val maior = item.optInt("maior_espera", 0)
            if (segundos > maior) item.put("maior_espera", segundos)
        }
        item.put("ultimo_pacote", pkg.orEmpty())
        item.put("ultimo_em", System.currentTimeMillis())
        cat.put(chave, item)
        pref.edit().putString("catalogo", cat.toString()).apply()
        ScreenEventLog.registrar(
            "ADS",
            "${formato.rotulo} · ${if (segundos > 0) "${segundos}s" else "sem contagem"}"
        )
        LivingMemory.registrar(
            ctx, "ANÚNCIO",
            "Formato aprendido: ${formato.rotulo}${if (segundos > 0) " (${segundos}s)" else ""}."
        )
    }

    @Synchronized
    fun registrarArmadilha(ctx: Context, rotulo: String) {
        val pref = p(ctx)
        val mapa = try {
            JSONObject(pref.getString("armadilhas", "{}").orEmpty())
        } catch (_: Exception) {
            JSONObject()
        }
        mapa.put(rotulo.lowercase().take(30), mapa.optInt(rotulo.lowercase().take(30), 0) + 1)
        pref.edit().putString("armadilhas", mapa.toString()).apply()
    }

    /** Resumo curto para o painel: formatos, tempos e armadilhas. */
    fun resumo(ctx: Context): String {
        val pref = p(ctx)
        val cat = try {
            JSONObject(pref.getString("catalogo", "{}").orEmpty())
        } catch (_: Exception) {
            JSONObject()
        }
        if (cat.length() == 0) return "Nenhum anúncio estudado ainda."
        val linhas = ArrayList<String>()
        cat.keys().forEach { chave ->
            val item = cat.optJSONObject(chave) ?: return@forEach
            val formato = try {
                Formato.valueOf(chave).rotulo
            } catch (_: Exception) {
                chave.lowercase()
            }
            val vezes = item.optInt("vezes", 0)
            val maior = item.optInt("maior_espera", 0)
            linhas.add("• $formato · $vezes× ${if (maior > 0) "· até ${maior}s" else ""}".trim())
        }
        val arm = try {
            JSONObject(pref.getString("armadilhas", "{}").orEmpty())
        } catch (_: Exception) {
            JSONObject()
        }
        if (arm.length() > 0) {
            val total = arm.keys().asSequence().sumOf { arm.optInt(it, 0) }
            val piores = arm.keys().asSequence().sortedByDescending { arm.optInt(it, 0) }
                .take(4).joinToString(", ") { "$it (${arm.optInt(it, 0)})" }
            linhas.add("⚠ armadilhas evitadas: $total · $piores")
        }
        return linhas.joinToString("\n")
    }

    /** Maior espera já observada para este formato (0 se nunca visto). */
    fun esperaConhecida(ctx: Context, formato: Formato): Int {
        val cat = try {
            JSONObject(p(ctx).getString("catalogo", "{}").orEmpty())
        } catch (_: Exception) {
            return 0
        }
        return cat.optJSONObject(formato.name)?.optInt("maior_espera", 0) ?: 0
    }
}
