package com.seuprojeto.copilot.automation.engine

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object CopilotCanvasAndDeployEngine {

    suspend fun criarEAbrirCanvas(
        context: Context,
        tituloCanvas: String,
        pedidoUsuario: String
    ): String = withContext(Dispatchers.IO) {
        val nomeLimpo = tituloCanvas.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_").take(30).ifBlank { "canvas_${System.currentTimeMillis() / 1000}" }
        val systemPrompt = "Você é o modo Canvas do Copilot. Crie um artefato completo e pronto para uso. Se for visual, gere HTML5 autocontido em um único arquivo. Se for documento, gere Markdown estruturado. Responda apenas com o conteúdo final."
        val conteudo = FreeModels2026Router.gerarCodigoOuResposta(context, systemPrompt, "Crie o Canvas '$tituloCanvas': $pedidoUsuario")
        val isHtml = conteudo.contains("<html", true) || conteudo.contains("<!DOCTYPE", true)
        val ext = if (isHtml) "html" else "md"
        val pasta = File(context.filesDir, "copilot_workspace/canvas").apply { mkdirs() }
        val arquivo = File(pasta, "$nomeLimpo.$ext")
        arquivo.writeText(conteudo, Charsets.UTF_8)
        val ok = UniversalFilePersistenceManager.verificarArquivo(arquivo)
        if (!ok) return@withContext "Falha ao gravar Canvas no armazenamento local."
        "Canvas criado e salvo em: ${arquivo.absolutePath}\nUse /share ${arquivo.name} para compartilhar."
    }

    suspend fun gerarImagemRealVerificada(context: Context, promptImagem: String): String = withContext(Dispatchers.IO) {
        val promptLimpo = promptImagem.trim()
        if (promptLimpo.isEmpty()) return@withContext "Descreva a imagem que deseja criar."
        try {
            val lowP = promptLimpo.lowercase()
            val promptEnriquecido = when {
                lowP.contains("avatar") || lowP.contains("copilot") || lowP.contains("robo") || lowP.contains("robô") || lowP.contains("mascote") ->
                    "futuristic sleek 3D cyber robot mascot assistant, dark obsidian armor with glowing cyan neon visor and energy core, high detail 3D octane render, clean dark studio background, no human face, no watermark, " + promptLimpo
                else -> "$promptLimpo, ultra detailed, clean composition, high resolution, no watermark"
            }
            val encoded = URLEncoder.encode(promptEnriquecido, "UTF-8")
            val seed = System.currentTimeMillis() % 99999
            val url = URL("https://image.pollinations.ai/prompt/$encoded?width=1024&height=1024&nologo=true&model=flux&enhance=true&seed=$seed")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000
                readTimeout = 45_000
            }
            if (conn.responseCode !in 200..299) return@withContext "Servidor de imagem indisponível (HTTP ${conn.responseCode})."
            val bytes = conn.inputStream.use { it.readBytes() }
            val nome = "Copilot_Img_${System.currentTimeMillis() / 1000}.jpg"
            val res = RealStorageVaultHelper.salvarBytes(
                context = context,
                bytes = bytes,
                nomeArquivo = nome,
                subpasta = "CopilotStudio",
                colecao = RealStorageVaultHelper.ColecaoPublica.PICTURES,
                mimeType = "image/jpeg",
                pedirNuvem = false
            ).getOrElse { return@withContext "Falha ao salvar imagem: ${it.message}" }
            if (!UniversalFilePersistenceManager.verificarArquivo(res.arquivo)) {
                return@withContext "Imagem não passou na verificação física de gravação."
            }
            "Imagem HD criada e salva em: ${res.caminhoAbsoluto}"
        } catch (e: Exception) {
            "Erro ao gerar imagem: ${e.message}"
        }
    }

    fun compartilharArquivoCriado(context: Context, caminhoOuNome: String): String {
        val arquivo = OmniFileUniverseEngine.localizarArquivoGlobal(context, caminhoOuNome)
            ?: return "Arquivo '$caminhoOuNome' não encontrado para envio."
        return try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", arquivo)
            val mime = android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(arquivo.extension.lowercase()) ?: "*/*"
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = mime
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, "Enviar ${arquivo.name}").apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            context.startActivity(chooser)
            "Compartilhamento aberto para: ${arquivo.absolutePath}"
        } catch (e: Exception) {
            "Falha ao compartilhar arquivo: ${e.message}"
        }
    }

    fun buscarUltimoArquivoGerado(context: Context): File? {
        val pastas = listOfNotNull(
            File(context.filesDir, "copilot_workspace/canvas"),
            File(context.filesDir, "copilot_workspace"),
            context.getExternalFilesDir(null)
        )
        return pastas.filter { it.exists() }
            .flatMap { it.walkTopDown().filter { f -> f.isFile && !f.name.endsWith(".json") }.toList() }
            .maxByOrNull { it.lastModified() }
    }

    fun exibirModalCanvas(context: android.content.Context, arquivo: java.io.File, conteudo: String) {
        android.app.AlertDialog.Builder(context).setTitle(arquivo.name).setMessage(conteudo.take(4000)).setPositiveButton("OK", null).show()
    }
}
