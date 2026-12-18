import React, { useState, useEffect } from "react";
import { useLanguage } from "@/lib/LanguageContext";
import { base44 } from "@/api/base44Client";
import { PACKAGE_LIST } from "@/lib/packages";
import { Check } from "lucide-react";
import TopUpSection from "@/components/TopUpSection";
import ResellPortalProductsGrid from "@/components/webshop/ResellPortalProductsGrid";

export default function Pricing() {
  const { t } = useLanguage();
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadProfile();
  }, []);

  const loadProfile = async () => {
    try {
      const me = await base44.auth.me();
      const profiles = await base44.entities.UserProfile.filter({ email: me.email });
      if (profiles.length > 0) setProfile(profiles[0]);
    } catch (e) {}
    setLoading(false);
  };

  return (
    <div className="p-6 max-w-5xl mx-auto space-y-6">
      <div className="text-center">
        <h1 className="text-2xl font-bold">{t("pricing")}</h1>
        <p className="text-slate-400 text-sm mt-1">Choose your protection level</p>
      </div>







      {/* Payment methods */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6 text-center">
        <h3 className="font-semibold mb-3">Secure Payment Methods</h3>
        <div className="flex items-center justify-center gap-6">
          <div className="flex items-center gap-2 text-slate-300">
            <div className="w-12 h-8 rounded bg-blue-600 flex items-center justify-center text-white text-xs font-bold">Pay</div>
            <span className="text-sm">PayPal</span>
          </div>
          <div className="flex items-center gap-2 text-slate-300">
            <div className="w-12 h-8 rounded bg-white flex items-center justify-center text-xs font-bold text-slate-800">G</div>
            <span className="text-sm">Google Pay</span>
          </div>
        </div>
        <p className="text-xs text-slate-500 mt-3">🔒 We do not store your card details. All transactions are encrypted.</p>
      </div>
    </div>
  );
}