/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System - NextGenSilhouetteRenderer (v2.0)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 *
 * Motor de renderização de silhuetas Next-Gen (v2.0): 12 geometrias corporais
 * fundamentalmente distintas, nonapenas variações de cor. Cada tipo tem seu
 * próprio contorno base, estrutura de acessórios e comportamento visual.
 *
 * Este renderer substitui o desenho "cabeça + corpo redondo genérico" por
 * silhuetas únicas: asas integradas, caudas alongadas, visores mecânicas,
 * capas fluidas, exoesqueletos, aura espiritual, etc.
 *
 * Integração:
 * - Usa MascoteArte.SILHUETAS_POR_TIPO para geometria base
 * - Recebe estado físico do NextGenVisualEngine para inclinação/olhar
 * - Desenha acessórios específicos por tipo (asas, caudas, chifres, capas)
 * - Aplica shaders de material simples pero de alto impacto visual
 */

package com.seuprojeto.copilot

import android.graphics.*
import com.seuprojeto.copilot.ui.design.ExclusiveBodyVariantsFX
import kotlin.math.cos
import kotlin.math.sin

object NextGenSilhouetteRenderer {

    /** Pinturas reutilizadas para evitar allocates no onDraw */
    private val paintCorpo = Paint(Paint.ANTI_ALIAS_FLAG)
    private val paintLinha = Paint(Paint.ANTI_ALIAS_FLAG)
    private val paintSec = Paint(Paint.ANTI_ALIAS_FLAG)
    private val paintNeon = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val paintFill = Paint(Paint.ANTI_ALIAS_FLAG)

    /** Cores padrão por tipo (para quando não há paleta customizada) */
    private val coresPrimarias = mapOf(
        TiposMascote.ROBO to Color.parseColor("#00E5FF"),
        TiposMascote.GATA to Color.parseColor("#FF66C4"),
        TiposMascote.DRAGAO to Color.parseColor("#FF3D00"),
        TiposMascote.ALIEN to Color.parseColor("#00FF88"),
        TiposMascote.ASTRONAUTA to Color.parseColor("#B0BEC5"),
        TiposMascote.ANJO to Color.parseColor("#FFF59D"),
        TiposMascote.NINJA to Color.parseColor("#7C4DFF"),
        TiposMascote.CIBORGUE to Color.parseColor("#18FFFF"),
        TiposMascote.FADA to Color.parseColor("#EA80FC"),
        TiposMascote.SAMURAI to Color.parseColor("#FFAB00"),
        TiposMascote.DEMONIO to Color.parseColor("#D50000"),
        TiposMascote.MAGO to Color.parseColor("#651FFF")
    )

    /** Cores secundárias complementares (borda/acessórios) */
    private val coresSecundarias = mapOf(
        TiposMascote.ROBO to Color.parseColor("#0D47A1"),
        TiposMascote.GATA to Color.parseColor("#880E4F"),
        TiposMascote.DRAGAO to Color.parseColor("#4A0000"),
        TiposMascote.ALIEN to Color.parseColor("#004D40"),
        TiposMascote.ASTRONAUTA to Color.parseColor("#424242"),
        TiposMascote.ANJO to Color.parseColor("#FBC02D"),
        TiposMascote.NINJA to Color.parseColor("#512DA8"),
        TiposMascote.CIBORGUE to Color.parseColor("#006064"),
        TiposMascote.FADA to Color.parseColor("#AB47BC"),
        TiposMascote.SAMURAI to Color.parseColor("#EF6C00"),
        TiposMascote.DEMONIO to Color.parseColor("#B71C1C"),
        TiposMascote.MAGO to Color.parseColor("#311B92")
    )

    /** --------------------------------------------------------------
     *  DESENHO PRINCIPAL DO MASCOTE NEXT-GEN
     * -------------------------------------------------------------- */

    /** Ponto de entrada chamado do MascotAvatarView.onDraw().
     *  Desenha o mascote com silhueta corporal Next-Gen, acessórios e expressão.
     */
    fun desenharNextGen(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float,
        tipo: TiposMascote,
        genero: GeneroMascote,
        ultraSecret: Boolean,
        fase: Float,
        olharX: Float,
        olharY: Float,
        pulsoAudio: Float,
        palette: MascoteArte.Paleta?
    ) {
        val _pal = palette ?: MascoteArte.PALETAS[0]

        canvas.save()
        canvas.translate(cx, cy)

        // --- Inclinação aerodinâmica baseada na física ---
        val inclinacao = if (ultraSecret) 30f else 0f // Modo Ultra tilt fixo
        canvas.rotate(inclinacao)

        // --- Cores ---
        val corPrim = if (ultraSecret) Color.parseColor("#FFD700") else coresPrimarias[tipo] ?: Color.WHITE
        val corSec  = if (ultraSecret) Color.parseColor("#FF0055") else coresSecundarias[tipo] ?: Color.WHITE

        // --- 0. TRASEIRA EXCLUSIVA (asas, caudas, propulsores, runas, capas) ---
        ExclusiveBodyVariantsFX.desenharCamadaTraseiraExclusiva(
            canvas = canvas,
            cx = 0f,
            cy = 0f,
            raio = r,
            tipo = tipo,
            corPrimaria = corPrim,
            corSecundaria = corSec,
            fase = fase,
            modoUltraSecret = ultraSecret
        )

        // --- 1. SILHUETA CORPORAL (geometria base única por tipo) ---
        desenharSilhuetaCorpo(canvas, r, tipo, corPrim, corSec)

        // --- 2. ACESSÓRIOS E APÊNDICES POR TIPO ---
        desenharApendices(canvas, r, tipo, corSec, fase)

        // --- 3. ROSTO REATIVO + LIP-SYNC + OLHAR ---
        desenharFaceReativa(canvas, r, tipo, (genero == GeneroMascote.FEMININO), corPrim, olharX, olharY, pulsoAudio)

        // --- 4. ORBITAIS DE CLASSE E EFEITOS ULTRA ---
        if (ultraSecret) desenharEfeitoUltraSecreto(canvas, r, fase)

        // --- 5. CORPO COMPLETO FX: braços, pernas, núcleo de energia, crista, aura ---
        desenharCorpoCompletoFX(canvas, r, corPrim, corSec, fase)

        // --- 6. FRONTAL EXCLUSIVA (aureolas, scan, pétalas, anéis — sobre o corpo) ---
        ExclusiveBodyVariantsFX.desenharCamadaFrontalExclusiva(
            canvas = canvas,
            cx = 0f,
            cy = 0f,
            raio = r,
            tipo = tipo,
            corPrimaria = corPrim,
            fase = fase
        )

        canvas.restore()
    }

