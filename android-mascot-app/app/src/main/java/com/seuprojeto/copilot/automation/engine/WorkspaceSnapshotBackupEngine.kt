package com.seuprojeto.copilot.automation.engine

import android.content.Context
import org.json.JSONObject
import java.io.File

/** Snapshots atômicos do estado do app (sem chaves privadas em claro). */
object WorkspaceSnapshotBackupEngine {

    fun criarSnapshotCompleto(context: Context): String {
        return try {
            val backupDir = File(context.filesDir, "copilot_backups").apply { mkdirs() }
            val horaBr = runCatching {
                BrazilianTemporalChronosEngine.obterSnapshotTemporalAtual().dataHoraFormatada
            }.getOrDefault("horário indisponível")
            val nomeArq = "snapshot_${System.currentTimeMillis()}.json"
            val destino = File(backupDir, nomeArq)

            val sp = context.getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE)
            val dumpPrefs = JSONObject()
            for ((k, v) in sp.all) {
                if (!k.startsWith("byok_")) {
                    dumpPrefs.put(k, v?.toString() ?: "")
                }
            }

            val raiz = JSONObject()
                .put("versao", "13.0.0")
                .put("criado_em_br", horaBr)
                .put("configuracoes", dumpPrefs)

            destino.writeText(raiz.toString(2), Charsets.UTF_8)

            val todos = backupDir.listFiles()?.sortedByDescending { it.lastModified() }.orEmpty()
            todos.drop(5).forEach { it.delete() }

            "💾 Snapshot atômico salvo: $nomeArq (${destino.length()} bytes) às $horaBr."
        } catch (e: Exception) {
            "⚠️ Falha ao criar snapshot: ${e.message}"
        }
    }

    fun restaurarUltimoSnapshot(context: Context): String {
        return try {
            val backupDir = File(context.filesDir, "copilot_backups")
            val ultimo = backupDir.listFiles()?.maxByOrNull { it.lastModified() }
                ?: return "Nenhum snapshot disponível para restaurar."

            val raiz = JSONObject(ultimo.readText(Charsets.UTF_8))
            val cfg = raiz.optJSONObject("configuracoes") ?: return "Snapshot sem configurações."
            val ed = context.getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE).edit()

            val keys = cfg.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val raw = cfg.optString(k)
                when {
                    raw == "true" || raw == "false" -> ed.putBoolean(k, raw.toBoolean())
                    raw.toIntOrNull() != null -> ed.putInt(k, raw.toInt())
                    raw.toFloatOrNull() != null && raw.contains(".") -> ed.putFloat(k, raw.toFloat())
                    else -> ed.putString(k, raw)
                }
            }
            ed.apply()
            "♻️ Snapshot '${ultimo.name}' restaurado com sucesso!"
        } catch (e: Exception) {
            "⚠️ Erro ao restaurar snapshot: ${e.message}"
        }
    }
}
