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

import android.content.Context
import android.content.Intent
import android.net.Uri

object WakeCommandDispatcher {

    fun dispatch(
        context: Context,
        comando: String,
        voiceEngine: SmartAudioCopilotEngine,
        onSendToCloud: (String, Boolean) -> Unit
    ) {
        val cmd = comando.lowercase(java.util.Locale("pt", "BR"))

        // Meta real: todo comando executado conta para as missões do dia.
        MissionEngine.registrar(context, "cmds", 1)

        // 0. SALVAR CONTA / OPERADOR: "conta rickjax123@gmail.com" — persiste e reporta
        val emailRegex = Regex("""\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}\b""")
        if (cmd.contains("conta ") || cmd.contains("operador ") || cmd.contains("email ")) {
            val match = emailRegex.find(comando)?.value
            if (match != null) {
                context.getSharedPreferences("copilot_operator_auth", Context.MODE_PRIVATE)
                    .edit().putString("operator_id", match).apply()
                voiceEngine.speak("Conta salva: $match")
                MascotOverlayService.instance?.showBubble("💾 $match")
                return
            }
        }

        // 1. "mascote ativar" / "acordar" / "liberar" -> sai da borda
        if (cmd.contains("ativar") || cmd.contains("acordar") || cmd.contains("liberar")) {
            MascotOverlayService.instance?.wakeUpAndRoam()
            voiceEngine.speak("Estou pronto. Pode falar.")
            MascotOverlayService.instance?.showBubble("Tô aqui! 👀")
            return
        }

        // 2. "mascote descansar" / "estacionar" / "parar" -> vai para a borda
        if (cmd.contains("descansar") || cmd.contains("estacionar") || cmd.contains("parar")) {
            MascotOverlayService.instance?.dockToEdge()
            voiceEngine.speak("Estacionado na borda.")
            MascotOverlayService.instance?.showBubble("Boa noite 🌙")
            return
        }

        // 3. "mascote abrir [app]" -> abre o APP INSTALADO (nunca o navegador)
        if (cmd.startsWith("abrir ")) {
            val appName = cmd.removePrefix("abrir ").trim()
            if (launchAppByName(context, appName)) {
                voiceEngine.speak("Abrindo $appName.")
                MascotOverlayService.instance?.showBubble("Abrindo $appName...")
                return
            }
            voiceEngine.speak("Não achei o app '$appName' instalado no celular.")
            MascotOverlayService.instance?.showBubble("App '$appName' não instalado")
            return
        }

        // X. COMANDOS DE SISTEMA NO CELULAR: configurações, wifi, bluetooth, print
        fun abrirConfig(acao: String, rotulo: String) {
            try {
                context.startActivity(Intent(acao).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
                voiceEngine.speak("Abrindo $rotulo.")
                MascotOverlayService.instance?.showBubble("$rotulo")
            } catch (_: Exception) {
                voiceEngine.speak("Não consegui abrir $rotulo.")
            }
        }
        if (cmd.contains("configuraç") || cmd.contains("configurac") || cmd.contains("ajustes gerais")) {
            abrirConfig(android.provider.Settings.ACTION_SETTINGS, "Configurações"); return
        }
        if (cmd.contains("wifi") || cmd.contains("wi-fi")) {
            abrirConfig(android.provider.Settings.ACTION_WIFI_SETTINGS, "Wi-Fi"); return
        }
        if (cmd.contains("bluetooth")) {
            abrirConfig(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS, "Bluetooth"); return
        }
        if (cmd.contains("dados móveis") || cmd.contains("dados moveis") || cmd.contains("rede celular")) {
            abrirConfig(android.provider.Settings.ACTION_DATA_ROAMING_SETTINGS, "Dados móveis"); return
        }
        if (cmd.contains("bateria") || cmd.contains("economia de energia")) {
            abrirConfig(android.provider.Settings.ACTION_BATTERY_SAVER_SETTINGS, "Bateria"); return
        }
        if (cmd.contains("localiz")) {
            abrirConfig(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS, "Localização"); return
        }
        if (cmd.contains("print") || cmd.contains("captura de tela") || cmd.contains("screenshot")) {
            val ok = CopilotAccessibilityService.instance?.tirarScreenshot() == true
            voiceEngine.speak(if (ok) "Captura de tela salva." else "Não consegui tirar a captura de tela.")
            MascotOverlayService.instance?.showBubble(if (ok) "📸 Print salvo" else "❌ Sem permissão")
            return
        }

        // 4. STATUS do sistema (sem trocar aparencia): nivel, XP, modo, posicao
        if (cmd.contains("status modo") || cmd.contains("modo atual") || cmd.contains("status trabalho") || cmd.contains("status do trabalho")) {
            val msg = ModosTrabalho.resumo(context) + " · " + CicloTrabalho.status(context)
            voiceEngine.speak(msg.take(350))
            MascotOverlayService.instance?.showBubble(ModosTrabalho.modoAtual(context).rotulo)
            return
        }
        if (cmd.contains("status") || cmd.contains("relatório") || cmd.contains("relatorio") || cmd.contains("como vão as coisas")) {
            MascotOverlayService.instance?.announceStatus()
            voiceEngine.speak(ModosTrabalho.resumo(context).take(180))
            MascotOverlayService.instance?.showBubble("📊 Status atualizado")
            return
        }

        // 4.1 MODOS DE TRABALHO (organização por camadas: só age quando humano ativa)
        if (cmd.contains("modo livre") || cmd.contains("parar trabalho") || cmd.contains("parar tarefas") || cmd.contains("parar trader") || cmd.contains("parar traders") || cmd.contains("parar auto")) {
            ModosTrabalho.setModo(context, ModoTrabalho.LIVRE)
            CicloTrabalho.parar(context, "modo livre ativado pelo humano")
            voiceEngine.speak("Modo livre ativado. Vou me mover e observar sem tocar em nada. Só ajo quando você mandar.")
            MascotOverlayService.instance?.showBubble("Modo: Livre")
            return
        }
        if ((cmd.contains("trabalhador de tarefas") || cmd.contains("modo tarefas") || cmd.contains("ativar tarefas") || cmd.contains("iniciar tarefas")) && !cmd.contains("status tarefas")) {
            ModosTrabalho.setModo(context, ModoTrabalho.TAREFAS)
            CopilotSettings.tarefasAuto = true
            TarefasAutomaticas.iniciar(context)
            voiceEngine.speak("Trabalhador de tarefas ativado. Vou executar tarefas e recompensas com segurança.")
            MascotOverlayService.instance?.showBubble("Modo: Tarefas")
            return
        }
        if (cmd.contains("trabalhador trader") || cmd.contains("trabalhador traders") || cmd.contains("modo trader") || cmd.contains("modo traders") || cmd.contains("ativar trader") || cmd.contains("ativar traders")) {
            ModosTrabalho.setModo(context, ModoTrabalho.TRADERS)
            voiceEngine.speak("Trabalhador traders ativado. Vou monitorar mercado e operações quando solicitado, sem tomar a tela sozinho.")
            MascotOverlayService.instance?.showBubble("Modo: Traders")
            return
        }
        if (cmd.contains("trabalhador auto") || cmd.contains("auto completar") || cmd.contains("autocompletar") || cmd.contains("modo auto")) {
            ModosTrabalho.setModo(context, ModoTrabalho.AUTO_COMPLETAR)
            voiceEngine.speak("Trabalhador auto-completar ativado. Vou completar ações permitidas somente neste modo.")
            MascotOverlayService.instance?.showBubble("Modo: Auto")
            return
        }

        // 5. MERCADO & HUB: fala fila MT5 e status da nuvem (sem consumir a fila)
        if (cmd.contains("mercado") || cmd.contains("fila mt5") || cmd.contains("cotação") || cmd.contains("cotacao") || cmd.contains("nuvem")) {
            MascotOverlayService.instance?.wakeUpAndRoam()
            MascotOverlayService.instance?.announceConnectionStatus()
            MascotOverlayService.instance?.showBubble("📈 Mercado")
            return
        }

        // 5.1 CLIMA / DIA A DIA / BRIEFING (grátis, sem chave): ajuda no ciclo sair/voltar
        if (cmd.contains("clima") || cmd.contains("tempo agora") || cmd.contains("previs") || cmd.contains("vai chover") ||
            cmd.contains("como est") || cmd.contains("como ta o dia") || cmd.contains("como tá o dia") ||
            cmd.contains("sair de casa") || cmd.contains("voltar pra casa") || cmd.contains("briefing do dia") || cmd.contains("rotina do dia")) {
            MascotOverlayService.instance?.showBubble("🌤️ Clima e dia")
            falarBriefingDia(context, comando, voiceEngine)
            return
        }

        // 5.2 ARTE 2D/3D (grátis): gera imagem IA ao vivo via hub/Pollinations
        if (cmd.contains("criar arte") || cmd.contains("gerar arte") || cmd.contains("desenhar") || cmd.contains("criar imagem") || cmd.contains("gerar imagem") || cmd.contains("arte 3d") || cmd.contains("arte 2d")) {
            val prompt = comando.replace(Regex("(?i)copilot|criar arte|gerar arte|desenhar|criar imagem|gerar imagem|arte 3d|arte 2d|por favor|pra mim|para mim"), "").trim().ifBlank { "mascote cyberpunk fofo 3d render colorido animado divertido" }
            MascotOverlayService.instance?.showBubble("🎨 Criando arte...")
            voiceEngine.speak("Gerando arte gratuita agora.")
            gerarArteGratis(context, prompt, voiceEngine)
            return
        }

        // 6. TAREFAS: compatibilidade - ativa/desativa modo trabalhador de tarefas
        if ((cmd.contains("tarefas") || cmd.contains("automático") || cmd.contains("auto tarefas")) && !cmd.contains("status tarefas")) {
            val novoModo = if (ModosTrabalho.permiteTarefas(context)) ModoTrabalho.LIVRE else ModoTrabalho.TAREFAS
            ModosTrabalho.setModo(context, novoModo)
            if (novoModo == ModoTrabalho.TAREFAS) {
                CopilotSettings.tarefasAuto = true
                TarefasAutomaticas.iniciar(context)
                voiceEngine.speak("Trabalhador de tarefas ativado. Executo tarefas apenas neste modo.")
                MascotOverlayService.instance?.showBubble("✅ Modo: Tarefas")
            } else {
                CicloTrabalho.parar(context, "modo livre")
                voiceEngine.speak("Modo livre ativado. Não vou tocar na tela sozinho.")
                MascotOverlayService.instance?.showBubble("✅ Modo: Livre")
            }
            return
        }
        if (cmd.contains("status tarefas") || cmd.contains("tarefas feito") || cmd.contains("relatório tarefas") || cmd.contains("relatorio tarefas")) {
            val w = WatchToEarnEngine.statusDetalhado(context)
            val c = CicloTrabalho.status(context)
            val fala = "Trabalhos: $w. Ciclo: $c"
            voiceEngine.speak(fala.take(350))
            MascotOverlayService.instance?.showBubble("📋 ${WatchToEarnEngine.coletadas()} recomp. hoje")
            ScreenEventLog.registrar("TAREFA", fala.take(120))
            return
        }

        // 7. VARREDURA DE ANUNCIAS / VISÃO DA TELA: manda a nuvem analisar a tela (com screenshot)
        if (cmd.contains("varrer anúncios") || cmd.contains("varrer anuncios") ||
            cmd.contains("fechar anúncios") || cmd.contains("fechar anuncios") ||
            cmd.contains("limpar tela")
        ) {
            voiceEngine.speak("Analisando a tela e fechando os anuncios chatos.")
            onSendToCloud("Analise a tela e feche todos os anuncios chatos com seguranca", true)
            return
        }
        if (cmd.contains("o que você vê") || cmd.contains("o que voce ve") ||
            cmd.contains("ver a tela") || cmd.contains("ver tela") ||
            cmd.contains("analise a tela") || cmd.contains("analisar a tela") ||
            cmd.contains("olha a tela") || cmd.contains("enxergar a tela")
        ) {
            voiceEngine.speak("Estou olhando a sua tela agora.")
            MascotOverlayService.instance?.showBubble("👀 Vendo a tela...")
            onSendToCloud("Descreva o que você vê na tela agora e sugira a próxima ação útil.", true)
            return
        }

        // 8. TRADING: só no Modo Ultra (NUNCA no Normal) - comprar, vender, fechar tudo
        fun parseAtivo(txt: String): String {
            val raw = txt.uppercase(java.util.Locale("pt", "BR"))
            val conhecidos = listOf("XAUUSD","BTCUSD","ETHUSD","EURUSD","GBPUSD","USDJPY","US30","NAS100","US500","WTI","XAGUSD")
            for (a in conhecidos) if (raw.contains(a)) return a
            // tenta pegar token tipo WINZ25 / PETR4 / símbolo após "ativo"
            val mAtivo = Regex("""\bATIVO\s+([A-Z0-9._-]{3,12})\b""").find(raw)?.groupValues?.get(1)
            if (mAtivo != null) return mAtivo
            val token = Regex("""\b([A-Z]{3,6}\d{0,3}(?:USD|USDT|BRL)?)\b""").find(raw)?.groupValues?.get(1)
            return token ?: "XAUUSD"
        }
        fun parseNumero(txt: String, chave: String, padrao: Double): Double {
            val raw = txt.lowercase(java.util.Locale("pt", "BR")).replace(",", ".")
            val m = Regex("""$chave\s*([0-9]+(?:\.[0-9]+)?)""").find(raw)
            return m?.groupValues?.get(1)?.toDoubleOrNull() ?: padrao
        }
        fun parsePontos(txt: String, chaves: List<String>, padrao: Int): Int {
            val raw = txt.lowercase(java.util.Locale("pt", "BR"))
            for (c in chaves) {
                val m = Regex("""$c\s*(\d{1,5})""").find(raw)
                val v = m?.groupValues?.get(1)?.toIntOrNull()
                if (v != null) return v.coerceIn(0, 10000)
            }
            return padrao
        }
        fun loteSeguro(l: Double): Double = when {
            l.isNaN() || l <= 0.0 -> 0.01
            l > 5.0 -> 5.0 // trava de segurança por voz
            else -> kotlin.math.round(l * 100.0) / 100.0
        }

        val pedeFecharTudo = cmd.contains("fechar tudo") || cmd.contains("fechar todas") ||
            cmd.contains("zerar posições") || cmd.contains("zerar posicoes") || cmd.contains("zerar tudo") ||
            cmd.contains("close all") || cmd.contains("encerrar posições") || cmd.contains("encerrar posicoes")
        if (pedeFecharTudo) {
            val ultra = CopilotCoreState.currentMode == CopilotMode.ULTRA_SECRET
            if (!ultra) { voiceEngine.speak("Operação exige Modo Ultra. Ative com 8 toques no canto."); return }
            voiceEngine.speak("Fechando todas as posições e limpando ordens pendentes.")
            MascotOverlayService.instance?.showBubble("🛑 CLOSE_ALL")
            onSendToCloud("CLOSE_ALL", false)
            return
        }

        val ehCompra = cmd.contains("comprar") || cmd.contains("compra") || cmd.contains("abrir compra") || cmd.contains("buy")
        val ehVenda = cmd.contains("vender") || cmd.contains("venda") || cmd.contains("abrir venda") || cmd.contains("sell")
        if (ehCompra || ehVenda) {
            val ultra = CopilotCoreState.currentMode == CopilotMode.ULTRA_SECRET
            if (!ultra) { voiceEngine.speak("Operar exige Modo Ultra. Ative com 8 toques no canto."); return }
            val acao = if (ehCompra) "BUY" else "SELL"
            val ativo = parseAtivo(cmd)
            val lote = loteSeguro(parseNumero(cmd, "lote", 0.01))
            val sl = parsePontos(cmd, listOf("sl", "stop", "stop loss", "perda"), 150)
            val tp = parsePontos(cmd, listOf("tp", "alvo", "take", "take profit", "lucro"), 150)
            val resumo = "$acao $ativo lote $lote SL ${sl}pts TP ${tp}pts"
            voiceEngine.speak("Enviando ordem ${if (ehCompra) "de compra" else "de venda"} em $ativo, lote $lote.")
            MascotOverlayService.instance?.showBubble("📈 $resumo")
            onSendToCloud("ABRIR ORDEM $acao ativo $ativo lote $lote slpts $sl tppts $tp", false)
            return
        }

        // 9. CÉREBRO LOCAL: movimentos e comandos domésticos (offline, sem nuvem)
        val intencao = MascotBrain.detectar(cmd)
        when (intencao) {
            MascotBrain.Intencao.DANCAR -> {
                MascotOverlayService.instance?.dance()
                voiceEngine.speak("Dançando!")
                MascotOverlayService.instance?.showBubble("🕺 Dançando!")
                return
            }
            MascotBrain.Intencao.ACENAR -> {
                MascotOverlayService.instance?.wave()
                voiceEngine.speak("Acenando!")
                MascotOverlayService.instance?.showBubble("👋 Ola!")
                return
            }
            MascotBrain.Intencao.REVERENCIA -> {
                MascotOverlayService.instance?.bow()
                voiceEngine.speak("Reverência.")
                MascotOverlayService.instance?.showBubble("🙇 Sempre a seu serviço.")
                return
            }
            MascotBrain.Intencao.PULAR -> {
                MascotOverlayService.instance?.jump()
                voiceEngine.speak("Pulei!")
                MascotOverlayService.instance?.showBubble("🦘 Hop!")
                return
            }
            else -> {
                if (MascotBrain.executar(context, cmd, intencao, voiceEngine)) return
            }
        }

        // 9. Sem intenção local: acorda e envia para o Cérebro MCP na nuvem
        MascotOverlayService.instance?.wakeUpAndRoam()
        onSendToCloud(cmd, false)
    }

    /**
     * Abre um app INSTALADO no celular — nunca o navegador.
     * 1) mapa de aliases conhecidos (ex.: "mt5")
     * 2) busca universal entre os apps instalados pelo nome ou pacote
     */
    private fun launchAppByName(context: Context, name: String): Boolean {
        val query = normalizar(name)

        // 1) Aliases conhecidos (nome de voz -> pacote). Só usados se INSTALADOS.
        val aliases = mapOf(
            "youtube" to "com.google.android.youtube",
            "yt" to "com.google.android.youtube",
            "whatsapp" to "com.whatsapp",
            "zap" to "com.whatsapp",
            "instagram" to "com.instagram.android",
            "insta" to "com.instagram.android",
            "tiktok" to "com.zhiliaoapp.musically",
            "tik tok" to "com.zhiliaoapp.musically",
            "telegram" to "org.telegram.messenger",
            "chrome" to "com.android.chrome",
            "navegador" to "com.android.chrome",
            "metatrader" to "net.metaquotes.metatrader5",
            "mt5" to "net.metaquotes.metatrader5",
            "mt 5" to "net.metaquotes.metatrader5",
            "spotify" to "com.spotify.music",
            "gmail" to "com.google.android.gm",
            "email" to "com.google.android.gm",
            "mapas" to "com.google.android.apps.maps",
            "maps" to "com.google.android.apps.maps",
            "facebook" to "com.facebook.katana",
            "twitter" to "com.twitter.android",
            "x" to "com.twitter.android",
            "netflix" to "com.netflix.mediaclient",
            "uber" to "com.ubercab",
            "shopee" to "com.shopee.br",
            "mercado livre" to "com.mercadolibre",
            "mercadolivre" to "com.mercadolibre",
            "nubank" to "com.nu.production",
            "banco do brasil" to "com.bb.android",
            "itau" to "com.itau.card",
            "bradesco" to "com.bradesco",
            "caixa" to "com.caixa.gov.caixa",
            "santander" to "com.santander.app"
        )
        val pkgAlias = aliases.entries.firstOrNull { (k, _) -> query.contains(k) }?.value
        if (pkgAlias != null && lancarPacote(context, pkgAlias)) return true

        // 2) Busca universal nos apps instalados (launcher): nome ou pacote contém a consulta
        try {
            val pm = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val apps = pm.queryIntentActivities(intent, 0)
            data class Match(val pkg: String, val placar: Int)
            val matches = mutableListOf<Match>()
            for (ri in apps) {
                val pkg = ri.activityInfo.packageName
                val label = normalizar(ri.loadLabel(pm)?.toString() ?: "")
                if (label.isEmpty()) continue
                val idxLabel = label.indexOf(query)
                val idxPkg = normalizar(pkg).indexOf(query.replace(" ", ""))
                var placar = -1
                if (label == query) placar = 100
                else if (label.startsWith(query)) placar = 90
                else if (idxLabel >= 0) placar = 70 - idxLabel
                else if (idxPkg >= 0) placar = 50 - idxPkg
                if (placar >= 0) matches.add(Match(pkg, placar))
            }
            val melhor = matches.sortedByDescending { it.placar }.firstOrNull()
            if (melhor != null && lancarPacote(context, melhor.pkg)) return true
        } catch (_: Exception) {
        }

        return false
    }

    /** Remove acentos e pontuacao para busca tolerante ("Zapzap", "Instágram"). */
    private fun normalizar(texto: String): String {
        val semAcentos = java.text.Normalizer.normalize(texto.lowercase(java.util.Locale("pt", "BR")), java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
        return semAcentos.replace(Regex("[^a-z0-9 ]"), " ").replace(Regex("\\s+"), " ").trim()
    }

    private fun lancarPacote(context: Context, pkg: String): Boolean {
        return try {
            val launch = context.packageManager.getLaunchIntentForPackage(pkg) ?: return false
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launch)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun falarBriefingDia(context: Context, comando: String, voiceEngine: SmartAudioCopilotEngine) {
        Thread {
            try {
                val cidade = extrairCidadeBriefing(comando)
                val geoUrl = "https://geocoding-api.open-meteo.com/v1/search?name=" + java.net.URLEncoder.encode(cidade, "UTF-8") + "&count=1&language=pt&format=json"
                val client = okhttp3.OkHttpClient.Builder().callTimeout(8, java.util.concurrent.TimeUnit.SECONDS).build()
                fun get(url: String): String = client.newCall(okhttp3.Request.Builder().url(url).build()).execute().use { it.body?.string().orEmpty() }
                val geo = org.json.JSONObject(get(geoUrl))
                val results = geo.optJSONArray("results")
                if (results == null || results.length() == 0) {
                    voiceEngine.speak("Não encontrei a cidade $cidade. Diga por exemplo: clima em São Paulo.")
                    return@Thread
                }
                val r = results.getJSONObject(0)
                val nome = r.optString("name", cidade)
                val lat = r.optDouble("latitude")
                val lon = r.optDouble("longitude")
                val wxUrl = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,apparent_temperature,precipitation,weather_code,wind_speed_10m&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max&timezone=auto"
                val wx = org.json.JSONObject(get(wxUrl))
                val cur = wx.optJSONObject("current")
                val daily = wx.optJSONObject("daily")
                val temp = cur?.optDouble("temperature_2m") ?: Double.NaN
                val sens = cur?.optDouble("apparent_temperature") ?: Double.NaN
                val chuva = cur?.optDouble("precipitation") ?: 0.0
                val vento = cur?.optDouble("wind_speed_10m") ?: 0.0
                val code = cur?.optInt("weather_code") ?: -1
                val probArr = daily?.optJSONArray("precipitation_probability_max")
                val prob = if (probArr != null && probArr.length() > 0) probArr.optInt(0) else -1
                val cond = when (code) {
                    0 -> "céu limpo"; 1,2 -> "parcialmente nublado"; 3 -> "nublado"
                    45,48 -> "névoa"; 51,53,55,56,57 -> "garoa"; 61,63,65,66,67 -> "chuva"
                    71,73,75,77 -> "neve"; 80,81,82 -> "pancadas de chuva"; 95,96,99 -> "tempestade"
                    else -> "condição variável"
                }
                val agora = java.text.SimpleDateFormat("HH:mm 'de' dd/MM", java.util.Locale("pt", "BR")).format(java.util.Date())
                val partes = mutableListOf<String>()
                partes.add("Agora em $nome são $agora, $cond.")
                if (!temp.isNaN()) partes.add("Temperatura ${"%.0f".format(temp)} graus, sensação ${"%.0f".format(sens)}.")
                if (prob >= 0) partes.add("Chance de chuva hoje ${prob} por cento.")
                if (chuva > 0.0) partes.add("Precipitação agora ${"%.1f".format(chuva)} milímetros.")
                if (vento >= 25.0) partes.add("Vento forte de ${"%.0f".format(vento)} km por hora.")
                partes.add(if (prob >= 50 || chuva > 0.0) "Para sair de casa, leve guarda-chuva ou capa." else "Bom momento para suas atividades, fique atento ao horário de volta.")
                val fala = partes.joinToString(" ")
                voiceEngine.speak(fala.take(420))
                MascotOverlayService.instance?.showBubble("${"%.0f".format(temp)}°C · $cond")
                ScreenEventLog.registrar("CLIMA", "$nome $cond ${"%.0f".format(if (temp.isNaN()) 0.0 else temp)}°C")
            } catch (_: Exception) {
                voiceEngine.speak("Não consegui consultar o clima agora. Verifique a conexão e tente dizer o nome da cidade.")
            }
        }.start()
    }

    private fun extrairCidadeBriefing(comando: String): String {
        val c = comando.replace(Regex("(?i).*\\b(em|de|para|no|na)\\b"), " ").trim()
        val limpa = c.replace(Regex("(?i)clima|tempo|previs[aã]o|agora|hoje|como est[aá]|como t[aá] o dia|vai chover|sair de casa|voltar pra casa|briefing do dia|rotina do dia|copilot"), "").trim()
        return if (limpa.length >= 3) limpa.take(40) else "São Paulo"
    }

    private fun gerarArteGratis(context: Context, prompt: String, voiceEngine: SmartAudioCopilotEngine) {
        Thread {
            try {
                val base = DynamicEndpointManager.getUrl(context).trimEnd('/')
                val url = "$base/media/imagem-gratis?prompt=" + java.net.URLEncoder.encode(prompt, "UTF-8") + "&largura=768&altura=768&modelo=flux"
                val client = okhttp3.OkHttpClient.Builder().callTimeout(12, java.util.concurrent.TimeUnit.SECONDS).build()
                val body = client.newCall(okhttp3.Request.Builder().url(url).addHeader("x-token", DynamicEndpointManager.getToken(context)).build()).execute().use { it.body?.string().orEmpty() }
                val json = org.json.JSONObject(body)
                val imgUrl = json.optString("url", "")
                if (imgUrl.isNotBlank()) {
                    MascotOverlayService.instance?.showBubble("🎨 Arte pronta")
                    voiceEngine.speak("Arte criada. Posso gerar variações se você pedir.")
                    ScreenEventLog.registrar("ARTE", "Imagem gerada: ${prompt.take(60)}")
                    LivingMemory.registrar(context, "ARTE", "Arte gerada (grátis): ${prompt.take(80)}")
                    // abre no navegador para visualização/render ao vivo sem depender de libs extras
                    try {
                        val i = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(imgUrl))
                        i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(i)
                    } catch (_: Exception) {}
                } else {
                    // fallback direto sem hub
                    val direct = "https://image.pollinations.ai/prompt/" + java.net.URLEncoder.encode(prompt, "UTF-8") + "?width=768&height=768&model=flux&nologo=true"
                    try {
                        val i = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(direct))
                        i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(i)
                        voiceEngine.speak("Arte criada pelo gerador gratuito.")
                    } catch (_: Exception) {
                        voiceEngine.speak("Gerei o link da arte, mas não consegui abrir agora.")
                    }
                }
            } catch (_: Exception) {
                try {
                    val direct = "https://image.pollinations.ai/prompt/" + java.net.URLEncoder.encode(prompt, "UTF-8") + "?width=768&height=768&model=flux&nologo=true"
                    val i = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(direct))
                    i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(i)
                    voiceEngine.speak("Arte criada pelo gerador gratuito.")
                } catch (_: Exception) {
                    voiceEngine.speak("Não consegui gerar a arte agora.")
                }
            }
        }.start()
    }

}