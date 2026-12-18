import React, { useState, useEffect } from "react";
import { Phone, Delete, PhoneCall, Clock, Loader2, Pause, Play, PhoneOff } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { audioSynth } from "@/lib/audioSynth";
import { toast } from "@/components/ui/use-toast";

export default function TelecomDialer({ profile, activeNumber }) {
  const [dial, setDial] = useState("");
  const [callStatus, setCallStatus] = useState("idle"); 
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = async () => {
    if (!profile) return;
    const h = await base44.entities.CallLog.filter({ profile_id: profile.id }, "-created_date", 30);
    setHistory(h); setLoading(false);
  };
  useEffect(() => { load(); }, [profile]);

  const press = (d) => { setDial((v) => (v.length < 18 ? v + d : v)); audioSynth.playTone(700, "sine", 0.05); };
  const back = () => { setDial((v) => v.slice(0, -1)); audioSynth.playTone(500, "sine", 0.05); };
  
  const initiateCall = async () => {
    if (!dial.trim() || !profile) return;
    audioSynth.playTone(600, "sine", 0.2); 
    setCallStatus("calling");

    try {
      const result = await base44.functions.invoke("twilioProxy", {
        action: 'initiateCall',
        to: dial,
        twimlUrl: 'http://demo.twilio.com/docs/voice.xml'
      });

      if (result.success) {
        setCallStatus("active");
        toast({ title: "Call connected", description: `Balance: ${result.newBalance} credits` });
      } else {
        throw new Error(result.error);
      }
    } catch (e) {
      setCallStatus("idle");
      toast({ title: "Call failed", description: e.message, variant: "destructive" });
    }
  };

  const endCall = async () => {
    const now = new Date();
    await base44.entities.CallLog.create({
      profile_id: profile.id, phone_number: dial, contact_name: dial,
      call_type: "outgoing", call_time: now.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" }), duration: "00:01",
    });
    setCallStatus("idle");
    setDial("");
    toast({ title: "Call ended" });
  };

  const handleHold = async (action) => {
    const res = await base44.functions.invoke("handleVoipCallAction", { action });
    if (res.success) setCallStatus(res.newStatus);
  };

  return (
    <div className="space-y-4">
      <div className="rounded-xl bg-slate-950 border border-slate-800 p-4">
        <div className="mb-3 flex justify-between items-center"><span className="text-sm text-slate-400">Dialer {activeNumber && <span className="font-mono text-cyan-400">· {activeNumber}</span>}</span></div>
        <div className="text-center font-mono text-lg tracking-widest bg-slate-900 rounded-lg py-3 mb-3 min-h-[48px]">
          {callStatus === "calling" ? "Calling…" : callStatus === "active" ? `Active: ${dial}` : callStatus === "on_hold" ? "On Hold: Please wait…" : dial || "—"}
        </div>
        
        {callStatus === "idle" ? (
          <div className="grid grid-cols-3 gap-2 max-w-[280px] mx-auto">
            {["1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "0", "#"].map((d) => (
              <button key={d} onClick={() => press(d)} className="aspect-square rounded-xl bg-slate-800/60 text-lg font-semibold hover:bg-slate-700 active:scale-95 transition">{d}</button>
            ))}
            <button onClick={back} aria-label="Delete digit" className="aspect-square rounded-xl bg-slate-800/60 hover:bg-slate-700 flex items-center justify-center"><Delete className="w-5 h-5" /></button>
            <button onClick={initiateCall} aria-label="Call" disabled={!dial.trim()} className="aspect-square rounded-xl bg-emerald-500 text-slate-950 flex items-center justify-center"><PhoneCall className="w-5 h-5" /></button>
          </div>
        ) : (
          <div className="flex justify-center gap-4 py-4">
             {callStatus === "on_hold" ? (
               <button onClick={() => handleHold("resume")} className="p-4 bg-emerald-500 rounded-full"><Play className="w-6 h-6" /></button>
             ) : (
               <button onClick={() => handleHold("hold")} className="p-4 bg-amber-500 rounded-full"><Pause className="w-6 h-6" /></button>
             )}
             <button onClick={endCall} className="p-4 bg-red-500 rounded-full"><PhoneOff className="w-6 h-6" /></button>
          </div>
        )}
      </div>
      <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-4">
        <h4 className="font-semibold mb-3 flex items-center gap-2 text-sm"><Clock className="w-4 h-4 text-cyan-400" /> Call history</h4>
        {loading ? <Loader2 className="w-5 h-5 animate-spin mx-auto" /> : history.length === 0 ? (
          <p className="text-sm text-slate-500 text-center py-4">No calls yet.</p>
        ) : (
          <div className="space-y-2 max-h-64 overflow-y-auto">
            {history.map((c) => (
              <div key={c.id} className="flex items-center gap-3 p-2.5 rounded-lg bg-slate-950">
                <Phone className={`w-4 h-4 ${c.call_type === "incoming" ? "text-emerald-400" : c.call_type === "missed" ? "text-red-400" : "text-cyan-400"}`} />
                <div className="flex-1"><p className="text-sm font-mono">{c.phone_number}</p><p className="text-xs text-slate-500">{c.call_time} · {c.duration}</p></div>
                <span className="text-xs text-slate-500 capitalize">{c.call_type}</span>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
