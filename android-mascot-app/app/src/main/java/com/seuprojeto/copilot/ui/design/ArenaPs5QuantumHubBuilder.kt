package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.seuprojeto.copilot.CopilotSettings
import com.seuprojeto.copilot.MascotAvatarView
import com.seuprojeto.copilot.MascotOverlayService
import com.seuprojeto.copilot.domain.rpg.MasterProgressionSystem
import com.seuprojeto.copilot.domain.rpg.RollerCoinStyleRackAndXpEngine
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class NoHabilidadeQuantica(
    val id: String,
    val nome: String,
    val nivelRequerido: Int,
    val bonusDescricao: String,
    val anguloGraus: Float,
    val raioOrbitaFator: Float,
    val corHex: String
)

/**
 * View Canvas 60 FPS que desenha a Árvore de Habilidades Quântica 3D com nós orbitais interativos.
 */
class QuantumSkillTree3DView(
    context: Context,
    private val onNoSelecionado: (NoHabilidadeQuantica, Boolean) -> Unit
) : View(context) {

    private var faseAnim = 0f
    private val paintLinha = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val paintNo = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val paintTexto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
    }
    private val paintEstrela = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val paintCometa = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    /** Estrela do campo profundo (posições normalizadas 0..1, determinísticas). */
    private data class Estrela(val x: Float, val y: Float, val raio: Float, val fase: Float)

    private val estrelas: List<Estrela> = List(110) { i ->
        Estrela(hash(i, 1), hash(i, 2), 0.5f + hash(i, 3) * 1.7f, hash(i, 4) * 6.283f)
    }

    private fun hash(i: Int, j: Int): Float {
        val v = kotlin.math.sin(i * 127.1 + j * 311.7) * 43758.5453
        return (v - kotlin.math.floor(v)).toFloat()
    }

    val nosQuanticos = listOf(
        NoHabilidadeQuantica("Q_CORE", "Núcleo Neural", 1, "+15% Eficiência de Poder Base", 270f, 0.34f, "#00E5FF"),
        NoHabilidadeQuantica("Q_SYNAPSE", "Sinapse Turbo", 2, "+250 TH/s em Comandos IA", 330f, 0.38f, "#38BDF8"),
        NoHabilidadeQuantica("Q_SHIELD", "Escudo Quântico", 3, "-30% Consumo de Bateria Diária", 30f, 0.38f, "#00E676"),
        NoHabilidadeQuantica("Q_OVERCLOCK", "Overclock PS5", 5, "Multiplicador Global +0.50x", 90f, 0.34f, "#A855F7"),
        NoHabilidadeQuantica("Q_VISION", "Visão Espectral", 7, "+40% Poder em Criação & Scripts", 150f, 0.38f, "#F59E0B"),
        NoHabilidadeQuantica("Q_OMEGA", "Singularidade", 10, "Modo Reator Ômega (+2.50 PH/s)", 210f, 0.38f, "#EC4899")
    )

    private val posicoesNos = mutableMapOf<String, PointF>()
    private var noFocadoId = "Q_CORE"

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val cx = w / 2f
        val cy = h / 2f
        val minDim = minOf(w, h)
        val nivelAtual = RollerCoinStyleRackAndXpEngine.obterEstadoHud(context).nivel

        // Estágio visual: quanto maior o nível, mais rico o efeito.
        val estagio = when {
            nivelAtual >= 10 -> 5
            nivelAtual >= 7 -> 4
            nivelAtual >= 5 -> 3
            nivelAtual >= 3 -> 2
            else -> 1
        }

        // Paleta por estágio (fundo, espaço, 3 acentos).
        val paleta = when (estagio) {
            5 -> arrayOf("#0A0618", "#05070F", "#FF3DBE", "#7C4DFF", "#00E5FF")
            4 -> arrayOf("#04121C", "#05070F", "#F59E0B", "#EC4899", "#38BDF8")
            3 -> arrayOf("#0A0E1E", "#05070F", "#A855F7", "#00E5FF", "#38BDF8")
            2 -> arrayOf("#07131E", "#05070F", "#00E676", "#00E5FF", "#38BDF8")
            else -> arrayOf("#111D38", "#070B14", "#00E5FF", "#38BDF8", "#00E676")
        }
        val corAcento1 = Color.parseColor(paleta[2])
        val corAcento2 = Color.parseColor(paleta[3])
        val corAcento3 = Color.parseColor(paleta[4])

        // Fundo radial estilo console PS5 Dark Nebula (muda com o estágio).
        val bgGrad = RadialGradient(
            cx, cy, minDim * 0.58f,
            intArrayOf(Color.parseColor(paleta[0]), Color.parseColor(paleta[1])),
            null,
            Shader.TileMode.CLAMP
        )
        paintNo.shader = bgGrad
        canvas.drawRect(0f, 0f, w, h, paintNo)
        paintNo.shader = null

        // Campo de estrelas: só a partir do nível 3 (estágio 2), com mais estrelas em níveis altos.
        val qtdEstrelas = if (estagio >= 2) minOf(estrelas.size, 24 + (estagio - 2) * 14) else 0
        for (i in 0 until qtdEstrelas) {
            val e = estrelas[i]
            val cintila = 0.35f + 0.65f * (0.5f + 0.5f * sin(faseAnim * 0.05f + e.fase))
            val alpha = (cintila * (40 + estagio * 18)).toInt().coerceIn(0, 200)
            paintEstrela.color = Color.argb(alpha, 200, 225, 255)
            canvas.drawCircle(e.x * w, e.y * h, e.raio * (minDim / 320f), paintEstrela)
        }

        // Anéis orbitais 3D inclinados — 3 na base, 4º anel giroscópico no nível 8+.
        val qtdAneis = when {
            estagio >= 6 -> 6
            estagio >= 5 -> 5
            estagio >= 4 -> 4
            else -> 3
        }
        for (i in 1..qtdAneis) {
            val rx = minDim * (0.13f + i * 0.075f)
            val ry = rx * 0.58f
            paintLinha.strokeWidth = if (i == qtdAneis) 2.6f else 1.4f
            val corAnel = when {
                i == 4 -> Color.parseColor("#FFD600")   // giroscópico dourado (nível 8+)
                i == 5 -> Color.parseColor("#FF3DBE")   // magenta (nível 12+)
                i == 6 -> Color.parseColor("#FFFFFF")   // branco singular (nível 16+)
                i % 3 == 0 -> corAcento2
                i % 3 == 1 -> corAcento1
                else -> corAcento3
            }
            paintLinha.color = Color.argb(55 + i * 16, Color.red(corAnel), Color.green(corAnel), Color.blue(corAnel))
            canvas.save()
            canvas.rotate((faseAnim * (if (i % 2 == 0) 0.4f else -0.3f)) + i * 18f, cx, cy)
            canvas.drawOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), paintLinha)
            canvas.restore()

            // Cometas de energia percorrendo o anel (a partir do nível 5).
            if (estagio >= 3) {
                val ang = Math.toRadians((faseAnim * (1.1f + i * 0.15f) + i * 70.0).toDouble())
                val cometaX = cx + (rx * cos(ang)).toFloat()
                val cometaY = cy + (ry * sin(ang)).toFloat()
                val raioCometa = minDim * (0.010f + estagio * 0.002f)
                paintCometa.color = Color.argb(70, Color.red(corAnel), Color.green(corAnel), Color.blue(corAnel))
                canvas.drawCircle(cometaX, cometaY, raioCometa * 2.4f, paintCometa)
                paintCometa.color = corAnel
                canvas.drawCircle(cometaX, cometaY, raioCometa, paintCometa)
            }
        }

        // Partículas ascendentes saindo do núcleo (nível 3+).
        if (estagio >= 2) {
            val qtdParticulas = estagio * 5
            for (i in 0 until qtdParticulas) {
                val t = ((faseAnim * 0.02f + i * 0.37f) % 1f)
                val px = cx + (hash(i, 5) - 0.5f) * minDim * 0.30f * (1f - t * 0.4f)
                val py = cy + minDim * 0.10f - t * minDim * 0.45f
                val alpha = ((1f - t) * 150).toInt().coerceIn(0, 150)
                val cor = if (i % 2 == 0) corAcento1 else corAcento3
                paintCometa.color = Color.argb(alpha, Color.red(cor), Color.green(cor), Color.blue(cor))
                canvas.drawCircle(px, py, (2f + estagio) * (1f - t * 0.5f), paintCometa)
            }
        }

        // Aura hexagonal giratória ao redor do núcleo (nível 5+).
        if (estagio >= 3) {
            val raioHex = minDim * 0.13f
            val path = Path()
            val rot = Math.toRadians(faseAnim.toDouble() * 0.6)
            for (k in 0 until 6) {
                val a = rot + k * Math.PI / 3.0
                val hx = cx + (raioHex * cos(a)).toFloat()
                val hy = cy + (raioHex * 0.78f * sin(a)).toFloat()
                if (k == 0) path.moveTo(hx, hy) else path.lineTo(hx, hy)
            }
            path.close()
            paintLinha.strokeWidth = 2f
            paintLinha.color = Color.argb(90, Color.red(corAcento2), Color.green(corAcento2), Color.blue(corAcento2))
            canvas.drawPath(path, paintLinha)
        }

        // Núcleo Central Quântico Pulsante com halo duplo.
        val pulso = 1f + 0.08f * sin(faseAnim * 0.05f)
        val rCore = minDim * 0.085f * pulso
        paintNo.color = Color.argb(40 + estagio * 12, Color.red(corAcento1), Color.green(corAcento1), Color.blue(corAcento1))
        canvas.drawCircle(cx, cy, rCore * (1.55f + estagio * 0.18f), paintNo)
        if (estagio >= 3) {
            paintLinha.strokeWidth = 2.4f
            paintLinha.color = Color.argb(150, Color.red(corAcento2), Color.green(corAcento2), Color.blue(corAcento2))
            canvas.drawCircle(cx, cy, rCore * 1.9f, paintLinha)
        }
        paintNo.color = corAcento1
        canvas.drawCircle(cx, cy, rCore, paintNo)

        paintTexto.textSize = minDim * 0.036f
        paintTexto.color = Color.parseColor("#04101C")
        canvas.drawText("NV.$nivelAtual", cx, cy + (paintTexto.textSize * 0.35f), paintTexto)

        // Feixes e Nós Orbitais 3D
        posicoesNos.clear()
        for (no in nosQuanticos) {
            val rad = Math.toRadians((no.anguloGraus + sin(faseAnim * 0.03f) * 4.0).toDouble())
            val nx = cx + (minDim * no.raioOrbitaFator * cos(rad)).toFloat()
            val ny = cy + (minDim * no.raioOrbitaFator * 0.78f * sin(rad)).toFloat()
            posicoesNos[no.id] = PointF(nx, ny)

            val desbloqueado = nivelAtual >= no.nivelRequerido
            val corNo = if (desbloqueado) Color.parseColor(no.corHex) else Color.parseColor("#334155")

            // Feixe de energia ligando o núcleo ao nó (pulsante se desbloqueado).
            paintLinha.strokeWidth = if (desbloqueado) 3.5f else 1.5f
            paintLinha.color = if (desbloqueado)
                Color.argb(150 + (40 * (0.5f + 0.5f * sin(faseAnim * 0.08f))).toInt(),
                    Color.red(corNo), Color.green(corNo), Color.blue(corNo))
            else Color.argb(70, 148, 163, 184)
            canvas.drawLine(cx, cy, nx, ny, paintLinha)

            val rNo = minDim * 0.056f

            // Glow radial nos nós desbloqueados (mais forte em níveis altos).
            if (desbloqueado) {
                val glowRaio = rNo * (1.7f + estagio * 0.12f)
                val glow = RadialGradient(
                    nx, ny, glowRaio,
                    intArrayOf(
                        Color.argb(120, Color.red(corNo), Color.green(corNo), Color.blue(corNo)),
                        Color.TRANSPARENT
                    ),
                    null, Shader.TileMode.CLAMP
                )
                paintNo.shader = glow
                canvas.drawCircle(nx, ny, glowRaio, paintNo)
                paintNo.shader = null
            }

            // Halo do nó selecionado.
            if (no.id == noFocadoId) {
                paintLinha.strokeWidth = 3f
                paintLinha.color = Color.WHITE
                canvas.drawCircle(nx, ny, rNo * 1.32f, paintLinha)
            }

            // Halo duplo nos nós desbloqueados (nível 8+).
            if (desbloqueado && estagio >= 4) {
                paintLinha.strokeWidth = 1.6f
                paintLinha.color = Color.argb(170, Color.red(corNo), Color.green(corNo), Color.blue(corNo))
                canvas.drawCircle(nx, ny, rNo * 1.55f, paintLinha)
            }

            paintNo.color = corNo
            canvas.drawCircle(nx, ny, rNo, paintNo)

            // Rótulo abaixo do nó.
            paintTexto.textSize = minDim * 0.032f
            paintTexto.color = if (desbloqueado) Color.WHITE else Color.parseColor("#94A3B8")
            canvas.drawText(no.nome, nx, ny + rNo + paintTexto.textSize * 1.25f, paintTexto)
        }

        faseAnim = (faseAnim + 2.2f) % 360f
        // Só continua animando quando realmente visível: evita consumo/“pulo”.
        if (isAttachedToWindow && isShown) postInvalidateDelayed(32L)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val nivelAtual = RollerCoinStyleRackAndXpEngine.obterEstadoHud(context).nivel
            for (no in nosQuanticos) {
                val p = posicoesNos[no.id] ?: continue
                if (hypot(event.x - p.x, event.y - p.y) <= width * 0.09f) {
                    noFocadoId = no.id
                    onNoSelecionado(no, nivelAtual >= no.nivelRequerido)
                    invalidate()
                    return true
                }
            }
        }
        return super.onTouchEvent(event)
    }
}

