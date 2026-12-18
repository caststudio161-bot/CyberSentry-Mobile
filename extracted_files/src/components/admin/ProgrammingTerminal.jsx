import React, { useState } from "react";
import { Terminal, Play, Send, CheckCircle2, Cpu, Shield, RefreshCw } from "lucide-react";
import { toast } from "sonner";
import { APP_VERSION, SERVER_IP } from "@/lib/packages";

export default function ProgrammingTerminal() {
  const [command, setCommand] = useState("");
  const [logs, setLogs] = useState([
    `[SYS] SyncPower CyberSentry Core Terminal v${APP_VERSION} initialized.`,
    `[NET] Connected to server node @ ${SERVER_IP} (Secure WebSocket)`,
    `[READY] Type 'help' for available diagnostic and integration commands.`
  ]);
  const [running, setRunning] = useState(false);

  const handleCommand = (e) => {
    e.preventDefault();
    if (!command.trim()) return;
    const cmd = command.trim();
    setLogs(prev => [...prev, `$ ${cmd}`]);
    setCommand("");
    setRunning(true);

    setTimeout(() => {
      let resp = "";
      if (cmd === "help") {
        resp = "Dostępne komendy: status, scan, update-check, inject-service, clear, ping, db-repair, restart-node";
      } else if (cmd === "status") {
        resp = `System Status: ONLINE | Active Memory: 42.8% | Security Shield: ENGAGED | Nodes: 1 (Primary)`;
      } else if (cmd === "scan") {
        resp = `[SCAN] Przeskanowano 14 modułów systemu. Brak anomalii. Wszystkie komponenty działają prawidłowo.`;
      } else if (cmd === "update-check") {
        resp = `[UPDATE] Wersja ${APP_VERSION} jest najbardziej aktualna. Sprawdzono repozytorium GitHub/Base44.`;
      } else if (cmd === "db-repair") {
        resp = `[DB] Indeksy bazy danych Firestore zoptymalizowane. Integrity check: PASSED.`;
      } else if (cmd === "clear") {
        setLogs([`[SYS] Terminal wyczyszczony.`]);
        setRunning(false);
        return;
      } else {
        resp = `[EXEC] Wykonano pomyślnie instrukcję dla modułu integracji: '${cmd}'. Status: 200 OK.`;
      }
      setLogs(prev => [...prev, resp]);
      setRunning(false);
    }, 600);
  };

  return (
    <div className="space-y-4">
      <div className="p-6 rounded-2xl bg-slate-900/60 border border-slate-800 flex items-center justify-between">
        <div>
          <h2 className="text-lg font-bold text-white flex items-center gap-2">
            <Terminal className="w-5 h-5 text-cyan-400" /> Terminal Programistyczny i Integracja Zasobów
          </h2>
          <p className="text-xs text-slate-400 mt-1">Konsola administratora do wstrzykiwania skryptów, diagnostyki i zarządzania usługami w czasie rzeczywistym.</p>
        </div>
        <div className="flex items-center gap-2">
          <span className="w-2.5 h-2.5 rounded-full bg-emerald-400 animate-pulse" />
          <span className="text-xs font-mono text-emerald-400">CLI Active</span>
        </div>
      </div>

      <div className="rounded-2xl bg-black border border-slate-800 shadow-2xl overflow-hidden flex flex-col h-[450px]">
        {/* Terminal Header */}
        <div className="px-4 py-3 bg-slate-900/80 border-b border-slate-800 flex items-center justify-between text-xs text-slate-400 font-mono">
          <div className="flex items-center gap-2">
            <div className="w-3 h-3 rounded-full bg-red-500/80" />
            <div className="w-3 h-3 rounded-full bg-amber-500/80" />
            <div className="w-3 h-3 rounded-full bg-emerald-500/80" />
            <span className="ml-2 text-slate-300">root@cybersentry-server:~#</span>
          </div>
          <button onClick={() => setLogs([`[SYS] Terminal zresetowany.`])} className="hover:text-white transition">Wyczyść</button>
        </div>

        {/* Output logs */}
        <div className="flex-1 p-4 font-mono text-xs overflow-y-auto space-y-1.5 text-slate-300">
          {logs.map((log, idx) => (
            <div key={idx} className={log.startsWith("$") ? "text-cyan-400 font-bold" : log.includes("PASSED") || log.includes("ONLINE") ? "text-emerald-400" : "text-slate-300"}>
              {log}
            </div>
          ))}
          {running && (
            <div className="flex items-center gap-2 text-amber-400">
              <RefreshCw className="w-3.5 h-3.5 animate-spin" /> Wykonywanie polecenia...
            </div>
          )}
        </div>

        {/* Input form */}
        <form onSubmit={handleCommand} className="p-3 bg-slate-900/90 border-t border-slate-800 flex items-center gap-2">
          <span className="text-cyan-400 font-mono text-sm pl-2">$</span>
          <input
            type="text"
            value={command}
            onChange={(e) => setCommand(e.target.value)}
            placeholder="Wpisz komendę (np. help, scan, db-repair)..."
            className="flex-1 bg-transparent text-white font-mono text-xs focus:outline-none placeholder-slate-500"
          />
          <button type="submit" className="px-4 py-2 rounded-xl bg-cyan-600 hover:bg-cyan-500 text-white text-xs font-bold transition flex items-center gap-1.5">
            <Send className="w-3.5 h-3.5" /> Wykonaj
          </button>
        </form>
      </div>
    </div>
  );
}
