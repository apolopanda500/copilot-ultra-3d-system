package com.seuprojeto.copilot.automation.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.os.Bundle
import android.os.Environment
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.cos
import kotlin.math.sin

/**
 * Estúdio Multimídia Real do aparelho:
 *  - /foto  -> PNG 1080x1080 desenhado no Canvas e gravado no disco.
 *  - /audio -> WAV falado real via TextToSpeech.synthesizeToFile.
 *  - /video -> MP4 H.264 real via MediaCodec (surface) + MediaMuxer, 30 FPS.
 * Tudo é salvo em files/copilot_workspace/midia e copiado para Downloads quando possível.
 */
object MultimediaStudioGeneratorEngine {

    private fun obterPastaMidia(context: Context): File =
        File(context.filesDir, "copilot_workspace/midia").apply { mkdirs() }

    private fun copiarParaDownloadsPublico(arquivo: File): String {
        return try {
            val dl = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            dl.mkdirs()
            val dest = File(dl, arquivo.name)
            arquivo.copyTo(dest, overwrite = true)
            dest.absolutePath
        } catch (_: Exception) {
            arquivo.absolutePath
        }
    }

    // ------------------------------------------------------------------ FOTO

    suspend fun gerarFotoRealPng(
        context: Context,
        prompt: String,
        onProgresso: (Int, String) -> Unit
    ): String = withContext(Dispatchers.IO) {
        val t0 = System.currentTimeMillis()
        onProgresso(20, "Alocando canvas 1080x1080...")

        val w = 1080
        val h = 1080
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val low = prompt.lowercase()
        val (c1, c2, cAccent) = when {
            low.contains("cyber") || low.contains("neon") -> Triple(Color.parseColor("#050816"), Color.parseColor("#1E1B4B"), Color.parseColor("#00E5FF"))
            low.contains("ouro") || low.contains("bitcoin") || low.contains("trader") -> Triple(Color.parseColor("#090D16"), Color.parseColor("#1F2937"), Color.parseColor("#FACC15"))
            low.contains("matrix") || low.contains("verde") || low.contains("robot") -> Triple(Color.parseColor("#040A05"), Color.parseColor("#064E3B"), Color.parseColor("#00E676"))
            else -> Triple(Color.parseColor("#070B14"), Color.parseColor("#0F172A"), Color.parseColor("#38BDF8"))
        }

        val pFill = Paint(Paint.ANTI_ALIAS_FLAG)
        pFill.shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), c1, c2, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), pFill)
        pFill.shader = null

        onProgresso(55, "Renderizando camadas geométricas e luz...")
        val pStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 3f }
        val seed = prompt.hashCode()
        for (i in 1..18) {
            val alpha = 35 + (i * 9) % 130
            pStroke.color = Color.argb(alpha, Color.red(cAccent), Color.green(cAccent), Color.blue(cAccent))
            val rx = (w * 0.12f) + ((i * 37 + kotlin.math.abs(seed)) % 420)
            canvas.drawCircle(w * 0.5f, h * 0.46f, rx, pStroke)
        }
        // Estrelas/partículas determinísticas
        val pDot = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        var rnd = kotlin.math.abs(seed)
        repeat(140) {
            rnd = (rnd * 1103515245 + 12345) and 0x7fffffff
            val x = (rnd % w).toFloat()
            rnd = (rnd * 1103515245 + 12345) and 0x7fffffff
            val y = (rnd % (h * 0.7).toInt()).toFloat()
            rnd = (rnd * 1103515245 + 12345) and 0x7fffffff
            val a = 40 + rnd % 160
            pDot.color = Color.argb(a, Color.red(cAccent), Color.green(cAccent), Color.blue(cAccent))
            canvas.drawCircle(x, y, 1.6f + (rnd % 3), pDot)
        }

        val pTxt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 38f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        }
        canvas.drawText(prompt.take(42).uppercase(), w * 0.5f, h - 110f, pTxt)
        pTxt.textSize = 24f
        pTxt.color = cAccent
        canvas.drawText("COPILOT ULTRA 3D STUDIO · 1080x1080 PNG", w * 0.5f, h - 65f, pTxt)

        onProgresso(85, "Codificando PNG no disco...")
        val outFile = File(obterPastaMidia(context), "foto_${System.currentTimeMillis()}.png")
        FileOutputStream(outFile).use { fos -> bmp.compress(Bitmap.CompressFormat.PNG, 100, fos) }
        bmp.recycle()

        val pubPath = copiarParaDownloadsPublico(outFile)
        val ms = System.currentTimeMillis() - t0
        "🖼️ [FOTO REAL GERADA · ${ms}ms]\n• Arquivo: ${outFile.name} (${outFile.length() / 1024} KB · 1080x1080)\n• Salvo em: $pubPath"
    }

    // ----------------------------------------------------------------- ÁUDIO

    suspend fun gerarAudioRealWav(
        context: Context,
        textoFala: String,
        onProgresso: (Int, String) -> Unit
    ): String = withContext(Dispatchers.Main) {
        val t0 = System.currentTimeMillis()
        onProgresso(25, "Inicializando sintetizador neural PT-BR...")
        val outFile = File(obterPastaMidia(context), "audio_${System.currentTimeMillis()}.wav")

        val sucesso = suspendCancellableCoroutine<Boolean> { cont ->
            var tts: TextToSpeech? = null
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status != TextToSpeech.SUCCESS) {
                    tts?.shutdown()
                    if (cont.isActive) cont.resume(false)
                    return@TextToSpeech
                }
                tts?.language = Locale("pt", "BR")
                val uttId = "UTT_${System.currentTimeMillis()}"
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        onProgresso(60, "Sintetizando ondas sonoras WAV...")
                    }

                    override fun onDone(utteranceId: String?) {
                        tts?.shutdown()
                        if (cont.isActive) cont.resume(true)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        tts?.shutdown()
                        if (cont.isActive) cont.resume(false)
                    }
                })
                val res = tts?.synthesizeToFile(textoFala, Bundle(), outFile, uttId)
                if (res != TextToSpeech.SUCCESS) {
                    tts?.shutdown()
                    if (cont.isActive) cont.resume(false)
                }
            }
        }

        if (!sucesso || !outFile.exists() || outFile.length() == 0L) {
            return@withContext "⚠️ Não foi possível sintetizar o áudio WAV neste dispositivo."
        }

        onProgresso(90, "Copiando WAV para Downloads...")
        val pubPath = withContext(Dispatchers.IO) { copiarParaDownloadsPublico(outFile) }
        val ms = System.currentTimeMillis() - t0
        "🔊 [ÁUDIO WAV REAL GERADO · ${ms}ms]\n• Arquivo: ${outFile.name} (${outFile.length() / 1024} KB)\n• Texto: \"${textoFala.take(80)}\"\n• Salvo em: $pubPath"
    }

    // ----------------------------------------------------------------- VÍDEO

    suspend fun gerarVideoRealMp4(
        context: Context,
        tituloCena: String,
        onProgresso: (Int, String) -> Unit
    ): String = withContext(Dispatchers.IO) {
        val t0 = System.currentTimeMillis()
        val width = 720
        val height = 1280
        val fps = 30
        val totalFrames = 120 // 4 segundos reais a 30 FPS
        val outFile = File(obterPastaMidia(context), "video_${System.currentTimeMillis()}.mp4")

        try {
            val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, 2_500_000)
                setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }

            val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            val inputSurface = encoder.createInputSurface()
            encoder.start()

            val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var trackIndex = -1
            var muxerStarted = false
            val bufferInfo = MediaCodec.BufferInfo()

            val paintBg = Paint(Paint.ANTI_ALIAS_FLAG)
            val paintNeon = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 4f
                color = Color.parseColor("#00E5FF")
            }
            val paintTxt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 42f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            }

            fun drainEncoder(endOfStream: Boolean) {
                if (endOfStream) encoder.signalEndOfInputStream()
                while (true) {
                    val outIdx = encoder.dequeueOutputBuffer(bufferInfo, 10_000L)
                    if (outIdx == MediaCodec.INFO_TRY_AGAIN_LATER) {
                        if (!endOfStream) break
                    } else if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        trackIndex = muxer.addTrack(encoder.outputFormat)
                        muxer.start()
                        muxerStarted = true
                    } else if (outIdx >= 0) {
                        val encodedData = encoder.getOutputBuffer(outIdx) ?: continue
                        if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                            bufferInfo.size = 0
                        }
                        if (bufferInfo.size != 0 && muxerStarted) {
                            encodedData.position(bufferInfo.offset)
                            encodedData.limit(bufferInfo.offset + bufferInfo.size)
                            muxer.writeSampleData(trackIndex, encodedData, bufferInfo)
                        }
                        encoder.releaseOutputBuffer(outIdx, false)
                        if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
                    }
                }
            }

            for (frame in 0 until totalFrames) {
                if (frame % 24 == 0) {
                    val pct = 15 + ((frame.toFloat() / totalFrames) * 75).toInt()
                    onProgresso(pct, "Codificando frame ${frame + 1}/$totalFrames (H.264)...")
                }
                val canvas = inputSurface.lockCanvas(null)
                paintBg.shader = LinearGradient(
                    0f, 0f, width.toFloat(), height.toFloat(),
                    Color.parseColor("#060A14"), Color.parseColor("#0B1F3A"), Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paintBg)
                paintBg.shader = null
                val cx = width * 0.5f
                val cy = height * 0.45f
                val ang = Math.toRadians(frame * 6.0)
                for (ring in 1..6) {
                    val r = 60f + ring * 45f + (sin(ang + ring) * 18.0).toFloat()
                    paintNeon.color = if (ring % 2 == 0) Color.parseColor("#00E676") else Color.parseColor("#00E5FF")
                    canvas.drawCircle(cx + (cos(ang) * 20).toFloat(), cy, r, paintNeon)
                }
                paintTxt.textSize = 42f
                paintTxt.color = Color.WHITE
                canvas.drawText(tituloCena.take(28).uppercase(), cx, height * 0.76f, paintTxt)
                paintTxt.textSize = 26f
                paintTxt.color = Color.parseColor("#94A3B8")
                canvas.drawText("FRAME ${frame + 1}/$totalFrames · 30 FPS H.264", cx, height * 0.81f, paintTxt)
                inputSurface.unlockCanvasAndPost(canvas)
                drainEncoder(false)
            }

            drainEncoder(true)
            encoder.stop()
            encoder.release()
            inputSurface.release()
            if (muxerStarted) {
                muxer.stop()
                muxer.release()
            }

            val pubPath = copiarParaDownloadsPublico(outFile)
            val ms = System.currentTimeMillis() - t0
            "🎬 [VÍDEO MP4 REAL RENDERIZADO · ${ms}ms]\n• Arquivo: ${outFile.name} (${outFile.length() / 1024} KB · 720x1280 · 30 FPS)\n• Salvo em: $pubPath"
        } catch (e: Exception) {
            "⚠️ Falha ao renderizar MP4 via MediaCodec: ${e.message}"
        }
    }
}
