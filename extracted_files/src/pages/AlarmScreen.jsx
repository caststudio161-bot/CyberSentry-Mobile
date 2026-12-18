import React, { useState, useEffect, useRef } from "react";
import { useNavigate, Link } from "react-router-dom";
import { useLanguage } from "@/lib/LanguageContext";
import { base44 } from "@/api/base44Client";
import { Shield, Delete, Mail, CheckCircle2, ChevronRight, Volume2 } from "lucide-react";
import { startAlarmSound, getLocation, sendAlarmEmail } from "@/lib/alarmUtils";

export default function AlarmScreen() {
  const { t } = useLanguage();
  const navigate = useNavigate();
  const [pin, setPin] = useState("");
  const [error, setError] = useState(false);
  const [profile, setProfile] = useState(null);
  const [flash, setFlash] = useState(false);
  const [emailSent, setEmailSent] = useState(false);
  const [location, setLocation] = useState(null);
  const soundRef = useRef(null);

  useEffect(() => {
    soundRef.current = startAlarmSound();
    const flashInt = setInterval(() => setFlash((f) => !f), 400);
    (async () => {
      try {
        const me = await base44.auth.me();
        const profiles = await base44.entities.UserProfile.filter({ email: me.email });
        if (profiles.length > 0) {
          const p = profiles[0];
          setProfile(p);
          const loc = await getLocation();
          setLocation(loc);
          const ok = await sendAlarmEmail(p, loc, null);
          setEmailSent(ok);
          await base44.entities.AlarmEvent.create({
            profile_id: p.id,
            trigger_type: p.alarm_trigger_reason || "wrong_pin",
            triggered_by: "system",
            location_lat: loc?.lat,
            location_lng: loc?.lng,
            triggered_at: new Date().toISOString(),
            notes: "Alarm triggered by wrong PIN attempts",
          });
        }
      } catch (_) {}
    })();
    return () => {
      if (soundRef.current) soundRef.current.stop();
      clearInterval(flashInt);
    };
  }, []);

  const handleDigit = (d) => {
    if (pin.length >= 4) return;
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
      if (soundRef.current) soundRef.current.stop();
      try {
        await base44.entities.UserProfile.update(profile.id, {
          alarm_active: false,
          device_locked: false,
        });
      } catch (_) {}
      localStorage.setItem("wrongPinAttempts", "0");
      navigate("/dashboard");
    } else {
      setPin("");
      setError(true);
    }
  };

  return (
    <div
      className={`fixed inset-0 z-[100] flex flex-col items-center justify-center px-6 py-8 overflow-y-auto transition-colors duration-300 ${
        flash ? "bg-red-600" : "bg-blue-700"
      }`}
      style={{ paddingTop: "max(env(safe-area-inset-top), 2rem)", paddingBottom: "max(env(safe-area-inset-bottom), 2rem)" }}
    >
      {/* Logo + title */}
      <div className="flex flex-col items-center mb-6 text-white text-center">
        <div className="w-24 h-24 rounded-2xl bg-white/15 backdrop-blur-sm border-2 border-white/30 flex items-center justify-center shadow-2xl mb-3">
          <Shield className="w-12 h-12 text-white" />
        </div>
        <h1 className="text-2xl font-black tracking-wider drop-shadow-lg">{t("alarmActivation")}</h1>
        <div className="flex items-center gap-1.5 text-white/80 mt-1">
          <Volume2 className="w-4 h-4 animate-pulse" />
          <span className="text-xs font-medium">CyberSentry Security System</span>
        </div>
      </div>

      {/* Alarm info card */}
      <div className="w-full max-w-[340px] bg-black/30 backdrop-blur-md border border-white/20 rounded-2xl p-6 text-white">
        <p className="text-center text-sm text-white/90 mb-5">{t("alarmTriggeredDesc")}</p>

        {/* Status indicators */}
        <div className="flex items-center justify-center gap-4 mb-5 text-xs">
          <div className="flex items-center gap-1.5">
            <CheckCircle2 className={`w-4 h-4 ${emailSent ? "text-emerald-300" : "text-white/40"}`} />
            <span className={emailSent ? "text-emerald-200" : "text-white/60"}>Email</span>
          </div>
          <div className="flex items-center gap-1.5">
            <CheckCircle2 className={`w-4 h-4 ${location ? "text-emerald-300" : "text-white/40"}`} />
            <span className={location ? "text-emerald-200" : "text-white/60"}>GPS</span>
          </div>
        </div>

        {/* PIN dots */}
        <div className="flex justify-center gap-4 mb-5">
          {[0, 1, 2, 3].map((i) => (
            <div
              key={i}
              className={`w-4 h-4 rounded-full border-2 transition-all ${
                error ? "border-red-300 bg-red-400 animate-pulse" : i < pin.length ? "bg-white border-white" : "border-white/40"
              }`}
            />
          ))}
        </div>

        {error && <p className="text-red-200 text-xs text-center mb-3">{t("wrongPin")}</p>}

        {/* Number pad */}
        <div className="grid grid-cols-3 gap-2.5 mb-5">
          {[1, 2, 3, 4, 5, 6, 7, 8, 9].map((d) => (
            <button
              key={d}
              onClick={() => handleDigit(String(d))}
              className="aspect-square rounded-xl bg-white/15 text-white text-xl font-semibold hover:bg-white/25 active:scale-95 transition-all"
            >
              {d}
            </button>
          ))}
          <div />
          <button
            onClick={() => handleDigit("0")}
            className="aspect-square rounded-xl bg-white/15 text-white text-xl font-semibold hover:bg-white/25 active:scale-95 transition-all"
          >
            0
          </button>
          <button
            onClick={handleDelete}
            className="aspect-square rounded-xl bg-white/15 text-white hover:bg-white/25 active:scale-95 transition-all flex items-center justify-center"
          >
            <Delete className="w-5 h-5" />
          </button>
        </div>

        {/* Contact support */}
        <div className="pt-4 border-t border-white/20 text-center">
          <p className="text-xs text-white/80 mb-2">{t("enterLockCodeOrContact")}</p>
          <Link to="/contact" className="inline-flex items-center gap-1.5 text-sm text-white font-medium hover:underline">
            <Mail className="w-4 h-4" /> {t("contactUs")} <ChevronRight className="w-4 h-4" />
          </Link>
          <p className="text-sm text-white/60 mt-3">Services provided by SyncPower Dev&IT Solutions</p>
        </div>
      </div>
    </div>
  );
}