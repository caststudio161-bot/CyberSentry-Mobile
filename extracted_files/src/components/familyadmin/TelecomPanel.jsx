import React, { useEffect, useState } from "react";
import { MessageSquare, Phone, Globe, PhoneIncoming, PhoneOutgoing, PhoneMissed, ExternalLink } from "lucide-react";

export default function TelecomPanel({ sms, calls }) {
  const [webHistory, setWebHistory] = useState([]);
  useEffect(() => {
    // CyberDiscover stores browser history in localStorage
    try { setWebHistory(JSON.parse(localStorage.getItem("cyberdiscover_history") || "[]")); } catch (_) {}
  }, []);

  const callIcon = { incoming: PhoneIncoming, outgoing: PhoneOutgoing, missed: PhoneMissed };

  return (
    <div className="max-w-4xl space-y-4">
      <div>
        <h1 className="text-xl font-bold text-white">Telecom — SMS, Calls & Web</h1>
        <p className="text-xs text-slate-400 mt-0.5">Phone calls, SMS messages, and visited websites.</p>
      </div>

      <div className="grid md:grid-cols-2 gap-4">
        <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
          <h3 className="text-xs font-bold text-slate-300 mb-3 flex items-center gap-2"><MessageSquare className="w-4 h-4 text-cyan-400" /> SMS Messages</h3>
          <div className="space-y-2">
            {sms.slice(0, 10).map((s) => (
              <div key={s.id} className="flex items-start gap-2 text-xs py-1.5 border-b border-slate-800/60 last:border-0">
                <MessageSquare className={`w-3.5 h-3.5 mt-0.5 shrink-0 ${s.is_outgoing ? "text-cyan-400" : "text-slate-500"}`} />
                <div className="flex-1 min-w-0">
                  <div className="text-slate-300 truncate">{s.message_text}</div>
                  <div className="text-[10px] text-slate-500 font-mono">{s.is_outgoing ? "→ " : "← "}{s.sender}</div>
                </div>
                {!s.is_read && <span className="w-2 h-2 rounded-full bg-cyan-400 shrink-0 mt-1" />}
              </div>
            ))}
            {sms.length === 0 && <p className="text-xs text-slate-500">No SMS recorded.</p>}
          </div>
        </div>

        <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
          <h3 className="text-xs font-bold text-slate-300 mb-3 flex items-center gap-2"><Phone className="w-4 h-4 text-emerald-400" /> Call Log</h3>
          <div className="space-y-2">
            {calls.slice(0, 10).map((c) => {
              const Icon = callIcon[c.call_type] || Phone;
              return (
                <div key={c.id} className="flex items-center gap-2 text-xs py-1.5 border-b border-slate-800/60 last:border-0">
                  <Icon className={`w-3.5 h-3.5 shrink-0 ${c.call_type === "missed" ? "text-red-400" : c.call_type === "incoming" ? "text-emerald-400" : "text-cyan-400"}`} />
                  <div className="flex-1 min-w-0">
                    <div className="text-slate-300 truncate">{c.contact_name || c.phone_number}</div>
                    <div className="text-[10px] text-slate-500">{c.call_type} · {c.duration}</div>
                  </div>
                  <span className="text-[10px] text-slate-500 font-mono">{(() => { const d = c.call_time ? new Date(c.call_time) : null; return (d && !isNaN(d)) ? d.toLocaleString("en-GB", { day: "2-digit", month: "2-digit", hour: "2-digit", minute: "2-digit" }) : (c.call_time || ""); })()}</span>
                </div>
              );
            })}
            {calls.length === 0 && <p className="text-xs text-slate-500">No calls recorded.</p>}
          </div>
        </div>
      </div>

      <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
        <h3 className="text-xs font-bold text-slate-300 mb-3 flex items-center gap-2"><Globe className="w-4 h-4 text-cyan-400" /> Visited Websites</h3>
        <div className="space-y-2">
          {webHistory.slice(0, 12).map((h, i) => (
            <div key={i} className="flex items-center gap-2 text-xs py-1.5 border-b border-slate-800/60 last:border-0">
              <Globe className="w-3.5 h-3.5 text-cyan-400 shrink-0" />
              <div className="flex-1 min-w-0">
                <div className="text-slate-300 truncate">{h.title || h.url}</div>
                <div className="text-[10px] text-slate-500 font-mono truncate">{h.url}</div>
              </div>
              <span className="text-[10px] text-slate-500 font-mono">{new Date(h.at).toLocaleString("en-GB", { day: "2-digit", month: "2-digit", hour: "2-digit", minute: "2-digit" })}</span>
              <a href={h.url} target="_blank" rel="noopener noreferrer" className="text-slate-500 hover:text-cyan-400"><ExternalLink className="w-3 h-3" /></a>
            </div>
          ))}
          {webHistory.length === 0 && <p className="text-xs text-slate-500">No web history (open sites in CyberDiscover to populate).</p>}
        </div>
      </div>
    </div>
  );
}