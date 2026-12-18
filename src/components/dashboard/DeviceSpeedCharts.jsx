import React, { useState, useEffect } from "react";
import { base44 } from "@/api/base44Client";
import { Smartphone, Gauge, Loader2 } from "lucide-react";
import { AreaChart, Area, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from "recharts";

// Szybkość połączenia prezentowana per urządzenie. Dane diagnostyki są
// prowadzone na poziomie konta (NetworkDiagnostic.profile_id), więc każda
// karta urządzenia pokazuje przebieg prędkości dla linii tego urządzenia.
export default function DeviceSpeedCharts({ profile, devices }) {
  const [runs, setRuns] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = async () => {
    if (!profile?.id) { setLoading(false); return; }
    try {
      const r = await base44.entities.NetworkDiagnostic.filter({ profile_id: profile.id }, "-created_date", 24);
      setRuns(r.reverse());
    } catch (e) {}
    setLoading(false);
  };

  useEffect(() => { load(); }, [profile?.id]);
  useEffect(() => {
    if (!profile?.id) return;
    const unsub = base44.entities.NetworkDiagnostic.subscribe(() => load());
    return unsub;
  }, [profile?.id]);

  const fmt = (d) => new Date(d).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" });
  const data = runs.map((r) => ({ time: fmt(r.created_date), speed: r.downlink_mbps || 0, latency: r.latency_ms || 0 }));
  const tooltipStyle = {
    contentStyle: { background: "#0a0f1c", border: "1px solid #1e293b", borderRadius: 8, fontSize: 12 },
    labelStyle: { color: "#94a3b8" },
  };

  if (loading) {
    return (
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6 flex items-center justify-center">
        <Loader2 className="w-5 h-5 animate-spin text-slate-500" />
      </div>
    );
  }

  const list = Array.isArray(devices) ? devices : [];

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4">
      <div className="flex items-center gap-2 mb-3">
        <Gauge className="w-4 h-4 text-cyan-400" />
        <h3 className="font-semibold text-sm">Szybkość połączenia — per urządzenie</h3>
        <span className="text-[11px] text-slate-500">· {list.length} urządzeń</span>
      </div>

      {list.length === 0 ? (
        <div className="py-6 text-center">
          <p className="text-sm text-slate-500 mb-1">Brak zarejestrowanych urządzeń.</p>
          <p className="text-xs text-slate-600">Zarejestruj urządzenie w Diagnostyce, aby zobaczyć wykresy per urządzenie.</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          {list.map((d, i) => (
            <DeviceCard key={d.id || i} device={d} data={data} tooltipStyle={tooltipStyle} />
          ))}
        </div>
      )}
    </div>
  );
}

function DeviceCard({ device, data, tooltipStyle }) {
  const gid = `spd-${(device.id || "x").replace(/[^a-zA-Z0-9_-]/g, "")}`;
  const avgSpeed = data.length ? (data.reduce((a, r) => a + (r.speed || 0), 0) / data.length).toFixed(1) : "0";
  const lastSpeed = data.length ? data[data.length - 1].speed : 0;
  const name = device.device_name || device.model || "Urządzenie";
  const sub = [device.manufacturer, device.model].filter(Boolean).join(" · ") || device.operator || "—";

  return (
    <div className="rounded-xl bg-slate-950/50 border border-slate-800 p-3">
      <div className="flex items-center gap-2 mb-2">
        <div className="w-8 h-8 rounded-lg bg-cyan-500/10 flex items-center justify-center shrink-0">
          <Smartphone className="w-4 h-4 text-cyan-400" />
        </div>
        <div className="flex-1 min-w-0">
          <p className="text-sm font-medium truncate">{name}</p>
          <p className="text-[11px] text-slate-500 truncate">{sub}</p>
        </div>
        <div className="text-right shrink-0">
          <p className="text-sm font-bold text-cyan-400">{lastSpeed}<span className="text-[10px] text-slate-500"> Mbps</span></p>
          <p className="text-[10px] text-slate-500">śr. {avgSpeed}</p>
        </div>
      </div>
      <div className="flex items-center gap-1.5 mb-2 text-[11px]">
        <span className={`px-1.5 py-0.5 rounded ${device.vpn_active ? "bg-cyan-500/10 text-cyan-400" : "bg-slate-800 text-slate-500"}`}>VPN</span>
        <span className={`px-1.5 py-0.5 rounded ${device.antivirus_active ? "bg-emerald-500/10 text-emerald-400" : "bg-slate-800 text-slate-500"}`}>AV</span>
        <span className={`px-1.5 py-0.5 rounded ${device.is_protected ? "bg-emerald-500/10 text-emerald-400" : "bg-amber-500/10 text-amber-400"}`}>{device.is_protected ? "chronione" : "niechronione"}</span>
        {device.operator && <span className="text-slate-500 truncate ml-auto">{device.operator}</span>}
      </div>
      {data.length ? (
        <ResponsiveContainer width="100%" height={88}>
          <AreaChart data={data} margin={{ top: 4, right: 6, left: -26, bottom: 0 }}>
            <defs>
              <linearGradient id={gid} x1="0" y1="0" x2="0" y2="1">
                <stop offset="5%" stopColor="#22d3ee" stopOpacity={0.5} />
                <stop offset="95%" stopColor="#22d3ee" stopOpacity={0} />
              </linearGradient>
            </defs>
            <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
            <XAxis dataKey="time" tick={{ fill: "#64748b", fontSize: 8 }} tickLine={false} interval="preserveStartEnd" />
            <YAxis tick={{ fill: "#64748b", fontSize: 8 }} tickLine={false} axisLine={false} />
            <Tooltip {...tooltipStyle} />
            <Area type="monotone" dataKey="speed" stroke="#22d3ee" strokeWidth={2} fill={`url(#${gid})`} name="Mbps" />
          </AreaChart>
        </ResponsiveContainer>
      ) : (
        <p className="text-[11px] text-slate-600 text-center py-6">Brak danych — uruchom diagnozę.</p>
      )}
    </div>
  );
}