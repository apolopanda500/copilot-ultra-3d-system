package com.seuprojeto.copilot

import android.app.Activity
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class HistoryActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24,24,24,24) }
        root.addView(TextView(this).apply { text = "Histórico de Ações"; textSize = 22f })
        root.addView(TextView(this).apply { text = "Últimos anúncios fechados, comandos de voz e toques."; textSize = 14f })
        scroll.addView(root)
        setContentView(scroll)
    }
}