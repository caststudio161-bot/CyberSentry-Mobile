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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.theme.BrandHudFontFamily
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
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Glowing holographic CyberSentry Shield Hero with live radar sweep, circuit lines,
 * centered status plaque, and primary RUN SYSTEM SCAN button (matches Mobile/Tablet/PC mockups).
 */
@Composable
fun CyberHologramShieldHero(
    statusLabel: String,
    shieldLabel: String,
    subtitle: String,
    isSecure: Boolean,
    scanInProgress: Boolean,
    scanProgress: Float,
    ctaText: String,
    onPrimaryAction: () -> Unit,
    modifier: Modifier = Modifier,
    compactHeight: Boolean = false
) {
    val accent = if (isSecure) CyberEmerald else CyberCrimson
    val infinite = rememberInfiniteTransition(label = "hero_shield")
    val sweepAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.84f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = CyberObsidian,
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.45f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            CyberCyan.copy(alpha = 0.16f),
                            CyberSurface.copy(alpha = 0.92f),
                            CyberObsidian
                        )
                    )
                )
        ) {
            // Holographic HUD Circuit & Radar Background
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compactHeight) 220.dp else 270.dp)
            ) {
                val cx = size.width * 0.5f
                val cy = size.height * 0.42f
                val maxR = size.minDimension * 0.42f

                // Left & right circuit trace lines
                val traceAlpha = 0.22f
                val yOffsets = listOf(-0.24f, 0f, 0.24f)
                yOffsets.forEach { frac ->
                    val y = cy + maxR * frac
                    drawLine(
                        color = CyberCyan.copy(alpha = traceAlpha),
                        start = Offset(14.dp.toPx(), y),
                        end = Offset(cx - maxR * 0.9f, y),
                        strokeWidth = 1.2.dp.toPx()
                    )
                    drawCircle(
                        color = CyberCyan.copy(alpha = 0.55f),
                        radius = 2.6.dp.toPx(),
                        center = Offset(14.dp.toPx(), y)
                    )
                    drawLine(
                        color = CyberCyan.copy(alpha = traceAlpha),
                        start = Offset(cx + maxR * 0.9f, y),
                        end = Offset(size.width - 14.dp.toPx(), y),
                        strokeWidth = 1.2.dp.toPx()
                    )
                    drawCircle(
                        color = CyberCyan.copy(alpha = 0.55f),
                        radius = 2.6.dp.toPx(),
                        center = Offset(size.width - 14.dp.toPx(), y)
                    )
                }

                // Concentric HUD rings
                listOf(1.0f, 0.78f, 0.54f).forEachIndexed { i, factor ->
                    drawCircle(
                        color = CyberCyan.copy(alpha = if (i == 0) 0.22f else 0.32f),
                        radius = maxR * factor,
                        center = Offset(cx, cy),
                        style = Stroke(
                            width = if (i == 1) 1.5.dp.toPx() else 1.dp.toPx(),
                            pathEffect = if (i == 0) PathEffect.dashPathEffect(floatArrayOf(10f, 8f)) else null
                        )
                    )
                }

                // Rotating sweep arc
                rotate(degrees = sweepAngle, pivot = Offset(cx, cy)) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            0.0f to Color.Transparent,
                            0.72f to Color.Transparent,
                            0.94f to CyberCyan.copy(alpha = 0.26f),
                            1.0f to CyberCyan.copy(alpha = 0.72f),
                            center = Offset(cx, cy)
                        ),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = true,
                        topLeft = Offset(cx - maxR * 0.88f, cy - maxR * 0.88f),
                        size = Size(maxR * 1.76f, maxR * 1.76f)
                    )
                }

                // Crosshairs
                drawLine(
                    color = CyberCyan.copy(alpha = 0.24f),
                    start = Offset(cx - maxR * 1.05f, cy),
                    end = Offset(cx + maxR * 1.05f, cy),
                    strokeWidth = 1.dp.toPx()
                )
                drawLine(
                    color = CyberCyan.copy(alpha = 0.24f),
                    start = Offset(cx, cy - maxR * 1.05f),
                    end = Offset(cx, cy + maxR * 1.05f),
                    strokeWidth = 1.dp.toPx()
                )

                // Vector Glowing Holographic Shield
                val sw = maxR * 0.86f
                val sh = maxR * 1.02f
                val shieldPath = Path().apply {
                    moveTo(cx, cy - sh * 0.55f)
                    lineTo(cx + sw * 0.54f, cy - sh * 0.30f)
                    lineTo(cx + sw * 0.48f, cy + sh * 0.16f)
                    quadraticTo(cx + sw * 0.32f, cy + sh * 0.45f, cx, cy + sh * 0.58f)
                    quadraticTo(cx - sw * 0.32f, cy + sh * 0.45f, cx - sw * 0.48f, cy + sh * 0.16f)
                    lineTo(cx - sw * 0.54f, cy - sh * 0.30f)
                    close()
                }
                drawPath(
                    path = shieldPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            CyberCyan.copy(alpha = 0.36f * pulse),
                            CyberSurfaceHigh.copy(alpha = 0.55f),
                            accent.copy(alpha = 0.24f)
                        ),
                        startY = cy - sh * 0.55f,
                        endY = cy + sh * 0.58f
                    )
                )
                drawPath(
                    path = shieldPath,
                    color = CyberCyan.copy(alpha = 0.92f),
                    style = Stroke(width = 2.4.dp.toPx(), join = StrokeJoin.Round)
                )
                // Inner shield core ring
                drawCircle(
                    color = CyberCyan.copy(alpha = 0.55f * pulse),
                    radius = sw * 0.22f,
                    center = Offset(cx, cy - sh * 0.02f),
                    style = Stroke(width = 1.6.dp.toPx())
                )
                drawCircle(
                    color = CyberTextPrimary.copy(alpha = 0.95f),
                    radius = 4.dp.toPx(),
                    center = Offset(cx, cy - sh * 0.02f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(if (compactHeight) 110.dp else 148.dp))

                // Centered Glowing Status Plaque (SYSTEM STATUS: SECURE / THREAT SHIELD: ACTIVE)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CyberMidnight.copy(alpha = 0.90f),
                    border = BorderStroke(1.2.dp, accent.copy(alpha = 0.78f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = DisplayFontFamily,
                                letterSpacing = 1.2.sp
                            ),
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = shieldLabel,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = BrandHudFontFamily,
                                fontSize = 15.sp,
                                letterSpacing = 1.1.sp
                            ),
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (scanInProgress) {
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { scanProgress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = CyberCyan,
                        trackColor = CyberSurfaceHigh
                    )
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = onPrimaryAction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberCyan,
                        contentColor = CyberObsidian
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.82f)
                        .height(48.dp)
                        .testTag("hud_run_system_scan_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Radar,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = ctaText,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = DisplayFontFamily,
                            fontSize = 15.sp,
                            letterSpacing = 1.0.sp
                        ),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

/**
 * Interactive rotating Live Network Radar widget (matches PC Console & Tablet Scanner mockups).
 */
@Composable
fun CyberLiveNetworkRadar(
    activeLabel: String,
    isSecure: Boolean = true,
    sizeDp: Dp = 176.dp,
    modifier: Modifier = Modifier
) {
    val accent = if (isSecure) CyberEmerald else CyberCrimson
    val infinite = rememberInfiniteTransition(label = "radar_sweep")
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_angle"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier.size(sizeDp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = size.minDimension * 0.46f

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CyberCyan.copy(alpha = 0.16f), CyberObsidian),
                        center = Offset(cx, cy),
                        radius = r
                    ),
                    radius = r,
                    center = Offset(cx, cy)
                )

                listOf(1f, 0.72f, 0.44f).forEach { f ->
                    drawCircle(
                        color = CyberCyan.copy(alpha = 0.28f),
                        radius = r * f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
                drawLine(CyberCyan.copy(alpha = 0.2f), Offset(cx - r, cy), Offset(cx + r, cy), 1.dp.toPx())
                drawLine(CyberCyan.copy(alpha = 0.2f), Offset(cx, cy - r), Offset(cx, cy + r), 1.dp.toPx())

                rotate(degrees = angle, pivot = Offset(cx, cy)) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            0.0f to Color.Transparent,
                            0.74f to Color.Transparent,
                            0.95f to accent.copy(alpha = 0.32f),
                            1.0f to CyberCyan.copy(alpha = 0.90f),
                            center = Offset(cx, cy)
                        ),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = true,
                        topLeft = Offset(cx - r, cy - r),
                        size = Size(r * 2f, r * 2f)
                    )
                }

                // Pulsing detected nodes around perimeter
                val nodes = listOf(35.0 to 0.68f, 155.0 to 0.56f, 240.0 to 0.78f, 310.0 to 0.62f)
                nodes.forEach { (deg, dist) ->
                    val rad = deg * PI / 180.0
                    val nx = cx + (cos(rad) * r * dist).toFloat()
                    val ny = cy + (sin(rad) * r * dist).toFloat()
                    drawCircle(color = accent.copy(alpha = 0.35f), radius = 6.dp.toPx(), center = Offset(nx, ny))
                    drawCircle(color = accent, radius = 2.6.dp.toPx(), center = Offset(nx, ny))
                }
            }
            Surface(
                shape = CircleShape,
                color = CyberMidnight.copy(alpha = 0.85f),
                border = BorderStroke(1.2.dp, CyberCyan.copy(alpha = 0.8f)),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
        StatusPill(text = activeLabel, color = accent)
    }
}

