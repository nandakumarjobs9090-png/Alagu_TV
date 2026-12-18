package com.local.tamiltv;

import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.media3.common.AudioAttributes;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.session.LibraryResult;
import androidx.media3.session.MediaLibraryService;
import androidx.media3.session.MediaSession;
import androidx.media3.session.MediaSession.MediaItemsWithStartPosition;

import com.google.common.collect.ImmutableList;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Android Auto & Bluetooth Car Audio MediaLibraryService for Alagu TV (AL TV).
 * Plays live TV/radio audio streams safely without video rendering while driving.
 */
public class AlaguAutoMediaService extends MediaLibraryService {

    private static final String ROOT_ID = "alagu_root";
    private static final String CAT_FAVS = "cat_favs";
    private static final String CAT_NEWS = "cat_news";
    private static final String CAT_MUSIC = "cat_music";
    private static final String CAT_RECENT = "cat_recent";
    private static final String CAT_ALL = "cat_all";

    private ExoPlayer player;
    private MediaLibrarySession session;

    private final List<ChannelEntry> allChannels = new ArrayList<>();
    private final Map<String, ChannelEntry> byId = new LinkedHashMap<>();
    private final Map<String, List<ChannelEntry>> folders = new HashMap<>();

    private static class ChannelEntry {
        final String id;
        final String name;
        final String group;
        final String logo;
        final String url;

        ChannelEntry(String id, String name, String group, String logo, String url) {
            this.id = id;
            this.name = name;
            this.group = group;
            this.logo = logo;
            this.url = url;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        loadChannels();

        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .build();

        DefaultHttpDataSource.Factory httpFactory = new DefaultHttpDataSource.Factory()
                .setUserAgent("AlaguTV-Android")
                .setAllowCrossProtocolRedirects(true)
                .setConnectTimeoutMs(8000)
                .setReadTimeoutMs(10000);

        player = new ExoPlayer.Builder(this)
                .setMediaSourceFactory(new DefaultMediaSourceFactory(this).setDataSourceFactory(httpFactory))
                .setAudioAttributes(audioAttributes, true)
                .setHandleAudioBecomingNoisy(true)
                .build();

        player.addListener(new Player.Listener() {
            @Override
            public void onPlaybackStateChanged(int playbackState) {
                Log.d("AlaguAuto", "state=" + playbackState + " playWhenReady=" + player.getPlayWhenReady());
            }

            @Override
            public void onPlayerError(@NonNull PlaybackException error) {
                Log.e("AlaguAuto", "playerError: " + error.getMessage(), error);
                if (player.hasNextMediaItem()) {
                    player.seekToNextMediaItem();
                    player.prepare();
                    player.play();
                }
            }
        });

        // Audio-only mode for Android Auto safety and battery efficiency
        player.setTrackSelectionParameters(
                player.getTrackSelectionParameters()
                        .buildUpon()
                        .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, true)
                        .build());

        session = new MediaLibrarySession.Builder(this, player, new LibraryCallback())
                .build();
    }

    @Nullable
    @Override
    public MediaLibrarySession onGetSession(@NonNull MediaSession.ControllerInfo controllerInfo) {
        return session;
    }

    @Override
    public void onDestroy() {
        if (session != null) {
            session.release();
            session = null;
        }
        if (player != null) {
            player.release();
            player = null;
        }
        super.onDestroy();
    }

