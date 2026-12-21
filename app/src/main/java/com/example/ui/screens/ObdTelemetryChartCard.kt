package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CyberCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberViolet
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private const val MAX_TELEMETRY_SAMPLES = 36

data class ObdTelemetryPoint(
    val rpm: Float,
    val coolantTempC: Float,
    val batteryVoltage: Float
)

private enum class TelemetryChartFocus { ALL, RPM, COOLANT, VOLTAGE }

private fun nextTelemetrySample(prev: ObdTelemetryPoint?, tick: Int): ObdTelemetryPoint {
    val baseRpm = prev?.rpm ?: 860f
    val targetRpm = 980f + sin(tick * 0.35).toFloat() * 620f + cos(tick * 0.14).toFloat() * 880f
    val rpm = (baseRpm * 0.56f + targetRpm * 0.44f + (Random.nextFloat() - 0.5f) * 210f)
        .coerceIn(680f, 6200f)

    val prevTemp = prev?.coolantTempC ?: 79f
    val targetTemp = if (rpm > 2200f) 96f else 89f
    val temp = (prevTemp + (targetTemp - prevTemp) * 0.08f + (Random.nextFloat() - 0.5f) * 0.7f)
        .coerceIn(65f, 112f)

    val prevVolt = prev?.batteryVoltage ?: 13.8f
    val targetVolt = if (rpm > 1200f) 14.25f else 13.65f
    val volt = (prevVolt + (targetVolt - prevVolt) * 0.22f + (Random.nextFloat() - 0.5f) * 0.14f)
        .coerceIn(11.6f, 14.9f)

    return ObdTelemetryPoint(rpm = rpm, coolantTempC = temp, batteryVoltage = volt)
}

