import React from "react";
import { ArrowRight, Lightbulb, Sparkles } from "lucide-react";

const CATEGORY_STYLE = {
  threat_alert: { label: "Alert zagrożeń", cls: "bg-red-500/15 text-red-400 border-red-500/30" },
  how_to: { label: "Poradnik", cls: "bg-cyan-500/15 text-cyan-400 border-cyan-500/30" },
  cybercrime: { label: "Cyberprzestępczość", cls: "bg-violet-500/15 text-violet-400 border-violet-500/30" },
  scam: { label: "Oszustwa", cls: "bg-amber-500/15 text-amber-400 border-amber-500/30" },
  device_protection: { label: "Ochrona urządzenia", cls: "bg-emerald-500/15 text-emerald-400 border-emerald-500/30" },
  family: { label: "Ochrona rodziny", cls: "bg-pink-500/15 text-pink-400 border-pink-500/30" },
  app_update: { label: "Aktualizacja aplikacji", cls: "bg-blue-500/15 text-blue-400 border-blue-500/30" },
  lifehack: { label: "Lifehack", cls: "bg-teal-500/15 text-teal-400 border-teal-500/30" },
};

export default function ArticleCard({ article, onOpen }) {
  const cat = CATEGORY_STYLE[article.category] || CATEGORY_STYLE.how_to;
  return (
    <button
      onClick={() => onOpen(article)}
      className="text-left group rounded-2xl bg-slate-900/40 border border-slate-800 overflow-hidden hover:border-cyan-500/30 transition-all flex flex-col"
    >
      {article.image_url ? (
        <div className="aspect-video bg-slate-950 overflow-hidden">
          <img src={article.image_url} alt={article.title} className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500" loading="lazy" />
        </div>
      ) : (
        <div className="aspect-video bg-gradient-to-br from-slate-800 to-slate-950 flex items-center justify-center">
          <Sparkles className="w-8 h-8 text-slate-600" />
        </div>
      )}
      <div className="p-4 flex flex-col flex-1">
        <div className="flex items-center gap-2 mb-2">
          <span className={`text-[10px] font-bold px-2 py-0.5 rounded-full border ${cat.cls}`}>{cat.label}</span>
          {article.is_app_update && <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-blue-500/15 text-blue-400 border border-blue-500/30">Aktualizacja</span>}
        </div>
        <h3 className="font-semibold text-sm leading-snug mb-1.5 line-clamp-2">{article.title}</h3>
        <p className="text-xs text-slate-500 line-clamp-3 flex-1">{article.excerpt}</p>
        {article.lifehack && (
          <div className="mt-3 flex items-center gap-1.5 text-[11px] text-teal-400">
            <Lightbulb className="w-3.5 h-3.5 shrink-0" />
            <span className="truncate">Lifehack</span>
          </div>
        )}
        <div className="mt-3 flex items-center gap-1 text-xs text-cyan-400 font-medium">
          Czytaj <ArrowRight className="w-3.5 h-3.5 group-hover:translate-x-0.5 transition-transform" />
        </div>
      </div>
    </button>
  );
}