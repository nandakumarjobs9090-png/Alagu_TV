import { createPortal } from "react-dom";
import { motion } from "motion/react";
import { Check, ChevronDown, Pin, Play, Plus } from "lucide-react";
import { HlsVideo } from "./HlsVideo";
import type { Channel } from "../data/channels";

interface HoverCardPortalProps {
  channel: Channel;
  anchorRect: DOMRect;
  isFavorite: boolean;
  isPinned: boolean;
  onMouseEnter: () => void;
  onMouseLeave: () => void;
  onWatchLive: (ch: Channel) => void;
  onToggleFavorite: (ch: Channel) => void;
  onTogglePin: (ch: Channel) => void;
  onOpenGuide: (ch: Channel) => void;
}

export function HoverCardPortal({
  channel,
  anchorRect,
  isFavorite,
  isPinned,
  onMouseEnter,
  onMouseLeave,
  onWatchLive,
  onToggleFavorite,
  onTogglePin,
  onOpenGuide,
}: HoverCardPortalProps) {
  const baseWidth = Math.max(anchorRect.width, 230);
  const expandedWidth = Math.min(Math.round(baseWidth * 1.4), 340);
  const centerX = anchorRect.left + anchorRect.width / 2;
  const clampedLeft = Math.max(
    16,
    Math.min(window.innerWidth - expandedWidth - 16, centerX - expandedWidth / 2)
  );
  const topPos = Math.max(76, anchorRect.top + window.scrollY - 36);

  return createPortal(
    <motion.div
      initial={{ opacity: 0, scale: 0.78 }}
      animate={{ opacity: 1, scale: 1 }}
      exit={{ opacity: 0, scale: 0.85 }}
      transition={{ duration: 0.2, ease: [0.22, 1, 0.36, 1] }}
      onMouseEnter={onMouseEnter}
      onMouseLeave={onMouseLeave}
      style={{
        position: "absolute",
        top: topPos,
        left: clampedLeft,
        width: expandedWidth,
        zIndex: 50,
        boxShadow: "0 14px 28px rgba(0,0,0,0.75)",
      }}
      className="overflow-hidden rounded-[4px] border border-white/15 bg-[#181818]"
    >
      {/* Top half: live muted HLS stream preview */}
      <div
        className="relative aspect-video w-full cursor-pointer overflow-hidden bg-black"
        style={{ background: channel.previewBackdrop }}
        onClick={() => onWatchLive(channel)}
      >
        <HlsVideo
          src={channel.streamUrl}
          muted
          autoPlay
          className="h-full w-full object-cover"
        />
        <span className="absolute top-2 left-2 rounded-[4px] bg-black/75 px-1.5 py-0.5 text-[10px] font-bold uppercase tracking-[0.08em] text-[#D2D2D2]">
          CH {channel.channelNumber}
        </span>
        <span className="absolute top-2 right-2 inline-flex items-center gap-1 rounded-[4px] bg-[#E50914] px-1.5 py-0.5 text-[10px] font-bold uppercase tracking-[0.08em] text-white">
          <span className="animate-live-dot h-1.5 w-1.5 rounded-full bg-white" />
          LIVE
        </span>
      </div>

      {/* Bottom drawer */}
      <div className="p-3.5">
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-2">
            <button
              type="button"
              aria-label="Watch Live"
              onClick={() => onWatchLive(channel)}
              className="flex h-8 w-8 items-center justify-center rounded-full bg-white text-black transition hover:bg-white/85"
            >
              <Play className="h-4 w-4 fill-black" />
            </button>
            <button
              type="button"
              aria-label={isFavorite ? "Remove from Favorites" : "Add to Favorites"}
              onClick={() => onToggleFavorite(channel)}
              className="flex h-8 w-8 items-center justify-center rounded-full border border-white/40 bg-[#181818] text-white transition hover:border-white"
            >
              {isFavorite ? <Check className="h-4 w-4 text-[#46D369]" /> : <Plus className="h-4 w-4" />}
            </button>
            <button
              type="button"
              aria-label={isPinned ? "Unpin from Top" : "Pin to Top"}
              onClick={() => onTogglePin(channel)}
              className={`flex h-8 w-8 items-center justify-center rounded-full border transition ${
                isPinned
                  ? "border-[#E50914] bg-[#E50914]/20 text-white"
                  : "border-white/40 bg-[#181818] text-white hover:border-white"
              }`}
            >
              <Pin className="h-3.5 w-3.5" />
            </button>
          </div>

          <button
            type="button"
            aria-label="Open EPG Schedule"
            onClick={() => onOpenGuide(channel)}
            className="flex h-8 w-8 items-center justify-center rounded-full border border-white/40 bg-[#181818] text-white transition hover:border-white"
          >
            <ChevronDown className="h-4 w-4" />
          </button>
        </div>

        <div className="mt-2.5 flex flex-wrap items-center gap-2 text-[11px] font-semibold">
          <span className="inline-flex items-center gap-1 text-[#E50914]">
            <span className="h-1.5 w-1.5 rounded-full bg-[#E50914]" />
            LIVE
          </span>
          <span className="rounded-[2px] border border-[#46D369]/50 px-1 text-[10px] font-bold uppercase tracking-[0.08em] text-[#46D369]">
            {channel.resolution}
          </span>
          <span className="rounded-[2px] border border-white/30 px-1 text-[10px] uppercase tracking-[0.08em] text-[#D2D2D2]">
            {channel.countryCode}
          </span>
        </div>

        <div className="mt-1.5 truncate text-sm font-bold text-white">
          {channel.name}
        </div>
        <div className="truncate text-xs text-[#D2D2D2]">
          {channel.currentProgram}
        </div>
        <div className="mt-1.5 text-[11px] text-[#808080]">
          {channel.category} • 24/7 • {channel.language}
        </div>
      </div>
    </motion.div>,
    document.body
  );
}
