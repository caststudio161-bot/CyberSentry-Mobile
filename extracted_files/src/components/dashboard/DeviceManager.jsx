import React, { useState, useEffect } from "react";
import { base44 } from "@/api/base44Client";
import { Smartphone, Plus, Trash2, MapPin, Loader2, ShieldCheck, X, Building2, KeyRound, Crosshair, CheckCircle2, Laptop, Monitor } from "lucide-react";
import { toast } from "@/components/ui/use-toast";
import { PACKAGES, getCapabilities } from "@/lib/packages";
import { genDeviceUid } from "@/lib/deviceIdentity";
import { locateDevice } from "@/lib/lostPhone";
import { signDevice } from "@/lib/deviceOwnership";

// Full device management for the logged-in account: add/remove devices, live
// locate, and (business) sign a device as company property with an ownership
// seal + certificate. Shows an on-screen confirmation when a business device
// is added/signed.
export default function DeviceManager({ profile, onDevicesChange }) {
  const [devices, setDevices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showAdd, setShowAdd] = useState(false);
  const [form, setForm] = useState({ device_name: "", model: "", manufacturer: "", imei: "", device_type: "phone" });
  const [busy, setBusy] = useState(false);
  const [locatingId, setLocatingId] = useState(null);
  const [signingId, setSigningId] = useState(null);
  const [signed, setSigned] = useState(null); // on-screen ownership confirmation

  const caps = getCapabilities(profile);
  const isBusiness = profile?.package_tier === "business" || profile?.is_company || profile?.account_role === "business_admin" || profile?.account_role === "employee";
  const maxDevices = caps.maxDevices || PACKAGES[profile?.package_tier]?.maxDevices || 2;

  const load = async () => {
    if (!profile?.id) return;
    try {
      const d = await base44.entities.Device.filter({ profile_id: profile.id });
      setDevices(d);
      onDevicesChange?.(d);
    } catch { /* ignore */ }
    setLoading(false);
  };
  useEffect(() => { load(); }, [profile?.id]);

  const addDevice = async () => {
    if (!form.device_name.trim() || !form.model.trim()) {
      toast({ title: "Nazwa i model są wymagane", variant: "destructive" });
      return;
    }
    if (devices.length >= maxDevices) {
      toast({ title: `Limit urządzeń (${maxDevices}) osiągnięty`, description: "Ulepsz pakiet, aby dodać więcej urządzeń.", variant: "destructive" });
      return;
    }
    setBusy(true);
    try {
      const created = await base44.entities.Device.create({
        profile_id: profile.id,
        device_name: form.device_name.trim(),
        model: form.model.trim(),
        manufacturer: form.manufacturer.trim() || "Unknown",
        imei: form.imei.trim() || "",
        device_type: form.device_type || "phone",
        device_uid: genDeviceUid(),
        is_company_device: isBusiness,
        company_name: isBusiness ? (profile.company_name || profile.business_id || "") : "",
        is_protected: true,
      });
      if (isBusiness) {
        const res = await signDevice(created, profile);
        setSigned({ device: { ...created, ...res.patch }, seal: res.seal_code, certificate_id: res.certificate_id });
        toast({ title: "Urządzenie firmowe dodane i podpisane", description: res.seal_code });
      } else {
        toast({ title: "Urządzenie dodane" });
      }
      setForm({ device_name: "", model: "", manufacturer: "", imei: "", device_type: "phone" });
      setShowAdd(false);
      load();
    } catch { toast({ title: "Dodanie urządzenia nie powiodło się", variant: "destructive" }); }
    setBusy(false);
  };

  const removeDevice = async (d) => {
    if (!confirm(`Usunąć urządzenie „${d.device_name || d.model}” z konta?`)) return;
    try {
      await base44.entities.Device.delete(d.id);
      toast({ title: "Urządzenie usunięte" });
      load();
    } catch { toast({ title: "Usunięcie nie powiodło się", variant: "destructive" }); }
  };

  const onLocate = async (d) => {
    setLocatingId(d.id);
    const loc = await locateDevice(d, profile);
    setLocatingId(null);
    if (loc) {
      toast({ title: "Urządzenie zlokalizowane", description: `${loc.lat.toFixed(5)}, ${loc.lng.toFixed(5)}` });
      load();
    } else {
      toast({ title: "Nie udało się pobrać lokalizacji", description: "Zezwól na dostęp do GPS w przeglądarce.", variant: "destructive" });
    }
  };

  const onSign = async (d) => {
    setSigningId(d.id);
    try {
      const res = await signDevice(d, profile);
      setSigned({ device: { ...d, ...res.patch }, seal: res.seal_code, certificate_id: res.certificate_id });
      toast({ title: "Urządzenie podpisane jako własność firmy", description: res.seal_code });
      load();
    } catch { toast({ title: "Podpisywanie nie powiodło się", variant: "destructive" }); }
    setSigningId(null);
  };

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
      <div className="flex items-center justify-between flex-wrap gap-2 mb-4">
        <h3 className="font-semibold flex items-center gap-2"><Smartphone className="w-5 h-5 text-cyan-400" /> Zarządzanie urządzeniami</h3>
        <span className="text-xs text-slate-500">{devices.length}/{maxDevices} urządzeń</span>
      </div>

      <p className="text-xs text-slate-500 mb-4">Dodawaj, usuwaj i lokalizuj urządzenia z aplikacją CyberSentry na tym samym koncie. {isBusiness && "Pakiety Business podpisują każde urządzenie jako własność firmy."}</p>

      {/* Add device */}
      {showAdd ? (
        <div className="rounded-xl bg-slate-950/50 border border-slate-800 p-4 mb-4 space-y-3">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <Field label="Nazwa urządzenia *">
              <input value={form.device_name} onChange={(e) => setForm({ ...form, device_name: e.target.value })} placeholder="np. iPhone 15 Pro" className="w-full min-h-[44px] bg-slate-900 border border-slate-700 rounded-lg px-3 text-sm focus:border-cyan-500 focus:outline-none" />
            </Field>
            <Field label="Model *">
              <input value={form.model} onChange={(e) => setForm({ ...form, model: e.target.value })} placeholder="np. iPhone 15 Pro" className="w-full min-h-[44px] bg-slate-900 border border-slate-700 rounded-lg px-3 text-sm focus:border-cyan-500 focus:outline-none" />
            </Field>
            <Field label="Producent">
              <input value={form.manufacturer} onChange={(e) => setForm({ ...form, manufacturer: e.target.value })} placeholder="np. Apple" className="w-full min-h-[44px] bg-slate-900 border border-slate-700 rounded-lg px-3 text-sm focus:border-cyan-500 focus:outline-none" />
            </Field>
            <Field label="IMEI (opcjonalnie)">
              <input value={form.imei} onChange={(e) => setForm({ ...form, imei: e.target.value.replace(/[^0-9]/g, "").slice(0, 15) })} inputMode="numeric" placeholder="15 cyfr" className="w-full min-h-[44px] bg-slate-900 border border-slate-700 rounded-lg px-3 text-sm font-mono focus:border-cyan-500 focus:outline-none" />
            </Field>
            <Field label="Typ urządzenia">
              <div className="grid grid-cols-3 gap-2">
                {[
                  { id: "phone", label: "Telefon", icon: Smartphone },
                  { id: "laptop", label: "Laptop", icon: Laptop },
                  { id: "desktop", label: "Komputer", icon: Monitor },
                ].map((o) => {
                  const Ic = o.icon;
                  return (
                    <button key={o.id} type="button" onClick={() => setForm({ ...form, device_type: o.id })} className={`min-h-[44px] rounded-lg border text-xs flex flex-col items-center justify-center gap-1 ${form.device_type === o.id ? "bg-cyan-500/10 border-cyan-500/30 text-cyan-400" : "bg-slate-900 border-slate-700 text-slate-400"}`}>
                      <Ic className="w-4 h-4" /> {o.label}
                    </button>
                  );
                })}
              </div>
            </Field>
          </div>
          {isBusiness && (
            <div className="p-2.5 rounded-lg bg-amber-500/10 border border-amber-500/30 text-amber-300 text-xs flex items-start gap-1.5">
              <Building2 className="w-3.5 h-3.5 mt-0.5 shrink-0" />
              <span>Urządzenie zostanie podpisane jako własność firmy <b>{profile?.company_name || "—"}</b> z kodem własności (IMEI sign).</span>
            </div>
          )}
          <div className="flex gap-2">
            <button onClick={addDevice} disabled={busy} className="flex-1 min-h-[44px] rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold flex items-center justify-center gap-1.5 disabled:opacity-50">
              {busy ? <Loader2 className="w-4 h-4 animate-spin" /> : <Plus className="w-4 h-4" />} Dodaj urządzenie{isBusiness ? " i podpisz" : ""}
            </button>
            <button onClick={() => setShowAdd(false)} className="min-h-[44px] px-4 rounded-lg border border-slate-700 text-slate-300 text-sm">Anuluj</button>
          </div>
        </div>
      ) : (
        <button onClick={() => setShowAdd(true)} disabled={devices.length >= maxDevices} className="w-full mb-4 min-h-[44px] rounded-lg border border-dashed border-slate-700 text-slate-300 text-sm hover:border-cyan-500/50 hover:text-cyan-400 flex items-center justify-center gap-1.5 disabled:opacity-50">
          <Plus className="w-4 h-4" /> Dodaj urządzenie {devices.length >= maxDevices && `(limit ${maxDevices})`}
        </button>
      )}

      {/* Device list */}
      {loading ? (
        <div className="flex justify-center py-6"><Loader2 className="w-5 h-5 animate-spin text-slate-500" /></div>
      ) : devices.length === 0 ? (
        <p className="text-sm text-slate-500 text-center py-6">Brak urządzeń. Dodaj pierwsze urządzenie powyżej.</p>
      ) : (
        <div className="space-y-2">
          {devices.map((d) => {
            const locTxt = d.location_lat && d.location_lng ? `${Number(d.location_lat).toFixed(5)}, ${Number(d.location_lng).toFixed(5)}` : null;
            return (
              <div key={d.id} className="rounded-xl bg-slate-950/50 border border-slate-800 p-3">
                <div className="flex items-start gap-3">
                  <div className="w-9 h-9 rounded-lg bg-violet-500/10 text-violet-400 flex items-center justify-center shrink-0">{d.device_type === "laptop" ? <Laptop className="w-4 h-4" /> : d.device_type === "desktop" ? <Monitor className="w-4 h-4" /> : <Smartphone className="w-4 h-4" />}</div>
                  <div className="flex-1 min-w-0">
                    <div className="flex items-center gap-2 flex-wrap">
                      <p className="text-sm font-medium truncate">{d.device_name || d.model || "Nieznane urządzenie"}</p>
                      {d.is_company_device && <span className="text-[10px] px-1.5 py-0.5 rounded-full bg-amber-500/10 text-amber-400 border border-amber-500/20 flex items-center gap-1"><Building2 className="w-3 h-3" /> Firma</span>}
                      {d.is_protected && <span className="text-[10px] px-1.5 py-0.5 rounded-full bg-emerald-500/10 text-emerald-400 border border-emerald-500/20 flex items-center gap-1"><ShieldCheck className="w-3 h-3" /> Chronione</span>}
                    </div>
                    <p className="text-xs text-slate-500 truncate">{d.manufacturer} {d.model} · UID <span className="font-mono text-emerald-400">{d.device_uid || "—"}</span>{d.imei ? ` · IMEI ${d.imei}` : ""}</p>
                    {locTxt ? (
                      <p className="text-[11px] text-cyan-400 flex items-center gap-1 mt-1"><MapPin className="w-3 h-3" /> {locTxt} · {d.last_located_at ? new Date(d.last_located_at).toLocaleString() : ""} <a href={`https://www.openstreetmap.org/?mlat=${d.location_lat}&mlon=${d.location_lng}&zoom=15`} target="_blank" rel="noreferrer" className="underline ml-1">mapa</a></p>
                    ) : (
                      <p className="text-[11px] text-slate-600 flex items-center gap-1 mt-1"><MapPin className="w-3 h-3" /> Brak lokalizacji</p>
                    )}
                  </div>
                </div>
                <div className="flex items-center gap-2 mt-3 flex-wrap">
                  <button onClick={() => onLocate(d)} disabled={locatingId === d.id} className="min-h-[36px] px-2.5 rounded-lg bg-cyan-500/10 border border-cyan-500/30 text-cyan-400 text-xs font-bold flex items-center gap-1.5 disabled:opacity-50">
                    {locatingId === d.id ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <Crosshair className="w-3.5 h-3.5" />} Zlokalizuj
                  </button>
                  {isBusiness && !d.is_company_device && (
                    <button onClick={() => onSign(d)} disabled={signingId === d.id} className="min-h-[36px] px-2.5 rounded-lg bg-amber-500/10 border border-amber-500/30 text-amber-400 text-xs font-bold flex items-center gap-1.5 disabled:opacity-50">
                      {signingId === d.id ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <KeyRound className="w-3.5 h-3.5" />} Podpisz (własność firmy)
                    </button>
                  )}
                  {isBusiness && d.is_company_device && (
                    <span className="text-[11px] text-amber-400 flex items-center gap-1"><KeyRound className="w-3 h-3" /> Podpisane</span>
                  )}
                  <button onClick={() => removeDevice(d)} className="min-h-[36px] px-2.5 rounded-lg bg-red-500/10 border border-red-500/30 text-red-400 text-xs font-bold flex items-center gap-1.5 ml-auto">
                    <Trash2 className="w-3.5 h-3.5" /> Usuń
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      )}

      {/* On-screen ownership confirmation (business device added/signed) */}
      {signed && (
        <div className="fixed inset-0 bg-black/80 z-[70] flex items-center justify-center p-4" onClick={() => setSigned(null)}>
          <div className="bg-[#0a0f1c] border border-amber-500/30 rounded-2xl p-6 max-w-sm w-full" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-start justify-between mb-3">
              <div className="w-12 h-12 rounded-xl bg-amber-500/15 border border-amber-500/30 flex items-center justify-center"><Building2 className="w-6 h-6 text-amber-400" /></div>
              <button onClick={() => setSigned(null)} className="w-9 h-9 rounded-lg text-slate-400 hover:bg-slate-800 flex items-center justify-center"><X className="w-5 h-5" /></button>
            </div>
            <h3 className="font-bold text-lg text-amber-400">Urządzenie podpisane jako własność firmy</h3>
            <p className="text-sm text-slate-300 mt-1">To urządzenie jest potwierdzone jako własność firmy <b>{signed.device.company_name || profile?.company_name || "—"}</b>.</p>
            <div className="mt-4 space-y-2 text-xs">
              <Row label="Urządzenie" value={signed.device.device_name || signed.device.model} />
              <Row label="Device UID" value={signed.device.device_uid || "—"} mono />
              <Row label="IMEI" value={signed.device.imei || "—"} mono />
              <Row label="Kod własności (sign)" value={signed.seal} mono />
              <Row label="Certyfikat" value={signed.certificate_id} mono />
            </div>
            <div className="mt-4 p-3 rounded-lg bg-emerald-500/10 border border-emerald-500/20 text-emerald-300 text-xs flex items-start gap-1.5">
              <CheckCircle2 className="w-4 h-4 mt-0.5 shrink-0" />
              <span>Komunikat wyświetlony na ekranie aplikacji: urządzenie firmowe dodane i zabezpieczone. Kod własności udowadnia, że urządzenie jest własnością firmy.</span>
            </div>
            <button onClick={() => setSigned(null)} className="mt-4 w-full min-h-[44px] rounded-lg bg-amber-500 text-slate-950 text-sm font-bold">OK</button>
          </div>
        </div>
      )}
    </div>
  );
}

function Field({ label, children }) {
  return (
    <label className="block">
      <span className="text-xs text-slate-500 mb-1 block">{label}</span>
      {children}
    </label>
  );
}

function Row({ label, value, mono }) {
  return (
    <div className="flex justify-between gap-3 p-2 rounded-lg bg-slate-900/50">
      <span className="text-slate-500">{label}</span>
      <span className={`text-slate-200 text-right break-all ${mono ? "font-mono" : ""}`}>{value}</span>
    </div>
  );
}