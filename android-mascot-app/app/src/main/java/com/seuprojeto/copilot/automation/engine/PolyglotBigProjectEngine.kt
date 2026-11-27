package com.seuprojeto.copilot.automation.engine

import android.content.Context
import java.io.File

data class PerfilLinguagem(
    val nome: String,
    val extensoes: List<String>,
    val guiaEstiloCurto: String,
    val exigeChavesBalanceadas: Boolean = true
)

object PolyglotBigProjectEngine {

    val LINGUAGENS_SUPORTADAS = listOf(
        PerfilLinguagem("Kotlin / Android", listOf("kt", "kts"), "Kotlin idiomático, null-safety, coroutines Dispatchers.IO.", true),
        PerfilLinguagem("Python", listOf("py"), "Python 3.11+ type hints, exceções explícitas, PEP8.", false),
        PerfilLinguagem("MQL5 / MetaTrader", listOf("mq5", "mqh"), "MQL5 #property strict, CTrade, gestão de risco.", true),
        PerfilLinguagem("TypeScript / React / Node", listOf("ts", "tsx", "js", "jsx"), "TS moderno tipado, async/await, ESNext.", true),
        PerfilLinguagem("C / C++", listOf("c", "cpp", "h", "hpp"), "C++20 seguro, RAII, smart pointers.", true),
        PerfilLinguagem("Rust", listOf("rs"), "Rust seguro, ownership/borrowing, Result/Option.", true),
        PerfilLinguagem("Go (Golang)", listOf("go"), "Go idiomático, err != nil, concorrência segura.", true),
        PerfilLinguagem("Java", listOf("java"), "Java 17+ limpo, Streams, try-with-resources.", true),
        PerfilLinguagem("C# / .NET", listOf("cs"), "C# moderno async/await, LINQ, tipagem forte.", true),
        PerfilLinguagem("SQL", listOf("sql"), "SQL parametrizado seguro, índices otimizados.", false),
        PerfilLinguagem("Web (HTML/CSS)", listOf("html", "css", "scss"), "HTML5 semântico responsivo, CSS flex/grid.", false),
        PerfilLinguagem("Shell / PowerShell", listOf("sh", "ps1", "bat"), "Scripts idempotentes, verificação de erro.", false),
        PerfilLinguagem("Config / Dados", listOf("json", "yaml", "yml", "toml", "xml"), "Estrutura válida, indentação exata.", false)
    )

    private val IGNORAR_PASTAS = setOf(".git", ".gradle", "build", "node_modules", "__pycache__", ".venv", ".idea")

    fun detectarPerfilPorArquivo(caminhoArquivo: String): PerfilLinguagem {
        val ext = caminhoArquivo.substringAfterLast('.', "").lowercase()
        return LINGUAGENS_SUPORTADAS.firstOrNull { ext in it.extensoes }
            ?: PerfilLinguagem("Texto / Código Geral", listOf(ext), "Código limpo, legível e bem estruturado.", false)
    }

    fun gerarMapaEstruturalProjetoGrande(context: Context, maxLinhasMapa: Int = 120): String {
        val root = File(context.filesDir, "copilot_workspace")
        if (!root.exists()) return "Workspace vazio."
        val regexAssinatura = Regex(
            "^\\s*(public|private|internal|protected|export|async|suspend|open|abstract|data|enum|sealed)?\\s*" +
                "(class|object|interface|struct|enum|fun|def|void|int|double|bool|string|function|const|fn|func)\\s+([A-Za-z0-9_]+)"
        )
        val linhasMapa = mutableListOf<String>()
        root.walkTopDown()
            .onEnter { dir -> dir.name !in IGNORAR_PASTAS }
            .filter { it.isFile && !it.name.endsWith(".bak") }
            .forEach { file ->
                if (linhasMapa.size >= maxLinhasMapa) return@forEach
                val rel = file.relativeTo(root).path
                val simbolos = mutableListOf<String>()
                try {
                    file.readLines(Charsets.UTF_8).forEach { linha ->
                        val match = regexAssinatura.find(linha)
                        if (match != null && simbolos.size < 12) simbolos.add("${match.groupValues[2]} ${match.groupValues[3]}")
                    }
                } catch (_: Exception) {}
                val resumoSimbolos = if (simbolos.isEmpty()) "arquivo de dados/script" else simbolos.joinToString(", ")
                linhasMapa.add("• $rel → [$resumoSimbolos]")
            }
        return if (linhasMapa.isEmpty()) "Nenhum arquivo indexado." else linhasMapa.joinToString("\n")
    }

    fun lerFatiaArquivoGrande(context: Context, caminhoRelativo: String, linhaInicio: Int, linhaFim: Int): String {
        val f = File(File(context.filesDir, "copilot_workspace"), caminhoRelativo.trim())
        if (!f.exists()) return "Arquivo não encontrado: $caminhoRelativo"
        val todas = f.readLines(Charsets.UTF_8)
        val ini = (linhaInicio - 1).coerceIn(0, todas.size)
        val fim = linhaFim.coerceIn(ini, todas.size)
        return todas.subList(ini, fim)
            .mapIndexed { idx, l -> "${(ini + idx + 1).toString().padStart(4, ' ')} | $l" }
            .joinToString("\n")
    }

    fun aplicarPatchCirurgico(context: Context, caminhoRelativo: String, blocoAntigo: String, blocoNovo: String): Result<String> {
        val f = File(File(context.filesDir, "copilot_workspace"), caminhoRelativo.trim())
        if (!f.exists()) return Result.failure(Exception("Arquivo não encontrado: $caminhoRelativo"))
        val conteudoAtual = f.readText(Charsets.UTF_8)
        if (!conteudoAtual.contains(blocoAntigo)) return Result.failure(Exception("Trecho original não localizado para patch em $caminhoRelativo."))
        val atualizado = conteudoAtual.replaceFirst(blocoAntigo, blocoNovo)
        val erroSintaxe = validarSintaxeBasica(caminhoRelativo, atualizado)
        if (erroSintaxe != null) return Result.failure(Exception("Patch bloqueado: $erroSintaxe"))
        File(f.parentFile, "${f.name}.bak").writeText(conteudoAtual, Charsets.UTF_8)
        f.writeText(atualizado, Charsets.UTF_8)
        return Result.success("Patch aplicado com sucesso em $caminhoRelativo")
    }

    fun validarSintaxeBasica(caminhoArquivo: String, codigo: String): String? {
        val perfil = detectarPerfilPorArquivo(caminhoArquivo)
        if (!perfil.exigeChavesBalanceadas) return null
        var chaves = 0
        var parenteses = 0
        for (ch in codigo) {
            when (ch) {
                '{' -> chaves++
                '}' -> chaves--
                '(' -> parenteses++
                ')' -> parenteses--
            }
            if (chaves < 0) return "Chave '}' fechada sem abertura correspondente."
            if (parenteses < 0) return "Parêntese ')' fechado sem abertura correspondente."
        }
        if (chaves != 0) return "Faltam $chaves chave(s) '}' de fechamento."
        if (parenteses != 0) return "Faltam $parenteses parêntese(s) ')' de fechamento."
        return null
    }
}
