package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.DeviceTelemetry
import com.example.security.AntiTamperEngine
import com.example.security.ProtectionTokenSnapshot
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
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceHigh
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.MonoFontFamily

@Composable
fun CyberCard(
    modifier: Modifier = Modifier,
    borderColor: Color = CyberBorder,
    containerColor: Color = CyberSurface,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Card(
        modifier = modifier,
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    borderColor.copy(alpha = 0.88f),
                    borderColor.copy(alpha = 0.42f),
                    CyberBorder.copy(alpha = 0.22f)
                )
            )
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                containerColor.copy(alpha = 0.96f),
                                CyberMidnight.copy(alpha = 0.95f),
                                CyberObsidian.copy(alpha = 0.92f)
                            )
                        ),
                        shape = shape
                    )
                    .padding(16.dp),
                content = content
            )
        }
    )
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.62f))
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/**
 * Clean progressive-disclosure collapsible HUD card:
 * Displays a compact 1-line summary header (icon + title + subtitle + status pill + chevron)
 * and reveals full controls/details smoothly on tap so screens stay uncluttered.
 */
@Composable
fun CyberCollapsibleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    badgeColor: Color? = null,
    accentColor: Color = CyberCyan,
    initiallyExpanded: Boolean = false,
    testTagName: String = "",
    testTag: String = "",
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    val resolvedTag = testTag.ifBlank { testTagName }
    val resolvedBadgeColor = badgeColor ?: accentColor
    CyberCard(
        modifier = modifier.then(if (resolvedTag.isNotBlank()) Modifier.testTag(resolvedTag) else Modifier),
        borderColor = if (expanded) accentColor else CyberBorder
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { expanded = !expanded }
                .padding(vertical = 4.dp)
                .then(if (resolvedTag.isNotBlank()) Modifier.testTag("${resolvedTag}_header") else Modifier),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = accentColor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = CyberTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!badgeText.isNullOrBlank()) {
                StatusPill(text = badgeText, color = resolvedBadgeColor)
            }
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(180)) + expandVertically(tween(220)),
            exit = fadeOut(tween(150)) + shrinkVertically(tween(180))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content
            )
        }
    }
}

@Composable
fun RotatingProtectionBanner(
    token: ProtectionTokenSnapshot,
    onRotateNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    CyberCard(
        modifier = modifier,
        borderColor = if (token.tamperCheckPassed) CyberCyan else CyberCrimson,
        containerColor = CyberSurfaceHigh
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(CyberCyan.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Key,
                        contentDescription = strings.rotateCodeDesc,
                        tint = CyberCyan
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "${strings.rotatingCodeTitle} ${token.secondsRemaining}s)",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberTextSecondary
                    )
                    Text(
                        text = token.code,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = CyberCyan
                    )
                    Text(
                        text = "${strings.apkSigLabel}: ${token.appSignatureSha256}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberEmerald
                    )
                }
            }
            IconButton(
                onClick = onRotateNow,
                modifier = Modifier.testTag("rotate_code_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = strings.rotateCodeDesc,
                    tint = CyberCyan
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { token.secondsRemaining.toFloat() / AntiTamperEngine.ROTATION_INTERVAL_SEC.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = CyberCyan,
            trackColor = CyberObsidian
        )
    }
}

