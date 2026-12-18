import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { base44 } from "@/api/base44Client";
import { Menu, Shield, ShieldCheck, Wifi, Bug, X, Globe, History as HistoryIcon, EyeOff, Cast, Puzzle, Smartphone, Monitor } from "lucide-react";
import GalaxyBackground from "@/components/cyberdiscover/GalaxyBackground";
import SiteTiles from "@/components/cyberdiscover/SiteTiles";
import WeatherBanner from "@/components/cyberdiscover/WeatherBanner";
import NewsCategories from "@/components/cyberdiscover/NewsCategories";
import CyberSentryWidget from "@/components/cyberdiscover/CyberSentryWidget";
import SearchResults from "@/components/cyberdiscover/SearchResults";
import BrowserMenu from "@/components/cyberdiscover/BrowserMenu";
import BrowserTabs from "@/components/cyberdiscover/BrowserTabs";
import FavoritesBar from "@/components/cyberdiscover/FavoritesBar";
import CastPanel from "@/components/cyberdiscover/CastPanel";
import AdSlot from "@/components/cyberdiscover/AdSlot";
import SecureBrowserView from "@/components/cyberdiscover/SecureBrowserView";
import CyberDiscoverLogo from "@/components/cyberdiscover/CyberDiscoverLogo";
import CyberExtensionsModal from "@/components/cyberdiscover/CyberExtensionsModal";
import { BACKGROUNDS, getBg } from "@/components/cyberdiscover/ThemeGallery";
import { getTabs, saveTabs, newTabId, toggleFavorite, isFavorite } from "@/lib/browserTabs";
import { getPrefs } from "@/lib/discoverPrefs";
import { hasCapability } from "@/lib/packages";
import { shouldBlockUrl, sanitizeUrl, addBlockedCount, getBlockedCount } from "@/lib/adBlocker";
import { getDeviceKind } from "@/lib/deviceType";

function BackgroundLayer() {
  const bg = getBg();
  if (bg === "galaxy") return <GalaxyBackground />;
  const preset = BACKGROUNDS.find((b) => b.key === bg) || BACKGROUNDS[0];
  return <div className={`fixed inset-0 bg-gradient-to-br ${preset.preview}`} />;
}

const HIST_KEY = "cyberdiscover_history";

