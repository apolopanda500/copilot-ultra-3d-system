/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Guarda-roupa / Classes RPG)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 */

package com.seuprojeto.copilot

/**
 * CLASSES RPG do mascote — cada classe tem cor própria e um emblema desenhado no peito.
 * As escolhas ficam persistidas em CopilotSettings.classe.
 */
enum class MascotClass(val id: String, val rotulo: String, val cor: Int, val emblema: String) {
    GUERREIRO("guerreiro", "Guerreiro", 0xFFEF4444.toInt(), "⚔"),
    ARCANO("arcano", "Arcano", 0xFF8B5CF6.toInt(), "✦"),
    SOMBRA("sombra", "Sombra", 0xFF334155.toInt(), "☾"),
    GUARDIÃO("guardiao", "Guardião", 0xFF3B82F6.toInt(), "🛡"),
    CACADOR("cacador", "Caçador", 0xFF22C55E.toInt(), "🏹"),
    MEDICO("medico", "Médico", 0xFF10B981.toInt(), "⚕"),
    ENGENHEIRO("engenheiro", "Engenheiro", 0xFFF59E0B.toInt(), "⚙"),
    BERSERKER("berserker", "Berserker", 0xFFDC2626.toInt(), "🔥"),
    PALADINO("paladino", "Paladino", 0xFFEAB308.toInt(), "☀"),
    ASSASSINO("assassino", "Assassino", 0xFF1F2937.toInt(), "🗡")
}

object MascotWardrobe {
    fun byId(id: String?): MascotClass =
        MascotClass.values().firstOrNull { it.id == id } ?: MascotClass.GUERREIRO
}
