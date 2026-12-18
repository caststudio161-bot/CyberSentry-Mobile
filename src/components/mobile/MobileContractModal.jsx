import React from "react";
import { Download, Printer, ShieldCheck, X, AlertOctagon, User, Building2, Phone } from "lucide-react";
import { toast } from "@/components/ui/use-toast";
import { useLanguage } from "@/lib/LanguageContext";

export default function MobileContractModal({ contract, open, onClose, onCancelContract }) {
  const { t } = useLanguage();
  if (!open || !contract) return null;

  const isCancelled = contract.status === "CANCELLED";
  const { provider, user, number, tariff, contract_id, created_at, terms } = contract;

  const handlePrint = () => {
    window.print();
  };

  const handleDownload = () => {
    try {
      const dataStr = "data:text/json;charset=utf-8," + encodeURIComponent(JSON.stringify(contract, null, 2));
      const downloadAnchor = document.createElement("a");
      downloadAnchor.setAttribute("href", dataStr);
      downloadAnchor.setAttribute("download", `Contract_${contract_id}.json`);
      document.body.appendChild(downloadAnchor);
      downloadAnchor.click();
      downloadAnchor.remove();
      toast({ title: t("downloadFileBtn"), description: `Contract ${contract_id} saved.` });
    } catch (_) {
      toast({ title: "Error", variant: "destructive" });
    }
  };

  return (
    <div
      className="fixed inset-0 z-[110] bg-black/85 backdrop-blur-md flex items-center justify-center p-3 sm:p-5 overflow-y-auto"
      style={{
        paddingTop: "max(env(safe-area-inset-top), 1rem)",
        paddingBottom: "max(env(safe-area-inset-bottom), 1rem)"
      }}
    >
      <div className="bg-slate-950 border border-cyan-500/40 rounded-3xl p-5 sm:p-7 max-w-2xl w-full space-y-5 shadow-2xl relative my-auto">
        {/* Header */}
        <div className="flex items-start justify-between gap-3 pb-4 border-b border-white/10">
          <div className="flex items-center gap-3">
            <img
              src={provider.logo_url}
              alt="SyncPower Mobile Logo"
              className="w-12 h-12 object-contain rounded-xl bg-white/5 p-1 border border-white/10 shadow"
            />
            <div>
              <div className="flex items-center gap-2">
                <h3 className="font-black text-white text-base sm:text-lg">
                  {t("contractOfficialTitle")}
                </h3>
                <span
                  className={`text-[10px] font-mono px-2 py-0.5 rounded font-bold ${
                    isCancelled
                      ? "bg-red-500/20 text-red-400 border border-red-500/30"
                      : "bg-emerald-500/20 text-emerald-400 border border-emerald-500/30"
                  }`}
                >
                  {isCancelled ? t("contractCancelled") : t("contractActive")}
                </span>
              </div>
              <p className="text-xs text-slate-400 font-mono mt-0.5">
                {t("contractIdLabel")}: <span className="text-cyan-400 font-bold">{contract_id}</span> • {t("contractDateLabel")}: {created_at}
              </p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="min-w-[40px] min-h-[40px] flex items-center justify-center rounded-xl bg-white/5 hover:bg-white/10 text-slate-400 hover:text-white transition"
            aria-label={t("close")}
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Parties Box */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-3.5 text-xs">
          {/* Provider Data */}
          <div className="p-3.5 rounded-2xl bg-white/5 border border-white/10 space-y-1.5">
            <div className="flex items-center gap-1.5 text-cyan-300 font-bold text-xs uppercase tracking-wider">
              <Building2 className="w-4 h-4 text-cyan-400" />
              <span>{t("serviceOwnerProvider")}</span>
            </div>
            <p className="font-bold text-white text-sm">{provider.company_name}</p>
            <p className="text-slate-300 font-medium">{provider.division}</p>
            <p className="text-slate-400 font-mono leading-relaxed">{provider.address}</p>
            <p className="text-cyan-400 font-mono">{provider.email}</p>
            <p className="text-[11px] text-slate-500 font-mono">{t("telecomLicense")}: {provider.telecom_license}</p>
          </div>

          {/* User Data */}
          <div className="p-3.5 rounded-2xl bg-white/5 border border-white/10 space-y-1.5">
            <div className="flex items-center gap-1.5 text-emerald-300 font-bold text-xs uppercase tracking-wider">
              <User className="w-4 h-4 text-emerald-400" />
              <span>{t("subscriberUser")}</span>
            </div>
            <p className="font-bold text-white text-sm">{user.name}</p>
            <p className="text-slate-300 font-mono">{user.email}</p>
            <p className="text-slate-400 font-mono">{t("clientIdLabel")}: {user.client_id}</p>
            <div className="pt-1.5 border-t border-white/10 mt-2">
              <div className="flex items-center gap-1.5 text-slate-200">
                <Phone className="w-3.5 h-3.5 text-cyan-400" />
                <span className="font-bold font-mono text-cyan-300">{number.phone_number}</span>
              </div>
              <p className="text-[11px] text-slate-400 mt-0.5">{number.type} ({number.slot})</p>
            </div>
          </div>
        </div>

        {/* Assigned Hardware and Network Specifications */}
        <div className="p-3.5 rounded-2xl bg-slate-900/90 border border-slate-800 space-y-2 text-xs font-mono">
          <div className="flex items-center justify-between text-slate-300 border-b border-slate-800 pb-1.5">
            <span className="text-slate-400">{t("serialIccid")}</span>
            <span className="text-white font-bold">{number.iccid}</span>
          </div>
          <div className="flex items-center justify-between text-slate-300 border-b border-slate-800 pb-1.5">
            <span className="text-slate-400">{t("virtualDeviceImei")}</span>
            <span className="text-cyan-300 font-bold">{number.imei}</span>
          </div>
          <div className="flex items-center justify-between text-slate-300">
            <span className="text-slate-400">{t("euiccEidId")}</span>
            <span className="text-slate-300 truncate max-w-[280px]">{number.eid}</span>
          </div>
        </div>

        {/* Tariff Details */}
        <div className="p-3.5 rounded-2xl bg-gradient-to-r from-emerald-950/40 to-cyan-950/40 border border-emerald-500/30 space-y-1.5">
          <h4 className="font-bold text-xs uppercase tracking-wider text-emerald-300 flex items-center gap-1.5">
            <ShieldCheck className="w-4 h-4 text-emerald-400" />
            <span>{t("tariffPaymentTerms")}</span>
          </h4>
          {tariff.rate_per_min_pence ? (
            <div className="space-y-1 text-xs text-slate-200">
              <p className="font-bold text-white text-sm">
                {tariff.description || `${t("tariffVirtualPence")}`}
              </p>
            </div>
          ) : (
            <div className="space-y-1 text-xs text-slate-200">
              <p className="font-bold text-white text-sm">{tariff.plan_name}</p>
              <p className="text-cyan-300">• {tariff.calls}</p>
              <p className="text-slate-300">• {tariff.data_pool}</p>
              <p className="text-[11px] text-slate-400 mt-1">{tariff.billing_note}</p>
            </div>
          )}
        </div>

        {/* Contract Terms */}
        <div className="p-3 rounded-2xl bg-white/5 border border-white/10 max-h-36 overflow-y-auto text-[11px] text-slate-300 space-y-1 leading-relaxed">
          {terms.map((termText, idx) => (
            <p key={idx}>{termText}</p>
          ))}
        </div>

        {/* Action Buttons */}
        <div className="flex flex-wrap items-center justify-between gap-2.5 pt-2 border-t border-white/10">
          <div className="flex items-center gap-2">
            <button
              onClick={handleDownload}
              className="px-3.5 py-2 rounded-xl bg-white/10 hover:bg-white/15 text-slate-200 text-xs font-bold flex items-center gap-1.5 transition"
            >
              <Download className="w-3.5 h-3.5 text-cyan-400" />
              <span>{t("downloadFileBtn")}</span>
            </button>
            <button
              onClick={handlePrint}
              className="px-3.5 py-2 rounded-xl bg-white/10 hover:bg-white/15 text-slate-200 text-xs font-bold flex items-center gap-1.5 transition"
            >
              <Printer className="w-3.5 h-3.5 text-cyan-400" />
              <span>{t("printBtn")}</span>
            </button>
          </div>

          <div className="flex items-center gap-2">
            {!isCancelled && onCancelContract && (
              <button
                onClick={() => onCancelContract(contract)}
                className="px-3.5 py-2 rounded-xl bg-red-600/20 hover:bg-red-600/30 border border-red-500/40 text-red-300 text-xs font-bold flex items-center gap-1.5 transition"
              >
                <AlertOctagon className="w-3.5 h-3.5 text-red-400" />
                <span>{t("cancelContractAndRelease")}</span>
              </button>
            )}
            <button
              onClick={onClose}
              className="px-4 py-2 rounded-xl bg-cyan-500 hover:bg-cyan-400 text-slate-950 font-black text-xs transition"
            >
              {t("close")}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
