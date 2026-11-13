/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

class CopilotAccessibilityService : AccessibilityService() {

    companion object {
        var instance: CopilotAccessibilityService? = null
    }

    private var volDownCount = 0
    private var lastVolTime = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (CopilotCoreState.isSystemPaused) return
        val root: AccessibilityNodeInfo = rootInActiveWindow ?: return

        val keywords = listOf("Fechar", "Close", "Skip", "Pular", "X")
        for (kw in keywords) {
            val nodes = root.findAccessibilityNodeInfosByText(kw) ?: continue
            for (node in nodes) {
                val rect = Rect()
                node.getBoundsInScreen(rect)
                val isSmall = rect.width() in 10..170 && rect.height() in 10..170
                val isClickable = node.isClickable || node.parent?.isClickable == true
                if (isSmall && isClickable) {
                    val tx = rect.centerX().toFloat()
                    val ty = rect.centerY().toFloat()
                    MascotOverlayService.instance?.flyToAndTouch(tx, ty) {
                        performPhysicalTap(tx, ty)
                    }
                    return
                }
            }
        }
    }

    fun performPhysicalTap(x: Float, y: Float) {
        val path = Path().apply { moveTo(x, y) }
        val stroke = GestureDescription.StrokeDescription(path, 0L, 45L)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        dispatchGesture(gesture, null, null)
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN && event.action == KeyEvent.ACTION_DOWN) {
            val now = System.currentTimeMillis()
            volDownCount = if (now - lastVolTime < 800L) volDownCount + 1 else 1
            lastVolTime = now

            if (volDownCount >= 3) {
                volDownCount = 0
                CopilotCoreState.currentMode = CopilotMode.NORMAL
                CopilotCoreState.isSystemPaused = true
                val url = "${DynamicEndpointManager.getUrl(this)}/emergency/kill"
                val req = Request.Builder().url(url)
                    .post("{}".toRequestBody("application/json".toMediaType()))
                    .build()
                OkHttpClient().newCall(req).enqueue(object : Callback {
                    override fun onFailure(call: okhttp3.Call, e: IOException) {}
                    override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                        response.close()
                    }
                })
                return true
            }
        }
        return super.onKeyEvent(event)
    }

    override fun onInterrupt() {
        instance = null
    }
}
