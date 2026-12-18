import React from "react";
import { AlertTriangle, Wrench, Wifi, Battery, Activity } from "lucide-react";

export default function DamageAlertsPanel({ devices, diagnostics }) {
  const alerts = [];
  diagnostics.forEach((d) => {
    if (d.checks_fail > 0) alerts.push({ device: "network", msg: `${d.checks_fail} failed network checks`, sev: "high", at: d.created_date });
    if (d.checks_warn > 0) alerts.push({ device: "network", msg: `${d.checks_warn} warnings on network diagnostic`, sev: "medium", at: d.created_date });
    if ((d.battery_pct || 100) < 15) alerts.push({ device: "device", msg: `Low battery: ${d.battery_pct}%`, sev: "low", at: d.created_date });
  });
  devices.forEach((d) => {
    if (d.lost_mode) alerts.push({ device: d.device_name, msg: "Device in lost mode", sev: "high", at: d.updated_date });
    if (d.wipe_requested) alerts.push({ device: d.device_name, msg: "Wipe requested", sev: "high", at: d.updated_date });
  });

  const sevColor = { high: "text-red-400", medium: "text-amber-400", low: "text-cyan-400" };

  return (
    <div className="max-w-4xl space-y-4">
      <div>
        <h1 className="text-xl font-bold text-white">Damage Alerts & Diagnostics</h1>
        <p className="text-xs text-slate-400 mt-0.5">Hardware and network issues across all devices.</p>
      </div>

      <div className="bg-[#0d1424] border border-slate-800 rounded-xl divide-y divide-slate-800">
        {alerts.map((a, i) => (
          <div key={i} className="flex items-center gap-3 px-4 py-3">
            <AlertTriangle className={`w-4 h-4 shrink-0 ${sevColor[a.sev]}`} />
            <div className="flex-1 min-w-0">
              <div className="text-sm text-white">{a.msg}</div>
              <div className="text-xs text-slate-400">{a.device}</div>
            </div>
            <span className={`text-[10px] uppercase font-bold ${sevColor[a.sev]}`}>{a.sev}</span>
            <span className="text-[10px] text-slate-500 font-mono">{new Date(a.at).toLocaleString("en-GB", { day: "2-digit", month: "2-digit", hour: "2-digit", minute: "2-digit" })}</span>
          </div>
        ))}
        {alerts.length === 0 && <div className="px-4 py-10 text-center text-slate-500 text-sm"><Wrench className="w-7 h-7 mx-auto mb-2 text-slate-600" />No damage alerts. All systems nominal.</div>}
      </div>

      <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
        <h3 className="text-xs font-bold text-slate-300 mb-3 flex items-center gap-2"><Activity className="w-4 h-4 text-cyan-400" /> Network Diagnostics</h3>
        <div className="space-y-2">
          {diagnostics.slice(0, 6).map((d) => (
            <div key={d.id} className="flex items-center gap-4 text-xs">
              <Wifi className={`w-3.5 h-3.5 ${d.online ? "text-emerald-400" : "text-red-400"}`} />
              <span className="text-slate-300 font-mono">{d.downlink_mbps?.toFixed(1) || "0"} Mbps</span>
              <span className="text-slate-300 font-mono">{d.rtt_ms || 0}ms RTT</span>
              <Battery className="w-3.5 h-3.5 text-slate-400" />
              <span className="text-slate-400">{Math.round(d.battery_pct || 0)}%</span>
              <span className="text-slate-500 font-mono text-[10px] ml-auto">{new Date(d.created_date).toLocaleString("en-GB", { day: "2-digit", month: "2-digit", hour: "2-digit", minute: "2-digit" })}</span>
            </div>
          ))}
          {diagnostics.length === 0 && <p className="text-xs text-slate-500">No diagnostics recorded.</p>}
        </div>
      </div>
    </div>
  );
}