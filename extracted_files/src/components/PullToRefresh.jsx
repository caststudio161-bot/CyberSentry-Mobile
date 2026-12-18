import React, { useRef, useState } from "react";
import { Loader2 } from "lucide-react";
import { useRefresh } from "@/lib/refreshContext";

const THRESHOLD = 65;

export default function PullToRefresh({ onRefresh, children }) {
  const ctx = useRefresh();
  const containerRef = useRef(null);
  const [pull, setPull] = useState(0);
  const [refreshing, setRefreshing] = useState(false);
  const startY = useRef(null);
  const startX = useRef(null);
  const isPulling = useRef(false);

  const handleRefresh = onRefresh || (async () => {
    const fn = ctx?.getRefreshHandler();
    if (fn) await fn();
  });

  const getScrollTop = () => {
    return Math.max(
      window.scrollY || 0,
      document.documentElement?.scrollTop || 0,
      document.body?.scrollTop || 0,
      containerRef.current?.scrollTop || 0
    );
  };

  const onTouchStart = (e) => {
    if (refreshing || e.touches.length !== 1) return;
    // Only capture pull gesture if user is truly at the top
    if (getScrollTop() > 4) {
      startY.current = null;
      startX.current = null;
      isPulling.current = false;
      return;
    }
    startY.current = e.touches[0].clientY;
    startX.current = e.touches[0].clientX;
    isPulling.current = false;
  };

  const onTouchMove = (e) => {
    if (startY.current == null || refreshing || e.touches.length !== 1) return;

    if (getScrollTop() > 4) {
      startY.current = null;
      startX.current = null;
      isPulling.current = false;
      setPull(0);
      return;
    }

    const currentY = e.touches[0].clientY;
    const currentX = e.touches[0].clientX;
    const dy = currentY - startY.current;
    const dx = currentX - (startX.current ?? currentX);

    // If gesture is horizontal or user is scrolling up, allow native gesture immediately
    if (Math.abs(dx) > Math.abs(dy) || dy <= 0) {
      setPull(0);
      isPulling.current = false;
      return;
    }

    // Require an intentional downward swipe (> 20px) before activating pull resistance
    if (dy > 20) {
      isPulling.current = true;
      const pullProgress = Math.min((dy - 20) * 0.45, THRESHOLD * 1.3);
      setPull(pullProgress);
    }
  };

  const onTouchEnd = async () => {
    if (!isPulling.current || refreshing) {
      startY.current = null;
      startX.current = null;
      isPulling.current = false;
      setPull(0);
      return;
    }

    isPulling.current = false;
    const reached = pull >= THRESHOLD;
    if (reached && handleRefresh) {
      setRefreshing(true);
      setPull(THRESHOLD);
      try {
        await handleRefresh();
      } catch (_) {}
      setRefreshing(false);
      setPull(0);
    } else {
      setPull(0);
    }
    startY.current = null;
    startX.current = null;
  };

  return (
    <div
      ref={containerRef}
      onTouchStart={onTouchStart}
      onTouchMove={onTouchMove}
      onTouchEnd={onTouchEnd}
      onTouchCancel={onTouchEnd}
      className="min-h-full pb-24 lg:pb-8"
      style={{
        WebkitOverflowScrolling: "touch",
        touchAction: "pan-y"
      }}
    >
      <div
        className="flex items-center justify-center text-cyan-400 overflow-hidden transition-all duration-200 ease-out"
        style={{ height: refreshing ? THRESHOLD : pull }}
      >
        <Loader2 className={`w-5 h-5 ${refreshing || pull >= THRESHOLD ? "animate-spin" : ""}`} />
      </div>
      {children}
    </div>
  );
}
