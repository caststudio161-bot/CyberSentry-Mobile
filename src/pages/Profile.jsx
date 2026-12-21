import React, { useState, useEffect } from "react";
import { useLanguage } from "@/lib/LanguageContext";
import { base44 } from "@/api/base44Client";
import { PACKAGES } from "@/lib/packages";
import { useRefresh } from "@/lib/refreshContext";
import { User, Mail, Phone, Globe, Calendar, Shield, Key, FileText, Save, Loader2, Download, Trash2, CheckCircle2 } from "lucide-react";
import { buildCertificateHTML, buildInvoiceHTML } from "@/lib/security";
import BillingAddressCard from "@/components/profile/BillingAddressCard";
import CompanyProfile from "@/components/profile/CompanyProfile";
import DeleteAccountDialog from "@/components/DeleteAccountDialog";
import { computeAccountSyncCodeAsync } from "@/lib/unifiedBridge";

export default function Profile() {
  const { t } = useLanguage();
  const { setRefreshHandler } = useRefresh();
  const [profile, setProfile] = useState(null);
  const [devices, setDevices] = useState([]);
  const [editing, setEditing] = useState(false);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [cert, setCert] = useState(null);
  const [invoice, setInvoice] = useState(null);
  const [showDeleteAccount, setShowDeleteAccount] = useState(false);
  const [autoSyncCode, setAutoSyncCode] = useState("");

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
        setProfile(profiles[0]);
        const certs = await base44.entities.Certificate.filter({ profile_id: profiles[0].id });
        if (certs.length > 0) setCert(certs[0]);
        const invs = await base44.entities.Invoice.filter({ profile_id: profiles[0].id });
        if (invs.length > 0) setInvoice(invs[0]);
        const devs = await base44.entities.Device.filter({ profile_id: profiles[0].id });
        setDevices(devs);
        computeAccountSyncCodeAsync(profiles[0].id, profiles[0].email)
          .then((code) => setAutoSyncCode(code))
          .catch(() => {});
      }
    } catch (e) {}
    setLoading(false);
  };

  const handleDeleteCertificate = async () => {
    if (!cert?.id) return;
    if (!window.confirm("Delete this security certificate?")) return;
    try {
      await base44.entities.Certificate.delete(cert.id);
      setCert(null);
    } catch (_) {}
  };

  const handleDeleteInvoice = async () => {
    if (!invoice?.id) return;
    if (!window.confirm("Delete this invoice record?")) return;
    try {
      await base44.entities.Invoice.delete(invoice.id);
      setInvoice(null);
    } catch (_) {}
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
    } catch (e) {}
    setSaving(false);
  };

  const downloadHTML = (html, filename) => {
    const blob = new Blob([html], { type: "text/html" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = filename;
    a.click();
    URL.revokeObjectURL(url);
  };

  if (loading) {
    return <div className="flex items-center justify-center h-full min-h-[60vh]"><div className="w-8 h-8 border-4 border-slate-700 border-t-cyan-400 rounded-full animate-spin" /></div>;
  }

  if (!profile) {
    return <div className="p-6 text-center text-slate-400">Please register to view your profile.</div>;
  }

  const pkg = PACKAGES[profile.package_tier];

  return (
    <div className="p-6 max-w-4xl mx-auto space-y-6">
      <div>
        <h1 className="text-2xl font-bold">{t("profile")}</h1>
        <p className="text-slate-400 text-sm">{t("accountDetails")}</p>
      </div>

      {/* Company profile — business accounts only */}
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
              <span className="text-xs px-2.5 py-1 rounded-full bg-cyan-500/10 text-cyan-400 border border-cyan-500/20 uppercase">{profile.package_tier}</span>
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

      {/* Automatic Background Account Sync Indicator */}
      <div className="rounded-xl bg-emerald-500/10 border border-emerald-500/30 px-4 py-2.5 flex items-center justify-between gap-3">
        <div className="flex items-center gap-2 text-xs text-emerald-300 font-semibold">
          <CheckCircle2 className="w-4 h-4 shrink-0" />
          <span>Automatic sync active · cybersentry.syncpowerhost.com</span>
        </div>
        {autoSyncCode && (
          <span className="text-[11px] font-mono text-cyan-300">{autoSyncCode}</span>
        )}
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

      {/* Billing & address — PIN-gated view/change */}
      <BillingAddressCard profile={profile} onProfileChange={setProfile} />

      {/* License & keys */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
        <h3 className="font-semibold mb-4 flex items-center gap-2"><Key className="w-5 h-5 text-cyan-400" />{t("licenseKey")}</h3>
        <div className="space-y-3">
          <div className="p-3 rounded-lg bg-slate-800/30">
            <p className="text-xs text-slate-500 mb-1">{t("licenseKey")}</p>
            <p className="font-mono text-cyan-400">{profile.license_key}</p>
          </div>
          <div className="p-3 rounded-lg bg-slate-800/30">
            <p className="text-xs text-slate-500 mb-1">{t("unlockKey")}</p>
            <p className="font-mono text-amber-400">{profile.unlock_key_16}</p>
          </div>
        </div>
      </div>

      {/* Documents */}
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        {/* Certificate */}
        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
          <h3 className="font-semibold mb-3 flex items-center gap-2"><Shield className="w-5 h-5 text-cyan-400" />{t("certificate")}</h3>
          {cert ? (
            <div>
              <p className="text-xs text-slate-500 mb-1">Certificate ID</p>
              <p className="font-mono text-sm text-cyan-400 mb-3">{cert.certificate_id}</p>
              <div className="flex items-center gap-4">
                <button
                  onClick={() => downloadHTML(buildCertificateHTML(cert), `certificate-${cert.certificate_id}.html`)}
                  className="flex items-center gap-2 text-sm text-cyan-400 hover:underline"
                >
                  <Download className="w-4 h-4" /> {t("download")}
                </button>
                <button
                  onClick={handleDeleteCertificate}
                  className="flex items-center gap-1.5 text-sm text-red-400 hover:underline"
                >
                  <Trash2 className="w-4 h-4" /> Delete
                </button>
              </div>
            </div>
          ) : (
            <p className="text-sm text-slate-500">No certificate available</p>
          )}
        </div>

        {/* Invoice */}
        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
          <h3 className="font-semibold mb-3 flex items-center gap-2"><FileText className="w-5 h-5 text-cyan-400" />{t("invoice")}</h3>
          {invoice ? (
            <div>
              <p className="text-xs text-slate-500 mb-1">Invoice Number</p>
              <p className="font-mono text-sm text-cyan-400 mb-3">{invoice.invoice_number}</p>
              <div className="flex items-center gap-4">
                <button
                  onClick={() => downloadHTML(buildInvoiceHTML(invoice), `invoice-${invoice.invoice_number}.html`)}
                  className="flex items-center gap-2 text-sm text-cyan-400 hover:underline"
                >
                  <Download className="w-4 h-4" /> {t("download")}
                </button>
                <button
                  onClick={handleDeleteInvoice}
                  className="flex items-center gap-1.5 text-sm text-red-400 hover:underline"
                >
                  <Trash2 className="w-4 h-4" /> Delete
                </button>
              </div>
            </div>
          ) : (
            <p className="text-sm text-slate-500">No invoice available (Free plan)</p>
          )}
        </div>
      </div>

      {/* Base44 Account Deletion */}
      <div className="rounded-2xl bg-red-500/5 border border-red-500/20 p-5 flex items-center justify-between gap-4">
        <div>
          <h3 className="font-semibold text-sm text-red-300">Delete Account &amp; Data</h3>
          <p className="text-xs text-slate-400">Permanently remove your CyberSentry account, devices, certificates, and logs.</p>
        </div>
        <button
          onClick={() => setShowDeleteAccount(true)}
          className="px-4 py-2 rounded-lg border border-red-500/40 text-red-300 text-xs font-semibold hover:bg-red-500/15 shrink-0 flex items-center gap-1.5"
        >
          <Trash2 className="w-3.5 h-3.5" /> Delete Account
        </button>
      </div>
      <DeleteAccountDialog open={showDeleteAccount} onClose={() => setShowDeleteAccount(false)} />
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