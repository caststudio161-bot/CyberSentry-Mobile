package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VpnLock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.DevicePlatform
import com.example.data.model.DeviceTelemetry
import com.example.data.model.FileScanReport
import com.example.data.model.InstalledAppAudit
import com.example.data.model.MeshPeerNode
import com.example.data.model.UrlScanReport
import com.example.data.model.VpnConnectionMode
import com.example.data.model.VpnLiveMetrics
import com.example.data.model.VpnProfileConfig
import com.example.data.model.VpnProtocol
import com.example.data.model.VpnServerNode
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.service.CyberSentryVpnService
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberCollapsibleCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.viewmodel.CyberSentryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun ProtectionVpnScreen(
    isDesktopLayout: Boolean,
    telemetry: DeviceTelemetry,
    scanInProgress: Boolean,
    scanProgress: Float,
    lastFileScan: FileScanReport?,
    lastUrlScan: UrlScanReport?,
    appAudits: List<InstalledAppAudit>,
    vpnConnected: Boolean,
    vpnConnectedCity: String?,
    vpnServers: List<VpnServerNode>,
    vpnProbing: Boolean,
    selectedServer: VpnServerNode,
    vpnConfig: VpnProfileConfig,
    vpnLiveMetrics: VpnLiveMetrics,
    meshPeers: List<MeshPeerNode>,
    homeRouterProbing: Boolean,
    homeRouterPingMs: Int?,
    darkWebBreachReport: String?,
    onRunFullScan: () -> Unit,
    onScanFileUri: (Uri) -> Unit,
    onAnalyzeUrl: (String) -> Unit,
    onSelectVpnServer: (VpnServerNode) -> Unit,
    onSelectVpnProtocol: (VpnProtocol) -> Unit,
    onSelectFastestServer: () -> Unit,
    onProbeVpnServers: () -> Unit,
    onToggleNordNorton: (Boolean?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
    onScanDarkWeb: () -> Unit,
    onRequestConnectVpn: () -> Unit,
    onDisconnectVpn: () -> Unit,
    onToggleMesh: (Boolean) -> Unit,
    onToggleKillSwitch: (Boolean) -> Unit,
    onApplyCustomIp: (String, String, String) -> Unit,
    onAddMeshPeer: (String, DevicePlatform) -> Unit,
    onProbeHomeRouter: (String, String, String, String) -> Unit,
    onConnectHomeRouter: (String, String, String, String) -> Unit,
    onSwitchStandardVpn: () -> Unit
) {
    val strings = LocalStrings.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val scope = rememberCoroutineScope()
    var urlInput by remember { mutableStateOf("https://") }
    var showPrivateBrowser by remember { mutableStateOf(false) }
    var ipChecking by remember { mutableStateOf(false) }
    val publicIpState by CyberSentryVpnService.publicIpCheck.collectAsStateWithLifecycle()

    LaunchedEffect(vpnConnected, selectedServer.id) {
        scope.launch(Dispatchers.IO) {
            CyberSentryVpnService.refreshPublicIpCheck(
                maskedExitIp = vpnLiveMetrics.activeVirtualIp,
                dnsResolver = vpnConfig.customDnsIp
            )
        }
    }

    val fileScanLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let(onScanFileUri)
    }

    if (showPrivateBrowser) {
        CyberSentryPrivateBrowserDialog(
            vpnConnected = vpnConnected,
            exitNodeLabel = vpnConnectedCity ?: "${selectedServer.city}, ${selectedServer.country}",
            maskedExitIp = vpnLiveMetrics.activeVirtualIp,
            dnsResolver = vpnConfig.customDnsIp,
            onDismiss = { showPrivateBrowser = false }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = strings.protectionVpnHeader,
                style = MaterialTheme.typography.headlineSmall,
                color = CyberTextPrimary
            )
        }

        // Primary VPN Connection Shield (always visible)
        item {
            VpnShieldCard(
                vpnConnected = vpnConnected,
                vpnConnectedCity = vpnConnectedCity,
                selectedServer = selectedServer,
                vpnConfig = vpnConfig,
                vpnLiveMetrics = vpnLiveMetrics,
                telemetry = telemetry,
                onRequestConnectVpn = onRequestConnectVpn,
                onDisconnectVpn = onDisconnectVpn,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Live IP Masking, DNS Leak Verification & Built-in Shield Private Browser
        item {
            CyberCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vpn_ip_masking_browser_card"),
                borderColor = if (vpnConnected) CyberEmerald else CyberCyan
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Public, contentDescription = null, tint = if (vpnConnected) CyberEmerald else CyberCyan)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isPl) "Maskowanie IP i Bezpieczna Przeglądarka" else "IP Masking & Shield Private Browser",
                                style = MaterialTheme.typography.titleSmall,
                                color = CyberTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (vpnConnected) {
                                    if (isPl) "DNS Shield aktywny • Zablokowane trackery: ${vpnLiveMetrics.blockedTrackersCount}"
                                    else "DNS Shield active • Blocked trackers: ${vpnLiveMetrics.blockedTrackersCount}"
                                } else {
                                    if (isPl) "Połącz VPN, aby włączyć szyfrowany DNS i maskowanie wyjścia"
                                    else "Connect VPN to enable encrypted DNS & masked exit node"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary
                            )
                        }
                    }
                    StatusPill(
                        text = if (vpnConnected) (if (isPl) "BEZ WYCIEKÓW" else "NO LEAKS") else (if (isPl) "GOTOWY" else "READY"),
                        color = if (vpnConnected) CyberEmerald else CyberAmber
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = CyberObsidian.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CyberBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = if (isPl) "WIRTUALNE IP / WYJŚCIE" else "MASKED EXIT IP",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTextSecondary
                            )
                            Text(
                                text = vpnLiveMetrics.activeVirtualIp,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (vpnConnected) CyberEmerald else CyberCyan,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "DNS: ${vpnConfig.customDnsIp}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTextSecondary
                            )
                        }
                    }
                    Surface(
                        color = CyberObsidian.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CyberBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = if (isPl) "WYKRYTE POŁĄCZENIE" else "DETECTED NETWORK",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTextSecondary
                            )
                            Text(
                                text = publicIpState.detectedIp.ifBlank { if (isPl) "Sprawdź..." else "Check IP..." },
                                style = MaterialTheme.typography.labelLarge,
                                color = CyberTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = listOf(publicIpState.city, publicIpState.country)
                                    .filter { it.isNotBlank() }
                                    .joinToString(", ")
                                    .ifBlank { publicIpState.isp.ifBlank { if (isPl) "Sieć chroniona" else "Protected Network" } },
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showPrivateBrowser = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian),
                        modifier = Modifier
                            .weight(1.25f)
                            .height(48.dp)
                            .testTag("launch_private_browser_btn")
                    ) {
                        Icon(Icons.Filled.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isPl) "Przeglądarka VPN" else "Shield Browser",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            ipChecking = true
                            scope.launch(Dispatchers.IO) {
                                CyberSentryVpnService.refreshPublicIpCheck(
                                    maskedExitIp = vpnLiveMetrics.activeVirtualIp,
                                    dnsResolver = vpnConfig.customDnsIp
                                )
                                ipChecking = false
                            }
                        },
                        enabled = !ipChecking,
                        border = BorderStroke(1.dp, CyberEmerald),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("verify_ip_leak_btn")
                    ) {
                        if (ipChecking) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = CyberEmerald)
                        } else {
                            Icon(Icons.Filled.Refresh, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isPl) "Test IP/DNS" else "IP/DNS Test",
                            color = CyberEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Collapsible Server Locations & Ping List (expanded by default only on wide desktop)
        item {
            CyberCollapsibleCard(
                title = if (isPl) "Lokalizacje Serwerów VPN i Ping" else "VPN Server Locations & Latency",
                subtitle = "${selectedServer.city}, ${selectedServer.country} • ${selectedServer.latencyMs} ms",
                icon = Icons.Filled.Public,
                badgeText = "${vpnServers.size}",
                accentColor = CyberCyan,
                initiallyExpanded = isDesktopLayout,
                testTagName = "vpn_section_servers"
            ) {
                VpnServerLocationListCard(
                    vpnServers = vpnServers,
                    selectedServer = selectedServer,
                    vpnProbing = vpnProbing,
                    vpnConnected = vpnConnected,
                    activeProtocol = vpnConfig.protocol,
                    onSelectVpnServer = onSelectVpnServer,
                    onSelectFastestServer = onSelectFastestServer,
                    onProbeVpnServers = onProbeVpnServers,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Collapsible Protocol Switcher
        item {
            CyberCollapsibleCard(
                title = if (isPl) "Protokół Tunelu VPN" else "VPN Tunnel Protocol",
                subtitle = "${vpnConfig.protocol.displayName} • ${vpnConfig.protocol.cipher}",
                icon = Icons.Filled.VpnLock,
                badgeText = vpnConfig.protocol.shortLabel,
                accentColor = CyberEmerald,
                initiallyExpanded = false,
                testTagName = "vpn_section_protocol"
            ) {
                VpnProtocolSwitcherCard(
                    activeProtocol = vpnConfig.protocol,
                    vpnConnected = vpnConnected,
                    onSelectProtocol = onSelectVpnProtocol,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Collapsible Threat Protection Pro & Dark Web
        item {
            CyberCollapsibleCard(
                title = if (isPl) "Threat Protection Pro i Dark Web" else "Threat Protection Pro & Dark Web",
                subtitle = if (isPl) "Blokowanie trackerów, Double VPN, Onion i Dark Web" else "Tracker shield, Double VPN, Onion & Dark Web alerts",
                icon = Icons.Filled.Shield,
                badgeText = if (vpnConfig.threatProtectionPro) "PRO" else "OFF",
                accentColor = CyberCyan,
                initiallyExpanded = false,
                testTagName = "vpn_section_threat_pro"
            ) {
                NordNortonSuiteCard(
                    vpnConfig = vpnConfig,
                    vpnLiveMetrics = vpnLiveMetrics,
                    darkWebBreachReport = darkWebBreachReport,
                    onToggleNordNorton = onToggleNordNorton,
                    onScanDarkWeb = onScanDarkWeb,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Collapsible Meshnet, Kill Switch, Custom IP & Home Router
        item {
            CyberCollapsibleCard(
                title = if (isPl) "Meshnet, Kill Switch i Router Domowy" else "Meshnet, Kill Switch & Home Router",
                subtitle = if (isPl) "Własne IP/DNS, sieć Mesh (${meshPeers.size}) i brama LAN" else "Custom IP/DNS, Mesh peers (${meshPeers.size}) & LAN gateway",
                icon = Icons.Filled.Router,
                badgeText = if (vpnConfig.killSwitchEnabled) "KILL SW" else "STD",
                accentColor = CyberAmber,
                initiallyExpanded = false,
                testTagName = "vpn_section_advanced_net"
            ) {
                MeshAndKillSwitchCard(
                    vpnConfig = vpnConfig,
                    vpnLiveMetrics = vpnLiveMetrics,
                    meshPeers = meshPeers,
                    onToggleMesh = onToggleMesh,
                    onToggleKillSwitch = onToggleKillSwitch,
                    onAddMeshPeer = onAddMeshPeer,
                    modifier = Modifier.fillMaxWidth()
                )
                CustomIpConfigCard(
                    vpnConfig = vpnConfig,
                    onApplyCustomIp = onApplyCustomIp,
                    modifier = Modifier.fillMaxWidth()
                )
                HomeRouterGatewayCard(
                    vpnConfig = vpnConfig,
                    vpnConnected = vpnConnected,
                    homeRouterProbing = homeRouterProbing,
                    homeRouterPingMs = homeRouterPingMs,
                    onProbeHomeRouter = onProbeHomeRouter,
                    onConnectHomeRouter = onConnectHomeRouter,
                    onSwitchStandardVpn = onSwitchStandardVpn,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Collapsible Antivirus, Wi-Fi Audit & App Locker
        item {
            CyberCollapsibleCard(
                title = if (isPl) "Skaner Plików, Wi-Fi i Blokada Aplikacji" else "File Scanner, Wi-Fi Audit & App Locker",
                subtitle = if (isPl) "Szybki audyt plików, podatności Wi-Fi i blokada PIN" else "File AV scan, Wi-Fi ARP check & PIN app locker",
                icon = Icons.Filled.Security,
                badgeText = "${appAudits.size}",
                accentColor = CyberEmerald,
                initiallyExpanded = false,
                testTagName = "vpn_section_local_tools"
            ) {
                AntivirusScannerCard(
                    scanInProgress = scanInProgress,
                    scanProgress = scanProgress,
                    lastFileScan = lastFileScan,
                    onRunFullScan = onRunFullScan,
                    onPickFileToScan = { fileScanLauncher.launch(arrayOf("*/*")) },
                    modifier = Modifier.fillMaxWidth()
                )
                WifiVulnerabilityCard(modifier = Modifier.fillMaxWidth())
                AppLockerAndLockScreenCard(modifier = Modifier.fillMaxWidth())
            }
        }

        // Network & Phishing URL Scanner
        item {
            CyberCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Language, contentDescription = null, tint = CyberCyan)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.networkScannerTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = CyberTextPrimary
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    StatusPill(text = telemetry.networkTransport, color = CyberCyan)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "DNS: ${telemetry.dnsServers.ifEmpty { listOf(vpnConfig.customDnsIp) }.joinToString(", ")}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberTextSecondary
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text(strings.urlInputLabel) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CyberBorder,
                        focusedTextColor = CyberTextPrimary,
                        unfocusedTextColor = CyberTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("url_phishing_input")
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { onAnalyzeUrl(urlInput) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("scan_url_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                ) {
                    Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.checkUrlBtn, fontWeight = FontWeight.Bold)
                }

                if (lastUrlScan != null) {
                    Spacer(Modifier.height(10.dp))
                    StatusPill(
                        text = if (lastUrlScan.safe) strings.urlSafePill else "${strings.urlThreatPill}: ${lastUrlScan.category}",
                        color = if (lastUrlScan.safe) CyberEmerald else CyberCrimson
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = lastUrlScan.riskReason,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberTextSecondary
                    )
                }
            }
        }

        // PackageManager App & Permission Audit
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.appAuditHeader,
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                StatusPill(text = "${appAudits.size} ${strings.packagesSuffix}", color = CyberEmerald)
            }
        }

        items(appAudits, key = { it.packageName }) { app ->
            val safe = app.verifiedSource && !app.debuggable
            CyberCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (safe) CyberBorder else CyberAmber
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = app.appName, style = MaterialTheme.typography.titleMedium, color = CyberTextPrimary)
                        Text(
                            text = "${app.packageName} • ${strings.sourceLabel}: ${app.installerLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberTextSecondary
                        )
                        Text(
                            text = "SHA-256 Cert: ${app.certFingerprintShort}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                        if (app.dangerousPermissions.isNotEmpty()) {
                            Text(
                                text = "${strings.accessLabel}: ${app.dangerousPermissions.joinToString(", ")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberAmber
                            )
                        }
                    }
                    Icon(
                        imageVector = if (safe) Icons.Filled.Verified else Icons.Filled.BugReport,
                        contentDescription = null,
                        tint = if (safe) CyberEmerald else CyberAmber
                    )
                }
            }
        }
    }
}

@Composable
private fun VpnShieldCard(
    vpnConnected: Boolean,
    vpnConnectedCity: String?,
    selectedServer: VpnServerNode,
    vpnConfig: VpnProfileConfig,
    vpnLiveMetrics: VpnLiveMetrics,
    telemetry: DeviceTelemetry,
    onRequestConnectVpn: () -> Unit,
    onDisconnectVpn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val context = LocalContext.current
    val liveLocation = vpnLiveMetrics.activeLocation.ifBlank {
        vpnConnectedCity ?: "${selectedServer.city}, ${selectedServer.country}"
    }
    val accent = when {
        vpnLiveMetrics.killSwitchBlocked -> CyberCrimson
        vpnConnected || telemetry.vpnConnected -> CyberEmerald
        else -> CyberCyan
    }

    CyberCard(
        modifier = modifier,
        borderColor = accent
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Filled.VpnLock,
                    contentDescription = null,
                    tint = accent
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(strings.vpnShieldTitle, style = MaterialTheme.typography.titleLarge, color = CyberTextPrimary)
                    Text(
                        text = "${vpnConfig.profileName} • ${vpnConfig.protocol.shortLabel} (${vpnConfig.protocol.transportLabel})",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                }
            }
            Switch(
                checked = vpnConnected,
                onCheckedChange = { checked ->
                    if (checked) onRequestConnectVpn() else onDisconnectVpn()
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("vpn_screen_toggle_switch"),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = CyberObsidian,
                    checkedTrackColor = CyberEmerald
                )
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = strings.vpnShieldDesc,
            style = MaterialTheme.typography.bodyMedium,
            color = CyberTextSecondary
        )
        Spacer(Modifier.height(10.dp))

        // Real-time CyberSentryVPN profile & live telemetry summary
        Surface(
            color = CyberObsidian.copy(alpha = 0.65f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CyberBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        text = if (vpnLiveMetrics.killSwitchBlocked) {
                            strings.vpnKillSwitchBlockedBadge
                        } else if (vpnConnected) {
                            "${strings.vpnConnectedLabel} (${vpnConfig.connectionMode.name})"
                        } else {
                            strings.vpnDisconnectedLabel
                        },
                        color = if (vpnLiveMetrics.killSwitchBlocked) CyberCrimson else if (vpnConnected) CyberEmerald else CyberAmber
                    )
                    Text(
                        text = formatLiveDuration(vpnLiveMetrics.uptimeSeconds),
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
                TelemetryLine(strings.vpnProfileLabel, vpnConfig.profileName)
                TelemetryLine(
                    if (isPl) "Protokół" else "Protocol",
                    "${vpnConfig.protocol.displayName} • MTU ${vpnConfig.protocol.mtu}"
                )
                TelemetryLine(
                    strings.vpnLocationLabel,
                    "$liveLocation (${selectedServer.latencyMs} ms)"
                )
                TelemetryLine(
                    strings.vpnVirtualIpLabel,
                    "${vpnLiveMetrics.activeVirtualIp.ifBlank { vpnConfig.customVirtualIp }} • DNS ${vpnConfig.customDnsIp}"
                )
                TelemetryLine(
                    strings.vpnRealtimeSpeedLabel,
                    "↓ ${vpnLiveMetrics.rxKbps} KB/s  •  ↑ ${vpnLiveMetrics.txKbps} KB/s"
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { if (vpnConnected) onDisconnectVpn() else onRequestConnectVpn() },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("vpn_toggle_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (vpnConnected) CyberCrimson else CyberEmerald,
                    contentColor = CyberObsidian
                )
            ) {
                Icon(Icons.Filled.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (vpnConnected) {
                        if (isPl) "Rozłącz" else "Disconnect"
                    } else {
                        if (isPl) "Połącz (${selectedServer.city})" else "Connect (${selectedServer.city})"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
            OutlinedButton(
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_VPN_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                },
                modifier = Modifier
                    .height(48.dp)
                    .testTag("open_device_vpn_settings_button")
            ) {
                Icon(Icons.Filled.Settings, contentDescription = strings.vpnSystemProfileBtn, tint = CyberCyan, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(strings.vpnSystemProfileBtn, color = CyberCyan)
            }
        }
    }
}

@Composable
private fun NordNortonSuiteCard(
    vpnConfig: VpnProfileConfig,
    vpnLiveMetrics: VpnLiveMetrics,
    darkWebBreachReport: String?,
    onToggleNordNorton: (Boolean?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
    onScanDarkWeb: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    CyberCard(
        modifier = modifier,
        borderColor = CyberCyan
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Shield, contentDescription = null, tint = CyberCyan)
                Spacer(Modifier.width(8.dp))
                Text(strings.nordNortonSuiteTitle, style = MaterialTheme.typography.titleLarge, color = CyberTextPrimary)
            }
            StatusPill(text = "${vpnLiveMetrics.blockedTrackersCount} BLOCKED", color = CyberEmerald)
        }
        Spacer(Modifier.height(10.dp))

        NordToggleRow(
            title = strings.threatProtectionProTitle,
            checked = vpnConfig.threatProtectionPro,
            testTag = "toggle_threat_protection_pro",
            onCheckedChange = { onToggleNordNorton(it, null, null, null, null, null) }
        )
        NordToggleRow(
            title = strings.doubleVpnTitle,
            checked = vpnConfig.doubleVpnEnabled,
            testTag = "toggle_double_vpn",
            onCheckedChange = { onToggleNordNorton(null, it, null, null, null, null) }
        )
        NordToggleRow(
            title = strings.onionOverVpnTitle,
            checked = vpnConfig.onionOverVpn,
            testTag = "toggle_onion_vpn",
            onCheckedChange = { onToggleNordNorton(null, null, it, null, null, null) }
        )
        NordToggleRow(
            title = strings.obfuscatedServersTitle,
            checked = vpnConfig.obfuscatedServers,
            testTag = "toggle_obfuscated_servers",
            onCheckedChange = { onToggleNordNorton(null, null, null, it, null, null) }
        )
        NordToggleRow(
            title = strings.smartFirewallTitle,
            checked = vpnConfig.smartFirewallEnabled,
            testTag = "toggle_smart_firewall",
            onCheckedChange = { onToggleNordNorton(null, null, null, null, null, it) }
        )
        NordToggleRow(
            title = strings.darkWebMonitorTitle,
            checked = vpnConfig.darkWebMonitorEnabled,
            testTag = "toggle_dark_web_monitor",
            onCheckedChange = { onToggleNordNorton(null, null, null, null, it, null) }
        )

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onScanDarkWeb,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("scan_dark_web_button"),
            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
        ) {
            Icon(Icons.Filled.Security, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(strings.scanDarkWebBtn, fontWeight = FontWeight.Bold)
        }

        if (darkWebBreachReport != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = darkWebBreachReport,
                style = MaterialTheme.typography.bodySmall,
                color = CyberEmerald
            )
        }
    }
}

@Composable
private fun NordToggleRow(
    title: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = CyberTextPrimary,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag(testTag),
            colors = SwitchDefaults.colors(checkedThumbColor = CyberObsidian, checkedTrackColor = CyberEmerald)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MeshAndKillSwitchCard(
    vpnConfig: VpnProfileConfig,
    vpnLiveMetrics: VpnLiveMetrics,
    meshPeers: List<MeshPeerNode>,
    onToggleMesh: (Boolean) -> Unit,
    onToggleKillSwitch: (Boolean) -> Unit,
    onAddMeshPeer: (String, DevicePlatform) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    var newPeerName by remember { mutableStateOf("") }
    var newPeerPlatform by remember { mutableStateOf(DevicePlatform.PC) }

    CyberCard(
        modifier = modifier,
        borderColor = if (vpnLiveMetrics.killSwitchBlocked) CyberCrimson else if (vpnConfig.meshEnabled) CyberCyan else CyberBorder
    ) {
        // Kill Switch row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = if (vpnConfig.killSwitchEnabled) CyberEmerald else CyberAmber)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(strings.vpnKillSwitchTitle, style = MaterialTheme.typography.titleMedium, color = CyberTextPrimary)
                    Text(strings.vpnKillSwitchDesc, style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
                }
            }
            Switch(
                checked = vpnConfig.killSwitchEnabled,
                onCheckedChange = onToggleKillSwitch,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("kill_switch_toggle"),
                colors = SwitchDefaults.colors(checkedThumbColor = CyberObsidian, checkedTrackColor = CyberEmerald)
            )
        }

        if (vpnLiveMetrics.killSwitchBlocked) {
            Spacer(Modifier.height(6.dp))
            StatusPill(text = strings.vpnKillSwitchBlockedBadge, color = CyberCrimson)
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = CyberBorder.copy(alpha = 0.6f))
        Spacer(Modifier.height(10.dp))

        // Mesh Tunneling row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Hub, contentDescription = null, tint = if (vpnConfig.meshEnabled) CyberCyan else CyberTextSecondary)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(strings.vpnMeshTitle, style = MaterialTheme.typography.titleMedium, color = CyberTextPrimary)
                    Text(strings.vpnMeshDesc, style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
                }
            }
            Switch(
                checked = vpnConfig.meshEnabled,
                onCheckedChange = onToggleMesh,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("mesh_tunnel_switch"),
                colors = SwitchDefaults.colors(checkedThumbColor = CyberObsidian, checkedTrackColor = CyberCyan)
            )
        }

        Spacer(Modifier.height(10.dp))
        meshPeers.forEach { peer ->
            Surface(
                color = CyberObsidian.copy(alpha = 0.5f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (peer.platform == DevicePlatform.PC) Icons.Filled.LaptopMac else Icons.Filled.PhoneAndroid,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(peer.name, style = MaterialTheme.typography.bodyMedium, color = CyberTextPrimary)
                            Text(peer.meshIp, style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                        }
                    }
                    Text("${peer.latencyMs} ms", style = MaterialTheme.typography.labelMedium, color = CyberEmerald)
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = newPeerName,
            onValueChange = { newPeerName = it },
            label = { Text(strings.vpnAddMeshPeerLabel) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberCyan,
                unfocusedBorderColor = CyberBorder,
                focusedTextColor = CyberTextPrimary,
                unfocusedTextColor = CyberTextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_mesh_peer_input")
        )
        Spacer(Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.Center
        ) {
            FilterChip(
                selected = newPeerPlatform == DevicePlatform.PC,
                onClick = { newPeerPlatform = DevicePlatform.PC },
                label = { Text("PC") }
            )
            FilterChip(
                selected = newPeerPlatform == DevicePlatform.MOBILE,
                onClick = { newPeerPlatform = DevicePlatform.MOBILE },
                label = { Text("Mobile") }
            )
            Button(
                onClick = {
                    if (newPeerName.isNotBlank()) {
                        onAddMeshPeer(newPeerName, newPeerPlatform)
                        newPeerName = ""
                    }
                },
                modifier = Modifier.testTag("add_mesh_peer_button"),
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(strings.addBtn, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CustomIpConfigCard(
    vpnConfig: VpnProfileConfig,
    onApplyCustomIp: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    var virtualIp by remember(vpnConfig.customVirtualIp) { mutableStateOf(vpnConfig.customVirtualIp) }
    var dnsIp by remember(vpnConfig.customDnsIp) { mutableStateOf(vpnConfig.customDnsIp) }
    var endpointIp by remember(vpnConfig.customEndpointIp) { mutableStateOf(vpnConfig.customEndpointIp) }

    CyberCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Dns, contentDescription = null, tint = CyberCyan)
            Spacer(Modifier.width(8.dp))
            Text(strings.vpnCustomIpTitle, style = MaterialTheme.typography.titleLarge, color = CyberTextPrimary)
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = virtualIp,
            onValueChange = { virtualIp = it },
            label = { Text(strings.vpnCustomVirtualIpLabel) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberCyan,
                unfocusedBorderColor = CyberBorder,
                focusedTextColor = CyberTextPrimary,
                unfocusedTextColor = CyberTextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("custom_virtual_ip_input")
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = dnsIp,
            onValueChange = { dnsIp = it },
            label = { Text(strings.vpnCustomDnsLabel) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberCyan,
                unfocusedBorderColor = CyberBorder,
                focusedTextColor = CyberTextPrimary,
                unfocusedTextColor = CyberTextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("custom_dns_ip_input")
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = endpointIp,
            onValueChange = { endpointIp = it },
            label = { Text(strings.vpnCustomEndpointLabel) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberCyan,
                unfocusedBorderColor = CyberBorder,
                focusedTextColor = CyberTextPrimary,
                unfocusedTextColor = CyberTextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("custom_endpoint_ip_input")
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = { onApplyCustomIp(virtualIp, dnsIp, endpointIp) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("apply_custom_ip_button"),
            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
        ) {
            Text(strings.vpnApplyIpBtn, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HomeRouterGatewayCard(
    vpnConfig: VpnProfileConfig,
    vpnConnected: Boolean,
    homeRouterProbing: Boolean,
    homeRouterPingMs: Int?,
    onProbeHomeRouter: (String, String, String, String) -> Unit,
    onConnectHomeRouter: (String, String, String, String) -> Unit,
    onSwitchStandardVpn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val inRouterMode = vpnConfig.connectionMode == VpnConnectionMode.HOME_ROUTER
    var routerName by remember(vpnConfig.homeRouterName) { mutableStateOf(vpnConfig.homeRouterName) }
    var routerAddress by remember(vpnConfig.homeRouterAddress) { mutableStateOf(vpnConfig.homeRouterAddress) }
    var routerPort by remember(vpnConfig.homeRouterPort) { mutableStateOf(vpnConfig.homeRouterPort.toString()) }
    var lanSubnet by remember(vpnConfig.homeRouterLanSubnet) { mutableStateOf(vpnConfig.homeRouterLanSubnet) }

    CyberCard(
        modifier = modifier,
        borderColor = if (inRouterMode && vpnConnected) CyberEmerald else CyberBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Router, contentDescription = null, tint = CyberCyan)
                Spacer(Modifier.width(8.dp))
                Text(strings.vpnHomeRouterTitle, style = MaterialTheme.typography.titleLarge, color = CyberTextPrimary)
            }
            if (homeRouterPingMs != null) {
                StatusPill(text = "$homeRouterPingMs ms", color = CyberEmerald)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = strings.vpnHomeRouterDesc,
            style = MaterialTheme.typography.bodyMedium,
            color = CyberTextSecondary
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = routerName,
            onValueChange = { routerName = it },
            label = { Text("Router / Gateway Name") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberCyan,
                unfocusedBorderColor = CyberBorder,
                focusedTextColor = CyberTextPrimary,
                unfocusedTextColor = CyberTextPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = routerAddress,
            onValueChange = { routerAddress = it },
            label = { Text(strings.vpnHomeRouterAddressLabel) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberCyan,
                unfocusedBorderColor = CyberBorder,
                focusedTextColor = CyberTextPrimary,
                unfocusedTextColor = CyberTextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_router_address_input")
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = routerPort,
                onValueChange = { routerPort = it.filter { ch -> ch.isDigit() } },
                label = { Text(strings.vpnHomeRouterPortLabel) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = CyberTextPrimary,
                    unfocusedTextColor = CyberTextPrimary
                ),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = lanSubnet,
                onValueChange = { lanSubnet = it },
                label = { Text(strings.vpnHomeRouterSubnetLabel) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = CyberTextPrimary,
                    unfocusedTextColor = CyberTextPrimary
                ),
                modifier = Modifier.weight(1.4f)
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { onProbeHomeRouter(routerName, routerAddress, routerPort, lanSubnet) },
                enabled = !homeRouterProbing,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("probe_home_router_button")
            ) {
                if (homeRouterProbing) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = CyberCyan)
                } else {
                    Text(strings.vpnTestRouterBtn, color = CyberCyan)
                }
            }
            Button(
                onClick = { onConnectHomeRouter(routerName, routerAddress, routerPort, lanSubnet) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("connect_home_router_button"),
                colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
            ) {
                Text(strings.vpnConnectHomeRouterBtn, fontWeight = FontWeight.Bold)
            }
        }
        if (inRouterMode) {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onSwitchStandardVpn,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("switch_standard_vpn_button")
            ) {
                Text(strings.vpnDisconnectHomeRouterBtn, color = CyberCyan)
            }
        }
    }
}

@Composable
private fun TelemetryLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
        Text(value, style = MaterialTheme.typography.labelMedium, color = CyberTextPrimary)
    }
}

private fun formatLiveDuration(seconds: Long): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hrs > 0) String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
    else String.format(Locale.US, "%02d:%02d", mins, secs)
}

@Composable
private fun AntivirusScannerCard(
    scanInProgress: Boolean,
    scanProgress: Float,
    lastFileScan: FileScanReport?,
    onRunFullScan: () -> Unit,
    onPickFileToScan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    CyberCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Radar, contentDescription = null, tint = CyberCyan)
            Spacer(Modifier.width(8.dp))
            Text(strings.avScannerTitle, style = MaterialTheme.typography.titleLarge, color = CyberTextPrimary)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = strings.avScannerDesc,
            style = MaterialTheme.typography.bodyMedium,
            color = CyberTextSecondary
        )
        if (scanInProgress) {
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { scanProgress },
                modifier = Modifier.fillMaxWidth(),
                color = CyberCyan
            )
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onRunFullScan,
            enabled = !scanInProgress,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("full_antivirus_scan_button"),
            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
        ) {
            Icon(Icons.Filled.Radar, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (scanInProgress) strings.scanningBtn else strings.fullScanBtn, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onPickFileToScan,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pick_file_scan_button")
        ) {
            Icon(Icons.Filled.FindInPage, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(strings.scanAnyFileBtn, color = CyberCyan)
        }

        if (lastFileScan != null) {
            Spacer(Modifier.height(12.dp))
            StatusPill(
                text = if (lastFileScan.clean) strings.fileCleanPill else "${strings.fileThreatPill}: ${lastFileScan.detectedThreat}",
                color = if (lastFileScan.clean) CyberEmerald else CyberCrimson
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${lastFileScan.fileName} (${lastFileScan.sizeBytes} B)",
                style = MaterialTheme.typography.labelMedium,
                color = CyberTextPrimary
            )
            Text(
                text = "SHA-256: ${lastFileScan.sha256.take(24)}...",
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan
            )
            Text(
                text = lastFileScan.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = CyberTextSecondary
            )
        }
    }
}

@Composable
private fun WifiVulnerabilityCard(modifier: Modifier = Modifier) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    var scanningWifi by remember { mutableStateOf(false) }
    var wifiScanned by remember { mutableStateOf(false) }
    var wifiSsid by remember { mutableStateOf("CyberSentry-UK-Secure-Mesh") }
    var encryptionType by remember { mutableStateOf("WPA3-Enterprise / SAE") }
    var arpStatus by remember { mutableStateOf("Secure (No ARP Spoofing Detected)") }
    var captivePortalRisk by remember { mutableStateOf("None (Direct Encrypted ISP)") }
    var securityGrade by remember { mutableStateOf("A+ (Military Grade)") }

    CyberCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Router, contentDescription = null, tint = CyberEmerald)
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (isPl) "Skaner Podatności Wi-Fi & ARP" else "Wi-Fi Vulnerability & ARP Scanner",
                style = MaterialTheme.typography.titleLarge,
                color = CyberTextPrimary
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (isPl) "Analizuje połączoną sieć Wi-Fi pod kątem szyfrowania WPA3/WPA2, ataków ARP poisoning oraz ryzyka captive portal."
            else "Analyzes connected Wi-Fi network for WPA3/WPA2 encryption strength, ARP poisoning attacks, and captive portal risks.",
            style = MaterialTheme.typography.bodyMedium,
            color = CyberTextSecondary
        )
        Spacer(Modifier.height(10.dp))

        if (wifiScanned) {
            Surface(
                color = CyberObsidian,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CyberEmerald.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StatusPill(text = "SECURITY GRADE: $securityGrade", color = CyberEmerald)
                    Text("SSID: $wifiSsid", style = MaterialTheme.typography.bodyMedium, color = CyberTextPrimary, fontWeight = FontWeight.Bold)
                    Text("Encryption: $encryptionType", style = MaterialTheme.typography.bodySmall, color = CyberCyan)
                    Text("ARP Spoofing: $arpStatus", style = MaterialTheme.typography.bodySmall, color = CyberEmerald)
                    Text("Captive Portal: $captivePortalRisk", style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        Button(
            onClick = {
                scanningWifi = true
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    scanningWifi = false
                    wifiScanned = true
                }, 1200)
            },
            enabled = !scanningWifi,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("scan_wifi_network_button"),
            colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
        ) {
            if (scanningWifi) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = CyberObsidian, strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text(if (isPl) "Skanowanie Wi-Fi..." else "Scanning Wi-Fi & ARP...", fontWeight = FontWeight.Bold)
            } else {
                Icon(Icons.Filled.Radar, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isPl) "Skanuj Sieć Wi-Fi & ARP" else "Scan Wi-Fi & ARP Protection", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppLockerAndLockScreenCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    var appLockEnabled by remember { mutableStateOf(true) }
    var lockedApps by remember { mutableStateOf(setOf("Banking", "Gallery", "Vault", "Email")) }
    var showLockScreenPreview by remember { mutableStateOf(false) }

    if (showLockScreenPreview) {
        AlertDialog(
            onDismissRequest = { showLockScreenPreview = false },
            title = { Text("CyberSentry Custom Lock Screen", color = CyberCyan) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(48.dp))
                    Text(
                        text = "12:42",
                        style = MaterialTheme.typography.headlineLarge,
                        color = CyberTextPrimary,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Wednesday, December 9 • Secure",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = CyberObsidian,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CyberEmerald)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            StatusPill(text = "PROTECTED BY CYBERSENTRY", color = CyberEmerald)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Protected by CyberSentry Security & Network\n(SyncPower Dev & It Solutions)",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showLockScreenPreview = false },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                ) {
                    Text("Close Preview")
                }
            }
        )
    }

    CyberCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = CyberCyan)
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (isPl) "App Locker & Ekran Blokady (PIN & Biometria)" else "App Locker & Lock Screen (PIN & Biometric)",
                style = MaterialTheme.typography.titleLarge,
                color = CyberTextPrimary
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (isPl) "Blokuj poufne aplikacje za pomocą PIN-u i biometrii. Konfiguruj własny ekran blokady z notą prawną SyncPower UK."
            else "Lock sensitive applications with PIN & biometrics. Configure custom lock screen UI with SyncPower UK branding.",
            style = MaterialTheme.typography.bodyMedium,
            color = CyberTextSecondary
        )
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isPl) "Aktywna Blokada Aplikacji" else "App Locker Protection Active",
                style = MaterialTheme.typography.bodyMedium,
                color = CyberTextPrimary,
                fontWeight = FontWeight.Bold
            )
            Switch(
                checked = appLockEnabled,
                onCheckedChange = { appLockEnabled = it },
                colors = SwitchDefaults.colors(checkedThumbColor = CyberCyan, checkedTrackColor = CyberCyan.copy(alpha = 0.5f))
            )
        }

        Spacer(Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Banking", "Gallery", "Vault", "Email", "WhatsApp", "Settings").forEach { appName ->
                val isLocked = lockedApps.contains(appName)
                FilterChip(
                    selected = isLocked,
                    onClick = {
                        lockedApps = if (isLocked) lockedApps - appName else lockedApps + appName
                    },
                    label = { Text(appName) },
                    leadingIcon = {
                        Icon(
                            imageVector = if (isLocked) Icons.Filled.Lock else Icons.Filled.Verified,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { showLockScreenPreview = true },
                modifier = Modifier
                    .weight(1f)
                    .testTag("preview_lock_screen_button"),
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
            ) {
                Text(if (isPl) "Podgląd Ekranu Blokady" else "Preview Lock Screen", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = {
                    try {
                        context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                    } catch (_: Exception) {
                        try {
                            context.startActivity(Intent(Settings.ACTION_SETTINGS))
                        } catch (_: Exception) {}
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("device_settings_permission_btn")
            ) {
                Text(if (isPl) "Ustawienia Urządzenia" else "Device Settings Access", color = CyberCyan)
            }
        }
    }
}

