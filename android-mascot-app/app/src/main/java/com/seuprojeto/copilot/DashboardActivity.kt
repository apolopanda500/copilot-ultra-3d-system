package com.seuprojeto.copilot

import android.app.Activity
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class DashboardActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24,24,24,24) }
        root.addView(TextView(this).apply { text = "Dashboard Copilot"; textSize = 22f })
        val stats = MascotGamerProgression.getStats(this)
        root.addView(TextView(this).apply { text = "Nível: ${stats.level}  XP: ${stats.currentXp}/${stats.xpToNextLevel}"; textSize = 16f })
        root.addView(TextView(this).apply { text = "Rank: ${stats.rankTitle}"; textSize = 16f })
        root.addView(TextView(this).apply { text = "Bateria: ${AdaptiveBatteryGovernor.getBatteryLevel(this@DashboardActivity)}%"; textSize = 16f })
        root.addView(TextView(this).apply { text = "FPS alvo: ${MascotOverlayService.instance?.getCurrentTargetFps() ?: 60f}"; textSize = 16f })
        scroll.addView(root)
        setContentView(scroll)
    }
}