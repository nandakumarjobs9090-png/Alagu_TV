package com.local.tamiltv.ui

import android.app.Application
import android.os.Build
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.local.tamiltv.audio.StartupChime
import com.local.tamiltv.data.Channel
import com.local.tamiltv.data.M3uRepository
import com.local.tamiltv.data.PlaylistCatalog
import com.local.tamiltv.data.PlaylistSource
import com.local.tamiltv.data.local.AppDatabase
import com.local.tamiltv.data.local.AppSettings
import com.local.tamiltv.data.local.DeadUrlEntity
import com.local.tamiltv.data.local.FavoriteEntity
import com.local.tamiltv.data.local.HiddenUrlEntity
import com.local.tamiltv.data.local.ProfileEntity
import com.local.tamiltv.data.local.RecentWatchEntity
import com.local.tamiltv.data.local.SettingsStore
import com.local.tamiltv.network.OtaUpdater
import com.local.tamiltv.network.UpdateInfo
import com.local.tamiltv.network.UpdateInstallResult
import com.local.tamiltv.network.nsd.DiscoveredTvDevice
import com.local.tamiltv.network.nsd.SendToTvManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab { HOME, LIVE_TV, MY_LIST }

class AlaguViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.get(application)
    private val profileDao = db.profileDao()
    private val libraryDao = db.libraryDao()
    val settingsStore = SettingsStore(application)

    private val _introDone = MutableStateFlow(false)
    val introDone: StateFlow<Boolean> = _introDone

    private val _activeProfile = MutableStateFlow<ProfileEntity?>(null)
    val activeProfile: StateFlow<ProfileEntity?> = _activeProfile

    private val _activeTab = MutableStateFlow(MainTab.HOME)
    val activeTab: StateFlow<MainTab> = _activeTab

    private val _activeCategory = MutableStateFlow("All Channels")
    val activeCategory: StateFlow<String> = _activeCategory

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _rawChannels = MutableStateFlow<List<Channel>>(emptyList())
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _loadError = MutableStateFlow<String?>(null)
    val loadError: StateFlow<String?> = _loadError

    private val _playingChannel = MutableStateFlow<Channel?>(null)
    val playingChannel: StateFlow<Channel?> = _playingChannel

    private val _lastWatchedChannelId = MutableStateFlow<String?>(null)
    val lastWatchedChannelId: StateFlow<String?> = _lastWatchedChannelId

    private val _searchTrigger = MutableStateFlow(0)
    val searchTrigger: StateFlow<Int> = _searchTrigger

    private val _guideChannel = MutableStateFlow<Channel?>(null)
    val guideChannel: StateFlow<Channel?> = _guideChannel

    private val _settingsOpen = MutableStateFlow(false)
    val settingsOpen: StateFlow<Boolean> = _settingsOpen

    private val _updateAvailable = MutableStateFlow<UpdateInfo?>(null)
    val updateAvailable: StateFlow<UpdateInfo?> = _updateAvailable

    private val _updateStatusText = MutableStateFlow<String?>(null)
    val updateStatusText: StateFlow<String?> = _updateStatusText

    val settings: StateFlow<AppSettings> = settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val profiles: StateFlow<List<ProfileEntity>> = profileDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val favoriteUrls: StateFlow<Set<String>> = combine(libraryDao.observeFavorites()) { it[0].toSet() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val recentWatches: StateFlow<List<RecentWatchEntity>> = libraryDao.observeRecent()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val deadUrls: StateFlow<Set<String>> = combine(libraryDao.observeDead()) { it[0].toSet() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val hiddenUrls: StateFlow<Set<String>> = combine(libraryDao.observeHidden()) { it[0].toSet() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val visibleChannels: StateFlow<List<Channel>> = combine(
        _rawChannels,
        settings,
        deadUrls,
        hiddenUrls,
        _activeProfile
    ) { raw, cfg, dead, hidden, prof ->
        raw.filter { ch ->
            if (cfg.hideGeo && ch.isGeoBlocked) return@filter false
            if (cfg.autoHideDead && ch.streamUrl in dead) return@filter false
            if (ch.streamUrl in hidden) return@filter false
            if (prof?.isKids == true && ch.category !in listOf("Kids", "Education", "Music")) {
                return@filter false
            }
            true
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val nsdManager = SendToTvManager(application, viewModelScope) { type, url, title ->
        if (type == "m3u") {
            viewModelScope.launch {
                settingsStore.updateCustomM3u(url)
                loadSource(currentSource(), url)
                Toast.makeText(getApplication(), "Playlist updated from Phone", Toast.LENGTH_SHORT).show()
            }
        } else {
            val shared = Channel(
                id = "nsd_${url.hashCode()}",
                channelNumber = 999,
                name = title,
                logoUrl = "",
                streamUrl = url,
                country = "Wi-Fi Cast",
                countryCode = "TV",
                language = "Live",
                category = "Entertainment",
                resolution = "LIVE",
                currentProgram = "$title (Sent from Phone)",
                nextProgram = "Live Stream",
                programProgressPercent = 50
            )
            playChannel(shared)
            Toast.makeText(getApplication(), "Playing $title from Phone", Toast.LENGTH_SHORT).show()
        }
    }

    init {
        viewModelScope.launch {
            if (settingsStore.consumeLegacyDeadCleanupV84()) {
                libraryDao.clearDead()
            }
            seedDefaultProfiles()
            val cfg = settingsStore.settingsFlow.first()
            if (cfg.skipIntro) _introDone.value = true
            else StartupChime.play()

            val initialSourceId = cfg.sourceId.ifBlank {
                M3uRepository.detectDefaultSourceId().also { settingsStore.updateSourceId(it) }
            }
            val src = PlaylistCatalog.allSources.find { it.id == initialSourceId }
                ?: PlaylistCatalog.countrySources.first()
            loadSource(src, cfg.customM3uUrl)

            if (cfg.nsdEnabled) {
                nsdManager.startReceiver(Build.MODEL.take(12))
            }

            if (cfg.startupProfileId != "ask") {
                val all = profileDao.observeAll().first()
                all.find { it.id == cfg.startupProfileId }?.let {
                    selectProfile(it)
                }
            }

            // Optional: auto-resume last watched channel on launch
            if (cfg.autoPlayLastChannel) {
                val recent = libraryDao.observeRecent().first().firstOrNull()
                if (recent != null) {
                    val ch = visibleChannels.first { it.isNotEmpty() }.find { it.streamUrl == recent.streamUrl }
                    if (ch != null) playChannel(ch)
                }
            }
        }
    }

    private suspend fun seedDefaultProfiles() {
        profileDao.removeLegacyGrandparents()
        profileDao.insertAll(
            listOf(
                ProfileEntity("home", "Home", "#E50914", isKids = false, pinProtected = false, isCustom = false),
                ProfileEntity("kids", "Kids", "#46D369", isKids = true, pinProtected = false, isCustom = false),
                ProfileEntity("adults", "Adults", "#1D4ED8", isKids = false, pinProtected = false, isCustom = false)
            )
        )
    }

    fun finishIntro() {
        _introDone.value = true
    }

    fun selectProfile(profile: ProfileEntity) {
        _activeProfile.value = profile
        _activeCategory.value = if (profile.isKids) "Kids" else "All Channels"
        _activeTab.value = MainTab.HOME
    }

    fun switchProfile() {
        _activeProfile.value = null
        _settingsOpen.value = false
    }

    fun addCustomProfile(name: String, colorHex: String, isKids: Boolean, pinProtected: Boolean) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            profileDao.upsert(
                ProfileEntity(
                    id = "custom_${System.currentTimeMillis()}",
                    name = clean,
                    avatarHex = colorHex,
                    isKids = isKids,
                    pinProtected = pinProtected,
                    isCustom = true
                )
            )
        }
    }

    fun deleteCustomProfile(id: String) {
        viewModelScope.launch { profileDao.deleteCustom(id) }
    }

    fun currentSource(): PlaylistSource {
        val id = settings.value.sourceId
        return PlaylistCatalog.allSources.find { it.id == id } ?: PlaylistCatalog.countrySources.first()
    }

    fun selectSource(source: PlaylistSource) {
        viewModelScope.launch {
            settingsStore.updateSourceId(source.id)
            settingsStore.updateCustomM3u("")
            loadSource(source, "")
        }
    }

    fun saveCustomM3u(url: String) {
        viewModelScope.launch {
            settingsStore.updateCustomM3u(url.trim())
            loadSource(currentSource(), url.trim())
        }
    }

    fun loadSource(source: PlaylistSource, customUrl: String = settings.value.customM3uUrl) {
        viewModelScope.launch {
            _isLoading.value = true
            _loadError.value = null
            try {
                _rawChannels.value = M3uRepository.fetchPlaylist(source, customUrl)
            } catch (_: Exception) {
                _loadError.value = "Could not load ${source.label}. Check network and retry."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun setTab(tab: MainTab) {
        _activeTab.value = tab
        if (tab == MainTab.MY_LIST) _activeCategory.value = "Favorites"
        else if (tab == MainTab.HOME && _activeCategory.value == "Favorites") _activeCategory.value = "All Channels"
    }

    fun setCategory(cat: String) {
        _activeCategory.value = cat
    }

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun triggerSearch() {
        _searchTrigger.value++
    }

    fun playChannel(ch: Channel) {
        _guideChannel.value = null
        _lastWatchedChannelId.value = ch.id
        _playingChannel.value = ch
        viewModelScope.launch {
            libraryDao.upsertRecent(
                RecentWatchEntity(
                    streamUrl = ch.streamUrl,
                    channelName = ch.name,
                    logoUrl = ch.logoUrl,
                    category = ch.category,
                    watchedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun closePlayer() {
        _playingChannel.value = null
    }

    fun openGuide(ch: Channel?) {
        _guideChannel.value = ch
    }

    fun openSettings(open: Boolean) {
        _settingsOpen.value = open
    }

    fun toggleFavorite(ch: Channel) {
        viewModelScope.launch {
            if (ch.streamUrl in favoriteUrls.value) {
                libraryDao.removeFavorite(ch.streamUrl)
            } else {
                libraryDao.addFavorite(
                    FavoriteEntity(
                        streamUrl = ch.streamUrl,
                        profileId = _activeProfile.value?.id ?: "adults",
                        addedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun markDead(url: String) {
        viewModelScope.launch { libraryDao.markDead(DeadUrlEntity(url)) }
    }

    fun markAlive(url: String) {
        viewModelScope.launch { libraryDao.unmarkDead(url) }
    }

    fun resetDeadStreams() {
        viewModelScope.launch {
            libraryDao.clearDead()
            Toast.makeText(getApplication(), "Dead streams restored", Toast.LENGTH_SHORT).show()
        }
    }

    fun hideChannel(url: String) {
        viewModelScope.launch { libraryDao.hideUrl(HiddenUrlEntity(url)) }
    }

    fun unhideAllChannels() {
        viewModelScope.launch {
            libraryDao.clearHidden()
            Toast.makeText(getApplication(), "Hidden channels restored", Toast.LENGTH_SHORT).show()
        }
    }

    fun checkUpdatesManual() {
        viewModelScope.launch {
            _updateStatusText.value = "Checking for updates..."
            val info = OtaUpdater.checkForUpdate()
            if (info != null) {
                _updateStatusText.value = "Update v${info.versionName} available"
                _updateAvailable.value = info
            } else {
                _updateStatusText.value = "Up to date (v${com.local.tamiltv.BuildConfig.VERSION_NAME})"
                Toast.makeText(getApplication(), "You're on the latest v${com.local.tamiltv.BuildConfig.VERSION_NAME}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun dismissUpdate() {
        _updateAvailable.value = null
    }

    fun installUpdate(info: UpdateInfo) {
        viewModelScope.launch {
            _updateAvailable.value = null
            _updateStatusText.value = "Downloading v${info.versionName}..."
            val res = OtaUpdater.downloadAndInstall(getApplication(), info.apkUrl) { done, total ->
                val doneMb = String.format(java.util.Locale.US, "%.1f", done / (1024f * 1024f))
                _updateStatusText.value = if (total > 0) {
                    val totalMb = String.format(java.util.Locale.US, "%.1f", total / (1024f * 1024f))
                    "Downloading v${info.versionName}: $doneMb / $totalMb MB"
                } else {
                    "Downloading v${info.versionName}: $doneMb MB"
                }
            }
            when (res) {
                is UpdateInstallResult.LaunchedInstaller -> {
                    _updateStatusText.value = "Installer opened for v${info.versionName}"
                }
                is UpdateInstallResult.NeedsInstallPermission -> {
                    _updateStatusText.value = "Allow 'Install unknown apps', then tap Check again"
                    Toast.makeText(
                        getApplication(),
                        "Enable 'Install unknown apps' for Alagu Cloud TV, then tap Check for Updates again",
                        Toast.LENGTH_LONG
                    ).show()
                }
                is UpdateInstallResult.Failed -> {
                    _updateStatusText.value = "Update failed: ${res.reason}"
                    Toast.makeText(getApplication(), "Update failed: ${res.reason}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun sendStreamToTv(device: DiscoveredTvDevice, ch: Channel) {
        viewModelScope.launch {
            val ok = nsdManager.sendToDevice(device, "stream", ch.streamUrl, ch.name)
            Toast.makeText(
                getApplication(),
                if (ok) "Sent ${ch.name} to ${device.serviceName}" else "Failed to reach ${device.serviceName}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCleared() {
        nsdManager.stopReceiver()
        nsdManager.stopDiscovery()
        super.onCleared()
    }
}
