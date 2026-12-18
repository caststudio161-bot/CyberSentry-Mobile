import React, { useState, useEffect } from "react";
import { Send, Zap, Copy } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { audioSynth } from "@/lib/audioSynth";

export default function SecondLineSms({ profile, secondNumber, balance, setBalance }) {
  const [inbox, setInbox] = useState([]);
  const [target, setTarget] = useState("");
  const [text, setText] = useState("");

  const load = async () => {
    try {
      const msgs = await base44.entities.SmsMessage.filter({ profile_id: profile.id, target_number: secondNumber.phone_number }, "-created_date", 50);
      setInbox(msgs);
    } catch (e) {}
  };
  useEffect(() => { load(); }, [profile.id, secondNumber.phone_number]);

  const send = async () => {
    if (!target.trim() || !text.trim()) return;
    if ((profile.mobile_credits || 0) <= 0) { audioSynth.playTone(250, "sawtooth", 0.2); return; }
    const tempId = `sms-${Date.now()}`;
    const opt = { id: tempId, profile_id: profile.id, sender: `JA (${secondNumber.phone_number})`, sender_type: "user", message_text: `Do ${target}: ${text}`, target_number: secondNumber.phone_number, is_outgoing: true, is_read: true };
    setInbox((p) => [opt, ...p]);
    setText("");
    audioSynth.playTone(700, "sine", 0.1);
    try {
      const created = await base44.entities.SmsMessage.create({ profile_id: profile.id, sender: opt.sender, sender_type: "user", message_text: opt.message_text, target_number: opt.target_number, is_outgoing: true, is_read: true });
      setInbox((p) => p.map((m) => (m.id === tempId ? created : m)));
      const newBal = Math.max(0, (profile.mobile_credits || 0) - 1);
      await base44.entities.UserProfile.update(profile.id, { mobile_credits: newBal });
      await base44.entities.WalletTransaction.create({ profile_id: profile.id, type: "sms", amount: -1, balance_after: newBal, description: "Second line SMS", reference: "SECOND_LINE_SMS" });
      setBalance(newBal);
    } catch (e) {
      setInbox((p) => p.filter((m) => m.id !== tempId));
    }
  };

  const simulateIncoming = async () => {
    const otp = Math.floor(1000 + Math.random() * 9000).toString();
    try {
      const created = await base44.entities.SmsMessage.create({ profile_id: profile.id, sender: "SyncPower", sender_type: "company", message_text: `Drugi numer — kod weryfikacyjny: ${otp}`, otp_code: otp, target_number: secondNumber.phone_number, is_read: false });
      setInbox((p) => [created, ...p]);
      audioSynth.notificationChime();
      audioSynth.hapticSms();
    } catch (e) {}
  };

  return (
    <div className="space-y-4">
      <div className="rounded-2xl bg-slate-950/80 border border-slate-800 p-4 space-y-3">
        <div className="flex items-center justify-between">
          <h4 className="text-xs font-bold text-white uppercase tracking-wider">Skrzynka SMS (druga linia)</h4>
          <button onClick={simulateIncoming} className="min-h-[44px] px-3 py-1.5 rounded-lg bg-indigo-500/20 hover:bg-indigo-500/30 text-indigo-300 border border-indigo-500/30 text-xs max-lg:text-sm font-semibold flex items-center gap-1.5">
            <Zap className="w-3.5 h-3.5" /> Symuluj SMS
          </button>
        </div>
        <div className="space-y-2 max-h-72 overflow-y-auto">
          {inbox.length === 0 ? (
            <p className="text-xs text-slate-500 text-center py-4">Brak wiadomości na drugim numerze.</p>
          ) : (
            inbox.map((m) => (
              <div key={m.id} className={`p-2.5 rounded-lg border text-xs ${m.is_outgoing ? "bg-cyan-500/5 border-cyan-500/20" : "bg-slate-900 border-slate-800"}`}>
                <div className="flex items-center justify-between mb-1">
                  <span className="font-semibold text-slate-300">{m.sender}</span>
                  {m.otp_code && (
                    <button onClick={() => { try { const t = document.createElement("textarea"); t.value = m.otp_code; document.body.appendChild(t); t.select(); document.execCommand("copy"); document.body.removeChild(t); audioSynth.playTone(850, "sine", 0.08); } catch (e) {} }} className="font-mono text-emerald-400 flex items-center gap-1">
                      <Copy className="w-3 h-3" /> {m.otp_code}
                    </button>
                  )}
                </div>
                <p className="text-slate-400 break-words select-text">{m.message_text}</p>
              </div>
            ))
          )}
        </div>
      </div>

      <div className="rounded-2xl bg-slate-950/80 border border-slate-800 p-4 space-y-2">
        <input value={target} onChange={(e) => setTarget(e.target.value)} placeholder="Odbiorca (numer)" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm font-mono focus:border-cyan-500 focus:outline-none" />
        <div className="flex gap-2">
          <input value={text} onChange={(e) => setText(e.target.value)} placeholder="Treść wiadomości…" className="flex-1 bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm focus:border-cyan-500 focus:outline-none" />
          <button onClick={send} className="min-h-[44px] px-4 rounded-lg bg-cyan-500 hover:bg-cyan-400 text-slate-950 font-bold text-sm flex items-center gap-1.5">
            <Send className="w-4 h-4" /> Wyślij
          </button>
        </div>
      </div>
    </div>
  );
}