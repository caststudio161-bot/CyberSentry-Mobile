package com.example.ui.components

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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.BillingInvoice
import com.example.data.model.LiveLocationSnapshot
import com.example.data.model.NotificationCategory
import com.example.data.model.ProtectedDevice
import com.example.data.model.SecurityNotificationItem
import com.example.data.model.TerminalLogEntry
import com.example.data.model.TerminalTarget
import com.example.data.model.ThreatSeverity
import com.example.data.model.UpdateSuccessBannerData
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StatWidgetTile(
    title: String,
    value: String,
    subtitle: String,
    badge: String,
    accent: Color,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(accent.copy(alpha = 0.14f), CyberSurface)
                    )
                )
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    StatusPill(text = badge, color = accent)
                }
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = CyberTextPrimary,
                    maxLines = 1
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
fun FindMyRadarMap(
    selectedDevice: ProtectedDevice?,
    allDevices: List<ProtectedDevice>,
    liveLocation: LiveLocationSnapshot,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "findMyRadar")
    val sweepAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radarSweep"
    )

    val centerLat = if (liveLocation.trackingActive) liveLocation.latitude else (selectedDevice?.latitude ?: 0.0)
    val centerLon = if (liveLocation.trackingActive) liveLocation.longitude else (selectedDevice?.longitude ?: 0.0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.radialGradient(
                    listOf(CyberSurfaceHigh, CyberObsidian)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = minOf(cx, cy) * 0.86f

            // Concentric radar rings
            listOf(0.35f, 0.68f, 1.0f).forEach { factor ->
                drawCircle(
                    color = CyberCyan.copy(alpha = 0.25f),
                    radius = maxR * factor,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            // Crosshairs
            drawLine(CyberCyan.copy(alpha = 0.2f), Offset(cx - maxR, cy), Offset(cx + maxR, cy), 1.dp.toPx())
            drawLine(CyberCyan.copy(alpha = 0.2f), Offset(cx, cy - maxR), Offset(cx, cy + maxR), 1.dp.toPx())

            // Sweep beam
            val rad = Math.toRadians(sweepAngle.toDouble())
            val endX = cx + (cos(rad) * maxR).toFloat()
            val endY = cy + (sin(rad) * maxR).toFloat()
            drawLine(
                color = CyberEmerald.copy(alpha = 0.7f),
                start = Offset(cx, cy),
                end = Offset(endX, endY),
                strokeWidth = 2.dp.toPx()
            )

            // Plot device pins relative to center coordinates
            allDevices.forEachIndexed { index, dev ->
                val isTarget = dev.id == selectedDevice?.id
                val dLat = ((dev.latitude - centerLat) * 900.0).toFloat()
                val dLon = ((dev.longitude - centerLon) * 900.0).toFloat()
                val px = (cx + dLon + if (dLon == 0f && !isTarget) (index - 1) * 32f else 0f)
                    .coerceIn(cx - maxR * 0.85f, cx + maxR * 0.85f)
                val py = (cy - dLat + if (dLat == 0f && !isTarget) (index - 1) * 18f else 0f)
                    .coerceIn(cy - maxR * 0.85f, cy + maxR * 0.85f)
                val pinColor = when {
                    dev.remoteLockActive -> CyberCrimson
                    isTarget -> CyberEmerald
                    else -> CyberViolet
                }
                drawCircle(
                    color = pinColor.copy(alpha = 0.28f),
                    radius = if (isTarget) 14.dp.toPx() else 9.dp.toPx(),
                    center = Offset(px, py)
                )
                drawCircle(
                    color = pinColor,
                    radius = if (isTarget) 6.dp.toPx() else 4.dp.toPx(),
                    center = Offset(px, py)
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            StatusPill(
                text = if (liveLocation.trackingActive || selectedDevice?.liveTrackEnabled == true) {
                    "GPS LIVE"
                } else {
                    "LAST KNOWN"
                },
                color = if (liveLocation.trackingActive) CyberEmerald else CyberCyan
            )
        }

        Surface(
            color = CyberObsidian.copy(alpha = 0.82f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, CyberBorder),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
        ) {
            Text(
                text = String.format(
                    Locale.US,
                    "%.5f, %.5f • ±%.0fm (%s)",
                    centerLat,
                    centerLon,
                    liveLocation.accuracyMeters,
                    liveLocation.provider
                ),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = CyberCyan,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun RemoteLockOverlay(
    targetDeviceName: String,
    onUnlockWithPin: (String) -> Boolean
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    var pinInput by remember { mutableStateOf("") }
    var invalidPin by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberObsidian.copy(alpha = 0.97f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        CyberCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            borderColor = CyberCrimson,
            containerColor = CyberMidnight
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = CyberCrimson,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (isPl) "ZDALNA BLOKADA URZĄDZENIA" else "REMOTE DEVICE LOCKED",
                    style = MaterialTheme.typography.headlineSmall,
                    color = CyberCrimson,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isPl) {
                        "Urządzenie \"$targetDeviceName\" zostało zdalnie zablokowane przez Find My Phone. Wprowadź PIN lub Emergency PIN, aby odblokować."
                    } else {
                        "Device \"$targetDeviceName\" is locked remotely by CyberSentry Find My Phone. Enter your PIN or Emergency PIN to release."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberTextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        pinInput = it
                        invalidPin = false
                    },
                    label = { Text(if (isPl) "PIN / Emergency PIN" else "PIN / Emergency PIN") },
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
                        .testTag("remote_lock_pin_input")
                )
                if (invalidPin) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isPl) "Błędny PIN!" else "Invalid PIN!",
                        color = CyberCrimson,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        if (!onUnlockWithPin(pinInput)) {
                            invalidPin = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("release_remote_lock_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
                ) {
                    Icon(Icons.Filled.LockOpen, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isPl) "Odblokuj urządzenie" else "Release Lock", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun InvoicePreviewDialog(
    invoice: BillingInvoice,
    onExportPdf: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val issuedDate = invoice.createdAt?.toDate()?.let {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(it)
    } ?: SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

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
                        Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = CyberCyan)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = invoice.invoiceNumber,
                                style = MaterialTheme.typography.titleLarge,
                                color = CyberTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = issuedDate,
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTextSecondary
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = strings.cancelBtn, tint = CyberTextSecondary)
                    }
                }

                Spacer(Modifier.height(10.dp))
                Surface(
                    color = CyberObsidian,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CyberBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "CYBERSENTRY SOC v6.0 • SyncPower Dev&IT Solutions",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold
                        )
                        HorizontalDivider(color = CyberBorder.copy(alpha = 0.6f))
                        InvoiceLine(if (isPl) "Nabywca" else "Bill To", invoice.customerName.ifBlank { invoice.customerEmail })
                        InvoiceLine("E-mail", invoice.customerEmail)
                        InvoiceLine(if (isPl) "Adres" else "Address", invoice.customerAddress)
                        if (invoice.taxId.isNotBlank()) {
                            InvoiceLine("Tax ID / NIP", invoice.taxId)
                        }
                        HorizontalDivider(color = CyberBorder.copy(alpha = 0.6f))
                        InvoiceLine(if (isPl) "Pakiet" else "Plan", "${invoice.planTier} (${invoice.billingCycle})")
                        InvoiceLine(if (isPl) "Płatność" else "Payment", "${invoice.paymentEnum().displayName} • ${invoice.transactionRef}")
                        InvoiceLine(if (isPl) "Kwota Netto" else "Net Amount", String.format(Locale.US, "$%.2f", invoice.amountUsd))
                        InvoiceLine("VAT (23%)", String.format(Locale.US, "$%.2f", invoice.taxUsd))
                        InvoiceLine(
                            if (isPl) "SUMA BRUTTO" else "TOTAL PAID",
                            String.format(Locale.US, "$%.2f USD", invoice.totalUsd),
                            highlight = true
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onExportPdf,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("invoice_dialog_export_pdf_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.exportPdfShareBtn, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun InvoiceLine(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = CyberTextSecondary
        )
        Text(
            text = value,
            style = if (highlight) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelMedium,
            color = if (highlight) CyberEmerald else CyberTextPrimary,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
fun ProtectedByCyberSentryBadge(
    compact: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val infiniteTransition = rememberInfiniteTransition(label = "shield_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Surface(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .testTag("protected_by_cybersentry_badge"),
        shape = RoundedCornerShape(14.dp),
        color = CyberMidnight.copy(alpha = 0.92f),
        border = BorderStroke(1.2.dp, Brush.horizontalGradient(listOf(CyberEmerald, CyberCyan, CyberViolet)))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (compact) 10.dp else 14.dp, vertical = if (compact) 7.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(
                modifier = Modifier
                    .size(if (compact) 30.dp else 38.dp)
                    .graphicsLayer(
                        scaleX = pulseScale,
                        scaleY = pulseScale,
                        alpha = pulseAlpha
                    )
            ) {
                val w = size.width
                val h = size.height
                val shield = Path().apply {
                    moveTo(w * 0.5f, h * 0.06f)
                    lineTo(w * 0.90f, h * 0.22f)
                    lineTo(w * 0.84f, h * 0.64f)
                    lineTo(w * 0.50f, h * 0.94f)
                    lineTo(w * 0.16f, h * 0.64f)
                    lineTo(w * 0.10f, h * 0.22f)
                    close()
                }
                drawPath(
                    path = shield,
                    brush = Brush.verticalGradient(listOf(CyberEmerald.copy(alpha = 0.28f), CyberCyan.copy(alpha = 0.16f)))
                )
                drawPath(
                    path = shield,
                    brush = Brush.linearGradient(listOf(CyberEmerald, CyberCyan)),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
                // Check + network node motif inside shield
                val check = Path().apply {
                    moveTo(w * 0.32f, h * 0.50f)
                    lineTo(w * 0.46f, h * 0.64f)
                    lineTo(w * 0.70f, h * 0.36f)
                }
                drawPath(
                    path = check,
                    color = CyberEmerald,
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                )
                drawCircle(CyberCyan, radius = 2.2.dp.toPx(), center = Offset(w * 0.5f, h * 0.24f))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = strings.protectedByTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberEmerald,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                )
                Text(
                    text = strings.protectedBySubtitle,
                    style = if (compact) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleSmall,
                    color = CyberTextPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                if (!compact) {
                    Text(
                        text = strings.createdBySyncPower,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                }
            }
        }
    }
}

@Composable
fun UpdateSuccessDialog(
    banner: UpdateSuccessBannerData,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CyberCard(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 520.dp)
                .testTag("update_successful_dialog"),
            borderColor = CyberEmerald,
            containerColor = CyberMidnight
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(CyberEmerald.copy(alpha = 0.16f), CyberMidnight)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(CyberEmerald.copy(alpha = 0.20f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = strings.updateSuccessBigTitle,
                        tint = CyberEmerald,
                        modifier = Modifier.size(44.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = strings.updateSuccessBigTitle,
                    style = MaterialTheme.typography.displaySmall,
                    color = CyberEmerald,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = strings.updateSuccessBrandSubtitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CyberCyan,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                StatusPill(text = "${banner.version} • ${banner.timestampLabel}", color = CyberCyan)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = banner.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberTextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                ProtectedByCyberSentryBadge(compact = true)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("dismiss_update_successful_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isPl) "OK — Kontynuuj" else "OK — Continue", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun NotificationsCenterDialog(
    notifications: List<SecurityNotificationItem>,
    systemNotificationsEnabled: Boolean,
    onRequestEnableNotifications: () -> Unit,
    onMarkAllRead: () -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CyberCard(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 560.dp)
                .testTag("notifications_center_dialog"),
            borderColor = CyberCyan,
            containerColor = CyberMidnight
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = CyberCyan)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.notificationsCenterTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = CyberTextPrimary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = strings.cancelBtn, tint = CyberTextSecondary)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        text = if (systemNotificationsEnabled) "SYSTEM ALERTS ON" else "ENABLE SYSTEM ALERTS",
                        color = if (systemNotificationsEnabled) CyberEmerald else CyberAmber
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (!systemNotificationsEnabled) {
                            TextButton(onClick = onRequestEnableNotifications) {
                                Text(if (isPl) "Włącz" else "Enable", color = CyberCyan)
                            }
                        }
                        TextButton(onClick = onMarkAllRead) {
                            Icon(Icons.Filled.DoneAll, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.markAllReadBtn, color = CyberEmerald)
                        }
                        TextButton(onClick = onClearAll) {
                            Text(strings.clearAllBtn, color = CyberTextSecondary)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (notifications.isEmpty()) {
                    Text(
                        text = strings.notificationsCenterEmpty,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberTextSecondary,
                        modifier = Modifier.padding(vertical = 18.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(notifications, key = { it.id }) { n ->
                            val color = when {
                                n.category == NotificationCategory.THREAT || n.severity == ThreatSeverity.HIGH || n.severity == ThreatSeverity.CRITICAL -> CyberCrimson
                                n.category == NotificationCategory.SYSTEM_UPDATE -> CyberEmerald
                                n.category == NotificationCategory.TERMINAL || n.category == NotificationCategory.PC_TOOLS -> CyberViolet
                                else -> CyberCyan
                            }
                            Surface(
                                color = CyberObsidian.copy(alpha = if (n.unread) 0.9f else 0.55f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (n.unread) color.copy(alpha = 0.7f) else CyberBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = n.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = color,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${n.category.name} • ${n.timestampLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberTextSecondary
                                        )
                                    }
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = n.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberTextPrimary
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CyberTerminalCard(
    target: TerminalTarget,
    logs: List<TerminalLogEntry>,
    busy: Boolean,
    onSelectTarget: (TerminalTarget) -> Unit,
    onRunCommand: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    var commandInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) {
            listState.animateScrollToItem(logs.lastIndex)
        }
    }

    CyberCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cybersentry_terminal_card"),
        borderColor = CyberCyan,
        containerColor = CyberSurface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Terminal, contentDescription = null, tint = CyberEmerald)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(strings.terminalTitle, style = MaterialTheme.typography.titleLarge, color = CyberTextPrimary)
                    Text("SyncPower Dev&IT Solutions • CLI", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                }
            }
            StatusPill(
                text = if (busy) "EXEC..." else if (target == TerminalTarget.COMPUTER_PC) "PC MODE" else "PHONE MODE",
                color = if (busy) CyberAmber else CyberEmerald
            )
        }

        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = target == TerminalTarget.COMPUTER_PC,
                onClick = { onSelectTarget(TerminalTarget.COMPUTER_PC) },
                leadingIcon = { Icon(Icons.Filled.Computer, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text(strings.terminalTargetComputer) },
                modifier = Modifier.testTag("terminal_target_computer"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CyberCyan.copy(alpha = 0.22f),
                    selectedLabelColor = CyberCyan
                )
            )
            FilterChip(
                selected = target == TerminalTarget.MOBILE_PHONE,
                onClick = { onSelectTarget(TerminalTarget.MOBILE_PHONE) },
                leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text(strings.terminalTargetMobile) },
                modifier = Modifier.testTag("terminal_target_mobile"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CyberEmerald.copy(alpha = 0.22f),
                    selectedLabelColor = CyberEmerald
                )
            )
        }

        Spacer(Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            OutlinedButton(
                onClick = { onRunCommand("fix --computer") },
                enabled = !busy,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.testTag("terminal_quick_fix_computer")
            ) {
                Icon(Icons.Filled.Build, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(strings.terminalFixComputerBtn, style = MaterialTheme.typography.labelSmall, color = CyberCyan)
            }
            OutlinedButton(
                onClick = { onRunCommand("fix --mobile") },
                enabled = !busy,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.testTag("terminal_quick_fix_mobile")
            ) {
                Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(strings.terminalFixMobileBtn, style = MaterialTheme.typography.labelSmall, color = CyberEmerald)
            }
            OutlinedButton(
                onClick = { onRunCommand("scan --av --full") },
                enabled = !busy,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("scan --av", style = MaterialTheme.typography.labelSmall, color = CyberTextPrimary)
            }
            OutlinedButton(
                onClick = { onRunCommand("check-update") },
                enabled = !busy,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.testTag("terminal_quick_check_update")
            ) {
                Text("check-update", style = MaterialTheme.typography.labelSmall, color = CyberAmber)
            }
            OutlinedButton(
                onClick = { onRunCommand("pull-delta") },
                enabled = !busy,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.testTag("terminal_quick_pull_delta")
            ) {
                Text("pull-delta", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
            }
            OutlinedButton(
                onClick = { onRunCommand("admin-sync") },
                enabled = !busy,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.testTag("terminal_quick_admin_sync")
            ) {
                Text("admin-sync", style = MaterialTheme.typography.labelSmall, color = CyberEmerald)
            }
            OutlinedButton(
                onClick = { onRunCommand("net --ports") },
                enabled = !busy,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("net --ports", style = MaterialTheme.typography.labelSmall, color = CyberViolet)
            }
            OutlinedButton(
                onClick = { onRunCommand("update --db") },
                enabled = !busy,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("update --db", style = MaterialTheme.typography.labelSmall, color = CyberEmerald)
            }
        }

        Spacer(Modifier.height(8.dp))
        Surface(
            color = Color(0xFF04080F),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, CyberBorder),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 165.dp, max = 230.dp)
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                items(logs, key = { it.id }) { line ->
                    val lineColor = when {
                        line.isError -> CyberCrimson
                        line.isSuccess -> CyberEmerald
                        line.isCommand -> CyberCyan
                        else -> CyberTextPrimary
                    }
                    Text(
                        text = if (line.timestamp.isNotBlank()) "[${line.timestamp}] ${line.text}" else line.text,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily, fontSize = 11.5.sp),
                        color = lineColor
                    )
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
                value = commandInput,
                onValueChange = { commandInput = it },
                placeholder = { Text(strings.terminalInputHint, maxLines = 1) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily, color = CyberEmerald),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = CyberEmerald,
                    unfocusedTextColor = CyberEmerald
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("terminal_command_input")
            )
            Button(
                onClick = {
                    val toRun = commandInput.ifBlank { "diag --all" }
                    commandInput = ""
                    onRunCommand(toRun)
                },
                enabled = !busy,
                modifier = Modifier
                    .height(50.dp)
                    .testTag("terminal_execute_button"),
                colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = strings.terminalRunBtn, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(2.dp))
                Text(strings.terminalRunBtn, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CyberThreatRadarMapWidget(
    modifier: Modifier = Modifier
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val infiniteTransition = rememberInfiniteTransition(label = "radar_sweep")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep_angle"
    )

    CyberCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Radar, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isPl) "Interaktywna Mapa Radaru Zagrożeń (Live IP)" else "Interactive Threat Radar Map (Live IP)",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            StatusPill(text = "LIVE SOC RADAR", color = CyberEmerald)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (isPl) "Wizualizacja w czasie rzeczywistym zablokowanych połączeń złośliwych adresów IP i prób ataków DDoS/brute-force."
            else "Real-time visualization of blocked malicious IP connections and attempted DDoS/brute-force attacks.",
            style = MaterialTheme.typography.bodySmall,
            color = CyberTextSecondary
        )
        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CyberObsidian),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = minOf(size.width, size.height) * 0.42f

                drawCircle(color = CyberCyan.copy(alpha = 0.2f), radius = radius, center = center, style = Stroke(width = 1.dp.toPx()))
                drawCircle(color = CyberCyan.copy(alpha = 0.15f), radius = radius * 0.66f, center = center, style = Stroke(width = 1.dp.toPx()))
                drawCircle(color = CyberCyan.copy(alpha = 0.1f), radius = radius * 0.33f, center = center, style = Stroke(width = 1.dp.toPx()))

                drawLine(color = CyberCyan.copy(alpha = 0.2f), start = Offset(center.x - radius, center.y), end = Offset(center.x + radius, center.y), strokeWidth = 1.dp.toPx())
                drawLine(color = CyberCyan.copy(alpha = 0.15f), start = Offset(center.x, center.y - radius), end = Offset(center.x, center.y + radius), strokeWidth = 1.dp.toPx())

                val sweepRad = Math.toRadians(sweepAngle.toDouble())
                val beamEnd = Offset(
                    center.x + (radius * kotlin.math.cos(sweepRad)).toFloat(),
                    center.y + (radius * kotlin.math.sin(sweepRad)).toFloat()
                )
                drawLine(color = CyberEmerald.copy(alpha = 0.8f), start = center, end = beamEnd, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)

                val attackNodes = listOf(
                    Triple(0.3f, 0.4f, CyberCrimson),
                    Triple(-0.5f, -0.6f, CyberAmber),
                    Triple(0.7f, -0.2f, CyberCrimson),
                    Triple(-0.3f, 0.5f, CyberCyan),
                    Triple(0.2f, -0.7f, CyberCrimson)
                )
                attackNodes.forEach { (nx, ny, col) ->
                    val pos = Offset(center.x + nx * radius, center.y + ny * radius)
                    drawCircle(color = col, radius = 5.dp.toPx(), center = pos)
                    drawCircle(color = col.copy(alpha = 0.3f), radius = 10.dp.toPx(), center = pos, style = Stroke(width = 1.5.dp.toPx()))
                }

                drawCircle(color = CyberEmerald, radius = 6.dp.toPx(), center = center)
                drawCircle(color = CyberEmerald.copy(alpha = 0.4f), radius = 14.dp.toPx(), center = center, style = Stroke(width = 2.dp.toPx()))
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                StatusPill(text = "BLOCKED: 185.220.101.5 (Port 443)", color = CyberCrimson)
                Spacer(Modifier.height(2.dp))
                StatusPill(text = "NEUTRALIZED: 45.154.255.82 (Botnet)", color = CyberAmber)
            }
        }
    }
}


