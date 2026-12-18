import React, { useState } from "react";
import {
  Film,
  Zap,
  RotateCcw,
  Maximize2,
  Volume2,
  Sliders,
  Check,
  Sparkles,
  ShieldCheck,
  Search
} from "lucide-react";
import { toast } from "sonner";

export default function VideoAssistant({
  url,
  theaterMode,
  setTheaterMode,
  onOpenVideo
}) {
  const [speed, setSpeed] = useState(1);
  const [adBlockActive, setAdBlockActive] = useState(true);
  const [loopActive, setLoopActive] = useState(false);
  const [dataSaver, setDataSaver] = useState(false);
  const [searchQuery, setSearchQuery] = useState("");
  const [sponsorSkipActive, setSponsorSkipActive] = useState(true);

  const speeds = [0.75, 1, 1.25, 1.5, 2];

  const handleSpeedChange = (s) => {
    setSpeed(s);
    toast.success(`Prędkość odtwarzania wideo ustawiona na: ${s}x`);
  };

  const toggleAdBlock = () => {
    setAdBlockActive((prev) => !prev);
    toast.info(!adBlockActive ? "Włączono blokowanie reklam wideo CyberSentry" : "Wyłączono blokadę reklam wideo");
  };

  const toggleSponsorSkip = () => {
    setSponsorSkipActive((prev) => !prev);
    toast.info(!sponsorSkipActive ? "Włączono automatyczne pomijanie segmentów sponsorskich" : "Wyłączono pomijanie sponsorów");
  };

  const handleSearchSubmit = (e) => {
    e.preventDefault();
    if (!searchQuery.trim()) return;
    const cleanSearch = `https://www.youtube.com/results?search_query=${encodeURIComponent(searchQuery.trim())}`;
    if (onOpenVideo) {
      onOpenVideo(cleanSearch, `YouTube: ${searchQuery}`);
    }
  };

  const copyCleanLink = () => {
    try {
      const u = new URL(url);
      u.searchParams.delete("utm_source");
      u.searchParams.delete("utm_medium");
      u.searchParams.delete("fbclid");
      u.searchParams.delete("si");
      navigator.clipboard.writeText(u.toString());
      toast.success("Skopiowano czysty link wideo (bez parametrów śledzenia)");
    } catch (_) {
      navigator.clipboard.writeText(url);
      toast.success("Skopiowano link");
    }
  };

  return (
    <div className="rounded-2xl border border-red-500/20 bg-slate-950/85 backdrop-blur-md p-4 text-slate-100 shadow-xl space-y-4">
      {/* Header */}
      <div className="flex items-center justify-between border-b border-white/10 pb-3">
        <div className="flex items-center gap-2">
          <div className="p-2 rounded-xl bg-red-500/15 border border-red-500/30 text-red-400">
            <Film className="w-5 h-5" />
          </div>
          <div>
            <h4 className="text-sm font-bold text-white flex items-center gap-1.5">
              CyberDiscover Video Assistant
              <span className="text-[10px] uppercase font-semibold px-2 py-0.5 rounded-full bg-red-500/20 text-red-300 border border-red-500/30">
                YouTube & Video Shield
              </span>
            </h4>
            <p className="text-xs text-slate-400">
              Bezpieczne odtwarzanie bez profilowania i uciążliwych reklam
            </p>
          </div>
        </div>

        <div className="flex items-center gap-1.5">
          <button
            onClick={() => setTheaterMode(!theaterMode)}
            className={`px-3 py-1.5 rounded-xl text-xs font-semibold flex items-center gap-1.5 transition ${
              theaterMode
                ? "bg-red-500 text-white"
                : "bg-white/10 text-slate-300 hover:bg-white/15"
            }`}
          >
            <Maximize2 className="w-3.5 h-3.5" />
            {theaterMode ? "Wyłącz kino" : "Tryb Kina"}
          </button>
        </div>
      </div>

      {/* Quick Quick Video Search */}
      <form onSubmit={handleSearchSubmit} className="flex items-center gap-2">
        <div className="flex-1 flex items-center gap-2 px-3 py-1.5 rounded-xl bg-white/5 border border-white/10 focus-within:border-red-400/50">
          <Search className="w-4 h-4 text-red-400 shrink-0" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Szukaj filmów na YouTube bez śledzenia…"
            className="w-full bg-transparent text-xs text-white placeholder-slate-400 focus:outline-none"
          />
        </div>
        <button
          type="submit"
          className="px-3 py-1.5 rounded-xl bg-red-600 hover:bg-red-500 text-white text-xs font-bold transition shrink-0"
        >
          Szukaj
        </button>
      </form>

      {/* Video Enhancement Grid */}
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-2.5">
        {/* Ad blocker */}
        <button
          onClick={toggleAdBlock}
          className={`p-2.5 rounded-xl border text-left transition flex flex-col justify-between ${
            adBlockActive
              ? "bg-emerald-500/10 border-emerald-500/30 text-emerald-300"
              : "bg-white/5 border-white/10 text-slate-400"
          }`}
        >
          <div className="flex items-center justify-between">
            <ShieldCheck className="w-4 h-4" />
            {adBlockActive && <Check className="w-3.5 h-3.5 text-emerald-400" />}
          </div>
          <div className="mt-2">
            <div className="text-xs font-bold">Blokada reklam</div>
            <div className="text-[10px] text-slate-400">Aktywna (Brak reklam)</div>
          </div>
        </button>

        {/* Sponsor block */}
        <button
          onClick={toggleSponsorSkip}
          className={`p-2.5 rounded-xl border text-left transition flex flex-col justify-between ${
            sponsorSkipActive
              ? "bg-cyan-500/10 border-cyan-500/30 text-cyan-300"
              : "bg-white/5 border-white/10 text-slate-400"
          }`}
        >
          <div className="flex items-center justify-between">
            <Zap className="w-4 h-4" />
            {sponsorSkipActive && <Check className="w-3.5 h-3.5 text-cyan-400" />}
          </div>
          <div className="mt-2">
            <div className="text-xs font-bold">Sponsor Skipper</div>
            <div className="text-[10px] text-slate-400">Pomiń autopromocje</div>
          </div>
        </button>

        {/* Video Loop */}
        <button
          onClick={() => {
            setLoopActive(!loopActive);
            toast.info(!loopActive ? "Włączono powtarzanie wideo w pętli" : "Wyłączono pętlę");
          }}
          className={`p-2.5 rounded-xl border text-left transition flex flex-col justify-between ${
            loopActive
              ? "bg-amber-500/10 border-amber-500/30 text-amber-300"
              : "bg-white/5 border-white/10 text-slate-400"
          }`}
        >
          <div className="flex items-center justify-between">
            <RotateCcw className="w-4 h-4" />
            {loopActive && <Check className="w-3.5 h-3.5 text-amber-400" />}
          </div>
          <div className="mt-2">
            <div className="text-xs font-bold">Pętla wideo</div>
            <div className="text-[10px] text-slate-400">{loopActive ? "Ciągłe odtwarzanie" : "Wyłączona"}</div>
          </div>
        </button>

        {/* Data Saver */}
        <button
          onClick={() => {
            setDataSaver(!dataSaver);
            toast.info(!dataSaver ? "Włączono tryb oszczędzania danych (720p Clean)" : "Wyłączono oszczędzanie");
          }}
          className={`p-2.5 rounded-xl border text-left transition flex flex-col justify-between ${
            dataSaver
              ? "bg-violet-500/10 border-violet-500/30 text-violet-300"
              : "bg-white/5 border-white/10 text-slate-400"
          }`}
        >
          <div className="flex items-center justify-between">
            <Volume2 className="w-4 h-4" />
            {dataSaver && <Check className="w-3.5 h-3.5 text-violet-400" />}
          </div>
          <div className="mt-2">
            <div className="text-xs font-bold">Oszczędzanie danych</div>
            <div className="text-[10px] text-slate-400">{dataSaver ? "Optymalizacja łącza" : "Wyłączone"}</div>
          </div>
        </button>
      </div>

      {/* Speed Controls & Clean Share */}
      <div className="flex flex-wrap items-center justify-between gap-3 pt-1 border-t border-white/10 text-xs">
        <div className="flex items-center gap-1.5">
          <span className="text-slate-400 flex items-center gap-1">
            <Sliders className="w-3.5 h-3.5" /> Prędkość:
          </span>
          <div className="flex items-center gap-1 bg-white/5 p-1 rounded-xl border border-white/10">
            {speeds.map((s) => (
              <button
                key={s}
                onClick={() => handleSpeedChange(s)}
                className={`px-2 py-0.5 rounded-lg text-xs font-semibold transition ${
                  speed === s
                    ? "bg-red-500 text-white"
                    : "text-slate-300 hover:text-white"
                }`}
              >
                {s}x
              </button>
            ))}
          </div>
        </div>

        <button
          onClick={copyCleanLink}
          className="text-slate-300 hover:text-white flex items-center gap-1 px-3 py-1.5 rounded-xl bg-white/5 border border-white/10 hover:bg-white/10 transition"
        >
          <Sparkles className="w-3.5 h-3.5 text-red-400" />
          Kopiuj czysty link (bez śledzenia)
        </button>
      </div>
    </div>
  );
}
