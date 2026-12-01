/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System - RollerCoinArenaFullSuite
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 *
 * Painel da Arena no estilo "rack virtual": HUD My Power, distribuição de
 * poder (XP x CP), eletricidade em 5 células + recarga diária, sala de 4
 * slots de rigs e 3 mini-desafios rápidos. Gamificação local, sem dinheiro
 * real e sem criptomoedas.
 */

package com.seuprojeto.copilot.ui.design

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.seuprojeto.copilot.domain.rpg.RollerCoinStyleRackAndXpEngine
import kotlin.random.Random

object RollerCoinArenaFullSuite {

    private const val PREFS_RC_UI = "copilot_rollercoin_ui_v14"

    /** Atualizadores vivos do HUD (uma instância por montagem da Arena). */
    private val atualizadores =
        java.util.Collections.synchronizedList(mutableListOf<() -> Unit>())

    /** Chamado após uma tarefa real para o HUD refletir poder/XP/CP na hora. */
    fun notificarAtualizacaoGlobal() {
        atualizadores.toList().forEach { bloco -> runCatching { bloco() } }
    }

    private fun registrarAtualizador(bloco: () -> Unit) {
        atualizadores.add(bloco)
    }

    private fun dp(context: Context, v: Int): Int =
        (v * context.resources.displayMetrics.density).toInt()

    fun criarPainelRollerCoinCompleto(
        context: Context,
        onAtualizarVitrine3D: () -> Unit
    ): LinearLayout {
        RollerCoinStyleRackAndXpEngine.garantirEstadoInicial(context)
        val spUi = context.getSharedPreferences(PREFS_RC_UI, Context.MODE_PRIVATE)
        val container = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }

        // Declarada antes dos listeners; recebe o corpo após a montagem da UI.
        lateinit var sincronizarHudSala: () -> Unit
        // Evita reconstruir a grade de rigs a cada tick (sem piscar).
        var ultimaAssinaturaRigs = ""

        // ---------------- 1. HUD MY POWER ----------------
        val cardPower = criarCardRc(context, "#00E5FF")
        cardPower.addView(titulo(context, "⚡ MY POWER · RACK & EVOLUÇÃO"))

