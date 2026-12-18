import React, { useState } from "react";
import { Building2, Globe, Save, Loader2, Check, Shield, Users, Smartphone, FileText } from "lucide-react";
import { base44 } from "@/api/base44Client";

// Company profile card — shown only for business accounts.
// Displays company identity (name, owner, contact, registration, website)
// and account capacity (devices). Website is editable and persisted.
export default function CompanyProfile({ profile, devices, onProfileChange }) {
  const [website, setWebsite] = useState(profile?.company_website || "");
  const [saving, setSaving] = useState(false);
  const [saved, setSaved] = useState(false);

  if (!profile) return null;
  const isBusiness = profile.is_company || profile.package_tier === "business" || profile.account_role === "business_admin" || profile.account_role === "employee";
  if (!isBusiness) return null;

  const save = async () => {
    setSaving(true);
    try {
      const updated = await base44.entities.UserProfile.update(profile.id, { company_website: website });
      onProfileChange?.(updated);
      setSaved(true);
      setTimeout(() => setSaved(false), 2500);
    } catch {}
    setSaving(false);
  };

  return (
    <div className="rounded-2xl bg-gradient-to-br from-slate-900 to-slate-950 border border-cyan-500/20 p-6">
      <div className="flex items-center gap-3 mb-5">
        <div className="w-11 h-11 rounded-xl bg-cyan-500/15 border border-cyan-500/30 flex items-center justify-center">
          <Building2 className="w-6 h-6 text-cyan-400" />
        </div>
        <div>
          <h3 className="font-bold text-lg">Profil firmy</h3>
          <p className="text-xs text-cyan-400">CyberSentry Business</p>
        </div>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <Field icon={Building2} label="Nazwa firmy" value={profile.company_name || "—"} />
        <Field icon={Users} label="Właściciel" value={`${profile.first_name || ""} ${profile.last_name || ""}`.trim() || "—"} />
        <Field icon={FileText} label="Email kontaktowy" value={profile.email || "—"} />
        <Field icon={FileText} label="Telefon kontaktowy" value={profile.phone || "—"} />
        <Field icon={Shield} label="Dane rejestracji (NIP/PESEL)" value={profile.tax_id || "—"} mono />
        <Field icon={Smartphone} label="Liczba urządzeń / limit" value={`${devices?.length || 0} / ${profile.max_devices || 0}`} />
      </div>

      {/* Website — editable */}
      <div className="mt-4">
        <label className="text-xs text-slate-400 mb-1.5 flex items-center gap-1.5"><Globe className="w-3.5 h-3.5" /> Strona WWW</label>
        <div className="flex gap-2">
          <input
            value={website}
            onChange={(e) => { setWebsite(e.target.value); setSaved(false); }}
            placeholder="https://firma.pl"
            className="flex-1 bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm focus:border-cyan-500 focus:outline-none"
          />
          <button onClick={save} disabled={saving} className="min-h-[44px] px-4 rounded-lg bg-cyan-500 text-white text-sm font-bold flex items-center gap-2 disabled:opacity-50">
            {saving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Save className="w-4 h-4" />} Zapisz
          </button>
        </div>
        {saved && <p className="text-xs text-emerald-400 mt-2 flex items-center gap-1.5"><Check className="w-3.5 h-3.5" /> Zapisano stronę firmy.</p>}
      </div>

      <div className="mt-4 p-3 rounded-lg bg-slate-800/40 border border-slate-800 text-xs text-slate-400">
        <p className="flex items-start gap-2"><Users className="w-3.5 h-3.5 text-cyan-400 mt-0.5 shrink-0" /> Osoby z autoryzacją do konta: administrator konta (<span className="text-slate-300">{profile.first_name} {profile.last_name}</span>). Pracownicy są dodawani przez zaproszenia i widoczni w panelu zarządzania.</p>
      </div>
    </div>
  );
}

function Field({ icon: Icon, label, value, mono }) {
  return (
    <div>
      <label className="text-xs text-slate-400 mb-1.5 flex items-center gap-1.5"><Icon className="w-3.5 h-3.5" />{label}</label>
      <p className={`text-sm py-1 ${mono ? "font-mono text-slate-300" : "text-slate-200"}`}>{value}</p>
    </div>
  );
}