package com.local.tamiltv.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.tamiltv.data.Channel
import com.local.tamiltv.data.PlaylistCatalog
import com.local.tamiltv.data.PlaylistSource
import com.local.tamiltv.data.local.AppSettings
import com.local.tamiltv.data.local.ProfileEntity
import com.local.tamiltv.data.local.RecentWatchEntity
import com.local.tamiltv.theme.AlaguColors
import com.local.tamiltv.theme.AlaguSans
import com.local.tamiltv.ui.MainTab
import com.local.tamiltv.ui.components.AlaguRibbonLogo
import com.local.tamiltv.ui.components.ChannelGridCard
import com.local.tamiltv.ui.components.HeroBillboard
import com.local.tamiltv.ui.components.Top10RecentCard

@Composable
fun AdaptiveHomeScreen(
    isTv: Boolean,
    widthSizeClass: WindowWidthSizeClass,
    profile: ProfileEntity,
    activeTab: MainTab,
    activeCategory: String,
    searchQuery: String,
    channels: List<Channel>,
    recentWatches: List<RecentWatchEntity>,
    favoriteUrls: Set<String>,
    currentSource: PlaylistSource,
    settings: AppSettings,
    isLoading: Boolean,
    loadError: String?,
    lastWatchedChannelId: String?,
    isPlayerOpen: Boolean,
    searchTrigger: Int,
    onSelectTab: (MainTab) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onWatchLive: (Channel) -> Unit,
    onOpenGuide: (Channel) -> Unit,
    onOpenSourcePicker: () -> Unit,
    onOpenSendToTv: () -> Unit,
    onOpenSettings: () -> Unit,
    onSwitchProfile: () -> Unit
) {
    var searchOpen by remember { mutableStateOf(false) }
    val lastCardFocus = remember { FocusRequester() }
    var wasPlayerOpen by remember { mutableStateOf(isPlayerOpen) }

    LaunchedEffect(searchTrigger) {
        if (searchTrigger > 0) searchOpen = true
    }

    BackHandler(enabled = searchOpen) {
        searchOpen = false
        onSearchChange("")
    }

    LaunchedEffect(isPlayerOpen) {
        if (wasPlayerOpen && !isPlayerOpen && lastWatchedChannelId != null) {
            runCatching { lastCardFocus.requestFocus() }
        }
        wasPlayerOpen = isPlayerOpen
    }

    val recentChannels = remember(recentWatches, channels) {
        recentWatches.mapNotNull { r -> channels.find { it.streamUrl == r.streamUrl } }
    }
    val heroChannel = recentChannels.firstOrNull() ?: channels.firstOrNull()
    val top10List = remember(recentChannels, channels) {
        (if (recentChannels.isNotEmpty()) recentChannels else channels.take(10)).take(10)
    }

    val filteredChannels = remember(channels, activeCategory, searchQuery, favoriteUrls) {
        val q = searchQuery.trim().lowercase()
        channels.filter { ch ->
            val matchQ = q.isEmpty() ||
                ch.name.lowercase().contains(q) ||
                ch.category.lowercase().contains(q) ||
                ch.country.lowercase().contains(q)
            if (!matchQ) return@filter false
            when (activeCategory) {
                "All Channels" -> true
                "Favorites" -> ch.streamUrl in favoriteUrls
                else -> ch.category == activeCategory
            }
        }
    }

    val gridCols = when {
        isTv -> settings.tvGridCols.coerceIn(3, 4)
        widthSizeClass == WindowWidthSizeClass.Expanded -> 4
        widthSizeClass == WindowWidthSizeClass.Medium -> 3
        else -> 2
    }

    val useRail = isTv || widthSizeClass != WindowWidthSizeClass.Compact

    Scaffold(
        containerColor = AlaguColors.Obsidian,
        bottomBar = {
            if (!useRail) {
                NavigationBar(
                    containerColor = Color(0xF2121212),
                    tonalElevation = 0.dp
                ) {
                    val itemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        unselectedIconColor = AlaguColors.TextMuted,
                        unselectedTextColor = AlaguColors.TextMuted,
                        indicatorColor = Color(0x33E50914)
                    )
                    NavigationBarItem(
                        selected = activeTab == MainTab.HOME,
                        onClick = { onSelectTab(MainTab.HOME) },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home", fontFamily = AlaguSans, fontSize = 11.sp) },
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = activeTab == MainTab.LIVE_TV,
                        onClick = { onSelectTab(MainTab.LIVE_TV) },
                        icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Live TV") },
                        label = { Text("Live TV", fontFamily = AlaguSans, fontSize = 11.sp) },
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = activeTab == MainTab.MY_LIST,
                        onClick = { onSelectTab(MainTab.MY_LIST) },
                        icon = { Icon(Icons.Default.Favorite, contentDescription = "My List") },
                        label = { Text("My List", fontFamily = AlaguSans, fontSize = 11.sp) },
                        colors = itemColors
                    )
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (useRail) {
                NavigationRail(
                    containerColor = AlaguColors.PureBlack,
                    header = {
                        Box(Modifier.padding(top = 12.dp, bottom = 8.dp)) {
                            AlaguRibbonLogo(modifier = Modifier.size(34.dp))
                        }
                    },
                    modifier = Modifier.fillMaxHeight()
                ) {
                    val railColors = NavigationRailItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        unselectedIconColor = AlaguColors.TextMuted,
                        unselectedTextColor = AlaguColors.TextMuted,
                        indicatorColor = Color(0x33E50914)
                    )
                    NavigationRailItem(
                        selected = activeTab == MainTab.HOME,
                        onClick = { onSelectTab(MainTab.HOME) },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home", fontSize = 10.sp) },
                        colors = railColors
                    )
                    NavigationRailItem(
                        selected = activeTab == MainTab.LIVE_TV,
                        onClick = { onSelectTab(MainTab.LIVE_TV) },
                        icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Live TV") },
                        label = { Text("Live TV", fontSize = 10.sp) },
                        colors = railColors
                    )
                    NavigationRailItem(
                        selected = activeTab == MainTab.MY_LIST,
                        onClick = { onSelectTab(MainTab.MY_LIST) },
                        icon = { Icon(Icons.Default.Favorite, contentDescription = "My List") },
                        label = { Text("My List", fontSize = 10.sp) },
                        colors = railColors
                    )
                    NavigationRailItem(
                        selected = false,
                        onClick = onOpenSourcePicker,
                        icon = { Icon(Icons.Default.Place, contentDescription = "Region") },
                        label = { Text(currentSource.code, fontSize = 10.sp) },
                        colors = railColors
                    )
                    Spacer(Modifier.weight(1f))
                    NavigationRailItem(
                        selected = false,
                        onClick = onOpenSettings,
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                        label = { Text("Settings", fontSize = 10.sp) },
                        colors = railColors
                    )
                }
            }

            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                // Netflix-style Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AlaguColors.PureBlack)
                        .padding(horizontal = if (isTv) 24.dp else 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!useRail) {
                            AlaguRibbonLogo(modifier = Modifier.size(30.dp))
                        }
                        Text(
                            text = when (activeTab) {
                                MainTab.HOME -> "For ${profile.name}"
                                MainTab.LIVE_TV -> currentSource.label
                                MainTab.MY_LIST -> "My List"
                            },
                            fontFamily = AlaguSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Color.White
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (!useRail) {
                            Surface(
                                onClick = onOpenSourcePicker,
                                shape = RoundedCornerShape(4.dp),
                                color = AlaguColors.SurfaceElevated,
                                border = BorderStroke(1.dp, AlaguColors.BorderSubtle)
                            ) {
                                Text(
                                    text = currentSource.code,
                                    fontFamily = AlaguSans,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }

                        IconButton(onClick = { searchOpen = !searchOpen }) {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White)
                        }
                        IconButton(onClick = onOpenSendToTv) {
                            Icon(Icons.Default.Share, contentDescription = "Send to TV", tint = Color.White)
                        }
                        if (!useRail) {
                            IconButton(onClick = onOpenSettings) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.White)
                            }
                        }

                        val avatarBg = runCatching { Color(android.graphics.Color.parseColor(profile.avatarHex)) }
                            .getOrDefault(AlaguColors.Crimson)
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(avatarBg)
                                .clickable(onClick = onSwitchProfile),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profile.name.take(1).uppercase(),
                                fontFamily = AlaguSans,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                if (searchOpen) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AlaguColors.PureBlack)
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            singleLine = true,
                            placeholder = { Text("Search channels...", color = AlaguColors.TextMuted) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchChange("") }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.White)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AlaguColors.Crimson)
                    }
                } else if (loadError != null && channels.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(loadError, color = AlaguColors.Crimson, fontFamily = AlaguSans)
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(gridCols),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // 1. Hero Billboard (Home tab only, no search)
                        if (activeTab == MainTab.HOME && searchQuery.isBlank() && heroChannel != null) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                HeroBillboard(
                                    channel = heroChannel,
                                    isRecent = recentChannels.isNotEmpty(),
                                    isTv = isTv,
                                    onWatchLive = onWatchLive,
                                    onOpenGuide = onOpenGuide
                                )
                            }
                        }

                        // 2. Top 10 Recently Watched (Horizontal swipe row ONLY)
                        if (activeTab == MainTab.HOME && searchQuery.isBlank() && top10List.isNotEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Column(modifier = Modifier.padding(top = 6.dp, bottom = 8.dp)) {
                                    Text(
                                        text = if (recentChannels.isNotEmpty()) {
                                            "Top 10 Recently Watched"
                                        } else {
                                            "Top 10 Live Channels"
                                        },
                                        fontFamily = AlaguSans,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = if (isTv) 24.dp else 14.dp, vertical = 8.dp)
                                    )
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = if (isTv) 24.dp else 14.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        itemsIndexed(top10List, key = { _, ch -> "top_${ch.id}" }) { idx, ch ->
                                            Top10RecentCard(
                                                rank = idx + 1,
                                                channel = ch,
                                                onClick = { onWatchLive(ch) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 3. Category Tabs directly above vertical up-to-down grid
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Column(modifier = Modifier.padding(top = 8.dp)) {
                                Text(
                                    text = "$activeCategory (${filteredChannels.size})",
                                    fontFamily = AlaguSans,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = if (isTv) 24.dp else 14.dp, vertical = 6.dp)
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = if (isTv) 24.dp else 14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(PlaylistCatalog.categories) { cat ->
                                        val selected = activeCategory == cat
                                        Surface(
                                            onClick = { onSelectCategory(cat) },
                                            shape = RoundedCornerShape(4.dp),
                                            color = if (selected) Color.White else AlaguColors.SurfaceElevated,
                                            border = BorderStroke(1.dp, if (selected) Color.White else AlaguColors.BorderSubtle)
                                        ) {
                                            Text(
                                                text = cat,
                                                fontFamily = AlaguSans,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.sp,
                                                color = if (selected) Color.Black else AlaguColors.TextSecondary,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 4. Vertical Up-to-Down Channel Grid
                        items(
                            items = filteredChannels,
                            key = { ch -> "grid_${ch.id}" }
                        ) { ch ->
                            val isLast = ch.id == lastWatchedChannelId
                            Box(modifier = Modifier.padding(horizontal = if (isTv) 6.dp else 4.dp)) {
                                ChannelGridCard(
                                    channel = ch,
                                    textSp = settings.cardTextSp,
                                    onClick = { onWatchLive(ch) },
                                    modifier = if (isLast) Modifier.focusRequester(lastCardFocus) else Modifier
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
