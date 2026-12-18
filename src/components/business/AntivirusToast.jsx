import React, { useEffect, useState } from "react";
import { CheckCircle2, XCircle, AlertTriangle, ShieldCheck, Search, X } from "lucide-react";

const LOGO = "https://media.base44.com/images/public/6aad0a20b112fb71e96e9965/fb15a9769_LogoCyberSentryTapetanapulpit_20260926_043006_0000.png";

// Antivirus CyberSentry desktop notifications. Color-coded by threat level:
// green = clean/success (✔ in circle), red = threat found (X in circle),
// orange = feature off / unconfigured (triangle ! / magnifier), blue = report ready (shield).
function Toast({ id, kind, title, body, onDone }) {
  const styles = {
    green: { bar: "bg-emerald-500", icon: CheckCircle2, iconCls: "text-emerald-400" },
    red: { bar: "bg-red-500", icon: XCircle, iconCls: "text-red-400" },
    orange: { bar: "bg-amber-500", icon: AlertTriangle, iconCls: "text-amber-400" },
    blue: { bar: "bg-blue-500", icon: ShieldCheck, iconCls: "text-blue-400" },
    orangeSearch: { bar: "bg-amber-500", icon: Search, iconCls: "text-amber-400" },
  };
  const s = styles[kind] || styles.green;
  const Icon = s.icon;
  useEffect(() => { const t = setTimeout(onDone, 7000); return () => clearTimeout(t); }, []);
  return (
    <div className="w-80 bg-[#0d1424] border border-slate-700 rounded-xl shadow-2xl overflow-hidden">
      <div className={`h-1.5 ${s.bar}`} />
      <div className="p-3 flex items-start gap-3">
        <Icon className={`w-5 h-5 ${s.iconCls} shrink-0 mt-0.5`} />
        <div className="flex-1 min-w-0">
          <div className="text-xs font-bold text-white">{title}</div>
          <div className="text-[11px] text-slate-400 mt-0.5 leading-snug">{body}</div>
        </div>
        <div className="flex flex-col items-center gap-1">
          <img src={LOGO} alt="CyberSentry" className="w-5 h-5 rounded object-contain" style={{ filter: "drop-shadow(0 0 4px rgba(6,182,212,0.4))" }} />
          <button onClick={onDone} className="text-slate-500 hover:text-slate-300"><X className="w-3 h-3" /></button>
        </div>
      </div>
    </div>
  );
}

export default function AntivirusToast({ profile, lastScan }) {
  const [queue, setQueue] = useState([]);

  const push = (kind, title, body) => setQueue((q) => [...q, { id: Date.now() + Math.random(), kind, title, body }]);
  const remove = (id) => setQueue((q) => q.filter((t) => t.id !== id));

  // Determine current state and show the matching notification on mount / when scan changes.
  useEffect(() => {
    const avOn = (profile?.protection_toggles || "").includes("antivirus");
    const lastDate = lastScan?.scan_date || lastScan?.created_date;
    const dateStr = lastDate ? new Date(lastDate).toLocaleString("en-GB", { day: "2-digit", month: "2-digit", year: "numeric", hour: "2-digit", minute: "2-digit" }) : "—";

    if (!profile) return;
    const timers = [];
    if (!avOn && !profile.antivirus_active) {
      timers.push(setTimeout(() => push("orange", "Antivirus", "Your computer may be at risk. Go to the app and enable antivirus to increase your device security."), 800));
    } else if (lastScan?.status === "threats_found") {
      timers.push(setTimeout(() => push("red", "CyberSentry Antivirus", `Your computer is at risk — take action now. Last scan: ${dateStr}. Security report found issues and did not pass. Scan now and take action.`), 800));
    } else if (lastScan) {
      timers.push(setTimeout(() => push("green", "CyberSentry Antivirus", `No threats found — your computer is safe. Last scan: ${dateStr}. Security Report: PASS. Your computer is safe. Protected by CyberSentry Security & Service Network · SyncPower Dev & IT Solutions.`), 800));
    } else if (avOn) {
      timers.push(setTimeout(() => push("orangeSearch", "CyberSentry Antivirus", "No scan configured yet. Run a scan to verify your computer is protected."), 800));
    }
    // daily stats reminder
    timers.push(setTimeout(() => push("blue", "Daily Stats", "Check your security report — your report is ready. Go to the app to review it."), 4000));
    return () => timers.forEach(clearTimeout);
  }, [profile?.id, lastScan?.id]);

  return (
    <div className="fixed bottom-4 right-4 z-50 flex flex-col gap-2 items-end">
      {queue.map((t) => <Toast key={t.id} {...t} onDone={() => remove(t.id)} />)}
    </div>
  );
}