object ArenaPs5QuantumHubBuilder {

    private var abaInventarioAtiva = "CORPOS" // "CORPOS", "TRAJES", "APARENCIAS", "ARSENAL"

    /**
     * Fonte de verdade dos 8 trajes: cada nome exibido aponta para o traje REAL
     * renderizado pelo OutfitAndArmorRenderer. Sem este mapeamento a Arena apenas
     * marcava o item como ATIVO e o mascote não trocava de visual (bug dos trajes).
     */
    private val TRAJES_CANONICOS: List<Pair<String, TrajeMascote>> = listOf(
        "Núcleo Base" to TrajeMascote.PADRAO_NUCLEO,
        "Valkyria Mecha" to TrajeMascote.ARMADURA_MECHA,
        "Manto Arcano" to TrajeMascote.MANTO_ARCANO,
        "Jaqueta Neon" to TrajeMascote.JAQUETA_NEON,
        "Traje Orbital" to TrajeMascote.TRAJE_ESPACIAL,
        "Kimono Cyber" to TrajeMascote.KIMONO_CYBER,
        "Terno Executivo" to TrajeMascote.TERNO_TRADER,
        "Soberano Ômega" to TrajeMascote.ARMADURA_SOBERANA
    )

    /**
     * Aparências = paletas REAIS do MascoteArte lidas por aplicarAparenciaSalva()
     * via CopilotSettings.paletaIndex (chave "paleta_index"). O índice é a posição
     * em MascoteArte.PALETAS.
     */
    private val APARENCIAS_CANONICAS: List<Pair<String, Int>> = listOf(
        "Neon Ciano" to 0,
        "Pastel Rosa" to 1,
        "Dourado Imperial" to 2,
        "Gelo Ártico" to 3,
        "Sombra Púrpura" to 4,
        "Floresta Matrix" to 5,
        "Coral Rubi" to 6,
        "Arco-íris Quântico" to 7,
        "Abismo Profundo" to 8
    )

