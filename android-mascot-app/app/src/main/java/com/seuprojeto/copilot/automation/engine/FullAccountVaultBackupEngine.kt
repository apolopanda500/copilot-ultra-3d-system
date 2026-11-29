package com.seuprojeto.copilot.automation.engine

import android.content.Context
import android.util.Base64
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object FullAccountVaultBackupEngine {

    private val PREFS_PARA_SALVAR = listOf(
        "copilot_prefs", "copilot_free_models_2026", "copilot_anchor_prefs", "copilot_bots_vault_v12"
    )

    fun exportarBackupCompletoConta(context: Context): String {
        return try {
            val root = JSONObject()
            root.put("versao_vault", "12.2")
            root.put("data_exportacao", BrazilianTemporalChronosEngine.obterSnapshotTemporalAtual().dataHoraFormatada)

            val prefsObj = JSONObject()
            for (nome in PREFS_PARA_SALVAR) {
                val sp = context.getSharedPreferences(nome, Context.MODE_PRIVATE)
                val mapObj = JSONObject()
                for ((k, v) in sp.all) {
                    if (k.startsWith("key_")) continue
                    mapObj.put(k, JSONObject().apply { put("tipo", v?.javaClass?.simpleName ?: "String"); put("valor", v.toString()) })
                }
                prefsObj.put(nome, mapObj)
            }
            root.put("preferencias_e_rpg", prefsObj)

            val arqSessoes = File(context.filesDir, "terminal_sessions_persist.json")
            if (arqSessoes.exists()) root.put("sessoes_terminal", arqSessoes.readText(Charsets.UTF_8))

            val ws = File(context.filesDir, "copilot_workspace")
            val arquivosArr = JSONArray()
            if (ws.exists()) {
                ws.walkTopDown().filter { it.isFile && !it.path.contains(".lixeira") && it.length() <= 512_000L }.forEach { f ->
                    val rel = f.relativeTo(ws).path.replace("\\", "/")
                    arquivosArr.put(JSONObject().apply { put("caminho", rel); put("conteudo_b64", Base64.encodeToString(f.readBytes(), Base64.NO_WRAP)) })
                }
            }
            root.put("workspace_arquivos", arquivosArr)

            val bytes = root.toString(2).toByteArray(Charsets.UTF_8)
            val nome = "Copilot_Conta_Completa_${System.currentTimeMillis() / 1000}.copilotvault.json"
            val pasta = File(context.filesDir, "copilot_vault_backups").apply { mkdirs() }
            val dest = File(pasta, nome)
            dest.writeBytes(bytes)

            if (dest.exists() && dest.length() > 0) {
                CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Backup Completo Salvo", dest.absolutePath)
                "Conta, XP/Nivel, Mascote, Sessoes e ${arquivosArr.length()} arquivo(s) salvos em:\n${dest.absolutePath}"
            } else "Falha ao gravar backup."
        } catch (e: Exception) { "Erro ao gerar backup: ${e.message}" }
    }

    fun restaurarBackupCompletoConta(context: Context, caminhoOuNomeArquivo: String): String {
        val arquivo = OmniFileUniverseEngine.localizarArquivoGlobal(context, caminhoOuNomeArquivo)
            ?: return "Arquivo de backup '$caminhoOuNomeArquivo' nao encontrado. Anexe pelo botao 📎."

        return try {
            val root = JSONObject(arquivo.readText(Charsets.UTF_8))
            if (!root.has("preferencias_e_rpg")) return "O arquivo selecionado nao e um cofre valido do Copilot."

            val prefsObj = root.getJSONObject("preferencias_e_rpg")
            val keysPrefs = prefsObj.keys()
            while (keysPrefs.hasNext()) {
                val nome = keysPrefs.next()
                val editor = context.getSharedPreferences(nome, Context.MODE_PRIVATE).edit()
                val itens = prefsObj.getJSONObject(nome)
                val keysItem = itens.keys()
                while (keysItem.hasNext()) {
                    val k = keysItem.next()
                    val entry = itens.getJSONObject(k)
                    when (entry.optString("tipo", "String")) {
                        "Boolean" -> editor.putBoolean(k, entry.optString("valor").toBoolean())
                        "Int", "Integer" -> entry.optString("valor").toIntOrNull()?.let { editor.putInt(k, it) }
                        "Long" -> entry.optString("valor").toLongOrNull()?.let { editor.putLong(k, it) }
                        "Float" -> entry.optString("valor").toFloatOrNull()?.let { editor.putFloat(k, it) }
                        else -> editor.putString(k, entry.optString("valor"))
                    }
                }
                editor.apply()
            }

            if (root.has("sessoes_terminal")) {
                File(context.filesDir, "terminal_sessions_persist.json").writeText(root.getString("sessoes_terminal"), Charsets.UTF_8)
                try { PersistentTerminalDaemon.carregarEstadoSessoesDoDisco(context) } catch (_: Exception) {}
            }

            val ws = File(context.filesDir, "copilot_workspace").apply { mkdirs() }
            val wsCanon = ws.canonicalPath
            val arr = root.optJSONArray("workspace_arquivos") ?: JSONArray()
            var restaurados = 0
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val rel = item.optString("caminho").trimStart('/')
                val b64 = item.optString("conteudo_b64")
                if (rel.isEmpty() || b64.isEmpty()) continue
                val dest = File(ws, rel)
                if (!dest.canonicalPath.startsWith(wsCanon)) continue
                dest.parentFile?.mkdirs(); dest.writeBytes(Base64.decode(b64, Base64.DEFAULT)); restaurados++
            }

            CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Conta Restaurada", "$restaurados arquivo(s)")
            "Restauracao concluida! XP/Nivel, Mascote, Configuracoes, Sessoes + $restaurados arquivo(s) recuperados."
        } catch (e: Exception) { "Falha ao restaurar backup: ${e.message}" }
    }
}
