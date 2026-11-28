package com.seuprojeto.copilot.automation.engine

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.provider.Settings
import com.seuprojeto.copilot.data.memory.CategoriaEvento
import com.seuprojeto.copilot.data.memory.CentralEventHub
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

object NetworkAndVpnPilotEngine {

    /**
     * Lê o estado real de Wi-Fi, Dados Móveis, Bluetooth e Túnel VPN ativo no celular.
     */
    fun obterDiagnosticoRedeCompleto(context: Context): String {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork
        val caps = cm.getNetworkCapabilities(net)

        val tipoConexao = when {
            caps == null -> "Sem conexão"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi conectado"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Dados Móveis (4G/5G)"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Cabo Ethernet"
            else -> "Rede ativa"
        }

        val vpnAtiva = caps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
        val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val btAtivo = try {
            btManager?.adapter?.state == BluetoothAdapter.STATE_ON
        } catch (_: SecurityException) {
            false
        }

        return "📡 Rede: $tipoConexao | VPN: ${if (vpnAtiva) "Ativa (Túnel protegido)" else "Desligada"} | Bluetooth: ${if (btAtivo) "Ligado" else "Desligado"}"
    }

    /**
     * Mede a latência real (ping TCP em ms) para validar qualidade da internet.
     */
    suspend fun testarLatenciaRealMs(): String = withContext(Dispatchers.IO) {
        return@withContext try {
            val inicio = System.currentTimeMillis()
            Socket().use { socket ->
                socket.connect(InetSocketAddress("1.1.1.1", 53), 3000)
            }
            val ms = System.currentTimeMillis() - inicio
            "⚡ Ping real: ${ms}ms (Conexão respondendo)"
        } catch (_: Exception) {
            "⚠️ Sem resposta de internet externa no momento."
        }
    }

    /**
     * Abre o painel rápido flutuante do Android para ligar/desligar Wi-Fi, Dados Móveis ou Bluetooth.
     */
    fun abrirPainelConectividade(context: Context, comando: String): String {
        val low = comando.lowercase()
        return when {
            low.contains("bluetooth") -> {
                context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                CentralEventHub.registrar(CategoriaEvento.SISTEMA, "Rede", "Painel Bluetooth aberto")
                "🔵 Abrindo painel de Bluetooth."
            }
            low.contains("dados moveis") || low.contains("dados móveis") || low.contains("rede movel") || low.contains("4g") || low.contains("5g") -> {
                val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
                } else {
                    Intent(Settings.ACTION_DATA_ROAMING_SETTINGS)
                }
                context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                "📶 Abrindo controle de Dados Móveis e Internet."
            }
            else -> {
                val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    Intent(Settings.Panel.ACTION_WIFI)
                } else {
                    Intent(Settings.ACTION_WIFI_SETTINGS)
                }
                context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                "📡 Abrindo controle de Wi-Fi."
            }
        }
    }

    /**
     * Abre o cliente VPN instalado (ex: SocksLite Pro) para conectar o túnel de rede.
     */
    fun abrirClienteVpnInstalado(context: Context, pacotePreferido: String = "com.sockslitepro.net"): String {
        val pm = context.packageManager
        val launch = pm.getLaunchIntentForPackage(pacotePreferido)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        if (launch != null) {
            context.startActivity(launch)
            CentralEventHub.registrar(CategoriaEvento.SISTEMA, "VPN", "Cliente $pacotePreferido aberto")
            return "🛡️ Abrindo SocksLite Pro para ativar o túnel de rede."
        }

        // Fallback: abre configurações nativas de VPN do Android
        context.startActivity(Intent(Settings.ACTION_VPN_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        return "🛡️ SocksLite Pro não encontrado; abrindo configurações de VPN do Android."
    }
}
