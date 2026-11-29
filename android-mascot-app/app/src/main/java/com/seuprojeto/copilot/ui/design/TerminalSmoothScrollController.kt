package com.seuprojeto.copilot.ui.design

import android.view.View
import android.widget.ScrollView
import android.widget.TextView

/** Auto-scroll estável: não volta ao topo quando texto longo é remedido. */
object TerminalSmoothScrollController {

    fun usuarioEstaNoFinal(scrollView: ScrollView): Boolean {
        val child = scrollView.getChildAt(0) ?: return true
        val diff = child.bottom - (scrollView.height + scrollView.scrollY)
        return diff <= 140
    }

    fun rolarParaFinalComSeguranca(scrollView: ScrollView, textView: TextView, forcar: Boolean = true) {
        if (!forcar && !usuarioEstaNoFinal(scrollView)) return
        scrollView.post {
            val child = scrollView.getChildAt(0) ?: return@post
            val destinoY = (child.height - scrollView.height).coerceAtLeast(0)
            scrollView.scrollTo(0, destinoY)
            scrollView.postDelayed({
                val child2 = scrollView.getChildAt(0) ?: return@postDelayed
                val destinoY2 = (child2.height - scrollView.height).coerceAtLeast(0)
                scrollView.scrollTo(0, destinoY2)
            }, 45L)
        }
    }

    fun vincularAncoraComTeclado(scrollView: ScrollView, textView: TextView) {
        scrollView.addOnLayoutChangeListener { _, _, _, _, bottom, _, _, _, oldBottom ->
            if (bottom < oldBottom) rolarParaFinalComSeguranca(scrollView, textView, forcar = true)
        }
    }
}
