import { useEffect, useRef, useState } from "react";
import Hls from "hls.js";

export interface HlsQualityLevel {
  index: number;
  label: string;
  height: number;
}

interface HlsVideoProps {
  src: string;
  muted?: boolean;
  autoPlay?: boolean;
  paused?: boolean;
  videoElRef?: React.MutableRefObject<HTMLVideoElement | null>;
  className?: string;
  preferredLevel?: number;
  onLevels?: (levels: HlsQualityLevel[]) => void;
  onErrorState?: (hasError: boolean) => void;
}

export function HlsVideo({
  src,
  muted = true,
  autoPlay = true,
  paused = false,
  videoElRef,
  className = "",
  preferredLevel = -1,
  onLevels,
  onErrorState,
}: HlsVideoProps) {
  const videoRef = useRef<HTMLVideoElement | null>(null);
  const hlsRef = useRef<Hls | null>(null);
  const [failed, setFailed] = useState(false);

  useEffect(() => {
    const video = videoRef.current;
    if (!video || !src) return;

    setFailed(false);
    onErrorState?.(false);

    if (hlsRef.current) {
      hlsRef.current.destroy();
      hlsRef.current = null;
    }

    if (Hls.isSupported()) {
      const hls = new Hls({
        enableWorker: true,
        lowLatencyMode: true,
        backBufferLength: 30,
      });
      hlsRef.current = hls;

      hls.on(Hls.Events.MANIFEST_PARSED, (_evt, data) => {
        const rawLevels = data.levels || [];
        const heightCounts = new Map<number, number>();
        for (const lvl of rawLevels) {
          const h = lvl.height || 0;
          heightCounts.set(h, (heightCounts.get(h) || 0) + 1);
        }
        const mapped: HlsQualityLevel[] = rawLevels.map((lvl, idx) => {
          const h = lvl.height || 0;
          const dup = (heightCounts.get(h) || 0) > 1;
          const kbps = lvl.bitrate ? `${Math.round(lvl.bitrate / 1000)} kbps` : "";
          const base = h ? `${h}p` : `Level ${idx + 1}`;
          return {
            index: idx,
            height: h,
            label: dup && kbps ? `${base} (${kbps})` : base,
          };
        });
        onLevels?.(mapped);
        if (autoPlay) {
          video.play().catch(() => {});
        }
      });

      hls.on(Hls.Events.ERROR, (_evt, data) => {
        if (data.fatal) {
          if (data.type === Hls.ErrorTypes.NETWORK_ERROR) {
            hls.startLoad();
          } else if (data.type === Hls.ErrorTypes.MEDIA_ERROR) {
            hls.recoverMediaError();
          } else {
            setFailed(true);
            onErrorState?.(true);
            hls.destroy();
          }
        }
      });

      hls.loadSource(src);
      hls.attachMedia(video);
    } else if (video.canPlayType("application/vnd.apple.mpegurl")) {
      video.src = src;
      if (autoPlay) video.play().catch(() => {});
    } else {
      setFailed(true);
      onErrorState?.(true);
    }

    return () => {
      if (hlsRef.current) {
        hlsRef.current.destroy();
        hlsRef.current = null;
      }
    };
  }, [src, autoPlay]);

  useEffect(() => {
    if (videoRef.current) {
      videoRef.current.muted = muted;
    }
  }, [muted]);

  useEffect(() => {
    const v = videoRef.current;
    if (!v) return;
    if (paused) v.pause();
    else if (autoPlay) v.play().catch(() => {});
  }, [paused, autoPlay]);

  useEffect(() => {
    if (hlsRef.current && hlsRef.current.levels?.length) {
      hlsRef.current.currentLevel = preferredLevel;
    }
  }, [preferredLevel]);

  if (failed) {
    return (
      <div className={`flex items-center justify-center bg-[#0b0b0b] text-xs text-[#808080] ${className}`}>
        Stream offline or blocked by CORS in browser
      </div>
    );
  }

  return (
    <video
      ref={(el) => {
        videoRef.current = el;
        if (videoElRef) videoElRef.current = el;
      }}
      muted={muted}
      playsInline
      autoPlay={autoPlay}
      className={className}
    />
  );
}
