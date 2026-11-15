/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Ciclo de trabalho autônomo)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 * Trabalha de verdade dentro de apps de vídeos/recompensas instalados:
 *  1) ESTUDA a árvore de acessibilidade e monta o mapa da plataforma;
 *  2) aprende as seções (missões, tarefas, ganhos, baús, check-in);
 *  3) executa o ciclo: assiste vídeo -> avança -> coleta -> fecha anúncio;
 *  4) registra cada ação em log (tag CopilotTask), memória viva e missões.
 * Travas: nunca toca em instalar/comprar/pagar/sacar/login/sair; respeita
 * a espera dos anúncios; para sozinho no fim do turno.
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.Context
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo
import org.json.JSONObject

object CicloTrabalho {

    private const val PREFS = "copilot_ciclo"
    private const val TAG = "CopilotTask"
    private const val DURACAO_PADRAO_MIN = 60
    private const val INTERVALO_ACAO_MS = 3_200L
    private const val INTERVALO_SWIPE_MS = 28_000L
    private const val COOLDOWN_REABRIR_MS = 120_000L

    // Seções que o copilot procura e aprende sozinho
    private val SECOES = listOf(
        "missão", "missões", "missao", "missoes", "tarefa", "tarefas", "ganhar", "ganhe",
        "ganhos", "recompensa", "recompensas", "centro de tarefas", "central de tarefas",
        "caixa", "caixinha", "baú", "bau", "presente", "check-in", "checkin", "diário",
        "diario", "daily", "bônus", "bonus", "moedas", "gold"
    )
    private val COLETAR = listOf(
        "coletar", "receber", "resgatar", "reivindicar", "claim", "collect", "pegar",
        "obter", "pronto", "done", "completed", "concluído", "concluido", "retirar"
    )
    private val ASSISTIR = listOf(
        "assistir", "ver vídeo", "ver video", "watch video", "reproduzir", "watch"
    )
    private val PERIGOSOS = listOf(
        "instalar", "baixar", "download", "comprar", "pagar", "depositar", "sacar",
        "saque", "apagar", "excluir", "sair", "logout", "desconectar", "login",
        "senha", "compartilhar", "compartilhe", "share", "configurações", "configuracoes", "cupom",
        "whatsapp", "telegram", "jogar", "jogo", "minigame", "mini game", "game",
        "aposta", "apostar", "roleta", "sorteio", "recarregar", "aplicar",
        "abrir", "abrir app", "prosseguir", "autorizar", "recusar",
        "convite", "convidar", "convide", "indicar", "indique", "enviar", "send",
        "link", "copiar", "colar", "mensagem", "amigo", "amigos"
    )

    /** Botões que avançam uma missão (assistir vídeo para acelerar é o principal). */
    private val ACOES_MISSAO = listOf(
        "assistir", "ver vídeo", "ver video", "watch", "continuar", "acelerar",
        "fazer", "ir para", "começar", "comecar", "iniciar", "obter", "participar"
    )

    // Missões: valores em dinheiro/moedas e progresso "3/10" ou "30%"
    private val VALOR_RE = Regex(
        """(?i)(r\$\s*\d+(?:[.,]\d+)?|\d+(?:[.,]\d+)?\s*(?:k|mil)?\s*(?:golds?|moedas?|pontos?|coins?|diamantes?))"""
    )
    private val PROGRESSO_RE = Regex("""(\d{1,4})\s*(?:[/·]\s*|\s+de\s+)(\d{1,4})""", RegexOption.IGNORE_CASE)
    private val PORCENTO_RE = Regex("""(\d{1,3})\s*%""")
    private val PACOTES_PROIBIDOS = listOf(
        "com.whatsapp", "com.whatsapp.w4b", "org.telegram.messenger",
        "org.telegram.messenger.web", "com.instagram.android", "com.facebook.katana",
        "com.facebook.orca", "com.google.android.apps.messaging", "com.android.mms",
        "com.samsung.android.messaging", "com.twitter.android", "com.snapchat.android"
    )

