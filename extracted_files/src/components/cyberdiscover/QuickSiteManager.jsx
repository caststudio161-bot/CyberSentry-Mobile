import React, { useState, useEffect } from "react";
import { Plus, Trash2, Globe } from "lucide-react";

// Quick-launch site icon manager. Custom tiles are persisted on the device and
// merged into the start-page speed dial.
export const SITES_KEY = "cyberdiscover_sites";

export function getCustomSites() {
  try { return JSON.parse(localStorage.getItem(SITES_KEY) || "[]"); } catch (_) { return []; }
}

export default function QuickSiteManager() {
  const [sites, setSites] = useState([]);
  const [name, setName] = useState("");
  const [url, setUrl] = useState("");

  useEffect(() => { setSites(getCustomSites()); }, []);

  const persist = (next) => { setSites(next); try { localStorage.setItem(SITES_KEY, JSON.stringify(next)); } catch (_) {} };
  const add = (e) => {
    e.preventDefault();
    const u = url.trim(); if (!u) return;
    const domain = u.replace(/^https?:\/\//, "").split("/")[0];
    persist([{ name: name.trim() || domain, domain }, ...sites].slice(0, 24));
    setName(""); setUrl("");
  };
  const remove = (i) => persist(sites.filter((_, idx) => idx !== i));

  return (
    <div>
      <p className="text-sm text-slate-300 mb-3">Dodaj ikony szybkiego wyboru / Add quick-launch icons</p>
      <form onSubmit={add} className="flex gap-2 mb-3">
        <input value={name} onChange={(e) => setName(e.target.value)} placeholder="Nazwa" className="flex-1 bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm focus:border-cyan-500 focus:outline-none" />
        <input value={url} onChange={(e) => setUrl(e.target.value)} placeholder="domena.com" className="flex-1 bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm font-mono focus:border-cyan-500 focus:outline-none" />
        <button type="submit" className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded-lg bg-cyan-500 text-slate-950"><Plus className="w-5 h-5" /></button>
      </form>
      {sites.length === 0 ? (
        <p className="text-xs text-slate-500 text-center py-3">Brak własnych ikon. Dodaj stronę powyżej.</p>
      ) : (
        <div className="grid grid-cols-3 gap-2">
          {sites.map((s, i) => (
            <div key={i} className="flex items-center gap-2 p-2 rounded-lg bg-slate-900/60 border border-slate-800">
              <Globe className="w-4 h-4 text-cyan-400 shrink-0" />
              <span className="text-xs text-slate-200 truncate flex-1">{s.name}</span>
              <button onClick={() => remove(i)} className="text-slate-500 hover:text-red-400"><Trash2 className="w-3.5 h-3.5" /></button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}