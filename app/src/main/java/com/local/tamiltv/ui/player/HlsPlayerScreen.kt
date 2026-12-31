package com.local.tamiltv.ui.player

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import android.net.Uri
import android.view.KeyEvent
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.dash.DashMediaSource
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.rtsp.RtspMediaSource
import androidx.media3.exoplayer.smoothstreaming.SsMediaSource
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.local.tamiltv.data.Channel
import com.local.tamiltv.theme.AlaguColors
import com.local.tamiltv.theme.AlaguSans
import kotlinx.coroutines.delay

private data class SelectableTrack(
    val group: Tracks.Group,
    val trackIndex: Int,
    val label: String,
    val selected: Boolean
)

@OptIn(UnstableApi::class)
@Composable
fun HlsPlayerScreen(
    channel: Channel,
    channels: List<Channel>,
    isTv: Boolean,
    isFavorite: Boolean,
    initialAspectMode: Int,
    autoSkipDeadOnZap: Boolean,
    onClose: () -> Unit,
    onSelectChannel: (Channel) -> Unit,
    onToggleFavorite: (Channel) -> Unit,
    onEnterPip: () -> Unit,
    onOpenSendToTv: () -> Unit,
    onStreamFailed: (String) -> Unit,
    onStreamAlive: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVolume = remember { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }

    val rootFocus = remember { FocusRequester() }
    val hudDefaultFocus = remember { FocusRequester() }
    val drawerDefaultFocus = remember { FocusRequester() }

    var hudVisible by remember { mutableStateOf(true) }
    var screenLocked by remember { mutableStateOf(false) }
    var drawerOpen by remember { mutableStateOf(false) }
    var statsVisible by remember { mutableStateOf(false) }
    var tracksDialogOpen by remember { mutableStateOf(false) }
    var qualityMenuOpen by remember { mutableStateOf(false) }

    var hudActivityTick by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var reconnectAttempt by remember { mutableIntStateOf(0) }
    var reconnectingText by remember { mutableStateOf<String?>(null) }

    var aspectMode by remember { mutableIntStateOf(initialAspectMode) }
    var selectedQuality by remember { mutableStateOf("Auto") }
    var retryNonce by remember { mutableIntStateOf(0) }
    var lastZapDelta by remember { mutableIntStateOf(0) }
    var autoSkippedCount by remember { mutableIntStateOf(0) }

    // Sleep timer (seconds remaining; 0 = off)
    var sleepTimerMinutes by remember { mutableIntStateOf(0) }
    var sleepSecondsLeft by remember { mutableIntStateOf(0) }

    // Gesture & slider state for volume / brightness
    var brightness by remember {
        mutableFloatStateOf(
            activity?.window?.attributes?.screenBrightness?.takeIf { it in 0f..1f } ?: 0.7f
        )
    }
    var gestureBanner by remember { mutableStateOf<String?>(null) }
    var gestureBannerTick by remember { mutableIntStateOf(0) }

    // Track & Stats state
    var audioTracks by remember { mutableStateOf<List<SelectableTrack>>(emptyList()) }
    var textTracks by remember { mutableStateOf<List<SelectableTrack>>(emptyList()) }
    var videoResolution by remember { mutableStateOf(channel.resolution) }
    var videoCodec by remember { mutableStateOf("—") }
    var audioCodec by remember { mutableStateOf("—") }
    var bitrateLabel by remember { mutableStateOf("—") }

    val streamProtocol = remember(channel.streamUrl) {
        val u = channel.streamUrl.trim().lowercase()
        when {
            u.startsWith("rtsp://") -> "RTSP"
            u.contains(".mpd") -> "MPEG-DASH"
            u.contains(".ism") -> "SmoothStreaming"
            u.contains(".m3u8") -> "HLS"
            else -> "HTTP"
        }
    }

    val streamHost = remember(channel.streamUrl) {
        runCatching { Uri.parse(channel.streamUrl.trim()).host ?: "—" }.getOrDefault("—")
    }

    val currentIdx = channels.indexOfFirst { it.id == channel.id }.coerceAtLeast(0)
    fun zap(delta: Int) {
        if (channels.isEmpty()) return
        lastZapDelta = delta
        reconnectAttempt = 0
        reconnectingText = null
        val next = (currentIdx + delta + channels.size) % channels.size
        onSelectChannel(channels[next])
    }

    fun applyBrightness(value: Float) {
        val clamped = value.coerceIn(0.05f, 1.0f)
        brightness = clamped
        activity?.window?.let { win ->
            val lp = win.attributes
            lp.screenBrightness = clamped
            win.attributes = lp
        }
    }

    fun adjustVolume(delta: Int) {
        val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val next = (cur + delta).coerceIn(0, maxVolume)
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, next, 0)
        isMuted = next == 0
        val pct = (next * 100) / maxVolume
        gestureBanner = "Volume: $pct%"
        gestureBannerTick++
    }

    fun cycleSleepTimer() {
        sleepTimerMinutes = when (sleepTimerMinutes) {
            0 -> 15
            15 -> 30
            30 -> 60
            60 -> 90
            else -> 0
        }
        sleepSecondsLeft = sleepTimerMinutes * 60
    }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            playWhenReady = true
        }
    }

    LaunchedEffect(channel.streamUrl, retryNonce) {
        errorMsg = null
        reconnectingText = null
        reconnectAttempt = 0
        isBuffering = true
        try {
            val url = channel.streamUrl.trim()
            val isRtsp = url.startsWith("rtsp://", ignoreCase = true)
            val isHttp = url.startsWith("http://", ignoreCase = true) ||
                url.startsWith("https://", ignoreCase = true)
            if (!isHttp && !isRtsp) {
                isBuffering = false
                errorMsg = "Unsupported stream protocol"
                return@LaunchedEffect
            }
            val dataSourceFactory = DefaultHttpDataSource.Factory()
                .setUserAgent("AlaguCloudTV/8.7")
                .setAllowCrossProtocolRedirects(true)
            val mediaItem = MediaItem.fromUri(url)
            when {
                isRtsp -> {
                    val rtsp = RtspMediaSource.Factory().createMediaSource(mediaItem)
                    exoPlayer.setMediaSource(rtsp)
                }
                url.contains(".mpd", ignoreCase = true) -> {
                    val dash = DashMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem)
                    exoPlayer.setMediaSource(dash)
                }
                url.contains(".ism", ignoreCase = true) -> {
                    val ss = SsMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem)
                    exoPlayer.setMediaSource(ss)
                }
                url.contains(".m3u8", ignoreCase = true) -> {
                    val hls = HlsMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem)
                    exoPlayer.setMediaSource(hls)
                }
                else -> {
                    exoPlayer.setMediaItem(mediaItem)
                }
            }
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        } catch (_: Throwable) {
            isBuffering = false
            errorMsg = "Stream unavailable or unsupported"
        }
    }

    // Silent auto-reconnect on transient network drop (up to 3 retries)
    LaunchedEffect(reconnectAttempt) {
        if (reconnectAttempt in 1..3) {
            reconnectingText = "Reconnecting ($reconnectAttempt/3)..."
            delay(1500L * reconnectAttempt)
            try {
                exoPlayer.prepare()
                exoPlayer.playWhenReady = true
            } catch (_: Throwable) {
                if (reconnectAttempt >= 3) {
                    reconnectingText = null
                    errorMsg = "Signal lost or stream unreachable"
                }
            }
        }
    }

    // Sleep timer countdown
    LaunchedEffect(sleepTimerMinutes) {
        if (sleepTimerMinutes <= 0) return@LaunchedEffect
        while (sleepSecondsLeft > 0) {
            delay(1000L)
            sleepSecondsLeft--
        }
        exoPlayer.pause()
        sleepTimerMinutes = 0
        gestureBanner = "Sleep timer paused playback"
        gestureBannerTick++
    }

    // Auto-hide gesture banner
    LaunchedEffect(gestureBannerTick) {
        if (gestureBanner != null) {
            delay(1400)
            gestureBanner = null
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                isBuffering = state == Player.STATE_BUFFERING
                if (state == Player.STATE_READY) {
                    reconnectAttempt = 0
                    reconnectingText = null
                    errorMsg = null
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing) {
                    reconnectAttempt = 0
                    reconnectingText = null
                    onStreamAlive(channel.streamUrl)
                }
            }

            override fun onTracksChanged(tracks: Tracks) {
                val nextAudio = mutableListOf<SelectableTrack>()
                val nextText = mutableListOf<SelectableTrack>()
                var vRes = channel.resolution
                var vCodec = "—"
                var aCodec = "—"
                var br = "—"

                for (group in tracks.groups) {
                    when (group.type) {
                        C.TRACK_TYPE_VIDEO -> {
                            for (i in 0 until group.length) {
                                val fmt = group.getTrackFormat(i)
                                if (group.isTrackSelected(i)) {
                                    if (fmt.height > 0) vRes = "${fmt.width}×${fmt.height}"
                                    vCodec = fmt.codecs ?: fmt.sampleMimeType ?: "—"
                                    if (fmt.bitrate > 0) br = "${fmt.bitrate / 1000} kbps"
                                }
                            }
                        }
                        C.TRACK_TYPE_AUDIO -> {
                            for (i in 0 until group.length) {
                                val fmt = group.getTrackFormat(i)
                                val lang = fmt.language?.uppercase() ?: "Audio ${nextAudio.size + 1}"
                                val label = listOfNotNull(
                                    fmt.label?.takeIf { it.isNotBlank() },
                                    lang
                                ).joinToString(" • ")
                                nextAudio.add(SelectableTrack(group, i, label, group.isTrackSelected(i)))
                                if (group.isTrackSelected(i)) {
                                    aCodec = fmt.codecs ?: fmt.sampleMimeType ?: "—"
                                }
                            }
                        }
                        C.TRACK_TYPE_TEXT -> {
                            for (i in 0 until group.length) {
                                val fmt = group.getTrackFormat(i)
                                val lang = fmt.language?.uppercase() ?: "CC ${nextText.size + 1}"
                                val label = listOfNotNull(
                                    fmt.label?.takeIf { it.isNotBlank() },
                                    lang
                                ).joinToString(" • ")
                                nextText.add(SelectableTrack(group, i, label, group.isTrackSelected(i)))
                            }
                        }
                    }
                }
                audioTracks = nextAudio
                textTracks = nextText
                videoResolution = vRes
                videoCodec = vCodec
                audioCodec = aCodec
                bitrateLabel = br
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                if (reconnectAttempt < 3) {
                    reconnectAttempt++
                } else {
                    reconnectingText = null
                    onStreamFailed(channel.streamUrl)
                    if (autoSkipDeadOnZap && lastZapDelta != 0 && autoSkippedCount < 5 && channels.size > 1) {
                        autoSkippedCount++
                        zap(lastZapDelta)
                    } else {
                        errorMsg = "Signal lost or stream unreachable"
                    }
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
            activity?.window?.let { win ->
                val lp = win.attributes
                lp.screenBrightness = -1f
                win.attributes = lp
            }
        }
    }

    LaunchedEffect(hudVisible, drawerOpen, tracksDialogOpen) {
        delay(60)
        when {
            drawerOpen -> runCatching { drawerDefaultFocus.requestFocus() }
            hudVisible && !tracksDialogOpen && !screenLocked -> runCatching { hudDefaultFocus.requestFocus() }
            else -> runCatching { rootFocus.requestFocus() }
        }
    }

    LaunchedEffect(hudVisible, drawerOpen, isPlaying, hudActivityTick, qualityMenuOpen, tracksDialogOpen, screenLocked) {
        if (hudVisible && !drawerOpen && isPlaying && !qualityMenuOpen && !tracksDialogOpen && !screenLocked) {
            delay(5000)
            hudVisible = false
        }
    }

    val resizeMode = when (aspectMode) {
        1 -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
        2 -> AspectRatioFrameLayout.RESIZE_MODE_FILL
        else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
    }
    val aspectLabel = when (aspectMode) {
        1 -> "Zoom"
        2 -> "Stretch"
        else -> "Fit"
    }
    val sleepBadge = if (sleepSecondsLeft > 0) {
        String.format(java.util.Locale.US, "%d:%02d", sleepSecondsLeft / 60, sleepSecondsLeft % 60)
    } else "Sleep"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(rootFocus)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                if (hudVisible) hudActivityTick++

                when (keyEvent.nativeKeyEvent.keyCode) {
                    KeyEvent.KEYCODE_BACK -> {
                        when {
                            tracksDialogOpen -> { tracksDialogOpen = false; true }
                            qualityMenuOpen -> { qualityMenuOpen = false; true }
                            drawerOpen -> { drawerOpen = false; true }
                            hudVisible -> { hudVisible = false; true }
                            else -> { onClose(); true }
                        }
                    }
                    KeyEvent.KEYCODE_TV,
                    KeyEvent.KEYCODE_GUIDE,
                    KeyEvent.KEYCODE_MENU -> {
                        drawerOpen = !drawerOpen
                        true
                    }
                    KeyEvent.KEYCODE_DPAD_CENTER,
                    KeyEvent.KEYCODE_ENTER -> {
                        if (!hudVisible && !drawerOpen && !tracksDialogOpen) {
                            hudVisible = true
                            true
                        } else {
                            false
                        }
                    }
                    KeyEvent.KEYCODE_DPAD_UP,
                    KeyEvent.KEYCODE_CHANNEL_UP -> {
                        if (!hudVisible && !drawerOpen && !tracksDialogOpen) {
                            zap(-1)
                            true
                        } else {
                            false
                        }
                    }
                    KeyEvent.KEYCODE_DPAD_DOWN,
                    KeyEvent.KEYCODE_CHANNEL_DOWN -> {
                        if (!hudVisible && !drawerOpen && !tracksDialogOpen) {
                            zap(1)
                            true
                        } else {
                            false
                        }
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        if (!hudVisible && !drawerOpen && !tracksDialogOpen) {
                            drawerOpen = true
                            true
                        } else {
                            false
                        }
                    }
                    KeyEvent.KEYCODE_DPAD_LEFT -> {
                        if (!hudVisible && !drawerOpen && !tracksDialogOpen) {
                            hudVisible = true
                            true
                        } else {
                            false
                        }
                    }
                    else -> false
                }
            }
            .then(
                if (!isTv && !screenLocked) {
                    Modifier.pointerInput(Unit) {
                        detectVerticalDragGestures { change, dragAmount ->
                            val isLeft = change.position.x < size.width / 2f
                            if (isLeft) {
                                applyBrightness(brightness - dragAmount / 500f)
                                gestureBanner = "Brightness: ${(brightness * 100).toInt()}%"
                                gestureBannerTick++
                            } else {
                                if (dragAmount < -18f) adjustVolume(1)
                                else if (dragAmount > 18f) adjustVolume(-1)
                            }
                        }
                    }
                } else Modifier
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (!screenLocked) hudVisible = !hudVisible
            }
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    keepScreenOn = true
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    player = exoPlayer
                }
            },
            update = { view ->
                view.keepScreenOn = true
                view.resizeMode = resizeMode
            },
            modifier = Modifier.fillMaxSize()
        )

        if ((isBuffering || reconnectingText != null) && errorMsg == null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.align(Alignment.Center)
            ) {
                CircularProgressIndicator(color = AlaguColors.Crimson)
                reconnectingText?.let {
                    Text(
                        text = it,
                        fontFamily = AlaguSans,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xAA000000))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Gesture / Volume / Brightness pill
        gestureBanner?.let { banner ->
            Text(
                text = banner,
                fontFamily = AlaguSans,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 74.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xCC141414))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        // Stream Stats Overlay
        if (statsVisible && !screenLocked) {
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 18.dp, top = 74.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xD9141414))
                    .border(BorderStroke(1.dp, AlaguColors.BorderSubtle), RoundedCornerShape(4.dp))
                    .padding(12.dp)
            ) {
                Text("Stream Stats", fontFamily = AlaguSans, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = AlaguColors.Crimson)
                Text("Protocol: $streamProtocol", fontFamily = AlaguSans, fontSize = 11.sp, color = Color.White)
                Text("Resolution: $videoResolution", fontFamily = AlaguSans, fontSize = 11.sp, color = Color.White)
                Text("Video: $videoCodec", fontFamily = AlaguSans, fontSize = 11.sp, color = AlaguColors.TextSecondary)
                Text("Audio: $audioCodec", fontFamily = AlaguSans, fontSize = 11.sp, color = AlaguColors.TextSecondary)
                Text("Bitrate: $bitrateLabel", fontFamily = AlaguSans, fontSize = 11.sp, color = AlaguColors.SignalGreen)
                Text("Host: $streamHost", fontFamily = AlaguSans, fontSize = 11.sp, color = AlaguColors.TextMuted)
            }
        }

        // Signal Lost Card
        if (errorMsg != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xEE181818))
                    .padding(24.dp)
            ) {
                Text(
                    text = "Signal Lost",
                    fontFamily = AlaguSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White
                )
                Text(
                    text = "${channel.name} may be geo-blocked or offline.",
                    fontFamily = AlaguSans,
                    fontSize = 13.sp,
                    color = AlaguColors.TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { retryNonce++ },
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AlaguColors.Crimson)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Retry", fontFamily = AlaguSans, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { zap(1) },
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, AlaguColors.BorderStrong)
                    ) {
                        Text("Next Channel", fontFamily = AlaguSans, color = Color.White)
                    }
                }
            }
        }

        // Phone Touch Lock Unlock Pill
        if (screenLocked) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(20.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xCC181818))
                    .border(BorderStroke(1.dp, Color.White), RoundedCornerShape(4.dp))
                    .clickable {
                        screenLocked = false
                        hudVisible = true
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Default.Lock, contentDescription = "Unlock", tint = Color.White, modifier = Modifier.size(16.dp))
                Text("Unlock", fontFamily = AlaguSans, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
            }
        }

        // Auto-hiding HUD with visible TV D-Pad focus rings
        AnimatedVisibility(
            visible = hudVisible && !screenLocked,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x66000000))
                    .padding(16.dp)
            ) {
                // Top HUD Row
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        TvFocusIconButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            onClick = onClose
                        )
                        Column {
                            Text(
                                text = "CH ${channel.channelNumber} • ${channel.name}",
                                fontFamily = AlaguSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$streamProtocol • $videoResolution",
                                fontFamily = AlaguSans,
                                fontSize = 12.sp,
                                color = AlaguColors.SignalGreen
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TvFocusIconButton(
                            icon = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) AlaguColors.Crimson else Color.White,
                            onClick = {
                                hudActivityTick++
                                onToggleFavorite(channel)
                            }
                        )
                        TvFocusIconButton(
                            icon = Icons.Default.Info,
                            contentDescription = "Stats",
                            tint = if (statsVisible) AlaguColors.SignalGreen else Color.White,
                            onClick = {
                                hudActivityTick++
                                statsVisible = !statsVisible
                            }
                        )
                        if (!isTv) {
                            TvFocusIconButton(
                                icon = Icons.Default.Lock,
                                contentDescription = "Lock Screen",
                                onClick = {
                                    screenLocked = true
                                    hudVisible = false
                                }
                            )
                        }
                        TvFocusIconButton(
                            icon = Icons.Default.Share,
                            contentDescription = "Send to TV",
                            onClick = {
                                hudActivityTick++
                                onOpenSendToTv()
                            }
                        )
                        TvFocusIconButton(
                            icon = Icons.Default.Settings,
                            contentDescription = "PiP",
                            onClick = {
                                hudActivityTick++
                                onEnterPip()
                            }
                        )
                        TvFocusIconButton(
                            icon = Icons.Default.Menu,
                            contentDescription = "Channels",
                            onClick = {
                                hudActivityTick++
                                drawerOpen = !drawerOpen
                            }
                        )
                    }
                }

                // Bottom HUD Row
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xD9141414))
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TvFocusIconButton(
                            icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "CH-",
                            onClick = {
                                hudActivityTick++
                                zap(-1)
                            }
                        )
                        TvFocusTextButton(
                            text = if (isPlaying) "Pause" else "Play",
                            modifier = Modifier.focusRequester(hudDefaultFocus),
                            onClick = {
                                hudActivityTick++
                                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                            }
                        )
                        TvFocusIconButton(
                            icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "CH+",
                            onClick = {
                                hudActivityTick++
                                zap(1)
                            }
                        )
                        TvFocusTextButton(
                            text = if (isMuted) "Muted" else "Mute",
                            onClick = {
                                hudActivityTick++
                                isMuted = !isMuted
                                exoPlayer.volume = if (isMuted) 0f else 1f
                            }
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TvFocusTextButton(
                            text = sleepBadge,
                            onClick = {
                                hudActivityTick++
                                cycleSleepTimer()
                            }
                        )
                        TvFocusTextButton(
                            text = "Tracks",
                            onClick = {
                                hudActivityTick++
                                tracksDialogOpen = true
                            }
                        )
                        TvFocusTextButton(
                            text = aspectLabel,
                            onClick = {
                                hudActivityTick++
                                aspectMode = (aspectMode + 1) % 3
                            }
                        )
                        Box {
                            TvFocusTextButton(
                                text = selectedQuality,
                                onClick = {
                                    hudActivityTick++
                                    qualityMenuOpen = true
                                }
                            )
                            DropdownMenu(
                                expanded = qualityMenuOpen,
                                onDismissRequest = { qualityMenuOpen = false },
                                modifier = Modifier.background(AlaguColors.SurfaceElevated)
                            ) {
                                listOf("Auto" to Int.MAX_VALUE, "1080p" to 1080, "720p" to 720, "480p" to 480).forEach { (label, maxH) ->
                                    DropdownMenuItem(
                                        text = { Text(label, color = Color.White, fontFamily = AlaguSans) },
                                        onClick = {
                                            selectedQuality = label
                                            qualityMenuOpen = false
                                            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                                .buildUpon()
                                                .setMaxVideoSize(Int.MAX_VALUE, maxH)
                                                .build()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Audio / Subtitle / Volume / Brightness Dialog
        if (tracksDialogOpen) {
            AlertDialog(
                onDismissRequest = { tracksDialogOpen = false },
                containerColor = AlaguColors.SurfaceElevated,
                title = {
                    Text("Tracks & Controls", color = Color.White, fontFamily = AlaguSans, fontWeight = FontWeight.Bold)
                },
                text = {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(290.dp)
                    ) {
                        item {
                            Text("VOLUME & BRIGHTNESS", color = AlaguColors.Crimson, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                TvFocusTextButton("Vol -") { adjustVolume(-2) }
                                TvFocusTextButton("Vol +") { adjustVolume(2) }
                                TvFocusTextButton("Bright -") {
                                    applyBrightness(brightness - 0.15f)
                                    gestureBanner = "Brightness: ${(brightness * 100).toInt()}%"
                                    gestureBannerTick++
                                }
                                TvFocusTextButton("Bright +") {
                                    applyBrightness(brightness + 0.15f)
                                    gestureBanner = "Brightness: ${(brightness * 100).toInt()}%"
                                    gestureBannerTick++
                                }
                            }
                        }

                        item {
                            Text("AUDIO TRACKS", color = AlaguColors.Crimson, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                        }
                        if (audioTracks.isEmpty()) {
                            item { Text("Default audio only", color = AlaguColors.TextMuted, fontSize = 12.sp) }
                        } else {
                            items(audioTracks) { track ->
                                TrackRow(track.label, track.selected) {
                                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                        .buildUpon()
                                        .setOverrideForType(TrackSelectionOverride(track.group.mediaTrackGroup, track.trackIndex))
                                        .build()
                                    tracksDialogOpen = false
                                }
                            }
                        }

                        item {
                            Text("SUBTITLES / CC", color = AlaguColors.Crimson, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                        }
                        item {
                            TrackRow("Off", textTracks.none { it.selected }) {
                                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                    .buildUpon()
                                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                                    .build()
                                tracksDialogOpen = false
                            }
                        }
                        items(textTracks) { track ->
                            TrackRow(track.label, track.selected) {
                                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                    .buildUpon()
                                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                    .setOverrideForType(TrackSelectionOverride(track.group.mediaTrackGroup, track.trackIndex))
                                    .build()
                                tracksDialogOpen = false
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { tracksDialogOpen = false }) {
                        Text("Close", color = AlaguColors.TextSecondary)
                    }
                }
            )
        }

        // Slide-out Quick Channel Drawer with visible D-Pad focus rings
        if (drawerOpen) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(290.dp)
                    .fillMaxHeight()
                    .background(Color(0xF5141414))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Live Channels", fontFamily = AlaguSans, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                    TvFocusIconButton(
                        icon = Icons.Default.Close,
                        contentDescription = "Close",
                        onClick = { drawerOpen = false }
                    )
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(channels, key = { it.id }) { ch ->
                        val active = ch.id == channel.id
                        var focused by remember { mutableStateOf(false) }
                        val mod = if (active) Modifier.focusRequester(drawerDefaultFocus) else Modifier
                        Row(
                            modifier = mod
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    when {
                                        active -> AlaguColors.Crimson
                                        focused -> Color(0xFF2B2B2B)
                                        else -> AlaguColors.SurfaceElevated
                                    }
                                )
                                .border(
                                    BorderStroke(if (focused) 2.dp else 1.dp, if (focused) Color.White else Color.Transparent),
                                    RoundedCornerShape(4.dp)
                                )
                                .onFocusChanged { focused = it.isFocused }
                                .clickable {
                                    drawerOpen = false
                                    onSelectChannel(ch)
                                }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("CH ${ch.channelNumber}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AlaguColors.TextSecondary)
                            Text(
                                ch.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackRow(label: String, selected: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(if (selected) Color(0x33E50914) else AlaguColors.Obsidian)
            .border(
                BorderStroke(if (focused) 2.dp else 1.dp, if (focused) Color.White else Color.Transparent),
                RoundedCornerShape(4.dp)
            )
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontFamily = AlaguSans, fontSize = 13.sp, color = Color.White)
        if (selected) Text("Active", fontFamily = AlaguSans, fontSize = 11.sp, color = AlaguColors.Crimson, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TvFocusIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color = Color.White,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(38.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (focused) Color(0xFF333333) else Color(0x88141414))
            .border(
                BorderStroke(if (focused) 2.dp else 1.dp, if (focused) Color.White else AlaguColors.BorderSubtle),
                RoundedCornerShape(4.dp)
            )
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun TvFocusTextButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (focused) Color.White else Color(0xAA181818))
            .border(
                BorderStroke(if (focused) 2.dp else 1.dp, if (focused) Color.White else AlaguColors.BorderSubtle),
                RoundedCornerShape(4.dp)
            )
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = text,
            fontFamily = AlaguSans,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = if (focused) Color.Black else Color.White
        )
    }
}
