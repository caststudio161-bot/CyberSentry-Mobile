package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.LiveLocationSnapshot
import com.example.data.model.ParentalControlPolicy
import com.example.data.model.ProtectedDevice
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
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberViolet
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

private val PARENTAL_CATEGORIES = listOf(
    "ADULT" to ("Adult +18" to "Treści +18"),
    "GAMBLING" to ("Gambling" to "Hazard"),
    "GAMES" to ("Games" to "Gry"),
    "SOCIAL" to ("Social Media" to "Media społ."),
    "VIDEO" to ("Streaming" to "Wideo")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FamilyParentalControlContent(
    policies: List<ParentalControlPolicy>,
    onOpenAddDialog: () -> Unit,
    onUpdatePolicy: (ParentalControlPolicy, Map<String, Any>) -> Unit,
    onPingLocation: (ParentalControlPolicy) -> Unit,
    onDeletePolicy: (ParentalControlPolicy) -> Unit
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Summary & Add Profile Header
        Card(
            colors = CardDefaults.cardColors(containerColor = CyberMidnight),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Filled.ChildCare,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isPl) "Kontrola Rodzicielska i Nadzór" else "Parental Control & Supervision",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = if (isPl) {
                                    "Limity ekranu, blokady aplikacji/stron DNS i zdalne wstrzymanie urządzeń."
                                } else {
                                    "Screen-time limits, DNS web filters, bedtime schedules & instant remote pause."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary
                            )
                        }
                    }
                    StatusPill(
                        text = "${policies.size}",
                        color = if (policies.isNotEmpty()) CyberEmerald else CyberAmber
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val pausedCount = policies.count { it.devicePaused }
                    val strictCount = policies.count { it.webFilterLevel.equals("STRICT", true) }
                    StatusPill(
                        text = if (isPl) "Wstrzymane: $pausedCount" else "Paused: $pausedCount",
                        color = if (pausedCount > 0) CyberCrimson else CyberEmerald
                    )
                    StatusPill(
                        text = if (isPl) "Filtr DNS STRICT: $strictCount" else "DNS STRICT: $strictCount",
                        color = CyberViolet
                    )
                }

                Button(
                    onClick = onOpenAddDialog,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("add_parental_policy_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberCyan,
                        contentColor = CyberObsidian
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isPl) "Dodaj urządzenie dziecka / rodziny" else "Add Child / Supervised Device",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (policies.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(34.dp))
                    Text(
                        text = if (isPl) "Brak dodanych profili dzieci" else "No supervised devices yet",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = CyberTextPrimary
                    )
                    Text(
                        text = if (isPl) {
                            "Dodaj telefon lub tablet członka rodziny, aby zdalnie kontrolować czas ekranu, filtr stron i lokalizację GPS."
                        } else {
                            "Add a child's phone or tablet to remotely manage screen time, DNS web filters, bedtime lock, and live GPS Safe Zones."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                }
            }
        } else {
            policies.forEachIndexed { index, policy ->
                ParentalPolicyCard(
                    policy = policy,
                    initiallyExpanded = index == 0,
                    onUpdatePolicy = onUpdatePolicy,
                    onPingLocation = onPingLocation,
                    onOpenMaps = {
                        val uri = Uri.parse(
                            "geo:${policy.lastLatitude},${policy.lastLongitude}?q=${policy.lastLatitude},${policy.lastLongitude}(${Uri.encode(policy.childName)})"
                        )
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                    },
                    onDeletePolicy = onDeletePolicy
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ParentalPolicyCard(
    policy: ParentalControlPolicy,
    initiallyExpanded: Boolean,
    onUpdatePolicy: (ParentalControlPolicy, Map<String, Any>) -> Unit,
    onPingLocation: (ParentalControlPolicy) -> Unit,
    onOpenMaps: () -> Unit,
    onDeletePolicy: (ParentalControlPolicy) -> Unit
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    var limitDraft by remember(policy.id, policy.dailyLimitMinutes) {
        mutableFloatStateOf(policy.dailyLimitMinutes.toFloat())
    }
    val activeCats = remember(policy.blockedCategories) {
        policy.blockedCategories.split(",").map { it.trim().uppercase(Locale.US) }.filter { it.isNotBlank() }.toSet()
    }
    val usageProgress = (policy.usedMinutesToday.toFloat() / policy.dailyLimitMinutes.coerceAtLeast(15L).toFloat())
        .coerceIn(0f, 1f)
    val badgeColor = when {
        policy.devicePaused -> CyberCrimson
        usageProgress >= 0.9f -> CyberAmber
        else -> CyberEmerald
    }
    val badgeText = when {
        policy.devicePaused -> if (isPl) "ZABLOKOWANE" else "PAUSED"
        else -> "${policy.usedMinutesToday}/${policy.dailyLimitMinutes}m"
    }

    CyberCollapsibleCard(
        title = "${policy.childName} • ${policy.deviceName}",
        subtitle = "${policy.lastLocationLabel} • ${policy.batteryPercent}%",
        icon = if (policy.devicePaused) Icons.Filled.Lock else Icons.Filled.ChildCare,
        accentColor = if (policy.devicePaused) CyberCrimson else CyberCyan,
        badgeText = badgeText,
        badgeColor = badgeColor,
        initiallyExpanded = initiallyExpanded,
        testTag = "parental_policy_card_${policy.id}"
    ) {
        // Instant Remote Pause / Lock Switch
        Surface(
            color = if (policy.devicePaused) CyberCrimson.copy(alpha = 0.14f) else CyberObsidian,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, if (policy.devicePaused) CyberCrimson else CyberBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = if (policy.devicePaused) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                        contentDescription = null,
                        tint = if (policy.devicePaused) CyberCrimson else CyberEmerald,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isPl) "Zdalne wstrzymanie urządzenia" else "Instant Remote Device Pause",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = CyberTextPrimary
                        )
                        Text(
                            text = if (policy.devicePaused) {
                                if (isPl) "Dostęp do internetu i aplikacji zablokowany" else "Internet & apps locked remotely"
                            } else {
                                if (isPl) "Urządzenie aktywne wg harmonogramu" else "Device active under schedule"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberTextSecondary
                        )
                    }
                }
                Switch(
                    checked = policy.devicePaused,
                    onCheckedChange = { paused ->
                        onUpdatePolicy(policy, mapOf("devicePaused" to paused))
                    },
                    modifier = Modifier.testTag("parental_pause_switch_${policy.id}"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = CyberObsidian,
                        checkedTrackColor = CyberCrimson
                    )
                )
            }
        }

        // Daily Screen Time Limit
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Timer, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isPl) "Dzienny limit czasu ekranu" else "Daily Screen-Time Limit",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = CyberTextPrimary
                    )
                }
                Text(
                    text = "${limitDraft.toInt()} min (${String.format(Locale.US, "%.1fh", limitDraft / 60f)})",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan
                )
            }
            LinearProgressIndicator(
                progress = { usageProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = if (usageProgress > 0.85f) CyberAmber else CyberEmerald,
                trackColor = CyberObsidian
            )
            Slider(
                value = limitDraft,
                onValueChange = { limitDraft = it },
                onValueChangeFinished = {
                    val snapped = (limitDraft.toLong() / 15L) * 15L
                    onUpdatePolicy(policy, mapOf("dailyLimitMinutes" to snapped.coerceIn(15L, 720L)))
                },
                valueRange = 30f..360f,
                steps = 21,
                colors = SliderDefaults.colors(
                    thumbColor = CyberCyan,
                    activeTrackColor = CyberCyan,
                    inactiveTrackColor = CyberBorder
                )
            )
        }

        // Bedtime Schedule Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Bedtime, contentDescription = null, tint = CyberViolet, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (isPl) "Cisza nocna (${policy.bedtimeStart} – ${policy.bedtimeEnd})" else "Bedtime Lock (${policy.bedtimeStart} – ${policy.bedtimeEnd})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = CyberTextPrimary
                    )
                    Text(
                        text = if (isPl) "Automatyczna blokada nocna urządzenia" else "Automatic night-time device restriction",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberTextSecondary
                    )
                }
            }
            Switch(
                checked = policy.bedtimeEnabled,
                onCheckedChange = { enabled ->
                    onUpdatePolicy(policy, mapOf("bedtimeEnabled" to enabled))
                },
                colors = SwitchDefaults.colors(checkedThumbColor = CyberObsidian, checkedTrackColor = CyberViolet)
            )
        }

        HorizontalDivider(color = CyberBorder.copy(alpha = 0.6f))

        // Web Filter Level (Syncs with CyberSentry VPN DNS Shield)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = if (isPl) "Poziom filtra stron WWW (DNS Shield)" else "Web Content Filter Level (DNS Shield)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = CyberTextPrimary
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("STRICT", "MODERATE", "OFF").forEach { level ->
                    val selected = policy.webFilterLevel.equals(level, ignoreCase = true)
                    val label = when (level) {
                        "STRICT" -> if (isPl) "Ścisły" else "Strict"
                        "MODERATE" -> if (isPl) "Umiarkowany" else "Moderate"
                        else -> if (isPl) "Wyłączony" else "Off"
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { onUpdatePolicy(policy, mapOf("webFilterLevel" to level)) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberCyan.copy(alpha = 0.22f),
                            selectedLabelColor = CyberCyan
                        )
                    )
                }
            }
        }

        // Blocked App & Web Categories
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = if (isPl) "Blokowane kategorie aplikacji i stron" else "Blocked App & Web Categories",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = CyberTextPrimary
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PARENTAL_CATEGORIES.forEach { (key, labels) ->
                    val blocked = key in activeCats
                    FilterChip(
                        selected = blocked,
                        onClick = {
                            val next = if (blocked) activeCats - key else activeCats + key
                            onUpdatePolicy(policy, mapOf("blockedCategories" to next.joinToString(",")))
                        },
                        label = { Text(if (isPl) labels.second else labels.first) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberCrimson.copy(alpha = 0.2f),
                            selectedLabelColor = CyberCrimson
                        )
                    )
                }
            }
        }

        // Activity & Actions Footer
        Surface(
            color = CyberObsidian,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, CyberBorder)
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isPl) "Ostatnia aktywność:" else "Latest Activity:",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = policy.lastActivitySummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextPrimary
                )
                Text(
                    text = "${if (isPl) "Strefa" else "Safe Zone"}: ${policy.safeZoneName} (${policy.safeZoneRadiusMeters} m)",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberTextSecondary
                )
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { onPingLocation(policy) },
                modifier = Modifier.height(48.dp),
                border = BorderStroke(1.dp, CyberEmerald)
            ) {
                Icon(Icons.Filled.MyLocation, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isPl) "Odśwież GPS" else "Ping GPS", color = CyberEmerald)
            }
            OutlinedButton(
                onClick = onOpenMaps,
                modifier = Modifier.height(48.dp),
                border = BorderStroke(1.dp, CyberCyan)
            ) {
                Icon(Icons.Filled.Map, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isPl) "Mapa" else "Maps", color = CyberCyan)
            }
            OutlinedButton(
                onClick = { onDeletePolicy(policy) },
                modifier = Modifier.height(48.dp),
                border = BorderStroke(1.dp, CyberCrimson.copy(alpha = 0.7f))
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null, tint = CyberCrimson, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isPl) "Usuń" else "Remove", color = CyberCrimson)
            }
        }
    }
}

