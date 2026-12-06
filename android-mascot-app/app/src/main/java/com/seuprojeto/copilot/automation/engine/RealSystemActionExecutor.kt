package com.seuprojeto.copilot.automation.engine

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.provider.AlarmClock
import android.provider.Settings
import com.seuprojeto.copilot.MainActivity
import com.seuprojeto.copilot.MascotOverlayService
import com.seuprojeto.copilot.ui.design.ArenaLiveDimensionBackgroundView
import com.seuprojeto.copilot.ui.design.Mt5ProfitMarketSuiteBuilder
import com.seuprojeto.copilot.ui.design.TemaFundoArena

object RealSystemActionExecutor {

    private var lanternaLigada = false

    /**
     * Intercepta comandos de ação e executa efeitos reais no sistema Android e nas abas do Copilot.
     * Retorna a confirmação da ação executada, ou null se for uma conversa comum para a IA.
     */
    fun tentarExecutarAcaoReal(context: Context, entradaRaw: String): String? {
        val cmd = entradaRaw.trim()
        val low = cmd.lowercase()

        // 1. AÇÕES REAIS DE HARDWARE DO ANDROID (LANTERNA, ALARME, TIMER)
        if (low == "ligar lanterna" || low == "lanterna on" || low == "acender lanterna") {
            return alternarLanternaReal(context, true)
        }
        if (low == "desligar lanterna" || low == "lanterna off" || low == "apagar lanterna") {
            return alternarLanternaReal(context, false)
        }
        if (low.startsWith("timer ") || low.startsWith("temporizador ")) {
            val segs = low.substringAfter(" ").filter { it.isDigit() }.toIntOrNull() ?: 60
            val intent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
                putExtra(AlarmClock.EXTRA_LENGTH, segs)
                putExtra(AlarmClock.EXTRA_MESSAGE, "Timer Copilot")
                putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            return try {
                context.startActivity(intent)
                "⏱️ Timer real de ${segs}s criado e aberto no Relógio do Android."
            } catch (_: Exception) {
                "⚠️ Não foi possível abrir o app de Relógio neste dispositivo."
            }
        }
        if (low.startsWith("alarme ")) {
            val horaMin = low.substringAfter(" ").trim()
            val partes = horaMin.split(":")
            val h = partes.getOrNull(0)?.toIntOrNull()
            val m = partes.getOrNull(1)?.toIntOrNull() ?: 0
            if (h != null && h in 0..23 && m in 0..59) {
                val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                    putExtra(AlarmClock.EXTRA_HOUR, h)
                    putExtra(AlarmClock.EXTRA_MINUTES, m)
                    putExtra(AlarmClock.EXTRA_MESSAGE, "Alarme Copilot")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                return try {
                    context.startActivity(intent)
                    "⏰ Alarme real configurado para %02d:%02d no sistema Android.".format(h, m)
                } catch (_: Exception) {
                    "⚠️ Erro ao configurar alarme no sistema."
                }
            }
        }

        // 2. ABRIR APLICATIVOS EXTERNOS E CONFIGURAÇÕES REAIS DO CELULAR
        if (low.startsWith("abrir ")) {
            val alvo = limparAlvoApp(cmd.trim().substringAfter(" ", ""))
            // App instalado? Resolve dinamicamente pelo PackageManager (sem mapa fixo).
            val porPacote = DynamicInstalledAppsEngine.listarAppsInstaladosDinamicamente(context, alvo)
            if (porPacote.isNotEmpty()) {
                return DynamicInstalledAppsEngine.abrirAppPorBuscaDinamica(context, alvo)
            }
            return abrirAppOuConfiguracaoReal(context, alvo.lowercase())
        }
        if (low.startsWith("fechar ")) {
            val alvo = limparAlvoApp(cmd.trim().substringAfter(" ", ""))
            return DynamicInstalledAppsEngine.encerrarOuGerenciarApp(context, alvo, abrirTelaSistema = false)
        }

        // 3. PESQUISA REAL NO NAVEGADOR / YOUTUBE / GOOGLE
        if (low.startsWith("pesquisar ") || low.startsWith("google ")) {
            val termo = cmd.substringAfter(" ").trim()
            if (termo.isNotEmpty()) {
                val uri = Uri.parse("https://www.google.com/search?q=" + Uri.encode(termo))
                context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return "🌐 Pesquisa aberta no navegador real para: \"$termo\"."
            }
        }
        if (low.startsWith("youtube ")) {
            val termo = cmd.substringAfter(" ").trim()
            if (termo.isNotEmpty()) {
                val uri = Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(termo))
                context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return "▶️ Busca real aberta no YouTube para: \"$termo\"."
            }
        }

