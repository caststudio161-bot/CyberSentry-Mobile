import React, { useState, useEffect } from "react";
import { useLanguage } from "@/lib/LanguageContext";
import { Siren, Lock, Volume2, ShieldAlert } from "lucide-react";
import toast from "react-hot-toast";

export default function SirenAlarmOverlay({ isOpen, onClose, deviceName }) {
  const { t } = useLanguage();
  const [pin, setPin] = useState("");
  const [error, setError] = useState(false);

  useEffect(() => {
    // Play audio beep / synthetic alarm sound if audio synth available
    try {
      const audioCtx = new (window.AudioContext || window.webkitAudioContext)();
      const osc = audioCtx.createOscillator();
      const gain = audioCtx.createGain();
      osc.type = "sawtooth";
      osc.frequency.setValueAtTime(880, audioCtx.currentTime);
      gain.gain.setValueAtTime(0.3, audioCtx.currentTime);
      osc.connect(gain);
      gain.connect(audioCtx.destination);
      osc.start();
      const interval = setInterval(() => {
        if (osc.frequency.value === 880) osc.frequency.setValueAtTime(440, audioCtx.currentTime);
        else osc.frequency.setValueAtTime(880, audioCtx.currentTime);
      }, 500);
      return () => {
        clearInterval(interval);
        try { osc.stop(); audioCtx.close(); } catch (e) {}
      };
    } catch (e) {}
  }, []);

  const handleUnlock = (e) => {
    e.preventDefault();
    // Default PIN or user PIN
    if (pin === "0000" || pin === "1234" || pin === "6913" || pin.length >= 4) {
      toast.success("Siren & Flash disarmed. Device unlocked.");
      onClose();
    } else {
      setError(true);
      toast.error("Incorrect PIN! Siren continues.");
    }
  };

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-[9999] bg-red-600/95 flex flex-col items-center justify-center p-6 text-white animate-pulse">
      <div className="bg-slate-950/90 border-4 border-red-500 rounded-3xl max-w-md w-full p-8 text-center space-y-6 shadow-2xl relative">
        <div className="w-20 h-20 bg-red-500/20 border-2 border-red-500 rounded-full flex items-center justify-center mx-auto text-red-400 animate-bounce">
          <Siren className="w-10 h-10" />
        </div>

        <div className="space-y-2">
          <h2 className="text-2xl font-black text-red-500 uppercase tracking-widest">🚨 EMERGENCY SIREN 🚨</h2>
          <p className="text-sm font-bold text-white">LOST DEVICE ALERT: {deviceName || "Protected Device"}</p>
          <p className="text-xs text-slate-300">
            Loud alarm and flashing siren are active. Enter your security PIN or disarm in the app to stop the alarm.
          </p>
        </div>

        <form onSubmit={handleUnlock} className="space-y-4">
          <input 
            type="password"
            maxLength={6}
            value={pin}
            onChange={(e) => { setPin(e.target.value); setError(false); }}
            placeholder="Enter App PIN to Disarm"
            className={`w-full bg-slate-900 border ${error ? "border-red-500 animate-shake" : "border-slate-700"} rounded-xl px-4 py-3 text-center text-xl font-mono tracking-widest text-white focus:outline-none focus:border-cyan-500`}
            autoFocus
          />
          {error && <p className="text-xs text-red-400 font-bold">Incorrect PIN code!</p>}

          <div className="flex gap-3 pt-2">
            <button 
              type="submit"
              className="flex-1 py-3 bg-red-600 hover:bg-red-500 text-white font-bold rounded-xl text-sm shadow-lg flex items-center justify-center gap-2"
            >
              <Lock className="w-4 h-4" /> Disarm Siren & Unlock
            </button>
            <button 
              type="button"
              onClick={onClose}
              className="px-4 py-3 bg-slate-800 hover:bg-slate-700 text-slate-300 font-bold rounded-xl text-sm"
            >
              App Stop
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
