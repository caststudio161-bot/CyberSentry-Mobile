package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class FirewallAppRule(
    val id: String,
    val appName: String,
    val packageName: String,
    val hasInternetPermission: Boolean,
    val wifiBlocked: Boolean,
    val cellularBlocked: Boolean
)

@Composable
fun AppFirewallScreen(
    isDesktopLayout: Boolean
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val prefs = remember(context) {
        context.getSharedPreferences("cybersentry_firewall_rules", Context.MODE_PRIVATE)
    }
    var masterFirewallActive by remember {
        mutableStateOf(prefs.getBoolean("master_active", true))
    }
    var appRules by remember { mutableStateOf<List<FirewallAppRule>>(emptyList()) }

    LaunchedEffect(Unit) {
        appRules = withContext(Dispatchers.IO) {
            loadInstalledAppFirewallRules(context, prefs)
        }
    }

    fun persistRule(pkg: String, wifi: Boolean, cell: Boolean) {
        prefs.edit()
            .putBoolean("wifi_$pkg", wifi)
            .putBoolean("cell_$pkg", cell)
            .apply()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberObsidian)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Filled.Block,
                                contentDescription = null,
                                tint = CyberCrimson,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = strings.appFirewallHeader,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberTextPrimary
                                )
                                Text(
                                    text = if (isPl) {
                                        "Reguły zapory dla rzeczywistych aplikacji zainstalowanych na urządzeniu"
                                    } else {
                                        "Per-app firewall rules for real apps installed on this device"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberCyan
                                )
                            }
                        }

                        Switch(
                            checked = masterFirewallActive,
                            onCheckedChange = {
                                masterFirewallActive = it
                                prefs.edit().putBoolean("master_active", it).apply()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CyberObsidian,
                                checkedTrackColor = CyberEmerald,
                                uncheckedThumbColor = CyberTextSecondary,
                                uncheckedTrackColor = CyberObsidian
                            ),
                            modifier = Modifier.testTag("master_firewall_switch")
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                appRules = appRules.map { rule ->
                                    if (rule.packageName != context.packageName && rule.hasInternetPermission) {
                                        persistRule(rule.packageName, true, true)
                                        rule.copy(wifiBlocked = true, cellularBlocked = true)
                                    } else rule
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCrimson),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("block_all_suspicious_btn")
                        ) {
                            Text(
                                text = if (isPl) "Zablokuj aplikacje" else "Block User Apps",
                                color = CyberTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                appRules = appRules.map { rule ->
                                    persistRule(rule.packageName, false, false)
                                    rule.copy(wifiBlocked = false, cellularBlocked = false)
                                }
                            },
                            modifier = Modifier.testTag("allow_all_firewall_btn")
                        ) {
                            Text(if (isPl) "Zezwól wszystkim" else "Allow All", color = CyberTextPrimary)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = if (isPl) "Zainstalowane aplikacje (${appRules.size})" else "Installed Apps (${appRules.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = CyberTextPrimary
            )
        }

        items(appRules, key = { it.id }) { rule ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (rule.wifiBlocked || rule.cellularBlocked) CyberCrimson else CyberBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (rule.wifiBlocked || rule.cellularBlocked) Icons.Filled.Warning else Icons.Filled.Security,
                                contentDescription = null,
                                tint = if (rule.wifiBlocked || rule.cellularBlocked) CyberCrimson else CyberEmerald,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = rule.appName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberTextPrimary
                                )
                                Text(
                                    text = rule.packageName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextSecondary
                                )
                            }
                        }
                        if (rule.hasInternetPermission) {
                            Surface(
                                color = CyberCyan.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "NET",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Wi-Fi Block", style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
                            Spacer(Modifier.width(6.dp))
                            Switch(
                                checked = rule.wifiBlocked,
                                onCheckedChange = { checked ->
                                    persistRule(rule.packageName, checked, rule.cellularBlocked)
                                    appRules = appRules.map { if (it.id == rule.id) it.copy(wifiBlocked = checked) else it }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = CyberObsidian,
                                    checkedTrackColor = CyberCrimson,
                                    uncheckedThumbColor = CyberTextSecondary,
                                    uncheckedTrackColor = CyberObsidian
                                )
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Data Block", style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
                            Spacer(Modifier.width(6.dp))
                            Switch(
                                checked = rule.cellularBlocked,
                                onCheckedChange = { checked ->
                                    persistRule(rule.packageName, rule.wifiBlocked, checked)
                                    appRules = appRules.map { if (it.id == rule.id) it.copy(cellularBlocked = checked) else it }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = CyberObsidian,
                                    checkedTrackColor = CyberCrimson,
                                    uncheckedThumbColor = CyberTextSecondary,
                                    uncheckedTrackColor = CyberObsidian
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun loadInstalledAppFirewallRules(
    context: Context,
    prefs: android.content.SharedPreferences
): List<FirewallAppRule> {
    val pm = context.packageManager
    return runCatching {
        pm.getInstalledApplications(0)
            .filter { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 || it.packageName == context.packageName }
            .map { info ->
                val hasInternet = pm.checkPermission(Manifest.permission.INTERNET, info.packageName) ==
                    PackageManager.PERMISSION_GRANTED
                FirewallAppRule(
                    id = info.packageName,
                    appName = pm.getApplicationLabel(info).toString(),
                    packageName = info.packageName,
                    hasInternetPermission = hasInternet,
                    wifiBlocked = prefs.getBoolean("wifi_${info.packageName}", false),
                    cellularBlocked = prefs.getBoolean("cell_${info.packageName}", false)
                )
            }
            .sortedBy { it.appName.lowercase() }
            .take(40)
    }.getOrElse { emptyList() }
}
