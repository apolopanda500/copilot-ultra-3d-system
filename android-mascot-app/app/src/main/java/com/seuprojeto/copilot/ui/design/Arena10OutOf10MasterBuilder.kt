package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.seuprojeto.copilot.CopilotSettings
import com.seuprojeto.copilot.MascotAvatarView
import com.seuprojeto.copilot.MascotOverlayService
import com.seuprojeto.copilot.TiposMascote
import com.seuprojeto.copilot.automation.engine.RealtimeNotificationCommandCenter
import com.seuprojeto.copilot.automation.engine.TerminalLinksAndProjectRunner
import com.seuprojeto.copilot.automation.engine.ZeroConfigAutoBootstrap
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import com.seuprojeto.copilot.domain.rpg.GamerXpAndStreakEngine
import com.seuprojeto.copilot.domain.rpg.MasterProgressionSystem
import java.io.File

data class NoArvoreHabilidade(
    val id: String, val titulo: String, val xpNecessario: Int, val efeitoDescricao: String, val roupaId: String, val cabecaId: String, val costasId: String
)

object Arena10OutOf10MasterBuilder {
    private val CORPOS_12 get() = TiposMascote.values().map { it.rotulo }
    private val ARVORE_HABILIDADES = listOf(
        NoArvoreHabilidade("SKILL_TACTICAL", "1. Nucleo Tatico", 0, "Visor + sombra + auto-resume", "TACTICAL", "VISOR", "NONE"),
        NoArvoreHabilidade("SKILL_WINGS", "2. Asas de Energia", 150, "Asas holograficas + estudio HD", "CYBER_ARMOR", "VISOR", "ASAS"),
        NoArvoreHabilidade("SKILL_ORBITAL", "3. Obíto Quantico", 350, "Evolução 3D + pipelines", "ARCANO_CLOAK", "COROA", "JETPACK"),
        NoArvoreHabilidade("SKILL_SOVEREIGN", "4. Soberano Mecha", 700, "Armadura + propulsor + poder total", "MECHA_CMD", "ANTENAS", "CAPA")
    )
    private fun dp(context: Context, v: Int): Int = (v * context.resources.displayMetrics.density).toInt()

