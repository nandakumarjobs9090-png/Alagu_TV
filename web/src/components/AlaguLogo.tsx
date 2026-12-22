export function AlaguRibbonIcon({ className = "h-8 w-8" }: { className?: string }) {
  return (
    <svg viewBox="0 0 100 100" className={className} aria-hidden="true">
      <defs>
        <linearGradient id="alaguLegDark" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stopColor="#B20710" />
          <stop offset="100%" stopColor="#83050B" />
        </linearGradient>
        <linearGradient id="alaguRibbonBright" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0%" stopColor="#F40612" />
          <stop offset="100%" stopColor="#E50914" />
        </linearGradient>
      </defs>
      <rect width="100" height="100" rx="8" fill="#000000" />
      {/* Left ribbon leg */}
      <polygon points="41,14 55,14 31,86 17,86" fill="url(#alaguLegDark)" />
      {/* Crossbar */}
      <polygon points="33,57 67,57 70,69 30,69" fill="#B20710" />
      {/* Right overlapping ribbon leg with shadow fold */}
      <polygon points="44,14 59,14 83,86 68,86" fill="url(#alaguRibbonBright)" />
      {/* Subtle fold shadow at apex */}
      <polygon points="44,14 51,14 43,38 38,32" fill="#000000" fillOpacity="0.28" />
    </svg>
  );
}

export function AlaguWordmark({ compact = false }: { compact?: boolean }) {
  return (
    <span className="inline-flex items-center gap-2">
      <AlaguRibbonIcon className={compact ? "h-7 w-7" : "h-9 w-9"} />
      <span className="flex items-baseline gap-1.5 font-black tracking-[-0.04em]">
        <span className="text-white">ALAGU</span>
        <span className="text-[#E50914]">CLOUD TV</span>
      </span>
    </span>
  );
}
