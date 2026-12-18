import React from "react";
import { Link } from "react-router-dom";
import { Bug, Wifi, Cloud, Signal, Radar, Router, Stethoscope, Monitor, Lock, ShieldCheck, ArrowRight } from "lucide-react";

// Wszystkie funkcje bezpieczeństwa i ochrony danych zebrane w jednym miejscu
// na pulpicie — szybki dostęp zamiast rozbijania po całym menu.
const FEATURES = [
  { to: "/antivirus", label: "Antywirus · Wyciek danych", icon: Bug, desc: "Skan plików, kwarantanna, skan wycieku danych" },
  { to: "/vpn", label: "VPN", icon: Wifi, desc: "Szyfrowany tunel, serwery, kill switch" },
  { to: "/cloud-protection", label: "Cloud Protection", icon: Cloud, desc: "Skan OneDrive / Google Drive 24/7" },
  { to: "/sim-monitor", label: "Monitor SIM", icon: Signal, desc: "Klonowanie, podmiana, przekierowania" },
  { to: "/lost-phone", label: "Zgubiony telefon", icon: Radar, desc: "Lokalizacja, blokada, alarm" },
  { to: "/home-network", label: "Sieć domowa", icon: Router, desc: "Urządzenia LAN, hub WiFi" },
  { to: "/diagnostics", label: "Diagnostyka", icon: Stethoscope, desc: "Sprzęt, sieć, raport PDF" },
  { to: "/remote", label: "Panel Zdalnej Kontroli", icon: Monitor, desc: "Zdalna blokada komputerów" },
  { to: "/protected-lock", label: "Chroniona blokada", icon: Lock, desc: "Dziennik odblokowań, zdjęcia" },
];

export default function SecurityHub() {
  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
      <div className="flex items-center gap-2 mb-4">
        <ShieldCheck className="w-5 h-5 text-cyan-400" />
        <h3 className="font-semibold">Bezpieczeństwo i ochrona danych</h3>
        <span className="ml-auto text-[11px] text-slate-500">{FEATURES.length} modułów</span>
      </div>
      <div className="grid grid-cols-2 lg:grid-cols-3 gap-3">
        {FEATURES.map((f) => {
          const Icon = f.icon;
          return (
            <Link
              key={f.to}
              to={f.to}
              className="group rounded-xl bg-slate-800/30 border border-slate-800 p-3 hover:border-cyan-500/30 transition-all"
            >
              <div className="flex items-center gap-2 mb-1">
                <Icon className="w-4 h-4 text-cyan-400 shrink-0" />
                <span className="text-sm font-semibold leading-tight">{f.label}</span>
                <ArrowRight className="w-3.5 h-3.5 ml-auto text-slate-600 group-hover:text-cyan-400 transition shrink-0" />
              </div>
              <p className="text-xs text-slate-500 leading-snug">{f.desc}</p>
            </Link>
          );
        })}
      </div>
    </div>
  );
}