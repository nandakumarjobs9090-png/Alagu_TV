import { useRef, useState } from "react";
import { AnimatePresence, motion } from "motion/react";
import { ChevronLeft, ChevronRight } from "lucide-react";
import { HoverCardPortal } from "./HoverCardPortal";
import type { Channel } from "../data/channels";

interface ChannelRowProps {
  title: string;
  channels: Channel[];
  variant?: "landscape" | "top10";
  favorites: Set<string>;
  pinnedIds: Set<string>;
  onWatchLive: (ch: Channel) => void;
  onOpenGuide: (ch: Channel) => void;
  onToggleFavorite: (ch: Channel) => void;
  onTogglePin: (ch: Channel) => void;
}

export function ChannelRow({
  title,
  channels,
  variant = "landscape",
  favorites,
  pinnedIds,
  onWatchLive,
  onOpenGuide,
  onToggleFavorite,
  onTogglePin,
}: ChannelRowProps) {
  const scrollerRef = useRef<HTMLDivElement | null>(null);
  const hoverTimerRef = useRef<number | null>(null);
  const closeTimerRef = useRef<number | null>(null);

  const [hovered, setHovered] = useState<{
    channel: Channel;
    rect: DOMRect;
  } | null>(null);

  if (channels.length === 0) return null;

  const scrollRow = (dir: -1 | 1) => {
    const el = scrollerRef.current;
    if (!el) return;
    el.scrollBy({ left: dir * Math.round(el.clientWidth * 0.8), behavior: "smooth" });
  };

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
    <section className="group/row relative py-3">
      <div className="mx-auto max-w-[1440px] px-4 sm:px-8">
        <h2 className="mb-3 text-base font-bold tracking-[-0.02em] text-white sm:text-xl">
          {title}
        </h2>
      </div>

      <div className="relative">
        {/* Left Paddle */}
        <button
          type="button"
          aria-label={`Scroll ${title} left`}
          onClick={() => scrollRow(-1)}
          className="absolute top-0 bottom-0 left-0 z-20 hidden w-11 items-center justify-center bg-[#141414]/60 text-white opacity-0 transition group-hover/row:opacity-100 hover:bg-[#141414]/90 sm:flex"
        >
          <ChevronLeft className="h-7 w-7" />
        </button>

        {/* Right Paddle */}
        <button
          type="button"
          aria-label={`Scroll ${title} right`}
          onClick={() => scrollRow(1)}
          className="absolute top-0 right-0 bottom-0 z-20 hidden w-11 items-center justify-center bg-[#141414]/60 text-white opacity-0 transition group-hover/row:opacity-100 hover:bg-[#141414]/90 sm:flex"
        >
          <ChevronRight className="h-7 w-7" />
        </button>

        <div
          ref={scrollerRef}
          className="no-scrollbar mx-auto flex max-w-[1440px] gap-3 overflow-x-auto px-4 sm:px-8"
        >
          {channels.map((ch, index) => {
            if (variant === "top10") {
              const rank = ch.top10Rank || index + 1;
              return (
                <motion.div
                  key={ch.id}
                  layoutId={`card-${title}-${ch.id}`}
                  onMouseEnter={(e) => handleCardEnter(ch, e.currentTarget)}
                  onMouseLeave={handleCardLeave}
                  onClick={() => onOpenGuide(ch)}
                  className="relative flex shrink-0 cursor-pointer items-end"
                >
                  <svg
                    viewBox="0 0 110 150"
                    className="-mr-5 h-[140px] w-[86px] shrink-0 select-none sm:h-[175px] sm:w-[104px]"
                    aria-hidden="true"
                  >
                    <text
                      x="50%"
                      y="132"
                      textAnchor="middle"
                      fill="#000000"
                      stroke="#595959"
                      strokeWidth="4"
                      fontSize="136"
                      fontWeight="900"
                      fontFamily="Inter, sans-serif"
                    >
                      {rank}
                    </text>
                  </svg>

                  <div
                    className="relative aspect-[2/3] w-[112px] shrink-0 overflow-hidden rounded-[4px] border border-white/10 bg-[#181818] sm:w-[136px]"
                    style={{ background: ch.previewBackdrop }}
                  >
                    <span className="absolute top-2 left-2 rounded-[4px] bg-black/75 px-1.5 py-0.5 text-[10px] font-bold uppercase tracking-[0.08em] text-[#D2D2D2]">
                      CH {ch.channelNumber}
                    </span>
                    <span className="absolute top-2 right-2 inline-flex items-center gap-1 rounded-[4px] bg-[#E50914] px-1.5 py-0.5 text-[9px] font-bold uppercase tracking-[0.08em] text-white">
                      LIVE
                    </span>

                    <div className="flex h-full flex-col justify-end bg-gradient-to-t from-black/90 via-black/30 to-transparent p-2.5 pt-7">
                      {ch.logoUrl ? (
                        <div className="mb-2 flex flex-1 items-center justify-center overflow-hidden rounded-[4px] bg-white/95 p-2">
                          <img
                            src={ch.logoUrl}
                            alt={ch.name}
                            className="h-full w-full object-contain"
                          />
                        </div>
                      ) : null}
                      <div className="truncate text-xs font-bold text-white sm:text-sm">
                        {ch.name}
                      </div>
                      <div className="truncate text-[10px] text-[#D2D2D2]">
                        {ch.category} · {ch.countryCode}
                      </div>
                    </div>

                    <div className="absolute right-0 bottom-0 left-0 h-[3px] bg-white/20">
                      <div
                        className="h-full bg-[#E50914]"
                        style={{ width: `${ch.programProgressPercent}%` }}
                      />
                    </div>
                  </div>
                </motion.div>
              );
            }

            return (
              <motion.div
                key={ch.id}
                layoutId={`card-${title}-${ch.id}`}
                onMouseEnter={(e) => handleCardEnter(ch, e.currentTarget)}
                onMouseLeave={handleCardLeave}
                onClick={() => onOpenGuide(ch)}
                className="relative aspect-video w-[220px] shrink-0 cursor-pointer overflow-hidden rounded-[4px] border border-white/10 bg-[#181818] transition-colors hover:border-white/35 sm:w-[258px]"
                style={{ background: ch.previewBackdrop }}
              >
                <span className="absolute top-2 left-2 rounded-[4px] bg-black/75 px-1.5 py-0.5 text-[10px] font-bold uppercase tracking-[0.08em] text-[#D2D2D2]">
                  CH {ch.channelNumber}
                </span>
                <span className="absolute top-2 right-2 inline-flex items-center gap-1 rounded-[4px] bg-black/75 px-1.5 py-0.5 text-[10px] font-bold uppercase tracking-[0.08em] text-white">
                  <span className="animate-live-dot h-1.5 w-1.5 rounded-full bg-[#E50914]" />
                  LIVE
                </span>

                <div className="relative flex h-full flex-col justify-between">
                  <div className="flex flex-1 items-center justify-center overflow-hidden p-3 pt-7 pb-10">
                    {ch.logoUrl ? (
                      <div className="flex h-full w-full items-center justify-center rounded-[4px] bg-white/95 p-2">
                        <img
                          src={ch.logoUrl}
                          alt={ch.name}
                          className="h-full w-full object-contain"
                        />
                      </div>
                    ) : (
                      <span className="text-2xl font-black tracking-[-0.03em] text-white/90">
                        {ch.name
                          .split(" ")
                          .slice(0, 2)
                          .map((w) => w[0])
                          .join("")
                          .toUpperCase()}
                      </span>
                    )}
                  </div>

                  <div className="pointer-events-none absolute right-0 bottom-0 left-0 bg-gradient-to-t from-black/95 via-black/70 to-transparent px-3 pt-5 pb-2">
                    <div className="truncate text-sm font-bold text-white">
                      {ch.name}
                    </div>
                    <div className="flex items-center justify-between gap-2 text-[11px] text-[#D2D2D2]">
                      <span className="truncate">{ch.category}</span>
                      <span className="shrink-0 font-semibold text-[#46D369]">
                        {ch.resolution === "4K ULTRA HD" ? "4K" : ch.resolution}
                      </span>
                    </div>
                  </div>
                </div>

                <div className="absolute right-0 bottom-0 left-0 h-[3px] bg-white/20">
                  <div
                    className="h-full bg-[#E50914]"
                    style={{ width: `${ch.programProgressPercent}%` }}
                  />
                </div>
              </motion.div>
            );
          })}
        </div>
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
            onWatchLive={onWatchLive}
            onToggleFavorite={onToggleFavorite}
            onTogglePin={onTogglePin}
            onOpenGuide={onOpenGuide}
          />
        )}
      </AnimatePresence>
    </section>
  );
}
