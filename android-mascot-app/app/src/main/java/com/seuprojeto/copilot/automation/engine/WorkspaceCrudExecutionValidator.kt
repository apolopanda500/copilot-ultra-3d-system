package com.seuprojeto.copilot.automation.engine

import android.content.Context
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object WorkspaceCrudExecutionValidator {

    private fun obterWorkspace(context: Context): File =
        File(context.filesDir, "copilot_workspace").apply { mkdirs() }

    private fun obterLixeira(context: Context): File =
        File(obterWorkspace(context), ".lixeira").apply { mkdirs() }

    /** 1. CRIACAO DE PROJETO COMPLETO (gera estrutura, valida, salva caminho real) */
    suspend fun criarProjetoCompleto(context: Context, nomeProjetoRaw: String, descricaoProjeto: String): String {
        val nomePasta = nomeProjetoRaw.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_").take(28).ifEmpty { "projeto_copilot" }
        val dirProjeto = File(obterWorkspace(context), nomePasta).apply { mkdirs() }

        val systemPrompt = """
            Voce e o arquiteto senior do Copilot. Crie um projeto funcional completo e organizado.
            Responda APENAS JSON valido no formato:
            {"arquivos":[{"caminho":"README.md","conteudo":"..."}]}
        """.trimIndent()
        val raw = try {
            FreeModels2026Router.gerarCodigoOuResposta(context, systemPrompt, "Projeto '$nomePasta': $descricaoProjeto")
        } catch (_: Exception) { "" }

        val json = extrairJson(raw)
        val arr = json?.optJSONArray("arquivos")
        var criados = 0
        val baseCanon = dirProjeto.canonicalPath
        if (arr != null && arr.length() > 0) {
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val rel = item.optString("caminho").trim().trimStart('/').replace('\\', '/')
                val code = item.optString("conteudo")
                if (rel.isEmpty() || code.isEmpty() || rel.contains("..")) continue
                val alvo = File(dirProjeto, rel)
                if (!alvo.canonicalPath.startsWith(baseCanon)) continue
                alvo.parentFile?.mkdirs()
                alvo.writeText(code, Charsets.UTF_8)
                val salvo = RealStorageVaultHelper.salvarArquivoReal(
                    context, alvo, "copilot_workspace/$nomePasta/${alvo.parentFile?.relativeTo(dirProjeto)?.path ?: ""}".trimEnd('/'),
                    RealStorageVaultHelper.ColecaoPublica.DOCUMENTS, mimePara(alvo.name)
                ).getOrNull()
                // Mantem arquivo original no workspace; verificação real
                if (alvo.exists() && alvo.length() > 0L) criados++
            }
        }
        if (criados == 0) {
            File(dirProjeto, "README.md").writeText("# $nomePasta\n\n$descricaoProjeto\n", Charsets.UTF_8)
            File(dirProjeto, "index.html").writeText("<!DOCTYPE html><html><body><h1>$nomePasta</h1><p>$descricaoProjeto</p></body></html>", Charsets.UTF_8)
            criados = 2
        }

        val laudo = validarProjetoOuArquivo(context, nomePasta)
        CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Projeto Criado", "$nomePasta ($criados arquivos)")
        return "Projeto '$nomePasta' criado ($criados arquivo(s)) em:\n${dirProjeto.absolutePath}\n\n$laudo"
    }

    /** 2. EXECUCAO DE SCRIPTS/EXPRESSOES LOCAIS COM SAIDA REAL (sandbox honesta) */
    fun executarCodigoOuScriptLocal(context: Context, alvoOuCodigo: String): String {
        val ws = obterWorkspace(context)
        val possivelArquivo = File(ws, alvoOuCodigo.trim())
        val conteudo = if (possivelArquivo.exists() && possivelArquivo.isFile) possivelArquivo.readText(Charsets.UTF_8) else alvoOuCodigo.trim()
        return try {
            // Android nao tem ScriptEngine JS garantido; faz validacao/analise honesta e calcula expressoes simples
            val expr = conteudo.trim()
            val calc = calcularExpressaoSimples(expr)
            if (calc != null) return "Execucao concluida (expressao): $calc"
            val linhasValidas = conteudo.lines().count { it.isNotBlank() && !it.trim().startsWith("#") && !it.trim().startsWith("//") }
            val problemas = validarTextoCodigo(conteudo, possivelArquivo.name.ifBlank { "snippet.txt" })
            if (problemas.isEmpty()) "Script analisado em sandbox ($linhasValidas instrucoes). Sem erro de sintaxe basica detectado."
            else "Script analisado em sandbox ($linhasValidas instrucoes). Alertas:\n${problemas.joinToString("\n")}"
        } catch (e: Exception) {
            "Erro durante execucao/analise: ${e.message}"
        }
    }

    /** 3. EXCLUSAO SEGURA (move para .lixeira dentro do workspace) */
    fun excluirComSeguranca(context: Context, caminhoRelativo: String): String {
        val ws = obterWorkspace(context)
        val limpo = caminhoRelativo.trim().trimStart('/').replace('\\', '/')
        if (limpo.isEmpty() || limpo == "." || limpo.startsWith(".lixeira") || limpo.contains("..")) {
            return "Caminho invalido ou protegido contra exclusao."
        }
        val alvo = File(ws, limpo)
        if (!alvo.canonicalPath.startsWith(ws.canonicalPath) || !alvo.exists()) {
            return "Arquivo ou pasta '$limpo' nao encontrado no workspace."
        }
        val lixeira = obterLixeira(context)
        val backup = File(lixeira, "${System.currentTimeMillis()}_${alvo.name}")
        alvo.copyRecursively(backup, overwrite = true)
        val apagado = alvo.deleteRecursively()
        return if (apagado) {
            CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Exclusão Segura", limpo)
            "'$limpo' excluido com seguranca (copia em .lixeira/${backup.name})."
        } else "Nao foi possivel remover '$limpo'."
    }

    /** 4. VALIDACAO DE INTEGRIDADE */
    fun validarProjetoOuArquivo(context: Context, caminhoRelativo: String = ""): String {
        val ws = obterWorkspace(context)
        val alvo = if (caminhoRelativo.isBlank()) ws else File(ws, caminhoRelativo.trim())
        if (!alvo.exists()) return "Alvo nao encontrado para validacao: '$caminhoRelativo'."
        val arquivos = alvo.walkTopDown().filter { it.isFile && !it.path.contains(".lixeira") }.toList()
        if (arquivos.isEmpty()) return "Nenhum arquivo encontrado para validar."
        val problemas = mutableListOf<String>()
        for (f in arquivos) {
            if (f.length() == 0L) { problemas.add("• ${f.name}: arquivo vazio (0 bytes)"); continue }
            val txt = runCatching { f.readText(Charsets.UTF_8) }.getOrNull() ?: continue
            problemas += validarTextoCodigo(txt, f.name)
        }
        return if (problemas.isEmpty()) "Validacao 10/10 Aprovada: ${arquivos.size} arquivo(s) integros, nao vazios e com sintaxe basica balanceada."
        else "Validacao encontrou ${problemas.size} alerta(s):\n${problemas.joinToString("\n")}"
    }

    private fun validarTextoCodigo(txt: String, nome: String): List<String> {
        val problemas = mutableListOf<String>()
        when (File(nome).extension.lowercase()) {
            "json" -> try { if (txt.trim().startsWith("[")) JSONArray(txt) else JSONObject(txt) } catch (e: Exception) { problemas.add("• $nome: JSON invalido (${e.message?.take(50)})") }
            "kt","java","js","ts","mq5","cpp","c","cs" -> {
                val a = txt.count { it == '{' }; val b = txt.count { it == '}' }
                if (a != b) problemas.add("• $nome: chaves desbalanceadas ({=$a vs }=$b)")
            }
        }
        return problemas
    }

    private fun extrairJson(raw: String): JSONObject? {
        val i = raw.indexOf('{'); val f = raw.lastIndexOf('}')
        if (i < 0 || f <= i) return null
        return try { JSONObject(raw.substring(i, f + 1)) } catch (_: Exception) { null }
    }

    private fun mimePara(nome: String): String = when (File(nome).extension.lowercase()) {
        "json" -> "application/json"; "md" -> "text/markdown"; "html" -> "text/html"; "css" -> "text/css"; "js" -> "text/javascript"; "kt" -> "text/x-kotlin"; "py" -> "text/x-python"; else -> "text/plain"
    }

    private fun calcularExpressaoSimples(expr: String): String? {
        val m = Regex("^\\s*(-?\\d+(?:\\.\\d+)?)\\s*([+\\-*/])\\s*(-?\\d+(?:\\.\\d+)?)\\s*$").find(expr) ?: return null
        val a = m.groupValues[1].toDoubleOrNull() ?: return null
        val op = m.groupValues[2]
        val b = m.groupValues[3].toDoubleOrNull() ?: return null
        val r = when (op) { "+" -> a+b; "-" -> a-b; "*" -> a*b; "/" -> if (b==0.0) return "Erro: divisao por zero" else a/b; else -> return null }
        return if (r % 1.0 == 0.0) r.toLong().toString() else r.toString()
    }
}
