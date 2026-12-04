package com.seuprojeto.copilot.automation.engine

import android.content.Context
import java.text.Normalizer

data class SugestaoProximoPasso(val tituloBotao: String, val comandoExecutar: String)

/** UniversalEasyCommandAssistant: facilidade voz+texto, atalhos, correcao, proximo passo, menu. */
object UniversalEasyCommandAssistant {

    fun normalizarEFacilitarEntrada(entradaBruta: String): String {
        val limpo = entradaBruta.trim(); if (limpo.isEmpty()) return ""
        val norm = Normalizer.normalize(limpo.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "").trim()
        return when (norm) {
            "btc", "bitcoin", "btcusd" -> "analise BTCUSD no grafico com contexto atual"
            "ouro", "gold", "xau", "xauusd" -> "analise XAUUSD no grafico com contexto atual"
            "eth", "ethereum", "ethusd" -> "analise ETHUSD no grafico com contexto atual"
            "clima", "tempo", "chuva" -> "clima agora na minha regiao"
            "hora", "horas", "data", "dia" -> "/time"
            "salvar", "backup", "guardar" -> "/save"
            "restaurar", "recuperar", "carregar" -> "/load"
            "limpar", "faxina", "memoria" -> "/clean"
            "economia", "bateria" -> "/battery"
            "parar", "desligar", "sair", "parar tudo agora" -> "/stop"
            "oi", "ola", "bom dia", "boa tarde", "boa noite" ->
                "cumprimente o usuario em uma frase curta e pergunte o objetivo agora"
            "ajuda", "help", "comandos", "me ajuda", "o que voce faz" -> "/help"
            "sistema", "celular", "cpu", "ram" -> "/sys"
            "modelos", "ia" -> "/models"
            "processos", "tarefas" -> "/ps"
            "janela", "dividir" -> "/window"
            else -> corrigirErrosComunsDigitacao(limpo)
        }
    }

    fun sugerirProximosPassosContextuais(ultimaAcao: String): List<SugestaoProximoPasso> {
        val low = ultimaAcao.lowercase()
        return when {
            low.contains("btc") || low.contains("eth") || low.contains("xau") || low.contains("gold") ||
                low.contains("setup") || low.contains("grafico") || low.contains("mercado") -> listOf(
                SugestaoProximoPasso("Desenhar tendência", "desenhe linha de tendencia no grafico"),
                SugestaoProximoPasso("Resumo técnico", "gere um resumo tecnico do ativo atual"),
                SugestaoProximoPasso("Limpar gráfico", "limpar desenhos do grafico")
            )
            low.contains("foto") || low.contains("video") || low.contains("audio") || low.contains("pdf") -> listOf(
                SugestaoProximoPasso("Gerar áudio", "/audio Resumo pronto"),
                SugestaoProximoPasso("Criar arquivo", "crie um arquivo com o resumo"),
                SugestaoProximoPasso("Salvar", "/save")
            )
            low.contains("codigo") || low.contains("arquivo") || low.contains("workspace") || low.contains("repo") -> listOf(
                SugestaoProximoPasso("Desfazer", "/undo"),
                SugestaoProximoPasso("Exportar", "/zip"),
                SugestaoProximoPasso("Build APK", "/build-apk")
            )
            else -> listOf(
                SugestaoProximoPasso("Analisar mercado", "analise mercado"),
                SugestaoProximoPasso("Clima atual", "clima agora"),
                SugestaoProximoPasso("Salvar progresso", "/save")
            )
        }
    }

    fun gerarCartaoBoasVindasFacil(): String = """
        Comandos fáceis (fala ou texto):
        - Mercado: "analise mercado", "analise XAUUSD", "simule SL/TP"
        - Criação: "crie uma foto de...", "gere um pdf...", "/audio texto"
        - Código: "crie um arquivo...", "/clone usuario/repo", "/build-apk"
        - Sistema: "/sys", "/battery", "/ps", "/window"
        - Controle: "/save", "/load", "/clean", "/stop", "/help"
    """.trimIndent()

    private fun corrigirErrosComunsDigitacao(texto: String): String = texto
        .replace(Regex("\\bbiticoin\\b", RegexOption.IGNORE_CASE), "BTCUSD")
        .replace(Regex("\\bfotu\\b", RegexOption.IGNORE_CASE), "foto")
        .replace(Regex("\\bvidio\\b", RegexOption.IGNORE_CASE), "video")
        .replace(Regex("\\baudeo\\b", RegexOption.IGNORE_CASE), "audio")
        .replace(Regex("\\banalize\\b", RegexOption.IGNORE_CASE), "analise")
        .replace(Regex("\\bsalv\\b", RegexOption.IGNORE_CASE), "salvar")
}
