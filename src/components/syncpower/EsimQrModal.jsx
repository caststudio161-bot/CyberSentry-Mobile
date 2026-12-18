import React from "react";
import { QrCode, Copy } from "lucide-react";
import { audioSynth } from "@/lib/audioSynth";

export default function EsimQrModal({ number, onClose }) {
  if (!number) return null;
  const lpa = `LPA:1$smdp.syncpower.net$AC-${(number.iccid || "").slice(0, 10)}`;

  return (
    <div className="fixed inset-0 z-50 bg-black/80 backdrop-blur-md flex items-center justify-center p-4" style={{ paddingTop: "max(env(safe-area-inset-top), 1rem)", paddingBottom: "max(env(safe-area-inset-bottom), 1rem)" }}>
      <div className="bg-slate-900 border border-slate-700 rounded-3xl p-6 max-w-md w-full space-y-5">
        <div className="flex items-center justify-between pb-3 border-b border-slate-800">
          <div className="flex items-center gap-2"><QrCode className="w-5 h-5 text-indigo-400" /><span className="font-bold text-white text-sm">eSIM — {number.phone_number}</span></div>
          <button onClick={onClose} aria-label="Close" className="min-w-[44px] min-h-[44px] flex items-center justify-center text-slate-400 hover:text-white">✕</button>
        </div>
        <div className="text-center space-y-3">
          <div className="w-40 h-40 bg-white p-2.5 rounded-2xl mx-auto">
            <div className="grid grid-cols-6 gap-1 w-full h-full">
              {Array.from({ length: 36 }).map((_, i) => (
                <div key={i} className={`rounded-sm ${i % 2 === 0 || i === 3 || i === 7 || i === 14 || i === 22 || i === 29 ? "bg-black" : "bg-slate-200"}`} />
              ))}
            </div>
          </div>
          <p className="text-xs max-lg:text-sm text-slate-300">Otwórz <b>Ustawienia → Sieć komórkowa → Dodaj plan (eSIM)</b> i zeskanuj kod.</p>
        </div>
        <div className="p-3 rounded-xl bg-slate-950 border border-slate-800 text-xs font-mono space-y-1">
          <span className="text-[11px] max-lg:text-sm text-slate-500 block">Ciąg LPA:</span>
          <div className="text-cyan-300 break-all select-all">{lpa}</div>
        </div>
        <button
          onClick={() => { try { const tA = document.createElement("textarea"); tA.value = lpa; document.body.appendChild(tA); tA.select(); document.execCommand("copy"); document.body.removeChild(tA); audioSynth.playTone(850, "sine", 0.1); } catch (e) {} }}
          className="w-full py-2.5 min-h-[44px] rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white font-bold text-sm flex items-center justify-center gap-1.5"
        >
          <Copy className="w-4 h-4" /> Kopiuj LPA
        </button>
      </div>
    </div>
  );
}