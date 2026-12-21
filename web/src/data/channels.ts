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
  category: "News" | "Sports" | "Entertainment" | "Movies" | "Music" | "Kids";
  resolution: "4K ULTRA HD" | "1080p60" | "1080p" | "720p";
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
  subtitle: string;
  avatarBg: string;
  initial: string;
  defaultCategory: string;
}

export const HOUSEHOLD_PROFILES: HouseholdProfile[] = [
  {
    id: "living-room",
    name: "Main Living Room",
    subtitle: "All Global & Regional",
    avatarBg: "#E50914",
    initial: "M",
    defaultCategory: "All Channels",
  },
  {
    id: "sports-hub",
    name: "Sports Hub",
    subtitle: "Live Arenas & Matches",
    avatarBg: "#1D4ED8",
    initial: "S",
    defaultCategory: "Sports",
  },
  {
    id: "kids",
    name: "Kids",
    subtitle: "Animation & Science",
    avatarBg: "#46D369",
    initial: "K",
    defaultCategory: "Kids",
  },
  {
    id: "global-news",
    name: "Global News",
    subtitle: "24/7 World Desks",
    avatarBg: "#B45309",
    initial: "G",
    defaultCategory: "News",
  },
];

// Royalty-free, legal, CORS-friendly HLS (.m3u8) test streams for instant playback
const STREAM_MUX_BBB = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8";
const STREAM_APPLE_BIPBOP =
  "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8";
const STREAM_SINTEL =
  "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8";
const STREAM_TEARS =
  "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8";

function makeEpg(liveTitle: string, nextTitle: string): EpgSlot[] {
  return [
    { time: "19:30", title: "Evening Replay & Highlights", status: "past" },
    { time: "20:00", title: "Prime Bulletin", status: "past" },
    { time: "21:00", title: liveTitle, status: "live" },
    { time: "22:00", title: nextTitle, status: "upcoming" },
    { time: "23:00", title: "Late Night Edition", status: "upcoming" },
  ];
}

