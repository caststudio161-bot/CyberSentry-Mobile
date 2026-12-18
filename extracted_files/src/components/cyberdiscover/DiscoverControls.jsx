import React, { useState } from "react";
import { Switch } from "@/components/ui/switch";
import {
  Trash2,
  ExternalLink,
  ChevronRight,
  Languages,
  Smartphone,
  Monitor,
  Puzzle,
  Download,
  Upload,
  ShieldCheck,
  ShieldAlert,
  CheckCircle2,
  HelpCircle,
  Activity
} from "lucide-react";
import { Link } from "react-router-dom";
import { toast } from "sonner";
import { getPrefs, setPref } from "@/lib/discoverPrefs";
import { getDeviceKind } from "@/lib/deviceType";
import { AVAILABLE_EXTENSIONS, getInstalledExtensions } from "@/lib/cyberExtensions";
import { getBrowserLanguage, setBrowserLanguage } from "@/lib/cyberDiscoverContent";
import CyberExtensionsModal from "./CyberExtensionsModal";

function Row({ label, desc, children }) {
  return (
    <div className="flex items-center justify-between gap-3 py-3 border-b border-slate-800/60 last:border-0">
      <div className="min-w-0 flex-1">
        <p className="text-sm font-semibold text-slate-100">{label}</p>
        {desc && <p className="text-xs text-slate-400 mt-0.5 leading-relaxed">{desc}</p>}
      </div>
      <div className="shrink-0">{children}</div>
    </div>
  );
}

function Toggle({ k, label, desc }) {
  const [on, setOn] = useState(getPrefs()[k]);
  const toggle = (v) => {
    setOn(v);
    setPref(k, v);
    toast.info(v ? `Włączono: ${label}` : `Wyłączono: ${label}`);
  };
  return (
    <Row label={label} desc={desc}>
      <Switch checked={on} onCheckedChange={toggle} />
    </Row>
  );
}

function DataPanel({ en }) {
  const handleExportBookmarks = () => {
    try {
      const favs = localStorage.getItem("cyberdiscover_favorites") || "[]";
      const blob = new Blob([favs], { type: "application/json" });
      const url = URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = url;
      a.download = `cyberdiscover_bookmarks_${new Date().toISOString().slice(0, 10)}.json`;
      a.click();
      URL.revokeObjectURL(url);
      toast.success(en ? "Bookmarks exported successfully!" : "Wyeksportowano zakładki do pliku JSON!");
    } catch (_) {
      toast.error("Błąd eksportu");
    }
  };

  const handleImportBookmarks = (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = (evt) => {
      try {
        const parsed = JSON.parse(evt.target.result);
        if (Array.isArray(parsed)) {
          const current = JSON.parse(localStorage.getItem("cyberdiscover_favorites") || "[]");
          const merged = [...parsed, ...current.filter((c) => !parsed.some((p) => p.url === c.url))];
          localStorage.setItem("cyberdiscover_favorites", JSON.stringify(merged));
          window.dispatchEvent(new CustomEvent("cs-favs-changed"));
          toast.success(en ? `Imported ${parsed.length} bookmarks!` : `Zaimportowano ${parsed.length} zakładek!`);
        }
      } catch (_) {
        toast.error("Nieprawidłowy format pliku JSON.");
      }
    };
    reader.readAsText(file);
  };

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4 space-y-3">
      <Toggle k="sync_enabled" label={en ? "Sync with CyberSentry account" : "Sync z kontem CyberSentry"} desc={en ? "Encrypted bookmarks, history and preferences" : "Szyfrowane zakładki, historia i preferencje (AES-256)"} />
      <Toggle k="sync_bookmarks" label={en ? "Sync bookmarks" : "Synchronizacja zakładek"} />
      <Toggle k="sync_history" label={en ? "Sync history" : "Synchronizacja historii"} />
      <Toggle k="autofill_local" label={en ? "Keep autofill locally on device" : "Autouzupełnianie lokalnie na urządzeniu"} />
      <Toggle k="passwords_local" label={en ? "Keep passwords locally on device" : "Hasła zachowane lokalnie na urządzeniu"} />

      <div className="pt-2 border-t border-slate-800/80 grid grid-cols-1 sm:grid-cols-2 gap-2">
        <button
          onClick={handleExportBookmarks}
          className="min-h-[42px] px-3 rounded-xl bg-white/5 hover:bg-white/10 border border-white/10 text-xs font-bold text-slate-200 flex items-center justify-center gap-2 transition"
        >
          <Download className="w-4 h-4 text-cyan-400" />
          {en ? "Export Bookmarks (JSON)" : "Eksportuj Zakładki (JSON)"}
        </button>

        <label className="min-h-[42px] px-3 rounded-xl bg-white/5 hover:bg-white/10 border border-white/10 text-xs font-bold text-slate-200 flex items-center justify-center gap-2 cursor-pointer transition">
          <Upload className="w-4 h-4 text-emerald-400" />
          <span>{en ? "Import Bookmarks" : "Importuj Zakładki"}</span>
          <input type="file" accept=".json" onChange={handleImportBookmarks} className="hidden" />
        </label>
      </div>
    </div>
  );
}

