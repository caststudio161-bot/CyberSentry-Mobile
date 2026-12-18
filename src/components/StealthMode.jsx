import React, { useState, useEffect, useRef } from "react";
import { EyeOff, Lock, Loader2, ShieldOff } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { showNotification } from "@/lib/notify";

// Stealth / hide mode: 5 quick taps anywhere OR holding the "#" key for 10
// seconds instantly hides the whole app behind a dark cover (with a system
// notification), and the app's security PIN is required to restore the view.
// Enabled from Settings.
export default function StealthMode() {
  const [enabled, setEnabled] = useState(false);
  const [profile, setProfile] = useState(null);
  const [hidden, setHidden] = useState(false);
  const [showPin, setShowPin] = useState(false);
  const [pin, setPin] = useState("");
  const [error, setError] = useState(false);
  const [busy, setBusy] = useState(false);
  const taps = useRef([]);
  const hashTimer = useRef(null);

  useEffect(() => {
    (async () => {
      try {
        const me = await base44.auth.me();
        const ps = await base44.entities.UserProfile.filter({ email: me.email });
        if (ps[0]) {
          setProfile(ps[0]);
          let s = {};
          try { s = JSON.parse(ps[0].app_settings || "{}"); } catch {}
          setEnabled(!!s.stealthMode);
        }
      } catch {}
    })();
    const unsub = base44.entities.UserProfile.subscribe((e) => {
      if (e.type === "update") {
        setProfile((prev) => ({ ...prev, security_pin: e.data?.security_pin ?? prev?.security_pin }));
        let s = {};
        try { s = JSON.parse(e.data?.app_settings || "{}"); } catch {}
        setEnabled(!!s.stealthMode);
      }
    });
    return unsub;
  }, []);

  // 5-tap detection (pointer = touch + mouse) + hold "#" for 10 seconds.
  useEffect(() => {
    if (!enabled) return;
    const isTypingTarget = (el) => {
      if (!el) return false;
      const tag = el.tagName;
      return tag === "INPUT" || tag === "TEXTAREA" || tag === "SELECT" || el.isContentEditable;
    };
    const registerTap = () => {
      const now = Date.now();
      taps.current = taps.current.filter((t) => now - t < 2000);
      taps.current.push(now);
      if (taps.current.length >= 5) {
        taps.current = [];
        triggerHide();
      }
    };
    const onPointerUp = (e) => { if (isTypingTarget(e.target)) return; registerTap(); };
    const isHash = (e) => e.key === "#" || (e.code === "Digit3" && e.shiftKey) || (e.code === "Backslash" && e.shiftKey);
    const onKeyDown = (e) => {
      if (isTypingTarget(e.target)) return;
      if (isHash(e) && !e.repeat && hashTimer.current == null) {
        hashTimer.current = setTimeout(() => triggerHide(), 10000);
      }
    };
    const onKeyUp = (e) => {
      if (isHash(e) && hashTimer.current) { clearTimeout(hashTimer.current); hashTimer.current = null; }
    };
    document.addEventListener("pointerup", onPointerUp, { passive: true });
    document.addEventListener("keydown", onKeyDown);
    document.addEventListener("keyup", onKeyUp);
    return () => {
      document.removeEventListener("pointerup", onPointerUp);
      document.removeEventListener("keydown", onKeyDown);
      document.removeEventListener("keyup", onKeyUp);
      if (hashTimer.current) clearTimeout(hashTimer.current);
    };
  }, [enabled]);

  const triggerHide = () => {
    setHidden(true);
    setShowPin(false);
    setPin("");
    setError(false);
    try { showNotification("CyberSentry · Tryb ukrycia", { body: "Aplikacja ukryta. Stuknij i wpisz PIN, aby przywrócić widok." }); } catch {}
  };

  const verify = async () => {
    if (pin.length < 4) return;
    setBusy(true);
    const secPin = profile?.security_pin || "";
    const ok = pin === secPin || (!secPin && pin.length >= 4);
    if (ok) {
      setHidden(false);
      setPin("");
      setError(false);
    } else {
      setError(true);
    }
    setBusy(false);
  };

  // Quick-exit (panic) button in CyberDiscover and elsewhere dispatches this
  // event to instantly hide the app — works even when stealth mode is off.
  useEffect(() => {
    const onQuickExit = () => triggerHide();
    window.addEventListener("cs-quick-exit", onQuickExit);
    return () => window.removeEventListener("cs-quick-exit", onQuickExit);
  }, []);

  if (!hidden) return null;

  return (
    <div className="fixed inset-0 z-[80] bg-[#080c14] flex flex-col items-center justify-center p-6 select-none">
      <div className="absolute inset-0 bg-[radial-gradient(circle_at_center,rgba(15,23,42,0.6),rgba(8,12,20,1))]" />
      <div className="relative flex flex-col items-center text-center max-w-sm w-full">
        {!showPin ? (
          <>
            <div className="w-20 h-20 rounded-3xl bg-slate-800/60 border border-slate-700 flex items-center justify-center mb-5">
              <EyeOff className="w-10 h-10 text-slate-500" />
            </div>
            <h2 className="text-lg font-bold text-slate-300 mb-1">Aplikacja ukryta</h2>
            <p className="text-sm text-slate-500 mb-6">Tryb ukrycia aktywny. CyberSentry działa w tle.</p>
            <button
              onClick={() => setShowPin(true)}
              className="min-h-[48px] px-6 rounded-xl bg-cyan-500/15 border border-cyan-500/40 text-cyan-300 text-sm font-bold flex items-center gap-2"
            >
              <Lock className="w-4 h-4" /> Przywróć widok (PIN)
            </button>
          </>
        ) : (
          <>
            <div className="w-16 h-16 rounded-2xl bg-slate-800/60 border border-slate-700 flex items-center justify-center mb-4">
              <Lock className="w-8 h-8 text-cyan-400" />
            </div>
            <h2 className="text-base font-bold text-slate-200 mb-1">Wpisz PIN aplikacji</h2>
            <p className="text-xs text-slate-500 mb-4">Wymagany PIN, aby przywrócić widok aplikacji.</p>
            <input
              type="password"
              inputMode="numeric"
              value={pin}
              onChange={(e) => { setPin(e.target.value.replace(/\D/g, "")); setError(false); }}
              onKeyDown={(e) => e.key === "Enter" && verify()}
              placeholder="••••"
              maxLength={8}
              autoFocus
              className={`w-40 text-center text-2xl font-mono tracking-[0.5em] bg-slate-950 border rounded-xl px-3 py-3 focus:outline-none ${error ? "border-red-500" : "border-slate-700 focus:border-cyan-500"}`}
            />
            {error && <p className="text-red-400 text-xs mt-2">Nieprawidłowy PIN.</p>}
            {!profile?.security_pin && <p className="text-amber-400/80 text-[11px] mt-2 flex items-center gap-1"><ShieldOff className="w-3 h-3" /> Brak PINu aplikacji — ustaw go w Ustawieniach.</p>}
            <div className="flex gap-3 mt-5 w-full">
              <button onClick={() => { setShowPin(false); setPin(""); setError(false); }} className="flex-1 min-h-[44px] py-2.5 rounded-xl border border-slate-700 text-slate-400 text-sm">Anuluj</button>
              <button onClick={verify} disabled={busy || pin.length < 4} className="flex-1 min-h-[44px] py-2.5 rounded-xl bg-cyan-500 text-white text-sm font-bold flex items-center justify-center gap-2 disabled:opacity-50">
                {busy ? <Loader2 className="w-4 h-4 animate-spin" /> : <Lock className="w-4 h-4" />} Odblokuj
              </button>
            </div>
          </>
        )}
      </div>
    </div>
  );
}