    private fun p(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /**
     * Build novo instalado = contadores zerados (mede só o turno atual).
     * Evita somar números de versões diferentes no mesmo histórico.
     */
    fun verificarVersao(ctx: Context) {
        val atual = try {
            ctx.packageManager.getPackageInfo(ctx.packageName, 0).lastUpdateTime
        } catch (_: Exception) {
            0L
        }
        if (atual == 0L) return
        val salvo = p(ctx).getLong("apk_update", 0L)
        if (salvo != atual) {
            p(ctx).edit()
                .putLong("apk_update", atual)
                .putBoolean("ativo", false)
                .putLong("fim", 0L)
                .putLong("cooldown_ate", 0L)
                .putInt("videos", 0).putInt("cliques", 0)
                .putInt("ads", 0).putInt("recompensas", 0).putInt("secoes", 0)
                .putString("historico", "")
                .apply()
        }
    }

    // ------------------------------------------------------------------
    // ESTADO
    // ------------------------------------------------------------------
    fun ativo(ctx: Context): Boolean {
        if (!p(ctx).getBoolean("ativo", false)) return false
        if (System.currentTimeMillis() >= p(ctx).getLong("fim", 0L)) {
            // Ciclos infinitos e renováveis: se as condições permitirem, renova o turno
            // automaticamente em vez de parar (cadeia completa, dia após dia).
            if (CopilotSettings.tarefasAuto && !CopilotCoreState.isSystemPaused && !energiaBaixa(ctx)) {
                iniciar(ctx, DURACAO_PADRAO_MIN)
                log(ctx, "TURNO RENOVADO · ${DURACAO_PADRAO_MIN}min · ciclo infinito")
                LivingMemory.registrar(ctx, "TURNO", "Turno renovado automaticamente (ciclo infinito).")
                return true
            }
            parar(ctx, "turno concluído")
            return false
        }
        return true
    }

    fun iniciar(ctx: Context, minutos: Int = DURACAO_PADRAO_MIN): Boolean {
        HumanIdleWatcher.marcarAutonomia()
        val agora = System.currentTimeMillis()
        p(ctx).edit()
            .putBoolean("ativo", true)
            .putLong("inicio", agora)
            .putLong("fim", agora + minutos * 60_000L)
            .putInt("videos", 0)
            .putInt("cliques", 0)
            .putInt("ads", 0)
            .putInt("recompensas", 0)
            .putInt("secoes", 0)
            .putLong("ultima_acao", 0L)
            .putLong("ultimo_swipe", 0L)
            .putInt("sem_arvore", 0)
            .apply()
        log(ctx, "TURNO INICIADO · ${minutos}min · alvo: ${TarefasAutomaticas.rotuloGenerico(ctx)}")
        LivingMemory.registrar(ctx, "TURNO", "Turno autônomo iniciado por ${minutos} min.")
        return true
    }

    fun parar(ctx: Context, motivo: String = "parado") {
        HumanIdleWatcher.marcarFimAutonomia()
        if (!p(ctx).getBoolean("ativo", false)) return
        val resumo = statusCurto(ctx)
        p(ctx).edit()
            .putBoolean("ativo", false)
            .putString("resumo", resumo)
            .putLong("cooldown_ate", System.currentTimeMillis() + 10 * 60_000L)
            .apply()
        log(ctx, "TURNO ENCERRADO · $motivo · $resumo")
        LivingMemory.registrar(ctx, "TURNO", "Turno encerrado ($motivo): $resumo")
        ScreenEventLog.registrar("TAREFA", "turno encerrado · $resumo")
    }

    fun registrarAd(ctx: Context) {
        if (!p(ctx).getBoolean("ativo", false)) return
        p(ctx).edit().putInt("ads", p(ctx).getInt("ads", 0) + 1).apply()
        log(ctx, "ANÚNCIO FECHADO · total ${p(ctx).getInt("ads", 0)}")
    }

    fun minutosRestantes(ctx: Context): Long {
        val fim = p(ctx).getLong("fim", 0L)
        return ((fim - System.currentTimeMillis()) / 60_000L).coerceAtLeast(0)
    }

    fun statusCurto(ctx: Context): String {
        val pref = p(ctx)
        return "vídeos ${pref.getInt("videos", 0)} · anúncios ${pref.getInt("ads", 0)} · " +
            "recompensas ${pref.getInt("recompensas", 0)} · cliques ${pref.getInt("cliques", 0)} · " +
            "seções ${pref.getInt("secoes", 0)} · missões 100% ${pref.getInt("missoes_100", 0)}"
    }

    private fun energiaBaixa(ctx: Context): Boolean {
        val nivel = AdaptiveBatteryGovernor.getBatteryLevel(ctx)
        return nivel in 0..20
    }

    /** Verdadeiro quando algum app está tocando áudio/vídeo em mídia (música, YouTube etc.). */
    private fun midiaTocando(ctx: Context): Boolean = try {
        val am = ctx.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager
        am.isMusicActive
    } catch (_: Exception) {
        false
    }

    private fun motivoPausa(ctx: Context): String? = when {
        !CopilotSettings.tarefasAuto -> "tarefas automáticas desligadas"
        CopilotCoreState.isSystemPaused -> "sistema pausado"
        energiaBaixa(ctx) -> "bateria baixa (<=20%)"
        else -> null
    }

    fun status(ctx: Context): String {
        val pref = p(ctx)
        if (!pref.getBoolean("ativo", false)) {
            val r = pref.getString("resumo", "").orEmpty()
            val pausa = motivoPausa(ctx)
            val base = if (r.isBlank()) "Turno parado · ${TarefasAutomaticas.status(ctx)}" else "Turno parado · último: $r"
            return if (pausa != null) "$base · pausa: $pausa" else base
        }
        val pausa = motivoPausa(ctx)
        val base = "Trabalhando · ${minutosRestantes(ctx)}min restantes · ${statusCurto(ctx)}"
        return if (pausa != null) "$base · aguardando: $pausa" else base
    }

    fun mapaAprendido(ctx: Context): String {
        val mapa = p(ctx).getString("mapa", "{}").orEmpty()
        return try {
            val json = JSONObject(mapa)
            val chaves = json.keys().asSequence().toList()
            if (chaves.isEmpty()) "Nada estudado ainda."
            else chaves.take(12).joinToString(" · ") { "$it (${json.optInt(it)})" }
        } catch (_: Exception) {
            "Mapa em construção."
        if (CopilotCoreState.isSystemPaused) {
            logUmaVez(ctx, "pausado", "ciclo em espera · sistema pausado")
            p(ctx).edit().putString("motivo_pausa", "sistema pausado").apply()
            return
        }
        // Modo livre: nunca age sozinho; para qualquer turno em andamento.
        if (ModosTrabalho.ehLivre(ctx)) {
            if (ativo(ctx)) parar(ctx, "modo livre")
            logUmaVez(ctx, "modo_livre", "modo livre · mascote observa sem tocar")
            p(ctx).edit().putString("motivo_pausa", "modo livre (normal)").apply()
            return
        }
        if (!CopilotSettings.tarefasAuto) {
            logUmaVez(ctx, "desligado", "ciclo em espera · tarefas automáticas desligadas")
            p(ctx).edit().putString("motivo_pausa", "tarefas automáticas desligadas").apply()
            return
        }
        // Humano em app pessoal (YouTube, música, etc.): não interfere nem reabre apps.
        val pkgAtual = svc.rootInActiveWindow?.packageName?.toString()
        if (pkgAtual != null && AdSweeper.ehAppPessoal(pkgAtual)) {
            if (ativo(ctx)) parar(ctx, "app pessoal em uso")
            return
        }
        if (energiaBaixa(ctx)) {
            logUmaVez(ctx, "energia", "ciclo em espera · bateria baixa (<=20%) para proteger autonomia")
            p(ctx).edit().putString("motivo_pausa", "bateria baixa (<=20%)").apply()
            return
        }
        p(ctx).edit().remove("motivo_pausa").apply()
        }
        batida(ctx)
        val raiz = svc.rootInActiveWindow
        val pkg = raiz?.packageName?.toString()
        if (pkg != null && AdSweeper.ehAppPessoal(pkg)) {
            if (ativo(ctx)) CicloTrabalho.parar(ctx, "modo humano")
            return
        }

        // 0) Nunca age dentro de mensageiros/redes sociais (link nunca é enviado)
        if (pkg != null && PACOTES_PROIBIDOS.any { pkg.startsWith(it) }) {
            logUmaVez(ctx, "proibido", "app de mensagem na tela · não toco em nada e volto ao trabalho")
            val ultimo = p(ctx).getLong("ultima_reabertura", 0L)
            if (ativo(ctx) && System.currentTimeMillis() - ultimo > COOLDOWN_REABRIR_MS) {
                p(ctx).edit().putLong("ultima_reabertura", System.currentTimeMillis()).apply()
                TarefasAutomaticas.iniciar(ctx)
            }
            return
        }

        // 1) Fora do app alvo
        if (pkg == null || !pkg.startsWith(alvo.substringBeforeLast('.', alvo))) {
            // Música/vídeo tocando (mesmo sem toque na tela) = humano presente: nunca relança app por cima
            if (midiaTocando(ctx)) {
                logUmaVez(ctx, "midia", "áudio/vídeo ativo · não reabro o app de recompensas por cima")
                return
            }
            if (ativo(ctx) && HumanIdleWatcher.segundosSemHumano() >= 120) {
                val ultimo = p(ctx).getLong("ultima_reabertura", 0L)
                if (System.currentTimeMillis() - ultimo > COOLDOWN_REABRIR_MS) {
                    p(ctx).edit().putLong("ultima_reabertura", System.currentTimeMillis()).apply()
                    val msg = TarefasAutomaticas.iniciar(ctx)
                    log(ctx, "REABRINDO APP ALVO · $msg")
                }
            }
            return
        }

        // 2) Auto-início quando o app alvo está em primeiro plano
        if (!ativo(ctx)) {
            val cooldown = p(ctx).getLong("cooldown_ate", 0L)
            if (System.currentTimeMillis() < cooldown) return
            iniciar(ctx, DURACAO_PADRAO_MIN)
        }
        if (raiz == null) return

        // 3) Anúncio em cena: deixa o AdSweeper cuidar (espera + fechar)
        if (AdSweeper.emEspera()) {
            logUmaVez(ctx, "ad", "anúncio em cena · aguardando fechamento seguro")
            return
        }

        val agora = System.currentTimeMillis()
        val ultimaAcao = p(ctx).getLong("ultima_acao", 0L)

        // BOOST: ciclos mais rápidos para acelerar a coleta de recompensas.
        val intervaloAcao = if (CopilotSettings.modoBoost) 800L else INTERVALO_ACAO_MS
        val janelaDedupe = if (CopilotSettings.modoBoost) 15_000L else 90_000L
        val intervaloSwipe = if (CopilotSettings.modoBoost) 12_000L else INTERVALO_SWIPE_MS

        // 4) ESTUDO: varre a tela e alimenta o mapa
        val nos = varrer(raiz)
        aprenderTela(ctx, nos)
        atualizarMissoes(ctx, nos)

        val textoBase = nos.joinToString(" ") { it.label }.lowercase()
        val ultimoBack = p(ctx).getLong("ultimo_back", 0L)

        // 4.3) Tela parada (mesmos elementos por muito tempo) -> muda de contexto
        val assinatura = nos.filter { it.label.any { c -> c.isLetter() } && !it.label.any { c -> c.isDigit() } }
            .joinToString("|") { it.label }.hashCode()
        if (p(ctx).getInt("tela_hash", 0) == assinatura) {
            val paradas = p(ctx).getInt("tela_parada", 0) + 1
            p(ctx).edit().putInt("tela_parada", paradas).apply()
            if (paradas >= 14 && agora - ultimoBack > 45_000L && !telaDeAnuncio(nos)) {
                p(ctx).edit().putLong("ultimo_back", agora).putInt("tela_parada", 0).apply()
                svc.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK)
                log(ctx, "TELA PARADA · mudando de contexto (BACK)")
            }
        } else {
            p(ctx).edit().putInt("tela_hash", assinatura).putInt("tela_parada", 0).apply()
        }

        // 4.1) Tela de anúncio em vídeo (contagem "15s...", "seja recompensado"):
        // NUNCA toca aqui — só o AdSweeper pode fechar, após a espera segura.
        if (telaDeAnuncio(nos)) {
            logUmaVez(ctx, "ad_tela", "tela de anúncio em vídeo · aguardando o fechamento seguro")
            p(ctx).edit().putInt("telas_vazias", 0).apply()
            return
        }

        // 4.2) Tela travada (jogo/erro sem botões seguros): volta sozinho, com calma
        if (nos.size < 4) {
            val vazias = p(ctx).getInt("telas_vazias", 0) + 1
            p(ctx).edit().putInt("telas_vazias", vazias).apply()
            if (vazias >= 8 && agora - ultimoBack > 45_000L) {
                p(ctx).edit().putLong("ultimo_back", agora).putInt("telas_vazias", 0).apply()
                svc.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK)
                log(ctx, "TELA SEM SAÍDA · voltando para a tela principal do app")
            }
        } else {
            p(ctx).edit().putInt("telas_vazias", 0).apply()
        }

