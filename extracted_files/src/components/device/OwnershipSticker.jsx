import React from "react";
import { Shield, Lock, Fingerprint } from "lucide-react";

// Ownership sticker — shown on company devices. Displays the property notice
// and the tamper-evident seal number (numer plomby zabezpieczającej).
export default function OwnershipSticker({ device, profile }) {
  if (!device?.is_company_device) return null;
  const company = device.company_name || profile?.company_name || "—";
  const seal = device.seal_number || "—";
  return (
    <div className="rounded-2xl border-2 border-cyan-500/40 bg-gradient-to-br from-cyan-500/5 to-slate-950 p-5">
      <div className="flex items-center gap-2 mb-3">
        <div className="w-9 h-9 rounded-lg bg-cyan-500/20 flex items-center justify-center">
          <Shield className="w-5 h-5 text-cyan-400" />
        </div>
        <div>
          <h3 className="font-bold text-sm">Naklejka właśności urządzenia</h3>
          <p className="text-xs text-slate-500">Wyświetlana na ekranie telefonu pracownika</p>
        </div>
      </div>

      {/* Sticker visual */}
      <div className="rounded-xl border-2 border-dashed border-cyan-500/50 bg-slate-950 p-4 text-center">
        <p className="text-[11px] uppercase tracking-wider text-cyan-400 font-bold">This Device is Property of</p>
        <p className="text-base font-bold text-white mt-1">{company}</p>
        <p className="text-[11px] text-slate-400 mt-1">Protected by CyberSentry</p>
        <p className="text-[10px] text-slate-500">(SyncPower Dev&IT Solutions)</p>
      </div>

      <div className="grid grid-cols-2 gap-3 mt-3">
        <div className="p-2.5 rounded-lg bg-slate-900/60">
          <p className="text-xs text-slate-500 flex items-center gap-1.5"><Lock className="w-3 h-3" /> Numer plomby</p>
          <p className="text-xs font-mono text-cyan-400 mt-1 break-all">{seal}</p>
        </div>
        <div className="p-2.5 rounded-lg bg-slate-900/60">
          <p className="text-xs text-slate-500 flex items-center gap-1.5"><Fingerprint className="w-3 h-3" /> Device UID</p>
          <p className="text-xs font-mono text-slate-300 mt-1 break-all">{device.device_uid || "—"}</p>
        </div>
      </div>

      <p className="text-[11px] text-amber-400/80 mt-3 flex items-start gap-1.5">
        <Shield className="w-3 h-3 mt-0.5 shrink-0" />
        Małe litery / naklejka nie zabezpieczają zawartości telefonu — dane chroni CyberSentry (certyfikat + skrypt właściciela ograniczający dostęp, np. developer mode).
      </p>
    </div>
  );
}