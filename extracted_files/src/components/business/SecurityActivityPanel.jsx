import React from "react";
import { ShieldAlert, Activity, Network, Ban, CheckCircle2 } from "lucide-react";

export default function SecurityActivityPanel({ devices, activity, diagnostics }) {
  const violations = activity.filter((a) => a.action === "block" || a.action === "scan_network");
  const probes = activity.filter((a) => a.action === "probe_sync" || a.action === "status_check");
  const ipConns = diagnostics.filter((d) => d.online);

  return (
    <div className="max-w-5xl space-y-4">
      <div>
        <h1 className="text-xl font-bold text-white">Activity, Violations & IP Connections</h1>
        <p className="text-xs text-slate-400 mt-0.5">Security events and network connections across all devices.</p>
      </div>

      <div className="grid md:grid-cols-3 gap-3">
        <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
          <div className="flex items-center gap-2 mb-2"><ShieldAlert className="w-4 h-4 text-red-400" /><span className="text-xs text-slate-400">Violations</span></div>
          <div className="text-2xl font-bold text-white">{violations.length}</div>
        </div>
        <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
          <div className="flex items-center gap-2 mb-2"><Activity className="w-4 h-4 text-cyan-400" /><span className="text-xs text-slate-400">Probes / Checks</span></div>
          <div className="text-2xl font-bold text-white">{probes.length}</div>
        </div>
        <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
          <div className="flex items-center gap-2 mb-2"><Network className="w-4 h-4 text-emerald-400" /><span className="text-xs text-slate-400">Online Connections</span></div>
          <div className="text-2xl font-bold text-white">{ipConns.length}</div>
        </div>
      </div>

      <div className="grid md:grid-cols-2 gap-4">
        <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
          <h3 className="text-xs font-bold text-slate-300 mb-3 flex items-center gap-2"><Ban className="w-4 h-4 text-red-400" /> Blocked / Violations</h3>
          <div className="space-y-2">
            {violations.slice(0, 8).map((v) => (
              <div key={v.id} className="flex items-center justify-between text-xs">
                <span className="text-red-300 truncate">{v.action.replace(/_/g, " ")} · {v.device_name || "—"}</span>
                <span className="text-slate-500 font-mono text-[10px]">{new Date(v.performed_at || v.created_date).toLocaleString("en-GB", { hour: "2-digit", minute: "2-digit", day: "2-digit", month: "2-digit" })}</span>
              </div>
            ))}
            {violations.length === 0 && <p className="text-xs text-slate-500">No violations recorded.</p>}
          </div>
        </div>
        <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
          <h3 className="text-xs font-bold text-slate-300 mb-3 flex items-center gap-2"><Network className="w-4 h-4 text-emerald-400" /> IP Connections</h3>
          <div className="space-y-2">
            {ipConns.slice(0, 8).map((d) => (
              <div key={d.id} className="flex items-center justify-between text-xs">
                <span className="text-emerald-300 font-mono">{d.downlink_mbps?.toFixed(1) || "0"} Mbps · {d.rtt_ms || 0}ms</span>
                <CheckCircle2 className="w-3 h-3 text-emerald-400" />
              </div>
            ))}
            {ipConns.length === 0 && <p className="text-xs text-slate-500">No active connections.</p>}
          </div>
        </div>
      </div>
    </div>
  );
}