package com.seuprojeto.copilot.automation.engine

import android.content.Context
import android.util.Base64
import com.seuprojeto.copilot.domain.rpg.RollerCoinStyleRackAndXpEngine
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

object TerminalCodingAndGitDeployEngine {

    private const val PREFS_DEV = "copilot_mobile_dev_studio_v1"

    private fun obterWorkspace(context: Context): File =
        File(context.filesDir, "copilot_workspace").apply { mkdirs() }

    private fun obterProjetoAtivoDir(context: Context): File {
        val sp = context.getSharedPreferences(PREFS_DEV, Context.MODE_PRIVATE)
        val nomeProj = sp.getString("projeto_ativo", "")?.trim().orEmpty()
        val base = obterWorkspace(context)
        return if (nomeProj.isNotEmpty()) File(base, nomeProj).apply { mkdirs() } else base
    }

    /**
     * Intercepta comandos de desenvolvimento, edição de código, Git e Deploy no Terminal.
     * Retorna null se a entrada não for um comando de coding/git/deploy.
     */
    suspend fun processarComandoDev(
        context: Context,
        entradaRaw: String,
        gerarCodigoComIa: suspend (systemPrompt: String, userPrompt: String) -> String
    ): String? {
        val cmd = entradaRaw.trim()
        val low = cmd.lowercase()

        // 1. CRIAR PROJETO COMPLETO DO ZERO (/projeto <nome> <stack>)
        if (low.startsWith("/projeto ") || low.startsWith("criar projeto ")) {
            val args = cmd.substringAfter(" ").removePrefix("projeto ").trim().split("\\s+".toRegex())
            val nomeProj = args.getOrNull(0)?.replace(Regex("[^a-zA-Z0-9_-]"), "_").orEmpty()
            val stack = args.getOrNull(1)?.lowercase() ?: "web"

            if (nomeProj.isEmpty()) {
                return "Uso: /projeto <nome_do_projeto> <web|python|kotlin|mql5>\nEx: /projeto painel_trader web"
            }
            return criarScaffoldProjetoReal(context, nomeProj, stack)
        }

        // 2. CRIAR OU EDITAR CÓDIGO EM ARQUIVO REAL (/editar <arquivo> <instrucao>)
        if (low.startsWith("/editar ") || low.startsWith("/codigo ")) {
            val resto = cmd.substringAfter(" ").trim()
            val arquivoRel = resto.substringBefore(" ").trim()
            val instrucao = resto.substringAfter(" ", "").trim()

            if (arquivoRel.isEmpty() || instrucao.isEmpty()) {
                return "Uso: /editar <caminho/arquivo> <o que criar ou alterar>\nEx: /editar index.html Adicione um gráfico dark mode"
            }

            val projDir = obterProjetoAtivoDir(context)
            val alvo = File(projDir, arquivoRel).apply { parentFile?.mkdirs() }
            val conteudoAnterior = if (alvo.exists()) alvo.readText(Charsets.UTF_8) else ""

            val promptCodigo = buildString {
                appendLine("Você é um engenheiro de software sênior. Gere APENAS o código-fonte completo e funcional para o arquivo '$arquivoRel' sem blocos markdown (```) e sem explicações antes ou depois.")
                if (conteudoAnterior.isNotEmpty()) {
                    appendLine("\n[CÓDIGO ATUAL DO ARQUIVO]\n$conteudoAnterior")
                }
                appendLine("\n[SOLICITAÇÃO DE ALTERAÇÃO/CRIAÇÃO]\n$instrucao")
            }

            val codigoGerado = limparBlocosMarkdown(
                gerarCodigoComIa(
                    "Você é um engenheiro de software sênior. Gere APENAS o código-fonte completo e funcional para o arquivo, sem blocos markdown (```) e sem explicações antes ou depois.",
                    promptCodigo
                )
            )
            if (codigoGerado.isBlank()) {
                return "⚠️ Não foi possível gerar o código agora. Verifique sua conexão ou chave de IA."
            }

            alvo.writeText(codigoGerado, Charsets.UTF_8)
            registrarModificacaoLocal(context, arquivoRel)
            RollerCoinStyleRackAndXpEngine.registrarAtividadeComPoder(
                context, "Código salvo: $arquivoRel", 220, 18, 15
            )

            val linhas = codigoGerado.lines().size
            return "✅ Arquivo salvo: ${alvo.relativeTo(obterWorkspace(context)).path} ($linhas linhas · ${alvo.length()} bytes)\n" +
                "Use '/ver $arquivoRel' para inspecionar ou '/git commit \"mensagem\"' para versionar."
        }

        // 3. VISUALIZAR CÓDIGO COM NUMERAÇÃO DE LINHAS (/ver <arquivo>)
        if (low.startsWith("/ver ")) {
            val arqRel = cmd.substringAfter(" ").trim()
            if (arqRel.isEmpty()) return "Uso: /ver <arquivo>"
            val projDir = obterProjetoAtivoDir(context)
            val alvo = File(projDir, arqRel)
            if (!alvo.exists() || !alvo.isFile) {
                return "⚠️ Arquivo '$arqRel' não encontrado em ${projDir.name}."
            }
            val numerado = alvo.readLines(Charsets.UTF_8)
                .take(120)
                .mapIndexed { idx, linha -> "%3d | %s".format(idx + 1, linha) }
                .joinToString("\n")
            return "📄 ${alvo.name} (${alvo.length()} bytes):\n$numerado"
        }

        // 4. GIT STATUS / LOG / COMMIT / PUSH REAL
        if (low == "/git status" || low == "git status") {
            return obterGitStatusReal(context)
        }
        if (low == "/git log" || low == "git log") {
            return obterGitLogReal(context)
        }
        if (low.startsWith("/git commit ") || low.startsWith("git commit ")) {
            val msg = cmd.substringAfter("commit ").trim().removeSurrounding("\"").removeSurrounding("'")
            if (msg.isEmpty()) return "Uso: /git commit \"sua mensagem de commit\""
            return executarGitCommitReal(context, msg)
        }
        if (low.startsWith("/git push") || low.startsWith("git push")) {
            val repoAlvo = cmd.substringAfter("push").trim()
            return executarGitPushApiReal(context, repoAlvo)
        }

        // 5. DEPLOY AUTOMÁTICO (/deploy <webhook_url ou usuario/repo>)
        if (low.startsWith("/deploy")) {
            val destino = cmd.substringAfter("/deploy").trim()
            return executarDeployReal(context, destino)
        }

        return null
    }

