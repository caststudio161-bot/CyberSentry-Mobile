import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { ChevronLeft, Star, Trash2, Globe, Plus } from "lucide-react";
import { useLanguage } from "@/lib/LanguageContext";
import { getFavorites, saveFavorites, toggleFavorite } from "@/lib/browserTabs";

// Favorites / bookmarks page for CyberDiscover. Add, open and remove saved
// sites. Opening sends the user back to the browser with the chosen url.
export default function DiscoverBookmarks() {
  const navigate = useNavigate();
  const { lang } = useLanguage();
  const en = lang !== "pl";
  const [favs, setFavs] = useState([]);
  const [url, setUrl] = useState("");
  const [title, setTitle] = useState("");

  useEffect(() => { setFavs(getFavorites()); }, []);

  const host = (u) => { try { return new URL(u).hostname.replace(/^www\./, ""); } catch (_) { return u; } };
  const norm = (u) => /^https?:\/\//i.test(u) ? u : `https://${u}`;

  const add = (e) => {
    e.preventDefault();
    const u = url.trim(); if (!u) return;
    toggleFavorite(norm(u), title.trim() || host(norm(u)));
    setFavs(getFavorites());
    setUrl(""); setTitle("");
  };
  const remove = (u) => { saveFavorites(getFavorites().filter((f) => f.url !== u)); setFavs(getFavorites()); };
  const open = (f) => {
    // Pass the url to the browser via a session marker; CyberDiscover reads
    // it on mount to open straight to that page.
    try { sessionStorage.setItem("cs_discover_open", f.url); } catch (_) {}
    navigate("/discover");
  };

  return (
    <div className="min-h-[100dvh] bg-[#0a0f1c] text-slate-100">
      <div className="sticky top-0 z-20 bg-[#0a0f1c] border-b border-slate-800 flex items-center gap-2 px-3 py-3">
        <button onClick={() => navigate(-1)} className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded-lg text-slate-300 hover:bg-slate-800"><ChevronLeft className="w-5 h-5" /></button>
        <h1 className="font-semibold text-lg flex-1 flex items-center gap-2"><Star className="w-5 h-5 text-amber-300" /> {en ? "Favorites" : "Ulubione"}</h1>
      </div>

      <div className="px-4 py-4 space-y-4 max-w-2xl mx-auto">
        <form onSubmit={add} className="rounded-2xl bg-slate-900/50 border border-slate-800 p-3 space-y-2">
          <p className="text-xs text-slate-400">{en ? "Add a favorite" : "Dodaj ulubioną stronę"}</p>
          <div className="flex gap-2">
            <input value={title} onChange={(e) => setTitle(e.target.value)} placeholder={en ? "Name" : "Nazwa"} className="flex-1 bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm focus:border-cyan-500 focus:outline-none" />
            <input value={url} onChange={(e) => setUrl(e.target.value)} placeholder="domena.com" className="flex-1 bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm font-mono focus:border-cyan-500 focus:outline-none" />
            <button type="submit" className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded-lg bg-cyan-500 text-slate-950"><Plus className="w-5 h-5" /></button>
          </div>
        </form>

        {favs.length === 0 ? (
          <div className="text-center py-12 text-slate-500">
            <Star className="w-10 h-10 mx-auto mb-2 opacity-50" />
            <p className="text-sm">{en ? "No favorites yet. Add one above or tap the star in the address bar." : "Brak ulubionych. Dodaj powyżej lub stuknij gwiazdkę w pasku adresu."}</p>
          </div>
        ) : (
          <div className="space-y-1.5">
            {favs.map((f) => (
              <div key={f.url} className="flex items-center gap-3 p-3 rounded-xl bg-slate-900/50 border border-slate-800">
                <img src={`https://www.google.com/s2/favicons?domain=${host(f.url)}&sz=32`} className="w-5 h-5 rounded shrink-0" alt="" onError={(e) => { e.currentTarget.style.display = "none"; }} />
                <button onClick={() => open(f)} className="min-w-0 flex-1 text-left">
                  <p className="text-sm text-slate-100 truncate">{f.title}</p>
                  <p className="text-xs text-slate-500 truncate flex items-center gap-1"><Globe className="w-3 h-3" /> {host(f.url)}</p>
                </button>
                <button onClick={() => remove(f.url)} className="text-slate-500 hover:text-red-400 shrink-0 min-w-[40px] min-h-[40px] flex items-center justify-center"><Trash2 className="w-4 h-4" /></button>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}