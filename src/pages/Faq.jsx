import React, { useState, useMemo } from "react";
import { useLanguage } from "@/lib/LanguageContext";
import { HelpCircle, Search } from "lucide-react";
import FaqItem from "@/components/faq/FaqItem";
import { getFaq } from "@/lib/faqContent";

export default function Faq() {
  const { lang } = useLanguage();
  const currentLang = lang || "en";
  const groups = useMemo(() => getFaq(lang), [lang]);
  const [query, setQuery] = useState("");

  const q = query.trim().toLowerCase();
  const filtered = q
    ? groups
        .map((g) => ({
          ...g,
          items: g.items.filter(
            (it) => it.q.toLowerCase().includes(q) || it.a.toLowerCase().includes(q)
          ),
        }))
        .filter((g) => g.items.length > 0)
    : groups;

  return (
    <div className="p-6 max-w-3xl mx-auto space-y-6 pb-24">
      <div>
        <h1 className="text-2xl font-bold flex items-center gap-2"><HelpCircle className="w-6 h-6 text-cyan-400" /> FAQ</h1>
        <p className="text-slate-400 text-sm">Odpowiedzi na najczęstsze pytania o korzystanie z aplikacji CyberSentry.</p>
      </div>

      <div className="relative">
        <Search className="w-4 h-4 text-slate-500 absolute left-3 top-1/2 -translate-y-1/2" />
        <input
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder="Szukaj pytania…"
          className="w-full min-h-[44px] rounded-xl bg-slate-900/40 border border-slate-800 pl-9 pr-3 text-sm text-slate-200 focus:border-cyan-500 focus:outline-none"
        />
      </div>

      {filtered.length === 0 ? (
        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-10 text-center">
          <HelpCircle className="w-10 h-10 text-slate-600 mx-auto mb-3" />
          <p className="text-sm text-slate-400">Brak wyników dla „{query}”.</p>
        </div>
      ) : (
        <div className="space-y-6">
          {filtered.map((g, gi) => (
            <div key={g.category}>
              <h2 className="text-sm font-bold text-cyan-400 uppercase tracking-wide mb-2 flex items-center gap-2">
                <HelpCircle className="w-4 h-4" /> {g.category}
              </h2>
              <div className="space-y-2">
                {g.items.map((it, ii) => (
                  <FaqItem key={`${gi}-${ii}`} question={it.q} answer={it.a} />
                ))}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}