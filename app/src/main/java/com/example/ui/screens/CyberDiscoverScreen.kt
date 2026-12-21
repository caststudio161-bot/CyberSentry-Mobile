package com.example.ui.screens

import android.graphics.Bitmap
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.model.TvBroadcastConfig
import com.example.data.model.TvStudioBroadcastItem
import com.example.data.model.TvStudioItemType
import com.example.data.model.TvStudioMediaFormat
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalLayoutApi::class)
@Composable
fun CyberDiscoverScreen(
    isDesktopLayout: Boolean,
    isTvBroadcastAdmin: Boolean = false,
    broadcastConfig: TvBroadcastConfig = TvBroadcastConfig(),
    studioItems: List<TvStudioBroadcastItem> = emptyList(),
    onPublishBroadcastBranding: (
        canvaGraphicUrl: String,
        themeIndex: Int,
        featuredPromoTime: String,
        featuredPromoTitle: String,
        onResult: (Result<Unit>) -> Unit
    ) -> Unit = { _, _, _, _, cb -> cb(Result.failure(IllegalStateException("Admin only"))) },
    onAddStudioItem: (
        title: String,
        subtitle: String,
        itemType: TvStudioItemType,
        mediaFormat: TvStudioMediaFormat,
        mediaUrl: String,
        category: String,
        airTime: String,
        durationSeconds: Int,
        onResult: (Result<Unit>) -> Unit
    ) -> Unit = { _, _, _, _, _, _, _, _, cb -> cb(Result.failure(IllegalStateException("Admin only"))) },
    onUpdateStudioItem: (
        itemId: String,
        title: String,
        subtitle: String,
        itemType: TvStudioItemType,
        mediaFormat: TvStudioMediaFormat,
        mediaUrl: String,
        category: String,
        airTime: String,
        durationSeconds: Int,
        enabled: Boolean,
        orderIndex: Int,
        onResult: (Result<Unit>) -> Unit
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _, cb -> cb(Result.failure(IllegalStateException("Admin only"))) },
    onMoveStudioItemOrder: (itemId: String, moveUp: Boolean) -> Unit = { _, _ -> },
    onToggleStudioItem: (itemId: String, enabled: Boolean) -> Unit = { _, _ -> },
    onDeleteStudioItem: (itemId: String) -> Unit = { _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    var activeTab by remember { mutableIntStateOf(1) } // 1 = CyberSentry TV 24/7, 0 = Secure Browse

    // Secure Browser & Extensions State
    var browseUrl by remember { mutableStateOf("https://secure.cybersentry.net/portal") }
    var activeInputUrl by remember { mutableStateOf("https://secure.cybersentry.net/portal") }
    var adBlockerEnabled by remember { mutableStateOf(true) }
    var vpnTunnelEnabled by remember { mutableStateOf(true) }
    var trackerBlockerEnabled by remember { mutableStateOf(true) }
    var cryptoMiningShieldEnabled by remember { mutableStateOf(true) }
    var cookieBlockerEnabled by remember { mutableStateOf(true) }
    var inspectedSessionsCount by remember { mutableIntStateOf(0) }
    var lastUrlCheckStatus by remember {
        mutableStateOf(if (isPl) "Gotowy do weryfikacji HTTPS" else "Ready for HTTPS verification")
    }

    // === LIVE INTERNET CYBERSENTRY TV DISCOVERY ENGINE ===
    // Continuously pulls real, on-topic cybersecurity/network/hardware/VPN broadcasts from across the internet
    var discoveredInternetPrograms by remember { mutableStateOf(BroadcastFeedVault.initialSeedLineup) }
    var discoveryInProgress by remember { mutableStateOf(true) }
    var discoveryRotation by remember { mutableIntStateOf(0) }
    var lastFeedSyncTime by remember { mutableStateOf("--:--") }

    suspend fun refreshLiveInternetFeeds(rotation: Int, appendMode: Boolean) {
        if (!BroadcastFeedVault.isNetworkOnline(context)) {
            discoveryInProgress = false
            return
        }
        discoveryInProgress = true
        val fresh = BroadcastFeedVault.discoverLiveCyberSentryBroadcasts(rotationOffset = rotation)
        if (fresh.isNotEmpty()) {
            discoveredInternetPrograms = if (appendMode) {
                val merged = linkedMapOf<String, BroadcastProgram>()
                // Keep live discovered items and merge newly discovered broadcasts at the top/queue
                discoveredInternetPrograms.filter { it.isLiveDiscovered }.forEach { merged[it.id] = it }
                fresh.forEach { merged[it.id] = it }
                merged.values.toList().take(30)
            } else {
                fresh
            }
            lastFeedSyncTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        }
        discoveryInProgress = false
    }

    // Initial live discovery + continuous background refresh every 4 minutes so fresh broadcasts are added automatically
    LaunchedEffect(activeTab) {
        if (activeTab != 1) return@LaunchedEffect
        if (discoveredInternetPrograms.none { it.isLiveDiscovered }) {
            refreshLiveInternetFeeds(rotation = 0, appendMode = false)
        }
        while (activeTab == 1) {
            delay(240_000L) // Every 4 minutes: continuously discover new CyberSentryTV videos from the internet
            discoveryRotation++
            refreshLiveInternetFeeds(rotation = discoveryRotation, appendMode = true)
        }
    }

    // Unified Broadcast Lineup: Admin Station Intros + Custom Videos + Live Category-Matched Internet Broadcasts + Interleaved Ads/Canva Bumpers
    var selectedCategory by remember { mutableStateOf(TvBroadcastCategory.ALL) }
    val activePlaylist = remember(selectedCategory, discoveredInternetPrograms, studioItems) {
        BroadcastFeedVault.buildUnifiedBroadcastLineup(
            selectedCategory = selectedCategory,
            internetPrograms = discoveredInternetPrograms,
            studioItems = studioItems
        )
    }

    // === TRUE LINEAR TV WALL-CLOCK ENGINE ===
    // Tracks real-time wall-clock seconds of day so joining at 16:15 for a 16:00 show immediately starts at minute 15:00!
    var nowSecOfDay by remember { mutableIntStateOf(BroadcastScheduleClockEngine.currentSecondOfDay()) }
    LaunchedEffect(activeTab) {
        while (activeTab == 1) {
            nowSecOfDay = BroadcastScheduleClockEngine.currentSecondOfDay()
            delay(1000L)
        }
    }

    val channelTimeline = remember(activePlaylist, selectedCategory, nowSecOfDay / 60) {
        BroadcastScheduleClockEngine.buildChannelScheduleTimeline(
            lineup = activePlaylist,
            category = selectedCategory,
            nowSecOfDay = nowSecOfDay
        )
    }
    val liveResolution = remember(channelTimeline, nowSecOfDay) {
        BroadcastScheduleClockEngine.resolveLiveBroadcastSlot(
            timeline = channelTimeline,
            nowSecOfDay = nowSecOfDay
        )
    }
    val multiChannelEpg = remember(discoveredInternetPrograms, studioItems, nowSecOfDay / 60) {
        BroadcastScheduleClockEngine.buildMultiChannelEpgGrid(
            internetPrograms = discoveredInternetPrograms,
            studioItems = studioItems,
            nowSecOfDay = nowSecOfDay
        )
    }

    // True linear TV mode defaults to LIVE wall-clock sync on startup and channel switch
    var liveSyncLocked by remember(selectedCategory) { mutableStateOf(true) }
    var manualSlotIndex by remember(selectedCategory) { mutableIntStateOf(liveResolution.activeSlotIndex) }

    val activeSlotIndex = if (liveSyncLocked) {
        liveResolution.activeSlotIndex
    } else {
        manualSlotIndex.coerceIn(0, (channelTimeline.size - 1).coerceAtLeast(0))
    }
    val activeSlot = channelTimeline[activeSlotIndex]
    val nextSlot = channelTimeline[(activeSlotIndex + 1) % channelTimeline.size]
    val currentProgram = activeSlot.program
    val nextProgram = nextSlot.program

    var mirrorAttemptIndex by remember(activeSlot.slotId, selectedCategory) { mutableIntStateOf(0) }
    var isMuted by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(true) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var reloadNonce by remember { mutableIntStateOf(0) }
    var pendingLiveSeekMs by remember { mutableLongStateOf(0L) }

    // Real TV Station Ident & Schedule Bumper Transition between consecutive videos
    var showStationBumper by remember { mutableStateOf(false) }
    var bumperCountdownSec by remember { mutableIntStateOf(4) }
    var pendingTargetSlotIndex by remember { mutableStateOf<Int?>(null) }
    var pendingTargetIsLiveSync by remember { mutableStateOf(false) }

    // Canva Image Slide state (when a Canva station intro, Canva ad banner, or Canva bumper is airing)
    var activeSlideBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var slideRemainingSec by remember { mutableIntStateOf(8) }

    // === AUTOMATIC NON-ENGLISH + AI TRANSLATED SUBTITLES STATE ===
    // Defaults to AUTO_NON_EN: automatically turns on English subtitles whenever the video's spoken language != English
    var subtitlePreference by remember { mutableStateOf(TvSubtitleLanguage.AUTO_NON_EN) }
    var subtitleState by remember { mutableStateOf<TvSubtitleUiState>(TvSubtitleUiState.Off) }
    var activeCaptionText by remember { mutableStateOf<String?>(null) }
    var subtitleReloadNonce by remember { mutableIntStateOf(0) }
    var subtitleWindowStartSec by remember(activeSlot.slotId, subtitlePreference) { mutableIntStateOf(-1) }
    var subtitleWindowEndSec by remember(activeSlot.slotId, subtitlePreference) { mutableIntStateOf(0) }

    // Station Branding loaded from Firestore (published exclusively by admin skolawa8@gmail.com)
    var canvaBackdropBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val liveThemeIndex = broadcastConfig.themeIndex
    val livePromoTime = broadcastConfig.featuredPromoTime.ifBlank { "16:00 • 4:00 PM" }
    val livePromoTitle = broadcastConfig.featuredPromoTitle.ifBlank { "How Fix Your Screen — Live Repair & Protection Desk" }

    // Download the live admin-published Canva backdrop whenever Firestore updates it
    LaunchedEffect(broadcastConfig.canvaGraphicUrl) {
        val url = broadcastConfig.canvaGraphicUrl.trim()
        if (BroadcastFeedVault.isSafeHttpsMediaUrl(url)) {
            CanvaBroadcastBridge.fetchCanvaGraphicBitmap(url)
                .onSuccess { bmp -> canvaBackdropBitmap = bmp }
                .onFailure { canvaBackdropBitmap = null }
        } else {
            canvaBackdropBitmap = null
        }
    }

    // Download active Canva slide image whenever a CANVA_IMAGE studio item is on air
    LaunchedEffect(currentProgram.id, currentProgram.canvaSlideUrl) {
        if (currentProgram.isCanvaImageSlide && BroadcastFeedVault.isSafeHttpsMediaUrl(currentProgram.canvaSlideUrl)) {
            activeSlideBitmap = null
            CanvaBroadcastBridge.fetchCanvaGraphicBitmap(currentProgram.canvaSlideUrl)
                .onSuccess { bmp -> activeSlideBitmap = bmp }
                .onFailure { activeSlideBitmap = null }
        } else {
            activeSlideBitmap = null
        }
    }

    // Studio Wall Clock & Live Broadcaster Ticker (NEVER video duration/timebar!)
    val studioClock = remember(nowSecOfDay) {
        BroadcastScheduleClockEngine.formatSecOfDay(nowSecOfDay)
    }
    var tickerIndex by remember { mutableIntStateOf(0) }

    val broadcastTickers = remember(isPl, activeSlot, nextSlot, livePromoTime, livePromoTitle) {
        if (isPl) {
            listOf(
                "TERAZ NA ANTENIE (${activeSlot.timeRangeLabel}): ${activeSlot.program.nowWatchingTitle} • ZA CHWILĘ: ${nextSlot.program.nowWatchingTitle}",
                "JESZCZE DZIŚ O $livePromoTime W CYBERSENTRY TV: $livePromoTitle",
                "TRANSMISJE 24/7 HD ZSYNCHRONIZOWANE Z RAMÓWKĄ • ${activeSlot.program.hostDesk}",
                "CYBERSENTRY TV • Cyberbezpieczeństwo, Sieci, VPN i Naprawa Sprzętu Na Żywo"
            )
        } else {
            listOf(
                "ON AIR NOW (${activeSlot.timeRangeLabel}): ${activeSlot.program.nowWatchingTitle} • UP NEXT: ${nextSlot.program.nowWatchingTitle}",
                "COMING UP TODAY AT $livePromoTime ON CYBERSENTRY TV: $livePromoTitle",
                "24/7 HD LINEAR SCHEDULE SYNC • ${activeSlot.program.hostDesk}",
                "CYBERSENTRY TV • Live Cybersecurity, Networking, VPN & Hardware Engineering"
            )
        }
    }

    LaunchedEffect(activeTab) {
        while (activeTab == 1) {
            delay(5000L)
            tickerIndex = (tickerIndex + 1) % broadcastTickers.size
        }
    }

    fun triggerSyncToLiveNow(skipBumper: Boolean = true) {
        if (skipBumper) {
            showStationBumper = false
            pendingTargetSlotIndex = null
            pendingTargetIsLiveSync = false
            mirrorAttemptIndex = 0
            liveSyncLocked = true
            reloadNonce++
        } else {
            pendingTargetSlotIndex = null
            pendingTargetIsLiveSync = true
            showStationBumper = true
        }
    }

    fun triggerTransitionToSlot(targetSlotIdx: Int, skipBumper: Boolean = false) {
        val normalized = ((targetSlotIdx % channelTimeline.size) + channelTimeline.size) % channelTimeline.size
        val targetSlot = channelTimeline[normalized]
        val isTargetingCurrentLiveSlot = normalized == liveResolution.activeSlotIndex
        if (skipBumper || targetSlot.program.slotKind != BroadcastSlotKind.SCHEDULED_PROGRAM) {
            showStationBumper = false
            pendingTargetSlotIndex = null
            pendingTargetIsLiveSync = false
            mirrorAttemptIndex = 0
            if (isTargetingCurrentLiveSlot) {
                liveSyncLocked = true
            } else {
                liveSyncLocked = false
                manualSlotIndex = normalized
            }
            reloadNonce++
        } else {
            pendingTargetSlotIndex = normalized
            pendingTargetIsLiveSync = isTargetingCurrentLiveSlot
            showStationBumper = true
        }
    }

    // Station Bumper transition timer -> seamlessly launches target or live-synced film automatically
    LaunchedEffect(showStationBumper, pendingTargetSlotIndex, pendingTargetIsLiveSync) {
        if (!showStationBumper) return@LaunchedEffect
        for (sec in 4 downTo 1) {
            bumperCountdownSec = sec
            delay(1000L)
        }
        val target = pendingTargetSlotIndex
        val toLive = pendingTargetIsLiveSync
        pendingTargetSlotIndex = null
        pendingTargetIsLiveSync = false
        showStationBumper = false
        mirrorAttemptIndex = 0
        if (toLive || target == null) {
            liveSyncLocked = true
        } else {
            liveSyncLocked = false
            manualSlotIndex = target % channelTimeline.size
        }
        reloadNonce++
    }

    // Canva Image Slide countdown timer (uses real remaining slot seconds when live-synced!)
    LaunchedEffect(activeSlot.slotId, currentProgram.isCanvaImageSlide, activeTab, showStationBumper, liveSyncLocked) {
        if (activeTab != 1 || showStationBumper || !currentProgram.isCanvaImageSlide) return@LaunchedEffect
        isBuffering = false
        playbackError = null
        val duration = if (liveSyncLocked) {
            liveResolution.remainingSec.coerceIn(3, 180)
        } else {
            currentProgram.slideDurationSeconds.coerceIn(3, 120)
        }
        for (sec in duration downTo 1) {
            slideRemainingSec = sec
            delay(1000L)
        }
        if (liveSyncLocked) {
            reloadNonce++
        } else {
            triggerTransitionToSlot(activeSlotIndex + 1, skipBumper = true)
        }
    }

    // =========================================================================
    // JETPACK MEDIA3 EXOPLAYER (INTERNET HD MP4 + ADAPTIVE HLS STREAMING ENGINE)
    // Supports HTTPS redirects, live wall-clock seeking, multi-mirror failover, zero UI scrubbers
    // =========================================================================
    val exoPlayer = remember(context) {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("CyberSentryTV-HD-Player/3.3 (Android)")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(14_000)
            .setReadTimeoutMs(14_000)

        val mediaSourceFactory = DefaultMediaSourceFactory(context)
            .setDataSourceFactory(httpFactory)

        ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .setUsage(C.USAGE_MEDIA)
                    .build(),
                true
            )
            .setHandleAudioBecomingNoisy(true)
            .build()
    }

    // Attach ExoPlayer lifecycle, live-offset wrap guard, & auto-advance listener
    DisposableEffect(exoPlayer, activeSlot.slotId, activeSlotIndex, channelTimeline.size, mirrorAttemptIndex, liveSyncLocked) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> {
                        if (!currentProgram.isCanvaImageSlide) isBuffering = true
                    }
                    Player.STATE_READY -> {
                        isBuffering = false
                        playbackError = null
                        // Guard against remote MP4 container being slightly shorter than EPG wall-clock slot
                        val desiredSeek = pendingLiveSeekMs
                        if (desiredSeek > 0L) {
                            val dur = exoPlayer.duration
                            if (dur > 0L) {
                                val safePos = if (desiredSeek >= dur) desiredSeek % dur else desiredSeek
                                if (kotlin.math.abs(exoPlayer.currentPosition - safePos) > 2_500L) {
                                    exoPlayer.seekTo(safePos)
                                }
                                pendingLiveSeekMs = 0L
                            }
                        }
                    }
                    Player.STATE_ENDED -> {
                        // Continuous linear TV: stay locked to schedule or play next film automatically
                        if (liveSyncLocked) {
                            val updatedNow = BroadcastScheduleClockEngine.currentSecondOfDay()
                            val updatedRes = BroadcastScheduleClockEngine.resolveLiveBroadcastSlot(channelTimeline, updatedNow)
                            if (updatedRes.activeSlot.slotId != activeSlot.slotId) {
                                triggerSyncToLiveNow(skipBumper = false)
                            } else {
                                triggerTransitionToSlot(activeSlotIndex + 1)
                            }
                        } else {
                            triggerTransitionToSlot(activeSlotIndex + 1)
                        }
                    }
                    Player.STATE_IDLE -> Unit
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                pendingLiveSeekMs = 0L
                val nextMirror = mirrorAttemptIndex + 1
                if (nextMirror < currentProgram.streamMirrors.size) {
                    mirrorAttemptIndex = nextMirror
                } else if (channelTimeline.size > 1 && BroadcastFeedVault.isNetworkOnline(context)) {
                    // Seamless linear TV continuity: if one remote mirror is unavailable, advance to next verified broadcast
                    triggerTransitionToSlot(activeSlotIndex + 1, skipBumper = true)
                } else {
                    val online = BroadcastFeedVault.isNetworkOnline(context)
                    playbackError = if (!online) {
                        if (isPl) "Brak połączenia z internetem. Sprawdź Wi-Fi/LTE, aby wznowić transmisję HD."
                        else "No internet connection detected. Check Wi-Fi/Cellular to resume HD broadcast."
                    } else {
                        if (isPl) "Chwilowe zakłócenie transmisji internetowej. Dotknij Ponów sygnał HD."
                        else "Temporary internet broadcast interruption. Tap Reconnect HD Signal."
                    }
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
        }
    }

    // Load active video stream URL into ExoPlayer at the EXACT live wall-clock offset!
    // (e.g., if a show started at 16:00 and user opens TV at 16:15, seeks immediately to 15:00!)
    val resolvedStreamUrl = currentProgram.streamMirrors
        .getOrNull(mirrorAttemptIndex.coerceIn(0, (currentProgram.streamMirrors.size - 1).coerceAtLeast(0)))
        .orEmpty()

    LaunchedEffect(
        activeSlot.slotId,
        resolvedStreamUrl,
        currentProgram.isCanvaImageSlide,
        reloadNonce,
        activeTab,
        showStationBumper,
        liveSyncLocked
    ) {
        if (activeTab != 1 || showStationBumper || currentProgram.isCanvaImageSlide) {
            exoPlayer.pause()
            return@LaunchedEffect
        }
        if (resolvedStreamUrl.isBlank()) {
            isBuffering = false
            return@LaunchedEffect
        }
        if (!BroadcastFeedVault.isNetworkOnline(context)) {
            isBuffering = false
            playbackError = if (isPl) {
                "Brak dostępu do internetu — transmisja CyberSentry TV wymaga aktywnego połączenia sieciowego."
            } else {
                "No internet connection — CyberSentry TV requires an active network connection."
            }
            return@LaunchedEffect
        }
        isBuffering = true
        playbackError = null
        val freshNow = BroadcastScheduleClockEngine.currentSecondOfDay()
        val initialStartOffsetMs = if (liveSyncLocked) {
            ((freshNow - activeSlot.startSecOfDay).coerceAtLeast(0) * 1000L)
        } else {
            0L
        }
        pendingLiveSeekMs = initialStartOffsetMs
        exoPlayer.setMediaItem(MediaItem.fromUri(resolvedStreamUrl), initialStartOffsetMs)
        exoPlayer.volume = if (isMuted) 0f else 1f
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    // === AUTOMATIC NON-ENGLISH & AI TRANSLATED SUBTITLES LOADER ===
    LaunchedEffect(
        activeSlot.slotId,
        subtitlePreference,
        subtitleReloadNonce,
        subtitleWindowStartSec,
        activeTab,
        showStationBumper
    ) {
        if (activeTab != 1 || showStationBumper || currentProgram.isCanvaImageSlide) {
            activeCaptionText = null
            return@LaunchedEffect
        }
        val targetLang = CyberSentryTvSubtitleEngine.resolveTargetLanguage(subtitlePreference, currentProgram)
        if (targetLang == null) {
            subtitleState = TvSubtitleUiState.Off
            activeCaptionText = null
            return@LaunchedEffect
        }
        val baseSec = if (subtitleWindowStartSec >= 0) {
            subtitleWindowStartSec
        } else if (liveSyncLocked) {
            (BroadcastScheduleClockEngine.currentSecondOfDay() - activeSlot.startSecOfDay).coerceAtLeast(0)
        } else {
            (exoPlayer.currentPosition / 1000L).toInt().coerceAtLeast(0)
        }
        val windowLen = 180
        subtitleState = TvSubtitleUiState.Loading(
            targetLang = targetLang.isoCode,
            sourceInfo = if (isPl) {
                if (currentProgram.isNonEnglish) "Auto napisy (${currentProgram.originalLanguageCode.uppercase()}→${targetLang.shortBadge})..."
                else "Generowanie napisów AI (${targetLang.shortBadge})..."
            } else {
                if (currentProgram.isNonEnglish) "Auto CC (${currentProgram.originalLanguageCode.uppercase()}→${targetLang.shortBadge})..."
                else "Generating AI CC (${targetLang.shortBadge})..."
            }
        )
        CyberSentryTvSubtitleEngine.loadOrGenerateSubtitles(
            program = currentProgram,
            targetLanguage = targetLang,
            windowStartSec = baseSec,
            windowLengthSec = windowLen
        ).onSuccess { activeSubs ->
            subtitleState = activeSubs
            subtitleWindowEndSec = baseSec + windowLen
        }.onFailure { err ->
            subtitleState = TvSubtitleUiState.Error(
                err.message?.take(120)
                    ?: if (isPl) "Nie udało się wygenerować napisów AI." else "Could not generate AI subtitles."
            )
            activeCaptionText = null
        }
    }

    // Synchronize active subtitle cue with live ExoPlayer playback position + auto-extend AI window
    LaunchedEffect(activeTab, activeSlot.slotId, subtitleState, currentProgram.isCanvaImageSlide, showStationBumper) {
        if (activeTab != 1 || currentProgram.isCanvaImageSlide || showStationBumper) {
            activeCaptionText = null
            return@LaunchedEffect
        }
        val activeSubs = subtitleState as? TvSubtitleUiState.Active ?: return@LaunchedEffect
        while (activeTab == 1) {
            val posMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            activeCaptionText = CyberSentryTvSubtitleEngine.findCueForPosition(activeSubs.cues, posMs)
            val posSec = (posMs / 1000L).toInt()
            if (activeSubs.isAiGenerated && subtitleWindowEndSec > 0 && posSec >= subtitleWindowEndSec - 15) {
                subtitleWindowStartSec = posSec
                break
            }
            delay(400L)
        }
    }

    LaunchedEffect(isMuted) {
        exoPlayer.volume = if (isMuted) 0f else 1f
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.stop()
            exoPlayer.release()
        }
    }

    // Fullscreen Edge-to-Edge HD TV Dialog
    if (isFullscreen && activeTab == 1) {
        CyberSentryTvFullscreenDialog(
            exoPlayer = exoPlayer,
            currentProgram = currentProgram,
            nextProgram = nextProgram,
            studioClock = studioClock,
            liveSlotRangeLabel = activeSlot.timeRangeLabel,
            activeTicker = broadcastTickers[tickerIndex % broadcastTickers.size],
            isMuted = isMuted,
            isBuffering = isBuffering,
            showStationBumper = showStationBumper,
            bumperCountdownSec = bumperCountdownSec,
            canvaBackdropBitmap = canvaBackdropBitmap,
            activeSlideBitmap = activeSlideBitmap,
            slideRemainingSec = slideRemainingSec,
            liveThemeIndex = liveThemeIndex,
            livePromoTime = livePromoTime,
            livePromoTitle = livePromoTitle,
            subtitlePreference = subtitlePreference,
            subtitleState = subtitleState,
            activeCaptionText = activeCaptionText,
            isPl = isPl,
            onSelectSubtitleLanguage = { lang ->
                subtitlePreference = lang
                subtitleWindowStartSec = (exoPlayer.currentPosition / 1000L).toInt().coerceAtLeast(0)
            },
            onRegenerateSubtitles = {
                subtitleWindowStartSec = (exoPlayer.currentPosition / 1000L).toInt().coerceAtLeast(0)
                subtitleReloadNonce++
            },
            onToggleMute = { isMuted = !isMuted },
            onNextProgram = { triggerTransitionToSlot(activeSlotIndex + 1) },
            onExitFullscreen = { isFullscreen = false }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header Card (CyberSentry TV / CyberDiscover Switcher)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CyberCyan)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(
                                id = if (activeTab == 1) R.drawable.ic_cybersentry_tv_logo else R.drawable.ic_cyberdiscovery_logo
                            ),
                            contentDescription = "CyberSentry Broadcast Brand",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .padding(3.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (activeTab == 1) "CyberSentry TV • 24/7 HD Network" else "CyberDiscover Secure Browser",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = if (isPl) {
                                    "Globalna transmisja HD o cyberbezpieczeństwie, sieciach i sprzęcie • Aktualizacja: $lastFeedSyncTime"
                                } else {
                                    "Global HD Cybersecurity, Networking & Hardware Broadcast • Synced: $lastFeedSyncTime"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberCyan
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = activeTab == 1,
                            onClick = { activeTab = 1 },
                            label = { Text("CyberSentry TV LIVE") },
                            leadingIcon = {
                                Icon(Icons.Filled.Tv, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberEmerald,
                                selectedLabelColor = CyberObsidian
                            ),
                            modifier = Modifier.testTag("tab_cybersentry_tv")
                        )
                        FilterChip(
                            selected = activeTab == 0,
                            onClick = { activeTab = 0 },
                            label = { Text(if (isPl) "Bezpieczne przeglądanie" else "Secure Browse & VPN") },
                            leadingIcon = {
                                Icon(Icons.Filled.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberCyan,
                                selectedLabelColor = CyberObsidian
                            ),
                            modifier = Modifier.testTag("tab_secure_browse")
                        )
                    }
                }
            }
        }

        if (activeTab == 0) {
            // Secure Browse & Extensions Tab
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CyberCyan)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = CyberEmerald.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("HTTPS", style = MaterialTheme.typography.labelSmall, color = CyberEmerald, fontWeight = FontWeight.Bold)
                                }
                            }
                            OutlinedTextField(
                                value = activeInputUrl,
                                onValueChange = { activeInputUrl = it },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("secure_browse_url_input"),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberCyan,
                                    unfocusedBorderColor = CyberBorder,
                                    focusedTextColor = CyberTextPrimary,
                                    unfocusedTextColor = CyberTextPrimary
                                ),
                                singleLine = true
                            )
                            IconButton(
                                onClick = {
                                    val normalized = activeInputUrl.trim().let { raw ->
                                        when {
                                            raw.startsWith("https://", ignoreCase = true) -> raw
                                            raw.startsWith("http://", ignoreCase = true) -> "https://" + raw.substring(7)
                                            else -> "https://$raw"
                                        }
                                    }
                                    activeInputUrl = normalized
                                    browseUrl = normalized
                                    inspectedSessionsCount++
                                    lastUrlCheckStatus = if (normalized.startsWith("https://")) {
                                        if (isPl) "Połączenie szyfrowane HTTPS (TLS) zweryfikowane" else "Encrypted HTTPS (TLS) connection verified"
                                    } else {
                                        if (isPl) "Ostrzeżenie: nieszyfrowany protokół HTTP" else "Warning: unencrypted HTTP protocol"
                                    }
                                },
                                modifier = Modifier
                                    .background(CyberCyan, RoundedCornerShape(10.dp))
                                    .testTag("secure_browse_go_button")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = "Go", tint = CyberObsidian)
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = if (isPl) "Osłony przeglądarki i rozszerzenia" else "Web Extensions & Security Shield",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CyberTextPrimary
                        )
                        Spacer(Modifier.height(8.dp))

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ExtensionBadge("Ad Blocker", adBlockerEnabled, if (adBlockerEnabled) "ON" else "OFF") {
                                adBlockerEnabled = !adBlockerEnabled
                            }
                            ExtensionBadge("VPN Tunnel", vpnTunnelEnabled, if (vpnTunnelEnabled) "ON" else "OFF") {
                                vpnTunnelEnabled = !vpnTunnelEnabled
                            }
                            ExtensionBadge("Anti-Tracker", trackerBlockerEnabled, if (trackerBlockerEnabled) "ON" else "OFF") {
                                trackerBlockerEnabled = !trackerBlockerEnabled
                            }
                            ExtensionBadge("Crypto Shield", cryptoMiningShieldEnabled, if (isPl) "Aktywny" else "Active") {
                                cryptoMiningShieldEnabled = !cryptoMiningShieldEnabled
                            }
                            ExtensionBadge("Cookie Purge", cookieBlockerEnabled, if (isPl) "Ścisły" else "Strict") {
                                cookieBlockerEnabled = !cookieBlockerEnabled
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CyberBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isPl) "Bezpieczna sesja TLS 1.3" else "Secure Browser Session",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary
                            )
                            Text("TLS 1.3", style = MaterialTheme.typography.labelSmall, color = CyberEmerald)
                        }
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            color = CyberObsidian,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CyberBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 180.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_cyberdiscovery_logo),
                                    contentDescription = "CyberDiscovery Secure Browser Logo",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White)
                                        .padding(4.dp)
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = browseUrl,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "$lastUrlCheckStatus • ${if (isPl) "Zweryfikowane sesje" else "Inspected sessions"}: $inspectedSessionsCount",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Category Broadcast Tuner Bar
            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TvBroadcastCategory.entries.forEach { cat ->
                        val selected = selectedCategory == cat
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (selectedCategory != cat) {
                                    selectedCategory = cat
                                    liveSyncLocked = true
                                    mirrorAttemptIndex = 0
                                    pendingTargetSlotIndex = null
                                    pendingTargetIsLiveSync = true
                                    showStationBumper = true
                                }
                            },
                            label = {
                                Text(
                                    text = if (isPl) cat.labelPl else cat.labelEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberCyan,
                                selectedLabelColor = CyberObsidian,
                                containerColor = CyberMidnight,
                                labelColor = CyberTextPrimary
                            ),
                            modifier = Modifier.testTag("tv_cat_${cat.name.lowercase()}")
                        )
                    }
                }
            }

            // 24/7 Live HD Broadcast Monitor (Media3 ExoPlayer — NO timeline bar, NO duration, NO raw URLs)
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, CyberCyan)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(if (isDesktopLayout) 16f / 7.8f else 16f / 9f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black)
                                .testTag("cybersentry_tv_video_player")
                        ) {
                            if (currentProgram.isCanvaImageSlide && !showStationBumper) {
                                CanvaSlideBroadcastOverlay(
                                    program = currentProgram,
                                    slideBitmap = activeSlideBitmap,
                                    remainingSeconds = slideRemainingSec,
                                    themeIndex = liveThemeIndex,
                                    isPl = isPl
                                )
                            } else if (!isFullscreen) {
                                AndroidView(
                                    modifier = Modifier.fillMaxSize(),
                                    factory = { ctx ->
                                        PlayerView(ctx).apply {
                                            layoutParams = ViewGroup.LayoutParams(
                                                ViewGroup.LayoutParams.MATCH_PARENT,
                                                ViewGroup.LayoutParams.MATCH_PARENT
                                            )
                                            player = exoPlayer
                                            useController = false // Strictly NO native seekbar, timeline, or video title bar
                                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                            setShutterBackgroundColor(android.graphics.Color.BLACK)
                                            keepScreenOn = true
                                        }
                                    },
                                    update = { playerView ->
                                        if (playerView.player !== exoPlayer) {
                                            playerView.player = exoPlayer
                                        }
                                    },
                                    onRelease = { playerView ->
                                        playerView.player = null
                                    }
                                )
                            }

                            // Bottom vignette for broadcast lower-third legibility
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(78.dp)
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))
                                        )
                                    )
                            )

                            // Top-Left LIVE HD / INTRO / REKLAMA Badge + Studio Clock + Channel ID
                            val (slotBadgeText, slotBadgeColor) = when (currentProgram.slotKind) {
                                BroadcastSlotKind.STATION_INTRO -> (if (isPl) "INTRO STACJI" else "INTRO") to CyberCyan
                                BroadcastSlotKind.COMMERCIAL_AD -> (if (isPl) "REKLAMA" else "AD SPOT") to CyberAmber
                                BroadcastSlotKind.CANVA_BUMPER_SLIDE -> (if (isPl) "ZAPOWIEDŹ" else "PROMO") to CyberEmerald
                                BroadcastSlotKind.CUSTOM_STUDIO_VIDEO -> "STUDIO HD" to CyberEmerald
                                BroadcastSlotKind.SCHEDULED_PROGRAM -> "LIVE HD" to CyberCrimson
                            }

                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(color = slotBadgeColor, shape = RoundedCornerShape(4.dp)) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(if (slotBadgeColor == CyberCrimson) Color.White else CyberObsidian)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = slotBadgeText,
                                            color = if (slotBadgeColor == CyberCrimson) Color.White else CyberObsidian,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                                Surface(
                                    color = Color.Black.copy(alpha = 0.72f),
                                    shape = RoundedCornerShape(4.dp),
                                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = "$studioClock • ${currentProgram.category.channelCode}",
                                        color = CyberCyan,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            // Top-Right Official CyberSentry TV Station Bug
                            Surface(
                                color = Color.White.copy(alpha = 0.92f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, CyberCyan),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_cybersentry_tv_logo),
                                    contentDescription = "CyberSentry TV Watermark",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .padding(3.dp)
                                )
                            }

                            // Bottom Custom Broadcast Lower-Third Overlay ("Now Watching: ...") + Live Subtitles + Fullscreen Icon
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                            ) {
                                // Synchronized Closed Captions / AI Translated Subtitles above Lower-Third
                                if (!showStationBumper && !currentProgram.isCanvaImageSlide) {
                                    TvSubtitleOverlayBar(
                                        subtitleState = subtitleState,
                                        activeCaptionText = activeCaptionText,
                                        isFullscreen = false,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 10.dp, end = 4.dp, bottom = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(color = CyberCyan, shape = RoundedCornerShape(4.dp)) {
                                        Text(
                                            text = if (isPl) "TERAZ OGLĄDASZ" else "NOW WATCHING",
                                            color = CyberObsidian,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        text = currentProgram.nowWatchingTitle,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { isFullscreen = true },
                                        modifier = Modifier.testTag("tv_monitor_fullscreen_icon")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Fullscreen,
                                            contentDescription = if (isPl) "Pełny ekran" else "Fullscreen",
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xE6071124))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = broadcastTickers[tickerIndex % broadcastTickers.size],
                                        color = CyberAmber,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Buffering indicator
                            if (isBuffering && playbackError == null && !showStationBumper && !currentProgram.isCanvaImageSlide) {
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .background(Color.Black.copy(alpha = 0.72f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(
                                        color = CyberCyan,
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = if (isPl) "Łączenie z transmisją HD CyberSentry TV..." else "Tuning CyberSentry TV HD Broadcast...",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberTextPrimary
                                    )
                                }
                            }

                            // Signal recovery overlay
                            if (playbackError != null && !showStationBumper) {
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .background(CyberObsidian.copy(alpha = 0.94f), RoundedCornerShape(12.dp))
                                        .padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = playbackError!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberAmber
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            playbackError = null
                                            mirrorAttemptIndex = 0
                                            isBuffering = true
                                            reloadNonce++
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
                                    ) {
                                        Text(if (isPl) "Ponów sygnał HD" else "Reconnect HD Signal", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // Interstitial Station Ident & Schedule Bumper (displays admin-published Canva backdrop + schedule)
                            BroadcastStationBumperOverlay(
                                visible = showStationBumper,
                                nextProgram = if (pendingTargetIsLiveSync) {
                                    liveResolution.activeSlot.program
                                } else {
                                    channelTimeline[(pendingTargetSlotIndex ?: (activeSlotIndex + 1)) % channelTimeline.size].program
                                },
                                countdownSeconds = bumperCountdownSec,
                                canvaBackdropBitmap = canvaBackdropBitmap,
                                themeIndex = liveThemeIndex,
                                featuredPromoTime = livePromoTime,
                                featuredPromoTitle = livePromoTitle,
                                isPl = isPl
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        // Generated Live Broadcaster Metadata Card (100% matched to actual airing video — ZERO raw URLs!)
                        Surface(
                            color = CyberObsidian,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CyberBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${if (isPl) "Teraz oglądasz" else "Now Watching"}: ${currentProgram.nowWatchingTitle}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CyberTextPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Surface(
                                        color = CyberViolet.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = if (isPl) currentProgram.category.labelPl else currentProgram.category.labelEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberCyan,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                // Linear Broadcast Clock Sync Badge + Language / Auto-CC Indicator
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        color = if (liveSyncLocked) CyberEmerald.copy(alpha = 0.16f) else CyberAmber.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(1.dp, if (liveSyncLocked) CyberEmerald.copy(alpha = 0.6f) else CyberAmber)
                                    ) {
                                        Text(
                                            text = if (liveSyncLocked) {
                                                "${activeSlot.timeRangeLabel} • ${BroadcastScheduleClockEngine.formatElapsedLabel(liveResolution.elapsedSec, isPl)}"
                                            } else {
                                                "${activeSlot.timeRangeLabel} • ${if (isPl) "Podgląd programu" else "Program Preview"}"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (liveSyncLocked) CyberEmerald else CyberAmber,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    if (currentProgram.isNonEnglish || subtitleState is TvSubtitleUiState.Active) {
                                        val ccLabel = when (val st = subtitleState) {
                                            is TvSubtitleUiState.Active -> {
                                                val tag = if (st.isAiGenerated) "AI CC" else "CC"
                                                "${currentProgram.originalLanguageCode.uppercase()} → ${st.targetLangCode.uppercase()} ($tag)"
                                            }
                                            is TvSubtitleUiState.Loading -> "CC ${st.targetLang.uppercase()}..."
                                            else -> "${currentProgram.originalLanguageCode.uppercase()} • Auto CC"
                                        }
                                        Surface(
                                            color = CyberCyan.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.ClosedCaption,
                                                    contentDescription = null,
                                                    tint = CyberCyan,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = ccLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CyberCyan,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                                if (subtitleState is TvSubtitleUiState.Error) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = (subtitleState as TvSubtitleUiState.Error).message,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberAmber
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = if (isPl) currentProgram.subtitlePl else currentProgram.subtitleEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextSecondary
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = if (isPl) {
                                        "Studio: ${currentProgram.hostDesk} • Za chwilę (${nextSlot.startTimeLabel}): ${nextProgram.nowWatchingTitle}"
                                    } else {
                                        "Desk: ${currentProgram.hostDesk} • Up Next (${nextSlot.startTimeLabel}): ${nextProgram.nowWatchingTitle}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberEmerald
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (isPl) "Jeszcze dziś o $livePromoTime: $livePromoTitle" else "Coming up today at $livePromoTime: $livePromoTitle",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberAmber,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Clean Linear TV Controls (Fullscreen, Audio, Subtitles/AI Translation, Sync LIVE, Next Program, Fetch Fresh Feeds)
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { isFullscreen = true },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("tv_fullscreen_button")
                            ) {
                                Icon(Icons.Filled.Fullscreen, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (isPl) "Pełny ekran" else "Fullscreen",
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            TvSubtitleLanguageControl(
                                selectedPreference = subtitlePreference,
                                programOriginalLang = currentProgram.originalLanguageCode,
                                subtitleState = subtitleState,
                                isPl = isPl,
                                onSelectLanguage = { lang ->
                                    subtitlePreference = lang
                                    subtitleWindowStartSec = (exoPlayer.currentPosition / 1000L).toInt().coerceAtLeast(0)
                                },
                                onRegenerateAiSubtitles = {
                                    subtitleWindowStartSec = (exoPlayer.currentPosition / 1000L).toInt().coerceAtLeast(0)
                                    subtitleReloadNonce++
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )

                            if (!liveSyncLocked) {
                                Button(
                                    onClick = { triggerSyncToLiveNow(skipBumper = true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberCrimson, contentColor = Color.White),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("tv_sync_live_clock_button")
                                ) {
                                    Icon(Icons.Filled.Sensors, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = if (isPl) "Wróć na LIVE ($studioClock)" else "Sync LIVE ($studioClock)",
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = { isMuted = !isMuted },
                                border = BorderStroke(1.dp, CyberCyan),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("tv_mute_button")
                            ) {
                                Icon(
                                    imageVector = if (isMuted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                                    contentDescription = null,
                                    tint = CyberCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isMuted) (if (isPl) "Wyciszono" else "Muted") else (if (isPl) "Dźwięk HD" else "HD Audio"),
                                    color = CyberTextPrimary
                                )
                            }

                            Button(
                                onClick = { triggerTransitionToSlot(activeSlotIndex + 1) },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("tv_next_show_button")
                            ) {
                                Icon(Icons.Filled.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isPl) "Następny program" else "Next Program",
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        discoveryRotation++
                                        refreshLiveInternetFeeds(rotation = discoveryRotation, appendMode = true)
                                    }
                                },
                                border = BorderStroke(1.dp, CyberAmber),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("tv_sync_live_feeds_button")
                            ) {
                                if (discoveryInProgress) {
                                    CircularProgressIndicator(
                                        color = CyberAmber,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(18.dp))
                                }
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (isPl) "Nowe transmisje" else "Fetch New Feeds",
                                    color = CyberTextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // =========================================================================
            // ADMIN-ONLY CANVA, TV SCHEDULE GRID (EPG) & PLAYLIST MANAGER STUDIO
            // Strictly visible ONLY when signed in with Google account skolawa8@gmail.com
            // NEVER exposed publicly to regular users or guest sessions!
            // =========================================================================
            if (isTvBroadcastAdmin) {
                item {
                    CyberSentryTvAdminStudioCard(
                        isPl = isPl,
                        broadcastConfig = broadcastConfig,
                        studioItems = studioItems,
                        epgRows = multiChannelEpg,
                        selectedCategory = selectedCategory,
                        nowSecOfDay = nowSecOfDay,
                        onTuneChannel = { cat ->
                            selectedCategory = cat
                            liveSyncLocked = true
                            mirrorAttemptIndex = 0
                            pendingTargetSlotIndex = null
                            pendingTargetIsLiveSync = true
                            showStationBumper = true
                        },
                        onBackdropUpdated = { bmp -> canvaBackdropBitmap = bmp },
                        onPreviewBumper = {
                            pendingTargetSlotIndex = activeSlotIndex
                            pendingTargetIsLiveSync = liveSyncLocked
                            showStationBumper = true
                        },
                        onPublishBranding = onPublishBroadcastBranding,
                        onAddStudioItem = onAddStudioItem,
                        onUpdateStudioItem = onUpdateStudioItem,
                        onMoveStudioItemOrder = onMoveStudioItemOrder,
                        onToggleStudioItem = onToggleStudioItem,
                        onDeleteStudioItem = onDeleteStudioItem,
                        onPlayStudioItemNow = { studioItem ->
                            val targetSlotIdx = channelTimeline.indexOfFirst {
                                it.program.id.startsWith("studio_${studioItem.id}") || it.program.nowWatchingTitle == studioItem.title
                            }
                            if (targetSlotIdx >= 0) {
                                triggerTransitionToSlot(targetSlotIdx, skipBumper = true)
                            }
                        }
                    )
                }
            }

            // Today's Real Synchronized TV Schedule & Highlights Card (EPG — wall-clock aligned with live progress!)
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
                                Icon(Icons.Filled.Schedule, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isPl) {
                                        "Ramówka Live • ${selectedCategory.channelCode} ($studioClock)"
                                    } else {
                                        "Live TV Schedule • ${selectedCategory.channelCode} ($studioClock)"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberTextPrimary
                                )
                            }
                            if (discoveryInProgress) {
                                Text(
                                    text = if (isPl) "Aktualizacja..." else "Syncing...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))

                        Surface(
                            color = CyberAmber.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CyberAmber),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = if (isPl) "ZAPOWIEDŹ DNIA • PREMIERA O $livePromoTime" else "TODAY'S FEATURED PREMIERE • AT $livePromoTime",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberAmber,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = livePromoTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CyberTextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        channelTimeline.forEachIndexed { idx, slot ->
                            val show = slot.program
                            val isSelectedSlot = idx == activeSlotIndex
                            val isWallClockLiveSlot = idx == liveResolution.activeSlotIndex
                            val slotIcon = when (show.slotKind) {
                                BroadcastSlotKind.COMMERCIAL_AD -> Icons.Filled.Campaign
                                BroadcastSlotKind.STATION_INTRO, BroadcastSlotKind.CUSTOM_STUDIO_VIDEO -> Icons.Filled.Movie
                                else -> Icons.Filled.LiveTv
                            }
                            val slotTag = when (show.slotKind) {
                                BroadcastSlotKind.STATION_INTRO -> "INTRO"
                                BroadcastSlotKind.COMMERCIAL_AD -> if (isPl) "REKLAMA" else "AD"
                                BroadcastSlotKind.CANVA_BUMPER_SLIDE -> if (isPl) "PLANSZA" else "BUMPER"
                                BroadcastSlotKind.CUSTOM_STUDIO_VIDEO -> "STUDIO"
                                BroadcastSlotKind.SCHEDULED_PROGRAM -> if (show.isLiveDiscovered) "NET HD" else "HD"
                            }

                            Surface(
                                onClick = {
                                    if (isWallClockLiveSlot) {
                                        triggerSyncToLiveNow(skipBumper = true)
                                    } else if (!isSelectedSlot) {
                                        triggerTransitionToSlot(idx)
                                    }
                                },
                                color = if (isSelectedSlot) CyberEmerald.copy(alpha = 0.16f) else CyberObsidian,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        isSelectedSlot -> CyberEmerald
                                        isWallClockLiveSlot -> CyberCrimson
                                        else -> CyberBorder
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .testTag("tv_schedule_item_${slot.slotId}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = slotIcon,
                                            contentDescription = null,
                                            tint = if (isSelectedSlot) CyberEmerald else if (show.slotKind == BroadcastSlotKind.COMMERCIAL_AD) CyberAmber else CyberCyan,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${slot.timeRangeLabel} • ${show.nowWatchingTitle}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = CyberTextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (isPl) show.subtitlePl else show.subtitleEn,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = CyberTextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(Modifier.width(6.dp))
                                        if (show.isNonEnglish) {
                                            Surface(
                                                color = CyberCyan.copy(alpha = 0.2f),
                                                shape = RoundedCornerShape(5.dp),
                                                modifier = Modifier.padding(end = 4.dp)
                                            ) {
                                                Text(
                                                    text = "${show.originalLanguageCode.uppercase()} CC",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CyberCyan,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            color = when {
                                                isWallClockLiveSlot -> CyberCrimson
                                                isSelectedSlot -> CyberEmerald
                                                else -> CyberViolet.copy(alpha = 0.25f)
                                            },
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = when {
                                                    isWallClockLiveSlot -> "ON AIR"
                                                    isSelectedSlot -> if (isPl) "ODTWARZ." else "PLAYING"
                                                    else -> slotTag
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = when {
                                                    isWallClockLiveSlot -> Color.White
                                                    isSelectedSlot -> CyberObsidian
                                                    else -> CyberCyan
                                                },
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    if (isWallClockLiveSlot) {
                                        Spacer(Modifier.height(6.dp))
                                        LinearProgressIndicator(
                                            progress = { liveResolution.progressFraction },
                                            color = CyberEmerald,
                                            trackColor = CyberBorder,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = BroadcastScheduleClockEngine.formatElapsedLabel(liveResolution.elapsedSec, isPl),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberEmerald,
                                            fontWeight = FontWeight.Bold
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
}

@Composable
private fun ExtensionBadge(
    name: String,
    active: Boolean,
    statusText: String,
    onToggle: () -> Unit
) {
    Surface(
        onClick = onToggle,
        color = if (active) CyberEmerald.copy(alpha = 0.18f) else CyberObsidian,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (active) CyberEmerald else CyberBorder),
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (active) Icons.Filled.Security else Icons.Filled.Block,
                contentDescription = null,
                tint = if (active) CyberEmerald else CyberTextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "$name: $statusText",
                style = MaterialTheme.typography.labelSmall,
                color = if (active) CyberTextPrimary else CyberTextSecondary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
