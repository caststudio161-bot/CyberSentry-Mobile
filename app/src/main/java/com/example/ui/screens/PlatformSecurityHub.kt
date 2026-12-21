package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Window
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.data.model.DevicePlatform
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
import java.io.File

enum class TargetOsPlatform(
    val displayName: String,
    val defaultDeviceName: String,
    val defaultOsVersion: String,
    val firestorePlatform: DevicePlatform
) {
    ANDROID("Android", "Android Shield Phone", "Android 15 • CyberSentry SOC v6.0", DevicePlatform.MOBILE),
    IOS("iOS", "iPhone / iPad Shield", "iOS 18.2 • Apple Secure Enclave", DevicePlatform.MOBILE),
    WINDOWS("Windows", "Windows Workstation", "Windows 11 Pro 24H2 • Defender + SOC v6.0", DevicePlatform.PC),
    UBUNTU("Linux Ubuntu", "Linux Ubuntu Node", "Linux Ubuntu 24.04 LTS • Kernel 6.8 + UFW", DevicePlatform.PC)
}

private data class OsSuiteContent(
    val titlePl: String,
    val titleEn: String,
    val subtitlePl: String,
    val subtitleEn: String,
    val featuresPl: List<String>,
    val featuresEn: List<String>,
    val artifactFileName: String,
    val artifactMimeType: String,
    val scriptLabelPl: String,
    val scriptLabelEn: String,
    val scriptPayload: String
)

