package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.model.TerminalLogEntry
import com.example.security.AppManifestSnapshot
import com.example.security.DeltaApplyResult
import com.example.security.DeltaFileStatus
import com.example.security.DeltaUpdateReport
import com.example.security.DesktopTargetOs
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberCollapsibleCard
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
import com.example.ui.theme.CyberSurfaceHigh
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.MonoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesktopProtectionScreen(
    isDesktopLayout: Boolean,
    manifest: AppManifestSnapshot?,
    deltaReport: DeltaUpdateReport?,
    lastDeltaApply: DeltaApplyResult?,
    terminalLogs: List<TerminalLogEntry>,
    terminalBusy: Boolean,
    onCheckDeltaUpdates: () -> Unit,
    onApplyDeltaUpdate: () -> Unit,
    onRebuildManifest: () -> Unit,
    onExportInstaller: (DesktopTargetOs, (Intent) -> Unit) -> Unit,
    onExportManifest: ((Intent) -> Unit) -> Unit,
    onExportLastDeltaPatch: ((Intent) -> Unit) -> Unit,
    onRunTerminalCommand: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    var selectedOs by remember { mutableStateOf(DesktopTargetOs.WINDOWS) }
    var terminalInput by remember { mutableStateOf("") }

    val maxContentWidth = if (isDesktopLayout) 1180.dp else 720.dp

    val launchChooser: (Intent, String) -> Unit = { intent, title ->
        runCatching {
            context.startActivity(Intent.createChooser(intent, title))
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = maxContentWidth),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. HERO BANNER
            item {
                CyberCard(
                    borderColor = CyberCyan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("desktop_protection_hero_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(14.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_desktop_protection_hero),
                            contentDescription = "CyberSentry Desktop Protection",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            CyberObsidian.copy(alpha = 0.25f),
                                            CyberObsidian.copy(alpha = 0.72f),
                                            CyberObsidian.copy(alpha = 0.96f)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusPill(
                                text = "v${BuildConfig.VERSION_NAME} • BUILD ${BuildConfig.VERSION_CODE}",
                                color = CyberCyan
                            )
                            StatusPill(
                                text = if (isPl) "DELTA AUTO-UPDATE" else "DELTA AUTO-UPDATE",
                                color = CyberEmerald
                            )
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "CyberSentry (Desktop Protection)",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = if (isPl) {
                                    "Wersja na komputer (Windows 11 • Linux Ubuntu 24.04 LTS • macOS) z automatyczną aktualizacją treści, aktualizacjami delta oraz synchronizacją administratora przez Terminal."
                                } else {
                                    "Desktop protection suite (Windows 11 • Linux Ubuntu 24.04 LTS • macOS) with live auto-updating manifest, delta-only updates, and Admin Terminal sync."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onCheckDeltaUpdates,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("desktop_check_updates_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                        ) {
                            Icon(Icons.Filled.Update, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isPl) "Sprawdź aktualizacje" else "Check for Updates", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onRunTerminalCommand("admin-sync") },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("desktop_admin_sync_btn"),
                            border = BorderStroke(1.dp, CyberEmerald)
                        ) {
                            Icon(Icons.Filled.Sync, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isPl) "Sync z Administratorem" else "Sync to Admin", color = CyberEmerald, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // 2. DOWNLOAD PC / COMPUTER VERSION
            item {
                CyberCard(
                    borderColor = CyberBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("desktop_download_card")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.DesktopWindows, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isPl) "Pobierz wersję na komputer (PC / Linux / macOS)" else "Download Desktop Installer Package",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CyberTextPrimary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isPl) {
                            "Wybierz system operacyjny. Pobrany pakiet zawiera ochronę sieciową, auto-aktualizację manifestu treści oraz połączenie synchronizacji z Administratorem."
                        } else {
                            "Select your OS to generate & export a real bootstrap installer with auto-update checks, SHA-256 delta verification, and Admin Terminal sync."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                    Spacer(Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DesktopTargetOs.entries.forEach { os ->
                            val osIcon = when (os) {
                                DesktopTargetOs.WINDOWS -> Icons.Filled.DesktopWindows
                                DesktopTargetOs.UBUNTU -> Icons.Filled.Terminal
                                DesktopTargetOs.MACOS -> Icons.Filled.LaptopMac
                            }
                            FilterChip(
                                selected = selectedOs == os,
                                onClick = { selectedOs = os },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("desktop_os_chip_${os.id}"),
                                label = { Text(os.shortLabel, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = {
                                    Icon(osIcon, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = CyberCyan,
                                    selectedLeadingIconColor = CyberCyan
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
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
                            Text(
                                text = selectedOs.label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CyberCyan
                            )
                            Text(
                                text = if (isPl) selectedOs.requirementsPl else selectedOs.requirementsEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary
                            )
                            Text(
                                text = "${if (isPl) "Plik pakietu" else "Package file"}: ${selectedOs.installerFileName}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                color = CyberEmerald
                            )
                            Spacer(Modifier.height(4.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        onExportInstaller(selectedOs) { intent ->
                                            launchChooser(intent, "Download ${selectedOs.installerFileName}")
                                        }
                                    },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("desktop_export_installer_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
                                ) {
                                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isPl) "Pobierz na ${selectedOs.shortLabel}" else "Download for ${selectedOs.shortLabel}", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val cmd = when (selectedOs) {
                                            DesktopTargetOs.UBUNTU -> "ubuntu-hardening"
                                            DesktopTargetOs.WINDOWS -> "desktop-status"
                                            DesktopTargetOs.MACOS -> "desktop-status"
                                        }
                                        onRunTerminalCommand(cmd)
                                    },
                                    modifier = Modifier.height(48.dp),
                                    border = BorderStroke(1.dp, CyberCyan)
                                ) {
                                    Icon(Icons.Filled.Terminal, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isPl) "Uruchom w Terminalu" else "Run in Terminal", color = CyberCyan)
                                }
                            }
                        }
                    }
                }
            }

            // 3. DELTA UPDATE CENTER (ONLY MISSING OR CHANGED FILES)
            item {
                val pendingCount = deltaReport?.pendingCount ?: 0
                val deltaColor = if (deltaReport != null && pendingCount == 0) CyberEmerald else CyberAmber
                CyberCard(
                    borderColor = deltaColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("desktop_delta_update_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = deltaColor, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (isPl) "Aktualizacje Delta (tylko brakujące lub zmienione)" else "Delta Update Center (Missing & Changed Only)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberTextPrimary
                                )
                                Text(
                                    text = if (isPl) {
                                        "Porównuje sumy SHA-256 na dysku z najnowszym wydaniem i pobiera wyłącznie różnice."
                                    } else {
                                        "Compares on-disk SHA-256 hashes against the release manifest and pulls only changed/missing files."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextSecondary
                                )
                            }
                        }
                        if (deltaReport != null) {
                            StatusPill(
                                text = if (pendingCount == 0) (if (isPl) "AKTUALNE" else "UP-TO-DATE") else "$pendingCount DELTA",
                                color = deltaColor
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    if (deltaReport != null) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatusPill(
                                text = "${if (isPl) "Brakujące" else "Missing"}: ${deltaReport.missingCount}",
                                color = if (deltaReport.missingCount > 0) CyberCrimson else CyberEmerald
                            )
                            StatusPill(
                                text = "${if (isPl) "Zmienione" else "Modified"}: ${deltaReport.modifiedCount}",
                                color = if (deltaReport.modifiedCount > 0) CyberAmber else CyberEmerald
                            )
                            StatusPill(
                                text = "${if (isPl) "Aktualne" else "Up-to-Date"}: ${deltaReport.upToDateCount}",
                                color = CyberEmerald
                            )
                            StatusPill(
                                text = "${if (isPl) "Oszczędność" else "Saved"}: ${formatKb(deltaReport.savedBytes)} / ${formatKb(deltaReport.fullPackageBytes)}",
                                color = CyberCyan
                            )
                        }

                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onApplyDeltaUpdate,
                                enabled = pendingCount > 0,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("desktop_pull_delta_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (pendingCount > 0) {
                                        if (isPl) "Pobierz deltę ($pendingCount plików • ${formatKb(deltaReport.deltaDownloadBytes)})"
                                        else "Download Delta ($pendingCount files • ${formatKb(deltaReport.deltaDownloadBytes)})"
                                    } else {
                                        if (isPl) "Wszystkie pliki są aktualne" else "All Files Up-to-Date"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (lastDeltaApply != null) {
                                OutlinedButton(
                                    onClick = {
                                        onExportLastDeltaPatch { intent ->
                                            launchChooser(intent, "Share Delta Patch JSON")
                                        }
                                    },
                                    modifier = Modifier.height(48.dp),
                                    border = BorderStroke(1.dp, CyberViolet)
                                ) {
                                    Icon(Icons.Filled.Share, contentDescription = null, tint = CyberViolet, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isPl) "Eksportuj patch" else "Share Patch JSON", color = CyberViolet)
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        deltaReport.items.forEach { entry ->
                            val (statusText, statusColor) = when (entry.status) {
                                DeltaFileStatus.MISSING -> (if (isPl) "BRAKUJE" else "MISSING") to CyberCrimson
                                DeltaFileStatus.MODIFIED -> (if (isPl) "ZMIANA" else "MODIFIED") to CyberAmber
                                DeltaFileStatus.UP_TO_DATE -> (if (isPl) "OK" else "UP-TO-DATE") to CyberEmerald
                            }
                            Surface(
                                color = CyberObsidian,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = entry.path,
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                                            color = CyberTextPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        StatusPill(text = statusText, color = statusColor)
                                    }
                                    Text(
                                        text = if (isPl) entry.descriptionPl else entry.descriptionEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberTextSecondary
                                    )
                                    Text(
                                        text = "SHA-256: ${entry.latestSha256.take(16)}… • ${formatKb(entry.sizeBytes)} • OS: ${entry.targetOs}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                        color = CyberCyan.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    } else {
                        Button(
                            onClick = onCheckDeltaUpdates,
                            modifier = Modifier.height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isPl) "Uruchom kontrolę plików delta" else "Run Delta File Audit", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 4. AUTO-UPDATING APP CONTENTS MANIFEST FILE
            item {
                CyberCollapsibleCard(
                    title = if (isPl) "Plik zawartości aplikacji (Manifest JSON)" else "App Contents Manifest File (JSON)",
                    subtitle = manifest?.let {
                        "cybersentry-content-manifest.json • ${it.components.size} ${if (isPl) "modułów" else "modules"} • ${it.updatedAtIso}"
                    } ?: "cybersentry-content-manifest.json",
                    icon = Icons.Filled.Description,
                    badgeText = manifest?.let { "v${it.appVersion}" } ?: "LIVE",
                    badgeColor = CyberEmerald,
                    accentColor = CyberViolet,
                    initiallyExpanded = false,
                    testTag = "desktop_manifest_card"
                ) {
                    if (manifest != null) {
                        Text(
                            text = if (isPl) {
                                "Plik aktualizuje się automatycznie przy każdej aktualizacji aplikacji lub zmianie modułów."
                            } else {
                                "Auto-updates whenever the app version or component catalog SHA-256 hash changes."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                        Text(
                            text = "SHA-256 catalog: ${manifest.catalogHash.take(24)}… • ${formatKb(manifest.manifestFileSizeBytes)} JSON",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = CyberCyan
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onExportManifest { intent ->
                                        launchChooser(intent, "Share cybersentry-content-manifest.json")
                                    }
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("desktop_export_manifest_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberViolet, contentColor = CyberTextPrimary)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isPl) "Eksportuj manifest JSON" else "Export Manifest JSON", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onRebuildManifest,
                                modifier = Modifier.height(48.dp),
                                border = BorderStroke(1.dp, CyberCyan)
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isPl) "Przebuduj manifest" else "Rebuild Manifest", color = CyberCyan)
                            }
                        }
                        HorizontalDivider(color = CyberBorder.copy(alpha = 0.45f))
                        manifest.components.forEach { comp ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = comp.path,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                        color = CyberTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${comp.category} • ${comp.targetOs} • ${comp.sha256.take(12)}…",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberTextSecondary
                                    )
                                }
                                StatusPill(text = formatKb(comp.sizeBytes), color = CyberCyan)
                            }
                        }
                    }
                }
            }

            // 5. BUILT-IN ADMIN SYNC & TERMINAL CONSOLE
            item {
                CyberCard(
                    borderColor = CyberEmerald,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("desktop_terminal_sync_card")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Terminal, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isPl) "Terminal synchronizacji i auto-update Administratora" else "Admin Sync & Auto-Update Terminal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CyberTextPrimary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "desktop-status",
                            "check-update",
                            "pull-delta",
                            "build-manifest",
                            "admin-sync",
                            "ubuntu-hardening"
                        ).forEach { cmd ->
                            FilterChip(
                                selected = false,
                                onClick = { onRunTerminalCommand(cmd) },
                                enabled = !terminalBusy,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("desktop_cmd_${cmd.replace("-", "_")}"),
                                label = {
                                    Text(
                                        text = cmd,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = CyberSurfaceHigh,
                                    labelColor = CyberCyan
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = CyberObsidian,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CyberBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            terminalLogs.takeLast(12).forEach { entry ->
                                val lineColor = when {
                                    entry.isCommand -> CyberCyan
                                    entry.isError -> CyberCrimson
                                    entry.isSuccess -> CyberEmerald
                                    else -> CyberTextSecondary
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    if (entry.isSuccess) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(13.dp))
                                    } else if (entry.isError) {
                                        Icon(Icons.Filled.Warning, contentDescription = null, tint = CyberCrimson, modifier = Modifier.size(13.dp))
                                    }
                                    Text(
                                        text = entry.text,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                        color = lineColor
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = terminalInput,
                            onValueChange = { terminalInput = it },
                            placeholder = { Text(if (isPl) "Wpisz komendę (np. pull-delta)" else "Enter command (e.g. pull-delta)") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = CyberBorder,
                                focusedTextColor = CyberTextPrimary,
                                unfocusedTextColor = CyberTextPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("desktop_terminal_input")
                        )
                        Button(
                            onClick = {
                                if (terminalInput.isNotBlank()) {
                                    onRunTerminalCommand(terminalInput)
                                    terminalInput = ""
                                }
                            },
                            enabled = !terminalBusy && terminalInput.isNotBlank(),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("desktop_terminal_send_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = "Send command", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

private fun formatKb(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(java.util.Locale.US, "%.1f KB", kb)
    return String.format(java.util.Locale.US, "%.2f MB", kb / 1024.0)
}
