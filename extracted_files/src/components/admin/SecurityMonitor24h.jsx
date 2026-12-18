import React, { useState } from "react";
import { Shield, ShieldAlert, ShieldCheck, AlertTriangle, Ban, RefreshCw, CheckCircle2 } from "lucide-react";
import { toast } from "sonner";

export default function SecurityMonitor24h({ alarmEvents = [], devices = [] }) {
  const [autoBlockActive, setAutoBlockActive] = useState(true);
  const [blockedIPs, setBlockedIPs] = useState([
    "185.220.101.5 (Tor Exit Node)",
    "45.154.255.88 (Known Scanner)",
    "194.26.29.112 (BruteForce Bot)"
  ]);

  const blockNewIP = () => {
    const ip = prompt("Wpisz adres IP do zablokowania:");
    if (ip) {
      setBlockedIPs(prev => [...prev, `${ip} (Ręczna blokada Admina)`]);
      toast.success(`Zablokowano adres IP: ${ip}`);
    }
  };

  return (
    <div className="space-y-6">
      <div className="p-6 rounded-2xl bg-slate-900/60 border border-slate-800 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
        <div>
          <h2 className="text-lg font-bold text-white flex items-center gap-2">
            <ShieldAlert className="w-5 h-5 text-red-400" /> Monitor Bezpieczeństwa 24h & Zapora Zagrożeń
          </h2>
          <p className="text-xs text-slate-400 mt-1">Bieżący monitoring incydentów, próby naruszeń, automatyczne blokowanie złośliwych adresów i urządzeń.</p>
        </div>
        <div className="flex items-center gap-3">
          <label className="flex items-center gap-2 cursor-pointer bg-slate-950 px-4 py-2 rounded-xl border border-slate-800">
            <input
              type="checkbox"
              checked={autoBlockActive}
              onChange={(e) => {
                setAutoBlockActive(e.target.checked);
                toast.info(e.target.checked ? "Automatyczna blokada zagrożeń 24h aktywna" : "Wyłączono auto-blokadę");
              }}
              className="rounded bg-slate-900 border-slate-700 text-cyan-500"
            />
            <span className="text-xs font-semibold text-slate-200">Auto-Zapora 24h</span>
          </label>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div className="p-4 rounded-2xl bg-slate-900/40 border border-slate-800">
          <div className="w-9 h-9 rounded-xl bg-emerald-500/10 text-emerald-400 flex items-center justify-center mb-2">
            <ShieldCheck className="w-5 h-5" />
          </div>
          <p className="text-xs text-slate-400">Status Zapory</p>
          <p className="text-xl font-bold text-white mt-0.5">Aktywna (Level 4)</p>
        </div>

        <div className="p-4 rounded-2xl bg-slate-900/40 border border-slate-800">
          <div className="w-9 h-9 rounded-xl bg-red-500/10 text-red-400 flex items-center justify-center mb-2">
            <Ban className="w-5 h-5" />
          </div>
          <p className="text-xs text-slate-400">Zablokowane IP / Węzły</p>
          <p className="text-xl font-bold text-white mt-0.5">{blockedIPs.length} adresów</p>
        </div>

        <div className="p-4 rounded-2xl bg-slate-900/40 border border-slate-800">
          <div className="w-9 h-9 rounded-xl bg-amber-500/10 text-amber-400 flex items-center justify-center mb-2">
            <AlertTriangle className="w-5 h-5" />
          </div>
          <p className="text-xs text-slate-400">Zdarzenia (Ostatnie 24h)</p>
          <p className="text-xl font-bold text-white mt-0.5">{alarmEvents.length} zdarzeń</p>
        </div>
      </div>

      {/* Blocked IPs management */}
      <div className="p-6 rounded-2xl bg-slate-900/40 border border-slate-800 space-y-4">
        <div className="flex items-center justify-between">
          <h3 className="text-sm font-bold text-white flex items-center gap-2">
            <Ban className="w-4 h-4 text-red-400" /> Lista Aktywnych Blokad IP
          </h3>
          <button onClick={blockNewIP} className="px-3 py-1.5 rounded-xl bg-red-500/15 border border-red-500/30 text-red-300 text-xs font-semibold hover:bg-red-500/25">
            + Zablokuj nowy adres IP
          </button>
        </div>
        <div className="space-y-2">
          {blockedIPs.map((ip, idx) => (
            <div key={idx} className="flex items-center justify-between p-3 rounded-xl bg-black/40 border border-slate-800 text-xs font-mono">
              <span className="text-red-300">{ip}</span>
              <button
                onClick={() => {
                  setBlockedIPs(prev => prev.filter((_, i) => i !== idx));
                  toast.success("Odblokowano adres IP");
                }}
                className="text-slate-400 hover:text-white"
              >
                Odblokuj
              </button>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
