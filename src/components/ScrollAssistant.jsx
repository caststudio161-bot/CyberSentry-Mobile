import React, { useEffect, useState, useRef, useCallback } from "react";
import { useLocation } from "react-router-dom";
import { ChevronUp, ChevronDown, ArrowUp } from "lucide-react";

/**
 * MobileTouchScrollAssistant — Asystent płynnego przewijania ruchem palca na urządzeniach mobilnych.
 *
 * Funkcje:
 * 1. Bezpośrednie przewijanie ruchem palca po pionowej szynie dotykowej (Touch Drag Scroller).
 * 2. Przycisk szybkiego powrotu na górę strony (Top Glide).
 * 3. Skok o jeden ekran w górę / dół za jednym dotknięciem.
 * 4. Płynny wskaźnik pozycji palca i procentu przewinięcia strony.
 * 5. Pasywne ukrywanie, gdy strona mieści się na jednym ekranie lub użytkownik nie przewija.
 */
export default function ScrollAssistant() {
  const { pathname } = useLocation();
  const [pos, setPos] = useState(0); // 0 to 100%
  const [visible, setVisible] = useState(false);
  const [isDragging, setIsDragging] = useState(false);
  const [showFullControls, setShowFullControls] = useState(false);
  const trackRef = useRef(null);
  const hideTimeoutRef = useRef(null);

  const getMaxScroll = useCallback(() => {
    const docH = Math.max(
      document.documentElement.scrollHeight,
      document.body.scrollHeight,
      document.documentElement.offsetHeight
    );
    return Math.max(0, docH - window.innerHeight);
  }, []);

  const getScrollY = useCallback(() => {
    return (
      window.scrollY ||
      document.documentElement.scrollTop ||
      document.body.scrollTop ||
      0
    );
  }, []);

  const sync = useCallback(() => {
    const max = getMaxScroll();
    if (max <= 100) {
      setVisible(false);
      return;
    }
    const current = getScrollY();
    const pct = Math.min(100, Math.max(0, Math.round((current / max) * 100)));
    setPos(pct);
    setVisible(true);

    // Keep visible briefly during scroll
    setShowFullControls(true);
    if (hideTimeoutRef.current) clearTimeout(hideTimeoutRef.current);
    hideTimeoutRef.current = setTimeout(() => {
      if (!isDragging) setShowFullControls(false);
    }, 2800);
  }, [getMaxScroll, getScrollY, isDragging]);

  useEffect(() => {
    const t = setTimeout(sync, 400);
    const onScroll = () => sync();
    window.addEventListener("scroll", onScroll, { passive: true });
    window.addEventListener("resize", onScroll, { passive: true });

    return () => {
      clearTimeout(t);
      if (hideTimeoutRef.current) clearTimeout(hideTimeoutRef.current);
      window.removeEventListener("scroll", onScroll);
      window.removeEventListener("resize", onScroll);
    };
  }, [pathname, sync]);

  // Touch glide handling directly by dragging finger on track
  const handleTouchGlide = (clientY) => {
    if (!trackRef.current) return;
    const rect = trackRef.current.getBoundingClientRect();
    const trackH = rect.height;
    if (trackH <= 0) return;

    // Calculate percentage from top to bottom of track
    const offsetY = Math.min(trackH, Math.max(0, clientY - rect.top));
    const targetPct = offsetY / trackH;
    const max = getMaxScroll();

    window.scrollTo({
      top: targetPct * max,
      behavior: "auto" // Real-time immediate finger tracking
    });

    setPos(Math.round(targetPct * 100));
  };

  const onTrackTouchStart = (e) => {
    e.stopPropagation();
    setIsDragging(true);
    setShowFullControls(true);
    handleTouchGlide(e.touches[0].clientY);
  };

  const onTrackTouchMove = (e) => {
    e.stopPropagation();
    if (e.cancelable) e.preventDefault(); // Prevent full window bounce while dragging thumb
    handleTouchGlide(e.touches[0].clientY);
  };

  const onTrackTouchEnd = () => {
    setIsDragging(false);
    if (hideTimeoutRef.current) clearTimeout(hideTimeoutRef.current);
    hideTimeoutRef.current = setTimeout(() => {
      setShowFullControls(false);
    }, 2000);
  };

  const scrollToTop = () => {
    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  const scrollToBottom = () => {
    window.scrollTo({ top: document.documentElement.scrollHeight, behavior: "smooth" });
  };

  const scrollByScreen = (direction) => {
    const step = window.innerHeight * 0.75 * direction;
    window.scrollBy({ top: step, behavior: "smooth" });
  };

  if (!visible) return null;

  return (
    <div
      className={`lg:hidden fixed right-2.5 bottom-24 z-40 flex flex-col items-center select-none transition-all duration-300 ${
        showFullControls || isDragging ? "opacity-100 scale-100" : "opacity-45 hover:opacity-100"
      }`}
      aria-label="Sterowanie przewijaniem dotykowym"
    >
      {/* Scroll to Top Quick Action */}
      {pos > 15 && (
        <button
          onClick={scrollToTop}
          aria-label="Przewiń na samą górę"
          title="Na samą górę"
          className="mb-1.5 w-8 h-8 rounded-full bg-slate-900/90 border border-cyan-500/40 text-cyan-300 shadow-lg shadow-cyan-950/60 flex items-center justify-center active:scale-90 active:bg-cyan-500/20 transition-all backdrop-blur"
        >
          <ArrowUp className="w-4 h-4" />
        </button>
      )}

      {/* Up Screen Step */}
      <button
        onClick={() => scrollByScreen(-1)}
        aria-label="Przewiń ekran w górę"
        className="w-7 h-7 rounded-t-xl bg-slate-900/90 border-t border-x border-cyan-500/30 text-slate-300 hover:text-cyan-300 flex items-center justify-center active:scale-95 transition backdrop-blur"
      >
        <ChevronUp className="w-4 h-4" />
      </button>

      {/* Touch Drag Track — User slides finger along this track to scroll smoothly */}
      <div
        ref={trackRef}
        onTouchStart={onTrackTouchStart}
        onTouchMove={onTrackTouchMove}
        onTouchEnd={onTrackTouchEnd}
        onTouchCancel={onTrackTouchEnd}
        className="relative w-7 h-32 bg-slate-950/90 border-x border-cyan-500/30 backdrop-blur cursor-pointer flex flex-col items-center justify-start py-1 touch-none"
        title="Przesuń palcem, aby szybko przewijać stronę"
      >
        {/* Subtle center guide line */}
        <div className="absolute inset-y-1.5 w-0.5 bg-slate-800 rounded-full" />

        {/* Dynamic Finger Thumb Indicator */}
        <div
          className="absolute w-5 h-7 rounded-lg bg-gradient-to-b from-cyan-400 to-sky-500 shadow-md shadow-cyan-500/50 flex flex-col items-center justify-center transition-all duration-75 left-1 pointer-events-none"
          style={{
            top: `calc(${pos}% * (1 - 28px / 128px))`
          }}
        >
          {/* Grip lines */}
          <div className="w-2.5 h-0.5 bg-slate-950/60 rounded-full my-0.5" />
          <div className="w-2.5 h-0.5 bg-slate-950/60 rounded-full my-0.5" />
        </div>
      </div>

      {/* Down Screen Step */}
      <button
        onClick={() => scrollByScreen(1)}
        aria-label="Przewiń ekran w dół"
        className="w-7 h-7 rounded-b-xl bg-slate-900/90 border-b border-x border-cyan-500/30 text-slate-300 hover:text-cyan-300 flex items-center justify-center active:scale-95 transition backdrop-blur"
      >
        <ChevronDown className="w-4 h-4" />
      </button>

      {/* Percentage badge on drag */}
      {(isDragging || showFullControls) && (
        <div className="mt-1 px-1.5 py-0.5 rounded-full bg-slate-900/90 border border-cyan-500/30 text-[9px] font-mono text-cyan-300 shadow">
          {pos}%
        </div>
      )}
    </div>
  );
}