/**
 * Encrypted VPN Tunnel & Global Network Routing Map (matches Tablet & Desktop SOC mockups).
 */
@Composable
fun CyberEncryptedTunnelWorldMap(
    vpnConnected: Boolean,
    activeLocation: String,
    protocolLabel: String,
    virtualIp: String,
    pingMs: Int,
    throughputLabel: String,
    modifier: Modifier = Modifier,
    mapHeight: Dp = 190.dp
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val infinite = rememberInfiniteTransition(label = "vpn_arc")
    val dotPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "packet_dot"
    )
    val routeColor = if (vpnConnected) CyberEmerald else CyberCyan

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(mapHeight)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(CyberObsidian, CyberMidnight, CyberObsidian)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Tactical lat/long grid
            for (i in 1..4) {
                val y = h * i / 5f
                drawLine(CyberBorder.copy(alpha = 0.22f), Offset(0f, y), Offset(w, y), 1.dp.toPx())
            }
            for (i in 1..6) {
                val x = w * i / 7f
                drawLine(CyberBorder.copy(alpha = 0.18f), Offset(x, 0f), Offset(x, h), 1.dp.toPx())
            }

            // Stylized vector continent silhouettes (Americas, Europe/Africa, Asia/Oceania)
            val landFill = CyberSurfaceHigh.copy(alpha = 0.65f)
            val landStroke = CyberCyan.copy(alpha = 0.22f)

            val northAmerica = Path().apply {
                moveTo(w * 0.08f, h * 0.26f)
                lineTo(w * 0.27f, h * 0.22f)
                lineTo(w * 0.32f, h * 0.42f)
                lineTo(w * 0.22f, h * 0.54f)
                lineTo(w * 0.12f, h * 0.45f)
                close()
            }
            val southAmerica = Path().apply {
                moveTo(w * 0.24f, h * 0.58f)
                lineTo(w * 0.34f, h * 0.63f)
                lineTo(w * 0.30f, h * 0.88f)
                lineTo(w * 0.23f, h * 0.78f)
                close()
            }
            val europeAfrica = Path().apply {
                moveTo(w * 0.44f, h * 0.20f)
                lineTo(w * 0.58f, h * 0.22f)
                lineTo(w * 0.60f, h * 0.46f)
                lineTo(w * 0.55f, h * 0.78f)
                lineTo(w * 0.46f, h * 0.72f)
                lineTo(w * 0.42f, h * 0.42f)
                close()
            }
            val asiaOceania = Path().apply {
                moveTo(w * 0.60f, h * 0.22f)
                lineTo(w * 0.88f, h * 0.26f)
                lineTo(w * 0.90f, h * 0.54f)
                lineTo(w * 0.76f, h * 0.60f)
                lineTo(w * 0.62f, h * 0.48f)
                close()
            }
            val australia = Path().apply {
                moveTo(w * 0.78f, h * 0.68f)
                lineTo(w * 0.90f, h * 0.70f)
                lineTo(w * 0.88f, h * 0.84f)
                lineTo(w * 0.77f, h * 0.81f)
                close()
            }

            listOf(northAmerica, southAmerica, europeAfrica, asiaOceania, australia).forEach { continent ->
                drawPath(continent, color = landFill)
                drawPath(continent, color = landStroke, style = Stroke(width = 1.dp.toPx()))
            }

            // Encrypted tunnel routing nodes
            val localNode = Offset(w * 0.22f, h * 0.44f)
            val amsNode = Offset(w * 0.49f, h * 0.34f)
            val fraNode = Offset(w * 0.54f, h * 0.39f)
            val tokyoNode = Offset(w * 0.82f, h * 0.43f)

            // Curved glowing Bezier tunnel paths
            val arc1 = Path().apply {
                moveTo(localNode.x, localNode.y)
                quadraticTo(w * 0.36f, h * 0.16f, amsNode.x, amsNode.y)
            }
            val arc2 = Path().apply {
                moveTo(amsNode.x, amsNode.y)
                quadraticTo(w * 0.68f, h * 0.18f, tokyoNode.x, tokyoNode.y)
            }
            val arc3 = Path().apply {
                moveTo(localNode.x, localNode.y)
                quadraticTo(w * 0.52f, h * 0.72f, tokyoNode.x, tokyoNode.y)
            }

            drawPath(arc1, color = CyberCyan.copy(alpha = 0.82f), style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
            drawPath(arc2, color = routeColor.copy(alpha = 0.85f), style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
            drawPath(
                arc3,
                color = CyberCyan.copy(alpha = 0.35f),
                style = Stroke(width = 1.3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)))
            )

            // Traveling encrypted packet pulse along arc1
            val t = dotPhase
            val px = (1 - t) * (1 - t) * localNode.x + 2 * (1 - t) * t * (w * 0.36f) + t * t * amsNode.x
            val py = (1 - t) * (1 - t) * localNode.y + 2 * (1 - t) * t * (h * 0.16f) + t * t * amsNode.y
            drawCircle(color = CyberTextPrimary, radius = 3.2.dp.toPx(), center = Offset(px, py))

            // Node glows
            listOf(localNode to CyberCyan, amsNode to CyberEmerald, fraNode to CyberCyan, tokyoNode to CyberCyan).forEach { (pt, clr) ->
                drawCircle(color = clr.copy(alpha = 0.25f), radius = 10.dp.toPx(), center = pt)
                drawCircle(color = clr, radius = 4.dp.toPx(), center = pt)
            }
        }

        // Top-Left HUD Overlay Pill (Protocol, Masked IP, Ping & Bandwidth)
        Surface(
            color = CyberMidnight.copy(alpha = 0.86f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, CyberBorder.copy(alpha = 0.8f)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = protocolLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "IP: $virtualIp [Masked] • $activeLocation",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Ping: ${pingMs}ms • $throughputLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberEmerald
                )
            }
        }

        // Bottom-Right Tunnel Status Pill
        Surface(
            color = CyberMidnight.copy(alpha = 0.90f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, if (vpnConnected) CyberEmerald else CyberAmber),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp)
        ) {
            Text(
                text = if (vpnConnected) {
                    if (isPl) "TUNEL: AKTYWNY I SZYFROWANY" else "TUNNEL: ACTIVE & ENCRYPTED"
                } else {
                    if (isPl) "TUNEL: GOTOWY DO POŁĄCZENIA" else "TUNNEL: STANDBY"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (vpnConnected) CyberEmerald else CyberAmber,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}

/**
 * Dual glowing waveform graph (Inbound cyan + Outbound/Mitigated emerald) matching Screenshots #3, #5, #6.
 */
@Composable
fun CyberDualWaveformChart(
    modifier: Modifier = Modifier,
    height: Dp = 96.dp
) {
    val infinite = rememberInfiniteTransition(label = "wave_pulse")
    val glow by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave_glow"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val w = size.width
        val h = size.height
        for (i in 0..3) {
            val y = h * i / 3f
            drawLine(CyberBorder.copy(alpha = 0.25f), Offset(0f, y), Offset(w, y), 1.dp.toPx())
        }

        val inbound = listOf(0.68f, 0.50f, 0.62f, 0.32f, 0.56f, 0.24f, 0.44f, 0.18f)
        val outbound = listOf(0.84f, 0.72f, 0.78f, 0.64f, 0.76f, 0.58f, 0.66f, 0.50f)

        fun buildSmoothPaths(pts: List<Float>): Pair<Path, Path> {
            val line = Path()
            val fill = Path()
            val step = w / (pts.size - 1)
            pts.forEachIndexed { i, r ->
                val x = i * step
                val y = h * r
                if (i == 0) {
                    line.moveTo(x, y)
                    fill.moveTo(x, h)
                    fill.lineTo(x, y)
                } else {
                    val prevX = (i - 1) * step
                    val prevY = h * pts[i - 1]
                    val midX = (prevX + x) / 2f
                    line.cubicTo(midX, prevY, midX, y, x, y)
                    fill.cubicTo(midX, prevY, midX, y, x, y)
                }
                if (i == pts.lastIndex) {
                    fill.lineTo(x, h)
                    fill.close()
                }
            }
            return line to fill
        }

        val (inLine, inFill) = buildSmoothPaths(inbound)
        val (outLine, outFill) = buildSmoothPaths(outbound)

        drawPath(inFill, Brush.verticalGradient(listOf(CyberCyan.copy(alpha = 0.26f), Color.Transparent)))
        drawPath(inLine, CyberCyan, style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))

        drawPath(outFill, Brush.verticalGradient(listOf(CyberEmerald.copy(alpha = 0.20f), Color.Transparent)))
        drawPath(outLine, CyberEmerald, style = Stroke(width = 2.0.dp.toPx(), cap = StrokeCap.Round))

        drawCircle(CyberCyan, radius = 4.5.dp.toPx() * glow, center = Offset(w, h * inbound.last()))
        drawCircle(CyberEmerald, radius = 4.0.dp.toPx() * glow, center = Offset(w, h * outbound.last()))
    }
}

