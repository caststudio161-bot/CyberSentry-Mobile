import React, { useState, useEffect } from "react";
import { useLanguage } from "@/lib/LanguageContext";
import { base44 } from "@/api/base44Client";
import { PACKAGE_LIST, normalizePackageKey } from "@/lib/packages";
import { loadUnifiedPayoutConfig, isUnifiedAdminEmail, ANDROID_PACKAGE_ID, UNIFIED_ADMIN_EMAIL } from "@/lib/unifiedBridge";
import { Check, ShieldCheck, Smartphone, CreditCard } from "lucide-react";

export default function Pricing() {
  const { t } = useLanguage();
  const [profile, setProfile] = useState(null);
  const [billingCycle, setBillingCycle] = useState("MONTHLY");
  const [savingTier, setSavingTier] = useState(null);
  const [statusMessage, setStatusMessage] = useState("");
  const isAdmin = isUnifiedAdminEmail(profile?.email);
  const payout = isAdmin ? loadUnifiedPayoutConfig() : null;

  useEffect(() => {
    loadProfile();
  }, []);

  const loadProfile = async () => {
    try {
      const me = await base44.auth.me();
      const profiles = await base44.entities.UserProfile.filter({ email: me.email });
      if (profiles.length > 0) setProfile(profiles[0]);
    } catch (e) {}
  };

  const activeKey = normalizePackageKey(profile?.package_tier);

  const handleSelectPlan = async (pkg) => {
    if (!profile?.id) {
      setStatusMessage("Sign in to synchronize your subscription across Web and Android.");
      return;
    }
    if (pkg.id === activeKey) return;
    setSavingTier(pkg.id);
    setStatusMessage("");
    try {
      const updated = await base44.entities.UserProfile.update(profile.id, {
        package_tier: pkg.id,
        max_devices: pkg.maxDevices,
      });
      setProfile({ ...profile, ...updated, package_tier: pkg.id, max_devices: pkg.maxDevices });
      setStatusMessage(`Unified plan switched to ${pkg.name} (${pkg.tierCode}) — ${pkg.maxDevices} devices synced.`);
    } catch (e) {
      setStatusMessage("Could not update plan right now. Please try again.");
    } finally {
      setSavingTier(null);
    }
  };

  return (
    <div className="p-6 max-w-6xl mx-auto space-y-6">
      <div className="text-center space-y-2">
        <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-cyan-500/10 border border-cyan-500/30 text-cyan-400 text-xs font-semibold">
          <Smartphone className="w-3.5 h-3.5" /> Unified Web &amp; Android Subscription Catalog ({ANDROID_PACKAGE_ID})
        </span>
        <h1 className="text-3xl font-bold">{t("pricing")}</h1>
        <p className="text-slate-400 text-sm">
          One shared plan catalog for Web, Android, and Desktop Protection — identical limits &amp; GBP pricing.
        </p>

        <div className="inline-flex rounded-xl bg-slate-900 border border-slate-800 p-1 mt-3">
          <button
            onClick={() => setBillingCycle("MONTHLY")}
            className={`px-4 py-2 rounded-lg text-xs font-semibold transition ${
              billingCycle === "MONTHLY" ? "bg-cyan-500 text-slate-950" : "text-slate-400 hover:text-slate-200"
            }`}
          >
            Monthly
          </button>
          <button
            onClick={() => setBillingCycle("YEARLY")}
            className={`px-4 py-2 rounded-lg text-xs font-semibold transition ${
              billingCycle === "YEARLY" ? "bg-emerald-500 text-slate-950" : "text-slate-400 hover:text-slate-200"
            }`}
          >
            Yearly (-25%)
          </button>
        </div>
      </div>

      {statusMessage && (
        <div className="rounded-xl bg-emerald-500/10 border border-emerald-500/30 px-4 py-3 text-sm text-emerald-300 text-center">
          {statusMessage}
        </div>
      )}

      {/* Unified 4-tier catalog matching Android SubscriptionTier.catalogEntries */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        {PACKAGE_LIST.map((pkg) => {
          const isCurrent = pkg.id === activeKey;
          const displayPrice = billingCycle === "YEARLY" ? pkg.yearlyPrice : pkg.price;
          return (
            <div
              key={pkg.id}
              className={`rounded-2xl p-5 border flex flex-col bg-slate-900/60 transition ${
                isCurrent
                  ? "border-emerald-400 shadow-lg shadow-emerald-500/10"
                  : pkg.popular
                  ? "border-cyan-500/60"
                  : "border-slate-800"
              }`}
            >
              <div className="flex items-center justify-between mb-2">
                <h2 className="text-lg font-bold">{pkg.name}</h2>
                {isCurrent ? (
                  <span className="text-[10px] font-bold uppercase px-2 py-0.5 rounded-full bg-emerald-500/20 text-emerald-300 border border-emerald-500/30">
                    Active
                  </span>
                ) : pkg.popular ? (
                  <span className="text-[10px] font-bold uppercase px-2 py-0.5 rounded-full bg-cyan-500/20 text-cyan-300 border border-cyan-500/30">
                    Popular
                  </span>
                ) : null}
              </div>

              <div className="mb-3">
                <span className={`text-3xl font-extrabold ${pkg.accent}`}>
                  {displayPrice === 0 ? "£0" : `£${displayPrice.toFixed(2)}`}
                </span>
                <span className="text-xs text-slate-500 ml-1">
                  /{billingCycle === "YEARLY" ? "year" : "month"}
                </span>
                <p className="text-xs text-slate-400 mt-1">Up to {pkg.maxDevices} devices</p>
              </div>

              <ul className="space-y-2 flex-1 mb-4">
                {pkg.features.map((feat, idx) => (
                  <li key={idx} className="flex items-start gap-2 text-xs text-slate-300">
                    <Check className="w-4 h-4 text-emerald-400 shrink-0 mt-0.5" />
                    <span>{feat}</span>
                  </li>
                ))}
              </ul>

              <button
                onClick={() => handleSelectPlan(pkg)}
                disabled={isCurrent || savingTier === pkg.id}
                className={`w-full py-2.5 rounded-xl text-sm font-semibold transition ${
                  isCurrent
                    ? "bg-slate-800 text-slate-400 cursor-default"
                    : `bg-gradient-to-r ${pkg.color} text-white hover:opacity-90`
                }`}
              >
                {isCurrent ? "Current Plan" : savingTier === pkg.id ? "Updating..." : `Choose ${pkg.name}`}
              </button>
            </div>
          );
        })}
      </div>

      {/* Unified Payment Methods & Payout Routing */}
      <div className="rounded-2xl bg-slate-900/50 border border-slate-800 p-6 text-center space-y-4">
        <div className="flex items-center justify-center gap-2">
          <CreditCard className="w-5 h-5 text-cyan-400" />
          <h3 className="font-semibold">Unified Payment &amp; Admin Payout Routing</h3>
        </div>
        <div className="flex flex-wrap items-center justify-center gap-6">
          <div className="flex items-center gap-2 text-slate-300">
            <div className="w-12 h-8 rounded bg-blue-600 flex items-center justify-center text-white text-xs font-bold">Pay</div>
            <span className="text-sm">PayPal</span>
          </div>
          <div className="flex items-center gap-2 text-slate-300">
            <div className="w-12 h-8 rounded bg-white flex items-center justify-center text-xs font-bold text-slate-800">G</div>
            <span className="text-sm">Google Pay</span>
          </div>
          <div className="flex items-center gap-2 text-slate-300">
            <div className="w-12 h-8 rounded bg-slate-950 border border-slate-700 flex items-center justify-center text-xs font-bold text-white">Pay</div>
            <span className="text-sm">Apple Pay</span>
          </div>
          <div className="flex items-center gap-2 text-slate-300">
            <div className="w-12 h-8 rounded bg-indigo-600 flex items-center justify-center text-xs font-bold text-white">S</div>
            <span className="text-sm">Stripe</span>
          </div>
        </div>
        <p className="text-xs text-slate-400 flex items-center justify-center gap-1.5">
          <ShieldCheck className="w-4 h-4 text-emerald-400" />
          {isAdmin && payout
            ? `Admin payout routing (${UNIFIED_ADMIN_EMAIL}) → ${payout.paypalPayoutEmail} (Auto-Route: ${payout.autoRouteAllSubscriptionsToPayPal ? "ON" : "OFF"}).`
            : "Payments are processed securely with end-to-end encryption."}
        </p>
        <p className="text-xs text-slate-500">We do not store your full card details or CVV. All transactions are encrypted.</p>
      </div>
    </div>
  );
}