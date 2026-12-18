import React, { useEffect, useState } from "react";
import { useSearchParams, Link } from "react-router-dom";
import { Lock, Shield, Building2, Phone, MapPin, AlertTriangle } from "lucide-react";
import { base44 } from "@/api/base44Client";

// Service Lock screen — full-screen notice shown on a stolen/lost company
// device. Tells service shops and finders the device can't be unlocked, data
// is private/confidential, and to report it to the police.
export default function ServiceLockScreen() {
  const [params] = useSearchParams();
  const deviceId = params.get("device");
  const [device, setDevice] = useState(null);
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    (async () => {
      try {
        const me = await base44.auth.me();
        const ps = await base44.entities.UserProfile.filter({ email: me.email });
        if (ps[0]) setProfile(ps[0]);
        if (deviceId) {
          const d = await base44.entities.Device.get(deviceId);
          setDevice(d);
        } else {
          const devs = await base44.entities.Device.filter({ profile_id: ps[0]?.id });
          const lost = devs.find((x) => x.is_company_device && (x.lost_mode || x.is_locked));
          if (lost) setDevice(lost);
        }
      } catch {}
      setLoading(false);
    })();
  }, [deviceId]);

  if (loading) {
    return <div className="fixed inset-0 flex items-center justify-center bg-black"><div className="w-8 h-8 border-4 border-red-900 border-t-red-500 rounded-full animate-spin" /></div>;
  }

  const company = device?.company_name || profile?.company_name || "—";
  const address = [profile?.billing_address, profile?.billing_city, profile?.billing_zip, profile?.billing_country].filter(Boolean).join(", ") || "—";
  const phone = profile?.phone || "—";
  const seal = device?.seal_number || "—";
  const uid = device?.device_uid || "—";

  return (
    <div className="fixed inset-0 z-[100] bg-black text-white flex flex-col items-center justify-center p-6 overflow-y-auto">
      <div className="max-w-md w-full text-center space-y-5">
        {/* Lock + header */}
        <div className="w-20 h-20 rounded-full bg-red-500/15 border-2 border-red-500/50 flex items-center justify-center mx-auto">
          <Lock className="w-10 h-10 text-red-500" />
        </div>
        <div>
          <h1 className="text-2xl font-bold tracking-wide">🔒 SERVICE LOCKED</h1>
          <p className="text-sm text-red-400 mt-1 uppercase tracking-wider">Property of {company}</p>
        </div>

        {/* Notice */}
        <div className="rounded-2xl border border-red-500/30 bg-red-500/5 p-5 space-y-3 text-left">
          <p className="text-sm text-slate-200 flex items-start gap-2"><AlertTriangle className="w-4 h-4 text-red-400 mt-0.5 shrink-0" /> This device can't be unlocked in a service shop, because data on this device is <b>private and confidential</b>.</p>
          <p className="text-sm text-slate-200 flex items-start gap-2"><Shield className="w-4 h-4 text-cyan-400 mt-0.5 shrink-0" /> Please report to the <b>police</b> if you find this device.</p>
        </div>

        {/* Company contact */}
        <div className="rounded-2xl border border-slate-800 bg-slate-950 p-5 text-left space-y-2">
          <p className="text-xs uppercase tracking-wider text-slate-500 flex items-center gap-1.5"><Building2 className="w-3.5 h-3.5" /> Company</p>
          <p className="text-sm font-bold text-white">{company}</p>
          <p className="text-xs text-slate-400 flex items-start gap-1.5"><MapPin className="w-3.5 h-3.5 mt-0.5 shrink-0" /> {address}</p>
          <p className="text-xs text-slate-400 flex items-center gap-1.5"><Phone className="w-3.5 h-3.5" /> {phone}</p>
          <div className="pt-2 border-t border-slate-800 grid grid-cols-2 gap-2">
            <div>
              <p className="text-[10px] text-slate-500">Seal / plomba</p>
              <p className="text-[10px] font-mono text-cyan-400 break-all">{seal}</p>
            </div>
            <div>
              <p className="text-[10px] text-slate-500">Device UID</p>
              <p className="text-[10px] font-mono text-slate-300 break-all">{uid}</p>
            </div>
          </div>
        </div>

        <p className="text-xs text-slate-400">Device is Protected by <span className="text-cyan-400 font-bold">CyberSentry</span> — SyncPower Dev&IT Solutions</p>

        <Link to="/device" className="inline-block text-xs text-slate-600 underline mt-2">Powrót</Link>
      </div>
    </div>
  );
}