    /**
     * Arsenal = equipamentos REAIS desenhados pelo MascotArmorAndGearRenderer.
     * Cada item write na chave do seu slot (roupa, cabeça, costas, mão dir/esq).
     * Slots diferentes são independentes, então vários itens podem ficar ATIVOS.
     */
    private val ARSENAL_CANONICO: List<Triple<String, String, String>> = listOf(
        Triple("Armadura Cyber Titan", "gear_roupa_id", "CYBER_ARMOR"),
        Triple("Manto Quântico", "gear_roupa_id", "ARCANO_CLOAK"),
        Triple("Exoesqueleto Solar", "gear_roupa_id", "EXO_GOLD"),
        Triple("Traje Sombra Neon", "gear_roupa_id", "STEALTH"),
        Triple("Comandante Mecha", "gear_roupa_id", "MECHA_CMD"),
        Triple("Caçador do Vazio", "gear_roupa_id", "VOID_HUNTER"),
        Triple("Sentinela Ártica", "gear_roupa_id", "ARCTIC_SENTINEL"),
        Triple("Ronin Carmesim", "gear_roupa_id", "CRIMSON_RONIN"),
        Triple("Visor Holográfico", "gear_cabeca_id", "VISOR"),
        Triple("Coroa de Energia", "gear_cabeca_id", "COROA"),
        Triple("Antenas Táticas", "gear_cabeca_id", "ANTENAS"),
        Triple("Halo Orbital", "gear_cabeca_id", "HALO"),
        Triple("Chifres Nova", "gear_cabeca_id", "HORNS"),
        Triple("Diadema Arcano", "gear_cabeca_id", "REI_ARCANO"),
        Triple("Asas de Energia 3D", "gear_costas_id", "ASAS"),
        Triple("Propulsor Orbital", "gear_costas_id", "JETPACK"),
        Triple("Capa Dinâmica", "gear_costas_id", "CAPA"),
        Triple("Asas Fênix", "gear_costas_id", "FENIX"),
        Triple("Drone Orbital", "gear_costas_id", "DRONE"),
        Triple("Manto Estelar", "gear_costas_id", "MANTO_ESTELAR"),
        Triple("Espada de Plasma", "gear_mao_dir_id", "ESPADA_PLASMA"),
        Triple("Cetro de IA", "gear_mao_dir_id", "CETRO_IA"),
        Triple("Escudo Holo", "gear_mao_esq_id", "ESCUDO_HOLO"),
        Triple("Orbe de Dados", "gear_mao_esq_id", "ORBE_DADOS"),
        Triple("Manopla de Pulso", "gear_mao_esq_id", "PULSE_GAUNTLET"),
        Triple("Nano Drone", "gear_mao_esq_id", "NANO_DRONE")
    )

