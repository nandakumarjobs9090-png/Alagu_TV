import { useEffect, useRef, useState } from "react";
import { motion, AnimatePresence } from "motion/react";
import {
  ArrowLeft,
  ChevronDown,
  ChevronUp,
  ListVideo,
  Maximize2,
  Pause,
  PictureInPicture2,
  Play,
  Volume2,
  VolumeX,
  X,
} from "lucide-react";
import { HlsVideo, type HlsQualityLevel } from "./HlsVideo";
import type { Channel } from "../data/channels";

interface FullscreenPlayerProps {
  channel: Channel;
  channels: Channel[];
  onClose: () => void;
  onSelectChannel: (ch: Channel) => void;
}

export function FullscreenPlayer({
  channel,
  channels,
  onClose,
  onSelectChannel,
}: FullscreenPlayerProps) {
  const [hudVisible, setHudVisible] = useState(true);
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [muted, setMuted] = useState(false);
  const [paused, setPaused] = useState(false);
  const [aspectMode, setAspectMode] = useState<"contain" | "cover" | "fill">("contain");
  const [levels, setLevels] = useState<HlsQualityLevel[]>([]);
  const [preferredLevel, setPreferredLevel] = useState(-1);
  const videoElRef = useRef<HTMLVideoElement | null>(null);
  const idleTimerRef = useRef<number | null>(null);

  const resetIdle = () => {
    setHudVisible(true);
    if (idleTimerRef.current) window.clearTimeout(idleTimerRef.current);
    idleTimerRef.current = window.setTimeout(() => {
      if (!drawerOpen) setHudVisible(false);
    }, 3000);
  };

  useEffect(() => {
    const prevOverflow = document.body.style.overflow;
    document.body.style.overflow = "hidden";
    return () => {
      document.body.style.overflow = prevOverflow;
    };
  }, []);

  useEffect(() => {
    resetIdle();
    const onKey = (e: KeyboardEvent) => {
      if (e.key === "Escape") onClose();
      if (e.key === "ArrowUp") zap(-1);
      if (e.key === "ArrowDown") zap(1);
    };
    window.addEventListener("keydown", onKey);
    return () => {
      window.removeEventListener("keydown", onKey);
      if (idleTimerRef.current) window.clearTimeout(idleTimerRef.current);
    };
  }, [channel.id, drawerOpen]);

  const zap = (delta: -1 | 1) => {
    const idx = channels.findIndex((c) => c.id === channel.id);
    if (idx < 0 || channels.length === 0) return;
    const nextIdx = (idx + delta + channels.length) % channels.length;
    setPreferredLevel(-1);
    onSelectChannel(channels[nextIdx]);
  };

  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      exit={{ opacity: 0 }}
      onMouseMove={resetIdle}
      onClick={resetIdle}
      className="fixed inset-0 z-[80] bg-black"
    >
      <HlsVideo
        src={channel.streamUrl}
        muted={muted}
        paused={paused}
        videoElRef={videoElRef}
        autoPlay
        preferredLevel={preferredLevel}
        onLevels={setLevels}
        className={`h-full w-full ${
          aspectMode === "cover"
            ? "object-cover"
            : aspectMode === "fill"
            ? "object-fill"
            : "object-contain"
        }`}
      />

      {/* Auto-hiding HUD */}
      <AnimatePresence>
        {hudVisible && (
          <motion.div
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            className="pointer-events-none fixed inset-0 flex flex-col justify-between bg-gradient-to-b from-black/80 via-transparent to-black/85 p-4 sm:p-6"
          >
            {/* Top HUD */}
            <div className="pointer-events-auto flex items-center justify-between gap-4">
              <div className="flex items-center gap-3">
                <button
                  type="button"
                  onClick={onClose}
                  className="inline-flex items-center gap-2 rounded-[4px] border border-white/30 bg-black/60 px-3.5 py-2 text-xs font-bold uppercase tracking-[0.08em] text-white transition hover:border-white"
                >
                  <ArrowLeft className="h-4 w-4" />
                  Back
                </button>
                <div>
                  <div className="flex items-center gap-2">
                    <span className="inline-flex items-center gap-1 rounded-[4px] bg-[#E50914] px-2 py-0.5 text-[10px] font-bold uppercase tracking-[0.08em] text-white">
                      LIVE
                    </span>
                    <span className="text-xs font-semibold text-[#D2D2D2]">
                      CH {channel.channelNumber}
                    </span>
                    <span className="text-xs font-bold text-[#46D369]">
                      {channel.resolution}
                    </span>
                  </div>
                  <div className="text-lg font-bold text-white sm:text-xl">
                    {channel.name}
                  </div>
                </div>
              </div>

              <div className="flex items-center gap-2">
                {levels.length > 0 && (
                  <select
                    aria-label="Stream Quality"
                    value={preferredLevel}
                    onChange={(e) => setPreferredLevel(Number(e.target.value))}
                    className="rounded-[4px] border border-white/30 bg-black/75 px-2.5 py-1.5 text-xs font-semibold text-white focus:outline-none"
                  >
                    <option value={-1}>Auto Quality</option>
                    {levels.map((lvl) => (
                      <option key={lvl.index} value={lvl.index}>
                        {lvl.label}
                      </option>
                    ))}
                  </select>
                )}

                <button
                  type="button"
                  onClick={() => setDrawerOpen((v) => !v)}
                  className="inline-flex items-center gap-1.5 rounded-[4px] border border-white/30 bg-black/60 px-3 py-1.5 text-xs font-bold uppercase tracking-[0.08em] text-white transition hover:border-white"
                >
                  <ListVideo className="h-4 w-4" />
                  Channels
                </button>
              </div>
            </div>

            {/* Bottom Now & Next + Zap Controls */}
            <div className="pointer-events-auto flex flex-wrap items-end justify-between gap-4">
              <div className="max-w-xl">
                <div className="text-[11px] font-bold uppercase tracking-[0.08em] text-[#E50914]">
                  Now Playing
                </div>
                <div className="text-base font-bold text-white sm:text-lg">
                  {channel.currentProgram}
                </div>
                <div className="text-xs text-[#D2D2D2]">
                  Up Next: {channel.nextProgram}
                </div>
                <div className="mt-2 h-[3px] w-72 overflow-hidden rounded-[2px] bg-white/25">
                  <div
                    className="h-full bg-[#E50914]"
                    style={{ width: `${channel.programProgressPercent}%` }}
                  />
                </div>
              </div>

              <div className="flex flex-wrap items-center gap-2">
                <button
                  type="button"
                  aria-label={paused ? "Play" : "Pause"}
                  onClick={() => setPaused((p) => !p)}
                  className="flex h-10 w-10 items-center justify-center rounded-full border border-white/40 bg-black/60 text-white transition hover:border-white"
                >
                  {paused ? <Play className="h-4 w-4 fill-white" /> : <Pause className="h-4 w-4" />}
                </button>
                <button
                  type="button"
                  aria-label="Toggle Mute"
                  onClick={() => setMuted((m) => !m)}
                  className="flex h-10 w-10 items-center justify-center rounded-full border border-white/40 bg-black/60 text-white transition hover:border-white"
                >
                  {muted ? <VolumeX className="h-4 w-4" /> : <Volume2 className="h-4 w-4" />}
                </button>
                <button
                  type="button"
                  onClick={() =>
                    setAspectMode((a) =>
                      a === "contain" ? "cover" : a === "cover" ? "fill" : "contain"
                    )
                  }
                  className="inline-flex items-center gap-1 rounded-[4px] border border-white/30 bg-black/65 px-3 py-2 text-xs font-bold text-white transition hover:border-white"
                >
                  <Maximize2 className="h-3.5 w-3.5" />
                  {aspectMode === "contain" ? "Fit" : aspectMode === "cover" ? "Zoom" : "Stretch"}
                </button>
                <button
                  type="button"
                  aria-label="Picture in Picture"
                  onClick={() => {
                    const v = videoElRef.current;
                    if (v && document.pictureInPictureEnabled) {
                      v.requestPictureInPicture?.().catch(() => {});
                    }
                  }}
                  className="hidden items-center gap-1 rounded-[4px] border border-white/30 bg-black/65 px-3 py-2 text-xs font-bold text-white transition hover:border-white sm:inline-flex"
                >
                  <PictureInPicture2 className="h-3.5 w-3.5" /> PiP
                </button>
                <button
                  type="button"
                  onClick={() => zap(-1)}
                  className="inline-flex items-center gap-1 rounded-[4px] border border-white/30 bg-black/65 px-3.5 py-2 text-xs font-bold text-white transition hover:border-white"
                >
                  <ChevronUp className="h-4 w-4" /> CH-
                </button>
                <button
                  type="button"
                  onClick={() => zap(1)}
                  className="inline-flex items-center gap-1 rounded-[4px] border border-white/30 bg-black/65 px-3.5 py-2 text-xs font-bold text-white transition hover:border-white"
                >
                  <ChevronDown className="h-4 w-4" /> CH+
                </button>
              </div>
            </div>
          </motion.div>
        )}
      </AnimatePresence>

      {/* Slide-out Mini Channel Drawer */}
      <AnimatePresence>
        {drawerOpen && (
          <motion.aside
            initial={{ x: 320 }}
            animate={{ x: 0 }}
            exit={{ x: 320 }}
            transition={{ duration: 0.22, ease: [0.22, 1, 0.36, 1] }}
            onClick={(e) => e.stopPropagation()}
            className="fixed top-0 right-0 bottom-0 z-[90] flex w-80 flex-col border-l border-white/15 bg-[#141414]/95 p-4 backdrop-blur-md"
          >
            <div className="mb-3 flex items-center justify-between border-b border-white/10 pb-3">
              <span className="text-sm font-bold uppercase tracking-[0.08em] text-white">
                Channel Drawer ({channels.length})
              </span>
              <button
                type="button"
                aria-label="Close drawer"
                onClick={() => setDrawerOpen(false)}
                className="text-[#D2D2D2] hover:text-white"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
            <div className="no-scrollbar flex-1 space-y-1.5 overflow-y-auto">
              {channels.map((ch) => {
                const active = ch.id === channel.id;
                return (
                  <button
                    key={ch.id}
                    type="button"
                    onClick={() => {
                      onSelectChannel(ch);
                      setDrawerOpen(false);
                    }}
                    className={`flex w-full items-center justify-between rounded-[4px] px-3 py-2.5 text-left transition ${
                      active
                        ? "border-l-4 border-l-[#E50914] bg-[#222222]"
                        : "bg-[#181818] hover:bg-[#222222]"
                    }`}
                  >
                    <div className="min-w-0">
                      <div className="truncate text-sm font-bold text-white">
                        {ch.name}
                      </div>
                      <div className="truncate text-xs text-[#808080]">
                        CH {ch.channelNumber} · {ch.category}
                      </div>
                    </div>
                    <span className="ml-2 shrink-0 text-[10px] font-bold text-[#46D369]">
                      {ch.resolution === "4K ULTRA HD" ? "4K" : ch.resolution}
                    </span>
                  </button>
                );
              })}
            </div>
          </motion.aside>
        )}
      </AnimatePresence>
    </motion.div>
  );
}
