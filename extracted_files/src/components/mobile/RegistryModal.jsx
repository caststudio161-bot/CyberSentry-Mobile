import React from "react";
import { ShieldCheck, RefreshCw, CheckCircle, CheckCircle2 } from "lucide-react";
import { useLanguage } from "@/lib/LanguageContext";

export default function RegistryModal({ open, auditing, auditStep, auditedData, onClose, onClaim, onReroll }) {
  const { t, lang } = useLanguage();
  if (!open) return null;

  const stepLabels = [
    t("auditStep1"),
    t("auditStep2"),
    t("auditStep3"),
    t("auditStep4"),
  ];

  return (
    <div className="fixed inset-0 z-50 bg-black/85 backdrop-blur-md flex items-center justify-center p-4" style={{ paddingTop: "max(env(safe-area-inset-top), 1rem)", paddingBottom: "max(env(safe-area-inset-bottom), 1rem)" }}>
      <div className="bg-slate-900 border border-emerald-500/50 rounded-3xl p-6 max-w-lg w-full space-y-5 shadow-2xl">
        <div className="flex items-center justify-between pb-3 border-b border-slate-800">
          <div className="flex items-center gap-2.5">
            <div className="w-9 h-9 rounded-xl bg-emerald-500/20 border border-emerald-500/40 flex items-center justify-center text-emerald-400">
              <ShieldCheck className="w-5 h-5" />
            </div>
            <div>
              <h3 className="font-bold text-white text-sm">{t("telecomRegistryAudit")}</h3>
              <p className="text-[11px] max-lg:text-sm text-slate-400">{t("telecomRegistryDesc")}</p>
            </div>
          </div>
          <button onClick={onClose} aria-label="Close" className="min-w-[44px] min-h-[44px] flex items-center justify-center text-slate-400 hover:text-white p-1 rounded-lg focus:outline-none focus-visible:ring-2 focus-visible:ring-cyan-400">✕</button>
        </div>

        {auditing ? (
          <div className="py-8 text-center space-y-5">
            <div className="w-16 h-16 mx-auto rounded-full bg-emerald-500/10 border-2 border-emerald-400 flex items-center justify-center text-emerald-400 animate-pulse">
              <RefreshCw className="w-8 h-8 animate-spin" />
            </div>
            <div>
              <h4 className="font-bold text-base text-white">{t("searchingRegistries")}</h4>
              <p className="text-xs max-lg:text-sm text-slate-400 mt-1">{t("queryUkeHlrWhatsapp")}</p>
            </div>
            <div className="space-y-2 text-left max-w-sm mx-auto font-mono text-xs max-lg:text-sm">
              {stepLabels.map((label, idx) => {
                const step = idx + 1;
                const done = auditStep > step;
                const current = auditStep === step;
                return (
                  <div key={idx} className={`flex items-center gap-2.5 p-2 rounded-lg ${auditStep >= step ? "bg-slate-800 text-emerald-300" : "text-slate-600"}`}>
                    <CheckCircle className={`w-4 h-4 ${done ? "text-emerald-400" : current ? "animate-pulse text-cyan-400" : "text-slate-600"}`} />
                    <span>{label}</span>
                  </div>
                );
              })}
            </div>
          </div>
        ) : auditedData ? (
          <div className="space-y-4">
            <div className="p-4 rounded-2xl bg-gradient-to-r from-emerald-950/40 to-slate-950 border border-emerald-500/40">
              <div className="flex items-center justify-between">
                <span className="text-[11px] max-lg:text-sm font-bold text-emerald-400 uppercase font-mono tracking-wider">{t("verifiedCleanNumber")}</span>
                <span className="px-2 py-0.5 rounded text-[10px] max-lg:text-sm font-bold bg-emerald-500/20 text-emerald-300 border border-emerald-500/30">{t("clean100")}</span>
              </div>
              <div className="text-2xl font-black font-mono text-white mt-1 tracking-wider">{auditedData.phone_number}</div>
              <span className="text-xs max-lg:text-sm text-slate-400 mt-1 block">{t("cleanNumberDesc")}</span>
            </div>
            <div className="p-3.5 rounded-xl bg-slate-950 border border-slate-800 font-mono text-xs max-lg:text-sm space-y-2.5">
              <Row label={lang === "pl" ? "Rejestr UKE / OFCOM:" : lang === "es" ? "Registro Regulador:" : "Telecom Authority (OFCOM/UKE):"} value={auditedData.uke_status} color="text-emerald-400" />
              <Row label={lang === "pl" ? "Stan bazy HLR:" : lang === "es" ? "Estado HLR:" : "HLR Switch Status:"} value={auditedData.hlr_status} color="text-emerald-400" />
              <Row label="WhatsApp Meta / Signal:" value={auditedData.whatsapp_status} color="text-cyan-400" />
              <Row label={lang === "pl" ? "Indeks spamu / blacklist:" : lang === "es" ? "Puntuación de spam:" : "Spam / Blacklist Score:"} value={auditedData.spam_score} color="text-emerald-400" last />
            </div>
            <div className="flex flex-col sm:flex-row gap-2.5 pt-2">
              <button
                onClick={onClaim}
                className="flex-1 py-3 rounded-xl bg-gradient-to-r from-emerald-500 to-teal-500 hover:from-emerald-400 text-slate-950 font-black text-xs max-lg:text-sm flex items-center justify-center gap-2 shadow-lg shadow-emerald-500/25 transition"
              >
                <CheckCircle2 className="w-4 h-4" />
                <span>{t("claimNumberBtn")}</span>
              </button>
              <button
                onClick={onReroll}
                className="px-4 py-3 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-200 font-bold text-xs max-lg:text-sm flex items-center justify-center gap-1.5 transition"
              >
                <RefreshCw className="w-3.5 h-3.5" />
                <span>{t("rerollNumberBtn")}</span>
              </button>
            </div>
          </div>
        ) : null}
      </div>
    </div>
  );
}

function Row({ label, value, color, last }) {
  return (
    <div className={`flex items-center justify-between ${last ? "" : "pb-2 border-b border-slate-800/80"}`}>
      <span className="text-slate-400">{label}</span>
      <span className={`${color} font-semibold text-right`}>{value}</span>
    </div>
  );
}
