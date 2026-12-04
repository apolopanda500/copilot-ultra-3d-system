package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView

enum class TemaGlobalApp(
    val id: String,
    val nomeExibicao: String,
    val bgRootHex: String,
    val bgCardHex: String,
    val bgInputHex: String,
    val borderCardHex: String,
    val accentHex: String,
    val accentAltHex: String,
    val textPrimaryHex: String,
    val textSecondaryHex: String,
    val isLight: Boolean
) {
    PADRAO_CYBER(
        id = "THEME_PADRAO",
        nomeExibicao = "Padrão Cyber",
        bgRootHex = "#070B14",
        bgCardHex = "#0C1324",
        bgInputHex = "#0A101D",
        borderCardHex = "#1E3254",
        accentHex = "#00E5FF",
        accentAltHex = "#38BDF8",
        textPrimaryHex = "#F1F5F9",
        textSecondaryHex = "#94A3B8",
        isLight = false
    ),
    ULTRA_DARK(
        id = "THEME_DARK",
        nomeExibicao = "Ultra Dark",
        bgRootHex = "#000000",
        bgCardHex = "#0A0A0D",
        bgInputHex = "#141418",
        borderCardHex = "#27272A",
        accentHex = "#A855F7",
        accentAltHex = "#EC4899",
        textPrimaryHex = "#FAFAFA",
        textSecondaryHex = "#A1A1AA",
        isLight = false
    ),
    ROBOTICO_TACTICAL(
        id = "THEME_ROBOTIC",
        nomeExibicao = "Robótico",
        bgRootHex = "#080C07",
        bgCardHex = "#10170E",
        bgInputHex = "#0C120B",
        borderCardHex = "#253D1E",
        accentHex = "#FACC15",
        accentAltHex = "#00E676",
        textPrimaryHex = "#ECFCCB",
        textSecondaryHex = "#A3E635",
        isLight = false
    ),
    CLARO_LIGHT(
        id = "THEME_LIGHT",
        nomeExibicao = "Claro (Light)",
        bgRootHex = "#F1F5F9",
        bgCardHex = "#FFFFFF",
        bgInputHex = "#E2E8F0",
        borderCardHex = "#CBD5E1",
        accentHex = "#0284C7",
        accentAltHex = "#0D9488",
        textPrimaryHex = "#0F172A",
        textSecondaryHex = "#475569",
        isLight = true
    );

    fun bgRoot(): Int = Color.parseColor(bgRootHex)
    fun bgCard(): Int = Color.parseColor(bgCardHex)
    fun bgInput(): Int = Color.parseColor(bgInputHex)
    fun borderCard(): Int = Color.parseColor(borderCardHex)
    fun accent(): Int = Color.parseColor(accentHex)
    fun accentAlt(): Int = Color.parseColor(accentAltHex)
    fun textPrimary(): Int = Color.parseColor(textPrimaryHex)
    fun textSecondary(): Int = Color.parseColor(textSecondaryHex)
}

/**
 * Motor Central de Tema Global do Aplicativo.
 * Aplica cores consistentes em todas as 5 abas, cards, inputs, gráficos e barras de rolagem.
 */
object AppGlobalThemeEngine {

    private const val PREFS = "copilot_prefs"
    private const val KEY_TEMA_GLOBAL = "app_tema_global_id"

    fun obterTemaAtual(context: Context): TemaGlobalApp {
        val id = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_TEMA_GLOBAL, TemaGlobalApp.PADRAO_CYBER.id)
        return TemaGlobalApp.entries.firstOrNull { it.id == id } ?: TemaGlobalApp.PADRAO_CYBER
    }

    fun salvarTemaAtual(context: Context, tema: TemaGlobalApp) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TEMA_GLOBAL, tema.id)
            .apply()
    }

    /**
     * Aplica o tema global recursivamente sobre qualquer hierarquia de Views,
     * ajustando fundos, bordas de cards, textos e campos de entrada sem perder contraste.
     */
    fun aplicarTemaNaHierarquia(context: Context, rootView: View) {
        val tema = obterTemaAtual(context)
        try { rootView.setBackgroundColor(tema.bgRoot()) } catch (_: Exception) {}
        percorrerEAplicar(rootView, tema)
    }

    private fun corSemantica(cor: Int): Boolean {
        return cor == Color.parseColor("#00E676") ||
            cor == Color.parseColor("#FF5252") ||
            cor == Color.parseColor("#EF4444") ||
            cor == Color.parseColor("#15803D") ||
            cor == Color.parseColor("#B91C1C") ||
            cor == Color.parseColor("#F59E0B") ||
            cor == Color.parseColor("#FF9100") ||
            cor == Color.parseColor("#F97316") ||
            cor == Color.parseColor("#EF4444")
    }

    private fun percorrerEAplicar(view: View, tema: TemaGlobalApp) {
        if (view is ViewGroup) {
            val bg = view.background
            if (bg is GradientDrawable) {
                try {
                    bg.setColor(tema.bgCard())
                    bg.setStroke(2, tema.borderCard())
                } catch (_: Exception) {}
            }
            for (i in 0 until view.childCount) {
                percorrerEAplicar(view.getChildAt(i), tema)
            }
        } else if (view is EditText) {
            try {
                view.setTextColor(tema.textPrimary())
                view.setHintTextColor(tema.textSecondary())
                (view.background as? GradientDrawable)?.apply {
                    setColor(tema.bgInput())
                    setStroke(1, tema.borderCard())
                }
            } catch (_: Exception) {}
        } else if (view is TextView) {
            try {
                val corAtual = view.currentTextColor
                if (corSemantica(corAtual)) return
                if (tema.isLight) {
                    val claros = setOf(
                        Color.WHITE, Color.parseColor("#E2E8F0"), Color.parseColor("#F1F5F9"),
                        Color.parseColor("#CBD5E1"), Color.parseColor("#FAFAFA"), Color.parseColor("#ECFCCB")
                    )
                    val medios = setOf(Color.parseColor("#94A3B8"), Color.parseColor("#A1A1AA"), Color.parseColor("#64748B"))
                    when (corAtual) {
                        in claros -> view.setTextColor(tema.textPrimary())
                        in medios -> view.setTextColor(tema.textSecondary())
                        else -> {
                            // Preserve accent-like colors if already dark enough? keep readable
                            val r = Color.red(corAtual); val g = Color.green(corAtual); val b = Color.blue(corAtual)
                            val lum = (0.299 * r + 0.587 * g + 0.114 * b)
                            if (lum > 180) view.setTextColor(tema.textPrimary())
                        }
                    }
                } else {
                    val escuros = setOf(
                        Color.parseColor("#0F172A"), Color.parseColor("#04101C"), Color.parseColor("#111827"),
                        Color.BLACK
                    )
                    when (corAtual) {
                        in escuros -> view.setTextColor(tema.textPrimary())
                        Color.WHITE, Color.parseColor("#FAFAFA"), Color.parseColor("#ECFCCB"), Color.parseColor("#F1F5F9") -> view.setTextColor(tema.textPrimary())
                        Color.parseColor("#94A3B8"), Color.parseColor("#A1A1AA"), Color.parseColor("#64748B") -> view.setTextColor(tema.textSecondary())
                    }
                }
            } catch (_: Exception) {}
        }
    }
}
