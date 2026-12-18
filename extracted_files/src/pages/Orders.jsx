import React, { useState, useEffect } from "react";
import { ClipboardList, Loader2, FileText, RefreshCw } from "lucide-react";
import { rpGet } from "@/lib/resellportal";
import { useRefresh } from "@/lib/refreshContext";

export default function Orders() {
  const [services, setServices] = useState([]);
  const [loading, setLoading] = useState(true);
  const { setRefreshHandler } = useRefresh();

  const load = async () => {
    setLoading(true);
    const r = await rpGet("/services");
    if (r.ok) setServices(r.data?.services || []);
    setLoading(false);
  };
  useEffect(() => { load(); }, []);
  useEffect(() => { setRefreshHandler(load); return () => setRefreshHandler(null); }, [setRefreshHandler]);

  const total = services.reduce((s, x) => s + Number(x.monthly_amount || x.price || 0), 0);

  return (
    <div className="p-6 max-w-5xl mx-auto space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold flex items-center gap-2"><ClipboardList className="w-6 h-6 text-cyan-400" /> Orders & Billing</h1>
          <p className="text-slate-400 text-sm">Active services synced from your federated ResellPortal account.</p>
        </div>
        <button onClick={load} className="min-h-[44px] px-3 rounded-lg border border-slate-700 text-sm text-slate-300 hover:bg-slate-800 flex items-center gap-2"><RefreshCw className="w-4 h-4" /> Refresh</button>
      </div>

      {loading ? (
        <div className="flex justify-center py-16"><Loader2 className="w-8 h-8 text-cyan-400 animate-spin" /></div>
      ) : services.length === 0 ? (
        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-10 text-center">
          <FileText className="w-10 h-10 text-slate-600 mx-auto mb-3" />
          <p className="text-sm text-slate-400">No active services yet.</p>
          <p className="text-xs text-slate-600 mt-1">Orders placed in WebShop appear here with status, access keys and monthly billing.</p>
        </div>
      ) : (
        <>
          <div className="rounded-2xl bg-slate-900/40 border border-slate-800 overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="text-slate-500 text-left border-b border-slate-800">
                <tr><th className="p-3 font-medium">Service</th><th className="p-3 font-medium">Type</th><th className="p-3 font-medium">Status</th><th className="p-3 font-medium text-right">Monthly</th></tr>
              </thead>
              <tbody>
                {services.map((s) => (
                  <tr key={s.id || s.service_id || s.name} className="border-b border-slate-800/60 last:border-0">
                    <td className="p-3 font-medium">{s.name || s.service_name}</td>
                    <td className="p-3 text-slate-400 capitalize">{s.type || s.service_type || "service"}</td>
                    <td className="p-3"><span className={`text-xs px-2 py-1 rounded-full ${s.status === "active" ? "bg-emerald-500/10 text-emerald-400" : "bg-amber-500/10 text-amber-400"}`}>{s.status || "active"}</span></td>
                    <td className="p-3 text-right font-mono text-cyan-400">€{Number(s.monthly_amount || s.price || 0).toFixed(2)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <div className="flex justify-end text-sm">Consolidated monthly total: <span className="font-bold text-cyan-400 font-mono ml-2">€{total.toFixed(2)}</span></div>
        </>
      )}
      <p className="text-xs text-slate-600">Billing is consolidated monthly and synced with the SyncPower Portal. Premium packages are independent of external-operator add-on licenses and are not bundled.</p>
    </div>
  );
}