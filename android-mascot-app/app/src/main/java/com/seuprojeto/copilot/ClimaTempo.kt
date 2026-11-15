/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * ============================================================================
 * CLIMA & TEMPO — 100% grátis (Open-Meteo, sem chave).
 * Mantém o humano informado com tudo que precisa para sair de casa e voltar.
 * ============================================================================
 */
package com.seuprojeto.copilot

import android.content.Context
import org.json.JSONObject
import java.net.URL

object ClimaTempo {

    data class Resumo(
        val tempC: Double,
        val ventoKmh: Double,
        val codigo: Int,
        val descricao: String,
        val maxC: Double,
        val minC: Double,
        val chuvaProb: Int
    )

    private fun codigoParaTexto(c: Int): String = when (c) {
        0 -> "Céu limpo ☀️"
        1, 2, 3 -> "Parcialmente nublado ⛅"
        45, 48 -> "Neblina 🌫️"
        51, 53, 55 -> "Garoa 🌦️"
        56, 57 -> "Garoa congelante 🌨️"
        61, 63, 65 -> "Chuva 🌧️"
        66, 67 -> "Chuva congelante 🌨️"
        71, 73, 75 -> "Neve ❄️"
        77 -> "Grãos de neve 🌨️"
        80, 81, 82 -> "Pancadas de chuva 🌦️"
        85, 86 -> "Pancadas de neve 🌨️"
        95 -> "Tempestade ⛈️"
        96, 99 -> "Tempestade com granizo ⛈️"
        else -> "Tempo variável 🌤️"
    }

    fun buscar(lat: Double = -23.55, lon: Double = -46.63): Resumo? {
        return try {
            val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                "&current=temperature_2m,weather_code,wind_speed_10m" +
                "&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max" +
                "&timezone=auto&forecast_days=1"
            val json = JSONObject(URL(url).readText())
            val cur = json.getJSONObject("current")
            val daily = json.getJSONObject("daily")
            val temp = cur.getDouble("temperature_2m")
            val code = cur.getInt("weather_code")
            val vento = cur.getDouble("wind_speed_10m")
            val maxC = daily.getJSONArray("temperature_2m_max").getDouble(0)
            val minC = daily.getJSONArray("temperature_2m_min").getDouble(0)
            val chuva = daily.getJSONArray("precipitation_probability_max").getInt(0)
            Resumo(temp, vento, code, codigoParaTexto(code), maxC, minC, chuva)
        } catch (_: Exception) {
            null
        }
    }

    fun dicaSaida(r: Resumo): String {
        val sb = StringBuilder()
        sb.append("🌡️ ${r.tempC.toInt()}°C (${r.minC.toInt()}–${r.maxC.toInt()}°C) · ${r.descricao}")
        if (r.chuvaProb >= 60) sb.append("\n☔ Leve guarda-chuva (chuva ${r.chuvaProb}%).")
        if (r.ventoKmh >= 30) sb.append("\n💨 Vento forte (${r.ventoKmh.toInt()} km/h).")
        if (r.tempC <= 15) sb.append("\n🧥 Frio: casaco.")
        if (r.tempC >= 30) sb.append("\n☀️ Calor: hidrate-se.")
        return sb.toString()
    }
}