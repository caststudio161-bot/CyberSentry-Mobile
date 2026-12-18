package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VpnLock
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WorkspacePremium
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
import com.example.data.model.DeviceTelemetry
import com.example.data.model.SubscriptionTier
import com.example.data.model.VpnLiveMetrics
import com.example.data.model.VpnProfileConfig
import com.example.data.model.VpnServerNode
import com.example.ui.components.CyberAuditScoreRing
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberDualWaveformChart
import com.example.ui.components.CyberEncryptedTunnelWorldMap
import com.example.ui.components.CyberHologramShieldHero
import com.example.ui.components.CyberLiveNetworkRadar
import com.example.ui.components.StatusPill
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
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.DisplayFontFamily

/**
 * Mobile Phone HUD Stage matching Screenshot #3:
 * - Holographic Shield Hero with SYSTEM STATUS: SECURE & RUN SYSTEM SCAN button
 * - Real-Time Threat Monitor + Secure VPN cards
 * - 2x2 Quick Security Module Tiles (Wi-Fi Security, App Privacy Lock, Identity Protector, Safe Browsing)
 */
@Composable
fun MobileCyberHudStage(
    score: Int,
    activeTier: SubscriptionTier,
    guard24h: Boolean,
    activeThreatCount: Int,
    appAuditsCount: Int,
    accountsCount: Int,
    vaultFilesCount: Int,
    vpnConnected: Boolean,
    vpnConnectedCity: String?,
    selectedVpnServer: VpnServerNode,
    vpnConfig: VpnProfileConfig,
    vpnLiveMetrics: VpnLiveMetrics,
    telemetry: DeviceTelemetry,
    scanInProgress: Boolean,
    scanProgress: Float,
    onRunQuickScan: () -> Unit,
    onToggleVpnQuick: () -> Unit,
    onOpenHologramReport: () -> Unit,
    onNavigate: (CyberNavDestination) -> Unit
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val isSecure = activeThreatCount == 0 && guard24h

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mobile_cyber_hud_stage"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Subtle mode & tier status bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(
                text = if (isPl) "MOBILNY PANEL SOC • ${activeTier.name}" else "MOBILE SECURITY HUD • ${activeTier.name}",
                color = CyberCyan
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    color = CyberMidnight,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, CyberEmerald.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenHologramReport)
                        .testTag("open_hologram_report_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(15.dp))
                        Text(
                            text = "$score%",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    color = CyberViolet.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, CyberViolet.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onNavigate(CyberNavDestination.ACCOUNT_BILLING) }
                        .testTag("dashboard_plan_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = CyberViolet, modifier = Modifier.size(15.dp))
                        Text(
                            text = if (isPl) "Plan" else "Plan",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Glowing Holographic Shield Hero
        CyberHologramShieldHero(
            statusLabel = if (isSecure) {
                if (isPl) "STATUS SYSTEMU: BEZPIECZNY" else "SYSTEM STATUS: SECURE"
            } else {
                if (isPl) "STATUS SYSTEMU: WYMAGA UWAGI" else "SYSTEM STATUS: ACTION NEEDED"
            },
            shieldLabel = if (guard24h) {
                if (isPl) "TARCZA ZAGROŻEŃ: AKTYWNA" else "THREAT SHIELD: ACTIVE"
            } else {
                if (isPl) "TARCZA ZAGROŻEŃ: WSTRZYMANA" else "THREAT SHIELD: PAUSED"
            },
            subtitle = if (isPl) {
                "$activeThreatCount zagrożeń • $appAuditsCount aplikacji zweryfikowanych • Ochrona 24/7"
            } else {
                "$activeThreatCount threats found • $appAuditsCount apps verified • Real-time defense active"
            },
            isSecure = isSecure,
            scanInProgress = scanInProgress,
            scanProgress = scanProgress,
            ctaText = if (scanInProgress) {
                if (isPl) "SKANOWANIE ${(scanProgress * 100).toInt()}%..." else "SCANNING ${(scanProgress * 100).toInt()}%..."
            } else {
                if (isPl) "URUCHOM SKAN SYSTEMU" else "RUN SYSTEM SCAN"
            },
            onPrimaryAction = onRunQuickScan
        )

        // Real-Time Threat Monitor Card
        CyberCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigate(CyberNavDestination.THREAT_MAP) }
                .testTag("hud_realtime_threat_monitor_card"),
            borderColor = CyberCyan.copy(alpha = 0.55f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Radar, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(20.dp))
                    Text(
                        text = if (isPl) "MONITOR ZAGROŻEŃ NA ŻYWO" else "REAL-TIME THREAT MONITOR",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = DisplayFontFamily, letterSpacing = 0.8.sp),
                        color = CyberTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusPill(
                    text = if (activeThreatCount == 0) {
                        if (isPl) "0 zagrożeń" else "0 threats"
                    } else {
                        "$activeThreatCount ${if (isPl) "alertów" else "alerts"}"
                    },
                    color = if (activeThreatCount == 0) CyberEmerald else CyberCrimson
                )
            }
            Spacer(Modifier.height(10.dp))
            CyberDualWaveformChart(height = 84.dp)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                HudMetricBadge(
                    label = if (isPl) "Aplikacje" else "Apps",
                    value = "$appAuditsCount ${if (isPl) "OK" else "Verified"}",
                    color = CyberEmerald
                )
                HudMetricBadge(
                    label = if (isPl) "Sejf AES" else "Vault",
                    value = "$vaultFilesCount ${if (isPl) "plików" else "Files"}",
                    color = CyberCyan
                )
                HudMetricBadge(
                    label = if (isPl) "Ochrona WWW" else "Web Guard",
                    value = if (guard24h) (if (isPl) "Aktywna" else "Active") else "Off",
                    color = if (guard24h) CyberEmerald else CyberAmber
                )
            }
        }

        // Secure VPN Card (matches Screenshot #3 right panel)
        CyberCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("hud_secure_vpn_card"),
            borderColor = if (vpnConnected) CyberEmerald else CyberCyan.copy(alpha = 0.65f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        Icons.Filled.VpnLock,
                        contentDescription = null,
                        tint = if (vpnConnected) CyberEmerald else CyberCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = if (isPl) "BEZPIECZNY VPN" else "SECURE VPN",
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = DisplayFontFamily, letterSpacing = 0.8.sp),
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (vpnConnected) {
                                if (isPl) "POŁĄCZONY • ${vpnConfig.protocol.shortLabel}" else "CONNECTED • ${vpnConfig.protocol.shortLabel}"
                            } else {
                                if (isPl) "GOTOWY • ${vpnConfig.protocol.shortLabel}" else "STANDBY • ${vpnConfig.protocol.shortLabel}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (vpnConnected) CyberEmerald else CyberAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Switch(
                    checked = vpnConnected,
                    onCheckedChange = { onToggleVpnQuick() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = CyberObsidian,
                        checkedTrackColor = CyberCyan
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("hud_mobile_vpn_switch")
                )
            }
            Spacer(Modifier.height(10.dp))
            Surface(
                color = CyberObsidian.copy(alpha = 0.72f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CyberBorder.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onNavigate(CyberNavDestination.PROTECTION_VPN) }
                    .testTag("hud_mobile_vpn_server_selector")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${selectedVpnServer.countryCode} • ${vpnConnectedCity ?: "${selectedVpnServer.city}, ${selectedVpnServer.country}"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${selectedVpnServer.latencyMs} ms",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "IP: ${vpnLiveMetrics.activeVirtualIp.ifBlank { vpnConfig.customVirtualIp }} [Masked] • ${vpnConfig.protocol.cipher}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberTextSecondary
                    )
                }
            }
        }

        // 2x2 Quick Security Tiles matching Screenshot #3 bottom grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HudQuickTile(
                icon = Icons.Filled.Wifi,
                title = if (isPl) "OCHRONA WI-FI" else "WI-FI SECURITY",
                subtitle = "${telemetry.networkTransport} (${if (isPl) "Szyfrowane" else "Encrypted"})",
                accent = CyberCyan,
                onClick = { onNavigate(CyberNavDestination.WIFI_SECURITY) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("hud_tile_wifi_security")
            )
            HudQuickTile(
                icon = Icons.Filled.Lock,
                title = if (isPl) "ZAPORA APLIKACJI" else "APP PRIVACY LOCK",
                subtitle = "$appAuditsCount ${if (isPl) "aplikacji" else "apps secured"}",
                accent = CyberEmerald,
                onClick = { onNavigate(CyberNavDestination.APP_FIREWALL) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("hud_tile_app_firewall")
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HudQuickTile(
                icon = Icons.Filled.Shield,
                title = if (isPl) "OCHRONA TOŻSAMOŚCI" else "IDENTITY PROTECTOR",
                subtitle = "$accountsCount ${if (isPl) "kont chronionych" else "accounts guarded"}",
                accent = CyberCyan,
                onClick = { onNavigate(CyberNavDestination.CREDENTIAL_BREACH) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("hud_tile_identity_protector")
            )
            HudQuickTile(
                icon = Icons.Filled.Language,
                title = if (isPl) "BEZPIECZNE WWW" else "SAFE BROWSING",
                subtitle = if (isPl) "Ochrona anty-phishing" else "Phishing guard active",
                accent = CyberEmerald,
                onClick = { onNavigate(CyberNavDestination.PHISHING_SCANNER) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("hud_tile_safe_browsing")
            )
        }
    }
}

/**
 * 3-Column Tablet Control Center matching Screenshots #1, #4 & #5:
 * Left: IDENTITY VAULT // ENCRYPTED
 * Center: ENCRYPTED TUNNEL MAP // REAL-TIME VPN ROUTING
 * Right: THREAT DEFENSE CONTROL CENTER
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TabletControlCenterStage(
    score: Int,
    guard24h: Boolean,
    activeThreatCount: Int,
    accountsCount: Int,
    vaultFilesCount: Int,
    appAuditsCount: Int,
    vpnConnected: Boolean,
    vpnConnectedCity: String?,
    selectedVpnServer: VpnServerNode,
    vpnConfig: VpnProfileConfig,
    vpnLiveMetrics: VpnLiveMetrics,
    scanInProgress: Boolean,
    onRunQuickScan: () -> Unit,
    onToggleVpnQuick: () -> Unit,
    onToggleKillSwitchQuick: (Boolean) -> Unit,
    onOpenHologramReport: () -> Unit,
    onNavigate: (CyberNavDestination) -> Unit
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tablet_control_center_stage"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 3-Column Tablet Command Surface
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // LEFT COLUMN: IDENTITY VAULT // ENCRYPTED (Screenshot #1)
            CyberCard(
                modifier = Modifier.weight(0.95f),
                borderColor = CyberBorder
            ) {
                Text(
                    text = if (isPl) "SEJF TOŻSAMOŚCI // AES-256" else "IDENTITY VAULT // ENCRYPTED",
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = DisplayFontFamily, letterSpacing = 0.8.sp),
                    color = CyberTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = CyberEmerald.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CyberEmerald.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isPl) "STATUS SEJFU:" else "VAULT STATUS:",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberTextSecondary
                        )
                        Text(
                            text = if (isPl) "ZABEZPIECZONY (AES-256)" else "SECURE & LOCKED (AES-256)",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberEmerald,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                VaultMetricLine(Icons.Filled.Shield, if (isPl) "Ochrona Kont" else "Credentials Guard", "$accountsCount ${if (isPl) "chronionych" else "Protected"}", CyberCyan)
                VaultMetricLine(Icons.Filled.Fingerprint, if (isPl) "Biometria & PIN" else "Passkeys & PIN", if (isPl) "Aktywne" else "Active", CyberEmerald)
                VaultMetricLine(Icons.Filled.Lock, if (isPl) "Pliki w Sejfie" else "Encrypted Vault", "$vaultFilesCount ${if (isPl) "plików" else "Files"}", CyberCyan)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CyberAuditScoreRing(score = score, sizeDp = 76.dp)
                    Column {
                        Text(
                            text = if (isPl) "Ocena Ochrony" else "Identity Score",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberTextSecondary
                        )
                        Text(
                            text = "$score%",
                            style = MaterialTheme.typography.headlineSmall,
                            color = CyberCyan,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = { onNavigate(CyberNavDestination.VAULT_AES256) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(if (isPl) "Sejf" else "Vault", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                    }
                    OutlinedButton(
                        onClick = { onNavigate(CyberNavDestination.CREDENTIAL_BREACH) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(if (isPl) "Wycieki" else "Leaks", style = MaterialTheme.typography.labelSmall, color = CyberEmerald)
                    }
                }
            }

            // CENTER COLUMN: ENCRYPTED TUNNEL MAP // REAL-TIME VPN ROUTING (Screenshot #1)
            CyberCard(
                modifier = Modifier.weight(1.45f),
                borderColor = if (vpnConnected) CyberEmerald.copy(alpha = 0.75f) else CyberCyan.copy(alpha = 0.7f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPl) "MAPA SZYFROWANEGO TUNELU VPN" else "ENCRYPTED TUNNEL MAP // VPN ROUTING",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = DisplayFontFamily, letterSpacing = 0.8.sp),
                        color = CyberTextPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = vpnConnected,
                        onCheckedChange = { onToggleVpnQuick() },
                        colors = SwitchDefaults.colors(checkedThumbColor = CyberObsidian, checkedTrackColor = CyberEmerald),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
                Spacer(Modifier.height(8.dp))
                CyberEncryptedTunnelWorldMap(
                    vpnConnected = vpnConnected,
                    activeLocation = vpnConnectedCity ?: "${selectedVpnServer.city}, ${selectedVpnServer.country}",
                    protocolLabel = "${vpnConfig.protocol.displayName} • ${vpnConfig.protocol.cipher}",
                    virtualIp = vpnLiveMetrics.activeVirtualIp.ifBlank { vpnConfig.customVirtualIp },
                    pingMs = selectedVpnServer.latencyMs,
                    throughputLabel = "↓ ${vpnLiveMetrics.rxKbps} KB/s",
                    mapHeight = 225.dp
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { onNavigate(CyberNavDestination.PROTECTION_VPN) },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("tablet_open_vpn_servers_btn")
                    ) {
                        Icon(Icons.Filled.VpnLock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isPl) "Serwery i Protokoły" else "Servers & Protocols", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onOpenHologramReport,
                        border = BorderStroke(1.dp, CyberEmerald),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("open_hologram_report_button")
                    ) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("SOC", color = CyberEmerald, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // RIGHT COLUMN: THREAT DEFENSE CONTROL CENTER (Screenshot #1)
            CyberCard(
                modifier = Modifier.weight(1.05f),
                borderColor = CyberBorder
            ) {
                Text(
                    text = if (isPl) "CENTRUM OBRONY SOC" else "THREAT DEFENSE CENTER",
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = DisplayFontFamily, letterSpacing = 0.8.sp),
                    color = CyberTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CyberLiveNetworkRadar(
                        activeLabel = if (guard24h) "SHIELD ACTIVE" else "SHIELD PAUSED",
                        isSecure = activeThreatCount == 0 && guard24h,
                        sizeDp = 104.dp
                    )
                }
                Spacer(Modifier.height(8.dp))
                CyberDualWaveformChart(height = 54.dp)
                Spacer(Modifier.height(8.dp))
                VaultMetricLine(Icons.Filled.CheckCircle, if (isPl) "Tarcza AI" else "AI Threat Shield", if (guard24h) "ACTIVE" else "PAUSED", CyberEmerald)
                VaultMetricLine(Icons.Filled.Security, if (isPl) "Zapora Sieciowa" else "Strict Firewall", "ON", CyberCyan)
                VaultMetricLine(Icons.Filled.Key, if (isPl) "Przeskanowano" else "Apps Audited", "$appAuditsCount", CyberCyan)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = onRunQuickScan,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("tablet_deep_scan_btn")
                    ) {
                        Text(
                            text = if (scanInProgress) "..." else (if (isPl) "SKAN" else "SCAN"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    OutlinedButton(
                        onClick = { onToggleKillSwitchQuick(!vpnConfig.killSwitchEnabled) },
                        border = BorderStroke(1.dp, if (vpnConfig.killSwitchEnabled) CyberEmerald else CyberAmber),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = "KILL SW",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (vpnConfig.killSwitchEnabled) CyberEmerald else CyberAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HudMetricBadge(label: String, value: String, color: Color) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = CyberTextSecondary)
        Text(value, style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun HudQuickTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CyberMidnight.copy(alpha = 0.88f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, CyberBorder.copy(alpha = 0.7f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = DisplayFontFamily, letterSpacing = 0.6.sp),
                    color = CyberTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun VaultMetricLine(icon: ImageVector, label: String, value: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(15.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = CyberTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(value, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
    }
}
