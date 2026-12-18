package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.ClosedCaptionOff
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import kotlinx.coroutines.delay

private fun Context.findHostActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

/**
 * Edge-to-edge Fullscreen HD TV Broadcast Player Dialog.
 * Shares the live ExoPlayer instance smoothly without restarting the stream,
 * displays AI-generated & translated closed captions, supports landscape rotation,
 * aspect fit/zoom toggle, and clean broadcaster lower-thirds with ZERO native timeline bar.
 */
@OptIn(UnstableApi::class)
@Composable
fun CyberSentryTvFullscreenDialog(
    exoPlayer: ExoPlayer,
    currentProgram: BroadcastProgram,
    nextProgram: BroadcastProgram,
    studioClock: String,
    liveSlotRangeLabel: String,
    activeTicker: String,
    isMuted: Boolean,
    isBuffering: Boolean,
    showStationBumper: Boolean,
    bumperCountdownSec: Int,
    canvaBackdropBitmap: Bitmap?,
    activeSlideBitmap: Bitmap?,
    slideRemainingSec: Int,
    liveThemeIndex: Int,
    livePromoTime: String,
    livePromoTitle: String,
    subtitlePreference: TvSubtitleLanguage,
    subtitleState: TvSubtitleUiState,
    activeCaptionText: String?,
    isPl: Boolean,
    onSelectSubtitleLanguage: (TvSubtitleLanguage) -> Unit,
    onRegenerateSubtitles: () -> Unit,
    onToggleMute: () -> Unit,
    onNextProgram: () -> Unit,
    onExitFullscreen: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findHostActivity() }
    var landscapeMode by remember { mutableStateOf(true) }
    var fillZoomMode by remember { mutableStateOf(false) }
    var showControlsHud by remember { mutableStateOf(true) }
    var hudPing by remember { mutableStateOf(0) }
    var showCcMenu by remember { mutableStateOf(false) }

    DisposableEffect(activity, landscapeMode) {
        activity?.requestedOrientation = if (landscapeMode) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    LaunchedEffect(showControlsHud, hudPing, showCcMenu) {
        if (showControlsHud && !showCcMenu) {
            delay(4500L)
            showControlsHud = false
        }
    }

    Dialog(
        onDismissRequest = onExitFullscreen,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    showControlsHud = !showControlsHud
                    hudPing++
                }
                .testTag("cybersentry_tv_fullscreen_container")
        ) {
            if (currentProgram.isCanvaImageSlide && !showStationBumper) {
                CanvaSlideBroadcastOverlay(
                    program = currentProgram,
                    slideBitmap = activeSlideBitmap,
                    remainingSeconds = slideRemainingSec,
                    themeIndex = liveThemeIndex,
                    isPl = isPl
                )
            } else {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            player = exoPlayer
                            useController = false
                            resizeMode = if (fillZoomMode) {
                                AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                            } else {
                                AspectRatioFrameLayout.RESIZE_MODE_FIT
                            }
                            setShutterBackgroundColor(android.graphics.Color.BLACK)
                            keepScreenOn = true
                        }
                    },
                    update = { view ->
                        if (view.player !== exoPlayer) {
                            view.player = exoPlayer
                        }
                        view.resizeMode = if (fillZoomMode) {
                            AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        } else {
                            AspectRatioFrameLayout.RESIZE_MODE_FIT
                        }
                    },
                    onRelease = { view ->
                        view.player = null
                    }
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
            ) {
                val (badgeLabel, badgeColor) = when (currentProgram.slotKind) {
                    BroadcastSlotKind.STATION_INTRO -> (if (isPl) "INTRO STACJI" else "STATION INTRO") to CyberCyan
                    BroadcastSlotKind.COMMERCIAL_AD -> (if (isPl) "REKLAMA • SPOT" else "COMMERCIAL AD") to CyberAmber
                    BroadcastSlotKind.CANVA_BUMPER_SLIDE -> (if (isPl) "ZAPOWIEDŹ" else "PROMO") to CyberEmerald
                    BroadcastSlotKind.CUSTOM_STUDIO_VIDEO -> "STUDIO HD" to CyberEmerald
                    BroadcastSlotKind.SCHEDULED_PROGRAM -> "LIVE HD" to CyberCrimson
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(color = badgeColor, shape = RoundedCornerShape(4.dp)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (badgeColor == CyberCrimson) Color.White else CyberObsidian)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = badgeLabel,
                                color = if (badgeColor == CyberCrimson) Color.White else CyberObsidian,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Surface(
                        color = Color.Black.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "$studioClock • $liveSlotRangeLabel • ${currentProgram.category.channelCode}",
                            color = CyberCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Surface(
                    color = Color.White.copy(alpha = 0.90f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, CyberCyan),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_cybersentry_tv_logo),
                        contentDescription = "CyberSentry TV Watermark",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(42.dp)
                            .padding(3.dp)
                    )
                }

                // Live Closed Captions / AI Subtitles positioned cleanly above HUD
                if (!showStationBumper && !currentProgram.isCanvaImageSlide) {
                    TvSubtitleOverlayBar(
                        subtitleState = subtitleState,
                        activeCaptionText = activeCaptionText,
                        isFullscreen = true,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = if (showControlsHud) 96.dp else 20.dp)
                    )
                }

                if (isBuffering && !currentProgram.isCanvaImageSlide && !showStationBumper) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .background(Color.Black.copy(alpha = 0.72f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = CyberCyan,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (isPl) "Strumieniowanie HD CyberSentry TV..." else "Streaming CyberSentry TV HD...",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberTextPrimary
                        )
                    }
                }

                AnimatedVisibility(
                    visible = showControlsHud && !showStationBumper,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.90f))
                                )
                            )
                            .padding(top = 18.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(color = CyberCyan, shape = RoundedCornerShape(4.dp)) {
                                    Text(
                                        text = if (isPl) "TERAZ OGLĄDASZ" else "NOW WATCHING",
                                        color = CyberObsidian,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = currentProgram.nowWatchingTitle,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box {
                                    val ccOn = subtitleState is TvSubtitleUiState.Active || subtitleState is TvSubtitleUiState.Loading
                                    IconButton(
                                        onClick = {
                                            showCcMenu = true
                                            hudPing++
                                        },
                                        modifier = Modifier.testTag("tv_fullscreen_cc_button")
                                    ) {
                                        Icon(
                                            imageVector = if (ccOn) Icons.Filled.ClosedCaption else Icons.Filled.ClosedCaptionOff,
                                            contentDescription = if (isPl) "Napisy AI" else "AI Subtitles",
                                            tint = if (ccOn) CyberEmerald else Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = showCcMenu,
                                        onDismissRequest = { showCcMenu = false }
                                    ) {
                                        TvSubtitleLanguage.entries.forEach { lang ->
                                            DropdownMenuItem(
                                                text = {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            imageVector = if (lang == TvSubtitleLanguage.OFF) Icons.Filled.ClosedCaptionOff else Icons.Filled.Translate,
                                                            contentDescription = null,
                                                            tint = if (lang == subtitlePreference) CyberEmerald else CyberCyan,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(Modifier.width(8.dp))
                                                        Text(
                                                            text = if (isPl) lang.labelPl else lang.labelEn,
                                                            fontWeight = if (lang == subtitlePreference) FontWeight.Bold else FontWeight.Normal
                                                        )
                                                    }
                                                },
                                                onClick = {
                                                    showCcMenu = false
                                                    onSelectSubtitleLanguage(lang)
                                                    hudPing++
                                                }
                                            )
                                        }
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = if (isPl) "↻ Wygeneruj ponownie napisy AI" else "↻ Regenerate AI Subtitles",
                                                    color = CyberAmber,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            },
                                            onClick = {
                                                showCcMenu = false
                                                onRegenerateSubtitles()
                                                hudPing++
                                            }
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        onToggleMute()
                                        hudPing++
                                    },
                                    modifier = Modifier.testTag("tv_fullscreen_mute_button")
                                ) {
                                    Icon(
                                        imageVector = if (isMuted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                                        contentDescription = if (isPl) "Dźwięk" else "Audio",
                                        tint = CyberCyan,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        onNextProgram()
                                        hudPing++
                                    },
                                    modifier = Modifier.testTag("tv_fullscreen_next_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SkipNext,
                                        contentDescription = if (isPl) "Następny program" else "Next Program",
                                        tint = CyberEmerald,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        fillZoomMode = !fillZoomMode
                                        hudPing++
                                    },
                                    modifier = Modifier.testTag("tv_fullscreen_aspect_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AspectRatio,
                                        contentDescription = if (isPl) "Dopasuj proporcje" else "Toggle Aspect Ratio",
                                        tint = CyberAmber,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        landscapeMode = !landscapeMode
                                        hudPing++
                                    },
                                    modifier = Modifier.testTag("tv_fullscreen_rotate_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ScreenRotation,
                                        contentDescription = if (isPl) "Obróć ekran" else "Rotate Screen",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                IconButton(
                                    onClick = onExitFullscreen,
                                    modifier = Modifier.testTag("tv_fullscreen_exit_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.FullscreenExit,
                                        contentDescription = if (isPl) "Zamknij pełny ekran" else "Exit Fullscreen",
                                        tint = CyberCrimson,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xE6071124))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = activeTicker,
                                color = CyberAmber,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                BroadcastStationBumperOverlay(
                    visible = showStationBumper,
                    nextProgram = nextProgram,
                    countdownSeconds = bumperCountdownSec,
                    canvaBackdropBitmap = canvaBackdropBitmap,
                    themeIndex = liveThemeIndex,
                    featuredPromoTime = livePromoTime,
                    featuredPromoTitle = livePromoTitle,
                    isPl = isPl
                )
            }
        }
    }
}
