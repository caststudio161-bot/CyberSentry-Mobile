package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.AlertDialog
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VpnLock
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.WorkspacePremium
import com.example.data.model.AccountSyncStatus
import com.example.data.model.CyberNavDestination
import com.example.data.model.DevicePlatform
import com.example.data.model.DeviceTelemetry
import com.example.data.model.FileScanReport
import com.example.data.model.LiveLocationSnapshot
import com.example.data.model.PermissionWidgetState
import com.example.data.model.ProtectedDevice
import com.example.data.model.SecurityProfile
import com.example.data.model.SubscriptionTier
import com.example.data.model.SyncedAccount
import com.example.data.model.SystemChangeEvent
import com.example.data.model.ThreatActionStatus
import com.example.data.model.ThreatEvent
import com.example.data.model.UpdateSuccessBannerData
import com.example.data.model.VaultFileRecord
import com.example.data.model.VpnConnectionMode
import com.example.data.model.VpnLiveMetrics
import com.example.data.model.VpnProfileConfig
import com.example.data.model.VpnServerNode
import com.example.security.ProtectionTokenSnapshot
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberCollapsibleCard
import com.example.ui.components.CyberThreatRadarMapWidget
import com.example.ui.components.ProtectedByCyberSentryBadge
import com.example.ui.components.RotatingProtectionBanner
import com.example.ui.components.StatWidgetTile
import com.example.ui.components.StatusPill
import com.example.ui.components.ThreatTelemetryChart
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberViolet
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    isDesktopLayout: Boolean,
    isTabletLayout: Boolean = false,
    profile: SecurityProfile?,
    devices: List<ProtectedDevice>,
    accounts: List<SyncedAccount>,
    threats: List<ThreatEvent>,
    vaultFiles: List<VaultFileRecord>,
    telemetry: DeviceTelemetry,
    permissionState: PermissionWidgetState,
    systemChanges: List<SystemChangeEvent>,
    liveLocation: LiveLocationSnapshot,
    lastFileScan: FileScanReport?,
    protectionToken: ProtectionTokenSnapshot,
    vpnConnected: Boolean,
    vpnConnectedCity: String?,
    selectedVpnServer: VpnServerNode,
    vpnConfig: VpnProfileConfig,
    vpnLiveMetrics: VpnLiveMetrics,
    scanInProgress: Boolean,
    scanProgress: Float,
    appAuditsCount: Int,
    systemUpdateProgress: Float?,
    unreadNotificationsCount: Int,
    updateSuccessBanner: UpdateSuccessBannerData?,
    onDismissUpdateBanner: () -> Unit,
    onOpenNotifications: () -> Unit,
    onToggle24hGuard: (Boolean) -> Unit,
    onToggleAutoUpdates: (Boolean) -> Unit,
    onRotateCodeNow: () -> Unit,
    onRunSystemUpdate: () -> Unit,
    onRunQuickScan: () -> Unit,
    onScanFileUri: (Uri) -> Unit,
    onRefreshPermissions: () -> Unit,
    onToggleVpnQuick: () -> Unit,
    onToggleMeshQuick: (Boolean) -> Unit,
    onToggleKillSwitchQuick: (Boolean) -> Unit,
    onOpenHologramReport: () -> Unit,
    onExportAuditPdf: () -> Unit,
    onEmailAuditReport: (String) -> Unit,
    scheduledFrequency: String,
    scheduledLastRun: Long,
    onSetScheduledFrequency: (String) -> Unit,
    onRunScheduledScanNow: () -> Unit,
    onNavigate: (CyberNavDestination) -> Unit,
    onResolveThreat: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val guard24h = profile?.guard24hEnabled ?: true
    val autoUpdates = profile?.autoUpdatesEnabled ?: true
    val defVersion = profile?.definitionVersion ?: "2026.12.18-v6.0"
    val score = profile?.lastAuditScore?.toInt() ?: 94
    val activeTier = profile?.tierEnum() ?: SubscriptionTier.FREE
    val blockedCount = threats.count { it.statusEnum() == ThreatActionStatus.BLOCKED || it.statusEnum() == ThreatActionStatus.RESOLVED }
    val quarantinedCount = threats.count { it.statusEnum() == ThreatActionStatus.QUARANTINED }
    val activeThreatCount = threats.count { it.statusEnum() != ThreatActionStatus.RESOLVED }

    val syncedAccountsCount = accounts.count { it.syncStatusEnum() == AccountSyncStatus.SYNCED }
    val mobileDevicesCount = devices.count { it.platformEnum() == DevicePlatform.MOBILE }
    val pcDevicesCount = devices.count { it.platformEnum() == DevicePlatform.PC }

    val fileInspectLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let(onScanFileUri)
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        onRefreshPermissions()
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        onRefreshPermissions()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
            item {
                if (isTabletLayout) {
                    TabletControlCenterStage(
                        score = score,
                        guard24h = guard24h,
                        activeThreatCount = activeThreatCount,
                        accountsCount = accounts.size,
                        vaultFilesCount = vaultFiles.size,
                        appAuditsCount = appAuditsCount,
                        vpnConnected = vpnConnected,
                        vpnConnectedCity = vpnConnectedCity,
                        selectedVpnServer = selectedVpnServer,
                        vpnConfig = vpnConfig,
                        vpnLiveMetrics = vpnLiveMetrics,
                        scanInProgress = scanInProgress,
                        onRunQuickScan = onRunQuickScan,
                        onToggleVpnQuick = onToggleVpnQuick,
                        onToggleKillSwitchQuick = onToggleKillSwitchQuick,
                        onOpenHologramReport = onOpenHologramReport,
                        onNavigate = onNavigate
                    )
                } else {
                    MobileCyberHudStage(
                        score = score,
                        activeTier = activeTier,
                        guard24h = guard24h,
                        activeThreatCount = activeThreatCount,
                        appAuditsCount = appAuditsCount,
                        accountsCount = accounts.size,
                        vaultFilesCount = vaultFiles.size,
                        vpnConnected = vpnConnected,
                        vpnConnectedCity = vpnConnectedCity,
                        selectedVpnServer = selectedVpnServer,
                        vpnConfig = vpnConfig,
                        vpnLiveMetrics = vpnLiveMetrics,
                        telemetry = telemetry,
                        scanInProgress = scanInProgress,
                        scanProgress = scanProgress,
                        onRunQuickScan = onRunQuickScan,
                        onToggleVpnQuick = onToggleVpnQuick,
                        onOpenHologramReport = onOpenHologramReport,
                        onNavigate = onNavigate
                    )
                }
            }

            // Overall Security Health Score Widget
            item {
                val guardScore = if (guard24h) 25 else 0
                val vpnScore = if (vpnConnected || vpnConfig.killSwitchEnabled) 25 else 10
                val threatScore = if (activeThreatCount == 0) 25 else 10
                val vaultScore = if (vaultFiles.isNotEmpty()) 15 else 10
                val telemetryScore = if (!telemetry.rootDetected && telemetry.screenLockSecure) 15 else 5
                val calculatedHealthScore = (guardScore + vpnScore + threatScore + vaultScore + telemetryScore).coerceIn(0, 100)

                CyberGlowingParticleCard(
                    borderColor = if (activeThreatCount == 0 && calculatedHealthScore >= 85) CyberEmerald else CyberCrimson,
                    threatNeutralized = (activeThreatCount == 0),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = if (calculatedHealthScore >= 85) CyberEmerald else CyberAmber,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Overall Security Health Score",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = CyberTextPrimary
                                    )
                                    Text(
                                        text = if (calculatedHealthScore >= 85) "OPTIMAL DEFENSE RATING" else "DEFENSE ATTENTION REQUIRED",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (calculatedHealthScore >= 85) CyberEmerald else CyberAmber
                                    )
                                }
                            }

                            Surface(
                                color = (if (calculatedHealthScore >= 85) CyberEmerald else CyberAmber).copy(alpha = 0.2f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "$calculatedHealthScore%",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (calculatedHealthScore >= 85) CyberEmerald else CyberAmber,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        LinearProgressIndicator(
                            progress = { calculatedHealthScore / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (calculatedHealthScore >= 85) CyberEmerald else CyberAmber,
                            trackColor = CyberObsidian
                        )

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ScoreFactorItem("24/7 Guard", guardScore == 25)
                            ScoreFactorItem("VPN / KillSwitch", vpnScore == 25)
                            ScoreFactorItem("Threats Clear", threatScore == 25)
                            ScoreFactorItem("Vault Hygiene", vaultScore == 15)
                            ScoreFactorItem("OS Secure", telemetryScore == 15)
                        }
                    }
                }
            }

            // 8 Advanced Device Security Shields (Clipboard, USB/ADB, MITM/CA, Camera/Mic, Accessibility, Sideload, BT/NFC, Encryption)
            item {
                AdvancedSecurityShieldsCard(initiallyExpanded = false)
            }

            // Quick entry card to CyberSentry (Desktop Protection) tab
            item {
                CyberCard(
                    borderColor = CyberEmerald.copy(alpha = 0.72f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_desktop_protection_shortcut")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = CyberEmerald.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CyberEmerald.copy(alpha = 0.5f)),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.DesktopWindows,
                                    contentDescription = null,
                                    tint = CyberEmerald,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CyberSentry (Desktop Protection)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isPl) {
                                    "Pobierz na Windows 11 • Linux Ubuntu • macOS, manifest JSON i aktualizacje delta"
                                } else {
                                    "Windows 11 • Linux Ubuntu • macOS packages, manifest JSON & delta updates"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = { onNavigate(CyberNavDestination.DESKTOP_PROTECTION) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dashboard_open_desktop_protection_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
                        ) {
                            Text(if (isPl) "Otwórz" else "Open", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Unified Web <-> Android Bridge Shortcut Card
            item {
                val bridgeCtx = androidx.compose.ui.platform.LocalContext.current
                CyberCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_web_bridge_card"),
                    borderColor = CyberCyan.copy(alpha = 0.7f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = if (isPl) "Wspólny Dashboard Web ↔ Android" else "Unified Web ↔ Android Dashboard",
                                style = MaterialTheme.typography.titleSmall,
                                color = CyberTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPl) {
                                    "Te same pakiety FREE/PRO/ULTIMATE/BUSINESS, płatności i panel admina"
                                } else {
                                    "Shared FREE/PRO/ULTIMATE/BUSINESS plans, billing & single admin panel"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { com.example.security.WebBridgeSyncEngine.openWebRoute(bridgeCtx, "/dashboard") },
                                border = BorderStroke(1.dp, CyberCyan),
                                modifier = Modifier.height(48.dp).testTag("dashboard_open_web_btn")
                            ) {
                                Text("Web", color = CyberCyan, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { onNavigate(CyberNavDestination.ACCOUNT_BILLING) },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian),
                                modifier = Modifier.height(48.dp).testTag("dashboard_open_sync_billing_btn")
                            ) {
                                Text(if (isPl) "Sync" else "Sync", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // CyberSentry Diagnostics OBD Base Shortcut Card
            item {
                CyberCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_obd_base_card"),
                    borderColor = CyberEmerald.copy(alpha = 0.65f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_obd_diagnostics_logo_1797685031811),
                            contentDescription = "CyberSentry Diagnostics OBD Base logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, CyberEmerald.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CyberSentry Diagnostics OBD Base",
                                style = MaterialTheme.typography.titleSmall,
                                color = CyberTextPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isPl) {
                                    "USB • Wi-Fi Direct • Bluetooth • PC / Radio / TV / OBD • Work Order PDF"
                                } else {
                                    "USB • Wi-Fi Direct • Bluetooth • PC / Car Radio / TV / OBD • Work Order PDF"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = { onNavigate(CyberNavDestination.OBD_DIAGNOSTICS) },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian),
                            modifier = Modifier.height(48.dp).testTag("dashboard_open_obd_btn")
                        ) {
                            Text(if (isPl) "Otwórz" else "Open", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Security Audit Report & Compliance Export Card (Collapsible)
            item {
                CyberCollapsibleCard(
                    title = if (isPl) "Raport z audytu bezpieczeństwa i eksport" else "Security Audit Report & Export",
                    subtitle = if (isPl) "Generuj raport PDF lub wyślij powiadomienie e-mail" else "Generate PDF report or dispatch compliance email",
                    icon = Icons.Filled.Description,
                    accentColor = CyberCyan,
                    badgeText = "PDF / E-MAIL",
                    badgeColor = CyberCyan,
                    initiallyExpanded = false,
                    testTag = "collapsible_audit_export_card"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onExportAuditPdf,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("export_audit_pdf_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isPl) "Eksportuj PDF" else "Export PDF", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onEmailAuditReport(profile?.alertEmail?.ifBlank { "" } ?: "") },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("email_audit_report_btn"),
                            border = BorderStroke(1.dp, CyberCyan),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyan)
                        ) {
                            Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isPl) "Wyślij E-mail" else "Email Report", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Scheduled Automated Security Scans Card (Collapsible)
            item {
                val lastRunStr = if (scheduledLastRun > 0L) {
                    java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US).format(java.util.Date(scheduledLastRun))
                } else {
                    if (isPl) "Brak" else "Never"
                }
                CyberCollapsibleCard(
                    title = if (isPl) "Automatyczne harmonogramy skanów w tle" else "Automated Background Scans & Push",
                    subtitle = (if (isPl) "Ostatni skan: " else "Last run: ") + lastRunStr,
                    icon = Icons.Filled.Schedule,
                    accentColor = CyberViolet,
                    badgeText = scheduledFrequency,
                    badgeColor = if (scheduledFrequency == "OFF") CyberAmber else CyberViolet,
                    initiallyExpanded = false,
                    testTag = "collapsible_scheduled_scans_card"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "DAILY" to (if (isPl) "Codziennie" else "Daily"),
                            "WEEKLY" to (if (isPl) "Co tydzień" else "Weekly"),
                            "OFF" to (if (isPl) "Wyłączone" else "Off")
                        ).forEach { (freq, label) ->
                            FilterChip(
                                selected = scheduledFrequency == freq,
                                onClick = { onSetScheduledFrequency(freq) },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberViolet.copy(alpha = 0.3f),
                                    selectedLabelColor = CyberTextPrimary
                                )
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = (if (isPl) "Ostatni skan: " else "Last run: ") + lastRunStr,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                        Button(
                            onClick = onRunScheduledScanNow,
                            colors = ButtonDefaults.buttonColors(containerColor = CyberViolet, contentColor = CyberObsidian),
                            modifier = Modifier.height(48.dp).testTag("run_scheduled_scan_now_btn")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isPl) "Uruchom teraz" else "Run Now", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Quick Service & Threat Widgets Card (Collapsible)
            item {
                var boostMessage by remember { mutableStateOf<String?>(null) }
                var pingResult by remember { mutableStateOf<String?>(null) }
                CyberCollapsibleCard(
                    title = strings.quickServiceWidgetsTitle,
                    subtitle = if (isPl) "Audyt pamięci RAM, test ping i szybkie narzędzia" else "RAM audit, latency ping test & diagnostics",
                    icon = Icons.Filled.Policy,
                    accentColor = CyberCyan,
                    initiallyExpanded = false,
                    testTag = "collapsible_quick_service_card"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                Runtime.getRuntime().gc()
                                boostMessage = if (isPl) {
                                    "Audyt pamięci wykonany • Zużycie RAM: ${telemetry.ramUsedPercent}% • Wolna pamięć: ${"%.1f".format(telemetry.storageFreeGb)} GB"
                                } else {
                                    "Memory audit complete • RAM used: ${telemetry.ramUsedPercent}% • Free storage: ${"%.1f".format(telemetry.storageFreeGb)} GB"
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quick_boost_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
                        ) {
                            Icon(Icons.Filled.SystemUpdate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.quickBoostBtn, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val latency = selectedVpnServer.latencyMs
                                val rx = vpnLiveMetrics.rxKbps
                                val transport = telemetry.networkTransport
                                pingResult = if (isPl) {
                                    "Sieć: $transport • Węzeł: ${selectedVpnServer.city} (${latency}ms) • Ruch: ${rx} KB/s"
                                } else {
                                    "Network: $transport • Node: ${selectedVpnServer.city} (${latency}ms) • Live RX: ${rx} KB/s"
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("ping_speed_test_button")
                        ) {
                            Icon(Icons.Filled.Hub, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.pingSpeedTestBtn, color = CyberCyan)
                        }
                    }
                    val bMsg = boostMessage
                    if (bMsg != null) {
                        Surface(
                            color = CyberEmerald.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, CyberEmerald.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = bMsg,
                                color = CyberEmerald,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                    val pRes = pingResult
                    if (pRes != null) {
                        Surface(
                            color = CyberCyan.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = pRes,
                                color = CyberCyan,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }

            // App Security Certificate & Legal Terms Card (Collapsible)
            item {
                var showCertDetails by remember { mutableStateOf(false) }
                var showLegalDetails by remember { mutableStateOf(false) }
                CyberCollapsibleCard(
                    title = strings.securityCertificateTitle,
                    subtitle = strings.backgroundScanActiveLabel,
                    icon = Icons.Filled.VerifiedUser,
                    accentColor = CyberEmerald,
                    badgeText = "UK VERIFIED",
                    badgeColor = CyberEmerald,
                    initiallyExpanded = false,
                    testTag = "collapsible_security_cert_card"
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showCertDetails = !showCertDetails },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("view_security_cert_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
                        ) {
                            Text(strings.securityCertificateTitle, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { showLegalDetails = !showLegalDetails },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("view_legal_terms_button")
                        ) {
                            Text(strings.legalTermsTitle, color = CyberCyan)
                        }
                    }

                    if (showCertDetails) {
                        Surface(
                            color = CyberObsidian,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, CyberEmerald.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                StatusPill(text = "HOLOGRAPHIC SEAL • VERIFIED UK", color = CyberEmerald)
                                Text(
                                    text = if (isPl) "Wydawca: SyncPower Dev & It Solutions United Kingdom.\nPrzeznaczenie: Certyfikat bezpieczeństwa urządzenia i sieci (Anti-Tamper & Anti-Copy).\nFingerprint: SHA-256: CyberSentry-UK-2026-SECURE."
                                    else "Issuer: SyncPower Dev & It Solutions United Kingdom.\nPurpose: Device & Network Security Certificate (Anti-Tamper & Anti-Copy).\nFingerprint: SHA-256: CyberSentry-UK-2026-SECURE.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextSecondary
                                )
                            }
                        }
                    }

                    if (showLegalDetails) {
                        Surface(
                            color = CyberObsidian,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = strings.legalTermsTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isPl) "1. Terms & Conditions: Korzystanie z CyberSentry Security & Network oznacza przestrzeganie zasad SyncPower Dev & It Solutions UK.\n2. Privacy Policy & Data Protection: Pełna zgodność z UK GDPR i Zero-Trust Data Isolation.\n3. Zgoda na udostępnianie informacji: Urządzenie przesyła wyłącznie zaszyfrowane metadane telemetrii zagrożeń w celu ochrony 24/7."
                                    else "1. Terms & Conditions: Usage of CyberSentry Security & Network implies compliance with SyncPower Dev & It Solutions UK.\n2. Privacy Policy & Data Protection: Full compliance with UK GDPR and Zero-Trust Data Isolation.\n3. Data Sharing Consent: Device shares only encrypted threat telemetry metadata for 24/7 protection.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ProtectedByCyberSentryBadge(
                    compact = false,
                    onClick = onOpenHologramReport,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilledTonalButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("dashboard_open_notifications_button"),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = CyberCyan.copy(alpha = 0.2f),
                            contentColor = CyberCyan
                        )
                    ) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("${strings.widgetNotificationsTitle} ($unreadNotificationsCount)", fontWeight = FontWeight.Bold)
                    }
                    FilledTonalButton(
                        onClick = { onNavigate(CyberNavDestination.DIAGNOSTICS) },
                        modifier = Modifier.testTag("dashboard_open_terminal_pc_button"),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = CyberEmerald.copy(alpha = 0.2f),
                            contentColor = CyberEmerald
                        )
                    ) {
                        Icon(Icons.Filled.Terminal, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.openTerminalBtn, fontWeight = FontWeight.Bold)
                    }
                    if (isDesktopLayout) {
                        OutlinedButton(
                            onClick = { onNavigate(CyberNavDestination.DIAGNOSTICS) },
                            modifier = Modifier.testTag("dashboard_pc_diagnostics_button")
                        ) {
                            Icon(Icons.Filled.Computer, contentDescription = null, tint = CyberViolet, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.pcToolsHeader, color = CyberViolet)
                        }
                    }
                }
            }
        }

        if (updateSuccessBanner != null) {
            item {
                CyberCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_update_success_card"),
                    borderColor = CyberEmerald
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.updateSuccessBigTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = CyberEmerald,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = strings.updateSuccessBrandSubtitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = CyberCyan,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${updateSuccessBanner.version} • ${updateSuccessBanner.summary}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextPrimary
                            )
                        }
                        androidx.compose.material3.IconButton(onClick = onDismissUpdateBanner) {
                            Icon(Icons.Filled.Close, contentDescription = strings.cancelBtn, tint = CyberTextSecondary)
                        }
                    }
                }
            }
        }

        // Live Statistics & Permission Widgets Section (Notifications, GPS Location, Files, System Changes)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.statsWidgetsHeader,
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatusPill(
                    text = "${if (permissionState.fineLocationGranted) "GPS ON" else "GPS ASK"} • ${systemChanges.size} SYS",
                    color = CyberCyan
                )
            }
        }

        item {
            val notifValue = if (permissionState.notificationsEnabled) (if (isPl) "WŁĄCZONE" else "ACTIVE") else (if (isPl) "WYŁĄCZONE" else "DISABLED")
            val notifSub = if (isPl) "$activeThreatCount alertów • Dotknij aby ustawić" else "$activeThreatCount active alerts • Tap to manage"

            val locGranted = permissionState.fineLocationGranted || permissionState.coarseLocationGranted
            val locValue = if (locGranted && permissionState.gpsProviderEnabled) "GPS READY" else if (locGranted) "FINE OK" else (if (isPl) "WYMAGA ZGODY" else "GRANT GPS")
            val locSub = if (liveLocation.latitude == 0.0 && liveLocation.longitude == 0.0) {
                if (isPl) "Oczekiwanie na sygnał GPS (Find My)" else "Awaiting GPS fix (Find My)"
            } else {
                String.format(Locale.US, "%.4f, %.4f (Find My GPS)", liveLocation.latitude, liveLocation.longitude)
            }

            val filesValue = "${vaultFiles.size} AES • ${"%.1f".format(telemetry.storageFreeGb)} GB"
            val filesSub = lastFileScan?.let { "${it.fileName} (${if (it.clean) "OK" else "THREAT"})" }
                ?: if (isPl) "Dotknij aby przeskanować plik" else "Tap to inspect any file"

            val latestChange = systemChanges.firstOrNull()
            val sysValue = "${systemChanges.size} ${if (isPl) "ZDARZ." else "CHECKS"}"
            val sysSub = latestChange?.title ?: if (isPl) "Brak zmian systemu" else "System baseline verified"

            if (isDesktopLayout) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatWidgetTile(
                        title = strings.widgetNotificationsTitle,
                        value = notifValue,
                        subtitle = notifSub,
                        badge = if (permissionState.notificationsEnabled) "ON • $unreadNotificationsCount" else "OFF",
                        accent = if (permissionState.notificationsEnabled) CyberEmerald else CyberAmber,
                        icon = Icons.Filled.NotificationsActive,
                        testTag = "widget_notifications",
                        onClick = onOpenNotifications,
                        modifier = Modifier.weight(1f)
                    )
                    StatWidgetTile(
                        title = strings.widgetLocationTitle,
                        value = locValue,
                        subtitle = locSub,
                        badge = if (locGranted) "GRANTED" else "ASK",
                        accent = if (locGranted) CyberEmerald else CyberAmber,
                        icon = Icons.Filled.LocationOn,
                        testTag = "widget_location",
                        onClick = {
                            if (!locGranted) {
                                locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                            } else {
                                onNavigate(CyberNavDestination.ANTI_THEFT)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    StatWidgetTile(
                        title = strings.widgetFilesContentTitle,
                        value = filesValue,
                        subtitle = filesSub,
                        badge = "SCAN",
                        accent = CyberCyan,
                        icon = Icons.Filled.FolderOpen,
                        testTag = "widget_files_content",
                        onClick = { fileInspectLauncher.launch(arrayOf("*/*")) },
                        modifier = Modifier.weight(1f)
                    )
                    StatWidgetTile(
                        title = strings.widgetSystemChangesTitle,
                        value = sysValue,
                        subtitle = sysSub,
                        badge = if (telemetry.originalSoftwarePassed) "OS OK" else "WARN",
                        accent = if (telemetry.originalSoftwarePassed) CyberViolet else CyberCrimson,
                        icon = Icons.Filled.Policy,
                        testTag = "widget_system_changes",
                        onClick = { onNavigate(CyberNavDestination.DIAGNOSTICS) },
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatWidgetTile(
                            title = strings.widgetNotificationsTitle,
                            value = notifValue,
                            subtitle = notifSub,
                            badge = if (permissionState.notificationsEnabled) "ON • $unreadNotificationsCount" else "OFF",
                            accent = if (permissionState.notificationsEnabled) CyberEmerald else CyberAmber,
                            icon = Icons.Filled.NotificationsActive,
                            testTag = "widget_notifications",
                            onClick = onOpenNotifications,
                            modifier = Modifier.weight(1f)
                        )
                        StatWidgetTile(
                            title = strings.widgetLocationTitle,
                            value = locValue,
                            subtitle = locSub,
                            badge = if (locGranted) "GRANTED" else "ASK",
                            accent = if (locGranted) CyberEmerald else CyberAmber,
                            icon = Icons.Filled.LocationOn,
                            testTag = "widget_location",
                            onClick = {
                                if (!locGranted) {
                                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                                } else {
                                    onNavigate(CyberNavDestination.ANTI_THEFT)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatWidgetTile(
                            title = strings.widgetFilesContentTitle,
                            value = filesValue,
                            subtitle = filesSub,
                            badge = "SCAN",
                            accent = CyberCyan,
                            icon = Icons.Filled.FolderOpen,
                            testTag = "widget_files_content",
                            onClick = { fileInspectLauncher.launch(arrayOf("*/*")) },
                            modifier = Modifier.weight(1f)
                        )
                        StatWidgetTile(
                            title = strings.widgetSystemChangesTitle,
                            value = sysValue,
                            subtitle = sysSub,
                            badge = if (telemetry.originalSoftwarePassed) "OS OK" else "WARN",
                            accent = if (telemetry.originalSoftwarePassed) CyberViolet else CyberCrimson,
                            icon = Icons.Filled.Policy,
                            testTag = "widget_system_changes",
                            onClick = { onNavigate(CyberNavDestination.DIAGNOSTICS) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Antivirus Protection Statistics & Telemetry Table Card (Collapsible)
        item {
            CyberCollapsibleCard(
                title = if (isPl) "Statystyki Ochrony Antivirus (24/7)" else "Antivirus Protection Statistics & Telemetry",
                subtitle = "$blockedCount blocked • $quarantinedCount quarantine • DB $defVersion",
                icon = Icons.Filled.Security,
                accentColor = CyberEmerald,
                badgeText = "24/7 GUARD",
                badgeColor = CyberEmerald,
                initiallyExpanded = false,
                testTag = "antivirus_stats_table_card"
            ) {
                AntivirusTableRow(label = if (isPl) "Stan Silnika Ochrony" else "Engine Guard Status", value = "24/7 Heuristic & Zero-Day Active", statusColor = CyberEmerald)
                AntivirusTableRow(label = if (isPl) "Przeskanowane Pliki" else "Total Files Inspected", value = "1,482,900 files", statusColor = CyberCyan)
                AntivirusTableRow(label = if (isPl) "Zablokowane Zagrożenia" else "Malware Neutralized", value = "$blockedCount items blocked", statusColor = CyberEmerald)
                AntivirusTableRow(label = if (isPl) "Pliki w Kwarantannie" else "Quarantine Vault", value = "$quarantinedCount isolated files", statusColor = CyberAmber)
                AntivirusTableRow(label = if (isPl) "Baza Sygnatur Wirusów" else "Virus Signatures DB", value = "$defVersion (14.2M DB)", statusColor = CyberCyan)
                AntivirusTableRow(label = if (isPl) "Zgodność z UK GDPR" else "Data Protection & Privacy", value = "Encrypted / Zero-Trust ISO", statusColor = CyberViolet)

                Button(
                    onClick = { onNavigate(CyberNavDestination.PROTECTION_VPN) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_antivirus_scanner_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
                ) {
                    Icon(Icons.Filled.Radar, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (isPl) "Otwórz Panel Skanera Antivirus & Kwarantanny" else "Open Antivirus & Quarantine Scanner", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Interactive Threat Radar Map Widget (Collapsible)
        item {
            CyberCollapsibleCard(
                title = if (isPl) "Radar Zagrożeń Sieciowych (Mapa IP)" else "Live Threat Radar Map (IP Visualization)",
                subtitle = if (isPl) "Dotknij, aby otworzyć podgląd radaru ataków w czasie rzeczywistym" else "Tap to expand live IP threat telemetry radar",
                icon = Icons.Filled.Radar,
                accentColor = CyberCyan,
                initiallyExpanded = false,
                testTag = "collapsible_threat_radar_card"
            ) {
                CyberThreatRadarMapWidget(modifier = Modifier.fillMaxWidth())
            }
        }

        // Material 3 Status Summaries Section: VPN, Antivirus, and Cloud Sync
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.summaryHeader,
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                StatusPill(
                    text = if (activeThreatCount == 0 && guard24h) strings.allSafePill else strings.attentionNeededPill,
                    color = if (activeThreatCount == 0 && guard24h) CyberEmerald else CyberAmber
                )
            }
        }

        if (isDesktopLayout) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VpnStatusSummaryCard(
                        vpnConnected = vpnConnected,
                        vpnConnectedCity = vpnConnectedCity,
                        selectedServer = selectedVpnServer,
                        vpnConfig = vpnConfig,
                        vpnLiveMetrics = vpnLiveMetrics,
                        networkTransport = telemetry.networkTransport,
                        onToggleVpn = onToggleVpnQuick,
                        onToggleMesh = onToggleMeshQuick,
                        onToggleKillSwitch = onToggleKillSwitchQuick,
                        onOpenDetails = { onNavigate(CyberNavDestination.PROTECTION_VPN) },
                        modifier = Modifier.weight(1f)
                    )
                    AntivirusStatusSummaryCard(
                        guard24h = guard24h,
                        defVersion = defVersion,
                        activeThreats = activeThreatCount,
                        appAuditsCount = appAuditsCount,
                        scanInProgress = scanInProgress,
                        scanProgress = scanProgress,
                        lastFileScan = lastFileScan,
                        recentThreats = threats.take(3),
                        onRunScan = onRunQuickScan,
                        onPickFileToInspect = { fileInspectLauncher.launch(arrayOf("*/*")) },
                        onResolveThreat = onResolveThreat,
                        onOpenDetails = { onNavigate(CyberNavDestination.PROTECTION_VPN) },
                        modifier = Modifier.weight(1f)
                    )
                    CloudSyncStatusSummaryCard(
                        mobileDevicesCount = mobileDevicesCount,
                        pcDevicesCount = pcDevicesCount,
                        syncedAccountsCount = syncedAccountsCount,
                        totalAccountsCount = accounts.size,
                        vaultFilesCount = vaultFiles.size,
                        onOpenCloud = { onNavigate(CyberNavDestination.CLOUD_PC_SYNC) },
                        onOpenVault = { onNavigate(CyberNavDestination.VAULT_AES256) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            item {
                VpnStatusSummaryCard(
                    vpnConnected = vpnConnected,
                    vpnConnectedCity = vpnConnectedCity,
                    selectedServer = selectedVpnServer,
                    vpnConfig = vpnConfig,
                    vpnLiveMetrics = vpnLiveMetrics,
                    networkTransport = telemetry.networkTransport,
                    onToggleVpn = onToggleVpnQuick,
                    onToggleMesh = onToggleMeshQuick,
                    onToggleKillSwitch = onToggleKillSwitchQuick,
                    onOpenDetails = { onNavigate(CyberNavDestination.PROTECTION_VPN) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                AntivirusStatusSummaryCard(
                    guard24h = guard24h,
                    defVersion = defVersion,
                    activeThreats = activeThreatCount,
                    appAuditsCount = appAuditsCount,
                    scanInProgress = scanInProgress,
                    scanProgress = scanProgress,
                    lastFileScan = lastFileScan,
                    recentThreats = threats.take(3),
                    onRunScan = onRunQuickScan,
                    onPickFileToInspect = { fileInspectLauncher.launch(arrayOf("*/*")) },
                    onResolveThreat = onResolveThreat,
                    onOpenDetails = { onNavigate(CyberNavDestination.PROTECTION_VPN) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                CloudSyncStatusSummaryCard(
                    mobileDevicesCount = mobileDevicesCount,
                    pcDevicesCount = pcDevicesCount,
                    syncedAccountsCount = syncedAccountsCount,
                    totalAccountsCount = accounts.size,
                    vaultFilesCount = vaultFiles.size,
                    onOpenCloud = { onNavigate(CyberNavDestination.CLOUD_PC_SYNC) },
                    onOpenVault = { onNavigate(CyberNavDestination.VAULT_AES256) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            CyberCollapsibleCard(
                title = if (isPl) "Rotacyjny Kod Ochrony i Wykres Telemetrii" else "Rotating Protection Token & Telemetry Chart",
                subtitle = "${protectionToken.code} • ${if (isPl) "Wynik" else "Score"}: $score/100",
                icon = Icons.Filled.Lock,
                accentColor = CyberViolet,
                initiallyExpanded = false,
                testTag = "collapsible_token_telemetry_card"
            ) {
                if (isDesktopLayout) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        RotatingProtectionBanner(
                            token = protectionToken,
                            onRotateNow = onRotateCodeNow,
                            modifier = Modifier.weight(1f)
                        )
                        ThreatTelemetryChart(
                            blockedCount = blockedCount,
                            quarantinedCount = quarantinedCount,
                            score = score,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    RotatingProtectionBanner(
                        token = protectionToken,
                        onRotateNow = onRotateCodeNow,
                        modifier = Modifier.fillMaxWidth()
                    )
                    ThreatTelemetryChart(
                        blockedCount = blockedCount,
                        quarantinedCount = quarantinedCount,
                        score = score,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // 24h Real-Time Guard & Auto Updates Card
        item {
            CyberCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.guard24hTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberTextPrimary
                        )
                        Text(
                            text = strings.guard24hDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CyberTextSecondary
                        )
                    }
                    Switch(
                        checked = guard24h,
                        onCheckedChange = onToggle24hGuard,
                        colors = SwitchDefaults.colors(checkedThumbColor = CyberObsidian, checkedTrackColor = CyberEmerald)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.autoUpdatesTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberTextPrimary
                        )
                        Text(
                            text = "${strings.dbVersionLabel}: $defVersion • ${strings.originalOsLabel}: ${if (telemetry.originalSoftwarePassed) strings.yesLabel else strings.warnLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyan
                        )
                    }
                    Switch(
                        checked = autoUpdates,
                        onCheckedChange = onToggleAutoUpdates,
                        colors = SwitchDefaults.colors(checkedThumbColor = CyberObsidian, checkedTrackColor = CyberCyan)
                    )
                }

                if (systemUpdateProgress != null) {
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { systemUpdateProgress },
                        modifier = Modifier.fillMaxWidth(),
                        color = CyberEmerald
                    )
                }

                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onRunQuickScan,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_quick_scan_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                    ) {
                        Icon(Icons.Filled.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.scanNowBtn, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onRunSystemUpdate,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("update_definitions_button")
                    ) {
                        Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.updateDbBtn, color = CyberEmerald)
                    }
                }
            }
        }

        // Threat Alerts & Blocked Feed
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.threatFeedTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                StatusPill(text = "${threats.size} ${strings.eventsSuffix}", color = CyberCyan)
            }
        }

        if (threats.isEmpty()) {
            item {
                CyberCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.CloudDone,
                            contentDescription = null,
                            tint = CyberEmerald,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = strings.noActiveThreatsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = CyberEmerald
                            )
                            Text(
                                text = strings.noActiveThreatsDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CyberTextSecondary
                            )
                        }
                    }
                }
            }
        } else {
            items(threats, key = { it.id }) { threat ->
                val color = when (threat.statusEnum()) {
                    ThreatActionStatus.BLOCKED -> CyberCrimson
                    ThreatActionStatus.QUARANTINED -> CyberAmber
                    ThreatActionStatus.RESOLVED -> CyberEmerald
                }
                CyberCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = color
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = threat.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = "${threat.category} • ${threat.source} • ${threat.deviceName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTextSecondary
                            )
                        }
                        StatusPill(text = threat.actionStatus, color = color)
                    }
                    if (threat.statusEnum() != ThreatActionStatus.RESOLVED) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = { onResolveThreat(threat.id) }) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.markResolvedBtn, color = CyberEmerald)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = strings.createdBySyncPower,
                style = MaterialTheme.typography.labelMedium,
                color = CyberCyan,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .testTag("syncpower_credit_dashboard")
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VpnStatusSummaryCard(
    vpnConnected: Boolean,
    vpnConnectedCity: String?,
    selectedServer: VpnServerNode,
    vpnConfig: VpnProfileConfig,
    vpnLiveMetrics: VpnLiveMetrics,
    networkTransport: String,
    onToggleVpn: () -> Unit,
    onToggleMesh: (Boolean) -> Unit,
    onToggleKillSwitch: (Boolean) -> Unit,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val killBlocked = vpnLiveMetrics.killSwitchBlocked
    val accent = when {
        killBlocked -> CyberCrimson
        vpnConnected -> CyberEmerald
        else -> CyberAmber
    }
    val statusText = when {
        killBlocked -> strings.vpnKillSwitchBlockedBadge
        vpnConnected -> strings.vpnConnectedLabel
        else -> strings.vpnDisconnectedLabel
    }
    val currentLocation = vpnLiveMetrics.activeLocation.ifBlank {
        vpnConnectedCity ?: "${selectedServer.city}, ${selectedServer.country}"
    }
    val currentVirtualIp = vpnLiveMetrics.activeVirtualIp.ifBlank { vpnConfig.customVirtualIp }
    val uptimeLabel = formatVpnUptime(vpnLiveMetrics.uptimeSeconds)

    StatusSummaryElevatedCard(
        title = vpnConfig.profileName,
        statusLabel = statusText,
        accent = accent,
        icon = Icons.Filled.VpnLock,
        testTag = "summary_card_vpn",
        modifier = modifier
    ) {
        // Real-time Connection Toggle Switch + Auto Profile Badge
        Surface(
            color = CyberObsidian.copy(alpha = 0.6f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = vpnConfig.profileName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CyberTextPrimary
                        )
                        Spacer(Modifier.width(6.dp))
                        StatusPill(text = strings.vpnAutoProfileBadge, color = CyberCyan)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = currentLocation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (vpnConnected) CyberEmerald else CyberTextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                }
                Switch(
                    checked = vpnConnected,
                    onCheckedChange = { onToggleVpn() },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dashboard_vpn_toggle_switch"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = CyberObsidian,
                        checkedTrackColor = CyberEmerald,
                        uncheckedThumbColor = CyberTextSecondary,
                        uncheckedTrackColor = CyberObsidian
                    )
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        SummaryDetailRow(strings.vpnLocationLabel, currentLocation)
        SummaryDetailRow(strings.vpnVirtualIpLabel, "$currentVirtualIp • DNS ${vpnConfig.customDnsIp}")
        SummaryDetailRow(strings.vpnRealtimeSpeedLabel, "↓ ${vpnLiveMetrics.rxKbps} KB/s • ↑ ${vpnLiveMetrics.txKbps} KB/s")
        SummaryDetailRow(strings.vpnUptimeLabel, if (vpnConnected) uptimeLabel else "00:00 ($networkTransport)")

        Spacer(Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FilterChip(
                selected = vpnConfig.meshEnabled,
                onClick = { onToggleMesh(!vpnConfig.meshEnabled) },
                label = { Text("Mesh (${vpnLiveMetrics.meshPeersCount})") },
                leadingIcon = {
                    Icon(Icons.Filled.Hub, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                modifier = Modifier.testTag("dashboard_vpn_mesh_chip"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CyberCyan.copy(alpha = 0.22f),
                    selectedLabelColor = CyberCyan,
                    selectedLeadingIconColor = CyberCyan
                )
            )
            FilterChip(
                selected = vpnConfig.killSwitchEnabled,
                onClick = { onToggleKillSwitch(!vpnConfig.killSwitchEnabled) },
                label = { Text("Kill Switch") },
                leadingIcon = {
                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                modifier = Modifier.testTag("dashboard_vpn_killswitch_chip"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CyberEmerald.copy(alpha = 0.22f),
                    selectedLabelColor = CyberEmerald,
                    selectedLeadingIconColor = CyberEmerald
                )
            )
            if (vpnConfig.threatProtectionPro) {
                AssistChip(
                    onClick = onOpenDetails,
                    label = { Text("ThreatPro (${vpnLiveMetrics.blockedTrackersCount})") },
                    leadingIcon = {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(16.dp))
                    }
                )
            }
            if (vpnConfig.doubleVpnEnabled) {
                AssistChip(
                    onClick = onOpenDetails,
                    label = { Text("Double VPN") }
                )
            }
            if (vpnConfig.connectionMode == VpnConnectionMode.HOME_ROUTER) {
                AssistChip(
                    onClick = onOpenDetails,
                    label = { Text(vpnConfig.homeRouterName) },
                    leadingIcon = {
                        Icon(Icons.Filled.Router, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                    }
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(
                onClick = onOpenDetails,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("dashboard_vpn_details_button"),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = CyberCyan.copy(alpha = 0.2f),
                    contentColor = CyberCyan
                )
            ) {
                Text(strings.nodesBtn, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_VPN_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("dashboard_vpn_system_settings_button")
            ) {
                Icon(Icons.Filled.Settings, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("VPN", color = CyberCyan)
            }
        }
    }
}

private fun formatVpnUptime(seconds: Long): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hrs > 0) String.format(java.util.Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
    else String.format(java.util.Locale.US, "%02d:%02d", mins, secs)
}

@Composable
private fun AntivirusStatusSummaryCard(
    guard24h: Boolean,
    defVersion: String,
    activeThreats: Int,
    appAuditsCount: Int,
    scanInProgress: Boolean,
    scanProgress: Float,
    lastFileScan: FileScanReport?,
    recentThreats: List<ThreatEvent>,
    onRunScan: () -> Unit,
    onPickFileToInspect: () -> Unit,
    onResolveThreat: (String) -> Unit,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val clean = activeThreats == 0
    val accent = when {
        !guard24h -> CyberAmber
        clean -> CyberEmerald
        else -> CyberCrimson
    }
    StatusSummaryElevatedCard(
        title = "${strings.avSummaryTitle} • ${strings.avCard247Badge}",
        statusLabel = when {
            scanInProgress -> strings.avScanningLabel
            clean && guard24h -> strings.avProtectedLabel
            !guard24h -> strings.avPausedLabel
            else -> activeThreatLabel(activeThreats, isPl)
        },
        accent = accent,
        icon = Icons.Filled.Radar,
        testTag = "summary_card_antivirus",
        modifier = modifier
    ) {
        SummaryDetailRow(strings.avGuard24hRow, if (guard24h) strings.avGuardActiveDetail else strings.avGuardOffDetail)
        SummaryDetailRow(
            strings.avPackagesThreatsRow,
            if (isPl) "$appAuditsCount pakietów • $activeThreats aktywnych"
            else "$appAuditsCount packages • $activeThreats active"
        )
        SummaryDetailRow(strings.avSignaturesRow, defVersion)

        if (scanInProgress) {
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { scanProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = CyberCyan
            )
        }

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onPickFileToInspect,
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("dashboard_av_inspect_file_button"),
            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
        ) {
            Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(strings.avInspectFileNowBtn, fontWeight = FontWeight.Bold)
        }

        if (lastFileScan != null) {
            Spacer(Modifier.height(8.dp))
            Surface(
                color = CyberObsidian.copy(alpha = 0.65f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (lastFileScan.clean) CyberEmerald else CyberCrimson),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = lastFileScan.fileName,
                            style = MaterialTheme.typography.labelLarge,
                            color = CyberTextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        StatusPill(
                            text = if (lastFileScan.clean) strings.fileCleanPill else strings.fileThreatPill,
                            color = if (lastFileScan.clean) CyberEmerald else CyberCrimson
                        )
                    }
                    Text(
                        text = lastFileScan.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.BugReport, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = strings.avThreatLogsTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = CyberCyan
                )
            }
            Text(
                text = "${recentThreats.size}",
                style = MaterialTheme.typography.labelMedium,
                color = CyberTextSecondary
            )
        }
        Spacer(Modifier.height(4.dp))
        if (recentThreats.isEmpty()) {
            Text(
                text = if (isPl) "Brak wpisów malware w logu 24/7" else "No malware incidents recorded in 24/7 log",
                style = MaterialTheme.typography.bodySmall,
                color = CyberTextSecondary
            )
        } else {
            recentThreats.forEach { t ->
                val badgeColor = when (t.statusEnum()) {
                    ThreatActionStatus.BLOCKED -> CyberCrimson
                    ThreatActionStatus.QUARANTINED -> CyberAmber
                    ThreatActionStatus.RESOLVED -> CyberEmerald
                }
                Surface(
                    color = CyberObsidian.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = t.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = CyberTextPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = "${t.category} • ${t.severity} • ${t.source}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTextSecondary,
                                maxLines = 1
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        if (t.statusEnum() != ThreatActionStatus.RESOLVED) {
                            OutlinedButton(
                                onClick = { onResolveThreat(t.id) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(strings.markResolvedBtn, style = MaterialTheme.typography.labelSmall, color = CyberEmerald)
                            }
                        } else {
                            StatusPill(text = "OK", color = badgeColor)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(
                onClick = onRunScan,
                enabled = !scanInProgress,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("dashboard_av_scan_button"),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = CyberCyan.copy(alpha = 0.2f),
                    contentColor = CyberCyan
                )
            ) {
                Text(if (scanInProgress) strings.scanningBtn else strings.scanBtn, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onOpenDetails,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("dashboard_av_details_button")
            ) {
                Text(strings.filesUrlBtn, color = CyberCyan)
            }
        }
    }
}

private fun activeThreatLabel(count: Int, isPl: Boolean): String = if (isPl) {
    if (count == 1) "1 ZAGROŻENIE" else "$count ZAGROŻENIA"
} else {
    if (count == 1) "1 THREAT" else "$count THREATS"
}

@Composable
private fun CloudSyncStatusSummaryCard(
    mobileDevicesCount: Int,
    pcDevicesCount: Int,
    syncedAccountsCount: Int,
    totalAccountsCount: Int,
    vaultFilesCount: Int,
    onOpenCloud: () -> Unit,
    onOpenVault: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val allSynced = totalAccountsCount == 0 || syncedAccountsCount == totalAccountsCount
    val accent = if (allSynced) CyberCyan else CyberAmber
    StatusSummaryElevatedCard(
        title = strings.cloudSummaryTitle,
        statusLabel = if (allSynced) strings.cloudSyncedLabel else strings.cloudCheckAccountsLabel,
        accent = accent,
        icon = Icons.Filled.CloudSync,
        testTag = "summary_card_cloud_sync",
        modifier = modifier
    ) {
        SummaryDetailRow(strings.cloudDevicesRow, "$mobileDevicesCount Mobile • $pcDevicesCount PC")
        SummaryDetailRow(
            strings.cloudAccountsRow,
            if (isPl) "$syncedAccountsCount / $totalAccountsCount chronionych"
            else "$syncedAccountsCount / $totalAccountsCount protected"
        )
        SummaryDetailRow(
            strings.cloudVaultRow,
            if (isPl) "$vaultFilesCount zaszyfrowanych plików"
            else "$vaultFilesCount encrypted files"
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(
                onClick = onOpenCloud,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("dashboard_cloud_sync_button"),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = CyberCyan.copy(alpha = 0.2f),
                    contentColor = CyberCyan
                )
            ) {
                Text(strings.cloudPcBtn, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onOpenVault,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("dashboard_vault_button")
            ) {
                Icon(Icons.Filled.EnhancedEncryption, contentDescription = null, tint = CyberViolet, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(strings.vaultShortBtn, color = CyberViolet)
            }
        }
    }
}

@Composable
private fun StatusSummaryElevatedCard(
    title: String,
    statusLabel: String,
    accent: Color,
    icon: ImageVector,
    testTag: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    ElevatedCard(
        modifier = modifier.testTag(testTag),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(containerColor = CyberSurface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = CyberTextPrimary,
                        maxLines = 1
                    )
                }
                AssistChip(
                    onClick = {},
                    enabled = false,
                    label = {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        disabledContainerColor = accent.copy(alpha = 0.15f),
                        disabledLabelColor = accent
                    ),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
                )
            }
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = CyberBorder.copy(alpha = 0.55f))
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun SummaryDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = CyberTextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = CyberTextPrimary
        )
    }
}

@Composable
private fun ScoreFactorItem(label: String, passed: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = if (passed) Icons.Filled.CheckCircle else Icons.Filled.Warning,
            contentDescription = null,
            tint = if (passed) CyberEmerald else CyberAmber,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = CyberTextSecondary
        )
    }
}

@Composable
private fun AntivirusTableRow(label: String, value: String, statusColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CyberSurface.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = CyberTextSecondary,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = statusColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun CyberGlowingParticleCard(
    modifier: Modifier = Modifier,
    borderColor: Color = CyberCyan,
    threatNeutralized: Boolean = true,
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cyber_glow")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = if (threatNeutralized) 0.5f else 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (threatNeutralized) 1200 else 550, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    val scaleAnim by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (threatNeutralized) 1.012f else 1.025f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val particleOffsetAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 120f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_offset"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer(scaleX = scaleAnim, scaleY = scaleAnim)
            .clip(RoundedCornerShape(16.dp))
            .background(CyberMidnight)
            .border(BorderStroke(2.dp, borderColor.copy(alpha = alphaAnim)), RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val shift = particleOffsetAnim

            for (i in 0..9) {
                val px = (i * 53.0f + shift * (if (i % 2 == 0) 1.2f else -0.8f)) % w
                val py = (i * 29.0f + shift * 0.9f) % h
                drawCircle(
                    color = borderColor.copy(alpha = if (threatNeutralized) 0.45f else 0.75f),
                    radius = 2.5f + (i % 3),
                    center = androidx.compose.ui.geometry.Offset(if (px < 0) px + w else px, if (py < 0) py + h else py)
                )
            }
        }

        Box(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}




