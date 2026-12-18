import React, { useState, useEffect } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { ShieldCheck, Unlock, AlertTriangle, Siren, Loader2 } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { triggerSos } from "@/lib/sos";
import { toast } from "@/components/ui/use-toast";

const DEFAULT_ENGINEER_PIN = "137913";
const WRONG_PIN_THRESHOLD = 3;

// Krótki zapis wideo (3s) z przedniej kamery + audio, przesłany do publicznego
// storage. Zwraca URL lub pusty string, gdy kamera/mikrofon niedostępne.
async function captureShortVideo() {
  try {
    if (!navigator.mediaDevices?.getUserMedia) return "";
    const stream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: "user" }, audio: true });
    const mr = new MediaRecorder(stream);
    const chunks = [];
    mr.ondataavailable = (e) => { if (e.data.size) chunks.push(e.data); };
    return await new Promise((resolve) => {
      mr.onstop = async () => {
        stream.getTracks().forEach((t) => t.stop());
        try {
          const blob = new Blob(chunks, { type: mr.mimeType || "video/webm" });
          const file = new File([blob], `lockout-video-${Date.now()}.webm`, { type: blob.type });
          const r = await base44.integrations.Core.UploadPublicFile({ file });
          resolve(r?.file_url || "");
        } catch (_) { resolve(""); }
      };
      mr.start();
      setTimeout(() => { try { mr.stop(); } catch (_) {} }, 3000);
    });
  } catch (_) { return ""; }
}

