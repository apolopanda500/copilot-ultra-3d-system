package com.seuprojeto.copilot.automation.engine

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.RemoteInput
import com.seuprojeto.copilot.MainActivity
import com.seuprojeto.copilot.ui.design.DeviceFullMonitorAndShareBar

object RealtimeNotificationCommandCenter {
    const val CHANNEL_ID = "copilot_realtime_hud_channel"
    const val CHANNEL_FGS_ID = "copilot_servico_minimo"
    const val NOTIFICATION_ID = 1001
    const val ACTION_NOTIF_VOZ = "com.seuprojeto.copilot.ACTION_NOTIF_VOZ"
    const val ACTION_NOTIF_MONITOR = "com.seuprojeto.copilot.ACTION_NOTIF_MONITOR"
    const val ACTION_NOTIF_PARAR = "com.seuprojeto.copilot.ACTION_NOTIF_PARAR"
    const val ACTION_NOTIF_REPLY = "com.seuprojeto.copilot.ACTION_NOTIF_REPLY"
    const val KEY_REMOTE_CMD = "key_remote_cmd_input"

    private val IDS_LEGADOS = listOf(1, 2, 10, 100, 101, 200, 999, 1002)

    /**
     * Quando o app está em primeiro plano a notificação fixa do serviço é
     * suprimida: nada fica preso na bandeja enquanto o usuário está no app.
     * Ao voltar para segundo plano ela é reativada (exigência do Android para
     * manter o serviço em execução).
     */
    @Volatile var notificacaoFixaSuprimida = false
        private set

    @Volatile private var progressoAtual = -1
    @Volatile private var tituloTarefaAtual = ""
    @Volatile private var detalheTarefaAtual = ""

