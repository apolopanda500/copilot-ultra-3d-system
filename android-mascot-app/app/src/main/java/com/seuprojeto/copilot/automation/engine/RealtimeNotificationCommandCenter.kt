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
    const val NOTIFICATION_ID = 1001
    const val ACTION_NOTIF_VOZ = "com.seuprojeto.copilot.ACTION_NOTIF_VOZ"
    const val ACTION_NOTIF_MONITOR = "com.seuprojeto.copilot.ACTION_NOTIF_MONITOR"
    const val ACTION_NOTIF_PARAR = "com.seuprojeto.copilot.ACTION_NOTIF_PARAR"
    const val ACTION_NOTIF_REPLY = "com.seuprojeto.copilot.ACTION_NOTIF_REPLY"
    const val KEY_REMOTE_CMD = "key_remote_cmd_input"

    @Volatile private var progressoAtual = -1
    @Volatile private var tituloTarefaAtual = ""
    @Volatile private var detalheTarefaAtual = ""

    fun garantirCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                nm.createNotificationChannel(NotificationChannel(CHANNEL_ID, "Copilot · Progresso e Comando", NotificationManager.IMPORTANCE_LOW).apply {
                    description = "Progresso em tempo real e ações rápidas"
                    setShowBadge(false)
                })
            }
        }
    }

    fun atualizarProgressoEmTempoReal(context: Context, titulo: String, etapa: String, porcentagem: Int) {
        progressoAtual = porcentagem.coerceIn(0, 100)
        tituloTarefaAtual = titulo
        detalheTarefaAtual = etapa
        atualizarNotificacaoAgora(context)
        if (progressoAtual >= 100) progressoAtual = -1
    }

    fun encerrarProgresso(context: Context) {
        progressoAtual = -1; tituloTarefaAtual = ""; detalheTarefaAtual = ""
        atualizarNotificacaoAgora(context)
    }

    fun construirNotificacao(context: Context): Notification {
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

        val monitorVivo = runCatching { DeviceFullMonitorAndShareBar.lerDadosModoAtual(context) }.getOrDefault("Monitor ativo")
        val titulo = if (progressoAtual >= 0) "⚡ $tituloTarefaAtual ($progressoAtual%)" else "Copilot Ativo"
        val corpo = if (progressoAtual >= 0) detalheTarefaAtual else monitorVivo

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
            .addAction(android.R.drawable.ic_media_next, "Monitor", piMonitor)
            .addAction(android.R.drawable.ic_delete, "Parar", piParar)

        if (progressoAtual >= 0) builder.setProgress(100, progressoAtual, false)
        return builder.build()
    }

    fun atualizarNotificacaoAgora(context: Context) {
        try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(NOTIFICATION_ID, construirNotificacao(context))
        } catch (_: SecurityException) { }
    }
}

class NotificationCommandReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            RealtimeNotificationCommandCenter.ACTION_NOTIF_MONITOR -> {
                DeviceFullMonitorAndShareBar.avancarMonitoramentoDispositivo(context)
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

    fun garantirCanalNotificacao(context: android.content.Context) {}
}
