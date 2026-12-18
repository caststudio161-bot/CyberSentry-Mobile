import React from "react";
import { ShieldCheck } from "lucide-react";

export default function AdminSidebar({ sections, active, onSelect, profile }) {
  return (
    <aside className="w-64 shrink-0 bg-[#0a0f1c] border-r border-slate-800 flex flex-col h-[100dvh] sticky top-0">
      <div className="flex items-center gap-2.5 px-4 h-16 border-b border-slate-800">
        <div className="w-9 h-9 rounded-lg bg-gradient-to-br from-cyan-500 to-blue-600 flex items-center justify-center">
          <ShieldCheck className="w-5 h-5 text-white" />
        </div>
        <div>
          <div className="text-sm font-bold text-white leading-tight">CyberSentry</div>
          <div className="text-[10px] text-cyan-400 tracking-wide">BUSINESS ADMIN</div>
        </div>
      </div>
      <nav className="flex-1 overflow-y-auto py-3">
        {sections.map((s) => {
          const Icon = s.icon;
          const on = active === s.key;
          return (
            <button
              key={s.key}
              onClick={() => onSelect(s.key)}
              className={`w-full flex items-center gap-3 px-4 py-2.5 text-sm transition ${on ? "bg-cyan-500/15 text-cyan-300 border-l-2 border-cyan-400" : "text-slate-400 hover:text-slate-200 hover:bg-white/5 border-l-2 border-transparent"}`}
            >
              <Icon className="w-4 h-4 shrink-0" />
              <span className="truncate text-left">{s.label}</span>
            </button>
          );
        })}
      </nav>
      <div className="px-4 py-3 border-t border-slate-800 text-[10px] text-slate-500">
        {profile?.company_name ? <div className="text-slate-300 font-semibold text-xs mb-0.5 truncate">{profile.company_name}</div> : null}
        Protected by CyberSentry
      </div>
    </aside>
  );
}