    fun garantirCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                nm.createNotificationChannel(NotificationChannel(CHANNEL_ID, "Copilot • Progresso e Comando", NotificationManager.IMPORTANCE_LOW).apply {
                    description = "Progresso em tempo real, monitoramento e ações rápidas"
                    setShowBadge(false)
                })
            }
            // Canal mínimo: sem som, sem vibração, sem badge e sem ícone de destaque.
            if (nm.getNotificationChannel(CHANNEL_FGS_ID) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(CHANNEL_FGS_ID, "Copilot • Serviço em execução", NotificationManager.IMPORTANCE_MIN).apply {
                        description = "Mantém o mascote e os autômatos ativos em segundo plano."
                        setShowBadge(false)
                        setSound(null, null)
                        enableVibration(false)
                        setShowBadge(false)
                    }
                )
            }
        }
    }

    /** Suprime totalmente a notificação fixa (usado quando o app está em primeiro plano). */
    fun suprimirNotificacaoFixa(context: Context) {
        notificacaoFixaSuprimida = true
        try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            runCatching { nm.cancel(NOTIFICATION_ID) }
            IDS_LEGADOS.forEach { runCatching { nm.cancel(it) } }
        } catch (_: Exception) {}
    }

    /** Reativa a notificação mínima do serviço (usado ao ir para segundo plano). */
    fun reativarNotificacaoFixa(context: Context) {
        notificacaoFixaSuprimida = false
    }

    fun garantirCanalNotificacao(context: Context) = garantirCanal(context)

    fun atualizarProgressoEmTempoReal(context: Context, titulo: String, etapa: String, porcentagem: Int) {
        if (porcentagem < 0) {
            progressoAtual = -1
            tituloTarefaAtual = titulo
            detalheTarefaAtual = etapa
        } else {
            progressoAtual = porcentagem.coerceIn(0, 100)
            tituloTarefaAtual = titulo
            detalheTarefaAtual = etapa
        }
        atualizarNotificacaoAgora(context)
    }

    fun encerrarProgresso(context: Context) {
        progressoAtual = -1; tituloTarefaAtual = ""; detalheTarefaAtual = ""
        atualizarNotificacaoAgora(context)
    }

    fun construirNotificacao(context: Context): Notification = construirNotificacaoUnica(context)

    fun construirNotificacaoUnica(
        context: Context,
        tituloCustom: String? = null,
        textoCurtoCustom: String? = null,
        progressoPct: Int? = null
    ): Notification {
        garantirCanal(context)
        val flagsPi = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE else PendingIntent.FLAG_UPDATE_CURRENT
        val openIntent = Intent(context, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP }
        val piAbrir = PendingIntent.getActivity(context, 10, openIntent, flagsPi)
        val piVoz = PendingIntent.getBroadcast(context, 11, Intent(context, NotificationCommandReceiver::class.java).setAction(ACTION_NOTIF_VOZ), flagsPi)
        val piMonitor = PendingIntent.getBroadcast(context, 12, Intent(context, NotificationCommandReceiver::class.java).setAction(ACTION_NOTIF_MONITOR), flagsPi)
        val piParar = PendingIntent.getBroadcast(context, 13, Intent(context, NotificationCommandReceiver::class.java).setAction(ACTION_NOTIF_PARAR), flagsPi)

        val flagsReply = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE else PendingIntent.FLAG_UPDATE_CURRENT
        val piReply = PendingIntent.getBroadcast(context, 14, Intent(context, NotificationCommandReceiver::class.java).setAction(ACTION_NOTIF_REPLY), flagsReply)
        val remoteInput = RemoteInput.Builder(KEY_REMOTE_CMD).setLabel("Comando ao Copilot...").build()
        val actionReply = NotificationCompat.Action.Builder(android.R.drawable.ic_menu_send, "Comando", piReply).addRemoteInput(remoteInput).build()

        val (tituloLive, corpoLive) = runCatching {
            LiveWorkAndTokenTelemetryTracker.formatarResumoNotificacaoReal(context)
        }.getOrDefault("Copilot 3D" to "Monitor ativo")

        val progressoEfetivo = progressoPct ?: progressoAtual
        val temProgresso = progressoEfetivo in 0..99
        val titulo = tituloCustom ?: if (tituloTarefaAtual.isNotBlank()) tituloTarefaAtual else tituloLive
        val corpo = textoCurtoCustom ?: if (detalheTarefaAtual.isNotBlank()) detalheTarefaAtual else corpoLive

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(corpo)
            .setStyle(NotificationCompat.BigTextStyle().bigText(corpo))
            .setContentIntent(piAbrir)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .addAction(actionReply)
            .addAction(android.R.drawable.ic_btn_speak_now, "Voz", piVoz)
            .addAction(android.R.drawable.ic_menu_info_details, "Monitor", piMonitor)
            .addAction(android.R.drawable.ic_delete, "Parar", piParar)

        if (temProgresso) builder.setProgress(100, progressoEfetivo, false) else builder.setProgress(0, 0, false)
        return builder.build()
    }

    /**
     * Notificação estritamente mínima exigida pelo Android para manter o
     * foreground service vivo em segundo plano. Sem ações, sem som, sem
     * vibração e no canal IMPORTANCE_MIN — para não poluir a bandeja.
     */
    fun construirNotificacaoMinima(context: Context): Notification {
        garantirCanal(context)
        val flagsPi = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE else PendingIntent.FLAG_UPDATE_CURRENT
        val openIntent = Intent(context, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP }
        val piAbrir = PendingIntent.getActivity(context, 10, openIntent, flagsPi)
        val (tituloLive, _) = runCatching {
            LiveWorkAndTokenTelemetryTracker.formatarResumoNotificacaoReal(context)
        }.getOrDefault("Copilot 3D" to "Monitor ativo")
        val titulo = tituloTarefaAtual.ifBlank { tituloLive }
        return NotificationCompat.Builder(context, CHANNEL_FGS_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText("Serviço ativo em segundo plano")
            .setContentIntent(piAbrir)
            .setOngoing(true)
            .setSilent(true)
            .setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .build()
    }

    fun atualizarNotificacaoAgora(context: Context) {
        try {
            if (notificacaoFixaSuprimida) return
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            // Fonte única: cancela qualquer outra notificação do app (canal/ID duplicado).
            IDS_LEGADOS.forEach { runCatching { nm.cancel(it) } }
            runCatching {
                nm.activeNotifications?.forEach { sbn ->
                    if (sbn.id != NOTIFICATION_ID &&
                        sbn.packageName == context.packageName
                    ) {
                        runCatching { nm.cancel(sbn.tag, sbn.id) }
                    }
                }
            }
            nm.notify(NOTIFICATION_ID, construirNotificacao(context))
            try { com.seuprojeto.copilot.ui.design.DynamicIslandPillHudOverlay.atualizarConteudoPill(context) } catch (_: Exception) {}
        } catch (_: SecurityException) { }
    }
}

class NotificationCommandReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            RealtimeNotificationCommandCenter.ACTION_NOTIF_MONITOR -> {
                runCatching { DeviceFullMonitorAndShareBar.avancarMonitoramentoDispositivo(context) }
                RealtimeNotificationCommandCenter.atualizarNotificacaoAgora(context)
            }
            RealtimeNotificationCommandCenter.ACTION_NOTIF_VOZ -> {
                val launch = Intent(context, MainActivity::class.java).apply {
                    putExtra("acionar_voz_imediata", true)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                context.startActivity(launch)
            }
            RealtimeNotificationCommandCenter.ACTION_NOTIF_PARAR -> {
                runCatching { CopilotMasterStopController.pararCopilotCompletamente(context) }
            }
            RealtimeNotificationCommandCenter.ACTION_NOTIF_REPLY -> {
                val bundle = RemoteInput.getResultsFromIntent(intent)
                val cmd = bundle?.getCharSequence(RealtimeNotificationCommandCenter.KEY_REMOTE_CMD)?.toString()?.trim()
                if (!cmd.isNullOrEmpty()) {
                    runCatching { PersistentTerminalDaemon.registrarSaidaNaAba(context, 1, "[Notificação] $ $cmd") }
                    val launch = Intent(context, MainActivity::class.java).apply {
                        putExtra("comando_externo_notificacao", cmd)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    }
                    context.startActivity(launch)
                }
                RealtimeNotificationCommandCenter.atualizarNotificacaoAgora(context)
            }
        }
    }
}