function normUrl(u) {
  if (!u) return "";
  if (/^https?:\/\//i.test(u)) return u;
  if (/^[\w-]+(\.[\w-]+)+/.test(u)) return `https://${u}`;
  return `https://www.google.com/search?q=${encodeURIComponent(u)}`;
}

export default function CyberDiscover() {
  const navigate = useNavigate();
  const [profile, setProfile] = useState(null);
  const [menuOpen, setMenuOpen] = useState(false);
  const [tabs, setTabs] = useState(() => getTabs());
  const [activeId, setActiveId] = useState(() => tabs[0]?.id || newTabId());
  const [urlInput, setUrlInput] = useState("");
  const [history, setHistory] = useState([]);
  const [fav, setFav] = useState(false); // is current page favorited
  const [castOpen, setCastOpen] = useState(false);
  const [extModalOpen, setExtModalOpen] = useState(false);
  const [prefs, setPrefs] = useState(() => getPrefs());
  const [shieldBlocked, setShieldBlocked] = useState(() => getBlockedCount());
  const [shieldNote, setShieldNote] = useState("");
  const quickExit = () => window.dispatchEvent(new CustomEvent("cs-quick-exit"));

  // AdShield is a Pro/Ultimate/Business capability — advanced ad & tracker filter.
  const shieldCapable = hasCapability(profile, "adBlock");
  const shieldOn = !!prefs.ad_shield && shieldCapable;

  // active tab → current view (url). null url means the start page.
  const active = tabs.find((t) => t.id === activeId) || tabs[0];
  const view = active?.url ?? null;

  const persistTabs = (next) => { setTabs(next); saveTabs(next); };

  useEffect(() => {
    (async () => {
      try {
        const me = await base44.auth.me();
        const ps = await base44.entities.UserProfile.filter({ email: me.email });
        if (ps.length) setProfile(ps[0]);
      } catch (e) {}
    })();
    try { setHistory(JSON.parse(localStorage.getItem(HIST_KEY) || "[]")); } catch (_) {}
    // Open a url passed from another page (e.g. favorites)
    const openUrl = sessionStorage.getItem("cs_discover_open");
    if (openUrl) { sessionStorage.removeItem("cs_discover_open"); openSite(openUrl, openUrl.replace(/^https?:\/\//, "")); }
    setPrefs(getPrefs());
  }, []);

  const pushHistory = (url, title) => {
    setHistory((prev) => {
      const next = [{ url, title, at: Date.now() }, ...prev.filter((h) => h.url !== url)].slice(0, 20);
      try { localStorage.setItem(HIST_KEY, JSON.stringify(next)); } catch (_) {}
      return next;
    });
  };

  const setActiveUrl = (url, title) => {
    const next = tabs.map((t) => (t.id === activeId ? { ...t, url, title: title || (url ? url.replace(/^https?:\/\//, "") : "Start"), blocked: false } : t));
    persistTabs(next);
    setUrlInput(url || "");
    setFav(url ? isFavorite(url) : false);
  };

  const openSite = (rawUrl, title) => {
    // AdShield & Anti-Tracker: strip tracking params; block known tracker/ad domains.
    let url = rawUrl;
    if (shieldOn) {
      const { url: clean, removed } = sanitizeUrl(rawUrl);
      if (removed > 0) { url = clean; addBlockedCount(removed); setShieldBlocked(getBlockedCount()); }
      if (shouldBlockUrl(clean)) {
        addBlockedCount(1); setShieldBlocked(getBlockedCount());
        setShieldNote(`AdShield zablokował tracker: ${(() => { try { return new URL(clean).hostname; } catch (_) { return clean; } })()}`);
        return;
      }
    }
    setActiveUrl(url, title);
    pushHistory(url, title || url.replace(/^https?:\/\//, ""));
    // Bezpośrednie otwieranie stron wewnątrz CyberDiscover z tarcza ochronną
    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  const goUrl = (e) => {
    e.preventDefault();
    const u = normUrl(urlInput);
    if (!u) return;
    openSite(u, urlInput);
  };

  const backHome = () => { setActiveUrl(null, "CyberDiscovery Browse"); window.scrollTo(0, 0); };

  const newTab = (title = "CyberDiscovery Browse") => {
    const t = { id: newTabId(), url: null, title: title || "CyberDiscovery Browse", blocked: false };
    persistTabs([...tabs, t]);
    setActiveId(t.id);
    setUrlInput("");
  };

  const closeTab = (id) => {
    const idx = tabs.findIndex((t) => t.id === id);
    const next = tabs.filter((t) => t.id !== id);
    let nt = next;
    if (nt.length === 0) nt = [{ id: newTabId(), url: null, title: "CyberDiscovery Browse", blocked: false }];
    persistTabs(nt);
    if (id === activeId) {
      const fallback = nt[Math.min(idx, nt.length - 1)];
      setActiveId(fallback.id);
      setUrlInput(fallback.url ? fallback.url : "");
    }
  };

  const switchTab = (id) => {
    setActiveId(id);
    const t = tabs.find((x) => x.id === id);
    setUrlInput(t?.url || "");
    setFav(t?.url ? isFavorite(t.url) : false);
  };

  const toggleFav = () => {
    if (!view) return;
    const on = toggleFavorite(view, active?.title || view);
    setFav(on);
    window.dispatchEvent(new CustomEvent("cs-favs-changed"));
  };

  const vpnOn = !!profile?.vpn_connected;
  const avOn = (profile?.protection_toggles || "").includes("antivirus");
  const country = profile?.country || "";

  return (
    <div className={`relative min-h-[100dvh] text-slate-100 ${prefs.night_mode ? "cd-night" : ""}`}>
      <BackgroundLayer />
      <BrowserMenu
        open={menuOpen}
        onClose={() => setMenuOpen(false)}
        profile={profile}
        onOpenSettings={() => navigate("/discover/settings")}
        onOpenAbout={() => navigate("/discover/about")}
        onGoHistory={() => navigate("/discover/history")}
        onGoStart={() => backHome()}
      />

      <div className={`relative z-10 mx-auto transition-all duration-300 ${
        view ? "w-full max-w-none px-1 sm:px-3 pt-1 pb-16" : "max-w-4xl px-3 sm:px-4 pt-3 pb-24"
      }`}>
        {/* Top bar */}
        <div className="flex items-center gap-2 mb-3">
          <button
            onClick={() => setMenuOpen(!menuOpen)}
            className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded-xl bg-white/10 border border-white/15 text-slate-200 hover:bg-white/15 transition shrink-0"
            title="Menu CyberDiscover"
          >
            <Menu className="w-5 h-5" />
          </button>
          <div className="flex items-center flex-1 justify-center min-w-0">
            <CyberDiscoverLogo compact={!!view} />
          </div>
          <div className="flex items-center gap-1.5 shrink-0">
            <button
              onClick={() => setExtModalOpen(true)}
              className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded-xl bg-cyan-500/15 border border-cyan-500/30 text-cyan-300 hover:bg-cyan-500/25 transition shadow-sm"
              title="CyberDiscovery Web Extensions"
            >
              <Puzzle className="w-5 h-5" />
            </button>
            <button
              onClick={() => setCastOpen(true)}
              className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded-xl bg-white/10 border border-white/15 text-slate-200 hover:bg-white/15 transition"
              title="Prześlij na ekran"
            >
              <Cast className="w-5 h-5" />
            </button>
          </div>
        </div>

        {/* Tabs strip */}
        {prefs.show_tabs_bar !== false && (
          <BrowserTabs tabs={tabs} activeId={activeId} onSwitch={switchTab} onNew={newTab} onClose={closeTab} />
        )}

        {/* Protection status */}
        <div className="flex items-center justify-center gap-2 flex-wrap mb-3">
          <span className={`text-[11px] px-2.5 py-1 rounded-full border flex items-center gap-1 ${vpnOn ? "bg-emerald-500/10 border-emerald-500/30 text-emerald-300" : "bg-slate-800/40 border-slate-700 text-slate-400"}`}><Wifi className="w-3 h-3" /> VPN {vpnOn ? "Active" : "Off"}</span>
          <span className={`text-[11px] px-2.5 py-1 rounded-full border flex items-center gap-1 ${avOn ? "bg-emerald-500/10 border-emerald-500/30 text-emerald-300" : "bg-slate-800/40 border-slate-700 text-slate-400"}`}><Bug className="w-3 h-3" /> Antivirus {avOn ? "On" : "Off"}</span>
          <span className="text-[11px] px-2.5 py-1 rounded-full border bg-emerald-500/10 border-emerald-500/30 text-emerald-300 flex items-center gap-1"><ShieldCheck className="w-3 h-3" /> Fraud & Scam Shield</span>
          <button onClick={() => setShieldBlocked(getBlockedCount())} title="AdShield — filtr trackerów i ciasteczek śledzących" className="text-[11px] px-2.5 py-1 rounded-full border flex items-center gap-1 bg-violet-500/10 border-violet-500/30 text-violet-300">
            <Shield className="w-3 h-3" /> AdShield · {shieldBlocked} zablokowane
          </button>
          <span className="text-[11px] px-2.5 py-1 rounded-full border bg-blue-500/10 border-blue-500/30 text-blue-300 flex items-center gap-1">
            {getDeviceKind() === "phone" ? <Smartphone className="w-3 h-3" /> : <Monitor className="w-3 h-3" />}
            {getDeviceKind() === "phone" ? "Widok: Telefon" : "Widok: Komputer PC"}
          </span>
          <button
            onClick={() => setExtModalOpen(true)}
            className="text-[11px] px-2.5 py-1 rounded-full border bg-cyan-500/10 border-cyan-500/30 text-cyan-300 flex items-center gap-1 hover:bg-cyan-500/20 transition"
          >
            <Puzzle className="w-3 h-3" /> Web Extensions
          </button>
        </div>

        {shieldNote && (
          <div className="mb-3 rounded-xl bg-violet-500/10 border border-violet-500/30 text-violet-200 text-xs px-3 py-2 flex items-center justify-between gap-2">
            <span className="flex items-center gap-1.5"><Shield className="w-3.5 h-3.5 shrink-0" /> {shieldNote}</span>
            <button onClick={() => setShieldNote("")} className="text-violet-300 hover:text-white"><X className="w-3.5 h-3.5" /></button>
          </div>
        )}

        {/* URL bar on start page */}
        {!view && (
          <form onSubmit={goUrl} className="flex items-center gap-2 rounded-2xl bg-white/10 border border-white/15 focus-within:border-cyan-400/50 pl-3 pr-1.5 py-1.5 mb-4 backdrop-blur">
            <Globe className="w-4 h-4 text-cyan-300 shrink-0" />
            <input value={urlInput} onChange={(e) => setUrlInput(e.target.value)} placeholder="Wpisz adres (np. youtube.com, amazon.com) lub szukaj…" className="flex-1 bg-transparent text-white placeholder-slate-400 text-sm py-2 focus:outline-none" />
            <button type="submit" className="min-h-[36px] px-3 rounded-xl bg-cyan-500 text-slate-950 text-sm font-bold">Idź</button>
          </form>
        )}

        {/* Ad slot — under the URL bar (admin-placed banner by ADS number) */}
        {view && <AdSlot placement="url_bar_under" profile={profile} />}

        {view ? (
          <div className="space-y-4">
            <SecureBrowserView
              url={view}
              title={active?.title || view}
              onNavigate={(u, t) => openSite(u, t)}
              onBackHome={backHome}
              onToggleFav={toggleFav}
              isFav={fav}
              profile={profile}
            />
            {/* Ad slot — footer of reader/browser view */}
            <AdSlot placement="reader_footer" profile={profile} />
          </div>
        ) : (
          <div className="space-y-5">
            {/* Ad slot — top of the start page (admin-placed banner by ADS number) */}
            <AdSlot placement="start_top" profile={profile} />

            <SearchResults onOpen={openSite} />

            <FavoritesBar onOpen={openSite} />

            <div>
              <h2 className="text-xs font-bold text-slate-400 uppercase tracking-wider mb-2 flex items-center gap-1.5"><Shield className="w-3.5 h-3.5 text-cyan-300" /> Popular Sites</h2>
              <SiteTiles onOpen={openSite} />
            </div>

            <div className="grid grid-cols-1 gap-4">
              <WeatherBanner country={country} />
              <CyberSentryWidget profile={profile} />
            </div>

            <NewsCategories country={country} />

            {/* Ad slot — inline within the news strip */}
            <AdSlot placement="news_inline" profile={profile} />

            {/* Ad slot — top of the history widget */}
            <AdSlot placement="history_top" profile={profile} />

            {/* History widget */}
            <div id="cd-history" className="rounded-2xl bg-white/5 border border-white/10 p-4">
              <h3 className="font-semibold text-sm flex items-center gap-2 mb-3 text-white"><HistoryIcon className="w-4 h-4 text-cyan-300" /> Ostatnio przeglądane</h3>
              {history.length === 0 ? (
                <p className="text-xs text-slate-500 text-center py-3">Brak historii — otwórz stronę, aby pojawiła się tutaj.</p>
              ) : (
                <div className="space-y-1.5">
                  {history.slice(0, 6).map((h, i) => (
                    <button key={i} onClick={() => openSite(h.url, h.title)} className="w-full flex items-center gap-2 p-2 rounded-lg hover:bg-slate-950/50 text-left">
                      <img src={`https://www.google.com/s2/favicons?domain=${(() => { try { return new URL(h.url).hostname; } catch (_) { return ""; } })()}&sz=32`} className="w-4 h-4 rounded" alt="" onError={(e) => { e.currentTarget.style.display = "none"; }} />
                      <span className="text-xs text-slate-300 truncate flex-1">{h.title}</span>
                      <X className="w-3 h-3 text-slate-600" onClick={(e) => { e.stopPropagation(); setHistory((p) => { const n = p.filter((_, idx) => idx !== i); localStorage.setItem(HIST_KEY, JSON.stringify(n)); return n; }); }} />
                    </button>
                  ))}
                </div>
              )}
            </div>

            <p className="text-center text-[10px] text-slate-500 pt-2">CyberDiscover — część CyberSentry Mobile/Desktop Security and Service Network · SyncPower Dev & IT Solutions, UK</p>
          </div>
        )}
      </div>

      {/* Quick exit — instantly hides all windows and switches to stealth */}
      <button
        onClick={quickExit}
        title="Szybkie wyjście — ukryj aplikację"
        className="fixed bottom-20 right-4 z-40 min-w-[48px] min-h-[48px] rounded-full bg-red-500/20 border border-red-500/40 text-red-300 flex items-center justify-center backdrop-blur hover:bg-red-500/30 active:scale-95 transition"
      >
        <EyeOff className="w-5 h-5" />
      </button>

      <CastPanel open={castOpen} onClose={() => setCastOpen(false)} currentUrl={view} />
      <CyberExtensionsModal open={extModalOpen} onClose={() => setExtModalOpen(false)} />
    </div>
  );
}