import React, { useState, useEffect } from "react";
import { MessageSquare, Send, KeyRound, Loader2 } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { audioSynth } from "@/lib/audioSynth";
import { toast } from "@/components/ui/use-toast";

export default function TelecomSms({ profile, activeNumber }) {
  const [inbox, setInbox] = useState([]);
  const [num, setNum] = useState("");
  const [txt, setTxt] = useState("");
  const [mms, setMms] = useState(false);
  const [loading, setLoading] = useState(true);

  const load = async () => {
    if (!profile) return;
    const s = await base44.entities.SmsMessage.filter({ profile_id: profile.id }, "-created_date", 40);
    setInbox(s); setLoading(false);
  };
  useEffect(() => { load(); }, [profile]);

  const send = async () => {
    if (!num.trim() || !txt.trim() || !profile) return;
    const body = mms ? `[MMS] ${txt}` : txt;
    const created = await base44.entities.SmsMessage.create({
      profile_id: profile.id, sender: `JA (${activeNumber || "—"})`, sender_type: "user",
      message_text: `Do ${num}: ${body}`, target_number: num, is_outgoing: true, is_read: true,
    });
    setInbox((prev) => [created, ...prev]); setNum(""); setTxt("");
    audioSynth.playTone(700, "sine", 0.1);
    toast({ title: mms ? "MMS sent" : "SMS sent" });
  };

  const copy = (code) => { try { navigator.clipboard?.writeText(code); audioSynth.playTone(850, "sine", 0.08); } catch (e) {} };

  return (
    <div className="space-y-4">
      <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-4">
        <h4 className="font-semibold mb-3 flex items-center gap-2 text-sm"><MessageSquare className="w-4 h-4 text-cyan-400" /> Compose</h4>
        <input value={num} onChange={(e) => setNum(e.target.value)} placeholder="Recipient number" className="w-full bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm mb-2 focus:border-cyan-500 focus:outline-none" />
        <textarea value={txt} onChange={(e) => setTxt(e.target.value)} placeholder="Message" rows={2} className="w-full bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm mb-2 focus:border-cyan-500 focus:outline-none resize-none" />
        <div className="flex items-center justify-between">
          <label className="flex items-center gap-2 text-xs text-slate-400"><input type="checkbox" checked={mms} onChange={(e) => setMms(e.target.checked)} className="accent-cyan-500" /> Send as MMS</label>
          <button onClick={send} disabled={!num.trim() || !txt.trim()} className="min-h-[44px] px-4 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold flex items-center gap-2 disabled:opacity-50"><Send className="w-4 h-4" /> Send</button>
        </div>
      </div>
      <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-4">
        <h4 className="font-semibold mb-3 text-sm">Inbox</h4>
        {loading ? <Loader2 className="w-5 h-5 animate-spin mx-auto" /> : inbox.length === 0 ? (
          <p className="text-sm text-slate-500 text-center py-4">No messages.</p>
        ) : (
          <div className="space-y-2 max-h-72 overflow-y-auto">
            {inbox.map((m) => (
              <div key={m.id} className="p-2.5 rounded-lg bg-slate-950">
                <div className="flex items-center justify-between"><span className="text-xs font-medium text-slate-300">{m.sender}</span>{m.otp_code && <button onClick={() => copy(m.otp_code)} className="font-mono text-cyan-400 text-sm flex items-center gap-1"><KeyRound className="w-3 h-3" />{m.otp_code}</button>}</div>
                <p className="text-xs text-slate-400 mt-1">{m.message_text}</p>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}