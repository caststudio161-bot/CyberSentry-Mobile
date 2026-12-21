package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.security.AdvancedDeviceSecurityEngine
import com.example.ui.components.CyberCollapsibleCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberViolet

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdvancedSecurityShieldsCard(
    initiallyExpanded: Boolean = false
) {
    val context = LocalContext.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val engine = remember(context) { AdvancedDeviceSecurityEngine(context) }
    var snapshot by remember { mutableStateOf(engine.runAudit()) }
    var statusNotice by remember { mutableStateOf<String?>(null) }

    val badgeText = if (snapshot.overallRiskCount == 0) {
        if (isPl) "8/8 BEZPIECZNE" else "8/8 SECURE"
    } else {
        if (isPl) "${snapshot.overallRiskCount} OSTRZEŻEŃ" else "${snapshot.overallRiskCount} ALERTS"
    }
    val badgeColor = if (snapshot.overallRiskCount == 0) CyberEmerald else CyberAmber

    CyberCollapsibleCard(
        title = if (isPl) "Zaawansowane Tarcze Bezpieczeństwa (8 Modułów)" else "Advanced Device Security Shields (8 Modules)",
        subtitle = if (isPl) {
            "Schowek, USB/ADB, MITM/CA, Czujniki, Dostępność, Sideload, BT/NFC i Szyfrowanie"
        } else {
            "Clipboard, USB/ADB, MITM/CA, Sensors, Accessibility, Sideload, BT/NFC & Encryption"
        },
        icon = Icons.Filled.Security,
        accentColor = CyberCyan,
        badgeText = badgeText,
        badgeColor = badgeColor,
        initiallyExpanded = initiallyExpanded,
        testTag = "advanced_security_shields_card"
    ) {
        // Refresh button row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = statusNotice ?: if (isPl) {
                    "Odczyt na żywo z interfejsów bezpieczeństwa systemu Android."
                } else {
                    "Live hardware & OS audit from Android security interfaces."
                },
                style = MaterialTheme.typography.labelSmall,
                color = CyberTextSecondary,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            OutlinedButton(
                onClick = {
                    snapshot = engine.runAudit()
                    statusNotice = if (isPl) "Odświeżono wszystkie 8 tarcz." else "All 8 device shields refreshed."
                },
                modifier = Modifier
                    .height(48.dp)
                    .testTag("refresh_advanced_shields_btn"),
                border = BorderStroke(1.dp, CyberCyan)
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (isPl) "Skanuj" else "Re-Audit", color = CyberCyan)
            }
        }

        // 1. Clipboard Guard
        val clipSafe = snapshot.clipboardSensitiveType == null
        ShieldAuditRow(
            icon = Icons.Filled.ContentPaste,
            title = if (isPl) "1. Ochrona Schowka (Clipboard Guard)" else "1. Clipboard Guard (Anti-Hijack)",
            status = when {
                snapshot.clipboardSensitiveType != null -> if (isPl) "WYKRYTO: ${snapshot.clipboardSensitiveType}" else "ALERT: ${snapshot.clipboardSensitiveType}"
                snapshot.clipboardHasContent -> if (isPl) "${snapshot.clipboardCharCount} znaków" else "${snapshot.clipboardCharCount} chars"
                else -> if (isPl) "PUSTY / CZYSTY" else "EMPTY / CLEAN"
            },
            statusColor = if (clipSafe) CyberEmerald else CyberCrimson,
            detail = if (isPl) {
                if (clipSafe) "Brak wrażliwych danych (kart, IBAN, kluczy API, haseł) w schowku."
                else "Wykryto potencjalnie poufne dane w schowku! Wyczyść schowek, aby zablokować kradzież."
            } else {
                if (clipSafe) "No payment cards, IBANs, crypto keys, or tokens detected in clipboard."
                else "Sensitive data detected in clipboard! Wipe now to prevent background clipboard sniffing."
            },
            actionLabel = if (snapshot.clipboardHasContent) {
                if (isPl) "Wyczyść schowek" else "Wipe Clipboard"
            } else null,
            actionIcon = Icons.Filled.CleaningServices,
            actionColor = if (clipSafe) CyberCyan else CyberCrimson,
            onAction = {
                engine.wipeClipboardNow()
                snapshot = engine.runAudit()
                statusNotice = if (isPl) "Schowek wyczyszczony bezpiecznie." else "Clipboard securely wiped."
            }
        )

        // 2. USB / ADB Intrusion Shield
        val usbSafe = !snapshot.adbEnabled
        ShieldAuditRow(
            icon = Icons.Filled.Usb,
            title = if (isPl) "2. Tarcza USB / ADB (Juice-Jacking)" else "2. USB / ADB Intrusion Shield",
            status = when {
                snapshot.adbEnabled -> if (isPl) "ADB AKTYWNE" else "ADB ACTIVE"
                snapshot.usbConnected -> if (isPl) "USB PODŁĄCZONE" else "USB PLUGGED"
                else -> if (isPl) "CHRONIONE" else "HARDENED"
            },
            statusColor = if (usbSafe) CyberEmerald else CyberCrimson,
            detail = if (isPl) {
                "Debugowanie USB (ADB): ${if (snapshot.adbEnabled) "WŁĄCZONE (ryzyko)" else "Wyłączone"} • Opcje programisty: ${if (snapshot.developerOptionsEnabled) "Wł." else "Wył."}"
            } else {
                "USB Debugging (ADB): ${if (snapshot.adbEnabled) "ENABLED (Risk)" else "Disabled"} • Developer Options: ${if (snapshot.developerOptionsEnabled) "On" else "Off"}"
            },
            actionLabel = if (snapshot.adbEnabled || snapshot.developerOptionsEnabled) {
                if (isPl) "Ustawienia ADB" else "ADB Settings"
            } else null,
            actionIcon = Icons.Filled.Settings,
            actionColor = CyberAmber,
            onAction = { engine.openDeveloperSettings() }
        )

        // 3. Network Private DNS, Proxy & Rogue User-CA MITM Audit
        val mitmSafe = snapshot.httpProxyHost == null && snapshot.userInstalledCaCount == 0
        ShieldAuditRow(
            icon = Icons.Filled.Dns,
            title = if (isPl) "3. Audyt MITM, Private DNS i Certyfikatów CA" else "3. MITM, Private DNS & User-CA Audit",
            status = if (mitmSafe) {
                if (snapshot.privateDnsActive) "DoT / PRIVATE DNS" else if (isPl) "BRAK MITM" else "NO MITM"
            } else {
                if (isPl) "RYZYKO MITM" else "MITM RISK"
            },
            statusColor = if (mitmSafe) CyberEmerald else CyberCrimson,
            detail = if (isPl) {
                "Private DNS: ${if (snapshot.privateDnsActive) snapshot.privateDnsServer.ifBlank { "Aktywny" } else "Auto"} • Proxy HTTP: ${snapshot.httpProxyHost ?: "Brak"} • Certyfikaty CA użytkownika: ${snapshot.userInstalledCaCount}"
            } else {
                "Private DNS: ${if (snapshot.privateDnsActive) snapshot.privateDnsServer.ifBlank { "Active" } else "Auto"} • HTTP Proxy: ${snapshot.httpProxyHost ?: "None"} • User CA Certs: ${snapshot.userInstalledCaCount}"
            },
            actionLabel = if (isPl) "Ustawienia sieci" else "Network Settings",
            actionIcon = Icons.Filled.Settings,
            actionColor = CyberCyan,
            onAction = { engine.openNetworkPrivacySettings() }
        )

        // 4. Camera & Microphone Sensor Permission Monitor
        ShieldAuditRow(
            icon = Icons.Filled.Sensors,
            title = if (isPl) "4. Monitor Kamery i Mikrofonu" else "4. Camera & Microphone Sensor Monitor",
            status = if (isPl) {
                "Kam: ${snapshot.cameraGrantedUserApps} • Mik: ${snapshot.micGrantedUserApps}"
            } else {
                "Cam: ${snapshot.cameraGrantedUserApps} • Mic: ${snapshot.micGrantedUserApps}"
            },
            statusColor = if (snapshot.cameraGrantedUserApps + snapshot.micGrantedUserApps <= 6) CyberEmerald else CyberAmber,
            detail = if (isPl) {
                val sample = if (snapshot.sensorRiskAppNames.isNotEmpty()) " (${snapshot.sensorRiskAppNames.joinToString(", ")})" else ""
                "Aplikacje użytkownika z dostępem do czujników$sample."
            } else {
                val sample = if (snapshot.sensorRiskAppNames.isNotEmpty()) " (${snapshot.sensorRiskAppNames.joinToString(", ")})" else ""
                "User apps granted live camera or microphone access$sample."
            },
            actionLabel = if (isPl) "Prywatność czujników" else "Sensor Privacy",
            actionIcon = Icons.Filled.Settings,
            actionColor = CyberViolet,
            onAction = { engine.openSystemPrivacySettings() }
        )

        // 5. Screen Overlay / Tapjacking & Accessibility Spyware Auditor
        val accSafe = snapshot.activeAccessibilityCount == 0
        ShieldAuditRow(
            icon = Icons.Filled.AccessibilityNew,
            title = if (isPl) "5. Audyt Nakładek (Tapjacking) i Usług Dostępności" else "5. Overlay (Tapjacking) & Accessibility Auditor",
            status = if (accSafe) {
                if (isPl) "0 USŁUG" else "0 SERVICES"
            } else {
                if (isPl) "${snapshot.activeAccessibilityCount} AKTYWNE" else "${snapshot.activeAccessibilityCount} ACTIVE"
            },
            statusColor = if (accSafe) CyberEmerald else CyberAmber,
            detail = if (isPl) {
                val names = if (snapshot.activeAccessibilityNames.isNotEmpty()) " (${snapshot.activeAccessibilityNames.take(3).joinToString(", ")})" else ""
                "Usługi ułatwień dostępu: ${snapshot.activeAccessibilityCount}$names • Aplikacje z uprawnieniem nakładki: ${snapshot.overlayCapableUserApps}"
            } else {
                val names = if (snapshot.activeAccessibilityNames.isNotEmpty()) " (${snapshot.activeAccessibilityNames.take(3).joinToString(", ")})" else ""
                "Active Accessibility services: ${snapshot.activeAccessibilityCount}$names • Overlay-capable user apps: ${snapshot.overlayCapableUserApps}"
            },
            actionLabel = if (isPl) "Sprawdź dostępność" else "Review Access",
            actionIcon = Icons.Filled.Settings,
            actionColor = CyberCyan,
            onAction = { engine.openAccessibilitySettings() }
        )

        // 6. Sideloaded / Unknown-Source App Integrity Audit
        val sideloadSafe = snapshot.sideloadedUserAppsCount == 0
        ShieldAuditRow(
            icon = Icons.Filled.InstallMobile,
            title = if (isPl) "6. Audyt Aplikacji z Nieznanych Źródeł (Sideload)" else "6. Sideloaded App Integrity Audit",
            status = if (sideloadSafe) {
                if (isPl) "0 SPOZA SKLEPU" else "0 SIDELOADED"
            } else {
                if (isPl) "${snapshot.sideloadedUserAppsCount} WYKRYTE" else "${snapshot.sideloadedUserAppsCount} FOUND"
            },
            statusColor = if (sideloadSafe) CyberEmerald else CyberAmber,
            detail = if (isPl) {
                val sample = if (snapshot.sideloadedAppNames.isNotEmpty()) " (${snapshot.sideloadedAppNames.joinToString(", ")})" else ""
                if (sideloadSafe) "Wszystkie aplikacje użytkownika pochodzą ze zweryfikowanych sklepów."
                else "Wykryto ${snapshot.sideloadedUserAppsCount} aplikacje zainstalowane spoza zaufanych źródeł$sample."
            } else {
                val sample = if (snapshot.sideloadedAppNames.isNotEmpty()) " (${snapshot.sideloadedAppNames.joinToString(", ")})" else ""
                if (sideloadSafe) "All user apps verified from official app stores."
                else "${snapshot.sideloadedUserAppsCount} user apps installed outside trusted stores$sample."
            },
            actionLabel = if (isPl) "Zarządzaj źródłami" else "Install Sources",
            actionIcon = Icons.Filled.Settings,
            actionColor = CyberAmber,
            onAction = { engine.openUnknownSourcesSettings() }
        )

        // 7. Bluetooth & NFC Wireless Radio Exposure Audit
        val radioStatusText = when {
            snapshot.wirelessCheckRestricted -> if (isPl) "OGRANICZONE" else "RESTRICTED"
            snapshot.bluetoothEnabled && snapshot.nfcEnabled -> "BT + NFC ON"
            snapshot.bluetoothEnabled -> "BT ON"
            snapshot.nfcEnabled -> "NFC ON"
            else -> if (isPl) "MINIMALNE" else "HARDENED"
        }
        val radioColor = if (!snapshot.bluetoothEnabled && !snapshot.nfcEnabled) CyberEmerald else CyberCyan
        ShieldAuditRow(
            icon = Icons.Filled.Bluetooth,
            title = if (isPl) "7. Ekspozycja Radiowa Bluetooth & NFC" else "7. Bluetooth & NFC Radio Exposure",
            status = radioStatusText,
            statusColor = radioColor,
            detail = if (isPl) {
                "Bluetooth: ${if (snapshot.wirelessCheckRestricted) "brak odczytu" else if (snapshot.bluetoothEnabled) "WŁĄCZONY" else "Wyłączony"} • NFC: ${if (snapshot.nfcEnabled) "WŁĄCZONE" else "Wyłączone"}."
            } else {
                "Bluetooth: ${if (snapshot.wirelessCheckRestricted) "Restricted" else if (snapshot.bluetoothEnabled) "ON" else "Off"} • NFC: ${if (snapshot.nfcEnabled) "ON" else "Off"}."
            },
            actionLabel = if (isPl) "Ustawienia BT/NFC" else "Wireless Settings",
            actionIcon = Icons.Filled.Settings,
            actionColor = CyberCyan,
            onAction = { engine.openBluetoothSettings() }
        )

        // 8. Device Encryption, Lock-Screen & Verified Boot Integrity
        val integritySafe = snapshot.deviceLockSecure && snapshot.releaseKeysSigned
        ShieldAuditRow(
            icon = Icons.Filled.EnhancedEncryption,
            title = if (isPl) "8. Szyfrowanie Dysku, Blokada i Verified Boot" else "8. Encryption, Lock-Screen & Boot Integrity",
            status = if (integritySafe) {
                if (isPl) "ZWERYFIKOWANE" else "VERIFIED"
            } else {
                if (isPl) "WYMAGA UWAGI" else "CHECK LOCK"
            },
            statusColor = if (integritySafe) CyberEmerald else CyberCrimson,
            detail = if (isPl) {
                "Blokada ekranu: ${if (snapshot.deviceLockSecure) "Chroniona" else "Brak PIN/Biometrii"} • Szyfrowanie: ${if (snapshot.storageEncrypted) "Aktywne" else "Sprawdź system"} • Build: ${if (snapshot.releaseKeysSigned) "release-keys" else "test/nieoficjalny"}."
            } else {
                "Screen Lock: ${if (snapshot.deviceLockSecure) "Secured" else "Missing PIN/Bio"} • Encryption: ${if (snapshot.storageEncrypted) "Active" else "Check OS"} • Build: ${if (snapshot.releaseKeysSigned) "release-keys" else "unofficial"}."
            },
            actionLabel = if (isPl) "Ustawienia blokady" else "Security Settings",
            actionIcon = Icons.Filled.Settings,
            actionColor = if (integritySafe) CyberEmerald else CyberCrimson,
            onAction = { engine.openSecuritySettings() }
        )
    }
}

@Composable
private fun ShieldAuditRow(
    icon: ImageVector,
    title: String,
    status: String,
    statusColor: Color,
    detail: String,
    actionLabel: String?,
    actionIcon: ImageVector,
    actionColor: Color,
    onAction: () -> Unit
) {
    Surface(
        color = CyberObsidian,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CyberBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(icon, contentDescription = null, tint = statusColor, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = CyberTextPrimary
                    )
                }
                Spacer(Modifier.width(6.dp))
                StatusPill(text = status, color = statusColor)
            }
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = CyberTextSecondary
            )
            if (actionLabel != null) {
                Button(
                    onClick = onAction,
                    modifier = Modifier.height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = actionColor.copy(alpha = 0.18f),
                        contentColor = actionColor
                    ),
                    border = BorderStroke(1.dp, actionColor.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(actionIcon, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(actionLabel, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