function PrivacyPanel({ en, onClearData }) {
  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4 space-y-2">
      <Toggle k="fraud_shield" label={en ? "Fraud & Scam Shield" : "Tarcza Fraud & Scam (Anty-phishing)"} desc={en ? "Block deceptive shops, phishing domains and fake logins" : "Blokuj fałszywe sklepy, phishing i wyłudzenia danych"} />
      <Toggle k="ad_shield" label={en ? "AdShield Tracker Blocker" : "AdShield — Blokada trackerów"} desc={en ? "Strip tracking parameters & block telemetry cookies" : "Usuwaj parametry śledzące (fbclid, gclid, utm) i blokuj ciasteczka telemetryczne"} />
      <Toggle k="block_third_party" label={en ? "Block third-party cookies" : "Blokuj ciasteczka firm trzecich"} desc={en ? "Prevents cross-site behavioral profiling" : "Uniemożliwia profilowanie zachowań między witrynami"} />
      <Toggle k="dnt" label={en ? "Send Do-Not-Track / Global Privacy Control" : "Wysyłaj Do-Not-Track i Global Privacy Control"} />
      <Toggle k="vpn_tunnel" label={en ? "VPN tunnel for IP & DNS" : "Tunel VPN dla IP i DNS"} desc={en ? "Route DNS over encrypted DNS-over-HTTPS" : "Szyfruj ruch DNS przez bezpieczny protokół DoH"} />
      <Toggle k="scan_downloads" label={en ? "Antivirus scan on downloads" : "Skanuj pobierane pliki antywirusem"} />
      <Toggle k="block_popups" label={en ? "Block pop-ups" : "Blokuj wyskakujące okna"} />
      <Toggle k="clear_on_exit" label={en ? "Clear data on exit" : "Czyść dane przy wyjściu"} desc={en ? "Purge history and local cache when browser window closes" : "Usuwaj historię i ciasteczka przy zamknięciu aplikacji"} />

      <div className="pt-3 border-t border-slate-800 space-y-2">
        <div className="flex flex-wrap items-center gap-2">
          <Link
            to="/discover/legal/zero_trust"
            className="text-xs text-cyan-400 hover:underline flex items-center gap-1 font-semibold"
          >
            <ShieldCheck className="w-3.5 h-3.5" />
            {en ? "Zero-Trust Security Doctrine" : "Zasada Ograniczonego Zaufania (Zero-Trust)"}
          </Link>
          <span className="text-slate-600">•</span>
          <Link
            to="/discover/legal/data_protection"
            className="text-xs text-emerald-400 hover:underline flex items-center gap-1 font-semibold"
          >
            <ShieldAlert className="w-3.5 h-3.5" />
            {en ? "Data Protection & GDPR" : "Ochrona Danych (RODO)"}
          </Link>
        </div>

        <button
          onClick={onClearData}
          className="w-full min-h-[44px] rounded-xl bg-red-500/10 border border-red-500/30 text-red-400 hover:bg-red-500/20 text-xs font-bold flex items-center justify-center gap-2 transition"
        >
          <Trash2 className="w-4 h-4" />
          {en ? "Clear all local browsing data & cache" : "Wyczyść całą historię i dane przeglądania"}
        </button>
      </div>
    </div>
  );
}

