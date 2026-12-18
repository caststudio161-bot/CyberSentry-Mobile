import React, { useState, useEffect } from "react";
import { base44 } from "@/api/base44Client";
import { useLanguage } from "@/lib/LanguageContext";
import { Newspaper, Sparkles, Loader2, RefreshCw, Filter } from "lucide-react";
import { toast } from "@/components/ui/use-toast";
import ArticleCard from "@/components/news/ArticleCard";
import ArticleReader from "@/components/news/ArticleReader";

const CATEGORIES = [
  { id: "all", label: "Wszystkie" },
  { id: "threat_alert", label: "Alerty zagrożeń" },
  { id: "how_to", label: "Poradniki" },
  { id: "cybercrime", label: "Cyberprzestępczość" },
  { id: "scam", label: "Oszustwa" },
  { id: "device_protection", label: "Ochrona urządzenia" },
  { id: "family", label: "Ochrona rodziny" },
  { id: "app_update", label: "Aktualizacje aplikacji" },
];

export default function News() {
  const { t } = useLanguage();
  const [articles, setArticles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [active, setActive] = useState(null);
  const [filter, setFilter] = useState("all");
  const [isAdmin, setIsAdmin] = useState(false);
  const [profile, setProfile] = useState(null);
  const [generating, setGenerating] = useState(false);

  useEffect(() => { load(); }, []);

  const load = async () => {
    try {
      const me = await base44.auth.me();
      setIsAdmin(me?.role === "admin");
      try {
        const profs = await base44.entities.UserProfile.filter({ email: me.email });
        if (profs[0]) setProfile(profs[0]);
      } catch (_) {}
      const list = await base44.entities.SecurityArticle.list("-created_date", 60);
      setArticles(list);
    } catch (e) {
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  const generate = async () => {
    setGenerating(true);
    try {
      const res = await base44.functions.invoke("generateSecurityArticle", {
        language: profile?.language || "en",
      });
      if (res?.data?.ok) {
        toast({ title: "Artykuł wygenerowany", description: res.data.article?.title });
        load();
      } else {
        toast({ title: "Generowanie nie powiodło się", variant: "destructive" });
      }
    } catch (e) {
      toast({ title: "Generowanie nie powiodło się", variant: "destructive" });
    }
    setGenerating(false);
  };

  const filtered = filter === "all" ? articles : articles.filter((a) => a.category === filter);

  return (
    <div className="p-6 max-w-5xl mx-auto space-y-6 pb-24">
      <div className="flex items-center justify-between flex-wrap gap-3">
        <div>
          <h1 className="text-2xl font-bold flex items-center gap-2"><Newspaper className="w-6 h-6 text-cyan-400" /> Aktualności i Bezpieczeństwo</h1>
          <p className="text-slate-400 text-sm">Artykuły o zagrożeniach, ochronie urządzeń i aktualizacjach — pisane przez AI co miesiąc.</p>
        </div>
        <div className="flex items-center gap-2">
          <button onClick={load} className="min-h-[44px] px-3 rounded-lg border border-slate-700 text-slate-300 text-sm flex items-center gap-1.5"><RefreshCw className="w-4 h-4" /> Odśwież</button>
          {isAdmin && (
            <button onClick={generate} disabled={generating} className="min-h-[44px] px-3 rounded-lg bg-gradient-to-r from-cyan-500 to-blue-600 text-white text-sm font-bold flex items-center gap-1.5 disabled:opacity-50">
              {generating ? <Loader2 className="w-4 h-4 animate-spin" /> : <Sparkles className="w-4 h-4" />}
              {generating ? "Generowanie…" : "Wygeneruj artykuł AI"}
            </button>
          )}
        </div>
      </div>

      {/* Category filter */}
      <div className="flex items-center gap-2 overflow-x-auto pb-1 -mx-1 px-1">
        <Filter className="w-4 h-4 text-slate-500 shrink-0" />
        {CATEGORIES.map((c) => (
          <button
            key={c.id}
            onClick={() => setFilter(c.id)}
            className={`shrink-0 min-h-[36px] px-3 rounded-full text-xs font-medium border transition-colors ${
              filter === c.id ? "bg-cyan-500/15 text-cyan-400 border-cyan-500/30" : "bg-slate-900/40 text-slate-400 border-slate-800"
            }`}
          >
            {c.label}
          </button>
        ))}
      </div>

      {loading ? (
        <div className="flex items-center justify-center py-16"><Loader2 className="w-7 h-7 text-cyan-400 animate-spin" /></div>
      ) : filtered.length === 0 ? (
        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-10 text-center">
          <Newspaper className="w-10 h-10 text-slate-600 mx-auto mb-3" />
          <p className="text-sm text-slate-400">Brak artykułów w tej kategorii.</p>
          {isAdmin && <p className="text-xs text-slate-500 mt-1">Naciśnij „Wygeneruj artykuł AI”, aby utworzyć pierwszy.</p>}
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {filtered.map((a) => (
            <ArticleCard key={a.id} article={a} onOpen={setActive} />
          ))}
        </div>
      )}

      <ArticleReader article={active} onClose={() => setActive(null)} />
    </div>
  );
}