        // IA: decisão autônoma do assistente — coleta > missão > seção > assistir > avançar
        val focoAtual = p(ctx).getString("foco_missao", "").orEmpty()
        val acaoIA = CopilotInteligencia.escolher(
            coleta = nos.any { casa(it.label, COLETAR) && !casa(it.label, PERIGOSOS) },
            missao = focoAtual.isNotBlank(),
            secao = nos.any { casa(it.label, SECOES) && !casa(it.label, PERIGOSOS) },
            assistir = nos.any { casa(it.label, ASSISTIR) && !casa(it.label, PERIGOSOS) },
            avancar = !AdSweeper.emEspera(),
            ad = false,
            boost = CopilotSettings.modoBoost
        )
        Log.i(TAG, "IA decidiu ${acaoIA.rotulo}")

        // 5) Coleta (prioridade máxima) — cada rótulo só é tocado uma vez por janela
        if (agora - ultimaAcao >= intervaloAcao) {
            val coletar = nos.firstOrNull {
                casa(it.label, COLETAR) && !casa(it.label, PERIGOSOS) && !ehIscaDeAnuncio(it.label) &&
                    !contemContagem(it.label) && it.label.length <= 16 && podeClicar(ctx, it.label, janelaDedupe)
            }
            if (coletar != null && clicar(svc, coletar)) {
                val curto = coletar.label.length <= 16
                val pref = p(ctx)
                pref.edit()
                    .putLong("ultima_acao", agora)
                    .putInt("cliques", pref.getInt("cliques", 0) + 1)
                    .apply()
                if (curto) {
                    pref.edit().putInt("recompensas", pref.getInt("recompensas", 0) + 1).apply()
                    MissionEngine.registrar(ctx, "tarefas", 1)
                    MascotGamerProgression.addXp(ctx, 15, "AGI")
                    ScreenEventLog.registrar("TAREFA", "recompensa coletada")
                    LivingMemory.registrar(ctx, "TAREFA", "Recompensa coletada em ${TarefasAutomaticas.rotuloGenerico(ctx)}.")
                }
                log(
                    ctx,
                    if (curto) "COLETOU RECOMPENSA · \"${coletar.label}\""
                    else "TOCOU NA COLETA · \"${coletar.label}\""
                )
                return
            }
        }

