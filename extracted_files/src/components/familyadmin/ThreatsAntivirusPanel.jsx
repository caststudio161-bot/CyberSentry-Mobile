import React from "react";
import { Bug, ShieldCheck, ShieldAlert, Ban } from "lucide-react";

export default function ThreatsAntivirusPanel({ profile, scans, activity }) {
  const avOn = (profile?.protection_toggles || "").includes("antivirus");
  const threats = scans.filter((s) => s.status === "threats_found");
  const clean = scans.filter((s) => s.status === "clean");
  const violations = activity.filter((a) => a.action === "block");

  return (
    <div className="max-w-4xl space-y-4">
      <div>
        <h1 className="text-xl font-bold text-white">Threats & Antivirus</h1>
        <p className="text-xs text-slate-400 mt-0.5">Detected threats, antivirus status, and security violations.</p>
      </div>

      <div className={`bg-[#0d1424] border rounded-xl p-4 flex items-center gap-3 ${avOn ? "border-emerald-500/30" : "border-amber-500/30"}`}>
        {avOn ? <ShieldCheck className="w-5 h-5 text-emerald-400" /> : <ShieldAlert className="w-5 h-5 text-amber-400" />}
        <div className="flex-1">
          <div className="text-sm font-bold text-white">Antivirus {avOn ? "Active" : "Off"}</div>
          <div className="text-xs text-slate-400">{avOn ? "Real-time protection enabled." : "Enable antivirus in the app to stay protected."}</div>
        </div>
      </div>

      <div className="grid md:grid-cols-3 gap-3">
        <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4"><div className="flex items-center gap-2 mb-1"><Bug className="w-4 h-4 text-red-400" /><span className="text-xs text-slate-400">Threats Found</span></div><div className="text-2xl font-bold text-white">{threats.length}</div></div>
        <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4"><div className="flex items-center gap-2 mb-1"><ShieldCheck className="w-4 h-4 text-emerald-400" /><span className="text-xs text-slate-400">Clean Scans</span></div><div className="text-2xl font-bold text-white">{clean.length}</div></div>
        <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4"><div className="flex items-center gap-2 mb-1"><Ban className="w-4 h-4 text-amber-400" /><span className="text-xs text-slate-400">Violations</span></div><div className="text-2xl font-bold text-white">{violations.length}</div></div>
      </div>

      <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
        <h3 className="text-xs font-bold text-slate-300 mb-3">Threat Log</h3>
        <div className="space-y-2">
          {threats.slice(0, 10).map((s) => (
            <div key={s.id} className="flex items-center justify-between text-xs py-1.5 border-b border-slate-800/60 last:border-0">
              <span className="text-red-300">{s.threat_details ? JSON.parse(s.threat_details).map((t) => t.file || t.type).join(", ") : s.details || "threat"}</span>
              <span className="text-slate-500 font-mono text-[10px]">{new Date(s.scan_date || s.created_date).toLocaleString("en-GB", { day: "2-digit", month: "2-digit", hour: "2-digit", minute: "2-digit" })}</span>
            </div>
          ))}
          {threats.length === 0 && <div className="py-6 text-center text-slate-500 text-sm"><ShieldCheck className="w-7 h-7 mx-auto mb-2 text-emerald-600" />No threats found.</div>}
        </div>
      </div>
    </div>
  );
}