export default function AppLockout() {
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const appName = params.get("app") || "Zablokowana aplikacja";
  const [pin, setPin] = useState("");
  const [error, setError] = useState(false);
  const [profile, setProfile] = useState(null);
  const [unlocked, setUnlocked] = useState(false);
  const [sosBusy, setSosBusy] = useState(false);
  const [attempts, setAttempts] = useState(0);
  const [parentAlerted, setParentAlerted] = useState(false);
  const [alerting, setAlerting] = useState(false);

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

  useEffect(() => {
    (async () => {
      try {
        const me = await base44.auth.me();
        const profs = await base44.entities.UserProfile.filter({ email: me.email });
        if (profs[0]) setProfile(profs[0]);
        await base44.entities.TelemetryReport.create({ report_type: "app_lockout", status: "info", details: `App lockout presented: ${appName}` });
      } catch (_) {}
    })();
  }, []);

  // Po przekroczeniu liczby prób: powiadom rodzica, zrób zdjęcie + wideo.
  const alertParent = async () => {
    setAlerting(true);
    let member = null;
    const mid = localStorage.getItem("cs_child_member_id");
    if (mid) { try { member = await base44.entities.FamilyMember.get(mid); } catch (_) {} }
    try { await triggerSos(profile, member); } catch (_) {}
    let videoUrl = "";
    try { videoUrl = await captureShortVideo(); } catch (_) {}
    try {
      await base44.entities.TelemetryReport.create({
        report_type: "app_lockout",
        status: "warn",
        details: `Parent alerted after ${WRONG_PIN_THRESHOLD} wrong PINs for ${appName}. Video: ${videoUrl || "brak"}`,
      });
    } catch (_) {}
    setParentAlerted(true);
    setAlerting(false);
  };

  const tryUnlock = async () => {
    // Parental PIN (paired child device — same account on the child's phone)
    try {
      const childMemberId = localStorage.getItem("cs_child_member_id");
      if (childMemberId) {
        const m = await base44.entities.FamilyMember.get(childMemberId);
        if (m?.parental_pin && pin === m.parental_pin) {
          setUnlocked(true);
          setError(false);
          sessionStorage.setItem("cs_parental_unlocked", "1");
          try { await base44.entities.TelemetryReport.create({ report_type: "app_lockout", status: "pass", details: `Parental PIN unlocked: ${appName}` }); } catch (_) {}
          return;
        }
      }
    } catch (_) {}
    const expected = profile?.engineer_pin || DEFAULT_ENGINEER_PIN;
    if (pin === expected) {
      setUnlocked(true);
      setError(false);
      sessionStorage.setItem("cs_parental_unlocked", "1");
      try { await base44.entities.TelemetryReport.create({ report_type: "app_lockout", status: "pass", details: `Engineer PIN unlocked: ${appName}` }); } catch (_) {}
    } else {
      setError(true);
      const n = attempts + 1;
      setAttempts(n);
      try { await base44.entities.TelemetryReport.create({ report_type: "app_lockout", status: "fail", details: `Wrong PIN attempt ${n} for: ${appName}` }); } catch (_) {}
      // Po 3 błędnych próbach powiadom rodzica i zrób zdjęcie + wideo.
      if (n >= WRONG_PIN_THRESHOLD && !parentAlerted) {
        await alertParent();
      }
    }
  };

  return (
    <div className="min-h-[100dvh] bg-gradient-to-br from-slate-950 via-slate-900 to-slate-950 text-slate-100 flex items-center justify-center p-6">
      <div className="max-w-md w-full text-center space-y-6">
        <div className="flex justify-center">
          <div className="w-20 h-20 rounded-3xl bg-gradient-to-br from-cyan-400 to-blue-600 flex items-center justify-center shadow-2xl shadow-cyan-500/30">
            {unlocked ? <Unlock className="w-10 h-10 text-white" /> : <ShieldCheck className="w-10 h-10 text-white" />}
          </div>
        </div>
        <div>
          <h1 className="text-xl font-black tracking-tight">CyberSentry <span className="text-cyan-400">Mobile Security</span></h1>
          <p className="text-xs max-lg:text-sm text-slate-500 mt-1">{appName}</p>
        </div>

        {!unlocked ? (
          <>
            <div className="rounded-2xl border border-slate-800 bg-slate-900/60 p-5 text-sm leading-relaxed text-slate-300">
              This Application provides Service to keep your business phone secured and protected. Access to Application is locked / authorised by your employer IT Administrator. Please contact your employer if you need access or enter the Engineer PIN code to unlock.
            </div>
            {parentAlerted && (
              <div className="rounded-2xl border border-red-500/40 bg-red-500/10 p-4 text-sm text-red-300 flex items-start gap-2">
                {alerting ? <Loader2 className="w-4 h-4 mt-0.5 shrink-0 animate-spin" /> : <Siren className="w-4 h-4 mt-0.5 shrink-0" />}
                <span><b>Rodzic powiadomiony.</b> Wykonano zdjęcie i krótkie wideo z przedniej kamery. Wpisz PIN, aby odblokować.</span>
              </div>
            )}
            {attempts > 0 && !parentAlerted && (
              <p className="text-xs text-amber-400 flex items-center justify-center gap-1"><AlertTriangle className="w-3.5 h-3.5" /> Błędne próby: {attempts}/{WRONG_PIN_THRESHOLD}</p>
            )}
            <div>
              <label className="text-xs max-lg:text-sm text-slate-400 block mb-1.5">Engineer PIN</label>
              <input
                type="password"
                value={pin}
                onChange={(e) => { setPin(e.target.value.replace(/\D/g, "")); setError(false); }}
                onKeyDown={(e) => e.key === "Enter" && tryUnlock()}
                maxLength={8}
                placeholder="••••••"
                className={`w-full bg-slate-950 border rounded-xl px-4 py-3 text-center text-lg font-mono tracking-widest focus:outline-none ${error ? "border-red-500" : "border-slate-700 focus:border-cyan-500"}`}
                autoFocus
              />
              {error && <p className="text-red-400 text-xs max-lg:text-sm mt-2 flex items-center justify-center gap-1"><AlertTriangle className="w-3.5 h-3.5" /> Nieprawidłowy kod inżynierski. Administrator IT został powiadomiony.</p>}
            </div>
            <button onClick={tryUnlock} className="w-full py-3 rounded-xl bg-cyan-500 hover:bg-cyan-400 text-slate-950 font-bold">Odblokuj doraźnie</button>
            <button onClick={handleSos} disabled={sosBusy} className="w-full py-3 rounded-xl bg-red-500 hover:bg-red-400 text-white font-bold flex items-center justify-center gap-2 disabled:opacity-60">
              {sosBusy ? <Loader2 className="w-5 h-5 animate-spin" /> : <Siren className="w-5 h-5" />} SOS — powiadom rodzica
            </button>
            <button onClick={() => navigate("/dashboard")} className="text-xs max-lg:text-sm text-slate-500 hover:text-slate-300">← Wróć do panelu</button>
          </>
        ) : (
          <>
            <div className="rounded-2xl border border-emerald-500/40 bg-emerald-500/10 p-5 text-sm text-emerald-300">
              Dostęp przyznany. Aplikacja <b>{appName}</b> została odblokowana doraźnie. Raport wysłany do administratora IT.
            </div>
            <button onClick={() => navigate("/dashboard")} className="w-full py-3 rounded-xl bg-cyan-500 hover:bg-cyan-400 text-slate-950 font-bold">Kontynuuj</button>
          </>
        )}
      </div>
    </div>
  );
}