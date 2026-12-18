import React, { useState, useEffect, useRef } from "react";
import { Smartphone, ScanLine, Plus, Loader2, Copy, CameraOff, Info, Trash2, RefreshCw } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { useLanguage } from "@/lib/LanguageContext";
import { toast } from "@/components/ui/use-toast";
import { audioSynth } from "@/lib/audioSynth";

// Parse an eSIM activation code. Accepts full LPA format
// "LPA:1$smdp$matchid" or a bare "smdp$matchid".
function parseLPA(raw) {
  const s = (raw || "").trim();
  if (!s) return null;
  let body = s.startsWith("LPA:") ? s.slice(4) : s;
  let parts = body.split("$").filter(Boolean);
  if (parts[0] === "1") parts = parts.slice(1); // drop LPA version prefix
  if (parts.length < 2 || !parts[0] || !parts[1]) return null;
  const smdp = parts[0], matchid = parts[1];
  return { smdp, matchid, full: `LPA:1$${smdp}$${matchid}` };
}

export default function EsimReader({ profile }) {
  const { t } = useLanguage();
  const [code, setCode] = useState("");
  const [scanning, setScanning] = useState(false);
  const [scanSupported, setScanSupported] = useState(true);
  const [busy, setBusy] = useState(false);
  const [imported, setImported] = useState([]);
  const videoRef = useRef(null);
  const streamRef = useRef(null);
  const rafRef = useRef(null);

  const loadImported = async () => {
    if (!profile?.id) return;
    try {
      const nums = await base44.entities.PhoneNumber.filter({ profile_id: profile.id });
      setImported(nums.filter((n) => n.activation_code || n.label === "Imported eSIM"));
    } catch (e) {}
  };
  useEffect(() => { loadImported(); }, [profile]);
  useEffect(() => {
    setScanSupported(typeof window !== "undefined" && "BarcodeDetector" in window);
    return () => stopCamera();
  }, []);

  const stopCamera = () => {
    if (rafRef.current) cancelAnimationFrame(rafRef.current);
    rafRef.current = null;
    if (streamRef.current) { streamRef.current.getTracks().forEach((tr) => tr.stop()); streamRef.current = null; }
    if (videoRef.current) videoRef.current.srcObject = null;
    setScanning(false);
  };

  const scanQr = async () => {
    if (!scanSupported) { toast({ title: t("esimQrUnsupported"), variant: "destructive" }); return; }
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: "environment" } });
      streamRef.current = stream;
      setScanning(true);
      // wait for next tick so the video element is mounted
      await new Promise((r) => setTimeout(r, 50));
      if (videoRef.current) {
        videoRef.current.srcObject = stream;
        await videoRef.current.play().catch(() => {});
      }
      const detector = new window.BarcodeDetector({ formats: ["qr_code"] });
      const tick = async () => {
        if (!scanning && !streamRef.current) return;
        try {
          const codes = await detector.detect(videoRef.current);
          if (codes && codes.length) {
            const val = codes[0].rawValue || "";
            stopCamera();
            setCode(val);
            toast({ title: "QR", description: val.slice(0, 60) });
            return;
          }
        } catch (e) { /* frame not ready */ }
        if (streamRef.current) rafRef.current = requestAnimationFrame(tick);
      };
      tick();
    } catch (e) {
      setScanning(false);
      toast({ title: t("esimNoCamera"), variant: "destructive" });
    }
  };

  const addEsim = async () => {
    const parsed = parseLPA(code);
    if (!parsed) { toast({ title: t("esimInvalidCode"), variant: "destructive" }); return; }
    if (!profile?.id) return;
    setBusy(true);
    try {
      const slot = `eSIM-${parsed.matchid.slice(-6)}`;
      await base44.entities.PhoneNumber.create({
        profile_id: profile.id,
        phone_number: parsed.matchid,
        label: "Imported eSIM",
        type: "standard",
        esim_slot: slot,
        iccid: parsed.matchid,
        carrier: "SyncPower Mobile",
        line_role: "primary",
        is_active: false,
        activation_code: parsed.full,
      });
      audioSynth.playTone(950, "sine", 0.15);
      toast({ title: t("esimAdded"), description: slot });
      setCode("");
      loadImported();
    } catch (e) {
      toast({ title: t("esimInvalidCode"), variant: "destructive" });
    }
    setBusy(false);
  };

  const removeEsim = async (n) => {
    try { await base44.entities.PhoneNumber.delete(n.id); loadImported(); } catch (e) {}
  };
  const copy = (v) => { try { navigator.clipboard?.writeText(v); audioSynth.playTone(850, "sine", 0.08); toast({ title: t("esimCopy") }); } catch (e) {} };
  const syncEsim = async () => { await loadImported(); audioSynth.playTone(850, "sine", 0.08); toast({ title: t("esimSynced") }); };

  return (
    <div className="rounded-xl bg-slate-900/40 border border-cyan-500/20 p-4 space-y-4">
      <div className="flex items-start justify-between gap-2">
        <div>
          <h4 className="font-semibold mb-1 flex items-center gap-2 text-sm"><Smartphone className="w-4 h-4 text-cyan-400" /> {t("esimReader")}</h4>
          <p className="text-xs text-slate-500">{t("esimReaderDesc")}</p>
        </div>
        <button onClick={syncEsim} className="min-h-[40px] px-2.5 rounded-lg border border-cyan-500/30 text-cyan-400 text-xs font-bold flex items-center gap-1.5"><RefreshCw className="w-3.5 h-3.5" /> {t("esimSync")}</button>
      </div>

      <div className="flex flex-col sm:flex-row gap-2">
        <input value={code} onChange={(e) => setCode(e.target.value)} placeholder={t("esimActivationPlaceholder")} className="flex-1 min-h-[44px] bg-slate-950 border border-slate-700 rounded-lg px-3 text-sm font-mono text-slate-200 focus:border-cyan-500 focus:outline-none" />
        <button onClick={addEsim} disabled={busy || !code.trim()} className="min-h-[44px] px-4 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold flex items-center gap-1.5 disabled:opacity-50"><Plus className="w-4 h-4" /> {t("esimAdd")}</button>
        <button onClick={scanning ? stopCamera : scanQr} className="min-h-[44px] px-4 rounded-lg border border-cyan-500/30 text-cyan-400 text-sm font-bold flex items-center gap-1.5">{scanning ? <CameraOff className="w-4 h-4" /> : <ScanLine className="w-4 h-4" />} {scanning ? t("esimStop") : t("esimScanQr")}</button>
      </div>

      {scanning && (
        <div className="relative rounded-xl overflow-hidden bg-slate-950 border border-slate-800 aspect-video">
          <video ref={videoRef} className="w-full h-full object-cover" muted playsInline />
          <div className="absolute inset-0 flex items-center justify-center pointer-events-none">
            <div className="w-48 h-48 border-2 border-cyan-400/70 rounded-xl" />
          </div>
          <div className="absolute bottom-2 left-0 right-0 text-center text-xs text-cyan-400 flex items-center justify-center gap-1.5"><Loader2 className="w-3.5 h-3.5 animate-spin" /> {t("esimScanning")}</div>
        </div>
      )}
      {!scanSupported && <p className="text-xs text-amber-400 flex items-center gap-1.5"><Info className="w-3.5 h-3.5" /> {t("esimQrUnsupported")}</p>}

      {/* Imported eSIMs */}
      <div>
        <p className="text-xs text-slate-500 uppercase tracking-wide mb-2">{t("esimActiveNumbers")}</p>
        {imported.length === 0 ? (
          <p className="text-sm text-slate-500 py-2">{t("esimNoImported")}</p>
        ) : (
          <div className="space-y-2">
            {imported.map((n) => (
              <div key={n.id} className="rounded-lg bg-slate-950 border border-slate-800 p-3">
                <div className="flex items-center justify-between">
                  <span className="font-mono text-sm text-cyan-400">{n.esim_slot || n.label}</span>
                  <button onClick={() => removeEsim(n)} className="text-slate-500 hover:text-red-400"><Trash2 className="w-3.5 h-3.5" /></button>
                </div>
                <p className="text-xs text-slate-500 mt-1">ICCID / Match ID: <span className="font-mono text-slate-300">{n.iccid || "—"}</span></p>
                <div className="flex items-center gap-2 mt-2">
                  <span className="text-xs text-slate-500">LPA</span>
                  <code className="text-[11px] font-mono text-slate-300 truncate flex-1">{n.activation_code}</code>
                  <button onClick={() => copy(n.activation_code)} className="text-slate-500 hover:text-cyan-400"><Copy className="w-3.5 h-3.5" /></button>
                </div>
                <p className="text-[11px] text-slate-500 mt-2 flex items-start gap-1.5"><Info className="w-3 h-3 mt-0.5 shrink-0" /> {t("esimInstructions")}</p>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}