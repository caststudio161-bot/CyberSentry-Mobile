import React, { useState } from "react";
import { Bell } from "lucide-react";

const PRESETS = [
  { type: "reminder", label: "Przypomnienie", message: "Wracaj do domu na czas!" },
  { type: "bedtime", label: "Pora spać", message: "Zrób przerwę od ekranu — pora spać." },
  { type: "custom", label: "Własny", message: "" },
];

export default function PushOverlayModal({ open, member, onClose, onSend }) {
  const [preset, setPreset] = useState(0);
  const [message, setMessage] = useState(PRESETS[0].message);
  if (!open || !member) return null;

  const choose = (i) => { setPreset(i); setMessage(PRESETS[i].message); };
  const send = () => { if (!message.trim()) return; onSend(member, message.trim(), PRESETS[preset].type); };

  return (
    <div className="fixed inset-0 z-50 bg-black/80 backdrop-blur-md flex items-center justify-center p-4" style={{ paddingTop: "max(env(safe-area-inset-top), 1rem)", paddingBottom: "max(env(safe-area-inset-bottom), 1rem)" }}>
      <div className="bg-slate-900 border border-cyan-500/30 rounded-2xl p-6 max-w-md w-full space-y-4">
        <div className="flex items-center gap-2">
          <Bell className="w-5 h-5 text-cyan-400" />
          <h3 className="font-bold text-white">Komunikat do: {member.name}</h3>
        </div>
        <div className="flex flex-wrap gap-2">
          {PRESETS.map((p, i) => (
            <button key={i} onClick={() => choose(i)} className={`px-3 py-1.5 rounded-full text-xs max-lg:text-sm border transition ${preset === i ? "bg-cyan-500/20 text-cyan-300 border-cyan-500/40" : "bg-slate-800 text-slate-400 border-slate-700"}`}>{p.label}</button>
          ))}
        </div>
        <textarea rows={3} value={message} onChange={(e) => setMessage(e.target.value)} placeholder="Treść komunikatu na ekran dziecka..." className="w-full bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm resize-none focus:border-cyan-500 focus:outline-none" />
        <div className="flex gap-3">
          <button onClick={onClose} className="flex-1 py-2.5 rounded-xl border border-slate-700 text-slate-400 text-sm">Anuluj</button>
          <button onClick={send} className="flex-1 py-2.5 rounded-xl bg-cyan-500 hover:bg-cyan-400 text-slate-950 font-bold text-sm">Wyślij</button>
        </div>
      </div>
    </div>
  );
}