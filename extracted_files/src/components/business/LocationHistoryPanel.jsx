import React, { useEffect, useState } from "react";
import { base44 } from "@/api/base44Client";
import { MapPin, Smartphone } from "lucide-react";

export default function LocationHistoryPanel({ devices }) {
  const [pings, setPings] = useState([]);
  const [sel, setSel] = useState(null);

  useEffect(() => {
    (async () => {
      try {
        const all = await base44.entities.LocationPing.list("-created_date", 100);
        setPings(all || []);
      } catch (e) {}
    })();
  }, []);

  const shown = sel ? pings.filter((p) => p.member_id === sel) : pings;

  return (
    <div className="max-w-5xl space-y-4">
      <div>
        <h1 className="text-xl font-bold text-white">Location History</h1>
        <p className="text-xs text-slate-400 mt-0.5">GPS pings recorded for devices on this account.</p>
      </div>

      <div className="flex flex-wrap gap-2">
        <button onClick={() => setSel(null)} className={`text-xs px-3 py-1.5 rounded-lg border ${!sel ? "bg-cyan-500/15 border-cyan-400 text-cyan-300" : "bg-slate-800 border-slate-700 text-slate-300"}`}>All</button>
        {devices.map((d) => (
          <button key={d.id} onClick={() => setSel(d.id)} className={`text-xs px-3 py-1.5 rounded-lg border ${sel === d.id ? "bg-cyan-500/15 border-cyan-400 text-cyan-300" : "bg-slate-800 border-slate-700 text-slate-300"}`}>{d.device_name}</button>
        ))}
      </div>

      <div className="bg-[#0d1424] border border-slate-800 rounded-xl divide-y divide-slate-800">
        {shown.map((p) => {
          const dev = devices.find((d) => d.id === p.member_id);
          return (
            <div key={p.id} className="flex items-center gap-3 px-4 py-3">
              <MapPin className="w-4 h-4 text-cyan-400 shrink-0" />
              <div className="flex-1 min-w-0">
                <div className="text-sm text-white">{dev?.device_name || "Unknown device"}</div>
                <div className="text-xs text-slate-400 font-mono">{p.lat?.toFixed(5)}, {p.lng?.toFixed(5)} · ±{Math.round(p.accuracy || 0)}m</div>
              </div>
              <div className="text-right">
                <div className="text-xs text-slate-300">{Math.round(p.battery || 0)}%</div>
                <div className="text-[10px] text-slate-500 font-mono">{new Date(p.created_date).toLocaleString("en-GB", { day: "2-digit", month: "2-digit", hour: "2-digit", minute: "2-digit" })}</div>
              </div>
            </div>
          );
        })}
        {shown.length === 0 && <div className="px-4 py-10 text-center text-slate-500 text-sm"><Smartphone className="w-7 h-7 mx-auto mb-2 text-slate-600" />No location pings recorded.</div>}
      </div>
    </div>
  );
}