    /**
     * Peek Mode: renderiza apenas a cabeça/rosto e os olhos curiosos
     * (usado quando o mascote está minimizado na borda da tela).
     */
    fun desenharApenasCabecaERosto(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        raio: Float,
        tipo: TiposMascote,
        ultraSecret: Boolean,
        fase: Float
    ) {
        val corPrim = if (ultraSecret) Color.parseColor("#FFD700") else coresPrimarias[tipo] ?: Color.WHITE
        val corSec = if (ultraSecret) Color.parseColor("#FF0055") else coresSecundarias[tipo] ?: Color.WHITE

        canvas.save()
        canvas.translate(cx, cy)

        val raioCabeca = raio * 0.68f
        val pulso = sin(fase * 2.5f) * 2.5f

        // 1. Cabeça com sombra/contorno em gradiente radial
        val paintCabeca = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                -raioCabeca * 0.25f, -raioCabeca * 0.25f + pulso, raioCabeca * 1.3f,
                intArrayOf(corPrim, corSec),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(0f, pulso, raioCabeca, paintCabeca)

        // 2. Orelhas/apêndices superiores característicos
        val paintDetalhe = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = corSec }
        if (tipo == TiposMascote.GATA || tipo == TiposMascote.DEMONIO || tipo == TiposMascote.DRAGAO) {
            val orelhaEsq = Path().apply {
                moveTo(-raioCabeca * 0.65f, -raioCabeca * 0.55f + pulso)
                lineTo(-raioCabeca * 0.85f, -raioCabeca * 1.15f + pulso)
                lineTo(-raioCabeca * 0.20f, -raioCabeca * 0.82f + pulso)
                close()
            }
            val orelhaDir = Path().apply {
                moveTo(raioCabeca * 0.65f, -raioCabeca * 0.55f + pulso)
                lineTo(raioCabeca * 0.85f, -raioCabeca * 1.15f + pulso)
                lineTo(raioCabeca * 0.20f, -raioCabeca * 0.82f + pulso)
                close()
            }
            canvas.drawPath(orelhaEsq, paintDetalhe)
            canvas.drawPath(orelhaDir, paintDetalhe)
        }

        // 3. Visor facial escuro
        val paintVisor = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0B0F19") }
        val rectVisor = RectF(
            -raioCabeca * 0.72f, -raioCabeca * 0.30f + pulso,
            raioCabeca * 0.72f, raioCabeca * 0.36f + pulso
        )
        canvas.drawRoundRect(rectVisor, raioCabeca * 0.35f, raioCabeca * 0.35f, paintVisor)

        // 4. Olhos brilhantes espiando (pisca periodicamente)
        val paintOlho = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00E5FF") }
        val piscar = if ((fase % 4.0f) > 3.85f) 0.15f else 1.0f
        val alturaOlho = raioCabeca * 0.20f * piscar
        canvas.drawOval(
            RectF(-raioCabeca * 0.42f, -alturaOlho + pulso, -raioCabeca * 0.14f, alturaOlho + pulso),
            paintOlho
        )
        canvas.drawOval(
            RectF(raioCabeca * 0.14f, -alturaOlho + pulso, raioCabeca * 0.42f, alturaOlho + pulso),
            paintOlho
        )

