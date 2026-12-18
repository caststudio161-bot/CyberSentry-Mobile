import React from "react";
import { Link } from "react-router-dom";
import { PhoneCall, Phone, Radio, ShoppingBag, Server, Stethoscope } from "lucide-react";

// Shortcuts to the most important telecom functions.
const SHORTCUTS = [
  { to: "/mobile", icon: PhoneCall, label: "Połączenia i SMS", desc: "Dialer, SMS/2FA, rejestry", color: "text-cyan-400 bg-cyan-500/10 border-cyan-500/20" },
  { to: "/second-line", icon: Phone, label: "Druga linia", desc: "Wirtualny numer prywatny", color: "text-emerald-400 bg-emerald-500/10 border-emerald-500/20" },
  { to: "/telecom", icon: Radio, label: "Telecom Center", desc: "eSIM, SIP/VoIP, numery", color: "text-violet-400 bg-violet-500/10 border-violet-500/20" },
  { to: "/webshop", icon: ShoppingBag, label: "WebShop", desc: "eSIM, VPN, DID, zamówienia", color: "text-amber-400 bg-amber-500/10 border-amber-500/20" },
  { to: "/syncpower", icon: Server, label: "SyncPower", desc: "Pule numerów, delegacje", color: "text-sky-400 bg-sky-500/10 border-sky-500/20" },
  { to: "/diagnostics", icon: Stethoscope, label: "Diagnostyka", desc: "Skan urządzenia, raport", color: "text-rose-400 bg-rose-500/10 border-rose-500/20" },
];

export default function TelecomShortcuts() {
  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4">
      <h3 className="font-semibold text-sm mb-3">Skróty telekomunikacyjne</h3>
      <div className="grid grid-cols-3 gap-2.5">
        {SHORTCUTS.map((s) => (
          <Link
            key={s.to}
            to={s.to}
            className={`flex flex-col items-start gap-2 p-3 rounded-xl border transition-all hover:scale-[1.02] ${s.color}`}
          >
            <s.icon className="w-5 h-5" />
            <div className="min-w-0">
              <p className="text-xs font-semibold text-slate-100 truncate">{s.label}</p>
              <p className="text-[10px] text-slate-400 leading-tight">{s.desc}</p>
            </div>
          </Link>
        ))}
      </div>
    </div>
  );
}