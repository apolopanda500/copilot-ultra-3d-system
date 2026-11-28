package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView

data class AtalhoTerminalUsuario(
    val rotuloCurto: String,
    val comandoReal: String,
    val preencheSemEnviar: Boolean = false
)

object TerminalUserHelper {

    val ATALHOS_INTELIGENTES = listOf(
        AtalhoTerminalUsuario("❓ Ajuda", "/help", false),
        AtalhoTerminalUsuario("📈 Analisar BTC", "analise mercado", false),
        AtalhoTerminalUsuario("🌤️ Clima", "Olhe o tempo e clima da região", false),
        AtalhoTerminalUsuario("💻 Criar Código", "Crie um script Python ", true),
        AtalhoTerminalUsuario("🤖 Modelos IA", "/models", false),
        AtalhoTerminalUsuario("↩️ Desfazer", "/undo", false),
        AtalhoTerminalUsuario("🎨 Cores", "/theme", false),
        AtalhoTerminalUsuario("🔋 Sys", "/sys", false),
        AtalhoTerminalUsuario("🧵 Processos", "/ps", false),
        AtalhoTerminalUsuario("🪟 Janela", "/window", false),
        AtalhoTerminalUsuario("💾 Sessões", "/sessions", false)
    )

    fun gerarBoasVindasInterativa(apelidoUsuario: String): String {
        return "🚀 Terminal Copilot pronto, $apelidoUsuario!\n" +
            "• \"Operar BTCUSD com alvos curtos\" → setup no gráfico\n" +
            "• \"Crie arquivo app.py e envie pro GitHub\" → código/push\n" +
            "• \"Clima da região\" → tempo ao vivo\n" +
            "• \"/help\" → guia rápido de comandos"
    }

    fun gerarGuiaComandosRapido(): String {
        val basico = "📘 GUIA RÁPIDO\n" +
            "/models · /mcp · /rules · /undo · /compact\n" +
            "/script ema 21 · /setup · /theme · /sys · /battery\n" +
            "/push caminho \"msg\" · /backup · /stop\n" +
            "/ps · /kill <pid>|all · /window · /session save|load · /sessions\n" +
            "/clone usuario/repo · /build-apk · /audio texto · /fixtext texto\n"
        val facil = try {
            com.seuprojeto.copilot.automation.engine.UniversalEasyCommandAssistant.gerarCartaoBoasVindasFacil()
        } catch (_: Exception) { "" }
        return basico + facil + "\nOu fale naturalmente: btc, ouro, clima, salvar, parar."
    }

    fun criarBarraAtalhosUsuario(
        context: Context,
        onPreencherCampo: (texto: String) -> Unit,
        onExecutarDireto: (comando: String) -> Unit
    ): HorizontalScrollView {
        val scroll = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            setPadding(0, 4, 0, 6)
        }
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        ATALHOS_INTELIGENTES.forEach { atalho ->
            val chip = TextView(context).apply {
                text = atalho.rotuloCurto
                contentDescription = "terminal_atalho_" + atalho.comandoReal.replace(Regex("[^a-zA-Z0-9]"), "_").take(36)
                importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_YES
                textSize = 11f
                maxLines = 1
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#E2E8F0"))
                setPadding(20, 10, 20, 10)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 24f
                    setColor(Color.parseColor("#131D31"))
                    setStroke(1, Color.parseColor("#253759"))
                }
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 10, 0) }
                setOnClickListener {
                    if (atalho.preencheSemEnviar) onPreencherCampo(atalho.comandoReal)
                    else onExecutarDireto(atalho.comandoReal)
                }
            }
            row.addView(chip)
        }
        scroll.addView(row)
        return scroll
    }

    fun sugestaoParaComandoDesconhecido(cmd: String): String? {
        val c = cmd.trim().lowercase()
        if (!c.startsWith("/")) return null
        val known = listOf(
            "/help", "/models", "/mcp", "/undo", "/rules", "/compact", "/push", "/theme", "/sys", "/battery",
            "/script", "/setup", "/backup", "/stop", "/time", "/save", "/load", "/clean", "/ps", "/kill",
            "/window", "/session", "/sessions", "/clone", "/build-apk", "/audio", "/fixtext", "/zip", "/tree", "/open", "/map"
        )
        if (known.any { c == it || c.startsWith("$it ") }) return null
        val sugestao = known.minByOrNull { levenshtein(c.substringBefore(' '), it) }
        return if (sugestao != null && levenshtein(c.substringBefore(' '), sugestao) <= 4) {
            "Comando não reconhecido. Você quis dizer `$sugestao`? Digite /help para ver a lista."
        } else "Comando não reconhecido. Digite /help para ver a lista."
    }

    private fun levenshtein(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) for (j in 1..b.length) {
            val cost = if (a[i - 1] == b[j - 1]) 0 else 1
            dp[i][j] = minOf(dp[i - 1][j] + 1, dp[i][j - 1] + 1, dp[i - 1][j - 1] + cost)
        }
        return dp[a.length][b.length]
    }
}
