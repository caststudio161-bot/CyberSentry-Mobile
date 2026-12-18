import React, { useState } from "react";
import { CreditCard, MapPin, Lock, Save, Loader2, Eye, ShieldOff, Check } from "lucide-react";
import { base44 } from "@/api/base44Client";

// Billing & address card for the Profile page. Viewing and changing the
// billing address (street, city, zip, country) requires the app security PIN.
export default function BillingAddressCard({ profile, onProfileChange }) {
  const [unlocked, setUnlocked] = useState(false);
  const [askPin, setAskPin] = useState(false);
  const [pin, setPin] = useState("");
  const [error, setError] = useState(false);
  const [busy, setBusy] = useState(false);
  const [editing, setEditing] = useState(false);
  const [saving, setSaving] = useState(false);
  const [saved, setSaved] = useState(false);

  const draft = React.useRef(null);
  const [form, setForm] = useState({
    billing_address: profile?.billing_address || "",
    billing_city: profile?.billing_city || "",
    billing_zip: profile?.billing_zip || "",
    billing_country: profile?.billing_country || profile?.country || "",
  });

  const secPin = profile?.security_pin || "";

  const requestUnlock = () => {
    if (!secPin) { setUnlocked(true); return; }
    setAskPin(true); setPin(""); setError(false);
  };

  const verify = () => {
    if (pin.length < 4) return;
    if (pin === secPin) { setUnlocked(true); setAskPin(false); setPin(""); setError(false); }
    else setError(true);
  };

  const startEdit = () => {
    setForm({
      billing_address: profile?.billing_address || "",
      billing_city: profile?.billing_city || "",
      billing_zip: profile?.billing_zip || "",
      billing_country: profile?.billing_country || profile?.country || "",
    });
    setEditing(true); setSaved(false);
  };

  const save = async () => {
    setSaving(true);
    try {
      const updated = await base44.entities.UserProfile.update(profile.id, {
        billing_address: form.billing_address,
        billing_city: form.billing_city,
        billing_zip: form.billing_zip,
        billing_country: form.billing_country,
      });
      onProfileChange?.(updated);
      setEditing(false); setSaved(true);
      setTimeout(() => setSaved(false), 2500);
    } catch {}
    setSaving(false);
  };

  // Mosaic display when locked
  const masked = (v) => (unlocked ? (v || "—") : (v ? "▓▓▓▓ ▓▓▓▓ ▓▓▓▓" : "—"));

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
      <div className="flex items-center justify-between flex-wrap gap-2 mb-4">
        <h3 className="font-semibold flex items-center gap-2"><CreditCard className="w-5 h-5 text-cyan-400" /> Dane billing i adres</h3>
        {unlocked ? (
          <button onClick={() => setUnlocked(false)} className="text-xs px-3 py-1.5 rounded-lg border border-slate-700 text-slate-300 flex items-center gap-1.5">
            <Lock className="w-3.5 h-3.5" /> Zablokuj
          </button>
        ) : (
          <button onClick={requestUnlock} className="text-xs px-3 py-1.5 rounded-lg bg-cyan-500/15 border border-cyan-500/40 text-cyan-300 font-bold flex items-center gap-1.5">
            <Eye className="w-3.5 h-3.5" /> Odblokuj (PIN)
          </button>
        )}
      </div>

      {!unlocked ? (
        <>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 select-none">
            <MaskedField icon={MapPin} label="Adres billing" value={masked(profile?.billing_address)} />
            <MaskedField icon={MapPin} label="Miasto" value={masked(profile?.billing_city)} />
            <MaskedField icon={MapPin} label="Kod pocztowy" value={masked(profile?.billing_zip)} />
            <MaskedField icon={MapPin} label="Kraj" value={masked(profile?.billing_country)} />
          </div>
          <p className="text-xs text-slate-500 mt-3 flex items-center gap-1.5"><Lock className="w-3 h-3" /> Dane adresowe ukryte — wpisz PIN aplikacji, aby je zobaczyć i zmienić.</p>
        </>
      ) : editing ? (
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <FieldInput icon={MapPin} label="Adres billing" value={form.billing_address} onChange={(v) => setForm({ ...form, billing_address: v })} />
          <FieldInput icon={MapPin} label="Miasto" value={form.billing_city} onChange={(v) => setForm({ ...form, billing_city: v })} />
          <FieldInput icon={MapPin} label="Kod pocztowy" value={form.billing_zip} onChange={(v) => setForm({ ...form, billing_zip: v })} />
          <FieldInput icon={MapPin} label="Kraj" value={form.billing_country} onChange={(v) => setForm({ ...form, billing_country: v })} />
          <div className="sm:col-span-2 flex gap-3 mt-1">
            <button onClick={() => setEditing(false)} className="min-h-[44px] px-4 rounded-lg border border-slate-700 text-slate-300 text-sm">Anuluj</button>
            <button onClick={save} disabled={saving} className="min-h-[44px] px-5 rounded-lg bg-cyan-500 text-white text-sm font-bold flex items-center gap-2 disabled:opacity-50">
              {saving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Save className="w-4 h-4" />} Zapisz
            </button>
          </div>
        </div>
      ) : (
        <>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <MaskedField icon={MapPin} label="Adres billing" value={profile?.billing_address || "—"} revealed />
            <MaskedField icon={MapPin} label="Miasto" value={profile?.billing_city || "—"} revealed />
            <MaskedField icon={MapPin} label="Kod pocztowy" value={profile?.billing_zip || "—"} revealed />
            <MaskedField icon={MapPin} label="Kraj" value={profile?.billing_country || "—"} revealed />
          </div>
          {saved && <p className="text-xs text-emerald-400 mt-3 flex items-center gap-1.5"><Check className="w-3.5 h-3.5" /> Zapisano. Adres będzie uwzględniony w fakturach i płatnościach.</p>}
          <button onClick={startEdit} className="mt-4 min-h-[44px] px-4 rounded-lg border border-cyan-500/40 text-cyan-300 text-sm font-bold">Zmień adres</button>
        </>
      )}

      {/* PIN prompt */}
      {askPin && (
        <div className="fixed inset-0 bg-black/80 z-[60] flex items-center justify-center p-4" onClick={() => setAskPin(false)}>
          <div className="bg-[#0a0f1c] border border-slate-800 rounded-2xl p-6 max-w-sm w-full" onClick={(e) => e.stopPropagation()}>
            <div className="text-center mb-4">
              <Lock className="w-10 h-10 text-cyan-400 mx-auto mb-2" />
              <h3 className="font-bold text-lg">Wpisz PIN aplikacji</h3>
              <p className="text-xs text-slate-500 mt-1">Wymagane, aby zobaczyć i zmienić dane billing/adres.</p>
            </div>
            <input
              type="password"
              inputMode="numeric"
              value={pin}
              onChange={(e) => { setPin(e.target.value.replace(/\D/g, "")); setError(false); }}
              onKeyDown={(e) => e.key === "Enter" && verify()}
              placeholder="••••"
              maxLength={8}
              autoFocus
              className={`w-full bg-slate-900 border rounded-lg px-4 py-3 text-center text-lg font-mono tracking-widest focus:outline-none ${error ? "border-red-500" : "border-slate-700 focus:border-cyan-500"}`}
            />
            {error && <p className="text-red-400 text-xs mt-2 text-center">Nieprawidłowy PIN.</p>}
            {!secPin && <p className="text-amber-400/80 text-xs mt-2 flex items-center justify-center gap-1"><ShieldOff className="w-3 h-3" /> Brak PINu — ustaw go w Ustawieniach.</p>}
            <div className="flex gap-3 mt-4">
              <button onClick={() => setAskPin(false)} className="flex-1 py-2.5 rounded-lg border border-slate-700 text-slate-400 text-sm">Anuluj</button>
              <button onClick={verify} disabled={pin.length < 4} className="flex-1 py-2.5 rounded-lg bg-cyan-500 text-white text-sm font-medium disabled:opacity-50">Odblokuj</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function MaskedField({ icon: Icon, label, value, revealed }) {
  return (
    <div>
      <label className="text-xs text-slate-400 mb-1.5 flex items-center gap-1.5"><Icon className="w-3.5 h-3.5" />{label}</label>
      <p className={`text-sm py-2 ${revealed ? "text-slate-200" : "text-slate-600 font-mono"}`}>{value}</p>
    </div>
  );
}

function FieldInput({ icon: Icon, label, value, onChange }) {
  return (
    <div>
      <label className="text-xs text-slate-400 mb-1.5 flex items-center gap-1.5"><Icon className="w-3.5 h-3.5" />{label}</label>
      <input
        value={value || ""}
        onChange={(e) => onChange(e.target.value)}
        className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm focus:border-cyan-500 focus:outline-none"
      />
    </div>
  );
}