@Composable
fun FamilyLocationActivityContent(
    policies: List<ParentalControlPolicy>,
    devices: List<ProtectedDevice>,
    liveLocation: LiveLocationSnapshot,
    onToggleLiveGps: (Boolean) -> Unit,
    onPingPolicyLocation: (ParentalControlPolicy) -> Unit
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Family Safe-Zone GPS Radar Card
        Card(
            colors = CardDefaults.cardColors(containerColor = CyberMidnight),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CyberEmerald.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.GpsFixed, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isPl) "Radar Lokalizacji Rodzinnej i Stref" else "Family Live GPS & Safe-Zone Radar",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = if (liveLocation.trackingActive && liveLocation.latitude != 0.0) {
                                    String.format(
                                        Locale.US,
                                        "GPS LIVE • %.5f, %.5f (±%.0fm)",
                                        liveLocation.latitude,
                                        liveLocation.longitude,
                                        liveLocation.accuracyMeters
                                    )
                                } else {
                                    if (isPl) "Włącz GPS, aby synchronizować dokładne współrzędne na żywo"
                                    else "Enable live GPS to broadcast real-time family coordinates"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan
                            )
                        }
                    }
                    Switch(
                        checked = liveLocation.trackingActive,
                        onCheckedChange = onToggleLiveGps,
                        modifier = Modifier.testTag("family_live_gps_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CyberObsidian,
                            checkedTrackColor = CyberEmerald
                        )
                    )
                }

                // Interactive Radar Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .background(CyberObsidian, RoundedCornerShape(12.dp))
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val maxR = size.minDimension * 0.44f
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(CyberEmerald.copy(alpha = 0.22f), Color.Transparent),
                                center = center,
                                radius = maxR
                            ),
                            radius = maxR,
                            center = center
                        )
                        listOf(0.35f, 0.68f, 1.0f).forEach { frac ->
                            drawCircle(
                                color = CyberCyan.copy(alpha = 0.28f),
                                radius = maxR * frac,
                                center = center,
                                style = Stroke(width = 1.5f)
                            )
                        }
                        drawLine(
                            color = CyberCyan.copy(alpha = 0.18f),
                            start = Offset(center.x - maxR, center.y),
                            end = Offset(center.x + maxR, center.y),
                            strokeWidth = 1.2f
                        )
                        drawLine(
                            color = CyberCyan.copy(alpha = 0.18f),
                            start = Offset(center.x, center.y - maxR),
                            end = Offset(center.x, center.y + maxR),
                            strokeWidth = 1.2f
                        )
                        // Center Safe Zone Pin
                        drawCircle(color = CyberEmerald, radius = 7.dp.toPx(), center = center)

                        // Plot Supervised Child Policies around Safe Zone
                        policies.forEachIndexed { idx, p ->
                            val angle = (idx * 1.45) + 0.5
                            val dist = maxR * (0.32f + ((idx % 3) * 0.22f))
                            val pt = Offset(
                                center.x + (cos(angle) * dist).toFloat(),
                                center.y + (sin(angle) * dist).toFloat()
                            )
                            val dotColor = if (p.devicePaused) CyberCrimson else CyberCyan
                            drawCircle(color = dotColor.copy(alpha = 0.28f), radius = 14.dp.toPx(), center = pt)
                            drawCircle(color = dotColor, radius = 6.dp.toPx(), center = pt)
                        }
                    }

                    Surface(
                        color = CyberMidnight.copy(alpha = 0.86f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = if (isPl) {
                                "Strefa Bezpieczna • ${policies.size} nadzorowanych • ${devices.size} urządzeń konta"
                            } else {
                                "Safe Zone • ${policies.size} supervised • ${devices.size} account devices"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberEmerald,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Per-Child Location & Activity Feed
        policies.forEach { policy ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "${policy.childName} (${policy.deviceName})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberTextPrimary
                                )
                                Text(
                                    text = policy.lastLocationLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberEmerald
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.BatteryStd, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(16.dp))
                            Text(
                                text = "${policy.batteryPercent}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTextSecondary
                            )
                        }
                    }

                    Text(
                        text = policy.lastActivitySummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onPingPolicyLocation(policy) },
                            modifier = Modifier.height(48.dp),
                            border = BorderStroke(1.dp, CyberEmerald)
                        ) {
                            Icon(Icons.Filled.MyLocation, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isPl) "Sprawdź GPS" else "Ping GPS", color = CyberEmerald)
                        }
                        OutlinedButton(
                            onClick = {
                                val uri = Uri.parse(
                                    "geo:${policy.lastLatitude},${policy.lastLongitude}?q=${policy.lastLatitude},${policy.lastLongitude}(${Uri.encode(policy.childName)})"
                                )
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                            },
                            modifier = Modifier.height(48.dp),
                            border = BorderStroke(1.dp, CyberCyan)
                        ) {
                            Icon(Icons.Filled.Map, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isPl) "Otwórz mapę" else "Open Map", color = CyberCyan)
                        }
                    }
                }
            }
        }

        // Protected Account Devices Coordinates Summary
        if (devices.isNotEmpty()) {
            CyberCollapsibleCard(
                title = if (isPl) "Zsynchronizowane urządzenia konta (${devices.size})" else "Synced Account Devices (${devices.size})",
                subtitle = if (isPl) "Ostatnie współrzędne GPS z ochrony Anti-Theft" else "Last synced GPS coordinates from Anti-Theft",
                icon = Icons.Filled.LocationOn,
                accentColor = CyberViolet,
                initiallyExpanded = false,
                testTag = "family_synced_devices_card"
            ) {
                devices.forEach { dev ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dev.name, style = MaterialTheme.typography.labelLarge, color = CyberTextPrimary)
                            Text(
                                text = String.format(Locale.US, "%.4f, %.4f • %s", dev.latitude, dev.longitude, dev.platform),
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTextSecondary
                            )
                        }
                        StatusPill(
                            text = if (dev.liveTrackEnabled) "GPS ON" else "IDLE",
                            color = if (dev.liveTrackEnabled) CyberEmerald else CyberAmber
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddParentalPolicyDialog(
    onDismiss: () -> Unit,
    onCreate: (
        childName: String,
        deviceName: String,
        dailyLimitMinutes: Long,
        bedtimeEnabled: Boolean,
        bedtimeStart: String,
        bedtimeEnd: String,
        webFilterLevel: String,
        blockedCategories: String,
        safeZoneName: String,
        safeZoneRadiusMeters: Long
    ) -> Unit
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    var childName by remember { mutableStateOf("") }
    var deviceName by remember { mutableStateOf("") }
    var dailyLimit by remember { mutableFloatStateOf(120f) }
    var bedtimeEnabled by remember { mutableStateOf(true) }
    var webFilter by remember { mutableStateOf("STRICT") }
    var safeZoneName by remember { mutableStateOf(if (isPl) "Dom / Szkoła" else "Home / School") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CyberCyan,
        unfocusedBorderColor = CyberBorder,
        focusedTextColor = CyberTextPrimary,
        unfocusedTextColor = CyberTextPrimary
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberMidnight,
        title = {
            Text(
                text = if (isPl) "Nowy profil kontroli rodzicielskiej" else "New Parental Control Profile",
                color = CyberTextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = childName,
                    onValueChange = { childName = it },
                    label = { Text(if (isPl) "Imię dziecka / członka rodziny" else "Child / Family Member Name") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = deviceName,
                    onValueChange = { deviceName = it },
                    label = { Text(if (isPl) "Nazwa urządzenia (np. Galaxy Tab / iPhone)" else "Device Name (e.g. Pixel / iPad)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = safeZoneName,
                    onValueChange = { safeZoneName = it },
                    label = { Text(if (isPl) "Strefa Bezpieczna (GPS)" else "Safe Zone Name (GPS)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "${if (isPl) "Limit dzienny" else "Daily limit"}: ${dailyLimit.toInt()} min",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberCyan
                )
                Slider(
                    value = dailyLimit,
                    onValueChange = { dailyLimit = it },
                    valueRange = 30f..360f,
                    steps = 21,
                    colors = SliderDefaults.colors(thumbColor = CyberCyan, activeTrackColor = CyberCyan)
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("STRICT", "MODERATE", "OFF").forEach { lvl ->
                        FilterChip(
                            selected = webFilter == lvl,
                            onClick = { webFilter = lvl },
                            label = { Text(lvl) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isPl) "Cisza nocna (21:30–07:00)" else "Bedtime lock (21:30–07:00)",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextPrimary
                    )
                    Switch(checked = bedtimeEnabled, onCheckedChange = { bedtimeEnabled = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(
                        childName,
                        deviceName,
                        ((dailyLimit.toLong() / 15L) * 15L).coerceIn(15L, 720L),
                        bedtimeEnabled,
                        "21:30",
                        "07:00",
                        webFilter,
                        "ADULT,GAMBLING,GAMES,SOCIAL",
                        safeZoneName,
                        500L
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
            ) {
                Text(if (isPl) "Zapisz profil" else "Save Profile", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isPl) "Anuluj" else "Cancel", color = CyberTextSecondary)
            }
        }
    )
}
