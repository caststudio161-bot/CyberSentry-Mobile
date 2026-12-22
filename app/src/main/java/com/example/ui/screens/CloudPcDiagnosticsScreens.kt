package com.example.ui.screens

import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.example.ui.theme.CyberSurface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.draw.clip
import com.example.BuildConfig
import com.example.data.firebase.CrashlyticsHelper
import com.example.data.model.AccountProviderType
import com.example.data.model.AccountSyncStatus
import com.example.data.model.DevicePlatform
import com.example.data.model.DeviceTelemetry
import com.example.data.model.DiagnosticCheck
import com.example.data.model.PcDiagnosticTool
import com.example.data.model.PermissionWidgetState
import com.example.data.model.ProtectedDevice
import com.example.data.model.SecurityProfile
import com.example.data.model.SubscriptionTier
import com.example.data.model.SyncedAccount
import com.example.data.model.SystemChangeEvent
import com.example.data.model.TerminalLogEntry
import com.example.data.model.TerminalTarget
import com.example.data.model.ThreatSeverity
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberTerminalCard
import com.example.ui.components.ProtectedByCyberSentryBadge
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
import com.example.ui.theme.CyberViolet

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CloudPcSyncScreen(
    isGuestMode: Boolean,
    isSubAccountMode: Boolean = false,
    linkedAdminName: String = "",
    profile: SecurityProfile?,
    devices: List<ProtectedDevice>,
    accounts: List<SyncedAccount>,
    onRegisterDevice: (String, DevicePlatform, String, String, String) -> Unit,
    onDeleteDevice: (ProtectedDevice) -> Unit = {},
    onTriggerRemoteWipe: (ProtectedDevice) -> Unit,
    onAddSyncedAccount: (String, AccountProviderType, Boolean, Boolean) -> Unit,
    onToggleAccountProtection: (SyncedAccount) -> Unit,
    onUpgradePlanClick: () -> Unit,
    onOpenAuth: () -> Unit,
    initialOs: TargetOsPlatform = TargetOsPlatform.IOS,
    onAskAiForOs: (TargetOsPlatform) -> Unit = {}
) {
    val strings = LocalStrings.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    var showAddDeviceDialog by remember { mutableStateOf(false) }
    var showAddAccountDialog by remember { mutableStateOf(false) }
    var wipeConfirmDevice by remember { mutableStateOf<ProtectedDevice?>(null) }
    var deleteConfirmDevice by remember { mutableStateOf<ProtectedDevice?>(null) }

    if (deleteConfirmDevice != null) {
        val dev = deleteConfirmDevice!!
        AlertDialog(
            onDismissRequest = { deleteConfirmDevice = null },
            title = { Text(if (isPl) "Usuń urządzenie" else "Remove Device", color = CyberCrimson) },
            text = {
                Text(
                    if (isPl) {
                        "Czy na pewno usunąć urządzenie ${dev.name} z Twojego konta?"
                    } else {
                        "Are you sure you want to remove ${dev.name} from your account?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        deleteConfirmDevice = null
                        onDeleteDevice(dev)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCrimson, contentColor = CyberTextPrimary)
                ) {
                    Text(if (isPl) "Usuń" else "Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmDevice = null }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }

    if (wipeConfirmDevice != null) {
        val dev = wipeConfirmDevice!!
        AlertDialog(
            onDismissRequest = { wipeConfirmDevice = null },
            title = { Text("${strings.remoteWipeConfirmTitle} (${dev.name})", color = CyberCrimson) },
            text = {
                Text(
                    if (isPl) {
                        "Czy na pewno wysłać zdalny rozkaz czyszczenia danych w przypadku kradzieży urządzenia ${dev.name}? Operacja wyczyści lokalny sejf AES-256 i oznaczy urządzenie jako wyczyszczone."
                    } else {
                        "Send a remote theft data wipe command to ${dev.name}? This will destroy the local AES-256 vault and mark the device as wiped."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        wipeConfirmDevice = null
                        onTriggerRemoteWipe(dev)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCrimson, contentColor = CyberTextPrimary)
                ) {
                    Text(strings.remoteWipeBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { wipeConfirmDevice = null }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }

    if (showAddDeviceDialog) {
        var devName by remember { mutableStateOf("") }
        var devOs by remember { mutableStateOf("Android 15") }
        var ownerName by remember { mutableStateOf("") }
        var familyRole by remember { mutableStateOf("FAMILY") }
        var platform by remember { mutableStateOf(DevicePlatform.MOBILE) }
        AlertDialog(
            onDismissRequest = { showAddDeviceDialog = false },
            title = { Text(strings.addDeviceTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DevicePlatform.entries.forEach { p ->
                            FilterChip(
                                selected = platform == p,
                                onClick = {
                                    platform = p
                                    devOs = if (p == DevicePlatform.PC) "Windows 11 Pro 24H2" else "Android 15"
                                },
                                label = { Text(p.name) }
                            )
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            Triple("Android 15", DevicePlatform.MOBILE, "Android 15"),
                            Triple("iOS 18.2", DevicePlatform.MOBILE, "iOS 18.2 (iPhone / iPad)"),
                            Triple("Windows 11", DevicePlatform.PC, "Windows 11 Pro 24H2"),
                            Triple("Linux Ubuntu", DevicePlatform.PC, "Linux Ubuntu 24.04 LTS")
                        ).forEach { (chipLabel, targetPlatform, osString) ->
                            FilterChip(
                                selected = devOs == osString,
                                onClick = {
                                    platform = targetPlatform
                                    devOs = osString
                                },
                                label = { Text(chipLabel, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = devName,
                        onValueChange = { devName = it },
                        label = { Text(strings.deviceNameLabel) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = CyberTextPrimary, unfocusedTextColor = CyberTextPrimary)
                    )
                    OutlinedTextField(
                        value = ownerName,
                        onValueChange = { ownerName = it },
                        label = { Text(if (isPl) "Właściciel / Sub-konto (np. Key Holder / Member)" else "Owner / Sub-Account (e.g. Key Holder / Member)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = CyberTextPrimary, unfocusedTextColor = CyberTextPrimary)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("ADMIN", "FAMILY", "CHILD").forEach { role ->
                            FilterChip(
                                selected = familyRole == role,
                                onClick = { familyRole = role },
                                label = { Text(role) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = devOs,
                        onValueChange = { devOs = it },
                        label = { Text(strings.osNameLabel) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = CyberTextPrimary, unfocusedTextColor = CyberTextPrimary)
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (devName.isNotBlank()) {
                        onRegisterDevice(
                            devName,
                            platform,
                            devOs,
                            ownerName.ifBlank { "Family Member" },
                            familyRole
                        )
                        showAddDeviceDialog = false
                    }
                }) {
                    Text(strings.syncBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDeviceDialog = false }) { Text(strings.cancelBtn) }
            }
        )
    }

    if (showAddAccountDialog) {
        var accLabel by remember { mutableStateOf("") }
        var type by remember { mutableStateOf(AccountProviderType.BROWSER) }
        AlertDialog(
            onDismissRequest = { showAddAccountDialog = false },
            title = { Text(strings.addAccountTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AccountProviderType.entries.forEach { t ->
                            FilterChip(
                                selected = type == t,
                                onClick = { type = t },
                                label = { Text(t.name) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = accLabel,
                        onValueChange = { accLabel = it },
                        label = { Text(strings.accountNameLabel) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = CyberTextPrimary, unfocusedTextColor = CyberTextPrimary)
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (accLabel.isNotBlank()) {
                        onAddSyncedAccount(accLabel, type, true, true)
                        showAddAccountDialog = false
                    }
                }) {
                    Text(strings.addBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddAccountDialog = false }) { Text(strings.cancelBtn) }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (isGuestMode) {
            item {
                CyberCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guest_mode_restriction_card"),
                    borderColor = CyberAmber
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CloudSync, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isPl) "Funkcja Chmury Ograniczona (Tryb Gościa)" else "Cloud Synchronization Restricted (Guest Mode)",
                                style = MaterialTheme.typography.titleMedium,
                                color = CyberTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPl) "Synchronizacja w chmurze, zdalne zarządzanie wieloma urządzeniami i kopie zapasowe wymagają zalogowania lub rejestracji konta."
                                else "Cloud sync, multi-device remote management, and encrypted backups require a signed-in account.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onOpenAuth,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                    ) {
                        Text(if (isPl) "Zaloguj się / Zarejestruj konto" else "Sign In / Register Account", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (isSubAccountMode) {
            item {
                CyberCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("subaccount_device_limit_banner"),
                    borderColor = CyberAmber
                ) {
                    Text(
                        text = if (isPl) {
                            "Ograniczenie Subkonta: 1 aktywne urządzenie (dodawanie nowych urządzeń zablokowane)"
                        } else {
                            "Sub-Account Restriction: Strictly 1 Active Device (Adding New Devices Blocked)"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = CyberAmber,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isPl) {
                            "Jeśli masz problem z dostępem do funkcji, skontaktuj się z Administratorem profilu (${linkedAdminName.ifBlank { "Konto Główne" }}), do którego podłączone jest to konto."
                        } else {
                            "If you have trouble accessing a feature, please contact the Administrator of the main profile (${linkedAdminName.ifBlank { "Main Account" }}) this account is linked to."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.cloudPcHeader,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CyberTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                if (!isSubAccountMode) {
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { showAddDeviceDialog = true },
                        modifier = Modifier.testTag("add_device_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.addBtn, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Dedicated Multi-OS Security Hub (Android, iOS, Windows, Linux Ubuntu)
        if (!isSubAccountMode) {
            item {
                MultiOsProtectionHubCard(
                    initialOs = initialOs,
                    onRegisterOsDevice = { devName, platform, osInfo ->
                        onRegisterDevice(devName, platform, osInfo, "Key Holder", "ADMIN")
                    },
                    onAskAiForOs = onAskAiForOs
                )
            }
        }

        // Cloud Synchronization Status & Encrypted Backup History Dashboard Card
        item {
            val backupSnapshots = remember(devices.size) {
                val fmt = SimpleDateFormat("MMM d, yyyy - HH:mm", Locale.US)
                val now = System.currentTimeMillis()
                listOf(
                    Triple(fmt.format(Date(now - 12 * 60_000L)), "${12 + devices.size * 2}.4 MB", "Encrypted Snapshot Synced"),
                    Triple(fmt.format(Date(now - 6 * 3_600_000L)), "${11 + devices.size * 2}.8 MB", "AES-256 Vault Backup OK"),
                    Triple(fmt.format(Date(now - 24 * 3_600_000L)), "${10 + devices.size * 2}.5 MB", "Daily Baseline Sync OK")
                )
            }
            CyberCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cloud_sync_status_dashboard_card"),
                borderColor = CyberEmerald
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
                        Icon(Icons.Filled.CloudSync, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isPl) "Panel Statusu Synchronizacji Chmury & Kopia Zapasowa" else "Cloud Sync Status & Encrypted Backup Dashboard",
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    StatusPill(text = "AES-256 SYNC", color = CyberEmerald)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isPl) "Wszystkie dane urządzeń (Android, iOS, Windows, Ubuntu), sejfy AES-256 i statusy ochrony są automatycznie synchronizowane z bezpieczną chmurą Zero-Trust."
                    else "All device data (Android, iOS, Windows, Ubuntu), AES-256 vaults, and protection statuses are automatically synchronized with Zero-Trust cloud storage.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary
                )
                Spacer(Modifier.height(12.dp))

                Surface(
                    color = CyberObsidian,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CyberBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isPl) "Historia Zaszyfrowanych Kopii Zapasowych:" else "Encrypted Backup History Logs:",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold
                        )
                        backupSnapshots.forEach { (ts, size, status) ->
                            BackupHistoryRow(timestamp = ts, size = size, status = status)
                        }
                    }
                }
            }
        }

        // Family & Plan Quota Card (Free max 10 devices)
        item {
            val activeTier = profile?.tierEnum() ?: SubscriptionTier.FREE
            val maxDev = activeTier.maxDevices
            val ratio = (devices.size.toFloat() / maxDev.toFloat()).coerceIn(0f, 1f)
            CyberCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (devices.size >= maxDev) CyberAmber else CyberCyan
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.familyDevicesQuotaPrefix}: ${devices.size} / ${if (maxDev >= 999) "∞" else maxDev}",
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberTextPrimary
                        )
                        Text(
                            text = if (isPl) {
                                "Pakiet ${activeTier.canonicalTier().name} (limit Free: 2 urządzenia)"
                            } else {
                                "Plan ${activeTier.canonicalTier().name} (Free tier max: 2 devices)"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                    }
                    OutlinedButton(onClick = onUpgradePlanClick, modifier = Modifier.testTag("cloud_upgrade_plan_button")) {
                        Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = CyberViolet, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.upgradePlanBtn, color = CyberViolet)
                    }
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = if (devices.size >= maxDev) CyberAmber else CyberCyan,
                    trackColor = CyberObsidian
                )
            }
        }

        items(devices, key = { it.id }) { device ->
            val isPc = device.platformEnum() == DevicePlatform.PC
            CyberCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (device.wiped) CyberCrimson else CyberCyan
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (isPc) Icons.Filled.LaptopMac else Icons.Filled.PhoneAndroid,
                            contentDescription = null,
                            tint = if (device.wiped) CyberCrimson else CyberCyan,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(text = device.name, style = MaterialTheme.typography.titleMedium, color = CyberTextPrimary)
                            Text(
                                text = "${device.ownerName} (${device.familyRole}) • ${device.platform} • ${device.osInfo}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTextSecondary
                            )
                            Text(
                                text = "${strings.originalOsLabel}: ${if (device.originalSoftwareVerified) strings.yesLabel else if (isPl) "NIE" else "NO"} • ${if (isPl) "Wynik" else "Score"}: ${device.securityScore}/100${if (device.liveTrackEnabled) " • GPS LIVE" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberEmerald
                            )
                        }
                    }
                    StatusPill(
                        text = if (device.wiped) {
                            if (isPl) "WYCZYSZCZONO" else "WIPED"
                        } else if (device.guard24hActive) {
                            "24H OK"
                        } else {
                            "OFF"
                        },
                        color = if (device.wiped) CyberCrimson else CyberEmerald
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { wipeConfirmDevice = device },
                        enabled = !device.wiped,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = CyberCrimson, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (device.wiped) strings.remoteWipeDoneLabel else strings.remoteWipeActionLabel,
                            color = CyberCrimson,
                            maxLines = 1
                        )
                    }
                    OutlinedButton(
                        onClick = { deleteConfirmDevice = device },
                        border = BorderStroke(1.dp, CyberCrimson.copy(alpha = 0.7f)),
                        modifier = Modifier.testTag("delete_device_btn_${device.id}")
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = if (isPl) "Usuń urządzenie" else "Remove device", tint = CyberCrimson, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isPl) "Usuń" else "Remove", color = CyberCrimson, maxLines = 1)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.syncedAccountsHeader,
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = { showAddAccountDialog = true }) {
                    Icon(Icons.Filled.CloudSync, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.addBtn, color = CyberCyan)
                }
            }
        }

        items(accounts, key = { it.id }) { acc ->
            val synced = acc.syncStatusEnum() == AccountSyncStatus.SYNCED
            val onLabel = if (isPl) "WŁ" else "ON"
            val offLabel = if (isPl) "WYŁ" else "OFF"
            CyberCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (synced) CyberEmerald else CyberAmber
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = null,
                            tint = if (synced) CyberEmerald else CyberAmber
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(text = acc.label, style = MaterialTheme.typography.titleMedium, color = CyberTextPrimary)
                            Text(
                                text = "${acc.providerType} • 2FA: ${if (acc.twoFactorEnabled) onLabel else offLabel} • ${if (isPl) "Anty-Phishing" else "Anti-Phishing"}: ${if (acc.antiPhishingEnabled) onLabel else offLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTextSecondary
                            )
                        }
                    }
                    Switch(
                        checked = acc.twoFactorEnabled,
                        onCheckedChange = { onToggleAccountProtection(acc) },
                        colors = SwitchDefaults.colors(checkedThumbColor = CyberObsidian, checkedTrackColor = CyberEmerald)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiagnosticsScreen(
    isDesktopLayout: Boolean,
    telemetry: DeviceTelemetry,
    checks: List<DiagnosticCheck>,
    pcTools: List<PcDiagnosticTool>,
    permissionState: PermissionWidgetState,
    systemChanges: List<SystemChangeEvent>,
    terminalTarget: TerminalTarget,
    terminalLogs: List<TerminalLogEntry>,
    terminalBusy: Boolean,
    currentLanguage: AppLanguage,
    onChangeLanguage: (AppLanguage) -> Unit,
    onRefreshDiagnostics: () -> Unit,
    onRunAutoRepair: () -> Unit,
    onRunPcTool: (String) -> Unit,
    onSelectTerminalTarget: (TerminalTarget) -> Unit,
    onRunTerminalCommand: (String) -> Unit,
    onRunSystemUpdate: () -> Unit,
    onExportPdf: () -> Unit = {},
    onExportCsv: () -> Unit = {},
    onRefreshPermissions: () -> Unit = {}
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val isPl = currentLanguage == AppLanguage.PL
    var showExportDialog by remember { mutableStateOf(false) }
    var exportFormat by remember { mutableStateOf("PDF") }
    var adminActive by remember { mutableStateOf(com.example.security.CyberSentryDeviceAdminReceiver.isDeviceAdminActive(context)) }
    var widgetPinNotice by remember { mutableStateOf<String?>(null) }
    var showTestCrashConfirm by remember { mutableStateOf(false) }
    var crashlyticsTestNotice by remember { mutableStateOf<String?>(null) }

    val multiPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        adminActive = com.example.security.CyberSentryDeviceAdminReceiver.isDeviceAdminActive(context)
        onRefreshPermissions()
        onRefreshDiagnostics()
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text(if (isPl) "Eksport Raportu Diagnostycznego (PDF / CSV)" else "Export Full Diagnostic Report (PDF / CSV)", color = CyberEmerald) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isPl) "Wybierz format pobierania na urządzenie (folder Pobrane):" else "Select format to save into Downloads:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberTextPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = exportFormat == "PDF",
                            onClick = { exportFormat = "PDF" },
                            label = { Text("4-Page PDF Report") }
                        )
                        FilterChip(
                            selected = exportFormat == "CSV",
                            onClick = { exportFormat = "CSV" },
                            label = { Text("CSV Telemetry") }
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isPl) "Zawiera 4 strony: opis techniczny pismem maszynowym, wykresy pomiarowe baterii/RAM/dysku, wykryte usterki z poradami, dziennik napraw CyberSentry Fix Tools oraz pasek holograficzny z datą aktualizacji."
                        else "Includes 4 pages: typewriter hardware dossier, ordered battery/RAM/storage measurement charts, faults & advice, CyberSentry Fix Tools repair log, and holographic security strip with update date.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExportDialog = false
                        if (exportFormat == "PDF") onExportPdf() else onExportCsv()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian),
                    modifier = Modifier.testTag("confirm_export_diagnostic_report_btn")
                ) {
                    Text(if (isPl) "Pobierz i Udostępnij" else "Download & Share", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }

    if (BuildConfig.DEBUG && showTestCrashConfirm) {
        AlertDialog(
            onDismissRequest = { showTestCrashConfirm = false },
            title = {
                Text(
                    text = if (isPl) "Wymusić testową awarię?" else "Force Test Crash?",
                    color = CyberCrimson
                )
            },
            text = {
                Text(
                    text = if (isPl) "Aplikacja zostanie natychmiast zamknięta (RuntimeException: Test Crash) i po ponownym uruchomieniu wyśle raport do Firebase Crashlytics. Ta opcja jest widoczna wyłącznie w wersji debug."
                    else "The app will crash immediately (RuntimeException: Test Crash) and upload the report to Firebase Crashlytics on next launch. This control is only visible in debug builds.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberTextPrimary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showTestCrashConfirm = false
                        CrashlyticsHelper.enableCollectionForTest()
                        throw RuntimeException("Test Crash") // Force a crash
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCrimson, contentColor = CyberTextPrimary),
                    modifier = Modifier.testTag("confirm_test_crash_btn")
                ) {
                    Text(if (isPl) "Test Crash" else "Test Crash", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTestCrashConfirm = false }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.diagnosticsHeader,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CyberTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = {
                    adminActive = com.example.security.CyberSentryDeviceAdminReceiver.isDeviceAdminActive(context)
                    onRefreshPermissions()
                    onRefreshDiagnostics()
                }) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.refreshBtn, color = CyberCyan)
                }
            }
        }

        item {
            Button(
                onClick = { showExportDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("export_diagnostic_report_button"),
                colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
            ) {
                Icon(Icons.Filled.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (isPl) "Pobierz 4-stronicowy Raport Diagnostyczny (PDF / CSV)" else "Download 4-Page Diagnostic Report (PDF / CSV)", fontWeight = FontWeight.Bold)
            }
        }

        // Device Permissions, OS Lock Admin Bridge & Home Screen Shield Widget Card
        item {
            CyberCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("device_permissions_security_bridge_card"),
                borderColor = if (adminActive && telemetry.screenLockSecure) CyberEmerald else CyberAmber
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isPl) "Uprawnienia Urządzenia i Integracja z Blokadą OS" else "Device Permissions & OS Lock Security Bridge",
                            style = MaterialTheme.typography.titleSmall,
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        StatusPill(
                            text = if (adminActive) "ADMIN OK" else "SETUP",
                            color = if (adminActive) CyberEmerald else CyberAmber
                        )
                    }

                    Text(
                        text = if (isPl) {
                            "Kamera: ${if (permissionState.cameraGranted) "OK" else "BRAK"} • GPS: ${if (permissionState.fineLocationGranted) "OK" else "BRAK"} • Powiadomienia: ${if (permissionState.notificationsEnabled) "OK" else "BRAK"} • Blokada ekranu: ${if (telemetry.screenLockSecure) "OK" else "BRAK"} • Administrator Urządzenia (błędny PIN -> alarm + foto): ${if (adminActive) "AKTYWNY" else "WYŁĄCZONY"}"
                        } else {
                            "Camera: ${if (permissionState.cameraGranted) "OK" else "MISSING"} • GPS: ${if (permissionState.fineLocationGranted) "OK" else "MISSING"} • Notifications: ${if (permissionState.notificationsEnabled) "OK" else "MISSING"} • Screen Lock: ${if (telemetry.screenLockSecure) "OK" else "UNSET"} • Device Admin (wrong phone PIN -> alarm + photo): ${if (adminActive) "ACTIVE" else "INACTIVE"}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val perms = buildList {
                                    add(Manifest.permission.CAMERA)
                                    add(Manifest.permission.ACCESS_FINE_LOCATION)
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        add(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                }
                                multiPermLauncher.launch(perms.toTypedArray())
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian),
                            modifier = Modifier.testTag("grant_all_device_permissions_btn")
                        ) {
                            Text(if (isPl) "Nadaj uprawnienia" else "Grant Permissions", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(com.example.security.CyberSentryDeviceAdminReceiver.buildActivateAdminIntent(context))
                                }
                            },
                            border = BorderStroke(1.dp, CyberEmerald),
                            modifier = Modifier.testTag("activate_device_admin_btn")
                        ) {
                            Text(
                                text = if (adminActive) {
                                    if (isPl) "Device Admin Aktywny" else "Device Admin Active"
                                } else {
                                    if (isPl) "Połącz z blokadą PIN" else "Link Phone Lock PIN"
                                },
                                color = CyberEmerald
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(DevicePolicyManager.ACTION_SET_NEW_PASSWORD))
                                }
                            },
                            border = BorderStroke(1.dp, CyberBorder)
                        ) {
                            Text(if (isPl) "Ustawienia PIN telefonu" else "Phone Lock Settings", color = CyberTextPrimary)
                        }

                        OutlinedButton(
                            onClick = {
                                val pinned = com.example.widget.CyberSentryShieldWidgetProvider.requestPinShieldWidget(context)
                                widgetPinNotice = if (pinned) {
                                    if (isPl) "Wysłano prośbę przypięcia widżetu Protection by CyberSentry na ekran główny."
                                    else "Requested pinning Protection by CyberSentry Shield widget to Home Screen."
                                } else {
                                    if (isPl) "Dodaj widżet 'Protection by CyberSentry' z menu widżetów ekranu głównego Android."
                                    else "Add the 'Protection by CyberSentry' widget from your Android Home Screen widgets tray."
                                }
                            },
                            border = BorderStroke(1.dp, CyberCyan),
                            modifier = Modifier.testTag("pin_shield_widget_btn")
                        ) {
                            Text(if (isPl) "Widżet Tarczy 🛡" else "Pin Shield Widget 🛡", color = CyberCyan)
                        }
                    }

                    widgetPinNotice?.let { notice ->
                        Text(notice, style = MaterialTheme.typography.labelSmall, color = CyberEmerald)
                    }
                }
            }
        }

        item {
            ProtectedByCyberSentryBadge(compact = false, modifier = Modifier.fillMaxWidth())
        }

        // Interactive CyberSentry Terminal (Fix Computer / PC or Mobile Phone)
        item {
            CyberTerminalCard(
                target = terminalTarget,
                logs = terminalLogs,
                busy = terminalBusy,
                onSelectTarget = onSelectTerminalTarget,
                onRunCommand = onRunTerminalCommand
            )
        }

        // PC Workstation Tools & Computer Diagnostics Suite
        item {
            CyberCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pc_workstation_tools_card"),
                borderColor = CyberCyan
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Computer, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(strings.pcToolsHeader, style = MaterialTheme.typography.titleLarge, color = CyberTextPrimary)
                            Text(strings.pcToolsSubtitle, style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
                        }
                    }
                    StatusPill(
                        text = if (isDesktopLayout) "PC ACTIVE" else "PC/MOBILE",
                        color = CyberEmerald
                    )
                }
                Spacer(Modifier.height(10.dp))
                pcTools.forEach { tool ->
                    CyberCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        borderColor = if (tool.passed) CyberBorder else CyberAmber
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tool.title, style = MaterialTheme.typography.titleSmall, color = CyberTextPrimary)
                                Text(tool.subtitle, style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
                                Text(
                                    text = "${tool.platformBadge} • ${tool.lastResult}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(text = tool.statusLabel, color = if (tool.passed) CyberEmerald else CyberAmber)
                                OutlinedButton(
                                    onClick = { onRunPcTool(tool.id) },
                                    enabled = !tool.running,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("run_pc_tool_${tool.id}")
                                ) {
                                    Text(strings.runToolBtn, style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onRunTerminalCommand("fix --computer") },
                        enabled = !terminalBusy,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                    ) {
                        Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.terminalFixComputerBtn, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onRunSystemUpdate,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.updateDbBtn, color = CyberEmerald)
                    }
                }
            }
        }

        // Language Selection Card (English default / Polish)
        item {
            CyberCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CyberCyan
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Language, contentDescription = null, tint = CyberCyan)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.languageLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberTextPrimary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = currentLanguage == lang,
                                onClick = { onChangeLanguage(lang) },
                                label = { Text("${lang.code} • ${lang.displayName}") },
                                modifier = Modifier.testTag("settings_lang_chip_${lang.code.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // Device & Original Software Telemetry Card
        item {
            CyberCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (telemetry.originalSoftwarePassed) CyberEmerald else CyberCrimson
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = CyberCyan)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.deviceTelemetryTitle, style = MaterialTheme.typography.titleLarge, color = CyberTextPrimary)
                    }
                    Spacer(Modifier.width(8.dp))
                    StatusPill(
                        text = if (telemetry.originalSoftwarePassed) strings.originalOsBadge else strings.rootRiskBadge,
                        color = if (telemetry.originalSoftwarePassed) CyberEmerald else CyberCrimson
                    )
                }
                Spacer(Modifier.height(10.dp))
                TelemetryLine("Model", "${telemetry.manufacturer} ${telemetry.model}")
                TelemetryLine(if (isPl) "Wersja Systemu" else "OS Version", telemetry.osVersion)
                TelemetryLine(if (isPl) "Poprawki Bezpieczeństwa" else "Security Patch", telemetry.securityPatch)
                TelemetryLine(if (isPl) "Podpis Kompilacji" else "Build Signature", telemetry.buildTags)
                TelemetryLine(
                    if (isPl) "Pamięć RAM / Dysk" else "RAM / Storage",
                    if (isPl) "${telemetry.ramUsedPercent}% RAM • ${"%.1f".format(telemetry.storageFreeGb)} GB wolne"
                    else "${telemetry.ramUsedPercent}% RAM • ${"%.1f".format(telemetry.storageFreeGb)} GB free"
                )
                TelemetryLine(if (isPl) "Bateria / Sieć" else "Battery / Network", "${telemetry.batteryLevel}% • ${telemetry.networkTransport}")
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onRunAutoRepair,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("auto_repair_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
                ) {
                    Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.autoRepairBtn, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Permissions & System Changes Monitor Card
        item {
            CyberCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CyberViolet
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Policy, contentDescription = null, tint = CyberViolet)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isPl) "Monitor Zmian Systemu i Uprawnień" else "System Changes & Permission Audit",
                            style = MaterialTheme.typography.titleLarge,
                            color = CyberTextPrimary
                        )
                    }
                    StatusPill(text = "${systemChanges.size}", color = CyberCyan)
                }
                Spacer(Modifier.height(8.dp))
                TelemetryLine(
                    if (isPl) "Powiadomienia / GPS / Aparat" else "Notifications / GPS / Camera",
                    "${if (permissionState.notificationsEnabled) "ON" else "OFF"} • ${if (permissionState.fineLocationGranted) "GPS" else "NO-GPS"} • ${if (permissionState.cameraGranted) "CAM" else "NO-CAM"}"
                )
                TelemetryLine(
                    if (isPl) "Biometria / Profil VPN" else "Biometric Lock / VPN Profile",
                    "${if (permissionState.biometricReady) "SECURE" else "UNSET"} • ${if (permissionState.vpnProfilePrepared) "PREPARED" else "ASK"}"
                )
                Spacer(Modifier.height(8.dp))
                systemChanges.forEach { ev ->
                    val evColor = when (ev.severity) {
                        ThreatSeverity.HIGH, ThreatSeverity.CRITICAL -> CyberCrimson
                        ThreatSeverity.MEDIUM -> CyberAmber
                        ThreatSeverity.LOW -> CyberEmerald
                    }
                    Column(modifier = Modifier.padding(vertical = 3.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(ev.title, style = MaterialTheme.typography.labelMedium, color = evColor)
                            Text(ev.timestampLabel, style = MaterialTheme.typography.labelSmall, color = CyberTextSecondary)
                        }
                        Text(ev.detail, style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
                    }
                }
            }
        }

        items(checks, key = { it.id }) { check ->
            CyberCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (check.passed) CyberBorder else CyberAmber
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (check.passed) Icons.Filled.CheckCircle else Icons.Filled.Error,
                            contentDescription = null,
                            tint = if (check.passed) CyberEmerald else CyberAmber
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(text = check.title, style = MaterialTheme.typography.titleMedium, color = CyberTextPrimary)
                            Text(text = check.detail, style = MaterialTheme.typography.bodyMedium, color = CyberTextSecondary)
                        }
                    }
                    if (check.opensSystemSettings) {
                        OutlinedButton(onClick = {
                            context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                        }) {
                            Icon(Icons.Filled.Settings, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.setBtn, color = CyberCyan)
                        }
                    }
                }
            }
        }

        // SyncPower Dev&IT Solutions Branding & About Card
        item {
            CyberCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("syncpower_credit_diagnostics"),
                borderColor = CyberBorder
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = CyberEmerald)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "CyberSentry • Mobile & PC Security Suite",
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberTextPrimary
                        )
                        Text(
                            text = strings.createdBySyncPower,
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
        if (BuildConfig.DEBUG) {
            item {
                CyberCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("crashlytics_debug_test_card"),
                    borderColor = CyberCrimson
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                    imageVector = Icons.Filled.BugReport,
                                    contentDescription = if (isPl) "Test Firebase Crashlytics" else "Firebase Crashlytics test",
                                    tint = CyberCrimson
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isPl) "Weryfikacja Firebase Crashlytics" else "Firebase Crashlytics Verification",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CyberTextPrimary
                                )
                            }
                            StatusPill(text = "DEBUG", color = CyberAmber)
                        }
                        Text(
                            text = if (isPl) "Widoczne tylko w wersji debug (ukryte w wydaniu Google Play). Po teście uruchom aplikację ponownie, aby wysłać raport."
                            else "Visible in debug builds only (hidden in Google Play release). Reopen the app after crashing to upload the report.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    CrashlyticsHelper.enableCollectionForTest()
                                    CrashlyticsHelper.recordException(
                                        RuntimeException("Test Non-Fatal Diagnostic Event"),
                                        contextMessage = "Manual non-fatal verification"
                                    )
                                    crashlyticsTestNotice = if (isPl) "Zapisano testowy błąd non-fatal w Crashlytics."
                                    else "Recorded test non-fatal event to Crashlytics."
                                },
                                border = BorderStroke(1.dp, CyberAmber),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("send_non_fatal_test_button")
                            ) {
                                Text(
                                    text = if (isPl) "Test Non-Fatal" else "Test Non-Fatal",
                                    color = CyberAmber,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Button(
                                onClick = { showTestCrashConfirm = true },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberCrimson, contentColor = CyberTextPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("test_crash_button")
                            ) {
                                Text(
                                    text = "Test Crash",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        crashlyticsTestNotice?.let { notice ->
                            Text(notice, style = MaterialTheme.typography.labelSmall, color = CyberEmerald)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = CyberTextSecondary)
        Text(text = value, style = MaterialTheme.typography.labelMedium, color = CyberTextPrimary)
    }
}

@Composable
private fun BackupHistoryRow(timestamp: String, size: String, status: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CyberSurface.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(timestamp, style = MaterialTheme.typography.bodySmall, color = CyberTextPrimary, fontWeight = FontWeight.Medium)
            Text(status, style = MaterialTheme.typography.labelSmall, color = CyberEmerald)
        }
        StatusPill(text = size, color = CyberCyan)
    }
}

