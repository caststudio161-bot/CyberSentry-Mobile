package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ThreatActionStatus
import com.example.data.model.ThreatEvent
import com.example.data.model.ThreatSeverity
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ThreatMapScreen(
    threats: List<ThreatEvent>,
    isDesktopLayout: Boolean
) {
    val strings = LocalStrings.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    var radarActive by remember { mutableStateOf(true) }
    var selectedThreat by remember { mutableStateOf<ThreatEvent?>(null) }

    val infinite = rememberInfiniteTransition(label = "threatRadar")
    val sweepAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweepAngle"
    )

    val blockedCount = threats.count { it.statusEnum() == ThreatActionStatus.BLOCKED || it.statusEnum() == ThreatActionStatus.RESOLVED }
    val activeRiskCount = threats.count { it.statusEnum() == ThreatActionStatus.QUARANTINED }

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
                                imageVector = Icons.Filled.Radar,
                                contentDescription = null,
                                tint = CyberEmerald,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = strings.threatMapHeader,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberTextPrimary
                                )
                                Text(
                                    text = if (isPl) {
                                        "Interaktywny radar wykrywania rzeczywistych zagrożeń i połączeń"
                                    } else {
                                        "Interactive real-time threat detection & connection radar"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberCyan
                                )
                            }
                        }

                        IconButton(
                            onClick = { radarActive = !radarActive },
                            modifier = Modifier.testTag("toggle_threat_map_live")
                        ) {
                            Icon(
                                imageVector = if (radarActive) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (radarActive) "Pause Radar" else "Resume Radar",
                                tint = if (radarActive) CyberEmerald else CyberCyan
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        StatPill(if (isPl) "Zablokowane" else "Blocked", blockedCount.toString(), CyberEmerald)
                        StatPill(if (isPl) "Kwarantanna" else "Quarantined", activeRiskCount.toString(), CyberAmber)
                        StatPill(if (isPl) "Status" else "Status", if (activeRiskCount == 0) "SECURE" else "ALERT", if (activeRiskCount == 0) CyberEmerald else CyberCrimson)
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isPl) "Radar Aktywnych Zdarzeń Bezpieczeństwa" else "Live Threat Detection Radar",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = CyberTextPrimary
                    )
                    Spacer(Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(270.dp)
                            .background(
                                Brush.radialGradient(listOf(CyberMidnight, CyberObsidian)),
                                RoundedCornerShape(14.dp)
                            )
                            .padding(8.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val maxR = minOf(cx, cy) * 0.88f

                            listOf(0.28f, 0.56f, 0.84f, 1.0f).forEach { factor ->
                                drawCircle(
                                    color = CyberCyan.copy(alpha = 0.22f),
                                    radius = maxR * factor,
                                    center = Offset(cx, cy),
                                    style = Stroke(width = 1.2.dp.toPx())
                                )
                            }
                            drawLine(CyberCyan.copy(alpha = 0.18f), Offset(cx - maxR, cy), Offset(cx + maxR, cy), 1f)
                            drawLine(CyberCyan.copy(alpha = 0.18f), Offset(cx, cy - maxR), Offset(cx, cy + maxR), 1f)

                            if (radarActive) {
                                val rad = Math.toRadians(sweepAngle.toDouble())
                                val endX = cx + (cos(rad) * maxR).toFloat()
                                val endY = cy + (sin(rad) * maxR).toFloat()
                                drawLine(
                                    color = CyberEmerald.copy(alpha = 0.85f),
                                    start = Offset(cx, cy),
                                    end = Offset(endX, endY),
                                    strokeWidth = 2.5.dp.toPx()
                                )
                            }

                            // Center protected device node
                            drawCircle(color = CyberEmerald, radius = 8.dp.toPx(), center = Offset(cx, cy))
                            drawCircle(color = CyberEmerald.copy(alpha = 0.35f), radius = 15.dp.toPx(), center = Offset(cx, cy), style = Stroke(width = 2f))

                            // Plot REAL logged threats deterministically by their ID hash
                            threats.take(12).forEachIndexed { idx, threat ->
                                val angleRad = Math.toRadians(((threat.id.hashCode().and(0xFFF) % 360) + idx * 29).toDouble())
                                val ring = when (threat.severityEnum()) {
                                    ThreatSeverity.CRITICAL -> 0.38f
                                    ThreatSeverity.HIGH -> 0.58f
                                    ThreatSeverity.MEDIUM -> 0.76f
                                    ThreatSeverity.LOW -> 0.90f
                                }
                                val bx = cx + (cos(angleRad) * maxR * ring).toFloat()
                                val by = cy + (sin(angleRad) * maxR * ring).toFloat()
                                val blipColor = when (threat.severityEnum()) {
                                    ThreatSeverity.CRITICAL, ThreatSeverity.HIGH -> CyberCrimson
                                    ThreatSeverity.MEDIUM -> CyberAmber
                                    ThreatSeverity.LOW -> CyberCyan
                                }
                                drawLine(
                                    color = blipColor.copy(alpha = 0.35f),
                                    start = Offset(cx, cy),
                                    end = Offset(bx, by),
                                    strokeWidth = 1.5f
                                )
                                drawCircle(color = blipColor, radius = 6.dp.toPx(), center = Offset(bx, by))
                            }
                        }

                        Surface(
                            color = CyberMidnight.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = if (threats.isEmpty()) {
                                    if (isPl) "Radar czysty • 0 aktywnych zagrożeń" else "Radar Clear • 0 Active Threats"
                                } else {
                                    if (isPl) "Wykryte punkty na radarze: ${threats.size}" else "Live Threat Blips: ${threats.size}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (threats.isEmpty()) CyberEmerald else CyberAmber,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    selectedThreat?.let { st ->
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = CyberObsidian,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CyberCyan)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(st.title, style = MaterialTheme.typography.labelLarge, color = CyberCyan, fontWeight = FontWeight.Bold)
                                Text("${st.category} • ${st.severity} • ${st.source}", style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = if (isPl) "Dziennik Zdarzeń Bezpieczeństwa (${threats.size})" else "Detected Security Events (${threats.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = CyberTextPrimary
            )
        }

        if (threats.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CyberBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = strings.noActiveThreatsTitle,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = CyberTextPrimary
                        )
                        Text(
                            text = if (isPl) {
                                "Brak wykrytych zagrożeń lub nieautoryzowanych połączeń. Uruchom skanowanie, aby zaktualizować radar."
                            } else {
                                "Zero threats or unauthorized connections logged. Run a device scan to refresh radar telemetry."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                    }
                }
            }
        } else {
            items(threats, key = { it.id }) { threat ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (selectedThreat?.id == threat.id) CyberCyan else CyberBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedThreat = threat }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Filled.Security,
                                contentDescription = null,
                                tint = CyberCrimson,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = threat.title.ifBlank { "Security Event" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberTextPrimary
                                )
                                Text(
                                    text = "${threat.source} • ${threat.category}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberCyan
                                )
                            }
                        }
                        Surface(
                            color = CyberEmerald.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = threat.actionStatus,
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberEmerald,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPill(label: String, value: String, tint: Color) {
    Surface(
        color = CyberObsidian,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, CyberBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = CyberTextSecondary)
            Spacer(Modifier.height(2.dp))
            Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = tint)
        }
    }
}
