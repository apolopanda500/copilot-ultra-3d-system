package com.seuprojeto.copilot.automation.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.os.Environment
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import com.seuprojeto.copilot.domain.rpg.MasterProgressionSystem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object MultimodalStudioCreatorEngine {

    suspend fun gerarFotoReal(
        context: Context,
        descricaoUsuario: String,
        largura: Int = 1024,
        altura: Int = 1024
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val promptVisual = try {
                FreeModels2026Router.gerarCodigoOuResposta(
                    context = context,
                    systemPrompt = "Translate and refine into a vivid English visual prompt (max 22 words, no quotes).",
                    userPrompt = descricaoUsuario
                ).trim().ifEmpty { descricaoUsuario }
            } catch (_: Exception) { descricaoUsuario }

            val encoded = URLEncoder.encode(promptVisual, "UTF-8")
            val seed = System.currentTimeMillis() % 99999
            val url = URL("https://image.pollinations.ai/prompt/$encoded?width=$largura&height=$altura&nologo=true&seed=$seed&model=flux")

            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000
                readTimeout = 35_000
                setRequestProperty("User-Agent", "CopilotUltra3D-Studio/12.0")
            }
            if (conn.responseCode !in 200..299) {
                return@withContext Result.failure(Exception("HTTP ${conn.responseCode} ao gerar imagem."))
            }

            val bytes = conn.inputStream.use { it.readBytes() }
            val nomeFoto = "Copilot_Foto_${System.currentTimeMillis() / 1000}.jpg"
            val salvo = RealStorageVaultHelper.salvarBytes(
                context, bytes, nomeFoto, "CopilotStudio",
                RealStorageVaultHelper.ColecaoPublica.PICTURES, "image/jpeg"
            ).getOrElse { return@withContext Result.failure(Exception("Foto nao foi salva no celular: ${it.message}")) }
            val arquivoGarantido = salvo.arquivo
            UniversalFilePersistenceManager.registrarCriacao(context, arquivoGarantido, UniversalFilePersistenceManager.TipoArquivo.IMAGEM)

            try { MasterProgressionSystem.processarEventoReal(context, MasterProgressionSystem.EventoReal.MISSAO_CONCLUIDA) } catch (_: Exception) {}
            CentralEventHub.registrar(CategoriaEvento.IA_VOZ, "Foto Criada", salvo.caminhoAbsoluto)
            Result.success(arquivoGarantido)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun gerarDocumentoProfissional(
        context: Context,
        tituloDocumento: String,
        instrucaoConteudo: String,
        formato: String = "PDF"
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val promptDoc = if (formato.equals("CSV", ignoreCase = true)) {
                "Gere apenas dados tabulares separados por ponto-e-vírgula (;) sem markdown para: $instrucaoConteudo"
            } else {
                "Escreva um documento completo, claro e bem estruturado em português sobre: $instrucaoConteudo"
            }

            val textoGerado = try {
                FreeModels2026Router.gerarCodigoOuResposta(
                    context = context,
                    systemPrompt = "Você é um assistente executivo. Entregue conteúdo pronto e organizado.",
                    userPrompt = promptDoc
                ).ifEmpty { "Documento: $tituloDocumento\n\n$instrucaoConteudo" }
            } catch (_: Exception) { "Documento: $tituloDocumento\n\n$instrucaoConteudo" }

                        val nomeLimpo = tituloDocumento.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(26).ifEmpty { "Doc" }
            val ts = System.currentTimeMillis() / 1000
            val (nomeFinal, bytesFinal, mime) = when (formato.uppercase()) {
                "CSV" -> Triple("${nomeLimpo}_$ts.csv", textoGerado.toByteArray(Charsets.UTF_8), "text/csv")
                "MD" -> Triple("${nomeLimpo}_$ts.md", "# $tituloDocumento\n\n$textoGerado".toByteArray(Charsets.UTF_8), "text/markdown")
                else -> {
                    val tmp = File(context.cacheDir, "${nomeLimpo}_$ts.pdf")
                    gravarPdfNativo(tmp, tituloDocumento, textoGerado)
                    val b = tmp.readBytes(); runCatching { tmp.delete() }
                    Triple("${nomeLimpo}_$ts.pdf", b, "application/pdf")
                }
            }
            val salvo = RealStorageVaultHelper.salvarBytes(
                context, bytesFinal, nomeFinal, "CopilotDocs",
                RealStorageVaultHelper.ColecaoPublica.DOWNLOADS, mime
            ).getOrElse { return@withContext Result.failure(Exception("Documento nao foi salvo no celular: ${it.message}")) }
            val arquivoFinal = salvo.arquivo
            UniversalFilePersistenceManager.registrarCriacao(context, arquivoFinal, UniversalFilePersistenceManager.TipoArquivo.DOCUMENTO)

            try { MasterProgressionSystem.processarEventoReal(context, MasterProgressionSystem.EventoReal.MISSAO_CONCLUIDA) } catch (_: Exception) {}
            CentralEventHub.registrar(CategoriaEvento.IA_VOZ, "Documento ${formato.uppercase()}", salvo.caminhoAbsoluto)
            Result.success(arquivoFinal)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun gerarVideoMp4Real(
        context: Context,
        temaVideo: String,
        duracaoSegundos: Int = 4
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val roteiroRaw = try {
                FreeModels2026Router.gerarCodigoOuResposta(
                    context = context,
                    systemPrompt = "Crie 3 legendas curtas (máx 6 palavras cada, separadas por |) sobre o tema.",
                    userPrompt = temaVideo
                )
            } catch (_: Exception) { "" }
            val cenas = roteiroRaw.split("|").map { it.trim() }.filter { it.isNotEmpty() }
                .ifEmpty { listOf(temaVideo.take(30), "Copilot Ultra 3D Studio", "Gerado em Tempo Real") }

            val fotoFundo = gerarFotoReal(context, temaVideo, 720, 1280).getOrNull()
            val bmp = fotoFundo?.let { runCatching { BitmapFactory.decodeFile(it.absolutePath) }.getOrNull() }

            val tmpVideo = File(context.cacheDir, "Copilot_Video_${System.currentTimeMillis() / 1000}.mp4")
            codificarMp4ComSurface(tmpVideo, bmp, cenas, duracaoSegundos.coerceIn(3, 8))
            bmp?.recycle()
            val salvo = UniversalFilePersistenceManager.salvarLocalmente(
                context, tmpVideo.readBytes(), tmpVideo.name, UniversalFilePersistenceManager.TipoArquivo.VIDEO
            )
            runCatching { tmpVideo.delete() }
            val arquivoGarantido = salvo ?: return@withContext Result.failure(Exception("Video nao foi salvo no celular."))
            UniversalFilePersistenceManager.registrarCriacao(context, arquivoGarantido, UniversalFilePersistenceManager.TipoArquivo.VIDEO)

            CentralEventHub.registrar(CategoriaEvento.IA_VOZ, "Vídeo MP4 Criado", arquivoGarantido.absolutePath)
            Result.success(arquivoGarantido)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun gravarPdfNativo(destino: File, titulo: String, texto: String) {
        val pdf = PdfDocument()
        val paintHeader = Paint().apply { color = Color.parseColor("#0A1428") }
        val paintTitulo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 17f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val paintTexto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 11.5f
        }
        val linhas = quebrarLinhas(texto, 76)
        val porPagina = 42
        var idx = 0
        var numPag = 1
        while (idx < linhas.size || numPag == 1) {
            val page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, numPag).create())
            val c = page.canvas
            if (numPag == 1) {
                c.drawRect(0f, 0f, 595f, 68f, paintHeader)
                c.drawText(titulo.take(46), 36f, 42f, paintTitulo)
            }
            var y = if (numPag == 1) 104f else 52f
            val fim = (idx + porPagina).coerceAtMost(linhas.size)
            for (i in idx until fim) {
                c.drawText(linhas[i], 36f, y, paintTexto)
                y += 16f
            }
            pdf.finishPage(page)
            idx = fim
            numPag++
        }
        FileOutputStream(destino).use { pdf.writeTo(it) }
        pdf.close()
    }

    private fun codificarMp4ComSurface(saida: File, fundo: Bitmap?, cenas: List<String>, segundos: Int) {
        val w = 720
        val h = 1280
        val fps = 24
        val totalFrames = segundos * fps
        val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, w, h).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, 2_000_000)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }
        val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        val surface = encoder.createInputSurface()
        encoder.start()
        val muxer = MediaMuxer(saida.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var trackIdx = -1
        var started = false
        val info = MediaCodec.BufferInfo()
        val paintFaixa = Paint().apply { color = Color.argb(140, 6, 12, 26) }
        val paintLegenda = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 40f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        try {
            for (f in 0 until totalFrames) {
                val canvas: Canvas = surface.lockCanvas(null)
                try {
                    if (fundo != null) {
                        val zoom = 1f + (f.toFloat() / totalFrames) * 0.06f
                        val dw = w * zoom
                        val dh = h * zoom
                        canvas.drawBitmap(fundo, null, RectF((w - dw) / 2f, (h - dh) / 2f, (w + dw) / 2f, (h + dh) / 2f), null)
                    } else {
                        canvas.drawColor(Color.parseColor("#080E1E"))
                    }
                    canvas.drawRect(0f, h * 0.68f, w.toFloat(), h.toFloat(), paintFaixa)
                    val cenaAtual = cenas[((f * cenas.size) / totalFrames).coerceIn(0, cenas.lastIndex)]
                    canvas.drawText(cenaAtual.take(32), w / 2f, h * 0.79f, paintLegenda)
                } finally {
                    surface.unlockCanvasAndPost(canvas)
                }
                while (true) {
                    val outIdx = encoder.dequeueOutputBuffer(info, 2000)
                    if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        trackIdx = muxer.addTrack(encoder.outputFormat)
                        muxer.start()
                        started = true
                    } else if (outIdx >= 0) {
                        val buf = encoder.getOutputBuffer(outIdx)
                        if (buf != null && info.size > 0 && started) {
                            buf.position(info.offset)
                            buf.limit(info.offset + info.size)
                            info.presentationTimeUs = (f * 1_000_000L) / fps
                            muxer.writeSampleData(trackIdx, buf, info)
                        }
                        encoder.releaseOutputBuffer(outIdx, false)
                    } else break
                }
            }
            encoder.signalEndOfInputStream()
            // drain remaining
            var drain = true
            while (drain) {
                val outIdx = encoder.dequeueOutputBuffer(info, 5000)
                if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    if (!started) { trackIdx = muxer.addTrack(encoder.outputFormat); muxer.start(); started = true }
                } else if (outIdx >= 0) {
                    val buf = encoder.getOutputBuffer(outIdx)
                    if (buf != null && info.size > 0 && started) {
                        buf.position(info.offset)
                        buf.limit(info.offset + info.size)
                        muxer.writeSampleData(trackIdx, buf, info)
                    }
                    val eos = (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0
                    encoder.releaseOutputBuffer(outIdx, false)
                    if (eos) drain = false
                } else drain = false
            }
        } finally {
            try { encoder.stop() } catch (_: Exception) {}
            try { encoder.release() } catch (_: Exception) {}
            try { if (started) muxer.stop() } catch (_: Exception) {}
            try { muxer.release() } catch (_: Exception) {}
        }
    }

    private fun quebrarLinhas(texto: String, maxChars: Int): List<String> {
        val out = mutableListOf<String>()
        texto.lines().forEach { p ->
            if (p.length <= maxChars) out.add(p)
            else {
                var sb = StringBuilder()
                p.split(" ").forEach { palavra ->
                    if (sb.length + palavra.length + 1 > maxChars) {
                        out.add(sb.toString())
                        sb = StringBuilder(palavra)
                    } else {
                        if (sb.isNotEmpty()) sb.append(" ")
                        sb.append(palavra)
                    }
                }
                if (sb.isNotEmpty()) out.add(sb.toString())
            }
        }
        return out
    }
}
