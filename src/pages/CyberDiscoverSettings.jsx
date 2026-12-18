import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import {
  ChevronLeft,
  Home,
  User,
  Lock,
  Globe,
  Bell,
  Film,
  Download,
  HelpCircle,
  Info,
  Languages,
  Palette,
  Bookmark,
  Cast,
  Smartphone,
  Puzzle
} from "lucide-react";
import { discoverContent, getBrowserLanguage } from "@/lib/cyberDiscoverContent";
import CyberDiscoverLogo from "@/components/cyberdiscover/CyberDiscoverLogo";

const ICONS = {
  home: Home,
  data: User,
  privacy: Lock,
  search: Globe,
  notifications: Bell,
  media: Film,
  downloads: Download,
  appearance: Palette,
  tabs: Bookmark,
  cast: Cast,
  device: Smartphone,
  extensions: Puzzle,
  language: Languages,
  help: HelpCircle,
};

export default function CyberDiscoverSettings() {
  const navigate = useNavigate();
  const [browserLang, setBrowserLang] = useState(() => getBrowserLanguage());

  useEffect(() => {
    const handler = (e) => {
      setBrowserLang(e.detail || getBrowserLanguage());
    };
    window.addEventListener("cs_browser_lang_changed", handler);
    return () => window.removeEventListener("cs_browser_lang_changed", handler);
  }, []);

  const content = discoverContent(browserLang);
  const en = browserLang !== "pl";

  return (
    <div className="min-h-[100dvh] bg-[#070b14] text-slate-100 flex flex-col">
      <div className="sticky top-0 z-20 bg-[#090f1d]/95 backdrop-blur-md border-b border-white/10 flex items-center gap-2 px-3 py-3">
        <button
          onClick={() => navigate(-1)}
          className="min-w-[40px] min-h-[40px] flex items-center justify-center rounded-xl text-slate-300 hover:text-white hover:bg-white/10 transition"
        >
          <ChevronLeft className="w-5 h-5" />
        </button>
        <div className="flex-1">
          <h1 className="font-extrabold text-base text-white">
            {en ? "CyberDiscovery Settings" : "Ustawienia CyberDiscovery"}
          </h1>
          <p className="text-[10px] text-slate-400 font-mono">
            {en ? "Configuration & Extensions Engine" : "Silnik Konfiguracji i Rozszerzeń"}
          </p>
        </div>
      </div>

      <div className="flex-1 px-3 py-3 max-w-2xl mx-auto w-full space-y-1">
        {content.menu.map((it) => {
          const Icon = ICONS[it.key] || Home;
          return (
            <button
              key={it.key}
              onClick={() => navigate(`/discover/settings/${it.key}`)}
              className="w-full flex items-center justify-between p-3 rounded-2xl bg-white/[0.03] hover:bg-white/10 border border-white/5 hover:border-cyan-500/30 transition text-left group"
            >
              <div className="flex items-center gap-3 min-w-0">
                <div className="w-10 h-10 rounded-xl bg-cyan-500/10 border border-cyan-500/20 flex items-center justify-center shrink-0 group-hover:bg-cyan-500/20 transition">
                  <Icon className="w-5 h-5 text-cyan-400" />
                </div>
                <div className="min-w-0">
                  <p className="text-sm font-bold text-slate-100 group-hover:text-cyan-300 transition truncate">
                    {it.title}
                  </p>
                  <p className="text-xs text-slate-400 truncate">{it.subtitle}</p>
                </div>
              </div>
              <span className="text-slate-500 group-hover:text-cyan-400 text-xs font-bold pl-2">
                →
              </span>
            </button>
          );
        })}

        <button
          onClick={() => navigate("/discover/about")}
          className="w-full flex items-center justify-between p-3 rounded-2xl bg-white/[0.03] hover:bg-white/10 border border-white/5 hover:border-cyan-500/30 transition text-left group"
        >
          <div className="flex items-center gap-3 min-w-0">
            <div className="w-10 h-10 rounded-xl bg-cyan-500/10 border border-cyan-500/20 flex items-center justify-center shrink-0 group-hover:bg-cyan-500/20 transition">
              <Info className="w-5 h-5 text-cyan-400" />
            </div>
            <div className="min-w-0">
              <p className="text-sm font-bold text-slate-100 group-hover:text-cyan-300 transition truncate">
                {en ? "About CyberDiscovery Browse" : "CyberDiscovery Browse — Informacje i Prawo"}
              </p>
              <p className="text-xs text-slate-400 truncate">
                {en ? "Updates, version, legal terms & Zero-Trust" : "Aktualizacje, wersja, regulaminy i Zero-Trust"}
              </p>
            </div>
          </div>
          <span className="text-slate-500 group-hover:text-cyan-400 text-xs font-bold pl-2">
            →
          </span>
        </button>

        {/* Footer with Adaptive Logo & Copyright */}
        <div className="pt-8 pb-4 text-center flex flex-col items-center justify-center space-y-2">
          <CyberDiscoverLogo compact={false} size="sm" showTagline={true} />
          <p className="text-[10px] text-slate-500 font-mono leading-relaxed pt-1">
            {content.about.copyright}
          </p>
        </div>
      </div>
    </div>
  );
}
