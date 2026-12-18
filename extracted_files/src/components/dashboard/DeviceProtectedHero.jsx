import React, { useState } from "react";
import { Shield, ShieldCheck, Fingerprint, Building2, Hash, Smartphone, Lock, Unlock, KeyRound, AlertTriangle } from "lucide-react";

// Card #1 on the Dashboard: the "Device Protected" widget. Shows the user's
// name, membership number (verification on the device), the unique Device ID,
// and the company name for business accounts — alongside the protection state.
// Sensitive identifiers (Membership No. + Device ID) are hidden behind a
// mosaic blur and revealed only after the user taps "Unlock more" and enters
// the app PIN (profile.security_pin).
export default function DeviceProtectedHero({ profile, devices, protections }) {
  const keys = Object.keys(protections || {});
  const activeCount = keys.length ? Object.values(protections).filter(Boolean).length : 0;
  const allProtected = keys.length > 0 && activeCount === keys.length;

  const firstDevice = devices?.[0] || null;
  const isBusiness = profile?.is_company || profile?.package_tier === "business" || profile?.account_role === "business_admin" || profile?.account_role === "employee";
  const companyName = profile?.company_name || (firstDevice?.company_name ? firstDevice.company_name : "");
  const fullName = profile ? `${profile.first_name || ""} ${profile.last_name || ""}`.trim() : "";

  const [unlocked, setUnlocked] = useState(false);
  const [showPin, setShowPin] = useState(false);
  const [pin, setPin] = useState("");
  const [error, setError] = useState(false);

  const hasPin = !!profile?.security_pin;
  const requestUnlock = () => { if (hasPin) setShowPin(true); else setUnlocked(true); };
  const submitPin = () => {
    if (pin && pin === profile?.security_pin) {
      setUnlocked(true); setShowPin(false); setPin(""); setError(false);
    } else setError(true);
  };

  const mosaic = unlocked ? "" : "blur-[7px] select-none pointer-events-none";

  return (
    <div className="relative overflow-hidden rounded-2xl bg-gradient-to-br from-slate-900 to-slate-950 border border-slate-800 p-5">
      <div className={`absolute top-0 right-0 w-64 h-64 rounded-full blur-[80px] ${allProtected ? "bg-emerald-500/10" : "bg-amber-500/10"}`} />
      <div className="relative flex flex-col sm:flex-row items-start sm:items-center gap-5">
        {/* Shield + status */}
        <div className="relative shrink-0">
          <div className={`w-20 h-20 rounded-full flex items-center justify-center ${allProtected ? "bg-emerald-500/10 border-2 border-emerald-500/30" : "bg-amber-500/10 border-2 border-amber-500/30"}`}>
            {allProtected ? <ShieldCheck className="w-10 h-10 text-emerald-400" /> : <Shield className="w-10 h-10 text-amber-400" />}
          </div>
          <div className={`absolute -bottom-1 -right-1 w-6 h-6 rounded-full border-4 border-slate-950 ${allProtected ? "bg-emerald-400" : "bg-amber-400"}`} />
        </div>

        {/* Identity block */}
        <div className="flex-1 min-w-0 w-full">
          <div className="flex items-center gap-2 flex-wrap">
            <h2 className="text-lg font-bold">
              {allProtected ? "Device Protected" : `${activeCount}/${keys.length || 6} Active`}
            </h2>
            <span className="text-[11px] px-2 py-0.5 rounded-full bg-cyan-500/10 text-cyan-400 border border-cyan-500/20 uppercase">{profile?.package_tier || "free"}</span>
            {isBusiness && <span className="text-[11px] px-2 py-0.5 rounded-full bg-violet-500/10 text-violet-400 border border-violet-500/20 uppercase flex items-center gap-1"><Building2 className="w-3 h-3" /> Business</span>}
            <button
              onClick={unlocked ? () => setUnlocked(false) : requestUnlock}
              className={`ml-auto min-h-[36px] px-3 rounded-lg text-xs font-bold flex items-center gap-1.5 border transition-all ${
                unlocked ? "bg-cyan-500/10 text-cyan-400 border-cyan-500/30" : "bg-slate-800/60 text-slate-300 border-slate-700 hover:border-cyan-500/40"
              }`}
            >
              {unlocked ? <Unlock className="w-3.5 h-3.5" /> : <Lock className="w-3.5 h-3.5" />}
              {unlocked ? "Zablokuj" : "Unlock more"}
            </button>
          </div>

          {fullName && <p className="text-sm text-slate-300 mt-1 truncate">{fullName}</p>}

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-2 mt-3">
            {/* Membership number — verifies the user on the device */}
            <div className="rounded-lg bg-slate-950/60 border border-slate-800 px-3 py-2">
              <p className="text-[11px] text-slate-500 flex items-center gap-1.5"><Fingerprint className="w-3.5 h-3.5 text-cyan-400" /> Membership No.</p>
              <p className={`text-sm font-mono font-bold text-cyan-400 tracking-wider mt-0.5 ${mosaic}`}>{profile?.membership_number || "—"}</p>
            </div>
            {/* Device ID — unique per device, shown on certificate + parental control */}
            <div className="rounded-lg bg-slate-950/60 border border-slate-800 px-3 py-2">
              <p className="text-[11px] text-slate-500 flex items-center gap-1.5"><Hash className="w-3.5 h-3.5 text-emerald-400" /> Device ID{devices?.length > 1 ? ` (1 of ${devices.length})` : ""}</p>
              <p className={`text-sm font-mono font-bold text-emerald-400 tracking-wider mt-0.5 flex items-center gap-1.5 ${mosaic}`}>
                <Smartphone className="w-3.5 h-3.5 text-slate-500 shrink-0" />
                <span className="truncate">{firstDevice?.device_uid || "—"}</span>
              </p>
            </div>
          </div>

          {!unlocked && (
            <p className="text-[11px] text-slate-500 mt-2 flex items-center gap-1.5">
              <AlertTriangle className="w-3 h-3 text-amber-400" />
              Kod ID ukryty mozaiką — "Unlock more" + PIN aplikacji.
            </p>
          )}

          {isBusiness && companyName && (
            <div className="mt-2 flex items-center gap-1.5 text-xs text-slate-400">
              <Building2 className="w-3.5 h-3.5 text-violet-400" />
              <span className="truncate">Registered to: <b className="text-slate-200">{companyName}</b></span>
            </div>
          )}
        </div>
      </div>

      {showPin && (
        <div className="fixed inset-0 bg-black/80 z-[60] flex items-center justify-center p-4" onClick={() => setShowPin(false)}>
          <div className="bg-[#0a0f1c] border border-slate-800 rounded-2xl p-6 max-w-sm w-full" onClick={(e) => e.stopPropagation()}>
            <div className="text-center mb-4">
              <KeyRound className="w-10 h-10 text-cyan-400 mx-auto mb-2" />
              <h3 className="font-bold text-lg">PIN aplikacji</h3>
              <p className="text-xs text-slate-500 mt-1">Wpisz PIN, aby odsłonić kod ID urządzenia.</p>
            </div>
            <input
              type="password"
              value={pin}
              onChange={(e) => { setPin(e.target.value); setError(false); }}
              onKeyDown={(e) => e.key === "Enter" && submitPin()}
              placeholder="••••"
              className={`w-full bg-slate-900 border rounded-lg px-4 py-3 text-center text-lg font-mono tracking-widest focus:outline-none transition-colors ${error ? "border-red-500" : "border-slate-700 focus:border-cyan-500"}`}
              autoFocus
            />
            {error && <p className="text-red-400 text-xs mt-2 text-center">Nieprawidłowy PIN.</p>}
            <div className="flex gap-3 mt-4">
              <button onClick={() => setShowPin(false)} className="flex-1 py-2.5 rounded-lg border border-slate-700 text-slate-400 text-sm hover:bg-slate-800">Anuluj</button>
              <button onClick={submitPin} className="flex-1 py-2.5 rounded-lg bg-cyan-500 text-white text-sm font-medium hover:bg-cyan-400">Odblokuj</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}