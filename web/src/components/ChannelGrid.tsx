import { useRef, useState } from "react";
import { AnimatePresence } from "motion/react";
import { HoverCardPortal } from "./HoverCardPortal";
import type { Channel } from "../data/channels";

interface ChannelGridProps {
  title: string;
  categories: string[];
  activeCategory: string;
  onSelectCategory: (cat: string) => void;
  channels: Channel[];
  favorites: Set<string>;
  pinnedIds: Set<string>;
  onWatchLive: (ch: Channel) => void;
  onOpenGuide: (ch: Channel) => void;
  onToggleFavorite: (ch: Channel) => void;
  onTogglePin: (ch: Channel) => void;
}

export function ChannelGrid({
  title,
  categories,
  activeCategory,
  onSelectCategory,
  channels,
  favorites,
  pinnedIds,
  onWatchLive,
  onOpenGuide,
  onToggleFavorite,
  onTogglePin,
}: ChannelGridProps) {
  const hoverTimerRef = useRef<number | null>(null);
  const closeTimerRef = useRef<number | null>(null);
  const [hovered, setHovered] = useState<{ channel: Channel; rect: DOMRect } | null>(null);

  const handleCardEnter = (ch: Channel, el: HTMLElement) => {
    if (window.innerWidth < 768) return;
    if (closeTimerRef.current) {
      window.clearTimeout(closeTimerRef.current);
      closeTimerRef.current = null;
    }
    if (hoverTimerRef.current) window.clearTimeout(hoverTimerRef.current);
    hoverTimerRef.current = window.setTimeout(() => {
      setHovered({ channel: ch, rect: el.getBoundingClientRect() });
    }, 350);
  };

  const handleCardLeave = () => {
    if (hoverTimerRef.current) {
      window.clearTimeout(hoverTimerRef.current);
      hoverTimerRef.current = null;
    }
    closeTimerRef.current = window.setTimeout(() => {
      setHovered(null);
    }, 120);
  };

  const cancelClose = () => {
    if (closeTimerRef.current) {
      window.clearTimeout(closeTimerRef.current);
      closeTimerRef.current = null;
    }
  };

  return (
    <section className="py-4">
      <div className="mx-auto max-w-[1440px] px-4 sm:px-8">
        <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
          <h2 className="text-base font-bold tracking-[-0.02em] text-white sm:text-xl">
            {title}
          </h2>
        </div>

        {/* Category Filter Tabs directly above vertical grid */}
        <div className="no-scrollbar mb-5 flex items-center gap-2 overflow-x-auto pb-1">
          {categories.map((cat) => {
            const active = activeCategory === cat;
            return (
              <button
                key={cat}
                type="button"
                onClick={() => onSelectCategory(cat)}
                className={`shrink-0 rounded-[4px] border px-3.5 py-1.5 text-xs font-semibold transition ${
                  active
                    ? "border-white bg-white text-black"
                    : "border-white/20 bg-[#181818] text-[#D2D2D2] hover:border-white/50 hover:text-white"
                }`}
              >
                {cat}
              </button>
            );
          })}
        </div>

        {channels.length === 0 ? (
          <div className="rounded-[4px] border border-white/10 bg-[#181818] px-6 py-12 text-center text-sm text-[#808080]">
            No channels match this category or search.
          </div>
        ) : (
          <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5">
            {channels.map((ch) => (
              <button
                key={ch.id}
                type="button"
                onMouseEnter={(e) => handleCardEnter(ch, e.currentTarget)}
                onMouseLeave={handleCardLeave}
                onClick={() => onWatchLive(ch)}
                className="group relative aspect-video w-full overflow-hidden rounded-[4px] bg-[#181818] text-left ring-1 ring-white/10 transition hover:ring-white/40 focus:outline-none focus-visible:ring-2 focus-visible:ring-white"
              >
                {ch.logoUrl ? (
                  <img
                    src={ch.logoUrl}
                    alt={ch.name}
                    loading="lazy"
                    className="h-full w-full bg-[#101010] object-contain p-3.5 transition duration-300 group-hover:scale-105"
                  />
                ) : (
                  <div className="flex h-full w-full items-center justify-center bg-[#181818] px-3 text-center text-sm font-bold text-[#D2D2D2]">
                    {ch.name}
                  </div>
                )}

                <div
                  className="pointer-events-none absolute inset-0"
                  style={{
                    background:
                      "linear-gradient(to top, rgba(0,0,0,0.92) 0%, rgba(0,0,0,0.22) 50%, transparent 100%)",
                  }}
                />

                <span className="absolute top-1.5 left-1.5 rounded-[4px] bg-black/75 px-1.5 py-0.5 text-[10px] font-bold tracking-[0.06em] text-[#D2D2D2] uppercase">
                  CH {ch.channelNumber}
                </span>

                <span className="absolute top-1.5 right-1.5 inline-flex items-center gap-1 rounded-[4px] bg-[#E50914] px-1.5 py-0.5 text-[9px] font-bold tracking-[0.08em] text-white uppercase">
                  <span className="h-1.5 w-1.5 animate-pulse rounded-full bg-white" />
                  LIVE
                </span>

                <div className="absolute right-2.5 bottom-2.5 left-2.5">
                  <div className="truncate text-xs font-bold text-white sm:text-sm">{ch.name}</div>
                  <div className="truncate text-[11px] text-[#D2D2D2]">{ch.category}</div>
                </div>

                <div className="absolute right-0 bottom-0 left-0 h-[3px] bg-white/15">
                  <div
                    className="h-full bg-[#E50914]"
                    style={{ width: `${ch.programProgressPercent}%` }}
                  />
                </div>
              </button>
            ))}
          </div>
        )}
      </div>

      <AnimatePresence>
        {hovered && (
          <HoverCardPortal
            channel={hovered.channel}
            anchorRect={hovered.rect}
            isFavorite={favorites.has(hovered.channel.streamUrl)}
            isPinned={pinnedIds.has(hovered.channel.id)}
            onMouseEnter={cancelClose}
            onMouseLeave={handleCardLeave}
            onWatchLive={(ch) => {
              setHovered(null);
              onWatchLive(ch);
            }}
            onOpenGuide={(ch) => {
              setHovered(null);
              onOpenGuide(ch);
            }}
            onToggleFavorite={onToggleFavorite}
            onTogglePin={onTogglePin}
          />
        )}
      </AnimatePresence>
    </section>
  );
}
