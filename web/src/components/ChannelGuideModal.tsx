import { motion } from "motion/react";
import { Check, Play, Plus, X } from "lucide-react";
import { HlsVideo } from "./HlsVideo";
import type { Channel } from "../data/channels";

interface ChannelGuideModalProps {
  channel: Channel;
  allChannels: Channel[];
  isFavorite: boolean;
  onClose: () => void;
  onWatchLive: (ch: Channel) => void;
  onToggleFavorite: (ch: Channel) => void;
  onSelectSimilar: (ch: Channel) => void;
}

export function ChannelGuideModal({
  channel,
  allChannels,
  isFavorite,
  onClose,
  onWatchLive,
  onToggleFavorite,
  onSelectSimilar,
}: ChannelGuideModalProps) {
  const similar = allChannels
    .filter((c) => c.id !== channel.id && c.category === channel.category)
    .slice(0, 6);

  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      exit={{ opacity: 0 }}
      onClick={onClose}
      className="fixed inset-0 z-50 flex items-start justify-center overflow-y-auto bg-black/75 p-4 pt-10 pb-16"
    >
      <motion.div
        role="dialog"
        aria-modal="true"
        aria-label={channel.name}
        layoutId={`guide-${channel.id}`}
        initial={{ scale: 0.94, opacity: 0, y: 16 }}
        animate={{ scale: 1, opacity: 1, y: 0 }}
        exit={{ scale: 0.95, opacity: 0 }}
        transition={{ duration: 0.25, ease: [0.22, 1, 0.36, 1] }}
        onClick={(e) => e.stopPropagation()}
        className="relative w-full max-w-[850px] overflow-hidden rounded-[4px] border border-white/15 bg-[#181818] shadow-[0_24px_60px_rgba(0,0,0,0.85)]"
      >
        {/* Preview Header */}
        <div
          className="relative aspect-video w-full bg-black"
          style={{ background: channel.previewBackdrop }}
        >
          <HlsVideo
            src={channel.streamUrl}
            muted
            autoPlay
            className="h-full w-full object-cover"
          />
          <div
            className="pointer-events-none absolute inset-0"
            style={{
              background:
                "linear-gradient(to top, #181818 4%, rgba(24,24,24,0.45) 45%, transparent 80%)",
            }}
          />

          <button
            type="button"
            aria-label="Close guide"
            onClick={onClose}
            className="absolute top-4 right-4 flex h-9 w-9 items-center justify-center rounded-full border border-white/40 bg-black/70 text-white transition hover:border-white"
          >
            <X className="h-4 w-4" />
          </button>

          <div className="absolute right-6 bottom-6 left-6">
            <div className="mb-2 flex items-center gap-2 text-xs font-bold uppercase tracking-[0.08em]">
              <span className="inline-flex items-center gap-1 rounded-[4px] bg-[#E50914] px-2 py-0.5 text-white">
                <span className="animate-live-dot h-1.5 w-1.5 rounded-full bg-white" />
                LIVE
              </span>
              <span className="text-[#46D369]">{channel.resolution}</span>
              <span className="text-[#D2D2D2]">CH {channel.channelNumber}</span>
            </div>
            <h2 className="text-2xl font-black tracking-[-0.03em] text-white sm:text-4xl">
              {channel.name}
            </h2>
            <div className="mt-4 flex flex-wrap items-center gap-3">
              <button
                type="button"
                onClick={() => onWatchLive(channel)}
                className="inline-flex items-center gap-2 rounded-[4px] bg-white px-5 py-2 text-sm font-bold text-black transition hover:bg-white/85"
              >
                <Play className="h-4 w-4 fill-black" />
                Watch Live
              </button>
              <button
                type="button"
                onClick={() => onToggleFavorite(channel)}
                className="inline-flex items-center gap-2 rounded-[4px] border border-white/40 bg-black/50 px-4 py-2 text-sm font-semibold text-white transition hover:border-white"
              >
                {isFavorite ? (
                  <>
                    <Check className="h-4 w-4 text-[#46D369]" />
                    In Favorites
                  </>
                ) : (
                  <>
                    <Plus className="h-4 w-4" />
                    Favorite Channel
                  </>
                )}
              </button>
            </div>
          </div>
        </div>

        {/* Metadata + EPG */}
        <div className="space-y-6 p-6">
          <div className="grid gap-4 border-b border-white/10 pb-5 sm:grid-cols-3">
            <div className="sm:col-span-2">
              <div className="text-xs font-semibold uppercase tracking-[0.08em] text-[#808080]">
                On Air Now
              </div>
              <div className="mt-1 text-lg font-bold text-white">
                {channel.currentProgram}
              </div>
              <div className="mt-2 h-[3px] w-full max-w-sm overflow-hidden rounded-[2px] bg-white/15">
                <div
                  className="h-full bg-[#E50914]"
                  style={{ width: `${channel.programProgressPercent}%` }}
                />
              </div>
            </div>
            <div className="space-y-1 text-xs text-[#D2D2D2]">
              <div>
                <span className="text-[#808080]">Country:</span> {channel.country} ({channel.countryCode})
              </div>
              <div>
                <span className="text-[#808080]">Language:</span> {channel.language}
              </div>
              <div>
                <span className="text-[#808080]">Category:</span> {channel.category}
              </div>
              <div>
                <span className="text-[#808080]">Channel:</span> CH {channel.channelNumber}
              </div>
            </div>
          </div>

          {/* Today's Broadcast Schedule */}
          <div>
            <h3 className="mb-3 text-base font-bold text-white">
              Today&apos;s Broadcast Schedule (EPG)
            </h3>
            <div className="divide-y divide-white/10 rounded-[4px] border border-white/10 bg-[#141414]">
              {channel.epgSchedule.map((slot) => {
                const isLive = slot.status === "live";
                return (
                  <div
                    key={`${slot.time}-${slot.title}`}
                    className={`flex items-center justify-between gap-4 px-4 py-3 text-sm ${
                      isLive ? "border-l-4 border-l-[#E50914] bg-[#E50914]/10" : ""
                    }`}
                  >
                    <div className="flex items-center gap-4">
                      <span className="w-12 font-mono text-xs font-semibold text-[#D2D2D2]">
                        {slot.time}
                      </span>
                      <span className={slot.status === "past" ? "text-[#808080]" : "font-medium text-white"}>
                        {slot.title}
                      </span>
                    </div>
                    <span
                      className={`text-[11px] font-bold uppercase tracking-[0.08em] ${
                        isLive
                          ? "text-[#E50914]"
                          : slot.status === "past"
                          ? "text-[#808080]"
                          : "text-[#D2D2D2]"
                      }`}
                    >
                      {isLive ? "● Live Now" : slot.status === "past" ? "Ended" : "Up Next"}
                    </span>
                  </div>
                );
              })}
            </div>
          </div>

          {/* Similar Channels 3-column grid */}
          {similar.length > 0 && (
            <div>
              <h3 className="mb-3 text-base font-bold text-white">
                Similar {channel.category} Channels
              </h3>
              <div className="grid grid-cols-1 gap-3 sm:grid-cols-3">
                {similar.map((sim) => (
                  <button
                    key={sim.id}
                    type="button"
                    onClick={() => onSelectSimilar(sim)}
                    className="overflow-hidden rounded-[4px] border border-white/10 bg-[#141414] text-left transition hover:border-white/40"
                  >
                    <div
                      className="flex h-20 items-center justify-between px-3"
                      style={{ background: sim.previewBackdrop }}
                    >
                      <span className="text-xs font-bold text-white">
                        CH {sim.channelNumber}
                      </span>
                      <span className="text-[10px] font-bold uppercase text-[#46D369]">
                        {sim.resolution}
                      </span>
                    </div>
                    <div className="p-2.5">
                      <div className="truncate text-sm font-bold text-white">
                        {sim.name}
                      </div>
                      <div className="truncate text-xs text-[#808080]">
                        {sim.currentProgram}
                      </div>
                    </div>
                  </button>
                ))}
              </div>
            </div>
          )}
        </div>
      </motion.div>
    </motion.div>
  );
}