    private synchronized void loadChannels() {
        allChannels.clear();
        byId.clear();
        folders.clear();

        List<ChannelEntry> parsed = new ArrayList<>();
        File[] cached = getFilesDir().listFiles((dir, name) -> name.endsWith(".m3u"));
        if (cached != null && cached.length > 0) {
            for (File f : cached) {
                try (InputStream is = new FileInputStream(f)) {
                    parseM3u(is, parsed);
                } catch (Exception ignored) {
                }
            }
        }
        if (parsed.isEmpty()) {
            try (InputStream is = getAssets().open("tamil_iptv.m3u")) {
                parseM3u(is, parsed);
            } catch (Exception ignored) {
            }
        }

        // Deduplicate by URL
        Set<String> seenUrls = new HashSet<>();
        for (ChannelEntry c : parsed) {
            if (seenUrls.add(c.url)) {
                allChannels.add(c);
                byId.put(c.id, c);
            }
        }

        SharedPreferences prefs = getSharedPreferences("naiptv_prefs_v3", MODE_PRIVATE);
        Set<String> favUrls = new HashSet<>();
        favUrls.addAll(prefs.getStringSet("favs_adults", new HashSet<>()));
        favUrls.addAll(prefs.getStringSet("favs_grandparents", new HashSet<>()));

        String recentRaw = prefs.getString("recent_adults", "");
        Set<String> recentUrls = new HashSet<>();
        if (recentRaw != null && !recentRaw.isEmpty()) {
            for (String u : recentRaw.split("\\|")) {
                if (!u.isEmpty()) recentUrls.add(u);
            }
        }

        List<ChannelEntry> favs = new ArrayList<>();
        List<ChannelEntry> news = new ArrayList<>();
        List<ChannelEntry> music = new ArrayList<>();
        List<ChannelEntry> recent = new ArrayList<>();

        for (ChannelEntry c : allChannels) {
            if (favUrls.contains(c.url)) favs.add(c);
            if (recentUrls.contains(c.url)) recent.add(c);
            String g = c.group.toLowerCase(Locale.ROOT);
            String n = c.name.toLowerCase(Locale.ROOT);
            if (g.contains("news") || n.contains("news")) news.add(c);
            if (g.contains("music") || n.contains("music") || n.contains("isai") || n.contains("radio")) {
                music.add(c);
            }
        }

        folders.put(CAT_FAVS, favs);
        folders.put(CAT_NEWS, news);
        folders.put(CAT_MUSIC, music);
        folders.put(CAT_RECENT, recent);
        folders.put(CAT_ALL, allChannels);
    }