@Composable
fun ThreatTelemetryChart(
    blockedCount: Int,
    quarantinedCount: Int,
    score: Int,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val infinite = rememberInfiniteTransition(label = "radar")
    val pulse by infinite.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    CyberCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.telemetryTitle,
                style = MaterialTheme.typography.titleLarge,
                color = CyberTextPrimary
            )
            StatusPill(text = "${strings.scorePrefix} $score/100", color = if (score >= 80) CyberEmerald else CyberAmber)
        }
        Spacer(Modifier.height(12.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        ) {
            val w = size.width
            val h = size.height
            val gridSteps = 4
            for (i in 0..gridSteps) {
                val y = (h / gridSteps) * i
                drawLine(
                    color = CyberBorder.copy(alpha = 0.35f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val points = listOf(0.75f, 0.62f, 0.80f, 0.48f, 0.68f, 0.32f, 0.55f, 0.28f, 0.42f, 0.20f)
            val path = Path()
            val fillPath = Path()
            val stepX = w / (points.size - 1)
            points.forEachIndexed { idx, ratio ->
                val x = idx * stepX
                val y = h * ratio
                if (idx == 0) {
                    path.moveTo(x, y)
                    fillPath.moveTo(x, h)
                    fillPath.lineTo(x, y)
                } else {
                    path.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
                if (idx == points.lastIndex) {
                    fillPath.lineTo(x, h)
                    fillPath.close()
                }
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(CyberCyan.copy(alpha = 0.32f), Color.Transparent)
                )
            )
            drawPath(
                path = path,
                color = CyberCyan,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )

            points.forEachIndexed { idx, ratio ->
                val x = idx * stepX
                val y = h * ratio
                drawCircle(
                    color = if (idx == points.lastIndex) CyberEmerald else CyberCyan,
                    radius = if (idx == points.lastIndex) 5.dp.toPx() * pulse else 3.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${strings.blockedLabel}: $blockedCount",
                style = MaterialTheme.typography.labelMedium,
                color = CyberEmerald
            )
            Text(
                text = "${strings.quarantinedLabel}: $quarantinedCount",
                style = MaterialTheme.typography.labelMedium,
                color = CyberAmber
            )
            Text(
                text = strings.monitoringLiveLabel,
                style = MaterialTheme.typography.labelMedium,
                color = CyberCyan
            )
        }
    }
}

@Composable
fun HologramSecurityReportDialog(
    telemetry: DeviceTelemetry,
    protectionToken: ProtectionTokenSnapshot,
    definitionVersion: String,
    score: Int,
    blockedThreats: Int,
    encryptedFilesCount: Int,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }
    val infinite = rememberInfiniteTransition(label = "holo")
    val shimmerOffset by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CyberCard(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 520.dp),
            borderColor = CyberCyan,
            containerColor = CyberMidnight
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = strings.hologramTitle,
                            tint = CyberCyan
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.hologramTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = CyberTextPrimary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = strings.closeReportBtn, tint = CyberTextSecondary)
                    }
                }
                Spacer(Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(CyberObsidian)
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(listOf(CyberCyan, CyberViolet, CyberEmerald)),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragEnd = {
                                    tiltX = 0f
                                    tiltY = 0f
                                }
                            ) { change, dragAmount ->
                                change.consume()
                                tiltY = (tiltY + dragAmount.x * 0.15f).coerceIn(-18f, 18f)
                                tiltX = (tiltX - dragAmount.y * 0.15f).coerceIn(-18f, 18f)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_cybersentry_seal),
                        contentDescription = strings.hologramTitle,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(195.dp)
                            .graphicsLayer {
                                rotationX = tiltX
                                rotationY = tiltY
                                cameraDistance = 12f * density
                            }
                    )
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val startX = size.width * shimmerOffset
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    CyberCyan.copy(alpha = 0.22f),
                                    CyberViolet.copy(alpha = 0.18f),
                                    Color.Transparent
                                ),
                                start = Offset(startX, 0f),
                                end = Offset(startX + 180f, size.height)
                            )
                        )
                    }
                }
                Text(
                    text = strings.hologramTiltHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                )

                Spacer(Modifier.height(14.dp))
                ReportMetricRow(if (isPl) "Urządzenie" else "Device", "${telemetry.manufacturer} ${telemetry.model}")
                ReportMetricRow(
                    if (isPl) "System & Oryginalność" else "OS & Integrity",
                    "${telemetry.osVersion} (${if (telemetry.originalSoftwarePassed) (if (isPl) "ZWERYFIKOWANY" else "VERIFIED") else (if (isPl) "OSTRZEŻENIE" else "WARNING")})"
                )
                ReportMetricRow(if (isPl) "Wskaźnik Zaufania" else "Trust Score", "$score / 100")
                ReportMetricRow(if (isPl) "Baza Sygnatur" else "Signatures DB", definitionVersion)
                ReportMetricRow(if (isPl) "Rotacyjny Kod Ochrony" else "Rotating Guard Code", protectionToken.code)
                ReportMetricRow(if (isPl) "Zablokowane Zagrożenia" else "Blocked Threats", "$blockedThreats")
                ReportMetricRow(if (isPl) "Pliki w Sejfie AES-256" else "AES-256 Vault Files", "$encryptedFilesCount")

                Spacer(Modifier.height(10.dp))
                Text(
                    text = strings.createdBySyncPower,
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberCyan,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                ) {
                    Text(strings.closeReportBtn, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ReportMetricRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = CyberTextSecondary)
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = CyberTextPrimary
        )
    }
}

@Composable
fun FlashAlarmOverlay(
    failedAttempts: Int,
    onDisarmWithEmergencyPin: (String) -> Boolean
) {
    val strings = LocalStrings.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val infinite = rememberInfiniteTransition(label = "flashAlarm")
    val bgColor by infinite.animateColor(
        initialValue = CyberCrimson,
        targetValue = Color.White,
        animationSpec = infiniteRepeatable(
            animation = tween(220, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flashColor"
    )
    var emergencyInput by remember { mutableStateOf("") }
    var wrongEmergency by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        CyberCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            borderColor = CyberCrimson,
            containerColor = CyberObsidian.copy(alpha = 0.96f)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = strings.alarmActiveTitle,
                    tint = CyberCrimson,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.alarmActiveTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CyberCrimson,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isPl) {
                        "Przekroczono limit $failedAttempts nieudanych prób odblokowania. Zdjęcie sprawcy zapisano w Galerii i wysłano alert e-mail."
                    } else {
                        "Exceeded $failedAttempts failed unlock attempts. Intruder photo saved to Gallery and email alert dispatched."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberTextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = emergencyInput,
                    onValueChange = {
                        emergencyInput = it
                        wrongEmergency = false
                    },
                    label = { Text(strings.emergencyPinHint) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CyberBorder,
                        focusedTextColor = CyberTextPrimary,
                        unfocusedTextColor = CyberTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("emergency_pin_disarm_input")
                )
                if (wrongEmergency) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = strings.invalidEmergencyPin,
                        color = CyberCrimson,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        if (!onDisarmWithEmergencyPin(emergencyInput)) {
                            wrongEmergency = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("disarm_alarm_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
                ) {
                    Icon(Icons.Filled.LockReset, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.unlockEmergencyPinBtn, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
