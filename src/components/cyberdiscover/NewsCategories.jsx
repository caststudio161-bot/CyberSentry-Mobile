import React, { useState, useEffect } from "react";
import { base44 } from "@/api/base44Client";
import { Loader2, Newspaper } from "lucide-react";

// Categorized news with images. Categories include the requested topics plus
// an "AI Browse" channel. Headlines + photos pulled live via InvokeLLM.
const CATEGORIES = ["News", "World", "Sport", "Area", "Century", "Travel", "Quotes", "Day", "AI Browse"];

export default function NewsCategories({ country }) {
  const [cat, setCat] = useState("News");
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState(false);

  useEffect(() => {
    (async () => {
      setLoading(true); setErr(false); setItems([]);
      try {
        const res = await base44.integrations.Core.InvokeLLM({
          prompt: `Return the latest "${cat}" articles and headlines (a mix of ${country || "the user's country"} and world). Provide up to 6 items. For each item give a title, the publisher/source, a one-line summary, a url, and a relevant image url (a real, publicly accessible photo URL from the web for that story).`,
          add_context_from_internet: true,
          model: "gemini_3_flash",
          response_json_schema: {
            type: "object",
            properties: {
              articles: {
                type: "array",
                items: {
                  type: "object",
                  properties: {
                    title: { type: "string" },
                    source: { type: "string" },
                    summary: { type: "string" },
                    url: { type: "string" },
                    image_url: { type: "string" },
                  },
                },
              },
            },
          },
        });
        setItems(res.articles || []);
      } catch (e) { setErr(true); }
      setLoading(false);
    })();
  }, [cat, country]);

  return (
    <div className="rounded-2xl bg-white/5 border border-white/10 p-4">
      <h3 className="font-semibold text-sm flex items-center gap-2 mb-3 text-white"><Newspaper className="w-4 h-4 text-cyan-300" /> Aktualności</h3>
      <div className="flex gap-1.5 overflow-x-auto pb-2 mb-2 -mx-1 px-1">
        {CATEGORIES.map((c) => (
          <button key={c} onClick={() => setCat(c)} className={`shrink-0 min-h-[32px] px-3 rounded-full text-xs border transition-all ${cat === c ? "bg-cyan-500/15 border-cyan-400/40 text-cyan-300" : "bg-slate-800/40 border-slate-700 text-slate-400"}`}>{c}</button>
        ))}
      </div>
      {loading ? (
        <div className="flex items-center gap-2 text-slate-400 text-sm py-8 justify-center"><Loader2 className="w-4 h-4 animate-spin" /> Pobieram artykuły…</div>
      ) : err ? (
        <p className="text-xs text-amber-400 py-4 text-center">Aktualności niedostępne — spróbuj ponownie.</p>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          {items.map((a, i) => (
            <a key={i} href={a.url} target="_blank" rel="noopener noreferrer" className="group rounded-xl overflow-hidden bg-slate-950/40 border border-white/5 hover:border-cyan-400/30">
              <div className="h-28 bg-slate-800 overflow-hidden">
                {a.image_url ? (
                  <img src={a.image_url} alt="" className="w-full h-full object-cover group-hover:scale-105 transition-transform" onError={(e) => { e.currentTarget.parentElement.style.display = "none"; }} />
                ) : <div className="w-full h-full flex items-center justify-center text-slate-600"><Newspaper className="w-8 h-8" /></div>}
              </div>
              <div className="p-2.5">
                <span className="text-[10px] px-1.5 py-0.5 rounded bg-cyan-500/15 text-cyan-300 font-bold">{a.source || "WEB"}</span>
                <p className="text-sm text-slate-100 leading-snug mt-1 line-clamp-2">{a.title}</p>
                {a.summary && <p className="text-xs text-slate-400 mt-1 line-clamp-2">{a.summary}</p>}
              </div>
            </a>
          ))}
        </div>
      )}
    </div>
  );
}