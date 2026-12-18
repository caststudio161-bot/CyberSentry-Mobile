package com.example.ui.screens

import android.content.Context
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DeviceTelemetry
import com.example.security.CyberNotificationManager
import com.example.security.SecurityScannerEngine
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalStrings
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

@Composable
fun AntivirusPanelScreen(
    isDesktopLayout: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalStrings.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val prefs = remember(context) { context.getSharedPreferences("cybersentry_av_settings", Context.MODE_PRIVATE) }
    val scannerEngine = remember(context) { SecurityScannerEngine(context) }
    val notificationManager = remember(context) { CyberNotificationManager(context) }

    var isScanning by remember { mutableStateOf(false) }
    var scanProgress by remember { mutableFloatStateOf(0f) }
    var scanStatusText by remember {
        mutableStateOf(if (isPl) "Gotowy do skanowania zainstalowanych aplikacji" else "Ready to scan installed packages & system posture")
    }
    var memoryGuardEnabled by remember { mutableStateOf(prefs.getBoolean("memory_guard", true)) }
    var heuristicScannerEnabled by remember { mutableStateOf(prefs.getBoolean("heuristic", true)) }
    var puaDetectionEnabled by remember { mutableStateOf(prefs.getBoolean("pua_blocker", true)) }
    var lastScanSummary by remember { mutableStateOf<String?>(null) }
    var liveTelemetry by remember { mutableStateOf<DeviceTelemetry?>(null) }

    LaunchedEffect(Unit) {
        liveTelemetry = withContext(Dispatchers.IO) { scannerEngine.collectDeviceTelemetry() }
    }

    val runRealDeviceScan: () -> Unit = {
        if (!isScanning) {
            scope.launch {
                isScanning = true
                scanProgress = 0.2f
                scanStatusText = if (isPl) "Skanowanie rzeczywistych pakietów i uprawnień..." else "Auditing real installed packages & permissions..."
                notificationManager.notifyScanStarted(if (isPl) "Audyt Antywirusowy" else "Antivirus Audit")

                val (tel, audits) = withContext(Dispatchers.IO) {
                    val t = scannerEngine.collectDeviceTelemetry()
                    val a = scannerEngine.auditVisibleInstalledApps()
                    t to a
                }
                scanProgress = 0.85f
                liveTelemetry = tel
                val risky = audits.count { !it.verifiedSource || it.debuggable }
                val score = (100 - risky * 8 - (if (tel.rootDetected) 25 else 0) - (if (tel.adbEnabled) 5 else 0)).coerceIn(25, 100)
                scanProgress = 1.0f
                scanStatusText = if (isPl) {
                    "Zakończono: sprawdzono ${audits.size} aplikacji • Wykryte uwagi: $risky"
                } else {
                    "Complete: audited ${audits.size} installed apps • Warnings: $risky"
                }
                lastScanSummary = if (risky == 0 && !tel.rootDetected) {
                    if (isPl) "Urządzenie czyste. Sprawdzono ${audits.size} pakietów — wynik bezpieczeństwa: $score/100."
                    else "Device clean. Inspected ${audits.size} packages — security index: $score/100."
                } else {
                    if (isPl) "Znaleziono $risky niezweryfikowanych/debugowalnych aplikacji. Zalecany przegląd uprawnień."
                    else "Found $risky unverified or debuggable apps. Review permissions recommended."
                }
                notificationManager.notifyScanResults(audits.size, risky, score)
                isScanning = false
            }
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Filled.Security,
                                contentDescription = null,
                                tint = CyberEmerald,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = strings.antivirusPanelHeader,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberTextPrimary
                                )
                                Text(
                                    text = if (isPl) {
                                        "Rzeczywisty skaner pakietów Android, uprawnień i integralności OS"
                                    } else {
                                        "Live Android package auditor, permission analyzer & OS integrity guard"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberCyan
                                )
                            }
                        }

                        Surface(
                            color = CyberEmerald.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "ACTIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberEmerald,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    if (isScanning) {
                        Column {
                            LinearProgressIndicator(
                                progress = { scanProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = CyberCyan,
                                trackColor = CyberObsidian
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(text = scanStatusText, style = MaterialTheme.typography.bodySmall, color = CyberCyan)
                        }
                    } else {
                        Button(
                            onClick = runRealDeviceScan,
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_background_file_scan_btn")
                        ) {
                            Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = CyberObsidian, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isPl) "Uruchom Rzeczywisty Skan Urządzenia" else "Run Live Device Antivirus Audit",
                                color = CyberObsidian,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (lastScanSummary != null && !isScanning) {
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            color = CyberEmerald.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, CyberEmerald)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(lastScanSummary!!, style = MaterialTheme.typography.bodySmall, color = CyberEmerald)
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CyberBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    GuardSwitchRow(
                        title = if (isPl) "Ochrona Pamięci i Procesów 24/7" else "24/7 Memory & Process Guard",
                        subtitle = if (isPl) "Monitoruje aktywne procesy i uprawnienia aplikacji." else "Continuously monitors installed packages and permissions.",
                        checked = memoryGuardEnabled,
                        onCheckedChange = {
                            memoryGuardEnabled = it
                            prefs.edit().putBoolean("memory_guard", it).apply()
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = CyberBorder)
                    GuardSwitchRow(
                        title = if (isPl) "Detektor Heurystyczny Zagrożeń" else "Heuristic Threat Detector",
                        subtitle = if (isPl) "Analizuje sygnatury APK oraz podejrzane źródła instalacji." else "Analyzes APK signatures and sideloaded install sources.",
                        checked = heuristicScannerEnabled,
                        onCheckedChange = {
                            heuristicScannerEnabled = it
                            prefs.edit().putBoolean("heuristic", it).apply()
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = CyberBorder)
                    GuardSwitchRow(
                        title = if (isPl) "Blokada PUA / Spyware" else "Potentially Unwanted Apps (PUA) Blocker",
                        subtitle = if (isPl) "Ostrzega przed aplikacjami z nadmiernymi uprawnieniami." else "Flags applications with excessive sensitive permissions.",
                        checked = puaDetectionEnabled,
                        onCheckedChange = {
                            puaDetectionEnabled = it
                            prefs.edit().putBoolean("pua_blocker", it).apply()
                        }
                    )
                }
            }
        }

        liveTelemetry?.let { tel ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CyberBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Shield, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isPl) "Rzeczywisty Status Integralności Urządzenia" else "Live Hardware & OS Integrity Status",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary
                            )
                        }
                        SecurityStatusRow(
                            label = "Root / Superuser",
                            value = if (tel.rootDetected) "DETECTED" else "Not Detected (Secure)",
                            statusColor = if (tel.rootDetected) CyberCrimson else CyberEmerald
                        )
                        SecurityStatusRow(
                            label = "USB Debugging (ADB)",
                            value = if (tel.adbEnabled) "Enabled (Review)" else "Disabled (Safe)",
                            statusColor = if (tel.adbEnabled) CyberAmber else CyberEmerald
                        )
                        SecurityStatusRow(
                            label = "Screen Lock Security",
                            value = if (tel.screenLockSecure) "Active (Protected)" else "Unprotected",
                            statusColor = if (tel.screenLockSecure) CyberEmerald else CyberCrimson
                        )
                        SecurityStatusRow(
                            label = "OS Build & Patch",
                            value = "${tel.osVersion} (${tel.securityPatch})",
                            statusColor = if (tel.originalSoftwarePassed) CyberEmerald else CyberAmber
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuardSwitchRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = CyberTextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CyberObsidian,
                checkedTrackColor = CyberEmerald,
                uncheckedThumbColor = CyberTextSecondary,
                uncheckedTrackColor = CyberObsidian
            )
        )
    }
}

@Composable
private fun SecurityStatusRow(label: String, value: String, statusColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CyberObsidian, RoundedCornerShape(8.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary, fontWeight = FontWeight.Medium)
        Text(text = value, style = MaterialTheme.typography.bodySmall, color = statusColor, fontWeight = FontWeight.Bold)
    }
}
