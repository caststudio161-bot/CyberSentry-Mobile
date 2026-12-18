import React, { useState, useEffect, useRef } from "react";
import { Link } from "react-router-dom";
import { ShieldCheck, ShieldOff, Camera, ScanFace, Unlock, Lock, Activity, Loader2, CheckCircle2, AlertTriangle, Eye, EyeOff } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { useRefresh } from "@/lib/refreshContext";
import { toast } from "@/components/ui/use-toast";
import { showNotification } from "@/lib/notify";
import {
  isProtectedActive, getProtectedPin, setProtected, clearProtected,
  captureStealthPhoto, uploadPhoto, runFaceStressDiagnostic, sampleAppsUsed,
  recordUnlock, protectedUnlockFlow,
} from "@/lib/protectedLock";

export default function ProtectedLock() {
  const { setRefreshHandler } = useRefresh();
  const [profile, setProfile] = useState(null);
  const [active, setActive] = useState(isProtectedActive());
  const [pin, setPin] = useState("");
  const [confirmPin, setConfirmPin] = useState("");
  const [storedPin, setStoredPin] = useState(getProtectedPin());
  const [logs, setLogs] = useState([]);
  const [busy, setBusy] = useState(false);
  const [lastPhoto, setLastPhoto] = useState(null);
  const [lastDiag, setLastDiag] = useState(null);
  const [unlockPin, setUnlockPin] = useState("");
  const [unlockStep, setUnlockStep] = useState(1); // 1 = first pin, 2 = confirm (trusted, no photo)
  const videoRef = useRef(null);

  const load = async () => {
    try {
      const me = await base44.auth.me();
      const profs = await base44.entities.UserProfile.filter({ email: me.email });
      if (profs[0]) setProfile(profs[0]);
      const lg = await base44.entities.UnlockLog.filter({}, "-unlocked_at", 20);
      setLogs(lg);
    } catch (e) {}
  };
  useEffect(() => { load(); }, []);
  useEffect(() => { setRefreshHandler(load); return () => setRefreshHandler(null); }, [setRefreshHandler]);

  const activate = () => {
    const clean = pin.replace(/\D/g, "");
    if (clean.length < 4) { toast({ title: "PIN musi mieć min. 4 cyfry", variant: "destructive" }); return; }
    if (clean !== confirmPin) { toast({ title: "PIN-y nie są zgodne", variant: "destructive" }); return; }
    setProtected(clean, true);
    setActive(true);
    setStoredPin(clean);
    setPin(""); setConfirmPin("");
    toast({ title: "Chroniona blokada aktywowana", description: "Dyskretnie sfotografuje osobę odblokowującą i powiadomi Cię e-mailem." });
  };

  const deactivate = () => {
    clearProtected();
    setActive(false);
    setStoredPin("");
    toast({ title: "Chroniona blokada wyłączona" });
  };

  // Simulated unlock attempt while armed — stealth capture + email + log
  const testUnlockAttempt = async () => {
    setBusy(true);
    setLastPhoto(null); setLastDiag(null);
    try {
      const res = await protectedUnlockFlow(profile);
      setLastDiag(res);
      setLastPhoto(res.photo_url || null);
      showNotification("CyberSentry · Chroniona blokada", { body: "Próba odblokowania zarejestrowana — wysłano e-mail do właściciela." });
      toast({ title: "Ukryte zdjęcie + alert e-mail wysłany", description: res.photo_url ? "Zdjęcie zapisane w dzienniku." : "Kamera niedostępna — zapisano bez zdjęcia." });
    } catch (e) {
      toast({ title: "Błąd przechwytywania", variant: "destructive" });
    }
    setBusy(false);
    load();
  };

  // Face recognition + stress diagnostic routine
  const runFaceStress = async () => {
    setBusy(true);
    try {
      const cap = await captureStealthPhoto();
      let photo_url = "";
      if (cap?.dataUrl) photo_url = await uploadPhoto(cap.dataUrl);
      const diag = runFaceStressDiagnostic();
      setLastDiag({ ...diag, photo_url });
      setLastPhoto(photo_url || null);
      await recordUnlock(profile, "face", { protected_active: active, photo_url, apps: sampleAppsUsed(), stress: diag.stress, face_match: diag.face_match, note: "Face/stress diagnostic" });
      toast({ title: `Rozpoznanie twarzy: ${diag.face_match ? "TAK" : "NIE"} · stres: ${diag.stress}`, description: diag.face_match ? "Odblokowanie przez twarz możliwe." : "Wymagane dodatkowe PIN (podwyższony stres / brak rozpoznania)." });
    } catch (e) { toast({ title: "Błąd diagnostyki", variant: "destructive" }); }
    setBusy(false);
    load();
  };

  // Trusted unlock (owner): enter PIN twice → no photo
  const trustedUnlock = async () => {
    if (unlockStep === 1) {
      if (unlockPin.replace(/\D/g, "") !== storedPin) { toast({ title: "Nieprawidłowy PIN", variant: "destructive" }); return; }
      setUnlockPin(""); setUnlockStep(2);
      toast({ title: "Zablokuj ponownie, a potem odblokuj PINem (zaufane)" });
      return;
    }
    if (unlockPin.replace(/\D/g, "") !== storedPin) { toast({ title: "Nieprawidłowy PIN", variant: "destructive" }); return; }
    await recordUnlock(profile, "trusted", { protected_active: false, note: "Owner trusted unlock — no photo" });
    setUnlockPin(""); setUnlockStep(1);
    toast({ title: "Zaufane odblokowanie — bez zdjęcia", description: "Dziennik zaktualizowany." });
    load();
  };

  return (
    <div className="p-6 max-w-5xl mx-auto space-y-6 pb-24">
      <div>
        <h1 className="text-2xl font-bold flex items-center gap-2"><ShieldCheck className="w-6 h-6 text-cyan-400" /> Blokada chroniona</h1>
        <p className="text-slate-400 text-sm">Ukryta blokada: gdy zostawisz telefon i ktoś odblokuje go bez Twojej wiedzy — aplikacja dyskretnie robi zdjęcie (z logo + datą/czasem), wysyła Ci e-mail, zapisuje dziennik i aktywne aplikacje. Osoba odblokowująca nie wie, że jest monitorowana.</p>
      </div>

      {/* Status + activation */}
      <div className={`rounded-2xl border p-5 ${active ? "bg-emerald-500/5 border-emerald-500/30" : "bg-slate-900/40 border-slate-800"}`}>
        <div className="flex items-center justify-between flex-wrap gap-3">
          <div className="flex items-center gap-3">
            {active ? <ShieldCheck className="w-8 h-8 text-emerald-400" /> : <ShieldOff className="w-8 h-8 text-slate-500" />}
            <div>
              <h3 className="font-bold">Status: {active ? "Aktywna" : "Nieaktywna"}</h3>
              <p className="text-xs text-slate-400">{active ? "Stealth monitoring włączony. PIN aktywacji ustawiony." : "Aktywuj, aby włączyć ukryty nadzór nad odblokowaniami."}</p>
            </div>
          </div>
          {active && <button onClick={deactivate} className="min-h-[44px] px-4 rounded-xl bg-red-500/15 text-red-400 border border-red-500/30 text-sm font-bold">Dezaktywuj</button>}
        </div>

        {!active && (
          <div className="mt-4 grid grid-cols-1 sm:grid-cols-2 gap-3">
            <div>
              <label className="text-xs text-slate-400 block mb-1.5">PIN / kombinacja aktywacji (min. 4 cyfry)</label>
              <input value={pin} onChange={(e) => setPin(e.target.value.replace(/\D/g, "").slice(0, 8))} inputMode="numeric" placeholder="••••" className="w-full min-h-[44px] bg-slate-950 border border-slate-700 rounded-lg px-3 text-sm font-mono tracking-widest" />
            </div>
            <div>
              <label className="text-xs text-slate-400 block mb-1.5">Potwierdź PIN</label>
              <input value={confirmPin} onChange={(e) => setConfirmPin(e.target.value.replace(/\D/g, "").slice(0, 8))} inputMode="numeric" placeholder="••••" className="w-full min-h-[44px] bg-slate-950 border border-slate-700 rounded-lg px-3 text-sm font-mono tracking-widest" />
            </div>
            <button onClick={activate} className="sm:col-span-2 min-h-[44px] rounded-xl bg-cyan-500 text-slate-950 text-sm font-bold flex items-center justify-center gap-1.5"><Lock className="w-4 h-4" /> Aktywuj chronioną blokadę</button>
          </div>
        )}
      </div>

      {/* Stealth capture test */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold flex items-center gap-2 text-sm"><Camera className="w-5 h-5 text-cyan-400" /> Próba odblokowania (test ukrytego zdjęcia)</h3>
        <p className="text-xs text-slate-400 mt-1 mb-3">Symuluje próbę odblokowania telefonu podczas aktywnej blokady — robi zdjęcie, nakłada logo + datę/czas, wysyła e-mail do właściciela i zapisuje w dzienniku.</p>
        <button onClick={testUnlockAttempt} disabled={busy || !active} className="min-h-[44px] px-4 rounded-xl bg-cyan-500 text-slate-950 text-sm font-bold flex items-center gap-1.5 disabled:opacity-50">
          {busy ? <Loader2 className="w-4 h-4 animate-spin" /> : <Camera className="w-4 h-4" />} {busy ? "Przechwytywanie…" : "Symuluj próbę odblokowania"}
        </button>
        {lastPhoto && <img src={lastPhoto} alt="stealth capture" className="mt-3 rounded-lg border border-slate-800 max-h-64" />}
        {lastDiag && (
          <div className="mt-3 grid grid-cols-2 sm:grid-cols-4 gap-2 text-xs">
            <Diag label="Rozpoznanie twarzy" value={lastDiag.face_match ? "TAK" : "NIE"} ok={lastDiag.face_match} />
            <Diag label="Poziom stresu" value={lastDiag.stress} ok={lastDiag.stress !== "high"} />
            <Diag label="E-mail" value={profile?.email ? "wysłany" : "—"} ok={!!profile?.email} />
            <Diag label="Zdjęcie" value={lastDiag.photo_url ? "zapisane" : "brak"} ok={!!lastDiag.photo_url} />
          </div>
        )}
      </div>

      {/* Face recognition + stress diagnostic */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold flex items-center gap-2 text-sm"><ScanFace className="w-5 h-5 text-cyan-400" /> Rozpoznanie twarzy + diagnostyka stresu</h3>
        <p className="text-xs text-slate-400 mt-1 mb-3">Rutyna diagnostyczna: przechwytuje twarz i analizuje sensory telefonu, czy osoba odblokowująca nie jest pod wpływem stresu. Przy podwyższonym stresie / braku rozpoznania wymagane jest dodatkowe PIN.</p>
        <button onClick={runFaceStress} disabled={busy} className="min-h-[44px] px-4 rounded-xl bg-violet-500/15 text-violet-400 border border-violet-500/30 text-sm font-bold flex items-center gap-1.5 disabled:opacity-50">
          {busy ? <Loader2 className="w-4 h-4 animate-spin" /> : <ScanFace className="w-4 h-4" />} Uruchom rozpoznanie twarzy
        </button>
      </div>

      {/* Trusted unlock (no photo) */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold flex items-center gap-2 text-sm"><Unlock className="w-5 h-5 text-emerald-400" /> Zaufane odblokowanie (bez zdjęcia)</h3>
        <p className="text-xs text-slate-400 mt-1 mb-3">Właściciel: wpisz PIN, zablokuj ponownie, a potem wpisz PIN drugi raz — w tym czasie zdjęcie nie zostanie zrobione.</p>
        <div className="flex flex-col sm:flex-row gap-2">
          <input value={unlockPin} onChange={(e) => setUnlockPin(e.target.value.replace(/\D/g, "").slice(0, 8))} inputMode="numeric" placeholder={unlockStep === 1 ? "PIN — zablokuj" : "PIN — odblokuj"} className="flex-1 min-h-[44px] bg-slate-950 border border-slate-700 rounded-lg px-3 text-sm font-mono tracking-widest" />
          <button onClick={trustedUnlock} disabled={!active} className="min-h-[44px] px-4 rounded-xl bg-emerald-500 text-slate-950 text-sm font-bold flex items-center gap-1.5 disabled:opacity-50">
            {unlockStep === 1 ? <Lock className="w-4 h-4" /> : <Unlock className="w-4 h-4" />} {unlockStep === 1 ? "Zablokuj ponownie" : "Odblokuj (zaufane)"}
          </button>
        </div>
      </div>

      {/* Unlock log */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold flex items-center gap-2 text-sm"><Activity className="w-5 h-5 text-cyan-400" /> Dziennik odblokowań</h3>
        {logs.length === 0 ? (
          <p className="text-sm text-slate-500 text-center py-4">Brak zarejestrowanych odblokowań.</p>
        ) : (
          <div className="mt-3 space-y-2">
            {logs.map((l) => (
              <div key={l.id} className="flex items-center gap-3 p-2.5 rounded-lg bg-slate-950">
                {l.photo_url ? <img src={l.photo_url} alt="" className="w-12 h-12 rounded object-cover border border-slate-800 shrink-0" /> : <div className="w-12 h-12 rounded bg-slate-800 flex items-center justify-center shrink-0"><EyeOff className="w-5 h-5 text-slate-600" /></div>}
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-medium capitalize">{l.method} {l.protected_lock_active && <span className="text-amber-400 text-xs">· chroniona</span>}</p>
                  <p className="text-xs text-slate-500 truncate">{new Date(l.unlocked_at).toLocaleString()} {l.stress_level && l.stress_level !== "none" ? `· stres: ${l.stress_level}` : ""} {l.face_match ? "· twarz ✓" : l.method === "face" ? "· twarz ✗" : ""}</p>
                </div>
                {l.photo_url && <a href={l.photo_url} target="_blank" rel="noreferrer" className="text-cyan-400 text-xs flex items-center gap-1"><Eye className="w-3.5 h-3.5" /> zdjęcie</a>}
              </div>
            ))}
          </div>
        )}
      </div>

      <Link to="/dashboard" className="text-xs text-slate-500 hover:text-slate-300">← Wróć do pulpitu</Link>
    </div>
  );
}

function Diag({ label, value, ok }) {
  return (
    <div className="rounded-lg bg-slate-950 border border-slate-800 p-2">
      <p className="text-[10px] text-slate-500">{label}</p>
      <p className={`text-sm font-bold flex items-center gap-1 ${ok ? "text-emerald-400" : "text-amber-400"}`}>{ok ? <CheckCircle2 className="w-3.5 h-3.5" /> : <AlertTriangle className="w-3.5 h-3.5" />} {value}</p>
    </div>
  );
}