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

import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.math.Scale

/**
 * Pose do mascote desenhado em Canvas (2D).
 *
 * Substitui o ModelNode do SceneView mantendo a MESMA interface usada pelos
 * controladores (rotation/scale/playAnimation) - assim presenca, arrasto e
 * desbloqueio secreto continuam funcionando sem depender do Filament.
 */
class MascotPose {

    var rotation: Rotation = Rotation(0f, 0f, 0f)
    var scale: Scale = Scale(1f, 1f, 1f)
    var position: Position = Position(0f, 0f, 0f)

    /** Nome do clip "logico" pedido (Idle/Walk/Run/Talk...) - usado pela view. */
    var currentClip: String = "Idle"
        private set

    fun playAnimation(name: String, speed: Float = 1f, loop: Boolean = true) {
        currentClip = name
    }

    fun playAnimation(index: Int, speed: Float = 1f, loop: Boolean = true) {
        currentClip = if (index == 0) "Idle" else "Walk"
    }
}
