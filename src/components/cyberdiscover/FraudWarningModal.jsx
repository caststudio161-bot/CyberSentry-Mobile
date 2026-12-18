import React from "react";
import { ShieldAlert, ArrowLeft, BookOpen, AlertOctagon } from "lucide-react";

export default function FraudWarningModal({
  securityInfo,
  onGoBack,
  onOpenReader,
  onProceedAnyway,
}) {
  return (
    <div className="rounded-2xl border-2 border-red-500/50 bg-slate-950/95 p-6 text-slate-100 shadow-2xl max-w-2xl mx-auto my-4 text-center">
      <div className="w-16 h-16 rounded-2xl bg-red-500/20 border border-red-500/40 text-red-400 flex items-center justify-center mx-auto mb-4 animate-pulse">
        <ShieldAlert className="w-10 h-10" />
      </div>

      <div className="inline-block px-3 py-1 rounded-full bg-red-500/20 border border-red-500/30 text-red-300 text-xs font-bold uppercase tracking-wider mb-2">
        CyberSentry Fraud & Scam Shield — Poziom Zagrożenia: Krytyczny
      </div>

      <h2 className="text-xl sm:text-2xl font-black text-white mb-2">
        Podejrzenie Oszustwa lub Wyłudzenia Danych!
      </h2>

      <p className="text-sm text-red-300 mb-4 max-w-lg mx-auto font-medium">
        CyberDiscover zablokował bezpośrednie połączenie z witryną{" "}
        <span className="font-mono text-white underline break-all">{securityInfo.domain}</span>.
      </p>

      {/* Threat box */}
      <div className="rounded-xl bg-red-950/40 border border-red-500/30 p-4 text-left text-xs space-y-2 mb-6 max-w-lg mx-auto">
        <div className="flex items-center gap-2 text-red-400 font-bold">
          <AlertOctagon className="w-4 h-4 shrink-0" />
          Typ zagrożenia: {securityInfo.threatType || "Wykryto złośliwe oprogramowanie / oszustwo"}
        </div>
        <p className="text-slate-300 leading-relaxed">
          {securityInfo.threatReason ||
            "Strona wykazuje cechy fałszywej witryny stworzonej w celu wyłudzenia danych logowania, kart płatniczych lub numerów PESEL/SSN."}
        </p>
        <div className="pt-1 text-[11px] text-slate-400 border-t border-red-500/20">
          Ocena zaufania CyberSentry:{" "}
          <span className="text-red-400 font-bold">{securityInfo.score}/100 (Niebezpieczna)</span>
        </div>
      </div>

      {/* Action buttons */}
      <div className="flex flex-col sm:flex-row items-center justify-center gap-3">
        <button
          onClick={onGoBack}
          className="w-full sm:w-auto min-h-[44px] px-6 rounded-xl bg-red-600 hover:bg-red-500 text-white font-bold text-sm flex items-center justify-center gap-2 shadow-lg transition"
        >
          <ArrowLeft className="w-4 h-4" /> Wróć do bezpiecznej strony (Zalecane)
        </button>

        <button
          onClick={onOpenReader}
          className="w-full sm:w-auto min-h-[44px] px-5 rounded-xl bg-white/10 hover:bg-white/15 text-slate-200 font-semibold text-sm flex items-center justify-center gap-2 border border-white/15 transition"
        >
          <BookOpen className="w-4 h-4 text-cyan-400" /> Bezpieczny podgląd tekstowy
        </button>
      </div>

      <div className="mt-5 pt-4 border-t border-white/10 text-[11px] text-slate-500">
        Jesteś pewien, że to błąd?{" "}
        <button
          onClick={onProceedAnyway}
          className="text-slate-400 hover:text-red-300 underline font-semibold ml-1 transition"
        >
          Kontynuuj mimo to (Izolowane środowisko)
        </button>
      </div>
    </div>
  );
}
