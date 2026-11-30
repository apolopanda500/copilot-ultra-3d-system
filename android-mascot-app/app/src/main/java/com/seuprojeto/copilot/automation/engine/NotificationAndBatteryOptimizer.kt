package com.seuprojeto.copilot.automation.engine

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.seuprojeto.copilot.MainActivity
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub

object NotificationAndBatteryOptimizer {

    private const val PREFS = "copilot_battery_opt_v11"
    private const val CHANNEL_ID = "copilot_live_bar_channel"
    const val NOTIFICATION_ID = 1001

    const val ACTION_TOGGLE_ECONOMIA = "com.seuprojeto.copilot.ACTION_TOGGLE_ECONOMIA"
    const val ACTION_VOZ_RAPIDA = "com.seuprojeto.copilot.ACTION_VOZ_RAPIDA"

    @Volatile
    var modoEconomiaAtivo: Boolean = false
        private set

    private var nivelBateriaInicioSessao: Int = -1
    private var timestampInicioSessaoMs: Long = 0L
    private var receiverRegistrado = false

    var onEstadoEconomiaAlterado: ((Boolean) -> Unit)? = null

    fun inicializar(context: Context) {
        val app = context.applicationContext
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        modoEconomiaAtivo = prefs.getBoolean("modo_economia_ativo", false)
        if (nivelBateriaInicioSessao < 0) {
            nivelBateriaInicioSessao = lerNivelBateriaPorcento(app)
            timestampInicioSessaoMs = System.currentTimeMillis()
        }
        // Canal/notify próprios desativados: fonte única é RealtimeNotificationCommandCenter.
        registrarReceiverNotificacao(app)
    }

    fun alternarModoEconomiaBateria(context: Context): Boolean {
        modoEconomiaAtivo = !modoEconomiaAtivo
        val app = context.applicationContext
        app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean("modo_economia_ativo", modoEconomiaAtivo).commit()
        val statusTxt = if (modoEconomiaAtivo) {
            "🔋 Economia Inteligente ATIVA (30 FPS adaptativo · IA & Voz 100% operacionais)"
        } else {
            "⚡ Desempenho Máximo ATIVO (120 FPS · Passeio livre)"
        }
        CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Modo de Energia", statusTxt)
        atualizarNotificacaoPersistente(app)
        onEstadoEconomiaAlterado?.invoke(modoEconomiaAtivo)
        return modoEconomiaAtivo
    }

    fun construirNotificacaoBarra(context: Context): Notification {
        val app = context.applicationContext
        val abrirAppIntent = Intent(app, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_SINGLE_TOP }
        val piAbrirApp = PendingIntent.getActivity(
            app, 0, abrirAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val toggleIntent = Intent(ACTION_TOGGLE_ECONOMIA).setPackage(app.packageName)
        val piToggleEconomia = PendingIntent.getBroadcast(
            app, 1, toggleIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val vozIntent = Intent(ACTION_VOZ_RAPIDA).setPackage(app.packageName)
        val piVoz = PendingIntent.getBroadcast(
            app, 2, vozIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = Intent(app, com.seuprojeto.copilot.MascotOverlayService::class.java).apply { action = "com.seuprojeto.copilot.ACTION_STOP" }
        val piStop = PendingIntent.getService(app, 3, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val batPct = lerNivelBateriaPorcento(app)
        val titulo = if (modoEconomiaAtivo) "Copilot IA · Economia Ativa ($batPct%)" else "Copilot IA · Sempre Vivo ($batPct%)"
        val subtitulo = if (modoEconomiaAtivo) "IA e Voz 100% prontas • Renderização otimizada" else "Toque 2x no mascote para falar • Mercado ao vivo"
        val labelBotaoEnergia = if (modoEconomiaAtivo) "⚡ Modo Normal" else "🔋 Economizar Bateria"

        return NotificationCompat.Builder(app, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(subtitulo)
            .setContentIntent(piAbrirApp)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(0, labelBotaoEnergia, piToggleEconomia)
            .addAction(0, "🎙️ Falar", piVoz)
            .addAction(0, "Parar", piStop)
            .build()
    }

    fun atualizarNotificacaoPersistente(context: Context) {
        // Notificação única canônica: RealtimeNotificationCommandCenter (ID 1001).
        // Evita triplicidade/competição de canais de notificação.
        runCatching { RealtimeNotificationCommandCenter.atualizarNotificacaoAgora(context.applicationContext) }
    }

    fun gerarRelatorioRealBateriaDiaADia(context: Context): String {
        val app = context.applicationContext
        val bm = app.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val pctAtual = lerNivelBateriaPorcento(app)
        val correnteMicroAmp = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) ?: 0
        val correnteMa = kotlin.math.abs(correnteMicroAmp / 1000)
        val intentBat = app.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val tempDecimos = intentBat?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val tempCelsius = tempDecimos / 10.0
        val horasDecorridas = ((System.currentTimeMillis() - timestampInicioSessaoMs) / 3_600_000.0).coerceAtLeast(0.1)
        val quedaPct = (nivelBateriaInicioSessao - pctAtual).coerceAtLeast(0)
        val mediaPorHora = "%.1f".format(quedaPct / horasDecorridas)
        val perfil = if (modoEconomiaAtivo) "Economia Inteligente (30 FPS)" else "Desempenho (120 FPS)"
        return "Bateria: $pctAtual% · Temp: ${tempCelsius}°C · Consumo: ${correnteMa}mA (~${mediaPorHora}%/h) · Perfil: $perfil"
    }

    fun lerNivelBateriaPorcento(context: Context): Int {
        val bm = context.applicationContext.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        return bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.coerceIn(0, 100) ?: 100
    }

    private fun criarCanalNotificacao(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val canal = NotificationChannel(CHANNEL_ID, "Copilot IA & Controle de Energia", NotificationManager.IMPORTANCE_LOW).apply {
                setShowBadge(false)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }
            nm.createNotificationChannel(canal)
        }
    }

    private fun registrarReceiverNotificacao(appContext: Context) {
        if (receiverRegistrado) return
        val filter = IntentFilter().apply {
            addAction(ACTION_TOGGLE_ECONOMIA)
            addAction(ACTION_VOZ_RAPIDA)
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                when (intent.action) {
                    ACTION_TOGGLE_ECONOMIA -> alternarModoEconomiaBateria(ctx)
                    ACTION_VOZ_RAPIDA -> {
                        CentralEventHub.registrar(CategoriaEvento.IA_VOZ, "Voz via Notificação", "Acionado pela barra de status.")
                        UnifiedEcosystemRouter.onAcionarVozViaNotificacao?.invoke()
                    }
                }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            appContext.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            appContext.registerReceiver(receiver, filter)
        }
        receiverRegistrado = true
    }
}
