import React, { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import { ShieldAlert, Lock, Unlock, KeyRound, Bug, Globe, Smartphone, MapPin, AppWindow, AlertTriangle } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { useLanguage } from "@/lib/LanguageContext";

// PIN-locked dashboard card: shows quarantined files and the full details of
// each threat (IP, device name, location, program). Everything is hidden behind
// a mosaic blur until the user taps "Unlock more" and enters the app PIN.
export default function QuarantineVault({ profile, devices }) {
  const { t } = useLanguage();
  const [unlocked, setUnlocked] = useState(false);
  const [showPin, setShowPin] = useState(false);
  const [pin, setPin] = useState("");
  const [error, setError] = useState(false);
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);

  const loadQuarantine = async () => {
    if (!profile?.id) return;
    try {
      const q = await base44.entities.Quarantine.filter({ profile_id: profile.id }, "-created_date", 50);
      setItems(q);
    } catch (_) {}
    setLoading(false);
  };

  useEffect(() => { loadQuarantine(); }, [profile?.id]);

  const hasPin = !!profile?.security_pin;
  const requestUnlock = () => { if (hasPin) setShowPin(true); else setUnlocked(true); };
  const submitPin = () => {
    if (pin && pin === profile?.security_pin) {
      setUnlocked(true); setShowPin(false); setPin(""); setError(false);
    } else setError(true);
  };

  const mosaic = unlocked ? "" : "blur-[7px] select-none pointer-events-none";
  const deviceName = devices?.[0]?.device_name || "—";

  const parseDetail = (d) => {
    if (!d) return {};
    try { const o = JSON.parse(d); if (o && typeof o === "object") return o; } catch {}
    return { note: d };
  };

  const sevBadge = (s) => ({
    low: "bg-emerald-500/10 text-emerald-400 border-emerald-500/20",
    medium: "bg-amber-500/10 text-amber-400 border-amber-500/20",
    high: "bg-red-500/10 text-red-400 border-red-500/20",
  }[s] || "bg-amber-500/10 text-amber-400 border-amber-500/20");

  const statusBadge = (s) => ({
    quarantined: "bg-slate-500/10 text-slate-300 border-slate-500/20",
    restored: "bg-cyan-500/10 text-cyan-400 border-cyan-500/20",
    deleted: "bg-red-500/10 text-red-400 border-red-500/20",
  }[s] || "bg-slate-500/10 text-slate-300 border-slate-500/20");

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
      <div className="flex items-center justify-between flex-wrap gap-2 mb-4">
        <h3 className="font-semibold flex items-center gap-2"><ShieldAlert className="w-5 h-5 text-red-400" /> Kwarantanna plików · szczegóły zagrożeń</h3>
        <button
          onClick={unlocked ? () => setUnlocked(false) : requestUnlock}
          className={`min-h-[40px] px-3 rounded-lg text-xs font-bold flex items-center gap-1.5 border transition-all ${
            unlocked ? "bg-cyan-500/10 text-cyan-400 border-cyan-500/30" : "bg-slate-800/60 text-slate-300 border-slate-700 hover:border-cyan-500/40"
          }`}
        >
          {unlocked ? <Unlock className="w-3.5 h-3.5" /> : <Lock className="w-3.5 h-3.5" />}
          {unlocked ? "Zablokuj" : "Unlock more"}
        </button>
      </div>

      <div className={mosaic}>
        {loading ? (
          <p className="text-sm text-slate-500 text-center py-4">Wczytywanie kwarantanny…</p>
        ) : items.length === 0 ? (
          <p className="text-sm text-slate-500 text-center py-4">Brak plików w kwarantannie.</p>
        ) : (
          <div className="space-y-3">
            {items.slice(0, 5).map((it) => {
              const d = parseDetail(it.detail);
              const ip = it.item_type === "ip" ? it.name : (d.ip || d.ip_address || "—");
              const location = d.location || d.city || d.country || (d.note ? "—" : "—");
              const program = d.program || d.app || d.file || (it.item_type === "threat" ? it.name : "—");
              return (
                <div key={it.id} className="rounded-xl bg-slate-800/30 border border-slate-800 p-4">
                  <div className="flex items-center gap-2 flex-wrap mb-3">
                    <Bug className="w-4 h-4 text-red-400 shrink-0" />
                    <span className="text-sm font-mono text-slate-200 truncate">{it.name}</span>
                    {it.threat_type && <span className="text-[10px] text-slate-400 truncate">{it.threat_type}</span>}
                    <span className={`text-[10px] px-2 py-0.5 rounded-full border ${sevBadge(it.severity)}`}>{(it.severity || "medium").toUpperCase()}</span>
                    <span className={`ml-auto text-[10px] px-2 py-0.5 rounded-full border ${statusBadge(it.status)}`}>{it.status || "quarantined"}</span>
                  </div>
                  <div className="grid grid-cols-2 gap-2">
                    <DetailRow icon={Globe} label="IP" value={ip} mono />
                    <DetailRow icon={Smartphone} label="Urządzenie" value={deviceName} />
                    <DetailRow icon={MapPin} label="Lokalizacja" value={location} />
                    <DetailRow icon={AppWindow} label="Program" value={program} />
                  </div>
                  {d.note && d.note !== location && <p className="text-[11px] text-slate-500 mt-2 break-words">{d.note}</p>}
                  {it.source && <p className="text-[11px] text-slate-600 mt-1">Źródło: {it.source}</p>}
                </div>
              );
            })}
          </div>
        )}
      </div>

      {items.length > 5 && (
        <Link to="/antivirus" className="mt-3 inline-flex items-center gap-1 text-xs font-bold text-cyan-400 hover:text-cyan-300">{t("seeMore")} →</Link>
      )}

      {!unlocked && (
        <p className="text-xs text-slate-500 mt-3 text-center flex items-center justify-center gap-1.5">
          <AlertTriangle className="w-3.5 h-3.5 text-amber-400" />
          Dane ukryte mozaiką — kliknij "Unlock more" i wpisz PIN aplikacji.
        </p>
      )}

      {showPin && (
        <div className="fixed inset-0 bg-black/80 z-[60] flex items-center justify-center p-4" onClick={() => setShowPin(false)}>
          <div className="bg-[#0a0f1c] border border-slate-800 rounded-2xl p-6 max-w-sm w-full" onClick={(e) => e.stopPropagation()}>
            <div className="text-center mb-4">
              <KeyRound className="w-10 h-10 text-cyan-400 mx-auto mb-2" />
              <h3 className="font-bold text-lg">PIN aplikacji</h3>
              <p className="text-xs text-slate-500 mt-1">Wpisz PIN, aby odsłonić szczegóły zagrożeń.</p>
            </div>
            <input
              type="password"
              value={pin}
              onChange={(e) => { setPin(e.target.value); setError(false); }}
              onKeyDown={(e) => e.key === "Enter" && submitPin()}
              placeholder="••••"
              className={`w-full bg-slate-900 border rounded-lg px-4 py-3 text-center text-lg font-mono tracking-widest focus:outline-none transition-colors ${error ? "border-red-500" : "border-slate-700 focus:border-cyan-500"}`}
              autoFocus
            />
            {error && <p className="text-red-400 text-xs mt-2 text-center">Nieprawidłowy PIN.</p>}
            <div className="flex gap-3 mt-4">
              <button onClick={() => setShowPin(false)} className="flex-1 py-2.5 rounded-lg border border-slate-700 text-slate-400 text-sm hover:bg-slate-800">Anuluj</button>
              <button onClick={submitPin} className="flex-1 py-2.5 rounded-lg bg-cyan-500 text-white text-sm font-medium hover:bg-cyan-400">Odblokuj</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function DetailRow({ icon: Icon, label, value, mono }) {
  return (
    <div className="rounded-lg bg-slate-950/50 border border-slate-800 px-2.5 py-1.5 min-w-0">
      <p className="text-[10px] text-slate-500 flex items-center gap-1"><Icon className="w-3 h-3" /> {label}</p>
      <p className={`text-xs text-slate-200 mt-0.5 truncate ${mono ? "font-mono" : ""}`}>{value || "—"}</p>
    </div>
  );
}