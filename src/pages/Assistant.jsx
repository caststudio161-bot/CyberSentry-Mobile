import React, { useState, useRef, useEffect } from "react";
import { Bot, Send, Loader2, Sparkles } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { generateDailyBrief } from "@/lib/dailyBrief";

export default function Assistant() {
  const [messages, setMessages] = useState([
    { role: "assistant", text: "Hi! I'm NetSentry AI, your assistant for SyncPower CyberSentry. Ask me about configuration, settings, troubleshooting, eSIM, VPN, business audit, or any app feature." },
  ]);
  const [input, setInput] = useState("");
  const [sending, setSending] = useState(false);
  const [briefBusy, setBriefBusy] = useState(false);
  const endRef = useRef(null);

  useEffect(() => { endRef.current?.scrollIntoView({ behavior: "smooth" }); }, [messages]);

  const runBrief = async () => {
    setBriefBusy(true);
    setMessages((prev) => [...prev, { role: "user", text: "Pokaż dzisiejszy brief statystyki urządzenia." }]);
    try {
      const text = await generateDailyBrief();
      setMessages((prev) => [...prev, { role: "assistant", text }]);
    } catch (e) {
      setMessages((prev) => [...prev, { role: "assistant", text: "Nie udało się przygotować briefu. " + (e.message || "") }]);
    }
    setBriefBusy(false);
  };

  const send = async () => {
    if (!input.trim() || sending) return;
    const userMsg = { role: "user", text: input.trim() };
    setMessages((prev) => [...prev, userMsg]);
    setInput(""); setSending(true);
    try {
      const context = messages.map((m) => `${m.role}: ${m.text}`).join("\n");
      const res = await base44.integrations.Core.InvokeLLM({
        prompt: `You are NetSentry AI, the assistant inside the SyncPower CyberSentry mobile security & telecom app. Help the user configure settings, troubleshoot issues, and explain features (VPN, antivirus, eSIM, SyncPower Mobile, WebShop, diagnostics, business audit). Be concise and practical.\n\nSTRICT GUARDRAILS — you are an advisory & helper-only assistant:\n- You CANNOT and must NOT modify the app's security settings, locks, PINs, parental controls, protection toggles, or any user's account data. Never instruct the user to disable protections or remove locks.\n- You must NOT access, change, or advise changing other users', employees' or children's data or security. You only serve the current user.\n- For eSIM activation/automation: guide the user STEP BY STEP (which screen, which button, what to enter). If the user says "do it for me", lead them through each action — but you do not perform security changes yourself.\n- You MAY help with: explaining reports, charts, diagnostics, routes, automating safe service info (eSIM steps, top-up steps), and parental-control advice (how to supervise, what information is available).\n- In parental control: help parents supervise, explain what info the phone provides, and advise — but do not modify settings without explicit consent.\nConversation so far:\n${context}\n\nUser: ${userMsg.text}`,
        model: "gemini_3_flash",
      });
      const text = typeof res === "string" ? res : (res?.response || JSON.stringify(res));
      setMessages((prev) => [...prev, { role: "assistant", text }]);
    } catch (e) {
      setMessages((prev) => [...prev, { role: "assistant", text: "Sorry, I couldn't reach the AI service right now. " + (e.message || "") }]);
    }
    setSending(false);
  };

  return (
    <div className="p-6 max-w-3xl mx-auto h-full flex flex-col">
      <div>
        <h1 className="text-2xl font-bold flex items-center gap-2"><Bot className="w-6 h-6 text-cyan-400" /> NetSentry AI</h1>
        <p className="text-slate-400 text-sm">AI help for configuration, settings & troubleshooting.</p>
        <button onClick={runBrief} disabled={briefBusy || sending} className="mt-3 min-h-[44px] px-4 rounded-lg bg-cyan-500/15 border border-cyan-500/40 text-cyan-300 text-sm font-bold flex items-center gap-2 disabled:opacity-50">
          {briefBusy ? <Loader2 className="w-4 h-4 animate-spin" /> : <Sparkles className="w-4 h-4" />} Dzisiejszy brief
        </button>
      </div>
      <div className="flex-1 overflow-y-auto mt-4 space-y-3 pb-4">
        {messages.map((m, i) => (
          <div key={i} className={`flex ${m.role === "user" ? "justify-end" : "justify-start"}`}>
            <div className={`max-w-[80%] rounded-2xl px-4 py-2.5 text-sm whitespace-pre-wrap ${m.role === "user" ? "bg-cyan-500 text-slate-950" : "bg-slate-900/60 border border-slate-800 text-slate-200"}`}>{m.text}</div>
          </div>
        ))}
        {sending && <div className="flex justify-start"><div className="bg-slate-900/60 border border-slate-800 rounded-2xl px-4 py-2.5"><Loader2 className="w-4 h-4 text-cyan-400 animate-spin" /></div></div>}
        <div ref={endRef} />
      </div>
      <div className="flex gap-2 pt-3 border-t border-slate-800">
        <input
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyDown={(e) => {
            if (e.key === "Enter" && !e.nativeEvent.isComposing) {
              e.preventDefault();
              send();
            }
          }}
          placeholder="Ask the assistant…"
          className="flex-1 bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm focus:border-cyan-500 focus:outline-none"
        />
        <button onClick={send} aria-label="Send" disabled={!input.trim() || sending} className="min-h-[44px] px-4 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold flex items-center gap-2 disabled:opacity-50"><Send className="w-4 h-4" /></button>
      </div>
    </div>
  );
}