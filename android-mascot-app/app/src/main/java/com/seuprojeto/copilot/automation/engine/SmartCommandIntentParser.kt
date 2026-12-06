package com.seuprojeto.copilot.automation.engine

object SmartCommandIntentParser {

    /**
     * Normaliza comandos naturais e apelidos em português para ações reais imediatas,
     * mesmo sem barra '/' ou com variações de escrita.
     */
    fun normalizarComandoNatural(entradaRaw: String): String {
        val txt = entradaRaw.trim()
        val low = txt.lowercase()

        return when {
            // 1. Ajuda & Guia completo
            low in setOf("/ajuda", "ajuda", "comandos", "menu", "o que voce faz", "o que você faz") -> "/help"

            // 2. Repositórios & GitHub
            low == "/repositorio" || low == "/repo" || low.contains("meu repositorio") || low.contains("meus repositorios") ->
                "/sys repo_status"
            low.startsWith("/repositorio ") || low.startsWith("/repo ") ->
                "/clone " + txt.substringAfter(" ").trim()

            // 3. Geração de Fotos / Imagens HD
            low.startsWith("criar foto") || low.startsWith("crie uma foto") ||
            low.startsWith("gerar foto") || low.startsWith("gerar imagem") ||
            low.startsWith("criar imagem") || low.startsWith("desenhe ") ->
                "/img " + txt.substringAfter(" ").removePrefix("uma ").removePrefix("foto ").removePrefix("imagem ").removePrefix("de ").trim()

            // 4. Artefatos reais (Canvas Studio) — tipo explícito quando o texto indica
            low.startsWith("criar script") || low.startsWith("crie um script") || low.startsWith("gerar script") ||
            low.startsWith("criar um script") ->
                "/canvas script " + txt

            low.startsWith("criar jogo") || low.startsWith("crie um jogo") || low.startsWith("criar game") ->
                "/canvas jogo " + txt
            low.startsWith("criar dashboard") || low.startsWith("criar painel") || low.startsWith("crie um dashboard") ||
            low.startsWith("criar um dashboard") ->
                "/canvas dashboard " + txt
            low.startsWith("criar site") || low.startsWith("crie um site") || low.startsWith("criar landing") ->
                "/canvas site " + txt
            low.startsWith("criar documento") || low.startsWith("criar planilha") ||
            low.startsWith("criar api") || low.startsWith("criar bot") ->
                "/canvas " + txt
            low.startsWith("criar app web") || low.startsWith("criar aplicativo") ->
                "/canvas app " + txt
            low.startsWith("canvas ") ->
                "/canvas " + txt.substringAfter(" ").trim()

            low.startsWith("criar app") ->
                "/criarapp " + txt.substring("criar app".length).trim()
            low.startsWith("criar projeto") ->
                "/newproject projeto_${System.currentTimeMillis() / 1000} $txt"

            // 5. Pesquisas Estilo Google
            low.startsWith("pesquise ") || low.startsWith("pesquisar ") || low.startsWith("busque ") ||
            low.startsWith("o que e ") || low.startsWith("o que é ") || low.startsWith("quem e ") || low.startsWith("quem é ") ->
                "/search $txt"

            // 6. Cálculos & Conversões
            low.startsWith("calcule ") || low.startsWith("quanto e ") || low.startsWith("quanto é ") ->
                "/calc " + txt.substringAfter(" ").removePrefix("e ").removePrefix("é ").trim()

            // 7. Hardware, Rede & Limpeza
            low.contains("status do celular") || low.contains("temperatura") || low.contains("uso de ram") -> "/hw"
            low.contains("limpar memoria") || low.contains("limpar memória") || low.contains("otimizar tudo") -> "/turbo"
            low.contains("testar internet") || low.contains("velocidade rede") -> "/net"

            else -> txt
        }
    }
}