/**
 * Native Jetpack Compose real-time OBD-II telemetry chart card for Android.
 * Displays RPM, coolant temperature (°C), and battery voltage (V) with safe threshold guides,
 * Min/Avg/Max readouts, and an explicit Safety Simulation notice when no physical adapter streams PIDs.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ObdTelemetryChartCard(
    isPl: Boolean,
    hasRealHardware: Boolean,
    modifier: Modifier = Modifier
) {
    val samples = remember {
        mutableStateListOf<ObdTelemetryPoint>().apply {
            var prev: ObdTelemetryPoint? = null
            for (i in 0 until 14) {
                prev = nextTelemetrySample(prev, i)
                add(prev)
            }
        }
    }
    var isStreaming by remember { mutableStateOf(true) }
    var pollIntervalMs by remember { mutableIntStateOf(1000) }
    var tick by remember { mutableIntStateOf(14) }
    var focus by remember { mutableStateOf(TelemetryChartFocus.ALL) }

    LaunchedEffect(isStreaming, pollIntervalMs) {
        while (isStreaming) {
            delay(pollIntervalMs.toLong())
            tick += 1
            val next = nextTelemetrySample(samples.lastOrNull(), tick)
            samples.add(next)
            if (samples.size > MAX_TELEMETRY_SAMPLES) {
                samples.removeAt(0)
            }
        }
    }

    val latest = samples.lastOrNull() ?: ObdTelemetryPoint(850f, 88f, 13.8f)
    val rpmMin = samples.minOfOrNull { it.rpm } ?: latest.rpm
    val rpmMax = samples.maxOfOrNull { it.rpm } ?: latest.rpm
    val rpmAvg = if (samples.isNotEmpty()) samples.map { it.rpm }.average().toFloat() else latest.rpm

    val tempMin = samples.minOfOrNull { it.coolantTempC } ?: latest.coolantTempC
    val tempMax = samples.maxOfOrNull { it.coolantTempC } ?: latest.coolantTempC
    val tempWarning = latest.coolantTempC >= 102f

    val voltMin = samples.minOfOrNull { it.batteryVoltage } ?: latest.batteryVoltage
    val voltMax = samples.maxOfOrNull { it.batteryVoltage } ?: latest.batteryVoltage
    val voltWarning = latest.batteryVoltage < 12.1f || latest.batteryVoltage > 14.8f

    CyberCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("obd_telemetry_chart_card"),
        borderColor = CyberCyan.copy(alpha = 0.65f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.ShowChart, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (isPl) "Telemetria OBD-II na żywo" else "Real-Time OBD-II Telemetry",
                        style = MaterialTheme.typography.titleSmall,
                        color = CyberTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isPl) "RPM • Temperatura płynu • Napięcie akumulatora" else "RPM • Coolant Temp • Battery Voltage",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberTextSecondary
                    )
                }
            }
            StatusPill(
                text = if (hasRealHardware) {
                    if (isPl) "PODGLĄD + USB/BT" else "PREVIEW + LINK"
                } else {
                    if (isPl) "SYMULACJA" else "SAFETY SIM"
                },
                color = CyberAmber
            )
        }

        Spacer(Modifier.height(10.dp))

        // KPI Readout Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TelemetryKpiTile(
                label = "RPM",
                value = "${latest.rpm.toInt()}",
                sub = "${rpmMin.toInt()}-${rpmMax.toInt()}",
                accent = CyberCyan,
                icon = Icons.Filled.Speed,
                modifier = Modifier.weight(1f)
            )
            TelemetryKpiTile(
                label = if (isPl) "Płyn" else "Coolant",
                value = String.format(Locale.US, "%.1f°C", latest.coolantTempC),
                sub = String.format(Locale.US, "%.0f-%.0f°", tempMin, tempMax),
                accent = if (tempWarning) CyberAmber else CyberEmerald,
                icon = Icons.Filled.DeviceThermostat,
                modifier = Modifier.weight(1f)
            )
            TelemetryKpiTile(
                label = if (isPl) "Akum." else "Batt.",
                value = String.format(Locale.US, "%.2fV", latest.batteryVoltage),
                sub = String.format(Locale.US, "%.1f-%.1fV", voltMin, voltMax),
                accent = if (voltWarning) CyberCrimson else CyberViolet,
                icon = Icons.Filled.BatteryChargingFull,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(8.dp))

        // Filter focus + Polling Controls
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TelemetryChartFocus.entries.forEach { tab ->
                val label = when (tab) {
                    TelemetryChartFocus.ALL -> if (isPl) "Wszystkie" else "All"
                    TelemetryChartFocus.RPM -> "RPM"
                    TelemetryChartFocus.COOLANT -> if (isPl) "Temp." else "Coolant"
                    TelemetryChartFocus.VOLTAGE -> if (isPl) "Napięcie" else "Voltage"
                }
                FilterChip(
                    selected = focus == tab,
                    onClick = { focus = tab },
                    label = { Text(label, fontSize = 11.sp) },
                    modifier = Modifier.testTag("obd_chart_focus_${tab.name.lowercase()}")
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        if (focus == TelemetryChartFocus.ALL || focus == TelemetryChartFocus.RPM) {
            TelemetrySeriesChart(
                title = if (isPl) "Obroty silnika (PID 0C) • Śr. ${rpmAvg.toInt()} RPM" else "Engine Speed (PID 0C) • Avg ${rpmAvg.toInt()} RPM",
                thresholdLabel = "MAX 5500",
                values = samples.map { it.rpm },
                minValue = 0f,
                maxValue = 6500f,
                thresholdValue = 5500f,
                lineColor = CyberCyan,
                thresholdColor = CyberCrimson,
                heightDp = if (focus == TelemetryChartFocus.RPM) 168 else 112
            )
            Spacer(Modifier.height(8.dp))
        }

        if (focus == TelemetryChartFocus.ALL || focus == TelemetryChartFocus.COOLANT) {
            TelemetrySeriesChart(
                title = if (isPl) "Temperatura płynu chłodzącego (PID 05)" else "Coolant Temperature (PID 05)",
                thresholdLabel = "WARN 102°C",
                values = samples.map { it.coolantTempC },
                minValue = 60f,
                maxValue = 120f,
                thresholdValue = 102f,
                lineColor = if (tempWarning) CyberAmber else CyberEmerald,
                thresholdColor = CyberAmber,
                heightDp = if (focus == TelemetryChartFocus.COOLANT) 168 else 92
            )
            Spacer(Modifier.height(8.dp))
        }

        if (focus == TelemetryChartFocus.ALL || focus == TelemetryChartFocus.VOLTAGE) {
            TelemetrySeriesChart(
                title = if (isPl) "Napięcie akumulatora (PID 42)" else "Battery Voltage (PID 42)",
                thresholdLabel = "MIN 12.2V",
                values = samples.map { it.batteryVoltage },
                minValue = 10.5f,
                maxValue = 15.5f,
                thresholdValue = 12.2f,
                lineColor = if (voltWarning) CyberCrimson else CyberViolet,
                thresholdColor = CyberAmber,
                heightDp = if (focus == TelemetryChartFocus.VOLTAGE) 168 else 92
            )
            Spacer(Modifier.height(8.dp))
        }

        // Stream controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { isStreaming = !isStreaming },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isStreaming) CyberAmber else CyberEmerald,
                    contentColor = CyberObsidian
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("obd_telemetry_toggle_btn")
            ) {
                Icon(
                    imageVector = if (isStreaming) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (isStreaming) (if (isPl) "Pauza" else "Pause") else (if (isPl) "Start" else "Resume"),
                    fontWeight = FontWeight.Bold
                )
            }
            OutlinedButton(
                onClick = {
                    pollIntervalMs = when (pollIntervalMs) {
                        500 -> 1000
                        1000 -> 2000
                        else -> 500
                    }
                },
                modifier = Modifier.height(48.dp).testTag("obd_telemetry_rate_btn")
            ) {
                Text("${pollIntervalMs}ms", color = CyberCyan, fontFamily = FontFamily.Monospace)
            }
            OutlinedButton(
                onClick = {
                    samples.clear()
                    tick = 1
                    samples.add(nextTelemetrySample(null, tick))
                },
                modifier = Modifier.height(48.dp).testTag("obd_telemetry_reset_btn")
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = "Reset telemetry", tint = CyberTextSecondary, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(
            text = if (isPl) {
                "Tryb bezpiecznej symulacji PID: wykresy pokazują podgląd telemetryczny bez modyfikacji ECU pojazdu."
            } else {
                "Safety Simulation Mode: charts preview OBD-II PIDs in read-only mode without altering vehicle ECU."
            },
            style = MaterialTheme.typography.labelSmall,
            color = CyberTextSecondary
        )
    }
}

@Composable
private fun TelemetryKpiTile(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CyberObsidian,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                Text(label, fontSize = 10.sp, color = CyberTextSecondary, fontWeight = FontWeight.SemiBold)
            }
            Text(
                text = value,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = accent
            )
            Text(
                text = sub,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                color = CyberTextSecondary
            )
        }
    }
}

@Composable
private fun TelemetrySeriesChart(
    title: String,
    thresholdLabel: String,
    values: List<Float>,
    minValue: Float,
    maxValue: Float,
    thresholdValue: Float,
    lineColor: Color,
    thresholdColor: Color,
    heightDp: Int
) {
    Surface(
        color = CyberObsidian,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, CyberBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = CyberTextPrimary)
                Text(thresholdLabel, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = thresholdColor)
            }
            Spacer(Modifier.height(6.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heightDp.dp)
            ) {
                val w = size.width
                val h = size.height
                val span = (maxValue - minValue).coerceAtLeast(1f)

                // Horizontal grid lines
                val gridStroke = Color.White.copy(alpha = 0.08f)
                for (i in 0..3) {
                    val y = h * (i / 3f)
                    drawLine(
                        color = gridStroke,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1f
                    )
                }

                // Threshold guide line
                val tNorm = ((thresholdValue - minValue) / span).coerceIn(0f, 1f)
                val tY = h * (1f - tNorm)
                drawLine(
                    color = thresholdColor.copy(alpha = 0.7f),
                    start = Offset(0f, tY),
                    end = Offset(w, tY),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )

                if (values.size >= 2) {
                    val stepX = w / (values.size - 1).coerceAtLeast(1)
                    val linePath = Path()
                    val areaPath = Path()

                    values.forEachIndexed { idx, v ->
                        val norm = ((v - minValue) / span).coerceIn(0f, 1f)
                        val x = idx * stepX
                        val y = h * (1f - norm)
                        if (idx == 0) {
                            linePath.moveTo(x, y)
                            areaPath.moveTo(x, h)
                            areaPath.lineTo(x, y)
                        } else {
                            linePath.lineTo(x, y)
                            areaPath.lineTo(x, y)
                        }
                    }
                    areaPath.lineTo((values.size - 1) * stepX, h)
                    areaPath.close()

                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(lineColor.copy(alpha = 0.36f), Color.Transparent),
                            startY = 0f,
                            endY = h
                        )
                    )
                    drawPath(
                        path = linePath,
                        color = lineColor,
                        style = Stroke(
                            width = 4f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    val lastNorm = ((values.last() - minValue) / span).coerceIn(0f, 1f)
                    val lastPoint = Offset((values.size - 1) * stepX, h * (1f - lastNorm))
                    drawCircle(color = lineColor.copy(alpha = 0.3f), radius = 10f, center = lastPoint)
                    drawCircle(color = lineColor, radius = 5f, center = lastPoint)
                }
            }
        }
    }
}
