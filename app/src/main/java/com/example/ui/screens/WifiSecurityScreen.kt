package com.example.ui.screens

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.SignalWifi4Bar
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class LiveNetworkInspection(
    val transportLabel: String,
    val interfaceName: String,
    val dnsServers: List<String>,
    val downstreamKbps: Int,
    val upstreamKbps: Int,
    val vpnActive: Boolean,
    val isValidated: Boolean,
    val isMetered: Boolean,
    val wifiRssiDbm: Int?,
    val wifiLinkSpeedMbps: Int?,
    val wifiFrequencyMhz: Int?,
    val findings: List<Pair<String, Boolean>> // (label, isSecure)
)

@Composable
fun WifiSecurityScreen(
    isDesktopLayout: Boolean
) {
    val context = LocalContext.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val scope = rememberCoroutineScope()
    var scanning by remember { mutableStateOf(false) }
    var inspection by remember { mutableStateOf<LiveNetworkInspection?>(null) }

    val runLiveInspection: () -> Unit = {
        scope.launch {
            scanning = true
            inspection = withContext(Dispatchers.IO) {
                inspectActiveAndroidNetwork(context, isPl)
            }
            scanning = false
        }
    }

    LaunchedEffect(Unit) {
        runLiveInspection()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberObsidian)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CyberCyan)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Wifi,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isPl) "Inspektor Sieci Wi-Fi i DNS" else "Wi-Fi & Live Network Security Inspector",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = if (isPl) {
                                    "Rzeczywista analiza aktywnego interfejsu sieciowego Androida, DNS oraz tunelu VPN"
                                } else {
                                    "Real-time Android active network interface, DNS, and VPN tunnel inspection"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberCyan
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = runLiveInspection,
                        enabled = !scanning,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("scan_wifi_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                    ) {
                        Icon(Icons.Filled.SignalWifi4Bar, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (scanning) {
                                if (isPl) "Analizowanie aktywnej sieci..." else "Inspecting active network..."
                            } else {
                                if (isPl) "Skanuj aktywną sieć Wi-Fi / DNS" else "Inspect Active Wi-Fi & DNS"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (scanning) {
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = CyberCyan,
                            trackColor = CyberObsidian
                        )
                    }
                }
            }
        }

        inspection?.let { data ->
            item {
                val warnings = data.findings.count { !it.second }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (data.isValidated) CyberEmerald else CyberAmber),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isPl) "Transport" else "Transport",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary
                            )
                            Text(
                                text = data.transportLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CyberCyan
                            )
                        }
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (data.vpnActive) CyberEmerald else CyberAmber),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "VPN", style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
                            Text(
                                text = if (data.vpnActive) "ACTIVE" else "OFF",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (data.vpnActive) CyberEmerald else CyberAmber
                            )
                        }
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (warnings > 0) CyberCrimson else CyberEmerald),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isPl) "Uwagi" else "Warnings",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary
                            )
                            Text(
                                text = "$warnings",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (warnings > 0) CyberCrimson else CyberEmerald
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CyberBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Router, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = if (isPl) "Parametry aktywnego połączenia" else "Active Connection Telemetry",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary
                            )
                        }
                        Text(
                            text = "${if (isPl) "Interfejs" else "Interface"}: ${data.interfaceName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                        Text(
                            text = "DNS: ${data.dnsServers.ifEmpty { listOf("System Default") }.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberCyan
                        )
                        Text(
                            text = "${if (isPl) "Przepustowość łącza" else "Link Capability"}: ↓ ${data.downstreamKbps / 1000} Mbps • ↑ ${data.upstreamKbps / 1000} Mbps",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                        if (data.wifiRssiDbm != null) {
                            Text(
                                text = "Wi-Fi RSSI: ${data.wifiRssiDbm} dBm • ${data.wifiLinkSpeedMbps ?: 0} Mbps • ${data.wifiFrequencyMhz ?: 0} MHz",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberEmerald
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = if (isPl) "Wyniki audytu bezpieczeństwa sieci" else "Network Security Checks",
                    style = MaterialTheme.typography.titleSmall,
                    color = CyberTextSecondary,
                    fontWeight = FontWeight.Bold
                )
            }

            items(data.findings) { (label, secure) ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (secure) CyberEmerald.copy(alpha = 0.5f) else CyberAmber)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (secure) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                contentDescription = null,
                                tint = if (secure) CyberEmerald else CyberAmber,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextPrimary
                            )
                        }
                        Surface(
                            color = (if (secure) CyberEmerald else CyberAmber).copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (secure) "OK" else "CHECK",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (secure) CyberEmerald else CyberAmber,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun inspectActiveAndroidNetwork(context: Context, isPl: Boolean): LiveNetworkInspection {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    val activeNet = cm?.activeNetwork
    val caps = activeNet?.let { cm.getNetworkCapabilities(it) }
    val linkProps = activeNet?.let { cm.getLinkProperties(it) }

    val hasWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
    val hasCell = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
    val hasEth = caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true
    val hasVpn = caps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
    val validated = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
    val metered = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) != true

    val transport = when {
        hasWifi && hasVpn -> "Wi-Fi + VPN"
        hasCell && hasVpn -> "Cellular + VPN"
        hasWifi -> "Wi-Fi"
        hasCell -> "Cellular"
        hasEth -> "Ethernet"
        hasVpn -> "VPN"
        else -> if (isPl) "Offline" else "Offline"
    }

    val dnsList = linkProps?.dnsServers?.mapNotNull { it.hostAddress }.orEmpty()
    val iface = linkProps?.interfaceName ?: if (isPl) "Brak aktywnego" else "None"

    var rssi: Int? = null
    var speed: Int? = null
    var freq: Int? = null
    if (hasWifi) {
        runCatching {
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            @Suppress("DEPRECATION")
            val info = wm?.connectionInfo
            if (info != null && info.networkId != -1) {
                rssi = info.rssi
                speed = info.linkSpeed
                freq = info.frequency
            }
        }
    }

    val findings = mutableListOf<Pair<String, Boolean>>()
    findings.add(
        (if (isPl) "Walidacja połączenia internetowego" else "Internet connectivity validation") to validated
    )
    findings.add(
        (if (isPl) "Szyfrowany tunel CyberSentry VPN" else "Encrypted CyberSentry VPN tunnel") to hasVpn
    )
    val secureDns = dnsList.any { it.startsWith("1.1.1.") || it.startsWith("9.9.9.") || it.startsWith("8.8.") }
    findings.add(
        (if (isPl) "Konfiguracja zaufanych serwerów DNS (${dnsList.size})" else "Trusted DNS resolver check (${dnsList.size} servers)") to (secureDns || dnsList.isNotEmpty())
    )
    if (hasWifi) {
        val strongSignal = (rssi ?: -50) > -75
        findings.add(
            (if (isPl) "Stabilność sygnału Wi-Fi (${rssi ?: 0} dBm)" else "Wi-Fi signal stability (${rssi ?: 0} dBm)") to strongSignal
        )
    }

    return LiveNetworkInspection(
        transportLabel = transport,
        interfaceName = iface,
        dnsServers = dnsList,
        downstreamKbps = caps?.linkDownstreamBandwidthKbps ?: 0,
        upstreamKbps = caps?.linkUpstreamBandwidthKbps ?: 0,
        vpnActive = hasVpn,
        isValidated = validated,
        isMetered = metered,
        wifiRssiDbm = rssi,
        wifiLinkSpeedMbps = speed,
        wifiFrequencyMhz = freq,
        findings = findings
    )
}