        // 5.5) MISSÃO PRIORITÁRIA: a que mais paga, levada até 100%
        if (agora - ultimaAcao >= intervaloAcao) {
            val tituloFoco = p(ctx).getString("foco_missao", "").orEmpty()
            if (tituloFoco.isNotBlank()) {
                val chaveFoco = normalizar(tituloFoco).take(18)
                val idx = nos.indexOfFirst { normalizar(it.label).take(18) == chaveFoco }
                if (idx >= 0) {
                    val acao = nos.subList(idx, minOf(idx + 8, nos.size)).firstOrNull {
                        casa(it.label, ACOES_MISSAO) && !casa(it.label, PERIGOSOS) && !ehIscaDeAnuncio(it.label) && podeClicar(ctx, it.label, janelaDedupe)
                    }
                    if (acao != null && clicar(svc, acao)) {
                        p(ctx).edit()
                            .putLong("ultima_acao", agora)
                            .putInt("cliques", p(ctx).getInt("cliques", 0) + 1)
                            .putInt("missoes_acoes", p(ctx).getInt("missoes_acoes", 0) + 1)
                            .apply()
                        MissionEngine.registrar(ctx, "tarefas", 1)
                        log(ctx, "MISSÃO PRIORITÁRIA · \"$tituloFoco\" → \"${acao.label}\"")
                        return
                    }
                }
            }
        }

