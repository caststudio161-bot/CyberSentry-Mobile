package com.example.ui.components

import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.os.Build
import android.widget.ImageView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.theme.BrandHudFontFamily
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberPreloaderBg
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay

@Composable
fun PreloaderSplashOverlay(
    onFinished: () -> Unit
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    var fadingOut by remember { mutableStateOf(false) }
    var progressTarget by remember { mutableFloatStateOf(0.08f) }
    var stageIndex by remember { mutableIntStateOf(0) }

    val overlayAlpha by animateFloatAsState(
        targetValue = if (fadingOut) 0f else 1f,
        animationSpec = tween(durationMillis = 360),
        label = "preloader_fade_out"
    )
    val smoothProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "preloader_progress"
    )
    val pulseTransition = rememberInfiniteTransition(label = "preloader_pulse")
    val glowAlpha by pulseTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "preloader_glow"
    )

    val stageLabels = remember(isPl) {
        if (isPl) {
            listOf(
                "INICJALIZACJA SILNIKA SOC AES-256...",
                "USTANAWIANIE SZYFROWANEGO TUNELU VPN...",
                "TARCZA ZAGROŻEŃ I SEJF GOTOWE"
            )
        } else {
            listOf(
                "INITIALIZING AES-256 SOC ENGINE...",
                "ESTABLISHING ENCRYPTED VPN TUNNEL...",
                "THREAT SHIELD & VAULT READY"
            )
        }
    }

    // Match the 3000ms animated CyberSentry shield sequence with crisp stepped telemetry captions
    LaunchedEffect(Unit) {
        progressTarget = 0.36f
        stageIndex = 0
        delay(950L)
        progressTarget = 0.74f
        stageIndex = 1
        delay(1050L)
        progressTarget = 1.0f
        stageIndex = 2
        delay(1000L)
        fadingOut = true
        delay(360L)
        onFinished()
    }

    val canvasColorArgb = remember { CyberPreloaderBg.toArgb() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(overlayAlpha)
            .background(
                Brush.verticalGradient(
                    colors = listOf(CyberPreloaderBg, CyberPreloaderBg, CyberObsidian)
                )
            )
            .testTag("cybersentry_preloader_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Subtle ambient HUD grid backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 42.dp.toPx()
            val gridColor = CyberCyan.copy(alpha = 0.045f)
            var x = 0f
            while (x < size.width) {
                drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += step
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.Center
        ) {
            val isWideLayout = maxWidth > maxHeight
            val mediaModifier = if (isWideLayout) {
                Modifier
                    .fillMaxHeight()
                    .aspectRatio(9f / 16f, matchHeightConstraintsFirst = true)
            } else {
                Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp)
            }

            // Center animated glowing CyberSentry circuit shield GIF
            Box(
                modifier = mediaModifier,
                contentAlignment = Alignment.Center
            ) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    AndroidView(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("cybersentry_preloader_gif"),
                        factory = { ctx ->
                            ImageView(ctx).apply {
                                contentDescription = "CyberSentry Loading"
                                scaleType = ImageView.ScaleType.FIT_CENTER
                                adjustViewBounds = true
                                setBackgroundColor(canvasColorArgb)
                                runCatching {
                                    val source = ImageDecoder.createSource(ctx.resources, R.raw.cybersentry_preloader)
                                    val drawable = ImageDecoder.decodeDrawable(source)
                                    setImageDrawable(drawable)
                                    (drawable as? AnimatedImageDrawable)?.apply {
                                        repeatCount = 0
                                        start()
                                    }
                                }.onFailure {
                                    setImageResource(R.drawable.cybersentry_logo)
                                }
                            }
                        },
                        onRelease = { imageView ->
                            (imageView.drawable as? AnimatedImageDrawable)?.stop()
                            imageView.setImageDrawable(null)
                        }
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.cybersentry_logo),
                        contentDescription = "CyberSentry Loading",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(210.dp)
                    )
                }

                // Soft bottom scrim covering the lower rasterized text band of the GIF so native typography is razor-sharp
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .fillMaxHeight(0.38f)
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.Transparent,
                                    0.22f to CyberPreloaderBg.copy(alpha = 0.94f),
                                    0.42f to CyberPreloaderBg,
                                    1.0f to CyberPreloaderBg
                                )
                            )
                        )
                )
            }

            // Crisp native top HUD brand wordmark
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = if (isWideLayout) 16.dp else 30.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "CYBERSENTRY",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = BrandHudFontFamily,
                        fontSize = if (isWideLayout) 22.sp else 25.sp,
                        letterSpacing = 3.2.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = CyberTextPrimary,
                    textAlign = TextAlign.Center
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(CyberEmerald.copy(alpha = 0.5f + glowAlpha * 0.5f))
                    )
                    Text(
                        text = "SECURITY & NETWORK // SOC v6.0",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            letterSpacing = 1.4.sp
                        ),
                        color = CyberCyan,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Crisp native bottom progress bar, dynamic status text, and SyncPower badge
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .padding(horizontal = 28.dp, vertical = if (isWideLayout) 18.dp else 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // High-contrast glowing HUD progress track
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(CyberMidnight.copy(alpha = 0.92f))
                        .border(1.dp, CyberCyan.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(smoothProgress.coerceIn(0.05f, 1f))
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        CyberCyan.copy(alpha = 0.85f),
                                        CyberCyan,
                                        CyberEmerald
                                    )
                                )
                            )
                    )
                }

                // Crisp animated telemetry stage caption + percentage
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedContent(
                        targetState = stageLabels[stageIndex.coerceIn(0, stageLabels.lastIndex)],
                        transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
                        label = "preloader_stage_caption",
                        modifier = Modifier.weight(1f)
                    ) { label ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = DisplayFontFamily,
                                fontSize = 14.sp,
                                letterSpacing = 1.1.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (stageIndex == 2) CyberEmerald else CyberTextPrimary,
                            maxLines = 1
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${(smoothProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = MonoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = CyberCyan
                    )
                }

                // Crisp "Powered by SyncPower" tactical pill
                Surface(
                    color = CyberMidnight.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CyberBorder.copy(alpha = 0.85f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "POWERED BY SYNCPOWER DEV&IT SOLUTIONS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                fontSize = 10.sp,
                                letterSpacing = 1.0.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = CyberTextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppPinLockOverlay(
    onVerifyPin: (String) -> Boolean
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    var pinInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberObsidian)
            .padding(24.dp)
            .testTag("app_pin_lock_overlay"),
        contentAlignment = Alignment.Center
    ) {
        CyberCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            borderColor = CyberCyan,
            containerColor = CyberMidnight
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = CyberCyan,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = if (isPl) "BLOKADA PIN CYBERSENTRY" else "CYBERSENTRY PIN LOCK",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = BrandHudFontFamily,
                        letterSpacing = 1.4.sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = CyberTextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isPl) {
                        "Wprowadź ustawiony kod PIN dostępu, aby odblokować aplikację."
                    } else {
                        "Enter your configured app access PIN to unlock CyberSentry."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary,
                    textAlign = TextAlign.Center
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        pinInput = it.filter { ch -> ch.isDigit() }.take(8)
                        errorMsg = false
                    },
                    label = { Text(if (isPl) "Kod PIN dostępu" else "Access PIN") },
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
                        .testTag("app_pin_unlock_input")
                )
                if (errorMsg) {
                    Text(
                        text = if (isPl) "Nieprawidłowy kod PIN" else "Invalid access PIN",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberCrimson
                    )
                }
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = {
                        if (!onVerifyPin(pinInput)) {
                            errorMsg = true
                            pinInput = ""
                        }
                    },
                    enabled = pinInput.length >= 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("app_pin_unlock_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
                ) {
                    Text(
                        text = if (isPl) "Odblokuj aplikację" else "Unlock App",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = DisplayFontFamily,
                            letterSpacing = 0.8.sp
                        ),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
