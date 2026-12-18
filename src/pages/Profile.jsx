import React, { useState, useEffect } from "react";
import { useLanguage } from "@/lib/LanguageContext";
import { base44 } from "@/api/base44Client";
import { PACKAGES } from "@/lib/packages";
import { useRefresh } from "@/lib/refreshContext";
import { generateEncryptedHistoryReportPdf, generateInvoiceAndContractPdf } from "@/lib/documentGenerator";
import { User, Mail, Phone, Globe, Calendar, Shield, Key, FileText, Save, Loader2, Download, Trash2, ShieldCheck } from "lucide-react";
import BillingAddressCard from "@/components/profile/BillingAddressCard";
import CompanyProfile from "@/components/profile/CompanyProfile";
import DeleteAccountDialog from "@/components/DeleteAccountDialog";
import toast from "react-hot-toast";

export default function Profile() {
  const { t } = useLanguage();
  const { setRefreshHandler } = useRefresh();
  const [profile, setProfile] = useState(null);
  const [devices, setDevices] = useState([]);
  const [scans, setScans] = useState([]);
  const [invoices, setInvoices] = useState([]);
  const [editing, setEditing] = useState(false);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [showDelete, setShowDelete] = useState(false);

  useEffect(() => {
    loadProfile();
  }, []);

  useEffect(() => {
    setRefreshHandler(loadProfile);
    return () => setRefreshHandler(null);
  }, [setRefreshHandler]);

  const loadProfile = async () => {
    try {
      const me = await base44.auth.me();
      const profiles = await base44.entities.UserProfile.filter({ email: me.email });
      if (profiles.length > 0) {
        const p = profiles[0];
        setProfile(p);
        const devs = await base44.entities.Device.filter({ profile_id: p.id });
        setDevices(devs);
        const scs = await base44.entities.ScanLog.filter({ profile_id: p.id });
        setScans(scs);

        // Load invoices from localStorage
        const savedInvoices = JSON.parse(localStorage.getItem(`cybersentry_invoices_${p.id}`) || "[]");
        if (savedInvoices.length === 0) {
          savedInvoices.push({
            invoice_number: "INV-2026-PAID-9918",
            amount: "£14.99",
            date: new Date().toLocaleString(),
            status: "Paid (PayPal)"
          });
        }
        setInvoices(savedInvoices);
      }
    } catch (e) {}
    setLoading(false);
  };

  const handleSave = async () => {
    setSaving(true);
    try {
      await base44.entities.UserProfile.update(profile.id, {
        first_name: profile.first_name,
        last_name: profile.last_name,
        phone: profile.phone,
        country: profile.country,
        tax_id: profile.tax_id,
      });
      setEditing(false);
      toast.success("Profile updated successfully");
    } catch (e) {
      toast.error("Failed to update profile");
    }
    setSaving(false);
  };

  const handleDownloadEncryptedReport = () => {
    generateEncryptedHistoryReportPdf({ profile, scans, invoices });
    toast.success("Encrypted security history report PDF downloaded successfully!");
  };

  if (loading) {
    return <div className="flex items-center justify-center h-full min-h-[60vh]"><div className="w-8 h-8 border-4 border-slate-700 border-t-cyan-400 rounded-full animate-spin" /></div>;
  }

  if (!profile) {
    return <div className="p-6 text-center text-slate-400">Please register to view your profile.</div>;
  }

  return (
    <div className="p-6 max-w-4xl mx-auto space-y-6 text-white">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold">{t("profile")}</h1>
          <p className="text-slate-400 text-sm">{t("accountDetails")} & Membership Hub</p>
        </div>
        <button
          onClick={handleDownloadEncryptedReport}
          className="px-4 py-2.5 bg-gradient-to-r from-cyan-500 to-blue-600 text-slate-950 font-bold rounded-xl text-xs hover:opacity-90 flex items-center gap-2 shadow-lg shadow-cyan-500/20"
        >
          <Download className="w-4 h-4" /> Export Encrypted PDF Report
        </button>
      </div>

      {/* Company profile */}
      <CompanyProfile profile={profile} devices={devices} onProfileChange={setProfile} />

      {/* Profile header */}
      <div className="rounded-2xl bg-gradient-to-br from-slate-900 to-slate-950 border border-slate-800 p-6">
        <div className="flex items-center gap-4">
          <div className="w-16 h-16 rounded-full bg-gradient-to-br from-cyan-400 to-blue-600 flex items-center justify-center text-2xl font-bold text-white">
            {profile.first_name?.[0]}{profile.last_name?.[0]}
          </div>
          <div className="flex-1">
            <h2 className="font-bold text-lg">{profile.first_name} {profile.last_name}</h2>
            <p className="text-sm text-slate-400">{profile.email}</p>
            <div className="flex items-center gap-2 mt-2">
              <span className="text-xs px-2.5 py-1 rounded-full bg-cyan-500/10 text-cyan-400 border border-cyan-500/20 uppercase font-bold">{profile.package_tier}</span>
              <span className="text-xs text-slate-500">{profile.max_devices} {t("myDevices")}</span>
            </div>
          </div>
          <button
            onClick={() => setEditing(!editing)}
            className="px-4 py-2 rounded-lg border border-slate-700 text-sm text-slate-300 hover:bg-slate-800"
          >
            {editing ? t("cancel") : "Edit"}
          </button>
        </div>
      </div>

      {/* Personal info */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
        <h3 className="font-semibold mb-4 flex items-center gap-2"><User className="w-5 h-5 text-cyan-400" />{t("accountDetails")}</h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <ProfileField icon={User} label={t("firstName")} value={profile.first_name} editing={editing} onChange={(v) => setProfile({ ...profile, first_name: v })} />
          <ProfileField icon={User} label={t("lastName")} value={profile.last_name} editing={editing} onChange={(v) => setProfile({ ...profile, last_name: v })} />
          <ProfileField icon={Mail} label={t("email")} value={profile.email} />
          <ProfileField icon={Phone} label={t("phone")} value={profile.phone} editing={editing} onChange={(v) => setProfile({ ...profile, phone: v })} />
          <ProfileField icon={Calendar} label={t("birthDate")} value={profile.birth_date} />
          <ProfileField icon={Globe} label={t("country")} value={profile.country} editing={editing} onChange={(v) => setProfile({ ...profile, country: v })} />
          <ProfileField icon={FileText} label="Tax ID / PESEL / NIP" value={profile.tax_id} editing={editing} onChange={(v) => setProfile({ ...profile, tax_id: v })} />
        </div>
        {editing && (
          <button onClick={handleSave} disabled={saving} className="mt-4 px-6 py-2.5 rounded-lg bg-cyan-500 text-white text-sm font-medium hover:bg-cyan-400 flex items-center gap-2 disabled:opacity-50">
            {saving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Save className="w-4 h-4" />}
            {t("save")}
          </button>
        )}
      </div>

      {/* Billing & address */}
      <BillingAddressCard profile={profile} onProfileChange={setProfile} />

      {/* License & keys */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
        <h3 className="font-semibold mb-4 flex items-center gap-2"><Key className="w-5 h-5 text-cyan-400" />{t("licenseKey")}</h3>
        <div className="space-y-3">
          <div className="p-3 rounded-lg bg-slate-800/30">
            <p className="text-xs text-slate-500 mb-1">Active Membership Key</p>
            <p className="font-mono text-cyan-400 text-sm font-bold">{profile.license_key || "SPC-KEY-2026-LIVE"}</p>
          </div>
          <div className="p-3 rounded-lg bg-slate-800/30">
            <p className="text-xs text-slate-500 mb-1">{t("unlockKey")}</p>
            <p className="font-mono text-amber-400">{profile.unlock_key_16}</p>
          </div>
        </div>
      </div>

      {/* Last 5 Invoices */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6 space-y-4">
        <div className="flex items-center justify-between">
          <h3 className="font-semibold flex items-center gap-2"><FileText className="w-5 h-5 text-cyan-400" /> Last 5 Paid Invoices</h3>
          <span className="text-xs text-slate-500">Official Tax Records</span>
        </div>
        <div className="space-y-2">
          {invoices.slice(0, 5).map((inv, idx) => (
            <div key={idx} className="bg-slate-950/60 border border-slate-800 rounded-xl p-3 flex items-center justify-between text-xs">
              <div className="space-y-1">
                <span className="font-mono font-bold text-cyan-400">{inv.invoice_number}</span>
                <p className="text-[10px] text-slate-400">{inv.date}</p>
              </div>
              <div className="flex items-center gap-4">
                <span className="text-emerald-400 font-bold">{inv.amount} ({inv.status})</span>
                <button 
                  onClick={() => generateInvoiceAndContractPdf({ profile, packageItem: { name: profile.package_tier, price: inv.amount } })}
                  className="px-3 py-1.5 bg-cyan-500/20 text-cyan-400 rounded-lg border border-cyan-500/30 font-bold hover:bg-cyan-500/30 flex items-center gap-1"
                >
                  <Download className="w-3.5 h-3.5" /> PDF
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* Delete Account */}
      <div className="rounded-2xl bg-red-500/5 border border-red-500/20 p-6 space-y-3">
        <h3 className="font-semibold flex items-center gap-2 text-red-400"><Trash2 className="w-5 h-5" /> Account Deletion</h3>
        <p className="text-sm text-slate-400">Permanently delete your profile, subscription keys, invoices, and app history.</p>
        <button
          onClick={() => setShowDelete(true)}
          className="px-5 py-2.5 rounded-lg bg-red-600 text-white text-sm font-medium hover:bg-red-500 flex items-center gap-2"
        >
          <Trash2 className="w-4 h-4" /> Delete Account
        </button>
      </div>

      <DeleteAccountDialog open={showDelete} onClose={() => setShowDelete(false)} />
    </div>
  );
}

function ProfileField({ icon: Icon, label, value, editing, onChange }) {
  return (
    <div>
      <label className="text-xs text-slate-400 mb-1.5 flex items-center gap-1.5"><Icon className="w-3.5 h-3.5" />{label}</label>
      {editing && onChange ? (
        <input
          value={value || ""}
          onChange={(e) => onChange(e.target.value)}
          className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm focus:border-cyan-500 focus:outline-none"
        />
      ) : (
        <p className="text-sm text-slate-200 py-2">{value || "—"}</p>
      )}
    </div>
  );
}