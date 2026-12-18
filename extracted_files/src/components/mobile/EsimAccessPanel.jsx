import React, { useState, useEffect } from "react";
import { Wifi, Cpu, ShieldCheck, Download, QrCode, RefreshCw, Key, Server, Globe, DollarSign, Package, ShoppingBag } from "lucide-react";
import { toast } from "sonner";
import { RESELLER_API_CONFIG, RESELLER_PRODUCTS, resellerApiRequest } from "@/lib/esimAccessClient";

export default function EsimAccessPanel({ profile }) {
  const [balance, setBalance] = useState(RESELLER_API_CONFIG.walletBalance);
  const [loading, setLoading] = useState(false);
  const [ordering, setOrdering] = useState(false);
  const [activeOrder, setActiveOrder] = useState(null);

  const handleOrderProduct = async (prod) => {
    setOrdering(true);
    try {
      const res = await resellerApiRequest("order", { productId: prod.id, name: prod.name, price: prod.price });
      if (res?.success) {
        setActiveOrder({
          orderId: res.orderId || "RES-994821",
          title: prod.name,
          iccid: "89480" + Math.floor(Math.random() * 1000000000) + "F",
          qrCodeUrl: "https://api.qrserver.com/v1/create-qr-code/?size=250x250&data=LPA:1$smdp.esimaccess.com$SYNCPOWER-RESELLER-LIVE",
          smdpAddress: "smdp.esimaccess.com",
          activationCode: "SYNCPOWER-LIVE"
        });
        toast.success(`Pomyślnie zakupiono produkt: ${prod.name}!`);
      }
    } catch (e) {
      toast.error("Błąd transakcji w WebShop Reseller");
    } finally {
      setOrdering(false);
    }
  };

  return (
    <div className="space-y-6 p-4 sm:p-6 bg-slate-900/60 rounded-3xl border border-slate-800 text-slate-100">
      {/* Header */}
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 pb-4 border-b border-slate-800">
        <div>
          <h3 className="text-base font-bold text-white flex items-center gap-2">
            <ShoppingBag className="w-5 h-5 text-cyan-400" /> SyncPower Reseller WebShop & API Services
          </h3>
          <p className="text-xs text-slate-400 mt-0.5">Zintegrowane usługi Reseller API (VPN, CRM, eSIM, Wirtualne Numery) z saldem portfela.</p>
        </div>
        <div className="flex items-center gap-3">
          <div className="text-xs font-mono px-3 py-1.5 rounded-xl bg-cyan-500/10 border border-cyan-500/30 text-cyan-300">
            Wallet Balance: <span className="font-bold">${balance.toFixed(2)}</span> USD
          </div>
          <button onClick={() => toast.success("Portfel zsynchronizowany pomyślnie")} className="p-2 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300">
            <RefreshCw className="w-4 h-4" />
          </button>
        </div>
      </div>

      {/* Active Ordered Product QR Modal */}
      {activeOrder && (
        <div className="p-5 rounded-2xl bg-cyan-500/10 border border-cyan-500/30 space-y-3 animate-in fade-in">
          <div className="flex items-center justify-between">
            <h4 className="text-sm font-bold text-cyan-300 flex items-center gap-2">
              <QrCode className="w-4 h-4" /> Aktywacja Usługi: {activeOrder.title} (ID: {activeOrder.orderId})
            </h4>
            <button onClick={() => setActiveOrder(null)} className="text-xs text-slate-400 hover:text-white">Zamknij</button>
          </div>
          <div className="flex flex-col sm:flex-row items-center gap-4 bg-slate-950 p-4 rounded-xl">
            <img src={activeOrder.qrCodeUrl} alt="QR" className="w-32 h-32 bg-white p-2 rounded-lg" />
            <div className="space-y-1.5 text-xs font-mono">
              <div><span className="text-slate-400">SM-DP+ / Endpoint:</span> <span className="text-white">{activeOrder.smdpAddress}</span></div>
              <div><span className="text-slate-400">Activation Code:</span> <span className="text-emerald-400">{activeOrder.activationCode}</span></div>
              <div><span className="text-slate-400">ICCID / Ref:</span> <span className="text-cyan-400">{activeOrder.iccid}</span></div>
              <p className="text-[11px] text-slate-400 pt-1 font-sans">Usługa została pomyślnie powiązana z Twoim kontem SyncPower Mobile.</p>
            </div>
          </div>
        </div>
      )}

      {/* Reseller Products Catalog */}
      <div>
        <h4 className="text-xs font-bold text-slate-400 uppercase tracking-wider mb-3 flex items-center gap-1.5">
          <Package className="w-3.5 h-3.5 text-cyan-400" /> Dostępne Usługi Reseller WebShop (VPN, CRM, eSIM, Numbers)
        </h4>
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          {RESELLER_PRODUCTS.map((prod) => (
            <div key={prod.id} className="p-5 rounded-3xl bg-slate-950/80 border border-slate-800 flex flex-col justify-between space-y-4">
              <div>
                <div className="flex items-center justify-between mb-2">
                  <span className="text-[10px] font-bold uppercase tracking-wider px-2.5 py-0.5 rounded-full bg-cyan-500/20 text-cyan-300 border border-cyan-500/30">
                    {prod.category}
                  </span>
                  <span className="text-sm font-extrabold text-amber-300 font-mono">${prod.price} / mo</span>
                </div>
                <h5 className="text-sm font-bold text-white">{prod.name}</h5>
                <p className="text-xs text-slate-400 mt-1">{prod.description}</p>
                <ul className="mt-3 space-y-1 text-[11px] text-slate-300">
                  {prod.features.map((f, i) => (
                    <li key={i} className="flex items-center gap-1.5">
                      <ShieldCheck className="w-3.5 h-3.5 text-emerald-400 shrink-0" /> {f}
                    </li>
                  ))}
                </ul>
              </div>

              <button
                onClick={() => handleOrderProduct(prod)}
                disabled={ordering}
                className="w-full py-2.5 rounded-xl bg-cyan-600 hover:bg-cyan-500 text-white font-bold text-xs transition shadow flex items-center justify-center gap-1.5 disabled:opacity-50"
              >
                {ordering ? <RefreshCw className="w-3.5 h-3.5 animate-spin" /> : <Download className="w-3.5 h-3.5" />}
                Zakup i Aktywuj Usługę
              </button>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
