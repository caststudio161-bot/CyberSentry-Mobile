import React, { useMemo } from "react";
import { Shield } from "lucide-react";

// Immersive galaxy wallpaper + nature silhouette bottom corner + CyberSentry
// watermark. Pure CSS/SVG so it renders offline with no external image dependency.
export default function GalaxyBackground() {
  const stars = useMemo(
    () =>
      Array.from({ length: 90 }, () => ({
        top: Math.random() * 100,
        left: Math.random() * 100,
        s: Math.random() * 1.6 + 0.4,
        o: Math.random() * 0.6 + 0.3,
        d: Math.random() * 4,
      })),
    []
  );
  return (
    <div className="fixed inset-0 -z-10 overflow-hidden bg-[#04050d] pointer-events-none">
      {/* galaxy glow layers */}
      <div
        className="absolute inset-0"
        style={{
          background:
            "radial-gradient(ellipse 60% 50% at 28% 22%, rgba(56,189,248,0.22), transparent 60%), radial-gradient(ellipse 55% 45% at 78% 32%, rgba(139,92,246,0.20), transparent 55%), radial-gradient(ellipse 70% 50% at 50% 85%, rgba(16,185,129,0.12), transparent 60%), radial-gradient(ellipse 40% 30% at 88% 70%, rgba(244,114,182,0.10), transparent 55%)",
        }}
      />
      {/* nebula swirl */}
      <div className="absolute inset-0 opacity-40" style={{ background: "conic-gradient(from 200deg at 60% 40%, rgba(99,102,241,0.10), rgba(34,211,238,0.06), rgba(168,85,247,0.10), rgba(99,102,241,0.10))", filter: "blur(40px)" }} />
      {/* stars */}
      {stars.map((st, i) => (
        <span
          key={i}
          className="absolute rounded-full bg-white"
          style={{ top: `${st.top}%`, left: `${st.left}%`, width: st.s, height: st.s, opacity: st.o, animation: `tw ${3 + st.d}s ease-in-out ${st.d}s infinite alternate` }}
        />
      ))}
      <style>{`@keyframes tw{from{opacity:.2}to{opacity:.9}}`}</style>

      {/* nature silhouette bottom-right */}
      <svg className="absolute bottom-0 right-0 w-2/3 max-w-xl opacity-80" viewBox="0 0 600 220" preserveAspectRatio="xMaxYMax slice" fill="none">
        <defs>
          <linearGradient id="mt" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0" stopColor="#0b3a2e" />
            <stop offset="1" stopColor="#03140f" />
          </linearGradient>
          <linearGradient id="wt" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0" stopColor="#0a2a3a" stopOpacity="0.5" />
            <stop offset="1" stopColor="#04060d" stopOpacity="0.9" />
          </linearGradient>
        </defs>
        <path d="M0 150 L80 90 L150 140 L220 70 L300 130 L370 95 L460 150 L540 100 L600 140 L600 220 L0 220 Z" fill="url(#mt)" />
        <path d="M0 175 L70 145 L160 175 L240 140 L330 175 L420 150 L510 178 L600 155 L600 220 L0 220 Z" fill="#072018" opacity="0.85" />
        {/* water reflection */}
        <rect x="0" y="185" width="600" height="35" fill="url(#wt)" />
        <path d="M0 186 Q150 192 300 186 T600 188" stroke="#1e3a8a" strokeOpacity="0.35" strokeWidth="1" fill="none" />
        {/* pine trees */}
        {[420, 470, 520, 565].map((x, i) => (
          <g key={i} transform={`translate(${x},${150 - i * 4})`}>
            <path d="M0 0 L-8 18 L8 18 Z" fill="#052015" />
            <path d="M0 8 L-10 30 L10 30 Z" fill="#052015" />
            <rect x="-2" y="30" width="4" height="8" fill="#3a2a1a" />
          </g>
        ))}
      </svg>

      {/* CyberSentry watermark */}
      <div className="absolute bottom-3 left-1/2 -translate-x-1/2 flex items-center gap-1.5 opacity-25 select-none">
        <Shield className="w-4 h-4 text-cyan-300" />
        <span className="text-xs tracking-[0.3em] text-cyan-200 font-mono">CyberSentry</span>
      </div>
    </div>
  );
}