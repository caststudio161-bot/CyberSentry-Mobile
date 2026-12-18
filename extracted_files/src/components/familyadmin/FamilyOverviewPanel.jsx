import React from "react";
import { ShieldCheck, ShieldAlert, Users, Smartphone, MapPin, Bug } from "lucide-react";

function Stat({ icon: Icon, label, value, accent }) {
  return (
    <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
      <div className="flex items-center gap-2 mb-1"><Icon className={`w-4 h-4 ${accent}`} /><span className="text-xs text-slate-400">{label}</span></div>
      <div className="text-2xl font-bold text-white">{value}</div>
    </div>
  );
}

export default function FamilyOverviewPanel({ profile, members, devices, scans, pings }) {
  const paired = members.filter((m) => m.paired);
  const threats = scans.filter((s) => s.status === "threats_found").length;
  return (
    <div className="max-w-5xl space-y-5">
      <div>
        <h1 className="text-xl font-bold text-white">Family Overview</h1>
        <p className="text-xs text-slate-400 mt-0.5">Protection status for your Safe Family group.</p>
      </div>
      <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
        <Stat icon={Users} label="Members" value={members.length} accent="text-emerald-400" />
        <Stat icon={Smartphone} label="Paired" value={paired.length} accent="text-cyan-400" />
        <Stat icon={Bug} label="Threats" value={threats} accent="text-red-400" />
        <Stat icon={MapPin} label="Location Pings" value={pings.length} accent="text-amber-400" />
      </div>
      <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-5">
        <div className="flex items-center gap-3 mb-3">
          {threats > 0 ? <ShieldAlert className="w-6 h-6 text-red-400" /> : <ShieldCheck className="w-6 h-6 text-emerald-400" />}
          <h2 className="text-sm font-bold text-white">{threats > 0 ? "Attention Needed" : "All Safe"}</h2>
        </div>
        <div className={`h-2 rounded-full ${threats > 0 ? "bg-red-500" : "bg-emerald-500"}`} />
        <p className="text-xs text-slate-400 mt-3">{paired.length} of {members.length} family devices paired and monitored.</p>
      </div>
    </div>
  );
}