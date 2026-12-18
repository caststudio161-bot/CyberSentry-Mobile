package com.example.ui.screens

import android.content.Context
import android.content.pm.ApplicationInfo
import android.net.TrafficStats
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppNetworkUsageItem
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun NetworkMonitorScreen(
    isDesktopLayout: Boolean
) {
    val context = LocalContext.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    var currentRxKbps by remember { mutableLongStateOf(0L) }
    var currentTxKbps by remember { mutableLongStateOf(0L) }
    var totalSessionMb by remember { mutableLongStateOf(0L) }
    var rxHistory by remember { mutableStateOf(listOf(0f, 0f, 0f, 0f, 0f, 0f)) }
    var txHistory by remember { mutableStateOf(listOf(0f, 0f, 0f, 0f, 0f, 0f)) }
    var appUsageList by remember { mutableStateOf<List<AppNetworkUsageItem>>(emptyList()) }

    // Real Android TrafficStats sampling every 1.5s
    LaunchedEffect(Unit) {
        var prevRx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
        var prevTx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
        val startRx = prevRx
        val startTx = prevTx

        appUsageList = withContext(Dispatchers.IO) { readRealAppTraffic(context) }

        while (true) {
            delay(1500)
            val nowRx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
            val nowTx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
            val deltaRxKb = ((nowRx - prevRx).coerceAtLeast(0L) / 1024L * 1000L / 1500L)
            val deltaTxKb = ((nowTx - prevTx).coerceAtLeast(0L) / 1024L * 1000L / 1500L)
            prevRx = nowRx
            prevTx = nowTx
            currentRxKbps = deltaRxKb
            currentTxKbps = deltaTxKb
            totalSessionMb = ((nowRx - startRx) + (nowTx - startTx)).coerceAtLeast(0L) / (1024L * 1024L)
            rxHistory = (rxHistory.takeLast(14) + deltaRxKb.toFloat())
            txHistory = (txHistory.takeLast(14) + deltaTxKb.toFloat())
        }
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
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.NetworkCheck,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isPl) "Monitor Ruchu Sieciowego na Żywo" else "Real-Time Network Traffic Monitor",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = if (isPl) "Rzeczywiste liczniki Android TrafficStats (RX/TX)" else "Live Android TrafficStats telemetry (RX/TX)",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberCyan
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        BandwidthPill(if (isPl) "Pobieranie" else "Download", "$currentRxKbps KB/s", CyberEmerald)
                        BandwidthPill(if (isPl) "Wysyłanie" else "Upload", "$currentTxKbps KB/s", CyberCyan)
                        BandwidthPill(if (isPl) "Sesja" else "Session", "$totalSessionMb MB", CyberTextPrimary)
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = if (isPl) "Wykres przepustowości (KB/s)" else "Live Bandwidth Graph (KB/s)",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberTextSecondary
                    )
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        color = CyberObsidian,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        border = BorderStroke(1.dp, CyberBorder)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                            val maxVal = maxOf(rxHistory.maxOrNull() ?: 10f, txHistory.maxOrNull() ?: 10f, 16f)
                            val w = size.width
                            val h = size.height
                            val stepX = if (rxHistory.size > 1) w / (rxHistory.size - 1) else w

                            val rxPath = Path()
                            val txPath = Path()

                            rxHistory.forEachIndexed { index, value ->
                                val x = index * stepX
                                val y = h - (value / maxVal) * h
                                if (index == 0) rxPath.moveTo(x, y) else rxPath.lineTo(x, y)
                            }
                            txHistory.forEachIndexed { index, value ->
                                val x = index * stepX
                                val y = h - (value / maxVal) * h
                                if (index == 0) txPath.moveTo(x, y) else txPath.lineTo(x, y)
                            }

                            drawPath(rxPath, color = CyberEmerald, style = Stroke(width = 3f))
                            drawPath(txPath, color = CyberCyan, style = Stroke(width = 2.5f))
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = if (isPl) "Zainstalowane Aplikacje i Ruch Sieciowy (${appUsageList.size})" else "Installed Apps & Network Counters (${appUsageList.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = CyberTextPrimary
            )
        }

        if (appUsageList.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CyberBorder)
                ) {
                    Text(
                        text = if (isPl) {
                            "Brak aktywnego ruchu aplikacji od ostatniego uruchomienia urządzenia."
                        } else {
                            "No per-app network byte counters recorded since boot."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(appUsageList, key = { it.id }) { app ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CyberBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Security, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = app.appName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberTextPrimary
                                )
                                Text(
                                    text = app.packageName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextSecondary
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "↓ ${formatBytes(app.rxBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberEmerald,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "↑ ${formatBytes(app.txBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun readRealAppTraffic(context: Context): List<AppNetworkUsageItem> {
    val pm = context.packageManager
    return runCatching {
        pm.getInstalledApplications(0)
            .filter { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 || it.packageName == context.packageName }
            .map { app ->
                val rx = TrafficStats.getUidRxBytes(app.uid).coerceAtLeast(0L)
                val tx = TrafficStats.getUidTxBytes(app.uid).coerceAtLeast(0L)
                val label = pm.getApplicationLabel(app).toString()
                AppNetworkUsageItem(
                    id = app.packageName,
                    appName = label,
                    packageName = app.packageName,
                    rxBytes = rx,
                    txBytes = tx,
                    activeConnectionsCount = if (rx + tx > 0L) 1 else 0
                )
            }
            .sortedByDescending { it.rxBytes + it.txBytes }
            .take(25)
    }.getOrElse { emptyList() }
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> String.format(java.util.Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024L -> "${bytes / 1024L} KB"
    else -> "$bytes B"
}

@Composable
fun BandwidthPill(label: String, value: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = CyberTextSecondary)
            Spacer(Modifier.height(2.dp))
            Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = color)
        }
    }
}
