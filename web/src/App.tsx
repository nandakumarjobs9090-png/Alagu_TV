import { useEffect, useMemo, useState } from "react";
import { AnimatePresence } from "motion/react";
import {
  ALL_PLAYLIST_SOURCES,
  consumeDailyPinHint,
  detectInitialSourceId,
  fetchM3uAsChannels,
  getProfilePin,
  type Channel,
  type HouseholdProfile,
} from "./data/channels";
import { BrandIntro } from "./components/BrandIntro";
import { ProfileGate } from "./components/ProfileGate";
import { Navbar } from "./components/Navbar";
import { HeroBillboard } from "./components/HeroBillboard";
import { ChannelRow } from "./components/ChannelRow";
import { ChannelGrid } from "./components/ChannelGrid";
import { ChannelGuideModal } from "./components/ChannelGuideModal";
import { FullscreenPlayer } from "./components/FullscreenPlayer";

export function App() {
  const [introDone, setIntroDone] = useState<boolean>(
    () => sessionStorage.getItem("alagu_intro_seen") === "1"
  );
  const [profile, setProfile] = useState<HouseholdProfile | null>(null);
  const [channels, setChannels] = useState<Channel[]>([]);
  const [activeSourceId, setActiveSourceId] = useState<string>("country_in");
  const [loadingSource, setLoadingSource] = useState<boolean>(true);
  const [loadError, setLoadError] = useState<string>("");

  const [activeCategory, setActiveCategory] = useState("All Channels");
  const [searchQuery, setSearchQuery] = useState("");

  const [favorites, setFavorites] = useState<Set<string>>(() => {
    try {
      const raw = localStorage.getItem("alagu_favorites");
      return raw ? new Set(JSON.parse(raw)) : new Set();
    } catch {
      return new Set();
    }
  });
  const [pinnedIds, setPinnedIds] = useState<Set<string>>(new Set());
  const [recentStreams, setRecentStreams] = useState<string[]>(() => {
    try {
      const raw = localStorage.getItem("alagu_recent_streams");
      return raw ? JSON.parse(raw) : [];
    } catch {
      return [];
    }
  });

  const [guideChannel, setGuideChannel] = useState<Channel | null>(null);
  const [playingChannel, setPlayingChannel] = useState<Channel | null>(null);
  const [kidsExitOpen, setKidsExitOpen] = useState(false);
  const [kidsPinInput, setKidsPinInput] = useState("");
  const [kidsPinError, setKidsPinError] = useState("");
  const [kidsPinHint, setKidsPinHint] = useState(false);

  const handleRequestSwitchProfile = () => {
    if (profile?.isKids) {
      setKidsPinInput("");
      setKidsPinError("");
      setKidsPinHint(consumeDailyPinHint());
      setKidsExitOpen(true);
    } else {
      setProfile(null);
    }
  };

  const loadSource = async (sourceId: string) => {
    const src =
      ALL_PLAYLIST_SOURCES.find((s) => s.id === sourceId) ||
      ALL_PLAYLIST_SOURCES[0];
    setActiveSourceId(src.id);
    localStorage.setItem("alagu_source_id", src.id);
    setLoadingSource(true);
    setLoadError("");
    try {
      const list = await fetchM3uAsChannels(src);
      setChannels(list);
    } catch {
      setLoadError(`Could not load ${src.label}. Check connection and retry.`);
    } finally {
      setLoadingSource(false);
    }
  };

  useEffect(() => {
    let mounted = true;
    detectInitialSourceId().then((id) => {
      if (mounted) loadSource(id);
    });
    return () => {
      mounted = false;
    };
  }, []);

  const handleWatchChannel = (ch: Channel) => {
    setGuideChannel(null);
    setPlayingChannel(ch);
    setRecentStreams((prev) => {
      const next = [ch.streamUrl, ...prev.filter((u) => u !== ch.streamUrl)].slice(0, 10);
      localStorage.setItem("alagu_recent_streams", JSON.stringify(next));
      return next;
    });
  };

  const toggleFavorite = (ch: Channel) => {
    setFavorites((prev) => {
      const next = new Set(prev);
      if (next.has(ch.streamUrl)) next.delete(ch.streamUrl);
      else next.add(ch.streamUrl);
      localStorage.setItem("alagu_favorites", JSON.stringify([...next]));
      return next;
    });
  };

  const togglePin = (ch: Channel) => {
    setPinnedIds((prev) => {
      const next = new Set(prev);
      if (next.has(ch.id)) next.delete(ch.id);
      else next.add(ch.id);
      return next;
    });
  };

  const recentChannels = useMemo(() => {
    const matched: Channel[] = [];
    for (const url of recentStreams) {
      const found = channels.find((c) => c.streamUrl === url);
      if (found) matched.push(found);
    }
    return matched;
  }, [recentStreams, channels]);

  // Top 10 row populated by Recently Viewed (fallback to top 10 live channels on first visit)
  const top10RecentOrFallback = useMemo(() => {
    const list = recentChannels.length > 0 ? recentChannels : channels.slice(0, 10);
    return list.slice(0, 10).map((c, idx) => ({
      ...c,
      isTop10: true,
      top10Rank: idx + 1,
    }));
  }, [recentChannels, channels]);

  // Hero = 1 most recently viewed channel (fallback to first live channel)
  const heroChannel = useMemo(() => {
    return recentChannels[0] || channels[0] || null;
  }, [recentChannels, channels]);

  const filteredChannels = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return channels.filter((ch) => {
      const matchesQuery =
        !q ||
        ch.name.toLowerCase().includes(q) ||
        ch.country.toLowerCase().includes(q) ||
        ch.language.toLowerCase().includes(q) ||
        ch.category.toLowerCase().includes(q);
      if (!matchesQuery) return false;
      if (activeCategory === "All Channels") return true;
      if (activeCategory === "Favorites") return favorites.has(ch.streamUrl);
      return ch.category === activeCategory;
    });
  }, [channels, searchQuery, activeCategory, favorites]);

  const pinnedChannels = useMemo(
    () => channels.filter((c) => pinnedIds.has(c.id)),
    [channels, pinnedIds]
  );

  const gridCategories = useMemo(
    () => [
      "All Channels",
      "Entertainment",
      "News",
      "Sports",
      "Movies",
      "Music",
      "Kids",
      "Favorites",
    ],
    []
  );

  const isFiltering =
    searchQuery.trim().length > 0 || activeCategory !== "All Channels";

  return (
    <div className="min-h-screen bg-[#141414] text-white">
      {!introDone && <BrandIntro onComplete={() => setIntroDone(true)} />}

      {introDone && !profile && (
        <ProfileGate
          onSelectProfile={(p) => {
            setProfile(p);
            setActiveCategory(p.defaultCategory);
          }}
        />
      )}

      {introDone && profile && (
        <>
          <Navbar
            activeCategory={activeCategory}
            onSelectCategory={setActiveCategory}
            searchQuery={searchQuery}
            onSearchChange={setSearchQuery}
            channels={channels}
            onZapChannel={handleWatchChannel}
            activeSourceId={activeSourceId}
            onSelectSource={loadSource}
            profile={profile}
            onSwitchProfile={handleRequestSwitchProfile}
          />

          <main className="pb-16">
            {!isFiltering && heroChannel && (
              <HeroBillboard
                channel={heroChannel}
                isRecent={recentChannels.length > 0}
                onWatchLive={handleWatchChannel}
                onOpenGuide={(ch) => setGuideChannel(ch)}
              />
            )}

            <div
              className={`relative z-20 ${
                !isFiltering && heroChannel
                  ? "-mt-16 sm:-mt-24"
                  : "pt-24 sm:pt-20"
              }`}
            >
              {loadingSource && (
                <div className="mx-auto max-w-[1440px] px-4 py-8 text-sm font-semibold text-[#D2D2D2] sm:px-8">
                  Loading live iptv-org channels...
                </div>
              )}

              {loadError && (
                <div className="mx-auto max-w-[1440px] px-4 py-4 text-sm text-[#E50914] sm:px-8">
                  {loadError}
                </div>
              )}

              {!loadingSource && (
                <>
                  {pinnedChannels.length > 0 && !isFiltering && (
                    <ChannelRow
                      title="Pinned Channels"
                      channels={pinnedChannels}
                      favorites={favorites}
                      pinnedIds={pinnedIds}
                      onWatchLive={handleWatchChannel}
                      onOpenGuide={(ch) => setGuideChannel(ch)}
                      onToggleFavorite={toggleFavorite}
                      onTogglePin={togglePin}
                    />
                  )}

                  {!isFiltering && top10RecentOrFallback.length > 0 && (
                    <ChannelRow
                      title={
                        recentChannels.length > 0
                          ? "Top 10 Recently Watched Live Channels"
                          : "Top 10 Live Channels"
                      }
                      channels={top10RecentOrFallback}
                      variant="top10"
                      favorites={favorites}
                      pinnedIds={pinnedIds}
                      onWatchLive={handleWatchChannel}
                      onOpenGuide={(ch) => setGuideChannel(ch)}
                      onToggleFavorite={toggleFavorite}
                      onTogglePin={togglePin}
                    />
                  )}

                  <ChannelGrid
                    title={`${activeCategory}${searchQuery ? ` · "${searchQuery}"` : ""} (${filteredChannels.length})`}
                    categories={gridCategories}
                    activeCategory={activeCategory}
                    onSelectCategory={setActiveCategory}
                    channels={filteredChannels}
                    favorites={favorites}
                    pinnedIds={pinnedIds}
                    onWatchLive={handleWatchChannel}
                    onOpenGuide={(ch) => setGuideChannel(ch)}
                    onToggleFavorite={toggleFavorite}
                    onTogglePin={togglePin}
                  />
                </>
              )}
            </div>
          </main>

          <footer className="border-t border-white/10 bg-black/50 py-8 text-xs text-[#808080]">
            <div className="mx-auto flex max-w-[1440px] flex-wrap items-center justify-between gap-4 px-4 sm:px-8">
              <div>
                <span className="font-bold text-white">ALAGU CLOUD TV</span> · Simple M3U player. Does not host or provide any media content. Streams from iptv-org.
              </div>
              <div className="flex items-center gap-5">
                <a
                  href="https://github.com/nandakumarjobs9090-png/Alagu_TV"
                  target="_blank"
                  rel="noopener noreferrer"
                  className="text-[#D2D2D2] hover:text-white"
                >
                  GitHub
                </a>
                <a
                  href="https://github.com/nandakumarjobs9090-png/Alagu_TV/releases/download/v8.6/Alagu-TV-v8.6.apk"
                  download
                  className="font-semibold text-[#E50914] hover:underline"
                >
                  Download Android APK (v8.6)
                </a>
              </div>
            </div>
          </footer>

          <AnimatePresence>
            {guideChannel && (
              <ChannelGuideModal
                channel={guideChannel}
                allChannels={channels}
                isFavorite={favorites.has(guideChannel.streamUrl)}
                onClose={() => setGuideChannel(null)}
                onWatchLive={handleWatchChannel}
                onToggleFavorite={toggleFavorite}
                onSelectSimilar={(sim) => setGuideChannel(sim)}
              />
            )}
          </AnimatePresence>

          <AnimatePresence>
            {playingChannel && (
              <FullscreenPlayer
                channel={playingChannel}
                channels={channels}
                onClose={() => setPlayingChannel(null)}
                onSelectChannel={handleWatchChannel}
              />
            )}
          </AnimatePresence>

          {kidsExitOpen && (
            <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 px-4">
              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  if (kidsPinInput.trim() === getProfilePin()) {
                    setKidsExitOpen(false);
                    setProfile(null);
                  } else {
                    setKidsPinError("Incorrect PIN");
                    setKidsPinInput("");
                  }
                }}
                className="w-full max-w-xs rounded-[4px] border border-white/20 bg-[#181818] p-6"
              >
                <h2 className="mb-3 text-base font-bold text-white">Enter PIN to Exit Kids</h2>
                <input
                  type="password"
                  inputMode="numeric"
                  maxLength={6}
                  autoFocus
                  value={kidsPinInput}
                  onChange={(e) => setKidsPinInput(e.target.value)}
                  placeholder="PIN"
                  className="mb-3 w-full rounded-[4px] border border-white/25 bg-[#141414] px-3 py-2 text-center text-base font-bold tracking-[0.25em] text-white focus:border-white focus:outline-none"
                />
                {kidsPinError && <p className="mb-2 text-xs font-semibold text-[#E50914]">{kidsPinError}</p>}
                {kidsPinHint && !kidsPinError && (
                  <p className="mb-2 text-xs text-[#808080]">Default PIN: 1234</p>
                )}
                <div className="flex justify-end gap-2">
                  <button
                    type="button"
                    onClick={() => setKidsExitOpen(false)}
                    className="rounded-[4px] border border-white/20 px-3 py-1.5 text-xs text-[#D2D2D2]"
                  >
                    Cancel
                  </button>
                  <button
                    type="submit"
                    className="rounded-[4px] bg-[#E50914] px-4 py-1.5 text-xs font-bold text-white"
                  >
                    Unlock
                  </button>
                </div>
              </form>
            </div>
          )}
        </>
      )}
    </div>
  );
}
export default App;