    private void parseM3u(InputStream is, List<ChannelEntry> out) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(is));
        String line;
        String name = null;
        String group = "Live TV";
        String logo = "";
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.startsWith("#EXTINF")) {
                int comma = line.lastIndexOf(',');
                name = comma >= 0 ? line.substring(comma + 1).trim() : "Channel";
                group = extractAttr(line, "group-title");
                if (group.isEmpty()) group = "Live TV";
                logo = extractAttr(line, "tvg-logo");
            } else if (!line.isEmpty() && !line.startsWith("#") && name != null) {
                String id = "ch_" + Math.abs(line.hashCode());
                out.add(new ChannelEntry(id, name, group, logo, line));
                name = null;
                group = "Live TV";
                logo = "";
            }
        }
    }

    private String extractAttr(String line, String attr) {
        String key = attr + "=\"";
        int idx = line.indexOf(key);
        if (idx < 0) return "";
        int start = idx + key.length();
        int end = line.indexOf('"', start);
        return end > start ? line.substring(start, end).trim() : "";
    }

    private MediaItem buildFolderItem(String id, String title, String subtitle) {
        MediaMetadata meta = new MediaMetadata.Builder()
                .setTitle(title)
                .setSubtitle(subtitle)
                .setIsBrowsable(true)
                .setIsPlayable(false)
                .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_MIXED)
                .build();
        return new MediaItem.Builder()
                .setMediaId(id)
                .setMediaMetadata(meta)
                .build();
    }

    private MediaItem buildChannelItem(ChannelEntry c) {
        MediaMetadata.Builder mb = new MediaMetadata.Builder()
                .setTitle(c.name)
                .setArtist("Alagu TV • " + c.group)
                .setSubtitle(c.group + " (Audio)")
                .setIsBrowsable(false)
                .setIsPlayable(true)
                .setMediaType(MediaMetadata.MEDIA_TYPE_RADIO_STATION);
        if (!c.logo.isEmpty()) {
            try {
                mb.setArtworkUri(Uri.parse(c.logo));
            } catch (Exception ignored) {
            }
        }
        return new MediaItem.Builder()
                .setMediaId(c.id)
                .setUri(c.url)
                .setMediaMetadata(mb.build())
                .build();
    }

    private class LibraryCallback implements MediaLibrarySession.Callback {

        @NonNull
        @Override
        public ListenableFuture<LibraryResult<MediaItem>> onGetLibraryRoot(
                @NonNull MediaLibrarySession session,
                @NonNull MediaSession.ControllerInfo browser,
                @Nullable LibraryParams params) {
            return Futures.immediateFuture(
                    LibraryResult.ofItem(buildFolderItem(ROOT_ID, "Alagu TV", "AL TV Audio"), params));
        }

        @NonNull
        @Override
        public ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> onGetChildren(
                @NonNull MediaLibrarySession session,
                @NonNull MediaSession.ControllerInfo browser,
                @NonNull String parentId,
                int page,
                int pageSize,
                @Nullable LibraryParams params) {
            loadChannels();
            ImmutableList.Builder<MediaItem> list = ImmutableList.builder();
            if (ROOT_ID.equals(parentId)) {
                List<ChannelEntry> favs = folders.get(CAT_FAVS);
                List<ChannelEntry> news = folders.get(CAT_NEWS);
                List<ChannelEntry> music = folders.get(CAT_MUSIC);
                List<ChannelEntry> recent = folders.get(CAT_RECENT);
                if (favs != null && !favs.isEmpty()) {
                    list.add(buildFolderItem(CAT_FAVS, "Favorites (" + favs.size() + ")", "Saved channels"));
                }
                if (news != null && !news.isEmpty()) {
                    list.add(buildFolderItem(CAT_NEWS, "News (" + news.size() + ")", "Live news audio"));
                }
                if (music != null && !music.isEmpty()) {
                    list.add(buildFolderItem(CAT_MUSIC, "Music & Radio (" + music.size() + ")", "Live music channels"));
                }
                if (recent != null && !recent.isEmpty()) {
                    list.add(buildFolderItem(CAT_RECENT, "Recently Played (" + recent.size() + ")", "Quick resume"));
                }
                list.add(buildFolderItem(CAT_ALL, "All Channels (" + allChannels.size() + ")", "Full playlist"));
            } else {
                List<ChannelEntry> items = folders.getOrDefault(parentId, allChannels);
                int maxItems = Math.min(items.size(), 80);
                int start = Math.max(0, page * pageSize);
                int end = Math.min(maxItems, start + Math.max(1, Math.min(pageSize, 80)));
                for (int i = start; i < end; i++) {
                    list.add(buildChannelItem(items.get(i)));
                }
                Log.d("AlaguAuto", "onGetChildren(" + parentId + ") -> " + (end - start));
            }
            return Futures.immediateFuture(LibraryResult.ofItemList(list.build(), params));
        }

        @NonNull
        @Override
        public ListenableFuture<LibraryResult<MediaItem>> onGetItem(
                @NonNull MediaLibrarySession session,
                @NonNull MediaSession.ControllerInfo browser,
                @NonNull String mediaId) {
            ChannelEntry c = byId.get(mediaId);
            if (c != null) {
                return Futures.immediateFuture(LibraryResult.ofItem(buildChannelItem(c), null));
            }
            return Futures.immediateFuture(LibraryResult.ofError(LibraryResult.RESULT_ERROR_BAD_VALUE));
        }

        @NonNull
        @Override
        public ListenableFuture<List<MediaItem>> onAddMediaItems(
                @NonNull MediaSession mediaSession,
                @NonNull MediaSession.ControllerInfo controller,
                @NonNull List<MediaItem> mediaItems) {
            List<MediaItem> resolved = new ArrayList<>();
            for (MediaItem item : mediaItems) {
                ChannelEntry c = byId.get(item.mediaId);
                if (c != null) {
                    resolved.add(buildChannelItem(c));
                } else if (item.localConfiguration != null) {
                    resolved.add(item);
                }
            }
            return Futures.immediateFuture(resolved);
        }

        @NonNull
        @Override
        public ListenableFuture<MediaItemsWithStartPosition> onSetMediaItems(
                @NonNull MediaSession mediaSession,
                @NonNull MediaSession.ControllerInfo controller,
                @NonNull List<MediaItem> mediaItems,
                int startIndex,
                long startPositionMs) {
            if (mediaItems.size() == 1) {
                String reqId = mediaItems.get(0).mediaId;
                ChannelEntry selected = byId.get(reqId);
                Log.d("AlaguAuto", "onSetMediaItems id=" + reqId + " found=" + (selected != null));
                if (selected != null) {
                    int pos = allChannels.indexOf(selected);
                    int from = Math.max(0, pos - 15);
                    int to = Math.min(allChannels.size(), pos + 25);
                    List<MediaItem> queue = new ArrayList<>();
                    int idx = 0;
                    for (int i = from; i < to; i++) {
                        ChannelEntry c = allChannels.get(i);
                        queue.add(buildChannelItem(c));
                        if (c.id.equals(selected.id)) idx = queue.size() - 1;
                    }
                    return Futures.immediateFuture(new MediaItemsWithStartPosition(queue, idx, 0));
                }
            }
            return MediaLibrarySession.Callback.super.onSetMediaItems(
                    mediaSession, controller, mediaItems, startIndex, startPositionMs);
        }
    }
}
