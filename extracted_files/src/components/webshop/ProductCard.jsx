import React from "react";
import { Plus } from "lucide-react";

export default function ProductCard({ title, subtitle, priceLabel, badge, onAdd, disabled }) {
  return (
    <div className="flex flex-col rounded-xl bg-slate-900/40 border border-slate-800 p-4">
      <div className="flex-1">
        <div className="flex items-start justify-between gap-2">
          <h4 className="text-sm font-semibold leading-snug">{title}</h4>
          {badge && <span className="shrink-0 text-[10px] px-2 py-0.5 rounded-full bg-cyan-500/10 text-cyan-400 border border-cyan-500/20 uppercase">{badge}</span>}
        </div>
        {subtitle && <p className="text-xs text-slate-500 mt-1 line-clamp-2">{subtitle}</p>}
      </div>
      <div className="flex items-center justify-between mt-3">
        <span className="text-sm font-bold text-cyan-400 font-mono">{priceLabel}</span>
        <button
          onClick={onAdd}
          disabled={disabled}
          aria-label={`Add ${title} to cart`}
          className="min-h-[44px] px-3 rounded-lg bg-emerald-500/10 border border-emerald-500/30 text-emerald-400 text-xs font-bold hover:bg-emerald-500/20 disabled:opacity-40 flex items-center gap-1.5"
        >
          <Plus className="w-3.5 h-3.5" /> Add
        </button>
      </div>
    </div>
  );
}