    private fun criarScaffoldProjetoReal(context: Context, nomeProj: String, stack: String): String {
        val projDir = File(obterWorkspace(context), nomeProj).apply { mkdirs() }
        context.getSharedPreferences(PREFS_DEV, Context.MODE_PRIVATE)
            .edit().putString("projeto_ativo", nomeProj).apply()

        val arquivosCriados = mutableListOf<String>()

        fun gravar(rel: String, conteudo: String) {
            File(projDir, rel).apply {
                parentFile?.mkdirs()
                writeText(conteudo.trimIndent() + "\n", Charsets.UTF_8)
            }
            arquivosCriados.add(rel)
            registrarModificacaoLocal(context, rel)
        }

        gravar(".gitignore", "*.tmp\n*.log\n.env\n*.jks\n")
        gravar("README.md", "# $nomeProj\nProjeto criado via Copilot Mobile Dev Studio (Stack: $stack).")

        when (stack) {
            "python", "py" -> {
                gravar("main.py", """
                    import datetime

                    def iniciar():
                        agora = datetime.datetime.now().strftime("%d/%m/%Y %H:%M:%S")
                        print(f"[$nomeProj] Sistema Python ativo em {agora}")

                    if __name__ == "__main__":
                        iniciar()
                """)
                gravar("requirements.txt", "requests>=2.31.0\n")
            }
            "kotlin", "kt" -> {
                gravar("src/Main.kt", """
                    package app

                    fun main() {
                        println("[$nomeProj] Módulo Kotlin iniciado com sucesso!")
                    }
                """)
            }
            "mql5", "mt5" -> {
                gravar("Experts/${nomeProj}.mq5", """
                    #property strict
                    input double RiskPercent = 1.0;

                    int OnInit() {
                        Print("[$nomeProj] Expert Advisor inicializado no MetaTrader 5.");
                        return(INIT_SUCCEEDED);
                    }

                    void OnTick() {
                        // Lógica operacional em tempo real
                    }
                """)
            }
            else -> { // Web App (HTML5 + CSS3 + JS)
                gravar("index.html", """
                    <!DOCTYPE html>
                    <html lang="pt-BR">
                    <head>
                      <meta charset="UTF-8" />
                      <meta name="viewport" content="width=device-width, initial-scale=1.0" />
                      <title>$nomeProj</title>
                      <link rel="stylesheet" href="style.css" />
                    </head>
                    <body>
                      <main class="card">
                        <h1>$nomeProj</h1>
                        <p id="status">Sistema online e pronto para deploy.</p>
                        <button onclick="executarAcao()">Atualizar Status</button>
                      </main>
                      <script src="app.js"></script>
                    </body>
                    </html>
                """)
                gravar("style.css", """
                    body { background:#070B14; color:#E2E8F0; font-family:system-ui,sans-serif; display:flex; justify-content:center; align-items:center; height:100vh; margin:0; }
                    .card { background:#0C1324; border:2px solid #00E5FF; border-radius:14px; padding:24px; text-align:center; max-width:360px; }
                    button { background:#00E5FF; color:#04101C; border:none; padding:10px 18px; border-radius:8px; font-weight:700; cursor:pointer; }
                """)
                gravar("app.js", """
                    function executarAcao() {
                      document.getElementById('status').textContent = 'Atualizado às ' + new Date().toLocaleTimeString('pt-BR');
                    }
                """)
            }
        }

        RollerCoinStyleRackAndXpEngine.registrarAtividadeComPoder(
            context, "Projeto criado: $nomeProj", 300, 25, 20
        )

        return "🚀 Projeto '$nomeProj' ($stack) criado com sucesso!\n" +
            "Arquivos gerados:\n" + arquivosCriados.joinToString("\n") { "  • $it" } +
            "\n\nPróximos comandos: '/editar <arquivo> <alteração>', '/git commit \"init\"' ou '/git push usuario/repo'."
    }

