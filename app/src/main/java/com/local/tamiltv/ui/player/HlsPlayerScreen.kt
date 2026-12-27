package com.local.tamiltv.ui.player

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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.dash.DashMediaSource
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.local.tamiltv.data.Channel
import com.local.tamiltv.theme.AlaguColors
import com.local.tamiltv.theme.AlaguSans
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun HlsPlayerScreen(
    channel: Channel,
    channels: List<Channel>,
    initialAspectMode: Int,
    autoSkipDeadOnZap: Boolean,
    onClose: () -> Unit,
    onSelectChannel: (Channel) -> Unit,
    onEnterPip: () -> Unit,
    onOpenSendToTv: () -> Unit,
    onStreamFailed: (String) -> Unit,
    onStreamAlive: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val rootFocus = remember { FocusRequester() }
    val hudDefaultFocus = remember { FocusRequester() }
    val drawerDefaultFocus = remember { FocusRequester() }

    var hudVisible by remember { mutableStateOf(true) }
    var drawerOpen by remember { mutableStateOf(false) }
    var hudActivityTick by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var aspectMode by remember { mutableIntStateOf(initialAspectMode) }
    var qualityMenuOpen by remember { mutableStateOf(false) }
    var selectedQuality by remember { mutableStateOf("Auto") }
    var retryNonce by remember { mutableIntStateOf(0) }
    var lastZapDelta by remember { mutableIntStateOf(0) }
    var autoSkippedCount by remember { mutableIntStateOf(0) }

    val currentIdx = channels.indexOfFirst { it.id == channel.id }.coerceAtLeast(0)
    fun zap(delta: Int) {
        if (channels.isEmpty()) return
        lastZapDelta = delta
        val next = (currentIdx + delta + channels.size) % channels.size
        onSelectChannel(channels[next])
    }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            playWhenReady = true
        }
    }

    LaunchedEffect(channel.streamUrl, retryNonce) {
        errorMsg = null
        isBuffering = true
        try {
            val url = channel.streamUrl.trim()
            if (!url.startsWith("http://", ignoreCase = true) &&
                !url.startsWith("https://", ignoreCase = true)
            ) {
                isBuffering = false
                errorMsg = "Unsupported stream protocol"
                return@LaunchedEffect
            }
            val dataSourceFactory = DefaultHttpDataSource.Factory()
                .setUserAgent("AlaguCloudTV/8.3")
                .setAllowCrossProtocolRedirects(true)
            val mediaItem = MediaItem.fromUri(url)
            when {
                url.contains(".mpd", ignoreCase = true) -> {
                    val dash = DashMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem)
                    exoPlayer.setMediaSource(dash)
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

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                isBuffering = state == Player.STATE_BUFFERING
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing) onStreamAlive(channel.streamUrl)
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                onStreamFailed(channel.streamUrl)
                if (autoSkipDeadOnZap && lastZapDelta != 0 && autoSkippedCount < 5 && channels.size > 1) {
                    autoSkippedCount++
                    zap(lastZapDelta)
                } else {
                    errorMsg = "Signal lost or stream unreachable"
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    // Route D-Pad focus cleanly between Player Root, HUD Controls, and Quick Channel Drawer
    LaunchedEffect(hudVisible, drawerOpen) {
        delay(60)
        when {
            drawerOpen -> runCatching { drawerDefaultFocus.requestFocus() }
            hudVisible -> runCatching { hudDefaultFocus.requestFocus() }
            else -> runCatching { rootFocus.requestFocus() }
        }
    }

    // 4.5s auto-hide HUD, reset on any D-Pad activity
    LaunchedEffect(hudVisible, drawerOpen, isPlaying, hudActivityTick, qualityMenuOpen) {
        if (hudVisible && !drawerOpen && isPlaying && !qualityMenuOpen) {
            delay(4500)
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
                        if (!hudVisible && !drawerOpen) {
                            hudVisible = true
                            true
                        } else {
                            false
                        }
                    }
                    KeyEvent.KEYCODE_DPAD_UP,
                    KeyEvent.KEYCODE_CHANNEL_UP -> {
                        if (!hudVisible && !drawerOpen) {
                            zap(-1)
                            true
                        } else {
                            false
                        }
                    }
                    KeyEvent.KEYCODE_DPAD_DOWN,
                    KeyEvent.KEYCODE_CHANNEL_DOWN -> {
                        if (!hudVisible && !drawerOpen) {
                            zap(1)
                            true
                        } else {
                            false
                        }
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        if (!hudVisible && !drawerOpen) {
                            drawerOpen = true
                            true
                        } else {
                            false
                        }
                    }
                    KeyEvent.KEYCODE_DPAD_LEFT -> {
                        if (!hudVisible && !drawerOpen) {
                            hudVisible = true
                            true
                        } else {
                            false
                        }
                    }
                    else -> false
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                hudVisible = !hudVisible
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

        if (isBuffering && errorMsg == null) {
            CircularProgressIndicator(
                color = AlaguColors.Crimson,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Offline / Unreachable fallback card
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
                    text = "Signal Lost • Reconnecting...",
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

        // Auto-hiding HUD with visible TV D-Pad focus rings
        AnimatedVisibility(
            visible = hudVisible,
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
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                color = Color.White
                            )
                            Text(
                                text = "${channel.currentProgram} • ${channel.resolution}",
                                fontFamily = AlaguSans,
                                fontSize = 12.sp,
                                color = AlaguColors.SignalGreen
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xD9141414))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
private fun TvFocusIconButton(
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (focused) Color(0xFF333333) else Color(0x88141414))
            .border(
                BorderStroke(if (focused) 2.dp else 1.dp, if (focused) Color.White else AlaguColors.BorderSubtle),
                RoundedCornerShape(4.dp)
            )
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
    ) {
        Icon(icon, contentDescription = contentDescription, tint = Color.White, modifier = Modifier.size(20.dp))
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
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            fontFamily = AlaguSans,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = if (focused) Color.Black else Color.White
        )
    }
}
