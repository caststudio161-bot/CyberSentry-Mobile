package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VpnLock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DeviceTelemetry
import com.example.data.model.PermissionWidgetState
import com.example.ui.components.CyberCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberViolet

/**
 * Restricted Guest Dashboard (without account):
 * Hides full navigation menu & advanced tools; exposes ONLY Basic Antivirus, Basic VPN,
 * and a clear Unlock Full Access (Register / Sign In) banner.
 */
@Composable
fun GuestBasicDashboard(
    telemetry: DeviceTelemetry,
    vpnConnected: Boolean,
    vpnConnectedCity: String,
    scanInProgress: Boolean,
    scanProgress: Float,
    appAuditsCount: Int,
    permissionState: PermissionWidgetState = PermissionWidgetState(),
    onRunQuickScan: () -> Unit,
    onToggleVpn: () -> Unit,
    onOpenAuth: () -> Unit,
    onOpenFullLegalDocs: () -> Unit = {}
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberObsidian)
            .testTag("guest_basic_dashboard"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Protection by CyberSentry Shield Header
        item {
            CyberCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CyberCyan
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.cybersentry_logo),
                        contentDescription = "Protection by CyberSentry",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Protection by CyberSentry",
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPl) "Tryb Podstawowy (Bez Konta) • Antywirus i VPN"
                            else "Basic Mode (No Account) • Antivirus & VPN",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberCyan
                        )
                    }
                    StatusPill(
                        text = if (isPl) "PODSTAWOWY" else "BASIC",
                        color = CyberAmber
                    )
                }
            }
        }

        // 1. Basic Antivirus Quick Scan Card
        item {
            CyberCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CyberEmerald
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Security, contentDescription = null, tint = CyberEmerald)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isPl) "Podstawowy Antywirus" else "Basic Antivirus Scanner",
                                style = MaterialTheme.typography.titleMedium,
                                color = CyberTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        StatusPill(text = "FREE", color = CyberEmerald)
                    }

                    Text(
                        text = if (isPl) {
                            "Urządzenie: ${telemetry.manufacturer} ${telemetry.model} • Przeskanowane aplikacje: $appAuditsCount • Root: ${if (telemetry.rootDetected) "Wykryto" else "Brak"}"
                        } else {
                            "Device: ${telemetry.manufacturer} ${telemetry.model} • Audited apps: $appAuditsCount • Root: ${if (telemetry.rootDetected) "Detected" else "Clean"}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )

                    if (scanInProgress) {
                        LinearProgressIndicator(
                            progress = { scanProgress.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                            color = CyberEmerald,
                            trackColor = CyberMidnight
                        )
                    }

                    Button(
                        onClick = onRunQuickScan,
                        enabled = !scanInProgress,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberEmerald,
                            contentColor = CyberObsidian
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("guest_antivirus_scan_btn")
                    ) {
                        Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (scanInProgress) {
                                if (isPl) "Skanowanie urządzenia..." else "Scanning device..."
                            } else {
                                if (isPl) "Uruchom Skan Antywirusowy" else "Run Antivirus Scan"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 2. Basic VPN Tunnel Card
        item {
            CyberCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (vpnConnected) CyberEmerald else CyberCyan
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.VpnLock, contentDescription = null, tint = if (vpnConnected) CyberEmerald else CyberCyan)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isPl) "Podstawowy Tunel VPN" else "Basic CyberSentry VPN",
                                style = MaterialTheme.typography.titleMedium,
                                color = CyberTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        StatusPill(
                            text = if (vpnConnected) (if (isPl) "POŁĄCZONO" else "CONNECTED") else (if (isPl) "ROZŁĄCZONO" else "OFF"),
                            color = if (vpnConnected) CyberEmerald else CyberTextSecondary
                        )
                    }

                    Text(
                        text = if (vpnConnected) {
                            if (isPl) "Aktywny szyfrowany tunel VPN ($vpnConnectedCity)."
                            else "Encrypted VPN tunnel active ($vpnConnectedCity)."
                        } else {
                            if (isPl) "Włącz szyfrowanie ruchu sieciowego i ochronę IP jednym kliknięciem."
                            else "Enable encrypted network tunneling and IP privacy with one tap."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )

                    OutlinedButton(
                        onClick = onToggleVpn,
                        border = BorderStroke(1.dp, if (vpnConnected) CyberEmerald else CyberCyan),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("guest_vpn_toggle_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VpnLock,
                            contentDescription = null,
                            tint = if (vpnConnected) CyberEmerald else CyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (vpnConnected) {
                                if (isPl) "Rozłącz VPN" else "Disconnect VPN"
                            } else {
                                if (isPl) "Połącz z VPN" else "Connect VPN"
                            },
                            color = if (vpnConnected) CyberEmerald else CyberCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 3. Unlock Full Access (Register or Log In) Banner
        item {
            Surface(
                color = CyberMidnight,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, CyberViolet),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = CyberViolet, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (isPl) "Odblokuj Pełny Dostęp do Usług" else "Unlock Full Access to All Services",
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = if (isPl) {
                            "Zarejestruj się lub zaloguj, aby odblokować pełne menu i moduły: Sejf AES-256, Anti-Theft (zdalny alarm Mobile/PC, kamera intruza, Device Admin), Diagnostykę i Fix Tools, 4-stronicowe raporty PDF, Doradcę AI, CyberSentry TV, Subkonta Członków oraz Skrzynkę Wsparcia."
                        } else {
                            "Register or sign in to unlock the full menu and modules: AES-256 Vault, Anti-Theft (cross-device remote siren, intruder photo, Device Admin), Diagnostics & Fix Tools, 4-page PDF reports, AI Advisor, CyberSentry TV, Sub-Account Members, and Support Inbox."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )

                    Button(
                        onClick = onOpenAuth,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberCyan,
                            contentColor = CyberObsidian
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("guest_unlock_full_access_btn")
                    ) {
                        Icon(Icons.Filled.Login, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isPl) "Zarejestruj się lub Zaloguj" else "Register or Sign In",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 4. Bottom Legal Documents, Zero-Trust Disclaimer, Authorization Original Certificate & Contact Hub
        item {
            GuestComplianceBottomHub(
                telemetry = telemetry,
                permissionState = permissionState,
                onOpenFullLegalDocs = onOpenFullLegalDocs
            )
        }
    }
}
