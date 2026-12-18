import React, { useState, useEffect } from "react";
import { useLanguage } from "@/lib/LanguageContext";
import { base44 } from "@/api/base44Client";
import { generateLegalPdf } from "@/lib/documentGenerator";
import { Shield, FileText, Download, CheckCircle2, Lock, BookOpen } from "lucide-react";
import toast from "react-hot-toast";

const LEGAL_DOCS = [
  { id: "data_protection", title: "Data Protection Agreement", desc: "GDPR & UK DPA compliance protocols for telemetry & logs." },
  { id: "privacy_policy", title: "Privacy Policy", desc: "Zero data selling guarantee & in-app tracker stripping." },
  { id: "subscription_contract", title: "Subscription Contract & Agreement", desc: "Terms of service, Key Holder rights, and renewal policies." },
  { id: "payment_refund", title: "Payment & Refund Policy", desc: "PayPal & secure payment terms, 14-day refund window." },
  { id: "confidential_policy", title: "Confidential Policy & Data Stored", desc: "Encrypted cloud node storage and multi-factor security." },
  { id: "device_access", title: "Access to Device & Permissions", desc: "Hardware access scope (Camera, Location, Storage, Admin)." },
  { id: "terms_conditions", title: "Terms & Conditions & Compliance", desc: "Acceptable use, prohibited activities, and standards." },
  { id: "legal_responsibility", title: "Report & Legal Responsibility (Disclaimer)", desc: "Mandatory disclaimer: app does not protect 100% against all threats." },
  { id: "manual_brochure", title: "Mobile & PC Desktop Manual & Brochure", desc: "Functionality overview, setup scheme, and screenshot instructions." },
  { id: "network_standards", title: "Network Integrated Standards & Direct Debit", desc: "WireGuard mTLS tunneling and Direct Debit guarantee." },
  { id: "verification_certificate", title: "Account & Application Verification Certificate", desc: "SHA-256 certificate of authenticity from SyncPower UK." },
];

export default function LegalHub() {
  const { t } = useLanguage();
  const [profile, setProfile] = useState(null);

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

  const handleDownload = (docId) => {
    generateLegalPdf(docId, profile);
    toast.success("PDF document generated and downloaded successfully!");
  };

  return (
    <div className="p-6 max-w-5xl mx-auto space-y-6 text-white">
      <div className="flex items-center justify-between border-b border-slate-800 pb-4">
        <div>
          <h1 className="text-2xl font-bold flex items-center gap-3">
            <Shield className="w-7 h-7 text-cyan-400" /> Legal & Compliance Hub
          </h1>
          <p className="text-slate-400 text-xs mt-1">
            Official agreements, certificates, manuals, and policies generated with cryptographic holographic watermarks.
          </p>
        </div>
        <div className="bg-emerald-500/10 border border-emerald-500/30 px-3 py-1.5 rounded-xl text-emerald-400 text-xs font-bold flex items-center gap-2">
          <CheckCircle2 className="w-4 h-4" /> UK Regulated & Secured
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {LEGAL_DOCS.map((doc) => (
          <div key={doc.id} className="bg-slate-900/60 border border-slate-800 rounded-2xl p-5 space-y-3 hover:border-cyan-500/40 transition flex flex-col justify-between">
            <div className="space-y-1.5">
              <div className="flex items-center justify-between">
                <span className="text-[10px] font-mono text-cyan-400 uppercase tracking-widest bg-cyan-500/10 px-2 py-0.5 rounded border border-cyan-500/20">Official PDF</span>
                <span className="text-[10px] text-slate-500">SyncPower v2026</span>
              </div>
              <h3 className="font-bold text-base text-white">{doc.title}</h3>
              <p className="text-xs text-slate-300">{doc.desc}</p>
            </div>

            <div className="pt-3 border-t border-slate-800/80 flex items-center justify-between">
              <span className="text-[10px] text-emerald-400 flex items-center gap-1">
                <Lock className="w-3 h-3" /> Holographic Watermark
              </span>
              <button 
                onClick={() => handleDownload(doc.id)}
                className="px-4 py-2 bg-cyan-500 text-slate-950 rounded-xl text-xs font-bold hover:bg-cyan-400 flex items-center gap-1.5 shadow-lg shadow-cyan-500/20"
              >
                <Download className="w-3.5 h-3.5" /> Download PDF
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