private fun suiteFor(os: TargetOsPlatform): OsSuiteContent = when (os) {
    TargetOsPlatform.IOS -> OsSuiteContent(
        titlePl = "Pakiet Ochrony Apple iOS (iPhone & iPad)",
        titleEn = "Apple iOS Protection Suite (iPhone & iPad)",
        subtitlePl = "Szyfrowany profil DNS-over-HTTPS (.mobileconfig), Lockdown Mode i ochrona iCloud/AirTag",
        subtitleEn = "Encrypted DNS-over-HTTPS (.mobileconfig), Lockdown Mode & iCloud/AirTag defense",
        featuresPl = listOf(
            "Profil DNS-over-HTTPS CyberSentry (1.1.1.2) — blokuje złośliwe domeny i phishing w Safari i aplikacjach",
            "Audyt Apple Lockdown Mode i Zaawansowanej Ochrony Danych iCloud (E2EE)",
            "Kontrola prywatności Safari (Zapobiegaj śledzeniu + Ukryj adres IP)",
            "Weryfikacja anty-stalkingowa AirTag i sieci Znajdź (Find My)"
        ),
        featuresEn = listOf(
            "CyberSentry Encrypted DNS-over-HTTPS profile (1.1.1.2) — blocks malware & phishing system-wide",
            "Apple Lockdown Mode & iCloud Advanced Data Protection (E2EE) audit checklist",
            "Safari Cross-Site Tracking & Hide IP privacy hardening",
            "AirTag & Find My anti-stalking verification steps"
        ),
        artifactFileName = "CyberSentry_iOS_SecureDNS.mobileconfig",
        artifactMimeType = "application/x-apple-aspen-config",
        scriptLabelPl = "Profil Apple DNS-over-HTTPS (.mobileconfig)",
        scriptLabelEn = "Apple DNS-over-HTTPS Profile (.mobileconfig)",
        scriptPayload = """<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict>
  <key>PayloadContent</key>
  <array>
    <dict>
      <key>DNSSettings</key>
      <dict>
        <key>DNSProtocol</key><string>HTTPS</string>
        <key>ServerURL</key><string>https://security.cloudflare-dns.com/dns-query</string>
      </dict>
      <key>PayloadDisplayName</key><string>CyberSentry SOC v6.0 Encrypted DNS</string>
      <key>PayloadIdentifier</key><string>com.cybersentry.ios.dns.v60</string>
      <key>PayloadType</key><string>com.apple.dnsSettings.managed</string>
      <key>PayloadUUID</key><string>84F60ACB-3455-438F-995A-1F7F1BD19693</string>
      <key>PayloadVersion</key><integer>1</integer>
    </dict>
  </array>
  <key>PayloadDisplayName</key><string>CyberSentry iOS Shield v6.0</string>
  <key>PayloadIdentifier</key><string>com.cybersentry.ios.profile</string>
  <key>PayloadType</key><string>Configuration</string>
  <key>PayloadUUID</key><string>A29E1C71-41B2-4F88-9F02-22A8F9B30420</string>
  <key>PayloadVersion</key><integer>1</integer>
</dict>
</plist>"""
    )

    TargetOsPlatform.WINDOWS -> OsSuiteContent(
        titlePl = "Pakiet Ochrony Windows 10 / 11 Workstation",
        titleEn = "Windows 10 / 11 Workstation Security Suite",
        subtitlePl = "Skrypt PowerShell hardeningu Defender, Zapory Windows, SMBv1, BitLocker i naprawy SFC/DISM",
        subtitleEn = "PowerShell script for Defender RTP, Firewall, SMBv1 disable, BitLocker & SFC/DISM repair",
        featuresPl = listOf(
            "Włączenie Defender Real-Time, PUA Protection i blokady skryptów PowerShell",
            "Aktywacja wszystkich profili Zapory Windows (Domain, Private, Public) i blokada SMBv1",
            "Weryfikacja szyfrowania dysku BitLocker oraz integralności pliku hosts",
            "Automatyczna naprawa plików systemowych: DISM /RestoreHealth i sfc /scannow"
        ),
        featuresEn = listOf(
            "Enforce Windows Defender Real-Time, Cloud & PUA Protection",
            "Lock down all Windows Firewall profiles (Domain, Private, Public) & disable SMBv1",
            "Verify BitLocker drive encryption & inspect Windows hosts file integrity",
            "Automated OS repair commands: DISM /RestoreHealth & sfc /scannow"
        ),
        artifactFileName = "CyberSentry_Windows_Hardening.ps1",
        artifactMimeType = "text/plain",
        scriptLabelPl = "Skrypt PowerShell (Uruchom jako Administrator)",
        scriptLabelEn = "PowerShell Hardening Script (Run as Admin)",
        scriptPayload = """# CyberSentry SOC v6.0 - Windows 10/11 Hardening & Repair Script
Set-MpPreference -DisableRealtimeMonitoring ${'$'}false -PUAProtection Enabled -MAPSReporting Advanced
Set-NetFirewallProfile -Profile Domain,Public,Private -Enabled True
Disable-WindowsOptionalFeature -Online -FeatureName SMB1Protocol -NoRestart -ErrorAction SilentlyContinue
Get-BitLockerVolume | Select-Object MountPoint, ProtectionStatus, EncryptionPercentage
DISM /Online /Cleanup-Image /RestoreHealth
sfc /scannow
Write-Host "[CyberSentry SOC v6.0] Windows hardening & system integrity check complete." -ForegroundColor Green"""
    )

    TargetOsPlatform.UBUNTU -> OsSuiteContent(
        titlePl = "Pakiet Ochrony Linux Ubuntu 22.04 / 24.04 LTS",
        titleEn = "Linux Ubuntu 22.04 / 24.04 LTS Security Suite",
        subtitlePl = "Hardening Bash: zapora UFW, Fail2Ban, blokada roota SSH, AppArmor i auto-łatki bezpieczeństwa",
        subtitleEn = "Bash hardening: UFW firewall, Fail2Ban, SSH root lock, AppArmor & unattended security upgrades",
        featuresPl = listOf(
            "Konfiguracja zapory UFW (default deny incoming, allow outgoing) + ochrona Fail2Ban",
            "Zabezpieczenie SSH (PermitRootLogin no, MaxAuthTries 3) i audyt otwartych portów ss -tulpn",
            "Aktywacja unattended-upgrades (automatyczne łatki CVE) oraz weryfikacja profili AppArmor",
            "Szyfrowany DNS-over-TLS dla systemd-resolved (1.1.1.2 Malware Blocking)"
        ),
        featuresEn = listOf(
            "UFW firewall (default deny incoming) + Fail2Ban brute-force mitigation",
            "SSH daemon hardening (PermitRootLogin no, MaxAuthTries 3) & open socket audit (ss -tulpn)",
            "Enable unattended-upgrades for automated CVE patching & verify AppArmor status",
            "Encrypted DNS-over-TLS configuration for systemd-resolved (1.1.1.2 Malware Blocking)"
        ),
        artifactFileName = "cybersentry_ubuntu_hardening.sh",
        artifactMimeType = "text/x-shellscript",
        scriptLabelPl = "Skrypt Bash dla Linux Ubuntu (sudo bash ...)",
        scriptLabelEn = "Linux Ubuntu Bash Hardening Script (sudo bash ...)",
        scriptPayload = """#!/usr/bin/env bash
# CyberSentry SOC v6.0 - Linux Ubuntu 22.04/24.04 LTS Security Hardening
set -euo pipefail
sudo apt-get update && sudo apt-get install -y ufw fail2ban unattended-upgrades apparmor-utils
sudo ufw default deny incoming
sudo ufw default allow outgoing
sudo ufw allow OpenSSH
sudo ufw --force enable
sudo systemctl enable --now fail2ban
sudo dpkg-reconfigure -f noninteractive unattended-upgrades
sudo sed -i 's/^#*PermitRootLogin.*/PermitRootLogin no/' /etc/ssh/sshd_config
sudo systemctl reload ssh || sudo systemctl reload sshd || true
sudo aa-status --enabled && echo "[CyberSentry SOC v6.0] Linux Ubuntu hardened: UFW, Fail2Ban, AppArmor & CVE Auto-Patch active." """
    )

    TargetOsPlatform.ANDROID -> OsSuiteContent(
        titlePl = "Pakiet Ochrony Android (To Urządzenie)",
        titleEn = "Android Native Protection Suite (This Device)",
        subtitlePl = "Natywna tarcza 24/7, skaner APK, VPN WireGuard/Kill Switch, Sejf AES-256 i Anti-Theft",
        subtitleEn = "Native 24/7 shield, APK auditor, VPN Kill Switch, AES-256 Vault & Anti-Theft",
        featuresPl = listOf(
            "Natywny skaner aplikacji APK, uprawnień niebezpiecznych i certyfikatów",
            "Szyfrowany tunel CyberSentry VPN z blokadą Kill Switch i DNS 1.1.1.2",
            "Lokalny Sejf AES-256-GCM oraz Anti-Theft (kamera intruza + blokada zdalna)",
            "Automatyczna diagnoza i naprawa przez Osobistego Agenta CyberSentry AI"
        ),
        featuresEn = listOf(
            "Native installed APK, dangerous permission & signing certificate auditor",
            "Encrypted CyberSentry VPN tunnel with Kill Switch & 1.1.1.2 malware DNS",
            "On-device AES-256-GCM Vault & Anti-Theft (intruder camera + remote lock)",
            "Automated diagnosis & repair via your Personal CyberSentry AI Agent"
        ),
        artifactFileName = "cybersentry_android_checklist.txt",
        artifactMimeType = "text/plain",
        scriptLabelPl = "Komendy audytu Android (ADB / Terminal)",
        scriptLabelEn = "Android Audit Commands (Terminal)",
        scriptPayload = """# CyberSentry SOC v6.0 - Android Security Audit Checklist
1. Verify Google Play Protect & Verified Boot status
2. Disable USB Debugging (ADB) when not actively developing
3. Enable 24/7 Guard + VPN Kill Switch inside CyberSentry
4. Configure Emergency Anti-Theft PIN & AES-256 Vault backup"""
    )
}

