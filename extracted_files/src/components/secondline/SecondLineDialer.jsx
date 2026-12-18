import React, { useState, useEffect } from "react";
import { Phone, PhoneOff, PhoneIncoming, PhoneOutgoing, Trash2 } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { audioSynth } from "@/lib/audioSynth";

export default function SecondLineDialer({ profile, secondNumber, balance, setBalance, dialInput, setDialInput }) {
  const [callState, setCallState] = useState("idle");
  const [callInfo, setCallInfo] = useState(null);
  const [duration, setDuration] = useState(0);
  const [history, setHistory] = useState([]);

  const loadHistory = async () => {
    try {
      const calls = await base44.entities.CallLog.filter({ profile_id: profile.id, phone_number: secondNumber.phone_number }, "-created_date", 30);
      setHistory(calls);
    } catch (e) {}
  };

  useEffect(() => { loadHistory(); }, [profile.id, secondNumber.phone_number]);

  useEffect(() => {
    if (callState === "in_call") {
      const t = setInterval(() => setDuration((d) => d + 1), 1000);
      return () => clearInterval(t);
    }
    setDuration(0);
  }, [callState]);

  const dial = () => {
    if (!dialInput?.trim()) return;
    if ((profile.mobile_credits || 0) <= 0) {
      audioSynth.playTone(250, "sawtooth", 0.2);
      return;
    }
    audioSynth.startRingback();
    setCallInfo({ number: dialInput, outgoing: true });
    setCallState("calling");
    setTimeout(() => {
      setCallState("in_call");
      audioSynth.stopRingback();
      audioSynth.playTone(750, "sine", 0.1);
    }, 2500);
  };

  const hangup = async () => {
    audioSynth.stopRingback();
    audioSynth.playTone(350, "sawtooth", 0.2);
    if (callInfo && profile) {
      const entry = {
        profile_id: profile.id,
        phone_number: secondNumber.phone_number,
        contact_name: callInfo.number,
        call_type: callInfo.outgoing ? "outgoing" : "incoming",
        call_time: new Date().toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" }),
        duration: `${Math.floor(duration / 60)}:${String(duration % 60).padStart(2, "0")}`,
      };
      try {
        await base44.entities.CallLog.create(entry);
        if (callInfo.outgoing && duration > 0) {
          const used = Math.max(1, Math.ceil(duration / 60));
          const newBal = Math.max(0, (profile.mobile_credits || 0) - used);
          await base44.entities.UserProfile.update(profile.id, { mobile_credits: newBal });
          await base44.entities.WalletTransaction.create({ profile_id: profile.id, type: "call", amount: -used, balance_after: newBal, description: `Second line call ${entry.duration}`, reference: "SECOND_LINE_CALL" });
          setBalance(newBal);
        }
        await loadHistory();
      } catch (e) {}
    }
    setCallState("idle");
    setCallInfo(null);
  };

  const keys = ["1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "0", "#"];

  return (
    <div className="space-y-4">
      <div className="rounded-2xl bg-slate-950/80 border border-slate-800 p-4 space-y-3">
        <div className="p-3 rounded-xl bg-slate-900 border border-slate-800 flex items-center justify-between">
          <input value={dialInput} onChange={(e) => setDialInput(e.target.value)} placeholder="Wpisz numer…" className="bg-transparent text-lg font-mono text-white tracking-wider w-full focus:outline-none" />
          {dialInput && (
            <button onClick={() => setDialInput((p) => p.slice(0, -1))} aria-label="Usuń" className="min-w-[44px] min-h-[44px] flex items-center justify-center text-slate-400 hover:text-white">
              <Trash2 className="w-4 h-4" />
            </button>
          )}
        </div>
        <div className="grid grid-cols-3 gap-2">
          {keys.map((k) => (
            <button key={k} onClick={() => { audioSynth.playDtmf(k); setDialInput((p) => p + k); }} className="py-3.5 rounded-xl bg-slate-900 hover:bg-slate-800 border border-slate-800 text-lg font-bold font-mono text-white active:scale-95">
              {k}
            </button>
          ))}
        </div>
        <button onClick={dial} className="w-full py-3.5 rounded-2xl bg-gradient-to-r from-emerald-500 to-teal-600 hover:from-emerald-400 text-slate-950 font-black text-sm flex items-center justify-center gap-2">
          <Phone className="w-4 h-4" /> Zadzwoń z drugiego numeru
        </button>
      </div>

      <div className="rounded-2xl bg-slate-950/80 border border-slate-800 p-4">
        <h4 className="text-xs font-bold text-white uppercase tracking-wider mb-2">Historia połączeń (druga linia)</h4>
        {history.length === 0 ? (
          <p className="text-xs text-slate-500 text-center py-4">Brak połączeń na drugim numerze.</p>
        ) : (
          <div className="space-y-2 max-h-60 overflow-y-auto">
            {history.map((c) => (
              <div key={c.id} className="flex items-center justify-between p-2 rounded-lg bg-slate-900 border border-slate-800 text-xs">
                <div className="flex items-center gap-2">
                  {c.call_type === "incoming" ? <PhoneIncoming className="w-3.5 h-3.5 text-emerald-400" /> : <PhoneOutgoing className="w-3.5 h-3.5 text-cyan-400" />}
                  <div>
                    <p className="text-white">{c.contact_name || c.phone_number}</p>
                    <p className="text-slate-500 font-mono">{c.call_time} · {c.duration}</p>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {(callState === "calling" || callState === "in_call") && callInfo && (
        <div className="fixed inset-0 z-50 bg-slate-950/90 backdrop-blur-md flex items-center justify-center p-4">
          <div className="bg-slate-900 border border-slate-700 rounded-3xl p-6 max-w-sm w-full text-center space-y-4">
            <div className="w-16 h-16 mx-auto rounded-full bg-cyan-500/20 border-2 border-cyan-400 flex items-center justify-center text-cyan-400">
              <Phone className={`w-8 h-8 ${callState === "calling" ? "animate-pulse" : ""}`} />
            </div>
            <div>
              <span className="text-xs uppercase font-mono text-cyan-400 font-bold block mb-1">{callState === "calling" ? "Sygnał wywołania (SIP 180)…" : "Połączenie aktywne"}</span>
              <h3 className="text-xl font-bold text-white">{callInfo.number}</h3>
              <p className="text-sm font-mono text-slate-400">{secondNumber.phone_number}</p>
              <p className="text-base font-mono font-bold text-emerald-400 mt-2">{callState === "calling" ? "--:--" : `${Math.floor(duration / 60)}:${String(duration % 60).padStart(2, "0")}`}</p>
            </div>
            <button onClick={hangup} className="w-full py-3.5 rounded-2xl bg-red-600 hover:bg-red-500 text-white font-bold flex items-center justify-center gap-2">
              <PhoneOff className="w-5 h-5" /> Zakończ
            </button>
          </div>
        </div>
      )}
    </div>
  );
}