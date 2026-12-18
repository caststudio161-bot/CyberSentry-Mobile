import React, { useState } from "react";
import { Search, Zap, Loader2, CheckCircle2, XCircle } from "lucide-react";
import { Select, SelectTrigger, SelectValue, SelectContent, SelectItem } from "@/components/ui/select";

export default function NumberGenerator({ onReserve }) {
  const [prefix, setPrefix] = useState("7000 000");
  const [count, setCount] = useState(3);
  const [type, setType] = useState("standard");
  const [checking, setChecking] = useState(false);
  const [reserving, setReserving] = useState(false);
  const [result, setResult] = useState(null);

  const check = async () => {
    setChecking(true); setResult(null);
    try {
      const data = await onReserve({ mode: "check", prefix, count, type });
      setResult({ check: data });
    } catch (e) {}
    setChecking(false);
  };

  const reserve = async () => {
    setReserving(true); setResult(null);
    try {
      const data = await onReserve({ mode: "reserve", prefix, count, type });
      if (data?.reservation) {
        setResult({ reserved: data });
        setCount(3);
      } else if (data?.error) {
        setResult({ error: data.error });
      }
    } catch (e) {}
    setReserving(false);
  };

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5 space-y-4">
      <h3 className="font-bold flex items-center gap-2"><Search className="w-4 h-4 text-cyan-400" />Generator & Rezerwacja numerów eSIM</h3>
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
        <div>
          <label className="text-xs max-lg:text-sm text-slate-400 block mb-1.5">Prefiks / baza</label>
          <input value={prefix} onChange={(e) => setPrefix(e.target.value)} placeholder="7000 000" className="w-full bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm font-mono focus:border-cyan-500 focus:outline-none" />
        </div>
        <div>
          <label className="text-xs max-lg:text-sm text-slate-400 block mb-1.5">Liczba końcówek</label>
          <input type="number" min="1" max="10" value={count} onChange={(e) => setCount(Number(e.target.value))} className="w-full bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm focus:border-cyan-500 focus:outline-none" />
        </div>
        <div>
          <label className="text-xs max-lg:text-sm text-slate-400 block mb-1.5">Typ puli</label>
          <Select value={type} onValueChange={(v) => setType(v)}>
            <SelectTrigger className="w-full h-11 bg-slate-950 border-slate-700 text-sm rounded-lg focus:ring-cyan-500">
              <SelectValue placeholder="Typ puli" />
            </SelectTrigger>
            <SelectContent className="bg-slate-950 border-slate-700 text-slate-200 max-h-[60vh]">
              <SelectItem value="standard">Standard eSIM</SelectItem>
              <SelectItem value="premium">Premium (VIP 700 000)</SelectItem>
            </SelectContent>
          </Select>
        </div>
      </div>
      <div className="flex flex-wrap gap-2">
        <button onClick={check} disabled={checking || reserving} className="flex items-center gap-2 px-4 py-2.5 min-h-[44px] rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-200 text-sm font-bold disabled:opacity-60">
          {checking ? <Loader2 className="w-4 h-4 animate-spin" /> : <Search className="w-4 h-4" />} Sprawdź dostępność
        </button>
        <button onClick={reserve} disabled={checking || reserving} className="flex items-center gap-2 px-4 py-2.5 min-h-[44px] rounded-xl bg-cyan-500 hover:bg-cyan-400 text-slate-950 text-sm font-bold disabled:opacity-60">
          {reserving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Zap className="w-4 h-4" />} Zarezerwuj & zainstaluj eSIM
        </button>
      </div>

      {result?.check && (
        <div className={`rounded-xl border p-3 text-sm flex items-center gap-2 ${result.check.available ? "bg-emerald-500/10 border-emerald-500/30 text-emerald-300" : "bg-amber-500/10 border-amber-500/30 text-amber-300"}`}>
          {result.check.available ? <CheckCircle2 className="w-4 h-4 shrink-0" /> : <XCircle className="w-4 h-4 shrink-0" />}
          <span>{result.check.available ? `Dostępny numer startowy: ${result.check.sample}` : `Numer ${result.check.sample} zajęty. Alternatywy: ${result.check.alternatives?.join(", ") || "—"}`}</span>
        </div>
      )}
      {result?.reserved && (
        <div className="rounded-xl border border-emerald-500/30 bg-emerald-500/10 p-3 text-sm text-emerald-300">
          Zarezerwowano <b>{result.reserved.numbers?.length}</b> końcówek eSIM (rezerwacja <span className="font-mono">{String(result.reserved.reservation?.id || "").slice(0, 8)}</span>). Numery pojawią się w Puli Premium poniżej.
        </div>
      )}
      {result?.error && (
        <div className="rounded-xl border border-red-500/30 bg-red-500/10 p-3 text-sm text-red-300">{result.error}</div>
      )}
    </div>
  );
}