/**
 * Horizontal glowing protocol distribution bars matching Desktop & Tablet Firewall Analytics mockups.
 */
@Composable
fun CyberProtocolTrafficBreakdown(
    modifier: Modifier = Modifier
) {
    val rows = listOf(
        Triple("HTTPS / TLS 1.3", 0.84f, CyberCyan),
        Triple("VPN Tunnel (WireGuard)", 0.12f, CyberEmerald),
        Triple("DNSSEC / DoT", 0.03f, CyberCyan),
        Triple("Encrypted UDP / Other", 0.01f, CyberAmber)
    )
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rows.forEach { (label, frac, color) ->
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(label, style = MaterialTheme.typography.labelSmall, color = CyberTextPrimary)
                    Text(
                        "${(frac * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = color,
                        fontWeight = FontWeight.Bold
                    )
                }
                LinearProgressIndicator(
                    progress = { frac.coerceAtLeast(0.03f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = color,
                    trackColor = CyberObsidian
                )
            }
        }
    }
}

/**
 * Circular gradient Security Audit / Identity Score gauge matching Tablet mockups (#1 & #5).
 */
@Composable
fun CyberAuditScoreRing(
    score: Int,
    sizeDp: Dp = 112.dp,
    modifier: Modifier = Modifier
) {
    val clamped = score.coerceIn(0, 100)
    val accent = if (clamped >= 80) CyberEmerald else CyberAmber
    Box(
        modifier = modifier.size(sizeDp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 9.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = CyberObsidian,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(CyberCyan, accent, CyberCyan)),
                startAngle = -90f,
                sweepAngle = (clamped / 100f) * 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Filled.VerifiedUser,
                contentDescription = null,
                tint = CyberCyan,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = "$clamped%",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                color = CyberTextPrimary,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