export const CHANNELS: Channel[] = [
  {
    id: "ch-101",
    channelNumber: 101,
    name: "Alagu World News",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 75% 25%, rgba(229,9,20,0.45), transparent 55%), linear-gradient(135deg, #1b0a0c 0%, #141414 100%)",
    streamUrl: STREAM_MUX_BBB,
    country: "India",
    countryCode: "IN",
    language: "English",
    category: "News",
    resolution: "1080p60",
    isTop10: true,
    top10Rank: 1,
    currentProgram: "Global Headlines: Asia & Europe Live Desk",
    nextProgram: "World Markets & Tech Closing",
    programProgressPercent: 64,
    epgSchedule: makeEpg("Global Headlines: Asia & Europe Live Desk", "World Markets & Tech Closing"),
  },
  {
    id: "ch-102",
    channelNumber: 102,
    name: "Sun Tamil Prime",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 25% 25%, rgba(233,185,73,0.4), transparent 55%), linear-gradient(135deg, #211807 0%, #141414 100%)",
    streamUrl: STREAM_SINTEL,
    country: "India",
    countryCode: "IN",
    language: "Tamil",
    category: "Entertainment",
    resolution: "1080p",
    isTop10: true,
    top10Rank: 2,
    currentProgram: "Chennai Prime Talk & Music Special",
    nextProgram: "Classic Tamil Cinema Showcase",
    programProgressPercent: 48,
    epgSchedule: makeEpg("Chennai Prime Talk & Music Special", "Classic Tamil Cinema Showcase"),
  },
  {
    id: "ch-103",
    channelNumber: 103,
    name: "Arena Sports UHD",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 80% 30%, rgba(70,211,105,0.35), transparent 55%), linear-gradient(135deg, #071e12 0%, #141414 100%)",
    streamUrl: STREAM_TEARS,
    country: "United Kingdom",
    countryCode: "UK",
    language: "English",
    category: "Sports",
    resolution: "4K ULTRA HD",
    isTop10: true,
    top10Rank: 3,
    currentProgram: "Matchday Live: Premier Stadium Coverage",
    nextProgram: "Post-Match Tactical Breakdown",
    programProgressPercent: 72,
    epgSchedule: makeEpg("Matchday Live: Premier Stadium Coverage", "Post-Match Tactical Breakdown"),
  },
  {
    id: "ch-104",
    channelNumber: 104,
    name: "Sintel Cinema 4K",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 30% 70%, rgba(229,9,20,0.4), transparent 55%), linear-gradient(135deg, #220b16 0%, #141414 100%)",
    streamUrl: STREAM_SINTEL,
    country: "United States",
    countryCode: "US",
    language: "English",
    category: "Movies",
    resolution: "4K ULTRA HD",
    isTop10: true,
    top10Rank: 4,
    currentProgram: "Feature Presentation: Sintel (Director's Cut)",
    nextProgram: "Behind the Open Movie Studio",
    programProgressPercent: 55,
    epgSchedule: makeEpg("Feature Presentation: Sintel (Director's Cut)", "Behind the Open Movie Studio"),
  },
  {
    id: "ch-105",
    channelNumber: 105,
    name: "Kaveri News 24x7",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 70% 20%, rgba(239,68,68,0.38), transparent 55%), linear-gradient(135deg, #1f0c0c 0%, #141414 100%)",
    streamUrl: STREAM_APPLE_BIPBOP,
    country: "India",
    countryCode: "IN",
    language: "Tamil",
    category: "News",
    resolution: "1080p",
    isTop10: true,
    top10Rank: 5,
    currentProgram: "Tamil Nadu District Express",
    nextProgram: "Nightly Debate Hour",
    programProgressPercent: 38,
    epgSchedule: makeEpg("Tamil Nadu District Express", "Nightly Debate Hour"),
  },
  {
    id: "ch-106",
    channelNumber: 106,
    name: "Isai 24/7 Beats",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 65% 35%, rgba(168,85,247,0.4), transparent 55%), linear-gradient(135deg, #1a0c29 0%, #141414 100%)",
    streamUrl: STREAM_MUX_BBB,
    country: "India",
    countryCode: "IN",
    language: "Tamil",
    category: "Music",
    resolution: "1080p",
    isTop10: true,
    top10Rank: 6,
    currentProgram: "Non-Stop Acoustic & Ilaiyaraaja Classics",
    nextProgram: "Midnight Unplugged Sessions",
    programProgressPercent: 81,
    epgSchedule: makeEpg("Non-Stop Acoustic & Ilaiyaraaja Classics", "Midnight Unplugged Sessions"),
  },
  {
    id: "ch-107",
    channelNumber: 107,
    name: "London Metro TV",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 25% 30%, rgba(59,130,246,0.38), transparent 55%), linear-gradient(135deg, #0b1629 0%, #141414 100%)",
    streamUrl: STREAM_APPLE_BIPBOP,
    country: "United Kingdom",
    countryCode: "UK",
    language: "English",
    category: "News",
    resolution: "1080p60",
    isTop10: true,
    top10Rank: 7,
    currentProgram: "Thames Evening Report",
    nextProgram: "UK Weather & Transit Live",
    programProgressPercent: 44,
    epgSchedule: makeEpg("Thames Evening Report", "UK Weather & Transit Live"),
  },
  {
    id: "ch-108",
    channelNumber: 108,
    name: "Toon Planet Kids",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 75% 30%, rgba(70,211,105,0.42), transparent 55%), linear-gradient(135deg, #092214 0%, #141414 100%)",
    streamUrl: STREAM_MUX_BBB,
    country: "United States",
    countryCode: "US",
    language: "English",
    category: "Kids",
    resolution: "1080p",
    isTop10: true,
    top10Rank: 8,
    currentProgram: "Big Buck Bunny & Forest Adventures",
    nextProgram: "Science Explorers Lab",
    programProgressPercent: 29,
    epgSchedule: makeEpg("Big Buck Bunny & Forest Adventures", "Science Explorers Lab"),
  },
  {
    id: "ch-109",
    channelNumber: 109,
    name: "Deccan Cinema HD",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 30% 25%, rgba(245,158,11,0.38), transparent 55%), linear-gradient(135deg, #211408 0%, #141414 100%)",
    streamUrl: STREAM_TEARS,
    country: "India",
    countryCode: "IN",
    language: "Hindi",
    category: "Movies",
    resolution: "1080p",
    isTop10: true,
    top10Rank: 9,
    currentProgram: "Sci-Fi Spotlight: Tears of Steel",
    nextProgram: "Weekend Blockbuster Double",
    programProgressPercent: 60,
    epgSchedule: makeEpg("Sci-Fi Spotlight: Tears of Steel", "Weekend Blockbuster Double"),
  },
  {
    id: "ch-110",
    channelNumber: 110,
    name: "EuroTrack Motorsport",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 70% 60%, rgba(229,9,20,0.4), transparent 55%), linear-gradient(135deg, #1d090a 0%, #141414 100%)",
    streamUrl: STREAM_SINTEL,
    country: "Germany",
    countryCode: "DE",
    language: "German",
    category: "Sports",
    resolution: "1080p60",
    isTop10: true,
    top10Rank: 10,
    currentProgram: "Nurburgring Endurance Qualifying",
    nextProgram: "Paddock Telemetry Review",
    programProgressPercent: 52,
    epgSchedule: makeEpg("Nurburgring Endurance Qualifying", "Paddock Telemetry Review"),
  },
  {
    id: "ch-111",
    channelNumber: 111,
    name: "Dubai Business Live",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 30% 35%, rgba(234,179,8,0.34), transparent 55%), linear-gradient(135deg, #1f1a09 0%, #141414 100%)",
    streamUrl: STREAM_APPLE_BIPBOP,
    country: "UAE",
    countryCode: "AE",
    language: "English",
    category: "News",
    resolution: "1080p",
    currentProgram: "Gulf Markets & Aviation Brief",
    nextProgram: "MENA Founders Roundtable",
    programProgressPercent: 33,
    epgSchedule: makeEpg("Gulf Markets & Aviation Brief", "MENA Founders Roundtable"),
  },
  {
    id: "ch-112",
    channelNumber: 112,
    name: "Madurai Folk & Culture",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 70% 25%, rgba(244,63,94,0.36), transparent 55%), linear-gradient(135deg, #240911 0%, #141414 100%)",
    streamUrl: STREAM_MUX_BBB,
    country: "India",
    countryCode: "IN",
    language: "Tamil",
    category: "Music",
    resolution: "720p",
    currentProgram: "Southern Temple & Classical Concert",
    nextProgram: "Folk Percussion Live",
    programProgressPercent: 68,
    epgSchedule: makeEpg("Southern Temple & Classical Concert", "Folk Percussion Live"),
  },
  {
    id: "ch-113",
    channelNumber: 113,
    name: "US Coastline News",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 20% 25%, rgba(37,99,235,0.38), transparent 55%), linear-gradient(135deg, #091326 0%, #141414 100%)",
    streamUrl: STREAM_TEARS,
    country: "United States",
    countryCode: "US",
    language: "English",
    category: "News",
    resolution: "1080p60",
    currentProgram: "Pacific Coast Live Briefing",
    nextProgram: "Washington Policy Hour",
    programProgressPercent: 41,
    epgSchedule: makeEpg("Pacific Coast Live Briefing", "Washington Policy Hour"),
  },
  {
    id: "ch-114",
    channelNumber: 114,
    name: "Bharat Cricket Plus",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 75% 30%, rgba(14,165,233,0.4), transparent 55%), linear-gradient(135deg, #071b29 0%, #141414 100%)",
    streamUrl: STREAM_SINTEL,
    country: "India",
    countryCode: "IN",
    language: "Hindi",
    category: "Sports",
    resolution: "1080p60",
    currentProgram: "Test Match Replay & Pitch Report",
    nextProgram: "T20 Countdown Live",
    programProgressPercent: 86,
    epgSchedule: makeEpg("Test Match Replay & Pitch Report", "T20 Countdown Live"),
  },
  {
    id: "ch-115",
    channelNumber: 115,
    name: "Chennai Comedy Central",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 40% 30%, rgba(251,146,60,0.38), transparent 55%), linear-gradient(135deg, #241307 0%, #141414 100%)",
    streamUrl: STREAM_APPLE_BIPBOP,
    country: "India",
    countryCode: "IN",
    language: "Tamil",
    category: "Entertainment",
    resolution: "720p",
    currentProgram: "Classic Vadivelu & Vivek Marathon",
    nextProgram: "Weekend Standup Stage",
    programProgressPercent: 50,
    epgSchedule: makeEpg("Classic Vadivelu & Vivek Marathon", "Weekend Standup Stage"),
  },
  {
    id: "ch-116",
    channelNumber: 116,
    name: "Berlin Symphony Live",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 70% 30%, rgba(100,116,139,0.4), transparent 55%), linear-gradient(135deg, #131720 0%, #141414 100%)",
    streamUrl: STREAM_MUX_BBB,
    country: "Germany",
    countryCode: "DE",
    language: "German",
    category: "Music",
    resolution: "4K ULTRA HD",
    currentProgram: "Philharmonic Evening Performance",
    nextProgram: "Chamber Music Sessions",
    programProgressPercent: 23,
    epgSchedule: makeEpg("Philharmonic Evening Performance", "Chamber Music Sessions"),
  },
  {
    id: "ch-117",
    channelNumber: 117,
    name: "Indie Shorts Cinema",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 30% 60%, rgba(225,29,72,0.35), transparent 55%), linear-gradient(135deg, #210912 0%, #141414 100%)",
    streamUrl: STREAM_TEARS,
    country: "United Kingdom",
    countryCode: "UK",
    language: "English",
    category: "Movies",
    resolution: "1080p",
    currentProgram: "Sundance & Blender Open Films",
    nextProgram: "Director Commentary Hour",
    programProgressPercent: 67,
    epgSchedule: makeEpg("Sundance & Blender Open Films", "Director Commentary Hour"),
  },
  {
    id: "ch-118",
    channelNumber: 118,
    name: "Mumbai Bollywood Hits",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 70% 25%, rgba(236,72,153,0.38), transparent 55%), linear-gradient(135deg, #260a1c 0%, #141414 100%)",
    streamUrl: STREAM_SINTEL,
    country: "India",
    countryCode: "IN",
    language: "Hindi",
    category: "Entertainment",
    resolution: "1080p",
    currentProgram: "Prime Drama & Awards Rewind",
    nextProgram: "Late Night Music Countdown",
    programProgressPercent: 45,
    epgSchedule: makeEpg("Prime Drama & Awards Rewind", "Late Night Music Countdown"),
  },
  {
    id: "ch-119",
    channelNumber: 119,
    name: "Junior STEM Academy",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 35% 30%, rgba(16,185,129,0.38), transparent 55%), linear-gradient(135deg, #072119 0%, #141414 100%)",
    streamUrl: STREAM_APPLE_BIPBOP,
    country: "India",
    countryCode: "IN",
    language: "English",
    category: "Kids",
    resolution: "1080p",
    currentProgram: "How Rockets & Satellites Work",
    nextProgram: "Ocean Wildlife for Kids",
    programProgressPercent: 75,
    epgSchedule: makeEpg("How Rockets & Satellites Work", "Ocean Wildlife for Kids"),
  },
  {
    id: "ch-120",
    channelNumber: 120,
    name: "Atlantic Golf & Tennis",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 65% 30%, rgba(34,197,94,0.34), transparent 55%), linear-gradient(135deg, #0a1f12 0%, #141414 100%)",
    streamUrl: STREAM_MUX_BBB,
    country: "United States",
    countryCode: "US",
    language: "English",
    category: "Sports",
    resolution: "1080p60",
    currentProgram: "Open Championship Final Round",
    nextProgram: "Grand Slam Classics",
    programProgressPercent: 58,
    epgSchedule: makeEpg("Open Championship Final Round", "Grand Slam Classics"),
  },
  {
    id: "ch-121",
    channelNumber: 121,
    name: "Coimbatore Live TV",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 25% 30%, rgba(233,185,73,0.35), transparent 55%), linear-gradient(135deg, #1f1709 0%, #141414 100%)",
    streamUrl: STREAM_SINTEL,
    country: "India",
    countryCode: "IN",
    language: "Tamil",
    category: "Entertainment",
    resolution: "720p",
    currentProgram: "Kongu Cultural & Farming Hour",
    nextProgram: "Evening Regional Cinema",
    programProgressPercent: 39,
    epgSchedule: makeEpg("Kongu Cultural & Farming Hour", "Evening Regional Cinema"),
  },
  {
    id: "ch-122",
    channelNumber: 122,
    name: "Midnight Noir Classics",
    logoUrl: "",
    previewBackdrop:
      "radial-gradient(circle at 70% 35%, rgba(148,163,184,0.3), transparent 55%), linear-gradient(135deg, #16181d 0%, #141414 100%)",
    streamUrl: STREAM_TEARS,
    country: "United States",
    countryCode: "US",
    language: "English",
    category: "Movies",
    resolution: "1080p",
    currentProgram: "Restored 1950s Noir Double Feature",
    nextProgram: "Classic Hollywood Trailers",
    programProgressPercent: 90,
    epgSchedule: makeEpg("Restored 1950s Noir Double Feature", "Classic Hollywood Trailers"),
  },
];

