import React from "react";
import { Sparkles, Compass } from "lucide-react";

export const CYBER_DISCOVER_LOGO_URL =
  "https://media.base44.com/images/public/6aad0a20b112fb71e96e9965/fb15a9769_LogoCyberSentryTapetanapulpit_20260926_043006_0000.png";

/**
 * CyberDiscoverLogo — Official logo for CyberDiscovery Browse.
 * Features:
 * - Enlarged and proportionally fitted ("powiększ i dopasuj").
 * - Adaptive brightness:
 *   - Brightened in dark mode (illuminates navy blue text with neon glow).
 *   - Darkened with deep contrast in light mode ("rozjaśnij w trybie ciemnym, przyciemnij w jasnym").
 * - Motto: "Explore More and Safe!"
 * - Clean branding: "CyberDiscovery Browse".
 */
export default function CyberDiscoverLogo({
  compact = false,
  size = "default", // "sm" | "default" | "lg" | "xl"
  themeMode = "auto", // "auto" | "dark" | "light"
  showTagline = true,
  className = ""
}) {
  // Adaptive filter for dark mode illumination vs light mode darkening
  const filterClass =
    themeMode === "light"
      ? "brightness-[0.88] contrast-[1.3] drop-shadow-[0_2px_8px_rgba(0,0,0,0.22)]"
      : themeMode === "dark"
      ? "brightness-[1.38] contrast-[1.12] drop-shadow-[0_0_18px_rgba(56,189,248,0.7)] drop-shadow-[0_0_3px_rgba(255,255,255,0.75)]"
      : "dark:brightness-[1.38] dark:contrast-[1.12] dark:drop-shadow-[0_0_18px_rgba(56,189,248,0.7)] brightness-[1.32] contrast-[1.15] drop-shadow-[0_0_16px_rgba(56,189,248,0.55)]";

  if (compact) {
    return (
      <div className={`flex items-center gap-2.5 select-none ${className}`}>
        {/* Soft illuminated pill so navy CYBER text is clearly legible against dark headers */}
        <div className="relative p-1.5 rounded-2xl bg-white/[0.09] dark:bg-slate-900/80 border border-cyan-400/30 shadow-md backdrop-blur-sm shrink-0">
          <img
            src={CYBER_DISCOVER_LOGO_URL}
            alt="CyberDiscover Browse"
            className={`h-9 sm:h-12 w-auto max-w-[190px] sm:max-w-[240px] object-contain transition-all duration-300 ${filterClass}`}
          />
        </div>
        <div className="flex flex-col min-w-0">
          <span className="text-[10px] sm:text-xs font-black tracking-widest uppercase bg-gradient-to-r from-cyan-300 via-sky-200 to-emerald-300 bg-clip-text text-transparent drop-shadow-[0_0_8px_rgba(34,211,238,0.6)] truncate">
            Explore More and Safe!
          </span>
          <span className="text-[9px] text-cyan-400/90 font-mono tracking-wider truncate">
            CyberDiscovery Browse
          </span>
        </div>
      </div>
    );
  }

  // Size configurations for enlarged display
  const sizeClasses = {
    sm: "h-12 sm:h-16 max-w-[280px]",
    default: "h-20 sm:h-24 md:h-28 max-w-[360px] sm:max-w-[480px] md:max-w-[540px]",
    lg: "h-24 sm:h-30 md:h-36 max-w-[400px] sm:max-w-[540px]",
    xl: "h-28 sm:h-36 md:h-44 max-w-[440px] sm:max-w-[600px]"
  };

  const imgHeight = sizeClasses[size] || sizeClasses.default;

  return (
    <div
      className={`flex flex-col items-center justify-center text-center my-3 select-none group ${className}`}
    >
      {/* Enlarged Prominent Logo Container with Ambient Glow */}
      <div className="relative p-3.5 sm:p-4 rounded-3xl bg-white/[0.08] dark:bg-slate-950/75 border border-cyan-500/35 backdrop-blur-md shadow-2xl shadow-cyan-950/70 transition-transform duration-300 hover:scale-[1.03]">
        {/* Soft background ambient glow for dark mode brilliance */}
        <div className="absolute inset-0 bg-gradient-to-r from-cyan-500/20 via-blue-500/20 to-emerald-500/20 blur-2xl rounded-3xl opacity-80 group-hover:opacity-100 transition-opacity" />

        <img
          src={CYBER_DISCOVER_LOGO_URL}
          alt="CyberDiscover Browse — Internet Browser"
          className={`relative ${imgHeight} w-auto object-contain object-center rounded-xl shrink-0 transition-all duration-300 ${filterClass}`}
        />
      </div>

      {/* Styled Motto Tagline */}
      {showTagline && (
        <div className="mt-3 flex items-center gap-2 px-4 py-1.5 rounded-full bg-slate-900/90 border border-cyan-500/35 backdrop-blur-md shadow-lg shadow-cyan-950/50">
          <Compass
            className="w-4 h-4 text-cyan-400 animate-spin"
            style={{ animationDuration: "12s" }}
          />
          <span className="text-xs sm:text-sm font-extrabold tracking-widest uppercase bg-gradient-to-r from-cyan-300 via-sky-100 to-emerald-300 bg-clip-text text-transparent drop-shadow-[0_0_12px_rgba(34,211,238,0.7)] font-sans">
            Explore More and Safe!
          </span>
          <Sparkles className="w-4 h-4 text-emerald-400 animate-pulse" />
        </div>
      )}

      <div className="mt-1.5 text-xs font-mono text-cyan-400/90 tracking-wider">
        CyberDiscovery Browse Web Engine · Safe &amp; Ad-Free
      </div>
    </div>
  );
}