        val txtPoderTotal = TextView(context).apply {
            textSize = 18f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setTextColor(Color.parseColor("#00E5FF"))
            setPadding(0, dp(context, 4), 0, dp(context, 2))
        }
        val txtDetalhePower = TextView(context).apply {
            textSize = 10.5f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.parseColor("#94A3B8"))
        }
        cardPower.addView(txtPoderTotal)
        cardPower.addView(txtDetalhePower)

        val barraNivel = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 8)
            ).apply { setMargins(0, dp(context, 6), 0, dp(context, 2)) }
        }
        val txtNivelRc = TextView(context).apply {
            textSize = 10f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.parseColor("#CBD5E1"))
        }
        cardPower.addView(barraNivel)
        cardPower.addView(txtNivelRc)

        val rowDist = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(context, 8), 0, dp(context, 2))
        }
        val modosDist = listOf("100% XP 3D", "50% XP / 50% CP", "100% CP Rigs")
        var distAtual = spUi.getString("power_distribution", "50% XP / 50% CP") ?: "50% XP / 50% CP"
        val distBtns = mutableListOf<TextView>()

        fun pintarDist() {
            distBtns.forEach { tv ->
                val sel = tv.text.toString() == distAtual
                tv.setTextColor(if (sel) Color.parseColor("#04101C") else Color.parseColor("#CBD5E1"))
                tv.background = GradientDrawable().apply {
                    cornerRadius = dp(context, 6).toFloat()
                    setColor(if (sel) Color.parseColor("#00E5FF") else Color.parseColor("#111B2E"))
                    setStroke(1, Color.parseColor("#233862"))
                }
            }
        }
        for (m in modosDist) {
            val tv = TextView(context).apply {
                text = m
                textSize = 9.5f
                gravity = Gravity.CENTER
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setPadding(dp(context, 3), dp(context, 6), dp(context, 3), dp(context, 6))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    .apply { setMargins(2, 0, 2, 0) }
                setOnClickListener {
                    distAtual = m
                    spUi.edit().putString("power_distribution", m).apply()
                    pintarDist()
                }
            }
            distBtns.add(tv)
            rowDist.addView(tv)
        }
        pintarDist()
        cardPower.addView(rowDist)
        container.addView(cardPower)

        // ---------------- 2. ELETRICIDADE / RECARGA ----------------
        val cardEnergia = criarCardRc(context, "#1E3254")
        val rowEnergiaHeader = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(context, 6))
        }
        val txtEnergiaTitulo = TextView(context).apply {
            textSize = 11.5f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val btnRecharge = TextView(context).apply {
            text = "⚡ RECHARGE"
            textSize = 10.5f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.parseColor("#04101C"))
            setPadding(dp(context, 10), dp(context, 6), dp(context, 10), dp(context, 6))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 7).toFloat()
                setColor(Color.parseColor("#00E676"))
            }
        }
        rowEnergiaHeader.addView(txtEnergiaTitulo)
        rowEnergiaHeader.addView(btnRecharge)
        cardEnergia.addView(rowEnergiaHeader)

        val rowCelulas = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        val celulasViews = (0 until 5).map {
            TextView(context).apply {
                layoutParams = LinearLayout.LayoutParams(0, dp(context, 14), 1f)
                    .apply { setMargins(2, 0, 2, 0) }
            }
        }
        celulasViews.forEach { rowCelulas.addView(it) }
        cardEnergia.addView(rowCelulas)
        container.addView(cardEnergia)

        // ---------------- 3. MY ROOM - 4 SLOTS ----------------
        val cardRoom = criarCardRc(context, "#233862")
        cardRoom.addView(titulo(context, "🖥️ MY ROOM · RACK DE 4 SLOTS"))
        val gridRigsContainer = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        cardRoom.addView(gridRigsContainer)
        container.addView(cardRoom)

        val txtFeedback = TextView(context).apply {
            textSize = 10.5f
            setTextColor(Color.parseColor("#00E676"))
            setPadding(dp(context, 4), 0, dp(context, 4), dp(context, 8))
        }

        // ---------------- 4. MINI-DESAFIOS ----------------
        val cardGames = criarCardRc(context, "#1E3254")
        cardGames.addView(titulo(context, "🎮 Mini-Desafios de Poder 24h (Nível 1 a 10)"))
        val rowGames = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        val jogos = listOf(
            Triple("🧠 Memória Neural", "mem_neural", 160),
            Triple("🔢 Código Binário", "cod_bin", 200),
            Triple("⚡ Pulso Quântico", "pulso_q", 240)
        )
        val botoesJogos = mutableMapOf<String, TextView>()
        for ((tituloJogo, gameKey, ghzBase) in jogos) {
            val nivelJogo = spUi.getInt("lvl_$gameKey", 1).coerceIn(1, 10)
            val btn = TextView(context).apply {
                text = "$tituloJogo\nNível $nivelJogo/10"
                textSize = 10f
                gravity = Gravity.CENTER
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setTextColor(Color.WHITE)
                setPadding(dp(context, 4), dp(context, 10), dp(context, 4), dp(context, 10))
                background = GradientDrawable().apply {
                    cornerRadius = dp(context, 8).toFloat()
                    setColor(Color.parseColor("#132238"))
                    setStroke(1, Color.parseColor("#2962FF"))
                }
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    .apply { setMargins(3, 0, 3, 0) }
                setOnClickListener {
                    abrirDesafioRapido(context, tituloJogo, gameKey, ghzBase) { msg, novoNivel ->
                        text = "$tituloJogo\nNível $novoNivel/10"
                        txtFeedback.text = msg
                        sincronizarHudSala()
                        onAtualizarVitrine3D()
                    }
                }
            }
            botoesJogos[gameKey] = btn
            rowGames.addView(btn)
        }
        cardGames.addView(rowGames)
        container.addView(cardGames)
        container.addView(txtFeedback)

        // ---------------- SINCRONIZAÇÃO AO VIVO ----------------
        sincronizarHudSala = {
            val hud = RollerCoinStyleRackAndXpEngine.obterEstadoHud(context)
            txtPoderTotal.text = hud.poderTotalFormatado
            txtDetalhePower.text = "Base: ${hud.poderPermanenteGhz} GH/s · Boost 24h: +${hud.poderTemporarioGhz} GH/s\n" +
                "💎 CP: ${hud.computePoints} · 🔥 Streak: ${hud.streakDias}d · Usado: ${hud.minutosUsoAcumulados}/10 min"
            txtNivelRc.text = "Nível ${hud.nivel} (${hud.estagioVisualNome}) · ${hud.xpAtualNoNivel}/${hud.xpMetaNivel} XP"
            barraNivel.progress = hud.pctNivel

            txtEnergiaTitulo.text = "🔋 Eletricidade: ${hud.bateriaPct}% (eficiência do poder)"
            val celulasAtivas = (hud.bateriaPct / 20).coerceIn(0, 5)
            celulasViews.forEachIndexed { idx, viewCel ->
                val ligada = idx < celulasAtivas
                viewCel.background = GradientDrawable().apply {
                    cornerRadius = dp(context, 4).toFloat()
                    setColor(
                        when {
                            !ligada -> Color.parseColor("#182236")
                            hud.bateriaPct >= 60 -> Color.parseColor("#00E676")
                            else -> Color.parseColor("#FF9100")
                        }
                    )
                }
            }

            val assinaturaRigs = hud.rigsEquipadosIds.joinToString("|") + "#" + hud.computePoints
            if (assinaturaRigs != ultimaAssinaturaRigs) {
                ultimaAssinaturaRigs = assinaturaRigs
                gridRigsContainer.removeAllViews()
                for (r in 0 until 2) {
                val rowSlots = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    setPadding(0, 0, 0, dp(context, 6))
                }
                for (c in 0 until 2) {
                    val idxRig = r * 2 + c
                    val rig = RollerCoinStyleRackAndXpEngine.CATALOGO_RIGS[idxRig]
                    val equipado = hud.rigsEquipadosIds.contains(rig.id)
                    val slotCard = LinearLayout(context).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(dp(context, 8), dp(context, 8), dp(context, 8), dp(context, 8))
                        background = GradientDrawable().apply {
                            cornerRadius = dp(context, 8).toFloat()
                            setColor(if (equipado) Color.parseColor("#11263E") else Color.parseColor("#0A101D"))
                            setStroke(
                                dp(context, if (equipado) 2 else 1),
                                if (equipado) Color.parseColor("#00E5FF") else Color.parseColor("#1E3254")
                            )
                        }
                        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                            .apply { setMargins(3, 0, 3, 0) }
                        addView(TextView(context).apply {
                            text = if (equipado) "🟢 ${rig.nome}" else "⚪ ${rig.nome}"
                            textSize = 10.5f
                            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                            setTextColor(if (equipado) Color.WHITE else Color.parseColor("#94A3B8"))
                        })
                        addView(TextView(context).apply {
                            text = "+${rig.poderBaseGhz} GH/s · ${rig.raridade}"
                            textSize = 9.5f
                            typeface = Typeface.MONOSPACE
                            setTextColor(Color.parseColor("#38BDF8"))
                            setPadding(0, dp(context, 2), 0, dp(context, 4))
                        })
                        addView(TextView(context).apply {
                            text = if (equipado) "● ATIVO NO RACK" else "EQUIPAR (${rig.custoCp} CP)"
                            textSize = 9f
                            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                            setTextColor(if (equipado) Color.parseColor("#00E676") else Color.parseColor("#FFD600"))
                        })
                        setOnClickListener {
                            txtFeedback.text = RollerCoinStyleRackAndXpEngine.desbloquearOuEquiparRig(context, rig.id)
                            sincronizarHudSala()
                            onAtualizarVitrine3D()
                        }
                    }
                    rowSlots.addView(slotCard)
                }
                gridRigsContainer.addView(rowSlots)
            }
            }
        }

        btnRecharge.setOnClickListener {
            txtFeedback.text = RollerCoinStyleRackAndXpEngine.recarregarEnergiaDiaria(context)
            sincronizarHudSala()
            onAtualizarVitrine3D()
        }

        // Mantém o HUD sincronizado ao reabrir a aba e após tarefas reais.
        registrarAtualizador { sincronizarHudSala() }
        val handler = android.os.Handler(android.os.Looper.getMainLooper())
        val tick = object : Runnable {
            override fun run() {
                if (!container.isAttachedToWindow) return
                sincronizarHudSala()
                handler.postDelayed(this, 3000L)
            }
        }
        container.addOnAttachStateChangeListener(object : android.view.View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: android.view.View) {
                handler.postDelayed(tick, 1200L)
            }

            override fun onViewDetachedFromWindow(v: android.view.View) {
                handler.removeCallbacks(tick)
            }
        })

        sincronizarHudSala()
        return container
    }

    /**
     * Desafio lógico rápido: só credita poder/XP/CP quando a resposta está
     * correta, e sobe a dificuldade (1..10). Não existe XP por clique vazio.
     */
    private fun abrirDesafioRapido(
        context: Context,
        tituloJogo: String,
        gameKey: String,
        ghzBase: Int,
        onConcluir: (msg: String, novoNivel: Int) -> Unit
    ) {
        val spUi = context.getSharedPreferences(PREFS_RC_UI, Context.MODE_PRIVATE)
        val nivel = spUi.getInt("lvl_$gameKey", 1).coerceIn(1, 10)
        val a = Random.nextInt(4 * nivel, 12 * nivel)
        val b = Random.nextInt(3 * nivel, 9 * nivel)
        val respostaCerta = a + b
        val opcoes = listOf(
            respostaCerta,
            respostaCerta + nivel,
            (respostaCerta - nivel).coerceAtLeast(1)
        ).shuffled().map { it.toString() }

        lateinit var dialog: AlertDialog
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 18), dp(context, 8), dp(context, 18), dp(context, 8))
        }
        layout.addView(TextView(context).apply {
            text = "Quanto é $a + $b?"
            textSize = 16f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, dp(context, 8))
        })
        for (opcao in opcoes) {
            val btnOpcao = TextView(context).apply {
                text = opcao
                textSize = 17f
                gravity = Gravity.CENTER
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                setTextColor(Color.WHITE)
                setPadding(dp(context, 10), dp(context, 12), dp(context, 10), dp(context, 12))
                background = GradientDrawable().apply {
                    cornerRadius = dp(context, 8).toFloat()
                    setColor(Color.parseColor("#132238"))
                    setStroke(dp(context, 1), Color.parseColor("#2962FF"))
                }
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, dp(context, 4), 0, dp(context, 4)) }
                setOnClickListener {
                    dialog.dismiss()
                    if (opcao.toIntOrNull() == respostaCerta) {
                        val proximoNivel = (nivel + 1).coerceAtMost(10)
                        spUi.edit().putInt("lvl_$gameKey", proximoNivel).apply()
                        val bonusGhz = ghzBase + (nivel * 35)
                        val res = RollerCoinStyleRackAndXpEngine.registrarAtividadeComPoder(
                            context = context,
                            nomeAcao = "$tituloJogo (Nv.$nivel)",
                            poderBonusGhz = bonusGhz,
                            xpBase = 20 + (nivel * 3),
                            cpGanho = 15 + (nivel * 2)
                        )
                        onConcluir("🏆 Vitória no $tituloJogo! $res", proximoNivel)
                    } else {
                        onConcluir("⚠️ Resposta incorreta ($a + $b = $respostaCerta). Tente novamente!", nivel)
                    }
                }
            }
            layout.addView(btnOpcao)
        }

        dialog = AlertDialog.Builder(context)
            .setTitle("$tituloJogo · Nível $nivel/10")
            .setView(layout)
            .setNegativeButton("Sair", null)
            .create()
        dialog.show()
    }

    private fun titulo(context: Context, texto: String) = TextView(context).apply {
        text = texto
        textSize = 12.5f
        typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        setTextColor(Color.WHITE)
        setPadding(0, 0, 0, dp(context, 6))
    }

    private fun criarCardRc(context: Context, corBordaHex: String): LinearLayout =
        LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 12).toFloat()
                setColor(Color.parseColor("#0C1324"))
                setStroke(dp(context, 2), Color.parseColor(corBordaHex))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(context, 8)) }
        }
}
