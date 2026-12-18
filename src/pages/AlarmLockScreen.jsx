import React, { useState, useEffect, useRef } from "react";
import { useNavigate } from "react-router-dom";
import { base44 } from "@/api/base44Client";
import { Shield, Delete, Fingerprint, KeyRound, RotateCcw, Check, AlertTriangle } from "lucide-react";
import { getLocation, sendAlarmEmail } from "@/lib/alarmUtils";
import { biometricUnlock, isBiometricAvailable } from "@/lib/biometric";
import { startAlertSiren, playAppSound } from "@/lib/appSounds";
import { FACTORY_ALARM_PINS } from "@/lib/packages";

// Covered lock-screen alarm mode. Screen flashes red/white, siren plays,
// and the device is unlocked by a separate alarm PIN (5 digits), the phone
// PIN (shared with the device lock), or biometrics. A reset flow lets the
// owner set a new alarm PIN by confirming their CyberSentry account email.
export default function AlarmLockScreen() {
  const navigate = useNavigate();
  const [pin, setPin] = useState("");
  const [error, setError] = useState(false);
  const [profile, setProfile] = useState(null);
  const [flash, setFlash] = useState(false);
  const [bioAvail, setBioAvail] = useState(false);
  const [resetOpen, setResetOpen] = useState(false);
  const [resetEmail, setResetEmail] = useState("");
  const [resetPin, setResetPin] = useState("");
  const [resetMsg, setResetMsg] = useState(null);
  const soundRef = useRef(null);
  const profileRef = useRef(null);

  useEffect(() => {
    soundRef.current = startAlertSiren();
    playAppSound("alert");
    const flashInt = setInterval(() => setFlash((f) => !f), 450);
    (async () => {
      try {
        const me = await base44.auth.me();
        const profiles = await base44.entities.UserProfile.filter({ email: me.email });
        if (profiles.length > 0) {
          const p = profiles[0];
          setProfile(p);
          profileRef.current = p;
          setResetEmail(p.email || "");
          const loc = await getLocation();
          await sendAlarmEmail(p, loc, null);
          await base44.entities.AlarmEvent.create({
            profile_id: p.id,
            trigger_type: p.alarm_trigger_reason || "alarm_lock",
            triggered_by: "system",
            location_lat: loc?.lat,
            location_lng: loc?.lng,
            triggered_at: new Date().toISOString(),
            notes: "Alarm lock screen activated",
          });
        }
      } catch { /* ignore */ }
      try { setBioAvail(await isBiometricAvailable()); } catch { setBioAvail(false); }
    })();
    return () => {
      if (soundRef.current) soundRef.current.stop();
      clearInterval(flashInt);
    };
  }, []);

  const handleDigit = (d) => {
    if (pin.length >= 5) return;
    const next = pin + d;
    setPin(next);
    setError(false);
    if (next.length === 5) setTimeout(() => checkPin(next), 160);
  };

  const handleDelete = () => { setPin(pin.slice(0, -1)); setError(false); };

  const unlock = async () => {
    const p = profileRef.current;
    if (soundRef.current) soundRef.current.stop();
    try {
      if (p) await base44.entities.UserProfile.update(p.id, { alarm_active: false, device_locked: false });
    } catch { /* ignore */ }
    try { localStorage.setItem("wrongPinAttempts", "0"); } catch { /* ignore */ }
    navigate("/dashboard");
  };

  // Verify the entered PIN against the separate alarm PIN, the shared phone
  // PIN, or the legacy security PIN. If the profile is still loading, retry
  // briefly so a fast PIN entry is never silently ignored.
  const checkPin = async (entered, retries = 0) => {
    const p = profileRef.current;
    if (!p) {
      if (retries < 12) setTimeout(() => checkPin(entered, retries + 1), 300);
      return;
    }
    const pins = [];
    if (p.alarm_pin) pins.push(p.alarm_pin);
    if (p.alarm_pin_is_factory) pins.push(...FACTORY_ALARM_PINS);
    if (p.phone_pin) pins.push(p.phone_pin);
    if (p.security_pin) pins.push(p.security_pin);
    if (pins.includes(entered)) {
      await unlock();
    } else {
      setPin("");
      setError(true);
    }
  };

  const handleBiometric = async () => {
    const ok = await biometricUnlock();
    if (ok) await unlock();
    else { setError(true); setPin(""); }
  };

  const handleReset = async () => {
    setResetMsg(null);
    if (!profile) return;
    if (!resetEmail.trim() || resetEmail.trim().toLowerCase() !== (profile.email || "").toLowerCase()) {
      setResetMsg({ ok: false, text: "Konto e-mail nie pasuje do tego urządzenia." });
      return;
    }
    if (!/^\d{5}$/.test(resetPin)) {
      setResetMsg({ ok: false, text: "Nowy PIN musi mieć dokładnie 5 cyfr." });
      return;
    }
    try {
      const updated = await base44.entities.UserProfile.update(profile.id, { alarm_pin: resetPin, alarm_active: false, device_locked: false });
      setProfile(updated);
      setResetMsg({ ok: true, text: "PIN alarmu zresetowany — odblokowano." });
      if (soundRef.current) soundRef.current.stop();
      setTimeout(() => navigate("/dashboard"), 700);
    } catch {
      setResetMsg({ ok: false, text: "Reset nie powiódł się. Spróbuj ponownie." });
    }
  };

  return (
    <div
      className={`fixed inset-0 z-[100] flex flex-col items-center justify-center px-5 py-8 overflow-y-auto transition-colors duration-[450ms] ${flash ? "bg-red-600" : "bg-white"}`}
      style={{ paddingTop: "max(env(safe-area-inset-top), 2rem)", paddingBottom: "max(env(safe-area-inset-bottom), 2rem)" }}
    >
      {/* Covered overlay: CyberSentry Alarm — This Device is Protected */}
      <div className="w-full max-w-[360px] text-center mb-5">
        <div className={`mx-auto w-24 h-24 rounded-2xl flex items-center justify-center shadow-2xl mb-3 border-2 ${flash ? "bg-red-600/30 border-white/40" : "bg-white/20 border-red-600/40"}`}>
          <Shield className={`w-12 h-12 ${flash ? "text-white" : "text-red-600"}`} />
        </div>
        <h1 className={`text-2xl font-black tracking-wide ${flash ? "text-white" : "text-red-700"}`}>CyberSentry Alarm</h1>
        <p className={`text-sm font-semibold mt-1 ${flash ? "text-white/90" : "text-red-700/90"}`}>This Device is Protected</p>
        <p className={`text-xs mt-1 ${flash ? "text-white/80" : "text-red-600/80"}`}>please write your pin</p>
      </div>

      {/* Lock card */}
      <div className={`w-full max-w-[340px] rounded-2xl p-6 border shadow-2xl ${flash ? "bg-red-700/30 border-white/30" : "bg-white/70 border-red-600/30"} backdrop-blur-md`}>
        {/* 5 PIN dots */}
        <div className="flex justify-center gap-3 mb-5">
          {[0, 1, 2, 3, 4].map((i) => (
            <div
              key={i}
              className={`w-3.5 h-3.5 rounded-full border-2 transition-all ${flash ? "border-white" : "border-red-600"} ${
                error ? "bg-red-400 animate-pulse" : i < pin.length ? (flash ? "bg-white" : "bg-red-600") : "bg-transparent"
              }`}
            />
          ))}
        </div>

        {error && (
          <p className={`text-xs text-center mb-3 flex items-center justify-center gap-1.5 ${flash ? "text-red-100" : "text-red-700"}`}>
            <AlertTriangle className="w-3.5 h-3.5" /> Nieprawidłowy PIN — spróbuj ponownie
          </p>
        )}

        {/* Number pad */}
        <div className="grid grid-cols-3 gap-2.5 mb-4">
          {[1, 2, 3, 4, 5, 6, 7, 8, 9].map((d) => (
            <button
              key={d}
              onClick={() => handleDigit(String(d))}
              className={`aspect-square rounded-xl text-xl font-semibold transition-all active:scale-95 ${flash ? "bg-white/15 text-white hover:bg-white/25" : "bg-red-600/10 text-red-700 hover:bg-red-600/20"}`}
            >
              {d}
            </button>
          ))}
          {bioAvail ? (
            <button
              onClick={handleBiometric}
              aria-label="Biometric unlock"
              className={`aspect-square rounded-xl flex items-center justify-center transition-all active:scale-95 ${flash ? "bg-white/15 text-white hover:bg-white/25" : "bg-red-600/10 text-red-700 hover:bg-red-600/20"}`}
            >
              <Fingerprint className="w-5 h-5" />
            </button>
          ) : <div />}
          <button
            onClick={() => handleDigit("0")}
            className={`aspect-square rounded-xl text-xl font-semibold transition-all active:scale-95 ${flash ? "bg-white/15 text-white hover:bg-white/25" : "bg-red-600/10 text-red-700 hover:bg-red-600/20"}`}
          >
            0
          </button>
          <button
            onClick={handleDelete}
            aria-label="Delete"
            className={`aspect-square rounded-xl flex items-center justify-center transition-all active:scale-95 ${flash ? "bg-white/15 text-white hover:bg-white/25" : "bg-red-600/10 text-red-700 hover:bg-red-600/20"}`}
          >
            <Delete className="w-5 h-5" />
          </button>
        </div>

        {/* Reset PIN — confirm CyberSentry account email to set a new alarm PIN */}
        {!resetOpen ? (
          <button
            onClick={() => setResetOpen(true)}
            className={`w-full text-xs flex items-center justify-center gap-1.5 py-2 ${flash ? "text-white/80" : "text-red-700/80"}`}
          >
            <RotateCcw className="w-3.5 h-3.5" /> Podaj PIN lub hasło telefonu, lub zaloguj się na konto CyberSentry — reset PIN
          </button>
        ) : (
          <div className={`rounded-xl p-3 border ${flash ? "bg-white/10 border-white/20" : "bg-red-600/5 border-red-600/20"} space-y-2`}>
            <p className={`text-[11px] flex items-center gap-1.5 ${flash ? "text-white/80" : "text-red-700"}`}>
              <KeyRound className="w-3.5 h-3.5" /> Zaloguj się na konto CyberSentry, aby zresetować PIN alarmu
            </p>
            <input
              type="email"
              value={resetEmail}
              onChange={(e) => setResetEmail(e.target.value)}
              placeholder="E-mail konta CyberSentry"
              className={`w-full bg-transparent border rounded-lg px-3 py-2 text-sm focus:outline-none ${flash ? "border-white/30 text-white placeholder-white/50" : "border-red-600/30 text-red-800 placeholder-red-700/40"}`}
            />
            <input
              type="password"
              inputMode="numeric"
              maxLength={5}
              value={resetPin}
              onChange={(e) => setResetPin(e.target.value.replace(/\D/g, "").slice(0, 5))}
              placeholder="Nowy PIN (5 cyfr)"
              className={`w-full border rounded-lg px-3 py-2 text-sm font-mono tracking-widest focus:outline-none ${flash ? "bg-transparent border-white/30 text-white placeholder-white/50" : "bg-transparent border-red-600/30 text-red-800 placeholder-red-700/40"}`}
            />
            {resetMsg && (
              <p className={`text-[11px] flex items-center gap-1.5 ${resetMsg.ok ? (flash ? "text-emerald-200" : "text-emerald-700") : "text-red-300"}`}>
                {resetMsg.ok ? <Check className="w-3.5 h-3.5" /> : <AlertTriangle className="w-3.5 h-3.5" />} {resetMsg.text}
              </p>
            )}
            <div className="flex gap-2 pt-1">
              <button onClick={() => { setResetOpen(false); setResetMsg(null); }} className={`flex-1 py-2 rounded-lg border text-xs ${flash ? "border-white/30 text-white" : "border-red-600/30 text-red-700"}`}>Anuluj</button>
              <button onClick={handleReset} className="flex-1 py-2 rounded-lg bg-red-600 text-white text-xs font-bold flex items-center justify-center gap-1.5"><RotateCcw className="w-3.5 h-3.5" /> Resetuj PIN</button>
            </div>
          </div>
        )}

        {/* Official Security Watermark */}
        <div className="mt-5 text-center select-none">
          <div className={`inline-flex items-center gap-2 px-3.5 py-1.5 rounded-full border text-xs font-mono tracking-wider font-bold shadow-lg ${
            flash ? "bg-black/40 border-white/40 text-white" : "bg-red-950/40 border-red-500/40 text-red-300"
          }`}>
            <Shield className="w-4 h-4" />
            <span>Protected by SyncPower Dev&It Solutions</span>
          </div>
        </div>
      </div>
    </div>
  );
}