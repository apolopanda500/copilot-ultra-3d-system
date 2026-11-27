package com.seuprojeto.copilot.automation.engine

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Bundle
import android.view.accessibility.AccessibilityNodeInfo

object ScreenAutomationEngine {

    fun clicarPorTexto(service: AccessibilityService?, textoAlvo: String): Boolean {
        val root = service?.rootInActiveWindow ?: return false
        val nos = root.findAccessibilityNodeInfosByText(textoAlvo)
        for (no in nos) {
            if (clicarNoOuPai(no)) return true
        }
        return false
    }

    private fun clicarNoOuPai(node: AccessibilityNodeInfo?): Boolean {
        var atual = node
        while (atual != null) {
            if (atual.isClickable) {
                return atual.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
            atual = atual.parent
        }
        return false
    }

    fun preencherCampoTexto(service: AccessibilityService?, rotuloCampo: String, novoTexto: String): Boolean {
        val root = service?.rootInActiveWindow ?: return false
        val nos = root.findAccessibilityNodeInfosByText(rotuloCampo)
        for (no in nos) {
            if (no.isEditable) {
                val args = Bundle().apply {
                    putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, novoTexto)
                }
                return no.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
            }
            // try descendants/parent editable
            val parent = no.parent
            if (parent != null && parent.isEditable) {
                val args = Bundle().apply {
                    putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, novoTexto)
                }
                return parent.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
            }
        }
        return false
    }

    fun executarDeslize(service: AccessibilityService?, x1: Float, y1: Float, x2: Float, y2: Float, duracaoMs: Long = 350L): Boolean {
        if (service == null) return false
        val path = Path().apply {
            moveTo(x1, y1)
            lineTo(x2, y2)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0L, duracaoMs)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        return service.dispatchGesture(gesture, null, null)
    }
}