    private fun registrarModificacaoLocal(context: Context, arquivoRel: String) {
        val sp = context.getSharedPreferences(PREFS_DEV, Context.MODE_PRIVATE)
        val pendentes = JSONArray(sp.getString("git_staged_json", "[]"))
        val set = mutableSetOf<String>()
        for (i in 0 until pendentes.length()) set.add(pendentes.getString(i))
        set.add(arquivoRel)
        sp.edit().putString("git_staged_json", JSONArray(set.toList()).toString()).apply()
    }

    private fun obterGitStatusReal(context: Context): String {
        val projDir = obterProjetoAtivoDir(context)
        val sp = context.getSharedPreferences(PREFS_DEV, Context.MODE_PRIVATE)
        val staged = JSONArray(sp.getString("git_staged_json", "[]"))
        val arqs = projDir.walkTopDown().filter { it.isFile }.toList()
        return buildString {
            appendLine("📦 Projeto ativo: ${projDir.name} (${arqs.size} arquivos)")
            appendLine("📝 Alterações prontas para commit (${staged.length()}):")
            if (staged.length() == 0) {
                appendLine("  • Working tree limpo.")
            } else {
                for (i in 0 until staged.length()) appendLine("  M ${staged.getString(i)}")
            }
        }.trim()
    }

    private fun obterGitLogReal(context: Context): String {
        val sp = context.getSharedPreferences(PREFS_DEV, Context.MODE_PRIVATE)
        val commits = JSONArray(sp.getString("git_commits_json", "[]"))
        if (commits.length() == 0) return "Nenhum commit registrado ainda. Use: /git commit \"mensagem\""
        return buildString {
            appendLine("📜 Histórico de Commits (${commits.length()}):")
            for (i in commits.length() - 1 downTo 0) {
                val c = commits.getJSONObject(i)
                appendLine("  • ${c.getString("hash")} — ${c.getString("msg")} (${c.getString("data")})")
            }
        }.trim()
    }

