import React, { useState, useEffect } from "react";
import { Star } from "lucide-react";
import { getFavorites } from "@/lib/browserTabs";

// Row of favorite/bookmark site chips shown on the CyberDiscover start page.
// Also re-renders when favorites change (storage event or local toggle).
export default function FavoritesBar({ onOpen }) {
  const [favs, setFavs] = useState([]);

  useEffect(() => {
    const load = () => setFavs(getFavorites());
    load();
    window.addEventListener("storage", load);
    window.addEventListener("cs-favs-changed", load);
    return () => {
      window.removeEventListener("storage", load);
      window.removeEventListener("cs-favs-changed", load);
    };
  }, []);

  if (favs.length === 0) return null;
  const host = (u) => { try { return new URL(u).hostname.replace(/^www\./, ""); } catch (_) { return u; } };

  return (
    <div className="rounded-2xl bg-white/5 border border-white/10 p-3">
      <h3 className="font-semibold text-sm flex items-center gap-2 mb-2 text-white"><Star className="w-4 h-4 text-amber-300" /> Ulubione</h3>
      <div className="flex items-center gap-2 overflow-x-auto no-scrollbar pb-0.5">
        {favs.map((f) => {
          const isBrowse = f.url === "/discover" || f.title?.includes("CyberDiscovery");
          return (
            <button
              key={f.url}
              onClick={() => onOpen?.(f.url, f.title)}
              className={`flex items-center gap-2 pl-2 pr-3 py-2 rounded-xl border shrink-0 transition ${
                isBrowse
                  ? "bg-cyan-500/10 border-cyan-500/30 hover:bg-cyan-500/20 text-cyan-200"
                  : "bg-slate-900/50 border-slate-800 hover:border-cyan-400/40 hover:bg-slate-900 text-slate-200"
              }`}
            >
              {isBrowse ? (
                <img
                  src="https://media.base44.com/images/public/6aad0a20b112fb71e96e9965/fb15a9769_LogoCyberSentryTapetanapulpit_20260926_043006_0000.png"
                  className="w-4 h-4 object-contain rounded"
                  alt="CyberDiscovery"
                />
              ) : (
                <img
                  src={`https://www.google.com/s2/favicons?domain=${host(f.url)}&sz=32`}
                  className="w-4 h-4 rounded"
                  alt=""
                  onError={(e) => {
                    e.currentTarget.style.display = "none";
                  }}
                />
              )}
              <span className="text-xs truncate max-w-[130px] font-medium">{f.title}</span>
            </button>
          );
        })}
      </div>
    </div>
  );
}