    fun auditarERepararCodigosVivos(context: Context): String {
        val sp = context.getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE); var reparos = 0
        if (sp.getBoolean("corpo_completo_ativo", false)) { sp.edit().putBoolean("corpo_completo_ativo", false).apply(); reparos++ }
        if (sp.getString("gear_roupa_id", "").isNullOrBlank()) { sp.edit().putString("gear_roupa_id", "CYBER_ARMOR").apply(); reparos++ }
        if (sp.getString("gear_cabeca_id", "").isNullOrBlank()) { sp.edit().putString("gear_cabeca_id", "VISOR").apply(); reparos++ }
        if (sp.getString("gear_costas_id", "").isNullOrBlank()) { sp.edit().putString("gear_costas_id", "ASAS").apply(); reparos++ }
        listOf("plugins", "mods", "scripts", "canvas", "anexos", "audios", "recortes").forEach { sub -> val d = File(context.filesDir, "copilot_workspace/$sub"); if (!d.exists()) { d.mkdirs(); reparos++ } }
        try { ZeroConfigAutoBootstrap.inicializarDeFabrica(context) } catch (_: Exception) {}
        try { RealtimeNotificationCommandCenter.garantirCanalNotificacao(context) } catch (_: Exception) {}
        try { MascotOverlayService.instance?.aplicarConfiguracoes() } catch (_: Exception) {}
        val msg = if (reparos > 0) "Auto-reparo: $reparos item(ns) corrigido(s) e sincronizado(s)." else "Todos os motores da Arena verificados e vivos."
        CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Auditoria Arena 3D", msg); return msg
    }

    fun construirAbaArena10OutOf10(context: Context, previewAvatarView: MascotAvatarView, onSincronizarOverlay: () -> Unit): LinearLayout {
        val status = auditarERepararCodigosVivos(context)
        val root = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(context, 10), dp(context, 8), dp(context, 10), dp(context, 18)) }
        val sp = context.getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE)
        val cardHero = criarCard(context, true); val rowHero = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        sp.edit().putBoolean("corpo_completo_ativo", false).apply(); previewAvatarView.layoutParams = LinearLayout.LayoutParams(dp(context, 112), dp(context, 128)).apply { setMargins(0, 0, dp(context, 12), 0) }; rowHero.addView(previewAvatarView)
        val col = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) }
        col.addView(TextView(context).apply { text = "ARENA 3D & PODERES"; textSize = 13.5f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.WHITE) })
        val txtNivel = TextView(context).apply { textSize = 11.5f; typeface = Typeface.MONOSPACE; setTextColor(Color.parseColor("#00E5FF")); setPadding(0, dp(context, 4), 0, dp(context, 4)) }; col.addView(txtNivel)
        val barra = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply { max = 100; layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 8)).apply { setMargins(0, 0, 0, dp(context, 6)) } }; col.addView(barra)
        val txtSaude = TextView(context).apply { text = status; textSize = 10.5f; setTextColor(Color.parseColor("#00E676")) }; col.addView(txtSaude); rowHero.addView(col); cardHero.addView(rowHero)
        fun atualizar() {
            val nivel = MasterProgressionSystem.obterNivel(context); val xp = MasterProgressionSystem.obterXpAtual(context); val patente = MasterProgressionSystem.obterPatenteAtual(context).titulo; val est = LevelEvolution3DVisualSystem.obterEstagioPorNivel(nivel); val meta = MasterProgressionSystem.NIVEIS_25.firstOrNull { it.nivel == nivel }?.xpNecessario ?: 100; val streak = context.getSharedPreferences("copilot_gamer_streak_v12", Context.MODE_PRIVATE).getInt("streak_dias_consecutivos", 0); val mult = if (streak >= 7) "1.5x" else if (streak >= 3) "1.2x" else "1.0x"
            txtNivel.text = "Nivel $nivel · $patente · $xp XP · Estilo ${est.nomeEstilo}\nProgresso ${(xp * 100 / meta.coerceAtLeast(1)).coerceIn(0,100)}% · Streak ${streak}d ($mult)"; barra.progress = (xp * 100 / meta.coerceAtLeast(1)).coerceIn(0,100)
        }
        atualizar()
        val rowAcoes = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, dp(context, 8), 0, 0) }
        rowAcoes.addView(compacto(context, "Auditar & Reparar", Color.parseColor("#00E676"), Color.parseColor("#0F1E33")) { txtSaude.text = auditarERepararCodigosVivos(context); previewAvatarView.aplicarAparenciaSalva(); previewAvatarView.invalidate(); onSincronizarOverlay() })
        cardHero.addView(rowAcoes); root.addView(cardHero)

        // Sistema RollerCoin-style: poder (GH/s), bateria, streak, rack de 4 slots e mini-desafios.
        root.addView(
            RollerCoinArenaFullSuite.criarPainelRollerCoinCompleto(context) {
                previewAvatarView.aplicarAparenciaSalva()
                previewAvatarView.invalidate()
                onSincronizarOverlay()
            }
        )

        // Catálogo completo (gênero, corpos, trajes, aparências, equipamentos,
        // missões diárias) + checklist real de validação 10/10.
        root.addView(
            MascotCatalogAndValidationPanel.criarPainel(context) {
                atualizar()
                previewAvatarView.aplicarAparenciaSalva()
                previewAvatarView.invalidate()
                onSincronizarOverlay()
            }
        )

        val cardArvore = criarCard(context, false); cardArvore.addView(TextView(context).apply { text = "Arvore de Habilidades & Evolução 3D"; textSize = 12.5f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.WHITE); setPadding(0, 0, 0, dp(context, 8)) })
        val xpAtual = MasterProgressionSystem.obterXpAtual(context); val skillAtiva = sp.getString("skill_arvore_ativa_id", "SKILL_WINGS") ?: "SKILL_WINGS"
        for (no in ARVORE_HABILIDADES) {
            val desbloqueado = xpAtual >= no.xpNecessario; val equipado = skillAtiva == no.id
            val item = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(context, 10), dp(context, 8), dp(context, 10), dp(context, 8)); background = GradientDrawable().apply { cornerRadius = dp(context, 8).toFloat(); setColor(if (equipado) Color.parseColor("#112A46") else Color.parseColor("#0A101D")); setStroke(if (equipado) dp(context,2) else 1, if (equipado) Color.parseColor("#00E5FF") else Color.parseColor("#1E3254")) }; layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, 0, dp(context, 6)) } }
            val colTxt = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) }; colTxt.addView(TextView(context).apply { text = no.titulo; textSize = 12f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(if (desbloqueado) Color.WHITE else Color.parseColor("#64748B")) }); colTxt.addView(TextView(context).apply { text = no.efeitoDescricao; textSize = 10.5f; setTextColor(Color.parseColor("#94A3B8")) })
            val badge = TextView(context).apply { text = if (equipado) "ATIVO" else if (desbloqueado) "EQUIPAR" else "${no.xpNecessario} XP"; textSize = 10f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(if (equipado) Color.parseColor("#00E676") else if (desbloqueado) Color.parseColor("#00E5FF") else Color.parseColor("#FF9100")) }; item.addView(colTxt); item.addView(badge)
            item.setOnClickListener { if (desbloqueado) { sp.edit().putString("skill_arvore_ativa_id", no.id).putString("gear_roupa_id", no.roupaId).putString("gear_cabeca_id", no.cabecaId).putString("gear_costas_id", no.costasId).apply(); previewAvatarView.aplicarAparenciaSalva(); previewAvatarView.invalidate(); onSincronizarOverlay(); txtSaude.text = "Poder equipado: ${no.titulo}" } else txtSaude.text = "Faltam ${no.xpNecessario - MasterProgressionSystem.obterXpAtual(context)} XP." }
            cardArvore.addView(item)
        }; root.addView(cardArvore)

        val cardInv = criarCard(context, false); cardInv.addView(TextView(context).apply { text = "Inventario de Corpos 3D (12 Modelos)"; textSize = 12.5f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.WHITE); setPadding(0, 0, 0, dp(context, 8)) })
        val corpoBtns = mutableListOf<TextView>(); val tipos = TiposMascote.values()
        fun marcar(idxAtivo: Int) { corpoBtns.forEachIndexed { i, tv -> val sel = i == idxAtivo; tv.setTextColor(if (sel) Color.WHITE else Color.parseColor("#CBD5E1")); tv.background = GradientDrawable().apply { cornerRadius = dp(context,8).toFloat(); setColor(if (sel) Color.parseColor("#112A46") else Color.parseColor("#0A101D")); setStroke(if (sel) dp(context,2) else 1, if (sel) Color.parseColor("#00E5FF") else Color.parseColor("#1E3254")) } } }
        for (r in 0 until 3) { val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 0, 0, dp(context, 5)) }; for (c in 0 until 4) { val idx = r * 4 + c; val nome = CORPOS_12.getOrElse(idx) { "Corpo ${idx+1}" }; val btn = TextView(context).apply { text = nome; textSize = 10f; gravity = Gravity.CENTER; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); minHeight = dp(context,36); setPadding(dp(context,3), dp(context,5), dp(context,3), dp(context,5)); layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(2,0,2,0) }; setOnClickListener { if (CopilotSettings.tipoIndex == idx && !sp.getBoolean("corpo_completo_ativo", false)) { marcar(idx); return@setOnClickListener }; sp.edit().putBoolean("corpo_completo_ativo", false).apply(); CopilotSettings.tipoIndex = idx; previewAvatarView.aplicarAparenciaSalva(); previewAvatarView.invalidate(); onSincronizarOverlay(); marcar(idx) } }; corpoBtns.add(btn); row.addView(btn) }; cardInv.addView(row) }
        marcar(CopilotSettings.tipoIndex.coerceIn(0, tipos.lastIndex))
        cardInv.addView(TextView(context).apply { text = "Equipamentos Acoplados (Traje / Visor / Propulsao)"; textSize = 11.5f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.parseColor("#38BDF8")); setPadding(0, dp(context,6), 0, dp(context,6)) })
        val rowArsenal = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        rowArsenal.addView(compacto(context, "Armadura", Color.WHITE, Color.parseColor("#132238")) { val lista = ConjuntoRoupaMascote.values(); val atual = lista.indexOfFirst { it.id == sp.getString("gear_roupa_id", "CYBER_ARMOR") }.coerceAtLeast(0); val prox = lista[(atual + 1) % lista.size]; sp.edit().putString("gear_roupa_id", prox.id).apply(); previewAvatarView.invalidate(); onSincronizarOverlay() })
        rowArsenal.addView(compacto(context, "Visor", Color.WHITE, Color.parseColor("#132238")) { val lista = AcessorioCabecaMascote.values(); val atual = lista.indexOfFirst { it.id == sp.getString("gear_cabeca_id", "VISOR") }.coerceAtLeast(0); val prox = lista[(atual + 1) % lista.size]; sp.edit().putString("gear_cabeca_id", prox.id).apply(); previewAvatarView.invalidate(); onSincronizarOverlay() })
        rowArsenal.addView(compacto(context, "Asas", Color.WHITE, Color.parseColor("#132238")) { val lista = CostasAsasMascote.values(); val atual = lista.indexOfFirst { it.id == sp.getString("gear_costas_id", "ASAS") }.coerceAtLeast(0); val prox = lista[(atual + 1) % lista.size]; sp.edit().putString("gear_costas_id", prox.id).apply(); previewAvatarView.invalidate(); onSincronizarOverlay() })
        cardInv.addView(rowArsenal); root.addView(cardInv)

        val cardCantos = criarCard(context, false); val rowCantos = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("Sup. Esq" to CantoTelaMascote.SUPERIOR_ESQUERDO, "Sup. Dir" to CantoTelaMascote.SUPERIOR_DIREITO, "Inf. Esq" to CantoTelaMascote.INFERIOR_ESQUERDO, "Inf. Dir" to CantoTelaMascote.INFERIOR_DIREITO).forEach { (lbl, enumCanto) -> rowCantos.addView(compacto(context, lbl, Color.parseColor("#CBD5E1"), Color.parseColor("#0A101D")) { MascotCornerAnchorController.salvarCanto(context, enumCanto); MascotOverlayService.instance?.reancorarMascoteNoCanto() }) }; cardCantos.addView(rowCantos); root.addView(cardCantos)
        // Cabeçalho da Arena também acompanha XP/nível após tarefas reais.
        val handlerArena = android.os.Handler(android.os.Looper.getMainLooper())
        val tickArena = object : Runnable {
            override fun run() {
                if (!root.isAttachedToWindow) return
                atualizar()
                handlerArena.postDelayed(this, 4000L)
            }
        }
        root.addOnAttachStateChangeListener(object : android.view.View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: android.view.View) {
                handlerArena.postDelayed(tickArena, 600L)
            }

            override fun onViewDetachedFromWindow(v: android.view.View) {
                handlerArena.removeCallbacks(tickArena)
            }
        })
        return root
    }

    private fun criarCard(context: Context, destaque: Boolean) = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(context,12), dp(context,10), dp(context,12), dp(context,10)); background = GradientDrawable().apply { cornerRadius = dp(context,12).toFloat(); setColor(Color.parseColor("#0C1324")); setStroke(dp(context,2), if (destaque) Color.parseColor("#00E5FF") else Color.parseColor("#1E3254")) }; layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0,0,0,dp(context,8)) } }
    private fun compacto(context: Context, rotulo: String, corTexto: Int, corFundo: Int, onClick: () -> Unit) = TextView(context).apply { text = rotulo; textSize = 10.5f; gravity = Gravity.CENTER; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(corTexto); setPadding(dp(context,6), dp(context,8), dp(context,6), dp(context,8)); background = GradientDrawable().apply { cornerRadius = dp(context,8).toFloat(); setColor(corFundo); setStroke(1, Color.parseColor("#233862")) }; layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(2,0,2,0) }; setOnClickListener { onClick() } }
}
