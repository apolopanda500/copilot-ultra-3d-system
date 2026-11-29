package com.seuprojeto.copilot.automation.engine

import android.content.Context
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ResumoSessaoSalva(val nome: String, val dataHora: String, val totalAbas: Int, val resumoPreview: String)

/** TerminalSessionVault: salvar/restaurar sessoes completas multi-aba + workspace. */
object TerminalSessionVault {

    private fun pasta(context: Context): File = File(context.filesDir, "copilot_saved_sessions").apply { mkdirs() }

    // Snapshot atualizado pela MainActivity na thread da UI; o agente le da thread de IO.
    @Volatile private var snapshotAbas: List<Pair<Int, String>> = listOf(1 to "Principal")
    @Volatile private var snapshotAbaAtiva: Int = 1
    @Volatile private var snapshotLogs: Map<Int, String> = emptyMap()
    @Volatile var restauradorUi: ((id: Int, titulo: String, conteudoLog: String, isAtiva: Boolean) -> Unit)? = null

    /** Chamado pela UI sempre que abas/logs mudam, para que /session capture o estado real. */
    fun registrarEstadoAbas(abas: List<Pair<Int, String>>, abaAtivaId: Int, logs: Map<Int, String> = emptyMap()) {
        snapshotAbas = abas.toList()
        snapshotAbaAtiva = abaAtivaId.coerceAtLeast(1)
        snapshotLogs = logs.toMap()
    }

    /** Salva usando o estado capturado da UI (sem tocar na UI da thread de IO). */
    fun salvarSessaoComEstadoAtual(context: Context, nomeSessaoRaw: String): Result<String> =
        salvarSessaoCompleta(context, nomeSessaoRaw, snapshotAbas, snapshotAbaAtiva)

    /** Restaura e delega a recriacao das abas ao callback registrado pela MainActivity. */
    fun restaurarSessaoComUi(context: Context, nomeSessaoRaw: String): Result<String> =
        restaurarSessaoSalva(context, nomeSessaoRaw) { id, titulo, log, ativa ->
            try { restauradorUi?.invoke(id, titulo, log, ativa) } catch (_: Exception) {}
        }

    fun salvarSessaoCompleta(
        context: Context, nomeSessaoRaw: String, abasAtuais: List<Pair<Int, String>>, abaAtivaId: Int
    ): Result<String> = try {
        val nomeLimpo = nomeSessaoRaw.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_").take(32)
            .ifEmpty { "trabalho_" + SimpleDateFormat("ddMM_HHmm", Locale.US).format(Date()) }
        val arrAbas = JSONArray()
        for ((id, titulo) in abasAtuais) {
            arrAbas.put(JSONObject().apply {
                val logReal = snapshotLogs[id] ?: PersistentTerminalDaemon.obterLogAba(context, id)
                put("id", id); put("titulo", titulo); put("log", logReal.takeLast(18_000))
            })
        }
        val workspace = File(context.filesDir, "copilot_workspace")
        val arquivosAtivos = if (workspace.exists()) workspace.walkTopDown().filter { it.isFile && !it.name.endsWith(".bak") }.map { it.relativeTo(workspace).path }.take(30).toList() else emptyList()
        val dataBr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")).format(Date())
        val pacote = JSONObject().apply {
            put("nome", nomeLimpo); put("data_hora", dataBr); put("aba_ativa_id", abaAtivaId); put("abas", arrAbas); put("arquivos_workspace", JSONArray(arquivosAtivos))
        }
        File(pasta(context), "$nomeLimpo.json").writeText(pacote.toString(), Charsets.UTF_8)
        pasta(context).listFiles()?.sortedByDescending { it.lastModified() }?.drop(15)?.forEach { it.delete() }
        CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Sessao Salva", "Trabalho '$nomeLimpo' (${abasAtuais.size} aba).")
        Result.success("Sessao '$nomeLimpo' salva ($dataBr) ${abasAtuais.size} aba(s). /session load $nomeLimpo")
    } catch (e: Exception) { Result.failure(e) }

    fun restaurarSessaoSalva(
        context: Context, nomeSessaoRaw: String, onRecriarAbaNaUi: (id: Int, titulo: String, conteudoLog: String, isAtiva: Boolean) -> Unit
    ): Result<String> {
        return try {
            val nomeBusca = nomeSessaoRaw.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val dir = pasta(context)
            val arquivo = if (nomeBusca.isBlank()) dir.listFiles()?.maxByOrNull { it.lastModified() }
            else File(dir, "$nomeBusca.json").takeIf { it.exists() } ?: dir.listFiles()?.firstOrNull { it.nameWithoutExtension.contains(nomeBusca, true) }
            if (arquivo == null || !arquivo.exists()) return Result.failure(Exception("Nenhuma sessao salva${if (nomeBusca.isNotBlank()) " '$nomeBusca'" else ""}."))
        val json = JSONObject(arquivo.readText(Charsets.UTF_8)); val nomeReal = json.getString("nome"); val dataSalva = json.optString("data_hora"); val abaAtivaId = json.optInt("aba_ativa_id", 1); val arr = json.getJSONArray("abas")
        for (i in 0 until arr.length()) {
            val item = arr.getJSONObject(i); val id = item.getInt("id"); val titulo = item.getString("titulo")
            val log = item.optString("log") + "\n[Sessao '$nomeReal' restaurada de $dataSalva - pronta para continuar]\n"
            onRecriarAbaNaUi(id, titulo, log, id == abaAtivaId)
        }
        CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Sessao Restaurada", "Retomando '$nomeReal'.")
        Result.success("Sessao '$nomeReal' restaurada ($dataSalva). Continue de onde parou!")
    } catch (e: Exception) { Result.failure(e) }
    }

    fun listarSessoesDisponiveis(context: Context): String {
        val arquivos = pasta(context).listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList()
        if (arquivos.isEmpty()) return "Nenhuma sessao salva. Use: /session save meu_projeto"
        return arquivos.joinToString("\n") { f ->
            try { val j = JSONObject(f.readText(Charsets.UTF_8)); " ${j.getString("nome")} (${j.optJSONArray("abas")?.length() ?: 1} aba, ${j.optString("data_hora")})" } catch (_: Exception) { f.nameWithoutExtension }
        }
    }

    fun listarSessoesSalvas(context: Context): Result<String> = runCatching { listarSessoesDisponiveis(context) }
}
