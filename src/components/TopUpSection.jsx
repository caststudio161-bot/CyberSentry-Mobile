import React, { useState, useEffect, useCallback } from "react";
import { base44 } from "@/api/base44Client";
import { Wallet, Zap, Star, Crown, History, CheckCircle2, Clock, XCircle, Loader2, RefreshCw } from "lucide-react";
import { toast } from "@/components/ui/use-toast";

const TOP_UP_PACKAGES = [
  { id: "starter", amount: 5, credits: 50, label: "Starter", icon: Zap, color: "from-slate-700 to-slate-800" },
  { id: "popular", amount: 10, credits: 120, label: "Popular", icon: Star, color: "from-cyan-600 to-blue-700", badge: "Najpopularniejszy" },
  { id: "best", amount: 20, credits: 300, label: "Best Value", icon: Crown, color: "from-amber-600 to-orange-700", badge: "Najlepsza wartość" },
];

export default function TopUpSection({ profile }) {
  const [topUps, setTopUps] = useState([]);
  const [loadingHistory, setLoadingHistory] = useState(true);
  const [processing, setProcessing] = useState(null);

  const loadHistory = useCallback(async () => {
    if (!profile?.id) return;
    try {
      const list = await base44.entities.MobileTopUp.filter({ profile_id: profile.id }, "-created_date", 50);
      setTopUps(list);
    } catch (e) {
      console.error(e);
    } finally {
      setLoadingHistory(false);
    }
  }, [profile?.id]);

  useEffect(() => {
    loadHistory();
  }, [loadHistory]);

  useEffect(() => {
    const params = new URLSearchParams(window.location.search);
    if (params.get("topup") === "success") {
      toast({ title: "Doładowanie przyjęte", description: "Środki zasilą saldo po potwierdzeniu płatności." });
      setTimeout(loadHistory, 1500);
    }
  }, [loadHistory]);

  const ALLOWED_HOSTS = ["checkout.stripe.com"];

  function isSafeExternalUrl(url, allowedHosts) {
    if (!url) return false;
    try {
      var parsed = new URL(String(url).replace(/[\t\n\r]/g, ''));
      if (parsed.protocol !== 'http:' && parsed.protocol !== 'https:') return false;
      return allowedHosts.some(function (h) {
        return parsed.hostname === h || parsed.hostname.endsWith('.' + h);
      });
    } catch (e) { return false; }
  }

  const handleTopUp = async (pkgId) => {
    // Stripe checkout cannot run inside an iframe (e.g. the builder preview)
    if (window.self !== window.top) {
      toast({ title: "Checkout niedostępny", description: "Płatność działa tylko z opublikowanej aplikacji, nie z podglądu.", variant: "destructive" });
      return;
    }
    if (!profile?.id) return;
    setProcessing(pkgId);
    try {
      const res = await base44.functions.invoke("createTopUpCheckout", { package_id: pkgId, profile_id: profile.id });
      const url = res?.data?.url;
      if (url && isSafeExternalUrl(url, ALLOWED_HOSTS)) {
        window.location.href = url;
      } else {
        toast({ title: "Błąd checkoutu", description: res?.data?.error || "Spróbuj ponownie.", variant: "destructive" });
      }
    } catch (e) {
      toast({ title: "Błąd checkoutu", description: e.message || "Spróbuj ponownie.", variant: "destructive" });
    } finally {
      setProcessing(null);
    }
  };

  const balance = profile?.mobile_credits || 0;

  return (
    <div className="space-y-5">
      <div className="rounded-2xl bg-gradient-to-br from-slate-900 to-slate-950 border border-slate-800 p-6">
        <div className="flex items-center justify-between mb-5">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-xl bg-emerald-500/10 border border-emerald-500/30 flex items-center justify-center text-emerald-400">
              <Wallet className="w-5 h-5" />
            </div>
            <div>
              <h3 className="font-bold text-white">SyncPower Mobile — Doładowania</h3>
              <p className="text-xs max-lg:text-sm text-slate-400">Środki na połączenia głosowe i SMS w sieci SyncPower Mobile</p>
            </div>
          </div>
          <div className="text-right">
            <p className="text-[11px] max-lg:text-sm text-slate-400 uppercase tracking-wider">Saldo</p>
            <p className="text-2xl font-black text-emerald-400 font-mono">{balance} <span className="text-sm text-slate-400">cr</span></p>
          </div>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
          {TOP_UP_PACKAGES.map((pkg) => {
            const Icon = pkg.icon;
            const isProcessing = processing === pkg.id;
            return (
              <div key={pkg.id} className={`relative rounded-2xl p-4 border ${pkg.badge ? "border-cyan-500/50 bg-cyan-500/5" : "border-slate-800 bg-slate-950/60"}`}>
                {pkg.badge && (
                  <span className="absolute -top-2.5 left-1/2 -translate-x-1/2 text-[10px] max-lg:text-sm bg-cyan-500 text-white px-2 py-0.5 rounded-full whitespace-nowrap">{pkg.badge}</span>
                )}
                <div className={`inline-flex w-9 h-9 rounded-lg bg-gradient-to-br ${pkg.color} items-center justify-center text-white mb-3`}>
                  <Icon className="w-4 h-4" />
                </div>
                <h4 className="font-bold text-sm text-white">{pkg.label}</h4>
                <p className="mt-1"><span className="text-2xl font-bold text-white">£{pkg.amount}</span></p>
                <p className="text-xs max-lg:text-sm text-slate-400 mt-0.5">{pkg.credits} creditów</p>
                <button
                  onClick={() => handleTopUp(pkg.id)}
                  disabled={!!processing}
                  className="w-full mt-3 py-2.5 rounded-lg text-xs max-lg:text-sm font-bold flex items-center justify-center gap-2 transition disabled:opacity-60 bg-gradient-to-r from-cyan-500 to-blue-600 text-white hover:opacity-90"
                >
                  {isProcessing ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <Zap className="w-3.5 h-3.5" />}
                  <span>{isProcessing ? "Przetwarzanie..." : "Doładuj przez Stripe"}</span>
                </button>
              </div>
            );
          })}
        </div>
        <p className="text-[11px] max-lg:text-sm text-slate-500 mt-3 flex items-center gap-1.5">
          <span className="font-mono">🔒</span> Płatność obsłużona przez Stripe. Karta testowa: 4242 4242 4242 4242.
        </p>
      </div>

      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
        <div className="flex items-center justify-between mb-4">
          <h3 className="font-semibold flex items-center gap-2"><History className="w-5 h-5 text-cyan-400" />Historia doładowań</h3>
          <button onClick={loadHistory} className="text-xs max-lg:text-sm text-slate-400 hover:text-white flex items-center gap-1.5"><RefreshCw className="w-3.5 h-3.5" />Odśwież</button>
        </div>

        {loadingHistory ? (
          <div className="flex justify-center py-8"><Loader2 className="w-5 h-5 animate-spin text-slate-500" /></div>
        ) : topUps.length === 0 ? (
          <p className="text-sm text-slate-500 text-center py-8">Brak operacji. Wybierz pakiet powyżej, aby wykonać pierwsze doładowanie.</p>
        ) : (
          <div className="space-y-2">
            {topUps.map((tu) => (
              <div key={tu.id} className="flex items-center justify-between p-3 rounded-xl bg-slate-950/60 border border-slate-800">
                <div className="flex items-center gap-3">
                  {tu.status === "paid" ? <CheckCircle2 className="w-4 h-4 text-emerald-400" /> : tu.status === "pending" ? <Clock className="w-4 h-4 text-amber-400" /> : <XCircle className="w-4 h-4 text-red-400" />}
                  <div>
                    <p className="text-sm font-semibold text-white">£{Number(tu.amount).toFixed(2)} · {tu.credits} cr</p>
                    <p className="text-[11px] max-lg:text-sm text-slate-500">{tu.package_label || "Doładowanie SyncPower Mobile"}</p>
                  </div>
                </div>
                <div className="text-right">
                  <p className="text-[11px] max-lg:text-sm text-slate-400">{new Date(tu.created_date).toLocaleDateString()} {new Date(tu.created_date).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })}</p>
                  <span className={`text-[10px] max-lg:text-sm font-bold uppercase ${tu.status === "paid" ? "text-emerald-400" : tu.status === "pending" ? "text-amber-400" : "text-red-400"}`}>{tu.status === "paid" ? "opłacone" : tu.status === "pending" ? "oczekuje" : "nieudane"}</span>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}