        // 6) Entrar em missões / tarefas / ganhos (aprende a rota)
        if (agora - ultimaAcao >= intervaloAcao) {
            val ultimaSecao = p(ctx).getString("ultima_secao", "").orEmpty()
            val ultimaSecaoMs = p(ctx).getLong("ultima_secao_ms", 0L)
            val recente = ultimaSecao.isNotBlank() && agora - ultimaSecaoMs < 180_000L
            val candidatas = nos.filter {
                casa(it.label, SECOES) && !casa(it.label, PERIGOSOS) && !ehIscaDeAnuncio(it.label) &&
                    it.label.length in 3..32 && !contemContagem(it.label) && podeClicar(ctx, it.label, janelaDedupe)
            }
            // Raciocínio: prioriza a seção que mais rendeu; se foi a última usada,
            // escolhe a segunda melhor para não girar em círculos.
            // Com plano ativo, prioriza a página de missões/recompensas (onde o plano é executado).
            val planoAtivo = p(ctx).getString("foco_missao", "").orEmpty().isNotBlank()
            fun bonusPlano(label: String): Int {
                if (!planoAtivo) return 0
                val t = label.lowercase()
                return when {
                    t.contains("miss") || t.contains("mission") -> 4
                    t.contains("tarefa") || t.contains("task") -> 3
                    t.contains("ganho") || t.contains("recompensa") || t.contains("reward") -> 2
                    t.contains("bônus") || t.contains("bonus") || t.contains("baú") || t.contains("bau") -> 1
                    else -> 0
                }
            }
            val ordenadas = candidatas.sortedByDescending {
                p(ctx).getInt("setups_" + normalizar(it.label), 0) + bonusPlano(it.label) * 10
            }
            val secao = (if (recente) ordenadas.firstOrNull {
                normalizar(it.label) != normalizar(ultimaSecao)
            } else null) ?: ordenadas.firstOrNull()
            if (secao != null && clicar(svc, secao)) {
                val chave = normalizar(secao.label)
                p(ctx).edit()
                    .putLong("ultima_acao", agora)
                    .putString("ultima_secao", secao.label)
                    .putLong("ultima_secao_ms", agora)
                    .putInt("cliques", p(ctx).getInt("cliques", 0) + 1)
                    .putInt("setups_$chave", p(ctx).getInt("setups_$chave", 0) + 1)
                    .putInt("secoes", p(ctx).getInt("secoes", 0) + 1)
                    .apply()
                MissionEngine.registrar(ctx, "cmds", 1)
                ScreenEventLog.registrar("TAREFA", "seção: ${secao.label}")
                log(ctx, "ENTROU NA SEÇÃO · \"${secao.label}\" (rota aprendida)")
                return
            }
        }

        // 7) Assistir tarefa de vídeo
        if (agora - ultimaAcao >= intervaloAcao) {
            val assistir = nos.firstOrNull {
                casa(it.label, ASSISTIR) && !casa(it.label, PERIGOSOS) && !ehIscaDeAnuncio(it.label) && podeClicar(ctx, it.label, janelaDedupe)
            }
            if (assistir != null && clicar(svc, assistir)) {
                p(ctx).edit()
                    .putLong("ultima_acao", agora)
                    .putLong("ultimo_swipe", agora)
                    .putInt("cliques", p(ctx).getInt("cliques", 0) + 1)
                    .apply()
                MissionEngine.registrar(ctx, "cmds", 1)
                log(ctx, "INICIOU VÍDEO DE TAREFA · \"${assistir.label}\" · aguardando o vídeo terminar antes de avançar")
                return
            }
        }

