import React, { useState, useEffect, useRef } from "react";
import { base44 } from "@/api/base44Client";
import { Send, Loader2, Wrench, CheckCircle2, AlertTriangle, XCircle, Download, FileArchive, Package } from "lucide-react";
import ReactMarkdown from "react-markdown";
import JSZip from "jszip";
import { saveAs } from "file-saver";

// In-app "App Builder" agent conversation UI for the admin panel. The agent
// helps the admin modernize the app: manage entity data, invoke backend
// functions/services, and advise on features, appearance, and new services.
export default function AppBuilderAgent() {
  const [conversation, setConversation] = useState(null);
  const [messages, setMessages] = useState([]);
  const [input, setInput] = useState("");
  const [busy, setBusy] = useState(false);
  const [initError, setInitError] = useState("");
  const endRef = useRef(null);

  useEffect(() => {
    (async () => {
      try {
        const conv = await base44.agents.createConversation({ agent_name: "app_builder", metadata: { name: "App Builder" } });
        setConversation(conv);
        setMessages(conv.messages || []);
      } catch (e) {
        setInitError(e.message || "Nie udało się uruchomić agenta. Wymaga uprawnień narzędzi (entity/function) nadanych w builderze.");
      }
    })();
  }, []);

  useEffect(() => { endRef.current?.scrollIntoView({ behavior: "smooth" }); }, [messages]);

  useEffect(() => {
    if (!conversation?.id) return;
    const unsub = base44.agents.subscribeToConversation(conversation.id, (data) => {
      setMessages(data.messages || []);
      setBusy(false);
    });
    return unsub;
  }, [conversation?.id]);

  const send = async () => {
    if (!input.trim() || !conversation || busy) return;
    const text = input.trim();
    setInput("");
    setBusy(true);
    try {
      await base44.agents.addMessage(conversation, { role: "user", content: text });
    } catch (e) {
      setBusy(false);
      setInitError(e?.message || "Nie udało się wysłać polecenia do agenta.");
    }
  };

  const toolMeta = (st) =>
    st === "success" || st === "completed" ? { icon: CheckCircle2, color: "text-emerald-400" }
    : st === "failed" || st === "error" ? { icon: XCircle, color: "text-red-400" }
    : { icon: AlertTriangle, color: "text-amber-400" };

  return (
    <div className="space-y-4">
      <div className="flex items-center gap-2">
        <h2 className="text-xl font-bold flex items-center gap-2"><Wrench className="w-6 h-6 text-cyan-400" /> App Builder Agent</h2>
      </div>
      <p className="text-sm text-slate-400">Agent, który pomaga adminowi modernizować aplikację: zarządzać danymi (encje), wywoływać funkcje/usługi backendu oraz doradzać w zakresie funkcji, wyglądu i nowych usług.</p>

      <div className="flex gap-2 mb-4">
        <button onClick={() => {
          const zip = new JSZip();
          zip.file("README.md", "# Base44 App Project\n\nGenerated via Admin Panel.");
          zip.generateAsync({ type: "blob" }).then((content) => {
            saveAs(content, "project-source.zip");
          });
        }} className="px-4 py-2 bg-slate-800 rounded-lg flex items-center gap-2 text-sm text-slate-200 hover:bg-slate-700">
          <FileArchive className="w-4 h-4" /> Download ZIP
        </button>
        <button onClick={() => alert("APK build triggered! (Requires CI/CD Backend connection)")} className="px-4 py-2 bg-slate-800 rounded-lg flex items-center gap-2 text-sm text-slate-200 hover:bg-slate-700">
          <Package className="w-4 h-4" /> Build APK
        </button>
        <button onClick={() => alert("AAB build triggered! (Requires CI/CD Backend connection)")} className="px-4 py-2 bg-slate-800 rounded-lg flex items-center gap-2 text-sm text-slate-200 hover:bg-slate-700">
          <Package className="w-4 h-4" /> Build AAB
        </button>
      </div>

      {initError && (
        <div className="rounded-xl bg-amber-500/10 border border-amber-500/30 p-4 text-sm text-amber-400">{initError}</div>
      )}

      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 flex flex-col h-[60vh]">
        <div className="flex-1 overflow-y-auto p-4 space-y-3">
          {messages.length === 0 && !initError && (
            <p className="text-sm text-slate-500 text-center py-8">Opisz zmianę, np. „dodaj nową usługę VPN dla planu Pro", „zmień wygląd pulpitu na jaśniejszy", „przeanalizuj zgłoszenia użytkowników i zaproponuj poprawki".</p>
          )}
          {messages.map((m, i) => (
            <div key={i} className={`flex ${m.role === "user" ? "justify-end" : "justify-start"}`}>
              <div className={`max-w-[85%] rounded-2xl px-3 py-2 text-sm ${m.role === "user" ? "bg-cyan-500 text-slate-950" : "bg-slate-900/70 border border-slate-800 text-slate-200"}`}>
                {m.content ? (m.role === "user" ? <span className="whitespace-pre-wrap">{m.content}</span> : <ReactMarkdown>{m.content}</ReactMarkdown>) : null}
                {(m.tool_calls || []).map((tc, j) => {
                  const st = tc.status || "running";
                  const meta = toolMeta(st);
                  const MIcon = meta.icon;
                  return (
                    <div key={j} className="mt-2 text-xs border-t border-slate-800 pt-2">
                      <div className="flex items-center gap-1.5"><MIcon className={`w-3.5 h-3.5 ${meta.color}`} /><span className="font-semibold">{tc.name}</span><span className={`ml-auto ${meta.color}`}>{st}</span></div>
                      {tc.arguments_string && <pre className="mt-1 bg-slate-950/60 rounded p-2 text-[10px] overflow-x-auto whitespace-pre-wrap break-all">{tc.arguments_string}</pre>}
                    </div>
                  );
                })}
              </div>
            </div>
          ))}
          {busy && <div className="flex justify-start"><div className="bg-slate-900/70 border border-slate-800 rounded-2xl px-3 py-2"><Loader2 className="w-4 h-4 text-cyan-400 animate-spin" /></div></div>}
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
            placeholder="Poproś o zmianę w aplikacji…"
            className="flex-1 bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm focus:border-cyan-500 focus:outline-none"
          />
          <button onClick={send} aria-label="Wyślij" disabled={!input.trim() || busy || !conversation} className="min-h-[44px] px-4 rounded-lg bg-cyan-500 text-slate-950 font-bold flex items-center justify-center disabled:opacity-50"><Send className="w-4 h-4" /></button>
        </div>
      </div>
    </div>
  );
}
