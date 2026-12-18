import React, { useEffect, useState } from "react";
import { base44 } from "@/api/base44Client";
import { Clock, Smartphone, Monitor } from "lucide-react";

export default function UsageHistoryPanel({ members, devices, scans }) {
  const [samples, setSamples] = useState([]);
  useEffect(() => {
    (async () => {
      try { const s = await base44.entities.UsageSample.list("-created_date", 100); setSamples(s || []); } catch (e) {}
    })();
  }, []);

  return (
    <div className="max-w-5xl space-y-4">
      <div>
        <h1 className="text-xl font-bold text-white">Usage & Device History</h1>
        <p className="text-xs text-slate-400 mt-0.5">Screen time, usage samples, and device scan history.</p>
      </div>

      <div className="grid md:grid-cols-2 gap-4">
        <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
          <h3 className="text-xs font-bold text-slate-300 mb-3 flex items-center gap-2"><Clock className="w-4 h-4 text-emerald-400" /> Screen Time (today)</h3>
          <div className="space-y-2">
            {members.map((m) => {
              const limit = m.daily_limit_min || 120;
              const used = m.screen_time_today_min || 0;
              const pct = Math.min(100, (used / limit) * 100);
              return (
                <div key={m.id}>
                  <div className="flex justify-between text-xs mb-1"><span className="text-slate-300">{m.name}</span><span className="text-slate-400">{used}/{limit}m</span></div>
                  <div className="h-1.5 bg-slate-800 rounded-full overflow-hidden"><div className={`h-full ${pct >= 100 ? "bg-red-500" : pct > 70 ? "bg-amber-500" : "bg-emerald-500"}`} style={{ width: `${pct}%` }} /></div>
                </div>
              );
            })}
            {members.length === 0 && <p className="text-xs text-slate-500">No members.</p>}
          </div>
        </div>

        <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
          <h3 className="text-xs font-bold text-slate-300 mb-3 flex items-center gap-2"><Smartphone className="w-4 h-4 text-cyan-400" /> Usage Samples</h3>
          <div className="space-y-2">
            {samples.slice(0, 8).map((s) => {
              const m = members.find((x) => x.id === s.member_id);
              return (
                <div key={s.id} className="flex items-center justify-between text-xs">
                  <span className="text-slate-300">{m?.name || "unknown"}</span>
                  <span className="text-slate-400">{s.minutes}m · {new Date(s.recorded_at || s.created_date).toLocaleString("en-GB", { day: "2-digit", month: "2-digit", hour: "2-digit", minute: "2-digit" })}</span>
                </div>
              );
            })}
            {samples.length === 0 && <p className="text-xs text-slate-500">No samples recorded.</p>}
          </div>
        </div>
      </div>

      <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
        <h3 className="text-xs font-bold text-slate-300 mb-3 flex items-center gap-2"><Monitor className="w-4 h-4 text-cyan-400" /> Device Scan History</h3>
        <div className="space-y-2">
          {scans.slice(0, 10).map((s) => (
            <div key={s.id} className="flex items-center justify-between text-xs py-1.5 border-b border-slate-800/60 last:border-0">
              <span className="text-slate-300 capitalize">{s.scan_type} · {s.status}</span>
              <span className={`font-mono ${s.status === "threats_found" ? "text-red-400" : "text-emerald-400"}`}>{s.threats_found} threats</span>
              <span className="text-slate-500 font-mono text-[10px]">{new Date(s.scan_date || s.created_date).toLocaleString("en-GB", { day: "2-digit", month: "2-digit", hour: "2-digit", minute: "2-digit" })}</span>
            </div>
          ))}
          {scans.length === 0 && <p className="text-xs text-slate-500">No scans recorded.</p>}
        </div>
      </div>
    </div>
  );
}