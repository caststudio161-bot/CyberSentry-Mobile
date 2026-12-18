import React, { useState, useEffect } from "react";
import { useLanguage } from "@/lib/LanguageContext";
import { base44 } from "@/api/base44Client";
import { PACKAGE_LIST } from "@/lib/packages";
import { Check, QrCode, Shield, Zap } from "lucide-react";
import PayPalPaymentModal from "@/components/PayPalPaymentModal";
import SubAccountsPanel from "@/components/SubAccountsPanel";

export default function Pricing() {
  const { t } = useLanguage();
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [selectedPackage, setSelectedPackage] = useState(null);
  const [showPayPalModal, setShowPayPalModal] = useState(false);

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

  const handleSelectPackage = (pkg) => {
    setSelectedPackage(pkg);
    setShowPayPalModal(true);
  };

  const defaultPackages = [
    { id: "pro", name: "Pro Security Plan", price: "£9.99", features: ["Advanced Antivirus", "Secure VPN Tunnel", "DNS Protection", "2 Device Limit"] },
    { id: "ultimate", name: "Ultimate Protection Plan", price: "£14.99", features: ["All Pro Features", "Key Holder & Sub-Accounts", "Remote Anti-Theft Lock", "Priority 24/7 Support"] },
    { id: "business", name: "Business Workstation Plan", price: "£29.99", features: ["Enterprise Mesh Tunnel", "Unlimited Sub-Accounts", "Compliance Audit Reports", "Dedicated Server IP"] }
  ];

  return (
    <div className="p-6 max-w-5xl mx-auto space-y-8 text-white">
      <div className="text-center space-y-2">
        <h1 className="text-3xl font-black">{t("pricing")} & Subscriptions</h1>
        <p className="text-slate-400 text-sm">Choose your protection level and pay securely via PayPal with QR code verification.</p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        {defaultPackages.map((pkg) => (
          <div key={pkg.id} className="bg-slate-900/60 border border-slate-800 rounded-2xl p-6 flex flex-col justify-between space-y-6 hover:border-cyan-500/50 transition relative">
            <div className="space-y-4">
              <div>
                <h3 className="font-bold text-lg text-white">{pkg.name}</h3>
                <div className="flex items-baseline gap-1 mt-2">
                  <span className="text-3xl font-black text-cyan-400">{pkg.price}</span>
                  <span className="text-xs text-slate-400">/ month</span>
                </div>
              </div>
              <ul className="space-y-2.5 text-xs text-slate-300">
                {pkg.features.map((f, i) => (
                  <li key={i} className="flex items-center gap-2">
                    <Check className="w-4 h-4 text-cyan-400 shrink-0" /> {f}
                  </li>
                ))}
              </ul>
            </div>

            <button 
              onClick={() => handleSelectPackage(pkg)}
              className="w-full py-3 bg-gradient-to-r from-blue-600 to-cyan-500 text-white font-bold text-xs rounded-xl shadow-lg shadow-cyan-500/20 hover:opacity-95 flex items-center justify-center gap-2"
            >
              <QrCode className="w-4 h-4" /> Pay with PayPal (QR Code)
            </button>
          </div>
        ))}
      </div>

      {/* Sub-Accounts / Key Holder Management */}
      <SubAccountsPanel profile={profile} />

      {/* Payment methods footer */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6 text-center">
        <h3 className="font-semibold mb-3">Secure PayPal Gateway & Direct Debit</h3>
        <div className="flex items-center justify-center gap-6">
          <div className="flex items-center gap-2 text-slate-300">
            <div className="w-12 h-8 rounded bg-blue-600 flex items-center justify-center text-white text-xs font-bold">Pay</div>
            <span className="text-sm">PayPal QR</span>
          </div>
          <div className="flex items-center gap-2 text-slate-300">
            <div className="w-12 h-8 rounded bg-white flex items-center justify-center text-xs font-bold text-slate-800">G</div>
            <span className="text-sm">Google Pay</span>
          </div>
        </div>
        <p className="text-xs text-slate-500 mt-3">🔒 Encrypted transactions. Automated invoice & contract generation sent to your email.</p>
      </div>

      <PayPalPaymentModal 
        isOpen={showPayPalModal}
        onClose={() => setShowPayPalModal(false)}
        packageItem={selectedPackage}
        profile={profile}
      />
    </div>
  );
}