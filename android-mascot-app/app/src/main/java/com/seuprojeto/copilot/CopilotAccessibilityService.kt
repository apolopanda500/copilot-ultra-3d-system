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
    private var lastSoMMap: SoMVisualTagger.TagMap? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        // Garante que o AdSweeper/Ads nao chamem CopilotSettings sem init (NPE)
        CopilotSettings.init(applicationContext)
    }

    // Reconstrói o mapa de tags sob demanda (chamado pelo mascote antes de voltar a agir)
    fun rebuildSoMMap(): String {
        val root: AccessibilityNodeInfo = rootInActiveWindow ?: return ""
        val map = SoMVisualTagger.buildInteractiveTagMap(root)
        lastSoMMap = map
        return map.description
    }

    fun currentTagMap(): SoMVisualTagger.TagMap? = lastSoMMap

    // Swipe de cima para baixo (rolar a tela para baixo)
    fun performSwipe(startX: Float, startY: Float, endX: Float, endY: Float, durationMs: Long = 300L) {
        val path = Path().apply {
            moveTo(startX, startY)
            lineTo(endX, endY)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0L, durationMs)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        dispatchGesture(gesture, null, null)
    }

    // Executa clique exato na posição do elemento com a tag [id]
    fun clickByTagId(tagId: Int): Boolean {
        val nodeInfo = lastSoMMap?.nodes?.get(tagId) ?: return false
        val rect = Rect()
        nodeInfo.getBoundsInScreen(rect)
        if (rect.width() <= 0 || rect.height() <= 0) return false
        performPhysicalTap(rect.centerX().toFloat(), rect.centerY().toFloat())
        return true
    }

    // Digita texto em um campo editável identificado pela tag [id]
    fun setTextOnTag(tagId: Int, text: String): Boolean {
        val nodeInfo = lastSoMMap?.nodes?.get(tagId) ?: return false
        if (!nodeInfo.isEditable) return false
        val args = android.os.Bundle().apply {
            putCharSequence(
                AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                text
            )
        }
        return nodeInfo.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (CopilotCoreState.isSystemPaused) return

        // Presença humana: qualquer interação em OUTRO app conta como "o humano está aqui".
        if (event != null) {
            when (event.eventType) {
                AccessibilityEvent.TYPE_VIEW_CLICKED,
                AccessibilityEvent.TYPE_VIEW_SCROLLED,
                AccessibilityEvent.TYPE_VIEW_LONG_CLICKED,
                AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED,
                AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> HumanIdleWatcher.markHumanIfExternal(event.packageName)
            }
        }

        val root: AccessibilityNodeInfo = rootInActiveWindow ?: return
        val pkg = root.packageName?.toString()

        // Faxina de anúncios chatos: só em contexto de anúncio e com botão SEGURO.
        if (event != null && (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
                    event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED)) {
            val dm = resources.displayMetrics
            val tocado = AdSweeper.tentarFechar(
                root = root,
                pkg = pkg,
                cls = event.className?.toString(),
                titulo = event.text.joinToString(" "),
                larguraTela = dm.widthPixels,
                alturaTela = dm.heightPixels
            ) { x, y ->
                MascotOverlayService.instance?.flyToAndTouch(x, y) { performPhysicalTap(x, y) }
                    ?: performPhysicalTap(x, y)
            }
            if (tocado != null) {
                // Ganho de XP por fechar anuncio (+15 AGI) e evolucao visual se subir de nivel.
                val (leveledUp, stats) = MascotGamerProgression.addXp(
                    this, 15, "AGI"
                )
                if (leveledUp) {
                    MascotOverlayService.instance?.aplicarConfiguracoes()
                    MascotOverlayService.instance?.falar(
                        "Subi para o nivel ${stats.level}. ${MascotGamerProgression.getStats(this).rankTitle}."
                    )
                }
                return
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
