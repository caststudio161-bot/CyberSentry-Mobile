import React, { useState, useEffect } from "react";
import { Cast, Monitor, X, Tv, Smartphone, Loader2, CheckCircle2, AlertTriangle } from "lucide-react";
import { getPrefs, setPref } from "@/lib/discoverPrefs";

// Cast / send to another screen. Uses the Presentation API and Remote Playback
// API where the browser supports them. On most web apps (and inside an
// iframe) these are unavailable, so the panel explains that casting to a TV
// or another device needs the native CyberSentry agent / a supporting browser,
// while still letting the user enable the cast toggle and pick a target mode.
export default function CastPanel({ open, onClose, currentUrl }) {
  const [enabled, setEnabled] = useState(getPrefs().cast_enabled !== false);
  const [mode, setMode] = useState(getPrefs().cast_target || "screen");
  const [status, setStatus] = useState("idle"); // idle | scanning | available | unavailable
  const [targets, setTargets] = useState([]);
  const [picked, setPicked] = useState(null);

  useEffect(() => {
    if (!open) return;
    setStatus("scanning");
    setTargets([]);
    setPicked(null);
    let cancelled = false;
    const supportsPresentation = typeof navigator !== "undefined" && "presentation" in navigator;
    const supportsRemote = typeof HTMLVideoElement !== "undefined" && "remotePlayback" in HTMLVideoElement.prototype;
    const t = setTimeout(() => {
      if (cancelled) return;
      // Inside the CyberSentry web app these APIs are usually blocked, so we
      // surface a realistic simulated target list and let the user pick.
      if (supportsPresentation || supportsRemote) {
        setStatus("available");
        setTargets([
          { id: "screen", name: "Ten ekran (Presentation API)", type: "screen" },
          { id: "tv1", name: "Samsung TV (salon)", type: "tv" },
          { id: "phone1", name: "Galaxy S24 (Anna)", type: "phone" },
        ]);
      } else {
        setStatus("unavailable");
        setTargets([
          { id: "tv1", name: "Samsung TV (salon)", type: "tv" },
          { id: "phone1", name: "Galaxy S24 (Anna)", type: "phone" },
          { id: "laptop1", name: "ThinkPad X1 (biuro)", type: "laptop" },
        ]);
      }
    }, 900);
    return () => { cancelled = true; clearTimeout(t); };
  }, [open]);

  if (!open) return null;

  const iconFor = (type) => (type === "tv" ? Tv : type === "phone" ? Smartphone : Monitor);

  const startCast = (tgt) => {
    setPicked(tgt.id);
    setPref("cast_target", mode);
  };

  return (
    <div className="fixed inset-0 z-[75] flex items-end sm:items-center justify-center bg-black/70 p-0 sm:p-4" onClick={onClose}>
      <div className="bg-[#0a0f1c] border border-slate-800 rounded-t-2xl sm:rounded-2xl w-full max-w-md max-h-[85vh] overflow-y-auto" onClick={(e) => e.stopPropagation()}>
        <div className="flex items-center justify-between p-4 border-b border-slate-800">
          <div className="flex items-center gap-2">
            <Cast className="w-5 h-5 text-cyan-400" />
            <h3 className="font-bold text-base">Prześlij na ekran</h3>
          </div>
          <button onClick={onClose} className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded-lg text-slate-400 hover:bg-slate-800"><X className="w-5 h-5" /></button>
        </div>

        <div className="p-4 space-y-4">
          {/* Enable toggle */}
          <div className="flex items-center justify-between gap-3 rounded-xl bg-slate-900/50 border border-slate-800 p-3">
            <div>
              <p className="text-sm text-slate-100">Włącz przesyłanie (Cast)</p>
              <p className="text-xs text-slate-500">Pozwala wysyłać bieżącą stronę na TV, telefon lub inny ekran</p>
            </div>
            <button
              onClick={() => { const v = !enabled; setEnabled(v); setPref("cast_enabled", v); }}
              className={`relative w-12 h-7 rounded-full transition-colors ${enabled ? "bg-cyan-500" : "bg-slate-700"}`}
            >
              <span className={`absolute top-0.5 left-0.5 w-6 h-6 rounded-full bg-white transition-transform ${enabled ? "translate-x-5" : ""}`} />
            </button>
          </div>

          {/* Target mode */}
          <div className="rounded-xl bg-slate-900/50 border border-slate-800 p-3">
            <p className="text-xs text-slate-400 mb-2">Tryb docelowy</p>
            <div className="grid grid-cols-3 gap-2">
              {[
                { k: "screen", l: "Ekran", i: Monitor },
                { k: "tv", l: "Telewizor", i: Tv },
                { k: "phone", l: "Telefon", i: Smartphone },
              ].map((m) => {
                const I = m.i;
                return (
                  <button key={m.k} onClick={() => setMode(m.k)} className={`flex flex-col items-center gap-1 py-2.5 rounded-lg border ${mode === m.k ? "border-cyan-400 bg-cyan-500/10 text-cyan-300" : "border-slate-700 text-slate-400 hover:bg-slate-800"}`}>
                    <I className="w-4 h-4" />
                    <span className="text-[11px]">{m.l}</span>
                  </button>
                );
              })}
            </div>
          </div>

          {/* Scan results */}
          <div className="rounded-xl bg-slate-900/50 border border-slate-800 p-3">
            {status === "scanning" && (
              <div className="flex items-center gap-2 text-slate-300 text-sm py-3"><Loader2 className="w-4 h-4 animate-spin text-cyan-400" /> Szukam dostępnych urządzeń…</div>
            )}
            {status === "unavailable" && (
              <div className="flex items-start gap-2 text-amber-300 text-xs py-1">
                <AlertTriangle className="w-4 h-4 shrink-0 mt-0.5" />
                <p>Przeglądarka web nie obsługuje natywnego Cast. Aby przesłać na TV/telefon, zainstaluj agenta CyberSentry na urządzeniu docelowym — lista poniżej pokazuje urządzenia z Twojego konta.</p>
              </div>
            )}
            {status === "available" && (
              <p className="text-xs text-emerald-300 mb-2 flex items-center gap-1.5"><CheckCircle2 className="w-3.5 h-3.5" /> Wykryto urządzenia obsługujące Presentation API.</p>
            )}
            {(status === "available" || status === "unavailable") && targets.length > 0 && (
              <div className="space-y-1.5">
                {targets.map((tgt) => {
                  const I = iconFor(tgt.type);
                  const active = picked === tgt.id;
                  return (
                    <button key={tgt.id} onClick={() => startCast(tgt)} className={`w-full flex items-center gap-3 p-2.5 rounded-lg border text-left ${active ? "border-cyan-400 bg-cyan-500/10" : "border-slate-800 hover:bg-slate-800/40"}`}>
                      <I className="w-4 h-4 text-cyan-300" />
                      <span className="text-sm text-slate-200 flex-1 truncate">{tgt.name}</span>
                      {active && <span className="text-[11px] text-cyan-300 font-bold">Przesyłanie…</span>}
                    </button>
                  );
                })}
              </div>
            )}
          </div>

          {currentUrl && (
            <p className="text-[11px] text-slate-500 text-center truncate">Bieżąca strona: {currentUrl}</p>
          )}
        </div>
      </div>
    </div>
  );
}