import React, { useState, useEffect } from "react";

// Popular site quick-launch tiles. By default opens the site INSIDE the
// CyberDiscover browser (onOpen). Custom tiles from the device are merged.
const DEFAULT_SITES = [
  { name: "YouTube", domain: "youtube.com" },
  { name: "Amazon", domain: "amazon.com" },
  { name: "Allegro", domain: "allegro.pl" },
  { name: "Google", domain: "google.com" },
  { name: "Wikipedia", domain: "wikipedia.org" },
  { name: "Microsoft", domain: "microsoft.com" },
];

export function getCustomSites() {
  try { return JSON.parse(localStorage.getItem("cyberdiscover_sites") || "[]"); } catch (_) { return []; }
}

export default function SiteTiles({ onOpen }) {
  const [sites, setSites] = useState(DEFAULT_SITES);

  useEffect(() => {
    const merge = () => setSites([...getCustomSites(), ...DEFAULT_SITES]);
    merge();
    window.addEventListener("storage", merge);
    return () => window.removeEventListener("storage", merge);
  }, []);

  const open = (domain) => {
    const url = `https://${domain}`;
    if (onOpen) onOpen(url, domain);
    else window.open(url, "_blank", "noopener,noreferrer");
  };
  return (
    <div className="grid grid-cols-3 sm:grid-cols-6 gap-2.5">
      {sites.map((s) => (
        <button
          key={s.domain}
          onClick={() => open(s.domain)}
          className="group flex flex-col items-center gap-2 p-3 rounded-2xl bg-white/5 border border-white/10 hover:border-cyan-400/40 hover:bg-white/10 transition-all min-h-[88px]"
        >
          <img
            src={`https://www.google.com/s2/favicons?domain=${s.domain}&sz=64`}
            alt={s.name}
            className="w-9 h-9 rounded-lg bg-white/90 p-0.5"
            loading="lazy"
            onError={(e) => { e.currentTarget.style.display = "none"; }}
          />
          <span className="text-xs text-slate-200 group-hover:text-cyan-300 truncate max-w-full">{s.name}</span>
        </button>
      ))}
    </div>
  );
}