    /**
     * Ligação roupa ↔ traje: evita o Arsenal e a aba Trajes mostrarem estados
     * diferentes para a mesma peça. Equipar um item de roupa no Arsenal também
     * veste o traje correspondente (e vice-versa).
     */
    private val ROUPA_PARA_TRAJE = mapOf(
        "CYBER_ARMOR" to TrajeMascote.JAQUETA_NEON,
        "TACTICAL" to TrajeMascote.PADRAO_NUCLEO,
        "ARCANO_CLOAK" to TrajeMascote.MANTO_ARCANO,
        "EXO_GOLD" to TrajeMascote.ARMADURA_SOBERANA,
        "STEALTH" to TrajeMascote.KIMONO_CYBER,
        "MECHA_CMD" to TrajeMascote.ARMADURA_MECHA,
        "VOID_HUNTER" to TrajeMascote.MANTO_ARCANO,
        "ARCTIC_SENTINEL" to TrajeMascote.TRAJE_ESPACIAL,
        "CRIMSON_RONIN" to TrajeMascote.KIMONO_CYBER
    )

    /** Traje → id de roupa do Arsenal (usado ao equipar na aba Trajes). */
    private val TRAJE_PARA_ROUPA = mapOf(
        TrajeMascote.PADRAO_NUCLEO to "NONE",
        TrajeMascote.ARMADURA_MECHA to "MECHA_CMD",
        TrajeMascote.MANTO_ARCANO to "ARCANO_CLOAK",
        TrajeMascote.JAQUETA_NEON to "CYBER_ARMOR",
        TrajeMascote.TRAJE_ESPACIAL to "NONE",
        TrajeMascote.KIMONO_CYBER to "STEALTH",
        TrajeMascote.TERNO_TRADER to "NONE",
        TrajeMascote.ARMADURA_SOBERANA to "EXO_GOLD"
    )

