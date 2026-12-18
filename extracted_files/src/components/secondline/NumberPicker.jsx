import React, { useState } from "react";
import { Search, Loader2, Zap, CheckCircle2, XCircle, RefreshCw } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { audioSynth } from "@/lib/audioSynth";

function genCandidates() {
  const arr = [];
  for (let i = 0; i < 5; i++) {
    const r = Math.floor(100000 + Math.random() * 900000);
    arr.push(`+44 732 ${String(r).slice(0, 3)} ${String(r).slice(3)}`);
  }
  return arr;
}

export default function NumberPicker({ onProvision, balance, fee }) {
  const [candidates, setCandidates] = useState(genCandidates());
  const [query, setQuery] = useState("");
  const [checking, setChecking] = useState(null);
  const [results, setResults] = useState({});
  const [provisioning, setProvisioning] = useState(null);
  const [step, setStep] = useState(0);

  const list = query.trim() ? [query.startsWith("+44") ? query : `+44 ${query}`] : candidates;

  const check = async (num) => {
    setChecking(num);
    const parts = num.replace("+44 ", "").trim();
    try {
      const res = await base44.functions.invoke("syncpowerReserveNumbers", { mode: "check", profile_id: "picker", prefix: parts, count: 1, type: "standard" });
      setResults((p) => ({ ...p, [num]: res?.data }));
      audioSynth.playTone(700, "sine", 0.08);
    } catch (e) {}
    setChecking(null);
  };

  const provision = async (num) => {
    if ((balance || 0) < fee) {
      audioSynth.playTone(250, "sawtooth", 0.2);
      return;
    }
    setProvisioning(num);
    setStep(1);
    const parts = num.replace("+44 ", "").trim();
    setTimeout(() => setStep(2), 700);
    setTimeout(() => setStep(3), 1500);
    const created = await onProvision(parts);
    if (created) {
      setStep(4);
      audioSynth.notificationChime();
    } else {
      setStep(0);
    }
    setProvisioning(null);
  };

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5 space-y-4">
      <div className="flex items-center justify-between">
        <h3 className="font-bold flex items-center gap-2"><Search className="w-4 h-4 text-cyan-400" />Panel Rezerwacji Numeru</h3>
        <button onClick={() => { setCandidates(genCandidates()); setResults({}); audioSynth.playTone(600, "sine", 0.06); }} className="min-h-[44px] p-2 rounded-lg bg-slate-800 text-slate-300" aria-label="Odśwież listę">
          <RefreshCw className="w-4 h-4" />
        </button>
      </div>
      <p className="text-xs max-lg:text-sm text-slate-400">Wybierz wirtualny numer drugiej linii. Opłata rejestracyjna: <b className="text-emerald-400">{fee} cr</b> (z kredytu startowego £10). Provisioning u operatora odbywa się automatycznie.</p>
      <input value={query} onChange={(e) => setQuery(e.target.value)} placeholder="Wyszukaj prefiks / ciąg cyfr (np. 732 100)…" className="w-full bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm font-mono focus:border-cyan-500 focus:outline-none" />

      {provisioning && (
        <div className="rounded-xl border border-cyan-500/30 bg-cyan-500/5 p-4 space-y-2 text-sm">
          {["Skanowanie dostępnych dostawców w sieci…", "Negocjacja provisioning-u u operatora…", "Rezerwacja i aktywacja numeru…", "Numer zarejestrowany i gotowy!"][step - 1] && (
            <div className="flex items-center gap-2 text-cyan-300">
              {step < 4 ? <Loader2 className="w-4 h-4 animate-spin" /> : <CheckCircle2 className="w-4 h-4" />}
              <span>{["Skanowanie dostępnych dostawców w sieci…", "Negocjacja provisioning-u u operatora…", "Rezerwacja i aktywacja numeru…", "Numer zarejestrowany i gotowy!"][step - 1]}</span>
            </div>
          )}
        </div>
      )}

      <div className="space-y-2">
        {list.map((num) => {
          const r = results[num];
          return (
            <div key={num} className="flex items-center justify-between p-3 rounded-xl bg-slate-950 border border-slate-800">
              <div className="min-w-0">
                <p className="font-mono text-sm text-white truncate">{num}</p>
                {r && (
                  <p className={`text-xs max-lg:text-sm flex items-center gap-1 mt-0.5 ${r.available ? "text-emerald-400" : "text-amber-400"}`}>
                    {r.available ? <CheckCircle2 className="w-3 h-3" /> : <XCircle className="w-3 h-3" />}
                    {r.available ? "Wolny" : `Zajęty → ${r.alternatives?.[0] || "—"}`}
                  </p>
                )}
              </div>
              <div className="flex gap-1.5 shrink-0">
                <button onClick={() => check(num)} disabled={checking === num} className="min-h-[44px] px-3 py-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-slate-200 text-xs max-lg:text-sm font-semibold flex items-center gap-1">
                  {checking === num ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <Search className="w-3.5 h-3.5" />} Sprawdź
                </button>
                <button onClick={() => provision(num)} disabled={!!provisioning} className="min-h-[44px] px-3 py-1.5 rounded-lg bg-cyan-500 hover:bg-cyan-400 disabled:opacity-50 text-slate-950 text-xs max-lg:text-sm font-bold flex items-center gap-1">
                  <Zap className="w-3.5 h-3.5" /> Rezerwuj
                </button>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}