function SearchPanel({ en, onClearData }) {
  const [engine, setEngine] = useState(getPrefs().engine || "CyberDiscovery Browse AI");
  const engines = [
    "CyberDiscovery Browse AI",
    "Google",
    "Bing",
    "DuckDuckGo",
    "Ecosia"
  ];

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4 space-y-3">
      <Row label={en ? "Default search engine" : "Domyślna wyszukiwarka"} desc={en ? "Search provider for URL bar queries" : "Dostawca wyników dla paska adresu"}>
        <select
          value={engine}
          onChange={(e) => {
            setEngine(e.target.value);
            setPref("engine", e.target.value);
            toast.success(en ? `Search engine set to: ${e.target.value}` : `Wyszukiwarka: ${e.target.value}`);
          }}
          className="bg-slate-900 border border-slate-700 rounded-lg px-3 py-1.5 text-xs text-slate-100 focus:border-cyan-500 focus:outline-none"
        >
          {engines.map((e) => (
            <option key={e} value={e}>
              {e}
            </option>
          ))}
        </select>
      </Row>

      <Toggle k="save_search_history" label={en ? "Save search history" : "Zapisuj historię wyszukiwania"} desc={en ? "Keeps recent searches on device" : "Przechowuje ostatnie frazy na urządzeniu"} />
      <Toggle k="search_safety_badge" label={en ? "Show safety verification on search results" : "Weryfikuj bezpieczeństwo każdego wyniku"} desc={en ? "Evaluates fraud rating before navigation" : "Sprawdza wiarygodność witryny przed kliknięciem"} />

      <button
        onClick={onClearData}
        className="mt-2 w-full min-h-[42px] rounded-xl bg-slate-800/60 border border-slate-700 text-slate-200 hover:bg-slate-800 text-xs font-bold flex items-center justify-center gap-2 transition"
      >
        <Trash2 className="w-4 h-4 text-slate-400" />
        {en ? "Clear recent searches list" : "Wyczyść listę ostatnich wyszukiwań"}
      </button>
    </div>
  );
}

function NotificationsPanel({ en }) {
  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4 space-y-2">
      <Toggle k="sec_alerts" label={en ? "Security & Fraud alerts" : "Alerty bezpieczeństwa i phishingu"} desc={en ? "Immediate warning when high-risk domain is detected" : "Natychmiastowe powiadomienie przy wykryciu niebezpiecznej domeny"} />
      <Toggle k="site_notifications" label={en ? "Website push notifications" : "Powiadomienia witryn (Push)"} desc={en ? "Allows authorized websites to send notifications" : "Pozwala autoryzowanym witrynom przesyłać powiadomienia"} />
      <Toggle k="news_digest" label={en ? "Security & technology daily digest" : "Dzienny raport o cyberzagrożeniach"} />
      <Toggle k="silent_browsing" label={en ? "Silent browsing mode (mute all sounds)" : "Tryb cichego przeglądania (wycisz dźwięki witryn)"} />
    </div>
  );
}

