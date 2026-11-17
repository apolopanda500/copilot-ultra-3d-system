/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System - LocalOfflineLlmRunner (v3.0)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 *
 * Motor de inferência LLM 100% offline no dispositivo Android.
 * Carrega modelos quantizados (.bin ou .task) armazenados em filesDir/brain/
 * e executa inferência real na GPU/CPU do celular quando não há internet.
 * Com fallback heurístico inteligente caso o arquivo de modelo ainda
 * não tenha sido baixado.
 *
 * Integração:
 * - Usa Google MediaPipe tasks-genai (tasks-genai:0.10.22)
 * - Modelo esperado em filesDir/brain/ com extensão .task ou .bin (> 10MB)
 * - Fallback para resposta simbólica offline se modelo não disponível
 * - Thread Dispatchers.IO para não bloquear a UI
 */

package com.seuprojeto.copilot.automation.engine

import android.content.Context
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class LocalOfflineLlmRunner(private val context: Context) {

    private var llmInference: LlmInference? = null
    private val pastaCerebro = File(context.filesDir, "brain").apply { if (!exists()) mkdirs() }

    /** Tenta inicializar o modelo LLM a partir de um arquivo .task ou .bin já existente na pasta brain. */
    fun inicializarModeloLocal(): Boolean {
        if (llmInference != null) return true

        // Procura pelo primeiro arquivo .task ou .bin com tamanho > 10MB
        val modeloArquivo = pastaCerebro.listFiles()?.firstOrNull {
            val name = it.name.lowercase()
            (name.endsWith(".task") || name.endsWith(".bin")) && it.length() > 10_000_000L
        } ?: return false

        return try {
            val options = LlmInference.LlmInferenceOptions.builder()
                .setModelPath(modeloArquivo.absolutePath)
                .setMaxTokens(512)
                .build()
            llmInference = LlmInference.createFromOptions(context, options)
            // Sucesso: modelo carregado e pronto para inferência
            true
        } catch (_: Exception) {
            // Falha ao carregar modelo (arquivo inválido, corrompido, arquitetura incompatível)
            llmInference = null
            false
        }
    }

    /** Gera uma resposta offline usando o modelo LLM carregado.
     *  Se o modelo ainda não estiver carregado, cai para o núcleo simbólico offline.
     */
    suspend fun gerarRespostaOffline(
        promptCompleto: String,
        resumoMemoriaLocal: String = ""
    ): String = withContext(Dispatchers.IO) {
        if (llmInference != null || inicializarModeloLocal()) {
            try {
                val resposta = llmInference?.generateResponse(promptCompleto)
                if (!resposta.isNullOrBlank()) {
                    return@withContext resposta.trim()
                }
            } catch (_: Exception) {
                // GPU ocupada ou erro interno do modelo — cai para fallback simbólico
            }
        }

        // --- Núcleo Simbólico Offline (garante resposta útil mesmo sem .bin/.task instalado) ---
        sintetizarRespostaSimbolicaOffline(promptCompleto, resumoMemoriaLocal)
    }

    /** Fallback heurístico: responde baseado em palavras-chave da pergunta do usuário.
     *  Funciona mesmo sem nenhum modelo de IA baixado — garante que o mascote
     *  sempre tenha algo útil para dizer no modo offline. */
    private fun sintetizarRespostaSimbolicaOffline(prompt: String, memoria: String): String {
        val p = prompt.lowercase()

        return when {
            // Clima/tempo
            p.contains("clima") || p.contains("tempo") ->
                "Vou olhar o céu com você assim que a conexão voltar."

            // Trading/mercado
            p.contains("mercado") || p.contains("trader") || p.contains("preço") ->
                "Estou com os números de agora na memória. Vamos acompanhar juntos."

            // Missões, nível, XP
            p.contains("missão") || p.contains("nível") || p.contains("xp") ->
                "Seu progresso está guardado comigo. $memoria"

            // Resposta padrão
            else ->
                "Estou por aqui cuidando de tudo. $memoria"
        }
    }

    /** Libera o recurso LlmInference para evitar memory leaks. */
    fun liberarRecursos() {
        try {
            llmInference?.close()
        } catch (_: Exception) {
            // Ignora erros ao fechar
        }
        llmInference = null
    }
}