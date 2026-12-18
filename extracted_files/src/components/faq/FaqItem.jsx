import React, { useState } from "react";
import { ChevronDown, HelpCircle } from "lucide-react";

export default function FaqItem({ question, answer, defaultOpen = false }) {
  const [open, setOpen] = useState(defaultOpen);
  return (
    <div className={`rounded-xl border transition-colors ${open ? "bg-slate-900/60 border-cyan-500/30" : "bg-slate-900/40 border-slate-800"}`}>
      <button
        onClick={() => setOpen((o) => !o)}
        className="w-full min-h-[52px] flex items-center gap-3 p-4 text-left"
        aria-expanded={open}
      >
        <HelpCircle className={`w-5 h-5 shrink-0 ${open ? "text-cyan-400" : "text-slate-500"}`} />
        <span className="flex-1 text-sm font-medium text-slate-100">{question}</span>
        <ChevronDown className={`w-4 h-4 text-slate-400 transition-transform ${open ? "rotate-180" : ""}`} />
      </button>
      {open && (
        <div className="px-4 pb-4 pl-12 text-sm text-slate-400 leading-relaxed whitespace-pre-line">
          {answer}
        </div>
      )}
    </div>
  );
}