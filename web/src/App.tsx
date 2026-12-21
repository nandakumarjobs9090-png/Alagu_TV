import { useMemo, useState } from "react";
import { AnimatePresence } from "motion/react";
import {
  CHANNELS,
  IPTV_ORG_PRESETS,
  fetchM3uAsChannels,
  type Channel,
  type HouseholdProfile,
} from "./data/channels";
import { BrandIntro } from "./components/BrandIntro";
import { ProfileGate } from "./components/ProfileGate";
import { Navbar } from "./components/Navbar";
import { HeroBillboard } from "./components/HeroBillboard";
import { ChannelRow } from "./components/ChannelRow";
import { ChannelGuideModal } from "./components/ChannelGuideModal";
import { FullscreenPlayer } from "./components/FullscreenPlayer";

export function App() {
  const [introDone, setIntroDone] = useState<boolean>(
    () => sessionStorage.getItem("alagu_intro_seen") === "1"
  );
  const [profile, setProfile] = useState<HouseholdProfile | null>(null);
  const [channels, setChannels] = useState<Channel[]>(CHANNELS);
  const [activePreset, setActivePreset] = useState("demo");
  const [loadingPreset, setLoadingPreset] = useState(false);

  const [activeCategory, setActiveCategory] = useState("All Channels");
  const [searchQuery, setSearchQuery] = useState("");

  const [favorites, setFavorites] = useState<Set<string>>(
    () => new Set(["ch-101", "ch-102", "ch-103"])
  );
  const [pinnedIds, setPinnedIds] = useState<Set<string>>(() => new Set());

  const [guideChannel, setGuideChannel] = useState<Channel | null>(null);
  const [playingChannel, setPlayingChannel] = useState<Channel | null>(null);

  const handleSelectProfile = (p: HouseholdProfile) => {
    setProfile(p);
    setActiveCategory(p.defaultCategory);
  };

  const handleSelectPreset = async (presetId: string) => {
    setActivePreset(presetId);
    const preset = IPTV_ORG_PRESETS.find((p) => p.id === presetId);
    if (!preset || !preset.url) {
      setChannels(CHANNELS);
      return;
    }
    setLoadingPreset(true);
    try {
      const loaded = await fetchM3uAsChannels(preset.url);
      if (loaded.length > 0) setChannels(loaded);
    } catch {
      setChannels(CHANNELS);
    } finally {
      setLoadingPreset(false);
    }
  };

  const toggleFavorite = (ch: Channel) => {
    setFavorites((prev) => {
      const next = new Set(prev);
      if (next.has(ch.id)) next.delete(ch.id);
      else next.add(ch.id);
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
      if (activeCategory === "All Channels" || activeCategory === "By Country") return true;
      if (activeCategory === "Favorites") return favorites.has(ch.id);
      return ch.category === activeCategory;
    });
  }, [channels, searchQuery, activeCategory, favorites]);

  const featuredChannel = useMemo(() => {
    return (
      filteredChannels[0] ||
      channels.find((c) => c.id === "ch-101") ||
      channels[0]
    );
  }, [filteredChannels, channels]);

  const top10Channels = useMemo(
    () => channels.filter((c) => c.isTop10).slice(0, 10),
    [channels]
  );

  const pinnedChannels = useMemo(
    () => channels.filter((c) => pinnedIds.has(c.id)),
    [channels, pinnedIds]
  );

  const isFiltering =
    searchQuery.trim().length > 0 ||
    (activeCategory !== "All Channels" && activeCategory !== "By Country");

  return (
    <div className="min-h-screen bg-[#141414] text-white">
      {!introDone && <BrandIntro onComplete={() => setIntroDone(true)} />}

      {introDone && !profile && (
        <ProfileGate onSelectProfile={handleSelectProfile} />
      )}

      {introDone && profile && (
        <>
          <Navbar
            activeCategory={activeCategory}
            onSelectCategory={setActiveCategory}
            searchQuery={searchQuery}
            onSearchChange={setSearchQuery}
            channels={channels}
            onZapChannel={(ch) => setPlayingChannel(ch)}
            activePreset={activePreset}
            onSelectPreset={handleSelectPreset}
            profile={profile}
            onSwitchProfile={() => setProfile(null)}
          />

          <main className="pb-16">
            {!isFiltering && activeCategory !== "By Country" && featuredChannel && (
              <HeroBillboard
                channel={featuredChannel}
                onWatchLive={(ch) => setPlayingChannel(ch)}
                onOpenGuide={(ch) => setGuideChannel(ch)}
              />
            )}

            <div
              className={`relative z-20 ${
                !isFiltering && activeCategory !== "By Country"
                  ? "-mt-16 sm:-mt-24"
                  : "pt-24 sm:pt-20"
              }`}
            >
              {loadingPreset && (
                <div className="mx-auto max-w-[1440px] px-4 py-3 text-xs font-semibold text-[#D2D2D2] sm:px-8">
                  Loading live M3U playlist...
                </div>
              )}

              {isFiltering ? (
                <ChannelRow
                  title={`${activeCategory}${searchQuery ? ` · "${searchQuery}"` : ""} (${filteredChannels.length})`}
                  channels={filteredChannels}
                  favorites={favorites}
                  pinnedIds={pinnedIds}
                  onWatchLive={(ch) => setPlayingChannel(ch)}
                  onOpenGuide={(ch) => setGuideChannel(ch)}
                  onToggleFavorite={toggleFavorite}
                  onTogglePin={togglePin}
                />
              ) : activeCategory === "By Country" ? (
                <>
                  {["India", "United States", "United Kingdom", "Germany", "UAE", "Global"].map(
                    (country) => {
                      const list = channels.filter((c) => c.country === country);
                      return (
                        <ChannelRow
                          key={country}
                          title={`${country} (${list.length})`}
                          channels={list}
                          favorites={favorites}
                          pinnedIds={pinnedIds}
                          onWatchLive={(ch) => setPlayingChannel(ch)}
                          onOpenGuide={(ch) => setGuideChannel(ch)}
                          onToggleFavorite={toggleFavorite}
                          onTogglePin={togglePin}
                        />
                      );
                    }
                  )}
                </>
              ) : (
                <>
                  {pinnedChannels.length > 0 && (
                    <ChannelRow
                      title="Pinned Channels"
                      channels={pinnedChannels}
                      favorites={favorites}
                      pinnedIds={pinnedIds}
                      onWatchLive={(ch) => setPlayingChannel(ch)}
                      onOpenGuide={(ch) => setGuideChannel(ch)}
                      onToggleFavorite={toggleFavorite}
                      onTogglePin={togglePin}
                    />
                  )}

                  {top10Channels.length > 0 && (
                    <ChannelRow
                      title="Top 10 Most Watched Live Channels"
                      channels={top10Channels}
                      variant="top10"
                      favorites={favorites}
                      pinnedIds={pinnedIds}
                      onWatchLive={(ch) => setPlayingChannel(ch)}
                      onOpenGuide={(ch) => setGuideChannel(ch)}
                      onToggleFavorite={toggleFavorite}
                      onTogglePin={togglePin}
                    />
                  )}

                  <ChannelRow
                    title="Global Breaking News"
                    channels={channels.filter((c) => c.category === "News")}
                    favorites={favorites}
                    pinnedIds={pinnedIds}
                    onWatchLive={(ch) => setPlayingChannel(ch)}
                    onOpenGuide={(ch) => setGuideChannel(ch)}
                    onToggleFavorite={toggleFavorite}
                    onTogglePin={togglePin}
                  />

                  <ChannelRow
                    title="Live Sports & Arenas"
                    channels={channels.filter((c) => c.category === "Sports")}
                    favorites={favorites}
                    pinnedIds={pinnedIds}
                    onWatchLive={(ch) => setPlayingChannel(ch)}
                    onOpenGuide={(ch) => setGuideChannel(ch)}
                    onToggleFavorite={toggleFavorite}
                    onTogglePin={togglePin}
                  />

                  <ChannelRow
                    title="South Asian & Tamil Entertainment"
                    channels={channels.filter(
                      (c) =>
                        c.language === "Tamil" ||
                        c.language === "Hindi" ||
                        c.category === "Entertainment"
                    )}
                    favorites={favorites}
                    pinnedIds={pinnedIds}
                    onWatchLive={(ch) => setPlayingChannel(ch)}
                    onOpenGuide={(ch) => setGuideChannel(ch)}
                    onToggleFavorite={toggleFavorite}
                    onTogglePin={togglePin}
                  />

                  <ChannelRow
                    title="US & UK Networks"
                    channels={channels.filter(
                      (c) => c.countryCode === "US" || c.countryCode === "UK"
                    )}
                    favorites={favorites}
                    pinnedIds={pinnedIds}
                    onWatchLive={(ch) => setPlayingChannel(ch)}
                    onOpenGuide={(ch) => setGuideChannel(ch)}
                    onToggleFavorite={toggleFavorite}
                    onTogglePin={togglePin}
                  />

                  <ChannelRow
                    title="24/7 Music & Culture"
                    channels={channels.filter((c) => c.category === "Music")}
                    favorites={favorites}
                    pinnedIds={pinnedIds}
                    onWatchLive={(ch) => setPlayingChannel(ch)}
                    onOpenGuide={(ch) => setGuideChannel(ch)}
                    onToggleFavorite={toggleFavorite}
                    onTogglePin={togglePin}
                  />

                  <ChannelRow
                    title="Kids & Science"
                    channels={channels.filter((c) => c.category === "Kids")}
                    favorites={favorites}
                    pinnedIds={pinnedIds}
                    onWatchLive={(ch) => setPlayingChannel(ch)}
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
                <span className="font-bold text-white">ALAGU CLOUD TV</span> · Simple M3U player. Does not host or provide any media content.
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
                  href="https://github.com/nandakumarjobs9090-png/Alagu_TV/raw/main/releases/Alagu-TV-v5.1.apk"
                  download
                  className="font-semibold text-[#E50914] hover:underline"
                >
                  Download Android APK (v5.1)
                </a>
              </div>
            </div>
          </footer>

          <AnimatePresence>
            {guideChannel && (
              <ChannelGuideModal
                channel={guideChannel}
                allChannels={channels}
                isFavorite={favorites.has(guideChannel.id)}
                onClose={() => setGuideChannel(null)}
                onWatchLive={(ch) => {
                  setGuideChannel(null);
                  setPlayingChannel(ch);
                }}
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
                onSelectChannel={(ch) => setPlayingChannel(ch)}
              />
            )}
          </AnimatePresence>
        </>
      )}
    </div>
  );
}
export default App;
