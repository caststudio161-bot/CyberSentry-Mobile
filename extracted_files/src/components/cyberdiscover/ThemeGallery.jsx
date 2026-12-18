import React, { useState } from "react";
import { Check } from "lucide-react";

// Wallpaper gallery for the CyberDiscover start page. Selection is persisted
// on the device and applied as the browser background.
export const BG_KEY = "cyberdiscover_bg";

export const BACKGROUNDS = [
  { key: "galaxy", label: "Galaxy", preview: "from-indigo-900 via-purple-900 to-slate-950" },
  { key: "ocean", label: "Ocean", preview: "from-cyan-900 via-blue-900 to-slate-950" },
  { key: "sunset", label: "Sunset", preview: "from-orange-900 via-rose-900 to-slate-950" },
  { key: "forest", label: "Forest", preview: "from-emerald-900 via-green-900 to-slate-950" },
  { key: "mono", label: "Carbon", preview: "from-slate-800 via-slate-900 to-black" },
  { key: "aurora", label: "Aurora", preview: "from-fuchsia-900 via-cyan-900 to-slate-950" },
];

export function getBg() {
  try { return localStorage.getItem(BG_KEY) || "galaxy"; } catch (_) { return "galaxy"; }
}

export default function ThemeGallery() {
  const [bg, setBg] = useState(getBg());
  const choose = (k) => { setBg(k); try { localStorage.setItem(BG_KEY, k); } catch (_) {} };
  return (
    <div>
      <p className="text-sm text-slate-300 mb-3">Wybierz tapetę / Choose a wallpaper</p>
      <div className="grid grid-cols-3 gap-3">
        {BACKGROUNDS.map((b) => (
          <button key={b.key} onClick={() => choose(b.key)} className={`relative rounded-xl overflow-hidden border-2 ${bg === b.key ? "border-cyan-400" : "border-slate-700"}`}>
            <div className={`h-20 bg-gradient-to-br ${b.preview}`} />
            <span className="absolute bottom-1 left-2 text-xs text-white/90 font-medium">{b.label}</span>
            {bg === b.key && <Check className="absolute top-1 right-1 w-4 h-4 text-cyan-300" />}
          </button>
        ))}
      </div>
    </div>
  );
}