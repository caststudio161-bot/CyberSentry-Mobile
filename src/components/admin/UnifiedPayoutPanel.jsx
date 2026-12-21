import React, { useState } from "react";
import { CreditCard, Save, CheckCircle2, ShieldCheck } from "lucide-react";
import {
  UNIFIED_ADMIN_EMAIL,
  loadUnifiedPayoutConfig,
  saveUnifiedPayoutConfig,
} from "@/lib/unifiedBridge";

export default function UnifiedPayoutPanel({ invoicesTotalGbp = 0 }) {
  const [config, setConfig] = useState(() => loadUnifiedPayoutConfig());
  const [savedAt, setSavedAt] = useState("");

  const handleSave = (e) => {
    e.preventDefault();
    const updated = saveUnifiedPayoutConfig(config);
    setConfig(updated);
    setSavedAt(updated.updatedAt);
  };

  return (
    <form onSubmit={handleSave} className="rounded-2xl bg-slate-900/60 border border-violet-500/30 p-6 space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div>
          <h2 className="text-xl font-bold flex items-center gap-2">
            <CreditCard className="w-5 h-5 text-violet-400" /> Unified Billing &amp; Admin Payout Hub
          </h2>
          <p className="text-xs text-slate-400 mt-1">
            Bound to single admin account: <span className="font-mono text-cyan-400">{UNIFIED_ADMIN_EMAIL}</span>
          </p>
        </div>
        <span className="px-3 py-1 rounded-full bg-emerald-500/15 border border-emerald-500/30 text-emerald-300 text-xs font-bold">
          £{Number(invoicesTotalGbp || 0).toFixed(2)} GBP recorded
        </span>
      </div>

      <label className="flex items-center justify-between p-3 rounded-xl bg-slate-950 border border-slate-800 cursor-pointer">
        <span className="text-sm text-slate-200">Auto-route all subscription transfers to Admin PayPal</span>
        <input
          type="checkbox"
          checked={config.autoRouteAllSubscriptionsToPayPal}
          onChange={(e) => setConfig({ ...config, autoRouteAllSubscriptionsToPayPal: e.target.checked })}
          className="w-4 h-4 accent-emerald-500"
        />
      </label>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <div>
          <label className="block text-xs text-slate-400 mb-1">Admin PayPal Payout Email</label>
          <input
            type="email"
            value={config.paypalPayoutEmail}
            onChange={(e) => setConfig({ ...config, paypalPayoutEmail: e.target.value })}
            className="w-full rounded-lg bg-slate-950 border border-slate-700 px-3 py-2 text-sm text-slate-100 focus:border-cyan-500 focus:outline-none"
          />
        </div>
        <div>
          <label className="block text-xs text-slate-400 mb-1">Google Pay Merchant / Payout ID</label>
          <input
            type="text"
            value={config.googlePayMerchantId}
            onChange={(e) => setConfig({ ...config, googlePayMerchantId: e.target.value })}
            className="w-full rounded-lg bg-slate-950 border border-slate-700 px-3 py-2 text-sm text-slate-100 focus:border-cyan-500 focus:outline-none"
          />
        </div>
        <div>
          <label className="block text-xs text-slate-400 mb-1">Bank Account Holder</label>
          <input
            type="text"
            value={config.bankAccountHolder}
            onChange={(e) => setConfig({ ...config, bankAccountHolder: e.target.value })}
            className="w-full rounded-lg bg-slate-950 border border-slate-700 px-3 py-2 text-sm text-slate-100 focus:border-cyan-500 focus:outline-none"
          />
        </div>
        <div>
          <label className="block text-xs text-slate-400 mb-1">Bank Name</label>
          <input
            type="text"
            value={config.bankName}
            onChange={(e) => setConfig({ ...config, bankName: e.target.value })}
            className="w-full rounded-lg bg-slate-950 border border-slate-700 px-3 py-2 text-sm text-slate-100 focus:border-cyan-500 focus:outline-none"
          />
        </div>
        <div>
          <label className="block text-xs text-slate-400 mb-1">Masked IBAN / Sort Code (last digits only)</label>
          <input
            type="text"
            value={config.bankAccountMasked}
            onChange={(e) => setConfig({ ...config, bankAccountMasked: e.target.value })}
            placeholder="•••• 4242"
            className="w-full rounded-lg bg-slate-950 border border-slate-700 px-3 py-2 text-sm text-slate-100 focus:border-cyan-500 focus:outline-none"
          />
        </div>
        <div>
          <label className="block text-xs text-slate-400 mb-1">Payout Card Label (never full PAN/CVV)</label>
          <input
            type="text"
            value={config.payoutCardLabel}
            onChange={(e) => setConfig({ ...config, payoutCardLabel: e.target.value })}
            placeholder="Visa •••• 4242"
            className="w-full rounded-lg bg-slate-950 border border-slate-700 px-3 py-2 text-sm text-slate-100 focus:border-cyan-500 focus:outline-none"
          />
        </div>
      </div>

      <div className="flex flex-wrap items-center justify-between gap-3 pt-2">
        <p className="text-xs text-slate-500 flex items-center gap-1.5">
          <ShieldCheck className="w-4 h-4 text-emerald-400" />
          Saved settings align directly with Android AdminPayoutHubCard schema.
        </p>
        <button
          type="submit"
          className="px-5 py-2.5 rounded-xl bg-emerald-500 text-slate-950 text-sm font-bold hover:bg-emerald-400 flex items-center gap-2"
        >
          <Save className="w-4 h-4" /> Save Payout Config
        </button>
      </div>
      {savedAt && (
        <p className="text-xs text-emerald-400 flex items-center gap-1.5">
          <CheckCircle2 className="w-4 h-4" /> Saved at {new Date(savedAt).toLocaleString()}
        </p>
      )}
    </form>
  );
}
