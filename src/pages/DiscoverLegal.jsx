import React from "react";
import { useNavigate, useParams, Link } from "react-router-dom";
import { ChevronLeft, Shield, FileText, Lock, ShieldAlert, ShieldCheck, Copy } from "lucide-react";
import { toast } from "sonner";
import { discoverContent, DISCOVER_LEGAL_KEYS, getBrowserLanguage } from "@/lib/cyberDiscoverContent";

export default function DiscoverLegal() {
  const { doc } = useParams();
  const navigate = useNavigate();
  const lang = getBrowserLanguage();
  const content = discoverContent(lang);
  const valid = DISCOVER_LEGAL_KEYS.includes(doc);
  const item = valid ? content.legal[doc] : null;

  const legalNav = [
    { key: "terms", label: lang === "pl" ? "Warunki (Terms)" : "Terms & Conditions", icon: FileText },
    { key: "privacy", label: lang === "pl" ? "Prywatność" : "Privacy Policy", icon: Lock },
    { key: "rules", label: lang === "pl" ? "Zasady (Rules)" : "Rules of Use", icon: FileText },
    { key: "regulations", label: lang === "pl" ? "Regulamin" : "Regulations", icon: ShieldCheck },
    { key: "data_protection", label: lang === "pl" ? "Ochrona Danych (GDPR)" : "Data Protection", icon: ShieldAlert },
    { key: "zero_trust", label: lang === "pl" ? "Zasada Zero-Trust" : "Zero-Trust Policy", icon: ShieldCheck },
  ];

  const copyDoc = () => {
    if (!item) return;
    const text = `${item.title}\n${item.subtitle || ""}\n\n${item.body.join("\n\n")}\n\n${content.about.copyright}`;
    navigator.clipboard.writeText(text);
    toast.success(lang === "pl" ? "Skopiowano treść dokumentu do schowka" : "Document copied to clipboard");
  };

  return (
    <div className="min-h-[100dvh] bg-[#070b14] text-slate-100 flex flex-col">
      {/* Top Header */}
      <div className="sticky top-0 z-20 bg-[#090f1d]/95 backdrop-blur-md border-b border-white/10 flex items-center justify-between px-3 py-3">
        <div className="flex items-center gap-2">
          <button
            onClick={() => navigate(-1)}
            className="min-w-[40px] min-h-[40px] flex items-center justify-center rounded-xl text-slate-300 hover:text-white hover:bg-white/10 transition"
          >
            <ChevronLeft className="w-5 h-5" />
          </button>
          <div className="flex items-center gap-2">
            <div className="p-1.5 rounded-lg bg-cyan-500/15 border border-cyan-500/30 text-cyan-300">
              <Shield className="w-4 h-4" />
            </div>
            <div>
              <h1 className="font-extrabold text-sm sm:text-base text-white">
                {item?.title || "Legal Document"}
              </h1>
              <p className="text-[10px] text-slate-400 font-mono">
                CyberDiscovery Browse • Legal & Regulatory Framework
              </p>
            </div>
          </div>
        </div>

        <div className="flex items-center gap-1.5">
          <button
            onClick={copyDoc}
            className="px-3 py-1.5 rounded-xl bg-white/5 hover:bg-white/10 border border-white/10 text-xs font-semibold text-slate-300 flex items-center gap-1.5 transition"
            title="Kopiuj tekst dokumentu"
          >
            <Copy className="w-3.5 h-3.5" />
            <span className="hidden sm:inline">Kopiuj</span>
          </button>
        </div>
      </div>

      {/* Navigation Tabs between legal docs */}
      <div className="bg-[#0b1222] border-b border-white/10 px-3 py-2 flex items-center gap-1.5 overflow-x-auto no-scrollbar shrink-0">
        {legalNav.map((l) => (
          <Link
            key={l.key}
            to={`/discover/legal/${l.key}`}
            className={`px-3 py-1.5 rounded-xl text-xs font-semibold whitespace-nowrap transition flex items-center gap-1.5 ${
              doc === l.key
                ? "bg-cyan-500 text-slate-950 font-bold shadow-md shadow-cyan-500/20"
                : "bg-white/5 text-slate-300 hover:bg-white/10"
            }`}
          >
            <l.icon className="w-3.5 h-3.5" />
            <span>{l.label}</span>
          </Link>
        ))}
      </div>

      {/* Document Body */}
      <div className="flex-1 px-4 py-8 max-w-3xl mx-auto w-full space-y-6">
        {item ? (
          <article className="space-y-6">
            <header className="border-b border-white/10 pb-4">
              <div className="inline-block px-3 py-1 rounded-full bg-cyan-500/10 border border-cyan-500/30 text-cyan-300 text-xs font-mono font-bold uppercase tracking-wider mb-2">
                SyncPower Legal Compliance Standard
              </div>
              <h2 className="text-xl sm:text-2xl font-black text-white tracking-tight">
                {item.title}
              </h2>
              {item.subtitle && (
                <p className="text-sm text-cyan-300/90 font-medium mt-1">
                  {item.subtitle}
                </p>
              )}
              <div className="flex flex-wrap items-center gap-3 text-xs text-slate-400 mt-3 pt-3 border-t border-white/5">
                <span>{content.about.network}</span>
                <span>•</span>
                <span>{content.about.owner}</span>
                {item.lastUpdated && (
                  <>
                    <span>•</span>
                    <span className="text-emerald-400 font-medium">
                      Ostatnia aktualizacja: {item.lastUpdated}
                    </span>
                  </>
                )}
              </div>
            </header>

            <div className="space-y-4 text-slate-200 text-sm sm:text-[15px] leading-relaxed">
              {item.body.map((paragraph, idx) => (
                <div
                  key={idx}
                  className="p-4 rounded-2xl bg-white/[0.03] border border-white/5 hover:border-cyan-500/20 transition-all space-y-1"
                >
                  <p className="leading-relaxed">{paragraph}</p>
                </div>
              ))}
            </div>

            <footer className="mt-10 pt-6 border-t border-white/10 space-y-2 text-center text-xs text-slate-400">
              <p className="font-mono text-cyan-300">
                CyberDiscovery Browse • SyncPower Dev &amp; IT Solutions, United Kingdom
              </p>
              <p className="text-[11px] text-slate-500 font-mono">
                {content.about.copyright}
              </p>
            </footer>
          </article>
        ) : (
          <div className="text-center py-20 space-y-3">
            <p className="text-slate-400 text-sm">Nie odnaleziono dokumentu.</p>
            <Link
              to="/discover/legal/terms"
              className="inline-block px-4 py-2 rounded-xl bg-cyan-500 text-slate-950 text-xs font-bold"
            >
              Przejdź do Warunków Korzystania (Terms)
            </Link>
          </div>
        )}
      </div>
    </div>
  );
}
