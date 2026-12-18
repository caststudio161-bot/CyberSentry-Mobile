import React from "react";
import { Plus, X, Globe, Compass } from "lucide-react";

// Horizontal tab strip for CyberDiscovery Browse. Each tab is a {id, url, title}.
// url === null means the CyberDiscovery Browse start/home page. The strip is scrollable on mobile.
export default function BrowserTabs({ tabs, activeId, onSwitch, onNew, onClose }) {
  const isBrowseHome = (t) => !t.url || t.title === "Start" || t.title === "CyberDiscovery Browse";

  return (
    <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar -mx-1 px-1 pb-1">
      {tabs.map((t) => {
        const active = t.id === activeId;
        const isHome = isBrowseHome(t);
        const displayTitle = isHome ? "CyberDiscovery Browse" : t.title || "Nowa karta";

        return (
          <div
            key={t.id}
            onClick={() => onSwitch(t.id)}
            className={`group flex items-center gap-1.5 pl-2.5 pr-1.5 py-1.5 rounded-t-xl border-b-2 cursor-pointer whitespace-nowrap shrink-0 transition-all ${
              active
                ? "border-cyan-400 bg-white/10 text-white shadow-md shadow-cyan-950/40"
                : "border-transparent bg-white/5 text-slate-400 hover:bg-white/10 hover:text-slate-200"
            }`}
          >
            {isHome ? (
              <Compass className={`w-3.5 h-3.5 shrink-0 ${active ? "text-cyan-300 animate-spin" : "text-cyan-400"}`} style={{ animationDuration: "14s" }} />
            ) : (
              <Globe className="w-3.5 h-3.5 text-cyan-300 shrink-0" />
            )}

            <span className={`text-xs truncate max-w-[130px] ${isHome ? "font-bold text-cyan-200" : "font-medium"}`}>
              {displayTitle}
            </span>

            {tabs.length > 1 && (
              <button
                onClick={(e) => {
                  e.stopPropagation();
                  onClose(t.id);
                }}
                className="min-w-[20px] min-h-[20px] flex items-center justify-center rounded text-slate-500 hover:text-red-400 hover:bg-white/10 transition"
                aria-label="Zamknij zakładkę"
                title="Zamknij zakładkę"
              >
                <X className="w-3 h-3" />
              </button>
            )}
          </div>
        );
      })}

      {/* Button to add new CyberDiscovery Browse tab */}
      <button
        onClick={() => onNew?.("CyberDiscovery Browse")}
        className="flex items-center gap-1 px-2.5 py-1.5 rounded-t-xl bg-cyan-500/10 hover:bg-cyan-500/20 text-cyan-300 border-b-2 border-cyan-500/30 hover:border-cyan-400 text-xs font-bold transition whitespace-nowrap shrink-0 shadow-sm"
        title="Dodaj nową zakładkę CyberDiscovery Browse"
        aria-label="Dodaj zakładkę CyberDiscovery Browse"
      >
        <Plus className="w-3.5 h-3.5" />
        <span className="hidden sm:inline">CyberDiscovery Browse</span>
        <span className="sm:hidden">Karta</span>
      </button>

      {/* Quick plus icon */}
      <button
        onClick={() => onNew?.("CyberDiscovery Browse")}
        className="min-w-[32px] min-h-[32px] flex items-center justify-center rounded-lg text-slate-400 hover:text-white hover:bg-white/10 shrink-0 transition"
        aria-label="Nowa zakładka"
        title="Nowa zakładka"
      >
        <Plus className="w-4 h-4" />
      </button>
    </div>
  );
}
