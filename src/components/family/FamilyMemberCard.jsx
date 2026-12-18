import React from "react";
import { Lock, Unlock, Bell, RefreshCw, Trash2, Clock, ShieldCheck, KeyRound, Bug, BugOff } from "lucide-react";

const COLORS = {
  cyan: "from-cyan-400 to-blue-600",
  emerald: "from-emerald-400 to-teal-600",
  amber: "from-amber-400 to-orange-600",
  violet: "from-violet-400 to-purple-600",
};

export default function FamilyMemberCard({ member, onToggleLock, onSync, onPush, onDelete, onToggleAutoScan, onSetParentalPin }) {
  const pct = member.daily_limit_min > 0 ? Math.min(100, Math.round((member.screen_time_today_min / member.daily_limit_min) * 100)) : 0;
  const over = member.screen_time_today_min >= member.daily_limit_min && member.daily_limit_min > 0;

  return (
    <div className={`rounded-2xl border p-5 ${member.is_locked ? "bg-red-500/5 border-red-500/30" : "bg-slate-900/40 border-slate-800"}`}>
      <div className="flex items-center gap-3">
        <div className={`w-12 h-12 rounded-2xl bg-gradient-to-br ${COLORS[member.avatar_color] || COLORS.cyan} flex items-center justify-center text-white font-bold`}>
          {member.name?.[0]?.toUpperCase()}
        </div>
        <div className="flex-1 min-w-0">
          <h3 className="font-bold text-white truncate">{member.name}</h3>
          <p className="text-xs max-lg:text-sm text-slate-400 truncate">{member.age ? `${member.age} lat · ` : ""}{member.device_name || "Brak urządzenia"}</p>
        </div>
        <div className="flex flex-col items-end gap-1 shrink-0">
          {member.is_locked && <span className="text-[11px] max-lg:text-sm px-2 py-0.5 rounded-full bg-red-500/20 text-red-400 border border-red-500/30">ZABLOKOWANE</span>}
          {member.paired ? (
            <span className="text-[11px] max-lg:text-sm px-2 py-0.5 rounded-full bg-emerald-500/20 text-emerald-400 border border-emerald-500/30 flex items-center gap-1"><ShieldCheck className="w-3 h-3" /> SPAROWANE</span>
          ) : (
            <span className="text-[11px] max-lg:text-sm px-2 py-0.5 rounded-full bg-slate-700/40 text-slate-400 border border-slate-700">NIEPAROWANE</span>
          )}
        </div>
      </div>

      {/* Pairing PIN — show to the parent until the child's device is paired */}
      {!member.paired && member.pairing_pin && (
        <div className="mt-3 rounded-lg bg-slate-950 border border-slate-800 p-2.5">
          <p className="text-[11px] max-lg:text-sm text-slate-500 flex items-center gap-1.5"><KeyRound className="w-3.5 h-3.5 text-cyan-400" /> PIN parowania — podaj na telefonie dziecka:</p>
          <p className="text-lg font-mono font-bold tracking-[0.4em] text-cyan-400 text-center">{member.pairing_pin}</p>
        </div>
      )}

      <div className="mt-4">
        <div className="flex justify-between text-xs max-lg:text-sm text-slate-400 mb-1">
          <span>Czas ekranu dziś</span>
          <span className={over ? "text-red-400 font-bold" : "text-slate-300"}>{member.screen_time_today_min} / {member.daily_limit_min} min</span>
        </div>
        <div className="h-2 rounded-full bg-slate-800 overflow-hidden">
          <div className={`h-full transition-all ${over ? "bg-red-500" : "bg-cyan-500"}`} style={{ width: `${pct}%` }} />
        </div>
      </div>

      <div className="flex items-center gap-2 mt-3 text-xs max-lg:text-sm text-slate-400">
        <Clock className="w-3.5 h-3.5" /> Blokada po: <span className="text-slate-200 font-mono">{member.bedtime}</span>
      </div>

      {member.web_filter_categories && (
        <div className="flex flex-wrap gap-1.5 mt-3">
          {member.web_filter_categories.split(",").filter(Boolean).map((c) => (
            <span key={c} className="text-[11px] max-lg:text-sm px-2 py-0.5 rounded-full bg-slate-800 text-slate-300 border border-slate-700">{c}</span>
          ))}
        </div>
      )}

      <div className="flex flex-wrap gap-2 mt-4">
        <button onClick={() => onToggleAutoScan(member)} className={`min-h-[44px] px-3 py-2 rounded-xl text-xs max-lg:text-sm font-bold flex items-center gap-1.5 transition ${member.auto_scan ? "bg-emerald-500 text-slate-950" : "bg-slate-800 text-slate-300 border border-slate-700"}`}>
          {member.auto_scan ? <Bug className="w-4 h-4" /> : <BugOff className="w-4 h-4" />} Auto-skan
        </button>
        <button onClick={() => onSetParentalPin(member)} className={`min-h-[44px] px-3 py-2 rounded-xl text-xs max-lg:text-sm font-bold flex items-center gap-1.5 transition ${member.parental_pin ? "bg-amber-500/15 text-amber-400 border border-amber-500/30" : "bg-slate-800 text-slate-300 border border-slate-700"}`}>
          <KeyRound className="w-4 h-4" /> PIN rodzic. {member.parental_pin ? "✓" : ""}
        </button>
      </div>

      <div className="flex flex-wrap gap-2 mt-3 pt-3 border-t border-slate-800">
        <button onClick={() => onToggleLock(member)} className={`flex-1 min-h-[44px] py-2 rounded-xl text-xs max-lg:text-sm font-bold flex items-center justify-center gap-1.5 transition ${member.is_locked ? "bg-emerald-500 text-slate-950" : "bg-red-500/15 text-red-400 border border-red-500/30"}`}>
          {member.is_locked ? <Unlock className="w-4 h-4" /> : <Lock className="w-4 h-4" />} {member.is_locked ? "Odblokuj" : "Blokada"}
        </button>
        <button onClick={() => onPush(member)} className="min-h-[44px] px-3 py-2 rounded-xl bg-cyan-500/15 text-cyan-400 border border-cyan-500/30 text-xs max-lg:text-sm font-bold flex items-center gap-1.5 transition">
          <Bell className="w-4 h-4" /> Komunikat
        </button>
        <button onClick={() => onSync(member)} aria-label="Sync activity" className="min-h-[44px] px-3 py-2 rounded-xl bg-slate-800 text-slate-300 text-xs max-lg:text-sm flex items-center justify-center transition">
          <RefreshCw className="w-4 h-4" />
        </button>
        <button onClick={() => onDelete(member)} aria-label="Delete member" className="min-h-[44px] px-3 py-2 rounded-xl bg-slate-800 text-red-400 text-xs max-lg:text-sm flex items-center justify-center transition">
          <Trash2 className="w-4 h-4" />
        </button>
      </div>
    </div>
  );
}