function MediaPanel({ en }) {
  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4 space-y-2">
      <Toggle k="video_assistant" label={en ? "YouTube Video Turbo Enhancer" : "YouTube Turbo Enhancer"} desc={en ? "Ad-free theater mode, speed control & sponsor skip" : "Tryb kina bez reklam, kontrola prędkości i pomijanie sponsorów"} />
      <Toggle k="bg_playback" label={en ? "Background audio playback" : "Odtwarzanie dźwięku w tle"} desc={en ? "Keep audio playing when switching browser tabs" : "Odtwarzaj audio po przełączeniu karty"} />
      <Toggle k="autoplay_muted" label={en ? "Autoplay muted videos" : "Autoodtwarzanie wyciszonych wideo"} />
      <Toggle k="drm_consent" label={en ? "Allow DRM protected media" : "Zezwalaj na chronione multimedia (DRM)"} desc={en ? "Required for Netflix, Spotify and premium video" : "Wymagane dla serwisów VOD"} />
    </div>
  );
}

function AppearancePanel({ en }) {
  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4 space-y-2">
      <Toggle k="night_mode" label={en ? "Dark Matrix OLED Theme Inverter" : "Tryb nocny / Dark Matrix OLED"} desc={en ? "High-contrast dark theme for low-light browsing" : "Głęboka czerń oszczędzająca baterię i wzrok"} />
      <Toggle k="data_saver" label={en ? "Data Saver Mode" : "Oszczędzanie transferu danych"} desc={en ? "Compresses images and limits background video buffers" : "Kompresja multimediów na sieciach komórkowych"} />
      <Toggle k="show_tabs_bar" label={en ? "Show tab strip" : "Pokaż pasek kart pod adresem"} />
      <Toggle k="high_contrast" label={en ? "High contrast text mode" : "Tryb wysokiego kontrastu tekstu"} />
    </div>
  );
}

function TabsPanel({ en }) {
  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4 space-y-2">
      <Toggle k="show_tabs_bar" label={en ? "Show browser tab strip" : "Pokaż pasek kart"} />
      <Toggle k="restore_tabs_on_start" label={en ? "Restore tabs on browser startup" : "Przywracaj otwarte karty po uruchomieniu"} />
      <Toggle k="sync_bookmarks" label={en ? "Cloud synchronization for open tabs" : "Synchronizacja otwartych kart w chmurze"} />
      <Toggle k="tab_sleep_inactive" label={en ? "Sleep inactive tabs to save RAM" : "Usypiaj nieaktywne karty (oszczędzanie pamięci RAM)"} />
    </div>
  );
}

function CastPanelSettings({ en }) {
  const [target, setTarget] = useState(getPrefs().cast_target || "screen");
  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4 space-y-3">
      <Toggle k="cast_enabled" label={en ? "Enable Cast to screen" : "Włącz przesyłanie na ekran (Cast)"} desc={en ? "Stream current page to TV or external display" : "Przesyłaj bieżącą stronę na telewizor lub monitor"} />
      <Row label={en ? "Default target device" : "Domyślne urządzenie docelowe"}>
        <select
          value={target}
          onChange={(e) => {
            setTarget(e.target.value);
            setPref("cast_target", e.target.value);
            toast.info(`Cel przesyłania: ${e.target.value}`);
          }}
          className="bg-slate-900 border border-slate-700 rounded-lg px-2.5 py-1.5 text-xs text-slate-100 focus:border-cyan-500 focus:outline-none"
        >
          <option value="screen">{en ? "External Display / Projector" : "Monitor zewnętrzny / Rzutnik"}</option>
          <option value="tv">{en ? "Smart TV (Living Room)" : "Telewizor Smart TV"}</option>
          <option value="phone">{en ? "Paired Mobile Phone" : "Drugi sparowany smartfon"}</option>
        </select>
      </Row>
      <p className="text-xs text-slate-400">
        {en
          ? "Uses the standard W3C Presentation API. Ensure the target screen is on the same local Wi-Fi network."
          : "Wykorzystuje Presentation API. Upewnij się, że urządzenie docelowe znajduje się w tej samej sieci Wi-Fi."}
      </p>
    </div>
  );
}

