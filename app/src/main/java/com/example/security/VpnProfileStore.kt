package com.example.security

import android.content.Context
import com.example.data.model.VpnConnectionMode
import com.example.data.model.VpnProfileConfig
import com.example.data.model.VpnProtocol
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket

class VpnProfileStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("cybersentry_vpn_prefs", Context.MODE_PRIVATE)

    fun ensureAutoProfileConfigured(): VpnProfileConfig {
        if (!prefs.getBoolean(KEY_AUTO_CONFIGURED, false)) {
            val initial = VpnProfileConfig(
                profileName = DEFAULT_PROFILE_NAME,
                autoConfigured = true,
                meshEnabled = false,
                killSwitchEnabled = true,
                customVirtualIp = "10.8.0.2",
                customDnsIp = "1.1.1.2",
                customEndpointIp = "",
                homeRouterName = "Home Fiber Router",
                homeRouterAddress = "",
                homeRouterPort = 51820,
                homeRouterLanSubnet = "192.168.1.0/24",
                connectionMode = VpnConnectionMode.SERVER,
                threatProtectionPro = true,
                doubleVpnEnabled = false,
                onionOverVpn = false,
                obfuscatedServers = false,
                darkWebMonitorEnabled = true,
                smartFirewallEnabled = true
            )
            saveConfig(initial)
            return initial
        }
        return loadConfig()
    }

    fun loadConfig(): VpnProfileConfig {
        val modeRaw = prefs.getString(KEY_MODE, VpnConnectionMode.SERVER.name) ?: VpnConnectionMode.SERVER.name
        val mode = VpnConnectionMode.entries.firstOrNull { it.name == modeRaw } ?: VpnConnectionMode.SERVER
        val protoRaw = prefs.getString(KEY_PROTOCOL, VpnProtocol.WIREGUARD.name) ?: VpnProtocol.WIREGUARD.name
        val protocol = VpnProtocol.entries.firstOrNull { it.name == protoRaw } ?: VpnProtocol.WIREGUARD
        return VpnProfileConfig(
            profileName = DEFAULT_PROFILE_NAME,
            autoConfigured = prefs.getBoolean(KEY_AUTO_CONFIGURED, true),
            protocol = protocol,
            meshEnabled = prefs.getBoolean(KEY_MESH_ENABLED, false),
            killSwitchEnabled = prefs.getBoolean(KEY_KILL_SWITCH_ENABLED, true),
            customVirtualIp = prefs.getString(KEY_CUSTOM_IP, "10.8.0.2") ?: "10.8.0.2",
            customDnsIp = prefs.getString(KEY_CUSTOM_DNS, "1.1.1.2") ?: "1.1.1.2",
            customEndpointIp = prefs.getString(KEY_CUSTOM_ENDPOINT, "") ?: "",
            homeRouterName = prefs.getString(KEY_HOME_ROUTER_NAME, "Home Fiber Router") ?: "Home Fiber Router",
            homeRouterAddress = prefs.getString(KEY_HOME_ROUTER_ADDR, "") ?: "",
            homeRouterPort = prefs.getInt(KEY_HOME_ROUTER_PORT, 51820),
            homeRouterLanSubnet = prefs.getString(KEY_HOME_ROUTER_SUBNET, "192.168.1.0/24") ?: "192.168.1.0/24",
            connectionMode = mode,
            threatProtectionPro = prefs.getBoolean(KEY_THREAT_PRO, true),
            doubleVpnEnabled = prefs.getBoolean(KEY_DOUBLE_VPN, false),
            onionOverVpn = prefs.getBoolean(KEY_ONION_VPN, false),
            obfuscatedServers = prefs.getBoolean(KEY_OBFUSCATED, false),
            darkWebMonitorEnabled = prefs.getBoolean(KEY_DARK_WEB, true),
            smartFirewallEnabled = prefs.getBoolean(KEY_SMART_FIREWALL, true)
        )
    }

    fun saveConfig(config: VpnProfileConfig) {
        prefs.edit()
            .putString(KEY_PROFILE_NAME, DEFAULT_PROFILE_NAME)
            .putBoolean(KEY_AUTO_CONFIGURED, true)
            .putString(KEY_PROTOCOL, config.protocol.name)
            .putBoolean(KEY_MESH_ENABLED, config.meshEnabled)
            .putBoolean(KEY_KILL_SWITCH_ENABLED, config.killSwitchEnabled)
            .putString(KEY_CUSTOM_IP, config.customVirtualIp)
            .putString(KEY_CUSTOM_DNS, config.customDnsIp)
            .putString(KEY_CUSTOM_ENDPOINT, config.customEndpointIp)
            .putString(KEY_HOME_ROUTER_NAME, config.homeRouterName)
            .putString(KEY_HOME_ROUTER_ADDR, config.homeRouterAddress)
            .putInt(KEY_HOME_ROUTER_PORT, config.homeRouterPort)
            .putString(KEY_HOME_ROUTER_SUBNET, config.homeRouterLanSubnet)
            .putString(KEY_MODE, config.connectionMode.name)
            .putBoolean(KEY_THREAT_PRO, config.threatProtectionPro)
            .putBoolean(KEY_DOUBLE_VPN, config.doubleVpnEnabled)
            .putBoolean(KEY_ONION_VPN, config.onionOverVpn)
            .putBoolean(KEY_OBFUSCATED, config.obfuscatedServers)
            .putBoolean(KEY_DARK_WEB, config.darkWebMonitorEnabled)
            .putBoolean(KEY_SMART_FIREWALL, config.smartFirewallEnabled)
            .apply()
    }

    fun saveSelectedServerId(serverId: String) {
        prefs.edit().putString(KEY_SELECTED_SERVER_ID, serverId).apply()
    }

    fun getSelectedServerId(): String =
        prefs.getString(KEY_SELECTED_SERVER_ID, "pl-waw") ?: "pl-waw"

    suspend fun probeEndpointLatency(host: String, port: Int = 443): Result<Int> = withContext(Dispatchers.IO) {
        val clean = host.trim()
        if (clean.isEmpty()) return@withContext Result.failure(IllegalArgumentException("Empty host"))
        val start = System.currentTimeMillis()
        try {
            Socket().use { sock ->
                sock.connect(InetSocketAddress(clean, port), 1200)
            }
            Result.success((System.currentTimeMillis() - start).toInt().coerceAtLeast(1))
        } catch (_: Exception) {
            try {
                val resolved = InetAddress.getByName(clean)
                val reachable = resolved.isReachable(900)
                val elapsed = (System.currentTimeMillis() - start).toInt().coerceAtLeast(1)
                if (reachable || resolved.hostAddress != null) Result.success(elapsed)
                else Result.failure(IllegalStateException("Unreachable"))
            } catch (err: Exception) {
                Result.failure(err)
            }
        }
    }

    suspend fun probeHomeRouter(address: String, port: Int): Result<Int> = withContext(Dispatchers.IO) {
        val cleanHost = address.trim()
        if (cleanHost.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Empty router address"))
        }
        val startMs = System.currentTimeMillis()
        try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(cleanHost, port.coerceIn(1, 65535)), 1800)
            }
            val elapsed = (System.currentTimeMillis() - startMs).toInt().coerceAtLeast(1)
            Result.success(elapsed)
        } catch (tcpErr: Exception) {
            try {
                val resolved = InetAddress.getByName(cleanHost)
                val reachable = resolved.isReachable(1400)
                val elapsed = (System.currentTimeMillis() - startMs).toInt().coerceAtLeast(1)
                if (reachable || resolved.hostAddress != null) {
                    Result.success(elapsed)
                } else {
                    Result.failure(tcpErr)
                }
            } catch (dnsErr: Exception) {
                Result.failure(dnsErr)
            }
        }
    }

    companion object {
        const val DEFAULT_PROFILE_NAME = "CyberSentryVPN"

        private const val KEY_PROFILE_NAME = "profile_name"
        private const val KEY_AUTO_CONFIGURED = "auto_configured"
        private const val KEY_MESH_ENABLED = "mesh_enabled"
        private const val KEY_KILL_SWITCH_ENABLED = "kill_switch_enabled"
        private const val KEY_CUSTOM_IP = "custom_virtual_ip"
        private const val KEY_CUSTOM_DNS = "custom_dns_ip"
        private const val KEY_CUSTOM_ENDPOINT = "custom_endpoint_ip"
        private const val KEY_HOME_ROUTER_NAME = "home_router_name"
        private const val KEY_HOME_ROUTER_ADDR = "home_router_addr"
        private const val KEY_HOME_ROUTER_PORT = "home_router_port"
        private const val KEY_HOME_ROUTER_SUBNET = "home_router_subnet"
        private const val KEY_MODE = "connection_mode"
        private const val KEY_PROTOCOL = "vpn_protocol"
        private const val KEY_SELECTED_SERVER_ID = "selected_server_id"
        private const val KEY_THREAT_PRO = "threat_protection_pro"
        private const val KEY_DOUBLE_VPN = "double_vpn_enabled"
        private const val KEY_ONION_VPN = "onion_over_vpn"
        private const val KEY_OBFUSCATED = "obfuscated_servers"
        private const val KEY_DARK_WEB = "dark_web_monitor"
        private const val KEY_SMART_FIREWALL = "smart_firewall"

        private val IPV4_REGEX = Regex(
            "^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)$"
        )

        fun isValidIpv4(ip: String): Boolean = IPV4_REGEX.matches(ip.trim())

        fun parseCidr(cidr: String): Pair<String, Int>? {
            val parts = cidr.trim().split("/")
            if (parts.size != 2) return null
            val ip = parts[0].trim()
            val prefix = parts[1].trim().toIntOrNull() ?: return null
            if (!isValidIpv4(ip) || prefix !in 0..32) return null
            return ip to prefix
        }
    }
}
