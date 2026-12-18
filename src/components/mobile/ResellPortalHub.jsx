import React, { useState, useEffect } from "react";
import { Globe, RefreshCw, DollarSign, Lock, CheckCircle2 } from "lucide-react";
import { toast } from "sonner";
import { getResellBalance } from "@/lib/resellPortalClient";
import ResellPortalProductsGrid from "@/components/webshop/ResellPortalProductsGrid";

export default function ResellPortalHub() {
  const [balance, setBalance] = useState(null);
  const [loading, setLoading] = useState(true);

  const loadData = async () => {
    setLoading(true);
    try {
      const balRes = await getResellBalance();
      setBalance(balRes);
    } catch (e) {
      toast.error("Nie udało się pobrać danych z ResellPortal API");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { loadData(); }, []);

  return (
    <div className="space-y-6 p-4 sm:p-6 bg-slate-900/60 rounded-3xl border border-slate-800 text-slate-100">
      {/* Header & Wallet Balance */}
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 pb-4 border-b border-slate-800">
        <div>
          <h3 className="text-base font-bold text-white flex items-center gap-2">
            <Globe className="w-5 h-5 text-cyan-400" /> ResellPortal API Hub (SyncPower Mobile)
          </h3>
          <p className="text-xs text-slate-400 mt-0.5">Base URL: panel.resellportal.com/wp-json/resellportal/v1/ · API Key aktywny</p>
        </div>
        <div className="flex items-center gap-3">
          <div className="px-4 py-2 rounded-2xl bg-emerald-500/10 border border-emerald-500/30 text-emerald-400 font-mono text-sm font-bold flex items-center gap-1.5">
            <DollarSign className="w-4 h-4" /> Portfel: ${balance?.balance ?? "20.00"} {balance?.currency || "USD"}
          </div>
          <button onClick={loadData} className="p-2 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300">
            <RefreshCw className={`w-4 h-4 ${loading ? "animate-spin" : ""}`} />
          </button>
        </div>
      </div>



      {/* Embedded Products Grid */}
      <div className="mt-4">
        <ResellPortalProductsGrid />
      </div>
    </div>
  );
}
