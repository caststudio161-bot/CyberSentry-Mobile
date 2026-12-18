import React, { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import { PhoneCall, Loader2, RefreshCw, Smartphone, ChevronRight, Wifi } from "lucide-react";
import { rpGet, syncEsimsFromPortal } from "@/lib/resellportal";
import { toast } from "@/components/ui/use-toast";

// SyncPower Mobile widget — purchased numbers/eSIMs from the ResellPortal API.
export default function SyncPowerNumbersWidget({ profile }) {
  const [services, setServices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [syncing, setSyncing] = useState(false);

  const load = async () => {
    setLoading(true);
    const r = await rpGet("/services");
    if (r.ok) setServices((r.data?.services || []).filter((s) => (s.type || "").toLowerCase().includes("esim") || s.iccid || s.number));
    setLoading(false);
  };
  useEffect(() => { load(); }, []);

  const sync = async () => {
    if (!profile) { toast({ title: "Profil niedostępny", description: "Zaloguj się, aby zapisać numery.", variant: "destructive" }); return; }
    setSyncing(true);
    const res = await syncEsimsFromPortal(profile);
    setSyncing(false);
    if (res.ok) toast({ title: `Zsynchronizowano ${res.synced} numer(ów)`, description: "Profile eSIM zaktualizowane z ResellPortal." });
    else toast({ title: "Synchronizacja nieudana", description: res.error || "Spróbuj ponownie.", variant: "destructive" });
    load();
  };

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4">
      <div className="flex items-center justify-between mb-3">
        <h3 className="font-semibold flex items-center gap-2 text-sm"><Smartphone className="w-4 h-4 text-cyan-400" /> Numery SyncPower Mobile <span className="text-xs text-slate-500">· ResellPortal</span></h3>
        <button onClick={sync} disabled={syncing} className="min-h-[36px] px-2.5 rounded-lg border border-cyan-500/30 text-cyan-400 text-xs font-bold flex items-center gap-1.5 disabled:opacity-50"><RefreshCw className={`w-3.5 h-3.5 ${syncing ? "animate-spin" : ""}`} /> Sync</button>
      </div>
      {loading ? (
        <Loader2 className="w-5 h-5 animate-spin text-slate-500" />
      ) : services.length === 0 ? (
        <p className="text-sm text-slate-500 py-2">Brak zakupionych numerów. Zamów eSIM w <Link to="/webshop" className="text-cyan-400 underline">WebShop</Link>.</p>
      ) : (
        <div className="space-y-2">
          {services.slice(0, 4).map((s, i) => {
            const iccid = s.iccid || s.code || "—";
            const used = Number(s.data_used || 0), total = Number(s.data_total || 0), pct = total ? Math.min(100, (used / total) * 100) : 0;
            return (
              <div key={s.id || i} className="flex items-center gap-3 p-2.5 rounded-lg bg-slate-950">
                <div className="w-8 h-8 rounded-lg bg-cyan-500/10 border border-cyan-500/30 flex items-center justify-center text-cyan-400 shrink-0"><PhoneCall className="w-4 h-4" /></div>
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-mono text-cyan-400 truncate">{s.number || s.name || "eSIM"}</p>
                  <p className="text-[11px] text-slate-500 font-mono truncate">ICCID: {iccid} · APN syncpower.net</p>
                  {total > 0 && <div className="h-1 rounded-full bg-slate-800 mt-1 overflow-hidden"><div className="h-full bg-emerald-500" style={{ width: `${pct}%` }} /></div>}
                </div>
                <span className="text-[11px] text-emerald-400 flex items-center gap-1 shrink-0"><Wifi className="w-3 h-3" /> {total ? `${used.toFixed(1)}/${total.toFixed(1)}GB` : "Active"}</span>
              </div>
            );
          })}
          <Link to="/telecom" className="flex items-center justify-center gap-1 text-xs text-slate-400 hover:text-cyan-400 pt-1"><span>Zarządzaj w Telecom Center</span><ChevronRight className="w-3.5 h-3.5" /></Link>
        </div>
      )}
    </div>
  );
}