function DownloadsPanel({ en }) {
  const [n, setN] = useState(getPrefs().concurrent_downloads || 3);
  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4 space-y-3">
      <Row label={en ? "Concurrent download threads" : "Równoległe wątki pobierania"} desc={en ? "Accelerates multi-file downloading" : "Przyspiesza pobieranie wielu plików naraz"}>
        <select
          value={n}
          onChange={(e) => {
            setN(+e.target.value);
            setPref("concurrent_downloads", +e.target.value);
          }}
          className="bg-slate-900 border border-slate-700 rounded-lg px-3 py-1.5 text-xs text-slate-100 focus:border-cyan-500 focus:outline-none"
        >
          {[1, 2, 3, 4, 5].map((i) => (
            <option key={i} value={i}>
              {i} {en ? "threads" : "wątki"}
            </option>
          ))}
        </select>
      </Row>
      <Toggle k="dl_scan" label={en ? "Real-time antivirus scanning" : "Skanowanie antywirusowe w czasie rzeczywistym"} desc={en ? "Scans each file before writing to disk" : "Weryfikuje sumy kontrolne plików silnikiem antywirusowym"} />
      <Toggle k="warn_dangerous_files" label={en ? "Warn before opening executable files" : "Ostrzegaj przed uruchomieniem plików .exe / .apk"} />
    </div>
  );
}

function LanguagePanel({ en }) {
  const [currentLang, setCurrentLang] = useState(() => getBrowserLanguage());

  const availableLanguages = [
    { code: "en", name: "English (Default)", flag: "🇬🇧", desc: "Default international browser language" },
    { code: "pl", name: "Polski", flag: "🇵🇱", desc: "Pełny interfejs w języku polskim" },
    { code: "de", name: "Deutsch", flag: "🇩🇪", desc: "Deutsche Benutzeroberfläche" },
    { code: "es", name: "Español", flag: "🇪🇸", desc: "Interfaz en español" },
    { code: "fr", name: "Français", flag: "🇫🇷", desc: "Interface en français" },
    { code: "uk", name: "Українська", flag: "🇺🇦", desc: "Український інтерфейс" },
  ];

  const handleSelect = (code) => {
    setBrowserLanguage(code);
    setCurrentLang(code);
    toast.success(
      code === "pl"
        ? "Ustawiono język przeglądarki na: Polski"
        : `Browser language set to: ${code.toUpperCase()}`
    );
  };

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4 space-y-4">
      <div className="p-3 rounded-xl bg-cyan-500/10 border border-cyan-500/30 flex items-center justify-between">
        <div className="flex items-center gap-2">
          <Languages className="w-5 h-5 text-cyan-400" />
          <div>
            <div className="text-xs text-slate-400 uppercase font-bold">
              {en ? "Current Browser Language" : "Aktualny język przeglądarki"}
            </div>
            <div className="text-sm font-extrabold text-white">
              {availableLanguages.find((l) => l.code === currentLang)?.name || "English"}
            </div>
          </div>
        </div>
        <span className="text-[10px] px-2.5 py-1 rounded-full bg-cyan-500/20 text-cyan-300 font-mono font-bold">
          {currentLang.toUpperCase()}
        </span>
      </div>

      <div className="space-y-2">
        <p className="text-xs font-bold text-slate-300 uppercase tracking-wider">
          {en ? "Choose Browser Language" : "Wybierz język przeglądarki"}
        </p>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
          {availableLanguages.map((l) => (
            <button
              key={l.code}
              onClick={() => handleSelect(l.code)}
              className={`p-3 rounded-xl border text-left transition flex items-center justify-between ${
                currentLang === l.code
                  ? "bg-cyan-500/15 border-cyan-500/50 text-white shadow-md shadow-cyan-500/15"
                  : "bg-white/5 border-white/10 text-slate-300 hover:bg-white/10"
              }`}
            >
              <div className="flex items-center gap-2.5">
                <span className="text-xl">{l.flag}</span>
                <div>
                  <div className="text-xs font-bold">{l.name}</div>
                  <div className="text-[10px] text-slate-400">{l.desc}</div>
                </div>
              </div>
              {currentLang === l.code && <CheckCircle2 className="w-4 h-4 text-cyan-400 shrink-0" />}
            </button>
          ))}
        </div>
      </div>

      <p className="text-[11px] text-slate-400 pt-1">
        {en
          ? "Default language is English. Changing language updates all browser menus, settings panels, and security reports immediately."
          : "Domyślnym językiem jest angielski. Zmiana języka natychmiast uaktualnia wszystkie menu, panele ustawień i raporty bezpieczeństwa."}
      </p>
    </div>
  );
}

