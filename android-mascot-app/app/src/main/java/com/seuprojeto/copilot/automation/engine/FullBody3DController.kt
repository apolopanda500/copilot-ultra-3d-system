/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System - FullBody3DController (v3.0)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 *
 * Controlador de pose corporal completo. Substui o antigo MascotPose simples
 * por um esqueleto articulado com respiração, equilíbrio, gestos das mãos/pernas
 * e micro-movimentos contínuos de idle.
 *
 * Integração:
 * - Usado pelo FullBodyFilamentView.kt para animar modelos .glb via Google Filament
 * - Atualizado a cada frame (≈60fps) pelo Chamreographer
 * - Estados: respiração, balanço de braços, flexão de joelhos, inclinação da cabeça,
 *   flutuação vertical e gesto de fala
 */
package com.seuprojeto.copilot.automation.engine

import kotlin.math.cos
import kotlin.math.sin

data class FullBodyPoseState(
    /** Fase da respiração torácica (-0.035f a +0.035f), ciclo ~16 respirações/min. */
    var respiracaoTorax: Float = 0f,
    /** Balanço do braço esquerdo em graus (-28f a +28f) ao caminhar. */
    var balancoBracoEsq: Float = 0f,
    /** Balanço do braço direito em graus (-28f a +28f) ao caminhar. */
    var balancoBracoDir: Float = 0f,
    /** Flexão dos joelhos em graus (0f a 15f) ao andar ou postura relaxada. */
    var flexaoJoelhos: Float = 0f,
    /** Inclinação da cabeça no eixo X (pitch) em graus (-25f a +25f). */
    var inclinacaoCabecaX: Float = 0f,
    /** Inclinação da cabeça no eixo Y (yaw) em graus (-25f a +25f). */
    var inclinacaoCabecaY: Float = 0f,
    /** Flutuação vertical geral do corpo em pixels (offset de renderização). */
    var flutuacaoVertical: Float = 0f
)

/**
 * Controlador de pose corporal completo. Substui o antigo MascotPose simples
 * por um esqueleto articulado com respiração, equilíbrio, gestos das mãos/pernas
 * e micro-movimentos contínuos de idle.
 *
 * Integração:
 * - Usado pelo FullBodyFilamentView.kt para animar modelos .glb via Google Filament
 * - Atualizado a cada frame (≈60fps) pelo Chamreographer
 * - Estados: respiração, balanço de braços, flexão de joelhos, inclinação da cabeça,
 *   flutuação vertical e gesto de fala
 */
class FullBody3DController {

    /** Estado físico atual do corpo — exposto para leitura pelo Filament view. */
    val pose = FullBodyPoseState()
    private var tempo = 0f

    /** Atualiza todos os parâmetros de pose a cada frame (deltaTime em segundos). */
    fun atualizarCorpoCompleto(deltaTime: Float, emMovimento: Boolean, falando: Boolean) {
        tempo += deltaTime

        // ── 1. Ciclo biológico simulado de respiração (aprox. 16 respirações/min)
        // sin(1.7f * t) completa um ciclo a cada ~3.7s → ~16 rpm
        pose.respiracaoTorax = sin(tempo * 1.7f) * 0.035f

        // ── 2. Flutuação gravitacional suave (pacote de "leveza")
        // Oscila a ±12px com período ~2.8s, dando sensação de "flutuar" levemente
        pose.flutuacaoVertical = sin(tempo * 2.2f) * 12f

        // ── 3. Articulação corporal conforme estado de movimento
        if (emMovimento) {
            // Modo caminhada/transição: braços balançam opositamente, joelhos flexionam
            pose.balancoBracoEsq = sin(tempo * 6f) * 28f
            pose.balancoBracoDir = -sin(tempo * 6f) * 28f
            // Joelhos flexionam/estendem com onda de mesma frequência
            pose.flexaoJoelhos = (cos(tempo * 6f) * 15f).coerceAtLeast(0f)
        } else {
            // Modo parado (idle): micro-gestos sutis, mais suaves
            // Gesto de "enquanto fala": leve oscilação nos braços
            val gestoFala = if (falando) sin(tempo * 9f) * 14f else 0f
            pose.balancoBracoEsq = sin(tempo * 1.5f) * 4f + gestoFala
            pose.balancoBracoDir = -sin(tempo * 1.5f) * 4f - gestoFala
            // Micro-balanço de joelhos quando parado
            pose.flexaoJoelhos = sin(tempo * 1.7f) * 3f
        }
    }
}