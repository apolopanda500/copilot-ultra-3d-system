/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Controle de MP3 / DJ / Mídia por voz)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * ============================================================================
 * Controla playback e volume via Android (AudioManager + teclas de mídia
 * enviadas para a sessão ativa — funciona no YouTube, Spotify, Kwai e
 * reprodutores de MP3/stream). Inclui MODO DJ: locução/hype para a festa.
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.Context
import android.media.AudioManager
import android.content.Intent
import android.view.KeyEvent

object DjController {

    private fun am(ctx: Context) = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    /** Anti-repeat: impede play/pause alternar 4x na mesma frase reconhecida. */
    private var ultimaTeclaMidia = 0L
    fun permitirTeclaMidiaAgora(): Boolean {
        val agora = System.currentTimeMillis()
        if (agora - ultimaTeclaMidia < 1_500L) return false
        ultimaTeclaMidia = agora
        return true
    }

    // ---------- Teclas de mídia (play/pause/next/prev) ----------
    fun enviarTeclaMidia(ctx: Context, keyCode: Int) {
        try {
            val audio = am(ctx)
            audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        } catch (_: Exception) {
            try {
                val intent = Intent(Intent.ACTION_MEDIA_BUTTON).apply {
                    putExtra(Intent.EXTRA_KEY_EVENT, KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
                }
                ctx.sendOrderedBroadcast(intent, null)
            } catch (_: Exception) {}
        }
    }

    fun playPause(ctx: Context) = enviarTeclaMidia(ctx, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
    fun proxima(ctx: Context) = enviarTeclaMidia(ctx, KeyEvent.KEYCODE_MEDIA_NEXT)
    fun anterior(ctx: Context) = enviarTeclaMidia(ctx, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
    fun pararMidia(ctx: Context) = enviarTeclaMidia(ctx, KeyEvent.KEYCODE_MEDIA_STOP)

    // ---------- Volume ----------
    fun volumeMais(ctx: Context) =
        am(ctx).adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)

    fun volumeMenos(ctx: Context) =
        am(ctx).adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)

    fun volumeMaximo(ctx: Context) =
        am(ctx).setStreamVolume(AudioManager.STREAM_MUSIC, am(ctx).getStreamMaxVolume(AudioManager.STREAM_MUSIC), AudioManager.FLAG_SHOW_UI)

    fun volumeMinimo(ctx: Context) =
        am(ctx).setStreamVolume(AudioManager.STREAM_MUSIC, 1, AudioManager.FLAG_SHOW_UI)

    fun volumeMudo(ctx: Context) =
        am(ctx).adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, AudioManager.FLAG_SHOW_UI)

    fun volumeNivel(ctx: Context): Int {
        val atual = am(ctx).getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = am(ctx).getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        return if (max > 0) (atual * 100) / max else 0
    }

    fun volumeDefinirPercentual(ctx: Context, pct: Int) {
        val max = am(ctx).getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val alvo = ((pct / 100.0) * max).toInt().coerceIn(0, max)
        am(ctx).setStreamVolume(AudioManager.STREAM_MUSIC, alvo, AudioManager.FLAG_SHOW_UI)
    }

    // ---------- MODO DJ ----------
    private var prefs: android.content.SharedPreferences? = null

    fun init(ctx: Context) {
        prefs = ctx.applicationContext.getSharedPreferences("copilot_dj", Context.MODE_PRIVATE)
    }

    var modoDjAtivo: Boolean
        get() = prefs?.getBoolean("modo_dj", false) ?: false
        set(v) { prefs?.edit()?.putBoolean("modo_dj", v)?.apply() }

    private val HYPE = listOf(
        "Aqui é surreal! Sobe o som!",
        "Que batida é essa, galera!",
        "Vem com tudo! O DJ chegou!",
        "Isso aqui vai ficar gravado na história!",
        "Sobe o volume que a festa é garantida!",
        "É só sucesso! Tocando o melhor do mundo!",
        "Ninguém fica sentado hoje!",
        "Segura a onda! DJ na área!",
        "A noite é nossa!",
        "Vai ficar gostoso esse áudio!"
    )

    private val VINHETA = listOf(
        "Relógio na mão: meia hora de música sem parar!",
        "Vai tocar sucesso atrás de sucesso!",
        "Vocês estão ouvindo a rádio mascote!",
        "DJ digital ao vivo, com qualidade profissional!",
        "Aqui é o sonho sonoro!"
    )

    fun vinheta(): String = VINHETA.random()
    fun hype(): String = HYPE.random()

    /** Frase de locução adaptada ao pedido ("vinheta", "galera", "madrgada" → variações). */
    fun fraseDj(pedido: String): String {
        val t = pedido.lowercase()
        return when {
            t.contains("vinheta") || t.contains("jingle") -> vinheta()
            t.contains("madrugada") || t.contains("amanhecer") -> "A madrugada é nossa! ${hype()}"
            t.contains("galera") || t.contains("publico") || t.contains("público") -> HYPE.random()
            t.contains("publico cante") -> "Canta junto com a gente! ${HYPE.random()}"
            else -> HYPE.random()
        }
    }
}
