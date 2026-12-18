import React from "react";
import { ShieldCheck, ShieldAlert, Monitor, Bug, Activity, FileCheck } from "lucide-react";

function StatCard({ icon: Icon, label, value, accent }) {
  return (
    <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
      <div className="flex items-center gap-2 mb-2">
        <Icon className={`w-4 h-4 ${accent}`} />
        <span className="text-xs text-slate-400">{label}</span>
      </div>
      <div className="text-2xl font-bold text-white">{value}</div>
    </div>
  );
}

export default function OverviewPanel({ profile, devices, scans, activity, diagnostics }) {
  const threats = scans.filter((s) => s.status === "threats_found").length;
  const clean = scans.filter((s) => s.status === "clean").length;
  const onlineDiag = diagnostics.filter((d) => d.online).length;
  const protectedDevices = devices.filter((d) => d.is_protected).length;
  const violations = activity.filter((a) => a.action === "block").length;

  return (
    <div className="max-w-5xl space-y-5">
      <div>
        <h1 className="text-xl font-bold text-white">Security Overview</h1>
        <p className="text-xs text-slate-400 mt-0.5">Real-time protection status for all devices on this account.</p>
      </div>

      <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
        <StatCard icon={Monitor} label="Devices" value={devices.length} accent="text-cyan-400" />
        <StatCard icon={ShieldCheck} label="Protected" value={protectedDevices} accent="text-emerald-400" />
        <StatCard icon={Bug} label="Threats Found" value={threats} accent="text-red-400" />
        <StatCard icon={ShieldAlert} label="Violations" value={violations} accent="text-amber-400" />
      </div>

      <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-5">
        <div className="flex items-center gap-3 mb-4">
          {threats > 0 ? <ShieldAlert className="w-6 h-6 text-red-400" /> : <ShieldCheck className="w-6 h-6 text-emerald-400" />}
          <h2 className="text-sm font-bold text-white">Overall Protection</h2>
        </div>
        <div className={`h-2 rounded-full ${threats > 0 ? "bg-red-500" : "bg-emerald-500"}`} />
        <p className="text-xs text-slate-400 mt-3">
          {threats > 0
            ? "Threats detected on one or more devices. Open Reports to take action."
            : "All devices passed the last security audit. Your network is safe."}
        </p>
      </div>

      <div className="grid md:grid-cols-2 gap-4">
        <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
          <h3 className="text-xs font-bold text-slate-300 mb-3 flex items-center gap-2"><Activity className="w-4 h-4 text-cyan-400" /> Recent Activity</h3>
          <div className="space-y-2">
            {activity.slice(0, 5).map((a) => (
              <div key={a.id} className="flex items-center justify-between text-xs">
                <span className="text-slate-300 truncate">{a.action.replace(/_/g, " ")} · {a.device_name || "device"}</span>
                <span className="text-slate-500 font-mono text-[10px]">{new Date(a.performed_at || a.created_date).toLocaleString("en-GB", { hour: "2-digit", minute: "2-digit", day: "2-digit", month: "2-digit" })}</span>
              </div>
            ))}
            {activity.length === 0 && <p className="text-xs text-slate-500">No recent activity.</p>}
          </div>
        </div>
        <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
          <h3 className="text-xs font-bold text-slate-300 mb-3 flex items-center gap-2"><FileCheck className="w-4 h-4 text-emerald-400" /> Last Scans</h3>
          <div className="space-y-2">
            {scans.slice(0, 5).map((s) => (
              <div key={s.id} className="flex items-center justify-between text-xs">
                <span className="text-slate-300 truncate">{s.scan_type} · {s.status}</span>
                <span className={`font-mono text-[10px] ${s.status === "threats_found" ? "text-red-400" : "text-emerald-400"}`}>{s.threats_found} threats</span>
              </div>
            ))}
            {scans.length === 0 && <p className="text-xs text-slate-500">No scans yet.</p>}
          </div>
        </div>
      </div>
    </div>
  );
}