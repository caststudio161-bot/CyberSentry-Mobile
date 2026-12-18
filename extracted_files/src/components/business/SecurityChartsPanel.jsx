import React, { useEffect, useState, useMemo } from "react";
import { base44 } from "@/api/base44Client";
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, PieChart, Pie, Cell, CartesianGrid, AreaChart, Area } from "recharts";
import { ShieldAlert, Activity, Wifi, Globe, RefreshCw } from "lucide-react";

// Transparent charts for the Account Admin Panel:
//  - security violation statistics (bar + area over time, pie breakdown)
//  - active IP connections per device, updating in real time
// All data is account-scoped (RLS already limits to the owner's records).
const THREAT_COLORS = { clean: "#10b981", threats_found: "#ef4444", blocked: "#f59e0b", failed: "#64748b" };

function last7Days() {
  const days = [];
  for (let i = 6; i >= 0; i--) {
    const d = new Date(); d.setHours(0, 0, 0, 0); d.setDate(d.getDate() - i);
    days.push({ key: d.toISOString().slice(0, 10), label: d.toLocaleDateString("en-GB", { weekday: "short" }), violations: 0, scans: 0 });
  }
  return days;
}

export default function SecurityChartsPanel({ devices, activity, scans }) {
  const [routerDevices, setRouterDevices] = useState([]);
  const [diagnostics, setDiagnostics] = useState([]);
  const [pulse, setPulse] = useState(0);

  const loadLive = async () => {
    try {
      const [rds, dg] = await Promise.all([
        base44.entities.RouterDevice.list("-last_seen", 100),
        base44.entities.NetworkDiagnostic.list("-created_date", 20),
      ]);
      setRouterDevices(rds || []);
      setDiagnostics(dg || []);
    } catch (e) {}
  };

  useEffect(() => {
    loadLive();
    // Real-time: subscription + a 4s pulse keeps the connection list live.
    const u1 = base44.entities.RouterDevice.subscribe(() => loadLive());
    const u2 = base44.entities.NetworkDiagnostic.subscribe(() => loadLive());
    const iv = setInterval(() => { loadLive(); setPulse((p) => p + 1); }, 4000);
    return () => { u1?.(); u2?.(); clearInterval(iv); };
  }, []);

  // Violations over time (block actions grouped by day, last 7 days)
  const violationData = useMemo(() => {
    const days = last7Days();
    (activity || []).forEach((a) => {
      if (a.action !== "block") return;
      const day = (a.performed_at || a.created_date || "").slice(0, 10);
      const row = days.find((d) => d.key === day);
      if (row) row.violations += 1;
    });
    return days;
  }, [activity]);

  // Scans over time (threats found per day)
  const scanData = useMemo(() => {
    const days = last7Days();
    (scans || []).forEach((s) => {
      const day = (s.scan_date || s.created_date || "").slice(0, 10);
      const row = days.find((d) => d.key === day);
      if (row) { row.scans += 1; row.threats = (row.threats || 0) + (s.threats_found || 0); }
    });
    return days;
  }, [scans]);

  // Threat breakdown pie
  const threatPie = useMemo(() => {
    const counts = { clean: 0, threats_found: 0, blocked: 0, failed: 0 };
    (scans || []).forEach((s) => {
      if (s.status === "clean") counts.clean += 1;
      else if (s.status === "threats_found") counts.threats_found += 1;
      else if (s.status === "failed") counts.failed += 1;
      counts.blocked += s.threats_blocked || 0;
    });
    return [
      { name: "Clean", value: counts.clean, color: THREAT_COLORS.clean },
      { name: "Threats Found", value: counts.threats_found, color: THREAT_COLORS.threats_found },
      { name: "Blocked", value: counts.blocked, color: THREAT_COLORS.blocked },
      { name: "Failed", value: counts.failed, color: THREAT_COLORS.failed },
    ].filter((d) => d.value > 0);
  }, [scans]);

  // Active IP connections — router (LAN) devices with live status
  const activeConnections = useMemo(() => {
    return (routerDevices || []).map((r) => ({
      ...r,
      live: r.status === "approved" && (Date.now() - new Date(r.last_seen || r.created_date).getTime()) < 120000,
    }));
  }, [routerDevices, pulse]);

  const onlineDevices = devices.filter((d) => d.last_scan || d.is_protected).length;

  return (
    <div className="max-w-5xl space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-xl font-bold text-white">Security Charts & Connections</h1>
          <p className="text-xs text-slate-400 mt-0.5">Violation statistics and live IP connections for your account devices.</p>
        </div>
        <button onClick={loadLive} className="flex items-center gap-1.5 text-xs px-3 py-1.5 rounded-lg bg-slate-800 text-slate-200 hover:bg-slate-700">
          <RefreshCw className="w-3.5 h-3.5" /> Refresh
        </button>
      </div>

      {/* Stat row */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
        <Stat icon={ShieldAlert} label="Violations (7d)" value={violationData.reduce((a, d) => a + d.violations, 0)} color="text-red-400" />
        <Stat icon={Activity} label="Threats Found" value={(scans || []).reduce((a, s) => a + (s.threats_found || 0), 0)} color="text-amber-400" />
        <Stat icon={Wifi} label="Active IPs" value={activeConnections.filter((c) => c.live).length} color="text-emerald-400" />
        <Stat icon={Globe} label="Devices" value={devices.length} color="text-cyan-400" />
      </div>

      {/* Charts */}
      <div className="grid md:grid-cols-2 gap-4">
        <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
          <h3 className="text-xs font-bold text-slate-300 mb-3 flex items-center gap-2"><ShieldAlert className="w-4 h-4 text-red-400" /> Security Violations (7 days)</h3>
          <ResponsiveContainer width="100%" height={200}>
            <BarChart data={violationData}>
              <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" vertical={false} />
              <XAxis dataKey="label" stroke="#64748b" fontSize={10} tickLine={false} axisLine={false} />
              <YAxis stroke="#64748b" fontSize={10} tickLine={false} axisLine={false} allowDecimals={false} />
              <Tooltip contentStyle={{ background: "#0a0f1c", border: "1px solid #334155", borderRadius: 8, fontSize: 12 }} />
              <Bar dataKey="violations" fill="#ef4444" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>

        <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
          <h3 className="text-xs font-bold text-slate-300 mb-3 flex items-center gap-2"><Activity className="w-4 h-4 text-cyan-400" /> Scan Threats Over Time</h3>
          <ResponsiveContainer width="100%" height={200}>
            <AreaChart data={scanData}>
              <defs>
                <linearGradient id="threatGrad" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0%" stopColor="#06b6d4" stopOpacity={0.5} />
                  <stop offset="100%" stopColor="#06b6d4" stopOpacity={0} />
                </linearGradient>
              </defs>
              <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" vertical={false} />
              <XAxis dataKey="label" stroke="#64748b" fontSize={10} tickLine={false} axisLine={false} />
              <YAxis stroke="#64748b" fontSize={10} tickLine={false} axisLine={false} allowDecimals={false} />
              <Tooltip contentStyle={{ background: "#0a0f1c", border: "1px solid #334155", borderRadius: 8, fontSize: 12 }} />
              <Area type="monotone" dataKey="threats" stroke="#06b6d4" strokeWidth={2} fill="url(#threatGrad)" />
            </AreaChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* Threat breakdown pie */}
      <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
        <h3 className="text-xs font-bold text-slate-300 mb-3">Threat Breakdown</h3>
        {threatPie.length === 0 ? (
          <p className="text-xs text-slate-500 py-8 text-center">No scan data yet.</p>
        ) : (
          <ResponsiveContainer width="100%" height={180}>
            <PieChart>
              <Pie data={threatPie} dataKey="value" nameKey="name" cx="50%" cy="50%" outerRadius={70} innerRadius={40} paddingAngle={3}>
                {threatPie.map((d, i) => <Cell key={i} fill={d.color} />)}
              </Pie>
              <Tooltip contentStyle={{ background: "#0a0f1c", border: "1px solid #334155", borderRadius: 8, fontSize: 12 }} />
            </PieChart>
          </ResponsiveContainer>
        )}
        <div className="flex flex-wrap gap-3 justify-center mt-2">
          {threatPie.map((d) => (
            <div key={d.name} className="flex items-center gap-1.5 text-xs text-slate-400"><span className="w-2.5 h-2.5 rounded-full" style={{ background: d.color }} />{d.name} ({d.value})</div>
          ))}
        </div>
      </div>

      {/* Active IP connections — real time */}
      <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
        <div className="flex items-center justify-between mb-3">
          <h3 className="text-xs font-bold text-slate-300 flex items-center gap-2"><Wifi className="w-4 h-4 text-emerald-400" /> Active IP Connections (Live)</h3>
          <span className="flex items-center gap-1.5 text-[10px] text-emerald-400"><span className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse" /> real-time</span>
        </div>
        <div className="space-y-1.5">
          {activeConnections.length === 0 && <p className="text-xs text-slate-500 py-4 text-center">No active connections. Devices on your home network appear here.</p>}
          {activeConnections.map((c) => (
            <div key={c.id} className="flex items-center gap-3 text-xs py-2 px-2 rounded-lg hover:bg-slate-800/40">
              <span className={`w-2.5 h-2.5 rounded-full shrink-0 ${c.live ? "bg-emerald-400 animate-pulse" : c.status === "blocked" ? "bg-red-400" : "bg-slate-500"}`} />
              <div className="flex-1 min-w-0">
                <div className="text-slate-200 truncate">{c.name}</div>
                <div className="text-[10px] text-slate-500 font-mono">{c.mac}</div>
              </div>
              <span className="font-mono text-cyan-300">{c.ip || "—"}</span>
              <span className="text-slate-500 hidden sm:inline">{c.category}</span>
              <span className="text-slate-500 font-mono text-[10px]">{c.signal || 0}%</span>
              <span className={`text-[10px] px-1.5 py-0.5 rounded ${c.live ? "bg-emerald-500/10 text-emerald-400" : c.status === "blocked" ? "bg-red-500/10 text-red-400" : "bg-slate-700 text-slate-400"}`}>{c.live ? "LIVE" : c.status}</span>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

function Stat({ icon: Icon, label, value, color }) {
  return (
    <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
      <div className="flex items-center gap-2 mb-1"><Icon className={`w-4 h-4 ${color}`} /><span className="text-xs text-slate-400">{label}</span></div>
      <div className="text-2xl font-bold text-white">{value}</div>
    </div>
  );
}