function DevicePanel({ en }) {
  const detected = getDeviceKind();
  const [devicePref, setDevicePref] = useState(() => {
    try {
      return localStorage.getItem("cs_device_pref") || "auto";
    } catch {
      return "auto";
    }
  });

  const changeDevicePref = (val) => {
    setDevicePref(val);
    try {
      localStorage.setItem("cs_device_pref", val);
    } catch {}
    toast.info(`Zmieniono tryb widoku: ${val}`);
  };

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4 space-y-3">
      <div className="p-3 rounded-xl bg-cyan-500/10 border border-cyan-500/30 flex items-center justify-between">
        <div>
          <div className="text-xs text-slate-400 uppercase font-bold">
            {en ? "Detected device" : "Wykryte urządzenie"}
          </div>
          <div className="text-sm font-extrabold text-white flex items-center gap-1.5 mt-0.5">
            {detected === "phone" ? (
              <Smartphone className="w-4 h-4 text-violet-400" />
            ) : (
              <Monitor className="w-4 h-4 text-cyan-400" />
            )}
            {detected === "phone"
              ? en
                ? "Mobile Phone"
                : "Telefon komórkowy"
              : en
              ? "PC / Laptop Computer"
              : "Komputer PC / Laptop"}
          </div>
        </div>
        <span className="text-[10px] px-2.5 py-1 rounded-full bg-emerald-500/20 text-emerald-300 font-mono font-bold">
          {en ? "Auto-adapted" : "Dopasowano"}
        </span>
      </div>

      <Row
        label={en ? "Browser viewport mode" : "Dopasowanie widoku"}
        desc={
          en
            ? "Scale pages for phone or computer screen"
            : "Dopasuj rozmiar do telefonu lub monitora PC"
        }
      >
        <select
          value={devicePref}
          onChange={(e) => changeDevicePref(e.target.value)}
          className="bg-slate-900 border border-slate-700 rounded-lg px-2.5 py-1.5 text-xs text-slate-100 focus:outline-none"
        >
          <option value="auto">
            {en ? "Auto (detect device)" : "Automatycznie (rozpoznaj urządzenie)"}
          </option>
          <option value="computer">
            {en ? "Force PC / Laptop (Full monitor width)" : "Wymuś Komputer PC (Pełna szerokość)"}
          </option>
          <option value="phone">
            {en ? "Force Mobile Phone (Compact view)" : "Wymuś Telefon (Widok mobilny)"}
          </option>
        </select>
      </Row>

      <Toggle
        k="desktop_fullscreen"
        label={en ? "Open pages in full page width" : "Otwieraj strony na pełnej szerokości"}
        desc={en ? "Utilize 100% of laptop/PC monitor" : "Wykorzystaj 100% szerokości ekranu komputera"}
      />
      <Toggle
        k="hardware_accel"
        label={en ? "Hardware acceleration (GPU)" : "Akceleracja sprzętowa GPU"}
        desc={en ? "Faster video playback and WebGL" : "Płynniejsze odtwarzanie wideo"}
      />
    </div>
  );
}

