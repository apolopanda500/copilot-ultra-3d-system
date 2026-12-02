/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 * ScrollView que NÃO sobe a tela quando o usuário toca em um botão/card.
 *
 * O ScrollView padrão rola até o filho focado (requestChildFocus). Como quase
 * todo botão/card do app é focável, qualquer toque fazia a página pular para
 * o topo. Aqui o foco de botões/cards é ignorado; apenas campos de texto
 * (EditText) continuam rolando a tela para ficarem visíveis ao digitar.
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView

class StableScrollView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ScrollView(context, attrs, defStyleAttr) {

    init {
        isVerticalScrollBarEnabled = true
        // Avoid Samsung/Android ScrollBarDrawable.mutate() NPE seen on R9XY1016R6V.
        isScrollbarFadingEnabled = true
    }

    override fun requestChildFocus(child: View?, focused: View?) {
        // Só rola para campos editáveis (o resto é toque/botão: não move a página)
        val editavel = focused is EditText
        if (focused == null || editavel) {
            super.requestChildFocus(child, focused)
        }
    }
}