    private fun executarGitCommitReal(context: Context, mensagem: String): String {
        val sp = context.getSharedPreferences(PREFS_DEV, Context.MODE_PRIVATE)
        val staged = JSONArray(sp.getString("git_staged_json", "[]"))
        if (staged.length() == 0) {
            return "Nada para commitar. Edite ou crie um arquivo primeiro com /editar."
        }
        val horaBr = BrazilianTemporalChronosEngine.obterSnapshotTemporalAtual().dataHoraFormatada
        val hashCurto = sha256("$mensagem-$horaBr-${System.currentTimeMillis()}").take(7)
        val commits = JSONArray(sp.getString("git_commits_json", "[]"))
        commits.put(
            JSONObject()
                .put("hash", hashCurto)
                .put("msg", mensagem)
                .put("data", horaBr)
                .put("arquivos", staged)
        )
        sp.edit()
            .putString("git_commits_json", commits.toString())
            .putString("git_staged_json", "[]")
            .apply()
        return "✅ [main $hashCurto] $mensagem (${staged.length()} arquivo(s) versionado(s) às $horaBr)."
    }

    /**
     * Envia os arquivos reais do projeto ativo para o GitHub via Contents API (HTTPS).
     */
    private fun executarGitPushApiReal(context: Context, repoArg: String): String {
        val sp = context.getSharedPreferences(PREFS_DEV, Context.MODE_PRIVATE)
        val spKeys = context.getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE)
        val spModelos = context.getSharedPreferences("copilot_free_models_2026", Context.MODE_PRIVATE)
        val tokenGithub = spKeys.getString("byok_github", "")?.trim().orEmpty()
            .ifBlank { spKeys.getString("key_github", "")?.trim().orEmpty() }
            .ifBlank { spModelos.getString("key_github", "")?.trim().orEmpty() }
        val repo = repoArg.ifBlank { sp.getString("ultimo_repo_github", "") ?: "" }.trim()
        if (repo.isEmpty() || !repo.contains("/")) {
            return "Informe o repositório no formato usuario/repositorio.\nEx: /git push apolopanda500/meu-projeto"
        }
        if (tokenGithub.isEmpty()) {
            return "Configure seu token GitHub primeiro com: /key github ghp_seu_token"
        }
        sp.edit().putString("ultimo_repo_github", repo).apply()
        val projDir = obterProjetoAtivoDir(context)
        val arquivos = projDir.walkTopDown().filter { it.isFile && !it.name.startsWith(".") }.toList()
        if (arquivos.isEmpty()) return "Nenhum arquivo no projeto '${projDir.name}' para enviar."

