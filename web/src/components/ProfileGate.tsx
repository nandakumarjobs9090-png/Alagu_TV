import { motion } from "motion/react";
import { Download } from "lucide-react";
import { HOUSEHOLD_PROFILES, type HouseholdProfile } from "../data/channels";

interface ProfileGateProps {
  onSelectProfile: (profile: HouseholdProfile) => void;
}

export function ProfileGate({ onSelectProfile }: ProfileGateProps) {
  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      className="flex min-h-screen flex-col items-center justify-center bg-[#141414] px-6 py-12"
    >
      <div className="mb-10 flex items-center gap-2.5 text-xl font-black tracking-[-0.03em]">
        <span className="text-white">ALAGU</span>
        <span className="text-[#E50914]">CLOUD TV</span>
      </div>

      <h1 className="mb-10 text-center text-3xl font-semibold tracking-[-0.03em] text-white sm:text-5xl">
        Who&apos;s watching?
      </h1>

      <div className="grid grid-cols-2 gap-6 sm:grid-cols-4 sm:gap-8">
        {HOUSEHOLD_PROFILES.map((profile) => (
          <button
            key={profile.id}
            type="button"
            onClick={() => onSelectProfile(profile)}
            className="group flex flex-col items-center gap-3 focus:outline-none"
          >
            <div
              className="flex h-28 w-28 items-center justify-center rounded-[4px] border-[3px] border-transparent text-4xl font-extrabold text-white transition-all duration-200 group-hover:scale-105 group-hover:border-white group-focus-visible:border-white sm:h-36 sm:w-36"
              style={{ backgroundColor: profile.avatarBg }}
            >
              {profile.initial}
            </div>
            <div className="text-center">
              <div className="text-sm font-medium text-[#D2D2D2] transition-colors group-hover:text-white sm:text-base">
                {profile.name}
              </div>
              <div className="text-xs text-[#808080]">{profile.subtitle}</div>
            </div>
          </button>
        ))}
      </div>

      <div className="mt-14 flex flex-wrap items-center justify-center gap-4">
        <a
          href="https://github.com/nandakumarjobs9090-png/Alagu_TV/raw/main/releases/Alagu-TV-v5.1.apk"
          download
          className="inline-flex items-center gap-2 rounded-[4px] border border-white/30 bg-[#181818] px-5 py-2.5 text-xs font-semibold uppercase tracking-[0.08em] text-white transition hover:border-white hover:bg-[#222222]"
        >
          <Download className="h-4 w-4 text-[#E50914]" />
          Download Android TV &amp; Mobile APK (v5.1)
        </a>
      </div>
    </motion.div>
  );
}