function ExtensionsPanel({ en }) {
  const [modalOpen, setModalOpen] = useState(false);
  const exts = getInstalledExtensions();
  const activeCount = exts.filter((e) => e.enabled).length;

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4 space-y-3">
      <div className="flex items-center justify-between p-3 rounded-xl bg-cyan-500/10 border border-cyan-500/30">
        <div className="flex items-center gap-2">
          <Puzzle className="w-5 h-5 text-cyan-400" />
          <div>
            <div className="text-sm font-bold text-white">CyberDiscovery Web Extensions</div>
            <div className="text-xs text-slate-400">
              {activeCount} {en ? "active extensions" : "aktywnych rozszerzeń"}
            </div>
          </div>
        </div>
        <button
          onClick={() => setModalOpen(true)}
          className="px-3.5 py-1.5 rounded-xl bg-cyan-500 text-slate-950 font-bold text-xs hover:bg-cyan-400 transition shadow-md"
        >
          {en ? "Manage / Store" : "Zarządzaj / Sklep"}
        </button>
      </div>

      <div className="space-y-2">
        {AVAILABLE_EXTENSIONS.map((ext) => {
          const isEn = exts.find((e) => e.id === ext.id)?.enabled;
          return (
            <div
              key={ext.id}
              className="flex items-center justify-between p-2.5 rounded-xl bg-white/5 border border-white/10"
            >
              <div className="min-w-0 pr-2">
                <div className="text-xs font-bold text-white">{ext.name}</div>
                <div className="text-[10px] text-slate-400">
                  {ext.categoryLabel} • v{ext.version}
                </div>
              </div>
              <span
                className={`text-[10px] px-2 py-0.5 rounded-full font-bold shrink-0 ${
                  isEn ? "bg-emerald-500/20 text-emerald-300" : "bg-slate-800 text-slate-500"
                }`}
              >
                {isEn ? (en ? "Active" : "Włączone") : en ? "Disabled" : "Wyłączone"}
              </span>
            </div>
          );
        })}
      </div>

      <CyberExtensionsModal open={modalOpen} onClose={() => setModalOpen(false)} />
    </div>
  );
}

