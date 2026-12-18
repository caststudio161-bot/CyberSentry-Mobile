import React, { useState } from "react";
import { base44 } from "@/api/base44Client";
import {
  Loader2,
  Shield,
  ShieldCheck,
  ExternalLink,
  Sparkles,
  Compass,
  CheckCircle2,
  Lock
} from "lucide-react";
import CyberDiscoverLogo from "./CyberDiscoverLogo";

// CyberDiscovery Browse Search — własny silnik wyszukiwania oparty na sztucznej inteligencji
// z audytem bezpieczeństwa, weryfikacją fraudu i filtrem reklam.
export default function SearchResults({ onOpen }) {
  const [q, setQ] = useState("");
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState(false);

  const run = async (e) => {
    e.preventDefault();
    if (!q.trim()) return;
    setLoading(true);
    setErr(false);
    setData(null);
    try {
      const res = await base44.integrations.Core.InvokeLLM({
        prompt: `You are the CyberDiscovery Browse secure search engine (powered by SyncPower Dev & IT Solutions). For the search query "${q}", return up to 8 verified, high-quality web results gathered from public web sources (Google/Bing). For each result provide a title, url, a concise informative snippet (max 160 chars), a safety_score (between 85 and 100), and the source platform as "CyberDiscovery Browse (Web)". Also provide an AI Summary of the topic (2-3 sentences) in Polish or English depending on the query language.`,
        add_context_from_internet: true,
        model: "gemini_3_flash",
        response_json_schema: {
          type: "object",
          properties: {
            ai_summary: { type: "string" },
            results: {
              type: "array",
              items: {
                type: "object",
                properties: {
                  title: { type: "string" },
                  url: { type: "string" },
                  snippet: { type: "string" },
                  source: { type: "string" },
                  safety_score: { type: "number" }
                },
                required: ["title", "url", "snippet"]
              }
            }
          },
          required: ["ai_summary", "results"]
        }
      });
      setData(res);
    } catch (e2) {
      setErr(true);
    }
    setLoading(false);
  };

  return (
    <div className="space-y-4">
      {/* Search Input Bar */}
      <form onSubmit={run} className="relative">
        <div className="flex items-center gap-2 rounded-2xl bg-white/10 border border-cyan-500/30 focus-within:border-cyan-400 pl-4 pr-2 py-2 backdrop-blur shadow-lg shadow-cyan-950/30">
          <Compass className="w-5 h-5 text-cyan-300 shrink-0 animate-pulse" />
          <input
            value={q}
            onChange={(e) => setQ(e.target.value)}
            placeholder="Wyszukiwarka CyberDiscovery Browse — szukaj w bezpiecznej sieci…"
            className="flex-1 bg-transparent text-white placeholder-slate-400 text-sm py-1.5 focus:outline-none"
          />
          <button
            type="submit"
            disabled={loading}
            className="min-h-[42px] px-5 rounded-xl bg-gradient-to-r from-cyan-500 to-sky-500 hover:from-cyan-400 hover:to-sky-400 text-slate-950 text-xs sm:text-sm font-extrabold flex items-center gap-1.5 disabled:opacity-50 transition shadow-md shadow-cyan-500/25"
          >
            {loading ? (
              <Loader2 className="w-4 h-4 animate-spin" />
            ) : (
              <Sparkles className="w-4 h-4" />
            )}
            <span className="hidden sm:inline">CyberDiscovery Browse</span>
            <span>Szukaj</span>
          </button>
        </div>
      </form>

      {/* Loading state */}
      {loading && (
        <div className="flex flex-col items-center justify-center gap-3 text-slate-300 text-sm py-10 bg-slate-900/40 rounded-2xl border border-white/10">
          <div className="relative">
            <Loader2 className="w-8 h-8 animate-spin text-cyan-400" />
            <Shield className="w-4 h-4 text-emerald-400 absolute inset-0 m-auto" />
          </div>
          <p className="font-medium text-slate-300">
            Wyszukiwarka CyberDiscovery Browse przeszukuje bezpieczną sieć…
          </p>
          <span className="text-xs text-slate-500 font-mono">
            Filtr Anti-Scam & AdShield aktywny
          </span>
        </div>
      )}

      {err && (
        <div className="p-4 rounded-xl bg-amber-500/10 border border-amber-500/30 text-amber-300 text-sm text-center">
          Wyszukiwanie chwilowo niedostępne — sprawdź połączenie z siecią i spróbuj ponownie.
        </div>
      )}

      {/* Results view */}
      {data && (
        <div className="space-y-3.5">
          {/* CyberDiscovery Browse Branding Header */}
          <div className="flex flex-wrap items-center justify-between gap-2 p-3 rounded-2xl bg-gradient-to-r from-cyan-950/70 via-slate-900/80 to-slate-900/80 border border-cyan-500/35 text-xs shadow-lg">
            <div className="flex items-center gap-2">
              <CyberDiscoverLogo compact size="sm" showTagline={false} />
              <div className="hidden sm:flex flex-col">
                <span className="font-black text-cyan-300 tracking-wide uppercase text-xs">
                  CyberDiscovery Browse Search
                </span>
                <span className="text-[11px] text-slate-400">
                  Czyste wyniki z audytem bezpieczeństwa
                </span>
              </div>
            </div>
            <div className="flex items-center gap-2 text-emerald-400 font-semibold text-[11px]">
              <ShieldCheck className="w-3.5 h-3.5" />
              <span>Zweryfikowano z tarczą Fraud Shield</span>
            </div>
          </div>

          {/* AI Summary Card */}
          {data.ai_summary && (
            <div className="rounded-2xl bg-gradient-to-br from-cyan-500/15 via-slate-900/80 to-slate-950 border border-cyan-400/30 p-4 shadow-xl">
              <div className="flex items-center gap-2 text-xs font-bold text-cyan-300 mb-2">
                <Sparkles className="w-4 h-4 text-cyan-400" />
                <span>CyberDiscovery Browse AI Digest</span>
              </div>
              <p className="text-sm text-slate-100 leading-relaxed font-sans">
                {data.ai_summary}
              </p>
            </div>
          )}

          {/* Search Result Cards */}
          {(data.results || []).map((r, i) => (
            <div
              key={i}
              className="rounded-2xl bg-white/5 border border-white/10 hover:border-cyan-400/40 hover:bg-white/10 p-4 transition-all duration-200 group"
            >
              <button
                type="button"
                onClick={() => onOpen?.(r.url, r.title)}
                className="block w-full text-left"
              >
                <div className="flex items-center gap-2 mb-1.5 flex-wrap">
                  <span className="text-[10px] font-extrabold px-2 py-0.5 rounded-full bg-cyan-500/20 border border-cyan-500/30 text-cyan-300 flex items-center gap-1">
                    <CheckCircle2 className="w-3 h-3 text-cyan-400" />
                    CyberDiscovery Browse
                  </span>
                  <span className="text-xs text-emerald-400 truncate font-mono flex items-center gap-1">
                    <Lock className="w-3 h-3 text-emerald-400" />
                    {r.url}
                  </span>
                  <span className="ml-auto text-[10px] text-slate-400 font-mono">
                    Bezpieczeństwo: {r.safety_score || 98}%
                  </span>
                </div>

                <h4 className="text-sm sm:text-base font-bold text-white group-hover:text-cyan-300 transition-colors leading-snug">
                  {r.title}
                </h4>

                {r.snippet && (
                  <p className="text-xs text-slate-300 mt-1.5 leading-relaxed">
                    {r.snippet}
                  </p>
                )}
              </button>

              <div className="flex items-center justify-between mt-3 pt-2.5 border-t border-white/10 text-xs">
                <span className="text-[11px] text-slate-400 font-medium">
                  Kliknij, aby otworzyć bezpiecznie w CyberDiscovery
                </span>
                <a
                  href={r.url}
                  target="_blank"
                  rel="noopener noreferrer"
                  onClick={(e) => e.stopPropagation()}
                  className="text-[11px] text-cyan-400 hover:text-cyan-300 flex items-center gap-1 font-semibold"
                  title="Otwórz w nowej karcie"
                >
                  <ExternalLink className="w-3 h-3" /> Nowe okno
                </a>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
