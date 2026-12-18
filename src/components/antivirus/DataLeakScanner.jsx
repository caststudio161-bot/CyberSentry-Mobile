import React, { useState } from "react";
import { base44 } from "@/api/base44Client";
import { useLanguage } from "@/lib/LanguageContext";
import {
  Activity, Mail, Phone, MapPin, User, Loader2, ShieldCheck, AlertTriangle,
  Send, KeyRound, ArrowLeft, ExternalLink, Globe,
} from "lucide-react";

const TYPES = [
  { id: "email", icon: Mail, labelKey: "leakTypeEmail" },
  { id: "phone", icon: Phone, labelKey: "leakTypePhone" },
  { id: "address", icon: MapPin, labelKey: "leakTypeAddress" },
  { id: "app", icon: User, labelKey: "leakTypeApp" },
];

const RISK = {
  high: { label: "leakRiskHigh", cls: "bg-red-500/10 border-red-500/30 text-red-300" },
  medium: { label: "leakRiskMedium", cls: "bg-amber-500/10 border-amber-500/30 text-amber-300" },
  low: { label: "leakRiskLow", cls: "bg-slate-500/10 border-slate-500/30 text-slate-300" },
  none: { label: "leakRiskLow", cls: "bg-emerald-500/10 border-emerald-500/30 text-emerald-300" },
};

