import React, { useState, useEffect } from "react";
import { useNavigate, Link } from "react-router-dom";
import { useLanguage } from "@/lib/LanguageContext";
import { base44 } from "@/api/base44Client";
import { Shield, Delete, AlertTriangle, Mail, ChevronRight, Fingerprint, Siren, Loader2, Lock } from "lucide-react";
import { isBiometricAvailable, biometricUnlock, biometricEnabled, setBiometricEnabled } from "@/lib/biometric";
import { isProtectedActive, protectedUnlockFlow, recordUnlock } from "@/lib/protectedLock";
import { triggerSos } from "@/lib/sos";
import { toast } from "@/components/ui/use-toast";

export default function LockScreen() {
  const { t } = useLanguage();
  const navigate = useNavigate();
  const [pin, setPin] = useState("");
  const [attempts, setAttempts] = useState(0);
  const [error, setError] = useState(false);
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [bioAvailable, setBioAvailable] = useState(false);
  const [bioEnabled, setBioEnabled] = useState(biometricEnabled());
  const [bioBusy, setBioBusy] = useState(false);
  const [sosBusy, setSosBusy] = useState(false);
  const [lockoutMs, setLockoutMs] = useState(0);

  useEffect(() => {
    (async () => {
      try {
        const me = await base44.auth.me();
        const profiles = await base44.entities.UserProfile.filter({ email: me.email });
        if (profiles.length > 0) setProfile(profiles[0]);
      } catch (_) {}
      setLoading(false);
      setBioAvailable(await isBiometricAvailable());
    })();
  }, []);

  // Live countdown of the 24h lockout window (3 wrong PIN attempts).
  useEffect(() => {
    const tick = () => {
      if (profile?.lockout_until) {
        const remain = new Date(profile.lockout_until).getTime() - Date.now();
        setLockoutMs(remain > 0 ? remain : 0);
      } else {
        setLockoutMs(0);
      }
    };
    tick();
    const id = setInterval(tick, 1000);
    return () => clearInterval(id);
  }, [profile?.lockout_until]);

  const doBiometricUnlock = async () => {
    setBioBusy(true);
    const ok = await biometricUnlock();
    setBioBusy(false);
    if (!ok) { setError(true); return; }
    setBiometricEnabled(true);
    setBioEnabled(true);
    localStorage.setItem("wrongPinAttempts", "0");
    if (profile) { try { await base44.entities.UserProfile.update(profile.id, { device_locked: false }); } catch (_) {} }
    try { if (isProtectedActive()) { await protectedUnlockFlow(profile); } else { await recordUnlock(profile, "biometric"); } } catch (_) {}
    navigate("/dashboard");
  };

  const handleSos = async () => {
    setSosBusy(true);
    let member = null;
    const mid = localStorage.getItem("cs_child_member_id");
    if (mid) { try { member = await base44.entities.FamilyMember.get(mid); } catch (_) {} }
    try {
      await triggerSos(profile, member);
      toast({ title: "SOS wysłane do rodzica", description: "Lokalizacja, zdjęcie i audio przekazane." });
    } catch (e) {
      toast({ title: "SOS nieudane", variant: "destructive" });
    }
    setSosBusy(false);
  };

  const handleDigit = (d) => {
    if (lockoutMs > 0 || pin.length >= 4) return;
    const next = pin + d;
    setPin(next);
    setError(false);
    if (next.length === 4) setTimeout(() => checkPin(next), 150);
  };

  const handleDelete = () => {
    setPin(pin.slice(0, -1));
    setError(false);
  };

  const checkPin = async (entered) => {
    if (!profile) return;
    if (entered === (profile.security_pin || "0000")) {
      localStorage.setItem("wrongPinAttempts", "0");
      try { await base44.entities.UserProfile.update(profile.id, { device_locked: false }); } catch (_) {}
      try { if (isProtectedActive()) { await protectedUnlockFlow(profile); } else { await recordUnlock(profile, "pin"); } } catch (_) {}
      navigate("/dashboard");
    } else {
      const newAttempts = attempts + 1;
      setAttempts(newAttempts);
      localStorage.setItem("wrongPinAttempts", String(newAttempts));
      setPin("");
      setError(true);
      // 3 wrong PIN attempts → trigger Anti-Theft Alarm and Lockout.
      if (newAttempts >= 3) {
        try {
          const until = new Date(Date.now() + 24 * 60 * 60 * 1000).toISOString();
          const updated = await base44.entities.UserProfile.update(profile.id, {
            device_locked: true,
            lockout_until: until,
            alarm_trigger_reason: "3_failed_pin_attempts",
          });
          setProfile(updated);
          setLockoutMs(24 * 60 * 60 * 1000);
        } catch (_) {}
        toast({
          title: "ALARM ANTYKRADZIEŻOWY!",
          description: "Wykryto 3 nieudane próby wprowadzenia PIN. Aktywowano blokadę i alarm telefonu.",
          variant: "destructive"
        });
        // Switch to full alarm screen with siren & strobes
        setTimeout(() => {
          navigate("/alarm-lock");
        }, 600);
      }
    }
  };

  if (loading) {
    return (
      <div className="fixed inset-0 flex items-center justify-center bg-[#080c14]">
        <div className="w-8 h-8 border-4 border-slate-700 border-t-cyan-400 rounded-full animate-spin" />
      </div>
    );
  }

  return (
    <div className="fixed inset-0 z-[100] flex flex-col items-center justify-center bg-[#080c14] px-6 py-8 overflow-y-auto">
      {/* Logo */}
      <div className="flex flex-col items-center mb-8">
        <div className="w-20 h-20 rounded-2xl bg-gradient-to-br from-cyan-400 to-blue-600 flex items-center justify-center shadow-lg shadow-cyan-500/30 mb-3">
          <Shield className="w-10 h-10 text-white" />
        </div>
        <p className="text-cyan-400 text-sm font-medium">SyncPower CyberSentry</p>
      </div>

      {/* Lock card */}
      <div className="w-full max-w-[320px] bg-slate-900/60 border border-slate-800 rounded-2xl p-6">
        <div className="text-center mb-6">
          <h2 className="text-lg font-bold">{t("enterPinToUnlock")}</h2>
          {lockoutMs === 0 && attempts > 0 && (
            <p className={`text-xs mt-1.5 ${attempts >= 2 ? "text-red-400" : "text-amber-400"}`}>
              {t("wrongAttempts")}: {attempts}/3
            </p>
          )}
          {!profile?.security_pin && (
            <p className="text-xs mt-1.5 text-cyan-400/70">{t("defaultPinHint")}</p>
          )}
        </div>

        {lockoutMs > 0 ? (
          <LockoutPanel ms={lockoutMs} t={t} />
        ) : (
          <>
            {/* PIN dots */}
            <div className="flex justify-center gap-4 mb-6">
              {[0, 1, 2, 3].map((i) => (
                <div
                  key={i}
                  className={`w-3.5 h-3.5 rounded-full transition-all ${
                    error ? "bg-red-500 animate-pulse" : i < pin.length ? "bg-cyan-400" : "bg-slate-700"
                  }`}
                />
              ))}
            </div>

            {error && (
              <p className="text-red-400 text-xs text-center mb-4 flex items-center justify-center gap-1.5">
                <AlertTriangle className="w-3.5 h-3.5" /> {t("wrongPin")}
              </p>
            )}

            {bioAvailable && (
              <div className="mb-5 flex flex-col items-center gap-2">
                <button
                  onClick={doBiometricUnlock}
                  disabled={bioBusy}
                  className="min-h-[48px] w-full rounded-xl bg-cyan-500/10 border border-cyan-500/30 text-cyan-400 text-sm font-bold flex items-center justify-center gap-2 disabled:opacity-60"
                >
                  <Fingerprint className="w-5 h-5" /> {bioBusy ? t("scanning") : bioEnabled ? t("bioUnlock") : t("bioEnable")}
                </button>
              </div>
            )}

            {/* Number pad */}
            <div className="grid grid-cols-3 gap-3 mb-6">
              {[1, 2, 3, 4, 5, 6, 7, 8, 9].map((d) => (
                <button
                  key={d}
                  onClick={() => handleDigit(String(d))}
                  className="aspect-square rounded-xl bg-slate-800/60 text-slate-100 text-xl font-semibold hover:bg-slate-700/60 active:scale-95 transition-all"
                >
                  {d}
                </button>
              ))}
              <div />
              <button
                onClick={() => handleDigit("0")}
                className="aspect-square rounded-xl bg-slate-800/60 text-slate-100 text-xl font-semibold hover:bg-slate-700/60 active:scale-95 transition-all"
              >
                0
              </button>
              <button
                onClick={handleDelete}
                className="aspect-square rounded-xl bg-slate-800/60 text-slate-100 hover:bg-slate-700/60 active:scale-95 transition-all flex items-center justify-center"
              >
                <Delete className="w-5 h-5" />
              </button>
            </div>
          </>
        )}

        {/* SOS — child alert to parent */}
        <button onClick={handleSos} disabled={sosBusy} className="w-full min-h-[48px] mb-3 rounded-xl bg-red-500 hover:bg-red-400 text-white font-bold flex items-center justify-center gap-2 disabled:opacity-60">
          {sosBusy ? <Loader2 className="w-5 h-5 animate-spin" /> : <Siren className="w-5 h-5" />} SOS — powiadom rodzica
        </button>

        {/* Contact support */}
        <div className="pt-4 border-t border-slate-800 text-center">
          <p className="text-xs text-slate-500 mb-2">{t("enterLockCodeOrContact")}</p>
          <Link to="/contact" className="inline-flex items-center gap-1.5 text-xs text-cyan-400 hover:text-cyan-300">
            <Mail className="w-3.5 h-3.5" /> {t("contactUs")} <ChevronRight className="w-3 h-3" />
          </Link>
        </div>
      </div>

      {/* Official Security Watermark on Lock Screen */}
      <div className="mt-6 text-center select-none">
        <div className="inline-flex items-center gap-2 px-3.5 py-1.5 rounded-full bg-cyan-950/40 border border-cyan-500/30 text-xs font-mono tracking-wider text-cyan-300 shadow-lg shadow-cyan-950/60 backdrop-blur">
          <Shield className="w-4 h-4 text-cyan-400" />
          <span className="font-bold">Protected by SyncPower Dev&It Solutions</span>
        </div>
      </div>
    </div>
  );
}

function LockoutPanel({ ms, t }) {
  const total = Math.max(0, Math.floor(ms / 1000));
  const h = Math.floor(total / 3600);
  const m = Math.floor((total % 3600) / 60);
  const s = total % 60;
  const pad = (n) => String(n).padStart(2, "0");
  return (
    <div className="flex flex-col items-center text-center py-4">
      <div className="w-16 h-16 rounded-2xl bg-red-500/15 border border-red-500/30 flex items-center justify-center mb-4">
        <Lock className="w-8 h-8 text-red-400" />
      </div>
      <h3 className="text-base font-bold text-red-400">{t("locked24h")}</h3>
      <p className="text-xs text-slate-400 mt-1.5 mb-4">{t("wrongPinLock")}</p>
      <div className="font-mono text-2xl tracking-widest text-slate-100 bg-slate-800/50 border border-slate-700 rounded-xl px-4 py-2.5">
        {pad(h)}:{pad(m)}:{pad(s)}
      </div>
      <p className="text-xs text-slate-500 mt-3">{t("tryAgainIn")}</p>
    </div>
  );
}