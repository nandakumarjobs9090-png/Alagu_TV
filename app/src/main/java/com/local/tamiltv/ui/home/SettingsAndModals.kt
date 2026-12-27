package com.local.tamiltv.ui.home

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.tamiltv.BuildConfig
import com.local.tamiltv.data.Channel
import com.local.tamiltv.data.M3uRepository
import com.local.tamiltv.data.PlaylistCatalog
import com.local.tamiltv.data.PlaylistSource
import com.local.tamiltv.data.local.AppSettings
import com.local.tamiltv.data.local.ProfileEntity
import com.local.tamiltv.data.local.SettingsStore
import com.local.tamiltv.network.nsd.DiscoveredTvDevice
import com.local.tamiltv.theme.AlaguColors
import com.local.tamiltv.theme.AlaguSans
import kotlinx.coroutines.launch

@Composable
fun ChannelGuideDialog(
    channel: Channel,
    isFavorite: Boolean,
    onDismiss: () -> Unit,
    onWatchLive: (Channel) -> Unit,
    onToggleFavorite: (Channel) -> Unit,
    onHideChannel: (String) -> Unit,
    onSendToTv: () -> Unit
) {
    val slots = remember(channel.id) { M3uRepository.buildEpgForChannel(channel) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AlaguColors.SurfaceElevated,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = channel.name,
                        fontFamily = AlaguSans,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                    Text(
                        text = "CH ${channel.channelNumber} • ${channel.country} • ${channel.category}",
                        fontFamily = AlaguSans,
                        fontSize = 12.sp,
                        color = AlaguColors.SignalGreen
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Today's Broadcast Schedule",
                    fontFamily = AlaguSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = AlaguColors.TextSecondary
                )
                slots.forEach { slot ->
                    val isLive = slot.status == "live"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isLive) Color(0x33E50914) else AlaguColors.Obsidian)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(slot.title, fontFamily = AlaguSans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.White)
                            Text(slot.time, fontFamily = AlaguSans, fontSize = 11.sp, color = AlaguColors.TextMuted)
                        }
                        if (isLive) {
                            Text("LIVE NOW", fontFamily = AlaguSans, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = AlaguColors.Crimson)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                    OutlinedButton(
                        onClick = { onToggleFavorite(channel) },
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, AlaguColors.BorderSubtle)
                    ) {
                        Icon(
                            if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            tint = if (isFavorite) AlaguColors.Crimson else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (isFavorite) "Saved" else "My List", color = Color.White, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onSendToTv,
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, AlaguColors.BorderSubtle)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Send to TV", color = Color.White, fontSize = 12.sp)
                    }
                    IconButton(onClick = {
                        onHideChannel(channel.streamUrl)
                        onDismiss()
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Hide", tint = AlaguColors.TextMuted)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onWatchLive(channel) },
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Watch Live", fontFamily = AlaguSans, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun SettingsScreen(
    profile: ProfileEntity,
    settings: AppSettings,
    settingsStore: SettingsStore,
    deadCount: Int,
    hiddenCount: Int,
    updateStatusText: String?,
    onBack: () -> Unit,
    onResetDead: () -> Unit,
    onUnhideAll: () -> Unit,
    onSaveCustomM3u: (String) -> Unit,
    onCheckUpdates: () -> Unit,
    onSwitchProfile: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var m3uDialogOpen by remember { mutableStateOf(false) }
    var pinDialogOpen by remember { mutableStateOf(false) }
    var aboutOpen by remember { mutableStateOf(false) }
    var m3uInput by remember(settings.customM3uUrl) { mutableStateOf(settings.customM3uUrl) }
    var newPinInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AlaguColors.Obsidian)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AlaguColors.PureBlack)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("Settings", fontFamily = AlaguSans, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White)
            }
            OutlinedButton(
                onClick = onSwitchProfile,
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, AlaguColors.BorderSubtle)
            ) {
                Text(profile.name, fontFamily = AlaguSans, fontSize = 12.sp, color = Color.White)
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { SettingSection("Display & Layout") }
            item {
                SettingRow("Channel Text Size", "Adjust card title size", "${settings.cardTextSp}sp") {
                    scope.launch { settingsStore.cycleTextSize() }
                }
            }
            item {
                SettingRow("TV Grid Columns", "Channels per row on TV", "${settings.tvGridCols} Columns") {
                    scope.launch { settingsStore.cycleTvCols() }
                }
            }
            item {
                SettingRow("Opening Animation", "Show brand reveal on launch", if (settings.skipIntro) "OFF" else "ON") {
                    scope.launch { settingsStore.toggleSkipIntro() }
                }
            }

            item { SettingSection("Playlists & Streams") }
            item {
                SettingRow("Hide Geo-blocked", "Filter out region-locked streams", if (settings.hideGeo) "ON" else "OFF") {
                    scope.launch { settingsStore.toggleHideGeo() }
                }
            }
            item {
                SettingRow("Auto-Hide Dead Streams", "Skip streams that fail to load", if (settings.autoHideDead) "ON" else "OFF") {
                    scope.launch { settingsStore.toggleAutoHideDead() }
                }
            }
            item {
                SettingRow("Reset Dead Streams", "Restore streams marked offline", "$deadCount") {
                    onResetDead()
                }
            }
            item {
                SettingRow("Custom M3U URL", settings.customM3uUrl.ifBlank { "Load your own .m3u or .m3u8 playlist" }, "Edit") {
                    m3uDialogOpen = true
                }
            }
            item {
                SettingRow("Unhide Channels", "Restore manually hidden channels", "$hiddenCount") {
                    onUnhideAll()
                }
            }
            item {
                SettingRow("Clear Cached Logos", "Free disk cache", "Clear") {
                    context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
                    Toast.makeText(context, "Cache cleared", Toast.LENGTH_SHORT).show()
                }
            }

            item { SettingSection("Playback & TV") }
            item {
                val aspectLabel = when (settings.aspectMode) { 1 -> "Zoom"; 2 -> "Stretch"; else -> "Fit" }
                SettingRow("Default Aspect Mode", "Video scaling inside player", aspectLabel) {
                    scope.launch { settingsStore.cycleAspectMode() }
                }
            }
            item {
                SettingRow("Auto-PiP on Minimize", "Keep video floating when leaving app", if (settings.autoPip) "ON" else "OFF") {
                    scope.launch { settingsStore.toggleAutoPip() }
                }
            }
            item {
                SettingRow("Auto-Play Last Channel", "Resume last watched channel on TV launch", if (settings.autoPlayLastChannel) "ON" else "OFF") {
                    scope.launch { settingsStore.toggleAutoPlayLast() }
                }
            }
            item {
                SettingRow("Send to TV (Wi-Fi NSD)", "Allow phone & TV discovery on same Wi-Fi", if (settings.nsdEnabled) "ON" else "OFF") {
                    scope.launch { settingsStore.toggleNsd() }
                }
            }

            item { SettingSection("Family & Profiles") }
            item {
                SettingRow("Change Profile PIN", "Used when exiting Kids mode", "••••") {
                    newPinInput = ""
                    pinDialogOpen = true
                }
            }
            item {
                SettingRow("Startup Screen", "Default profile on app launch", settings.startupProfileId.uppercase()) {
                    val next = when (settings.startupProfileId) {
                        "ask" -> "home"
                        "home" -> "adults"
                        else -> "ask"
                    }
                    scope.launch { settingsStore.updateStartupProfile(next) }
                }
            }
            item {
                SettingRow("Lock Mode", "Require PIN for settings", if (settings.lockMode) "ON" else "OFF") {
                    scope.launch { settingsStore.toggleLockMode() }
                }
            }
            item {
                val sleepLabel = if (settings.sleepMinutes == 0) "OFF" else "${settings.sleepMinutes}m"
                SettingRow("Sleep / Watch Limit", "Auto-pause playback after timer", sleepLabel) {
                    scope.launch { settingsStore.cycleSleepMinutes() }
                }
            }
            item {
                val bt = when (settings.kidsBedtimeMode) { 1 -> "9 PM - 7 AM"; 2 -> "10 PM - 6 AM"; else -> "OFF" }
                SettingRow("Kids Bedtime Lock", "Restrict Kids profile during bedtime", bt) {
                    scope.launch { settingsStore.cycleKidsBedtime() }
                }
            }

            item { SettingSection("App & Updates") }
            item {
                SettingRow(
                    "Check for Updates",
                    updateStatusText ?: "Current version: v${BuildConfig.VERSION_NAME}",
                    "Check"
                ) {
                    onCheckUpdates()
                }
            }
            item {
                SettingRow("About, Sources & Disclaimer", "M3U player notice & iptv-org attribution", "View") {
                    aboutOpen = true
                }
            }
        }
    }

    if (m3uDialogOpen) {
        AlertDialog(
            onDismissRequest = { m3uDialogOpen = false },
            containerColor = AlaguColors.SurfaceElevated,
            title = { Text("Custom M3U Playlist URL", color = Color.White, fontFamily = AlaguSans, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = m3uInput,
                    onValueChange = { m3uInput = it },
                    placeholder = { Text("https://.../playlist.m3u") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveCustomM3u(m3uInput)
                        m3uDialogOpen = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlaguColors.Crimson)
                ) { Text("Load Playlist") }
            },
            dismissButton = {
                TextButton(onClick = { m3uDialogOpen = false }) { Text("Cancel", color = AlaguColors.TextSecondary) }
            }
        )
    }

    if (pinDialogOpen) {
        AlertDialog(
            onDismissRequest = { pinDialogOpen = false },
            containerColor = AlaguColors.SurfaceElevated,
            title = { Text("Change Profile PIN", color = Color.White, fontFamily = AlaguSans, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newPinInput,
                    onValueChange = { if (it.length <= 6) newPinInput = it },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    label = { Text("New PIN (4-6 digits)") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPinInput.length >= 4) {
                            scope.launch { settingsStore.updatePin(newPinInput) }
                            Toast.makeText(context, "PIN updated", Toast.LENGTH_SHORT).show()
                            pinDialogOpen = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlaguColors.Crimson)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { pinDialogOpen = false }) { Text("Cancel", color = AlaguColors.TextSecondary) }
            }
        )
    }

    if (aboutOpen) {
        AlertDialog(
            onDismissRequest = { aboutOpen = false },
            containerColor = AlaguColors.SurfaceElevated,
            title = { Text("Alagu Cloud TV (AL TV)", color = Color.White, fontFamily = AlaguSans, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Alagu Cloud TV is an open-source M3U/HLS player. It does not host or provide any media streams. Live channel lists are loaded from iptv-org or your custom M3U URL.",
                    fontFamily = AlaguSans,
                    color = AlaguColors.TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = { aboutOpen = false },
                    colors = ButtonDefaults.buttonColors(containerColor = AlaguColors.Crimson)
                ) { Text("Close") }
            }
        )
    }
}

