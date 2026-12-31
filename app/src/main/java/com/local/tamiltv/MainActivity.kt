package com.local.tamiltv

import android.app.PictureInPictureParams
import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.util.Rational
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.local.tamiltv.theme.AlaguColors
import com.local.tamiltv.theme.AlaguSans
import com.local.tamiltv.theme.AlaguTheme
import com.local.tamiltv.ui.AlaguViewModel
import com.local.tamiltv.ui.home.AdaptiveHomeScreen
import com.local.tamiltv.ui.home.ChannelGuideDialog
import com.local.tamiltv.ui.home.SendToTvDialog
import com.local.tamiltv.ui.home.SettingsScreen
import com.local.tamiltv.ui.home.SourcePickerDialog
import com.local.tamiltv.ui.intro.BrandIntroScreen
import com.local.tamiltv.ui.intro.ProfileGateScreen
import com.local.tamiltv.ui.player.HlsPlayerScreen

class MainActivity : ComponentActivity() {
    private val vm: AlaguViewModel by viewModels()

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val uiModeMgr = getSystemService(Context.UI_MODE_SERVICE) as UiModeManager
        val isTv = uiModeMgr.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION

        setContent {
            val windowSize = calculateWindowSizeClass(this)
            val introDone by vm.introDone.collectAsState()
            val profiles by vm.profiles.collectAsState()
            val activeProfile by vm.activeProfile.collectAsState()
            val activeTab by vm.activeTab.collectAsState()
            val activeCategory by vm.activeCategory.collectAsState()
            val searchQuery by vm.searchQuery.collectAsState()
            val channels by vm.visibleChannels.collectAsState()
            val recentWatches by vm.recentWatches.collectAsState()
            val favoriteUrls by vm.favoriteUrls.collectAsState()
            val settings by vm.settings.collectAsState()
            val isLoading by vm.isLoading.collectAsState()
            val loadError by vm.loadError.collectAsState()
            val playingChannel by vm.playingChannel.collectAsState()
            val lastWatchedChannelId by vm.lastWatchedChannelId.collectAsState()
            val searchTrigger by vm.searchTrigger.collectAsState()
            val guideChannel by vm.guideChannel.collectAsState()
            val settingsOpen by vm.settingsOpen.collectAsState()
            val deadUrls by vm.deadUrls.collectAsState()
            val hiddenUrls by vm.hiddenUrls.collectAsState()
            val updateInfo by vm.updateAvailable.collectAsState()
            val updateStatusText by vm.updateStatusText.collectAsState()
            val nsdDevices by vm.nsdManager.devices.collectAsState()

            val scope = rememberCoroutineScope()
            var sourcePickerOpen by remember { mutableStateOf(false) }
            var sendToTvOpen by remember { mutableStateOf(false) }
            var kidsExitPinOpen by remember { mutableStateOf(false) }
            var kidsExitPinInput by remember { mutableStateOf("") }
            var kidsExitPinError by remember { mutableStateOf("") }
            var kidsExitPinHint by remember { mutableStateOf(false) }

            fun requestProfileSwitch() {
                if (activeProfile?.isKids == true) {
                    kidsExitPinInput = ""
                    kidsExitPinError = ""
                    kidsExitPinOpen = true
                    scope.launch { kidsExitPinHint = vm.settingsStore.consumeDailyPinHint() }
                } else {
                    vm.switchProfile()
                }
            }

            DisposableEffect(playingChannel != null) {
                if (playingChannel != null) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
                onDispose {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            AlaguTheme {
                when {
                    !introDone -> {
                        BrandIntroScreen(onComplete = { vm.finishIntro() })
                    }

                    activeProfile == null -> {
                        ProfileGateScreen(
                            profiles = profiles,
                            currentPin = settings.pin,
                            onConsumePinHint = { vm.settingsStore.consumeDailyPinHint() },
                            onSelectProfile = { vm.selectProfile(it) },
                            onAddProfile = { name, hex, kids, pinLock ->
                                vm.addCustomProfile(name, hex, kids, pinLock)
                            },
                            onDeleteCustomProfile = { vm.deleteCustomProfile(it) }
                        )
                    }

                    settingsOpen -> {
                        BackHandler { vm.openSettings(false) }
                        SettingsScreen(
                            profile = activeProfile!!,
                            settings = settings,
                            settingsStore = vm.settingsStore,
                            deadCount = deadUrls.size,
                            hiddenCount = hiddenUrls.size,
                            updateStatusText = updateStatusText,
                            onBack = { vm.openSettings(false) },
                            onResetDead = { vm.resetDeadStreams() },
                            onUnhideAll = { vm.unhideAllChannels() },
                            onSaveCustomM3u = { vm.saveCustomM3u(it) },
                            onCheckUpdates = { vm.checkUpdatesManual() },
                            onSwitchProfile = { requestProfileSwitch() }
                        )
                    }

                    else -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AdaptiveHomeScreen(
                                isTv = isTv,
                                widthSizeClass = windowSize.widthSizeClass,
                                profile = activeProfile!!,
                                activeTab = activeTab,
                                activeCategory = activeCategory,
                                searchQuery = searchQuery,
                                channels = channels,
                                recentWatches = recentWatches,
                                favoriteUrls = favoriteUrls,
                                currentSource = vm.currentSource(),
                                settings = settings,
                                isLoading = isLoading,
                                loadError = loadError,
                                lastWatchedChannelId = lastWatchedChannelId,
                                isPlayerOpen = playingChannel != null,
                                searchTrigger = searchTrigger,
                                onSelectTab = { vm.setTab(it) },
                                onSelectCategory = { vm.setCategory(it) },
                                onSearchChange = { vm.setSearchQuery(it) },
                                onWatchLive = { vm.playChannel(it) },
                                onOpenGuide = { vm.openGuide(it) },
                                onOpenSourcePicker = { sourcePickerOpen = true },
                                onOpenSendToTv = {
                                    vm.nsdManager.startDiscovery()
                                    sendToTvOpen = true
                                },
                                onOpenSettings = { vm.openSettings(true) },
                                onSwitchProfile = { requestProfileSwitch() }
                            )

                            playingChannel?.let { currentPlaying ->
                                BackHandler { vm.closePlayer() }
                                HlsPlayerScreen(
                                    channel = currentPlaying,
                                    channels = channels,
                                    isTv = isTv,
                                    isFavorite = currentPlaying.streamUrl in favoriteUrls,
                                    initialAspectMode = settings.aspectMode,
                                    autoSkipDeadOnZap = settings.autoHideDead,
                                    onClose = { vm.closePlayer() },
                                    onSelectChannel = { vm.playChannel(it) },
                                    onToggleFavorite = { vm.toggleFavorite(it) },
                                    onEnterPip = { enterPipIfPossible() },
                                    onOpenSendToTv = {
                                        vm.nsdManager.startDiscovery()
                                        sendToTvOpen = true
                                    },
                                    onStreamFailed = { vm.markDead(it) },
                                    onStreamAlive = { vm.markAlive(it) }
                                )
                            }
                        }
                    }
                }

                guideChannel?.let { ch ->
                    ChannelGuideDialog(
                        channel = ch,
                        isFavorite = ch.streamUrl in favoriteUrls,
                        onDismiss = { vm.openGuide(null) },
                        onWatchLive = { vm.playChannel(it) },
                        onToggleFavorite = { vm.toggleFavorite(it) },
                        onHideChannel = { vm.hideChannel(it) },
                        onSendToTv = {
                            vm.nsdManager.startDiscovery()
                            sendToTvOpen = true
                        }
                    )
                }

                if (sourcePickerOpen) {
                    SourcePickerDialog(
                        activeSourceId = vm.currentSource().id,
                        onDismiss = { sourcePickerOpen = false },
                        onSelectSource = { src ->
                            vm.selectSource(src)
                            sourcePickerOpen = false
                        }
                    )
                }

                if (sendToTvOpen) {
                    val targetChannel = playingChannel ?: guideChannel ?: channels.firstOrNull()
                    SendToTvDialog(
                        devices = nsdDevices,
                        onDismiss = {
                            vm.nsdManager.stopDiscovery()
                            sendToTvOpen = false
                        },
                        onPickDevice = { dev ->
                            if (targetChannel != null) vm.sendStreamToTv(dev, targetChannel)
                            vm.nsdManager.stopDiscovery()
                            sendToTvOpen = false
                        }
                    )
                }

                if (kidsExitPinOpen) {
                    AlertDialog(
                        onDismissRequest = { kidsExitPinOpen = false },
                        containerColor = AlaguColors.SurfaceElevated,
                        title = {
                            Text("Enter PIN to Exit Kids", color = Color.White, fontFamily = AlaguSans, fontWeight = FontWeight.Bold)
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = kidsExitPinInput,
                                    onValueChange = { if (it.length <= 6) kidsExitPinInput = it },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    placeholder = { Text("PIN", color = AlaguColors.TextMuted) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (kidsExitPinError.isNotEmpty()) {
                                    Text(kidsExitPinError, color = AlaguColors.Crimson, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                } else if (kidsExitPinHint) {
                                    Text("Default PIN: 1234", color = AlaguColors.TextMuted, fontSize = 12.sp)
                                }
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    if (kidsExitPinInput == settings.pin) {
                                        kidsExitPinOpen = false
                                        vm.switchProfile()
                                    } else {
                                        kidsExitPinError = "Incorrect PIN"
                                        kidsExitPinInput = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AlaguColors.Crimson)
                            ) { Text("Unlock") }
                        },
                        dismissButton = {
                            TextButton(onClick = { kidsExitPinOpen = false }) { Text("Cancel", color = AlaguColors.TextSecondary) }
                        }
                    )
                }

                updateInfo?.let { info ->
                    AlertDialog(
                        onDismissRequest = { vm.dismissUpdate() },
                        containerColor = AlaguColors.SurfaceElevated,
                        title = {
                            Text("Update v${info.versionName} Available", color = Color.White, fontFamily = AlaguSans, fontWeight = FontWeight.Bold)
                        },
                        text = {
                            Text(info.notes, color = AlaguColors.TextSecondary, fontFamily = AlaguSans)
                        },
                        confirmButton = {
                            Button(
                                onClick = { vm.installUpdate(info) },
                                colors = ButtonDefaults.buttonColors(containerColor = AlaguColors.Crimson)
                            ) { Text("Update Now") }
                        },
                        dismissButton = {
                            TextButton(onClick = { vm.dismissUpdate() }) { Text("Later", color = AlaguColors.TextSecondary) }
                        }
                    )
                }
            }
        }
    }

    private fun enterPipIfPossible() {
        val params = PictureInPictureParams.Builder()
            .setAspectRatio(Rational(16, 9))
            .build()
        enterPictureInPictureMode(params)
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (vm.playingChannel.value != null && vm.settings.value.autoPip) {
            enterPipIfPossible()
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_SEARCH || keyCode == KeyEvent.KEYCODE_ASSIST) {
            vm.triggerSearch()
            return true
        }
        val current = vm.playingChannel.value
        val list = vm.visibleChannels.value
        if (current != null && list.isNotEmpty()) {
            val idx = list.indexOfFirst { it.id == current.id }.coerceAtLeast(0)
            when (keyCode) {
                KeyEvent.KEYCODE_CHANNEL_UP -> {
                    vm.playChannel(list[(idx + 1) % list.size])
                    return true
                }
                KeyEvent.KEYCODE_CHANNEL_DOWN -> {
                    vm.playChannel(list[(idx - 1 + list.size) % list.size])
                    return true
                }
            }
        }
        return super.onKeyDown(keyCode, event)
    }
}