export interface PlaylistPreset {
  id: string;
  label: string;
  url: string;
}

export const IPTV_ORG_PRESETS: PlaylistPreset[] = [
  { id: "demo", label: "Demo Global HLS (22)", url: "" },
  { id: "tam", label: "iptv-org Tamil", url: "https://iptv-org.github.io/iptv/languages/tam.m3u" },
  { id: "hin", label: "iptv-org Hindi", url: "https://iptv-org.github.io/iptv/languages/hin.m3u" },
  { id: "ind", label: "iptv-org India", url: "https://iptv-org.github.io/iptv/countries/in.m3u" },
  { id: "usa", label: "iptv-org USA", url: "https://iptv-org.github.io/iptv/countries/us.m3u" },
];

export async function fetchM3uAsChannels(m3uUrl: string): Promise<Channel[]> {
  const res = await fetch(m3uUrl);
  if (!res.ok) throw new Error(`HTTP ${res.status}`);
  const text = await res.text();
  const lines = text.split(/\r?\n/);
  const out: Channel[] = [];
  let pendingName = "";
  let pendingLogo = "";
  let pendingCat: Channel["category"] = "Entertainment";
  let pendingQual: Channel["resolution"] = "720p";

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
      else pendingCat = "Entertainment";

      const comma = line.lastIndexOf(",");
      const titleRaw = comma >= 0 ? line.slice(comma + 1).trim() : "Channel";
      if (titleRaw.includes("1080p")) pendingQual = "1080p";
      else pendingQual = "720p";
      pendingName = titleRaw.replace(/\s*\([^)]*\)/g, "").replace(/\s*\[[^\]]*\]/g, "").trim() || "Live Channel";
    } else if (line && !line.startsWith("#") && pendingName) {
      const num = 200 + out.length + 1;
      const hue = Math.abs(pendingName.split("").reduce((a, c) => a * 31 + c.charCodeAt(0), 7)) % 360;
      out.push({
        id: `m3u-${num}-${out.length}`,
        channelNumber: num,
        name: pendingName,
        logoUrl: pendingLogo,
        previewBackdrop: `radial-gradient(circle at 75% 25%, hsla(${hue}, 65%, 45%, 0.35), transparent 55%), linear-gradient(135deg, #1b1b22 0%, #141414 100%)`,
        streamUrl: line,
        country: "Global",
        countryCode: "GL",
        language: "Live",
        category: pendingCat,
        resolution: pendingQual,
        currentProgram: `${pendingName} Live Broadcast`,
        nextProgram: "Up Next: Live Programming",
        programProgressPercent: 45,
        epgSchedule: makeEpg(`${pendingName} Live Broadcast`, "Up Next: Live Programming"),
      });
      pendingName = "";
      if (out.length >= 48) break;
    }
  }
  return out;
}
