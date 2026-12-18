import React, { useState, useEffect } from "react";
import { base44 } from "@/api/base44Client";
import { Newspaper, Loader2, ExternalLink, Globe } from "lucide-react";

// Latest headlines — national + world — pulled live via InvokeLLM web context.
export default function NewsStrip({ country }) {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [err, setErr] = useState(false);

  useEffect(() => {
    (async () => {
      try {
        const res = await base44.integrations.Core.InvokeLLM({
          prompt: `Give the latest top news headlines from today — a mix of national (${country || "the user's country"}) and world news. Return up to 8 headlines, each with a title, the publisher/source name, a one-line summary, and a url.`,
          add_context_from_internet: true,
          model: "gemini_3_flash",
          response_json_schema: {
            type: "object",
            properties: {
              headlines: {
                type: "array",
                items: {
                  type: "object",
                  properties: {
                    title: { type: "string" },
                    source: { type: "string" },
                    summary: { type: "string" },
                    url: { type: "string" },
                  },
                },
              },
            },
          },
        });
        setItems(res.headlines || []);
      } catch (e) { setErr(true); }
      setLoading(false);
    })();
  }, []);

  return (
    <div className="rounded-2xl bg-white/5 border border-white/10 p-4">
      <h3 className="font-semibold text-sm flex items-center gap-2 mb-3 text-white">
        <Newspaper className="w-4 h-4 text-cyan-300" /> Latest News
        <span className="ml-auto text-[10px] text-slate-400 flex items-center gap-1"><Globe className="w-3 h-3" /> {country || "World"}</span>
      </h3>
      {loading ? (
        <div className="flex items-center gap-2 text-slate-400 text-sm py-6 justify-center"><Loader2 className="w-4 h-4 animate-spin" /> Fetching live headlines…</div>
      ) : err ? (
        <p className="text-xs text-amber-400 py-4 text-center">Live news unavailable — try again later.</p>
      ) : items.length === 0 ? (
        <p className="text-xs text-slate-500 py-4 text-center">No headlines right now.</p>
      ) : (
        <div className="space-y-2 max-h-64 overflow-y-auto pr-1">
          {items.map((h, i) => (
            <a
              key={i}
              href={h.url || "#"}
              target="_blank"
              rel="noopener noreferrer"
              className="block p-2.5 rounded-lg bg-slate-950/40 hover:bg-slate-950/70 border border-white/5"
            >
              <div className="flex items-start gap-2">
                <span className="text-[10px] mt-0.5 px-1.5 py-0.5 rounded bg-cyan-500/15 text-cyan-300 font-bold shrink-0">{(h.source || "WEB").slice(0, 10)}</span>
                <div className="flex-1 min-w-0">
                  <p className="text-sm text-slate-100 leading-snug">{h.title}</p>
                  {h.summary && <p className="text-xs text-slate-400 mt-0.5 line-clamp-2">{h.summary}</p>}
                </div>
                <ExternalLink className="w-3.5 h-3.5 text-slate-500 shrink-0 mt-1" />
              </div>
            </a>
          ))}
        </div>
      )}
    </div>
  );
}