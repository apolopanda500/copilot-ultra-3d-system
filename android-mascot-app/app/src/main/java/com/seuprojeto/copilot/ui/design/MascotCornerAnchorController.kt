package com.seuprojeto.copilot.ui.design

import android.content.Context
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
 * NAO esconde acoes/guardas; alpha=0.85 ainda visivel; `despertarAoAcionar` -> 1.0f.
 */
object MascotCornerAnchorController {

    private const val PREFS = "copilot_corner_anchor_v12"

    fun obterCantoSalvo(context: Context): CantoTelaMascote {
        val id = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("canto_ativo", CantoTelaMascote.INFERIOR_DIREITO.id)
        return CantoTelaMascote.entries.firstOrNull { it.id == id } ?: CantoTelaMascote.INFERIOR_DIREITO
    }

    fun salvarCanto(context: Context, canto: CantoTelaMascote) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString("canto_ativo", canto.id).apply()
    }

    fun ancorarNoCanto(
        context: Context,
        windowManager: WindowManager,
        rootContainer: View,
        layoutParams: WindowManager.LayoutParams,
        canto: CantoTelaMascote = obterCantoSalvo(context)
    ) {
        val dm = context.resources.displayMetrics
        val margemH = (12 * dm.density).toInt()
        val margemTopo = (56 * dm.density).toInt()
        val margemBase = (76 * dm.density).toInt()
        val wMascote = layoutParams.width.coerceAtLeast((115 * dm.density).toInt())
        val hMascote = layoutParams.height.coerceAtLeast((135 * dm.density).toInt())

        val targetX = when (canto) {
            CantoTelaMascote.INFERIOR_ESQUERDO, CantoTelaMascote.SUPERIOR_ESQUERDO -> margemH
            CantoTelaMascote.INFERIOR_DIREITO, CantoTelaMascote.SUPERIOR_DIREITO ->
                (dm.widthPixels - wMascote - margemH).coerceAtLeast(margemH)
        }
        val targetY = when (canto) {
            CantoTelaMascote.SUPERIOR_ESQUERDO, CantoTelaMascote.SUPERIOR_DIREITO -> margemTopo
            CantoTelaMascote.INFERIOR_ESQUERDO, CantoTelaMascote.INFERIOR_DIREITO ->
                (dm.heightPixels - hMascote - margemBase).coerceAtLeast(margemTopo)
        }

        layoutParams.x = targetX
        layoutParams.y = targetY
        rootContainer.translationX = 0f
        rootContainer.translationY = 0f
        rootContainer.alpha = 0.85f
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
                    rootContainer.animate().alpha(0.85f).setDuration(260L).start()
                } catch (_: Exception) {}
            }, 1800L)
        } catch (_: Exception) {}
    }
}
