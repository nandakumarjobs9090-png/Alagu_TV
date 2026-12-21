import { useEffect, useRef, useState } from "react";
import { Download, Search, Tv, User, X } from "lucide-react";
import {
  COUNTRY_SOURCES,
  LANGUAGE_SOURCES,
  type Channel,
  type HouseholdProfile,
} from "../data/channels";

interface NavbarProps {
  activeCategory: string;
  onSelectCategory: (cat: string) => void;
  searchQuery: string;
  onSearchChange: (q: string) => void;
  channels: Channel[];
  onZapChannel: (ch: Channel) => void;
  activeSourceId: string;
  onSelectSource: (sourceId: string) => void;
  profile: HouseholdProfile;
  onSwitchProfile: () => void;
}

const NAV_TABS = [
  "All Channels",
  "News",
  "Sports",
  "Entertainment",
  "Movies",
  "Music",
  "Kids",
  "Favorites",
];

export function Navbar({
  activeCategory,
  onSelectCategory,
  searchQuery,
  onSearchChange,
  channels,
  onZapChannel,
  activeSourceId,
  onSelectSource,
  profile,
  onSwitchProfile,
}: NavbarProps) {
  const [scrolled, setScrolled] = useState(false);
  const [searchOpen, setSearchOpen] = useState(false);
  const inputRef = useRef<HTMLInputElement | null>(null);

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY >= 20);
    onScroll();
    window.addEventListener("scroll", onScroll, { passive: true });
    return () => window.removeEventListener("scroll", onScroll);
  }, []);

  useEffect(() => {
    if (searchOpen) inputRef.current?.focus();
  }, [searchOpen]);

  return (
    <header
      className="fixed top-0 right-0 left-0 z-40 min-h-[68px] transition-colors duration-300 ease-out"
      style={{
        background: scrolled
          ? "#141414"
          : "linear-gradient(to bottom, rgba(0,0,0,0.92) 0%, rgba(0,0,0,0.45) 75%, transparent 100%)",
      }}
    >
      <div className="mx-auto flex h-[68px] max-w-[1440px] items-center justify-between gap-4 px-4 sm:px-8">
        <div className="flex min-w-0 flex-1 items-center gap-6 overflow-hidden">
          <button
            type="button"
            onClick={() => onSelectCategory("All Channels")}
            className="flex shrink-0 items-center gap-1.5 text-lg font-black tracking-[-0.03em] sm:text-xl"
          >
            <span className="text-white">ALAGU</span>
            <span className="text-[#E50914]">CLOUD TV</span>
          </button>

          <nav className="no-scrollbar hidden items-center gap-5 overflow-x-auto lg:flex">
            {NAV_TABS.map((tab) => {
              const active = activeCategory === tab;
              return (
                <button
                  key={tab}
                  type="button"
                  onClick={() => onSelectCategory(tab)}
                  className={`shrink-0 text-sm transition-colors ${
                    active
                      ? "font-bold text-white"
                      : "font-normal text-[#D2D2D2] hover:text-white"
                  }`}
                >
                  {tab}
                </button>
              );
            })}
          </nav>
        </div>

        <div className="flex shrink-0 items-center gap-2 sm:gap-3">
          {/* Expanding Search Bar */}
          <div
            className={`flex items-center overflow-hidden rounded-[4px] border transition-all duration-300 ${
              searchOpen
                ? "w-[180px] border-white/50 bg-black/85 px-2.5 sm:w-[240px]"
                : "w-9 border-transparent bg-transparent"
            }`}
          >
            <button
              type="button"
              aria-label="Search channels"
              onClick={() => setSearchOpen((v) => !v)}
              className="flex h-9 w-8 shrink-0 items-center justify-center text-white"
            >
              <Search className="h-4 w-4" />
            </button>
            <input
              ref={inputRef}
              type="text"
              value={searchQuery}
              onChange={(e) => onSearchChange(e.target.value)}
              placeholder="Search channels"
              className={`w-full bg-transparent text-xs text-white placeholder-[#808080] focus:outline-none ${
                searchOpen ? "opacity-100" : "pointer-events-none opacity-0"
              }`}
            />
            {searchOpen && searchQuery && (
              <button
                type="button"
                aria-label="Clear search"
                onClick={() => onSearchChange("")}
                className="text-[#D2D2D2] hover:text-white"
              >
                <X className="h-3.5 w-3.5" />
              </button>
            )}
          </div>

          {/* Country & Language Selector (Remembered in localStorage) */}
          <select
            aria-label="Country or Language"
            value={activeSourceId}
            onChange={(e) => onSelectSource(e.target.value)}
            className="max-w-[155px] truncate whitespace-nowrap rounded-[4px] border border-white/20 bg-black/65 px-2.5 py-1.5 text-xs font-semibold text-white focus:outline-none"
          >
            <optgroup label="By Country" className="bg-[#181818]">
              {COUNTRY_SOURCES.map((s) => (
                <option key={s.id} value={s.id} className="bg-[#181818]">
                  {s.label}
                </option>
              ))}
            </optgroup>
            <optgroup label="By Language" className="bg-[#181818]">
              {LANGUAGE_SOURCES.map((s) => (
                <option key={s.id} value={s.id} className="bg-[#181818]">
                  {s.label}
                </option>
              ))}
            </optgroup>
          </select>

          {/* Quick Channel Zap */}
          <div className="hidden items-center gap-1.5 rounded-[4px] border border-white/20 bg-black/55 px-2 py-1 md:flex">
            <Tv className="h-3.5 w-3.5 text-[#E50914]" />
            <select
              aria-label="Quick Channel Zap"
              value=""
              onChange={(e) => {
                const found = channels.find((c) => c.id === e.target.value);
                if (found) onZapChannel(found);
              }}
              className="max-w-[120px] bg-transparent text-xs font-medium text-white focus:outline-none"
            >
              <option value="" className="bg-[#181818]">
                Zap CH...
              </option>
              {channels.slice(0, 60).map((ch) => (
                <option key={ch.id} value={ch.id} className="bg-[#181818]">
                  CH {ch.channelNumber} · {ch.name}
                </option>
              ))}
            </select>
          </div>

          <a
            href="https://github.com/nandakumarjobs9090-png/Alagu_TV/raw/main/releases/Alagu-TV-v7.0.apk"
            download
            title="Download Android TV & Mobile APK (v6.0)"
            className="hidden items-center gap-1.5 rounded-[4px] bg-[#E50914] px-3 py-1.5 text-xs font-bold text-white transition hover:bg-[#c80812] xl:inline-flex"
          >
            <Download className="h-3.5 w-3.5" />
            APK v7.0
          </a>

          <button
            type="button"
            onClick={onSwitchProfile}
            title={`Profile: ${profile.name}`}
            className="flex h-8 w-8 items-center justify-center rounded-[4px] border border-white/30 text-xs font-bold text-white transition hover:border-white"
            style={{ backgroundColor: profile.avatarBg }}
          >
            {profile.initial || <User className="h-4 w-4" />}
          </button>
        </div>
      </div>

      {/* Mobile horizontal category strip */}
      <div className="no-scrollbar flex items-center gap-4 overflow-x-auto bg-[#141414]/95 px-4 py-2 lg:hidden">
        {NAV_TABS.map((tab) => {
          const active = activeCategory === tab;
          return (
            <button
              key={tab}
              type="button"
              onClick={() => onSelectCategory(tab)}
              className={`shrink-0 text-xs ${
                active ? "font-bold text-white" : "text-[#D2D2D2]"
              }`}
            >
              {tab}
            </button>
          );
        })}
      </div>
    </header>
  );
}