        canvas.restore()
    }

    /** --------------------------------------------------------------
     *  1. SILHUETA CORPORAL — Geometria base única por um dos 12 tipos
     * -------------------------------------------------------------- */

    private fun desenharSilhuetaCorpo(
        canvas: Canvas,
        r: Float,
        tipo: TiposMascote,
        corPrim: Int,
        corSec: Int
    ) {
        paintCorpo.isAntiAlias = true

        when (tipo) {
            TiposMascote.ROBO -> desenharSilhuetaRobo(canvas, r, corPrim, corSec)
            TiposMascote.GATA -> desenharSilhuetaGata(canvas, r, corPrim, corSec)
            TiposMascote.DRAGAO -> desenharSilhuetaDragoon(canvas, r, corPrim, corSec)
            TiposMascote.ALIEN -> desenharSilhuetaAlien(canvas, r, corPrim, corSec)
            TiposMascote.ASTRONAUTA -> desenharSilhuetaAstronauta(canvas, r, corPrim, corSec)
            TiposMascote.ANJO -> desenharSilhuetaAnjo(canvas, r, corPrim, corSec)
            TiposMascote.NINJA -> desenharSilhuetaNinja(canvas, r, corPrim, corSec)
            TiposMascote.CIBORGUE -> desenharSilhueteCiborgue(canvas, r, corPrim, corSec)
            TiposMascote.FADA -> desenharSilhuetaFada(canvas, r, corPrim, corSec)
            TiposMascote.SAMURAI -> desenharSilhuetaSamurai(canvas, r, corPrim, corSec)
            TiposMascote.DEMONIO -> desenharSilhuetaDemonio(canvas, r, corPrim, corSec)
            TiposMascote.MAGO -> desenharSilhuetaMago(canvas, r, corPrim, corSec)
            else -> desenharSilhuetaPadrao(canvas, r, corPrim)
        }
    }

    private fun desenharSilhuetaRobo(canvas: Canvas, r: Float, corPrim: Int, corSec: Int) {
        // Corpo geométrico angular, painéis laterais, visor hexagonal
        paintCorpo.color = corPrim
        val path = Path().apply {
            // Contorno arredondado angular
            moveTo(-r * 0.8f, -r * 0.6f)
            cubicTo(-r * 0.5f, -r * 0.8f, r * 0.5f, -r * 0.8f, r * 0.8f, -r * 0.6f)
            cubicTo(r * 0.7f, -r * 0.3f, r * 0.7f, r * 0.3f, r * 0.8f, r * 0.6f)
            cubicTo(r * 0.5f, r * 0.8f, -r * 0.5f, r * 0.8f, -r * 0.8f, r * 0.6f)
            close()
        }
        canvas.drawPath(path, paintCorpo)

        // Painéis laterais do robô (retângulos verticalizados)
        paintSec.color = corSec
        paintSec.style = Paint.Style.STROKE
        paintSec.strokeWidth = r * 0.04f
        canvas.drawRect(-r * 0.5f, -r * 0.4f, -r * 0.45f, r * 0.4f, paintSec)
        canvas.drawRect(r * 0.45f, -r * 0.4f, r * 0.5f, r * 0.4f, paintSec)

        // Visor hexagonal central
        paintFill.color = corSec
        val hexPath = Path().apply {
            val cx = 0f
            val cy = 0f
            val rx = r * 0.22f
            val ry = r * 0.28f
            // Hexágono simplificado com 6 linhas
            for (i in 0..5) {
                val angle = (i * 60 - 30) * (3.14159f / 180f)
                val x = cx + rx * cos(angle)
                val y = cy + ry * sin(angle)
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        canvas.drawPath(hexPath, paintFill)
    }

    private fun desenharSilhuetaGata(canvas: Canvas, r: Float, corPrim: Int, corSec: Int) {
        // Corpo alongado, orelhas triangulares integradas na silhueta
        paintCorpo.color = corPrim
        val path = Path().apply {
            // Corpo alongado oval
            moveTo(-r * 0.9f, -r * 0.5f)
            cubicTo(-r * 0.7f, -r * 0.8f, r * 0.7f, -r * 0.8f, r * 0.9f, -r * 0.5f)
            cubicTo(r * 0.7f, r * 0.2f, -r * 0.7f, r * 0.2f, -r * 0.9f, r * 0.5f)
            close()
        }
        canvas.drawPath(path, paintCorpo)

        // Orelhas integradas (pontas que fazem parte do contorno)
        paintLinha.color = corSec
        paintLinha.strokeWidth = r * 0.06f
        // Orelha esquerda
        canvas.drawLine(-r * 0.65f, -r * 0.2f, -r * 0.85f, -r * 0.9f, paintLinha)
        // Orelha direita
        canvas.drawLine(r * 0.65f, -r * 0.2f, r * 0.85f, -r * 0.9f, paintLinha)
    }

    private fun desenharSilhuetaDragoon(canvas: Canvas, r: Float, corPrim: Int, corSec: Int) {
        // Corpo com asas integradas laterais
        paintCorpo.color = corPrim
        val path = Path().apply {
            // Corpo principal alongado
            moveTo(-r * 0.7f, -r * 0.5f)
            cubicTo(-r * 0.3f, -r * 0.8f, r * 0.3f, -r * 0.8f, r * 0.7f, -r * 0.5f)
            cubicTo(r * 0.5f, r * 0.3f, -r * 0.5f, r * 0.3f, -r * 0.7f, r * 0.5f)
            close()
        }
        canvas.drawPath(path, paintCorpo)

        // Asas integradas como parte do contorno superior
        paintSec.color = corSec
        paintSec.style = Paint.Style.STROKE
        paintSec.strokeWidth = r * 0.05f
        // Asa esquerda (extendendo para cima)
        canvas.drawLine(-r * 0.7f, -r * 0.5f, -r * 1.5f, r * 0.2f, paintSec)
        // Asa direita
        canvas.drawLine(r * 0.7f, -r * 0.5f, r * 1.5f, r * 0.2f, paintSec)
    }

    private fun desenharSilhuetaAlien(canvas: Canvas, r: Float, corPrim: Int, corSec: Int) {
        // Corpo oval alongado com aura espacial embutida
        paintCorpo.color = corPrim
        val path = Path().apply {
            moveTo(-r * 0.8f, -r * 0.6f)
            cubicTo(-r * 0.3f, -r * 0.9f, r * 0.3f, -r * 0.9f, r * 0.8f, -r * 0.6f)
            cubicTo(r * 0.5f, r * 0.1f, -r * 0.5f, r * 0.1f, -r * 0.8f, r * 0.6f)
            close()
        }
        canvas.drawPath(path, paintCorpo)

        // Contorno de "campo de força" embutido
        paintSec.color = corSec
        paintSec.style = Paint.Style.STROKE
        paintSec.strokeWidth = r * 0.03f
        canvas.drawOval(RectF(-r * 0.9f, -r * 0.9f, r * 0.9f, r * 0.9f), paintSec)
    }

    private fun desenharSilhuetaAstronauta(canvas: Canvas, r: Float, corPrim: Int, corSec: Int) {
        // Corpo arredondado com contorno de capacete
        paintCorpo.color = corPrim
        val path = Path().apply {
            moveTo(0f, -r * 0.7f)
            cubicTo(r * 0.4f, -r * 1.0f, -r * 0.4f, -r * 1.0f, 0f, -r * 0.7f)
            cubicTo(r * 0.3f, r * 0.5f, -r * 0.3f, r * 0.5f, 0f, r * 0.7f)
            close()
        }
        canvas.drawPath(path, paintCorpo)

        // Contorno do capacete visor
        paintSec.color = corSec
        paintSec.style = Paint.Style.STROKE
        paintSec.strokeWidth = r * 0.05f
        canvas.drawOval(RectF(-r * 0.7f, -r * 0.75f, r * 0.7f, r * 0.75f), paintSec)
    }

    private fun desenharSilhuetaAnjo(canvas: Canvas, r: Float, corPrim: Int, corSec: Int) {
        // Corpo com asas integradas e aura embutida
        paintCorpo.color = corPrim
        val path = Path().apply {
            // Corpo central
            moveTo(-r * 0.6f, -r * 0.5f)
            cubicTo(-r * 0.3f, -r * 0.8f, r * 0.3f, -r * 0.8f, r * 0.6f, -r * 0.5f)
            cubicTo(r * 0.4f, r * 0.1f, -r * 0.4f, r * 0.1f, -r * 0.6f, r * 0.5f)
            close()
        }
        canvas.drawPath(path, paintCorpo)

        // Asas gêmeas integrais (linhas finas saindo do ombro)
        paintSec.color = corSec
        paintSec.strokeWidth = r * 0.04f
        // Asa esquerda acima
        canvas.drawLine(-r * 0.5f, -r * 0.2f, -r * 1.2f, r * 0.6f, paintSec)
        // Asa direita acima
        canvas.drawLine(r * 0.5f, -r * 0.2f, r * 1.2f, r * 0.6f, paintSec)
    }

    private fun desenharSilhuetaNinja(canvas: Canvas, r: Float, corPrim: Int, corSec: Int) {
        // Corpo baixo e alongado, perfil aerodinâmico
        paintCorpo.color = corPrim
        val path = Path().apply {
            moveTo(-r * 0.8f, -r * 0.5f)
            cubicTo(-r * 0.5f, -r * 0.8f, r * 0.5f, -r * 0.8f, r * 0.8f, -r * 0.5f)
            cubicTo(r * 0.6f, r * 0.1f, -r * 0.6f, r * 0.1f, -r * 0.8f, r * 0.5f)
            close()
        }
        canvas.drawPath(path, paintCorpo)

        // Máscara facial embutida (pontudos laterais)
        paintSec.color = corSec
        paintSec.style = Paint.Style.STROKE
        paintSec.strokeWidth = r * 0.05f
        canvas.drawLine(-r * 0.7f, -r * 0.1f, -r * 0.9f, r * 0.15f, paintSec)
        canvas.drawLine(r * 0.7f, -r * 0.1f, r * 0.9f, r * 0.15f, paintSec)
    }

    private fun desenharSilhueteCiborgue(canvas: Canvas, r: Float, corPrim: Int, corSec: Int) {
        // Corpo com painéis mecânicos visíveis
        paintCorpo.color = corPrim
        val path = Path().apply {
            // Corpo principal arredondado com ângulos
            moveTo(-r * 0.75f, -r * 0.55f)
            lineTo(r * 0.75f, -r * 0.55f)
            lineTo(r * 0.7f, r * 0.5f)
            lineTo(-r * 0.7f, r * 0.5f)
            close()
        }
        canvas.drawPath(path, paintCorpo)

        // Painéis laterais destacados
        paintSec.color = corSec
        paintSec.style = Paint.Style.STROKE
        paintSec.strokeWidth = r * 0.03f
        canvas.drawRect(-r * 0.5f, -r * 0.5f, -r * 0.4f, r * 0.5f, paintSec)
        canvas.drawRect(r * 0.4f, -r * 0.5f, r * 0.5f, r * 0.5f, paintSec)

        // Visor frontal circular
        paintFill.color = corSec
        canvas.drawCircle(0f, 0f, r * 0.22f, paintFill)
    }

    private fun desenharSilhuetaFada(canvas: Canvas, r: Float, corPrim: Int, corSec: Int) {
        // Corpo esbelto com aura etérea embutida
        paintCorpo.color = corPrim
        val path = Path().apply {
            moveTo(-r * 0.5f, -r * 0.5f)
            cubicTo(-r * 0.2f, -r * 0.8f, r * 0.2f, -r * 0.8f, r * 0.5f, -r * 0.5f)
            cubicTo(r * 0.3f, r * 0.3f, -r * 0.3f, r * 0.3f, -r * 0.5f, r * 0.5f)
            close()
        }
        canvas.drawPath(path, paintCorpo)

        // Aura circular suave (mesmo dentro do corpo)
        paintSec.color = corSec
        paintSec.style = Paint.Style.STROKE
        paintSec.strokeWidth = r * 0.02f
        canvas.drawOval(RectF(-r * 0.6f, -r * 0.6f, r * 0.6f, r * 0.6f), paintSec)
    }

    private fun desenharSilhuetaSamurai(canvas: Canvas, r: Float, corPrim: Int, corSec: Int) {
        // Corpo com capa fluida embutida e omote (capacete) sugerido
        paintCorpo.color = corPrim
        val path = Path().apply {
            // Corpo com "manto" na parte inferior
            moveTo(-r * 0.7f, -r * 0.6f)
            cubicTo(-r * 0.3f, -r * 1.0f, r * 0.3f, -r * 1.0f, r * 0.7f, -r * 0.6f)
            cubicTo(r * 0.5f, r * 0.5f, -r * 0.5f, r * 0.5f, -r * 0.7f, r * 0.6f)
            close()
        }
        canvas.drawPath(path, paintCorpo)

        // Contorno do omote/capacete na cabeça (ângulo superior)
        paintSec.color = corSec
        paintSec.style = Paint.Style.STROKE
        paintSec.strokeWidth = r * 0.05f
        canvas.drawArc(
            RectF(-r * 0.8f, -r * 0.8f, r * 0.8f, r * 0.8f),
            45f, 270f, false, paintSec
        )
    }

    private fun desenharSilhuetaDemonio(canvas: Canvas, r: Float, corPrim: Int, corSec: Int) {
        // Corpo com cauda embutida e chifres sugeridos
        paintCorpo.color = corPrim
        val path = Path().apply {
            moveTo(-r * 0.7f, -r * 0.5f)
            cubicTo(-r * 0.3f, -r * 0.8f, r * 0.3f, -r * 0.8f, r * 0.7f, -r * 0.5f)
            cubicTo(r * 0.5f, r * 0.2f, -r * 0.5f, r * 0.2f, -r * 0.7f, r * 0.5f)
            close()
        }
        canvas.drawPath(path, paintCorpo)

        // Cauda espiral embutida na parte inferior
        paintSec.color = corSec
        paintSec.style = Paint.Style.STROKE
        paintSec.strokeWidth = r * 0.06f
        val pathCauda = Path().apply {
            moveTo(r * 0.6f, r * 0.1f)
            quadTo(r * 0.8f, r * 0.5f, r * 0.5f, r * 0.8f)
        }
        canvas.drawPath(pathCauda, paintSec)
    }

    private fun desenharSilhuetaMago(canvas: Canvas, r: Float, corPrim: Int, corSec: Int) {
        // Corpo mágico alongado com "cape" embutido e aura pontuda
        paintCorpo.color = corPrim
        val path = Path().apply {
            moveTo(-r * 0.6f, -r * 0.5f)
            cubicTo(-r * 0.2f, -r * 0.8f, r * 0.2f, -r * 0.8f, r * 0.6f, -r * 0.5f)
            cubicTo(r * 0.4f, r * 0.2f, -r * 0.4f, r * 0.2f, -r * 0.6f, r * 0.5f)
            close()
        }
        canvas.drawPath(path, paintCorpo)

        // "Manto" pontudo acima da cabeça
        paintSec.color = corSec
        paintSec.style = Paint.Style.FILL
        canvas.drawOval(
            RectF(-r * 0.7f, -r * 1.1f, r * 0.7f, -r * 0.7f),
            paintSec
        )

        // Anel mágico ao redor do corpo
        paintSec.style = Paint.Style.STROKE
        canvas.drawOval(RectF(-r * 0.9f, -r * 0.9f, r * 0.9f, r * 0.9f), paintSec)
    }

    private fun desenharSilhuetaPadrao(canvas: Canvas, r: Float, corPrim: Int) {
        // Fallback: círculo simples com contorno
        paintCorpo.color = corPrim
        canvas.drawCircle(0f, 0f, r, paintCorpo)
        paintLinha.color = Color.WHITE
        paintLinha.strokeWidth = r * 0.1f
        canvas.drawCircle(0f, 0f, r, paintLinha)
    }

    /** --------------------------------------------------------------
     *  2. APÊNDICES E ACESSÓRIOS DINÂMICOS POR TIPO
     * -------------------------------------------------------------- */

    private fun desenharApendices(canvas: Canvas, r: Float, tipo: TiposMascote, cor: Int, fase: Float) {
        when (tipo) {
            TiposMascote.ANJO, TiposMascote.FADA, TiposMascote.DRAGAO -> desenharAsasEFada(canvas, r, cor, fase)
            TiposMascote.GATA, TiposMascote.DEMONIO -> desenharCaudaGataDemonio(canvas, r, cor, fase)
            TiposMascote.ROBO, TiposMascote.CIBORGUE -> desenharPainelaisRobo(canvas, r, cor, fase)
            TiposMascote.NINJA -> desenharOrelhasNinja(canvas, r, cor, fase)
            TiposMascote.SAMURAI -> desenharCapaSamurai(canvas, r, cor, fase)
            TiposMascote.MAGO -> desenharOrbeMago(canvas, r, cor, fase)
            else -> {}
        }
    }

    private fun desenharAsasEFada(canvas: Canvas, r: Float, cor: Int, fase: Float) {
        paintNeon.color = cor
        paintNeon.strokeWidth = r * 0.04f
        val angulo = fase * 3.5f
        for (lado in listOf(-1f, 1f)) {
            canvas.save()
            canvas.scale(lado, 1f)
            canvas.rotate(angulo)
            // Asa simples como linha/patrulha saindo das costas
            canvas.drawLine(0f, -r * 0.3f, lado * r * 1.5f, r * 0.3f, paintNeon)
            canvas.restore()
        }
    }

    private fun desenharCaudaGataDemonio(canvas: Canvas, r: Float, cor: Int, fase: Float) {
        paintNeon.color = cor
        paintNeon.strokeWidth = r * 0.08f
        val path = Path().apply {
            val t = fase * 4.0f
            moveTo(0f, r * 0.6f)
            quadTo(sin(t) * r * 0.7f, r * 1.2f, cos(t) * r * 0.9f, r * 0.8f)
        }
        canvas.drawPath(path, paintNeon)
    }

    private fun desenharPainelaisRobo(canvas: Canvas, r: Float, cor: Int, fase: Float) {
        paintNeon.color = cor
        paintNeon.strokeWidth = r * 0.03f
        // Painéis laterais que "piscam" com a fase
        val fases = intArrayOf(0, 45, 90, 135)
        for (f in fases) {
            val angRad = (f + fase * 10) * (3.14159f / 180f)
            val dx = cos(angRad) * r * 0.5f
            val dy = sin(angRad) * r * 0.5f
            canvas.drawLine(-dx, -dy, dx, dy, paintNeon)
        }
    }

    private fun desenharOrelhasNinja(canvas: Canvas, r: Float, cor: Int, fase: Float) {
        paintNeon.color = cor
        paintNeon.strokeWidth = r * 0.05f
        val angulo = fase * 2f
        for (lado in listOf(-1f, 1f)) {
            canvas.save()
            canvas.scale(lado, 1f)
            canvas.rotate(angulo)
            canvas.drawLine(0f, -r * 0.3f, lado * r * 0.8f, -r * 1.0f, paintNeon)
            canvas.restore()
        }
    }

    private fun desenharCapaSamurai(canvas: Canvas, r: Float, cor: Int, fase: Float) {
        paintNeon.color = cor
        paintNeon.strokeWidth = r * 0.05f
        // Capa fluindo para trás
        val path = Path().apply {
            moveTo(0f, -r * 0.5f)
            quadTo(sin(fase * 2f) * r * 0.8f, -r * 1.2f, cos(fase * 2f) * r * 0.6f, -r * 0.8f)
        }
        canvas.drawPath(path, paintNeon)
    }

    private fun desenharOrbeMago(canvas: Canvas, r: Float, cor: Int, fase: Float) {
        paintNeon.color = cor
        paintNeon.strokeWidth = 6f
        val angulo = fase * 2.5f
        val ox = cos(angulo) * r * 0.9f
        val oy = sin(angulo) * r * 0.9f
        canvas.drawCircle(ox, oy, 12f, paintNeon)
    }

    /** --------------------------------------------------------------
     *  3. ROSTO REATIVO + LIP-SYNC + OLHAR EM TEMPO REAL
     * -------------------------------------------------------------- */

    private fun desenharFaceReativa(
        canvas: Canvas,
        r: Float,
        tipo: TiposMascote,
        feminino: Boolean,
        corNeon: Int,
        olharX: Float,
        olharY: Float,
        pulsoAudio: Float
    ) {
        // --- Olhar que segue o ponto (normalizado -1..1) ---
        paintLinha.color = Color.WHITE
        paintLinha.strokeWidth = r * 0.02f

        // Ponto central do olho (posições relativas ao corpo)
        val olhoEsqX = -r * 0.28f
        val olhoDirX = r * 0.28f
        val olhoY = -r * 0.1f

        // Aplicar offset de olhar
        val olhoEsqXOffset = olhoEsqX + (olharX * r * 0.08f)
        val olhoDirXOffset = olhoDirX + (olharX * r * 0.08f)
        val olhoEsqYOffset = olhoY + (olharY * r * 0.05f)
        val olhoDirYOffset = olhoY + (olharY * r * 0.05f)

        // Esferas dos olhos (brancas)
        paintFill.color = Color.WHITE
        canvas.drawCircle(olhoEsqXOffset, olhoEsqYOffset, r * 0.14f, paintFill)
        canvas.drawCircle(olhoDirXOffset, olhoDirYOffset, r * 0.14f, paintFill)

        // Pupilas (seguem o olhar com pequeno atraso suave)
        paintFill.color = when (tipo) {
            TiposMascote.ROBO, TiposMascote.CIBORGUE -> Color.parseColor("#00FFFF")
            TiposMascote.GATA, TiposMascote.FADA -> Color.parseColor("#FF6B6B")
            TiposMascote.DRAGAO, TiposMascote.DEMONIO -> Color.parseColor("#FFD166")
            TiposMascote.NINJA -> Color.parseColor("#7C4DFF")
            TiposMascote.SAMURAI -> Color.parseColor("#FFAB00")
            TiposMascote.ALIEN, TiposMascote.ASTRONAUTA -> Color.parseColor("#00E5FF")
            TiposMascote.ANJO, TiposMascote.MAGO -> Color.parseColor("#FFF59D")
            else -> Color.parseColor("#333333")
        }
        canvas.drawCircle(olhoEsqXOffset, olhoEsqYOffset, r * 0.09f, paintFill)
        canvas.drawCircle(olhoDirXOffset, olhoDirYOffset, r * 0.09f, paintFill)

        // --- Lip-Sync (boca pulsando com áudio) ---
        val abertura = (pulsoAudio - 1.0f).coerceIn(-0.2f, 0.3f) * r * 0.4f
        paintNeon.color = corNeon
        if (abertura > 0f) {
            canvas.drawArc(
                RectF(olhoEsqXOffset - r * 0.1f, olhoEsqYOffset + r * 0.1f,
                      olhoDirXOffset + r * 0.1f, olhoEsqYOffset + r * 0.4f + abertura),
                -45f, 90f, false, paintNeon
            )
        } else {
            // Boca fechada discreta
            canvas.drawLine(
                olhoEsqXOffset - r * 0.05f, olhoEsqYOffset + r * 0.05f,
                olhoDirXOffset + r * 0.05f, olhoEsqYOffset + r * 0.05f,
                paintNeon
            )
        }

        // --- Bochechas (apenas feminino) ---
        if (tipo == TiposMascote.GATA || tipo == TiposMascote.FADA || tipo == TiposMascote.ANJO) {
            paintFill.color = corNeon
            canvas.drawCircle(olhoEsqXOffset - r * 0.25f, olhoEsqYOffset + r * 0.2f, r * 0.07f, paintFill)
            canvas.drawCircle(olhoDirXOffset - r * 0.25f, olhoDirYOffset + r * 0.2f, r * 0.07f, paintFill)
        }

        // --- Bigode (apenas masculino) ---
        paintLinha.color = corNeon
        paintLinha.strokeWidth = r * 0.02f
        // ... bigode simplificado
    }

    /** --------------------------------------------------------------
     *  4. EFEITO MODO SECRETO ULTRA
     * -------------------------------------------------------------- */

    private fun desenharEfeitoUltraSecreto(canvas: Canvas, r: Float, fase: Float) {
        // Distorção espacial + partículas orbitais + mudança de escala
        paintNeon.color = Color.parseColor("#FFD700")
        paintNeon.strokeWidth = 3f

        // Anéis orbitais giratórios
        for (i in 0 until 3) {
            val ang = fase * 1.5f + (i * 2.09f)
            val cx = cos(ang) * r * 1.2f
            val cy = sin(ang) * r * 1.2f
            canvas.drawCircle(cx, cy, 8f, paintNeon)
        }

        // Pulsação de escala síncrona
        val escala = 1.0f + sin(fase * 3.0f) * 0.1f
        // Nota: a escala é aplicada pelo chamador (MascotAvatarView)
    }

    /** --------------------------------------------------------------
     *  5. CORPO COMPLETO FX — cabeça, braços, pernas, núcleo de energia,
     *     crista, aura interna e faíscas orbitais.
     *  Movimento sincronizado com `fase` (radianos, 0..2π).
     * -------------------------------------------------------------- */

    private fun desenharCorpoCompletoFX(
        canvas: Canvas,
        r: Float,
        corPrim: Int,
        corSec: Int,
        fase: Float
    ) {
        // Misturador de alpha local (cor + alfa 0-255)
        fun comAlfa(cor: Int, alfa: Int) =
            Color.argb(alfa, Color.red(cor), Color.green(cor), Color.blue(cor))

        // ---------- 1. AURA INTERNA removida (contorno limpo) ----------

        // ---------- 2. BRAÇOS ANIMADOS (balanço opósito sinusoidal) ----------
        val swing = sin(fase * 2.3f) * 0.72f
        val swingInv = sin(fase * 2.3f + Math.PI.toFloat()) * 0.72f
        val armW = r * 0.21f
        val armH = r * 0.72f

        // Braço esquerdo
        canvas.save()
        canvas.translate(-r * 0.74f, -r * 0.10f)
        canvas.rotate(Math.toDegrees(swing.toDouble()).toFloat())
        paintSec.color = comAlfa(corSec, 235)
        paintSec.style = Paint.Style.FILL
        canvas.drawRoundRect(RectF(-armW / 2f, 0f, armW / 2f, armH), armW / 2f, armW / 2f, paintSec)
        paintNeon.color = comAlfa(corPrim, 180)
        paintNeon.strokeWidth = r * 0.03f
        paintNeon.style = Paint.Style.STROKE
        canvas.drawRoundRect(RectF(-armW / 2f, 0f, armW / 2f, armH), armW / 2f, armW / 2f, paintNeon)
        // Mão / orbe de energia no fim do braço
        paintFill.color = comAlfa(corPrim, 255)
        canvas.drawCircle(0f, armH, armW * 0.52f, paintFill)
        paintFill.color = comAlfa(Color.WHITE, 170)
        canvas.drawCircle(0f, armH, armW * 0.28f, paintFill)
        canvas.restore()

        // Braço direito (espelho)
        canvas.save()
        canvas.translate(r * 0.74f, -r * 0.10f)
        canvas.rotate(Math.toDegrees(swingInv.toDouble()).toFloat())
        paintSec.color = comAlfa(corSec, 235)
        canvas.drawRoundRect(RectF(-armW / 2f, 0f, armW / 2f, armH), armW / 2f, armW / 2f, paintSec)
        paintNeon.color = comAlfa(corPrim, 180)
        paintNeon.strokeWidth = r * 0.03f
        paintNeon.style = Paint.Style.STROKE
        canvas.drawRoundRect(RectF(-armW / 2f, 0f, armW / 2f, armH), armW / 2f, armW / 2f, paintNeon)
        paintFill.color = comAlfa(corPrim, 255)
        canvas.drawCircle(0f, armH, armW * 0.52f, paintFill)
        paintFill.color = comAlfa(Color.WHITE, 170)
        canvas.drawCircle(0f, armH, armW * 0.28f, paintFill)
        canvas.restore()

        // ---------- 3. PERNAS ANIMADAS (ciclo de caminhada) ----------
        val legSwing = sin(fase * 2.9f) * 0.55f
        val legSwingInv = sin(fase * 2.9f + Math.PI.toFloat()) * 0.55f
        val legW = r * 0.22f
        val legH = r * 0.78f

        // Perna esquerda
        canvas.save()
        canvas.translate(-r * 0.30f, r * 0.62f)
        canvas.rotate(Math.toDegrees(legSwing.toDouble()).toFloat())
        paintSec.color = comAlfa(corSec, 230)
        canvas.drawRoundRect(RectF(-legW / 2f, 0f, legW / 2f, legH), legW / 2f, legW / 2f, paintSec)
        // Botas / pés energizados
        paintFill.color = comAlfa(corPrim, 240)
        canvas.drawOval(RectF(-legW, legH * 0.78f, legW, legH * 1.05f), paintFill)
        canvas.restore()

        // Perna direita (espelho, fase oposta)
        canvas.save()
        canvas.translate(r * 0.30f, r * 0.62f)
        canvas.rotate(Math.toDegrees(legSwingInv.toDouble()).toFloat())
        paintSec.color = comAlfa(corSec, 230)
        canvas.drawRoundRect(RectF(-legW / 2f, 0f, legW / 2f, legH), legW / 2f, legW / 2f, paintSec)
        paintFill.color = comAlfa(corPrim, 240)
        canvas.drawOval(RectF(-legW, legH * 0.78f, legW, legH * 1.05f), paintFill)
        canvas.restore()

        // ---------- 4. NÚCLEO DE ENERGIA NO PEITO (pulsa forte) ----------
        val pulso = 1f + sin(fase * 3.2f) * 0.22f
        val coreR = r * 0.20f * pulso
        val core = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                0f, r * 0.33f, coreR * 2.1f,
                intArrayOf(
                    Color.argb(255, 255, 255, 255),
                    comAlfa(corPrim, 240),
                    comAlfa(corPrim, 120),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.35f, 0.65f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(0f, r * 0.33f, coreR * 2.1f, core)
        core.shader = null
        // Anel fino ao redor do núcleo (gira com a fase)
        paintNeon.color = comAlfa(Color.WHITE, 200)
        paintNeon.strokeWidth = r * 0.022f
        paintNeon.style = Paint.Style.STROKE
        canvas.drawCircle(0f, r * 0.33f, coreR * 1.25f, paintNeon)

        // ---------- 5. CRISTA / MOICANO DE ENERGIA NO TOPO (balança orgânico) ----------
        val crestSway = sin(fase * 1.1f) * r * 0.035f
        val crest = Path().apply {
            moveTo(-r * 0.16f + crestSway, -r * 0.70f)
            lineTo(crestSway, -r * 1.18f)
            lineTo(r * 0.16f + crestSway, -r * 0.70f)
            close()
        }
        val crestPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, -r * 1.2f, 0f, -r * 0.65f,
                intArrayOf(Color.argb(255, 255, 255, 255), comAlfa(corPrim, 235), comAlfa(corPrim, 60)),
                floatArrayOf(0f, 0.35f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(crest, crestPaint)
        crestPaint.shader = null

        // ---------- 6. ESTRELAS DE FAÍSCA ORBITANDO removidas (sem elementos soltos em volta) ----------

        // ---------- 7. REFLEXO VARRENDO A CABEÇA (brilho móvel) ----------
        val sweepX = sin(fase * 0.65f) * r * 0.4f
        paintNeon.color = Color.argb(150, 255, 255, 255)
        paintNeon.strokeWidth = r * 0.045f
        paintNeon.strokeCap = Paint.Cap.ROUND
        canvas.drawLine(
            -r * 0.30f + sweepX, -r * 0.56f,
            r * 0.30f + sweepX, -r * 0.56f,
            paintNeon
        )

        // ---------- 8. SOMBRA SUAVE ANCORADA EM CIMA ----------
        // Feixe de luz vindo de cima (rim lighting)
        val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, -r * 0.8f, 0f, r * 0.8f,
                intArrayOf(
                    Color.argb(110, 255, 255, 255),
                    Color.TRANSPARENT,
                    Color.argb(70, 0, 0, 0)
                ),
                floatArrayOf(0f, 0.42f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        // Path de recorte circular (mantém o feixe dentro do corpo)
        val rimClip = Path().apply {
            addCircle(0f, 0f, r * 0.95f, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(rimClip)
        canvas.drawRect(-r, -r, r, r, rim)
        canvas.restore()
        rim.shader = null
    }

    /** Estrela de 4 pontas para as faíscas orbitais (desenhada pequena). */
    private fun starPath2(raio: Float): Path {
        val path = Path()
        for (i in 0 until 8) {
            val ang = Math.PI * i / 4.0
            val rad = if (i % 2 == 0) raio else raio * 0.38f
            val x = (cos(ang) * rad).toFloat()
            val y = (sin(ang) * rad).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return path
    }
}