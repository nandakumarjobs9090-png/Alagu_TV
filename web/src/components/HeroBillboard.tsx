import { useState } from "react";
import { Info, Play, Volume2, VolumeX } from "lucide-react";
import { HlsVideo } from "./HlsVideo";
import type { Channel } from "../data/channels";

interface HeroBillboardProps {
  channel: Channel;
  onWatchLive: (channel: Channel) => void;
  onOpenGuide: (channel: Channel) => void;
}

export function HeroBillboard({
  channel,
  onWatchLive,
  onOpenGuide,
}: HeroBillboardProps) {
  const [muted, setMuted] = useState(true);

  return (
    <section className="relative h-[85vh] min-h-[540px] w-full overflow-hidden bg-black">
      {/* Live muted HLS preview backdrop */}
      <div
        className="absolute inset-0"
        style={{ background: channel.previewBackdrop }}
      >
        <HlsVideo
          src={channel.streamUrl}
          muted={muted}
          autoPlay
          className="h-full w-full object-cover opacity-85"
        />
      </div>

      {/* Dual-layer Netflix vignette */}
      <div
        className="pointer-events-none absolute inset-0"
        style={{
          background:
            "linear-gradient(77deg, rgba(0,0,0,0.85) 0%, rgba(0,0,0,0.45) 45%, transparent 85%)",
        }}
      />
      <div
        className="pointer-events-none absolute inset-0"
        style={{
          background:
            "linear-gradient(to top, #141414 2%, rgba(20,20,20,0.55) 22%, transparent 45%)",
        }}
      />

      {/* Foreground metadata */}
      <div className="relative z-10 mx-auto flex h-full max-w-[1440px] flex-col justify-end px-4 pb-24 sm:px-8 sm:pb-28">
        <div className="max-w-xl">
          <div className="mb-3 flex flex-wrap items-center gap-2.5">
            <span className="inline-flex items-center gap-1.5 rounded-[4px] bg-[#E50914] px-2.5 py-0.5 text-[11px] font-bold uppercase tracking-[0.08em] text-white">
              <span className="animate-live-dot h-2 w-2 rounded-full bg-white" />
              LIVE
            </span>
            <span className="text-xs font-semibold uppercase tracking-[0.08em] text-[#D2D2D2]">
              CH {channel.channelNumber} · {channel.countryCode} · {channel.category}
            </span>
            <span className="text-xs font-bold uppercase tracking-[0.08em] text-[#46D369]">
              {channel.resolution}
            </span>
          </div>

          <h1 className="text-4xl font-black tracking-[-0.03em] text-white sm:text-6xl">
            {channel.name}
          </h1>

          <p className="mt-3 text-base font-medium text-[#D2D2D2] sm:text-lg">
            {channel.currentProgram}
          </p>

          {/* Live EPG progress bar */}
          <div className="mt-3 max-w-md">
            <div className="mb-1 flex justify-between text-[11px] font-medium text-[#808080]">
              <span>On Air Now ({channel.programProgressPercent}%)</span>
              <span>Next: {channel.nextProgram}</span>
            </div>
            <div className="h-[3px] w-full overflow-hidden rounded-[2px] bg-white/20">
              <div
                className="h-full bg-[#E50914]"
                style={{ width: `${channel.programProgressPercent}%` }}
              />
            </div>
          </div>

          <div className="mt-6 flex flex-wrap items-center gap-3">
            <button
              type="button"
              onClick={() => onWatchLive(channel)}
              className="inline-flex items-center gap-2 rounded-[4px] bg-white px-6 py-2.5 text-sm font-bold text-black transition hover:bg-white/85 sm:text-base"
            >
              <Play className="h-5 w-5 fill-black" />
              Watch Live
            </button>

            <button
              type="button"
              onClick={() => onOpenGuide(channel)}
              className="inline-flex items-center gap-2 rounded-[4px] bg-[#6d6d6e]/70 px-6 py-2.5 text-sm font-bold text-white transition hover:bg-[#6d6d6e]/50 sm:text-base"
            >
              <Info className="h-5 w-5" />
              Channel Guide
            </button>
          </div>
        </div>
      </div>

      {/* Bottom-right Mute/Unmute + Signal badge */}
      <div className="absolute right-4 bottom-24 z-10 flex items-center gap-3 sm:right-8 sm:bottom-28">
        <button
          type="button"
          aria-label={muted ? "Unmute preview" : "Mute preview"}
          onClick={() => setMuted((m) => !m)}
          className="flex h-10 w-10 items-center justify-center rounded-full border border-white/40 bg-black/50 text-white transition hover:border-white hover:bg-black/80"
        >
          {muted ? <VolumeX className="h-4 w-4" /> : <Volume2 className="h-4 w-4" />}
        </button>
        <div className="border-l-2 border-white/70 bg-black/60 py-1 pr-4 pl-3 text-xs font-bold uppercase tracking-[0.08em] text-white">
          LIVE • <span className="text-[#46D369]">{channel.resolution}</span>
        </div>
      </div>
    </section>
  );
}
