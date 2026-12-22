import { useState } from "react";
import { motion } from "motion/react";
import { Download, Lock, Plus, Trash2, X } from "lucide-react";
import { AlaguWordmark } from "./AlaguLogo";
import {
  PROFILE_COLORS,
  consumeDailyPinHint,
  getProfilePin,
  loadProfiles,
  saveCustomProfiles,
  type HouseholdProfile,
} from "../data/channels";

interface ProfileGateProps {
  onSelectProfile: (profile: HouseholdProfile) => void;
}

export function ProfileGate({ onSelectProfile }: ProfileGateProps) {
  const [profiles, setProfiles] = useState<HouseholdProfile[]>(() => loadProfiles());
  const [pinTarget, setPinTarget] = useState<HouseholdProfile | null>(null);
  const [pinInput, setPinInput] = useState("");
  const [pinError, setPinError] = useState("");
  const [showPinHint, setShowPinHint] = useState(false);

  const [addOpen, setAddOpen] = useState(false);
  const [newName, setNewName] = useState("");
  const [newColor, setNewColor] = useState(PROFILE_COLORS[4]);
  const [newIsKids, setNewIsKids] = useState(false);
  const [newPinLocked, setNewPinLocked] = useState(false);

  const handleProfileClick = (p: HouseholdProfile) => {
    if (!p.pinProtected) {
      onSelectProfile(p);
      return;
    }
    setPinTarget(p);
    setPinInput("");
    setPinError("");
    setShowPinHint(consumeDailyPinHint());
  };

  const submitPin = (e: React.FormEvent) => {
    e.preventDefault();
    if (!pinTarget) return;
    if (pinInput.trim() === getProfilePin()) {
      const target = pinTarget;
      setPinTarget(null);
      onSelectProfile(target);
    } else {
      setPinError("Incorrect PIN");
      setPinInput("");
    }
  };

  const handleCreateProfile = (e: React.FormEvent) => {
    e.preventDefault();
    const clean = newName.trim();
    if (!clean) return;
    const created: HouseholdProfile = {
      id: `custom_${Date.now()}`,
      name: clean,
      avatarBg: newColor,
      initial: clean.charAt(0).toUpperCase(),
      defaultCategory: newIsKids ? "Kids" : "All Channels",
      isKids: newIsKids,
      pinProtected: newPinLocked,
      isCustom: true,
    };
    const nextAll = [...profiles, created];
    setProfiles(nextAll);
    saveCustomProfiles(nextAll.filter((p) => p.isCustom));
    setNewName("");
    setNewIsKids(false);
    setNewPinLocked(false);
    setAddOpen(false);
  };

  const handleDeleteCustom = (id: string) => {
    const nextAll = profiles.filter((p) => p.id !== id);
    setProfiles(nextAll);
    saveCustomProfiles(nextAll.filter((p) => p.isCustom));
  };

  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      className="flex min-h-screen flex-col items-center justify-center bg-[#141414] px-6 py-12"
    >
      <div className="mb-10 text-xl">
        <AlaguWordmark />
      </div>

      <h1 className="mb-10 text-center text-3xl font-bold tracking-[-0.03em] text-white sm:text-5xl">
        Who&apos;s watching?
      </h1>

      <div className="flex flex-wrap items-start justify-center gap-6 sm:gap-8">
        {profiles.map((profile) => (
          <div key={profile.id} className="group relative flex flex-col items-center gap-3">
            <button
              type="button"
              onClick={() => handleProfileClick(profile)}
              className="flex flex-col items-center gap-3 focus:outline-none"
            >
              <div
                className="relative flex h-28 w-28 items-center justify-center rounded-[4px] border-[3px] border-transparent text-4xl font-extrabold text-white transition-all duration-200 group-hover:scale-105 group-hover:border-white group-focus-visible:border-white sm:h-36 sm:w-36"
                style={{ backgroundColor: profile.avatarBg }}
              >
                {profile.initial}
                {profile.pinProtected && (
                  <span className="absolute right-2 bottom-2 flex h-6 w-6 items-center justify-center rounded-[4px] bg-black/70 text-white">
                    <Lock className="h-3.5 w-3.5" />
                  </span>
                )}
              </div>
              <span className="text-sm font-medium text-[#D2D2D2] transition-colors group-hover:text-white sm:text-base">
                {profile.name}
              </span>
            </button>

            {profile.isCustom && (
              <button
                type="button"
                aria-label={`Remove ${profile.name}`}
                onClick={() => handleDeleteCustom(profile.id)}
                className="absolute -top-2 -right-2 hidden h-7 w-7 items-center justify-center rounded-full border border-white/30 bg-[#181818] text-[#D2D2D2] transition group-hover:flex hover:border-[#E50914] hover:text-[#E50914]"
              >
                <Trash2 className="h-3.5 w-3.5" />
              </button>
            )}
          </div>
        ))}

        {/* + Add Profile */}
        <button
          type="button"
          onClick={() => setAddOpen(true)}
          className="group flex flex-col items-center gap-3 focus:outline-none"
        >
          <div className="flex h-28 w-28 items-center justify-center rounded-[4px] border-[3px] border-white/20 bg-[#181818] text-[#808080] transition-all duration-200 group-hover:scale-105 group-hover:border-white group-hover:text-white sm:h-36 sm:w-36">
            <Plus className="h-12 w-12" />
          </div>
          <span className="text-sm font-medium text-[#808080] transition-colors group-hover:text-white sm:text-base">
            Add Profile
          </span>
        </button>
      </div>

      <div className="mt-14 flex flex-wrap items-center justify-center gap-4">
        <a
          href="https://github.com/nandakumarjobs9090-png/Alagu_TV/releases/download/v8.0/Alagu-TV-v8.0.apk"
          download
          className="inline-flex items-center gap-2 rounded-[4px] border border-white/30 bg-[#181818] px-5 py-2.5 text-xs font-semibold uppercase tracking-[0.08em] text-white transition hover:border-white hover:bg-[#222222]"
        >
          <Download className="h-4 w-4 text-[#E50914]" />
          Download Android TV &amp; Mobile APK (v8.0)
        </a>
      </div>

      {/* PIN Modal */}
      {pinTarget && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 px-4">
          <form
            onSubmit={submitPin}
            className="w-full max-w-sm rounded-[4px] border border-white/20 bg-[#181818] p-6"
          >
            <div className="mb-4 flex items-center justify-between">
              <h2 className="text-lg font-bold text-white">Enter PIN for {pinTarget.name}</h2>
              <button
                type="button"
                onClick={() => setPinTarget(null)}
                className="text-[#808080] hover:text-white"
              >
                <X className="h-5 w-5" />
              </button>
            </div>
            <input
              type="password"
              inputMode="numeric"
              maxLength={6}
              autoFocus
              value={pinInput}
              onChange={(e) => setPinInput(e.target.value)}
              placeholder="PIN"
              className="mb-3 w-full rounded-[4px] border border-white/25 bg-[#141414] px-3.5 py-2.5 text-center text-lg font-bold tracking-[0.3em] text-white focus:border-white focus:outline-none"
            />
            {pinError && <p className="mb-3 text-xs font-semibold text-[#E50914]">{pinError}</p>}
            {showPinHint && !pinError && (
              <p className="mb-3 text-xs text-[#808080]">Default PIN: 1234</p>
            )}
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setPinTarget(null)}
                className="rounded-[4px] border border-white/25 px-4 py-2 text-xs font-semibold text-[#D2D2D2] hover:text-white"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="rounded-[4px] bg-[#E50914] px-4 py-2 text-xs font-bold text-white hover:bg-[#f40612]"
              >
                Unlock
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Add Profile Modal */}
      {addOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 px-4">
          <form
            onSubmit={handleCreateProfile}
            className="w-full max-w-md rounded-[4px] border border-white/20 bg-[#181818] p-6"
          >
            <div className="mb-5 flex items-center justify-between">
              <h2 className="text-xl font-bold text-white">Add Profile</h2>
              <button
                type="button"
                onClick={() => setAddOpen(false)}
                className="text-[#808080] hover:text-white"
              >
                <X className="h-5 w-5" />
              </button>
            </div>

            <label className="mb-1.5 block text-xs font-semibold uppercase tracking-[0.06em] text-[#D2D2D2]">
              Profile Name
            </label>
            <input
              type="text"
              required
              maxLength={20}
              autoFocus
              value={newName}
              onChange={(e) => setNewName(e.target.value)}
              placeholder="e.g. Guest, Parents, Sports"
              className="mb-4 w-full rounded-[4px] border border-white/25 bg-[#141414] px-3.5 py-2.5 text-sm text-white focus:border-white focus:outline-none"
            />

            <label className="mb-2 block text-xs font-semibold uppercase tracking-[0.06em] text-[#D2D2D2]">
              Avatar Color
            </label>
            <div className="mb-5 flex gap-2.5">
              {PROFILE_COLORS.map((hex) => (
                <button
                  key={hex}
                  type="button"
                  onClick={() => setNewColor(hex)}
                  className={`h-8 w-8 rounded-[4px] border-2 transition ${
                    newColor === hex ? "scale-110 border-white" : "border-transparent"
                  }`}
                  style={{ backgroundColor: hex }}
                />
              ))}
            </div>

            <div className="mb-5 space-y-3">
              <label className="flex cursor-pointer items-center justify-between rounded-[4px] border border-white/10 bg-[#141414] px-3.5 py-2.5">
                <span className="text-sm font-medium text-white">Kids Mode</span>
                <input
                  type="checkbox"
                  checked={newIsKids}
                  onChange={(e) => setNewIsKids(e.target.checked)}
                  className="h-4 w-4 accent-[#E50914]"
                />
              </label>

              <label className="flex cursor-pointer items-center justify-between rounded-[4px] border border-white/10 bg-[#141414] px-3.5 py-2.5">
                <span className="text-sm font-medium text-white">PIN Lock</span>
                <input
                  type="checkbox"
                  checked={newPinLocked}
                  onChange={(e) => setNewPinLocked(e.target.checked)}
                  className="h-4 w-4 accent-[#E50914]"
                />
              </label>
            </div>

            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setAddOpen(false)}
                className="rounded-[4px] border border-white/25 px-4 py-2 text-xs font-semibold text-[#D2D2D2] hover:text-white"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="rounded-[4px] bg-[#E50914] px-5 py-2 text-xs font-bold text-white hover:bg-[#f40612]"
              >
                Create Profile
              </button>
            </div>
          </form>
        </div>
      )}
    </motion.div>
  );
}
