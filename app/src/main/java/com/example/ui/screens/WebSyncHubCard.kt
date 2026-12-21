package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AdminPayoutConfig
import com.example.data.model.SecurityProfile
import com.example.security.WebBridgeSyncEngine
import com.example.ui.components.CyberCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberViolet

/**
 * Shared Web <-> Android Connection Hub & Account Comparison Card.
 * Links the Android client directly to the CyberSentry Web portal, compares accounts
 * via unified JSON snapshot import/export, and binds admin routing to skolawa8@gmail.com.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WebSyncHubCard(
    userEmail: String,
    userId: String,
    profile: SecurityProfile?,
    devicesCount: Int,
    adminPayoutConfig: AdminPayoutConfig,
    isAdminGoogleUser: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL

    var showComparePanel by remember { mutableStateOf(false) }
    var webJsonInput by remember { mutableStateOf("") }
    var parseError by remember { mutableStateOf<String?>(null) }
    var comparisonReport by remember { mutableStateOf<WebBridgeSyncEngine.AccountComparisonReport?>(null) }

    val androidSnapshot = remember(userEmail, userId, profile, devicesCount, adminPayoutConfig, isAdminGoogleUser) {
        WebBridgeSyncEngine.buildAndroidSnapshot(
            userEmail = userEmail,
            userId = userId,
            profile = profile,
            devicesCount = devicesCount,
            adminPayoutConfig = adminPayoutConfig,
            isAdmin = isAdminGoogleUser
        )
    }

    val snapshotJson = remember(androidSnapshot) {
        WebBridgeSyncEngine.exportSnapshotJson(androidSnapshot)
    }

    CyberCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("web_sync_hub_card"),
        borderColor = CyberCyan
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Filled.CloudSync,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isPl) "Połączenie Web ↔ Android i Wspólny Panel" else "Unified Web ↔ Android Bridge & Dashboard",
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${WebBridgeSyncEngine.ANDROID_PACKAGE_ID} • ${WebBridgeSyncEngine.SCHEMA_VERSION}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
                StatusPill(
                    text = if (isPl) "BRIDGE READY" else "LINKED",
                    color = CyberEmerald
                )
            }

            Surface(
                color = CyberObsidian,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CyberBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isPl) {
                            "Wspólny katalog subskrypcji: FREE (£0) • PRO (£9.99) • ULTIMATE (£19.99) • BUSINESS (£49.99)"
                        } else {
                            "Unified subscription catalog: FREE (£0) • PRO (£9.99) • ULTIMATE (£19.99) • BUSINESS (£49.99)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberEmerald,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isPl) {
                            "Backend Android (${WebBridgeSyncEngine.ANDROID_FIREBASE_PROJECT}) i Web (${WebBridgeSyncEngine.WEB_FIREBASE_PROJECT}) synchronizują się wyłącznie dla tego konta przez izolowaną migawkę JSON."
                        } else {
                            "Android (${WebBridgeSyncEngine.ANDROID_FIREBASE_PROJECT}) and Web (${WebBridgeSyncEngine.WEB_FIREBASE_PROJECT}) sync strictly for this account via an isolated JSON snapshot."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                    if (androidSnapshot.accountSyncCode.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isPl) "Indywidualny kod parowania konta:" else "Individual Account Pairing Code:",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = androidSnapshot.accountSyncCode,
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberEmerald,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.testTag("android_account_sync_code")
                            )
                        }
                    }
                }
            }

            // Quick open links to the Web Dashboard / Pricing / Profile / Admin
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        WebBridgeSyncEngine.openWebRoute(context, "/dashboard").onFailure {
                            Toast.makeText(context, "Cannot open browser", Toast.LENGTH_SHORT).show()
                        }
                    },
                    border = BorderStroke(1.dp, CyberCyan),
                    modifier = Modifier.testTag("open_web_dashboard_btn")
                ) {
                    Icon(Icons.Filled.Language, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(if (isPl) "Web Dashboard" else "Web Dashboard", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                }
                OutlinedButton(
                    onClick = {
                        WebBridgeSyncEngine.openWebRoute(context, "/pricing").onFailure {
                            Toast.makeText(context, "Cannot open browser", Toast.LENGTH_SHORT).show()
                        }
                    },
                    border = BorderStroke(1.dp, CyberEmerald),
                    modifier = Modifier.testTag("open_web_pricing_btn")
                ) {
                    Icon(Icons.Filled.OpenInBrowser, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(if (isPl) "Wspólne Pakiety" else "Unified Plans", style = MaterialTheme.typography.labelSmall, color = CyberEmerald)
                }
                OutlinedButton(
                    onClick = {
                        WebBridgeSyncEngine.openWebRoute(context, "/profile").onFailure {
                            Toast.makeText(context, "Cannot open browser", Toast.LENGTH_SHORT).show()
                        }
                    },
                    border = BorderStroke(1.dp, CyberBorder),
                    modifier = Modifier.testTag("open_web_profile_btn")
                ) {
                    Text(if (isPl) "Profil Web" else "Web Profile", style = MaterialTheme.typography.labelSmall, color = CyberTextPrimary)
                }
                if (isAdminGoogleUser) {
                    OutlinedButton(
                        onClick = {
                            WebBridgeSyncEngine.openWebRoute(context, "/admin").onFailure {
                                Toast.makeText(context, "Cannot open browser", Toast.LENGTH_SHORT).show()
                            }
                        },
                        border = BorderStroke(1.dp, CyberViolet),
                        modifier = Modifier.testTag("open_web_admin_btn")
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = CyberViolet, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(if (isPl) "Panel Admin Web" else "Web Admin", style = MaterialTheme.typography.labelSmall, color = CyberViolet)
                    }
                }
            }

            // Snapshot export / share / compare actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cb.setPrimaryClip(ClipData.newPlainText("CyberSentry Unified Snapshot", snapshotJson))
                        Toast.makeText(
                            context,
                            if (isPl) "Skopiowano migawkę konta Android (JSON)" else "Android account snapshot copied (JSON)",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("copy_android_snapshot_btn")
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(if (isPl) "Kopiuj JSON" else "Copy JSON", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        WebBridgeSyncEngine.shareSnapshotFile(context, snapshotJson).onFailure {
                            Toast.makeText(context, "Share unavailable", Toast.LENGTH_SHORT).show()
                        }
                    },
                    border = BorderStroke(1.dp, CyberEmerald),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("share_android_snapshot_btn")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(16.dp))
                }
                OutlinedButton(
                    onClick = { showComparePanel = !showComparePanel },
                    border = BorderStroke(1.dp, if (showComparePanel) CyberViolet else CyberAmber),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("toggle_compare_accounts_btn")
                ) {
                    Icon(Icons.Filled.SyncAlt, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isPl) "Porównaj konta" else "Compare", style = MaterialTheme.typography.labelSmall, color = CyberAmber, fontWeight = FontWeight.Bold)
                }
            }

            if (showComparePanel) {
                HorizontalDivider(color = CyberBorder.copy(alpha = 0.5f))
                Text(
                    text = if (isPl) {
                        "Wklej migawkę JSON wyeksportowaną z wersji Web (Profil → Eksportuj JSON), aby porównać konta:"
                    } else {
                        "Paste the JSON snapshot exported from the Web app (Profile → Export JSON) to compare accounts:"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberTextSecondary
                )
                OutlinedTextField(
                    value = webJsonInput,
                    onValueChange = {
                        webJsonInput = it
                        parseError = null
                    },
                    placeholder = { Text("{ \"platform\": \"WEB\", \"email\": \"...\" }", style = MaterialTheme.typography.labelSmall) },
                    minLines = 3,
                    maxLines = 6,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CyberBorder,
                        focusedTextColor = CyberTextPrimary,
                        unfocusedTextColor = CyberTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("web_snapshot_json_input")
                )
                parseError?.let { err ->
                    Text(text = err, style = MaterialTheme.typography.labelSmall, color = CyberAmber)
                }
                Button(
                    onClick = {
                        val parsed = WebBridgeSyncEngine.parseSnapshotJson(webJsonInput)
                        parsed.onSuccess { webSnap ->
                            comparisonReport = WebBridgeSyncEngine.compareSnapshots(androidSnapshot, webSnap)
                            parseError = null
                        }.onFailure { err ->
                            parseError = if (isPl) {
                                "Nieprawidłowy JSON: ${err.message}"
                            } else {
                                "Invalid JSON: ${err.message}"
                            }
                            comparisonReport = null
                        }
                    },
                    enabled = webJsonInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("run_account_comparison_btn")
                ) {
                    Icon(Icons.Filled.SyncAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isPl) "Porównaj konto Android z Web" else "Compare Android vs Web Account", fontWeight = FontWeight.Bold)
                }

                comparisonReport?.let { report ->
                    Surface(
                        color = CyberObsidian,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            when {
                                report.isFullySynced -> CyberEmerald
                                report.isSameAccount -> CyberAmber
                                else -> CyberViolet
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = if (report.isFullySynced) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                        contentDescription = null,
                                        tint = if (report.isFullySynced) CyberEmerald else CyberAmber,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (isPl) report.summaryPl else report.summaryEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberTextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                StatusPill(
                                    text = "${report.matchedCount}/${report.totalCount}",
                                    color = if (report.isFullySynced) CyberEmerald else CyberAmber
                                )
                            }
                            HorizontalDivider(color = CyberBorder.copy(alpha = 0.4f))
                            report.rows.forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isPl) row.fieldPl else row.fieldEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberCyan,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Android: ${row.androidValue}  •  Web: ${row.webValue}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberTextSecondary
                                        )
                                    }
                                    StatusPill(
                                        text = if (row.matched) "MATCH" else "DIFF",
                                        color = if (row.matched) CyberEmerald else CyberAmber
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
