package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.os.Build
import android.view.View
import android.view.WindowManager

enum class CantoTelaMascote(val id: String, val nome: String) {
    INFERIOR_DIREITO("INF_DIR", "Inf. Direito"),
    INFERIOR_ESQUERDO("INF_ESQ", "Inf. Esquerdo"),
    SUPERIOR_DIREITO("SUP_DIR", "Sup. Direito"),
    SUPERIOR_ESQUERDO("SUP_ESQ", "Sup. Esquerdo")
}

/**
 * MascotCornerAnchorController
 *
 * Mascote parado/discreto num canto (nao passeia sozinho atrapalhando leitura),
 * respeita margens do sistema, opacidade serena em repouso, desperta ao ser acionado.
 *
 * CORRECAO v12.0.1: a versao anterior usava `115dp/135dp` e `displayMetrics`
 * (que exclui barras do sistema) para calcular o canto, enquanto a janela real
 * media 190x247 px. Resultado: o mascote ficava "quase" no canto e saltava ao
 * trocar de canto/rotacionar. Agora usamos EXATAMENTE o tamanho da janela e as
 * mesmas WindowMetrics reais usadas pelo controlador de arraste.
 */
object MascotCornerAnchorController {

    private const val PREFS = "copilot_corner_anchor_v12"
    private const val ALPHA_REPOUSO = 0.85f

    fun obterCantoSalvo(context: Context): CantoTelaMascote {
        val id = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("canto_ativo", CantoTelaMascote.INFERIOR_DIREITO.id)
        return CantoTelaMascote.entries.firstOrNull { it.id == id } ?: CantoTelaMascote.INFERIOR_DIREITO
    }

    fun salvarCanto(context: Context, canto: CantoTelaMascote) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString("canto_ativo", canto.id).apply()
    }

    private fun limitesReais(windowManager: WindowManager): Pair<Int, Int> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val b = windowManager.currentWindowMetrics.bounds
            return b.width() to b.height()
        }
        @Suppress("DEPRECATION")
        val dm = android.util.DisplayMetrics()
        @Suppress("DEPRECATION")
        windowManager.defaultDisplay.getRealMetrics(dm)
        return dm.widthPixels to dm.heightPixels
    }

    fun ancorarNoCanto(
        context: Context,
        windowManager: WindowManager,
        rootContainer: View,
        layoutParams: WindowManager.LayoutParams,
        canto: CantoTelaMascote = obterCantoSalvo(context)
    ) {
        val (sw, sh) = limitesReais(windowManager)
        val density = context.resources.displayMetrics.density
        val margemH = (12f * density).toInt().coerceAtLeast(8)
        val margemTopo = (104f * density).toInt().coerceAtLeast(16)
        val margemBase = (84f * density).toInt().coerceAtLeast(16)

        // Tamanho REAL da janela: nunca inventar 115dp/135dp aqui.
        val w = layoutParams.width.coerceAtLeast(1)
        val h = layoutParams.height.coerceAtLeast(1)

        val targetX = when (canto) {
            CantoTelaMascote.INFERIOR_ESQUERDO, CantoTelaMascote.SUPERIOR_ESQUERDO -> margemH
            CantoTelaMascote.INFERIOR_DIREITO, CantoTelaMascote.SUPERIOR_DIREITO ->
                (sw - w - margemH).coerceAtLeast(margemH)
        }.coerceIn(0, (sw - w).coerceAtLeast(0))

        val targetY = when (canto) {
            CantoTelaMascote.SUPERIOR_ESQUERDO, CantoTelaMascote.SUPERIOR_DIREITO -> margemTopo
            CantoTelaMascote.INFERIOR_ESQUERDO, CantoTelaMascote.INFERIOR_DIREITO ->
                (sh - h - margemBase).coerceAtLeast(margemTopo)
        }.coerceIn(margemTopo.coerceAtMost(sh), (sh - h).coerceAtLeast(margemTopo))

        rootContainer.translationX = 0f
        rootContainer.translationY = 0f
        rootContainer.alpha = ALPHA_REPOUSO

        // Evita updateViewLayout redundante (era uma das causas do "tremidinho" no canto).
        if (layoutParams.x == targetX && layoutParams.y == targetY) return

        layoutParams.x = targetX
        layoutParams.y = targetY
        try { windowManager.updateViewLayout(rootContainer, layoutParams) } catch (_: Exception) {}
    }

    /** 100% presenca + animacao expressiva quando o usuario aciona (voz/toque/comando/notificacao). */
    fun despertarAoAcionar(rootContainer: View) {
        try {
            rootContainer.animate().cancel()
            rootContainer.animate()
                .alpha(1.0f).scaleX(1.06f).scaleY(1.06f).setDuration(180L)
                .withEndAction { rootContainer.animate().scaleX(1.0f).scaleY(1.0f).setDuration(160L).start() }
                .start()
            // Volta ao modo discreto logo após a resposta, sem ficar vigiando a tela.
            rootContainer.postDelayed({
                try {
                    rootContainer.animate().alpha(ALPHA_REPOUSO).setDuration(260L).start()
                } catch (_: Exception) {}
            }, 1800L)
        } catch (_: Exception) {}
    }
}
