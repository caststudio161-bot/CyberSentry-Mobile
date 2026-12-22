import React, { useState, useRef, useEffect } from "react";
import { useLocation } from "react-router-dom";
import { Bot, X, Send, Loader2, Shield, GripHorizontal } from "lucide-react";
import { base44 } from "@/api/base44Client";

const HIDDEN = ["/lock", "/alarm", "/app-lockout"];
const POS_KEY = "netsentry_fab_pos";
const FAB_SIZE = 56;

// NetSentry AI assistant — floating button is draggable so the user can move
// it out of the way of content. Position persists in localStorage. A short
// drag repositions the button; a simple tap opens the chat.
export default function GeminiFab() {
  const location = useLocation();
  const [open, setOpen] = useState(false);
  const [messages, setMessages] = useState([
    { role: "assistant", text: "Cześć! Jestem NetSentry AI w CyberSentry. Pomagam w konfiguracji, zabezpieczeniach i pytaniach o aplikację (VPN, antywirus, eSIM, SyncPower Mobile, diagnostyka, audyt firmowy). O co chcesz zapytać?" },
  ]);
  const [input, setInput] = useState("");
  const [sending, setSending] = useState(false);
  const [pos, setPos] = useState(null);
  const drag = useRef({ active: false, moved: false, startX: 0, startY: 0, offsetX: 0, offsetY: 0 });
  const endRef = useRef(null);

  // Initial position: bottom-right (stored as left/top px)
  useEffect(() => {
    try {
      const saved = JSON.parse(localStorage.getItem(POS_KEY) || "null");
      if (saved && typeof saved.x === "number" && typeof saved.y === "number") {
        setPos(clamp(saved));
      } else {
        setPos(defaultPos());
      }
    } catch (_) { setPos(defaultPos()); }
  }, []);

  useEffect(() => { endRef.current?.scrollIntoView({ behavior: "smooth" }); }, [messages, open]);

  if (HIDDEN.includes(location.pathname) || !pos) return null;

  function defaultPos() {
    return { x: Math.max(8, window.innerWidth - FAB_SIZE - 16), y: Math.max(8, window.innerHeight - FAB_SIZE - 96) };
  }
  function clamp(p) {
    return {
      x: Math.min(Math.max(8, p.x), window.innerWidth - FAB_SIZE - 8),
      y: Math.min(Math.max(8, p.y), window.innerHeight - FAB_SIZE - 8),
    };
  }

  const onPointerDown = (e) => {
    drag.current = { active: true, moved: false, startX: e.clientX, startY: e.clientY, offsetX: e.clientX - pos.x, offsetY: e.clientY - pos.y };
    e.currentTarget.setPointerCapture?.(e.pointerId);
  };
  const onPointerMove = (e) => {
    if (!drag.current.active) return;
    const dx = e.clientX - drag.current.startX;
    const dy = e.clientY - drag.current.startY;
    if (Math.abs(dx) > 6 || Math.abs(dy) > 6) drag.current.moved = true;
    if (drag.current.moved) {
      setPos(clamp({ x: e.clientX - drag.current.offsetX, y: e.clientY - drag.current.offsetY }));
    }
  };
  const onPointerUp = (e) => {
    const wasDrag = drag.current.moved;
    drag.current.active = false;
    if (!wasDrag) setOpen((o) => !o);
    else {
      const p = clamp({ x: e.clientX - drag.current.offsetX, y: e.clientY - drag.current.offsetY });
      setPos(p);
      try { localStorage.setItem(POS_KEY, JSON.stringify(p)); } catch (_) {}
    }
  };

  const send = async () => {
    if (!input.trim() || sending) return;
    const userMsg = { role: "user", text: input.trim() };
    setMessages((p) => [...p, userMsg]);
    setInput(""); setSending(true);
    try {
      const context = messages.map((m) => `${m.role}: ${m.text}`).join("\n");
      const res = await base44.integrations.Core.InvokeLLM({
        prompt: `Jesteś asystentem AI NetSentry AI wbudowanym w aplikację mobilną SyncPower CyberSentry (bezpieczeństwo mobilne + telekomunikacja SyncPower Mobile, eSIM, VPN, antywirus, diagnostyka, WebShop, audyt firmowy). Pomagaj użytkownikowi po polsku: konfiguracja, porady zabezpieczeń, wyjaśnienia funkcji, rozwiązywanie problemów. Bądź zwięzły i praktyczny.\n\nŚCISŁE OGRANICZENIA — jesteś asystentem WYŁĄCZNIE POMOCNICZYM i DORADCZYM:\n- NIE możesz ingerować w zabezpieczenia aplikacji: blokady, PIN-y, kontrolę rodzicielską, przełączniki ochrony, dane konta użytkownika. Nigdy nie każ wyłączać zabezpieczeń ani zdejmować blokad.\n- NIE możesz uzyskiwać ani zmieniać danych innych użytkowników, pracowników ani dzieci. Służysz tylko bieżącemu użytkownikowi.\n- MOŻESZ pomagać: wyjaśniać raporty, wykresy, diagnostykę, audyt firmowy, udostępnianie internetu, kroki eSIM/doładowania oraz doradzać w kontroli rodzicielskiej.\nDotychczasowa rozmowa:\n${context}\n\nUżytkownik: ${userMsg.text}`,
        model: "gemini_3_flash",
      });
      const text = typeof res === "string" ? res : (res?.response || JSON.stringify(res));
      setMessages((p) => [...p, { role: "assistant", text }]);
    } catch (e) {
      setMessages((p) => [...p, { role: "assistant", text: "Przepraszam, nie mogę teraz połączyć się z AI. " + (e.message || "") }]);
    }
    setSending(false);
  };

  const onLeft = pos.x < window.innerWidth / 2;
  const panelStyle = onLeft
    ? { left: 16, right: "auto", bottom: pos.y + FAB_SIZE + 12 }
    : { right: 16, left: "auto", bottom: pos.y + FAB_SIZE + 12 };

  return (
    <>
      <button
        onPointerDown={onPointerDown}
        onPointerMove={onPointerMove}
        onPointerUp={onPointerUp}
        aria-label={open ? "Zamknij czat NetSentry AI" : "Otwórz czat NetSentry AI"}
        style={{ left: pos.x, top: pos.y, touchAction: "none" }}
        className="fixed z-[70] w-14 h-14 rounded-full bg-gradient-to-br from-cyan-400 via-blue-500 to-emerald-400 shadow-lg shadow-cyan-500/40 flex items-center justify-center text-white hover:scale-105 transition-transform cursor-grab active:cursor-grabbing"
      >
        <span className="absolute inset-0 rounded-full bg-cyan-400/30 blur-md -z-10" />
        {open ? <X className="w-6 h-6" /> : <Bot className="w-7 h-7" />}
        <GripHorizontal className="absolute -bottom-1 left-1/2 -translate-x-1/2 w-3.5 h-3.5 text-white/70 bg-slate-950/60 rounded-full px-0.5" />
      </button>

      {open && (
        <div style={panelStyle} className="fixed z-[71] w-[calc(100vw-2rem)] sm:w-[380px] max-h-[70vh] flex flex-col rounded-2xl bg-[#0a0f1c] border border-slate-700 shadow-2xl shadow-cyan-500/10 overflow-hidden">
          <div className="flex items-center gap-2 p-3 border-b border-slate-800 bg-gradient-to-r from-cyan-500/10 to-emerald-500/10">
            <div className="w-8 h-8 rounded-lg bg-gradient-to-br from-cyan-400 to-emerald-400 flex items-center justify-center"><Shield className="w-4 h-4 text-slate-950" /></div>
            <div className="flex-1"><p className="text-sm font-bold">NetSentry AI</p><p className="text-[11px] text-slate-400">CyberSentry · pomoc i porady</p></div>
            <button onClick={() => setOpen(false)} aria-label="Zamknij" className="w-8 h-8 rounded-lg hover:bg-slate-800 flex items-center justify-center text-slate-400"><X className="w-4 h-4" /></button>
          </div>
          <div className="flex-1 overflow-y-auto p-3 space-y-2.5">
            {messages.map((m, i) => (
              <div key={i} className={`flex ${m.role === "user" ? "justify-end" : "justify-start"}`}>
                <div className={`max-w-[85%] rounded-2xl px-3 py-2 text-sm whitespace-pre-wrap ${m.role === "user" ? "bg-cyan-500 text-slate-950" : "bg-slate-900/70 border border-slate-800 text-slate-200"}`}>{m.text}</div>
              </div>
            ))}
            {sending && <div className="flex justify-start"><div className="bg-slate-900/70 border border-slate-800 rounded-2xl px-3 py-2"><Loader2 className="w-4 h-4 text-cyan-400 animate-spin" /></div></div>}
            <div ref={endRef} />
          </div>
          <div className="flex gap-2 p-3 border-t border-slate-800">
            <input
              value={input}
              onChange={(e) => setInput(e.target.value)}
              onKeyDown={(e) => {
                if (e.key === "Enter" && !e.nativeEvent.isComposing) {
                  e.preventDefault();
                  send();
                }
              }}
              placeholder="Napisz wiadomość…"
              className="flex-1 bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm focus:border-cyan-500 focus:outline-none"
            />
            <button onClick={send} aria-label="Wyślij" disabled={!input.trim() || sending} className="min-h-[44px] px-3 rounded-lg bg-cyan-500 text-slate-950 font-bold flex items-center justify-center disabled:opacity-50"><Send className="w-4 h-4" /></button>
          </div>
        </div>
      )}
    </>
  );
}