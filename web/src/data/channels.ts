export interface EpgSlot {
  time: string;
  title: string;
  status: "past" | "live" | "upcoming";
}

export interface Channel {
  id: string;
  channelNumber: number;
  name: string;
  logoUrl: string;
  previewBackdrop: string;
  streamUrl: string;
  country: string;
  countryCode: string;
  language: string;
  category: "News" | "Sports" | "Entertainment" | "Movies" | "Music" | "Kids" | "Religious" | "Other";
  resolution: "4K ULTRA HD" | "1080p" | "720p" | "576p" | "LIVE";
  isTop10?: boolean;
  top10Rank?: number;
  currentProgram: string;
  nextProgram: string;
  programProgressPercent: number;
  epgSchedule: EpgSlot[];
}

export interface HouseholdProfile {
  id: string;
  name: string;
  avatarBg: string;
  initial: string;
  defaultCategory: string;
  isKids?: boolean;
  pinProtected?: boolean;
  isCustom?: boolean;
}

export const DEFAULT_PROFILES: HouseholdProfile[] = [
  {
    id: "grandparents",
    name: "Grandparents",
    avatarBg: "#E50914",
    initial: "G",
    defaultCategory: "All Channels",
    pinProtected: true,
  },
  {
    id: "kids",
    name: "Kids",
    avatarBg: "#46D369",
    initial: "K",
    defaultCategory: "Kids",
    isKids: true,
    pinProtected: true,
  },
  {
    id: "adults",
    name: "Adults",
    avatarBg: "#1D4ED8",
    initial: "A",
    defaultCategory: "All Channels",
    pinProtected: false,
  },
];

export const PROFILE_COLORS = [
  "#E50914",
  "#1D4ED8",
  "#46D369",
  "#B45309",
  "#7C3AED",
  "#0D9488",
];

export function loadProfiles(): HouseholdProfile[] {
  try {
    const raw = localStorage.getItem("alagu_custom_profiles");
    const custom: HouseholdProfile[] = raw ? JSON.parse(raw) : [];
    return [...DEFAULT_PROFILES, ...custom];
  } catch {
    return DEFAULT_PROFILES;
  }
}

export function saveCustomProfiles(custom: HouseholdProfile[]): void {
  localStorage.setItem("alagu_custom_profiles", JSON.stringify(custom));
}

export function getProfilePin(): string {
  return localStorage.getItem("alagu_pin") || "1234";
}

export function setProfilePin(newPin: string): void {
  localStorage.setItem("alagu_pin", newPin);
}

export function consumeDailyPinHint(): boolean {
  const today = new Date().toISOString().slice(0, 10);
  try {
    const raw = localStorage.getItem("alagu_pin_hint_log");
    const parsed = raw ? JSON.parse(raw) : { date: today, count: 0 };
    const count = parsed.date === today ? Number(parsed.count || 0) : 0;
    if (count >= 2) return false;
    localStorage.setItem(
      "alagu_pin_hint_log",
      JSON.stringify({ date: today, count: count + 1 })
    );
    return true;
  } catch {
    return false;
  }
}

export interface PlaylistSource {
  id: string;
  label: string;
  kind: "country" | "language";
  code: string;
  url: string;
}

export const COUNTRY_SOURCES: PlaylistSource[] = [
  { id: "country_in", label: "India (IN)", kind: "country", code: "IN", url: "https://iptv-org.github.io/iptv/countries/in.m3u" },
  { id: "country_us", label: "United States (US)", kind: "country", code: "US", url: "https://iptv-org.github.io/iptv/countries/us.m3u" },
  { id: "country_gb", label: "United Kingdom (UK)", kind: "country", code: "GB", url: "https://iptv-org.github.io/iptv/countries/gb.m3u" },
  { id: "country_ae", label: "UAE (AE)", kind: "country", code: "AE", url: "https://iptv-org.github.io/iptv/countries/ae.m3u" },
  { id: "country_de", label: "Germany (DE)", kind: "country", code: "DE", url: "https://iptv-org.github.io/iptv/countries/de.m3u" },
  { id: "country_sg", label: "Singapore (SG)", kind: "country", code: "SG", url: "https://iptv-org.github.io/iptv/countries/sg.m3u" },
  { id: "country_ca", label: "Canada (CA)", kind: "country", code: "CA", url: "https://iptv-org.github.io/iptv/countries/ca.m3u" },
  { id: "country_au", label: "Australia (AU)", kind: "country", code: "AU", url: "https://iptv-org.github.io/iptv/countries/au.m3u" },
];

export const LANGUAGE_SOURCES: PlaylistSource[] = [
  { id: "lang_tam", label: "Tamil", kind: "language", code: "TAM", url: "https://iptv-org.github.io/iptv/languages/tam.m3u" },
  { id: "lang_hin", label: "Hindi", kind: "language", code: "HIN", url: "https://iptv-org.github.io/iptv/languages/hin.m3u" },
  { id: "lang_eng", label: "English", kind: "language", code: "ENG", url: "https://iptv-org.github.io/iptv/languages/eng.m3u" },
  { id: "lang_mal", label: "Malayalam", kind: "language", code: "MAL", url: "https://iptv-org.github.io/iptv/languages/mal.m3u" },
  { id: "lang_tel", label: "Telugu", kind: "language", code: "TEL", url: "https://iptv-org.github.io/iptv/languages/tel.m3u" },
  { id: "lang_kan", label: "Kannada", kind: "language", code: "KAN", url: "https://iptv-org.github.io/iptv/languages/kan.m3u" },
];

