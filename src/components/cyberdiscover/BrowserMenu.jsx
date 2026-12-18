import React, { useState, useEffect } from "react";
import { Link, useNavigate } from "react-router-dom";
import {
  X,
  Sparkles,
  Bookmark,
  Download,
  History,
  RefreshCw,
  CreditCard,
  Moon,
  ShieldOff,
  Wifi,
  ShieldCheck,
  Settings as SettingsIcon,
  Power,
  Cast,
  Puzzle,
  Smartphone,
  FileText,
  Lock,
  ShieldAlert,
  Languages
} from "lucide-react";
import { toast } from "sonner";
import { getPrefs, setPref } from "@/lib/discoverPrefs";
import { getInstalledExtensions } from "@/lib/cyberExtensions";
import { getBrowserLanguage, setBrowserLanguage, discoverContent } from "@/lib/cyberDiscoverContent";
import CyberExtensionsModal from "./CyberExtensionsModal";
import CyberDiscoverLogo from "./CyberDiscoverLogo";

export default function BrowserMenu({
  open,
  onClose,
  profile,
  onOpenSettings,
  onOpenAbout,
  onGoHistory,
  onGoStart
}) {
  const navigate = useNavigate();
  const [browserLang, setBrowserLang] = useState(() => getBrowserLanguage());
  const [toggles, setToggles] = useState(() => getPrefs());
  const [extModalOpen, setExtModalOpen] = useState(false);
  const [installedExts, setInstalledExts] = useState(() => getInstalledExtensions());

  useEffect(() => {
    const handler = (e) => {
      setBrowserLang(e.detail || getBrowserLanguage());
    };
    window.addEventListener("cs_browser_lang_changed", handler);
    return () => window.removeEventListener("cs_browser_lang_changed", handler);
  }, []);

  useEffect(() => {
    const handleExtChange = (e) => {
      setInstalledExts(e.detail || getInstalledExtensions());
    };
    window.addEventListener("cyber_extensions_changed", handleExtChange);
    return () => window.removeEventListener("cyber_extensions_changed", handleExtChange);
  }, []);

  const content = discoverContent(browserLang);
  const en = browserLang !== "pl";

  const name = profile ? `${profile.first_name || ""} ${profile.last_name || ""}`.trim() : (en ? "User Profile" : "Konto użytkownika");
  const email = profile?.email || "";
  const initials = (profile?.first_name?.[0] || "C") + (profile?.last_name?.[0] || "S");
  const vpnOn = !!profile?.vpn_connected;

  const setToggle = (k, v, label) => {
    const updated = setPref(k, v);
    setToggles(updated);
    toast.info(
      v
        ? `${en ? "Enabled" : "Włączono"}: ${label}`
        : `${en ? "Disabled" : "Wyłączono"}: ${label}`
    );
  };

  const activeExtCount = installedExts.filter((e) => e.enabled).length;

  const quickToggles = [
    {
      label: "VPN",
      icon: Wifi,
      on: vpnOn,
      onClick: () => {
        onClose?.();
        navigate("/vpn");
      }
    },
    {
      label: en ? "AdShield" : "AdShield",
      icon: ShieldOff,
      on: toggles.ad_shield,
      onClick: () => setToggle("ad_shield", !toggles.ad_shield, "AdShield Tracker Blocker")
    },
    {
      label: en ? "Fraud Shield" : "Tarcza Fraud",
      icon: ShieldCheck,
      on: toggles.fraud_shield,
      onClick: () => setToggle("fraud_shield", !toggles.fraud_shield, en ? "Fraud & Scam Shield" : "Tarcza Anty-Fraud")
    },
    {
      label: en ? "Night Mode" : "Tryb nocny",
      icon: Moon,
      on: toggles.night_mode,
      onClick: () => setToggle("night_mode", !toggles.night_mode, en ? "OLED Night Mode" : "Tryb nocny")
    },
  ];

  const quickNav = [
    { label: en ? "AI Search" : "Szukaj AI", icon: Sparkles, action: onGoStart },
    { label: en ? "Bookmarks" : "Ulubione", icon: Bookmark, to: "/discover/bookmarks" },
    { label: en ? "Downloads" : "Pobrane", icon: Download, to: "/discover/downloads" },
    { label: en ? "History" : "Historia", icon: History, action: onGoHistory },
    { label: en ? "Extensions" : "Rozszerzenia", icon: Puzzle, action: () => setExtModalOpen(true), badge: activeExtCount },
    { label: en ? "Cast Screen" : "Prześlij", icon: Cast, to: "/discover/settings/cast" },
    { label: en ? "Device Mode" : "Tryb ekranu", icon: Smartphone, to: "/discover/settings/device" },
    { label: "eSIM", icon: CreditCard, to: "/telecom" },
    { label: en ? "Settings" : "Ustawienia", icon: SettingsIcon, action: () => { onOpenSettings?.(); onClose(); } },
  ];

  const handleLangSwitch = (langCode) => {
    setBrowserLanguage(langCode);
    setBrowserLang(langCode);
    toast.success(langCode === "pl" ? "Zmieniono język na Polski" : "Language set to English");
  };

  return (
    <div className={`fixed inset-0 z-[70] ${open ? "" : "pointer-events-none"}`}>
      {/* Backdrop */}
      <div
        className={`absolute inset-0 bg-black/70 backdrop-blur-sm transition-opacity duration-300 ${
          open ? "opacity-100" : "opacity-0"
        }`}
        onClick={onClose}
      />

      <aside
        className={`absolute right-0 top-0 h-full w-[90%] max-w-md bg-[#080d19] border-l border-cyan-500/30 shadow-2xl transition-transform duration-300 flex flex-col ${
          open ? "translate-x-0" : "translate-x-full"
        }`}
      >
        {/* Header with user status */}
        <div className="p-4 border-b border-white/10 bg-[#0c1426] shrink-0">
          <div className="flex items-center justify-between mb-3">
            <button
              onClick={onClose}
              className="min-w-[40px] min-h-[40px] flex items-center justify-center rounded-xl text-slate-300 hover:text-white hover:bg-white/10 transition"
              title="Zamknij menu"
            >
              <X className="w-5 h-5" />
            </button>
            <div className="flex items-center gap-1.5">
              <button
                onClick={() => handleLangSwitch(browserLang === "en" ? "pl" : "en")}
                className="px-2.5 py-1.5 rounded-xl bg-white/5 border border-white/10 hover:border-cyan-400/40 text-xs font-bold text-cyan-300 flex items-center gap-1 transition"
                title="Zmień język / Switch Language"
              >
                <Languages className="w-3.5 h-3.5" />
                <span>{browserLang.toUpperCase()}</span>
              </button>
              <Link
                to="/settings"
                onClick={onClose}
                className="min-w-[40px] min-h-[40px] flex items-center justify-center rounded-xl text-slate-300 hover:text-white hover:bg-white/10 transition"
                title="Ustawienia konta"
              >
                <SettingsIcon className="w-5 h-5" />
              </Link>
              <Link
                to="/login"
                onClick={onClose}
                className="min-w-[40px] min-h-[40px] flex items-center justify-center rounded-xl text-slate-300 hover:text-white hover:bg-white/10 transition"
                title="Wyloguj"
              >
                <Power className="w-5 h-5" />
              </Link>
            </div>
          </div>

          <div className="flex items-center gap-3">
            <div className="w-12 h-12 rounded-2xl bg-gradient-to-br from-cyan-400 via-sky-500 to-emerald-500 flex items-center justify-center font-black text-white text-base shadow-lg shadow-cyan-500/20">
              {initials}
            </div>
            <div className="min-w-0 flex-1">
              <p className="font-extrabold text-sm text-white truncate">{name}</p>
              <p className="text-xs text-slate-400 truncate">{email || "CyberSentry Network Account"}</p>
            </div>
          </div>

          <div className="mt-3 flex items-center justify-between px-3 py-2 rounded-xl bg-emerald-500/10 border border-emerald-500/30 text-emerald-300 text-xs font-semibold">
            <span className="flex items-center gap-1.5">
              <RefreshCw className="w-3.5 h-3.5 text-emerald-400" />
              {en ? "Cloud Sync Active" : "Synchronizacja aktywna"}
            </span>
            <span className="text-[10px] uppercase font-mono px-2 py-0.5 rounded-full bg-emerald-500/20 text-emerald-300">
              AES-256
            </span>
          </div>
        </div>

        {/* Quick Toggles */}
        <div className="grid grid-cols-4 gap-2 p-3 border-b border-white/10 bg-[#090f1d] shrink-0">
          {quickToggles.map((q) => {
            const Icon = q.icon;
            return (
              <button
                key={q.label}
                onClick={q.onClick}
                className="flex flex-col items-center gap-1.5 p-2 rounded-xl hover:bg-white/5 transition"
              >
                <span
                  className={`w-9 h-9 rounded-xl flex items-center justify-center transition shadow-md ${
                    q.on
                      ? "bg-cyan-500 text-slate-950 font-bold shadow-cyan-500/25"
                      : "bg-slate-800/80 text-slate-400 border border-slate-700/60"
                  }`}
                >
                  <Icon className="w-4 h-4" />
                </span>
                <span className="text-[10px] text-slate-300 font-medium text-center leading-tight">
                  {q.label}
                </span>
              </button>
            );
          })}
        </div>

        {/* Quick Actions Grid */}
        <div className="grid grid-cols-3 gap-2 p-3 border-b border-white/10 bg-[#080d19] shrink-0">
          {quickNav.map((q) => {
            const Icon = q.icon;
            const inner = (
              <div className="relative flex flex-col items-center gap-1 p-2.5 rounded-xl bg-white/5 hover:bg-white/10 border border-white/10 min-h-[66px] justify-center transition group">
                {q.badge != null && q.badge > 0 && (
                  <span className="absolute top-1 right-1 px-1.5 py-0.2 rounded-full bg-cyan-400 text-slate-950 font-black text-[9px]">
                    {q.badge}
                  </span>
                )}
                <Icon className="w-4 h-4 text-cyan-400 group-hover:scale-110 transition-transform" />
                <span className="text-[10px] text-slate-200 text-center font-medium leading-tight truncate w-full">
                  {q.label}
                </span>
              </div>
            );
            return q.to ? (
              <Link key={q.label} to={q.to} onClick={onClose}>
                {inner}
              </Link>
            ) : (
              <button
                key={q.label}
                onClick={() => {
                  q.action?.();
                }}
              >
                {inner}
              </button>
            );
          })}
        </div>

        {/* Scrollable Settings & Legal Sections */}
        <div className="flex-1 overflow-y-auto p-3 space-y-1">
          <div className="text-[10px] font-bold text-slate-400 uppercase tracking-wider px-2 py-1">
            {en ? "Browser Configuration" : "Konfiguracja Przeglądarki"}
          </div>

          <MenuRow
            icon={Puzzle}
            title="CyberDiscovery Web Extensions"
            subtitle={`${activeExtCount} ${en ? "active extensions" : "aktywnych rozszerzeń"}`}
            onClick={() => setExtModalOpen(true)}
          />
          <MenuRow
            icon={Smartphone}
            title={en ? "Device & Viewport Mode" : "Dopasowanie do urządzenia"}
            subtitle={en ? "Phone vs PC/Laptop adaptation" : "Widok Telefon vs Komputer PC"}
            onClick={() => {
              navigate("/discover/settings/device");
              onClose();
            }}
          />
          <MenuRow
            icon={ShieldCheck}
            title={en ? "Privacy & Security Shield" : "Prywatność i Tarcza Ochronna"}
            subtitle={en ? "Fraud shield, cookies, anti-tracker" : "Tarcza fraud, ciasteczka, anty-tracker"}
            onClick={() => {
              navigate("/discover/settings/privacy");
              onClose();
            }}
          />
          <MenuRow
            icon={SettingsIcon}
            title={en ? "All Browser Settings" : "Wszystkie Ustawienia Przeglądarki"}
            subtitle={en ? "Full customization panel" : "Kompletny panel konfiguracyjny"}
            onClick={() => {
              onOpenSettings?.();
              onClose();
            }}
          />

          <div className="pt-2 text-[10px] font-bold text-slate-400 uppercase tracking-wider px-2 py-1">
            {en ? "Legal, Regulations & Zero-Trust" : "Prawo, Regulaminy i Zero-Trust"}
          </div>

          <MenuRow
            icon={FileText}
            title={en ? "Terms & Conditions" : "Warunki Korzystania (Terms)"}
            subtitle={en ? "Official terms of service" : "Regulamin świadczenia usług"}
            onClick={() => {
              navigate("/discover/legal/terms");
              onClose();
            }}
          />
          <MenuRow
            icon={Lock}
            title={en ? "Privacy Policy" : "Polityka Prywatności"}
            subtitle={en ? "Zero tracking & cookie transparency" : "Brak śledzenia i ochrona prywatności"}
            onClick={() => {
              navigate("/discover/legal/privacy");
              onClose();
            }}
          />
          <MenuRow
            icon={FileText}
            title={en ? "Rules & Regulations" : "Zasady i Regulamin Użytkowania"}
            subtitle={en ? "Acceptable use and network ethics" : "Standardy etyczne i bezpieczeństwo"}
            onClick={() => {
              navigate("/discover/legal/rules");
              onClose();
            }}
          />
          <MenuRow
            icon={ShieldAlert}
            title={en ? "Data Protection & GDPR" : "Ochrona Danych Osobowych (RODO / GDPR)"}
            subtitle={en ? "UK DPA & European GDPR compliance" : "Zgodność z dyrektywami unijnymi i UK"}
            onClick={() => {
              navigate("/discover/legal/data_protection");
              onClose();
            }}
          />
          <MenuRow
            icon={ShieldCheck}
            title={en ? "Limited Trust & Zero-Trust Policy" : "Zasada Ograniczonego Zaufania (Zero-Trust)"}
            subtitle={en ? "Never trust, always verify doctrine" : "Ciągła weryfikacja i kwarantanna"}
            onClick={() => {
              navigate("/discover/legal/zero_trust");
              onClose();
            }}
          />
          <MenuRow
            icon={Sparkles}
            title={en ? "About CyberDiscovery" : "O CyberDiscovery Browse"}
            subtitle={en ? "Version, licences, install ID" : "Wersja, licencje, ID instalacji"}
            onClick={() => {
              onOpenAbout?.();
              onClose();
            }}
          />
        </div>

        {/* BOTTOM CENTER LOGO & COPYRIGHT */}
        <div className="p-3 border-t border-white/10 bg-[#050810] text-center shrink-0 flex flex-col items-center justify-center">
          <CyberDiscoverLogo compact={false} size="sm" showTagline={true} />
          <p className="text-[10px] text-slate-400 font-mono leading-relaxed pt-1">
            Copyright 2024-2026 CyberSentry by SyncPower Dev&amp;IT Solutions All Rights Reserved
          </p>
        </div>
      </aside>

      <CyberExtensionsModal open={extModalOpen} onClose={() => setExtModalOpen(false)} />
    </div>
  );
}

function MenuRow({ icon: Icon, title, subtitle, onClick }) {
  return (
    <button
      onClick={onClick}
      className="w-full flex items-center gap-3 p-2.5 rounded-xl hover:bg-white/5 text-left transition group border border-transparent hover:border-white/10"
    >
      <div className="w-8 h-8 rounded-xl bg-cyan-500/10 border border-cyan-500/20 flex items-center justify-center shrink-0 group-hover:bg-cyan-500/20 transition">
        <Icon className="w-4 h-4 text-cyan-400" />
      </div>
      <div className="min-w-0 flex-1">
        <p className="text-xs font-bold text-slate-200 group-hover:text-cyan-300 transition truncate">
          {title}
        </p>
        <p className="text-[11px] text-slate-400 truncate">{subtitle}</p>
      </div>
    </button>
  );
}