    private val ARSENAL_DEFAULTS = mapOf(
        "gear_roupa_id" to "CYBER_ARMOR",
        "gear_cabeca_id" to "VISOR",
        "gear_costas_id" to "ASAS",
        "gear_mao_dir_id" to "ESPADA_PLASMA",
        "gear_mao_esq_id" to "ESCUDO_HOLO"
    )

    private fun dp(context: Context, v: Int): Int = (v * context.resources.displayMetrics.density).toInt()

    /**
     * Constrói a aba Arena completa no estilo PS5 Next-Gen:
     * 1. Perfil Editável + Espelho 3D Ao Vivo + Inventário Único Tabular (sem botões técnicos)
     * 2. Árvore de Habilidades Quântica 3D Interativa
     * 3. Motores de Poder Avançados (TH/s -> PH/s -> EH/s) + Sala de Reatores
     */
    fun construirArenaPs5Completa(
        context: Context,
        previewAvatarView: MascotAvatarView,
        onSincronizarOverlay: () -> Unit
    ): LinearLayout {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 10), dp(context, 6), dp(context, 10), dp(context, 18))
        }

        // =========================================================================
        // 1. CARD DE PERFIL EDITÁVEL DO MASCOTE (NOME, TÍTULO, ESPECIALIDADE)
        // =========================================================================
        root.addView(
            MascotCustomProfileAndPowerHub.criarCardPerfilEPoderMascote(context) {
                previewAvatarView.aplicarAparenciaSalva()
                previewAvatarView.invalidate()
            }
        )

        // =========================================================================
        // 2. ESTÚDIO PS5: ESPELHO 3D AO VIVO + INVENTÁRIO ÚNICO TABULAR
        // =========================================================================
        val cardEstudio = criarCardPs5(context, "#00E5FF")

        val txtEstudioHead = TextView(context).apply {
            text = "ESTÚDIO 3D & INVENTÁRIO UNIFICADO"
            textSize = 12f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, dp(context, 6))
        }
        cardEstudio.addView(txtEstudioHead)

        // Espelho 3D ao vivo mantido colado ao inventário para visualização imediata
        (previewAvatarView.parent as? android.view.ViewGroup)?.removeView(previewAvatarView)
        previewAvatarView.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(context, 215)
        ).apply { setMargins(0, 0, 0, dp(context, 8)) }
        previewAvatarView.background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(Color.parseColor("#0F1B33"), Color.parseColor("#060A14"))
        ).apply {
            cornerRadius = dp(context, 10).toFloat()
            setStroke(1, Color.parseColor("#254E7A"))
        }
        cardEstudio.addView(previewAvatarView)

        // Abas internas do Inventário Único (Corpos | Trajes | Aparências | Arsenal)
        val rowTabsInv = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, dp(context, 6))
        }
        val abasInv = listOf(
            "CORPOS" to "Corpos (12)",
            "TRAJES" to "Trajes (8)",
            "APARENCIAS" to "Aparências",
            "ARSENAL" to "Arsenal"
        )
        val tabBtns = mutableListOf<Pair<String, TextView>>()
        val tabelaInvContainer = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        fun renderizarTabelaInventario() {
            tabelaInvContainer.removeAllViews()
            val sp = context.getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE)
            val itens: List<Triple<String, String, Boolean>> = when (abaInventarioAtiva) {
                "CORPOS" -> {
                    val nomesCorpos = listOf(
                        "Robô", "Gata", "Dragão", "Alienígena", "Astronauta", "Anjo",
                        "Ninja", "Ciborgue", "Fada", "Demônio", "Samurai", "Mago"
                    )
                    val idxAtual = CopilotSettings.tipoIndex
                    nomesCorpos.mapIndexed { idx, nome ->
                        Triple("CORPO_$idx", nome, idx == idxAtual)
                    }
                }
                "TRAJES" -> {
                    // Lê o traje REAL em uso (roupa_id via renderer), não um índice solto.
                    val trajeAtual = OutfitAndArmorRenderer.obterTrajeAtivo(context)
                    TRAJES_CANONICOS.mapIndexed { idx, (nome, traje) ->
                        Triple("TRAJE_$idx", nome, traje == trajeAtual)
                    }
                }
                "APARENCIAS" -> {
                    // Paleta REAL em uso (CopilotSettings.paletaIndex -> MascoteArte.PALETAS).
                    val paletaAtual = CopilotSettings.paletaIndex
                    APARENCIAS_CANONICAS.mapIndexed { idx, (nome, indice) ->
                        Triple("APAR_$idx", nome, indice == paletaAtual)
                    }
                }
                else -> {
                    // Arsenal REAL: a roupa é lida do TRAJE em uso (fonte única),
                    // os demais slots comparam o valor salvo.
                    val trajeAtual = OutfitAndArmorRenderer.obterTrajeAtivo(context)
                    ARSENAL_CANONICO.mapIndexed { idx, (nome, chave, valor) ->
                        val atual = if (chave == "gear_roupa_id") {
                            TRAJE_PARA_ROUPA[trajeAtual] ?: "NONE"
                        } else {
                            sp.getString(chave, ARSENAL_DEFAULTS[chave]) ?: ""
                        }
                        Triple("ARM_$idx", nome, atual == valor)
                    }
                }
            }
            // Tabela organizada de 2 colunas estilo PS5 Inventory
            for (r in 0 until (itens.size + 1) / 2) {
                val row = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    setPadding(0, 0, 0, dp(context, 5))
                }
                for (c in 0 until 2) {
                    val idx = r * 2 + c
                    if (idx >= itens.size) break
                    val (itemId, nomeItem, equipado) = itens[idx]
                    val cell = LinearLayout(context).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        setPadding(dp(context, 10), dp(context, 8), dp(context, 10), dp(context, 8))
                        background = GradientDrawable().apply {
                            cornerRadius = dp(context, 8).toFloat()
                            setColor(if (equipado) Color.parseColor("#112947") else Color.parseColor("#0A101D"))
                            setStroke(
                                dp(context, if (equipado) 2 else 1),
                                if (equipado) Color.parseColor("#00E5FF") else Color.parseColor("#1E3254")
                            )
                        }
                        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                            setMargins(3, 0, 3, 0)
                        }
                        addView(TextView(context).apply {
                            text = nomeItem
                            textSize = 11f
                            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                            setTextColor(if (equipado) Color.WHITE else Color.parseColor("#CBD5E1"))
                            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                        })
                        addView(TextView(context).apply {
                            // Todos os slots do Arsenal são toggles ON/OFF (inclui roupa):
                            // o segundo toque desequipa e grava NONE no slot.
                            val chaveArm = if (itemId.startsWith("ARM_")) {
                                ARSENAL_CANONICO.getOrNull(itemId.removePrefix("ARM_").toIntOrNull() ?: -1)?.second
                            } else null
                            val alternavel = chaveArm != null
                            text = when {
                                alternavel && equipado -> "ON"
                                alternavel -> "OFF"
                                equipado -> "ATIVO"
                                else -> "EQUIPAR"
                            }
                            textSize = 9.5f
                            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                            setTextColor(
                                when {
                                    alternavel && !equipado -> Color.parseColor("#94A3B8")
                                    equipado -> Color.parseColor("#00E676")
                                    else -> Color.parseColor("#38BDF8")
                                }
                            )
                        })
                    }
                    cell.setOnClickListener {
                        // Todo item do Arsenal alterna ON/OFF; os demais slots apenas equipam.
                        val chaveArm = if (itemId.startsWith("ARM_")) {
                            ARSENAL_CANONICO.getOrNull(itemId.removePrefix("ARM_").toIntOrNull() ?: -1)?.second
                        } else null
                        val alternavel = chaveArm != null
                        // Guarda idempotente: se já está equipado e não alterna, não reaplica.
                        if (equipado && !alternavel) return@setOnClickListener
                        when {
                            itemId.startsWith("CORPO_") -> {
                                val novoIdx = itemId.removePrefix("CORPO_").toIntOrNull() ?: 0
                                CopilotSettings.tipoIndex = novoIdx
                                sp.edit()
                                    .putInt("tipo_index", novoIdx)
                                    .putBoolean("corpo_completo_ativo", false)
                                    .apply()
                            }
                            itemId.startsWith("TRAJE_") -> {
                                val novoIdx = itemId.removePrefix("TRAJE_").toIntOrNull() ?: 0
                                val traje = TRAJES_CANONICOS.getOrNull(novoIdx)?.second
                                    ?: TrajeMascote.PADRAO_NUCLEO
                                // Equipa no renderizador real (grava roupa_id + atualiza cache).
                                OutfitAndArmorRenderer.equiparTrajeInstantaneo(context, traje)
                                // Mantém o Arsenal sincronizado com o traje escolhido.
                                sp.edit()
                                    .putInt("traje_equipado_idx", novoIdx)
                                    .putString("gear_roupa_id", TRAJE_PARA_ROUPA[traje] ?: "NONE")
                                    .apply()
                            }
                            itemId.startsWith("APAR_") -> {
                                val novoIdx = itemId.removePrefix("APAR_").toIntOrNull() ?: 0
                                // Aplica a paleta REAL lida por aplicarAparenciaSalva().
                                CopilotSettings.paletaIndex = novoIdx
                                sp.edit().putBoolean("corpo_completo_ativo", false).apply()
                            }
                            itemId.startsWith("ARM_") -> {
                                val novoIdx = itemId.removePrefix("ARM_").toIntOrNull() ?: 0
                                val item = ARSENAL_CANONICO.getOrNull(novoIdx)
                                if (item != null && item.second == "gear_roupa_id") {
                                    // Roupa: o traje é a fonte única. Tocar de novo volta ao núcleo.
                                    val atualSlot = TRAJE_PARA_ROUPA[OutfitAndArmorRenderer.obterTrajeAtivo(context)] ?: "NONE"
                                    val desequipar = atualSlot == item.third
                                    val traje = if (desequipar) {
                                        TrajeMascote.PADRAO_NUCLEO
                                    } else {
                                        ROUPA_PARA_TRAJE[item.third] ?: TrajeMascote.PADRAO_NUCLEO
                                    }
                                    OutfitAndArmorRenderer.equiparTrajeInstantaneo(context, traje)
                                    val idxTraje = TRAJES_CANONICOS.indexOfFirst { it.second == traje }
                                    sp.edit()
                                        .putString("gear_roupa_id", TRAJE_PARA_ROUPA[traje] ?: "NONE")
                                        .putInt("traje_equipado_idx", idxTraje.coerceAtLeast(0))
                                        .apply()
                                } else if (item != null) {
                                    // Grava na chave real do slot desenhado pelo renderer.
                                    // Se o slot já tem este item, o segundo toque grava NONE.
                                    val atualSlot = sp.getString(item.second, ARSENAL_DEFAULTS[item.second]) ?: ""
                                    val desequipar = alternavel && atualSlot == item.third
                                    sp.edit()
                                        .putString(item.second, if (desequipar) "NONE" else item.third)
                                        .apply()
                                }
                            }
                        }
                        previewAvatarView.aplicarAparenciaSalva()
                        previewAvatarView.invalidate()
                        onSincronizarOverlay()
                        renderizarTabelaInventario()
                    }
                    row.addView(cell)
                }
                tabelaInvContainer.addView(row)
            }
        }

        for ((id, rotulo) in abasInv) {
            val tv = TextView(context).apply {
                text = rotulo
                textSize = 9.5f
                maxLines = 1
                gravity = Gravity.CENTER
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setPadding(dp(context, 4), dp(context, 6), dp(context, 4), dp(context, 6))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    setMargins(2, 0, 2, 0)
                }
                setOnClickListener {
                    abaInventarioAtiva = id
                    tabBtns.forEach { (k, b) ->
                        val sel = k == abaInventarioAtiva
                        b.setTextColor(if (sel) Color.parseColor("#04101C") else Color.parseColor("#CBD5E1"))
                        b.background = GradientDrawable().apply {
                            cornerRadius = dp(context, 6).toFloat()
                            setColor(if (sel) Color.parseColor("#00E5FF") else Color.parseColor("#0A101D"))
                        }
                    }
                    renderizarTabelaInventario()
                }
            }
            tabBtns.add(id to tv)
            rowTabsInv.addView(tv)
        }
        tabBtns.firstOrNull()?.second?.performClick()
        cardEstudio.addView(rowTabsInv)

        // Tabela organizada de 2 colunas estilo PS5 Inventory
        cardEstudio.addView(tabelaInvContainer)

        // ---- Personalização: ligar/desligar apêndices fixos do corpo ----
        val rowAcessorios = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(context, 8), 0, 0)
        }
        fun estilizarToggle(tv: TextView, ativo: Boolean) {
            tv.setTextColor(if (ativo) Color.parseColor("#04101C") else Color.parseColor("#CBD5E1"))
            tv.background = GradientDrawable().apply {
                cornerRadius = dp(context, 7).toFloat()
                setColor(if (ativo) Color.parseColor("#00E676") else Color.parseColor("#0A101D"))
                setStroke(1, Color.parseColor("#233862"))
            }
        }
        fun criarToggle(
            rotulo: String,
            lerAtivo: () -> Boolean,
            aoAlternar: (Boolean) -> Unit
        ): TextView = TextView(context).apply {
            textSize = 9.5f
            maxLines = 1
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setPadding(dp(context, 6), dp(context, 7), dp(context, 6), dp(context, 7))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(2, 0, 2, 0)
            }
            val ativo = lerAtivo()
            text = "$rotulo: ${if (ativo) "ON" else "OFF"}"
            estilizarToggle(this, ativo)
            setOnClickListener {
                val novo = !lerAtivo()
                aoAlternar(novo)
                text = "$rotulo: ${if (novo) "ON" else "OFF"}"
                estilizarToggle(this, novo)
                previewAvatarView.aplicarAparenciaSalva()
                previewAvatarView.invalidate()
                onSincronizarOverlay()
            }
        }
        rowAcessorios.addView(criarToggle("Acessórios do corpo", { CopilotSettings.acessoriosCorpoAtivos }) {
            CopilotSettings.acessoriosCorpoAtivos = it
        })
        rowAcessorios.addView(criarToggle("Mini telas / HUD", { CopilotSettings.miniTelasAtivas }) {
            CopilotSettings.miniTelasAtivas = it
        })
        cardEstudio.addView(rowAcessorios)
        root.addView(cardEstudio)

        // =========================================================================
        // 3. ÁRVORE DE HABILIDADES QUÂNTICA 3D INTERATIVA
        // =========================================================================
        val cardQuantumTree = criarCardPs5(context, "#A855F7")
        cardQuantumTree.addView(TextView(context).apply {
            text = "ÁRVORE DE HABILIDADES QUÂNTICA 3D"
            textSize = 12f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, dp(context, 6))
        })
        val txtDetalheNo = TextView(context).apply {
            text = "Núcleo Neural (Nível 1) · +15% Eficiência de Poder Base — ATIVO"
            textSize = 10.5f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.parseColor("#00E5FF"))
            setPadding(dp(context, 8), dp(context, 6), dp(context, 8), dp(context, 6))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 7).toFloat()
                setColor(Color.parseColor("#0A101D"))
                setStroke(1, Color.parseColor("#253859"))
            }
        }
        val quantumView = QuantumSkillTree3DView(context) { no, desbloqueado ->
            val st = if (desbloqueado) "DESBLOQUEADO" else "REQUER NÍVEL ${no.nivelRequerido}"
            txtDetalheNo.text = "${no.nome} · ${no.bonusDescricao} [$st]"
            txtDetalheNo.setTextColor(if (desbloqueado) Color.parseColor("#00E676") else Color.parseColor("#F59E0B"))
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(context, 230)
            ).apply { setMargins(0, 0, 0, dp(context, 6)) }
        }
        cardQuantumTree.addView(quantumView)
        cardQuantumTree.addView(txtDetalheNo)
        root.addView(cardQuantumTree)

        // =========================================================================
        // 4. MOTORES DE PODER & SALA DE REATORES (ROLLERCOIN SUITE)
        // =========================================================================
        root.addView(
            RollerCoinArenaFullSuite.criarPainelRollerCoinCompleto(context) {
                previewAvatarView.aplicarAparenciaSalva()
                previewAvatarView.invalidate()
                onSincronizarOverlay()
            }
        )
        return root
    }

    private fun criarCardPs5(context: Context, corBordaHex: String): LinearLayout {
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.parseColor("#0E172E"), Color.parseColor("#080D1A"))
            ).apply {
                cornerRadius = dp(context, 14).toFloat()
                setStroke(dp(context, 2), Color.parseColor(corBordaHex))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(context, 10)) }
        }
    }
}