export const ALL_PLAYLIST_SOURCES: PlaylistSource[] = [...COUNTRY_SOURCES, ...LANGUAGE_SOURCES];

function makeEpg(channelName: string, category: string): EpgSlot[] {
  return [
    { time: "19:30", title: `${channelName} Evening Hour`, status: "past" },
    { time: "20:00", title: `${category} Prime Bulletin`, status: "past" },
    { time: "21:00", title: `${channelName} Live Broadcast`, status: "live" },
    { time: "22:00", title: `${category} Late Edition`, status: "upcoming" },
    { time: "23:00", title: `Overnight ${category} Stream`, status: "upcoming" },
  ];
}

export async function detectInitialSourceId(): Promise<string> {
  const saved = localStorage.getItem("alagu_source_id");
  if (saved && ALL_PLAYLIST_SOURCES.some((s) => s.id === saved)) {
    return saved;
  }
  try {
    const res = await fetch("https://ipapi.co/json/", { signal: AbortSignal.timeout(2500) });
    if (res.ok) {
      const data = await res.json();
      const cc = String(data?.country_code || "").toUpperCase();
      const match = COUNTRY_SOURCES.find((c) => c.code === cc);
      if (match) return match.id;
    }
  } catch {
    // Fallback to timezone
  }
  const tz = Intl.DateTimeFormat().resolvedOptions().timeZone || "";
  if (tz.includes("Kolkata") || tz.includes("Calcutta")) return "country_in";
  if (tz.includes("London")) return "country_gb";
  if (tz.includes("Dubai")) return "country_ae";
  if (tz.includes("Berlin")) return "country_de";
  if (tz.includes("America/")) return "country_us";
  return "country_in";
}

export async function fetchM3uAsChannels(source: PlaylistSource): Promise<Channel[]> {
  const res = await fetch(source.url);
  if (!res.ok) throw new Error(`HTTP ${res.status}`);
  const text = await res.text();
  return parseM3uText(text, source);
}

export function parseM3uText(text: string, source: PlaylistSource): Channel[] {
  const lines = text.split(/\r?\n/);
  const out: Channel[] = [];
  const seen = new Set<string>();
  let pendingName = "";
  let pendingLogo = "";
  let pendingCat: Channel["category"] = "Entertainment";
  let pendingQual: Channel["resolution"] = "LIVE";

  for (const raw of lines) {
    const line = raw.trim();
    if (line.startsWith("#EXTINF:")) {
      const logoM = line.match(/tvg-logo="([^"]*)"/);
      pendingLogo = logoM ? logoM[1] : "";
      const grpM = line.match(/group-title="([^"]*)"/);
      const g = (grpM ? grpM[1] : "").toLowerCase();
      if (g.includes("news")) pendingCat = "News";
      else if (g.includes("sport")) pendingCat = "Sports";
      else if (g.includes("movie")) pendingCat = "Movies";
      else if (g.includes("music")) pendingCat = "Music";
      else if (g.includes("kid")) pendingCat = "Kids";
      else if (g.includes("relig")) pendingCat = "Religious";
      else if (g.includes("entertainment") || g.includes("general") || g.includes("comedy")) pendingCat = "Entertainment";
      else pendingCat = "Other";

      const comma = line.lastIndexOf(",");
      const titleRaw = comma >= 0 ? line.slice(comma + 1).trim() : "Channel";
      if (titleRaw.includes("2160p") || titleRaw.includes("4K")) pendingQual = "4K ULTRA HD";
      else if (titleRaw.includes("1080p")) pendingQual = "1080p";
      else if (titleRaw.includes("720p")) pendingQual = "720p";
      else if (titleRaw.includes("576p") || titleRaw.includes("480p")) pendingQual = "576p";
      else pendingQual = "LIVE";

      pendingName =
        titleRaw.replace(/\s*\([^)]*\)/g, "").replace(/\s*\[[^\]]*\]/g, "").trim() ||
        "Live Channel";
    } else if (line && !line.startsWith("#") && pendingName) {
      if (!seen.has(line)) {
        seen.add(line);
        const num = 100 + out.length + 1;
        const hue = Math.abs(pendingName.split("").reduce((a, c) => a * 31 + c.charCodeAt(0), 7)) % 360;
        out.push({
          id: `${source.id}-${num}-${out.length}`,
          channelNumber: num,
          name: pendingName,
          logoUrl: pendingLogo,
          previewBackdrop: `radial-gradient(circle at 75% 25%, hsla(${hue}, 65%, 42%, 0.42), transparent 55%), linear-gradient(135deg, #1b1b22 0%, #141414 100%)`,
          streamUrl: line,
          country: source.kind === "country" ? source.label.replace(/\s*\([^)]*\)/, "") : "Global",
          countryCode: source.code,
          language: source.kind === "language" ? source.label : "Regional",
          category: pendingCat,
          resolution: pendingQual,
          currentProgram: `${pendingName} Live Broadcast`,
          nextProgram: `Up Next: ${pendingCat} Programming`,
          programProgressPercent: 45 + ((out.length * 13) % 45),
          epgSchedule: makeEpg(pendingName, pendingCat),
        });
      }
      pendingName = "";
    }
  }
  return out;
}