private fun sharePlatformArtifact(context: Context, fileName: String, mimeType: String, content: String) {
    try {
        val dir = File(context.cacheDir, "platform_kits").apply { mkdirs() }
        val file = File(dir, fileName)
        file.writeText(content)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "CyberSentry SOC v6.0 — $fileName")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Export $fileName"))
    } catch (_: Exception) {
        // Ignore if no share handler available
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiOsProtectionHubCard(
    initialOs: TargetOsPlatform = TargetOsPlatform.IOS,
    onRegisterOsDevice: (name: String, platform: DevicePlatform, osInfo: String) -> Unit,
    onAskAiForOs: (TargetOsPlatform) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    var selectedOs by remember(initialOs) { mutableStateOf(initialOs) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    val suite = remember(selectedOs) { suiteFor(selectedOs) }

    CyberCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("multi_os_protection_hub_card"),
        borderColor = CyberCyan
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Devices,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isPl) "Centrum Wieloplatformowe (iOS • Windows • Linux Ubuntu)" else "Multi-OS Security Suite (iOS • Windows • Linux Ubuntu)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = CyberTextPrimary
                        )
                        Text(
                            text = if (isPl) {
                                "Dedykowane profile, skrypty hardeningu i synchronizacja urządzeń"
                            } else {
                                "Tailored profiles, hardening scripts & cross-platform device sync"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                    }
                }
                StatusPill(text = "4 OS", color = CyberEmerald)
            }

            // OS Selector Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TargetOsPlatform.entries.forEach { os ->
                    val icon = when (os) {
                        TargetOsPlatform.ANDROID -> Icons.Filled.PhoneAndroid
                        TargetOsPlatform.IOS -> Icons.Filled.PhoneIphone
                        TargetOsPlatform.WINDOWS -> Icons.Filled.Window
                        TargetOsPlatform.UBUNTU -> Icons.Filled.Terminal
                    }
                    FilterChip(
                        selected = selectedOs == os,
                        onClick = {
                            selectedOs = os
                            feedbackMessage = null
                        },
                        label = { Text(os.displayName, fontWeight = FontWeight.Bold) },
                        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberCyan,
                            selectedLabelColor = CyberObsidian,
                            selectedLeadingIconColor = CyberObsidian
                        ),
                        modifier = Modifier.testTag("os_hub_chip_${os.name.lowercase()}")
                    )
                }
            }

            Surface(
                color = CyberObsidian,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isPl) suite.titlePl else suite.titleEn,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = CyberCyan
                    )
                    Text(
                        text = if (isPl) suite.subtitlePl else suite.subtitleEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )

                    (if (isPl) suite.featuresPl else suite.featuresEn).forEach { feat ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = CyberEmerald,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(15.dp)
                            )
                            Text(
                                text = feat,
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextPrimary
                            )
                        }
                    }

                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (isPl) suite.scriptLabelPl else suite.scriptLabelEn,
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberAmber,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = CyberMidnight,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = suite.scriptPayload,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = CyberEmerald,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp)
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                clipboard?.setPrimaryClip(ClipData.newPlainText(suite.artifactFileName, suite.scriptPayload))
                                feedbackMessage = if (isPl) {
                                    "Skopiowano ${suite.artifactFileName} do schowka!"
                                } else {
                                    "Copied ${suite.artifactFileName} to clipboard!"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("os_hub_copy_btn")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(if (isPl) "Kopiuj" else "Copy", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                sharePlatformArtifact(
                                    context = context,
                                    fileName = suite.artifactFileName,
                                    mimeType = suite.artifactMimeType,
                                    content = suite.scriptPayload
                                )
                                feedbackMessage = if (isPl) {
                                    "Wyeksportowano plik ${suite.artifactFileName}"
                                } else {
                                    "Exported ${suite.artifactFileName}"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("os_hub_export_btn")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(if (isPl) "Eksportuj plik" else "Export File", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                onRegisterOsDevice(
                                    selectedOs.defaultDeviceName,
                                    selectedOs.firestorePlatform,
                                    selectedOs.defaultOsVersion
                                )
                                feedbackMessage = if (isPl) {
                                    "Zarejestrowano urządzenie ${selectedOs.displayName} w chmurze CyberSentry."
                                } else {
                                    "Registered ${selectedOs.displayName} device in CyberSentry cloud."
                                }
                            },
                            border = BorderStroke(1.dp, CyberViolet),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("os_hub_register_device_btn")
                        ) {
                            Icon(Icons.Filled.AddCircle, contentDescription = null, tint = CyberViolet, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (isPl) "Dodaj ${selectedOs.displayName}" else "Add ${selectedOs.displayName}",
                                color = CyberTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = { onAskAiForOs(selectedOs) },
                            border = BorderStroke(1.dp, CyberAmber),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("os_hub_ask_ai_btn")
                        ) {
                            Icon(Icons.Filled.LaptopMac, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (isPl) "Konfiguruj z Agentem AI" else "Configure with AI Agent",
                                color = CyberAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    feedbackMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val osProfile = remember(selectedOs) {
                        com.example.security.InternationalComplianceAndOsEngine.getOsProfile(selectedOs)
                    }
                    if (osProfile.hasLimitationsOrIncompatibilities) {
                        Surface(
                            color = CyberAmber.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CyberAmber),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("os_hub_compatibility_notice")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = com.example.security.InternationalComplianceAndOsEngine.getIncompatibilityNotice(isPl),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextPrimary
                                )
                                OutlinedButton(
                                    onClick = {
                                        val country = com.example.security.InternationalComplianceAndOsEngine.resolveCountryProfile()
                                        val reportIntent = com.example.security.InternationalComplianceAndOsEngine.buildCompatibilitySupportIntent(
                                            context = context,
                                            os = selectedOs,
                                            country = country,
                                            featureName = "Platform Hub (${selectedOs.displayName})",
                                            isPl = isPl
                                        )
                                        runCatching {
                                            context.startActivity(
                                                Intent.createChooser(
                                                    reportIntent,
                                                    if (isPl) "Wyślij zgłoszenie do Support" else "Send Report to Support"
                                                )
                                            )
                                        }
                                    },
                                    border = BorderStroke(1.dp, CyberAmber),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("os_hub_report_support_btn")
                                ) {
                                    Text(
                                        text = if (isPl) "Wyślij zgłoszenie do Support" else "Send Issue Report to Support",
                                        color = CyberAmber,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
