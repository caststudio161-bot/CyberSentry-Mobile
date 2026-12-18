import React, { useState, useEffect } from "react";
import { Wifi, PhoneCall, Activity, Wallet } from "lucide-react";

export default function NetworkStatusBar({ profile, balance, activeNumber, secondLine }) {
  const [metrics, setMetrics] = useState({ ping: 0, jitter: 0, signal: 0 });

  useEffect(() => {
    const update = () =>
      setMetrics({
        ping: Math.floor(20 + Math.random() * 60),
        jitter: Math.floor(5 + Math.random() * 25),
        signal: Math.floor(55 + Math.random() * 45),
      });
    update();
    const t = setInterval(update, 4000);
    return () => clearInterval(t);
  }, []);

  const online = !!activeNumber;
  const connType = secondLine ? "VoIP · WebRTC" : "VoIP · eSIM";
  const signalBars = metrics.signal > 85 ? 4 : metrics.signal > 65 ? 3 : metrics.signal > 40 ? 2 : 1;

  return (
    <div className="rounded-2xl bg-gradient-to-r from-slate-900 to-slate-950 border border-slate-800 p-4">
      <div className="flex items-center justify-between mb-3">
        <div className="flex items-center gap-2">
          <span className={`w-2.5 h-2.5 rounded-full ${online ? "bg-emerald-400 animate-pulse" : "bg-slate-600"}`} />
          <span className="text-sm font-bold">{online ? "SyncPower Mobile — Registered" : "SyncPower Mobile — Offline"}</span>
        </div>
        <div className="flex items-end gap-1" aria-hidden>
          {[1, 2, 3, 4].map((b) => (
            <span key={b} className={`w-1 rounded-sm ${b <= signalBars ? "bg-cyan-400" : "bg-slate-700"}`} style={{ height: 6 + b * 3 }} />
          ))}
        </div>
      </div>
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-xs">
        <Metric icon={Wifi} label="Typ" value={online ? connType : "—"} />
        <Metric icon={PhoneCall} label="Numer (E.164)" value={activeNumber || "—"} mono />
        <Metric icon={Activity} label="PING / Jitter" value={online ? `${metrics.ping}ms / ${metrics.jitter}ms` : "—"} />
        <Metric icon={Wallet} label="Bilans" value={`${balance} cr`} valueClass="text-emerald-400 font-bold" />
      </div>
      <p className="text-sm text-slate-500 mt-2">Darmowy kredyt startowy £10 (WELCOME_BONUS_10_GBP) wlicczony w bilans.</p>
    </div>
  );
}

function Metric({ icon: Icon, label, value, mono, valueClass }) {
  return (
    <div className="flex items-center gap-2 min-w-0">
      <Icon className="w-3.5 h-3.5 text-cyan-400 shrink-0" />
      <div className="min-w-0">
        <p className="text-sm text-slate-500 uppercase tracking-wide">{label}</p>
        <p className={`text-sm font-semibold truncate ${mono ? "font-mono" : ""} ${valueClass || ""}`}>{value}</p>
      </div>
    </div>
  );
}