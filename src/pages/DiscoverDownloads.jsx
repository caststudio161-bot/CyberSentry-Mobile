import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { ChevronLeft, Download, Trash2, ShieldCheck, ShieldAlert } from "lucide-react";
import { useLanguage } from "@/lib/LanguageContext";
import { getDownloads, saveDownloads } from "@/lib/browserTabs";

// Downloads list for CyberDiscover. Shows files "downloaded" inside the
// browser (recorded locally) with antivirus scan status and remove action.
export default function DiscoverDownloads() {
  const navigate = useNavigate();
  const { lang } = useLanguage();
  const en = lang !== "pl";
  const [items, setItems] = useState([]);

  useEffect(() => { setItems(getDownloads()); }, []);

  const remove = (i) => {
    const n = items.filter((_, idx) => idx !== i);
    setItems(n); saveDownloads(n);
  };
  const clearAll = () => { setItems([]); saveDownloads([]); };

  return (
    <div className="min-h-[100dvh] bg-[#0a0f1c] text-slate-100">
      <div className="sticky top-0 z-20 bg-[#0a0f1c] border-b border-slate-800 flex items-center gap-2 px-3 py-3">
        <button onClick={() => navigate(-1)} className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded-lg text-slate-300 hover:bg-slate-800"><ChevronLeft className="w-5 h-5" /></button>
        <h1 className="font-semibold text-lg flex-1 flex items-center gap-2"><Download className="w-5 h-5 text-cyan-400" /> {en ? "Downloads" : "Pobrane pliki"}</h1>
        {items.length > 0 && <button onClick={clearAll} className="text-xs text-red-400 hover:text-red-300 px-2">{en ? "Clear all" : "Wyczyść"}</button>}
      </div>

      <div className="px-4 py-4 space-y-4 max-w-2xl mx-auto">
        {items.length === 0 ? (
          <div className="text-center py-12 text-slate-500">
            <Download className="w-10 h-10 mx-auto mb-2 opacity-50" />
            <p className="text-sm">{en ? "No downloads yet. Files saved from the browser will appear here." : "Brak pobrań. Pliki zapisane z przeglądarki pojawią się tutaj."}</p>
          </div>
        ) : (
          <div className="space-y-1.5">
            {items.map((d, i) => (
              <div key={i} className="flex items-center gap-3 p-3 rounded-xl bg-slate-900/50 border border-slate-800">
                <div className="w-9 h-9 rounded-lg bg-cyan-500/10 flex items-center justify-center shrink-0"><Download className="w-4 h-4 text-cyan-400" /></div>
                <div className="min-w-0 flex-1">
                  <p className="text-sm text-slate-100 truncate">{d.name}</p>
                  <p className="text-xs text-slate-500 truncate">{d.url || d.domain || ""}</p>
                </div>
                {d.scanned ? (
                  <span className="text-[11px] text-emerald-300 flex items-center gap-1 shrink-0"><ShieldCheck className="w-3.5 h-3.5" /> {en ? "Safe" : "Bezpieczny"}</span>
                ) : d.threat ? (
                  <span className="text-[11px] text-red-300 flex items-center gap-1 shrink-0"><ShieldAlert className="w-3.5 h-3.5" /> {en ? "Threat" : "Zagrożenie"}</span>
                ) : null}
                <button onClick={() => remove(i)} className="text-slate-500 hover:text-red-400 shrink-0 min-w-[40px] min-h-[40px] flex items-center justify-center"><Trash2 className="w-4 h-4" /></button>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}