@Composable
private fun SettingSection(title: String) {
    Text(
        text = title.uppercase(),
        fontFamily = AlaguSans,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 0.08.sp,
        color = AlaguColors.Crimson,
        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
    )
}

@Composable
private fun SettingRow(title: String, subtitle: String, value: String, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(if (focused) Color(0xFF282828) else AlaguColors.SurfaceElevated)
            .border(
                BorderStroke(if (focused) 2.dp else 1.dp, if (focused) Color.White else AlaguColors.BorderSubtle),
                RoundedCornerShape(4.dp)
            )
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontFamily = AlaguSans, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.White)
            Text(subtitle, fontFamily = AlaguSans, fontSize = 12.sp, color = if (focused) AlaguColors.TextSecondary else AlaguColors.TextMuted)
        }
        Text(value, fontFamily = AlaguSans, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (focused) Color.White else AlaguColors.TextSecondary)
    }
}

@Composable
fun SourcePickerDialog(
    activeSourceId: String,
    onDismiss: () -> Unit,
    onSelectSource: (PlaylistSource) -> Unit
) {
    val initialFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { initialFocus.requestFocus() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AlaguColors.SurfaceElevated,
        title = { Text("Country & Language", color = Color.White, fontFamily = AlaguSans, fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(
                modifier = Modifier.height(340.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item { SettingSection("By Country") }
                items(PlaylistCatalog.countrySources) { src ->
                    val isSelected = src.id == activeSourceId
                    val isFirstFallback = src.id == PlaylistCatalog.countrySources.first().id &&
                        PlaylistCatalog.allSources.none { it.id == activeSourceId }
                    SourceRow(
                        source = src,
                        selected = isSelected,
                        modifier = if (isSelected || isFirstFallback) Modifier.focusRequester(initialFocus) else Modifier,
                        onClick = { onSelectSource(src) }
                    )
                }
                item { SettingSection("By Language") }
                items(PlaylistCatalog.languageSources) { src ->
                    val isSelected = src.id == activeSourceId
                    SourceRow(
                        source = src,
                        selected = isSelected,
                        modifier = if (isSelected) Modifier.focusRequester(initialFocus) else Modifier,
                        onClick = { onSelectSource(src) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = AlaguColors.TextSecondary) }
        }
    )
}

@Composable
private fun SourceRow(
    source: PlaylistSource,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(
                when {
                    focused -> Color(0xFF2B2B2B)
                    selected -> Color(0x33E50914)
                    else -> AlaguColors.Obsidian
                }
            )
            .border(
                BorderStroke(if (focused) 2.dp else 1.dp, if (focused) Color.White else Color.Transparent),
                RoundedCornerShape(4.dp)
            )
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(source.label, fontFamily = AlaguSans, fontSize = 14.sp, color = Color.White)
        if (selected) Icon(Icons.Default.Check, contentDescription = null, tint = AlaguColors.Crimson, modifier = Modifier.size(16.dp))
    }
}

@Composable
fun SendToTvDialog(
    devices: List<DiscoveredTvDevice>,
    onDismiss: () -> Unit,
    onPickDevice: (DiscoveredTvDevice) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AlaguColors.SurfaceElevated,
        title = { Text("Send to TV (Wi-Fi)", color = Color.White, fontFamily = AlaguSans, fontWeight = FontWeight.Bold) },
        text = {
            if (devices.isEmpty()) {
                Text(
                    "Searching for Alagu Cloud TV on your local Wi-Fi network...",
                    fontFamily = AlaguSans,
                    fontSize = 13.sp,
                    color = AlaguColors.TextSecondary
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    devices.forEach { dev ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(AlaguColors.Obsidian)
                                .clickable { onPickDevice(dev) }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(dev.serviceName, color = Color.White, fontFamily = AlaguSans, fontWeight = FontWeight.SemiBold)
                            Text("Tap to Play", color = AlaguColors.Crimson, fontFamily = AlaguSans, fontSize = 12.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = AlaguColors.TextSecondary) }
        }
    )
}
