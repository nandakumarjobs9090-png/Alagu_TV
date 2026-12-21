import { useEffect, useState } from "react";
import { motion, AnimatePresence } from "motion/react";

interface BrandIntroProps {
  onComplete: () => void;
}

export function BrandIntro({ onComplete }: BrandIntroProps) {
  const [phase, setPhase] = useState<"reveal" | "ribbon" | "done">("reveal");

  useEffect(() => {
    const t1 = window.setTimeout(() => setPhase("ribbon"), 1450);
    const t2 = window.setTimeout(() => {
      sessionStorage.setItem("alagu_intro_seen", "1");
      setPhase("done");
      onComplete();
    }, 2150);
    return () => {
      window.clearTimeout(t1);
      window.clearTimeout(t2);
    };
  }, [onComplete]);

  const handleSkip = () => {
    sessionStorage.setItem("alagu_intro_seen", "1");
    setPhase("done");
    onComplete();
  };

  return (
    <AnimatePresence>
      {phase !== "done" && (
        <motion.div
          key="intro"
          initial={{ opacity: 1 }}
          exit={{ opacity: 0 }}
          transition={{ duration: 0.35 }}
          className="fixed inset-0 z-[100] flex items-center justify-center overflow-hidden bg-black"
        >
          {phase === "reveal" && (
            <motion.div
              initial={{ scale: 0.85, opacity: 0 }}
              animate={{ scale: 1.05, opacity: 1 }}
              transition={{ duration: 1.4, ease: [0.22, 1, 0.36, 1] }}
              className="flex flex-col items-center gap-5 px-6 text-center"
            >
              <svg viewBox="0 0 80 80" className="h-20 w-20" aria-hidden="true">
                <rect width="80" height="80" rx="4" fill="#141414" stroke="rgba(255,255,255,0.22)" strokeWidth="1.5" />
                <path d="M34 20h12l15 40h-9l-12-30-12 30h-9z M27 42h26v6H27z" fill="#FFFFFF" />
                <path d="M59 17a10 10 0 0 1 10 10" fill="none" stroke="#E50914" strokeWidth="3.5" strokeLinecap="round" />
                <path d="M59 10a17 17 0 0 1 17 17" fill="none" stroke="#E50914" strokeOpacity="0.6" strokeWidth="3.5" strokeLinecap="round" />
                <circle cx="59" cy="27" r="3" fill="#E50914" />
              </svg>

              <div className="flex flex-wrap items-baseline justify-center gap-3 text-3xl font-black tracking-[-0.03em] sm:text-5xl">
                <span className="text-white">ALAGU</span>
                <span className="text-[#E50914]">CLOUD TV</span>
              </div>
            </motion.div>
          )}

          {phase === "ribbon" && (
            <motion.div
              initial={{ scaleY: 0.2, scaleX: 1, opacity: 0.95 }}
              animate={{ scale: 18, opacity: 0 }}
              transition={{ duration: 0.65, ease: [0.22, 1, 0.36, 1] }}
              className="h-28 w-3 rounded-[2px] bg-[#E50914] shadow-[0_0_40px_rgba(229,9,20,0.85)]"
            />
          )}

          <button
            type="button"
            onClick={handleSkip}
            className="absolute right-6 bottom-6 rounded-[4px] border border-white/25 bg-black/60 px-3.5 py-1.5 text-xs font-semibold uppercase tracking-[0.08em] text-[#D2D2D2] transition hover:border-white hover:text-white"
          >
            Skip Intro
          </button>
        </motion.div>
      )}
    </AnimatePresence>
  );
}
