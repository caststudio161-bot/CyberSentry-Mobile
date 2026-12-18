import React from "react";
import { PhoneIncoming, Phone, PhoneOff } from "lucide-react";

export default function IncomingCallOverlay({ activeCallInfo, activeNumber, onAnswer, onReject }) {
  if (!activeCallInfo) return null;
  return (
    <div className="fixed inset-0 z-50 bg-black/80 backdrop-blur-md flex items-center justify-center p-4" style={{ paddingTop: "max(env(safe-area-inset-top), 1rem)", paddingBottom: "max(env(safe-area-inset-bottom), 1rem)" }}>
      <div className="bg-slate-900 border-2 border-emerald-500 rounded-3xl p-6 max-w-sm w-full text-center space-y-6 shadow-2xl shadow-emerald-950 animate-bounce">
        <div className="w-20 h-20 mx-auto rounded-full bg-emerald-500/20 border-2 border-emerald-400 flex items-center justify-center text-emerald-400">
          <PhoneIncoming className="w-10 h-10 animate-pulse" />
        </div>
        <div>
          <span className="text-xs uppercase font-mono text-emerald-400 font-bold tracking-widest block mb-1">Połączenie Przychodzące</span>
          <h3 className="text-2xl font-black text-white">{activeCallInfo.name}</h3>
          <p className="text-sm font-mono text-slate-300 mt-1">{activeCallInfo.number}</p>
          <p className="text-xs text-slate-400 mt-2">Dzwoni na: <b className="text-cyan-400">{activeNumber?.phone_number}</b></p>
        </div>
        <div className="flex justify-center gap-4">
          <button
            onClick={onReject}
            className="flex-1 py-3.5 rounded-2xl bg-red-600 hover:bg-red-500 text-white font-bold flex items-center justify-center gap-2 shadow-lg shadow-red-600/30 transition"
          >
            <PhoneOff className="w-5 h-5" />
            <span>Odrzuć</span>
          </button>
          <button
            onClick={onAnswer}
            className="flex-1 py-3.5 rounded-2xl bg-emerald-500 hover:bg-emerald-400 text-slate-950 font-black flex items-center justify-center gap-2 shadow-lg shadow-emerald-500/30 transition"
          >
            <Phone className="w-5 h-5" />
            <span>Odbierz</span>
          </button>
        </div>
      </div>
    </div>
  );
}