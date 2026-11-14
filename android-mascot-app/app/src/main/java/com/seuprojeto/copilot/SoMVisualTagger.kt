/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Set-of-Mark Visual Grounding 2026)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */
package com.seuprojeto.copilot

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.Rect
import android.graphics.Typeface
import android.view.accessibility.AccessibilityNodeInfo

object SoMVisualTagger {

    // Resultado completo: descrição textual, pontos centrais e nós de acessibilidade
    data class TagMap(
        val description: String,
        val points: Map<Int, PointF>,
        val nodes: Map<Int, AccessibilityNodeInfo>
    )

    fun buildInteractiveTagMap(rootNode: AccessibilityNodeInfo?): TagMap {
        val points = mutableMapOf<Int, PointF>()
        val nodes = mutableMapOf<Int, AccessibilityNodeInfo>()
        val descriptionBuilder = StringBuilder()
        if (rootNode == null) return TagMap("", points, nodes)

        var currentId = 1
        fun traverse(node: AccessibilityNodeInfo?) {
            if (node == null || !node.isVisibleToUser) return
            val rect = Rect()
            node.getBoundsInScreen(rect)

            if (rect.width() > 8 && rect.height() > 8 &&
                (node.isClickable || node.isEditable)
            ) {
                val label = node.text?.toString()
                    ?: node.contentDescription?.toString()
                    ?: node.className?.toString()?.substringAfterLast('.')
                    ?: "Elemento"

                points[currentId] = PointF(rect.centerX().toFloat(), rect.centerY().toFloat())
                nodes[currentId] = node
                descriptionBuilder.append("[$currentId] $label (${rect.centerX()},${rect.centerY()})\n")
                currentId++
            }
            for (i in 0 until node.childCount) {
                traverse(node.getChild(i))
            }
        }

        traverse(rootNode)
        return TagMap(descriptionBuilder.toString(), points, nodes)
    }

    // Desenha as etiquetas numeradas sobre o screenshot antes de enviar para o Gemini Vision
    fun annotateBitmapWithTags(
        original: Bitmap,
        tagMap: Map<Int, PointF>,
        scaleFactor: Float = 0.5f
    ): Bitmap {
        val annotated = original.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(annotated)

        val bgPaint = Paint().apply {
            color = Color.RED
            style = Paint.Style.FILL
        }
        val txtPaint = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }

        for ((id, point) in tagMap) {
            val x = point.x * scaleFactor
            val y = point.y * scaleFactor
            canvas.drawRect(x - 16f, y - 16f, x + 24f, y + 12f, bgPaint)
            canvas.drawText(id.toString(), x - 12f, y + 6f, txtPaint)
        }
        return annotated
    }
}