        var enviados = 0
        var ultimoErro = ""
        for (arq in arquivos) {
            val relPath = arq.relativeTo(projDir).path.replace("\\", "/")
            try {
                val apiUrl = URL("https://api.github.com/repos/$repo/contents/$relPath")
                var shaExistente: String? = null
                val getConn = (apiUrl.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("Authorization", "Bearer $tokenGithub")
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "CopilotUltra3D/13.0")
                }
                if (getConn.responseCode == 200) {
                    val existingJson = JSONObject(getConn.inputStream.bufferedReader().use { it.readText() })
                    shaExistente = existingJson.optString("sha", "")
                }
                getConn.disconnect()

                val b64 = Base64.encodeToString(arq.readBytes(), Base64.NO_WRAP)
                val payload = JSONObject()
                    .put("message", "feat(mobile-studio): atualiza $relPath via Copilot Terminal")
                    .put("content", b64)
                if (!shaExistente.isNullOrEmpty()) payload.put("sha", shaExistente)

                val putConn = (apiUrl.openConnection() as HttpURLConnection).apply {
                    requestMethod = "PUT"
                    doOutput = true
                    setRequestProperty("Authorization", "Bearer $tokenGithub")
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("User-Agent", "CopilotUltra3D/13.0")
                }
                putConn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
                if (putConn.responseCode in 200..201) {
                    enviados++
                } else {
                    val errBody = runCatching { putConn.errorStream?.bufferedReader()?.use { it.readText() } }.getOrNull().orEmpty()
                    ultimoErro = "HTTP ${putConn.responseCode} em $relPath ${errBody.take(120)}"
                }
                putConn.disconnect()
            } catch (e: Exception) {
                ultimoErro = e.message ?: "Erro de rede"
            }
        }

        return if (enviados > 0) {
            "🚀 Push concluído para github.com/$repo ($enviados/${arquivos.size} arquivo(s) sincronizado(s))."
        } else {
            "⚠️ Falha no push para $repo: $ultimoErro"
        }
    }

    /**
     * Dispara deploy real via Webhook URL (Render/Vercel) ou GitHub Actions workflow_dispatch.
     */
    private fun executarDeployReal(context: Context, destino: String): String {
        val sp = context.getSharedPreferences(PREFS_DEV, Context.MODE_PRIVATE)
        val alvo = destino.ifBlank { sp.getString("ultimo_deploy_alvo", "") ?: "" }.trim()
        if (alvo.isEmpty()) {
            return "Uso: /deploy <URL_WEBHOOK_RENDER_OU_VERCEL> ou /deploy <usuario/repo>\nEx: /deploy https://api.render.com/deploy/srv-..."
        }
        sp.edit().putString("ultimo_deploy_alvo", alvo).apply()

        return try {
            if (alvo.startsWith("http://") || alvo.startsWith("https://")) {
                val conn = (URL(alvo).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("User-Agent", "CopilotUltra3D/13.0")
                    connectTimeout = 8_000
                }
                val code = conn.responseCode
                conn.disconnect()
                if (code in 200..204) {
                    "🌐 Deploy disparado com sucesso no servidor remoto (HTTP $code)!"
                } else {
                    "⚠️ Servidor retornou HTTP $code ao acionar o webhook de deploy."
                }
            } else if (alvo.contains("/")) {
                val spKeys = context.getSharedPreferences("copilot_prefs", Context.MODE_PRIVATE)
                val spModelos = context.getSharedPreferences("copilot_free_models_2026", Context.MODE_PRIVATE)
                val tokenGithub = spKeys.getString("byok_github", "")?.trim().orEmpty()
                    .ifBlank { spKeys.getString("key_github", "")?.trim().orEmpty() }
                    .ifBlank { spModelos.getString("key_github", "")?.trim().orEmpty() }
                if (tokenGithub.isEmpty()) return "Configure o token GitHub com: /key github ghp_..."

                val wfUrl = URL("https://api.github.com/repos/$alvo/actions/workflows")
                val connList = (wfUrl.openConnection() as HttpURLConnection).apply {
                    setRequestProperty("Authorization", "Bearer $tokenGithub")
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "CopilotUltra3D/13.0")
                }
                if (connList.responseCode == 200) {
                    val wfs = JSONObject(connList.inputStream.bufferedReader().use { it.readText() }).getJSONArray("workflows")
                    connList.disconnect()
                    if (wfs.length() > 0) {
                        val wfId = wfs.getJSONObject(0).getLong("id")
                        val dispUrl = URL("https://api.github.com/repos/$alvo/actions/workflows/$wfId/dispatches")
                        val connDisp = (dispUrl.openConnection() as HttpURLConnection).apply {
                            requestMethod = "POST"
                            doOutput = true
                            setRequestProperty("Authorization", "Bearer $tokenGithub")
                            setRequestProperty("Accept", "application/vnd.github+json")
                            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                            setRequestProperty("User-Agent", "CopilotUltra3D/13.0")
                        }
                        connDisp.outputStream.use { it.write("""{"ref":"main"}""".toByteArray()) }
                        val dispCode = connDisp.responseCode
                        connDisp.disconnect()
                        if (dispCode == 204) {
                            return "⚙️ Pipeline CI/CD disparado com sucesso em github.com/$alvo!"
                        }
                        return "⚠️ Workflow encontrado, mas dispatch retornou HTTP $dispCode (verifique workflow_dispatch)."
                    }
                } else {
                    connList.disconnect()
                }
                "⚠️ Não foi possível disparar o workflow em $alvo (verifique se há workflow_dispatch ativo)."
            } else {
                "⚠️ Destino de deploy inválido. Use uma URL de webhook ou usuario/repo."
            }
        } catch (e: Exception) {
            "⚠️ Erro ao acionar deploy: ${e.message}"
        }
    }

    private fun limparBlocosMarkdown(raw: String): String {
        return raw.trim()
            .removePrefix("```kotlin")
            .removePrefix("```python")
            .removePrefix("```html")
            .removePrefix("```javascript")
            .removePrefix("```js")
            .removePrefix("```css")
            .removePrefix("```mql5")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
    }

    private fun sha256(txt: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(txt.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
