package com.seuprojeto.copilot.ui.design

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.View
import androidx.core.content.FileProvider
import com.seuprojeto.copilot.automation.engine.AndroidExternalExecutionBridge
import com.seuprojeto.copilot.automation.engine.CopilotCanvasAndDeployEngine
import com.seuprojeto.copilot.automation.engine.TerminalLinksAndProjectRunner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

object TerminalSyntaxColorizer {

    private val COR_TIMESTAMP = Color.parseColor("#64748B")
    private val COR_COMANDO_USER = Color.parseColor("#00E5FF")
    private val COR_SUCESSO = Color.parseColor("#00E676")
    private val COR_PLAN_THINK = Color.parseColor("#38BDF8")
    private val COR_TAG_SISTEMA = Color.parseColor("#C084FC")
    private val COR_CAMINHO_ARQUIVO = Color.parseColor("#FACC15")
    private val COR_ALERTA = Color.parseColor("#FF9100")
    private val COR_ERRO = Color.parseColor("#FF5252")
    private val COR_TEXTO_PADRAO = Color.parseColor("#E2E8F0")
    private val COR_TITULO_MD = Color.parseColor("#7DD3FC")

    private val REGEX_TIMESTAMP = Regex("""^\[\d{2}:\d{2}:\d{2}\]""")
    private val REGEX_URL = Regex("""https?://[^\s]+""")
    private val REGEX_CAMINHO = Regex("""(/storage/[^\s]+|/data/[^\s]+|~/copilot_workspace[^\s]*|~/[^\s]+)""")
    private val REGEX_CODIGO_INLINE = Regex("""`([^`]+)`""")

    fun colorirConsole(textoBruto: String): SpannableStringBuilder {
        val ssb = SpannableStringBuilder()
        if (textoBruto.isEmpty()) return ssb
        val texto = if (textoBruto.length > 14_000) textoBruto.takeLast(14_000) else textoBruto
        val linhas = texto.split("\n")
        linhas.forEachIndexed { index, linha ->
            val inicioLinha = ssb.length
            ssb.append(linha)
            val fimLinha = ssb.length
            if (fimLinha > inicioLinha) aplicarEstiloLinha(ssb, linha, inicioLinha, fimLinha)
            if (index < linhas.lastIndex) ssb.append("\n")
        }
        return ssb
    }

    private fun aplicarEstiloLinha(ssb: SpannableStringBuilder, linha: String, ini: Int, fim: Int) {
        val trim = linha.trim()
        val corBase = when {
            trim.contains("] $ ") || trim.startsWith("$ ") -> COR_COMANDO_USER
            trim.startsWith("[DONE]") || trim.startsWith("[OK]") || trim.startsWith("✅") || trim.startsWith("🎉") -> COR_SUCESSO
            trim.startsWith("[PLAN]") || trim.startsWith("[THINK]") || trim.startsWith("[MERCADO]") || trim.startsWith("[CHART]") -> COR_PLAN_THINK
            trim.startsWith("[IMG]") || trim.startsWith("[CANVAS]") || trim.startsWith("[IA]") || trim.startsWith("[KEY]") -> COR_TAG_SISTEMA
            trim.startsWith("⚠️") || trim.contains("Não encontrei") -> COR_ALERTA
            trim.startsWith("[ERRO]") || trim.startsWith("Erro") || trim.startsWith("Falha") -> COR_ERRO
            trim.startsWith("#") || trim.startsWith("**") -> COR_TITULO_MD
            else -> COR_TEXTO_PADRAO
        }
        ssb.setSpan(ForegroundColorSpan(corBase), ini, fim, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        if (corBase == COR_COMANDO_USER || trim.startsWith("#")) ssb.setSpan(StyleSpan(Typeface.BOLD), ini, fim, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        REGEX_TIMESTAMP.find(linha)?.let { m -> ssb.setSpan(ForegroundColorSpan(COR_TIMESTAMP), ini + m.range.first, ini + m.range.last + 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE) }

        REGEX_URL.findAll(linha).forEach { m ->
            val start = ini + m.range.first; val end = ini + m.range.last + 1; val url = m.value.trimEnd('.', ',', ')', ']')
            ssb.setSpan(ForegroundColorSpan(COR_CAMINHO_ARQUIVO), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            ssb.setSpan(object : ClickableSpan() {
                override fun onClick(widget: View) { AndroidExternalExecutionBridge.abrirNoNavegadorReal(widget.context, url) }
                override fun updateDrawState(ds: android.text.TextPaint) { ds.color = COR_CAMINHO_ARQUIVO; ds.isUnderlineText = true }
            }, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        REGEX_CAMINHO.findAll(linha).forEach { m ->
            val start = ini + m.range.first; val end = ini + m.range.last + 1; val caminho = m.value.trimEnd('.', ',', ')', ']')
            ssb.setSpan(ForegroundColorSpan(COR_CAMINHO_ARQUIVO), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            ssb.setSpan(object : ClickableSpan() {
                override fun onClick(widget: View) { abrirAcoesCaminho(widget.context, caminho) }
                override fun updateDrawState(ds: android.text.TextPaint) { ds.color = COR_CAMINHO_ARQUIVO; ds.isUnderlineText = true }
            }, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        REGEX_CODIGO_INLINE.findAll(linha).forEach { m -> ssb.setSpan(ForegroundColorSpan(COR_COMANDO_USER), ini + m.range.first, ini + m.range.last + 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE) }
    }

    private fun abrirAcoesCaminho(context: Context, caminhoRaw: String) {
        val app = context.applicationContext
        val filesDir = app.filesDir
        val workspace = File(filesDir, "copilot_workspace").apply { mkdirs() }
        val resolvido = if (caminhoRaw.startsWith("~/")) caminhoRaw.replaceFirst("~/", filesDir.absolutePath + File.separator) else caminhoRaw
        val arquivo = TerminalLinksAndProjectRunner.resolverCaminho(workspace, filesDir, resolvido)
            ?: runCatching { File(resolvido).takeIf { it.exists() } }.getOrNull()
        val titulo = arquivo?.name ?: caminhoRaw.substringAfterLast('/').ifBlank { caminhoRaw }
        val opcoes = arrayOf("Abrir/Ler no Terminal", "Editar no Canvas", "Compartilhar / Enviar")

        AlertDialog.Builder(context).setTitle(titulo).setItems(opcoes) { _, which ->
            when (which) {
                0 -> {
                    val txt = if (arquivo != null && arquivo.isFile) runCatching { arquivo.readText(Charsets.UTF_8).take(4000) }.getOrDefault("(não foi possível ler)") else "(arquivo não encontrado: $caminhoRaw)"
                    AlertDialog.Builder(context).setTitle(titulo).setMessage(txt).setPositiveButton("OK", null).show()
                }
                1 -> {
                    if (arquivo == null || !arquivo.isFile) {
                        AlertDialog.Builder(context).setTitle("Arquivo não encontrado").setMessage(caminhoRaw).setPositiveButton("OK", null).show()
                    } else {
                        CoroutineScope(Dispatchers.Main).launch {
                            runCatching { CopilotCanvasAndDeployEngine.criarEAbrirCanvas(app, arquivo.nameWithoutExtension.take(30).ifBlank { "canvas" }, arquivo.readText(Charsets.UTF_8)) }
                        }
                    }
                }
                2 -> { if (arquivo != null) runCatching { CopilotCanvasAndDeployEngine.compartilharArquivoCriado(app, arquivo.absolutePath) } }
            }
        }.setNegativeButton("Fechar", null).show()
    }
}