        // 4. CONTROLE DIRETO DAS OUTRAS ABAS E DO MASCOTE DENTRO DO COPILOT
        if (low.startsWith("mercado ") || low.startsWith("grafico ") || low.startsWith("gráfico ")) {
            val ativo = cmd.substringAfter(" ").trim().uppercase()
            if (ativo.isNotEmpty()) {
                Mt5ProfitMarketSuiteBuilder.salvarAtivoFocado(context, ativo)
                try { Mt5ProfitMarketSuiteBuilder.retomarStreamFocado(context) } catch (_: Exception) {}
                navegarAbaCopilot(context, 2) // Aba Mercado
                return "📈 Ativo $ativo ativado no foco de mercado e aba Mercado aberta!"
            }
        }
        if (low == "ir para arena" || low == "abrir arena") {
            navegarAbaCopilot(context, 1)
            return "🎮 Navegando para a aba Arena (Estúdio 3D & Árvore Quântica)."
        }
        if (low == "ir para nucleo" || low == "ir para núcleo" || low == "abrir nucleo") {
            navegarAbaCopilot(context, 0)
            return "⚡ Navegando para a aba Núcleo (Telemetria & Hardware)."
        }
        if (low == "ir para terminal" || low == "abrir terminal") {
            navegarAbaCopilot(context, 3)
            return "🖥️ Navegando para a aba Terminal."
        }
        if (low == "ir para ajustes" || low == "abrir ajustes") {
            navegarAbaCopilot(context, 4)
            return "⚙️ Navegando para a aba Ajustes."
        }
        if (low == "ligar mascote" || low == "ativar mascote") {
            if (!Settings.canDrawOverlays(context)) {
                val it = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(it)
                return "🔓 Abrindo permissão de sobreposição do Android para ativar o mascote na tela."
            }
            context.startService(Intent(context, MascotOverlayService::class.java))
            MascotOverlayService.instance?.atualizarVisibilidadePorAba(true)
            return "🤖 Mascote flutuante ativado na tela do celular!"
        }
        if (low == "desligar mascote" || low == "ocultar mascote") {
            MascotOverlayService.instance?.atualizarVisibilidadePorAba(false)
            return "🔕 Mascote flutuante ocultado."
        }
        if (low.contains("fundo 6d") || low.contains("singularidade 6d")) {
            ArenaLiveDimensionBackgroundView.salvarTema(context, TemaFundoArena.SINGULARIDADE_6D)
            return "🌌 Ambiente da Arena alterado para Singularidade 6D!"
        }

        // 5. LIMPEZA REAL DE ARMAZENAMENTO (cache seguro; "limpar sistema/memória" segue fluxo existente)
        if (low == "limpar cache" || low == "liberar espaco" || low == "liberar espaço") {
            return "🧹 " + AutonomousSelfHealingAndEcoGovernor.limparTemporariosSeguros(context)
        }

        return null // Não é comando de ação direta -> segue para o cérebro de IA
    }

    private fun alternarLanternaReal(context: Context, ligar: Boolean): String {
        return try {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val camId = cm.getCameraIdList().firstOrNull() ?: return "⚠️ Câmera/Flash não detectado."
            cm.setTorchMode(camId, ligar)
            lanternaLigada = ligar
            if (ligar) "🔦 Lanterna LED do aparelho LIGADA fisicamente!" else "🌑 Lanterna LED DESLIGADA."
        } catch (e: Exception) {
            "⚠️ Permissão de câmera necessária para controlar o flash LED (${e.message})."
        }
    }

    /**
     * Normaliza o alvo de "abrir/fechar": remove "app/aplicativo", corta apêndices
     * após vírgula/ponto e vírgula e tira cortesias do fim ("por favor", "agora").
     */
    private fun limparAlvoApp(bruto: String): String {
        var t = bruto.trim().trim('"', '\'', '.', '!', '?', ':')
        t = t.substringBefore(",").substringBefore(";").trim()
        t = t.replace(Regex("^(o\\s+|a\\s+|meu\\s+|minha\\s+)?(app|aplicativo|aplicação|aplicacao|programa)\\s+", RegexOption.IGNORE_CASE), "")
        t = t.replace(Regex("\\s+(por favor|agora|pra mim|para mim|pfv)$", RegexOption.IGNORE_CASE), "")
        return t.trim()
    }

    private fun abrirAppOuConfiguracaoReal(context: Context, alvo: String): String {
        val actionConfig = when {
            alvo.contains("wifi") || alvo.contains("wi-fi") -> Settings.ACTION_WIFI_SETTINGS
            alvo.contains("bluetooth") -> Settings.ACTION_BLUETOOTH_SETTINGS
            alvo.contains("tela") || alvo.contains("brilho") -> Settings.ACTION_DISPLAY_SETTINGS
            alvo.contains("bateria") -> Settings.ACTION_BATTERY_SAVER_SETTINGS
            alvo.contains("apps") || alvo.contains("aplicativos") -> Settings.ACTION_APPLICATION_SETTINGS
            alvo.contains("config") -> Settings.ACTION_SETTINGS
            else -> null
        }
        if (actionConfig != null) {
            context.startActivity(Intent(actionConfig).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return "⚙️ Abrindo configuração real do Android: $alvo."
        }

        val pm = context.packageManager
        val apps = pm.getInstalledApplications(0)
        val match = apps.firstOrNull { appInfo ->
            val label = pm.getApplicationLabel(appInfo).toString().lowercase()
            label.contains(alvo) || appInfo.packageName.lowercase().contains(alvo)
        }
        if (match != null) {
            val launchIntent = pm.getLaunchIntentForPackage(match.packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                val nomeReal = pm.getApplicationLabel(match)
                return "🚀 Abrindo aplicativo real instalado: $nomeReal (${match.packageName})."
            }
        }
        return "⚠️ Aplicativo \"$alvo\" não encontrado instalado neste aparelho."
    }

    private fun navegarAbaCopilot(context: Context, indexAba: Int) {
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra("abrir_aba_index", indexAba)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        context.startActivity(intent)
    }
}
