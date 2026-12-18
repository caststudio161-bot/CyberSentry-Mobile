import React, { useState } from "react";
import { Plus, Sparkles, QrCode, ShieldCheck, FileText, AlertOctagon } from "lucide-react";
import { audioSynth } from "@/lib/audioSynth";
import { useLanguage } from "@/lib/LanguageContext";

export default function NumbersTab({
  phoneNumbers,
  maxNumbersAllowed,
  plan,
  activeNumberId,
  onSetActive,
  onDelete,
  onAddStandard,
  onAddPremium,
  onStartRegistry,
  onViewContract,
  onCancelContract,
}) {
  const { t, lang } = useLanguage();
  const [eSimModal, setESimModal] = useState(false);
  const activeNumber = phoneNumbers.find((n) => n.id === activeNumberId) || phoneNumbers[0];

  return (
    <div className="space-y-6 mt-6">
      {/* Top Banner with Tariffs & Actions */}
      <div className="p-5 rounded-3xl bg-gradient-to-r from-cyan-950/40 via-slate-900 to-slate-950 border border-cyan-500/30 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2 flex-wrap">
            <span className="text-sm font-bold text-white">{t("yourPlanLimit")}: <b>{plan}</b></span>
            <span className="px-2 py-0.5 rounded text-[10px] font-mono bg-cyan-500/20 text-cyan-300 border border-cyan-500/30">
              {t("limitNumbers")}: {phoneNumbers.length} / {maxNumbersAllowed}
            </span>
            <span className="px-2 py-0.5 rounded text-[10px] font-mono bg-emerald-500/20 text-emerald-300 border border-emerald-500/30">
              {t("virtualTariffDesc")}
            </span>
          </div>
          <p className="text-xs text-slate-400 mt-1">
            {t("officialContractNote")}
          </p>
        </div>
        <div className="flex flex-wrap items-center gap-2">
          <button
            onClick={onStartRegistry}
            className="px-3.5 py-2 rounded-xl bg-gradient-to-r from-emerald-500 to-teal-500 hover:from-emerald-400 text-slate-950 text-xs font-black flex items-center gap-1.5 shadow-lg shadow-emerald-500/20 transition"
          >
            <ShieldCheck className="w-4 h-4" />
            <span>{t("btnRegistryAnd2ndNumber")}</span>
          </button>
          <button
            onClick={onAddStandard}
            disabled={phoneNumbers.length >= maxNumbersAllowed}
            className="px-3 py-2 rounded-xl bg-cyan-500 hover:bg-cyan-400 disabled:opacity-50 text-slate-950 text-xs font-bold flex items-center gap-1.5 transition"
          >
            <Plus className="w-3.5 h-3.5" />
            <span>{t("btnQuickNumber")}</span>
          </button>
          <button
            onClick={onAddPremium}
            disabled={phoneNumbers.length >= maxNumbersAllowed}
            className="px-3 py-2 rounded-xl bg-gradient-to-r from-amber-500 to-orange-600 hover:from-amber-400 disabled:opacity-50 text-slate-950 text-xs font-bold flex items-center gap-1.5 transition"
          >
            <Sparkles className="w-3.5 h-3.5" />
            <span>{t("btnVipNumber")}</span>
          </button>
          <button
            onClick={() => setESimModal(true)}
            className="px-3 py-2 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white text-xs font-bold flex items-center gap-1.5 transition"
          >
            <QrCode className="w-3.5 h-3.5" />
            <span>{t("btnInstallEsim")}</span>
          </button>
        </div>
      </div>

      {/* Grid of Numbers */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {phoneNumbers.map((num) => {
          const isActive = num.id === activeNumberId;
          const isEsim = num.esim_slot?.toLowerCase().includes("esim 1") || num.type === "esim";
          return (
            <div
              key={num.id}
              className={`p-5 rounded-3xl border transition flex flex-col justify-between ${
                isActive
                  ? "bg-cyan-950/20 border-cyan-500/50 shadow-md shadow-cyan-500/10"
                  : "bg-slate-950/80 border-slate-800"
              }`}
            >
              <div>
                <div className="flex items-center justify-between pb-3 border-b border-slate-800">
                  <div>
                    <span className="text-[11px] font-semibold text-slate-400 block">{num.label}</span>
                    <span className="text-xl font-mono font-bold text-white tracking-wider">{num.phone_number}</span>
                  </div>
                  <div className="flex flex-col items-end gap-1">
                    <span
                      className={`px-2 py-0.5 rounded text-[10px] font-mono font-bold ${
                        num.type === "premium"
                          ? "bg-amber-500/20 text-amber-300 border border-amber-500/30"
                          : "bg-emerald-500/20 text-emerald-300 border border-emerald-500/30"
                      }`}
                    >
                      {num.type === "premium" ? t("vipBusinessLine") : t("standardLine")}
                    </span>
                    <span className="text-[9px] font-mono text-cyan-300 px-1.5 py-0.5 rounded bg-white/5">
                      {isEsim ? t("esimCarrierTariff") : t("tariffRateBadge")}
                    </span>
                  </div>
                </div>

                <div className="py-3 text-xs space-y-1.5 text-slate-400 font-mono">
                  <div className="flex justify-between">
                    <span>{t("slotEsim")}</span>
                    <span className="text-white font-bold">{num.esim_slot}</span>
                  </div>
                  <div className="flex justify-between">
                    <span>{t("carrierLabel")}</span>
                    <span className="text-cyan-400">{num.carrier}</span>
                  </div>
                  <div className="flex justify-between">
                    <span>{t("cardIccid")}</span>
                    <span className="text-slate-300 truncate max-w-[140px]">{num.iccid}</span>
                  </div>
                  <div className="flex justify-between">
                    <span>{t("callTariff")}</span>
                    <span className="text-emerald-400 font-bold">
                      {isEsim ? t("esimCarrierTariff") : t("tariffRateVirtualFull")}
                    </span>
                  </div>
                </div>
              </div>

              {/* Bottom Actions */}
              <div className="pt-3 border-t border-slate-800 flex flex-wrap items-center justify-between gap-2">
                <div className="flex items-center gap-2">
                  <button
                    onClick={() => onSetActive(num.id)}
                    className={`px-3 py-1.5 rounded-xl text-xs font-bold transition ${
                      isActive ? "bg-emerald-500 text-slate-950" : "bg-slate-800 hover:bg-slate-700 text-slate-300"
                    }`}
                  >
                    {isActive ? t("activeLineBtn") : t("setDefaultBtn")}
                  </button>

                  <button
                    onClick={() => onViewContract?.(num)}
                    className="px-2.5 py-1.5 rounded-xl bg-cyan-500/10 hover:bg-cyan-500/20 text-cyan-300 border border-cyan-500/30 text-xs font-semibold flex items-center gap-1 transition"
                    title={t("viewContractBtn")}
                  >
                    <FileText className="w-3.5 h-3.5" />
                    <span>{t("viewContractBtn")}</span>
                  </button>
                </div>

                {/* Cancel Contract & Delete Number */}
                <button
                  onClick={() => onCancelContract?.(num)}
                  className="px-2.5 py-1.5 rounded-xl bg-red-600/10 hover:bg-red-600/20 text-red-400 border border-red-500/20 text-xs font-medium flex items-center gap-1 transition"
                  title={t("cancelContractBtn")}
                >
                  <AlertOctagon className="w-3.5 h-3.5" />
                  <span>{t("cancelContractBtn")}</span>
                </button>
              </div>
            </div>
          );
        })}
      </div>

      {/* eSIM QR Code Modal */}
      {eSimModal && activeNumber && (
        <div
          className="fixed inset-0 z-50 bg-black/80 backdrop-blur-md flex items-center justify-center p-4"
          style={{
            paddingTop: "max(env(safe-area-inset-top), 1rem)",
            paddingBottom: "max(env(safe-area-inset-bottom), 1rem)"
          }}
        >
          <div className="bg-slate-900 border border-slate-700 rounded-3xl p-6 max-w-md w-full space-y-5 shadow-2xl">
            <div className="flex items-center justify-between pb-3 border-b border-slate-800">
              <div className="flex items-center gap-2">
                <QrCode className="w-5 h-5 text-indigo-400" />
                <span className="font-bold text-white text-sm">{t("installEsimProfileTitle")}</span>
              </div>
              <button
                onClick={() => setESimModal(false)}
                className="min-w-[44px] min-h-[44px] flex items-center justify-center text-slate-400 hover:text-white"
              >
                ✕
              </button>
            </div>
            <div className="text-center space-y-3">
              <div className="w-40 h-40 bg-white p-2.5 rounded-2xl mx-auto">
                <div className="grid grid-cols-6 gap-1 w-full h-full">
                  {Array.from({ length: 36 }).map((_, i) => (
                    <div
                      key={i}
                      className={`rounded ${
                        (i * 7 + 3) % 2 === 0 ? "bg-slate-950" : "bg-cyan-600"
                      }`}
                    />
                  ))}
                </div>
              </div>
              <p className="text-xs text-slate-300">
                {t("scanQrEsimDesc")}
              </p>
              <div className="p-3 rounded-xl bg-slate-950 border border-slate-800 font-mono text-[11px] text-slate-400 text-left space-y-1">
                <div>{t("smdpServer")} <span className="text-white">smdp.syncpowerhost.com</span></div>
                <div>{t("matchingId")} <span className="text-cyan-400">SP-LPA-8821-X99</span></div>
              </div>
            </div>
            <button
              onClick={() => {
                audioSynth.playTone(850, "sine", 0.1);
                setESimModal(false);
              }}
              className="w-full py-2.5 rounded-xl bg-cyan-500 hover:bg-cyan-400 text-slate-950 font-bold text-xs transition"
            >
              {t("closeBtn")}
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
