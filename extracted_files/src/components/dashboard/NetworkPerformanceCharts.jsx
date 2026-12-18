import React, { useState, useEffect } from "react";
import { base44 } from "@/api/base44Client";
import { Activity, Gauge, Signal, ShieldAlert, Loader2, TrendingUp } from "lucide-react";
import { LineChart, Line, AreaChart, Area, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from "recharts";

// Network performance charts built automatically from persisted diagnostics
// runs (NetworkDiagnostic) + security history (ScanLog).
export default function NetworkPerformanceCharts({ profile }) {
  const [runs, setRuns] = useState([]);
  const [scans, setScans] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = async () => {
    if (!profile?.id) { setLoading(false); return; }
    try {
      const r = await base44.entities.NetworkDiagnostic.filter({ profile_id: profile.id }, "-created_date", 20);
      setRuns(r.reverse());
      const s = await base44.entities.ScanLog.filter({ profile_id: profile.id }, "-scan_date", 20);
      setScans(s.reverse());
    } catch (e) {}
    setLoading(false);
  };

  useEffect(() => { load(); }, [profile?.id]);

  // Auto-refresh when a new diagnostics run is persisted
  useEffect(() => {
    if (!profile?.id) return;
    const unsub = base44.entities.NetworkDiagnostic.subscribe(() => { load(); });
    return unsub;
  }, [profile?.id]);

  const fmt = (d) => {
    const dt = new Date(d);
    return dt.toLocaleDateString([], { month: "2-digit", day: "2-digit" }) + " " + dt.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" });
  };

  const perfData = runs.map((r) => ({ time: fmt(r.created_date), latency: r.latency_ms || 0, speed: r.downlink_mbps || 0, signal: r.signal_bars || 0 }));
  const secData = scans.map((s) => ({ time: fmt(s.scan_date), found: s.threats_found || 0, blocked: s.threats_blocked || 0 }));

  const avgLatency = runs.length ? Math.round(runs.reduce((a, r) => a + (r.latency_ms || 0), 0) / runs.length) : 0;
  const avgSpeed = runs.length ? (runs.reduce((a, r) => a + (r.downlink_mbps || 0), 0) / runs.length).toFixed(1) : 0;
  const lastSignal = runs.length ? runs[runs.length - 1].signal_bars || 0 : 0;
  const totalThreats = scans.reduce((a, s) => a + (s.threats_found || 0), 0);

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

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4">
      <div className="flex items-center gap-2 mb-3">
        <TrendingUp className="w-4 h-4 text-cyan-400" />
        <h3 className="font-semibold text-sm">Wykresy wydajności sieci</h3>
        <span className="text-[11px] text-slate-500">· automatycznie z diagnostyki</span>
      </div>

      {/* Summary stats */}
      <div className="grid grid-cols-4 gap-2 mb-4">
        <Stat label="Śr. opóźnienie" value={`${avgLatency}ms`} color="text-amber-400" />
        <Stat label="Śr. prędkość" value={`${avgSpeed}Mbps`} color="text-cyan-400" />
        <Stat label="Sygnał" value={`${lastSignal}/4`} color="text-emerald-400" />
        <Stat label="Zagrożenia" value={String(totalThreats)} color="text-rose-400" />
      </div>

      {perfData.length === 0 && secData.length === 0 ? (
        <div className="py-6 text-center">
          <p className="text-sm text-slate-500 mb-1">Brak danych diagnostyki.</p>
          <p className="text-xs text-slate-600">Uruchom diagnozę w terminalu powyżej, aby wykresy powstały automatycznie.</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-3">
          {/* Latency over time */}
          <ChartCard icon={Activity} title="Opóźnienie połączenia (ms)" color="text-amber-400">
            {perfData.length ? (
              <ResponsiveContainer width="100%" height={120}>
                <LineChart data={perfData} margin={{ top: 5, right: 8, left: -20, bottom: 0 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
                  <XAxis dataKey="time" tick={{ fill: "#64748b", fontSize: 9 }} tickLine={false} interval="preserveStartEnd" />
                  <YAxis tick={{ fill: "#64748b", fontSize: 9 }} tickLine={false} axisLine={false} />
                  <Tooltip {...tooltipStyle} />
                  <Line type="monotone" dataKey="latency" stroke="#f59e0b" strokeWidth={2} dot={{ r: 2 }} name="Opóźnienie (ms)" />
                </LineChart>
              </ResponsiveContainer>
            ) : <Empty />}
          </ChartCard>

          {/* Speed over time */}
          <ChartCard icon={Gauge} title="Szybkość połączenia (Mbps)" color="text-cyan-400">
            {perfData.length ? (
              <ResponsiveContainer width="100%" height={120}>
                <AreaChart data={perfData} margin={{ top: 5, right: 8, left: -20, bottom: 0 }}>
                  <defs>
                    <linearGradient id="speedGrad" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#22d3ee" stopOpacity={0.5} />
                      <stop offset="95%" stopColor="#22d3ee" stopOpacity={0} />
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
                  <XAxis dataKey="time" tick={{ fill: "#64748b", fontSize: 9 }} tickLine={false} interval="preserveStartEnd" />
                  <YAxis tick={{ fill: "#64748b", fontSize: 9 }} tickLine={false} axisLine={false} />
                  <Tooltip {...tooltipStyle} />
                  <Area type="monotone" dataKey="speed" stroke="#22d3ee" strokeWidth={2} fill="url(#speedGrad)" name="Prędkość (Mbps)" />
                </AreaChart>
              </ResponsiveContainer>
            ) : <Empty />}
          </ChartCard>

          {/* Signal over time */}
          <ChartCard icon={Signal} title="Siła sygnału (słupki)" color="text-emerald-400">
            {perfData.length ? (
              <ResponsiveContainer width="100%" height={120}>
                <LineChart data={perfData} margin={{ top: 5, right: 8, left: -20, bottom: 0 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
                  <XAxis dataKey="time" tick={{ fill: "#64748b", fontSize: 9 }} tickLine={false} interval="preserveStartEnd" />
                  <YAxis domain={[0, 4]} tick={{ fill: "#64748b", fontSize: 9 }} tickLine={false} axisLine={false} />
                  <Tooltip {...tooltipStyle} />
                  <Line type="monotone" dataKey="signal" stroke="#10b981" strokeWidth={2} dot={{ r: 2 }} name="Sygnał (/4)" />
                </LineChart>
              </ResponsiveContainer>
            ) : <Empty />}
          </ChartCard>

          {/* Security history */}
          <ChartCard icon={ShieldAlert} title="Historia zabezpieczeń (zagrożenia)" color="text-rose-400">
            {secData.length ? (
              <ResponsiveContainer width="100%" height={120}>
                <AreaChart data={secData} margin={{ top: 5, right: 8, left: -20, bottom: 0 }}>
                  <defs>
                    <linearGradient id="foundGrad" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#f43f5e" stopOpacity={0.5} />
                      <stop offset="95%" stopColor="#f43f5e" stopOpacity={0} />
                    </linearGradient>
                    <linearGradient id="blockedGrad" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#a78bfa" stopOpacity={0.5} />
                      <stop offset="95%" stopColor="#a78bfa" stopOpacity={0} />
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
                  <XAxis dataKey="time" tick={{ fill: "#64748b", fontSize: 9 }} tickLine={false} interval="preserveStartEnd" />
                  <YAxis allowDecimals={false} tick={{ fill: "#64748b", fontSize: 9 }} tickLine={false} axisLine={false} />
                  <Tooltip {...tooltipStyle} />
                  <Area type="monotone" dataKey="found" stroke="#f43f5e" strokeWidth={2} fill="url(#foundGrad)" name="Wykryte" />
                  <Area type="monotone" dataKey="blocked" stroke="#a78bfa" strokeWidth={2} fill="url(#blockedGrad)" name="Zablokowane" />
                </AreaChart>
              </ResponsiveContainer>
            ) : <Empty />}
          </ChartCard>
        </div>
      )}
    </div>
  );
}

function Stat({ label, value, color }) {
  return (
    <div className="rounded-lg bg-slate-950/50 border border-slate-800 p-2 text-center">
      <p className="text-[10px] text-slate-500">{label}</p>
      <p className={`text-sm font-bold ${color}`}>{value}</p>
    </div>
  );
}

function ChartCard({ icon: Icon, title, color, children }) {
  return (
    <div className="rounded-xl bg-slate-950/50 border border-slate-800 p-3">
      <p className="text-xs font-semibold flex items-center gap-1.5 mb-2"><Icon className={`w-3.5 h-3.5 ${color}`} /> {title}</p>
      {children}
    </div>
  );
}

function Empty() {
  return <p className="text-[11px] text-slate-600 text-center py-8">Brak danych — uruchom diagnozę.</p>;
}