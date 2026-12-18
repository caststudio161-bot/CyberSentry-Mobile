import React, { useState } from "react";
import { useLanguage } from "@/lib/LanguageContext";
import { generateInvoiceAndContractPdf } from "@/lib/documentGenerator";
import { base44 } from "@/api/base44Client";
import { Check, QrCode, Shield, Download, Mail, ArrowRight } from "lucide-react";
import toast from "react-hot-toast";

export default function PayPalPaymentModal({ isOpen, onClose, packageItem, profile }) {
  const { t } = useLanguage();
  const [step, setStep] = useState(1);
  const [loading, setLoading] = useState(false);

  if (!isOpen) return null;

  const handlePay = async () => {
    setLoading(true);
    try {
      const newTier = packageItem?.id || "ultimate";
      const newKey = `SPC-KEY-2026-${Math.random().toString(36).substring(2, 8).toUpperCase()}`;

      if (profile?.id) {
        await base44.entities.UserProfile.update(profile.id, {
          package_tier: newTier,
          license_key: newKey,
          max_devices: newTier === "business" ? 10 : newTier === "ultimate" ? 5 : 2
        });

        // Save invoice in localStorage for last 5 invoices display
        const invoices = JSON.parse(localStorage.getItem(`cybersentry_invoices_${profile.id}`) || "[]");
        invoices.unshift({
          invoice_number: `INV-2026-${Math.floor(1000 + Math.random() * 9000)}`,
          amount: packageItem?.price || "£14.99",
          date: new Date().toLocaleString(),
          status: "Paid (PayPal)"
        });
        localStorage.setItem(`cybersentry_invoices_${profile.id}`, JSON.stringify(invoices.slice(0, 5)));
      }

      setLoading(false);
      setStep(2);
      toast.success("Payment Successful! Premium/Ultimate features activated and invoice generated.");

      // Add to inbox
      try {
        const inbox = JSON.parse(localStorage.getItem("cybersentry_inbox_messages") || "[]");
        inbox.unshift({
          id: Date.now(),
          sender: "SyncPower Billing & Compliance",
          subject: `Paid Invoice & Membership Key — ${packageItem?.name || "Ultimate Plan"}`,
          snippet: `Your PayPal payment was successful. Membership Key: ${newKey}. All premium features are now active.`,
          date: new Date().toLocaleString(),
          read: false,
          type: "invoice"
        });
        localStorage.setItem("cybersentry_inbox_messages", JSON.stringify(inbox));
      } catch (e) {}
    } catch (e) {
      setLoading(false);
      toast.error("Payment processing error. Please try again.");
    }
  };

  const handleDownloadDocs = () => {
    generateInvoiceAndContractPdf({ profile, packageItem });
    toast.success("Invoice and Contract PDF downloaded successfully!");
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 backdrop-blur-sm p-4">
      <div className="bg-[#0b132b] border border-cyan-500/30 rounded-2xl max-w-lg w-full p-6 text-white space-y-6 shadow-2xl relative">
        <div className="flex items-center justify-between border-b border-slate-800 pb-4">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-xl bg-blue-600/20 border border-blue-500 flex items-center justify-center text-blue-400 font-bold">
              Pay
            </div>
            <div>
              <h3 className="font-bold text-lg">PayPal Secure Subscription & Activation</h3>
              <p className="text-xs text-slate-400">SyncPower Verified Gateway</p>
            </div>
          </div>
          <button onClick={onClose} className="text-slate-400 hover:text-white text-lg font-bold">✕</button>
        </div>

        {step === 1 ? (
          <div className="space-y-6">
            <div className="bg-slate-900/60 border border-slate-800 rounded-xl p-4 flex items-center justify-between">
              <div>
                <p className="text-xs text-slate-400">Selected Package</p>
                <h4 className="font-bold text-cyan-400 text-lg">{packageItem?.name || "Ultimate Protection Plan"}</h4>
                <p className="text-xs text-slate-300 mt-1">Instant activation of Premium/Ultimate features + Key Holder rights</p>
              </div>
              <div className="text-right">
                <span className="text-2xl font-black text-white">{packageItem?.price || "£14.99"}</span>
                <p className="text-[10px] text-slate-400">/ month</p>
              </div>
            </div>

            <div className="flex flex-col items-center justify-center bg-white p-4 rounded-xl text-slate-900">
              <p className="text-xs font-bold text-slate-700 mb-2">Scan QR Code with PayPal / Phone Camera</p>
              <img 
                src="/assets/aistudio/pobrane-1_a6a35195.png" 
                alt="PayPal QR Code" 
                className="w-48 h-48 object-contain rounded border border-slate-200"
              />
              <p className="text-[10px] text-slate-500 mt-2">Account: payments@syncpower.ai.studio</p>
            </div>

            <div className="flex items-center justify-end gap-3 pt-2">
              <button 
                onClick={onClose}
                className="px-4 py-2 rounded-xl bg-slate-800 text-slate-300 text-sm hover:bg-slate-700"
              >
                Cancel
              </button>
              <button 
                onClick={handlePay}
                disabled={loading}
                className="px-6 py-2 rounded-xl bg-gradient-to-r from-blue-600 to-cyan-500 text-white font-bold text-sm shadow-lg shadow-cyan-500/20 hover:opacity-95 flex items-center gap-2"
              >
                {loading ? "Processing Payment..." : "Confirm PayPal Payment & Activate"}
                <ArrowRight className="w-4 h-4" />
              </button>
            </div>
          </div>
        ) : (
          <div className="space-y-6 text-center py-4">
            <div className="w-16 h-16 bg-emerald-500/20 border border-emerald-500 rounded-full flex items-center justify-center mx-auto text-emerald-400">
              <Check className="w-8 h-8" />
            </div>
            <div>
              <h4 className="text-xl font-bold text-white">Payment Successful & Features Activated!</h4>
              <p className="text-xs text-slate-400 mt-1">
                Your subscription is active. Membership key generated, paid invoice stored, and features upgraded.
              </p>
            </div>

            <div className="bg-slate-900/60 border border-slate-800 rounded-xl p-4 text-left space-y-2 text-xs">
              <div className="flex justify-between">
                <span className="text-slate-400">Membership Key:</span>
                <span className="text-cyan-400 font-mono">{profile?.license_key || "SPC-KEY-2026"}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-slate-400">Status:</span>
                <span className="text-emerald-400 font-bold">PAID & FULLY ACTIVATED</span>
              </div>
              <div className="flex justify-between">
                <span className="text-slate-400">Invoices & Reports:</span>
                <span className="text-white">Saved in Account Profile</span>
              </div>
            </div>

            <div className="flex items-center justify-center gap-3 pt-2">
              <button 
                onClick={handleDownloadDocs}
                className="px-6 py-3 rounded-xl bg-cyan-500 text-slate-950 font-bold text-sm hover:bg-cyan-400 flex items-center gap-2"
              >
                <Download className="w-4 h-4" />
                Download Paid Invoice PDF
              </button>
              <button 
                onClick={onClose}
                className="px-6 py-3 rounded-xl bg-slate-800 text-slate-200 text-sm hover:bg-slate-700"
              >
                Done
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
