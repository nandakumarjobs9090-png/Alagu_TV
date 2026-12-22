import { useEffect, useState } from "react";
import { motion, AnimatePresence } from "motion/react";
import { AlaguRibbonIcon } from "./AlaguLogo";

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
              <AlaguRibbonIcon className="h-24 w-24" />
              <div className="flex flex-wrap items-baseline justify-center gap-3 text-3xl font-extrabold tracking-[-0.04em] sm:text-5xl">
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