// Data Leak Scan: checks whether an email, phone number, address or app
// username is exposed on the public internet. Results are gated behind a
// one-time code emailed to the address being checked (or the account email).
export default function DataLeakScanner({ profile }) {
  const { t } = useLanguage();
  const [type, setType] = useState("email");
  const [value, setValue] = useState("");
  const [step, setStep] = useState("form"); // form | otp | done
  const [pendingId, setPendingId] = useState(null);
  const [authEmail, setAuthEmail] = useState("");
  const [code, setCode] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [result, setResult] = useState(null);

  const sendCode = async () => {
    if (!value.trim()) { setError(t("leakValue")); return; }
    setLoading(true); setError("");
    try {
      const res = await base44.functions.invoke("startLeakScan", {
        target_type: type,
        target_value: value.trim(),
        auth_email: profile?.email,
      });
      const data = res?.data || res;
      if (data?.error) { setError(data.error); return; }
      setPendingId(data.id);
      setAuthEmail(data.auth_email);
      setStep("otp");
    } catch (e) {
      setError(e?.response?.data?.error || e.message || "Error");
    }
    setLoading(false);
  };

  const verify = async () => {
    if (code.length < 6) return;
    setLoading(true); setError("");
    try {
      const res = await base44.functions.invoke("verifyLeakScan", { id: pendingId, code: code.trim() });
      const data = res?.data || res;
      if (data?.error) { setError(data.error); return; }
      setResult(data);
      setStep("done");
    } catch (e) {
      setError(e?.response?.data?.error || e.message || "Error");
    }
    setLoading(false);
  };

  const reset = () => {
    setStep("form"); setValue(""); setCode(""); setResult(null); setError(""); setPendingId(null);
  };

  const exposures = result?.exposures || [];
  const services = result?.services || [];
  const risk = result?.risk_level || "low";

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-cyan-500/20 p-5 space-y-4">
      <div className="flex items-center gap-2">
        <Activity className="w-5 h-5 text-cyan-400" />
        <h3 className="font-semibold text-sm">{t("leakTitle")}</h3>
      </div>
      <p className="text-xs text-slate-500">{t("leakDesc")}</p>

      {step === "form" && (
        <>
          <div className="grid grid-cols-4 gap-2">
            {TYPES.map((tp) => {
              const I = tp.icon;
              const active = type === tp.id;
              return (
                <button key={tp.id} onClick={() => setType(tp.id)} className={`min-h-[52px] rounded-lg border flex flex-col items-center justify-center gap-1 text-[11px] font-bold ${active ? "bg-cyan-500/10 border-cyan-500/40 text-cyan-300" : "bg-slate-800/30 border-slate-800 text-slate-400"}`}>
                  <I className="w-4 h-4" /> {t(tp.labelKey)}
                </button>
              );
            })}
          </div>
          <input
            value={value}
            onChange={(e) => setValue(e.target.value)}
            placeholder={t("leakValue")}
            className="w-full min-h-[44px] rounded-lg bg-slate-950 border border-slate-800 px-3 text-sm text-slate-200"
          />
          <button
            onClick={sendCode}
            disabled={loading || !value.trim()}
            className="w-full min-h-[44px] rounded-lg bg-gradient-to-r from-cyan-500 to-blue-600 text-white text-sm font-bold flex items-center justify-center gap-2 disabled:opacity-60"
          >
            {loading ? <Loader2 className="w-4 h-4 animate-spin" /> : <Send className="w-4 h-4" />}
            {loading ? t("leakSending") : t("leakSendCode")}
          </button>
        </>
      )}

      {step === "otp" && (
        <>
          <div className="rounded-lg bg-cyan-500/10 border border-cyan-500/30 text-cyan-200 text-xs px-3 py-2.5">
            {t("leakCodeSent")} <span className="font-mono break-all">{authEmail}</span>
          </div>
          <input
            value={code}
            onChange={(e) => setCode(e.target.value.replace(/\D/g, "").slice(0, 6))}
            placeholder={t("leakEnterCode")}
            inputMode="numeric"
            className="w-full min-h-[48px] rounded-lg bg-slate-950 border border-slate-800 px-3 text-center text-lg font-mono tracking-widest text-slate-200"
          />
          <button
            onClick={verify}
            disabled={loading || code.length < 6}
            className="w-full min-h-[44px] rounded-lg bg-gradient-to-r from-cyan-500 to-blue-600 text-white text-sm font-bold flex items-center justify-center gap-2 disabled:opacity-60"
          >
            {loading ? <Loader2 className="w-4 h-4 animate-spin" /> : <KeyRound className="w-4 h-4" />}
            {loading ? t("leakVerifying") : t("leakVerify")}
          </button>
          <div className="flex gap-2">
            <button onClick={() => { setStep("form"); setError(""); }} className="flex-1 min-h-[40px] rounded-lg border border-slate-700 text-slate-400 text-xs flex items-center justify-center gap-1.5">
              <ArrowLeft className="w-3.5 h-3.5" /> {t("leakBack")}
            </button>
            <button onClick={sendCode} disabled={loading} className="flex-1 min-h-[40px] rounded-lg border border-slate-700 text-slate-400 text-xs flex items-center justify-center gap-1.5">
              {t("leakResend")}
            </button>
          </div>
        </>
      )}

      {step === "done" && result && (
        <>
          <div className="flex items-center gap-2 flex-wrap">
            <span className={`text-xs px-2.5 py-1 rounded-full border ${RISK[risk]?.cls || RISK.low.cls}`}>
              {t(RISK[risk]?.label || "leakRiskLow")}
            </span>
            <span className="text-xs text-slate-500">{result.sources_count} {t("leakExposures")}</span>
            <button onClick={reset} className="ml-auto text-xs text-cyan-400 font-bold flex items-center gap-1">
              <ArrowLeft className="w-3.5 h-3.5" /> {t("leakBack")}
            </button>
          </div>

          <div className="rounded-lg bg-slate-950/60 border border-slate-800 p-3">
            <p className="text-xs text-slate-400 mb-1">{t("leakSummary")}</p>
            <p className="text-sm text-slate-200">{result.summary}</p>
          </div>

          {exposures.length > 0 ? (
            <div className="space-y-2">
              {exposures.map((e, i) => (
                <div key={i} className="rounded-lg bg-slate-950/60 border border-slate-800 p-3">
                  <div className="flex items-center gap-2 mb-1">
                    <AlertTriangle className={`w-4 h-4 shrink-0 ${e.risk === "high" ? "text-red-400" : e.risk === "medium" ? "text-amber-400" : "text-slate-400"}`} />
                    <span className="text-sm font-semibold text-slate-200 truncate flex-1">{e.source || "—"}</span>
                    <span className={`text-[10px] px-1.5 py-0.5 rounded border ${RISK[e.risk]?.cls || RISK.low.cls}`}>{e.risk || "low"}</span>
                  </div>
                  {e.type && <p className="text-xs text-slate-500">{e.type}</p>}
                  {e.url && (
                    <a href={e.url} target="_blank" rel="noreferrer" className="text-xs text-cyan-400 hover:underline flex items-center gap-1 mt-1 break-all">
                      <ExternalLink className="w-3 h-3 shrink-0" /> {e.url}
                    </a>
                  )}
                </div>
              ))}
            </div>
          ) : (
            <div className="rounded-lg bg-emerald-500/10 border border-emerald-500/30 text-emerald-300 text-xs px-3 py-2.5 flex items-center gap-2">
              <ShieldCheck className="w-4 h-4" /> {t("leakNoExposure")}
            </div>
          )}

          {services.length > 0 && (
            <div>
              <p className="text-xs text-slate-400 mb-2 flex items-center gap-1.5">
                <Globe className="w-3.5 h-3.5 text-cyan-400" /> {t("leakServices")}
              </p>
              <div className="flex flex-wrap gap-1.5">
                {services.map((s, i) => (
                  <span key={i} className="text-[11px] px-2 py-1 rounded-lg bg-slate-800/40 border border-slate-800 text-slate-300">{s}</span>
                ))}
              </div>
            </div>
          )}
        </>
      )}

      {error && (
        <div className="rounded-lg bg-red-500/10 border border-red-500/30 text-red-300 text-xs px-3 py-2.5">{error}</div>
      )}
    </div>
  );
}