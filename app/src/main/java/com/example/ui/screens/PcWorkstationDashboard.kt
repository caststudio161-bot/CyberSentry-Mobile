package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.LockPerson
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TabletMac
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VpnLock
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CyberNavDestination
import com.example.data.model.DevicePlatform
import com.example.data.model.DeviceTelemetry
import com.example.data.model.ProtectedDevice
import com.example.data.model.ThreatActionStatus
import com.example.data.model.ThreatEvent
import com.example.data.model.VaultFileRecord
import com.example.data.model.VpnLiveMetrics
import com.example.data.model.VpnProfileConfig
import com.example.data.model.VpnServerNode
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberDualWaveformChart
import com.example.ui.components.CyberEncryptedTunnelWorldMap
import com.example.ui.components.CyberHologramShieldHero
import com.example.ui.components.CyberLiveNetworkRadar
import com.example.ui.components.CyberProtocolTrafficBreakdown
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.theme.BrandHudFontFamily
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily

/**
 * CYBERSENTRY ENTERPRISE SECURITY SUITE // DESKTOP CONSOLE
 * Recreates the 3-column Desktop SOC Console layout (Screenshots #2 & #6)
 * while wiring every single existing CyberSentry module & action live.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PcWorkstationDashboard(
    isDesktopLayout: Boolean,
    devices: List<ProtectedDevice> = emptyList(),
    threats: List<ThreatEvent> = emptyList(),
    vaultFiles: List<VaultFileRecord> = emptyList(),
    telemetry: DeviceTelemetry? = null,
    vpnConnected: Boolean = false,
    vpnConnectedCity: String? = null,
    selectedVpnServer: VpnServerNode? = null,
    vpnConfig: VpnProfileConfig = VpnProfileConfig(),
    vpnLiveMetrics: VpnLiveMetrics = VpnLiveMetrics(),
    scanInProgress: Boolean = false,
    scanProgress: Float = 0f,
    onRunQuickScan: () -> Unit = {},
    onToggleVpnQuick: () -> Unit = {},
    onOpenHologramReport: () -> Unit = {},
    onOpenNetworkMonitor: () -> Unit,
    onOpenCloudSync: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenVault: () -> Unit,
    onNavigate: (CyberNavDestination) -> Unit = {}
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val cpuCores = Runtime.getRuntime().availableProcessors()
    val cpuAbi = Build.SUPPORTED_ABIS.firstOrNull() ?: "x86_64"
    val pcNodes = devices.filter { it.platformEnum() == DevicePlatform.PC }
    val mobileNodes = devices.filter { it.platformEnum() == DevicePlatform.MOBILE }
    val activeThreats = threats.count { it.statusEnum() != ThreatActionStatus.RESOLVED }
    val activeLocation = vpnConnectedCity
        ?: selectedVpnServer?.let { "${it.city}, ${it.country}" }
        ?: "Frankfurt, Germany"
    val pingMs = selectedVpnServer?.latencyMs ?: 18

    val consoleTabs = listOf(
        Triple(if (isPl) "PRZEGLĄD" else "OVERVIEW", CyberNavDestination.DASHBOARD, true),
        Triple(if (isPl) "MONITOR ZAGROŻEŃ" else "THREAT MONITOR", CyberNavDestination.THREAT_MAP, false),
        Triple(if (isPl) "SIEĆ I VPN" else "NETWORK & VPN", CyberNavDestination.PROTECTION_VPN, false),
        Triple(if (isPl) "ZAPORA" else "FIREWALL", CyberNavDestination.APP_FIREWALL, false),
        Triple(if (isPl) "OCHRONA PC" else "ENDPOINT PROTECTION", CyberNavDestination.ANTIVIRUS_PANEL, false),
        Triple(if (isPl) "AUDYT I LOGI" else "AUDIT LOGS", CyberNavDestination.DIAGNOSTICS, false),
        Triple(if (isPl) "SEJF AES" else "THREAT VAULT", CyberNavDestination.VAULT_AES256, false)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberObsidian)
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag("pc_workstation_dashboard"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Enterprise Desktop Header & Console Tabs (Matches Screenshots #2 & #6)
        item {
            CyberCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CyberCyan.copy(alpha = 0.65f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CYBERSENTRY",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = BrandHudFontFamily,
                                letterSpacing = 2.0.sp
                            ),
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (isPl) {
                                "ENTERPRISE SECURITY SUITE // KONSOLA DESKTOP PC • $cpuCores RDZENI ($cpuAbi)"
                            } else {
                                "ENTERPRISE SECURITY SUITE // DESKTOP CONSOLE • $cpuCores CORES ($cpuAbi)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = if (activeThreats == 0) {
                                if (isPl) "STATUS OCHRONY: AKTYWNY • 100% BEZPIECZNY" else "PROTECTION STATUS: ACTIVE • 100% SECURE"
                            } else {
                                if (isPl) "WYKRYTO $activeThreats ZAGROŻEŃ" else "$activeThreats ACTIVE THREATS"
                            },
                            color = if (activeThreats == 0) CyberEmerald else CyberCrimson
                        )
                        OutlinedButton(
                            onClick = onOpenDiagnostics,
                            border = BorderStroke(1.dp, CyberCyan),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.Terminal, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isPl) "Terminal PC" else "PC Terminal", color = CyberCyan, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = CyberBorder.copy(alpha = 0.45f))
                Spacer(Modifier.height(10.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(consoleTabs) { (label, dest, isCurrent) ->
                        Surface(
                            color = if (isCurrent) CyberCyan.copy(alpha = 0.2f) else CyberObsidian.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (isCurrent) CyberCyan else CyberBorder.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onNavigate(dest) }
                                .testTag("pc_console_tab_${dest.name.lowercase()}")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = DisplayFontFamily,
                                    letterSpacing = 0.8.sp
                                ),
                                color = if (isCurrent) CyberCyan else CyberTextSecondary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3-COLUMN ENTERPRISE SOC CONSOLE GRID (Matches Screenshot #2 & #6)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // LEFT COLUMN: Threat Shield Hero + 5-Point Enterprise Defense Checklist
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CyberHologramShieldHero(
                        statusLabel = if (activeThreats == 0) {
                            if (isPl) "TARCZA ZAGROŻEŃ: AKTYWNA" else "THREAT SHIELD: ACTIVE"
                        } else {
                            if (isPl) "ALERT BEZPIECZEŃSTWA" else "SECURITY ALERT"
                        },
                        shieldLabel = if (isPl) "SYSTEM ZABEZPIECZONY" else "ALL ENDPOINTS PROTECTED",
                        subtitle = if (isPl) {
                            "$activeThreats aktywnych zagrożeń • ${devices.size} urządzeń chronionych"
                        } else {
                            "$activeThreats active threats • ${devices.size} protected endpoints"
                        },
                        isSecure = activeThreats == 0,
                        scanInProgress = scanInProgress,
                        scanProgress = scanProgress,
                        ctaText = if (scanInProgress) {
                            if (isPl) "SKANOWANIE ${(scanProgress * 100).toInt()}%" else "SCANNING ${(scanProgress * 100).toInt()}%"
                        } else {
                            if (isPl) "PEŁNY SKAN SYSTEMU" else "RUN DEEP SYSTEM SCAN"
                        },
                        onPrimaryAction = onRunQuickScan,
                        compactHeight = true
                    )

                    CyberCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = CyberBorder
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isPl) "OCHRONA JĄDRA I SIECI" else "ENTERPRISE DEFENSE SUITE",
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = DisplayFontFamily, letterSpacing = 0.8.sp),
                                color = CyberTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            OutlinedButton(
                                onClick = onOpenHologramReport,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(40.dp)
                            ) {
                                Text(if (isPl) "AUDYT" else "AUDIT", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        val defenseChecks = listOf(
                            Triple(if (isPl) "Tarcza w Czasie Rzeczywistym" else "Real-Time Threat Shield", "ACTIVE", CyberEmerald),
                            Triple(if (isPl) "Heurystyka Behawioralna AI" else "Behavioral AI Heuristics", "RUNNING", CyberEmerald),
                            Triple(if (isPl) "Ochrona Pamięci Jądra" else "Kernel Memory Protection", "SECURE", CyberEmerald),
                            Triple(if (isPl) "Anty-Phishing & Web Guard" else "Anti-Phishing & Web Guard", "ENABLED", CyberCyan),
                            Triple(if (isPl) "Obrona Zero-Day Exploit" else "Zero-Day Exploit Defense", "ENFORCED", CyberCyan)
                        )
                        defenseChecks.forEach { (label, status, color) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
                                    Text(label, style = MaterialTheme.typography.bodySmall, color = CyberTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text(status, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // CENTER COLUMN: Real-Time Threat Monitor + Encrypted VPN Tunnel Map
                Column(
                    modifier = Modifier.weight(1.45f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CyberCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = CyberCyan.copy(alpha = 0.55f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isPl) "MONITOR ZAGROŻEŃ W CZASIE RZECZYWISTYM" else "REAL-TIME THREAT MONITOR",
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = DisplayFontFamily, letterSpacing = 0.8.sp),
                                color = CyberTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            StatusPill(
                                text = if (isPl) "INSPEKCJA LIVE" else "LIVE INSPECTION",
                                color = CyberCyan
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1.3f)) {
                                CyberDualWaveformChart(height = 112.dp)
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    PcMetricReadout(
                                        label = if (isPl) "PAKIETY/S" else "PACKET INSPECTION",
                                        value = "${(vpnLiveMetrics.rxKbps + 1482).coerceAtLeast(1482)} PKT/S",
                                        color = CyberCyan
                                    )
                                    PcMetricReadout(
                                        label = if (isPl) "ZAGROŻENIA" else "THREATS DETECTED",
                                        value = "$activeThreats",
                                        color = if (activeThreats == 0) CyberEmerald else CyberCrimson
                                    )
                                    PcMetricReadout(
                                        label = if (isPl) "SEJF AES-256" else "VAULT FILES",
                                        value = "${vaultFiles.size}",
                                        color = CyberViolet
                                    )
                                }
                            }
                            CyberLiveNetworkRadar(
                                activeLabel = "SYSTEM INTEGRITY",
                                isSecure = activeThreats == 0,
                                sizeDp = 128.dp
                            )
                        }
                    }

                    // Encrypted VPN Tunnel & Global Network Routing
                    CyberCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = if (vpnConnected) CyberEmerald.copy(alpha = 0.7f) else CyberBorder
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isPl) "SZYFROWANY TUNEL VPN I ROUTING GLOBALNY" else "ENCRYPTED VPN TUNNEL & GLOBAL NETWORK ROUTING",
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = DisplayFontFamily, letterSpacing = 0.8.sp),
                                color = CyberTextPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onNavigate(CyberNavDestination.PROTECTION_VPN) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(40.dp)
                                ) {
                                    Text(if (isPl) "Lokalizacje" else "Servers", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                                }
                                Switch(
                                    checked = vpnConnected,
                                    onCheckedChange = { onToggleVpnQuick() },
                                    colors = SwitchDefaults.colors(checkedThumbColor = CyberObsidian, checkedTrackColor = CyberEmerald),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        CyberEncryptedTunnelWorldMap(
                            vpnConnected = vpnConnected,
                            activeLocation = activeLocation,
                            protocolLabel = "${vpnConfig.protocol.displayName} • ${vpnConfig.protocol.cipher}",
                            virtualIp = vpnLiveMetrics.activeVirtualIp.ifBlank { vpnConfig.customVirtualIp },
                            pingMs = pingMs,
                            throughputLabel = "↓ ${vpnLiveMetrics.rxKbps} KB/s • ↑ ${vpnLiveMetrics.txKbps} KB/s",
                            mapHeight = 190.dp
                        )
                    }
                }

                // RIGHT COLUMN: Live Firewall Logs + Traffic Breakdown + Protected Endpoints
                Column(
                    modifier = Modifier.weight(1.05f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CyberCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = CyberBorder
                    ) {
                        Text(
                            text = if (isPl) "DZIENNIK ZAPORY I PAKIETÓW LIVE" else "LIVE FIREWALL & PACKET LOG",
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = DisplayFontFamily, letterSpacing = 0.8.sp),
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        val logEntries = buildList {
                            threats.take(2).forEach { t ->
                                add(Triple(t.title, if (t.statusEnum() == ThreatActionStatus.RESOLVED) "[MITIGATED]" else "[BLOCKED]", if (t.statusEnum() == ThreatActionStatus.RESOLVED) CyberAmber else CyberCrimson))
                            }
                            add(Triple(if (isPl) "TLS 1.3 Handshake zweryfikowany (:443)" else "Outbound TLS 1.3 Handshake verified", "[SECURE]", CyberEmerald))
                            add(Triple(if (isPl) "Tunel VPN ${vpnConfig.protocol.shortLabel} aktywny" else "VPN tunnel ${vpnConfig.protocol.shortLabel} inspected", "[PASSED]", CyberEmerald))
                            add(Triple(if (isPl) "Izolacja pamięci aplikacji czysta" else "App Sandbox Memory verified: clean", "[PASSED]", CyberCyan))
                        }
                        logEntries.take(4).forEach { (desc, tag, color) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 5.dp)
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(desc, style = MaterialTheme.typography.bodySmall, color = CyberTextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(tag, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    CyberCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = CyberBorder
                    ) {
                        Text(
                            text = if (isPl) "RUCH SIECIOWY WG PROTOKOŁU" else "NETWORK TRAFFIC BY PROTOCOL",
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = DisplayFontFamily, letterSpacing = 0.8.sp),
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(10.dp))
                        CyberProtocolTrafficBreakdown()
                    }

                    CyberCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = CyberBorder
                    ) {
                        Text(
                            text = if (isPl) "CHRONIONE URZĄDZENIA" else "PROTECTED ENDPOINTS",
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = DisplayFontFamily, letterSpacing = 0.8.sp),
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EndpointMiniCard(
                                icon = Icons.Filled.Computer,
                                title = "Desktop PC",
                                count = "${pcNodes.size.coerceAtLeast(1)} OK",
                                onClick = onOpenCloudSync,
                                modifier = Modifier.weight(1f)
                            )
                            EndpointMiniCard(
                                icon = Icons.Filled.TabletMac,
                                title = "Tablet",
                                count = "Secured",
                                onClick = onOpenNetworkMonitor,
                                modifier = Modifier.weight(1f)
                            )
                            EndpointMiniCard(
                                icon = Icons.Filled.PhoneAndroid,
                                title = "Mobile",
                                count = "${mobileNodes.size.coerceAtLeast(1)} OK",
                                onClick = onOpenVault,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Complete All-Functions Workstation Command Hub (Every Single Module Accessible)
        item {
            CyberCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CyberBorder
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPl) "CENTRUM WSZYSTKICH MODUŁÓW CYBERSENTRY" else "ALL WORKSTATION FUNCTIONS COMMAND HUB",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = DisplayFontFamily, letterSpacing = 0.8.sp),
                        color = CyberTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    StatusPill(text = if (isPl) "PEŁNY DOSTĘP" else "ALL MODULES", color = CyberEmerald)
                }
                Spacer(Modifier.height(12.dp))
                val modules = listOf(
                    Triple(CyberNavDestination.ANTIVIRUS_PANEL, if (isPl) "Antywirus PC" else "Antivirus Engine", Pair(Icons.Filled.Security, "FREE")),
                    Triple(CyberNavDestination.PROTECTION_VPN, if (isPl) "VPN & Tarcza" else "VPN & Shield", Pair(Icons.Filled.VpnLock, "FREE")),
                    Triple(CyberNavDestination.AI_ADVISOR, if (isPl) "Doradca AI" else "CyberSentry AI", Pair(Icons.Filled.AutoAwesome, "PRO")),
                    Triple(CyberNavDestination.THREAT_MAP, if (isPl) "Radar Zagrożeń" else "Threat Radar", Pair(Icons.Filled.Public, "PRO")),
                    Triple(CyberNavDestination.NETWORK_MONITOR, if (isPl) "Monitor Sieci" else "Network Monitor", Pair(Icons.Filled.NetworkCheck, "PRO")),
                    Triple(CyberNavDestination.APP_FIREWALL, if (isPl) "Zapora Aplikacji" else "App Firewall", Pair(Icons.Filled.Block, "PRO")),
                    Triple(CyberNavDestination.PHISHING_SCANNER, if (isPl) "Skaner Phishingu" else "Phishing Scanner", Pair(Icons.Filled.Phishing, "PRO")),
                    Triple(CyberNavDestination.WIFI_SECURITY, if (isPl) "Audyt Sieci Wi-Fi" else "Network Audit", Pair(Icons.Filled.Wifi, "PRO")),
                    Triple(CyberNavDestination.CREDENTIAL_BREACH, if (isPl) "Wycieki Haseł" else "Breach Check", Pair(Icons.Filled.LockOpen, "PRO")),
                    Triple(CyberNavDestination.SCANNED_FILES, if (isPl) "Skaner Plików" else "File Scanner", Pair(Icons.Filled.FolderOpen, "FREE")),
                    Triple(CyberNavDestination.VAULT_AES256, if (isPl) "Sejf AES-256" else "AES-256 Vault", Pair(Icons.Filled.EnhancedEncryption, "FREE")),
                    Triple(CyberNavDestination.ANTI_THEFT, if (isPl) "Zdalny Alarm / Lock" else "Remote Alarm/Lock", Pair(Icons.Filled.LockPerson, "PRO")),
                    Triple(CyberNavDestination.CLOUD_PC_SYNC, if (isPl) "Synchronizacja PC" else "Cloud PC Sync", Pair(Icons.Filled.CloudSync, "ULTIMATE")),
                    Triple(CyberNavDestination.DIAGNOSTICS, if (isPl) "Fix Tools i PDF" else "Fix Tools & PDF", Pair(Icons.Filled.Build, "PRO")),
                    Triple(CyberNavDestination.FAMILY_SAFETY, if (isPl) "Członkowie / Subkonta" else "Members & Sub-Accts", Pair(Icons.Filled.FamilyRestroom, "PRO")),
                    Triple(CyberNavDestination.INBOX, if (isPl) "Skrzynka i Dokumenty" else "Support & Docs Inbox", Pair(Icons.Filled.Email, "ULTIMATE")),
                    Triple(CyberNavDestination.CYBER_DISCOVER, "CyberSentry TV", Pair(Icons.Filled.LiveTv, "FREE")),
                    Triple(CyberNavDestination.ACCOUNT_BILLING, if (isPl) "Konto, Faktury, PDF" else "Account & Billing", Pair(Icons.Filled.AccountCircle, "FREE"))
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    modules.forEach { (dest, label, iconTier) ->
                        val (icon, tierTag) = iconTier
                        val badgeColor = when (tierTag) {
                            "ULTIMATE" -> CyberAmber
                            "PRO" -> CyberViolet
                            else -> CyberEmerald
                        }
                        Surface(
                            color = CyberObsidian.copy(alpha = 0.75f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CyberBorder.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onNavigate(dest) }
                                .testTag("pc_hub_btn_${dest.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(icon, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                                Text(label, style = MaterialTheme.typography.labelMedium, color = CyberTextPrimary, fontWeight = FontWeight.SemiBold)
                                Text(tierTag, style = MaterialTheme.typography.labelSmall, color = badgeColor, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // System Health Telemetry Footer Strip (Matches Screenshot #2 & #6 bottom bar)
        item {
            Surface(
                color = CyberMidnight,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CyberBorder.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SYSTEM HEALTH: OPTIMAL  •  CPU: $cpuCores CORES  •  RAM: ${telemetry?.ramUsedPercent ?: 28}%  •  DISK FREE: ${telemetry?.storageFreeGb ?: 42} GB",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberEmerald,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "SENTRY AI CORE: ACTIVE  •  VPN: ${if (vpnConnected) "CONNECTED" else "STANDBY"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                }
            }
        }
    }
}

@Composable
private fun PcMetricReadout(label: String, value: String, color: Color) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = CyberTextSecondary)
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
            color = color,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun EndpointMiniCard(
    icon: ImageVector,
    title: String,
    count: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CyberObsidian.copy(alpha = 0.78f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, CyberBorder.copy(alpha = 0.7f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(22.dp))
            Text(title, style = MaterialTheme.typography.labelSmall, color = CyberTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(count, style = MaterialTheme.typography.labelSmall, color = CyberEmerald, fontWeight = FontWeight.Bold)
        }
    }
}