        // 9) Tela de detalhes/informação de missão ou recompensa: nada a coletar aqui →
        //    volta para a lista depois de ~45s parado (senão o ciclo trava nessa tela).
        val ultimaAcaoFinal = p(ctx).getLong("ultima_acao", 0L)
        val ultimoBackFinal = p(ctx).getLong("ultimo_back", 0L)
        val textoDetalhe = nos.joinToString(" ") { it.label.lowercase() }
        val telaDeInfo = listOf(
            "detalhe", "descri", "regras", "informa", "recompensa de missão",
            "missão concluída", "missao concluida", "detalhes da tarefa"
        ).any { textoDetalhe.contains(it) }
        if (telaDeInfo && agora - ultimaAcaoFinal > 45_000L && agora - ultimoBackFinal > 45_000L && !telaDeAnuncio(nos)) {
            p(ctx).edit().putLong("ultimo_back", agora).apply()
            svc.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK)
            log(ctx, "TELA DE DETALHES · voltando para a lista de missões")
        }

        // 8) Feed: avança um vídeo a cada ~15s — só em telas de vídeo/feed,
        //    nunca em páginas de lista de tarefas (lá o certo é clicar em missão).
        val texto = nos.joinToString(" ") { it.label.lowercase() }
        val ehLista = nos.size > 40 || texto.contains("detalhes de recompensa") ||
            texto.contains("tarefas especiais") || texto.contains("centro de tarefas")
        val ultimoSwipe = p(ctx).getLong("ultimo_swipe", 0L)
        if (!ehLista && agora - ultimoSwipe >= intervaloSwipe) {
            val dm = svc.resources.displayMetrics
            val w = dm.widthPixels.toFloat()
            val h = dm.heightPixels.toFloat()
            svc.performSwipe(w * 0.5f, h * 0.80f, w * 0.5f, h * 0.22f, 320L)
            p(ctx).edit()
                .putLong("ultimo_swipe", agora)
                .putLong("ultima_acao", agora)
                .putInt("videos", p(ctx).getInt("videos", 0) + 1)
                .apply()
            MissionEngine.registrar(ctx, "cmds", 1)
            log(ctx, "VÍDEO AVANÇADO · total ${p(ctx).getInt("videos", 0)} · nós na tela: ${nos.size}")
        }
    }

    // ------------------------------------------------------------------
    // ÁRVORE / APRENDIZADO
    // ------------------------------------------------------------------
    private data class No(val label: String, val node: AccessibilityNodeInfo)

    private fun varrer(raiz: AccessibilityNodeInfo): List<No> {
        val out = ArrayList<No>(48)
        val fila = ArrayDeque<Pair<AccessibilityNodeInfo, Int>>()
        fila.add(raiz to 0)
        var visitados = 0
        while (fila.isNotEmpty() && visitados < 400) {
            val (n, prof) = fila.removeFirst()
            visitados++
            val texto = n.text?.toString()?.trim().orEmpty()
            val desc = n.contentDescription?.toString()?.trim().orEmpty()
            val rotulo = (texto.ifBlank { desc }).replace("\n", " ").trim()
            if (rotulo.isNotEmpty() && rotulo.length <= 48) out.add(No(rotulo, n))
            if (prof < 12) for (i in 0 until n.childCount) n.getChild(i)?.let { fila.add(it to prof + 1) }
        }
        return out
    }

    private fun aprenderTela(ctx: Context, nos: List<No>) {
        val pref = p(ctx)
        val mapa = try {
            JSONObject(pref.getString("mapa", "{}").orEmpty())
        } catch (_: Exception) {
            JSONObject()
        }
        var mudou = false
        val relevantes = nos.asSequence()
            .map { normalizar(it.label) }
            .filter { it.length in 3..28 }
            .distinct()
            .take(12)
            .toList()
        relevantes.forEach { chave ->
            if (!mapa.has(chave)) {
                mapa.put(chave, 1)
                mudou = true
                if (mapa.length() <= 25) {
                    LivingMemory.registrar(ctx, "PLATAFORMA", "Elemento novo mapeado: \"$chave\".")
                    log(ctx, "APRENDEU ELEMENTO · \"$chave\"")
                }
            } else {
                mapa.put(chave, mapa.optInt(chave) + 1)
                mudou = true
            }
        }
        if (mudou) {
            // Mantém o mapa enxuto (250 entradas no máximo)
            if (mapa.length() > 250) {
                val chaves = mapa.keys().asSequence().toList()
                chaves.drop(150).forEach { mapa.remove(it) }
            }
            pref.edit().putString("mapa", mapa.toString()).apply()
        }
    }

    // ------------------------------------------------------------------
    // MISSÕES: LER A TELA, PONTUAR POR RETORNO E ESCOLHER A PRIORITÁRIA
    // ------------------------------------------------------------------
    private fun valorEmPontos(moeda: String): Double {
        val t = moeda.lowercase().replace(" ", "")
        val num = t.replace(Regex("""[^\d,.]"""), "").replace(",", ".")
        val n = num.toDoubleOrNull() ?: 0.0
        return when {
            t.startsWith("r$") -> n * 100.0          // centavos
            t.contains("k") || t.contains("mil") -> n * 1000.0
            else -> n
        }
    }

    /** Lê da tela as missões com valor e progresso, e escolhe a de melhor retorno. */
    private fun atualizarMissoes(ctx: Context, nos: List<No>) {
        val pref = p(ctx)
        val mapa = try {
            JSONObject(pref.getString("missoes", "{}").orEmpty())
        } catch (_: Exception) {
            JSONObject()
        }
        var mudou = false
        val agora = System.currentTimeMillis()

        nos.forEachIndexed { i, no ->
            val titulo = no.label
            if (titulo.length !in 5..48) return@forEachIndexed
            if (casa(titulo, PERIGOSOS)) return@forEachIndexed

            var feito = -1
            var alvo = -1
            PROGRESSO_RE.find(titulo)?.let { m ->
                feito = m.groupValues[1].toIntOrNull() ?: -1
                alvo = m.groupValues[2].toIntOrNull() ?: -1
            }
            if (feito < 0) {
                PORCENTO_RE.find(titulo)?.let { m ->
                    val pct = m.groupValues[1].toIntOrNull() ?: -1
                    if (pct in 0..100) {
                        alvo = 100
                        feito = pct
                    }
                }
            }
            if (feito < 0) return@forEachIndexed

            // valor: no próprio texto ou nos vizinhos do mesmo cartão
            var valor = VALOR_RE.find(titulo)?.value?.let { valorEmPontos(it) } ?: 0.0
            if (valor <= 0.0) {
                for (j in (i + 1)..minOf(i + 4, nos.size - 1)) {
                    val v = VALOR_RE.find(nos[j].label)?.value ?: continue
                    valor = valorEmPontos(v)
                    break
                }
            }
            if (valor <= 0.0) return@forEachIndexed

            val restante = ((alvo - feito).toDouble() / alvo.coerceAtLeast(1)).coerceIn(0.0, 1.0)
            val perto = 1.0 + (feito.toDouble() / alvo.coerceAtLeast(1)) * 0.6 // quase pronta rende mais
            val score = valor * restante * perto

            val chave = normalizar(titulo).take(60)
            val antigo = mapa.optJSONObject(chave)
            mapa.put(chave, JSONObject().apply {
                put("titulo", titulo.take(60))
                put("feito", feito)
                put("alvo", alvo)
                put("valor", valor)
                put("score", score)
                put("ts", agora)
            })
            mudou = true

            val feita100 = alvo > 0 && feito >= alvo
            if (feita100 && antigo != null && antigo.optInt("feito", 0) < alvo) {
                pref.edit().putInt("missoes_100", pref.getInt("missoes_100", 0) + 1).apply()
                log(ctx, "MISSÃO EM 100% · \"${titulo.take(40)}\" · coleta liberada")
                LivingMemory.registrar(ctx, "MISSÃO", "Missão concluída: ${titulo.take(50)}")
                ScreenEventLog.registrar("TAREFA", "missão 100% · ${titulo.take(30)}")
                PlanoMissoes.registrarConclusao(ctx, titulo)
            }
        }

        // limpa missões antigas (mais de 6h sem aparecer)
        runCatching {
            mapa.keys().asSequence().toList().forEach { k ->
                val ts = mapa.optJSONObject(k)?.optLong("ts", 0L) ?: 0L
                if (agora - ts > 6 * 60 * 60 * 1000L) {
                    mapa.remove(k)
                    mudou = true
                }
            }
        }

        if (mudou) pref.edit().putString("missoes", mapa.toString()).apply()

        // escolhe o foco: maior score entre as que ainda não chegaram a 100%
        PlanoMissoes.reconstruir(ctx)
        var melhorTitulo = ""
        var melhorScore = 0.0
        mapa.keys().forEach { k ->
            val o = mapa.optJSONObject(k) ?: return@forEach
            val f = o.optInt("feito", 0)
            val a = o.optInt("alvo", 0)
            if (a > 0 && f >= a) return@forEach
            val s = o.optDouble("score", 0.0)
            if (s > melhorScore) {
                melhorScore = s
                melhorTitulo = o.optString("titulo", k)
            }
        }
        val focoAntigo = pref.getString("foco_missao", "").orEmpty()
        if (melhorTitulo.isNotBlank() && normalizar(melhorTitulo) != normalizar(focoAntigo)) {
            pref.edit().putString("foco_missao", melhorTitulo).putFloat("foco_score", melhorScore.toFloat()).apply()
            log(ctx, "MISSÃO PRIORITÁRIA DEFINIDA · \"${melhorTitulo.take(40)}\" (retorno ${"%.0f".format(melhorScore)})")
        } else if (melhorTitulo.isBlank() && focoAntigo.isNotBlank()) {
            pref.edit().remove("foco_missao").apply()
        }
    }

    /** Painel: missões em ordem de retorno + foco atual. */
    fun missoesResumo(ctx: Context): String {
        val pref = p(ctx)
        val mapa = try {
            JSONObject(pref.getString("missoes", "{}").orEmpty())
        } catch (_: Exception) {
            return "Sem missões lidas ainda."
        }
        if (mapa.length() == 0) return "Sem missões lidas ainda."
        val lista = mapa.keys().asSequence().mapNotNull { mapa.optJSONObject(it) }.toList()
            .sortedByDescending { it.optDouble("score", 0.0) }
        val foco = pref.getString("foco_missao", "").orEmpty()
        return lista.take(5).joinToString("\n") { o ->
            val f = o.optInt("feito"); val a = o.optInt("alvo")
            val pct = if (a > 0) (f * 100 / a) else 0
            val marca = if (o.optString("titulo").startsWith(foco.take(12))) "★ " else "• "
            "$marca${o.optString("titulo").take(34)} · $pct% · ${"%.0f".format(o.optDouble("valor"))}"
        } + "\nConcluídas em 100%: ${pref.getInt("missoes_100", 0)}"
    }

    private fun casa(label: String, chaves: List<String>): Boolean {
        val t = label.lowercase()
        return chaves.any { t.contains(it) }
    }

    /**
     * Isca de anúncio: banners/cartões que PROMETEM dinheiro/bônus e levam para
     * lojas/cassinos ("bônus grátis de R$18", "Cadastre-se agora", "Baixar Agora",
     * "Jogo responsável", "Compras no app"). NUNCA tocar — mesmo casando com SECOES.
     */
    private val ISCA_RE = Regex(
        """(?i)(grátis|gratis).{0,24}(r\$|reais|bônus|bonus|prêmio|premio)|""" +
        """(r\$|reais).{0,24}(grátis|gratis|ganhe|resgate|baixe)|""" +
        """cadastre|cadastrar|registre|registre-se|baixe agora|baixar agora|baixe grátis|""" +
        """instale agora|instalar agora|jogue agora|jogo responsável|jogo responsavel|""" +
        """compras no app|compre já|claim now|sign up|download now|""" +
        """\b\d{3}[a-z]?\.com|\.com\.br|app\.?store|play store|google play"""
    )

    private fun ehIscaDeAnuncio(label: String): Boolean = ISCA_RE.containsMatchIn(label)

    private val CONTAGEM = Regex("""\b\d{1,2}\s*s\b""")

    private fun contemContagem(texto: String): Boolean = CONTAGEM.containsMatchIn(texto.lowercase())

    /**
     * Reconhece uma tela de anúncio em vídeo pela contagem ("15s") e pelo texto
     * de recompensa. Nessa tela o ciclo não toca em NADA: só o AdSweeper age,
     * depois da espera configurada, para não abrir a loja do anunciante.
     */
    private fun telaDeAnuncio(nos: List<No>): Boolean {
        if (nos.size > 14) return false
        val juntos = nos.joinToString(" ") { it.label.lowercase() }
        if (juntos.contains("seja recompensado")) return true
        if (juntos.contains("anúncio será fechado") || juntos.contains("advertisement")) return true
        return contemContagem(juntos) && (juntos.contains("recompens") || juntos.contains("anúncio") || juntos.contains("anuncio"))
    }

    private val cliquesRecentes = HashMap<String, Long>()

    /** Evita tocar no mesmo rótulo repetidamente (o app recarrega o mesmo card). */
    private fun podeClicar(ctx: Context, label: String, janelaMs: Long = 90_000L): Boolean {
        val chave = normalizar(label)
        val agora = System.currentTimeMillis()
        val ultimo = cliquesRecentes[chave] ?: 0L
        if (agora - ultimo < janelaMs) return false
        if (cliquesRecentes.size > 200) cliquesRecentes.clear()
        cliquesRecentes[chave] = agora
        return true
    }

    private fun normalizar(s: String): String =
        s.lowercase().replace(Regex("\\s+"), " ").trim().take(28)

    private fun clicar(svc: CopilotAccessibilityService, alvo: No): Boolean {
        val dono = alvo.node.packageName?.toString()
        if (dono != null && PACOTES_PROIBIDOS.any { dono.startsWith(it) }) return false
        var n: AccessibilityNodeInfo? = alvo.node
        var prof = 0
        while (n != null && prof < 4) {
            if (n.isClickable && n.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
            n = n.parent
            prof++
        }
        val r = android.graphics.Rect()
        alvo.node.getBoundsInScreen(r)
        if (r.width() > 0 && r.height() > 0) {
            svc.performPhysicalTap(r.exactCenterX(), r.exactCenterY())
            return true
        }
        return false
    }

    private fun log(ctx: Context, texto: String) {
        Log.i(TAG, texto)
        ScreenEventLog.registrar("TAREFA", texto.take(80))
        val pref = p(ctx)
        val historico = pref.getString("historico", "").orEmpty().split('\n')
            .filter { it.isNotBlank() }.toMutableList()
        val hms = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale("pt", "BR"))
            .format(java.util.Date())
        historico.add("$hms $texto")
        while (historico.size > 60) historico.removeAt(0)
        pref.edit().putString("historico", historico.joinToString("\n")).apply()
    }

    private var ultimoLogChave = ""
    private var ultimoLogMs = 0L

    private fun logUmaVez(ctx: Context, chave: String, texto: String) {
        val agora = SystemClock.elapsedRealtime()
        if (chave == ultimoLogChave && agora - ultimoLogMs < 30_000L) return
        ultimoLogChave = chave
        ultimoLogMs = agora
        log(ctx, texto)
    }

    private var ultimaBatida = 0L

    /** Prova de vida a cada 60s: o ciclo está rodando e em que estado. */
    private fun batida(ctx: Context) {
        val agora = SystemClock.elapsedRealtime()
        if (agora - ultimaBatida < 60_000L) return
        ultimaBatida = agora
        val estado = if (ativo(ctx)) "ATIVO" else "ocioso"
        Log.i(TAG, "batida · $estado · alvo ${TarefasAutomaticas.appAlvo(ctx)}")
        if (ativo(ctx)) CicloVida.avancarDominio(ctx)
    }

    fun historico(ctx: Context, limite: Int = 12): String {
        val linhas = p(ctx).getString("historico", "").orEmpty().split('\n')
            .filter { it.isNotBlank() }
        return if (linhas.isEmpty()) "Sem ações registradas ainda."
        else linhas.takeLast(limite).joinToString("\n")
    }
}
