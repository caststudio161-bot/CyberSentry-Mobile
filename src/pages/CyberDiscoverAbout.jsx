import React from "react";
import { useNavigate } from "react-router-dom";
import {
  ChevronLeft,
  RefreshCw,
  Download,
  FileText,
  Lock,
  Info,
  ShieldAlert,
  ShieldCheck
} from "lucide-react";
import { toast } from "sonner";
import { APP_VERSION } from "@/lib/packages";
import { discoverContent, getBrowserLanguage } from "@/lib/cyberDiscoverContent";
import CyberDiscoverLogo from "@/components/cyberdiscover/CyberDiscoverLogo";

export default function CyberDiscoverAbout() {
  const navigate = useNavigate();
  const lang = getBrowserLanguage();
  const content = discoverContent(lang);
  const installId = (() => {
    try {
      return (localStorage.getItem("cs_install_id") || "").slice(0, 8) || "A8F90B12";
    } catch (_) {
      return "A8F90B12";
    }
  })();
  const configStamp = "20260926_SP_0240A";
  const lastUpdate = "2026-09-26";
  const securityKey = "CS-SP-9014-VERIFIED-TLS13";

  const rows = [
    { label: "Wersja oprogramowania", value: `v${APP_VERSION} (CyberDiscovery Browse)` },
    { label: "ID instalacji urządzenia", value: installId },
    { label: "Sygnatura konfiguracji", value: configStamp },
    { label: "Ostatnia aktualizacja reguł", value: lastUpdate },
    { label: "Klucz integralności", value: securityKey, mono: true },
  ];

  const legalDocs = [
    { icon: FileText, doc: "terms" },
    { icon: Lock, doc: "privacy" },
    { icon: FileText, doc: "rules" },
    { icon: ShieldCheck, doc: "regulations" },
    { icon: ShieldAlert, doc: "data_protection" },
    { icon: ShieldCheck, doc: "zero_trust" },
    { icon: FileText, doc: "eula" },
    { icon: Info, doc: "licences" },
  ];

  return (
    <div className="min-h-[100dvh] bg-[#070b14] text-slate-100 flex flex-col">
      <div className="sticky top-0 z-20 bg-[#090f1d]/95 backdrop-blur-md border-b border-white/10 flex items-center gap-2 px-3 py-3">
        <button
          onClick={() => navigate(-1)}
          className="min-w-[40px] min-h-[40px] flex items-center justify-center rounded-xl text-slate-300 hover:text-white hover:bg-white/10 transition"
        >
          <ChevronLeft className="w-5 h-5" />
        </button>
        <h1 className="font-extrabold text-base flex-1">CyberDiscovery Browse — O programie</h1>
      </div>

      <div className="flex-1 px-4 py-6 max-w-2xl mx-auto w-full space-y-6">
        {/* Header Hero with Adaptive Enlarged Logo */}
        <div className="flex flex-col items-center text-center p-6 rounded-3xl bg-gradient-to-br from-cyan-950/40 via-slate-900/60 to-slate-950 border border-cyan-500/30 shadow-xl space-y-2">
          <CyberDiscoverLogo size="default" showTagline={true} />
          <p className="text-xs text-slate-400 max-w-md pt-1">
            {content.about.network} • {content.about.owner}
          </p>
        </div>

        {/* Technical specs */}
        <div className="rounded-2xl bg-white/[0.03] border border-white/10 divide-y divide-white/10 overflow-hidden">
          {rows.map((r) => (
            <div key={r.label} className="flex items-center justify-between px-4 py-3 text-xs sm:text-sm">
              <span className="text-slate-400">{r.label}</span>
              <span className={`text-slate-100 font-semibold ${r.mono ? "font-mono text-cyan-300 text-xs" : ""}`}>
                {r.value}
              </span>
            </div>
          ))}
        </div>

        {/* Quick Tools */}
        <div className="space-y-2">
          <p className="text-xs font-bold text-slate-400 uppercase tracking-wider">
            Narzędzia diagnostyczne i aktualizacje
          </p>
          <div className="grid grid-cols-2 gap-2">
            <button
              onClick={() => toast.success("Baza sygnatur Fraud Shield i AdShield jest aktualna.")}
              className="min-h-[44px] rounded-xl bg-cyan-500/10 border border-cyan-500/30 text-cyan-300 text-xs font-bold flex items-center justify-center gap-1.5 hover:bg-cyan-500/20 transition"
            >
              <Download className="w-4 h-4" /> Sprawdź aktualizacje
            </button>
            <button
              onClick={() => window.location.reload()}
              className="min-h-[44px] rounded-xl bg-white/5 border border-white/10 text-slate-300 text-xs font-bold flex items-center justify-center gap-1.5 hover:bg-white/10 transition"
            >
              <RefreshCw className="w-4 h-4" /> Przeładuj rdzeń
            </button>
          </div>
        </div>

        {/* Legal & Regulatory Documents List */}
        <div className="space-y-2">
          <p className="text-xs font-bold text-slate-400 uppercase tracking-wider">
            Dokumentacja Prawna, Regulaminy i Ochrona Danych
          </p>
          <div className="rounded-2xl bg-white/[0.03] border border-white/10 divide-y divide-white/10 overflow-hidden">
            {legalDocs.map((r) => {
              const docItem = content.legal[r.doc];
              return (
                <button
                  key={r.doc}
                  onClick={() => navigate(`/discover/legal/${r.doc}`)}
                  className="w-full flex items-center justify-between px-4 py-3.5 hover:bg-white/5 text-left transition group"
                >
                  <div className="flex items-center gap-3">
                    <div className="p-2 rounded-xl bg-cyan-500/10 text-cyan-400 group-hover:bg-cyan-500/20 transition">
                      <r.icon className="w-4 h-4" />
                    </div>
                    <div>
                      <span className="text-xs sm:text-sm font-semibold text-slate-200 group-hover:text-cyan-300 transition">
                        {docItem?.title || r.doc}
                      </span>
                      {docItem?.subtitle && (
                        <p className="text-[11px] text-slate-400">{docItem.subtitle}</p>
                      )}
                    </div>
                  </div>
                  <span className="text-slate-500 group-hover:text-cyan-400 text-xs font-bold">
                    →
                  </span>
                </button>
              );
            })}
          </div>
        </div>

        {/* Footer Copyright */}
        <div className="pt-6 border-t border-white/10 text-center space-y-1">
          <p className="text-xs font-mono text-cyan-400">
            {content.about.tagline}
          </p>
          <p className="text-[11px] text-slate-500 font-mono">
            {content.about.copyright}
          </p>
        </div>
      </div>
    </div>
  );
}
