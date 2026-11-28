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
            "btc", "bitcoin", "btcusd" -> "Vamos operar BTCUSD com alvos curtos"
            "ouro", "gold", "xau", "xauusd" -> "Vamos operar GOLD com alvos curtos"
            "eth", "ethereum" -> "Vamos operar ETHUSD com alvos curtos"
            "clima", "tempo", "chuva" -> "Olhe o tempo e clima da regiao agora"
            "hora", "horas", "data", "dia" -> "/time"
            "salvar", "backup", "guardar" -> "/save"
            "restaurar", "recuperar", "carregar" -> "/load"
            "limpar", "faxina", "memoria" -> "/clean"
            "economia", "bateria" -> "/battery"
            "parar", "desligar", "sair", "parar tudo agora" -> "/stop"
            "ajuda", "help", "comandos", "oi", "ola", "me ajuda", "o que voce faz" -> "/help"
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
            low.contains("btc") || low.contains("gold") || low.contains("setup") || low.contains("grafico") -> listOf(
                SugestaoProximoPasso("Tracar Tendencia", "Desenhe linha de tendencia no grafico"),
                SugestaoProximoPasso("Gerar PDF Analise", "Gerar PDF com resumo tecnico do ativo atual"),
                SugestaoProximoPasso("Limpar Grafico", "Limpar desenhos do grafico")
            )
            low.contains("foto") || low.contains("video") || low.contains("audio") || low.contains("pdf") -> listOf(
                SugestaoProximoPasso("Nova Foto", "Crie uma foto futurista em alta definicao"),
                SugestaoProximoPasso("Gerar Audio", "/audio Resumo concluido com sucesso pelo Copilot"),
                SugestaoProximoPasso("Salvar", "/save")
            )
            low.contains("codigo") || low.contains("arquivo") || low.contains("workspace") || low.contains("repo") -> listOf(
                SugestaoProximoPasso("Desfazer Edicao", "/undo"),
                SugestaoProximoPasso("Exportar", "/zip"),
                SugestaoProximoPasso("Build APK Nuvem", "/build-apk")
            )
            else -> listOf(
                SugestaoProximoPasso("Analisar BTC", "Vamos operar BTCUSD com alvos curtos"),
                SugestaoProximoPasso("Clima RJ", "Olhe o tempo e clima da regiao agora"),
                SugestaoProximoPasso("Salvar Progresso", "/save")
            )
        }
    }

    fun gerarCartaoBoasVindasFacil(): String = """
        COMANDOS FACEIS (Fale ou Escreva do Seu Jeito):
        - Mercado: "btc", "ouro", "analisar grafico", "simular compra"
        - Criacao: "crie uma foto de...", "crie um video de...", "gerar pdf...", "/audio texto"
        - Codigo & PC: "crie um site...", "/clone usuario/repo", "/build-apk", "/ps", "/window"
        - Celular: "abrir whatsapp", "alarme 6:30", "clima", "que horas sao"
        - Controle: "salvar", "restaurar", "economia", "limpar", "parar"
        - Sessoes: "/session save nome", "/session load nome", "/sessions", "/kill all", "/stop"
    """.trimIndent()

    private fun corrigirErrosComunsDigitacao(texto: String): String = texto
        .replace(Regex("\\bbiticoin\\b", RegexOption.IGNORE_CASE), "BTCUSD")
        .replace(Regex("\\bfotu\\b", RegexOption.IGNORE_CASE), "foto")
        .replace(Regex("\\bvidio\\b", RegexOption.IGNORE_CASE), "video")
        .replace(Regex("\\baudeo\\b", RegexOption.IGNORE_CASE), "audio")
        .replace(Regex("\\banalize\\b", RegexOption.IGNORE_CASE), "analise")
        .replace(Regex("\\bsalv\\b", RegexOption.IGNORE_CASE), "salvar")
}
