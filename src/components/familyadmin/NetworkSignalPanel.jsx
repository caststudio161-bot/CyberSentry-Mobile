import React from "react";
import { Wifi, Activity, Network, Signal, Battery, ShieldCheck } from "lucide-react";

export default function NetworkSignalPanel({ diagnostics }) {
  const latest = diagnostics[0] || null;
  return (
    <div className="max-w-4xl space-y-4">
      <div>
        <h1 className="text-xl font-bold text-white">Network & Signal</h1>
        <p className="text-xs text-slate-400 mt-0.5">Active network, signal strength, and diagnostic data.</p>
      </div>

      <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
        <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
          <div className="flex items-center gap-2 mb-1"><Wifi className={`w-4 h-4 ${latest?.online ? "text-emerald-400" : "text-red-400"}`} /><span className="text-xs text-slate-400">Active Network</span></div>
          <div className="text-sm font-bold text-white">{latest?.online ? "Online" : "Offline"}</div>
        </div>
        <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
          <div className="flex items-center gap-2 mb-1"><Signal className="w-4 h-4 text-cyan-400" /><span className="text-xs text-slate-400">Signal</span></div>
          <div className="text-sm font-bold text-white">{latest?.signal_bars || 0}/4 bars</div>
        </div>
        <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
          <div className="flex items-center gap-2 mb-1"><Activity className="w-4 h-4 text-cyan-400" /><span className="text-xs text-slate-400">Downlink</span></div>
          <div className="text-sm font-bold text-white font-mono">{latest?.downlink_mbps?.toFixed(1) || "0"} Mbps</div>
        </div>
        <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
          <div className="flex items-center gap-2 mb-1"><Network className="w-4 h-4 text-cyan-400" /><span className="text-xs text-slate-400">RTT</span></div>
          <div className="text-sm font-bold text-white font-mono">{latest?.rtt_ms || 0} ms</div>
        </div>
      </div>

      <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
        <h3 className="text-xs font-bold text-slate-300 mb-3 flex items-center gap-2"><ShieldCheck className="w-4 h-4 text-emerald-400" /> Diagnostic History</h3>
        <div className="space-y-2">
          {diagnostics.slice(0, 10).map((d) => (
            <div key={d.id} className="flex items-center gap-4 text-xs py-1.5 border-b border-slate-800/60 last:border-0">
              <Wifi className={`w-3.5 h-3.5 ${d.online ? "text-emerald-400" : "text-red-400"}`} />
              <span className="text-slate-300 font-mono">{d.downlink_mbps?.toFixed(1) || "0"} Mbps</span>
              <span className="text-slate-400 font-mono">{d.rtt_ms || 0}ms</span>
              <Signal className="w-3.5 h-3.5 text-cyan-400" /><span className="text-slate-400">{d.signal_bars || 0}/4</span>
              <Battery className="w-3.5 h-3.5 text-slate-400" /><span className="text-slate-400">{Math.round(d.battery_pct || 0)}%</span>
              {d.vpn_on && <span className="text-[10px] px-1.5 py-0.5 rounded bg-emerald-500/10 text-emerald-400">VPN</span>}
              <span className="text-slate-500 font-mono text-[10px] ml-auto">{new Date(d.created_date).toLocaleString("en-GB", { day: "2-digit", month: "2-digit", hour: "2-digit", minute: "2-digit" })}</span>
            </div>
          ))}
          {diagnostics.length === 0 && <p className="text-xs text-slate-500 py-4 text-center">No diagnostics recorded.</p>}
        </div>
      </div>
    </div>
  );
}