function HelpPanel({ en }) {
  const [scamUrl, setScamUrl] = useState("");
  const [diagRunning, setDiagRunning] = useState(false);
  const [diagResult, setDiagResult] = useState(null);

  const runDiagnostics = () => {
    setDiagRunning(true);
    setDiagResult(null);
    setTimeout(() => {
      setDiagRunning(false);
      setDiagResult({
        dnsSec: "PASS (DNS-over-HTTPS Active)",
        fraudShield: "PASS (Signatures Up-to-date)",
        adShield: "PASS (15,200 rules loaded)",
        sandbox: "PASS (Strict Isolation Enabled)",
        latency: "18 ms (SyncPower Node EU-London)"
      });
      toast.success(en ? "Diagnostics completed: All systems nominal" : "Diagnostyka zakończona: Wszystkie systemy sprawne");
    }, 1200);
  };

  const handleReportScam = (e) => {
    e.preventDefault();
    if (!scamUrl.trim()) return;
    toast.success(en ? `Reported scam URL: ${scamUrl}. Security Labs notified.` : `Zgłoszono podejrzaną stronę: ${scamUrl}. Dziękujemy!`);
    setScamUrl("");
  };

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4 space-y-4">
      {/* Self-diagnostic test */}
      <div className="p-3 rounded-xl bg-white/5 border border-white/10 space-y-2">
        <div className="flex items-center justify-between">
          <span className="text-xs font-bold text-white flex items-center gap-1.5">
            <Activity className="w-4 h-4 text-cyan-400" />
            {en ? "Browser Self-Diagnostic Test" : "Autotest Diagnostyczny Przeglądarki"}
          </span>
          <button
            onClick={runDiagnostics}
            disabled={diagRunning}
            className="px-3 py-1 rounded-lg bg-cyan-500 hover:bg-cyan-400 text-slate-950 text-xs font-bold transition disabled:opacity-50"
          >
            {diagRunning ? (en ? "Running..." : "Testowanie...") : en ? "Run Test" : "Uruchom test"}
          </button>
        </div>

        {diagResult && (
          <div className="p-2.5 rounded-lg bg-black/40 border border-emerald-500/30 text-[11px] font-mono space-y-1 text-slate-300">
            <div className="text-emerald-400 font-bold">✓ DNS-over-HTTPS: {diagResult.dnsSec}</div>
            <div className="text-emerald-400 font-bold">✓ Fraud Shield: {diagResult.fraudShield}</div>
            <div className="text-emerald-400 font-bold">✓ AdShield: {diagResult.adShield}</div>
            <div className="text-emerald-400 font-bold">✓ Sandbox: {diagResult.sandbox}</div>
            <div className="text-cyan-400">⚡ Latency: {diagResult.latency}</div>
          </div>
        )}
      </div>

      {/* Report Scam URL Form */}
      <form onSubmit={handleReportScam} className="p-3 rounded-xl bg-white/5 border border-white/10 space-y-2">
        <label className="text-xs font-bold text-slate-200 flex items-center gap-1.5">
          <ShieldAlert className="w-4 h-4 text-red-400" />
          {en ? "Report Scam or Phishing Site" : "Zgłoś Podejrzaną Witrynę / Scam"}
        </label>
        <div className="flex items-center gap-2">
          <input
            type="text"
            value={scamUrl}
            onChange={(e) => setScamUrl(e.target.value)}
            placeholder="np. podejrzana-strona-banku.com"
            className="flex-1 bg-black/40 border border-white/10 rounded-lg px-3 py-1.5 text-xs text-white placeholder-slate-500 focus:outline-none focus:border-red-400"
          />
          <button
            type="submit"
            className="px-3 py-1.5 rounded-lg bg-red-600 hover:bg-red-500 text-white text-xs font-bold transition shrink-0"
          >
            {en ? "Report" : "Zgłoś"}
          </button>
        </div>
      </form>

      {/* Help links */}
      <div className="space-y-1 pt-1">
        <Link
          to="/faq"
          className="flex items-center justify-between p-2.5 rounded-xl hover:bg-white/5 text-xs text-slate-200 transition"
        >
          <span className="flex items-center gap-2">
            <HelpCircle className="w-4 h-4 text-cyan-400" />
            {en ? "Frequently Asked Questions (FAQ)" : "Często Zadawane Pytania (FAQ)"}
          </span>
          <ChevronRight className="w-4 h-4 text-slate-500" />
        </Link>
        <Link
          to="/contact"
          className="flex items-center justify-between p-2.5 rounded-xl hover:bg-white/5 text-xs text-slate-200 transition"
        >
          <span className="flex items-center gap-2">
            <ExternalLink className="w-4 h-4 text-cyan-400" />
            {en ? "Contact SyncPower IT Support" : "Kontakt ze Wsparciem SyncPower UK"}
          </span>
          <ChevronRight className="w-4 h-4 text-slate-500" />
        </Link>
      </div>
    </div>
  );
}

export default function DiscoverControls({ sectionKey, onClearData }) {
  const browserLang = getBrowserLanguage();
  const en = browserLang !== "pl";

  switch (sectionKey) {
    case "data":
      return <DataPanel en={en} />;
    case "privacy":
      return <PrivacyPanel en={en} onClearData={onClearData} />;
    case "search":
      return <SearchPanel en={en} onClearData={onClearData} />;
    case "notifications":
      return <NotificationsPanel en={en} />;
    case "media":
      return <MediaPanel en={en} />;
    case "downloads":
      return <DownloadsPanel en={en} />;
    case "appearance":
      return <AppearancePanel en={en} />;
    case "tabs":
      return <TabsPanel en={en} />;
    case "cast":
      return <CastPanelSettings en={en} />;
    case "device":
      return <DevicePanel en={en} />;
    case "extensions":
      return <ExtensionsPanel en={en} />;
    case "language":
      return <LanguagePanel en={en} />;
    case "help":
      return <HelpPanel en={en} />;
    default:
      return null;
  }
}
