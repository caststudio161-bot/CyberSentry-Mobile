import React, { useState, useEffect } from "react";
import { Fingerprint, Lock, X } from "lucide-react";
import { isBiometricAvailable, biometricUnlock } from "@/lib/biometric";

// Consent prompt (PIN or biometric) used before approving a device or running a
// privileged device action (probe sync / debug / download data). Resolves
// onConfirm("pin" | "biometric") only after successful verification.
export default function ConsentModal({ open, title, subtitle, profile, onConfirm, onClose }) {
  const [pin, setPin] = useState("");
  const [err, setErr] = useState(false);
  const [bioAvail, setBioAvail] = useState(false);
  const [bioBusy, setBioBusy] = useState(false);

  useEffect(() => {
    if (open) {
      setPin("");
      setErr(false);
      isBiometricAvailable().then(setBioAvail);
    }
  }, [open]);

  if (!open) return null;

  const confirmPin = () => {
    const expected = profile?.security_pin;
    if (expected && pin !== expected) { setErr(true); return; }
    if (!expected && pin.length < 4) { setErr(true); return; }
    onConfirm("pin");
  };

  const confirmBio = async () => {
    setBioBusy(true);
    const ok = await biometricUnlock();
    setBioBusy(false);
    if (ok) onConfirm("biometric");
    else setErr(true);
  };

  return (
    <div className="fixed inset-0 bg-black/80 z-[60] flex items-center justify-center p-4" onClick={onClose}>
      <div className="bg-[#0a0f1c] border border-slate-800 rounded-2xl p-6 max-w-sm w-full" onClick={(e) => e.stopPropagation()}>
        <div className="flex items-start justify-between mb-4">
          <div className="flex items-center gap-2">
            <Lock className="w-5 h-5 text-cyan-400" />
            <h3 className="font-bold text-sm">{title || "Wymagana weryfikacja"}</h3>
          </div>
          <button onClick={onClose} aria-label="Zamknij" className="min-w-[44px] min-h-[44px] -mr-2 -mt-2 flex items-center justify-center text-slate-400 hover:text-slate-200">
            <X className="w-5 h-5" />
          </button>
        </div>
        {subtitle && <p className="text-xs text-slate-500 mb-4">{subtitle}</p>}

        <label className="text-xs text-slate-400 mb-1.5 block">Kod PIN aplikacji</label>
        <input
          type="password"
          value={pin}
          onChange={(e) => { setPin(e.target.value); setErr(false); }}
          onKeyDown={(e) => e.key === "Enter" && confirmPin()}
          placeholder="Wpisz PIN"
          inputMode="numeric"
          className={`w-full bg-slate-900 border rounded-lg px-4 py-3 text-center text-lg font-mono tracking-widest focus:outline-none ${err ? "border-red-500" : "border-slate-700 focus:border-cyan-500"}`}
          autoFocus
        />
        {err && <p className="text-red-400 text-xs mt-2 text-center">Nieprawidłowa weryfikacja.</p>}

        <button onClick={confirmPin} className="mt-3 w-full py-2.5 min-h-[44px] rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold hover:bg-cyan-400">
          Potwierdź PIN
        </button>

        {bioAvail && (
          <>
            <div className="flex items-center gap-2 my-3 text-[11px] text-slate-600">lub</div>
            <button onClick={confirmBio} disabled={bioBusy} className="w-full py-2.5 min-h-[44px] rounded-lg bg-slate-800 border border-slate-700 text-slate-200 text-sm font-medium hover:bg-slate-700 flex items-center justify-center gap-2 disabled:opacity-60">
              <Fingerprint className="w-4 h-4 text-cyan-400" /> {bioBusy ? "Oczekuję biometrii…" : "Użyj biometrii"}
            </button>
          </>
        )}

        <button onClick={onClose} className="mt-3 w-full py-2 rounded-lg text-slate-500 text-xs hover:text-slate-300">
          Anuluj
        </button>
      </div>
    </div>
  );
}