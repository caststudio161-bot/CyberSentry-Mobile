import React from "react";
import { LogIn, Fingerprint, KeyRound, ShieldCheck } from "lucide-react";

const methodIcon = { pin: KeyRound, biometric: Fingerprint, face: Fingerprint, protected: ShieldCheck, trusted: ShieldCheck };

export default function LoginHistoryPanel({ logins }) {
  return (
    <div className="max-w-4xl space-y-4">
      <div>
        <h1 className="text-xl font-bold text-white">Login History</h1>
        <p className="text-xs text-slate-400 mt-0.5">Unlock events recorded on this account.</p>
      </div>
      <div className="bg-[#0d1424] border border-slate-800 rounded-xl divide-y divide-slate-800">
        {logins.map((l) => {
          const Icon = methodIcon[l.method] || LogIn;
          const stress = l.stress_level && l.stress_level !== "none";
          return (
            <div key={l.id} className="flex items-center gap-3 px-4 py-3">
              <Icon className={`w-4 h-4 shrink-0 ${stress ? "text-red-400" : "text-cyan-400"}`} />
              <div className="flex-1 min-w-0">
                <div className="text-sm text-white capitalize">{l.method} unlock</div>
                <div className="text-xs text-slate-400">{l.note || (l.protected_lock_active ? "Protected lock active" : "Standard unlock")}</div>
              </div>
              <div className="text-right">
                {stress && <span className="text-[10px] text-red-400 mr-2">⚠ {l.stress_level} stress</span>}
                <span className="text-[10px] text-slate-500 font-mono">{new Date(l.unlocked_at || l.created_date).toLocaleString("en-GB", { day: "2-digit", month: "2-digit", hour: "2-digit", minute: "2-digit" })}</span>
              </div>
            </div>
          );
        })}
        {logins.length === 0 && <div className="px-4 py-10 text-center text-slate-500 text-sm"><LogIn className="w-7 h-7 mx-auto mb-2 text-slate-600" />No login events recorded.</div>}
      </div>
    </div>
  );
}